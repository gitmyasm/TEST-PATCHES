package app.template.patches.xmind

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

/** Xmind (net.xmind.doughnut). */
val COMPATIBILITY_XMIND = Compatibility(
    name = "Xmind",
    packageName = "net.xmind.doughnut",
    apkFileType = ApkFileType.APKS,
    appIconColor = 0xFF6B00,
    targets = listOf(
        AppTarget(version = "27.01.05470"),
    ),
)
