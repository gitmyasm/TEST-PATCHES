package app.template.patches.aptiplus

import app.morphe.patcher.Fingerprint

/**
 * Refresh-token failure handler in the MVVM base view model (`k2`).
 *
 * This lambda is the error callback of `k2.doRefreshTokenApiCall(...)`. It hides
 * the loading indicator and then calls `k2.setUserAsLoggedOut(true)`, which shows
 * "You have been logged out", wipes the stored user/session data and navigates to
 * the login screen. That is the auto-logout that fires on this device after the
 * account signs in on a new device and the server rejects the old refresh token.
 */
object RefreshTokenErrorFingerprint : Fingerprint(
    definingClass = "Lco/classplus/app/ui/base/k2\$f;",
    name = "invoke",
    isStatic = false,
    returnType = "V",
    parameters = listOf("Ljava/lang/Throwable;"),
)

/**
 * Refresh-token failure handler in the legacy MVP [BasePresenter].
 *
 * Error callback of `BasePresenter.p0(Bundle, String)`: hides loading, then calls
 * `setUserAsLoggedOut(true)` (the same forced auto-logout as above).
 */
object LegacyRefreshTokenErrorFingerprint : Fingerprint(
    definingClass = "Lco/classplus/app/ui/base/BasePresenter\$e;",
    name = "invoke",
    isStatic = false,
    returnType = "V",
    parameters = listOf("Ljava/lang/Throwable;"),
)

/**
 * Synchronous token-refresh implementation in `v2` (extends [BasePresenter]).
 *
 * On a non-200 refresh response, and on `IOException`, it calls
 * `setUserAsLoggedOut(true)`. Those two calls are the forced auto-logout in the
 * synchronous refresh path; the success path (store new token, retry the
 * original request) must stay untouched.
 */
object SyncRefreshTokenFingerprint : Fingerprint(
    definingClass = "Lco/classplus/app/ui/base/v2;",
    name = "p0",
    isStatic = false,
    returnType = "V",
    parameters = listOf("Landroid/os/Bundle;", "Ljava/lang/String;"),
)

/**
 * Emulator / root / BlueStacks block. `m.ld(Context)` ORs together kd()
 * (build fingerprint/model/manufacturer emulator indicators), nd() (test-keys,
 * Superuser.apk, /system/xbin/su) and yd() (legacy BlueStacks folder marker).
 * Called from m.onCreate() to show the closing "This app don't work with
 * emulator or rooted device" dialog.
 */
object RootEmulatorBlockFingerprint : Fingerprint(
    definingClass = "Lco/classplus/app/ui/base/m;",
    name = "ld",
    isStatic = false,
    returnType = "Z",
    parameters = emptyList(),
)

/**
 * Force-update prompt trigger. `LoginLandingActivity.gf(ForceUpdate)` shows
 * either a Play in-app update flow or the "update" dialog when the server says
 * a new version is required.
 */
object ForceUpdateDialogFingerprint : Fingerprint(
    definingClass = "Lco/classplus/app/ui/common/loginV2/LoginLandingActivity;",
    name = "gf",
    isStatic = false,
    returnType = "V",
    parameters = listOf("Lco/classplus/app/data/model/base/ForceUpdateModel\$ForceUpdate;"),
)

/**
 * Offline-download expiry limit. Returns the server-configured
 * `offlineCheckMaxHours` (default 86400000 ms = 24 h) from SharedPreferences.
 * Every enforcement site reads through here.
 */
object OfflineCheckMaxHoursFingerprint : Fingerprint(
    definingClass = "Lco/classplus/app/data/DataManager;",
    name = "getOfflineCheckMaxHours",
    isStatic = false,
    returnType = "J",
    parameters = emptyList(),
)

/**
 * Stores the server's blocked-packages list to SharedPreferences
 * (`PREF_KEY_BLOCKED_PACKAGES` / `packages`). All fetch results funnel here
 * before players read it to block matching installed apps.
 */
object BlockedPackagesStoreFingerprint : Fingerprint(
    definingClass = "Lco/classplus/app/ui/base/m;",
    name = "xd",
    isStatic = false,
    returnType = "V",
    parameters = listOf("Ljava/util/ArrayList;"),
)

/**
 * Base directory for ExoPlayer offline downloads. Returns app-private
 * storage (`getExternalFilesDir(null)`), so downloaded videos land in
 * restricted app storage. Redirecting this sends downloads to a public
 * folder instead.
 */
object DownloadBasePathFingerprint : Fingerprint(
    definingClass = "Lco/classplus/app/ClassplusApplication;",
    name = "q",
    isStatic = false,
    returnType = "Ljava/io/File;",
    parameters = emptyList(),
)

/**
 * Returns the ANDROID_ID (`Settings.Secure.getString("android_id")`).
 * NetworkSingleton calls this to set the `Device-Id` HTTP header on every
 * API request — that is the device ID the server sees.
 */
object SpoofDeviceIdFingerprint : Fingerprint(
    definingClass = "Lco/classplus/app/ClassplusApplication;",
    name = "o",
    isStatic = true,
    returnType = "Ljava/lang/String;",
    parameters = emptyList(),
)
