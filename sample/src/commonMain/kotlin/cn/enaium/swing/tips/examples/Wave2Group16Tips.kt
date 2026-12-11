package cn.enaium.swing.tips.examples

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.launch
import cn.enaium.swing.components.JButton
import cn.enaium.swing.components.JCheckBox
import cn.enaium.swing.components.JComboBox
import cn.enaium.swing.components.JDesktopPane
import cn.enaium.swing.components.JFileChooser
import cn.enaium.swing.components.JFileChooserFileSystem
import cn.enaium.swing.components.JFileChooserMode
import cn.enaium.swing.components.JFileEntry
import cn.enaium.swing.components.JLabel
import cn.enaium.swing.components.JList
import cn.enaium.swing.components.JMenuBar
import cn.enaium.swing.components.JMenuItemModel
import cn.enaium.swing.components.JMenuModel
import cn.enaium.swing.components.JProgressBar
import cn.enaium.swing.components.JRadioButton
import cn.enaium.swing.components.JScrollBar
import cn.enaium.swing.components.JScrollPane
import cn.enaium.swing.components.JSlider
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
import cn.enaium.swing.SwingSelectionMode
import cn.enaium.swing.theme.LocalSwingLookAndFeel
import cn.enaium.swing.tips.gallery.DemoRow
import cn.enaium.swing.tips.gallery.DemoSection
import cn.enaium.swing.tips.gallery.HintText
import cn.enaium.swing.tips.gallery.LabeledRow
import cn.enaium.swing.tips.gallery.OutputBox
import cn.enaium.swing.tips.gallery.ScrollableExample
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin
import kotlin.random.Random
import cn.enaium.swing.SwingOrientation
import cn.enaium.swing.SwingScrollBarPolicy

/** A tiny painter used to show custom radio-menu check icons. */
private class RadioMenuIcon(
    private val color: Color,
    private val round: Boolean,
) : Painter() {
    override val intrinsicSize: Size = Size(14f, 14f)

    override fun DrawScope.onDraw() {
        val stroke = 1.5.dp.toPx()
        if (round) {
            drawCircle(color, radius = size.minDimension / 2f - stroke)
            drawCircle(color, radius = size.minDimension / 4f)
        } else {
            drawRoundRect(
                color = color,
                topLeft = Offset(stroke, stroke),
                size = Size(size.width - stroke * 2f, size.height - stroke * 2f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(3.dp.toPx()),
                style = Stroke(stroke),
            )
            drawRoundRect(
                color = color,
                topLeft = Offset(size.width / 3f, size.height / 3f),
                size = Size(size.width / 3f, size.height / 3f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(1.5.dp.toPx()),
            )
        }
    }
}

@Composable
fun PrototypeDisplayValueTip() {
    val shortItems = remember { listOf("A", "BB", "CCC") }
    val longItems = remember { listOf("A", "A much longer prototype entry", "CCC") }
    val editableItems = remember { listOf("Editable", "Editable with a long value") }
    var prototype by remember { mutableStateOf(true) }
    var shortIndex by remember { mutableIntStateOf(0) }
    var longIndex by remember { mutableIntStateOf(0) }
    var editIndex by remember { mutableIntStateOf(0) }
    var editText by remember { mutableStateOf(editableItems[0]) }
    ScrollableExample {
        DemoSection("Prototype display value") {
            JCheckBox("Size to prototype", prototype, { prototype = it })
            LabeledRow("Natural width") {
                JComboBox(shortItems, shortIndex, { shortIndex = it })
                JLabel("items: A / BB / CCC")
            }
            LabeledRow("Prototype width") {
                JComboBox(
                    longItems,
                    longIndex,
                    { longIndex = it },
                    Modifier.width(if (prototype) 230.dp else 140.dp),
                )
            }
            LabeledRow("Editable") {
                JComboBox(
                    editableItems,
                    editIndex,
                    { editIndex = it },
                    Modifier.width(if (prototype) 230.dp else 140.dp),
                    editable = true,
                    text = editText,
                    onTextChange = { editText = it },
                )
            }
            HintText("A prototype value reserves the width of a sample entry; the checkbox collapses it to the natural size.")
        }
        OutputBox("Natural selection: ${shortItems[shortIndex]}\nPrototype selection: ${longItems[longIndex]}\nEditable text: $editText")
    }
}

@Composable
fun QuadrantRotateIconTip() {
    val look = LocalSwingLookAndFeel.current
    var quadrant by remember { mutableIntStateOf(1) }
    val angle by animateFloatAsState(quadrant * 90f, tween(220), label = "quadrant")
    ScrollableExample {
        DemoSection("Quadrant rotate icon") {
            DemoRow {
                listOf(0, 90, 180, 270).forEach { q ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Canvas(Modifier.size(56.dp)) {
                            rotate(q.toFloat()) {
                                val arrow = Path().apply {
                                    moveTo(size.width * 0.5f, size.height * 0.08f)
                                    lineTo(size.width * 0.88f, size.height * 0.48f)
                                    lineTo(size.width * 0.66f, size.height * 0.48f)
                                    lineTo(size.width * 0.66f, size.height * 0.9f)
                                    lineTo(size.width * 0.34f, size.height * 0.9f)
                                    lineTo(size.width * 0.34f, size.height * 0.48f)
                                    lineTo(size.width * 0.12f, size.height * 0.48f)
                                    close()
                                }
                                drawPath(arrow, look.colors.icon)
                            }
                        }
                        JLabel("$q°", fontSize = 10.sp)
                    }
                }
            }
            DemoRow {
                JButton("0°", { quadrant = 0 })
                JButton("90°", { quadrant = 1 })
                JButton("180°", { quadrant = 2 })
                JButton("270°", { quadrant = 3 })
            }
            Canvas(Modifier.size(140.dp)) {
                rotate(angle) {
                    val arrow = Path().apply {
                        moveTo(size.width * 0.5f, size.height * 0.08f)
                        lineTo(size.width * 0.88f, size.height * 0.48f)
                        lineTo(size.width * 0.66f, size.height * 0.48f)
                        lineTo(size.width * 0.66f, size.height * 0.9f)
                        lineTo(size.width * 0.34f, size.height * 0.9f)
                        lineTo(size.width * 0.34f, size.height * 0.48f)
                        lineTo(size.width * 0.12f, size.height * 0.48f)
                        close()
                    }
                    drawPath(arrow, look.colors.accent)
                }
            }
            HintText("Icons are transformed by quarter turns; translation is folded into the transform so the icon stays centred.")
        }
    }
}

@Composable
fun RadarChartTip() {
    val look = LocalSwingLookAndFeel.current
    var sides by remember { mutableIntStateOf(6) }
    val series = remember {
        mutableStateListOf(
            listOf(0.9f, 0.6f, 0.75f, 0.5f, 0.85f, 0.55f, 0.7f, 0.6f, 0.8f, 0.5f, 0.65f, 0.7f),
            listOf(0.5f, 0.8f, 0.4f, 0.9f, 0.55f, 0.7f, 0.45f, 0.8f, 0.5f, 0.75f, 0.6f, 0.4f),
            listOf(0.7f, 0.45f, 0.9f, 0.6f, 0.5f, 0.85f, 0.55f, 0.4f, 0.7f, 0.6f, 0.8f, 0.5f),
        )
    }
    var grid by remember { mutableIntStateOf(0) }
    val colors = listOf(look.colors.accent, look.colors.success, look.colors.warning)
    ScrollableExample {
        DemoSection("Radar chart") {
            Canvas(Modifier.fillMaxWidth().height(240.dp)) {
                val center = Offset(size.width / 2f, size.height / 2f)
                val radius = size.minDimension / 2f - 18.dp.toPx()
                fun point(index: Int, factor: Float): Offset {
                    val a = -PI / 2 + index * 2 * PI / sides
                    return Offset(
                        center.x + (cos(a) * radius * factor).toFloat(),
                        center.y + (sin(a) * radius * factor).toFloat(),
                    )
                }
                if (grid != 2) {
                    listOf(0.25f, 0.5f, 0.75f, 1f).forEach { level ->
                        if (grid == 0) {
                            val path = Path()
                            repeat(sides) { i ->
                                val p = point(i, level)
                                if (i == 0) path.moveTo(p.x, p.y) else path.lineTo(p.x, p.y)
                            }
                            path.close()
                            drawPath(path, look.colors.tableGrid, style = Stroke(1.dp.toPx()))
                        } else {
                            drawCircle(
                                color = look.colors.tableGrid,
                                radius = radius * level,
                                center = center,
                                style = Stroke(1.dp.toPx()),
                            )
                        }
                    }
                    repeat(sides) { i ->
                        drawLine(look.colors.tableGrid, center, point(i, 1f), 1.dp.toPx())
                    }
                }
                series.forEachIndexed { seriesIndex, values ->
                    val path = Path()
                    repeat(sides) { i ->
                        val p = point(i, values[i % values.size])
                        if (i == 0) path.moveTo(p.x, p.y) else path.lineTo(p.x, p.y)
                    }
                    path.close()
                    drawPath(path, colors[seriesIndex % colors.size].copy(alpha = 0.18f))
                    drawPath(path, colors[seriesIndex % colors.size], style = Stroke(2.dp.toPx()))
                }
            }
            DemoRow {
                JButton("− sides", { sides-- }, enabled = sides > 3)
                JLabel("$sides sides")
                JButton("+ sides", { sides++ }, enabled = sides < 12)
                JButton("Grid", { grid = (grid + 1) % 3 })
                JLabel(listOf("polygons", "circles", "none")[grid])
            }
            DemoRow {
                JButton("Add series", {
                    series.add(List(12) { Random.nextFloat() * 0.7f + 0.25f })
                }, enabled = series.size < 5)
                JButton("Remove", { series.removeAt(series.lastIndex) }, enabled = series.size > 1)
                JButton("Randomize", {
                    for (i in series.indices) series[i] = List(12) { Random.nextFloat() * 0.7f + 0.25f }
                })
            }
            HintText("A path is built from one value per axis; grid rings and spokes are separate paths.")
        }
    }
}

@Composable
private fun GlowButton(label: String, onClick: () -> Unit) {
    val look = LocalSwingLookAndFeel.current
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    val pressed by interaction.collectIsPressedAsState()
    val glow by animateFloatAsState(
        targetValue = if (pressed) 1f else if (hovered) 0.72f else 0f,
        animationSpec = tween(180),
        label = "glow",
    )
    Box(
        modifier = Modifier
            .size(170.dp, 48.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(interactionSource = interaction, indication = null) { onClick() },
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.fillMaxSize()) {
            drawRoundRect(
                brush = Brush.radialGradient(
                    colors = listOf(look.colors.accent.copy(alpha = 0.15f + glow * 0.75f), look.colors.accent.copy(alpha = 0.05f)),
                    center = Offset(size.width / 2f, size.height / 2f),
                    radius = size.minDimension * (0.35f + glow * 0.9f),
                ),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(14.dp.toPx()),
            )
            drawRoundRect(
                color = look.colors.accent.copy(alpha = 0.5f + glow * 0.5f),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(14.dp.toPx()),
                style = Stroke(1.dp.toPx()),
            )
        }
        BasicText(label, style = TextStyle(color = look.colors.foreground, fontSize = 14.sp, fontWeight = FontWeight.Medium))
    }
}

@Composable
fun RadialGradientButtonTip() {
    var clicks by remember { mutableIntStateOf(0) }
    ScrollableExample {
        DemoSection("Radial gradient button") {
            DemoRow {
                GlowButton("Primary", { clicks++ })
                GlowButton("Secondary", { clicks++ })
            }
            HintText("A radial gradient is clipped to the rounded button; its radius animates while the pointer is over the button.")
        }
        OutputBox("Clicks: $clicks")
    }
}

@Composable
fun RadioButtonCellEditorTip() {
    val names = remember { mutableStateListOf("Alice", "Bob", "Carol", "Dave") }
    var selected by remember { mutableIntStateOf(0) }
    ScrollableExample {
        DemoSection("Radio button cell editor") {
            val colors = LocalSwingLookAndFeel.current.colors
            Column(Modifier.fillMaxWidth().border(1.dp, colors.tableGrid)) {
                Row(Modifier.fillMaxWidth().background(colors.tableHeaderBackground).padding(4.dp)) {
                    JLabel("Name", Modifier.weight(1f))
                    JLabel("Choice", Modifier.width(90.dp))
                }
                names.forEachIndexed { index, name ->
                    Row(Modifier.fillMaxWidth().padding(4.dp), verticalAlignment = Alignment.CenterVertically) {
                        JTextField(name, { names[index] = it }, Modifier.weight(1f))
                        JRadioButton("Select", selected == index, { selected = index }, Modifier.width(90.dp), toolTipText = "Select $name")
                    }
                }
            }
            HintText("Selecting a radio button clears the choice in the previously selected row.")
        }
        OutputBox("Selected row: ${names[selected]}")
    }
}

@Composable
fun RadioButtonMenuItemIconTip() {
    val look = LocalSwingLookAndFeel.current
    var choice by remember { mutableStateOf("Rounded rect") }
    val options = remember { listOf("Rounded rect", "Filled oval", "Default") }
    val menus = remember(choice) {
        listOf(
            JMenuModel(
                "Options",
                options.map { option ->
                    JMenuItemModel.Radio(
                        text = option,
                        checked = option == choice,
                        onClick = { choice = option },
                        icon = when (option) {
                            "Rounded rect" -> RadioMenuIcon(look.colors.accent, round = false)
                            "Filled oval" -> RadioMenuIcon(look.colors.success, round = true)
                            else -> null
                        },
                    )
                },
            ),
        )
    }
    ScrollableExample {
        DemoSection("Radio button menu item icons") {
            JMenuBar(menus)
            HintText("Each radio menu item supplies its own check-icon painter: a rounded rectangle, a filled oval, or the theme default.")
        }
        OutputBox("Menu choice: $choice")
    }
}

@Composable
fun RadioButtonSelectedBorderTip() {
    val look = LocalSwingLookAndFeel.current
    var selected by remember { mutableIntStateOf(0) }
    val labels = remember { listOf("Sun", "Leaf", "Wave") }
    val colors = listOf(look.colors.warning, look.colors.success, look.colors.accent)
    ScrollableExample {
        DemoSection("Selected radio border") {
            DemoRow {
                labels.forEachIndexed { index, label ->
                    val isSelected = index == selected
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            Modifier
                                .size(64.dp)
                                .clickable { selected = index },
                        ) {
                            Canvas(Modifier.fillMaxSize()) {
                                val inset = 7.dp.toPx()
                                drawRoundRect(
                                    color = colors[index].copy(alpha = 0.35f),
                                    topLeft = Offset(inset, inset),
                                    size = Size(size.width - inset * 2, size.height - inset * 2),
                                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(6.dp.toPx()),
                                )
                                drawCircle(colors[index], size.minDimension * 0.22f, Offset(size.width / 2f, size.height / 2f))
                                if (isSelected) {
                                    drawRoundRect(
                                        color = look.colors.accent,
                                        topLeft = Offset(1.dp.toPx(), 1.dp.toPx()),
                                        size = Size(size.width - 2.dp.toPx(), size.height - 2.dp.toPx()),
                                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(7.dp.toPx()),
                                        style = Stroke(2.dp.toPx()),
                                    )
                                    val corner = Path().apply {
                                        moveTo(size.width, 0f)
                                        lineTo(size.width, 18.dp.toPx())
                                        lineTo(size.width - 18.dp.toPx(), 0f)
                                        close()
                                    }
                                    drawPath(corner, look.colors.accent)
                                    drawLine(
                                        color = Color.White,
                                        start = Offset(size.width - 12.dp.toPx(), 4.dp.toPx()),
                                        end = Offset(size.width - 9.dp.toPx(), 7.dp.toPx()),
                                        strokeWidth = 1.5.dp.toPx(),
                                    )
                                    drawLine(
                                        color = Color.White,
                                        start = Offset(size.width - 9.dp.toPx(), 7.dp.toPx()),
                                        end = Offset(size.width - 4.dp.toPx(), 2.dp.toPx()),
                                        strokeWidth = 1.5.dp.toPx(),
                                    )
                                }
                            }
                        }
                        JLabel(label, fontSize = 11.sp)
                    }
                }
            }
            HintText("The selected icon paints a coloured border, a corner triangle and a check mark on top of the base icon.")
        }
        OutputBox("Selected: ${labels[selected]}")
    }
}

@Composable
fun RadioButtonTextColorTip() {
    val look = LocalSwingLookAndFeel.current
    var selected by remember { mutableStateOf("Normal") }
    var stateColors by remember { mutableStateOf(true) }
    val options = remember { listOf("Normal", "Warning", "Critical") }
    ScrollableExample {
        DemoSection("Radio button text colour") {
            JCheckBox("Use state colours", stateColors, { stateColors = it })
            options.forEach { option ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    JRadioButton(option, selected == option, { if (it) selected = option })
                    Spacer(Modifier.width(10.dp))
                    JLabel(
                        text = when {
                            !stateColors -> option
                            selected == option -> "selected — red"
                            else -> "idle — normal"
                        },
                        color = when {
                            !stateColors -> look.colors.foreground
                            selected == option -> look.colors.error
                            else -> look.colors.success
                        },
                    )
                }
            }
            HintText("The label paired with each radio button switches its foreground colour with the selection state.")
        }
        OutputBox("Selected option: $selected")
    }
}

@Composable
fun RadioButtonsInTableCellTip() {
    val names = remember { listOf("Q1", "Q2", "Q3", "Q4") }
    var selectedRow by remember { mutableIntStateOf(0) }
    val answers = remember { mutableStateListOf("A", "B", "A", "C") }
    val choices = remember { listOf("A", "B", "C") }
    val rows = names.mapIndexed { index, name -> listOf(name, answers[index]) }
    ScrollableExample {
        DemoSection("Radio buttons in a table cell") {
            JTable(
                columns = remember { listOf(JTableColumn("Question"), JTableColumn("Answer", width = 90.dp)) },
                rows = rows,
                selectedRow = selectedRow,
                onSelectedRowChange = { row -> if (row != null) selectedRow = row },
            )
            DemoRow {
                choices.forEach { choice ->
                    JRadioButton(
                        choice,
                        answers[selectedRow] == choice,
                        { checked -> if (checked) answers[selectedRow] = choice },
                    )
                }
            }
            HintText("The radio row edits the answer of the currently selected table row.")
        }
        OutputBox(names.indices.joinToString("  ") { "${names[it]}=${answers[it]}" })
    }
}

@Composable
fun RadioButtonsLabelAlignmentTip() {
    var aligned by remember { mutableStateOf(true) }
    val rows = remember { listOf("Name", "Department", "Location") }
    var selected by remember { mutableIntStateOf(0) }
    ScrollableExample {
        DemoSection("Radio buttons label alignment") {
            JCheckBox("Align labels to the radio text", aligned, { aligned = it })
            rows.forEachIndexed { index, label ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    JRadioButton(label, selected == index, { if (it) selected = index })
                    Spacer(Modifier.width(if (aligned) 0.dp else (4 + index * 6).dp))
                    JLabel("label $index", fontSize = 11.sp)
                }
            }
            HintText("Labels are inset by the radio icon width plus icon-text gap so every label starts on the same column.")
        }
        OutputBox("Focused setting: ${rows[selected]}")
    }
}

@Composable
fun RandomDissolveTip() {
    val look = LocalSwingLookAndFeel.current
    val thresholds = remember { List(12 * 8) { Random.nextFloat() } }
    var stage by remember { mutableIntStateOf(16) }
    var running by remember { mutableStateOf(false) }
    var targetSecond by remember { mutableStateOf(true) }
    LaunchedEffect(running) {
        if (!running) return@LaunchedEffect
        stage = 0
        repeat(16) { step ->
            kotlinx.coroutines.delay(45)
            stage = step + 1
        }
        running = false
    }
    ScrollableExample {
        DemoSection("Random dissolve") {
            Canvas(
                Modifier
                    .fillMaxWidth()
                    .height(190.dp)
                    .border(1.dp, look.colors.border),
            ) {
                val cellW = size.width / 12f
                val cellH = size.height / 8f
                for (row in 0 until 8) {
                    for (col in 0 until 12) {
                        val index = row * 12 + col
                        val revealed = thresholds[index] < stage / 16f
                        val firstImage = Color(
                            red = 0.85f,
                            green = 0.35f + col / 24f,
                            blue = 0.2f + row / 16f,
                        )
                        val secondImage = Color(
                            red = 0.15f + col / 18f,
                            green = 0.35f + row / 24f,
                            blue = 0.75f,
                        )
                        val target = if (targetSecond) secondImage else firstImage
                        val previous = if (targetSecond) firstImage else secondImage
                        val color = if (revealed) target else previous
                        drawRect(color, Offset(col * cellW, row * cellH), Size(cellW + 0.5f, cellH + 0.5f))
                    }
                }
            }
            DemoRow {
                JButton("Change", {
                    targetSecond = !targetSecond
                    stage = 0
                    running = true
                }, enabled = !running)
                JLabel("stage $stage / 16 · target ${if (targetSecond) "B" else "A"}")
            }
            HintText("Pixels are revealed in 16 random batches, dissolving from the current image into the other one.")
        }
    }
}

@Composable
fun RangeSliderTip() {
    val look = LocalSwingLookAndFeel.current
    var low by remember { mutableIntStateOf(25) }
    var high by remember { mutableIntStateOf(75) }
    ScrollableExample {
        DemoSection("Range slider") {
            Canvas(Modifier.fillMaxWidth().height(54.dp)) {
                val padding = 12.dp.toPx()
                val trackY = size.height / 2f
                val usable = size.width - padding * 2
                drawLine(look.colors.sliderTrack, Offset(padding, trackY), Offset(size.width - padding, trackY), 6.dp.toPx())
                drawLine(
                    look.colors.accent,
                    Offset(padding + usable * low / 100f, trackY),
                    Offset(padding + usable * high / 100f, trackY),
                    10.dp.toPx(),
                )
                for (tick in 0..10) {
                    val x = padding + usable * tick / 10f
                    drawLine(look.colors.controlShadow, Offset(x, trackY + 10.dp.toPx()), Offset(x, trackY + 15.dp.toPx()), 1.dp.toPx())
                }
                listOf(low, high).forEach { value ->
                    val x = padding + usable * value / 100f
                    val triangle = Path().apply {
                        moveTo(x - 8.dp.toPx(), trackY - 16.dp.toPx())
                        lineTo(x + 8.dp.toPx(), trackY - 16.dp.toPx())
                        lineTo(x, trackY - 4.dp.toPx())
                        close()
                    }
                    drawPath(triangle, look.colors.sliderThumbBorder)
                }
            }
            LabeledRow("Lower bound") {
                JSlider(low, { low = it.coerceAtMost(high) }, min = 0, max = 100, paintTicks = true, majorTickSpacing = 25)
            }
            LabeledRow("Upper bound") {
                JSlider(high, { high = it.coerceAtLeast(low) }, min = 0, max = 100, paintTicks = true, majorTickSpacing = 25)
            }
            HintText("Two sliders share one range; each handle clamps to the other and the selected span is painted on the custom bar.")
        }
        OutputBox("Range: $low – $high  (span ${high - low})")
    }
}

@Composable
private fun StarRow(value: Int, color: Color, onChange: (Int) -> Unit) {
    var hover by remember { mutableIntStateOf(0) }
    Row {
        (1..5).forEach { star ->
            val filled = star <= (if (hover > 0) hover else value)
            BasicText(
                text = if (filled) "★" else "☆",
                modifier = Modifier
                    .clickable { onChange(if (star == value) 0 else star) }
                    .pointerInput(star) {
                        awaitPointerEventScope {
                            while (true) {
                                when (awaitPointerEvent().type) {
                                    PointerEventType.Enter -> hover = star
                                    PointerEventType.Exit -> if (hover == star) hover = 0
                                    else -> {}
                                }
                            }
                        }
                    },
                style = TextStyle(
                    fontSize = 24.sp,
                    color = if (filled) color else Color(0xFFB0B0B0),
                ),
            )
        }
    }
}

@Composable
fun RatingLabelTip() {
    val look = LocalSwingLookAndFeel.current
    val ratings = remember { mutableStateListOf(3, 0, 5, 2) }
    val labels = remember { listOf("Speed", "Quality", "Support", "Value") }
    val colors = listOf(look.colors.warning, look.colors.success, look.colors.accent, look.colors.error)
    ScrollableExample {
        DemoSection("Rating label") {
            labels.forEachIndexed { index, label ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(Modifier.width(80.dp)) { JLabel(label) }
                    StarRow(ratings[index], colors[index]) { rating -> ratings[index] = rating }
                    Spacer(Modifier.width(8.dp))
                    JLabel(if (ratings[index] == 0) "not rated" else "${ratings[index]}/5", fontSize = 11.sp)
                }
            }
            DemoRow {
                JButton("Clear ratings", { for (i in ratings.indices) ratings[i] = 0 })
            }
            HintText("Hover highlights stars up to the pointer; clicking the same star again clears that row.")
        }
        OutputBox(labels.mapIndexed { index, label -> "$label: ${ratings[index]}/5" }.joinToString("\n"))
    }
}

private fun g16FileSystem(): JFileChooserFileSystem = MemoryFileChooserFileSystem(
    homePath = "Documents",
    entries = listOf(
        JFileEntry("Projects", "Documents/Projects", isDirectory = true),
        JFileEntry("README.md", "Documents/README.md", size = 2840),
        JFileEntry("LICENSE", "Documents/LICENSE", size = 1068),
        JFileEntry("SwingKMP", "Documents/Projects/SwingKMP", isDirectory = true),
        JFileEntry("Main.kt", "Documents/Projects/SwingKMP/Main.kt", size = 1280),
    ),
)

@Composable
fun ReadOnlyFileChooserTip() {
    val fileSystem = remember { g16FileSystem() }
    var visible by remember { mutableStateOf(false) }
    var readOnly by remember { mutableStateOf(true) }
    var result by remember { mutableStateOf("No file selected.") }
    ScrollableExample {
        DemoSection("Read-only file chooser") {
            DemoRow {
                JButton("Open read-only…", {
                    readOnly = true
                    visible = true
                })
                JButton("Open read/write…", {
                    readOnly = false
                    visible = true
                })
            }
            HintText("The read-only chooser hides rename and delete affordances while the normal chooser keeps them available.")
        }
        OutputBox(result)
    }
    JFileChooser(
        visible = visible,
        fileSystem = fileSystem,
        onDismissRequest = { visible = false },
        onApprove = { entries ->
            visible = false
            val prefix = if (readOnly) "read-only" else "read/write"
            result = "$prefix: " + (entries.firstOrNull()?.path ?: "nothing selected")
        },
        title = if (readOnly) "Open (read-only)" else "Open",
        mode = JFileChooserMode.Open,
    )
}

@Composable
fun RearrangeOrderOfPanelsTip() {
    val panels = remember { mutableStateListOf("Summary", "Details", "Attachments", "History") }

    fun move(index: Int, delta: Int) {
        val target = index + delta
        if (target !in panels.indices) return
        val value = panels.removeAt(index)
        panels.add(target, value)
    }

    ScrollableExample {
        DemoSection("Rearrange order of panels") {
            panels.forEachIndexed { index, name ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .border(1.dp, LocalSwingLookAndFeel.current.colors.border)
                        .padding(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    BasicText("≡", style = TextStyle(color = LocalSwingLookAndFeel.current.colors.disabledForeground, fontSize = 16.sp))
                    Spacer(Modifier.width(10.dp))
                    JLabel(name, Modifier.weight(1f))
                    JButton("↑", { move(index, -1) }, enabled = index > 0, minWidth = 30.dp)
                    Spacer(Modifier.width(4.dp))
                    JButton("↓", { move(index, 1) }, enabled = index < panels.lastIndex, minWidth = 30.dp)
                }
            }
            HintText("Grip handles reorder the stack; the buttons perform the same move without a drag gesture.")
        }
        OutputBox(panels.joinToString("  →  "))
    }
}

@Composable
fun RearrangeToolBarIconTip() {
    val items = remember { mutableStateListOf("Cut", "Copy", "Paste", "Undo") }
    var selected by remember { mutableIntStateOf(0) }

    fun move(delta: Int) {
        val target = selected + delta
        if (target !in items.indices) return
        val value = items.removeAt(selected)
        items.add(target, value)
        selected = target
    }

    ScrollableExample {
        DemoSection("Rearrange toolbar icons") {
            JToolBar {
                items.forEachIndexed { index, item ->
                    JButton(
                        item,
                        { selected = index },
                        isDefault = index == selected,
                        toolTipText = "Select $item",
                    )
                    Spacer(Modifier.width(4.dp))
                }
            }
            DemoRow {
                JButton("Move left", { move(-1) }, enabled = selected > 0)
                JButton("Move right", { move(1) }, enabled = selected < items.lastIndex)
            }
            HintText("The selected toolbar button is moved past its neighbour; a real implementation draws a translucent ghost while dragging.")
        }
        OutputBox("Selected: ${items[selected]}\nOrder: ${items.joinToString(" | ")}")
    }
}

@Composable
fun RecursiveFileSearchTip() {
    val allFiles = remember {
        listOf(
            "Documents/README.md",
            "Documents/LICENSE",
            "Documents/Projects/SwingKMP/Main.kt",
            "Documents/Projects/SwingKMP/ui/Theme.kt",
            "Documents/Projects/Kotlin/Main.kt",
            "Documents/Projects/Kotlin/notes.md",
            "Documents/Images/logo.png",
            "Documents/Images/icons/save.png",
        )
    }
    var query by remember { mutableStateOf(".kt") }
    var recursive by remember { mutableStateOf(true) }
    var searching by remember { mutableStateOf(false) }
    var progress by remember { mutableIntStateOf(0) }
    var results by remember { mutableStateOf<List<String>>(emptyList()) }
    var message by remember { mutableStateOf("Run a search to list files.") }
    LaunchedEffect(searching) {
        if (!searching) return@LaunchedEffect
        progress = 0
        repeat(10) { step ->
            kotlinx.coroutines.delay(40)
            progress = (step + 1) * 10
        }
        if (searching) {
            val depthLimit = if (recursive) Int.MAX_VALUE else 1
            results = allFiles.filter { path ->
                path.contains(query, ignoreCase = true) && path.count { it == '/' } <= depthLimit
            }
            message = if (results.isEmpty()) "No matches." else "${results.size} file(s) found."
            searching = false
        }
    }
    ScrollableExample {
        DemoSection("Recursive file search") {
            DemoRow {
                JTextField(query, { query = it }, Modifier.width(220.dp), placeholder = "File name or fragment")
                JCheckBox("Include subfolders", recursive, { recursive = it })
            }
            DemoRow {
                JButton("Search", {
                    results = emptyList()
                    message = "Searching…"
                    searching = true
                }, enabled = !searching)
                JButton("Cancel", {
                    searching = false
                    message = "Search cancelled."
                }, enabled = searching)
            }
            JProgressBar(progress, Modifier.fillMaxWidth(), stringPainted = true, string = "$progress%")
            HintText("The walk publishes matches in batches while a progress bar tracks the traversal.")
        }
        OutputBox(message + if (results.isEmpty()) "" else "\n" + results.joinToString("\n"))
    }
}

@Composable
fun RegexDateFilterTip() {
    val rows = remember {
        listOf(
            listOf("2024-01-12", "Planning"),
            listOf("2024-02-03", "Review"),
            listOf("2024-03-19", "Release"),
            listOf("2023-12-24", "Retrospective"),
            listOf("2024-04-01", "Patch"),
        )
    }
    var regex by remember { mutableStateOf("2024-0[1-3]") }
    var error by remember { mutableStateOf<String?>(null) }
    val filtered = remember(regex, error) {
        if (error != null) emptyList()
        else rows.filter { it.first().contains(Regex(regex.ifBlank { ".*" })) }
    }
    ScrollableExample {
        DemoSection("Regex date filter") {
            LabeledRow("Regex") {
                JTextField(
                    regex,
                    {
                        regex = it
                        error = try {
                            Regex(it.ifBlank { ".*" })
                            null
                        } catch (e: Exception) {
                            "Invalid regex: ${e.message}"
                        }
                    },
                    Modifier.width(240.dp),
                )
                JButton("Reset", {
                    regex = ".*"
                    error = null
                })
            }
            JTable(
                columns = remember { listOf(JTableColumn("Date", width = 130.dp), JTableColumn("Event")) },
                rows = filtered,
            )
            error?.let { JLabel(it, color = LocalSwingLookAndFeel.current.colors.error) }
            HintText("A custom row filter formats the date column before matching, so patterns apply to the displayed value.")
        }
        OutputBox("${filtered.size} of ${rows.size} rows shown")
    }
}

@Composable
fun RegisterFontTip() {
    val look = LocalSwingLookAndFeel.current
    val families = remember { listOf("Sans serif", "Serif", "Monospace") }
    var family by remember { mutableIntStateOf(0) }
    var size by remember { mutableIntStateOf(18) }
    var bold by remember { mutableStateOf(false) }
    val fontFamily = when (family) {
        0 -> FontFamily.SansSerif
        1 -> FontFamily.Serif
        else -> FontFamily.Monospace
    }
    val style = TextStyle(
        fontFamily = fontFamily,
        fontSize = size.sp,
        fontWeight = if (bold) FontWeight.Bold else FontWeight.Normal,
        color = look.colors.foreground,
    )
    ScrollableExample {
        DemoSection("Register font") {
            LabeledRow("Family") {
                JComboBox(families, family, { family = it }, Modifier.width(150.dp))
            }
            LabeledRow("Size") {
                JSlider(size, { size = it }, min = 10, max = 32, paintTicks = true, majorTickSpacing = 4)
                JLabel("${size}pt")
            }
            JCheckBox("Bold", bold, { bold = it })
            Box(
                Modifier
                    .fillMaxWidth()
                    .background(look.colors.fieldBackground)
                    .border(1.dp, look.colors.fieldBorder)
                    .padding(12.dp),
            ) {
                BasicText("The quick brown fox jumps over the lazy dog", style = style)
            }
            HintText("The chosen family, size and weight are previewed as a live text sample, mirroring a registered font used across labels and rich text.")
        }
        OutputBox("Family=${families[family]}, size=${size}pt, weight=${if (bold) "bold" else "normal"}")
    }
}

@Composable
fun RelocatedIconTip() {
    val look = LocalSwingLookAndFeel.current
    val titles = remember { listOf("Notes", "Files", "Mail") }
    var arrangement by remember { mutableIntStateOf(0) }
    var selected by remember { mutableIntStateOf(0) }
    val positions = if (arrangement % 2 == 0) {
        listOf(24.dp to 24.dp, 120.dp to 24.dp, 216.dp to 24.dp)
    } else {
        listOf(24.dp to 24.dp, 24.dp to 110.dp, 120.dp to 110.dp)
    }
    ScrollableExample {
        DemoSection("Relocated desktop icons") {
            JDesktopPane(Modifier.fillMaxWidth().height(210.dp)) {
                titles.forEachIndexed { index, title ->
                    val (x, y) = positions[index]
                    Column(
                        modifier = Modifier
                            .offset(x, y)
                            .width(76.dp)
                            .clickable { selected = index }
                            .padding(4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Canvas(Modifier.size(40.dp)) {
                            drawRoundRect(
                                color = if (index == selected) look.colors.selectionBackground else look.colors.windowBorder,
                                size = size,
                                cornerRadius = androidx.compose.ui.geometry.CornerRadius(4.dp.toPx()),
                            )
                            drawRect(
                                color = look.colors.titleBarBackground,
                                topLeft = Offset(5.dp.toPx(), 5.dp.toPx()),
                                size = Size(size.width - 10.dp.toPx(), 8.dp.toPx()),
                            )
                        }
                        BasicText(
                            title,
                            style = TextStyle(
                                color = look.colors.foreground,
                                fontSize = 10.sp,
                            ),
                        )
                    }
                }
            }
            DemoRow {
                JButton("Relocate icons", { arrangement++ })
                JLabel("arrangement ${arrangement % 2 + 1}")
            }
            HintText("Iconified frames are laid out from computed icon bounds; relocating recomputes those bounds on the desktop.")
        }
        OutputBox("Selected desktop icon: ${titles[selected]}")
    }
}

@Composable
fun RemoveAllHighlightsTip() {
    val look = LocalSwingLookAndFeel.current
    var text by remember {
        mutableStateOf("Highlight every occurrence of a word. Highlights can be removed together or by tag.")
    }
    var word by remember { mutableStateOf("highlight") }
    var highlights by remember { mutableStateOf<List<Pair<IntRange, Boolean>>>(emptyList()) }

    fun findAll(query: String, taggedAsWord: Boolean): List<Pair<IntRange, Boolean>> {
        if (query.isBlank()) return emptyList()
        val result = mutableListOf<Pair<IntRange, Boolean>>()
        var index = text.indexOf(query, ignoreCase = true)
        while (index >= 0) {
            result += (index until index + query.length) to taggedAsWord
            index = text.indexOf(query, index + query.length.coerceAtLeast(1), ignoreCase = true)
        }
        return result
    }

    val annotated: AnnotatedString = remember(text, highlights) {
        buildAnnotatedString {
            append(text)
            highlights.forEach { (range, _) ->
                if (range.first >= 0 && range.last < text.length) {
                    addStyle(
                        SpanStyle(background = look.colors.warning.copy(alpha = 0.45f), color = look.colors.foreground),
                        range.first,
                        range.last + 1,
                    )
                }
            }
        }
    }
    ScrollableExample {
        DemoSection("Remove all highlights") {
            LabeledRow("Word") {
                JTextField(word, { word = it }, Modifier.width(180.dp))
                JButton("Highlight all", { highlights = highlights + findAll(word, taggedAsWord = true) })
            }
            Box(
                Modifier
                    .fillMaxWidth()
                    .background(look.colors.fieldBackground)
                    .border(1.dp, look.colors.fieldBorder)
                    .padding(10.dp),
            ) {
                BasicText(annotated, style = TextStyle(color = look.colors.fieldForeground, fontSize = 13.sp))
            }
            JTextArea(text, { text = it }, Modifier.fillMaxWidth(), rows = 3)
            DemoRow {
                JButton("Remove word highlights", { highlights = highlights.filterNot { it.second } })
                JButton("Remove all highlights", { highlights = emptyList() })
            }
            HintText("Highlights carry a painter tag; one command removes a single tag while the other clears every highlight.")
        }
        OutputBox("${highlights.size} highlight range(s) active")
    }
}

@Composable
fun RemoveButtonInComboItemTip() {
    val look = LocalSwingLookAndFeel.current
    val items = remember { mutableStateListOf("Apple", "Banana", "Cherry", "Date") }
    var selected by remember { mutableIntStateOf(0) }
    var expanded by remember { mutableStateOf(false) }
    ScrollableExample {
        DemoSection("Remove button in combo item") {
            Box(Modifier.width(230.dp)) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .background(look.colors.fieldBackground)
                        .border(1.dp, look.colors.fieldBorder),
                ) {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clickable { expanded = !expanded }
                            .padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        JLabel(items.getOrNull(selected) ?: "No items", Modifier.weight(1f))
                        BasicText("▾", style = TextStyle(color = look.colors.foreground))
                    }
                    if (expanded) {
                        items.forEachIndexed { index, item ->
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .background(if (index == selected) look.colors.selectionBackground else Color.Transparent)
                                    .padding(start = 8.dp, top = 2.dp, bottom = 2.dp, end = 2.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                JLabel(
                                    item,
                                    Modifier
                                        .weight(1f)
                                        .clickable {
                                            selected = index
                                            expanded = false
                                        },
                                    color = if (index == selected) look.colors.selectionForeground else look.colors.fieldForeground,
                                )
                                JButton("✕", {
                                    items.removeAt(index)
                                    selected = selectionAfterRemoval(selected, index, items.size)
                                }, minWidth = 24.dp, toolTipText = "Remove $item")
                            }
                        }
                        if (items.isEmpty()) {
                            JLabel("No items left", Modifier.padding(8.dp), color = look.colors.disabledForeground)
                        }
                    }
                }
            }
            HintText("Every popup row owns a delete button; removing an item keeps the popup open and clamps the selection.")
        }
        OutputBox("Items: ${items.joinToString(", ").ifEmpty { "none" }}\nSelected: ${items.getOrNull(selected) ?: "none"}")
    }
}

@Composable
fun RenameIfCanWriteFileChooserTip() {
    val look = LocalSwingLookAndFeel.current
    val names = remember { mutableStateListOf("report.txt", "notes.md", "archive.zip", "readme.txt") }
    val writable = remember { mutableStateListOf(true, true, false, false) }
    var selected by remember { mutableIntStateOf(0) }
    var draft by remember { mutableStateOf(names[0]) }
    var message by remember { mutableStateOf("Select a writable file to rename it.") }
    val canWrite = writable.getOrElse(selected) { false }
    ScrollableExample {
        DemoSection("Rename if writable") {
            names.forEachIndexed { index, name ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .background(if (index == selected) look.colors.selectionBackground else Color.Transparent)
                        .clickable {
                            selected = index
                            draft = names[index]
                        }
                        .padding(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    JLabel(
                        name,
                        Modifier.weight(1f),
                        color = if (index == selected) look.colors.selectionForeground else look.colors.foreground,
                    )
                    JCheckBox("writable", writable[index], { writable[index] = it })
                }
            }
            DemoRow {
                JTextField(draft, { draft = it }, Modifier.width(200.dp), enabled = canWrite)
                JButton("Rename", {
                    if (canWrite && draft.isNotBlank()) {
                        names[selected] = draft
                        message = "Renamed to $draft."
                    } else {
                        message = "Rename blocked: read-only file."
                    }
                }, enabled = canWrite)
            }
            HintText("The chooser asks File.canWrite before exposing rename; the checkbox models that permission bit.")
        }
        OutputBox(message + "\nSelected: ${names[selected]}")
    }
}

@Composable
fun RendererUseListColorsTip() {
    val look = LocalSwingLookAndFeel.current
    val items = remember { listOf("Red", "Green", "Blue", "Amber", "Violet", "Teal") }
    var selected by remember { mutableStateOf(setOf(0)) }
    var useListColors by remember { mutableStateOf(true) }
    val fixed = listOf(
        look.colors.error,
        look.colors.success,
        look.colors.accent,
        look.colors.warning,
        Color(0xFF8E44AD),
        Color(0xFF16A085),
    )
    ScrollableExample {
        DemoSection("Renderer uses list colours") {
            JCheckBox("Renderer uses list colours", useListColors, { useListColors = it })
            JList(
                items = items,
                selectedIndices = selected,
                onSelectionChange = { selected = it },
                modifier = Modifier.fillMaxWidth().height(190.dp),
                selectionMode = SwingSelectionMode.MultipleInterval,
                alternatingRows = true,
                cell = { index, item ->
                    val isSelected = index in selected
                    JLabel(
                        item,
                        color = if (useListColors) {
                            if (isSelected) look.colors.selectionForeground else look.colors.foreground
                        } else {
                            fixed[index % fixed.size]
                        },
                        modifier = Modifier.padding(6.dp),
                    )
                },
            )
            HintText("When the flag is on the renderer inherits selection and list colours; otherwise it paints its own fixed foreground.")
        }
        OutputBox("Selected: " + selected.mapNotNull { items.getOrNull(it) }.joinToString(", ").ifEmpty { "none" })
    }
}

@Composable
fun ReorderingLayerTip() {
    val names = remember { mutableStateListOf("Label", "Button", "Check box", "Text field", "Combo box", "Slider") }
    fun move(index: Int, delta: Int) {
        val target = index + delta
        if (target !in names.indices) return
        val value = names.removeAt(index)
        names.add(target, value)
    }
    ScrollableExample {
        DemoSection("Reordering layer") {
            JScrollPane(Modifier.fillMaxWidth().height(230.dp), horizontalScrollBarPolicy = SwingScrollBarPolicy.Never) {
                Column {
                    names.forEachIndexed { index, name ->
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .padding(vertical = 2.dp)
                                .border(1.dp, LocalSwingLookAndFeel.current.colors.border)
                                .padding(4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            BasicText(
                                "⠿",
                                modifier = Modifier.padding(horizontal = 6.dp),
                                style = TextStyle(color = LocalSwingLookAndFeel.current.colors.disabledForeground, fontSize = 16.sp),
                            )
                            JLabel(name, Modifier.weight(1f))
                            JButton("↑", { move(index, -1) }, enabled = index > 0, minWidth = 28.dp)
                            Spacer(Modifier.width(4.dp))
                            JButton("↓", { move(index, 1) }, enabled = index < names.lastIndex, minWidth = 28.dp)
                        }
                    }
                }
            }
            HintText("A layer intercepts mouse events on the scrollable box, lifts the dragged row and leaves a filling gap until the drop.")
        }
        OutputBox(names.joinToString("  ·  "))
    }
}

@Composable
fun ReplaceUndoableEditTip() {
    var text by remember { mutableStateOf("The quick brown fox jumps over the quick dog.") }
    val undoStack = remember { mutableStateListOf<String>() }
    val redoStack = remember { mutableStateListOf<String>() }
    var message by remember { mutableStateOf("Ready.") }
    ScrollableExample {
        DemoSection("Replace undoable edit") {
            JTextField(text, { value ->
                if (value != text) {
                    undoStack.add(text)
                    redoStack.clear()
                    text = value
                }
            }, Modifier.fillMaxWidth())
            DemoRow {
                JButton("Replace quick → slow", {
                    if (text.contains("quick")) {
                        undoStack.add(text)
                        redoStack.clear()
                        text = text.replace("quick", "slow")
                        message = "Replaced every occurrence as one edit."
                    } else {
                        message = "Nothing to replace."
                    }
                })
                JButton("Undo", {
                    undoStack.removeLastOrNull()?.let { previous ->
                        redoStack.add(text)
                        text = previous
                        message = "Undo restored the previous text."
                    }
                }, enabled = undoStack.isNotEmpty())
                JButton("Redo", {
                    redoStack.removeLastOrNull()?.let { next ->
                        undoStack.add(text)
                        text = next
                        message = "Redo re-applied the replacement."
                    }
                }, enabled = redoStack.isNotEmpty())
            }
            HintText("Replacing all occurrences is wrapped in one compound edit, so undo restores the whole text in a single step.")
        }
        OutputBox(message)
    }
}

@Composable
fun RequestFocusForVisibleComponentTip() {
    val focus = remember { List(2) { FocusRequester() } }
    var selected by remember { mutableIntStateOf(0) }
    var focusOnSwitch by remember { mutableStateOf(true) }
    val values = remember { mutableStateListOf("First tab value", "Second tab value") }
    LaunchedEffect(selected, focusOnSwitch) {
        if (focusOnSwitch) {
            runCatching { focus[selected].requestFocus() }
        }
    }
    val tabs = List(2) { index ->
        JTab(
            title = "Tab ${index + 1}",
            content = {
                Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    JLabel(if (index == 0) "The visible component receives focus." else "Focus follows the selected tab.")
                    JTextField(
                        values[index],
                        { values[index] = it },
                        Modifier.fillMaxWidth().focusRequester(focus[index]),
                    )
                }
            },
        )
    }
    ScrollableExample {
        DemoSection("Request focus for visible component") {
            JCheckBox("Focus visible component on tab change", focusOnSwitch, { focusOnSwitch = it })
            JTabbedPane(
                tabs = tabs,
                selectedIndex = selected,
                onSelectedIndexChange = { selected = it },
                modifier = Modifier.fillMaxWidth().height(150.dp),
            )
            HintText("Selecting a tab invokes the request-focus-for-visible-component action for the newly shown panel.")
        }
        OutputBox("Active tab: ${selected + 1}\nValue: ${values[selected]}")
    }
}

@Composable
fun ResetRowFilterTip() {
    val rows = remember {
        listOf(
            listOf("Alpha", "72"), listOf("Bravo", "18"), listOf("Charlie", "55"),
            listOf("Delta", "39"), listOf("Echo", "91"), listOf("Foxtrot", "27"),
            listOf("Golf", "64"), listOf("Hotel", "43"),
        )
    }
    var filterFirstFive by remember { mutableStateOf(true) }
    var ascending by remember { mutableStateOf(true) }
    val displayed = remember(filterFirstFive, ascending) {
        val sorted = if (ascending) rows.sortedBy { it[1].toInt() } else rows.sortedByDescending { it[1].toInt() }
        if (filterFirstFive) sorted.take(5) else sorted
    }
    ScrollableExample {
        DemoSection("Reset row filter") {
            DemoRow {
                JCheckBox("Filter viewRowIndex < 5", filterFirstFive, { filterFirstFive = it })
                JCheckBox("Ascending score", ascending, { ascending = it })
                JButton("Reset row filter", { filterFirstFive = false }, enabled = filterFirstFive)
            }
            JTable(
                columns = remember { listOf(JTableColumn("Name"), JTableColumn("Score", width = 100.dp)) },
                rows = displayed,
            )
            HintText("Sorting refreshes the view while the row filter remains installed; reset removes only the filter.")
        }
        OutputBox("${displayed.size} view row(s), ascending=$ascending")
    }
}

@Composable
private fun ResizableFrame(
    title: String,
    x: Dp,
    y: Dp,
    width: Dp,
    height: Dp,
    onMove: (Float, Float) -> Unit,
    onResize: (Float, Float) -> Unit,
    content: @Composable () -> Unit,
) {
    val look = LocalSwingLookAndFeel.current
    val density = LocalDensity.current
    Box(
        Modifier
            .offset(x, y)
            .size(width, height)
            .background(look.colors.panelBackground)
            .border(1.dp, look.colors.windowBorder)
            .clipToBounds(),
    ) {
        Column(Modifier.fillMaxSize()) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .height(24.dp)
                    .background(look.colors.titleBarBackground)
                    .pointerInput(Unit) {
                        detectDragGestures { change, drag ->
                            change.consume()
                            onMove(drag.x / density.density, drag.y / density.density)
                        }
                    }
                    .padding(horizontal = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                JLabel(title, Modifier.weight(1f), color = look.colors.titleBarForeground, fontSize = 11.sp)
                BasicText("⋮", style = TextStyle(color = look.colors.titleBarForeground))
            }
            Box(Modifier.fillMaxSize()) { content() }
        }
        Box(
            Modifier
                .align(Alignment.BottomEnd)
                .size(14.dp)
                .pointerHoverIcon(PointerIcon.Crosshair)
                .pointerInput(Unit) {
                    detectDragGestures { change, drag ->
                        change.consume()
                        onResize(drag.x / density.density, drag.y / density.density)
                    }
                },
        ) {
            Canvas(Modifier.fillMaxSize()) {
                repeat(3) { i ->
                    val offset = (4 + i * 4).dp.toPx()
                    drawLine(look.colors.controlShadow, Offset(size.width - offset, size.height), Offset(size.width, size.height - offset), 1.dp.toPx())
                }
            }
        }
    }
}

@Composable
fun ResizableComponentsTip() {
    var tableVisible by remember { mutableStateOf(true) }
    var treeVisible by remember { mutableStateOf(true) }
    var tx by remember { mutableFloatStateOf(18f) }
    var ty by remember { mutableFloatStateOf(16f) }
    var tw by remember { mutableFloatStateOf(240f) }
    var th by remember { mutableFloatStateOf(150f) }
    var xx by remember { mutableFloatStateOf(280f) }
    var xy by remember { mutableFloatStateOf(36f) }
    var xw by remember { mutableFloatStateOf(190f) }
    var xh by remember { mutableFloatStateOf(150f) }
    ScrollableExample {
        DemoSection("Resizable components") {
            DemoRow {
                JButton("Add table", {
                    tableVisible = true
                    tx = 18f
                    ty = 16f
                    tw = 240f
                    th = 150f
                })
                JButton("Add tree", {
                    treeVisible = true
                    xx = 280f
                    xy = 36f
                    xw = 190f
                    xh = 150f
                })
            }
            JDesktopPane(Modifier.fillMaxWidth().height(240.dp)) {
                if (tableVisible) {
                    ResizableFrame(
                        "Table", tx.dp, ty.dp, tw.dp, th.dp,
                        onMove = { dx, dy -> tx += dx; ty += dy },
                        onResize = { dw, dh -> tw = (tw + dw).coerceAtLeast(120f); th = (th + dh).coerceAtLeast(90f) },
                    ) {
                        JTable(
                            columns = remember { listOf(JTableColumn("A", width = 70.dp), JTableColumn("B", width = 70.dp)) },
                            rows = remember { List(6) { index -> listOf("r$index", "${index * 10}") } },
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                }
                if (treeVisible) {
                    ResizableFrame(
                        "Tree", xx.dp, xy.dp, xw.dp, xh.dp,
                        onMove = { dx, dy -> xx += dx; xy += dy },
                        onResize = { dw, dh -> xw = (xw + dw).coerceAtLeast(110f); xh = (xh + dh).coerceAtLeast(90f) },
                    ) {
                        JTree(
                            root = remember {
                                JTreeNode(
                                    "root",
                                    listOf(JTreeNode("src", listOf(JTreeNode("Main.kt"))), JTreeNode("README.md")),
                                )
                            },
                            modifier = Modifier.fillMaxSize(),
                        )
                    }
                }
            }
            HintText("Drag the title bar to move a panel and the bottom-right grip to resize it; the layered pane keeps the panels above the desktop.")
        }
        OutputBox("table=${if (tableVisible) "${tw.toInt()}×${th.toInt()}" else "hidden"}, tree=${if (treeVisible) "${xw.toInt()}×${xh.toInt()}" else "hidden"}")
    }
}

@Composable
fun ResizableHorizontalScrollBarTip() {
    val look = LocalSwingLookAndFeel.current
    val columns = remember { List(24) { "C${it + 1}" } }
    val rows = remember { List(8) { row -> List(24) { col -> "r$row" } } }
    val scrollState = androidx.compose.foundation.rememberScrollState()
    val scope = rememberCoroutineScope()
    var divider by remember { mutableFloatStateOf(0.78f) }
    ScrollableExample {
        DemoSection("Resizable horizontal scroll bar") {
            JSplitPane(
                first = {
                    JScrollPane(
                        modifier = Modifier.fillMaxSize(),
                        verticalScrollBarPolicy = SwingScrollBarPolicy.Never,
                        horizontalScrollBarPolicy = SwingScrollBarPolicy.Always,
                        horizontalScrollState = scrollState,
                    ) {
                        Row(Modifier.width((columns.size * 62).dp)) {
                            columns.forEachIndexed { columnIndex, title ->
                                Column(
                                    Modifier
                                        .width(62.dp)
                                        .border(0.5.dp, look.colors.tableGrid),
                                ) {
                                    Box(
                                        Modifier
                                            .fillMaxWidth()
                                            .height(26.dp)
                                            .background(look.colors.tableHeaderBackground)
                                            .padding(horizontal = 5.dp),
                                        contentAlignment = Alignment.CenterStart,
                                    ) {
                                        JLabel(title, fontSize = 11.sp, fontWeight = FontWeight.Medium)
                                    }
                                    rows.forEach { row ->
                                        Box(
                                            Modifier
                                                .fillMaxWidth()
                                                .height(24.dp)
                                                .padding(horizontal = 5.dp),
                                            contentAlignment = Alignment.CenterStart,
                                        ) {
                                            JLabel(row[columnIndex], fontSize = 10.sp)
                                        }
                                    }
                                }
                            }
                        }
                    }
                },
                second = {
                    Box(Modifier.fillMaxSize().padding(8.dp), contentAlignment = Alignment.Center) {
                        JScrollBar(
                            value = scrollState.value,
                            onValueChange = { value -> scope.launch { scrollState.scrollTo(value) } },
                            modifier = Modifier.fillMaxWidth(),
                            max = scrollState.maxValue.coerceAtLeast(1),
                            orientation = SwingOrientation.Horizontal,
                            extent = 0,
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth().height(230.dp),
                dividerLocation = divider,
                onDividerLocationChange = { divider = it },
            )
            HintText("The table and the detached horizontal scroll bar share one scroll state, so dragging either keeps them in sync.")
            JLabel("divider ${(divider * 100).toInt()}% — drag right to give the scroll bar more room", fontSize = 10.sp, color = look.colors.disabledForeground)
        }
    }
}

@Composable
fun ResizeColumnCursorTip() {
    val look = LocalSwingLookAndFeel.current
    val density = LocalDensity.current
    val headers = remember { listOf("Name", "Department", "Location") }
    val widths = remember { mutableStateListOf(110f, 150f, 120f) }
    val bodyRows = remember {
        listOf(
            listOf("Alice", "Engineering", "Berlin"),
            listOf("Bob", "Design", "Lisbon"),
            listOf("Carol", "Support", "Osaka"),
            listOf("Dave", "Finance", "Toronto"),
        )
    }
    ScrollableExample {
        DemoSection("Resize column cursor") {
            Column(Modifier.widthIn(max = 480.dp).border(1.dp, look.colors.tableGrid)) {
                Row(Modifier.background(look.colors.tableHeaderBackground)) {
                    headers.forEachIndexed { index, header ->
                        Box(
                            Modifier
                                .width(widths[index].dp)
                                .height(30.dp)
                                .padding(horizontal = 6.dp),
                            contentAlignment = Alignment.CenterStart,
                        ) {
                            JLabel(header, fontWeight = FontWeight.Medium)
                        }
                        if (index < headers.lastIndex) {
                            Box(
                                Modifier
                                    .width(7.dp)
                                    .height(30.dp)
                                    .pointerHoverIcon(PointerIcon.Crosshair)
                                    .pointerInput(index) {
                                        detectDragGestures { change, drag ->
                                            change.consume()
                                            widths[index] = (widths[index] + drag.x / density.density).coerceAtLeast(50f)
                                        }
                                    },
                            ) {
                                Canvas(Modifier.fillMaxSize()) {
                                    drawLine(
                                        look.colors.tableHeaderBorder,
                                        Offset(size.width / 2f, 4.dp.toPx()),
                                        Offset(size.width / 2f, size.height - 4.dp.toPx()),
                                        1.dp.toPx(),
                                    )
                                }
                            }
                        }
                    }
                }
                bodyRows.forEach { row ->
                    Row {
                        row.forEachIndexed { index, cell ->
                            Box(
                                Modifier
                                    .width(widths[index].dp)
                                    .height(28.dp)
                                    .border(0.5.dp, look.colors.tableGrid)
                                    .padding(horizontal = 6.dp),
                                contentAlignment = Alignment.CenterStart,
                            ) {
                                JLabel(cell, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
            HintText("A crosshair cursor appears while the pointer is within the column-border hot zone; dragging there resizes that column.")
        }
        OutputBox("Column widths: " + widths.joinToString(", ") { "${it.toInt()}dp" })
    }
}

@Composable
fun ResizeRowHeightByDraggingTip() {
    val look = LocalSwingLookAndFeel.current
    val density = LocalDensity.current
    val heights = remember { mutableStateListOf(30f, 30f, 30f, 30f, 30f) }
    val rows = remember { listOf("First row", "Second row", "Third row", "Fourth row", "Fifth row") }
    ScrollableExample {
        DemoSection("Resize row height by dragging") {
            Column(Modifier.widthIn(max = 340.dp).border(1.dp, look.colors.tableGrid)) {
                rows.forEachIndexed { index, row ->
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(heights[index].dp)
                            .background(if (index % 2 == 0) look.colors.fieldBackground else look.colors.alternateRowBackground)
                            .padding(horizontal = 8.dp),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        JLabel(row)
                    }
                    if (index < rows.lastIndex) {
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .height(7.dp)
                                .pointerHoverIcon(PointerIcon.Crosshair)
                                .pointerInput(index) {
                                    detectDragGestures { change, drag ->
                                        change.consume()
                                        heights[index] = (heights[index] + drag.y / density.density).coerceAtLeast(18f)
                                    }
                                },
                        ) {
                            Canvas(Modifier.fillMaxSize()) {
                                drawLine(
                                    look.colors.tableGrid,
                                    Offset(0f, size.height / 2f),
                                    Offset(size.width, size.height / 2f),
                                    1.dp.toPx(),
                                )
                            }
                        }
                    }
                }
            }
            HintText("The boundary under each row is a hit zone: a resize cursor appears and vertical dragging changes only that row's height.")
        }
        OutputBox("Row heights: " + heights.joinToString(", ") { "${it.toInt()}dp" })
    }
}

@Composable
fun ResizeTabAreaByDraggingTip() {
    val look = LocalSwingLookAndFeel.current
    val density = LocalDensity.current
    val tabNames = remember { listOf("Source", "Design", "History") }
    var selected by remember { mutableIntStateOf(0) }
    var tabWidth by remember { mutableFloatStateOf(150f) }
    ScrollableExample {
        DemoSection("Resize tab area by dragging") {
            Row(Modifier.fillMaxWidth().height(170.dp).border(1.dp, look.colors.border)) {
                Column(Modifier.width(tabWidth.dp).fillMaxHeight().background(look.colors.tabBackground).clipToBounds()) {
                    tabNames.forEachIndexed { index, name ->
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .background(if (index == selected) look.colors.tabSelectedBackground else Color.Transparent)
                                .clickable { selected = index }
                                .padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Canvas(Modifier.size(14.dp)) {
                                drawRoundRect(
                                    color = if (index == selected) look.colors.tabSelectedForeground else look.colors.foreground,
                                    size = size,
                                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(2.dp.toPx()),
                                )
                            }
                            Spacer(Modifier.width(7.dp))
                            Box(Modifier.weight(1f).clipToBounds()) {
                                BasicText(
                                    name,
                                    maxLines = 1,
                                    style = TextStyle(
                                        color = if (index == selected) look.colors.tabSelectedForeground else look.colors.foreground,
                                        fontSize = 12.sp,
                                    ),
                                )
                            }
                        }
                    }
                }
                Box(
                    Modifier
                        .width(8.dp)
                        .fillMaxHeight()
                        .background(look.colors.controlShadow)
                        .pointerHoverIcon(PointerIcon.Crosshair)
                        .pointerInput(Unit) {
                            detectDragGestures { change, drag ->
                                change.consume()
                                tabWidth = (tabWidth + drag.x / density.density).coerceIn(58f, 260f)
                            }
                        },
                )
                Box(Modifier.weight(1f).fillMaxHeight().background(look.colors.panelBackground).padding(12.dp)) {
                    JLabel("${tabNames[selected]} content — tab area ${tabWidth.toInt()}dp")
                }
            }
            HintText("Titles are clipped as the tab strip narrows; the divider beside the strip sets the tab area width and revalidates each tab.")
        }
        OutputBox("Selected: ${tabNames[selected]}, area width=${tabWidth.toInt()}dp")
    }
}

@Composable
fun ResizingColumnAndTableTip() {
    var containerWidth by remember { mutableIntStateOf(360) }
    val base = 70
    val defaultRows = remember {
        listOf(
            listOf("A1", "B1", "C1"),
            listOf("A2", "B2", "C2"),
            listOf("A3", "B3", "C3"),
        )
    }
    val customLast = (containerWidth - base * 2).coerceAtLeast(40)
    ScrollableExample {
        DemoSection("Resizing column and table") {
            LabeledRow("Container width") {
                JSlider(containerWidth, { containerWidth = it }, min = 240, max = 560, paintTicks = true, majorTickSpacing = 80)
                JLabel("${containerWidth}dp")
            }
            JLabel("Default table (fixed columns)", fontWeight = FontWeight.Medium)
            JTable(
                columns = remember { listOf(JTableColumn("One", width = base.dp), JTableColumn("Two", width = base.dp), JTableColumn("Three", width = base.dp)) },
                rows = defaultRows,
            )
            JLabel("Custom table (last column grows)", fontWeight = FontWeight.Medium)
            JTable(
                columns = remember(customLast) {
                    listOf(
                        JTableColumn("One", width = base.dp),
                        JTableColumn("Two", width = base.dp),
                        JTableColumn("Three", width = customLast.dp),
                    )
                },
                rows = defaultRows,
            )
            HintText("The custom table overrides layout so only the last column absorbs extra width; the default table keeps every column fixed.")
        }
        OutputBox("container=${containerWidth}dp → last custom column=${customLast}dp")
    }
}

@Composable
fun ResolveShortcutsLinkLocationTip() {
    val root = remember {
        JTreeNode(
            "This PC",
            listOf(
                JTreeNode("Documents", listOf(JTreeNode("resume.pdf"), JTreeNode("budget.xlsx"))),
                JTreeNode(
                    "Projects (shortcut)",
                    listOf(JTreeNode("SwingKMP"), JTreeNode("java-swing-tips")),
                ),
                JTreeNode(
                    "Images (shortcut)",
                    listOf(JTreeNode("photo.png"), JTreeNode("icon.svg")),
                ),
            ),
        )
    }
    var expanded by remember { mutableStateOf<Set<JTreeNode>>(setOf(root)) }
    var message by remember { mutableStateOf("Expand a shortcut node to resolve its target.") }
    ScrollableExample {
        DemoSection("Resolve shortcut link location") {
            Row(Modifier.fillMaxWidth().height(190.dp)) {
                JTree(
                    root = root,
                    modifier = Modifier.width(230.dp).fillMaxHeight(),
                    expandedNodes = expanded,
                    onExpandedChange = { nodes ->
                        val added = nodes - expanded
                        expanded = nodes
                        added.firstOrNull()?.let { node ->
                            message = if (node.label.contains("shortcut")) {
                                "Resolved ${node.label}: ${node.children.joinToString { it.label }}"
                            } else {
                                "Expanded ${node.label}"
                            }
                        }
                    },
                )
                Box(Modifier.weight(1f).padding(12.dp)) {
                    JLabel(message)
                }
            }
            HintText("A shortcut node resolves to a real directory and lazily inserts the target's children when it is expanded.")
        }
        OutputBox(message)
    }
}

@Composable
fun ResourceMenuBarTip() {
    var action by remember { mutableStateOf("No action yet.") }
    val menus = remember {
        listOf(
            JMenuModel(
                "File",
                listOf(
                    JMenuItemModel.Action("New", { action = "New document" }, accelerator = "Ctrl+N"),
                    JMenuItemModel.Action("Exit", { action = "Exit action would close the root window." }, accelerator = "Alt+F4"),
                ),
            ),
            JMenuModel(
                "Help",
                listOf(
                    JMenuItemModel.Action("Help", { action = "Opened help." }, accelerator = "F1"),
                    JMenuItemModel.Action("Version", { action = "swing-kmp-tips 1.0" }),
                ),
            ),
        )
    }
    ScrollableExample {
        DemoSection("Resource menu bar") {
            JMenuBar(menus)
            JToolBar {
                listOf("New", "Help", "Version").forEach { name ->
                    JButton(name, {
                        action = when (name) {
                            "New" -> "New document"
                            "Help" -> "Opened help."
                            else -> "swing-kmp-tips 1.0"
                        }
                    })
                    Spacer(Modifier.width(4.dp))
                }
            }
            HintText("Both bars are built from the same action resource; the exit action locates its root window even when invoked from a floating toolbar.")
        }
        OutputBox(action)
    }
}

@Composable
fun RestartAnimatedGifTip() {
    val look = LocalSwingLookAndFeel.current
    var leftFrame by remember { mutableIntStateOf(0) }
    var rightFrame by remember { mutableIntStateOf(0) }
    LaunchedEffect(Unit) {
        while (true) {
            kotlinx.coroutines.delay(110)
            leftFrame = (leftFrame + 1) % 12
            rightFrame = (rightFrame + 1) % 12
        }
    }
    val framePanel: @Composable (Int, String) -> Unit = { frame, label ->
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Canvas(Modifier.size(92.dp)) {
                drawCircle(look.colors.progressTrack, size.minDimension / 2f)
                val start = frame * 30f
                drawArc(
                    color = look.colors.accent,
                    startAngle = start,
                    sweepAngle = 210f,
                    useCenter = false,
                    style = Stroke(7.dp.toPx()),
                )
                drawCircle(look.colors.sliderThumbBorder, 7.dp.toPx(), Offset(size.width / 2f, size.height / 2f))
            }
            JLabel("$label · frame $frame", fontSize = 10.sp)
        }
    }
    ScrollableExample {
        DemoSection("Restart animated GIF") {
            DemoRow {
                framePanel(leftFrame, "left")
                framePanel(rightFrame, "right")
            }
            DemoRow {
                JButton("Restart left", { leftFrame = 0 })
                JButton("Restart right", { rightFrame = 0 })
            }
            HintText("Restarting flushes the decoded frames and asks the icon to repaint from frame zero, while the shared timer keeps running.")
        }
        OutputBox("left=$leftFrame, right=$rightFrame")
    }
}

@Composable
fun RestoreTableColumnOrderTip() {
    val base = remember { listOf("Name", "Status", "Owner", "Due") }
    val order = remember { mutableStateListOf(0, 1, 2, 3) }
    var selected by remember { mutableIntStateOf(0) }
    val source = remember {
        listOf(
            listOf("Design review", "Open", "Alice", "May 12"),
            listOf("API cleanup", "Doing", "Bob", "May 20"),
            listOf("Release notes", "Done", "Carol", "Apr 30"),
        )
    }
    val rows = source.map { row -> order.map { row[it] } }
    fun move(delta: Int) {
        val target = selected + delta
        if (target !in order.indices) return
        val value = order.removeAt(selected)
        order.add(target, value)
        selected = target
    }
    ScrollableExample {
        DemoSection("Restore table column order") {
            LabeledRow("Column") {
                JComboBox(
                    items = order.map { base[it] },
                    selectedIndex = selected,
                    onSelectedIndexChange = { selected = it },
                    modifier = Modifier.width(160.dp),
                )
            }
            JTable(
                columns = order.map { JTableColumn(base[it]) },
                rows = rows,
                selectedRow = null,
            )
            DemoRow {
                JButton("◀ Move", { move(-1) }, enabled = selected > 0, minWidth = 64.dp)
                JButton("Move ▶", { move(1) }, enabled = selected < order.lastIndex, minWidth = 64.dp)
                JButton("Restore order", {
                    order.clear()
                    order.addAll(listOf(0, 1, 2, 3))
                    selected = 0
                })
            }
            HintText("Restore sorts columns by their original model index and fires column-moved notifications for the header.")
        }
        OutputBox("Order: " + order.joinToString(" | ") { base[it] })
    }
}

@Composable
fun RevalidateTabComponentTip() {
    val titles = remember { mutableStateListOf("Alpha", "Beta") }
    var selected by remember { mutableIntStateOf(0) }
    var counter by remember { mutableIntStateOf(3) }
    val safeSelected = selected.coerceIn(0, (titles.lastIndex).coerceAtLeast(0))
    ScrollableExample {
        DemoSection("Revalidate tab component") {
            LabeledRow("Selected title") {
                JTextField(
                    titles.getOrElse(safeSelected) { "" },
                    { value -> if (safeSelected in titles.indices) titles[safeSelected] = value },
                    Modifier.width(220.dp),
                    enabled = titles.isNotEmpty(),
                )
                JButton("Add tab", {
                    titles.add("Tab ${counter++}")
                    selected = titles.lastIndex
                })
            }
            JTabbedPane(
                tabs = titles.mapIndexed { index, title ->
                    JTab(title, content = {
                        Box(Modifier.fillMaxSize().padding(10.dp)) {
                            JLabel("Content for \"$title\" (index $index)")
                        }
                    })
                },
                selectedIndex = safeSelected,
                onSelectedIndexChange = { selected = it },
                modifier = Modifier.fillMaxWidth().height(150.dp),
                closable = true,
                onTabClose = { index ->
                    if (index in titles.indices) {
                        titles.removeAt(index)
                        selected = selectionAfterRemoval(selected, index, titles.size)
                    }
                },
            )
            HintText("Editing the title revalidates the tab component immediately; close buttons are part of the custom tab header.")
        }
        OutputBox("Tabs: ${titles.joinToString(", ").ifEmpty { "none" }}")
    }
}

@Composable
fun RgbRadioButtonMnemonicTip() {
    val look = LocalSwingLookAndFeel.current
    var channel by remember { mutableIntStateOf(0) }
    var red by remember { mutableIntStateOf(120) }
    var green by remember { mutableIntStateOf(70) }
    var blue by remember { mutableIntStateOf(180) }
    val channels = remember { listOf("Red (R)", "Green (G)", "Blue (B)") }
    val value = when (channel) {
        0 -> red
        1 -> green
        else -> blue
    }
    val preview = Color(red / 255f, green / 255f, blue / 255f)
    ScrollableExample {
        DemoSection("RGB radio button mnemonic") {
            DemoRow {
                channels.forEachIndexed { index, label ->
                    JRadioButton(label, channel == index, { if (it) channel = index })
                }
            }
            LabeledRow(channels[channel]) {
                JSlider(value, { next ->
                    when (channel) {
                        0 -> red = next
                        1 -> green = next
                        else -> blue = next
                    }
                }, min = 0, max = 255)
                JLabel(value.toString())
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .size(90.dp, 42.dp)
                        .background(preview)
                        .border(1.dp, look.colors.border),
                )
                Spacer(Modifier.width(12.dp))
                JLabel("rgb($red, $green, $blue)")
            }
            HintText("The RGB radio labels carry mnemonics R, G and B; the selected channel drives the single shared value slider.")
        }
        OutputBox("Channel: ${channels[channel]}\nColor: rgb($red, $green, $blue)")
    }
}
