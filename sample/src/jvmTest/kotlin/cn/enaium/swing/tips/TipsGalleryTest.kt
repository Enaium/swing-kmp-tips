package cn.enaium.swing.tips

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.test.ComposeUiTest
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToKey
import androidx.compose.ui.test.runSkikoComposeUiTest
import cn.enaium.swing.tips.gallery.TipEntry
import cn.enaium.swing.tips.gallery.tipEntries
import kotlin.test.Test
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class TipsGalleryTest {
    @Test
    fun allTipsCompose() = runSkikoComposeUiTest(size = Size(1280f, 860f)) {
        setContent { App() }
        waitForIdle()
        assertTrue(tipEntries.size == 1212)
        captureGallery("tips-first.png")

        tipEntries.drop(1).forEach { tip ->
            openTip(tip)
            captureGallery("tips-${tip.id}.png")
        }
        captureGallery("tips-last.png")
    }

    @Test
    fun navigatorOpensDistantExamplesAcrossGroups() = runSkikoComposeUiTest(size = Size(1040f, 680f)) {
        setContent { App() }
        for (title in listOf("ZoomLevelsSlider", "TableOfContentsTree", "ButtonWidth")) {
            openTip(tipEntries.single { it.title == title })
        }
    }

    private fun ComposeUiTest.openTip(tip: TipEntry) {
        onNodeWithContentDescription("Tip navigator").performScrollToKey(tip.id)
        onNode(hasText(tip.title) and hasAnyAncestor(hasContentDescription("Tip navigator"))).performClick()
        onNodeWithText(tip.sourcePath).assertExists()
    }
}
