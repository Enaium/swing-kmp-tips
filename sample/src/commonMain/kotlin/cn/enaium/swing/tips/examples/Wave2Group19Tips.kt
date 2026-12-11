package cn.enaium.swing.tips.examples

import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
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
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.selection.LocalTextSelectionColors
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cn.enaium.swing.SwingBorder
import cn.enaium.swing.SwingOrientation
import cn.enaium.swing.SwingSelectionMode
import cn.enaium.swing.components.JButton
import cn.enaium.swing.components.JCheckBox
import cn.enaium.swing.components.JComboBox
import cn.enaium.swing.components.JLabel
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
import cn.enaium.swing.components.JTextArea
import cn.enaium.swing.components.JTextField
import cn.enaium.swing.components.JTextPane
import cn.enaium.swing.components.JToggleButton
import cn.enaium.swing.theme.LocalSwingLookAndFeel
import cn.enaium.swing.tips.gallery.ColorSwatch
import cn.enaium.swing.tips.gallery.DemoRow
import cn.enaium.swing.tips.gallery.DemoSection
import cn.enaium.swing.tips.gallery.HintText
import cn.enaium.swing.tips.gallery.LabeledRow
import cn.enaium.swing.tips.gallery.OutputBox
import cn.enaium.swing.tips.gallery.ScrollableExample
import kotlin.math.roundToInt
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// ---------------------------------------------------------------------------
// Shared helpers for the group-19 tips.
// ---------------------------------------------------------------------------

private data class Group19Job(
    val id: Int,
    val name: String,
    val progress: Int,
    val status: String,
)

private data class Group19ColorItem(val name: String, val color: Color)

private val group19Colors = listOf(
    Group19ColorItem("red", Color(0xFFE53935)),
    Group19ColorItem("green", Color(0xFF43A047)),
    Group19ColorItem("blue", Color(0xFF1E88E5)),
    Group19ColorItem("cyan", Color(0xFF00ACC1)),
    Group19ColorItem("darkGray", Color(0xFF424242)),
    Group19ColorItem("gray", Color(0xFF9E9E9E)),
    Group19ColorItem("lightGray", Color(0xFFD6D6D6)),
    Group19ColorItem("magenta", Color(0xFFD81B60)),
    Group19ColorItem("orange", Color(0xFFFB8C00)),
    Group19ColorItem("pink", Color(0xFFF48FB1)),
    Group19ColorItem("yellow", Color(0xFFFDD835)),
    Group19ColorItem("black", Color(0xFF000000)),
    Group19ColorItem("white", Color(0xFFFFFFFF)),
)

/** A compact slider with optional alternative track colour and tick painting. */
@Composable
private fun Group19Slider(
    value: Int,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    min: Int = 0,
    max: Int = 100,
    enabled: Boolean = true,
    altColor: Color? = null,
    inverted: Boolean = false,
    tickStep: Int = 0,
    snapStep: Int = 0,
    focusRing: Boolean = true,
    focusTint: Color? = null,
) {
    val look = LocalSwingLookAndFeel.current
    var focused by remember { mutableStateOf(false) }
    val range = (max - min).coerceAtLeast(1)
    val fraction = ((value - min).toFloat() / range).coerceIn(0f, 1f)
    val visualFraction = if (inverted) 1f - fraction else fraction

    fun valueFor(positionX: Float, width: Int): Int {
        val usable = (width - 16f).coerceAtLeast(1f)
        val raw = ((positionX - 8f) / usable).coerceIn(0f, 1f)
        val adjusted = if (inverted) 1f - raw else raw
        var candidate = (min + adjusted * range).roundToInt()
        if (snapStep > 0) {
            candidate = min + ((candidate - min).toFloat() / snapStep).roundToInt() * snapStep
        }
        return candidate.coerceIn(min, max)
    }

    Box(
        modifier = modifier
            .height(30.dp)
            .onFocusChanged { focused = it.isFocused }
            .focusable(enabled)
            .pointerInput(min, max, inverted, snapStep, enabled) {
                detectTapGestures { position ->
                    if (enabled) onValueChange(valueFor(position.x, size.width))
                }
            }
            .pointerInput(min, max, inverted, snapStep, enabled) {
                detectDragGestures { change, _ ->
                    change.consume()
                    if (enabled) onValueChange(valueFor(change.position.x, size.width))
                }
            },
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val left = 8.dp.toPx()
            val right = size.width - 8.dp.toPx()
            if (right <= left) return@Canvas
            val centerY = size.height / 2f
            val trackHeight = 4.dp.toPx()
            val radius = CornerRadius(trackHeight / 2f)
            val thumbX = left + (right - left) * visualFraction

            val trackColor = if (focused && focusTint != null) {
                focusTint ?: look.colors.sliderTrack
            } else {
                look.colors.sliderTrack
            }
            drawRoundRect(
                color = trackColor,
                topLeft = Offset(left, centerY - trackHeight / 2f),
                size = Size(right - left, trackHeight),
                cornerRadius = radius,
            )

            val activeStart = if (inverted) thumbX else left
            val activeEnd = if (inverted) right else thumbX
            if (activeEnd > activeStart) {
                drawRoundRect(
                    color = look.colors.accent,
                    topLeft = Offset(activeStart, centerY - trackHeight / 2f),
                    size = Size(activeEnd - activeStart, trackHeight),
                    cornerRadius = radius,
                )
            }

            val alternative = altColor
            if (alternative != null) {
                val altStart = if (inverted) left else thumbX
                val altEnd = if (inverted) thumbX else right
                if (altEnd > altStart) {
                    drawRoundRect(
                        color = alternative,
                        topLeft = Offset(altStart, centerY - trackHeight / 2f),
                        size = Size(altEnd - altStart, trackHeight),
                        cornerRadius = radius,
                    )
                }
            }

            if (tickStep > 0) {
                var tick = min
                while (tick <= max) {
                    val tickX = left + (right - left) * ((tick - min).toFloat() / range)
                    drawLine(
                        color = look.colors.foreground.copy(alpha = 0.45f),
                        start = Offset(tickX, centerY + trackHeight),
                        end = Offset(tickX, centerY + trackHeight + 5.dp.toPx()),
                        strokeWidth = 1.dp.toPx(),
                    )
                    tick += tickStep
                }
            }

            drawCircle(
                color = if (enabled) look.colors.sliderThumb else look.colors.disabledForeground,
                radius = 7.dp.toPx(),
                center = Offset(thumbX, centerY),
            )
            drawCircle(
                color = look.colors.sliderThumbBorder,
                radius = 7.dp.toPx(),
                center = Offset(thumbX, centerY),
                style = Stroke(1.dp.toPx()),
            )

            if (focusRing && focused) {
                drawRoundRect(
                    color = look.colors.focusColor,
                    topLeft = Offset(1.dp.toPx(), 1.dp.toPx()),
                    size = Size(size.width - 2.dp.toPx(), size.height - 2.dp.toPx()),
                    cornerRadius = CornerRadius(4.dp.toPx()),
                    style = Stroke(1.dp.toPx()),
                )
            }
        }
    }
}

private fun group19Mnemonic(text: String, enabled: Boolean): AnnotatedString = buildAnnotatedString {
    if (!enabled || text.isEmpty()) {
        append(text)
    } else {
        withStyle(SpanStyle(textDecoration = TextDecoration.Underline, fontWeight = FontWeight.Bold)) {
            append(text.substring(0, 1))
        }
        append(text.substring(1))
    }
}

private fun group19SyntaxText(text: String): AnnotatedString = buildAnnotatedString {
    var index = 0
    while (index < text.length) {
        val ch = text[index]
        if (ch.isLetter()) {
            val start = index
            while (index < text.length && text[index].isLetter()) index++
            val word = text.substring(start, index)
            val color = when (word.lowercase()) {
                "red" -> Color(0xFFD32F2F)
                "green" -> Color(0xFF2E7D32)
                "blue" -> Color(0xFF1565C0)
                else -> null
            }
            if (color != null) {
                withStyle(SpanStyle(color = color, fontWeight = FontWeight.Bold)) { append(word) }
            } else {
                append(word)
            }
        } else {
            append(ch)
            index++
        }
    }
}

private fun group19SevenSegmentDigit(
    digit: Int,
    x: Float,
    y: Float,
    width: Float,
    height: Float,
): Pair<Set<Char>, Map<Char, Pair<Offset, Offset>>> {
    val lit = when (digit) {
        0 -> setOf('A', 'B', 'C', 'D', 'E', 'F')
        1 -> setOf('B', 'C')
        2 -> setOf('A', 'B', 'D', 'E', 'G')
        3 -> setOf('A', 'B', 'C', 'D', 'G')
        4 -> setOf('B', 'C', 'F', 'G')
        5 -> setOf('A', 'C', 'D', 'F', 'G')
        6 -> setOf('A', 'C', 'D', 'E', 'F', 'G')
        7 -> setOf('A', 'B', 'C')
        8 -> setOf('A', 'B', 'C', 'D', 'E', 'F', 'G')
        else -> setOf('A', 'B', 'C', 'D', 'F', 'G')
    }
    val segments = linkedMapOf(
        'A' to (Offset(x, y) to Offset(x + width, y)),
        'B' to (Offset(x + width, y) to Offset(x + width, y + height / 2f)),
        'C' to (Offset(x + width, y + height / 2f) to Offset(x + width, y + height)),
        'D' to (Offset(x, y + height) to Offset(x + width, y + height)),
        'E' to (Offset(x, y + height / 2f) to Offset(x, y + height)),
        'F' to (Offset(x, y) to Offset(x, y + height / 2f)),
        'G' to (Offset(x, y + height / 2f) to Offset(x + width, y + height / 2f)),
    )
    return Pair(lit, segments)
}

private fun DrawScope.drawGroup19Digit(
    digit: Int,
    x: Float,
    y: Float,
    width: Float,
    height: Float,
    onColor: Color,
    offColor: Color,
) {
    val (lit, segments) = group19SevenSegmentDigit(digit, x, y, width, height)
    val stroke = width * 0.16f
    segments.forEach { (name, points) ->
        drawLine(
            color = if (name in lit) onColor else offColor,
            start = points.first,
            end = points.second,
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
    }
}

// ---------------------------------------------------------------------------
// 1. SelectionColor
// ---------------------------------------------------------------------------

@Composable
fun SelectionColorTip() {
    val look = LocalSwingLookAndFeel.current
    var useCustomSelection by remember { mutableStateOf(true) }
    var highlight by remember { mutableStateOf(true) }
    var text by remember { mutableStateOf("Select part of this text to compare the highlight colour.") }
    val custom = TextSelectionColors(
        handleColor = Color(0xFFC864FF),
        backgroundColor = Color(0x64C864FF),
    )
    val code = buildAnnotatedString {
        append("private static void createAndShowGui() {\n  ")
        if (highlight) {
            withStyle(SpanStyle(background = Color(0x64FFFF32))) { append("JFrame") }
        } else {
            append("JFrame")
        }
        append(" frame = new JFrame();\n  frame.setVisible(true);\n}")
    }
    ScrollableExample {
        DemoSection("Selection colour and text highlight") {
            JCheckBox("setSelectionColor(#C86464FF)", useCustomSelection, { useCustomSelection = it })
            JCheckBox("highlight 'JFrame'", highlight, { highlight = it })
            JPanel(
                modifier = Modifier.fillMaxWidth(),
                background = look.colors.fieldBackground,
                border = SwingBorder.Line(look.colors.fieldBorder),
            ) {
                CompositionLocalProvider(
                    LocalTextSelectionColors provides if (useCustomSelection) custom else LocalTextSelectionColors.current,
                ) {
                    BasicTextField(
                        value = text,
                        onValueChange = { text = it },
                        modifier = Modifier.fillMaxWidth().padding(6.dp),
                        textStyle = TextStyle(
                            color = look.colors.fieldForeground,
                            fontSize = look.metrics.fontSize,
                            fontFamily = look.metrics.fontFamily,
                        ),
                        cursorBrush = SolidColor(look.colors.foreground),
                    )
                }
            }
            JPanel(
                modifier = Modifier.fillMaxWidth(),
                background = Color(0xFF202020),
                border = SwingBorder.Line(look.colors.fieldBorder),
            ) {
                BasicText(
                    text = code,
                    modifier = Modifier.fillMaxWidth().padding(8.dp),
                    style = TextStyle(
                        color = Color(0xFFC8C8C8),
                        fontSize = 12.sp,
                        fontFamily = look.metrics.fontFamily,
                    ),
                )
            }
            HintText("The selection colours come from LocalTextSelectionColors; the span highlight is independent.")
        }
    }
}

// ---------------------------------------------------------------------------
// 2. SelectionHighlightPainter
// ---------------------------------------------------------------------------

@Composable
fun SelectionHighlightPainterTip() {
    val look = LocalSwingLookAndFeel.current
    var first by remember { mutableStateOf("12345") }
    var second by remember { mutableStateOf("0987654321") }
    var third by remember { mutableStateOf("123465789735") }
    val green = TextSelectionColors(handleColor = Color(0xFF2E7D32), backgroundColor = Color(0xFF66BB6A))
    val orange = TextSelectionColors(handleColor = Color(0xFFFF9800), backgroundColor = Color(0xFFFFCC80))
    fun fieldStyle() = TextStyle(
        color = look.colors.fieldForeground,
        fontSize = look.metrics.fontSize,
        fontFamily = look.metrics.fontFamily,
    )
    ScrollableExample {
        DemoSection("Default selection painter") {
            Box(
                Modifier
                    .fillMaxWidth()
                    .background(look.colors.fieldBackground)
                    .border(1.dp, look.colors.fieldBorder)
                    .padding(6.dp),
            ) {
                BasicTextField(first, { first = it }, Modifier.fillMaxWidth(), textStyle = fieldStyle(), singleLine = true)
            }
        }
        DemoSection("setSelectionColor + selected text colour") {
            Box(
                Modifier
                    .fillMaxWidth()
                    .background(look.colors.fieldBackground)
                    .border(1.dp, look.colors.fieldBorder)
                    .padding(6.dp),
            ) {
                CompositionLocalProvider(LocalTextSelectionColors provides green) {
                    BasicTextField(
                        second,
                        { second = it },
                        Modifier.fillMaxWidth(),
                        textStyle = fieldStyle().copy(color = Color(0xFFC62828)),
                        singleLine = true,
                    )
                }
            }
            HintText("Green selection background with red selected text, like setSelectionColor(...) and setSelectedTextColor(...).")
        }
        DemoSection("Custom selection painter with an accent underline") {
            Box(
                Modifier
                    .fillMaxWidth()
                    .background(look.colors.fieldBackground)
                    .border(1.dp, look.colors.fieldBorder)
                    .drawBehind {
                        drawRect(
                            color = Color(0xFFFF9800),
                            topLeft = Offset(0f, size.height - 2.dp.toPx()),
                            size = Size(size.width, 2.dp.toPx()),
                        )
                    }
                    .padding(6.dp),
            ) {
                CompositionLocalProvider(LocalTextSelectionColors provides orange) {
                    BasicTextField(third, { third = it }, Modifier.fillMaxWidth(), textStyle = fieldStyle(), singleLine = true)
                }
            }
            HintText("The orange underline mimics a custom HighlightPainter painting below the selected region.")
        }
        OutputBox("first: $first\nsecond: $second\nthird: $third")
    }
}

// ---------------------------------------------------------------------------
// 3. SemicircleGauge
// ---------------------------------------------------------------------------

@Composable
fun SemicircleGaugeTip() {
    val look = LocalSwingLookAndFeel.current
    var value by remember { mutableIntStateOf(0) }
    val scope = rememberCoroutineScope()
    val animatedB = remember { Animatable(0f) }
    val textMeasurer = rememberTextMeasurer()
    val labelStyle = TextStyle(
        color = look.colors.foreground,
        fontSize = 12.sp,
        fontFamily = look.metrics.fontFamily,
    )
    fun gaugeColor(fraction: Float): Color = when {
        fraction < 0.5f -> Color(0xFF43A047)
        fraction < 0.75f -> Color(0xFFFDD835)
        fraction < 0.9f -> Color(0xFFFB8C00)
        else -> Color(0xFFE53935)
    }
    ScrollableExample {
        DemoSection("Slider-driven gauge") {
            Canvas(Modifier.fillMaxWidth().height(150.dp)) {
                val stroke = 18.dp.toPx()
                val radius = minOf((size.width - stroke * 2f) / 2f, size.height - 20.dp.toPx())
                val diameter = radius * 2f
                val arcSize = Size(diameter, diameter)
                val topLeft = Offset((size.width - diameter) / 2f, size.height - radius)
                drawArc(
                    color = Color(0xFFDDDDDD),
                    startAngle = 180f,
                    sweepAngle = 180f,
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(stroke, cap = StrokeCap.Round),
                )
                drawArc(
                    color = gaugeColor(value / 200f),
                    startAngle = 180f,
                    sweepAngle = 180f * (value / 200f),
                    useCenter = false,
                    topLeft = topLeft,
                    size = arcSize,
                    style = Stroke(stroke, cap = StrokeCap.Round),
                )
                val label = textMeasurer.measure("$value km/h", labelStyle.copy(fontSize = 18.sp, fontWeight = FontWeight.Bold))
                drawText(label, topLeft = Offset((size.width - label.size.width) / 2f, size.height / 2f - 4.dp.toPx()))
                val minLabel = textMeasurer.measure("0", labelStyle)
                val maxLabel = textMeasurer.measure("200", labelStyle)
                drawText(minLabel, topLeft = Offset(topLeft.x, size.height - 14.dp.toPx()))
                drawText(maxLabel, topLeft = Offset(topLeft.x + diameter - maxLabel.size.width, size.height - 14.dp.toPx()))
            }
            JSlider(value, { value = it }, Modifier.fillMaxWidth(), max = 200, paintTicks = true, majorTickSpacing = 20)
            JLabel("value: $value")
        }
        DemoSection("Animated gauge") {
            Canvas(Modifier.fillMaxWidth().height(130.dp)) {
                val stroke = 16.dp.toPx()
                val radius = minOf((size.width - stroke * 2f) / 2f, size.height - 18.dp.toPx())
                val diameter = radius * 2f
                val arcSize = Size(diameter, diameter)
                val topLeft = Offset((size.width - diameter) / 2f, size.height - radius)
                drawArc(
                    Color(0xFFDDDDDD), 180f, 180f, false, topLeft, arcSize,
                    style = Stroke(stroke, cap = StrokeCap.Round),
                )
                drawArc(
                    gaugeColor(animatedB.value), 180f, 180f * animatedB.value, false, topLeft, arcSize,
                    style = Stroke(stroke, cap = StrokeCap.Round),
                )
                val label = textMeasurer.measure("${(animatedB.value * 200).roundToInt()} km/h", labelStyle)
                drawText(label, topLeft = Offset((size.width - label.size.width) / 2f, size.height / 2f))
            }
            DemoRow {
                JButton("start", {
                    scope.launch {
                        animatedB.snapTo(0f)
                        animatedB.animateTo(1f, tween(900))
                    }
                })
                JButton("reset", { scope.launch { animatedB.snapTo(0f) } })
            }
            HintText("The second gauge animates to its maximum with a 900 ms tween.")
        }
    }
}

// ---------------------------------------------------------------------------
// 4. SeparatorOnTextPane
// ---------------------------------------------------------------------------

@Composable
fun SeparatorOnTextPaneTip() {
    val look = LocalSwingLookAndFeel.current
    var matte by remember { mutableStateOf(true) }
    ScrollableExample {
        DemoSection("Inline separators in a text pane") {
            JCheckBox("MatteBorder1 (red line)", matte, { matte = it })
            JLabel("<hr>:")
            Box(
                Modifier.fillMaxWidth().height(1.dp).background(look.colors.border),
            )
            JLabel("JSeparator: ")
            Box(
                Modifier.fillMaxWidth().height(1.dp).background(look.colors.border),
            )
            JLabel("MatteBorder1: ")
            Box(
                Modifier.fillMaxWidth().height(1.dp).background(
                    if (matte) Color(0xFFE53935) else look.colors.border,
                ),
            )
            JLabel("HTML <hr> is represented by the plain JSeparator line above.")
            HintText("Text components can embed components such as JSeparator or a label with a matte border between lines.")
        }
        OutputBox("Matte border colour: ${if (matte) "#E53935" else "theme border"}")
    }
}

// ---------------------------------------------------------------------------
// 5. SetColumns
// ---------------------------------------------------------------------------

@Composable
fun SetColumnsTip() {
    var field by remember { mutableStateOf("JTextField") }
    var password by remember { mutableStateOf("password") }
    var spinner by remember { mutableIntStateOf(20) }
    var comboIndex by remember { mutableIntStateOf(0) }
    var comboText by remember { mutableStateOf("editable item") }
    var columns20 by remember { mutableStateOf(true) }
    val inputWidth = if (columns20) 260.dp else 140.dp
    val comboItems = remember { listOf("item 0", "item 1", "item 2") }
    ScrollableExample {
        DemoSection("setColumns(20)") {
            JCheckBox("setColumns(20)", columns20, { columns20 = it })
            LabeledRow("JTextField:", labelWidth = 120.dp) {
                JTextField(field, { field = it }, Modifier.width(inputWidth))
            }
            LabeledRow("JPasswordField:", labelWidth = 120.dp) {
                JPasswordField(password, { password = it }, Modifier.width(inputWidth))
            }
            LabeledRow("JSpinner:", labelWidth = 120.dp) {
                JSpinner(spinner, { spinner = it }, Modifier.width(inputWidth), min = 0, max = 999)
            }
            LabeledRow("JComboBox:", labelWidth = 120.dp) {
                JComboBox(
                    items = comboItems,
                    selectedIndex = comboIndex,
                    onSelectedIndexChange = {
                        comboIndex = it
                        comboText = comboItems[it]
                    },
                    modifier = Modifier.width(inputWidth),
                    editable = true,
                    text = comboText,
                    onTextChange = { comboText = it },
                )
            }
            HintText("Columns are a preferred width in characters; the editable combo box editor follows the same request.")
        }
        OutputBox("columns: ${if (columns20) 20 else 5}\ncombo text: $comboText")
    }
}

// ---------------------------------------------------------------------------
// 6. SevenSegmentDigitalClock
// ---------------------------------------------------------------------------

@Composable
fun SevenSegmentDigitalClockTip() {
    val look = LocalSwingLookAndFeel.current
    val time = rememberLocalTime()
    val hours = time.hour
    val minutes = time.minute
    val seconds = time.second
    val pulse by rememberInfiniteTransition(label = "colon").animateFloat(
        initialValue = 0.25f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(500, easing = LinearEasing), RepeatMode.Reverse),
        label = "colon-alpha",
    )
    fun digits(value: Int) = listOf(value / 10, value % 10)
    val h = digits(hours)
    val m = digits(minutes)
    val s = digits(seconds)
    ScrollableExample {
        DemoSection("Seven-segment clock") {
            Canvas(Modifier.fillMaxWidth().height(120.dp)) {
                val digitWidth = size.width * 0.075f
                val digitHeight = digitWidth * 1.9f
                val gap = size.width * 0.018f
                val y = (size.height - digitHeight) / 2f
                val off = look.colors.disabledForeground.copy(alpha = 0.35f)
                val on = look.colors.foreground
                var x = size.width * 0.045f
                drawGroup19Digit(h[0], x, y, digitWidth, digitHeight, on, off)
                x += digitWidth + gap
                drawGroup19Digit(h[1], x, y, digitWidth, digitHeight, on, off)
                x += digitWidth + gap * 1.5f
                val dotRadius = digitWidth * 0.11f
                drawCircle(on.copy(alpha = pulse), dotRadius, Offset(x, y + digitHeight * 0.34f))
                drawCircle(on.copy(alpha = pulse), dotRadius, Offset(x, y + digitHeight * 0.66f))
                x += gap * 2.2f
                drawGroup19Digit(m[0], x, y, digitWidth, digitHeight, on, off)
                x += digitWidth + gap
                drawGroup19Digit(m[1], x, y, digitWidth, digitHeight, on, off)
                x += digitWidth + gap * 1.5f
                drawCircle(on.copy(alpha = pulse), dotRadius, Offset(x, y + digitHeight * 0.34f))
                drawCircle(on.copy(alpha = pulse), dotRadius, Offset(x, y + digitHeight * 0.66f))
                x += gap * 2.2f
                val smallHeight = digitHeight * 0.62f
                val smallY = y + digitHeight - smallHeight
                drawGroup19Digit(s[0], x, smallY, digitWidth * 0.72f, smallHeight, on, off)
                x += digitWidth * 0.72f + gap
                drawGroup19Digit(s[1], x, smallY, digitWidth * 0.72f, smallHeight, on, off)
            }
            JLabel("${hours.toString().padStart(2, '0')}:${minutes.toString().padStart(2, '0')}:${seconds.toString().padStart(2, '0')}")
            HintText("The digits show local time, with a pulsing separator between each pair.")
        }
    }
}

// ---------------------------------------------------------------------------
// 7. ShimmerLabel
// ---------------------------------------------------------------------------

@Composable
fun ShimmerLabelTip() {
    val look = LocalSwingLookAndFeel.current
    val transition = rememberInfiniteTransition(label = "shimmer")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1600, easing = LinearEasing), RepeatMode.Restart),
        label = "shimmer-progress",
    )
    val textMeasurer = rememberTextMeasurer()
    val style = TextStyle(
        color = look.colors.foreground,
        fontSize = 30.sp,
        fontWeight = FontWeight.Bold,
        fontFamily = look.metrics.fontFamily,
    )
    ScrollableExample {
        DemoSection("Shimmer label") {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(90.dp)
                    .background(look.colors.panelBackground),
            ) {
                Canvas(Modifier.fillMaxSize()) {
                    val layout = textMeasurer.measure("JLayer Shimmer Label", style)
                    val x = (size.width - layout.size.width) / 2f
                    val y = (size.height - layout.size.height) / 2f
                    drawText(layout, topLeft = Offset(x, y))
                    val bandWidth = size.width * 0.28f
                    val sweep = -bandWidth + (size.width + bandWidth * 2f) * progress
                    val brush = Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(alpha = 0f),
                            Color.White.copy(alpha = 0.75f),
                            Color.White.copy(alpha = 0f),
                        ),
                        start = Offset(sweep, 0f),
                        end = Offset(sweep + bandWidth, size.height),
                    )
                    drawRect(brush = brush, topLeft = Offset(x, y), size = Size(layout.size.width.toFloat(), layout.size.height.toFloat()))
                }
            }
            HintText("A translucent white band sweeps across the label text with a repeating linear animation.")
        }
    }
}

// ---------------------------------------------------------------------------
// 8. ShowMnemonics
// ---------------------------------------------------------------------------

@Composable
fun ShowMnemonicsTip() {
    val look = LocalSwingLookAndFeel.current
    var show by remember { mutableStateOf(true) }
    var clicks by remember { mutableIntStateOf(0) }
    val menus = listOf("File", "Edit", "Help")
    val items = mapOf(
        "File" to listOf("Open", "Save", "Exit"),
        "Edit" to listOf("Cut", "Copy", "Paste"),
    )
    val baseStyle = TextStyle(
        color = look.colors.foreground,
        fontSize = look.metrics.fontSize,
        fontFamily = look.metrics.fontFamily,
    )
    ScrollableExample {
        DemoSection("Button.showMnemonics") {
            JCheckBox("Show mnemonics", show, { show = it })
            DemoRow {
                JButton("JButton", { clicks++ }, Modifier.width(120.dp))
                JLabel(if (show) "Alt+J is underlined" else "mnemonics hidden")
            }
            Row(horizontalArrangement = Arrangement.spacedBy(18.dp)) {
                menus.forEach { menu ->
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        BasicText(group19Mnemonic(menu, show), style = baseStyle.copy(fontWeight = FontWeight.Bold))
                        items[menu].orEmpty().forEach { item ->
                            BasicText(group19Mnemonic(item, show), style = baseStyle)
                        }
                    }
                }
            }
            HintText("Mnemonics underline the first character while the option is enabled; Alt+letter activates the control.")
        }
        OutputBox("Button.showMnemonics = $show\nbutton clicks = $clicks")
    }
}

// ---------------------------------------------------------------------------
// 9. ShowOrHideWithoutClickingPopupMenu
// ---------------------------------------------------------------------------

@Composable
fun ShowOrHideWithoutClickingPopupMenuTip() {
    var exitOpen by remember { mutableStateOf(false) }
    var autoOpen by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("No command selected.") }
    val colors = listOf("BLUE", "CYAN", "GREEN", "MAGENTA", "ORANGE", "RED", "YELLOW")
    fun entries(): List<JMenuItemModel> = colors.map { name ->
        JMenuItemModel.Radio(
            text = name,
            checked = status.contains(name),
            onClick = {
                status = "Selected JRadioButton command: $name"
                exitOpen = false
                autoOpen = false
            },
        )
    }
    ScrollableExample {
        DemoSection("Open a popup on hover") {
            DemoRow {
                Box {
                    val source = remember { MutableInteractionSource() }
                    val hovered by source.collectIsHoveredAsState()
                    LaunchedEffect(hovered) { if (hovered) exitOpen = true }
                    JButton(
                        "hover: stay-open",
                        { exitOpen = !exitOpen },
                        Modifier.width(170.dp).hoverable(source),
                    )
                    JPopupMenu(
                        entries = entries(),
                        visible = exitOpen,
                        onDismissRequest = { exitOpen = false },
                        offset = IntOffset(0, 30),
                    )
                }
                Box {
                    val source = remember { MutableInteractionSource() }
                    val hovered by source.collectIsHoveredAsState()
                    LaunchedEffect(hovered) { if (hovered) autoOpen = true }
                    LaunchedEffect(autoOpen) {
                        if (autoOpen) {
                            delay(2500)
                            autoOpen = false
                        }
                    }
                    JButton(
                        "hover: auto-close",
                        { autoOpen = !autoOpen },
                        Modifier.width(170.dp).hoverable(source),
                    )
                    JPopupMenu(
                        entries = entries(),
                        visible = autoOpen,
                        onDismissRequest = { autoOpen = false },
                        offset = IntOffset(0, 30),
                    )
                }
            }
            HintText("Hovering a toolbar button opens its menu without a click; the first stays open, the second closes itself after 2.5 s.")
        }
        OutputBox(status)
    }
}

// ---------------------------------------------------------------------------
// 10. ShowPopupOnNavigation
// ---------------------------------------------------------------------------

@Composable
fun ShowPopupOnNavigationTip() {
    var selected by remember { mutableIntStateOf(5) }
    var showOnNavigation by remember { mutableStateOf(true) }
    var editable by remember { mutableStateOf(false) }
    var popupOpen by remember { mutableStateOf(false) }
    val items = remember { (0 until 10).map { "item: $it" } }
    var comboText by remember { mutableStateOf(items[5]) }
    fun navigate(delta: Int) {
        if (showOnNavigation) {
            popupOpen = true
        } else {
            selected = (selected + delta).coerceIn(0, items.lastIndex)
        }
    }
    ScrollableExample {
        DemoSection("ComboBox.showPopupOnNavigation") {
            JLabel("This setting only responds to the upwards arrow key ↑")
            JCheckBox("ComboBox.showPopupOnNavigation", showOnNavigation, { showOnNavigation = it })
            JCheckBox("isEditable", editable, { editable = it })
            Box {
                JComboBox(
                    items = items,
                    selectedIndex = selected,
                    onSelectedIndexChange = {
                        selected = it
                        comboText = items[it]
                    },
                    modifier = Modifier.width(240.dp),
                    editable = editable,
                    text = comboText,
                    onTextChange = { comboText = it },
                )
                JPopupMenu(
                    entries = items.mapIndexed { index, label ->
                        JMenuItemModel.Radio(
                            text = label,
                            checked = index == selected,
                            onClick = {
                                selected = index
                                comboText = items[index]
                                popupOpen = false
                            },
                        )
                    },
                    visible = popupOpen,
                    onDismissRequest = { popupOpen = false },
                    offset = IntOffset(0, 30),
                    minWidth = 200.dp,
                )
            }
            DemoRow {
                JButton("↑", { navigate(-1) }, Modifier.width(48.dp))
                JButton("↓", { navigate(1) }, Modifier.width(48.dp))
                JLabel("selected: ${items[selected]}")
            }
            HintText("With the option enabled, arrow navigation opens the popup; otherwise the selection moves directly.")
        }
        OutputBox("selectedIndex = $selected\nshowPopupOnNavigation = $showOnNavigation")
    }
}

// ---------------------------------------------------------------------------
// 11. ShowingDisplayableVisible
// ---------------------------------------------------------------------------

@Composable
fun ShowingDisplayableVisibleTip() {
    var visible by remember { mutableStateOf(true) }
    var enabled by remember { mutableStateOf(true) }
    var inTab by remember { mutableStateOf(true) }
    var clicks by remember { mutableIntStateOf(0) }
    var events by remember { mutableIntStateOf(0) }
    val showing = visible && inTab
    val displayable = inTab
    ScrollableExample {
        DemoSection("isVisible / isShowing / isDisplayable") {
            JCheckBox("setVisible", visible, { visible = it; events++ })
            JCheckBox("setEnabled", enabled, { enabled = it; events++ })
            JCheckBox("attached to tab (displayable)", inTab, { inTab = it; events++ })
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(70.dp)
                    .background(LocalSwingLookAndFeel.current.colors.panelBackground)
                    .border(1.dp, LocalSwingLookAndFeel.current.colors.border),
            ) {
                if (inTab && visible) {
                    JButton("JButton JButton", { clicks++; events++ }, Modifier.align(Alignment.Center).width(180.dp), enabled = enabled)
                } else {
                    JLabel(
                        text = if (!inTab) "component is not displayable" else "component is not showing",
                        modifier = Modifier.align(Alignment.Center),
                        color = LocalSwingLookAndFeel.current.colors.disabledForeground,
                    )
                }
            }
            DemoRow {
                JButton("fire hierarchy event", { events++ })
                JLabel("events: $events, clicks: $clicks")
            }
            HintText("A component can be visible but not showing when its tab or window is not showing.")
        }
        OutputBox(
            "isDisplayable: $displayable\nisShowing: $showing\nisVisible: $visible\nisEnabled: $enabled",
            emphasis = true,
        )
    }
}

// ---------------------------------------------------------------------------
// 12. SimpleSyntaxHighlight
// ---------------------------------------------------------------------------

@Composable
fun SimpleSyntaxHighlightTip() {
    var text by remember { mutableStateOf("red green, blue.\n  red-green;blue.") }
    ScrollableExample {
        DemoSection("Simple syntax highlighting") {
            JTextField(text, { text = it }, Modifier.fillMaxWidth(), placeholder = "Type red, green or blue")
            JScrollPane(Modifier.fillMaxWidth().height(170.dp), border = SwingBorder.Line()) {
                JTextPane(
                    text = group19SyntaxText(text),
                    modifier = Modifier.fillMaxWidth(),
                    editable = false,
                )
            }
            DemoRow {
                listOf("red" to Color(0xFFD32F2F), "green" to Color(0xFF2E7D32), "blue" to Color(0xFF1565C0))
                    .forEach { (name, color) ->
                        ColorSwatch(color, Modifier.size(18.dp))
                        JLabel(name)
                    }
            }
            HintText("Tokens are split on whitespace and punctuation; the styles come from the style table for each colour.")
        }
    }
}

// ---------------------------------------------------------------------------
// 13. SingleAndDoubleClicksOnTrayIcon
// ---------------------------------------------------------------------------

@Composable
fun SingleAndDoubleClicksOnTrayIconTip() {
    val look = LocalSwingLookAndFeel.current
    var popupOpen by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("Click the tray icon once for the menu, twice to restore the window.") }
    val entries = listOf(
        JMenuItemModel.Action("Quick access", {
            status = "Quick access selected"
            popupOpen = false
        }),
        JMenuItemModel.Action("Settings", {
            status = "Settings selected"
            popupOpen = false
        }),
        JMenuItemModel.Separator,
        JMenuItemModel.Action("Documentation", { status = "Documentation selected" }),
        JMenuItemModel.Action("Exit", {
            status = "Exit selected (mock tray icon)"
            popupOpen = false
        }),
    )
    ScrollableExample {
        DemoSection("Tray icon click counts") {
            Box(Modifier.height(110.dp)) {
                Box(
                    Modifier
                        .align(Alignment.TopStart)
                        .size(54.dp)
                        .background(look.colors.panelBackground, RoundedCornerShape(10.dp))
                        .border(1.dp, look.colors.border, RoundedCornerShape(10.dp))
                        .pointerInput(Unit) {
                            detectTapGestures(
                                onTap = {
                                    popupOpen = true
                                    status = "single click: popup menu"
                                },
                                onDoubleTap = {
                                    popupOpen = false
                                    status = "double click: restore window"
                                },
                            )
                        },
                ) {
                    Canvas(Modifier.fillMaxSize().padding(10.dp)) {
                        drawCircle(look.colors.accent, size.minDimension * 0.28f, center)
                        drawCircle(look.colors.foreground, size.minDimension * 0.08f, Offset(size.width * 0.38f, size.height * 0.42f))
                        drawCircle(look.colors.foreground, size.minDimension * 0.08f, Offset(size.width * 0.62f, size.height * 0.42f))
                        drawArc(
                            color = look.colors.foreground,
                            startAngle = 20f,
                            sweepAngle = 140f,
                            useCenter = false,
                            topLeft = Offset(size.width * 0.28f, size.height * 0.38f),
                            size = Size(size.width * 0.44f, size.height * 0.32f),
                            style = Stroke(2.dp.toPx(), cap = StrokeCap.Round),
                        )
                    }
                }
                JPopupMenu(
                    entries = entries,
                    visible = popupOpen,
                    onDismissRequest = { popupOpen = false },
                    offset = IntOffset(0, 58),
                )
            }
            HintText("A single click opens the tray menu; a double click is handled separately and restores the window.")
        }
        OutputBox(status)
    }
}

// ---------------------------------------------------------------------------
// 14. SingleClickCellEdit
// ---------------------------------------------------------------------------

@Composable
fun SingleClickCellEditTip() {
    val look = LocalSwingLookAndFeel.current
    val data = remember {
        mutableStateOf(
            listOf(
                listOf("aaa", "eee", "ddd"),
                listOf("bbb", "fff", "ggg"),
                listOf("ccc", "hhh", "iii"),
            ),
        )
    }
    var singleClick by remember { mutableStateOf(true) }
    var editingRow by remember { mutableIntStateOf(-1) }
    var editingColumn by remember { mutableIntStateOf(-1) }
    var draft by remember { mutableStateOf("") }
    var log by remember { mutableStateOf("Double-click a cell, or single-click after enabling the option.") }

    fun startEditing(row: Int, column: Int) {
        editingRow = row
        editingColumn = column
        draft = data.value[row][column]
        log = "Editing cell ($row, $column)"
    }

    fun commit() {
        if (editingRow in data.value.indices && editingColumn in 0..2) {
            data.value = data.value.mapIndexed { row, cells ->
                if (row == editingRow) cells.toMutableList().also { it[editingColumn] = draft } else cells
            }
            log = "Committed '$draft' to (${editingRow}, ${editingColumn})"
        }
        editingRow = -1
        editingColumn = -1
    }

    ScrollableExample {
        DemoSection("Edit a cell on a single click") {
            JCheckBox("edit the cell on single click", singleClick, { singleClick = it })
            Box(
                Modifier
                    .fillMaxWidth()
                    .border(1.dp, look.colors.border)
                    .background(look.colors.fieldBackground),
            ) {
                Column {
                    Row(Modifier.fillMaxWidth().background(look.colors.tableHeaderBackground)) {
                        listOf("A", "B", "C").forEach { title ->
                            JLabel(
                                text = title,
                                modifier = Modifier.weight(1f).padding(6.dp),
                                fontWeight = FontWeight.Bold,
                            )
                        }
                    }
                    data.value.forEachIndexed { row, cells ->
                        Row(Modifier.fillMaxWidth()) {
                            cells.forEachIndexed { column, value ->
                                val editing = row == editingRow && column == editingColumn
                                Box(
                                    Modifier
                                        .weight(1f)
                                        .height(38.dp)
                                        .border(0.5.dp, look.colors.tableGrid)
                                        .pointerInput(singleClick, row, column) {
                                            detectTapGestures(
                                                onTap = {
                                                    if (singleClick) startEditing(row, column)
                                                },
                                                onDoubleTap = { startEditing(row, column) },
                                            )
                                        }
                                        .padding(4.dp),
                                    contentAlignment = Alignment.CenterStart,
                                ) {
                                    if (editing) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            BasicTextField(
                                                value = draft,
                                                onValueChange = { draft = it },
                                                modifier = Modifier.weight(1f),
                                                singleLine = true,
                                                textStyle = TextStyle(
                                                    color = look.colors.fieldForeground,
                                                    fontSize = look.metrics.fontSize,
                                                    fontFamily = look.metrics.fontFamily,
                                                ),
                                                cursorBrush = SolidColor(look.colors.foreground),
                                            )
                                            JButton("Set", { commit() }, Modifier.width(48.dp))
                                        }
                                    } else {
                                        JLabel(value)
                                    }
                                }
                            }
                        }
                    }
                }
            }
            HintText(if (singleClick) "Single click starts the inline editor." else "Double click starts the inline editor.")
        }
        OutputBox(log)
    }
}

// ---------------------------------------------------------------------------
// 15. SingleInstanceApplication
// ---------------------------------------------------------------------------

@Composable
fun SingleInstanceApplicationTip() {
    var running by remember { mutableStateOf(false) }
    var attempts by remember { mutableIntStateOf(0) }
    var status by remember { mutableStateOf("No instance is running.") }
    ScrollableExample {
        DemoSection("ServerSocket single-instance lock") {
            DemoRow {
                JButton("launch instance", {
                    attempts++
                    if (running) {
                        status = "An instance of the application is already running... (launch #$attempts rejected)"
                    } else {
                        running = true
                        status = "First instance acquired the single-instance lock."
                    }
                })
                JButton("launch second", {
                    attempts++
                    if (running) {
                        status = "An instance of the application is already running... (launch #$attempts rejected)"
                    } else {
                        running = true
                        status = "Started after the previous instance released the lock."
                    }
                })
                JButton("close instance", {
                    running = false
                    status = "Window closed; the server-socket lock is released."
                })
            }
            HintText("The lock is acquired before creating the frame; a second process shows a message instead of opening another window.")
        }
        OutputBox("running: $running\nlaunch attempts: $attempts\n$status")
    }
}

// ---------------------------------------------------------------------------
// 16. SingleInstanceService
// ---------------------------------------------------------------------------

@Composable
fun SingleInstanceServiceTip() {
    var running by remember { mutableStateOf(false) }
    var activations by remember { mutableIntStateOf(0) }
    var status by remember { mutableStateOf("Service not started.") }
    ScrollableExample {
        DemoSection("SingleInstanceService activations") {
            DemoRow {
                JButton("activate application", {
                    if (!running) {
                        running = true
                        activations = 0
                        status = "Service registered; first activation opened the window."
                    } else {
                        activations++
                        status = "already running: $activations"
                    }
                })
                JButton("stop service", {
                    running = false
                    status = "Service stopped."
                })
            }
            HintText("Each new activation is delivered to the listener instead of starting a second copy.")
        }
        OutputBox("running: $running\nnewActivations: $activations\n$status")
    }
}

// ---------------------------------------------------------------------------
// 17. SingleIntervalMouseSelection
// ---------------------------------------------------------------------------

@Composable
fun SingleIntervalMouseSelectionTip() {
    var monthOffset by remember { mutableIntStateOf(0) }
    var selected by remember { mutableStateOf<Set<Int>>(emptySet()) }
    val absoluteMonth = 2026 * 12 + monthOffset
    val year = absoluteMonth / 12
    val month = absoluteMonth % 12 + 1
    val monthNames = listOf(
        "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December",
    )
    val daysInMonth = when (month) {
        1, 3, 5, 7, 8, 10, 12 -> 31
        4, 6, 9, 11 -> 30
        else -> if (year % 4 == 0) 29 else 28
    }
    val days = remember(month, year) { (1..daysInMonth).map { "Day $it" } }
    val first = selected.minOrNull()
    val last = selected.maxOrNull()
    val duration = if (first != null && last != null) last - first + 1 else 0
    ScrollableExample {
        DemoSection("Single interval selection") {
            DemoRow {
                JButton("<", {
                    monthOffset--
                    selected = emptySet()
                })
                JLabel("${monthNames[month - 1]} $year", fontWeight = FontWeight.Bold)
                JButton(">", {
                    monthOffset++
                    selected = emptySet()
                })
            }
            JScrollPane(Modifier.fillMaxWidth().height(220.dp), border = SwingBorder.Line()) {
                JList(
                    items = days,
                    selectedIndices = selected,
                    onSelectionChange = { selected = it },
                    selectionMode = SwingSelectionMode.MultipleInterval,
                )
            }
            HintText("Click the first day, then Shift-click another day to select a single interval.")
        }
        OutputBox(
            if (first == null || last == null) {
                "No selection."
            } else {
                "Selected: ${days[first]} .. ${days[last]}\nDays in interval: $duration"
            },
        )
    }
}

// ---------------------------------------------------------------------------
// 18. SingleThreadExecutor
// ---------------------------------------------------------------------------

@Composable
fun SingleThreadExecutorTip() {
    val look = LocalSwingLookAndFeel.current
    var jobs by remember { mutableStateOf(listOf<Group19Job>()) }
    var nextId by remember { mutableIntStateOf(1) }
    var selectedId by remember { mutableIntStateOf(-1) }
    LaunchedEffect(Unit) {
        while (true) {
            delay(140)
            val current = jobs
            val active = current.firstOrNull { it.status == "Running" || it.status == "Waiting" }
            if (active != null) {
                jobs = current.map { job ->
                    when {
                        job.id != active.id -> job
                        job.progress >= 100 -> job.copy(progress = 100, status = "Done")
                        job.status == "Waiting" -> job.copy(status = "Running")
                        else -> {
                            val progress = (job.progress + 7).coerceAtMost(100)
                            job.copy(progress = progress, status = if (progress >= 100) "Done" else "Running")
                        }
                    }
                }
            }
        }
    }
    ScrollableExample {
        DemoSection("Single-thread executor progress") {
            DemoRow {
                JButton("add task", {
                    jobs = jobs + Group19Job(nextId, "task ${nextId}", 0, "Waiting")
                    nextId++
                })
                JButton("cancel selected", {
                    jobs = jobs.map { job ->
                        if (job.id == selectedId && job.status != "Done") job.copy(status = "Cancelled") else job
                    }
                })
                JButton("delete selected", {
                    jobs = jobs.filterNot { it.id == selectedId }
                    selectedId = -1
                })
            }
            Box(
                Modifier.fillMaxWidth().border(1.dp, look.colors.border).background(look.colors.fieldBackground),
            ) {
                Column {
                    Row(Modifier.fillMaxWidth().background(look.colors.tableHeaderBackground)) {
                        JLabel("No.", Modifier.width(48.dp).padding(6.dp), fontWeight = FontWeight.Bold)
                        JLabel("Name", Modifier.width(100.dp).padding(6.dp), fontWeight = FontWeight.Bold)
                        JLabel("Progress", Modifier.weight(1f).padding(6.dp), fontWeight = FontWeight.Bold)
                    }
                    if (jobs.isEmpty()) {
                        JLabel("No tasks. Use add task to queue work.", Modifier.padding(8.dp))
                    }
                    jobs.forEach { job ->
                        val background = if (job.id == selectedId) {
                            look.colors.selectionBackground
                        } else {
                            Color.Transparent
                        }
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .background(background)
                                .clickable { selectedId = job.id }
                                .padding(horizontal = 2.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            JLabel(job.id.toString(), Modifier.width(48.dp).padding(6.dp))
                            JLabel(job.name, Modifier.width(100.dp).padding(6.dp))
                            JProgressBar(
                                value = job.progress,
                                modifier = Modifier.weight(1f).padding(6.dp),
                                stringPainted = true,
                                string = "${job.status} ${job.progress}%",
                            )
                        }
                    }
                }
            }
            HintText("All workers share one executor: only the first queued task advances; the rest wait.")
        }
        OutputBox("queued: ${jobs.count { it.status == "Waiting" }}, done: ${jobs.count { it.status == "Done" }}")
    }
}

// ---------------------------------------------------------------------------
// 19. SizeLayoutManager
// ---------------------------------------------------------------------------

@Composable
fun SizeLayoutManagerTip() {
    var selectedA by remember { mutableIntStateOf(0) }
    var selectedB by remember { mutableIntStateOf(0) }
    ScrollableExample {
        DemoSection("Preferred size follows the selection") {
            DemoRow {
                listOf("a1", "a2", "a3").forEachIndexed { index, label ->
                    val selected = selectedA == index
                    val size = if (selected) 80.dp else 50.dp
                    JToggleButton(
                        text = label,
                        selected = selected,
                        onSelectedChange = { checked -> if (checked) selectedA = index },
                        modifier = Modifier.size(size),
                    )
                }
            }
            HintText("The selected toggle button requests 80×80 while the others request 50×50; the layout manager reflows the row.")
        }
        DemoSection("Custom layout keeps the row centered") {
            Row(
                Modifier.fillMaxWidth().height(90.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                listOf("b1", "b2", "b3").forEachIndexed { index, label ->
                    val selected = selectedB == index
                    val size = if (selected) 80.dp else 50.dp
                    JToggleButton(
                        text = label,
                        selected = selected,
                        onSelectedChange = { checked -> if (checked) selectedB = index },
                        modifier = Modifier.size(size).padding(2.dp),
                    )
                }
            }
            HintText("This row is arranged manually; the selected button gets the larger cell and stays vertically centered.")
        }
        OutputBox("first row selected: a${selectedA + 1}\nsecond row selected: b${selectedB + 1}")
    }
}

// ---------------------------------------------------------------------------
// 20. SlideInNotificationWindow
// ---------------------------------------------------------------------------

@Composable
fun SlideInNotificationWindowTip() {
    val look = LocalSwingLookAndFeel.current
    val scope = rememberCoroutineScope()
    val progress = remember { Animatable(0f) }
    val easeIn = CubicBezierEasing(0.42f, 0f, 1f, 1f)
    val easeOut = CubicBezierEasing(0f, 0f, 0.58f, 1f)
    val easeInOut = CubicBezierEasing(0.42f, 0f, 0.58f, 1f)
    var easingName by remember { mutableStateOf("easeIn") }
    fun slide(name: String, easing: androidx.compose.animation.core.Easing) {
        easingName = name
        scope.launch {
            progress.snapTo(0f)
            progress.animateTo(1f, tween(600, easing = easing))
        }
    }
    ScrollableExample {
        DemoSection("Slide-in warning window") {
            DemoRow {
                JButton("easeIn", { slide("easeIn", easeIn) })
                JButton("easeOut", { slide("easeOut", easeOut) })
                JButton("easeInOut", { slide("easeInOut", easeInOut) })
            }
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(170.dp)
                    .background(look.colors.desktopBackground)
                    .border(1.dp, look.colors.border),
            ) {
                JPanel(
                    modifier = Modifier
                        .width(290.dp)
                        .align(Alignment.BottomCenter)
                        .offset { IntOffset(0, ((1f - progress.value) * 145.dp.toPx()).roundToInt()) },
                    background = look.colors.panelBackground,
                    border = SwingBorder.Line(look.colors.border),
                ) {
                    Column(
                        Modifier.fillMaxWidth().padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            JLabel("Warning", fontWeight = FontWeight.Bold, color = Color(0xFFB26A00))
                            JButton("×", {
                                scope.launch { progress.animateTo(0f, tween(200)) }
                            }, Modifier.size(28.dp))
                        }
                        JLabel("This is a slide-in notification. It animates from the bottom edge.")
                        JButton("OK", {
                            scope.launch { progress.animateTo(0f, tween(200)) }
                        }, Modifier.width(90.dp))
                    }
                }
            }
            HintText("Each button restarts the slide with a different easing curve; easing: $easingName.")
        }
    }
}

// ---------------------------------------------------------------------------
// 21. SlideTableRows
// ---------------------------------------------------------------------------

@Composable
fun SlideTableRowsTip() {
    val look = LocalSwingLookAndFeel.current
    val scope = rememberCoroutineScope()
    var rows by remember {
        mutableStateOf(
            listOf(
                Triple("aaa", "12", true),
                Triple("bbb", "5", false),
                Triple("CCC", "92", true),
                Triple("DDD", "0", false),
            ),
        )
    }
    var selected by remember { mutableIntStateOf(0) }
    var expanded by remember { mutableStateOf(true) }
    var counter by remember { mutableIntStateOf(1) }
    val rowHeight by animateFloatAsState(if (expanded) 34f else 4f, tween(220), label = "row-height")
    ScrollableExample {
        DemoSection("Animate row heights") {
            DemoRow {
                JButton("add", {
                    expanded = false
                    rows = rows + Triple("New $counter", "${counter * 3}", false)
                    counter++
                    scope.launch {
                        delay(30)
                        expanded = true
                    }
                })
                JButton("delete selected", {
                    if (selected in rows.indices) {
                        expanded = false
                        val index = selected
                        scope.launch {
                            delay(240)
                            rows = rows.filterIndexed { i, _ -> i != index }
                            selected = selected.coerceAtMost(rows.lastIndex.coerceAtLeast(0))
                            expanded = true
                        }
                    }
                })
            }
            Box(
                Modifier.fillMaxWidth().border(1.dp, look.colors.border).background(look.colors.fieldBackground),
            ) {
                Column {
                    Row(Modifier.fillMaxWidth().background(look.colors.tableHeaderBackground)) {
                        JLabel("String", Modifier.weight(1f).padding(6.dp), fontWeight = FontWeight.Bold)
                        JLabel("Integer", Modifier.width(80.dp).padding(6.dp), fontWeight = FontWeight.Bold)
                        JLabel("Boolean", Modifier.width(80.dp).padding(6.dp), fontWeight = FontWeight.Bold)
                    }
                    rows.forEachIndexed { index, row ->
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .height(rowHeight.dp)
                                .background(if (selected == index) look.colors.selectionBackground else Color.Transparent)
                                .clickable { selected = index }
                                .animateContentSize()
                                .padding(horizontal = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            if (rowHeight > 10f) {
                                JLabel(row.first, Modifier.weight(1f))
                                JLabel(row.second, Modifier.width(80.dp))
                                JLabel(row.third.toString(), Modifier.width(80.dp))
                            }
                        }
                    }
                }
            }
            HintText("Added rows animate down from 4 px to 24 px; deleted rows collapse before being removed.")
        }
        OutputBox("rows: ${rows.size}, selected: ${rows.getOrNull(selected)?.first ?: "(none)"}")
    }
}

// ---------------------------------------------------------------------------
// 22. SliderAltTrackColor
// ---------------------------------------------------------------------------

@Composable
fun SliderAltTrackColorTip() {
    var a by remember { mutableIntStateOf(35) }
    var b by remember { mutableIntStateOf(35) }
    var c by remember { mutableIntStateOf(35) }
    ScrollableExample {
        DemoSection("Slider.altTrackColor = RED") {
            LabeledRow("default") {
                Group19Slider(a, { a = it }, Modifier.width(320.dp))
                JLabel("$a")
            }
            LabeledRow("alt track") {
                Group19Slider(b, { b = it }, Modifier.width(320.dp), altColor = Color(0xFFE53935))
                JLabel("$b")
            }
            LabeledRow("inverted + alt") {
                Group19Slider(c, { c = it }, Modifier.width(320.dp), inverted = true, altColor = Color(0xFFE53935))
                JLabel("$c")
            }
            HintText("The red segment is the alternative track colour; the inverted slider paints it on the opposite side.")
        }
        OutputBox("default=$a, altTrack=$b, inverted=$c")
    }
}

// ---------------------------------------------------------------------------
// 23. SliderCurrentLabelColor
// ---------------------------------------------------------------------------

@Composable
fun SliderCurrentLabelColorTip() {
    val look = LocalSwingLookAndFeel.current
    var valueA by remember { mutableIntStateOf(40) }
    var valueB by remember { mutableIntStateOf(0) }
    ScrollableExample {
        DemoSection("Highlight the current tick label (0..100)") {
            Group19Slider(valueA, { valueA = it }, Modifier.fillMaxWidth(), tickStep = 10, snapStep = 10)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                listOf(0, 20, 40, 60, 80, 100).forEach { tick ->
                    JLabel(
                        text = tick.toString(),
                        color = if (valueA == tick) Color(0xFFD32F2F) else look.colors.foreground,
                        fontWeight = if (valueA == tick) FontWeight.Bold else null,
                    )
                }
            }
        }
        DemoSection("Highlight the current label (A..E)") {
            Group19Slider(valueB, { valueB = it }, Modifier.fillMaxWidth(), min = 0, max = 4, tickStep = 1, snapStep = 1)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                listOf("A", "B", "C", "D", "E").forEachIndexed { index, label ->
                    JLabel(
                        text = label,
                        color = if (valueB == index) Color(0xFFD32F2F) else look.colors.foreground,
                        fontWeight = if (valueB == index) FontWeight.Bold else null,
                    )
                }
            }
            HintText("A ChangeListener resets the previous label colour and marks the label matching the slider value.")
        }
        OutputBox("valueA=$valueA\nvalueB=${listOf("A", "B", "C", "D", "E")[valueB]}")
    }
}

// ---------------------------------------------------------------------------
// 24. SliderFocusBorder
// ---------------------------------------------------------------------------

@Composable
fun SliderFocusBorderTip() {
    val look = LocalSwingLookAndFeel.current
    var first by remember { mutableIntStateOf(25) }
    var second by remember { mutableIntStateOf(25) }
    ScrollableExample {
        DemoSection("Default focus border") {
            Group19Slider(first, { first = it }, Modifier.fillMaxWidth(), tickStep = 10, focusRing = true)
            HintText("Press Tab to focus the slider; the focus ring is painted around the whole control.")
        }
        DemoSection("Custom focus: brighten instead of a border") {
            Group19Slider(
                second,
                { second = it },
                Modifier.fillMaxWidth(),
                tickStep = 10,
                focusRing = false,
                focusTint = look.colors.controlHighlight,
            )
            HintText("This variant omits paintFocus and brightens the track background while it owns the focus.")
        }
        OutputBox("first=$first\nsecond=$second")
    }
}

// ---------------------------------------------------------------------------
// 25. SliderInTableCell
// ---------------------------------------------------------------------------

@Composable
fun SliderInTableCellTip() {
    val look = LocalSwingLookAndFeel.current
    var rowValues by remember { mutableStateOf(listOf(50, 13, 0, 20, 99)) }
    var selected by remember { mutableIntStateOf(0) }
    ScrollableExample {
        DemoSection("Slider renderer and editor in a cell") {
            Box(
                Modifier.fillMaxWidth().border(1.dp, look.colors.border).background(look.colors.fieldBackground),
            ) {
                Column {
                    Row(Modifier.fillMaxWidth().background(look.colors.tableHeaderBackground)) {
                        JLabel("Integer", Modifier.width(80.dp).padding(6.dp), fontWeight = FontWeight.Bold)
                        JLabel("Integer (slider)", Modifier.weight(1f).padding(6.dp), fontWeight = FontWeight.Bold)
                        JLabel("Boolean", Modifier.width(80.dp).padding(6.dp), fontWeight = FontWeight.Bold)
                    }
                    rowValues.forEachIndexed { index, value ->
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .background(if (selected == index) look.colors.selectionBackground else Color.Transparent)
                                .clickable { selected = index }
                                .padding(horizontal = 4.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            JLabel(value.toString(), Modifier.width(80.dp))
                            JSlider(
                                value = value,
                                onValueChange = { newValue ->
                                    rowValues = rowValues.toMutableList().also { it[index] = newValue }
                                },
                                modifier = Modifier.weight(1f),
                            )
                            JLabel((index % 2 == 0).toString(), Modifier.width(80.dp))
                        }
                    }
                }
            }
            HintText("The slider acts as both renderer and editor; editing it updates the Integer columns together.")
        }
        OutputBox("selected row: $selected\nrow value: ${rowValues[selected]}")
    }
}

// ---------------------------------------------------------------------------
// 26. SliderLabelAlignment
// ---------------------------------------------------------------------------

@Composable
fun SliderLabelAlignmentTip() {
    var first by remember { mutableIntStateOf(0) }
    var second by remember { mutableIntStateOf(4) }
    ScrollableExample {
        DemoSection("Default label alignment") {
            JSlider(
                value = first,
                onValueChange = { first = it },
                modifier = Modifier.fillMaxWidth(),
                min = 0,
                max = 4,
                paintTicks = true,
                paintLabels = true,
                majorTickSpacing = 1,
                labelTable = mapOf(0 to "Short", 4 to "Long"),
            )
        }
        DemoSection("Labels painted at the ends") {
            Group19Slider(second, { second = it }, Modifier.fillMaxWidth(), max = 4, tickStep = 1)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                JLabel("Short")
                JLabel("Long")
            }
            HintText("The default layout centers labels on ticks; a custom layer can paint 'Short' and 'Long' against the track ends.")
        }
        OutputBox("first=$first, second=$second")
    }
}

// ---------------------------------------------------------------------------
// 27. SliderLabelTable
// ---------------------------------------------------------------------------

@Composable
fun SliderLabelTableTip() {
    val look = LocalSwingLookAndFeel.current
    var iconValue by remember { mutableIntStateOf(0) }
    var numberValue by remember { mutableIntStateOf(0) }
    val numerals = listOf("零", "壱", "弐", "参", "肆", "伍", "陸", "漆", "捌", "玖", "拾")
    ScrollableExample {
        DemoSection("Icon label table") {
            Row(
                Modifier.fillMaxWidth().height(190.dp),
                horizontalArrangement = Arrangement.spacedBy(24.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                JSlider(
                    value = iconValue,
                    onValueChange = { iconValue = it },
                    modifier = Modifier.width(80.dp).height(160.dp),
                    min = 0,
                    max = 3,
                    orientation = SwingOrientation.Vertical,
                    paintTicks = true,
                    paintLabels = true,
                    majorTickSpacing = 1,
                    labelTable = mapOf(0 to "●", 1 to "◆", 2 to "▲", 3 to "★"),
                )
                JLabel("icon label: ${listOf("circle", "diamond", "triangle", "star")[iconValue]}")
            }
        }
        DemoSection("Coloured labels") {
            Group19Slider(numberValue, { numberValue = it }, Modifier.fillMaxWidth(), max = 10, tickStep = 1)
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                numerals.forEachIndexed { index, numeral ->
                    JLabel(
                        text = numeral,
                        color = Color(250, (100 - index * 10).coerceAtLeast(0), 10),
                        fontWeight = if (numberValue == index) FontWeight.Bold else null,
                    )
                }
            }
            HintText("The vertical slider uses an icon-like label table; the horizontal one uses coloured numeral labels.")
        }
        OutputBox("iconValue=$iconValue, numberValue=$numberValue (${numerals[numberValue]})")
    }
}

// ---------------------------------------------------------------------------
// 28. SliderMenuItem
// ---------------------------------------------------------------------------

@Composable
fun SliderMenuItemTip() {
    val look = LocalSwingLookAndFeel.current
    var open by remember { mutableStateOf(false) }
    var firstEnabled by remember { mutableStateOf(false) }
    var secondVisible by remember { mutableStateOf(false) }
    var firstValue by remember { mutableIntStateOf(40) }
    var secondValue by remember { mutableIntStateOf(60) }
    ScrollableExample {
        DemoSection("Slider embedded in a menu item") {
            Box(Modifier.height(260.dp)) {
                JButton("Show JSlider menu", { open = !open }, Modifier.width(180.dp))
                if (open) {
                    JPanel(
                        modifier = Modifier
                            .width(280.dp)
                            .offset(y = 32.dp),
                        background = look.colors.popupBackground,
                        border = SwingBorder.Line(look.colors.popupBorder),
                    ) {
                        Column(Modifier.fillMaxWidth().padding(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            JCheckBox("JCheckBox + JSlider", firstEnabled, { firstEnabled = it })
                            JSlider(
                                value = firstValue,
                                onValueChange = { firstValue = it },
                                modifier = Modifier.fillMaxWidth(),
                                enabled = firstEnabled,
                            )
                            JCheckBox("JCheckBoxMenuItem + JSlider", secondVisible, { secondVisible = it })
                            if (secondVisible) {
                                JSlider(
                                    value = secondValue,
                                    onValueChange = { secondValue = it },
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }
                            DemoRow {
                                JLabel("first=$firstValue second=$secondValue")
                                JButton("Close", { open = false }, Modifier.width(72.dp))
                            }
                        }
                    }
                }
            }
            HintText("The check box and check box menu item stay open while their embedded sliders are adjusted.")
        }
        OutputBox("menu open=$open, first=$firstValue, second=$secondValue")
    }
}

// ---------------------------------------------------------------------------
// 29. SliderTicksPosition
// ---------------------------------------------------------------------------

@Composable
fun SliderTicksPositionTip() {
    var showTicks by remember { mutableStateOf(true) }
    var showLabels by remember { mutableStateOf(false) }
    var horizontal by remember { mutableIntStateOf(40) }
    var vertical by remember { mutableIntStateOf(40) }
    var labeled by remember { mutableIntStateOf(40) }
    ScrollableExample {
        DemoSection("Tick placement and orientation") {
            JCheckBox("paintTicks", showTicks, { showTicks = it })
            JCheckBox("paintLabels", showLabels, { showLabels = it })
            LabeledRow("horizontal") {
                JSlider(
                    horizontal,
                    { horizontal = it },
                    Modifier.weight(1f),
                    paintTicks = showTicks,
                    paintLabels = showLabels,
                    majorTickSpacing = 20,
                    minorTickSpacing = 10,
                )
            }
            Row(
                Modifier.fillMaxWidth().height(170.dp),
                horizontalArrangement = Arrangement.spacedBy(30.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                JSlider(
                    vertical,
                    { vertical = it },
                    Modifier.width(80.dp).height(150.dp),
                    orientation = SwingOrientation.Vertical,
                    paintTicks = showTicks,
                    paintLabels = showLabels,
                    majorTickSpacing = 20,
                    minorTickSpacing = 10,
                )
                JSlider(
                    labeled,
                    { labeled = it },
                    Modifier.weight(1f),
                    paintTicks = showTicks,
                    paintLabels = showLabels,
                    majorTickSpacing = 20,
                    minorTickSpacing = 10,
                )
            }
            HintText("Ticks sit on the opposite side when the component orientation or slider UI flips the track.")
        }
        OutputBox("horizontal=$horizontal\nvertical=$vertical\nlabeled=$labeled")
    }
}

// ---------------------------------------------------------------------------
// 30. SliderWithArrowButtons
// ---------------------------------------------------------------------------

@Composable
fun SliderWithArrowButtonsTip() {
    var value by remember { mutableIntStateOf(0) }
    var autoRepeat by remember { mutableStateOf(false) }
    var direction by remember { mutableIntStateOf(0) }
    val percent = if (value >= 0) 100 + value else 100 + value / 10
    fun step(sign: Int) {
        val increment = when {
            value == 0 -> if (sign > 0) 10 else -50
            value > 0 -> sign * 10
            else -> sign * 50
        }
        value = (value + increment).coerceIn(-900, 900)
    }
    LaunchedEffect(autoRepeat, direction) {
        if (autoRepeat && direction != 0) {
            while (true) {
                delay(120)
                step(direction)
            }
        }
    }
    ScrollableExample {
        DemoSection("JSlider with arrow buttons") {
            DemoRow {
                JButton("-", {
                    direction = -1
                    step(-1)
                }, Modifier.size(32.dp))
                JSlider(
                    value = value,
                    onValueChange = { value = it },
                    modifier = Modifier.weight(1f),
                    min = -900,
                    max = 900,
                    paintTicks = true,
                    paintLabels = true,
                    majorTickSpacing = 900,
                    labelTable = mapOf(-900 to "10%", 0 to "100%", 900 to "1000%"),
                )
                JButton("+", {
                    direction = 1
                    step(1)
                }, Modifier.size(32.dp))
                JLabel(percent.toString() + "%", Modifier.width(64.dp), fontWeight = FontWeight.Bold)
            }
            JCheckBox("auto-repeat while selected", autoRepeat, { autoRepeat = it })
            HintText("The step is 10 units above zero and 50 below; the auto-repeat option repeats the last arrow every 120 ms.")
        }
        OutputBox("value=$value, $percent%")
    }
}

// ---------------------------------------------------------------------------
// 31. SmileyIconStyle
// ---------------------------------------------------------------------------

@Composable
private fun Group19Smiley(modifier: Modifier = Modifier, color: Color) {
    Canvas(modifier) {
        val stroke = 1.5.dp.toPx()
        drawCircle(color, size.minDimension / 2f - stroke, style = Stroke(stroke))
        drawCircle(color, size.minDimension * 0.07f, Offset(size.width * 0.36f, size.height * 0.4f))
        drawCircle(color, size.minDimension * 0.07f, Offset(size.width * 0.64f, size.height * 0.4f))
        drawArc(
            color = color,
            startAngle = 20f,
            sweepAngle = 140f,
            useCenter = false,
            topLeft = Offset(size.width * 0.28f, size.height * 0.35f),
            size = Size(size.width * 0.44f, size.height * 0.34f),
            style = Stroke(stroke, cap = StrokeCap.Round),
        )
    }
}

@Composable
fun SmileyIconStyleTip() {
    val look = LocalSwingLookAndFeel.current
    var text by remember { mutableStateOf("123 🙂 456 :) 789 :-) 000") }
    val style = TextStyle(
        color = look.colors.fieldForeground,
        fontSize = look.metrics.fontSize,
        fontFamily = look.metrics.fontFamily,
    )
    val smileCount = text.windowed(2, 1, partialWindows = false).count { it == ":)" }
    ScrollableExample {
        DemoSection("Replace :) with an icon") {
            JTextField(text, { text = it }, Modifier.fillMaxWidth())
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .background(look.colors.fieldBackground)
                    .border(1.dp, look.colors.fieldBorder)
                    .padding(8.dp),
                contentAlignment = Alignment.CenterStart,
            ) {
                Row(
                    Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    text.split(":)").forEachIndexed { index, part ->
                        if (index > 0) {
                            Group19Smiley(Modifier.size(20.dp).padding(2.dp), Color(0xFFD32F2F))
                        }
                        BasicText(part, style = style)
                    }
                }
            }
            HintText("Each :)\u0020token is replaced by a 16 px smiley icon; :-) remains plain text. Found $smileCount icon(s).")
        }
        OutputBox("text: $text\nsmileys: $smileCount")
    }
}

// ---------------------------------------------------------------------------
// 32. SmoothScroll
// ---------------------------------------------------------------------------

@Composable
fun SmoothScrollTip() {
    val look = LocalSwingLookAndFeel.current
    val density = LocalDensity.current
    val scrollState = rememberScrollState()
    val scope = rememberCoroutineScope()
    var line by remember { mutableIntStateOf(1) }
    var targetLine by remember { mutableIntStateOf(0) }
    val lineHeight = 18f
    LaunchedEffect(targetLine) {
        if (targetLine > 0) {
            val targetPx = with(density) { ((targetLine - 1) * lineHeight * 1.dp.toPx()).roundToInt() }
            scrollState.animateScrollTo(targetPx)
        }
    }
    ScrollableExample {
        DemoSection("Smooth scroll to a line") {
            DemoRow {
                JSpinner(line, { line = it }, Modifier.width(100.dp), min = 1, max = 300)
                JButton("Goto Line", {
                    targetLine = 0
                    scope.launch {
                        delay(1)
                        targetLine = line
                    }
                })
                JLabel("line $line of 300")
            }
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .border(1.dp, look.colors.fieldBorder)
                    .background(look.colors.fieldBackground),
            ) {
                Column(Modifier.fillMaxSize().verticalScroll(scrollState)) {
                    (1..300).forEach { index ->
                        Row(Modifier.fillMaxWidth().height(lineHeight.dp), verticalAlignment = Alignment.CenterVertically) {
                            JLabel(
                                text = index.toString().padStart(3, ' '),
                                modifier = Modifier.width(46.dp),
                                color = look.colors.disabledForeground,
                            )
                            JLabel("1111111111111", color = look.colors.fieldForeground)
                        }
                    }
                }
            }
            HintText("Goto Line animates the viewport with a halving step instead of jumping directly to the line.")
        }
        OutputBox("current line target: $line")
    }
}

// ---------------------------------------------------------------------------
// 33. SnapToTicksDrag
// ---------------------------------------------------------------------------

@Composable
fun SnapToTicksDragTip() {
    var plain by remember { mutableIntStateOf(50) }
    var snapped by remember { mutableIntStateOf(50) }
    var minorTicks by remember { mutableStateOf(true) }
    val snapStep = if (minorTicks) 5 else 10
    ScrollableExample {
        DemoSection("Default drag (no snapping)") {
            Group19Slider(plain, { plain = it }, Modifier.fillMaxWidth(), tickStep = 10)
            JLabel("value=$plain")
        }
        DemoSection("Custom drag snapping") {
            JCheckBox("JSlider.setMinorTickSpacing(5)", minorTicks, { minorTicks = it })
            Group19Slider(
                snapped,
                { snapped = it },
                Modifier.fillMaxWidth(),
                tickStep = if (minorTicks) 5 else 10,
                snapStep = snapStep,
            )
            JLabel("value=$snapped (snap step $snapStep)")
            HintText("The custom slider rounds the dragged value to the nearest minor tick, unlike the default slider drag.")
        }
        OutputBox("plain=$plain, snapped=$snapped, minorTickSpacing=${if (minorTicks) 5 else 0}")
    }
}

// ---------------------------------------------------------------------------
// 34. SoftClippedWindow
// ---------------------------------------------------------------------------

@Composable
fun SoftClippedWindowTip() {
    val look = LocalSwingLookAndFeel.current
    var mode by remember { mutableStateOf<String?>(null) }
    ScrollableExample {
        DemoSection("Clipped and soft-clipped windows") {
            DemoRow {
                JButton("clipped window", { mode = "hard" })
                JButton("soft clipped window", { mode = "soft" })
            }
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(230.dp)
                    .background(look.colors.desktopBackground)
                    .border(1.dp, look.colors.border),
                contentAlignment = Alignment.Center,
            ) {
                val current = mode
                if (current == null) {
                    JLabel("Open a window to preview the clipping.", color = Color.White)
                } else {
                    val soft = current == "soft"
                    Box(
                        Modifier
                            .width(290.dp)
                            .height(180.dp)
                            .clip(RoundedCornerShape(if (soft) 26.dp else 6.dp))
                            .background(Color(0xFFF4F4F4)),
                    ) {
                        Column(Modifier.fillMaxSize()) {
                            Canvas(Modifier.fillMaxWidth().height(130.dp)) {
                                drawRect(
                                    brush = Brush.verticalGradient(
                                        listOf(Color(0xFF87CEEB), Color(0xFFFFE0B2), Color(0xFF90CAF9)),
                                    ),
                                )
                                drawCircle(Color(0xFFFFF176), size.minDimension * 0.2f, Offset(size.width * 0.75f, size.height * 0.28f))
                                drawPath(
                                    path = androidx.compose.ui.graphics.Path().apply {
                                        moveTo(0f, size.height)
                                        lineTo(size.width * 0.22f, size.height * 0.55f)
                                        lineTo(size.width * 0.42f, size.height * 0.9f)
                                        lineTo(size.width * 0.66f, size.height * 0.45f)
                                        lineTo(size.width, size.height * 0.92f)
                                        lineTo(size.width, size.height)
                                        close()
                                    },
                                    color = Color(0xFF33691E),
                                )
                                if (soft) {
                                    drawRect(
                                        brush = Brush.radialGradient(
                                            colors = listOf(Color.Transparent, Color.White.copy(alpha = 0.45f)),
                                            center = Offset(size.width / 2f, size.height / 2f),
                                            radius = size.maxDimension * 0.62f,
                                        ),
                                    )
                                }
                            }
                            Row(
                                Modifier.fillMaxWidth().weight(1f).padding(8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                JLabel(if (soft) "soft clipped (alpha edge)" else "clipped (hard shape)")
                                JButton("close", { mode = null }, Modifier.width(72.dp))
                            }
                        }
                    }
                }
            }
            HintText("The first window uses a hard rounded shape; the second adds a soft alpha edge by drawing the image over the shape.")
        }
        OutputBox("window: ${mode ?: "(closed)"}")
    }
}

// ---------------------------------------------------------------------------
// 35. SortColumnColor
// ---------------------------------------------------------------------------

@Composable
fun SortColumnColorTip() {
    val look = LocalSwingLookAndFeel.current
    val columns = listOf("String", "Integer", "Boolean")
    val rows = remember {
        listOf(
            listOf("aaa", "12", "true"),
            listOf("bbb", "5", "false"),
            listOf("CCC", "92", "true"),
            listOf("DDD", "0", "false"),
        )
    }
    var sortColumn by remember { mutableIntStateOf(-1) }
    var ascending by remember { mutableStateOf(true) }
    var selectedRow by remember { mutableIntStateOf(-1) }
    val sorted = remember(sortColumn, ascending) {
        if (sortColumn < 0) rows else rows.sortedWith(
            compareBy<List<String>> { row ->
                when (sortColumn) {
                    1 -> row[1].padStart(8, '0')
                    2 -> row[2]
                    else -> row[0].lowercase()
                }
            }.let { if (ascending) it else it.reversed() },
        )
    }
    ScrollableExample {
        DemoSection("Colour the sorted column") {
            Box(
                Modifier.fillMaxWidth().border(1.dp, look.colors.border).background(look.colors.fieldBackground),
            ) {
                Column {
                    Row(Modifier.fillMaxWidth().background(look.colors.tableHeaderBackground)) {
                        columns.forEachIndexed { index, title ->
                            Box(
                                Modifier
                                    .weight(1f)
                                    .clickable {
                                        if (sortColumn == index) {
                                            ascending = !ascending
                                        } else {
                                            sortColumn = index
                                            ascending = true
                                        }
                                    }
                                    .padding(6.dp),
                            ) {
                                JLabel(
                                    text = if (sortColumn == index) "$title ${if (ascending) "▲" else "▼"}" else title,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                        }
                    }
                    sorted.forEach { row ->
                        val rowIndex = rows.indexOf(row)
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .background(if (selectedRow == rowIndex) look.colors.selectionBackground else Color.Transparent)
                                .clickable { selectedRow = rowIndex },
                        ) {
                            row.forEachIndexed { column, cell ->
                                Box(
                                    Modifier
                                        .weight(1f)
                                        .background(
                                            if (sortColumn == column && selectedRow != rowIndex) Color(0xFFFAE6E6) else Color.Transparent,
                                        )
                                        .padding(6.dp),
                                ) {
                                    JLabel(cell)
                                }
                            }
                        }
                    }
                }
            }
            JButton("clear SortKeys", { sortColumn = -1 })
            HintText("The column that owns the current first SortKey uses the even-row colour, even when its cells alternate.")
        }
        OutputBox("sort column: ${columns.getOrNull(sortColumn) ?: "(none)"}\nascending: $ascending")
    }
}

// ---------------------------------------------------------------------------
// 36. SortIconLayoutHeaderRenderer
// ---------------------------------------------------------------------------

@Composable
fun SortIconLayoutHeaderRendererTip() {
    val look = LocalSwingLookAndFeel.current
    val columns = listOf("Name", "CPU", "Memory", "Disk")
    val rows = remember {
        listOf(
            listOf("aaa", "1%", "1.6MB", "0MB/S"),
            listOf("bbb", "1%", "2.4MB", "3MB/S"),
            listOf("ccc", "2%", "0.3MB", "1MB/S"),
            listOf("ddd", "3%", "0.5MB", "2MB/S"),
        )
    }
    var sortColumn by remember { mutableIntStateOf(-1) }
    var ascending by remember { mutableStateOf(true) }
    val sorted = remember(sortColumn, ascending) {
        if (sortColumn < 0) rows else rows.sortedWith(
            compareBy<List<String>> { it[sortColumn] }.let { if (ascending) it else it.reversed() },
        )
    }
    ScrollableExample {
        DemoSection("Sort icon layout in the header") {
            Box(
                Modifier.fillMaxWidth().border(1.dp, look.colors.border).background(look.colors.fieldBackground),
            ) {
                Column {
                    Row(Modifier.fillMaxWidth().background(look.colors.tableHeaderBackground)) {
                        columns.forEachIndexed { index, title ->
                            Row(
                                Modifier
                                    .weight(1f)
                                    .clickable {
                                        if (sortColumn == index) {
                                            ascending = !ascending
                                        } else {
                                            sortColumn = index
                                            ascending = true
                                        }
                                    }
                                    .padding(6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                JLabel(title, fontWeight = FontWeight.Bold)
                                JLabel(
                                    text = if (sortColumn == index) {
                                        if (ascending) "▲" else "▼"
                                    } else {
                                        " "
                                    },
                                    color = look.colors.accent,
                                )
                            }
                        }
                    }
                    sorted.forEach { row ->
                        Row(Modifier.fillMaxWidth()) {
                            row.forEachIndexed { index, cell ->
                                Box(
                                    Modifier
                                        .weight(1f)
                                        .background(if (index == 0) Color.Transparent else Color(0xFFFAFAFA))
                                        .padding(6.dp),
                                ) {
                                    JLabel(
                                        text = cell,
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalAlignment = if (index == 0) Alignment.Start else Alignment.End,
                                    )
                                }
                            }
                        }
                    }
                }
            }
            HintText("The sort arrow is placed in the header at the far right while the cells stay right aligned.")
        }
        OutputBox("sort: ${columns.getOrNull(sortColumn) ?: "(none)"} ${if (ascending) "ascending" else "descending"}")
    }
}

// ---------------------------------------------------------------------------
// 37. SortKeyPersistence
// ---------------------------------------------------------------------------

@Composable
fun SortKeyPersistenceTip() {
    val look = LocalSwingLookAndFeel.current
    val rows = remember {
        listOf(
            listOf("aaa", "1234567890"),
            listOf("bbb", "☀☁☂☃"),
        )
    }
    var sortColumn by remember { mutableIntStateOf(-1) }
    var ascending by remember { mutableStateOf(true) }
    var encoded by remember { mutableStateOf("<sort column=\"-1\" order=\"ASCENDING\"/>") }
    var status by remember { mutableStateOf("No sort key encoded yet.") }
    val sorted = remember(sortColumn, ascending) {
        if (sortColumn < 0) rows else rows.sortedWith(
            compareBy<List<String>> { it[sortColumn] }.let { if (ascending) it else it.reversed() },
        )
    }
    fun encode() {
        encoded = "<sort column=\"$sortColumn\" order=\"${if (ascending) "ASCENDING" else "DESCENDING"}\"/>"
        status = "Encoded the current RowSorter.SortKey."
    }
    fun decode() {
        val match = Regex("column=\"(-?\\d+)\"\\s+order=\"(\\w+)\"").find(encoded)
        if (match == null) {
            status = "XMLDecoder: sort key not found."
        } else {
            val column = match.groupValues[1].toIntOrNull() ?: -1
            sortColumn = column.coerceIn(-1, 1)
            ascending = match.groupValues[2].equals("ASCENDING", ignoreCase = true)
            status = "Decoded sort column=$column, ascending=$ascending."
        }
    }
    ScrollableExample {
        DemoSection("Persist the sort key as text") {
            Row(Modifier.fillMaxWidth().background(look.colors.tableHeaderBackground)) {
                listOf("A", "B").forEachIndexed { index, title ->
                    Box(
                        Modifier
                            .weight(1f)
                            .clickable {
                                if (sortColumn == index) {
                                    ascending = !ascending
                                } else {
                                    sortColumn = index
                                    ascending = true
                                }
                            }
                            .padding(6.dp),
                    ) {
                        JLabel(
                            text = if (sortColumn == index) "$title ${if (ascending) "▲" else "▼"}" else title,
                            fontWeight = FontWeight.Bold,
                        )
                    }
                }
            }
            Box(
                Modifier.fillMaxWidth().border(1.dp, look.colors.border).background(look.colors.fieldBackground),
            ) {
                Column {
                    sorted.forEach { row ->
                        Row(Modifier.fillMaxWidth()) {
                            row.forEach { cell ->
                                JLabel(cell, Modifier.weight(1f).padding(6.dp))
                            }
                        }
                    }
                }
            }
            DemoRow {
                JButton("XMLEncoder", { encode() })
                JButton("XMLDecoder", { decode() })
                JButton("clear", {
                    sortColumn = -1
                    ascending = true
                    status = "Sort keys cleared."
                })
            }
            JTextArea(encoded, { encoded = it }, Modifier.fillMaxWidth(), rows = 3)
            HintText("The text is a stand-in for XMLEncoder output; decoding parses it back into a sort key.")
        }
        OutputBox("sortColumn=$sortColumn, ascending=$ascending\n$status\n$encoded")
    }
}

// ---------------------------------------------------------------------------
// 38. SortTabs
// ---------------------------------------------------------------------------

@Composable
fun SortTabsTip() {
    val look = LocalSwingLookAndFeel.current
    var tabs by remember { mutableStateOf(listOf("Title", "aaa", "000")) }
    var selected by remember { mutableIntStateOf(0) }
    var newTitle by remember { mutableStateOf("Tab") }
    var renameText by remember(selected, tabs.getOrNull(selected)) { mutableStateOf(tabs.getOrNull(selected).orEmpty()) }
    ScrollableExample {
        DemoSection("Sortable tabs") {
            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                tabs.forEachIndexed { index, title ->
                    Box(
                        Modifier
                            .background(if (index == selected) look.colors.tabSelectedBackground else look.colors.tabBackground)
                            .border(1.dp, look.colors.tabBorder)
                            .clickable {
                                selected = index
                            }
                            .padding(horizontal = 14.dp, vertical = 6.dp),
                    ) {
                        JLabel(
                            text = title,
                            color = if (index == selected) look.colors.tabSelectedForeground else look.colors.foreground,
                        )
                    }
                }
            }
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(90.dp)
                    .background(look.colors.panelBackground)
                    .border(1.dp, look.colors.tabBorder)
                    .padding(10.dp),
            ) {
                JLabel("Content of '${tabs.getOrNull(selected) ?: "(none)"}'", fontSize = 14.sp)
            }
            DemoRow {
                JTextField(newTitle, { newTitle = it }, Modifier.width(120.dp), placeholder = "New tab title")
                JButton("Add", {
                    tabs = tabs + newTitle.ifBlank { "Tab ${tabs.size + 1}" }
                    selected = tabs.lastIndex
                })
                JButton("Sort", {
                    val order = tabs.indices.sortedBy { tabs[it].lowercase() }
                    tabs = order.map { tabs[it] }
                    selected = order.indexOf(selected)
                }, enabled = tabs.size > 1)
                JButton("Delete", {
                    tabs = tabs.filterIndexed { index, _ -> index != selected }
                    selected = selected.coerceAtMost(tabs.lastIndex)
                }, enabled = selected in tabs.indices)
            }
            DemoRow {
                JTextField(renameText, { renameText = it }, Modifier.width(150.dp), enabled = tabs.isNotEmpty(), placeholder = "Rename selected tab")
                JButton("Rename", {
                    if (renameText.isNotBlank() && selected in tabs.indices) {
                        tabs = tabs.toMutableList().also { it[selected] = renameText.trim() }
                    }
                }, enabled = selected in tabs.indices && renameText.isNotBlank())
            }
            HintText("Sort orders the tab titles alphabetically while keeping the selected tab addressable.")
        }
        OutputBox("tabs=${tabs.joinToString()}\nselected=${tabs.getOrNull(selected)}")
    }
}

// ---------------------------------------------------------------------------
// 39. SortableTable
// ---------------------------------------------------------------------------

@Composable
fun SortableTableTip() {
    val look = LocalSwingLookAndFeel.current
    var rows by remember {
        mutableStateOf<List<List<String>>>(
            listOf(
                listOf("1", "Name 1", "comment..."),
                listOf("2", "Name 2", "Test"),
                listOf("3", "Name d", "ee"),
                listOf("4", "Name c", "Test cc"),
                listOf("5", "Name b", "Test bb"),
                listOf("6", "Name a", "ff"),
            ),
        )
    }
    var sortColumn by remember { mutableIntStateOf(-1) }
    var ascending by remember { mutableStateOf(true) }
    var selectedRow by remember { mutableIntStateOf(-1) }
    var nextNumber by remember { mutableIntStateOf(7) }
    val sorted = remember(rows, sortColumn, ascending) {
        if (sortColumn < 0) rows else rows.sortedWith(
            compareBy<List<String>> { it[sortColumn].lowercase() }.let { if (ascending) it else it.reversed() },
        )
    }
    ScrollableExample {
        DemoSection("Sortable table") {
            Box(
                Modifier.fillMaxWidth().border(1.dp, look.colors.border).background(look.colors.fieldBackground),
            ) {
                Column {
                    Row(Modifier.fillMaxWidth().background(look.colors.tableHeaderBackground)) {
                        listOf("No.", "Name", "Comment").forEachIndexed { index, title ->
                            Row(
                                Modifier
                                    .weight(if (index == 0) 0.4f else 1f)
                                    .clickable {
                                        if (sortColumn == index) {
                                            ascending = !ascending
                                        } else {
                                            sortColumn = index
                                            ascending = true
                                        }
                                    }
                                    .padding(6.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                            ) {
                                JLabel(title, fontWeight = FontWeight.Bold)
                                JLabel(if (sortColumn == index) if (ascending) "▲" else "▼" else " ")
                            }
                        }
                    }
                    sorted.forEachIndexed { index, row ->
                        val background = when {
                            selectedRow >= 0 && sorted[selectedRow] == row -> look.colors.selectionBackground
                            index % 2 == 0 -> Color(0xFFFAFAFA)
                            else -> Color.Transparent
                        }
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .background(background)
                                .clickable { selectedRow = index },
                        ) {
                            row.forEachIndexed { column, cell ->
                                JLabel(cell, Modifier.weight(if (column == 0) 0.4f else 1f).padding(6.dp))
                            }
                        }
                    }
                }
            }
            DemoRow {
                JButton("add", {
                    rows = rows + listOf(listOf(nextNumber.toString(), "New row", ""))
                    nextNumber++
                })
                JButton("delete selected", {
                    if (selectedRow in sorted.indices) {
                        rows = rows.toMutableList().also { it.remove(sorted[selectedRow]) }
                        selectedRow = -1
                    }
                })
            }
            HintText("Header clicks sort the table; add and delete mirror the table popup menu actions.")
        }
        OutputBox("rows=${rows.size}, sort=${listOf("No.", "Name", "Comment").getOrNull(sortColumn) ?: "(none)"}")
    }
}

// ---------------------------------------------------------------------------
// 40. SortedListModel
// ---------------------------------------------------------------------------

@Composable
fun SortedListModelTip() {
    var sortMode by remember { mutableStateOf("None") }
    var ascending by remember { mutableStateOf(true) }
    var selectedNames by remember { mutableStateOf<Set<String>>(emptySet()) }
    val sorted = remember(sortMode, ascending) {
        when (sortMode) {
            "Name" -> group19Colors.sortedBy { it.name }
            "Color" -> group19Colors.sortedBy { it.color.value }
            else -> group19Colors
        }.let { if (ascending) it else it.reversed() }
    }
    val selectedIndices = sorted.mapIndexedNotNull { index, item ->
        if (item.name in selectedNames) index else null
    }.toSet()
    ScrollableExample {
        DemoSection("Sort a list model while keeping the selection") {
            DemoRow {
                JLabel("Sort:")
                listOf("None", "Name", "Color").forEach { mode ->
                    JRadioButton(mode, sortMode == mode, { selected -> if (selected) sortMode = mode })
                }
            }
            DemoRow {
                JLabel("Direction:")
                JRadioButton("ascending", ascending, { checked -> if (checked) ascending = true })
                JRadioButton("descending", !ascending, { checked -> if (checked) ascending = false })
            }
            JScrollPane(Modifier.fillMaxWidth().height(230.dp), border = SwingBorder.Line()) {
                JList(
                    items = sorted,
                    selectedIndices = selectedIndices,
                    onSelectionChange = { indices ->
                        selectedNames = indices.mapNotNull { sorted.getOrNull(it)?.name }.toSet()
                    },
                    selectionMode = SwingSelectionMode.MultipleInterval,
                    cell = { _, item ->
                        DemoRow {
                            ColorSwatch(item.color, Modifier.size(14.dp))
                            JLabel(item.name)
                        }
                    },
                )
            }
            HintText("Reordering replaces the model contents but restores the selected colours by item, not just by index.")
        }
        OutputBox("sort: $sortMode ${if (ascending) "ascending" else "descending"}\nselected: ${selectedNames.sorted().joinToString().ifEmpty { "(none)" }}")
    }
}
