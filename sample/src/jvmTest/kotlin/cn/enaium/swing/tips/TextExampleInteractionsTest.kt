package cn.enaium.swing.tips

import androidx.compose.foundation.layout.width
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextInputSelection
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.runSkikoComposeUiTest
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import cn.enaium.swing.theme.SwingTheme
import cn.enaium.swing.tips.examples.CaretPositionTip
import cn.enaium.swing.tips.examples.ClearComboBoxItemSelectionTip
import cn.enaium.swing.tips.examples.DoubleClickInTabAreaToCreateNewTabTip
import cn.enaium.swing.tips.examples.EditableTreePathTip
import cn.enaium.swing.tips.examples.FilteredTableTip
import cn.enaium.swing.tips.examples.FocusAfterClosingCurrentTabTip
import cn.enaium.swing.tips.examples.GhostDragImageTip
import cn.enaium.swing.tips.examples.HTMLAttributeIDTip
import cn.enaium.swing.tips.examples.InsertTabIntoTextFieldTip
import cn.enaium.swing.tips.examples.InvokesStopCellEditingTip
import cn.enaium.swing.tips.examples.KeySelectionManagerTip
import cn.enaium.swing.tips.examples.LabelForRequestFocusTip
import cn.enaium.swing.tips.examples.LastLineEditableTextAreaTip
import cn.enaium.swing.tips.examples.LeafTreeCellEditorTip
import cn.enaium.swing.tips.examples.ListEditorTip
import cn.enaium.swing.tips.examples.LocalDateFilterTip
import cn.enaium.swing.tips.examples.MnemonicToolTipTip
import cn.enaium.swing.tips.examples.SelectAllButtonTip
import cn.enaium.swing.tips.examples.TipTextField
import java.time.LocalDate
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

@OptIn(ExperimentalTestApi::class)
class TextExampleInteractionsTest {
    @Test
    fun editableTreeKeepsTheLeafAfterItGetsItsParentsName() = runSkikoComposeUiTest {
        setContent { SwingTheme { EditableTreePathTip() } }
        val editor = onNode(hasSetTextAction() and hasText("soccer"))
        editor.performTextReplacement("sports")
        onNodeWithText("Rename leaf").performClick()
        onNode(hasSetTextAction() and hasText("sports")).performTextReplacement("football")
        onNodeWithText("Rename leaf").performClick()
        onNodeWithText("renamed sports -> football", substring = true).assertExists()
        onNodeWithText("tennis").assertExists()
    }

    @Test
    fun twoTreeEditorsRenameOnlyTheirSelectedNodes() = runSkikoComposeUiTest {
        setContent { SwingTheme { LeafTreeCellEditorTip() } }
        val editors = onAllNodes(hasSetTextAction())
        editors[1].performTextReplacement("Main.kt")
        onNodeWithText("Rename leaf only").performClick()
        editors[1].performTextReplacement("renamed.kt")
        onNodeWithText("Rename leaf only").performClick()
        editors[0].assertTextEquals("Main.kt")
        onNodeWithText("Default: Main.kt\nLeaf editor: renamed.kt (leaf)").assertExists()
        onAllNodes(hasText("Main.kt") and !hasSetTextAction()).assertCountEquals(2)
    }

    @Test
    fun committingAnEditorWithDuplicateLabelsChangesOneRow() = runSkikoComposeUiTest {
        setContent { SwingTheme { InvokesStopCellEditingTip() } }
        onNodeWithText("Start editing").performClick()
        onNode(hasSetTextAction()).performTextReplacement("child 2")
        onNodeWithText("Commit").performClick()
        onAllNodesWithText("child 2")[1].performMouseInput { click() }
        onNodeWithText("Start editing").performClick()
        onNode(hasSetTextAction()).performTextReplacement("final")
        onNodeWithText("Commit").performClick()
        onAllNodesWithText("child 2").assertCountEquals(1)
        onNodeWithText("final").assertExists()
    }

    @Test
    fun elementLookupRequiresAnEntireIdAttribute() = runSkikoComposeUiTest {
        setContent { SwingTheme { HTMLAttributeIDTip() } }
        val id = onNode(hasSetTextAction())
        val find = onNodeWithText("Element#getElement(id)")
        id.performTextReplacement("0")
        find.performClick()
        onNodeWithText("found: <span> id=0 · text=6", substring = true).assertExists()
        val acrossElements = "0'>6</span>7<span id='1"
        id.performTextReplacement(acrossElements)
        find.performClick()
        onNodeWithText("element id=$acrossElements not found").assertExists()
    }

    @Test
    fun caretControlsUseTheActiveEndOfASelection() = runSkikoComposeUiTest {
        setContent { SwingTheme { CaretPositionTip() } }
        onNode(hasSetTextAction()).performTextInputSelection(TextRange(2, 7))
        onNodeWithText("Caret index: 7 / 13").assertExists()
        onNodeWithText("◀").performClick()
        onNodeWithText("Caret index: 6 / 13").assertExists()
    }

    @Test
    fun backwardSelectionReportsAPositiveLength() = runSkikoComposeUiTest {
        setContent { SwingTheme { SelectAllButtonTip() } }
        onNode(hasSetTextAction()).performTextInputSelection(TextRange(7, 2))
        onNodeWithText("Selected 5 characters").assertExists()
    }

    @Test
    fun controlIInsertsATabAtTheActiveEnd() = runSkikoComposeUiTest {
        setContent { SwingTheme { InsertTabIntoTextFieldTip() } }
        val field = onNode(hasSetTextAction())
        field.performTextInputSelection(TextRange(1, 3))
        field.performKeyInput {
            keyDown(Key.CtrlLeft)
            keyDown(Key.I)
            keyUp(Key.I)
            keyUp(Key.CtrlLeft)
        }
        field.assertTextEquals("cod\te")
        assertEquals(TextRange(4), field.fetchSemanticsNode().config[SemanticsProperties.TextSelectionRange])
    }

    @Test
    fun labelMnemonicFocusesItsAssociatedField() = runSkikoComposeUiTest {
        setContent { SwingTheme { LabelForRequestFocusTip() } }
        val fields = onAllNodes(hasSetTextAction())
        fields[0].performSemanticsAction(SemanticsActions.RequestFocus)
        fields[0].performKeyInput {
            keyDown(Key.AltLeft)
            keyDown(Key.T)
            keyUp(Key.T)
            keyUp(Key.AltLeft)
        }
        fields[2].assertIsFocused()
    }

    @Test
    fun mnemonicActivatesItsButtonAndClearsAfterK() = runSkikoComposeUiTest {
        setContent { SwingTheme { MnemonicToolTipTip() } }
        val first = onNodeWithText("Hello World")
        first.performSemanticsAction(SemanticsActions.RequestFocus)
        first.performKeyInput {
            keyDown(Key.AltLeft)
            keyDown(Key.E)
            keyUp(Key.E)
            keyUp(Key.AltLeft)
        }
        onNodeWithText("Hello World -> Alt+F\nabcdefghijk -> Alt+A").assertExists()
        repeat(6) { first.performClick() }
        onNodeWithText("Hello World -> none\nabcdefghijk -> Alt+A").assertExists()
        first.performClick()
        onNodeWithText("Hello World -> Alt+A\nabcdefghijk -> Alt+A").assertExists()
    }

    @Test
    fun terminalLocksPastedCommandsAndPreservesTheirOutput() = runSkikoComposeUiTest {
        setContent { SwingTheme { LastLineEditableTextAreaTip() } }
        val field = onNode(hasSetTextAction())
        val prompt = "Can only edit last line, version 0.0\n> "
        field.performTextInput("first\nsecond\npartial")
        val transcript = prompt + "first\nfirst: command not found\n> second\nsecond: command not found\n> partial"
        field.assertTextEquals(transcript)
        field.performTextInput(" command")
        field.assertTextEquals("$transcript command")
        field.performTextReplacement(transcript.replace("first", "changed"))
        field.assertTextEquals("$transcript command")
        onNodeWithText("Last result: second: command not found").assertExists()
    }

    @Test
    fun removingTheLastListItemClearsTheEditorAndAddRestoresIt() = runSkikoComposeUiTest {
        setContent { SwingTheme { ListEditorTip() } }
        val remove = onNodeWithText("Remove")
        repeat(9) { remove.performClick() }
        remove.assertIsNotEnabled()
        onNodeWithText("Rename").assertIsNotEnabled()
        onNodeWithText("No selection").assertExists()
        onNodeWithText("Add").performClick()
        onNodeWithText("item 1 — selected").assertExists()
    }

    @Test
    fun clearingAComboRemovesItsDisplayItem() = runSkikoComposeUiTest {
        setContent { SwingTheme { ClearComboBoxItemSelectionTip() } }
        onNodeWithText("Clear").performClick()
        onNodeWithText("Selection: (none)").assertExists()
        onNodeWithText("(none)").assertDoesNotExist()
    }

    @Test
    fun choosingAMonthUpdatesBothEditors() = runSkikoComposeUiTest {
        setContent { SwingTheme { KeySelectionManagerTip() } }
        val fields = onAllNodes(hasSetTextAction())
        onNode(hasClickAction() and !hasSetTextAction()).performClick()
        onNodeWithText("June").performMouseInput { click() }
        fields[0].assertTextEquals("June")
        fields[1].assertTextEquals("June")
        onNodeWithText("Typed: June\nSelected: June").assertExists()
    }

    @Test
    fun aBackgroundTabDoesNotEnterTheFocusHistory() = runSkikoComposeUiTest {
        setContent { SwingTheme { FocusAfterClosingCurrentTabTip() } }
        onNodeWithText("add tab").performClick()
        onNodeWithText("MRU order: aa aa").assertExists()
        onNodeWithText("add tab with focus").performClick()
        onNodeWithText("MRU order: tab 2 > aa aa").assertExists()
    }

    @Test
    fun closingLastTabLeavesTheStripAvailable() = runSkikoComposeUiTest {
        setContent { SwingTheme { DoubleClickInTabAreaToCreateNewTabTip() } }
        onNode(hasClickAction() and hasText("x")).performClick()
        onNodeWithText("0 tab(s); selected:", substring = true).assertExists()
    }

    @Test
    fun rowFilterKeepsOriginalModelNumbers() = runSkikoComposeUiTest {
        setContent { SwingTheme { FilteredTableTip() } }
        onNodeWithText("display an odd number of rows").performClick()
        onNodeWithText("1").assertExists()
        onNodeWithText("3").assertExists()
        onNodeWithText("2").assertDoesNotExist()
        onNodeWithText("Visible rows: 7 / 14").assertExists()
    }

    @Test
    fun readOnlyFieldPaintsACaretWhenFocused() = runSkikoComposeUiTest {
        setContent {
            SwingTheme {
                var value by remember { mutableStateOf(TextFieldValue("read only", TextRange(4))) }
                TipTextField(value, { value = it }, Modifier.width(180.dp), caretColor = Color.Magenta, readOnly = true)
            }
        }
        val field = onNodeWithText("read only")
        field.performSemanticsAction(SemanticsActions.RequestFocus)
        val pixels = field.captureToImage().toPixelMap()
        assertTrue((0 until pixels.width).any { x ->
            (0 until pixels.height).count { y -> pixels[x, y] == Color.Magenta } >= 4
        })
        field.performKeyInput {
            keyDown(Key.Backspace)
            keyUp(Key.Backspace)
        }
        field.assertTextEquals("read only")
    }

    @Test
    fun calendarFilterIncludesTodayInItsThreeDayWindow() = runSkikoComposeUiTest {
        setContent { SwingTheme { LocalDateFilterTip() } }
        onNodeWithText("1 month").performMouseInput { click() }
        onNodeWithText("within 3 days before").performMouseInput { click() }
        val info = onNodeWithText("realLocalDate = ", substring = true).fetchSemanticsNode()
            .config[SemanticsProperties.Text].single().text
        val today = LocalDate.parse(info.lineSequence().first().substringAfter(" = "))
        assertTrue(today in LocalDate.now().minusDays(1)..LocalDate.now().plusDays(1))
        assertTrue("range = ${today.minusDays(2)} .. $today" in info)
        onNodeWithText(">").performClick()
        onNodeWithText("range = whole month", substring = true).assertExists()
    }

    @Test
    fun draggingASelectionMovesEverySelectedTile() = runSkikoComposeUiTest {
        setContent { SwingTheme { GhostDragImageTip() } }
        val source = onNodeWithText("item 1")
        val delta = onNodeWithText("item 4").fetchSemanticsNode().boundsInRoot.center -
            source.fetchSemanticsNode().boundsInRoot.center
        source.performMouseInput {
            moveTo(center)
            press()
            moveTo(center + delta / 2f)
            moveTo(center + delta)
            release()
        }
        onNodeWithText("selected=2, 3 · order=item 3, item 4, item 1, item 2,", substring = true).assertExists()
    }
}
