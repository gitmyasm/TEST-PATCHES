package app.template.patches.clipbox.ads

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.template.patches.clipbox.COMPATIBILITY_CLIPBOX
import app.template.patches.clipbox.shared.AdProxyStartFingerprint
import app.template.patches.clipbox.shared.PlayerPopupFingerprint

/** Skips ClipBox's local ad loading and display paths. */
@Suppress("unused")
val disableAdsPatch = patch(
    name = "Remove Ads",
    description = "Skips ad proxy startup and player popup ad display so ads are not shown locally.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CLIPBOX)

    execute {
        AdProxyStartFingerprint.method.returnEarly()
        PlayerPopupFingerprint.method.returnEarly()
    }
}
