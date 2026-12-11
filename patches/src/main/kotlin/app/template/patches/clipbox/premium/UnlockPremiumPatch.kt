package app.template.patches.clipbox.premium

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import app.template.patches.clipbox.COMPATIBILITY_CLIPBOX
import app.template.patches.clipbox.shared.IsUserPremiumFingerprint
import app.template.patches.clipbox.shared.Nj3ConstructorFingerprint
import app.template.patches.clipbox.shared.PremiumTierFingerprint
import app.template.patches.clipbox.shared.SetPremiumFingerprint

internal val unlockPremiumOption = booleanOption(
    key = "unlockPremium",
    default = true,
    title = "Unlock premium",
    description = "Forces the local premium (VIP) entitlement check to always pass.",
)

internal val forceFounderTierOption = booleanOption(
    key = "forceFounderTier",
    default = true,
    title = "Force Founder tier",
    description = "Reports the top-tier 'founders' entitlement instead of plain VIP.",
)

/** Unlocks ClipBox premium locally (VIP, optionally at Founder tier). */
@Suppress("unused")
val unlockPremiumPatch = patch(
    name = "Unlock Premium",
    description = "Unlocks ClipBox premium locally (VIP, optionally at Founder tier).",
    default = true,
) {
    compatibleWith(COMPATIBILITY_CLIPBOX)

    execute {
        val unlockPremium by unlockPremiumOption()
        val forceFounderTier by forceFounderTierOption()

        if (unlockPremium) {
            IsUserPremiumFingerprint.method.returnEarly(true)
            SetPremiumFingerprint.method.returnEarly()
        }

        if (forceFounderTier) {
            PremiumTierFingerprint.method.returnEarly("FOUNDER")
        }

        // Note: Nj3 constructor injection requires replaceWithCleanBody which is not available here.
        // For a complete patch, this would need a custom extension function like WPS patches.
        // The returnEarly approach above covers the main premium checks.
    }
}
