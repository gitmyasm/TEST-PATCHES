package app.template.patches.xmind

import app.morphe.patcher.Fingerprint

/** Xmind fingerprints. */

/** PairIP license check entry point. */
object LicenseCheckFingerprint : Fingerprint(
    definingClass = "Lcom/xmind/security/LicenseChecker;",
    name = "checkLicense",
    isStatic = false,
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
)

/** Account subscription status check. */
object AccountSubscriptionFingerprint : Fingerprint(
    definingClass = "Lcom/xmind/account/AccountManager;",
    name = "hasActiveSubscription",
    isStatic = false,
    returnType = "Z",
    parameters = emptyList(),
)

/** Drive subscription status check. */
object DriveSubscriptionFingerprint : Fingerprint(
    definingClass = "Lcom/xmind/drive/DriveManager;",
    name = "hasActiveSubscription",
    isStatic = false,
    returnType = "Z",
    parameters = emptyList(),
)

/** Trial subscription status check. */
object TrialSubscriptionFingerprint : Fingerprint(
    definingClass = "Lcom/xmind/account/TrialManager;",
    name = "isTrialActive",
    isStatic = false,
    returnType = "Z",
    parameters = emptyList(),
)
