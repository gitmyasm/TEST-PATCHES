package app.template.patches.bangladictionary

import app.morphe.patcher.patch.patch

private val TRACKER_PERMISSIONS = setOf(
    "com.google.android.gms.permission.AD_ID",
    "android.permission.ACCESS_ADSERVICES_AD_ID",
    "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
    "android.permission.ACCESS_ADSERVICES_TOPICS",
)

private val TRACKER_SERVICES = setOf(
    "com.google.android.datatransport.runtime.backends.TransportBackendDiscovery",
    "com.google.android.datatransport.runtime.scheduling.jobscheduling.JobInfoSchedulerService",
)

private val TRACKER_RECEIVERS = setOf(
    "com.google.android.datatransport.runtime.scheduling.jobscheduling.AlarmManagerSchedulerBroadcastReceiver",
)

/**
 * Remove Trackers for Bangla Dictionary.
 *
 * Removes Firebase Data Transport components from the manifest so they are never registered
 * or started, and strips advertising-ID and ad-services permissions so the app cannot access
 * the advertising ID or ad topics/attribution APIs.
 *
 * Not changed: server-side analytics configuration, crash reporting in native code, and any
 * tracking done by the ad SDKs (AppLovin MAX, Google UMP) themselves — those are covered by
 * the Remove Ads patch.
 */
@Suppress("unused")
val removeTrackersPatch = patch(
    name = "Remove Trackers",
    description = "Removes Firebase Data Transport components from the manifest and strips advertising-ID and ad-services permissions.\n\nNot changed: server-side analytics config, native crash reporting, and tracking done by the ad SDKs themselves (covered by Remove Ads).",
    default = false,
) {
    compatibleWith(COMPATIBILITY_BANGLA_DICTIONARY)

    execute {
        editManifest {
            removePermissions(TRACKER_PERMISSIONS)
            removeComponents("service", TRACKER_SERVICES)
            removeComponents("receiver", TRACKER_RECEIVERS)
        }
    }
}
