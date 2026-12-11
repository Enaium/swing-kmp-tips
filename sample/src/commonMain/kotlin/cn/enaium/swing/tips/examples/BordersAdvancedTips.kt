package cn.enaium.swing.tips.examples

import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import cn.enaium.swing.SwingBorder
import cn.enaium.swing.components.JButton
import cn.enaium.swing.components.JCheckBox
import cn.enaium.swing.components.JComboBox
import cn.enaium.swing.components.JLabel
import cn.enaium.swing.components.JPanel
import cn.enaium.swing.components.JSlider
import cn.enaium.swing.components.JTextField
import cn.enaium.swing.theme.LocalSwingLookAndFeel
import cn.enaium.swing.tips.gallery.DemoRow
import cn.enaium.swing.tips.gallery.DemoSection
import cn.enaium.swing.tips.gallery.HintText
import cn.enaium.swing.tips.gallery.LabeledRow
import cn.enaium.swing.tips.gallery.OutputBox
import cn.enaium.swing.tips.gallery.ScrollableExample

/** A small centred "background image" mark used by the centring demo. */
private fun DrawScope.drawCentredMark(color: Color, cx: Float, cy: Float, markSize: Float) {
    val half = markSize / 2f
    drawCircle(color.copy(alpha = 0.18f), markSize * 0.72f, Offset(cx, cy))
    drawRoundRect(
        color = color.copy(alpha = 0.65f),
        topLeft = Offset(cx - half, cy - half),
        size = Size(markSize, markSize),
        cornerRadius = CornerRadius(markSize * 0.18f),
        style = Stroke((1.5f + markSize * 0.01f)),
    )
    drawCircle(color, markSize * 0.12f, Offset(cx, cy))
}

/** A frame drawn inside the given draw scope, strokes centred on the edges. */
private fun DrawScope.drawFrame(color: Color, strokeWidth: Float) {
    val half = strokeWidth / 2f
    drawRect(
        color = color,
        topLeft = Offset(half, half),
        size = Size(
            (size.width - strokeWidth).coerceAtLeast(0.5f),
            (size.height - strokeWidth).coerceAtLeast(0.5f),
        ),
        style = Stroke(strokeWidth),
    )
}

@Composable
fun CustomBevelBorderTip() {
    var raised by remember { mutableStateOf(true) }
    var thickness by remember { mutableIntStateOf(3) }
    val look = LocalSwingLookAndFeel.current
    val colors = look.colors
    ScrollableExample {
        DemoSection("Custom bevel colours and width") {
            DemoRow {
                JCheckBox("Raised", raised, { raised = it })
                JLabel(if (raised) "highlight on top-left" else "shadow on top-left")
            }
            LabeledRow("Bevel width:") {
                JSlider(thickness, { thickness = it }, Modifier.width(240.dp), min = 1, max = 14)
            }
            Box(Modifier.fillMaxWidth().height(120.dp)) {
                Canvas(Modifier.fillMaxSize()) {
                    drawRect(colors.fieldBackground)
                    val t = thickness.dp.toPx()
                    val half = t / 2f
                    val topColor = if (raised) colors.controlHighlight else colors.controlDarkShadow
                    val bottomColor = if (raised) colors.controlDarkShadow else colors.controlHighlight
                    drawLine(topColor, Offset(0f, half), Offset(size.width, half), t)
                    drawLine(topColor, Offset(half, 0f), Offset(half, size.height), t)
                    drawLine(bottomColor, Offset(0f, size.height - half), Offset(size.width, size.height - half), t)
                    drawLine(bottomColor, Offset(size.width - half, 0f), Offset(size.width - half, size.height), t)
                    val inset = t * 1.5f
                    if (inset * 2f < size.minDimension) {
                        drawRect(
                            color = (if (raised) colors.controlShadow else colors.controlHighlight).copy(alpha = 0.8f),
                            topLeft = Offset(inset, inset),
                            size = Size(size.width - inset * 2f, size.height - inset * 2f),
                            style = Stroke((t / 2f).coerceAtLeast(1f)),
                        )
                    }
                }
                JLabel("CustomBevelBorder", Modifier.align(Alignment.Center))
            }
            JPanel(
                modifier = Modifier.fillMaxWidth().height(46.dp),
                border = SwingBorder.Bevel(raised),
            ) {
                JLabel("SwingBorder.Bevel(raised = $raised)", Modifier.align(Alignment.Center))
            }
            HintText("The original CustomBevelBorder lets you replace the highlight and shadow colours; here the slider varies the bevel width and the checkbox flips the light direction.")
        }
    }
}

@Composable
fun PlaqueBorderTip() {
    var tone by remember { mutableIntStateOf(0) }
    var thickness by remember { mutableIntStateOf(7) }
    var polished by remember { mutableStateOf(true) }
    val look = LocalSwingLookAndFeel.current
    val palettes = listOf(
        Triple(Color(0xFFD9B45B), Color(0xFFF6E7B2), Color(0xFF7A5C1E)),
        Triple(Color(0xFFC7CDD6), Color(0xFFFFFFFF), Color(0xFF6D7787)),
        Triple(Color(0xFF7FA8D8), Color(0xFFD5E4F7), Color(0xFF375780)),
    )
    val (base, light, dark) = palettes[tone]
    ScrollableExample {
        DemoSection("Plaque border") {
            LabeledRow("Metal:") {
                JComboBox(
                    items = listOf("gold", "silver", "blue"),
                    selectedIndex = tone,
                    onSelectedIndexChange = { tone = it },
                    modifier = Modifier.width(140.dp),
                )
            }
            LabeledRow("Frame width:") {
                JSlider(thickness, { thickness = it }, Modifier.width(240.dp), min = 2, max = 16)
            }
            JCheckBox("Polished gradient", polished, { polished = it })
            Box(Modifier.fillMaxWidth().height(150.dp)) {
                Canvas(Modifier.fillMaxSize()) {
                    val t = thickness.dp.toPx()
                    if (polished) {
                        drawRect(Brush.verticalGradient(listOf(light, base, dark)))
                    } else {
                        drawRect(base)
                    }
                    val half = t / 2f
                    drawLine(light, Offset(0f, half), Offset(size.width, half), t)
                    drawLine(light, Offset(half, 0f), Offset(half, size.height), t)
                    drawLine(dark, Offset(0f, size.height - half), Offset(size.width, size.height - half), t)
                    drawLine(dark, Offset(size.width - half, 0f), Offset(size.width - half, size.height), t)
                    drawRect(dark, style = Stroke(1.dp.toPx()))
                    val inset = t + 7.dp.toPx()
                    if (inset * 2f < size.minDimension) {
                        drawRect(
                            color = light.copy(alpha = 0.8f),
                            topLeft = Offset(inset, inset),
                            size = Size(size.width - inset * 2f, size.height - inset * 2f),
                            style = Stroke(1.dp.toPx()),
                        )
                    }
                }
                JLabel("PLAQUE", Modifier.align(Alignment.Center), color = dark)
            }
            HintText("The original PlaqueBorder stacks a thin outer frame with a bevelled inner plate; width, metal and polish are adjustable here.")
        }
    }
}

@Composable
fun GlowingBorderTip() {
    var intensity by remember { mutableIntStateOf(60) }
    var animated by remember { mutableStateOf(true) }
    var glowIndex by remember { mutableIntStateOf(0) }
    val look = LocalSwingLookAndFeel.current
    val glowColors = listOf(look.colors.accent, Color(0xFF2E9E5B), Color(0xFF8E44AD))
    val transition = rememberInfiniteTransition(label = "glow")
    val pulse by transition.animateFloat(
        initialValue = 0.55f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "glow-pulse",
    )
    val glowColor = glowColors[glowIndex]
    val strength = if (animated) pulse else 1f
    ScrollableExample {
        DemoSection("Glowing border") {
            LabeledRow("Glow radius:") {
                JSlider(intensity, { intensity = it }, Modifier.width(240.dp), min = 0, max = 100)
            }
            DemoRow {
                JCheckBox("Animate pulse", animated, { animated = it })
                JComboBox(
                    items = listOf("accent", "green", "violet"),
                    selectedIndex = glowIndex,
                    onSelectedIndexChange = { glowIndex = it },
                    modifier = Modifier.width(120.dp),
                )
            }
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(150.dp)
                    .drawBehind {
                        drawRect(look.colors.fieldBackground)
                        val spread = (2f + intensity / 100f * 22f).dp.toPx()
                        val layers = 10
                        for (layer in 0 until layers) {
                            val fraction = layer / (layers - 1f)
                            val inset = 1.dp.toPx() + spread * fraction
                            val alpha = (0.19f * (1f - fraction) + 0.025f) * strength
                            drawRoundRect(
                                color = glowColor.copy(alpha = alpha.coerceIn(0f, 1f)),
                                topLeft = Offset(inset, inset),
                                size = Size(
                                    (size.width - inset * 2f).coerceAtLeast(1f),
                                    (size.height - inset * 2f).coerceAtLeast(1f),
                                ),
                                cornerRadius = CornerRadius(10.dp.toPx()),
                                style = Stroke((1.5f + fraction * 3f).dp.toPx()),
                            )
                        }
                        val inner = spread + 3.dp.toPx()
                        drawRoundRect(
                            color = look.colors.panelBackground,
                            topLeft = Offset(inner, inner),
                            size = Size(
                                (size.width - inner * 2f).coerceAtLeast(1f),
                                (size.height - inner * 2f).coerceAtLeast(1f),
                            ),
                            cornerRadius = CornerRadius(8.dp.toPx()),
                        )
                        drawRoundRect(
                            color = glowColor.copy(alpha = 0.9f),
                            topLeft = Offset(inner, inner),
                            size = Size(
                                (size.width - inner * 2f).coerceAtLeast(1f),
                                (size.height - inner * 2f).coerceAtLeast(1f),
                            ),
                            cornerRadius = CornerRadius(8.dp.toPx()),
                            style = Stroke(1.5.dp.toPx()),
                        )
                    },
            ) {
                JLabel("GlowingBorder", Modifier.align(Alignment.Center), color = glowColor)
            }
            HintText("The original GlowingBorder paints several translucent outlines that fade outward and can pulse; the slider controls the glow spread and the checkbox freezes the animation.")
        }
    }
}

@Composable
fun ComponentTitledBorderTip() {
    var enabled by remember { mutableStateOf(true) }
    var clicks by remember { mutableIntStateOf(0) }
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("Component-titled border") {
            Box(Modifier.fillMaxWidth()) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp)
                        .height(130.dp)
                        .border(1.dp, look.colors.border)
                        .padding(20.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        JLabel(if (enabled) "The component title is checked." else "The component title is unchecked.")
                        JButton(
                            text = "Click me",
                            onClick = { clicks++ },
                            enabled = enabled,
                        )
                    }
                }
                Box(
                    Modifier
                        .offset(x = 12.dp)
                        .background(look.colors.panelBackground)
                        .padding(horizontal = 4.dp),
                ) {
                    JCheckBox("Live title", enabled, { enabled = it })
                }
            }
            HintText("The original ComponentTitledBorder places a real component, usually a JCheckBox, in the border title line; unchecking it also disables the bordered content.")
        }
        OutputBox("Content clicks: $clicks")
    }
}

@Composable
fun EditableTitledBorderTip() {
    var title by remember { mutableStateOf("Editable title") }
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("Editable titled border") {
            LabeledRow("Border title:") {
                JTextField(title, { title = it }, Modifier.width(260.dp))
            }
            DemoRow {
                JButton("Reset", { title = "Editable title" })
                JButton("Clear", { title = "" })
            }
            JPanel(
                modifier = Modifier.fillMaxWidth().height(120.dp),
                border = SwingBorder.Titled(title.ifBlank { "(empty)" }),
            ) {
                JLabel(
                    text = "The title line follows the text field.",
                    modifier = Modifier.align(Alignment.Center),
                    color = look.colors.foreground,
                )
            }
            HintText("The original EditableTitledBorder edits its title in place after a double click; this version binds the same title state to a JTextField.")
        }
    }
}

@Composable
fun IconTitledBorderTip() {
    var shape by remember { mutableIntStateOf(0) }
    var iconSize by remember { mutableIntStateOf(16) }
    var showIcon by remember { mutableStateOf(true) }
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("Icon in the title line") {
            DemoRow {
                JComboBox(
                    items = listOf("circle", "diamond", "ring"),
                    selectedIndex = shape,
                    onSelectedIndexChange = { shape = it },
                    modifier = Modifier.width(140.dp),
                )
                JCheckBox("Show icon", showIcon, { showIcon = it })
            }
            LabeledRow("Icon size:") {
                JSlider(iconSize, { iconSize = it }, Modifier.width(220.dp), min = 8, max = 28)
            }
            Box(Modifier.fillMaxWidth()) {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .padding(top = 14.dp)
                        .height(120.dp)
                        .border(1.dp, look.colors.border)
                        .padding(18.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    JLabel("A titled border whose title starts with an icon.")
                }
                Row(
                    modifier = Modifier
                        .offset(x = 12.dp)
                        .background(look.colors.panelBackground)
                        .padding(horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                ) {
                    if (showIcon) {
                        Canvas(Modifier.size(iconSize.dp)) {
                            when (shape) {
                                0 -> drawCircle(look.colors.accent, size.minDimension / 2f)
                                1 -> {
                                    val path = Path().apply {
                                        moveTo(size.width / 2f, 0f)
                                        lineTo(size.width, size.height / 2f)
                                        lineTo(size.width / 2f, size.height)
                                        lineTo(0f, size.height / 2f)
                                        close()
                                    }
                                    drawPath(path, look.colors.accent)
                                }

                                else -> drawCircle(
                                    color = look.colors.accent,
                                    radius = size.minDimension / 2f - 1.5.dp.toPx(),
                                    style = Stroke(2.dp.toPx()),
                                )
                            }
                        }
                    }
                    JLabel("Icon title")
                }
            }
            HintText("The original IconTitledBorder renders an icon before the title text; here the shape, size and visibility of the icon are live.")
        }
    }
}

@Composable
fun CentredBackgroundBorderTip() {
    var scale by remember { mutableIntStateOf(100) }
    var tile by remember { mutableStateOf(false) }
    var borderWidth by remember { mutableIntStateOf(2) }
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("Centred versus tiled background") {
            LabeledRow("Image scale:") {
                JSlider(scale, { scale = it }, Modifier.width(240.dp), min = 40, max = 160)
            }
            LabeledRow("Border width:") {
                JSlider(borderWidth, { borderWidth = it }, Modifier.width(240.dp), min = 1, max = 8)
            }
            JCheckBox("Tile instead of centring", tile, { tile = it })
            Canvas(Modifier.fillMaxWidth().height(190.dp)) {
                drawRect(look.colors.fieldBackground)
                val mark = 40.dp.toPx() * scale / 100f
                if (tile) {
                    val step = mark + 20.dp.toPx()
                    var y = step / 2f
                    while (y < size.height) {
                        var x = step / 2f
                        while (x < size.width) {
                            drawCentredMark(look.colors.accent, x, y, mark)
                            x += step
                        }
                        y += step
                    }
                } else {
                    drawCentredMark(look.colors.accent, size.width / 2f, size.height / 2f, mark)
                }
                drawFrame(look.colors.border, borderWidth.dp.toPx())
            }
            HintText("CentredBackgroundBorder keeps its image at natural size in the middle of the component instead of stretching it; scaling and tiling are adjustable here.")
        }
    }
}

@Composable
fun BorderSeparatorTip() {
    var vertical by remember { mutableStateOf(false) }
    var thickness by remember { mutableIntStateOf(4) }
    var style by remember { mutableIntStateOf(0) }
    val look = LocalSwingLookAndFeel.current
    val styleNames = listOf("line", "etched", "raised")
    ScrollableExample {
        DemoSection("Border used as a separator") {
            DemoRow {
                JCheckBox("Vertical separator", vertical, { vertical = it })
                JComboBox(
                    items = styleNames,
                    selectedIndex = style,
                    onSelectedIndexChange = { style = it },
                    modifier = Modifier.width(130.dp),
                )
            }
            LabeledRow("Separator size:") {
                JSlider(thickness, { thickness = it }, Modifier.width(240.dp), min = 1, max = 12)
            }
            val separatorModifier = if (vertical) {
                Modifier.width(thickness.dp).height(100.dp)
            } else {
                Modifier.fillMaxWidth().height(thickness.dp)
            }.drawBehind {
                when (style) {
                    0 -> drawRect(look.colors.border)
                    1 -> {
                        drawRect(look.colors.controlDarkShadow)
                        val line = 1.dp.toPx().coerceAtMost(size.minDimension / 2f)
                        if (vertical) {
                            drawLine(
                                look.colors.controlHighlight,
                                Offset(size.width - line / 2f, 0f),
                                Offset(size.width - line / 2f, size.height),
                                line,
                            )
                        } else {
                            drawLine(
                                look.colors.controlHighlight,
                                Offset(0f, size.height - line / 2f),
                                Offset(size.width, size.height - line / 2f),
                                line,
                            )
                        }
                    }

                    else -> {
                        val line = 1.dp.toPx()
                        if (vertical) {
                            drawLine(look.colors.controlHighlight, Offset(line / 2f, 0f), Offset(line / 2f, size.height), line)
                            drawLine(look.colors.controlDarkShadow, Offset(size.width - line / 2f, 0f), Offset(size.width - line / 2f, size.height), line)
                        } else {
                            drawLine(look.colors.controlHighlight, Offset(0f, line / 2f), Offset(size.width, line / 2f), line)
                            drawLine(look.colors.controlDarkShadow, Offset(0f, size.height - line / 2f), Offset(size.width, size.height - line / 2f), line)
                        }
                    }
                }
            }
            if (vertical) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(0.dp)) {
                    JPanel(Modifier.weight(1f).height(100.dp), background = look.colors.fieldBackground) {
                        JLabel("Left", Modifier.align(Alignment.Center))
                    }
                    Box(separatorModifier)
                    JPanel(Modifier.weight(1f).height(100.dp), background = look.colors.fieldBackground) {
                        JLabel("Right", Modifier.align(Alignment.Center))
                    }
                }
            } else {
                Column(Modifier.fillMaxWidth()) {
                    JPanel(Modifier.fillMaxWidth().height(64.dp), background = look.colors.fieldBackground) {
                        JLabel("Above", Modifier.align(Alignment.Center))
                    }
                    Box(separatorModifier)
                    JPanel(Modifier.fillMaxWidth().height(64.dp), background = look.colors.fieldBackground) {
                        JLabel("Below", Modifier.align(Alignment.Center))
                    }
                }
            }
            HintText("BorderSeparator reuses a border as a spacer: the line/etched/raised style, orientation and size all change the separation.")
        }
    }
}

@Composable
fun BorderPaintedFlatTip() {
    var flat by remember { mutableStateOf(true) }
    var thickness by remember { mutableIntStateOf(2) }
    var clicks by remember { mutableIntStateOf(0) }
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("Flat button border") {
            DemoRow {
                JCheckBox("borderPaintedFlat", flat, { flat = it })
                JLabel(if (flat) "single flat outline" else "bevelled outline")
            }
            LabeledRow("Border width:") {
                JSlider(thickness, { thickness = it }, Modifier.width(240.dp), min = 1, max = 6)
            }
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(90.dp)
                    .background(look.colors.panelBackground)
                    .drawBehind {
                        val t = thickness.dp.toPx()
                        if (flat) {
                            drawFrame(look.colors.controlDarkShadow, t)
                        } else {
                            val half = t / 2f
                            drawLine(look.colors.controlHighlight, Offset(0f, half), Offset(size.width, half), t)
                            drawLine(look.colors.controlHighlight, Offset(half, 0f), Offset(half, size.height), t)
                            drawLine(look.colors.controlDarkShadow, Offset(0f, size.height - half), Offset(size.width, size.height - half), t)
                            drawLine(look.colors.controlDarkShadow, Offset(size.width - half, 0f), Offset(size.width - half, size.height), t)
                        }
                    },
                contentAlignment = Alignment.Center,
            ) {
                JButton("Flat border button", { clicks++ })
            }
            HintText("BorderPaintedFlat draws one flat line around a button instead of the usual highlight/shadow pair; toggle it and change the stroke width.")
        }
        OutputBox("Button clicks: $clicks")
    }
}

@Composable
fun OverlapBorderPaintLayerTip() {
    var overlap by remember { mutableStateOf(true) }
    var thickness by remember { mutableIntStateOf(12) }
    var colorIndex by remember { mutableIntStateOf(0) }
    val look = LocalSwingLookAndFeel.current
    val borderColors = listOf(
        look.colors.accent,
        Color(0xFFB03A2E),
        Color(0xFF1F618D),
    )
    val borderColor = borderColors[colorIndex].copy(alpha = 0.85f)
    ScrollableExample {
        DemoSection("Border painted over the content") {
            DemoRow {
                JCheckBox("Paint border last", overlap, { overlap = it })
                JComboBox(
                    items = listOf("accent", "brick", "ocean"),
                    selectedIndex = colorIndex,
                    onSelectedIndexChange = { colorIndex = it },
                    modifier = Modifier.width(130.dp),
                )
            }
            LabeledRow("Border thickness:") {
                JSlider(thickness, { thickness = it }, Modifier.width(240.dp), min = 2, max = 28)
            }
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .drawWithContent {
                        val stroke = thickness.dp.toPx()
                        if (!overlap) drawFrame(borderColor, stroke)
                        drawContent()
                        if (overlap) drawFrame(borderColor, stroke)
                    },
            ) {
                Canvas(
                    Modifier
                        .fillMaxSize()
                        .padding(if (overlap) 0.dp else thickness.dp),
                ) {
                    drawRect(look.colors.fieldBackground)
                    val stripe = 16.dp.toPx()
                    var x = -size.height
                    while (x < size.width) {
                        drawLine(
                            color = look.colors.accent.copy(alpha = 0.16f),
                            start = Offset(x, 0f),
                            end = Offset(x + size.height, size.height),
                            strokeWidth = 8.dp.toPx(),
                        )
                        x += stripe
                    }
                }
                JLabel(
                    text = if (overlap) "Border painted after the content" else "Border painted before the content",
                    modifier = Modifier.align(Alignment.Center),
                )
            }
            HintText("OverlapBorderPaintLayer paints the border at the end of the component's paint pass, so it covers the content edge; unchecking paints it first and insets the content.")
        }
    }
}
