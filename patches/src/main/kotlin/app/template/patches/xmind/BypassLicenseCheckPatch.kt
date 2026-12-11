package app.template.patches.xmind

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.template.patches.xmind.COMPATIBILITY_XMIND
import app.template.patches.xmind.LicenseCheckFingerprint

/** Bypasses the PairIP Play license check. */
@Suppress("unused")
val bypassLicenseCheckPatch = patch(
    name = "Bypass Play License Check",
    description = "Disables the PairIP license check so the app no longer validates the Play license of the installation.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_XMIND)

    execute {
        LicenseCheckFingerprint.method.returnEarly()
    }
}
