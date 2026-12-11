package cn.enaium.swing.tips.examples

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isAltPressed
import androidx.compose.ui.input.key.isMetaPressed
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.utf16CodePoint
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import cn.enaium.swing.components.Icon
import cn.enaium.swing.components.JButton
import cn.enaium.swing.components.JCheckBox
import cn.enaium.swing.components.JComboBox
import cn.enaium.swing.components.JDesktopPane
import cn.enaium.swing.components.JInternalFrame
import cn.enaium.swing.components.JLabel
import cn.enaium.swing.components.JList
import cn.enaium.swing.components.JMenuItemModel
import cn.enaium.swing.components.JPopupMenu
import cn.enaium.swing.components.JRadioButton
import cn.enaium.swing.components.JScrollPane
import cn.enaium.swing.components.JSlider
import cn.enaium.swing.components.JSpinner
import cn.enaium.swing.components.JTable
import cn.enaium.swing.components.JTableColumn
import cn.enaium.swing.components.JTextArea
import cn.enaium.swing.components.JTextField
import cn.enaium.swing.components.JToggleButton
import cn.enaium.swing.components.JToolBar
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
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Instant
import kotlin.time.TimeMark
import kotlin.time.TimeSource
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

// ---------------------------------------------------------------------------
// Small private helpers shared by this batch only.
// ---------------------------------------------------------------------------

private fun Modifier.g23Checker(cell: Dp = 8.dp, light: Color = Color(0xFFEDEDED), dark: Color = Color(0xFFD6D6D6)): Modifier =
    drawBehind {
        val step = cell.toPx().coerceAtLeast(1f)
        val columns = (size.width / step).toInt() + 1
        val rows = (size.height / step).toInt() + 1
        for (row in 0 until rows) {
            for (column in 0 until columns) {
                drawRect(
                    color = if ((row + column) % 2 == 0) light else dark,
                    topLeft = Offset(column * step, row * step),
                    size = Size(step, step),
                )
            }
        }
    }

private fun Color.g23Shade(factor: Float): Color =
    Color(red * factor, green * factor, blue * factor, alpha)

private fun Color.g23Tint(factor: Float): Color =
    Color(
        (red + (1f - red) * factor).coerceIn(0f, 1f),
        (green + (1f - green) * factor).coerceIn(0f, 1f),
        (blue + (1f - blue) * factor).coerceIn(0f, 1f),
        alpha,
    )

private fun Color.g23Luminance(factor: Float, offset: Float): Color =
    Color(
        (red * factor + offset).coerceIn(0f, 1f),
        (green * factor + offset).coerceIn(0f, 1f),
        (blue * factor + offset).coerceIn(0f, 1f),
        alpha,
    )

private fun Color.g23Contrast(): Color =
    if (red * 0.299f + green * 0.587f + blue * 0.114f > 0.55f) Color(0xFF202020) else Color.White

private class G23ColorPainter(private val color: Color) : Painter() {
    override val intrinsicSize: Size = Size(16f, 16f)

    override fun DrawScope.onDraw() {
        drawRect(color)
    }
}

/**
 * Draws a Swing-style titled border with a configurable title position and
 * justification. Positions follow the TitledBorder constants order.
 */
@Composable
private fun G23TitledBox(
    title: String,
    modifier: Modifier = Modifier,
    position: Int = 0,
    justification: Int = 0,
    inset: Dp = 8.dp,
    titleStart: Dp = 6.dp,
    titleBackground: Color? = null,
    content: @Composable BoxScope.() -> Unit,
) {
    val look = LocalSwingLookAndFeel.current
    val bottom = position >= 4
    val alignment = when (justification) {
        2 -> Alignment.BottomCenter
        3, 5 -> Alignment.BottomEnd
        else -> Alignment.BottomStart
    }.let { base ->
        if (bottom) base else when (justification) {
            2 -> Alignment.TopCenter
            3, 5 -> Alignment.TopEnd
            else -> Alignment.TopStart
        }
    }
    val titleY = when (position) {
        1, 4 -> (-7).dp
        3, 6 -> 8.dp
        else -> 0.dp
    }
    Box(
        modifier = modifier
            .padding(top = if (bottom) 10.dp else 16.dp, bottom = if (bottom) 16.dp else 10.dp)
            .drawBehind {
                val lineInset = inset.toPx()
                val borderTop = 6.dp.toPx()
                drawRect(
                    color = look.colors.border,
                    topLeft = Offset(lineInset, borderTop),
                    size = Size(
                        (size.width - lineInset * 2f).coerceAtLeast(1f),
                        (size.height - borderTop * 2f).coerceAtLeast(1f),
                    ),
                    style = Stroke(1.dp.toPx()),
                )
            },
    ) {
        content()
        Box(
            Modifier
                .align(alignment)
                .padding(start = if (justification == 3 || justification == 5) 0.dp else inset + titleStart)
                .padding(end = if (justification == 3 || justification == 5) inset + titleStart else 0.dp)
                .offset(y = titleY)
                .background(titleBackground ?: look.colors.panelBackground)
                .padding(horizontal = 3.dp),
        ) {
            JLabel(title, fontSize = look.metrics.fontSize)
        }
    }
}

@Composable
private fun G23TitledSeparator(
    title: String,
    color: Color? = null,
    above: Boolean = false,
) {
    val look = LocalSwingLookAndFeel.current
    val accent = color ?: look.colors.border
    Box(Modifier.fillMaxWidth().height(if (above) 30.dp else 24.dp)) {
        Canvas(Modifier.fillMaxWidth().height(24.dp).padding(top = 12.dp)) {
            drawRect(
                brush = Brush.horizontalGradient(listOf(accent, look.colors.panelBackground)),
                topLeft = Offset(0f, size.height / 2f),
                size = Size(size.width, 2.dp.toPx()),
            )
        }
        JLabel(
            text = title,
            modifier = Modifier
                .align(if (above) Alignment.TopStart else Alignment.TopStart)
                .padding(start = 2.dp, top = if (above) 0.dp else 4.dp)
                .background(look.colors.panelBackground)
                .padding(horizontal = 3.dp),
            fontSize = look.metrics.fontSize,
        )
    }
}

@Composable
private fun G23SwatchCell(color: Color, caption: String, modifier: Modifier = Modifier) {
    Box(
        modifier
            .fillMaxWidth()
            .height(26.dp)
            .background(color)
            .border(1.dp, color.g23Shade(0.8f))
            .padding(horizontal = 4.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        JLabel("$caption ${color.toHexRgb()}", color = color.g23Contrast(), fontSize = 10.sp, maxLines = 1)
    }
}

@Composable
private fun G23TooltipBox(
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Box(
        modifier
            .background(LocalSwingLookAndFeel.current.colors.tooltipBackground, RoundedCornerShape(2.dp))
            .border(1.dp, LocalSwingLookAndFeel.current.colors.tooltipBorder)
            .padding(horizontal = 6.dp, vertical = 4.dp),
    ) {
        content()
    }
}

// ---------------------------------------------------------------------------
// Layout / chrome examples.
// ---------------------------------------------------------------------------

@Composable
fun ThreeColumnLayoutTip() {
    var leftItems by remember { mutableStateOf(List(10) { "Left $it" }.toList()) }
    var rightItems by remember { mutableStateOf(emptyList<String>()) }
    var leftSelection by remember { mutableStateOf(setOf(0)) }
    var rightSelection by remember { mutableStateOf(emptySet<Int>()) }
    fun moveLeftToRight() {
        if (leftSelection.isEmpty()) return
        val picked = leftSelection.sorted().map { leftItems[it] }
        rightItems = rightItems + picked
        leftItems = leftItems.filterIndexed { index, _ -> index !in leftSelection }
        leftSelection = emptySet()
    }
    fun moveRightToLeft() {
        if (rightSelection.isEmpty()) return
        val picked = rightSelection.sorted().map { rightItems[it] }
        leftItems = leftItems + picked
        rightItems = rightItems.filterIndexed { index, _ -> index !in rightSelection }
        rightSelection = emptySet()
    }
    ScrollableExample {
        DemoSection("SpringLayout / custom three-column BorderLayout") {
            Row(Modifier.fillMaxWidth().height(230.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                JList(leftItems, leftSelection, { leftSelection = it }, Modifier.weight(1f).fillMaxHeight())
                Column(
                    Modifier.width(46.dp).fillMaxHeight(),
                    verticalArrangement = Arrangement.Center,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    JButton(">", { moveLeftToRight() }, minWidth = 38.dp, toolTipText = "Move selected right")
                    Spacer(Modifier.height(8.dp))
                    JButton("<", { moveRightToLeft() }, minWidth = 38.dp, toolTipText = "Move selected left")
                }
                JList(rightItems, rightSelection, { rightSelection = it }, Modifier.weight(1f).fillMaxHeight())
            }
            HintText("Both columns keep equal widths while the centre buttons keep their preferred width, matching the custom BorderLayout in the original example.")
        }
        OutputBox("left=${leftItems.size} right=${rightItems.size}")
    }
}

@Composable
fun ThreeDotsMenuButtonTip() {
    val items = remember { List(24) { "Item ${(it + 1).toString().padStart(2, '0')} - rollover row" } }
    var menuRow by remember { mutableIntStateOf(-1) }
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("Rollover three-dot menu button") {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(230.dp)
                    .background(look.colors.fieldBackground)
                    .border(1.dp, look.colors.fieldBorder),
            ) {
                Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                    items.forEachIndexed { index, text ->
                        val source = remember(index) { MutableInteractionSource() }
                        val hovered by source.collectIsHoveredAsState()
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .height(24.dp)
                                .hoverable(source)
                                .background(if (hovered) look.colors.selectionBackground.copy(alpha = 0.25f) else Color.Transparent),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            JLabel(text, Modifier.weight(1f).padding(start = 8.dp), maxLines = 1, overflow = TextOverflow.Ellipsis)
                            if (hovered) {
                                Box(
                                    Modifier
                                        .width(30.dp)
                                        .fillMaxHeight()
                                        .background(Color(0xFF606060))
                                        .clickable { menuRow = index },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    JLabel("•••", color = Color.White, fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
                if (menuRow >= 0) {
                    JPopupMenu(
                        entries = listOf(
                            JMenuItemModel.Action("JMenuItem 1", { menuRow = -1 }),
                            JMenuItemModel.Action("JMenuItem 2", { menuRow = -1 }),
                            JMenuItemModel.Action("JMenuItem 3", { menuRow = -1 }),
                            JMenuItemModel.Separator,
                            JMenuItemModel.CheckBox("JCheckBoxMenuItem", true, { menuRow = -1 }),
                            JMenuItemModel.Radio("JRadioButtonMenuItem", false, { menuRow = -1 }),
                        ),
                        visible = true,
                        onDismissRequest = { menuRow = -1 },
                        offset = IntOffset(20, (menuRow * 24 + 24).coerceAtMost(210)),
                        minWidth = 180.dp,
                    )
                }
            }
            HintText("The original paints a three-dot button over the hovered cell and opens the list popup from it; the same row overlay and popup are used here.")
        }
    }
}

@Composable
fun ThumbArrowShapeTip() {
    var value by remember { mutableIntStateOf(50) }
    var ticks by remember { mutableStateOf(true) }
    var arrow by remember { mutableStateOf(false) }
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("Slider.paintThumbArrowShape") {
            LabeledRow("Value:") {
                JSlider(value, { value = it }, Modifier.width(240.dp), paintTicks = ticks, majorTickSpacing = 20)
                JLabel("$value")
            }
            DemoRow {
                JCheckBox("Paint ticks", ticks, { ticks = it })
                JCheckBox("paintThumbArrowShape", arrow, { arrow = it })
            }
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(70.dp)
                    .background(look.colors.panelBackground)
                    .border(1.dp, look.colors.border),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(Modifier.fillMaxWidth().height(44.dp).padding(horizontal = 18.dp)) {
                    val trackY = size.height / 2f
                    drawRoundRect(
                        color = look.colors.sliderTrack,
                        topLeft = Offset(0f, trackY - 3.dp.toPx()),
                        size = Size(size.width, 6.dp.toPx()),
                        cornerRadius = CornerRadius(3.dp.toPx()),
                    )
                    if (ticks) {
                        for (i in 0..5) {
                            val x = size.width * i / 5f
                            drawLine(look.colors.controlDarkShadow, Offset(x, trackY + 10.dp.toPx()), Offset(x, trackY + 15.dp.toPx()), 1.dp.toPx())
                        }
                    }
                    val x = size.width * value / 100f
                    if (arrow) {
                        val path = Path().apply {
                            moveTo(x, trackY - 11.dp.toPx())
                            lineTo(x + 9.dp.toPx(), trackY)
                            lineTo(x, trackY + 11.dp.toPx())
                            lineTo(x - 9.dp.toPx(), trackY)
                            close()
                        }
                        drawPath(path, look.colors.sliderThumb)
                        drawPath(path, look.colors.sliderThumbBorder, style = Stroke(1.dp.toPx()))
                    } else {
                        drawCircle(look.colors.sliderThumb, 9.dp.toPx(), Offset(x, trackY))
                        drawCircle(look.colors.sliderThumbBorder, 9.dp.toPx(), Offset(x, trackY), style = Stroke(1.dp.toPx()))
                    }
                }
            }
            HintText("Metal can paint the thumb as a diamond-like arrow through the client property; the canvas mirrors that shape live as the slider moves.")
        }
    }
}

@Composable
fun TimeFactorTip() {
    var delayMs by remember { mutableIntStateOf(500) }
    var item by remember { mutableIntStateOf(0) }
    val items = listOf("a", "aa", "b", "bbb", "bbc")
    var prefix by remember { mutableStateOf("") }
    var lastKey by remember { mutableStateOf<TimeMark?>(null) }
    val search = Modifier.onPreviewKeyEvent { event ->
        val letter = event.utf16CodePoint.toChar().lowercaseChar()
        if (event.type != KeyEventType.KeyDown || event.isAltPressed || event.isCtrlPressed || event.isMetaPressed || letter !in 'a'..'z') {
            return@onPreviewKeyEvent false
        }
        val continuing = lastKey?.elapsedNow()?.inWholeMilliseconds?.let { it < delayMs } == true
        val cycle = !continuing || prefix == letter.toString()
        prefix = if (cycle) letter.toString() else prefix + letter
        lastKey = TimeSource.Monotonic.markNow()
        val first = if (cycle) item + 1 else item
        for (step in items.indices) {
            val index = (first + step) % items.size
            if (items[index].startsWith(prefix)) {
                item = index
                break
            }
        }
        true
    }
    ScrollableExample {
        DemoSection("ComboBox and list type-ahead") {
            LabeledRow("timeFactor (ms):") {
                JSpinner(delayMs, { delayMs = it }, Modifier.width(120.dp), min = 0, max = 5000, step = 500)
            }
            LabeledRow("ComboBox:") {
                JComboBox(items, item, { item = it }, Modifier.width(220.dp).then(search))
            }
            JList(items, setOf(item), { selected -> item = selected.firstOrNull() ?: 0 }, Modifier.fillMaxWidth().height(120.dp).then(search))
            HintText("Focus the list or combo and type a prefix. Repeating the first letter cycles matches. Pausing longer than timeFactor starts a new search.")
        }
        OutputBox("Type-ahead interval = ${delayMs}ms, prefix = $prefix, selected = ${items[item]}")
    }
}

@Composable
fun TimePickerTip() {
    var hour by remember { mutableIntStateOf(12) }
    var minute by remember { mutableIntStateOf(30) }
    var single by remember { mutableStateOf("12:30") }
    var message by remember { mutableStateOf("") }
    ScrollableExample {
        DemoSection("Split fields with repeating arrow buttons") {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    JButton("⏶", { hour = (hour + 1) % 24 }, minWidth = 42.dp)
                    JLabel(hour.toString().padStart(2, '0'), fontSize = 34.sp, fontWeight = FontWeight.Bold)
                    JButton("⏷", { hour = (hour + 23) % 24 }, minWidth = 42.dp)
                }
                JLabel(":", fontSize = 34.sp, fontWeight = FontWeight.Bold)
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    JButton("⏶", { minute = (minute + 1) % 60 }, minWidth = 42.dp)
                    JLabel(minute.toString().padStart(2, '0'), fontSize = 34.sp, fontWeight = FontWeight.Bold)
                    JButton("⏷", { minute = (minute + 59) % 60 }, minWidth = 42.dp)
                }
            }
            HintText("The split picker wraps each field independently (23 -> 00, 59 -> 00).")
        }
        DemoSection("Single HH:mm field") {
            LabeledRow("Time:") {
                JTextField(single, { single = it }, Modifier.width(110.dp), horizontalAlignment = TextAlign.Center)
                JButton("Read", {
                    val parts = single.split(":")
                    val h = parts.getOrNull(0)?.toIntOrNull()
                    val m = parts.getOrNull(1)?.toIntOrNull()
                    message = if (parts.size == 2 && h != null && m != null && h in 0..23 && m in 0..59) {
                        "Parsed ${h.toString().padStart(2, '0')}:${m.toString().padStart(2, '0')}"
                    } else {
                        "Enter a time as HH:mm"
                    }
                })
            }
            OutputBox(message.ifBlank { "The masked field carries minutes over into hours, unlike the split version." })
        }
    }
}

private data class G23Zone(val label: String, val offsetMinutes: Int)

private fun g23Two(value: Int): String = value.toString().padStart(2, '0')

private fun g23FormatTime(instant: Instant, offset: Int): String {
    val local = (instant + offset.minutes).toString().removeSuffix("Z")
    val sign = if (offset >= 0) "+" else "-"
    val absolute = abs(offset)
    return "$local$sign${g23Two(absolute / 60)}:${g23Two(absolute % 60)}"
}

@Composable
fun TimeZoneTip() {
    val zones = remember {
        listOf(
            G23Zone("UTC", 0),
            G23Zone("Asia/Tokyo", 9 * 60),
            G23Zone("Europe/Berlin", 60),
            G23Zone("America/New_York", -5 * 60),
            G23Zone("Asia/Kolkata", 5 * 60 + 30),
        )
    }
    var zoneIndex by remember { mutableIntStateOf(1) }
    val instant = remember { Instant.parse("2026-11-29T18:00:00Z") }
    var field by remember { mutableStateOf(g23FormatTime(instant, zones[zoneIndex].offsetMinutes)) }
    var log by remember { mutableStateOf("") }
    fun format() {
        field = g23FormatTime(instant, zones[zoneIndex].offsetMinutes)
    }
    fun parse() {
        val parsed = Instant.parseOrNull(field.trim())
        log = (parsed?.toString() ?: "error") + "\n" + log
    }
    ScrollableExample {
        DemoSection("DateFormat with a TimeZone") {
            LabeledRow("Zone:") {
                JComboBox(zones.map { it.label }, zoneIndex, { zoneIndex = it; format() }, Modifier.width(180.dp))
                JButton("format", { format() })
                JButton("parse", { parse() })
            }
            LabeledRow("DateFormat:") {
                JTextField(field, { field = it }, Modifier.weight(1f))
            }
            JTextArea(log, {}, Modifier.fillMaxWidth().height(100.dp), editable = false, rows = 5)
            HintText("Each zone shows the same sample instant at its November offset. Parse reads the date, time and offset from the field and prints UTC.")
        }
        OutputBox("Parsed output is written to the log above.")
    }
}

@Composable
fun TimerActionTip() {
    var running by remember { mutableStateOf(true) }
    var variant by remember { mutableIntStateOf(0) }
    val tiles = remember { Array(100) { index -> mutableIntStateOf(index * 73 % 256) } }
    var tick by remember { mutableIntStateOf(0) }
    LaunchedEffect(running, variant) {
        if (!running) return@LaunchedEffect
        fun update(index: Int) {
            tiles[index].intValue = (tiles[index].intValue + 29) % 256
            if (index == 0) tick++
        }
        if (variant == 0) {
            for (i in tiles.indices) launch {
                while (isActive) {
                    delay(60)
                    update(i)
                }
            }
        } else {
            val listeners: List<() -> Unit> = if (variant == 1) tiles.indices.map { i -> { update(i) } }
                else listOf({ for (i in tiles.indices) update(i) })
            while (isActive) {
                delay(60)
                listeners.forEach { it() }
            }
        }
    }
    ScrollableExample {
        DemoSection("One Timer versus many Timers/ActionListeners") {
            DemoRow {
                JCheckBox("Timer running", running, { running = it })
                JComboBox(
                    listOf("100 Timers", "1 Timer, 100 ActionListeners", "1 Timer, 1 ActionListener"),
                    variant,
                    { variant = it },
                    Modifier.width(260.dp),
                )
            }
            Canvas(
                Modifier
                    .fillMaxWidth()
                    .height(190.dp)
                    .background(Color(0xFF222222))
                    .padding(8.dp),
            ) {
                val columns = 10
                val rows = tiles.size / columns
                val cellW = size.width / columns
                val cellH = size.height / rows
                for (row in 0 until rows) {
                    for (column in 0 until columns) {
                        val index = row * columns + column
                        val red = tiles[index].intValue / 255f
                        drawRect(
                            color = Color(red, 1f - red, 0f),
                            topLeft = Offset(column * cellW + 1f, row * cellH + 1f),
                            size = Size((cellW - 2f).coerceAtLeast(1f), (cellH - 2f).coerceAtLeast(1f)),
                        )
                    }
                }
            }
            HintText("The first mode schedules each tile separately. The shared timer calls either one handler per tile or a single handler for the grid.")
        }
        OutputBox("variant=$variant frame=$tick")
    }
}

@Composable
fun TintsAndShadesColorsTip() {
    var red by remember { mutableIntStateOf(0x70) }
    var green by remember { mutableIntStateOf(0xAD) }
    var blue by remember { mutableIntStateOf(0x47) }
    val base = Color(red, green, blue)
    val shades = listOf(1f, 0.95f, 0.85f, 0.75f, 0.65f, 0.5f)
    val tints = listOf(0f, 0.8f, 0.6f, 0.4f, -0.25f, -0.5f)
    val lums = listOf(1f to 0f, 0.2f to 0.8f, 0.4f to 0.6f, 0.6f to 0.4f, 0.75f to 0f, 0.5f to 0f)
    ScrollableExample {
        DemoSection("Shade, tint and lumMod/lumOff palettes") {
            LabeledRow("Red:") { JSlider(red, { red = it }, Modifier.width(210.dp), max = 255) }
            LabeledRow("Green:") { JSlider(green, { green = it }, Modifier.width(210.dp), max = 255) }
            LabeledRow("Blue:") { JSlider(blue, { blue = it }, Modifier.width(210.dp), max = 255) }
            DemoRow {
                ColorSwatch(base, Modifier.width(46.dp).height(26.dp))
                JLabel("Base ${base.toHexRgb()}")
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    JLabel("Shade", fontWeight = FontWeight.Bold)
                    shades.forEachIndexed { index, factor ->
                        G23SwatchCell(base.g23Shade(factor), if (index == 0) "" else "Darker ${(100 - factor * 100).roundToInt()}%")
                    }
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    JLabel("Tint", fontWeight = FontWeight.Bold)
                    tints.forEachIndexed { index, factor ->
                        val color = if (factor >= 0f) base.g23Tint(factor) else base.g23Tint(factor)
                        G23SwatchCell(color, if (index == 0) "" else if (factor >= 0f) "Lighter ${(factor * 100).roundToInt()}%" else "Darker ${(-factor * 100).roundToInt()}%")
                    }
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    JLabel("lumMod/lumOff", fontWeight = FontWeight.Bold)
                    lums.forEachIndexed { index, pair ->
                        G23SwatchCell(base.g23Luminance(pair.first, pair.second), if (index == 0) "" else "Lum ${(pair.first * 100).roundToInt()}%")
                    }
                }
            }
            HintText("Moving the RGB sliders recomputes all three palettes using the same shade, tint and luminance formulas as ColorUtils.")
        }
        OutputBox("Base colour ${base.toHexRgb()}")
    }
}

@Composable
fun TitledBorderTip() {
    val positions = listOf("Default Position", "Above Top", "Top", "Below Top", "Above Bottom", "Bottom", "Below Bottom")
    val justifications = listOf("Default Justification", "Left", "Center", "Right", "Leading", "Trailing")
    var position by remember { mutableIntStateOf(2) }
    var justification by remember { mutableIntStateOf(2) }
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("TitledBorder position and justification") {
            LabeledRow("TitlePosition:") {
                JComboBox(positions, position, { position = it }, Modifier.width(220.dp))
            }
            LabeledRow("TitleJustification:") {
                JComboBox(justifications, justification, { justification = it }, Modifier.width(220.dp))
            }
            G23TitledBox(
                title = "TitledBorder test",
                position = position,
                justification = justification,
                modifier = Modifier.fillMaxWidth().height(150.dp),
            ) {
                JLabel("The title line follows the two combo boxes.", Modifier.align(Alignment.Center))
            }
            HintText("TitledBorder supports seven vertical positions and six justifications; both values are applied to the drawn border here.")
        }
        OutputBox("position=${positions[position]} / justification=${justifications[justification]}", emphasis = true)
    }
}

@Composable
fun TitledBorderBackgroundTip() {
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("Painting the TitledBorder background") {
            G23TitledBox("Default TitledBorder", modifier = Modifier.fillMaxWidth().height(88.dp)) {
                JLabel("Transparent border area", Modifier.align(Alignment.Center), color = look.colors.disabledForeground)
            }
            G23TitledBox(
                "Paint the inner area",
                modifier = Modifier.fillMaxWidth().height(88.dp),
                titleBackground = Color.White,
            ) {
                Box(
                    Modifier.fillMaxSize().padding(top = 8.dp).background(Color.White),
                    contentAlignment = Alignment.Center,
                ) {
                    JLabel("Inner area painted white")
                }
            }
            G23TitledBox(
                "Paint the border background",
                modifier = Modifier.fillMaxWidth().height(88.dp),
                titleBackground = Color.White,
            ) {
                Box(Modifier.fillMaxSize().padding(6.dp).background(look.colors.panelBackground)) {
                    JLabel("Only the border band is white", Modifier.align(Alignment.Center))
                }
            }
            G23TitledBox(
                "OverlayLayout + JLabel",
                modifier = Modifier.fillMaxWidth().height(88.dp),
                titleBackground = Color.White,
            ) {
                JLabel("A JLabel owned by the border title", Modifier.align(Alignment.Center))
            }
            HintText("These panels fill either the inner area or the border band, which are the two common workarounds for a transparent TitledBorder.")
        }
    }
}

@Composable
fun TitledBorderHorizontalInsetOfTextTip() {
    ScrollableExample {
        DemoSection("Horizontal inset of the title text") {
            G23TitledBox("TitledBorder Test1", modifier = Modifier.fillMaxWidth().height(72.dp), titleStart = 18.dp) {
                JLabel("override paintBorder", Modifier.align(Alignment.Center))
            }
            G23TitledBox("TitledBorder Test2", modifier = Modifier.fillMaxWidth().height(72.dp), titleStart = 34.dp) {
                JLabel("override getBorderInsets", Modifier.align(Alignment.Center))
            }
            G23TitledBox("TitledBorder Test3", modifier = Modifier.fillMaxWidth().height(72.dp), titleStart = 50.dp) {
                JLabel("ComponentTitledBorder + EmptyBorder", Modifier.align(Alignment.Center))
            }
            G23TitledBox("TitledBorder Test4", modifier = Modifier.fillMaxWidth().height(72.dp), titleStart = 66.dp) {
                JLabel("Copied TitledBorder2", Modifier.align(Alignment.Center))
            }
            HintText("Each row increases the horizontal title inset using a different upstream trick; the visual result is the same title offset.")
        }
    }
}

@Composable
fun TitledSeparatorTip() {
    val look = LocalSwingLookAndFeel.current
    var first by remember { mutableStateOf(true) }
    var second by remember { mutableStateOf(false) }
    ScrollableExample {
        DemoSection("Separator drawn by a TitledBorder") {
            G23TitledSeparator("TitledBorder")
            JCheckBox("JCheckBox 0", first, { first = it })
            JCheckBox("JCheckBox 1", second, { second = it })
            Spacer(Modifier.height(10.dp))
            G23TitledSeparator("TitledBorder ABOVE_TOP", Color(0xFF64B4C8), above = true)
            JCheckBox("JCheckBox 2", first, { first = it })
            JCheckBox("JCheckBox 3", second, { second = it })
            Spacer(Modifier.height(10.dp))
            Box(Modifier.fillMaxWidth().height(2.dp).background(look.colors.border))
            JCheckBox("JCheckBox 4", first, { first = it })
            JCheckBox("JCheckBox 5", second, { second = it })
            HintText("The separator is a gradient icon used as the top matte of a TitledBorder, producing a titled rule instead of a plain JSeparator.")
        }
    }
}

@Composable
fun ToggleButtonBarTip() {
    val bars = listOf(
        Triple("Color: #FF7400", Color(0xFF, 0x74, 0x00), true),
        Triple("Color: #555555", Color(0x55, 0x55, 0x55), false),
        Triple("Color: #006400", Color(0x00, 0x64, 0x00), true),
        Triple("Color: #8B0000", Color(0x8B, 0x00, 0x00), false),
        Triple("Color: #001E43", Color(0x00, 0x1E, 0x43), true),
    )
    ScrollableExample {
        DemoSection("Toggle button bars") {
            bars.forEach { (title, color, rounded) ->
                G23ButtonBar(title, color, rounded)
            }
            HintText("The first and last buttons use rounded outer corners while the middle one stays rectangular; only one button per bar is selected.")
        }
    }
}

@Composable
private fun G23ButtonBar(title: String, color: Color, rounded: Boolean) {
    var selected by remember { mutableIntStateOf(0) }
    val labels = listOf("left", "center", "right")
    G23TitledBox(title, modifier = Modifier.fillMaxWidth().height(68.dp)) {
        Row(
            Modifier
                .align(Alignment.Center)
                .fillMaxWidth()
                .padding(horizontal = 8.dp)
                .height(28.dp)
                .clip(if (rounded) RoundedCornerShape(5.dp) else RoundedCornerShape(0.dp))
                .border(1.dp, color.g23Shade(0.7f), if (rounded) RoundedCornerShape(5.dp) else RoundedCornerShape(0.dp)),
        ) {
            labels.forEachIndexed { index, label ->
                val active = index == selected
                Box(
                    Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .background(color)
                        .then(
                            if (active) {
                                Modifier.background(
                                    Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.35f), Color.Black.copy(alpha = 0.1f))),
                                )
                            } else {
                                Modifier
                            },
                        )
                        .clickable { selected = index },
                    contentAlignment = Alignment.Center,
                ) {
                    JLabel(label, color = Color.White, fontSize = 11.sp)
                }
            }
        }
    }
}

@Composable
fun ToggleNodeTreeTip() {
    val root = remember {
        JTreeNode("Root", listOf(
            JTreeNode("Set 001", listOf(JTreeNode("111111111"), JTreeNode("22222222222"), JTreeNode("33333"))),
            JTreeNode("Set 002", listOf(JTreeNode("4444444444444"), JTreeNode("55555555"))),
            JTreeNode("Set 003", listOf(JTreeNode("666666666666666"), JTreeNode("777777777777"), JTreeNode("888888888888888888"))),
            JTreeNode("Set 004", listOf(JTreeNode("444"))),
        ))
    }
    val firstLevel = root.children
    var expanded by remember { mutableStateOf(setOf(root, firstLevel.first())) }
    ScrollableExample {
        DemoSection("Only one first-level branch stays expanded") {
            JScrollPane(Modifier.fillMaxWidth().height(230.dp)) {
                JTree(
                    root = root,
                    expandedNodes = expanded,
                    onExpandedChange = { next ->
                        val newlyExpanded = next - expanded
                        val branch = newlyExpanded.firstOrNull { it in firstLevel }
                        expanded = if (branch != null) (next - firstLevel) + branch + root else next
                    },
                )
            }
            DemoRow {
                JButton("Expand Set 002", { expanded = setOf(root, firstLevel[1]) })
                JButton("Collapse all", { expanded = setOf(root) })
            }
            HintText("Expanding a first-level node collapses its siblings, mirroring the TreeWillExpandListener that calls collapseFirstHierarchy.")
        }
        OutputBox("Expanded branches: ${expanded.count { it in firstLevel }}")
    }
}

@Composable
fun ToggleSwitchTip() {
    var first by remember { mutableStateOf(false) }
    var second by remember { mutableStateOf(true) }
    var third by remember { mutableStateOf(false) }
    ScrollableExample {
        DemoSection("Slider painted as a toggle switch") {
            DemoRow {
                JLabel("Default", Modifier.width(110.dp))
                G23Switch(first, { first = it }, 18.dp)
            }
            DemoRow {
                JLabel("Thumb size", Modifier.width(110.dp))
                G23Switch(second, { second = it }, 24.dp)
            }
            DemoRow {
                JLabel("ToggleSwitchPainter", Modifier.width(110.dp))
                G23Switch(third, { third = it }, 20.dp, showLabels = true)
            }
            HintText("The original substitutes the slider track and thumb painters; dragging the knob or clicking the track flips the value between On and Off.")
        }
        OutputBox("Default=$first / Thumb size=$second / Painter=$third")
    }
}

@Composable
private fun G23Switch(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    thumb: Dp,
    showLabels: Boolean = false,
) {
    val look = LocalSwingLookAndFeel.current
    val progress by animateFloatAsState(if (checked) 1f else 0f, tween(180), label = "switch")
    val measurer = rememberTextMeasurer()
    Box(
        Modifier
            .width(76.dp)
            .height(32.dp)
            .clickable { onCheckedChange(!checked) },
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val radius = size.height / 2f
            drawRoundRect(
                color = if (checked) Color(0xFFE88A1A) else Color(0xFF9A9A9A),
                cornerRadius = CornerRadius(radius),
                size = size,
            )
            drawRoundRect(
                color = Color(0xFF5E5E5E),
                topLeft = Offset(1f, 1f),
                size = Size(size.width - 2f, size.height - 2f),
                cornerRadius = CornerRadius(radius - 1f),
                style = Stroke(2.dp.toPx()),
            )
            if (showLabels) {
                listOf("Off", "On").forEachIndexed { index, text ->
                    val layout = measurer.measure(text, TextStyle(fontSize = 10.sp, color = Color.White))
                    drawText(
                        layout,
                        topLeft = Offset(
                            if (index == 0) size.width - layout.size.width - 10.dp.toPx() else 10.dp.toPx(),
                            (size.height - layout.size.height) / 2f,
                        ),
                    )
                }
            }
            val padding = (size.height - thumb.toPx()) / 2f
            val travel = size.width - thumb.toPx() - padding * 2f
            drawCircle(Color.White, thumb.toPx() / 2f, Offset(padding + thumb.toPx() / 2f + travel * progress, size.height / 2f))
            drawCircle(Color(0xFF777777), thumb.toPx() / 2f, Offset(padding + thumb.toPx() / 2f + travel * progress, size.height / 2f), style = Stroke(1.dp.toPx()))
        }
    }
}

@Composable
fun ToggleTreeNodeByKeyStrokeTip() {
    val root = remember {
        JTreeNode("Root", listOf(
            JTreeNode("Set 001", listOf(JTreeNode("111111111"), JTreeNode("22222222222"))),
            JTreeNode("Set 002", listOf(JTreeNode("4444444444444"), JTreeNode("55555555"))),
            JTreeNode("Set 003", listOf(JTreeNode("666666666666666"))),
        ))
    }
    var expanded by remember { mutableStateOf(setOf(root)) }
    var selected by remember { mutableStateOf<JTreeNode?>(root) }
    var feedback by remember { mutableStateOf("Select a node, then press Ctrl+T.") }
    val focusRequester = remember { FocusRequester() }
    fun toggle() {
        val node = selected ?: return
        expanded = if (node in expanded) expanded - node else expanded + node
        feedback = "Ctrl+T toggled ${node.label}"
    }
    fun toggleShift() {
        val node = selected ?: return
        expanded = if (node in expanded) expanded - node else expanded + node
        feedback = "Ctrl+Shift+T toggled ${node.label}"
    }
    LaunchedEffect(Unit) { focusRequester.requestFocus() }
    ScrollableExample {
        DemoSection("KeyStroke bound tree toggle") {
            Box(
                Modifier
                    .fillMaxWidth()
                    .focusRequester(focusRequester)
                    .onKeyEvent { event ->
                        if (event.type == KeyEventType.KeyDown && event.isCtrlPressed && event.key == Key.T) {
                            if (event.isShiftPressed) toggleShift() else toggle()
                            true
                        } else {
                            false
                        }
                    },
            ) {
                JScrollPane(Modifier.fillMaxWidth().height(230.dp)) {
                    JTree(
                        root = root,
                        selected = selected,
                        onSelectionChange = { selected = it },
                        expandedNodes = expanded,
                        onExpandedChange = { expanded = it },
                    )
                }
            }
            DemoRow {
                JButton("Ctrl+T", { toggle() })
                JButton("Ctrl+Shift+T", { toggleShift() })
            }
            HintText("Two input-map entries are installed on the tree: Ctrl+T and Ctrl+Shift+T both toggle the lead selection row without touching the mouse.")
        }
        OutputBox(feedback)
    }
}

// ---------------------------------------------------------------------------
// Toolbars.
// ---------------------------------------------------------------------------

@Composable
fun ToolBarButtonToolTipOrientationTip() {
    var leftToRight by remember { mutableStateOf(true) }
    var status by remember { mutableStateOf("Hover or click a colour button.") }
    val colors = listOf("red" to Color.Red, "green" to Color.Green, "blue" to Color.Blue, "cyan" to Color.Cyan, "orange" to Color(0xFFFFA500))
    ScrollableExample {
        DemoSection("Toolbar tooltip placement follows orientation") {
            JToolBar(Modifier.fillMaxWidth()) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(3.dp), verticalAlignment = Alignment.CenterVertically) {
                    val ordered = if (leftToRight) colors else colors.reversed()
                    ordered.forEachIndexed { index, (name, color) ->
                        val source = remember(name) { MutableInteractionSource() }
                        val isHovered by source.collectIsHoveredAsState()
                        Box {
                            JButton(
                                text = {
                                    Icon(painter = G23ColorPainter(color), modifier = Modifier.size(16.dp))
                                },
                                onClick = { status = "Selected $name" },
                                modifier = Modifier.size(30.dp).hoverable(source),
                                minWidth = 30.dp,
                            )
                            if (isHovered) {
                                JToolTip(
                                    name,
                                    Modifier
                                        .offset(x = if (leftToRight) 2.dp else (-24).dp, y = 30.dp)
                                        .zIndex(3f),
                                )
                            }
                        }
                    }
                    JCheckBox("isLeftToRight", leftToRight, { leftToRight = it }, toolTipText = "Reverse toolbar order")
                }
            }
            HintText("The balloon tooltip is positioned relative to the toolbar constraint: left-to-right buttons show it centred below, while right-to-left places it mirrored.")
        }
        OutputBox("Orientation: ${if (leftToRight) "LEFT_TO_RIGHT" else "RIGHT_TO_LEFT"} / $status")
    }
}

@Composable
fun ToolBarDockingBackgroundTip() {
    var translucent by remember { mutableStateOf(true) }
    var floating by remember { mutableStateOf(false) }
    var buttonClicks by remember { mutableIntStateOf(0) }
    var radio by remember { mutableStateOf(false) }
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("Docking and floating background colours") {
            DemoRow {
                JCheckBox("translucent", translucent, { translucent = it })
                JCheckBox("floating", floating, { floating = it })
            }
            JToolBar(Modifier.fillMaxWidth()) {
                JButton("Button", { buttonClicks++; floating = !floating })
                JLabel("   ")
                JRadioButton("RadioButton", radio, { radio = it })
            }
            Box(Modifier.fillMaxWidth().height(140.dp).g23Checker().border(1.dp, look.colors.border)) {
                Box(
                    Modifier
                        .fillMaxWidth(0.55f)
                        .fillMaxHeight()
                        .align(Alignment.CenterStart)
                        .background(if (translucent) Color(0x64, 0xFF, 0x00, 0x00) else Color.Red),
                    contentAlignment = Alignment.Center,
                ) {
                    JLabel("docking background", color = Color.White)
                }
                Box(
                    Modifier
                        .fillMaxWidth(0.44f)
                        .fillMaxHeight()
                        .align(Alignment.CenterEnd)
                        .offset(x = if (floating) (-6).dp else 0.dp, y = if (floating) (-10).dp else 0.dp)
                        .background(if (translucent) Color(0x64, 0x00, 0x00, 0xFF) else Color.Blue),
                    contentAlignment = Alignment.Center,
                ) {
                    JLabel("floating background", color = Color.White)
                }
            }
            HintText("The checkbox switches the docking/floating colours between opaque and translucent; moving the floating strip shows the docked area underneath.")
        }
        OutputBox("docking=${if (translucent) "#64FF0000" else "#FF0000"} floating=${if (translucent) "#640000FF" else "#0000FF"} / clicks=$buttonClicks / radio=$radio")
    }
}

@Composable
fun ToolBarLayoutTip() {
    val look = LocalSwingLookAndFeel.current
    var status by remember { mutableStateOf("Press an icon button.") }
    @Composable
    fun bar(title: String) {
        JToolBar(Modifier.fillMaxWidth()) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                JButton(
                    text = { Icon(painter = G23ColorPainter(Color.Red), modifier = Modifier.size(16.dp)) },
                    onClick = { status = "$title: red" },
                    minWidth = 34.dp,
                )
                JButton(
                    text = { Icon(painter = G23ColorPainter(Color.Green), modifier = Modifier.size(16.dp)) },
                    onClick = { status = "$title: green" },
                    minWidth = 34.dp,
                )
                Spacer(Modifier.weight(1f))
                JButton(
                    text = { Icon(painter = G23ColorPainter(Color.Blue), modifier = Modifier.size(16.dp)) },
                    onClick = { status = "$title: blue" },
                    minWidth = 34.dp,
                )
            }
        }
    }
    ScrollableExample {
        DemoSection("JToolBar vs JButton toolbar") {
            bar("JToolBar")
            Box(
                Modifier.fillMaxWidth().height(100.dp).background(look.colors.fieldBackground).border(1.dp, look.colors.fieldBorder),
                contentAlignment = Alignment.Center,
            ) {
                JLabel("text area content")
            }
            bar("JButton")
            HintText("The toolbar lays icons in a row and a glue component pushes the last icon to the trailing edge; the bottom bar uses plain toolbar buttons.")
        }
        OutputBox(status)
    }
}

@Composable
fun ToolBarSeparatorSizeTip() {
    var width by remember { mutableIntStateOf(10) }
    var height by remember { mutableIntStateOf(32) }
    var checked by remember { mutableStateOf(false) }
    var radio by remember { mutableStateOf(false) }
    var toggled by remember { mutableStateOf(false) }
    var clicks by remember { mutableIntStateOf(0) }
    fun reset() {
        width = 10
        height = 32
    }
    ScrollableExample {
        DemoSection("ToolBar.separatorSize") {
            JToolBar(Modifier.fillMaxWidth().height(48.dp)) {
                JCheckBox("JCheckBox", checked, { checked = it })
                G23BarSeparator(width, height)
                JRadioButton("JRadioButton", radio, { radio = it })
                G23BarSeparator(width, height)
                JButton("JButton", { clicks++ })
                G23BarSeparator(width, height)
                JToggleButton("JToggleButton", toggled, { toggled = it })
            }
            DemoRow {
                JLabel("width:")
                JSpinner(width, { width = it }, Modifier.width(78.dp), min = -10, max = 50)
                JLabel("height:")
                JSpinner(height, { height = it }, Modifier.width(78.dp), min = -10, max = 50)
                JButton("reset", { reset() })
            }
            HintText("Each separator receives the spinner dimensions; negative values shrink the separator below its preferred size, as in the upstream reset action.")
        }
        OutputBox("Separator size: ${width} x ${height} / check=$checked radio=$radio toggle=$toggled clicks=$clicks")
    }
}

@Composable
private fun G23BarSeparator(width: Int, height: Int) {
    val look = LocalSwingLookAndFeel.current
    Box(
        Modifier
            .padding(horizontal = 3.dp)
            .width(width.coerceAtLeast(1).dp)
            .height(height.coerceAtLeast(1).dp)
            .background(look.colors.controlDarkShadow.copy(alpha = 0.65f)),
    )
}

@Composable
fun ToolButtonPopupTip() {
    var open by remember { mutableIntStateOf(-1) }
    val popupEntries = listOf(
        JMenuItemModel.Action("000", { open = -1 }),
        JMenuItemModel.Action("11111", { open = -1 }),
        JMenuItemModel.Separator,
        JMenuItemModel.Action("2222222", { open = -1 }),
    )
    val entries2 = listOf(
        JMenuItemModel.Action("33333333333333", { open = -1 }),
        JMenuItemModel.Separator,
        JMenuItemModel.Action("4444", { open = -1 }),
        JMenuItemModel.Action("5555555555", { open = -1 }),
    )
    ScrollableExample {
        DemoSection("Toolbar buttons that open a popup menu") {
            Box(Modifier.fillMaxWidth()) {
                JToolBar(Modifier.fillMaxWidth()) {
                    Box {
                        JToggleButton("Text ▾", open == 0, { open = if (it) 0 else -1 })
                        if (open == 0) {
                            JPopupMenu(popupEntries, true, { open = -1 }, offset = IntOffset(0, 30), minWidth = 160.dp)
                        }
                    }
                    Box {
                        JToggleButton("▾", open == 1, { open = if (it) 1 else -1 })
                        if (open == 1) {
                            JPopupMenu(entries2, true, { open = -1 }, offset = IntOffset(-18, 30), minWidth = 160.dp)
                        }
                    }
                    Box {
                        JToggleButton("Icon+Text ▾", open == 2, { open = if (it) 2 else -1 })
                        if (open == 2) {
                            JPopupMenu(entries2, true, { open = -1 }, offset = IntOffset(-40, 30), minWidth = 160.dp)
                        }
                    }
                }
            }
            HintText("A toggle button stays selected while its popup is showing; the arrow is part of the button label and the popup is anchored just below it.")
        }
        OutputBox(if (open >= 0) "Popup $open is showing" else "No popup open")
    }
}

// ---------------------------------------------------------------------------
// Tooltip examples.
// ---------------------------------------------------------------------------

@Composable
fun ToolTipAfterMouseWheelEventTip() {
    val items = remember { List(30) { "${it / 10}: ${"${it % 10}".repeat(5)}" } }
    val state = rememberScrollState()
    var hovered by remember { mutableIntStateOf(-1) }
    val scope = rememberCoroutineScope()
    val rowHeight = with(LocalDensity.current) { 24.dp.roundToPx() }
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("Tooltip after a mouse wheel event") {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(190.dp)
                    .border(1.dp, look.colors.fieldBorder)
                    .clipToBounds(),
            ) {
                Column(Modifier.fillMaxSize().verticalScroll(state)) {
                    items.forEachIndexed { index, text ->
                        val source = remember(index) { MutableInteractionSource() }
                        val isHovered by source.collectIsHoveredAsState()
                        LaunchedEffect(isHovered) { if (isHovered) hovered = index else if (hovered == index) hovered = -1 }
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .height(24.dp)
                                .hoverable(source)
                                .background(if (index == hovered) look.colors.selectionBackground.copy(alpha = 0.2f) else Color.Transparent),
                            contentAlignment = Alignment.CenterStart,
                        ) {
                            JLabel(text, Modifier.padding(start = 8.dp), fontSize = 11.sp)
                        }
                    }
                }
                if (hovered >= 0) {
                    JToolTip(
                        "getToolTipLocation row $hovered",
                        Modifier
                            .offset {
                                IntOffset(
                                    8.dp.roundToPx(),
                                    ((hovered + 1) * rowHeight - state.value).coerceIn(0, 170.dp.roundToPx()),
                                )
                            }
                            .zIndex(2f),
                    )
                }
            }
            DemoRow {
                JButton("Wheel down", { scope.launch { state.scrollTo((state.value + 3 * rowHeight).coerceAtMost(state.maxValue)) } })
                JButton("Wheel up", { scope.launch { state.scrollTo((state.value - 3 * rowHeight).coerceAtLeast(0)) } })
            }
            HintText("After wheel scrolling the stored mouse position may be stale; the cell bounds are used again before placing the tooltip.")
        }
    }
}

@Composable
fun ToolTipBorderTip() {
    var hovered by remember { mutableIntStateOf(-1) }
    var clicks by remember { mutableIntStateOf(0) }
    val look = LocalSwingLookAndFeel.current
    @Composable
    fun tooltipButton(label: String, index: Int) {
        val source = remember(index) { MutableInteractionSource() }
        val isHovered by source.collectIsHoveredAsState()
        LaunchedEffect(isHovered) { if (isHovered) hovered = index else if (hovered == index) hovered = -1 }
        Box {
            JButton(label, { clicks++ }, Modifier.hoverable(source))
            if (isHovered) {
                val tipModifier = Modifier.offset(y = 30.dp).zIndex(2f)
                if (index == 0) {
                    Column(
                        tipModifier
                            .background(look.colors.tooltipBackground)
                            .border(1.dp, look.colors.tooltipBorder)
                            .padding(6.dp),
                    ) {
                        JLabel("TitledBorder ToolTip", fontSize = 10.sp, color = look.colors.disabledForeground)
                        JLabel("Test - ToolTipText0", fontSize = 11.sp)
                    }
                } else {
                    Row(
                        tipModifier
                            .background(look.colors.tooltipBackground)
                            .border(1.dp, look.colors.tooltipBorder),
                    ) {
                        Box(Modifier.width(10.dp).height(26.dp).background(Color.Green))
                        JLabel("Test - ToolTipText1", Modifier.padding(6.dp), fontSize = 11.sp)
                    }
                }
            }
        }
    }
    ScrollableExample {
        DemoSection("Custom tooltip borders") {
            tooltipButton("ToolTip1", 0)
            Spacer(Modifier.height(8.dp))
            tooltipButton("ToolTip2", 1)
            HintText("The upstream createToolTip override compounds the default border with a TitledBorder or a green MatteBorder; equivalent borders are drawn around these tooltips.")
        }
        OutputBox("Button clicks: $clicks")
    }
}

@Composable
fun ToolTipIconTip() {
    var hovered by remember { mutableIntStateOf(-1) }
    val look = LocalSwingLookAndFeel.current
    @Composable
    fun iconLabel(text: String, index: Int) {
        val source = remember(index) { MutableInteractionSource() }
        val isHovered by source.collectIsHoveredAsState()
        LaunchedEffect(isHovered) { if (isHovered) hovered = index else if (hovered == index) hovered = -1 }
        Box {
            JLabel(text, Modifier.hoverable(source).padding(4.dp))
            if (isHovered) {
                Row(
                    Modifier
                        .offset(y = 26.dp)
                        .zIndex(2f)
                        .background(look.colors.tooltipBackground)
                        .border(1.dp, look.colors.tooltipBorder)
                        .padding(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Canvas(Modifier.size(16.dp)) {
                        drawCircle(Color(0xFFFFC107), size.minDimension / 2f)
                        drawCircle(Color(0xFF5D4037), size.minDimension / 5f, Offset(size.width * 0.35f, size.height * 0.45f))
                    }
                    JLabel(if (index == 0) "Test1" else "Test2", fontSize = 11.sp)
                }
            }
        }
    }
    ScrollableExample {
        DemoSection("Icons inside a tooltip") {
            iconLabel("ToolTip icon using JLabel", 0)
            Spacer(Modifier.height(8.dp))
            iconLabel("ToolTip icon using MatteBorder", 1)
            Spacer(Modifier.height(8.dp))
            iconLabel("ToolTip icon using HTML tags", 1)
            HintText("The first tooltip lays out an icon label in a BorderLayout; the second reserves icon width through a matte border; both show the icon and text.")
        }
    }
}

@Composable
fun ToolTipInComboBoxTip() {
    val items = listOf("aaa", "bb", "c")
    var editableIndex by remember { mutableIntStateOf(0) }
    var plainIndex by remember { mutableIntStateOf(1) }
    var hovered by remember { mutableIntStateOf(-1) }
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("Per-item tooltips in a combo box") {
            LabeledRow("setEditable(true):") {
                JComboBox(items, editableIndex, { editableIndex = it }, Modifier.width(160.dp), editable = true)
            }
            LabeledRow("setEditable(false):") {
                JComboBox(items, plainIndex, { plainIndex = it }, Modifier.width(160.dp))
            }
            Column(Modifier.fillMaxWidth().border(1.dp, look.colors.fieldBorder)) {
                items.forEachIndexed { index, text ->
                    val source = remember(index) { MutableInteractionSource() }
                    val isHovered by source.collectIsHoveredAsState()
                    LaunchedEffect(isHovered) { if (isHovered) hovered = index else if (hovered == index) hovered = -1 }
                    Box {
                        Box(
                            Modifier.fillMaxWidth().height(24.dp).hoverable(source).background(
                                if (hovered == index) look.colors.selectionBackground.copy(alpha = 0.2f) else Color.Transparent,
                            ),
                            contentAlignment = Alignment.CenterStart,
                        ) {
                            JLabel(text, Modifier.padding(start = 8.dp), fontSize = 11.sp)
                        }
                        if (isHovered) {
                            JToolTip("Item$index: $text", Modifier.offset(x = 90.dp, y = 22.dp).zIndex(2f))
                        }
                    }
                }
            }
            HintText("The combo renderer sets a tooltip on each item component; the list below mirrors the per-item text shown by the upstream renderer.")
        }
    }
}

@Composable
fun ToolTipLocationTip() {
    var position by remember { mutableStateOf(Offset(90f, 80f)) }
    var dragging by remember { mutableStateOf(false) }
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("Tooltip follows mouse drag") {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .g23Checker()
                    .border(1.dp, look.colors.border)
                    .pointerInput(Unit) {
                        detectDragGestures(
                            onDragStart = { offset -> position = offset; dragging = true },
                            onDragEnd = { dragging = false },
                            onDragCancel = { dragging = false },
                        ) { change, amount ->
                            change.consume()
                            position += amount
                        }
                    },
            ) {
                JLabel(
                    "mouseDragged: Show JToolTip",
                    Modifier.align(Alignment.TopCenter).padding(top = 8.dp).background(look.colors.panelBackground).padding(3.dp),
                    fontSize = 11.sp,
                )
                if (dragging) {
                    JToolTip(
                        "Window(x, y)=(${position.x.roundToInt()}, ${position.y.roundToInt()})",
                        Modifier
                            .offset {
                                IntOffset(
                                    (position.x - 50).roundToInt().coerceAtLeast(0),
                                    (position.y - 34).roundToInt().coerceAtLeast(0),
                                )
                            }
                            .zIndex(3f),
                    )
                }
            }
            HintText("The original positions a popup above the drag point so that it never covers the cursor; drag inside the preview to move the tooltip.")
        }
        OutputBox("Cursor: (${position.x.roundToInt()}, ${position.y.roundToInt()})")
    }
}

@Composable
fun ToolTipManagerTip() {
    var enabled by remember { mutableStateOf(true) }
    var last by remember { mutableStateOf("Hover a control to see its tooltip.") }
    ScrollableExample {
        DemoSection("ToolTipManager enabled state") {
            DemoRow {
                JRadioButton("on", enabled, { last = "ToolTipManager enabled"; enabled = true })
                JRadioButton("off", !enabled, { last = "ToolTipManager disabled"; enabled = false })
            }
            DemoRow {
                JLabel("label", toolTipText = if (enabled) "JLabel - ToolTip" else null)
                JTextField("JTextField", {}, Modifier.width(170.dp), toolTipText = if (enabled) "JTextField" else null)
                JButton("button", { last = "Button clicked" }, toolTipText = if (enabled) "JButton - ToolTip" else null)
            }
            JTextArea(
                "JTextArea",
                {},
                Modifier.fillMaxWidth().height(80.dp),
                editable = false,
                rows = 3,
                toolTipText = if (enabled) "JTextArea - ToolTip" else null,
            )
            HintText("The radio buttons call setEnabled on the shared ToolTipManager; every component below removes or restores its tooltip text accordingly.")
        }
        OutputBox(last)
    }
}

@Composable
fun ToolTipOnCellBoundsTip() {
    val items = listOf(
        "ABCDEFGHIJKLMNOPQRSTUVWXYZ",
        "111",
        "111222",
        "11122233",
        "123456789012345678901234567890",
        "bbb1",
        "bbb12",
        "1234567890-+*/=ABCDEFGHIJKLMNOPQRSTUVWXYZ",
    )
    var hovered by remember { mutableIntStateOf(-1) }
    var cellBounds by remember { mutableStateOf(true) }
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("Tooltip anchored to cell bounds") {
            JCheckBox("getToolTipLocation = cell bounds", cellBounds, { cellBounds = it })
            Box(
                Modifier
                    .width(230.dp)
                    .height(200.dp)
                    .background(look.colors.fieldBackground)
                    .border(1.dp, look.colors.fieldBorder)
                    .clipToBounds(),
            ) {
                Column(Modifier.fillMaxSize()) {
                    items.forEachIndexed { index, text ->
                        val source = remember(index) { MutableInteractionSource() }
                        val isHovered by source.collectIsHoveredAsState()
                        LaunchedEffect(isHovered) { if (isHovered) hovered = index else if (hovered == index) hovered = -1 }
                        Box(
                            Modifier.fillMaxWidth().height(23.dp).hoverable(source).background(
                                if (hovered == index) look.colors.selectionBackground.copy(alpha = 0.2f) else Color.Transparent,
                            ),
                            contentAlignment = Alignment.CenterStart,
                        ) {
                            JLabel(text, Modifier.fillMaxWidth().padding(horizontal = 5.dp), maxLines = 1, overflow = TextOverflow.Ellipsis, fontSize = 11.sp)
                        }
                    }
                }
                if (hovered >= 0 && items[hovered].length > 20) {
                    JToolTip(
                        items[hovered],
                        Modifier
                            .offset(x = if (cellBounds) 4.dp else 80.dp, y = (hovered * 23 + 24).dp)
                            .zIndex(2f),
                    )
                }
            }
            HintText("The tooltip is only shown when the renderer text is wider than the viewport; toggling the checkbox moves it from the cell origin to the default pointer location.")
        }
    }
}

@Composable
fun ToolTipOnMouseOverOfWordTip() {
    val sentence = "The quick brown fox jumps over the lazy dog"
    var hovered by remember { mutableIntStateOf(-1) }
    val look = LocalSwingLookAndFeel.current
    val words = sentence.split(" ")
    var cursor = 0
    val spans = words.map { word ->
        val start = cursor
        cursor += word.length + 1
        Triple(word, start, start + word.length)
    }
    ScrollableExample {
        DemoSection("Word tooltips in a text area") {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .background(look.colors.fieldBackground)
                    .border(1.dp, look.colors.fieldBorder)
                    .padding(10.dp),
            ) {
                Column {
                    Row {
                        spans.forEachIndexed { index, (word, start, end) ->
                            val source = remember(index) { MutableInteractionSource() }
                            val isHovered by source.collectIsHoveredAsState()
                            LaunchedEffect(isHovered) { if (isHovered) hovered = index else if (hovered == index) hovered = -1 }
                            Box {
                                JLabel(
                                    word + " ",
                                    Modifier
                                        .hoverable(source)
                                        .background(if (isHovered) look.colors.selectionBackground.copy(alpha = 0.25f) else Color.Transparent)
                                        .padding(vertical = 2.dp),
                                )
                                if (isHovered) {
                                    JToolTip(
                                        "$word($start-$end)",
                                        Modifier.offset(y = 22.dp).zIndex(2f),
                                    )
                                }
                            }
                        }
                    }
                    JLabel("TextArea tooltips use viewToModel plus Utilities.getWordStart/getWordEnd.", Modifier.padding(top = 10.dp), color = look.colors.disabledForeground, fontSize = 11.sp)
                }
            }
            HintText("Hovering any word shows the word and its start/end offsets, exactly what the original getToolTipText override computes.")
        }
    }
}

@Composable
fun TooltipInTableCellTip() {
    val iconSets = listOf(
        listOf("information", "error"),
        listOf("error", "information", "warning", "question"),
        listOf("question", "error", "warning"),
        listOf("information"),
        listOf("warning", "question"),
    )
    val columns = listOf(JTableColumn("String", width = 90.dp), JTableColumn("List<Icon>"))
    val rows = iconSets.mapIndexed { index, icons -> listOf("item ${index + 1}", "${icons.size} icons") }
    var selectedRow by remember { mutableStateOf<Int?>(0) }
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("Tooltip for a table cell renderer") {
            JTable(columns, rows, Modifier.fillMaxWidth().height(170.dp), selectedRow, { selectedRow = it })
            selectedRow?.takeIf { it in iconSets.indices }?.let { row ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .background(look.colors.tooltipBackground)
                        .border(1.dp, look.colors.tooltipBorder)
                        .padding(6.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    iconSets[row].forEachIndexed { index, name ->
                        Canvas(Modifier.size(18.dp)) {
                            drawCircle(
                                when (name) {
                                    "error" -> Color(0xFFD32F2F)
                                    "warning" -> Color(0xFFFF9800)
                                    "question" -> Color(0xFF1976D2)
                                    else -> Color(0xFF388E3C)
                                },
                                size.minDimension / 2f,
                            )
                            drawCircle(Color.White, size.minDimension / 7f, Offset(size.width / 2f, size.height * 0.42f))
                            drawRect(Color.White, Offset(size.width * 0.46f, size.height * 0.55f), Size(size.width * 0.08f, size.height * 0.2f))
                        }
                    }
                    JLabel("Row $row tooltip: ${iconSets[row].joinToString()}", fontSize = 11.sp)
                }
            }
            HintText("The original table model returns a List<Icon> and the cell renderer paints every icon; selecting a row shows the same icons inside a tooltip-like panel.")
        }
    }
}

// ---------------------------------------------------------------------------
// Text / graphics examples.
// ---------------------------------------------------------------------------

@Composable
fun TrackingTip() {
    var tracking by remember { mutableIntStateOf(0) }
    val measurer = rememberTextMeasurer()
    ScrollableExample {
        DemoSection("TextAttribute.TRACKING and scaled badges") {
            LabeledRow("Tracking:") {
                JSlider(tracking, { tracking = it }, Modifier.width(220.dp), min = -10, max = 10)
                JLabel("${tracking / 100f}")
            }
            Column(Modifier.fillMaxWidth().background(Color.White).padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                listOf("Default" to 0f, "TRACKING_TIGHT (-.04f)" to -0.4f, "TRACKING_LOOSE (.04f)" to 0.4f).forEach { (label, extra) ->
                    BasicText(
                        "1234567890 $label",
                        style = TextStyle(fontSize = 15.sp, color = Color(0xFF202020), letterSpacing = (tracking / 100f + extra).sp),
                    )
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(18.dp), verticalAlignment = Alignment.CenterVertically) {
                listOf(128, 256, 1024).forEach { value ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Canvas(Modifier.size(34.dp)) {
                            drawCircle(Color(0xAAFF3232))
                            val text = if (value > 999) "1K+" else value.toString()
                            val layout = measurer.measure(text, TextStyle(fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White))
                            scale(if (text.length < 3) 1f else 0.95f, 1f, center) {
                                drawText(layout, topLeft = Offset((size.width - layout.size.width) / 2f, (size.height - layout.size.height) / 2f))
                            }
                        }
                        JLabel(value.toString(), fontSize = 10.sp)
                    }
                }
            }
            HintText("Tracking changes the spacing between glyphs; badges with three or more characters are horizontally scaled or tracked so they still fit the circle.")
        }
        OutputBox("Tracking = ${tracking / 100f}")
    }
}

@Composable
fun TransformedShapeTip() {
    val transition = rememberInfiniteTransition(label = "font-rotate")
    val angle by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(tween(6000, easing = LinearEasing)),
        label = "angle",
    )
    val look = LocalSwingLookAndFeel.current
    val measurer = rememberTextMeasurer()
    ScrollableExample {
        DemoSection("Rotating a TextLayout outline") {
            Canvas(
                Modifier
                    .fillMaxWidth()
                    .height(240.dp)
                    .background(look.colors.fieldBackground)
                    .border(1.dp, look.colors.fieldBorder),
            ) {
                val layout = measurer.measure("A", TextStyle(fontSize = 150.sp, fontFamily = FontFamily.Serif, color = Color.Black))
                val topLeft = Offset((size.width - layout.size.width) / 2f, (size.height - layout.size.height) / 2f)
                rotate(angle, Offset(size.width / 2f, size.height / 2f)) {
                    drawText(layout, topLeft = topLeft)
                }
            }
            HintText("The original builds the glyph outline with TextLayout#getOutline and repaints it every 10 ms; here the same outline text is rotated inside a canvas.")
        }
        OutputBox("Rotation angle: ${angle.roundToInt()} degrees")
    }
}

// ---------------------------------------------------------------------------
// Translucency examples.
// ---------------------------------------------------------------------------

@Composable
private fun G23TranslucentButton(text: String, onClick: () -> Unit, wide: Boolean = false) {
    val source = remember { MutableInteractionSource() }
    val hovered by source.collectIsHoveredAsState()
    val pressed by source.collectIsPressedAsState()
    val top = when {
        pressed -> Color.White.copy(alpha = 0.1f)
        hovered -> Color.White.copy(alpha = 0.4f)
        else -> Color.White.copy(alpha = 0.2f)
    }
    val bottom = when {
        pressed -> Color.White.copy(alpha = 0.2f)
        hovered -> Color.White.copy(alpha = 0.1f)
        else -> Color.Black.copy(alpha = 0.4f)
    }
    Box(
        Modifier
            .height(30.dp)
            .width(if (wide) 190.dp else 96.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(Brush.verticalGradient(listOf(top, bottom)))
            .border(1.dp, Color.Black.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
            .hoverable(source)
            .clickable(interactionSource = source, indication = null, onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        JLabel(text, color = Color.White)
    }
}

@Composable
fun TranslucentButtonTip() {
    var message by remember { mutableStateOf("Click a translucent button.") }
    ScrollableExample {
        DemoSection("Translucent buttons over a texture") {
            Column(
                Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .g23Checker(10.dp)
                    .border(1.dp, LocalSwingLookAndFeel.current.colors.border)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterVertically),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    G23TranslucentButton("1", { message = "1" })
                    G23TranslucentButton("22222222", { message = "22222222" })
                }
                G23TranslucentButton("333333333333333333", { message = "333333333333333333" }, wide = true)
                G23TranslucentButton("☎ text", { message = "☎ text" })
            }
            HintText("The buttons paint a rounded gradient with alpha and switch their gradient colours on rollover and press, so the checker texture remains visible underneath.")
        }
        OutputBox("Last button: $message")
    }
}

@Composable
fun TranslucentFrameTip() {
    var translucent by remember { mutableStateOf(true) }
    var message by remember { mutableStateOf("Press a frame button.") }
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("Translucent internal frames") {
            JCheckBox("Translucent content panes", translucent, { translucent = it })
            JDesktopPane(Modifier.fillMaxWidth().height(250.dp)) {
                JInternalFrame("frame0", Modifier.offset(x = 8.dp, y = 6.dp), closable = false) {
                    Box(
                        Modifier.fillMaxSize().background(
                            if (translucent) Color(0x64, 0x64, 0x64, 0xC8) else Color(0xFF6464C8),
                        ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            JLabel("label")
                            JButton("button", { message = "frame0 button" })
                        }
                    }
                }
                JInternalFrame("frame1", Modifier.offset(x = 110.dp, y = 80.dp), closable = false) {
                    Box(
                        Modifier.fillMaxSize().background(
                            if (translucent) Color(0x64, 0xC8, 0x64, 0x64) else Color(0xFFC86464),
                        ),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            JLabel("label")
                            JButton("button", { message = "frame1 button" })
                        }
                    }
                }
            }
            HintText("Each frame keeps a non-opaque content pane with a translucent colour; the desktop and the other frame stay visible through it.")
        }
        OutputBox("${if (translucent) "Content alpha = 100/255" else "Content is opaque"} / $message")
    }
}

@Composable
fun TranslucentFrameRepaintTip() {
    var running by remember { mutableStateOf(true) }
    var seconds by remember { mutableIntStateOf(0) }
    var texture by remember { mutableIntStateOf(0) }
    var repaints by remember { mutableIntStateOf(0) }
    LaunchedEffect(running) {
        while (running) {
            delay(1000)
            seconds++
            repaints++
        }
    }
    val look = LocalSwingLookAndFeel.current
    val hours = 12
    val minutes = 30
    val time = "${g23Two(hours)}:${g23Two(minutes)}:${g23Two(seconds % 60)}"
    ScrollableExample {
        DemoSection("Digital clock with a repaint-on-change timer") {
            DemoRow {
                JCheckBox("timer", running, { running = it })
                JComboBox(
                    listOf("Color(.5f, .8f, .5f, .5f)", "Image TexturePaint", "Checker TexturePaint"),
                    texture,
                    { texture = it },
                    Modifier.width(220.dp),
                )
            }
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(170.dp)
                    .g23Checker(12.dp)
                    .border(1.dp, look.colors.border),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    Modifier
                        .width(280.dp)
                        .height(110.dp)
                        .drawBehind {
                            when (texture) {
                                0 -> drawRect(Color(0x80, 0xCC, 0x80, 0x80))
                                1 -> {
                                    drawRect(Color(0xFFEEDDCC))
                                    for (i in 0..8) {
                                        drawRect(Color(0x33, 0x66, 0x99, 0x66), Offset(i * 32f, 0f), Size(16f, size.height))
                                    }
                                }
                                else -> {
                                    val step = 12.dp.toPx()
                                    var y = 0f
                                    var row = 0
                                    while (y < size.height) {
                                        var x = 0f
                                        var column = 0
                                        while (x < size.width) {
                                            drawRect(if ((row + column) % 2 == 0) Color(0x8032C896) else Color(0x8032C864), Offset(x, y), Size(step, step))
                                            x += step
                                            column++
                                        }
                                        y += step
                                        row++
                                    }
                                }
                            }
                        }
                        .padding(10.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    JLabel(time, fontSize = 46.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
            }
            HintText("The timer fires about every 100 ms but the label is rewritten only when the formatted time changes; the texture choice repaints the whole translucent panel.")
        }
        OutputBox("time=$time / repaint requests=$repaints")
    }
}

@Composable
fun TranslucentFrameShapeTip() {
    var shaped by remember { mutableStateOf(true) }
    var visible by remember { mutableStateOf(true) }
    var offset by remember { mutableStateOf(Offset(40f, 40f)) }
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("Window shape versus translucent painting") {
            DemoRow {
                JRadioButton("use Window#setShape(...)", shaped, { shaped = true })
                JRadioButton("not use Window#setShape(...)", !shaped, { shaped = false })
                JButton("Show", { visible = true })
            }
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(230.dp)
                    .g23Checker(10.dp)
                    .border(1.dp, look.colors.border)
                    .clipToBounds(),
            ) {
                if (visible) {
                    val shapeModifier = if (shaped) Modifier.clip(RoundedCornerShape(32.dp)) else Modifier
                    Row(
                        Modifier
                            .offset { IntOffset(offset.x.roundToInt(), offset.y.roundToInt()) }
                            .width(240.dp)
                            .height(64.dp)
                            .then(shapeModifier)
                            .background(Color(0x80, 0xFF, 0x00, 0x00))
                            .border(1.dp, Color(0xFFFF5555), if (shaped) RoundedCornerShape(32.dp) else RoundedCornerShape(0.dp))
                            .pointerInput(Unit) {
                                detectDragGestures { change, amount ->
                                    change.consume()
                                    offset += amount
                                }
                            }
                            .padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        listOf(Color(0xFFD32F2F), Color(0xFF1976D2), Color(0xFF388E3C), Color(0xFFFF9800)).forEach { color ->
                            Canvas(Modifier.size(18.dp)) { drawCircle(color, size.minDimension / 2f) }
                        }
                        Spacer(Modifier.weight(1f))
                        JButton("X", { visible = false }, minWidth = 26.dp)
                    }
                }
            }
            HintText("Window#setShape hard-clips the window, leaving jagged edges; without it the translucent rounded panel paints its own shape. Drag the window to compare.")
        }
        OutputBox(if (shaped) "Window shape applied" else "Only the painted shape is translucent")
    }
}

@Composable
fun TranslucentLabelForegroundTip() {
    var opaque by remember { mutableStateOf(false) }
    var alphaBackground by remember { mutableStateOf(true) }
    val look = LocalSwingLookAndFeel.current
    val foreground = Color(1f, 170f / 255f, 170f / 255f, 0.4f)
    val background = if (alphaBackground) Color(0x64, 0x64, 0xC8, 100) else Color(0xFF, 0x64, 0x64, 0xC8)
    ScrollableExample {
        DemoSection("Translucent label foreground over a checker texture") {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(190.dp)
                    .g23Checker(12.dp, Color(0xFFF0F0F0), Color(0xFFE0E0E0))
                    .border(1.dp, look.colors.border),
            ) {
                Column(Modifier.fillMaxSize(), verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        Modifier.fillMaxWidth().weight(1f).background(if (opaque) background else Color.Transparent),
                        contentAlignment = Alignment.Center,
                    ) {
                        JLabel("ABC", fontSize = 64.sp, fontWeight = FontWeight.Bold, color = foreground)
                    }
                    Box(
                        Modifier.fillMaxWidth().weight(1f).background(if (opaque) background else Color.Transparent),
                        contentAlignment = Alignment.Center,
                    ) {
                        JLabel("ABC", fontSize = 64.sp, fontWeight = FontWeight.Bold, color = foreground)
                    }
                }
            }
            DemoRow {
                JCheckBox("setOpaque", opaque, { opaque = it })
                JCheckBox("Background has Alpha", alphaBackground, { alphaBackground = it })
            }
            HintText("A translucent foreground lets the checker show through the glyphs; enabling setOpaque paints the translucent background first, and removing alpha makes it solid.")
        }
    }
}

@Composable
fun TranslucentListTip() {
    val colors = listOf(
        "red" to Color.Red,
        "green" to Color.Green,
        "blue" to Color.Blue,
        "cyan" to Color.Cyan,
        "darkGray" to Color.DarkGray,
        "gray" to Color.Gray,
        "lightGray" to Color.LightGray,
        "magenta" to Color.Magenta,
        "orange" to Color(0xFFFFA500),
        "pink" to Color(0xFFFFC0CB),
        "yellow" to Color.Yellow,
        "black" to Color.Black,
        "white" to Color.White,
    )
    var selected by remember { mutableIntStateOf(0) }
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("Transparent list over a checker texture") {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .g23Checker(6.dp)
                    .border(1.dp, look.colors.border)
                    .padding(8.dp),
            ) {
                Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
                    colors.forEachIndexed { index, (name, color) ->
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .height(24.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(if (index == selected) Color.White.copy(alpha = 0.22f) else Color.Transparent)
                                .clickable { selected = index },
                            contentAlignment = Alignment.CenterStart,
                        ) {
                            Row(Modifier.padding(horizontal = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                                Canvas(Modifier.size(12.dp)) { drawRect(color) }
                                JLabel(name, Modifier.padding(start = 8.dp), color = Color.White, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
            HintText("The list and viewport are non-opaque, so the checker texture shows through; only the selected row paints a translucent white rubber-band highlight.")
        }
        OutputBox("Selected: ${colors[selected].first}")
    }
}

@Composable
fun TranslucentPopupMenuTip() {
    var open by remember { mutableStateOf(false) }
    var last by remember { mutableStateOf("No menu item selected.") }
    val look = LocalSwingLookAndFeel.current
    val menuSurface = Color(0xC8, 0xFA, 0xFA, 0xFA)
    val stripSurface = Color(0xC8, 0xE6, 0xE6, 0xE6)
    ScrollableExample {
        DemoSection("Translucent popup menu") {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(250.dp)
                    .g23Checker(8.dp)
                    .border(1.dp, look.colors.border),
            ) {
                Column(Modifier.fillMaxSize().padding(8.dp)) {
                    JLabel("JTree content sits below the popup.", color = Color(0xFF303030))
                    JTree(
                        remember {
                            JTreeNode(
                                "Root",
                                listOf(JTreeNode("colors"), JTreeNode("sports"), JTreeNode("food")),
                            )
                        },
                        Modifier.fillMaxWidth().height(180.dp).padding(top = 8.dp),
                    )
                }
                JButton("Show popup", { open = !open }, Modifier.align(Alignment.TopEnd).padding(8.dp))
                if (open) {
                    Row(
                        Modifier
                            .align(Alignment.Center)
                            .width(180.dp)
                            .height(180.dp)
                            .zIndex(3f)
                            .border(1.dp, Color.Gray)
                            .clickable(enabled = false) {},
                    ) {
                        Box(Modifier.width(24.dp).fillMaxHeight().background(stripSurface))
                        Column(Modifier.weight(1f).fillMaxHeight().background(menuSurface).padding(vertical = 4.dp)) {
                            listOf("Undo", "Redo", null, "Cut", "Copy", "Paste", "Delete").forEach { item ->
                                if (item == null) {
                                    Box(Modifier.fillMaxWidth().height(1.dp).padding(horizontal = 6.dp).background(Color(0xFFB0B0B0)))
                                } else {
                                    Box(
                                        Modifier.fillMaxWidth().height(24.dp).clickable { last = item; open = false }.padding(horizontal = 8.dp),
                                        contentAlignment = Alignment.CenterStart,
                                    ) {
                                        JLabel(item, fontSize = 11.sp)
                                    }
                                }
                            }
                        }
                    }
                }
            }
            HintText("The popup surface uses an alpha channel and a darker left strip, so the tree remains visible behind it instead of an opaque menu background.")
        }
        OutputBox(last)
    }
}

@Composable
fun TranslucentRoundedSelectionTip() {
    val lines = listOf(
        "Trail: Creating a GUI with JFC/Swing",
        "Lesson: Learning Swing by Example",
        "This lesson explains the concepts you need to",
        " use Swing components in building a user interface.",
        " First we examine the simplest Swing application you can write.",
        " Then we present several progressively complicated examples of creating",
        " user interfaces using components in the javax.swing package.",
        " We cover several Swing components, such as buttons, labels, and text areas.",
        " The handling of events is also discussed,",
    )
    var selectedLine by remember { mutableIntStateOf(2) }
    var wrap by remember { mutableStateOf(true) }
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("Rounded translucent text selection") {
            JCheckBox("setLineWrap / setWrapStyleWord", wrap, { wrap = it })
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(250.dp)
                    .background(Color(0xFFEEEEEE))
                    .border(1.dp, look.colors.border)
                    .padding(8.dp)
                    .verticalScroll(rememberScrollState()),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    lines.forEachIndexed { index, line ->
                        Box(
                            Modifier
                                .fillMaxWidth(if (wrap) 1f else 0.96f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (index == selectedLine) Color(0x55, 0x64, 0xB4, 0xF0) else Color.Transparent)
                                .clickable { selectedLine = index }
                                .padding(horizontal = 5.dp, vertical = 3.dp),
                        ) {
                            BasicText(
                                line,
                                style = TextStyle(
                                    fontSize = 12.sp,
                                    color = Color(0xFF202020),
                                    fontFamily = FontFamily.Monospace,
                                    textAlign = TextAlign.Start,
                                ),
                            )
                        }
                    }
                }
            }
            HintText("Swing installs a custom caret and disables layered highlights so the selection can be rounded; selecting a line here shows the same translucent rounded band.")
        }
        OutputBox("Selected line: ${selectedLine + 1}")
    }
}
