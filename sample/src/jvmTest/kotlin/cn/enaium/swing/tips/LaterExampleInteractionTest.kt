package cn.enaium.swing.tips

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.click
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.test.performMouseInput
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.test.runSkikoComposeUiTest
import androidx.compose.ui.unit.dp
import cn.enaium.swing.theme.SwingTheme
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.hasAnyDescendant
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.performSemanticsAction
import cn.enaium.swing.tips.examples.LabelForDisplayedMnemonicTip
import cn.enaium.swing.tips.examples.MenuBarOverflowMenuTip
import cn.enaium.swing.tips.examples.MultiClickThreshholdTip
import cn.enaium.swing.tips.examples.StayOpenCheckBoxMenuItemTip
import cn.enaium.swing.tips.examples.SynchronizedScrollingTablesTip
import cn.enaium.swing.tips.examples.TabWithCloseButtonTip
import cn.enaium.swing.tips.examples.TableCellTransferHandlerTip
import cn.enaium.swing.tips.examples.TabbedPaneWithButtonTip
import cn.enaium.swing.tips.examples.TabbedPaneWithCheckBoxTip
import cn.enaium.swing.tips.examples.TableNextMatchKeyHandlerTip
import cn.enaium.swing.tips.examples.TerminateEditTip
import cn.enaium.swing.tips.examples.TimeZoneTip
import cn.enaium.swing.tips.examples.TreeSelectionTip
import cn.enaium.swing.tips.examples.WeeklyScheduleCalendarTip
import cn.enaium.swing.tips.examples.WindowClosingTip
import cn.enaium.swing.tips.examples.ZipFileTip
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

@OptIn(ExperimentalTestApi::class)
class LaterExampleInteractionTest {
    @Test
    fun rapidPressIsSuppressedAndLaterPressCounts() = runSkikoComposeUiTest {
        setContent { SwingTheme { MultiClickThreshholdTip() } }
        onNodeWithText("click").performMouseInput {
            click()
            advanceEventTime(50)
            click()
            advanceEventTime(400)
            click()
        }
        onNodeWithText("Clicks: 2").assertExists()
    }

    @Test
    fun mnemonicFieldRetainsTheCaretBetweenKeystrokes() = runSkikoComposeUiTest {
        setContent { SwingTheme { LabelForDisplayedMnemonicTip() } }
        val field = onNode(hasSetTextAction())
        field.performTextInput("a")
        field.performTextInput("b")
        onNodeWithText("Name: ab").assertExists()
    }

    @Test
    fun closingAnEarlierTabKeepsTheSelectedPage() = runSkikoComposeUiTest {
        setContent { SwingTheme { TabWithCloseButtonTip() } }
        onNodeWithText("Second Tab").performMouseInput { click() }
        onNodeWithContentDescription("Close Tab 1").performClick()
        onNodeWithText("Second Tab content").assertExists()
        onNodeWithContentDescription("Close Second Tab").performClick()
        onNodeWithContentDescription("Close 3rd Tab").performClick()
        onNodeWithText("0 tabs").assertExists()
        onNodeWithText("Add tab").performClick()
        onNodeWithText("Tab 4 content").assertExists()
    }

    @Test
    fun removeAllAllowsAnEmptyPaneAndANewTab() = runSkikoComposeUiTest {
        setContent { SwingTheme { TabbedPaneWithButtonTip() } }
        onNodeWithText("removeAll").performClick()
        onNodeWithText("0 tab(s) · selected none").assertExists()
        onNodeWithText("+").performClick()
        onNodeWithText("title1 content").assertExists()
    }

    @Test
    fun detailsCheckboxSelectsItsNewPage() = runSkikoComposeUiTest {
        setContent { SwingTheme { TabbedPaneWithCheckBoxTip() } }
        onNodeWithText("Details").performClick()
        onNodeWithText("Preferences panel").assertExists()
        onNodeWithText("Details").performClick()
        onNodeWithText("Quick preferences panel").assertExists()
    }

    @Test
    fun pendingCellEditKeepsItsOriginalRow() = runSkikoComposeUiTest {
        setContent { SwingTheme { TerminateEditTip() } }
        onNode(hasSetTextAction()).performTextReplacement("revised")
        onNodeWithText("Start edit").performClick()
        onNodeWithText("bbb").performMouseInput { click() }
        onNodeWithText("Focus lost").performClick()
        onNodeWithText("bbb").assertExists()
        onNodeWithText("focusLost stop: (0, 0) = revised", substring = true).assertExists()
    }

    @Test
    fun enterCyclesPrefixMatchesAndWraps() = runSkikoComposeUiTest {
        setContent { SwingTheme { TableNextMatchKeyHandlerTip() } }
        val field = onNode(hasSetTextAction())
        field.performClick()
        field.performTextReplacement("b")
        for (match in listOf(2, 3, 1)) {
            field.performKeyInput { keyDown(Key.Enter); keyUp(Key.Enter) }
            onNodeWithText("$match / 3").assertExists()
        }
    }

    @Test
    fun firstContiguousSelectionEstablishesAnAnchor() = runSkikoComposeUiTest {
        setContent { SwingTheme { TreeSelectionTip() } }
        onNodeWithText("Contiguous").performClick()
        onNodeWithText("red").performMouseInput { click() }
        onNodeWithText("blue").performMouseInput { click() }
        onNodeWithText("3 selected: red, green, blue").assertExists()
        onNodeWithText("Single").performClick()
        onNodeWithText("1 selected: red").assertExists()
    }

    @Test
    fun overflowTracksAvailableWidthAndDispatchesEitherKindOfItem() = runSkikoComposeUiTest {
        val width = mutableStateOf(540.dp)
        setContent { SwingTheme { Box(Modifier.width(width.value)) { MenuBarOverflowMenuTip() } } }
        onNodeWithText("Help").performClick()
        onNodeWithText("Selected: Help").assertExists()
        onNodeWithText("»").assertDoesNotExist()
        runOnIdle { width.value = 270.dp }
        onNodeWithText("Window").assertDoesNotExist()
        onNodeWithText("»").performClick()
        onNodeWithText("Window").performClick()
        onNodeWithText("Selected: Window").assertExists()
    }

    @Test
    fun checkboxPopupStaysOpenAcrossTwoSelections() = runSkikoComposeUiTest {
        setContent { SwingTheme { StayOpenCheckBoxMenuItemTip() } }
        onNodeWithText("Option 2").assertDoesNotExist()
        onNodeWithText("Show options").performClick()
        onNodeWithText("Option 2").performClick()
        onNodeWithText("Option 3").performClick()
        onNodeWithText("Option 1: true\nOption 2: true\nOption 3: true").assertExists()
    }

    @Test
    fun parsingAnOffsetDatePreservesTheInstantAcrossMidnight() = runSkikoComposeUiTest {
        setContent { SwingTheme { TimeZoneTip() } }
        onNodeWithText("2026-11-30T03:00:00+09:00").assertExists()
        onNodeWithText("parse").performClick()
        onNodeWithText("2026-11-29T18:00:00Z", substring = true).assertExists()
        onNodeWithText("2026-11-30T03:00:00+09:00").performTextReplacement("nonsense 03:00:00")
        onNodeWithText("parse").performClick()
        onNodeWithText("error\n2026-11-29T18:00:00Z", substring = true).assertExists()
    }

    @Test
    fun filteringTheSelectedRowDisablesCopy() = runSkikoComposeUiTest {
        setContent { SwingTheme { TableCellTransferHandlerTip() } }
        onNodeWithText("Copy icon").performClick()
        onNodeWithText("bbb").performClick()
        onNodeWithText("Filter dropped icons").performClick()
        onNodeWithText("Selected: none | dropped: 1 icon(s)").assertExists()
        onNodeWithText("Copy icon").assertIsNotEnabled()
    }

    @Test
    fun scrollingTheFrozenColumnsAlsoScrollsTheDataColumns() = runSkikoComposeUiTest {
        setContent { SwingTheme { SynchronizedScrollingTablesTip() } }
        val left = onNode(SemanticsMatcher.keyIsDefined(SemanticsProperties.VerticalScrollAxisRange) and
            hasAnyDescendant(hasText("A1")) and !hasAnyDescendant(hasText("B1")))
        left.performSemanticsAction(SemanticsActions.ScrollBy) { it(0f, 100f) }
        val leftRow = onNodeWithText("A6").fetchSemanticsNode().boundsInRoot
        val rightRow = onNodeWithText("B6").fetchSemanticsNode().boundsInRoot
        assertEquals(leftRow.top, rightRow.top)
    }

    @Test
    fun switchingCalendarLayoutReselectsTheSameDate() = runSkikoComposeUiTest {
        val today = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date
        setContent { SwingTheme { WeeklyScheduleCalendarTip() } }
        onNodeWithText("Schedule for $today").assertExists()
        onNodeWithText("Mon").performClick()
        onNodeWithText("Center Today").performClick()
        onNodeWithText("selected=$today / today=$today").assertExists()
    }

    @Test
    fun cancellingKeepsDraftAndDiscardRestoresSavedDocument() = runSkikoComposeUiTest {
        setContent { SwingTheme { WindowClosingTip() } }
        onNode(hasSetTextAction()).performTextReplacement("saved copy")
        onNodeWithText("save").performClick()
        onNode(hasSetTextAction()).performTextReplacement("draft")
        onNodeWithText("exit").performClick()
        onNodeWithText("Cancel").performClick()
        onNodeWithText("draft").assertExists()
        onNodeWithText("exit").performClick()
        onNodeWithText("No").performClick()
        onNodeWithText("Reopen document").performClick()
        onNodeWithText("saved copy").assertExists()
    }

    @Test
    fun extractingAnArchiveWritesTheTargetAndPreservesTheSource() = runSkikoComposeUiTest {
        setContent { SwingTheme { ZipFileTip() } }
        onNodeWithText("zip").performClick()
        onNodeWithText("select directory").performClick()
        onNodeWithText("overwrite existing files").performClick()
        onNodeWithText("unzip").performClick()
        onNodeWithText("docs.zip -> work/unzipped (3 extracted, 0 skipped)", substring = true).assertExists()
        onNodeWithText("source: ").assertExists()
        onNodeWithText("unzip").performClick()
        onNodeWithText("docs.zip -> work/unzipped (0 extracted, 3 skipped)", substring = true).assertExists()
    }
}
