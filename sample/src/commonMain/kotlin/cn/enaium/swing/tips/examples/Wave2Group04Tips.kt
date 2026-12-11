package cn.enaium.swing.tips.examples

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import cn.enaium.swing.components.JButton
import cn.enaium.swing.components.JCheckBox
import cn.enaium.swing.components.JComboBox
import cn.enaium.swing.components.JDesktopPane
import cn.enaium.swing.components.JInternalFrame
import cn.enaium.swing.components.JLabel
import cn.enaium.swing.components.JLayer
import cn.enaium.swing.components.JMenuItemModel
import cn.enaium.swing.components.JPanel
import cn.enaium.swing.components.JPopupMenu
import cn.enaium.swing.components.JProgressBar
import cn.enaium.swing.components.JRadioButton
import cn.enaium.swing.components.JScrollPane
import cn.enaium.swing.components.JSeparator
import cn.enaium.swing.components.JSlider
import cn.enaium.swing.components.JSpinner
import cn.enaium.swing.components.JTable
import cn.enaium.swing.components.JTableColumn
import cn.enaium.swing.components.JTextArea
import cn.enaium.swing.components.JTextField
import cn.enaium.swing.components.JToolBar
import cn.enaium.swing.components.JTree
import cn.enaium.swing.components.JTreeNode
import cn.enaium.swing.theme.LocalSwingLookAndFeel
import cn.enaium.swing.tips.gallery.ColorSwatch
import cn.enaium.swing.tips.gallery.DemoRow
import cn.enaium.swing.tips.gallery.DemoSection
import cn.enaium.swing.tips.gallery.HintText
import cn.enaium.swing.tips.gallery.LabeledRow
import cn.enaium.swing.tips.gallery.OutputBox
import cn.enaium.swing.tips.gallery.ScrollableExample
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.hypot
import kotlin.math.min
import cn.enaium.swing.SwingBorder

// ---------------------------------------------------------------------------
// Shared helpers for this wave's examples.
// ---------------------------------------------------------------------------

private data class G4ListItem(val id: Int, val kind: Int, val text: String)

/** Small runnable table with clickable headers and cells. */
@Composable
private fun G4GridTable(
    columns: List<String>,
    rows: List<List<String>>,
    modifier: Modifier = Modifier,
) {
    val look = LocalSwingLookAndFeel.current
    var selectedRow by remember { mutableStateOf<Int?>(null) }
    var selectedColumn by remember { mutableStateOf<Int?>(null) }
    Column(
        modifier
            .fillMaxWidth()
            .background(look.colors.fieldBackground)
            .border(1.dp, look.colors.tableGrid),
    ) {
        Row(Modifier.fillMaxWidth().background(look.colors.tableHeaderBackground)) {
            columns.forEachIndexed { column, title ->
                val wholeColumn = selectedColumn == column && selectedRow == null
                Box(
                    Modifier
                        .weight(1f)
                        .height(27.dp)
                        .background(if (wholeColumn) look.colors.selectionBackground else Color.Transparent)
                        .clickable {
                            selectedRow = null
                            selectedColumn = column
                        }
                        .padding(horizontal = 6.dp),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    JLabel(
                        title,
                        color = if (wholeColumn) look.colors.selectionForeground else look.colors.tableHeaderForeground,
                    )
                }
                if (column != columns.lastIndex) {
                    Box(Modifier.width(1.dp).height(27.dp).background(look.colors.tableGrid))
                }
            }
        }
        rows.forEachIndexed { rowIndex, row ->
            Row(Modifier.fillMaxWidth().height(27.dp)) {
                row.forEachIndexed { columnIndex, cell ->
                    val wholeColumn = selectedColumn == columnIndex && selectedRow == null
                    val cellSelected = selectedRow == rowIndex && selectedColumn == columnIndex
                    val highlighted = wholeColumn || cellSelected
                    Box(
                        Modifier
                            .weight(1f)
                            .height(27.dp)
                            .background(
                                when {
                                    highlighted -> look.colors.selectionBackground
                                    rowIndex % 2 == 1 -> look.colors.alternateRowBackground
                                    else -> look.colors.fieldBackground
                                },
                            )
                            .clickable {
                                selectedRow = rowIndex
                                selectedColumn = columnIndex
                            }
                            .padding(horizontal = 6.dp),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        JLabel(
                            cell,
                            color = if (highlighted) look.colors.selectionForeground else look.colors.fieldForeground,
                        )
                    }
                    if (columnIndex != row.lastIndex) {
                        Box(Modifier.width(1.dp).height(27.dp).background(look.colors.tableGrid))
                    }
                }
            }
        }
    }
}

/** A dropdown with real popup positioning, used where the stock combo is too limited. */
@Composable
private fun G4DropdownField(
    items: List<String>,
    selectedIndex: Int,
    onSelectedIndexChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    popupWidth: Dp = 220.dp,
    itemHeight: Dp = 26.dp,
    itemSelectable: (Int) -> Boolean = { true },
    itemContent: @Composable (index: Int, text: String, selected: Boolean) -> Unit,
) {
    val look = LocalSwingLookAndFeel.current
    val density = LocalDensity.current
    var open by remember { mutableStateOf(false) }
    Box(modifier) {
        Row(
            Modifier
                .fillMaxWidth()
                .height(27.dp)
                .background(look.colors.fieldBackground)
                .border(1.dp, if (open) look.colors.fieldFocusedBorder else look.colors.fieldBorder)
                .clickable { open = !open }
                .padding(start = 8.dp, end = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.weight(1f)) {
                itemContent(selectedIndex, items.getOrNull(selectedIndex).orEmpty(), false)
            }
            JLabel("▼", fontSize = 9.sp, color = look.colors.fieldForeground)
        }
        if (open) {
            Popup(
                offset = IntOffset(0, with(density) { 27.dp.roundToPx() }),
                onDismissRequest = { open = false },
                properties = PopupProperties(focusable = true),
            ) {
                Column(
                    Modifier
                        .width(popupWidth)
                        .background(look.colors.popupBackground)
                        .border(1.dp, look.colors.popupBorder),
                ) {
                    items.forEachIndexed { index, text ->
                        val selectable = itemSelectable(index)
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .height(itemHeight)
                                .background(
                                    if (selectable && index == selectedIndex) look.colors.selectionBackground
                                    else Color.Transparent,
                                )
                                .then(
                                    if (selectable) {
                                        Modifier.clickable {
                                            onSelectedIndexChange(index)
                                            open = false
                                        }
                                    } else {
                                        Modifier
                                    },
                                )
                                .padding(horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            itemContent(index, text, selectable && index == selectedIndex)
                        }
                    }
                }
            }
        }
    }
}

/** A compact list with a caller-supplied selection palette. */
@Composable
private fun G4SelectionList(
    items: List<String>,
    selectedIndex: Int,
    onSelectedIndexChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    selectedBackground: Color,
    selectedForeground: Color,
) {
    val look = LocalSwingLookAndFeel.current
    Column(
        modifier
            .background(look.colors.fieldBackground)
            .border(1.dp, look.colors.fieldBorder),
    ) {
        items.forEachIndexed { index, item ->
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(24.dp)
                    .background(if (index == selectedIndex) selectedBackground else Color.Transparent)
                    .clickable { onSelectedIndexChange(index) }
                    .padding(horizontal = 6.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                JLabel(
                    item,
                    color = if (index == selectedIndex) selectedForeground else look.colors.fieldForeground,
                )
            }
        }
    }
}

/** The spanning-renderer table: each row has a title, wrapped text and a reference column. */
@Composable
private fun G4InfoTable(
    rows: List<Triple<String, String, String>>,
    modifier: Modifier = Modifier,
) {
    val look = LocalSwingLookAndFeel.current
    var selected by remember { mutableStateOf(0) }
    Column(modifier.fillMaxWidth().border(1.dp, look.colors.tableGrid)) {
        rows.forEachIndexed { index, (title, body, reference) ->
            val highlighted = index == selected
            Row(
                Modifier
                    .fillMaxWidth()
                    .background(if (highlighted) look.colors.selectionBackground else look.colors.fieldBackground)
                    .clickable { selected = index }
                    .padding(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    Modifier
                        .size(22.dp)
                        .background(
                            when (index % 4) {
                                0 -> look.colors.error
                                1 -> look.colors.info
                                2 -> look.colors.warning
                                else -> look.colors.success
                            },
                        ),
                    contentAlignment = Alignment.Center,
                ) {
                    JLabel(
                        listOf("E", "I", "?", "!")[index % 4],
                        color = Color.White,
                        fontWeight = androidx.compose.ui.text.font.FontWeight.Bold,
                    )
                }
                Column(Modifier.weight(1f).padding(start = 8.dp)) {
                    JLabel(title, color = if (highlighted) look.colors.selectionForeground else look.colors.foreground)
                    JLabel(
                        body,
                        color = if (highlighted) look.colors.selectionForeground else look.colors.disabledForeground,
                        fontSize = 11.sp,
                    )
                }
                JLabel(
                    reference,
                    modifier = Modifier.width(118.dp),
                    color = if (highlighted) look.colors.selectionForeground else look.colors.link,
                    fontSize = 10.sp,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            if (index != rows.lastIndex) Box(Modifier.fillMaxWidth().height(1.dp).background(look.colors.tableGrid))
        }
    }
}

/** Text where pressing and dragging highlights whole words continuously. */
@Composable
private fun G4ContinuousWordText(
    text: String,
    modifier: Modifier = Modifier,
) {
    val look = LocalSwingLookAndFeel.current
    var layout by remember { mutableStateOf<TextLayoutResult?>(null) }
    var selection by remember { mutableStateOf<IntRange?>(null) }
    var anchor by remember { mutableStateOf(0..0) }

    fun updateSelection(result: TextLayoutResult, position: Offset, newAnchor: Boolean) {
        val offset = result.getOffsetForPosition(position).coerceIn(0, text.length)
        val word = g4WordRange(text, offset)
        if (newAnchor) anchor = word
        selection = minOf(anchor.first, word.first)..maxOf(anchor.last, word.last)
    }

    val annotated = buildAnnotatedString {
        append(text)
        selection?.let { range ->
            val first = range.first.coerceIn(0, text.length)
            val last = (range.last + 1).coerceIn(first, text.length)
            if (last > first) {
                addStyle(
                    SpanStyle(
                        background = look.colors.selectionBackground,
                        color = look.colors.selectionForeground,
                    ),
                    first,
                    last,
                )
            }
        }
    }

    Box(
        modifier
            .background(look.colors.fieldBackground)
            .border(1.dp, look.colors.fieldBorder)
            .padding(8.dp),
    ) {
        BasicText(
            text = annotated,
            modifier = Modifier
                .fillMaxWidth()
                .pointerInput(layout) {
                    detectDragGestures(
                        onDragStart = { position ->
                            layout?.let { updateSelection(it, position, true) }
                        },
                        onDrag = { change, _ ->
                            change.consume()
                            layout?.let { updateSelection(it, change.position, false) }
                        },
                    )
                },
            style = TextStyle(
                color = look.colors.fieldForeground,
                fontSize = look.metrics.fontSize,
                fontFamily = look.metrics.fontFamily,
            ),
            onTextLayout = { layout = it },
        )
    }
}

private fun g4WordRange(text: String, offset: Int): IntRange {
    if (text.isEmpty()) return 0..0
    val i = offset.coerceIn(0, text.length - 1)
    if (!text[i].isLetterOrDigit()) return i..i
    var start = i
    while (start > 0 && text[start - 1].isLetterOrDigit()) start--
    var end = i
    while (end < text.length - 1 && text[end + 1].isLetterOrDigit()) end++
    return start..end
}

private fun g4IsLeapYear(year: Int): Boolean =
    year % 4 == 0 && (year % 100 != 0 || year % 400 == 0)

private fun g4DaysInMonth(year: Int, month: Int): Int = when (month) {
    2 -> if (g4IsLeapYear(year)) 29 else 28
    4, 6, 9, 11 -> 30
    else -> 31
}

/** 0 = Sunday, Sakamoto's algorithm (commonMain-safe date maths). */
private fun g4DayOfWeek(year: Int, month: Int, day: Int): Int {
    val offsets = intArrayOf(0, 3, 2, 5, 0, 3, 5, 1, 4, 6, 2, 4)
    val y = if (month < 3) year - 1 else year
    return (y + y / 4 - y / 100 + y / 400 + offsets[month - 1] + day) % 7
}

// ---------------------------------------------------------------------------
// Examples
// ---------------------------------------------------------------------------

@Composable
fun ColumnSelectionTip() {
    val rows = listOf(
        listOf("aaa", "12", "true"),
        listOf("bbb", "5", "false"),
        listOf("CCC", "92", "true"),
        listOf("DDD", "0", "false"),
    )
    ScrollableExample {
        DemoSection("Column selection") {
            JLabel("Click a header to select the whole column", fontSize = 11.sp)
            G4GridTable(listOf("String", "Integer", "Boolean"), rows)
            G4GridTable(listOf("String", "Integer", "Boolean"), rows)
            HintText("The header handler selects the first and last cell of the clicked column; here the full column is highlighted.")
        }
        OutputBox("Both tables keep their own selection state.")
    }
}

@Composable
fun ColumnSpanningCellRendererTip() {
    val rows = listOf(
        Triple("public static final int ERROR_MESSAGE", "Used for error messages.", "See Also: Constant Field Values"),
        Triple("public static final int INFORMATION_MESSAGE", "Used for information messages.", "See Also: Constant Field Values"),
        Triple("public static final int QUESTION_MESSAGE", "Used for question messages.", "See Also: Constant Field Values"),
        Triple("public static final int WARNING_MESSAGE", "Used for warning messages.", "See Also: Constant Field Values"),
    )
    ScrollableExample {
        DemoSection("Column-spanning renderer") {
            G4InfoTable(rows)
            HintText("One renderer paints the icon, title and multi-line description across the visual column.")
        }
        OutputBox("Selected row uses the table selection colour, like the original orange cell background.")
    }
}

@Composable
fun ColumnWidthTooltipTip() {
    var columnWidth by remember { mutableIntStateOf(96) }
    var resizing by remember { mutableStateOf(false) }
    val rows = listOf(
        listOf("aaa", "12", "true"),
        listOf("bbb", "5", "false"),
        listOf("CCC", "92", "true"),
        listOf("DDD", "0", "false"),
    )
    ScrollableExample {
        DemoSection("Column width tooltip") {
            LabeledRow("String width:") {
                JSlider(
                    value = columnWidth,
                    onValueChange = {
                        columnWidth = it
                        resizing = true
                    },
                    min = 50,
                    max = 220,
                    modifier = Modifier.width(220.dp),
                )
                JLabel("${columnWidth}px")
            }
            JTable(
                columns = listOf(
                    JTableColumn("String", width = columnWidth.dp),
                    JTableColumn("Integer"),
                    JTableColumn("Boolean"),
                ),
                rows = rows,
                modifier = Modifier.fillMaxWidth(),
            )
            if (resizing) JLabel("Width: ${columnWidth}px", color = LocalSwingLookAndFeel.current.colors.info)
            DemoRow {
                JButton("Finish resize", { resizing = false })
            }
            HintText("Dragging in Swing shows a floating tool tip; moving the slider shows the same width readout.")
        }
        OutputBox("Current column width: ${columnWidth}px")
    }
}

@Composable
fun ComboBoxBorderTip() {
    val items = listOf("1234", "5555555555555555555555", "6789000000000")
    var selected by remember { mutableIntStateOf(0) }
    ScrollableExample {
        DemoSection("ComboBox borders") {
            LabeledRow("MetalComboBoxUI:") {
                JComboBox(items, selected, { selected = it }, modifier = Modifier.width(220.dp))
            }
            LabeledRow("BasicComboBoxUI:") {
                Box(Modifier.background(Color.Black).border(1.dp, Color.White).padding(1.dp)) {
                    JComboBox(items, selected, { selected = it }, modifier = Modifier.width(220.dp))
                }
            }
            LabeledRow("Custom editor border:") {
                Box(Modifier.border(2.dp, Color(0xFF22C55E)).padding(1.dp)) {
                    JComboBox(
                        items = items,
                        selectedIndex = selected,
                        onSelectedIndexChange = { selected = it },
                        editable = true,
                        modifier = Modifier.width(220.dp),
                    )
                }
            }
            HintText("The original swaps the ComboBox and editor borders per look-and-feel; these wrappers apply equivalent borders.")
        }
        OutputBox("Selected: ${items[selected]}")
    }
}

@Composable
fun ComboBoxCellEditorTip() {
    val names = listOf("Name 0", "Name 1", "Name 2")
    var rows by remember {
        mutableStateOf(
            listOf(
                listOf("12", names[0], "true"),
                listOf("5", names[2], "false"),
                listOf("92", names[1], "true"),
                listOf("3", names[0], "false"),
            ),
        )
    }
    var lastEdit by remember { mutableStateOf("None") }
    val look = LocalSwingLookAndFeel.current
    fun edit(row: Int, value: String) {
        rows = rows.mapIndexed { index, cells ->
            if (index == row) cells.toMutableList().also { it[1] = value } else cells
        }
        lastEdit = "row $row -> $value"
    }
    ScrollableExample {
        DemoSection("JComboBox table cell editor") {
            Column(Modifier.fillMaxWidth().border(1.dp, look.colors.tableGrid)) {
                Row(Modifier.fillMaxWidth().background(look.colors.tableHeaderBackground)) {
                    listOf("Integer", "String", "Boolean").forEach { title ->
                        Box(Modifier.weight(1f).padding(6.dp)) { JLabel(title, color = look.colors.tableHeaderForeground) }
                    }
                }
                rows.forEachIndexed { row, cells ->
                    Row(
                        Modifier.fillMaxWidth().background(
                            if (row % 2 == 1) look.colors.alternateRowBackground else look.colors.fieldBackground,
                        ).height(34.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(Modifier.weight(0.7f).padding(horizontal = 6.dp)) { JLabel(cells[0]) }
                        Box(Modifier.weight(1.3f).padding(horizontal = 4.dp)) {
                            JComboBox(
                                items = names,
                                selectedIndex = names.indexOf(cells[1]).coerceAtLeast(0),
                                onSelectedIndexChange = { edit(row, names[it]) },
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                        Box(Modifier.weight(1f).padding(horizontal = 6.dp)) { JLabel(cells[2]) }
                    }
                }
            }
            HintText("Each String cell owns a combo editor; choosing an item commits the value back into the model.")
        }
        OutputBox("Last edit: $lastEdit")
    }
}

@Composable
fun ComboBoxCellEditorInsetsTip() {
    val values = listOf("11111", "222", "3")
    var borderValue by remember { mutableStateOf("AAA") }
    var comboValue by remember { mutableStateOf("a") }
    var lastEdit by remember { mutableStateOf("None") }
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("Combo cell editor insets") {
            LabeledRow("Border cell:") {
                JTextField(borderValue, {
                    borderValue = it
                    lastEdit = "Border -> $it"
                }, Modifier.width(220.dp))
            }
            LabeledRow("Padded combo:") {
                Box(Modifier.background(look.colors.fieldBackground).border(1.dp, look.colors.fieldBorder)) {
                    Box(Modifier.padding(horizontal = 10.dp, vertical = 8.dp)) {
                        JComboBox(
                            items = values,
                            selectedIndex = values.indexOf(comboValue).coerceAtLeast(0),
                            onSelectedIndexChange = {
                                comboValue = values[it]
                                lastEdit = "JPanel+JComboBox -> $comboValue"
                            },
                            editable = true,
                            modifier = Modifier.width(200.dp),
                        )
                    }
                }
            }
            JLabel("The second editor is a JPanel with 10/8 dp insets around the combo.", fontSize = 11.sp)
            HintText("Insets are applied outside the editor while the cell keeps its row height.")
        }
        OutputBox("Last edit: $lastEdit")
    }
}

@Composable
fun ComboBoxDropdownSelectionTip() {
    var items by remember { mutableStateOf(listOf("123456", "7890", "a")) }
    var selected by remember { mutableIntStateOf(0) }
    var text by remember { mutableStateOf(items[0]) }
    var message by remember { mutableStateOf("Type a value, then select it.") }
    ScrollableExample {
        DemoSection("Select editor text in the popup") {
            JComboBox(
                items = items,
                selectedIndex = selected,
                onSelectedIndexChange = {
                    selected = it
                    text = items[it]
                    message = "Popup selection: ${items[it]}"
                },
                editable = true,
                text = text,
                onTextChange = { text = it },
                modifier = Modifier.width(240.dp),
            )
            DemoRow {
                JButton("Select typed value", {
                    val existing = items.indexOf(text)
                    if (existing >= 0) {
                        selected = existing
                        message = "Selected existing item: $text"
                    } else if (text.isNotBlank()) {
                        items = listOf(text) + items
                        selected = 0
                        message = "Inserted and selected: $text"
                    }
                })
                JButton("Clear", {
                    text = ""
                    message = "Editor cleared"
                })
            }
            HintText("Swing selects the editor text when the popup becomes visible; this button performs the same commit.")
        }
        OutputBox(message)
    }
}

@Composable
fun ComboBoxEditorVerifierTip() {
    val initial = listOf("123456", "7890")
    var items by remember { mutableStateOf(initial) }
    var selected by remember { mutableIntStateOf(0) }
    var text by remember { mutableStateOf(initial[0]) }
    var message by remember { mutableStateOf("Length limit: 6 characters") }
    val valid = text.length <= 6
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("Editor input verifier") {
            Box(
                Modifier
                    .width(260.dp)
                    .border(1.dp, if (valid) look.colors.fieldBorder else look.colors.error, androidx.compose.foundation.shape.RoundedCornerShape(2.dp)),
            ) {
                JComboBox(
                    items = items,
                    selectedIndex = selected,
                    onSelectedIndexChange = {
                        selected = it
                        text = items[it]
                    },
                    editable = true,
                    text = text,
                    onTextChange = { text = it },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            DemoRow {
                JButton("Commit", {
                    if (valid) {
                        if (text !in items && text.isNotBlank()) items = items + text
                        selected = items.indexOf(text).coerceAtLeast(0)
                        message = "Accepted: $text"
                    } else {
                        message = "Rejected: ${text.length} > 6 characters"
                    }
                })
                JButton("Reset", {
                    text = initial[0]
                    selected = 0
                    message = "Reset"
                })
            }
            HintText("The editor border turns red while the verifier would fail; Commit is blocked at the same point.")
        }
        OutputBox("Length: ${text.length}/6 - $message")
    }
}

@Composable
fun ComboBoxFocusBorderTip() {
    val items = listOf("11111", "222", "3")
    var selected by remember { mutableIntStateOf(0) }
    var focusIndex by remember { mutableIntStateOf(2) }
    var focusable by remember { mutableStateOf(true) }
    val look = LocalSwingLookAndFeel.current
    val labels = listOf("default", "setFocusable(false)", "custom renderer", "paintBorder")
    ScrollableExample {
        DemoSection("ComboBox focus border") {
            JCheckBox("Focusable", focusable, { focusable = it })
            labels.forEachIndexed { index, label ->
                val focused = index == focusIndex
                LabeledRow(label) {
                    Box(
                        Modifier
                            .weight(1f)
                            .border(
                                if (focused && (index != 1 || focusable)) 2.dp else 1.dp,
                                if (focused && (index != 1 || focusable)) look.colors.fieldFocusedBorder else look.colors.fieldBorder,
                            )
                            .padding(1.dp)
                            .clickable { focusIndex = index },
                    ) {
                        JComboBox(
                            items = items,
                            selectedIndex = selected,
                            onSelectedIndexChange = { selected = it },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                    JButton("focus", { focusIndex = index }, minWidth = 54.dp)
                }
            }
            HintText("Click a row to give it focus; the focused row paints a thicker border, as the custom paintBorder does.")
        }
        OutputBox("Selected: ${items[selected]}\nFocused: ${labels[focusIndex]}")
    }
}


@Composable
fun ComboBoxForceOpaqueTip() {
    val items = listOf("111111", "2222222222", "333333333333")
    var selected by remember { mutableIntStateOf(0) }
    var forceOpaque by remember { mutableStateOf(false) }
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("ComboBox forceOpaque") {
            JCheckBox("ComboBox.forceOpaque", forceOpaque, { forceOpaque = it })
            JPanel(
                modifier = Modifier.fillMaxWidth(),
                background = Color(0xFF1B1B1B),
            ) {
                Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("ComboPopup", "DefaultListCellRenderer", "UIDefaults").forEach { label ->
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            JLabel(label, Modifier.width(150.dp), color = Color.White)
                            Box(
                                Modifier
                                    .weight(1f)
                                    .background(look.colors.fieldBackground.copy(alpha = if (forceOpaque) 1f else 0.35f))
                                    .padding(2.dp),
                            ) {
                                JComboBox(
                                    items = items,
                                    selectedIndex = selected,
                                    onSelectedIndexChange = { selected = it },
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                        }
                    }
                }
            }
            HintText("Opaque renderers paint their own background; translucent wrappers mimic forceOpaque=false.")
        }
        OutputBox("Selected: ${items[selected]}\nforceOpaque: $forceOpaque")
    }
}

@Composable
fun ComboBoxForegroundColorTip() {
    val names = listOf("Red", "Green", "Blue", "Cyan", "Orange", "Magenta")
    val colors = listOf(Color.Red, Color.Green, Color.Blue, Color.Cyan, Color(0xFFFF9800), Color.Magenta)
    var selected by remember { mutableIntStateOf(0) }
    ScrollableExample {
        DemoSection("ComboBox item foreground") {
            LabeledRow("default:") {
                JComboBox(names, selected, { selected = it }, modifier = Modifier.width(220.dp))
            }
            LabeledRow("setForeground:") {
                G4DropdownField(
                    items = names,
                    selectedIndex = selected,
                    onSelectedIndexChange = { selected = it },
                    modifier = Modifier.width(220.dp),
                    itemContent = { index, text, isSelected ->
                        JLabel(
                            text,
                            color = if (isSelected) LocalSwingLookAndFeel.current.colors.selectionForeground else colors[index],
                        )
                    },
                )
            }
            LabeledRow("swatch:") {
                ColorSwatch(colors[selected], Modifier.size(24.dp))
                JLabel(names[selected])
            }
            HintText("A custom renderer colours each item; the swatch confirms the colour attached to the value.")
        }
        OutputBox("Selected: ${names[selected]}")
    }
}

@Composable
fun ComboBoxHighlightFilterTip() {
    var items by remember {
        mutableStateOf(listOf("1111", "1111222", "111122233", "111122233444", "12345", "67890", "55551", "555512"))
    }
    var selected by remember { mutableIntStateOf(0) }
    var text by remember { mutableStateOf("") }
    var added by remember { mutableStateOf("") }
    val suggestions = items.filter { it.contains(text) && it != text }
    ScrollableExample {
        DemoSection("Highlight-filtered combo") {
            JComboBox(
                items = items,
                selectedIndex = selected,
                onSelectedIndexChange = {
                    selected = it
                    text = items[it]
                },
                editable = true,
                text = text,
                onTextChange = { text = it },
                modifier = Modifier.width(240.dp),
            )
            DemoRow {
                JButton("Complete", {
                    suggestions.firstOrNull()?.let { text = it }
                })
                JButton("Add typed value", {
                    if (text.isNotBlank() && text !in items) {
                        items = items + text
                        added = text
                    }
                })
            }
            if (suggestions.isNotEmpty()) {
                Column(Modifier.fillMaxWidth().border(1.dp, LocalSwingLookAndFeel.current.colors.fieldBorder)) {
                    suggestions.take(6).forEach { suggestion ->
                        Box(
                            Modifier.fillMaxWidth().clickable { text = suggestion }.padding(5.dp),
                        ) {
                            JLabel(suggestion, color = LocalSwingLookAndFeel.current.colors.link)
                        }
                    }
                }
            } else {
                JLabel("No matching items", fontSize = 11.sp)
            }
            HintText("The filter highlights matching prefixes; Complete copies the first match into the editor.")
        }
        OutputBox("Text: $text\nMatches: ${suggestions.size}${if (added.isNotEmpty()) "\nAdded: $added" else ""}")
    }
}

@Suppress("DEPRECATION")
@Composable
fun ComboBoxItemCopyTip() {
    val clipboard = LocalClipboardManager.current
    var items by remember { mutableStateOf((0 until 5).map { "item: $it" }.toMutableList()) }
    var selected by remember { mutableIntStateOf(0) }
    var text by remember { mutableStateOf(items[0]) }
    var copied by remember { mutableStateOf("") }
    ScrollableExample {
        DemoSection("Copy a combo item") {
            JComboBox(
                items = items,
                selectedIndex = selected,
                onSelectedIndexChange = {
                    selected = it
                    text = items[it]
                },
                editable = true,
                text = text,
                onTextChange = { text = it },
                modifier = Modifier.width(240.dp),
            )
            DemoRow {
                JButton("Copy selected", {
                    val data = items.getOrNull(selected).orEmpty()
                    if (data.isNotEmpty()) {
                        clipboard.setText(AnnotatedString(data))
                        copied = data
                    }
                })
                JButton("Copy editor text", {
                    if (text.isNotEmpty()) {
                        clipboard.setText(AnnotatedString(text))
                        copied = text
                    }
                })
            }
            HintText("The original binds Ctrl+C and a popup item; these buttons put the selected value on the real clipboard.")
        }
        OutputBox("Clipboard: ${copied.ifEmpty { "(empty)" }}")
    }
}

@Composable
fun ComboBoxNoActionOnKeyNavigationTip() {
    val items = (0..9).map { "0000$it" }
    var noAction by remember { mutableStateOf(false) }
    var enterSelects by remember { mutableStateOf(true) }
    var selected by remember { mutableIntStateOf(0) }
    var editableSelected by remember { mutableIntStateOf(0) }
    var message by remember { mutableStateOf("Use the navigation buttons.") }
    fun navigate(delta: Int) {
        if (noAction) {
            message = "ComboBox.noActionOnKeyNavigation=true: selection unchanged"
        } else {
            selected = (selected + delta).coerceIn(items.indices)
            editableSelected = (editableSelected + delta).coerceIn(items.indices)
            message = "Moved to ${items[selected]}"
        }
    }
    ScrollableExample {
        DemoSection("Key navigation flags") {
            JCheckBox("ComboBox.noActionOnKeyNavigation", noAction, { noAction = it })
            JCheckBox("ComboBox.isEnterSelectablePopup", enterSelects, { enterSelects = it })
            DemoRow {
                JComboBox(items, selected, { selected = it }, modifier = Modifier.weight(1f))
                JComboBox(items, editableSelected, { editableSelected = it }, editable = true, modifier = Modifier.weight(1f))
            }
            DemoRow {
                JButton("▲ previous", { navigate(-1) })
                JButton("▼ next", { navigate(1) })
            }
            HintText("The checkboxes mirror the UIManager flags; the buttons apply the same navigation policy.")
        }
        OutputBox("$message\nEnter selects popup: $enterSelects")
    }
}

@Composable
fun ComboBoxOverflowToolTipsTip() {
    val items = listOf(
        "0123456789/0123456789/0123456789/0123456789/01.jpg",
        "abc.tif",
        "aaa-bbb-ccc.pdf",
        "c:/0123456789/0123456789/0123456789/0123456789/02.mpg",
        "http://localhost/0123456789/0123456789/0123456789/0123456789/03.png",
    )
    var withTip by remember { mutableIntStateOf(0) }
    var plain by remember { mutableIntStateOf(1) }
    ScrollableExample {
        DemoSection("Overflow tool tips") {
            LabeledRow("ToolTipComboBox:") {
                JComboBox(
                    items = items,
                    selectedIndex = withTip,
                    onSelectedIndexChange = { withTip = it },
                    toolTipText = items[withTip],
                    modifier = Modifier.width(250.dp),
                )
            }
            LabeledRow("Default JComboBox:") {
                JComboBox(items, plain, { plain = it }, modifier = Modifier.width(250.dp))
            }
            HintText("Hover the first combo: the tool tip repeats the full text that does not fit in the closed field.")
        }
        OutputBox("With tip: ${items[withTip]}\nPlain: ${items[plain]}")
    }
}

@Composable
fun ComboBoxPlaceholderTip() {
    val categories = listOf("colors", "sports", "food")
    val values = mapOf(
        "colors" to listOf("blue", "violet", "red", "yellow"),
        "sports" to listOf("basketball", "soccer", "football", "hockey"),
        "food" to listOf("hot dogs", "pizza", "ravioli", "bananas"),
    )
    var category by remember { mutableIntStateOf(0) }
    var type by remember { mutableIntStateOf(0) }
    val categoryItems = listOf("- Select category -") + categories
    val typeItems = if (category == 0) listOf("- Select type -") else listOf("- Select type -") + values.getValue(categories[category - 1])
    ScrollableExample {
        DemoSection("ComboBox placeholder") {
            LabeledRow("Category") {
                JComboBox(
                    items = categoryItems,
                    selectedIndex = category,
                    onSelectedIndexChange = {
                        category = it
                        type = 0
                    },
                    modifier = Modifier.width(240.dp),
                )
            }
            LabeledRow("Type") {
                JComboBox(typeItems, type, { type = it }, modifier = Modifier.width(240.dp))
            }
            DemoRow {
                JButton("Clear", {
                    category = 0
                    type = 0
                })
            }
            HintText("Index 0 holds the placeholder text; changing the category rebuilds the dependent model.")
        }
        OutputBox("Category: ${categoryItems[category]}\nType: ${typeItems[type]}")
    }
}

@Composable
fun ComboBoxScrollBarTip() {
    val items = listOf(
        "333333", "aaa", "1234555", "555555555555", "666666", "bbb",
        "444444444", "1234", "000000000000000", "2222222222", "ccc", "111111111111111111",
    )
    var selected by remember { mutableIntStateOf(0) }
    var visibleRows by remember { mutableIntStateOf(4) }
    ScrollableExample {
        DemoSection("Combo popup scroll bar") {
            LabeledRow("Visible rows:") {
                JSpinner(visibleRows, { visibleRows = it }, min = 2, max = 10, step = 1, modifier = Modifier.width(90.dp))
                JComboBox(
                    items = items,
                    selectedIndex = selected,
                    onSelectedIndexChange = { selected = it },
                    maxVisibleRows = visibleRows,
                    modifier = Modifier.width(240.dp),
                )
            }
            JLabel("Open the popup; the list scrolls after $visibleRows rows.", fontSize = 11.sp)
            HintText("maxVisibleRows is the KMP equivalent of sizing the popup and letting its JScrollBar appear.")
        }
        OutputBox("Selected: ${items[selected]}")
    }
}

@Composable
fun ComboBoxSelectNextPreviousTip() {
    val items = listOf("Metal", "Nimbus", "Windows", "Motif", "GTK")
    var clamped by remember { mutableIntStateOf(0) }
    var wrapped by remember { mutableIntStateOf(0) }
    fun nextClamped() {
        clamped = (clamped + 1).coerceAtMost(items.lastIndex)
    }
    fun previousClamped() {
        clamped = (clamped - 1).coerceAtLeast(0)
    }
    fun nextWrapped() {
        wrapped = (wrapped + 1) % items.size
    }
    fun previousWrapped() {
        wrapped = (wrapped - 1 + items.size) % items.size
    }
    ScrollableExample {
        DemoSection("Select next / previous") {
            LabeledRow("BasicComboBoxUI:") {
                JButton("▲", { previousClamped() })
                JComboBox(items, clamped, { clamped = it }, modifier = Modifier.width(170.dp))
                JButton("▼", { nextClamped() })
            }
            LabeledRow("selectNext2:") {
                JButton("▲", { previousWrapped() })
                JComboBox(items, wrapped, { wrapped = it }, modifier = Modifier.width(170.dp))
                JButton("▼", { nextWrapped() })
            }
            HintText("The second row wraps around the model, which is what selectNext2/selectPrevious2 do.")
        }
        OutputBox("Clamped: ${items[clamped]}\nWrapped: ${items[wrapped]}")
    }
}

@Composable
fun ComboBoxSelectionBackgroundTip() {
    val items = listOf("111", "2222", "33333")
    var defaultIndex by remember { mutableIntStateOf(0) }
    var customIndex by remember { mutableIntStateOf(0) }
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("Selection background") {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    JLabel("UIManager.put(...)", fontSize = 11.sp)
                    JComboBox(items, defaultIndex, { defaultIndex = it }, modifier = Modifier.fillMaxWidth())
                    G4SelectionList(
                        items = items,
                        selectedIndex = defaultIndex,
                        onSelectedIndexChange = { defaultIndex = it },
                        modifier = Modifier.fillMaxWidth(),
                        selectedBackground = look.colors.selectionBackground,
                        selectedForeground = look.colors.selectionForeground,
                    )
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    JLabel("ListCellRenderer", fontSize = 11.sp)
                    JComboBox(items, customIndex, { customIndex = it }, modifier = Modifier.fillMaxWidth())
                    G4SelectionList(
                        items = items,
                        selectedIndex = customIndex,
                        onSelectedIndexChange = { customIndex = it },
                        modifier = Modifier.fillMaxWidth(),
                        selectedBackground = Color(0xFFFF8C00),
                        selectedForeground = Color.White,
                    )
                }
            }
            HintText("The left list uses the theme selection colours; the right one uses orange/white as the custom renderer does.")
        }
        OutputBox("Theme: ${items[defaultIndex]}  |  Custom: ${items[customIndex]}")
    }
}

@Composable
fun ComboBoxSeparatorTip() {
    val entries = listOf(
        "0000", "0000111", "000011122", "00001112233333", "────────",
        "bbb1", "bbb12", "bbb33333", "────────", "11111", "2222222",
    )
    var selected by remember { mutableIntStateOf(0) }
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("ComboBox separators") {
            G4DropdownField(
                items = entries,
                selectedIndex = selected,
                onSelectedIndexChange = { if (entries[it] != "────────") selected = it },
                modifier = Modifier.width(250.dp),
                itemSelectable = { entries[it] != "────────" },
                itemContent = { _, text, isSelected ->
                    if (text == "────────") {
                        JSeparator(Modifier.fillMaxWidth())
                    } else {
                        JLabel(
                            text,
                            color = if (isSelected) look.colors.selectionForeground else look.colors.fieldForeground,
                        )
                    }
                },
            )
            DemoRow {
                JButton("Select next item", {
                    var index = selected
                    do {
                        index = (index + 1) % entries.size
                    } while (entries[index] == "────────")
                    selected = index
                })
            }
            HintText("Separator rows are rendered but skipped by selection, matching the custom selectNext/Previous actions.")
        }
        OutputBox("Selected: ${entries[selected]}")
    }
}

@Composable
fun ComboBoxSuggestionTip() {
    var items by remember { mutableStateOf(listOf("1111", "1111222", "111122233", "111122233444", "12345", "67890", "55551", "555512")) }
    var selected by remember { mutableIntStateOf(0) }
    var text by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("Type to see suggestions.") }
    val suggestions = items.filter { it.startsWith(text) && it != text }.take(5)
    ScrollableExample {
        DemoSection("Auto-completion combo") {
            JComboBox(
                items = items,
                selectedIndex = selected,
                onSelectedIndexChange = {
                    selected = it
                    text = items[it]
                },
                editable = true,
                text = text,
                onTextChange = { text = it },
                modifier = Modifier.width(260.dp),
            )
            DemoRow {
                JButton("Right completion", {
                    suggestions.firstOrNull()?.let {
                        text = it
                        message = "Completed to $it"
                    }
                })
                JButton("Add / select", {
                    if (text.isNotBlank()) {
                        val existing = items.indexOf(text)
                        if (existing >= 0) {
                            selected = existing
                            message = "Selected existing $text"
                        } else {
                            items = (items + text).sorted()
                            selected = items.indexOf(text)
                            message = "Added $text"
                        }
                    }
                })
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                suggestions.forEach { suggestion ->
                    Box(Modifier.fillMaxWidth().clickable { text = suggestion }.padding(3.dp)) {
                        JLabel(suggestion, color = LocalSwingLookAndFeel.current.colors.link, fontSize = 11.sp)
                    }
                }
            }
            HintText("Typing narrows the suggestion list; Right completion fills the editor with the first match.")
        }
        OutputBox(message)
    }
}

@Composable
fun ComboCellEditorTip() {
    val names = listOf("Name 0", "Name 1", "Name 2")
    var integer by remember { mutableIntStateOf(12) }
    var nameIndex by remember { mutableIntStateOf(0) }
    var flag by remember { mutableStateOf(true) }
    var lastEdit by remember { mutableStateOf("None") }
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("DefaultCellEditor with a combo") {
            Row(
                Modifier.fillMaxWidth().background(look.colors.fieldBackground).border(1.dp, look.colors.tableGrid),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.width(70.dp).padding(6.dp)) { JLabel(integer.toString()) }
                Box(Modifier.weight(1f).padding(4.dp)) {
                    JComboBox(
                        items = names,
                        selectedIndex = nameIndex,
                        onSelectedIndexChange = {
                            nameIndex = it
                            lastEdit = names[it]
                        },
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                JCheckBox("Boolean", flag, {
                    flag = it
                    lastEdit = "Boolean -> $it"
                }, Modifier.padding(horizontal = 6.dp))
            }
            DemoRow {
                JButton("Next integer", {
                    integer += 5
                    lastEdit = "Integer -> $integer"
                })
            }
            HintText("The String column is edited by a combo; the integer and boolean columns keep their own editors.")
        }
        OutputBox("Integer: $integer\nString: ${names[nameIndex]}\nBoolean: $flag\nLast edit: $lastEdit")
    }
}

@Composable
fun ComboCellRendererTip() {
    val options = listOf("Name 0", "Name 1", "Name 2")
    var values by remember { mutableStateOf(listOf("Name 0", "Name 2", "Name 1", "Name 0")) }
    var integers by remember { mutableStateOf(listOf(12, 5, 92, 0)) }
    var flags by remember { mutableStateOf(listOf(true, false, true, false)) }
    var lastEdit by remember { mutableStateOf("None") }
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("Combo-looking cell renderer") {
            Column(Modifier.fillMaxWidth().border(1.dp, look.colors.tableGrid)) {
                Row(Modifier.fillMaxWidth().background(look.colors.tableHeaderBackground)) {
                    listOf("Integer", "String", "Boolean").forEach {
                        Box(Modifier.weight(1f).padding(6.dp)) { JLabel(it, color = look.colors.tableHeaderForeground) }
                    }
                }
                values.indices.forEach { row ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .height(30.dp)
                            .background(if (row % 2 == 0) Color(0xFFF0F0FA) else look.colors.fieldBackground),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(Modifier.weight(1f).padding(horizontal = 6.dp)) { JLabel(integers[row].toString()) }
                        Box(
                            Modifier
                                .weight(1f)
                                .padding(horizontal = 6.dp)
                                .background(look.colors.fieldBackground)
                                .border(1.dp, look.colors.fieldBorder)
                                .clickable {
                                    val next = (options.indexOf(values[row]) + 1) % options.size
                                    values = values.mapIndexed { index, value -> if (index == row) options[next] else value }
                                    lastEdit = "row $row -> ${options[next]}"
                                }
                                .padding(3.dp),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                JLabel(values[row], Modifier.weight(1f))
                                JLabel("▼", fontSize = 8.sp)
                            }
                        }
                        Box(Modifier.weight(1f).padding(horizontal = 6.dp)) {
                            JCheckBox(if (flags[row]) "true" else "false", flags[row], {
                                flags = flags.mapIndexed { index, value -> if (index == row) it else value }
                                lastEdit = "boolean row $row -> $it"
                            })
                        }
                    }
                }
            }
            HintText("Rows alternate like prepareRenderer; the String cell paints a closed combo and cycles values on click.")
        }
        OutputBox("Last edit: $lastEdit")
    }
}

@Composable
fun ComboEditorPlaceholderTip() {
    val categories = listOf("colors", "sports", "food")
    val values = mapOf(
        "colors" to listOf("blue", "violet", "red", "yellow"),
        "sports" to listOf("basketball", "soccer", "football", "hockey"),
        "food" to listOf("hot dogs", "pizza", "ravioli", "bananas"),
    )
    var category by remember { mutableIntStateOf(-1) }
    var type by remember { mutableIntStateOf(-1) }
    var typeText by remember { mutableStateOf("") }
    val categoryItems = listOf("- Select category -") + categories
    val typeItems = if (category < 0) emptyList() else values.getValue(categories[category])
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("Editable combo placeholder") {
            LabeledRow("Category") {
                JComboBox(
                    items = categoryItems,
                    selectedIndex = category + 1,
                    onSelectedIndexChange = {
                        category = it - 1
                        type = -1
                        typeText = ""
                    },
                    modifier = Modifier.width(240.dp),
                )
            }
            LabeledRow("Type") {
                JLayer(
                    modifier = Modifier.width(240.dp),
                    content = {
                        JComboBox(
                            items = typeItems.ifEmpty { listOf("") },
                            selectedIndex = type.coerceAtLeast(0),
                            onSelectedIndexChange = {
                                type = it
                                typeText = typeItems.getOrElse(it) { "" }
                            },
                            editable = true,
                            text = typeText,
                            onTextChange = { typeText = it },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    },
                    layer = {
                        if (typeText.isEmpty() && typeItems.isNotEmpty()) {
                            Box(
                                Modifier.fillMaxSize().padding(start = 8.dp, end = 24.dp),
                                contentAlignment = Alignment.CenterStart,
                            ) {
                                JLabel("- Select type -", color = look.colors.disabledForeground)
                            }
                        }
                    },
                )
            }
            DemoRow {
                JButton("Clear", {
                    category = -1
                    type = -1
                    typeText = ""
                })
            }
            HintText("The placeholder is a JLayer painted over the empty editable combo when no type is selected.")
        }
        OutputBox("Category: ${if (category < 0) "(none)" else categories[category]}\nType: ${typeText.ifEmpty { "(none)" }}")
    }
}

@Composable
fun ComboItemHeightTip() {
    val items = listOf("JComboBox 11111:", "JComboBox 222:", "JComboBox 33:")
    var selected by remember { mutableIntStateOf(0) }
    var itemHeight by remember { mutableIntStateOf(28) }
    ScrollableExample {
        DemoSection("Combo item height") {
            LabeledRow("Item height:") {
                JSlider(itemHeight, { itemHeight = it }, min = 18, max = 48, modifier = Modifier.width(220.dp))
                JLabel("${itemHeight}px")
            }
            LabeledRow("Custom renderer:") {
                G4DropdownField(
                    items = items,
                    selectedIndex = selected,
                    onSelectedIndexChange = { selected = it },
                    modifier = Modifier.width(240.dp),
                    itemHeight = itemHeight.dp,
                    itemContent = { _, text, isSelected ->
                        JLabel(
                            text,
                            color = if (isSelected) LocalSwingLookAndFeel.current.colors.selectionForeground
                            else LocalSwingLookAndFeel.current.colors.fieldForeground,
                        )
                    },
                )
            }
            LabeledRow("Default:") {
                JComboBox(items, selected, { selected = it }, modifier = Modifier.width(240.dp))
            }
            HintText("The popup rows follow the chosen height, like a renderer that changes getPreferredSize.")
        }
        OutputBox("Selected: ${items[selected]}\nRow height: ${itemHeight}dp")
    }
}

@Composable
fun ComboPopupWidthTip() {
    val items = listOf("1111", "22222222", "3333333333", "012345678901234567890123456789012345678901234567890123456789", "444", "55555")
    var normal by remember { mutableIntStateOf(0) }
    var wide by remember { mutableIntStateOf(0) }
    ScrollableExample {
        DemoSection("Popup width") {
            LabeledRow("normal:") {
                G4DropdownField(
                    items = items,
                    selectedIndex = normal,
                    onSelectedIndexChange = { normal = it },
                    modifier = Modifier.width(190.dp),
                    popupWidth = 190.dp,
                    itemContent = { _, text, selected -> JLabel(text, color = if (selected) LocalSwingLookAndFeel.current.colors.selectionForeground else LocalSwingLookAndFeel.current.colors.fieldForeground, maxLines = 1) },
                )
            }
            LabeledRow("wide:") {
                G4DropdownField(
                    items = items,
                    selectedIndex = wide,
                    onSelectedIndexChange = { wide = it },
                    modifier = Modifier.width(190.dp),
                    popupWidth = 360.dp,
                    itemContent = { _, text, selected -> JLabel(text, color = if (selected) LocalSwingLookAndFeel.current.colors.selectionForeground else LocalSwingLookAndFeel.current.colors.fieldForeground) },
                )
            }
            HintText("The wide popup is independent of the closed control width, as the custom popup listener makes it.")
        }
        OutputBox("Normal: ${items[normal]}\nWide: ${items[wide]}")
    }
}

@Composable
fun CompactSliderTip() {
    var value by remember { mutableIntStateOf(50) }
    ScrollableExample {
        DemoSection("Compact slider") {
            JProgressBar(value, modifier = Modifier.fillMaxWidth(), stringPainted = true, string = "$value%")
            DemoRow {
                JButton("-5", { value = (value - 5).coerceAtLeast(0) }, minWidth = 52.dp)
                JSpinner(value, { value = it }, min = 0, max = 100, step = 5, modifier = Modifier.width(92.dp))
                JButton("+5", { value = (value + 5).coerceAtMost(100) }, minWidth = 52.dp)
            }
            JSlider(value, { value = it }, min = 0, max = 100, paintTicks = true, paintLabels = true, majorTickSpacing = 25, minorTickSpacing = 5)
            HintText("The spinner, progress bar and slider share one value, like a compact slider built from layered components.")
        }
        OutputBox("Value: $value", emphasis = true)
    }
}

@Composable
fun ComparisonDifferenceImagesTip() {
    var mode by remember { mutableStateOf("a") }
    val background = Color(0xFF0B1220)
    ScrollableExample {
        DemoSection("Difference image") {
            Canvas(Modifier.fillMaxWidth().height(180.dp).background(background)) {
                val w = size.width
                val h = size.height
                val sunA = Offset(w * 0.30f, h * 0.30f)
                val sunB = Offset(w * 0.58f, h * 0.30f)
                val houseA = Offset(w * 0.36f, h * 0.56f)
                val houseB = Offset(w * 0.48f, h * 0.56f)
                val houseSize = Size(w * 0.24f, h * 0.30f)
                when (mode) {
                    "a" -> {
                        drawRect(Color(0xFF1E3A5F))
                        drawCircle(Color(0xFFFFD166), radius = h * 0.13f, center = sunA)
                        drawRect(Color(0xFFE76F51), topLeft = houseA, size = houseSize)
                        drawRect(Color(0xFF264653), topLeft = Offset(houseA.x, houseA.y - h * 0.08f), size = Size(houseSize.width, h * 0.08f))
                    }
                    "b" -> {
                        drawRect(Color(0xFF1E3A5F))
                        drawCircle(Color(0xFFFFD166), radius = h * 0.13f, center = sunB)
                        drawRect(Color(0xFF2A9D8F), topLeft = houseB, size = houseSize)
                        drawRect(Color(0xFF264653), topLeft = Offset(houseB.x, houseB.y - h * 0.08f), size = Size(houseSize.width, h * 0.08f))
                    }
                    else -> {
                        drawRect(Color(0xFF111827))
                        drawCircle(Color(0xFFFFD166), radius = h * 0.13f, center = sunA, style = Stroke(2f))
                        drawCircle(Color(0xFFF97316), radius = h * 0.13f, center = sunB, style = Stroke(2f))
                        drawRect(Color(0xFFEF4444), topLeft = houseA, size = houseSize, style = Stroke(3f))
                        drawRect(Color(0xFF22C55E), topLeft = houseB, size = houseSize, style = Stroke(3f))
                    }
                }
            }
            DemoRow {
                listOf("a", "b", "diff").forEach { option ->
                    JRadioButton(option, mode == option, { if (it) mode = option })
                }
            }
            HintText("The two generated scenes differ in the sun and house; diff outlines the changed regions.")
        }
        OutputBox("Showing: ${if (mode == "diff") "differences" else "$mode image"}")
    }
}

@Composable
fun ComponentListTip() {
    var nextId by remember { mutableIntStateOf(4) }
    var items by remember {
        mutableStateOf(
            listOf(
                G4ListItem(0, 0, "aaaaaaaaaaaaaaaaaaaaaa"),
                G4ListItem(1, 1, "JButton"),
                G4ListItem(2, 2, "JCheckBox"),
                G4ListItem(3, 0, "JLabel"),
            ),
        )
    }
    var checks by remember { mutableStateOf(mapOf<Int, Boolean>()) }
    var lastAction by remember { mutableStateOf("Add a component from the tool bar.") }
    val scroll = rememberScrollState()
    fun add(kind: Int, text: String) {
        items = items + G4ListItem(nextId, kind, text)
        nextId += 1
        lastAction = "Added $text"
    }
    LaunchedEffect(items.size) {
        scroll.animateScrollTo(scroll.maxValue)
    }
    ScrollableExample {
        DemoSection("Component list") {
            JToolBar {
                JButton("add JLabel", { add(0, "JLabel ${items.size}") })
                JSeparator()
                JButton("add JButton", { add(1, "JButton ${items.size}") })
                JSeparator()
                JButton("add JCheckBox", { add(2, "JCheckBox ${items.size}") })
            }
            JScrollPane(
                modifier = Modifier.fillMaxWidth().height(180.dp),
                verticalScrollState = scroll,
                border = cn.enaium.swing.SwingBorder.Line(LocalSwingLookAndFeel.current.colors.error),
            ) {
                Column(Modifier.fillMaxWidth().padding(8.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    items.forEach { item ->
                        when (item.kind) {
                            0 -> JLabel(item.text)
                            1 -> JButton(item.text, { lastAction = "Clicked ${item.text}" })
                            else -> JCheckBox(
                                item.text,
                                checks[item.id] ?: false,
                                {
                                    checks = checks + (item.id to it)
                                    lastAction = "${item.text}: $it"
                                },
                            )
                        }
                    }
                }
            }
            HintText("New components are appended to the box and the scroll pane follows the bottom.")
        }
        OutputBox(lastAction)
    }
}

@Composable
fun ComponentSizeVariantTip() {
    var variant by remember { mutableIntStateOf(1) }
    var previewChecked by remember { mutableStateOf(true) }
    var buttonClicks by remember { mutableIntStateOf(0) }
    val names = listOf("small", "regular", "large")
    val scale = 0.8f + variant * 0.2f
    val fontSize = (11 + variant * 3).sp
    ScrollableExample {
        DemoSection("Component size variant") {
            LabeledRow("JComponent.sizeVariant:") {
                JSlider(variant, { variant = it }, min = 0, max = 2, paintTicks = true, paintLabels = true, majorTickSpacing = 1, labelTable = mapOf(0 to "small", 1 to "regular", 2 to "large"), modifier = Modifier.width(240.dp))
                JLabel(names[variant])
            }
            Row(
                Modifier.fillMaxWidth().padding(vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(14.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                JLabel("JLabel", fontSize = fontSize)
                Box(Modifier.scale(scale)) { JButton("JButton", { buttonClicks += 1 }) }
                Box(Modifier.scale(scale)) {
                    JCheckBox("JCheckBox", previewChecked, { previewChecked = it })
                }
            }
            JTable(
                columns = listOf(JTableColumn("String"), JTableColumn("Integer"), JTableColumn("Boolean")),
                rows = listOf(
                    listOf("aaa", "12", "true"),
                    listOf("bbb", "5", "false"),
                    listOf("CCC", "92", "true"),
                    listOf("DDD", "0", "false"),
                ),
                alternatingRows = true,
                modifier = Modifier.fillMaxWidth(),
            )
            HintText("Changing the variant scales the preview and the label font; the table keeps its normal geometry.")
        }
        OutputBox("sizeVariant = ${names[variant]}\nCheckBox: $previewChecked\nButton clicks: $buttonClicks")
    }
}

@Composable
fun ComponentZOrderTip() {
    val tree = remember {
        JTreeNode(
            "root",
            listOf(JTreeNode("node 1"), JTreeNode("node 2", listOf(JTreeNode("leaf")))),
        )
    }
    val order = remember { mutableStateOf(listOf(0, 1, 2)) }
    val names = listOf("JTable", "JTree", "JTextArea")
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("Component z-order") {
            Row(Modifier.fillMaxWidth().height(180.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                order.value.forEach { index ->
                    Column(
                        Modifier
                            .weight(1f)
                            .fillMaxSize()
                            .border(1.dp, look.colors.border),
                    ) {
                        JLabel(names[index], Modifier.padding(horizontal = 4.dp, vertical = 2.dp), color = look.colors.tableHeaderForeground)
                        Box(Modifier.weight(1f)) {
                            when (index) {
                                0 -> JScrollPane(Modifier.fillMaxSize()) {
                                    JTable(
                                        columns = listOf(JTableColumn("A"), JTableColumn("B")),
                                        rows = listOf(listOf("1", "a"), listOf("2", "b"), listOf("3", "c")),
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                }
                                1 -> JScrollPane(Modifier.fillMaxSize()) {
                                    JTree(tree, Modifier.fillMaxWidth())
                                }
                                else -> JScrollPane(Modifier.fillMaxSize()) {
                                    JTextArea("JTextArea", {}, editable = false, rows = 6, modifier = Modifier.fillMaxWidth())
                                }
                            }
                        }
                    }
                }
            }
            DemoRow {
                JButton("rotate", {
                    order.value = listOf(order.value.last()) + order.value.dropLast(1)
                })
            }
            HintText("Rotating moves the last child to index 0, which also changes layout order in GridBag/flow containers.")
        }
        OutputBox("Order: ${order.value.joinToString(" -> ") { names[it] }}")
    }
}

@Composable
fun CompositionEnabledTip() {
    var rows by remember {
        mutableStateOf(
            listOf(
                listOf("", "", ""),
                listOf("", "", ""),
                listOf("", "", ""),
                listOf("", "", ""),
            ),
        )
    }
    var selectedRow by remember { mutableStateOf<Int?>(0) }
    var draft by remember { mutableStateOf(TextFieldValue("")) }
    var compositionEnabled by remember { mutableStateOf(true) }
    var composing by remember { mutableStateOf(false) }
    var log by remember { mutableStateOf("Type in the draft field, then press Enter.") }
    fun commit() {
        val row = selectedRow ?: 0
        rows = rows.mapIndexed { index, cells ->
            if (index == row) cells.toMutableList().also { it[0] = draft.text } else cells
        }
        log = "Committed \"${draft.text}\" to row $row"
        draft = TextFieldValue("")
        composing = false
    }
    ScrollableExample {
        DemoSection("Composition enabled") {
            JCheckBox("Composition enabled", compositionEnabled, { compositionEnabled = it })
            JCheckBox("IME composing", composing, { composing = it })
            JTable(
                columns = listOf(JTableColumn("A"), JTableColumn("B"), JTableColumn("C")),
                rows = rows,
                selectedRow = selectedRow,
                onSelectedRowChange = { selectedRow = it },
                editableCells = true,
                onCellEdit = { row, column, value ->
                    rows = rows.mapIndexed { index, cells ->
                        if (index == row) cells.toMutableList().also { it[column] = value } else cells
                    }
                    log = "Cell $row/$column -> $value"
                },
                modifier = Modifier.fillMaxWidth(),
            )
            TipTextField(
                value = draft,
                onValueChange = { draft = it },
                onKeyEvent = { event ->
                    if (event.type == KeyEventType.KeyDown && event.key == Key.Enter) {
                        if (compositionEnabled) {
                            commit()
                        } else {
                            log = "Enter cancelled the composition instead of committing"
                            composing = false
                        }
                        true
                    } else {
                        false
                    }
                },
            )
            HintText("With composition enabled, Enter commits the IME draft into the selected cell; disabling it cancels instead.")
        }
        OutputBox(log)
    }
}

@Composable
fun CompoundButtonTip() {
    val regionNames = listOf("Center", "North", "East", "South", "West")
    var counts by remember { mutableStateOf(regionNames.associateWith { 0 }) }
    var selected by remember { mutableStateOf<String?>(null) }
    val look = LocalSwingLookAndFeel.current
    val baseColors = mapOf(
        "North" to Color(0xFFEF4444),
        "East" to Color(0xFF22C55E),
        "South" to Color(0xFF3B82F6),
        "West" to Color(0xFFF59E0B),
        "Center" to look.colors.buttonBackground,
    )
    ScrollableExample {
        DemoSection("Compound button") {
            Canvas(
                Modifier
                    .size(190.dp)
                    .pointerInput(Unit) {
                        detectTapGestures { position ->
                            val cx = size.width / 2f
                            val cy = size.height / 2f
                            val dx = position.x - cx
                            val dy = position.y - cy
                            val radius = min(size.width, size.height) * 0.26f
                            val name = if (hypot(dx, dy) <= radius) {
                                "Center"
                            } else {
                                val angle = ((atan2(dy, dx) * 180f / PI).toFloat() + 360f) % 360f
                                when {
                                    angle < 45f || angle >= 315f -> "East"
                                    angle < 135f -> "South"
                                    angle < 225f -> "West"
                                    else -> "North"
                                }
                            }
                            selected = name
                            counts = counts + (name to (counts[name] ?: 0) + 1)
                        }
                    },
            ) {
                val side = min(size.width, size.height)
                val arcs = listOf(
                    "East" to -45f,
                    "South" to 45f,
                    "West" to 135f,
                    "North" to 225f,
                )
                arcs.forEach { (name, start) ->
                    val base = baseColors.getValue(name)
                    drawArc(
                        color = if (selected == name) base.copy(alpha = 0.65f) else base,
                        startAngle = start,
                        sweepAngle = 90f,
                        useCenter = true,
                        topLeft = Offset.Zero,
                        size = Size(size.width, size.height),
                    )
                }
                drawCircle(
                    color = if (selected == "Center") look.colors.selectionBackground else baseColors.getValue("Center"),
                    radius = side * 0.26f,
                    center = Offset(size.width / 2f, size.height / 2f),
                )
                drawCircle(
                    color = look.colors.border,
                    radius = side * 0.26f,
                    center = Offset(size.width / 2f, size.height / 2f),
                    style = Stroke(1.5f),
                )
            }
            HintText("Click a wedge or the centre; every region is a separate hit-tested button sharing one shape.")
        }
        OutputBox("Last: ${selected ?: "(none)"}\nClicks: ${counts.entries.joinToString { "${it.key}=${it.value}" }}")
    }
}

@Composable
fun ComputeTitleWidthTip() {
    var frames by remember { mutableStateOf(listOf("looooooooooooong title #1", "#0")) }
    var active by remember { mutableIntStateOf(0) }
    var computed by remember { mutableStateOf(true) }
    var nextIndex by remember { mutableIntStateOf(2) }
    val look = LocalSwingLookAndFeel.current
    fun iconWidth(title: String): Dp = if (computed) (title.length * 7 + 22).dp else 90.dp
    ScrollableExample {
        DemoSection("Compute title width") {
            JCheckBox("Compute icon width from title", computed, { computed = it })
            Box(Modifier.fillMaxWidth().height(200.dp)) {
                JDesktopPane(Modifier.fillMaxSize()) {
                    frames.forEachIndexed { index, title ->
                        key(title) {
                            JInternalFrame(
                                title = title,
                                modifier = Modifier.offset(x = (8 + index * 22).dp, y = (8 + index * 30).dp),
                                selected = index == active,
                                onSelected = { active = index },
                                onClose = {
                                    frames = frames.filterIndexed { i, _ -> i != index }
                                    active = if (index < active) active - 1 else active.coerceAtMost(frames.lastIndex.coerceAtLeast(0))
                                },
                            ) {
                                Column(Modifier.padding(8.dp)) {
                                    JLabel("Internal frame ${index + 1}")
                                    JLabel("Desktop icon width: ${iconWidth(title)}")
                                }
                            }
                        }
                    }
                }
            }
            DemoRow {
                JButton("add", {
                    frames = frames + "frame #${nextIndex++}"
                    active = frames.size - 1
                })
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                frames.forEachIndexed { index, title ->
                    Box(
                        Modifier
                            .width(iconWidth(title))
                            .height(22.dp)
                            .background(if (index == active) look.colors.selectionBackground else look.colors.panelBackground)
                            .border(1.dp, look.colors.border)
                            .clickable { active = index }
                            .padding(horizontal = 3.dp),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        JLabel(
                            title,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            color = if (index == active) look.colors.selectionForeground else look.colors.foreground,
                            fontSize = 10.sp,
                        )
                    }
                }
            }
            HintText("The desktop icon row uses the same width computation as the custom DesktopManager.")
        }
        OutputBox("Active: ${frames.getOrNull(active) ?: "(none)"}\nIcon widths: ${frames.joinToString { "${iconWidth(it)}" }}")
    }
}

@Composable
fun ConstrainedProportionsTip() {
    var width by remember { mutableIntStateOf(320) }
    var height by remember { mutableIntStateOf(213) }
    var lockAspect by remember { mutableStateOf(true) }
    var dynamicLayout by remember { mutableStateOf(true) }
    val effectiveHeight = if (lockAspect) width * 2 / 3 else height
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("Constrained proportions") {
            JCheckBox("Fixed aspect ratio 3:2", lockAspect, { lockAspect = it })
            JCheckBox("Dynamic layout", dynamicLayout, { dynamicLayout = it })
            LabeledRow("Width:") {
                JSlider(width, { width = it }, min = 200, max = 520, modifier = Modifier.width(220.dp))
                JLabel("${width}px")
            }
            if (!lockAspect) {
                LabeledRow("Height:") {
                    JSlider(height, { height = it }, min = 120, max = 400, modifier = Modifier.width(220.dp))
                    JLabel("${height}px")
                }
            }
            Canvas(Modifier.fillMaxWidth().height(170.dp).background(look.colors.panelBackground)) {
                val scale = min(size.width * 0.82f / width, size.height * 0.82f / effectiveHeight)
                val drawWidth = width * scale
                val drawHeight = effectiveHeight * scale
                val topLeft = Offset((size.width - drawWidth) / 2f, (size.height - drawHeight) / 2f)
                drawRect(look.colors.fieldBackground, topLeft, Size(drawWidth, drawHeight))
                drawRect(look.colors.accent, topLeft, Size(drawWidth, drawHeight), style = Stroke(2f))
                drawLine(
                    look.colors.controlDarkShadow,
                    Offset(topLeft.x, topLeft.y),
                    Offset(topLeft.x + drawWidth, topLeft.y + drawHeight),
                    1f,
                )
            }
            DemoRow {
                JButton("Reset window size", {
                    width = 320
                    height = 213
                })
                JLabel("${width} x ${effectiveHeight}", color = look.colors.disabledForeground)
            }
            HintText("With the ratio locked, changing the width recomputes the height while keeping the 3:2 window shape.")
        }
        OutputBox("Window: ${width}x${effectiveHeight}\nAspect locked: $lockAspect\nDynamic layout: $dynamicLayout")
    }
}

@Composable
fun ConsumeEventOnCloseTip() {
    var open by remember { mutableStateOf(false) }
    var consume by remember { mutableStateOf(true) }
    var beeps by remember { mutableIntStateOf(0) }
    var log by remember { mutableStateOf("No popup action yet.") }
    fun closeWith(action: String) {
        open = false
        if (consume) {
            log = "$action: closing event consumed"
        } else {
            beeps += 1
            log = "$action: closing event not consumed, beep #$beeps"
        }
    }
    val entries = listOf(
        JMenuItemModel.Action("000", { closeWith("000") }),
        JMenuItemModel.Action("11111", { closeWith("11111") }),
        JMenuItemModel.Action("2222222", { closeWith("2222222") }),
        JMenuItemModel.Separator,
        JMenuItemModel.Action("33333333333333", { closeWith("33333333333333") }),
    )
    ScrollableExample {
        DemoSection("PopupMenu.consumeEventOnClose") {
            JCheckBox("Consume event on close", consume, { consume = it })
            Box {
                JButton("Popup", { open = !open })
                JPopupMenu(
                    entries = entries,
                    visible = open,
                    onDismissRequest = {
                        open = false
                        if (!consume) {
                            beeps += 1
                            log = "Dismissed outside: event passed through, beep #$beeps"
                        } else {
                            log = "Dismissed outside: event consumed"
                        }
                    },
                    offset = IntOffset(0, 30),
                    minWidth = 150.dp,
                )
            }
            DemoRow {
                JButton("Beep", { beeps += 1 })
                JLabel("Beeps: $beeps")
            }
            HintText("With consuming enabled the closing popup event stops at the menu; disabled, it reaches the component below.")
        }
        OutputBox(log)
    }
}

@Composable
fun ContainerOrderFocusTraversalPolicyTip() {
    var focusIndex by remember { mutableIntStateOf(2) }
    var selectedRadio by remember { mutableIntStateOf(2) }
    var checkA by remember { mutableStateOf(true) }
    var checkB by remember { mutableStateOf(false) }
    var fieldA by remember { mutableStateOf("") }
    var fieldB by remember { mutableStateOf("") }
    val look = LocalSwingLookAndFeel.current
    fun borderFor(index: Int) = Modifier.border(
        if (focusIndex == index) 2.dp else 0.dp,
        look.colors.focusColor,
    )
    ScrollableExample {
        DemoSection("Container-order focus policy") {
            JLabel("Radio buttons", fontSize = 11.sp)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                listOf("JRadioButton1", "JRadioButton2", "JRadioButton3").forEachIndexed { index, label ->
                    Box(Modifier.weight(1f).then(borderFor(index)).padding(1.dp)) {
                        JRadioButton(label, selectedRadio == index, { if (it) selectedRadio = index })
                    }
                }
            }
            JLabel("Check boxes", fontSize = 11.sp)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Box(Modifier.weight(1f).then(borderFor(3)).padding(1.dp)) {
                    JCheckBox("JCheckBox1", checkA, { checkA = it })
                }
                Box(Modifier.weight(1f).then(borderFor(4)).padding(1.dp)) {
                    JCheckBox("JCheckBox2", checkB, { checkB = it })
                }
            }
            JLabel("Text fields", fontSize = 11.sp)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Box(Modifier.weight(1f).then(borderFor(5)).padding(1.dp)) {
                    JTextField(fieldA, { fieldA = it }, Modifier.fillMaxWidth())
                }
                Box(Modifier.weight(1f).then(borderFor(6)).padding(1.dp)) {
                    JTextField(fieldB, { fieldB = it }, Modifier.fillMaxWidth())
                }
            }
            DemoRow {
                JButton("Focus next", { focusIndex = (focusIndex + 1) % 7 })
                JButton("Focus selected radio", { focusIndex = selectedRadio })
            }
            HintText("The selected border follows container order; the second button shows the ButtonGroup-aware default component.")
        }
        OutputBox("Focus index: $focusIndex\nRadio: $selectedRadio\nChecks: $checkA, $checkB")
    }
}

@Composable
fun ContinuousMonthlyCalendarTip() {
    var year by remember { mutableIntStateOf(2026) }
    var month by remember { mutableIntStateOf(11) }
    var selectedDay by remember { mutableStateOf<Int?>(29) }
    val monthNames = listOf("January", "February", "March", "April", "May", "June", "July", "August", "September", "October", "November", "December")
    val weekdays = listOf("Mo", "Tu", "We", "Th", "Fr", "Sa", "Su")
    val look = LocalSwingLookAndFeel.current
    fun shiftMonth(delta: Int) {
        var nextMonth = month + delta
        var nextYear = year
        if (nextMonth < 1) {
            nextMonth = 12
            nextYear -= 1
        } else if (nextMonth > 12) {
            nextMonth = 1
            nextYear += 1
        }
        month = nextMonth
        year = nextYear
        selectedDay = null
    }
    val days = g4DaysInMonth(year, month)
    val offset = (g4DayOfWeek(year, month, 1) + 6) % 7
    ScrollableExample {
        DemoSection("${monthNames[month - 1]} $year") {
            DemoRow {
                JButton("<", { shiftMonth(-1) }, minWidth = 44.dp)
                JLabel("${monthNames[month - 1]} $year", Modifier.weight(1f), fontSize = 14.sp)
                JButton(">", { shiftMonth(1) }, minWidth = 44.dp)
            }
            Row(Modifier.fillMaxWidth()) {
                weekdays.forEach { day ->
                    Box(Modifier.weight(1f).padding(vertical = 2.dp), contentAlignment = Alignment.Center) {
                        JLabel(day, fontSize = 10.sp, color = look.colors.disabledForeground)
                    }
                }
            }
            Column(Modifier.fillMaxWidth().border(1.dp, look.colors.tableGrid)) {
                repeat(6) { row ->
                    Row(Modifier.fillMaxWidth()) {
                        repeat(7) { column ->
                            val day = row * 7 + column - offset + 1
                            val valid = day in 1..days
                            val isSelected = valid && selectedDay == day
                            Box(
                                Modifier
                                    .weight(1f)
                                    .height(30.dp)
                                    .background(
                                        when {
                                            isSelected -> look.colors.selectionBackground
                                            row % 2 == 1 -> look.colors.alternateRowBackground
                                            else -> look.colors.fieldBackground
                                        },
                                    )
                                    .then(if (valid) Modifier.clickable { selectedDay = day } else Modifier)
                                    .border(0.5.dp, look.colors.tableGrid),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (valid) {
                                    JLabel(
                                        day.toString(),
                                        color = if (isSelected) look.colors.selectionForeground else look.colors.fieldForeground,
                                    )
                                }
                            }
                        }
                    }
                }
            }
            DemoRow {
                JButton("Today", {
                    year = 2026
                    month = 11
                    selectedDay = 29
                })
                JLabel("Click a day; < > pages continuously through months.", fontSize = 11.sp)
            }
            HintText("The grid keeps a stable 6x7 shape, so paging months behaves like the continuous scrolling calendar.")
        }
        OutputBox(
            "Selected: ${
                selectedDay?.let {
                    "$year-${month.toString().padStart(2, '0')}-${it.toString().padStart(2, '0')}"
                } ?: "(none)"
            }",
        )
    }
}

@Composable
fun ContinuouslySelectWordsTip() {
    val text = "The quick brown fox jumps over the lazy dog.\n" +
        "The quick brown fox jumps over the lazy dog.\n" +
        "The quick brown fox jumps over the lazy dog."
    ScrollableExample {
        DemoSection("Continuously select words") {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    JLabel("default", fontSize = 11.sp)
                    JTextArea(text, {}, editable = false, rows = 5, modifier = Modifier.fillMaxWidth())
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    JLabel("word-aware", fontSize = 11.sp)
                    G4ContinuousWordText(text, Modifier.fillMaxWidth())
                }
            }
            HintText("Press and drag over the right panel: whole words under the drag stay selected, even across lines.")
        }
        OutputBox("The right panel expands the drag selection to complete word boundaries.")
    }
}

@Suppress("DEPRECATION")
@Composable
fun CopyOnSelectTip() {
    val clipboard = LocalClipboardManager.current
    var value by remember { mutableStateOf(TextFieldValue("012345 67890 123456789")) }
    var autoCopy by remember { mutableStateOf(true) }
    var log by remember { mutableStateOf("Select text to copy it.") }
    val look = LocalSwingLookAndFeel.current
    fun copySelection(next: TextFieldValue) {
        val start = minOf(next.selection.start, next.selection.end).coerceIn(0, next.text.length)
        val end = maxOf(next.selection.start, next.selection.end).coerceIn(0, next.text.length)
        if (end > start) {
            val selected = next.text.substring(start, end)
            clipboard.setText(AnnotatedString(selected))
            log = "Copied \"$selected\" (${end - start} chars)"
        }
    }
    ScrollableExample {
        DemoSection("Copy on select") {
            JCheckBox("Copy selection automatically", autoCopy, { autoCopy = it })
            Box(
                Modifier
                    .fillMaxWidth()
                    .background(look.colors.fieldBackground)
                    .border(1.dp, look.colors.fieldBorder)
                    .padding(8.dp),
            ) {
                BasicTextField(
                    value = value,
                    onValueChange = {
                        value = it
                        if (autoCopy) copySelection(it)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    textStyle = TextStyle(
                        color = look.colors.fieldForeground,
                        fontSize = look.metrics.fontSize,
                        fontFamily = look.metrics.fontFamily,
                    ),
                    cursorBrush = SolidColor(look.colors.fieldForeground),
                )
            }
            DemoRow {
                JButton("Copy current selection", { copySelection(value) })
                JButton("Select all", {
                    value = value.copy(selection = androidx.compose.ui.text.TextRange(0, value.text.length))
                    if (autoCopy) copySelection(value)
                })
            }
            HintText("Whenever the selection becomes non-empty the selected text is written to the real clipboard.")
        }
        OutputBox(log)
    }
}
