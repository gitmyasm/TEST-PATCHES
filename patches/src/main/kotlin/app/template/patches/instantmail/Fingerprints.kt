package app.template.patches.instantmail

import app.morphe.patcher.Fingerprint

/**
 * Shared entry point for every react-native-google-mobile-ads full-screen
 * format (interstitial, rewarded, rewarded interstitial and app open).
 * All four native modules extend this class and load through [load].
 */
object FullScreenAdLoadFingerprint : Fingerprint(
    definingClass = "Lio/invertase/googlemobileads/ReactNativeGoogleMobileAdsFullScreenAdModule;",
    name = "load",
    isStatic = false,
    returnType = "V",
    parameters = listOf(
        "I",
        "Ljava/lang/String;",
        "Lcom/facebook/react/bridge/ReadableMap;",
    ),
)

/** Banner ads are loaded through the GMS AdView base class. */
object BannerAdLoadFingerprint : Fingerprint(
    definingClass = "Lcom/google/android/gms/ads/BaseAdView;",
    name = "loadAd",
    isStatic = false,
    returnType = "V",
    parameters = listOf("Lcom/google/android/gms/ads/AdRequest;"),
)

/** Native ads are loaded through the Invertase native-ads module. */
object NativeAdLoadFingerprint : Fingerprint(
    definingClass = "Lio/invertase/googlemobileads/ReactNativeGoogleMobileAdsNativeModule;",
    name = "load",
    isStatic = false,
    returnType = "V",
    parameters = listOf(
        "Ljava/lang/String;",
        "Lcom/facebook/react/bridge/ReadableMap;",
        "Lcom/facebook/react/bridge/Promise;",
    ),
)

/** RevenueCat entitlement activity flag read by the hybrid-common mapper. */
object EntitlementIsActiveFingerprint : Fingerprint(
    definingClass = "Lcom/revenuecat/purchases/EntitlementInfo;",
    name = "getIsActive",
    isStatic = false,
    returnType = "Z",
    parameters = emptyList(),
)

/**
 * Converts the native RevenueCat CustomerInfo into the map that is handed
 * to the JavaScript layer. This is the boundary where the app's JS premium
 * checks read entitlement state from.
 */
object CustomerInfoMapFingerprint : Fingerprint(
    definingClass = "Lcom/revenuecat/purchases/hybridcommon/mappers/CustomerInfoMapperKt;",
    name = "map",
    isStatic = true,
    returnType = "Ljava/util/Map;",
    parameters = listOf("Lcom/revenuecat/purchases/CustomerInfo;"),
)
