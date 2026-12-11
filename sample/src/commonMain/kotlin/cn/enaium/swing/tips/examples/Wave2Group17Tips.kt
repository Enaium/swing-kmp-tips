package cn.enaium.swing.tips.examples

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.isSecondaryPressed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import cn.enaium.swing.SwingBorder
import cn.enaium.swing.SwingScrollBarPolicy
import cn.enaium.swing.components.JButton
import cn.enaium.swing.components.JCheckBox
import cn.enaium.swing.components.JComboBox
import cn.enaium.swing.components.JDesktopPane
import cn.enaium.swing.components.JInternalFrame
import cn.enaium.swing.components.JLabel
import cn.enaium.swing.components.JList
import cn.enaium.swing.components.JMenuBar
import cn.enaium.swing.components.JMenuItemModel
import cn.enaium.swing.components.JMenuModel
import cn.enaium.swing.components.JPanel
import cn.enaium.swing.components.JPopupMenu
import cn.enaium.swing.components.JRadioButton
import cn.enaium.swing.components.JRootPane
import cn.enaium.swing.components.JScrollPane
import cn.enaium.swing.components.JSlider
import cn.enaium.swing.components.JSpinner
import cn.enaium.swing.components.JTab
import cn.enaium.swing.components.JTabbedPane
import cn.enaium.swing.components.JTable
import cn.enaium.swing.components.JTableColumn
import cn.enaium.swing.components.JTextArea
import cn.enaium.swing.components.JTextField
import cn.enaium.swing.components.JTree
import cn.enaium.swing.components.JTreeNode
import cn.enaium.swing.components.SwingTabLayoutPolicy
import cn.enaium.swing.components.SwingTabPlacement
import cn.enaium.swing.theme.LocalSwingLookAndFeel
import cn.enaium.swing.tips.gallery.DemoRow
import cn.enaium.swing.tips.gallery.DemoSection
import cn.enaium.swing.tips.gallery.HintText
import cn.enaium.swing.tips.gallery.OutputBox
import cn.enaium.swing.tips.gallery.ScrollableExample
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.floor
import kotlin.math.roundToInt
import kotlin.math.sin

// ---------------------------------------------------------------------------
// 1. RightAlignComponentBorder
// ---------------------------------------------------------------------------

@Composable
fun RightAlignComponentBorderTip() {
    var enabled by remember { mutableStateOf(true) }
    var text by remember { mutableStateOf("aaaaaaaaaa") }
    ScrollableExample {
        DemoSection("Component placed inside the border, right aligned") {
            Box(Modifier.fillMaxWidth()) {
                JPanel(
                    modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
                    border = SwingBorder.Titled("Text area"),
                ) {
                    Column(Modifier.fillMaxWidth().padding(8.dp)) {
                        JTextArea(text, { text = it }, Modifier.fillMaxWidth().height(92.dp), enabled = enabled, rows = 3)
                    }
                }
                JButton("Clear", { text = "" }, Modifier.align(Alignment.TopEnd).offset(y = (-8).dp), enabled = enabled)
            }
            JCheckBox("setEnabled", enabled, { enabled = it })
            HintText("The Clear button overlaps the top-right border, the same placement SpringLayout gives the component in Swing.")
        }
        OutputBox(if (text.isEmpty()) "Text area is empty" else text)
    }
}

// ---------------------------------------------------------------------------
// 2. RightClickRowSelectionAndPopupMenu
// ---------------------------------------------------------------------------

@Composable
fun RightClickRowSelectionAndPopupMenuTip() {
    val metrics = LocalSwingLookAndFeel.current.metrics
    val columns = listOf(JTableColumn("Name"), JTableColumn("Value"), JTableColumn("State"))
    val rows = (0 until 5).map { listOf("row $it", "${(it + 1) * 12}", if (it % 2 == 0) "on" else "off") }
    var selected by remember { mutableStateOf<Int?>(0) }
    var popupVisible by remember { mutableStateOf(false) }
    var offset by remember { mutableStateOf(IntOffset.Zero) }
    var checked by remember { mutableStateOf(true) }
    var radio by remember { mutableStateOf(false) }
    ScrollableExample {
        DemoSection("Right click selects a row before opening its popup") {
            Box(Modifier.fillMaxWidth().height(190.dp).pointerInput(metrics, rows.size) {
                val header = metrics.tableHeaderHeight.roundToPx()
                val rowHeight = metrics.tableRowHeight.roundToPx()
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent(PointerEventPass.Initial)
                        if (event.type == PointerEventType.Press && event.buttons.isSecondaryPressed) {
                            val position = event.changes.first().position
                            val bodyY = position.y - header
                            if (bodyY >= 0 && bodyY < rows.size * rowHeight) {
                                selected = (bodyY / rowHeight).toInt()
                                offset = IntOffset(position.x.roundToInt(), position.y.roundToInt())
                                popupVisible = true
                                event.changes.forEach { it.consume() }
                            }
                        }
                    }
                }
            }) {
                JTable(
                    columns = columns,
                    rows = rows,
                    modifier = Modifier.fillMaxSize(),
                    selectedRow = selected,
                    onSelectedRowChange = { selected = it },
                )
                JPopupMenu(
                    entries = listOf(
                        JMenuItemModel.Action("clearSelection", {
                            selected = null
                            popupVisible = false
                        }),
                        JMenuItemModel.Separator,
                        JMenuItemModel.CheckBox("JCheckBoxMenuItem", checked, {
                            checked = !checked
                            popupVisible = false
                        }),
                        JMenuItemModel.Radio("JRadioButtonMenuItem", radio, {
                            radio = !radio
                            popupVisible = false
                        }),
                    ),
                    visible = popupVisible,
                    onDismissRequest = { popupVisible = false },
                    offset = offset,
                )
            }
            HintText("The secondary press updates the selection and then shows the popup at the click position.")
        }
        OutputBox("Selected row: ${selected?.let { "row $it" } ?: "none"}")
    }
}

// ---------------------------------------------------------------------------
// 3. RightPopupMenuComboBox
// ---------------------------------------------------------------------------

@Composable
fun RightPopupMenuComboBoxTip() {
    val items = listOf("111", "2222", "33333", "444444", "5555555", "66666666")
    var selected by remember { mutableIntStateOf(0) }
    var expanded by remember { mutableStateOf(false) }
    var boxWidth by remember { mutableIntStateOf(0) }
    val density = LocalDensity.current
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("Drop-down list anchored at the right edge") {
            Box(
                Modifier
                    .width(220.dp)
                    .onSizeChanged { boxWidth = it.width },
            ) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .height(30.dp)
                        .background(look.colors.fieldBackground)
                        .border(1.dp, look.colors.fieldBorder)
                        .clickable { expanded = !expanded }
                        .padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    JLabel(items[selected], modifier = Modifier.weight(1f))
                    JLabel(if (expanded) "▲" else "▼")
                }
                JPopupMenu(
                    entries = items.mapIndexed { index, item ->
                        JMenuItemModel.Action(item, {
                            selected = index
                            expanded = false
                        })
                    },
                    visible = expanded,
                    onDismissRequest = { expanded = false },
                    offset = IntOffset(
                        (boxWidth - with(density) { 190.dp.toPx() }).roundToInt().coerceAtLeast(0),
                        with(density) { 32.dp.toPx() }.roundToInt(),
                    ),
                    minWidth = 190.dp,
                )
            }
            HintText("The popup starts at the right edge of the combo instead of its left edge.")
        }
        OutputBox("Selected: ${items[selected]}")
    }
}

// ---------------------------------------------------------------------------
// 4. RightSideRowHeader
// ---------------------------------------------------------------------------

@Composable
fun RightSideRowHeaderTip() {
    val fixedColumns = listOf(JTableColumn("fixed 1"), JTableColumn("fixed 2"))
    val mainColumns = listOf(JTableColumn("A"), JTableColumn("B"), JTableColumn("C"), JTableColumn("D"))
    var rows by remember {
        mutableStateOf(
            (0 until 6).map {
                listOf("${it + 1}", "${(it + 1) * 11}", "A$it", "B$it", "C$it", "D$it")
            },
        )
    }
    var selected by remember { mutableStateOf<Int?>(0) }
    ScrollableExample {
        DemoSection("Fixed columns rendered on the right side") {
            Row(Modifier.fillMaxWidth().height(180.dp), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                JTable(
                    columns = mainColumns,
                    rows = rows.map { it.drop(2) },
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    selectedRow = selected,
                    onSelectedRowChange = { selected = it },
                )
                JTable(
                    columns = fixedColumns,
                    rows = rows.map { it.take(2) },
                    modifier = Modifier.width(130.dp).fillMaxHeight(),
                    selectedRow = selected,
                    onSelectedRowChange = { selected = it },
                )
            }
            JButton("add", {
                val start = rows.size
                val added = (start until start + 3).map {
                    listOf("${it + 1}", "${(it + 1) * 11}", "A$it", "B$it", "C$it", "D$it")
                }
                rows = rows + added
            })
            HintText("Both tables share the selected row, so scrolling and selecting stay aligned while the row header stays right.")
        }
        OutputBox("Selected row: ${selected?.let { "row ${it + 1}" } ?: "none"}")
    }
}

// ---------------------------------------------------------------------------
// 5. RippleBorder
// ---------------------------------------------------------------------------

@Composable
fun RippleBorderTip() {
    val look = LocalSwingLookAndFeel.current
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    val transition = rememberInfiniteTransition(label = "ripple")
    val ripple by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(900, easing = LinearEasing), RepeatMode.Restart),
        label = "ripple-phase",
    )
    ScrollableExample {
        DemoSection("Ripple border on rollover") {
            Box(
                Modifier.fillMaxWidth().height(86.dp).hoverable(interaction),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(Modifier.width(240.dp).height(54.dp)) {
                    val base = 2.dp.toPx()
                    drawRoundRect(
                        color = look.colors.border,
                        topLeft = Offset(base, base),
                        size = Size(size.width - base * 2, size.height - base * 2),
                        cornerRadius = CornerRadius(12.dp.toPx()),
                        style = Stroke(base),
                    )
                    if (hovered) {
                        val contraction = ripple * 12.dp.toPx()
                        drawRoundRect(
                            color = look.colors.accent.copy(alpha = (1f - ripple) * 0.7f),
                            topLeft = Offset(base + contraction, base + contraction),
                            size = Size(
                                (size.width - base * 2 - contraction * 2).coerceAtLeast(0f),
                                (size.height - base * 2 - contraction * 2).coerceAtLeast(0f),
                            ),
                            cornerRadius = CornerRadius(12.dp.toPx() - contraction),
                            style = Stroke(1.dp.toPx() + ripple * 2.dp.toPx()),
                        )
                    }
                }
                JLabel(
                    "Hover for a ripple border",
                    color = if (hovered) look.colors.accent else look.colors.foreground,
                )
            }
            HintText("The border repaints an expanding rounded rectangle while the pointer is inside the label.")
        }
    }
}

// ---------------------------------------------------------------------------
// 6. RollOverListener
// ---------------------------------------------------------------------------

@Composable
fun RollOverListenerTip() {
    val look = LocalSwingLookAndFeel.current
    val items = listOf(
        "Name1-comment", "Name2-test", "11111111111", "35663456345634563456",
        "222222222222222222", "Name0-333333333", "44444444444444444444", "5555555555555555",
    )
    var selected by remember { mutableStateOf(setOf(0)) }
    ScrollableExample {
        DemoSection("List cell rollover from a mouse motion listener") {
            JList(
                items = items,
                selectedIndices = selected,
                onSelectionChange = { selected = it },
                modifier = Modifier.fillMaxWidth().height(200.dp),
                cell = { _, item ->
                    val source = remember { MutableInteractionSource() }
                    val hovered by source.collectIsHoveredAsState()
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(24.dp)
                            .background(if (hovered) Color(0xFFDCF0FF) else Color.Transparent)
                            .hoverable(source)
                            .padding(horizontal = 6.dp),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        JLabel(item, color = if (hovered) Color.Black else look.colors.foreground)
                    }
                },
            )
            HintText("Move the pointer over a row: the cell renderer paints a pale blue rollover background.")
        }
        OutputBox("Selected: ${selected.sorted().joinToString(", ") { items[it] }}")
    }
}

// ---------------------------------------------------------------------------
// 7. RollOverTree
// ---------------------------------------------------------------------------

@Composable
fun RollOverTreeTip() {
    val look = LocalSwingLookAndFeel.current
    val root = remember {
        JTreeNode(
            "Root",
            listOf(
                JTreeNode("Set 001", listOf(JTreeNode("111111111"), JTreeNode("22222222222"), JTreeNode("33333"))),
                JTreeNode(
                    "Set 002",
                    listOf(JTreeNode("444444444"), JTreeNode("5555"), JTreeNode("Set 003", listOf(JTreeNode("666"), JTreeNode("777")))),
                ),
            ),
        )
    }
    var expanded by remember { mutableStateOf(setOf(root, root.children[0], root.children[1])) }
    var selected by remember { mutableStateOf<JTreeNode?>(root.children[0]) }
    val rows = flattenTreeRows(root, expanded)
    ScrollableExample {
        DemoSection("Tree row rollover from a mouse motion listener") {
            Column(
                Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .background(look.colors.background)
                    .border(1.dp, look.colors.border)
                    .padding(4.dp),
            ) {
                rows.forEach { (node, depth) ->
                    val source = remember(node) { MutableInteractionSource() }
                    val hovered by source.collectIsHoveredAsState()
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .height(24.dp)
                            .background(if (hovered) Color(0xFFDCF0FF) else Color.Transparent)
                            .hoverable(source)
                            .clickable {
                                selected = node
                                if (node.children.isNotEmpty()) {
                                    expanded = if (node in expanded) expanded - node else expanded + node
                                }
                            }
                            .padding(start = (depth * 16).dp, end = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        JLabel(
                            if (node.children.isEmpty()) "•" else if (node in expanded) "▾" else "▸",
                            Modifier.width(18.dp),
                            color = look.colors.treeLine,
                        )
                        JLabel(
                            node.label,
                            color = if (selected == node) look.colors.selectionForeground else look.colors.foreground,
                        )
                    }
                }
            }
            HintText("Each tree row highlights under the pointer; clicking selects it and toggles its children.")
        }
        OutputBox("Selected node: ${selected?.label ?: "none"}")
    }
}

// ---------------------------------------------------------------------------
// 8. RolloverBooleanRenderer
// ---------------------------------------------------------------------------

@Composable
fun RolloverBooleanRendererTip() {
    val look = LocalSwingLookAndFeel.current
    var rows by remember {
        mutableStateOf(
            listOf(
                listOf("aaa", "12", "true"),
                listOf("bbb", "5", "false"),
                listOf("CCC", "92", "true"),
                listOf("DDD", "0", "false"),
            ),
        )
    }
    var hoveredCell by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    ScrollableExample {
        DemoSection("Rollover cell renderer with a boolean editor") {
            Row(
                Modifier.fillMaxWidth().height(28.dp).background(look.colors.tableHeaderBackground),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                listOf("String", "Integer", "Boolean").forEach {
                    JLabel(it, Modifier.weight(1f).padding(horizontal = 6.dp), fontWeight = FontWeight.Bold)
                }
            }
            rows.forEachIndexed { rowIndex, row ->
                Row(
                    Modifier.fillMaxWidth().height(30.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    row.forEachIndexed { columnIndex, value ->
                        val source = remember(rowIndex, columnIndex) { MutableInteractionSource() }
                        val hovered by source.collectIsHoveredAsState()
                        Box(
                            Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .background(
                                    if (hovered || hoveredCell == rowIndex to columnIndex) {
                                        look.colors.alternateRowBackground
                                    } else {
                                        Color.Transparent
                                    },
                                )
                                .hoverable(source)
                                .clickable { hoveredCell = rowIndex to columnIndex }
                                .padding(horizontal = 6.dp),
                            contentAlignment = Alignment.CenterStart,
                        ) {
                            if (columnIndex == 2) {
                                JCheckBox("", value == "true", { checked ->
                                    rows = rows.toMutableList().also {
                                        it[rowIndex] = row.toMutableList().also { line ->
                                            line[2] = if (checked) "true" else "false"
                                        }
                                    }
                                })
                            } else {
                                JLabel(value)
                            }
                        }
                    }
                }
            }
            HintText("The cell under the pointer is painted and a boolean cell exposes an editable checkbox renderer.")
        }
        OutputBox(rows.joinToString(" | ") { it.joinToString(", ") })
    }
}

// ---------------------------------------------------------------------------
// 9. RolloverConnectionLines
// ---------------------------------------------------------------------------

@Composable
fun RolloverConnectionLinesTip() {
    val look = LocalSwingLookAndFeel.current
    val root = remember {
        JTreeNode(
            "Root",
            listOf(
                JTreeNode("Set 001", listOf(JTreeNode("111"), JTreeNode("222"))),
                JTreeNode("Set 002", listOf(JTreeNode("333"), JTreeNode("444"))),
            ),
        )
    }
    var expanded by remember { mutableStateOf(setOf(root, root.children[0], root.children[1])) }
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    val rows = flattenTreeRows(root, expanded)
    ScrollableExample {
        DemoSection("Connection lines painted only during rollover") {
            Column(
                Modifier
                    .fillMaxWidth()
                    .height(190.dp)
                    .background(look.colors.background)
                    .border(1.dp, look.colors.border)
                    .hoverable(interaction)
                    .padding(4.dp),
            ) {
                rows.forEach { (node, depth) ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .height(24.dp)
                            .clickable {
                                if (node.children.isNotEmpty()) {
                                    expanded = if (node in expanded) expanded - node else expanded + node
                                }
                            },
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        if (depth > 0) {
                            Canvas(Modifier.width(16.dp).height(24.dp)) {
                                val line = if (hovered) look.colors.treeLine else Color.Transparent
                                drawLine(line, Offset(size.width * 0.5f, 0f), Offset(size.width * 0.5f, size.height * 0.5f), 1.dp.toPx())
                                drawLine(line, Offset(size.width * 0.5f, size.height * 0.5f), Offset(size.width, size.height * 0.5f), 1.dp.toPx())
                            }
                        } else {
                            Box(Modifier.width(16.dp))
                        }
                        JLabel(
                            if (node.children.isEmpty()) "•" else if (node in expanded) "▾" else "▸",
                            Modifier.width(16.dp),
                            color = look.colors.treeLine,
                        )
                        JLabel(node.label, modifier = Modifier.padding(start = (depth * 8).dp))
                    }
                }
            }
            HintText("Hovering the tree paints the vertical and elbow segments; moving out hides them again.")
        }
        OutputBox("Rollover: ${if (hovered) "lines visible" else "lines hidden"}")
    }
}

// ---------------------------------------------------------------------------
// 10. RolloverTreeOnlyWhenPopupHidden
// ---------------------------------------------------------------------------

@Composable
fun RolloverTreeOnlyWhenPopupHiddenTip() {
    val look = LocalSwingLookAndFeel.current
    val folders = listOf("Documents", "Downloads", "Pictures")
    val filesFor = mapOf(
        "Documents" to listOf("notes.txt", "todo.md"),
        "Downloads" to listOf("archive.zip", "installer.dmg"),
        "Pictures" to listOf("logo.png", "screenshot.png"),
    )
    var selectedFolder by remember { mutableIntStateOf(0) }
    var selectedFile by remember { mutableStateOf<Int?>(null) }
    var popupVisible by remember { mutableStateOf(false) }
    var offset by remember { mutableStateOf(IntOffset.Zero) }
    var status by remember { mutableStateOf("Select a folder or file") }
    val fileNames = filesFor.getValue(folders[selectedFolder])
    ScrollableExample {
        DemoSection("Rollover is suppressed while the popup is visible") {
            Box(Modifier.fillMaxWidth().height(180.dp)) {
                Row(Modifier.fillMaxSize(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Column(
                        Modifier.weight(1f).fillMaxHeight().border(1.dp, look.colors.border).padding(3.dp),
                    ) {
                        folders.forEachIndexed { index, folder ->
                            val source = remember(index) { MutableInteractionSource() }
                            val hovered by source.collectIsHoveredAsState()
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .height(26.dp)
                                    .background(
                                        when {
                                            selectedFolder == index -> look.colors.selectionBackground
                                            hovered && !popupVisible -> Color(0xFF6496C8)
                                            else -> Color.Transparent
                                        },
                                    )
                                    .hoverable(source)
                                    .clickable {
                                        selectedFolder = index
                                        selectedFile = null
                                    }
                                    .padding(horizontal = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                JLabel("📁", Modifier.width(20.dp))
                                JLabel(folder)
                            }
                        }
                    }
                    Column(
                        Modifier.weight(1f).fillMaxHeight().border(1.dp, look.colors.border).padding(3.dp),
                    ) {
                        fileNames.forEachIndexed { index, file ->
                            val source = remember(file) { MutableInteractionSource() }
                            val hovered by source.collectIsHoveredAsState()
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .height(26.dp)
                                    .background(if (hovered && !popupVisible) Color(0xFF6496C8) else Color.Transparent)
                                    .hoverable(source)
                                    .clickable { selectedFile = index }
                                    .padding(horizontal = 5.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                JLabel("📄", Modifier.width(20.dp))
                                JLabel(file)
                            }
                        }
                    }
                }
                Box(
                    Modifier.matchParentSize().pointerInput(Unit) {
                        awaitPointerEventScope {
                            while (true) {
                                val event = awaitPointerEvent(PointerEventPass.Initial)
                                if (event.type == PointerEventType.Press && event.buttons.isSecondaryPressed) {
                                    val position = event.changes.first().position
                                    offset = IntOffset(position.x.roundToInt(), position.y.roundToInt())
                                    popupVisible = true
                                    event.changes.forEach { it.consume() }
                                }
                            }
                        }
                    },
                )
                JPopupMenu(
                    entries = listOf(
                        JMenuItemModel.Action("JMenuItem1", { status = "JMenuItem1 selected"; popupVisible = false }),
                        JMenuItemModel.Action("JMenuItem2", { status = "JMenuItem2 selected"; popupVisible = false }),
                        JMenuItemModel.Action("JMenuItem3", { status = "JMenuItem3 selected"; popupVisible = false }),
                    ),
                    visible = popupVisible,
                    onDismissRequest = { popupVisible = false },
                    offset = offset,
                )
            }
            HintText("While the popup is open the row renderers stop painting the rollover colour.")
        }
        OutputBox("Folder: ${folders[selectedFolder]}   File: ${selectedFile?.let { fileNames[it] } ?: "none"}   $status")
    }
}

// ---------------------------------------------------------------------------
// 11. RootPaneBackground
// ---------------------------------------------------------------------------

@Composable
fun RootPaneBackgroundTip() {
    val look = LocalSwingLookAndFeel.current
    var textured by remember { mutableStateOf(true) }
    var status by remember { mutableStateOf("Desktop ready") }
    ScrollableExample {
        DemoSection("Checker texture painted by the root pane") {
            JRootPane(
                modifier = Modifier.fillMaxWidth().height(230.dp),
                menuBar = {
                    JMenuBar(
                        listOf(
                            JMenuModel(
                                "File",
                                listOf(
                                    JMenuItemModel.Action("Open", { status = "File > Open" }),
                                    JMenuItemModel.Action("Exit", { status = "File > Exit" }),
                                ),
                            ),
                            JMenuModel("Edit", listOf(JMenuItemModel.Action("Undo", { status = "Edit > Undo" }))),
                        ),
                        Modifier.fillMaxWidth(),
                    )
                },
            ) {
                JDesktopPane(Modifier.fillMaxSize()) {
                    if (textured) {
                        Box(
                            Modifier
                                .matchParentSize()
                                .checkerboard(Color(0xFFEFEFEF), Color(0xFFD7D7D7), 12.dp),
                        )
                    }
                    JInternalFrame(
                        "InternalFrame",
                        Modifier.padding(14.dp),
                        closable = true,
                        onClose = { status = "Internal frame closed" },
                    ) {
                        Box(
                            Modifier.fillMaxSize().background(look.colors.panelBackground.copy(alpha = 0.82f)),
                            contentAlignment = Alignment.Center,
                        ) {
                            JButton("button", { status = "button pressed" })
                        }
                    }
                }
            }
            JCheckBox("Paint checker texture", textured, { textured = it })
            HintText("The texture is translucent, so the internal frame and its content float above the root pane background.")
        }
        OutputBox(status)
    }
}

// ---------------------------------------------------------------------------
// 12. RotateAnimatedGifImageIcon
// ---------------------------------------------------------------------------

@Composable
fun RotateAnimatedGifImageIconTip() {
    val look = LocalSwingLookAndFeel.current
    var animate by remember { mutableStateOf(true) }
    val transition = rememberInfiniteTransition(label = "rotate-gif")
    val angle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(1400, easing = LinearEasing), RepeatMode.Restart),
        label = "rotate-gif-angle",
    )
    ScrollableExample {
        DemoSection("Animated image icon wrapped with a rotation") {
            Box(Modifier.fillMaxWidth().height(150.dp), contentAlignment = Alignment.Center) {
                Canvas(Modifier.size(120.dp)) {
                    rotate(if (animate) angle else 0f) {
                        val center = Offset(size.width / 2f, size.height / 2f)
                        drawCircle(look.colors.accent.copy(alpha = 0.25f), radius = size.minDimension * 0.45f, center = center)
                        drawCircle(look.colors.accent, radius = size.minDimension * 0.16f, center = center)
                        drawArc(
                            color = look.colors.accent,
                            startAngle = 0f,
                            sweepAngle = 90f,
                            useCenter = true,
                            topLeft = Offset(size.width * 0.18f, size.height * 0.18f),
                            size = Size(size.width * 0.64f, size.height * 0.64f),
                        )
                    }
                }
            }
            JCheckBox("Animate icon", animate, { animate = it })
            HintText("The image is painted through a quadrant rotation; clearing the checkbox freezes the current phase at zero.")
        }
    }
}

// ---------------------------------------------------------------------------
// 13. RotateTabRuns
// ---------------------------------------------------------------------------

@Composable
fun RotateTabRunsTip() {
    val titles = listOf(
        "111111111111111111111111",
        "2",
        "3333333333333333333333333333",
        "444444444444",
    )
    var rotateRuns by remember { mutableStateOf(true) }
    var selected by remember { mutableIntStateOf(0) }
    ScrollableExample {
        DemoSection("Tabs either rotate into runs or stay on one run") {
            JTabbedPane(
                tabs = titles.mapIndexed { index, title ->
                    JTab(title) {
                        Box(Modifier.fillMaxSize().padding(12.dp), contentAlignment = Alignment.Center) {
                            JLabel("Page ${index + 1}")
                        }
                    }
                },
                selectedIndex = selected,
                onSelectedIndexChange = { selected = it },
                modifier = Modifier.fillMaxWidth().height(150.dp),
                tabLayoutPolicy = if (rotateRuns) SwingTabLayoutPolicy.Wrap else SwingTabLayoutPolicy.Scroll,
            )
            JCheckBox("Allow tab runs to rotate", rotateRuns, { rotateRuns = it })
            HintText("With rotation enabled the long tab strip wraps into multiple runs; disabling it keeps a single scrollable run.")
        }
        OutputBox("Selected tab: ${titles[selected]}")
    }
}

// ---------------------------------------------------------------------------
// 14. RotatedIcon
// ---------------------------------------------------------------------------

@Composable
fun RotatedIconTip() {
    val look = LocalSwingLookAndFeel.current
    var angle by remember { mutableFloatStateOf(0f) }
    ScrollableExample {
        DemoSection("Icon rendered at quarter-turn angles") {
            Box(Modifier.fillMaxWidth().height(170.dp), contentAlignment = Alignment.Center) {
                Canvas(Modifier.size(140.dp)) {
                    rotate(angle) {
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val outer = size.minDimension * 0.44f
                        val inner = outer * 0.45f
                        val path = Path()
                        repeat(10) { index ->
                            val radius = if (index % 2 == 0) outer else inner
                            val rad = (-PI / 2 + index * PI / 5).toFloat()
                            val point = Offset(center.x + cos(rad) * radius, center.y + sin(rad) * radius)
                            if (index == 0) path.moveTo(point.x, point.y) else path.lineTo(point.x, point.y)
                        }
                        path.close()
                        drawPath(path, look.colors.warning)
                    }
                }
            }
            DemoRow {
                listOf(0, 90, 180, 270).forEach { value ->
                    JButton("$value°", { angle = value.toFloat() }, Modifier.width(66.dp))
                }
            }
            JSlider(angle.roundToInt(), { angle = it.toFloat() }, Modifier.fillMaxWidth(), min = -180, max = 180)
            HintText("A quarter-turn transform is applied around the icon centre; the slider exposes intermediate angles.")
        }
        OutputBox("Rotation: ${angle.roundToInt()}°")
    }
}

// ---------------------------------------------------------------------------
// 15. RotatedVerticalTextTabs
// ---------------------------------------------------------------------------

@Composable
fun RotatedVerticalTextTabsTip() {
    val names = listOf("computer", "directory", "file")
    var leftSelected by remember { mutableIntStateOf(0) }
    var rightSelected by remember { mutableIntStateOf(0) }
    ScrollableExample {
        DemoSection("Vertical tab labels on the left and right strips") {
            Row(Modifier.fillMaxWidth().height(180.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                JTabbedPane(
                    tabs = names.map { name ->
                        JTab(name) {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { JLabel("Left: $name") }
                        }
                    },
                    selectedIndex = leftSelected,
                    onSelectedIndexChange = { leftSelected = it },
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    tabPlacement = SwingTabPlacement.Left,
                )
                JTabbedPane(
                    tabs = names.map { name ->
                        JTab(name) {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { JLabel("Right: $name") }
                        }
                    },
                    selectedIndex = rightSelected,
                    onSelectedIndexChange = { rightSelected = it },
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    tabPlacement = SwingTabPlacement.Right,
                )
            }
            HintText("The left strip paints labels rotated counter-clockwise and the right strip rotates them the other way.")
        }
        OutputBox("Left: ${names[leftSelected]}   Right: ${names[rightSelected]}")
    }
}

// ---------------------------------------------------------------------------
// 16. RotatingAnimationToggleIcon
// ---------------------------------------------------------------------------

@Composable
fun RotatingAnimationToggleIconTip() {
    val look = LocalSwingLookAndFeel.current
    val sections = listOf("System Tasks", "Other Places", "Details")
    var expandedIndex by remember { mutableIntStateOf(0) }
    var checks by remember { mutableStateOf(setOf("1111")) }
    var radio by remember { mutableStateOf("aaa") }
    ScrollableExample {
        DemoSection("Accordion with a rotating toggle icon") {
            sections.forEachIndexed { index, title ->
                val expanded = expandedIndex == index
                val rotation by animateFloatAsState(if (expanded) 90f else 0f, label = "toggle-rotation")
                Column(
                    Modifier.fillMaxWidth().border(1.dp, look.colors.border),
                ) {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .height(32.dp)
                            .background(look.colors.controlBackground)
                            .clickable { expandedIndex = if (expanded) -1 else index }
                            .padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Canvas(Modifier.size(14.dp).graphicsLayer { rotationZ = rotation }) {
                            val path = Path()
                            path.moveTo(2.dp.toPx(), 1.dp.toPx())
                            path.lineTo(12.dp.toPx(), 7.dp.toPx())
                            path.lineTo(2.dp.toPx(), 13.dp.toPx())
                            path.close()
                            drawPath(path, look.colors.foreground)
                        }
                        JLabel(title)
                    }
                    if (expanded) {
                        Column(Modifier.fillMaxWidth().padding(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            when (index) {
                                0 -> listOf("1111", "222222").forEach { item ->
                                    JCheckBox(item, item in checks, { checked ->
                                        checks = if (checked) checks + item else checks - item
                                    })
                                }

                                1 -> listOf("Desktop", "My Network Places", "My Documents", "Shared Documents").forEach {
                                    JLabel(it)
                                }

                                else -> listOf("aaa", "bbb", "ccc", "ddd").forEach { item ->
                                    JRadioButton(item, radio == item, { selected ->
                                        if (selected) radio = item
                                    })
                                }
                            }
                        }
                    }
                }
            }
            HintText("The disclosure triangle rotates from 0° to 90° while the section content expands below it.")
        }
        OutputBox("Open: ${sections.getOrNull(expandedIndex) ?: "none"}   Checks: ${checks.sorted()}   Radio: $radio")
    }
}

// ---------------------------------------------------------------------------
// 17. RotatingRainbowBorder
// ---------------------------------------------------------------------------

@Composable
fun RotatingRainbowBorderTip() {
    var animate by remember { mutableStateOf(true) }
    val transition = rememberInfiniteTransition(label = "rainbow")
    val angle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(2600, easing = LinearEasing), RepeatMode.Restart),
        label = "rainbow-angle",
    )
    val rainbow = listOf(
        Color(0xFFD30302), Color(0xFFFF5156), Color(0xFFFFDB4E),
        Color(0xFF00FE9B), Color(0xFF2DD9FE), Color(0xFF2D6BFE), Color(0xFF8F19B8),
    )
    ScrollableExample {
        DemoSection("Rotating rainbow border") {
            Box(Modifier.fillMaxWidth().height(110.dp), contentAlignment = Alignment.Center) {
                Canvas(Modifier.width(260.dp).height(100.dp)) {
                    val stroke = 5.dp.toPx()
                    val inset = stroke
                    val base = if (animate) angle else 0f
                    val steps = rainbow.size
                    for (index in 0 until steps) {
                        drawArc(
                            color = rainbow[index],
                            startAngle = base + index * (360f / steps),
                            sweepAngle = (360f / steps) + 1f,
                            useCenter = false,
                            topLeft = Offset(inset, inset),
                            size = Size(size.width - inset * 2, size.height - inset * 2),
                            style = Stroke(stroke),
                        )
                    }
                }
                JLabel("RotatingRainbowBorder")
            }
            JCheckBox("Animate rotation", animate, { animate = it })
            HintText("The arc colours are stepped around an oval and shifted by the animation clock.")
        }
    }
}

// ---------------------------------------------------------------------------
// 18. RoundButton
// ---------------------------------------------------------------------------

@Composable
fun RoundButtonTip() {
    val look = LocalSwingLookAndFeel.current
    var clicks by remember { mutableIntStateOf(0) }
    var last by remember { mutableStateOf("none") }
    ScrollableExample {
        DemoSection("Round, capsule and star-shaped buttons") {
            Row(
                Modifier.fillMaxWidth().height(110.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Box(
                    Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(look.colors.accent)
                        .clickable {
                            clicks++
                            last = "circle"
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    JLabel("Circle", color = look.colors.defaultButtonForeground)
                }
                Box(
                    Modifier
                        .width(132.dp)
                        .height(44.dp)
                        .clip(RoundedCornerShape(50))
                        .background(look.colors.buttonBackground)
                        .border(1.dp, look.colors.buttonBorder, RoundedCornerShape(50))
                        .clickable {
                            clicks++
                            last = "capsule"
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    JLabel("Rounded Corner Button")
                }
                Canvas(
                    Modifier
                        .size(70.dp)
                        .pointerInput(Unit) {
                            detectTapGestures {
                                clicks++
                                last = "star"
                            }
                        },
                ) {
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val outer = size.minDimension * 0.46f
                    val inner = outer * 0.45f
                    val path = Path()
                    repeat(10) { index ->
                        val radius = if (index % 2 == 0) outer else inner
                        val rad = (-PI / 2 + index * PI / 5).toFloat()
                        val point = Offset(center.x + cos(rad) * radius, center.y + sin(rad) * radius)
                        if (index == 0) path.moveTo(point.x, point.y) else path.lineTo(point.x, point.y)
                    }
                    path.close()
                    drawPath(path, look.colors.warning)
                }
            }
            HintText("The first two buttons use clipped shapes; the star button hit-tests its painted path through a tap detector.")
        }
        OutputBox("Clicks: $clicks   Last: $last")
    }
}

// ---------------------------------------------------------------------------
// 19. RoundDownToHalfSpinner
// ---------------------------------------------------------------------------

@Composable
fun RoundDownToHalfSpinnerTip() {
    var value by remember { mutableFloatStateOf(8.85f) }
    val minimum = 8f
    val maximum = 72f
    val down = floor(value * 2f) / 2f
    val halfUp = (value * 2f).roundToInt() / 2f
    ScrollableExample {
        DemoSection("Rounding a spinner value down to the nearest half") {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                JButton("-", { value = (value - 0.5f).coerceIn(minimum, maximum) }, Modifier.width(42.dp))
                JTextField(
                    value.toString(),
                    { input -> input.toFloatOrNull()?.let { value = it.coerceIn(minimum, maximum) } },
                    Modifier.width(110.dp),
                )
                JButton("+", { value = (value + 0.5f).coerceIn(minimum, maximum) }, Modifier.width(42.dp))
            }
            HintText("The editor keeps the typed value; the two formatters round it either down or half-up to a 0.5 step.")
        }
        OutputBox("raw ${value} → down $down   ·   raw ${value} → half-up $halfUp")
    }
}

// ---------------------------------------------------------------------------
// 20. RoundGradientBorder
// ---------------------------------------------------------------------------

@Composable
fun RoundGradientBorderTip() {
    val look = LocalSwingLookAndFeel.current
    var radius by remember { mutableIntStateOf(14) }
    val colors = listOf(
        Color(0xFFD30302), Color(0xFFFF5156), Color(0xFFFFDB4E),
        Color(0xFF00FE9B), Color(0xFF2DD9FE),
    )
    ScrollableExample {
        DemoSection("Gradient stroke around a rounded rectangle") {
            Box(Modifier.fillMaxWidth().height(90.dp), contentAlignment = Alignment.Center) {
                Canvas(Modifier.fillMaxSize()) {
                    val stroke = 4.dp.toPx()
                    val inset = stroke / 2f + 2.dp.toPx()
                    drawRoundRect(
                        brush = Brush.linearGradient(
                            colors = colors,
                            start = Offset(0f, 0f),
                            end = Offset(size.width, 0f),
                        ),
                        topLeft = Offset(inset, inset),
                        size = Size(size.width - inset * 2, size.height - inset * 2),
                        cornerRadius = CornerRadius(radius.dp.toPx()),
                        style = Stroke(stroke),
                    )
                }
                JLabel("JLabel + RoundGradientBorder")
            }
            JSlider(radius, { radius = it }, Modifier.fillMaxWidth(), min = 0, max = 36)
            HintText("A LinearGradientPaint on the border shape is replaced by a linear gradient brush; the slider changes the arc.")
        }
        OutputBox("Corner radius: $radius dp   Border: ${look.colors.border}")
    }
}

// ---------------------------------------------------------------------------
// 21. RoundImageButton
// ---------------------------------------------------------------------------

@Composable
fun RoundImageButtonTip() {
    val look = LocalSwingLookAndFeel.current
    val names = listOf("005", "003", "001", "002", "004")
    val tints = listOf(Color(0xFF4E7BFF), Color(0xFF21A179), Color(0xFFFF8C42), Color(0xFFB04EDB), Color(0xFFE05252))
    var whiteBorder by remember { mutableStateOf(true) }
    var alignmentIndex by remember { mutableIntStateOf(1) }
    var last by remember { mutableStateOf("none") }
    val verticalAlignment = when (alignmentIndex) {
        0 -> Alignment.Top
        2 -> Alignment.Bottom
        else -> Alignment.CenterVertically
    }
    ScrollableExample {
        DemoSection("Circular image buttons with rollover states") {
            Row(
                Modifier
                    .fillMaxWidth()
                    .height(96.dp)
                    .background(Color(0xFF7878A0))
                    .padding(horizontal = 10.dp),
                verticalAlignment = verticalAlignment,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                names.forEachIndexed { index, name ->
                    val source = remember { MutableInteractionSource() }
                    val hovered by source.collectIsHoveredAsState()
                    val pressed by source.collectIsPressedAsState()
                    Box(
                        Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(tints[index])
                            .border(
                                width = if (whiteBorder) 2.dp else 1.dp,
                                color = when {
                                    pressed -> Color.Black
                                    hovered -> Color.White
                                    whiteBorder -> Color.White
                                    else -> Color.Black
                                },
                                shape = CircleShape,
                            )
                            .hoverable(source)
                            .clickable(interactionSource = source, indication = null) { last = name },
                        contentAlignment = Alignment.Center,
                    ) {
                        Canvas(Modifier.size(22.dp)) {
                            when (index % 5) {
                                0 -> drawCircle(Color.White, radius = size.minDimension * 0.4f)
                                1 -> drawRect(Color.White, size = Size(size.width * 0.8f, size.height * 0.5f), topLeft = Offset(size.width * 0.1f, size.height * 0.25f))
                                2 -> {
                                    val path = Path()
                                    path.moveTo(size.width / 2f, size.height * 0.1f)
                                    path.lineTo(size.width * 0.9f, size.height * 0.9f)
                                    path.lineTo(size.width * 0.1f, size.height * 0.9f)
                                    path.close()
                                    drawPath(path, Color.White)
                                }

                                3 -> drawLine(Color.White, Offset(0f, size.height), Offset(size.width, 0f), 3.dp.toPx())
                                else -> rotate(45f) {
                                    drawRect(Color.White, size = Size(size.width * 0.55f, size.height * 0.55f), topLeft = Offset(size.width * 0.225f, size.height * 0.225f))
                                }
                            }
                        }
                    }
                }
            }
            JCheckBox("ButtonBorder Color", whiteBorder, { whiteBorder = it })
            JComboBox(listOf("Top", "Center", "Bottom"), alignmentIndex, { alignmentIndex = it }, Modifier.width(140.dp))
            HintText("Rollover and pressed states swap the circular border; the alignment combo moves the row like setAlignmentY.")
        }
        OutputBox("Pressed: $last   Alignment: ${listOf("Top", "Center", "Bottom")[alignmentIndex]}   ${look.colors.foreground}")
    }
}

// ---------------------------------------------------------------------------
// 22. RoundedCellSelectionTable
// ---------------------------------------------------------------------------

@Composable
fun RoundedCellSelectionTableTip() {
    val look = LocalSwingLookAndFeel.current
    val columns = listOf("String", "Integer", "Boolean")
    val rows = listOf(
        listOf("aaa", "12", "true"),
        listOf("bbb", "5", "false"),
        listOf("CCC", "92", "true"),
        listOf("DDD", "0", "false"),
        listOf("eee", "32", "true"),
    )
    var selected by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    ScrollableExample {
        DemoSection("Rounded cell selection") {
            Row(
                Modifier.fillMaxWidth().height(28.dp).background(look.colors.tableHeaderBackground),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                columns.forEach {
                    JLabel(it, Modifier.weight(1f).padding(horizontal = 6.dp), fontWeight = FontWeight.Bold)
                }
            }
            rows.forEachIndexed { rowIndex, row ->
                Row(Modifier.fillMaxWidth().height(30.dp)) {
                    row.forEachIndexed { columnIndex, value ->
                        val isSelected = selected == rowIndex to columnIndex
                        Box(
                            Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .padding(2.dp)
                                .drawBehind {
                                    if (isSelected) {
                                        drawRoundRect(
                                            color = look.colors.selectionBackground.copy(alpha = 0.65f),
                                            cornerRadius = CornerRadius(8.dp.toPx()),
                                        )
                                    }
                                }
                                .clickable { selected = rowIndex to columnIndex }
                                .padding(horizontal = 6.dp),
                            contentAlignment = Alignment.CenterStart,
                        ) {
                            JLabel(value)
                        }
                    }
                }
            }
            HintText("Only the clicked cell gets a rounded background; the rest of the grid stays transparent.")
        }
        OutputBox(
            selected?.let { (row, column) -> "Cell ($row, $column): ${rows[row][column]}" } ?: "No cell selected",
        )
    }
}

// ---------------------------------------------------------------------------
// 23. RoundedComboBox
// ---------------------------------------------------------------------------

@Composable
fun RoundedComboBoxTip() {
    val items = listOf("1234", "5555555555555555555555", "6789000000000", "aaa", "999999999")
    var selected by remember { mutableIntStateOf(0) }
    var editable by remember { mutableStateOf(false) }
    var text by remember { mutableStateOf(items[0]) }
    ScrollableExample {
        DemoSection("Rounded combo box, editable or not") {
            JComboBox(
                items = items,
                selectedIndex = selected,
                onSelectedIndexChange = {
                    selected = it
                    text = items[it]
                },
                modifier = Modifier.width(240.dp),
                editable = editable,
                text = text,
                onTextChange = { text = it },
            )
            JCheckBox("editable", editable, { editable = it })
            HintText("The flat look and feel paints a round-rect border; enabling the editor lets a new value be typed.")
        }
        OutputBox("Selected: ${items[selected]}   Editor text: $text")
    }
}

// ---------------------------------------------------------------------------
// 24. RoundedCornerListCellRenderer
// ---------------------------------------------------------------------------

@Composable
fun RoundedCornerListCellRendererTip() {
    val look = LocalSwingLookAndFeel.current
    val items = listOf("111", "2222", "33333")
    var selected by remember { mutableIntStateOf(0) }
    var expanded by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(10.dp)
    ScrollableExample {
        DemoSection("Drop-down rows with a rounded selection renderer") {
            Column(Modifier.width(240.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .height(32.dp)
                        .clip(shape)
                        .background(look.colors.fieldBackground)
                        .border(1.dp, look.colors.fieldBorder, shape)
                        .clickable { expanded = !expanded }
                        .padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    JLabel(items[selected], modifier = Modifier.weight(1f))
                    JLabel(if (expanded) "▲" else "▼")
                }
                if (expanded) {
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .clip(shape)
                            .background(look.colors.popupBackground)
                            .border(1.dp, look.colors.popupBorder, shape)
                            .padding(3.dp),
                    ) {
                        items.forEachIndexed { index, item ->
                            Box(
                                Modifier
                                    .fillMaxWidth()
                                    .height(28.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (index == selected) look.colors.selectionBackground else Color.Transparent)
                                    .clickable {
                                        selected = index
                                        expanded = false
                                    }
                                    .padding(horizontal = 8.dp),
                                contentAlignment = Alignment.CenterStart,
                            ) {
                                JLabel(item)
                            }
                        }
                    }
                }
            }
            HintText("The popped list uses the same rounded selection shape as a custom ListCellRenderer.")
        }
        OutputBox("Selected: ${items[selected]}   Open: $expanded")
    }
}

// ---------------------------------------------------------------------------
// 25. RoundedCornerPopupMenu
// ---------------------------------------------------------------------------

@Composable
fun RoundedCornerPopupMenuTip() {
    val look = LocalSwingLookAndFeel.current
    var root by remember {
        mutableStateOf(
            JTreeNode(
                "Root",
                listOf(
                    JTreeNode("Node 1", listOf(JTreeNode("Child 1"))),
                    JTreeNode("Node 2"),
                ),
            ),
        )
    }
    var selected by remember { mutableStateOf<JTreeNode?>(null) }
    var popupVisible by remember { mutableStateOf(false) }
    var offset by remember { mutableStateOf(IntOffset.Zero) }
    var checked by remember { mutableStateOf(true) }
    var radio by remember { mutableStateOf(false) }
    var nextId by remember { mutableIntStateOf(1) }

    fun addChild(node: JTreeNode, target: JTreeNode, child: JTreeNode): JTreeNode =
        if (node == target) {
            node.copy(children = node.children + child)
        } else {
            node.copy(children = node.children.map { addChild(it, target, child) })
        }

    fun removeNode(node: JTreeNode, target: JTreeNode): JTreeNode =
        node.copy(children = node.children.filter { it != target }.map { removeNode(it, target) })

    ScrollableExample {
        DemoSection("Rounded popup menu on a tree") {
            Box(Modifier.fillMaxWidth().height(200.dp)) {
                JTree(
                    root = root,
                    modifier = Modifier.fillMaxSize(),
                    selected = selected,
                    onSelectionChange = { selected = it },
                )
                Box(
                    Modifier.matchParentSize().pointerInput(Unit) {
                        awaitPointerEventScope {
                            while (true) {
                                val event = awaitPointerEvent(PointerEventPass.Initial)
                                if (event.type == PointerEventType.Press && event.buttons.isSecondaryPressed) {
                                    val position = event.changes.first().position
                                    offset = IntOffset(position.x.roundToInt(), position.y.roundToInt())
                                    popupVisible = true
                                    event.changes.forEach { it.consume() }
                                }
                            }
                        }
                    },
                )
                JPopupMenu(
                    entries = listOf(
                        JMenuItemModel.Action("add", {
                            val parent = selected ?: root
                            val child = JTreeNode("New node ${nextId++}")
                            root = if (parent == root) root.copy(children = root.children + child) else addChild(root, parent, child)
                            selected = child
                            popupVisible = false
                        }),
                        JMenuItemModel.Separator,
                        JMenuItemModel.Action("remove", {
                            val target = selected
                            if (target != null && target != root) {
                                root = removeNode(root, target)
                                selected = null
                            }
                            popupVisible = false
                        }),
                        JMenuItemModel.Separator,
                        JMenuItemModel.CheckBox("JCheckBoxMenuItem", checked, {
                            checked = !checked
                            popupVisible = false
                        }),
                        JMenuItemModel.Radio("JRadioButtonMenuItem", radio, {
                            radio = !radio
                            popupVisible = false
                        }),
                    ),
                    visible = popupVisible,
                    onDismissRequest = { popupVisible = false },
                    offset = offset,
                )
            }
            HintText("Add appends a child to the selected node and remove deletes the selected non-root node.")
        }
        OutputBox("Selected: ${selected?.label ?: "none"}   children of root: ${root.children.size}   ${look.colors.popupBorder}")
    }
}

// ---------------------------------------------------------------------------
// 26. RoundedCornerTableHeader
// ---------------------------------------------------------------------------

@Composable
fun RoundedCornerTableHeaderTip() {
    val look = LocalSwingLookAndFeel.current
    var year by remember { mutableIntStateOf(2021) }
    var month by remember { mutableIntStateOf(6) }
    var selectedDay by remember(year, month) { mutableStateOf<Int?>(null) }
    val themeColors = listOf(
        Color(0xFFD50B17), Color(0xFF026CB6), Color(0xFFED87AD), Color(0xFFCE306A),
        Color(0xFF48B037), Color(0xFFA462A2), Color(0xFF00BDE7), Color(0xFFEB5E31),
        Color(0xFFC80182), Color(0xFF8F1919), Color(0xFF6A318F), Color(0xFF007A70),
    )
    val first = firstWeekdayOfMonth(year, month)
    val days = daysInMonth(year, month)
    val cells = (0 until 42).map { index ->
        if (index < first || index >= first + days) null else index - first + 1
    }
    val headerColor = themeColors[(month - 1).coerceIn(0, 11)]
    ScrollableExample {
        DemoSection("Month table with a rounded, coloured header") {
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                JButton("<", {
                    if (month == 1) {
                        month = 12
                        year--
                    } else {
                        month--
                    }
                }, Modifier.width(42.dp))
                JLabel(
                    "$year / ${month.toString().padStart(2, '0')}",
                    Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    color = headerColor,
                    fontWeight = FontWeight.Bold,
                )
                JButton(">", {
                    if (month == 12) {
                        month = 1
                        year++
                    } else {
                        month++
                    }
                }, Modifier.width(42.dp))
            }
            Column(Modifier.fillMaxWidth().border(1.dp, look.colors.tableHeaderBorder)) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .height(28.dp)
                        .clip(RoundedCornerShape(topStart = 10.dp, topEnd = 10.dp))
                        .background(headerColor),
                ) {
                    listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat").forEach {
                        JLabel(
                            it,
                            Modifier.weight(1f),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
                cells.chunked(7).forEach { week ->
                    Row(Modifier.fillMaxWidth().height(26.dp)) {
                        week.forEach { day ->
                            Box(
                                Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .border(0.5.dp, look.colors.tableGrid)
                                    .drawBehind {
                                        if (day != null && day == selectedDay) {
                                            drawRoundRect(
                                                color = headerColor.copy(alpha = 0.35f),
                                                cornerRadius = CornerRadius(6.dp.toPx()),
                                            )
                                        }
                                    }
                                    .clickable(enabled = day != null) { selectedDay = day },
                                contentAlignment = Alignment.Center,
                            ) {
                                if (day != null) JLabel("$day")
                            }
                        }
                    }
                }
            }
            HintText("The header takes the colour of the selected month, and the table body is rebuilt for that month.")
        }
        OutputBox("$year / ${month.toString().padStart(2, '0')}   Selected day: ${selectedDay ?: "none"}")
    }
}

// ---------------------------------------------------------------------------
// 27. RoundedCornerTableRowSelection
// ---------------------------------------------------------------------------

@Composable
fun RoundedCornerTableRowSelectionTip() {
    val look = LocalSwingLookAndFeel.current
    val columns = listOf("A", "B", "C", "Integer")
    val rows = listOf(
        listOf("aaa", "aa", "a", "12"),
        listOf("bbb", "bb", "b", "5"),
        listOf("ccc", "cc", "c", "92"),
        listOf("ddd", "dd", "d", "0"),
    )
    var selected by remember { mutableIntStateOf(0) }
    ScrollableExample {
        DemoSection("Rounded row selection") {
            Row(
                Modifier.fillMaxWidth().height(28.dp).background(look.colors.tableHeaderBackground),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                columns.forEach {
                    JLabel(it, Modifier.weight(1f).padding(horizontal = 6.dp), fontWeight = FontWeight.Bold)
                }
            }
            rows.forEachIndexed { index, row ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .height(32.dp)
                        .padding(vertical = 3.dp)
                        .drawBehind {
                            if (selected == index) {
                                drawRoundRect(
                                    color = look.colors.selectionBackground.copy(alpha = 0.6f),
                                    cornerRadius = CornerRadius(6.dp.toPx()),
                                )
                            }
                        }
                        .clickable { selected = index }
                        .padding(horizontal = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    row.forEach {
                        JLabel(it, Modifier.weight(1f))
                    }
                }
            }
            HintText("The whole selected row is painted with one rounded rectangle behind its cells.")
        }
        OutputBox("Selected: ${rows[selected].joinToString(", ")}")
    }
}

// ---------------------------------------------------------------------------
// 28. RoundedDropDownList
// ---------------------------------------------------------------------------

@Composable
fun RoundedDropDownListTip() {
    val look = LocalSwingLookAndFeel.current
    val items = listOf("1234", "5555555555555555555555", "6789000000000", "aaa", "999999999")
    var selected by remember { mutableIntStateOf(0) }
    var expanded by remember { mutableStateOf(false) }
    val shape = RoundedCornerShape(9.dp)
    ScrollableExample {
        DemoSection("Dark rounded drop-down with an orange selection") {
            Column(Modifier.width(280.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .height(34.dp)
                        .clip(shape)
                        .background(Color.Black)
                        .border(1.dp, Color.White, shape)
                        .clickable { expanded = !expanded }
                        .padding(horizontal = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    JLabel(items[selected], Modifier.weight(1f), color = Color.White)
                    JLabel(if (expanded) "▲" else "▼", color = Color.White)
                }
                if (expanded) {
                    Column(
                        Modifier
                            .fillMaxWidth()
                            .clip(shape)
                            .background(Color.Black)
                            .border(1.dp, Color.White, shape)
                            .padding(3.dp),
                    ) {
                        items.forEachIndexed { index, item ->
                            Box(
                                Modifier
                                    .fillMaxWidth()
                                    .height(30.dp)
                                    .clip(RoundedCornerShape(7.dp))
                                    .background(if (index == selected) Color(0xFFFF8C00) else Color.Transparent)
                                    .clickable {
                                        selected = index
                                        expanded = false
                                    }
                                    .padding(horizontal = 8.dp),
                                contentAlignment = Alignment.CenterStart,
                            ) {
                                JLabel(item, color = if (index == selected) Color.Black else Color.White)
                            }
                        }
                    }
                }
            }
            HintText("The list keeps the dark combo palette and paints the selected row with a rounded orange background.")
        }
        OutputBox("Selected: ${items[selected]}   ${look.colors.popupBackground}")
    }
}

// ---------------------------------------------------------------------------
// 29. RoundedScrollPane
// ---------------------------------------------------------------------------

@Composable
fun RoundedScrollPaneTip() {
    val look = LocalSwingLookAndFeel.current
    var selected by remember { mutableIntStateOf(0) }
    val items = listOf("333333", "aaa", "1234555", "555555555555", "666666", "bbb")
    ScrollableExample {
        DemoSection("Rounded scroll pane with trimmed scroll bars") {
            JComboBox(items, selected, { selected = it }, Modifier.width(220.dp))
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(look.colors.fieldBackground)
                    .border(1.dp, look.colors.fieldBorder, RoundedCornerShape(12.dp)),
            ) {
                JScrollPane(Modifier.fillMaxSize(), border = null) {
                    Column(Modifier.fillMaxWidth().padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        repeat(40) { index ->
                            JLabel("Row ${index + 1} · ${items[index % items.size]}")
                        }
                    }
                }
            }
            HintText("The viewport is clipped to a rounded rectangle; the scroll bars stay inside that silhouette.")
        }
        OutputBox("Selected combo value: ${items[selected]}")
    }
}

// ---------------------------------------------------------------------------
// 30. RoundedSelectionHighlightPainter
// ---------------------------------------------------------------------------

@Composable
fun RoundedSelectionHighlightPainterTip() {
    val look = LocalSwingLookAndFeel.current
    val body = """
        Trail: Creating a GUI with JFC/Swing
        Lesson: Learning Swing by Example
        This lesson explains the concepts you need to
         use Swing components in building a user interface.
        First we examine the simplest Swing application you can write.
        Then we present progressively complicated examples of creating
        user interfaces using components in the javax.swing package.
        Swing components such as buttons, labels, and text areas are covered.
        https://docs.oracle.com/javase/tutorial/uiswing/learn/index.html
    """.trimIndent()
    var pattern by remember { mutableStateOf("Swing") }
    var highlight by remember { mutableStateOf(true) }
    val regex = remember(pattern) { runCatching { Regex(pattern) }.getOrNull() }
    val matches = remember(pattern, regex) {
        if (regex == null || pattern.isBlank()) emptyList() else regex.findAll(body).toList()
    }
    val annotated = remember(pattern, highlight, matches) {
        buildAnnotatedString {
            if (!highlight || matches.isEmpty()) {
                append(body)
            } else {
                var last = 0
                matches.forEach { match ->
                    append(body.substring(last, match.range.first))
                    withStyle(SpanStyle(background = look.colors.selectionBackground.copy(alpha = 0.55f))) {
                        append(match.value)
                    }
                    last = match.range.last + 1
                }
                append(body.substring(last))
            }
        }
    }
    ScrollableExample {
        DemoSection("Regex matches painted with a selection highlight") {
            JTextField(pattern, { pattern = it }, Modifier.width(240.dp), placeholder = "regex pattern")
            JCheckBox("Highlight matches", highlight, { highlight = it })
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .background(look.colors.fieldBackground)
                    .border(1.dp, look.colors.fieldBorder)
                    .verticalScroll(rememberScrollState())
                    .padding(8.dp),
            ) {
                BasicText(
                    annotated,
                    Modifier.fillMaxWidth(),
                    style = TextStyle(
                        color = look.colors.fieldForeground,
                        fontFamily = look.metrics.fontFamily,
                        fontSize = look.metrics.fontSize,
                    ),
                )
            }
            HintText("Every regex match gets the selection painter; an invalid pattern simply reports zero matches.")
        }
        OutputBox(
            when {
                pattern.isBlank() -> "Enter a pattern"
                regex == null -> "Invalid regular expression"
                else -> "${matches.size} match(es) for \"$pattern\""
            },
        )
    }
}

// ---------------------------------------------------------------------------
// 31. RoundedSelectionListCalendar
// ---------------------------------------------------------------------------

@Composable
fun RoundedSelectionListCalendarTip() {
    val look = LocalSwingLookAndFeel.current
    var year by remember { mutableIntStateOf(2021) }
    var month by remember { mutableIntStateOf(6) }
    var anchor by remember(year, month) { mutableStateOf<Int?>(null) }
    var rangeStart by remember(year, month) { mutableStateOf<Int?>(null) }
    var rangeEnd by remember(year, month) { mutableStateOf<Int?>(null) }
    val first = firstWeekdayOfMonth(year, month)
    val days = daysInMonth(year, month)
    val cells = (0 until 42).map { index ->
        if (index < first || index >= first + days) null else index - first + 1
    }
    ScrollableExample {
        DemoSection("Calendar list with a rounded day range") {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                JButton("<", {
                    if (month == 1) {
                        month = 12
                        year--
                    } else {
                        month--
                    }
                }, Modifier.width(42.dp))
                JLabel(
                    "$year / ${month.toString().padStart(2, '0')}",
                    Modifier.weight(1f),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    fontWeight = FontWeight.Bold,
                )
                JButton(">", {
                    if (month == 12) {
                        month = 1
                        year++
                    } else {
                        month++
                    }
                }, Modifier.width(42.dp))
            }
            Row(Modifier.fillMaxWidth()) {
                listOf("S", "M", "T", "W", "T", "F", "S").forEach {
                    JLabel(it, Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally, color = look.colors.disabledForeground)
                }
            }
            Column(Modifier.fillMaxWidth().border(1.dp, look.colors.border)) {
                cells.chunked(7).forEach { week ->
                    Row(Modifier.fillMaxWidth().height(28.dp)) {
                        week.forEach { day ->
                            val selected = if (day == null) {
                                false
                            } else {
                                val start = rangeStart
                                val end = rangeEnd
                                start != null && end != null && day in start..end
                            }
                            Box(
                                Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .padding(1.dp)
                                    .drawBehind {
                                        if (selected) {
                                            drawRoundRect(
                                                color = look.colors.selectionBackground.copy(alpha = 0.7f),
                                                cornerRadius = CornerRadius(10.dp.toPx()),
                                            )
                                        }
                                    }
                                    .clickable(enabled = day != null) {
                                        if (day != null) {
                                            val start = rangeStart
                                            val end = rangeEnd
                                            val currentAnchor = anchor
                                            if (currentAnchor == null) {
                                                anchor = day
                                                rangeStart = day
                                                rangeEnd = day
                                            } else if (start == end) {
                                                rangeStart = minOf(currentAnchor, day)
                                                rangeEnd = maxOf(currentAnchor, day)
                                                anchor = null
                                            } else {
                                                anchor = day
                                                rangeStart = day
                                                rangeEnd = day
                                            }
                                        }
                                    },
                                contentAlignment = Alignment.Center,
                            ) {
                                if (day != null) JLabel("$day")
                            }
                        }
                    }
                }
            }
            HintText("Click once to anchor a day, then click another day to select the rounded inclusive interval.")
        }
        val selectionStart = rangeStart
        val selectionEnd = rangeEnd
        OutputBox(
            if (selectionStart != null && selectionEnd != null) {
                "Selected ${abs(selectionEnd - selectionStart) + 1} day(s): $selectionStart..$selectionEnd"
            } else {
                "No day selected"
            },
        )
    }
}

// ---------------------------------------------------------------------------
// 32. RoundedSelectionMenuItem
// ---------------------------------------------------------------------------

@Composable
fun RoundedSelectionMenuItemTip() {
    var status by remember { mutableStateOf("Choose a menu item") }
    var popupVisible by remember { mutableStateOf(false) }
    var offset by remember { mutableStateOf(IntOffset.Zero) }
    var selected by remember { mutableStateOf<JTreeNode?>(null) }
    val root = remember { JTreeNode("Root", listOf(JTreeNode("Node 1"), JTreeNode("Node 2"))) }
    ScrollableExample {
        DemoSection("Rounded menu item selection in menus and popups") {
            JMenuBar(
                listOf(
                    JMenuModel(
                        "File",
                        listOf(
                            JMenuItemModel.Action("MenuItem1", { status = "MenuItem1" }, accelerator = "1"),
                            JMenuItemModel.Action("MenuItem2", { status = "MenuItem2" }, accelerator = "Ctrl+2"),
                            JMenuItemModel.Action("MenuItem3", { status = "MenuItem3" }, accelerator = "Shift+3"),
                        ),
                    ),
                ),
                Modifier.fillMaxWidth(),
            )
            Box(Modifier.fillMaxWidth().height(160.dp)) {
                JTree(
                    root = root,
                    modifier = Modifier.fillMaxSize(),
                    selected = selected,
                    onSelectionChange = { selected = it },
                )
                Box(
                    Modifier.matchParentSize().pointerInput(Unit) {
                        awaitPointerEventScope {
                            while (true) {
                                val event = awaitPointerEvent(PointerEventPass.Initial)
                                if (event.type == PointerEventType.Press && event.buttons.isSecondaryPressed) {
                                    val position = event.changes.first().position
                                    offset = IntOffset(position.x.roundToInt(), position.y.roundToInt())
                                    popupVisible = true
                                    event.changes.forEach { it.consume() }
                                }
                            }
                        }
                    },
                )
                JPopupMenu(
                    entries = listOf(
                        JMenuItemModel.Action("MenuItem4", { status = "MenuItem4"; popupVisible = false }, accelerator = "1"),
                        JMenuItemModel.Action("MenuItem5", { status = "MenuItem5"; popupVisible = false }, accelerator = "Ctrl+2"),
                        JMenuItemModel.Action("MenuItem6", { status = "MenuItem6"; popupVisible = false }, accelerator = "Shift+3"),
                    ),
                    visible = popupVisible,
                    onDismissRequest = { popupVisible = false },
                    offset = offset,
                )
            }
            HintText("Menu and popup entries share the rounded highlight; accelerators are shown at the trailing edge.")
        }
        OutputBox(status)
    }
}

// ---------------------------------------------------------------------------
// 33. RoundedSelectionTree
// ---------------------------------------------------------------------------

@Composable
fun RoundedSelectionTreeTip() {
    val look = LocalSwingLookAndFeel.current
    val root = remember {
        JTreeNode(
            "Root",
            listOf(
                JTreeNode("Set 001", listOf(JTreeNode("111"), JTreeNode("222"), JTreeNode("333"))),
                JTreeNode("Set 002", listOf(JTreeNode("444"), JTreeNode("555"))),
            ),
        )
    }
    var expanded by remember { mutableStateOf(setOf(root, root.children[0], root.children[1])) }
    var selected by remember { mutableStateOf<JTreeNode?>(root.children[0]) }
    var rounded by remember { mutableStateOf(true) }
    val rows = flattenTreeRows(root, expanded)
    ScrollableExample {
        DemoSection("Rounded selection bar behind tree rows") {
            Column(
                Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .background(look.colors.background)
                    .border(1.dp, look.colors.border)
                    .padding(4.dp),
            ) {
                rows.forEach { (node, depth) ->
                    val isSelected = selected == node
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .height(24.dp)
                            .padding(horizontal = 2.dp)
                            .drawBehind {
                                if (isSelected) {
                                    if (rounded) {
                                        drawRoundRect(
                                            color = look.colors.selectionBackground.copy(alpha = 0.65f),
                                            cornerRadius = CornerRadius(9.dp.toPx()),
                                        )
                                    } else {
                                        drawRect(look.colors.selectionBackground.copy(alpha = 0.65f))
                                    }
                                }
                            }
                            .clickable {
                                selected = node
                                if (node.children.isNotEmpty()) {
                                    expanded = if (node in expanded) expanded - node else expanded + node
                                }
                            }
                            .padding(start = (depth * 16).dp + 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        JLabel(
                            if (node.children.isEmpty()) "•" else if (node in expanded) "▾" else "▸",
                            Modifier.width(16.dp),
                            color = look.colors.treeLine,
                        )
                        JLabel(node.label)
                    }
                }
            }
            JCheckBox("Rounded selection", rounded, { rounded = it })
            HintText("The highlight is painted before the renderer: clear the checkbox to compare a plain rectangle.")
        }
        OutputBox("Selected: ${selected?.label ?: "none"}")
    }
}

// ---------------------------------------------------------------------------
// 34. RoundedTextField
// ---------------------------------------------------------------------------

@Composable
fun RoundedTextFieldTip() {
    val look = LocalSwingLookAndFeel.current
    var first by remember { mutableStateOf("1111111111111111") }
    var second by remember { mutableStateOf("2222222222222") }
    var opaque by remember { mutableStateOf(true) }
    ScrollableExample {
        DemoSection("Rounded text fields over a texture") {
            Column(
                Modifier
                    .fillMaxWidth()
                    .checkerboard(Color(0xFFF7F7F7), Color(0xFFDCDCDC), 10.dp)
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                JPanel(border = SwingBorder.Titled("Override paintComponent")) {
                    Box(Modifier.fillMaxWidth().padding(8.dp)) {
                        JTextField(first, { first = it }, Modifier.fillMaxWidth())
                    }
                }
                JPanel(border = SwingBorder.Titled("setBorder(RoundedCornerBorder)")) {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .padding(8.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (opaque) look.colors.fieldBackground else Color.Transparent)
                            .padding(2.dp),
                    ) {
                        JTextField(second, { second = it }, Modifier.fillMaxWidth())
                    }
                }
            }
            DemoRow {
                JRadioButton("default", opaque, { if (it) opaque = true })
                JRadioButton("setOpaque(false) + texture", !opaque, { if (it) opaque = false })
            }
            HintText("With the radio on the second field's background becomes transparent so the checker texture shows through.")
        }
        OutputBox("$first / $second   opaque=$opaque")
    }
}

// ---------------------------------------------------------------------------
// 35. RoundedTitledBorder
// ---------------------------------------------------------------------------

@Composable
fun RoundedTitledBorderTip() {
    val look = LocalSwingLookAndFeel.current
    var arc by remember { mutableIntStateOf(10) }
    var text by remember { mutableStateOf("Rounded titled border content.\nThe title sits on the top edge.") }
    ScrollableExample {
        DemoSection("Rounded border with a title chip") {
            Box(Modifier.fillMaxWidth().height(160.dp)) {
                Canvas(Modifier.fillMaxSize()) {
                    val inset = 2.dp.toPx()
                    drawRoundRect(
                        color = look.colors.border,
                        topLeft = Offset(inset, inset),
                        size = Size(size.width - inset * 2, size.height - inset * 2),
                        cornerRadius = CornerRadius(arc.dp.toPx()),
                        style = Stroke(2.dp.toPx()),
                    )
                }
                Box(
                    Modifier
                        .offset(x = 18.dp, y = (-9).dp)
                        .background(look.colors.panelBackground)
                        .padding(horizontal = 6.dp),
                ) {
                    JLabel("Title001", fontWeight = FontWeight.Bold)
                }
                JTextArea(text, { text = it }, Modifier.fillMaxWidth().height(110.dp).offset(y = 18.dp).padding(horizontal = 12.dp))
            }
            JSlider(arc, { arc = it }, Modifier.fillMaxWidth(), min = 0, max = 28)
            HintText("The title is painted above the rounded outline; the slider changes the corner arc of the border.")
        }
        OutputBox("Arc: $arc dp")
    }
}

// ---------------------------------------------------------------------------
// 36. RoundingSpecificCorners
// ---------------------------------------------------------------------------

@Composable
fun RoundingSpecificCornersTip() {
    val look = LocalSwingLookAndFeel.current
    var corners by remember { mutableStateOf(setOf("TL", "TR", "BR", "BL")) }
    var styleIndex by remember { mutableIntStateOf(0) }
    val styles = listOf("ROUND_RECTANGLE2D", "SUBTRACT", "PATH2D1", "PATH2D2")
    val labels = listOf("TL", "TR", "BR", "BL")
    ScrollableExample {
        DemoSection("Rounding only the chosen corners") {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                labels.forEach { corner ->
                    JCheckBox(corner, corner in corners, { checked ->
                        corners = if (checked) corners + corner else corners - corner
                    })
                }
            }
            JComboBox(styles, styleIndex, { styleIndex = it }, Modifier.width(200.dp))
            Box(Modifier.fillMaxWidth().height(150.dp).background(look.colors.panelBackground).border(1.dp, look.colors.border)) {
                Canvas(Modifier.fillMaxSize()) {
                    val inset = size.minDimension * 0.1f
                    val width = size.width - inset * 2
                    val height = size.height - inset * 2
                    val radius = when (styleIndex) {
                        0 -> 26f
                        1 -> 20f
                        2 -> 16f
                        else -> 12f
                    }.dp.toPx()
                    val path = roundedCornerPath(
                        width = width,
                        height = height,
                        radius = radius,
                        topLeft = "TL" in corners,
                        topRight = "TR" in corners,
                        bottomRight = "BR" in corners,
                        bottomLeft = "BL" in corners,
                    )
                    translate(inset, inset) {
                        drawPath(
                            path = path,
                            color = when (styleIndex) {
                                0 -> look.colors.foreground
                                1 -> look.colors.error
                                2 -> look.colors.success
                                else -> look.colors.info
                            },
                            style = Stroke(3.dp.toPx()),
                        )
                        if (styleIndex == 3) {
                            drawPath(
                                path = path,
                                color = look.colors.border,
                                style = Stroke(2.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f))),
                            )
                        }
                    }
                }
            }
            HintText("Each corner arc can be included or omitted independently; the style selector swaps construction/colour.")
        }
        OutputBox("Corners: ${labels.filter { it in corners }.joinToString(", ").ifEmpty { "none" }}   Style: ${styles[styleIndex]}")
    }
}

// ---------------------------------------------------------------------------
// 37. RowFilterComparisonType
// ---------------------------------------------------------------------------

@Composable
fun RowFilterComparisonTypeTip() {
    val values = listOf(3, 8, 17, 25, 33, 42, 50, 58, 64, 72, 77, 81, 88, 95, 99)
    val types = listOf("GREATER", "GREATER_OR_EQUAL", "EQUAL", "LESS_OR_EQUAL", "LESS")
    var enabled by remember { mutableStateOf(true) }
    var threshold by remember { mutableIntStateOf(50) }
    var typeIndex by remember { mutableIntStateOf(0) }
    val shown = if (!enabled) {
        values
    } else {
        values.filter { value ->
            when (typeIndex) {
                0 -> value > threshold
                1 -> value >= threshold
                2 -> value == threshold
                3 -> value <= threshold
                else -> value < threshold
            }
        }
    }
    ScrollableExample {
        DemoSection("Number filter with a comparison type") {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                JCheckBox("setRowFilter", enabled, { enabled = it })
                JSpinner(threshold, { threshold = it }, Modifier.width(95.dp), min = 0, max = 100, step = 5)
                JComboBox(types, typeIndex, { typeIndex = it }, Modifier.width(170.dp), enabled = enabled)
            }
            JScrollPane(Modifier.fillMaxWidth().height(190.dp)) {
                JTable(
                    columns = listOf(JTableColumn("Integer(0..100)")),
                    rows = shown.map { listOf("$it") },
                    modifier = Modifier.fillMaxSize(),
                )
            }
            HintText("The spinner and comparison type rebuild the row filter; clearing the checkbox shows every row.")
        }
        OutputBox("${shown.size} of ${values.size} rows   ${types[typeIndex]} $threshold")
    }
}

// ---------------------------------------------------------------------------
// 38. RowGroupInTable
// ---------------------------------------------------------------------------

@Composable
fun RowGroupInTableTip() {
    val look = LocalSwingLookAndFeel.current
    val data = remember {
        listOf(
            Triple("colors", "blue", 1),
            Triple("colors", "violet", 2),
            Triple("colors", "red", 3),
            Triple("colors", "yellow", 4),
            Triple("sports", "baseball", 23),
            Triple("sports", "soccer", 22),
            Triple("sports", "football", 21),
            Triple("sports", "hockey", 20),
            Triple("food", "hot dogs", 10),
            Triple("food", "pizza", 11),
            Triple("food", "ravioli", 12),
            Triple("food", "bananas", 13),
        )
    }
    var sortIndex by remember { mutableIntStateOf(0) }
    val sorted = when (sortIndex) {
        1 -> data.sortedWith(compareBy({ it.first }, { it.second }))
        2 -> data.sortedWith(compareBy({ it.first }, { it.third }))
        else -> data
    }
    val groups = sorted.groupBy { it.first }
    ScrollableExample {
        DemoSection("Rows grouped by the first column") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                JComboBox(
                    listOf("Original", "Group, Name", "Group, Count"),
                    sortIndex,
                    { sortIndex = it },
                    Modifier.width(180.dp),
                )
                JButton("clear SortKeys", { sortIndex = 0 })
            }
            Row(
                Modifier.fillMaxWidth().height(28.dp).background(look.colors.tableHeaderBackground),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                JLabel("Group", Modifier.weight(1f).padding(horizontal = 6.dp), fontWeight = FontWeight.Bold)
                JLabel("Name", Modifier.weight(1f).padding(horizontal = 6.dp), fontWeight = FontWeight.Bold)
                JLabel("Count", Modifier.weight(1f).padding(horizontal = 6.dp), fontWeight = FontWeight.Bold)
            }
            JScrollPane(Modifier.fillMaxWidth().height(230.dp), horizontalScrollBarPolicy = SwingScrollBarPolicy.Never) {
                Column(Modifier.fillMaxWidth()) {
                    groups.forEach { (group, entries) ->
                        Row(
                            Modifier.fillMaxWidth().height(26.dp).background(look.colors.alternateRowBackground).padding(horizontal = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            JLabel(group, fontWeight = FontWeight.Bold)
                        }
                        entries.forEach { entry ->
                            Row(
                                Modifier.fillMaxWidth().height(24.dp).padding(horizontal = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                JLabel("", Modifier.weight(1f))
                                JLabel(entry.second, Modifier.weight(1f))
                                JLabel("${entry.third}", Modifier.weight(1f))
                            }
                        }
                    }
                }
            }
            HintText("The group cell is painted once per group; sorting keys can be reset like setSortKeys(null).")
        }
        OutputBox("Groups: ${groups.keys.joinToString(", ")}   Rows: ${sorted.size}")
    }
}

// ---------------------------------------------------------------------------
// 39. RowHeaderStyle
// ---------------------------------------------------------------------------

@Composable
fun RowHeaderStyleTip() {
    val look = LocalSwingLookAndFeel.current
    val columns = listOf("String", "Integer", "Boolean")
    val rows = listOf(
        listOf("aaa", "12", "true"),
        listOf("bbb", "5", "false"),
        listOf("ccc", "92", "true"),
        listOf("ddd", "0", "false"),
    )
    var selected by remember { mutableIntStateOf(0) }
    ScrollableExample {
        DemoSection("First column styled as a row header") {
            Row(
                Modifier.fillMaxWidth().height(28.dp).background(look.colors.tableHeaderBackground),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                columns.forEach {
                    JLabel(it, Modifier.weight(1f).padding(horizontal = 6.dp), fontWeight = FontWeight.Bold)
                }
            }
            rows.forEachIndexed { index, row ->
                val source = remember(index) { MutableInteractionSource() }
                val hovered by source.collectIsHoveredAsState()
                Row(
                    Modifier
                        .fillMaxWidth()
                        .height(28.dp)
                        .background(
                            when {
                                selected == index -> look.colors.selectionBackground
                                hovered -> look.colors.alternateRowBackground
                                else -> Color.Transparent
                            },
                        )
                        .hoverable(source)
                        .clickable { selected = index },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    row.forEachIndexed { columnIndex, value ->
                        Box(
                            Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .background(
                                    if (columnIndex == 0) {
                                        look.colors.tableHeaderBackground.copy(alpha = if (hovered) 0.95f else 0.6f)
                                    } else {
                                        Color.Transparent
                                    },
                                )
                                .padding(horizontal = 6.dp),
                            contentAlignment = Alignment.CenterStart,
                        ) {
                            JLabel(value, fontWeight = if (columnIndex == 0) FontWeight.Bold else null)
                        }
                    }
                }
            }
            HintText("The leading cell keeps the table-header palette and reacts to the row rollover, like a row header renderer.")
        }
        OutputBox("Selected row: ${rows[selected].joinToString(", ")}")
    }
}

// ---------------------------------------------------------------------------
// 40. RowSelection
// ---------------------------------------------------------------------------

@Composable
fun RowSelectionTip() {
    val look = LocalSwingLookAndFeel.current
    val columns = listOf("String", "Integer", "Boolean")
    val rows = listOf(
        listOf("aaa", "12", "true"),
        listOf("bbb", "5", "false"),
        listOf("CCC", "92", "true"),
        listOf("DDD", "0", "false"),
        listOf("eee", "32", "true"),
    )
    var selection by remember { mutableStateOf(0..0) }
    var anchor by remember { mutableIntStateOf(0) }
    ScrollableExample {
        DemoSection("Single interval row selection") {
            Box(Modifier.fillMaxWidth().height(170.dp)) {
                Column(Modifier.fillMaxWidth().border(1.dp, look.colors.border)) {
                    Row(
                        Modifier.fillMaxWidth().height(28.dp).background(look.colors.tableHeaderBackground),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        columns.forEach {
                            JLabel(it, Modifier.weight(1f).padding(horizontal = 6.dp), fontWeight = FontWeight.Bold)
                        }
                    }
                    rows.forEachIndexed { index, row ->
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .height(26.dp)
                                .background(if (index in selection) look.colors.selectionBackground else Color.Transparent)
                                .padding(horizontal = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            row.forEach { JLabel(it, Modifier.weight(1f)) }
                        }
                    }
                }
                Box(
                    Modifier.matchParentSize().pointerInput(rows.size) {
                        val header = 28.dp.toPx()
                        val rowHeight = 26.dp.toPx()
                        fun rowAt(y: Float): Int = ((y - header) / rowHeight).toInt().coerceIn(0, rows.lastIndex)
                        awaitPointerEventScope {
                            while (true) {
                                val down = awaitFirstDown(requireUnconsumed = false)
                                val start = rowAt(down.position.y)
                                anchor = start
                                selection = start..start
                                down.consume()
                                var event = awaitPointerEvent()
                                while (event.changes.any { it.pressed }) {
                                    val position = event.changes.first().position
                                    val current = rowAt(position.y)
                                    selection = minOf(anchor, current)..maxOf(anchor, current)
                                    event.changes.forEach { it.consume() }
                                    event = awaitPointerEvent()
                                }
                            }
                        }
                    },
                )
            }
            HintText("Press a row and drag across rows: the selection grows as one contiguous interval, like SINGLE_INTERVAL_SELECTION.")
        }
        OutputBox(
            if (selection.first == selection.last) {
                rows[selection.first].joinToString(", ")
            } else {
                "Rows ${selection.first}..${selection.last} selected (${selection.last - selection.first + 1} rows)"
            },
        )
    }
}

// ---------------------------------------------------------------------------
// Shared helpers
// ---------------------------------------------------------------------------

private fun flattenTreeRows(
    node: JTreeNode,
    expanded: Set<JTreeNode>,
    depth: Int = 0,
): List<Pair<JTreeNode, Int>> {
    val current = listOf(node to depth)
    if (node !in expanded) return current
    return current + node.children.flatMap { flattenTreeRows(it, expanded, depth + 1) }
}

private fun Modifier.checkerboard(light: Color, dark: Color, cellSize: Dp): Modifier = drawBehind {
    val cell = cellSize.toPx()
    var y = 0f
    var row = 0
    while (y < size.height) {
        var x = 0f
        var column = 0
        while (x < size.width) {
            drawRect(
                color = if ((row + column) % 2 == 0) light else dark,
                topLeft = Offset(x, y),
                size = Size(cell, cell),
            )
            x += cell
            column++
        }
        y += cell
        row++
    }
}

private fun daysInMonth(year: Int, month: Int): Int = when (month) {
    2 -> if (year % 4 == 0 && (year % 100 != 0 || year % 400 == 0)) 29 else 28
    4, 6, 9, 11 -> 30
    else -> 31
}

/** Zeller's congruence, returning 0 for Sunday. */
private fun firstWeekdayOfMonth(year: Int, month: Int): Int {
    var y = year
    var m = month
    if (m < 3) {
        m += 12
        y -= 1
    }
    val k = y % 100
    val j = y / 100
    val h = (1 + 13 * (m + 1) / 5 + k + k / 4 + j / 4 + 5 * j) % 7
    return (h + 6) % 7
}

private fun roundedCornerPath(
    width: Float,
    height: Float,
    radius: Float,
    topLeft: Boolean,
    topRight: Boolean,
    bottomRight: Boolean,
    bottomLeft: Boolean,
): Path {
    val path = Path()
    val r = radius.coerceIn(0f, minOf(width, height) / 2f)
    path.moveTo(if (topLeft) r else 0f, 0f)
    path.lineTo(if (topRight) width - r else width, 0f)
    if (topRight && r > 0f) path.arcTo(Rect(width - 2 * r, 0f, width, 2 * r), -90f, 90f, false)
    path.lineTo(width, if (bottomRight) height - r else height)
    if (bottomRight && r > 0f) path.arcTo(Rect(width - 2 * r, height - 2 * r, width, height), 0f, 90f, false)
    path.lineTo(if (bottomLeft) r else 0f, height)
    if (bottomLeft && r > 0f) path.arcTo(Rect(0f, height - 2 * r, 2 * r, height), 90f, 90f, false)
    path.lineTo(0f, if (topLeft) r else 0f)
    if (topLeft && r > 0f) path.arcTo(Rect(0f, 0f, 2 * r, 2 * r), 180f, 90f, false)
    path.close()
    return path
}
