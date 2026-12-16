package app.template.patches.aptiplus

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly

/**
 * Disables APTI PLUS's blocked-packages check during video / live playback.
 *
 * The server sends a list of blocked packages (`GET /v2/blockedPackages` —
 * typically screen recorders / sharing apps). Every fetch result funnels
 * through `m.xd(ArrayList)`, which writes it to SharedPreferences; every
 * player (live sessions, HMS classes, ExoPlayer, YT player, CMS webview) then
 * reads that list and blocks matching installed apps.
 *
 * Making `m.xd()` return early means nothing is ever stored, so the players
 * read an empty / null list and the check never matches.
 *
 * The server's blocked-packages list is not changed — the app simply never
 * receives or stores it on this device.
 */
@Suppress("unused")
val disableBlockedPackagesPatch = patch(
    name = "Disable Blocked-packages Check",
    description = "Stops the app from storing the server's blocked-packages list, " +
        "so video and live playback no longer checks for matching installed apps " +
        "(e.g. screen recorders). The server-side list is not changed.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_APTI_PLUS)

    execute {
        BlockedPackagesStoreFingerprint.method.returnEarly()
    }
}
