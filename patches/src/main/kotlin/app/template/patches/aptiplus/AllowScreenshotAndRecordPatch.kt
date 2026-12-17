package app.template.patches.aptiplus

import app.morphe.patcher.Fingerprint
import app.morphe.patcher.extensions.InstructionExtensions.replaceInstruction
import app.morphe.patcher.patch.PatchException
import app.morphe.patcher.patch.patch
import app.morphe.patcher.util.returnEarly
import com.android.tools.smali.dexlib2.Opcode
import com.android.tools.smali.dexlib2.iface.instruction.OneRegisterInstruction
import com.android.tools.smali.dexlib2.iface.instruction.ReferenceInstruction
import com.android.tools.smali.dexlib2.iface.reference.MethodReference

/**
 * Allows screenshots and screen recording on all app screens.
 *
 * APTI PLUS sets `FLAG_SECURE` (WindowManager.LayoutParams.FLAG_SECURE = 8192)
 * on 18 different activities (video players, live sessions, PDF viewer, webviews,
 * etc.), which blocks screenshots and screen recording on those screens.
 *
 * This patch finds each `setFlags(0x2000, 0x2000)` call in the activity's `onCreate`
 * method and replaces it with `nop`. The `const/16 vX, 0x2000` is kept (harmless)
 * but the `invoke-virtual ... setFlags` becomes `nop`, so FLAG_SECURE is never
 * applied to the window.
 *
 * Works on Android 13 (API 33) — no manifest attribute required.
 */
@Suppress("unused")
val allowScreenshotAndRecordPatch = patch(
    name = "Allow Screenshot & Screen Record",
    description = "Allows screenshots and screen recording on all app screens by " +
        "disabling FLAG_SECURE in 18 activities (video, live, PDF, webview, test). " +
        "Works on Android 13+ — no manifest change needed.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_APTI_PLUS)

    execute {
        // Pattern: in onCreate, find `const/16 vX, 0x2000` followed by
        // `invoke-virtual {win, X, X}, Landroid/view/Window;->setFlags(II)V`
        // Replace the invoke-virtual with `nop`.
        // We use fingerprints on each activity's onCreate to locate the setFlags call.

        // 1. StoreCommonWebViewActivity
        nopFlagSecureInOnCreate(
            "Lco/classplus/app/ui/common/videostore/webview/StoreCommonWebViewActivity;",
            "onCreate", "StoreCommonWebViewActivity"
        )
        // 2. StoreCommonWebViewFragment (uses requireActivity().getWindow())
        nopFlagSecureInOnCreate(
            "Lco/classplus/app/ui/common/videostore/webview/StoreCommonWebViewFragment;",
            "onCreateView", "StoreCommonWebViewFragment"  // fragment uses onCreateView
        )
        // 3. FreeLiveWebViewActivity
        nopFlagSecureInOnCreate(
            "Lco/classplus/app/ui/common/freeLiveWebview/FreeLiveWebViewActivity;",
            "onCreate", "FreeLiveWebViewActivity"
        )
        // 4. ExoPlayerActivity
        nopFlagSecureInOnCreate(
            "Lco/classplus/app/ui/common/offline/player/ExoPlayerActivity;",
            "onCreate", "ExoPlayerActivity"
        )
        // 5. OnlineExoPlayerActivity
        nopFlagSecureInOnCreate(
            "Lco/classplus/app/ui/common/offline/player/OnlineExoPlayerActivity;",
            "onCreate", "OnlineExoPlayerActivity"
        )
        // 6. CommonWebViewActivity
        nopFlagSecureInOnCreate(
            "Lco/classplus/app/ui/common/aboutus/CommonWebViewActivity;",
            "onCreate", "CommonWebViewActivity"
        )
        // 7. CommonRefreshWebViewActivity
        nopFlagSecureInOnCreate(
            "Lco/classplus/app/ui/common/aboutus/CommonRefreshWebViewActivity;",
            "onCreate", "CommonRefreshWebViewActivity"
        )
        // 8. PdfViewerActivity
        nopFlagSecureInOnCreate(
            "Lco/classplus/app/ui/common/pdfview/PdfViewerActivity;",
            "onCreate", "PdfViewerActivity"
        )
        // 9. ZoomWebViewActivity
        nopFlagSecureInOnCreate(
            "Lco/classplus/app/ui/common/zoom/ZoomWebViewActivity;",
            "onCreate", "ZoomWebViewActivity"
        )
        // 10. PlayVideoActivity
        nopFlagSecureInOnCreate(
            "Lco/classplus/app/ui/tutor/batchdetails/resources/playvideo/PlayVideoActivity;",
            "onCreate", "PlayVideoActivity"
        )
        // 11. YTPlayerActivity
        nopFlagSecureInOnCreate(
            "Lco/classplus/app/ui/tutor/batchdetails/resources/ytcustom/YTPlayerActivity;",
            "onCreate", "YTPlayerActivity"
        )
        // 12. CMSWebviewActivity
        nopFlagSecureInOnCreate(
            "Lco/classplus/app/ui/student/cms/web/CMSWebviewActivity;",
            "onCreate", "CMSWebviewActivity"
        )
        // 13. PeerChallengeWebViewActivity
        nopFlagSecureInOnCreate(
            "Lco/classplus/app/ui/student/peerchallenge/PeerChallengeWebViewActivity;",
            "onCreate", "PeerChallengeWebViewActivity"
        )
        // 14. WebTestActivity
        nopFlagSecureInOnCreate(
            "Lco/classplus/app/ui/student/testdetails/givetest/WebTestActivity;",
            "onCreate", "WebTestActivity"
        )
        // 15. SessionPreviewActivity
        nopFlagSecureInOnCreate(
            "Lco/classplus/app/ui/antmedia/ui/session/activities/SessionPreviewActivity;",
            "onCreate", "SessionPreviewActivity"
        )
        // 16. EndSessionActivity
        nopFlagSecureInOnCreate(
            "Lco/classplus/app/ui/antmedia/ui/session/newLive/endSession/EndSessionActivity;",
            "onCreate", "EndSessionActivity"
        )
        // 17. HMSLiveClassActivity
        nopFlagSecureInOnCreate(
            "Lco/classplus/app/ui/antmedia/ui/session/activities/HMSLiveClassActivity;",
            "onCreate", "HMSLiveClassActivity"
        )
        // 18. LiveSessionActivity
        nopFlagSecureInOnCreate(
            "Lco/classplus/app/ui/antmedia/ui/session/activities/LiveSessionActivity;",
            "onCreate", "LiveSessionActivity"
        )
    }
}

/**
 * Replaces the `setFlags(0x2000, 0x2000)` call in [definingClass]'s [methodName]
 * with `nop`. Looks for the pattern:
 *   const/16 vX, 0x2000
 *   invoke-virtual {win, X, X}, Landroid/view/Window;->setFlags(II)V
 * and nops the invoke-virtual.
 */
private fun nopFlagSecureInOnCreate(
    definingClass: String,
    methodName: String,
    label: String
) {
    val fingerprint = Fingerprint(
        definingClass = definingClass,
        name = methodName,
        isStatic = false,
        returnType = "V",
        parameters = listOf("Landroid/os/Bundle;"),
    )

    val method = fingerprint.method
    val instructions = method.implementation?.instructions
        ?: throw PatchException("$label: $methodName has no body")

    // Find the invoke-virtual setFlags(II)V on Landroid/view/Window;
    val setFlagsIndex = instructions.indexOfFirst { instruction ->
        val ref = (instruction as? ReferenceInstruction)?.reference
        ref is MethodReference &&
            ref.definingClass == "Landroid/view/Window;" &&
            ref.name == "setFlags" &&
            ref.parameters == listOf("I", "I") &&
            ref.returnType == "V"
    }

    if (setFlagsIndex < 0) {
        throw PatchException("$label: setFlags(0x2000, 0x2000) not found in $methodName")
    }

    // Verify the previous instruction is const/16 with 0x2000
    val prevIndex = setFlagsIndex - 1
    val prevInstr = instructions[prevIndex]
    val isConst2000 = prevInstr.opcode == Opcode.CONST_16 &&
        (prevInstr as OneRegisterInstruction).value == 0x2000

    if (!isConst2000) {
        throw PatchException("$label: Expected const/16 0x2000 before setFlags, got ${prevInstr.opcode}")
    }

    // Replace the setFlags invoke-virtual with nop
    method.replaceInstruction(setFlagsIndex, "nop")
}
