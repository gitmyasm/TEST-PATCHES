package app.template.patches.clipbox

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

/** ClipBox (org.clipbox.player). */
val COMPATIBILITY_CLIPBOX = Compatibility(
    name = "ClipBox",
    packageName = "org.clipbox.player",
    apkFileType = ApkFileType.APKS,
    appIconColor = 0xFF6B00,
    signatures = setOf("72497d5dd9cf99778ee3d3b8182d469b2613742d246d2dc6ffa89d5c9d362447"),
    targets = listOf(
        AppTarget(version = "1.6.3.2"),
    ),
)
