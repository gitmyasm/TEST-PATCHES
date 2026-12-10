package app.template.patches.instantmail

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly

/**
 * Blocks every local AdMob ad format Instant Mail can load.
 *
 * Full-screen ads (interstitial, rewarded, rewarded interstitial and app
 * open) all load through the shared Invertase full-screen module, banners
 * load through the GMS base ad view, and native ads load through the
 * Invertase native module. Returning early from those loaders prevents the
 * ad requests from being made; the JS layer simply never receives a loaded
 * ad. Remote ad configuration and the mail service itself are not modified.
 */
@Suppress("unused")
val removeInstantMailAdsPatch = bytecodePatch(
    name = "Remove Ads",
    description = "Removes AdMob interstitial, rewarded, app-open, banner, and native ads from Instant Mail.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_INSTANT_MAIL)

    execute {
        FullScreenAdLoadFingerprint.method.returnEarly()
        BannerAdLoadFingerprint.method.returnEarly()
        NativeAdLoadFingerprint.method.returnEarly()
    }
}
