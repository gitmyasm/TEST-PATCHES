package app.template.patches.aptiplus

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly

/**
 * Suppresses APTI PLUS's force-update prompt.
 *
 * When the server says an update is required, LoginLandingActivity.gf(...)
 * shows either a Play in-app update flow or a non-cancelable "update" dialog.
 * This patch makes gf() return early, so neither the dialog nor the in-app
 * update request is triggered.
 *
 * The server's update decision is not changed — if an update is genuinely
 * required, online features may still refuse to work until you update. The
 * app simply stops forcing you to update before you can use it.
 */
@Suppress("unused")
val disableForceUpdatePatch = patch(
    name = "Disable Force Update",
    description = "Suppresses the force-update dialog and in-app-update prompt when the " +
        "server says a new version is required. The server-side update decision is not " +
        "changed — online features may still require a real update.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_APTI_PLUS)

    execute {
        ForceUpdateDialogFingerprint.method.returnEarly()
    }
}
