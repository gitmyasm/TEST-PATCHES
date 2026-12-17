package app.template.patches.aptiplus

import app.morphe.patcher.extensions.InstructionExtensions.addInstructions
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.patch.booleanOption
import app.morphe.patcher.util.proxy.mutableTypes.MutableClass
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod
import app.morphe.patcher.util.proxy.mutableTypes.MutableMethod.Companion.toMutable
import com.android.tools.smali.dexlib2.builder.MutableMethodImplementation
import com.android.tools.smali.dexlib2.immutable.ImmutableMethod

private fun guard(ok: Boolean, message: String) {
    if (!ok) throw PatchException("APTI PLUS redirect downloads structural check failed: $message")
}

private fun MutableMethod.replaceWithCleanBody(
    owner: MutableClass,
    registerCount: Int,
    label: String,
    smaliBody: String,
): MutableMethod {
    guard(
        registerCount > parameters.size,
        "$label register count $registerCount for ${parameters.size} parameters",
    )

    val cleanMethod = ImmutableMethod(
        definingClass,
        name,
        parameters,
        returnType,
        accessFlags,
        annotations,
        hiddenApiRestrictions,
        MutableMethodImplementation(registerCount),
    ).toMutable()

    cleanMethod.addInstructions(0, smaliBody.trimIndent())
    owner.methods.remove(this)
    owner.methods.add(cleanMethod)
    return cleanMethod
}

/**
 * Redirects APTI PLUS's offline video downloads from app-private storage to the
 * public Download/APTI folder.
 *
 * The app already has offline video downloads through its built-in ExoPlayer
 * download manager (use the app's existing offline download option in the
 * player or offline section). By default those files are stored in app-private
 * restricted storage (`getExternalFilesDir`), which is hard to access outside
 * the app.
 *
 * This patch changes the base download path so ExoPlayer stores downloaded
 * videos in:
 *   /storage/emulated/0/Download/APTI/
 *
 * instead of:
 *   /storage/emulated/0/Android/data/co.april2019.apti/files/downloads/
 *
 * What this patch does NOT do:
 *   - Add a new download button — use the app's existing offline download feature.
 *   - Integrate yt-dlp or any external downloader — Morphe patches can't bundle
 *     new binaries or Python.
 *   - Guarantee writes succeed — on Android 10+ (scoped storage), writing to the
 *     public Download folder may require the "All files access" permission
 *     (Settings > Apps > APTI PLUS > Permissions > All files access).
 *
 * The download path is redirected at the single choke point
 * `ClassplusApplication.q()`.
 */
@Suppress("unused")
val redirectOfflineDownloadsPatch = patch(
    name = "Redirect Offline Downloads to Download/APTI",
    description = "Saves offline videos to /storage/emulated/0/Download/APTI/ " +
        "instead of app-private restricted storage. Use the app's existing offline " +
        "download feature — this patch only changes where files are saved. " +
        "May require 'All files access' permission on Android 10+.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_APTI_PLUS)

    execute {
        DownloadBasePathFingerprint.method.replaceWithCleanBody(
            owner = DownloadBasePathFingerprint.classDef,
            registerCount = 3,
            label = "ClassplusApplication.q download base path",
            smaliBody = """
                const-string v0, "download"
                invoke-static {v0}, Landroid/os/Environment;->getExternalStoragePublicDirectory(Ljava/lang/String;)Ljava/io/File;
                move-result-object v0
                const-string v1, "APTI"
                new-instance v2, Ljava/io/File;
                invoke-direct {v2, v0, v1}, Ljava/io/File;-><init>(Ljava/io/File;Ljava/lang/String;)V
                return-object v2
            """.trimIndent(),
        )
    }
}
