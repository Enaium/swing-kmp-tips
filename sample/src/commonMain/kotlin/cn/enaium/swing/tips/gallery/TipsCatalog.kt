package cn.enaium.swing.tips.gallery

import androidx.compose.runtime.Composable
import cn.enaium.swing.tips.examples.AddNodeTip
import cn.enaium.swing.tips.examples.AddRemoveTableColumnTip
import cn.enaium.swing.tips.examples.AddRowTip
import cn.enaium.swing.tips.examples.AlignedLabelTip
import cn.enaium.swing.tips.examples.AllFontsTip
import cn.enaium.swing.tips.examples.AutoScrollOnFocusTip
import cn.enaium.swing.tips.examples.BasicComboPopupTip
import cn.enaium.swing.tips.examples.BlinkLabelTip
import cn.enaium.swing.tips.examples.ButtonGroupEmptySelectionTip
import cn.enaium.swing.tips.examples.ButtonWidthTip
import cn.enaium.swing.tips.examples.ButtonsInListCellTip
import cn.enaium.swing.tips.examples.CaretColorTip
import cn.enaium.swing.tips.examples.CaretPositionTip
import cn.enaium.swing.tips.examples.ClearComboBoxItemSelectionTip
import cn.enaium.swing.tips.examples.ClearTableTip
import cn.enaium.swing.tips.examples.ComboBoxAsButtonWhenNotEditableTip
import cn.enaium.swing.tips.examples.ComboBoxEnterSelectablePopupTip
import cn.enaium.swing.tips.examples.DefaultButtonTip
import cn.enaium.swing.tips.examples.EmptySelectionListTip
import cn.enaium.swing.tips.examples.ExpandAllNodesTip
import cn.enaium.swing.tips.examples.FocusColorTip
import cn.enaium.swing.tips.examples.HideCaretTip
import cn.enaium.swing.tips.examples.HtmlColorCodesTip
import cn.enaium.swing.tips.examples.HtmlDisableTip
import cn.enaium.swing.tips.examples.HtmlLabelTextTip
import cn.enaium.swing.tips.examples.InsertNodeIntoTip
import cn.enaium.swing.tips.examples.InsertSiblingNodeTip
import cn.enaium.swing.tips.examples.KeySelectionManagerTip
import cn.enaium.swing.tips.examples.LabelForDisplayedMnemonicTip
import cn.enaium.swing.tips.examples.ListMouseSelectionTip
import cn.enaium.swing.tips.examples.LoopComboBoxTip
import cn.enaium.swing.tips.examples.MaximumRowCountTip
import cn.enaium.swing.tips.examples.MultiClickThreshholdTip
import cn.enaium.swing.tips.examples.PasswordViewTip
import cn.enaium.swing.tips.examples.RadioCardTip
import cn.enaium.swing.tips.examples.RemoveTableHeaderTip
import cn.enaium.swing.tips.examples.SelectAllButtonTip
import cn.enaium.swing.tips.examples.SelectAllTip
import cn.enaium.swing.tips.examples.SelectNextRowTip
import cn.enaium.swing.tips.examples.SelectionKeeperTip
import cn.enaium.swing.tips.examples.ShowsRootHandlesTip
import cn.enaium.swing.tips.examples.TableBorderTip
import cn.enaium.swing.tips.examples.TableHeaderAndFooterTip
import cn.enaium.swing.tips.examples.TextFieldActionListenerTip
import cn.enaium.swing.tips.examples.TextFieldMarginTip
import cn.enaium.swing.tips.examples.ToggleButtonGroupTip
import cn.enaium.swing.tips.examples.TraverseAllNodesTip
import cn.enaium.swing.tips.examples.TreeClearSelectionTip
import cn.enaium.swing.tips.examples.VisibleListSizeInScrollPaneTip
import cn.enaium.swing.tips.examples.WatermarkInTextFieldTip

import cn.enaium.swing.tips.examples.AnimatedCursorTip
import cn.enaium.swing.tips.examples.AnimatedTreeNodeTip
import cn.enaium.swing.tips.examples.AnimeIconTip
import cn.enaium.swing.tips.examples.AutomaticallyResizeFontTip
import cn.enaium.swing.tips.examples.BackgroundButtonIconTip
import cn.enaium.swing.tips.examples.BorderPaintedFlatTip
import cn.enaium.swing.tips.examples.BorderSeparatorTip
import cn.enaium.swing.tips.examples.BrickLayoutTip
import cn.enaium.swing.tips.examples.ButtonPaintedTip
import cn.enaium.swing.tips.examples.CarouselCardLayoutTip
import cn.enaium.swing.tips.examples.CenterLayoutTip
import cn.enaium.swing.tips.examples.CentredBackgroundBorderTip
import cn.enaium.swing.tips.examples.CheckBoxColorTip
import cn.enaium.swing.tips.examples.ClippedHtmlLabelTip
import cn.enaium.swing.tips.examples.ColorChooserPanelTip
import cn.enaium.swing.tips.examples.ColorChooserPreviewTextTip
import cn.enaium.swing.tips.examples.ColorChooserRgbaHexCodeTip
import cn.enaium.swing.tips.examples.ColorChooserSwatchSizeTip
import cn.enaium.swing.tips.examples.ColorComboBoxTip
import cn.enaium.swing.tips.examples.ColorPickerTip
import cn.enaium.swing.tips.examples.ComponentTitledBorderTip
import cn.enaium.swing.tips.examples.CondensedFontLabelTip
import cn.enaium.swing.tips.examples.CurveLayoutTip
import cn.enaium.swing.tips.examples.CustomBevelBorderTip
import cn.enaium.swing.tips.examples.DynamicLayoutTip
import cn.enaium.swing.tips.examples.EditableTitledBorderTip
import cn.enaium.swing.tips.examples.FocusBorderAnimationTip
import cn.enaium.swing.tips.examples.FontSilhouetteTip
import cn.enaium.swing.tips.examples.GlowingBorderTip
import cn.enaium.swing.tips.examples.GradientPaletteProgressBarTip
import cn.enaium.swing.tips.examples.GradientSeparatorTip
import cn.enaium.swing.tips.examples.GradientTrackSliderTip
import cn.enaium.swing.tips.examples.GridBagLayoutTip
import cn.enaium.swing.tips.examples.GroupLayoutTip
import cn.enaium.swing.tips.examples.HoneycombHexagonLayoutTip
import cn.enaium.swing.tips.examples.IconComboBoxTip
import cn.enaium.swing.tips.examples.IconTextFieldTip
import cn.enaium.swing.tips.examples.IconTitledBorderTip
import cn.enaium.swing.tips.examples.ImageComparisonSplitPaneTip
import cn.enaium.swing.tips.examples.IndeterminateAnimationTip
import cn.enaium.swing.tips.examples.LayoutAnimationTip
import cn.enaium.swing.tips.examples.MasonryLayoutTip
import cn.enaium.swing.tips.examples.MenuArrowIconTip
import cn.enaium.swing.tips.examples.MotionPathAnimationTip
import cn.enaium.swing.tips.examples.MouseDrivenImageRotationTip
import cn.enaium.swing.tips.examples.OverlapBorderPaintLayerTip
import cn.enaium.swing.tips.examples.OverlayCardLayoutTip
import cn.enaium.swing.tips.examples.PaintPanelTip
import cn.enaium.swing.tips.examples.PlaqueBorderTip
import cn.enaium.swing.tips.examples.ProgressStringAlignmentTip

import cn.enaium.swing.tips.examples.AlternateRowColorTreeTip
import cn.enaium.swing.tips.examples.AnalogClockTip
import cn.enaium.swing.tips.examples.AnimatedCounterTip
import cn.enaium.swing.tips.examples.AnimatedToggleSwitchTip
import cn.enaium.swing.tips.examples.AnchorTextColorTip
import cn.enaium.swing.tips.examples.ArrowLinesTip
import cn.enaium.swing.tips.examples.BackgroundImageTip
import cn.enaium.swing.tips.examples.BooleanCellEditorTip
import cn.enaium.swing.tips.examples.BouncingDotsTip
import cn.enaium.swing.tips.examples.BoxLayoutAlignmentTip
import cn.enaium.swing.tips.examples.CellTextAlignmentTip
import cn.enaium.swing.tips.examples.CheckBoxCellListTip
import cn.enaium.swing.tips.examples.CommonParentTreePathTip
import cn.enaium.swing.tips.examples.CompoundBorderTip
import cn.enaium.swing.tips.examples.DisabledTextColorTip
import cn.enaium.swing.tips.examples.ExpandableTextFieldTip
import cn.enaium.swing.tips.examples.FilterListItemsTip
import cn.enaium.swing.tips.examples.GroupingListItemsTip
import cn.enaium.swing.tips.examples.InsertTabIntoTextFieldTip
import cn.enaium.swing.tips.examples.InsertTableColumnTip
import cn.enaium.swing.tips.examples.ListMoveRowTip
import cn.enaium.swing.tips.examples.LocaleTip
import cn.enaium.swing.tips.examples.MatteBorderTip
import cn.enaium.swing.tips.examples.MenuBarOverflowMenuTip
import cn.enaium.swing.tips.examples.MenuDelayBeforePoppedUpTip
import cn.enaium.swing.tips.examples.MenuItemToolTipTextTip
import cn.enaium.swing.tips.examples.MonospacedTextFieldTip
import cn.enaium.swing.tips.examples.MoveRowTip
import cn.enaium.swing.tips.examples.NoWrapTextPaneTip
import cn.enaium.swing.tips.examples.NonEditableTextFieldCaretTip
import cn.enaium.swing.tips.examples.NumericTextFieldTip
import cn.enaium.swing.tips.examples.OverlayLayoutTip
import cn.enaium.swing.tips.examples.PopupLocationRelativeToCellTip
import cn.enaium.swing.tips.examples.PositionInGridLayoutTip
import cn.enaium.swing.tips.examples.RowFilterTip
import cn.enaium.swing.tips.examples.ScreenResolutionTip
import cn.enaium.swing.tips.examples.SelectedTextColorTip
import cn.enaium.swing.tips.examples.ShowHidePasswordFieldTip
import cn.enaium.swing.tips.examples.SortTreeTip
import cn.enaium.swing.tips.examples.SpringLayoutTip
import cn.enaium.swing.tips.examples.StayOpenCheckBoxMenuItemTip
import cn.enaium.swing.tips.examples.TableHeaderCheckBoxTip
import cn.enaium.swing.tips.examples.TexturePaintTip
import cn.enaium.swing.tips.examples.TitledBorderToolTipTip
import cn.enaium.swing.tips.examples.TreeComboBoxTip
import cn.enaium.swing.tips.examples.TreeExpandedIconTip
import cn.enaium.swing.tips.examples.TreeLeafIconTip
import cn.enaium.swing.tips.examples.TreeNodeFilterTip
import cn.enaium.swing.tips.examples.TreeNodeMaxLevelTip
import cn.enaium.swing.tips.examples.UnicodeBlockTip

import cn.enaium.swing.tips.examples.AnimatedCircleProgressBarTip
import cn.enaium.swing.tips.examples.ArrowButtonlessScrollBarTip
import cn.enaium.swing.tips.examples.CalendarFieldStepSizeTip
import cn.enaium.swing.tips.examples.CenterAlignTabsTip
import cn.enaium.swing.tips.examples.ClippedTabLabelTip
import cn.enaium.swing.tips.examples.ComponentPopupMenuTip
import cn.enaium.swing.tips.examples.ContinuousLayoutTip
import cn.enaium.swing.tips.examples.DesktopMinOnScreenInsetsTip
import cn.enaium.swing.tips.examples.DividerSplitRatioTip
import cn.enaium.swing.tips.examples.DraggableToolTipTip
import cn.enaium.swing.tips.examples.FileChooserCurrentDirectoryTip
import cn.enaium.swing.tips.examples.FileChooserMultiSelectionTip
import cn.enaium.swing.tips.examples.FilterPopupMenuItemsTip
import cn.enaium.swing.tips.examples.HorizontalMouseWheelTip
import cn.enaium.swing.tips.examples.InactiveSpinnerInsetsTip
import cn.enaium.swing.tips.examples.IndeterminateCycleTimeTip
import cn.enaium.swing.tips.examples.InvertedSliderTip
import cn.enaium.swing.tips.examples.MenuAndToolBarSwitchingTip
import cn.enaium.swing.tips.examples.MenuItemTextAlignmentTip
import cn.enaium.swing.tips.examples.MouseWheelTip
import cn.enaium.swing.tips.examples.NumberEditorTip
import cn.enaium.swing.tips.examples.OneTouchButtonTip
import cn.enaium.swing.tips.examples.OptionPaneBackgroundTip
import cn.enaium.swing.tips.examples.OptionPaneMinimumSizeTip
import cn.enaium.swing.tips.examples.PaletteInternalFrameTip
import cn.enaium.swing.tips.examples.PartiallyNonEditableSpinnerTip
import cn.enaium.swing.tips.examples.PopupMenuLayoutTip
import cn.enaium.swing.tips.examples.PopupMenuSeparatorTip
import cn.enaium.swing.tips.examples.PopupMenuTitleTip
import cn.enaium.swing.tips.examples.ProgressBarSelectionColorTip
import cn.enaium.swing.tips.examples.ReverseDirectionSpinnerTip
import cn.enaium.swing.tips.examples.RolloverModeToolBarTip
import cn.enaium.swing.tips.examples.SelectableToolTipTip
import cn.enaium.swing.tips.examples.ShowDesktopTip
import cn.enaium.swing.tips.examples.SliderPaintValueTip
import cn.enaium.swing.tips.examples.SliderTickColorTip
import cn.enaium.swing.tips.examples.SliderToolTipsTip
import cn.enaium.swing.tips.examples.SwappingSplitPaneTip
import cn.enaium.swing.tips.examples.SynchronizedScrollTip
import cn.enaium.swing.tips.examples.TabAreaBackgroundTip
import cn.enaium.swing.tips.examples.TabbedPaneTabsOverlapBorderTip
import cn.enaium.swing.tips.examples.TabbedPaneTip
import cn.enaium.swing.tips.examples.TabWithCloseButtonTip
import cn.enaium.swing.tips.examples.TabWithProgressBarTip
import cn.enaium.swing.tips.examples.ToolBarBorderTip
import cn.enaium.swing.tips.examples.UpdateSliderLabelTip
import cn.enaium.swing.tips.examples.ViewportBorderTip
import cn.enaium.swing.tips.examples.VisibilityOfTabTip
import cn.enaium.swing.tips.examples.WheelOverNestedScrollPaneTip
import cn.enaium.swing.tips.examples.YesLastOptionPaneTip

enum class TipCategory(val heading: String) {
    Buttons("Buttons & Toggles"),
    Labels("Labels & HTML"),
    Text("Text Components"),
    Combo("Combo Boxes"),
    List("Lists"),
    Table("Tables"),
    Tree("Trees"),
    Tabs("Tabbed Panes"),
    Scroll("Scroll Panes"),
    Spinner("Spinners"),
    Slider("Sliders"),
    Progress("Progress Bars"),
    Menus("Menus & Popups"),
    Split("Split Panes"),
    Toolbar("Tool Bars"),
    FileChooser("File Choosers"),
    OptionPane("Option Panes"),
    Tooltip("Tooltips"),
    Desktop("Desktops"),
    Layout("Layouts"),
    Graphics("Graphics & Animation"),
    Misc("General & Environment"),
    Borders("Borders"),
    ColorIcon("Colors, Fonts & Icons"),
}

data class TipEntry(
    val id: String,
    val title: String,
    val category: TipCategory,
    val description: String,
    val sourcePath: String,
    val content: @Composable () -> Unit,
)

private fun tip(
    id: String,
    title: String,
    category: TipCategory,
    description: String,
    content: @Composable () -> Unit,
) = TipEntry(
    id = id,
    title = title,
    category = category,
    description = description,
    sourcePath = "examples/$title/src/java/example/MainPanel.java",
    content = content,
)

/** First batch of the aterai/java-swing-tips example gallery. */
private val curatedTipEntries: List<TipEntry> = listOf(
    tip("button-width", "ButtonWidth", TipCategory.Buttons, "Compare natural and fixed button widths.", { ButtonWidthTip() }),
    tip("default-button", "DefaultButton", TipCategory.Buttons, "Choose which button has the default-button rendering.", { DefaultButtonTip() }),
    tip("multi-click-threshhold", "MultiClickThreshhold", TipCategory.Buttons, "Suppress repeated button activations within a configurable interval.", { MultiClickThreshholdTip() }),
    tip("toggle-button-group", "ToggleButtonGroup", TipCategory.Buttons, "Compare a normal toggle group with a group that can clear its selection.", { ToggleButtonGroupTip() }),
    tip("button-group-empty-selection", "ButtonGroupEmptySelection", TipCategory.Buttons, "Allow all toggle buttons to be deselected.", { ButtonGroupEmptySelectionTip() }),
    tip("radio-card", "RadioCard", TipCategory.Buttons, "Combine a radio indicator with a large selectable card.", { RadioCardTip() }),
    tip("focus-color", "FocusColor", TipCategory.Buttons, "Inspect the active focus colour tokens.", { FocusColorTip() }),

    tip("aligned-label", "AlignedLabel", TipCategory.Labels, "Align label text inside a fixed-width allocation.", { AlignedLabelTip() }),
    tip("html-label-text", "HtmlLabelText", TipCategory.Labels, "Render bold, italic, underline and coloured HTML text.", { HtmlLabelTextTip() }),
    tip("html-disable", "HtmlDisable", TipCategory.Labels, "Display disabled HTML labels.", { HtmlDisableTip() }),
    tip("blink-label", "BlinkLabel", TipCategory.Labels, "Animate a label's visual intensity.", { BlinkLabelTip() }),
    tip("all-fonts", "AllFonts", TipCategory.Labels, "Compare portable generic font families.", { AllFontsTip() }),
    tip("label-for-displayed-mnemonic", "LabelForDisplayedMnemonic", TipCategory.Labels, "Use an underlined mnemonic to move focus to its field.", { LabelForDisplayedMnemonicTip() }),
    tip("html-color-codes", "HTMLColorCodes", TipCategory.Labels, "Use HTML colour codes and spans in labels.", { HtmlColorCodesTip() }),

    tip("caret-color", "CaretColor", TipCategory.Text, "Change the text caret colour.", { CaretColorTip() }),
    tip("caret-position", "CaretPosition", TipCategory.Text, "Read and move the caret position.", { CaretPositionTip() }),
    tip("hide-caret", "HideCaret", TipCategory.Text, "Hide the caret while keeping the field editable.", { HideCaretTip() }),
    tip("select-all", "SelectAll", TipCategory.Text, "Select all text with Ctrl+A.", { SelectAllTip() }),
    tip("select-all-button", "SelectAllButton", TipCategory.Text, "Select all text with a button.", { SelectAllButtonTip() }),
    tip("text-field-action-listener", "TextFieldActionListener", TipCategory.Text, "Handle Enter in a text field.", { TextFieldActionListenerTip() }),
    tip("text-field-margin", "TextFieldMargin", TipCategory.Text, "Adjust the inner margin of a text field.", { TextFieldMarginTip() }),
    tip("password-view", "PasswordView", TipCategory.Text, "Toggle password masking and reveal.", { PasswordViewTip() }),
    tip("watermark-in-text-field", "WatermarkInTextField", TipCategory.Text, "Show a placeholder while a field is empty.", { WatermarkInTextFieldTip() }),

    tip("maximum-row-count", "MaximumRowCount", TipCategory.Combo, "Control the number of visible rows in a combo popup.", { MaximumRowCountTip() }),
    tip("combo-box-as-button-when-not-editable", "ComboBoxAsButtonWhenNotEditable", TipCategory.Combo, "Render a non-editable selection control as a button.", { ComboBoxAsButtonWhenNotEditableTip() }),
    tip("clear-combo-box-item-selection", "ClearComboBoxItemSelection", TipCategory.Combo, "Clear the selected combo item.", { ClearComboBoxItemSelectionTip() }),
    tip("combo-box-enter-selectable-popup", "ComboBoxEnterSelectablePopup", TipCategory.Combo, "Select typed combo values.", { ComboBoxEnterSelectablePopupTip() }),
    tip("loop-combo-box", "LoopComboBox", TipCategory.Combo, "Wrap selection at both ends.", { LoopComboBoxTip() }),
    tip("basic-combo-popup", "BasicComboPopup", TipCategory.Combo, "Use a popup list as the combo surface.", { BasicComboPopupTip() }),
    tip("key-selection-manager", "KeySelectionManager", TipCategory.Combo, "Select an item by typing a prefix.", { KeySelectionManagerTip() }),

    tip("empty-selection-list", "EmptySelectionList", TipCategory.List, "Keep a list selection empty.", { EmptySelectionListTip() }),
    tip("visible-list-size-in-scroll-pane", "VisibleListSizeInScrollPane", TipCategory.List, "Compare the number of visible rows at different heights.", { VisibleListSizeInScrollPaneTip() }),
    tip("selection-keeper", "SelectionKeeper", TipCategory.List, "Preserve the selected item while filtering.", { SelectionKeeperTip() }),
    tip("buttons-in-list-cell", "ButtonsInListCell", TipCategory.List, "Place interactive buttons in list cells.", { ButtonsInListCellTip() }),
    tip("auto-scroll-on-focus", "AutoScrollOnFocus", TipCategory.List, "Scroll the list to the selected row.", { AutoScrollOnFocusTip() }),
    tip("list-mouse-selection", "ListMouseSelection", TipCategory.List, "Compare single and multiple-interval mouse selection.", { ListMouseSelectionTip() }),

    tip("table-border", "TableBorder", TipCategory.Table, "Wrap a table in different Swing borders.", { TableBorderTip() }),
    tip("remove-table-header", "RemoveTableHeader", TipCategory.Table, "Hide the table header.", { RemoveTableHeaderTip() }),
    tip("table-header-and-footer", "TableHeaderAndFooter", TipCategory.Table, "Add a footer below a table with a header.", { TableHeaderAndFooterTip() }),
    tip("add-remove-table-column", "AddRemoveTableColumn", TipCategory.Table, "Add and remove table columns while keeping cells aligned.", { AddRemoveTableColumnTip() }),
    tip("add-row", "AddRow", TipCategory.Table, "Add and remove table rows.", { AddRowTip() }),
    tip("clear-table", "ClearTable", TipCategory.Table, "Clear all rows and restore them.", { ClearTableTip() }),
    tip("select-next-row", "SelectNextRow", TipCategory.Table, "Drive row selection with external controls.", { SelectNextRowTip() }),

    tip("add-node", "AddNode", TipCategory.Tree, "Add a child node to the selected tree node.", { AddNodeTip() }),
    tip("expand-all-nodes", "ExpandAllNodes", TipCategory.Tree, "Expand and collapse the whole tree.", { ExpandAllNodesTip() }),
    tip("insert-node-into", "InsertNodeInto", TipCategory.Tree, "Insert a child as the first child of a node.", { InsertNodeIntoTip() }),
    tip("insert-sibling-node", "InsertSiblingNode", TipCategory.Tree, "Insert a sibling after the selected node.", { InsertSiblingNodeTip() }),
    tip("traverse-all-nodes", "TraverseAllNodes", TipCategory.Tree, "Walk every node in the tree model.", { TraverseAllNodesTip() }),
    tip("shows-root-handles", "ShowsRootHandles", TipCategory.Tree, "Show or hide the root disclosure handle.", { ShowsRootHandlesTip() }),
    tip("tree-clear-selection", "TreeClearSelection", TipCategory.Tree, "Clear the tree selection programmatically.", { TreeClearSelectionTip() }),

    tip("tabbed-pane", "TabbedPane", TipCategory.Tabs, "Switch tab placement and selected tabs.", { TabbedPaneTip() }),
    tip("tab-with-close-button", "TabWithCloseButton", TipCategory.Tabs, "Close tabs from the tab strip.", { TabWithCloseButtonTip() }),
    tip("clipped-tab-label", "ClippedTabLabel", TipCategory.Tabs, "Clip long tab labels with ellipsis.", { ClippedTabLabelTip() }),
    tip("visibility-of-tab", "VisibilityOfTab", TipCategory.Tabs, "Remove and restore tabs.", { VisibilityOfTabTip() }),
    tip("center-align-tabs", "CenterAlignTabs", TipCategory.Tabs, "Center the tab area in the strip.", { CenterAlignTabsTip() }),
    tip("tabbed-pane-tabs-overlap-border", "TabbedPaneTabsOverlapBorder", TipCategory.Tabs, "Raise the selected tab over the content border.", { TabbedPaneTabsOverlapBorderTip() }),
    tip("tab-area-background", "TabAreaBackground", TipCategory.Tabs, "Change the tab strip background.", { TabAreaBackgroundTip() }),

    tip("viewport-border", "ViewportBorder", TipCategory.Scroll, "Change the scroll pane viewport border.", { ViewportBorderTip() }),
    tip("synchronized-scroll", "SynchronizedScroll", TipCategory.Scroll, "Synchronize two viewports with different scroll ranges.", { SynchronizedScrollTip() }),
    tip("wheel-over-nested-scroll-pane", "WheelOverNestedScrollPane", TipCategory.Scroll, "Nest scroll panes and route wheel events.", { WheelOverNestedScrollPaneTip() }),
    tip("mouse-wheel", "MouseWheel", TipCategory.Scroll, "Read the scroll offset while wheeling.", { MouseWheelTip() }),
    tip("arrow-buttonless-scroll-bar", "ArrowButtonlessScrollBar", TipCategory.Scroll, "Render a scrollbar without arrow buttons.", { ArrowButtonlessScrollBarTip() }),
    tip("horizontal-mouse-wheel", "HorizontalMouseWheel", TipCategory.Scroll, "Enable a horizontal scrollbar.", { HorizontalMouseWheelTip() }),

    tip("number-editor", "NumberEditor", TipCategory.Spinner, "Format the numeric value of a spinner.", { NumberEditorTip() }),
    tip("reverse-direction-spinner", "ReverseDirectionSpinner", TipCategory.Spinner, "Reverse the increment/decrement arrows.", { ReverseDirectionSpinnerTip() }),
    tip("partially-non-editable-spinner", "PartiallyNonEditableSpinner", TipCategory.Spinner, "Keep the value read-only while arrows work.", { PartiallyNonEditableSpinnerTip() }),
    tip("inactive-spinner-insets", "InactiveSpinnerInsets", TipCategory.Spinner, "Adjust horizontal spinner insets.", { InactiveSpinnerInsetsTip() }),
    tip("calendar-field-step-size", "CalendarFieldStepSize", TipCategory.Spinner, "Use a large step size for a calendar-like field.", { CalendarFieldStepSizeTip() }),

    tip("inverted-slider", "InvertedSlider", TipCategory.Slider, "Invert the slider value mapping.", { InvertedSliderTip() }),
    tip("slider-paint-value", "SliderPaintValue", TipCategory.Slider, "Paint the current slider value.", { SliderPaintValueTip() }),
    tip("slider-tick-color", "SliderTickColor", TipCategory.Slider, "Inspect track and thumb colours.", { SliderTickColorTip() }),
    tip("slider-tool-tips", "SliderToolTips", TipCategory.Slider, "Show a value tooltip on the slider.", { SliderToolTipsTip() }),
    tip("update-slider-label", "UpdateSliderLabel", TipCategory.Slider, "Customize major tick labels.", { UpdateSliderLabelTip() }),

    tip("progress-bar-selection-color", "ProgressBarSelectionColor", TipCategory.Progress, "Inspect progress and selection colour tokens.", { ProgressBarSelectionColorTip() }),
    tip("animated-circle-progress-bar", "AnimatedCircleProgressBar", TipCategory.Progress, "Draw an animated circular progress ring.", { AnimatedCircleProgressBarTip() }),
    tip("indeterminate-cycle-time", "IndeterminateCycleTime", TipCategory.Progress, "Run an indeterminate progress cycle.", { IndeterminateCycleTimeTip() }),
    tip("tab-with-progress-bar", "TabWithProgressBar", TipCategory.Progress, "Place progress controls in a tab header.", { TabWithProgressBarTip() }),

    tip("popup-menu-separator", "PopupMenuSeparator", TipCategory.Menus, "Group popup commands with separators.", { PopupMenuSeparatorTip() }),
    tip("popup-menu-title", "PopupMenuTitle", TipCategory.Menus, "Add a visual title to a popup menu.", { PopupMenuTitleTip() }),
    tip("popup-menu-layout", "PopupMenuLayout", TipCategory.Menus, "Compare compact and wide popup layouts.", { PopupMenuLayoutTip() }),
    tip("menu-item-text-alignment", "MenuItemTextAlignment", TipCategory.Menus, "Align menu item text with HTML.", { MenuItemTextAlignmentTip() }),
    tip("filter-popup-menu-items", "FilterPopupMenuItems", TipCategory.Menus, "Filter popup menu items from a text field.", { FilterPopupMenuItemsTip() }),
    tip("component-popup-menu", "ComponentPopupMenu", TipCategory.Menus, "Open a popup menu from a component.", { ComponentPopupMenuTip() }),

    tip("continuous-layout", "ContinuousLayout", TipCategory.Split, "Report divider movement continuously.", { ContinuousLayoutTip() }),
    tip("swapping-split-pane", "SwappingSplitPane", TipCategory.Split, "Swap the two split pane components.", { SwappingSplitPaneTip() }),
    tip("divider-split-ratio", "DividerSplitRatio", TipCategory.Split, "Set common divider ratios.", { DividerSplitRatioTip() }),
    tip("one-touch-button", "OneTouchButton", TipCategory.Split, "Use one-touch expandable divider arrows.", { OneTouchButtonTip() }),

    tip("tool-bar-border", "ToolBarBorder", TipCategory.Toolbar, "Toggle the toolbar border.", { ToolBarBorderTip() }),
    tip("rollover-mode-tool-bar", "RolloverModeToolBar", TipCategory.Toolbar, "Use rollover feedback on toolbar buttons.", { RolloverModeToolBarTip() }),
    tip("menu-and-tool-bar-switching", "MenuAndToolBarSwitching", TipCategory.Toolbar, "Show or hide a menu bar and toolbar.", { MenuAndToolBarSwitchingTip() }),

    tip("file-chooser-multi-selection", "FileChooserMultiSelection", TipCategory.FileChooser, "Select multiple files in a file chooser.", { FileChooserMultiSelectionTip() }),
    tip("file-chooser-current-directory", "FileChooserCurrentDirectory", TipCategory.FileChooser, "Open a file chooser in a specific directory.", { FileChooserCurrentDirectoryTip() }),

    tip("option-pane-minimum-size", "OptionPaneMinimumSize", TipCategory.OptionPane, "Keep short option panes above a minimum size.", { OptionPaneMinimumSizeTip() }),
    tip("option-pane-background", "OptionPaneBackground", TipCategory.OptionPane, "Use a custom option pane background.", { OptionPaneBackgroundTip() }),
    tip("yes-last-option-pane", "YesLastOptionPane", TipCategory.OptionPane, "Compare default and affirmative-last input dialog button order.", { YesLastOptionPaneTip() }),

    tip("selectable-tool-tip", "SelectableToolTip", TipCategory.Tooltip, "Keep tooltip text selectable.", { SelectableToolTipTip() }),
    tip("draggable-tool-tip", "DraggableToolTip", TipCategory.Tooltip, "Drag a tooltip bubble around the surface.", { DraggableToolTipTip() }),

    tip("palette-internal-frame", "PaletteInternalFrame", TipCategory.Desktop, "Use a narrow internal frame as a palette.", { PaletteInternalFrameTip() }),
    tip("show-desktop", "ShowDesktop", TipCategory.Desktop, "Hide and show internal frames.", { ShowDesktopTip() }),
    tip("desktop-min-on-screen-insets", "DesktopMinOnScreenInsets", TipCategory.Desktop, "Keep internal frames inside desktop insets.", { DesktopMinOnScreenInsetsTip() }),

    tip("cell-text-alignment", "CellTextAlignment", TipCategory.Table, "Align table column text left, center and right.", { CellTextAlignmentTip() }),
    tip("insert-table-column", "InsertTableColumn", TipCategory.Table, "Insert a column and its cell values.", { InsertTableColumnTip() }),
    tip("move-row", "MoveRow", TipCategory.Table, "Move a selected table row up or down.", { MoveRowTip() }),
    tip("row-filter", "RowFilter", TipCategory.Table, "Filter table rows from a text field.", { RowFilterTip() }),
    tip("table-header-check-box", "TableHeaderCheckBox", TipCategory.Table, "Represent a select-all control in the header.", { TableHeaderCheckBoxTip() }),
    tip("boolean-cell-editor", "BooleanCellEditor", TipCategory.Table, "Toggle boolean cell values.", { BooleanCellEditorTip() }),

    tip("alternate-row-color-tree", "AlternateRowColorTree", TipCategory.Tree, "Paint alternating tree row colours.", { AlternateRowColorTreeTip() }),
    tip("sort-tree", "SortTree", TipCategory.Tree, "Sort every child list in a tree.", { SortTreeTip() }),
    tip("tree-node-filter", "TreeNodeFilter", TipCategory.Tree, "Filter tree nodes and their ancestors.", { TreeNodeFilterTip() }),
    tip("tree-node-max-level", "TreeNodeMaxLevel", TipCategory.Tree, "Limit the number of visible tree levels.", { TreeNodeMaxLevelTip() }),
    tip("common-parent-tree-path", "CommonParentTreePath", TipCategory.Tree, "Find the shared tree path of multiple selected nodes.", { CommonParentTreePathTip() }),
    tip("tree-expanded-icon", "TreeExpandedIcon", TipCategory.Tree, "Use a custom expanded-node icon.", { TreeExpandedIconTip() }),
    tip("tree-leaf-icon", "TreeLeafIcon", TipCategory.Tree, "Use a custom leaf icon.", { TreeLeafIconTip() }),
    tip("tree-combo-box", "TreeComboBox", TipCategory.Tree, "Select a tree node with a combo box.", { TreeComboBoxTip() }),

    tip("monospaced-text-field", "MonospacedTextField", TipCategory.Text, "Use a monospaced font in a text field.", { MonospacedTextFieldTip() }),
    tip("numeric-text-field", "NumericTextField", TipCategory.Text, "Restrict text field input to digits.", { NumericTextFieldTip() }),
    tip("expandable-text-field", "ExpandableTextField", TipCategory.Text, "Let a text area grow with its content.", { ExpandableTextFieldTip() }),
    tip("no-wrap-text-pane", "NoWrapTextPane", TipCategory.Text, "Keep a text pane on one horizontally scrollable line.", { NoWrapTextPaneTip() }),
    tip("disabled-text-color", "DisabledTextColor", TipCategory.Text, "Inspect the disabled text colour token.", { DisabledTextColorTip() }),
    tip("anchor-text-color", "AnchorTextColor", TipCategory.Text, "Style HTML anchor text.", { AnchorTextColorTip() }),
    tip("selected-text-color", "SelectedTextColor", TipCategory.Text, "Override selection highlight colours.", { SelectedTextColorTip() }),
    tip("non-editable-text-field-caret", "NonEditableTextFieldCaret", TipCategory.Text, "Keep the caret visible in a read-only field.", { NonEditableTextFieldCaretTip() }),
    tip("insert-tab-into-text-field", "InsertTabIntoTextField", TipCategory.Text, "Insert a literal tab character.", { InsertTabIntoTextFieldTip() }),
    tip("show-hide-password-field", "ShowHidePasswordField", TipCategory.Text, "Reveal or mask a password field.", { ShowHidePasswordFieldTip() }),

    tip("menu-item-tool-tip-text", "MenuItemToolTipText", TipCategory.Menus, "Show tooltips for menu-like actions.", { MenuItemToolTipTextTip() }),
    tip("menu-delay-before-popped-up", "MenuDelayBeforePoppedUp", TipCategory.Menus, "Delay popup opening with a coroutine.", { MenuDelayBeforePoppedUpTip() }),
    tip("menu-bar-overflow-menu", "MenuBarOverflowMenu", TipCategory.Menus, "Move overflow menu items into a popup.", { MenuBarOverflowMenuTip() }),
    tip("popup-location-relative-to-cell", "PopupLocationRelativeToCell", TipCategory.Menus, "Anchor a popup at the clicked grid cell.", { PopupLocationRelativeToCellTip() }),
    tip("stay-open-check-box-menu-item", "StayOpenCheckBoxMenuItem", TipCategory.Menus, "Keep checkbox options visible while toggling.", { StayOpenCheckBoxMenuItemTip() }),

    tip("box-layout-alignment", "BoxLayoutAlignment", TipCategory.Layout, "Compare cross-axis BoxLayout alignment.", { BoxLayoutAlignmentTip() }),
    tip("overlay-layout", "OverlayLayout", TipCategory.Layout, "Align overlapping layers in one rectangle.", { OverlayLayoutTip() }),
    tip("spring-layout", "SpringLayout", TipCategory.Layout, "Adjust a spring-like gap between controls.", { SpringLayoutTip() }),
    tip("compound-border", "CompoundBorder", TipCategory.Borders, "Compose an outer line and inner padding.", { CompoundBorderTip() }),
    tip("matte-border", "MatteBorder", TipCategory.Borders, "Paint a solid border with adjustable thickness.", { MatteBorderTip() }),
    tip("titled-border-tool-tip", "TitledBorderToolTip", TipCategory.Tooltip, "Attach a tooltip inside a titled-border panel.", { TitledBorderToolTipTip() }),
    tip("position-in-grid-layout", "PositionInGridLayout", TipCategory.Layout, "Show row/column positions in a grid.", { PositionInGridLayoutTip() }),

    tip("animated-counter", "AnimatedCounter", TipCategory.Graphics, "Animate a numeric counter.", { AnimatedCounterTip() }),
    tip("animated-toggle-switch", "AnimatedToggleSwitch", TipCategory.Graphics, "Draw an animated toggle switch.", { AnimatedToggleSwitchTip() }),
    tip("bouncing-dots", "BouncingDots", TipCategory.Graphics, "Animate three dots with a sine wave.", { BouncingDotsTip() }),
    tip("analog-clock", "AnalogClock", TipCategory.Graphics, "Display local time with hour, minute and second hands.", { AnalogClockTip() }),
    tip("arrow-lines", "ArrowLines", TipCategory.Graphics, "Draw custom arrow decorations with Canvas.", { ArrowLinesTip() }),
    tip("background-image", "BackgroundImage", TipCategory.Graphics, "Paint a gradient background.", { BackgroundImageTip() }),
    tip("texture-paint", "TexturePaint", TipCategory.Graphics, "Repeat a dot texture with Canvas.", { TexturePaintTip() }),

    tip("list-move-row", "ListMoveRow", TipCategory.List, "Move selected list items.", { ListMoveRowTip() }),
    tip("filter-list-items", "FilterListItems", TipCategory.List, "Filter a list from a text field.", { FilterListItemsTip() }),
    tip("check-box-cell-list", "CheckBoxCellList", TipCategory.List, "Put clickable checkboxes in list cells.", { CheckBoxCellListTip() }),
    tip("grouping-list-items", "GroupingListItems", TipCategory.List, "Group list rows under headings.", { GroupingListItemsTip() }),

    tip("locale", "Locale", TipCategory.Misc, "Compare locale-sensitive number and date text.", { LocaleTip() }),
    tip("unicode-block", "UnicodeBlock", TipCategory.Misc, "Display characters from Unicode blocks.", { UnicodeBlockTip() }),
    tip("screen-resolution", "ScreenResolution", TipCategory.Misc, "Compare window dimensions, available panel size and density.", { ScreenResolutionTip() }),

    tip("custom-bevel-border", "CustomBevelBorder", TipCategory.Borders, "Draw a configurable bevel border.", { CustomBevelBorderTip() }),
    tip("plaque-border", "PlaqueBorder", TipCategory.Borders, "Paint a metallic plaque border.", { PlaqueBorderTip() }),
    tip("glowing-border", "GlowingBorder", TipCategory.Borders, "Add an animated glowing outline.", { GlowingBorderTip() }),
    tip("component-titled-border", "ComponentTitledBorder", TipCategory.Borders, "Place a live component in the border title.", { ComponentTitledBorderTip() }),
    tip("editable-titled-border", "EditableTitledBorder", TipCategory.Borders, "Edit the title of a titled border.", { EditableTitledBorderTip() }),
    tip("icon-titled-border", "IconTitledBorder", TipCategory.Borders, "Add an icon to a titled border.", { IconTitledBorderTip() }),
    tip("centred-background-border", "CentredBackgroundBorder", TipCategory.Borders, "Centre and tile a background mark.", { CentredBackgroundBorderTip() }),
    tip("border-separator", "BorderSeparator", TipCategory.Borders, "Compare separator border styles.", { BorderSeparatorTip() }),
    tip("border-painted-flat", "BorderPaintedFlat", TipCategory.Borders, "Switch between flat and beveled painted borders.", { BorderPaintedFlatTip() }),
    tip("overlap-border-paint-layer", "OverlapBorderPaintLayer", TipCategory.Borders, "Paint a border layer over or under content.", { OverlapBorderPaintLayerTip() }),

    tip("grid-bag-layout", "GridBagLayout", TipCategory.Layout, "Lay out controls with grid constraints.", { GridBagLayoutTip() }),
    tip("group-layout", "GroupLayout", TipCategory.Layout, "Group related controls with gaps.", { GroupLayoutTip() }),
    tip("brick-layout", "BrickLayout", TipCategory.Layout, "Flow components in a brick-like grid.", { BrickLayoutTip() }),
    tip("center-layout", "CenterLayout", TipCategory.Layout, "Centre a component in the available area.", { CenterLayoutTip() }),
    tip("carousel-card-layout", "CarouselCardLayout", TipCategory.Layout, "Lay cards out along a carousel.", { CarouselCardLayoutTip() }),
    tip("curve-layout", "CurveLayout", TipCategory.Layout, "Place cards along a curve.", { CurveLayoutTip() }),
    tip("honeycomb-hexagon-layout", "HoneycombHexagonLayout", TipCategory.Layout, "Arrange hexagons in a honeycomb.", { HoneycombHexagonLayoutTip() }),
    tip("masonry-layout", "MasonryLayout", TipCategory.Layout, "Place cards into the shortest column.", { MasonryLayoutTip() }),
    tip("dynamic-layout", "DynamicLayout", TipCategory.Layout, "Reflow dynamic chips as the width changes.", { DynamicLayoutTip() }),
    tip("overlay-card-layout", "OverlayCardLayout", TipCategory.Layout, "Overlay cards with selectable stacking.", { OverlayCardLayoutTip() }),

    tip("animated-cursor", "AnimatedCursor", TipCategory.Graphics, "Animate a cursor mark inside a surface.", { AnimatedCursorTip() }),
    tip("animated-tree-node", "AnimatedTreeNode", TipCategory.Graphics, "Use animated icons on tree nodes.", { AnimatedTreeNodeTip() }),
    tip("anime-icon", "AnimeIcon", TipCategory.Graphics, "Create and use an animated icon painter.", { AnimeIconTip() }),
    tip("background-button-icon", "BackgroundButtonIcon", TipCategory.Graphics, "Paint a gradient icon behind a button label.", { BackgroundButtonIconTip() }),
    tip("button-painted", "ButtonPainted", TipCategory.Graphics, "Custom-paint a button with hover and press states.", { ButtonPaintedTip() }),
    tip("focus-border-animation", "FocusBorderAnimation", TipCategory.Graphics, "Animate a focus border around a component.", { FocusBorderAnimationTip() }),
    tip("image-comparison-split-pane", "ImageComparisonSplitPane", TipCategory.Graphics, "Compare two generated canvases with a divider.", { ImageComparisonSplitPaneTip() }),
    tip("motion-path-animation", "MotionPathAnimation", TipCategory.Graphics, "Move a marker along a Bezier path.", { MotionPathAnimationTip() }),
    tip("mouse-driven-image-rotation", "MouseDrivenImageRotation", TipCategory.Graphics, "Rotate a card with pointer movement.", { MouseDrivenImageRotationTip() }),
    tip("gradient-palette-progress-bar", "GradientPaletteProgressBar", TipCategory.Graphics, "Paint a progress bar with a gradient palette.", { GradientPaletteProgressBarTip() }),
    tip("gradient-separator", "GradientSeparator", TipCategory.Graphics, "Draw gradient separators.", { GradientSeparatorTip() }),
    tip("gradient-track-slider", "GradientTrackSlider", TipCategory.Graphics, "Use a gradient track in a custom slider.", { GradientTrackSliderTip() }),
    tip("indeterminate-animation", "IndeterminateAnimation", TipCategory.Graphics, "Animate an indeterminate block train.", { IndeterminateAnimationTip() }),
    tip("layout-animation", "LayoutAnimation", TipCategory.Graphics, "Animate card size and gaps.", { LayoutAnimationTip() }),
    tip("paint-panel", "PaintPanel", TipCategory.Graphics, "Drag to paint on a Canvas.", { PaintPanelTip() }),

    tip("color-chooser-panel", "ColorChooserPanel", TipCategory.ColorIcon, "Show the standard colour chooser panel.", { ColorChooserPanelTip() }),
    tip("color-chooser-preview-text", "ColorChooserPreviewText", TipCategory.ColorIcon, "Preview a selected colour as text.", { ColorChooserPreviewTextTip() }),
    tip("color-chooser-rgba-hex-code", "ColorChooserRgbaHexCode", TipCategory.ColorIcon, "Parse and display RGBA hex colour codes.", { ColorChooserRgbaHexCodeTip() }),
    tip("color-chooser-swatch-size", "ColorChooserSwatchSize", TipCategory.ColorIcon, "Change the color chooser swatch size.", { ColorChooserSwatchSizeTip() }),
    tip("color-combo-box", "ColorComboBox", TipCategory.ColorIcon, "Select a colour with a combo box.", { ColorComboBoxTip() }),
    tip("color-picker", "ColorPicker", TipCategory.ColorIcon, "Pick a colour with RGB sliders.", { ColorPickerTip() }),
    tip("check-box-color", "CheckBoxColor", TipCategory.ColorIcon, "Use a colour swatch as a checkbox.", { CheckBoxColorTip() }),
    tip("menu-arrow-icon", "MenuArrowIcon", TipCategory.ColorIcon, "Draw a menu arrow icon with a Painter.", { MenuArrowIconTip() }),
    tip("icon-combo-box", "IconComboBox", TipCategory.ColorIcon, "Show icons in a combo popup.", { IconComboBoxTip() }),
    tip("icon-text-field", "IconTextField", TipCategory.ColorIcon, "Add a leading icon to a text field.", { IconTextFieldTip() }),
    tip("progress-string-alignment", "ProgressStringAlignment", TipCategory.Progress, "Align the progress string inside the bar.", { ProgressStringAlignmentTip() }),
    tip("clipped-html-label", "ClippedHtmlLabel", TipCategory.Labels, "Clip long HTML label text.", { ClippedHtmlLabelTip() }),
    tip("condensed-font-label", "CondensedFontLabel", TipCategory.ColorIcon, "Render horizontally condensed text.", { CondensedFontLabelTip() }),
    tip("font-silhouette", "FontSilhouette", TipCategory.ColorIcon, "Draw filled and stroked font silhouettes.", { FontSilhouetteTip() }),
    tip("automatically-resize-font", "AutomaticallyResizeFont", TipCategory.ColorIcon, "Shrink text to fit a fixed width.", { AutomaticallyResizeFontTip() }),
)

val tipEntries: List<TipEntry> = curatedTipEntries + generatedTipEntries
