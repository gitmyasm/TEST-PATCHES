package app.template.patches.aptiplus

import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.stringOption
import app.morphe.patcher.util.returnEarly

/**
 * Spoofs the Device ID (ANDROID_ID) sent to the server.
 *
 * `ClassplusApplication.o()` returns `Settings.Secure.getString("android_id")`
 * and is used by NetworkSingleton to set the `Device-Id` HTTP header on every
 * API request. Forcing it to return a constant spoofs the device ID the server
 * sees, so the server can't link requests to this device's real ANDROID_ID.
 *
 * You can enter any custom device ID below (default: "spoofed_device_id").
 *
 * What is NOT covered (nothing to hook — the app never reads them):
 *   - IMEI / MEID / IMSI (TelephonyManager.getDeviceId() etc. are never called)
 *   - Wi-Fi MAC address (WifiInfo / NetworkInterface are never used)
 *   - Build.SERIAL / Build.HARDWARE / Build.BOARD / Build.BOOTLOADER (never read)
 *   - Advertising ID (never read)
 *
 * The `Device-Details` header (`Build.BRAND + "_" + Build.MODEL + ...`) is built
 * inline inside an anonymous OkHttp interceptor, so it is not a clean fingerprint
 * target and is not covered by this patch.
 */
@Suppress("unused")
val spoofDeviceIdPatch = patch(
    name = "Spoof Device ID",
    description = "Spoofs the Device ID (ANDROID_ID) sent as the `Device-Id` HTTP header " +
        "on every API request. Enter your own device ID below (default: spoofed_device_id). " +
        "IMEI, Wi-Fi MAC, Build.SERIAL and Advertising ID are not read by this app, so they " +
        "cannot be spoofed. The Device-Details header is built inline and is not covered.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_APTI_PLUS)

    val deviceId by stringOption(
        key = "deviceId",
        default = "spoofed_device_id",
        title = "Device ID",
        description = "Custom device ID sent as the `Device-Id` HTTP header on every API request. " +
            "Leave empty to use the default.",
    )

    execute {
        val id = deviceId?.takeIf { it.isNotBlank() } ?: "spoofed_device_id"
        SpoofDeviceIdFingerprint.method.returnEarly(id)
    }
}
