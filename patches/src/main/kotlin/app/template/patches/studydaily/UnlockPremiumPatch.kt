package app.template.patches.studydaily

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.instruction.StringReference

private fun guard(ok: Boolean, message: String) {
    if (!ok) throw PatchException("StudyDaily premium unlock structural check failed: $message")
}

/**
 * Unlock Premium for StudyDaily.
 *
 * StudyDaily is a Flutter app whose premium entitlement is managed by RevenueCat. The
 * entitlement state is serialised to a Map by `xv.m()` (CustomerInfo.toMap(), case 1 for
 * `bl0`/CustomerInfo) and sent to the Dart layer via a `Purchases-CustomerInfoUpdated`
 * event. Dart reads `entitlements.active["premium"].isActive` to decide whether premium
 * features are unlocked.
 *
 * A non-subscribing user has no entitlements at all, so `lg8.n()` (EntitlementInfo.toMap)
 * is never called and the old `isActive` patch never fires. Instead, this patch targets
 * `CustomerInfo.toMap()` and injects a fake `"premium"` entry into the `entitlements.active`
 * map just before it is wrapped and sent to Flutter. This makes the Dart layer see an active
 * premium entitlement, unlocking premium features and stopping the upgrade prompt on launch.
 *
 * Verified target in smali (`Lxv;->m(Ljava/lang/Object;)Ljava/lang/Object;` case `:pswitch_5`
 * checks `Lbl0;`, reads `Lbz0;->c`, loops calling `Llg8;->n`, then creates `do2("active", ...)`).
 * At the injection point `v12` holds the `entitlements.active` LinkedHashMap and `.locals 50`
 * leaves v16–v18 free.
 *
 * Not changed: server-side entitlements, RevenueCat remote configuration, receipt
 * validation, or any feature the backend authorises independently of the local
 * entitlement state. Does not create a purchase or change account state.
 */
@Suppress("unused")
val unlockPremiumPatch = patch(
    name = "Unlock Premium",
    description = "Unlocks StudyDaily premium by injecting a fake \"premium\" entitlement into CustomerInfo.toMap()'s entitlements.active map, sent to the Flutter layer via Purchases-CustomerInfoUpdated. This stops the upgrade prompt on launch and unlocks premium features decided locally.\n\nNot changed: server-side entitlements, RevenueCat remote config, receipt validation, or backend-authorised features. Does not create a purchase or change account state.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_STUDYDAILY)

    execute {
        val method = CustomerInfoToMapFingerprint.method
        val instructions = method.implementation?.instructions
            ?: throw PatchException("CustomerInfo.toMap has no body")

        // Find the const-string "active" that marks entitlements.active map creation.
        // At this point v12 holds the entitlements.active LinkedHashMap.
        val activeIndex = instructions.indexOfFirst { instr ->
            (instr.opcode == Opcode.CONST_STRING || instr.opcode == Opcode.CONST_STRING_JUMBO) &&
                (instr as? ReferenceInstruction)?.reference as? StringReference?.string == "active"
        } ?: throw PatchException('const-string "active" not found in CustomerInfo.toMap')

        method.addInstructions(
            activeIndex,
            """
            new-instance v16, Ljava/util/LinkedHashMap;
            invoke-direct {v16}, Ljava/util/LinkedHashMap;-><init>()V

            const-string v17, "isActive"
            sget-object v18, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
            invoke-interface {v16, v17, v18}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

            const-string v17, "identifier"
            const-string v18, "premium"
            invoke-interface {v16, v17, v18}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

            const-string v17, "willRenew"
            sget-object v18, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;
            invoke-interface {v16, v17, v18}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

            const-string v17, "periodType"
            const-string v18, "annual"
            invoke-interface {v16, v17, v18}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

            const-string v17, "store"
            const-string v18, "play_store"
            invoke-interface {v16, v17, v18}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;

            const-string v17, "premium"
            invoke-interface {v12, v17, v16}, Ljava/util/Map;->put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;
            """.trimIndent(),
        )
    }
}
