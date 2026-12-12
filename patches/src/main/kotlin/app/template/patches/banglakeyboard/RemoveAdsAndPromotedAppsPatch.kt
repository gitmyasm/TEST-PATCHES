package app.template.patches.banglakeyboard

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly

private val AD_PERMISSIONS = setOf(
    "android.permission.ACCESS_ADSERVICES_AD_ID",
    "android.permission.ACCESS_ADSERVICES_ATTRIBUTION",
    "android.permission.ACCESS_ADSERVICES_CUSTOM_AUDIENCE",
    "com.google.android.gms.permission.AD_ID",
)

private val PROMOTIONAL_ACTIVITIES = setOf(
    "com.deshkeyboard.promotedtiles.testing.TilesTestingActivity",
    "com.deshkeyboard.promotedtiles.testing.UserDictViewerActivity",
)

/**
 * Removes ad identifiers and promotional app surfaces with one toggle.
 *
 * The manifest change drops ad-ID permissions and promoted-tile test screens.
 * The bytecode change keeps the promoted app row hidden: the should-show
 * gate always reports no content, and the visibility applier returns early
 * so the row (which starts gone) is never made visible.
 */
@Suppress("unused")
val removeAdsAndPromotedAppsPatch = patch(
    name = "Remove Ads & Promoted Apps",
    description = "Removes ad identifiers, promotional app screens, and the promoted app row above the keyboard.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_BANGLA_KEYBOARD)

    execute {
        editManifest {
            removePermissions(AD_PERMISSIONS)
            removeComponents("activity", PROMOTIONAL_ACTIVITIES)
        }

        PromotedTilesShouldShowFingerprint.method.returnEarly(false)
        PromotedTilesVisibilityFingerprint.method.returnEarly()
    }
}
