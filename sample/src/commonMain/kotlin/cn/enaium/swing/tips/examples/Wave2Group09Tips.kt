package cn.enaium.swing.tips.examples

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cn.enaium.swing.components.JButton
import cn.enaium.swing.components.JCheckBox
import cn.enaium.swing.components.JComboBox
import cn.enaium.swing.components.JFileChooser
import cn.enaium.swing.components.JFileChooserMode
import cn.enaium.swing.components.JFileEntry
import cn.enaium.swing.components.JFrame
import cn.enaium.swing.components.JLabel
import cn.enaium.swing.components.JLayer
import cn.enaium.swing.components.JList
import cn.enaium.swing.components.JMenuBar
import cn.enaium.swing.components.JMenuItemModel
import cn.enaium.swing.components.JMenuModel
import cn.enaium.swing.components.JPopupMenu
import cn.enaium.swing.components.JRadioButton
import cn.enaium.swing.components.JScrollPane
import cn.enaium.swing.components.JSlider
import cn.enaium.swing.components.JSpinner
import cn.enaium.swing.components.JSplitPane
import cn.enaium.swing.components.JTab
import cn.enaium.swing.components.JTabbedPane
import cn.enaium.swing.components.JTable
import cn.enaium.swing.components.JTableColumn
import cn.enaium.swing.components.JTextArea
import cn.enaium.swing.components.JTextField
import cn.enaium.swing.components.JToolBar
import cn.enaium.swing.components.JToolTip
import cn.enaium.swing.components.JWindow
import cn.enaium.swing.components.MemoryFileChooserFileSystem
import cn.enaium.swing.components.SwingTabLayoutPolicy
import cn.enaium.swing.components.SwingTabPlacement
import cn.enaium.swing.SwingOrientation
import cn.enaium.swing.SwingScrollBarPolicy
import cn.enaium.swing.SwingSelectionMode
import cn.enaium.swing.theme.LocalSwingLookAndFeel
import cn.enaium.swing.tips.gallery.DemoRow
import cn.enaium.swing.tips.gallery.DemoSection
import cn.enaium.swing.tips.gallery.HintText
import cn.enaium.swing.tips.gallery.OutputBox
import cn.enaium.swing.tips.gallery.ScrollableExample
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

// ---------------------------------------------------------------------------
// Shared helpers for this group
// ---------------------------------------------------------------------------

private data class G09File(
    val name: String,
    val size: Long,
    val isDirectory: Boolean,
    val hidden: Boolean = false,
)

private val g09Files = listOf(
    G09File("Documents", 0, true),
    G09File("Projects", 0, true),
    G09File(".config", 4096, true, true),
    G09File("notes.txt", 1200, false),
    G09File("photo.png", 240_000, false),
    G09File("image.jpg", 180_000, false),
    G09File("archive.zip", 2_400_000, false),
    G09File(".secret", 32, false, true),
    G09File("README.md", 860, false),
)

private fun g09Size(size: Long): String = when {
    size <= 0 -> ""
    size < 1024 -> "$size B"
    size < 1024 * 1024 -> "${size / 1024} KB"
    else -> "${size / (1024 * 1024)} MB"
}

private fun g09MemoFiles(): MemoryFileChooserFileSystem = MemoryFileChooserFileSystem(
    homePath = "Documents",
    entries = listOf(
        JFileEntry("Projects", "Documents/Projects", isDirectory = true),
        JFileEntry("Images", "Documents/Images", isDirectory = true),
        JFileEntry("notes.txt", "Documents/notes.txt", size = 1200),
        JFileEntry("logo.png", "Documents/logo.png", size = 24_780),
        JFileEntry("photo.jpg", "Documents/photo.jpg", size = 180_000),
        JFileEntry(".hidden", "Documents/.hidden", size = 32),
        JFileEntry("Main.kt", "Documents/Projects/Main.kt", size = 1280),
    ),
)

@Composable
private fun G09ActiveBox(active: Boolean, content: @Composable () -> Unit) {
    val colors = LocalSwingLookAndFeel.current.colors
    Box(
        Modifier
            .padding(1.dp)
            .border(
                width = if (active) 2.dp else 1.dp,
                color = if (active) colors.selectionBackground else Color.Transparent,
                shape = RoundedCornerShape(3.dp),
            )
            .padding(1.dp),
    ) {
        content()
    }
}

@Composable
private fun G09ColorChip(color: Color) {
    Box(
        Modifier
            .size(30.dp)
            .background(color)
            .border(1.dp, Color(0xFF666666)),
    )
}

@Composable
private fun G09DashedFocusBox(gap: Int, show: Boolean, content: @Composable () -> Unit) {
    val dash = PathEffect.dashPathEffect(floatArrayOf(4f, 4f))
    val borderModifier = if (show) {
        Modifier.drawBehind {
            drawRect(
                color = Color(0xFF1976D2),
                style = Stroke(width = 1.5f, pathEffect = dash),
            )
        }
    } else {
        Modifier
    }
    Box(
        Modifier
            .padding(gap.dp)
            .then(borderModifier)
            .padding(2.dp),
    ) {
        content()
    }
}

@Composable
private fun G09FlipCard(value: Int) {
    Box(
        modifier = Modifier
            .width(64.dp)
            .height(88.dp)
            .background(Color(0xFF2D2D2D), RoundedCornerShape(6.dp))
            .border(1.dp, Color(0xFF484848), RoundedCornerShape(6.dp)),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(Color(0xFF0A0A0A))
                .align(Alignment.Center),
        )
        BasicText(
            text = value.toString().padStart(2, '0'),
            style = TextStyle(
                color = Color(0xFFE6E6E6),
                fontSize = 40.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
            ),
        )
    }
}

private data class G09FlatRow(val label: String, val depth: Int)

private data class G09CheckNode(
    val label: String,
    val children: List<G09CheckNode> = emptyList(),
) {
    val leaves: List<String>
        get() = if (children.isEmpty()) listOf(label) else children.flatMap { it.leaves }
}

// ---------------------------------------------------------------------------
// FileDialog
// ---------------------------------------------------------------------------

@Composable
fun FileDialogTip() {
    val fileSystem = remember { g09MemoFiles() }
    var mode by remember { mutableIntStateOf(0) }
    var visible by remember { mutableStateOf(false) }
    var log by remember { mutableStateOf("No dialog opened yet.") }
    ScrollableExample {
        DemoSection("FileDialog(Frame) / FileDialog(Dialog)") {
            DemoRow {
                JRadioButton("FileDialog(Frame)", mode == 0, { if (it) mode = 0 })
                JRadioButton("FileDialog(Dialog)", mode == 1, { if (it) mode = 1 })
            }
            JButton("Open FileDialog", {
                log = "Dialog opened for ${if (mode == 0) "Frame" else "Dialog"}."
                visible = true
            })
            HintText("Both variants return the selected file; this demo keeps the chooser inside the gallery.")
        }
        OutputBox(log)
    }
    JFileChooser(
        visible = visible,
        fileSystem = fileSystem,
        onDismissRequest = {
            visible = false
            log = "windowClosed\nFileDialog(${if (mode == 0) "Frame" else "Dialog"})\nNo file selected."
        },
        onApprove = { entries ->
            visible = false
            log = "windowOpened\nFileDialog(${if (mode == 0) "Frame" else "Dialog"})\nSelected: " +
                (entries.firstOrNull()?.path ?: "(none)")
        },
        title = if (mode == 0) "FileDialog(Frame frame, String title)" else "FileDialog(Dialog dialog, String title)",
        mode = JFileChooserMode.Open,
    )
}

// ---------------------------------------------------------------------------
// FileDirectoryComparator
// ---------------------------------------------------------------------------

@Composable
fun FileDirectoryComparatorTip() {
    var mode by remember { mutableIntStateOf(0) }
    var ascending by remember { mutableStateOf(true) }
    var selected by remember { mutableStateOf<Int?>(null) }
    val base = compareBy<G09File> { it.name.lowercase() }
    val comparator = when (mode) {
        1 -> {
            val dirKey = if (ascending) {
                compareByDescending<G09File> { it.isDirectory }
            } else {
                compareBy<G09File> { it.isDirectory }
            }
            dirKey.then(if (ascending) base else base.reversed())
        }
        2 -> {
            val inner = if (ascending) base else base.reversed()
            compareByDescending<G09File> { it.isDirectory }.then(inner)
        }
        else -> if (ascending) base else base.reversed()
    }
    val sorted = remember(mode, ascending) { g09Files.sortedWith(comparator) }
    val rows = sorted.map { listOf(it.name, g09Size(it.size), if (it.isDirectory) "Directory" else "File") }
    ScrollableExample {
        DemoSection("File directory comparators") {
            DemoRow {
                JRadioButton("Default", mode == 0, { if (it) mode = 0 })
                JRadioButton("Directory < File", mode == 1, { if (it) mode = 1 })
                JRadioButton("Group Sorting", mode == 2, { if (it) mode = 2 })
            }
            DemoRow {
                JButton(if (ascending) "Ascending" else "Descending", { ascending = !ascending })
                JLabel(if (mode == 2) "Directories always stay on top." else "Sort order applies to the whole list.")
            }
            JScrollPane(Modifier.fillMaxWidth().height(190.dp), border = null) {
                JTable(
                    columns = listOf(
                        JTableColumn("Name", width = 150.dp),
                        JTableColumn("Size", width = 90.dp),
                        JTableColumn("Type"),
                    ),
                    rows = rows,
                    selectedRow = selected,
                    onSelectedRowChange = { selected = it },
                )
            }
            HintText("Group Sorting keeps folders first in both directions; Directory < File reverses the whole list.")
        }
    }
}

// ---------------------------------------------------------------------------
// FileFilter
// ---------------------------------------------------------------------------

@Composable
fun FileFilterTip() {
    var filterIndex by remember { mutableIntStateOf(1) }
    val filters = listOf(
        "All files" to { _: G09File -> true },
        "*.png" to { file: G09File -> !file.isDirectory && file.name.endsWith(".png") },
        "*.jpg, *.jpeg" to { file: G09File ->
            !file.isDirectory && (file.name.endsWith(".jpg") || file.name.endsWith(".jpeg"))
        },
    )
    val visible = g09Files.filter { file -> file.isDirectory || filters[filterIndex].second(file) }
    var selected by remember { mutableIntStateOf(0) }
    val safeSelected = selected.coerceIn(0, (visible.size - 1).coerceAtLeast(0))
    ScrollableExample {
        DemoSection("JFileChooser file filters") {
            JComboBox(
                items = filters.map { it.first },
                selectedIndex = filterIndex,
                onSelectedIndexChange = { filterIndex = it; selected = 0 },
                modifier = Modifier.width(180.dp),
            )
            JScrollPane(Modifier.fillMaxWidth().height(170.dp), border = null) {
                JList(
                    items = visible,
                    selectedIndices = if (visible.isEmpty()) emptySet() else setOf(safeSelected),
                    onSelectionChange = { selected = it.firstOrNull() ?: 0 },
                    cell = { _, file ->
                        JLabel(
                            text = (if (file.isDirectory) "[dir]  " else "       ") + file.name,
                            modifier = Modifier.padding(horizontal = 6.dp),
                        )
                    },
                )
            }
            HintText("Directories stay visible; the choosable filter only removes non-matching files.")
        }
        OutputBox("Filter: ${filters[filterIndex].first}\nVisible entries: ${visible.size}")
    }
}

// ---------------------------------------------------------------------------
// FileHidingEnabled
// ---------------------------------------------------------------------------

@Composable
fun FileHidingEnabledTip() {
    var showHidden by remember { mutableStateOf(false) }
    var visible by remember { mutableStateOf(false) }
    var log by remember { mutableStateOf("awt.file.showHiddenFiles: simulated false") }
    val visibleFiles = g09Files.filter { showHidden || !it.hidden }
    val fileSystem = remember { g09MemoFiles() }
    ScrollableExample {
        DemoSection("JFileChooser isFileHidingEnabled") {
            JCheckBox("Show hidden files (isFileHidingEnabled = ${!showHidden})", showHidden, { showHidden = it })
            JButton("Open chooser", { visible = true })
            Column(Modifier.fillMaxWidth().border(1.dp, LocalSwingLookAndFeel.current.colors.border)) {
                visibleFiles.forEach { file ->
                    JLabel(
                        text = (if (file.isDirectory) "[dir]  " else "       ") + file.name,
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 3.dp),
                    )
                }
            }
            HintText("Hidden entries never reach the chooser's table while file hiding is enabled.")
        }
        OutputBox(log)
    }
    JFileChooser(
        visible = visible,
        fileSystem = fileSystem,
        onDismissRequest = { visible = false },
        onApprove = { entries ->
            visible = false
            log = "Selected: " + (entries.firstOrNull()?.path ?: "(none)") +
                "\nshowHiddenFiles = $showHidden"
        },
        title = "JFileChooser",
        mode = JFileChooserMode.Open,
        showHiddenFiles = showHidden,
    )
}

// ---------------------------------------------------------------------------
// FileHistory
// ---------------------------------------------------------------------------

@Composable
fun FileHistoryTip() {
    var recent by remember { mutableStateOf(emptyList<String>()) }
    var selected by remember { mutableIntStateOf(-1) }
    var counter by remember { mutableIntStateOf(1) }
    var opened by remember { mutableStateOf("(none)") }
    fun push(name: String) {
        recent = (listOf(name) + recent.filter { it != name }).take(3)
        selected = 0
    }
    ScrollableExample {
        DemoSection("Recent items history (max 3)") {
            DemoRow {
                JButton("New file", {
                    val name = "sample${counter}.jpg~"
                    counter += 1
                    push(name)
                    opened = name
                })
                JButton("Reopen selected", {
                    val name = recent.getOrNull(selected)
                    if (name != null) {
                        opened = name
                        push(name)
                    }
                })
            }
            JScrollPane(Modifier.fillMaxWidth().height(100.dp), border = null) {
                JList(
                    items = recent.ifEmpty { listOf("(Empty)") },
                    selectedIndices = if (selected >= 0) setOf(selected) else emptySet(),
                    onSelectionChange = { selected = it.firstOrNull() ?: -1 },
                    cell = { index, item ->
                        JLabel(
                            text = if (recent.isEmpty()) item else "${index + 1}: $item",
                            modifier = Modifier.padding(horizontal = 6.dp),
                        )
                    },
                )
            }
            HintText("Opening a recent item moves it back to the beginning of the history list.")
        }
        OutputBox("Opened: $opened\nHistory: ${recent.joinToString(" > ").ifEmpty { "(empty)" }}")
    }
}

// ---------------------------------------------------------------------------
// FileListFlavor
// ---------------------------------------------------------------------------

@Composable
fun FileListFlavorTip() {
    var rows by remember {
        mutableStateOf(
            listOf(
                listOf("0", "notes.txt", "Documents/notes.txt"),
                listOf("1", "logo.png", "Documents/logo.png"),
            ),
        )
    }
    var selected by remember { mutableStateOf<Int?>(null) }
    var nextNumber by remember { mutableIntStateOf(2) }
    var dropIndex by remember { mutableIntStateOf(0) }
    val droppedPool = listOf("photo.jpg", "archive.zip", "Main.kt")
    ScrollableExample {
        DemoSection("javaFileListFlavor drop simulation") {
            DemoRow {
                JButton("Simulate drop", {
                    val name = droppedPool[dropIndex % droppedPool.size]
                    dropIndex += 1
                    rows = rows + listOf(listOf(nextNumber.toString(), name, "Documents/$name"))
                    nextNumber += 1
                })
                JButton("Delete selected", {
                    val index = selected
                    if (index != null && index in rows.indices) {
                        rows = rows.filterIndexed { i, _ -> i != index }
                        selected = null
                    }
                })
            }
            JScrollPane(Modifier.fillMaxWidth().height(180.dp), border = null) {
                JTable(
                    columns = listOf(
                        JTableColumn("No.", width = 50.dp),
                        JTableColumn("Name", width = 130.dp),
                        JTableColumn("Full Path"),
                    ),
                    rows = rows,
                    selectedRow = selected,
                    onSelectedRowChange = { selected = it },
                )
            }
            HintText("A drop accepted through DataFlavor.javaFileListFlavor appends one row per dropped file.")
        }
    }
}

// ---------------------------------------------------------------------------
// FileSystemTreeWithCheckBox
// ---------------------------------------------------------------------------

private val g09CheckTree = listOf(
    G09CheckNode(
        "Documents",
        listOf(
            G09CheckNode("Projects", listOf(G09CheckNode("src"), G09CheckNode("build"))),
            G09CheckNode("Images", listOf(G09CheckNode("logo.png"), G09CheckNode("photo.jpg"))),
            G09CheckNode("notes.txt"),
        ),
    ),
    G09CheckNode(
        "Downloads",
        listOf(
            G09CheckNode("archive.zip"),
            G09CheckNode("manual.pdf"),
        ),
    ),
)

@Composable
private fun G09CheckTreeRows(
    node: G09CheckNode,
    depth: Int,
    selected: Set<String>,
    onToggle: (G09CheckNode, Boolean) -> Unit,
) {
    val leaves = node.leaves
    val selectedCount = leaves.count { it in selected }
    val checked = selectedCount == leaves.size && leaves.isNotEmpty()
    val partial = selectedCount in 1 until leaves.size
    Row(
        Modifier.fillMaxWidth().padding(start = (depth * 18).dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        JCheckBox(
            text = node.label,
            checked = checked,
            onCheckedChange = { onToggle(node, it) },
        )
        if (partial) {
            JLabel(" - partial", fontSize = 10.sp, color = Color(0xFFC62828))
        }
    }
    node.children.forEach { child ->
        G09CheckTreeRows(child, depth + 1, selected, onToggle)
    }
}

@Composable
fun FileSystemTreeWithCheckBoxTip() {
    var selected by remember { mutableStateOf(setOf("src")) }
    ScrollableExample {
        DemoSection("File-system tree with tri-state check boxes") {
            JLabel("Select folders or individual files.", fontSize = 11.sp, color = Color(0xFF555555))
            Column(Modifier.fillMaxWidth().border(1.dp, LocalSwingLookAndFeel.current.colors.border)) {
                g09CheckTree.forEach { node ->
                    G09CheckTreeRows(node, 0, selected) { target, checked ->
                        val leaves = target.leaves.toSet()
                        selected = if (checked) selected + leaves else selected - leaves
                    }
                }
            }
            HintText("A parent is partially checked until every descendant leaf is selected.")
        }
        OutputBox("Checked leaves: ${selected.sorted().joinToString().ifEmpty { "(none)" }}")
    }
}

// ---------------------------------------------------------------------------
// FileViewFullRowSelection
// ---------------------------------------------------------------------------

@Composable
fun FileViewFullRowSelectionTip() {
    val colors = LocalSwingLookAndFeel.current.colors
    var fullRow by remember { mutableStateOf(true) }
    var selected by remember { mutableIntStateOf(0) }
    ScrollableExample {
        DemoSection("FileView.fullRowSelection") {
            JCheckBox("FileView.fullRowSelection", fullRow, { fullRow = it })
            Column(
                Modifier
                    .fillMaxWidth()
                    .border(1.dp, colors.border)
                    .padding(2.dp),
            ) {
                g09Files.forEachIndexed { index, file ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .background(
                                if (selected == index && fullRow) colors.selectionBackground else Color.Transparent,
                            )
                            .clickable { selected = index }
                            .padding(horizontal = 6.dp, vertical = 3.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        JLabel(
                            text = if (file.isDirectory) "[D]" else "[F]",
                            fontSize = 10.sp,
                            modifier = Modifier.width(28.dp),
                            color = if (selected == index && fullRow) colors.selectionForeground else colors.foreground,
                        )
                        Box(
                            Modifier
                                .background(
                                    if (selected == index && !fullRow) colors.selectionBackground else Color.Transparent,
                                    RoundedCornerShape(2.dp),
                                )
                                .padding(horizontal = 3.dp),
                        ) {
                            JLabel(
                                text = file.name,
                                color = if (selected == index) colors.selectionForeground else colors.foreground,
                            )
                        }
                    }
                }
            }
            HintText("With full-row selection the highlight spans the viewport width; otherwise only the name is marked.")
        }
        OutputBox("Selected: ${g09Files[selected].name}\nfullRowSelection = $fullRow")
    }
}

// ---------------------------------------------------------------------------
// FillsViewportHeight
// ---------------------------------------------------------------------------

@Composable
fun FillsViewportHeightTip() {
    var fills by remember { mutableStateOf(true) }
    var blue by remember { mutableStateOf(false) }
    var selected by remember { mutableIntStateOf(-1) }
    val colors = LocalSwingLookAndFeel.current.colors
    val rows = remember { List(5) { r -> List(3) { c -> "R${r + 1}C${c + 1}" } } }
    val background = if (blue) Color(0xFFBBDEFB) else Color.White
    ScrollableExample {
        DemoSection("JTable fillsViewportHeight") {
            DemoRow {
                JCheckBox("FillsViewportHeight", fills, { fills = it })
                JCheckBox("Blue table background", blue, { blue = it })
                JButton("clearSelection", { selected = -1 })
            }
            Column(
                Modifier
                    .fillMaxWidth()
                    .height(190.dp)
                    .background(background)
                    .border(1.dp, colors.border),
            ) {
                JTable(
                    columns = listOf(JTableColumn("A"), JTableColumn("B"), JTableColumn("C")),
                    rows = rows,
                    selectedRow = if (selected >= 0) selected else null,
                    onSelectedRowChange = { selected = it ?: -1 },
                )
                if (fills) {
                    Spacer(Modifier.fillMaxWidth().weight(1f))
                }
            }
            HintText("When enabled, the table background fills the viewport below the last row.")
        }
    }
}

// ---------------------------------------------------------------------------
// FilterWithoutSorting
// ---------------------------------------------------------------------------

@Composable
fun FilterWithoutSortingTip() {
    val data = remember {
        listOf("AAA" to 0, "BBB" to 1, "CCC" to 2, "DDD" to 3, "EEE" to 4, "FFF" to 5)
    }
    var onlyEven by remember { mutableStateOf(false) }
    var selected by remember { mutableStateOf<Int?>(null) }
    val rows = data
        .filterIndexed { index, _ -> !onlyEven || index % 2 == 0 }
        .map { (label, number) -> listOf(label, number.toString(), if (number % 2 == 0) "true" else "false") }
    ScrollableExample {
        DemoSection("Filter without sorting") {
            JCheckBox("filter: idx % 2 == 0", onlyEven, { onlyEven = it; selected = null })
            JScrollPane(Modifier.fillMaxWidth().height(180.dp), border = null) {
                JTable(
                    columns = listOf(JTableColumn("String"), JTableColumn("Integer"), JTableColumn("Boolean")),
                    rows = rows,
                    selectedRow = selected,
                    onSelectedRowChange = { selected = it },
                )
            }
            HintText("isSortable(column) returns false, so the header cannot reorder the filtered rows.")
        }
    }
}

// ---------------------------------------------------------------------------
// FilteredTable
// ---------------------------------------------------------------------------

@Composable
fun FilteredTableTip() {
    val allRows = remember {
        listOf(
            listOf("Name 1", "comment..."),
            listOf("Name 2", "Test"),
            listOf("Name d", "ee"),
            listOf("Name c", "Test cc"),
            listOf("Name b", "Test bb"),
            listOf("Name a", "ff"),
            listOf("Name 0", "Test aa"),
            listOf("Name 1", "comment..."),
            listOf("Name 2", "Test"),
            listOf("Name d", "gg"),
            listOf("Name c", "Test cc"),
            listOf("Name b", "Test bb"),
            listOf("Name a", "hh"),
            listOf("Name 0", "Test aa"),
        )
    }
    var oddRows by remember { mutableStateOf(false) }
    var selected by remember { mutableStateOf<Int?>(null) }
    val rows = allRows.mapIndexedNotNull { index, row ->
        if (oddRows && index % 2 == 0) null else listOf(index.toString()) + row
    }
    ScrollableExample {
        DemoSection("Filter rows in a data model") {
            JCheckBox("display an odd number of rows", oddRows, { oddRows = it; selected = null })
            JScrollPane(Modifier.fillMaxWidth().height(190.dp), border = null) {
                JTable(
                    columns = listOf(
                        JTableColumn("No.", width = 55.dp),
                        JTableColumn("Name", width = 120.dp),
                        JTableColumn("Comment"),
                    ),
                    rows = rows,
                    selectedRow = selected,
                    onSelectedRowChange = { selected = it },
                )
            }
            HintText("Filtering rebuilds the model rows while the original data list stays intact.")
        }
        OutputBox("Visible rows: ${rows.size} / ${allRows.size}")
    }
}

// ---------------------------------------------------------------------------
// FirstCharToUpperCase
// ---------------------------------------------------------------------------

@Composable
fun FirstCharToUpperCaseTip() {
    var plain by remember { mutableStateOf("abc") }
    var filtered by remember { mutableStateOf("abc") }
    ScrollableExample {
        DemoSection("Default") {
            JTextField(plain, { plain = it }, Modifier.fillMaxWidth())
        }
        DemoSection("FirstCharToUpperCase") {
            JTextField(
                value = filtered,
                onValueChange = { input -> filtered = input.replaceFirstChar { it.uppercase() } },
                modifier = Modifier.fillMaxWidth(),
            )
            DemoRow {
                JButton("Reset", { plain = "abc"; filtered = "abc" })
                JLabel("filtered: $filtered")
            }
            HintText("A document filter uppercases the first typed character and keeps the caret at the start.")
        }
    }
}

// ---------------------------------------------------------------------------
// FishEyeTable
// ---------------------------------------------------------------------------

@Composable
fun FishEyeTableTip() {
    val items = remember { listOf("aaa") + (0 until 20).map { "Name: $it" } }
    var selected by remember { mutableIntStateOf(0) }
    ScrollableExample {
        DemoSection("Fish-eye table row sizes") {
            JScrollPane(Modifier.fillMaxWidth().height(230.dp), border = null) {
                JList(
                    items = items,
                    selectedIndices = setOf(selected),
                    onSelectionChange = { selected = it.firstOrNull() ?: selected },
                    modifier = Modifier.fillMaxWidth(),
                    cell = { index, item ->
                        val distance = kotlin.math.abs(index - selected)
                        val fontSize = when (distance) {
                            0 -> 17.sp
                            1 -> 15.sp
                            2 -> 12.sp
                            else -> 10.sp
                        }
                        val background = when (distance) {
                            0 -> Color(0xFFBBDEFB)
                            1 -> Color(0xFFE3F2FD)
                            2 -> Color(0xFFF5F5F5)
                            else -> Color.Transparent
                        }
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .height(24.dp)
                                .background(background)
                                .padding(horizontal = 10.dp),
                            contentAlignment = Alignment.CenterStart,
                        ) {
                            JLabel(item, fontSize = fontSize)
                        }
                    },
                )
            }
            HintText("Rows grow smoothly around the selected row, imitating a fish-eye lens.")
        }
        OutputBox("Selected row: $selected")
    }
}

// ---------------------------------------------------------------------------
// FiveStarRatingLabel
// ---------------------------------------------------------------------------

@Composable
fun FiveStarRatingLabelTip() {
    var rating by remember { mutableIntStateOf(35) }
    val full = rating / 10
    val tenths = rating % 10
    ScrollableExample {
        DemoSection("Five star rating label") {
            BoxWithConstraints(Modifier.fillMaxWidth().height(54.dp)) {
                val availableWidth = maxWidth
                BasicText(
                    text = "★★★★★",
                    style = TextStyle(color = Color(0xFFBDBDBD), fontSize = 44.sp),
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Clip,
                    modifier = Modifier.width(availableWidth),
                )
                Box(
                    Modifier
                        .width(availableWidth * (rating / 50f))
                        .height(54.dp)
                        .clipToBounds(),
                ) {
                    BasicText(
                        text = "★★★★★",
                        style = TextStyle(color = Color(0xFFFFB300), fontSize = 44.sp),
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Clip,
                        modifier = Modifier.width(availableWidth),
                    )
                }
            }
            JSlider(
                value = rating,
                onValueChange = { rating = it },
                min = 0,
                max = 50,
                paintTicks = true,
                paintLabels = true,
                majorTickSpacing = 10,
                labelTable = mapOf(0 to "0", 10 to "1", 20 to "2", 30 to "3", 40 to "4", 50 to "5"),
            )
            DemoRow {
                JButton("3.5", { rating = 35 })
                JButton("4.3", { rating = 43 })
                JButton("5.0", { rating = 50 })
                JLabel("Rating: $full.$tenths", fontWeight = FontWeight.Bold)
            }
            HintText("The gold stars are clipped at a fractional width so half ratings remain visible.")
        }
    }
}

// ---------------------------------------------------------------------------
// FixedColumnTableSorting
// ---------------------------------------------------------------------------

@Composable
fun FixedColumnTableSortingTip() {
    var rows by remember {
        mutableStateOf((1..6).map { i -> listOf(i.toString(), (i * 10).toString(), "A$i", "B$i", "C$i", "D$i") })
    }
    var selected by remember { mutableStateOf<Int?>(null) }
    val fixedRows = rows.map { listOf(it[0], it[1]) }
    val mainRows = rows.map { it.drop(2) }
    ScrollableExample {
        DemoSection("Fixed columns with a shared selection model") {
            JButton("add 0..<100", {
                rows = rows + (0 until 100).map { i ->
                    listOf(i.toString(), (i + 1).toString(), "A$i", "B$i", "C$i", "D$i")
                }
            })
            Row(Modifier.fillMaxWidth().height(200.dp), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                JScrollPane(
                    Modifier.width(150.dp),
                    border = null,
                    horizontalScrollBarPolicy = SwingScrollBarPolicy.Never,
                ) {
                    JTable(
                        columns = listOf(
                            JTableColumn("fixed 1", width = 70.dp),
                            JTableColumn("fixed 2", width = 70.dp),
                        ),
                        rows = fixedRows,
                        selectedRow = selected,
                        onSelectedRowChange = { selected = it },
                    )
                }
                JScrollPane(
                    Modifier.weight(1f),
                    border = null,
                    horizontalScrollBarPolicy = SwingScrollBarPolicy.AsNeeded,
                ) {
                    JTable(
                        columns = listOf(
                            JTableColumn("A", width = 60.dp),
                            JTableColumn("B", width = 60.dp),
                            JTableColumn("C", width = 60.dp),
                            JTableColumn("D", width = 60.dp),
                        ),
                        rows = mainRows,
                        selectedRow = selected,
                        onSelectedRowChange = { selected = it },
                    )
                }
            }
            HintText("The left table stays put while the right table scrolls; both share the selected row index.")
        }
    }
}

// ---------------------------------------------------------------------------
// FixedDividerSplitPane
// ---------------------------------------------------------------------------

@Composable
fun FixedDividerSplitPaneTip() {
    var enabled by remember { mutableStateOf(true) }
    var zeroDivider by remember { mutableStateOf(false) }
    var divider by remember { mutableStateOf(0.5f) }
    var text by remember { mutableStateOf("") }
    val items = remember { (1..12).map { "Tree row $it" } }
    var selected by remember { mutableIntStateOf(0) }
    val top: @Composable () -> Unit = {
        JScrollPane(Modifier.fillMaxSize(), border = null) {
            JList(
                items = items,
                selectedIndices = setOf(selected),
                onSelectionChange = { selected = it.firstOrNull() ?: selected },
            )
        }
    }
    val bottom: @Composable () -> Unit = {
        JScrollPane(Modifier.fillMaxSize(), border = null) {
            JTextArea(text, { text = it }, Modifier.fillMaxSize(), rows = 4)
        }
    }
    ScrollableExample {
        DemoSection("JSplitPane enabled / divider size") {
            DemoRow {
                JCheckBox("setEnabled($enabled)", enabled, { enabled = it })
                JCheckBox("setDividerSize(0)", zeroDivider, { zeroDivider = it })
            }
            if (zeroDivider) {
                Column(Modifier.fillMaxWidth().height(200.dp)) {
                    Box(Modifier.fillMaxWidth().weight(1f)) { top() }
                    Spacer(Modifier.fillMaxWidth().height(1.dp).background(Color(0xFF9E9E9E)))
                    Box(Modifier.fillMaxWidth().weight(1f)) { bottom() }
                }
            } else {
                JSplitPane(
                    first = top,
                    second = bottom,
                    modifier = Modifier.fillMaxWidth().height(200.dp),
                    orientation = SwingOrientation.Vertical,
                    dividerLocation = divider,
                    onDividerLocationChange = { if (enabled) divider = it },
                    oneTouchExpandable = true,
                )
            }
            HintText("With setEnabled(false) the divider ignores drags; divider size 0 removes the grip entirely.")
        }
        OutputBox("enabled = $enabled\ndividerLocation = ${(divider * 100).toInt()}%")
    }
}

// ---------------------------------------------------------------------------
// FixedSizeFileChooser
// ---------------------------------------------------------------------------

@Composable
fun FixedSizeFileChooserTip() {
    val fileSystem = remember { g09MemoFiles() }
    var visible by remember { mutableStateOf(false) }
    var chooserWidth by remember { mutableIntStateOf(340) }
    var chooserHeight by remember { mutableIntStateOf(240) }
    var variant by remember { mutableStateOf("Default") }
    var log by remember { mutableStateOf("No chooser opened yet.") }
    ScrollableExample {
        DemoSection("Fixed size file chooser") {
            DemoRow {
                JButton("Default", { variant = "Default"; chooserWidth = 340; chooserHeight = 240; visible = true })
                JButton("Resizable(false)", { variant = "Resizable(false)"; chooserWidth = 300; chooserHeight = 240; visible = true })
                JButton("MinimumSize(640, 480)", { variant = "MinimumSize(640, 480)"; chooserWidth = 520; chooserHeight = 360; visible = true })
            }
            Box(
                Modifier
                    .width((chooserWidth / 2).dp)
                    .height((chooserHeight / 2).dp)
                    .background(Color(0xFFE3F2FD))
                    .border(1.dp, Color(0xFF1565C0)),
                contentAlignment = Alignment.Center,
            ) {
                JLabel("$variant\n${chooserWidth}x${chooserHeight}", fontSize = 11.sp)
            }
            HintText("The preview tracks the requested dialog bounds; the chooser itself uses a fixed themed dialog size.")
        }
        OutputBox(log)
    }
    JFileChooser(
        visible = visible,
        fileSystem = fileSystem,
        onDismissRequest = {
            visible = false
            log = "$variant: windowClosed"
        },
        onApprove = { entries ->
            visible = false
            log = "$variant: ${entries.firstOrNull()?.path ?: "(none)"}"
        },
        modifier = Modifier.width(chooserWidth.dp),
        title = "JFileChooser - $variant",
        mode = JFileChooserMode.Open,
    )
}

// ---------------------------------------------------------------------------
// FixedSizeFrame
// ---------------------------------------------------------------------------

@Composable
fun FixedSizeFrameTip() {
    var resizable by remember { mutableStateOf(true) }
    ScrollableExample {
        DemoSection("Frame#setResizable(boolean)") {
            JCheckBox("setResizable: $resizable", resizable, { resizable = it })
            Box(Modifier.width(if (resizable) 360.dp else 260.dp)) {
                JFrame(
                    modifier = Modifier.fillMaxWidth(),
                    title = "FixedSizeFrame",
                    decorated = true,
                ) {
                    Column(Modifier.fillMaxWidth().padding(10.dp)) {
                        JLabel("Resizable: $resizable")
                        JLabel(if (resizable) "The window edge can be dragged." else "The window size is locked.")
                        if (resizable) {
                            Canvas(Modifier.align(Alignment.End).size(18.dp)) {
                                drawLine(Color(0xFF757575), Offset(size.width - 10f, size.height), Offset(size.width, size.height - 10f), 1f)
                                drawLine(Color(0xFF757575), Offset(size.width - 5f, size.height), Offset(size.width, size.height - 5f), 1f)
                            }
                        }
                    }
                }
            }
            HintText("A non-resizable frame keeps its preferred size; only the resize grip disappears.")
        }
    }
}

// ---------------------------------------------------------------------------
// FixedSummaryRow
// ---------------------------------------------------------------------------

@Composable
fun FixedSummaryRowTip() {
    var values by remember {
        mutableStateOf(listOf(1 to 1, 1 to 2, 1 to -1, 1 to 3, 1 to 0, 1 to 5, 1 to 4))
    }
    var selected by remember { mutableStateOf<Int?>(null) }
    val sumA = values.sumOf { it.first }
    val sumB = values.sumOf { it.second }
    val rows = values.map { listOf(it.first.toString(), it.second.toString()) }
    ScrollableExample {
        DemoSection("Fixed summary row") {
            DemoRow {
                JButton("Add row", { values = values + (0 to 0) })
                JButton("Reset", { values = listOf(1 to 1, 1 to 2, 1 to -1, 1 to 3, 1 to 0, 1 to 5, 1 to 4) })
            }
            Column(Modifier.fillMaxWidth().border(1.dp, LocalSwingLookAndFeel.current.colors.border)) {
                JTable(
                    columns = listOf(JTableColumn("A", width = 90.dp), JTableColumn("B", width = 90.dp)),
                    rows = rows,
                    selectedRow = selected,
                    onSelectedRowChange = { selected = it },
                    editableCells = true,
                    onCellEdit = { row, column, value ->
                        val number = value.toIntOrNull()
                        if (number != null && row in values.indices) {
                            values = values.mapIndexed { index, pair ->
                                if (index != row) {
                                    pair
                                } else if (column == 0) {
                                    number to pair.second
                                } else {
                                    pair.first to number
                                }
                            }
                        }
                    },
                )
                Row(
                    Modifier
                        .fillMaxWidth()
                        .background(Color(0xFFFFB74D))
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    JLabel("Σ", modifier = Modifier.width(82.dp), fontWeight = FontWeight.Bold)
                    JLabel(sumA.toString(), modifier = Modifier.width(82.dp), fontWeight = FontWeight.Bold)
                    JLabel(sumB.toString(), fontWeight = FontWeight.Bold)
                }
            }
            HintText("Edit an A or B cell; the pinned summary row recalculates both column totals.")
        }
    }
}

// ---------------------------------------------------------------------------
// FixedWidthColumn
// ---------------------------------------------------------------------------

@Composable
fun FixedWidthColumnTip() {
    var firstWidth by remember { mutableIntStateOf(60) }
    val rows = remember { List(8) { r -> List(3) { c -> "r${r + 1}c${c + 1}" } } }
    ScrollableExample {
        DemoSection("Fixed width column") {
            DemoRow {
                JLabel("Column 0 width:")
                JSpinner(firstWidth, { firstWidth = it }, min = 40, max = 160, step = 10, modifier = Modifier.width(100.dp))
                JLabel("${firstWidth}dp")
            }
            JScrollPane(Modifier.fillMaxWidth().height(190.dp), border = null) {
                JTable(
                    columns = listOf(
                        JTableColumn("Column 0", width = firstWidth.dp),
                        JTableColumn("Column 1"),
                        JTableColumn("Column 2"),
                    ),
                    rows = rows,
                    showHeader = true,
                )
            }
            HintText("Column 0 keeps an explicit width; resizing it here mirrors setMin/MaxWidth in Swing.")
        }
    }
}

// ---------------------------------------------------------------------------
// FlatTabbedPane
// ---------------------------------------------------------------------------

@Composable
fun FlatTabbedPaneTip() {
    var selected by remember { mutableIntStateOf(0) }
    var scrollLayout by remember { mutableStateOf(true) }
    val orange = Color(0xFFFF9600)
    val tabs = listOf("A", "B", "C", "D").map { id ->
        JTab(
            title = id,
            content = {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(130.dp)
                        .background(orange)
                        .padding(12.dp),
                    contentAlignment = Alignment.TopStart,
                ) {
                    JLabel("$id: flat orange content", color = Color.White)
                }
            },
        )
    }
    ScrollableExample {
        DemoSection("Flat tabbed pane") {
            JCheckBox("SCROLL_TAB_LAYOUT", scrollLayout, { scrollLayout = it })
            JTabbedPane(
                tabs = tabs,
                selectedIndex = selected,
                onSelectedIndexChange = { selected = it },
                modifier = Modifier.fillMaxWidth().height(190.dp),
                tabPlacement = SwingTabPlacement.Left,
                tabLayoutPolicy = if (scrollLayout) SwingTabLayoutPolicy.Scroll else SwingTabLayoutPolicy.Wrap,
            )
            HintText("Tabs are on the left and all content borders share the selected orange fill.")
        }
    }
}

// ---------------------------------------------------------------------------
// FlatTable
// ---------------------------------------------------------------------------

@Composable
fun FlatTableTip() {
    var verticalLines by remember { mutableStateOf(false) }
    var horizontalLines by remember { mutableStateOf(true) }
    var alternating by remember { mutableStateOf(false) }
    var selected by remember { mutableStateOf<Int?>(null) }
    val rows = remember { List(10) { r -> List(3) { c -> "${r + 1}-${c + 1}" } } }
    val colors = LocalSwingLookAndFeel.current.colors
    ScrollableExample {
        DemoSection("Flat table") {
            DemoRow {
                JCheckBox("showVerticalLines", verticalLines, { verticalLines = it })
                JCheckBox("showHorizontalLines", horizontalLines, { horizontalLines = it })
                JCheckBox("striped rows", alternating, { alternating = it })
            }
            Box(
                Modifier
                    .fillMaxWidth()
                    .border(1.dp, Color(0xFFFFA500))
                    .background(colors.fieldBackground),
            ) {
                JScrollPane(Modifier.fillMaxWidth().height(190.dp), border = null) {
                    JTable(
                        columns = listOf(JTableColumn("One"), JTableColumn("Two"), JTableColumn("Three")),
                        rows = rows,
                        selectedRow = selected,
                        onSelectedRowChange = { selected = it },
                        showVerticalLines = verticalLines,
                        showHorizontalLines = horizontalLines,
                        alternatingRows = alternating,
                    )
                }
            }
            HintText("Interaction rows are separated by grid lines only; there are no raised borders.")
        }
    }
}

// ---------------------------------------------------------------------------
// FlatTreeNodeRoundedCornerSelection
// ---------------------------------------------------------------------------

@Composable
fun FlatTreeNodeRoundedCornerSelectionTip() {
    val rows = remember {
        listOf(
            G09FlatRow("src", 0),
            G09FlatRow("main", 1),
            G09FlatRow("Main.kt", 2),
            G09FlatRow("ui", 1),
            G09FlatRow("Theme.kt", 2),
            G09FlatRow("docs", 0),
            G09FlatRow("README.md", 1),
            G09FlatRow("LICENSE", 0),
        )
    }
    var selected by remember { mutableStateOf(setOf(1, 2)) }
    var style by remember { mutableIntStateOf(1) }
    val colors = LocalSwingLookAndFeel.current.colors
    ScrollableExample {
        DemoSection("Rounded tree selection") {
            JComboBox(
                items = listOf("Default", "Rounded", "Flattened"),
                selectedIndex = style,
                onSelectedIndexChange = { style = it },
                modifier = Modifier.width(150.dp),
            )
            JScrollPane(Modifier.fillMaxWidth().height(200.dp), border = null) {
                JList(
                    items = rows,
                    selectedIndices = selected,
                    onSelectionChange = { selected = it },
                    selectionMode = SwingSelectionMode.MultipleInterval,
                    cell = { index, row ->
                        val isSelected = index in selected
                        val previous = (index - 1) in selected
                        val next = (index + 1) in selected
                        val shape = when (style) {
                            0 -> RoundedCornerShape(0.dp)
                            1 -> RoundedCornerShape(4.dp)
                            else -> RoundedCornerShape(
                                topStart = if (previous) 0.dp else 4.dp,
                                bottomStart = if (next) 0.dp else 4.dp,
                                topEnd = if (previous) 0.dp else 4.dp,
                                bottomEnd = if (next) 0.dp else 4.dp,
                            )
                        }
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .height(22.dp)
                                .clip(shape)
                                .background(if (isSelected) colors.selectionBackground else Color.Transparent)
                                .padding(horizontal = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Spacer(Modifier.width((row.depth * 18).dp))
                            JLabel(
                                row.label,
                                color = if (isSelected) colors.selectionForeground else colors.foreground,
                            )
                        }
                    },
                )
            }
            HintText("Flattened style joins adjacent selected rows into a single rounded band.")
        }
        OutputBox("Selected rows: ${selected.sorted().joinToString()}")
    }
}

// ---------------------------------------------------------------------------
// FlatteningPathIterator
// ---------------------------------------------------------------------------

@Composable
fun FlatteningPathIteratorTip() {
    var flatness by remember { mutableIntStateOf(4) }
    val segments = (120 / flatness).coerceIn(8, 120)
    ScrollableExample {
        DemoSection("FlatteningPathIterator") {
            Canvas(Modifier.fillMaxWidth().height(180.dp)) {
                val cx = size.width / 2f
                val cy = size.height / 2f
                val rx = size.minDimension * 0.40f
                val ry = size.minDimension * 0.30f
                drawOval(
                    color = Color(0xFF1565C0),
                    topLeft = Offset(cx - rx, cy - ry),
                    size = Size(rx * 2f, ry * 2f),
                    style = Stroke(width = 2f),
                )
                for (i in 0 until segments) {
                    val angle = 2.0 * PI * i / segments
                    val x = cx + rx * cos(angle).toFloat()
                    val y = cy + ry * sin(angle).toFloat()
                    drawRect(
                        color = Color(0xFFD32F2F),
                        topLeft = Offset(x - 2f, y - 2f),
                        size = Size(4f, 4f),
                    )
                }
            }
            JSlider(
                value = flatness,
                onValueChange = { flatness = it },
                min = 1,
                max = 10,
                paintTicks = true,
                paintLabels = true,
                majorTickSpacing = 1,
            )
            HintText("A smaller flatness value produces more line segments and red sample points.")
        }
        OutputBox("flatness = $flatness\nsegments = $segments")
    }
}

// ---------------------------------------------------------------------------
// FlipClock
// ---------------------------------------------------------------------------

@Composable
fun FlipClockTip() {
    var syncCount by remember { mutableIntStateOf(0) }
    var running by remember { mutableStateOf(true) }
    val time = key(syncCount) { rememberLocalTime(running) }
    ScrollableExample {
        DemoSection("Flip clock") {
            Row(
                Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF0A0A0A))
                    .padding(16.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                G09FlipCard(time.hour)
                BasicText(
                    ":",
                    style = TextStyle(color = Color(0xFFE6E6E6), fontSize = 36.sp, fontWeight = FontWeight.Bold),
                    modifier = Modifier.padding(horizontal = 6.dp),
                )
                G09FlipCard(time.minute)
                BasicText(
                    ":",
                    style = TextStyle(color = Color(0xFFE6E6E6), fontSize = 36.sp, fontWeight = FontWeight.Bold),
                    modifier = Modifier.padding(horizontal = 6.dp),
                )
                G09FlipCard(time.second)
            }
            DemoRow {
                JButton(if (running) "Pause" else "Resume", { running = !running })
                JButton("Sync to local time", { syncCount++ })
            }
            HintText("Each card advances once per second; the clock wraps after midnight.")
        }
    }
}

// ---------------------------------------------------------------------------
// FloatableMenuBar
// ---------------------------------------------------------------------------

@Composable
fun FloatableMenuBarTip() {
    var floating by remember { mutableStateOf(false) }
    var lastAction by remember { mutableStateOf("(none)") }
    val menus = listOf(
        JMenuModel(
            "JMenu 1",
            listOf(
                JMenuItemModel.Action("1", { lastAction = "JMenu 1 / 1" }),
                JMenuItemModel.Action("22", { lastAction = "JMenu 1 / 22" }),
                JMenuItemModel.Separator,
                JMenuItemModel.Action("333", { lastAction = "JMenu 1 / 333" }),
            ),
        ),
        JMenuModel(
            "JMenu 2",
            listOf(
                JMenuItemModel.Action("4444", { lastAction = "JMenu 2 / 4444" }),
                JMenuItemModel.Action("55555", { lastAction = "JMenu 2 / 55555" }),
            ),
        ),
    )
    ScrollableExample {
        DemoSection("Floatable menu bar") {
            JCheckBox("Float the menu bar", floating, { floating = it })
            JToolBar(orientation = SwingOrientation.Horizontal) {
                if (floating) {
                    JLabel("JMenuBar is floating in its own window")
                } else {
                    JMenuBar(menus)
                }
            }
            JLabel("Last action: $lastAction")
            HintText("A menu bar hosted by a JToolBar can be moved into a floating window.")
        }
    }
    JWindow(
        visible = floating,
        onDismissRequest = { floating = false },
        width = 280.dp,
    ) {
        JMenuBar(menus)
    }
}

// ---------------------------------------------------------------------------
// FloatingToolBarLayout
// ---------------------------------------------------------------------------

@Composable
fun FloatingToolBarLayoutTip() {
    var floating by remember { mutableStateOf(false) }
    var selectedLine by remember { mutableIntStateOf(0) }
    val chips = listOf(
        Color.Red,
        Color.Green,
        Color.Blue,
        Color(0xFFFF9800),
        Color.Cyan,
    )
    ScrollableExample {
        DemoSection("Floating toolbar layout") {
            JButton(if (floating) "Dock toolbar" else "Float toolbar", { floating = !floating })
            Row(Modifier.fillMaxWidth().height(190.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                JToolBar(
                    orientation = if (floating) SwingOrientation.Horizontal else SwingOrientation.Vertical,
                ) {
                    if (floating) {
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            chips.chunked(3).forEach { rowColors ->
                                Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                                    rowColors.forEach { color -> G09ColorChip(color) }
                                }
                            }
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            chips.forEach { color -> G09ColorChip(color) }
                        }
                    }
                }
                JScrollPane(Modifier.weight(1f).fillMaxSize(), border = null) {
                    JList(
                        items = (1..20).map { "Editor line $it" },
                        selectedIndices = setOf(selectedLine),
                        onSelectionChange = { selectedLine = it.firstOrNull() ?: selectedLine },
                    )
                }
            }
            HintText("Docked shows a vertical strip; floating reflows the same chips into a 3-column grid.")
        }
    }
}

// ---------------------------------------------------------------------------
// FloatingToolBarStartingLocation
// ---------------------------------------------------------------------------

@Composable
fun FloatingToolBarStartingLocationTip() {
    var floating by remember { mutableStateOf(false) }
    var location by remember { mutableStateOf("docked") }
    var checked by remember { mutableStateOf(true) }
    var text by remember { mutableStateOf("") }
    ScrollableExample {
        DemoSection("Floating toolbar starting location") {
            JToolBar(orientation = SwingOrientation.Horizontal) {
                JCheckBox("JCheckBox", checked, { checked = it })
                JTextField(text, { text = it }, Modifier.width(140.dp), placeholder = "JTextField")
            }
            DemoRow {
                JButton("Float at (120, 160)", { location = "(120, 160)"; floating = true })
                JButton("Float at (240, 80)", { location = "(240, 80)"; floating = true })
            }
            JLabel("Current location: $location")
            HintText("setFloatingLocation is applied before setFloating(true) so the window opens at a chosen point.")
        }
    }
    JWindow(
        visible = floating,
        onDismissRequest = { floating = false; location = "docked" },
        width = 300.dp,
    ) {
        Column(Modifier.fillMaxWidth().padding(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            JLabel("Floating toolbar at $location")
            JToolBar(orientation = SwingOrientation.Horizontal) {
                JCheckBox("JCheckBox", checked, { checked = it })
                JTextField(text, { text = it }, Modifier.width(140.dp), placeholder = "JTextField")
            }
        }
    }
}

// ---------------------------------------------------------------------------
// FocusAfterClosingCurrentTab
// ---------------------------------------------------------------------------

@Composable
fun FocusAfterClosingCurrentTabTip() {
    var titles by remember { mutableStateOf(listOf("aa aa", "bbb bbb", "ccc", "d", "ee")) }
    var selected by remember { mutableIntStateOf(0) }
    var history by remember { mutableStateOf(listOf("aa aa")) }
    var counter by remember { mutableIntStateOf(1) }

    fun select(index: Int) {
        if (index in titles.indices) {
            selected = index
            val title = titles[index]
            history = listOf(title) + history.filter { it != title }
        }
    }

    fun addTab(focus: Boolean) {
        val title = "tab $counter"
        counter += 1
        titles = titles + title
        if (focus || titles.size == 1) select(titles.lastIndex)
    }

    val tabs = titles.map { title ->
        JTab(
            title = title,
            content = {
                Box(Modifier.fillMaxWidth().height(110.dp).padding(10.dp)) {
                    JLabel("Content: $title")
                }
            },
        )
    }
    ScrollableExample {
        DemoSection("Focus after closing the current tab") {
            JTabbedPane(
                tabs = tabs,
                selectedIndex = selected,
                onSelectedIndexChange = { select(it) },
                modifier = Modifier.fillMaxWidth().height(170.dp),
                closable = true,
                onTabClose = { index ->
                    val closing = titles.getOrNull(index)
                    if (closing != null) {
                        val remaining = titles.toMutableList().also { it.removeAt(index) }
                        titles = remaining
                        history = history.filter { it != closing }
                        if (remaining.isEmpty()) {
                            selected = -1
                        } else {
                            val target = history.firstOrNull { it in remaining } ?: remaining.first()
                            select(remaining.indexOf(target))
                        }
                    }
                },
            )
            DemoRow {
                JButton("add tab", { addTab(false) })
                JButton("add tab with focus", { addTab(true) })
            }
            HintText("Closing a tab selects the most recently used tab that is still open.")
        }
        OutputBox("MRU order: ${history.filter { it in titles }.joinToString(" > ").ifEmpty { "(none)" }}")
    }
}

// ---------------------------------------------------------------------------
// FocusBeforePopup
// ---------------------------------------------------------------------------

@Composable
fun FocusBeforePopupTip() {
    var field1 by remember { mutableStateOf("Default setComponentPopupMenu") }
    var field2 by remember { mutableStateOf("Override JPopupMenu#show(...)") }
    var target by remember { mutableIntStateOf(0) }
    var copied by remember { mutableStateOf("") }
    var visible by remember { mutableStateOf(false) }
    var log by remember { mutableStateOf("Focus: textField1") }
    fun focusedText(): String = if (target == 0) field1 else field2
    fun setFocusedText(value: String) {
        if (target == 0) field1 = value else field2 = value
    }
    val entries = listOf(
        JMenuItemModel.Action(
            "Cut",
            {
                val text = focusedText()
                copied = text
                setFocusedText("")
                log = "Cut ${text.length} chars from textField${target + 1}"
                visible = false
            },
            enabled = focusedText().isNotEmpty(),
        ),
        JMenuItemModel.Action(
            "Copy",
            {
                copied = focusedText()
                log = "Copied from textField${target + 1}"
                visible = false
            },
            enabled = focusedText().isNotEmpty(),
        ),
        JMenuItemModel.Action(
            "Paste",
            {
                setFocusedText(focusedText() + copied)
                log = "Pasted into textField${target + 1}"
                visible = false
            },
            enabled = copied.isNotEmpty(),
        ),
    )
    ScrollableExample {
        DemoSection("Focus before popup") {
            DemoRow {
                JRadioButton("textField1", target == 0, {
                    if (it) {
                        target = 0
                        log = "Focus: textField1"
                    }
                })
                JRadioButton("textField2", target == 1, {
                    if (it) {
                        target = 1
                        log = "Focus: textField2"
                    }
                })
            }
            JTextField(field1, { field1 = it }, Modifier.fillMaxWidth())
            JTextField(field2, { field2 = it }, Modifier.fillMaxWidth())
            JButton("Show context menu", { visible = true })
            HintText("The popup opens for the focused field; cut, copy and paste operate on that field's text.")
        }
        OutputBox("$log\nClipboard: ${copied.ifEmpty { "(empty)" }}")
    }
    JPopupMenu(
        entries = entries,
        visible = visible,
        onDismissRequest = { visible = false },
    )
}

// ---------------------------------------------------------------------------
// FocusBorder
// ---------------------------------------------------------------------------

@Composable
fun FocusBorderTip() {
    var value1 by remember { mutableStateOf("1111111111111111") }
    var value2 by remember { mutableStateOf("2222222222222") }
    var focus2 by remember { mutableStateOf(false) }
    var enabled by remember { mutableStateOf(true) }
    val colors = LocalSwingLookAndFeel.current.colors
    ScrollableExample {
        DemoSection("Default focus border") {
            JTextField(value1, { value1 = it }, Modifier.fillMaxWidth(), enabled = enabled)
        }
        DemoSection("RoundedCornerBorder focus ring") {
            JCheckBox("setEnabled", enabled, { enabled = it })
            Box(
                Modifier
                    .fillMaxWidth()
                    .onFocusChanged { focus2 = it.hasFocus }
                    .padding(2.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(colors.fieldBackground)
                    .border(
                        width = if (focus2 && enabled) 2.dp else 1.dp,
                        color = if (focus2 && enabled) Color(0xFF1976D2) else colors.fieldBorder,
                        shape = RoundedCornerShape(6.dp),
                    )
                    .padding(2.dp),
            ) {
                JTextField(value2, { value2 = it }, Modifier.fillMaxWidth(), enabled = enabled)
            }
            HintText("The custom border thickens and turns blue when the embedded field owns focus.")
        }
    }
}

// ---------------------------------------------------------------------------
// FocusCycleRoot
// ---------------------------------------------------------------------------

@Composable
fun FocusCycleRootTip() {
    var values by remember { mutableStateOf(List(6) { "field ${it + 1}" }) }
    var active by remember { mutableIntStateOf(0) }
    var leftRoot by remember { mutableStateOf(true) }
    var rightRoot by remember { mutableStateOf(true) }
    fun nextFocus() {
        active = when {
            active < 2 -> active + 1
            active == 2 -> if (leftRoot) 0 else 3
            active < 5 -> active + 1
            else -> if (rightRoot) 3 else 0
        }
    }
    fun update(index: Int, value: String) {
        values = values.toMutableList().also { it[index] = value }
    }
    ScrollableExample {
        DemoSection("Focus cycle root") {
            DemoRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Column(Modifier.weight(1f)) {
                    JLabel("left")
                    JCheckBox("setFocusCycleRoot", leftRoot, { leftRoot = it })
                    for (index in 0..2) {
                        G09ActiveBox(active == index) {
                            JTextField(values[index], { update(index, it) }, Modifier.fillMaxWidth())
                        }
                    }
                }
                Column(Modifier.weight(1f)) {
                    JLabel("right")
                    JCheckBox("setFocusTraversalPolicyProvider", rightRoot, { rightRoot = it })
                    for (index in 3..5) {
                        G09ActiveBox(active == index) {
                            JTextField(values[index], { update(index, it) }, Modifier.fillMaxWidth())
                        }
                    }
                }
            }
            DemoRow {
                JButton("Next focus", { nextFocus() })
                JButton("Reset", {
                    active = 0
                    values = List(6) { "field ${it + 1}" }
                })
            }
            HintText("With a cycle root, tabbing past the last field wraps inside that panel instead of crossing over.")
        }
        OutputBox("Focused: ${values[active]}\nleft cycle root = $leftRoot\nright provider = $rightRoot")
    }
}

// ---------------------------------------------------------------------------
// FocusDashedRectGap
// ---------------------------------------------------------------------------

@Composable
fun FocusDashedRectGapTip() {
    var gap by remember { mutableIntStateOf(4) }
    var show by remember { mutableStateOf(true) }
    ScrollableExample {
        DemoSection("Button.dashedRectGapX/Y/Width/Height") {
            JSlider(
                value = gap,
                onValueChange = { gap = it },
                min = 0,
                max = 12,
                paintTicks = true,
                paintLabels = true,
                majorTickSpacing = 4,
            )
            JCheckBox("Show dashed focus rectangle", show, { show = it })
            DemoRow(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                G09DashedFocusBox(gap, show) {
                    JButton("JButton", {})
                }
                G09DashedFocusBox(gap, show) {
                    JCheckBox("JCheckBox", true, {})
                }
                G09DashedFocusBox(gap, show) {
                    JRadioButton("JRadioButton", true, {})
                }
            }
            HintText("The gap value controls how far the dashed rectangle sits from the control bounds.")
        }
        OutputBox("dashedRectGap = ${gap}dp")
    }
}

// ---------------------------------------------------------------------------
// FocusLostBehavior
// ---------------------------------------------------------------------------

@Composable
fun FocusLostBehaviorTip() {
    val initial = "ABCDE12345"
    var drafts by remember { mutableStateOf(List(4) { initial }) }
    var committed by remember { mutableStateOf(List(4) { initial }) }
    var commitsOnValidEdit by remember { mutableStateOf(false) }
    val behaviors = listOf("COMMIT_OR_REVERT", "REVERT", "COMMIT", "PERSIST")
    fun updateDraft(index: Int, value: String) {
        drafts = drafts.toMutableList().also { it[index] = value }
        if (commitsOnValidEdit && value.length == 10 && value.all { it.isLetterOrDigit() }) {
            committed = committed.toMutableList().also { it[index] = value }
        }
    }
    fun loseFocus() {
        val newDrafts = drafts.toMutableList()
        val newCommitted = committed.toMutableList()
        for (index in drafts.indices) {
            val draft = drafts[index]
            val valid = draft.length == 10 && draft.all { it.isLetterOrDigit() }
            when (index) {
                0 -> {
                    if (valid) {
                        newCommitted[index] = draft
                    } else {
                        newDrafts[index] = committed[index]
                    }
                }
                1 -> newDrafts[index] = committed[index]
                2 -> {
                    if (valid) {
                        newCommitted[index] = draft
                    } else {
                        newDrafts[index] = committed[index]
                    }
                }
                else -> Unit
            }
        }
        drafts = newDrafts
        committed = newCommitted
    }
    ScrollableExample {
        DemoSection("JFormattedTextField focus lost behavior") {
            behaviors.forEachIndexed { index, behavior ->
                JLabel("$behavior (mask UUUUUUUUUU)")
                JTextField(
                    value = drafts[index],
                    onValueChange = { updateDraft(index, it) },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = "UUUUUUUUUU",
                )
            }
            DemoRow {
                JButton("Lose focus (apply behavior)", { loseFocus() })
                JButton("Reset", {
                    drafts = List(4) { initial }
                    committed = List(4) { initial }
                })
            }
            JCheckBox("setCommitsOnValidEdit", commitsOnValidEdit, { commitsOnValidEdit = it })
            HintText("REVERT restores the committed value, COMMIT keeps valid edits, PERSIST leaves the draft in place.")
        }
        OutputBox("committed: ${committed.joinToString()}\ndrafts: ${drafts.joinToString()}")
    }
}

// ---------------------------------------------------------------------------
// FocusTraversal
// ---------------------------------------------------------------------------

@Composable
fun FocusTraversalTip() {
    var policy by remember { mutableIntStateOf(0) }
    var editable by remember { mutableStateOf(true) }
    var active by remember { mutableIntStateOf(0) }
    val items = listOf("NORTH", "SOUTH", "WEST", "EAST", "TEXT")
    var text by remember { mutableStateOf("JTextArea") }
    val order = when (policy) {
        1 -> listOf("EAST", "WEST", "SOUTH", "NORTH") + (if (editable) listOf("TEXT") else emptyList())
        2 -> listOf("NORTH", "WEST") + (if (editable) listOf("TEXT") else emptyList()) + listOf("EAST", "SOUTH")
        else -> listOf("NORTH", "SOUTH", "WEST", "EAST") + (if (editable) listOf("TEXT") else emptyList())
    }
    fun next() {
        if (order.isEmpty()) return
        val currentName = items[active]
        val currentPosition = order.indexOf(currentName)
        val nextPosition = if (currentPosition < 0) 0 else (currentPosition + 1) % order.size
        active = items.indexOf(order[nextPosition])
    }
    ScrollableExample {
        DemoSection("FocusTraversalPolicy") {
            DemoRow {
                JRadioButton("Default", policy == 0, { if (it) policy = 0 })
                JRadioButton("Custom", policy == 1, { if (it) policy = 1 })
                JRadioButton("Layout", policy == 2, { if (it) policy = 2 })
                JCheckBox("setEditable", editable, { editable = it })
            }
            Column(Modifier.fillMaxWidth()) {
                G09ActiveBox(active == 0) {
                    JButton("NORTH", { active = 0 }, Modifier.fillMaxWidth())
                }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    Box(Modifier.weight(1f)) {
                        G09ActiveBox(active == 2) {
                            JButton("WEST", { active = 2 }, Modifier.fillMaxWidth())
                        }
                    }
                    Box(Modifier.weight(1f)) {
                        G09ActiveBox(active == 3) {
                            JButton("EAST", { active = 3 }, Modifier.fillMaxWidth())
                        }
                    }
                }
                G09ActiveBox(active == 1) {
                    JButton("SOUTH", { active = 1 }, Modifier.fillMaxWidth())
                }
                G09ActiveBox(active == 4) {
                    JTextArea(
                        value = text,
                        onValueChange = { text = it },
                        modifier = Modifier.fillMaxWidth(),
                        editable = editable,
                        rows = 2,
                    )
                }
                DemoRow {
                    JButton("Next focus", { next() })
                    JLabel("Policy order: ${order.joinToString(" → ")}")
                }
            }
            HintText("The custom policy traverses EAST, WEST, SOUTH, NORTH, then the text area.")
        }
        OutputBox(
            "Focused: ${items[active]}\nisFocusTraversalPolicyProvider = true\n" +
                "isFocusCycleRoot = ${policy == 0}",
        )
    }
}

// ---------------------------------------------------------------------------
// FocusTraversalKeys
// ---------------------------------------------------------------------------

@Composable
fun FocusTraversalKeysTip() {
    var arrowKeys by remember { mutableStateOf(false) }
    var active by remember { mutableIntStateOf(0) }
    var log by remember { mutableStateOf("FORWARD_TRAVERSAL_KEYS: TAB, RIGHT, DOWN") }
    val labels = listOf("111", "222", "showOptionDialog", "333")
    fun move(delta: Int) {
        active = (active + delta + labels.size) % labels.size
    }
    ScrollableExample {
        DemoSection("Focus traversal keys") {
            JCheckBox("Add arrow keys to traversal keys", arrowKeys, {
                arrowKeys = it
                log = if (it) {
                    "FORWARD_TRAVERSAL_KEYS: TAB, RIGHT, DOWN\nBACKWARD_TRAVERSAL_KEYS: SHIFT+TAB, LEFT, UP"
                } else {
                    "FORWARD_TRAVERSAL_KEYS: TAB\nBACKWARD_TRAVERSAL_KEYS: SHIFT+TAB"
                }
            })
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                labels.forEachIndexed { index, label ->
                    Box(Modifier.weight(1f)) {
                        G09ActiveBox(active == index) {
                            JButton(
                                label,
                                {
                                    active = index
                                    log = if (label == "showOptionDialog") {
                                        "showOptionDialog opened; focus is on $label"
                                    } else {
                                        "Focus moved to $label"
                                    }
                                },
                                Modifier.fillMaxWidth(),
                            )
                        }
                    }
                }
            }
            DemoRow {
                JButton("Focus previous (Shift+Tab)", { move(-1) })
                JButton("Focus next (Tab)", { move(1) })
                JButton("←", {
                    if (arrowKeys) {
                        move(-1)
                    } else {
                        log = "LEFT ignored: it is not a traversal key"
                    }
                })
                JButton("→", {
                    if (arrowKeys) {
                        move(1)
                    } else {
                        log = "RIGHT ignored: it is not a traversal key"
                    }
                })
            }
            HintText("Arrow keys only traverse focus after they are added to the keyboard focus manager's key sets.")
        }
        OutputBox(log)
    }
}

// ---------------------------------------------------------------------------
// FontCanDisplay
// ---------------------------------------------------------------------------

@Composable
fun FontCanDisplayTip() {
    val families = listOf(
        "Default" to FontFamily.Default,
        "Serif" to FontFamily.Serif,
        "SansSerif" to FontFamily.SansSerif,
        "Monospace" to FontFamily.Monospace,
        "Cursive" to FontFamily.Cursive,
    )
    var familyIndex by remember { mutableIntStateOf(0) }
    var fontSize by remember { mutableIntStateOf(24) }
    val samples = listOf("🔒" to "U+1F512 lock", "★" to "U+2605 star", "日" to "U+65E5 CJK", "é" to "U+00E9 accent", "→" to "U+2192 arrow")
    val colors = LocalSwingLookAndFeel.current.colors
    ScrollableExample {
        DemoSection("Font.canDisplay preview") {
            JComboBox(
                items = families.map { it.first },
                selectedIndex = familyIndex,
                onSelectedIndexChange = { familyIndex = it },
                modifier = Modifier.width(160.dp),
            )
            JSlider(
                value = fontSize,
                onValueChange = { fontSize = it },
                min = 12,
                max = 48,
                paintTicks = true,
                paintLabels = true,
                majorTickSpacing = 12,
            )
            Box(
                Modifier
                    .fillMaxWidth()
                    .background(colors.fieldBackground)
                    .border(1.dp, colors.fieldBorder)
                    .padding(12.dp),
            ) {
                BasicText(
                    text = "🔒 ★ 日本語 é →",
                    style = TextStyle(
                        color = colors.fieldForeground,
                        fontSize = fontSize.sp,
                        fontFamily = families[familyIndex].second,
                    ),
                )
            }
            samples.forEach { (glyph, label) ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    BasicText(
                        text = glyph,
                        style = TextStyle(
                            color = colors.foreground,
                            fontSize = fontSize.sp,
                            fontFamily = families[familyIndex].second,
                        ),
                        modifier = Modifier.width(60.dp),
                    )
                    JLabel(label)
                }
            }
            HintText("Compose resolves missing glyphs through host font fallback; compare the rendered samples.")
        }
        OutputBox("Family: ${families[familyIndex].first}\nSize: ${fontSize}sp")
    }
}

// ---------------------------------------------------------------------------
// FontChange
// ---------------------------------------------------------------------------

@Composable
fun FontChangeTip() {
    var sizeIndex by remember { mutableIntStateOf(0) }
    val sizes = listOf(12, 24, 32)
    var text by remember { mutableStateOf("Test") }
    var checked by remember { mutableStateOf(true) }
    val look = LocalSwingLookAndFeel.current
    val size = sizes[sizeIndex]
    val scaled = look.copy(
        metrics = look.metrics.copy(
            fontSize = size.sp,
            smallFontSize = (size - 2).coerceAtLeast(8).sp,
        ),
    )
    ScrollableExample {
        DemoSection("Look-and-feel font change") {
            JComboBox(
                items = sizes.map { "$it pt" },
                selectedIndex = sizeIndex,
                onSelectedIndexChange = { sizeIndex = it },
                modifier = Modifier.width(100.dp),
            )
            CompositionLocalProvider(LocalSwingLookAndFeel provides scaled) {
                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    JLabel("Test: $size pt")
                    JTextField(text, { text = it }, Modifier.fillMaxWidth())
                    JCheckBox("Test check box", checked, { checked = it })
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        JButton("Dialog", {})
                        JLabel("Error message", color = Color(0xFFC62828))
                    }
                }
            }
            HintText("Replacing the look-and-feel's font metrics updates every nested Swing control at once.")
        }
        OutputBox("UIManager font resource: SansSerif $size pt")
    }
}

// ---------------------------------------------------------------------------
// ForceHeavyWeightPopupKey
// ---------------------------------------------------------------------------

@Composable
fun ForceHeavyWeightPopupKeyTip() {
    var heavy by remember { mutableStateOf(false) }
    var showTip by remember { mutableStateOf(false) }
    val tooltipText = "FORCE_HEAVYWEIGHT_POPUP: 1234567890"
    ScrollableExample {
        DemoSection("FORCE_HEAVYWEIGHT_POPUP") {
            JCheckBox("Force heavyweight popup", heavy, { heavy = it })
            JButton(if (showTip) "Hide tooltip" else "Show tooltip", { showTip = !showTip })
            JLayer(
                modifier = Modifier.fillMaxWidth().height(160.dp),
                content = {
                    Box(Modifier.fillMaxSize().background(Color(0x33646464))) {
                        Column(
                            Modifier.fillMaxSize().padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                        ) {
                            JLabel(
                                text = "Default: ToolTipText",
                                modifier = Modifier
                                    .background(Color(0xFFFFB74D))
                                    .padding(4.dp),
                                toolTipText = "Default tooltip: 1234567890",
                            )
                            JLabel(
                                text = "FORCE_HEAVYWEIGHT_POPUP",
                                modifier = Modifier
                                    .background(Color(0xFFF8BBD0))
                                    .padding(4.dp),
                                toolTipText = tooltipText,
                            )
                        }
                    }
                },
                layer = {
                    if (showTip) {
                        Box(
                            Modifier
                                .align(if (heavy) Alignment.TopEnd else Alignment.BottomEnd)
                                .padding(12.dp),
                        ) {
                            JToolTip(if (heavy) tooltipText else "Default: ToolTipText: 1234567890")
                        }
                    }
                },
            )
            HintText("The force key makes the popup heavyweight; here the glass layer paints the tooltip above the view.")
        }
        OutputBox("lightWeightPopupEnabled = ${!heavy}\ntooltipVisible = $showTip")
    }
}

// ---------------------------------------------------------------------------
// ForegroundHighlightPainter
// ---------------------------------------------------------------------------

@Composable
fun ForegroundHighlightPainterTip() {
    var text by remember { mutableStateOf("The quick brown fox jumps over the lazy dog.") }
    var password by remember { mutableStateOf("!1l2c$%34e5&6#7=8g9O0") }
    var revealed by remember { mutableStateOf(false) }
    val colors = LocalSwingLookAndFeel.current.colors
    val highlightPainter = VisualTransformation { input ->
        val annotated = buildAnnotatedString {
            append(input.text)
            val start = input.text.indexOf("quick")
            val end = input.text.indexOf("brown")
            if (start >= 0 && end > start) {
                addStyle(SpanStyle(color = Color(0xFFD32F2F)), start, end)
            }
        }
        TransformedText(annotated, OffsetMapping.Identity)
    }
    val digitPainter = VisualTransformation { input ->
        val annotated = buildAnnotatedString {
            input.text.forEach { character ->
                val shown = if (revealed) character else '•'
                if (character.isDigit()) {
                    withStyle(SpanStyle(color = Color(0xFF1565C0))) { append(shown) }
                } else {
                    append(shown)
                }
            }
        }
        TransformedText(annotated, OffsetMapping.Identity)
    }
    ScrollableExample {
        DemoSection("JTextField + HighlightFilter") {
            Box(
                Modifier
                    .fillMaxWidth()
                    .background(colors.fieldBackground)
                    .border(1.dp, colors.fieldBorder)
                    .padding(6.dp),
            ) {
                BasicTextField(
                    value = text,
                    onValueChange = { text = it },
                    modifier = Modifier.fillMaxWidth(),
                    textStyle = TextStyle(
                        color = colors.fieldForeground,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 13.sp,
                    ),
                    visualTransformation = highlightPainter,
                )
            }
            HintText("Only the 'quick brown' span is painted red; the caret still sees the original string.")
        }
        DemoSection("JPasswordField + HighlightFilter") {
            JCheckBox("show passwords", revealed, { revealed = it })
            Box(
                Modifier
                    .fillMaxWidth()
                    .background(colors.fieldBackground)
                    .border(1.dp, colors.fieldBorder)
                    .padding(6.dp),
            ) {
                BasicTextField(
                    value = password,
                    onValueChange = { password = it },
                    modifier = Modifier.fillMaxWidth(),
                    textStyle = TextStyle(
                        color = colors.fieldForeground,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 13.sp,
                    ),
                    visualTransformation = digitPainter,
                )
            }
            HintText("Digits keep their blue foreground while every other character uses the field colour.")
        }
    }
}
