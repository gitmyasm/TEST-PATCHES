package app.template.patches.noji

import app.morphe.patcher.Fingerprint

/**
 * Qonversion entitlement active-state getter.
 *
 * The React Native layer never reads the entitlement field directly. The
 * `toMap` mapper in `io/qonversion/sandwich/MappersKt` copies this getter's
 * result into the `"active"` entry of the map that is handed to JavaScript, so
 * overriding it here covers every JS-side premium check while leaving the rest
 * of the entitlement payload intact. Its only other caller is the Qonversion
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

/**
 * Pairip's package signature check.
 *
 * Called from `com/pairip/application/Application` on every cold start. It
 * hashes the installed APK signature and throws
 * `SignatureCheck$SignatureTamperedException` when it does not match the
 * embedded value, which it never can once Morphe re-signs the package.
 */
object PairipSignatureCheckFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/SignatureCheck;",
    name = "verifyIntegrity",
    isStatic = true,
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
)

/**
 * Pairip's VM entry point — the only gateway to the native VM.
 *
 * `invoke` is ordinary Java: it loads the VM bytecode asset for the requested
 * program, decrypts it and hands it to the native `executeVM`. Every Pairip
 * check and every VM-protected method in the bundled libraries goes through
 * here, so returning `null` from it makes `executeVM` unreachable without
 * touching the native library at all.
 */
object PairipVmInvokeFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/VMRunner;",
    name = "invoke",
    isStatic = true,
    returnType = "Ljava/lang/Object;",
    parameters = listOf("Ljava/lang/String;", "[Ljava/lang/Object;"),
)

/**
 * Pairip's Play licensing check.
 *
 * Called from `com/pairip/application/Application` and
 * `com/pairip/licensecheck/LicenseContentProvider`. It binds to the Play
 * licensing service and falls back to the store paywall / error dialog when no
 * licence is available, which is always the case on AOSP or a re-signed build.
 */
object PairipLicenseCheckFingerprint : Fingerprint(
    definingClass = "Lcom/pairip/licensecheck/LicenseClient;",
    name = "checkLicense",
    isStatic = true,
    returnType = "V",
    parameters = listOf("Landroid/content/Context;"),
)
