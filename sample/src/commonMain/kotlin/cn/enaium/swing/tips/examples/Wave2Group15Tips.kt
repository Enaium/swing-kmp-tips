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
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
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
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isAltPressed
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isMetaPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.key.utf16CodePoint
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.OffsetMapping
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.TransformedText
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cn.enaium.swing.SwingOrientation
import cn.enaium.swing.components.JButton
import cn.enaium.swing.components.JCheckBox
import cn.enaium.swing.components.JComboBox
import cn.enaium.swing.components.JLabel
import cn.enaium.swing.components.JLayer
import cn.enaium.swing.components.JList
import cn.enaium.swing.components.JMenuItemModel
import cn.enaium.swing.components.JPanel
import cn.enaium.swing.components.JPasswordField
import cn.enaium.swing.components.JPopupMenu
import cn.enaium.swing.components.JProgressBar
import cn.enaium.swing.components.JRadioButton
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
import cn.enaium.swing.theme.LocalSwingLookAndFeel
import cn.enaium.swing.tips.gallery.ColorSwatch
import cn.enaium.swing.tips.gallery.DemoRow
import cn.enaium.swing.tips.gallery.DemoSection
import cn.enaium.swing.tips.gallery.HintText
import cn.enaium.swing.tips.gallery.LabeledRow
import cn.enaium.swing.tips.gallery.OutputBox
import cn.enaium.swing.tips.gallery.ScrollableExample
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin
import kotlinx.coroutines.delay

private class G15RevealLastTransformation : VisualTransformation {
    override fun filter(text: AnnotatedString): TransformedText {
        if (text.text.isEmpty()) return TransformedText(text, OffsetMapping.Identity)
        val masked = "•".repeat(text.text.length - 1) + text.text.last()
        return TransformedText(AnnotatedString(masked), OffsetMapping.Identity)
    }
}

@Composable
private fun G15PinField(
    value: String,
    onValueChange: (String) -> Unit,
    revealLast: Boolean,
    placeholder: String,
) {
    val look = LocalSwingLookAndFeel.current
    Box(
        modifier = Modifier
            .width(170.dp)
            .height(36.dp)
            .background(look.colors.fieldBackground)
            .border(1.dp, look.colors.fieldBorder)
            .padding(horizontal = 8.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        if (value.isEmpty()) {
            JLabel(placeholder, fontSize = 18.sp, color = look.colors.disabledForeground)
        }
        BasicTextField(
            value = value,
            onValueChange = { candidate ->
                if (candidate.length <= 4 && candidate.all { it.isDigit() }) onValueChange(candidate)
            },
            singleLine = true,
            textStyle = TextStyle(color = look.colors.fieldForeground, fontSize = 22.sp),
            cursorBrush = SolidColor(look.colors.fieldForeground),
            visualTransformation = if (revealLast) {
                G15RevealLastTransformation()
            } else {
                PasswordVisualTransformation()
            },
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

private fun g15ParseFill(style: String): Color {
    val name = style.substringAfter("fill:", "").substringBefore(";").trim().lowercase()
    return when (name) {
        "red" -> Color(0xFFD32F2F)
        "green" -> Color(0xFF2E7D32)
        "blue" -> Color(0xFF1565C0)
        "cyan" -> Color(0xFF00838F)
        "orange" -> Color(0xFFEF6C00)
        "pink" -> Color(0xFFFFC0CB)
        "gray", "grey" -> Color(0xFF757575)
        "none" -> Color.Transparent
        else -> Color(0xFFFFC0CB)
    }
}

private fun g15StarPoints(outer: Int, inner: Int, teeth: Int): List<Pair<Float, Float>> {
    val cx = 110f
    val cy = 110f
    val count = teeth.coerceAtLeast(3) * 2
    return (0 until count).map { index ->
        val radius = if (index % 2 == 0) outer.toFloat() else inner.toFloat()
        val angle = -PI / 2 + index * PI / teeth.coerceAtLeast(3)
        Pair(cx + radius * cos(angle).toFloat(), cy + radius * sin(angle).toFloat())
    }
}

@Composable
fun PadTabRunTip() {
    val look = LocalSwingLookAndFeel.current
    val titles = listOf(
        "111111111111111111111111",
        "2",
        "33333333333333333333333333333",
        "444444444444",
    )
    var selected by remember { mutableIntStateOf(0) }
    var padRun by remember { mutableStateOf(false) }
    val tabColors = listOf(Color(0xFFD32F2F), Color(0xFF2E7D32), Color(0xFF1565C0), Color(0xFFEF6C00))
    ScrollableExample {
        DemoSection("Tab run padding") {
            JCheckBox("shouldPadTabRun: $padRun", padRun, { padRun = it })
            Row(verticalAlignment = Alignment.Bottom) {
                Row {
                    titles.take(2).forEachIndexed { index, title ->
                        Box(
                            modifier = Modifier
                                .clickable { selected = index }
                                .background(if (selected == index) look.colors.tabSelectedBackground else look.colors.tabBackground)
                                .border(1.dp, look.colors.tabBorder)
                                .padding(horizontal = 8.dp, vertical = 5.dp),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(Modifier.size(10.dp).background(tabColors[index]))
                                Spacer(Modifier.width(4.dp))
                                JLabel(title, fontSize = 10.sp, maxLines = 1, fontWeight = null)
                            }
                        }
                    }
                }
                if (padRun) Spacer(Modifier.width(22.dp))
                Row {
                    titles.drop(2).forEachIndexed { offset, title ->
                        val index = offset + 2
                        Box(
                            modifier = Modifier
                                .clickable { selected = index }
                                .background(if (selected == index) look.colors.tabSelectedBackground else look.colors.tabBackground)
                                .border(1.dp, look.colors.tabBorder)
                                .padding(horizontal = 8.dp, vertical = 5.dp),
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(Modifier.size(10.dp).background(tabColors[index]))
                                Spacer(Modifier.width(4.dp))
                                JLabel(title, fontSize = 10.sp, maxLines = 1, fontWeight = null)
                            }
                        }
                    }
                }
            }
            JPanel(Modifier.fillMaxWidth().height(64.dp)) {
                JLabel("Content of tab ${selected + 1}", Modifier.padding(12.dp))
            }
            HintText("shouldPadTabRun=true inserts the gap between the first and second tab runs.")
        }
    }
}

@Composable
fun PaddingComboBoxTip() {
    val look = LocalSwingLookAndFeel.current
    val items = listOf(
        "11111111111111111111111111111",
        "222222222222",
        "3333333333",
        "444444",
        "555",
    )
    var selected by remember { mutableIntStateOf(0) }
    var colorize by remember { mutableStateOf(false) }
    var pad by remember { mutableStateOf(true) }
    val rowBackground = if (colorize) Color(0xFFCCFFCC) else look.colors.fieldBackground
    ScrollableExample {
        DemoSection("Combo box padding") {
            DemoRow {
                JCheckBox("color", colorize, { colorize = it })
                JCheckBox("padding border", pad, { pad = it })
            }
            (0 until 3).forEach { index ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    JLabel("$index:", Modifier.width(24.dp), horizontalAlignment = Alignment.End)
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .background(rowBackground)
                            .border(1.dp, look.colors.fieldBorder),
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (pad) Box(Modifier.width(10.dp).fillMaxHeight().background(if (colorize) Color(0x80FFAAAA) else Color.Transparent))
                            JComboBox(
                                items,
                                selected,
                                { selected = it },
                                modifier = Modifier.weight(1f).padding(horizontal = if (pad) 4.dp else 0.dp),
                                editable = true,
                                toolTipText = "Padded editor area",
                            )
                        }
                    }
                }
            }
            OutputBox("Selected: ${items[selected]}")
            HintText("The checkbox switches between an empty padding border and a translucent matte border.")
        }
    }
}

@Composable
fun PageInputForPaginationTip() {
    val allRows = remember {
        List(23) { index -> listOf((2020 - index).toString(), "Record ${index + 1}") }
    }
    val pageSize = 5
    val pageCount = (allRows.size + pageSize - 1) / pageSize
    var page by remember { mutableIntStateOf(1) }
    var pageInput by remember { mutableStateOf("1") }
    val pageRows = allRows.drop((page - 1) * pageSize).take(pageSize)

    fun goTo(target: Int) {
        page = target.coerceIn(1, pageCount)
        pageInput = page.toString()
    }

    ScrollableExample {
        DemoSection("Page input") {
            DemoRow {
                JButton("|<", { goTo(1) }, enabled = page > 1)
                JButton("<", { goTo(page - 1) }, enabled = page > 1)
                JTextField(pageInput, { pageInput = it.filter(Char::isDigit).take(2) }, Modifier.width(46.dp))
                JLabel("/ $pageCount")
                JButton(">", { goTo(page + 1) }, enabled = page < pageCount)
                JButton(">|", { goTo(pageCount) }, enabled = page < pageCount)
                JButton("Go", { pageInput.toIntOrNull()?.let { value -> goTo(value) } })
            }
            JTable(
                columns = listOf(JTableColumn("Year", width = 90.dp), JTableColumn("String")),
                rows = pageRows,
            )
            OutputBox("Page $page of $pageCount, rows ${(page - 1) * pageSize + 1}..${(page - 1) * pageSize + pageRows.size}")
            HintText("The page field accepts digits only; the four arrows clamp at the first and last page.")
        }
    }
}

@Composable
fun PanelCellEditorRendererTip() {
    var rows by remember {
        mutableStateOf(
            listOf(
                listOf("50", "100"),
                listOf("100", "50"),
                listOf("30", "20"),
                listOf("0", "100"),
            ),
        )
    }
    var selected by remember { mutableIntStateOf(0) }

    fun update(row: Int, column: Int, value: String) {
        rows = rows.toMutableList().also { current ->
            current[row] = current[row].toMutableList().also { it[column] = value }
        }
    }

    val target = rows.getOrNull(selected) ?: listOf("0", "0")
    ScrollableExample {
        DemoSection("Panel renderer and editor") {
            JTable(
                columns = listOf(JTableColumn("JSpinner", width = 130.dp), JTableColumn("Buttons")),
                rows = rows,
                selectedRow = selected,
                onSelectedRowChange = { selected = it ?: selected },
            )
            DemoRow {
                JLabel("JSpinner:")
                JSpinner(
                    target[0].toIntOrNull() ?: 0,
                    { update(selected, 0, it.toString()) },
                    min = 0,
                    max = 200,
                )
                JLabel("Buttons:")
                JButton("-1", { update(selected, 1, ((target[1].toIntOrNull() ?: 0) - 1).toString()) })
                JButton("+1", { update(selected, 1, ((target[1].toIntOrNull() ?: 0) + 1).toString()) })
            }
            OutputBox("Row $selected: spinner=${target[0]}, buttons=${target[1]}")
            HintText("Select a row and edit it with the panel-style spinner/button controls below.")
        }
    }
}

@Composable
fun ParagraphMarkTip() {
    val look = LocalSwingLookAndFeel.current
    var text by remember {
        mutableStateOf("1234123541341234123423\n12374612340\n213441324\n\n645206345437820")
    }
    var showMarks by remember { mutableStateOf(true) }
    ScrollableExample {
        DemoSection("Paragraph marks") {
            JCheckBox("Show paragraph marks", showMarks, { showMarks = it })
            JTextArea(text, { text = it }, rows = 5)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(look.colors.fieldBackground)
                    .border(1.dp, look.colors.fieldBorder)
                    .padding(8.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                text.split("\n").forEachIndexed { index, line ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        JLabel(if (line.isEmpty()) " " else line, fontWeight = null)
                        if (showMarks) {
                            JLabel("¶", Modifier.padding(start = 4.dp), color = Color(0xFF78826E), fontWeight = null)
                        }
                        if (index == text.split("\n").lastIndex) Spacer(Modifier.width(1.dp))
                    }
                }
            }
            HintText("Each paragraph ends with a subtle paragraph mark, including the empty line.")
        }
    }
}

@Composable
fun PasswordFieldCutCopyAllowedTip() {
    var masked by remember { mutableStateOf("secret123") }
    var freeForm by remember { mutableStateOf("secret123") }
    var copied by remember { mutableStateOf("") }
    var allow by remember { mutableStateOf(false) }
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("Password cut/copy") {
            JCheckBox("JPasswordField.cutCopyAllowed: $allow", allow, { allow = it })
            LabeledRow("default (false)") {
                JPasswordField(freeForm, { freeForm = it }, Modifier.weight(1f))
            }
            LabeledRow("allowed (true)") {
                JPasswordField(masked, { masked = it }, Modifier.weight(1f), showRevealButton = allow)
            }
            DemoRow {
                JButton("Copy", { copied = if (allow) masked else "••••••" })
                JButton("Clear clipboard", { copied = "" })
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                JLabel("Clipboard:", Modifier.width(80.dp))
                Box(
                    Modifier
                        .weight(1f)
                        .height(26.dp)
                        .background(look.colors.fieldBackground)
                        .border(1.dp, look.colors.fieldBorder)
                        .padding(horizontal = 6.dp),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    JLabel(copied.ifEmpty { "(empty)" }, fontWeight = null)
                }
            }
            HintText("When disabled, copy yields only echo characters; when enabled the real text is copied.")
        }
    }
}

@Composable
fun PathIteratorTip() {
    val look = LocalSwingLookAndFeel.current
    var outer by remember { mutableIntStateOf(40) }
    var inner by remember { mutableIntStateOf(30) }
    var teeth by remember { mutableIntStateOf(20) }
    var style by remember { mutableStateOf("stroke:none; fill:pink") }
    var filled by remember { mutableStateOf(true) }
    val points = remember(outer, inner, teeth) { g15StarPoints(outer, inner, teeth) }
    val fill = g15ParseFill(style)
    val svg = remember(points, style) {
        buildString {
            append("<svg width=\"220\" height=\"220\">\n")
            append("<path d=\"")
            points.forEachIndexed { index, point ->
                if (index == 0) append("M ${point.first} ${point.second} ")
                else append("L ${point.first} ${point.second} ")
            }
            append("Z\" style=\"$style\"/>\n</svg>")
        }
    }
    ScrollableExample {
        DemoSection("Star path iterator") {
            DemoRow {
                JLabel("Outer:")
                JSpinner(outer, { outer = it }, min = 10, max = 100, step = 2)
                JLabel("Inner:")
                JSpinner(inner, { inner = it }, min = 10, max = 100, step = 2)
                JLabel("Teeth:")
                JSpinner(teeth, { teeth = it }, min = 3, max = 30)
            }
            DemoRow {
                JLabel("style:")
                JTextField(style, { style = it }, Modifier.weight(1f))
                JCheckBox("Fill", filled, { filled = it })
            }
            Canvas(Modifier.size(220.dp).border(1.dp, look.colors.fieldBorder).background(look.colors.fieldBackground)) {
                val path = Path()
                points.forEachIndexed { index, point ->
                    if (index == 0) path.moveTo(point.first, point.second)
                    else path.lineTo(point.first, point.second)
                }
                path.close()
                if (filled) drawPath(path, fill) else drawPath(path, look.colors.foreground, style = Stroke(1.5f))
            }
            JTextArea(svg, {}, rows = 3, editable = false)
            HintText("The preview and SVG are regenerated from the same generated path points.")
        }
    }
}

@Composable
fun PauseResumeSwingWorkerTip() {
    var running by remember { mutableStateOf(false) }
    var paused by remember { mutableStateOf(false) }
    var progress by remember { mutableIntStateOf(0) }
    var log by remember { mutableStateOf("Press run to start the simulated worker.") }

    LaunchedEffect(running, paused) {
        if (running && !paused) {
            while (running && !paused && progress < 100) {
                delay(90)
                progress = (progress + 2).coerceAtMost(100)
                log = log.lines().takeLast(4).joinToString("\n") + "\nchunk ${progress / 10} (${progress}%)"
            }
            if (progress >= 100 && running) {
                running = false
                log += "\nDone"
            }
        }
    }

    ScrollableExample {
        DemoSection("Pause / resume worker") {
            DemoRow {
                JButton("run", {
                    progress = 0
                    paused = false
                    running = true
                    log = "Worker started."
                }, enabled = !running)
                JButton(if (paused) "resume" else "pause", {
                    paused = !paused
                    log += if (paused) "\n* paused" else "\n* resumed"
                }, enabled = running)
                JButton("cancel", {
                    running = false
                    paused = false
                    log += "\nCancelled"
                }, enabled = running)
            }
            JProgressBar(progress, Modifier.fillMaxWidth())
            JTextArea(log, {}, rows = 5, editable = false)
            HintText("Pausing keeps the accumulated progress; cancelling stops the worker for good.")
        }
    }
}

@Composable
fun PersistenceDelegateTip() {
    var rows by remember {
        mutableStateOf(listOf(listOf("aaa", "1234567890"), listOf("bbb", "☀☁☂☃")))
    }
    var saved by remember { mutableStateOf<List<List<String>>?>(null) }
    var log by remember { mutableStateOf("XMLEncoder output appears here.") }
    ScrollableExample {
        DemoSection("Persistence delegate") {
            JTable(
                columns = listOf(JTableColumn("A", width = 120.dp), JTableColumn("B")),
                rows = rows,
            )
            DemoRow {
                JButton("XMLEncoder", {
                    saved = rows
                    log = buildString {
                        appendLine("<object class=\"javax.swing.table.DefaultTableModel\">")
                        rows.forEach { row ->
                            appendLine("  <void property=\"row\">")
                            row.forEach { value -> appendLine("    <string>$value</string>") }
                            appendLine("  </void>")
                        }
                        appendLine("</object>")
                    }
                })
                JButton("XMLDecoder", {
                    val snapshot = saved
                    if (snapshot == null) {
                        log = "No encoded model yet."
                    } else {
                        rows = snapshot
                        log = "Decoded ${snapshot.size} rows."
                    }
                })
                JButton("clear", {
                    rows = emptyList()
                    log = "Model cleared."
                })
            }
            JTextArea(log, {}, rows = 5, editable = false)
            HintText("Encoding snapshots the model through a custom persistence delegate; decoding restores it.")
        }
    }
}

@Composable
fun PersistenceServiceTip() {
    var x by remember { mutableIntStateOf(120) }
    var y by remember { mutableIntStateOf(90) }
    var w by remember { mutableIntStateOf(320) }
    var h by remember { mutableIntStateOf(240) }
    var saved by remember { mutableStateOf<IntArray?>(null) }
    var status by remember { mutableStateOf("No cached window state.") }
    ScrollableExample {
        DemoSection("Window state persistence") {
            DemoRow {
                JLabel("x:")
                JSpinner(x, { x = it }, min = 0, max = 2000, step = 10)
                JLabel("y:")
                JSpinner(y, { y = it }, min = 0, max = 2000, step = 10)
            }
            DemoRow {
                JLabel("width:")
                JSpinner(w, { w = it }, min = 10, max = 2000, step = 10)
                JLabel("height:")
                JSpinner(h, { h = it }, min = 10, max = 2000, step = 10)
            }
            DemoRow {
                JButton("Save state", {
                    saved = intArrayOf(x, y, w, h)
                    status = "Saved location=($x,$y), size=${w}x$h"
                })
                JButton("Restore", {
                    val state = saved
                    if (state == null) {
                        status = "Nothing saved yet."
                    } else {
                        x = state[0]
                        y = state[1]
                        w = state[2]
                        h = state[3]
                        status = "Restored location=($x,$y), size=${w}x$h"
                    }
                })
                JButton("Defaults", {
                    x = 120
                    y = 90
                    w = 320
                    h = 240
                    status = "Reset to defaults."
                })
            }
            OutputBox(status)
            HintText("Values mirror a WindowState stored through the JNLP PersistenceService lifecycle.")
        }
    }
}

private data class G15Vertex(val x: Double, val y: Double, val z: Double)

private fun g15Rotate(vertex: G15Vertex, angleX: Double, angleY: Double): G15Vertex {
    val yawX = vertex.x * cos(angleY) - vertex.z * sin(angleY)
    val yawZ = vertex.x * sin(angleY) + vertex.z * cos(angleY)
    val pitchY = vertex.y * cos(angleX) - yawZ * sin(angleX)
    val pitchZ = vertex.y * sin(angleX) + yawZ * cos(angleX)
    return G15Vertex(yawX, pitchY, pitchZ)
}

private fun g15Project(vertex: G15Vertex, scale: Float, center: Offset): Offset {
    val depth = 1000.0
    val distanceZ = vertex.z + depth
    val screenX = 500.0 * vertex.x / distanceZ
    val screenY = 500.0 * vertex.y / distanceZ
    return Offset(center.x + (screenX * scale).toFloat(), center.y + (screenY * scale).toFloat())
}

@Composable
fun PerspectiveCubeTip() {
    val look = LocalSwingLookAndFeel.current
    var angleX by remember { mutableStateOf(0.5f) }
    var angleY by remember { mutableStateOf(0.6f) }
    val edges = listOf(0 to 1, 1 to 2, 2 to 3, 3 to 0, 4 to 5, 5 to 6, 6 to 7, 7 to 4, 0 to 4, 1 to 5, 2 to 6, 3 to 7)
    ScrollableExample {
        DemoSection("Perspective cube") {
            Canvas(
                Modifier
                    .fillMaxWidth()
                    .height(260.dp)
                    .background(look.colors.fieldBackground)
                    .border(1.dp, look.colors.fieldBorder)
                    .pointerInput(Unit) {
                        detectDragGestures { change, drag ->
                            angleY += drag.x * 0.01f
                            angleX += drag.y * 0.01f
                            change.consume()
                        }
                    },
            ) {
                val side = 60.0
                val base = listOf(
                    G15Vertex(side, side, side),
                    G15Vertex(side, side, -side),
                    G15Vertex(-side, side, -side),
                    G15Vertex(-side, side, side),
                    G15Vertex(side, -side, side),
                    G15Vertex(side, -side, -side),
                    G15Vertex(-side, -side, -side),
                    G15Vertex(-side, -side, side),
                )
                val scale = min(size.width, size.height) / 260f
                val projected = base.map { g15Project(g15Rotate(it, angleX.toDouble(), angleY.toDouble()), scale, center) }
                edges.forEach { (from, to) ->
                    drawLine(look.colors.foreground, projected[from], projected[to], strokeWidth = 1.5f)
                }
            }
            DemoRow {
                JButton("Reset view", {
                    angleX = 0.5f
                    angleY = 0.6f
                })
                JLabel("drag to rotate")
            }
            HintText("The eight vertices are rotated around X/Y then projected with a simple perspective divide.")
        }
    }
}

@Composable
fun PinCodeInputFieldTip() {
    var pin by remember { mutableStateOf("") }
    var reveal by remember { mutableStateOf(true) }
    var completed by remember { mutableStateOf("") }
    ScrollableExample {
        DemoSection("PIN code field") {
            DemoRow {
                JCheckBox("Reveal last digit", reveal, { reveal = it })
                G15PinField(pin, {
                    pin = it
                    if (it.length == 4 && it != completed) {
                        completed = "PIN $it entered"
                    }
                }, reveal, "PIN")
            }
            DemoRow {
                JButton("Verify", {
                    completed = if (pin.length == 4) "PIN $pin verified" else "PIN must have 4 digits"
                })
                JButton("Clear", {
                    pin = ""
                    completed = "Input cleared"
                })
            }
            OutputBox(completed.ifEmpty { "No PIN entered yet." })
            HintText("Only digits are accepted and the field stops at four characters; the last one stays visible.")
        }
    }
}

@Composable
fun PinTabbedPaneTip() {
    var titles by remember {
        mutableStateOf(listOf("Table", "Tree", "TextArea", "SplitPane"))
    }
    var pinned by remember { mutableStateOf(setOf("Table")) }
    var selected by remember { mutableIntStateOf(1) }
    val look = LocalSwingLookAndFeel.current

    fun setPinned(pin: Boolean) {
        val title = titles[selected]
        pinned = if (pin) pinned + title else pinned - title
        titles = titles.sortedByDescending { it in pinned }
        selected = titles.indexOf(title)
    }

    ScrollableExample {
        DemoSection("Pinned tabs") {
            JTabbedPane(
                tabs = titles.map { title ->
                    JTab(
                        title = if (title in pinned) "P $title" else title,
                        content = {
                            JLabel("$title page", Modifier.padding(16.dp))
                        },
                    )
                },
                selectedIndex = selected,
                onSelectedIndexChange = { selected = it },
            )
            DemoRow {
                JButton("Pin tab", { setPinned(true) }, enabled = titles[selected] !in pinned)
                JButton("Unpin tab", { setPinned(false) }, enabled = titles[selected] in pinned)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                titles.forEach { title ->
                    if (title in pinned) {
                        Box(
                            Modifier
                                .background(look.colors.tabSelectedBackground)
                                .border(1.dp, look.colors.tabBorder)
                                .padding(horizontal = 6.dp, vertical = 3.dp),
                        ) {
                            JLabel(title, fontSize = 10.sp, fontWeight = null)
                        }
                    }
                }
            }
            HintText("Pinned tabs stay at the front. The selected page stays open when you pin or unpin it.")
        }
    }
}

@Composable
fun PixelArtEditorTip() {
    val look = LocalSwingLookAndFeel.current
    val palette = listOf(
        Color(0xFFD32F2F),
        Color(0xFF2E7D32),
        Color(0xFF1565C0),
        Color(0xFF000000),
        Color(0xFFFFFFFF),
    )
    var cells by remember { mutableStateOf(List(16 * 16) { Color.White }) }
    var brush by remember { mutableIntStateOf(0) }
    var showGrid by remember { mutableStateOf(true) }
    var zoom by remember { mutableIntStateOf(1) }

    fun paintAt(position: Offset, width: Float) {
        val cell = width / 16f
        val col = (position.x / cell).toInt().coerceIn(0, 15)
        val row = (position.y / cell).toInt().coerceIn(0, 15)
        val index = row * 16 + col
        cells = cells.toMutableList().also { it[index] = palette[brush] }
    }

    ScrollableExample {
        DemoSection("Pixel art editor") {
            DemoRow {
                JLabel("Zoom:")
                JSpinner(zoom, { zoom = it }, min = 1, max = 3)
                JCheckBox("Grid", showGrid, { showGrid = it })
                JButton("Clear", { cells = List(16 * 16) { Color.White } })
            }
            DemoRow {
                palette.forEachIndexed { index, color ->
                    ColorSwatch(
                        color,
                        Modifier
                            .size(if (brush == index) 28.dp else 22.dp)
                            .clickable { brush = index },
                    )
                }
                JLabel(if (brush == palette.lastIndex) "eraser" else "brush $brush")
            }
            Canvas(
                Modifier
                    .size((192 * zoom).dp)
                    .background(look.colors.fieldBackground)
                    .border(1.dp, look.colors.fieldBorder)
                    .pointerInput(Unit) {
                        detectTapGestures { paintAt(it, size.width.toFloat()) }
                    }
                    .pointerInput(Unit) {
                        detectDragGestures(
                            onDragStart = { paintAt(it, size.width.toFloat()) },
                        ) { change, _ ->
                            paintAt(change.position, size.width.toFloat())
                            change.consume()
                        }
                    },
            ) {
                val cell = size.width / 16f
                cells.forEachIndexed { index, color ->
                    val col = index % 16
                    val row = index / 16
                    drawRect(color, Offset(col * cell, row * cell), Size(cell, cell))
                }
                if (showGrid) {
                    for (line in 0..16) {
                        val p = line * cell
                        drawLine(look.colors.border, Offset(p, 0f), Offset(p, size.height), 0.5f)
                        drawLine(look.colors.border, Offset(0f, p), Offset(size.width, p), 0.5f)
                    }
                }
            }
            HintText("Click or drag on the canvas to paint; zoom changes the display size without changing the grid.")
        }
    }
}

@Composable
fun PixelGrabberTip() {
    val look = LocalSwingLookAndFeel.current
    var rounded by remember { mutableStateOf(true) }
    ScrollableExample {
        DemoSection("Rounded window corners") {
            JCheckBox("transparency at the rounded window corners", rounded, { rounded = it })
            Canvas(
                Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .background(look.colors.fieldBackground),
            ) {
                val inset = 24f
                val topLeft = Offset(inset, inset)
                val cardSize = Size(size.width - inset * 2, size.height - inset * 2)
                val radius = 18f
                if (rounded) {
                    drawRoundRect(
                        color = Color(0xFF3C6E9A),
                        topLeft = topLeft,
                        size = cardSize,
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(radius, radius),
                    )
                    drawRoundRect(
                        color = Color(0xFFE8F1F8),
                        topLeft = topLeft + Offset(0f, 22f),
                        size = Size(cardSize.width, cardSize.height - 22f),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(radius, radius),
                    )
                } else {
                    drawRect(Color(0xFF3C6E9A), topLeft, cardSize)
                    drawRect(
                        Color(0xFFE8F1F8),
                        topLeft + Offset(0f, 22f),
                        Size(cardSize.width, cardSize.height - 22f),
                    )
                }
                drawCircle(Color(0xFFD32F2F), 6f, topLeft + Offset(14f, 11f))
                drawCircle(Color(0xFFEF6C00), 6f, topLeft + Offset(32f, 11f))
                for (line in 0 until 4) {
                    drawRect(
                        Color(0xFF9FB6C8),
                        topLeft + Offset(16f, 40f + line * 24f),
                        Size(cardSize.width - 32f, 8f),
                    )
                }
            }
            HintText("The checkbox switches between square and rounded outer corners, as if pixels had been grabbed and cleared.")
        }
    }
}

@Composable
fun PlaceholderForEmptyTableTip() {
    val look = LocalSwingLookAndFeel.current
    var rows by remember { mutableStateOf<List<List<String>>>(emptyList()) }
    var selected by remember { mutableIntStateOf(0) }
    ScrollableExample {
        DemoSection("Empty table placeholder") {
            Box(Modifier.fillMaxWidth().height(190.dp)) {
                JTable(
                    columns = listOf(
                        JTableColumn("Integer", width = 90.dp),
                        JTableColumn("String"),
                        JTableColumn("Boolean", width = 90.dp),
                    ),
                    rows = rows,
                    selectedRow = selected.takeIf { it in rows.indices },
                    onSelectedRowChange = { selected = it ?: -1 },
                )
                if (rows.isEmpty()) {
                    Box(
                        Modifier
                            .matchParentSize()
                            .background(look.colors.fieldBackground),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            JLabel("No data!", fontWeight = null)
                            JLabel(
                                "Input hint(beep)",
                                color = look.colors.link,
                                fontWeight = null,
                                modifier = Modifier
                                    .clickable {
                                        rows = listOf(listOf("0", "Hint accepted", "false"))
                                        selected = 0
                                    }
                                    .padding(4.dp),
                            )
                        }
                    }
                }
            }
            DemoRow {
                JButton("add", {
                    rows = rows + listOf(listOf(rows.size.toString(), "New row", "false"))
                    if (rows.size == 1) selected = 0
                })
                JButton("delete", {
                    if (selected in rows.indices) {
                        rows = rows.toMutableList().also { it.removeAt(selected) }
                        selected = selected.coerceAtMost(rows.lastIndex)
                    }
                }, enabled = selected in rows.indices)
                JButton("clear all", { rows = emptyList(); selected = -1 }, enabled = rows.isNotEmpty())
            }
            HintText("The placeholder is laid over the table and disappears as soon as a row is added.")
        }
    }
}

@Composable
fun PointInsidePrefSizeTip() {
    val look = LocalSwingLookAndFeel.current
    val rows = remember {
        listOf(
            listOf("0", "FrontPage", "https://ateraimemo.com/"),
            listOf("1", "Java Swing Tips", "https://ateraimemo.com/Swing.html"),
            listOf("2", "Example", "https://www.example.com/"),
            listOf("3", "Example.jp", "https://www.example.jp/"),
        )
    }
    var selected by remember { mutableIntStateOf(0) }
    var status by remember { mutableStateOf("Select a URI cell.") }
    val uri = rows.getOrNull(selected)?.get(2).orEmpty()
    ScrollableExample {
        DemoSection("Point inside cell") {
            JTable(
                columns = listOf(
                    JTableColumn("No.", width = 50.dp),
                    JTableColumn("Name", width = 150.dp),
                    JTableColumn("URI"),
                ),
                rows = rows,
                selectedRow = selected,
                onSelectedRowChange = {
                    selected = it ?: selected
                    status = "Point is inside the preferred size of row $selected"
                },
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .background(look.colors.fieldBackground)
                        .border(1.dp, look.colors.fieldBorder)
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                        .clickable { status = "Activated link: $uri" },
                ) {
                    JLabel(uri, color = look.colors.link, fontWeight = null)
                }
            }
            OutputBox(status)
            HintText("Only the exact text bounds of the URI respond; empty space around it stays inert.")
        }
    }
}

@Composable
fun PopupLocationTip() {
    var text1 by remember { mutableStateOf("Default JTextField") }
    var text2 by remember { mutableStateOf("Override getPopupLocation at caret") }
    var open1 by remember { mutableStateOf(false) }
    var open2 by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("No popup item selected.") }
    val entries = listOf(
        JMenuItemModel.Action("MenuItem 1", { status = "MenuItem 1 selected" }),
        JMenuItemModel.Action("MenuItem 2", { status = "MenuItem 2 selected" }),
        JMenuItemModel.Action("MenuItem 3", { status = "MenuItem 3 selected" }),
    )
    ScrollableExample {
        DemoSection("Popup location") {
            Box {
                JTextField(text1, { text1 = it }, Modifier.fillMaxWidth())
                JPopupMenu(entries, open1, { open1 = false }, offset = IntOffset(0, 30))
            }
            DemoRow {
                JButton("Default popup", { open1 = !open1 })
                JLabel("anchored at component origin")
            }
            Box {
                JTextField(text2, { text2 = it }, Modifier.fillMaxWidth())
                JPopupMenu(
                    entries,
                    open2,
                    { open2 = false },
                    offset = IntOffset((text2.length * 7).coerceAtMost(240), 30),
                )
            }
            DemoRow {
                JButton("Popup at caret", { open2 = !open2 })
                JLabel("x = caret offset")
            }
            OutputBox(status)
            HintText("The second field moves its popup horizontally to the caret position.")
        }
    }
}

@Composable
fun PopupMenuBackgroundTip() {
    var variant by remember { mutableIntStateOf(0) }
    var open by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("Popup background: theme default") }
    val entries = listOf(
        JMenuItemModel.Action("Cut", { status = "Cut selected" }),
        JMenuItemModel.Action("Copy", { status = "Copy selected" }),
        JMenuItemModel.Action("Paste", { status = "Paste selected" }),
        JMenuItemModel.Separator,
        JMenuItemModel.CheckBox("JCheckBoxMenuItem", true, { status = "Checkbox toggled" }),
        JMenuItemModel.Radio("JRadioButtonMenuItem", false, { status = "Radio selected" }),
    )
    ScrollableExample {
        DemoSection("Popup menu background") {
            DemoRow {
                JButton("Default", { variant = 0; open = true })
                JButton("Dark (BasicPopupMenuUI)", { variant = 1; open = true })
            }
            if (variant == 0) {
                Box {
                    JButton("Show default popup", { open = !open })
                    JPopupMenu(entries, open, { open = false }, offset = IntOffset(0, 30))
                }
            } else {
                Box(Modifier.fillMaxWidth()) {
                    if (open) {
                        Column(
                            Modifier
                                .width(210.dp)
                                .background(Color(0xFF2F3337))
                                .border(1.dp, Color(0xFFBFBFBF))
                                .padding(vertical = 4.dp),
                        ) {
                            listOf("Cut", "Copy", "Paste", "Delete").forEach { label ->
                                JLabel(
                                    label,
                                    Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            status = "$label selected (dark)"
                                            open = false
                                        }
                                        .padding(horizontal = 12.dp, vertical = 5.dp),
                                    color = Color.White,
                                    fontWeight = null,
                                )
                            }
                            Box(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 3.dp).height(1.dp).background(Color(0xFFBFBFBF)))
                            JLabel(
                                "JCheckBoxMenuItem",
                                Modifier
                                    .fillMaxWidth()
                                    .clickable { status = "Checkbox toggled (dark)"; open = false }
                                    .padding(horizontal = 12.dp, vertical = 5.dp),
                                color = Color.White,
                                fontWeight = null,
                            )
                            JLabel(
                                "JRadioButtonMenuItem",
                                Modifier
                                    .fillMaxWidth()
                                    .clickable { status = "Radio selected (dark)"; open = false }
                                    .padding(horizontal = 12.dp, vertical = 5.dp),
                                color = Color.White,
                                fontWeight = null,
                            )
                        }
                    } else {
                        JButton("Show dark popup", { open = true })
                    }
                }
            }
            if (variant == 1) {
                JLabel(status, Modifier.padding(top = 4.dp), fontWeight = null)
            }
            HintText("The dark variant sets a dark background, a light border and white item foregrounds.")
        }
    }
}

@Composable
fun PopupMenuBlockLayerTip() {
    var rows by remember {
        mutableStateOf<List<List<String>>>(List(8) { index -> listOf("Name $index", index.toString(), "false") })
    }
    var selected by remember { mutableIntStateOf(0) }
    var locked by remember { mutableStateOf(false) }
    var popup by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("Input is active.") }
    ScrollableExample {
        DemoSection("Block popups and table input") {
            JCheckBox("Lock all (JScrollPane, JTable, JPopupMenu)", locked, {
                locked = it
                popup = false
                status = if (it) "Input locked." else "Input is active."
            })
            Box {
                JLayer(
                    modifier = Modifier.fillMaxWidth(),
                    content = {
                        JTable(
                            columns = listOf(
                                JTableColumn("String", width = 130.dp),
                                JTableColumn("Integer", width = 90.dp),
                                JTableColumn("Boolean"),
                            ),
                            rows = rows,
                            selectedRow = selected.takeIf { it in rows.indices },
                            onSelectedRowChange = {
                                if (!locked) {
                                    selected = it ?: -1
                                    status = if (it == null) "No selection" else "Selected row $it"
                                }
                            },
                        )
                    },
                    layer = {
                        if (locked) {
                            Box(
                                Modifier
                                    .matchParentSize()
                                    .clickable { status = "Click blocked by the layer." },
                            )
                        }
                    },
                )
            }
            Box {
                JButton("Table menu", { popup = !popup }, enabled = !locked)
                JPopupMenu(
                    entries = listOf(
                        JMenuItemModel.Action("add", {
                            rows = rows + listOf(listOf("Name ${rows.size}", rows.size.toString(), "false"))
                            if (rows.size == 1) selected = 0
                        }),
                        JMenuItemModel.Action("delete", {
                            if (selected in rows.indices) {
                                rows = rows.toMutableList().also { it.removeAt(selected) }
                                selected = selected.coerceAtMost(rows.lastIndex)
                                status = if (selected < 0) "No selection" else "Selected row $selected"
                            }
                        }, enabled = selected in rows.indices),
                    ),
                    visible = popup,
                    onDismissRequest = { popup = false },
                    offset = IntOffset(0, 30),
                )
            }
            OutputBox(status)
            HintText("A glass-pane layer consumes every mouse and key event while the lock is enabled.")
        }
    }
}

@Composable
private fun G15WidthMenu(label: String, width: Int, status: (String) -> Unit) {
    var open by remember { mutableStateOf(false) }
    Box {
        JButton(label, { open = !open })
        JPopupMenu(
            entries = listOf(
                JMenuItemModel.Action("Open", { status("Open from $label") }),
                JMenuItemModel.Action("Save", { status("Save from $label") }),
                JMenuItemModel.Separator,
                JMenuItemModel.Action("Exit", { status("Exit from $label") }),
            ),
            visible = open,
            onDismissRequest = { open = false },
            offset = IntOffset(0, 30),
            minWidth = width.dp,
        )
    }
}

@Composable
fun PopupMenuWidthTip() {
    var status by remember { mutableStateOf("Pick a menu.") }
    ScrollableExample {
        DemoSection("Popup menu width") {
            DemoRow {
                G15WidthMenu("Default", 140) { status = it }
                G15WidthMenu("Strut 200", 200) { status = it }
                G15WidthMenu("Preferred 200", 200) { status = it }
                G15WidthMenu("Html table 200", 200) { status = it }
            }
            OutputBox(status)
            HintText("Each menu enforces a different minimum width through a preferred-size hint.")
        }
    }
}

@Composable
fun PopupVolumeSliderTip() {
    val look = LocalSwingLookAndFeel.current
    var volume by remember { mutableIntStateOf(80) }
    var open by remember { mutableStateOf(false) }
    ScrollableExample {
        DemoSection("Volume popup") {
            Box {
                DemoRow {
                    JButton("Volume ${if (volume == 0) "(muted)" else "$volume%"}", { open = !open })
                    JCheckBox("Mute", volume == 0, { checked ->
                        if (checked) {
                            volume = 0
                        } else if (volume == 0) {
                            volume = 80
                        }
                    })
                }
                if (open) {
                    Box(
                        Modifier
                            .offset(x = 4.dp, y = 34.dp)
                            .background(look.colors.popupBackground)
                            .border(1.dp, look.colors.popupBorder)
                            .padding(8.dp),
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            JSlider(
                                volume,
                                { volume = it },
                                Modifier.height(130.dp).width(30.dp),
                                min = 0,
                                max = 100,
                                orientation = SwingOrientation.Vertical,
                            )
                            JLabel("$volume")
                        }
                    }
                }
            }
            Spacer(Modifier.height(150.dp))
            HintText("The vertical slider lives in the popup; the button label tracks the value and mute state.")
        }
    }
}

@Composable
fun PopupWithoutClickOnMenuTip() {
    val look = LocalSwingLookAndFeel.current
    val menus = listOf(
        "File" to listOf("Open", "Save", "Exit"),
        "Edit" to listOf("Undo", "Redo", "Cut", "Copy", "Paste"),
        "Test" to listOf("JMenuItem1", "JMenuItem2", "JMenuItem3"),
    )
    var openIndex by remember { mutableIntStateOf(-1) }
    var autoOpen by remember { mutableStateOf(true) }
    var status by remember { mutableStateOf("Hover a menu title.") }
    ScrollableExample {
        DemoSection("Hover opens menus") {
            Row {
                menus.forEachIndexed { index, pair ->
                    val source = remember { MutableInteractionSource() }
                    val hovered by source.collectIsHoveredAsState()
                    LaunchedEffect(hovered) {
                        if (hovered && autoOpen) openIndex = index
                    }
                    Box {
                        Box(
                            Modifier
                                .hoverable(source)
                                .clickable { openIndex = if (openIndex == index) -1 else index }
                                .background(if (openIndex == index) look.colors.menuSelectionBackground else Color.Transparent)
                                .padding(horizontal = 10.dp, vertical = 5.dp),
                        ) {
                            JLabel(pair.first)
                        }
                        JPopupMenu(
                            entries = pair.second.map { item ->
                                JMenuItemModel.Action(item, {
                                    status = "$item selected"
                                    openIndex = -1
                                })
                            },
                            visible = openIndex == index,
                            onDismissRequest = { openIndex = -1 },
                            offset = IntOffset(0, 28),
                            minWidth = 140.dp,
                        )
                    }
                }
            }
            JCheckBox("JMenu: hover (show popup automatically)", autoOpen, { autoOpen = it })
            OutputBox(status)
            HintText("With hover enabled, moving across the bar opens each menu without a click.")
        }
    }
}

@Composable
fun PreferencesTip() {
    var width by remember { mutableIntStateOf(320) }
    var height by remember { mutableIntStateOf(240) }
    var x by remember { mutableIntStateOf(200) }
    var y by remember { mutableIntStateOf(150) }
    var stored by remember { mutableStateOf("No preferences stored.") }
    var saved by remember { mutableStateOf<IntArray?>(null) }
    ScrollableExample {
        DemoSection("Preferences store") {
            DemoRow {
                JLabel("width:")
                JSpinner(width, { width = it }, min = 100, max = 1600, step = 10)
                JLabel("height:")
                JSpinner(height, { height = it }, min = 100, max = 1200, step = 10)
            }
            DemoRow {
                JLabel("x:")
                JSpinner(x, { x = it }, min = 0, max = 2000, step = 10)
                JLabel("y:")
                JSpinner(y, { y = it }, min = 0, max = 2000, step = 10)
            }
            DemoRow {
                JButton("Save", {
                    saved = intArrayOf(width, height, x, y)
                    stored = "xxx_dimw=$width, xxx_dimh=$height, xxx_locx=$x, xxx_locy=$y"
                })
                JButton("Read", {
                    val preferences = saved
                    if (preferences == null) {
                        stored = "No preferences stored."
                    } else {
                        width = preferences[0]
                        height = preferences[1]
                        x = preferences[2]
                        y = preferences[3]
                        stored = "Read xxx_dimw=$width, xxx_dimh=$height, xxx_locx=$x, xxx_locy=$y"
                    }
                })
                JButton("clear()", {
                    saved = null
                    stored = "No preferences stored."
                    width = 320
                    height = 240
                    x = 200
                    y = 150
                })
            }
            OutputBox(stored)
            HintText("Saving writes the current window geometry; clear() resets the preference node.")
        }
    }
}

@Composable
fun PreserveTopLevelSelectionTip() {
    val look = LocalSwingLookAndFeel.current
    val menus = listOf(
        "File" to listOf("Open", "Save", "Exit"),
        "Edit" to listOf("Undo", "Redo", "Cut", "Copy", "Paste"),
        "Test" to listOf("JMenuItem1", "JMenuItem2", "JMenuItem3"),
    )
    var preserve by remember { mutableStateOf(true) }
    var openIndex by remember { mutableIntStateOf(-1) }
    var lastMenu by remember { mutableIntStateOf(-1) }
    var status by remember { mutableStateOf("No menu command yet.") }
    ScrollableExample {
        DemoSection("Preserve top-level selection") {
            Row {
                menus.forEachIndexed { index, pair ->
                    Box {
                        Box(
                            Modifier
                                .clickable { openIndex = if (openIndex == index) -1 else index }
                                .background(
                                    when {
                                        openIndex == index -> look.colors.menuSelectionBackground
                                        preserve && lastMenu == index -> look.colors.menuHoverBackground
                                        else -> Color.Transparent
                                    },
                                )
                                .padding(horizontal = 10.dp, vertical = 5.dp),
                        ) {
                            JLabel(pair.first)
                        }
                        JPopupMenu(
                            entries = pair.second.map { item ->
                                JMenuItemModel.Action(item, {
                                    status = "$item selected"
                                    lastMenu = index
                                    if (!preserve) lastMenu = -1
                                    openIndex = -1
                                })
                            },
                            visible = openIndex == index,
                            onDismissRequest = { openIndex = -1 },
                            offset = IntOffset(0, 28),
                            minWidth = 140.dp,
                        )
                    }
                }
            }
            JCheckBox("Menu.preserveTopLevelSelection", preserve, {
                preserve = it
                if (!it) lastMenu = -1
            })
            OutputBox(status)
            HintText("When enabled, the last chosen menu keeps its selection tint after the popup closes.")
        }
    }
}

@Composable
fun PressAndHoldButtonTip() {
    val look = LocalSwingLookAndFeel.current
    val colors = listOf(
        "BLACK" to Color.Black,
        "BLUE" to Color(0xFF1565C0),
        "CYAN" to Color(0xFF00838F),
        "GREEN" to Color(0xFF2E7D32),
        "MAGENTA" to Color(0xFFAD1457),
        "ORANGE" to Color(0xFFEF6C00),
        "PINK" to Color(0xFFFFC0CB),
        "RED" to Color(0xFFD32F2F),
        "YELLOW" to Color(0xFFF9A825),
    )
    var open by remember { mutableStateOf(false) }
    var selected by remember { mutableIntStateOf(-1) }
    var status by remember { mutableStateOf("Press and hold the button for a moment.") }
    ScrollableExample {
        DemoSection("Press and hold button") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(look.colors.menuBarBackground)
                    .border(1.dp, look.colors.border)
                    .padding(4.dp),
            ) {
                Box(
                    modifier = Modifier
                        .background(look.colors.buttonBackground)
                        .border(1.dp, look.colors.buttonBorder)
                        .pointerInput(Unit) {
                            detectTapGestures(
                                onTap = { status = "Short click - no popup" },
                                onLongPress = {
                                    open = true
                                    status = "Press and hold - popup opened"
                                },
                            )
                        }
                        .padding(horizontal = 12.dp, vertical = 6.dp),
                ) {
                    JLabel("Hold me")
                }
            }
            if (open) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .background(look.colors.popupBackground)
                        .border(1.dp, look.colors.popupBorder)
                        .padding(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    colors.chunked(3).forEach { group ->
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            group.forEach { entry ->
                                val name = entry.first
                                val index = colors.indexOfFirst { it.first == name }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    ColorSwatch(entry.second, Modifier.size(12.dp))
                                    Spacer(Modifier.width(4.dp))
                                    JRadioButton(
                                        name,
                                        selected == index,
                                        {
                                            selected = index
                                            status = "Selected $name"
                                            open = false
                                        },
                                    )
                                }
                            }
                        }
                    }
                }
            }
            OutputBox(status)
            HintText("A short click is ignored; holding the button opens a grid of radio choices.")
        }
    }
}

@Composable
fun PreventChangingTabsByInputTip() {
    var selected by remember { mutableIntStateOf(0) }
    var locked by remember { mutableStateOf(true) }
    ScrollableExample {
        DemoSection("Disable tab input") {
            JCheckBox("Lock tab input", locked, { locked = it })
            JLayer(
                modifier = Modifier.fillMaxWidth(),
                content = {
                    JTabbedPane(
                        tabs = (0 until 4).map { index ->
                            JTab("Step$index", content = {
                                JLabel("Step$index page", Modifier.padding(16.dp))
                            })
                        },
                        selectedIndex = selected,
                        onSelectedIndexChange = { if (!locked) selected = it },
                    )
                },
                layer = {
                    if (locked) {
                        Box(
                            Modifier
                                .matchParentSize()
                                .clickable { },
                        )
                    }
                },
            )
            JButton("next", {
                selected = (selected + 1) % 4
            })
            OutputBox("Selected Step$selected; input ${if (locked) "locked" else "active"}")
            HintText("The layer blocks mouse and keyboard tab changes while the button still moves the selection.")
        }
    }
}

@Composable
fun PreventNodeExpandingTip() {
    val root = remember {
        JTreeNode(
            "Home",
            children = listOf(
                JTreeNode("Documents", children = listOf(JTreeNode("report.txt"))),
                JTreeNode(".config", children = listOf(JTreeNode("settings.xml"))),
                JTreeNode(".cache", children = listOf(JTreeNode("data.bin"))),
                JTreeNode("Downloads", children = listOf(JTreeNode("image.png"))),
            ),
        )
    }
    var expanded by remember { mutableStateOf(setOf(root, root.children.first())) }
    var status by remember { mutableStateOf("Hidden folders are vetoed by a will-expand listener.") }
    ScrollableExample {
        DemoSection("Veto node expanding") {
            JScrollPane(Modifier.fillMaxWidth().height(190.dp)) {
                JTree(
                    root = root,
                    expandedNodes = expanded,
                    onExpandedChange = { next ->
                        val added = next - expanded
                        val blocked = added.firstOrNull { it.label.startsWith(".") }
                        if (blocked != null) {
                            status = "Blocked expanding ${blocked.label}"
                        } else {
                            expanded = next
                            status = if (added.isEmpty()) "Collapsed a branch" else "Expanded ${added.first().label}"
                        }
                    },
                )
            }
            OutputBox(status)
            HintText("Folders whose names start with a dot cannot be expanded from the tree.")
        }
    }
}

@OptIn(androidx.compose.foundation.ExperimentalFoundationApi::class, androidx.compose.ui.ExperimentalComposeUiApi::class)
@Composable
private fun G15EditingCell(value: String, mode: Int, editable: Boolean, modifier: Modifier, onCommit: (String) -> Unit) {
    val colors = LocalSwingLookAndFeel.current.colors
    val cellFocus = remember { FocusRequester() }
    val editorFocus = remember { FocusRequester() }
    var focused by remember { mutableStateOf(false) }
    var draft by remember { mutableStateOf<TextFieldValue?>(null) }
    val input = draft
    fun commit() {
        val text = draft?.text ?: return
        draft = null
        if (text != value) onCommit(text)
    }
    Box(modifier.height(32.dp).border(1.dp, colors.tableGrid), contentAlignment = Alignment.CenterStart) {
        if (input == null) {
            JLabel(value, Modifier.fillMaxSize().focusRequester(cellFocus)
                .onFocusChanged { focused = it.isFocused }
                .onPreviewKeyEvent { event ->
                    if (!editable || mode == 4 || event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                    val code = event.utf16CodePoint
                    when {
                        event.key == Key.F2 -> draft = TextFieldValue(value, TextRange(0, value.length))
                        (mode == 0 || mode == 2) && !event.isCtrlPressed && !event.isMetaPressed && !event.isAltPressed &&
                            code in 32 until Char.MAX_VALUE.code && !code.toChar().isISOControl() ->
                            draft = TextFieldValue(code.toChar().toString(), TextRange(1))
                        else -> return@onPreviewKeyEvent false
                    }
                    true
                }
                .combinedClickable(onClick = { cellFocus.requestFocus() }, onDoubleClick = {
                    cellFocus.requestFocus()
                    if (editable && mode in 0..1) draft = TextFieldValue(value, TextRange(0, value.length))
                })
                .background(if (focused) colors.selectionBackground else colors.fieldBackground)
                .padding(4.dp), color = if (focused) colors.selectionForeground else colors.fieldForeground)
        } else {
            var editorFocused by remember { mutableStateOf(false) }
            TipTextField(input, { draft = it }, modifier = Modifier.onFocusChanged {
                if (editorFocused && !it.hasFocus) commit()
                editorFocused = it.hasFocus
            }, focusRequester = editorFocus, onKeyEvent = {
                if (it.type != KeyEventType.KeyDown) false else when (it.key) {
                    Key.Enter, Key.NumPadEnter -> { commit(); true }
                    Key.Escape -> { draft = null; true }
                    else -> false
                }
            })
            LaunchedEffect(Unit) { editorFocus.requestFocus() }
        }
    }
}

@Composable
fun PreventStartCellEditingTip() {
    var mode by remember { mutableIntStateOf(0) }
    var rows by remember {
        mutableStateOf(
            listOf(
                listOf("aaa", "12", "eee"),
                listOf("bbb", "5", "ggg"),
                listOf("CCC", "92", "fff"),
                listOf("DDD", "0", "hhh"),
            ),
        )
    }
    var status by remember { mutableStateOf("Double-click a cell to edit it.") }
    val modes = listOf(
        "default",
        "prevent KeyStroke autoStartsEdit",
        "prevent mouse from starting edit",
        "start cell editing only F2",
        "isCellEditable return false",
    )
    ScrollableExample {
        DemoSection("Prevent automatic cell editing") {
            modes.forEachIndexed { index, label ->
                JRadioButton(label, mode == index, {
                    mode = index
                    status = if (index == 4) {
                        "Cell editing disabled"
                    } else {
                        "Mode: $label"
                    }
                })
            }
            Column(Modifier.fillMaxWidth()) {
                Row(Modifier.fillMaxWidth().background(LocalSwingLookAndFeel.current.colors.tableHeaderBackground)) {
                    listOf("CellEditable:false", "Integer", "String").forEach { JLabel(it, Modifier.weight(1f).padding(4.dp)) }
                }
                rows.forEachIndexed { row, cells ->
                    Row(Modifier.fillMaxWidth()) {
                        cells.forEachIndexed { column, value ->
                            G15EditingCell(value, mode, column != 0, Modifier.weight(1f)) { text ->
                                val accepted = if (column == 1) text.trim().toIntOrNull()?.toString() else text
                                if (accepted == null) {
                                    status = "Invalid integer: $text"
                                } else {
                                    rows = rows.toMutableList().also { current ->
                                        current[row] = current[row].toMutableList().also { it[column] = accepted }
                                    }
                                    status = "Edited cell ($row,$column) = $accepted"
                                }
                            }
                        }
                    }
                }
            }
            OutputBox(status)
            HintText("Select a cell, then type, double-click or press F2. Enter commits and Escape cancels.")
        }
    }
}

@Composable
fun PreventToggleClickNodeExpandingTip() {
    val root = remember {
        JTreeNode(
            "Project",
            children = listOf(
                JTreeNode(
                    "MainPanel.java",
                    children = listOf(
                        JTreeNode("main(String[])"),
                        JTreeNode("createChildren(File, Node)"),
                        JTreeNode("createAndShowGui()"),
                    ),
                ),
                JTreeNode("README.md"),
                JTreeNode(
                    "src",
                    children = listOf(JTreeNode("MainPanel.java"), JTreeNode("WindowState.java")),
                ),
            ),
        )
    }
    var expanded by remember { mutableStateOf(setOf(root, root.children[2])) }
    var status by remember { mutableStateOf("File nodes do not toggle when clicked.") }
    val sourceFile = root.children.first()
    ScrollableExample {
        DemoSection("File node toggle") {
            JScrollPane(Modifier.fillMaxWidth().height(190.dp)) {
                JTree(
                    root = root,
                    expandedNodes = expanded,
                    onExpandedChange = { next ->
                        val added = next - expanded
                        val blocked = added.firstOrNull { it.label.endsWith(".java") || it.label.endsWith(".md") }
                        if (blocked != null) {
                            status = "Toggle click ignored for file ${blocked.label}"
                        } else {
                            expanded = next
                            status = if (added.isEmpty()) "Branch collapsed" else "Expanded ${added.first().label}"
                        }
                    },
                )
            }
            DemoRow {
                JButton("Expand MainPanel.java", {
                    expanded = expanded + sourceFile
                    status = "Expanded through a programmatic call"
                })
                JButton("Collapse all files", {
                    expanded = expanded.filterNot { it.label.endsWith(".java") || it.label.endsWith(".md") }.toSet()
                    status = "Collapsed all file nodes"
                })
            }
            OutputBox(status)
            HintText("Only directory nodes expand on click; files require the explicit button.")
        }
    }
}

@Composable
fun PreviewAccessoryTip() {
    val look = LocalSwingLookAndFeel.current
    val files = listOf("sunset.png", "ocean.png", "forest.png", "city.png")
    val tints = listOf(Color(0xFFEF6C00), Color(0xFF1565C0), Color(0xFF2E7D32), Color(0xFF37474F))
    var selected by remember { mutableIntStateOf(0) }
    ScrollableExample {
        DemoSection("File chooser preview accessory") {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(Modifier.width(170.dp)) {
                    JList(
                        items = files,
                        selectedIndices = setOf(selected),
                        onSelectionChange = { selected = it.firstOrNull() ?: selected },
                    )
                }
                Box(
                    Modifier
                        .width(190.dp)
                        .height(130.dp)
                        .background(look.colors.fieldBackground)
                        .border(1.dp, look.colors.fieldBorder),
                ) {
                    Canvas(Modifier.fillMaxSize().padding(6.dp)) {
                        val tint = tints[selected]
                        drawRect(tint.copy(alpha = 0.25f))
                        drawCircle(tint, radius = size.minDimension * 0.16f, center = Offset(size.width * 0.72f, size.height * 0.28f))
                        drawPath(
                            Path().apply {
                                moveTo(0f, size.height)
                                lineTo(size.width * 0.35f, size.height * 0.45f)
                                lineTo(size.width * 0.55f, size.height * 0.7f)
                                lineTo(size.width * 0.7f, size.height * 0.52f)
                                lineTo(size.width, size.height)
                                close()
                            },
                            tint.copy(alpha = 0.75f),
                        )
                    }
                    JLabel(
                        files[selected],
                        Modifier.align(Alignment.BottomStart).padding(6.dp),
                        fontSize = 10.sp,
                        fontWeight = null,
                    )
                }
            }
            OutputBox("Accessory preview for ${files[selected]}")
            HintText("Selecting a file updates the thumbnail panel exactly like a chooser accessory does.")
        }
    }
}

@Composable
fun PreviouslySelectedTabColorTip() {
    val look = LocalSwingLookAndFeel.current
    val titles = listOf("JTree", "JTextArea", "JTable", "JSplitPane")
    val accent = Color(0xFF00AAFF)
    var selected by remember { mutableIntStateOf(0) }
    var previous by remember { mutableIntStateOf(-1) }
    fun select(index: Int) {
        if (index != selected) {
            previous = selected
            selected = index
        }
    }
    ScrollableExample {
        DemoSection("Previous tab colour") {
            Row(verticalAlignment = Alignment.Bottom) {
                titles.forEachIndexed { index, title ->
                    val topColor = when {
                        index == selected -> accent
                        index == previous -> accent.copy(alpha = 0.28f)
                        else -> Color.Transparent
                    }
                    Column(
                        Modifier
                            .clickable { select(index) }
                            .background(if (index == selected) look.colors.tabSelectedBackground else look.colors.tabBackground)
                            .border(1.dp, look.colors.tabBorder)
                            .drawBehind { drawRect(topColor, size = Size(size.width, 3.dp.toPx())) }
                            .padding(top = 3.dp),
                    ) {
                        JLabel(title, Modifier.padding(horizontal = 10.dp, vertical = 5.dp))
                    }
                }
            }
            JPanel(Modifier.fillMaxWidth().height(90.dp)) {
                JLabel("${titles[selected]} content", Modifier.padding(12.dp))
            }
            OutputBox("selected=${titles[selected]}, previous=${if (previous >= 0) titles[previous] else "none"}")
            HintText("The active tab uses a solid top line; the previously selected one keeps a translucent line.")
        }
    }
}

@Composable
fun ProgressCircleTip() {
    val look = LocalSwingLookAndFeel.current
    var value by remember { mutableIntStateOf(45) }
    var clockwise by remember { mutableStateOf(true) }
    var running by remember { mutableStateOf(false) }
    val transition = rememberInfiniteTransition()
    val spin by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
    )
    LaunchedEffect(running) {
        while (running) {
            delay(60)
            value = (value + 1) % 101
        }
    }
    ScrollableExample {
        DemoSection("Circular progress") {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Canvas(Modifier.size(150.dp)) {
                    val stroke = 12.dp.toPx()
                    drawCircle(look.colors.progressTrack, radius = size.minDimension / 2 - stroke, style = Stroke(stroke))
                    if (running) {
                        val start = if (clockwise) spin - 90f else -spin - 90f
                        drawArc(
                            color = look.colors.progressBar,
                            startAngle = start,
                            sweepAngle = 90f,
                            useCenter = false,
                            style = Stroke(stroke, cap = androidx.compose.ui.graphics.StrokeCap.Round),
                        )
                    } else {
                        val sweep = 360f * value / 100f
                        drawArc(
                            color = look.colors.progressBar,
                            startAngle = -90f,
                            sweepAngle = if (clockwise) sweep else -sweep,
                            useCenter = false,
                            style = Stroke(stroke, cap = androidx.compose.ui.graphics.StrokeCap.Round),
                        )
                    }
                }
            }
            DemoRow {
                JCheckBox("Clockwise", clockwise, { clockwise = it })
                JButton(if (running) "Stop" else "Start", { running = !running })
                JLabel("$value%")
            }
            JSlider(value, { value = it })
            HintText("The arc uses the slider value when idle and an indeterminate rotating sweep while running.")
        }
    }
}

@Composable
fun ProgressComboBoxTip() {
    var loading by remember { mutableStateOf(false) }
    var progress by remember { mutableIntStateOf(0) }
    var items by remember { mutableStateOf(listOf("No items loaded")) }
    var index by remember { mutableIntStateOf(0) }
    LaunchedEffect(loading) {
        if (loading) {
            progress = 0
            while (progress < 100) {
                delay(50)
                progress += 4
            }
            items = List(8) { "Loaded item ${it + 1}" }
            index = 0
            loading = false
        }
    }
    ScrollableExample {
        DemoSection("Progress inside a combo box") {
            DemoRow {
                if (loading) {
                    JProgressBar(progress, Modifier.weight(1f))
                } else {
                    JComboBox(items, index, { index = it }, modifier = Modifier.weight(1f))
                }
                JButton("load", {
                    loading = true
                }, enabled = !loading)
            }
            OutputBox(if (loading) "Loading $progress%" else "Selected: ${items.getOrNull(index) ?: "none"}")
            HintText("The closed combo box is replaced by a progress bar while its model is loading.")
        }
    }
}

@Composable
fun ProgressMonitorTip() {
    var running by remember { mutableStateOf(false) }
    var progress by remember { mutableIntStateOf(0) }
    var note by remember { mutableStateOf("note") }
    var log by remember { mutableStateOf("Ready.") }
    LaunchedEffect(running) {
        if (running) {
            progress = 0
            while (running && progress < 100) {
                delay(60)
                progress += 2
                note = "Processing chunk ${progress / 10 + 1}"
            }
            if (running) {
                running = false
                log = "Done"
            }
        }
    }
    ScrollableExample {
        DemoSection("Progress monitor") {
            JProgressBar(progress, Modifier.fillMaxWidth(), stringPainted = true)
            DemoRow {
                JLabel("Note: $note", Modifier.weight(1f))
                JButton("run", { running = true; log = "Running..." }, enabled = !running)
                JButton("cancel", {
                    running = false
                    log = "Cancelled"
                }, enabled = running)
            }
            OutputBox(log)
            HintText("The note follows the simulated worker while the monitor reports progress.")
        }
    }
}

@Composable
fun ProgressMonitorInputStreamTip() {
    var loading by remember { mutableStateOf(false) }
    var progress by remember { mutableIntStateOf(0) }
    var content by remember { mutableStateOf("") }
    LaunchedEffect(loading) {
        if (loading) {
            progress = 0
            content = ""
            while (progress < 100) {
                delay(50)
                progress += 5
                content += "line ${progress / 5}: loaded ${progress * 12} bytes\n"
            }
            content += "EOF\n"
            loading = false
        }
    }
    ScrollableExample {
        DemoSection("Progress monitor input stream") {
            DemoRow {
                JProgressBar(progress, Modifier.weight(1f))
                JButton("Load", {
                    loading = true
                }, enabled = !loading)
            }
            JTextArea(content, {}, rows = 6, editable = false)
            HintText("Each chunk read from the simulated stream advances the monitor and appends a log line.")
        }
    }
}

@Composable
fun ProgressMonitorProgressTextTip() {
    var progress by remember { mutableIntStateOf(0) }
    var running by remember { mutableStateOf(false) }
    var useDefault by remember { mutableStateOf(false) }
    var progressText by remember { mutableStateOf("Title Progress...") }
    LaunchedEffect(running) {
        if (running) {
            progress = 0
            while (progress < 100) {
                delay(60)
                progress += 4
            }
            running = false
        }
    }
    val label = if (useDefault) "$progress%" else "$progressText $progress/100"
    ScrollableExample {
        DemoSection("Progress monitor progress text") {
            JProgressBar(
                progress,
                Modifier.fillMaxWidth(),
                stringPainted = true,
                string = label,
            )
            DemoRow {
                JCheckBox("Default", useDefault, { useDefault = it })
                JTextField(
                    progressText,
                    { progressText = it },
                    Modifier.weight(1f),
                    enabled = !useDefault,
                    placeholder = "ProgressMonitor.progressText",
                )
                JButton("run", { running = true }, enabled = !running)
            }
            OutputBox("Label: $label")
            HintText("The key ProgressMonitor.progressText overrides the progress string shown in the bar.")
        }
    }
}

@Composable
fun ProgressSplashScreenTip() {
    val look = LocalSwingLookAndFeel.current
    var loading by remember { mutableStateOf(true) }
    var progress by remember { mutableIntStateOf(0) }
    val root = remember {
        JTreeNode(
            "Root",
            children = listOf(
                JTreeNode("Colors", children = listOf(JTreeNode("red"), JTreeNode("green"))),
                JTreeNode("Shapes", children = listOf(JTreeNode("circle"), JTreeNode("square"))),
            ),
        )
    }
    LaunchedEffect(loading) {
        if (loading) {
            progress = 0
            while (progress < 100) {
                delay(30)
                progress += 3
            }
            loading = false
        }
    }
    ScrollableExample {
        DemoSection("Splash screen") {
            Box(Modifier.fillMaxWidth().height(220.dp).border(1.dp, look.colors.border)) {
                JScrollPane(Modifier.fillMaxSize()) {
                    JTree(root)
                }
                if (loading) {
                    Box(
                        Modifier
                            .matchParentSize()
                            .background(look.colors.background.copy(alpha = 0.97f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            JLabel("Splash", fontSize = 22.sp)
                            Spacer(Modifier.height(10.dp))
                            JLabel("Loading application...", fontWeight = null)
                            Spacer(Modifier.height(10.dp))
                            Box(Modifier.width(200.dp)) {
                                JProgressBar(progress, Modifier.fillMaxWidth())
                            }
                            Spacer(Modifier.height(6.dp))
                            JLabel("$progress%", fontWeight = null)
                        }
                    }
                }
            }
            JButton("Show splash again", {
                loading = true
            }, enabled = !loading)
            HintText("The modal splash covers the main content until its worker reports completion.")
        }
    }
}

@Composable
fun ProgressStringLayerTip() {
    var value by remember { mutableIntStateOf(40) }
    var running by remember { mutableStateOf(false) }
    LaunchedEffect(running) {
        if (running) {
            value = 0
            while (value < 100) {
                delay(50)
                value += 1
            }
            running = false
        }
    }
    ScrollableExample {
        DemoSection("Progress string overlay") {
            JProgressBar(
                value,
                Modifier.fillMaxWidth(),
                stringPainted = true,
                string = "$value/100",
            )
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalAlignment = Alignment.Bottom) {
                Box(Modifier.width(36.dp).height(140.dp)) {
                    JProgressBar(
                        value,
                        Modifier.fillMaxSize(),
                        orientation = SwingOrientation.Vertical,
                        stringPainted = true,
                        string = "$value",
                    )
                }
                Box(Modifier.width(36.dp).height(140.dp)) {
                    JProgressBar(
                        value,
                        Modifier.fillMaxSize(),
                        orientation = SwingOrientation.Vertical,
                    )
                    JLabel(
                        "$value/100",
                        Modifier.align(Alignment.BottomCenter).padding(bottom = 2.dp),
                        fontSize = 9.sp,
                        fontWeight = null,
                    )
                }
                Column {
                    JSlider(value, { value = it })
                    DemoRow {
                        JButton("Test", { running = true }, enabled = !running)
                        JLabel("$value%")
                    }
                }
            }
            HintText("The right bar draws its value as an overlay label instead of using the built-in string.")
        }
    }
}

@Composable
fun PropertyTableTip() {
    val look = LocalSwingLookAndFeel.current
    var rows by remember {
        mutableStateOf(
            listOf(
                listOf("String", "text"),
                listOf("Date", "2026/11/29"),
                listOf("Integer", "12"),
                listOf("Double", "3.45"),
                listOf("Boolean", "true"),
                listOf("Color", "RED"),
            ),
        )
    }
    var selected by remember { mutableIntStateOf(0) }
    val type = rows.getOrNull(selected)?.get(0).orEmpty()
    val value = rows.getOrNull(selected)?.get(1).orEmpty()

    fun update(newValue: String) {
        rows = rows.toMutableList().also { current ->
            current[selected] = current[selected].toMutableList().also { it[1] = newValue }
        }
    }

    ScrollableExample {
        DemoSection("Typed property table") {
            JTable(
                columns = listOf(JTableColumn("Type", width = 110.dp), JTableColumn("Value")),
                rows = rows,
                selectedRow = selected,
                onSelectedRowChange = { selected = it ?: selected },
            )
            when (type) {
                "Boolean" -> JCheckBox("Value", value == "true", { update(it.toString()) })
                "Integer" -> JSpinner(
                    value.toIntOrNull() ?: 0,
                    { update(it.toString()) },
                    min = 0,
                    max = 1000,
                )
                "Double" -> JTextField(value, { update(it) }, placeholder = "Double")
                "Color" -> Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(
                        "RED" to Color.Red,
                        "GREEN" to Color(0xFF2E7D32),
                        "BLUE" to Color(0xFF1565C0),
                        "BLACK" to Color.Black,
                    ).forEach { (name, color) ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier
                                .clickable { update(name) }
                                .padding(2.dp),
                        ) {
                            ColorSwatch(color, Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            JLabel(name, fontSize = 10.sp, fontWeight = null)
                        }
                    }
                }
                else -> JTextField(value, { update(it) }, placeholder = type)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                JLabel("Editor for $type:", Modifier.width(130.dp))
                Box(
                    Modifier
                        .background(look.colors.fieldBackground)
                        .border(1.dp, look.colors.fieldBorder)
                        .padding(horizontal = 6.dp, vertical = 3.dp),
                ) {
                    JLabel(value, fontWeight = null)
                }
            }
            OutputBox("Row $selected -> $type = $value")
            HintText("The value editor is chosen from the runtime type stored in the first column.")
        }
    }
}
