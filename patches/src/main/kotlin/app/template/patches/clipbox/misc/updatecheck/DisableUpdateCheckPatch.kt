package app.template.patches.clipbox.misc.updatecheck

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.template.patches.clipbox.COMPATIBILITY_CLIPBOX
import app.template.patches.clipbox.shared.ForceUpdateScreenFingerprint

/** Disables ClipBox's force update check dialog. */
@Suppress("unused")
val disableUpdateCheckPatch = patch(
    name = "Disable Update Check",
    description = "Prevents the force update dialog from appearing on startup.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CLIPBOX)

    execute {
        ForceUpdateScreenFingerprint.method.returnEarly()
    }
}
