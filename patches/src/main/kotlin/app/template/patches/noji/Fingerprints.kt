package app.template.patches.noji

import app.morphe.patcher.Fingerprint

/**
 * Qonversion entitlement active-state getter.
 *
 * The React Native layer never reads the entitlement field directly. The
 * `toMap` mapper in `io/qonversion/sandwich/MappersKt` is the only caller of
 * this getter and copies its result into the `"active"` entry of the map that
 * is handed to JavaScript, so overriding it here covers every JS-side premium
 * check while leaving the rest of the entitlement payload intact.
 */
object QonversionEntitlementIsActiveFingerprint : Fingerprint(
    definingClass = "Lcom/qonversion/android/sdk/dto/entitlements/QEntitlement;",
    name = "isActive",
    isStatic = false,
    returnType = "Z",
    parameters = emptyList(),
)
