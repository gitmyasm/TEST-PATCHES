package app.template.patches.instantmail

import app.morphe.patcher.patch.patch

private val TRACKER_PERMISSIONS = setOf(
    "com.google.android.finsky.permission.BIND_GET_INSTALL_REFERRER_SERVICE",
)

private val TRACKER_SERVICES = setOf(
    "com.google.android.datatransport.runtime.backends.TransportBackendDiscovery",
    "com.google.android.datatransport.runtime.scheduling.jobscheduling.JobInfoSchedulerService",
    "com.google.android.gms.measurement.AppMeasurementJobService",
    "com.google.android.gms.measurement.AppMeasurementService",
)

private val TRACKER_RECEIVERS = setOf(
    "com.google.android.datatransport.runtime.scheduling.jobscheduling.AlarmManagerSchedulerBroadcastReceiver",
    "com.google.android.gms.measurement.AppMeasurementReceiver",
)

private val TRACKER_PROVIDERS = setOf(
    "io.invertase.firebase.crashlytics.ReactNativeFirebaseCrashlyticsInitProvider",
)

/** Google Analytics / Firebase Analytics collection switches, forced off. */
private val TRACKER_META_DATA = setOf(
    "firebase_analytics_collection_enabled",
    "google_analytics_adid_collection_enabled",
    "google_analytics_automatic_screen_reporting_enabled",
    "google_analytics_default_allow_ad_personalization_signals",
    "google_analytics_default_allow_ad_storage",
    "google_analytics_default_allow_ad_user_data",
    "google_analytics_default_allow_analytics_storage",
    "google_analytics_ssaid_collection_enabled",
    "firebase_crashlytics_collection_enabled",
)

/** Removes analytics, install-referrer, crash, and diagnostics components from Instant Mail. */
@Suppress("unused")
val removeInstantMailTrackersPatch = patch(
    name = "Remove Trackers",
    description = "Removes analytics, install-referrer, crash, and diagnostics components from Instant Mail.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_INSTANT_MAIL)

    execute {
        editManifest {
            removePermissions(TRACKER_PERMISSIONS)
            removeComponents("service", TRACKER_SERVICES)
            removeComponents("receiver", TRACKER_RECEIVERS)
            removeComponents("provider", TRACKER_PROVIDERS)
            setMetaData(TRACKER_META_DATA, "false")
            setMetaData(setOf("firebase_analytics_collection_deactivated"), "true")
        }
    }
}
