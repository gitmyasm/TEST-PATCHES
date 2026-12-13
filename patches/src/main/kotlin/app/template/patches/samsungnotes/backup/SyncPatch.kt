package app.template.patches.samsungnotes.backup

import app.morphe.patcher.extensions.InstructionExtensions.addInstruction
import app.morphe.patcher.patch.bytecodePatch
import app.morphe.patcher.util.returnEarly
import app.template.patches.samsungnotes.shared.Constants.COMPATIBILITY_NOTES
import app.template.patches.samsungnotes.shared.MemoApplicationOnCreateFingerprint
import app.template.patches.samsungnotes.shared.featureFingerprint

@Suppress("unused")
val syncPatch = bytecodePatch(
    name = "Folder sync",
    description = "Experimental. Syncs notes with other devices through a shared folder (for example one " +
        "kept in sync by Syncthing): \"Sync now\" in the Local backup menu, and automatically each time the app opens.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_NOTES)
    dependsOn(backupPatch)

    execute {
        featureFingerprint("syncEnabled").method.returnEarly(true)
        MemoApplicationOnCreateFingerprint.let {
            it.method.addInstruction(
                it.instructionMatches.first().index + 1,
                "invoke-static {p0}, Lsamsungcompat/NotesSync;->installAutoSync(Landroid/app/Application;)V",
            )
        }
    }
}
