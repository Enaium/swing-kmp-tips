package cn.enaium.swing.tips

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.asSkiaBitmap
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.isRoot
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.runSkikoComposeUiTest
import java.io.File
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue
import org.jetbrains.skia.EncodedImageFormat
import org.jetbrains.skia.Image

@OptIn(ExperimentalTestApi::class)
class GalleryThemeTest {
    @Test
    fun catalogIncludesNativeAndFlatLafThemes() {
        assertEquals(60, GalleryThemes.size)
        assertEquals("metal", GalleryThemes.first().id)
        assertEquals(52, GalleryThemes.count { it.id.startsWith("flat-") })
        assertTrue(GalleryThemes.any { it.id == "flat-dark" })
        assertEquals(GalleryThemes.size, GalleryThemes.distinctBy { it.id }.size)
    }

    @Test
    fun themeSelectorSwitchesTheWholeGallery() = runSkikoComposeUiTest(size = Size(1280f, 860f)) {
        setContent { App() }
        waitForIdle()

        var currentTheme = "Metal"

        fun selectTheme(name: String) {
            onNodeWithText(currentTheme).performClick()
            waitForIdle()
            onNodeWithText(name).performScrollTo().performClick()
            waitForIdle()
            onNodeWithText(name).assertExists()
            currentTheme = name
        }

        selectTheme("FlatLaf Light")
        captureGallery("theme-flat-light.png")
        selectTheme("FlatLaf Dark")
        captureGallery("theme-flat-dark.png")
        selectTheme("Metal")
        captureGallery("theme-metal.png")
    }
}

@OptIn(ExperimentalTestApi::class)
internal fun ComposeUiTest.captureGallery(name: String) {
    val bitmap = onAllNodes(isRoot())[0].captureToImage()
    val image = Image.makeFromBitmap(bitmap.asSkiaBitmap())
    val data = image.encodeToData(EncodedImageFormat.PNG) ?: error("PNG encoding failed")
    val directory = File("build/screenshots").apply { mkdirs() }
    File(directory, name).writeBytes(data.bytes)
}
