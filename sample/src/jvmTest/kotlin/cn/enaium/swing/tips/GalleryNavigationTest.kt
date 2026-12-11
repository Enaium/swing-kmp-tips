package cn.enaium.swing.tips

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.runSkikoComposeUiTest
import cn.enaium.swing.tips.gallery.tipEntries
import kotlin.test.Test
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class GalleryNavigationTest {
    @Test
    fun filterAndNavigationUseTheSameVisibleTips() = runSkikoComposeUiTest(size = Size(1040f, 640f)) {
        setContent { App() }
        val input = onAllNodes(hasSetTextAction()).onFirst()
        input.performTextReplacement("  selectall  ")
        onNodeWithText(tipEntries.single { it.title == "SelectAll" }.sourcePath).assertIsDisplayed()
        onNodeWithText("◀").assertIsNotEnabled()
        onNodeWithText("▶").performClick()
        onNodeWithText(tipEntries.single { it.title == "SelectAllButton" }.sourcePath).assertIsDisplayed()
        onNodeWithText("View").performClick()
        onNodeWithText("First Tip").performClick()
        onNodeWithText(tipEntries.single { it.title == "SelectAll" }.sourcePath).assertIsDisplayed()

        input.performTextReplacement("there-is-no-such-example")
        onNodeWithText("No matching tips").assertIsDisplayed()
        onNodeWithText("0 / 0").assertIsDisplayed()
        onNodeWithText("▶").assertIsNotEnabled()
        onNodeWithText("◀").assertIsNotEnabled()
        input.performTextReplacement("")
        onNodeWithText("View").performClick()
        onNodeWithText("Last Tip").performClick()
        val last = tipEntries.sortedBy { it.category.ordinal }.last()
        onNode(hasText(last.title) and hasAnyAncestor(hasContentDescription("Tip navigator"))).assertIsDisplayed()
        onNodeWithText(last.sourcePath).assertIsDisplayed()
        onNodeWithText("▶").assertIsNotEnabled()
    }

    @Test
    fun narrowWindowCanBrowseThenOpenTheTipAtFullWidth() = runSkikoComposeUiTest(size = Size(360f, 640f)) {
        setContent { App() }
        val rightAligned = onNodeWithText("Right aligned")
        val firstButton = onNodeWithText("120dp").fetchSemanticsNode().boundsInRoot
        assertTrue(rightAligned.fetchSemanticsNode().boundsInRoot.top >= firstButton.bottom)
        rightAligned.assertIsDisplayed().performClick()
        onNodeWithText("Right-aligned button clicked").assertIsDisplayed()
        onNodeWithText("default").performClick()
        onNodeWithText("Examples").performClick()
        onNodeWithText("Back to tip").performClick()
        onNodeWithText("Natural-width button clicked").assertIsDisplayed()
        onNodeWithText("Examples").performClick()
        onAllNodes(hasSetTextAction()).onFirst().performTextReplacement("ScreenResolution")
        val result = onNode(hasText("ScreenResolution") and hasAnyAncestor(hasContentDescription("Tip navigator")))
        result.performClick()
        onNodeWithContentDescription("Tip navigator").assertDoesNotExist()
        onNodeWithText("Window pixels: 360 × 640").assertIsDisplayed()
        onNodeWithText("Panel pixels: ", substring = true).assertIsDisplayed()
        captureGallery("tips-narrow.png")
        onNodeWithText("Examples").performClick()
        result.assertIsDisplayed()
        onNodeWithText("Back to tip").performClick()
        onNodeWithText("Window pixels: 360 × 640").assertIsDisplayed()
    }
}
