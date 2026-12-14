package app.template.patches.noji

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly

/**
 * `VMRunner.<clinit>` in the modded build loads the third-party `yrf` native
 * library and calls `bin.ghost.gho.z(true)`. Replacing it with a bare return
 * removes both the library load and the marker call.
 */
object ModdedVmRunnerInitFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/VMRunner;",
    name = "<clinit>",
    isStatic = true,
    returnType = "V",
    parameters = emptyList(),
)

/**
 * `StartupLauncher.launch()` in the modded build ends with a call to
 * `bin.ghost.yrfAnd.a()`. Replacing the body with a bare return removes that
 * call. The VM startup invoke it used to perform is already inert because
 * `executeVM` is never reached once `invoke` returns null.
 */
object ModdedStartupLauncherFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/StartupLauncher;",
    name = "launch",
    isStatic = true,
    returnType = "V",
    parameters = emptyList(),
)

/**
 * Removes the injected modder entry points from a modded Noji build.
 *
 * The modified build this targets wires its marker/credit code in through two
 * Pairip hook points:
 * - `VMRunner.<clinit>` loads `libyrf.so` and calls `bin.ghost.gho.z(true)`;
 * - `StartupLauncher.launch()` calls `bin.ghost.yrfAnd.a()` after the VM
 *   startup invoke.
 *
 * This patch stubs both methods (and keeps `VMRunner.invoke` returning `null`,
 * which the modded native library also did) so no `bin/ghost/*` code runs and
 * no third-party native library is loaded. The Pairip Java checks stay stubbed
 * so the app remains launchable after the modder library is gone.
 *
 * It does not delete files from the APK (dead `bin/ghost` classes or bundled
 * assets/libraries stay on disk but are never referenced by patched code). It
 * also does not change Noji's own code or any premium/entitlement logic.
 */
@Suppress("unused")
val removeModderMarkersPatch = bytecodePatch(
    name = "Remove modder markers",
    description = "Removes the modded build's injected bin/ghost entry points and yrf library load " +
        "without breaking launch. Does not delete unused files from the APK and does not touch app features.",
) {
    compatibleWith(COMPATIBILITY_NOJI)

    execute {
        PairipSignatureCheckFingerprint.method.returnEarly()
        PairipLicenseCheckFingerprint.method.returnEarly()
        ModdedVmRunnerInitFingerprint.method.returnEarly()
        PairipVmInvokeFingerprint.method.returnEarly(null as Void?)
        ModdedStartupLauncherFingerprint.method.returnEarly()
    }
}
