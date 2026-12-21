package app.template.patches.studydaily

import app.morphe.patcher.Fingerprint

/**
 * Google Mobile Ads SDK initialiser.
 *
 * `MobileAds.initialize(Context, String)` is the entry point that starts the
 * AdMob/MASS ad SDK. Patching it to return early prevents the ad SDK from
 * initialising, so no ad requests are ever made.
 *
 * Verified in both jadx (`MobileAds.a(Context, String)`) and smali
 * (`Lcom/google/android/gms/ads/MobileAds;->a(Landroid/content/Context;Ljava/lang/String;)V`).
 */
object MobileAdsInitializeFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/ads/MobileAds;",
    name = "a",
    isStatic = true,
    returnType = "V",
    parameters = listOf("Landroid/content/Context;", "Ljava/lang/String;"),
)

/**
 * Firebase Analytics event logger.
 *
 * `FirebaseAnalytics.a(HashMap)` is the obfuscated `logEvent` method. Patching
 * it to return early prevents analytics events from being dispatched to Firebase.
 *
 * Verified in both jadx (`FirebaseAnalytics.a(HashMap)`) and smali
 * (`Lcom/google/firebase/analytics/FirebaseAnalytics;->a(Ljava/util/HashMap;)V`).
 */
object FirebaseAnalyticsLogEventFingerprint : Fingerprint(
    definingClass = "Lcom/google/firebase/analytics/FirebaseAnalytics;",
    name = "a",
    isStatic = false,
    returnType = "V",
    parameters = listOf("Ljava/util/HashMap;"),
)

/**
 * Pairip licence-check local-pass gate.
 *
 * `LicenseClient.isLocalCheckPassed()` returns a boolean that Pairip uses to
 * decide whether the Play licensing check passed. On re-signed/sideloaded
 * builds it normally returns false, triggering store prompts and licence errors.
 * Patching it to return true makes every local licence check report success.
 *
 * Verified in smali
 * (`Lcom/pairip/licensecheck/LicenseClient;->isLocalCheckPassed()Z`).
 */
object LicenseClientIsLocalCheckPassedFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "isLocalCheckPassed",
    isStatic = true,
    returnType = "Z",
    parameters = emptyList(),
)
