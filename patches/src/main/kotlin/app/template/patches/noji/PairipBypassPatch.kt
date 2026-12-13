package app.template.patches.noji

import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly

/**
 * Reproduces the reference build's Pairip bypass with dex edits only.
 *
 * The reference build replaces `libpairipcore.so` with its own inert library
 * and stubs the two Java checks Pairip's VM calls into. This patch performs the
 * same edits on Noji's own classes, no native code:
 *
 * - `SignatureCheck.verifyIntegrity(Context)` → `return-void`
 * - `LicenseClient.checkLicense(Context)` → `return-void`
 * - `VMRunner.<clinit>` → no longer loads `pairipcore`, so `JNI_OnLoad` and
 *   the native checks never start
 * - `VMRunner.invoke(String, Object[])` → returns `null`, which is what the
 *   reference library's no-op `executeVM` returned, so the VM stays inert even
 *   if the library is loaded by another path
 *
 * Every one is a whole-method override, so no instruction index is assumed and
 * the patch survives layout changes between builds.
 *
 * Not changed: the manifest (no components, permissions or metadata removed),
 * Noji's own code, and anything the app checks outside `com.pairip`.
 */
@Suppress("unused")
val pairipBypassPatch = bytecodePatch(
    name = "PairIP Bypass",
    description = "Disables Pairip's signature and licence checks and the native VM behind them, the same way " +
        "the reference build does, without shipping any native library. Does not touch premium, ads or trackers.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_NOJI)

    execute {
        PairipSignatureCheckFingerprint.method.returnEarly()
        PairipLicenseCheckFingerprint.method.returnEarly()
        PairipVmInitFingerprint.method.returnEarly()
        PairipVmInvokeFingerprint.method.returnEarly(null as Void?)
    }
}
