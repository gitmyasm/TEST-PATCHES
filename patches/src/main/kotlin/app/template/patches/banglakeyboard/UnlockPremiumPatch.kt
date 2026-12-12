package app.template.patches.banglakeyboard

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.FiveRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference
import com.android.tools.smali.dexlib2.iface.reference.StringReference

/**
 * Unlocks Bangla Keyboard premium features that are decided locally.
 *
 * The central premium getter always reports premium. The stored entitlement
 * flag is also forced true when it is read at startup and when purchase
 * results are persisted, so the local state stays unlocked after a sync.
 * Purchases and any server-side account features are not affected.
 */
@Suppress("unused")
val unlockPremiumPatch = patch(
    name = "Unlock Premium",
    description = "Unlocks Bangla Keyboard premium features that are checked locally.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_BANGLA_KEYBOARD)

    execute {
        // Central choke points: premium getter and subscription state.
        PremiumGetterFingerprint.method.returnEarly(true)
        PremiumSubscriptionFingerprint.method.returnEarly(true)

        forceStoredEntitlementTrueAtInit()
        forcePremiumFlowTrueOnPersist()
        forceStoredEntitlementTrueOnPersist()
    }
}

/** Forces the `pref_manglish` read in the billing constructor to true. */
private fun forceStoredEntitlementTrueAtInit() {
    val method = BillingEntitlementFingerprint.method
    val instructions = method.implementation?.instructions
        ?: throw PatchException("Billing constructor has no body")

    // Find the SharedPreferences.getBoolean("pref_manglish", ...) call.
    val keyIndex = instructions.indexOfFirst { instruction ->
        (instruction as? ReferenceInstruction)?.reference is StringReference &&
            ((instruction as ReferenceInstruction).reference as StringReference).string == "pref_manglish"
    }
    if (keyIndex < 0) throw PatchException("pref_manglish key not found in billing constructor")

    val getIndex = (keyIndex until instructions.size).firstOrNull { index ->
        val reference = (instructions[index] as? ReferenceInstruction)?.reference as? MethodReference
        reference?.definingClass == "Landroid/content/SharedPreferences;" && reference.name == "getBoolean"
    } ?: throw PatchException("getBoolean call not found in billing constructor")

    if (getIndex + 1 >= instructions.size || instructions[getIndex + 1].opcode != Opcode.MOVE_RESULT) {
        throw PatchException("getBoolean result not found in billing constructor")
    }

    val resultInstruction = instructions[getIndex + 1] as? OneRegisterInstruction
        ?: throw PatchException("getBoolean result register not found in billing constructor")

    method.replaceInstruction(
        getIndex + 1,
        "const/4 v${resultInstruction.registerA}, 0x1",
    )
}

/** Forces the premium flow value set during purchase processing to true. */
private fun forcePremiumFlowTrueOnPersist() {
    val method = BillingProcessPurchasesFingerprint.method
    val instructions = method.implementation?.instructions
        ?: throw PatchException("Billing purchase processing has no body")

    val setIndex = instructions.indexOfFirst { instruction ->
        val reference = (instruction as? ReferenceInstruction)?.reference as? MethodReference
        reference?.definingClass == "Lzv/w0;" && reference.name == "j"
    }
    if (setIndex < 0) throw PatchException("premium flow setter not found in purchase processing")

    val setInstruction = instructions[setIndex] as? FiveRegisterInstruction
        ?: throw PatchException("premium flow setter registers not found in purchase processing")

    method.addInstructions(
        setIndex,
        "sget-object v${setInstruction.registerE}, Ljava/lang/Boolean;->TRUE:Ljava/lang/Boolean;",
    )
}

/** Forces the `pref_manglish` write in purchase processing to true. */
private fun forceStoredEntitlementTrueOnPersist() {
    val method = BillingProcessPurchasesFingerprint.method
    val instructions = method.implementation?.instructions
        ?: throw PatchException("Billing purchase processing has no body")

    val keyIndex = instructions.indexOfFirst { instruction ->
        (instruction as? ReferenceInstruction)?.reference is StringReference &&
            ((instruction as ReferenceInstruction).reference as StringReference).string == "pref_manglish"
    }
    if (keyIndex < 0) throw PatchException("pref_manglish key not found in purchase processing")

    val putIndex = (keyIndex until instructions.size).firstOrNull { index ->
        val reference = (instructions[index] as? ReferenceInstruction)?.reference as? MethodReference
        reference?.definingClass == "Landroid/content/SharedPreferences\$Editor;" && reference.name == "putBoolean"
    } ?: throw PatchException("putBoolean call not found in purchase processing")

    val putInstruction = instructions[putIndex] as? FiveRegisterInstruction
        ?: throw PatchException("putBoolean registers not found in purchase processing")

    method.addInstructions(
        putIndex,
        "const/4 v${putInstruction.registerE}, 0x1",
    )
}
