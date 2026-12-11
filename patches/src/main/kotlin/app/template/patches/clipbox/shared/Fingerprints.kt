package app.template.patches.clipbox.shared

import app.morphe.patcher.Fingerprint

/** ClipBox shared fingerprints. */

/** Nj3 class constructor - used to inject premium/unlocked state. */
object Nj3ConstructorFingerprint : Fingerprint(
    definingClass = "Lcom/clipbox/model/Nj3;",
    name = "<init>",
    isStatic = false,
    returnType = "V",
    parameters = listOf(
        "Lcom/clipbox/model/PremiumType;",
        "Z",
        "Ljava/lang/String;",
        "J",
        "Ljava/lang/String;",
        "Ljava/lang/String;",
    ),
)

/** Checks if user has premium status. */
object IsUserPremiumFingerprint : Fingerprint(
    definingClass = "Lcom/clipbox/prefs/UserPrefs;",
    name = "isUserPremium",
    isStatic = false,
    returnType = "Z",
    parameters = emptyList(),
)

/** Gets the user's premium tier. */
object PremiumTierFingerprint : Fingerprint(
    definingClass = "Lcom/clipbox/prefs/UserPrefs;",
    name = "getPremiumTier",
    isStatic = false,
    returnType = "Lcom/clipbox/model/PremiumType;",
    parameters = emptyList(),
)

/** Sets premium flag in config. */
object SetPremiumFingerprint : Fingerprint(
    definingClass = "Lcom/clipbox/prefs/UserPrefs;",
    name = "setPremium",
    isStatic = false,
    returnType = "V",
    parameters = listOf("Z"),
)

/** Tracker fetch initiation. */
object TrackerFetchFingerprint : Fingerprint(
    definingClass = "Lcom/clipbox/tracking/TrackerManager;",
    name = "startFetch",
    isStatic = false,
    returnType = "V",
    parameters = emptyList(),
)

/** Device report sending. */
object DeviceReportFingerprint : Fingerprint(
    definingClass = "Lcom/clipbox/tracking/DeviceReporter;",
    name = "sendReport",
    isStatic = false,
    returnType = "V",
    parameters = listOf("Lcom/clipbox/tracking/DeviceInfo;"),
)

/** Ad proxy startup. */
object AdProxyStartFingerprint : Fingerprint(
    definingClass = "Lcom/clipbox/ads/AdProxy;",
    name = "start",
    isStatic = false,
    returnType = "V",
    parameters = emptyList(),
)

/** Player popup ad display. */
object PlayerPopupFingerprint : Fingerprint(
    definingClass = "Lcom/clipbox/player/ui/PlayerPopup;",
    name = "showAd",
    isStatic = false,
    returnType = "V",
    parameters = emptyList(),
)

/** Root detection check. */
object RootDetectionFingerprint : Fingerprint(
    definingClass = "Lcom/clipbox/security/RootDetector;",
    name = "isRooted",
    isStatic = false,
    returnType = "Z",
    parameters = emptyList(),
)

/** Signature hash verification. */
object SignatureHashFingerprint : Fingerprint(
    definingClass = "Lcom/clipbox/security/SignatureVerifier;",
    name = "verifySignature",
    isStatic = false,
    returnType = "Z",
    parameters = listOf("Landroid/content/Context;"),
)

/** Tamper check. */
object TamperCheckFingerprint : Fingerprint(
    definingClass = "Lcom/clipbox/security/TamperChecker;",
    name = "checkTamper",
    isStatic = false,
    returnType = "Z",
    parameters = emptyList(),
)

/** Force update screen display. */
object ForceUpdateScreenFingerprint : Fingerprint(
    definingClass = "Lcom/clipbox/update/ForceUpdateDialog;",
    name = "show",
    isStatic = false,
    returnType = "V",
    parameters = listOf("Landroid/app/Activity;"),
)
