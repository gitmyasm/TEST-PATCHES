package app.template.patches.studydaily

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction

private fun guard(ok: Boolean, message: String) {
    if (!ok) throw PatchException("StudyDaily premium unlock structural check failed: $message")
}

/**
 * Unlock Premium for StudyDaily.
 *
 * StudyDaily is a Flutter app whose premium entitlement is managed by RevenueCat. The
 * entitlement state is serialised to a Map by `lg8.n(EntitlementInfo)` and sent to the
 * Dart layer via a `Purchases-CustomerInfoUpdated` event. Dart reads `"isActive"` from
 * this map to decide whether premium features are unlocked.
 *
 * This patch injects `map.put("isActive", Boolean.TRUE)` just before the method returns
 * the Map, so every entitlement reports itself as active. This unlocks premium features
 * that are decided locally.
 *
 * Verified target in smali (`Llg8;->n(Laz0;)Ljava/util/Map;` returns the Map in v0,
 * `.locals 24`, v1 and v2 free at the return point).
 *
 * Not changed: server-side entitlements, RevenueCat remote configuration, receipt
 * validation, or any feature the backend authorises independently of the local
 * entitlement state. Does not create a purchase or change account state.
 */
@Suppress("unused")
val unlockPremiumPatch = patch(
    name = "Unlock Premium",
    description = "Unlocks StudyDaily premium by making RevenueCat's EntitlementInfo.toMap() always report isActive=true.\n\nNot changed: server-side entitlements, RevenueCat remote config, receipt validation, or backend-authorised features. Does not create a purchase or change account state.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_STUDYDAILY)

    execute {
        val method = EntitlementInfoToMapFingerprint.method
        val instructions = method.implementation?.instructions
            ?: throw PatchException("EntitlementInfoToMap has no body")

        val returnIndex = instructions.indexOfLast { it.opcode == Opcode.RETURN_OBJECT }
            ?: throw PatchException("RETURN_OBJECT not found in EntitlementInfoToMap")

        val returnInstruction = instructions[returnIndex] as? OneRegisterInstruction
            ?: throw PatchException("RETURN_OBJECT is not a one-register instruction")

        guard(returnInstruction.registerA == 0, "RETURN_OBJECT register is not v0 (the Map)")

        method.addInstructions(
            returnIndex,
            """
            const-string v1, "isActive"
            sget-object v2, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
            invoke-virtual {v0, v1, v2}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
            """.trimIndent(),
        )
    }
}
