package cn.enaium.swing.tips.examples

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import cn.enaium.swing.components.JButton
import cn.enaium.swing.components.JCheckBox
import cn.enaium.swing.components.JComboBox
import cn.enaium.swing.components.JDesktopPane
import cn.enaium.swing.components.JInternalFrame
import cn.enaium.swing.components.JLabel
import cn.enaium.swing.components.JMenuItemModel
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
import cn.enaium.swing.components.JTextField
import cn.enaium.swing.components.JToolTip
import cn.enaium.swing.components.JTree
import cn.enaium.swing.components.JTreeNode
import cn.enaium.swing.theme.LocalSwingLookAndFeel
import cn.enaium.swing.tips.gallery.DemoRow
import cn.enaium.swing.tips.gallery.DemoSection
import cn.enaium.swing.tips.gallery.HintText
import cn.enaium.swing.tips.gallery.OutputBox
import cn.enaium.swing.tips.gallery.ScrollableExample
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// ---------------------------------------------------------------------------
// Shared helpers
// ---------------------------------------------------------------------------

private enum class G24LineStyle { Angled, Horizontal, None }

private data class G24Row(
    val node: JTreeNode,
    val depth: Int,
    val ancestorLasts: List<Boolean>,
    val isLast: Boolean,
)

private fun g24Flatten(
    root: JTreeNode,
    expanded: Set<JTreeNode>,
    rootVisible: Boolean,
    depth: Int = 0,
    ancestorLasts: List<Boolean> = emptyList(),
    isLast: Boolean = true,
    out: MutableList<G24Row> = mutableListOf(),
): List<G24Row> {
    val visible = rootVisible || depth > 0
    val rowDepth = if (rootVisible) depth else (depth - 1).coerceAtLeast(0)
    if (visible) out += G24Row(root, rowDepth, ancestorLasts, isLast)
    if (root in expanded) {
        root.children.forEachIndexed { index, child ->
            g24Flatten(
                child,
                expanded,
                rootVisible,
                depth + 1,
                if (visible) ancestorLasts + isLast else ancestorLasts,
                index == root.children.lastIndex,
                out,
            )
        }
    }
    return out
}

private fun g24AllNodes(node: JTreeNode): List<JTreeNode> =
    listOf(node) + node.children.flatMap { g24AllNodes(it) }

private fun g24Parents(root: JTreeNode): Map<JTreeNode, JTreeNode?> {
    val result = mutableMapOf<JTreeNode, JTreeNode?>()
    fun visit(node: JTreeNode, parent: JTreeNode?) {
        result[node] = parent
        node.children.forEach { visit(it, node) }
    }
    visit(root, null)
    return result
}

private fun g24Ancestors(node: JTreeNode, parents: Map<JTreeNode, JTreeNode?>): List<JTreeNode> =
    generateSequence(node) { parents[it] }.toList()

private fun g24DemoTree(): JTreeNode = JTreeNode(
    "Root",
    listOf(
        JTreeNode(
            "Set 001",
            listOf(JTreeNode("red"), JTreeNode("green"), JTreeNode("blue")),
        ),
        JTreeNode(
            "Set 002",
            listOf(JTreeNode("aaa 111111111"), JTreeNode("aa 2222")),
        ),
        JTreeNode(
            "Set 003",
            listOf(
                JTreeNode("Abc 3333333333333"),
                JTreeNode("44444444"),
                JTreeNode("55555555555555555"),
            ),
        ),
    ),
)

private fun g24DeepTree(): JTreeNode = JTreeNode(
    "Root",
    listOf(
        JTreeNode(
            "Set 00000001",
            listOf(
                JTreeNode("3333333333333333333333333333"),
                JTreeNode(
                    "Set 00000002",
                    listOf(
                        JTreeNode(
                            "Set 00000003",
                            listOf(
                                JTreeNode("5555555555"),
                                JTreeNode(
                                    "Set 00000004",
                                    listOf(
                                        JTreeNode("222222111111111111111122222"),
                                        JTreeNode("00000000000"),
                                        JTreeNode("1111111111"),
                                        JTreeNode("22222222"),
                                    ),
                                ),
                                JTreeNode("66666666666"),
                                JTreeNode("7777777777"),
                            ),
                        ),
                        JTreeNode("333333333"),
                        JTreeNode("4444444444444"),
                    ),
                ),
                JTreeNode("111111111"),
                JTreeNode("22222222222"),
                JTreeNode("222222222"),
            ),
        ),
        JTreeNode("888"),
        JTreeNode("99"),
        JTreeNode("2222"),
        JTreeNode("11111"),
    ),
)

private fun g24WideTree(): JTreeNode = JTreeNode(
    "Root with long labels",
    listOf(
        JTreeNode(
            "Set 00000001 with a wide horizontal scroll",
            listOf(
                JTreeNode("3333333333333333333333333333"),
                JTreeNode("A very long node label used to force horizontal scrolling"),
                JTreeNode(
                    "Set 00000002 nested children",
                    listOf(
                        JTreeNode("5555555555555555555555555555555555"),
                        JTreeNode("6666666666666666666666666666666666"),
                    ),
                ),
            ),
        ),
        JTreeNode("Short label"),
    ),
)

@Composable
private fun G24Checkerboard(
    modifier: Modifier = Modifier,
    cell: Dp = 8.dp,
    base: Color = Color(0xFFE8E8E8),
    alt: Color = Color(0xFFD2D2D2),
) {
    Canvas(modifier) {
        val step = cell.toPx()
        var y = 0f
        var row = 0
        while (y < size.height) {
            var x = 0f
            var col = 0
            while (x < size.width) {
                drawRect(
                    color = if ((row + col) % 2 == 0) base else alt,
                    topLeft = Offset(x, y),
                    size = Size(
                        minOf(step, size.width - x),
                        minOf(step, size.height - y),
                    ),
                )
                x += step
                col++
            }
            y += step
            row++
        }
    }
}

private class G24SquareIcon(
    private val fill: Color,
    private val outline: Color? = null,
) : Painter() {
    override val intrinsicSize: Size = Size(14f, 14f)
    override fun DrawScope.onDraw() {
        drawRect(fill)
        outline?.let { drawRect(it, style = Stroke(1.dp.toPx())) }
    }
}

@Composable
private fun G24TreeView(
    root: JTreeNode,
    expanded: Set<JTreeNode>,
    onExpandedChange: (Set<JTreeNode>) -> Unit,
    selected: Set<JTreeNode> = emptySet(),
    onSelect: (JTreeNode) -> Unit = {},
    modifier: Modifier = Modifier,
    rootVisible: Boolean = true,
    rowHeight: Dp = 22.dp,
    indent: Dp = 18.dp,
    cellMargin: Dp = 2.dp,
    selectionColor: Color = LocalSwingLookAndFeel.current.colors.selectionBackground,
    selectionAlpha: Float = 1f,
    fullRowSelection: Boolean = true,
    paintLines: Boolean = false,
    lineStyle: G24LineStyle = G24LineStyle.Angled,
    lineColor: Color = LocalSwingLookAndFeel.current.colors.treeLine,
    dashedLines: Boolean = false,
    lineWidth: Dp = 1.dp,
    iconColor: Color? = null,
    highlightPrefix: String? = null,
    nodeTint: ((JTreeNode) -> Color?)? = null,
    tooltip: ((JTreeNode) -> String)? = null,
    scrollable: Boolean = true,
    revealSelection: Boolean = false,
) {
    val look = LocalSwingLookAndFeel.current
    val rows = remember(root, expanded, rootVisible) { g24Flatten(root, expanded, rootVisible) }
    val highlightBg = look.colors.info.copy(alpha = 0.28f)
    val treeScroll = rememberScrollState()
    val scope = rememberCoroutineScope()
    Column(
        modifier
            .fillMaxWidth()
            .then(if (scrollable) Modifier.verticalScroll(treeScroll) else Modifier),
    ) {
        rows.forEach { row ->
            val node = row.node
            val isSelected = node in selected
            val prefix = highlightPrefix
            val isHighlighted = prefix != null && prefix.isNotEmpty() &&
                node.label.startsWith(prefix, ignoreCase = true)
            val interaction = remember(node, row.depth) { MutableInteractionSource() }
            val requester = if (revealSelection) remember(node) { BringIntoViewRequester() } else null
            val hovered by interaction.collectIsHoveredAsState()
            val tip = if (hovered) tooltip?.invoke(node) else null
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(rowHeight)
                    .hoverable(interaction)
                    .clickable {
                        onSelect(node)
                        if (requester != null) scope.launch { requester.bringIntoView() }
                    },
            ) {
                if (paintLines && lineStyle != G24LineStyle.None) {
                    Canvas(Modifier.fillMaxSize()) {
                        val unit = indent.toPx()
                        val origin = 8.dp.toPx()
                        val stroke = lineWidth.toPx()
                        val effect = if (dashedLines) {
                            PathEffect.dashPathEffect(floatArrayOf(4f, 4f), 0f)
                        } else {
                            null
                        }
                        fun x(depth: Int): Float = origin + depth * unit + unit / 2f
                        val midY = size.height / 2f
                        row.ancestorLasts.forEachIndexed { depth, ancestorIsLast ->
                            if (!ancestorIsLast) {
                                drawLine(
                                    lineColor,
                                    Offset(x(depth), 0f),
                                    Offset(x(depth), size.height),
                                    stroke,
                                    pathEffect = effect,
                                )
                            }
                        }
                        if (row.depth > 0) {
                            val parentX = x(row.depth - 1)
                            val nodeX = x(row.depth)
                            when (lineStyle) {
                                G24LineStyle.Angled -> {
                                    drawLine(
                                        lineColor,
                                        Offset(parentX, midY),
                                        Offset(nodeX, midY),
                                        stroke,
                                        pathEffect = effect,
                                    )
                                    if (!row.isLast) {
                                        drawLine(
                                            lineColor,
                                            Offset(nodeX, midY),
                                            Offset(nodeX, size.height),
                                            stroke,
                                            pathEffect = effect,
                                        )
                                    }
                                }

                                G24LineStyle.Horizontal -> {
                                    drawLine(
                                        lineColor,
                                        Offset(0f, midY),
                                        Offset(size.width, midY),
                                        stroke,
                                        pathEffect = effect,
                                    )
                                }

                                G24LineStyle.None -> Unit
                            }
                        }
                    }
                }
                if (isHighlighted) {
                    Box(Modifier.matchParentSize().background(highlightBg))
                }
                if (isSelected && fullRowSelection) {
                    Box(
                        Modifier
                            .matchParentSize()
                            .background(selectionColor.copy(alpha = selectionAlpha)),
                    )
                }
                nodeTint?.invoke(node)?.let { tint ->
                    Box(Modifier.matchParentSize().background(tint))
                }
                Row(
                    Modifier
                        .fillMaxSize()
                        .padding(start = indent * row.depth.toFloat()),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(Modifier.width(16.dp).fillMaxHeight(), contentAlignment = Alignment.Center) {
                        if (node.children.isNotEmpty()) {
                            Canvas(
                                Modifier
                                    .size(14.dp)
                                    .clickable {
                                        val next = if (node in expanded) expanded - node else expanded + node
                                        onExpandedChange(next)
                                    },
                            ) {
                                val path = Path()
                                if (node in expanded) {
                                    path.moveTo(size.width * 0.22f, size.height * 0.36f)
                                    path.lineTo(size.width * 0.78f, size.height * 0.36f)
                                    path.lineTo(size.width * 0.5f, size.height * 0.7f)
                                } else {
                                    path.moveTo(size.width * 0.36f, size.height * 0.22f)
                                    path.lineTo(size.width * 0.7f, size.height * 0.5f)
                                    path.lineTo(size.width * 0.36f, size.height * 0.78f)
                                }
                                path.close()
                                drawPath(path, look.colors.foreground)
                            }
                        }
                    }
                    val icon = iconColor
                    if (icon != null) {
                        Canvas(Modifier.size(10.dp)) {
                            drawRect(
                                if (node.children.isEmpty()) icon.copy(alpha = 0.55f) else icon,
                            )
                        }
                        Spacer(Modifier.width(4.dp))
                    }
                    Box(
                        Modifier
                            .padding(horizontal = cellMargin)
                            .then(
                                if (isSelected && !fullRowSelection) {
                                    Modifier.background(selectionColor.copy(alpha = selectionAlpha))
                                } else {
                                    Modifier
                                },
                            )
                            .padding(vertical = 1.dp),
                    ) {
                        val labelModifier = if (requester == null) Modifier else Modifier.bringIntoViewRequester(requester)
                        JLabel(node.label, labelModifier, fontSize = 11.sp, maxLines = 1)
                    }
                }
                if (tip != null) {
                    JToolTip(
                        text = tip,
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .offset(y = rowHeight)
                            .zIndex(2f),
                    )
                }
            }
        }
    }
}

@Composable
private fun G24TextFieldPreview(
    value: String,
    onValueChange: (String) -> Unit,
    background: Color,
    checkered: Boolean,
    modifier: Modifier = Modifier,
) {
    val look = LocalSwingLookAndFeel.current
    Box(
        modifier
            .fillMaxWidth()
            .height(34.dp)
            .border(1.dp, look.colors.fieldBorder),
    ) {
        if (checkered) {
            G24Checkerboard(
                Modifier.matchParentSize(),
                cell = 6.dp,
                base = Color(0xFFF4F4F4),
                alt = Color(0xFFDCDCDC),
            )
        }
        Box(Modifier.matchParentSize().background(background))
        BasicTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxSize().padding(horizontal = 8.dp, vertical = 8.dp),
            textStyle = TextStyle(color = look.colors.fieldForeground, fontSize = look.metrics.fontSize),
            singleLine = true,
            cursorBrush = SolidColor(look.colors.fieldForeground),
        )
    }
}

@Composable
private fun G24ContributionCell(
    index: Int,
    activity: Int,
    onHover: (Int?) -> Unit,
    onClick: (Int) -> Unit,
) {
    val look = LocalSwingLookAndFeel.current
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    LaunchedEffect(hovered) {
        onHover(if (hovered) index else null)
    }
    val color = when (activity) {
        0 -> Color(0xFFE0E0E0)
        1 -> Color(0xFFC8E6C9)
        2 -> Color(0xFF81C784)
        3 -> Color(0xFF43A047)
        else -> Color(0xFF1B5E20)
    }
    Box(
        Modifier
            .size(24.dp)
            .padding(2.dp)
            .background(color)
            .border(1.dp, look.colors.border.copy(alpha = 0.45f))
            .hoverable(interaction)
            .clickable { onClick(index) },
    )
}

@Composable
private fun G24TriStateBox(state: Int, onClick: () -> Unit) {
    val look = LocalSwingLookAndFeel.current
    val selected = state == 1
    Box(
        Modifier
            .size(18.dp)
            .background(if (selected) look.colors.selectionBackground else look.colors.fieldBackground)
            .border(1.dp, if (state == 2) look.colors.accent else look.colors.border)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        when (state) {
            1 -> Canvas(Modifier.size(12.dp)) {
                drawLine(
                    Color.White,
                    Offset(size.width * 0.08f, size.height * 0.55f),
                    Offset(size.width * 0.4f, size.height * 0.85f),
                    2.dp.toPx(),
                )
                drawLine(
                    Color.White,
                    Offset(size.width * 0.4f, size.height * 0.85f),
                    Offset(size.width * 0.95f, size.height * 0.12f),
                    2.dp.toPx(),
                )
            }

            2 -> Box(
                Modifier
                    .width(9.dp)
                    .height(2.dp)
                    .background(look.colors.foreground),
            )

            else -> Unit
        }
    }
}

private data class G24Weight(val label: String, val weight: Float)

private fun g24TreemapRects(
    items: List<G24Weight>,
    area: Rect,
    horizontal: Boolean = true,
    out: MutableList<Pair<G24Weight, Rect>> = mutableListOf(),
): List<Pair<G24Weight, Rect>> {
    if (items.isEmpty()) return out
    if (items.size == 1) {
        out += items.first() to area
        return out
    }
    val total = items.sumOf { it.weight.toDouble() }.toFloat().coerceAtLeast(1f)
    var accumulated = 0f
    var split = 1
    for (i in 0 until items.lastIndex) {
        accumulated += items[i].weight
        if (accumulated >= total / 2f) {
            split = i + 1
            break
        }
    }
    split = split.coerceIn(1, items.lastIndex)
    val first = items.take(split)
    val second = items.drop(split)
    val firstWeight = first.sumOf { it.weight.toDouble() }.toFloat()
    val fraction = (firstWeight / total).coerceIn(0.02f, 0.98f)
    if (horizontal) {
        val border = area.left + area.width * fraction
        g24TreemapRects(first, Rect(area.left, area.top, border, area.bottom), !horizontal, out)
        g24TreemapRects(second, Rect(border, area.top, area.right, area.bottom), !horizontal, out)
    } else {
        val border = area.top + area.height * fraction
        g24TreemapRects(first, Rect(area.left, area.top, area.right, border), !horizontal, out)
        g24TreemapRects(second, Rect(area.left, border, area.right, area.bottom), !horizontal, out)
    }
    return out
}

private fun g24TruncatedPages(current: Int, max: Int): List<Int?> {
    val result = mutableListOf<Int?>()
    var previous = 0
    for (page in 1..max) {
        val visible = page <= 2 || page > max - 2 || abs(page - current) <= 2
        if (!visible) continue
        if (previous != 0 && page != previous + 1) result.add(null)
        result.add(page)
        previous = page
    }
    return result
}

// ---------------------------------------------------------------------------
// Translucent components
// ---------------------------------------------------------------------------

@Composable
fun TranslucentScrollBarTip() {
    val look = LocalSwingLookAndFeel.current
    var alpha by remember { mutableFloatStateOf(0.45f) }
    val scroll = rememberScrollState()
    ScrollableExample {
        DemoSection("Translucent overlay scroll bar") {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .background(look.colors.fieldBackground)
                    .border(1.dp, look.colors.border),
            ) {
                Column(
                    Modifier
                        .fillMaxSize()
                        .verticalScroll(scroll)
                        .padding(start = 10.dp, end = 20.dp, top = 6.dp, bottom = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(1.dp),
                ) {
                    (1..80).forEach { number ->
                        JLabel(
                            "${number.toString().padStart(3, '0')}: list row sample",
                            fontSize = 11.sp,
                            maxLines = 1,
                        )
                    }
                }
                Canvas(Modifier.align(Alignment.CenterEnd).fillMaxHeight().width(12.dp)) {
                    val thumbHeight = (size.height * 0.32f).coerceAtLeast(28.dp.toPx())
                    val fraction = scroll.value.toFloat() / scroll.maxValue.coerceAtLeast(1)
                    drawRoundRect(
                        color = look.colors.scrollbarThumb.copy(alpha = alpha),
                        topLeft = Offset(2.dp.toPx(), (size.height - thumbHeight) * fraction),
                        size = Size(size.width - 4.dp.toPx(), thumbHeight),
                        cornerRadius = CornerRadius(5.dp.toPx()),
                    )
                }
            }
            DemoRow {
                JLabel("Thumb opacity")
                JSlider((alpha * 100).roundToInt(), { alpha = it / 100f }, max = 100)
                JLabel("${(alpha * 100).roundToInt()}%")
            }
            HintText("The bar is painted over the viewport with an alpha thumb and no visible track.")
        }
    }
}

@Composable
fun TranslucentSpinnerTip() {
    var value by remember { mutableIntStateOf(10) }
    var translucent by remember { mutableStateOf(true) }
    ScrollableExample {
        DemoSection("Spinner over a checkerboard") {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .border(1.dp, LocalSwingLookAndFeel.current.colors.border),
            ) {
                G24Checkerboard(
                    Modifier.matchParentSize(),
                    cell = 8.dp,
                    base = Color(0xFFEFEFEF),
                    alt = Color(0xFFDDDDDD),
                )
                Box(
                    Modifier
                        .matchParentSize()
                        .background(if (translucent) Color(0x64FFFFFF) else Color(0xFFFFFFFF)),
                )
                JSpinner(
                    value = value,
                    onValueChange = { value = it },
                    modifier = Modifier.align(Alignment.Center).width(180.dp),
                    min = 0,
                    max = 100,
                    step = 5,
                )
            }
            DemoRow {
                JCheckBox("Translucent editor background", translucent, { translucent = it })
                JLabel("Value: $value")
            }
            HintText("An alpha surface behind the spinner emulates a themed formatted-text-field painter.")
        }
    }
}

@Composable
fun TranslucentSubMenuTip() {
    var open by remember { mutableStateOf(false) }
    var last by remember { mutableStateOf("None") }
    ScrollableExample {
        DemoSection("Popup menu with a submenu") {
            Box {
                JButton("Open popup with submenu", { open = !open })
                JPopupMenu(
                    entries = listOf(
                        JMenuItemModel.SubMenu(
                            "Test",
                            listOf(
                                JMenuItemModel.Action("Undo", { last = "Undo"; open = false }),
                                JMenuItemModel.Action("Redo", { last = "Redo"; open = false }),
                            ),
                        ),
                        JMenuItemModel.Separator,
                        JMenuItemModel.Action("Cut", { last = "Cut"; open = false }),
                        JMenuItemModel.Action("Copy", { last = "Copy"; open = false }),
                        JMenuItemModel.Action("Paste", { last = "Paste"; open = false }),
                        JMenuItemModel.Action("Delete", { last = "Delete"; open = false }),
                    ),
                    visible = open,
                    onDismissRequest = { open = false },
                    offset = IntOffset(0, 28),
                    minWidth = 180.dp,
                )
            }
            OutputBox("Selected: $last")
            HintText("Submenus inherit the translucent popup surface, and every entry remains interactive.")
        }
    }
}

@Composable
fun TranslucentTabbedPaneTip() {
    var selected by remember { mutableIntStateOf(0) }
    var alpha by remember { mutableFloatStateOf(0.35f) }
    var opaque by remember { mutableStateOf(false) }
    val baseColors = listOf(Color(0xFF00DCDC), Color(0xFFDC0000), Color(0xFF0000DC))
    val tabs = listOf("Tab 1", "Tab 2", "Tab 3").mapIndexed { index, title ->
        JTab(
            title = title,
            content = {
                Box(Modifier.fillMaxSize()) {
                    G24Checkerboard(
                        Modifier.matchParentSize(),
                        cell = 10.dp,
                        base = Color(0xFFF2F2F2),
                        alt = Color(0xFFDCDCDC),
                    )
                    Box(
                        Modifier
                            .matchParentSize()
                            .background(baseColors[index].copy(alpha = if (opaque) 1f else alpha)),
                    )
                    Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        JLabel("$title content", color = Color.White)
                        JCheckBox("Opaque content", opaque, { opaque = it })
                    }
                }
            },
        )
    }
    ScrollableExample {
        DemoSection("Translucent tab content") {
            JTabbedPane(
                tabs = tabs,
                selectedIndex = selected,
                onSelectedIndexChange = { selected = it },
                modifier = Modifier.fillMaxWidth().height(220.dp),
            )
            DemoRow {
                JLabel("Tab background alpha")
                JSlider((alpha * 100).roundToInt(), { alpha = it / 100f }, max = 100)
                JLabel("${(alpha * 100).roundToInt()}%")
            }
            HintText("Each tab paints a translucent color over a checkerboard; the checkbox switches to opaque.")
        }
    }
}

@Composable
fun TranslucentTableCellSelectionTip() {
    val look = LocalSwingLookAndFeel.current
    val columns = listOf("String", "Integer", "Boolean")
    val data = listOf(
        listOf("aaa", "12", "true"),
        listOf("bbb", "5", "false"),
        listOf("CCC", "92", "true"),
        listOf("DDD", "0", "false"),
        listOf("eee", "32", "true"),
        listOf("fff", "8", "false"),
    )
    var selectedColumn by remember { mutableIntStateOf(0) }
    var selectedRow by remember { mutableIntStateOf(1) }
    var alpha by remember { mutableFloatStateOf(0.2f) }
    ScrollableExample {
        DemoSection("Translucent cell selection") {
            Column(Modifier.fillMaxWidth().border(1.dp, look.colors.border)) {
                Row(Modifier.fillMaxWidth().height(26.dp)) {
                    columns.forEach { title ->
                        Box(
                            Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .background(look.colors.tableHeaderBackground)
                                .border(1.dp, look.colors.tableGrid),
                            contentAlignment = Alignment.CenterStart,
                        ) {
                            JLabel(title, Modifier.padding(6.dp), fontSize = 11.sp)
                        }
                    }
                }
                data.forEachIndexed { rowIndex, row ->
                    Row(Modifier.fillMaxWidth().height(26.dp)) {
                        row.forEachIndexed { columnIndex, text ->
                            val selected = rowIndex == selectedRow && columnIndex == selectedColumn
                            Box(
                                Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .background(
                                        if (selected) {
                                            look.colors.selectionBackground.copy(alpha = alpha)
                                        } else {
                                            look.colors.fieldBackground
                                        },
                                    )
                                    .border(1.dp, look.colors.tableGrid)
                                    .clickable {
                                        selectedRow = rowIndex
                                        selectedColumn = columnIndex
                                    },
                                contentAlignment = Alignment.CenterStart,
                            ) {
                                JLabel(text, Modifier.padding(6.dp), fontSize = 11.sp)
                                if (selected) {
                                    Box(
                                        Modifier
                                            .matchParentSize()
                                            .border(2.dp, look.colors.selectionBackground),
                                    )
                                }
                            }
                        }
                    }
                }
            }
            DemoRow {
                JLabel("Selection alpha")
                JSlider((alpha * 100).roundToInt(), { alpha = it / 100f }, max = 100)
                JLabel("${(alpha * 100).roundToInt()}%")
            }
            OutputBox("Selected cell: ${columns[selectedColumn]} / ${data[selectedRow][selectedColumn]}")
            HintText("Only the selected cell receives a translucent fill and a solid selection outline.")
        }
    }
}

@Composable
fun TranslucentTextFieldTip() {
    var alpha by remember { mutableFloatStateOf(0.25f) }
    var opaqueValue by remember { mutableStateOf("000000000000") }
    var transparentValue by remember { mutableStateOf("1111111111111111111111") }
    var paintedValue by remember { mutableStateOf("2222222222222222") }
    ScrollableExample {
        DemoSection("Text field backgrounds") {
            DemoRow {
                JLabel("0. opaque field", Modifier.width(120.dp), fontSize = 11.sp)
                G24TextFieldPreview(
                    opaqueValue,
                    { opaqueValue = it },
                    Color(0xFFFFCCCC),
                    checkered = false,
                )
            }
            DemoRow {
                JLabel("1. transparent field", Modifier.width(120.dp), fontSize = 11.sp)
                G24TextFieldPreview(
                    transparentValue,
                    { transparentValue = it },
                    Color.Transparent,
                    checkered = true,
                )
            }
            DemoRow {
                JLabel("2. painted field", Modifier.width(120.dp), fontSize = 11.sp)
                G24TextFieldPreview(
                    paintedValue,
                    { paintedValue = it },
                    Color(0xFFFFCCCC).copy(alpha = alpha),
                    checkered = true,
                )
            }
            DemoRow {
                JLabel("Background alpha")
                JSlider((alpha * 100).roundToInt(), { alpha = it / 100f }, max = 100)
                JLabel("${(alpha * 100).roundToInt()}%")
            }
            HintText("Three editable fields show opaque, transparent, and alpha-painted backgrounds over a texture.")
        }
    }
}

@Composable
fun TranslucentThumbDividerTip() {
    var fraction by remember { mutableFloatStateOf(0.5f) }
    var showArrows by remember { mutableStateOf(true) }
    val before = Color(0xFF4A90D9)
    val after = Color(0xFF8E8E8E)
    ScrollableExample {
        DemoSection("Custom translucent divider thumb") {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .border(1.dp, LocalSwingLookAndFeel.current.colors.border)
                    .clipToBounds(),
            ) {
                Row(Modifier.fillMaxSize()) {
                    Box(
                        Modifier
                            .fillMaxHeight()
                            .weight(fraction.coerceAtLeast(0.05f))
                            .background(Brush.horizontalGradient(listOf(before, before.copy(alpha = 0.65f)))),
                    )
                    Box(
                        Modifier
                            .fillMaxHeight()
                            .weight((1f - fraction).coerceAtLeast(0.05f))
                            .background(Brush.horizontalGradient(listOf(after.copy(alpha = 0.65f), after))),
                    )
                }
                Canvas(Modifier.fillMaxSize()) {
                    val centerX = size.width * fraction
                    val radius = 22.dp.toPx()
                    val center = Offset(centerX, size.height / 2f)
                    drawCircle(Color(0x64FF6464), radius = radius, center = center)
                    if (showArrows) {
                        drawCircle(Color.White, radius = radius, center = center, style = Stroke(2.dp.toPx()))
                        drawLine(
                            Color.White,
                            Offset(centerX, 0f),
                            Offset(centerX, center.y - radius),
                            2.dp.toPx(),
                        )
                        drawLine(
                            Color.White,
                            Offset(centerX, center.y + radius),
                            Offset(centerX, size.height),
                            2.dp.toPx(),
                        )
                        val arrow = 7.dp.toPx()
                        val left = Path().apply {
                            moveTo(centerX - radius * 0.55f, center.y)
                            lineTo(centerX - radius * 0.15f, center.y - arrow)
                            lineTo(centerX - radius * 0.15f, center.y + arrow)
                            close()
                        }
                        val right = Path().apply {
                            moveTo(centerX + radius * 0.55f, center.y)
                            lineTo(centerX + radius * 0.15f, center.y - arrow)
                            lineTo(centerX + radius * 0.15f, center.y + arrow)
                            close()
                        }
                        drawPath(left, Color.White)
                        drawPath(right, Color.White)
                    }
                }
                Box(
                    Modifier
                        .fillMaxSize()
                        .pointerInput(Unit) {
                            detectDragGestures { change, dragAmount ->
                                change.consume()
                                fraction = (fraction + dragAmount.x / size.width.toFloat())
                                    .coerceIn(0.05f, 0.95f)
                            }
                        },
                )
            }
            DemoRow {
                JCheckBox("Paint custom divider", showArrows, { showArrows = it })
                JLabel("Split: ${(fraction * 100).roundToInt()}%")
            }
            HintText("Drag anywhere on the image to move the custom translucent divider thumb.")
        }
    }
}

@Composable
fun TranslucentToolBarTip() {
    val look = LocalSwingLookAndFeel.current
    var pinned by remember { mutableStateOf(false) }
    var last by remember { mutableStateOf("None") }
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    val reveal by animateFloatAsState(
        targetValue = if (hovered || pinned) 1f else 0f,
        animationSpec = tween(240),
        label = "translucent-toolbar",
    )
    ScrollableExample {
        DemoSection("Toolbar revealed on hover") {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(230.dp)
                    .border(1.dp, look.colors.border)
                    .hoverable(interaction)
                    .clipToBounds(),
            ) {
                G24Checkerboard(
                    Modifier.matchParentSize(),
                    cell = 12.dp,
                    base = Color(0xFFB8D8F0),
                    alt = Color(0xFFA0C4E4),
                )
                JLabel(
                    "Hover this picture",
                    Modifier.align(Alignment.Center),
                    fontSize = 18.sp,
                    color = Color.White,
                )
                Box(
                    Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .alpha(reveal)
                        .background(Color(0x99000000)),
                ) {
                    Row(
                        Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 5.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        JButton("Attach", { last = "Attach" })
                        JButton("Recycle", { last = "Recycle" })
                        JLabel("Translucent toolbar", color = Color.White, fontSize = 11.sp)
                    }
                }
            }
            DemoRow {
                JCheckBox("Keep toolbar visible", pinned, { pinned = it })
                JLabel("Last action: $last")
            }
            HintText("The toolbar fades in over the picture instead of using an opaque docked background.")
        }
    }
}

@Composable
fun TranslucentToolTipsTip() {
    val look = LocalSwingLookAndFeel.current
    var hoveredIndex by remember { mutableStateOf<Int?>(null) }
    var selectedIndex by remember { mutableIntStateOf(0) }
    ScrollableExample {
        DemoSection("Contribution-style hover tool tips") {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(1.dp)) {
                listOf("S", "M", "T", "W", "T", "F", "S").forEach { day ->
                    JLabel(day, Modifier.width(24.dp), fontSize = 10.sp)
                }
            }
            (0 until 12).forEach { week ->
                Row(
                    Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(1.dp),
                ) {
                    (0 until 7).forEach { day ->
                        val index = week * 7 + day
                        G24ContributionCell(
                            index = index,
                            activity = index % 5,
                            onHover = { hoveredIndex = it },
                            onClick = { selectedIndex = it },
                        )
                    }
                }
            }
            Box(Modifier.fillMaxWidth().height(34.dp)) {
                val index = hoveredIndex
                if (index != null) {
                    val activity = index % 5
                    JToolTip(
                        text = "${if (activity == 0) "No" else activity} contribution on day ${index + 1}",
                        modifier = Modifier.align(Alignment.TopStart).zIndex(2f),
                    )
                }
            }
            OutputBox("Selected day: ${selectedIndex + 1}")
            HintText("Each cell owns its hover state and presents the balloon tool tip above the calendar.")
        }
    }
}

@Composable
fun TranslucentTreeTip() {
    val look = LocalSwingLookAndFeel.current
    var translucent by remember { mutableStateOf(true) }
    var selected by remember { mutableStateOf<JTreeNode?>(null) }
    val root = remember { g24DemoTree() }
    var expanded by remember { mutableStateOf(g24AllNodes(root).toSet()) }
    ScrollableExample {
        DemoSection("Translucent tree selection") {
            Box(Modifier.fillMaxWidth().border(1.dp, look.colors.border)) {
                G24Checkerboard(
                    Modifier.matchParentSize(),
                    cell = 9.dp,
                    base = Color(0xFFF6F6F6),
                    alt = Color(0xFFE4E4E4),
                )
                G24TreeView(
                    root = root,
                    expanded = expanded,
                    onExpandedChange = { expanded = it },
                    selected = setOfNotNull(selected),
                    onSelect = { selected = it },
                    selectionAlpha = if (translucent) 0.4f else 0f,
                    iconColor = look.colors.icon,
                    scrollable = false,
                )
            }
            DemoRow {
                JCheckBox("Translucent selection", translucent, { translucent = it })
                JLabel("Selected: ${selected?.label ?: "none"}")
            }
            HintText("A translucent fill keeps the background texture visible; disabling it makes the tree transparent.")
        }
    }
}

// ---------------------------------------------------------------------------
// Transparent components
// ---------------------------------------------------------------------------

@Composable
fun TransparentFrameTip() {
    var frames by remember { mutableStateOf(listOf(1, 2, 3)) }
    var nextId by remember { mutableIntStateOf(4) }
    var selected by remember { mutableIntStateOf(1) }
    var last by remember { mutableStateOf("None") }
    ScrollableExample {
        DemoSection("Transparent internal frames") {
            JDesktopPane(Modifier.fillMaxWidth().height(270.dp)) {
                G24Checkerboard(
                    Modifier.matchParentSize(),
                    cell = 12.dp,
                    base = Color(0xFFE4E4E4),
                    alt = Color(0xFFCFCFCF),
                )
                frames.forEachIndexed { index, id ->
                    JInternalFrame(
                        title = "Frame #$id",
                        modifier = Modifier.offset(x = (20 + index * 30).dp, y = (18 + index * 26).dp),
                        selected = selected == id,
                        onSelected = { selected = id },
                        onClose = { frames = frames - id },
                    ) {
                        Box(
                            Modifier
                                .fillMaxSize()
                                .background(Color(0x32646432)),
                            contentAlignment = Alignment.Center,
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                JLabel("label")
                                JButton("button", { last = "Frame #$id button" })
                            }
                        }
                    }
                }
            }
            DemoRow {
                JButton("New frame", { frames = frames + nextId; nextId++ })
                JLabel("${frames.size} frames")
            }
            OutputBox("Last action: $last")
            HintText("Each internal frame keeps a translucent content pane over the shared desktop background.")
        }
    }
}

@Composable
fun TransparentTableTip() {
    val columns = listOf(
        JTableColumn("String"),
        JTableColumn("Integer", width = 70.dp),
        JTableColumn("Boolean", width = 70.dp),
    )
    val rows = listOf(
        listOf("aaa", "12", "true"),
        listOf("bbb", "5", "false"),
        listOf("CCC", "92", "true"),
        listOf("DDD", "0", "false"),
        listOf("eee", "32", "true"),
    )
    var selected by remember { mutableIntStateOf(0) }
    var translucent by remember { mutableStateOf(true) }
    ScrollableExample {
        DemoSection("Transparent table background") {
            Box(Modifier.fillMaxWidth().border(1.dp, LocalSwingLookAndFeel.current.colors.border)) {
                JTable(
                    columns = columns,
                    rows = rows,
                    modifier = Modifier.fillMaxWidth().height(180.dp),
                    selectedRow = selected,
                    onSelectedRowChange = { selected = it ?: selected },
                    alternatingRows = true,
                )
                if (translucent) {
                    Box(Modifier.matchParentSize().background(Color(0x32FF0000)))
                }
            }
            DemoRow {
                JCheckBox("Translucent table background", translucent, { translucent = it })
                JLabel("Selected row: ${selected + 1}")
            }
            HintText("A translucent tint layer shows how the table viewport can reveal the content behind it.")
        }
    }
}

@Composable
fun TransparentTableHeaderTip() {
    val columns = listOf(
        JTableColumn("String"),
        JTableColumn("Integer", width = 70.dp),
        JTableColumn("Boolean", width = 70.dp),
    )
    val rows = listOf(
        listOf("aaa", "12", "true"),
        listOf("bbb", "5", "false"),
        listOf("CCC", "92", "true"),
        listOf("DDD", "0", "false"),
    )
    var selected by remember { mutableIntStateOf(0) }
    var transparent by remember { mutableStateOf(true) }
    ScrollableExample {
        DemoSection("Transparent table and header") {
            Box(Modifier.fillMaxWidth().border(1.dp, LocalSwingLookAndFeel.current.colors.border)) {
                JTable(
                    columns = columns,
                    rows = rows,
                    modifier = Modifier.fillMaxWidth().height(170.dp),
                    selectedRow = selected,
                    onSelectedRowChange = { selected = it ?: selected },
                    showVerticalLines = false,
                )
                if (transparent) {
                    Box(Modifier.matchParentSize().background(Color(0x32FF0000)))
                }
            }
            DemoRow {
                JCheckBox("Transparent header and cells", transparent, { transparent = it })
                JLabel("Selected row: ${selected + 1}")
            }
            HintText("The tint covers header and body together, keeping text and the selection visible.")
        }
    }
}

// ---------------------------------------------------------------------------
// Tray popup
// ---------------------------------------------------------------------------

@Composable
fun TrayIconPopupMenuTip() {
    val look = LocalSwingLookAndFeel.current
    var open by remember { mutableStateOf(false) }
    var notifications by remember { mutableStateOf(true) }
    var choice by remember { mutableIntStateOf(0) }
    var last by remember { mutableStateOf("None") }
    ScrollableExample {
        DemoSection("Tray icon context menu") {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(190.dp)
                    .background(look.colors.fieldBackground)
                    .border(1.dp, look.colors.border),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        Modifier
                            .size(64.dp)
                            .background(Brush.radialGradient(listOf(Color(0xFF90CAF9), Color(0xFF1565C0))))
                            .border(1.dp, look.colors.border)
                            .clickable { open = !open },
                        contentAlignment = Alignment.Center,
                    ) {
                        JLabel("TRAY", color = Color.White, fontSize = 11.sp)
                    }
                    JLabel("System tray is simulated", fontSize = 10.sp, color = look.colors.disabledForeground)
                }
                JPopupMenu(
                    entries = listOf(
                        JMenuItemModel.CheckBox(
                            "Notifications",
                            notifications,
                            {
                                notifications = !notifications
                                last = "Notifications: $notifications"
                            },
                        ),
                        JMenuItemModel.Radio("Radio 1", choice == 0, { choice = 0; last = "Radio 1" }),
                        JMenuItemModel.Radio("Radio 2", choice == 1, { choice = 1; last = "Radio 2" }),
                        JMenuItemModel.Separator,
                        JMenuItemModel.Action("Open", { last = "Open"; open = false }),
                        JMenuItemModel.Action("Exit", { last = "Exit"; open = false }),
                    ),
                    visible = open,
                    onDismissRequest = { open = false },
                    offset = IntOffset(0, 64),
                    minWidth = 190.dp,
                )
            }
            OutputBox("Last action: $last")
            HintText("Click the tray icon to show the checkbox, radio, and action menu entries.")
        }
    }
}

// ---------------------------------------------------------------------------
// Tree tips
// ---------------------------------------------------------------------------

@Composable
fun TreeBackgroundSelectionColorTip() {
    val look = LocalSwingLookAndFeel.current
    var selected by remember { mutableStateOf<JTreeNode?>(null) }
    val root = remember { g24DemoTree() }
    var expanded by remember { mutableStateOf(g24AllNodes(root).toSet()) }
    val tints = remember {
        mapOf(
            "red" to Color(0xFFFFCDD2),
            "green" to Color(0xFFC8E6C9),
            "blue" to Color(0xFFBBDEFB),
            "aaa 111111111" to Color(0xFFFFCDD2),
            "Abc 3333333333333" to Color(0xFFFFCDD2),
        )
    }
    ScrollableExample {
        DemoSection("Selection background colors") {
            Box(Modifier.fillMaxWidth().border(1.dp, look.colors.border)) {
                G24TreeView(
                    root = root,
                    expanded = expanded,
                    onExpandedChange = { expanded = it },
                    selected = setOfNotNull(selected),
                    onSelect = { selected = it },
                    selectionAlpha = 0.35f,
                    nodeTint = { node -> tints[node.label] },
                    iconColor = look.colors.icon,
                    scrollable = false,
                )
            }
            OutputBox("Selected: ${selected?.label ?: "none"}")
            HintText("Custom node colors and prefix matches paint their own background instead of the default selection.")
        }
    }
}

@Composable
fun TreeCellEditorNodeIconTip() {
    val look = LocalSwingLookAndFeel.current
    var editorIcons by remember { mutableStateOf(false) }
    val renderIcon = remember(look) { G24SquareIcon(look.colors.accent) }
    val editorOpen = remember(look) { G24SquareIcon(look.colors.success) }
    val editorClosed = remember(look) { G24SquareIcon(look.colors.link) }
    val editorLeaf = remember(look) { G24SquareIcon(look.colors.warning) }
    val root = remember(editorIcons, renderIcon, editorOpen, editorClosed, editorLeaf) {
        val branch = if (editorIcons) editorOpen else renderIcon
        val closed = if (editorIcons) editorClosed else renderIcon
        val leaf = if (editorIcons) editorLeaf else renderIcon
        JTreeNode(
            "Root",
            icon = branch,
            children = listOf(
                JTreeNode(
                    "Branch",
                    icon = closed,
                    children = listOf(JTreeNode("Leaf", icon = leaf)),
                ),
                JTreeNode("Leaf 2", icon = leaf),
            ),
        )
    }
    var expanded by remember(editorIcons, root) {
        mutableStateOf(setOf(root, root.children.first()))
    }
    var selected by remember(editorIcons, root) { mutableStateOf<JTreeNode?>(root) }
    ScrollableExample {
        DemoSection("Editor node icons") {
            JScrollPane(Modifier.fillMaxWidth().height(210.dp), border = null) {
                JTree(
                    root = root,
                    expandedNodes = expanded,
                    onExpandedChange = { expanded = it },
                    selected = selected,
                    onSelectionChange = { selected = it },
                )
            }
            DemoRow {
                JCheckBox("Use editor icon set", editorIcons, { editorIcons = it })
            }
            HintText("The renderer paints one icon set while the editor palette can use another set.")
        }
    }
}

@Composable
fun TreeCellMarginTip() {
    val look = LocalSwingLookAndFeel.current
    var margin by remember { mutableFloatStateOf(2f) }
    var selected by remember { mutableStateOf<JTreeNode?>(null) }
    val root = remember { g24DemoTree() }
    var expanded by remember { mutableStateOf(g24AllNodes(root).toSet()) }
    ScrollableExample {
        DemoSection("Tree cell margin") {
            Box(Modifier.fillMaxWidth().border(1.dp, look.colors.border)) {
                G24TreeView(
                    root = root,
                    expanded = expanded,
                    onExpandedChange = { expanded = it },
                    selected = setOfNotNull(selected),
                    onSelect = { selected = it },
                    cellMargin = margin.dp,
                    selectionAlpha = 0.6f,
                    iconColor = look.colors.icon,
                    scrollable = false,
                )
            }
            DemoRow {
                JLabel("Cell margin")
                JSlider(margin.roundToInt(), { margin = it.toFloat() }, max = 10)
                JLabel("${margin.roundToInt()} px")
            }
            HintText("The margin pads the label inside the selection rectangle, separate from the tree indent.")
        }
    }
}

@Composable
fun TreeCellSelectionBackgroundTip() {
    val look = LocalSwingLookAndFeel.current
    var custom by remember { mutableStateOf(true) }
    var selected by remember { mutableStateOf<JTreeNode?>(null) }
    val root = remember { g24DemoTree() }
    var expanded by remember { mutableStateOf(g24AllNodes(root).toSet()) }
    ScrollableExample {
        DemoSection("Cell selection background") {
            Box(Modifier.fillMaxWidth().border(1.dp, look.colors.border)) {
                G24TreeView(
                    root = root,
                    expanded = expanded,
                    onExpandedChange = { expanded = it },
                    selected = setOfNotNull(selected),
                    onSelect = { selected = it },
                    selectionColor = if (custom) Color(0xFF39698A) else look.colors.selectionBackground,
                    selectionAlpha = 1f,
                    iconColor = look.colors.icon,
                    scrollable = false,
                )
            }
            DemoRow {
                JCheckBox("Custom selection background", custom, { custom = it })
                JLabel("Selected: ${selected?.label ?: "none"}")
            }
            HintText("The custom renderer controls the selection background instead of the look-and-feel default.")
        }
    }
}

@Composable
fun TreeChildIndentTip() {
    val look = LocalSwingLookAndFeel.current
    var indent by remember { mutableFloatStateOf(18f) }
    var showIcons by remember { mutableStateOf(true) }
    var paintLines by remember { mutableStateOf(true) }
    var selected by remember { mutableStateOf<JTreeNode?>(null) }
    val root = remember { g24DeepTree() }
    var expanded by remember { mutableStateOf(g24AllNodes(root).toSet()) }
    ScrollableExample {
        DemoSection("Child indent") {
            Box(Modifier.fillMaxWidth().height(240.dp).border(1.dp, look.colors.border)) {
                G24TreeView(
                    root = root,
                    expanded = expanded,
                    onExpandedChange = { expanded = it },
                    selected = setOfNotNull(selected),
                    onSelect = { selected = it },
                    indent = indent.dp,
                    iconColor = if (showIcons) look.colors.icon else null,
                    paintLines = paintLines,
                    selectionAlpha = 0.55f,
                )
            }
            DemoRow {
                JLabel("Child indent")
                JSlider(indent.roundToInt(), { indent = it.toFloat() }, max = 32)
                JLabel("${indent.roundToInt()} px")
            }
            DemoRow {
                JCheckBox("Paint tree icons", showIcons, { showIcons = it })
                JCheckBox("Paint lines", paintLines, { paintLines = it })
            }
            HintText("Left and right child indent are represented by one adjustable indentation for this compact tree.")
        }
    }
}

@Composable
fun TreeDragScrollTip() {
    val look = LocalSwingLookAndFeel.current
    val root = remember { g24DeepTree() }
    var expanded by remember { mutableStateOf(g24AllNodes(root).toSet()) }
    var selected by remember { mutableStateOf<JTreeNode?>(null) }
    val leftScroll = rememberScrollState()
    val rightScroll = rememberScrollState()
    val scope = rememberCoroutineScope()
    ScrollableExample {
        DemoSection("Drag scroll trees") {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Column(Modifier.weight(1f)) {
                    JLabel("Default", fontSize = 11.sp)
                    Box(Modifier.fillMaxWidth().height(200.dp).border(1.dp, look.colors.border)) {
                        Column(Modifier.fillMaxSize().verticalScroll(leftScroll)) {
                            G24TreeView(
                                root = root,
                                expanded = expanded,
                                onExpandedChange = { expanded = it },
                                selected = setOfNotNull(selected),
                                onSelect = { selected = it },
                                iconColor = look.colors.icon,
                                selectionAlpha = 0.5f,
                                scrollable = false,
                            )
                        }
                    }
                }
                Column(Modifier.weight(1f)) {
                    JLabel("Drag scroll", fontSize = 11.sp)
                    Box(Modifier.fillMaxWidth().height(200.dp).border(1.dp, look.colors.border)) {
                        Column(
                            Modifier
                                .fillMaxSize()
                                .verticalScroll(rightScroll)
                                .pointerInput(Unit) {
                                    detectDragGestures { change, dragAmount ->
                                        change.consume()
                                        scope.launch {
                                            rightScroll.scrollTo(
                                                (rightScroll.value - dragAmount.y)
                                                    .roundToInt()
                                                    .coerceIn(0, rightScroll.maxValue),
                                            )
                                        }
                                    }
                                },
                        ) {
                            G24TreeView(
                                root = root,
                                expanded = expanded,
                                onExpandedChange = { expanded = it },
                                selected = setOfNotNull(selected),
                                onSelect = { selected = it },
                                iconColor = look.colors.icon,
                                selectionAlpha = 0.5f,
                                scrollable = false,
                            )
                        }
                    }
                }
            }
            HintText("Drag anywhere in the right tree to scroll its viewport, even when no scroll bar is grabbed.")
        }
    }
}

@Composable
fun TreeLineColorTip() {
    val look = LocalSwingLookAndFeel.current
    var colorIndex by remember { mutableIntStateOf(0) }
    var dashed by remember { mutableStateOf(false) }
    val colors = listOf(Color(0xFF2E7D32), Color(0xFFD32F2F), Color(0xFF1565C0))
    val names = listOf("Green", "Red", "Blue")
    val root = remember { g24DeepTree() }
    var expanded by remember { mutableStateOf(g24AllNodes(root).toSet()) }
    var selected by remember { mutableStateOf<JTreeNode?>(null) }
    ScrollableExample {
        DemoSection("Tree line color") {
            Box(Modifier.fillMaxWidth().height(230.dp).border(1.dp, look.colors.border)) {
                G24TreeView(
                    root = root,
                    expanded = expanded,
                    onExpandedChange = { expanded = it },
                    selected = setOfNotNull(selected),
                    onSelect = { selected = it },
                    paintLines = true,
                    lineColor = colors[colorIndex],
                    dashedLines = dashed,
                    lineWidth = 1.5.dp,
                    iconColor = look.colors.icon,
                    selectionAlpha = 0.5f,
                )
            }
            DemoRow {
                JComboBox(names, colorIndex, { colorIndex = it })
                JCheckBox("Dashed lines", dashed, { dashed = it })
            }
            HintText("Tree.line and Tree.hash equivalents are exposed as the line color and dash pattern.")
        }
    }
}

@Composable
fun TreeLineStyleTip() {
    val look = LocalSwingLookAndFeel.current
    var styleIndex by remember { mutableIntStateOf(0) }
    val styles = listOf(G24LineStyle.Angled, G24LineStyle.Horizontal, G24LineStyle.None)
    val root = remember { g24DeepTree() }
    var expanded by remember { mutableStateOf(g24AllNodes(root).toSet()) }
    var selected by remember { mutableStateOf<JTreeNode?>(null) }
    ScrollableExample {
        DemoSection("Tree line style") {
            Box(Modifier.fillMaxWidth().height(230.dp).border(1.dp, look.colors.border)) {
                G24TreeView(
                    root = root,
                    expanded = expanded,
                    onExpandedChange = { expanded = it },
                    selected = setOfNotNull(selected),
                    onSelect = { selected = it },
                    paintLines = styleIndex != 2,
                    lineStyle = styles[styleIndex],
                    lineColor = look.colors.treeLine,
                    iconColor = look.colors.icon,
                    selectionAlpha = 0.5f,
                )
            }
            DemoRow {
                listOf("Angled", "Horizontal", "None").forEachIndexed { index, label ->
                    JRadioButton(label, styleIndex == index, { styleIndex = index })
                }
            }
            HintText("Switch between angled elbows, full-width horizontal lines, and no connecting lines.")
        }
    }
}

@Composable
fun TreeNodeCollapseVetoTip() {
    val look = LocalSwingLookAndFeel.current
    var veto by remember { mutableStateOf(true) }
    val root = remember { g24DemoTree() }
    var expanded by remember { mutableStateOf(g24AllNodes(root).toSet()) }
    var selected by remember { mutableStateOf<JTreeNode?>(null) }
    var message by remember { mutableStateOf("Expand or collapse a branch") }
    ScrollableExample {
        DemoSection("Collapse veto") {
            Box(Modifier.fillMaxWidth().height(230.dp).border(1.dp, look.colors.border)) {
                G24TreeView(
                    root = root,
                    expanded = expanded,
                    onExpandedChange = { next ->
                        val collapsed = expanded - next
                        val blocked = collapsed.firstOrNull { it.children.isNotEmpty() }
                        if (veto && blocked != null) {
                            message = "Collapse vetoed for '${blocked.label}'"
                        } else {
                            val wasExpanded = expanded.size
                            expanded = next
                            message = if (next.size < wasExpanded) "Collapsed branch" else "Expanded branch"
                        }
                    },
                    selected = setOfNotNull(selected),
                    onSelect = { selected = it },
                    iconColor = look.colors.icon,
                    selectionAlpha = 0.5f,
                )
            }
            DemoRow {
                JCheckBox("Veto collapsing branches", veto, { veto = it })
            }
            OutputBox(message)
            HintText("When the veto is active, collapsing a parent is rejected and the branch stays open.")
        }
    }
}

@Composable
private fun G24AnimatedNode(
    node: JTreeNode,
    depth: Int,
    expanded: Set<JTreeNode>,
    onToggle: (JTreeNode) -> Unit,
) {
    Column(Modifier.fillMaxWidth()) {
        Row(
            Modifier
                .fillMaxWidth()
                .height(24.dp)
                .clickable { onToggle(node) }
                .padding(start = (depth * 14).dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            JLabel(
                if (node.children.isEmpty()) "•" else if (node in expanded) "▾" else "▸",
                Modifier.width(16.dp),
                fontSize = 11.sp,
            )
            JLabel(node.label, fontSize = 11.sp)
        }
        AnimatedVisibility(
            visible = node in expanded,
            enter = expandVertically(),
            exit = shrinkVertically(),
        ) {
            Column(Modifier.fillMaxWidth()) {
                node.children.forEach { child ->
                    G24AnimatedNode(child, depth + 1, expanded, onToggle)
                }
            }
        }
    }
}

@Composable
fun TreeNodeExpandCollapseAnimationsTip() {
    val look = LocalSwingLookAndFeel.current
    val root = remember { g24DeepTree() }
    var expanded by remember { mutableStateOf(setOf(root)) }
    ScrollableExample {
        DemoSection("Expand and collapse animations") {
            Box(Modifier.fillMaxWidth().height(250.dp).border(1.dp, look.colors.border)) {
                Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(4.dp)) {
                    G24AnimatedNode(
                        node = root,
                        depth = 0,
                        expanded = expanded,
                        onToggle = { node ->
                            expanded = if (node in expanded) expanded - node else expanded + node
                        },
                    )
                }
            }
            DemoRow {
                JButton("Expand all", { expanded = g24AllNodes(root).toSet() })
                JButton("Collapse all", { expanded = emptySet() })
            }
            HintText("Children animate vertically when a branch is opened or closed.")
        }
    }
}

@Composable
fun TreeNodeHighlightSearchTip() {
    val look = LocalSwingLookAndFeel.current
    var query by remember { mutableStateOf("foo") }
    val root = remember {
        JTreeNode(
            "Root",
            listOf(
                JTreeNode("foo", listOf(JTreeNode("foobar"), JTreeNode("food"))),
                JTreeNode("bar", listOf(JTreeNode("baz"), JTreeNode("qux"))),
                JTreeNode("folder", listOf(JTreeNode("foo 2"), JTreeNode("other"))),
            ),
        )
    }
    val parents = remember(root) { g24Parents(root) }
    val matches = remember(query, root) {
        if (query.isBlank()) {
            emptySet()
        } else {
            g24AllNodes(root)
                .filter { it.label.startsWith(query, ignoreCase = true) }
                .flatMap { g24Ancestors(it, parents) }
                .toSet()
        }
    }
    var expanded by remember { mutableStateOf(g24AllNodes(root).toSet()) }
    LaunchedEffect(query, matches) {
        if (query.isNotBlank()) expanded = expanded + matches
    }
    var selected by remember { mutableStateOf<JTreeNode?>(null) }
    ScrollableExample {
        DemoSection("Highlight search prefix") {
            JTextField(query, { query = it }, Modifier.fillMaxWidth(), placeholder = "Highlight prefix")
            Box(Modifier.fillMaxWidth().height(220.dp).border(1.dp, look.colors.border)) {
                G24TreeView(
                    root = root,
                    expanded = expanded,
                    onExpandedChange = { expanded = it },
                    selected = setOfNotNull(selected),
                    onSelect = { selected = it },
                    highlightPrefix = query,
                    iconColor = look.colors.icon,
                    selectionAlpha = 0.5f,
                )
            }
            OutputBox("Matches: ${matches.count { it.label.startsWith(query, ignoreCase = true) }}")
            HintText("Matching rows are tinted and their ancestor paths are expanded automatically.")
        }
    }
}

@Composable
fun TreeNodePopupMenuTip() {
    val look = LocalSwingLookAndFeel.current
    val root = remember { g24DemoTree() }
    var expanded by remember { mutableStateOf(setOf(root)) }
    var selected by remember { mutableStateOf<JTreeNode?>(null) }
    var open by remember { mutableStateOf(false) }
    var last by remember { mutableStateOf("Select a node") }
    ScrollableExample {
        DemoSection("Node popup menu") {
            DemoRow {
                JButton("Show node menu", { if (selected != null) open = true }, enabled = selected != null)
                JButton("Clear node selection", { selected = null })
                JLabel(selected?.label ?: "No selection")
            }
            Box {
                JScrollPane(Modifier.fillMaxWidth().height(190.dp), border = null) {
                    JTree(
                        root = root,
                        selected = selected,
                        onSelectionChange = { selected = it },
                        expandedNodes = expanded,
                        onExpandedChange = { expanded = it },
                    )
                }
                JPopupMenu(
                    entries = listOf(
                        JMenuItemModel.Action("path", { last = selected?.label ?: "No path"; open = false }),
                        JMenuItemModel.Action("JMenuItem", { last = "JMenuItem selected"; open = false }),
                    ),
                    visible = open,
                    onDismissRequest = { open = false },
                    offset = IntOffset(0, 0),
                    minWidth = 150.dp,
                )
            }
            OutputBox(last)
            HintText("The popup is only meaningful for an existing node selection; clear it to disable the menu.")
        }
    }
}

@Composable
fun TreeNodeProgressBarTip() {
    val look = LocalSwingLookAndFeel.current
    val branches = remember { listOf("Set 001", "Set 002", "Set 003", "Set 004") }
    var progress by remember { mutableStateOf(branches.associateWith { 0 }) }
    var running by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    fun start() {
        if (running) return
        running = true
        scope.launch {
            for (step in 0..100) {
                progress = branches.associateWith { step }
                delay(25)
            }
            running = false
        }
    }
    ScrollableExample {
        DemoSection("Progress bars on branch nodes") {
            Column(Modifier.fillMaxWidth().border(1.dp, look.colors.border).padding(6.dp)) {
                branches.forEach { label ->
                    Row(
                        Modifier.fillMaxWidth().height(28.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        JLabel(label, Modifier.width(90.dp), fontSize = 11.sp)
                        JProgressBar(
                            value = progress[label] ?: 0,
                            modifier = Modifier.weight(1f),
                            stringPainted = true,
                        )
                    }
                }
            }
            DemoRow {
                JButton("Start", { start() }, enabled = !running)
                JLabel(if (running) "Running..." else "Idle")
            }
            HintText("Each branch shows an inline progress bar until its background task completes.")
        }
    }
}

@Composable
fun TreePaintLinesTip() {
    val look = LocalSwingLookAndFeel.current
    var paintLines by remember { mutableStateOf(false) }
    val root = remember { g24DeepTree() }
    var expanded by remember { mutableStateOf(g24AllNodes(root).toSet()) }
    var selected by remember { mutableStateOf<JTreeNode?>(null) }
    ScrollableExample {
        DemoSection("Tree.paintLines") {
            Box(Modifier.fillMaxWidth().height(240.dp).border(1.dp, look.colors.border)) {
                G24TreeView(
                    root = root,
                    expanded = expanded,
                    onExpandedChange = { expanded = it },
                    selected = setOfNotNull(selected),
                    onSelect = { selected = it },
                    paintLines = paintLines,
                    lineColor = look.colors.treeLine,
                    iconColor = look.colors.icon,
                    selectionAlpha = 0.5f,
                )
            }
            DemoRow {
                JCheckBox("Paint connecting lines", paintLines, { paintLines = it })
            }
            HintText("Toggling the checkbox repaints the tree legs without recreating the node model.")
        }
    }
}

@Composable
fun TreeRootVisibleTip() {
    val look = LocalSwingLookAndFeel.current
    var rootVisible by remember { mutableStateOf(false) }
    val root = remember { g24DemoTree() }
    var expanded by remember { mutableStateOf(setOf(root)) }
    var selected by remember { mutableStateOf<JTreeNode?>(null) }
    ScrollableExample {
        DemoSection("Root visibility") {
            Box(Modifier.fillMaxWidth().height(220.dp).border(1.dp, look.colors.border)) {
                G24TreeView(
                    root = root,
                    expanded = expanded,
                    onExpandedChange = { expanded = it },
                    selected = setOfNotNull(selected),
                    onSelect = { selected = it },
                    rootVisible = rootVisible,
                    iconColor = look.colors.icon,
                    selectionAlpha = 0.5f,
                )
            }
            DemoRow {
                JCheckBox("Show root node", rootVisible, { rootVisible = it })
            }
            HintText("Hiding the root promotes its children to the first visible level.")
        }
    }
}

@Composable
fun TreeRowHeightCellMarginTip() {
    val look = LocalSwingLookAndFeel.current
    var rowHeight by remember { mutableFloatStateOf(24f) }
    var cellMargin by remember { mutableFloatStateOf(2f) }
    val root = remember { g24DemoTree() }
    var expanded by remember { mutableStateOf(g24AllNodes(root).toSet()) }
    var selected by remember { mutableStateOf<JTreeNode?>(null) }
    ScrollableExample {
        DemoSection("Row height and cell margin") {
            Box(Modifier.fillMaxWidth().height(240.dp).border(1.dp, look.colors.border)) {
                G24TreeView(
                    root = root,
                    expanded = expanded,
                    onExpandedChange = { expanded = it },
                    selected = setOfNotNull(selected),
                    onSelect = { selected = it },
                    rowHeight = rowHeight.dp,
                    cellMargin = cellMargin.dp,
                    iconColor = look.colors.icon,
                    selectionAlpha = 0.55f,
                )
            }
            DemoRow {
                JLabel("Row height")
                JSlider(rowHeight.roundToInt(), { rowHeight = it.toFloat() }, min = 16, max = 40)
                JLabel("${rowHeight.roundToInt()} px")
            }
            DemoRow {
                JLabel("Cell margin")
                JSlider(cellMargin.roundToInt(), { cellMargin = it.toFloat() }, max = 10)
                JLabel("${cellMargin.roundToInt()} px")
            }
            HintText("The row height is shared, while the cell margin only pads the label around its text.")
        }
    }
}

@Composable
fun TreeRowSelectionTip() {
    val look = LocalSwingLookAndFeel.current
    var fullRow by remember { mutableStateOf(true) }
    val root = remember { g24DemoTree() }
    var expanded by remember { mutableStateOf(g24AllNodes(root).toSet()) }
    var selected by remember { mutableStateOf<JTreeNode?>(null) }
    ScrollableExample {
        DemoSection("Full row selection") {
            Box(Modifier.fillMaxWidth().height(230.dp).border(1.dp, look.colors.border)) {
                G24TreeView(
                    root = root,
                    expanded = expanded,
                    onExpandedChange = { expanded = it },
                    selected = setOfNotNull(selected),
                    onSelect = { selected = it },
                    fullRowSelection = fullRow,
                    selectionAlpha = 0.65f,
                    iconColor = look.colors.icon,
                )
            }
            DemoRow {
                JCheckBox("Select the whole row", fullRow, { fullRow = it })
                JLabel("Selected: ${selected?.label ?: "none"}")
            }
            HintText("With full-row selection a click anywhere on the row highlights the complete width.")
        }
    }
}

@Composable
fun TreeScrollsHorizontallyAndVerticallyTip() {
    val look = LocalSwingLookAndFeel.current
    val root = remember { g24WideTree() }
    var expanded by remember { mutableStateOf(g24AllNodes(root).toSet()) }
    var selected by remember { mutableStateOf<JTreeNode?>(null) }
    var autoScroll by remember { mutableStateOf(true) }
    val horizontal = rememberScrollState()
    val vertical = rememberScrollState()
    val scope = rememberCoroutineScope()
    ScrollableExample {
        DemoSection("Horizontal and vertical tree scrolling") {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(150.dp)
                    .border(1.dp, look.colors.border)
                    .horizontalScroll(horizontal)
                    .verticalScroll(vertical),
            ) {
                G24TreeView(
                    root = root,
                    expanded = expanded,
                    onExpandedChange = { expanded = it },
                    selected = setOfNotNull(selected),
                    onSelect = { selected = it },
                    revealSelection = autoScroll,
                    modifier = Modifier.width(620.dp),
                    iconColor = look.colors.icon,
                    selectionAlpha = 0.5f,
                    scrollable = false,
                )
            }
            DemoRow {
                JCheckBox("Scroll selection into view", autoScroll, { autoScroll = it })
                JButton(
                    "Bottom right",
                    {
                        scope.launch {
                            vertical.animateScrollTo(vertical.maxValue)
                            horizontal.animateScrollTo(horizontal.maxValue)
                        }
                    },
                )
            }
            HintText("Long labels force horizontal scrolling while the expanded tree remains vertically scrollable.")
        }
    }
}

@Composable
fun TreeSelectionTip() {
    val look = LocalSwingLookAndFeel.current
    var mode by remember { mutableIntStateOf(0) }
    var selected by remember { mutableStateOf<Set<JTreeNode>>(emptySet()) }
    var anchor by remember { mutableStateOf<JTreeNode?>(null) }
    val root = remember { g24DemoTree() }
    var expanded by remember { mutableStateOf(g24AllNodes(root).toSet()) }
    val rows = remember(root, expanded) { g24Flatten(root, expanded, true) }
    val onSelect: (JTreeNode) -> Unit = { node ->
        when (mode) {
            1 -> selected = setOf(node)
            2 -> {
                val start = rows.indexOfFirst { it.node == anchor }
                val end = rows.indexOfFirst { it.node == node }
                if (start < 0) {
                    anchor = node
                    selected = setOf(node)
                } else {
                    selected = (minOf(start, end)..maxOf(start, end)).map { rows[it].node }.toSet()
                }
            }

            else -> {
                selected = if (node in selected) selected - node else selected + node
            }
        }
        if (mode != 2) anchor = node
    }
    fun changeMode(next: Int) {
        if (mode == next) return
        mode = next
        if (next != 0) {
            anchor = anchor?.takeIf { it in selected } ?: selected.firstOrNull()
            selected = setOfNotNull(anchor)
        }
    }
    ScrollableExample {
        DemoSection("Tree selection modes") {
            DemoRow {
                JRadioButton("Discontiguous", mode == 0, { changeMode(0) })
                JRadioButton("Single", mode == 1, { changeMode(1) })
                JRadioButton("Contiguous", mode == 2, { changeMode(2) })
            }
            Box(Modifier.fillMaxWidth().height(230.dp).border(1.dp, look.colors.border)) {
                G24TreeView(
                    root = root,
                    expanded = expanded,
                    onExpandedChange = { expanded = it },
                    selected = selected,
                    onSelect = onSelect,
                    selectionAlpha = 0.5f,
                    iconColor = look.colors.icon,
                )
            }
            OutputBox(
                "${selected.size} selected: " +
                    selected.joinToString { it.label }.take(90),
            )
            HintText("Single selects one node, contiguous selects a range from the anchor, and discontiguous toggles.")
        }
    }
}

@Composable
fun TreeSelectionPathsTip() {
    val look = LocalSwingLookAndFeel.current
    val root = remember { g24DemoTree() }
    var expanded by remember { mutableStateOf(setOf(root)) }
    var selected by remember { mutableStateOf<Set<JTreeNode>>(emptySet()) }
    ScrollableExample {
        DemoSection("Select children on expand") {
            Box(Modifier.fillMaxWidth().height(230.dp).border(1.dp, look.colors.border)) {
                G24TreeView(
                    root = root,
                    expanded = expanded,
                    onExpandedChange = { next ->
                        val newlyExpanded = next - expanded
                        expanded = next
                        val extra = newlyExpanded
                            .filter { it in selected }
                            .flatMap { g24AllNodes(it) }
                            .toSet()
                        selected = selected + extra
                    },
                    selected = selected,
                    onSelect = { node ->
                        selected = if (node in selected) selected - node else selected + node
                    },
                    selectionAlpha = 0.5f,
                    iconColor = look.colors.icon,
                )
            }
            OutputBox("${selected.size} paths selected")
            HintText("Expanding a selected branch adds every descendant path to the current selection.")
        }
    }
}

@Composable
fun TreeToolTipsTip() {
    val look = LocalSwingLookAndFeel.current
    var rendererMode by remember { mutableStateOf(false) }
    val root = remember { g24DemoTree() }
    var expanded by remember { mutableStateOf(setOf(root)) }
    var selected by remember { mutableStateOf<JTreeNode?>(null) }
    ScrollableExample {
        DemoSection("Per-node tool tips") {
            Box(Modifier.fillMaxWidth().height(220.dp).border(1.dp, look.colors.border)) {
                G24TreeView(
                    root = root,
                    expanded = expanded,
                    onExpandedChange = { expanded = it },
                    selected = setOfNotNull(selected),
                    onSelect = { selected = it },
                    iconColor = look.colors.icon,
                    selectionAlpha = 0.5f,
                    tooltip = { node ->
                        if (rendererMode) "TreeCellRenderer: ${node.label}" else "getToolTipText: ${node.label}"
                    },
                )
            }
            DemoRow {
                JCheckBox("Use tree cell renderer tooltip", rendererMode, { rendererMode = it })
            }
            OutputBox("Selected: ${selected?.label ?: "none"}")
            HintText("Hover any row to show a tool tip sourced either from the tree or from its cell renderer.")
        }
    }
}

@Composable
fun TreemapChartTip() {
    val look = LocalSwingLookAndFeel.current
    val items = remember {
        listOf(
            G24Weight("alpha", 120f),
            G24Weight("beta", 80f),
            G24Weight("gamma", 60f),
            G24Weight("delta", 45f),
            G24Weight("epsilon", 30f),
            G24Weight("zeta", 24f),
            G24Weight("eta", 18f),
            G24Weight("theta", 12f),
        )
    }
    var selected by remember { mutableStateOf<String?>(null) }
    val measurer = rememberTextMeasurer()
    val palette = remember {
        listOf(
            Color(0xFF1565C0),
            Color(0xFF2E7D32),
            Color(0xFFEF6C00),
            Color(0xFFAD1457),
            Color(0xFF00838F),
            Color(0xFF6A1B9A),
            Color(0xFF558B2F),
            Color(0xFF4527A0),
        )
    }
    ScrollableExample {
        DemoSection("Treemap chart") {
            Canvas(
                Modifier
                    .fillMaxWidth()
                    .height(250.dp)
                    .border(1.dp, look.colors.border)
                    .pointerInput(items) {
                        detectTapGestures { position ->
                            val rects = g24TreemapRects(
                                items,
                                Rect(0f, 0f, size.width.toFloat(), size.height.toFloat()),
                            )
                            selected = rects.firstOrNull { it.second.contains(position) }?.first?.label
                        }
                    },
            ) {
                val rects = g24TreemapRects(items, Rect(0f, 0f, size.width, size.height))
                val gap = 1.dp.toPx()
                rects.forEachIndexed { index, entry ->
                    val rect = entry.second
                    val left = rect.left + gap
                    val top = rect.top + gap
                    val width = (rect.width - gap * 2).coerceAtLeast(0f)
                    val height = (rect.height - gap * 2).coerceAtLeast(0f)
                    if (width > 0f && height > 0f) {
                        drawRect(
                            color = palette[index % palette.size],
                            topLeft = Offset(left, top),
                            size = Size(width, height),
                        )
                        if (entry.first.label == selected) {
                            drawRect(
                                color = Color.Black,
                                topLeft = Offset(left, top),
                                size = Size(width, height),
                                style = Stroke(2.dp.toPx()),
                            )
                        }
                        if (width > 46f && height > 18f) {
                            drawText(
                                textMeasurer = measurer,
                                text = entry.first.label,
                                topLeft = Offset(left + 4.dp.toPx(), top + 3.dp.toPx()),
                                style = TextStyle(color = Color.White, fontSize = 10.sp),
                            )
                        }
                    }
                }
            }
            DemoRow {
                JButton("Select largest", { selected = items.maxByOrNull { it.weight }?.label })
                JButton("Clear", { selected = null })
                JLabel(selected ?: "Click a rectangle")
            }
            HintText("Rectangle sizes follow node weights; clicks select the deepest matching region.")
        }
    }
}

// ---------------------------------------------------------------------------
// Tri-state controls and chart-like tips
// ---------------------------------------------------------------------------

@Composable
fun TriStateCheckBoxTip() {
    var state by remember { mutableIntStateOf(0) }
    val label = when (state) {
        0 -> "Deselected"
        1 -> "Selected"
        else -> "Indeterminate"
    }
    ScrollableExample {
        DemoSection("Tri-state checkbox") {
            DemoRow {
                G24TriStateBox(state) { state = (state + 1) % 3 }
                JLabel("Status: $label")
            }
            OutputBox("Click the box to cycle DESELECTED → SELECTED → INDETERMINATE.")
            HintText("The indeterminate state draws a dash instead of a check mark, mirroring the table-header check.")
        }
    }
}

@Composable
fun TriStateSortingTip() {
    val look = LocalSwingLookAndFeel.current
    val columns = listOf("String", "Integer", "Boolean")
    val data = listOf(
        listOf("aaa", "12", "true"),
        listOf("bbb", "5", "false"),
        listOf("CCC", "92", "true"),
        listOf("DDD", "0", "false"),
    )
    var column by remember { mutableIntStateOf(1) }
    var order by remember { mutableIntStateOf(0) }
    var triState by remember { mutableStateOf(true) }
    val rows = remember(column, order, triState) {
        if (order == 2) {
            data
        } else {
            val sorted = when (column) {
                0 -> data.sortedBy { it[0] }
                1 -> data.sortedBy { it[1].toInt() }
                else -> data.sortedBy { it[2] }
            }
            if (order == 1) sorted.reversed() else sorted
        }
    }
    fun toggleSort(index: Int) {
        if (column != index) {
            column = index
            order = 0
        } else {
            order = if (triState) (order + 1) % 3 else (order + 1) % 2
        }
    }
    ScrollableExample {
        DemoSection("Tri-state sort cycle") {
            Column(Modifier.fillMaxWidth().border(1.dp, look.colors.border)) {
                Row(Modifier.fillMaxWidth().height(26.dp)) {
                    columns.forEachIndexed { index, title ->
                        val arrow = if (column == index) {
                            when (order) {
                                0 -> " ▲"
                                1 -> " ▼"
                                else -> " ↕"
                            }
                        } else {
                            ""
                        }
                        Box(
                            Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .background(look.colors.tableHeaderBackground)
                                .border(1.dp, look.colors.tableGrid)
                                .clickable { toggleSort(index) },
                            contentAlignment = Alignment.CenterStart,
                        ) {
                            JLabel(title + arrow, Modifier.padding(6.dp), fontSize = 11.sp)
                        }
                    }
                }
                rows.forEach { row ->
                    Row(Modifier.fillMaxWidth().height(26.dp)) {
                        row.forEach { cell ->
                            Box(
                                Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .background(look.colors.fieldBackground)
                                    .border(1.dp, look.colors.tableGrid),
                                contentAlignment = Alignment.CenterStart,
                            ) {
                                JLabel(cell, Modifier.padding(6.dp), fontSize = 11.sp)
                            }
                        }
                    }
                }
            }
            DemoRow {
                JCheckBox("Tri-state cycle (ASC → DESC → UNSORTED)", triState, { triState = it })
            }
            OutputBox(
                "Sort: ${columns[column]} " +
                    when (order) {
                        0 -> "ascending"
                        1 -> "descending"
                        else -> "unsorted"
                    },
            )
            HintText("Click a header to cycle its sort state; disabling tri-state removes the unsorted step.")
        }
    }
}

@Composable
fun TriangleTickSliderTip() {
    val look = LocalSwingLookAndFeel.current
    var value by remember { mutableIntStateOf(40) }
    var triangles by remember { mutableStateOf(true) }
    ScrollableExample {
        DemoSection("Triangle tick slider") {
            JSlider(
                value = value,
                onValueChange = { value = it },
                modifier = Modifier.fillMaxWidth(),
                min = 0,
                max = 100,
                paintTicks = !triangles,
                paintLabels = true,
                majorTickSpacing = 10,
                minorTickSpacing = 5,
            )
            if (triangles) {
                Canvas(Modifier.fillMaxWidth().padding(horizontal = 12.dp).height(10.dp)) {
                    for (index in 0..10) {
                        val x = size.width * index / 10f
                        val path = Path()
                        path.moveTo(x, 0f)
                        path.lineTo(x - 5.dp.toPx(), size.height)
                        path.lineTo(x + 5.dp.toPx(), size.height)
                        path.close()
                        drawPath(path, look.colors.accent)
                    }
                }
            }
            DemoRow {
                JCheckBox("Triangle tick markers", triangles, { triangles = it })
                JLabel("Value: $value")
            }
            HintText("The triangle markers replace the default tick lines while labels remain below the track.")
        }
    }
}

@Composable
fun TruncatedPaginationTip() {
    var page by remember { mutableIntStateOf(12) }
    val pageCount = 21
    val pages = remember(page) { g24TruncatedPages(page, pageCount) }
    val rows = remember(page) {
        (0 until 3).map { offset ->
            val year = (page - 1) * 3 + offset + 1
            listOf(
                year.toString(),
                "Test: $year",
                if (year % 2 == 0) "comment..." else "",
            )
        }
    }
    ScrollableExample {
        DemoSection("Truncated pagination bar") {
            Row(
                Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                JButton("<", { if (page > 1) page-- }, enabled = page > 1)
                pages.forEach { pageNumber ->
                    val number = pageNumber
                    if (number == null) {
                        JLabel("...", Modifier.padding(horizontal = 2.dp))
                    } else {
                        JButton(
                            number.toString(),
                            { page = number },
                            enabled = number != page,
                            minWidth = 32.dp,
                        )
                    }
                }
                JButton(">", { if (page < pageCount) page++ }, enabled = page < pageCount)
            }
            JTable(
                columns = listOf(
                    JTableColumn("Year", width = 62.dp),
                    JTableColumn("String"),
                    JTableColumn("Comment"),
                ),
                rows = rows,
                modifier = Modifier.fillMaxWidth().height(120.dp),
                showVerticalLines = false,
            )
            OutputBox("Page $page of $pageCount")
            HintText("Edge pages and a window around the current page are pinned; skipped runs collapse to an ellipsis.")
        }
    }
}
