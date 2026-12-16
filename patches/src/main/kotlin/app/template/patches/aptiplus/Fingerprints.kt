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
