package app.template.patches.studydaily

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly

/**
 * Unlock Premium/Pro for StudyDaily.
 *
 * Patches `LicenseClient.isLocalCheckPassed()` to return `true`. Pairip's
 * licence-check uses this boolean to decide whether the Play licensing check
 * passed; on re-signed builds it normally returns false, which can trigger
 * store prompts and licence-gated feature locks.
 *
 * Verified in smali
 * (`Lcom/pairip/licensecheck/LicenseClient;->isLocalCheckPassed()Z`).
 *
 * Not changed: RevenueCat entitlement checks (which run in the Flutter/Dart
 * layer in libapp.so), server-side subscription state, receipt validation,
 * or any feature the backend authorises independently of the local licence
 * check. This does not create a purchase or change account state.
 */
@Suppress("unused")
val unlockPremiumPatch = bytecodePatch(
    name = "Unlock Premium",
    description = "Makes Pairip's local licence check always report success by returning true from LicenseClient.isLocalCheckPassed().\n\nNot changed: RevenueCat entitlement checks (in the Dart/libapp.so layer), server-side subscription state, receipt validation, or backend-authorised features. Does not create a purchase or change account state.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_STUDYDAILY)

    execute {
        LicenseClientIsLocalCheckPassedFingerprint.method.returnEarly(true)
    }
}
