package app.template.patches.studydaily

import app.morphe.patcher.Fingerprint

/**
 * Google Mobile Ads SDK initialiser.
 *
 * `MobileAds.a(Context, String)` is the obfuscated `MobileAds.initialize(Context, String)`.
 * It is the entry point that starts the AdMob/MASS ad SDK. Patching it to return early
 * prevents the ad SDK from initialising, so no ad requests are ever made.
 *
 * Verified in jadx (`MobileAds.a(Context, String)`) and smali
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
 * `FirebaseAnalytics.a(HashMap)` is the obfuscated `logEvent(HashMap)`. Patching it to
 * return early prevents analytics events from being dispatched to Firebase.
 *
 * Verified in jadx (`FirebaseAnalytics.a(HashMap)`) and smali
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
 * Pairip local installer check.
 *
 * `LicenseClient.performLocalInstallerCheck()` returns a boolean that Pairip uses to decide
 * whether the app was installed from the Play Store (`com.android.vending`). On re-signed or
 * sideloaded builds it returns false, which triggers the local-license-failure path and the
 * "download from Google Play" store prompt. Patching it to return true makes the local
 * installer check report success, sets `licenseCheckState = LOCAL_CHECK_OK`, and enables the
 * background licensing service so the error dialog is not shown on final failure.
 *
 * Verified in smali (`Lcom/pairip/licensecheck/LicenseClient;->performLocalInstallerCheck()Z`).
 */
object LicenseClientPerformLocalInstallerCheckFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "performLocalInstallerCheck",
    isStatic = false,
    returnType = "Z",
    parameters = emptyList(),
)

/**
 * Pairip licence-check local-pass gate.
 *
 * `LicenseClient.isLocalCheckPassed()` returns whether the local licence check passed.
 * Patching it to return true makes every local licence check report success.
 *
 * Verified in smali (`Lcom/pairip/licensecheck/LicenseClient;->isLocalCheckPassed()Z`).
 */
object LicenseClientIsLocalCheckPassedFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "isLocalCheckPassed",
    isStatic = true,
    returnType = "Z",
    parameters = emptyList(),
)

/**
 * RevenueCat EntitlementInfo.toMap() serialiser.
 *
 * `lg8.n(EntitlementInfo)` converts an EntitlementInfo into a Map with an `"isActive"`
 * entry from the real `EntitlementInfo.isActive` field. The caller (`CustomerInfo.toMap()`)
 * posts this map to the Flutter layer via `Purchases-CustomerInfoUpdated`, and Dart reads
 * `"isActive"` to decide whether premium is unlocked.
 *
 * Verified in jadx (`lg8.n(az0)` creates `do2("isActive", Boolean.valueOf(az0Var.b))`) and
 * smali (`Llg8;->n(Laz0;)Ljava/util/Map;` reads `Laz0;->b:Z` at the `isActive` do2
 * construction, returns the Map in v0).
 */
object EntitlementInfoToMapFingerprint : Fingerprint(
    definingClass = "Llg8;",
    name = "n",
    isStatic = true,
    returnType = "Ljava/util/Map;",
    parameters = listOf("Laz0;"),
)

/**
 * RevenueCat CustomerInfo.toMap() serialiser (xv.m case 1).
 *
 * `xv.m(Object)` is the coroutine continuation that builds the CustomerInfo map sent to
 * the Flutter layer via `Purchases-CustomerInfoUpdated`. Case 1 handles `bl0` (CustomerInfo)
 * and builds `entitlements.active` from `bz0.c` (active entitlements). Since a non-subscribing
 * user has no entitlements, `lg8.n()` is never called and the existing `isActive` patch
 * never fires. This fingerprint targets `CustomerInfo.toMap()` so we can inject a fake
 * `"premium"` entitlement into the `active` map.
 *
 * Verified in jadx (`xv.m` case 1 iterates `bz0Var.c.entrySet()` calling `lg8.n()` on each
 * az0, then wraps the result in `do2("active", linkedHashMap2)`) and smali
 * (`Lxv;->m(Ljava/lang/Object;)Ljava/lang/Object;` case `:pswitch_5` checks `Lbl0;`,
 * reads `Lbz0;->c`, loops calling `Llg8;->n`, then creates `do2("active", ...)`).
 */
object CustomerInfoToMapFingerprint : Fingerprint(
    definingClass = "Lxv;",
    name = "m",
    isStatic = false,
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/Object;"),
)
