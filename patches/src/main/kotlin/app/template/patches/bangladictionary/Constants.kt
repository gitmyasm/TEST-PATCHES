package app.template.patches.bangladictionary

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

/** Bangla Dictionary (com.hdictionary.bn). */
val COMPATIBILITY_BANGLA_DICTIONARY = Compatibility(
    name = "Bangla Dictionary",
    packageName = "com.hdictionary.bn",
    apkFileType = ApkFileType.APKS,
    appIconColor = 0xFF0045,
    targets = listOf(
        AppTarget(version = "11.6.2"),
    ),
)
