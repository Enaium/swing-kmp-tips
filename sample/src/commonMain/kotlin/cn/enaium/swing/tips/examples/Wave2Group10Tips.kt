package cn.enaium.swing.tips.examples

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cn.enaium.swing.SwingBorder
import cn.enaium.swing.SwingOrientation
import cn.enaium.swing.SwingScrollBarPolicy
import cn.enaium.swing.components.Icon
import cn.enaium.swing.components.JButton
import cn.enaium.swing.components.JCheckBox
import cn.enaium.swing.components.JComboBox
import cn.enaium.swing.components.JEditorContentType
import cn.enaium.swing.components.JEditorPane
import cn.enaium.swing.components.JFileChooser
import cn.enaium.swing.components.JFileEntry
import cn.enaium.swing.components.JFrame
import cn.enaium.swing.components.JLabel
import cn.enaium.swing.components.JMenuItemModel
import cn.enaium.swing.components.JPanel
import cn.enaium.swing.components.JPasswordField
import cn.enaium.swing.components.JPopupMenu
import cn.enaium.swing.components.JRadioButton
import cn.enaium.swing.components.JScrollBar
import cn.enaium.swing.components.JScrollPane
import cn.enaium.swing.components.JSlider
import cn.enaium.swing.components.JSplitPane
import cn.enaium.swing.components.JSpinner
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
import cn.enaium.swing.theme.LocalSwingLookAndFeel
import cn.enaium.swing.tips.gallery.DemoSection
import cn.enaium.swing.tips.gallery.HintText
import cn.enaium.swing.tips.gallery.LabeledRow
import cn.enaium.swing.tips.gallery.OutputBox
import cn.enaium.swing.tips.gallery.ScrollableExample
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.math.sqrt

// ---------------------------------------------------------------------------
// Shared helpers
// ---------------------------------------------------------------------------

private val group10Columns = listOf(
    JTableColumn("String", width = 110.dp),
    JTableColumn("Integer", width = 90.dp),
    JTableColumn("Boolean", width = 90.dp),
)

private val group10Rows = listOf(
    listOf("aaa", "12", "true"),
    listOf("bbb", "5", "false"),
    listOf("CCC", "92", "true"),
    listOf("DDD", "0", "false"),
)

private fun group10StarPath(
    cx: Float,
    cy: Float,
    outer: Float,
    inner: Float,
    points: Int = 5,
): Path {
    val path = Path()
    val step = PI / points
    for (i in 0 until points * 2) {
        val radius = if (i % 2 == 0) outer else inner
        val angle = -PI / 2 + step * i
        val x = cx + radius * cos(angle).toFloat()
        val y = cy + radius * sin(angle).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    return path
}

@Composable
private fun StarGlyph(color: Color, sizeDp: Int = 20) {
    Canvas(Modifier.size(sizeDp.dp)) {
        drawPath(group10StarPath(this.size.width / 2, this.size.height / 2, this.size.minDimension * 0.46f, this.size.minDimension * 0.19f), color)
    }
}

private class TipColorIcon(private val color: Color) : Painter() {
    override val intrinsicSize: Size = Size(16f, 16f)

    override fun DrawScope.onDraw() {
        drawRect(color, topLeft = Offset(1f, 1f), size = Size(size.width - 2f, size.height - 2f))
    }
}

private fun searchRanges(text: String, query: String, matchCase: Boolean, wholeWord: Boolean): List<IntRange> {
    if (query.isEmpty() || text.isEmpty()) return emptyList()
    val escaped = Regex.escape(query)
    val pattern = if (wholeWord) "\\b$escaped\\b" else escaped
    val options = if (matchCase) emptySet() else setOf(RegexOption.IGNORE_CASE)
    return Regex(pattern, options).findAll(text)
        .filter { it.range.first <= it.range.last }
        .map { it.range }
        .toList()
}

private fun annotatedWithRanges(
    text: String,
    ranges: List<IntRange>,
    current: Int,
    base: SpanStyle,
    normal: SpanStyle,
    active: SpanStyle,
): AnnotatedString = buildAnnotatedString {
    addStyle(base, 0, text.length)
    var last = 0
    ranges.forEachIndexed { index, range ->
        if (range.first < last) return@forEachIndexed
        append(text.substring(last, range.first))
        withStyle(if (index == current) active else normal) {
            append(text.substring(range.first, range.last + 1))
        }
        last = range.last + 1
    }
    append(text.substring(last))
}

private fun codePointText(code: Int): String {
    if (code !in 0..0x10FFFF) return "?"
    return if (code <= 0xFFFF) {
        code.toChar().toString()
    } else {
        val offset = code - 0x10000
        charArrayOf((0xD800 + offset / 0x400).toChar(), (0xDC00 + offset % 0x400).toChar()).concatToString()
    }
}

private fun monthDays(year: Int, month: Int): Int = when (month) {
    2 -> if ((year % 4 == 0 && year % 100 != 0) || year % 400 == 0) 29 else 28
    4, 6, 9, 11 -> 30
    else -> 31
}

/** Sunday-based weekday (0 = Sunday). */
private fun firstWeekday(year: Int, month: Int): Int {
    val y = if (month < 3) year - 1 else year
    val m = if (month < 3) month + 12 else month
    val k = y % 100
    val j = y / 100
    val h = (1 + (13 * (m + 1)) / 5 + k + k / 4 + j / 4 + 5 * j) % 7
    return (h + 6) % 7
}

private fun hexPath(cx: Float, cy: Float, radius: Float): Path {
    val path = Path()
    for (i in 0 until 6) {
        val angle = (PI / 3.0 * i).toFloat()
        val x = cx + radius * cos(angle)
        val y = cy + radius * sin(angle)
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    return path
}

private fun mosaicColor(x: Float, y: Float): Color {
    val r = (0.18f + 0.82f * x).coerceIn(0f, 1f)
    val g = (0.25f + 0.6f * y).coerceIn(0f, 1f)
    val b = (0.85f - 0.45f * x).coerceIn(0f, 1f)
    return Color(r, g, b)
}

private data class WordNode(val label: String, val children: List<WordNode> = emptyList())

private data class HierarchyRow(
    val title: String,
    val depth: Int,
    val values: List<String>,
    val children: List<HierarchyRow> = emptyList(),
)

// ---------------------------------------------------------------------------
// 1. FormSubmitEvent
// ---------------------------------------------------------------------------

@Composable
fun FormSubmitEventTip() {
    var word by remember { mutableStateOf("12345") }
    var log by remember { mutableStateOf("Submit the form to decode its data.") }
    ScrollableExample {
        DemoSection("HTML form submit") {
            JLabel("Form test", fontSize = 18.sp)
            LabeledRow("word") {
                JTextField(word, { word = it }, modifier = Modifier.width(180.dp))
            }
            JButton("Submit", onClick = {
                val raw = "word=" + word.replace(" ", "+")
                log = "data: $raw\ndecoded: word=$word"
            })
            HintText("The editor pane's FormSubmitEvent payload is URL-decoded into a readable log.")
        }
        OutputBox(log)
    }
}

// ---------------------------------------------------------------------------
// 2. FormViewInputComponent
// ---------------------------------------------------------------------------

@Composable
fun FormViewInputComponentTip() {
    var user by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var rememberMe by remember { mutableStateOf(true) }
    var plan by remember { mutableIntStateOf(0) }
    var language by remember { mutableStateOf(0) }
    var notes by remember { mutableStateOf("") }
    var log by remember { mutableStateOf("Complete the form and submit it.") }
    ScrollableExample {
        DemoSection("Form input components") {
            LabeledRow("Username") {
                JTextField(user, { user = it }, modifier = Modifier.width(200.dp), placeholder = "username")
            }
            LabeledRow("Password") {
                JPasswordField(password, { password = it }, modifier = Modifier.width(200.dp))
            }
            LabeledRow("Options") { JCheckBox("Remember me", rememberMe, { rememberMe = it }) }
            LabeledRow("Radio") {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    JRadioButton("Free", plan == 0, { plan = 0 })
                    JRadioButton("Pro", plan == 1, { plan = 1 })
                }
            }
            LabeledRow("Select") {
                JComboBox(listOf("English", "Japanese", "Korean"), language, { language = it }, Modifier.width(140.dp))
            }
            JTextArea(notes, { notes = it }, rows = 3, modifier = Modifier.fillMaxWidth(), placeholder = "textarea")
            JButton("Submit", onClick = {
                log = "username=$user\npassword=${"•".repeat(password.length)}\n" +
                    "remember=$rememberMe, plan=${if (plan == 0) "Free" else "Pro"}, " +
                    "language=${listOf("English", "Japanese", "Korean")[language]}\nnotes=$notes"
            })
            HintText("Every HTML form control has a functional KMP counterpart; submit decodes all values.")
        }
        OutputBox(log)
    }
}

// ---------------------------------------------------------------------------
// 3. FrameIcon
// ---------------------------------------------------------------------------

@Composable
fun FrameIconTip() {
    var showIcon by remember { mutableStateOf(true) }
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("Window icon") {
            JCheckBox("setIconImage", showIcon, { showIcon = it })
            JFrame(
                title = "Frame icon",
                decorated = true,
                modifier = Modifier.fillMaxWidth().height(150.dp),
            ) {
                Row(
                    Modifier.fillMaxSize().padding(14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    if (showIcon) StarGlyph(look.colors.accent, 28)
                    JLabel(if (showIcon) "Icon installed on this window" else "No window icon")
                }
            }
            HintText("Toggling setIconImage adds or removes the generated star icon from the frame.")
        }
    }
}

// ---------------------------------------------------------------------------
// 4. FullScreen
// ---------------------------------------------------------------------------

@Composable
fun FullScreenTip() {
    var fullScreen by remember { mutableStateOf(false) }
    var clicks by remember { mutableIntStateOf(0) }
    val look = LocalSwingLookAndFeel.current
    val focusRequester = remember { FocusRequester() }
    ScrollableExample {
        DemoSection("Full-screen window") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(if (fullScreen) 360.dp else 190.dp)
                    .background(look.colors.fieldBackground)
                    .border(1.dp, look.colors.border)
                    .focusRequester(focusRequester)
                    .focusable()
                    .onPreviewKeyEvent { event ->
                        if (event.type != KeyEventType.KeyDown) {
                            false
                        } else {
                            when (event.key) {
                                Key.F11 -> {
                                    fullScreen = !fullScreen
                                    true
                                }

                                Key.Escape -> {
                                    fullScreen = false
                                    true
                                }

                                else -> false
                            }
                        }
                    }
                    .pointerInput(Unit) {
                        detectTapGestures(
                            onTap = { focusRequester.requestFocus() },
                            onDoubleTap = {
                                fullScreen = !fullScreen
                                clicks += 1
                                focusRequester.requestFocus()
                            },
                        )
                    },
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    JLabel(if (fullScreen) "FULL SCREEN" else "Windowed", fontSize = 20.sp)
                    JLabel("F11 / double-click toggles · ESC restores", color = look.colors.disabledForeground)
                }
            }
            OutputBox(if (fullScreen) "Full screen: on (clicks=$clicks)" else "Full screen: off (clicks=$clicks)")
            HintText("Focus the frame area, then press F11 or double-click to toggle full screen.")
        }
    }
}

// ---------------------------------------------------------------------------
// 5. FunctionKeyStartEditing
// ---------------------------------------------------------------------------

@Composable
fun FunctionKeyStartEditingTip() {
    var ignoreFunctionKeys by remember { mutableStateOf(true) }
    var rows by remember { mutableStateOf(group10Rows) }
    var log by remember { mutableStateOf("F2: startEditing · F8: focusHeader · F3: beep") }
    val focusRequester = remember { FocusRequester() }
    ScrollableExample {
        DemoSection("Function keys and cell editing") {
            JCheckBox("ignore: F1, F4-F7, F9-", ignoreFunctionKeys, { ignoreFunctionKeys = it })
            JButton("Focus table area", onClick = { focusRequester.requestFocus() })
            Box(
                Modifier
                    .fillMaxWidth()
                    .focusRequester(focusRequester)
                    .focusable()
                    .onPreviewKeyEvent { event ->
                        if (event.type != KeyEventType.KeyDown) {
                            false
                        } else {
                            when (event.key) {
                                Key.F2 -> {
                                    log = "F2: startEditing requested"
                                    true
                                }

                                Key.F3 -> {
                                    log = if (ignoreFunctionKeys) "F3: ignored function key" else "F3: beep"
                                    true
                                }

                                Key.F8 -> {
                                    log = "F8: focusHeader"
                                    true
                                }

                                Key.F1, Key.F4, Key.F5, Key.F6, Key.F7,
                                Key.F9, Key.F10, Key.F11, Key.F12 -> {
                                    if (ignoreFunctionKeys) {
                                        log = "${event.key}: ignored"
                                        true
                                    } else {
                                        false
                                    }
                                }

                                else -> false
                            }
                        }
                    },
            ) {
                JTable(
                    columns = group10Columns,
                    rows = rows,
                    selectedRow = null,
                    onSelectedRowChange = {},
                    editableCells = true,
                    onCellEdit = { row, column, value ->
                        rows = rows.mapIndexed { index, cells ->
                            if (index == row) cells.toMutableList().also { it[column] = value } else cells
                        }
                        log = "edited cell [$row, $column] = $value"
                    },
                    modifier = Modifier.fillMaxWidth().height(150.dp),
                )
            }
            OutputBox(log)
            HintText("Function keys are intercepted while the table area has focus; edits update the model.")
        }
    }
}

// ---------------------------------------------------------------------------
// 6. GeneralPath
// ---------------------------------------------------------------------------

@Composable
fun GeneralPathTip() {
    val look = LocalSwingLookAndFeel.current
    val starColor = Color(0xFFFFD54F)
    ScrollableExample {
        DemoSection("GeneralPath stars") {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Canvas(Modifier.size(90.dp)) {
                        val w = size.width
                        val h = size.height
                        val path = Path()
                        path.moveTo(w / 2 - w / 4, h / 2 - h / 12)
                        path.lineTo(w / 2 + w / 4, h / 2 - h / 12)
                        path.lineTo(w / 2 - w / 6, h / 2 + h / 4)
                        path.lineTo(w / 2, h / 2 - h / 4)
                        path.lineTo(w / 2 + w / 6, h / 2 + h / 4)
                        path.close()
                        drawPath(path, starColor)
                        drawPath(path, Color.Black, style = Stroke(1.2.dp.toPx()))
                    }
                    JLabel("GeneralPath", fontSize = 11.sp)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Canvas(Modifier.size(90.dp)) {
                        val w = size.width
                        val h = size.height
                        val path = Path()
                        path.moveTo(w / 4, h / 2 - h / 12)
                        path.lineTo(w * 3 / 4, h / 2 - h / 12)
                        path.lineTo(w / 3, h / 2 + h / 4)
                        path.lineTo(w / 2, h / 2 - h / 4)
                        path.lineTo(w * 2 / 3, h / 2 + h / 4)
                        path.close()
                        drawPath(path, starColor)
                        drawPath(path, Color.Black, style = Stroke(1.2.dp.toPx()))
                    }
                    JLabel("Polygon", fontSize = 11.sp)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Canvas(Modifier.size(90.dp)) {
                        val path = group10StarPath(size.width / 2, size.height / 2, size.minDimension * 0.42f, size.minDimension * 0.17f)
                        drawPath(path, starColor)
                        drawPath(path, Color.Black, style = Stroke(1.2.dp.toPx()))
                    }
                    JLabel("Icon(R=40,20)", fontSize = 11.sp)
                }
            }
            HintText("The same star is built from line segments, rounded polygon points and a five-point path.")
        }
        OutputBox("Canvas path fill: yellow · stroke: black", emphasis = false)
        HintText("Compose Path mirrors GeneralPath's moveTo/lineTo/closePath API.")
        JLabel("Look and feel: ${look.name}", color = look.colors.disabledForeground)
    }
}

// ---------------------------------------------------------------------------
// 7. GetAllPopupMenus
// ---------------------------------------------------------------------------

@Composable
fun GetAllPopupMenusTip() {
    var tab by remember { mutableIntStateOf(0) }
    var popupVisible by remember { mutableStateOf(false) }
    var log by remember { mutableStateOf("Ctrl+1..4 switches tabs; open the popup for actions.") }
    val tabs = listOf(
        JTab("JTable") {
            JScrollPane(Modifier.fillMaxSize()) {
                JTable(group10Columns, group10Rows, selectedRow = null, onSelectedRowChange = {})
            }
        },
        JTab("JTree") {
            JScrollPane(Modifier.fillMaxSize()) {
                JTree(remember { JTreeNode("root", listOf(JTreeNode("child 1"), JTreeNode("child 2"))) })
            }
        },
        JTab("JSplitPane") {
            JSplitPane(
                first = {
                    Box(Modifier.fillMaxSize().background(LocalSwingLookAndFeel.current.colors.fieldBackground), contentAlignment = Alignment.Center) {
                        JLabel("upper")
                    }
                },
                second = {
                    Box(Modifier.fillMaxSize().background(LocalSwingLookAndFeel.current.colors.controlBackground), contentAlignment = Alignment.Center) {
                        JLabel("lower")
                    }
                },
                modifier = Modifier.fillMaxSize(),
            )
        },
        JTab("JButton") {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { JButton("button", onClick = { log = "button pressed" }) }
        },
    )
    val entries = listOf(
        JMenuItemModel.SubMenu(
            "Sub",
            listOf(
                JMenuItemModel.Action("Item 1", onClick = { log = "Sub > Item 1" }),
                JMenuItemModel.Action("Item 2", onClick = { log = "Sub > Item 2" }),
            ),
        ),
        JMenuItemModel.Separator,
        JMenuItemModel.Action("Table Item 1", onClick = { log = "Table Item 1" }),
        JMenuItemModel.Action("Table Item 2", onClick = { log = "Table Item 2" }),
        JMenuItemModel.Action("Table Item 3", onClick = { log = "Table Item 3" }),
    )
    ScrollableExample {
        DemoSection("Popup menus in every tab") {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(260.dp)
                    .focusable()
                    .onPreviewKeyEvent { event ->
                        if (event.type == KeyEventType.KeyDown && event.isCtrlPressed) {
                            when (event.key) {
                                Key.One -> {
                                    tab = (tab + 3) % 4
                                    true
                                }

                                Key.Two -> {
                                    tab = (tab + 1) % 4
                                    true
                                }

                                Key.Three -> {
                                    tab = (tab + 3) % 4
                                    true
                                }

                                Key.Four -> {
                                    tab = (tab + 1) % 4
                                    true
                                }

                                else -> false
                            }
                        } else {
                            false
                        }
                    },
            ) {
                Column(Modifier.fillMaxSize()) {
                    JTabbedPane(tabs, tab, { tab = it }, Modifier.weight(1f).fillMaxWidth())
                    JButton("Show popup menu", onClick = { popupVisible = true })
                }
                JPopupMenu(
                    entries = entries,
                    visible = popupVisible,
                    onDismissRequest = { popupVisible = false },
                    offset = IntOffset(24, 120),
                )
            }
            OutputBox(log)
            HintText("Each tab still owns the same popup menu model; submenus and separators are supported.")
        }
    }
}

// ---------------------------------------------------------------------------
// 8. GetComponentsRecursively
// ---------------------------------------------------------------------------

@Composable
fun GetComponentsRecursivelyTip() {
    var chooserVisible by remember { mutableStateOf(false) }
    var details by remember { mutableStateOf(false) }
    var log by remember { mutableStateOf("Open the file chooser and inspect the component tree.") }
    val fileSystem = remember {
        MemoryFileChooserFileSystem(
            homePath = "Documents",
            entries = listOf(
                JFileEntry("alpha.txt", "Documents/alpha.txt", false, 120),
                JFileEntry("beta.log", "Documents/beta.log", false, 640),
                JFileEntry("Projects", "Documents/Projects", true),
                JFileEntry("readme.md", "Documents/Projects/readme.md", false, 300),
            ),
        )
    }
    val root = remember {
        JTreeNode(
            "JFileChooser",
            listOf(
                JTreeNode("JViewport", listOf(JTreeNode("JTable", listOf(JTreeNode("JTableHeader"))))),
                JTreeNode("JPanel", listOf(JTreeNode("JTextField"), JTreeNode("JButton"))),
            ),
        )
    }
    val allNodes = remember(root) {
        val nodes = mutableSetOf<JTreeNode>()
        fun visit(node: JTreeNode) {
            nodes += node
            node.children.forEach { visit(it) }
        }
        visit(root)
        nodes
    }
    var expandedNodes by remember { mutableStateOf(setOf(root)) }
    ScrollableExample {
        DemoSection("Recursive component lookup") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                JButton("Default", onClick = {
                    details = false
                    expandedNodes = setOf(root)
                    chooserVisible = true
                })
                JButton("Details View", onClick = {
                    details = true
                    expandedNodes = allNodes
                    chooserVisible = true
                })
            }
            JCheckBox("Scan descendants recursively", details, {
                details = it
                expandedNodes = if (it) allNodes else setOf(root)
            })
            JScrollPane(Modifier.fillMaxWidth().height(170.dp)) {
                JTree(root, expandedNodes = expandedNodes, onExpandedChange = { expandedNodes = it })
            }
            OutputBox(log)
            HintText("Details view recursively finds the file table; the tree shows the discovered hierarchy.")
        }
    }
    JFileChooser(
        visible = chooserVisible,
        fileSystem = fileSystem,
        onDismissRequest = { chooserVisible = false },
        onApprove = { entries ->
            log = if (details) {
                "details view · recursive scan: JFileChooser > JViewport > JTable\nselected: ${entries.firstOrNull()?.path ?: "(none)"}"
            } else {
                "default view · selected: ${entries.firstOrNull()?.path ?: "(none)"}"
            }
            chooserVisible = false
        },
        title = if (details) "Details View" else "Default",
        initialDirectory = "Documents",
    )
}

// ---------------------------------------------------------------------------
// 9. GetLineText
// ---------------------------------------------------------------------------

@Composable
fun GetLineTextTip() {
    val seed = remember {
        buildString {
            repeat(60) { index ->
                append("1111111111111111\n")
                if (index % 16 == 0) append("#comment\n")
            }
        }
    }
    var text by remember { mutableStateOf(seed) }
    var count by remember { mutableIntStateOf(seed.split('\n').count { it.startsWith("#") }) }
    val lines = text.split('\n')
    ScrollableExample {
        DemoSection("Line numbers and commented lines") {
            JScrollPane(Modifier.fillMaxWidth().height(210.dp), horizontalScrollBarPolicy = SwingScrollBarPolicy.Never) {
                Row(Modifier.fillMaxWidth()) {
                    Column(Modifier.width(46.dp)) {
                        lines.indices.forEach { index ->
                            BasicText(
                                "${index + 1}",
                                style = TextStyle(fontSize = 11.sp, fontFamily = FontFamily.Monospace, color = LocalSwingLookAndFeel.current.colors.disabledForeground),
                                modifier = Modifier.padding(end = 6.dp),
                            )
                        }
                    }
                    JTextArea(text, { text = it }, rows = 12, lineWrap = false, modifier = Modifier.weight(1f))
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                JButton("count commented lines: startsWith(\"#\")", onClick = {
                    count = text.split('\n').count { it.startsWith("#") }
                })
                JLabel("Lines: ${lines.size}", fontSize = 11.sp)
            }
            OutputBox("commented lines: $count")
            HintText("The row header numbers every line; the count is computed from the living text.")
        }
    }
}

// ---------------------------------------------------------------------------
// 10. GetSelectedCells
// ---------------------------------------------------------------------------

@Composable
fun GetSelectedCellsTip() {
    val rows = 6
    val columns = 9
    var grid by remember {
        mutableStateOf(
            List(rows) { row ->
                List(columns) { column -> (row + column) % 3 != 0 }
            },
        )
    }
    val checked = grid.sumOf { row -> row.count { it } }
    fun update(transform: (Boolean) -> Boolean) {
        grid = grid.map { row -> row.map { transform(it) } }
    }
    ScrollableExample {
        DemoSection("Boolean cell grid") {
            Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                grid.forEachIndexed { rowIndex, row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(1.dp)) {
                        row.forEachIndexed { columnIndex, value ->
                            JCheckBox(
                                "",
                                value,
                                { next ->
                                    grid = grid.mapIndexed { r, cells ->
                                        if (r != rowIndex) cells else cells.mapIndexed { c, old -> if (c == columnIndex) next else old }
                                    }
                                },
                                Modifier.size(24.dp),
                            )
                        }
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                JButton("select", onClick = { update { true } })
                JButton("clear", onClick = { update { false } })
                JButton("toggle", onClick = { update { !it } })
            }
            JLabel("checked cells: $checked / ${rows * columns}", fontSize = 11.sp)
            OutputBox("The popup actions apply to the whole boolean matrix; each cell stays directly editable.")
            HintText("A dedicated checkbox grid models JTable's per-cell boolean editors.")
        }
    }
}

// ---------------------------------------------------------------------------
// 11. GhostDragImage
// ---------------------------------------------------------------------------

@Composable
fun GhostDragImageTip() {
    var items by remember { mutableStateOf((1..10).map { "item $it" }) }
    var selected by remember { mutableStateOf(setOf(0, 1)) }
    var compact by remember { mutableStateOf(false) }
    var dragIndex by remember { mutableStateOf<Int?>(null) }
    var dragOffset by remember { mutableStateOf(Offset.Zero) }
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("Drag image and reordering") {
            JCheckBox("Compact drag image mode", compact, { compact = it })
            Box(Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items.chunked(5).forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            row.forEach { item ->
                                val index = items.indexOf(item)
                                Box(
                                    Modifier
                                        .size(58.dp)
                                        .background(if (index in selected) look.colors.selectionBackground else look.colors.controlBackground)
                                        .border(1.dp, look.colors.border)
                                        .clickable { selected = if (index in selected) selected - index else selected + index }
                                        .pointerInput(index, items) {
                                            detectDragGestures(
                                                onDragStart = {
                                                    dragIndex = index
                                                    if (index !in selected) selected = setOf(index)
                                                    dragOffset = Offset.Zero
                                                },
                                                onDrag = { change, drag ->
                                                    change.consume()
                                                    dragOffset += drag
                                                },
                                                onDragEnd = {
                                                    val pitch = 66.dp.toPx()
                                                    val row = (index / 5 + (dragOffset.y / pitch).roundToInt()).coerceIn(0, 1)
                                                    val column = (index % 5 + (dragOffset.x / pitch).roundToInt()).coerceIn(0, 4)
                                                    val target = row * 5 + column
                                                    if (target !in selected) {
                                                        val (moved, remaining) = items.indices.partition { it in selected }
                                                        val insertion = remaining.indexOf(target) + if (target > index) 1 else 0
                                                        val reordered = remaining.toMutableList().apply { addAll(insertion, moved) }
                                                        items = reordered.map(items::get)
                                                        selected = (insertion until insertion + moved.size).toSet()
                                                    }
                                                    dragIndex = null
                                                    dragOffset = Offset.Zero
                                                },
                                                onDragCancel = {
                                                    dragIndex = null
                                                    dragOffset = Offset.Zero
                                                },
                                            )
                                        },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    JLabel(item, fontSize = 10.sp, textAlign = TextAlign.Center)
                                }
                            }
                        }
                    }
                }
                dragIndex?.let { index ->
                    val previews = if (compact) listOf(index) else selected.sorted()
                    previews.forEach { tile ->
                        JPanel(
                            Modifier.offset {
                                val pitch = 66.dp.toPx()
                                IntOffset((tile % 5 * pitch + dragOffset.x).roundToInt(), (tile / 5 * pitch + dragOffset.y).roundToInt())
                            }.size(58.dp).graphicsLayer { alpha = 0.72f },
                            background = look.colors.selectionBackground,
                            border = SwingBorder.Line(look.colors.border),
                        ) {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                JLabel(if (compact && selected.size > 1) "×${selected.size}" else items[tile], fontSize = 10.sp)
                            }
                        }
                    }
                }
            }
            OutputBox("selected=${selected.sorted().joinToString()} · order=${items.joinToString()}")
            HintText("Drag the selected tiles to another grid cell. Compact mode shows their count in one preview.")
        }
    }
}

// ---------------------------------------------------------------------------
// 12. GhostText
// ---------------------------------------------------------------------------

@Composable
fun GhostTextTip() {
    val look = LocalSwingLookAndFeel.current
    var email by remember { mutableStateOf("") }
    var search by remember { mutableStateOf("") }
    var layer by remember { mutableStateOf("") }
    var layerFocused by remember { mutableStateOf(false) }
    ScrollableExample {
        DemoSection("Ghost text placeholders") {
            LabeledRow("E-mail") {
                JTextField(
                    email,
                    { email = it },
                    modifier = Modifier.width(220.dp),
                    placeholder = "Please enter your E-mail address",
                )
            }
            LabeledRow("Search") {
                JTextField(search, { search = it }, modifier = Modifier.width(220.dp), placeholder = "History Search")
            }
            LabeledRow("JLayer") {
                Box(Modifier.width(220.dp)) {
                    JTextField(
                        layer,
                        { layer = it },
                        modifier = Modifier.fillMaxWidth().onFocusChanged { layerFocused = it.isFocused },
                    )
                    if (layer.isEmpty() && !layerFocused) {
                        JLabel(
                            "JLayer version",
                            modifier = Modifier.align(Alignment.CenterStart).padding(start = 6.dp),
                            color = look.colors.disabledForeground,
                        )
                    }
                }
            }
            OutputBox("email=${email.ifEmpty { "(hint shown)" }} · search=${search.ifEmpty { "(hint shown)" }} · layer=${layer.ifEmpty { "(hint shown)" }}")
            HintText("Placeholders are painted in the inactive foreground and disappear as soon as text is entered.")
        }
    }
}

// ---------------------------------------------------------------------------
// 13. GotoLine
// ---------------------------------------------------------------------------

@Composable
fun GotoLineTip() {
    val maxLine = 300
    val text = remember { (1..maxLine).joinToString("\n") { "Line $it: 1234567890" } }
    var target by remember { mutableIntStateOf(100) }
    val scrollState = rememberScrollState()
    val scope = rememberCoroutineScope()
    val lineHeightPx = with(LocalDensity.current) { 17.dp.toPx() }
    ScrollableExample {
        DemoSection("Goto line") {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                JSpinner(target, { target = it }, min = 1, max = maxLine)
                JButton("Goto Line", onClick = {
                    val offset = ((target - 1) * lineHeightPx).roundToInt()
                    scope.launch { scrollState.animateScrollTo(offset.coerceIn(0, scrollState.maxValue)) }
                })
            }
            JScrollPane(
                Modifier.fillMaxWidth().height(220.dp),
                verticalScrollState = scrollState,
            ) {
                JTextArea(text, {}, editable = false, rows = maxLine, modifier = Modifier.fillMaxWidth())
            }
            OutputBox("target line: $target")
            HintText("The scroll state is driven to the selected line's offset inside the document.")
        }
    }
}

// ---------------------------------------------------------------------------
// 14. GradientFadeOutSeparator
// ---------------------------------------------------------------------------

@Composable
private fun FadeSeparator(vertical: Boolean) {
    val colors = LocalSwingLookAndFeel.current.colors
    val modifier = if (vertical) Modifier.width(7.dp).height(150.dp) else Modifier.fillMaxWidth().height(7.dp)
    Canvas(modifier) {
        val brush = Brush.radialGradient(
            colors = listOf(colors.border, colors.panelBackground),
            center = Offset(size.width / 2f, size.height / 2f),
            radius = max(size.width, size.height) * 0.7f,
        )
        val thickness = 1.dp.toPx()
        if (vertical) {
            drawRect(brush, topLeft = Offset.Zero, size = Size(thickness, size.height))
            drawRect(brush, topLeft = Offset(thickness, 0f), size = Size(thickness, size.height))
        } else {
            drawRect(brush, topLeft = Offset.Zero, size = Size(size.width, thickness))
            drawRect(brush, topLeft = Offset(0f, thickness), size = Size(size.width, thickness))
        }
    }
}

@Composable
fun GradientFadeOutSeparatorTip() {
    var vertical by remember { mutableStateOf(false) }
    ScrollableExample {
        DemoSection("Gradient fade-out separator") {
            JCheckBox("Vertical orientation", vertical, { vertical = it })
            if (vertical) {
                Row(Modifier.height(150.dp), verticalAlignment = Alignment.CenterVertically) {
                    JLabel("Default")
                    JPanel(Modifier.width(4.dp).height(140.dp), border = SwingBorder.Line()) {}
                    Spacer(Modifier.width(12.dp))
                    JLabel("Gradient")
                    FadeSeparator(true)
                }
            } else {
                Column {
                    JLabel("Default JSeparator")
                    JPanel(Modifier.fillMaxWidth().height(2.dp), background = LocalSwingLookAndFeel.current.colors.border) {}
                    Spacer(Modifier.height(10.dp))
                    JLabel("GradientFadeOutSeparator")
                    FadeSeparator(false)
                }
            }
            HintText("A radial brush fades the two separator lines into the panel background.")
        }
    }
}

// ---------------------------------------------------------------------------
// 15. GridScrollAnimation
// ---------------------------------------------------------------------------

@Composable
fun GridScrollAnimationTip() {
    val horizontal = rememberScrollState()
    val vertical = rememberScrollState()
    val scope = rememberCoroutineScope()
    val look = LocalSwingLookAndFeel.current
    fun scrollBy(x: Int, y: Int) {
        scope.launch {
            horizontal.animateScrollTo((horizontal.value + x).coerceIn(0, horizontal.maxValue), tween(420, easing = FastOutSlowInEasing))
            vertical.animateScrollTo((vertical.value + y).coerceIn(0, vertical.maxValue), tween(420, easing = FastOutSlowInEasing))
        }
    }
    ScrollableExample {
        DemoSection("Animated grid scrolling") {
            JScrollPane(
                Modifier.fillMaxWidth().height(200.dp),
                horizontalScrollBarPolicy = SwingScrollBarPolicy.Always,
                verticalScrollBarPolicy = SwingScrollBarPolicy.Always,
                horizontalScrollState = horizontal,
                verticalScrollState = vertical,
            ) {
                Column(Modifier.width(640.dp).height(360.dp)) {
                    repeat(3) { row ->
                        Row(Modifier.height(120.dp)) {
                            repeat(4) { column ->
                                val index = row * 4 + column
                                Box(
                                    Modifier
                                        .width(160.dp)
                                        .height(120.dp)
                                        .background(if (index % 2 == 0) look.colors.controlBackground else look.colors.fieldBackground)
                                        .border(1.dp, look.colors.border),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    JLabel(if (index % 2 == 0) "button$index" else "tree $index")
                                }
                            }
                        }
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                JButton("left", onClick = { scrollBy(-horizontal.viewportSize, 0) })
                JButton("right", onClick = { scrollBy(horizontal.viewportSize, 0) })
                JButton("top", onClick = { scrollBy(0, -vertical.viewportSize) })
                JButton("bottom", onClick = { scrollBy(0, vertical.viewportSize) })
            }
            OutputBox("x=${horizontal.value} / ${horizontal.maxValue} · y=${vertical.value} / ${vertical.maxValue}")
            HintText("Each button animates one viewport-width or viewport-height step with an ease-in-out curve.")
        }
    }
}

// ---------------------------------------------------------------------------
// 16. GroupableTableHeader
// ---------------------------------------------------------------------------

@Composable
private fun GroupHeaderCell(text: String, width: Int) {
    val colors = LocalSwingLookAndFeel.current.colors
    Box(
        Modifier.width(width.dp).height(24.dp)
            .background(colors.tableHeaderBackground)
            .border(1.dp, colors.tableHeaderBorder),
        contentAlignment = Alignment.Center,
    ) {
        JLabel(text, fontSize = 11.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
    }
}

@Composable
fun GroupableTableHeaderTip() {
    val columns = listOf(
        JTableColumn("SNo.", width = 44.dp),
        JTableColumn("1", width = 56.dp),
        JTableColumn("2", width = 56.dp),
        JTableColumn("Native", width = 60.dp),
        JTableColumn("2", width = 52.dp),
        JTableColumn("3", width = 52.dp),
    )
    val rows = listOf(
        listOf("119", "foo", "bar", "ja", "ko", "zh"),
        listOf("911", "bar", "foo", "en", "fr", "pt"),
    )
    ScrollableExample {
        DemoSection("Grouped table header") {
            Column {
                Row {
                    Spacer(Modifier.width(44.dp))
                    GroupHeaderCell("Name", 112)
                    GroupHeaderCell("Language", 164)
                }
                Row {
                    Spacer(Modifier.width(216.dp))
                    GroupHeaderCell("Others", 104)
                }
                Row(Modifier.fillMaxWidth().height(20.dp).background(LocalSwingLookAndFeel.current.colors.tableHeaderBackground)) {
                    columns.forEach { column ->
                        Box(Modifier.width(column.width ?: 0.dp).fillMaxHeight(), contentAlignment = Alignment.Center) {
                            JLabel(column.title, fontSize = 10.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                        }
                    }
                }
                JTable(columns, rows, selectedRow = null, onSelectedRowChange = {}, showHeader = false, modifier = Modifier.fillMaxWidth())
            }
            HintText("Group headers span their child columns while the body keeps the ordinary column layout.")
        }
    }
}

// ---------------------------------------------------------------------------
// 17. HTMLAttributeID
// ---------------------------------------------------------------------------

@Composable
fun HTMLAttributeIDTip() {
    var id by remember { mutableStateOf("3") }
    var highlight by remember { mutableStateOf(false) }
    var log by remember { mutableStateOf("Look up an element by its id attribute.") }
    val source = "<html>12<span id='2'>345678</span>90<p>1<a href='..'>23</a>45" +
        "<span class='insert' id='0'>6</span>7<span id='1'>8</span>90" +
        "<div class='fff' id='3'>123</div>4567890</p>"
    val elements = remember(source) {
        Regex("""<([a-z]+)\s[^<>]*?\bid='([^']*)'[^<>]*>([^<]*)""")
            .findAll(source).associateBy { it.groupValues[2] }
    }
    val element = elements[id]
    val content = element?.groupValues?.get(3).orEmpty()
    val end = (element?.range?.last ?: -1) + 1
    val start = end - content.length
    val markedSource = if (highlight && element != null) {
        source.replaceRange(start, end, "<font color='red'>$content</font>")
    } else source
    ScrollableExample {
        DemoSection("HTML element ids") {
            JTextField(id, { id = it }, Modifier.width(80.dp), placeholder = "id")
            JEditorPane(markedSource, contentType = JEditorContentType.Html, modifier = Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                JButton("Element#getElement(id)", onClick = {
                    log = if (element != null) {
                        "found: <${element.groupValues[1]}> id=$id · text=$content · offsets=$start..<$end"
                    } else {
                        "element id=$id not found"
                    }
                })
                JButton(if (highlight) "Clear highlight" else "Highlight Element[@id]", onClick = { highlight = !highlight })
                JButton("ParserDelegator", onClick = {
                    log = "parser ids: ${elements.keys.joinToString()}"
                })
            }
            OutputBox(log)
            HintText("The HTML subset renders the document; highlighting wraps the matched element content in red text.")
        }
    }
}

// ---------------------------------------------------------------------------
// 18. HTMLEditorKit
// ---------------------------------------------------------------------------

@Composable
fun HTMLEditorKitTip() {
    var text by remember { mutableStateOf("Swing HTML text\nEdit this text, then switch tabs.") }
    var color by remember { mutableStateOf<Color?>(null) }
    var tab by remember { mutableIntStateOf(0) }
    val annotated = remember(text, color) {
        val tint = color
        if (tint == null) {
            AnnotatedString(text)
        } else {
            buildAnnotatedString { withStyle(SpanStyle(color = tint)) { append(text) } }
        }
    }
    ScrollableExample {
        DemoSection("HTML editor kit and text pane") {
            JTabbedPane(
                tabs = listOf(
                    JTab("JTextPane") {
                        JScrollPane(Modifier.fillMaxSize()) {
                            JTextPane(
                                text = annotated,
                                editable = true,
                                onTextChange = { text = it.text; color = null },
                                modifier = Modifier.fillMaxWidth(),
                            )
                        }
                    },
                    JTab("JTextArea") {
                        JScrollPane(Modifier.fillMaxSize()) {
                            JTextArea(
                                value = text,
                                onValueChange = { text = it },
                                modifier = Modifier.fillMaxWidth(),
                                rows = 5,
                            )
                        }
                    },
                ),
                selectedIndex = tab,
                onSelectedIndexChange = { tab = it },
                modifier = Modifier.fillMaxWidth().height(180.dp),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                JButton("Red", onClick = { color = Color(0xFFCC0000) })
                JButton("Green", onClick = { color = Color(0xFF008000) })
                JButton("Blue", onClick = { color = Color(0xFF0000CC) })
                JButton("Reset", onClick = { color = null })
            }
            OutputBox("tab=${if (tab == 0) "JTextPane" else "JTextArea"} · color=${color?.toString() ?: "default"}")
            HintText("The styled pane colours the whole document; the raw text area mirrors the same content.")
        }
    }
}

// ---------------------------------------------------------------------------
// 19. HTMLImgBaseline
// ---------------------------------------------------------------------------

@Composable
private fun MiniIconImage() {
    val look = LocalSwingLookAndFeel.current
    Canvas(Modifier.size(22.dp)) {
        for (i in 0 until 4) {
            drawCircle(
                color = if (i % 2 == 0) look.colors.accent else look.colors.success,
                radius = size.minDimension * (0.18f + i * 0.06f),
                center = Offset(size.width * (0.3f + i * 0.14f), size.height * (0.6f - i * 0.08f)),
            )
        }
        drawRect(look.colors.border, style = Stroke(1.dp.toPx()))
    }
}

@Composable
fun HTMLImgBaselineTip() {
    val colors = LocalSwingLookAndFeel.current.colors
    val style = TextStyle(fontSize = 15.sp, color = colors.foreground)
    ScrollableExample {
        DemoSection("Inline image baseline") {
            JLabel("Default alignment")
            JPanel(Modifier.fillMaxWidth(), background = colors.fieldBackground) {
                Row(Modifier.padding(8.dp), verticalAlignment = Alignment.Bottom) {
                    BasicText("Hello ", style = style)
                    MiniIconImage()
                    BasicText("!!!", style = style)
                }
            }
            JLabel("align: middle")
            JPanel(Modifier.fillMaxWidth(), background = colors.fieldBackground) {
                Row(Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    BasicText("Hello ", style = style)
                    MiniIconImage()
                    BasicText("!!!", style = style)
                }
            }
            HintText("Inline images can sit on the text baseline or be vertically centred with the line.")
        }
    }
}

// ---------------------------------------------------------------------------
// 20. HandDragScrollableTable
// ---------------------------------------------------------------------------

@Composable
fun HandDragScrollableTableTip() {
    val rows = remember {
        (0 until 100).map { index -> listOf("Java Swing", "$index", "${index % 2 == 0}") }
    }
    val vertical = rememberScrollState()
    val horizontal = rememberScrollState()
    ScrollableExample {
        DemoSection("Drag-scrollable table") {
            JScrollPane(
                Modifier
                    .fillMaxWidth()
                    .height(230.dp)
                    .pointerInput(Unit) {
                        detectDragGestures { change, drag ->
                            change.consume()
                            vertical.dispatchRawDelta(-drag.y)
                            horizontal.dispatchRawDelta(-drag.x)
                        }
                    },
                verticalScrollBarPolicy = SwingScrollBarPolicy.Never,
                horizontalScrollBarPolicy = SwingScrollBarPolicy.Always,
                verticalScrollState = vertical,
                horizontalScrollState = horizontal,
            ) {
                JTable(group10Columns, rows, selectedRow = null, onSelectedRowChange = {}, modifier = Modifier.width(340.dp))
            }
            OutputBox("drag the table to pan · y=${vertical.value} · x=${horizontal.value}")
            HintText("A drag gesture feeds raw deltas to the scroll states, so the table follows the pointer.")
        }
    }
}

// ---------------------------------------------------------------------------
// 21. HandScroll
// ---------------------------------------------------------------------------

@Composable
fun HandScrollTip() {
    var bounded by remember { mutableStateOf(true) }
    var freeOffset by remember { mutableStateOf(Offset.Zero) }
    val vertical = rememberScrollState()
    val horizontal = rememberScrollState()
    val look = LocalSwingLookAndFeel.current
    val scope = rememberCoroutineScope()
    ScrollableExample {
        DemoSection("Hand drag scrolling") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                JRadioButton("scrollRectToVisible", bounded, { bounded = true; freeOffset = Offset.Zero })
                JRadioButton("setViewPosition", !bounded, { bounded = false })
            }
            JScrollPane(
                Modifier.fillMaxWidth().height(240.dp),
                horizontalScrollBarPolicy = SwingScrollBarPolicy.Always,
                verticalScrollBarPolicy = SwingScrollBarPolicy.Never,
                horizontalScrollState = horizontal,
                verticalScrollState = vertical,
            ) {
                Box(
                    Modifier
                        .width(900.dp)
                        .height(700.dp)
                        .offset { IntOffset(freeOffset.x.roundToInt(), freeOffset.y.roundToInt()) }
                        .pointerInput(bounded) {
                            detectDragGestures { change, drag ->
                                change.consume()
                                horizontal.dispatchRawDelta(-drag.x)
                                vertical.dispatchRawDelta(-drag.y)
                                if (!bounded) {
                                    freeOffset = Offset(
                                        (freeOffset.x - drag.x).coerceIn(-100f, 100f),
                                        (freeOffset.y - drag.y).coerceIn(-100f, 100f),
                                    )
                                }
                            }
                        },
                ) {
                    Canvas(Modifier.fillMaxSize()) {
                        drawRect(
                            Brush.linearGradient(
                                listOf(look.colors.accent, look.colors.success, look.colors.warning),
                                start = Offset.Zero,
                                end = Offset(size.width, size.height),
                            ),
                        )
                        for (row in 0 until 14) {
                            for (column in 0 until 18) {
                                drawCircle(
                                    color = if ((row + column) % 2 == 0) Color.White.copy(alpha = 0.35f) else Color.Black.copy(alpha = 0.2f),
                                    radius = 18f,
                                    center = Offset(30f + column * 50f, 30f + row * 50f),
                                )
                            }
                        }
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                JButton("Reset", onClick = {
                    scope.launch {
                        horizontal.scrollTo(0)
                        vertical.scrollTo(0)
                    }
                    freeOffset = Offset.Zero
                })
                JLabel(if (bounded) "bounded mode" else "free overscroll (${freeOffset.x.roundToInt()}, ${freeOffset.y.roundToInt()})", fontSize = 11.sp)
            }
            OutputBox("Drag the generated picture. Free mode allows the view to move beyond its edges.")
            HintText("Bounded mode keeps the viewport clamped; free mode adds a small extra translation.")
        }
    }
}

// ---------------------------------------------------------------------------
// 22. HeaderColumnBackground
// ---------------------------------------------------------------------------

@Composable
fun HeaderColumnBackgroundTip() {
    var year by remember { mutableIntStateOf(2026) }
    var month by remember { mutableIntStateOf(6) }
    val colors = LocalSwingLookAndFeel.current.colors
    val weekdays = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
    val days = monthDays(year, month)
    val start = firstWeekday(year, month)
    fun step(delta: Int) {
        val next = month + delta
        when {
            next < 1 -> {
                month = 12
                year -= 1
            }

            next > 12 -> {
                month = 1
                year += 1
            }

            else -> month = next
        }
    }
    ScrollableExample {
        DemoSection("Calendar header backgrounds") {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                JButton("<", onClick = { step(-1) })
                JLabel("$year / $month", fontSize = 15.sp, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
                JButton(">", onClick = { step(1) })
            }
            Row(Modifier.fillMaxWidth()) {
                weekdays.forEachIndexed { index, label ->
                    val background = when (index) {
                        0 -> colors.error
                        6 -> colors.accent
                        else -> colors.tableHeaderBackground
                    }
                    Box(
                        Modifier.weight(1f).height(26.dp).background(background).border(1.dp, colors.tableGrid),
                        contentAlignment = Alignment.Center,
                    ) {
                        JLabel(label, color = if (index == 0 || index == 6) Color.White else colors.tableHeaderForeground, fontSize = 10.sp)
                    }
                }
            }
            Column(Modifier.fillMaxWidth().border(1.dp, colors.tableGrid)) {
                repeat(6) { week ->
                    Row(Modifier.fillMaxWidth()) {
                        repeat(7) { weekday ->
                            val day = week * 7 + weekday - start + 1
                            val inMonth = day in 1..days
                            Box(
                                Modifier.weight(1f).height(28.dp).border(1.dp, colors.tableGrid),
                                contentAlignment = Alignment.Center,
                            ) {
                                if (inMonth) {
                                    JLabel(
                                        "$day",
                                        color = when {
                                            weekday == 0 -> colors.error
                                            weekday == 6 -> colors.accent
                                            else -> colors.foreground
                                        },
                                        fontSize = 11.sp,
                                    )
                                }
                            }
                        }
                    }
                }
            }
            HintText("Sunday and Saturday header cells keep a coloured background on every month view.")
        }
    }
}

// ---------------------------------------------------------------------------
// 23. HeaderFont
// ---------------------------------------------------------------------------

@Composable
fun HeaderFontTip() {
    var fontSize by remember { mutableIntStateOf(20) }
    val colors = LocalSwingLookAndFeel.current.colors
    val columns = listOf(
        JTableColumn("String", width = 110.dp),
        JTableColumn("Integer", width = 90.dp),
        JTableColumn("Boolean", width = 90.dp),
    )
    ScrollableExample {
        DemoSection("Header font") {
            LabeledRow("Header font size") {
                JSlider(fontSize, { fontSize = it }, min = 10, max = 32, modifier = Modifier.width(200.dp))
                JLabel("${fontSize}pt", fontSize = 11.sp)
            }
            Row(Modifier.fillMaxWidth()) {
                columns.forEach { column ->
                    Box(
                        Modifier.width(column.width ?: 0.dp).height(38.dp)
                            .background(colors.tableHeaderBackground)
                            .border(1.dp, colors.tableHeaderBorder),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        JLabel(column.title, fontSize = fontSize.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 5.dp))
                    }
                }
            }
            JTable(columns, group10Rows, showHeader = false, selectedRow = null, onSelectedRowChange = {}, modifier = Modifier.fillMaxWidth())
            HintText("Only the header row uses the chosen font size; body rows keep the look-and-feel default.")
        }
    }
}

// ---------------------------------------------------------------------------
// 24. HeaderFooterComboPopup
// ---------------------------------------------------------------------------

@Composable
fun HeaderFooterComboPopupTip() {
    val items = listOf("aaa", "bbb", "ccc", "ddd", "eee", "fff", "ggg")
    var selected by remember { mutableIntStateOf(0) }
    var open by remember { mutableStateOf(false) }
    var log by remember { mutableStateOf("Open the history combo box.") }
    val colors = LocalSwingLookAndFeel.current.colors
    ScrollableExample {
        DemoSection("Combo popup header and footer") {
            JPanel(Modifier.fillMaxWidth()) {
                Column {
                    Box(
                        Modifier.fillMaxWidth().height(26.dp).clickable { open = !open },
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        Row(Modifier.fillMaxWidth().padding(horizontal = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                            JLabel(items[selected], modifier = Modifier.weight(1f))
                            JLabel("▾", fontSize = 11.sp, color = colors.disabledForeground)
                        }
                    }
                    if (open) {
                        JPanel(Modifier.fillMaxWidth(), border = SwingBorder.Line(colors.border)) {
                            Column(Modifier.fillMaxWidth().background(colors.popupBackground)) {
                                JLabel(
                                    "History",
                                    modifier = Modifier.fillMaxWidth().padding(vertical = 5.dp),
                                    textAlign = TextAlign.Center,
                                    fontSize = 11.sp,
                                )
                                items.forEachIndexed { index, item ->
                                    Box(
                                        Modifier.fillMaxWidth().height(22.dp)
                                            .background(if (index == selected) colors.selectionBackground else Color.Transparent)
                                            .clickable {
                                                selected = index
                                                open = false
                                                log = "selected: $item"
                                            },
                                        contentAlignment = Alignment.CenterStart,
                                    ) {
                                        JLabel(item, modifier = Modifier.padding(horizontal = 6.dp), fontSize = 11.sp)
                                    }
                                }
                                JPanel(Modifier.fillMaxWidth().height(1.dp), background = colors.border) {}
                                Box(
                                    Modifier.fillMaxWidth().height(24.dp).clickable {
                                        open = false
                                        log = "Show All Bookmarks"
                                    },
                                    contentAlignment = Alignment.CenterStart,
                                ) {
                                    JLabel("Show All Bookmarks", modifier = Modifier.padding(horizontal = 6.dp), fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
            }
            OutputBox(log)
            HintText("The custom popup adds a 'History' header and a bookmark footer around the item list.")
        }
    }
}

// ---------------------------------------------------------------------------
// 25. HeaderRatio
// ---------------------------------------------------------------------------

@Composable
fun HeaderRatioTip() {
    var text by remember { mutableStateOf("5 : 3 : 2") }
    var auto by remember { mutableStateOf(true) }
    var applied by remember { mutableStateOf("5 : 3 : 2") }
    var status by remember { mutableStateOf("valid ratio") }
    fun ratios(value: String): List<Int> {
        val parts = value.split(":").map { it.trim() }.filter { it.isNotEmpty() }
        val parsed = parts.mapNotNull { it.toIntOrNull() }
        return if (parsed.size == 3 && parsed.all { it > 0 }) parsed else emptyList()
    }
    val effectiveText = if (auto) text else applied
    val parsed = ratios(effectiveText)
    val widths = if (parsed.isEmpty()) listOf(100, 100, 100) else parsed.map { it * 30 }
    val columns = listOf(
        JTableColumn("String", width = widths[0].dp),
        JTableColumn("Integer", width = widths[1].dp),
        JTableColumn("Boolean", width = widths[2].dp),
    )
    ScrollableExample {
        DemoSection("Header column width ratio") {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                JLabel("Ratio:")
                JTextField(text, { text = it; status = if (ratios(it).isEmpty()) "invalid ratio" else "valid ratio" }, Modifier.width(130.dp))
                JButton("revalidate", onClick = {
                    applied = text
                    auto = false
                    status = if (ratios(text).isEmpty()) "invalid ratio" else "applied $text"
                })
            }
            JCheckBox("ComponentListener#componentResized(...)", auto, { auto = it })
            JTable(columns, group10Rows, selectedRow = null, onSelectedRowChange = {}, modifier = Modifier.fillMaxWidth())
            OutputBox("$status · widths=${widths.joinToString()}dp")
            HintText("Column widths follow the integer ratios; revalidate applies the field even when auto is off.")
        }
    }
}

// ---------------------------------------------------------------------------
// 26. HeaderTooltips
// ---------------------------------------------------------------------------

@Composable
fun HeaderTooltipsTip() {
    val colors = LocalSwingLookAndFeel.current.colors
    val columns = listOf(
        JTableColumn("String", width = 110.dp),
        JTableColumn("Integer", width = 90.dp),
        JTableColumn("Boolean", width = 90.dp),
    )
    ScrollableExample {
        DemoSection("Header column tooltips") {
            Row(Modifier.fillMaxWidth()) {
                columns.forEach { column ->
                    val width = (column.width ?: 90.dp).value.roundToInt()
                    Box(
                        Modifier.width(column.width ?: 90.dp).height(24.dp)
                            .background(colors.tableHeaderBackground)
                            .border(1.dp, colors.tableHeaderBorder),
                        contentAlignment = Alignment.Center,
                    ) {
                        JLabel(
                            column.title,
                            fontSize = 11.sp,
                            textAlign = TextAlign.Center,
                            toolTipText = "${column.title} (width=${width}px)",
                        )
                    }
                }
            }
            JTable(columns, group10Rows, showHeader = false, selectedRow = null, onSelectedRowChange = {}, modifier = Modifier.fillMaxWidth())
            HintText("Hover each header cell to see its title and the pixel width reported by the column model.")
        }
    }
}

// ---------------------------------------------------------------------------
// 27. HexFormatterSpinner
// ---------------------------------------------------------------------------

@Composable
fun HexFormatterSpinnerTip() {
    var hex by remember { mutableStateOf("0051DE") }
    var styleMode by remember { mutableIntStateOf(0) }
    var log by remember { mutableStateOf("Enter a hexadecimal Unicode code point.") }
    val code = hex.toIntOrNull(16)
    val valid = code != null && code >= 0 && code <= 0x10FFFF
    fun setCode(next: Int) {
        val clamped = next.coerceIn(0, 0x10FFFF)
        hex = clamped.toString(16).uppercase().padStart(6, '0')
        log = "U+${hex} · decimal $clamped"
    }
    val glyph = if (valid) codePointText(code!!) else "?"
    ScrollableExample {
        DemoSection("Hex formatter spinner") {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                JTextField(
                    hex,
                    { value ->
                        hex = value.uppercase().filter { it.isDigit() || it in 'A'..'F' }.take(6)
                        val parsedHex = hex.toIntOrNull(16)
                        log = if (parsedHex != null && parsedHex in 0..0x10FFFF) "U+${hex}" else "invalid code point"
                    },
                    Modifier.width(110.dp),
                    placeholder = "0051DE",
                )
                JButton("−1", onClick = { if (valid) setCode(code!! - 1) })
                JButton("+1", onClick = { if (valid) setCode(code!! + 1) })
            }
            val colors = LocalSwingLookAndFeel.current.colors
            Box(
                Modifier.fillMaxWidth().height(180.dp).background(colors.fieldBackground).border(1.dp, colors.border),
                contentAlignment = Alignment.Center,
            ) {
                if (valid) {
                    when (styleMode) {
                        1 -> BasicText(glyph, style = TextStyle(fontSize = 96.sp, fontFamily = FontFamily.Serif, color = Color(0xFF008B8B)))
                        2 -> BasicText(glyph, style = TextStyle(fontSize = 96.sp, fontFamily = FontFamily.SansSerif, color = Color(0xFFB000B0)))
                        else -> Box(Modifier.size(150.dp), contentAlignment = Alignment.Center) {
                            BasicText(glyph, style = TextStyle(fontSize = 96.sp, fontFamily = FontFamily.Serif, color = Color(0x5500CED1)))
                            BasicText(
                                glyph,
                                style = TextStyle(fontSize = 96.sp, fontFamily = FontFamily.SansSerif, color = Color(0x55B000B0)),
                                modifier = Modifier.offset(x = 2.dp),
                            )
                        }
                    }
                } else {
                    JLabel("invalid code point", color = colors.error)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                JRadioButton("IPAex Mincho", styleMode == 1, { styleMode = 1 })
                JRadioButton("IPAmj Mincho", styleMode == 2, { styleMode = 2 })
                JRadioButton("Both", styleMode == 0, { styleMode = 0 })
            }
            OutputBox(log)
            HintText("The field formats hexadecimal input while +/- updates the code point and its glyph.")
        }
    }
}

// ---------------------------------------------------------------------------
// 28. HexagonalMosaicFilter
// ---------------------------------------------------------------------------

@Composable
fun HexagonalMosaicFilterTip() {
    var radius by remember { mutableIntStateOf(16) }
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("Hexagonal mosaic filter") {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Column(Modifier.weight(1f)) {
                    JLabel("Before", fontSize = 11.sp)
                    Canvas(Modifier.fillMaxWidth().height(180.dp)) {
                        drawRect(Brush.linearGradient(listOf(Color(0xFF2E7D32), Color(0xFF1565C0), Color(0xFFEF6C00)), start = Offset.Zero, end = Offset(size.width, size.height)))
                        for (i in 0 until 12) {
                            drawCircle(
                                Color.White.copy(alpha = 0.18f),
                                radius = size.minDimension * (0.08f + i * 0.02f),
                                center = Offset(size.width * (i % 4 + 0.5f) / 4f, size.height * (i / 4 + 0.5f) / 3f),
                            )
                        }
                    }
                }
                Column(Modifier.weight(1f)) {
                    JLabel("After (radius $radius)", fontSize = 11.sp)
                    Canvas(Modifier.fillMaxWidth().height(180.dp)) {
                        val r = radius.toFloat()
                        val columnPitch = r * 1.5f
                        val rowPitch = r * sqrt(3f)
                        var column = -1
                        var x = 0f
                        while (x < size.width + r) {
                            var row = 0
                            var y = if (column % 2 == 0) 0f else rowPitch / 2f
                            while (y < size.height + r) {
                                val nx = (x / size.width).coerceIn(0f, 1f)
                                val ny = (y / size.height).coerceIn(0f, 1f)
                                drawPath(hexPath(x, y, r + 0.8f), mosaicColor(nx, ny))
                                row++
                                y = row * rowPitch + if (column % 2 == 0) 0f else rowPitch / 2f
                            }
                            column++
                            x = column * columnPitch + r
                        }
                    }
                }
            }
            LabeledRow("Radius") {
                JSlider(radius, { radius = it }, min = 2, max = 40, modifier = Modifier.width(210.dp))
                JLabel("$radius", fontSize = 11.sp)
            }
            OutputBox("Each hexagon samples the generated image; larger radii produce bigger cells.")
            HintText("Flat-top hexagons tile the right-hand preview with no seams.")
        }
        JLabel("Look: ${look.name}", color = look.colors.disabledForeground, fontSize = 11.sp)
    }
}

// ---------------------------------------------------------------------------
// 29. HideActionText
// ---------------------------------------------------------------------------

@Composable
fun HideActionTextTip() {
    var hideText by remember { mutableStateOf(false) }
    var mode by remember { mutableIntStateOf(0) }
    var log by remember { mutableStateOf("Choose how the action, text and icon combine.") }
    val icon = remember { TipColorIcon(Color(0xFF2E7D32)) }
    ScrollableExample {
        DemoSection("Hide action text") {
            JCheckBox("setHideActionText", hideText, { hideText = it })
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                JRadioButton("setAction", mode == 0, { mode = 0 })
                JRadioButton("null", mode == 1, { mode = 1 })
                JRadioButton("setText", mode == 2, { mode = 2 })
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                JButton(
                    text = {
                        Icon(painter = icon, modifier = Modifier.size(16.dp))
                        if (mode != 1 && !hideText) {
                            JLabel("Paste")
                        }
                    },
                    onClick = {
                        log = when {
                            mode == 1 -> "null action: no command to execute"
                            hideText -> "icon-only action fired"
                            else -> "Paste action fired"
                        }
                    },
                    enabled = mode != 1,
                )
                JLabel(
                    when (mode) {
                        0 -> "action text: Paste"
                        1 -> "no action installed"
                        else -> "setText: Paste"
                    },
                    fontSize = 11.sp,
                )
            }
            OutputBox(log)
            HintText("setHideActionText drops the action's label while keeping its icon and command.")
        }
    }
}

// ---------------------------------------------------------------------------
// 30. HideComboArrowButton
// ---------------------------------------------------------------------------

@Composable
fun HideComboArrowButtonTip() {
    val items = listOf("JComboBox 11111:", "JComboBox 222:", "JComboBox 33:")
    var selected by remember { mutableIntStateOf(0) }
    var showArrow by remember { mutableStateOf(true) }
    var open by remember { mutableStateOf(false) }
    var log by remember { mutableStateOf("Toggle the arrow button visibility.") }
    val colors = LocalSwingLookAndFeel.current.colors
    ScrollableExample {
        DemoSection("Arrow-less combo box") {
            JCheckBox("show arrow button", showArrow, { showArrow = it; open = false })
            if (showArrow) {
                JComboBox(items, selected, { selected = it; log = "selected ${items[it]}" }, Modifier.width(200.dp))
            } else {
                Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                    JLabel(items[selected], modifier = Modifier.weight(1f), fontSize = 11.sp)
                    JButton("choose", onClick = { open = !open })
                }
                if (open) {
                    JPanel(Modifier.fillMaxWidth(), border = SwingBorder.Line(colors.border)) {
                        Column(Modifier.fillMaxWidth().background(colors.popupBackground)) {
                            items.forEachIndexed { index, item ->
                                Box(
                                    Modifier.fillMaxWidth().height(22.dp)
                                        .background(if (index == selected) colors.selectionBackground else Color.Transparent)
                                        .clickable {
                                            selected = index
                                            open = false
                                            log = "selected ${items[index]}"
                                        },
                                    contentAlignment = Alignment.CenterStart,
                                ) {
                                    JLabel(item, modifier = Modifier.padding(horizontal = 6.dp), fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
            }
            OutputBox(log)
            HintText("Without the arrow, the selection is opened by a separate choose button.")
        }
    }
}

// ---------------------------------------------------------------------------
// 31. HideTaskbarButton
// ---------------------------------------------------------------------------

@Composable
fun HideTaskbarButtonTip() {
    var hideWhenMinimized by remember { mutableStateOf(true) }
    var minimized by remember { mutableStateOf(false) }
    var running by remember { mutableStateOf(true) }
    var log by remember { mutableStateOf("Icon stays in the notification area while minimized.") }
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("Minimize to the system tray") {
            JCheckBox("Hide the taskbar button when minimized", hideWhenMinimized, { hideWhenMinimized = it })
            if (running) {
                if (!minimized) {
                    JFrame(
                        title = "Tray demo",
                        decorated = true,
                        modifier = Modifier.fillMaxWidth().height(140.dp),
                    ) {
                        Column(Modifier.fillMaxSize().padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            JLabel("The window is running.")
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                JButton("Minimize", onClick = {
                                    minimized = true
                                    log = if (hideWhenMinimized) "window hidden · tray icon visible" else "window iconified"
                                })
                                JButton("Exit", onClick = {
                                    running = false
                                    log = "application disposed"
                                })
                            }
                        }
                    }
                } else {
                    JPanel(Modifier.fillMaxWidth().height(120.dp), border = SwingBorder.Titled("Notification area")) {
                        Row(Modifier.fillMaxSize().padding(10.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                            Box(
                                Modifier.size(38.dp).background(look.colors.controlBackground).border(1.dp, look.colors.border).clickable {
                                    minimized = false
                                    log = "restored from tray"
                                },
                                contentAlignment = Alignment.Center,
                            ) { StarGlyph(look.colors.warning, 24) }
                            Column {
                                JLabel("Tray icon (click to restore)", fontSize = 11.sp)
                                JButton("Exit", onClick = {
                                    running = false
                                    log = "application disposed from tray"
                                })
                            }
                        }
                    }
                }
            } else {
                JButton("Relaunch", onClick = {
                    running = true
                    minimized = false
                    log = "application relaunched"
                })
            }
            OutputBox(log)
            HintText("Minimizing hides the window and leaves a generated tray icon that restores it.")
        }
    }
}

// ---------------------------------------------------------------------------
// 32. HierarchicalTable
// ---------------------------------------------------------------------------

@Composable
fun HierarchicalTableTip() {
    val rows = remember {
        listOf(
            HierarchyRow(
                "Shipments (k units)", 0,
                listOf("962", "67.7%", "2023", "76.9%"),
                listOf(
                    HierarchyRow("Desktop PC", 1, listOf("81", "60.4%", "204", "65.5%"), listOf(
                        HierarchyRow("All-in-one", 2, listOf("8", "57.9%", "36", "87.3%")),
                        HierarchyRow("Standalone", 2, listOf("73", "60.7%", "169", "62.3%")),
                    )),
                    HierarchyRow("Notebook PC", 1, listOf("881", "68.4%", "1819", "78.5%")),
                ),
            ),
            HierarchyRow(
                "Shipment value (100M yen)", 0,
                listOf("1203", "92.1%", "2672", "95.3%"),
                listOf(
                    HierarchyRow("Desktop PC", 1, listOf("138", "83.9%", "331", "80.3%")),
                    HierarchyRow("Notebook PC", 1, listOf("1065", "93.2%", "2341", "97.8%")),
                ),
            ),
        )
    }
    var expanded by remember { mutableStateOf(setOf("Shipments (k units)", "Desktop PC", "Shipment value (100M yen)")) }
    val colors = LocalSwingLookAndFeel.current.colors
    val visible = buildList {
        fun visit(row: HierarchyRow) {
            add(row)
            if (row.title in expanded) row.children.forEach { visit(it) }
        }
        rows.forEach { visit(it) }
    }
    ScrollableExample {
        DemoSection("Hierarchical table") {
            Row(Modifier.fillMaxWidth().height(22.dp).background(colors.tableHeaderBackground)) {
                Box(Modifier.width(170.dp).fillMaxHeight(), contentAlignment = Alignment.CenterStart) { JLabel("", fontSize = 10.sp) }
                listOf("Result", "YoY", "Result", "YoY").forEach { label ->
                    Box(Modifier.width(56.dp).fillMaxHeight(), contentAlignment = Alignment.Center) {
                        JLabel(label, fontSize = 10.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                    }
                }
            }
            Column(Modifier.fillMaxWidth().border(1.dp, colors.tableGrid)) {
                visible.forEach { row ->
                    Row(Modifier.fillMaxWidth().height(26.dp).border(1.dp, colors.tableGrid), verticalAlignment = Alignment.CenterVertically) {
                        Row(Modifier.width(170.dp).fillMaxHeight().padding(start = (row.depth * 14).dp), verticalAlignment = Alignment.CenterVertically) {
                            if (row.children.isNotEmpty()) {
                                Box(
                                    Modifier.size(16.dp).clickable {
                                        expanded = if (row.title in expanded) expanded - row.title else expanded + row.title
                                    },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    JLabel(if (row.title in expanded) "▾" else "▸", fontSize = 10.sp)
                                }
                            } else {
                                Spacer(Modifier.width(16.dp))
                            }
                            JLabel(row.title, fontSize = 10.sp, maxLines = 1)
                        }
                        row.values.forEach { value ->
                            Box(Modifier.width(56.dp).fillMaxHeight(), contentAlignment = Alignment.CenterEnd) {
                                JLabel(value, fontSize = 10.sp, textAlign = TextAlign.End, modifier = Modifier.padding(end = 4.dp))
                            }
                        }
                    }
                }
            }
            OutputBox("visible rows: ${visible.size} · expanded: ${expanded.size}")
            HintText("Click a disclosure arrow to expand or collapse the numeric hierarchy.")
        }
    }
}

// ---------------------------------------------------------------------------
// 33. HighlightSearch
// ---------------------------------------------------------------------------

private const val GROUP10_SEARCH_TEXT = "Trail: Creating a GUI with JFC/Swing\n" +
    "https://docs.oracle.com/javase/tutorial/uiswing/learn/index.html\n" +
    "Lesson: Learning Swing by Example\n" +
    "This lesson explains the concepts you need to\n" +
    " use Swing components in building a user interface.\n" +
    " First we examine the simplest Swing application you can write.\n" +
    " Then we present several progressively complicated examples of creating\n" +
    " user interfaces using components in the javax.swing package.\n" +
    " We cover several Swing components, such as buttons, labels, and text areas.\n" +
    " The handling of events is also discussed,\n" +
    " as are layout management and accessibility.\n" +
    " This lesson ends with a set of questions and exercises\n" +
    " so you can test yourself on what you've learned."

@Composable
fun HighlightSearchTip() {
    var query by remember { mutableStateOf("Swing") }
    var matchCase by remember { mutableStateOf(false) }
    var wholeWord by remember { mutableStateOf(false) }
    var current by remember { mutableIntStateOf(0) }
    val ranges = remember(query, matchCase, wholeWord) {
        searchRanges(GROUP10_SEARCH_TEXT, query, matchCase, wholeWord)
    }
    val hits = ranges.size
    val index = if (hits == 0) -1 else ((current % hits) + hits) % hits
    val annotated = remember(ranges, index) {
        annotatedWithRanges(
            GROUP10_SEARCH_TEXT,
            ranges,
            index,
            SpanStyle(color = Color(0xFF333333)),
            SpanStyle(background = Color(0xFFFFF176)),
            SpanStyle(background = Color(0xFFFFB74D)),
        )
    }
    ScrollableExample {
        DemoSection("Search and highlight") {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                JTextField(query, { query = it; current = 0 }, Modifier.weight(1f), placeholder = "Swing")
                JLabel("${(if (hits == 0) 0 else index + 1).toString().padStart(2, '0')} / ${hits.toString().padStart(2, '0')}", fontSize = 11.sp)
                JButton("⋀", onClick = { current = index - 1 })
                JButton("⋁", onClick = { current = index + 1 })
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                JCheckBox("Match case", matchCase, { matchCase = it; current = 0 })
                JCheckBox("Match whole word only", wholeWord, { wholeWord = it; current = 0 })
            }
            JScrollPane(Modifier.fillMaxWidth().height(200.dp)) {
                JTextPane(annotated, modifier = Modifier.fillMaxWidth())
            }
            OutputBox(if (hits == 0) "no matches" else "match ${index + 1} of $hits · \"${GROUP10_SEARCH_TEXT.substring(ranges[index].first, ranges[index].last + 1)}\"")
            HintText("All matches are yellow; the current match is orange and wraps in both directions.")
        }
    }
}

// ---------------------------------------------------------------------------
// 34. HighlightTextForeground
// ---------------------------------------------------------------------------

@Composable
fun HighlightTextForegroundTip() {
    var query by remember { mutableStateOf("Swing") }
    var matchCase by remember { mutableStateOf(false) }
    var wholeWord by remember { mutableStateOf(false) }
    var current by remember { mutableIntStateOf(0) }
    val ranges = remember(query, matchCase, wholeWord) {
        searchRanges(GROUP10_SEARCH_TEXT, query, matchCase, wholeWord)
    }
    val hits = ranges.size
    val index = if (hits == 0) -1 else ((current % hits) + hits) % hits
    val annotated = remember(ranges, index) {
        annotatedWithRanges(
            GROUP10_SEARCH_TEXT,
            ranges,
            index,
            SpanStyle(color = Color(0xFF333333)),
            SpanStyle(background = Color(0x64DDDD00), color = Color(0xFF7A4A00)),
            SpanStyle(background = Color(0xAA006400), color = Color(0xFFFFFDE7)),
        )
    }
    ScrollableExample {
        DemoSection("Highlight text foreground") {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                JTextField(query, { query = it; current = 0 }, Modifier.weight(1f), placeholder = "Swing")
                JLabel("${(if (hits == 0) 0 else index + 1).toString().padStart(2, '0')} / ${hits.toString().padStart(2, '0')}", fontSize = 11.sp)
                JButton("⋀", onClick = { current = index - 1 })
                JButton("⋁", onClick = { current = index + 1 })
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                JCheckBox("Match case", matchCase, { matchCase = it; current = 0 })
                JCheckBox("Match whole word only", wholeWord, { wholeWord = it; current = 0 })
            }
            JScrollPane(Modifier.fillMaxWidth().height(200.dp)) {
                JTextPane(annotated, modifier = Modifier.fillMaxWidth())
            }
            OutputBox(if (hits == 0) "no matches" else "current match recolours its text foreground and background")
            HintText("The styled document changes the text foreground of every hit, not just the selection.")
        }
    }
}

// ---------------------------------------------------------------------------
// 35. HighlightWordInNode
// ---------------------------------------------------------------------------

@Composable
private fun WordRows(
    node: WordNode,
    depth: Int,
    query: String,
    expanded: Set<String>,
    onToggle: (String) -> Unit,
) {
    val colors = LocalSwingLookAndFeel.current.colors
    val prefix = if (query.isNotEmpty() && node.label.startsWith(query)) query.length else 0
    Row(
        Modifier.fillMaxWidth().height(20.dp).clickable { onToggle(node.label) },
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Spacer(Modifier.width((depth * 14).dp))
        if (node.children.isNotEmpty()) {
            JLabel(if (node.label in expanded) "▾" else "▸", fontSize = 10.sp, modifier = Modifier.width(14.dp))
        } else {
            Spacer(Modifier.width(14.dp))
        }
        if (prefix > 0) {
            val annotated = buildAnnotatedString {
                withStyle(SpanStyle(background = Color(0xFFFFF176), color = Color(0xFF333333))) { append(node.label.substring(0, prefix)) }
                append(node.label.substring(prefix))
            }
            BasicText(
                annotated,
                style = TextStyle(fontSize = 11.sp, color = colors.foreground),
                modifier = Modifier.weight(1f),
            )
        } else {
            JLabel(node.label, fontSize = 11.sp, color = colors.foreground)
        }
    }
    if (node.label in expanded) {
        node.children.forEach { child ->
            WordRows(child, depth + 1, query, expanded, onToggle)
        }
    }
}

@Composable
fun HighlightWordInNodeTip() {
    val root = remember {
        WordNode(
            "root",
            listOf(
                WordNode("foo", listOf(WordNode("foobar"), WordNode("food"))),
                WordNode("bar", listOf(WordNode("barbaz"))),
                WordNode("other", listOf(WordNode("foo-other"))),
            ),
        )
    }
    var query by remember { mutableStateOf("foo") }
    var expanded by remember { mutableStateOf(setOf("root", "foo", "bar", "other")) }
    val colors = LocalSwingLookAndFeel.current.colors
    ScrollableExample {
        DemoSection("Highlight words in tree nodes") {
            JTextField(query, { query = it }, Modifier.fillMaxWidth(), placeholder = "foo")
            JScrollPane(Modifier.fillMaxWidth().height(190.dp)) {
                Column(Modifier.fillMaxWidth().background(colors.fieldBackground)) {
                    WordRows(root, 0, query, expanded) { label ->
                        expanded = if (label in expanded) expanded - label else expanded + label
                    }
                }
            }
            OutputBox("prefix highlight: ${if (query.isEmpty()) "(none)" else query} · nodes use a styled text row")
            HintText("Nodes whose label starts with the query paint that prefix with a yellow background.")
        }
    }
}

// ---------------------------------------------------------------------------
// 36. Highlighter
// ---------------------------------------------------------------------------

@Composable
fun HighlighterTip() {
    var highlighted by remember { mutableStateOf(false) }
    var editable by remember { mutableStateOf(false) }
    var text by remember { mutableStateOf(GROUP10_SEARCH_TEXT) }
    val ranges = remember(text, highlighted) {
        if (highlighted) searchRanges(text, "Swing", matchCase = true, wholeWord = false) else emptyList()
    }
    val annotated = remember(text, ranges) {
        if (ranges.isEmpty()) {
            AnnotatedString(text)
        } else {
            annotatedWithRanges(text, ranges, -1, SpanStyle(color = Color(0xFF333333)), SpanStyle(background = Color(0xFFFFF176)), SpanStyle(background = Color(0xFFFFF176)))
        }
    }
    ScrollableExample {
        DemoSection("Highlighter") {
            JScrollPane(Modifier.fillMaxWidth().height(200.dp)) {
                JTextPane(
                    text = annotated,
                    editable = editable,
                    onTextChange = { text = it.text; highlighted = false },
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                JButton("highlight: Swing", onClick = { highlighted = true })
                JButton("clear", onClick = {
                    highlighted = false
                    editable = true
                })
                JCheckBox("editable", editable, { editable = it })
            }
            OutputBox("matches: ${ranges.size} · editable=$editable")
            HintText("The highlighter applies a yellow background span to every 'Swing' occurrence.")
        }
    }
}

// ---------------------------------------------------------------------------
// 37. HonorDisplayProperties
// ---------------------------------------------------------------------------

@Composable
fun HonorDisplayPropertiesTip() {
    var honor by remember { mutableStateOf(false) }
    var text by remember { mutableStateOf("JEditorPane#setFont(new Font('Serif', Font.PLAIN, 16));") }
    val html = if (honor) {
        "<html><h1>Honor display properties</h1><p>$text</p><p><b>body text is rendered at the large display size</b></p></html>"
    } else {
        "<html>$text<br /><br />display properties are ignored</html>"
    }
    ScrollableExample {
        DemoSection("Honor display properties") {
            JCheckBox("JEditorPane.HONOR_DISPLAY_PROPERTIES", honor, { honor = it })
            JEditorPane(html, contentType = JEditorContentType.Html, modifier = Modifier.fillMaxWidth().height(170.dp))
            OutputBox(if (honor) "display properties honoured: heading styles enlarge the document" else "display properties ignored: compact default text")
            HintText("Toggling the client property changes how the HTML body uses the control's display metrics.")
        }
    }
}

// ---------------------------------------------------------------------------
// 38. HorizontalAlignmentHeaderRenderer
// ---------------------------------------------------------------------------

@Composable
fun HorizontalAlignmentHeaderRendererTip() {
    var tab by remember { mutableIntStateOf(0) }
    fun columns(align: Alignment.Horizontal) = listOf(
        JTableColumn("String", width = 110.dp, horizontalAlignment = align),
        JTableColumn("Integer", width = 90.dp, horizontalAlignment = align),
        JTableColumn("Boolean", width = 90.dp, horizontalAlignment = align),
    )
    val tabs = listOf(
        JTab("Default") {
            JScrollPane(Modifier.fillMaxSize()) { JTable(group10Columns, group10Rows, selectedRow = null, onSelectedRowChange = {}) }
        },
        JTab("Left") {
            JScrollPane(Modifier.fillMaxSize()) { JTable(columns(Alignment.Start), group10Rows, selectedRow = null, onSelectedRowChange = {}) }
        },
        JTab("Center") {
            JScrollPane(Modifier.fillMaxSize()) { JTable(columns(Alignment.CenterHorizontally), group10Rows, selectedRow = null, onSelectedRowChange = {}) }
        },
        JTab("Per column") {
            val mixed = listOf(
                JTableColumn("String", width = 110.dp, horizontalAlignment = Alignment.Start),
                JTableColumn("Integer", width = 90.dp, horizontalAlignment = Alignment.CenterHorizontally),
                JTableColumn("Boolean", width = 90.dp, horizontalAlignment = Alignment.End),
            )
            JScrollPane(Modifier.fillMaxSize()) { JTable(mixed, group10Rows, selectedRow = null, onSelectedRowChange = {}) }
        },
    )
    ScrollableExample {
        DemoSection("Header alignment") {
            JTabbedPane(tabs, tab, { tab = it }, Modifier.fillMaxWidth().height(200.dp))
            OutputBox("header and body alignment: ${listOf("default", "left", "center", "per column")[tab]}")
            HintText("Each JTableColumn carries its own horizontal alignment for both header and cells.")
        }
    }
}

// ---------------------------------------------------------------------------
// 39. HorizontalFlip
// ---------------------------------------------------------------------------

@Composable
fun HorizontalFlipTip() {
    var flipped by remember { mutableStateOf(true) }
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("Horizontal flip") {
            JCheckBox("Flip horizontally", flipped, { flipped = it })
            Box(
                Modifier.fillMaxWidth().height(230.dp).background(look.colors.fieldBackground).border(1.dp, look.colors.border),
                contentAlignment = Alignment.Center,
            ) {
                BasicText(
                    "©",
                    style = TextStyle(fontSize = 150.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace, color = look.colors.foreground),
                    modifier = Modifier.graphicsLayer { scaleX = if (flipped) -1f else 1f },
                )
            }
            OutputBox(if (flipped) "copyleft: the copyright glyph is mirrored horizontally" else "copyright: original orientation")
            HintText("A horizontal graphics layer scale flips the glyph around its centre.")
        }
    }
}

// ---------------------------------------------------------------------------
// 40. HorizontalVisibility
// ---------------------------------------------------------------------------

@Composable
fun HorizontalVisibilityTip() {
    val script = "javascript:(function(){var l=location,m=l.href.match('^(https?://)(.+)(api[^+]+|technotes[^+]+)');" +
        "if(m)l.href=m[1]+'docs.oracle.com/javase/8/docs/'+decodeURIComponent(m[3])" +
        ".replace(/\\+.*$/,'').replace(/\\[\\]/g,':A').replace(/, |\\(|\\)/g,'-');}());"
    var text by remember { mutableStateOf(script) }
    var emptyThumb by remember { mutableStateOf(true) }
    val horizontal = rememberScrollState()
    val scope = rememberCoroutineScope()
    ScrollableExample {
        DemoSection("Horizontal visibility") {
            JLabel("One-line text inside a horizontal scroll pane")
            JScrollPane(
                Modifier.fillMaxWidth().height(30.dp),
                horizontalScrollBarPolicy = SwingScrollBarPolicy.Always,
                verticalScrollBarPolicy = SwingScrollBarPolicy.Never,
                horizontalScrollState = horizontal,
            ) {
                BasicText(
                    text,
                    style = TextStyle(fontSize = 12.sp, fontFamily = FontFamily.Monospace),
                    modifier = Modifier.width(700.dp).padding(horizontal = 4.dp),
                )
            }
            JLabel("Bound range model driven scroll bar", fontSize = 11.sp)
            JScrollBar(
                value = horizontal.value,
                onValueChange = { scope.launch { horizontal.scrollTo(it) } },
                max = horizontal.maxValue,
                extent = if (emptyThumb && horizontal.maxValue <= horizontal.viewportSize) {
                    horizontal.maxValue
                } else {
                    horizontal.viewportSize
                },
                orientation = SwingOrientation.Horizontal,
                modifier = Modifier.fillMaxWidth(),
            )
            JCheckBox("add EmptyThumbHandler (hide thumb when nothing scrolls)", emptyThumb, { emptyThumb = it })
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                JButton("setCaretPosition: 0", onClick = { scope.launch { horizontal.scrollTo(0) } })
                JButton("setScrollOffset: 0", onClick = { scope.launch { horizontal.scrollTo(0) } })
                JButton("edit", onClick = { text = text + " //edited" })
            }
            OutputBox("value=${horizontal.value} · max=${horizontal.maxValue} · extent=${horizontal.viewportSize}")
            HintText("The scroll bar tracks the text's horizontal visibility; the empty-thumb mode suppresses a fully visible thumb.")
        }
    }
}
