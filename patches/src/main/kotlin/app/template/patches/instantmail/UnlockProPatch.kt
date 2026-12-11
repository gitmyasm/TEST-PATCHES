package app.template.patches.instantmail

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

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

        // Method has .locals 9 (v0-v8). resultRegister is one of them.
        // Reserve result register + v0..v8 excluding it.
        val availableRegs = (0..8).filter { it != resultRegister }.toList()
        if (availableRegs.size < 6) {
            throw PatchException("CustomerInfo mapper has too few registers (need 6, have ${availableRegs.size})")
        }
        // Assign: key=0, value=1, entitlements=2, all=3, active=4, entry=5
        val key = availableRegs[0]
        val value = availableRegs[1]
        val entitlements = availableRegs[2]
        val all = availableRegs[3]
        val active = availableRegs[4]
        val entry = availableRegs[5]
        val result = resultRegister

        fun StringBuilder.putString(mapReg: Int, k: String, v: String) {
            append("const-string v$key, \"$k\"\n")
            append("const-string v$value, \"$v\"\n")
            append("invoke-interface {v$mapReg, v$key, v$value}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;\n")
            append("move-result-object v$key\n")  // reuse key as tmp
        }

        fun StringBuilder.putNull(mapReg: Int, k: String) {
            append("const-string v$key, \"$k\"\n")
            append("const/4 v$value, 0x0\n")
            append("invoke-interface {v$mapReg, v$key, v$value}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;\n")
            append("move-result-object v$key\n")
        }

        fun StringBuilder.putBoolean(mapReg: Int, k: String, v: Boolean) {
            append("const-string v$key, \"$k\"\n")
            append("const/4 v$value, ${if (v) "0x1" else "0x0"}\n")
            append("invoke-static {v$value}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;\n")
            append("move-result-object v$value\n")
            append("invoke-interface {v$mapReg, v$key, v$value}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;\n")
            append("move-result-object v$key\n")
        }

        fun StringBuilder.putLong(mapReg: Int, k: String, v: Long) {
            append("const-string v$key, \"$k\"\n")
            // Use value and next register for wide (value+1)
            val wideHi = (value + 1) % 9
            if (wideHi == result || wideHi == key) {
                // skip result and key
            }
            append("const-wide v$value, 0x${v.toString(16)}L\n")
            append("invoke-static {v$value, v$wideHi}, Ljava/lang/Long;->valueOf(J)Ljava/lang/Long;\n")
            append("move-result-object v$value\n")
            append("invoke-interface {v$mapReg, v$key, v$value}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;\n")
            append("move-result-object v$key\n")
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

            // Entitlement IDs: just the most likely ones
            for (id in listOf("premium", "pro", "instant_mail_pro")) {
                append("new-instance v$entry, Ljava/util/LinkedHashMap;\n")
                append("invoke-direct {v$entry}, Ljava/util/LinkedHashMap;-><init>()V\n")
                putString(entry, "identifier", id)
                putBoolean(entry, "isActive", true)
                putBoolean(entry, "willRenew", true)
                putString(entry, "periodType", "NORMAL")
                putLong(entry, "latestPurchaseDateMillis", 0x18cc251f400L)
                putString(entry, "latestPurchaseDate", "2024-01-01T00:00:00.000Z")
                putString(entry, "originalPurchaseDate", "2024-01-01T00:00:00.000Z")
                putLong(entry, "originalPurchaseDateMillis", 0x18cc251f400L)
                putString(entry, "expirationDate", "2099-12-31T23:59:59.000Z")
                putLong(entry, "expirationDateMillis", 0x3bb2cc3d418L)
                putString(entry, "store", "PLAY_STORE")
                putString(entry, "productIdentifier", "com.temporary.email.pro.premium")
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
                append("move-result-object v$key\n")
                append("const-string v$key, \"$id\"\n")
                append("invoke-interface {v$active, v$key, v$entry}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;\n")
                append("move-result-object v$key\n")
            }

            // activeSubscriptions / allPurchasedProductIdentifiers lists.
            for (listKey in listOf("activeSubscriptions", "allPurchasedProductIdentifiers")) {
                append("const-string v$key, \"$listKey\"\n")
                append("invoke-interface {v$result, v$key}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;\n")
                append("move-result-object v$entitlements\n")  // reuse entitlements as list tmp
                append("check-cast v$entitlements, Ljava/util/List;\n")
                for (productId in listOf("com.temporary.email.pro.premium", "rc_monthly")) {
                    append("const-string v$value, \"$productId\"\n")
                    append("invoke-interface {v$entitlements, v$value}, Ljava/util/List;->add(Ljava/lang/Object;)Z\n")
                    append("move-result v$key\n")
                }
            }

            putString(result, "latestExpirationDate", "2099-12-31T23:59:59.000Z")
            putLong(result, "latestExpirationDateMillis", 0x3bb2cc3d418L)
        }

        method.addInstructions(returnIndex, smali)
    }
}
