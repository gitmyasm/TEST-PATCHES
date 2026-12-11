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
        val impl = method.implementation
            ?: throw PatchException("CustomerInfo mapper has no body")
        val instructions = impl.instructions
            ?: throw PatchException("CustomerInfo mapper has no instructions")
        val returnIndex = instructions.indexOfLast { it.opcode == Opcode.RETURN_OBJECT }
        if (returnIndex < 0) throw PatchException("CustomerInfo mapper return not found")
        val resultReg = (instructions[returnIndex] as? OneRegisterInstruction)?.registerA
            ?: throw PatchException("CustomerInfo mapper return register not found")

        // Method has .locals 9 (v0-v8). Pick temp registers excluding the result register.
        val temps = (0..8).filter { it != resultReg }.toList()
        if (temps.size < 5) throw PatchException("CustomerInfo mapper has too few registers")
        val key = temps[0]
        val scratch = temps[1]
        val ent = temps[2]
        val all = temps[3]
        val active = temps[4]
        val entry = temps[5]
        val result = resultReg

        fun StringBuilder.put(mapReg: Int, k: String, v: String) {
            append("const-string v$key, \"$k\"\n")
            append("const-string v$scratch, \"$v\"\n")
            append("invoke-interface {v$mapReg, v$key, v$scratch}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;\n")
            append("move-result-object v$key\n")
        }

        fun StringBuilder.putBool(mapReg: Int, k: String, v: Boolean) {
            append("const-string v$key, \"$k\"\n")
            append("const/4 v$scratch, ${if (v) "0x1" else "0x0"}\n")
            append("invoke-static {v$scratch}, Ljava/lang/Boolean;->valueOf(Z)Ljava/lang/Boolean;\n")
            append("move-result-object v$scratch\n")
            append("invoke-interface {v$mapReg, v$key, v$scratch}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;\n")
            append("move-result-object v$key\n")
        }

        fun StringBuilder.putNull(mapReg: Int, k: String) {
            append("const-string v$key, \"$k\"\n")
            append("const/4 v$scratch, 0x0\n")
            append("invoke-interface {v$mapReg, v$key, v$scratch}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;\n")
            append("move-result-object v$key\n")
        }

        val smali = buildString {
            // entitlements = result["entitlements"]
            append("const-string v$key, \"entitlements\"\n")
            append("invoke-interface {v$result, v$key}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;\n")
            append("move-result-object v$ent\n")
            append("check-cast v$ent, Ljava/util/Map;\n")

            // all = entitlements["all"]; active = entitlements["active"]
            append("const-string v$key, \"all\"\n")
            append("invoke-interface {v$ent, v$key}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;\n")
            append("move-result-object v$all\n")
            append("check-cast v$all, Ljava/util/Map;\n")
            append("const-string v$key, \"active\"\n")
            append("invoke-interface {v$ent, v$key}, Ljava/util/Map;->get(Ljava/lang/Object;)Ljava/lang/Object;\n")
            append("move-result-object v$active\n")
            append("check-cast v$active, Ljava/util/Map;\n")

            // entry = new LinkedHashMap()
            append("new-instance v$entry, Ljava/util/LinkedHashMap;\n")
            append("invoke-direct {v$entry}, Ljava/util/LinkedHashMap;-><init>()V\n")

            // entry fields
            put(entry, "identifier", "premium")
            putBool(entry, "isActive", true)
            putBool(entry, "willRenew", true)
            put(entry, "periodType", "NORMAL")
            put(entry, "store", "PLAY_STORE")
            put(entry, "productIdentifier", "com.temporary.email.pro.premium")
            putNull(entry, "productPlanIdentifier")
            putBool(entry, "isSandbox", false)
            putNull(entry, "unsubscribeDetectedAt")
            putNull(entry, "unsubscribeDetectedAtMillis")
            putNull(entry, "billingIssueDetectedAt")
            putNull(entry, "billingIssueDetectedAtMillis")
            put(entry, "ownershipType", "PURCHASED")
            put(entry, "verification", "NOT_REQUESTED")

            // all["premium"] = entry
            append("const-string v$key, \"premium\"\n")
            append("invoke-interface {v$all, v$key, v$entry}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;\n")
            append("move-result-object v$key\n")

            // active["premium"] = entry
            append("const-string v$key, \"premium\"\n")
            append("invoke-interface {v$active, v$key, v$entry}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;\n")
            append("move-result-object v$key\n")

            // activeSubscriptions = empty list
            append("const-string v$key, \"activeSubscriptions\"\n")
            append("invoke-static {}, Ljava/util/Collections;->emptyList()Ljava/util/List;\n")
            append("move-result-object v$scratch\n")
            append("invoke-interface {v$result, v$key, v$scratch}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;\n")
            append("move-result-object v$key\n")

            // allPurchasedProductIdentifiers = empty list
            append("const-string v$key, \"allPurchasedProductIdentifiers\"\n")
            append("invoke-static {}, Ljava/util/Collections;->emptyList()Ljava/util/List;\n")
            append("move-result-object v$scratch\n")
            append("invoke-interface {v$result, v$key, v$scratch}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;\n")
            append("move-result-object v$key\n")
        }

        method.addInstructions(returnIndex, smali)
    }
}
