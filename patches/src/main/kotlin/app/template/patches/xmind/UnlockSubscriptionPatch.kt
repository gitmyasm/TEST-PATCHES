package app.template.patches.xmind

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.template.patches.xmind.COMPATIBILITY_XMIND
import app.template.patches.xmind.AccountSubscriptionFingerprint
import app.template.patches.xmind.DriveSubscriptionFingerprint
import app.template.patches.xmind.TrialSubscriptionFingerprint

/** Makes all subscription checks report active, unlocking every premium feature. */
@Suppress("unused")
val unlockSubscriptionPatch = patch(
    name = "Unlock Premium Subscription",
    description = "Makes the account, drive, and trial subscription checks always report an active subscription, unlocking every premium feature.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_XMIND)

    execute {
        AccountSubscriptionFingerprint.method.returnEarly(true)
        DriveSubscriptionFingerprint.method.returnEarly(true)
        TrialSubscriptionFingerprint.method.returnEarly(true)
    }
}
