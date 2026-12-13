package app.template.patches.noji

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly

/**
 * Turns Pairip's signature check, licensing check and VM entry point into no-ops.
 *
 * `SignatureCheck.verifyIntegrity(Context)` and
 * `LicenseClient.checkLicense(Context)` are the two Java enforcement points the
 * Pairip VM calls into; both are `void`, so the whole body is replaced with
 * `return-void`.
 *
 * `VMRunner.invoke(String, Object[])` is the Java gateway to the native VM. It
 * returns `null` immediately, which leaves `executeVM` — the only `native` method
 * — unreachable. This is the same net effect as shipping a replacement native
 * library that no-ops `executeVM`, but it needs no native code at all. The
 * library itself is still loaded by `VMRunner.<clinit>` (it ships in the
 * `arm64_v8a` split), so nothing throws `UnsatisfiedLinkError`.
 *
 * No instruction index is hardcoded: the two stubs are whole-method replacements
 * and the VM stub writes its two instructions and nops the remainder of whatever
 * body the build happens to contain.
 *
 * Not changed: the manifest (no components or permissions removed), Pairip's
 * asset programs, and any integrity check the app performs outside `com.pairip`.
 */
@Suppress("unused")
val aospCompatibilityPatch = bytecodePatch(
    name = "AOSP Compatibility (No Google Services)",
    description = "Neuters Pairip's signature check, licensing check and native VM entry point so Noji runs " +
        "without a Play-signed package. Does not remove ad or tracker components and does not affect premium checks.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_NOJI)

    execute {
        PairipSignatureCheckFingerprint.method.returnEarly()
        PairipLicenseCheckFingerprint.method.returnEarly()
        neuterVmEntryPoint()
    }
}

/**
 * Makes `VMRunner.invoke` return `null` and removes the rest of its body.
 *
 * `v0` is used for the null constant: the method declares six locals, so it is
 * part of the frame and never aliases the incoming `p0`/`p1` arguments.
 */
private fun neuterVmEntryPoint() {
    val implementation = PairipVmInvokeFingerprint.method.implementation
        ?: throw PatchException("VMRunner.invoke has no body")

    val instructionCount = implementation.instructions.size
    if (instructionCount < 2) {
        throw PatchException("VMRunner.invoke has an unexpected body of $instructionCount instructions")
    }

    implementation.replaceInstruction(0, "const/4 v0, 0x0")
    implementation.replaceInstruction(1, "return-object v0")
    for (index in 2 until instructionCount) {
        implementation.replaceInstruction(index, "nop")
    }
}
