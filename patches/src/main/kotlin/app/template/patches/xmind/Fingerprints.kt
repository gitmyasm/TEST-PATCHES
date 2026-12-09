package app.template.patches.xmind

import app.morphe.patcher.Fingerprint
import com.android.tools.smali.dexlib2.AccessFlags

/**
 * Fingerprints for the Xmind subscription / entitlement model.
 *
 * All classes are R8-obfuscated in this build, so the obfuscated names below
 * are intentional. The companion Java names are noted in comments.
 *
 * Model recap (from decompiling the 27.01.05470 APK):
 *  - Lum/y    = Subscription(plan, status, expireTime, gateway)
 *  - Lum/j0   = User profile, holds the Subscription in field `i`
 *  - Lum/c0   = TeamProfile, holds plan (Lum/z) and status (Lum/b0)
 *  - Ljm/a    = EditorEntitlements(subscribed, premium, collaborate, sheetLimitBypass)
 *  - Ljm/h    = Plan tier enum: s=Free, t=Pro, u=Premium
 *  - Llm/i3   = Central helper that computes EditorEntitlements
 */

/** Subscription gateway is inherited. */
object SubscriptionIsInheritedFingerprint : Fingerprint(
    definingClass = "Lum/y;",
    name = "a",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = emptyList(),
)

/** Subscription.isActive(): status is "sub"/"trialing" and not expired. */
object SubscriptionIsActiveFingerprint : Fingerprint(
    definingClass = "Lum/y;",
    name = "b",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = emptyList(),
)

/** User.isPro(): active subscription with a plan above "Pro". */
object UserIsProFingerprint : Fingerprint(
    definingClass = "Lum/j0;",
    name = "g",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = emptyList(),
)

/** User.isSubscribed(): active subscription on any paid plan. */
object UserIsSubscribedFingerprint : Fingerprint(
    definingClass = "Lum/j0;",
    name = "h",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = emptyList(),
)

/** User inherited-subscription variant. */
object UserIsInheritedSubscribedFingerprint : Fingerprint(
    definingClass = "Lum/j0;",
    name = "i",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = emptyList(),
)

/** TeamProfile status is trialing/subscribed (isSubscribed on the team model). */
object TeamProfileIsActiveFingerprint : Fingerprint(
    definingClass = "Lxh/b;",
    name = "J",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = listOf("Lum/c0;"),
)

/** TeamProfile status active and plan above Personal (isPremium on the team model). */
object TeamProfileIsPremiumFingerprint : Fingerprint(
    definingClass = "Lxh/b;",
    name = "I",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "Z",
    parameters = listOf("Lum/c0;"),
)

/** Llm/i3.b(): computes the EditorEntitlements object used by the whole UI. */
object EditorEntitlementsFingerprint : Fingerprint(
    definingClass = "Llm/i3;",
    name = "b",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.FINAL),
    returnType = "Ljm/a;",
    parameters = emptyList(),
)

/** Ld8/f.N(): maps a Subscription to the Free/Pro/Premium plan tier. */
object PlanTierFingerprint : Fingerprint(
    definingClass = "Ld8/f;",
    name = "N",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "Ljm/h;",
    parameters = listOf("Lum/y;"),
)

/** Ljm/o.g(): builds the account screen plan label, e.g. "Free Plan". */
object PlanLabelFingerprint : Fingerprint(
    definingClass = "Ljm/o;",
    name = "g",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "Ljava/lang/String;",
    parameters = listOf("Lum/c0;", "Ld1/n;"),
)

/**
 * Lbc/k1.A(): builds the subscription label from the raw user subscription.
 * This is a second, separate label source on the account screen and can still
 * return "Free Plan" even after Ljm/o.g() has been overridden.
 */
object SubscriptionLabelFingerprint : Fingerprint(
    definingClass = "Lbc/k1;",
    name = "A",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC, AccessFlags.FINAL),
    returnType = "Ljava/lang/String;",
    parameters = listOf("Lum/y;"),
)

/**
 * PairIP entry point, called from the Application's attachBaseContext() and
 * from LicenseContentProvider. On a re-signed APK a failed license check
 * schedules an app shutdown and shows an error activity, so skip it.
 */
object PairIpLicenseCheckFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "checkLicense",
    accessFlags = listOf(AccessFlags.PUBLIC, AccessFlags.STATIC),
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
)
