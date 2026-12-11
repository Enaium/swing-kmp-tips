package cn.enaium.swing.tips

import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.doubleClick
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.pressKey
import androidx.compose.ui.test.runSkikoComposeUiTest
import cn.enaium.swing.theme.MetalLookAndFeel
import cn.enaium.swing.theme.SwingTheme
import cn.enaium.swing.tips.examples.CalendarFieldStepSizeTip
import cn.enaium.swing.tips.examples.IndeterminateCycleTimeTip
import cn.enaium.swing.tips.examples.PreventStartCellEditingTip
import cn.enaium.swing.tips.examples.RemoveButtonInComboItemTip
import cn.enaium.swing.tips.examples.SortTabsTip
import cn.enaium.swing.tips.examples.SortsOnUpdatesTip
import cn.enaium.swing.tips.examples.SynchronizedScrollTip
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class RangeExamplesTest {
    @Test
    fun scrollingEitherPaneMovesBothAxesProportionally() = runSkikoComposeUiTest(size = Size(680f, 380f)) {
        setContent { SwingTheme { SynchronizedScrollTip() } }
        val panes = onAllNodes(SemanticsMatcher.keyIsDefined(SemanticsProperties.HorizontalScrollAxisRange))
        panes.assertCountEquals(2)
        val left = panes[0].fetchSemanticsNode().config
        val right = panes[1].fetchSemanticsNode().config
        val x = SemanticsProperties.HorizontalScrollAxisRange
        val y = SemanticsProperties.VerticalScrollAxisRange
        assertTrue(left[x].maxValue() > right[x].maxValue() && right[y].maxValue() > left[y].maxValue())

        panes[0].performSemanticsAction(SemanticsActions.ScrollBy) { it(left[x].maxValue() / 2, left[y].maxValue() / 2) }
        waitForIdle()
        for (axis in listOf(x, y)) {
            assertEquals(0.5f, right[axis].value() / right[axis].maxValue(), 0.01f)
        }
        panes[1].performSemanticsAction(SemanticsActions.ScrollBy) { it(right[x].maxValue(), right[y].maxValue()) }
        waitForIdle()
        for (axis in listOf(x, y)) assertEquals(left[axis].maxValue(), left[axis].value())
    }

    @Test
    fun cycleSpinnerChangesTheTravelOfTheIndeterminateBlock() = runSkikoComposeUiTest {
        setContent { SwingTheme { IndeterminateCycleTimeTip() } }
        val spinner = onNode(hasSetTextAction())
        spinner.performClick().performTextReplacement("4000")
        mainClock.autoAdvance = false
        spinner.performKeyInput { pressKey(Key.Enter) }
        mainClock.advanceTimeByFrame()
        mainClock.advanceTimeByFrame()
        mainClock.advanceTimeBy(496)
        val bar = onNode(SemanticsMatcher.expectValue(SemanticsProperties.ProgressBarRangeInfo, ProgressBarRangeInfo.Indeterminate))
        val pixels = bar.captureToImage().toPixelMap()
        val first = (0 until pixels.width).first { pixels[it, pixels.height / 2] == MetalLookAndFeel.colors.progressBar }
        assertTrue(first.toFloat() / pixels.width in 0.12f..0.25f, "leading edge at $first of ${pixels.width}")
    }

    @Test
    fun removingOtherComboItemsPreservesSelectionUntilTheSelectedItemIsRemoved() = runSkikoComposeUiTest {
        setContent { SwingTheme { RemoveButtonInComboItemTip() } }
        onNodeWithText("Apple").performClick()
        onNodeWithText("Cherry").performClick()
        onNodeWithText("Cherry").performClick()
        onAllNodesWithText("✕")[0].performClick()
        onNodeWithText("Items: Banana, Cherry, Date\nSelected: Cherry").assertExists()
        onAllNodesWithText("✕")[1].performClick()
        onNodeWithText("Items: Banana, Date\nSelected: Date").assertExists()
        repeat(2) { onAllNodesWithText("✕")[0].performClick() }
        onNodeWithText("No items left").assertExists()
        onNodeWithText("Items: none\nSelected: none").assertExists()
    }

    @Test
    fun lastSortableTabCanBeRemovedAndReplaced() = runSkikoComposeUiTest {
        setContent { SwingTheme { SortTabsTip() } }
        repeat(3) { onNodeWithText("Delete").performClick() }
        onNodeWithText("Delete").assertIsNotEnabled()
        onNodeWithText("Sort").assertIsNotEnabled()
        onNodeWithText("Add").performClick()
        onNodeWithText("Content of 'Tab'").assertExists()
    }

    @Test
    fun changingAnIntegerResortsOnlyWhenEnabled() = runSkikoComposeUiTest {
        setContent { SwingTheme { SortsOnUpdatesTip() } }
        fun edit(old: String, new: String) {
            onNodeWithText(old).performMouseInput { doubleClick() }
            val editor = onNode(hasSetTextAction())
            editor.performTextReplacement(new)
            editor.performKeyInput { pressKey(Key.Enter) }
        }
        fun rowTop(value: String) = onNodeWithText(value).fetchSemanticsNode().boundsInRoot.top
        edit("0", "80")
        assertTrue(rowTop("80") < rowTop("3"))
        onNodeWithText("DefaultRowSorter#setSortsOnUpdates").performClick()
        edit("80", "81")
        assertTrue(rowTop("81") > rowTop("3"))
    }

    @Test
    fun calendarStepsCarryAcrossMinuteBoundaries() = runSkikoComposeUiTest {
        setContent { SwingTheme { CalendarFieldStepSizeTip() } }
        onAllNodesWithText("▼")[0].performClick()
        onNodeWithText("59:59, 000").assertExists()
        repeat(2) { onAllNodesWithText("▲")[1].performClick() }
        onNodeWithText("01:00, 000").assertExists()
    }

    @Test
    fun f2OnlyModeRejectsMouseEditsAndAcceptsKeyboardEditsInWritableColumns() = runSkikoComposeUiTest {
        setContent { SwingTheme { PreventStartCellEditingTip() } }
        onNodeWithText("start cell editing only F2").performClick()
        onNodeWithText("aaa").performMouseInput { doubleClick() }
        onNodeWithText("aaa").performKeyInput { pressKey(Key.F2) }
        onAllNodes(hasSetTextAction()).assertCountEquals(0)
        onNodeWithText("eee").performMouseInput { doubleClick() }
        onAllNodes(hasSetTextAction()).assertCountEquals(0)
        onNodeWithText("eee").performKeyInput { pressKey(Key.F2) }
        val editor = onNode(hasSetTextAction())
        editor.performTextReplacement("edited")
        editor.performKeyInput { pressKey(Key.Enter) }
        onNodeWithText("edited").assertExists()
    }
}
