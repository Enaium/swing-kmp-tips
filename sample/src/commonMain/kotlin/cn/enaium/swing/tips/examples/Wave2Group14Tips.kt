package cn.enaium.swing.tips.examples

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.isPrimaryPressed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import cn.enaium.swing.SwingBorder
import cn.enaium.swing.SwingOrientation
import cn.enaium.swing.components.JButton
import cn.enaium.swing.components.JCheckBox
import cn.enaium.swing.components.JComboBox
import cn.enaium.swing.components.JDialog
import cn.enaium.swing.components.JFileChooser
import cn.enaium.swing.components.JFileChooserMode
import cn.enaium.swing.components.JFileEntry
import cn.enaium.swing.components.JLabel
import cn.enaium.swing.components.JOptionPane
import cn.enaium.swing.components.JOptionPaneMessageType
import cn.enaium.swing.components.JOptionPaneOptionType
import cn.enaium.swing.components.JPanel
import cn.enaium.swing.components.JProgressBar
import cn.enaium.swing.components.JRadioButton
import cn.enaium.swing.components.JScrollBar
import cn.enaium.swing.components.JScrollPane
import cn.enaium.swing.components.JSlider
import cn.enaium.swing.components.JSpinner
import cn.enaium.swing.components.JSplitPane
import cn.enaium.swing.components.JTab
import cn.enaium.swing.components.JTable
import cn.enaium.swing.components.JTableColumn
import cn.enaium.swing.components.JTabbedPane
import cn.enaium.swing.components.JTextArea
import cn.enaium.swing.components.JTextField
import cn.enaium.swing.components.JTextPane
import cn.enaium.swing.components.JTree
import cn.enaium.swing.components.JTreeNode
import cn.enaium.swing.components.MemoryFileChooserFileSystem
import cn.enaium.swing.components.SwingTabLayoutPolicy
import cn.enaium.swing.components.SwingTabPlacement
import cn.enaium.swing.theme.LocalSwingLookAndFeel
import cn.enaium.swing.tips.gallery.DemoRow
import cn.enaium.swing.tips.gallery.DemoSection
import cn.enaium.swing.tips.gallery.HintText
import cn.enaium.swing.tips.gallery.LabeledRow
import cn.enaium.swing.tips.gallery.OutputBox
import cn.enaium.swing.tips.gallery.ScrollableExample
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private fun g14PathTo(root: JTreeNode, target: JTreeNode): List<JTreeNode>? {
    if (root == target) return listOf(root)
    for (child in root.children) {
        val sub = g14PathTo(child, target) ?: continue
        return listOf(root) + sub
    }
    return null
}

private fun g14CollectNodes(root: JTreeNode): List<JTreeNode> =
    listOf(root) + root.children.flatMap { g14CollectNodes(it) }

private fun g14NonLeafNodes(root: JTreeNode): List<JTreeNode> =
    listOf(root) + root.children.filter { it.children.isNotEmpty() }.flatMap { g14NonLeafNodes(it) }

private data class G14FlatNode(val node: JTreeNode, val depth: Int)

private fun g14FlattenTree(root: JTreeNode, expanded: Set<JTreeNode>, depth: Int = 0): List<G14FlatNode> {
    val out = mutableListOf(G14FlatNode(root, depth))
    if (root in expanded) {
        root.children.forEach { out += g14FlattenTree(it, expanded, depth + 1) }
    }
    return out
}

private val g14TreeLinesRoot = JTreeNode(
    "Root",
    listOf(
        JTreeNode("Branch A", listOf(JTreeNode("leaf A1"), JTreeNode("leaf A2"))),
        JTreeNode("Branch B", listOf(JTreeNode("leaf B1"), JTreeNode("leaf B2"))),
    ),
)

@Composable
fun MoveNonRectangularImageTip() {
    val look = LocalSwingLookAndFeel.current
    var x by remember { mutableFloatStateOf(60f) }
    var y by remember { mutableFloatStateOf(40f) }
    var dragging by remember { mutableStateOf(false) }
    var drags by remember { mutableIntStateOf(0) }
    ScrollableExample {
        DemoSection("Transparent-corner hit testing") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .background(look.colors.fieldBackground)
                    .border(1.dp, look.colors.border)
                    .pointerInput(Unit) {
                        detectDragGestures(
                            onDragStart = { start ->
                                val cx = x + 46f
                                val cy = y + 46f
                                dragging = abs(start.x - cx) + abs(start.y - cy) <= 50f
                            },
                            onDragEnd = {
                                if (dragging) drags++
                                dragging = false
                            },
                            onDragCancel = { dragging = false },
                        ) { change, drag ->
                            if (dragging) {
                                x = (x + drag.x).coerceIn(0f, size.width - 92f)
                                y = (y + drag.y).coerceIn(0f, size.height - 92f)
                                change.consume()
                            }
                        }
                    },
            ) {
                Canvas(Modifier.fillMaxSize()) {
                    val cx = x + 46f
                    val cy = y + 46f
                    val diamond = Path().apply {
                        moveTo(cx, cy - 44f)
                        lineTo(cx + 44f, cy)
                        lineTo(cx, cy + 44f)
                        lineTo(cx - 44f, cy)
                        close()
                    }
                    drawPath(diamond, Color(0xFF2E7D32))
                    drawPath(diamond, Color(0xFF123C16), style = Stroke(2f))
                    drawCircle(Color.White, 12f, Offset(cx - 11f, cy - 10f))
                    drawCircle(Color(0xFF123C16), 4f, Offset(cx - 11f, cy - 10f))
                }
            }
            DemoRow {
                JButton("Reset", { x = 60f; y = 40f })
                JLabel("position = (${x.roundToInt()}, ${y.roundToInt()})")
                JLabel("completed drags: $drags")
            }
            HintText("A drag only starts inside the diamond; the transparent corners are not part of the image.")
        }
    }
}

@Composable
fun MultiLevelStickyHeaderTreeTip() {
    val look = LocalSwingLookAndFeel.current
    val root = remember { g14TreeLinesRoot.copy(label = "Categories") }
    var selected by remember { mutableStateOf<JTreeNode?>(null) }
    var expanded by remember { mutableStateOf(root.children.toSet() + root) }
    val headerPath = selected?.let { g14PathTo(root, it) }.orEmpty().dropLast(1)
    ScrollableExample {
        DemoSection("Ancestor headers stay pinned above the tree") {
            Column(Modifier.fillMaxWidth()) {
                Row(
                    Modifier.fillMaxWidth()
                        .background(look.colors.tableHeaderBackground)
                        .border(1.dp, look.colors.tableHeaderBorder)
                        .padding(horizontal = 8.dp, vertical = 5.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    JLabel("Sticky:", color = look.colors.tableHeaderForeground)
                    if (headerPath.isEmpty()) {
                        JLabel("(select a node)", color = look.colors.disabledForeground)
                    } else {
                        headerPath.takeLast(3).forEach { node ->
                            JLabel(node.label, color = look.colors.tableHeaderForeground)
                            JLabel("/", color = look.colors.disabledForeground)
                        }
                        JLabel(selected?.label.orEmpty(), color = look.colors.tableHeaderForeground, fontWeight = FontWeight.Bold)
                    }
                }
                Box(Modifier.fillMaxWidth().height(170.dp)) {
                    JTree(
                        root = root,
                        modifier = Modifier.fillMaxSize(),
                        selected = selected,
                        onSelectionChange = { selected = it },
                        expandedNodes = expanded,
                        onExpandedChange = { expanded = it },
                    )
                }
            }
            DemoRow {
                JButton("Expand all", { expanded = g14NonLeafNodes(root).toSet() })
                JButton("Collapse", { expanded = setOf(root) })
                JButton("Clear selection", { selected = null })
            }
            HintText("The strip mirrors the ancestor chain of the selected row, like a multi-level sticky header.")
        }
    }
}

@Composable
fun MultiLineLabelTip() {
    val look = LocalSwingLookAndFeel.current
    var leading by remember { mutableFloatStateOf(0f) }
    val text = "Quartz glyph job vex'd cwm finks."
    val bodyStyle = TextStyle(
        color = look.colors.foreground,
        fontSize = 13.sp,
        lineHeight = (18 + leading * 8).sp,
        fontFamily = look.metrics.fontFamily,
    )
    ScrollableExample {
        DemoSection("Line spacing") {
            JSlider(value = (leading * 10).roundToInt(), onValueChange = { leading = it / 10f }, min = -3, max = 8, paintTicks = true, paintLabels = true)
            HintText("Negative leading pulls the lines together; positive leading adds space.")
        }
        DemoSection("JTextArea (multi-line)") {
            JTextArea(
                value = "JTextArea\n$text",
                onValueChange = {},
                editable = false,
                rows = 3,
                modifier = Modifier.fillMaxWidth(),
                toolTipText = "Text area with two lines",
            )
        }
        DemoSection("BasicText with an icon") {
            Row(verticalAlignment = Alignment.CenterVertically) {
                G14IconBadge()
                Spacer(Modifier.width(6.dp))
                BasicText("BasicText\n$text", style = bodyStyle)
            }
        }
        DemoSection("HTML-style JLabel replacement") {
            Row(verticalAlignment = Alignment.CenterVertically) {
                G14IconBadge()
                Spacer(Modifier.width(6.dp))
                BasicText("Label with line break\n$text", style = bodyStyle, maxLines = 3, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

@Composable
private fun G14IconBadge() {
    val look = LocalSwingLookAndFeel.current
    Box(
        Modifier.size(34.dp)
            .background(look.colors.controlBackground)
            .border(2.dp, look.colors.fieldBorder),
        contentAlignment = Alignment.Center,
    ) {
        BasicText("i", style = TextStyle(color = look.colors.accent, fontSize = 20.sp, fontWeight = FontWeight.Bold))
    }
}

@Composable
fun MultiLineTreeTip() {
    val look = LocalSwingLookAndFeel.current
    val root = remember { g14TreeLinesRoot.copy(label = "JTree") }
    var expanded by remember { mutableStateOf(g14NonLeafNodes(root).toSet()) }
    var selectedLabel by remember { mutableStateOf("JTree") }
    val rows = g14FlattenTree(root, expanded)
    ScrollableExample {
        DemoSection("Custom multi-line rows") {
            Box(Modifier.fillMaxWidth().height(170.dp).background(look.colors.fieldBackground).border(1.dp, look.colors.border)) {
                Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                    rows.forEach { flat ->
                        Row(
                            Modifier.fillMaxWidth()
                                .background(if (flat.node.label == selectedLabel) look.colors.selectionBackground else Color.Transparent)
                                .clickable { selectedLabel = flat.node.label }
                                .padding(start = (6 + flat.depth * 16).dp, top = 3.dp, bottom = 3.dp, end = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            if (flat.node.children.isNotEmpty()) {
                                BasicText(
                                    if (flat.node in expanded) "▾" else "▸",
                                    Modifier.clickable {
                                        expanded = if (flat.node in expanded) expanded - flat.node else expanded + flat.node
                                    }.padding(end = 4.dp),
                                    style = TextStyle(color = look.colors.foreground, fontSize = 11.sp),
                                )
                            } else {
                                Spacer(Modifier.width(14.dp))
                            }
                            BasicText(
                                "${flat.node.label}\nsecond line",
                                style = TextStyle(
                                    color = if (flat.node.label == selectedLabel) look.colors.selectionForeground else look.colors.foreground,
                                    fontSize = 12.sp,
                                    lineHeight = 14.sp,
                                ),
                            )
                        }
                    }
                }
            }
        }
        DemoSection("Plain JTree for comparison") {
            JTree(
                root = root,
                modifier = Modifier.fillMaxWidth().height(120.dp),
                selected = g14CollectNodes(root).firstOrNull { it.label == selectedLabel },
                onSelectionChange = { selectedLabel = it.label },
                expandedNodes = expanded,
                onExpandedChange = { expanded = it },
            )
        }
        HintText("Selected: $selectedLabel. The custom renderer keeps two text lines per node.")
    }
}

@Composable
fun MultiPartPopupMenuTip() {
    val look = LocalSwingLookAndFeel.current
    var open by remember { mutableStateOf(false) }
    var message by remember { mutableStateOf("Choose a toolbar or menu command") }
    ScrollableExample {
        DemoSection("Composite popup") {
            Box(Modifier.fillMaxWidth().height(220.dp).background(look.colors.fieldBackground).border(1.dp, look.colors.border)) {
                Column(Modifier.fillMaxSize().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    JLabel("Right-click style multi-part menu", color = look.colors.foreground)
                    BasicText(
                        "A popup can combine a toolbar row with a command list.",
                        style = TextStyle(color = look.colors.disabledForeground, fontSize = 12.sp),
                    )
                    JButton("Show multi-part popup", { open = true })
                    OutputBox(message)
                }
                if (open) {
                    Box(Modifier.fillMaxSize().zIndex(1f).clickable { open = false })
                    Column(
                        Modifier.align(Alignment.Center)
                            .width(230.dp)
                            .zIndex(2f)
                            .background(look.colors.popupBackground)
                            .border(1.dp, look.colors.popupBorder)
                            .padding(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            listOf("📋" to "Copy", "💾" to "Save", "🔍" to "Find", "🔔" to "Notify").forEach { (glyph, command) ->
                                JButton(glyph, { message = "Toolbar: $command"; open = false }, toolTipText = command, minWidth = 32.dp)
                            }
                        }
                        listOf("Properties", "Rename", "Save", "Delete").forEach { command ->
                            JButton(
                                command,
                                { message = "Menu: $command"; open = false },
                                Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.Start,
                            )
                        }
                    }
                }
            }
            HintText("Click the dimmed backdrop to dismiss; every toolbar and menu button reports its command.")
        }
    }
}

@Composable
fun MultipleButtonsInTableCellTip() {
    val look = LocalSwingLookAndFeel.current
    var rows by remember {
        mutableStateOf(
            listOf(
                listOf("AAA", "✎ 🗑"),
                listOf("CCC", "✎ 🗑"),
                listOf("BBB", "✎ 🗑"),
                listOf("ZZZ", "✎ 🗑"),
            ),
        )
    }
    var selected by remember { mutableStateOf<Int?>(0) }
    var counter by remember { mutableIntStateOf(1) }
    ScrollableExample {
        DemoSection("Row actions") {
            JTable(
                columns = listOf(JTableColumn("String"), JTableColumn("Actions")),
                rows = rows,
                selectedRow = selected,
                onSelectedRowChange = { selected = it },
            )
            DemoRow {
                JButton("Rename selected", {
                    selected?.let { row ->
                        rows = rows.mapIndexed { index, cells ->
                            if (index == row) listOf(cells[0] + "*", cells[1]) else cells
                        }
                    }
                }, enabled = selected != null)
                JButton("Clear selected", {
                    selected?.let { row ->
                        rows = rows.mapIndexed { index, cells ->
                            if (index == row) listOf("", cells[1]) else cells
                        }
                    }
                }, enabled = selected != null)
                JButton("Add row", {
                    rows = rows + listOf(listOf("ROW$counter", "✎ 🗑"))
                    counter++
                })
            }
            HintText("Select a row and use the action buttons; the Actions column shows the per-cell button pair.")
        }
    }
}

@Composable
fun MultipleButtonsInTreeNodeTip() {
    val look = LocalSwingLookAndFeel.current
    val baseLabels = remember { listOf("colors", "sports", "food", "music") }
    var renamed by remember { mutableStateOf(mutableMapOf<String, String>()) }
    var hidden by remember { mutableStateOf(emptySet<String>()) }
    var selectedLabel by remember { mutableStateOf<String?>(null) }
    val root = remember(baseLabels, renamed, hidden) {
        JTreeNode(
            "Root",
            baseLabels.filter { it !in hidden }.map { label ->
                JTreeNode(renamed[label] ?: label, listOf(JTreeNode("child of $label")))
            },
        )
    }
    ScrollableExample {
        DemoSection("Actions for the selected node") {
            JTree(
                root = root,
                modifier = Modifier.fillMaxWidth().height(160.dp),
                selected = g14CollectNodes(root).firstOrNull { it.label == selectedLabel },
                onSelectionChange = { selectedLabel = it.label },
                expandedNodes = g14NonLeafNodes(root).toSet(),
            )
            DemoRow {
                JButton("Rename", {
                    val label = selectedLabel
                    if (label != null) {
                        val base = baseLabels.firstOrNull { it == label || renamed[it] == label }
                        if (base != null) renamed = (renamed + (base to "$base (edited)")).toMutableMap()
                        selectedLabel = if (base != null) "$base (edited)" else label
                    }
                }, enabled = selectedLabel != null)
                JButton("Remove", {
                    val label = selectedLabel
                    if (label != null) {
                        val base = baseLabels.firstOrNull { it == label || renamed[it] == label }
                        if (base != null) hidden = hidden + base
                        selectedLabel = null
                    }
                }, enabled = selectedLabel != null)
                JButton("Restore all", { renamed = mutableMapOf(); hidden = emptySet(); selectedLabel = null })
            }
            HintText("Selection: ${selectedLabel ?: "(none)"}. Rename and Remove change the tree model in place.")
        }
    }
}

@Composable
fun MultisortHeaderRendererTip() {
    val look = LocalSwingLookAndFeel.current
    var sortKeys by remember { mutableStateOf(listOf(0 to true)) }
    val source = remember {
        listOf(
            listOf("aaa", "1", "true", "cc"),
            listOf("aaa", "1", "false", "dd"),
            listOf("aaa", "2", "true", "ee"),
            listOf("ddd", "3", "false", "ff"),
            listOf("bbb", "2", "true", "aa"),
        )
    }
    val sorted = source.sortedWith { a, b ->
        var result = 0
        for ((column, ascending) in sortKeys) {
            val cmp = a[column].compareTo(b[column])
            if (cmp != 0) {
                result = if (ascending) cmp else -cmp
                break
            }
        }
        result
    }
    fun toggle(column: Int) {
        val index = sortKeys.indexOfFirst { it.first == column }
        sortKeys = when {
            index == -1 -> sortKeys + (column to true)
            sortKeys[index].second -> sortKeys.map { key ->
                if (key.first == column) key.first to false else key
            }
            else -> sortKeys.filterNot { it.first == column }
        }
    }
    ScrollableExample {
        DemoSection("Priority sort headers") {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                listOf("AAA", "BBB", "CCC", "DDD").forEachIndexed { column, title ->
                    val keyIndex = sortKeys.indexOfFirst { it.first == column }
                    val suffix = if (keyIndex == -1) "" else {
                        val arrow = if (sortKeys[keyIndex].second) " ▲" else " ▼"
                        arrow + (keyIndex + 1)
                    }
                    JButton(title + suffix, { toggle(column) }, Modifier.widthIn(min = 70.dp))
                }
            }
            JTable(
                columns = listOf(JTableColumn("AAA"), JTableColumn("BBB"), JTableColumn("CCC"), JTableColumn("DDD")),
                rows = sorted,
                showHeader = false,
            )
            DemoRow {
                JLabel("keys = " + sortKeys.joinToString { (c, asc) -> "col$c " + if (asc) "asc" else "desc" })
                JButton("Reset", { sortKeys = listOf(0 to true) })
            }
            HintText("Click a header to add an ascending key, again for descending, and again to remove it.")
        }
    }
}

@Composable
fun NavigateSelectedTabTip() {
    val look = LocalSwingLookAndFeel.current
    var selected by remember { mutableIntStateOf(0) }
    var scrollLayout by remember { mutableStateOf(true) }
    var topPlacement by remember { mutableStateOf(true) }
    val tabs = remember {
        (0 until 20).map { index ->
            JTab(
                title = "title$index",
                content = {
                    Box(Modifier.fillMaxSize().padding(10.dp)) {
                        JLabel("Content of title$index", color = look.colors.foreground)
                    }
                },
            )
        }
    }
    ScrollableExample {
        DemoSection("Twenty navigable tabs") {
            JTabbedPane(
                tabs = tabs,
                selectedIndex = selected,
                onSelectedIndexChange = { selected = it },
                modifier = Modifier.fillMaxWidth().height(190.dp),
                tabPlacement = if (topPlacement) SwingTabPlacement.Top else SwingTabPlacement.Left,
                tabLayoutPolicy = if (scrollLayout) SwingTabLayoutPolicy.Scroll else SwingTabLayoutPolicy.Wrap,
            )
            DemoRow {
                JButton("◀ Prev", { selected = (selected - 1).coerceAtLeast(0) }, enabled = selected > 0)
                JButton("Next ▶", { selected = (selected + 1).coerceAtMost(tabs.lastIndex) }, enabled = selected < tabs.lastIndex)
                JLabel("selected = $selected")
            }
            DemoRow {
                JCheckBox("SCROLL_TAB_LAYOUT", scrollLayout, { scrollLayout = it })
                JCheckBox("TOP placement", topPlacement, { topPlacement = it })
            }
            HintText("Prev/Next replace the keyboard navigation actions and clamp at both ends of the tab run.")
        }
    }
}

internal fun selectionAfterRemoval(selected: Int, removed: Int, newSize: Int): Int =
    if (removed < selected) selected - 1 else minOf(selected, newSize - 1)

@Composable
fun NewTabButtonTip() {
    val look = LocalSwingLookAndFeel.current
    var titles by remember { mutableStateOf(listOf("9999", "000000000", "1111", "222")) }
    var selected by remember { mutableIntStateOf(0) }
    var counter by remember { mutableIntStateOf(5) }
    var closed by remember { mutableStateOf("none") }
    val tabs = titles.map { title ->
        JTab(
            title = title,
            content = {
                Box(Modifier.fillMaxSize().padding(10.dp)) {
                    JLabel("Tab: $title", color = look.colors.foreground)
                }
            },
        )
    }
    ScrollableExample {
        DemoSection("Closable tabs with a new-tab button") {
            JTabbedPane(
                tabs = tabs,
                selectedIndex = selected,
                onSelectedIndexChange = { selected = it },
                modifier = Modifier.fillMaxWidth().height(180.dp),
                closable = true,
                onTabClose = { index ->
                    if (index in titles.indices) {
                        closed = titles[index]
                        titles = titles.filterIndexed { i, _ -> i != index }
                        selected = selectionAfterRemoval(selected, index, titles.size)
                    }
                },
            )
            DemoRow {
                JButton("+ New tab", {
                    titles = titles + "tab${counter++}"
                    selected = titles.lastIndex
                })
                JLabel(if (titles.isEmpty()) "No tabs" else "open = ${titles.size}")
                JLabel("last closed = $closed")
            }
            HintText("Close a tab with its ✕ button; the neighbouring tab keeps the selection valid.")
        }
    }
}

@Composable
fun NimbusColorPaletteTip() {
    val look = LocalSwingLookAndFeel.current
    val palette = remember {
        listOf(
            "nimbusOrange" to Color(0xFFFFDC23),
            "nimbusBlue" to Color(0xFF4A90D9),
            "nimbusGreen" to Color(0xFF64FA78),
            "nimbusRed" to Color(0xFFE2564D),
            "nimbusViolet" to Color(0xFF8E7CC3),
            "nimbusGray" to Color(0xFFB8C4CE),
        )
    }
    var chosen by remember { mutableIntStateOf(1) }
    var progress by remember { mutableIntStateOf(12) }
    var running by remember { mutableStateOf(false) }
    LaunchedEffect(running) {
        while (running) {
            delay(35)
            progress = (progress + 2).coerceAtMost(100)
            if (progress >= 100) running = false
        }
    }
    ScrollableExample {
        DemoSection("Look-and-feel palette") {
            palette.chunked(3).forEach { rowItems ->
                DemoRow {
                    rowItems.forEachIndexed { offset, (name, color) ->
                        val index = palette.indexOfFirst { it.first == name }
                        Box(
                            Modifier.size(width = 78.dp, height = 28.dp)
                                .background(color)
                                .border(if (index == chosen) 3.dp else 1.dp, if (index == chosen) look.colors.focusColor else look.colors.border)
                                .clickable { chosen = index },
                            contentAlignment = Alignment.Center,
                        ) {
                            BasicText(name, style = TextStyle(fontSize = 9.sp, color = Color.Black))
                        }
                        if (offset == rowItems.lastIndex) Spacer(Modifier.width(0.dp))
                    }
                }
            }
            HintText("The highlighted swatch is applied to the custom progress painter below.")
        }
        DemoSection("Progress painters") {
            JProgressBar(value = progress, modifier = Modifier.fillMaxWidth(), stringPainted = true)
            Canvas(Modifier.fillMaxWidth().height(22.dp).border(1.dp, look.colors.border)) {
                val color = palette[chosen].second
                drawRect(look.colors.progressTrack)
                drawRect(color, size = Size(size.width * progress / 100f, size.height))
                drawRect(color.copy(alpha = 0.25f), topLeft = Offset(3f, size.height / 2f), size = Size((size.width - 6f) * progress / 100f, size.height / 2f))
            }
            DemoRow {
                JButton(if (running) "Pause" else "Start", { running = !running })
                JButton("Reset", { running = false; progress = 0 })
                JLabel("$progress%")
            }
            HintText("A foreground painter can tint the bar and overlay a translucent band, mirroring Nimbus overrides.")
        }
    }
}

@Composable
fun NimbusFilledSliderTip() {
    val look = LocalSwingLookAndFeel.current
    var value by remember { mutableIntStateOf(40) }
    var filled by remember { mutableStateOf(true) }
    ScrollableExample {
        DemoSection("Default track") {
            JSlider(value = value, onValueChange = { value = it })
        }
        DemoSection("Custom filled track") {
            JSlider(
                value = value,
                onValueChange = { value = it },
                paintTicks = true,
                paintLabels = true,
                majorTickSpacing = 20,
                minorTickSpacing = 10,
            )
            Canvas(Modifier.fillMaxWidth().height(18.dp)) {
                val trackHeight = 8f
                val top = (size.height - trackHeight) / 2f
                drawRect(look.colors.sliderTrack, Offset(0f, top), Size(size.width, trackHeight))
                if (filled) {
                    drawRect(
                        look.colors.accent,
                        topLeft = Offset(0f, top),
                        size = Size(size.width * value / 100f, trackHeight),
                    )
                    drawCircle(look.colors.accent, 7f, Offset(size.width * value / 100f, size.height / 2f))
                }
            }
            DemoRow {
                JCheckBox("JSlider.isFilled", filled, { filled = it })
                JButton("25", { value = 25 })
                JButton("50", { value = 50 })
                JButton("75", { value = 75 })
                JLabel("value = $value")
            }
            HintText("The lower canvas shows the filled-track painter; the slider above uses the stock track.")
        }
    }
}

@Composable
fun NimbusLookAndFeelTip() {
    val look = LocalSwingLookAndFeel.current
    val tokens = remember(look) {
        listOf(
            "accent" to look.colors.accent,
            "selection" to look.colors.selectionBackground,
            "focus" to look.colors.focusColor,
            "button" to look.colors.buttonBackground,
            "field" to look.colors.fieldBackground,
            "error" to look.colors.error,
            "warning" to look.colors.warning,
            "success" to look.colors.success,
            "info" to look.colors.info,
        )
    }
    var tokenIndex by remember { mutableIntStateOf(0) }
    val preview = tokens[tokenIndex].second
    ScrollableExample {
        DemoSection("Active look and feel") {
            LabeledRow("name") { JLabel(look.name) }
            LabeledRow("id") { JLabel(look.id) }
            LabeledRow("dark") { JLabel(look.dark.toString()) }
            LabeledRow("flat surfaces") { JLabel(look.flat.toString()) }
            LabeledRow("font") { JLabel("${look.metrics.fontSize} / ${look.metrics.fontWeight}") }
        }
        DemoSection("Palette tokens") {
            JComboBox(tokens.map { it.first }, tokenIndex, { tokenIndex = it })
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                tokens.forEachIndexed { index, (_, color) ->
                    Box(
                        Modifier.size(38.dp, 24.dp)
                            .background(color)
                            .border(if (index == tokenIndex) 3.dp else 1.dp, if (index == tokenIndex) look.colors.focusColor else look.colors.border)
                            .clickable { tokenIndex = index },
                    )
                }
            }
            Box(Modifier.fillMaxWidth().height(46.dp).background(preview), contentAlignment = Alignment.Center) {
                BasicText(
                    "preview: ${tokens[tokenIndex].first}",
                    style = TextStyle(
                        color = if (preview.luminance() > 0.5f) Color.Black else Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                    ),
                )
            }
            HintText("The KMP library exposes the token set of the active look and feel; the combo selects a preview colour.")
        }
    }
}

@Composable
fun NimbusTabbedPaneIconTip() {
    val look = LocalSwingLookAndFeel.current
    val entries = remember {
        listOf(
            Triple("JTree", Color(0xFFD32F2F), "A tree of categories"),
            Triple("JTable", Color(0xFF2E7D32), "A table of values"),
            Triple("JTextArea", Color(0xFF1565C0), "A text area"),
        )
    }
    var selected by remember { mutableIntStateOf(0) }
    var leading by remember { mutableStateOf(true) }
    ScrollableExample {
        DemoSection("Tabs with a colour icon") {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                entries.forEachIndexed { index, (title, color, _) ->
                    val active = index == selected
                    Row(
                        Modifier
                            .clickable { selected = index }
                            .background(if (active) look.colors.tabSelectedBackground else look.colors.tabBackground)
                            .border(1.dp, look.colors.tabBorder)
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        if (leading) {
                            Box(Modifier.size(11.dp).background(color))
                        }
                        BasicText(
                            title,
                            style = TextStyle(
                                color = if (active) look.colors.tabSelectedForeground else look.colors.foreground,
                                fontSize = 12.sp,
                            ),
                        )
                        if (!leading) {
                            Box(Modifier.size(11.dp).background(color))
                        }
                    }
                }
            }
            Box(
                Modifier.fillMaxWidth()
                    .height(120.dp)
                    .background(look.colors.fieldBackground)
                    .border(1.dp, look.colors.tabBorder)
                    .padding(10.dp),
            ) {
                JLabel(entries[selected].third)
            }
            DemoRow {
                JCheckBox("Icon at LEADING", leading, { leading = it })
                JLabel("selected = ${entries[selected].first}")
            }
            HintText("Compare icon placement before and after the title, as a tab component label would.")
        }
    }
}

@Composable
fun NimbusTabbedPanePainterTip() {
    val look = LocalSwingLookAndFeel.current
    var selected by remember { mutableIntStateOf(0) }
    var painted by remember { mutableStateOf(true) }
    val titles = listOf("JTree", "JSplitPane", "JTextArea")
    ScrollableExample {
        DemoSection("Painted tabs and content") {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                titles.forEachIndexed { index, title ->
                    val active = index == selected
                    Box(
                        Modifier
                            .clickable { selected = index }
                            .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                            .background(
                                if (painted && active) look.colors.fieldBackground
                                else if (painted) look.colors.tabBackground
                                else if (active) look.colors.tabSelectedBackground
                                else look.colors.tabBackground,
                            )
                            .border(
                                1.dp,
                                if (painted) look.colors.info.copy(alpha = 0.7f) else look.colors.tabBorder,
                                RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp),
                            )
                            .padding(horizontal = 14.dp, vertical = 6.dp),
                    ) {
                        BasicText(
                            title,
                            style = TextStyle(
                                color = if (active) look.colors.tabSelectedForeground else look.colors.foreground,
                                fontSize = 12.sp,
                            ),
                        )
                    }
                }
            }
            Box(
                Modifier.fillMaxWidth()
                    .height(140.dp)
                    .clip(RoundedCornerShape(bottomEnd = 8.dp, bottomStart = 8.dp))
                    .background(if (painted) look.colors.fieldBackground else look.colors.background)
                    .border(
                        1.dp,
                        if (painted) look.colors.info else look.colors.tabBorder,
                        RoundedCornerShape(bottomEnd = 8.dp, bottomStart = 8.dp),
                    )
                    .padding(12.dp),
            ) {
                JLabel("Content painter preview: ${titles[selected]}")
            }
            DemoRow {
                JCheckBox("Custom painter colours", painted, { painted = it })
                JLabel("tab = ${titles[selected]}")
            }
            HintText("Rounded tab shapes, over-paint and a tinted content border mimic a custom TabbedPane painter.")
        }
    }
}

@Composable
fun NimbusTreeLinesStyleTip() {
    val look = LocalSwingLookAndFeel.current
    var vertical by remember { mutableStateOf(true) }
    var horizontal by remember { mutableStateOf(true) }
    var dashed by remember { mutableStateOf(true) }
    val textMeasurer = rememberTextMeasurer()
    val labelStyle = TextStyle(color = look.colors.foreground, fontSize = 11.sp)
    ScrollableExample {
        DemoSection("Tree line style") {
            Canvas(Modifier.fillMaxWidth().height(180.dp).background(look.colors.fieldBackground).border(1.dp, look.colors.border)) {
                val effect = if (dashed) PathEffect.dashPathEffect(floatArrayOf(3f, 3f)) else null
                val color = look.colors.treeLine
                val indent = 26f
                val rowHeight = 26f
                val rootX = 18f
                val rootY = 22f
                val childY = rootY + rowHeight
                val leafY = childY + rowHeight
                val secondBranchY = childY + rowHeight * 2f
                if (horizontal) {
                    drawLine(color, Offset(rootX, rootY), Offset(rootX + indent, rootY), 1f, pathEffect = effect)
                    drawLine(color, Offset(rootX + indent, childY), Offset(rootX + indent * 2, childY), 1f, pathEffect = effect)
                    drawLine(color, Offset(rootX + indent, secondBranchY), Offset(rootX + indent * 2, secondBranchY), 1f, pathEffect = effect)
                }
                if (vertical) {
                    drawLine(color, Offset(rootX + indent, rootY), Offset(rootX + indent, secondBranchY), 1f, pathEffect = effect)
                    drawLine(color, Offset(rootX + indent * 2, childY), Offset(rootX + indent * 2, leafY), 1f, pathEffect = effect)
                }
                val labels = listOf(
                    Triple("Root", rootX, rootY),
                    Triple("Branch A", rootX + indent, childY),
                    Triple("leaf A1", rootX + indent * 2, leafY),
                    Triple("Branch B", rootX + indent, secondBranchY),
                )
                labels.forEach { (label, x, y) ->
                    drawCircle(if (label.startsWith("leaf")) look.colors.treeLine else look.colors.accent, 3f, Offset(x - 8f, y))
                    drawText(textMeasurer, label, Offset(x + 4f, y - 7f), labelStyle)
                }
            }
            DemoRow {
                JCheckBox("drawVerticalLines", vertical, { vertical = it })
                JCheckBox("drawHorizontalLines", horizontal, { horizontal = it })
                JCheckBox("linesStyle: dashed", dashed, { dashed = it })
            }
            HintText("The canvas draws the same guides a Nimbus tree override would request, including dashed lines.")
        }
    }
}

@Composable
private fun G14NineSliceButton(
    label: String,
    nineSlice: Boolean,
    width: Dp,
    onClick: () -> Unit,
) {
    val look = LocalSwingLookAndFeel.current
    Box(
        Modifier.width(width).height(48.dp)
            .clip(RoundedCornerShape(if (nineSlice) 6.dp else 0.dp))
            .clickable(onClick = onClick),
    ) {
        Canvas(Modifier.fillMaxSize()) {
            drawRect(look.colors.buttonGradientStart)
            drawRect(look.colors.buttonGradientEnd, size = Size(size.width, size.height))
            drawRect(look.colors.accent.copy(alpha = 0.55f), size = Size(size.width, 8f))
            drawRect(look.colors.accent.copy(alpha = 0.55f), Offset(0f, size.height - 8f), Size(size.width, 8f))
            val corner = if (nineSlice) minOf(18f, size.height / 2f) else minOf(size.width, size.height) / 4f
            listOf(
                Offset(corner / 2f, corner / 2f),
                Offset(size.width - corner / 2f, corner / 2f),
                Offset(corner / 2f, size.height - corner / 2f),
                Offset(size.width - corner / 2f, size.height - corner / 2f),
            ).forEach { center ->
                drawCircle(Color.White.copy(alpha = 0.85f), corner / 3f, center)
            }
            drawRect(look.colors.buttonBorder, style = Stroke(1.5f))
        }
        BasicText(
            label,
            Modifier.align(Alignment.Center),
            style = TextStyle(color = look.colors.foreground, fontSize = 12.sp, fontWeight = FontWeight.Bold),
        )
    }
}

@Composable
fun NineSliceScalingButtonTip() {
    val look = LocalSwingLookAndFeel.current
    var width by remember { mutableIntStateOf(150) }
    var stretchClicks by remember { mutableIntStateOf(0) }
    var sliceClicks by remember { mutableIntStateOf(0) }
    ScrollableExample {
        DemoSection("Scale vs nine-slice") {
            DemoRow {
                G14NineSliceButton("Scaling", false, width.dp) { stretchClicks++ }
                G14NineSliceButton("9-Slice", true, width.dp) { sliceClicks++ }
            }
            DemoRow {
                JLabel("width")
                JSlider(value = width, onValueChange = { width = it }, min = 80, max = 300)
            }
            DemoRow {
                JLabel("scaling clicks = $stretchClicks")
                JLabel("9-slice clicks = $sliceClicks")
            }
            HintText("The left art scales every part; the right one keeps its corner ornaments fixed while edges stretch.")
        }
    }
}

@Composable
fun NoArrowButtonComboCellEditorTip() {
    val look = LocalSwingLookAndFeel.current
    val dates = remember { (0 until 7).map { day -> "2026/12/${(day + 1).toString().padStart(2, '0')}" } }
    var rows by remember {
        mutableStateOf(
            dates.take(4).mapIndexed { index, date ->
                listOf(date, listOf("aaa", "bbb", "CCC", "DDD")[index], (index % 2 == 0).toString())
            },
        )
    }
    var selected by remember { mutableStateOf<Int?>(0) }
    var editorOpen by remember { mutableStateOf(false) }
    val currentRow = selected?.takeIf { it in rows.indices }
    ScrollableExample {
        DemoSection("Table with a plain-cell date editor") {
            JTable(
                columns = listOf(JTableColumn("LocalDateTime"), JTableColumn("String"), JTableColumn("Boolean")),
                rows = rows,
                selectedRow = selected,
                onSelectedRowChange = { selected = it },
            )
            Box {
                Row(
                    Modifier.width(180.dp)
                        .background(look.colors.fieldBackground)
                        .border(1.dp, if (editorOpen) look.colors.fieldFocusedBorder else look.colors.fieldBorder)
                        .clickable { editorOpen = !editorOpen }
                        .padding(horizontal = 6.dp, vertical = 5.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                ) {
                    JLabel(currentRow?.let { rows[it][0] } ?: "select a row")
                    JLabel("▾", color = look.colors.disabledForeground)
                }
                if (editorOpen && currentRow != null) {
                    Column(
                        Modifier.offset(y = 30.dp).width(180.dp).zIndex(2f)
                            .background(look.colors.popupBackground)
                            .border(1.dp, look.colors.popupBorder),
                    ) {
                        dates.forEach { date ->
                            Box(
                                Modifier.fillMaxWidth().clickable {
                                    rows = rows.mapIndexed { index, cells ->
                                        if (index == currentRow) cells.toMutableList().also { it[0] = date } else cells
                                    }
                                    editorOpen = false
                                }.padding(horizontal = 6.dp, vertical = 5.dp),
                            ) {
                                JLabel(date)
                            }
                        }
                    }
                }
            }
            HintText("Choosing from the inline list updates the selected row without any arrow button on the editor.")
        }
    }
}

@Composable
fun NoPlacesBarFileChooserTip() {
    val look = LocalSwingLookAndFeel.current
    val fileSystem = remember {
        MemoryFileChooserFileSystem(
            homePath = "Documents",
            entries = listOf(
                JFileEntry("Projects", "Documents/Projects", isDirectory = true),
                JFileEntry("Notes", "Documents/Notes", isDirectory = true),
                JFileEntry("report.txt", "Documents/report.txt", size = 2048),
                JFileEntry("photo.png", "Documents/photo.png", size = 8192),
                JFileEntry("draft.md", "Documents/Projects/draft.md", size = 1024),
            ),
        )
    }
    var visible by remember { mutableStateOf(false) }
    var mode by remember { mutableStateOf(JFileChooserMode.Open) }
    var showHidden by remember { mutableStateOf(false) }
    var log by remember { mutableStateOf("No selection yet") }
    ScrollableExample {
        DemoSection("Chooser without a places bar") {
            DemoRow {
                JButton("Open file", { mode = JFileChooserMode.Open; visible = true })
                JButton("Save file", { mode = JFileChooserMode.Save; visible = true })
                JButton("Select folder", { mode = JFileChooserMode.SelectDirectory; visible = true })
            }
            DemoRow {
                JCheckBox("showHiddenFiles", showHidden, { showHidden = it })
                JLabel("mode = $mode")
            }
            OutputBox(log)
            HintText("This chooser has no Windows places bar; the KMP dialog exposes navigation, hidden files and approval modes instead.")
        }
        JFileChooser(
            visible = visible,
            fileSystem = fileSystem,
            onDismissRequest = { visible = false },
            onApprove = { entries ->
                log = if (entries.isEmpty()) "Nothing selected" else entries.joinToString { it.path }
                visible = false
            },
            mode = mode,
            showHiddenFiles = showHidden,
            title = if (mode == JFileChooserMode.Save) "Save" else "Choose",
        )
    }
}

@Composable
fun NonDetachableToolBarTip() {
    val look = LocalSwingLookAndFeel.current
    var movable by remember { mutableStateOf(true) }
    var detachable by remember { mutableStateOf(false) }
    var floating by remember { mutableStateOf(false) }
    var combo by remember { mutableIntStateOf(0) }
    var actionLog by remember { mutableStateOf("Ready") }
    val toolbar: @Composable () -> Unit = {
        JPanel(
            modifier = Modifier.fillMaxWidth(),
            background = look.colors.controlBackground,
            border = SwingBorder.Line(look.colors.border),
        ) {
            Row(
                Modifier.fillMaxWidth().padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                JLabel("label")
                JButton("button", { actionLog = "button pressed" }, enabled = true, minWidth = 60.dp)
                JComboBox(
                    items = listOf("1111111", "22222", "3333333333333333", "44444444444"),
                    selectedIndex = combo,
                    onSelectedIndexChange = { combo = it },
                )
                Spacer(Modifier.width(4.dp))
                JLabel(if (floating) "floating" else "docked")
            }
        }
    }
    ScrollableExample {
        DemoSection("Toolbar docking") {
            if (!floating) toolbar()
            DemoRow {
                JCheckBox("Floatable(movable)", movable, {
                    movable = it
                    if (!it) floating = false
                })
                JCheckBox("Floating(detachable)", detachable, {
                    detachable = it
                    if (!it) floating = false
                })
            }
            DemoRow {
                JButton(if (floating) "Dock" else "Float", { floating = !floating }, enabled = detachable && movable)
                JLabel("combo = ${listOf("1111111", "22222", "3333333333333333", "44444444444")[combo]}")
            }
            if (floating) {
                DemoSection("Floating toolbar") {
                    toolbar()
                }
            }
            OutputBox(actionLog)
            HintText("A dockable toolbar can only float while both detachable and movable are enabled.")
        }
    }
}

@Composable
fun NonEditableCellEditorTip() {
    val look = LocalSwingLookAndFeel.current
    var rows by remember {
        mutableStateOf(
            listOf(
                listOf("aaa", "bb bb bb bb", "ccc ccc"),
                listOf("bbb", "ff", "ggg oo pp"),
                listOf("CCC", "kkk", "jj"),
                listOf("DDD", "ii mm nn", "hhh hhh lll"),
            ),
        )
    }
    var readOnlyEditor by remember { mutableStateOf(true) }
    var selected by remember { mutableStateOf<Int?>(0) }
    val selectedValue = selected?.let { rows.getOrNull(it)?.firstOrNull() }.orEmpty()
    ScrollableExample {
        DemoSection("Editing with a read-only editor field") {
            JTable(
                columns = listOf(JTableColumn("A"), JTableColumn("B"), JTableColumn("C")),
                rows = rows,
                selectedRow = selected,
                onSelectedRowChange = { selected = it },
                editableCells = !readOnlyEditor,
                onCellEdit = { row, column, value ->
                    rows = rows.mapIndexed { index, cells ->
                        if (index == row) cells.toMutableList().also { it[column] = value } else cells
                    }
                },
            )
            DemoRow {
                JCheckBox("Non-editable cell editor", readOnlyEditor, { readOnlyEditor = it })
                JTextField(
                    value = selectedValue,
                    onValueChange = {},
                    Modifier.width(140.dp),
                    editable = false,
                )
                JLabel("selected row = ${selected ?: -1}")
            }
            HintText("With the option on, the table rejects edits and the standalone editor field is non-editable, as in the original cell editor.")
        }
    }
}

@Composable
fun NonEditableLineTip() {
    val look = LocalSwingLookAndFeel.current
    val lockedLines = remember { listOf("Non editable line 1", "Non editable line 2") }
    val initial = remember { (lockedLines + listOf("aaa bbb ccc ddd eee", "1234567890", "1234567890")).joinToString("\n") }
    var text by remember { mutableStateOf(initial) }
    var status by remember { mutableStateOf("Lines 1-2 are locked; edit the lines below.") }
    ScrollableExample {
        DemoSection("Locked leading lines") {
            JTextArea(
                value = text,
                onValueChange = { next ->
                    if (next.lines().take(lockedLines.size) == lockedLines) {
                        text = next
                        status = "Edit accepted"
                    } else {
                        status = "Rejected: the first ${lockedLines.size} lines are read-only"
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                rows = 6,
            )
            DemoRow {
                JButton("Reset", {
                    text = initial
                    status = "Reset to the original text"
                })
            }
            lockedLines.forEach { line ->
                Box(Modifier.fillMaxWidth().background(look.colors.inactiveSelectionBackground).padding(4.dp)) {
                    BasicText(line, style = TextStyle(color = look.colors.inactiveSelectionForeground, fontSize = 12.sp))
                }
            }
            OutputBox(status)
            HintText("A document filter rejects any edit that changes the text of a locked line.")
        }
    }
}

@Composable
fun NonEditableSpinnerTextTip() {
    val look = LocalSwingLookAndFeel.current
    var defaultValue by remember { mutableIntStateOf(10) }
    var disabledValue by remember { mutableIntStateOf(10) }
    var readOnlyValue by remember { mutableIntStateOf(10) }
    ScrollableExample {
        DemoSection("Default editor") {
            JSpinner(value = defaultValue, onValueChange = { defaultValue = it }, min = 0, max = 1000)
            JLabel("value = $defaultValue")
        }
        DemoSection("spinner.setEnabled(false)") {
            JSpinner(value = disabledValue, onValueChange = { disabledValue = it }, min = 0, max = 1000, enabled = false)
            JLabel("value = $disabledValue", color = look.colors.disabledForeground)
        }
        DemoSection("field.setEditable(false)") {
            DemoRow {
                JTextField(
                    value = readOnlyValue.toString(),
                    onValueChange = {},
                    modifier = Modifier.width(70.dp),
                    editable = false,
                )
                Column {
                    JButton("▲", { if (readOnlyValue < 1000) readOnlyValue++ }, minWidth = 28.dp)
                    JButton("▼", { if (readOnlyValue > 0) readOnlyValue-- }, minWidth = 28.dp)
                }
                JLabel("value = $readOnlyValue")
            }
            HintText("The third spinner keeps its arrows usable while the text field rejects typing.")
        }
    }
}

@Composable
fun NotPopupOverlapTaskBarTip() {
    val look = LocalSwingLookAndFeel.current
    val density = androidx.compose.ui.platform.LocalDensity.current
    var boxSize by remember { mutableStateOf(IntSize.Zero) }
    var popup by remember { mutableStateOf<Offset?>(null) }
    var flipped by remember { mutableStateOf(false) }
    var chosen by remember { mutableStateOf("none") }
    val panelWidthPx = with(density) { 160.dp.toPx() }
    val panelHeightPx = with(density) { 104.dp.toPx() }
    ScrollableExample {
        DemoSection("Popup keeps clear of the screen edge") {
            Box(
                Modifier.fillMaxWidth().height(230.dp)
                    .background(look.colors.fieldBackground)
                    .border(1.dp, look.colors.border)
                    .onSizeChanged { boxSize = it }
                    .pointerInput(boxSize) {
                        detectTapGestures { tap ->
                            val x = tap.x.coerceIn(0f, (boxSize.width - panelWidthPx).coerceAtLeast(0f))
                            val shouldFlip = tap.y + panelHeightPx > boxSize.height
                            val y = if (shouldFlip) {
                                (tap.y - panelHeightPx).coerceIn(0f, (boxSize.height - panelHeightPx).coerceAtLeast(0f))
                            } else {
                                tap.y.coerceIn(0f, (boxSize.height - panelHeightPx).coerceAtLeast(0f))
                            }
                            flipped = shouldFlip
                            popup = Offset(x, y)
                        }
                    },
            ) {
                BasicText(
                    "Click near the top or bottom edge",
                    Modifier.align(Alignment.Center),
                    style = TextStyle(color = look.colors.disabledForeground, fontSize = 12.sp),
                )
                val location = popup
                if (location != null) {
                    Box(
                        Modifier.fillMaxSize().zIndex(1f).clickable { popup = null },
                    )
                    Column(
                        Modifier.offset { IntOffset(location.x.roundToInt(), location.y.roundToInt()) }
                            .width(160.dp)
                            .zIndex(2f)
                            .background(look.colors.popupBackground)
                            .border(1.dp, look.colors.popupBorder)
                            .padding(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp),
                    ) {
                        JLabel(if (flipped) "flipped above" else "below", color = look.colors.disabledForeground)
                        listOf("Item 1", "Item 2", "Item 3").forEach { item ->
                            JButton(item, { chosen = item; popup = null }, Modifier.fillMaxWidth(), horizontalAlignment = Alignment.Start)
                        }
                    }
                }
            }
            DemoRow {
                JLabel("flipped = $flipped")
                JLabel("chosen = $chosen")
            }
            HintText("When the requested point would push the popup past the bottom, it is placed above the click instead.")
        }
    }
}

@Composable
fun NotificationBadgeTip() {
    val look = LocalSwingLookAndFeel.current
    val positions = listOf(
        "SOUTH_EAST" to Alignment.BottomEnd,
        "SOUTH_WEST" to Alignment.BottomStart,
        "NORTH_EAST" to Alignment.TopEnd,
        "NORTH_WEST" to Alignment.TopStart,
        "SOUTH_EAST" to Alignment.BottomEnd,
    )
    val glyphs = listOf("i", "!", "?", "▲", "i")
    val colors = listOf(look.colors.info, look.colors.error, look.colors.warning, look.colors.success, look.colors.accent)
    var counts by remember { mutableStateOf(listOf(0, 8, 64, 256, 1024)) }
    ScrollableExample {
        DemoSection("Corner badges") {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                positions.forEachIndexed { index, (name, alignment) ->
                    Box(
                        Modifier.size(70.dp)
                            .background(look.colors.panelBackground)
                            .border(1.dp, look.colors.border)
                            .clickable { counts = counts.toMutableList().also { it[index]++ } },
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(
                            Modifier.size(44.dp).background(colors[index]),
                            contentAlignment = Alignment.Center,
                        ) {
                            BasicText(
                                glyphs[index],
                                style = TextStyle(color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold),
                            )
                        }
                        val count = counts[index]
                        if (count > 0) {
                            Box(
                                Modifier.align(alignment)
                                    .background(look.colors.error, RoundedCornerShape(9.dp))
                                    .border(1.dp, Color.White, RoundedCornerShape(9.dp))
                                    .padding(horizontal = 4.dp, vertical = 1.dp),
                            ) {
                                BasicText(
                                    if (count > 99) "99+" else "$count",
                                    style = TextStyle(color = Color.White, fontSize = 9.sp, fontWeight = FontWeight.Bold),
                                )
                            }
                        }
                    }
                }
            }
            DemoRow {
                JButton("Increment all", { counts = counts.map { it + 1 } })
                JButton("Reset zeros", { counts = listOf(0, 8, 64, 256, 1024) })
                JLabel("click an icon to increment its badge")
            }
            HintText("Badges are anchored to the four corners of each icon and collapse large counts to 99+.")
        }
    }
}

@Composable
fun NumberFormatterTip() {
    val look = LocalSwingLookAndFeel.current
    var value by remember { mutableIntStateOf(10) }
    var text by remember { mutableStateOf("10") }
    var status by remember { mutableStateOf("valid") }
    fun commit(next: String) {
        text = next
        val parsed = next.toIntOrNull()
        status = when {
            parsed == null -> "invalid: not an integer"
            parsed < 0 || parsed > 99999 -> "out of bounds: 0..99999"
            else -> {
                value = parsed
                "valid"
            }
        }
    }
    ScrollableExample {
        DemoSection("AllowsInvalid(false) style validation") {
            DemoRow {
                JTextField(value = text, onValueChange = { commit(it) }, modifier = Modifier.width(140.dp))
                JLabel(if (status == "valid") "✓ valid" else "⚠ $status", color = if (status == "valid") look.colors.success else look.colors.warning)
            }
            DemoRow {
                JSpinner(value = value, onValueChange = { value = it; text = it.toString(); status = "valid" }, min = 0, max = 99999)
                JButton("Format", { commit(value.toString()) })
                JButton("Invalid text", { commit("abc") })
                JButton("Out of range", { commit("100000") })
            }
            OutputBox("committed value = $value\ninput state = $status")
            HintText("The field rejects non-numeric and out-of-range text while the spinner keeps the last valid value.")
        }
    }
}

@Composable
private fun G14KeypadKey(
    label: String,
    sub: String,
    onClick: () -> Unit,
) {
    val look = LocalSwingLookAndFeel.current
    JPanel(
        modifier = Modifier.size(52.dp).clickable(onClick = onClick),
        background = look.colors.buttonBackground,
        border = SwingBorder.Line(look.colors.buttonBorder),
    ) {
        Column(Modifier.fillMaxSize().padding(2.dp), verticalArrangement = Arrangement.Center) {
            BasicText(
                label,
                Modifier.fillMaxWidth(),
                style = TextStyle(color = look.colors.foreground, fontSize = 13.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center),
            )
            if (sub.isNotBlank()) {
                BasicText(
                    sub,
                    Modifier.fillMaxWidth(),
                    style = TextStyle(color = look.colors.disabledForeground, fontSize = 8.sp, textAlign = TextAlign.Center),
                )
            }
        }
    }
}

@Composable
fun NumericKeypadTip() {
    val look = LocalSwingLookAndFeel.current
    var display by remember { mutableStateOf("") }
    var numLock by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("Type on the keypad") }
    fun press(key: String) {
        display = when (key) {
            "Num\nLock" -> {
                numLock = !numLock
                status = if (numLock) "Num Lock on" else "Num Lock off"
                display
            }
            "C" -> ""
            "⌫" -> display.dropLast(1)
            "Enter" -> {
                status = "Enter: $display"
                display
            }
            else -> display + key
        }
    }
    val rows = listOf(
        listOf("Num\nLock" to "Num Lock", "/" to "", "*" to "", "-" to ""),
        listOf("7" to "Home", "8" to "↑", "9" to "PgUp", "+" to "+"),
        listOf("4" to "←", "5" to "", "6" to "→", "C" to "Clear"),
        listOf("1" to "End", "2" to "↓", "3" to "PgDn", "⌫" to "Back"),
        listOf("0" to "Insert", "." to "Delete", "Enter" to "Enter"),
    )
    ScrollableExample {
        DemoSection("Numeric keypad") {
            Row(
                Modifier.fillMaxWidth()
                    .background(look.colors.fieldBackground)
                    .border(1.dp, look.colors.fieldBorder)
                    .padding(8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                JLabel(if (display.isEmpty()) "(empty)" else display)
                JLabel(if (numLock) "NUM" else "---", color = look.colors.disabledForeground)
            }
            rows.forEach { rowKeys ->
                Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                    rowKeys.forEach { (label, sub) ->
                        G14KeypadKey(label, sub) { press(label) }
                    }
                }
            }
            DemoRow {
                JButton("Clear", { display = ""; status = "Cleared" })
                JLabel(status)
            }
            HintText("The keypad edits an in-memory display; Enter reports the current entry without an external terminal.")
        }
    }
}

@Composable
fun OneLineTextPaneTip() {
    val look = LocalSwingLookAndFeel.current
    val text = "red green blue 111111111111111111111111111111111"
    val styled = remember(text) {
        buildAnnotatedString {
            append(text)
            addStyle(SpanStyle(color = Color(0xFFD32F2F)), 0, 3)
            addStyle(SpanStyle(color = Color(0xFF2E7D32)), 4, 9)
            addStyle(SpanStyle(color = Color(0xFF1565C0)), 10, 14)
        }
    }
    var noWrap by remember { mutableStateOf(true) }
    val scroll = rememberScrollState()
    ScrollableExample {
        DemoSection("Single line, no wrap") {
            JTextField(value = text, onValueChange = {}, editable = false)
            if (noWrap) {
                Box(
                    Modifier.fillMaxWidth()
                        .height(32.dp)
                        .background(look.colors.fieldBackground)
                        .border(1.dp, look.colors.fieldBorder)
                        .horizontalScroll(scroll),
                ) {
                    JTextPane(
                        text = styled,
                        modifier = Modifier.widthIn(min = 520.dp).padding(horizontal = 6.dp, vertical = 6.dp),
                    )
                }
            } else {
                JTextPane(
                    text = styled,
                    modifier = Modifier.fillMaxWidth()
                        .background(look.colors.fieldBackground)
                        .border(1.dp, look.colors.fieldBorder)
                        .padding(6.dp),
                )
            }
            DemoRow {
                JCheckBox("No wrap (horizontal scroll)", noWrap, { noWrap = it })
                JLabel("scroll = ${scroll.value}")
            }
            HintText("An unbounded width inside a horizontal scroll keeps the styled words on one line.")
        }
    }
}

@Composable
fun OneTouchExpandableTip() {
    val look = LocalSwingLookAndFeel.current
    var fraction by remember { mutableFloatStateOf(0.5f) }
    var oneTouch by remember { mutableStateOf(true) }
    ScrollableExample {
        DemoSection("Divider with one-touch arrows") {
            JSplitPane(
                first = {
                    JPanel(
                        Modifier.fillMaxSize(),
                        background = look.colors.fieldBackground,
                    ) {
                        JLabel("Top component", Modifier.align(Alignment.Center))
                    }
                },
                second = {
                    JPanel(
                        Modifier.fillMaxSize(),
                        background = look.colors.panelBackground,
                    ) {
                        JLabel("Bottom component", Modifier.align(Alignment.Center))
                    }
                },
                modifier = Modifier.fillMaxWidth().height(190.dp),
                orientation = SwingOrientation.Vertical,
                dividerLocation = fraction,
                onDividerLocationChange = { fraction = it },
                oneTouchExpandable = oneTouch,
            )
            DemoRow {
                JCheckBox("oneTouchExpandable", oneTouch, { oneTouch = it })
                JButton("Collapse top", { fraction = 0f })
                JButton("Split 50/50", { fraction = 0.5f })
                JButton("Collapse bottom", { fraction = 1f })
            }
            HintText("Use the divider arrows to collapse one side in a single click, or move the divider freely.")
        }
    }
}

@Composable
private fun G14DragSlider(
    value: Int,
    onValueChange: (Int) -> Unit,
    orientation: SwingOrientation,
    onlyLeft: Boolean,
    modifier: Modifier = Modifier,
) {
    val look = LocalSwingLookAndFeel.current
    val horizontal = orientation == SwingOrientation.Horizontal
    val sizeModifier = if (horizontal) Modifier.width(220.dp).height(28.dp) else Modifier.width(28.dp).height(170.dp)
    Box(
        modifier
            .then(sizeModifier)
            .background(look.colors.panelBackground)
            .border(1.dp, look.colors.border)
            .pointerInput(horizontal, onlyLeft) {
                awaitPointerEventScope {
                    var dragging = false
                    while (true) {
                        val event = awaitPointerEvent()
                        when (event.type) {
                            PointerEventType.Press -> {
                                dragging = !onlyLeft || event.buttons.isPrimaryPressed
                                if (dragging) {
                                    val point = event.changes.firstOrNull()?.position ?: Offset.Zero
                                    val fraction = if (horizontal) {
                                        (point.x / size.width).coerceIn(0f, 1f)
                                    } else {
                                        1f - (point.y / size.height).coerceIn(0f, 1f)
                                    }
                                    onValueChange((fraction * 100).roundToInt())
                                    event.changes.forEach { it.consume() }
                                }
                            }
                            PointerEventType.Move -> if (dragging) {
                                val point = event.changes.firstOrNull()?.position ?: Offset.Zero
                                val fraction = if (horizontal) {
                                    (point.x / size.width).coerceIn(0f, 1f)
                                } else {
                                    1f - (point.y / size.height).coerceIn(0f, 1f)
                                }
                                onValueChange((fraction * 100).roundToInt())
                                event.changes.forEach { it.consume() }
                            }
                            PointerEventType.Release -> dragging = false
                        }
                    }
                }
            },
    ) {
        Canvas(Modifier.fillMaxSize()) {
            if (horizontal) {
                val centerY = size.height / 2f
                drawLine(look.colors.sliderTrack, Offset(10f, centerY), Offset(size.width - 10f, centerY), 6f)
                val x = 10f + (size.width - 20f) * value / 100f
                drawCircle(look.colors.sliderThumb, 8f, Offset(x, centerY))
                drawCircle(look.colors.sliderThumbBorder, 8f, Offset(x, centerY), style = Stroke(1f))
            } else {
                val centerX = size.width / 2f
                drawLine(look.colors.sliderTrack, Offset(centerX, 10f), Offset(centerX, size.height - 10f), 6f)
                val y = size.height - 10f - (size.height - 20f) * value / 100f
                drawCircle(look.colors.sliderThumb, 8f, Offset(centerX, y))
                drawCircle(look.colors.sliderThumbBorder, 8f, Offset(centerX, y), style = Stroke(1f))
            }
        }
    }
}

@Composable
fun OnlyLeftMouseButtonDragTip() {
    val look = LocalSwingLookAndFeel.current
    var value by remember { mutableIntStateOf(50) }
    var onlyLeft by remember { mutableStateOf(true) }
    ScrollableExample {
        DemoSection("Two sliders sharing a model") {
            DemoRow(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                G14DragSlider(value, { value = it }, SwingOrientation.Vertical, onlyLeft)
                G14DragSlider(value, { value = it }, SwingOrientation.Horizontal, onlyLeft)
            }
            DemoRow {
                JCheckBox("Slider.onlyLeftMouseButtonDrag", onlyLeft, { onlyLeft = it })
                JLabel("value = $value")
                JButton("Set 50", { value = 50 })
            }
            HintText("With the option enabled, a drag that starts with any button other than the primary one is ignored.")
            BasicText(
                "Try a secondary-button drag on either slider.",
                style = TextStyle(color = look.colors.disabledForeground, fontSize = 11.sp),
            )
        }
    }
}

@Composable
fun OptionPaneButtonOrientationTip() {
    val look = LocalSwingLookAndFeel.current
    var visible by remember { mutableStateOf(false) }
    var orientation by remember { mutableIntStateOf(2) }
    var input by remember { mutableStateOf("Default") }
    var log by remember { mutableStateOf("No dialog shown yet") }
    val arrangement: Arrangement.Horizontal = when (orientation) {
        0 -> Arrangement.Start
        2 -> Arrangement.End
        else -> Arrangement.Center
    }
    ScrollableExample {
        DemoSection("Button row orientation") {
            DemoRow {
                JButton("Default", { orientation = 2; visible = true })
                JButton("LEFT", { orientation = 0; visible = true })
                JButton("CENTER", { orientation = 1; visible = true })
                JButton("RIGHT", { orientation = 2; visible = true })
            }
            OutputBox(log)
            HintText("The same message and buttons are laid out from the left, centre or right edge of the dialog.")
        }
        JDialog(
            visible = visible,
            onDismissRequest = { visible = false },
            title = "OptionPane.buttonOrientation",
            width = 380.dp,
        ) {
            JPanel(modifier = Modifier.padding(14.dp), background = look.colors.panelBackground) {
                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    JLabel("Message")
                    JTextField(value = input, onValueChange = { input = it })
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = arrangement) {
                        JButton("OK", { log = "OK: $input"; visible = false })
                        JButton("Cancel", { log = "Cancel"; visible = false }, Modifier.padding(start = 6.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun OptionPaneDefaultFocusTip() {
    val look = LocalSwingLookAndFeel.current
    var visible by remember { mutableStateOf(false) }
    var focusField by remember { mutableStateOf(true) }
    var input by remember { mutableStateOf(TextFieldValue("Hello")) }
    var log by remember { mutableStateOf("No dialog shown yet") }
    val focusRequester = remember { androidx.compose.ui.focus.FocusRequester() }
    LaunchedEffect(visible) {
        if (visible && focusField) {
            delay(60)
            focusRequester.requestFocus()
        }
    }
    ScrollableExample {
        DemoSection("Initial focus in a message dialog") {
            DemoRow {
                JButton("Default focus", { focusField = false; visible = true })
                JButton("Focus the field", { focusField = true; visible = true })
            }
            OutputBox(log)
            HintText("The second variant requests focus after the dialog is shown, so typing goes straight into the field.")
        }
        JDialog(
            visible = visible,
            onDismissRequest = { visible = false },
            title = "Input Text",
            width = 380.dp,
        ) {
            JPanel(modifier = Modifier.padding(14.dp), background = look.colors.panelBackground) {
                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    JLabel("Enter text")
                    TipTextField(
                        value = input,
                        onValueChange = { input = it },
                        focusRequester = focusRequester,
                    )
                    Row(horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                        JButton("OK", { log = "OK: ${input.text}"; visible = false })
                        JButton("Cancel", { log = "Cancel"; visible = false }, Modifier.padding(start = 6.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun OptionPaneMessageTypeColorTip() {
    var visible by remember { mutableStateOf(false) }
    var type by remember { mutableStateOf(JOptionPaneMessageType.Plain) }
    var result by remember { mutableStateOf("No dialog shown yet") }
    ScrollableExample {
        DemoSection("Message type colours") {
            DemoRow {
                JOptionPaneMessageType.entries.forEach { messageType ->
                    JButton(messageType.name, { type = messageType; visible = true })
                }
            }
            OutputBox(result)
            HintText("Each message type supplies its own icon and accent colour in the shared dialog skin.")
        }
        JOptionPane(
            visible = visible,
            message = "This is a ${type.name.lowercase()} message.",
            onResult = { selection, _ ->
                result = selection.name
                visible = false
            },
            title = type.name,
            messageType = type,
            optionType = JOptionPaneOptionType.Ok,
        )
    }
}

@Composable
fun OptionPaneOkButtonTextTip() {
    val look = LocalSwingLookAndFeel.current
    var visible by remember { mutableStateOf(false) }
    var buttonText by remember { mutableStateOf("back") }
    var preset by remember { mutableIntStateOf(0) }
    var result by remember { mutableStateOf("No dialog shown yet") }
    ScrollableExample {
        DemoSection("Custom affirmative button label") {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("back", "OK", "Yes, please").forEachIndexed { index, label ->
                    JButton(label, { buttonText = label; preset = index })
                }
            }
            JTextField(value = buttonText, onValueChange = { buttonText = it }, modifier = Modifier.width(200.dp))
            DemoRow {
                JButton("Show message dialog", { visible = true })
                JLabel("preset = $preset")
            }
            OutputBox(result)
            HintText("The dialog's affirmative button uses the edited label; its result is reported below.")
        }
        JDialog(
            visible = visible,
            onDismissRequest = { visible = false },
            title = "Custom OK text",
            width = 380.dp,
        ) {
            JPanel(modifier = Modifier.padding(14.dp), background = look.colors.panelBackground) {
                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    JLabel("Customizing Button Text")
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                        JButton(buttonText.ifBlank { "OK" }, {
                            result = "$buttonText clicked"
                            visible = false
                        })
                    }
                }
            }
        }
    }
}

@Composable
fun OptionPaneSeparatorPaddingTip() {
    val look = LocalSwingLookAndFeel.current
    var margin by remember { mutableIntStateOf(15) }
    var separatorPadding by remember { mutableIntStateOf(0) }
    var result by remember { mutableStateOf("Preview only") }
    ScrollableExample {
        DemoSection("Live option-pane preview") {
            JPanel(
                Modifier.fillMaxWidth(),
                background = look.colors.panelBackground,
                border = SwingBorder.Line(look.colors.border),
            ) {
                Column(Modifier.fillMaxWidth()) {
                    Column(Modifier.fillMaxWidth().padding(margin.dp)) {
                        JLabel("message1")
                        JTextField(value = "22", onValueChange = { result = "field: $it" })
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            JButton("YES", { result = "YES" })
                            JButton("NO", { result = "NO" })
                            JButton("CANCEL", { result = "CANCEL" })
                        }
                    }
                    Box(
                        Modifier.fillMaxWidth()
                            .padding(vertical = separatorPadding.dp),
                    ) {
                        Box(Modifier.fillMaxWidth().height(1.dp).background(look.colors.border))
                    }
                    Row(Modifier.fillMaxWidth().padding(margin.dp), horizontalArrangement = Arrangement.End) {
                        JButton("OK", { result = "OK" })
                        JButton("Cancel", { result = "Cancel" }, Modifier.padding(start = 6.dp))
                    }
                }
            }
            DemoRow {
                JLabel("contentMargins")
                JSlider(value = margin, onValueChange = { margin = it }, min = 0, max = 40)
                JLabel("$margin")
            }
            DemoRow {
                JLabel("separatorPadding")
                JSlider(value = separatorPadding, onValueChange = { separatorPadding = it }, min = 0, max = 40)
                JLabel("$separatorPadding")
            }
            OutputBox(result)
            HintText("The separator gap and the outer content margins are adjusted independently.")
        }
    }
}

@Composable
fun OutlineDragStrokeTip() {
    val look = LocalSwingLookAndFeel.current
    var start by remember { mutableStateOf<Offset?>(null) }
    var end by remember { mutableStateOf<Offset?>(null) }
    var committed by remember { mutableStateOf(false) }
    ScrollableExample {
        DemoSection("Dotted rubber band") {
            Box(
                Modifier.fillMaxWidth().height(200.dp)
                    .background(look.colors.fieldBackground)
                    .border(1.dp, look.colors.border)
                    .pointerInput(Unit) {
                        detectDragGestures(
                            onDragStart = {
                                start = it
                                end = it
                                committed = false
                            },
                            onDragEnd = { committed = true },
                            onDragCancel = { start = null; end = null },
                        ) { change, _ ->
                            end = change.position
                            change.consume()
                        }
                    },
            ) {
                Canvas(Modifier.fillMaxSize()) {
                    val a = start
                    val b = end
                    if (a != null && b != null) {
                        val left = minOf(a.x, b.x)
                        val top = minOf(a.y, b.y)
                        val width = abs(a.x - b.x)
                        val height = abs(a.y - b.y)
                        val dash = PathEffect.dashPathEffect(floatArrayOf(2f, 3f))
                        drawRect(
                            color = if (committed) look.colors.accent else look.colors.foreground,
                            topLeft = Offset(left, top),
                            size = Size(width, height),
                            style = Stroke(width = 1.5f, pathEffect = dash),
                        )
                    }
                }
                if (start == null) {
                    BasicText(
                        "Drag to outline a rubber band",
                        Modifier.align(Alignment.Center),
                        style = TextStyle(color = look.colors.disabledForeground, fontSize = 12.sp),
                    )
                }
            }
            DemoRow {
                JLabel("outline = ${start?.let { s -> end?.let { e -> Size(abs(s.x - e.x), abs(s.y - e.y)).toString() } } ?: "none"}")
                JButton("Clear", { start = null; end = null; committed = false })
            }
            HintText("Resizing paints only a dashed outline; the rectangle is committed when the drag ends.")
        }
    }
}

@Composable
fun OverTypeModeTip() {
    val look = LocalSwingLookAndFeel.current
    var overwrite by remember { mutableStateOf(false) }
    var value by remember { mutableStateOf(TextFieldValue("Press INSERT to toggle the overwrite mode.")) }
    var status by remember { mutableStateOf("Insert mode") }
    ScrollableExample {
        DemoSection("Insert vs overwrite") {
            TipTextField(
                value = value,
                onValueChange = { next ->
                    var adjusted = next
                    if (overwrite && next.text.length == value.text.length + 1 && value.selection.collapsed) {
                        val caret = next.selection.start
                        if (caret > 0 && caret < next.text.length) {
                            adjusted = next.copy(
                                text = next.text.removeRange(caret, caret + 1),
                                selection = TextRange(caret),
                            )
                        }
                    }
                    value = adjusted
                },
                fontFamily = FontFamily.Monospace,
            )
            DemoRow {
                JButton(if (overwrite) "Switch to Insert" else "Switch to Overwrite", {
                    overwrite = !overwrite
                    status = if (overwrite) "Overwrite mode" else "Insert mode"
                })
                JButton("Reset", {
                    value = TextFieldValue("Press INSERT to toggle the overwrite mode.")
                    status = if (overwrite) "Overwrite mode" else "Insert mode"
                })
                JLabel(status, color = look.colors.accent)
            }
            HintText("In overwrite mode a typed character replaces the character to its right instead of widening the line.")
        }
    }
}

@Composable
private fun G14OverlapScroll(overlay: Boolean) {
    val look = LocalSwingLookAndFeel.current
    val scroll = rememberScrollState()
    val scope = rememberCoroutineScope()
    Box(
        Modifier.width(150.dp).height(180.dp)
            .background(look.colors.fieldBackground)
            .border(1.dp, look.colors.border),
    ) {
        val content: @Composable () -> Unit = {
            Column(Modifier.fillMaxWidth()) {
                repeat(30) { index ->
                    Box(
                        Modifier.fillMaxWidth()
                            .background(if (index % 2 == 0) look.colors.fieldBackground else look.colors.alternateRowBackground)
                            .padding(horizontal = 6.dp, vertical = 3.dp),
                    ) {
                        JLabel("row ${index + 1}")
                    }
                }
            }
        }
        if (overlay) {
            Box(Modifier.fillMaxSize()) {
                Column(Modifier.fillMaxSize().verticalScroll(scroll)) { content() }
                JScrollBar(
                    value = scroll.value,
                    onValueChange = { target -> scope.launch { scroll.scrollTo(target) } },
                    modifier = Modifier.align(Alignment.CenterEnd).fillMaxHeight(),
                    max = scroll.maxValue,
                    extent = 0,
                )
            }
        } else {
            Row(Modifier.fillMaxSize()) {
                Column(Modifier.weight(1f).fillMaxHeight().verticalScroll(scroll)) { content() }
                JScrollBar(
                    value = scroll.value,
                    onValueChange = { target -> scope.launch { scroll.scrollTo(target) } },
                    modifier = Modifier.fillMaxHeight(),
                    max = scroll.maxValue,
                    extent = 0,
                )
            }
        }
    }
}

@Composable
fun OverlappedScrollBarTip() {
    ScrollableExample {
        DemoSection("Normal vs overlapped scroll bar") {
            DemoRow(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    JLabel("Normal")
                    G14OverlapScroll(overlay = false)
                }
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    JLabel("Overlapped")
                    G14OverlapScroll(overlay = true)
                }
            }
            HintText("The right scroll bar floats over the viewport, so the content keeps the full width.")
        }
    }
}

@Composable
fun OverlayBorderLayoutTip() {
    val look = LocalSwingLookAndFeel.current
    val root = remember { g14TreeLinesRoot.copy(label = "JTree") }
    var expanded by remember { mutableStateOf(g14NonLeafNodes(root).toSet()) }
    var selected by remember { mutableStateOf<JTreeNode?>(null) }
    var showSearch by remember { mutableStateOf(true) }
    var query by remember { mutableStateOf("leaf") }
    var message by remember { mutableStateOf("Find text in the tree") }
    var matchIndex by remember { mutableIntStateOf(0) }
    val matches = g14CollectNodes(root).filter { it.label.contains(query, ignoreCase = true) }
    ScrollableExample {
        DemoSection("Search box floated over the tree") {
            Box(Modifier.fillMaxWidth().height(210.dp).background(look.colors.fieldBackground).border(1.dp, look.colors.border)) {
                JTree(
                    root = root,
                    modifier = Modifier.fillMaxSize().padding(top = 44.dp),
                    selected = selected,
                    onSelectionChange = { selected = it },
                    expandedNodes = expanded,
                    onExpandedChange = { expanded = it },
                )
                if (showSearch) {
                    Row(
                        Modifier.fillMaxWidth()
                            .align(Alignment.TopCenter)
                            .zIndex(2f)
                            .background(look.colors.popupBackground)
                            .border(1.dp, look.colors.popupBorder)
                            .padding(6.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        JTextField(value = query, onValueChange = { query = it; matchIndex = 0 }, modifier = Modifier.weight(1f))
                        JButton("v", {
                            if (matches.isEmpty()) {
                                message = "No match for \"$query\""
                            } else {
                                selected = matches[matchIndex % matches.size]
                                matchIndex++
                                message = "Match ${(matchIndex - 1) % matches.size + 1} of ${matches.size}"
                            }
                        }, toolTipText = "Find next")
                        JButton("✕", { showSearch = false })
                    }
                }
                if (!showSearch) {
                    JButton("Open search (Ctrl+F)", { showSearch = true }, Modifier.align(Alignment.TopEnd).padding(6.dp).zIndex(2f))
                }
            }
            DemoRow {
                JLabel(message)
                JButton("Toggle search", { showSearch = !showSearch })
            }
            HintText("The search box is painted over the tree instead of taking a layout slot, so the tree keeps its size.")
        }
    }
}

@Composable
fun OverscrollEdgeEffectTip() {
    val look = LocalSwingLookAndFeel.current
    val scroll = rememberScrollState()
    val scope = rememberCoroutineScope()
    val modes = listOf("Top", "Bottom", "Both", "None")
    var mode by remember { mutableIntStateOf(2) }
    var status by remember { mutableStateOf("Scroll to an edge") }
    val atTop = scroll.value <= 0
    val atBottom = scroll.value >= scroll.maxValue
    val showTop = atTop && (mode == 0 || mode == 2)
    val showBottom = atBottom && (mode == 1 || mode == 2)
    ScrollableExample {
        DemoSection("Edge glow") {
            JComboBox(items = modes, selectedIndex = mode, onSelectedIndexChange = { mode = it })
            Box(Modifier.fillMaxWidth().height(220.dp).border(1.dp, look.colors.border)) {
                Column(Modifier.fillMaxSize().verticalScroll(scroll)) {
                    repeat(30) { index ->
                        Box(
                            Modifier.fillMaxWidth()
                                .background(if (index % 2 == 0) look.colors.fieldBackground else look.colors.alternateRowBackground)
                                .padding(8.dp),
                        ) {
                            JLabel("Overscroll sample row ${index + 1}")
                        }
                    }
                }
                if (showTop) {
                    Canvas(Modifier.align(Alignment.TopCenter).fillMaxWidth().height(20.dp)) {
                        drawRect(
                            Brush.verticalGradient(listOf(look.colors.accent.copy(alpha = 0.6f), Color.Transparent)),
                            size = size,
                        )
                    }
                }
                if (showBottom) {
                    Canvas(Modifier.align(Alignment.BottomCenter).fillMaxWidth().height(20.dp)) {
                        drawRect(
                            Brush.verticalGradient(listOf(Color.Transparent, look.colors.accent.copy(alpha = 0.6f))),
                            size = size,
                        )
                    }
                }
            }
            DemoRow {
                JButton("Scroll to top", {
                    scope.launch { scroll.scrollTo(0) }
                    status = "top edge"
                })
                JButton("Scroll to bottom", {
                    scope.launch { scroll.scrollTo(scroll.maxValue) }
                    status = "bottom edge"
                })
                JLabel("atTop=$atTop atBottom=$atBottom, $status")
            }
            HintText("The gradient only appears on the selected edges once scrolling reaches that end.")
        }
    }
}
