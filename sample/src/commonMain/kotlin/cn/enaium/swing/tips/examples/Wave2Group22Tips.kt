package cn.enaium.swing.tips.examples

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cn.enaium.swing.SwingBorder
import cn.enaium.swing.SwingScrollBarPolicy
import cn.enaium.swing.components.JButton
import cn.enaium.swing.components.JCheckBox
import cn.enaium.swing.components.JComboBox
import cn.enaium.swing.components.JLabel
import cn.enaium.swing.components.JRadioButton
import cn.enaium.swing.components.JScrollPane
import cn.enaium.swing.components.JSlider
import cn.enaium.swing.components.JTable
import cn.enaium.swing.components.JTableColumn
import cn.enaium.swing.components.JTextArea
import cn.enaium.swing.components.JTextField
import cn.enaium.swing.components.JTree
import cn.enaium.swing.components.JTreeNode
import cn.enaium.swing.theme.LocalSwingLookAndFeel
import cn.enaium.swing.tips.gallery.DemoRow
import cn.enaium.swing.tips.gallery.DemoSection
import cn.enaium.swing.tips.gallery.HintText
import cn.enaium.swing.tips.gallery.OutputBox
import cn.enaium.swing.tips.gallery.ScrollableExample
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val g22SampleRows = listOf(
    listOf("aaa", "12", "true"),
    listOf("bbb", "5", "false"),
    listOf("CCC", "92", "true"),
    listOf("DDD", "0", "false"),
)

private fun g22AllNodes(node: JTreeNode): Set<JTreeNode> = buildSet {
    add(node)
    node.children.forEach { addAll(g22AllNodes(it)) }
}

private fun g22SortRows(rows: List<List<String>>, column: Int, ascending: Boolean): List<List<String>> {
    val sorted = rows.sortedWith(
        compareBy<List<String>>({ it[column].toIntOrNull() ?: Int.MAX_VALUE }, { it[column] }),
    )
    return if (ascending) sorted else sorted.reversed()
}

private fun g22Highlight(text: String, regex: Regex?): AnnotatedString = buildAnnotatedString {
    append(text)
    if (regex != null) {
        regex.findAll(text).forEach { match ->
            addStyle(
                SpanStyle(background = Color(0xFFFFF59D), color = Color(0xFF000000)),
                match.range.first,
                match.range.last + 1,
            )
        }
    }
}

@Composable
private fun G22Swatch(color: Color, size: Dp = 16.dp) {
    val look = LocalSwingLookAndFeel.current
    Box(Modifier.size(size).background(color).border(1.dp, look.colors.border))
}

@Composable
private fun G22HeaderPlain(titles: List<String>, modifier: Modifier = Modifier.fillMaxWidth()) {
    val look = LocalSwingLookAndFeel.current
    Row(modifier.height(26.dp).background(look.colors.buttonBackground).border(1.dp, look.colors.border)) {
        titles.forEach { title ->
            Box(
                Modifier.weight(1f).fillMaxHeight().padding(horizontal = 6.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                JLabel(title, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
            }
        }
    }
}

@Composable
private fun G22Row(
    cells: List<String>,
    modifier: Modifier = Modifier.fillMaxWidth(),
    height: Dp = 24.dp,
    selected: Boolean = false,
    onClick: (() -> Unit)? = null,
) {
    val look = LocalSwingLookAndFeel.current
    Column(modifier) {
        Row(
            Modifier
                .fillMaxWidth()
                .height(height)
                .background(if (selected) look.colors.selectionBackground else Color.Transparent)
                .then(if (onClick != null) Modifier.clickable { onClick() } else Modifier),
        ) {
            cells.forEach { cell ->
                Box(
                    Modifier.weight(1f).fillMaxHeight().padding(horizontal = 6.dp),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    JLabel(cell, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                }
            }
        }
        Box(Modifier.fillMaxWidth().height(1.dp).background(look.colors.border))
    }
}

@Composable
private fun G22FadeText(
    text: String,
    modifier: Modifier = Modifier,
    fontSize: TextUnit = 13.sp,
    fade: Boolean = true,
) {
    val look = LocalSwingLookAndFeel.current
    val fadeModifier = if (fade) {
        Modifier
            .clipToBounds()
            .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
            .drawWithContent {
                drawContent()
                drawRect(
                    brush = Brush.horizontalGradient(
                        0f to Color.White,
                        0.65f to Color.White,
                        1f to Color.Transparent,
                    ),
                    blendMode = BlendMode.DstIn,
                )
            }
    } else {
        Modifier.clipToBounds()
    }
    BasicText(
        text = text,
        modifier = modifier.then(fadeModifier),
        style = TextStyle(color = look.colors.foreground, fontSize = fontSize),
        maxLines = 1,
        overflow = TextOverflow.Clip,
    )
}

@Composable
fun TableCellSelectionListenerTip() {
    val look = LocalSwingLookAndFeel.current
    val rows = remember {
        (0 until 4).map { row ->
            listOf(row.toString()) + (0 until 3).map { col -> (row * 3 + col).toString() }
        }
    }
    var selected by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    var dedupe by remember { mutableStateOf(true) }
    var log by remember { mutableStateOf(listOf("Click a cell to report its value.")) }
    ScrollableExample {
        DemoSection("Cell selection listener") {
            G22HeaderPlain(listOf("#", "A", "B", "C"))
            rows.forEachIndexed { rowIndex, row ->
                Row(Modifier.fillMaxWidth().height(24.dp)) {
                    row.forEachIndexed { columnIndex, value ->
                        val isSelected = selected == (rowIndex to columnIndex)
                        Box(
                            Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .background(if (isSelected) look.colors.selectionBackground else Color.Transparent)
                                .border(1.dp, look.colors.border)
                                .clickable {
                                    selected = rowIndex to columnIndex
                                    val entry = "($rowIndex, $columnIndex) $value"
                                    log = if (dedupe && log.firstOrNull() == entry) {
                                        log
                                    } else {
                                        (listOf(entry) + log).take(6)
                                    }
                                }
                                .padding(horizontal = 6.dp),
                            contentAlignment = Alignment.CenterStart,
                        ) {
                            JLabel(value, fontSize = 11.sp, maxLines = 1)
                        }
                    }
                }
            }
            JCheckBox("Ignore duplicate valueIsAdjusting events", dedupe, { dedupe = it })
            HintText("Each click behaves like a ListSelectionEvent and appends the selected cell value.")
        }
        OutputBox(log.joinToString("\n"))
    }
}

@Composable
fun TableCellTransferHandlerTip() {
    val data = remember {
        listOf(
            "aaa" to Color(0xFFD32F2F),
            "bbb" to Color(0xFF2E7D32),
            "ccc" to Color(0xFF1565C0),
            "ddd" to Color(0xFFEF6C00),
            "eee" to Color(0xFFD81B60),
            "fff" to Color(0xFF00838F),
        )
    }
    var selectedRow by remember { mutableIntStateOf(0) }
    var copied by remember { mutableStateOf(emptyList<Int>()) }
    var filterOn by remember { mutableStateOf(false) }
    val visible = data.indices.filter { !filterOn || copied.isEmpty() || it in copied }
    ScrollableExample {
        DemoSection("Cell icon transfer") {
            Row(Modifier.fillMaxWidth().height(26.dp).background(LocalSwingLookAndFeel.current.colors.buttonBackground).border(1.dp, LocalSwingLookAndFeel.current.colors.border)) {
                Box(Modifier.weight(1f).fillMaxHeight().padding(horizontal = 6.dp), contentAlignment = Alignment.CenterStart) {
                    JLabel("String", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
                Box(Modifier.weight(1f).fillMaxHeight().padding(horizontal = 6.dp), contentAlignment = Alignment.CenterStart) {
                    JLabel("Icon", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
                Box(Modifier.weight(1f).fillMaxHeight().padding(horizontal = 6.dp), contentAlignment = Alignment.CenterStart) {
                    JLabel("Boolean", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                }
            }
            visible.forEach { index ->
                val item = data[index]
                Row(
                    Modifier
                        .fillMaxWidth()
                        .height(24.dp)
                        .background(if (index == selectedRow) LocalSwingLookAndFeel.current.colors.selectionBackground else Color.Transparent)
                        .clickable { selectedRow = index },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(Modifier.weight(1f).padding(horizontal = 6.dp)) { JLabel(item.first, fontSize = 11.sp) }
                    Box(Modifier.weight(1f).padding(horizontal = 6.dp)) { G22Swatch(item.second, 14.dp) }
                    Box(Modifier.weight(1f).padding(horizontal = 6.dp)) { JLabel(if (index % 2 == 0) "true" else "false", fontSize = 11.sp) }
                }
            }
            DemoRow {
                JButton("Copy icon", {
                    copied = copied + selectedRow
                }, enabled = selectedRow in visible && selectedRow !in copied)
                JButton("Clear list", {
                    copied = emptyList()
                    filterOn = false
                })
                JCheckBox("Filter dropped icons", filterOn, { enabled ->
                    filterOn = enabled
                    if (enabled && copied.isNotEmpty() && selectedRow !in copied) selectedRow = -1
                })
            }
            Row(Modifier.fillMaxWidth().height(30.dp).border(1.dp, LocalSwingLookAndFeel.current.colors.border), verticalAlignment = Alignment.CenterVertically) {
                if (copied.isEmpty()) {
                    Box(Modifier.padding(horizontal = 6.dp)) { JLabel("Drop area (empty)", fontSize = 11.sp) }
                } else {
                    copied.forEach { index ->
                        Box(Modifier.padding(horizontal = 4.dp)) { G22Swatch(data[index].second, 18.dp) }
                    }
                }
            }
            HintText("Copy an icon, then enable the filter to keep only rows whose icon was dropped.")
        }
        OutputBox("Selected: ${data.getOrNull(selectedRow)?.first ?: "none"} | dropped: ${copied.size} icon(s)")
    }
}

@Composable
fun TableColumnHeaderIconTip() {
    val icons = listOf("●", "■", "★")
    var iconIndex by remember { mutableIntStateOf(0) }
    val titles = listOf("Column1", "Column2", "Column3").mapIndexed { index, title ->
        "${icons[(iconIndex + index) % icons.size]} $title"
    }
    ScrollableExample {
        DemoSection("Column header icon") {
            JScrollPane(Modifier.fillMaxWidth().height(180.dp), border = null) {
                JTable(
                    columns = titles.map { JTableColumn(it, width = 130.dp) },
                    rows = List(8) { row -> List(3) { col -> "${row * 3 + col}" } },
                )
            }
            JComboBox(icons, iconIndex, { iconIndex = it }, Modifier.width(90.dp))
            HintText("The HTML header renderer is replaced by a leading glyph in each column title.")
        }
        OutputBox(titles.joinToString("  |  "))
    }
}

@Composable
fun TableColumnReorderingIconTip() {
    val look = LocalSwingLookAndFeel.current
    var columns by remember { mutableStateOf(listOf("Column1", "Column2", "Column3")) }
    var selected by remember { mutableIntStateOf(0) }
    ScrollableExample {
        DemoSection("Column reordering handle") {
            Row(Modifier.fillMaxWidth().height(30.dp).background(look.colors.buttonBackground).border(1.dp, look.colors.border)) {
                columns.forEachIndexed { index, title ->
                    Box(
                        Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .background(if (index == selected) look.colors.selectionBackground else Color.Transparent)
                            .clickable { selected = index }
                            .padding(horizontal = 6.dp),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        JLabel("⠿ $title", fontSize = 11.sp, maxLines = 1)
                    }
                }
            }
            JScrollPane(Modifier.fillMaxWidth().height(150.dp), border = null) {
                JTable(
                    columns = columns.map { JTableColumn(it, width = 110.dp) },
                    rows = List(4) { row -> List(3) { col -> "r${row}c$col" } },
                )
            }
            DemoRow {
                JButton("◀ Move left", {
                    if (selected > 0) {
                        columns = columns.toMutableList().also { it.add(selected - 1, it.removeAt(selected)) }
                        selected -= 1
                    }
                })
                JButton("Move right ▶", {
                    if (selected < columns.lastIndex) {
                        columns = columns.toMutableList().also { it.add(selected + 1, it.removeAt(selected)) }
                        selected += 1
                    }
                })
            }
            HintText("The ⠿ handle in the upper half of a header starts a column drag in the original example; here the buttons perform the same reorder.")
        }
        OutputBox("Order: ${columns.joinToString(" → ")}")
    }
}

@Composable
fun TableDisplayDensityTip() {
    val look = LocalSwingLookAndFeel.current
    val densities = listOf("Compact" to 18, "Normal" to 24, "Comfortable" to 32)
    var densityIndex by remember { mutableIntStateOf(1) }
    val rowHeight = densities[densityIndex].second
    ScrollableExample {
        DemoSection("Table display density") {
            G22HeaderPlain(listOf("Name", "Value", "State"))
            (0 until 6).forEach { index ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .height(rowHeight.dp)
                        .background(if (index % 2 == 0) look.colors.panelBackground else Color.Transparent)
                        .border(1.dp, look.colors.border),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    listOf("Item $index", "${index * 12}", if (index % 2 == 0) "true" else "false").forEach { value ->
                        Box(Modifier.weight(1f).padding(horizontal = 6.dp)) {
                            JLabel(value, fontSize = if (densityIndex == 0) 10.sp else 12.sp, maxLines = 1)
                        }
                    }
                }
            }
            JComboBox(densities.map { it.first }, densityIndex, { densityIndex = it }, Modifier.width(150.dp))
            HintText("Density maps to row height and renderer font size; alternating rows make the spacing visible.")
        }
        OutputBox("${densities[densityIndex].first}: ${rowHeight}px rows")
    }
}

@Composable
fun TableFileListTip() {
    val look = LocalSwingLookAndFeel.current
    val files = remember {
        listOf(
            "test1.jpg" to "11111",
            "test1234.jpg" to "  ",
            "test15354.gif" to "22222",
            "t.png" to "comment",
            "33333.jpg" to "123",
            "4444444444444444.mpg" to "test",
            "5555555555555" to "",
            "test1.jpg" to "",
        )
    }
    var nameFilter by remember { mutableStateOf("") }
    var selected by remember { mutableStateOf(emptySet<Int>()) }
    val visible = files.indices.filter { files[it].first.contains(nameFilter, ignoreCase = true) }
    ScrollableExample {
        DemoSection("File list table") {
            Row(Modifier.fillMaxWidth().height(24.dp).background(look.colors.buttonBackground).border(1.dp, look.colors.border)) {
                Box(Modifier.weight(1.4f).padding(horizontal = 6.dp)) { JLabel("Name", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                Box(Modifier.weight(1f).padding(horizontal = 6.dp)) { JLabel("Comment", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
            }
            JScrollPane(Modifier.fillMaxWidth().height(180.dp), horizontalScrollBarPolicy = SwingScrollBarPolicy.Never, border = null) {
                Column(Modifier.fillMaxWidth()) {
                    visible.forEach { index ->
                        val item = files[index]
                        val extension = item.first.substringAfterLast('.', "").uppercase().ifEmpty { "FILE" }
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .height(26.dp)
                                .background(if (index in selected) look.colors.selectionBackground else Color.Transparent)
                                .clickable {
                                    selected = if (index in selected) selected - index else selected + index
                                },
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(Modifier.weight(1.4f).padding(horizontal = 6.dp), contentAlignment = Alignment.CenterStart) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        Modifier.size(26.dp, 16.dp).background(look.colors.controlBackground).border(1.dp, look.colors.border),
                                        contentAlignment = Alignment.Center,
                                    ) {
                                        JLabel(extension.take(4), fontSize = 8.sp, maxLines = 1)
                                    }
                                    Box(Modifier.width(6.dp))
                                    JLabel(item.first, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                }
                            }
                            Box(Modifier.weight(1f).padding(horizontal = 6.dp)) {
                                JLabel(item.second, fontSize = 11.sp, maxLines = 1)
                            }
                        }
                        Box(Modifier.fillMaxWidth().height(1.dp).background(look.colors.border))
                    }
                }
            }
            DemoRow {
                JTextField(nameFilter, { nameFilter = it }, Modifier.width(200.dp), placeholder = "Filter name")
                JButton("Clear selection", { selected = emptySet() })
            }
            HintText("Extension badges stand in for the file icons; clicking a row rubber-band-selects it.")
        }
        OutputBox("${selected.size} selected: ${selected.mapNotNull { files.getOrNull(it)?.first }.joinToString(", ")}")
    }
}

@Composable
fun TableHeaderFillerTip() {
    val look = LocalSwingLookAndFeel.current
    var widthPercent by remember { mutableIntStateOf(70) }
    val columnWidth = (360f * widthPercent / 100f / 3f).dp
    val fillerWidth = (360f - columnWidth.value * 3f).toInt().coerceAtLeast(0)
    ScrollableExample {
        DemoSection("Header filler") {
            Row(Modifier.fillMaxWidth().height(26.dp).border(1.dp, look.colors.border)) {
                listOf("String", "Integer", "Boolean").forEach { title ->
                    Box(
                        Modifier.width(columnWidth).fillMaxHeight().background(look.colors.buttonBackground).border(1.dp, look.colors.border).padding(horizontal = 6.dp),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        JLabel(title, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                }
                Box(
                    Modifier.weight(1f).fillMaxHeight().background(if (fillerWidth > 0) Color(0xFFDDEBF7) else Color.Transparent).border(1.dp, look.colors.border),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    if (fillerWidth > 0) {
                        Box(Modifier.padding(horizontal = 6.dp)) {
                            JLabel("filler ${fillerWidth}px", fontSize = 10.sp, maxLines = 1)
                        }
                    }
                }
            }
            (0 until 5).forEach { row ->
                Row(Modifier.fillMaxWidth().height(22.dp).border(1.dp, look.colors.border)) {
                    listOf("aaa", "12", "true").forEachIndexed { col, value ->
                        Box(Modifier.width(columnWidth).fillMaxHeight().padding(horizontal = 6.dp), contentAlignment = Alignment.CenterStart) {
                            JLabel(if (row == 0) value else "${value}$row", fontSize = 11.sp, maxLines = 1)
                        }
                    }
                    Box(Modifier.weight(1f).fillMaxHeight().background(if (fillerWidth > 0) Color(0x22DDEBF7) else Color.Transparent))
                }
            }
            JSlider(widthPercent, { widthPercent = it }, min = 30, max = 100, majorTickSpacing = 10, paintTicks = true)
            HintText("The filler header cell consumes the unused viewport width, even when the table uses AUTO_RESIZE_OFF.")
        }
        OutputBox("columns ${(widthPercent)}% of 360px, filler ${fillerWidth}px")
    }
}

@Composable
fun TableHeaderHeightTip() {
    val look = LocalSwingLookAndFeel.current
    var headerHeight by remember { mutableIntStateOf(32) }
    var columns by remember { mutableIntStateOf(3) }
    val titles = List(columns) { "C$it" }
    ScrollableExample {
        DemoSection("Override getPreferredSize()") {
            Row(Modifier.fillMaxWidth().height(headerHeight.dp).background(look.colors.buttonBackground).border(1.dp, look.colors.border)) {
                titles.forEach { title ->
                    Box(Modifier.weight(1f).fillMaxHeight().padding(horizontal = 6.dp), contentAlignment = Alignment.CenterStart) {
                        JLabel(title, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            (0 until 3).forEach { row ->
                G22Row(List(columns) { "r$row c$it" })
            }
        }
        DemoSection("Bad: JTableHeader#setPreferredSize(...)") {
            Box(Modifier.fillMaxWidth().height(32.dp).clipToBounds().border(1.dp, look.colors.border)) {
                Row(Modifier.width(180.dp).height(headerHeight.dp).background(look.colors.buttonBackground)) {
                    titles.forEach { title ->
                        Box(Modifier.width(60.dp).fillMaxHeight().padding(horizontal = 4.dp), contentAlignment = Alignment.CenterStart) {
                            JLabel(title, fontSize = 11.sp, maxLines = 1)
                        }
                    }
                }
            }
            HintText("A fixed preferred width clips the extra columns after addColumn; overriding the preferred height does not.")
        }
        DemoRow {
            JButton("addColumn", { if (columns < 6) columns += 1 })
            JSlider(headerHeight, { headerHeight = it }, min = 20, max = 48)
            JLabel("override ${columns}x${headerHeight} / bad ${columns}x32")
        }
    }
}

@Composable
fun TableHeaderRightAlignSortArrowTip() {
    val look = LocalSwingLookAndFeel.current
    val columns = listOf("String", "Integer", "Boolean")
    var sortColumn by remember { mutableIntStateOf(0) }
    var ascending by remember { mutableStateOf(true) }
    var rightAlign by remember { mutableStateOf(true) }
    val rows = g22SortRows(g22SampleRows, sortColumn, ascending)
    ScrollableExample {
        DemoSection("Right-aligned sort arrow") {
            Row(Modifier.fillMaxWidth().height(26.dp).background(look.colors.buttonBackground).border(1.dp, look.colors.border)) {
                columns.forEachIndexed { index, title ->
                    Row(
                        Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .clickable {
                                if (sortColumn == index) {
                                    ascending = !ascending
                                } else {
                                    sortColumn = index
                                    ascending = true
                                }
                            }
                            .padding(horizontal = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        val arrow = if (sortColumn == index) (if (ascending) "▲" else "▼") else ""
                        if (!rightAlign && arrow.isNotEmpty()) {
                            JLabel(arrow, fontSize = 10.sp)
                            Box(Modifier.width(4.dp))
                        }
                        JLabel(title, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                        if (rightAlign) {
                            Box(Modifier.weight(1f))
                            if (arrow.isNotEmpty()) JLabel(arrow, fontSize = 10.sp)
                        }
                    }
                }
            }
            rows.forEachIndexed { index, row ->
                G22Row(row, selected = index == 0)
            }
            JCheckBox("TableHeader.rightAlignSortArrow", rightAlign, { rightAlign = it })
            HintText("Toggle the property and click a header cell; the sort arrow jumps between the label and the trailing edge.")
        }
        OutputBox("sort ${columns[sortColumn]} ${if (ascending) "ascending" else "descending"}, rightAlign=$rightAlign")
    }
}

@Composable
fun TableHeaderRolloverSeparatorTip() {
    val look = LocalSwingLookAndFeel.current
    val titles = listOf("String", "Integer", "Boolean")
    var hovered by remember { mutableIntStateOf(-1) }
    ScrollableExample {
        DemoSection("Header rollover separator") {
            Row(Modifier.fillMaxWidth().height(28.dp).background(look.colors.buttonBackground).border(1.dp, look.colors.border)) {
                titles.forEachIndexed { index, title ->
                    val interaction = remember { MutableInteractionSource() }
                    val isHovered by interaction.collectIsHoveredAsState()
                    LaunchedEffect(isHovered) {
                        if (isHovered) hovered = index else if (hovered == index) hovered = -1
                    }
                    Row(
                        Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .hoverable(interaction)
                            .padding(horizontal = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        JLabel(title, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                        Box(Modifier.weight(1f))
                        if (index == hovered) {
                            Box(Modifier.width(2.dp).fillMaxHeight().background(look.colors.selectionBackground))
                        }
                    }
                }
            }
            (0 until 4).forEach { index ->
                G22Row(listOf("aaa", "${index + 1}", if (index % 2 == 0) "true" else "false"))
            }
            HintText("Hover a header cell to reveal the separator; the grid itself stays borderless.")
        }
        OutputBox(if (hovered < 0) "No header hovered" else "Separator shown after ${titles[hovered]} (column $hovered)")
    }
}

@Composable
fun TableHeaderTabAreaTip() {
    val look = LocalSwingLookAndFeel.current
    val tabs = listOf("111", "222", "333", "444")
    val sampleRoot = remember {
        JTreeNode("root", listOf(JTreeNode("1. Introduction"), JTreeNode("2. Chapter")))
    }
    var sampleExpanded by remember { mutableStateOf(g22AllNodes(sampleRoot)) }
    var buttonClicks by remember { mutableIntStateOf(0) }
    var selected by remember { mutableIntStateOf(0) }
    ScrollableExample {
        DemoSection("CardLayout + JTableHeader") {
            Row(Modifier.fillMaxWidth().height(30.dp).background(look.colors.buttonBackground).border(1.dp, look.colors.border)) {
                tabs.forEachIndexed { index, title ->
                    Box(
                        Modifier
                            .width(80.dp)
                            .fillMaxHeight()
                            .background(if (index == selected) look.colors.tabSelectedBackground else Color.Transparent)
                            .clickable { selected = index }
                            .border(1.dp, look.colors.border),
                        contentAlignment = Alignment.Center,
                    ) {
                        JLabel(title, fontSize = 11.sp, fontWeight = if (index == selected) FontWeight.Bold else null)
                    }
                }
                Box(Modifier.weight(1f).fillMaxHeight().background(look.colors.buttonBackground))
            }
            Box(Modifier.fillMaxWidth().height(170.dp).border(1.dp, look.colors.border)) {
                when (selected) {
                    0 -> JTree(
                        root = sampleRoot,
                        expandedNodes = sampleExpanded,
                        onExpandedChange = { sampleExpanded = it },
                    )
                    1 -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { JLabel("55555") }
                    2 -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { JLabel("66666") }
                    else -> Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        JButton("77777", { buttonClicks += 1 })
                    }
                }
            }
            HintText("The tab strip is painted where the table header would be, and a CardLayout swaps the page below it.")
        }
        OutputBox("Selected tab: ${tabs[selected]}${if (selected == 3) " | button clicks: $buttonClicks" else ""}")
    }
}

@Composable
fun TableHighlightRegexFilterTip() {
    val look = LocalSwingLookAndFeel.current
    val data = remember {
        listOf(
            listOf("aaa", "bb aa cc"),
            listOf("bbb", "def"),
            listOf("ccc abc aa ab bb ada eab ee", "xxx"),
            listOf("ddd aa abb bb", "cc bb aba"),
            listOf("cc bac bb bb aa abc e", "xxx"),
            listOf("ddd aa ab cab bb", "cc bab aab"),
        )
    }
    var pattern by remember { mutableStateOf("ab+") }
    val regex = runCatching { Regex(pattern.trim()) }.getOrNull()
    val invalid = pattern.isNotBlank() && regex == null
    val activeRegex = if (pattern.isBlank()) null else regex
    val filtered = if (pattern.isBlank()) data else data.filter { row -> regex != null && row.any { regex.containsMatchIn(it) } }
    ScrollableExample {
        DemoSection("Regex filter with highlight") {
            JTextField(pattern, { pattern = it }, Modifier.fillMaxWidth(), placeholder = "regex pattern")
            if (invalid) JLabel("Invalid regular expression", color = Color(0xFFC62828), fontSize = 11.sp)
            Row(Modifier.fillMaxWidth().height(24.dp).background(look.colors.buttonBackground).border(1.dp, look.colors.border)) {
                Box(Modifier.weight(1f).padding(horizontal = 6.dp)) { JLabel("A", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                Box(Modifier.weight(1f).padding(horizontal = 6.dp)) { JLabel("B", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
            }
            filtered.forEach { row ->
                Row(Modifier.fillMaxWidth().height(26.dp).border(1.dp, look.colors.border)) {
                    row.forEach { cell ->
                        Box(Modifier.weight(1f).fillMaxHeight().padding(horizontal = 6.dp), contentAlignment = Alignment.CenterStart) {
                            BasicText(
                                text = g22Highlight(cell, activeRegex),
                                style = TextStyle(color = look.colors.foreground, fontSize = 11.sp),
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
            HintText("RowFilter.regexFilter hides non-matching rows while the renderer highlights every match.")
        }
        OutputBox(if (invalid) "Pattern error" else "${filtered.size} of ${data.size} rows match")
    }
}

@Composable
fun TableModelEventTip() {
    val look = LocalSwingLookAndFeel.current
    val names = listOf("BBB", "AAA", "DDD", "CCC", "EEE", "GGG", "FFF", "HHH")
    var checked by remember { mutableStateOf(List(names.size) { it % 2 == 0 }) }
    var log by remember { mutableStateOf(listOf("Toggle a row check box.")) }
    val allChecked = checked.all { it }
    ScrollableExample {
        DemoSection("TableModelEvent") {
            Row(Modifier.fillMaxWidth().height(26.dp).background(look.colors.buttonBackground).border(1.dp, look.colors.border), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.weight(0.5f).fillMaxHeight(), contentAlignment = Alignment.Center) {
                    JCheckBox("", allChecked, { value ->
                        checked = List(names.size) { value }
                        log = (listOf(if (value) "header: select all rows" else "header: clear all rows") + log).take(5)
                    })
                }
                Box(Modifier.weight(1f).padding(horizontal = 6.dp)) { JLabel("Status", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                Box(Modifier.weight(1f).padding(horizontal = 6.dp)) { JLabel("String", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
            }
            names.forEachIndexed { index, name ->
                Row(Modifier.fillMaxWidth().height(24.dp).border(1.dp, look.colors.border), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.weight(0.5f), contentAlignment = Alignment.Center) {
                        JCheckBox("", checked[index], { value ->
                            checked = checked.toMutableList().also { it[index] = value }
                            log = (listOf("row $index ${if (value) "checked" else "unchecked"} ($name)") + log).take(5)
                        })
                    }
                    Box(Modifier.weight(1f).padding(horizontal = 6.dp)) { JLabel(if (checked[index]) "true" else "false", fontSize = 11.sp) }
                    Box(Modifier.weight(1f).padding(horizontal = 6.dp)) { JLabel(name, fontSize = 11.sp) }
                }
            }
            HintText("Every cell edit fires a TableModelEvent; the log keeps the five most recent updates.")
        }
        OutputBox(log.joinToString("\n"))
    }
}

@Composable
fun TableNextMatchKeyHandlerTip() {
    val look = LocalSwingLookAndFeel.current
    val names = listOf("aaa", "bbb", "aaa", "bbb", "abc", "Bbb")
    var prefix by remember { mutableStateOf("ab") }
    var matchIndex by remember { mutableIntStateOf(0) }
    val matches = names.indices.filter { names[it].startsWith(prefix, ignoreCase = true) }
    val selected = matches.getOrNull(matchIndex)
    fun nextMatch() {
        if (matches.isNotEmpty()) matchIndex = (matchIndex + 1) % matches.size
    }
    ScrollableExample {
        DemoSection("Next match key handler") {
            JTextField(prefix, { prefix = it; matchIndex = 0 }, Modifier.fillMaxWidth().onPreviewKeyEvent { event ->
                if (event.key == Key.Enter || event.key == Key.NumPadEnter) {
                    if (event.type == KeyEventType.KeyDown) nextMatch()
                    true
                } else false
            }, placeholder = "Type a prefix")
            Row(Modifier.fillMaxWidth().height(26.dp).background(look.colors.buttonBackground).border(1.dp, look.colors.border), verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.weight(1f).padding(horizontal = 6.dp)) { JLabel("String", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                Box(Modifier.weight(0.5f).padding(horizontal = 6.dp)) { JLabel("Match", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
            }
            names.forEachIndexed { index, name ->
                val isMatch = index in matches
                Row(
                    Modifier
                        .fillMaxWidth()
                        .height(24.dp)
                        .background(if (index == selected) look.colors.selectionBackground else Color.Transparent)
                        .clickable { if (isMatch) matchIndex = matches.indexOf(index) }
                        .border(1.dp, look.colors.border),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(Modifier.weight(1f).padding(horizontal = 6.dp)) { JLabel(name, fontSize = 11.sp) }
                    Box(Modifier.weight(0.5f).padding(horizontal = 6.dp)) { JLabel(if (isMatch) "yes" else "", fontSize = 11.sp) }
                }
            }
            DemoRow {
                JButton("Next match", ::nextMatch, enabled = matches.isNotEmpty())
                JLabel(if (matches.isEmpty()) "no match" else "${matchIndex + 1} / ${matches.size}")
            }
            HintText("Typing a prefix selects the first match; Enter/Next cycles through subsequent matches like the key handler.")
        }
        OutputBox("matches: ${matches.joinToString(", ")}")
    }
}

@Composable
fun TableOfContentsTreeTip() {
    val root = remember {
        JTreeNode(
            "root",
            listOf(
                JTreeNode("1. Introduction    1"),
                JTreeNode(
                    "2. Chapter    1",
                    listOf(
                        JTreeNode("2.1. Section    2"),
                        JTreeNode("2.2. Section    4"),
                        JTreeNode("2.3. Section    8"),
                    ),
                ),
                JTreeNode(
                    "3. Chapter    10",
                    listOf(
                        JTreeNode("ddd    12"),
                        JTreeNode("eee    24"),
                        JTreeNode("fff    38"),
                    ),
                ),
            ),
        )
    }
    var expanded by remember { mutableStateOf(g22AllNodes(root)) }
    var selected by remember { mutableStateOf<JTreeNode?>(root.children.firstOrNull()) }
    val page = selected?.label?.trim()?.substringAfterLast("    ")?.trim() ?: "-"
    ScrollableExample {
        DemoSection("Table of contents tree") {
            JScrollPane(Modifier.fillMaxWidth().height(190.dp), border = null) {
                JTree(
                    root = root,
                    selected = selected,
                    onSelectionChange = { selected = it },
                    expandedNodes = expanded,
                    onExpandedChange = { expanded = it },
                )
            }
            DemoRow {
                JButton("Expand all", { expanded = g22AllNodes(root) })
                JButton("Collapse chapters", { expanded = setOf(root) })
            }
            HintText("The entry label is right-padded with its page number, so the tree reads like a table of contents.")
        }
        OutputBox("selected: ${selected?.label ?: "none"} | page $page")
    }
}

@Composable
fun TablePaginationTip() {
    val total = 2016
    val perPageOptions = listOf(10, 25, 50)
    var perPageIndex by remember { mutableIntStateOf(1) }
    var page by remember { mutableIntStateOf(1) }
    val perPage = perPageOptions[perPageIndex]
    val pageCount = (total + perPage - 1) / perPage
    val safePage = page.coerceIn(1, pageCount)
    var pageText by remember(safePage, perPageIndex) { mutableStateOf(safePage.toString()) }
    val start = (safePage - 1) * perPage
    val end = (start + perPage).coerceAtMost(total)
    val rows = (start until end).map { index ->
        listOf("${index + 1}", "Test: ${index + 1}", if ((index + 1) % 2 == 0) "" else "comment...")
    }
    val firstLink = (safePage - 2).coerceAtLeast(1)
    val lastLink = (firstLink + 4).coerceAtMost(pageCount)
    ScrollableExample {
        DemoSection("Table pagination") {
            DemoRow {
                JLabel("items", fontSize = 11.sp)
                JComboBox(perPageOptions.map { "$it" }, perPageIndex, { perPageIndex = it; page = 1 }, Modifier.width(70.dp))
                JButton("|<", { page = 1 }, enabled = safePage > 1)
                JButton("<", { page = safePage - 1 }, enabled = safePage > 1)
                JTextField(pageText, { value ->
                    if (value.isEmpty()) pageText = ""
                    else value.toIntOrNull()?.let { number ->
                        page = number.coerceIn(1, pageCount)
                        pageText = page.toString()
                    }
                }, Modifier.width(52.dp).onFocusChanged { if (!it.hasFocus) pageText = safePage.toString() })
                JLabel("/ $pageCount", fontSize = 11.sp)
                JButton(">", { page = safePage + 1 }, enabled = safePage < pageCount)
                JButton(">|", { page = pageCount }, enabled = safePage < pageCount)
            }
            DemoRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                (firstLink..lastLink).forEach { link ->
                    JButton(link.toString(), {
                        page = link
                    }, minWidth = if (link == safePage) 42.dp else 34.dp)
                }
            }
            JScrollPane(Modifier.fillMaxWidth().height(200.dp), border = null) {
                JTable(
                    columns = listOf(JTableColumn("Year"), JTableColumn("String"), JTableColumn("Comment")),
                    rows = rows,
                )
            }
            HintText("A RowFilter on the model identifier keeps each page stable even after sorting.")
        }
        OutputBox("rows ${if (total == 0) 0 else start + 1}-$end of $total, page $safePage / $pageCount")
    }
}

@Composable
fun TableRowHeaderTip() {
    val look = LocalSwingLookAndFeel.current
    val rows = listOf(
        listOf("Name 1", "comment"),
        listOf("Name 2", "test"),
        listOf("Name d", "ee"),
        listOf("Name c", "test cc"),
        listOf("Name b", "test bb"),
        listOf("Name a", "ff"),
        listOf("Name 0", "test aa"),
        listOf("Name 0", "gg"),
    )
    var selectedRows by remember { mutableStateOf(emptySet<Int>()) }
    var selectedColumn by remember { mutableIntStateOf(-1) }
    ScrollableExample {
        DemoSection("Row header") {
            Row(Modifier.fillMaxWidth().height(26.dp).background(look.colors.buttonBackground).border(1.dp, look.colors.border)) {
                Box(Modifier.width(38.dp).fillMaxHeight(), contentAlignment = Alignment.Center) { JLabel("#", fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                listOf("Name", "Comment").forEachIndexed { column, title ->
                    Box(
                        Modifier.weight(1f).fillMaxHeight().clickable {
                            selectedColumn = column
                            selectedRows = rows.indices.toSet()
                        }.padding(horizontal = 6.dp),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        JLabel(title, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
            rows.forEachIndexed { index, row ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .height(24.dp)
                        .background(if (index in selectedRows) look.colors.selectionBackground else Color.Transparent)
                        .border(1.dp, look.colors.border),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        Modifier.width(38.dp).fillMaxHeight().clickable {
                            selectedRows = if (index in selectedRows) selectedRows - index else selectedRows + index
                            selectedColumn = -1
                        },
                        contentAlignment = Alignment.Center,
                    ) {
                        JLabel("${index + 1}", fontSize = 11.sp)
                    }
                    row.forEach { cell ->
                        Box(Modifier.weight(1f).padding(horizontal = 6.dp)) { JLabel(cell, fontSize = 11.sp, maxLines = 1) }
                    }
                }
            }
            DemoRow {
                JButton("Clear", { selectedRows = emptySet(); selectedColumn = -1 })
                JLabel(if (selectedColumn < 0) "${selectedRows.size} row(s)" else "whole column $selectedColumn")
            }
            HintText("The row-number gutter scrolls with the table; clicking a column header selects the whole column.")
        }
        OutputBox("selected rows: ${selectedRows.sorted().joinToString(", ")}")
    }
}

@Composable
fun TableRowItemCheckBoxesTip() {
    val look = LocalSwingLookAndFeel.current
    val names = listOf("aaa", "bbb", "CCC", "DDD")
    var checks by remember { mutableStateOf(List(names.size) { false }) }
    ScrollableExample {
        DemoSection("Plain model column") {
            JTable(
                columns = listOf(JTableColumn("String"), JTableColumn("Integer"), JTableColumn("CheckBox")),
                rows = names.mapIndexed { index, name -> listOf(name, "${listOf(12, 5, 92, 0)[index]}", "false") },
            )
            HintText("A Boolean-typed model column renders as text unless a check-box renderer/editor is installed.")
        }
        DemoSection("Check box cells") {
            Row(Modifier.fillMaxWidth().height(26.dp).background(look.colors.buttonBackground).border(1.dp, look.colors.border)) {
                listOf("String", "Integer", "CheckBox").forEach { title ->
                    Box(Modifier.weight(1f).padding(horizontal = 6.dp)) { JLabel(title, fontSize = 11.sp, fontWeight = FontWeight.Bold) }
                }
            }
            names.forEachIndexed { index, name ->
                Row(Modifier.fillMaxWidth().height(26.dp).border(1.dp, look.colors.border), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.weight(1f).padding(horizontal = 6.dp)) { JLabel(name, fontSize = 11.sp) }
                    Box(Modifier.weight(1f).padding(horizontal = 6.dp)) { JLabel("${listOf(12, 5, 92, 0)[index]}", fontSize = 11.sp) }
                    Box(Modifier.weight(1f).padding(horizontal = 6.dp)) {
                        JCheckBox("", checks[index], { value ->
                            checks = checks.toMutableList().also { it[index] = value }
                        })
                    }
                }
            }
        }
        OutputBox("checked: ${names.filterIndexed { index, _ -> checks[index] }.joinToString(", ").ifEmpty { "none" }}")
    }
}

@Composable
fun TableRowSorterTip() {
    val look = LocalSwingLookAndFeel.current
    var sortColumn by remember { mutableStateOf<Int?>(null) }
    var ascending by remember { mutableStateOf(true) }
    var sortableSecond by remember { mutableStateOf(true) }
    var message by remember { mutableStateOf("Click a column header to sort.") }
    val rows = if (sortColumn == null) g22SampleRows else g22SortRows(g22SampleRows, sortColumn!!, ascending)
    ScrollableExample {
        DemoSection("TableRowSorter") {
            Row(Modifier.fillMaxWidth().height(26.dp).background(look.colors.buttonBackground).border(1.dp, look.colors.border)) {
                listOf("String", "Integer", "Boolean").forEachIndexed { index, title ->
                    Row(
                        Modifier.weight(1f).fillMaxHeight().clickable {
                            if (index == 1 && !sortableSecond) {
                                message = "Column 1 is not sortable"
                            } else if (sortColumn == index) {
                                ascending = !ascending
                                message = "$title ${if (ascending) "ascending" else "descending"}"
                            } else {
                                sortColumn = index
                                ascending = true
                                message = "$title ascending"
                            }
                        }.padding(horizontal = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        JLabel(title, fontSize = 11.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                        if (sortColumn == index) {
                            Box(Modifier.weight(1f))
                            JLabel(if (ascending) "▲" else "▼", fontSize = 10.sp)
                        }
                    }
                }
            }
            rows.forEach { row -> G22Row(row) }
            DemoRow {
                JCheckBox("Sortable(1, false)", !sortableSecond, { sortableSecond = !it })
                JButton("clear SortKeys", { sortColumn = null; message = "sort keys cleared" })
            }
            HintText("Disabling column 1 makes clicks report that the column is unsortable; clearing sortKeys restores model order.")
        }
        OutputBox(message)
    }
}

@Composable
fun TableScrollOnTouchScreenTip() {
    val look = LocalSwingLookAndFeel.current
    val rows = remember { (0 until 120).map { index -> listOf("Java Swing", "$index", if (index % 2 == 0) "true" else "false") } }
    var touchMode by remember { mutableStateOf(true) }
    val rowHeight = if (touchMode) 34.dp else 22.dp
    ScrollableExample {
        DemoSection("Touch screen scrolling") {
            JScrollPane(Modifier.fillMaxWidth().height(210.dp), border = null) {
                Column(Modifier.fillMaxWidth()) {
                    G22HeaderPlain(listOf("String", "Integer", "Boolean"))
                    rows.forEach { row -> G22Row(row, height = rowHeight) }
                }
            }
            JCheckBox("Touch mode (larger rows)", touchMode, { touchMode = it })
            HintText("Touch mode widens the target row height; the 1000-row model is truncated to 120 rows for the gallery.")
        }
        OutputBox("row height ${if (touchMode) 34 else 22}px, ${rows.size} rows")
    }
}

@Composable
fun TableScrollPaneBorderTip() {
    var showBorder by remember { mutableStateOf(true) }
    ScrollableExample {
        DemoSection("Table.scrollPaneBorder") {
            JScrollPane(
                Modifier.fillMaxWidth().height(190.dp),
                border = if (showBorder) SwingBorder.Line(Color(0xFF1565C0), 3.dp) else null,
            ) {
                JTable(
                    columns = listOf(JTableColumn("C0"), JTableColumn("C1"), JTableColumn("C2")),
                    rows = List(15) { row -> List(3) { col -> "${row * 3 + col}" } },
                )
            }
            JCheckBox("Table.scrollPaneBorder", showBorder, { showBorder = it })
            HintText("The look-and-feel border is swapped for an empty border by changing the scroll pane border.")
        }
    }
}

@Composable
fun TableScrollPaneCornerComponentTip() {
    val look = LocalSwingLookAndFeel.current
    var wide by remember { mutableStateOf(true) }
    val columnWidth = if (wide) 170.dp else 100.dp
    ScrollableExample {
        DemoSection("Scroll pane corner component") {
            Box(Modifier.fillMaxWidth().height(170.dp).border(1.dp, look.colors.border)) {
                Column(Modifier.fillMaxSize()) {
                    Box(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())) {
                        Column {
                            Row(Modifier.height(26.dp).background(look.colors.buttonBackground)) {
                                List(3) { index ->
                                    Box(Modifier.width(columnWidth).fillMaxHeight().border(1.dp, look.colors.border).padding(horizontal = 6.dp), contentAlignment = Alignment.CenterStart) {
                                        JLabel("Column$index", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                            (0 until 5).forEach { row ->
                                Row(Modifier.height(24.dp)) {
                                    List(3) { col ->
                                        Box(Modifier.width(columnWidth).fillMaxHeight().border(1.dp, look.colors.border).padding(horizontal = 6.dp), contentAlignment = Alignment.CenterStart) {
                                            JLabel("r$row c$col", fontSize = 11.sp, maxLines = 1)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                if (wide) {
                    Box(
                        Modifier.align(Alignment.TopEnd).size(24.dp).background(look.colors.buttonBackground).border(1.dp, look.colors.border),
                        contentAlignment = Alignment.Center,
                    ) {
                        JLabel("⌗", fontSize = 11.sp)
                    }
                }
            }
            JCheckBox("Columns overflow the viewport", wide, { wide = it })
            HintText("The upper-right corner is only visible while the table's preferred width exceeds the viewport.")
        }
        OutputBox(if (wide) "corner visible: preferred width > viewport" else "corner hidden: rows fit the viewport")
    }
}

@Composable
fun TableShowGridTip() {
    var horizontal by remember { mutableStateOf(true) }
    var vertical by remember { mutableStateOf(true) }
    ScrollableExample {
        DemoSection("Show grid") {
            JTable(
                columns = listOf(JTableColumn("String"), JTableColumn("Integer"), JTableColumn("Boolean")),
                rows = g22SampleRows,
                showHorizontalLines = horizontal,
                showVerticalLines = vertical,
            )
            DemoRow {
                JCheckBox("showHorizontalLines", horizontal, { horizontal = it })
                JCheckBox("showVerticalLines", vertical, { vertical = it })
            }
            HintText("Both JTable grid flags are toggled independently; the header and row background stay unchanged.")
        }
        OutputBox("horizontal=$horizontal, vertical=$vertical")
    }
}

@Composable
fun TableSortActionMapTip() {
    val look = LocalSwingLookAndFeel.current
    var sortColumn by remember { mutableIntStateOf(0) }
    var ascending by remember { mutableStateOf(true) }
    var sorted by remember { mutableStateOf(true) }
    var message by remember { mutableStateOf("ctrl UP → ascendant") }
    val rows = if (sorted) g22SortRows(g22SampleRows, sortColumn, ascending) else g22SampleRows
    ScrollableExample {
        DemoSection("Sort action map") {
            Row(Modifier.fillMaxWidth().height(26.dp).background(look.colors.buttonBackground).border(1.dp, look.colors.border)) {
                listOf("String", "Integer", "Boolean").forEachIndexed { index, title ->
                    Row(
                        Modifier.weight(1f).fillMaxHeight().clickable { sortColumn = index; ascending = true; sorted = true }.padding(horizontal = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        JLabel(title, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        if (sorted && sortColumn == index) {
                            Box(Modifier.weight(1f))
                            JLabel(if (ascending) "▲" else "▼", fontSize = 10.sp)
                        }
                    }
                }
            }
            rows.forEach { row -> G22Row(row) }
            DemoRow {
                JButton("ctrl UP ascendant", { sorted = true; ascending = true; message = "ascendant ctrl UP" })
                JButton("ctrl DOWN descendant", { sorted = true; ascending = false; message = "descendant ctrl DOWN" })
                JButton("F9 unsorted", { sorted = false; message = "unsorted F9" })
            }
            HintText("Keystrokes are mapped to named table/header actions; the buttons invoke the same sort actions.")
        }
        OutputBox("column ${listOf("String", "Integer", "Boolean")[sortColumn]} — $message")
    }
}

@Composable
fun TableSortIconTip() {
    val look = LocalSwingLookAndFeel.current
    val iconStyles = listOf("DEFAULT", "TRIANGLE", "CHEVRON")
    var iconStyle by remember { mutableIntStateOf(0) }
    var sortColumn by remember { mutableIntStateOf(0) }
    var ascending by remember { mutableStateOf(true) }
    var sorted by remember { mutableStateOf(true) }
    val arrows = when (iconStyle) {
        0 -> "▲" to "▼"
        1 -> "△" to "▽"
        else -> "⌃" to "⌄"
    }
    val rows = g22SortRows(g22SampleRows, sortColumn, ascending)
    val sortLabel = if (!sorted) {
        "unsorted"
    } else {
        "${listOf("String", "Integer", "Boolean")[sortColumn]} ${if (ascending) "ascending" else "descending"}"
    }
    ScrollableExample {
        DemoSection("Sort icon") {
            DemoRow {
                iconStyles.forEachIndexed { index, label ->
                    JRadioButton(label, iconStyle == index, { if (it) iconStyle = index })
                }
            }
            Row(Modifier.fillMaxWidth().height(26.dp).background(look.colors.buttonBackground).border(1.dp, look.colors.border)) {
                listOf("String", "Integer", "Boolean").forEachIndexed { index, title ->
                    Row(
                        Modifier.weight(1f).fillMaxHeight().clickable {
                            sorted = true
                            if (sortColumn == index) ascending = !ascending else { sortColumn = index; ascending = true }
                        }.padding(horizontal = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        JLabel(title, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        if (sorted && sortColumn == index) {
                            Box(Modifier.weight(1f))
                            JLabel(if (ascending) arrows.first else arrows.second, fontSize = 11.sp)
                        }
                    }
                }
            }
            rows.forEach { row -> G22Row(row) }
            JButton("clear SortKeys", { sorted = false })
            HintText("The ascending and descending icon resources are swapped per radio choice; click a header to flip the arrow.")
        }
        OutputBox("icon=$iconStyle, $sortLabel")
    }
}

@Composable
fun TableSorterTip() {
    val look = LocalSwingLookAndFeel.current
    var legacy by remember { mutableStateOf(true) }
    var sortColumn by remember { mutableIntStateOf(0) }
    var ascending by remember { mutableStateOf(true) }
    val sorted = if (legacy) {
        val result = g22SampleRows.sortedWith(compareBy({ it[sortColumn].lowercase() }))
        if (ascending) result else result.reversed()
    } else {
        g22SortRows(g22SampleRows, sortColumn, ascending)
    }
    ScrollableExample {
        DemoSection("TableSorter") {
            Row(Modifier.fillMaxWidth().height(26.dp).background(look.colors.buttonBackground).border(1.dp, look.colors.border)) {
                listOf("String", "Integer", "Boolean").forEachIndexed { index, title ->
                    Row(
                        Modifier.weight(1f).fillMaxHeight().clickable {
                            if (sortColumn == index) ascending = !ascending else { sortColumn = index; ascending = true }
                        }.padding(horizontal = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        JLabel(title, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        if (sortColumn == index) {
                            Box(Modifier.weight(1f))
                            JLabel(if (ascending) "▲" else "▼", fontSize = 10.sp)
                        }
                    }
                }
            }
            sorted.forEach { row -> G22Row(row) }
            JCheckBox("Legacy TableSorter (case-insensitive)", legacy, { legacy = it })
            HintText("The legacy sorter is installed on the header after updateUI; its comparator ignores letter case.")
        }
        OutputBox("sorter=${if (legacy) "TableSorter" else "TableRowSorter"}, order=${if (ascending) "asc" else "desc"}")
    }
}

private val g22Months = listOf(
    Triple("January 2024", 31, 1),
    Triple("February 2024", 29, 4),
    Triple("March 2024", 31, 5),
    Triple("April 2024", 30, 1),
    Triple("May 2024", 31, 3),
    Triple("June 2024", 30, 6),
    Triple("July 2024", 31, 1),
    Triple("August 2024", 31, 4),
    Triple("September 2024", 30, 0),
    Triple("October 2024", 31, 2),
    Triple("November 2024", 30, 5),
    Triple("December 2024", 31, 0),
)

@Composable
fun TableWithRoundedCornersTip() {
    val look = LocalSwingLookAndFeel.current
    var monthIndex by remember { mutableIntStateOf(0) }
    val (monthName, days, start) = g22Months[monthIndex]
    ScrollableExample {
        DemoSection("Table with rounded corners") {
            DemoRow {
                JButton("<", { monthIndex = (monthIndex + 11) % 12 })
                Box(Modifier.weight(1f), contentAlignment = Alignment.Center) { JLabel(monthName, fontWeight = FontWeight.Bold) }
                JButton(">", { monthIndex = (monthIndex + 1) % 12 })
            }
            Box(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .background(look.colors.fieldBackground)
                    .border(2.dp, look.colors.border, RoundedCornerShape(12.dp)),
            ) {
                Column {
                    Row(Modifier.fillMaxWidth().height(24.dp).background(look.colors.buttonBackground)) {
                        listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat").forEach { label ->
                            Box(Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.Center) {
                                JLabel(label, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    (0 until 6).forEach { week ->
                        Row(Modifier.fillMaxWidth().height(26.dp)) {
                            (0 until 7).forEach { weekday ->
                                val day = week * 7 + weekday - start + 1
                                Box(
                                    Modifier.weight(1f).fillMaxHeight().border(1.dp, look.colors.border),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    if (day in 1..days) JLabel("$day", fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
            }
            HintText("A rounded, clipped container wraps the month grid, reproducing the custom scroll-pane corners.")
        }
        OutputBox("$monthName: $days days, starts on ${listOf("Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday")[start]}")
    }
}

@Composable
fun TagInputPanelTip() {
    val look = LocalSwingLookAndFeel.current
    var tags by remember { mutableStateOf(listOf("Java", "Swing")) }
    var draft by remember { mutableStateOf("") }
    fun addTag() {
        val value = draft.trim()
        if (value.isNotEmpty() && value !in tags) tags = tags + value
        draft = ""
    }
    ScrollableExample {
        DemoSection("Tag input panel") {
            Row(Modifier.fillMaxWidth().border(1.dp, look.colors.border).padding(6.dp), verticalAlignment = Alignment.CenterVertically) {
                if (tags.isEmpty()) {
                    JLabel("no tags", fontSize = 11.sp)
                } else {
                    tags.forEach { tag ->
                        Row(
                            Modifier
                                .padding(end = 4.dp)
                                .background(look.colors.controlBackground)
                                .border(1.dp, look.colors.border)
                                .padding(horizontal = 6.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            JLabel(tag, fontSize = 11.sp)
                            Box(Modifier.width(4.dp))
                            Box(Modifier.clickable { tags = tags - tag }) { JLabel("×", fontSize = 11.sp) }
                        }
                    }
                }
            }
            DemoRow {
                JTextField(draft, { draft = it }, Modifier.weight(1f), placeholder = "New tag")
                JButton("Add", { addTag() })
            }
            HintText("Container add/remove events are mirrored in the output; duplicate tags are ignored.")
        }
        OutputBox(tags.joinToString(", "))
    }
}

private data class G22PendingEdit(val row: Int, val column: Int, val value: String)

@Composable
fun TerminateEditTip() {
    val look = LocalSwingLookAndFeel.current
    var data by remember {
        mutableStateOf(listOf(listOf("aaa", "12"), listOf("bbb", "5"), listOf("CCC", "92"), listOf("DDD", "0")))
    }
    var selectedRow by remember { mutableIntStateOf(0) }
    var selectedColumn by remember { mutableIntStateOf(0) }
    var draft by remember { mutableStateOf("") }
    var pending by remember { mutableStateOf<G22PendingEdit?>(null) }
    var focusLost by remember { mutableStateOf(true) }
    var headerPress by remember { mutableStateOf(true) }
    var autoResize by remember { mutableIntStateOf(0) }
    var log by remember { mutableStateOf(listOf("Edit a cell or start a pending edit.")) }
    val modes = listOf("AUTO_RESIZE_OFF", "NEXT_COLUMN", "SUBSEQUENT_COLUMNS", "LAST_COLUMN")
    fun commit(edit: G22PendingEdit, reason: String) {
        data = data.toMutableList().also { rows ->
            rows[edit.row] = rows[edit.row].toMutableList().also { it[edit.column] = edit.value }
        }
        log = (listOf("$reason: (${edit.row}, ${edit.column}) = ${edit.value}") + log).take(5)
        pending = null
    }
    ScrollableExample {
        DemoSection("Terminate edit") {
            JScrollPane(Modifier.fillMaxWidth().height(150.dp), border = null) {
                JTable(
                    columns = listOf(JTableColumn("String"), JTableColumn("Integer")),
                    rows = data,
                    selectedRow = selectedRow,
                    onSelectedRowChange = { selectedRow = it ?: selectedRow },
                    editableCells = true,
                    onCellEdit = { row, column, value ->
                        data = data.toMutableList().also { rows ->
                            rows[row] = rows[row].toMutableList().also { it[column] = value }
                        }
                        log = (listOf("cell editor committed ($row, $column) = $value") + log).take(5)
                    },
                )
            }
            DemoRow {
                JTextField(draft, { draft = it }, Modifier.width(120.dp), placeholder = "value")
                JComboBox(listOf("column 0", "column 1"), selectedColumn, { selectedColumn = it }, Modifier.width(100.dp))
                JButton("Start edit", { pending = G22PendingEdit(selectedRow, selectedColumn, draft) })
            }
            DemoRow {
                JButton("Focus lost", {
                    val value = pending
                    if (value == null) log = (listOf("no pending edit") + log).take(5)
                    else if (focusLost) commit(value, "focusLost stop") else log = (listOf("focus lost, edit still open") + log).take(5)
                })
                JButton("Press table header", {
                    val value = pending
                    if (value == null) log = (listOf("no pending edit") + log).take(5)
                    else if (headerPress) commit(value, "header stop") else log = (listOf("header pressed, edit still open") + log).take(5)
                })
            }
            DemoRow {
                JCheckBox("DefaultCellEditor:focusLost", focusLost, { focusLost = it })
                JCheckBox("TableHeader:mousePressed", headerPress, { headerPress = it })
            }
            JComboBox(modes, autoResize, { autoResize = it }, Modifier.width(190.dp))
            HintText("A pending edit is committed only when the configured termination trigger is enabled.")
        }
        OutputBox(log.joinToString("\n") + "\npending=${pending?.value ?: "none"}, mode=${modes[autoResize]}")
    }
}

@Composable
fun TextAreaOutputStreamTip() {
    var log by remember { mutableStateOf("INFO: test, TEST\n") }
    var input by remember { mutableStateOf("aaa") }
    fun append(message: String) {
        log += "INFO: $message\n"
    }
    ScrollableExample {
        DemoSection("Text area output stream") {
            JScrollPane(Modifier.fillMaxWidth().height(190.dp), border = null) {
                JTextArea(log, {}, rows = 9, editable = false)
            }
            DemoRow {
                JTextField(input, { input = it }, Modifier.weight(1f), placeholder = "Log message")
                JButton("Enter", { append(input.ifBlank { "aaa" }) })
                JButton("Clear", { log = "" })
            }
            HintText("A TextAreaOutputStream appends each logger record to the read-only text area.")
        }
    }
}

@Composable
fun TextAttributeTip() {
    val look = LocalSwingLookAndFeel.current
    val styles = listOf("None", "Underline", "LineThrough")
    var styleIndex by remember { mutableIntStateOf(1) }
    var size by remember { mutableIntStateOf(16) }
    val decoration = when (styleIndex) {
        1 -> androidx.compose.ui.text.style.TextDecoration.Underline
        2 -> androidx.compose.ui.text.style.TextDecoration.LineThrough
        else -> null
    }
    val text = "0123456789"
    ScrollableExample {
        DemoSection("TextAttribute") {
            listOf("JTextField default", "16f derived font", "TextLayout preview").forEachIndexed { index, label ->
                Row(Modifier.fillMaxWidth().border(1.dp, look.colors.border).padding(4.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.weight(1f)) { JLabel(label, fontSize = 10.sp) }
                    BasicText(
                        text = text,
                        style = TextStyle(
                            color = look.colors.foreground,
                            fontSize = (size + index * 2).sp,
                            textDecoration = decoration,
                        ),
                    )
                }
            }
            JComboBox(styles, styleIndex, { styleIndex = it }, Modifier.width(150.dp))
            JSlider(size, { size = it }, min = 8, max = 28, majorTickSpacing = 4, paintTicks = true)
            JLabel("$text / $text", fontSize = size.sp)
            HintText("TextAttribute.UNDERLINE is mapped to a text decoration applied on top of the derived font size.")
        }
        OutputBox("size=${size + 2}sp, underline=${styles[styleIndex]}")
    }
}

@Composable
fun TextComponentMouseListenerTip() {
    val look = LocalSwingLookAndFeel.current
    val text = "AAA BBB CCC\nAAa bbb cCC aa1111111111111111 bb2 cc3\naa bb cc\n11 22 33"
    val words = remember { text.split(Regex("\\s+")).filter { it.isNotEmpty() } }
    var clicked by remember { mutableStateOf("(none)") }
    ScrollableExample {
        DemoSection("Text component mouse listener") {
            Row(Modifier.fillMaxWidth().height(190.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(Modifier.weight(1f).fillMaxHeight().border(1.dp, look.colors.border).padding(4.dp)) {
                    Column {
                        JLabel("Default", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        BasicText(text, style = TextStyle(color = look.colors.foreground, fontSize = 11.sp))
                    }
                }
                Box(Modifier.weight(1f).fillMaxHeight().border(1.dp, look.colors.border).padding(4.dp)) {
                    Column {
                        JLabel("MouseListener", fontSize = 10.sp, fontWeight = FontWeight.Bold)
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            words.chunked(4).forEach { line ->
                                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                                    line.forEach { word ->
                                        Box(
                                            Modifier
                                                .background(if (clicked == word) look.colors.selectionBackground else Color.Transparent)
                                                .clickable { clicked = word }
                                                .padding(1.dp),
                                        ) {
                                            JLabel(word, fontSize = 11.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
            HintText("Clicking a word mimics the popup word selection installed by the mouse listener.")
        }
        OutputBox("selected word: $clicked")
    }
}

@Composable
fun TextFieldCaretScrollSpanTip() {
    var text by remember { mutableStateOf(List(10) { "1234567890" }.joinToString(" ")) }
    var hint by remember { mutableStateOf("Both fields show the same text.") }
    ScrollableExample {
        DemoSection("Caret scroll span") {
            listOf("LookAndFeel Default" to TextAlign.Start, "DefaultCaret" to TextAlign.Center, "HorizontalScrollCaret" to TextAlign.End).forEach { (label, alignment) ->
                Column(Modifier.fillMaxWidth().border(1.dp, LocalSwingLookAndFeel.current.colors.border).padding(4.dp)) {
                    JLabel(label, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                    JTextField(text, { text = it; hint = "caret span recalculated (${it.length} chars)" }, Modifier.fillMaxWidth(), horizontalAlignment = alignment)
                }
            }
            DemoRow {
                JButton("Insert at end", { text = text + "▮"; hint = "caret keep-visible request sent" })
                JButton("Reset", { text = List(10) { "1234567890" }.joinToString(" "); hint = "text reset" })
            }
            HintText("Overriding DefaultCaret#adjustVisibility keeps the caret inside the visible span; the alignments show the different scroll targets.")
        }
        OutputBox(hint)
    }
}

@Composable
fun TextFieldOnReadOnlyTextPaneTip() {
    val look = LocalSwingLookAndFeel.current
    val questions = listOf(111, 222, 333, 444, 555, 666, 777, 888, 999)
    var answers by remember { mutableStateOf(List(questions.size) { "" }) }
    var checked by remember { mutableStateOf(false) }
    ScrollableExample {
        DemoSection("Fields on a read-only text pane") {
            JScrollPane(Modifier.fillMaxWidth().height(230.dp), border = null) {
                Column(Modifier.fillMaxWidth().padding(6.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    JLabel("Read-only text pane with embedded text fields:", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    questions.forEachIndexed { index, numerator ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            JLabel("$numerator / 37 = ", fontSize = 12.sp)
                            JTextField(
                                answers[index],
                                { value -> answers = answers.toMutableList().also { it[index] = value }; checked = false },
                                Modifier.width(70.dp),
                            )
                            if (checked) {
                                Box(Modifier.width(6.dp))
                                val correct = answers[index].trim().toIntOrNull() == numerator / 37
                                JLabel(if (correct) "✓" else "✗", fontSize = 12.sp, color = if (correct) Color(0xFF2E7D32) else Color(0xFFC62828))
                            }
                        }
                    }
                }
            }
            DemoRow {
                JButton("Check answers", { checked = true })
                JButton("Clear", { answers = List(questions.size) { "" }; checked = false })
            }
            HintText("Each answer field is inserted as a component into the non-editable text pane and is vertically baseline-aligned.")
        }
        OutputBox(
            if (!checked) "answers pending" else "${questions.indices.count { answers[it].trim().toIntOrNull() == questions[it] / 37 }} / ${questions.size} correct",
        )
    }
}

@Composable
fun TextLayoutTip() {
    val look = LocalSwingLookAndFeel.current
    val measurer = rememberTextMeasurer()
    var fontSize by remember { mutableIntStateOf(20) }
    var spacing by remember { mutableIntStateOf(4) }
    ScrollableExample {
        DemoSection("TextLayout / GlyphVector") {
            Row(Modifier.fillMaxWidth().height(210.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Canvas(
                    Modifier.weight(1f).fillMaxHeight().background(Color.White).border(1.dp, look.colors.border),
                ) {
                    val layout = measurer.measure(
                        text = "TextLayout\nGlyphVector",
                        style = TextStyle(color = Color.Black, fontSize = fontSize.sp, letterSpacing = spacing.sp, lineHeight = (fontSize + 8).sp),
                        density = this,
                    )
                    drawText(layout, topLeft = Offset(8.dp.toPx(), 8.dp.toPx()))
                }
                Canvas(
                    Modifier.weight(1f).fillMaxHeight().background(Color.White).border(1.dp, look.colors.border),
                ) {
                    var x = 8.dp.toPx()
                    val y = 30.dp.toPx()
                    "TextLayout".forEach { character ->
                        val glyph = measurer.measure(
                            text = character.toString(),
                            style = TextStyle(color = Color.Black, fontSize = fontSize.sp),
                            density = this,
                        )
                        drawText(glyph, topLeft = Offset(x, y))
                        drawRect(
                            color = Color(0xFF1565C0),
                            topLeft = Offset(x, y),
                            size = Size(glyph.size.width.toFloat(), glyph.size.height.toFloat()),
                            style = Stroke(1f),
                        )
                        x += glyph.size.width + spacing.dp.toPx()
                    }
                }
            }
            JSlider(fontSize, { fontSize = it }, min = 10, max = 32)
            JSlider(spacing, { spacing = it }, min = 0, max = 12)
            HintText("Left: TextLayout line metrics. Right: one glyph box per character from the GlyphVector.")
        }
        OutputBox("fontSize=${fontSize}sp, letterSpacing=${spacing}sp")
    }
}

@Composable
fun TextOnPathTip() {
    val look = LocalSwingLookAndFeel.current
    val measurer = rememberTextMeasurer()
    var radius by remember { mutableIntStateOf(80) }
    val text = "protected void paint"
    ScrollableExample {
        DemoSection("Text on path") {
            Canvas(
                Modifier.fillMaxWidth().height(230.dp).background(Color.White).border(1.dp, look.colors.border),
            ) {
                val center = Offset(size.width / 2f, size.height * 0.82f)
                val r = radius.dp.toPx().coerceAtMost(size.width * 0.42f)
                drawArc(
                    color = Color(0xFFD32F2F),
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = Offset(center.x - r, center.y - r),
                    size = Size(r * 2f, r * 2f),
                    style = Stroke(2f),
                )
                text.forEachIndexed { index, character ->
                    val fraction = if (text.length <= 1) 0.5f else index / (text.length - 1f)
                    val theta = (PI + fraction * PI).toFloat()
                    val x = center.x + r * cos(theta)
                    val y = center.y + r * sin(theta)
                    val degrees = theta * 180f / PI.toFloat() + 90f
                    val glyph = measurer.measure(
                        text = character.toString(),
                        style = TextStyle(color = Color.Black, fontSize = 18.sp),
                        density = this,
                    )
                    withTransform({
                        translate(left = x, top = y)
                        rotate(degrees = degrees, pivot = Offset.Zero)
                    }) {
                        drawText(glyph, topLeft = Offset(-glyph.size.width / 2f, -glyph.size.height / 2f))
                    }
                }
            }
            JSlider(radius, { radius = it }, min = 50, max = 130, majorTickSpacing = 10, paintTicks = true)
            HintText("Each glyph is translated to the flattened arc and rotated by the segment angle, as in createTextOnPath.")
        }
        OutputBox("radius=${radius}px, ${text.length} glyphs")
    }
}

@Composable
fun TextOverflowFadeLabelTip() {
    val look = LocalSwingLookAndFeel.current
    val text = "012345678901234567890123456789012345678901234567890123456789"
    var width by remember { mutableIntStateOf(210) }
    val widthDp = width.dp
    ScrollableExample {
        DemoSection("Text overflow fade") {
            Column(Modifier.fillMaxWidth().border(1.dp, look.colors.border).padding(4.dp)) {
                JLabel("default JLabel ellipsis", fontSize = 10.sp)
                JLabel(text, Modifier.width(widthDp), maxLines = 1, overflow = TextOverflow.Ellipsis, fontSize = 13.sp)
            }
            Column(Modifier.fillMaxWidth().border(1.dp, look.colors.border).padding(4.dp)) {
                JLabel("clip", fontSize = 10.sp)
                JLabel(text, Modifier.width(widthDp), maxLines = 1, overflow = TextOverflow.Clip, fontSize = 13.sp)
            }
            Column(Modifier.fillMaxWidth().border(1.dp, look.colors.border).padding(4.dp)) {
                JLabel("TextLayout fade out", fontSize = 10.sp)
                G22FadeText(text, Modifier.width(widthDp), fontSize = 13.sp, fade = true)
            }
            JSlider(width, { width = it }, min = 80, max = 320)
            HintText("The fading label uses an offscreen alpha gradient instead of clipping or appending an ellipsis.")
        }
        OutputBox("label width = ${width}px")
    }
}

@Composable
fun TextOverflowFadeTabbedPaneTip() {
    val look = LocalSwingLookAndFeel.current
    val titles = listOf(
        "1111111111111111111",
        "2",
        "33333333333333",
        "444444444444444",
        "55555555555555555555555555555555",
    )
    var selected by remember { mutableIntStateOf(0) }
    var fade by remember { mutableStateOf(true) }
    var left by remember { mutableStateOf(false) }
    ScrollableExample {
        DemoSection("Tab overflow fade") {
            if (left) {
                Column(Modifier.fillMaxWidth().border(1.dp, look.colors.border)) {
                    titles.forEachIndexed { index, title ->
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .height(28.dp)
                                .background(if (index == selected) look.colors.tabSelectedBackground else look.colors.buttonBackground)
                                .clickable { selected = index }
                                .padding(horizontal = 6.dp),
                            contentAlignment = Alignment.CenterStart,
                        ) {
                            if (fade) G22FadeText(title, Modifier.width(150.dp), 11.sp, true)
                            else JLabel(title, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Clip, modifier = Modifier.width(150.dp))
                        }
                    }
                }
            } else {
                Row(Modifier.fillMaxWidth().border(1.dp, look.colors.border)) {
                    titles.forEachIndexed { index, title ->
                        Box(
                            Modifier
                                .width(78.dp)
                                .height(28.dp)
                                .background(if (index == selected) look.colors.tabSelectedBackground else look.colors.buttonBackground)
                                .clickable { selected = index }
                                .border(1.dp, look.colors.border)
                                .padding(horizontal = 4.dp),
                            contentAlignment = Alignment.CenterStart,
                        ) {
                            if (fade) G22FadeText(title, Modifier.fillMaxWidth(), 11.sp, true)
                            else JLabel(title, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Clip)
                        }
                    }
                }
            }
            Box(Modifier.fillMaxWidth().height(140.dp).border(1.dp, look.colors.border), contentAlignment = Alignment.Center) {
                JLabel("Content for tab ${selected + 1}: ${titles[selected]}", fontSize = 12.sp)
            }
            DemoRow {
                JCheckBox("LEFT", left, { left = it })
                JCheckBox("Fade overflow (else clip)", fade, { fade = it })
            }
            HintText("Scroll-tab layout clips or fades long titles at the tab's trailing edge; LEFT stacks the strip vertically.")
        }
        OutputBox("tab ${selected + 1}, ${if (left) "LEFT" else "TOP"}, ${if (fade) "fade" else "clip"}")
    }
}

@Composable
fun TextPositionAndAlignmentTip() {
    val look = LocalSwingLookAndFeel.current
    val horizontals = listOf("LEFT", "CENTER", "RIGHT")
    val verticals = listOf("TOP", "CENTER", "BOTTOM")
    var horizontalAlignment by remember { mutableIntStateOf(1) }
    var verticalAlignment by remember { mutableIntStateOf(1) }
    var horizontalTextPosition by remember { mutableIntStateOf(2) }
    var verticalTextPosition by remember { mutableIntStateOf(1) }
    val hAlign = when (horizontalAlignment) { 0 -> Alignment.Start; 2 -> Alignment.End; else -> Alignment.CenterHorizontally }
    val vAlign = when (verticalAlignment) { 0 -> Alignment.Top; 2 -> Alignment.Bottom; else -> Alignment.CenterVertically }
    val labelAlignment = when {
        verticalTextPosition == 0 -> Alignment.TopCenter
        verticalTextPosition == 2 -> Alignment.BottomCenter
        horizontalTextPosition == 0 -> Alignment.CenterStart
        horizontalTextPosition == 2 -> Alignment.CenterEnd
        else -> Alignment.Center
    }
    ScrollableExample {
        DemoSection("Text position and alignment") {
            Box(Modifier.fillMaxWidth().height(180.dp).background(Color.White).border(1.dp, look.colors.border)) {
                Canvas(Modifier.fillMaxSize()) {
                    val center = Offset(size.width / 2f, size.height / 2f)
                    repeat(12) { index ->
                        val angle = index * PI / 6.0
                        drawLine(
                            color = Color(0xFFEF6C00),
                            start = center,
                            end = Offset(
                                center.x + 26.dp.toPx() * cos(angle).toFloat(),
                                center.y + 26.dp.toPx() * sin(angle).toFloat(),
                            ),
                            strokeWidth = 4.dp.toPx(),
                        )
                    }
                }
                Box(Modifier.align(labelAlignment).padding(8.dp)) {
                    Box(Modifier.width(150.dp).height(50.dp)) {
                        JLabel(
                            "Test Test",
                            modifier = Modifier.fillMaxSize(),
                            horizontalAlignment = hAlign,
                            verticalAlignment = vAlign,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
            DemoRow {
                JLabel("horizontal:", fontSize = 10.sp)
                JComboBox(horizontals, horizontalTextPosition, { horizontalTextPosition = it }, Modifier.width(90.dp))
                JLabel("vertical:", fontSize = 10.sp)
                JComboBox(verticals, verticalTextPosition, { verticalTextPosition = it }, Modifier.width(90.dp))
            }
            DemoRow {
                JLabel("text alignment:", fontSize = 10.sp)
                JComboBox(horizontals, horizontalAlignment, { horizontalAlignment = it }, Modifier.width(90.dp))
                JComboBox(verticals, verticalAlignment, { verticalAlignment = it }, Modifier.width(90.dp))
            }
            HintText("The starburst icon stays centred while the label alignment and text position move the text around it.")
        }
        OutputBox("HAlign=${horizontals[horizontalAlignment]}, VAlign=${verticals[verticalAlignment]}, HText=${horizontals[horizontalTextPosition]}, VText=${verticals[verticalTextPosition]}")
    }
}

@Composable
fun TextShiftOffsetTip() {
    val look = LocalSwingLookAndFeel.current
    var offset by remember { mutableIntStateOf(0) }
    ScrollableExample {
        DemoSection("Button.textShiftOffset") {
            DemoRow {
                listOf(-1, 0, 1).forEach { value ->
                    JRadioButton("$value", offset == value, { if (it) offset = value })
                }
            }
            Row(Modifier.fillMaxWidth().padding(6.dp), horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                G22ShiftButton("JButton", offset, false)
                G22ShiftButton("JToggleButton", offset, false)
                G22ShiftButton("JButton\nhtml\ntag\ntest", offset, true)
            }
            HintText("The text shift offset moves the pressed label while the button surface stays fixed; a zero offset keeps it centred.")
        }
        OutputBox("Button.textShiftOffset = $offset")
    }
}

@Composable
private fun G22ShiftButton(label: String, offset: Int, multiline: Boolean) {
    val look = LocalSwingLookAndFeel.current
    Box(
        Modifier
            .width(if (multiline) 110.dp else 130.dp)
            .height(if (multiline) 78.dp else 34.dp)
            .background(look.colors.buttonBackground)
            .border(1.dp, look.colors.buttonBorder)
            .padding(4.dp),
        contentAlignment = Alignment.Center,
    ) {
        Column(Modifier.offset(x = offset.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            label.split("\n").forEach { line ->
                JLabel(line, fontSize = 12.sp, maxLines = 1)
            }
        }
    }
}
