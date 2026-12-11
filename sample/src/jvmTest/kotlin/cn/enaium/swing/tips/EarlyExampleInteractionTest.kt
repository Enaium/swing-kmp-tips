package cn.enaium.swing.tips

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.SkikoComposeUiTest
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.runSkikoComposeUiTest
import androidx.compose.ui.text.TextRange
import cn.enaium.swing.theme.MetalLookAndFeel
import cn.enaium.swing.theme.SwingTheme
import cn.enaium.swing.tips.examples.BackupFileTip
import cn.enaium.swing.tips.examples.ChangeSelectedTabAfterClickingTip
import cn.enaium.swing.tips.examples.ColumnModelPersistenceTip
import cn.enaium.swing.tips.examples.DefaultEditorKitTip
import cn.enaium.swing.tips.examples.DisableColumnReorderingTip
import cn.enaium.swing.tips.examples.DnDBetweenListsTip
import cn.enaium.swing.tips.examples.DnDBetweenTreesTip
import cn.enaium.swing.tips.examples.DnDReorderTableTip
import cn.enaium.swing.tips.examples.RowFilterTip
import cn.enaium.swing.tips.examples.TableHeaderCheckBoxTip
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class EarlyExampleInteractionTest {
    @Test
    fun clearingAndDecodingRestoresTheSelectedColumnsOrderAndData() = runSkikoComposeUiTest {
        setContent { SwingTheme { ColumnModelPersistenceTip() } }
        onNodeWithText("1234567890").performMouseInput { click() }
        onNodeWithText("Move left").performClick()
        onNodeWithText("B, A, C").assertExists()
        onNodeWithText("XMLEncoder").performClick()
        onNodeWithText("clear").performClick()
        onNodeWithText("1234567890").assertDoesNotExist()
        onNodeWithText("XMLDecoder").performClick()
        onNodeWithText("B, A, C").assertExists()
        val first = onNodeWithText("1234567890").fetchSemanticsNode().boundsInRoot
        val second = onNodeWithText("aaa").fetchSemanticsNode().boundsInRoot
        assertTrue(first.right <= second.left)
    }

    @Test
    fun draggingOneHeaderWidthMovesExactlyOneColumn() = runSkikoComposeUiTest {
        setContent { SwingTheme { DisableColumnReorderingTip() } }
        dragBetween("String", "Integer")
        onNodeWithText("Columns: Integer | String | Boolean").assertExists()
        val integer = onNodeWithText("12").fetchSemanticsNode().boundsInRoot
        val name = onNodeWithText("aaa").fetchSemanticsNode().boundsInRoot
        assertTrue(integer.right <= name.left)
        onNodeWithText("Disable reordering by dragging columns").performClick()
        dragBetween("String", "Boolean")
        onNodeWithText("Columns: Integer | String | Boolean").assertExists()
    }

    @Test
    fun horizontalDragTransfersOnlyWhenReleasedOverTheOtherList() = runSkikoComposeUiTest {
        setContent { SwingTheme { DnDBetweenListsTip() } }
        val start = onNodeWithText("GREEN").fetchSemanticsNode().boundsInRoot.center
        val target = onAllNodesWithText("BLUE")[1].fetchSemanticsNode().boundsInRoot.center
        onRoot().performMouseInput {
            moveTo(start)
            press()
            moveTo(Offset(start.x + (target.x - start.x) / 2, start.y))
            release()
        }
        onNodeWithText("Left: RED, BLUE, GREEN, CYAN, ORANGE, PINK, MAGENTA    Right: RED, BLUE").assertExists()
        onRoot().performMouseInput {
            moveTo(start)
            press()
            moveTo(target)
            release()
        }
        onNodeWithText("Left: RED, BLUE, CYAN, ORANGE, PINK, MAGENTA    Right: RED, BLUE, GREEN").assertExists()
    }

    @Test
    fun draggingATableRowMovesTheRecordAndItsSelectionTogether() = runSkikoComposeUiTest {
        setContent { SwingTheme { DnDReorderTableTip() } }
        dragBetween("bbb", "DDD")
        onNodeWithText("aaa, 12, true\nCCC, 92, true\nDDD, 0, false\nbbb, 5, false").assertExists()
        onNodeWithText("Move down").assertIsNotEnabled()
        onNodeWithText("Move up").performClick()
        onNodeWithText("aaa, 12, true\nCCC, 92, true\nbbb, 5, false\nDDD, 0, false").assertExists()
    }

    private fun SkikoComposeUiTest.dragBetween(from: String, to: String) {
        val start = onNodeWithText(from).fetchSemanticsNode().boundsInRoot.center
        val end = onNodeWithText(to).fetchSemanticsNode().boundsInRoot.center
        onRoot().performMouseInput {
            moveTo(start)
            press()
            moveTo(end)
            release()
        }
    }

    @Test
    fun filteredTableHighlightsTheSameRecordAtItsNewIndex() = runSkikoComposeUiTest {
        val look = MetalLookAndFeel.copy(colors = MetalLookAndFeel.colors.copy(
            selectionBackground = Color.Magenta,
            inactiveSelectionBackground = Color.Magenta,
        ))
        setContent { SwingTheme(look) { RowFilterTip() } }
        onNodeWithText("Charlie").performMouseInput { click() }
        val query = onNode(hasSetTextAction())
        query.performTextReplacement("har")
        val row = onNodeWithText("Charlie").fetchSemanticsNode().boundsInRoot
        val pixels = onRoot().captureToImage().toPixelMap()
        assertEquals(Color.Magenta.toArgb(), pixels[row.right.toInt() - 2, row.center.y.toInt()].toArgb())
        query.performTextReplacement("no match")
        onNodeWithText("0 rows visible").assertExists()
    }

    @Test
    fun mixedHeaderClearsRowsAndEmptyHeaderChecksEveryRow() = runSkikoComposeUiTest {
        setContent { SwingTheme { TableHeaderCheckBoxTip() } }
        onNodeWithText("Alpha").performClick()
        onNodeWithText("Alpha").assertIsOn()
        onNodeWithText("▣ Select all rows").performClick()
        onNodeWithText("Alpha").assertIsOff()
        onNodeWithText("☐ Select all rows").performClick()
        onNodeWithText("Alpha").assertIsOn()
        onNodeWithText("Foxtrot").assertIsOn()
        onNodeWithText("☑ Select all rows").assertExists()
    }

    @Test
    fun closingEarlierTabKeepsTheActiveEditorAndClosingOthersCannotCreateATab() = runSkikoComposeUiTest {
        setContent { SwingTheme { ChangeSelectedTabAfterClickingTip() } }
        onNodeWithText("Tab: 2").performClick()
        onNode(hasSetTextAction()).performTextReplacement("my draft")
        onNodeWithContentDescription("Close Tab: 1").performClick()
        onNodeWithText("Tabs: 2   selected: Tab: 2").assertExists()
        onNode(hasSetTextAction()).assertTextEquals("my draft")
        repeat(2) { onNodeWithText("Close selected").performClick() }
        onNodeWithText("Close others").assertIsNotEnabled()
        onNodeWithText("No tabs remain. Use New tab to add one.").assertExists()
    }

    @Test
    fun treeRootCannotBeMovedAndTransferredBranchCanMoveBack() = runSkikoComposeUiTest {
        setContent { SwingTheme { DnDBetweenTreesTip() } }
        onNodeWithText("left").performMouseInput { click() }
        onNodeWithText("Move node →").assertIsNotEnabled()
        onNodeWithText("bbb").performMouseInput { click() }
        onNodeWithText("Move node →").performClick()
        onNodeWithText("Left children: aaa    Right children: ccc, ddd, bbb").assertExists()
        onNodeWithText("← Move node").performClick()
        onNodeWithText("Left children: aaa, bbb    Right children: ccc, ddd").assertExists()
    }

    @Test
    fun editorSelectAllChangesTheSelectionUsedByTheNextEdit() = runSkikoComposeUiTest {
        setContent { SwingTheme { DefaultEditorKitTip() } }
        val field = onNode(hasSetTextAction())
        onNodeWithText("Select all").performClick()
        assertEquals(TextRange(0, "Select and use the buttons".length), field.fetchSemanticsNode().config[SemanticsProperties.TextSelectionRange])
        field.performTextInput("new")
        field.assertTextEquals("new")
    }

    @Test
    fun rotationPreservesKeptBackupsAndEvictsTheOldestRotatingGeneration() = runSkikoComposeUiTest {
        setContent { SwingTheme { BackupFileTip() } }
        val create = onNodeWithText("Create new example.txt")
        repeat(5) { create.performClick() }
        onNodeWithText("Created example.txt backup #5\nkeep: #1, #2\nrotate: #4, #5\nremoved: #3").assertExists()
        onNodeWithText("clear").performClick()
        create.performClick()
        onNodeWithText("Created example.txt backup #6\nkeep: #1, #2\nrotate: #5, #6\nremoved: #4").assertExists()
    }
}
