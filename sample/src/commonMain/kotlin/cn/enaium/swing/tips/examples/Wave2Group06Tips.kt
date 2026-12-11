package cn.enaium.swing.tips.examples

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.input.pointer.isPrimaryPressed
import androidx.compose.ui.input.pointer.isSecondaryPressed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cn.enaium.swing.SwingOrientation
import cn.enaium.swing.SwingScrollBarPolicy
import cn.enaium.swing.SwingSelectionMode
import cn.enaium.swing.components.JButton
import cn.enaium.swing.components.JCheckBox
import cn.enaium.swing.components.JComboBox
import cn.enaium.swing.components.JEditorContentType
import cn.enaium.swing.components.JEditorPane
import cn.enaium.swing.components.JFileChooser
import cn.enaium.swing.components.JFileChooserMode
import cn.enaium.swing.components.JFileEntry
import cn.enaium.swing.components.JLabel
import cn.enaium.swing.components.JLayer
import cn.enaium.swing.components.JList
import cn.enaium.swing.components.JMenuItemModel
import cn.enaium.swing.components.JMenuModel
import cn.enaium.swing.components.JMenuBar
import cn.enaium.swing.components.JOptionPane
import cn.enaium.swing.components.JOptionPaneMessageType
import cn.enaium.swing.components.JPopupMenu
import cn.enaium.swing.components.JRadioButton
import cn.enaium.swing.components.JScrollBar
import cn.enaium.swing.components.JScrollPane
import cn.enaium.swing.components.JSplitPane
import cn.enaium.swing.components.JTab
import cn.enaium.swing.components.JTabbedPane
import cn.enaium.swing.components.JTable
import cn.enaium.swing.components.JTableColumn
import cn.enaium.swing.components.JTextArea
import cn.enaium.swing.components.JTextField
import cn.enaium.swing.components.JToolBar
import cn.enaium.swing.components.JTree
import cn.enaium.swing.components.JTreeNode
import cn.enaium.swing.components.MemoryFileChooserFileSystem
import cn.enaium.swing.theme.LocalSwingLookAndFeel
import cn.enaium.swing.tips.gallery.DemoSection
import cn.enaium.swing.tips.gallery.HintText
import cn.enaium.swing.tips.gallery.OutputBox
import cn.enaium.swing.tips.gallery.ScrollableExample
import kotlinx.coroutines.delay
import kotlin.math.floor
import kotlin.math.roundToInt

private data class NamedColor(val name: String, val color: Color)

private val g6Colors = listOf(
    NamedColor("RED", Color(0xFFE53935)),
    NamedColor("BLUE", Color(0xFF1E88E5)),
    NamedColor("GREEN", Color(0xFF43A047)),
    NamedColor("CYAN", Color(0xFF00ACC1)),
    NamedColor("ORANGE", Color(0xFFFB8C00)),
    NamedColor("PINK", Color(0xFFD81B60)),
    NamedColor("MAGENTA", Color(0xFF8E24AA)),
)

private val g6TableData = listOf(
    listOf("aaa", "12", "true"),
    listOf("bbb", "5", "false"),
    listOf("CCC", "92", "true"),
    listOf("DDD", "0", "false"),
)

private fun parseDisabledIndices(text: String): Set<Int> =
    text.split(',').mapNotNull { it.trim().toIntOrNull() }.toSet()

@Composable
private fun SelectionGrid(
    headers: List<String>,
    data: List<List<String>>,
    selected: Pair<Int, Int>,
    onlyFirstColumn: Boolean,
    onSelect: (Int, Int) -> Unit,
) {
    val look = LocalSwingLookAndFeel.current
    Column(Modifier.fillMaxWidth().border(1.dp, look.colors.border)) {
        Row(Modifier.fillMaxWidth().height(24.dp)) {
            headers.forEach { header ->
                Box(
                    Modifier.weight(1f).fillMaxHeight().background(look.colors.tableHeaderBackground),
                    contentAlignment = Alignment.Center,
                ) {
                    JLabel(header)
                }
            }
        }
        data.forEachIndexed { rowIndex, row ->
            Row(Modifier.fillMaxWidth().height(24.dp)) {
                row.forEachIndexed { columnIndex, value ->
                    val isSelected = selected == rowIndex to columnIndex
                    Box(
                        Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .background(
                                if (isSelected) look.colors.selectionBackground else look.colors.fieldBackground,
                            )
                            .clickable(enabled = !onlyFirstColumn || columnIndex == 0) {
                                onSelect(rowIndex, columnIndex)
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        JLabel(
                            value,
                            color = if (isSelected) look.colors.selectionForeground else look.colors.fieldForeground,
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FrameIcon(kind: Int) {
    Canvas(Modifier.size(16.dp)) {
        when (kind) {
            0 -> Unit
            1 -> Unit
            2 -> drawCircle(Color(0x33000000), size.minDimension / 2f)
            else -> {
                drawCircle(Color(0xFF2E7D32), size.minDimension / 2f)
                drawCircle(Color.White, size.minDimension / 5f)
            }
        }
    }
}

@Composable
private fun BumpsFrame(title: String, bumps: Boolean, active: Boolean) {
    val look = LocalSwingLookAndFeel.current
    Column(
        Modifier
            .width(210.dp)
            .border(1.dp, look.colors.windowBorder)
            .background(look.colors.panelBackground),
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(24.dp)
                .background(if (active) look.colors.titleBarBackground else look.colors.titleBarInactiveBackground),
        ) {
            if (bumps) {
                Canvas(Modifier.fillMaxSize()) {
                    val shadow = if (active) look.colors.controlDarkShadow else look.colors.controlShadow
                    drawCircle(shadow, 1.dp.toPx(), Offset(2.dp.toPx(), 2.dp.toPx()))
                    drawCircle(shadow, 1.dp.toPx(), Offset(size.width - 2.dp.toPx(), 2.dp.toPx()))
                    drawLine(
                        shadow,
                        Offset(0f, size.height - 1.dp.toPx()),
                        Offset(size.width, size.height - 1.dp.toPx()),
                        1.dp.toPx(),
                    )
                }
            }
            JLabel(
                title,
                color = if (active) look.colors.titleBarForeground else look.colors.titleBarInactiveForeground,
                modifier = Modifier.align(Alignment.CenterStart).padding(start = 8.dp),
            )
        }
        Box(Modifier.fillMaxWidth().height(58.dp), contentAlignment = Alignment.Center) {
            JLabel("window content")
        }
    }
}

private suspend fun PointerInputScope.detectReorder(
    indices: IntRange,
    allowSecondary: Boolean = false,
    indexAt: (Offset) -> Int,
    onMove: (Int, Int) -> Unit,
) {
    awaitEachGesture {
        var event = awaitPointerEvent(PointerEventPass.Initial)
        while (event.changes.none { it.pressed }) event = awaitPointerEvent(PointerEventPass.Initial)
        val down = event.changes.first { it.pressed }
        if (down.type == PointerType.Mouse && !event.buttons.isPrimaryPressed &&
            !(allowSecondary && event.buttons.isSecondaryPressed)
        ) return@awaitEachGesture
        val from = indexAt(down.position)
        if (from !in indices) return@awaitEachGesture
        var dragging = false
        do {
            val change = awaitPointerEvent(PointerEventPass.Initial).changes.firstOrNull { it.id == down.id }
                ?: return@awaitEachGesture
            if (change.isConsumed) return@awaitEachGesture
            if ((change.position - down.position).getDistance() > viewConfiguration.touchSlop) dragging = true
            if (dragging) {
                change.consume()
                if (!change.pressed) {
                    val to = indexAt(change.position).coerceIn(indices)
                    if (from != to) onMove(from, to)
                }
            }
        } while (change.pressed)
    }
}

@Composable
private fun DragReorderList(
    items: List<String>,
    onMove: (Int, Int) -> Unit,
    modifier: Modifier = Modifier,
    alternating: Boolean = false,
) {
    var selected by remember { mutableStateOf(setOf(0)) }
    val rowHeight = LocalSwingLookAndFeel.current.metrics.listRowHeight
    JList(
        items = items,
        selectedIndices = selected,
        onSelectionChange = { selected = it },
        modifier = modifier.pointerInput(items, rowHeight) {
            val height = rowHeight.roundToPx()
            detectReorder(items.indices, indexAt = { floor(it.y / height).toInt() }) { from, to ->
                onMove(from, to)
                selected = setOf(to)
            }
        },
        selectionMode = SwingSelectionMode.Single,
        alternatingRows = alternating,
    )
}

@Composable
fun DisableColumnReorderingTip() {
    var allowReordering by remember { mutableStateOf(true) }
    var columns by remember { mutableStateOf(listOf("String", "Integer", "Boolean")) }
    var rows by remember { mutableStateOf(g6TableData) }
    val look = LocalSwingLookAndFeel.current

    fun moveColumn(from: Int, to: Int) {
        if (from == to || from !in columns.indices || to !in columns.indices) return
        columns = columns.toMutableList().also { it.add(to, it.removeAt(from)) }
        rows = rows.map { row -> row.toMutableList().also { it.add(to, it.removeAt(from)) } }
    }

    ScrollableExample {
        DemoSection("Disable column reordering") {
            JCheckBox("Disable reordering by dragging columns", !allowReordering, { allowReordering = !it })
            Row(Modifier.fillMaxWidth().height(26.dp).pointerInput(columns, allowReordering) {
                if (!allowReordering) return@pointerInput
                detectReorder(columns.indices, indexAt = { position ->
                    floor(position.x * columns.size / size.width).toInt()
                }, onMove = ::moveColumn)
            }) {
                columns.forEach { title ->
                    Box(
                        Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .background(look.colors.tableHeaderBackground),
                        contentAlignment = Alignment.Center,
                    ) {
                        JLabel(title)
                    }
                }
            }
            JTable(
                columns = columns.map { JTableColumn(it) },
                rows = rows,
                showHeader = false,
                selectedRow = null,
                onSelectedRowChange = {},
            )
            HintText("Drag a header cell horizontally to move the column; the checkbox turns the drag gesture off.")
        }
        OutputBox("Columns: ${columns.joinToString(" | ")}")
    }
}

@Composable
fun DisableColumnSelectionTip() {
    var selectedAll by remember { mutableStateOf(0 to 0) }
    var selectedFirst by remember { mutableStateOf(0 to 0) }
    val headers = listOf("String", "Integer", "Boolean")
    ScrollableExample {
        DemoSection("Disable column selection") {
            JLabel("Any column selectable")
            SelectionGrid(headers, g6TableData, selectedAll, onlyFirstColumn = false) { row, column ->
                selectedAll = row to column
            }
            JLabel("Only the first column selectable")
            SelectionGrid(headers, g6TableData, selectedFirst, onlyFirstColumn = true) { row, column ->
                selectedFirst = row to column
            }
            HintText("Clicking a cell outside the first column leaves the selection unchanged in the lower table.")
        }
        OutputBox("All columns: ${selectedAll.first + 1}/${selectedAll.second + 1}   First column only: ${selectedFirst.first + 1}/${selectedFirst.second + 1}")
    }
}

@Composable
fun DisableComboPopupByVerifierTip() {
    var text by remember { mutableStateOf("abc") }
    var index by remember { mutableIntStateOf(0) }
    val verified = text.length > 5
    ScrollableExample {
        DemoSection("Input verifier blocks the popup") {
            JTextField(text, { text = it }, Modifier.width(220.dp), placeholder = "At least 5 characters")
            JComboBox(
                items = (0 until 5).map { "No.$it" },
                selectedIndex = index,
                onSelectedIndexChange = { index = it },
                modifier = Modifier.width(220.dp),
                enabled = verified,
            )
            HintText("While the text is too short the combo box stays disabled, so its popup cannot be opened.")
        }
        OutputBox(if (verified) "Verified: popup enabled" else "Enter at least 5 characters.")
    }
}

@Composable
fun DisableDefaultIconTip() {
    var iconKind by remember { mutableIntStateOf(3) }
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("Frame icon images") {
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                JRadioButton("img = null", iconKind == 0, { if (it) iconKind = 0 })
                JRadioButton("empty ImageIcon image", iconKind == 1, { if (it) iconKind = 1 })
                JRadioButton("1x1 transparent image", iconKind == 2, { if (it) iconKind = 2 })
                JRadioButton("16x16 generated icon", iconKind == 3, { if (it) iconKind = 3 })
            }
            Column(Modifier.fillMaxWidth().border(1.dp, look.colors.windowBorder)) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .height(28.dp)
                        .background(look.colors.titleBarBackground)
                        .padding(horizontal = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    FrameIcon(iconKind)
                    JLabel("Frame preview", color = look.colors.titleBarForeground)
                }
                Box(Modifier.fillMaxWidth().height(70.dp), contentAlignment = Alignment.Center) {
                    JLabel("The title bar icon follows the selected option.")
                }
            }
        }
        HintText("A null or fully transparent icon leaves the title bar without a visible image.")
    }
}

@Composable
fun DisableFilterComboBoxTip() {
    val fileSystem = remember {
        MemoryFileChooserFileSystem(
            homePath = "Documents",
            entries = listOf(
                JFileEntry("Projects", "Documents/Projects", isDirectory = true),
                JFileEntry("Images", "Documents/Images", isDirectory = true),
                JFileEntry("README.md", "Documents/README.md", size = 2840),
            ),
        )
    }
    var directoriesOnly by remember { mutableStateOf(false) }
    var filterIndex by remember { mutableIntStateOf(0) }
    var visible by remember { mutableStateOf(false) }
    var log by remember { mutableStateOf("No selection yet.") }
    ScrollableExample {
        DemoSection("File chooser filter combo") {
            JCheckBox("DIRECTORIES_ONLY mode", directoriesOnly, { directoriesOnly = it })
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                JLabel("Files of type:")
                JComboBox(
                    items = listOf("All Files", "Text Files"),
                    selectedIndex = filterIndex,
                    onSelectedIndexChange = { filterIndex = it },
                    modifier = Modifier.width(180.dp),
                    enabled = !directoriesOnly,
                )
            }
            JButton("Open chooser", { visible = true })
            HintText("In directories-only mode the file-filter combo is disabled, matching the hidden filter row.")
        }
        OutputBox("Filter: ${listOf("All Files", "Text Files")[filterIndex]} (${if (directoriesOnly) "disabled" else "enabled"})\n$log")
    }
    JFileChooser(
        visible = visible,
        fileSystem = fileSystem,
        onDismissRequest = { visible = false },
        onApprove = { entries ->
            visible = false
            log = entries.firstOrNull()?.path ?: "Nothing selected."
        },
        title = "Choose",
        mode = if (directoriesOnly) JFileChooserMode.SelectDirectory else JFileChooserMode.Open,
    )
}

@Composable
fun DisableInputLayerTip() {
    var locked by remember { mutableStateOf(false) }
    var checked by remember { mutableStateOf(true) }
    var text by remember { mutableStateOf("") }
    LaunchedEffect(locked) {
        if (locked) {
            delay(5000)
            locked = false
        }
    }
    ScrollableExample {
        DemoSection("Disable input with a layer") {
            JButton("Stop 5sec", { locked = true })
            JLayer(
                content = {
                    Row(
                        Modifier.fillMaxWidth().padding(4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        JCheckBox("check", checked, { checked = it }, enabled = !locked)
                        JTextField(text, { text = it }, Modifier.width(150.dp), enabled = !locked)
                        JLabel("Inputs are blocked for five seconds after Stop 5sec.")
                    }
                },
            ) {
                if (locked) {
                    Box(
                        Modifier
                            .matchParentSize()
                            .background(Color.Gray.copy(alpha = 0.5f))
                            .pointerInput(Unit) {
                                awaitPointerEventScope {
                                    while (true) {
                                        val event = awaitPointerEvent(PointerEventPass.Initial)
                                        event.changes.forEach { it.consume() }
                                    }
                                }
                            },
                    )
                }
            }
            HintText("The layer paints a translucent cover and consumes mouse and keyboard input while running.")
        }
        OutputBox(if (locked) "Input disabled" else "Input enabled")
    }
}

@Composable
fun DisableItemComboBoxTip() {
    val items = listOf(
        "0000000000000", "111111", "222222222222", "33",
        "4444444444444444", "555555555555555555555555", "6666666666",
    )
    var text by remember { mutableStateOf("1, 2, 5") }
    var disabled by remember { mutableStateOf(parseDisabledIndices(text)) }
    var selected by remember { mutableIntStateOf(0) }
    var open by remember { mutableStateOf(false) }
    ScrollableExample {
        DemoSection("Disabled combo items") {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                JLabel("Disabled Item Index:")
                JTextField(text, { text = it }, Modifier.width(150.dp))
                JButton("init", { disabled = parseDisabledIndices(text) })
            }
            Box(Modifier.fillMaxWidth()) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .height(28.dp)
                        .border(1.dp, LocalSwingLookAndFeel.current.colors.fieldBorder)
                        .background(LocalSwingLookAndFeel.current.colors.fieldBackground)
                        .clickable { open = true }
                        .padding(horizontal = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    JLabel(items[selected], modifier = Modifier.weight(1f))
                    JLabel("▼")
                }
                JPopupMenu(
                    entries = items.mapIndexed { index, item ->
                        JMenuItemModel.Action(
                            text = item,
                            onClick = {
                                selected = index
                                open = false
                            },
                            enabled = index !in disabled,
                        )
                    },
                    visible = open,
                    onDismissRequest = { open = false },
                    minWidth = 200.dp,
                )
            }
            HintText("Disabled indices cannot be chosen from the popup; the combo shows the last valid item.")
        }
        OutputBox("Selected: ${items[selected]}   Disabled: ${disabled.sorted().joinToString(", ")}")
    }
}

@Composable
fun DisableMetalBumpsTip() {
    var bumps by remember { mutableStateOf(false) }
    ScrollableExample {
        DemoSection("Metal title-bar bumps") {
            JCheckBox("Paint Metal corner dots and bottom line", bumps, { bumps = it })
            Row(
                Modifier
                    .fillMaxWidth()
                    .height(130.dp)
                    .background(LocalSwingLookAndFeel.current.colors.desktopBackground)
                    .padding(10.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                BumpsFrame("metal (default)", bumps = true, active = true)
                BumpsFrame("bumps free", bumps = bumps, active = false)
            }
            HintText("The custom title pane keeps the same shadow lines but skips the decorative Metal bumps.")
        }
    }
}

@Composable
fun DisableMiddleMouseClickPasteTip() {
    val sample = "The quick brown fox jumps over the lazy dog."
    var defaultText by remember { mutableStateOf("Default:\n$sample\n$sample") }
    var guardedText by remember { mutableStateOf("Disable middle mouse click paste:\n$sample\n$sample") }
    var allowMiddle by remember { mutableStateOf(false) }
    ScrollableExample {
        DemoSection("Middle-click paste") {
            JCheckBox("Allow middle-click paste in the second area", allowMiddle, { allowMiddle = it })
            JButton("Simulate middle-click paste", {
                defaultText += "\n$sample"
                if (allowMiddle) guardedText += "\n$sample"
            })
            Row(Modifier.fillMaxWidth().height(150.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                JTextArea(defaultText, { defaultText = it }, Modifier.weight(1f).fillMaxHeight())
                JTextArea(guardedText, { guardedText = it }, Modifier.weight(1f).fillMaxHeight())
            }
            HintText("The guard consumes the middle-click paste before the caret can insert the clipboard text.")
        }
        OutputBox("Second area pasted: ${guardedText.lines().size - 3} time(s)")
    }
}

@Composable
fun DisableNewFolderActionTip() {
    var enabled by remember { mutableStateOf(false) }
    var folders by remember { mutableStateOf(listOf("Projects", "Images")) }
    var counter by remember { mutableIntStateOf(1) }
    var visible by remember { mutableStateOf(false) }
    val fileSystem = remember { MemoryFileChooserFileSystem(homePath = "Documents") }
    ScrollableExample {
        DemoSection("Disable New Folder") {
            JCheckBox("Enable New Folder action", enabled, { enabled = it })
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                JButton("New Folder", {
                    folders = folders + "New Folder $counter"
                    counter += 1
                }, enabled = enabled)
                JButton("Open chooser", { visible = true })
            }
            JScrollPane(Modifier.fillMaxWidth().height(110.dp), border = null) {
                JList(folders, emptySet(), {}, enabled = true)
            }
            HintText("With the action disabled the toolbar button cannot create another directory entry.")
        }
        OutputBox("${folders.size} folders: ${folders.joinToString()}")
    }
    JFileChooser(
        visible = visible,
        fileSystem = fileSystem,
        onDismissRequest = { visible = false },
        onApprove = { visible = false },
        mode = JFileChooserMode.SelectDirectory,
    )
}

@Composable
fun DisableOnBoundaryValuesTip() {
    var value by remember { mutableIntStateOf(0) }
    var disableAtBounds by remember { mutableStateOf(true) }
    ScrollableExample {
        DemoSection("Disable spinner arrows at bounds") {
            JCheckBox("Spinner.disableOnBoundaryValues", disableAtBounds, { disableAtBounds = it })
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                JButton("−", { if (value > 0) value -= 1 }, enabled = !disableAtBounds || value > 0)
                JLabel(value.toString(), fontSize = 28.sp, modifier = Modifier.width(50.dp))
                JButton("+", { if (value < 10) value += 1 }, enabled = !disableAtBounds || value < 10)
            }
            HintText("At the minimum the decrement button is disabled; at the maximum the increment button is disabled.")
        }
        OutputBox("Value: $value / 10")
    }
}

@Composable
fun DisablePrefixMatchSelectionTip() {
    val items = remember {
        listOf(
            "aaa aaa aaa aaa", "abb bbb bbb bbb bbb bb bb", "abc ccc ccc ccc",
            "bbb bbb", "ccc bbb", "ddd ddd ddd ddd", "eee eee eee eee eee", "fff fff fff fff fff fff",
        )
    }
    var query by remember { mutableStateOf("") }
    var prefixSelected by remember { mutableStateOf(setOf(0)) }
    var plainSelected by remember { mutableStateOf(setOf(0)) }
    LaunchedEffect(query) {
        if (query.isNotEmpty()) {
            val match = items.indexOfFirst { it.startsWith(query, ignoreCase = true) }
            if (match >= 0) prefixSelected = setOf(match)
        }
    }
    ScrollableExample {
        DemoSection("Prefix match selection") {
            JTextField(query, { query = it }, Modifier.width(240.dp), placeholder = "Type a prefix (try b)")
            Row(Modifier.fillMaxWidth().height(150.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Column(Modifier.weight(1f).fillMaxHeight()) {
                    JLabel("Default (prefix match)")
                    JScrollPane(Modifier.fillMaxWidth().weight(1f), border = null) {
                        JList(items, prefixSelected, { prefixSelected = it })
                    }
                }
                Column(Modifier.weight(1f).fillMaxHeight()) {
                    JLabel("Disabled prefix match")
                    JScrollPane(Modifier.fillMaxWidth().weight(1f), border = null) {
                        JList(items, plainSelected, { plainSelected = it })
                    }
                }
            }
            HintText("Typing moves the left selection to the first matching row; the right list ignores the prefix.")
        }
        OutputBox("Prefix: ${if (query.isEmpty()) "(none)" else query}   Match: ${prefixSelected.firstOrNull()?.let { items[it] } ?: "-"}")
    }
}

@Composable
fun DisableRightButtonFloatingTip() {
    var allowRightDrag by remember { mutableStateOf(false) }
    var offset by remember { mutableStateOf(IntOffset.Zero) }
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("Disable right-button toolbar float") {
            JCheckBox("Allow floating with the right mouse button", allowRightDrag, { allowRightDrag = it })
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(150.dp)
                    .background(look.colors.background)
                    .border(1.dp, look.colors.border),
            ) {
                JToolBar(
                    modifier = Modifier.offset { offset },
                ) {
                    Box(
                        Modifier
                            .fillMaxHeight()
                            .padding(horizontal = 8.dp)
                            .background(look.colors.buttonBackground)
                            .pointerInput(allowRightDrag) {
                                awaitPointerEventScope {
                                    var last: Offset? = null
                                    while (true) {
                                        val event = awaitPointerEvent(PointerEventPass.Initial)
                                        val primary = event.buttons.isPrimaryPressed
                                        val secondary = event.buttons.isSecondaryPressed
                                        if (primary || (allowRightDrag && secondary)) {
                                            val point = event.changes.firstOrNull()?.position
                                            if (last != null && point != null) {
                                                offset = offset + IntOffset(
                                                    (point.x - last.x).roundToInt(),
                                                    (point.y - last.y).roundToInt(),
                                                )
                                            }
                                            last = point
                                            event.changes.forEach { it.consume() }
                                        } else {
                                            last = null
                                        }
                                    }
                                }
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        JLabel("drag handle")
                    }
                    JLabel(" ToolBar ")
                    JButton("JButton", {})
                    JCheckBox("JCheckBox", false, {})
                }
            }
            HintText("Primary drag always floats the bar; the secondary button only does so when allowed.")
        }
        OutputBox("Offset: ${offset.x}, ${offset.y}")
    }
}

@Composable
fun DisableRightButtonReorderingTip() {
    var allowRight by remember { mutableStateOf(false) }
    var columns by remember { mutableStateOf(listOf("Column 1", "Column 2", "Column 3")) }
    var rows by remember { mutableStateOf(g6TableData) }
    val look = LocalSwingLookAndFeel.current
    fun moveColumn(from: Int, to: Int) {
        if (from == to) return
        columns = columns.toMutableList().also { it.add(to, it.removeAt(from)) }
        rows = rows.map { row -> row.toMutableList().also { it.add(to, it.removeAt(from)) } }
    }
    ScrollableExample {
        DemoSection("Right-button column reordering") {
            JCheckBox("Allow right-button reordering", allowRight, { allowRight = it })
            Row(Modifier.fillMaxWidth().height(26.dp).pointerInput(columns, allowRight) {
                detectReorder(columns.indices, allowSecondary = allowRight, indexAt = { position ->
                    floor(position.x * columns.size / size.width).toInt()
                }, onMove = ::moveColumn)
            }) {
                columns.forEach { title ->
                    Box(
                        Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .background(look.colors.tableHeaderBackground),
                        contentAlignment = Alignment.Center,
                    ) {
                        JLabel(title)
                    }
                }
            }
            JTable(columns.map { JTableColumn(it) }, rows, showHeader = false, selectedRow = null)
            HintText("When right-button reordering is off, secondary presses on a header are consumed.")
        }
        OutputBox(columns.joinToString(" | "))
    }
}

@Composable
fun DisableRightClickTip() {
    val items = (0 until 5).map { "No.$it" }
    var disableRightClick by remember { mutableStateOf(true) }
    var leftSelected by remember { mutableStateOf(setOf(0)) }
    var rightSelected by remember { mutableStateOf(setOf(0)) }
    var rightEvents by remember { mutableIntStateOf(0) }
    val consumeSecondary: Modifier = if (disableRightClick) {
        Modifier.pointerInput(Unit) {
            awaitPointerEventScope {
                while (true) {
                    val event = awaitPointerEvent(PointerEventPass.Initial)
                    if (event.buttons.isSecondaryPressed) {
                        rightEvents += 1
                        event.changes.forEach { it.consume() }
                    }
                }
            }
        }
    } else {
        Modifier
    }
    ScrollableExample {
        DemoSection("Right-click in a drop-down list") {
            JCheckBox("Disable right click in the second drop-down", disableRightClick, { disableRightClick = it })
            Row(Modifier.fillMaxWidth().height(160.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Column(Modifier.weight(1f).fillMaxHeight()) {
                    JLabel("Default")
                    JScrollPane(Modifier.fillMaxWidth().weight(1f), border = null) {
                        JList(items, leftSelected, { leftSelected = it })
                    }
                }
                Column(Modifier.weight(1f).fillMaxHeight().then(consumeSecondary)) {
                    JLabel("Consume right click")
                    JScrollPane(Modifier.fillMaxWidth().weight(1f), border = null) {
                        JList(items, rightSelected, { rightSelected = it })
                    }
                }
            }
            HintText("The lower list consumes secondary presses before the list can select a row.")
        }
        OutputBox("Left: ${leftSelected.firstOrNull() ?: "-"}   Right: ${rightSelected.firstOrNull() ?: "-"}   consumed: $rightEvents")
    }
}

@Composable
fun DisableRightClickOnMenuTip() {
    val look = LocalSwingLookAndFeel.current
    var disableRightClick by remember { mutableStateOf(true) }
    var popupVisible by remember { mutableStateOf(false) }
    var chosen by remember { mutableStateOf("(none)") }
    val menus = remember {
        listOf(
            JMenuModel(
                "File",
                listOf(
                    JMenuItemModel.Action("MenuItem 1", {}),
                    JMenuItemModel.Separator,
                    JMenuItemModel.Action("MenuItem 2", {}),
                ),
            ),
            JMenuModel("Edit", listOf(JMenuItemModel.Action("Copy", {}), JMenuItemModel.Action("Paste", {}))),
        )
    }
    ScrollableExample {
        DemoSection("Right click on a menu bar") {
            JCheckBox("Disable right click on the menu bar", disableRightClick, { disableRightClick = it })
            Box(
                Modifier
                    .fillMaxWidth()
                    .pointerInput(disableRightClick) {
                        awaitPointerEventScope {
                            while (true) {
                                val event = awaitPointerEvent(PointerEventPass.Initial)
                                if (event.buttons.isSecondaryPressed) {
                                    if (disableRightClick) {
                                        event.changes.forEach { it.consume() }
                                    } else {
                                        popupVisible = true
                                    }
                                }
                            }
                        }
                    },
            ) {
                JMenuBar(menus)
                JPopupMenu(
                    entries = listOf(
                        JMenuItemModel.Action("Popup item 1", { chosen = "Popup item 1"; popupVisible = false }),
                        JMenuItemModel.Action("Popup item 2", { chosen = "Popup item 2"; popupVisible = false }),
                    ),
                    visible = popupVisible,
                    onDismissRequest = { popupVisible = false },
                )
            }
            HintText("The menu bar's attached popup only opens on a right click when the option is enabled.")
        }
        OutputBox("Chosen: $chosen")
    }
}

@Composable
fun DisableRightDoubleClickMaximizeTip() {
    var maximized by remember { mutableStateOf(false) }
    var allowRightDoubleClick by remember { mutableStateOf(false) }
    var lastSecondary by remember { mutableStateOf(false) }
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("Right double-click maximize") {
            JCheckBox("Allow right double-click to maximize", allowRightDoubleClick, { allowRightDoubleClick = it })
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(170.dp)
                    .background(look.colors.desktopBackground),
            ) {
                Column(
                    Modifier
                        .offset { if (maximized) IntOffset.Zero else IntOffset(30, 20) }
                        .size(if (maximized) 520.dp else 230.dp, if (maximized) 160.dp else 90.dp)
                        .border(1.dp, look.colors.windowBorder)
                        .background(look.colors.panelBackground),
                ) {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .height(24.dp)
                            .background(look.colors.titleBarBackground)
                            .pointerInput(Unit) {
                                awaitPointerEventScope {
                                    while (true) {
                                        val event = awaitPointerEvent(PointerEventPass.Initial)
                                        if (event.type == PointerEventType.Press) {
                                            lastSecondary = event.buttons.isSecondaryPressed
                                        }
                                    }
                                }
                            }
                            .pointerInput(allowRightDoubleClick) {
                                detectTapGestures(
                                    onDoubleTap = {
                                        if (!lastSecondary || allowRightDoubleClick) maximized = !maximized
                                    },
                                )
                            }
                            .padding(horizontal = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        JLabel("Internal frame", color = look.colors.titleBarForeground)
                    }
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        JLabel(if (maximized) "maximized" else "restored")
                    }
                }
            }
            HintText("Double-click the title bar with the primary button to toggle; the secondary button is ignored unless allowed.")
        }
        OutputBox(if (maximized) "Maximized" else "Restored")
    }
}

@Composable
fun DisableScrollArrowsOnBoundaryValuesTip() {
    var value by remember { mutableIntStateOf(0) }
    var disableArrows by remember { mutableStateOf(true) }
    ScrollableExample {
        DemoSection("Disable scroll-bar arrows at bounds") {
            JCheckBox("Disable arrows on boundary values", disableArrows, { disableArrows = it })
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                JButton("▲", { if (value > 0) value -= 1 }, enabled = !disableArrows || value > 0)
                JScrollBar(
                    value = value,
                    onValueChange = { value = it },
                    modifier = Modifier.height(140.dp),
                    max = 24,
                    extent = 8,
                )
                JButton("▼", { if (value < 16) value += 1 }, enabled = !disableArrows || value < 16)
                Column {
                    (value until (value + 8)).take(8).forEach { index ->
                        JLabel("Row $index")
                    }
                }
            }
            HintText("The up arrow is disabled at the minimum and the down arrow at the maximum extent.")
        }
        OutputBox("Value: $value")
    }
}

@Composable
fun DisableScrollDueToClickInTrackTip() {
    var fraction by remember { mutableFloatStateOf(0.35f) }
    var allowTrackClick by remember { mutableStateOf(true) }
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("Slider track click") {
            JCheckBox("Allow scroll due to click in track", allowTrackClick, { allowTrackClick = it })
            BoxWithConstraints(
                Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .pointerInput(allowTrackClick) {
                        detectTapGestures { offset ->
                            if (allowTrackClick) fraction = (offset.x / size.width).coerceIn(0f, 1f)
                        }
                    }
                    .pointerInput(Unit) {
                        detectDragGestures { change, _ ->
                            fraction = (change.position.x / size.width).coerceIn(0f, 1f)
                        }
                    },
            ) {
                Canvas(Modifier.fillMaxSize()) {
                    val y = size.height / 2f
                    drawLine(look.colors.sliderTrack, Offset(0f, y), Offset(size.width, y), 4.dp.toPx())
                    val thumbX = size.width * fraction
                    drawCircle(look.colors.sliderThumb, 9.dp.toPx(), Offset(thumbX, y))
                    drawCircle(look.colors.sliderThumbBorder, 9.dp.toPx(), Offset(thumbX, y), style = androidx.compose.ui.graphics.drawscope.Stroke(1.dp.toPx()))
                }
            }
            HintText("When track clicks are disabled only dragging changes the value; clicking the line does nothing.")
        }
        OutputBox("Value: ${(fraction * 100).roundToInt()}")
    }
}

@Composable
fun DisableScrollingTip() {
    var disableScroll by remember { mutableStateOf(false) }
    val rows = remember { (0 until 100).map { listOf("Name $it", it.toString(), "false") } }
    val scrollState = rememberScrollState()
    ScrollableExample {
        DemoSection("Disable scrolling") {
            JCheckBox("Disable scrolling", disableScroll, { disableScroll = it })
            Box(Modifier.fillMaxWidth().height(180.dp)) {
                JScrollPane(
                    modifier = Modifier.fillMaxSize(),
                    verticalScrollBarPolicy = if (disableScroll) SwingScrollBarPolicy.Never else SwingScrollBarPolicy.AsNeeded,
                    border = null,
                    verticalScrollState = scrollState,
                ) {
                    JTable(
                        columns = listOf(JTableColumn("String"), JTableColumn("Integer"), JTableColumn("Boolean")),
                        rows = rows,
                        selectedRow = null,
                    )
                }
                if (disableScroll) {
                    Box(
                        Modifier
                            .matchParentSize()
                            .pointerInput(Unit) {
                                awaitPointerEventScope {
                                    while (true) {
                                        val event = awaitPointerEvent(PointerEventPass.Initial)
                                        if (event.type == PointerEventType.Scroll) {
                                            event.changes.forEach { it.consume() }
                                        }
                                    }
                                }
                            },
                    )
                }
            }
            HintText("The checkbox hides the vertical scroll bar and consumes wheel events over the table.")
        }
        OutputBox(if (disableScroll) "Scrolling disabled" else "Scrolling enabled")
    }
}

@Composable
fun DisabledAreNavigableTip() {
    val items = listOf(
        "Open" to true,
        "Save as..." to false,
        "Export" to false,
        "Exit" to true,
    )
    var navigable by remember { mutableStateOf(false) }
    var index by remember { mutableIntStateOf(0) }
    fun step(direction: Int) {
        var candidate = index
        repeat(items.size) {
            candidate = (candidate + direction + items.size) % items.size
            if (navigable || items[candidate].second) {
                index = candidate
                return
            }
        }
    }
    ScrollableExample {
        DemoSection("Disabled menu items are navigable") {
            JCheckBox("MenuItem.disabledAreNavigable", navigable, { navigable = it })
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                JButton("Previous", { step(-1) })
                JButton("Next", { step(1) })
            }
            Column(
                Modifier
                    .fillMaxWidth()
                    .border(1.dp, LocalSwingLookAndFeel.current.colors.border)
                    .background(LocalSwingLookAndFeel.current.colors.menuBackground),
            ) {
                items.forEachIndexed { rowIndex, (text, enabled) ->
                    val focused = rowIndex == index
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .height(26.dp)
                            .background(if (focused) LocalSwingLookAndFeel.current.colors.menuSelectionBackground else Color.Transparent)
                            .padding(horizontal = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        JLabel(
                            text,
                            color = when {
                                focused -> LocalSwingLookAndFeel.current.colors.menuSelectionForeground
                                else -> if (enabled) LocalSwingLookAndFeel.current.colors.menuForeground else LocalSwingLookAndFeel.current.colors.disabledForeground
                            },
                        )
                    }
                }
            }
            HintText("With navigation enabled the focus can stop on disabled rows instead of skipping them.")
        }
        OutputBox("Focused: ${items[index].first} (${if (items[index].second) "enabled" else "disabled"})")
    }
}

@Composable
fun DisabledHeaderTip() {
    val headers = listOf("No.", "Name", "Comment")
    var disableThird by remember { mutableStateOf(false) }
    var sortColumn by remember { mutableIntStateOf(1) }
    var ascending by remember { mutableStateOf(true) }
    val look = LocalSwingLookAndFeel.current
    val baseRows = listOf(
        listOf("0", "Name 1", "comment..."),
        listOf("1", "Name 2", "Test"),
        listOf("2", "Name d", "ee"),
        listOf("3", "Name c", "Test cc"),
        listOf("4", "Name b", "Test bb"),
        listOf("5", "Name a", "ff"),
    )
    val disabledColumns = if (disableThird) setOf(0, 2) else setOf(0)
    val rows = remember(sortColumn, ascending) {
        baseRows.sortedWith(compareBy { it.getOrElse(sortColumn) { "" } }).let { if (ascending) it else it.reversed() }
    }
    ScrollableExample {
        DemoSection("Disabled table header") {
            JCheckBox("Disable the Comment header", disableThird, { disableThird = it })
            Row(Modifier.fillMaxWidth().height(26.dp)) {
                headers.forEachIndexed { index, title ->
                    val enabled = index !in disabledColumns
                    Box(
                        Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .background(look.colors.tableHeaderBackground)
                            .clickable(enabled = enabled) {
                                if (sortColumn == index) ascending = !ascending else {
                                    sortColumn = index
                                    ascending = true
                                }
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            JLabel(
                                title,
                                color = if (enabled) look.colors.tableHeaderForeground else look.colors.disabledForeground,
                            )
                            if (sortColumn == index) JLabel(if (ascending) " ▲" else " ▼", fontSize = 9.sp)
                        }
                    }
                }
            }
            JTable(headers.map { JTableColumn(it) }, rows, showHeader = false, selectedRow = null)
            HintText("Clicking an enabled header sorts by that column; disabled headers ignore clicks.")
        }
    }
}

@Composable
fun DisabledHtmlLabelTip() {
    var enabled by remember { mutableStateOf(true) }
    val look = LocalSwingLookAndFeel.current
    val html = "<html>Html <font color='red'>label</font><br/> Test"
    ScrollableExample {
        DemoSection("Disabled HTML label") {
            JCheckBox("setEnabled", enabled, { enabled = it })
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                Column(
                    Modifier
                        .weight(1f)
                        .border(1.dp, look.colors.border)
                        .padding(6.dp),
                ) {
                    JLabel("JLabel")
                    JLabel(
                        "Html label Test",
                        enabled = enabled,
                        color = if (enabled) look.colors.foreground else look.colors.disabledForeground,
                    )
                }
                Column(
                    Modifier
                        .weight(1f)
                        .border(1.dp, look.colors.border)
                        .padding(6.dp),
                ) {
                    JLabel("JEditorPane")
                    JEditorPane(html, enabled = enabled, contentType = JEditorContentType.Html)
                }
            }
            HintText("A JLabel does not parse HTML; the editor pane renders the markup and honours the disabled state.")
        }
        OutputBox(if (enabled) "Labels enabled" else "Labels disabled")
    }
}

@Composable
fun DisabledItemTip() {
    val items = listOf(
        "11111111111", "222222222222222222", "3333333333333", "4444444444",
        "5555555555555555", "6666666666666", "777777",
    )
    var text by remember { mutableStateOf("1, 2, 5") }
    var disabled by remember { mutableStateOf(parseDisabledIndices(text)) }
    var selected by remember { mutableStateOf(setOf(0)) }
    val look = LocalSwingLookAndFeel.current
    fun step(direction: Int) {
        var candidate = selected.firstOrNull() ?: 0
        repeat(items.size) {
            candidate = (candidate + direction + items.size) % items.size
            if (candidate !in disabled) {
                selected = setOf(candidate)
                return
            }
        }
    }
    ScrollableExample {
        DemoSection("Disabled list items") {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                JLabel("Disabled Item Index:")
                JTextField(text, { text = it }, Modifier.width(150.dp))
                JButton("init", { disabled = parseDisabledIndices(text) })
                JButton("Previous", { step(-1) })
                JButton("Next", { step(1) })
            }
            JScrollPane(Modifier.fillMaxWidth().height(170.dp), border = null) {
                JList(
                    items = items,
                    selectedIndices = selected,
                    onSelectionChange = { requested ->
                        val allowed = requested.filter { it !in disabled }
                        if (allowed.isNotEmpty()) selected = allowed.toSet()
                    },
                    cell = { index, item ->
                        JLabel(
                            item,
                            color = if (index in disabled) look.colors.disabledForeground else look.colors.foreground,
                        )
                    },
                )
            }
            HintText("Disabled rows are painted grey and cannot become selected; the step buttons skip them.")
        }
        OutputBox("Selected: ${selected.firstOrNull()?.let { items[it] } ?: "-"}   Disabled: ${disabled.sorted()}")
    }
}

@Composable
fun DisabledOkButtonOptionPaneTip() {
    var text by remember { mutableStateOf("") }
    var log by remember { mutableStateOf("No input yet.") }
    var shown by remember { mutableStateOf(false) }
    val valid = text.isNotBlank()
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("Disabled OK button") {
            Column(
                Modifier
                    .fillMaxWidth()
                    .border(1.dp, look.colors.border)
                    .padding(10.dp),
            ) {
                JLabel("Input text")
                JTextField(text, { text = it }, Modifier.fillMaxWidth(), placeholder = "Text is required")
                JLabel(
                    if (valid) " " else "Text is required to create ...",
                    color = look.colors.error,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    JButton("OK", {
                        log = text
                        shown = false
                    }, enabled = valid)
                    JButton("Cancel", { shown = false })
                }
            }
            JButton("Show option pane", { shown = true })
            HintText("The OK button stays disabled while the field is empty, so confirming is impossible.")
        }
        OutputBox(log)
    }
    JOptionPane(
        visible = shown,
        message = "Input text",
        onResult = { _, input ->
            shown = false
            if (input.isNotEmpty()) log = input
        },
        title = "Input text",
        input = true,
        initialValue = text,
    )
}

@Composable
fun DispatchEventTip() {
    var connected by remember { mutableStateOf(false) }
    var activity by remember { mutableIntStateOf(0) }
    var text by remember { mutableStateOf("") }
    var comboIndex by remember { mutableIntStateOf(0) }
    var log by remember { mutableStateOf("Not connected") }
    LaunchedEffect(connected, activity) {
        if (connected) {
            delay(5000)
            connected = false
            log += "\ntimeout"
        }
    }
    ScrollableExample {
        DemoSection("Restart a timer on input events") {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                JLabel(if (connected) "Status: Connected" else "Status: Not connected")
                JButton("Connect", {
                    connected = true
                    activity += 1
                    log = "connected"
                }, enabled = !connected)
            }
            JTextField(text, { text = it; activity += 1 }, Modifier.fillMaxWidth(), enabled = connected)
            JComboBox(
                items = listOf("000", "123456", "0987654321", "41234123"),
                selectedIndex = comboIndex,
                onSelectedIndexChange = { comboIndex = it; activity += 1 },
                modifier = Modifier.width(200.dp),
                enabled = connected,
            )
            HintText("Typing or changing the combo re-arms the five second timeout; a quiet period disconnects.")
        }
        OutputBox(log)
    }
}

@Composable
fun DisplayMessageTip() {
    val types = listOf(
        "ERROR" to JOptionPaneMessageType.Error,
        "WARNING" to JOptionPaneMessageType.Warning,
        "INFO" to JOptionPaneMessageType.Information,
        "NONE" to JOptionPaneMessageType.Plain,
    )
    var typeIndex by remember { mutableIntStateOf(0) }
    var visible by remember { mutableStateOf(false) }
    var log by remember { mutableStateOf("No message shown.") }
    ScrollableExample {
        DemoSection("Display a message") {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                JComboBox(types.map { it.first }, typeIndex, { typeIndex = it }, Modifier.width(140.dp))
                JButton("displayMessage()", { visible = true })
            }
            HintText("A tray notification is replaced by a message dialog with the same icon type.")
        }
        OutputBox(log)
    }
    JOptionPane(
        visible = visible,
        message = "text text",
        onResult = { selection, _ ->
            visible = false
            log = "caption: text text\nResult: $selection"
        },
        title = "caption",
        messageType = types[typeIndex].second,
    )
}

@Composable
fun DividerDraggingColorTip() {
    var fraction by remember { mutableFloatStateOf(0.5f) }
    var dragging by remember { mutableStateOf(false) }
    val look = LocalSwingLookAndFeel.current
    val density = LocalDensity.current
    ScrollableExample {
        DemoSection("Divider dragging color") {
            BoxWithConstraints(Modifier.fillMaxWidth().height(190.dp)) {
                val firstHeight = (maxHeight - 24.dp) * fraction
                val availableHeight = maxHeight
                Column(Modifier.fillMaxSize()) {
                    Box(Modifier.fillMaxWidth().height(firstHeight)) {
                        JScrollPane(Modifier.fillMaxSize(), border = null) {
                            JTable(
                                columns = listOf(JTableColumn("A"), JTableColumn("B"), JTableColumn("C")),
                                rows = g6TableData,
                                selectedRow = null,
                            )
                        }
                    }
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(24.dp)
                            .background(if (dragging) Color(0x64FF6464) else look.colors.controlBackground)
                            .pointerInput(Unit) {
                                detectDragGestures(
                                    onDragStart = { dragging = true },
                                    onDragEnd = { dragging = false },
                                    onDragCancel = { dragging = false },
                                ) { change, amount ->
                                    change.consume()
                                    val available = with(density) { (availableHeight - 24.dp).toPx() }
                                    fraction = (fraction + amount.y / available).coerceIn(0.1f, 0.9f)
                                }
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        JLabel("drag the divider")
                    }
                    Box(Modifier.fillMaxWidth().weight(1f)) {
                        JTree(
                            root = remember { JTreeNode("root", listOf(JTreeNode("node 1"), JTreeNode("node 2"))) },
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                }
            }
            HintText("The divider paints the semi-transparent red dragging colour while the pointer drags it.")
        }
        OutputBox("Divider: ${(fraction * 100).roundToInt()}%")
    }
}
@Composable
fun DividerFocusTip() {
    var focused by remember { mutableStateOf(false) }
    var fraction by remember { mutableFloatStateOf(0.5f) }
    val look = LocalSwingLookAndFeel.current
    val density = LocalDensity.current
    ScrollableExample {
        DemoSection("Divider focus") {
            BoxWithConstraints(Modifier.fillMaxWidth().height(150.dp)) {
                val available = with(density) { maxWidth.toPx() }.coerceAtLeast(1f)
                Row(Modifier.fillMaxSize()) {
                    Box(
                        Modifier.weight(fraction.coerceIn(0.1f, 0.9f)).fillMaxHeight().background(look.colors.fieldBackground),
                        contentAlignment = Alignment.Center,
                    ) {
                        JLabel("LEFT")
                    }
                    Box(
                        Modifier
                            .width(10.dp)
                            .fillMaxHeight()
                            .background(if (focused) look.colors.accent else look.colors.controlBackground)
                            .then(if (focused) Modifier.border(1.dp, look.colors.focusColor) else Modifier)
                            .pointerInput(available) {
                                detectDragGestures(
                                    onDragStart = { focused = true },
                                ) { change, amount ->
                                    change.consume()
                                    fraction = (fraction + amount.x / available).coerceIn(0.1f, 0.9f)
                                }
                            }
                            .clickable { focused = true },
                        contentAlignment = Alignment.Center,
                    ) {
                        JLabel("⋮")
                    }
                    Box(
                        Modifier.weight((1f - fraction).coerceIn(0.1f, 0.9f)).fillMaxHeight().background(look.colors.alternateRowBackground),
                        contentAlignment = Alignment.Center,
                    ) {
                        JLabel("RIGHT")
                    }
                }
            }
            JButton("Clear divider focus", { focused = false }, enabled = focused)
            HintText("Pressing the divider requests focus; the accent border marks the focus owner.")
        }
        OutputBox(if (focused) "Divider focused" else "Divider not focused")
    }
}

@Composable
fun DividerLocationTip() {
    var weightIndex by remember { mutableIntStateOf(1) }
    var position by remember { mutableFloatStateOf(0.5f) }
    val weights = listOf(0.0f, 0.5f, 1.0f)
    ScrollableExample {
        DemoSection("Divider location and resize weight") {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                JLabel("setResizeWeight:")
                weights.forEachIndexed { index, weight ->
                    JRadioButton(weight.toString(), weightIndex == index, {
                        if (it) {
                            weightIndex = index
                            position = weight
                        }
                    })
                }
            }
            JSplitPane(
                first = {
                    JScrollPane(Modifier.fillMaxSize(), border = null) {
                        JTable(
                            columns = listOf(JTableColumn("A"), JTableColumn("B"), JTableColumn("C")),
                            rows = (0 until 8).map { listOf("r$it", it.toString(), "true") },
                            selectedRow = null,
                        )
                    }
                },
                second = {
                    JTree(
                        root = remember { JTreeNode("root", listOf(JTreeNode("node 1"), JTreeNode("node 2"))) },
                        modifier = Modifier.fillMaxSize(),
                    )
                },
                orientation = SwingOrientation.Vertical,
                dividerLocation = position,
                onDividerLocationChange = { position = it },
                modifier = Modifier.fillMaxWidth().height(170.dp),
            )
            HintText("resizeWeight decides which side receives extra space; the divider reflects the chosen fraction.")
        }
        OutputBox("resizeWeight = ${weights[weightIndex]}, divider = ${(position * 100).roundToInt()}%")
    }
}

@Composable
fun DividerLocationDragLayerTip() {
    var fraction by remember { mutableFloatStateOf(0.5f) }
    var vertical by remember { mutableStateOf(false) }
    val look = LocalSwingLookAndFeel.current
    val density = LocalDensity.current
    val firstPane: @Composable () -> Unit = {
        Box(Modifier.fillMaxSize().background(look.colors.fieldBackground), contentAlignment = Alignment.Center) {
            JLabel("first")
        }
    }
    val secondPane: @Composable () -> Unit = {
        Box(Modifier.fillMaxSize().background(look.colors.alternateRowBackground), contentAlignment = Alignment.Center) {
            JLabel("second")
        }
    }
    ScrollableExample {
        DemoSection("Thin divider with a large grab area") {
            JCheckBox("VERTICAL", vertical, { vertical = it })
            BoxWithConstraints(Modifier.fillMaxWidth().height(180.dp)) {
                val dividerSize = 8.dp
                val availableHeight = maxHeight
                val availableWidth = maxWidth
                if (vertical) {
                    val available = with(density) { (availableHeight - dividerSize).toPx() }.coerceAtLeast(1f)
                    Column(Modifier.fillMaxSize()) {
                        Box(Modifier.fillMaxWidth().height((availableHeight - dividerSize) * fraction)) { firstPane() }
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .height(dividerSize)
                                .pointerInput(available) {
                                    detectDragGestures { change, amount ->
                                        change.consume()
                                        fraction = (fraction + amount.y / available).coerceIn(0.1f, 0.9f)
                                    }
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            Box(Modifier.fillMaxWidth().height(1.dp).background(look.colors.accent))
                        }
                        Box(Modifier.fillMaxWidth().weight(1f)) { secondPane() }
                    }
                } else {
                    val available = with(density) { (availableWidth - dividerSize).toPx() }.coerceAtLeast(1f)
                    Row(Modifier.fillMaxSize()) {
                        Box(Modifier.fillMaxHeight().width((availableWidth - dividerSize) * fraction)) { firstPane() }
                        Box(
                            Modifier
                                .fillMaxHeight()
                                .width(dividerSize)
                                .pointerInput(available) {
                                    detectDragGestures { change, amount ->
                                        change.consume()
                                        fraction = (fraction + amount.x / available).coerceIn(0.1f, 0.9f)
                                    }
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            Box(Modifier.fillMaxHeight().width(1.dp).background(look.colors.accent))
                        }
                        Box(Modifier.fillMaxHeight().weight(1f)) { secondPane() }
                    }
                }
            }
            HintText("The painted divider is one pixel wide while the transparent drag layer accepts an 8dp hit box.")
        }
        OutputBox("Divider: ${(fraction * 100).roundToInt()}%")
    }
}

@Composable
fun DividerMouseEventTip() {
    var fraction by remember { mutableFloatStateOf(0.3f) }
    var popupVisible by remember { mutableStateOf(false) }
    var onlyOnDivider by remember { mutableStateOf(true) }
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("Divider mouse events") {
            JCheckBox("Show popup only on the divider", onlyOnDivider, { onlyOnDivider = it })
            Box(
                Modifier.fillMaxWidth().height(180.dp)
                    .pointerInput(onlyOnDivider) {
                        if (!onlyOnDivider) {
                            awaitPointerEventScope {
                                while (true) {
                                    val event = awaitPointerEvent(PointerEventPass.Initial)
                                    if (event.buttons.isSecondaryPressed) popupVisible = true
                                }
                            }
                        }
                    },
            ) {
                Row(Modifier.fillMaxSize()) {
                    Box(Modifier.weight(fraction.coerceIn(0.05f, 0.95f)).fillMaxHeight().background(look.colors.fieldBackground), contentAlignment = Alignment.Center) {
                        JLabel("first")
                    }
                    Box(
                        Modifier
                            .width(10.dp)
                            .fillMaxHeight()
                            .background(look.colors.controlBackground)
                            .pointerInput(Unit) {
                                awaitPointerEventScope {
                                    while (true) {
                                        val event = awaitPointerEvent(PointerEventPass.Initial)
                                        if (event.buttons.isSecondaryPressed) {
                                            popupVisible = true
                                            event.changes.forEach { it.consume() }
                                        }
                                    }
                                }
                            }
                            .pointerInput(Unit) {
                                detectTapGestures(onDoubleTap = { fraction = 0.5f })
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        JLabel("⋮")
                    }
                    Box(Modifier.weight((1f - fraction).coerceIn(0.05f, 0.95f)).fillMaxHeight().background(look.colors.alternateRowBackground), contentAlignment = Alignment.Center) {
                        JLabel("second")
                    }
                }
                JPopupMenu(
                    entries = listOf(
                        JMenuItemModel.Action("center", { fraction = 0.5f; popupVisible = false }),
                        JMenuItemModel.Action("selectMin", { fraction = 0.05f; popupVisible = false }),
                        JMenuItemModel.Action("selectMax", { fraction = 0.95f; popupVisible = false }),
                    ),
                    visible = popupVisible,
                    onDismissRequest = { popupVisible = false },
                    offset = IntOffset(40, 60),
                )
            }
            HintText("Double-click the divider to centre it; right-click the divider for selectMin, selectMax and center.")
        }
        OutputBox("Divider: ${(fraction * 100).roundToInt()}%")
    }
}

@Composable
fun DnDBetweenListsTip() {
    var left by remember { mutableStateOf(g6Colors) }
    var right by remember { mutableStateOf(g6Colors.take(2)) }
    var leftSelected by remember { mutableStateOf(setOf(0)) }
    var rightSelected by remember { mutableStateOf(setOf(0)) }
    var leftBounds by remember { mutableStateOf(Rect.Zero) }
    var rightBounds by remember { mutableStateOf(Rect.Zero) }

    fun moveIndices(fromLeft: Boolean, selection: Set<Int>) {
        val source = if (fromLeft) left else right
        val indices = selection.filter { it in source.indices }.toSet()
        if (indices.isEmpty()) return
        val moved = source.filterIndexed { index, _ -> index in indices }
        val remaining = source.filterIndexed { index, _ -> index !in indices }
        if (fromLeft) {
            val targetStart = right.size
            left = remaining
            right = right + moved
            leftSelected = emptySet()
            rightSelected = (targetStart until right.size).toSet()
        } else {
            val targetStart = left.size
            right = remaining
            left = left + moved
            rightSelected = emptySet()
            leftSelected = (targetStart until left.size).toSet()
        }
    }

    ScrollableExample {
        DemoSection("Drag & drop between JLists") {
            Row(Modifier.fillMaxWidth().height(150.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                repeat(2) { side ->
                    val fromLeft = side == 0
                    Column(Modifier.weight(1f).fillMaxHeight()) {
                        JLabel(if (fromLeft) "Source list" else "Target list")
                        JScrollPane(Modifier.fillMaxWidth().weight(1f).onGloballyPositioned {
                            if (fromLeft) leftBounds = it.boundsInRoot() else rightBounds = it.boundsInRoot()
                        }, border = null) {
                            JList(
                                items = if (fromLeft) left else right,
                                selectedIndices = if (fromLeft) leftSelected else rightSelected,
                                onSelectionChange = { if (fromLeft) leftSelected = it else rightSelected = it },
                                selectionMode = SwingSelectionMode.MultipleInterval,
                                cell = { index, item ->
                                    var origin by remember { mutableStateOf(Offset.Zero) }
                                    Row(
                                        Modifier.fillMaxSize().onGloballyPositioned { origin = it.positionInRoot() }
                                            .pointerInput(item, index) {
                                                var position = Offset.Zero
                                                detectDragGestures(
                                                    onDragStart = { position = it },
                                                    onDragEnd = {
                                                        val target = if (fromLeft) rightBounds else leftBounds
                                                        if (target.contains(origin + position)) {
                                                            val selected = if (fromLeft) leftSelected else rightSelected
                                                            moveIndices(fromLeft, if (index in selected) selected else setOf(index))
                                                        }
                                                    },
                                                ) { change, _ ->
                                                    change.consume()
                                                    position = change.position
                                                }
                                            },
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                                    ) {
                                        Box(Modifier.size(10.dp).background(item.color))
                                        JLabel(item.name)
                                    }
                                },
                            )
                        }
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                JButton("Move →", { moveIndices(true, leftSelected) }, enabled = leftSelected.isNotEmpty())
                JButton("← Move", { moveIndices(false, rightSelected) }, enabled = rightSelected.isNotEmpty())
            }
            HintText("Drag a colour row across a list boundary or use the move buttons to transfer the selection.")
        }
        OutputBox("Left: ${left.joinToString { it.name }}    Right: ${right.joinToString { it.name }}")
    }
}

private fun treeRemove(node: JTreeNode, target: JTreeNode): JTreeNode {
    for ((index, child) in node.children.withIndex()) {
        if (child === target) return node.copy(children = node.children - child)
        val updated = treeRemove(child, target)
        if (updated !== child) {
            return node.copy(children = node.children.toMutableList().also { it[index] = updated })
        }
    }
    return node
}

@Composable
fun DnDBetweenTreesTip() {
    var leftRoot by remember {
        mutableStateOf(
            JTreeNode(
                "left",
                listOf(JTreeNode("aaa"), JTreeNode("bbb", listOf(JTreeNode("bbb-1"), JTreeNode("bbb-2")))),
            ),
        )
    }
    var rightRoot by remember {
        mutableStateOf(JTreeNode("right", listOf(JTreeNode("ccc"), JTreeNode("ddd"))))
    }
    var leftSelected by remember { mutableStateOf<JTreeNode?>(null) }
    var rightSelected by remember { mutableStateOf<JTreeNode?>(null) }

    fun move(fromLeft: Boolean) {
        val node = (if (fromLeft) leftSelected else rightSelected) ?: return
        val source = if (fromLeft) leftRoot else rightRoot
        val remaining = treeRemove(source, node)
        if (remaining === source) return
        if (fromLeft) {
            leftRoot = remaining
            rightRoot = rightRoot.copy(children = rightRoot.children + node)
            leftSelected = null
            rightSelected = node
        } else {
            rightRoot = remaining
            leftRoot = leftRoot.copy(children = leftRoot.children + node)
            rightSelected = null
            leftSelected = node
        }
    }

    ScrollableExample {
        DemoSection("Drag & drop between JTree") {
            Row(Modifier.fillMaxWidth().height(170.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Column(Modifier.weight(1f).fillMaxHeight()) {
                    JLabel("First tree")
                    JScrollPane(Modifier.fillMaxWidth().weight(1f), border = null) {
                        JTree(leftRoot, selected = leftSelected, onSelectionChange = { leftSelected = it }, modifier = Modifier.fillMaxSize())
                    }
                }
                Column(Modifier.weight(1f).fillMaxHeight()) {
                    JLabel("Second tree")
                    JScrollPane(Modifier.fillMaxWidth().weight(1f), border = null) {
                        JTree(rightRoot, selected = rightSelected, onSelectionChange = { rightSelected = it }, modifier = Modifier.fillMaxSize())
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                JButton("Move node →", { move(true) }, enabled = leftSelected != null && leftSelected !== leftRoot)
                JButton("← Move node", { move(false) }, enabled = rightSelected != null && rightSelected !== rightRoot)
            }
            HintText("Moving a node removes it from its source tree and appends it under the other root.")
        }
        OutputBox("Left children: ${leftRoot.children.joinToString { it.label }}    Right children: ${rightRoot.children.joinToString { it.label }}")
    }
}

@Composable
fun DnDExportTabbedPaneTip() {
    var mainTabs by remember {
        mutableStateOf(
            listOf(
                "JTree 00" to "tree content",
                "JLabel 01" to "Test",
                "JTable 02" to "table content",
                "JTextArea 03" to "JTextArea 03",
            ),
        )
    }
    var subTabs by remember { mutableStateOf(listOf("Title aa" to "aaa", "Title bb" to "bbb")) }
    var mainSelected by remember { mutableIntStateOf(0) }
    var subSelected by remember { mutableIntStateOf(0) }
    val mainIndex = if (mainTabs.isEmpty()) 0 else mainSelected.coerceIn(mainTabs.indices)
    val subIndex = if (subTabs.isEmpty()) 0 else subSelected.coerceIn(subTabs.indices)

    fun exportTab() {
        if (mainTabs.isEmpty() || mainIndex !in mainTabs.indices) return
        val tab = mainTabs[mainIndex]
        mainTabs = mainTabs.filterIndexed { index, _ -> index != mainIndex }
        subTabs = subTabs + tab
        mainSelected = (mainTabs.size - 1).coerceAtLeast(0)
        subSelected = subTabs.lastIndex.coerceAtLeast(0)
    }

    fun importTab() {
        if (subTabs.isEmpty() || subIndex !in subTabs.indices) return
        val tab = subTabs[subIndex]
        subTabs = subTabs.filterIndexed { index, _ -> index != subIndex }
        mainTabs = mainTabs + tab
        subSelected = (subTabs.size - 1).coerceAtLeast(0)
        mainSelected = mainTabs.lastIndex.coerceAtLeast(0)
    }

    ScrollableExample {
        DemoSection("Export a tab by drag and drop") {
            JTabbedPane(
                tabs = mainTabs.map { (title, body) -> JTab(title, content = { Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { JLabel(body) } }) },
                selectedIndex = mainIndex,
                onSelectedIndexChange = { mainSelected = it },
                modifier = Modifier.fillMaxWidth().height(110.dp),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                JButton("Export tab →", { exportTab() }, enabled = mainTabs.isNotEmpty())
                JButton("← Import tab", { importTab() }, enabled = subTabs.isNotEmpty())
            }
            JTabbedPane(
                tabs = subTabs.map { (title, body) -> JTab(title, content = { Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { JLabel(body) } }) },
                selectedIndex = subIndex,
                onSelectedIndexChange = { subSelected = it },
                modifier = Modifier.fillMaxWidth().height(100.dp),
            )
            HintText("A tab selected in one pane is removed there and appended to the other pane.")
        }
        OutputBox("Main: ${mainTabs.size} tabs   Secondary: ${subTabs.size} tabs")
    }
}

@Composable
fun DnDLayerTabbedPaneTip() {
    var source by remember {
        mutableStateOf(
            listOf(
                "JTree 00" to "tree",
                "JLabel 01" to "label",
                "JTable 02" to "table",
                "JTextArea 03" to "text",
            ),
        )
    }
    var target by remember { mutableStateOf(listOf("Drop target" to "empty")) }
    var selected by remember { mutableIntStateOf(0) }
    var lifted by remember { mutableStateOf(false) }
    val index = if (source.isEmpty()) 0 else selected.coerceIn(source.indices)
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("Drag a tab onto a layered pane") {
            JLayer(
                content = {
                    JTabbedPane(
                        tabs = source.map { (title, body) -> JTab(title, content = { Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { JLabel(body) } }) },
                        selectedIndex = index,
                        onSelectedIndexChange = { selected = it },
                        modifier = Modifier.fillMaxWidth().height(110.dp),
                    )
                },
            ) {
                if (lifted) {
                    Box(
                        Modifier
                            .matchParentSize()
                            .border(2.dp, look.colors.accent)
                            .background(look.colors.accent.copy(alpha = 0.15f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        JLabel("Drop the lifted tab here")
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                JButton("Lift selected tab", { lifted = true }, enabled = source.isNotEmpty() && !lifted)
                JButton("Drop", {
                    if (lifted && source.isNotEmpty() && index in source.indices) {
                        val tab = source[index]
                        source = source.filterIndexed { i, _ -> i != index }
                        target = target + tab
                        selected = (source.size - 1).coerceAtLeast(0)
                    }
                    lifted = false
                }, enabled = lifted)
            }
            HintText("The JLayer paints the drop target while the tab is lifted; dropping moves it to the second list.")
        }
        OutputBox("Source tabs: ${source.size}   Dropped: ${target.drop(1).joinToString { it.first }}")
    }
}

@Composable
fun DnDListTip() {
    var items by remember {
        mutableStateOf(
            listOf("1111", "22222222", "333333333333", "<<<<<<---->>>>>>", "============", "****"),
        )
    }
    ScrollableExample {
        DemoSection("Drag & drop JList") {
            JScrollPane(Modifier.fillMaxWidth().height(180.dp), border = null) {
                DragReorderList(
                    items = items,
                    onMove = { from, to ->
                        items = items.toMutableList().also { it.add(to, it.removeAt(from)) }
                    },
                    modifier = Modifier.fillMaxSize(),
                    alternating = true,
                )
            }
            HintText("Dragging a row vertically moves it to the row reached by the pointer offset.")
        }
        OutputBox(items.joinToString())
    }
}

@Composable
fun DnDReorderListTip() {
    var items by remember { mutableStateOf(g6Colors.map { it.name }) }
    ScrollableExample {
        DemoSection("Drag & drop reorder JList") {
            JScrollPane(Modifier.fillMaxWidth().height(190.dp), border = null) {
                DragReorderList(
                    items = items,
                    onMove = { from, to ->
                        items = items.toMutableList().also { it.add(to, it.removeAt(from)) }
                    },
                    modifier = Modifier.fillMaxSize(),
                )
            }
            HintText("Only a drag changes the order; clicking still selects a single row.")
        }
        OutputBox(items.joinToString(" → "))
    }
}

@Composable
fun DnDReorderTableTip() {
    var rows by remember { mutableStateOf(g6TableData) }
    var selected by remember { mutableIntStateOf(0) }
    val metrics = LocalSwingLookAndFeel.current.metrics
    fun move(from: Int, to: Int) {
        rows = rows.toMutableList().also { it.add(to, it.removeAt(from)) }
        selected = to
    }
    ScrollableExample {
        DemoSection("Drag & drop reorder JTable") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                JButton("Move up", { move(selected, selected - 1) }, enabled = selected > 0)
                JButton("Move down", { move(selected, selected + 1) }, enabled = selected < rows.lastIndex)
            }
            JScrollPane(Modifier.fillMaxWidth().height(190.dp), border = null) {
                JTable(
                    columns = listOf(JTableColumn("String"), JTableColumn("Integer"), JTableColumn("Boolean")),
                    rows = rows,
                    modifier = Modifier.pointerInput(rows, metrics) {
                        val header = metrics.tableHeaderHeight.roundToPx()
                        val height = metrics.tableRowHeight.roundToPx()
                        detectReorder(rows.indices, indexAt = { floor((it.y - header) / height).toInt() }, onMove = ::move)
                    },
                    selectedRow = selected,
                    onSelectedRowChange = { selected = it ?: selected },
                )
            }
            HintText("The selected row moves through the model; the selection follows the reordered row.")
        }
        OutputBox(rows.joinToString("\n") { it.joinToString(", ") })
    }
}

@Composable
fun DnDReorderTreeTip() {
    var root by remember {
        mutableStateOf(
            JTreeNode(
                "root",
                listOf(JTreeNode("node 0"), JTreeNode("node 1"), JTreeNode("node 2"), JTreeNode("node 3")),
            ),
        )
    }
    var selected by remember { mutableStateOf<JTreeNode?>(root.children.firstOrNull()) }
    val selectedIndex = root.children.indexOf(selected)
    val rowHeight = LocalSwingLookAndFeel.current.metrics.treeRowHeight
    var expanded by remember { mutableStateOf(true) }
    fun move(from: Int, to: Int) {
        selected = root.children[from]
        root = root.copy(children = root.children.toMutableList().also { it.add(to, it.removeAt(from)) })
    }
    ScrollableExample {
        DemoSection("Drag & drop reorder JTree") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                JButton("Move up", { move(selectedIndex, selectedIndex - 1) }, enabled = selectedIndex > 0)
                JButton("Move down", { move(selectedIndex, selectedIndex + 1) }, enabled = selectedIndex in 0 until root.children.lastIndex)
                JButton("Reset", {
                    root = JTreeNode("root", (0 until 4).map { JTreeNode("node $it") })
                    selected = root.children.firstOrNull()
                    expanded = true
                })
            }
            JScrollPane(Modifier.fillMaxWidth().height(190.dp), border = null) {
                JTree(
                    root = root,
                    selected = selected,
                    onSelectionChange = { selected = it },
                    expandedNodes = if (expanded) setOf(root) else emptySet(),
                    onExpandedChange = { expanded = root in it },
                    modifier = Modifier.fillMaxSize().pointerInput(root, expanded, rowHeight) {
                        if (!expanded) return@pointerInput
                        val height = rowHeight.roundToPx()
                        detectReorder(root.children.indices, indexAt = { floor(it.y / height).toInt() - 1 }, onMove = ::move)
                    },
                )
            }
            HintText("Drag a child onto another row or use the move buttons to reorder it.")
        }
        OutputBox(root.children.joinToString(" → ") { it.label })
    }
}
