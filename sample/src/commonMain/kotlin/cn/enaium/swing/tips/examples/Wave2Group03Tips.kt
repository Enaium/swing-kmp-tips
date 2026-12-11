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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cn.enaium.swing.SwingBorder
import cn.enaium.swing.SwingOrientation
import cn.enaium.swing.SwingSelectionMode
import cn.enaium.swing.components.JButton
import cn.enaium.swing.components.JCheckBox
import cn.enaium.swing.components.JColorChooser
import cn.enaium.swing.components.JComboBox
import cn.enaium.swing.components.JDesktopPane
import cn.enaium.swing.components.JDialog
import cn.enaium.swing.components.JInternalFrame
import cn.enaium.swing.components.JLabel
import cn.enaium.swing.components.JLayer
import cn.enaium.swing.components.JList
import cn.enaium.swing.components.JMenuBar
import cn.enaium.swing.components.JMenuModel
import cn.enaium.swing.components.JMenuItemModel
import cn.enaium.swing.components.JPanel
import cn.enaium.swing.components.JPopupMenu
import cn.enaium.swing.components.JRadioButton
import cn.enaium.swing.components.JScrollPane
import cn.enaium.swing.components.JSeparator
import cn.enaium.swing.components.JTab
import cn.enaium.swing.components.JTabbedPane
import cn.enaium.swing.components.JTable
import cn.enaium.swing.components.JTableColumn
import cn.enaium.swing.components.JTextField
import cn.enaium.swing.components.JToggleButton
import cn.enaium.swing.components.SwingTabPlacement
import cn.enaium.swing.theme.LocalSwingLookAndFeel
import cn.enaium.swing.tips.gallery.ColorSwatch
import cn.enaium.swing.tips.gallery.DemoRow
import cn.enaium.swing.tips.gallery.DemoSection
import cn.enaium.swing.tips.gallery.HintText
import cn.enaium.swing.tips.gallery.OutputBox
import cn.enaium.swing.tips.gallery.ScrollableExample
import cn.enaium.swing.tips.gallery.toHexRgb
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.min
import kotlin.math.sin

// ---------------------------------------------------------------------------
// Shared helpers
// ---------------------------------------------------------------------------

private data class Wave3ColorItem(val name: String, val color: Color)

private data class Wave3CheckNode(val label: String, val children: List<Wave3CheckNode> = emptyList())

private fun wave3Leaves(node: Wave3CheckNode): List<String> =
    if (node.children.isEmpty()) listOf(node.label) else node.children.flatMap { wave3Leaves(it) }

@Composable
private fun Wave3ColorDot(color: Color, size: Dp = 10.dp) {
    Box(Modifier.size(size).background(color).border(1.dp, Color(0x66000000)))
}

@Composable
private fun Wave3TriCheck(
    text: String,
    state: Int,
    onToggle: () -> Unit,
    enabled: Boolean = true,
) {
    val look = LocalSwingLookAndFeel.current
    val colors = look.colors
    Row(
        modifier = Modifier
            .clickable(enabled = enabled, onClick = onToggle)
            .padding(vertical = 1.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        Canvas(Modifier.size(13.dp)) {
            val stroke = 1.dp.toPx()
            drawRect(
                color = if (enabled) colors.fieldBorder else colors.disabledForeground,
                style = Stroke(stroke),
            )
            if (state == 2) {
                drawLine(
                    colors.accent,
                    Offset(size.width * 0.2f, size.height * 0.55f),
                    Offset(size.width * 0.45f, size.height * 0.78f),
                    strokeWidth = 1.5.dp.toPx(),
                    cap = StrokeCap.Round,
                )
                drawLine(
                    colors.accent,
                    Offset(size.width * 0.45f, size.height * 0.78f),
                    Offset(size.width * 0.82f, size.height * 0.22f),
                    strokeWidth = 1.5.dp.toPx(),
                    cap = StrokeCap.Round,
                )
            } else if (state == 1) {
                drawLine(
                    colors.accent,
                    Offset(size.width * 0.22f, size.height * 0.5f),
                    Offset(size.width * 0.78f, size.height * 0.5f),
                    strokeWidth = 2.dp.toPx(),
                )
            }
        }
        JLabel(text, color = if (enabled) colors.foreground else colors.disabledForeground)
    }
}

@Composable
private fun Wave3TreeRows(
    node: Wave3CheckNode,
    depth: Int,
    expanded: Set<String>,
    checked: Set<String>,
    parentChecks: Boolean,
    onToggleExpand: (String) -> Unit,
    onCheckedChange: (Set<String>, Boolean) -> Unit,
) {
    val look = LocalSwingLookAndFeel.current
    val leaves = wave3Leaves(node)
    val selectedLeaves = leaves.count { it in checked }
    Column(Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clickable(enabled = node.children.isNotEmpty()) { onToggleExpand(node.label) }
                .padding(start = (depth * 14).dp, top = 1.dp, bottom = 1.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            JLabel(
                text = if (node.children.isEmpty()) "   " else if (node.label in expanded) "▼ " else "▶ ",
                modifier = Modifier.width(22.dp),
                color = look.colors.foreground,
            )
            if (parentChecks && node.children.isNotEmpty()) {
                Wave3TriCheck(
                    text = node.label,
                    state = when (selectedLeaves) {
                        0 -> 0
                        leaves.size -> 2
                        else -> 1
                    },
                    onToggle = { onCheckedChange(leaves.toSet(), selectedLeaves != leaves.size) },
                )
            } else {
                JLabel(
                    text = node.label,
                    fontWeight = if (node.children.isEmpty()) null else look.metrics.fontWeight,
                )
            }
        }
        if (node.label in expanded) {
            node.children.forEach { child ->
                if (child.children.isEmpty()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(start = ((depth + 1) * 14).dp, top = 1.dp, bottom = 1.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        JCheckBox(
                            text = child.label,
                            checked = child.label in checked,
                            onCheckedChange = { onCheckedChange(setOf(child.label), it) },
                        )
                    }
                } else {
                    Wave3TreeRows(
                        node = child,
                        depth = depth + 1,
                        expanded = expanded,
                        checked = checked,
                        parentChecks = parentChecks,
                        onToggleExpand = onToggleExpand,
                        onCheckedChange = onCheckedChange,
                    )
                }
            }
        }
    }
}

private fun DrawScope.wave3CheckMark(color: Color) {
    drawLine(
        color,
        Offset(size.width * 0.2f, size.height * 0.52f),
        Offset(size.width * 0.44f, size.height * 0.75f),
        strokeWidth = 1.6.dp.toPx(),
        cap = StrokeCap.Round,
    )
    drawLine(
        color,
        Offset(size.width * 0.44f, size.height * 0.75f),
        Offset(size.width * 0.82f, size.height * 0.24f),
        strokeWidth = 1.6.dp.toPx(),
        cap = StrokeCap.Round,
    )
}

@Composable
private fun Wave3RolloverCheck(
    label: String,
    style: Int,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    val look = LocalSwingLookAndFeel.current
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .hoverable(interaction)
            .clickable { onCheckedChange(!checked) }
            .padding(vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Canvas(Modifier.size(18.dp)) {
            val fill = when {
                style == 1 && hovered -> Color(0x64FF9B9B)
                style == 3 && hovered -> look.colors.accent.copy(alpha = 0.35f)
                else -> look.colors.fieldBackground
            }
            drawRect(fill)
            drawRect(
                color = if (hovered) look.colors.fieldFocusedBorder else look.colors.fieldBorder,
                style = Stroke(1.dp.toPx()),
            )
            if (checked) {
                wave3CheckMark(look.colors.accent)
            } else if ((style == 1 || style == 2) && hovered) {
                wave3CheckMark(Color.Red.copy(alpha = 0.65f))
            }
        }
        JLabel(label)
    }
}

@Composable
private fun Wave3InteriorToggle(
    text: String,
    checked: Boolean,
    onToggle: () -> Unit,
    circle: Boolean = false,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF77B255))
            .clickable(onClick = onToggle)
            .padding(horizontal = 4.dp, vertical = 2.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        Canvas(Modifier.size(13.dp)) {
            if (circle) {
                drawCircle(Color.Blue, radius = size.minDimension / 2f)
                if (checked) {
                    drawCircle(
                        Color.White,
                        radius = size.minDimension * 0.22f,
                        style = Stroke(1.4.dp.toPx()),
                    )
                }
            } else {
                drawRect(Color.Blue)
                if (checked) wave3CheckMark(Color.White)
            }
        }
        JLabel(text, color = Color.Red)
    }
}

private class Wave3DotIcon(private val color: Color) : Painter() {
    override val intrinsicSize: Size = Size(14f, 14f)

    override fun DrawScope.onDraw() {
        drawCircle(
            color = color,
            radius = size.minDimension / 2f - 1.dp.toPx(),
            center = Offset(size.width / 2f, size.height / 2f),
        )
    }
}

@Composable
private fun Wave3SpinnerCell(
    title: String,
    progress: Float,
    color: Color,
    material: Boolean,
    ring: Boolean,
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        Canvas(Modifier.size(56.dp)) {
            val stroke = 4.dp.toPx()
            val inset = stroke / 2f
            val diameter = size.minDimension - stroke
            if (ring) {
                drawArc(
                    color = Color(0xFFD2D2D2),
                    startAngle = 0f,
                    sweepAngle = 360f,
                    useCenter = false,
                    topLeft = Offset(inset, inset),
                    size = Size(diameter, diameter),
                    style = Stroke(stroke),
                )
            }
            val start = if (material) -progress * 720f else -progress * 360f
            val sweep = if (material) 30f + 240f * abs(sin(progress * PI)).toFloat() else 90f
            drawArc(
                color = color,
                startAngle = start,
                sweepAngle = sweep,
                useCenter = false,
                topLeft = Offset(inset, inset),
                size = Size(diameter, diameter),
                style = Stroke(width = stroke, cap = StrokeCap.Round),
            )
        }
        JLabel(title, fontSize = 10.sp)
    }
}

@Composable
private fun Wave3ResourcePreview(found: Boolean, modifier: Modifier = Modifier) {
    Canvas(modifier.background(Color(0xFFF4F8FB)).border(1.dp, Color(0xFF9FB7C9))) {
        if (found) {
            drawCircle(Color(0xFF2ECC71), radius = size.minDimension * 0.34f, center = center)
            drawCircle(
                Color.White,
                radius = size.minDimension * 0.12f,
                center = Offset(center.x - size.minDimension * 0.12f, center.y - size.minDimension * 0.1f),
            )
            drawCircle(
                Color(0xFF1E8449),
                radius = size.minDimension * 0.17f,
                center = Offset(center.x + size.minDimension * 0.24f, center.y + size.minDimension * 0.08f),
            )
        } else {
            drawRect(Color(0xFFFFE0E0))
            drawLine(
                Color.Red,
                Offset(size.width * 0.2f, size.height * 0.2f),
                Offset(size.width * 0.8f, size.height * 0.8f),
                strokeWidth = 3.dp.toPx(),
            )
            drawLine(
                Color.Red,
                Offset(size.width * 0.8f, size.height * 0.2f),
                Offset(size.width * 0.2f, size.height * 0.8f),
                strokeWidth = 3.dp.toPx(),
            )
        }
    }
}

private fun wave3Gray(color: Color, variant: Int): Color {
    val r = color.red
    val g = color.green
    val b = color.blue
    val value = when (variant) {
        0 -> 0.299f * r + 0.587f * g + 0.114f * b
        1 -> (r + g + b) / 3f
        2 -> (0.299f * r + 0.587f * g + 0.114f * b) * 0.5f + 0.5f
        3 -> (0.299f * r + 0.587f * g + 0.114f * b) * 0.5f + 0.8f * 0.5f
        else -> (2f * r + 4f * g + b) / 7f
    }
    return Color(value.coerceIn(0f, 1f), value.coerceIn(0f, 1f), value.coerceIn(0f, 1f))
}

@Composable
private fun Wave3PatternSwatch(grayVariant: Int?, modifier: Modifier = Modifier.size(54.dp)) {
    val colors = listOf(
        Color(0xFFE74C3C),
        Color(0xFFF1C40F),
        Color(0xFF2ECC71),
        Color(0xFF3498DB),
        Color(0xFF9B59B6),
    )
    Canvas(modifier.border(1.dp, Color(0xFF9FB7C9))) {
        drawRect(Color.White)
        colors.forEachIndexed { index, color ->
            val angle = index * (2 * PI / colors.size).toFloat()
            val center = Offset(
                size.width / 2f + cos(angle) * size.minDimension * 0.22f,
                size.height / 2f + sin(angle) * size.minDimension * 0.22f,
            )
            drawCircle(
                color = if (grayVariant == null) color else wave3Gray(color, grayVariant),
                radius = size.minDimension * 0.19f,
                center = center,
            )
        }
    }
}

private fun wave3Mix(first: Color, second: Color, fraction: Float): Color {
    val f = fraction.coerceIn(0f, 1f)
    return Color(
        first.red + (second.red - first.red) * f,
        first.green + (second.green - first.green) * f,
        first.blue + (second.blue - first.blue) * f,
    )
}

@Composable
private fun Wave3ChannelBar(progress: Int, swapChannels: Boolean, modifier: Modifier = Modifier) {
    Canvas(modifier.border(1.dp, Color(0xFF9CA3AF))) {
        drawRect(Color(0xFFE5E7EB))
        val filled = size.width * progress / 100f
        var x = 0f
        while (x < filled) {
            val color = wave3Mix(Color(0xFF3498DB), Color(0xFFEF4444), x / size.width)
            val output = if (swapChannels) Color(color.green, color.red, color.blue) else color
            val width = min(3f, filled - x).coerceAtLeast(1f)
            drawRect(output, topLeft = Offset(x, 0f), size = Size(width, size.height))
            x += 3f
        }
    }
}

private fun wave3IsLeapYear(year: Int): Boolean =
    (year % 4 == 0 && year % 100 != 0) || year % 400 == 0

private fun wave3DaysInMonth(year: Int, month: Int): Int = when (month) {
    1, 3, 5, 7, 8, 10, 12 -> 31
    4, 6, 9, 11 -> 30
    else -> if (wave3IsLeapYear(year)) 29 else 28
}

/** Zero-based weekday (Sunday = 0) of the first day of the month. */
private fun wave3FirstWeekday(year: Int, month: Int): Int {
    var y = year
    var m = month
    if (m < 3) {
        m += 12
        y -= 1
    }
    val k = y % 100
    val j = y / 100
    val h = (1 + 13 * (m + 1) / 5 + k + k / 4 + j / 4 + 5 * j) % 7
    return (h + 6) % 7
}

private fun wave3AddMonth(year: Int, month: Int, delta: Int): Pair<Int, Int> {
    val total = year * 12 + (month - 1) + delta
    return (total / 12) to (total % 12 + 1)
}

// ---------------------------------------------------------------------------
// 1. CheckBoxForMultipleSelectionsInListCell
// ---------------------------------------------------------------------------

@Composable
fun CheckBoxForMultipleSelectionsInListCellTip() {
    val items = remember {
        listOf(
            Wave3ColorItem("red", Color.Red),
            Wave3ColorItem("green", Color(0xFF22C55E)),
            Wave3ColorItem("blue", Color(0xFF2563EB)),
            Wave3ColorItem("cyan", Color.Cyan),
            Wave3ColorItem("orange", Color(0xFFF97316)),
            Wave3ColorItem("pink", Color(0xFFEC4899)),
            Wave3ColorItem("yellow", Color(0xFFEAB308)),
        )
    }
    var selected by remember { mutableStateOf(setOf(0, 2)) }
    ScrollableExample {
        DemoSection("Check boxes inside list cells") {
            JScrollPane(Modifier.fillMaxWidth().height(190.dp), border = null) {
                JList(
                    items = items,
                    selectedIndices = selected,
                    onSelectionChange = { selected = it },
                    selectionMode = SwingSelectionMode.MultipleInterval,
                    cell = { index, item ->
                        val interaction = remember(index) { MutableInteractionSource() }
                        val hovered by interaction.collectIsHoveredAsState()
                        Row(
                            modifier = Modifier.fillMaxWidth().height(17.dp).hoverable(interaction),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            if (index in selected || hovered) {
                                JCheckBox(
                                    text = "",
                                    checked = index in selected,
                                    onCheckedChange = { on ->
                                        selected = if (on) selected + index else selected - index
                                    },
                                )
                            } else {
                                Spacer(Modifier.width(20.dp))
                            }
                            Spacer(Modifier.width(4.dp))
                            Wave3ColorDot(item.color)
                            Spacer(Modifier.width(4.dp))
                            JLabel(item.name)
                        }
                    },
                )
            }
            HintText("The check box appears on selected or hovered cells and toggles that row independently.")
        }
        OutputBox("Selected: " + selected.sorted().joinToString { items[it].name })
    }
}

// ---------------------------------------------------------------------------
// 2. CheckBoxGroupEnabling
// ---------------------------------------------------------------------------

@Composable
fun CheckBoxGroupEnablingTip() {
    val groups = listOf(
        "colors" to listOf("blue", "violet", "red", "yellow"),
        "sports" to listOf("basketball", "soccer", "football", "hockey"),
        "food" to listOf("hot dogs", "pizza", "ravioli", "bananas"),
    )
    var enabledGroups by remember { mutableStateOf(setOf("colors")) }
    var checked by remember { mutableStateOf(setOf("blue")) }
    ScrollableExample {
        DemoSection("Parent check box enables its group") {
            groups.forEach { (group, children) ->
                JCheckBox(
                    text = "$group (group)",
                    checked = group in enabledGroups,
                    onCheckedChange = { on ->
                        enabledGroups = if (on) enabledGroups + group else enabledGroups - group
                    },
                )
                Column(
                    modifier = Modifier.fillMaxWidth().padding(start = 18.dp),
                    verticalArrangement = Arrangement.spacedBy(1.dp),
                ) {
                    children.forEach { child ->
                        JCheckBox(
                            text = child,
                            checked = child in checked,
                            onCheckedChange = { on ->
                                checked = if (on) checked + child else checked - child
                            },
                            enabled = group in enabledGroups,
                        )
                    }
                }
            }
            HintText("Checking a group enables its children; clearing the group disables them without changing their checks.")
        }
        OutputBox("Enabled groups: ${enabledGroups.joinToString()} | Checked: ${checked.sorted().joinToString()}")
    }
}

// ---------------------------------------------------------------------------
// 3. CheckBoxMenuItemIcon
// ---------------------------------------------------------------------------

@Composable
fun CheckBoxMenuItemIconTip() {
    var menuChecked by remember { mutableStateOf(true) }
    var defaultChecked by remember { mutableStateOf(false) }
    var standalone by remember { mutableStateOf(true) }
    val onIcon = remember { Wave3DotIcon(Color(0xFFF59E0B)) }
    val offIcon = remember { Wave3DotIcon(Color(0xFF9CA3AF)) }
    val menu = JMenuModel(
        title = "JMenu",
        items = listOf(
            JMenuItemModel.CheckBox("default", checked = defaultChecked, onClick = { defaultChecked = !defaultChecked }),
            JMenuItemModel.CheckBox(
                text = "checkIcon test",
                checked = menuChecked,
                onClick = { menuChecked = !menuChecked },
                icon = if (menuChecked) onIcon else offIcon,
            ),
        ),
    )
    val menu2 = JMenuModel(
        title = "JMenu2",
        items = listOf(
            JMenuItemModel.CheckBox(
                text = "setIcon",
                checked = menuChecked,
                onClick = { menuChecked = !menuChecked },
                icon = if (menuChecked) onIcon else offIcon,
            ),
        ),
    )
    ScrollableExample {
        DemoSection("Check box menu item icons") {
            JMenuBar(menus = listOf(menu, menu2))
            DemoRow {
                Canvas(Modifier.size(16.dp)) {
                    drawCircle(
                        color = if (standalone) Color(0xFFF59E0B) else Color(0xFF9CA3AF),
                        radius = size.minDimension / 2f - 1.dp.toPx(),
                    )
                }
                JCheckBox("JCheckBox#setIcon(...)", standalone, { standalone = it })
            }
            HintText("JMenuItemModel.CheckBox accepts a Painter, so the check mark can be replaced by a generated dot icon.")
        }
        OutputBox("default=$defaultChecked | icon item=$menuChecked | standalone=$standalone")
    }
}

// ---------------------------------------------------------------------------
// 4. CheckBoxNodeEditor
// ---------------------------------------------------------------------------

@Composable
fun CheckBoxNodeEditorTip() {
    val root = remember {
        Wave3CheckNode(
            "JTree",
            listOf(
                Wave3CheckNode("colors", listOf(Wave3CheckNode("blue"), Wave3CheckNode("violet"), Wave3CheckNode("red"))),
                Wave3CheckNode("sports", listOf(Wave3CheckNode("basketball"), Wave3CheckNode("soccer"), Wave3CheckNode("hockey"))),
                Wave3CheckNode("food", listOf(Wave3CheckNode("hot dogs"), Wave3CheckNode("pizza"), Wave3CheckNode("bananas"))),
            ),
        )
    }
    var expanded by remember { mutableStateOf(setOf("JTree", "colors", "sports", "food")) }
    var checked by remember { mutableStateOf(setOf("blue")) }
    ScrollableExample {
        DemoSection("Check box tree editor") {
            JScrollPane(Modifier.fillMaxWidth().height(200.dp), border = null) {
                Column(Modifier.fillMaxWidth().padding(4.dp)) {
                    Wave3TreeRows(
                        node = root,
                        depth = 0,
                        expanded = expanded,
                        checked = checked,
                        parentChecks = true,
                        onToggleExpand = { name ->
                            expanded = if (name in expanded) expanded - name else expanded + name
                        },
                        onCheckedChange = { names, value ->
                            checked = if (value) checked + names else checked - names
                        },
                    )
                }
            }
            HintText("A parent check box edits every descendant; a mixed state is drawn as a horizontal dash.")
        }
        OutputBox("Checked leaves: ${checked.sorted().joinToString().ifEmpty { "(none)" }}")
    }
}

// ---------------------------------------------------------------------------
// 5. CheckBoxNodeTree
// ---------------------------------------------------------------------------

@Composable
fun CheckBoxNodeTreeTip() {
    val root = remember {
        Wave3CheckNode(
            "JTree",
            listOf(
                Wave3CheckNode("colors", listOf(Wave3CheckNode("blue"), Wave3CheckNode("violet"), Wave3CheckNode("red"))),
                Wave3CheckNode("sports", listOf(Wave3CheckNode("basketball"), Wave3CheckNode("soccer"), Wave3CheckNode("football"))),
                Wave3CheckNode("food", listOf(Wave3CheckNode("hot dogs"), Wave3CheckNode("pizza"), Wave3CheckNode("ravioli"))),
            ),
        )
    }
    var expanded by remember { mutableStateOf(setOf("JTree", "colors", "sports", "food")) }
    var checked by remember { mutableStateOf(setOf("basketball", "soccer")) }
    ScrollableExample {
        DemoSection("Check boxes as tree leaf nodes") {
            JScrollPane(Modifier.fillMaxWidth().height(190.dp), border = null) {
                Column(Modifier.fillMaxWidth().padding(4.dp)) {
                    Wave3TreeRows(
                        node = root,
                        depth = 0,
                        expanded = expanded,
                        checked = checked,
                        parentChecks = false,
                        onToggleExpand = { name ->
                            expanded = if (name in expanded) expanded - name else expanded + name
                        },
                        onCheckedChange = { names, value ->
                            checked = if (value) checked + names else checked - names
                        },
                    )
                }
            }
            HintText("Only leaves render check boxes; branch rows keep the ordinary tree labels and toggle expansion.")
        }
        OutputBox("Checked leaves: ${checked.sorted().joinToString().ifEmpty { "(none)" }}")
    }
}

// ---------------------------------------------------------------------------
// 6. CheckBoxRolloverIcon
// ---------------------------------------------------------------------------

@Composable
fun CheckBoxRolloverIconTip() {
    val labels = listOf(
        "Default",
        "setRolloverIcon(...)",
        "UIManager CheckBox.icon",
        "Nimbus overrides",
    )
    var checked by remember { mutableStateOf(setOf(0, 2)) }
    ScrollableExample {
        DemoSection("Check box rollover icons") {
            labels.forEachIndexed { index, label ->
                Wave3RolloverCheck(
                    label = label,
                    style = index,
                    checked = index in checked,
                    onCheckedChange = { on ->
                        checked = if (on) checked + index else checked - index
                    },
                )
            }
            HintText("Hover each row: the custom icons add a coloured interior, an overlay check mark or a Nimbus-like fill.")
        }
        OutputBox("Checked rows: ${checked.sorted().joinToString().ifEmpty { "(none)" }}")
    }
}

// ---------------------------------------------------------------------------
// 7. CheckBoxRowFilter
// ---------------------------------------------------------------------------

@Composable
fun CheckBoxRowFilterTip() {
    val data = listOf(
        Triple("aaa", 12, true),
        Triple("bbb", 5, false),
        Triple("CCC", 92, true),
        Triple("DDD", 0, false),
    )
    var checked by remember { mutableStateOf(setOf(0, 2)) }
    var selectedRow by remember { mutableStateOf<Triple<String, Int, Boolean>?>(data.first()) }
    val visible = data.filterIndexed { index, _ -> index in checked }
    ScrollableExample {
        DemoSection("Selector: check rows to include") {
            data.forEachIndexed { index, row ->
                JCheckBox(
                    text = "${row.first}  (${row.second})",
                    checked = index in checked,
                    onCheckedChange = { on ->
                        checked = if (on) checked + index else checked - index
                    },
                )
            }
        }
        DemoSection("Viewer: filtered by the check column") {
            JScrollPane(Modifier.fillMaxWidth().height(130.dp), border = null) {
                JTable(
                    columns = listOf(
                        JTableColumn("String", width = 160.dp),
                        JTableColumn("Integer", width = 100.dp),
                    ),
                    rows = visible.map { listOf(it.first, it.second.toString()) },
                    selectedRow = visible.indexOf(selectedRow).takeIf { it >= 0 },
                    onSelectedRowChange = { index -> selectedRow = index?.let(visible::get) },
                )
            }
            HintText("The selector table's first column acts as a RowFilter; the viewer hides unchecked rows.")
        }
        OutputBox("Visible rows: ${visible.size} / ${data.size}")
    }
}

// ---------------------------------------------------------------------------
// 8. CheckBoxesInTableCell
// ---------------------------------------------------------------------------

@Composable
fun CheckBoxesInTableCellTip() {
    var modes by remember {
        mutableStateOf(linkedMapOf("owner" to 7, "group" to 6, "other" to 5))
    }
    ScrollableExample {
        DemoSection("Check boxes in a table cell") {
            Row(Modifier.fillMaxWidth().background(LocalSwingLookAndFeel.current.colors.tableHeaderBackground).padding(4.dp)) {
                JLabel("user", Modifier.width(80.dp))
                JLabel("rwx", fontWeight = null)
            }
            modes.forEach { (user, mode) ->
                Row(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 1.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    JLabel(user, Modifier.width(80.dp))
                    listOf("r" to 4, "w" to 2, "x" to 1).forEach { (symbol, bit) ->
                        JCheckBox(
                            text = symbol,
                            checked = mode and bit != 0,
                            onCheckedChange = { on ->
                                val next = if (on) mode or bit else mode and bit.inv()
                                modes = LinkedHashMap(modes).also { it[user] = next }
                            },
                        )
                    }
                    JLabel("  mode $mode", color = LocalSwingLookAndFeel.current.colors.disabledForeground)
                }
            }
            HintText("Each cell holds three independent check boxes; r=4, w=2 and x=1 are combined into the mode value.")
        }
        OutputBox(modes.entries.joinToString(" | ") { "${it.key}=${it.value}" })
    }
}

// ---------------------------------------------------------------------------
// 9. CheckButtonToggleGroup
// ---------------------------------------------------------------------------

@Composable
fun CheckButtonToggleGroupTip() {
    val styles = listOf("Bold", "Italic", "Underline")
    val foods = listOf("hot dogs", "pizza", "ravioli", "bananas")
    var single by remember { mutableIntStateOf(1) }
    var multiple by remember { mutableStateOf(setOf(1)) }
    ScrollableExample {
        DemoSection("Single selection group") {
            DemoRow {
                styles.forEachIndexed { index, title ->
                    JToggleButton(
                        text = title,
                        selected = single == index,
                        onSelectedChange = {
                            single = if (single == index) -1 else index
                        },
                    )
                }
            }
            HintText("Clicking the selected toggle again clears the group, like the custom ButtonGroup in the example.")
        }
        DemoSection("Multiple selection group") {
            DemoRow {
                foods.forEachIndexed { index, title ->
                    JToggleButton(
                        text = title,
                        selected = index in multiple,
                        onSelectedChange = { on ->
                            multiple = if (on) multiple + index else multiple - index
                        },
                    )
                }
            }
            HintText("A check icon in the leading area distinguishes selected toggle buttons.")
        }
        OutputBox("Single: ${styles.getOrNull(single) ?: "(none)"} | Multiple: ${multiple.sorted().joinToString { foods[it] }}")
    }
}

// ---------------------------------------------------------------------------
// 10. CheckIconInteriorBackground
// ---------------------------------------------------------------------------

@Composable
fun CheckIconInteriorBackgroundTip() {
    var checks by remember { mutableStateOf(setOf(0)) }
    var radio by remember { mutableIntStateOf(0) }
    ScrollableExample {
        DemoSection("CheckBox and RadioButton colour keys") {
            listOf("JCheckBox1", "JCheckBox2", "JCheckBox3").forEachIndexed { index, text ->
                Wave3InteriorToggle(
                    text = text,
                    checked = index in checks,
                    onToggle = {
                        checks = if (index in checks) checks - index else checks + index
                    },
                )
            }
            Spacer(Modifier.height(4.dp))
            listOf("JRadioButton1", "JRadioButton2", "JRadioButton3").forEachIndexed { index, text ->
                Wave3InteriorToggle(
                    text = text,
                    checked = radio == index,
                    onToggle = { radio = index },
                    circle = true,
                )
            }
            HintText("foreground=red paints the label, background=green paints the control surface, interiorBackground=blue paints the box.")
        }
        OutputBox("CheckBox.foreground=RED | CheckBox.background=GREEN | CheckBox.interiorBackground=BLUE")
    }
}

// ---------------------------------------------------------------------------
// 11. CheckableComboBoxEditor
// ---------------------------------------------------------------------------

private data class Wave3ComboEntry(val text: String, val enabled: Boolean, val editable: Boolean)

@Composable
fun CheckableComboBoxEditorTip() {
    var items by remember {
        mutableStateOf(
            listOf(
                Wave3ComboEntry("00000", true, true),
                Wave3ComboEntry("11111", true, false),
                Wave3ComboEntry("22222", false, true),
                Wave3ComboEntry("33333", false, false),
            ),
        )
    }
    var selected by remember { mutableIntStateOf(0) }
    val labels = items.map { "${it.text}: ${it.enabled}, ${it.editable}" }
    val current = items[selected.coerceIn(0, items.lastIndex)]
    fun update(value: Wave3ComboEntry) {
        items = items.mapIndexed { index, entry -> if (index == selected) value else entry }
    }
    ScrollableExample {
        DemoSection("setEditable(false), setRenderer(...)") {
            JComboBox(labels, selected, { selected = it }, modifier = Modifier.width(260.dp))
            DemoRow {
                JCheckBox("enabled", current.enabled, {}, enabled = false)
                JCheckBox("editable", current.editable, {}, enabled = false)
                JLabel(current.text)
            }
        }
        DemoSection("setEditable(true), setRenderer(...), setEditor(...)") {
            JComboBox(labels, selected, { selected = it }, modifier = Modifier.width(260.dp))
            DemoRow {
                JCheckBox("enabled", current.enabled, { update(current.copy(enabled = it)) })
                JCheckBox("editable", current.editable, { update(current.copy(editable = it)) }, enabled = current.enabled)
                JTextField(
                    value = current.text,
                    onValueChange = { update(current.copy(text = it)) },
                    modifier = Modifier.width(120.dp),
                    enabled = current.enabled,
                    editable = current.editable,
                )
            }
            HintText("The editor check boxes edit the selected model item and apply the same enable/editable state to the text field.")
        }
        OutputBox("Selected: ${current.text} | enabled=${current.enabled} | editable=${current.editable}")
    }
}

// ---------------------------------------------------------------------------
// 12. CheckedComboBox
// ---------------------------------------------------------------------------

@Composable
fun CheckedComboBoxTip() {
    val options = listOf("aaa", "bb", "111", "33333", "2222", "c")
    var checked by remember { mutableStateOf(setOf("bb", "33333", "2222")) }
    var defaultSelected by remember { mutableIntStateOf(0) }
    val summary = checked.sorted().joinToString(", ")
    ScrollableExample {
        DemoSection("Default: one selected item") {
            JComboBox(options, defaultSelected, { defaultSelected = it }, modifier = Modifier.width(220.dp))
        }
        DemoSection("CheckedComboBox: multiple selection") {
            JPanel(
                modifier = Modifier.fillMaxWidth(),
                background = LocalSwingLookAndFeel.current.colors.fieldBackground,
                border = SwingBorder.Line(LocalSwingLookAndFeel.current.colors.fieldBorder),
            ) {
                Column(Modifier.fillMaxWidth().padding(6.dp)) {
                    options.forEach { option ->
                        JCheckBox(
                            text = option,
                            checked = option in checked,
                            onCheckedChange = { on ->
                                checked = if (on) checked + option else checked - option
                            },
                        )
                    }
                }
            }
            JPanel(
                modifier = Modifier.width(280.dp).height(24.dp),
                background = LocalSwingLookAndFeel.current.colors.fieldBackground,
                border = SwingBorder.Line(LocalSwingLookAndFeel.current.colors.fieldBorder),
            ) {
                JLabel(
                    text = summary.ifEmpty { " " },
                    modifier = Modifier.padding(horizontal = 6.dp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
            HintText("Rows stay open while toggling; the closed combo surface shows the sorted, comma-separated checked items.")
        }
        OutputBox("Checked: ${summary.ifEmpty { "(none)" }}")
    }
}

// ---------------------------------------------------------------------------
// 13. CheckedRowColor
// ---------------------------------------------------------------------------

@Composable
fun CheckedRowColorTip() {
    val names = listOf("aaa", "bbb", "ccc", "ddd", "aaa", "bbb", "ccc", "ddd")
    var checked by remember { mutableStateOf(setOf(1, 3)) }
    var selected by remember { mutableIntStateOf(0) }
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("Checked rows are orange") {
            JScrollPane(Modifier.fillMaxWidth().height(210.dp), border = null) {
                Column(Modifier.fillMaxWidth()) {
                    Row(Modifier.fillMaxWidth().background(look.colors.tableHeaderBackground).padding(4.dp)) {
                        JLabel("String", Modifier.width(120.dp))
                        JLabel("Number", Modifier.width(80.dp))
                        JLabel("Boolean")
                    }
                    names.forEachIndexed { index, name ->
                        val background = when {
                            index == selected -> look.colors.selectionBackground
                            index in checked -> Color(0xFFF6B26B)
                            index % 2 == 1 -> look.colors.alternateRowBackground
                            else -> look.colors.fieldBackground
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(background)
                                .clickable { selected = index }
                                .padding(horizontal = 4.dp, vertical = 1.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            JLabel(name, Modifier.width(120.dp))
                            JLabel((index + 1).toString(), Modifier.width(80.dp))
                            JCheckBox(
                                text = "",
                                checked = index in checked,
                                onCheckedChange = { on ->
                                    checked = if (on) checked + index else checked - index
                                },
                            )
                        }
                    }
                }
            }
            HintText("Only the Boolean column changes the row colour; selected rows keep the selection colour.")
        }
        OutputBox("Checked rows: ${checked.sorted().joinToString()}")
    }
}

// ---------------------------------------------------------------------------
// 14. CircularSpinner
// ---------------------------------------------------------------------------

@Composable
fun CircularSpinnerTip() {
    val transition = rememberInfiniteTransition(label = "circular-spinner")
    val progress by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1400, easing = LinearEasing), RepeatMode.Restart),
        label = "circular-spinner-progress",
    )
    ScrollableExample {
        DemoSection("Four circular spinner renderings") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                Wave3SpinnerCell("simple stroke", progress, Color(0xFF3498DB), material = false, ring = false)
                Wave3SpinnerCell("simple area", progress, Color(0xFF3498DB), material = false, ring = true)
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
            ) {
                Wave3SpinnerCell("material stroke", progress, Color(0xFFEF4444), material = true, ring = false)
                Wave3SpinnerCell("material area", progress, Color(0xFFEF4444), material = true, ring = true)
            }
            HintText("Two constant-speed spinners and two material-style spinners combine stroke/arc drawing with an optional track ring.")
        }
    }
}

// ---------------------------------------------------------------------------
// 15. ClassLoader
// ---------------------------------------------------------------------------

@Composable
fun ClassLoaderTip() {
    var contextFound by remember { mutableStateOf(true) }
    var classRelativeFound by remember { mutableStateOf(false) }
    ScrollableExample {
        DemoSection("Thread.currentThread().getContextClassLoader().getResource(...)") {
            Wave3ResourcePreview(contextFound, Modifier.fillMaxWidth().height(90.dp))
            JCheckBox("Resource exists", contextFound, { contextFound = it })
            HintText("A generated image stands in for example/test.png; the URL is resolved by the context loader.")
        }
        DemoSection("getClass().getResource(\"test.png\")") {
            Wave3ResourcePreview(classRelativeFound, Modifier.fillMaxWidth().height(90.dp))
            JCheckBox("Resource exists", classRelativeFound, { classRelativeFound = it })
            HintText("Class-relative lookup is anchored at the example package; a miss falls back to the missing-image glyph.")
        }
        OutputBox("context path: ${if (contextFound) "file:/example/test.png" else "missing"} | class path: ${if (classRelativeFound) "file:/example/test.png" else "missing"}")
    }
}

// ---------------------------------------------------------------------------
// 16. ClearGlobalFocusOwner
// ---------------------------------------------------------------------------

@Composable
fun ClearGlobalFocusOwnerTip() {
    val focusManager = LocalFocusManager.current
    var first by remember { mutableStateOf("") }
    var second by remember { mutableStateOf("") }
    var status by remember { mutableStateOf("Focus a field, then click the empty background.") }
    ScrollableExample {
        DemoSection("clearGlobalFocusOwner") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
                    .background(LocalSwingLookAndFeel.current.colors.fieldBackground)
                    .clickable {
                        focusManager.clearFocus(force = true)
                        status = "KeyboardFocusManager.clearGlobalFocusOwner()"
                    }
                    .padding(10.dp),
            ) {
                Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    JTextField(first, { first = it }, Modifier.width(220.dp), placeholder = "first field")
                    JButton("Button", { status = "Button pressed" })
                    JTextField(second, { second = it }, Modifier.width(220.dp), placeholder = "second field")
                    JLabel("Click the empty area to clear focus")
                }
            }
            HintText("Clicking the background calls clearFocus(force = true), mirroring clearGlobalFocusOwner().")
        }
        OutputBox(status)
    }
}

// ---------------------------------------------------------------------------
// 17. ClearGroupSelection
// ---------------------------------------------------------------------------

@Composable
fun ClearGroupSelectionTip() {
    var selected by remember { mutableIntStateOf(1) }
    ScrollableExample {
        DemoSection("ButtonGroup.clearSelection()") {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                JRadioButton("RadioButton1", selected == 0, { if (it) selected = 0 })
                JRadioButton("RadioButton2", selected == 1, { if (it) selected = 1 })
                JToggleButton("Toggle A", selected == 2, {
                    selected = if (it) 2 else if (selected == 2) -1 else selected
                })
                JToggleButton("Toggle B", selected == 3, {
                    selected = if (it) 3 else if (selected == 3) -1 else selected
                })
            }
            DemoRow {
                JButton("clearSelection", { selected = -1 })
                JLabel("selected index: $selected")
            }
            HintText("The shared index represents a ButtonGroup; clearing it leaves every radio and toggle unselected.")
        }
        OutputBox("Selection: " + when (selected) {
            0 -> "RadioButton1"
            1 -> "RadioButton2"
            2 -> "Toggle A"
            3 -> "Toggle B"
            else -> "(none)"
        })
    }
}

// ---------------------------------------------------------------------------
// 18. ClearMnemonic
// ---------------------------------------------------------------------------

@Composable
fun ClearMnemonicTip() {
    var mnemonicText by remember { mutableStateOf("B") }
    var mnemonic by remember { mutableStateOf<Char?>(null) }
    var status by remember { mutableStateOf("No mnemonic set") }
    ScrollableExample {
        DemoSection("setMnemonic / clear Mnemonic") {
            JButton("Button", { status = "Button activated" })
            DemoRow {
                JTextField(mnemonicText, { mnemonicText = it.take(1) }, Modifier.width(46.dp))
                JButton("setMnemonic(...)", {
                    mnemonic = mnemonicText.firstOrNull()
                    status = "Mnemonic: ${mnemonic ?: "(none)"}"
                })
                JButton("clear Mnemonic", {
                    mnemonic = null
                    status = "Mnemonic cleared with setMnemonic(0)"
                })
            }
            JLabel("Current mnemonic: ${mnemonic ?: "(none)"}")
            HintText("setMnemonic(0) removes the accelerator; entering one character sets it again.")
        }
        OutputBox(status)
    }
}

// ---------------------------------------------------------------------------
// 19. ClearSelection
// ---------------------------------------------------------------------------

@Composable
fun ClearSelectionTip() {
    val items = listOf("000000000", "111111111", "2222222222", "33333", "44444444444")
    var selected by remember { mutableIntStateOf(0) }
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("Clear selection when pressing outside the cells") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(170.dp)
                    .background(look.colors.fieldBackground)
                    .border(1.dp, look.colors.border)
                    .clickable { selected = -1 },
            ) {
                Column(Modifier.fillMaxSize().padding(4.dp)) {
                    items.forEachIndexed { index, item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(24.dp)
                                .background(if (index == selected) look.colors.selectionBackground else Color.Transparent)
                                .clickable { selected = index }
                                .padding(horizontal = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            JLabel(
                                text = item,
                                color = if (index == selected) look.colors.selectionForeground else look.colors.fieldForeground,
                            )
                        }
                    }
                    Spacer(Modifier.weight(1f))
                }
            }
            HintText("Pressing the blank area clears both the selection and its anchor, just like the mouse listener in the original list.")
        }
        OutputBox("Selected: ${items.getOrNull(selected) ?: "(none)"}")
    }
}

// ---------------------------------------------------------------------------
// 20. ClearSortingState
// ---------------------------------------------------------------------------

private data class Wave3SortRow(val name: String, val number: Int, val flag: Boolean)

@Composable
fun ClearSortingStateTip() {
    val rows = remember {
        listOf(
            Wave3SortRow("aaa", 12, true),
            Wave3SortRow("bbb", 5, false),
            Wave3SortRow("CCC", 92, true),
            Wave3SortRow("DDD", 0, false),
        )
    }
    var sortColumn by remember { mutableIntStateOf(0) }
    var ascending by remember { mutableStateOf(true) }
    val sorted = when (sortColumn) {
        0 -> rows.sortedBy { it.name }
        1 -> rows.sortedBy { it.number }
        2 -> rows.sortedBy { it.flag }
        else -> rows
    }.let { if (ascending) it else it.reversed() }
    var selectedRow by remember { mutableStateOf<Wave3SortRow?>(sorted.first()) }
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("Sorting and clearing the sorting state") {
            Row(Modifier.fillMaxWidth().background(look.colors.tableHeaderBackground)) {
                listOf("String", "Integer", "Boolean").forEachIndexed { index, title ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clickable {
                                if (sortColumn == index) ascending = !ascending else {
                                    sortColumn = index
                                    ascending = true
                                }
                            }
                            .padding(4.dp),
                    ) {
                        JLabel(
                            text = if (sortColumn == index) "$title ${if (ascending) "▲" else "▼"}" else title,
                        )
                    }
                }
            }
            JScrollPane(Modifier.fillMaxWidth().height(150.dp), border = null) {
                JTable(
                    columns = listOf(
                        JTableColumn("String"),
                        JTableColumn("Integer"),
                        JTableColumn("Boolean"),
                    ),
                    rows = sorted.map { listOf(it.name, it.number.toString(), it.flag.toString()) },
                    showHeader = false,
                    selectedRow = sorted.indexOf(selectedRow).takeIf { it >= 0 },
                    onSelectedRowChange = { index -> selectedRow = index?.let(sorted::get) },
                )
            }
            DemoRow {
                JButton("Clear sorting state", {
                    sortColumn = -1
                    ascending = true
                })
                JLabel("sortColumn=$sortColumn")
            }
            HintText("Clearing the sort keys restores the model order, the equivalent of Shift-clicking a header.")
        }
        OutputBox("Sorted by ${if (sortColumn < 0) "model order" else "column $sortColumn (${if (ascending) "ascending" else "descending"})"}")
    }
}

// ---------------------------------------------------------------------------
// 21. ClickTrayIcon
// ---------------------------------------------------------------------------

@Composable
fun ClickTrayIconTip() {
    var status by remember { mutableStateOf("Double-click the star to open the frame") }
    var dialogVisible by remember { mutableStateOf(false) }
    var menuVisible by remember { mutableStateOf(false) }
    ScrollableExample {
        DemoSection("Tray icon click handling") {
            Box(Modifier.fillMaxWidth().height(90.dp)) {
                Canvas(
                    modifier = Modifier
                        .size(58.dp)
                        .align(Alignment.CenterStart)
                        .pointerInput(Unit) {
                            detectTapGestures(
                                onTap = { status = "Single click: the frame was already visible" },
                                onDoubleTap = { dialogVisible = true; status = "Double click: frame.setVisible(true)" },
                            )
                        },
                ) {
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val outer = size.minDimension * 0.46f
                    val inner = outer * 0.45f
                    val path = Path()
                    repeat(10) { index ->
                        val radius = if (index % 2 == 0) outer else inner
                        val angle = (-PI / 2 + index * PI / 5).toFloat()
                        val point = Offset(center.x + cos(angle) * radius, center.y + sin(angle) * radius)
                        if (index == 0) path.moveTo(point.x, point.y) else path.lineTo(point.x, point.y)
                    }
                    path.close()
                    drawPath(path, Color(0xFFFF8FB3))
                }
                JLabel(status, Modifier.align(Alignment.CenterEnd).width(230.dp))
                JPopupMenu(
                    entries = listOf(
                        JMenuItemModel.Action("Option", { dialogVisible = true }),
                        JMenuItemModel.Action("Exit", { status = "Exit selected: dispose the frame" }),
                    ),
                    visible = menuVisible,
                    onDismissRequest = { menuVisible = false },
                    offset = IntOffset(10, 60),
                )
            }
            DemoRow {
                JButton("Tray menu", { menuVisible = true })
                JButton("Open frame", { dialogVisible = true })
            }
            HintText("A double click restores the frame; the popup menu carries Option and Exit actions.")
        }
        OutputBox(status)
    }
    JDialog(
        visible = dialogVisible,
        onDismissRequest = { dialogVisible = false },
        title = "Click Test",
        width = 300.dp,
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            JLabel("Frame restored from the tray icon.")
            JButton("Close", { dialogVisible = false })
        }
    }
}

// ---------------------------------------------------------------------------
// 22. ClipboardService
// ---------------------------------------------------------------------------

@Suppress("DEPRECATION")
@Composable
fun ClipboardServiceTip() {
    val clipboard = LocalClipboardManager.current
    var source by remember { mutableStateOf("copy this text") }
    var history by remember { mutableStateOf(listOf("")) }
    var historyIndex by remember { mutableIntStateOf(0) }
    var status by remember { mutableStateOf("Use copy, cut and paste.") }
    val target = history.getOrElse(historyIndex) { "" }
    fun push(value: String) {
        history = history.take(historyIndex + 1) + value
        historyIndex += 1
    }
    ScrollableExample {
        DemoSection("ClipboardService") {
            JTextField(source, { source = it }, Modifier.fillMaxWidth(), placeholder = "source text")
            DemoRow {
                JButton("copy", {
                    clipboard.setText(AnnotatedString(source))
                    status = "Copied ${source.length} characters"
                })
                JButton("cut", {
                    clipboard.setText(AnnotatedString(source))
                    source = ""
                    status = "Cut to the clipboard"
                })
                JButton("paste", {
                    val incoming = clipboard.getText()?.text.orEmpty()
                    if (incoming.isNotEmpty()) {
                        push(target + incoming)
                        status = "Pasted ${incoming.length} characters"
                    } else {
                        status = "Clipboard is empty"
                    }
                })
                JButton("delete", {
                    push("")
                    status = "Selection replaced with null"
                })
            }
            JPanel(
                modifier = Modifier.fillMaxWidth(),
                background = LocalSwingLookAndFeel.current.colors.fieldBackground,
                border = SwingBorder.Line(LocalSwingLookAndFeel.current.colors.fieldBorder),
            ) {
                JLabel(target.ifEmpty { " " }, Modifier.padding(8.dp), maxLines = 4)
            }
            DemoRow {
                JButton("undo", {
                    if (historyIndex > 0) {
                        historyIndex -= 1
                        status = "Undo"
                    }
                })
                JButton("redo", {
                    if (historyIndex < history.lastIndex) {
                        historyIndex += 1
                        status = "Redo"
                    }
                })
            }
            HintText("The text component popup's cut/copy/paste/delete and undo/redo actions are driven by this small history stack.")
        }
        OutputBox(status)
    }
}

// ---------------------------------------------------------------------------
// 23. ClippedCellTooltips
// ---------------------------------------------------------------------------

@Composable
fun ClippedCellTooltipsTip() {
    val columns = listOf("String-String/String", "Integer", "Boolean")
    val rows = listOf(
        listOf("1234567890123456789012345678901234567890", "12", "true"),
        listOf("BBB", "2", "true"),
        listOf("EEE", "3", "false"),
        listOf("CCC", "4", "true"),
        listOf("FFF", "5", "false"),
        listOf("DDD", "6", "true"),
        listOf("GGG", "7", "false"),
    )
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("Tooltips only for clipped cells and headers") {
            JPanel(
                modifier = Modifier.fillMaxWidth(),
                background = look.colors.fieldBackground,
                border = SwingBorder.Line(look.colors.border),
            ) {
                Column(Modifier.fillMaxWidth()) {
                    Row(Modifier.fillMaxWidth().background(look.colors.tableHeaderBackground)) {
                        columns.forEach { title ->
                            JLabel(
                                text = title,
                                modifier = Modifier.weight(1f).padding(4.dp),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                toolTipText = if (title.length > 14) title else null,
                            )
                        }
                    }
                    rows.forEachIndexed { index, row ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(if (index % 2 == 0) look.colors.fieldBackground else look.colors.alternateRowBackground),
                        ) {
                            row.forEach { value ->
                                JLabel(
                                    text = value,
                                    modifier = Modifier.weight(1f).padding(4.dp),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    toolTipText = if (value.length > 14) value else null,
                                )
                            }
                        }
                    }
                }
            }
            HintText("Hover the long first cell or the long header: only omitted text exposes its full value as a tooltip.")
        }
    }
}

// ---------------------------------------------------------------------------
// 24. ClippedLRComboBox
// ---------------------------------------------------------------------------

private data class Wave3PairItem(val left: String, val right: String)

@Composable
fun ClippedLRComboBoxTip() {
    val items = remember {
        listOf(
            Wave3PairItem("ComboBoxModel", "846876"),
            Wave3PairItem("ComboBoxItem", "1111111111111111111111111"),
            Wave3PairItem("loooooooooooooooooooooooooooooooooong.1234567890", "test.1234567890.1234567890"),
            Wave3PairItem("14234125", "64345424543523452345234523684"),
            Wave3PairItem("DefaultComboBoxModel", "addElement"),
        )
    }
    var selected by remember { mutableIntStateOf(0) }
    val current = items[selected.coerceIn(0, items.lastIndex)]
    val labels = items.map { "${it.left} / ${it.right}" }
    ScrollableExample {
        DemoSection("DefaultComboBox") {
            JComboBox(labels, selected, { selected = it }, modifier = Modifier.width(280.dp))
            JLabel("${current.left} / ${current.right}", maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        DemoSection("MultiColumnComboBox") {
            JComboBox(labels, selected, { selected = it }, modifier = Modifier.width(280.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                JLabel(
                    text = current.left,
                    modifier = Modifier.width(180.dp),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
                JLabel(
                    text = current.right,
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.End,
                    color = LocalSwingLookAndFeel.current.colors.disabledForeground,
                )
            }
            HintText("The renderer places two labels in one row; both ends are clipped independently with an ellipsis.")
        }
    }
}

// ---------------------------------------------------------------------------
// 25. ClippedTitleTab
// ---------------------------------------------------------------------------

@Composable
fun ClippedTitleTabTip() {
    var left by remember { mutableStateOf(false) }
    var selected by remember { mutableIntStateOf(0) }
    val titles = listOf(
        "1111111111111111111111111111",
        "2",
        "33333333333333333333333333333333333333333333",
        "444444444444",
    )
    ScrollableExample {
        DemoSection("Tabs clip long titles") {
            JCheckBox("LEFT placement", left, { left = it })
            JTabbedPane(
                tabs = titles.map { title -> JTab(title, content = { JLabel("$title content", Modifier.padding(12.dp)) }) },
                selectedIndex = selected,
                onSelectedIndexChange = { selected = it },
                modifier = Modifier.fillMaxWidth().height(170.dp),
                tabPlacement = if (left) SwingTabPlacement.Left else SwingTabPlacement.Top,
            )
            HintText("Every tab receives an equal width slot and long titles are clipped or ellipsized inside that slot.")
        }
        OutputBox("Selected title: ${titles[selected]}")
    }
}

// ---------------------------------------------------------------------------
// 26. ClockWithArabicOrRomanNumerals
// ---------------------------------------------------------------------------

@Composable
fun ClockWithArabicOrRomanNumeralsTip() {
    val arabic = listOf("12", "1", "2", "3", "4", "5", "6", "7", "8", "9", "10", "11")
    val roman = listOf("XII", "I", "II", "III", "IIII", "V", "VI", "VII", "VIII", "IX", "X", "XI")
    var romanNumerals by remember { mutableStateOf(true) }
    val time = rememberLocalTime()
    val textMeasurer = rememberTextMeasurer()
    ScrollableExample {
        DemoSection("Analog clock with Arabic or Roman numerals") {
            JCheckBox("roman", romanNumerals, { romanNumerals = it })
            Canvas(Modifier.fillMaxWidth().height(250.dp)) {
                val radius = min(size.width, size.height) / 2f - 4.dp.toPx()
                if (radius <= 8.dp.toPx()) return@Canvas
                val center = Offset(size.width / 2f, size.height / 2f)
                drawCircle(Color.Black, radius = radius, center = center)
                drawCircle(Color.White, radius = radius, center = center, style = Stroke(1.dp.toPx()))
                for (minute in 0 until 60) {
                    val angle = minute * PI / 30 - PI / 2
                    val long = minute % 5 == 0
                    val inner = radius * if (long) 0.86f else 0.93f
                    drawLine(
                        color = Color.White,
                        start = Offset(center.x + cos(angle).toFloat() * inner, center.y + sin(angle).toFloat() * inner),
                        end = Offset(center.x + cos(angle).toFloat() * radius, center.y + sin(angle).toFloat() * radius),
                        strokeWidth = if (long) 2.dp.toPx() else 1.dp.toPx(),
                    )
                }
                for (hour in 0 until 12) {
                    val angle = hour * PI / 6 - PI / 2
                    val text = if (romanNumerals) roman[hour] else arabic[hour]
                    val layout = textMeasurer.measure(
                        text = text,
                        style = TextStyle(color = Color.White, fontSize = 11.sp),
                    )
                    val x = center.x + cos(angle).toFloat() * radius * 0.7f
                    val y = center.y + sin(angle).toFloat() * radius * 0.7f
                    drawText(layout, topLeft = Offset(x - layout.size.width / 2f, y - layout.size.height / 2f))
                }
                val minute = time.minute + time.second / 60f
                val hourAngle = (time.hour % 12 + minute / 60f) * PI / 6 - PI / 2
                val minuteAngle = minute * PI / 30 - PI / 2
                val secondAngle = time.second * PI / 30 - PI / 2
                drawLine(
                    Color.LightGray,
                    center,
                    Offset(center.x + cos(hourAngle).toFloat() * radius * 0.48f, center.y + sin(hourAngle).toFloat() * radius * 0.48f),
                    strokeWidth = 5.dp.toPx(),
                    cap = StrokeCap.Round,
                )
                drawLine(
                    Color.White,
                    center,
                    Offset(center.x + cos(minuteAngle).toFloat() * radius * 0.76f, center.y + sin(minuteAngle).toFloat() * radius * 0.76f),
                    strokeWidth = 3.dp.toPx(),
                    cap = StrokeCap.Round,
                )
                drawLine(
                    Color.Red,
                    center,
                    Offset(center.x + cos(secondAngle).toFloat() * radius * 0.9f, center.y + sin(secondAngle).toFloat() * radius * 0.9f),
                    strokeWidth = 1.dp.toPx(),
                    cap = StrokeCap.Round,
                )
                drawCircle(Color.Red, radius = 3.dp.toPx(), center = center)
            }
            val hh = time.hour.toString().padStart(2, '0')
            val mm = time.minute.toString().padStart(2, '0')
            val ss = time.second.toString().padStart(2, '0')
            OutputBox("Local time: $hh:$mm:$ss", emphasis = true)
            HintText("A one-second tick recomputes the three hand angles; the roman check box switches the dial labels.")
        }
    }
}

// ---------------------------------------------------------------------------
// 27. CloseInternalFrame
// ---------------------------------------------------------------------------

@Composable
fun CloseInternalFrameTip() {
    var documents by remember { mutableStateOf(listOf("Document #1")) }
    var selected by remember { mutableIntStateOf(0) }
    var counter by remember { mutableIntStateOf(2) }
    var log by remember { mutableStateOf("Opened Document #1") }
    fun close(index: Int) {
        val title = documents.getOrNull(index) ?: return
        documents = documents.filterIndexed { i, _ -> i != index }
        selected = if (index < selected) selected - 1 else selected.coerceAtMost(documents.lastIndex.coerceAtLeast(0))
        log = "internalFrameClosed: $title"
    }
    ScrollableExample {
        DemoSection("Close an internal frame") {
            JDesktopPane(Modifier.fillMaxWidth().height(220.dp)) {
                documents.forEachIndexed { index, title ->
                    key(title) {
                        JInternalFrame(
                            title = title,
                            modifier = Modifier.offset((10 + index * 18).dp, (8 + index * 16).dp),
                            selected = selected == index,
                            onSelected = { selected = index },
                            onClose = { close(index) },
                        ) {
                            Column(Modifier.padding(8.dp)) {
                                JLabel("Content of $title")
                            }
                        }
                    }
                }
            }
            DemoRow {
                JButton("New frame", {
                    documents = documents + "Document #$counter"
                    selected = documents.lastIndex
                    log = "internalFrameOpened: Document #$counter"
                    counter += 1
                })
                JButton("Close selected", { close(selected) })
                JButton("Close all", {
                    documents = emptyList()
                    selected = 0
                    log = "All internal frames disposed"
                })
            }
            HintText("The title-bar close glyph and the toolbar actions all report through the same close listener.")
        }
        OutputBox(log)
    }
}

// ---------------------------------------------------------------------------
// 28. CloseOperation
// ---------------------------------------------------------------------------

@Composable
fun CloseOperationTip() {
    var frames by remember { mutableStateOf(listOf("Frame #0")) }
    var counter by remember { mutableIntStateOf(1) }
    var log by remember { mutableStateOf("DISPOSE_ON_CLOSE while other frames remain open") }
    fun close(index: Int) {
        val closingLast = frames.size == 1
        frames = frames.filterIndexed { i, _ -> i != index }
        log = if (closingLast) "Last window closed: EXIT_ON_CLOSE" else "Window closed: DISPOSE_ON_CLOSE"
    }
    ScrollableExample {
        DemoSection("Default close operation of child frames") {
            frames.forEachIndexed { index, title ->
                JPanel(
                    modifier = Modifier.fillMaxWidth(),
                    border = SwingBorder.Titled(title),
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                    ) {
                        JLabel("windowClosing decrements the shared counter")
                        JButton("close", { close(index) })
                    }
                }
            }
            DemoRow {
                JButton("New Frame", {
                    frames = frames + "Frame #$counter"
                    counter += 1
                    log = "Opened Frame #${counter - 1}"
                })
                JLabel("${frames.size} open")
            }
            HintText("The last frame switches to EXIT_ON_CLOSE instead of merely disposing itself.")
        }
        OutputBox(log)
    }
}

// ---------------------------------------------------------------------------
// 29. CloseableTabbedPane
// ---------------------------------------------------------------------------

@Composable
fun CloseableTabbedPaneTip() {
    var titles by remember { mutableStateOf(listOf("JLabel: 111111111111111111111", "JLabel: 22222", "333", "4")) }
    var selected by remember { mutableIntStateOf(0) }
    var counter by remember { mutableIntStateOf(5) }
    ScrollableExample {
        DemoSection("Closeable tabs") {
            JTabbedPane(
                tabs = titles.map { title ->
                    JTab(title, content = { JLabel("$title content", Modifier.padding(12.dp)) })
                },
                selectedIndex = selected.coerceIn(0, (titles.lastIndex).coerceAtLeast(0)),
                onSelectedIndexChange = { selected = it },
                modifier = Modifier.fillMaxWidth().height(170.dp),
                closable = titles.isNotEmpty(),
                onTabClose = { index ->
                    titles = titles.filterIndexed { i, _ -> i != index }
                    selected = if (index < selected) selected - 1 else selected.coerceAtMost(titles.lastIndex.coerceAtLeast(0))
                },
            )
            DemoRow {
                JButton("add tab", {
                    titles = titles + "Tab $counter"
                    selected = titles.lastIndex
                    counter += 1
                })
                JLabel("${titles.size} tabs")
            }
            HintText("The tab strip renders a close glyph for each tab; removing the last tab leaves an empty pane.")
        }
        OutputBox("Selected: ${titles.getOrNull(selected) ?: "(none)"}")
    }
}

// ---------------------------------------------------------------------------
// 30. CodePointAtCaret
// ---------------------------------------------------------------------------

@Composable
fun CodePointAtCaretTip() {
    var value by remember { mutableStateOf(TextFieldValue("😀😁😂😃😄")) }
    val look = LocalSwingLookAndFeel.current
    val text = value.text
    val caret = value.selection.end.coerceIn(0, text.length)
    val info = if (caret < text.length) {
        val first = text[caret]
        val pair = first.code in 0xD800..0xDBFF && caret + 1 < text.length &&
            text[caret + 1].code in 0xDC00..0xDFFF
        val codePoint = if (pair) {
            0x10000 + ((first.code - 0xD800) shl 10) + (text[caret + 1].code - 0xDC00)
        } else {
            first.code
        }
        val displayed = if (pair) text.substring(caret, caret + 2) else first.toString()
        "$displayed: U+${codePoint.toString(16).uppercase().padStart(4, '0')}"
    } else {
        "(caret at end)"
    }
    ScrollableExample {
        DemoSection("Code point at the caret") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(look.colors.fieldBackground)
                    .border(1.dp, look.colors.fieldBorder)
                    .padding(8.dp),
            ) {
                BasicTextField(
                    value = value,
                    onValueChange = { value = it },
                    modifier = Modifier.fillMaxWidth(),
                    textStyle = TextStyle(color = look.colors.fieldForeground, fontSize = 20.sp),
                    cursorBrush = SolidColor(look.colors.focusColor),
                )
            }
            DemoRow {
                JButton("caret start", { value = value.copy(selection = TextRange(0)) })
                JButton("caret end", { value = value.copy(selection = TextRange(text.length)) })
            }
            HintText("A high surrogate is paired with the following low surrogate before the code point is formatted.")
        }
        OutputBox("Caret $caret / ${text.length}: $info", emphasis = true)
    }
}

// ---------------------------------------------------------------------------
// 31. ColorChannelSwapFilter
// ---------------------------------------------------------------------------

@Composable
fun ColorChannelSwapFilterTip() {
    var progress by remember { mutableIntStateOf(0) }
    var running by remember { mutableStateOf(false) }
    var swap by remember { mutableStateOf(false) }
    LaunchedEffect(running) {
        while (running) {
            delay(40)
            if (progress >= 100) {
                running = false
            } else {
                progress = (progress + 2).coerceAtMost(100)
            }
        }
    }
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("Swap the red and green channels") {
            DemoRow {
                JCheckBox("Turn the progress bar red", swap, { swap = it })
                JButton(if (progress == 0) "Start" else "Restart", {
                    progress = 0
                    running = true
                })
                JLabel("$progress%")
            }
            JLabel("Default", color = look.colors.disabledForeground)
            Wave3ChannelBar(progress, swapChannels = false, modifier = Modifier.fillMaxWidth().height(20.dp))
            JLabel("RedGreenChannelSwapFilter", color = look.colors.disabledForeground)
            Wave3ChannelBar(progress, swapChannels = swap, modifier = Modifier.fillMaxWidth().height(20.dp))
            HintText("The filtered bar swaps the red and green bytes of every pixel; unchecking restores the progress colour.")
        }
        OutputBox("Progress $progress% | channel swap ${if (swap) "on" else "off"}")
    }
}

// ---------------------------------------------------------------------------
// 32. ColorConvertOp
// ---------------------------------------------------------------------------

@Composable
fun ColorConvertOpTip() {
    val variants = listOf(
        "ColorConvertOp",
        "TYPE_BYTE_GRAY",
        "GrayFilter.createDisabledImage",
        "GrayFilter(true, 50)",
        "GrayImageFilter",
    )
    var grayVariants by remember { mutableStateOf(setOf(1, 3)) }
    ScrollableExample {
        DemoSection("Colour to grayscale conversions") {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                variants.forEachIndexed { index, name ->
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .clickable {
                                grayVariants = if (index in grayVariants) grayVariants - index else grayVariants + index
                            },
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(3.dp),
                    ) {
                        Wave3PatternSwatch(
                            grayVariant = if (index in grayVariants) index else null,
                            modifier = Modifier.fillMaxWidth().height(56.dp),
                        )
                        JLabel(name, fontSize = 9.sp, maxLines = 2, textAlign = TextAlign.Center)
                    }
                }
            }
            HintText("Click a swatch to compare the generated colour image with its grayscale conversion.")
        }
        OutputBox("Gray variants: " + grayVariants.sorted().joinToString { variants[it] }.ifEmpty { "(colour image)" })
    }
}

// ---------------------------------------------------------------------------
// 33. ColorTab
// ---------------------------------------------------------------------------

@Composable
fun ColorTabTip() {
    var titles by remember { mutableStateOf(listOf("Title")) }
    var selected by remember { mutableIntStateOf(0) }
    var counter by remember { mutableIntStateOf(1) }
    val selectedTitle = titles.getOrNull(selected) ?: "(none)"
    val titleColor = when {
        selectedTitle.endsWith("1") -> Color(0xFF22C55E)
        selected % 2 == 0 -> Color.Red
        else -> Color.Blue
    }
    ScrollableExample {
        DemoSection("Colour the selected tab title") {
            JTabbedPane(
                tabs = titles.map { title ->
                    JTab(title, content = { JLabel("Tab: $title", Modifier.padding(12.dp), color = titleColor) })
                },
                selectedIndex = selected.coerceIn(0, (titles.lastIndex).coerceAtLeast(0)),
                onSelectedIndexChange = { selected = it },
                modifier = Modifier.fillMaxWidth().height(150.dp),
            )
            DemoRow {
                JButton("New tab", {
                    titles = titles + "Title: $counter"
                    selected = titles.lastIndex
                    counter += 1
                })
                JButton("Close", {
                    if (titles.isNotEmpty()) {
                        titles = titles.filterIndexed { i, _ -> i != selected }
                        selected = selected.coerceAtMost((titles.lastIndex).coerceAtLeast(0))
                    }
                })
                JButton("Close all", {
                    titles = emptyList()
                    selected = 0
                })
                JButton("Close all but active", {
                    titles = titles.getOrNull(selected)?.let { listOf(it) } ?: emptyList()
                    selected = 0
                })
            }
            HintText("Titles ending in \"1\" are green; other selected titles alternate red and blue.")
        }
        OutputBox("Selected: $selectedTitle (colour ${titleColor.toHexRgb()})")
    }
}

// ---------------------------------------------------------------------------
// 34. ColorTransparencySelectionEnabled
// ---------------------------------------------------------------------------

@Composable
fun ColorTransparencySelectionEnabledTip() {
    var mode by remember { mutableIntStateOf(1) }
    var color by remember { mutableStateOf(Color(0xFF3B82F6)) }
    ScrollableExample {
        DemoSection("ColorTransparencySelectionEnabled") {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                JRadioButton("Default", mode == 0, { if (it) mode = 0 })
                JRadioButton("setEnabled(false)", mode == 1, { if (it) mode = 1 })
                JRadioButton("setVisible(false)", mode == 2, { if (it) mode = 2 })
            }
            JColorChooser(
                color = color,
                onColorChange = { color = it },
                showAlpha = mode == 0,
            )
            HintText(
                when (mode) {
                    0 -> "The alpha slider and transparency controls are available to the chooser panel."
                    1 -> "The RGB panel stays visible, but its transparency selection controls are disabled."
                    else -> "The alpha controls are hidden entirely; the opaque colour is still reported."
                },
            )
            DemoRow {
                ColorSwatch(color, Modifier.width(52.dp).height(28.dp))
                JLabel("Selected ${color.toHexRgb()}")
            }
        }
        OutputBox("Colour ${color.toHexRgb()} | transparency mode $mode", emphasis = true)
    }
}

// ---------------------------------------------------------------------------
// 35. ColorUniversalDesignCalendar
// ---------------------------------------------------------------------------

@Composable
fun ColorUniversalDesignCalendarTip() {
    var year by remember { mutableIntStateOf(2026) }
    var month by remember { mutableIntStateOf(11) }
    val days = wave3DaysInMonth(year, month)
    val offset = wave3FirstWeekday(year, month)
    val look = LocalSwingLookAndFeel.current
    val weekdays = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat")
    ScrollableExample {
        DemoSection("Colour universal design calendar") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                JButton("<", {
                    val moved = wave3AddMonth(year, month, -1)
                    year = moved.first
                    month = moved.second
                })
                JLabel(
                    text = "$year / ${month.toString().padStart(2, '0')}",
                    modifier = Modifier.weight(1f),
                    textAlign = TextAlign.Center,
                )
                JButton(">", {
                    val moved = wave3AddMonth(year, month, 1)
                    year = moved.first
                    month = moved.second
                })
            }
            Row(Modifier.fillMaxWidth()) {
                weekdays.forEachIndexed { index, day ->
                    JLabel(
                        text = day,
                        modifier = Modifier.weight(1f),
                        color = when (index) {
                            0 -> Color(0xFFDC2626)
                            6 -> Color(0xFF2563EB)
                            else -> look.colors.foreground
                        },
                        textAlign = TextAlign.Center,
                        fontSize = 10.sp,
                    )
                }
            }
            repeat(6) { row ->
                Row(Modifier.fillMaxWidth()) {
                    repeat(7) { column ->
                        val index = row * 7 + column
                        val day = index - offset + 1
                        val inMonth = day in 1..days
                        val today = year == 2026 && month == 11 && day == 29
                        val background = when {
                            !inMonth -> Color.Transparent
                            today -> Color(0xFFDCFCE7)
                            column == 0 -> Color(0xFFFFE4E6)
                            column == 6 -> Color(0xFFE0E7FF)
                            else -> look.colors.fieldBackground
                        }
                        val foreground = when {
                            !inMonth -> look.colors.disabledForeground
                            today -> Color(0xFF166534)
                            column == 0 -> Color(0xFFB91C1C)
                            column == 6 -> Color(0xFF1D4ED8)
                            else -> look.colors.fieldForeground
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(26.dp)
                                .padding(1.dp)
                                .clip(RoundedCornerShape(4.dp))
                                .background(background),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (inMonth) {
                                JLabel(day.toString(), color = foreground, fontSize = 10.sp)
                            }
                        }
                    }
                }
            }
            HintText("Sundays are red, Saturdays blue and today is green; the highlighted cells use both colour and shape.")
        }
        OutputBox("$year / ${month.toString().padStart(2, '0')} | ${days} days | first weekday ${weekdays[offset]}")
    }
}

// ---------------------------------------------------------------------------
// 36. ColorWheel
// ---------------------------------------------------------------------------

@Composable
fun ColorWheelTip() {
    var picked by remember { mutableStateOf(Color(0xFF3B82F6)) }
    var marker by remember { mutableStateOf(Offset(0.5f, 0.5f)) }
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("Colour wheel") {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .pointerInput(Unit) {
                        detectTapGestures { position ->
                            val radius = min(size.width, size.height) / 2f
                            if (radius <= 0f) return@detectTapGestures
                            val centerX = size.width / 2f
                            val centerY = size.height / 2f
                            val dx = position.x - centerX
                            val dy = position.y - centerY
                            val distance = hypot(dx, dy)
                            if (distance > radius) return@detectTapGestures
                            val degrees = (atan2(dy, dx) * 180 / PI + 90 + 360) % 360
                            val saturation = (distance / radius).coerceIn(0f, 1f)
                            picked = Color.hsv(degrees.toFloat(), saturation, 1f)
                            marker = Offset(position.x / size.width, position.y / size.height)
                        }
                    },
            ) {
                val radius = min(size.width, size.height) / 2f - 2.dp.toPx()
                val center = Offset(size.width / 2f, size.height / 2f)
                for (degree in 0 until 360 step 2) {
                    drawArc(
                        color = Color.hsv(degree.toFloat(), 1f, 1f),
                        startAngle = degree.toFloat() - 90f,
                        sweepAngle = 2.1f,
                        useCenter = true,
                        topLeft = Offset(center.x - radius, center.y - radius),
                        size = Size(radius * 2f, radius * 2f),
                    )
                }
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(Color.White, Color.Transparent),
                        center = center,
                        radius = radius,
                    ),
                    radius = radius,
                    center = center,
                )
                drawCircle(look.colors.border, radius = radius, center = center, style = Stroke(1.dp.toPx()))
                val markerCenter = Offset(marker.x * size.width, marker.y * size.height)
                drawCircle(Color.White, radius = 5.dp.toPx(), center = markerCenter)
                drawCircle(Color.Black, radius = 5.dp.toPx(), center = markerCenter, style = Stroke(1.dp.toPx()))
            }
            DemoRow {
                ColorSwatch(picked, Modifier.width(52.dp).height(28.dp))
                JLabel("Picked ${picked.toHexRgb()}")
            }
            HintText("The wheel is generated from HSB; clicking inside the circle picks a hue and saturation.")
        }
        OutputBox("HSB pick: ${picked.toHexRgb()}", emphasis = true)
    }
}

// ---------------------------------------------------------------------------
// 37. ColumnHeaderHighlight
// ---------------------------------------------------------------------------

@Composable
fun ColumnHeaderHighlightTip() {
    val columns = listOf("A", "B", "C", "D")
    var selectedColumn by remember { mutableIntStateOf(0) }
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("Highlight the selected column header") {
            Row(Modifier.fillMaxWidth()) {
                columns.forEachIndexed { index, title ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .background(if (index == selectedColumn) look.colors.selectionBackground else look.colors.tableHeaderBackground)
                            .clickable { selectedColumn = index }
                            .padding(5.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        JLabel(
                            text = title,
                            color = if (index == selectedColumn) look.colors.selectionForeground else look.colors.tableHeaderForeground,
                        )
                    }
                }
            }
            repeat(5) { row ->
                Row(Modifier.fillMaxWidth()) {
                    repeat(columns.size) { column ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(22.dp)
                                .background(
                                    if (column == selectedColumn) {
                                        look.colors.selectionBackground.copy(alpha = 0.28f)
                                    } else if (row % 2 == 0) {
                                        look.colors.fieldBackground
                                    } else {
                                        look.colors.alternateRowBackground
                                    },
                                )
                                .border(0.5.dp, look.colors.tableGrid)
                                .clickable { selectedColumn = column }
                                .padding(4.dp),
                        ) {
                            JLabel("r${row + 1}c${column + 1}", fontSize = 10.sp)
                        }
                    }
                }
            }
            HintText("The header cell and every body cell in the selected column receive the same focus colour.")
        }
        OutputBox("Selected column: ${columns[selectedColumn]}")
    }
}

// ---------------------------------------------------------------------------
// 38. ColumnModelPersistence
// ---------------------------------------------------------------------------

@Composable
fun ColumnModelPersistenceTip() {
    val allNames = listOf("A", "B", "C")
    var order by remember { mutableStateOf(allNames) }
    var widths by remember { mutableStateOf(mapOf("A" to 80, "B" to 140, "C" to 100)) }
    var snapshot by remember { mutableStateOf("") }
    var selectedColumn by remember { mutableIntStateOf(0) }
    var selectedRow by remember { mutableIntStateOf(0) }
    val baseRows = remember {
        listOf(
            mapOf("A" to "aaa", "B" to "1234567890", "C" to "1"),
            mapOf("A" to "bbb", "B" to "sunny", "C" to "2"),
        )
    }
    ScrollableExample {
        DemoSection("Persist the column model") {
            JScrollPane(Modifier.fillMaxWidth().height(130.dp), border = null) {
                JTable(
                    columns = order.map { name -> JTableColumn(name, width = (widths[name] ?: 100).dp) },
                    rows = if (order.isEmpty()) emptyList() else baseRows.map { row -> order.map { name -> row.getValue(name) } },
                    selectedRow = selectedRow.coerceIn(0, baseRows.lastIndex),
                    onSelectedRowChange = { selectedRow = it ?: 0 },
                    columnSelectionAllowed = true,
                    selectedColumn = selectedColumn,
                    onSelectedColumnChange = { if (it != null) selectedColumn = it },
                )
            }
            DemoRow {
                JButton("Move left", {
                    if (selectedColumn > 0) {
                        order = order.toMutableList().also {
                            val value = it.removeAt(selectedColumn)
                            it.add(selectedColumn - 1, value)
                        }
                        selectedColumn -= 1
                    }
                }, enabled = selectedColumn > 0)
                JButton("Move right", {
                    if (selectedColumn < order.lastIndex) {
                        order = order.toMutableList().also {
                            val value = it.removeAt(selectedColumn)
                            it.add(selectedColumn + 1, value)
                        }
                        selectedColumn += 1
                    }
                }, enabled = selectedColumn < order.lastIndex)
                JLabel(order.joinToString())
            }
            DemoRow {
                JButton("XMLEncoder", {
                    snapshot = order.joinToString(";") { "$it:${widths[it] ?: 100}" }
                }, enabled = order.isNotEmpty())
                JButton("XMLDecoder", {
                    val parsed = snapshot.split(";").mapNotNull { part ->
                        val pieces = part.split(":")
                        if (pieces.size == 2) pieces[0] to pieces[1].toIntOrNull() else null
                    }
                    if (parsed.isNotEmpty() && parsed.map { it.first }.toSet() == allNames.toSet()) {
                        order = parsed.map { it.first }
                        widths = parsed.associate { it.first to (it.second ?: 100) }
                        selectedColumn = 0
                    }
                }, enabled = snapshot.isNotEmpty())
                JButton("clear", {
                    order = emptyList()
                    selectedColumn = 0
                })
            }
            HintText("The snapshot stores column order and width; decoding restores both values into the live table model.")
        }
        OutputBox(snapshot.ifEmpty { "Encode to show the persisted column model" })
    }
}

// ---------------------------------------------------------------------------
// 39. ColumnRules
// ---------------------------------------------------------------------------

@Composable
fun ColumnRulesTip() {
    val look = LocalSwingLookAndFeel.current
    var selected by remember { mutableIntStateOf(0) }
    ScrollableExample {
        DemoSection("Separate two columns with a rule") {
            JTabbedPane(
                tabs = listOf(
                    JTab(
                        "GridBagLayout",
                        content = {
                            Row(
                                Modifier.fillMaxSize().padding(8.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                JLabel("left", Modifier.weight(1f), textAlign = TextAlign.Center)
                                JSeparator(Modifier.fillMaxHeight(), orientation = SwingOrientation.Vertical)
                                JLabel("right", Modifier.weight(1f), textAlign = TextAlign.Center)
                            }
                        },
                    ),
                    JTab(
                        "GridLayout + Border",
                        content = {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .drawBehind {
                                        drawLine(
                                            look.colors.border,
                                            Offset(size.width / 2f, 0f),
                                            Offset(size.width / 2f, size.height),
                                            strokeWidth = 1.dp.toPx(),
                                        )
                                    },
                            ) {
                                Row(Modifier.fillMaxSize().padding(8.dp)) {
                                    JLabel("left", Modifier.weight(1f), textAlign = TextAlign.Center)
                                    JLabel("right", Modifier.weight(1f), textAlign = TextAlign.Center)
                                }
                            }
                        },
                    ),
                    JTab(
                        "GridLayout + JLayer",
                        content = {
                            JLayer(
                                modifier = Modifier.fillMaxSize(),
                                content = {
                                    Row(Modifier.fillMaxSize().padding(8.dp)) {
                                        JLabel("left", Modifier.weight(1f), textAlign = TextAlign.Center)
                                        JLabel("right", Modifier.weight(1f), textAlign = TextAlign.Center)
                                    }
                                },
                                layer = {
                                    Canvas(Modifier.fillMaxSize()) {
                                        drawLine(
                                            look.colors.border,
                                            Offset(size.width / 2f, 0f),
                                            Offset(size.width / 2f, size.height),
                                            strokeWidth = 1.dp.toPx(),
                                        )
                                    }
                                },
                            )
                        },
                    ),
                ),
                selectedIndex = selected,
                onSelectedIndexChange = { selected = it },
                modifier = Modifier.fillMaxWidth().height(150.dp),
            )
            HintText("A separator, a painted border and a JLayer overlay are three ways to draw the same column rule.")
        }
    }
}

// ---------------------------------------------------------------------------
// 40. ColumnSelectability
// ---------------------------------------------------------------------------

@Composable
fun ColumnSelectabilityTip() {
    val columns = listOf("String", "Integer", "Boolean")
    val rows = listOf(
        listOf("aaa", "12", "true"),
        listOf("bbb", "5", "false"),
        listOf("CCC", "92", "true"),
        listOf("DDD", "0", "false"),
    )
    var selectedRow by remember { mutableIntStateOf(0) }
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("Only the first column is selectable") {
            Row(Modifier.fillMaxWidth().background(look.colors.tableHeaderBackground)) {
                columns.forEach { title -> JLabel(title, Modifier.weight(1f).padding(4.dp)) }
            }
            rows.forEachIndexed { rowIndex, row ->
                Row(Modifier.fillMaxWidth()) {
                    row.forEachIndexed { columnIndex, value ->
                        val selectable = columnIndex == 0
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(22.dp)
                                .background(
                                    if (selectable && selectedRow == rowIndex) {
                                        look.colors.selectionBackground
                                    } else {
                                        look.colors.fieldBackground
                                    },
                                )
                                .then(if (selectable) Modifier.clickable { selectedRow = rowIndex } else Modifier)
                                .padding(4.dp),
                        ) {
                            JLabel(
                                text = value,
                                color = when {
                                    !selectable -> look.colors.disabledForeground
                                    selectedRow == rowIndex -> look.colors.selectionForeground
                                    else -> look.colors.fieldForeground
                                },
                            )
                        }
                    }
                }
            }
            HintText("Clicking a numeric or Boolean cell is ignored; only the name column changes the selection.")
        }
        OutputBox("Selected name: ${rows[selectedRow].first()}")
    }
}
