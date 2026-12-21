package app.template.patches.bangladictionary

import app.morphe.patcher.Fingerprint

/**
 * AppLovin MAX SDK initialiser.
 *
 * `AppLovinSdk.initialize(AppLovinSdkInitializationConfiguration, SdkInitializationListener)`
 * is the entry point that starts the AppLovin MAX ad SDK. Patching it to return early
 * prevents the ad SDK from initialising, so no ad requests are ever made.
 *
 * Verified in jadx (`sd.a(Context, String, rd)` calls `AppLovinSdk.getInstance(context).initialize(...)`) and
 * smali (`Lcom/applovin/sdk/AppLovinSdk;->initialize(Lcom/applovin/sdk/AppLovinSdkInitializationConfiguration;Lcom/applovin/sdk/AppLovinSdk$SdkInitializationListener;)V`).
 */
object AppLovinSdkInitializeFingerprint : Fingerprint(
    definingClass = "Lcom/applovin/sdk/AppLovinSdk;",
    name = "initialize",
    isStatic = false,
    returnType = "V",
    parameters = listOf(
        "Lcom/applovin/sdk/AppLovinSdkInitializationConfiguration;",
        "Lcom/applovin/sdk/AppLovinSdk\$SdkInitializationListener;",
    ),
)

/**
 * Bangla Dictionary premium check.
 *
 * `ii2.x(SharedPreferences)` reads the `"remove_ads"` key (stored as base64 `cmVtb3ZlX2Fkcw==`)
 * from SharedPreferences. When true, the app treats premium as active: it hides the "Remove Ads"
 * menu item, skips the ad-confession dialog, and suppresses ad display.
 *
 * Patching it to return `true` makes the app always report premium as active.
 *
 * Verified in jadx (`ii2.x(sharedPreferences)` returns `sharedPreferences.getBoolean(wu.i, false)` where `wu.i = Base64("remove_ads")`) and
 * smali (`Lii2;->x(Landroid/content/SharedPreferences;)Z`).
 */
object II2XPremiumCheckFingerprint : Fingerprint(
    definingClass = "Lii2;",
    name = "x",
    isStatic = true,
    returnType = "Z",
    parameters = listOf("Landroid/content/SharedPreferences;"),
)

/**
 * Pairip local installer check.
 *
 * `LicenseClient.performLocalInstallerCheck()` returns a boolean that Pairip uses to decide
 * whether the app was installed from the Play Store (`com.android.vending`). On re-signed or
 * sideloaded builds it returns false, which triggers Pairip's local-licence failure path and
 * the "download from Google Play" store prompt. Patching it to return true makes the local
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
