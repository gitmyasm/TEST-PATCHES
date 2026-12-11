package app.template.patches.clipbox.trackers

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.template.patches.clipbox.COMPATIBILITY_CLIPBOX
import app.template.patches.clipbox.shared.AdProxyStartFingerprint
import app.template.patches.clipbox.shared.DeviceReportFingerprint
import app.template.patches.clipbox.shared.TrackerFetchFingerprint

/** Disables ClipBox's tracking, analytics, and device reporting components. */
@Suppress("unused")
val disableTrackersPatch = patch(
    name = "Remove Trackers",
    description = "Disables tracker fetch, device reporting, and ad proxy startup.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CLIPBOX)

    execute {
        TrackerFetchFingerprint.method.returnEarly()
        DeviceReportFingerprint.method.returnEarly()
        AdProxyStartFingerprint.method.returnEarly()
    }
}
