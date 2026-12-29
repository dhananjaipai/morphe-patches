package app.template.patches.shared

import app.morphe.patcher.patch.ApkFileType
import app.morphe.patcher.patch.AppTarget
import app.morphe.patcher.patch.Compatibility

object Constants {
    val COMPATIBILITY_POCKETPAL = Compatibility(
        name = "PocketPal",
        packageName = "com.pocketpalai",
        apkFileType = ApkFileType.APK,
        appIconColor = 0x1976D2,
        targets = listOf(
            AppTarget(
                version = "1.25.1"
            )
        )
    )
}
