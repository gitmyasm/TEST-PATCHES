package app.template.patches.studydaily

import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

/** StudyDaily (app.studydaily). */
val COMPATIBILITY_STUDYDAILY = Compatibility(
    name = "StudyDaily",
    packageName = "app.studydaily",
    apkFileType = app.morphe.patcher.patch.ApkFileType.APKS,
    appIconColor = 0xFF0045,
    targets = listOf(
        AppTarget(version = "1.2.13"),
    ),
)
