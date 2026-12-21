package app.template.patches.studydaily

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly

/**
 * Remove Ads for StudyDaily.
 *
 * Patches `MobileAds.initialize(Context, String)` to return early, preventing
 * the Google Mobile Ads (AdMob/MASS) SDK from initialising. Without
 * initialisation, no ad requests are made and no ads are displayed.
 *
 * Not changed: the ad SDK classes remain in the APK; server-side ad
 * configuration (remote config, ad unit IDs, mediation settings) is not
 * touched; any ads loaded via WebView or Flutter plugins outside the Google
 * Mobile Ads SDK are not affected.
 */
@Suppress("unused")
val removeAdsPatch = bytecodePatch(
    name = "Remove Ads",
    description = "Disables the Google Mobile Ads (AdMob/MASS) SDK by returning early from MobileAds.initialize(). No ad requests are made after patching.\n\nNot changed: ad SDK classes remain in the APK; server-side ad configuration and remote config are untouched; non-Google ad sources (WebView, Flutter ad plugins) are not affected.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_STUDYDAILY)

    execute {
        MobileAdsInitializeFingerprint.method.returnEarly()
    }
}
