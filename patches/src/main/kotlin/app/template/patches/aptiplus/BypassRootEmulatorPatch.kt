package app.template.patches.aptiplus

import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly

/**
 * Bypasses APTI PLUS's emulator / rooted-device / BlueStacks block.
 *
 * `m.ld(Context)` is the single choke point behind the "This app don't work
 * with emulator or rooted device" dialog that closes the app. It ORs together:
 *   - kd()  — build fingerprint / model / manufacturer emulator indicators
 *   - nd()  — test-keys build tags, /system/app/Superuser.apk, /system/xbin/su
 *   - yd()  — legacy /data/Windows/BstSharedFolder marker (pre-SDK 30 only)
 *
 * Forcing it to always return false skips the dialog entirely on every screen
 * that calls it (it is checked from m.onCreate()). Manual safety settings and
 * anything server-side are not changed.
 */
@Suppress("unused")
val bypassRootEmulatorPatch = patch(
    name = "Bypass Root / Emulator Check",
    description = "Skips the \"This app don't work with emulator or rooted device\" block. " +
        "Root/emulator detection itself is not changed, and nothing server-side is affected.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_APTI_PLUS)

    execute {
        RootEmulatorBlockFingerprint.method.returnEarly(false)
    }
}
