package app.template.patches.aptiplus

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly

/**
 * Disables APTI PLUS's offline-download expiry.
 *
 * Organisations can set `offlineCheckMaxHours` on the server; the app then
 * deletes downloaded content once that window elapses while offline, and takes
 * a heavier logout path that wipes offline content. Every enforcement site
 * reads through `DataManager.getOfflineCheckMaxHours()`:
 *   - offline download manager (state check + deletion)
 *   - OfflineDownloadActivity expiry flag
 *   - setUserAsLoggedOut() → offline-deletion branch
 *
 * Forcing the getter to return 0 disables all three at once. Downloaded
 * content is no longer auto-deleted while offline.
 *
 * The server-side setting is not changed — if the org later configures a real
 * limit, the app simply ignores it on this device.
 */
@Suppress("unused")
val disableOfflineExpiryPatch = patch(
    name = "Disable Offline-download Expiry",
    description = "Stops the app from auto-deleting downloaded content after the " +
        "offline check window, and avoids the offline-deletion logout path. " +
        "The server-side offline limit is not changed.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_APTI_PLUS)

    execute {
        OfflineCheckMaxHoursFingerprint.method.returnEarly(0L)
    }
}
