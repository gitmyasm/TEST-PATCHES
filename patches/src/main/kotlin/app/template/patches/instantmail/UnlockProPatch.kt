package app.template.patches.instantmail

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

/**
 * Candidate RevenueCat entitlement identifiers. The app's own identifier is
 * configured in its RevenueCat dashboard and is not present in the APK, so
 * the common spellings are populated; JS checks for any one of them (or for
 * any active entitlement) will report Pro.
 */
private val ENTITLEMENT_IDS = listOf(
    "premium",
    "pro",
    "Premium",
    "Pro",
    "instant_mail_pro",
    "INSTANT_MAIL_PRO",
    "temporary_email_pro",
    "com.temporary.email.pro",
)

/** Candidate product identifiers reported alongside the entitlement. */
private val PRODUCT_IDS = listOf(
    "com.temporary.email.pro.premium",
    "com.temporary.email.pro.pro",
    "rc_monthly",
    "rc_yearly",
)

private const val PURCHASE_DATE = "2024-01-01T00:00:00.000Z"
private const val PURCHASE_DATE_MILLIS = 0x18cc251f400L
private const val EXPIRATION_DATE = "2099-12-31T23:59:59.000Z"
private const val EXPIRATION_DATE_MILLIS = 0x3bb2cc3d418L

/**
 * Reports an active local RevenueCat entitlement to Instant Mail.
 *
 * Two local answers are changed: [com.revenuecat.purchases.EntitlementInfo]
 * always reports itself active, and the CustomerInfo map handed to the
 * JavaScript layer gains active entitlement entries with a far-future
 * expiration. RevenueCat server state, the Play billing state, and any
 * server-side subscription validation (e.g. premium mail services) are
 * not changed.
 */
@Suppress("unused")
val unlockInstantMailProPatch = bytecodePatch(
    name = "Unlock Pro",
    description = "Reports an active local RevenueCat entitlement (Pro) to Instant Mail. Server-side subscription state is unchanged.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_INSTANT_MAIL)

    execute {
        EntitlementIsActiveFingerprint.method.returnEarly(true)

        val method = CustomerInfoMapFingerprint.method
        val instructions = method.implementation?.instructions
            ?: throw PatchException("CustomerInfo mapper has no body")
        val returnIndex = instructions.indexOfLast { it.opcode == Opcode.RETURN_OBJECT }
        if (returnIndex < 0) throw PatchException("CustomerInfo mapper return not found")
        val resultRegister = (instructions[returnIndex] as? OneRegisterInstruction)?.registerA
            ?: throw PatchException("CustomerInfo mapper return register not found")

        val scratches = (0..9).filter { it != resultRegister }
        val registerCount = method.implementation?.registerCount ?: 0
        if (registerCount <= scratches.max()) {
            throw PatchException("CustomerInfo mapper register count $registerCount too small for injection")
        }

        val key = scratches[0]
        val value = scratches[1]
        val entitlements = scratches[2]
        val all = scratches[3]
        val active = scratches[4]
        val entry = scratches[5]
        val list = scratches[6]
        val wideLo = scratches[7]
        val wideHi = scratches[8]
        val tmp = scratches[9]
        val result = resultRegister

        fun StringBuilder.putString(mapReg: Int, k: String, v: String) {
            append("const-string v$key, \"$k\"\n")
            append("const-string v$value, \"$v\"\n")
            append("invoke-interface {v$mapReg, v$key, v$value}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;\n")
            append("move-result-object v$tmp\n")
        }

        fun StringBuilder.putNull(mapReg: Int, k: String) {
            append("const-string v$key, \"$k\"\n")
            append("const/4 v$value, 0x0\n")
            append("invoke-interface {v$mapReg, v$key, v$value}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;\n")
            append("move-result-object v$tmp\n")
        }

        fun StringBuilder.putBoolean(mapReg: Int, k: String, v: Boolean) {
            append("const-string v$key, \"$k\"\n")
            append("const/4 v$value, ${if (v) "0x1" else "0x0"}\n")
            append("invoke-static {v$value}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;\n")
            append("move-result-object v$value\n")
            append("invoke-interface {v$mapReg, v$key, v$value}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;\n")
            append("move-result-object v$tmp\n")
        }

        fun StringBuilder.putLong(mapReg: Int, k: String, v: Long) {
            append("const-string v$key, \"$k\"\n")
            append("const-wide v$wideLo, 0x${v.toString(16)}L\n")
            append("invoke-static {v$wideLo, v$wideHi}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;\n")
            append("move-result-object v$value\n")
            append("invoke-interface {v$mapReg, v$key, v$value}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;\n")
            append("move-result-object v$tmp\n")
        }

        val smali = buildString {
            // entitlements = result["entitlements"]; all/active from it.
            append("const-string v$key, \"entitlements\"\n")
            append("invoke-interface {v$result, v$key}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;\n")
            append("move-result-object v$entitlements\n")
            append("check-cast v$entitlements, Ljava/util/Map;\n")
            append("const-string v$key, \"all\"\n")
            append("invoke-interface {v$entitlements, v$key}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;\n")
            append("move-result-object v$all\n")
            append("check-cast v$all, Ljava/util/Map;\n")
            append("const-string v$key, \"active\"\n")
            append("invoke-interface {v$entitlements, v$key}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;\n")
            append("move-result-object v$active\n")
            append("check-cast v$active, Ljava/util/Map;\n")

            for (id in ENTITLEMENT_IDS) {
                append("new-instance v$entry, Ljava/util/LinkedHashMap;\n")
                append("invoke-direct {v$entry}, Ljava/util/LinkedHashMap;-><init>()V\n")
                putString(entry, "identifier", id)
                putBoolean(entry, "isActive", true)
                putBoolean(entry, "willRenew", true)
                putString(entry, "periodType", "NORMAL")
                putLong(entry, "latestPurchaseDateMillis", PURCHASE_DATE_MILLIS)
                putString(entry, "latestPurchaseDate", PURCHASE_DATE)
                putString(entry, "originalPurchaseDate", PURCHASE_DATE)
                putLong(entry, "originalPurchaseDateMillis", PURCHASE_DATE_MILLIS)
                putString(entry, "expirationDate", EXPIRATION_DATE)
                putLong(entry, "expirationDateMillis", EXPIRATION_DATE_MILLIS)
                putString(entry, "store", "PLAY_STORE")
                putString(entry, "productIdentifier", PRODUCT_IDS.first())
                putNull(entry, "productPlanIdentifier")
                putBoolean(entry, "isSandbox", false)
                putNull(entry, "unsubscribeDetectedAt")
                putNull(entry, "unsubscribeDetectedAtMillis")
                putNull(entry, "billingIssueDetectedAt")
                putNull(entry, "billingIssueDetectedAtMillis")
                putString(entry, "ownershipType", "PURCHASED")
                putString(entry, "verification", "NOT_REQUESTED")

                append("const-string v$key, \"$id\"\n")
                append("invoke-interface {v$all, v$key, v$entry}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;\n")
                append("move-result-object v$tmp\n")
                append("const-string v$key, \"$id\"\n")
                append("invoke-interface {v$active, v$key, v$entry}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;\n")
                append("move-result-object v$tmp\n")
            }

            // activeSubscriptions / allPurchasedProductIdentifiers lists.
            for (listKey in listOf("activeSubscriptions", "allPurchasedProductIdentifiers")) {
                append("const-string v$key, \"$listKey\"\n")
                append("invoke-interface {v$result, v$key}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;\n")
                append("move-result-object v$list\n")
                append("check-cast v$list, Ljava/util/List;\n")
                for (productId in PRODUCT_IDS) {
                    append("const-string v$value, \"$productId\"\n")
                    append("invoke-interface {v$list, v$value}, Ljava/util/List;->add(Ljava/lang/Object;)Z\n")
                    append("move-result v$tmp\n")
                }
            }

            putString(result, "latestExpirationDate", EXPIRATION_DATE)
            putLong(result, "latestExpirationDateMillis", EXPIRATION_DATE_MILLIS)
        }

        method.addInstructions(returnIndex, smali)
    }
}
