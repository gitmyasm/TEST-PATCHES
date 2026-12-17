package app.template.patches.aptiplus

import app.morphe.patcher.patch.resourcePatch
import org.w3c.dom.Element

private fun Element.elements(tag: String): List<Element> {
    val nodes = getElementsByTagName(tag)
    return (0 until nodes.length).map { nodes.item(it) as Element }
}

/**
 * Allows screenshots and screen recording across the entire app.
 *
 * APTI PLUS sets `FLAG_SECURE` (WindowManager.LayoutParams.FLAG_SECURE = 8192)
 * on 18 different activities (video players, live sessions, PDF viewer, webviews,
 * etc.), which blocks screenshots and screen recording on those screens.
 *
 * Adding `android:allowScreenCapture="true"` to the <application> element in
 * AndroidManifest.xml overrides FLAG_SECURE for all activities, allowing
 * screenshots and screen recording everywhere.
 *
 * This is a single manifest-level change instead of patching 18 separate
 * activity classes.
 */
@Suppress("unused")
val allowScreenshotAndRecordPatch = resourcePatch(
    name = "Allow Screenshot & Screen Record",
    description = "Allows screenshots and screen recording on all app screens by " +
        "adding android:allowScreenCapture=\"true\" to the manifest. " +
        "The app sets FLAG_SECURE on 18 activities (video, live, PDF, webview) " +
        "which blocks capture; this manifest flag overrides all of them at once.",
    default = true,
) {
    compatibleWith(COMPATIBILITY_APTI_PLUS)

    execute {
        document("AndroidManifest.xml").use { document ->
            val manifest = document.documentElement
            manifest.elements("application").forEach { app ->
                app.setAttribute("android:allowScreenCapture", "true")
            }
        }
    }
}
