package app.template.patches.aptiplus

import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/**
 * Disables APTI PLUS's automatic logout when the account is used on a new device.
 *
 * When a refresh-token call is rejected (which is what happens after signing in
 * from another device), the app force-logs-out: it shows "You have been logged
 * out", clears the stored session and returns to the login screen. This patch
 * removes only those forced `setUserAsLoggedOut(true)` calls from the three
 * token-refresh failure paths, leaving the rest of each handler (hiding the
 * loading indicator, retrying after a successful refresh) intact.
 *
 * Manual logout is unaffected: signing out from Settings calls
 * `setUserAsLoggedOut(false)` and still works.
 *
 * Server-side session rules are not changed. If the server keeps rejecting the
 * refresh token, online requests can still fail; the app simply no longer
 * kicks the user out to the login screen or wipes the local session.
 */
@Suppress("unused")
val disableAutoLogoutOnNewDevicePatch = patch(
    name = "Disable Auto Logout on New Device",
    description = "Prevents the app from automatically logging you out (\"You have been logged out\") " +
        "when the refresh token is rejected, e.g. after signing in on a new device. " +
        "Manual logout from Settings still works. Server-side session rules are not changed: " +
        "online requests may still fail if the server rejects the token.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_APTI_PLUS)

    execute {
        // MVVM base view model: refresh-failure lambda calls k2.setUserAsLoggedOut(true).
        nopForcedLogoutCalls(
            RefreshTokenErrorFingerprint.method,
            definingClass = "Lco/classplus/app/ui/base/k2;",
            expectedCount = 1,
            label = "MVVM refresh-token error handler",
        )
        // Legacy MVP presenter: refresh-failure lambda calls setUserAsLoggedOut(true).
        nopForcedLogoutCalls(
            LegacyRefreshTokenErrorFingerprint.method,
            definingClass = "Lco/classplus/app/ui/base/BasePresenter;",
            expectedCount = 1,
            label = "legacy refresh-token error handler",
        )
        // Synchronous refresh in v2: non-200 and IOException branches (2 calls).
        nopForcedLogoutCalls(
            SyncRefreshTokenFingerprint.method,
            definingClass = "Lco/classplus/app/ui/base/BasePresenter;",
            expectedCount = 2,
            label = "synchronous token refresh (v2.p0)",
        )
    }
}

/**
 * Replaces every `setUserAsLoggedOut(Z)V` call on [definingClass] inside [method]
 * with a `nop`, so the forced (auto) logout no longer runs. Registers are left
 * untouched; nothing else in the method changes.
 */
private fun nopForcedLogoutCalls(
    method: MutableMethod,
    definingClass: String,
    expectedCount: Int,
    label: String,
) {
    val instructions = method.implementation?.instructions?.toList()
        ?: throw PatchException("$label has no body")

    val indices = instructions.indices.filter { index ->
        val reference = (instructions[index] as? ReferenceInstruction)?.reference as? MethodReference
        reference?.definingClass == definingClass && reference.name == "setUserAsLoggedOut"
    }

    if (indices.size != expectedCount) {
        throw PatchException(
            "$label: expected $expectedCount forced-logout call(s), found ${indices.size}"
        )
    }

    // Replace in reverse order so earlier indices stay valid.
    indices.sortedDescending().forEach { index ->
        method.replaceInstruction(index, "nop")
    }
}
