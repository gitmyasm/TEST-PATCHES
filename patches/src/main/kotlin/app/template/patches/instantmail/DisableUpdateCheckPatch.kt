package app.template.patches.instantmail

import app.morphe.patcher.patch.patch

/**
 * Disables the Expo Updates check on launch.
 *
 * The expo-updates controller is switched off and set to never check on
 * launch, so the app no longer fetches OTA update manifests at startup.
 * Play Store app updates and any server-driven in-app version dialog in
 * the JavaScript layer are not affected.
 */
@Suppress("unused")
val disableInstantMailUpdateCheckPatch = patch(
    name = "Disable Update Check",
    description = "Disables Instant Mail's Expo Updates check on launch.",
    default = false,
) {
    compatibleWith(COMPATIBILITY_INSTANT_MAIL)

    execute {
        editManifest {
            setMetaData(setOf("expo.modules.updates.ENABLED"), "false")
            setMetaData(setOf("expo.modules.updates.EXPO_UPDATES_CHECK_ON_LAUNCH"), "NEVER")
        }
    }
}
