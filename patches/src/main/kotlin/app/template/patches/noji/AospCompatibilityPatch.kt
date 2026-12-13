package app.template.patches.noji

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly

/**
 * Turns Pairip's signature and licensing checks into no-ops.
 *
 * `SignatureCheck.verifyIntegrity(Context)` and
 * `LicenseClient.checkLicense(Context)` are both `void` entry points that every
 * Pairip call site goes through, so replacing the whole method body with
 * `return-void` disables both checks regardless of where they are invoked from.
 * No instruction index is assumed, which is what made the previous version
 * break when the offsets shifted between builds.
 *
 * Pairip's own VM (`VMRunner`) and its native `pairipcore` library are left
 * untouched: the VM's startup program and the ~20 `VMRunner.invoke` call sites
 * in bundled libraries keep working, only the two Java enforcement points are
 * skipped.
 *
 * Not changed: the manifest (no components or permissions are removed), and any
 * integrity check the app performs outside `com.pairip`.
 */
@Suppress("unused")
val aospCompatibilityPatch = bytecodePatch(
    name = "AOSP Compatibility (No Google Services)",
    description = "Stubs Pairip's signature and licensing checks so Noji runs without a Play-signed package " +
        "or Play Store licensing. Does not remove ad or tracker components and does not affect premium checks.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_NOJI)

    execute {
        PairipSignatureCheckFingerprint.method.returnEarly()
        PairipLicenseCheckFingerprint.method.returnEarly()
    }
}
