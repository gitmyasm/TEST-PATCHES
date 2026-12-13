package app.template.patches.noji

import app.morphe.patcher.Fingerprint

/**
 * Pairip's package signature check.
 *
 * Called from `com/pairip/application/Application` on every cold start. It
 * hashes the installed APK signature and throws
 * `SignatureCheck$SignatureTamperedException` when the result does not match
 * the embedded value, which it never can once Morphe re-signs the package.
 */
object PairipSignatureCheckFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/SignatureCheck;",
    name = "verifyIntegrity",
    isStatic = true,
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
)

/**
 * Pairip's Play licensing check.
 *
 * Called from `com/pairip/application/Application` and
 * `com/pairip/licensecheck/LicenseContentProvider`. It binds to the Play
 * licensing service and, when no licence is available — always the case on a
 * re-signed or sideloaded build — it triggers the store prompt and licence
 * error handling.
 */
object PairipLicenseCheckFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "checkLicense",
    isStatic = true,
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
)

/**
 * Pairip's native-core initialiser.
 *
 * Loads `libpairipcore.so`, whose `JNI_OnLoad` and `executeVM` entry point are
 * the native half of the protection. Skipping the load leaves every check that
 * lives in that library — and the VM programs it runs — unreachable.
 */
object PairipVmInitFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/VMRunner;",
    name = "<clinit>",
    isStatic = true,
    returnType = "V",
    parameters = emptyList(),
)

/**
 * Pairip's VM entry point.
 *
 * `invoke` is ordinary Java and the only caller of the `native`
 * `executeVM([B,[Ljava/lang/Object;)Ljava/lang/Object;`. Returning `null` here
 * makes the native entry point unreachable even if the library were loaded,
 * and every VM call site — the startup program plus the protected methods in
 * the bundled ad/analytics libraries — receives `null` instead of VM output.
 */
object PairipVmInvokeFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/VMRunner;",
    name = "invoke",
    isStatic = true,
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/String;", "[Ljava/lang/Object;"),
)

/**
 * Qonversion entitlement active-state getter.
 *
 * The React Native layer never reads the entitlement field directly. The
 * `toMap` mapper in `io/qonversion/sandwich/MappersKt` copies this getter's
 * result into the `"active"` entry of the map handed to JavaScript, so
 * overriding it here covers every JS-side premium check while leaving the rest
 * of the entitlement payload intact. Its other caller is the Qonversion
 * No-Codes paywall (`ScreenFragment$handleGetContext$1`), which builds the
 * native paywall context from the same flag.
 */
object QonversionEntitlementIsActiveFingerprint : Fingerprint(
    definingClass = "Lcom/qonversion/android/sdk/dto/entitlements/QEntitlement;",
    name = "isActive",
    isStatic = false,
    returnType = "Z",
    parameters = emptyList(),
)
