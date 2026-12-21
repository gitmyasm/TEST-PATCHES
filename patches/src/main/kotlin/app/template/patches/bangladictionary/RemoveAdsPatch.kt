package app.template.patches.bangladictionary

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly

/**
 * Remove Ads for Bangla Dictionary.
 *
 * Patches `AppLovinSdk.initialize(AppLovinSdkInitializationConfiguration, SdkInitializationListener)`
 * to return early, preventing the AppLovin MAX ad SDK from initialising. Without initialisation,
 * no ad requests are made and no ads are displayed.
 *
 * Not changed: the ad SDK classes remain in the APK; server-side ad configuration (remote
 * config, ad unit IDs, mediation settings) is not touched; any ads loaded via WebView or other
* ad networks outside AppLovin MAX are not affected.
 */
@Suppress("unused")
val removeAdsPatch = bytecodePatch(
    name = "Remove Ads",
    description = "Disables the AppLovin MAX ad SDK by returning early from AppLovinSdk.initialize(). No ad requests are made after patching.\n\nNot changed: ad SDK classes remain in the APK; server-side ad configuration and remote config are untouched; non-AppLovin ad sources (WebView, other ad networks) are not affected.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_BANGLA_DICTIONARY)

    execute {
        AppLovinSdkInitializeFingerprint.method.returnEarly()
    }
}
