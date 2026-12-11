package cn.enaium.swing.tips.examples

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cn.enaium.swing.SwingBorder
import cn.enaium.swing.components.Icon
import cn.enaium.swing.components.JButton
import cn.enaium.swing.components.JCheckBox
import cn.enaium.swing.components.JColorChooser
import cn.enaium.swing.components.JComboBox
import cn.enaium.swing.components.JLabel
import cn.enaium.swing.components.JMenuItemModel
import cn.enaium.swing.components.JPanel
import cn.enaium.swing.components.JPopupMenu
import cn.enaium.swing.components.JProgressBar
import cn.enaium.swing.components.JSlider
import cn.enaium.swing.components.JTextField
import cn.enaium.swing.theme.LocalSwingLookAndFeel
import cn.enaium.swing.tips.gallery.ColorSwatch
import cn.enaium.swing.tips.gallery.DemoRow
import cn.enaium.swing.tips.gallery.DemoSection
import cn.enaium.swing.tips.gallery.HintText
import cn.enaium.swing.tips.gallery.OutputBox
import cn.enaium.swing.tips.gallery.ScrollableExample
import cn.enaium.swing.tips.gallery.toHexRgb
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun ColorChooserPanelTip() {
    var color by remember { mutableStateOf(Color(0xFF3B82F6)) }
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("Embedded colour chooser") {
            JColorChooser(color = color, onColorChange = { color = it })
            DemoRow {
                ColorSwatch(color, Modifier.width(52.dp).height(28.dp))
                JLabel("Selected ${color.toHexRgb()}")
                JLabel("edit the square, hue bar or a standard swatch", color = look.colors.disabledForeground)
            }
            HintText("JColorChooser reports every edit immediately; the caller owns the current colour.")
        }
        OutputBox("Current colour: ${color.toHexRgb()}", emphasis = true)
    }
}

@Composable
fun ColorChooserPreviewTextTip() {
    var color by remember { mutableStateOf(Color(0xFFE11D48)) }
    var text by remember { mutableStateOf("Preview my colours live") }
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("Preview text") {
            JColorChooser(color = color, onColorChange = { color = it })
            JTextField(
                value = text,
                onValueChange = { text = it },
                modifier = Modifier.width(320.dp),
                placeholder = "Preview text",
            )
            JPanel(
                modifier = Modifier.fillMaxWidth(),
                background = look.colors.fieldBackground,
                border = SwingBorder.Line(look.colors.fieldBorder),
            ) {
                JLabel(
                    text = text.ifEmpty { " " },
                    modifier = Modifier.padding(10.dp),
                    color = color,
                    fontSize = 20.sp,
                )
            }
            HintText("The chooser updates the preview label while the text field controls its content.")
        }
    }
}

@Composable
fun ColorChooserRgbaHexCodeTip() {
    var color by remember { mutableStateOf(Color(0x803B82F6)) }
    var hex by remember { mutableStateOf(rgbaHex(color)) }
    ScrollableExample {
        DemoSection("RGBA hex codes") {
            JColorChooser(
                color = color,
                onColorChange = {
                    color = it
                    hex = rgbaHex(it)
                },
                showAlpha = true,
            )
            JTextField(
                value = hex,
                onValueChange = { input ->
                    hex = input
                    parseHexColor(input)?.let { color = it }
                },
                modifier = Modifier.width(180.dp),
                placeholder = "#RRGGBBAA",
            )
            DemoRow {
                ColorSwatch(color, Modifier.width(52.dp).height(28.dp))
                JLabel("Alpha ${(color.alpha * 255f).roundToInt()} / 255")
            }
            HintText("Both #RRGGBB and #RRGGBBAA are accepted; the alpha bar edits the same colour.")
        }
        OutputBox("Hex: ${rgbaHex(color)}")
    }
}

@Composable
fun ColorChooserSwatchSizeTip() {
    var color by remember { mutableStateOf(Color(0xFF0EA5E9)) }
    var swatchSize by remember { mutableIntStateOf(26) }
    val palette = remember {
        listOf(
            Color(0xFF0EA5E9),
            Color(0xFF22C55E),
            Color(0xFFEAB308),
            Color(0xFFF97316),
            Color(0xFFEF4444),
            Color(0xFF8B5CF6),
        )
    }
    ScrollableExample {
        DemoSection("Swatch size") {
            JColorChooser(color = color, onColorChange = { color = it })
            JLabel("Custom swatch size: ${swatchSize}dp")
            JSlider(
                value = swatchSize,
                onValueChange = { swatchSize = it },
                modifier = Modifier.width(260.dp),
                min = 18,
                max = 44,
            )
            DemoRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                palette.forEach { swatch ->
                    Box(Modifier.size(swatchSize.dp).clickable { color = swatch }) {
                        ColorSwatch(swatch, Modifier.fillMaxSize())
                    }
                }
            }
            HintText("Standard chooser swatches stay fixed; this strip shows the same colours at a chosen size.")
        }
        OutputBox("Selected: ${color.toHexRgb()}")
    }
}

@Composable
fun ColorComboBoxTip() {
    val entries = remember {
        listOf(
            "Ocean" to Color(0xFF2563EB),
            "Forest" to Color(0xFF15803D),
            "Sunset" to Color(0xFFEA580C),
            "Rose" to Color(0xFFE11D48),
            "Violet" to Color(0xFF7C3AED),
        )
    }
    var selected by remember { mutableIntStateOf(0) }
    val current = entries[selected].second
    ScrollableExample {
        DemoSection("Colour combo box") {
            DemoRow {
                JComboBox(
                    items = entries.map { it.first },
                    selectedIndex = selected,
                    onSelectedIndexChange = { selected = it },
                    modifier = Modifier.width(200.dp),
                )
                ColorSwatch(current, Modifier.width(52.dp).height(28.dp))
            }
            JLabel(entries[selected].first, color = current, fontSize = 18.sp)
            HintText("The combo stores labels; the selected entry supplies the preview colour.")
        }
        OutputBox("Selected: ${entries[selected].first}  ${current.toHexRgb()}")
    }
}

@Composable
fun ColorPickerTip() {
    var red by remember { mutableIntStateOf(59) }
    var green by remember { mutableIntStateOf(130) }
    var blue by remember { mutableIntStateOf(246) }
    val picked = Color(red, green, blue)
    ScrollableExample {
        DemoSection("RGB channel picker") {
            ColorChannelRow("Red", red, { red = it }, Color(0xFFEF4444))
            ColorChannelRow("Green", green, { green = it }, Color(0xFF22C55E))
            ColorChannelRow("Blue", blue, { blue = it }, Color(0xFF3B82F6))
            DemoRow {
                ColorSwatch(picked, Modifier.width(88.dp).height(48.dp))
                JLabel("RGB($red, $green, $blue)", fontSize = 14.sp)
                JLabel(picked.toHexRgb())
            }
            HintText("Three sliders drive the channels directly, which is the core of a colour picker.")
        }
        OutputBox("Picked: ${picked.toHexRgb()}", emphasis = true)
    }
}

@Composable
fun CheckBoxColorTip() {
    var checked by remember { mutableStateOf(true) }
    var accent by remember { mutableStateOf(Color(0xFF16A34A)) }
    val palette = remember {
        listOf(
            Color(0xFF16A34A),
            Color(0xFF2563EB),
            Color(0xFFEA580C),
            Color(0xFFDB2777),
            Color(0xFF111827),
        )
    }
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("Coloured check box") {
            Row(
                modifier = Modifier.clickable { checked = !checked }.padding(4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Canvas(Modifier.size(20.dp)) {
                    val borderWidth = 1.5.dp.toPx()
                    drawRoundRect(
                        color = accent,
                        topLeft = Offset(borderWidth / 2f, borderWidth / 2f),
                        size = Size(size.width - borderWidth, size.height - borderWidth),
                        cornerRadius = CornerRadius(4.dp.toPx()),
                        style = Stroke(borderWidth),
                    )
                    if (checked) {
                        val check = Path().apply {
                            moveTo(size.width * 0.22f, size.height * 0.52f)
                            lineTo(size.width * 0.42f, size.height * 0.72f)
                            lineTo(size.width * 0.80f, size.height * 0.28f)
                        }
                        drawPath(
                            path = check,
                            color = accent,
                            style = Stroke(2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round),
                        )
                    }
                }
                BasicText(
                    text = "A check box painted with the chosen accent",
                    style = TextStyle(
                        color = look.colors.foreground,
                        fontSize = look.metrics.fontSize,
                        fontFamily = look.metrics.fontFamily,
                        fontWeight = look.metrics.fontWeight,
                    ),
                )
            }
            DemoRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                palette.forEach { swatch ->
                    Box(Modifier.size(28.dp).clickable { accent = swatch }) {
                        ColorSwatch(swatch, Modifier.fillMaxSize())
                    }
                }
            }
            HintText("The indicator and tick are painted, so their colour is independent of the look and feel.")
        }
        OutputBox("Checked: $checked   Accent: ${accent.toHexRgb()}")
    }
}

@Composable
fun MenuArrowIconTip() {
    var arrowSize by remember { mutableIntStateOf(10) }
    var filled by remember { mutableStateOf(true) }
    var open by remember { mutableStateOf(false) }
    val color = LocalSwingLookAndFeel.current.colors.foreground
    val arrow = remember(color, filled) { GlyphPainter(SampleGlyph.ArrowDown, color, filled) }
    ScrollableExample {
        DemoSection("Menu arrow icon") {
            Box {
                JButton(
                    text = {
                        Icon(painter = arrow, modifier = Modifier.size(arrowSize.dp))
                        JLabel("File")
                    },
                    onClick = { open = !open },
                    minWidth = 120.dp,
                )
                JPopupMenu(
                    entries = listOf(
                        JMenuItemModel.Action("New", { open = false }),
                        JMenuItemModel.Action("Open", { open = false }),
                        JMenuItemModel.Separator,
                        JMenuItemModel.Action("Exit", { open = false }),
                    ),
                    visible = open,
                    onDismissRequest = { open = false },
                    offset = IntOffset(0, 28),
                    minWidth = 150.dp,
                )
            }
            DemoRow {
                JLabel("Arrow size", Modifier.width(80.dp))
                JSlider(
                    value = arrowSize,
                    onValueChange = { arrowSize = it },
                    modifier = Modifier.width(180.dp),
                    min = 6,
                    max = 18,
                )
                JCheckBox("Filled triangle", filled, { filled = it })
            }
            HintText("The affordance is a Painter supplied to JButton instead of a platform arrow.")
        }
    }
}

@Composable
fun IconComboBoxTip() {
    val glyphs = remember {
        listOf(SampleGlyph.Circle, SampleGlyph.Square, SampleGlyph.Triangle, SampleGlyph.Star)
    }
    var selected by remember { mutableIntStateOf(0) }
    var open by remember { mutableStateOf(false) }
    val color = LocalSwingLookAndFeel.current.colors.foreground
    val painters = remember(color) { glyphs.map { GlyphPainter(it, color) } }
    ScrollableExample {
        DemoSection("Icons in a combo box") {
            Box(Modifier.width(220.dp)) {
                JButton(
                    text = {
                        Icon(painter = painters[selected], modifier = Modifier.size(16.dp))
                        JLabel(glyphs[selected].label)
                    },
                    onClick = { open = !open },
                    minWidth = 220.dp,
                    horizontalAlignment = Alignment.Start,
                )
                JPopupMenu(
                    entries = glyphs.mapIndexed { index, glyph ->
                        JMenuItemModel.Action(
                            text = glyph.label,
                            onClick = {
                                selected = index
                                open = false
                            },
                            icon = painters[index],
                        )
                    },
                    visible = open,
                    onDismissRequest = { open = false },
                    offset = IntOffset(0, 30),
                    minWidth = 220.dp,
                )
            }
            HintText("Popup menu entries accept a Painter icon, reproducing an icon combo box.")
        }
        OutputBox("Selected icon: ${glyphs[selected].label}")
    }
}

@Composable
fun IconTextFieldTip() {
    val glyphs = remember { listOf(SampleGlyph.Search, SampleGlyph.Star, SampleGlyph.Circle) }
    var selected by remember { mutableIntStateOf(0) }
    var text by remember { mutableStateOf("") }
    var showClear by remember { mutableStateOf(true) }
    val color = LocalSwingLookAndFeel.current.colors.foreground
    val leading = remember(selected, color) { GlyphPainter(glyphs[selected], color) }
    ScrollableExample {
        DemoSection("Icon text field") {
            JTextField(
                value = text,
                onValueChange = { text = it },
                modifier = Modifier.width(300.dp),
                placeholder = "Search",
                leadingIcon = leading,
                showClearButton = showClear,
            )
            DemoRow {
                JComboBox(
                    items = glyphs.map { it.label },
                    selectedIndex = selected,
                    onSelectedIndexChange = { selected = it },
                    modifier = Modifier.width(180.dp),
                )
                JCheckBox("Clear button", showClear, { showClear = it })
            }
            HintText("JTextField accepts leading painters and the built-in clear affordance.")
        }
        OutputBox("Query: ${text.ifEmpty { "(empty)" }}")
    }
}

@Composable
fun ProgressStringAlignmentTip() {
    var value by remember { mutableIntStateOf(64) }
    var choice by remember { mutableIntStateOf(1) }
    val look = LocalSwingLookAndFeel.current
    val alignment: Alignment.Horizontal = when (choice) {
        0 -> Alignment.Start
        2 -> Alignment.End
        else -> Alignment.CenterHorizontally
    }
    ScrollableExample {
        DemoSection("Progress string alignment") {
            DemoRow {
                JComboBox(
                    items = listOf("Start", "Centre", "End"),
                    selectedIndex = choice,
                    onSelectedIndexChange = { choice = it },
                    modifier = Modifier.width(150.dp),
                )
                JSlider(
                    value = value,
                    onValueChange = { value = it },
                    modifier = Modifier.width(220.dp),
                )
            }
            Box(Modifier.fillMaxWidth().height(24.dp), contentAlignment = Alignment.Center) {
                JProgressBar(
                    value = value,
                    modifier = Modifier.fillMaxWidth().height(24.dp),
                    stringPainted = false,
                )
                JLabel(
                    text = "$value%",
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp),
                    horizontalAlignment = alignment,
                    color = look.colors.foreground,
                    fontSize = 12.sp,
                )
            }
            HintText("The bar paints only its track; a full-width label positions the progress string.")
        }
    }
}

@Composable
fun ClippedHtmlLabelTip() {
    var maxLines by remember { mutableIntStateOf(2) }
    var ellipsis by remember { mutableStateOf(true) }
    val html = remember {
        "<html><b>Clipped HTML label.</b> This sentence is intentionally long so the label " +
            "must decide how much of the markup to show inside its allocated width. It keeps " +
            "wrapping until the configured line limit is reached.</html>"
    }
    ScrollableExample {
        DemoSection("Clipped HTML label") {
            JLabel(
                text = html,
                modifier = Modifier.width(320.dp),
                maxLines = maxLines,
                overflow = if (ellipsis) TextOverflow.Ellipsis else TextOverflow.Clip,
            )
            DemoRow {
                JLabel("Max lines", Modifier.width(70.dp))
                JSlider(
                    value = maxLines,
                    onValueChange = { maxLines = it },
                    modifier = Modifier.width(150.dp),
                    min = 1,
                    max = 4,
                )
                JCheckBox("Show ellipsis", ellipsis, { ellipsis = it })
            }
            HintText("HTML markup is rendered first; maxLines and overflow then clip the result.")
        }
        OutputBox("maxLines = $maxLines, overflow = ${if (ellipsis) "Ellipsis" else "Clip"}")
    }
}

@Composable
fun CondensedFontLabelTip() {
    var condensation by remember { mutableIntStateOf(72) }
    val measurer = rememberTextMeasurer()
    val look = LocalSwingLookAndFeel.current
    val factor = condensation / 100f
    ScrollableExample {
        DemoSection("Condensed label text") {
            Canvas(Modifier.fillMaxWidth().height(44.dp)) {
                val layout = measurer.measure(
                    text = "Condensed typography without a condensed font file",
                    style = TextStyle(
                        color = look.colors.foreground,
                        fontSize = 24.sp,
                        fontFamily = FontFamily.SansSerif,
                        fontWeight = FontWeight.Medium,
                    ),
                    softWrap = false,
                    maxLines = 1,
                    density = this,
                )
                val top = ((size.height - layout.size.height) / 2f).coerceAtLeast(0f)
                scale(scaleX = factor, scaleY = 1f, pivot = Offset.Zero) {
                    drawText(layout, topLeft = Offset(0f, top))
                }
            }
            DemoRow {
                JLabel("Condense", Modifier.width(80.dp))
                JSlider(
                    value = condensation,
                    onValueChange = { condensation = it },
                    modifier = Modifier.width(240.dp),
                    min = 55,
                    max = 100,
                    paintTicks = true,
                    majorTickSpacing = 15,
                    paintLabels = true,
                    labelTable = mapOf(55 to "55%", 100 to "100%"),
                )
            }
            HintText("Horizontal glyph scaling condenses the face when no condensed variant is installed.")
        }
    }
}

@Composable
fun FontSilhouetteTip() {
    var text by remember { mutableStateOf("Silhouette") }
    var outline by remember { mutableStateOf(false) }
    var thickness by remember { mutableIntStateOf(2) }
    val measurer = rememberTextMeasurer()
    val look = LocalSwingLookAndFeel.current
    val density = LocalDensity.current
    val strokeWidth = with(density) { thickness.dp.toPx() }
    val silhouetteStyle = TextStyle(
        color = look.colors.foreground,
        fontSize = 56.sp,
        fontFamily = FontFamily.Serif,
        fontWeight = FontWeight.Bold,
        drawStyle = if (outline) Stroke(strokeWidth) else Fill,
    )
    ScrollableExample {
        DemoSection("Font silhouette") {
            JTextField(
                value = text,
                onValueChange = { text = it },
                modifier = Modifier.width(260.dp),
                placeholder = "Silhouette text",
            )
            Canvas(Modifier.fillMaxWidth().height(110.dp)) {
                val layout = measurer.measure(
                    text = text.ifEmpty { " " },
                    style = silhouetteStyle,
                    softWrap = false,
                    maxLines = 1,
                    density = this,
                )
                drawText(
                    textLayoutResult = layout,
                    topLeft = Offset(
                        x = ((size.width - layout.size.width) / 2f).coerceAtLeast(0f),
                        y = ((size.height - layout.size.height) / 2f).coerceAtLeast(0f),
                    ),
                )
            }
            DemoRow {
                JLabel("Stroke", Modifier.width(60.dp))
                JSlider(
                    value = thickness,
                    onValueChange = { thickness = it },
                    modifier = Modifier.width(180.dp),
                    min = 1,
                    max = 6,
                )
                JCheckBox("Outline glyphs", outline, { outline = it })
            }
            HintText("TextStyle.drawStyle paints filled glyphs or a stroke-only silhouette.")
        }
    }
}

@Composable
fun AutomaticallyResizeFontTip() {
    var text by remember { mutableStateOf("Fit to width") }
    var boxWidth by remember { mutableIntStateOf(260) }
    val measurer = rememberTextMeasurer()
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("Automatically resize font") {
            JTextField(
                value = text,
                onValueChange = { text = it },
                modifier = Modifier.width(300.dp),
                placeholder = "Text to fit",
            )
            DemoRow {
                JLabel("Box width", Modifier.width(80.dp))
                JSlider(
                    value = boxWidth,
                    onValueChange = { boxWidth = it },
                    modifier = Modifier.width(220.dp),
                    min = 120,
                    max = 420,
                )
            }
            Box(
                modifier = Modifier
                    .width(boxWidth.dp)
                    .height(64.dp)
                    .background(look.colors.fieldBackground)
                    .border(1.dp, look.colors.fieldBorder),
            ) {
                Canvas(Modifier.fillMaxWidth().height(64.dp).padding(8.dp)) {
                    var fontSize = 56
                    var layout = measureForWidth(measurer, text, fontSize, look.colors.foreground)
                    while (layout.size.width > size.width && fontSize > 8) {
                        fontSize -= 2
                        layout = measureForWidth(measurer, text, fontSize, look.colors.foreground)
                    }
                    drawText(
                        textLayoutResult = layout,
                        topLeft = Offset(
                            x = ((size.width - layout.size.width) / 2f).coerceAtLeast(0f),
                            y = ((size.height - layout.size.height) / 2f).coerceAtLeast(0f),
                        ),
                    )
                }
            }
            HintText("Font size shrinks until the measured text fits the box; no clipping is required.")
        }
        OutputBox("Box width: ${boxWidth}dp")
    }
}

@Composable
private fun ColorChannelRow(
    label: String,
    value: Int,
    onValueChange: (Int) -> Unit,
    tint: Color,
) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        JLabel(label, Modifier.width(52.dp), color = tint)
        JSlider(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.width(240.dp),
            max = 255,
        )
        JLabel(value.toString(), Modifier.width(34.dp))
    }
}

private fun measureForWidth(
    measurer: androidx.compose.ui.text.TextMeasurer,
    text: String,
    fontSize: Int,
    color: Color,
) =
    measurer.measure(
        text = text.ifEmpty { " " },
        style = TextStyle(
            color = color,
            fontSize = fontSize.sp,
            fontFamily = FontFamily.SansSerif,
            fontWeight = FontWeight.Bold,
        ),
        softWrap = false,
        maxLines = 1,
    )

private fun parseHexColor(input: String): Color? {
    val hex = input.trim().removePrefix("#")
    if (hex.length != 6 && hex.length != 8) return null
    if (!hex.all { it.isDigit() || it.lowercaseChar() in 'a'..'f' }) return null
    val rgb = hex.take(6).toLongOrNull(16) ?: return null
    val alpha = if (hex.length == 8) hex.substring(6).toLongOrNull(16) ?: return null else 0xFFL
    return Color((alpha shl 24) or rgb)
}

private fun rgbaHex(color: Color): String {
    val alpha = (color.alpha * 255f).roundToInt().coerceIn(0, 255)
        .toString(16)
        .uppercase()
        .padStart(2, '0')
    return color.toHexRgb() + alpha
}

private enum class SampleGlyph(val label: String) {
    Circle("Circle"),
    Square("Square"),
    Triangle("Triangle"),
    Star("Star"),
    Check("Check"),
    Search("Search"),
    ArrowDown("Down arrow"),
}

private class GlyphPainter(
    private val glyph: SampleGlyph,
    private val color: Color,
    private val filled: Boolean = true,
) : Painter() {
    override val intrinsicSize: Size = Size(16f, 16f)

    override fun DrawScope.onDraw() {
        val w = size.width
        val h = size.height
        val stroke = 1.5.dp.toPx()
        val inset = stroke / 2f
        val paintStyle = if (filled) Fill else Stroke(stroke)

        when (glyph) {
            SampleGlyph.Circle -> drawCircle(
                color = color,
                radius = (minOf(w, h) / 2f) - stroke,
                center = Offset(w / 2f, h / 2f),
                style = paintStyle,
            )

            SampleGlyph.Square -> drawRect(
                color = color,
                topLeft = Offset(inset, inset),
                size = Size(w - stroke, h - stroke),
                style = paintStyle,
            )

            SampleGlyph.Triangle -> drawPath(
                path = polygon(
                    listOf(
                        Offset(w * 0.5f, h * 0.12f),
                        Offset(w * 0.9f, h * 0.86f),
                        Offset(w * 0.1f, h * 0.86f),
                    ),
                ),
                color = color,
                style = paintStyle,
            )

            SampleGlyph.Star -> {
                val points = buildList {
                    val cx = w / 2f
                    val cy = h / 2f
                    val outer = (minOf(w, h) / 2f) - stroke
                    val inner = outer * 0.45f
                    repeat(10) { index ->
                        val radius = if (index % 2 == 0) outer else inner
                        val angle = -PI / 2.0 + index * PI / 5.0
                        add(
                            Offset(
                                x = cx + (radius * cos(angle)).toFloat(),
                                y = cy + (radius * sin(angle)).toFloat(),
                            ),
                        )
                    }
                }
                drawPath(polygon(points), color, style = paintStyle)
            }

            SampleGlyph.Check -> {
                val check = Path().apply {
                    moveTo(w * 0.18f, h * 0.52f)
                    lineTo(w * 0.42f, h * 0.76f)
                    lineTo(w * 0.84f, h * 0.24f)
                }
                drawPath(
                    path = check,
                    color = color,
                    style = Stroke(stroke * 1.4f, cap = StrokeCap.Round, join = StrokeJoin.Round),
                )
            }

            SampleGlyph.Search -> {
                drawCircle(
                    color = color,
                    radius = minOf(w, h) * 0.3f,
                    center = Offset(w * 0.42f, h * 0.42f),
                    style = Stroke(stroke),
                )
                drawLine(
                    color = color,
                    start = Offset(w * 0.64f, h * 0.64f),
                    end = Offset(w * 0.88f, h * 0.88f),
                    strokeWidth = stroke,
                    cap = StrokeCap.Round,
                )
            }

            SampleGlyph.ArrowDown -> drawPath(
                path = polygon(
                    listOf(
                        Offset(w * 0.15f, h * 0.3f),
                        Offset(w * 0.85f, h * 0.3f),
                        Offset(w * 0.5f, h * 0.78f),
                    ),
                ),
                color = color,
                style = paintStyle,
            )
        }
    }
}

private fun polygon(points: List<Offset>): Path = Path().apply {
    points.forEachIndexed { index, point ->
        if (index == 0) moveTo(point.x, point.y) else lineTo(point.x, point.y)
    }
    close()
}
