package app.template.patches.clipbox.misc.rootchecks

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.template.patches.clipbox.COMPATIBILITY_CLIPBOX
import app.template.patches.clipbox.shared.RootDetectionFingerprint
import app.template.patches.clipbox.shared.SignatureHashFingerprint
import app.template.patches.clipbox.shared.TamperCheckFingerprint

/** Bypasses ClipBox's root detection, signature verification, and tamper checks. */
@Suppress("unused")
val disableRootChecksPatch = patch(
    name = "Disable Root Checks",
    description = "Bypasses root detection, signature hash verification, and tamper checks.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CLIPBOX)

    execute {
        RootDetectionFingerprint.method.returnEarly(false)
        SignatureHashFingerprint.method.returnEarly(true)
        TamperCheckFingerprint.method.returnEarly(false)
    }
}
