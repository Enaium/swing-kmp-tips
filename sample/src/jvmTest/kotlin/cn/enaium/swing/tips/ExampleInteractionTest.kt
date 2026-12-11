package cn.enaium.swing.tips

import androidx.compose.foundation.layout.size
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertWidthIsAtLeast
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.runSkikoComposeUiTest
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import cn.enaium.swing.theme.MetalLookAndFeel
import cn.enaium.swing.theme.SwingTheme
import cn.enaium.swing.tips.examples.AnalogClockFace
import cn.enaium.swing.tips.examples.CommonParentTreePathTip
import cn.enaium.swing.tips.examples.DraggableToolTipTip
import cn.enaium.swing.tips.examples.GetLineTextTip
import cn.enaium.swing.tips.examples.LineNumberTip
import cn.enaium.swing.tips.examples.YesLastOptionPaneTip
import kotlinx.datetime.LocalTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class ExampleInteractionTest {
    @Test
    fun clockPaintsAllThreeHandsAtTheSuppliedTime() = runSkikoComposeUiTest(density = Density(1f)) {
        val look = MetalLookAndFeel.copy(colors = MetalLookAndFeel.colors.copy(
            fieldBackground = Color.White, foreground = Color.Blue, error = Color.Red,
        ))
        setContent { SwingTheme(look) { AnalogClockFace(LocalTime(3, 30, 45), Modifier.size(180.dp).testTag("dial")) } }
        val face = onNodeWithTag("dial").captureToImage().toPixelMap()
        assertEquals(Color.Blue, face[120, 98], "Hour hand between three and four")
        assertEquals(Color.Blue, face[86, 130], "Minute hand just past six")
        val secondHand = face[50, 90]
        assertTrue(secondHand.red > 0.9f && secondHand.green < 0.5f, "Second hand pointing at nine")
    }

    @Test
    fun extendingASelectionShowsItsSharedAncestor() = runSkikoComposeUiTest {
        setContent { SwingTheme { CommonParentTreePathTip() } }
        val first = onNodeWithText("apple")
        first.performMouseInput { click(center) }
        onNodeWithText("Shared path: root / alpha / apple").assertExists()
        first.performKeyInput {
            keyDown(Key.ShiftLeft)
            pressKey(Key.DirectionDown)
            keyUp(Key.ShiftLeft)
        }
        onNodeWithText("Shared path: root / alpha").assertExists()
        first.performKeyInput {
            keyDown(Key.ShiftLeft)
            pressKey(Key.MoveEnd)
            keyUp(Key.ShiftLeft)
        }
        onNodeWithText("Shared path: root").assertExists()
    }

    @Test
    fun inputDialogsApplyTheChosenOrderAndReportTheResult() = runSkikoComposeUiTest(size = Size(640f, 420f)) {
        setContent { SwingTheme { YesLastOptionPaneTip() } }
        onNodeWithText("Default button order").performClick()
        val confirm = onNodeWithText("OK")
        val cancel = onNodeWithText("Cancel")
        assertTrue(confirm.fetchSemanticsNode().boundsInRoot.left < cancel.fetchSemanticsNode().boundsInRoot.left)
        cancel.performClick()
        onNodeWithText("Cancelled").assertExists()
        onNodeWithText("Affirmative button last").performClick()
        assertTrue(cancel.fetchSemanticsNode().boundsInRoot.right <= confirm.fetchSemanticsNode().boundsInRoot.left)
        onNode(hasSetTextAction()).performTextInput("accepted")
        confirm.performClick()
        onNodeWithText("Input: accepted").assertExists()
    }

    @Test
    fun lineGuttersLeaveUsableSpaceForEditingAndCounting() = runSkikoComposeUiTest(size = Size(580f, 420f)) {
        val showCommentCounter = mutableStateOf(true)
        setContent { SwingTheme { if (showCommentCounter.value) GetLineTextTip() else LineNumberTip() } }
        val editor = onNode(hasSetTextAction())
        editor.assertWidthIsAtLeast(240.dp).performTextReplacement("first\n#comment\nlast")
        onNodeWithText("count commented lines", substring = true).performClick()
        onNodeWithText("commented lines: 1").assertExists()
        runOnIdle { showCommentCounter.value = false }
        editor.assertWidthIsAtLeast(240.dp).performTextReplacement("a long logical line ".repeat(12) + "\nsecond line")
        onNodeWithText("2 lines").assertExists()
    }

    @Test
    fun tooltipCanBeGrabbedAgainAfterDraggingPastThePreviewEdge() = runSkikoComposeUiTest(size = Size(480f, 380f)) {
        setContent { SwingTheme { DraggableToolTipTip() } }
        val tip = onNodeWithText("Drag this tooltip with the mouse.")
        val start = tip.fetchSemanticsNode().boundsInRoot
        tip.performMouseInput {
            moveTo(center)
            press()
            moveBy(Offset(650f, 500f))
            release()
        }
        val edge = tip.fetchSemanticsNode().boundsInRoot
        assertTrue(edge.left > start.left && edge.top > start.top)
        assertTrue(edge.width >= start.width && edge.height >= start.height)
        tip.performMouseInput {
            moveTo(center)
            press()
            moveBy(Offset(-70f, -60f))
            release()
        }
        val returned = tip.fetchSemanticsNode().boundsInRoot
        assertTrue(returned.left < edge.left && returned.top < edge.top)
    }
}
