package app.template.patches.aptiplus

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

/** APTI PLUS (co.april2019.apti), a ClassPlus-based education app. */
val COMPATIBILITY_APTI_PLUS = Compatibility(
    name = "APTI PLUS",
    packageName = "co.april2019.apti",
    apkFileType = ApkFileType.APKS,
    appIconColor = 0x1976D2,
    signatures = setOf("d78130ea66f32c282c164b03329d79fd40746c3c541ce2018516441c18d224b4"),
    targets = listOf(
        AppTarget(version = "1.18.0.9"),
    ),
)
