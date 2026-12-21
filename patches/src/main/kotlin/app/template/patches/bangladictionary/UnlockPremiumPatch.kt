package app.template.patches.bangladictionary

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly

/**
 * Unlock Premium for Bangla Dictionary.
 *
 * Bangla Dictionary sells a "remove_ads" in-app product. The purchase state is stored locally
 * in SharedPreferences under the base64-encoded key `cmVtb3ZlX2Fkcw==` ("remove_ads"). The app
 * reads this via `ii2.x(SharedPreferences)` and, when true, hides the "Remove Ads" menu item,
 * skips the ad-confession dialog, and suppresses ad display.
 *
 * Patching `ii2.x()` to return `true` makes the app always report premium as active, unlocking
 * the ad-free experience locally.
 *
 * Verified target in smali (`Lii2;->x(Landroid/content/SharedPreferences;)Z`).
 *
 * Not changed: server-side entitlements, receipt validation, Play Billing flows, or any feature
 * the backend authorises independently of the local preference. This does not create a purchase
 * or change account state.
 */
@Suppress("unused")
val unlockPremiumPatch = bytecodePatch(
    name = "Unlock Premium",
    description = "Unlocks Bangla Dictionary premium by making ii2.x(SharedPreferences) always return true, so the app reports the 'remove_ads' product as purchased.\n\nNot changed: server-side entitlements, Play Billing, receipt validation, or backend-authorised features. Does not create a purchase or change account state.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_BANGLA_DICTIONARY)

    execute {
        II2XPremiumCheckFingerprint.method.returnEarly(true)
    }
}
