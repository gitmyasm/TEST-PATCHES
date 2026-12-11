package app.template.patches.clipbox.premium

import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.patch.patch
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
        if (unlockPremiumOption.get()) {
            IsUserPremiumFingerprint.method.returnEarly(true)
            SetPremiumFingerprint.method.returnEarly()
        }

        if (forceFounderTierOption.get()) {
            PremiumTierFingerprint.method.returnEarly("FOUNDER")
        }

        // Inject premium state via Nj3 constructor
        Nj3ConstructorFingerprint.method.replaceWithCleanBody(
            owner = Nj3ConstructorFingerprint.classDef,
            registerCount = 7,
            label = "Nj3.<init> premium injection",
            smaliBody = """
                # Force premium type to FOUNDER (value 2)
                const/4 v0, 0x2
                # isPremium = true
                const/4 v1, 0x1
                # expiryDate = far future (2099)
                const-wide v2, 0x3bb2cc3d418L
                # signature = empty
                const-string v4, ""
                # deviceId = empty
                const-string v5, ""
                # Call original constructor with modified args
                invoke-direct {p0, v0, v1, v2, v4, v5}, Lcom/clipbox/model/Nj3;-><init>(Lcom/clipbox/model/PremiumType;ZJLjava/lang/String;Ljava/lang/String;)V
                return-void
            """.trimIndent(),
        )
    }
}
