package app.template.patches.noji

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly

/**
 * Makes Qonversion entitlements report themselves as active.
 *
 * `QEntitlement.isActive()` is a plain field getter in the bundled SDK
 * (`.locals 1`, `iget-boolean` + `return`), so it is replaced with `return true`.
 * The entitlement objects themselves are still built from the account's real
 * Qonversion payload: the entitlement id, dates, renew state, source and
 * product id are unchanged, and no purchase or account state is created.
 *
 * Not changed: server-side entitlements, the Qonversion remote config, receipt
 * validation, and any feature the backend authorises independently of the
 * entitlement state.
 */
@Suppress("unused")
val unlockPremiumPatch = bytecodePatch(
    name = "Unlock Premium",
    description = "Makes Qonversion entitlements report as active so Noji's own premium checks pass. " +
        "Does not create a purchase, change account state, or bypass server-side and remote-config checks.",
) {
    compatibleWith(COMPATIBILITY_NOJI)

    execute {
        QonversionEntitlementIsActiveFingerprint.method.returnEarly(true)
    }
}
