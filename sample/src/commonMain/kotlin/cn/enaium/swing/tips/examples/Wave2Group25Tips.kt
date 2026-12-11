package cn.enaium.swing.tips.examples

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cn.enaium.swing.SwingBorder
import cn.enaium.swing.SwingOrientation
import cn.enaium.swing.SwingScrollBarPolicy
import cn.enaium.swing.components.JButton
import cn.enaium.swing.components.JCheckBox
import cn.enaium.swing.components.JComboBox
import cn.enaium.swing.components.JDesktopPane
import cn.enaium.swing.components.JInternalFrame
import cn.enaium.swing.components.JLabel
import cn.enaium.swing.components.JMenuBar
import cn.enaium.swing.components.JMenuItemModel
import cn.enaium.swing.components.JMenuModel
import cn.enaium.swing.components.JOptionPane
import cn.enaium.swing.components.JOptionPaneMessageType
import cn.enaium.swing.components.JOptionPaneOptionType
import cn.enaium.swing.components.JPanel
import cn.enaium.swing.components.JPopupMenu
import cn.enaium.swing.components.JProgressBar
import cn.enaium.swing.components.JRadioButton
import cn.enaium.swing.components.JScrollPane
import cn.enaium.swing.components.JSlider
import cn.enaium.swing.components.JSpinner
import cn.enaium.swing.components.JSplitPane
import cn.enaium.swing.components.JTable
import cn.enaium.swing.components.JTableColumn
import cn.enaium.swing.components.JTextArea
import cn.enaium.swing.components.JTextField
import cn.enaium.swing.components.JToggleButton
import cn.enaium.swing.components.JToolBar
import cn.enaium.swing.components.JTree
import cn.enaium.swing.components.JTreeNode
import cn.enaium.swing.theme.LocalSwingLookAndFeel
import cn.enaium.swing.tips.gallery.DemoRow
import cn.enaium.swing.tips.gallery.DemoSection
import cn.enaium.swing.tips.gallery.HintText
import cn.enaium.swing.tips.gallery.LabeledRow
import cn.enaium.swing.tips.gallery.OutputBox
import cn.enaium.swing.tips.gallery.ScrollableExample
import kotlin.math.PI
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.time.Clock
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.TimeZone
import kotlinx.datetime.minus
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime

// ---------------------------------------------------------------------------
// Shared private helpers for this batch.
// ---------------------------------------------------------------------------

@Composable
private fun G25VerticalHeaderCell(
    text: String,
    width: Dp,
    height: Dp,
    onClick: () -> Unit,
) {
    val look = LocalSwingLookAndFeel.current
    Box(
        modifier = Modifier
            .width(width)
            .height(height)
            .background(look.colors.tableHeaderBackground)
            .border(1.dp, look.colors.tableHeaderBorder)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .width(height)
                .height(width)
                .graphicsLayer { rotationZ = -90f },
            contentAlignment = Alignment.Center,
        ) {
            JLabel(
                text,
                fontSize = 11.sp,
                color = look.colors.tableHeaderForeground,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}

@Composable
private fun G25FrameCard(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val look = LocalSwingLookAndFeel.current
    Column(
        modifier
            .border(1.dp, look.colors.windowBorder)
            .background(look.colors.panelBackground),
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(24.dp)
                .background(look.colors.titleBarBackground)
                .padding(horizontal = 6.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            JLabel(title, color = look.colors.titleBarForeground, fontSize = 11.sp)
        }
        Box(Modifier.padding(8.dp)) { content() }
    }
}

@Composable
private fun G25CheckedCombo(
    items: List<String>,
    selected: Set<Int>,
    onToggle: (Int) -> Unit,
    modifier: Modifier = Modifier,
    keepOpen: Boolean = true,
) {
    val look = LocalSwingLookAndFeel.current
    var open by remember { mutableStateOf(false) }
    Column(modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(28.dp)
                .background(look.colors.fieldBackground)
                .border(1.dp, look.colors.fieldBorder)
                .clickable { open = !open }
                .padding(horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
        ) {
            JLabel(
                if (selected.isEmpty()) "(none)" else selected.sorted().joinToString(", ") { items[it] },
                Modifier.weight(1f),
                fontSize = 11.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            JLabel(if (open) "▲" else "▼", fontSize = 9.sp)
        }
        if (open) {
            Box(
                Modifier
                    .fillMaxWidth()
                    .background(look.colors.popupBackground)
                    .border(1.dp, look.colors.popupBorder)
                    .padding(4.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    items.forEachIndexed { index, item ->
                        JCheckBox(item, index in selected, { onToggle(index); if (!keepOpen) open = false })
                    }
                }
            }
        }
    }
}

@Composable
private fun G25CheckGlyph(
    state: Int,
    override: Boolean,
    onClick: (() -> Unit)? = null,
) {
    val look = LocalSwingLookAndFeel.current
    val accent = look.colors.accent
    val clickModifier = onClick?.let { callback ->
        Modifier.clickable { callback() }
    } ?: Modifier
    val modifier = Modifier.size(14.dp).then(clickModifier)
    Canvas(modifier) {
        val stroke = 1.dp.toPx()
        if (override) {
            drawCircle(
                color = if (state > 0) accent else look.colors.fieldBorder,
                style = Stroke(width = 1.4.dp.toPx()),
            )
            if (state == 1) drawCircle(accent, radius = size.minDimension * 0.24f)
            if (state == 2) drawLine(
                accent,
                Offset(size.width * 0.26f, size.height / 2f),
                Offset(size.width * 0.74f, size.height / 2f),
                strokeWidth = 1.4.dp.toPx(),
            )
        } else {
            drawRect(look.colors.fieldBackground, size = size)
            drawRect(look.colors.fieldBorder, style = Stroke(width = stroke))
            if (state == 1) {
                drawLine(
                    accent,
                    Offset(size.width * 0.22f, size.height * 0.52f),
                    Offset(size.width * 0.42f, size.height * 0.72f),
                    strokeWidth = 1.6.dp.toPx(),
                    cap = StrokeCap.Round,
                )
                drawLine(
                    accent,
                    Offset(size.width * 0.42f, size.height * 0.72f),
                    Offset(size.width * 0.8f, size.height * 0.26f),
                    strokeWidth = 1.6.dp.toPx(),
                    cap = StrokeCap.Round,
                )
            }
            if (state == 2) drawLine(
                accent,
                Offset(size.width * 0.24f, size.height / 2f),
                Offset(size.width * 0.76f, size.height / 2f),
                strokeWidth = 1.6.dp.toPx(),
            )
        }
    }
}

@Composable
private fun G25WavyLine(
    vertical: Boolean,
    amplitude: Float,
    modifier: Modifier = Modifier,
) {
    val color = LocalSwingLookAndFeel.current.colors.border
    Canvas(modifier) {
        val path = Path()
        if (vertical) {
            var y = 0f
            var first = true
            while (y <= size.height) {
                val x = size.width / 2f + sin(y / 5f) * amplitude
                if (first) {
                    path.moveTo(x, y)
                    first = false
                } else {
                    path.lineTo(x, y)
                }
                y += 1f
            }
        } else {
            var x = 0f
            var first = true
            while (x <= size.width) {
                val y = size.height / 2f + sin(x / 5f) * amplitude
                if (first) {
                    path.moveTo(x, y)
                    first = false
                } else {
                    path.lineTo(x, y)
                }
                x += 1f
            }
        }
        drawPath(path, color, style = Stroke(width = 1.2.dp.toPx(), cap = StrokeCap.Round))
    }
}

@Composable
private fun G25ListenerSlider(
    value: Int,
    onValueChange: (Int) -> Unit,
    interactive: Boolean,
    modifier: Modifier = Modifier,
) {
    val look = LocalSwingLookAndFeel.current
    val dragModifier = if (interactive) {
        Modifier
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    onValueChange((offset.x / size.width * 100f).roundToInt().coerceIn(0, 100))
                }
            }
            .pointerInput(Unit) {
                detectDragGestures { change, _ ->
                    onValueChange((change.position.x / size.width * 100f).roundToInt().coerceIn(0, 100))
                }
            }
    } else {
        Modifier
    }
    Canvas(modifier.fillMaxWidth().height(30.dp).then(dragModifier)) {
        val centerY = size.height / 2f
        val trackHeight = 5.dp.toPx()
        drawRect(
            look.colors.sliderTrack,
            topLeft = Offset(0f, centerY - trackHeight / 2f),
            size = Size(size.width, trackHeight),
        )
        val x = size.width * (value / 100f)
        drawRect(
            if (interactive) look.colors.sliderThumb else look.colors.controlShadow,
            topLeft = Offset(0f, centerY - trackHeight / 2f),
            size = Size(x, trackHeight),
        )
        drawCircle(
            color = if (interactive) look.colors.sliderThumb else look.colors.disabledForeground,
            radius = 7.dp.toPx(),
            center = Offset(x, centerY),
        )
        drawCircle(
            color = look.colors.sliderThumbBorder,
            radius = 7.dp.toPx(),
            center = Offset(x, centerY),
            style = Stroke(width = 1.dp.toPx()),
        )
    }
}

private fun g25DialValue(x: Float, y: Float, width: Int, height: Int): Int? {
    val dx = x - width / 2f
    val dy = y - height / 2f
    var deg = (atan2(dx.toDouble(), -dy.toDouble()) * 180.0 / PI).toFloat()
    if (deg < 0f) deg += 360f
    if (deg <= 135f) deg += 360f
    if (deg < 225f || deg > 495f) return null
    return ((deg - 225f) / 27f).roundToInt().coerceIn(0, 10)
}

@Composable
private fun G25VolumeDial(value: Int, onValueChange: (Int) -> Unit) {
    val look = LocalSwingLookAndFeel.current
    val measurer = rememberTextMeasurer()
    Canvas(
        Modifier
            .fillMaxWidth()
            .height(230.dp)
            .pointerInput(Unit) {
                detectDragGestures { change, _ ->
                    g25DialValue(change.position.x, change.position.y, size.width, size.height)
                        ?.let(onValueChange)
                }
            }
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    g25DialValue(offset.x, offset.y, size.width, size.height)?.let(onValueChange)
                }
            },
    ) {
        val center = Offset(size.width / 2f, size.height / 2f)
        val radius = minOf(size.width, size.height) / 2f - 34.dp.toPx()
        drawCircle(look.colors.sliderTrack, radius = radius, center = center)
        drawCircle(look.colors.panelBackground, radius = radius * 0.72f, center = center)
        for (i in 0..10) {
            val deg = 225f + i * 27f
            val rad = deg * PI.toFloat() / 180f
            val dot = Offset(
                center.x + sin(rad) * (radius + 10.dp.toPx()),
                center.y - cos(rad) * (radius + 10.dp.toPx()),
            )
            drawCircle(
                color = if (i <= value) look.colors.accent else look.colors.border,
                radius = 3.4.dp.toPx(),
                center = dot,
            )
            val number = measurer.measure(
                i.toString(),
                TextStyle(color = look.colors.disabledForeground, fontSize = 8.sp),
            )
            val label = Offset(center.x + sin(rad) * (radius + 24.dp.toPx()), center.y - cos(rad) * (radius + 24.dp.toPx()))
            drawText(
                number,
                topLeft = Offset(label.x - number.size.width / 2f, label.y - number.size.height / 2f),
            )
        }
        val knobRad = (225f + value * 27f) * PI.toFloat() / 180f
        drawLine(
            color = look.colors.accent,
            start = center,
            end = Offset(
                center.x + sin(knobRad) * radius * 0.82f,
                center.y - cos(knobRad) * radius * 0.82f,
            ),
            strokeWidth = 4.dp.toPx(),
            cap = StrokeCap.Round,
        )
        val valueText = measurer.measure(
            value.toString(),
            TextStyle(color = look.colors.foreground, fontSize = 24.sp, fontWeight = FontWeight.Bold),
        )
        drawText(
            valueText,
            topLeft = Offset(center.x - valueText.size.width / 2f, center.y - valueText.size.height / 2f),
        )
        val title = measurer.measure(
            "VOLUME",
            TextStyle(color = look.colors.disabledForeground, fontSize = 9.sp),
        )
        drawText(title, topLeft = Offset(center.x - title.size.width / 2f, center.y + 22.dp.toPx()))
    }
}

@Composable
private fun G25TriangleSlider(value: Int, onValueChange: (Int) -> Unit) {
    val look = LocalSwingLookAndFeel.current
    val measurer = rememberTextMeasurer()
    Canvas(
        Modifier
            .fillMaxWidth()
            .height(46.dp)
            .pointerInput(Unit) {
                detectTapGestures { offset ->
                    onValueChange((offset.x / size.width * 100f).roundToInt().coerceIn(0, 100))
                }
            }
            .pointerInput(Unit) {
                detectDragGestures { change, _ ->
                    onValueChange((change.position.x / size.width * 100f).roundToInt().coerceIn(0, 100))
                }
            },
    ) {
        val y = size.height / 2f
        val trackHeight = 8.dp.toPx()
        drawRect(
            look.colors.sliderTrack,
            topLeft = Offset(0f, y - trackHeight / 2f),
            size = Size(size.width, trackHeight),
        )
        val x = size.width * (value / 100f)
        val fillPath = Path().apply {
            moveTo(0f, y - trackHeight / 2f)
            lineTo(0f, y + trackHeight / 2f)
            lineTo(x, y + trackHeight / 2f)
            lineTo(x, y - trackHeight / 2f)
            close()
        }
        drawPath(
            fillPath,
            Brush.horizontalGradient(listOf(Color(0xFF006464), Color(0xFF00FF64))),
        )
        val triangle = Path().apply {
            moveTo(0f, y + trackHeight / 2f)
            lineTo(0f, y - trackHeight / 2f)
            lineTo(size.width, y - trackHeight / 2f)
            close()
        }
        drawPath(triangle, look.colors.panelBackground.copy(alpha = 0.35f))
        drawLine(
            color = look.colors.controlHighlight,
            start = Offset(0f, y),
            end = Offset(size.width, y),
            strokeWidth = 1.dp.toPx(),
        )
        drawRect(
            color = look.colors.sliderThumbBorder,
            topLeft = Offset(x - 5.dp.toPx(), y - 11.dp.toPx()),
            size = Size(10.dp.toPx(), 22.dp.toPx()),
        )
        for (tick in 0..10) {
            val tx = size.width * tick / 10f
            drawLine(
                color = look.colors.disabledForeground,
                start = Offset(tx, y + 16.dp.toPx()),
                end = Offset(tx, y + 20.dp.toPx()),
                strokeWidth = 1.dp.toPx(),
            )
            val label = measurer.measure(
                (tick * 10).toString(),
                TextStyle(color = Color(0xFF2E7D32), fontSize = 8.sp),
            )
            drawText(
                label,
                topLeft = Offset(
                    (tx - label.size.width / 2f).coerceIn(0f, (size.width - label.size.width).coerceAtLeast(0f)),
                    y + 22.dp.toPx(),
                ),
            )
        }
    }
}

@Composable
private fun G25WheelColumn(
    label: String,
    items: List<String>,
    selected: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val look = LocalSwingLookAndFeel.current
    val count = items.size
    Column(modifier.width(62.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        JLabel(label, fontSize = 9.sp, color = look.colors.disabledForeground)
        Box(
            Modifier
                .fillMaxWidth()
                .height(128.dp)
                .background(look.colors.fieldBackground)
                .border(1.dp, look.colors.fieldBorder)
                .pointerInput(count, selected) {
                    awaitPointerEventScope {
                        while (true) {
                            val event = awaitPointerEvent()
                            if (event.type == PointerEventType.Scroll) {
                                val delta = event.changes.firstOrNull()?.scrollDelta?.y ?: 0f
                                if (delta != 0f) {
                                    onSelect((selected + if (delta > 0f) 1 else -1).coerceIn(0, count - 1))
                                }
                                event.changes.forEach { it.consume() }
                            }
                        }
                    }
                },
            contentAlignment = Alignment.Center,
        ) {
            val start = (selected - 2).coerceIn(0, (count - 5).coerceAtLeast(0))
            val end = (start + 5).coerceAtMost(count)
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                for (index in start until end) {
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(24.dp)
                            .background(if (index == selected) look.colors.selectionBackground else Color.Transparent)
                            .clickable { onSelect(index) },
                        contentAlignment = Alignment.Center,
                    ) {
                        JLabel(
                            items[index],
                            fontSize = 11.sp,
                            color = if (index == selected) look.colors.selectionForeground else look.colors.foreground,
                            fontWeight = if (index == selected) look.metrics.fontWeight else null,
                        )
                    }
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
            JButton("▲", { onSelect((selected - 1).coerceAtLeast(0)) }, minWidth = 26.dp, enabled = selected > 0)
            JButton("▼", { onSelect((selected + 1).coerceAtMost(count - 1)) }, minWidth = 26.dp, enabled = selected < count - 1)
        }
    }
}

@Composable
private fun G25VerticalBar(value: Int, rotateText: Boolean) {
    val look = LocalSwingLookAndFeel.current
    val measurer = rememberTextMeasurer()
    Canvas(Modifier.width(52.dp).height(150.dp)) {
        drawRect(look.colors.progressTrack, size = size)
        val fillHeight = size.height * value / 100f
        drawRect(
            look.colors.progressBar,
            topLeft = Offset(0f, size.height - fillHeight),
            size = Size(size.width, fillHeight),
        )
        drawRect(look.colors.border, size = size, style = Stroke(width = 1.dp.toPx()))
        val style = TextStyle(
            color = look.colors.progressBar.let { if (value > 50) look.colors.selectionForeground else look.colors.foreground },
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold,
        )
        val layout = measurer.measure("$value%", style)
        if (rotateText) {
            rotate(-90f) {
                drawText(
                    layout,
                    topLeft = Offset(
                        size.width / 2f - layout.size.width / 2f,
                        size.height / 2f - layout.size.height / 2f,
                    ),
                )
            }
        } else {
            drawText(
                layout,
                topLeft = Offset(
                    size.width / 2f - layout.size.width / 2f,
                    size.height / 2f - layout.size.height / 2f,
                ),
            )
        }
    }
}

@Composable
private fun G25VerticalTitledPanel(
    title: String,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val look = LocalSwingLookAndFeel.current
    Box(
        modifier
            .background(look.colors.panelBackground)
            .border(1.dp, look.colors.border),
    ) {
        Row(Modifier.fillMaxWidth()) {
            Box(
                Modifier
                    .width(28.dp)
                    .height(166.dp),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    Modifier
                        .width(166.dp)
                        .height(28.dp)
                        .graphicsLayer { rotationZ = -90f },
                    contentAlignment = Alignment.Center,
                ) {
                    JLabel(
                        title,
                        Modifier
                            .background(look.colors.panelBackground)
                            .padding(horizontal = 5.dp),
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                    )
                }
            }
            Box(Modifier.weight(1f).height(166.dp).padding(6.dp)) { content() }
        }
    }
}

@Composable
private fun G25UndoField(title: String, initial: String) {
    var text by remember { mutableStateOf(initial) }
    var undo by remember { mutableStateOf(listOf<String>()) }
    var redo by remember { mutableStateOf(listOf<String>()) }
    DemoSection(title) {
        JTextField(text, {
            undo = undo + text
            redo = emptyList()
            text = it
        }, Modifier.fillMaxWidth())
        DemoRow {
            JButton("undo", {
                if (undo.isNotEmpty()) {
                    redo = redo + text
                    text = undo.last()
                    undo = undo.dropLast(1)
                }
            }, enabled = undo.isNotEmpty())
            JButton("redo", {
                if (redo.isNotEmpty()) {
                    undo = undo + text
                    text = redo.last()
                    redo = redo.dropLast(1)
                }
            }, enabled = redo.isNotEmpty())
            JLabel("undo=${undo.size} redo=${redo.size}", fontSize = 11.sp)
        }
        HintText("Each text component owns an independent undo/redo stack; Ctrl-Z / Ctrl-Y are the usual Swing key bindings.")
    }
}

private data class G25SortRow(val s: String, val n: Int, val b: Boolean)
private data class G25CellEdit(val row: Int, val old: String, val new: String)
private data class G25RowNode(val label: String, val children: List<G25RowNode> = emptyList())
private data class G25TriEntry(val label: String, val group: String? = null)

private fun g25FlattenTree(
    node: G25RowNode,
    depth: Int,
    expanded: Set<String>,
    out: MutableList<Pair<G25RowNode, Int>>,
) {
    out += node to depth
    if (node.label in expanded) {
        node.children.forEach { g25FlattenTree(it, depth + 1, expanded, out) }
    }
}

private val g25RowTree = G25RowNode(
    "root",
    listOf(
        G25RowNode("1. Introduction"),
        G25RowNode(
            "2. Chapter",
            listOf(G25RowNode("2.1. Section"), G25RowNode("2.2. Section")),
        ),
        G25RowNode(
            "3. Chapter",
            listOf(G25RowNode("3.1. Section"), G25RowNode("3.2. Section"), G25RowNode("3.3. Section")),
        ),
    ),
)

private val g25TriEntries = listOf(
    G25TriEntry("1. Introduction"),
    G25TriEntry("2.1. Section", "2. Chapter"),
    G25TriEntry("2.2. Section", "2. Chapter"),
    G25TriEntry("3.1. Section", "3. Chapter"),
    G25TriEntry("3.2. Section", "3. Chapter"),
    G25TriEntry("3.3. Section", "3. Chapter"),
)

private fun g25TriState(labels: List<String>, selected: Set<String>): Int {
    val count = labels.count { it in selected }
    return when {
        count == 0 -> 0
        count == labels.size -> 1
        else -> 2
    }
}

// ---------------------------------------------------------------------------
// 1. TwoColumnsComboPopup
// ---------------------------------------------------------------------------

@Composable
fun TwoColumnsComboPopupTip() {
    val look = LocalSwingLookAndFeel.current
    val items = listOf("111", "2222", "3", "44444", "55555", "66", "777", "8", "9999")
    var selected by remember { mutableIntStateOf(0) }
    var normal by remember { mutableIntStateOf(2) }
    var open by remember { mutableStateOf(false) }
    ScrollableExample {
        DemoSection("Two columns in the combo popup") {
            LabeledRow("Normal:") { JComboBox(items, normal, { normal = it }, Modifier.width(170.dp)) }
            LabeledRow("Two columns:") {
                Column(Modifier.width(190.dp)) {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .height(28.dp)
                            .background(look.colors.fieldBackground)
                            .border(1.dp, look.colors.fieldBorder)
                            .clickable { open = !open }
                            .padding(horizontal = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        JLabel(items[selected], Modifier.weight(1f), fontSize = 11.sp)
                        JLabel(if (open) "▲" else "▼", fontSize = 9.sp)
                    }
                    if (open) {
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .background(look.colors.popupBackground)
                                .border(1.dp, look.colors.popupBorder)
                                .padding(4.dp),
                        ) {
                            Column(Modifier.weight(1f)) {
                                items.indices.filter { it % 2 == 0 }.forEach { index ->
                                    Box(
                                        Modifier.fillMaxWidth().height(22.dp).clickable {
                                            selected = index
                                            open = false
                                        },
                                        contentAlignment = Alignment.CenterStart,
                                    ) { JLabel(items[index], fontSize = 11.sp) }
                                }
                            }
                            Box(Modifier.width(1.dp).height(100.dp).background(look.colors.popupBorder))
                            Column(Modifier.weight(1f).padding(start = 6.dp)) {
                                items.indices.filter { it % 2 == 1 }.forEach { index ->
                                    Box(
                                        Modifier.fillMaxWidth().height(22.dp).clickable {
                                            selected = index
                                            open = false
                                        },
                                        contentAlignment = Alignment.CenterStart,
                                    ) { JLabel(items[index], fontSize = 11.sp) }
                                }
                            }
                        }
                    }
                }
            }
            HintText("The popup grid places items in two columns, with a vertical separator painted by the popup border.")
        }
        OutputBox("Selected: ${items[selected]} / normal JComboBox: ${items[normal]}")
    }
}

// ---------------------------------------------------------------------------
// 2. TwoColumnsMenu
// ---------------------------------------------------------------------------

@Composable
fun TwoColumnsMenuTip() {
    val look = LocalSwingLookAndFeel.current
    var openMenu by remember { mutableStateOf<String?>(null) }
    var status by remember { mutableStateOf("No menu action yet") }
    val looks = listOf("Metal", "Nimbus", "Motif", "Windows", "GTK", "CDE")
    ScrollableExample {
        DemoSection("Two-column menu popup") {
            Row(
                Modifier
                    .fillMaxWidth()
                    .height(24.dp)
                    .background(look.colors.menuBarBackground),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                listOf("File", "LookAndFeel").forEach { title ->
                    Box(
                        Modifier
                            .height(24.dp)
                            .background(if (openMenu == title) look.colors.menuSelectionBackground else Color.Transparent)
                            .clickable { openMenu = if (openMenu == title) null else title }
                            .padding(horizontal = 10.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        JLabel(title, fontSize = 11.sp)
                    }
                }
            }
            when (openMenu) {
                "File" -> Column(
                    Modifier
                        .width(140.dp)
                        .background(look.colors.popupBackground)
                        .border(1.dp, look.colors.popupBorder)
                        .padding(4.dp),
                ) {
                    listOf("New", "Open").forEach {
                        Box(
                            Modifier.fillMaxWidth().height(22.dp).clickable {
                                status = "File > $it"
                                openMenu = null
                            },
                            contentAlignment = Alignment.CenterStart,
                        ) { JLabel(it, fontSize = 11.sp) }
                    }
                    Box(Modifier.fillMaxWidth().height(1.dp).background(look.colors.popupBorder))
                    Box(
                        Modifier.fillMaxWidth().height(22.dp).clickable {
                            status = "File > Exit"
                            openMenu = null
                        },
                        contentAlignment = Alignment.CenterStart,
                    ) { JLabel("Exit", fontSize = 11.sp) }
                }
                "LookAndFeel" -> Row(
                    Modifier
                        .width(240.dp)
                        .background(look.colors.popupBackground)
                        .border(1.dp, look.colors.popupBorder)
                        .padding(4.dp),
                ) {
                    Column(Modifier.weight(1f)) {
                        looks.take(3).forEach {
                            Box(
                                Modifier.fillMaxWidth().height(22.dp).clickable {
                                    status = "LookAndFeel > $it"
                                    openMenu = null
                                },
                                contentAlignment = Alignment.CenterStart,
                            ) { JLabel(it, fontSize = 11.sp) }
                        }
                    }
                    Box(Modifier.width(1.dp).height(70.dp).background(look.colors.popupBorder))
                    Column(Modifier.weight(1f).padding(start = 6.dp)) {
                        looks.drop(3).forEach {
                            Box(
                                Modifier.fillMaxWidth().height(22.dp).clickable {
                                    status = "LookAndFeel > $it"
                                    openMenu = null
                                },
                                contentAlignment = Alignment.CenterStart,
                            ) { JLabel(it, fontSize = 11.sp) }
                        }
                    }
                }
                else -> JLabel("Choose a menu title to open its popup.", fontSize = 11.sp)
            }
            HintText("The LookAndFeel popup uses a 2-column grid; the File popup stays single-column.")
        }
        OutputBox(status)
    }
}

// ---------------------------------------------------------------------------
// 3. TwoProgressBars
// ---------------------------------------------------------------------------

@Composable
fun TwoProgressBarsTip() {
    val scope = rememberCoroutineScope()
    var total by remember { mutableIntStateOf(0) }
    var file by remember { mutableIntStateOf(0) }
    var running by remember { mutableStateOf(false) }
    var log by remember { mutableStateOf("Length Of Task: 12\n") }
    var job by remember { mutableStateOf<Job?>(null) }
    ScrollableExample {
        DemoSection("Total and per-file progress") {
            DemoRow {
                JButton("run", {
                    if (!running) {
                        log = "Length Of Task: 12\n"
                        total = 0
                        file = 0
                        job = scope.launch {
                            try {
                                running = true
                                for (i in 1..12) {
                                    for (p in 1..10) {
                                        delay(30)
                                        file = p * 10
                                    }
                                    total = i * 100 / 12
                                    log += "*"
                                }
                                log += "\nDone"
                            } finally {
                                running = false
                            }
                        }
                    }
                }, enabled = !running)
                JButton("cancel", {
                    job?.cancel()
                    running = false
                    log += "\nCancelled"
                }, enabled = running)
            }
            JProgressBar(total, Modifier.fillMaxWidth(), 0, 100, stringPainted = true)
            JProgressBar(file, Modifier.fillMaxWidth(), 0, 100, stringPainted = true)
            JTextArea(log, {}, Modifier.fillMaxWidth().height(100.dp), editable = false, rows = 4, lineWrap = false)
            HintText("One bar tracks the 12 tasks, the other the current file; cancel stops the worker before the next delay returns.")
        }
        OutputBox("running=$running total=$total% file=$file%")
    }
}

// ---------------------------------------------------------------------------
// 4. TwoRowsCellRenderer
// ---------------------------------------------------------------------------

@Composable
fun TwoRowsCellRendererTip() {
    val look = LocalSwingLookAndFeel.current
    var split by remember { mutableIntStateOf(24) }
    val columns = listOf("A", "B")
    val data = listOf(
        listOf(
            "123456789012345678901234567890123456789012345678901234567890",
            "12345",
        ),
        listOf("bbb", "abcdefghijklmnopqrstuvwxyz----abcdefghijklmnopqrstuvwxyz"),
    )
    ScrollableExample {
        DemoSection("Two-row table cell renderer") {
            LabeledRow("Split at:") {
                JSlider(split, { split = it }, Modifier.width(200.dp), 0, 40)
                JLabel("$split chars")
            }
            Row(Modifier.fillMaxWidth().background(look.colors.tableHeaderBackground)) {
                columns.forEach { title ->
                    Box(
                        Modifier.weight(1f).padding(4.dp),
                        contentAlignment = Alignment.CenterStart,
                    ) { JLabel(title, fontSize = 11.sp, fontWeight = look.metrics.fontWeight) }
                }
            }
            data.forEachIndexed { rowIndex, row ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .background(if (rowIndex % 2 == 0) look.colors.fieldBackground else look.colors.alternateRowBackground),
                ) {
                    row.forEach { cell ->
                        Column(Modifier.weight(1f).padding(4.dp)) {
                            val first = cell.take(split)
                            val second = cell.drop(split)
                            JLabel(first, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            JLabel(second, fontSize = 11.sp, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
            HintText("Each table cell is a panel with two stacked labels; the text is split at the current character position.")
        }
        OutputBox("Row height doubled: two labels per cell, split at $split characters.")
    }
}

// ---------------------------------------------------------------------------
// 5. UIDefaultsOverrides
// ---------------------------------------------------------------------------

@Composable
fun UIDefaultsOverridesTip() {
    val look = LocalSwingLookAndFeel.current
    var overrides by remember { mutableStateOf(true) }
    var checked by remember { mutableStateOf(setOf("Test1")) }
    val rows = listOf(
        listOf("A0, Line1\nA0, Line2\nA0, Line3", "B0, Line1\nB0, Line2", "C0, Line1"),
        listOf("A1, Line1", "B1, Line1\nB1, Line2", "C1, Line1"),
        listOf("A2, Line1", "B2, Line1", "C2, Line1"),
    )
    ScrollableExample {
        DemoSection("Nimbus UIDefaults overrides") {
            JCheckBox("Nimbus.Overrides (empty TextArea borderPainer / custom check icons)", overrides, { overrides = it })
            Row(Modifier.fillMaxWidth().background(look.colors.tableHeaderBackground)) {
                listOf("A", "B", "C").forEach { title ->
                    Box(Modifier.weight(1f).padding(4.dp)) { JLabel(title, fontSize = 11.sp) }
                }
            }
            rows.forEach { row ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .background(if (overrides) look.colors.fieldBackground else look.colors.panelBackground),
                ) {
                    row.forEach { cell ->
                        Box(
                            Modifier
                                .weight(1f)
                                .border(if (overrides) 0.dp else 1.dp, look.colors.tableGrid)
                                .padding(if (overrides) 5.dp else 2.dp),
                        ) {
                            JLabel(cell, fontSize = 10.sp, maxLines = 3)
                        }
                    }
                }
            }
            JLabel("CheckBoxMenuItem icons", fontSize = 11.sp, fontWeight = look.metrics.fontWeight)
            listOf("Default", "Test1", "Test2", "Test3", "Test4", "Test5").forEachIndexed { index, text ->
                val enabled = index < 4
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    G25CheckGlyph(
                        state = if (text in checked) 1 else 0,
                        override = overrides,
                        onClick = if (enabled) {
                            { checked = if (text in checked) checked - text else checked + text }
                        } else {
                            null
                        },
                    )
                    JLabel(
                        text,
                        fontSize = 11.sp,
                        color = if (enabled) look.colors.foreground else look.colors.disabledForeground,
                    )
                }
            }
            HintText("The renderer keeps the multiline text and uses an empty border painter; check menu icons are drawn by the override painter.")
        }
        OutputBox("overrides=$overrides checked=${checked.sorted().joinToString(", ")}")
    }
}

// ---------------------------------------------------------------------------
// 6. UnderlineTabFocusIndicator
// ---------------------------------------------------------------------------

@Composable
fun UnderlineTabFocusIndicatorTip() {
    val look = LocalSwingLookAndFeel.current
    val tabs = listOf(
        Triple("JTree", Color(0xFFD32F2F), "Root\n  Leaf"),
        Triple("JTextArea", Color(0xFF2E7D32), "Editable text area"),
        Triple("JTable", Color(0xFF1565C0), "A  B  C\n1  2  3"),
        Triple("JSplitPane", Color(0xFFEF6C00), "Left | Right"),
    )
    var selected by remember { mutableIntStateOf(0) }
    var showFocus by remember { mutableStateOf(true) }
    ScrollableExample {
        DemoSection("Underline instead of a focus rectangle") {
            JCheckBox("paint focus indicator", showFocus, { showFocus = it })
            Row(Modifier.fillMaxWidth()) {
                tabs.forEachIndexed { index, tab ->
                    Column(
                        Modifier
                            .weight(1f)
                            .clickable { selected = index },
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .height(30.dp)
                                .background(if (index == selected) look.colors.tabSelectedBackground else look.colors.tabBackground)
                                .border(
                                    1.dp,
                                    if (showFocus && index == selected) look.colors.focusColor else Color.Transparent,
                                ),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center,
                        ) {
                            Box(Modifier.size(12.dp).background(tab.second).border(1.dp, look.colors.border))
                            Spacer(Modifier.width(6.dp))
                            JLabel(tab.first, fontSize = 10.sp)
                        }
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .height(3.dp)
                                .background(if (index == selected) Color(0xFF00AAFF) else Color.Transparent),
                        )
                    }
                }
            }
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(90.dp)
                    .background(look.colors.fieldBackground)
                    .border(1.dp, look.colors.border)
                    .padding(8.dp),
            ) {
                JLabel(tabs[selected].third, fontSize = 11.sp, maxLines = 4)
            }
            HintText("The selected tab paints a 3px underline; TabbedPane.focus is made transparent so no dotted rectangle appears.")
        }
        OutputBox("Selected tab: ${tabs[selected].first}")
    }
}

// ---------------------------------------------------------------------------
// 7. UndoManager
// ---------------------------------------------------------------------------

@Composable
fun UndoManagerTip() {
    ScrollableExample {
        DemoSection("UndoManager per JTextField") {
            G25UndoField("undo: Ctrl-Z, redo: Ctrl-Y or Ctrl-Shift-Z", "111111111")
            G25UndoField("another JTextField with its own UndoManager", "222222222")
            HintText("Swing binds document edits to one UndoManager per text component, so undo in one field never touches the other.")
        }
        OutputBox("Two independent editable fields with undo/redo buttons.")
    }
}

// ---------------------------------------------------------------------------
// 8. UndoRedoCheckBoxes
// ---------------------------------------------------------------------------

@Composable
fun UndoRedoCheckBoxesTip() {
    var value by remember { mutableStateOf(0b111000111L) }
    var undo by remember { mutableStateOf(listOf<Long>()) }
    var redo by remember { mutableStateOf(listOf<Long>()) }
    fun push(newValue: Long) {
        undo = undo + value
        redo = emptyList()
        value = newValue
    }
    ScrollableExample {
        DemoSection("Undoable checkbox bit set") {
            val binary = value.toString(2).padStart(50, '0')
            JLabel("0b$binary", fontSize = 10.sp, maxLines = 2)
            JLabel("count: ${value.toString(2).count { it == '1' }}", fontSize = 11.sp)
            (0 until 50).chunked(10).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(1.dp)) {
                    row.forEach { i ->
                        JCheckBox(
                            "${i + 1}",
                            ((value shr i) and 1L) == 1L,
                            { on ->
                                val bit = 1L shl i
                                push(if (on) value or bit else value and bit.inv())
                            },
                        )
                    }
                }
            }
            DemoRow {
                JButton("undo", {
                    if (undo.isNotEmpty()) {
                        redo = redo + value
                        value = undo.last()
                        undo = undo.dropLast(1)
                    }
                }, enabled = undo.isNotEmpty())
                JButton("redo", {
                    if (redo.isNotEmpty()) {
                        undo = undo + value
                        value = redo.last()
                        redo = redo.dropLast(1)
                    }
                }, enabled = redo.isNotEmpty())
                JButton("select all", { push((1L shl 50) - 1) })
                JButton("clear all", { push(0L) })
            }
            HintText("A 50-bit value is edited by checkboxes; every change posts one undoable edit and the label mirrors the current bits.")
        }
        OutputBox("bits=${value.toString(2).count { it == '1' }} undo=${undo.size} redo=${redo.size}", emphasis = true)
    }
}

// ---------------------------------------------------------------------------
// 9. UndoableEditTable
// ---------------------------------------------------------------------------

@Composable
fun UndoableEditTableTip() {
    var rows by remember {
        mutableStateOf(
            listOf(
                "String" to "text",
                "Integer" to "12",
                "Double" to "3.45",
                "Boolean" to "true",
                "Color" to "#FF0000",
            ),
        )
    }
    var undo by remember { mutableStateOf(listOf<G25CellEdit>()) }
    var redo by remember { mutableStateOf(listOf<G25CellEdit>()) }
    var status by remember { mutableStateOf("Edit a Value cell") }
    ScrollableExample {
        DemoSection("Undoable table cell edits") {
            JScrollPane(Modifier.fillMaxWidth().height(170.dp), border = null) {
                JTable(
                    columns = listOf(JTableColumn("Type", width = 110.dp), JTableColumn("Value", width = 160.dp)),
                    rows = rows.map { listOf(it.first, it.second) },
                    editableCells = true,
                    onCellEdit = { row, column, newValue ->
                        if (column == 1 && row in rows.indices) {
                            val old = rows[row].second
                            if (old != newValue) {
                                val edit = G25CellEdit(row, old, newValue)
                                undo = undo + edit
                                redo = emptyList()
                                rows = rows.toMutableList().also { it[row] = it[row].first to newValue }
                                status = "edit row=$row $old -> $newValue"
                            }
                        }
                    },
                )
            }
            DemoRow {
                JButton("undo", {
                    if (undo.isNotEmpty()) {
                        val edit = undo.last()
                        undo = undo.dropLast(1)
                        redo = redo + edit
                        rows = rows.toMutableList().also { it[edit.row] = it[edit.row].first to edit.old }
                        status = "undo row=${edit.row} -> ${edit.old}"
                    }
                }, enabled = undo.isNotEmpty())
                JButton("redo", {
                    if (redo.isNotEmpty()) {
                        val edit = redo.last()
                        redo = redo.dropLast(1)
                        undo = undo + edit
                        rows = rows.toMutableList().also { it[edit.row] = it[edit.row].first to edit.new }
                        status = "redo row=${edit.row} -> ${edit.new}"
                    }
                }, enabled = redo.isNotEmpty())
            }
            HintText("A cell edit is recorded with its model row and old/new values before the value is stored in the model.")
        }
        OutputBox(status)
    }
}

// ---------------------------------------------------------------------------
// 10. UninstallListeners
// ---------------------------------------------------------------------------

@Composable
fun UninstallListenersTip() {
    var normal by remember { mutableIntStateOf(50) }
    var disabled by remember { mutableIntStateOf(50) }
    var stripped by remember { mutableIntStateOf(50) }
    ScrollableExample {
        DemoSection("Default slider") {
            JSlider(normal, { normal = it }, Modifier.fillMaxWidth())
        }
        DemoSection("JSlider#setEnabled(false)") {
            JSlider(disabled, { disabled = it }, Modifier.fillMaxWidth(), enabled = false)
        }
        DemoSection("BasicSliderUI#uninstallListeners(...)") {
            G25ListenerSlider(stripped, { stripped = it }, interactive = false)
            DemoRow {
                JSpinner(stripped, { stripped = it }, Modifier.width(80.dp), 0, 100)
                JLabel("Mouse drag removed; spinner still changes the model value.")
            }
            HintText("Uninstalling the mouse listeners leaves the slider painting normally but ignores the mouse; keyboard/spinner updates still work.")
        }
        OutputBox("normal=$normal disabled=$disabled stripped=$stripped")
    }
}

// ---------------------------------------------------------------------------
// 11. UpdateComboBoxItem
// ---------------------------------------------------------------------------

@Composable
fun UpdateComboBoxItemTip() {
    val items = listOf("aaa", "bbb bbb", "111", "33333", "2222", "ccc ccc")
    var selected by remember { mutableStateOf(setOf(1, 3, 4)) }
    var keepOpen by remember { mutableStateOf(true) }
    ScrollableExample {
        DemoSection("Checked items in a combo popup") {
            G25CheckedCombo(
                items = items,
                selected = selected,
                onToggle = { index ->
                    selected = if (index in selected) selected - index else selected + index
                },
                modifier = Modifier.width(220.dp),
                keepOpen = keepOpen,
            )
            JCheckBox("keep popup open after toggling", keepOpen, { keepOpen = it })
            HintText("Checked items redraw the display renderer; keeping the popup open lets several items be checked in one visit.")
        }
        OutputBox("checked: ${selected.sorted().joinToString(", ") { items[it] }}")
    }
}

// ---------------------------------------------------------------------------
// 12. UpdateSelectionOnSort
// ---------------------------------------------------------------------------

@Composable
fun UpdateSelectionOnSortTip() {
    val original = listOf(
        G25SortRow("aaa", 12, true),
        G25SortRow("bbb", 5, false),
        G25SortRow("CCC", 92, true),
        G25SortRow("DDD", 0, false),
    )
    var sortColumn by remember { mutableIntStateOf(0) }
    var ascending by remember { mutableStateOf(true) }
    var updateSelection by remember { mutableStateOf(true) }
    var clearOnSort by remember { mutableStateOf(false) }
    var selectedId by remember { mutableStateOf<Int?>(0) }
    val sorted = remember(sortColumn, ascending) {
        val comparator: Comparator<G25SortRow> = when (sortColumn) {
            0 -> compareBy { it.s }
            1 -> compareBy { it.n }
            else -> compareBy { it.b }
        }
        val list = original.sortedWith(if (ascending) comparator else comparator.reversed())
        list
    }
    ScrollableExample {
        DemoSection("Selection while sorting") {
            DemoRow {
                JCheckBox("UpdateSelectionOnSort", updateSelection, { updateSelection = it })
                JCheckBox("ClearSelectionOnSort", clearOnSort, { clearOnSort = it })
            }
            Row(Modifier.fillMaxWidth()) {
                listOf("String", "Integer", "Boolean").forEachIndexed { index, title ->
                    Box(
                        Modifier
                            .weight(1f)
                            .height(24.dp)
                            .background(LocalSwingLookAndFeel.current.colors.tableHeaderBackground)
                            .clickable {
                                val oldRow = sorted.indexOfFirst { it == original.getOrNull(selectedId ?: -1) }
                                val sameColumn = sortColumn == index
                                val nextAscending = if (sameColumn) !ascending else true
                                val comparator: Comparator<G25SortRow> = when (index) {
                                    0 -> compareBy { it.s }
                                    1 -> compareBy { it.n }
                                    else -> compareBy { it.b }
                                }
                                val nextSorted = original.sortedWith(
                                    if (nextAscending) comparator else comparator.reversed(),
                                )
                                sortColumn = index
                                ascending = nextAscending
                                when {
                                    clearOnSort -> selectedId = null
                                    updateSelection -> Unit
                                    else -> selectedId = nextSorted.getOrNull(oldRow)?.let { original.indexOf(it) }
                                }
                            }
                            .padding(horizontal = 6.dp),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        JLabel(
                            "$title${if (sortColumn == index) if (ascending) " ▲" else " ▼" else ""}",
                            fontSize = 11.sp,
                        )
                    }
                }
            }
            JScrollPane(Modifier.fillMaxWidth().height(130.dp), border = null) {
                JTable(
                    columns = listOf(JTableColumn("String"), JTableColumn("Integer"), JTableColumn("Boolean")),
                    rows = sorted.map { listOf(it.s, it.n.toString(), it.b.toString()) },
                    selectedRow = sorted.indexOfFirst { it == original.getOrNull(selectedId ?: -1) }.takeIf { it >= 0 },
                    onSelectedRowChange = { row ->
                        if (row != null) selectedId = original.indexOf(sorted[row])
                    },
                    showHeader = false,
                )
            }
            HintText("Sorting keeps the selected item when UpdateSelectionOnSort is on; ClearSelectionOnSort drops it on every header click.")
        }
        OutputBox("sort=$sortColumn ${if (ascending) "ASC" else "DESC"} selected=${selectedId?.let { original[it].s } ?: "none"}")
    }
}

// ---------------------------------------------------------------------------
// 13. UserObjectPersistence
// ---------------------------------------------------------------------------

@Composable
fun UserObjectPersistenceTip() {
    val look = LocalSwingLookAndFeel.current
    var selected by remember { mutableStateOf(setOf("2.1. Section", "2.2. Section")) }
    var text by remember {
        mutableStateOf(
            "<tree>\n" +
                g25TriEntries.joinToString("\n") { "  <node label=\"${it.label}\" selected=\"${it.label in selected}\"/>" } +
                "\n</tree>",
        )
    }
    var status by remember { mutableStateOf("Tri-state tree ready") }
    val allLeaves = g25TriEntries.map { it.label }
    fun toggleLeaf(label: String) {
        selected = if (label in selected) selected - label else selected + label
    }
    fun toggleGroup(group: String) {
        val labels = g25TriEntries.filter { it.group == group }.map { it.label }
        selected = if (labels.all { it in selected }) selected - labels.toSet() else selected + labels
    }
    ScrollableExample {
        DemoSection("Save and load the tree model") {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Box(Modifier.width(22.dp))
                G25CheckGlyph(
                    state = g25TriState(allLeaves, selected),
                    override = false,
                    onClick = { if (selected.size == allLeaves.size) selected = emptySet() else selected = allLeaves.toSet() },
                )
                JLabel("root", fontSize = 11.sp)
            }
            g25TriEntries.forEach { entry ->
                val group = entry.group
                if (group != null && g25TriEntries.firstOrNull { it.group == group } == entry) {
                    val groupName = group
                    val groupLeaves = g25TriEntries.filter { it.group == groupName }.map { it.label }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Box(Modifier.width(22.dp))
                        G25CheckGlyph(
                            state = g25TriState(groupLeaves, selected),
                            override = false,
                            onClick = { toggleGroup(groupName) },
                        )
                        JLabel(groupName, fontSize = 11.sp, fontWeight = look.metrics.fontWeight)
                    }
                }
                Row(
                    Modifier.padding(start = 22.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    G25CheckGlyph(
                        state = if (entry.label in selected) 1 else 0,
                        override = false,
                        onClick = { toggleLeaf(entry.label) },
                    )
                    JLabel(entry.label, fontSize = 11.sp)
                }
            }
            DemoRow {
                JButton("save", {
                    text = "<tree>\n" + g25TriEntries.joinToString("\n") {
                        "  <node label=\"${it.label}\" selected=\"${it.label in selected}\"/>"
                    } + "\n</tree>"
                    status = "Saved ${selected.size} selected nodes"
                })
                JButton("load", {
                    val parsed = Regex("label=\"([^\"]+)\" selected=\"true\"").findAll(text)
                        .map { it.groupValues[1] }
                        .filter { it in allLeaves }
                        .toSet()
                    selected = parsed
                    status = "Loaded ${parsed.size} selected nodes"
                })
            }
            JTextArea(text, { text = it }, Modifier.fillMaxWidth().height(120.dp), editable = true, rows = 4, lineWrap = false)
            HintText("The XMLEncoder round-trip is replaced by an editable text form; loading applies only labels known to the model.")
        }
        OutputBox(status)
    }
}

// ---------------------------------------------------------------------------
// 14. VariableRoundedBorderOnComboBox
// ---------------------------------------------------------------------------

@Composable
fun VariableRoundedBorderOnComboBoxTip() {
    val look = LocalSwingLookAndFeel.current
    val items = listOf("111", "2222", "33333", "4", "5", "6", "7", "8", "9")
    var selected by remember { mutableIntStateOf(0) }
    var radius by remember { mutableIntStateOf(8) }
    var editable by remember { mutableStateOf(false) }
    ScrollableExample {
        DemoSection("Rounded combo border") {
            JCheckBox("setEditable", editable, { editable = it })
            LabeledRow("Corner radius:") {
                JSlider(radius, { radius = it }, Modifier.width(200.dp), 0, 18)
                JLabel("${radius}dp")
            }
            Box(
                Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(radius.dp))
                    .background(look.colors.fieldBackground)
                    .border(
                        2.dp,
                        if (editable) look.colors.fieldFocusedBorder else look.colors.fieldBorder,
                        RoundedCornerShape(radius.dp),
                    )
                    .padding(2.dp),
            ) {
                JComboBox(items, selected, { selected = it }, Modifier.fillMaxWidth(), editable = editable)
            }
            HintText("A clip and a stroke wrap the combo; toggling editable changes both the inner editor and the outer border colour.")
        }
        OutputBox("selected=${items[selected]} editable=$editable radius=${radius}dp")
    }
}

// ---------------------------------------------------------------------------
// 15. VerifyInputWhenFocusTarget
// ---------------------------------------------------------------------------

@Composable
fun VerifyInputWhenFocusTargetTip() {
    var texts by remember { mutableStateOf(listOf("9999999999999999", "1111111111111111", "9876543210987654")) }
    val requesters = remember { List(3) { FocusRequester() } }
    var focusedIndex by remember { mutableIntStateOf(0) }
    var verify by remember { mutableStateOf(true) }
    var status by remember { mutableStateOf("The sample values exceed the 32-bit integer range.") }
    fun requestNext(ignoreVerifier: Boolean) {
        val valid = texts.getOrNull(focusedIndex)?.toIntOrNull() != null
        if (!ignoreVerifier && verify && !valid) {
            requesters[focusedIndex].requestFocus()
            status = "InputVerifier#verify: false - focus transfer vetoed"
        } else {
            val next = (focusedIndex + 1) % 3
            focusedIndex = next
            requesters[next].requestFocus()
            status = if (valid) "focus transferred to field ${next + 1}" else "verifier bypassed, focus moved to ${next + 1}"
        }
    }
    ScrollableExample {
        DemoSection("Input verification blocks focus transfer") {
            JCheckBox("setVerifyInputWhenFocusTarget", verify, { verify = it })
            texts.forEachIndexed { index, value ->
                JTextField(
                    value,
                    { newValue ->
                        texts = texts.toMutableList().also { it[index] = newValue }
                        status = if (newValue.toIntOrNull() != null) "field ${index + 1}: valid integer" else "field ${index + 1}: not an integer"
                    },
                    Modifier
                        .fillMaxWidth()
                        .onFocusChanged { if (it.isFocused) focusedIndex = index }
                        .focusRequester(requesters[index]),
                    horizontalAlignment = androidx.compose.ui.text.style.TextAlign.End,
                )
            }
            DemoRow {
                JButton("focus next (verify)", { requestNext(false) })
                JButton("focusable(false)", {
                    requesters[focusedIndex].requestFocus()
                    status = "Focus remains on field ${focusedIndex + 1}"
                })
                JButton("verify=false", { requestNext(true) })
                JButton("setText(0)", {
                    texts = List(3) { "0" }
                    status = "setText(0) on every field"
                })
                JButton("clear all", {
                    texts = List(3) { "" }
                    status = "All fields cleared"
                })
            }
            HintText("An invalid integer keeps focus in the current field; the bypass buttons model setFocusable(false) and setVerifyInputWhenFocusTarget(false).")
        }
        OutputBox(status)
    }
}

// ---------------------------------------------------------------------------
// 16. VerticalColumnTableHeader
// ---------------------------------------------------------------------------

@Composable
fun VerticalColumnTableHeaderTip() {
    val data = listOf(
        Triple("a", 12, true),
        Triple("b", 5, false),
        Triple("C", 92, true),
        Triple("D", 0, false),
    )
    var sortColumn by remember { mutableIntStateOf(0) }
    var ascending by remember { mutableStateOf(true) }
    val rows = remember(sortColumn, ascending) {
        val comparator: Comparator<Triple<String, Int, Boolean>> = when (sortColumn) {
            0 -> compareBy { it.first }
            1 -> compareBy { it.second }
            else -> compareBy { it.third }
        }
        data.sortedWith(if (ascending) comparator else comparator.reversed())
    }
    ScrollableExample {
        DemoSection("Vertical column headers") {
            Row(verticalAlignment = Alignment.Bottom, horizontalArrangement = Arrangement.spacedBy(1.dp)) {
                listOf("String", "Integer", "Boolean").forEachIndexed { index, title ->
                    G25VerticalHeaderCell(
                        text = "$title${if (sortColumn == index) if (ascending) " ▲" else " ▼" else ""}",
                        width = 46.dp,
                        height = 104.dp,
                        onClick = {
                            if (sortColumn == index) ascending = !ascending else {
                                sortColumn = index
                                ascending = true
                            }
                        },
                    )
                }
            }
            JScrollPane(Modifier.fillMaxWidth().height(130.dp), border = null) {
                JTable(
                    columns = listOf(
                        JTableColumn("String", width = 46.dp),
                        JTableColumn("Integer", width = 46.dp),
                        JTableColumn("Boolean", width = 46.dp),
                    ),
                    rows = rows.map { listOf(it.first, it.second.toString(), it.third.toString()) },
                    showHeader = false,
                )
            }
            HintText("Each header label is rotated counter-clockwise and its sort arrow is baked into the rotated text.")
        }
        OutputBox("sort=${listOf("String", "Integer", "Boolean")[sortColumn]} ${if (ascending) "ASC" else "DESC"}")
    }
}

// ---------------------------------------------------------------------------
// 17. VerticalIconAlignMultilineText
// ---------------------------------------------------------------------------

@Composable
fun VerticalIconAlignMultilineTextTip() {
    val look = LocalSwingLookAndFeel.current
    val text = "The vertical alignment of this text gets offset when the font changes. It wraps onto a second and third line."
    var bigFont by remember { mutableStateOf(false) }
    val fontSize = if (bigFont) 18.sp else 12.sp
    @Composable
    fun CheckRow(centerOnFirstLine: Boolean) {
        Row(
            Modifier.fillMaxWidth().padding(vertical = 4.dp),
            verticalAlignment = if (centerOnFirstLine) Alignment.CenterVertically else Alignment.Top,
        ) {
            Box(
                Modifier
                    .size(14.dp)
                    .background(look.colors.fieldBackground)
                    .border(1.dp, look.colors.fieldBorder),
            )
            Spacer(Modifier.width(6.dp))
            BasicText(
                text,
                Modifier.width(290.dp),
                style = TextStyle(
                    color = look.colors.foreground,
                    fontSize = fontSize,
                    fontFamily = look.metrics.fontFamily,
                ),
            )
        }
    }
    ScrollableExample {
        DemoSection("SwingConstants.TOP") {
            CheckRow(false)
        }
        DemoSection("First line center") {
            CheckRow(true)
        }
        DemoRow {
            JToggleButton("setFont: 18sp", bigFont, { bigFont = it })
            JLabel(if (bigFont) "Large font" else "Default font")
        }
        HintText("With vertical text position TOP the icon aligns to the whole text block; centering it on the first line needs the HTML view's first-line bounds.")
    }
}

// ---------------------------------------------------------------------------
// 18. VerticalMenuBar
// ---------------------------------------------------------------------------

@Composable
fun VerticalMenuBarTip() {
    val look = LocalSwingLookAndFeel.current
    var open by remember { mutableStateOf<String?>(null) }
    var status by remember { mutableStateOf("Vertical menu bar") }
    val menus = listOf(
        "question" to listOf("warning", "error"),
        "warning" to emptyList(),
        "error" to emptyList(),
        "information" to listOf("JMenu1", "JMenu2"),
    )
    ScrollableExample {
        DemoSection("Vertical menu bar in a split pane") {
            JSplitPane(
                first = {
                    Column(
                        Modifier
                            .fillMaxHeight()
                            .background(look.colors.menuBarBackground)
                            .padding(4.dp),
                        verticalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        menus.forEach { (title, items) ->
                            Column(Modifier.fillMaxWidth()) {
                                Row(
                                    Modifier
                                        .fillMaxWidth()
                                        .height(26.dp)
                                        .background(if (open == title) look.colors.menuSelectionBackground else Color.Transparent)
                                        .clickable { open = if (open == title) null else title }
                                        .padding(horizontal = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                                ) {
                                    Box(Modifier.size(12.dp).background(if (title == "error") look.colors.error else look.colors.info))
                                    JLabel(title, Modifier.weight(1f), fontSize = 11.sp)
                                    if (items.isNotEmpty()) JLabel(if (open == title) "▾" else "▸", fontSize = 9.sp)
                                }
                                if (open == title && items.isNotEmpty()) {
                                    Column(Modifier.padding(start = 24.dp)) {
                                        items.forEach { item ->
                                            Box(
                                                Modifier
                                                    .fillMaxWidth()
                                                    .height(22.dp)
                                                    .clickable {
                                                        status = "$title > $item"
                                                        open = null
                                                    },
                                                contentAlignment = Alignment.CenterStart,
                                            ) { JLabel(item, fontSize = 11.sp) }
                                        }
                                    }
                                }
                            }
                        }
                    }
                },
                second = {
                    JScrollPane(Modifier.fillMaxSize(), border = null) {
                        JTree(
                            remember {
                                JTreeNode(
                                    "root",
                                    listOf(JTreeNode("Chapter 1"), JTreeNode("Chapter 2")),
                                )
                            },
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth().height(220.dp),
                dividerLocation = 0.42f,
            )
            HintText("A BoxLayout Y_AXIS menu bar stacks menus vertically; the popup opens to the right of each top-level menu.")
        }
        OutputBox(status)
    }
}

// ---------------------------------------------------------------------------
// 19. VerticalNavigationMenu
// ---------------------------------------------------------------------------

@Composable
fun VerticalNavigationMenuTip() {
    val root = remember {
        JTreeNode(
            "root",
            listOf(
                JTreeNode("1. Introduction"),
                JTreeNode("2. Chapter", listOf(JTreeNode("2.1. Section"), JTreeNode("2.2. Section"), JTreeNode("2.3. Section"))),
                JTreeNode(
                    "3. Chapter",
                    listOf(
                        JTreeNode("3.1. Section"),
                        JTreeNode("3.2. Section"),
                        JTreeNode("3.3. Section"),
                        JTreeNode("3.4. Section"),
                    ),
                ),
            ),
        )
    }
    var selected by remember { mutableStateOf(root.children.first()) }
    val expanded = remember {
        setOf(root, root.children[1], root.children[2])
    }
    ScrollableExample {
        DemoSection("Tree selection drives the content area") {
            JSplitPane(
                first = {
                    JScrollPane(Modifier.fillMaxSize(), border = null) {
                        JTree(
                            root = root,
                            selected = selected,
                            onSelectionChange = { selected = it },
                            expandedNodes = expanded,
                        )
                    }
                },
                second = {
                    Box(
                        Modifier.fillMaxSize().padding(12.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            JLabel("Card: ${selected.label}", fontSize = 14.sp)
                            JLabel("Selected from the whole-row navigation tree.", fontSize = 11.sp)
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().height(230.dp),
                dividerLocation = 0.45f,
            )
            HintText("Selecting a tree row swaps a CardLayout-style content card; rows use whole-width selection.")
        }
        OutputBox("Showing: ${selected.label}")
    }
}

// ---------------------------------------------------------------------------
// 20. VerticalProgressBarRotateText
// ---------------------------------------------------------------------------

@Composable
fun VerticalProgressBarRotateTextTip() {
    val scope = rememberCoroutineScope()
    var value by remember { mutableIntStateOf(0) }
    var running by remember { mutableStateOf(false) }
    var job by remember { mutableStateOf<Job?>(null) }
    ScrollableExample {
        DemoSection("Rotated vs horizontal progress text") {
            DemoRow(horizontalArrangement = Arrangement.spacedBy(26.dp)) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    G25VerticalBar(value, rotateText = true)
                    JLabel("rotateText=true", fontSize = 9.sp)
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    G25VerticalBar(value, rotateText = false)
                    JLabel("rotateText=false", fontSize = 9.sp)
                }
                JProgressBar(
                    value,
                    Modifier.width(30.dp).height(150.dp),
                    0,
                    100,
                    orientation = SwingOrientation.Vertical,
                    stringPainted = true,
                )
            }
            DemoRow {
                JButton("Test", {
                    if (!running) {
                        job = scope.launch {
                            try {
                                running = true
                                value = 0
                                while (value < 100) {
                                    delay(40)
                                    value += 4
                                }
                            } finally {
                                running = false
                            }
                        }
                    }
                }, enabled = !running)
                JButton("reset", {
                    job?.cancel()
                    value = 0
                }, enabled = !running)
                JSlider(value, { value = it }, Modifier.width(180.dp))
            }
            HintText("Nimbus rotates a vertical progress string by default; the UIDefaults override ProgressBar.rotateText=false keeps it horizontal.")
        }
        OutputBox("progress=$value% running=$running")
    }
}

// ---------------------------------------------------------------------------
// 21. VerticalRulesTable
// ---------------------------------------------------------------------------

@Composable
fun VerticalRulesTableTip() {
    val rows = listOf(
        listOf("1", "33", "5", "7"),
        listOf("2", "35", "6", "11"),
        listOf("3", "34", "7", "12"),
        listOf("4", "35", "8", "9"),
    )
    var vertical by remember { mutableStateOf(false) }
    var horizontal by remember { mutableStateOf(false) }
    ScrollableExample {
        DemoSection("Table with explicit vertical rules") {
            DemoRow {
                JCheckBox("showVerticalLines", vertical, { vertical = it })
                JCheckBox("showHorizontalLines", horizontal, { horizontal = it })
            }
            JScrollPane(Modifier.fillMaxWidth().height(150.dp), border = null) {
                JTable(
                    columns = listOf("A1", "B1", "A2", "B2").map { JTableColumn(it) },
                    rows = rows,
                    showVerticalLines = vertical,
                    showHorizontalLines = horizontal,
                )
            }
            HintText("With cell spacing removed, vertical rules can be painted for every column; an even column count can also get a middle double rule.")
        }
        OutputBox("vertical=$vertical horizontal=$horizontal")
    }
}

// ---------------------------------------------------------------------------
// 22. VerticalTitledBorder
// ---------------------------------------------------------------------------

@Composable
fun VerticalTitledBorderTip() {
    val tree = remember { JTreeNode("root", listOf(JTreeNode("node 1"), JTreeNode("node 2"))) }
    ScrollableExample {
        DemoSection("Standard TitledBorder") {
            JPanel(modifier = Modifier.fillMaxWidth(), border = SwingBorder.Titled("TitledBorder 1234567890")) {
                JScrollPane(Modifier.fillMaxWidth().height(110.dp), border = null) { JTree(tree) }
            }
        }
        G25VerticalTitledPanel("VerticalTitledBorder 1234567890") {
            JScrollPane(Modifier.fillMaxSize(), border = null) { JTree(tree) }
        }
        JPanel(modifier = Modifier.fillMaxWidth(), border = SwingBorder.Titled("TitledBorder")) {
            G25VerticalTitledPanel("VerticalTitledBorder") {
                JScrollPane(Modifier.fillMaxSize(), border = null) { JTree(tree) }
            }
        }
        HintText("The title label is rotated -90 degrees and centred on the left border line, with an opaque background hiding the line behind it.")
    }
}

// ---------------------------------------------------------------------------
// 23. ViewportBorderBounds
// ---------------------------------------------------------------------------

@Composable
fun ViewportBorderBoundsTip() {
    var neverHorizontal by remember { mutableStateOf(true) }
    val scrollState = androidx.compose.foundation.rememberScrollState()
    val scope = androidx.compose.runtime.rememberCoroutineScope()
    val longLine = "A very long HTML-style line that does not wrap and needs horizontal scrolling; " +
        "the viewport border bounds feed the right-edge fade. " +
        "Scroll to the end to make the shadow disappear."
    ScrollableExample {
        DemoSection("Viewport border bounds and edge fade") {
            JCheckBox("HORIZONTAL_SCROLLBAR_NEVER", neverHorizontal, { neverHorizontal = it })
            Box(Modifier.fillMaxWidth().height(160.dp)) {
                JScrollPane(
                    Modifier.fillMaxSize(),
                    horizontalScrollBarPolicy = if (neverHorizontal) SwingScrollBarPolicy.Never else SwingScrollBarPolicy.AsNeeded,
                    border = null,
                    horizontalScrollState = scrollState,
                ) {
                    Box(Modifier.width(620.dp).height(150.dp).padding(6.dp)) {
                        JLabel(longLine, fontSize = 12.sp, maxLines = 8)
                    }
                }
                if (scrollState.canScrollForward) {
                    Box(
                        Modifier
                            .align(Alignment.CenterEnd)
                            .width(14.dp)
                            .fillMaxHeight()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color.Transparent, Color.Black.copy(alpha = 0.22f)),
                                ),
                            ),
                    )
                }
            }
            DemoRow {
                JButton("scroll to end", {
                    scope.launch { scrollState.scrollTo(scrollState.maxValue) }
                })
                JButton("scroll to start", {
                    scope.launch { scrollState.scrollTo(0) }
                })
            }
            HintText("getViewportBorderBounds() drives the shadow width; when value + extent reaches maximum the right fade is omitted.")
        }
        OutputBox("horizontal policy=${if (neverHorizontal) "NEVER" else "AS_NEEDED"} / canScrollForward=${scrollState.canScrollForward}")
    }
}

// ---------------------------------------------------------------------------
// 24. VolumeDial
// ---------------------------------------------------------------------------

@Composable
fun VolumeDialTip() {
    var value by remember { mutableIntStateOf(3) }
    ScrollableExample {
        DemoSection("Dial and slider share one model") {
            JSlider(
                value,
                { value = it },
                Modifier.fillMaxWidth(),
                0,
                10,
                paintTicks = true,
                paintLabels = true,
                majorTickSpacing = 1,
            )
            G25VolumeDial(value, { value = it })
            HintText("Drag the dial: the value is clamped to the 270-degree arc and snapped to one of eleven LED ticks; the slider stays in sync.")
        }
        OutputBox("VOLUME=$value")
    }
}

// ---------------------------------------------------------------------------
// 25. VolumeSlider
// ---------------------------------------------------------------------------

@Composable
fun VolumeSliderTip() {
    var triangle by remember { mutableIntStateOf(0) }
    var labelled by remember { mutableIntStateOf(30) }
    ScrollableExample {
        DemoSection("TriangleSliderUI") {
            G25TriangleSlider(triangle, { triangle = it })
            JLabel("value=$triangle", fontSize = 11.sp, color = Color(0xFF2E7D32))
        }
        DemoSection("HorizontalLabelColor") {
            JSlider(
                labelled,
                { labelled = it },
                Modifier.fillMaxWidth(),
                0,
                100,
                paintTicks = true,
                paintLabels = true,
                majorTickSpacing = 10,
                minorTickSpacing = 5,
                labelTable = (0..100 step 10).associateWith { it.toString() },
            )
            JLabel("green labels / value=$labelled", fontSize = 11.sp, color = Color(0xFF2E7D32))
            HintText("The custom track paints a gradient fill and a right triangle; the second slider demonstrates custom label foreground colours.")
        }
        OutputBox("triangle=$triangle labelled=$labelled")
    }
}

// ---------------------------------------------------------------------------
// 26. W3CLengthUnits
// ---------------------------------------------------------------------------

@Composable
fun W3CLengthUnitsTip() {
    var w3c by remember { mutableStateOf(true) }
    val base = 14f
    val rows = listOf(
        Triple("number", "font-size: 14", 14f),
        Triple("pt", "font-size: 14pt", if (w3c) 10.5f else 14f),
        Triple("em", "font-size: 1.2em", base * 1.2f),
        Triple("percentage", "font-size: 120%", base * 1.2f),
    )
    ScrollableExample {
        DemoSection("CSS length units in JEditorPane") {
            JCheckBox("JEditorPane.W3C_LENGTH_UNITS", w3c, { w3c = it })
            rows.forEach { (name, rule, size) ->
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    JLabel("h3.$name", fontSize = 10.sp, color = LocalSwingLookAndFeel.current.colors.disabledForeground)
                    JLabel(rule, fontSize = size.sp, maxLines = 1)
                }
            }
            HintText("With W3C units a pt is 1/72 inch (about 0.75px at 96dpi); 14pt therefore renders smaller than the legacy mapping.")
        }
        OutputBox("W3C_LENGTH_UNITS=$w3c / 14pt -> ${if (w3c) "10.5" else "14"}sp")
    }
}

// ---------------------------------------------------------------------------
// 27. WaitCursor
// ---------------------------------------------------------------------------

@Composable
fun WaitCursorTip() {
    val look = LocalSwingLookAndFeel.current
    val scope = rememberCoroutineScope()
    var busy by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("Idle") }
    var fieldText by remember { mutableStateOf("TextField & ToolTip") }
    ScrollableExample {
        DemoSection("Locking glass pane / wait cursor") {
            DemoRow {
                JButton("Button & Mnemonic", { status = "button clicked"; })
                JTextField(fieldText, { fieldText = it; status = "typing: $it" }, Modifier.width(170.dp), placeholder = "ToolTip")
            }
            Box(Modifier.fillMaxWidth().height(90.dp).border(1.dp, look.colors.border)) {
                Box(Modifier.fillMaxSize().padding(10.dp), contentAlignment = Alignment.Center) {
                    JButton("Stop 5sec", {
                        if (!busy) {
                            busy = true
                            status = "Glass pane visible - wait cursor"
                            scope.launch {
                                delay(2000)
                                busy = false
                                status = "Done"
                            }
                        }
                    }, enabled = !busy)
                }
                if (busy) {
                    Box(
                        Modifier
                            .matchParentSize()
                            .background(Color.Black.copy(alpha = 0.12f))
                            .clickable { },
                        contentAlignment = Alignment.Center,
                    ) {
                        JLabel("⏳ Wait cursor - input blocked", fontSize = 11.sp)
                    }
                }
            }
            HintText("A locking glass pane shows the wait cursor and swallows input; this compact demo uses a timed overlay instead of a 5s worker.")
        }
        OutputBox(status)
    }
}

// ---------------------------------------------------------------------------
// 28. WatchingDirectoryTable
// ---------------------------------------------------------------------------

@Composable
fun WatchingDirectoryTableTip() {
    var rows by remember {
        mutableStateOf(
            listOf(
                Triple(0, "first.tmp", "/tmp/first.tmp"),
                Triple(1, "second.tmp", "/tmp/second.tmp"),
            ),
        )
    }
    var counter by remember { mutableIntStateOf(2) }
    var selectedRow by remember { mutableStateOf<Int?>(null) }
    var log by remember { mutableStateOf("register: /tmp") }
    ScrollableExample {
        DemoSection("Directory contents table") {
            DemoRow {
                JButton("createTempFile", {
                    val newRow = Triple(counter, "_${counter}.tmp", "/tmp/_${counter}.tmp")
                    rows = rows + newRow
                    log += "\nENTRY_CREATE: ${newRow.third}"
                    counter += 1
                })
                JButton("delete selected", {
                    val index = selectedRow
                    if (index != null && index in rows.indices) {
                        val row = rows[index]
                        rows = rows.filterIndexed { i, _ -> i != index }
                        selectedRow = null
                        log += "\nENTRY_DELETE: ${row.third}"
                    }
                }, enabled = selectedRow != null)
            }
            JScrollPane(Modifier.fillMaxWidth().height(150.dp), border = null) {
                JTable(
                    columns = listOf(JTableColumn("No.", width = 50.dp), JTableColumn("Name", width = 120.dp), JTableColumn("Full Path")),
                    rows = rows.map { listOf(it.first.toString(), it.second, it.third) },
                    selectedRow = selectedRow,
                    onSelectedRowChange = { selectedRow = it },
                )
            }
            JTextArea(log, {}, Modifier.fillMaxWidth().height(80.dp), editable = false, rows = 3, lineWrap = false)
            HintText("A real WatchService registers /tmp and updates this model on ENTRY_CREATE/DELETE; the buttons replay those events here.")
        }
        OutputBox("rows=${rows.size} selected=${selectedRow?.let { rows.getOrNull(it)?.second } ?: "none"}")
    }
}

// ---------------------------------------------------------------------------
// 29. WavyLineSeparator
// ---------------------------------------------------------------------------

@Composable
fun WavyLineSeparatorTip() {
    var amplitude by remember { mutableIntStateOf(3) }
    var text by remember { mutableStateOf("**********") }
    var checked by remember { mutableStateOf(true) }
    ScrollableExample {
        DemoSection("Wavy separators") {
            LabeledRow("Amplitude:") {
                JSlider(amplitude, { amplitude = it }, Modifier.width(180.dp), 0, 8)
                JLabel("$amplitude")
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                JLabel("JLabel")
                G25WavyLine(false, amplitude.toFloat(), Modifier.width(160.dp).height(12.dp))
                JTextField(text, { text = it }, Modifier.width(130.dp))
            }
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                JCheckBox("JCheckBox", checked, { checked = it })
                G25WavyLine(false, amplitude.toFloat(), Modifier.width(260.dp).height(12.dp))
                JLabel("JLabel: 12345678901234567890")
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                JLabel("vertical")
                G25WavyLine(true, amplitude.toFloat(), Modifier.width(12.dp).height(60.dp))
                JLabel("wave")
            }
            HintText("The separator paints a repeating sine wave; the upstream icon draws one period at a time, here a continuous Path is used.")
        }
        OutputBox("amplitude=$amplitude")
    }
}

// ---------------------------------------------------------------------------
// 30. WeeklyScheduleCalendar
// ---------------------------------------------------------------------------

@Composable
fun WeeklyScheduleCalendarTip() {
    val look = LocalSwingLookAndFeel.current
    val today = remember { Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date }
    val dayNames = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
    var centerToday by remember { mutableStateOf(true) }
    val todayIndex = if (centerToday) 3 else today.dayOfWeek.ordinal
    val dates = remember(today, todayIndex) {
        val start = today.minus(todayIndex, DateTimeUnit.DAY)
        List(7) { index -> start.plus(index, DateTimeUnit.DAY) }
    }
    var selected by remember(centerToday) { mutableIntStateOf(todayIndex) }
    ScrollableExample {
        DemoSection("Weekly schedule tabs") {
            JCheckBox("Center Today", centerToday, { centerToday = it })
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                dates.forEachIndexed { index, date ->
                    Column(
                        Modifier
                            .weight(1f)
                            .background(if (index == selected) look.colors.tabSelectedBackground else look.colors.tabBackground)
                            .border(1.dp, if (index == selected) look.colors.accent else look.colors.tabBorder)
                            .clickable { selected = index }
                            .padding(vertical = 4.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                    ) {
                        JLabel(dayNames[date.dayOfWeek.ordinal], fontSize = 10.sp)
                        JLabel("${date.day}", fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Box(
                            Modifier
                                .padding(top = 2.dp)
                                .size(6.dp)
                                .background(if (index == todayIndex) Color(0xFFFF6B6B) else Color.Transparent),
                        )
                    }
                }
            }
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(110.dp)
                    .background(look.colors.fieldBackground)
                    .border(1.dp, look.colors.border)
                    .padding(8.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    JLabel("Schedule for ${dates[selected]}", fontSize = 12.sp)
                    listOf("09:00  Standup", "11:00  Design review", "15:30  Pairing session").forEach {
                        JLabel(it, fontSize = 11.sp, color = look.colors.fieldForeground)
                    }
                }
            }
            HintText("Center Today shows three days on either side of today. Clear it to see the week starting on Monday.")
        }
        OutputBox("selected=${dates[selected]} / today=$today")
    }
}

// ---------------------------------------------------------------------------
// 31. WheelCombo
// ---------------------------------------------------------------------------

@Composable
fun WheelComboTip() {
    val look = LocalSwingLookAndFeel.current
    val items = listOf("111111", "22222222", "3333333333", "444444444444", "5555555", "66666666666", "77777777", "88888888888")
    var wheelIndex by remember { mutableIntStateOf(0) }
    var normalIndex by remember { mutableIntStateOf(0) }
    var focused by remember { mutableStateOf(false) }
    val focusRequester = remember { FocusRequester() }
    ScrollableExample {
        DemoSection("Mouse wheel changes only a focused combo") {
            LabeledRow("Wheel:") {
                Box(
                    Modifier
                        .width(190.dp)
                        .height(28.dp)
                        .background(look.colors.fieldBackground)
                        .border(1.dp, if (focused) look.colors.fieldFocusedBorder else look.colors.fieldBorder)
                        .onFocusChanged { focused = it.isFocused }
                        .focusRequester(focusRequester)
                        .focusable()
                        .clickable { focusRequester.requestFocus() }
                        .pointerInput(items.size, wheelIndex, focused) {
                            awaitPointerEventScope {
                                while (true) {
                                    val event = awaitPointerEvent()
                                    if (event.type == PointerEventType.Scroll && focused) {
                                        val delta = event.changes.firstOrNull()?.scrollDelta?.y ?: 0f
                                        if (delta != 0f) {
                                            wheelIndex = (wheelIndex + if (delta > 0f) 1 else -1)
                                                .coerceIn(0, items.lastIndex)
                                        }
                                        event.changes.forEach { it.consume() }
                                    }
                                }
                            }
                        }
                        .padding(horizontal = 6.dp),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    JLabel(items[wheelIndex], fontSize = 11.sp)
                }
            }
            LabeledRow("Normal:") { JComboBox(items, normalIndex, { normalIndex = it }, Modifier.width(190.dp)) }
            HintText("The wheel combo listens for scroll events only while focused (click it first); the normal combo does not handle the wheel.")
        }
        OutputBox("wheel=${items[wheelIndex]} normal=${items[normalIndex]} focused=$focused")
    }
}

// ---------------------------------------------------------------------------
// 32. WheelTimePicker
// ---------------------------------------------------------------------------

@Composable
fun WheelTimePickerTip() {
    val hours = (0..23).map { it.toString().padStart(2, '0') }
    val minutes = (0..59).map { it.toString().padStart(2, '0') }
    var hour by remember { mutableIntStateOf(9) }
    var minute by remember { mutableIntStateOf(41) }
    var applied by remember { mutableStateOf("09:41") }
    var open by remember { mutableStateOf(false) }
    ScrollableExample {
        DemoSection("Time picker with drum-roll columns") {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                JLabel("Select time:")
                Box(
                    Modifier
                        .width(100.dp)
                        .height(28.dp)
                        .background(LocalSwingLookAndFeel.current.colors.fieldBackground)
                        .border(1.dp, LocalSwingLookAndFeel.current.colors.fieldBorder)
                        .padding(horizontal = 6.dp),
                    contentAlignment = Alignment.CenterStart,
                ) { JLabel(applied, fontSize = 12.sp) }
                JButton("▾", { open = !open }, minWidth = 30.dp)
            }
            if (open) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                    G25WheelColumn("Hour", hours, hour, { hour = it })
                    G25WheelColumn("Minute", minutes, minute, { minute = it })
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        JButton("OK", {
                            applied = "${hour.toString().padStart(2, '0')}:${minute.toString().padStart(2, '0')}"
                            open = false
                        })
                        JButton("Reset", {
                            hour = 9
                            minute = 41
                        })
                    }
                }
            }
            HintText("Scroll the wheel over a column, click a visible row, or use the arrows; OK writes HH:mm back to the field.")
        }
        OutputBox("field=$applied picker=${hours[hour]}:${minutes[minute]}")
    }
}

// ---------------------------------------------------------------------------
// 33. WhitespaceMark
// ---------------------------------------------------------------------------

@Composable
fun WhitespaceMarkTip() {
    val look = LocalSwingLookAndFeel.current
    var text by remember {
        mutableStateOf(
            "123456789012\nbbb2\u3000\u3000\u30001 3 ccc3\n\u300000000\u300012345 \n\u3000\u3000日本語\u3000\n1\taaa\n12\taaa",
        )
    }
    val preview = buildAnnotatedString {
        text.forEach { c ->
            when (c) {
                '\t' -> withStyle(SpanStyle(color = look.colors.accent)) { append("→") }
                '\u3000' -> withStyle(SpanStyle(color = look.colors.disabledForeground)) { append("□") }
                else -> append(c)
            }
        }
    }
    ScrollableExample {
        DemoSection("Whitespace marks") {
            JTextArea(text, { text = it }, Modifier.fillMaxWidth().height(110.dp), lineWrap = false, rows = 4)
            Box(
                Modifier
                    .fillMaxWidth()
                    .background(look.colors.fieldBackground)
                    .border(1.dp, look.colors.fieldBorder)
                    .padding(6.dp),
            ) {
                BasicText(
                    preview,
                    style = TextStyle(
                        fontFamily = FontFamily.Monospace,
                        fontSize = 11.sp,
                        color = look.colors.fieldForeground,
                    ),
                )
            }
            HintText("The rendered view substitutes a dashed ideographic-space mark and a tab arrow for invisible characters.")
        }
        OutputBox("tabs=${text.count { it == '\t' }} ideographic spaces=${text.count { it == '\u3000' }}")
    }
}

// ---------------------------------------------------------------------------
// 34. WholeLineHighlightPainter
// ---------------------------------------------------------------------------

@Composable
fun WholeLineHighlightPainterTip() {
    val look = LocalSwingLookAndFeel.current
    val text = "WholeLineHighlightPainter\n\n123432543543\nselected line fills to the right edge\n"
    var selectedLine by remember { mutableIntStateOf(0) }
    var painter by remember { mutableStateOf("WholeLine") }
    var focused by remember { mutableStateOf(true) }
    val lines = text.split("\n")
    val fraction = when (painter) {
        "Default" -> 0.45f
        "Paragraph" -> 0.8f
        else -> 1f
    }
    ScrollableExample {
        DemoSection("Selection painters") {
            DemoRow {
                listOf("Default", "Paragraph", "WholeLine").forEach {
                    JRadioButton(it, painter == it, { on -> if (on) painter = it })
                }
                JCheckBox("focused", focused, { focused = it })
            }
            Box(
                Modifier
                    .fillMaxWidth()
                    .background(look.colors.fieldBackground)
                    .border(1.dp, if (focused) look.colors.fieldBorder else look.colors.border)
                    .padding(4.dp),
            ) {
                Column {
                    lines.forEachIndexed { index, line ->
                        Box(Modifier.fillMaxWidth().clickable { selectedLine = index }) {
                            if (index == selectedLine) {
                                Box(
                                    Modifier
                                        .fillMaxWidth(fraction)
                                        .height(19.dp)
                                        .background(
                                            if (focused) Color(0xAAACDDFF) else Color(0xEEEEEEEE),
                                        ),
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                BasicText(
                                    line.ifEmpty { " " },
                                    style = TextStyle(
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 12.sp,
                                        color = look.colors.fieldForeground,
                                    ),
                                )
                                if (painter != "Default" && line.isNotEmpty()) {
                                    JLabel("¶", fontSize = 11.sp, color = look.colors.disabledForeground)
                                }
                            }
                        }
                    }
                }
            }
            HintText("Click a line to select it: Default highlights a short range, Paragraph widens line-break views, WholeLine extends to the component's right edge.")
        }
        OutputBox("painter=$painter line=${selectedLine + 1} focused=$focused")
    }
}

// ---------------------------------------------------------------------------
// 35. WholeRowSelectableTree
// ---------------------------------------------------------------------------

@Composable
fun WholeRowSelectableTreeTip() {
    val look = LocalSwingLookAndFeel.current
    var expanded by remember { mutableStateOf(setOf("root", "2. Chapter", "3. Chapter")) }
    var selected by remember { mutableStateOf("2. Chapter") }
    var wholeRow by remember { mutableStateOf(true) }
    val flat = mutableListOf<Pair<G25RowNode, Int>>()
    g25FlattenTree(g25RowTree, 0, expanded, flat)
    ScrollableExample {
        DemoSection("Click anywhere on the row to select") {
            JCheckBox("Whole row selection", wholeRow, { wholeRow = it })
            Column(Modifier.fillMaxWidth().border(1.dp, look.colors.border)) {
                flat.forEach { (node, depth) ->
                    val isSelected = selected == node.label
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .background(if (wholeRow && isSelected) look.colors.selectionBackground else Color.Transparent)
                            .clickable { selected = node.label }
                            .padding(vertical = 3.dp, horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Spacer(Modifier.width((depth * 16).dp))
                        if (node.children.isNotEmpty()) {
                            Box(
                                Modifier.width(16.dp).clickable {
                                    expanded = if (node.label in expanded) expanded - node.label else expanded + node.label
                                },
                                contentAlignment = Alignment.Center,
                            ) {
                                JLabel(if (node.label in expanded) "▼" else "▶", fontSize = 9.sp)
                            }
                        } else {
                            Spacer(Modifier.width(16.dp))
                        }
                        Box(
                            Modifier.background(
                                if (!wholeRow && isSelected) look.colors.selectionBackground else Color.Transparent,
                            ),
                        ) {
                            JLabel(
                                node.label,
                                fontSize = 11.sp,
                                color = if (isSelected) look.colors.selectionForeground else look.colors.foreground,
                            )
                        }
                    }
                }
            }
            HintText("A custom TreeUI converts clicks in the empty part of a row to the node centre; toggle the option to compare label-only selection.")
        }
        OutputBox("selected=$selected wholeRow=$wholeRow")
    }
}

// ---------------------------------------------------------------------------
// 36. WindowAncestor
// ---------------------------------------------------------------------------

@Composable
fun WindowAncestorTip() {
    var status by remember { mutableStateOf("Click a button to inspect its window ancestor") }
    ScrollableExample {
        DemoSection("SwingUtilities#getWindowAncestor") {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                G25FrameCard("frame1", Modifier.weight(1f)) {
                    JButton("show frame title", {
                        status = "parentFrame.getTitle(): frame1"
                    })
                }
                G25FrameCard("frame2", Modifier.weight(1f)) {
                    JButton("show frame title", {
                        status = "parentFrame.getTitle(): frame2"
                    })
                }
            }
            HintText("Each button walks up to its parent window and reports that window's title; the two cards model the two frames.")
        }
        OutputBox(status)
    }
}

// ---------------------------------------------------------------------------
// 37. WindowClosing
// ---------------------------------------------------------------------------

@Composable
fun WindowClosingTip() {
    var saved by remember { mutableStateOf("JFrame Conditional Close Test") }
    var text by remember { mutableStateOf(saved) }
    val dirty = text != saved
    var open by remember { mutableStateOf(true) }
    var dialog by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("Saved state; closing would dispose immediately") }
    ScrollableExample {
        DemoSection("Conditional window close") {
            if (!open) {
                JButton("Reopen document", { text = saved; open = true })
                return@DemoSection
            }
            JTextArea(text, {
                text = it
                status = "Document changed; title shows *"
            }, Modifier.fillMaxWidth().height(110.dp), rows = 4, lineWrap = true)
            DemoRow {
                JButton("exit", {
                    if (dirty) {
                        dialog = true
                    } else {
                        open = false
                        status = "Document saved; frame.dispose()"
                    }
                })
                JButton("save", {
                    saved = text
                    status = "Saved; title restored"
                }, enabled = dirty)
                JLabel(if (dirty) "* unsaved" else "saved", fontSize = 11.sp)
            }
            HintText("A DO_NOTHING_ON_CLOSE frame delegates windowClosing to the save handler; save clears the asterisk and enables the exit path.")
        }
        OutputBox(status)
        if (dialog) {
            JOptionPane(
                visible = true,
                message = "Save changes before closing? Select No to discard them or Cancel to keep editing.",
                onResult = { selection, _ ->
                    status = when (selection) {
                        cn.enaium.swing.components.JOptionPaneSelection.Yes -> {
                            saved = text
                            open = false
                            "Yes: saved & dispose()"
                        }
                        cn.enaium.swing.components.JOptionPaneSelection.No -> {
                            text = saved
                            open = false
                            "No: changes discarded and document closed"
                        }
                        cn.enaium.swing.components.JOptionPaneSelection.Cancel -> "Cancel: continue"
                        else -> "Dialog closed"
                    }
                    dialog = false
                },
                title = "Exit Options",
                messageType = JOptionPaneMessageType.Information,
                optionType = JOptionPaneOptionType.YesNoCancel,
            )
        }
    }
}

// ---------------------------------------------------------------------------
// 38. WindowClosingAction
// ---------------------------------------------------------------------------

@Composable
fun WindowClosingActionTip() {
    var requestExit by remember { mutableStateOf(false) }
    var open by remember { mutableStateOf(true) }
    var popupOpen by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("Exit action is available in the menu, popup and toolbar") }
    fun exitAction(source: String) {
        status = "$source: ExitAction invoked"
        requestExit = true
    }
    val entries = listOf(
        JMenuItemModel.Action("Open(sample)", { status = "Open(sample)" }),
        JMenuItemModel.Action("Save(sample)", { status = "Save(sample)" }),
        JMenuItemModel.Separator,
        JMenuItemModel.Action("Exit", { exitAction("popup") }),
    )
    ScrollableExample {
        DemoSection("ExitAction dispatches WINDOW_CLOSING") {
            if (!open) {
                JButton("Reopen window", { open = true; status = "Window opened" })
                return@DemoSection
            }
            JMenuBar(
                menus = listOf(
                    JMenuModel(
                        "File",
                        listOf(
                            JMenuItemModel.Action("Open(sample)", { status = "Open(sample)" }),
                            JMenuItemModel.Action("Save(sample)", { status = "Save(sample)" }),
                            JMenuItemModel.Separator,
                            JMenuItemModel.Action("Exit", { exitAction("menu") }),
                        ),
                    ),
                ),
            )
            Box(Modifier.fillMaxWidth()) {
                Column(Modifier.fillMaxWidth()) {
                    JToolBar {
                        JLabel("Floatable JToolBar:", fontSize = 11.sp)
                        Spacer(Modifier.width(10.dp))
                        JButton("Exit", { exitAction("toolbar") })
                    }
                    DemoRow {
                        JButton("Open component popup", { popupOpen = true })
                        JLabel("A JPopupMenu holds the same Exit action.", fontSize = 11.sp)
                    }
                }
                JPopupMenu(
                    entries = entries,
                    visible = popupOpen,
                    onDismissRequest = { popupOpen = false },
                    offset = IntOffset(0, 130),
                    minWidth = 150.dp,
                )
            }
            HintText("The action finds its root through the unwrapped parent (popup, toolbar, or menu) and then dispatches WINDOW_CLOSING.")
        }
        OutputBox(status)
        if (requestExit) {
            JOptionPane(
                visible = true,
                message = "Exit via the shared ExitAction?",
                onResult = { selection, _ ->
                    status = when (selection) {
                        cn.enaium.swing.components.JOptionPaneSelection.Yes -> {
                            open = false
                            "Window closed"
                        }
                        cn.enaium.swing.components.JOptionPaneSelection.No -> "Exit cancelled"
                        else -> "Exit dialog closed"
                    }
                    requestExit = false
                },
                title = "Exit",
                messageType = JOptionPaneMessageType.Question,
                optionType = JOptionPaneOptionType.YesNo,
            )
        }
    }
}

// ---------------------------------------------------------------------------
// 39. WindowDecorationStyle
// ---------------------------------------------------------------------------

@Composable
fun WindowDecorationStyleTip() {
    var open by remember { mutableStateOf(true) }
    var status by remember { mutableStateOf("Internal frame is showing") }
    ScrollableExample {
        DemoSection("Window decoration style") {
            DemoRow {
                JButton("show frame", { open = true; status = "Internal frame restored" }, enabled = !open)
                JButton("close", { open = false; status = "Close button pressed - frame hidden" }, enabled = open)
            }
            JDesktopPane(Modifier.fillMaxWidth().height(240.dp)) {
                if (open) {
                    JInternalFrame(
                        title = "WindowDecorationStyle",
                        modifier = Modifier.offset(14.dp, 14.dp),
                        closable = true,
                        resizable = true,
                        onClose = {
                            open = false
                            status = "JInternalFrame closed"
                        },
                    ) {
                        Column(Modifier.padding(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            JMenuBar(menus = listOf(JMenuModel("LookAndFeel", listOf(JMenuItemModel.Action("Metal", { status = "LookAndFeel > Metal" })))))
                            JScrollPane(Modifier.fillMaxWidth().height(120.dp), border = null) {
                                JTree(remember { JTreeNode("root", listOf(JTreeNode("leaf 1"), JTreeNode("leaf 2"))) })
                            }
                            JButton("close", { open = false; status = "Close button pressed" })
                        }
                    }
                }
            }
            HintText("JRootPane.PLAIN_DIALOG supplies a title bar and close box for an undecorated frame; JInternalFrame exposes the same decoration style in-page.")
        }
        OutputBox(status)
    }
}

// ---------------------------------------------------------------------------
// 40. WindowOpacity
// ---------------------------------------------------------------------------

@Composable
fun WindowOpacityTip() {
    val look = LocalSwingLookAndFeel.current
    var alpha by remember { mutableIntStateOf(70) }
    var pattern by remember { mutableIntStateOf(0) }
    var fieldText by remember { mutableStateOf("JTextField") }
    val patterns = listOf("Color(.5f, .8f, .5f, .5f)", "CheckerTexturePaint", "ImageTexturePaint")
    val alphaFraction = alpha / 100f
    ScrollableExample {
        DemoSection("Translucent window backgrounds") {
            DemoRow {
                JComboBox(patterns, pattern, { pattern = it }, Modifier.width(230.dp))
                JLabel("opacity=$alpha%", fontSize = 11.sp)
            }
            JSlider(alpha, { alpha = it }, Modifier.fillMaxWidth(), 10, 100)
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(130.dp)
                    .border(1.dp, look.colors.windowBorder)
                    .drawBehind {
                        if (pattern == 1) {
                            val cell = 12.dp.toPx()
                            var y = 0f
                            var row = 0
                            while (y < size.height) {
                                var x = 0f
                                var col = 0
                                while (x < size.width) {
                                    if ((row + col) % 2 == 0) {
                                        drawRect(
                                            Color(0xFF32C896).copy(alpha = alphaFraction),
                                            topLeft = Offset(x, y),
                                            size = Size(cell, cell),
                                        )
                                    }
                                    x += cell
                                    col += 1
                                }
                                y += cell
                                row += 1
                            }
                        } else if (pattern == 2) {
                            drawRect(Color(0xFF406080).copy(alpha = alphaFraction), size = size)
                            var i = 0
                            while (i < 14) {
                                val offset = i * 20.dp.toPx()
                                drawLine(
                                    Color.White.copy(alpha = alphaFraction * 0.4f),
                                    Offset(offset, 0f),
                                    Offset(offset - size.height, size.height),
                                    strokeWidth = 3.dp.toPx(),
                                )
                                i += 1
                            }
                        } else {
                            drawRect(Color(0.5f, 0.8f, 0.5f).copy(alpha = alphaFraction), size = size)
                        }
                    },
            ) {
                Row(
                    Modifier.fillMaxSize().padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    JLabel("JLabel:")
                    JTextField(fieldText, { fieldText = it }, Modifier.width(130.dp))
                    JButton("JButton", { fieldText = "JButton clicked" })
                }
            }
            HintText("A translucent frame background is modelled with an alpha colour or a texture; transparent windows need translucency-capable graphics.")
        }
        OutputBox("pattern=${patterns[pattern]} opacity=$alpha%")
    }
}
