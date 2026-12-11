package cn.enaium.swing.tips.examples

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cn.enaium.swing.SwingOrientation
import cn.enaium.swing.SwingScrollBarPolicy
import cn.enaium.swing.components.JButton
import cn.enaium.swing.components.JCheckBox
import cn.enaium.swing.components.JColorChooserDialog
import cn.enaium.swing.components.JComboBox
import cn.enaium.swing.components.JLabel
import cn.enaium.swing.components.JList
import cn.enaium.swing.components.JMenuItemModel
import cn.enaium.swing.components.JPopupMenu
import cn.enaium.swing.components.JRadioButton
import cn.enaium.swing.components.JScrollBar
import cn.enaium.swing.components.JScrollPane
import cn.enaium.swing.components.JSlider
import cn.enaium.swing.components.JTab
import cn.enaium.swing.components.JTabbedPane
import cn.enaium.swing.components.JTable
import cn.enaium.swing.components.JTableColumn
import cn.enaium.swing.components.JTextArea
import cn.enaium.swing.components.JTextField
import cn.enaium.swing.components.JToolTip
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
import cn.enaium.swing.tips.gallery.toHexRgb
import kotlin.math.roundToInt
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import cn.enaium.swing.components.JColorChooser

// ---------------------------------------------------------------------------
// Shared helpers for this group
// ---------------------------------------------------------------------------

private val g18Palette = listOf(
    "red" to Color(0xFFD32F2F),
    "green" to Color(0xFF2E7D32),
    "blue" to Color(0xFF1565C0),
    "cyan" to Color(0xFF00838F),
    "darkGray" to Color(0xFF37474F),
    "gray" to Color(0xFF757575),
    "lightGray" to Color(0xFFB0BEC5),
    "magenta" to Color(0xFFAD1457),
    "orange" to Color(0xFFEF6C00),
    "pink" to Color(0xFFD81B60),
    "yellow" to Color(0xFFF9A825),
    "black" to Color(0xFF000000),
    "white" to Color(0xFFFFFFFF),
)

private val g18SampleLines: List<String> =
    (1..60).map { "line $it — Creating a GUI with JFC/Swing and Swing components." }

private data class G18FontStyle(val name: String, val family: FontFamily, val size: TextUnit)

private val g18FontStyles = listOf(
    G18FontStyle("SansSerif 11", FontFamily.SansSerif, 11.sp),
    G18FontStyle("SansSerif 12", FontFamily.SansSerif, 12.sp),
    G18FontStyle("SansSerif 14", FontFamily.SansSerif, 14.sp),
    G18FontStyle("SansSerif 16", FontFamily.SansSerif, 16.sp),
    G18FontStyle("Serif 11", FontFamily.Serif, 11.sp),
    G18FontStyle("Serif 12", FontFamily.Serif, 12.sp),
    G18FontStyle("Serif 14", FontFamily.Serif, 14.sp),
    G18FontStyle("Serif 16", FontFamily.Serif, 16.sp),
    G18FontStyle("Monospace 11", FontFamily.Monospace, 11.sp),
    G18FontStyle("Monospace 12", FontFamily.Monospace, 12.sp),
    G18FontStyle("Monospace 14", FontFamily.Monospace, 14.sp),
    G18FontStyle("Monospace 16", FontFamily.Monospace, 16.sp),
    G18FontStyle("Cursive 12", FontFamily.Cursive, 12.sp),
    G18FontStyle("Cursive 14", FontFamily.Cursive, 14.sp),
    G18FontStyle("Cursive 16", FontFamily.Cursive, 16.sp),
    G18FontStyle("SansSerif 18", FontFamily.SansSerif, 18.sp),
)

private fun g18HighlightedLine(line: String, query: String, on: Boolean) = buildAnnotatedString {
    if (!on || query.isEmpty()) {
        append(line)
        return@buildAnnotatedString
    }
    var start = 0
    while (true) {
        val index = line.indexOf(query, start, ignoreCase = true)
        if (index < 0) {
            append(line.substring(start))
            break
        }
        append(line.substring(start, index))
        withStyle(SpanStyle(background = Color(0xFFFFEB3B), color = Color.Black)) {
            append(line.substring(index, index + query.length))
        }
        start = index + query.length
    }
}

private fun g18Truncate(text: String, max: Int): String =
    if (text.length <= max) text else text.take(max - 3) + "..."

private fun g18Flatten(node: JTreeNode, out: MutableList<JTreeNode>): List<JTreeNode> {
    out.add(node)
    node.children.forEach { g18Flatten(it, out) }
    return out
}

@Composable
private fun G18BarArrow(label: String, up: Boolean, value: Int, onChange: (Int) -> Unit) {
    val look = LocalSwingLookAndFeel.current
    Box(
        modifier = Modifier
            .size(22.dp)
            .background(look.colors.buttonBackground)
            .border(1.dp, look.colors.buttonBorder)
            .clickable { onChange((value + if (up) -5 else 5).coerceIn(0, 100)) },
        contentAlignment = Alignment.Center,
    ) {
        JLabel(label, fontSize = 8.sp, fontWeight = null)
    }
}

@Composable
private fun G18BarTrack(value: Int, modifier: Modifier) {
    val look = LocalSwingLookAndFeel.current
    Canvas(modifier) {
        drawRect(look.colors.scrollbarTrack)
        val thumbHeight = size.height * 0.26f
        val y = (size.height - thumbHeight) * (value / 100f)
        drawRect(
            color = look.colors.scrollbarThumb,
            topLeft = Offset(3f, y),
            size = Size(size.width - 6f, thumbHeight),
        )
        drawRect(
            color = look.colors.border,
            topLeft = Offset(3f, y),
            size = Size(size.width - 6f, thumbHeight),
            style = Stroke(1f),
        )
    }
}

@Composable
private fun G18BarPreview(mode: Int, value: Int, onChange: (Int) -> Unit) {
    val look = LocalSwingLookAndFeel.current
    Column(
        modifier = Modifier
            .width(26.dp)
            .height(180.dp)
            .background(look.colors.scrollbarTrack),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        when (mode) {
            0 -> {
                G18BarArrow("▲", true, value, onChange)
                G18BarTrack(value, Modifier.weight(1f).fillMaxWidth())
                G18BarArrow("▼", false, value, onChange)
            }

            1 -> {
                G18BarTrack(value, Modifier.weight(1f).fillMaxWidth())
                G18BarArrow("▲", true, value, onChange)
                G18BarArrow("▼", false, value, onChange)
            }

            else -> {
                G18BarArrow("▲", true, value, onChange)
                G18BarArrow("▼", false, value, onChange)
                G18BarTrack(value, Modifier.weight(1f).fillMaxWidth())
            }
        }
    }
}

@Composable
private fun G18ScrollList(
    title: String,
    state: androidx.compose.foundation.ScrollState,
    modifier: Modifier = Modifier,
) {
    val look = LocalSwingLookAndFeel.current
    Column(modifier) {
        JLabel(title, Modifier.padding(bottom = 4.dp), fontSize = 11.sp)
        JScrollPane(
            modifier = Modifier.fillMaxWidth().height(170.dp),
            verticalScrollState = state,
            border = null,
        ) {
            Column(Modifier.background(look.colors.fieldBackground).padding(4.dp)) {
                (1..200).forEach { JLabel("item $it") }
            }
        }
    }
}

@Composable
private fun G18TabStrip(
    titles: List<String>,
    selected: Int,
    onSelect: (Int) -> Unit,
) {
    val look = LocalSwingLookAndFeel.current
    Row(
        modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
    ) {
        titles.forEachIndexed { index, title ->
            val active = index == selected
            Box(
                modifier = Modifier
                    .height(28.dp)
                    .background(
                        if (active) look.colors.tabSelectedBackground else look.colors.tabBackground,
                    )
                    .border(1.dp, look.colors.tabBorder)
                    .clickable { onSelect(index) }
                    .padding(horizontal = 8.dp),
                contentAlignment = Alignment.Center,
            ) {
                JLabel(
                    title,
                    fontSize = 10.sp,
                    fontWeight = null,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

// ---------------------------------------------------------------------------
// RowSorterPopupMenu
// ---------------------------------------------------------------------------

@Composable
fun RowSorterPopupMenuTip() {
    val rows = remember {
        listOf(
            listOf("aaa", "12", "true"),
            listOf("bbb", "5", "false"),
            listOf("CCC", "92", "true"),
            listOf("DDD", "0", "false"),
        )
    }
    var column by remember { mutableIntStateOf(1) }
    var ascending by remember { mutableStateOf(false) }
    var unsorted by remember { mutableStateOf(false) }
    var openColumn by remember { mutableStateOf<Int?>(null) }
    val sorted = remember(column, ascending, unsorted) {
        if (unsorted) {
            rows
        } else {
            val ordered = rows.sortedBy { row ->
                if (column == 1) row[1].padStart(4, '0') else row[column]
            }
            if (ascending) ordered else ordered.reversed()
        }
    }
    val headers = listOf("String", "Integer", "Boolean")
    ScrollableExample {
        DemoSection("Header popup sorting") {
            Box(Modifier.fillMaxWidth()) {
                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    headers.forEachIndexed { index, title ->
                        val marker = if (!unsorted && column == index) {
                            if (ascending) " ▲" else " ▼"
                        } else {
                            ""
                        }
                        JButton(
                            title + marker,
                            { openColumn = index },
                            Modifier.weight(1f),
                            minWidth = 0.dp,
                        )
                    }
                }
                val entries = listOf(
                    JMenuItemModel.Action("Sort ascending", {
                        openColumn?.let {
                            column = it
                            ascending = true
                            unsorted = false
                        }
                        openColumn = null
                    }),
                    JMenuItemModel.Action("Sort descending", {
                        openColumn?.let {
                            column = it
                            ascending = false
                            unsorted = false
                        }
                        openColumn = null
                    }),
                    JMenuItemModel.Action("Unsorted", {
                        unsorted = true
                        openColumn = null
                    }),
                )
                JPopupMenu(
                    entries = entries,
                    visible = openColumn != null,
                    onDismissRequest = { openColumn = null },
                    modifier = Modifier.align(Alignment.TopStart),
                    minWidth = 140.dp,
                )
            }
            JTable(
                columns = listOf(
                    JTableColumn("String", width = 90.dp),
                    JTableColumn("Integer", width = 80.dp),
                    JTableColumn("Boolean"),
                ),
                rows = sorted,
            )
            HintText("Header clicks are disabled; sorting is chosen from the header popup.")
        }
        OutputBox(
            if (unsorted) "Sort: unsorted" else
                "Sort: ${headers[column]} ${if (ascending) "ASCENDING" else "DESCENDING"}",
        )
    }
}

// ---------------------------------------------------------------------------
// RowTooltips
// ---------------------------------------------------------------------------

@Composable
fun RowTooltipsTip() {
    val rows = remember {
        listOf(
            listOf("aaa", "12", "true"),
            listOf("bbb", "5", "false"),
            listOf("CCC", "92", "true"),
            listOf("DDD", "0", "false"),
        )
    }
    var selected by remember { mutableStateOf<Int?>(null) }
    ScrollableExample {
        DemoSection("Row tooltips") {
            JTable(
                columns = listOf(
                    JTableColumn("String", width = 90.dp),
                    JTableColumn("Integer", width = 80.dp),
                    JTableColumn("Boolean"),
                ),
                rows = rows,
                selectedRow = selected,
                onSelectedRowChange = { selected = it },
            )
            selected?.let { index ->
                val row = rows[index]
                JToolTip("<html>${row[0]}<br>${row[1]}<br>${row[2]}</html>")
            } ?: JToolTip("Select a row to show its tooltip")
            HintText("The tooltip text is built from every column value of the hovered row.")
        }
        OutputBox(
            selected?.let { "row $it tooltip: ${rows[it].joinToString(", ")}" }
                ?: "no row selected",
        )
    }
}

// ---------------------------------------------------------------------------
// RubberBanding
// ---------------------------------------------------------------------------

@Composable
fun RubberBandingTip() {
    val look = LocalSwingLookAndFeel.current
    var selected by remember { mutableStateOf(setOf<Int>()) }
    var start by remember { mutableStateOf<Offset?>(null) }
    var end by remember { mutableStateOf<Offset?>(null) }
    val cell = 52.dp
    val gap = 6.dp
    ScrollableExample {
        DemoSection("Rubber band selection") {
            BoxWithConstraints(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(250.dp)
                    .clipToBounds()
                    .background(look.colors.fieldBackground)
                    .border(1.dp, look.colors.fieldBorder)
                    .pointerInput(Unit) {
                        detectDragGestures(
                            onDragStart = {
                                start = it
                                end = it
                            },
                            onDrag = { change, _ -> end = change.position },
                            onDragEnd = {
                                val from = start
                                val to = end
                                if (from != null && to != null) {
                                    val cellPx = cell.toPx()
                                    val gapPx = gap.toPx()
                                    val minX = minOf(from.x, to.x)
                                    val maxX = maxOf(from.x, to.x)
                                    val minY = minOf(from.y, to.y)
                                    val maxY = maxOf(from.y, to.y)
                                    selected = g18Palette.indices.filter { index ->
                                        val column = index % 4
                                        val row = index / 4
                                        val x = column * (cellPx + gapPx)
                                        val y = row * (cellPx + gapPx)
                                        x + cellPx >= minX && x <= maxX &&
                                            y + cellPx >= minY && y <= maxY
                                    }.toSet()
                                }
                                start = null
                                end = null
                            },
                            onDragCancel = {
                                start = null
                                end = null
                            },
                        )
                    },
            ) {
                Column(
                    modifier = Modifier.padding(8.dp),
                    verticalArrangement = Arrangement.spacedBy(gap),
                ) {
                    g18Palette.chunked(4).forEachIndexed { row, items ->
                        Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                            items.forEachIndexed { column, entry ->
                                val index = row * 4 + column
                                Box(
                                    Modifier
                                        .size(cell)
                                        .background(entry.second)
                                        .border(
                                            if (index in selected) 3.dp else 1.dp,
                                            if (index in selected) {
                                                look.colors.selectionBackground
                                            } else {
                                                look.colors.border
                                            },
                                        ),
                                )
                            }
                        }
                    }
                }
                val from = start
                val to = end
                if (from != null && to != null) {
                    val rect = Rect(
                        minOf(from.x, to.x),
                        minOf(from.y, to.y),
                        maxOf(from.x, to.x),
                        maxOf(from.y, to.y),
                    )
                    Canvas(Modifier.fillMaxSize()) {
                        drawRect(
                            look.colors.selectionBackground.copy(alpha = 0.16f),
                            topLeft = rect.topLeft,
                            size = rect.size,
                        )
                        drawRect(
                            look.colors.selectionBackground,
                            topLeft = rect.topLeft,
                            size = rect.size,
                            style = Stroke(1.5f),
                        )
                    }
                }
            }
            DemoRow {
                JButton("Clear", { selected = emptySet() })
                JLabel("${selected.size} selected")
            }
            HintText("Drag across the swatches to select them with a rubber band rectangle.")
        }
        OutputBox(
            selected.sorted().joinToString(", ") { g18Palette[it].first }.ifEmpty { "none" },
        )
    }
}

// ---------------------------------------------------------------------------
// RunForTab
// ---------------------------------------------------------------------------

@Composable
fun RunForTabTip() {
    val titles = listOf(
        "111111111111111111111111",
        "2",
        "33333333333333333333333333333",
        "444444444444",
        "55555555555555555",
    )
    val runs = listOf(titles.subList(0, 3), titles.subList(3, 5))
    var selected by remember { mutableIntStateOf(0) }
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("Run for tab") {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                runs.forEachIndexed { runIndex, run ->
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        run.forEach { title ->
                            val index = titles.indexOf(title)
                            val active = index == selected
                            Box(
                                modifier = Modifier
                                    .width(150.dp)
                                    .height(30.dp)
                                    .background(
                                        if (active) look.colors.tabSelectedBackground
                                        else look.colors.tabBackground,
                                    )
                                    .border(1.dp, look.colors.tabBorder)
                                    .clickable { selected = index }
                                    .padding(horizontal = 4.dp),
                                contentAlignment = Alignment.CenterStart,
                            ) {
                                JLabel(
                                    g18Truncate(title, 18),
                                    fontSize = 10.sp,
                                    fontWeight = null,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                    HintText("Run ${runIndex + 1}")
                }
            }
            HintText("Tabs wrap into runs; the hint reports the run of the selected tab.")
        }
        OutputBox("${g18Truncate(titles[selected], 28)}: Run: ${if (selected < 3) 1 else 2}")
    }
}

// ---------------------------------------------------------------------------
// SameSizeButtons
// ---------------------------------------------------------------------------

@Composable
fun SameSizeButtonsTip() {
    var sameSize by remember { mutableStateOf(true) }
    var showBorder by remember { mutableStateOf(false) }
    var choice by remember { mutableStateOf("none") }
    ScrollableExample {
        DemoSection("OptionPane button area") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(6.dp)
                    .then(if (showBorder) Modifier.border(4.dp, Color.Red) else Modifier),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                listOf("Yes", "No", "Cancel").forEach { text ->
                    Box(Modifier.width(if (sameSize) 96.dp else 72.dp)) {
                        JButton(text, { choice = text }, Modifier.fillMaxWidth())
                    }
                }
            }
            DemoRow {
                JCheckBox("OptionPane.sameSizeButtons", sameSize, { sameSize = it })
                JCheckBox("OptionPane.buttonAreaBorder", showBorder, { showBorder = it })
            }
            HintText("Same-size buttons share one width; the border option outlines the button area.")
        }
        OutputBox("Last choice: $choice")
    }
}

// ---------------------------------------------------------------------------
// SaveRestoreRecentSwatch
// ---------------------------------------------------------------------------

@Composable
fun SaveRestoreRecentSwatchTip() {
    var recent by remember {
        mutableStateOf(listOf(Color.Red, Color.Green, Color.Blue))
    }
    var current by remember { mutableStateOf(Color.White) }
    var visible by remember { mutableStateOf(false) }
    ScrollableExample {
        DemoSection("Recent swatches") {
            DemoRow {
                ColorSwatch(current, Modifier.size(36.dp))
                JLabel(current.toHexRgb())
            }
            DemoRow {
                recent.forEach { color ->
                    Box(
                        Modifier
                            .size(24.dp)
                            .background(color)
                            .border(1.dp, LocalSwingLookAndFeel.current.colors.border)
                            .clickable { current = color },
                    )
                }
            }
            DemoRow {
                JButton("Open JColorChooser", { visible = true })
                JButton("Reset recents", {
                    recent = listOf(Color.Red, Color.Green, Color.Blue)
                })
            }
            HintText("Picked colors are saved into the recent swatches and restored on reopen.")
        }
        OutputBox("Recent swatches: ${recent.size}")
    }
    JColorChooserDialog(
        visible = visible,
        initialColor = current,
        onDismissRequest = { visible = false },
        onColorSelected = { color ->
            current = color
            recent = (listOf(color) + recent).distinct().take(10)
        },
    )
}

// ---------------------------------------------------------------------------
// ScaledIcon
// ---------------------------------------------------------------------------

@Composable
fun ScaledIconTip() {
    val look = LocalSwingLookAndFeel.current
    var rowHeight by remember { mutableIntStateOf(44) }
    var checked by remember { mutableStateOf(setOf<Int>()) }
    val cell = rowHeight.dp
    ScrollableExample {
        DemoSection("Scaled check icons") {
            LabeledRow("Row height", labelWidth = 90.dp) {
                JSlider(rowHeight, { rowHeight = it }, Modifier.weight(1f), min = 20, max = 72)
                JLabel("${rowHeight}px", Modifier.width(50.dp))
            }
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                (0 until 3).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        (0 until 4).forEach { column ->
                            val index = row * 4 + column
                            Box(
                                modifier = Modifier
                                    .size(70.dp, cell)
                                    .background(look.colors.fieldBackground)
                                    .border(1.dp, look.colors.border)
                                    .clickable {
                                        checked = if (index in checked) {
                                            checked - index
                                        } else {
                                            checked + index
                                        }
                                    },
                                contentAlignment = Alignment.Center,
                            ) {
                                Box(
                                    Modifier
                                        .size(cell * 0.72f)
                                        .background(Color.White)
                                        .border(1.dp, Color(0xFF8A8A8A)),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    if (index in checked) {
                                        Canvas(Modifier.fillMaxSize()) {
                                            val path = Path()
                                            path.moveTo(size.width * 0.15f, size.height * 0.52f)
                                            path.lineTo(size.width * 0.40f, size.height * 0.78f)
                                            path.lineTo(size.width * 0.86f, size.height * 0.20f)
                                            drawPath(
                                                path,
                                                Color(0xFF1B5E20),
                                                style = Stroke(width = size.width * 0.13f),
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            HintText("The checkbox icon grows with the row height, just like a scaled Icon.")
        }
        OutputBox("Checked cells: ${checked.sorted().joinToString(", ").ifEmpty { "none" }}")
    }
}

// ---------------------------------------------------------------------------
// ScreenCapture
// ---------------------------------------------------------------------------

@Composable
fun ScreenCaptureTip() {
    var frame by remember { mutableIntStateOf(0) }
    var frosted by remember { mutableStateOf(true) }
    val accents = listOf(
        Color(0xFF4FC3F7),
        Color(0xFFFFB74D),
        Color(0xFF81C784),
        Color(0xFFBA68C8),
    )
    ScrollableExample {
        DemoSection("Frosted screen capture") {
            Canvas(Modifier.fillMaxWidth().height(200.dp)) {
                drawRect(Color(0xFF24425C))
                repeat(9) { i ->
                    val x = ((i * 137 + frame * 53) % 620).toFloat()
                    val y = ((i * 71 + frame * 31) % 200).toFloat()
                    drawCircle(
                        color = accents[i % accents.size].copy(alpha = 0.75f),
                        radius = 18f + (i % 3) * 10f,
                        center = Offset(x, y),
                    )
                }
                drawRect(
                    Color(0xFFB3E5FC),
                    topLeft = Offset(40f, 42f),
                    size = Size(150f, 70f),
                )
                drawRect(
                    Color(0xFFFFF9C4),
                    topLeft = Offset(220f, 110f),
                    size = Size(120f, 46f),
                )
                if (frosted) {
                    drawRect(Color.White.copy(alpha = 0.45f))
                }
            }
            DemoRow {
                JButton("Refresh capture", { frame++ })
                JCheckBox("Frosted overlay", frosted, { frosted = it })
            }
            HintText("The overlay is a translucent layer above a captured background; refresh shifts it.")
        }
        OutputBox("capture #${frame + 1}, frosted=$frosted")
    }
}

// ---------------------------------------------------------------------------
// ScrollBackToTopButton
// ---------------------------------------------------------------------------

@Composable
fun ScrollBackToTopButtonTip() {
    val state = rememberScrollState()
    val scope = rememberCoroutineScope()
    ScrollableExample {
        DemoSection("Scroll back to top") {
            Box(Modifier.fillMaxWidth().height(230.dp)) {
                JScrollPane(
                    modifier = Modifier.fillMaxSize(),
                    verticalScrollState = state,
                    border = null,
                ) {
                    Column(Modifier.padding(6.dp)) {
                        (1..120).forEach { index ->
                            JLabel("$index. scrollable row")
                            Spacer(Modifier.height(4.dp))
                        }
                    }
                }
                if (state.value > 200) {
                    JButton(
                        "↑ Top",
                        { scope.launch { state.animateScrollTo(0) } },
                        Modifier.align(Alignment.TopEnd).padding(8.dp),
                    )
                }
            }
            HintText("The button is overlaid on the viewport and fades in after scrolling down.")
        }
        OutputBox("scroll = ${state.value} / ${state.maxValue}")
    }
}

// ---------------------------------------------------------------------------
// ScrollBarAsSlider
// ---------------------------------------------------------------------------

@Composable
fun ScrollBarAsSliderTip() {
    var value by remember { mutableIntStateOf(50) }
    ScrollableExample {
        DemoSection("JScrollBar as a slider") {
            LabeledRow("JSlider", labelWidth = 80.dp) {
                JSlider(value, { value = it }, Modifier.weight(1f), min = 0, max = 200)
                JLabel("$value", Modifier.width(50.dp))
            }
            LabeledRow("JScrollBar", labelWidth = 80.dp) {
                JScrollBar(
                    value = value,
                    onValueChange = { value = it },
                    modifier = Modifier.weight(1f),
                    max = 200,
                    orientation = SwingOrientation.Horizontal,
                    extent = 20,
                    unitIncrement = 5,
                    blockIncrement = 20,
                )
            }
            HintText("Changing either control updates the shared value (min 0, max 200, extent 20).")
        }
        OutputBox("value = $value")
    }
}

// ---------------------------------------------------------------------------
// ScrollBarButtonLayout
// ---------------------------------------------------------------------------

@Composable
fun ScrollBarButtonLayoutTip() {
    var first by remember { mutableIntStateOf(40) }
    var second by remember { mutableIntStateOf(40) }
    var third by remember { mutableIntStateOf(40) }
    ScrollableExample {
        DemoSection("Scroll bar button layout") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(24.dp),
            ) {
                Column(
                    modifier = Modifier.width(110.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    G18BarPreview(0, first) { first = it }
                    JLabel("Default", fontSize = 10.sp, fontWeight = null, maxLines = 1)
                }
                Column(
                    modifier = Modifier.width(110.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    G18BarPreview(1, second) { second = it }
                    JLabel("Buttons at bottom", fontSize = 10.sp, fontWeight = null, maxLines = 1)
                }
                Column(
                    modifier = Modifier.width(110.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    G18BarPreview(2, third) { third = it }
                    JLabel("Buttons at top", fontSize = 10.sp, fontWeight = null, maxLines = 1)
                }
            }
            HintText("Click the arrows to change the value; each layout puts the buttons elsewhere.")
        }
        OutputBox("values = $first / $second / $third")
    }
}

// ---------------------------------------------------------------------------
// ScrollBarOnHover
// ---------------------------------------------------------------------------

@Composable
fun ScrollBarOnHoverTip() {
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    var manual by remember { mutableStateOf(false) }
    ScrollableExample {
        DemoSection("Scroll bar on hover") {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .hoverable(interaction),
            ) {
                JScrollPane(
                    modifier = Modifier.fillMaxSize(),
                    verticalScrollBarPolicy = if (hovered || manual) {
                        SwingScrollBarPolicy.Always
                    } else {
                        SwingScrollBarPolicy.Never
                    },
                    border = null,
                ) {
                    Column(Modifier.padding(6.dp)) {
                        (1..100).forEach { JLabel("$it — 12345") }
                    }
                }
            }
            DemoRow {
                JCheckBox("Always show bar", manual, { manual = it })
                JLabel(if (hovered) "hovering" else "not hovering")
            }
            HintText("Hover the text area to reveal the vertical scroll bar; move away to hide it again.")
        }
        OutputBox("bar policy = ${if (hovered || manual) "ALWAYS" else "NEVER"}")
    }
}

// ---------------------------------------------------------------------------
// ScrollBarSearchHighlighter
// ---------------------------------------------------------------------------

@Composable
fun ScrollBarSearchHighlighterTip() {
    val look = LocalSwingLookAndFeel.current
    var query by remember { mutableStateOf("Swing") }
    var highlighted by remember { mutableStateOf(true) }
    val scroll = rememberScrollState()
    val matchCount = g18SampleLines.sumOf { line ->
        if (query.isEmpty()) 0 else {
            var count = 0
            var start = 0
            while (true) {
                val index = line.indexOf(query, start, ignoreCase = true)
                if (index < 0) break
                count++
                start = index + query.length
            }
            count
        }
    }
    ScrollableExample {
        DemoSection("Search highlights on the scroll bar") {
            DemoRow {
                JTextField(query, { query = it }, Modifier.weight(1f), placeholder = "Search text")
                JButton("highlight", { highlighted = true })
                JButton("clear", { highlighted = false })
            }
            Row(Modifier.fillMaxWidth().height(190.dp)) {
                Box(
                    Modifier
                        .width(14.dp)
                        .fillMaxHeight()
                        .background(look.colors.scrollbarTrack)
                        .border(1.dp, look.colors.border),
                ) {
                    Canvas(Modifier.fillMaxSize()) {
                        if (highlighted && query.isNotEmpty()) {
                            g18SampleLines.forEachIndexed { index, line ->
                                if (line.contains(query, ignoreCase = true)) {
                                    val markHeight = (size.height / g18SampleLines.size)
                                        .coerceAtLeast(3f)
                                    drawRect(
                                        Color(0xFFFFEB3B),
                                        topLeft = Offset(
                                            0f,
                                            size.height * index / g18SampleLines.size,
                                        ),
                                        size = Size(size.width, markHeight),
                                    )
                                }
                            }
                        }
                    }
                }
                Box(
                    Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .background(look.colors.fieldBackground)
                        .verticalScroll(scroll)
                        .padding(6.dp),
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                        g18SampleLines.forEach { line ->
                            BasicText(
                                text = g18HighlightedLine(line, query, highlighted),
                                style = TextStyle(
                                    color = look.colors.fieldForeground,
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.Monospace,
                                ),
                            )
                        }
                    }
                }
            }
            HintText("Yellow marks on the scroll bar mirror the highlighted matches in the text.")
        }
        OutputBox("matches: $matchCount (${if (highlighted) "shown" else "cleared"})")
    }
}

// ---------------------------------------------------------------------------
// ScrollBarTrackHighlightForeground
// ---------------------------------------------------------------------------

@Composable
fun ScrollBarTrackHighlightForegroundTip() {
    val look = LocalSwingLookAndFeel.current
    var custom by remember { mutableStateOf(true) }
    var value by remember { mutableIntStateOf(35) }
    val track = if (custom) Color.Green else look.colors.scrollbarTrack
    val trackForeground = if (custom) Color.White else look.colors.scrollbarTrack
    val highlight = if (custom) Color(0xFFFFC0CB) else look.colors.scrollbarThumb
    val highlightForeground = if (custom) Color.Red else look.colors.scrollbarThumbHover
    ScrollableExample {
        DemoSection("ScrollBar track colors") {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Canvas(Modifier.width(22.dp).height(160.dp)) {
                    drawRect(track)
                    drawRect(
                        trackForeground,
                        topLeft = Offset(4f, 0f),
                        size = Size(2f, size.height),
                    )
                    drawRect(
                        highlight.copy(alpha = 0.55f),
                        topLeft = Offset(0f, size.height * 0.62f),
                        size = Size(size.width, size.height * 0.38f),
                    )
                    val thumbY = (size.height - 34f) * (value / 100f)
                    drawRect(highlightForeground, Offset(2f, thumbY), Size(size.width - 4f, 34f))
                    drawRect(
                        highlight,
                        Offset(2f, thumbY),
                        Size(size.width - 4f, 34f),
                        style = Stroke(2f),
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    listOf(
                        "ScrollBar.track" to track,
                        "ScrollBar.trackForeground" to trackForeground,
                        "ScrollBar.trackHighlight" to highlight,
                        "ScrollBar.trackHighlightForeground" to highlightForeground,
                    ).forEach { (name, color) ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            ColorSwatch(color, Modifier.size(16.dp))
                            JLabel("$name ${color.toHexRgb()}", fontSize = 10.sp, fontWeight = null)
                        }
                    }
                }
            }
            DemoRow {
                JCheckBox("Custom palette", custom, { custom = it })
                JSlider(value, { value = it }, Modifier.weight(1f))
            }
            HintText("The custom keys recolor the track, its foreground line, highlight and thumb.")
        }
        OutputBox("ScrollBar.track = ${track.toHexRgb()}, trackHighlight = ${highlight.toHexRgb()}")
    }
}

// ---------------------------------------------------------------------------
// ScrollBeyondLastLine
// ---------------------------------------------------------------------------

@Composable
fun ScrollBeyondLastLineTip() {
    var editable by remember { mutableStateOf(true) }
    var text by remember {
        mutableStateOf(
            "aaa aaa aaa\nbbb bbb bbb bbb bbb\n\n\n\n\n\n\n\n\n\nccc ccc ccc ccc",
        )
    }
    val state = rememberScrollState()
    ScrollableExample {
        DemoSection("Scroll beyond last line") {
            JScrollPane(
                modifier = Modifier.fillMaxWidth().height(210.dp),
                verticalScrollState = state,
                border = null,
            ) {
                Column(Modifier.padding(4.dp)) {
                    JTextArea(text, { text = it }, rows = 9, editable = editable)
                    if (editable) {
                        Spacer(Modifier.height(140.dp))
                    }
                }
            }
            DemoRow {
                JCheckBox("editable", editable, { editable = it })
                JLabel("extra space = ${if (editable) "140dp" else "none"}")
            }
            HintText("An editable text area adds empty space below the last line so it can scroll up.")
        }
        OutputBox("scroll = ${state.value} / ${state.maxValue}")
    }
}

// ---------------------------------------------------------------------------
// ScrollCellEditorToVisible
// ---------------------------------------------------------------------------

@Composable
fun ScrollCellEditorToVisibleTip() {
    val look = LocalSwingLookAndFeel.current
    val density = LocalDensity.current
    val scroll = rememberScrollState()
    val scope = rememberCoroutineScope()
    var editing by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    var values by remember {
        mutableStateOf(List(20) { row -> List(4) { column -> "r${row + 1}c${column + 1}" } })
    }
    ScrollableExample {
        DemoSection("Scroll cell editor into view") {
            JScrollPane(
                modifier = Modifier.fillMaxWidth().height(210.dp),
                verticalScrollState = scroll,
                border = null,
            ) {
                Column {
                    (0 until 20).forEach { row ->
                        Row(Modifier.height(34.dp)) {
                            (0 until 4).forEach { column ->
                                val active = editing == (row to column)
                                Box(
                                    modifier = Modifier
                                        .width(96.dp)
                                        .fillMaxHeight()
                                        .background(
                                            if (active) look.colors.selectionBackground
                                            else look.colors.fieldBackground,
                                        )
                                        .border(1.dp, look.colors.border)
                                        .clickable {
                                            editing = row to column
                                            val target = with(density) { (row * 34).dp.roundToPx() }
                                            scope.launch {
                                                scroll.animateScrollTo(
                                                    target.coerceAtMost(scroll.maxValue),
                                                )
                                            }
                                        }
                                        .padding(horizontal = 4.dp),
                                    contentAlignment = Alignment.CenterStart,
                                ) {
                                    if (active) {
                                        JTextField(
                                            values[row][column],
                                            { newValue ->
                                                values = values.mapIndexed { rowIndex, cells ->
                                                    if (rowIndex == row) {
                                                        cells.mapIndexed { columnIndex, cell ->
                                                            if (columnIndex == column) newValue else cell
                                                        }
                                                    } else {
                                                        cells
                                                    }
                                                }
                                            },
                                            Modifier.fillMaxWidth(),
                                        )
                                    } else {
                                        JLabel(
                                            values[row][column],
                                            fontSize = 10.sp,
                                            fontWeight = null,
                                            maxLines = 1,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
            HintText("Clicking a cell starts its editor and scrolls the cell into the viewport.")
        }
        OutputBox(
            editing?.let { (row, column) -> "editing ${values[row][column]} at ($row, $column)" }
                ?: "no editor active",
        )
    }
}

// ---------------------------------------------------------------------------
// ScrollIncrement
// ---------------------------------------------------------------------------

@Composable
fun ScrollIncrementTip() {
    val state = rememberScrollState()
    val scope = rememberCoroutineScope()
    var unit by remember { mutableIntStateOf(5) }
    ScrollableExample {
        DemoSection("Scroll unit increment") {
            DemoRow {
                JLabel("Unit Increment:")
                JTextField(
                    "$unit",
                    { newValue -> unit = newValue.toIntOrNull()?.coerceIn(1, 10_000) ?: unit },
                    Modifier.width(70.dp),
                )
                JButton("Unit ↓", {
                    scope.launch {
                        state.scrollTo((state.value + unit).coerceAtMost(state.maxValue))
                    }
                })
                JButton("Block ↓", {
                    scope.launch {
                        state.scrollTo((state.value + unit * 10).coerceAtMost(state.maxValue))
                    }
                })
                JButton("Top", { scope.launch { state.animateScrollTo(0) } })
            }
            JScrollPane(
                modifier = Modifier.fillMaxWidth().height(185.dp),
                verticalScrollState = state,
                verticalScrollBarPolicy = SwingScrollBarPolicy.Always,
            ) {
                Column(Modifier.padding(4.dp)) {
                    (1..100).forEach { JLabel("$it") }
                }
            }
            HintText("The unit increment is applied by the two scroll buttons on the long list.")
        }
        OutputBox("unit = $unit, scroll = ${state.value} / ${state.maxValue}")
    }
}

// ---------------------------------------------------------------------------
// ScrollIndicator
// ---------------------------------------------------------------------------

@Composable
fun ScrollIndicatorTip() {
    val look = LocalSwingLookAndFeel.current
    val state = rememberScrollState()
    val fraction = if (state.maxValue > 0) {
        (state.value.toFloat() / state.maxValue).coerceIn(0f, 1f)
    } else {
        0f
    }
    ScrollableExample {
        DemoSection("Scroll indicator") {
            Box(Modifier.fillMaxWidth().height(4.dp).background(look.colors.progressTrack)) {
                Box(
                    Modifier
                        .fillMaxWidth(fraction)
                        .fillMaxHeight()
                        .background(look.colors.progressBar),
                )
            }
            JScrollPane(
                modifier = Modifier.fillMaxWidth().height(210.dp),
                verticalScrollState = state,
                border = null,
            ) {
                Column(Modifier.padding(6.dp)) {
                    (1..100).forEach { JLabel("$it") }
                }
            }
            HintText("The thin bar above the viewport behaves like a JProgressBar model of the scroll bar.")
        }
        OutputBox("${(fraction * 100).roundToInt()}% scrolled")
    }
}

// ---------------------------------------------------------------------------
// ScrollLockCornerButton
// ---------------------------------------------------------------------------

@Composable
fun ScrollLockCornerButtonTip() {
    val look = LocalSwingLookAndFeel.current
    val state = rememberScrollState()
    var locked by remember { mutableStateOf(false) }
    var frozen by remember { mutableIntStateOf(0) }
    LaunchedEffect(locked) {
        if (locked) {
            frozen = state.value
            snapshotFlow { state.value }.collect { current ->
                if (current != frozen) state.scrollTo(frozen)
            }
        }
    }
    ScrollableExample {
        DemoSection("Scroll lock corner button") {
            Row(Modifier.fillMaxWidth().height(220.dp)) {
                JScrollPane(
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    verticalScrollState = state,
                    border = null,
                ) {
                    Column(Modifier.padding(6.dp)) {
                        (1..80).forEach { JLabel("row $it") }
                    }
                }
                Column(Modifier.width(40.dp)) {
                    Box(
                        Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .background(look.colors.scrollbarTrack),
                    )
                    JButton(
                        if (locked) "🔒" else "🔓",
                        { locked = !locked },
                        Modifier.fillMaxWidth(),
                        minWidth = 0.dp,
                    )
                }
            }
            HintText("The corner button freezes the current scroll position until it is unlocked.")
        }
        OutputBox("locked = $locked at ${if (locked) frozen else state.value}")
    }
}

// ---------------------------------------------------------------------------
// ScrollPaneUseChildTextComponentFocus
// ---------------------------------------------------------------------------

@Composable
private fun G18FocusPane(
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val look = LocalSwingLookAndFeel.current
    Box(
        modifier = modifier
            .border(
                width = if (active) 2.dp else 1.dp,
                color = if (active) look.colors.focusColor else look.colors.border,
            )
            .clickable(onClick = onClick),
    ) {
        content()
    }
}

@Composable
fun ScrollPaneUseChildTextComponentFocusTip() {
    var childFocus by remember { mutableStateOf(true) }
    var focusOwner by remember { mutableStateOf("JTextArea") }
    var paneText by remember {
        mutableStateOf("1\n2\n3\n4\n5\n6\n7\n8\n9\n10\n11\n12\n13\n14\n15")
    }
    ScrollableExample {
        DemoSection("useChildTextComponentFocus") {
            DemoRow {
                JCheckBox(
                    "ScrollPane.useChildTextComponentFocus",
                    childFocus,
                    { childFocus = it },
                )
                JLabel("focus: $focusOwner")
            }
            Row(
                modifier = Modifier.fillMaxWidth().height(170.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                G18FocusPane(
                    active = focusOwner == "JTextArea",
                    onClick = { focusOwner = if (childFocus) "JTextArea" else "JScrollPane" },
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                ) {
                    JScrollPane(Modifier.fillMaxSize(), border = null) {
                        JTextArea(paneText, { paneText = it }, rows = 6)
                    }
                }
                G18FocusPane(
                    active = focusOwner == "JScrollPane",
                    onClick = { focusOwner = "JScrollPane" },
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                ) {
                    JScrollPane(Modifier.fillMaxSize(), border = null) {
                        JTextArea(paneText, { paneText = it }, rows = 6)
                    }
                }
            }
            HintText("Click a pane: with the option on, focus goes to the child text component.")
        }
        OutputBox("focus owner = $focusOwner")
    }
}

// ---------------------------------------------------------------------------
// ScrollRectToVisible
// ---------------------------------------------------------------------------

@Composable
fun ScrollRectToVisibleTip() {
    var tableRows by remember {
        mutableStateOf(listOf(listOf("aaa", "1", "false"), listOf("bbb", "2", "false")))
    }
    var listItems by remember { mutableStateOf((1..8).map { "Item $it" }) }
    var selectedTab by remember { mutableIntStateOf(0) }
    var selectedListIndex by remember { mutableIntStateOf(7) }
    val tableScroll = rememberScrollState()
    val listScroll = rememberScrollState()
    var appended by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000)
            appended++
            listItems = (listItems + "Item ${appended + 8}").takeLast(60)
            selectedListIndex = listItems.lastIndex
            tableRows = (
                tableRows + listOf(
                    listOf("row ${appended + 2}", "${appended + 2}", "false"),
                )
                ).takeLast(60)
            delay(40)
            tableScroll.scrollTo(tableScroll.maxValue)
            listScroll.scrollTo(listScroll.maxValue)
        }
    }
    ScrollableExample {
        DemoSection("scrollRectToVisible") {
            JTabbedPane(
                tabs = listOf(
                    JTab("JTable") {
                        JScrollPane(
                            modifier = Modifier.fillMaxSize(),
                            verticalScrollState = tableScroll,
                            border = null,
                        ) {
                            JTable(
                                columns = listOf(
                                    JTableColumn("String", width = 100.dp),
                                    JTableColumn("Integer", width = 80.dp),
                                    JTableColumn("Boolean"),
                                ),
                                rows = tableRows,
                            )
                        }
                    },
                    JTab("JList") {
                        JScrollPane(
                            modifier = Modifier.fillMaxSize(),
                            verticalScrollState = listScroll,
                            border = null,
                        ) {
                            JList(
                                items = listItems,
                                selectedIndices = setOf(
                                    selectedListIndex.coerceIn(0, listItems.lastIndex),
                                ),
                                onSelectionChange = { indices ->
                                    selectedListIndex = indices.firstOrNull() ?: selectedListIndex
                                },
                            )
                        }
                    },
                ),
                selectedIndex = selectedTab,
                onSelectedIndexChange = { selectedTab = it },
                modifier = Modifier.fillMaxWidth().height(220.dp),
            )
            HintText("Every second a new row is appended and scrolled into view, like scrollRectToVisible.")
        }
        OutputBox("appended: $appended")
    }
}

// ---------------------------------------------------------------------------
// ScrollSmoothing
// ---------------------------------------------------------------------------

@Composable
fun ScrollSmoothingTip() {
    val fast = rememberScrollState()
    val smooth = rememberScrollState()
    val scope = rememberCoroutineScope()
    ScrollableExample {
        DemoSection("Smooth scrolling") {
            DemoRow {
                JButton("Jump to end", {
                    scope.launch {
                        fast.scrollTo(fast.maxValue)
                        smooth.animateScrollTo(smooth.maxValue)
                    }
                })
                JButton("Back to top", {
                    scope.launch {
                        fast.scrollTo(0)
                        smooth.animateScrollTo(0)
                    }
                })
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                G18ScrollList("Default", fast, Modifier.weight(1f))
                G18ScrollList("ScrollSmoothing", smooth, Modifier.weight(1f))
            }
            HintText("Left jumps immediately; right animates the viewport position to the same target.")
        }
    }
}

// ---------------------------------------------------------------------------
// ScrollTabToVisible
// ---------------------------------------------------------------------------

@Composable
fun ScrollTabToVisibleTip() {
    val titles = (0 until 40).map { "title$it" }
    val density = LocalDensity.current
    val scope = rememberCoroutineScope()
    val strip = rememberScrollState()
    var selected by remember { mutableIntStateOf(20) }
    var selectOnSlide by remember { mutableStateOf(true) }
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("Scroll tab to visible") {
            JSlider(
                selected,
                { index ->
                    if (selectOnSlide) selected = index
                    scope.launch {
                        val target = with(density) { (index * 76).dp.roundToPx() }
                        strip.animateScrollTo(target.coerceAtMost(strip.maxValue))
                    }
                },
                min = 0,
                max = titles.lastIndex,
            )
            DemoRow {
                JCheckBox("setSelectedIndex", selectOnSlide, { selectOnSlide = it })
                JLabel("selected: ${titles[selected]}")
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(34.dp)
                    .horizontalScroll(strip),
                horizontalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                titles.forEachIndexed { index, title ->
                    Box(
                        modifier = Modifier
                            .width(74.dp)
                            .fillMaxHeight()
                            .background(
                                if (index == selected) look.colors.tabSelectedBackground
                                else look.colors.tabBackground,
                            )
                            .border(1.dp, look.colors.tabBorder)
                            .clickable { selected = index }
                            .padding(2.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        JLabel(title, fontSize = 10.sp, fontWeight = null, maxLines = 1)
                    }
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
                    .background(look.colors.fieldBackground)
                    .border(1.dp, look.colors.border),
                contentAlignment = Alignment.Center,
            ) {
                JLabel("label${titles[selected].removePrefix("title")}")
            }
            HintText("The slider scrolls the tab strip; with setSelectedIndex the page follows too.")
        }
        OutputBox("tab ${selected + 1} of ${titles.size} centered by the slider")
    }
}

// ---------------------------------------------------------------------------
// ScrollTabsActionRepeater
// ---------------------------------------------------------------------------

@Composable
private fun G18RepeatArrow(
    label: String,
    onStart: () -> Unit,
    onPressedChange: (Boolean) -> Unit,
) {
    val look = LocalSwingLookAndFeel.current
    Box(
        modifier = Modifier
            .size(26.dp)
            .background(look.colors.buttonBackground)
            .border(1.dp, look.colors.buttonBorder)
            .pointerInput(Unit) {
                detectTapGestures(
                    onPress = {
                        onStart()
                        onPressedChange(true)
                        tryAwaitRelease()
                        onPressedChange(false)
                    },
                )
            },
        contentAlignment = Alignment.Center,
    ) {
        JLabel(label, fontSize = 9.sp, fontWeight = null)
    }
}

@Composable
fun ScrollTabsActionRepeaterTip() {
    val titles = (0 until 40).map { "title$it" }
    var selected by remember { mutableIntStateOf(0) }
    var forward by remember { mutableStateOf(false) }
    var backward by remember { mutableStateOf(false) }
    LaunchedEffect(forward) {
        if (forward) {
            delay(300)
            while (forward) {
                selected = (selected + 1).coerceAtMost(titles.lastIndex)
                delay(60)
            }
        }
    }
    LaunchedEffect(backward) {
        if (backward) {
            delay(300)
            while (backward) {
                selected = (selected - 1).coerceAtLeast(0)
                delay(60)
            }
        }
    }
    ScrollableExample {
        DemoSection("Scroll tabs action repeater") {
            DemoRow {
                G18RepeatArrow("◀", { selected = (selected - 1).coerceAtLeast(0) }) {
                    backward = it
                }
                G18RepeatArrow("▶", { selected = (selected + 1).coerceAtMost(titles.lastIndex) }) {
                    forward = it
                }
                JLabel("selected: ${titles[selected]}")
            }
            G18TabStrip(titles, selected) { selected = it }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .background(LocalSwingLookAndFeel.current.colors.fieldBackground)
                    .border(1.dp, LocalSwingLookAndFeel.current.colors.border),
                contentAlignment = Alignment.Center,
            ) {
                JLabel("label${titles[selected].removePrefix("title")}")
            }
            HintText("Hold the arrow buttons: after 300ms they repeat every 60ms while pressed.")
        }
        OutputBox("tab ${selected + 1} / ${titles.size}")
    }
}

// ---------------------------------------------------------------------------
// ScrollToFirstOrLastTabAction
// ---------------------------------------------------------------------------

@Composable
fun ScrollToFirstOrLastTabActionTip() {
    val titles = (0 until 40).map { "title$it" }
    var selected by remember { mutableIntStateOf(0) }
    var ctrlDown by remember { mutableStateOf(false) }
    ScrollableExample {
        DemoSection("Scroll to first or last tab") {
            DemoRow {
                JCheckBox("Ctrl held", ctrlDown, { ctrlDown = it })
                JButton("◀", {
                    selected = if (ctrlDown) 0 else (selected - 1).coerceAtLeast(0)
                })
                JButton("▶", {
                    selected = if (ctrlDown) {
                        titles.lastIndex
                    } else {
                        (selected + 1).coerceAtMost(titles.lastIndex)
                    }
                })
                JLabel("tab ${selected + 1} / ${titles.size}")
            }
            G18TabStrip(titles, selected) { selected = it }
            HintText("Normally the buttons step one tab; with Ctrl held they jump to the first or last.")
        }
        OutputBox("selected: ${titles[selected]}")
    }
}

// ---------------------------------------------------------------------------
// ScrollToReference
// ---------------------------------------------------------------------------

@Composable
fun ScrollToReferenceTip() {
    val anchors = listOf("main" to 0, "middle" to 20, "bottom" to 40)
    val lines = (0 until 60).map { index ->
        when (index) {
            0 -> "main — ScrollToReference anchor"
            20 -> "middle — the target section"
            40 -> "bottom — id=bottom"
            else -> "line ${index + 1}: regular content"
        }
    }
    val density = LocalDensity.current
    val scroll = rememberScrollState()
    val scope = rememberCoroutineScope()
    var active by remember { mutableStateOf("main") }
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("Scroll to a reference") {
            DemoRow {
                anchors.forEach { (name, index) ->
                    JButton(name, {
                        active = name
                        scope.launch {
                            val target = with(density) { (index * 17).dp.roundToPx() }
                            scroll.animateScrollTo(target.coerceAtMost(scroll.maxValue))
                        }
                    })
                }
                JLabel("reference: $active")
            }
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .background(look.colors.fieldBackground)
                    .border(1.dp, look.colors.border)
                    .verticalScroll(scroll)
                    .padding(6.dp),
            ) {
                Column {
                    lines.forEachIndexed { index, line ->
                        val isAnchor = anchors.any { it.second == index }
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .background(
                                    if (isAnchor) {
                                        look.colors.selectionBackground.copy(alpha = 0.25f)
                                    } else {
                                        Color.Transparent
                                    },
                                )
                                .padding(vertical = 1.dp),
                        ) {
                            BasicText(
                                line,
                                style = TextStyle(
                                    color = look.colors.fieldForeground,
                                    fontSize = 11.sp,
                                    fontFamily = FontFamily.Monospace,
                                ),
                            )
                        }
                    }
                }
            }
            HintText("Each button scrolls the document to the line associated with its reference.")
        }
        OutputBox("active reference: $active")
    }
}

// ---------------------------------------------------------------------------
// ScrollableListMenu
// ---------------------------------------------------------------------------

@Composable
fun ScrollableListMenuTip() {
    val look = LocalSwingLookAndFeel.current
    var selected by remember { mutableIntStateOf(0) }
    val style = g18FontStyles[selected]
    ScrollableExample {
        DemoSection("Scrollable list in a menu") {
            JComboBox(
                g18FontStyles.map { it.name },
                selected,
                { selected = it },
                maxVisibleRows = 6,
            )
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .background(look.colors.fieldBackground)
                    .border(1.dp, look.colors.fieldBorder)
                    .padding(10.dp),
            ) {
                BasicText(
                    "The quick brown fox jumps over the lazy dog.",
                    style = TextStyle(
                        color = look.colors.fieldForeground,
                        fontFamily = style.family,
                        fontSize = style.size,
                    ),
                )
            }
            HintText("The popup list scrolls, and the chosen style is applied to the sample text.")
        }
        OutputBox("font style: ${style.name}")
    }
}

// ---------------------------------------------------------------------------
// ScrollableTracksViewportWidth
// ---------------------------------------------------------------------------

@Composable
private fun G18WideCells(width: Dp?) {
    val look = LocalSwingLookAndFeel.current
    Row(
        modifier = if (width != null) Modifier.width(width) else Modifier.fillMaxWidth(),
    ) {
        (1..6).forEach { index ->
            Box(
                modifier = Modifier
                    .width(110.dp)
                    .height(40.dp)
                    .background(if (index % 2 == 0) look.colors.fieldBackground else look.colors.alternateRowBackground)
                    .border(1.dp, look.colors.border),
                contentAlignment = Alignment.Center,
            ) {
                JLabel("column $index")
            }
        }
    }
}

@Composable
fun ScrollableTracksViewportWidthTip() {
    ScrollableExample {
        DemoSection("getScrollableTracksViewportWidth = true") {
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                G18WideCells(null)
            }
            HintText("The six columns shrink to the viewport width; no horizontal scroll bar appears.")
        }
        DemoSection("AUTO_RESIZE_OFF") {
            JScrollPane(
                modifier = Modifier.fillMaxWidth().height(50.dp),
                horizontalScrollBarPolicy = SwingScrollBarPolicy.Always,
                border = null,
            ) {
                G18WideCells(660.dp)
            }
            HintText("A fixed 660dp row stays wider than the viewport and scrolls horizontally.")
        }
        DemoSection("AUTO_RESIZE_OFF + tracks viewport") {
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                val wide = 660.dp > maxWidth
                JScrollPane(
                    modifier = Modifier.fillMaxWidth().height(50.dp),
                    horizontalScrollBarPolicy = if (wide) {
                        SwingScrollBarPolicy.Always
                    } else {
                        SwingScrollBarPolicy.Never
                    },
                    border = null,
                ) {
                    G18WideCells(if (wide) 660.dp else null)
                }
            }
            HintText("The third pane switches between tracking the viewport and using its natural width.")
        }
    }
}

// ---------------------------------------------------------------------------
// ScrollableWrapLayout
// ---------------------------------------------------------------------------

@Composable
fun ScrollableWrapLayoutTip() {
    val look = LocalSwingLookAndFeel.current
    val entries = g18Palette.take(13)
    val rows = entries.chunked(3)
    var picked by remember { mutableStateOf("none") }
    ScrollableExample {
        DemoSection("FlowLayout (clipped)") {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(104.dp)
                    .clipToBounds()
                    .background(look.colors.fieldBackground)
                    .border(1.dp, look.colors.border)
                    .padding(4.dp),
            ) {
                Column {
                    rows.take(2).forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            row.forEach { (name, color) ->
                                Box(
                                    Modifier
                                        .width(92.dp)
                                        .height(40.dp)
                                        .background(color)
                                        .border(1.dp, look.colors.border)
                                        .clickable { picked = name },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    JLabel(name, color = Color.White, fontSize = 10.sp)
                                }
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                    }
                }
            }
            HintText("Rows below the panel height are clipped because the flow layout does not scroll.")
        }
        DemoSection("ScrollableWrapPanel") {
            JScrollPane(
                modifier = Modifier.fillMaxWidth().height(160.dp),
                border = null,
            ) {
                Column(Modifier.padding(4.dp)) {
                    rows.forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            row.forEach { (name, color) ->
                                Box(
                                    Modifier
                                        .width(92.dp)
                                        .height(40.dp)
                                        .background(color)
                                        .border(1.dp, look.colors.border)
                                        .clickable { picked = name },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    JLabel(name, color = Color.White, fontSize = 10.sp)
                                }
                            }
                        }
                        Spacer(Modifier.height(6.dp))
                    }
                }
            }
            HintText("The same wrapped content is placed in a scroll pane, so every row is reachable.")
        }
        OutputBox("picked: $picked")
    }
}

// ---------------------------------------------------------------------------
// ScrollingCellEditor
// ---------------------------------------------------------------------------

@Composable
fun ScrollingCellEditorTip() {
    var rows by remember {
        mutableStateOf(
            listOf(
                listOf("aaa", "JTextArea+JScrollPane\nCtrl-Enter: stopCellEditing"),
                listOf("bbb", "ccc"),
                listOf("11112222", "333\n444\n555"),
            ),
        )
    }
    var selectedRow by remember { mutableIntStateOf(0) }
    var editing by remember { mutableStateOf(false) }
    var draft by remember { mutableStateOf("") }
    val editorScroll = rememberScrollState()
    fun commit() {
        rows = rows.mapIndexed { index, row ->
            if (index == selectedRow) listOf(row[0], draft) else row
        }
        editing = false
    }
    ScrollableExample {
        DemoSection("Scrolling cell editor") {
            JTable(
                columns = listOf(
                    JTableColumn("JTextField", width = 120.dp),
                    JTableColumn("JTextArea"),
                ),
                rows = rows,
                selectedRow = selectedRow,
                onSelectedRowChange = {
                    selectedRow = it ?: selectedRow
                    editing = false
                },
            )
            DemoRow {
                JButton(
                    "Start editing",
                    {
                        draft = rows[selectedRow][1]
                        editing = true
                    },
                    enabled = !editing,
                )
                JButton("Stop cell editing", { commit() }, enabled = editing)
                JLabel(if (editing) "editor active" else "editor stopped")
            }
            if (editing) {
                Row(
                    modifier = Modifier.fillMaxWidth().height(120.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    JScrollPane(
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        verticalScrollState = editorScroll,
                        border = null,
                    ) {
                        JTextArea(
                            draft,
                            { newValue -> draft = newValue },
                            rows = 6,
                        )
                    }
                    Column {
                        JButton("Commit", { commit() })
                        JButton("Cancel", { editing = false })
                    }
                }
            }
            HintText("The multi-line editor scrolls inside the cell and commits when editing stops.")
        }
        OutputBox("row $selectedRow: ${g18Truncate(rows[selectedRow][1].replace('\n', ' '), 40)}")
    }
}

// ---------------------------------------------------------------------------
// ScrollingMessage
// ---------------------------------------------------------------------------

@Composable
fun ScrollingMessageTip() {
    var running by remember { mutableStateOf(true) }
    val transition = rememberInfiniteTransition()
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 9000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
    )
    val shift = if (running) progress else 0f
    ScrollableExample {
        DemoSection("Scrolling message") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
                    .clipToBounds()
                    .background(Color(0xFF101010)),
                contentAlignment = Alignment.CenterStart,
            ) {
                Canvas(Modifier.fillMaxSize()) {
                    drawLine(
                        Color.Red,
                        Offset(0f, size.height * 0.82f),
                        Offset(size.width, size.height * 0.82f),
                        strokeWidth = 1.5f,
                    )
                    drawLine(
                        Color.Green,
                        Offset(0f, size.height * 0.30f),
                        Offset(size.width, size.height * 0.30f),
                        strokeWidth = 1.5f,
                    )
                }
                BasicText(
                    "abcdefghijklmnopqrstuvwxyz",
                    modifier = Modifier.offset {
                        IntOffset((-shift * 900f).roundToInt(), 0)
                    },
                    style = TextStyle(
                        color = Color(0xFF32CD32),
                        fontSize = 64.sp,
                        fontFamily = FontFamily.Serif,
                    ),
                )
            }
            DemoRow {
                JButton(if (running) "Pause" else "Play", { running = !running })
                JLabel(if (running) "marquee running" else "marquee paused")
            }
            HintText("The red baseline and green ascent lines are drawn under the moving glyphs.")
        }
    }
}

// ---------------------------------------------------------------------------
// Scrollspy
// ---------------------------------------------------------------------------

@Composable
fun ScrollspyTip() {
    val sections = listOf(
        "Scrollspy",
        "Getting started",
        "Components",
        "Events",
        "Layout",
        "Accessibility",
    )
    val look = LocalSwingLookAndFeel.current
    val density = LocalDensity.current
    val sectionPx = with(density) { 120.dp.roundToPx() }
    val scroll = rememberScrollState()
    val scope = rememberCoroutineScope()
    val active = (scroll.value / sectionPx).coerceIn(0, sections.lastIndex)
    ScrollableExample {
        DemoSection("Scrollspy") {
            Row(Modifier.fillMaxWidth().height(240.dp)) {
                Column(
                    Modifier
                        .width(140.dp)
                        .fillMaxHeight()
                        .verticalScroll(rememberScrollState()),
                ) {
                    sections.forEachIndexed { index, title ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(
                                    if (index == active) look.colors.selectionBackground
                                    else Color.Transparent,
                                )
                                .clickable {
                                    scope.launch {
                                        scroll.animateScrollTo(
                                            (index * sectionPx).coerceAtMost(scroll.maxValue),
                                        )
                                    }
                                }
                                .padding(6.dp),
                        ) {
                            JLabel(
                                title,
                                color = if (index == active) {
                                    look.colors.selectionForeground
                                } else {
                                    look.colors.foreground
                                },
                                fontSize = 11.sp,
                            )
                        }
                    }
                }
                Box(
                    Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .background(look.colors.fieldBackground)
                        .border(1.dp, look.colors.border)
                        .verticalScroll(scroll)
                        .padding(8.dp),
                ) {
                    Column {
                        sections.forEachIndexed { index, title ->
                            Column(Modifier.fillMaxWidth().height(120.dp)) {
                                JLabel("<h1>$title</h1>", fontSize = 14.sp)
                                repeat(3) { JLabel("content ${index + 1}.${it + 1}") }
                            }
                        }
                        Spacer(Modifier.height(120.dp))
                    }
                }
            }
            HintText("The outline follows the visible section; click a heading to scroll to it.")
        }
        OutputBox("active section: ${sections[active]}")
    }
}

// ---------------------------------------------------------------------------
// SearchBarLayoutComboBox
// ---------------------------------------------------------------------------

private data class G18Engine(val name: String, val url: String, val color: Color)

@Composable
fun SearchBarLayoutComboBoxTip() {
    val look = LocalSwingLookAndFeel.current
    val engines = listOf(
        G18Engine("Google", "https://www.google.com/", Color(0xFF4285F4)),
        G18Engine("Yahoo!", "https://www.yahoo.com/", Color(0xFF7B0099)),
        G18Engine("Bing", "https://www.bing.com/", Color(0xFF008373)),
    )
    var selected by remember { mutableIntStateOf(0) }
    var query by remember { mutableStateOf("java swing") }
    var open by remember { mutableStateOf(false) }
    ScrollableExample {
        DemoSection("SearchBar JComboBox") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(32.dp)
                    .background(look.colors.fieldBackground)
                    .border(1.dp, look.colors.fieldBorder),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    Modifier
                        .padding(horizontal = 6.dp)
                        .size(14.dp)
                        .background(engines[selected].color),
                )
                BasicTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.weight(1f),
                    singleLine = true,
                    textStyle = TextStyle(
                        color = look.colors.fieldForeground,
                        fontSize = look.metrics.fontSize,
                        fontFamily = look.metrics.fontFamily,
                    ),
                    cursorBrush = SolidColor(look.colors.fieldForeground),
                )
                Box(
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(28.dp)
                        .background(look.colors.buttonBackground)
                        .border(1.dp, look.colors.buttonBorder)
                        .clickable { open = !open },
                    contentAlignment = Alignment.Center,
                ) {
                    JLabel(if (open) "▲" else "▼", fontSize = 9.sp)
                }
            }
            if (open) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .background(look.colors.popupBackground)
                        .border(1.dp, look.colors.popupBorder)
                        .padding(4.dp),
                ) {
                    Column {
                        engines.forEachIndexed { index, engine ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        selected = index
                                        open = false
                                    }
                                    .padding(4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Box(Modifier.size(12.dp).background(engine.color))
                                JLabel(engine.name)
                            }
                        }
                    }
                }
            }
            DemoRow {
                JLabel("Default JComboBox: Google | Yahoo! | Bing")
                JButton("Toggle popup", { open = !open })
            }
            HintText("The editor is the text field; the arrow button shows the current engine favicon.")
        }
        OutputBox("${engines[selected].url}search?q=${query.replace(' ', '+')}")
    }
}

// ---------------------------------------------------------------------------
// SearchBox
// ---------------------------------------------------------------------------

@Composable
fun SearchBoxTip() {
    val root = remember {
        JTreeNode(
            "Root",
            children = listOf(
                JTreeNode(
                    "Set 001",
                    children = listOf(
                        JTreeNode("111111111"),
                        JTreeNode("22222222222"),
                        JTreeNode("33333"),
                    ),
                ),
                JTreeNode(
                    "Set 002",
                    children = listOf(
                        JTreeNode("asd fas df as"),
                        JTreeNode("as df"),
                        JTreeNode(
                            "Set 003",
                            children = listOf(
                                JTreeNode("asd fas dfa sdf"),
                                JTreeNode("qwe rqw er"),
                                JTreeNode("zvx cvz xcv zxz xcv zx cv"),
                            ),
                        ),
                    ),
                ),
            ),
        )
    }
    val allNodes = remember(root) { g18Flatten(root, mutableListOf()) }
    val defaultExpanded = remember(root) {
        allNodes.filter { it.children.isNotEmpty() }.toSet()
    }
    var expanded by remember { mutableStateOf(defaultExpanded) }
    var selected by remember { mutableStateOf<JTreeNode?>(null) }
    var query by remember { mutableStateOf("asd") }
    var showSearch by remember { mutableStateOf(true) }
    val matches = remember(query, allNodes) {
        if (query.isEmpty()) emptyList() else allNodes.filter { it.label.contains(query, ignoreCase = true) }
    }
    var matchIndex by remember(query) { mutableIntStateOf(-1) }
    ScrollableExample {
        DemoSection("Search box") {
            if (showSearch) {
                DemoRow {
                    JLabel("Find what:")
                    JTextField(query, { query = it }, Modifier.weight(1f), placeholder = "text")
                    JButton("Find next", {
                        if (matches.isNotEmpty()) {
                            matchIndex = (matchIndex + 1) % matches.size
                            selected = matches[matchIndex]
                            expanded = defaultExpanded
                        }
                    }, enabled = matches.isNotEmpty())
                }
            }
            JButton(
                if (showSearch) "Hide search box" else "Show search box",
                { showSearch = !showSearch },
            )
            JScrollPane(
                modifier = Modifier.fillMaxWidth().height(200.dp),
                border = null,
            ) {
                JTree(
                    root = root,
                    selected = selected,
                    onSelectionChange = { selected = it; matchIndex = matches.indexOf(it) },
                    expandedNodes = expanded,
                    onExpandedChange = { expanded = it },
                )
            }
            HintText("Find next walks through matching nodes and selects each one in the tree.")
        }
        OutputBox(
            if (matches.isEmpty()) {
                "no matches for '$query'"
            } else if (matchIndex in matches.indices) {
                "match ${matchIndex + 1} / ${matches.size}: ${matches[matchIndex].label}"
            } else {
                "${matches.size} matches for '$query'"
            },
        )
    }
}

// ---------------------------------------------------------------------------
// SecondaryLoop
// ---------------------------------------------------------------------------

@Composable
fun SecondaryLoopTip() {
    var blocking by remember { mutableStateOf(false) }
    var log by remember { mutableStateOf("Ready.") }
    var inputChecked by remember { mutableStateOf(false) }
    var inputText by remember { mutableStateOf("typed text") }
    var job by remember { mutableStateOf<Job?>(null) }
    val scope = rememberCoroutineScope()
    ScrollableExample {
        Box(Modifier.fillMaxWidth()) {
            Column {
                DemoSection("SecondaryLoop") {
                    DemoRow {
                        JCheckBox("input", inputChecked, { inputChecked = it })
                        JTextField(inputText, { inputText = it }, Modifier.width(120.dp))
                        JButton(
                            "Stop 5sec",
                            {
                                blocking = true
                                log = "Waiting 5 seconds..."
                                job = scope.launch {
                                    delay(5000)
                                    blocking = false
                                    log = "Done"
                                }
                            },
                            enabled = !blocking,
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(90.dp)
                            .background(LocalSwingLookAndFeel.current.colors.fieldBackground)
                            .border(1.dp, LocalSwingLookAndFeel.current.colors.border)
                            .padding(6.dp),
                    ) {
                        JTextArea(log, {}, rows = 4, editable = false)
                    }
                    HintText("While the secondary loop runs, the controls above are blocked; cancel exits it.")
                }
            }
            if (blocking) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(Color.Black.copy(alpha = 0.25f))
                        .clickable { },
                    contentAlignment = Alignment.Center,
                ) {
                    JLabel("SecondaryLoop running… input blocked", color = Color.White)
                }
            }
        }
        DemoRow {
            JButton(
                "cancel",
                {
                    job?.cancel()
                    blocking = false
                    log = "Interrupted"
                },
                enabled = blocking,
            )
            JLabel(if (blocking) "loop is running" else "no loop")
        }
        OutputBox(log)
    }
}

// ---------------------------------------------------------------------------
// SelectAllWhileKeepingVisibleRect
// ---------------------------------------------------------------------------

@Composable
fun SelectAllWhileKeepingVisibleRectTip() {
    val look = LocalSwingLookAndFeel.current
    val sample = buildString {
        repeat(10) {
            append("aaa\nbb bb\nc c c\nddd\n\n1234567890")
            if (it != 9) append('\n')
        }
    }
    var value by remember { mutableStateOf(TextFieldValue(sample)) }
    val scroll = rememberScrollState()
    val scope = rememberCoroutineScope()
    val selectedCount = maxOf(value.selection.start, value.selection.end) -
        minOf(value.selection.start, value.selection.end)
    ScrollableExample {
        DemoSection("Select all while keeping the visible rect") {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(170.dp)
                    .background(look.colors.fieldBackground)
                    .border(1.dp, look.colors.fieldBorder)
                    .verticalScroll(scroll)
                    .padding(4.dp),
            ) {
                BasicTextField(
                    value = value,
                    onValueChange = { value = it },
                    modifier = Modifier.fillMaxWidth(),
                    textStyle = TextStyle(
                        color = look.colors.fieldForeground,
                        fontSize = look.metrics.fontSize,
                        fontFamily = FontFamily.Monospace,
                    ),
                    cursorBrush = SolidColor(look.colors.fieldForeground),
                )
            }
            DemoRow {
                JButton("Select all (default)", {
                    value = value.copy(selection = TextRange(0, value.text.length))
                })
                JButton("Select all + keep visible rect", {
                    val visible = scroll.value
                    value = value.copy(selection = TextRange(0, value.text.length))
                    scope.launch {
                        scroll.scrollTo(visible)
                        delay(16)
                        scroll.scrollTo(visible)
                    }
                })
                JLabel("selected: $selectedCount")
            }
            HintText("Both actions select everything; the second restores the viewport after the caret jumps.")
        }
        OutputBox("scroll = ${scroll.value}, selection = $selectedCount chars")
    }
}

// ---------------------------------------------------------------------------
// SelectFileNameWithoutExtension
// ---------------------------------------------------------------------------

@Composable
fun SelectFileNameWithoutExtensionTip() {
    val look = LocalSwingLookAndFeel.current
    var value by remember { mutableStateOf(TextFieldValue("report.final.pdf")) }
    val selected = value.text.substring(
        minOf(value.selection.start, value.selection.end),
        maxOf(value.selection.start, value.selection.end),
    )
    ScrollableExample {
        DemoSection("Filename selection") {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(30.dp)
                    .background(look.colors.fieldBackground)
                    .border(1.dp, look.colors.fieldBorder)
                    .padding(horizontal = 6.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                BasicTextField(
                    value = value,
                    onValueChange = { value = it },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    textStyle = TextStyle(
                        color = look.colors.fieldForeground,
                        fontSize = look.metrics.fontSize,
                        fontFamily = FontFamily.Monospace,
                    ),
                    cursorBrush = SolidColor(look.colors.fieldForeground),
                )
            }
            DemoRow {
                JButton("Select whole name", {
                    value = value.copy(selection = TextRange(0, value.text.length))
                })
                JButton("Select without extension", {
                    val text = value.text
                    val dot = text.lastIndexOf('.')
                    value = value.copy(
                        selection = TextRange(0, if (dot > 0) dot else text.length),
                    )
                })
                JLabel("selected: '$selected'")
            }
            HintText("The cell editor selects the base name and leaves the extension out.")
        }
        OutputBox(
            "end = ${maxOf(value.selection.start, value.selection.end)}, text = ${value.text}",
        )
    }
}

// ---------------------------------------------------------------------------
// SelectWordAction
// ---------------------------------------------------------------------------

@Composable
fun SelectWordActionTip() {
    val look = LocalSwingLookAndFeel.current
    var value by remember {
        mutableStateOf(
            TextFieldValue("Abc-Def_Ghi\nabc-def_ghi\naa1-bb2_cc3\naa_(bb)_cc;\n11-22_33"),
        )
    }
    var breakDelimiters by remember { mutableStateOf(false) }
    fun isWordChar(char: Char): Boolean =
        !char.isWhitespace() && (!breakDelimiters || (char != '_' && char != '-'))
    fun selectWord() {
        val text = value.text
        val caret = value.selection.end.coerceIn(0, text.length)
        var start = caret
        while (start > 0 && isWordChar(text[start - 1])) start--
        var end = caret
        while (end < text.length && isWordChar(text[end])) end++
        value = value.copy(selection = TextRange(start, end))
    }
    val selected = value.text.substring(
        minOf(value.selection.start, value.selection.end),
        maxOf(value.selection.start, value.selection.end),
    )
    ScrollableExample {
        DemoSection("Select word action") {
            DemoRow {
                JCheckBox("Break words at _ and -", breakDelimiters, {
                    breakDelimiters = it
                })
                JButton("Select word at caret", { selectWord() })
            }
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .background(look.colors.fieldBackground)
                    .border(1.dp, look.colors.fieldBorder)
                    .padding(6.dp),
            ) {
                BasicTextField(
                    value = value,
                    onValueChange = { value = it },
                    modifier = Modifier.fillMaxWidth(),
                    textStyle = TextStyle(
                        color = look.colors.fieldForeground,
                        fontSize = look.metrics.fontSize,
                        fontFamily = FontFamily.Monospace,
                    ),
                    cursorBrush = SolidColor(look.colors.fieldForeground),
                )
            }
            HintText("With the option off, '_' and '-' stay inside a word; with it on they break it.")
        }
        OutputBox("selected: '$selected'")
    }
}

// ---------------------------------------------------------------------------
// SelectedTabHeight
// ---------------------------------------------------------------------------

@Composable
private fun G18HeightTabs(
    titles: List<String>,
    selected: Int,
    onSelect: (Int) -> Unit,
) {
    val look = LocalSwingLookAndFeel.current
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        verticalAlignment = Alignment.Bottom,
    ) {
        titles.forEachIndexed { index, title ->
            val active = index == selected
            Box(
                modifier = Modifier
                    .height(if (active) 40.dp else 28.dp)
                    .background(
                        if (active) look.colors.tabSelectedBackground else look.colors.tabBackground,
                    )
                    .border(1.dp, look.colors.tabBorder)
                    .clickable { onSelect(index) }
                    .padding(horizontal = 10.dp),
                contentAlignment = Alignment.Center,
            ) {
                JLabel(title, fontSize = 11.sp)
            }
        }
    }
}

@Composable
fun SelectedTabHeightTip() {
    val look = LocalSwingLookAndFeel.current
    val titles = listOf("00000", "111112", "22222232", "3333333333")
    var selected by remember { mutableIntStateOf(0) }
    var bottom by remember { mutableStateOf(false) }
    ScrollableExample {
        DemoSection("Selected tab height") {
            Column {
                if (!bottom) {
                    G18HeightTabs(titles, selected) { selected = it }
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(130.dp)
                        .background(look.colors.fieldBackground)
                        .border(1.dp, look.colors.border)
                        .padding(8.dp),
                ) {
                    JLabel("page ${titles[selected]}")
                }
                if (bottom) {
                    G18HeightTabs(titles, selected) { selected = it }
                }
            }
            DemoRow {
                JRadioButton("Top", !bottom, { if (it) bottom = false })
                JRadioButton("Bottom", bottom, { if (it) bottom = true })
            }
            HintText("The selected tab is drawn taller than the other tabs in either placement.")
        }
        OutputBox("selected tab: ${titles[selected]}, placement = ${if (bottom) "BOTTOM" else "TOP"}")
    }
}

// ---------------------------------------------------------------------------
// SelectedTabTitleText
// ---------------------------------------------------------------------------

@Composable
fun SelectedTabTitleTextTip() {
    val look = LocalSwingLookAndFeel.current
    val titles = listOf("JTree", "JTextArea", "JTable", "JSplitPane")
    val icons = listOf(
        Color(0xFF2E7D32),
        Color(0xFF1565C0),
        Color(0xFFEF6C00),
        Color(0xFFAD1457),
    )
    var selected by remember { mutableIntStateOf(0) }
    ScrollableExample {
        DemoSection("Selected tab title text") {
            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                titles.forEachIndexed { index, title ->
                    val active = index == selected
                    Row(
                        modifier = Modifier
                            .height(32.dp)
                            .background(
                                if (active) look.colors.tabSelectedBackground
                                else look.colors.tabBackground,
                            )
                            .border(1.dp, look.colors.tabBorder)
                            .clickable { selected = index }
                            .padding(horizontal = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        Box(Modifier.size(14.dp).background(icons[index]))
                        if (active) {
                            JLabel(title, fontSize = 10.sp, fontWeight = null, maxLines = 1)
                        }
                    }
                }
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(130.dp)
                    .background(look.colors.fieldBackground)
                    .border(1.dp, look.colors.border)
                    .padding(10.dp),
            ) {
                JLabel("content: ${titles[selected]}")
            }
            HintText("Only the selected tab renders its title; the unselected tabs are icon-only.")
        }
        OutputBox("selected title: ${titles[selected]}")
    }
}
