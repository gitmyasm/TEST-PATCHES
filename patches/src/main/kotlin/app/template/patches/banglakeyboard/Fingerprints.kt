package app.template.patches.banglakeyboard

import app.morphe.patcher.Fingerprint

/** Initializes the locally stored premium entitlement stream. */
object BillingEntitlementFingerprint : Fingerprint(
    definingClass = "Lcom/deshkeyboard/billing/e;",
    name = "<init>",
    returnType = "V",
    parameters = listOf(
        "Landroid/content/Context;",
        "Lcom/deshkeyboard/billing/d${'$'}a;",
    ),
)

/**
 * Central premium getter. Returns the entitlement flow value, falling back
 * to the subscription state. Every local premium check reads through here.
 */
object PremiumGetterFingerprint : Fingerprint(
    definingClass = "Lcom/deshkeyboard/billing/d;",
    name = "a",
    isStatic = true,
    returnType = "Z",
    parameters = emptyList(),
)

/** Subscription-state check: true when a subscription object is present. */
object PremiumSubscriptionFingerprint : Fingerprint(
    definingClass = "Lcom/deshkeyboard/billing/d;",
    name = "b",
    isStatic = true,
    returnType = "Z",
    parameters = emptyList(),
)

/** Processes purchase results and persists the premium entitlement. */
object BillingProcessPurchasesFingerprint : Fingerprint(
    definingClass = "Lcom/deshkeyboard/billing/e;",
    name = "f",
    returnType = "Lcom/android/billingclient/api/Purchase;",
    parameters = listOf("Ljava/util/List;"),
)

/** Applies promoted-tiles visibility state changes. */
object PromotedTilesVisibilityFingerprint : Fingerprint(
    definingClass = "Lcom/deshkeyboard/promotedtiles/c;",
    name = "C",
    returnType = "V",
    parameters = listOf("Lcom/deshkeyboard/promotedtiles/e;"),
)

/** Returns whether promoted-tile content should be shown at all. */
object PromotedTilesShouldShowFingerprint : Fingerprint(
    definingClass = "Lcom/deshkeyboard/promotedtiles/c;",
    name = "f",
    returnType = "Z",
    parameters = emptyList(),
)
