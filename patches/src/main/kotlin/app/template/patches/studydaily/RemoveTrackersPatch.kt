package app.template.patches.studydaily

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly

private val TRACKER_PERMISSIONS = setOf(
    "com.android.vending.BILLING",
    "com.android.vending.CHECK_LICENSE",
    "com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE",
)

private val TRACKER_SERVICES = setOf(
    "com.google.android.gms.measurement.AppMeasurementService",
    "com.google.android.gms.measurement.AppMeasurementJobService",
    "com.google.firebase.sessions.SessionLifecycleService",
)

private val TRACKER_RECEIVERS = setOf(
    "com.google.android.gms.measurement.AppMeasurementReceiver",
)

private val TRACKER_PROVIDERS = setOf(
    "com.google.firebase.provider.FirebaseInitProvider",
)

/** Firebase Analytics / Crashlytics / Sessions collection switches, forced off. */
private val TRACKER_META_DATA = setOf(
    "firebase_analytics_collection_enabled",
    "firebase_crashlytics_collection_enabled",
    "google_analytics_adid_collection_enabled",
    "google_analytics_default_allow_ad_personalization_signals",
    "google_analytics_default_allow_analytics_storage",
)

/**
 * Remove Trackers for StudyDaily.
 *
 * Patches `FirebaseAnalytics.logEvent(HashMap)` to return early, stopping
 * analytics events from being dispatched to Firebase. Also removes Firebase
 * Analytics, Crashlytics, and Sessions components from the manifest so they
 * are never registered or started.
 *
 * Not changed: server-side analytics configuration, Firebase Remote Config,
 * crash reporting that occurs in native code (libapp.so), and any tracking
 * done by the Flutter/Dart layer directly.
 */
@Suppress("unused")
val removeTrackersPatch = patch(
    name = "Remove Trackers",
    description = "Stops Firebase Analytics event logging and removes Firebase Analytics, Crashlytics, and Sessions components from the manifest.\n\nNot changed: server-side analytics config, Firebase Remote Config, native crash reporting in libapp.so, and Dart-layer tracking.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_STUDYDAILY)

    execute {
        FirebaseAnalyticsLogEventFingerprint.method.returnEarly()

        editManifest {
            removePermissions(TRACKER_PERMISSIONS)
            removeComponents("service", TRACKER_SERVICES)
            removeComponents("receiver", TRACKER_RECEIVERS)
            removeComponents("provider", TRACKER_PROVIDERS)
            setMetaData(TRACKER_META_DATA, "false")
        }
    }
}
