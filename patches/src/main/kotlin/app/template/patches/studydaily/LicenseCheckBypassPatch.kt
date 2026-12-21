package app.template.patches.studydaily

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly

/**
 * Bypass License Check for StudyDaily.
 *
 * Patches `LicenseClient.performLocalInstallerCheck()` to return `true`. Pairip's licence
 * check uses this to decide whether the app was installed from the Play Store. On re-signed
 * or sideloaded builds it normally returns false, which triggers Pairip's local-licence
 * failure path and the "download from Google Play" store prompt. Patching it to return true
 * makes the local installer check report success, sets `licenseCheckState = LOCAL_CHECK_OK`,
 * and enables the background licensing service so the error dialog is not shown on final
 * failure.
 *
 * Verified in smali (`Lcom/pairip/licensecheck/LicenseClient;->performLocalInstallerCheck()Z`).
 *
 * Not changed: RevenueCat entitlement checks (which run in the Flutter/Dart layer in
 * libapp.so), server-side subscription state, receipt validation, or any feature the backend
 * authorises independently of the local licence check. This does not create a purchase or
 * change account state.
 */
@Suppress("unused")
val licenseCheckBypassPatch = bytecodePatch(
    name = "Bypass License Check",
    description = "Makes Pairip's local installer check always report success by returning true from LicenseClient.performLocalInstallerCheck(). This stops the 'download from Google Play' store prompt that appears on re-signed/sideloaded builds.\n\nNot changed: RevenueCat entitlement checks (in the Dart/libapp.so layer), server-side subscription state, receipt validation, or backend-authorised features. Does not create a purchase or change account state.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_STUDYDAILY)

    execute {
        LicenseClientPerformLocalInstallerCheckFingerprint.method.returnEarly(true)
    }
}
