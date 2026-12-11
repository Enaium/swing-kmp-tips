package cn.enaium.swing.tips.examples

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
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isAltPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import cn.enaium.swing.SwingBorder
import cn.enaium.swing.SwingOrientation
import cn.enaium.swing.SwingScrollBarPolicy
import cn.enaium.swing.components.JButton
import cn.enaium.swing.components.JCheckBox
import cn.enaium.swing.components.JComboBox
import cn.enaium.swing.components.JDesktopPane
import cn.enaium.swing.components.JInternalFrame
import cn.enaium.swing.components.JLabel
import cn.enaium.swing.components.JLayer
import cn.enaium.swing.components.JLayeredPane
import cn.enaium.swing.components.JList
import cn.enaium.swing.components.JMenuItemModel
import cn.enaium.swing.components.JPanel
import cn.enaium.swing.components.JPopupMenu
import cn.enaium.swing.components.JRadioButton
import cn.enaium.swing.components.JRootPane
import cn.enaium.swing.components.JScrollBar
import cn.enaium.swing.components.JScrollPane
import cn.enaium.swing.components.JSlider
import cn.enaium.swing.components.JSplitPane
import cn.enaium.swing.components.JTable
import cn.enaium.swing.components.JTableColumn
import cn.enaium.swing.components.JTextArea
import cn.enaium.swing.components.JTextField
import cn.enaium.swing.components.JToolTip
import cn.enaium.swing.components.JTree
import cn.enaium.swing.components.JTreeNode
import cn.enaium.swing.components.JWindow
import cn.enaium.swing.theme.LocalSwingLookAndFeel
import cn.enaium.swing.tips.gallery.DemoRow
import cn.enaium.swing.tips.gallery.DemoSection
import cn.enaium.swing.tips.gallery.HintText
import cn.enaium.swing.tips.gallery.LabeledRow
import cn.enaium.swing.tips.gallery.OutputBox
import cn.enaium.swing.tips.gallery.ScrollableExample
import kotlin.math.roundToInt
import kotlinx.coroutines.launch

private data class G12ColorItem(val name: String, val color: Color)

private val g12ColorItems = listOf(
    G12ColorItem("red", Color(0xFFD32F2F)),
    G12ColorItem("green", Color(0xFF2E7D32)),
    G12ColorItem("blue", Color(0xFF1565C0)),
    G12ColorItem("cyan", Color(0xFF00838F)),
    G12ColorItem("darkGray", Color(0xFF37474F)),
    G12ColorItem("gray", Color(0xFF757575)),
    G12ColorItem("lightGray", Color(0xFFB0BEC5)),
    G12ColorItem("magenta", Color(0xFFAD1457)),
    G12ColorItem("orange", Color(0xFFEF6C00)),
    G12ColorItem("pink", Color(0xFFD81B60)),
    G12ColorItem("yellow", Color(0xFFF9A825)),
    G12ColorItem("black", Color(0xFF000000)),
    G12ColorItem("white", Color(0xFFFFFFFF)),
)

@Composable
private fun G12Swatch(color: Color, modifier: Modifier = Modifier) {
    val look = LocalSwingLookAndFeel.current
    Box(modifier.background(color).border(1.dp, look.colors.border))
}

private fun g12LeftClipped(text: String, maxChars: Int = 34): String =
    if (text.length <= maxChars) text else "..." + text.takeLast(maxChars - 3)

@Composable
private fun G12Keycap(label: String, width: Dp, onClick: () -> Unit) {
    val look = LocalSwingLookAndFeel.current
    Box(
        modifier = Modifier
            .width(width)
            .height(28.dp)
            .background(look.colors.buttonBackground)
            .border(1.dp, look.colors.buttonBorder)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        JLabel(label, fontSize = 10.sp, maxLines = 1, fontWeight = null)
    }
}

@Composable
private fun G12FocusField(
    value: String,
    onValueChange: (String) -> Unit,
    focusRequester: FocusRequester,
    modifier: Modifier = Modifier,
    masked: Boolean = false,
) {
    val look = LocalSwingLookAndFeel.current
    var focused by remember { mutableStateOf(false) }
    Box(
        modifier = modifier
            .height(26.dp)
            .background(look.colors.fieldBackground)
            .border(1.dp, if (focused) look.colors.fieldFocusedBorder else look.colors.fieldBorder)
            .padding(horizontal = 6.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .fillMaxWidth()
                .focusRequester(focusRequester)
                .onFocusChanged { focused = it.isFocused },
            singleLine = true,
            textStyle = TextStyle(
                color = look.colors.fieldForeground,
                fontSize = look.metrics.fontSize,
                fontFamily = look.metrics.fontFamily,
            ),
            cursorBrush = SolidColor(look.colors.fieldForeground),
            visualTransformation = if (masked) PasswordVisualTransformation() else VisualTransformation.None,
        )
    }
}

@Composable
private fun G12ColorCell(
    items: List<G12ColorItem>,
    selected: Int,
    columns: Int,
    cellSize: Dp,
    onPick: (Int) -> Unit,
) {
    val look = LocalSwingLookAndFeel.current
    Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        items.chunked(columns).forEachIndexed { rowIndex, row ->
            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                row.forEachIndexed { columnIndex, item ->
                    val index = rowIndex * columns + columnIndex
                    Box(
                        modifier = Modifier
                            .size(cellSize)
                            .background(item.color)
                            .border(
                                2.dp,
                                if (index == selected) look.colors.accent else look.colors.border,
                            )
                            .clickable { onPick(index) },
                        contentAlignment = Alignment.BottomStart,
                    ) {
                        JLabel(
                            item.name.take(4),
                            fontSize = 8.sp,
                            fontWeight = null,
                            color = if (item.color.luminanceCompat() > 0.55f) Color.Black else Color.White,
                            modifier = Modifier.padding(2.dp),
                        )
                    }
                }
            }
        }
    }
}

private fun Color.luminanceCompat(): Float = (0.299f * red + 0.587f * green + 0.114f * blue)

@Composable
private fun G12ColorCombo(
    items: List<G12ColorItem>,
    selected: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    columns: Int = 4,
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
            G12Swatch(items[selected].color, Modifier.size(16.dp))
            JLabel(items[selected].name, Modifier.weight(1f), fontSize = 11.sp, fontWeight = null)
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
                G12ColorCell(items, selected, columns, 32.dp) { index ->
                    onSelect(index)
                    open = false
                }
            }
        }
    }
}

@Composable
fun IsoscelesTrapezoidTabsTip() {
    val look = LocalSwingLookAndFeel.current
    val titles = listOf("JTextArea", "JTree", "JButton", "JSplitPane")
    var selected by remember { mutableIntStateOf(0) }
    var bottom by remember { mutableStateOf(false) }
    ScrollableExample {
        DemoSection("Isosceles trapezoid tabs") {
            DemoRow {
                JRadioButton("TOP", !bottom, { bottom = false })
                JRadioButton("BOTTOM", bottom, { bottom = true })
                JLabel("Selected: ${titles[selected]}")
            }
            Column {
                Row(Modifier.fillMaxWidth().height(32.dp)) {
                    titles.forEachIndexed { index, title ->
                        val isSelected = index == selected
                        Box(
                            modifier = Modifier
                                .width(92.dp)
                                .fillMaxHeight()
                                .clickable { selected = index }
                                .drawTrapezoid(isSelected, bottom, look),
                            contentAlignment = Alignment.Center,
                        ) {
                            JLabel(
                                title,
                                fontSize = 11.sp,
                                fontWeight = if (isSelected) look.metrics.fontWeight else null,
                            )
                        }
                    }
                }
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(100.dp)
                        .background(look.colors.panelBackground)
                        .border(1.dp, look.colors.tabBorder),
                    contentAlignment = Alignment.Center,
                ) {
                    JLabel("${titles[selected]} content", color = look.colors.disabledForeground)
                }
            }
            HintText("Slanted canvases draw each tab as a trapezoid; the selected tab paints last so its long edge joins the content border.")
        }
        OutputBox("Tab placement: ${if (bottom) "BOTTOM" else "TOP"} / ${titles[selected]}")
    }
}

private fun Modifier.drawTrapezoid(
    selected: Boolean,
    bottom: Boolean,
    look: cn.enaium.swing.theme.SwingLookAndFeel,
): Modifier = this.then(
    Modifier.drawBehind {
        val slant = 5.dp.toPx()
        val path = Path()
        if (bottom) {
            path.moveTo(0f, 0f)
            path.lineTo(slant, size.height)
            path.lineTo(size.width - slant, size.height)
            path.lineTo(size.width, 0f)
        } else {
            path.moveTo(0f, size.height)
            path.lineTo(slant, 0f)
            path.lineTo(size.width - slant, 0f)
            path.lineTo(size.width, size.height)
        }
        path.close()
        drawPath(
            path = path,
            color = if (selected) look.colors.tabSelectedBackground else look.colors.tabBackground,
        )
        drawPath(path = path, color = look.colors.tabBorder, style = Stroke(width = 1.dp.toPx()))
    },
)

@Composable
fun ItemListenerActionListenerTip() {
    val days = listOf("MONDAY", "TUESDAY", "WEDNESDAY", "THURSDAY", "FRIDAY", "SATURDAY", "SUNDAY")
    var combo by remember { mutableIntStateOf(0) }
    var checked by remember { mutableStateOf(setOf("MONDAY")) }
    var radio by remember { mutableStateOf("MONDAY") }
    var log by remember { mutableStateOf("Event log:\n") }
    fun append(line: String) {
        log = (log + line + "\n").lines().takeLast(7).joinToString("\n")
    }
    ScrollableExample {
        DemoSection("ItemListener vs ActionListener") {
            LabeledRow("JComboBox:") {
                JComboBox(days, combo, {
                    combo = it
                    append("ItemListener  JComboBox SELECTED ${days[it]}")
                    append("ActionListener comboboxChanged ${days[it]}")
                }, Modifier.width(150.dp))
                JButton("0", {
                    combo = 0
                    append("ActionListener button -> index 0")
                }, minWidth = 38.dp)
                JButton("clear(-1)", {
                    combo = -1
                    append("ActionListener setSelectedIndex(-1)")
                }, minWidth = 64.dp)
            }
            LabeledRow("JCheckBox:") {
                days.forEach { day ->
                    JCheckBox(day.take(3), day in checked, { on ->
                        checked = if (on) checked + day else checked - day
                        append("ItemListener  JCheckBox ${if (on) "SELECTED" else "DESELECTED"} $day")
                    })
                }
            }
            LabeledRow("JRadioButton:") {
                listOf("MONDAY", "WEDNESDAY", "FRIDAY").forEach { day ->
                    JRadioButton(day.take(3), radio == day, {
                        if (it && radio != day) {
                            radio = day
                            append("ItemListener  JRadioButton SELECTED $day")
                        }
                    })
                }
            }
            DemoRow {
                JButton("Select all", {
                    checked = days.toSet()
                    append("ActionListener all checkboxes selected")
                })
                JButton("Clear", {
                    checked = emptySet()
                    append("ActionListener all checkboxes cleared")
                })
            }
            JTextArea(log, {}, Modifier.fillMaxWidth().height(110.dp), editable = false, rows = 5, lineWrap = false)
            HintText("Swing reports both an ItemEvent and an ActionEvent; the same state hoisting drives both log lines here.")
        }
    }
}

@Composable
fun ItemSelectableSelectedObjectsTip() {
    var radio by remember { mutableStateOf("JRadioButton1") }
    var checks by remember { mutableStateOf(setOf("JCheckBox2")) }
    var combo by remember { mutableIntStateOf(0) }
    var log by remember { mutableStateOf("SelectedObjects: [JRadioButton1]") }
    fun refresh(extra: String) {
        val objects = buildList {
            add(radio)
            addAll(checks)
            add(listOf("One", "Two", "Three")[combo])
        }
        log = "$extra\nSelectedObjects: ${objects.joinToString(", ")}"
    }
    ScrollableExample {
        DemoSection("ItemSelectable#getSelectedObjects") {
            DemoRow {
                listOf("JRadioButton1", "JRadioButton2").forEach { name ->
                    JRadioButton(name, radio == name, {
                        if (it) {
                            radio = name
                            refresh("Item: $name (radio group)")
                        }
                    })
                }
            }
            DemoRow {
                listOf("JCheckBox1", "JCheckBox2", "JCheckBox3").forEach { name ->
                    JCheckBox(name, name in checks, { on ->
                        checks = if (on) checks + name else checks - name
                        refresh("Item: $name (checkbox group)")
                    })
                }
            }
            DemoRow {
                JComboBox(listOf("One", "Two", "Three"), combo, {
                    combo = it
                    refresh("Item: ${listOf("One", "Two", "Three")[it]} (combo)")
                }, Modifier.width(150.dp))
                JLabel("A checked combo can expose several objects at once.")
            }
            HintText("Every ItemSelectable reports its current selected objects; the log mirrors the upstream example.")
        }
        OutputBox(log)
    }
}

@Composable
fun JLayerDisabledTextTip() {
    var enabled by remember { mutableStateOf(true) }
    var message by remember { mutableStateOf("Enable the checkbox and press a button.") }
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("JLayer blocks a disabled button") {
            JCheckBox("setEnabled", enabled, { enabled = it })
            DemoRow {
                JButton("Default", { message = "Default button pressed" }, enabled = enabled)
                JButton(
                    "<html>setForeground <font color='red'>red</font></html>",
                    { message = "HTML button pressed" },
                    enabled = enabled,
                )
                JLayer(
                    content = {
                        JButton(
                            "JLayer",
                            { message = "JLayer button pressed" },
                            enabled = enabled,
                        )
                    },
                    layer = {
                        if (!enabled) {
                            Box(
                                Modifier
                                    .matchParentSize()
                                    .background(look.colors.error.copy(alpha = 0.14f))
                                    .clickable { },
                            )
                        }
                    },
                )
            }
            HintText("The layer UI paints a translucent blocker and consumes pointer input while the checkbox is off.")
        }
        OutputBox("$message\nButtons enabled: $enabled")
    }
}

@Composable
fun JLayeredPane1Tip() {
    val colors = listOf(
        Color(0xFFDDDDDD),
        Color(0xFFAAAAFF),
        Color(0xFFFFAAAA),
        Color(0xFFAAFFAA),
        Color(0xFFFFFFAA),
        Color(0xFFFFAAFF),
        Color(0xFFAAFFFF),
    )
    var positions by remember {
        mutableStateOf((0 until 7).map { IntOffset(it * 18 + 8, it * 16 + 6) })
    }
    var order by remember { mutableStateOf((0 until 7).toList()) }
    ScrollableExample {
        DemoSection("Layered panels") {
            JLayeredPane(
                Modifier
                    .fillMaxWidth()
                    .height(240.dp)
                    .background(Brush.linearGradient(listOf(Color(0xFFF4F7FB), Color(0xFFC8D8E8))))
                    .border(1.dp, LocalSwingLookAndFeel.current.colors.border),
            ) {
                colors.forEachIndexed { index, color ->
                    val z = order.indexOf(index).toFloat()
                    Box(
                        modifier = Modifier
                            .offset { positions[index] }
                            .zIndex(z)
                            .width(126.dp)
                            .height(92.dp)
                            .background(color)
                            .border(1.dp, color.copy(alpha = 0.65f))
                            .pointerInput(index) {
                                detectDragGestures(
                                    onDragStart = {
                                        order = order - index + index
                                    },
                                    onDrag = { change, amount ->
                                        change.consume()
                                        val current = positions[index]
                                        positions = positions.toMutableList().also {
                                            it[index] = IntOffset(
                                                (current.x + amount.x).roundToInt(),
                                                (current.y + amount.y).roundToInt(),
                                            )
                                        }
                                    },
                                )
                            }
                            .clickable { order = order - index + index },
                    ) {
                        Column(Modifier.fillMaxSize()) {
                            Box(
                                Modifier
                                    .fillMaxWidth()
                                    .height(22.dp)
                                    .background(color.copy(alpha = 0.85f))
                                    .padding(horizontal = 4.dp),
                                contentAlignment = Alignment.CenterStart,
                            ) {
                                JLabel("Header:$index", fontSize = 10.sp, fontWeight = null)
                            }
                            JLabel(
                                "Panel $index\nDrag to move,\nclick to front.",
                                Modifier.padding(4.dp),
                                fontSize = 9.sp,
                                fontWeight = null,
                                color = Color(0xFF333333),
                            )
                        }
                    }
                }
            }
            DemoRow {
                JButton("Shuffle", { positions = positions.reversed() })
                JLabel("Front: panel ${order.last()}")
            }
            HintText("Later JLayer children paint above earlier ones; Modifier.zIndex mirrors moveToFront.")
        }
    }
}

@Composable
fun JWindowFocusTip() {
    var visible by remember { mutableStateOf(false) }
    var editorText by remember { mutableStateOf("") }
    var lastKind by remember { mutableStateOf("none") }
    ScrollableExample {
        DemoSection("JWindow focus") {
            DemoRow {
                listOf("JPopupMenu", "JFrame", "JWindow()", "JWindow(owner)").forEach { kind ->
                    JButton(kind, {
                        lastKind = kind
                        editorText = kind
                        visible = true
                    })
                }
            }
            JTextArea(editorText, { editorText = it }, Modifier.fillMaxWidth().height(90.dp), rows = 3)
            HintText("The editor is moved into a window surface; focus stays with the text while the window is open.")
        }
        OutputBox("Opened: $lastKind")
    }
    JWindow(visible = visible, onDismissRequest = { visible = false }, width = 340.dp) {
        Column(Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            JLabel("$lastKind window")
            JTextArea(editorText, { editorText = it }, Modifier.fillMaxWidth(), rows = 3, lineWrap = true)
            JButton("Close", { visible = false })
        }
    }
}

@Composable
fun JumpToClickedPositionSliderTip() {
    var horizontal by remember { mutableIntStateOf(500) }
    var vertical by remember { mutableIntStateOf(700) }
    ScrollableExample {
        DemoSection("Jump to clicked position") {
            LabeledRow("Horizontal:") {
                JSlider(
                    value = horizontal,
                    onValueChange = { horizontal = it },
                    modifier = Modifier.width(340.dp),
                    min = 0,
                    max = 1000,
                    paintTicks = true,
                    majorTickSpacing = 250,
                )
                JLabel(horizontal.toString())
            }
            DemoRow {
                JSlider(
                    value = vertical,
                    onValueChange = { vertical = it },
                    modifier = Modifier.height(160.dp),
                    min = 0,
                    max = 1000,
                    orientation = SwingOrientation.Vertical,
                    paintTicks = true,
                    majorTickSpacing = 250,
                )
                JLabel("Vertical: $vertical")
            }
            HintText("A press anywhere on the track updates the value before the drag begins, so the thumb jumps to the click.")
        }
        OutputBox("Horizontal: $horizontal / Vertical: $vertical")
    }
}

@Composable
fun JustifiedLabelTip() {
    var justified by remember { mutableStateOf(true) }
    var values by remember { mutableStateOf(listOf("", "", "")) }
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("Justified labels") {
            JCheckBox("Justify (text-align:justify)", justified, { justified = it })
            listOf("打率", "出塁率", "チーム出塁率").forEachIndexed { index, text ->
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    BasicText(
                        text = text,
                        modifier = Modifier.width(120.dp),
                        style = TextStyle(
                            color = look.colors.foreground,
                            fontSize = look.metrics.fontSize,
                            fontFamily = look.metrics.fontFamily,
                            fontWeight = look.metrics.fontWeight,
                            textAlign = if (justified) TextAlign.Justify else TextAlign.Start,
                        ),
                    )
                    JTextField(
                        values[index],
                        { input -> values = values.toMutableList().also { it[index] = input } },
                        Modifier.weight(1f),
                    )
                }
            }
            BasicText(
                text = "あいうえおかきくけこ",
                modifier = Modifier.fillMaxWidth().padding(top = 4.dp),
                style = TextStyle(
                    color = look.colors.foreground,
                    fontSize = look.metrics.fontSize,
                    fontFamily = look.metrics.fontFamily,
                    fontWeight = look.metrics.fontWeight,
                    textAlign = if (justified) TextAlign.Justify else TextAlign.Start,
                ),
            )
            HintText("TextAlign.Justify spreads the extra width between glyphs, matching the custom GlyphVector label.")
        }
    }
}

@Composable
fun KeepHiddenDividerTip() {
    var fraction by remember { mutableFloatStateOf(0.55f) }
    var hiddenAt by remember { mutableFloatStateOf(0.55f) }
    val look = LocalSwingLookAndFeel.current
    fun minKeepHidden() {
        if (fraction > 0.01f) {
            hiddenAt = fraction
            fraction = 0f
        } else {
            fraction = hiddenAt
        }
    }
    fun maxKeepHidden() {
        if (fraction < 0.99f) {
            hiddenAt = fraction
            fraction = 1f
        } else {
            fraction = hiddenAt
        }
    }
    ScrollableExample {
        DemoSection("Always-visible one-touch divider") {
            DemoRow {
                JButton("Min:DividerLocation", { fraction = 0f })
                JButton("Max:DividerLocation", { fraction = 1f })
                JButton("Min:keepHidden", { minKeepHidden() })
                JButton("Max:keepHidden", { maxKeepHidden() })
            }
            JSplitPane(
                first = {
                    Box(
                        Modifier.fillMaxSize().background(look.colors.fieldBackground),
                        contentAlignment = Alignment.Center,
                    ) { JLabel("Table (top)") }
                },
                second = {
                    Box(
                        Modifier.fillMaxSize().background(look.colors.panelBackground),
                        contentAlignment = Alignment.Center,
                    ) { JLabel("Tree (bottom)") }
                },
                modifier = Modifier.fillMaxWidth().height(210.dp),
                orientation = SwingOrientation.Vertical,
                dividerLocation = fraction,
                onDividerLocationChange = { fraction = it },
                oneTouchExpandable = true,
            )
            HintText("The one-touch arrows collapse and restore the divider; the keep-hidden buttons remember the last ratio.")
        }
        OutputBox("Divider: ${(fraction * 100).roundToInt()}%  (remembered ${(hiddenAt * 100).roundToInt()}%)")
    }
}

@Composable
fun KeepSplitRatioSplitPaneTip() {
    var width by remember { mutableIntStateOf(360) }
    var keptRatio by remember { mutableFloatStateOf(0.5f) }
    var fixedPixels by remember { mutableIntStateOf(140) }
    ScrollableExample {
        DemoSection("Keep the split ratio on resize") {
            LabeledRow("Container width:") {
                JSlider(width, { width = it }, Modifier.width(260.dp), min = 280, max = 560)
                JLabel("${width}dp")
            }
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                JLabel("Default: fixed divider pixels", fontSize = 11.sp)
                JSplitPane(
                    first = {
                        Box(Modifier.fillMaxSize().background(Color(0xFFB3E5FC)), contentAlignment = Alignment.Center) {
                            JLabel("${fixedPixels}px")
                        }
                    },
                    second = {
                        Box(Modifier.fillMaxSize().background(Color(0xFFFFCC80)), contentAlignment = Alignment.Center) {
                            JLabel("${width - fixedPixels}px")
                        }
                    },
                    modifier = Modifier.width(width.dp).height(80.dp),
                    dividerLocation = (fixedPixels.toFloat() / width).coerceIn(0f, 1f),
                    onDividerLocationChange = { fixedPixels = (it * width).roundToInt() },
                )
                JLabel("Wrapper: keeps the ratio", fontSize = 11.sp)
                JSplitPane(
                    first = {
                        Box(Modifier.fillMaxSize().background(Color(0xFFB3E5FC)), contentAlignment = Alignment.Center) {
                            JLabel("${(width * keptRatio).roundToInt()}px")
                        }
                    },
                    second = {
                        Box(Modifier.fillMaxSize().background(Color(0xFFFFCC80)), contentAlignment = Alignment.Center) {
                            JLabel("${(width * (1f - keptRatio)).roundToInt()}px")
                        }
                    },
                    modifier = Modifier.width(width.dp).height(80.dp),
                    dividerLocation = keptRatio,
                    onDividerLocationChange = { keptRatio = it },
                )
            }
            HintText("A ratio-based divider keeps both sides proportional when the container changes size.")
        }
        OutputBox("Width: ${width}dp / ratio: ${(keptRatio * 100).roundToInt()}%")
    }
}

@Composable
fun KeyBindingTip() {
    val bindings = remember {
        mapOf(
            "JButton" to listOf(
                listOf("WHEN_FOCUSED", "pressed", "SPACE"),
                listOf("WHEN_FOCUSED", "released", "SPACE"),
                listOf("WHEN_IN_FOCUSED_WINDOW", "focusNext", "TAB"),
            ),
            "JList" to listOf(
                listOf("WHEN_FOCUSED", "selectNextRow", "DOWN"),
                listOf("WHEN_FOCUSED", "selectPreviousRow", "UP"),
                listOf("WHEN_FOCUSED", "scrollDown", "PAGE_DOWN"),
                listOf("WHEN_FOCUSED", "selectAll", "ctrl A"),
            ),
            "JTextField" to listOf(
                listOf("WHEN_FOCUSED", "caret-forward", "RIGHT"),
                listOf("WHEN_FOCUSED", "selection-backward", "shift LEFT"),
                listOf("WHEN_FOCUSED", "select-all", "ctrl A"),
                listOf("WHEN_FOCUSED", "delete-next", "DELETE"),
            ),
            "JTable" to listOf(
                listOf("WHEN_ANCESTOR_OF_FOCUSED_COMPONENT", "selectNextRow", "DOWN"),
                listOf("WHEN_ANCESTOR_OF_FOCUSED_COMPONENT", "selectNextColumn", "TAB"),
                listOf("WHEN_FOCUSED", "startEditing", "F2"),
            ),
            "JTree" to listOf(
                listOf("WHEN_FOCUSED", "selectNext", "DOWN"),
                listOf("WHEN_FOCUSED", "expand", "RIGHT"),
                listOf("WHEN_FOCUSED", "collapse", "LEFT"),
            ),
        )
    }
    val names = bindings.keys.toList()
    var selected by remember { mutableIntStateOf(0) }
    ScrollableExample {
        DemoSection("InputMap / ActionMap bindings") {
            JComboBox(names, selected, { selected = it }, Modifier.width(220.dp))
            JScrollPane(Modifier.fillMaxWidth().height(190.dp), border = null) {
                JTable(
                    columns = listOf(
                        JTableColumn("Focus type", width = 190.dp),
                        JTableColumn("Action", width = 150.dp),
                        JTableColumn("Key stroke", width = 120.dp),
                    ),
                    rows = bindings.getValue(names[selected]),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            HintText("The KMP build has no class reflection, so the binding catalogue is curated per component.")
        }
        OutputBox("${names[selected]}: ${bindings.getValue(names[selected]).size} bindings")
    }
}

@Composable
fun KeyboardLayoutTip() {
    val rows = listOf(
        listOf("`", "1", "2", "3", "4", "5", "6", "7", "8", "9", "0", "-", "=", "BS"),
        listOf("Tab", "Q", "W", "E", "R", "T", "Y", "U", "I", "O", "P", "[", "]", "\\"),
        listOf("Ctrl", "A", "S", "D", "F", "G", "H", "J", "K", "L", ";", "'", "Enter"),
        listOf("Shift", "Z", "X", "C", "V", "B", "N", "M", ",", ".", "/", "↑"),
        listOf("Fn", "Alt", " ", "Alt", "←", "↓", "→"),
    )
    var text by remember { mutableStateOf("") }
    var shifted by remember { mutableStateOf(false) }
    var heldModifier by remember { mutableStateOf("") }
    fun press(key: String) {
        when (key) {
            "BS" -> text = text.dropLast(1)
            "Tab" -> text += "\t"
            "Enter" -> text += "\n"
            "Shift" -> shifted = !shifted
            "Ctrl", "Alt", "Fn" -> heldModifier = if (heldModifier == key) "" else key
            "↑", "←", "↓", "→" -> text += key
            " " -> text += " "
            else -> text += if (shifted) key.uppercase() else key.lowercase()
        }
    }
    ScrollableExample {
        DemoSection("Keyboard layout") {
            Box(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    rows.forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            row.forEach { key ->
                                val width = when {
                                    key == " " -> 150.dp
                                    key.length > 4 -> 44.dp
                                    key.length > 1 -> 34.dp
                                    else -> 26.dp
                                }
                                G12Keycap(key, width) { press(key) }
                            }
                        }
                    }
                }
            }
            JTextArea(text, { text = it }, Modifier.fillMaxWidth().height(90.dp), rows = 3, placeholder = "Type here…")
            DemoRow {
                JButton("Backspace", { text = text.dropLast(1) })
                JButton("Clear", { text = "" })
                JLabel("Shift: ${if (shifted) "ON" else "off"}${if (heldModifier.isNotEmpty()) " / $heldModifier held" else ""}")
            }
            HintText("Key buttons write into the same text model as a physical keyboard; Shift toggles letter case.")
        }
        OutputBox(text.ifEmpty { "(empty)" })
    }
}

@Composable
fun KineticScrollingTip() {
    val look = LocalSwingLookAndFeel.current
    val scroll = rememberScrollState()
    val scope = rememberCoroutineScope()
    var mode by remember { mutableStateOf("scrollRectToVisible") }
    var lastDrag by remember { mutableFloatStateOf(0f) }
    fun fling(delta: Int) {
        val target = (scroll.value + delta).coerceIn(0, scroll.maxValue)
        scope.launch {
            if (mode == "setViewPosition") scroll.scrollTo(target) else scroll.animateScrollTo(target)
        }
    }
    ScrollableExample {
        DemoSection("Kinetic scrolling") {
            DemoRow {
                JRadioButton("scrollRectToVisible", mode == "scrollRectToVisible", {
                    if (it) mode = "scrollRectToVisible"
                })
                JRadioButton("setViewPosition", mode == "setViewPosition", {
                    if (it) mode = "setViewPosition"
                })
            }
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .background(look.colors.fieldBackground)
                    .clipToBounds()
                    .pointerInput(Unit) {
                        detectDragGestures(
                            onDrag = { change, amount ->
                                change.consume()
                                lastDrag = amount.y
                                val target = (scroll.value - amount.y).roundToInt()
                                scope.launch { scroll.scrollTo(target.coerceIn(0, scroll.maxValue)) }
                            },
                        )
                    },
            ) {
                Column(Modifier.fillMaxWidth().verticalScroll(scroll)) {
                    (1..60).forEach { index ->
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .height(22.dp)
                                .background(if (index % 2 == 0) look.colors.alternateRowBackground else Color.Transparent)
                                .padding(horizontal = 8.dp),
                            contentAlignment = Alignment.CenterStart,
                        ) {
                            JLabel("Kinetic row $index", fontWeight = null, fontSize = 11.sp)
                        }
                    }
                }
            }
            DemoRow {
                JButton("Fling up", { fling(-360) })
                JButton("Fling down", { fling(360) })
                JLabel("offset ${scroll.value} / ${scroll.maxValue} (last drag ${lastDrag.roundToInt()})")
            }
            HintText("Drag the list or use the fling buttons; the velocity-damped motion is approximated with a smooth scroll.")
        }
    }
}

@Composable
fun KnockoutTextLabelTip() {
    var hasAlpha by remember { mutableStateOf(true) }
    val measurer = rememberTextMeasurer()
    ScrollableExample {
        DemoSection("Knockout text label") {
            Canvas(
                Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
                    .border(1.dp, LocalSwingLookAndFeel.current.colors.border),
            ) {
                drawRect(
                    Brush.linearGradient(
                        listOf(Color(0xFF1565C0), Color(0xFF8E24AA), Color(0xFFE53935)),
                    ),
                )
                drawRect(Color(0xFF000020).copy(alpha = if (hasAlpha) 0.88f else 1f))
                val layout = measurer.measure(
                    text = "ABC",
                    style = TextStyle(
                        fontSize = 76.sp,
                        fontFamily = FontFamily.Serif,
                        fontWeight = FontWeight.Bold,
                    ),
                    softWrap = false,
                    maxLines = 1,
                    density = this,
                )
                drawText(
                    textLayoutResult = layout,
                    topLeft = Offset(
                        (size.width - layout.size.width) / 2f,
                        (size.height - layout.size.height) / 2f,
                    ),
                    blendMode = BlendMode.Clear,
                )
            }
            JCheckBox("hasAlpha", hasAlpha, { hasAlpha = it })
            HintText("The scrim is cleared through the glyphs on an offscreen layer, producing a true knockout.")
        }
    }
}

@Composable
fun LRComboBoxTip() {
    val items = listOf(
        "aaa" to "846876",
        "bbb bbb" to "123456",
        "cc cc cc" to "iop.23456789",
        "dd dd dd" to "64345424684",
        "eee eee" to "98765432210",
    )
    var selected by remember { mutableIntStateOf(0) }
    ScrollableExample {
        DemoSection("Left / right text combo") {
            JTextField(items[selected].first, {}, Modifier.fillMaxWidth(), editable = false)
            JTextField(items[selected].second, {}, Modifier.fillMaxWidth(), editable = false)
            JComboBox(
                items = items.map { "${it.first}    ${it.second}" },
                selectedIndex = selected,
                onSelectedIndexChange = { selected = it },
                modifier = Modifier.fillMaxWidth(),
            )
            HintText("Each combo row pairs a left label with a right-aligned value; the fields mirror the selection.")
        }
        OutputBox("${items[selected].first} = ${items[selected].second}")
    }
}

@Composable
fun LabelForRequestFocusTip() {
    val mailFocus = remember { FocusRequester() }
    val passwordFocus = remember { FocusRequester() }
    val areaFocus = remember { FocusRequester() }
    var mail by remember { mutableStateOf("user@example.com") }
    var password by remember { mutableStateOf("secret") }
    var notes by remember { mutableStateOf("Click a label to focus its field.") }
    ScrollableExample(Modifier.onPreviewKeyEvent { event ->
        if (event.type != KeyEventType.KeyDown || !event.isAltPressed) return@onPreviewKeyEvent false
        val target = when (event.key) {
            Key.M -> mailFocus
            Key.P -> passwordFocus
            Key.T -> areaFocus
            else -> return@onPreviewKeyEvent false
        }
        target.requestFocus()
        true
    }) {
        DemoSection("JLabel#setLabelFor") {
            DemoRow {
                Box(Modifier.width(110.dp).clickable { mailFocus.requestFocus() }) {
                    JLabel("<html><u>M</u>ail Address:</html>", horizontalAlignment = Alignment.End)
                }
                G12FocusField(mail, { mail = it }, mailFocus, Modifier.weight(1f))
            }
            DemoRow {
                Box(Modifier.width(110.dp).clickable { passwordFocus.requestFocus() }) {
                    JLabel("<html><u>P</u>assword:</html>", horizontalAlignment = Alignment.End)
                }
                G12FocusField(password, { password = it }, passwordFocus, Modifier.weight(1f), masked = true)
            }
            DemoRow(Modifier.fillMaxWidth()) {
                Box(Modifier.width(110.dp).clickable { areaFocus.requestFocus() }) {
                    JLabel("<html><u>T</u>extArea:</html>", horizontalAlignment = Alignment.End)
                }
                Box(Modifier.weight(1f)) {
                    G12FocusField(notes, { notes = it }, areaFocus)
                }
            }
            HintText("Click a label or press Alt+M, Alt+P, or Alt+T to focus its field.")
        }
        OutputBox("Mail: $mail\nPassword: ${"•".repeat(password.length)}")
    }
}

@Composable
fun LargeCellEditorTip() {
    var selectedCell by remember { mutableIntStateOf(4) }
    var cells by remember { mutableStateOf((0 until 9).map { g12ColorItems[it] }) }
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("Large cell editor") {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                cells.chunked(3).forEachIndexed { rowIndex, row ->
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        row.forEachIndexed { columnIndex, item ->
                            val index = rowIndex * 3 + columnIndex
                            Box(
                                Modifier
                                    .size(58.dp)
                                    .background(item.color)
                                    .border(
                                        2.dp,
                                        if (index == selectedCell) look.colors.accent else look.colors.border,
                                    )
                                    .clickable { selectedCell = index },
                                contentAlignment = Alignment.BottomStart,
                            ) {
                                JLabel(item.name, Modifier.padding(3.dp), fontSize = 8.sp, fontWeight = null)
                            }
                        }
                    }
                }
            }
            JLabel("Editing cell ${selectedCell / 3},${selectedCell % 3}", fontSize = 11.sp)
            val editorSelected = g12ColorItems.indexOf(cells[selectedCell]).coerceAtLeast(0)
            G12ColorCell(g12ColorItems.take(9), editorSelected, 3, 34.dp) { index ->
                cells = cells.toMutableList().also { it[selectedCell] = g12ColorItems[index] }
            }
            HintText("The grid below acts as the oversized cell editor; picking an icon repaints the selected table cell.")
        }
        OutputBox("Cell ${selectedCell} -> ${cells[selectedCell].name}")
    }
}

@Composable
fun LastLineEditableTextAreaTip() {
    val prompt = "Can only edit last line, version 0.0\n> "
    var base by remember { mutableStateOf(prompt) }
    var value by remember { mutableStateOf(TextFieldValue(prompt, TextRange(prompt.length))) }
    var lastCommand by remember { mutableStateOf("(none)") }
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("Last line editable text area") {
            BoxWithConstraints(Modifier.fillMaxWidth().height(170.dp).background(look.colors.fieldBackground)
                .border(1.dp, look.colors.fieldBorder).padding(6.dp)) {
                BasicTextField(
                    value = value,
                    onValueChange = { next ->
                        if (next.text.startsWith(base)) {
                            val firstNewline = next.text.indexOf('\n', base.length)
                            if (firstNewline < 0) {
                                value = next
                            } else {
                                val lines = next.text.substring(base.length).split('\n')
                                base = buildString {
                                    append(base)
                                    for (index in 0 until lines.lastIndex) {
                                        val line = lines[index]
                                        appendLine(line)
                                        val command = line.trim()
                                        lastCommand = if (command.isEmpty()) "(empty command)" else "$command: command not found"
                                        if (command.isNotEmpty()) appendLine(lastCommand)
                                        append("> ")
                                    }
                                }
                                val suffix = lines.last()
                                val suffixStart = next.text.length - suffix.length
                                fun remap(offset: Int) = base.length + (offset - suffixStart).coerceIn(0, suffix.length)
                                value = TextFieldValue(base + suffix, TextRange(remap(next.selection.start), remap(next.selection.end)))
                            }
                        }
                    },
                    modifier = Modifier.horizontalScroll(rememberScrollState()).widthIn(min = maxWidth).fillMaxHeight(),
                    textStyle = TextStyle(color = look.colors.fieldForeground, fontSize = look.metrics.fontSize),
                    cursorBrush = SolidColor(look.colors.fieldForeground),
                )
            }
            HintText("Edits before the prompt are discarded; pressing Enter appends the command result and a fresh prompt.")
        }
        OutputBox("Last result: $lastCommand")
    }
}

@Composable
fun LayeredPaneTip() {
    var frames by remember { mutableStateOf(listOf(0, 1)) }
    var selected by remember { mutableIntStateOf(1) }
    var nextId by remember { mutableIntStateOf(2) }
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("JDesktopPane and internal frames") {
            JDesktopPane(Modifier.fillMaxWidth().height(230.dp)) {
                frames.forEachIndexed { index, id ->
                    JInternalFrame(
                        title = "Document #$id",
                        modifier = Modifier
                            .offset((18 * index + 20).dp, (16 * index + 18).dp)
                            .zIndex(if (id == selected) 10f else index.toFloat()),
                        selected = id == selected,
                        onSelected = { selected = id },
                        onClose = {
                            frames = frames - id
                            if (selected == id) selected = frames.firstOrNull() ?: -1
                        },
                    ) {
                        Box(
                            Modifier.fillMaxSize().background(look.colors.panelBackground).padding(8.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            JLabel("Internal frame $id", fontSize = 12.sp)
                        }
                    }
                }
            }
            DemoRow {
                JButton("New frame", {
                    frames = frames + nextId
                    selected = nextId
                    nextId += 1
                })
                JButton("Close selected", {
                    if (selected >= 0) {
                        frames = frames - selected
                        selected = frames.firstOrNull() ?: -1
                    }
                }, enabled = selected >= 0)
                JLabel("${frames.size} frames", fontSize = 11.sp)
            }
            HintText("Each internal frame keeps its own position and size; selecting one raises its z-order.")
        }
        OutputBox("Selected frame: ${if (selected >= 0) "#$selected" else "(none)"}")
    }
}

@Composable
fun LayoutCompoundLabelTip() {
    val look = LocalSwingLookAndFeel.current
    var region by remember { mutableStateOf("InnerArea") }
    val iconSize = 34.dp
    ScrollableExample {
        DemoSection("Compound label regions") {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(150.dp)
                    .background(Color(0xFFE53935))
                    .pointerInput(Unit) {
                        awaitPointerEventScope {
                            while (true) {
                                val event = awaitPointerEvent()
                                val point = event.changes.firstOrNull()?.position ?: continue
                                val border = 10.dp.toPx()
                                region = when {
                                    point.x < border || point.y < border ||
                                        point.x > size.width - border || point.y > size.height - border -> "Border"
                                    point.x < border + 78.dp.toPx() -> "Icon"
                                    else -> "Text"
                                }
                            }
                        }
                    },
            ) {
                Box(
                    Modifier
                        .fillMaxSize()
                        .padding(10.dp)
                        .background(Color(0xFFB9F6CA))
                        .padding(8.dp),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                    ) {
                        Canvas(Modifier.size(iconSize)) {
                            drawCircle(Color(0xFF1565C0))
                            drawCircle(Color.White, radius = size.minDimension / 7f)
                        }
                        Column {
                            JLabel("OptionPane.informationIcon", fontSize = 12.sp)
                            JLabel("Icon + text compound label", fontSize = 10.sp, color = look.colors.disabledForeground)
                        }
                    }
                }
                JToolTip(
                    text = "$region: ToolTipText",
                    modifier = Modifier.align(Alignment.TopStart).offset(6.dp, 6.dp),
                )
            }
            HintText("Moving the pointer identifies the icon, text, inner area or matte border, mirroring layoutCompoundLabel.")
        }
        OutputBox("Pointer region: $region")
    }
}

@Composable
fun LeafTreeCellEditorTip() {
    var root by remember {
        mutableStateOf(JTreeNode(
            "root",
            listOf(
                JTreeNode("src", listOf(JTreeNode("Main.kt"), JTreeNode("Util.kt"))),
                JTreeNode("docs", listOf(JTreeNode("readme.md"))),
                JTreeNode("build.gradle.kts"),
            ),
        ))
    }
    var defaultSelected by remember { mutableStateOf(root.children.first().children.first()) }
    var leafSelected by remember { mutableStateOf(root.children.first().children.last()) }
    var defaultExpanded by remember { mutableStateOf(setOf(root, root.children.first())) }
    var leafExpanded by remember { mutableStateOf(defaultExpanded) }
    var defaultDraft by remember { mutableStateOf(defaultSelected.label) }
    var leafDraft by remember { mutableStateOf(leafSelected.label) }
    val leafOnly = leafSelected.children.isEmpty()
    fun rename(target: JTreeNode, label: String) {
        root = renameTipTreeNode(root, target, label) { old, replacement ->
            if (old in defaultExpanded) defaultExpanded = defaultExpanded - old + replacement
            if (old in leafExpanded) leafExpanded = leafExpanded - old + replacement
            if (old == defaultSelected) {
                defaultSelected = replacement
                if (old == target) defaultDraft = label
            }
            if (old == leafSelected) {
                leafSelected = replacement
                if (old == target) leafDraft = label
            }
        }
    }
    ScrollableExample {
        DemoSection("Leaf-only tree cell editor") {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    JLabel("DefaultTreeCellEditor", fontSize = 11.sp)
                    JScrollPane(Modifier.fillMaxWidth().height(150.dp), border = null) {
                        JTree(
                            root = root,
                            selected = defaultSelected,
                            expandedNodes = defaultExpanded,
                            onExpandedChange = { defaultExpanded = it },
                            onSelectionChange = {
                                defaultSelected = it
                                defaultDraft = it.label
                            },
                        )
                    }
                    G12FocusField(defaultDraft, { defaultDraft = it }, remember { FocusRequester() })
                    JButton("Rename any node", {
                        if (defaultDraft.isNotBlank()) {
                            rename(defaultSelected, defaultDraft)
                        }
                    })
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    JLabel("LeafTreeCellEditor", fontSize = 11.sp)
                    JScrollPane(Modifier.fillMaxWidth().height(150.dp), border = null) {
                        JTree(
                            root = root,
                            selected = leafSelected,
                            expandedNodes = leafExpanded,
                            onExpandedChange = { leafExpanded = it },
                            onSelectionChange = {
                                leafSelected = it
                                leafDraft = it.label
                            },
                        )
                    }
                    G12FocusField(leafDraft, { leafDraft = it }, remember { FocusRequester() })
                    JButton("Rename leaf only", {
                        if (leafOnly && leafDraft.isNotBlank()) {
                            rename(leafSelected, leafDraft)
                        }
                    }, enabled = leafOnly)
                }
            }
            HintText("A branch node is rejected by the leaf editor; the default editor accepts every node.")
        }
        OutputBox("Default: ${defaultSelected.label}\nLeaf editor: ${leafSelected.label} (${if (leafOnly) "leaf" else "branch"})")
    }
}

@Composable
private fun G12ClippedCombo(
    items: List<String>,
    selected: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val look = LocalSwingLookAndFeel.current
    var open by remember { mutableStateOf(false) }
    Column(modifier) {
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
            JLabel(g12LeftClipped(items[selected]), Modifier.weight(1f), fontSize = 11.sp, fontWeight = null, maxLines = 1)
            JLabel(if (open) "▲" else "▼", fontSize = 9.sp)
        }
        if (open) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .background(look.colors.popupBackground)
                    .border(1.dp, look.colors.popupBorder),
            ) {
                items.forEachIndexed { index, item ->
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(24.dp)
                            .background(if (index == selected) look.colors.selectionBackground else Color.Transparent)
                            .clickable {
                                onSelect(index)
                                open = false
                            }
                            .padding(horizontal = 6.dp),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        JLabel(g12LeftClipped(item, 44), fontSize = 10.sp, fontWeight = null, maxLines = 1)
                    }
                }
            }
        }
    }
}

@Composable
fun LeftClippedComboBoxTip() {
    val long = (1..5).joinToString("/") { "12345678901234567890" }
    val items = listOf(
        "$long.jpg",
        "aaa.tif",
        "\\1234567890\\1234567890\\1234567890.avi",
        "1234567890.pdf",
        "c:/$long.mpg",
        "https://localhost/$long.jpg",
    )
    var clipped by remember { mutableIntStateOf(0) }
    var plain by remember { mutableIntStateOf(0) }
    ScrollableExample {
        DemoSection("Left-clipped combo box") {
            JLabel("Left clipped", fontSize = 11.sp)
            G12ClippedCombo(items, clipped, { clipped = it }, Modifier.fillMaxWidth())
            JLabel("Default renderer (right clipped)", fontSize = 11.sp)
            JComboBox(items, plain, { plain = it }, Modifier.fillMaxWidth())
            HintText("The custom renderer keeps the tail of a long path visible and prefixes it with an ellipsis.")
        }
        OutputBox("Left clipped: ${g12LeftClipped(items[clipped], 48)}\nDefault: ${items[plain]}")
    }
}

@Composable
fun LeftScrollBarTip() {
    val look = LocalSwingLookAndFeel.current
    val scroll = rememberScrollState()
    val scope = rememberCoroutineScope()
    ScrollableExample {
        DemoSection("Vertical scroll bar on the left") {
            Column(
                Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .border(1.dp, look.colors.border),
            ) {
                Row(Modifier.fillMaxWidth().weight(1f)) {
                    JScrollBar(
                        value = scroll.value,
                        onValueChange = { target -> scope.launch { scroll.scrollTo(target) } },
                        max = scroll.maxValue,
                        extent = scroll.viewportSize,
                        orientation = SwingOrientation.Vertical,
                        modifier = Modifier.fillMaxHeight(),
                    )
                    Column(
                        Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .verticalScroll(scroll),
                    ) {
                        (1..40).forEach { index ->
                            Box(
                                Modifier
                                    .fillMaxWidth()
                                    .height(24.dp)
                                    .background(if (index % 2 == 0) look.colors.alternateRowBackground else look.colors.fieldBackground)
                                    .padding(horizontal = 8.dp),
                                contentAlignment = Alignment.CenterStart,
                            ) {
                                JLabel("Scrolled content row $index", fontSize = 11.sp, fontWeight = null)
                            }
                        }
                    }
                }
                JScrollBar(
                    value = scroll.value,
                    onValueChange = { target -> scope.launch { scroll.scrollTo(target) } },
                    max = scroll.maxValue,
                    extent = scroll.viewportSize,
                    orientation = SwingOrientation.Horizontal,
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            HintText("The vertical bar is placed before the viewport, and the horizontal bar is pinned below it.")
        }
        OutputBox("Scroll offset: ${scroll.value} / ${scroll.maxValue}")
    }
}

@Composable
fun LightWeightPopupEnabledTip() {
    var popup by remember { mutableIntStateOf(-1) }
    var message by remember { mutableStateOf("Click a coloured label to open its popup.") }
    var comboFirst by remember { mutableIntStateOf(0) }
    var comboSecond by remember { mutableIntStateOf(0) }
    val entries: List<JMenuItemModel> = listOf(
        JMenuItemModel.Action("JMenuItem", { message = "JMenuItem activated" }),
        JMenuItemModel.Separator,
        JMenuItemModel.CheckBox("JCheckBoxMenuItem", false, { message = "JCheckBoxMenuItem toggled" }),
        JMenuItemModel.Radio("JRadioButtonMenuItem", true, { message = "JRadioButtonMenuItem activated" }),
        JMenuItemModel.SubMenu(
            "JMenu",
            listOf(
                JMenuItemModel.Action("JMenuItem1", { message = "JMenuItem1 activated" }),
                JMenuItemModel.Action("JMenuItem2", { message = "JMenuItem2 activated" }),
            ),
        ),
    )
    ScrollableExample {
        DemoSection("Lightweight vs heavyweight popups") {
            JComboBox(listOf("Item1", "Item2", "Item3"), comboFirst, {
                comboFirst = it
                message = "Lightweight combo selected ${it + 1}"
            }, Modifier.fillMaxWidth())
            JComboBox(listOf("Item1", "Item2", "Item3"), comboSecond, {
                comboSecond = it
                message = "Heavyweight combo selected ${it + 1}"
            }, Modifier.fillMaxWidth())
            Box(Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf(
                        "setLightWeightPopupEnabled: true" to Color(0xFFFFB74D),
                        "setLightWeightPopupEnabled: false" to Color(0xFFF48FB1),
                    ).forEachIndexed { index, entry ->
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .height(28.dp)
                                .background(entry.second)
                                .clickable { popup = index }
                                .padding(horizontal = 8.dp),
                            contentAlignment = Alignment.CenterStart,
                        ) {
                            JLabel(entry.first, fontSize = 11.sp, fontWeight = null)
                        }
                    }
                }
                if (popup >= 0) {
                    JPopupMenu(
                        entries = entries,
                        visible = true,
                        onDismissRequest = { popup = -1 },
                        offset = IntOffset(0, 34 * (popup + 1)),
                    )
                }
            }
            JLabel(message, fontSize = 11.sp)
            HintText("Compose popups always render in the same compositing tree; the flag is represented by two labelled triggers.")
        }
        OutputBox(message)
    }
}

@Composable
fun LightboxLikeDisplayTip() {
    var open by remember { mutableStateOf(false) }
    var fieldText by remember { mutableStateOf("TextField & ToolTip") }
    val scale by animateFloatAsState(if (open) 1f else 0.45f, tween(220), label = "lightbox-scale")
    ScrollableExample {
        DemoSection("Lightbox glass pane") {
            JRootPane(
                modifier = Modifier.fillMaxWidth().height(230.dp),
                glassPane = {
                    if (open) {
                        Box(
                            Modifier
                                .fillMaxSize()
                                .background(Color.Black.copy(alpha = 0.55f))
                                .clickable { open = false },
                            contentAlignment = Alignment.Center,
                        ) {
                            Box(
                                Modifier
                                    .graphicsLayer {
                                        scaleX = scale
                                        scaleY = scale
                                    }
                                    .size(190.dp, 130.dp)
                                    .background(Color.White)
                                    .border(2.dp, Color.White)
                                    .clickable { },
                            ) {
                                Canvas(Modifier.fillMaxSize().padding(5.dp)) {
                                    drawRect(
                                        Brush.linearGradient(
                                            listOf(Color(0xFF26C6DA), Color(0xFF7E57C2), Color(0xFFFF7043)),
                                        ),
                                    )
                                    drawCircle(Color.White.copy(alpha = 0.35f), radius = size.minDimension / 3f)
                                }
                            }
                        }
                    }
                },
            ) {
                Column(Modifier.fillMaxSize().padding(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    JButton("Open", { open = true })
                    JTextField(fieldText, { fieldText = it }, Modifier.fillMaxWidth(), toolTipText = "ToolTip")
                    JScrollPane(Modifier.fillMaxWidth().weight(1f), border = null) {
                        JTree(remember { JTreeNode("root", listOf(JTreeNode("item"))) })
                    }
                }
            }
            if (open) {
                JButton("Close lightbox", { open = false })
            }
            HintText("The glass pane paints a scrim above the root content; a click outside the picture closes it.")
        }
        OutputBox("Lightbox: ${if (open) "open" else "closed"}")
    }
}

@Composable
fun LimitNumberOfCheckBoxSelectionsTip() {
    val limit = 3
    var checked by remember { mutableStateOf(setOf(0)) }
    var comboChecked by remember { mutableStateOf(setOf(1)) }
    var message by remember { mutableStateOf("At most $limit checkboxes can be selected.") }
    fun toggleSet(current: Set<Int>, index: Int, on: Boolean, label: String): Set<Int> {
        return if (on) {
            if (current.size >= limit) {
                message = "$label rejected: selection limit of $limit reached."
                current
            } else {
                message = "$label selected."
                current + index
            }
        } else {
            message = "$label cleared."
            current - index
        }
    }
    ScrollableExample {
        DemoSection("Limit checkbox selections") {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                (0 until 8).chunked(4).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        row.forEach { index ->
                            JCheckBox(
                                "JCheckBox$index",
                                index in checked,
                                { on -> checked = toggleSet(checked, index, on, "JCheckBox$index") },
                            )
                        }
                    }
                }
            }
            JPanel(
                modifier = Modifier.fillMaxWidth(),
                background = LocalSwingLookAndFeel.current.colors.fieldBackground,
                border = SwingBorder.Line(),
            ) {
                Column(Modifier.padding(6.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    JLabel("Checked combo (limit $limit)", fontSize = 11.sp)
                    (0 until 5).forEach { index ->
                        JCheckBox(
                            listOf("One", "Two", "Three", "Four", "Five")[index],
                            index in comboChecked,
                            { on -> comboChecked = toggleSet(comboChecked, index, on, "combo item $index") },
                        )
                    }
                }
            }
            HintText(message)
        }
        OutputBox(
            "Checkboxes: ${checked.sorted().joinToString { "JCheckBox$it" }.ifEmpty { "(none)" }}\n" +
                "Combo: ${comboChecked.sorted().joinToString { listOf("One", "Two", "Three", "Four", "Five")[it] }.ifEmpty { "(none)" }}",
        )
    }
}

@Composable
private fun G12LineText(
    value: TextFieldValue,
    onValueChange: (TextFieldValue) -> Unit,
    lineWrap: Boolean,
    highlight: Boolean,
) {
    val look = LocalSwingLookAndFeel.current
    var layout by remember { mutableStateOf<TextLayoutResult?>(null) }
    val horizontal = rememberScrollState()
    BoxWithConstraints(
        Modifier
            .fillMaxWidth()
            .height(180.dp)
            .background(look.colors.fieldBackground)
            .border(1.dp, look.colors.fieldBorder),
    ) {
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            onTextLayout = { layout = it },
            modifier = Modifier.verticalScroll(rememberScrollState())
                .then(if (lineWrap) Modifier.fillMaxWidth() else Modifier.horizontalScroll(horizontal).widthIn(min = maxWidth))
                .heightIn(min = maxHeight)
                .padding(horizontal = 6.dp, vertical = 4.dp)
                .drawBehind {
                    val textLayout = layout ?: return@drawBehind
                    val offset = value.selection.end.coerceAtMost(textLayout.layoutInput.text.length)
                    val line = textLayout.getLineForOffset(offset)
                    val top = textLayout.getLineTop(line)
                    val bottom = textLayout.getLineBottom(line)
                    if (highlight) {
                        drawRect(Color(0xFFFFF9C4), Offset(0f, top), Size(size.width, bottom - top))
                    } else {
                        drawLine(Color(0xFF1565C0), Offset(0f, bottom), Offset(size.width, bottom), 1.5.dp.toPx())
                    }
                },
            textStyle = TextStyle(
                color = look.colors.fieldForeground,
                fontSize = 12.sp,
                fontFamily = FontFamily.Monospace,
                lineHeight = 18.sp,
            ),
            cursorBrush = SolidColor(look.colors.fieldForeground),
        )
    }
}

@Composable
fun LineCursorTip() {
    var value by remember {
        mutableStateOf(TextFieldValue("Line Cursor Test\n\n*******", androidx.compose.ui.text.TextRange(4)))
    }
    var lineWrap by remember { mutableStateOf(false) }
    val line = value.text.take(value.selection.end).count { it == '\n' } + 1
    ScrollableExample {
        DemoSection("Line cursor") {
            JCheckBox("LineWrap", lineWrap, { lineWrap = it })
            G12LineText(value, { value = it }, lineWrap, highlight = false)
            HintText("A blue rule is painted under the line that contains the caret position.")
        }
        OutputBox("Caret line: $line / caret ${value.selection.end}")
    }
}

@Composable
fun LineFocusTableTip() {
    val look = LocalSwingLookAndFeel.current
    var selected by remember { mutableIntStateOf(1) }
    val rows = listOf(
        listOf("aaa", "12", "true"),
        listOf("bbb", "5", "false"),
        listOf("CCC", "92", "true"),
        listOf("DDD", "0", "false"),
    )
    ScrollableExample {
        DemoSection("Dotted lead-row focus border") {
            Box(Modifier.fillMaxWidth().height(180.dp)) {
                JTable(
                    columns = listOf(
                        JTableColumn("String"),
                        JTableColumn("Integer"),
                        JTableColumn("Boolean"),
                    ),
                    rows = rows,
                    modifier = Modifier.fillMaxSize(),
                    selectedRow = selected,
                    onSelectedRowChange = { selected = it ?: selected },
                    showVerticalLines = false,
                )
                Canvas(Modifier.matchParentSize()) {
                    val top = look.metrics.tableHeaderHeight.toPx() + selected * look.metrics.tableRowHeight.toPx()
                    drawRect(
                        color = Color(0xFFC89696),
                        topLeft = Offset(1.dp.toPx(), top),
                        size = Size(size.width - 2.dp.toPx(), look.metrics.tableRowHeight.toPx()),
                        style = Stroke(
                            width = 1.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(2f, 2f), 0f),
                        ),
                    )
                }
            }
            HintText("The dotted rectangle follows the lead row instead of using Swing's cell focus border.")
        }
        OutputBox("Lead row: $selected (${rows[selected].first()})")
    }
}

@Composable
fun LineHighlighterTip() {
    var value by remember {
        mutableStateOf(TextFieldValue("Highlight Cursor Test\n\n**************************************", androidx.compose.ui.text.TextRange(3)))
    }
    var lineWrap by remember { mutableStateOf(false) }
    val line = value.text.take(value.selection.end).count { it == '\n' } + 1
    ScrollableExample {
        DemoSection("Highlight the caret line") {
            JCheckBox("LineWrap", lineWrap, { lineWrap = it })
            G12LineText(value, { value = it }, lineWrap, highlight = true)
            HintText("The active line receives a pale-yellow background rectangle behind the text.")
        }
        OutputBox("Highlighted line: $line")
    }
}

@Composable
fun LineNumberTip() {
    val look = LocalSwingLookAndFeel.current
    var text by remember { mutableStateOf("aaa aaa aaa\nbbb bbb bbb bbb bbb\n\n\n\n\nccc ccc ccc ccc") }
    val lineCount = text.count { it == '\n' } + 1
    ScrollableExample {
        DemoSection("Line numbers") {
            JScrollPane(Modifier.fillMaxWidth().height(190.dp), horizontalScrollBarPolicy = SwingScrollBarPolicy.Never, border = null) {
                Row(Modifier.fillMaxWidth()) {
                    Column(
                        Modifier
                            .width(38.dp)
                            .background(look.colors.panelBackground)
                            .padding(vertical = 4.dp, horizontal = 4.dp),
                    ) {
                        (1..lineCount).forEach { number ->
                            JLabel(
                                number.toString(),
                                Modifier.height(18.dp).fillMaxWidth(),
                                fontSize = 11.sp,
                                fontWeight = null,
                                color = look.colors.disabledForeground,
                                horizontalAlignment = Alignment.End,
                            )
                        }
                    }
                    BasicTextField(
                        value = text,
                        onValueChange = { text = it },
                        modifier = Modifier.weight(1f).horizontalScroll(rememberScrollState()).padding(4.dp),
                        textStyle = TextStyle(
                            color = look.colors.fieldForeground,
                            fontSize = 12.sp,
                            fontFamily = FontFamily.Monospace,
                            lineHeight = 18.sp,
                        ),
                        cursorBrush = SolidColor(look.colors.fieldForeground),
                        minLines = 8,
                        maxLines = Int.MAX_VALUE,
                    )
                }
            }
            HintText("The gutter is rebuilt from the number of newline characters; scroll rows move together with the text.")
        }
        OutputBox("$lineCount lines")
    }
}

@Composable
fun LineSpacingTip() {
    var spacing by remember { mutableIntStateOf(100) }
    val look = LocalSwingLookAndFeel.current
    val lineHeight = (16f * spacing / 100f).sp
    ScrollableExample {
        DemoSection("Line spacing") {
            LabeledRow("Spacing:") {
                JSlider(spacing, { spacing = it }, Modifier.width(250.dp), min = 100, max = 250, majorTickSpacing = 50, paintTicks = true)
                JLabel("${spacing / 100f}×")
            }
            Box(
                Modifier
                    .fillMaxWidth()
                    .background(look.colors.fieldBackground)
                    .border(1.dp, look.colors.fieldBorder)
                    .padding(8.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    BasicText(
                        "12341234\n1234 567890 5555 66666 77777\n88 999999",
                        style = TextStyle(color = look.colors.foreground, fontSize = 14.sp, lineHeight = lineHeight),
                    )
                    BasicText(
                        "134500698 — a red paragraph follows the same line spacing",
                        style = TextStyle(color = Color(0xFFC62828), fontSize = 18.sp, lineHeight = lineHeight),
                    )
                }
            }
            HintText("TextStyle.lineHeight scales the leading of every paragraph, mirroring StyleConstants.setLineSpacing.")
        }
    }
}

@Composable
fun LineSplittingLabelTip() {
    val look = LocalSwingLookAndFeel.current
    val measurer = rememberTextMeasurer()
    ScrollableExample {
        DemoSection("Line-splitting label") {
            Row(Modifier.fillMaxWidth().height(200.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("ABC" to false, "DEF" to true).forEach { (text, tricolor) ->
                    Canvas(
                        Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .background(Color.White)
                            .border(1.dp, look.colors.border),
                    ) {
                        val layout = measurer.measure(
                            text = text,
                            style = TextStyle(
                                fontSize = 64.sp,
                                fontFamily = FontFamily.Serif,
                                fontWeight = FontWeight.Bold,
                                color = Color.Black,
                            ),
                            softWrap = false,
                            maxLines = 1,
                            density = this,
                        )
                        val left = (size.width - layout.size.width) / 2f
                        val top = (size.height - layout.size.height) / 2f
                        val bottom = top + layout.size.height
                        drawText(layout, topLeft = Offset(left, top))
                        if (tricolor) {
                            clipRect(top = top, bottom = top + layout.size.height / 3f) {
                                drawText(layout, topLeft = Offset(left, top), color = Color(0xFF1565C0))
                            }
                            clipRect(top = bottom - layout.size.height / 3f, bottom = bottom) {
                                drawText(layout, topLeft = Offset(left, top), color = Color(0xFFC62828))
                            }
                        } else {
                            clipRect(top = top, bottom = top + layout.size.height / 2f) {
                                drawText(layout, topLeft = Offset(left, top), color = Color(0xFFC62828))
                            }
                        }
                    }
                }
            }
            HintText("Canvas clip rectangles split the same glyph outline; the second panel adds a third colour band.")
        }
        OutputBox("Two-, three- and single-colour glyph bands")
    }
}

@Composable
fun LineWrapListEditorTip() {
    var items by remember { mutableStateOf(g12ColorItems.take(8)) }
    var selected by remember { mutableIntStateOf(0) }
    var draft by remember { mutableStateOf(items[0].name) }
    var editing by remember { mutableStateOf(false) }
    ScrollableExample {
        DemoSection("Line-wrapping list editor") {
            JScrollPane(Modifier.fillMaxWidth().height(170.dp), border = null) {
                JList(
                    items = items,
                    selectedIndices = setOf(selected),
                    onSelectionChange = {
                        selected = it.firstOrNull() ?: selected
                        draft = items[selected].name
                        editing = false
                    },
                    cell = { _, item ->
                        Row(
                            Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            G12Swatch(item.color, Modifier.size(12.dp))
                            JLabel(item.name, fontSize = 11.sp, fontWeight = null, maxLines = 1)
                        }
                    },
                )
            }
            DemoRow {
                JButton("Rename selected", { editing = !editing })
                JLabel(items[selected].name, fontSize = 11.sp)
            }
            if (editing) {
                JTextArea(
                    draft,
                    { draft = it },
                    Modifier.fillMaxWidth().height(52.dp),
                    rows = 2,
                    lineWrap = true,
                )
                DemoRow {
                    JButton("Apply", {
                        val title = draft.ifBlank { items[selected].name }
                        items = items.toMutableList().also {
                            it[selected] = it[selected].copy(name = title)
                        }
                        editing = false
                    })
                    JButton("Cancel", {
                        draft = items[selected].name
                        editing = false
                    })
                }
            }
            HintText("The embedded editor is a wrapping text area, unlike the single-line default cell editor.")
        }
        OutputBox("Selected: ${items[selected].name}")
    }
}

@Composable
fun LineWrapToolTipTip() {
    val longText = "A " + (1..10).joinToString(" ") { "very" } + " long tooltip that must be line wrap"
    var showLong by remember { mutableStateOf(true) }
    var fieldText by remember { mutableStateOf(longText) }
    val shownTip = if (showLong) longText else "ToolTipText: short"
    ScrollableExample {
        DemoSection("Line-wrapping tooltip") {
            JCheckBox("Show long text", showLong, { showLong = it })
            JButton("Toggle tooltip", { showLong = !showLong }, toolTipText = shownTip)
            JTextField(fieldText, { fieldText = it }, Modifier.fillMaxWidth(), toolTipText = shownTip)
            JToolTip(
                text = shownTip,
                modifier = Modifier.width(200.dp),
            )
            JToolTip(text = "ToolTipText: short")
            HintText("Constraining the tooltip bubble to 200dp makes the long text wrap onto several lines.")
        }
        OutputBox("Tooltip width: 200dp / ${if (showLong) "long" else "short"} text")
    }
}

@Composable
fun ListCellAnimationTip() {
    val look = LocalSwingLookAndFeel.current
    val items = remember {
        listOf(
            "123412354151434",
            "5678474567356723456245624",
            "123412354151435467769780896786789567847456735672245624",
            "7808967867895678474624",
            "1234541956723624",
            "abc, 12345, 4567890",
            "abc def ghi jkl mno pqr stu",
        )
    }
    var selected by remember { mutableIntStateOf(2) }
    val transition = rememberInfiniteTransition(label = "list-cell-animation")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1400, easing = LinearEasing), RepeatMode.Restart),
        label = "marquee-phase",
    )
    ScrollableExample {
        DemoSection("Selected list cell animation") {
            JScrollPane(Modifier.fillMaxWidth().height(170.dp), border = null) {
                JList(
                    items = items,
                    selectedIndices = setOf(selected),
                    onSelectionChange = { selected = it.firstOrNull() ?: selected },
                    cell = { index, item ->
                        val active = index == selected
                        Row(
                            Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Canvas(Modifier.size(13.dp)) {
                                val radius = size.minDimension / 2f
                                val center = Offset(size.width / 2f, size.height / 2f)
                                repeat(8) { dot ->
                                    val angle = (dot / 8f + phase) * (2f * kotlin.math.PI.toFloat())
                                    drawCircle(
                                        color = if (active) {
                                            Color(0xFF555555).copy(alpha = 0.15f + dot * 0.1f)
                                        } else {
                                            Color(0xFF999999)
                                        },
                                        radius = radius / 4f,
                                        center = Offset(
                                            center.x + radius * 0.6f * kotlin.math.cos(angle),
                                            center.y + radius * 0.6f * kotlin.math.sin(angle),
                                        ),
                                    )
                                }
                            }
                            Box(Modifier.weight(1f).clipToBounds()) {
                                BasicText(
                                    text = item,
                                    modifier = Modifier.graphicsLayer {
                                        translationX = if (active) -phase * 90f else 0f
                                    },
                                    style = TextStyle(
                                        color = if (active) look.colors.selectionForeground else look.colors.foreground,
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Normal,
                                    ),
                                    maxLines = 1,
                                )
                            }
                        }
                    },
                )
            }
            HintText("Only the selected row animates: a rotating dot ring and a marquee offset driven by one transition.")
        }
        OutputBox("Selected: ${items[selected]}")
    }
}

@Composable
fun ListCellHyperlinkListenerTip() {
    val look = LocalSwingLookAndFeel.current
    val sites = remember {
        listOf(
            "aterai" to listOf("https://ateraimemo.com", "https://github.com/aterai"),
            "example" to listOf("http://www.example.com", "https://www.example.com"),
        )
    }
    var selected by remember { mutableIntStateOf(0) }
    var message by remember { mutableStateOf("Click one of the links below.") }
    ScrollableExample {
        DemoSection("Hyperlinks in a list cell") {
            JScrollPane(Modifier.fillMaxWidth().height(110.dp), border = null) {
                JList(
                    items = sites,
                    selectedIndices = setOf(selected),
                    onSelectionChange = { selected = it.firstOrNull() ?: selected },
                    cell = { _, site ->
                        Row(
                            Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            JLabel(site.first, fontSize = 12.sp)
                            JLabel("${site.second.size} links", fontSize = 10.sp, color = look.colors.disabledForeground)
                        }
                    },
                )
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                sites[selected].second.forEach { url ->
                    JLabel(
                        "<html><u>$url</u></html>",
                        Modifier.clickable { message = "You clicked the link with the URL $url" },
                        color = look.colors.link,
                        fontSize = 11.sp,
                        fontWeight = null,
                    )
                }
            }
            HintText("Each visible URL is an independent click target; the selected site determines which links are shown.")
        }
        OutputBox(message)
    }
}

@Composable
fun ListCellItemCheckBoxesTip() {
    val look = LocalSwingLookAndFeel.current
    var checked by remember { mutableStateOf(setOf(1, 3)) }
    var selected by remember { mutableStateOf(setOf(0)) }
    var message by remember { mutableStateOf("Click a tile to select it; toggle its checkbox independently.") }
    ScrollableExample {
        DemoSection("Checkboxes in grid list cells") {
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                g12ColorItems.chunked(4).forEachIndexed { rowIndex, row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        row.forEachIndexed { columnIndex, item ->
                            val index = rowIndex * 4 + columnIndex
                            Box(
                                Modifier
                                    .width(86.dp)
                                    .height(50.dp)
                                    .background(
                                        if (index in selected) look.colors.selectionBackground
                                        else look.colors.fieldBackground,
                                    )
                                    .border(1.dp, look.colors.border)
                                    .clickable {
                                        selected = if (index in selected) selected - index else selected + index
                                    }
                                    .padding(3.dp),
                            ) {
                                Column {
                                    G12Swatch(item.color, Modifier.fillMaxWidth().height(18.dp))
                                    JCheckBox(
                                        item.name.take(7),
                                        index in checked,
                                        { on ->
                                            checked = if (on) checked + index else checked - index
                                        },
                                    )
                                }
                            }
                        }
                    }
                }
            }
            DemoRow {
                JButton("Info", {
                    val names = selected.sorted().mapNotNull { g12ColorItems.getOrNull(it)?.name }
                    message = "Selected: ${names.joinToString().ifEmpty { "(none)" }}"
                })
                JButton("Clear selection", { selected = emptySet() })
                JLabel("${checked.size} checked", fontSize = 11.sp)
            }
            HintText(message)
        }
    }
}

@Composable
fun ListComboBoxEditorTip() {
    var first by remember { mutableIntStateOf(0) }
    var second by remember { mutableIntStateOf(2) }
    ScrollableExample {
        DemoSection("JList as a combo box editor") {
            JLabel("JComboBox + ComboBoxEditor", fontSize = 11.sp)
            G12ColorCombo(g12ColorItems, first, { first = it }, Modifier.fillMaxWidth(), columns = 4)
            JLabel("JList + JPopupMenu", fontSize = 11.sp)
            G12ColorCombo(g12ColorItems, second, { second = it }, Modifier.fillMaxWidth(), columns = 5)
            HintText("Both editors open a grid of colour swatches; choosing a tile updates the closed field.")
        }
        OutputBox("First: ${g12ColorItems[first].name}\nSecond: ${g12ColorItems[second].name}")
    }
}

@Composable
fun ListEditorTip() {
    var items by remember { mutableStateOf(g12ColorItems.take(9)) }
    var selected by remember { mutableIntStateOf(0) }
    var draft by remember { mutableStateOf(items[0].name) }
    ScrollableExample {
        DemoSection("Editable list") {
            JScrollPane(Modifier.fillMaxWidth().height(180.dp), border = null) {
                JList(
                    items = items,
                    selectedIndices = if (selected >= 0) setOf(selected) else emptySet(),
                    onSelectionChange = {
                        selected = it.firstOrNull() ?: -1
                        draft = items.getOrNull(selected)?.name.orEmpty()
                    },
                    cell = { _, item ->
                        Row(
                            Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            G12Swatch(item.color, Modifier.size(12.dp))
                            JLabel(item.name, fontSize = 11.sp, fontWeight = null)
                        }
                    },
                )
            }
            LabeledRow("Title:") {
                JTextField(draft, { draft = it }, Modifier.width(220.dp))
                JButton("Rename", {
                    items = items.toMutableList().also { it[selected] = it[selected].copy(name = draft) }
                }, enabled = selected in items.indices && draft.isNotBlank())
            }
            DemoRow {
                JButton("Add", {
                    val next = G12ColorItem("item ${items.size + 1}", g12ColorItems[items.size % g12ColorItems.size].color)
                    items = items + next
                    selected = items.lastIndex
                    draft = next.name
                })
                JButton("Remove", {
                    items = items.toMutableList().also { it.removeAt(selected) }
                    selected = selected.coerceAtMost(items.lastIndex)
                    draft = items.getOrNull(selected)?.name.orEmpty()
                }, enabled = selected in items.indices)
                JLabel("${items.size} items", fontSize = 11.sp)
            }
            HintText("The selected title is edited externally and written back into the list model.")
        }
        OutputBox(items.getOrNull(selected)?.let { "${it.name} — selected" } ?: "No selection")
    }
}

@Composable
fun ListOverflowWithFadeScrollTip() {
    val look = LocalSwingLookAndFeel.current
    val names = remember { g12ColorItems.map { it.name } + (1..40).map { "font-$it" } }
    val plainScroll = rememberScrollState()
    val fadeScroll = rememberScrollState()
    var plainSelected by remember { mutableStateOf(setOf(0)) }
    var fadeSelected by remember { mutableStateOf(setOf(0)) }
    ScrollableExample {
        DemoSection("Overflow fade scroll") {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Column(Modifier.weight(1f)) {
                    JLabel("Plain", fontSize = 11.sp)
                    JScrollPane(
                        Modifier.fillMaxWidth().height(180.dp),
                        border = null,
                        verticalScrollState = plainScroll,
                    ) {
                        JList(names, plainSelected, { plainSelected = it })
                    }
                }
                Column(Modifier.weight(1f)) {
                    JLabel("Fade edges", fontSize = 11.sp)
                    Box(Modifier.fillMaxWidth().height(180.dp)) {
                        JScrollPane(
                            Modifier.fillMaxSize(),
                            border = null,
                            verticalScrollState = fadeScroll,
                        ) {
                            JList(names, fadeSelected, { fadeSelected = it })
                        }
                        if (fadeScroll.value > 0) {
                            Box(
                                Modifier
                                    .align(Alignment.TopCenter)
                                    .fillMaxWidth()
                                    .height(28.dp)
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(look.colors.fieldBackground, look.colors.fieldBackground.copy(alpha = 0f)),
                                        ),
                                    ),
                            )
                        }
                        if (fadeScroll.value < fadeScroll.maxValue) {
                            Box(
                                Modifier
                                    .align(Alignment.BottomCenter)
                                    .fillMaxWidth()
                                    .height(28.dp)
                                    .background(
                                        Brush.verticalGradient(
                                            listOf(look.colors.fieldBackground.copy(alpha = 0f), look.colors.fieldBackground),
                                        ),
                                    ),
                            )
                        }
                    }
                }
            }
            DemoRow {
                val scope = rememberCoroutineScope()
                JButton("Scroll fading list", {
                    scope.launch {
                        fadeScroll.animateScrollTo(
                            if (fadeScroll.value > 0) 0 else fadeScroll.maxValue,
                        )
                    }
                })
                JLabel("${fadeScroll.value} / ${fadeScroll.maxValue}", fontSize = 11.sp)
            }
            HintText("Gradient overlays appear only while content remains above or below the viewport.")
        }
    }
}
