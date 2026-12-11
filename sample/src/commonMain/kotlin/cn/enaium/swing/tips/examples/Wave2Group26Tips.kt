package cn.enaium.swing.tips.examples

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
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
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cn.enaium.swing.components.JButton
import cn.enaium.swing.components.JCheckBox
import cn.enaium.swing.components.JLabel
import cn.enaium.swing.components.JScrollPane
import cn.enaium.swing.components.JSlider
import cn.enaium.swing.components.JTable
import cn.enaium.swing.components.JTableColumn
import cn.enaium.swing.components.JTextField
import cn.enaium.swing.theme.LocalSwingLookAndFeel
import cn.enaium.swing.tips.gallery.DemoRow
import cn.enaium.swing.tips.gallery.DemoSection
import cn.enaium.swing.tips.gallery.HintText
import cn.enaium.swing.tips.gallery.LabeledRow
import cn.enaium.swing.tips.gallery.OutputBox
import cn.enaium.swing.tips.gallery.ScrollableExample
import cn.enaium.swing.tips.gallery.toHexRgb
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.TimeMark
import kotlin.time.TimeSource
import kotlinx.coroutines.launch

// ---------------------------------------------------------------------------
// Shared preview helpers for this group
// ---------------------------------------------------------------------------

private const val G26_PHOTO_W = 240f
private const val G26_PHOTO_H = 170f

/** A small vector "photo" used by the zoom, pan and wipe examples. */
private fun DrawScope.g26DrawPhoto(
    zoom: Float,
    pan: Offset,
    overlay: Boolean = false,
    behind: Color = Color(0xFF263238),
) {
    drawRect(behind)
    val baseW = G26_PHOTO_W
    val baseH = G26_PHOTO_H
    val ox = pan.x + (size.width - baseW * zoom) / 2f
    val oy = pan.y + (size.height - baseH * zoom) / 2f
    fun px(x: Float): Float = ox + x * zoom
    fun py(y: Float): Float = oy + y * zoom

    drawRect(
        color = Color(0xFF90CAF9),
        topLeft = Offset(px(0f), py(0f)),
        size = Size(baseW * zoom, baseH * zoom),
    )
    drawCircle(Color(0xFFFFD54F), 17f * zoom, Offset(px(192f), py(34f)))
    drawRect(
        color = Color(0xFFB3E5FC),
        topLeft = Offset(px(0f), py(0f)),
        size = Size(baseW * zoom, 55f * zoom),
    )
    val farHill = Path().apply {
        moveTo(px(0f), py(118f))
        lineTo(px(58f), py(66f))
        lineTo(px(104f), py(118f))
        lineTo(px(150f), py(72f))
        lineTo(px(240f), py(132f))
        lineTo(px(240f), py(170f))
        lineTo(px(0f), py(170f))
        close()
    }
    drawPath(farHill, Color(0xFF2E7D32))
    val nearHill = Path().apply {
        moveTo(px(0f), py(140f))
        lineTo(px(70f), py(104f))
        lineTo(px(128f), py(146f))
        lineTo(px(186f), py(112f))
        lineTo(px(240f), py(150f))
        lineTo(px(240f), py(170f))
        lineTo(px(0f), py(170f))
        close()
    }
    drawPath(nearHill, Color(0xFF388E3C))
    drawRect(
        color = Color(0xFF4FC3F7),
        topLeft = Offset(px(0f), py(148f)),
        size = Size(baseW * zoom, 22f * zoom),
    )
    drawCircle(Color.White.copy(alpha = 0.75f), 4f * zoom, Offset(px(34f), py(157f)))
    if (overlay) {
        drawRect(
            color = Color(0x88FF0000),
            topLeft = Offset(px(150f), py(48f)),
            size = Size(60f * zoom, 60f * zoom),
        )
    }
    drawRect(
        color = Color.White.copy(alpha = 0.65f),
        topLeft = Offset(px(0f), py(0f)),
        size = Size(baseW * zoom, baseH * zoom),
        style = Stroke(1.2f),
    )
}

/** Recomputes the pan so that [pivot] keeps pointing at the same scene point. */
private fun g26ZoomPan(
    pan: Offset,
    oldZoom: Float,
    newZoom: Float,
    pivot: Offset,
    canvas: Size,
): Offset {
    val ratio = newZoom / oldZoom
    fun axis(panAxis: Float, pivotAxis: Float, base: Float, extent: Float): Float {
        val oldCenter = (extent - base * oldZoom) / 2f
        val newCenter = (extent - base * newZoom) / 2f
        return pivotAxis - newCenter - (pivotAxis - oldCenter - panAxis) * ratio
    }
    return Offset(
        axis(pan.x, pivot.x, G26_PHOTO_W, canvas.width),
        axis(pan.y, pivot.y, G26_PHOTO_H, canvas.height),
    )
}

private fun g26WrapChars(text: String, perLine: Int): String =
    text.chunked(perLine.coerceAtLeast(1)).joinToString("\n")

private fun g26LinearPercent(value: Int): String {
    val percent = if (value <= 0) {
        5f + (value + 100) / 100f * 95f
    } else {
        100f + value / 100f * 700f
    }
    return "${percent.roundToInt()}%"
}

// ---------------------------------------------------------------------------
// Tips
// ---------------------------------------------------------------------------

@Composable
fun WindowShapeTip() {
    val measurer = rememberTextMeasurer()
    var text by remember { mutableStateOf("★") }
    var visible by remember { mutableStateOf(true) }
    var drag by remember { mutableStateOf(Offset.Zero) }
    ScrollableExample {
        DemoSection("Window shaped like text") {
            DemoRow {
                JTextField(text, { text = it }, Modifier.width(160.dp))
                JButton(if (visible) "hide" else "show", { visible = !visible })
                JButton("center", { drag = Offset.Zero })
            }
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .clipToBounds()
                    .background(Color(0xFF263238))
                    .pointerInput(Unit) {
                        detectDragGestures { change, amount ->
                            change.consume()
                            drag += amount
                        }
                    },
            ) {
                Canvas(Modifier.fillMaxSize()) {
                    val shown = text.ifBlank { " " }
                    val layout = measurer.measure(
                        text = shown,
                        style = TextStyle(
                            fontSize = if (shown.length <= 2) 108.sp else 64.sp,
                            fontFamily = FontFamily.Serif,
                            color = Color(0xFF0B2E13),
                            fontWeight = FontWeight.Bold,
                        ),
                        softWrap = false,
                        maxLines = 1,
                        density = this,
                    )
                    if (visible) {
                        val left = (size.width - layout.size.width) / 2f + drag.x
                        val top = (size.height - layout.size.height) / 2f + drag.y
                        drawRoundRect(
                            color = Color(0xFF7CFF8A),
                            topLeft = Offset(left - 14f, top - 8f),
                            size = Size(layout.size.width + 28f, layout.size.height + 16f),
                            cornerRadius = CornerRadius(20f, 20f),
                        )
                        drawText(layout, topLeft = Offset(left, top))
                    }
                }
            }
            HintText("JFrame#setShape uses the glyph outline; the preview sizes an undecorated green window around the typed text and lets you drag it.")
        }
    }
}

@Composable
fun WindowStateListenerTip() {
    val look = LocalSwingLookAndFeel.current
    var state by remember { mutableStateOf("NORMAL") }
    var log by remember {
        mutableStateOf(listOf("Toolkit#isFrameStateSupported(MAXIMIZED_BOTH) = true"))
    }
    fun record(message: String) {
        log = (log + message).takeLast(8)
    }
    fun setState(next: String) {
        state = next
        record("windowStateChanged: $next")
    }
    val frameWidth = when (state) {
        "MAXIMIZED_BOTH" -> 260.dp
        "ICONIFIED" -> 120.dp
        else -> 200.dp
    }
    val frameHeight = when (state) {
        "MAXIMIZED_BOTH" -> 110.dp
        "ICONIFIED" -> 42.dp
        else -> 82.dp
    }
    ScrollableExample {
        DemoSection("WindowStateListener") {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(150.dp)
                    .background(Color(0xFF263238)),
                contentAlignment = Alignment.Center,
            ) {
                Column(
                    Modifier
                        .width(frameWidth)
                        .height(frameHeight)
                        .background(look.colors.panelBackground)
                        .border(1.dp, look.colors.border),
                ) {
                    Box(Modifier.fillMaxWidth().height(20.dp).background(look.colors.accent))
                    JLabel(
                        state,
                        Modifier.padding(6.dp),
                        fontSize = 11.sp,
                        fontWeight = look.metrics.fontWeight,
                        maxLines = 1,
                    )
                }
            }
            DemoRow {
                JButton("NORMAL", { setState("NORMAL") })
                JButton("ICONIFIED", { setState("ICONIFIED") })
                JButton("MAXIMIZED_BOTH", { setState("MAXIMIZED_BOTH") })
            }
            DemoRow {
                JButton("activate", { record("windowActivated") })
                JButton("deactivate", { record("windowDeactivated") })
                JButton("clear log", { log = listOf("log cleared") })
            }
            OutputBox(log.takeLast(4).joinToString("\n"))
            HintText("Each button replays a frame state transition or activation event, mirroring WindowStateListener#windowStateChanged.")
        }
    }
}

@Composable
fun WindowTitleBackgroundTip() {
    val look = LocalSwingLookAndFeel.current
    val keys = listOf(
        "activeCaption", "inactiveCaption", "control",
        "menu", "text", "window", "windowText",
    )
    var palette by remember {
        mutableStateOf(
            listOf(
                Color(0xFF1565C0),
                Color(0xFF90A4AE),
                Color(0xFFD6D6D6),
                Color(0xFFF5F5F5),
                Color(0xFFFFFFFF),
                Color(0xFFEEEEEE),
                Color(0xFF212121),
            ),
        )
    }
    var selected by remember { mutableIntStateOf(0) }
    val swatches = listOf(
        Color(0xFF1565C0), Color(0xFF2E7D32), Color(0xFFC62828), Color(0xFF6A1B9A),
        Color(0xFFEF6C00), Color(0xFF00838F), Color(0xFF90A4AE), Color(0xFFF5F5F5),
        Color(0xFF212121),
    )
    val titleBar = palette[0]
    val titleText = if ((0.299f * titleBar.red + 0.587f * titleBar.green + 0.114f * titleBar.blue) > 0.6f) {
        Color(0xFF212121)
    } else {
        Color.White
    }
    ScrollableExample {
        DemoSection("Window title background") {
            Column(Modifier.fillMaxWidth()) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .height(30.dp)
                        .background(titleBar)
                        .padding(horizontal = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    JLabel("Demo frame", Modifier.weight(1f), color = titleText, fontSize = 12.sp)
                    listOf("−", "□", "×").forEach { glyph ->
                        Box(Modifier.size(16.dp), contentAlignment = Alignment.Center) {
                            JLabel(glyph, fontSize = 11.sp, color = titleText, fontWeight = null)
                        }
                    }
                }
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(74.dp)
                        .background(palette[2])
                        .padding(10.dp),
                ) {
                    JLabel("UIManager.put(key, ColorUIResource)", color = palette[6], fontSize = 11.sp)
                }
            }
            keys.forEachIndexed { index, key ->
                val rowColor = palette[index]
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { selected = index }
                        .background(if (selected == index) look.colors.accent.copy(alpha = 0.15f) else Color.Transparent)
                        .padding(vertical = 3.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        Modifier
                            .size(18.dp)
                            .background(rowColor)
                            .border(1.dp, look.colors.border),
                    )
                    JLabel(key, Modifier.weight(1f), fontSize = 11.sp, maxLines = 1)
                    JLabel(rowColor.toHexRgb(), fontSize = 10.sp, fontWeight = null)
                }
            }
            HintText("Pick a UI key, then choose a colour: the active title bar redraws with the new activeCaption value.")
        }
        DemoSection("Palette for ${keys[selected]}") {
            DemoRow {
                swatches.forEach { color ->
                    Box(
                        Modifier
                            .size(24.dp)
                            .background(color)
                            .border(
                                if (palette[selected] == color) 2.dp else 1.dp,
                                if (palette[selected] == color) look.colors.accent else look.colors.border,
                            )
                            .clickable {
                                palette = palette.toMutableList().also { it[selected] = color }
                            },
                    )
                }
            }
            OutputBox("${keys[selected]} = ${palette[selected].toHexRgb()}")
        }
    }
}

@Composable
fun WipeTip() {
    val progress = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    LaunchedEffect(Unit) {
        progress.animateTo(1f, tween(durationMillis = 1500, easing = LinearEasing))
    }
    fun wipeTo(target: Float) {
        scope.launch {
            progress.animateTo(target, tween(durationMillis = 1500, easing = LinearEasing))
        }
    }
    ScrollableExample {
        DemoSection("Wipe transition") {
            Canvas(
                Modifier
                    .fillMaxWidth()
                    .height(190.dp)
                    .clipToBounds()
                    .border(1.dp, LocalSwingLookAndFeel.current.colors.border),
            ) {
                drawRect(Color.Black)
                val edge = size.width * progress.value
                clipRect(left = 0f, top = 0f, right = edge, bottom = size.height) {
                    drawRect(
                        Brush.verticalGradient(
                            listOf(Color(0xFF4FC3F7), Color(0xFFFFF9C4)),
                        ),
                    )
                    drawCircle(Color(0xFFFFB300), 30f, Offset(size.width * 0.72f, size.height * 0.3f))
                    val hills = Path().apply {
                        moveTo(0f, size.height * 0.78f)
                        lineTo(size.width * 0.24f, size.height * 0.45f)
                        lineTo(size.width * 0.44f, size.height * 0.76f)
                        lineTo(size.width * 0.62f, size.height * 0.5f)
                        lineTo(size.width, size.height * 0.8f)
                        lineTo(size.width, size.height)
                        lineTo(0f, size.height)
                        close()
                    }
                    drawPath(hills, Color(0xFF2E7D32))
                }
                drawLine(
                    color = Color.White.copy(alpha = 0.75f),
                    start = Offset(edge, 0f),
                    end = Offset(edge, size.height),
                    strokeWidth = 2f,
                )
            }
            DemoRow {
                JButton("Wipe In", { wipeTo(1f) })
                JButton("Wipe Out", { wipeTo(0f) })
                JLabel("revealed ${(progress.value * 100).roundToInt()}%")
            }
            HintText("The timer-driven wipe reveals the picture by clipping it to a growing rectangle, exactly like WipePanel#paintComponent.")
        }
    }
}

@Composable
fun WrapLabelTextGlyphVectorTip() {
    val look = LocalSwingLookAndFeel.current
    val text = "あいうえお かきくけこ さしすせそ たちつてと なにぬねの はひふへほ まみむめも"
    var width by remember { mutableIntStateOf(230) }
    val perLine = (width / 8).coerceAtLeast(4)
    val style = TextStyle(
        color = look.colors.foreground,
        fontSize = 12.sp,
        fontFamily = look.metrics.fontFamily,
    )
    ScrollableExample {
        DemoSection("GlyphVector line wrap") {
            LabeledRow("Wrap width:") {
                JSlider(width, { width = it }, Modifier.fillMaxWidth(), min = 150, max = 300)
                JLabel("${width}dp")
            }
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .border(3.dp, Color(0xFFF9A825))
                        .padding(6.dp),
                ) {
                    JLabel("JLabel", fontSize = 10.sp, fontWeight = look.metrics.fontWeight)
                    Box(Modifier.width(width.dp)) {
                        BasicText(
                            text = text,
                            style = style,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Clip,
                        )
                    }
                }
                Column(
                    Modifier
                        .fillMaxWidth()
                        .border(3.dp, Color(0xFF2E7D32))
                        .padding(6.dp),
                ) {
                    JLabel("GlyphVector", fontSize = 10.sp, fontWeight = look.metrics.fontWeight)
                    Box(Modifier.width(width.dp)) {
                        BasicText(
                            text = g26WrapChars(text, perLine),
                            style = style,
                            maxLines = 5,
                            softWrap = false,
                        )
                    }
                }
                Column(
                    Modifier
                        .fillMaxWidth()
                        .border(3.dp, Color(0xFF00838F))
                        .padding(6.dp),
                ) {
                    JLabel("JTextArea", fontSize = 10.sp, fontWeight = look.metrics.fontWeight)
                    Box(Modifier.width(width.dp)) {
                        BasicText(
                            text = text,
                            style = style,
                            maxLines = 5,
                            softWrap = true,
                            overflow = TextOverflow.Clip,
                        )
                    }
                }
            }
            HintText("GlyphVector wrapping repositions every glyph at the wrap width; JTextArea wraps whole words and JLabel simply clips.")
        }
    }
}

@Composable
fun WrapTextTableCellRendererTip() {
    val look = LocalSwingLookAndFeel.current
    val longDefault = "Default Default Default Default"
    val longGlyph = "GlyphVector GlyphVector GlyphVector"
    val longArea = "JTextArea JTextArea JTextArea JTextArea"
    val stars = "***************************************"
    val rows = listOf(
        listOf(longDefault, longGlyph, longArea),
        listOf(longDefault, longGlyph, longArea),
        listOf(stars, stars, stars),
    )
    var selected by remember { mutableStateOf<Int?>(null) }
    var wrap by remember { mutableStateOf(true) }
    var perLine by remember { mutableIntStateOf(14) }
    val headers = listOf("Default", "GlyphVector", "JTextArea")
    ScrollableExample {
        DemoSection("Wrapped table cells") {
            JScrollPane(Modifier.fillMaxWidth().height(150.dp), border = null) {
                JTable(
                    columns = listOf(
                        JTableColumn("Default", width = 170.dp),
                        JTableColumn("GlyphVector", width = 170.dp),
                        JTableColumn("JTextArea", width = 170.dp),
                    ),
                    rows = rows,
                    selectedRow = selected,
                    onSelectedRowChange = { selected = it },
                )
            }
            DemoRow {
                JCheckBox("wrap renderer preview", wrap, { wrap = it })
                JLabel("${perLine} chars/line", fontSize = 11.sp)
            }
            LabeledRow("Glyph width:") {
                JSlider(perLine, { perLine = it }, Modifier.fillMaxWidth(), min = 8, max = 26)
            }
            Row(
                Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
            ) {
                headers.forEachIndexed { column, header ->
                    Column(
                        Modifier
                            .width(190.dp)
                            .background(look.colors.panelBackground)
                            .border(1.dp, look.colors.border),
                    ) {
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .height(24.dp)
                                .background(look.colors.panelBackground)
                                .border(1.dp, look.colors.border)
                                .padding(horizontal = 5.dp),
                            contentAlignment = Alignment.CenterStart,
                        ) {
                            JLabel(header, fontSize = 10.sp, fontWeight = look.metrics.fontWeight)
                        }
                        rows.forEach { row ->
                            val cell = row[column]
                            val shown = if (column == 1 && wrap) g26WrapChars(cell, perLine) else cell
                            val cellWrap = wrap && column != 0
                            Box(
                                Modifier
                                    .fillMaxWidth()
                                    .height(if (wrap) 56.dp else 22.dp)
                                    .border(1.dp, look.colors.border)
                                    .padding(horizontal = 5.dp, vertical = 3.dp),
                            ) {
                                BasicText(
                                    text = shown,
                                    style = TextStyle(
                                        color = look.colors.foreground,
                                        fontSize = 10.sp,
                                        fontFamily = look.metrics.fontFamily,
                                    ),
                                    maxLines = if (cellWrap) 4 else 1,
                                    softWrap = cellWrap,
                                    overflow = if (cellWrap) TextOverflow.Clip else TextOverflow.Ellipsis,
                                )
                            }
                        }
                    }
                }
            }
            HintText("The GlyphVector renderer breaks inside words, the JTextArea renderer wraps at spaces, and the default renderer clips to one line.")
        }
        OutputBox(if (selected == null) "No row selected" else "Row ${selected!! + 1} selected")
    }
}

@Composable
fun XORModeTip() {
    val look = LocalSwingLookAndFeel.current
    var start by remember { mutableStateOf<Offset?>(null) }
    var end by remember { mutableStateOf<Offset?>(null) }
    var xorFill by remember { mutableStateOf(true) }
    ScrollableExample {
        DemoSection("Rubber band with XOR mode") {
            Canvas(
                Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clipToBounds()
                    .border(1.dp, look.colors.border)
                    .pointerInput(Unit) {
                        detectDragGestures(
                            onDragStart = { position ->
                                start = position
                                end = position
                            },
                            onDrag = { change, _ ->
                                change.consume()
                                end = change.position
                            },
                        )
                    },
            ) {
                drawRect(
                    Brush.linearGradient(
                        listOf(Color(0xFF8E24AA), Color(0xFF1565C0), Color(0xFF00838F)),
                    ),
                )
                val colors = listOf(
                    Color(0xFFE53935), Color(0xFF43A047), Color(0xFF1E88E5),
                    Color(0xFFD81B60), Color(0xFF00ACC1), Color(0xFFFB8C00),
                )
                colors.forEachIndexed { index, color ->
                    drawCircle(
                        color = color,
                        radius = 18f,
                        center = Offset(36f + index * 54f, 40f),
                    )
                }
                val s = start
                val e = end
                if (s != null && e != null) {
                    val left = minOf(s.x, e.x)
                    val top = minOf(s.y, e.y)
                    val bandSize = Size(abs(e.x - s.x), abs(e.y - s.y))
                    if (xorFill) {
                        drawRect(
                            color = Color.White,
                            topLeft = Offset(left, top),
                            size = bandSize,
                            blendMode = BlendMode.Difference,
                        )
                    }
                    drawRect(
                        color = Color.White,
                        topLeft = Offset(left, top),
                        size = bandSize,
                        style = Stroke(2f),
                    )
                }
            }
            DemoRow {
                JCheckBox("Graphics2D.setXORMode", xorFill, { xorFill = it })
                JButton("Clear", {
                    start = null
                    end = null
                })
                JLabel(if (start == null) "drag to draw" else "rubber band active")
            }
            HintText("Dragging paints a rectangle with BlendMode.Difference, the Compose counterpart of an XOR rubber band that inverts the pixels underneath.")
        }
        OutputBox(
            if (start == null || end == null) "No band" else
                "Band ${abs(end!!.x - start!!.x).roundToInt()} x ${abs(end!!.y - start!!.y).roundToInt()} px",
        )
    }
}

private data class G26Archive(val name: String, val files: Set<String>)

@Composable
fun ZipFileTip() {
    var directory by remember { mutableStateOf("work/docs") }
    var newFile by remember { mutableStateOf("chapter1.txt") }
    var directories by remember {
        mutableStateOf(mapOf("work/docs" to setOf("readme.txt", "image.png", "docs/index.md")))
    }
    var archive by remember { mutableStateOf<G26Archive?>(null) }
    var target by remember { mutableStateOf("work/unzipped") }
    var overwrite by remember { mutableStateOf(true) }
    var log by remember { mutableStateOf(listOf("Ready.")) }
    fun record(message: String) {
        log = (log + message).takeLast(5)
    }
    val sourcePath = directory.trim().trimEnd('/')
    val targetPath = target.trim().trimEnd('/')
    val source = directories[sourcePath].orEmpty()
    ScrollableExample {
        DemoSection("Zip a directory") {
            DemoRow {
                JTextField(directory, { directory = it }, Modifier.weight(1f))
                JButton("select directory", {
                    directory = if (directory == "work/docs") "work/assets" else "work/docs"
                })
            }
            DemoRow {
                JTextField(newFile, { newFile = it }, Modifier.weight(1f))
                JButton("add file", {
                    val name = newFile.trim()
                    directories = directories + (sourcePath to (source + name))
                    record("created $sourcePath/$name")
                }, enabled = sourcePath.isNotEmpty() && newFile.isNotBlank() && newFile.trim() !in source)
                JButton("zip", {
                    val name = sourcePath.substringAfterLast('/') + ".zip"
                    archive = G26Archive(name, source)
                    record("zip: $sourcePath -> $name (${source.size} entries)")
                }, enabled = sourcePath.isNotEmpty())
            }
            OutputBox("source: " + source.joinToString(", "))
        }
        DemoSection("Unzip an archive") {
            DemoRow {
                JTextField(target, { target = it }, Modifier.weight(1f))
                JButton("unzip", {
                    val snapshot = archive ?: return@JButton
                    val existing = directories[targetPath].orEmpty()
                    val skipped = if (overwrite) 0 else snapshot.files.count { it in existing }
                    directories = directories + (targetPath to (existing + snapshot.files))
                    record("unzip: ${snapshot.name} -> $targetPath (${snapshot.files.size - skipped} extracted, $skipped skipped)")
                }, enabled = archive != null && targetPath.isNotEmpty())
            }
            JCheckBox("overwrite existing files", overwrite, { overwrite = it })
            OutputBox("archive: " + (archive?.let { "${it.name} (${it.files.size} entries)" } ?: "(none)") +
                "\ntarget: " + directories[targetPath].orEmpty().joinToString(", "))
            HintText("Extract the saved archive into the target directory. Turn off overwrite to skip filenames already present there.")
        }
        OutputBox(log.takeLast(4).joinToString("\n"))
    }
}

@Composable
fun ZoomTip() {
    val look = LocalSwingLookAndFeel.current
    var scale by remember { mutableFloatStateOf(1f) }
    fun changeBy(delta: Float) {
        scale = (scale + delta).coerceIn(0.2f, 4f)
    }
    ScrollableExample {
        DemoSection("Zoom an icon") {
            Canvas(
                Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .clipToBounds()
                    .border(1.dp, look.colors.border)
                    .pointerInput(Unit) {
                        awaitPointerEventScope {
                            while (true) {
                                val event = awaitPointerEvent()
                                if (event.type == PointerEventType.Scroll) {
                                    val wheel = event.changes.firstOrNull()?.scrollDelta?.y ?: 0f
                                    if (wheel != 0f) {
                                        scale = (scale * if (wheel > 0f) 0.9f else 1.1f).coerceIn(0.2f, 4f)
                                    }
                                    event.changes.forEach { it.consume() }
                                }
                            }
                        }
                    },
            ) {
                g26DrawPhoto(zoom = scale, pan = Offset.Zero)
            }
            DemoRow {
                JButton("Zoom In", { changeBy(0.2f) })
                JButton("Zoom Out", { changeBy(-0.2f) })
                JButton("Original size", { scale = 1f })
                JLabel("${(scale * 100).roundToInt()}%")
            }
            HintText("Buttons and the mouse wheel scale the painted icon; Graphics2D#scale is replaced by multiplying the drawing coordinates.")
        }
        OutputBox("Scale ${(scale * 100).roundToInt()}%")
    }
}

@Composable
fun ZoomAndPanPanelTip() {
    val look = LocalSwingLookAndFeel.current
    var zoom by remember { mutableFloatStateOf(1f) }
    var pan by remember { mutableStateOf(Offset.Zero) }
    fun zoomBy(factor: Float) {
        val next = (zoom * factor).coerceIn(0.25f, 4f)
        if (next == zoom) return
        pan = pan * (next / zoom)
        zoom = next
    }
    ScrollableExample {
        DemoSection("Zoom and pan panel") {
            Canvas(
                Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .clipToBounds()
                    .border(1.dp, look.colors.border)
                    .pointerInput(Unit) {
                        detectDragGestures { change, amount ->
                            change.consume()
                            pan += amount
                        }
                    }
                    .pointerInput(Unit) {
                        awaitPointerEventScope {
                            while (true) {
                                val event = awaitPointerEvent()
                                if (event.type == PointerEventType.Scroll) {
                                    val wheel = event.changes.firstOrNull()?.scrollDelta?.y ?: 0f
                                    if (wheel != 0f) {
                                        val next = (zoom * if (wheel > 0f) 0.9f else 1.1f).coerceIn(0.25f, 4f)
                                        if (next != zoom) {
                                            pan = pan * (next / zoom)
                                            zoom = next
                                        }
                                    }
                                    event.changes.forEach { it.consume() }
                                }
                            }
                        }
                    },
            ) {
                g26DrawPhoto(zoom = zoom, pan = pan, overlay = true)
            }
            DemoRow {
                JButton("Zoom In", { zoomBy(1.2f) })
                JButton("Zoom Out", { zoomBy(1f / 1.2f) })
                JButton("Reset", {
                    zoom = 1f
                    pan = Offset.Zero
                })
                JLabel("${(zoom * 100).roundToInt()}%")
            }
            HintText("Drag to pan and wheel to zoom; the translucent red rectangle lives in image coordinates, so it scales with the photo.")
        }
        OutputBox("zoom ${(zoom * 100).roundToInt()}% / pan (${pan.x.roundToInt()}, ${pan.y.roundToInt()})")
    }
}

@Composable
private fun G26ZoomSlider(
    value: Int,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    snapToCenter: Boolean = false,
    initial: Int = 0,
    min: Int = -100,
    max: Int = 100,
) {
    val look = LocalSwingLookAndFeel.current
    val measurer = rememberTextMeasurer()
    var widthPx by remember { mutableIntStateOf(1) }
    var lastTap by remember { mutableStateOf<TimeMark?>(null) }
    val fraction = if (max == min) 0f else (value - min).toFloat() / (max - min)

    fun snapped(candidate: Int): Int {
        if (!snapToCenter) return candidate
        val spacing = 20
        return if (abs(candidate - initial) < spacing / 2) initial else candidate
    }

    Box(
        modifier
            .fillMaxWidth()
            .height(64.dp)
            .onSizeChanged { widthPx = it.width }
            .pointerInput(snapToCenter, initial) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    down.consume()
                    val inset = 14.dp.toPx()
                    val trackWidth = (widthPx.toFloat() - inset * 2f).coerceAtLeast(1f)
                    fun valueAt(x: Float): Int {
                        val f = ((x - inset) / trackWidth).coerceIn(0f, 1f)
                        return (min + f * (max - min)).roundToInt()
                    }
                    var dragging = false
                    var lastX = down.position.x
                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull() ?: break
                        lastX = change.position.x
                        if (change.pressed) {
                            if (abs(lastX - down.position.x) > 4.dp.toPx()) dragging = true
                            if (dragging) {
                                onValueChange(snapped(valueAt(lastX)).coerceIn(min, max))
                                change.consume()
                            }
                        } else {
                            if (!dragging) {
                                val now = TimeSource.Monotonic.markNow()
                                val previous = lastTap
                                if (previous != null && previous.elapsedNow() < 350.milliseconds) {
                                    onValueChange(initial)
                                    lastTap = null
                                } else {
                                    lastTap = now
                                    onValueChange(snapped(valueAt(lastX)).coerceIn(min, max))
                                }
                            }
                            change.consume()
                            break
                        }
                    }
                }
            },
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val inset = 14.dp.toPx()
            val trackWidth = (size.width - inset * 2f).coerceAtLeast(1f)
            val y = 22.dp.toPx()
            drawRoundRect(
                color = look.colors.fieldBorder,
                topLeft = Offset(inset, y - 3f),
                size = Size(trackWidth, 6f),
                cornerRadius = CornerRadius(3f, 3f),
            )
            for (tick in min..max step 20) {
                val f = (tick - min).toFloat() / (max - min)
                val x = inset + trackWidth * f
                drawLine(
                    color = look.colors.disabledForeground.copy(alpha = 0.6f),
                    start = Offset(x, y + 6f),
                    end = Offset(x, y + 10f),
                    strokeWidth = 1f,
                )
                val label = when (tick) {
                    min -> "5%"
                    initial -> "100%"
                    max -> "800%"
                    else -> ""
                }
                if (label.isNotEmpty()) {
                    val layout = measurer.measure(
                        text = label,
                        style = TextStyle(
                            fontSize = 9.sp,
                            color = look.colors.disabledForeground,
                            fontFamily = look.metrics.fontFamily,
                        ),
                        softWrap = false,
                        maxLines = 1,
                        density = this,
                    )
                    drawText(
                        layout,
                        topLeft = Offset(
                            (x - layout.size.width / 2f).coerceIn(0f, (size.width - layout.size.width).coerceAtLeast(0f)),
                            42.dp.toPx(),
                        ),
                    )
                }
            }
            val thumbX = inset + trackWidth * fraction
            drawCircle(
                color = look.colors.accent,
                radius = 8.dp.toPx(),
                center = Offset(thumbX, y),
            )
            drawCircle(
                color = look.colors.panelBackground,
                radius = 3.dp.toPx(),
                center = Offset(thumbX, y),
            )
        }
    }
}

@Composable
fun ZoomLevelsSliderTip() {
    var plain by remember { mutableIntStateOf(0) }
    var snapping by remember { mutableIntStateOf(0) }
    var snapEnabled by remember { mutableStateOf(true) }
    val ticks = mapOf(-100 to "5%", 0 to "100%", 100 to "800%")
    ScrollableExample {
        DemoSection("Default slider") {
            JSlider(
                plain,
                { plain = it },
                Modifier.fillMaxWidth(),
                min = -100,
                max = 100,
                paintTicks = true,
                paintLabels = true,
                majorTickSpacing = 20,
                labelTable = ticks,
            )
            JLabel("Value $plain (${g26LinearPercent(plain)})")
        }
        DemoSection("ZoomLevelsSlider") {
            G26ZoomSlider(
                value = snapping,
                onValueChange = { snapping = it },
                snapToCenter = snapEnabled,
                initial = 0,
            )
            DemoRow {
                JCheckBox("snap to 100%", snapEnabled, { snapEnabled = it })
                JLabel("Value $snapping (${g26LinearPercent(snapping)})")
            }
            HintText("Drag near 0 to snap back to 100% and double-click the track to reset; the lower slider only jumps to the clicked value.")
        }
        OutputBox(
            "default=$plain (${g26LinearPercent(plain)})  snapping=$snapping (${g26LinearPercent(snapping)})",
        )
    }
}

@Composable
fun ZoomingAndPanningTip() {
    val look = LocalSwingLookAndFeel.current
    var zoom by remember { mutableFloatStateOf(1f) }
    var pan by remember { mutableStateOf(Offset.Zero) }
    var atCursor by remember { mutableStateOf(true) }
    ScrollableExample {
        DemoSection("Zooming and panning") {
            Canvas(
                Modifier
                    .fillMaxWidth()
                    .height(230.dp)
                    .clipToBounds()
                    .border(1.dp, look.colors.border)
                    .pointerInput(Unit) {
                        detectDragGestures { change, amount ->
                            change.consume()
                            pan += amount
                        }
                    }
                    .pointerInput(atCursor) {
                        awaitPointerEventScope {
                            while (true) {
                                val event = awaitPointerEvent()
                                if (event.type == PointerEventType.Scroll) {
                                    val change = event.changes.firstOrNull()
                                    val wheel = change?.scrollDelta?.y ?: 0f
                                    if (wheel != 0f && change != null) {
                                        val next = (zoom * if (wheel > 0f) 0.9f else 1.1f).coerceIn(0.2f, 5f)
                                        if (next != zoom) {
                                            val canvas = Size(size.width.toFloat(), size.height.toFloat())
                                            val pivot = if (atCursor) change.position else Offset(canvas.width / 2f, canvas.height / 2f)
                                            pan = g26ZoomPan(pan, zoom, next, pivot, canvas)
                                            zoom = next
                                        }
                                    }
                                    event.changes.forEach { it.consume() }
                                }
                            }
                        }
                    },
            ) {
                g26DrawPhoto(zoom = zoom, pan = pan)
            }
            DemoRow {
                JCheckBox("zoom at cursor", atCursor, { atCursor = it })
                JButton("Reset", {
                    zoom = 1f
                    pan = Offset.Zero
                })
                JLabel("${(zoom * 100).roundToInt()}%")
            }
            HintText("Wheel events scale about the cursor when enabled (Ctrl in Swing) and about the centre otherwise; dragging translates the scene.")
        }
        OutputBox("zoom ${(zoom * 100).roundToInt()}% / pan (${pan.x.roundToInt()}, ${pan.y.roundToInt()})")
    }
}
