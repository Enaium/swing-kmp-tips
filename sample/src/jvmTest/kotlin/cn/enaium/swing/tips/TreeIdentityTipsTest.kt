package cn.enaium.swing.tips

import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.runSkikoComposeUiTest
import cn.enaium.swing.theme.MetalLookAndFeel
import cn.enaium.swing.theme.SwingTheme
import cn.enaium.swing.tips.examples.AddNodeTip
import cn.enaium.swing.tips.examples.BreadcrumbListTip
import kotlin.test.Test
import kotlin.test.assertEquals

@OptIn(ExperimentalTestApi::class)
class TreeIdentityTipsTest {
    @Test
    fun breadcrumbSelectsTheDisplayedBlueLeaf() = runSkikoComposeUiTest {
        setContent { SwingTheme { BreadcrumbListTip() } }
        val colorsRow = onAllNodesWithText("Colors")[1].fetchSemanticsNode().boundsInRoot
        val buttons = onAllNodes(hasClickAction())
        val disclosure = buttons.fetchSemanticsNodes().indexOfLast {
            val bounds = it.boundsInRoot
            colorsRow.center.y in bounds.top..bounds.bottom && bounds.right <= colorsRow.left
        }
        buttons[disclosure].performClick()

        val blueRow = onAllNodesWithText("blue")[1].fetchSemanticsNode().boundsInRoot
        val pixels = onRoot().captureToImage().toPixelMap()
        val background = pixels[blueRow.right.toInt() + 1, blueRow.center.y.toInt()]
        assertEquals(MetalLookAndFeel.colors.selectionBackground.toArgb(), background.toArgb())
    }

    @Test
    fun addingChildrenRetainsTheSelectedBranchAcrossCopies() = runSkikoComposeUiTest {
        setContent { SwingTheme { AddNodeTip() } }
        onNodeWithText("colors").performMouseInput { click() }
        onNodeWithText("Add to selected").performClick()
        onNodeWithText("blue").assertExists()
        onNodeWithText("Add to selected").performClick()
        onNodeWithText("Selected: colors\nNodes: 9").assertExists()
    }
}
