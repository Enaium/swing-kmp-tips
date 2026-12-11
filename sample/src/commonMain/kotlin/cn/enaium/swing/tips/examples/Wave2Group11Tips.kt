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
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectDragGestures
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextDecoration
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
import cn.enaium.swing.components.JDialog
import cn.enaium.swing.components.JEditorContentType
import cn.enaium.swing.components.JEditorPane
import cn.enaium.swing.components.JInternalFrame
import cn.enaium.swing.components.JLabel
import cn.enaium.swing.components.JMenuItemModel
import cn.enaium.swing.components.JOptionPane
import cn.enaium.swing.components.JPanel
import cn.enaium.swing.components.JPasswordField
import cn.enaium.swing.components.JPopupMenu
import cn.enaium.swing.components.JProgressBar
import cn.enaium.swing.components.JRadioButton
import cn.enaium.swing.components.JScrollPane
import cn.enaium.swing.components.JSlider
import cn.enaium.swing.components.JSpinner
import cn.enaium.swing.components.JTable
import cn.enaium.swing.components.JTableColumn
import cn.enaium.swing.components.JTextArea
import cn.enaium.swing.components.JTextField
import cn.enaium.swing.components.JTree
import cn.enaium.swing.components.JTreeNode
import cn.enaium.swing.theme.LocalSwingLookAndFeel
import cn.enaium.swing.theme.SwingLookAndFeel
import cn.enaium.swing.theme.SwingTheme
import cn.enaium.swing.theme.SystemSwingLookAndFeels
import cn.enaium.swing.tips.gallery.ColorSwatch
import cn.enaium.swing.tips.gallery.DemoRow
import cn.enaium.swing.tips.gallery.DemoSection
import cn.enaium.swing.tips.gallery.HintText
import cn.enaium.swing.tips.gallery.LabeledRow
import cn.enaium.swing.tips.gallery.OutputBox
import cn.enaium.swing.tips.gallery.ScrollableExample
import cn.enaium.swing.tips.gallery.toHexRgb
import kotlinx.coroutines.delay
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt

// ---------------------------------------------------------------------------
// Shared helpers
// ---------------------------------------------------------------------------

private val group11Columns = listOf(
    JTableColumn("String", width = 100.dp),
    JTableColumn("Integer", width = 80.dp),
    JTableColumn("Boolean", width = 80.dp),
)

private val group11Rows = listOf(
    listOf("aaa", "12", "true"),
    listOf("bbb", "5", "false"),
    listOf("CCC", "92", "true"),
    listOf("DDD", "0", "false"),
)

@Composable
private fun G11Link(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val look = LocalSwingLookAndFeel.current
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    BasicText(
        text = text,
        modifier = modifier
            .hoverable(interaction)
            .clickable(interactionSource = interaction, indication = null, onClick = onClick),
        style = TextStyle(
            color = if (hovered) look.colors.error else look.colors.link,
            fontSize = look.metrics.fontSize,
            textDecoration = if (hovered) TextDecoration.Underline else TextDecoration.None,
        ),
    )
}

@Composable
private fun G11Window(
    title: String,
    modifier: Modifier = Modifier,
    iconColor: Color? = null,
    titleAlignment: Alignment.Horizontal = Alignment.CenterHorizontally,
    titlePaneHeight: Dp = 24.dp,
    titlePaneInset: Dp = 0.dp,
    titleToolTips: Boolean = false,
    draggable: Boolean = false,
    maximizable: Boolean = false,
    closable: Boolean = true,
    selected: Boolean = true,
    onSelected: () -> Unit = {},
    onMaximize: (() -> Unit)? = null,
    onClose: () -> Unit = {},
    content: @Composable () -> Unit,
) {
    val look = LocalSwingLookAndFeel.current
    val colors = look.colors
    var dragOffset by remember { mutableStateOf(IntOffset.Zero) }
    val titleBarAlignment = when (titleAlignment) {
        Alignment.Start -> Alignment.CenterStart
        Alignment.End -> Alignment.CenterEnd
        else -> Alignment.Center
    }
    Box(
        modifier = modifier
            .offset { dragOffset }
            .background(colors.panelBackground)
            .border(1.dp, colors.windowBorder),
    ) {
        Column(Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(titlePaneHeight)
                    .padding(start = titlePaneInset)
                    .background(
                        if (selected) colors.titleBarBackground else colors.titleBarInactiveBackground,
                    )
                    .clipToBounds()
                    .then(
                        if (draggable) {
                            Modifier.pointerInput(Unit) {
                                detectDragGestures(onDragStart = { onSelected() }) { change, drag ->
                                    change.consume()
                                    dragOffset = dragOffset + IntOffset(
                                        drag.x.roundToInt(),
                                        drag.y.roundToInt(),
                                    )
                                }
                            }
                        } else {
                            Modifier.clickable { onSelected() }
                        },
                    )
                    .padding(horizontal = 2.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (iconColor != null) {
                    Box(
                        Modifier
                            .padding(end = 4.dp)
                            .size(12.dp)
                            .background(iconColor)
                            .border(1.dp, colors.border),
                    )
                }
                Box(Modifier.weight(1f), contentAlignment = titleBarAlignment) {
                    JLabel(
                        text = title,
                        color = if (selected) colors.titleBarForeground else colors.titleBarInactiveForeground,
                        fontSize = 11.sp,
                        maxLines = 1,
                    )
                }
                if (maximizable) {
                    JButton(
                        "□",
                        { onMaximize?.invoke() },
                        modifier = Modifier.width(20.dp).height(titlePaneHeight),
                        minWidth = 0.dp,
                        toolTipText = if (titleToolTips) "Maximize" else null,
                    )
                }
                if (closable) {
                    JButton(
                        "×",
                        onClose,
                        modifier = Modifier.width(20.dp).height(titlePaneHeight),
                        minWidth = 0.dp,
                        toolTipText = if (titleToolTips) "Close" else null,
                    )
                }
            }
            Box(Modifier.fillMaxWidth().weight(1f)) {
                content()
            }
        }
    }
}

@Composable
private fun G11HoverTab(
    title: String,
    selected: Boolean,
    onSelect: () -> Unit,
    onClose: () -> Unit,
) {
    val look = LocalSwingLookAndFeel.current
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    Row(
        modifier = Modifier
            .background(
                when {
                    selected -> look.colors.tabSelectedBackground
                    hovered -> look.colors.tabHoverBackground
                    else -> look.colors.tabBackground
                },
            )
            .border(1.dp, look.colors.tabBorder)
            .hoverable(interaction)
            .clickable(interactionSource = interaction, indication = null, onClick = onSelect)
            .padding(horizontal = 8.dp, vertical = 3.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        JLabel(
            text = title,
            color = if (selected) look.colors.tabSelectedForeground else look.colors.foreground,
        )
        if (hovered) {
            BasicText(
                text = "×",
                modifier = Modifier.clickable(onClick = onClose),
                style = TextStyle(color = look.colors.error, fontSize = 12.sp),
            )
        }
    }
}

@Composable
private fun G11JustifiedText(
    text: String,
    justified: Boolean,
    width: Dp,
    color: Color,
) {
    Row(
        modifier = Modifier.width(width),
        horizontalArrangement = if (justified) Arrangement.SpaceBetween else Arrangement.Start,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        text.forEach { ch ->
            BasicText(ch.toString(), style = TextStyle(color = color, fontSize = 12.sp))
        }
    }
}

@Composable
private fun G11HtmlTablePreview(
    caption: String,
    outerLeft: Color,
    outerTop: Color?,
    cellTop: Color?,
    cellRight: Color?,
    spacing: Dp,
) {
    val measurer = rememberTextMeasurer()
    JPanel(
        modifier = Modifier.fillMaxWidth(),
        border = SwingBorder.Titled(caption),
    ) {
        Canvas(Modifier.fillMaxWidth().height(56.dp)) {
            val pad = spacing.toPx()
            val rowHeight = size.height / 2f
            drawRect(Color(0xFFFFFFCC))
            for (row in 0 until 2) {
                val top = row * rowHeight
                val cellTopLeft = Offset(pad, top + pad)
                val cellSize = Size(size.width - pad * 2, rowHeight - pad * 2)
                drawRect(Color.White, cellTopLeft, cellSize)
                val layout = measurer.measure(
                    "123456789012345678901234567890",
                    style = TextStyle(fontSize = 10.sp, color = Color(0xFF333333)),
                    softWrap = false,
                    maxLines = 1,
                    density = this,
                )
                drawText(
                    textLayoutResult = layout,
                    topLeft = Offset(cellTopLeft.x + 2.dp.toPx(), top + (rowHeight - layout.size.height) / 2f),
                )
                drawLine(
                    color = outerLeft,
                    start = Offset(pad, top + pad),
                    end = Offset(pad, top + rowHeight - pad),
                    strokeWidth = 1.dp.toPx(),
                )
                outerTop?.let {
                    drawLine(
                        color = it,
                        start = Offset(pad, top + pad),
                        end = Offset(size.width - pad, top + pad),
                        strokeWidth = 1.dp.toPx(),
                    )
                }
                cellTop?.let {
                    drawLine(
                        color = it,
                        start = Offset(pad, top + pad),
                        end = Offset(size.width - pad, top + pad),
                        strokeWidth = 1.dp.toPx(),
                    )
                }
                cellRight?.let {
                    drawLine(
                        color = it,
                        start = Offset(size.width - pad, top + pad),
                        end = Offset(size.width - pad, top + rowHeight - pad),
                        strokeWidth = 1.dp.toPx(),
                    )
                }
            }
        }
    }
}

@Composable
private fun G11FlippedBar(
    fraction: Float,
    fromRight: Boolean,
    modifier: Modifier = Modifier,
) {
    val look = LocalSwingLookAndFeel.current
    Canvas(modifier) {
        drawRect(look.colors.progressTrack)
        val filled = size.width * fraction.coerceIn(0f, 1f)
        drawRect(
            color = look.colors.progressBar,
            topLeft = Offset(if (fromRight) size.width - filled else 0f, 0f),
            size = Size(filled, size.height),
        )
        drawRect(look.colors.border, style = Stroke(1f))
    }
}

@Composable
private fun G11FlippedVerticalBar(
    fraction: Float,
    modifier: Modifier = Modifier,
) {
    val look = LocalSwingLookAndFeel.current
    Canvas(modifier) {
        drawRect(look.colors.progressTrack)
        val filled = size.height * fraction.coerceIn(0f, 1f)
        drawRect(
            color = look.colors.progressBar,
            topLeft = Offset(0f, size.height - filled),
            size = Size(size.width, filled),
        )
        drawRect(look.colors.border, style = Stroke(1f))
    }
}

@Composable
private fun G11TriState(
    state: Int,
    onToggle: () -> Unit,
) {
    val look = LocalSwingLookAndFeel.current
    Canvas(
        Modifier
            .size(look.metrics.checkboxSize)
            .clickable(onClick = onToggle),
    ) {
        drawRect(Color.White)
        drawRect(look.colors.controlDarkShadow, style = Stroke(1f))
        when (state) {
            1 -> {
                drawLine(
                    color = look.colors.foreground,
                    start = Offset(size.width * 0.2f, size.height * 0.55f),
                    end = Offset(size.width * 0.45f, size.height * 0.8f),
                    strokeWidth = 2f,
                )
                drawLine(
                    color = look.colors.foreground,
                    start = Offset(size.width * 0.45f, size.height * 0.8f),
                    end = Offset(size.width * 0.82f, size.height * 0.2f),
                    strokeWidth = 2f,
                )
            }
            2 -> drawRect(
                color = look.colors.foreground,
                topLeft = Offset(size.width * 0.25f, size.height * 0.45f),
                size = Size(size.width * 0.5f, size.height * 0.15f),
            )
        }
    }
}

private data class G11Day(val name: String, val short: String, val color: Color)

private val g11Days = listOf(
    G11Day("Sunday", "Sun.", Color(0xFFC62828)),
    G11Day("Monday", "Mon.", Color(0xFF212121)),
    G11Day("Tuesday", "Tue.", Color(0xFF212121)),
    G11Day("Wednesday", "Wed.", Color(0xFF212121)),
    G11Day("Thursday", "Thu.", Color(0xFF212121)),
    G11Day("Friday", "Fri.", Color(0xFF212121)),
    G11Day("Saturday", "Sat.", Color(0xFF1565C0)),
)

private val g11PopupColors = listOf(
    Color.Red, Color.Green, Color.Blue,
    Color(0xFFFF9800), Color.Cyan, Color(0xFFE91E63),
    Color.Yellow, Color.Magenta, Color.Gray,
)

private val g11Palette = listOf(
    Color(0x00FFFFFF),
    Color(0xFF1E1E1E),
    Color(0xFFF5C9A0),
    Color(0xFF3A6EA5),
    Color(0xFFF2D24B),
    Color(0xFF8B4513),
    Color(0xFFFFFFFF),
    Color(0xFFD64545),
    Color(0xFF7A3E9D),
    Color(0xFF2E8B57),
    Color(0xFFFF8C00),
    Color(0xFF00BFFF),
)

private val g11PixelArt = listOf(
    listOf(0, 0, 0, 4, 4, 4, 4, 0, 0, 0),
    listOf(0, 0, 4, 4, 4, 4, 4, 4, 0, 0),
    listOf(0, 4, 4, 2, 2, 2, 2, 4, 4, 0),
    listOf(0, 4, 2, 1, 2, 2, 1, 2, 4, 0),
    listOf(0, 0, 2, 2, 7, 7, 2, 2, 0, 0),
    listOf(0, 0, 0, 3, 3, 3, 3, 0, 0, 0),
    listOf(0, 0, 3, 3, 3, 3, 3, 3, 0, 0),
    listOf(0, 0, 5, 5, 0, 0, 5, 5, 0, 0),
)

private fun g11MetadataText(node: JTreeNode, depth: Int = 0): String {
    val indent = "  ".repeat(depth)
    val head = "$indent<${node.label}>"
    return if (node.children.isEmpty()) {
        head
    } else {
        (listOf(head) + node.children.map { g11MetadataText(it, depth + 1) } + "$indent</${node.label}>")
            .joinToString("\n")
    }
}

private fun g11MetadataRoot(format: String): JTreeNode = JTreeNode(
    label = format,
    children = listOf(
        JTreeNode("version", listOf(JTreeNode("1.0"))),
        JTreeNode(
            "ImageDescriptor",
            listOf(
                JTreeNode("width=100"),
                JTreeNode("height=80"),
                JTreeNode("colorSpaceType=RGB"),
            ),
        ),
        JTreeNode(
            "NativeMetadataFormat",
            listOf(
                JTreeNode("GIFMetadata"),
                JTreeNode("comment='sample metadata'"),
            ),
        ),
    ),
)

// ---------------------------------------------------------------------------
// 1. HorizontalWrapComboPopup
// ---------------------------------------------------------------------------

@Composable
fun HorizontalWrapComboPopupTip() {
    var expanded by remember { mutableStateOf(false) }
    var selected by remember { mutableIntStateOf(0) }
    var narrow by remember { mutableStateOf(false) }
    ScrollableExample {
        DemoSection("Horizontal wrap combo popup") {
            JCheckBox("Narrow field + widened popup", narrow, { narrow = it })
            Box {
                JPanel(
                    modifier = Modifier.width(if (narrow) 56.dp else 190.dp),
                    border = SwingBorder.Line(),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { expanded = !expanded }
                            .padding(4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        ColorSwatch(g11PopupColors[selected], Modifier.size(20.dp))
                        if (!narrow) {
                            JLabel("Color #${selected + 1}")
                        }
                        Spacer(Modifier.weight(1f))
                        BasicText("▼", style = TextStyle(fontSize = 9.sp))
                    }
                }
                if (expanded) {
                    JPanel(
                        modifier = Modifier
                            .padding(top = 26.dp)
                            .width((((g11PopupColors.size + 2) / 3) * 42).dp),
                        background = LocalSwingLookAndFeel.current.colors.popupBackground,
                        border = SwingBorder.Line(),
                    ) {
                        Column(Modifier.padding(3.dp)) {
                            for (row in 0 until 3) {
                                Row {
                                    for (column in 0 until 3) {
                                        val index = row * 3 + column
                                        Box(
                                            Modifier
                                                .padding(2.dp)
                                                .size(34.dp)
                                                .background(g11PopupColors[index])
                                                .border(
                                                    if (index == selected) 2.dp else 1.dp,
                                                    if (index == selected) {
                                                        LocalSwingLookAndFeel.current.colors.focusColor
                                                    } else {
                                                        LocalSwingLookAndFeel.current.colors.border
                                                    },
                                                )
                                                .clickable {
                                                    selected = index
                                                    expanded = false
                                                },
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
            HintText("The popup lays nine color cells out in three horizontal-wrap rows; the narrow field still gets the full popup width.")
        }
        OutputBox("Selected ${g11PopupColors[selected].toHexRgb()} (index $selected)")
    }
}

// ---------------------------------------------------------------------------
// 2. HoverCloseButton
// ---------------------------------------------------------------------------

@Composable
fun HoverCloseButtonTip() {
    var tabs by remember {
        mutableStateOf(listOf("JTree", "JLabel", "JSplitPane"))
    }
    var selected by remember { mutableIntStateOf(0) }
    var sequence by remember { mutableIntStateOf(4) }
    var log by remember { mutableStateOf("Hover a tab to reveal its close button.") }
    fun close(index: Int) {
        if (index !in tabs.indices) return
        log = "removeTabAt($index): ${tabs[index]}"
        tabs = tabs.filterIndexed { i, _ -> i != index }
        selected = if (index < selected) selected - 1 else selected.coerceAtMost(tabs.lastIndex)
    }
    ScrollableExample {
        DemoSection("Close button appears on hover") {
            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                tabs.forEachIndexed { index, title ->
                    G11HoverTab(
                        title = title,
                        selected = selected == index,
                        onSelect = { selected = index },
                        onClose = { close(index) },
                    )
                }
            }
            JPanel(
                modifier = Modifier.fillMaxWidth().height(130.dp),
                background = LocalSwingLookAndFeel.current.colors.fieldBackground,
                border = SwingBorder.Line(),
            ) {
                Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    JLabel(if (tabs.isEmpty()) "No tabs" else "Content: ${tabs[selected]}")
                    JLabel("Close buttons are invisible until the pointer enters a tab.")
                }
            }
            DemoRow {
                JButton("Add tab", {
                    tabs = tabs + "Title$sequence"
                    selected = tabs.lastIndex
                    log = "addTab(Title$sequence)"
                    sequence += 1
                })
                JButton("Close all", {
                    tabs = emptyList()
                    selected = 0
                    log = "removeAll()"
                })
            }
            HintText("The mouse-motion hover state decides which custom tab panel paints its close button.")
        }
        OutputBox(log)
    }
}

// ---------------------------------------------------------------------------
// 3. HoverEnlargedButtonSpinner
// ---------------------------------------------------------------------------

@Composable
fun HoverEnlargedButtonSpinnerTip() {
    var value by remember { mutableIntStateOf(50) }
    var defaultValue by remember { mutableIntStateOf(50) }
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    ScrollableExample {
        DemoSection("Default JSpinner") {
            JSpinner(
                defaultValue,
                { defaultValue = it },
                modifier = Modifier.width(160.dp),
                min = 0,
                max = 100,
            )
            JLabel("default value: $defaultValue")
        }
        DemoSection("Enlarged arrow buttons on hover") {
            Row(
                modifier = Modifier.hoverable(interaction),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                JSpinner(value, { value = it }, modifier = Modifier.width(140.dp), min = 0, max = 100)
                Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    JButton(
                        "▲",
                        { value = (value + 1).coerceAtMost(100) },
                        modifier = Modifier.size(if (hovered) 34.dp else 16.dp),
                        minWidth = 0.dp,
                    )
                    JButton(
                        "▼",
                        { value = (value - 1).coerceAtLeast(0) },
                        modifier = Modifier.size(if (hovered) 34.dp else 16.dp),
                        minWidth = 0.dp,
                    )
                }
            }
            HintText("Entering the editor shows a popup with enlarged increment/decrement buttons; leaving hides it again.")
        }
        OutputBox("Spinner value: $value")
    }
}

// ---------------------------------------------------------------------------
// 4. HtmlCellVerticalAlignment
// ---------------------------------------------------------------------------

@Composable
fun HtmlCellVerticalAlignmentTip() {
    var alignment by remember { mutableStateOf("CENTER") }
    val entries = listOf(
        "font color red" to Color(0xFFD32F2F),
        "font color green" to Color(0xFF2E7D32),
        "font color blue" to Color(0xFF1565C0),
        "font color black" to Color(0xFF212121),
        "font color orange" to Color(0xFFEF6C00),
        "font color gray" to Color(0xFF757575),
    )
    val contentAlignment = when (alignment) {
        "TOP" -> Alignment.TopStart
        "BOTTOM" -> Alignment.BottomStart
        else -> Alignment.CenterStart
    }
    ScrollableExample {
        DemoSection("HTML cell vertical alignment") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("TOP", "CENTER", "BOTTOM").forEach { option ->
                    JRadioButton(option, alignment == option, { alignment = option })
                }
            }
            JPanel(
                modifier = Modifier.fillMaxWidth(),
                background = LocalSwingLookAndFeel.current.colors.fieldBackground,
                border = SwingBorder.Line(),
            ) {
                Column(Modifier.padding(2.dp), verticalArrangement = Arrangement.spacedBy(1.dp)) {
                    JLabel("html", fontWeight = null, color = Color(0xFF444444))
                    entries.forEachIndexed { index, entry ->
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .background(
                                    if (index % 2 == 0) Color(0xFFFFFFFF) else Color(0xFFF4F4F4),
                                )
                                .padding(horizontal = 4.dp, vertical = 3.dp),
                            contentAlignment = contentAlignment,
                        ) {
                            Column {
                                BasicText(
                                    buildAnnotatedString {
                                        withStyle(SpanStyle(color = entry.second)) {
                                            append(entry.first)
                                        }
                                    },
                                    style = TextStyle(fontSize = 12.sp),
                                )
                                BasicText(
                                    "drag select table cells 1 22 333 4444 55555 666666 7777777",
                                    style = TextStyle(fontSize = 12.sp, color = Color(0xFF333333)),
                                )
                            }
                        }
                    }
                }
            }
            HintText("The radio group maps to VerticalAlignment.TOP/CENTER/BOTTOM on the string renderer.")
        }
        OutputBox("Renderer vertical alignment: $alignment")
    }
}

// ---------------------------------------------------------------------------
// 5. HtmlSpinnerEditor
// ---------------------------------------------------------------------------

@Composable
fun HtmlSpinnerEditorTip() {
    var selected by remember { mutableIntStateOf(0) }
    val day = g11Days[selected]
    val annotated = remember(selected) {
        buildAnnotatedString {
            withStyle(SpanStyle(color = day.color)) { append(day.name) }
            withStyle(SpanStyle(color = Color(0xFF888888))) { append(" (${day.short})") }
        }
    }
    ScrollableExample {
        DemoSection("List editor (raw model text)") {
            JSpinner(
                values = g11Days.map { it.name },
                selectedIndex = selected,
                onSelectedIndexChange = { selected = it },
                modifier = Modifier.width(200.dp),
            )
            OutputBox(g11Days[selected].name)
        }
        DemoSection("HtmlListEditor") {
            JPanel(
                modifier = Modifier.fillMaxWidth(),
                background = LocalSwingLookAndFeel.current.colors.fieldBackground,
                border = SwingBorder.Line(),
            ) {
                Box(Modifier.fillMaxWidth().padding(6.dp)) {
                    BasicText(annotated, style = TextStyle(fontSize = 12.sp))
                }
            }
            JLabel("Tooltip text is the selected HTML string: ${g11Days[selected].name}")
            HintText("A JLabel rendering the SpinnerListModel value as HTML keeps the color markup visible in the editor.")
        }
    }
}

// ---------------------------------------------------------------------------
// 6. HtmlTableBorderStyle
// ---------------------------------------------------------------------------

@Composable
fun HtmlTableBorderStyleTip() {
    var cellSpacing by remember { mutableStateOf(true) }
    ScrollableExample {
        DemoSection("HTML table border styles") {
            JCheckBox("cellspacing='1px'", cellSpacing, { cellSpacing = it })
            G11HtmlTablePreview(
                caption = "border-left, border-bottom",
                outerLeft = Color(0xFFD32F2F),
                outerTop = null,
                cellTop = Color(0xFF1565C0),
                cellRight = Color(0xFF2E7D32),
                spacing = 0.dp,
            )
            G11HtmlTablePreview(
                caption = "border-left, border-top",
                outerLeft = Color(0xFFD32F2F),
                outerTop = Color(0xFFD32F2F),
                cellTop = null,
                cellRight = Color(0xFF1565C0),
                spacing = 0.dp,
            )
            G11HtmlTablePreview(
                caption = if (cellSpacing) "cellspacing='1px' on a red table" else "cellspacing='0px'",
                outerLeft = Color(0xFFD32F2F),
                outerTop = null,
                cellTop = null,
                cellRight = null,
                spacing = if (cellSpacing) 1.dp else 0.dp,
            )
            HintText("HTML table borders are emulated per side; cellspacing paints the table background through the gaps.")
        }
    }
}

// ---------------------------------------------------------------------------
// 7. HtmlTableTransferHandler
// ---------------------------------------------------------------------------

@Composable
fun HtmlTableTransferHandlerTip() {
    var sourceRows by remember { mutableStateOf<List<List<String>>>(group11Rows) }
    var targetRows by remember { mutableStateOf<List<List<String>>>(group11Rows.take(2)) }
    var selectedSource by remember { mutableStateOf<Int?>(null) }
    var clipboard by remember { mutableStateOf("<table><tr><td>...</td></tr></table>") }
    var log by remember { mutableStateOf("Select a row and export it as HTML.") }
    ScrollableExample {
        DemoSection("Source table") {
            JScrollPane(Modifier.fillMaxWidth().height(120.dp)) {
                JTable(
                    group11Columns,
                    sourceRows,
                    selectedRow = selectedSource,
                    onSelectedRowChange = { selectedSource = it },
                    alternatingRows = true,
                )
            }
        }
        DemoSection("Target table + HTML transfer") {
            JScrollPane(Modifier.fillMaxWidth().height(104.dp)) {
                JTable(group11Columns, targetRows, alternatingRows = true)
            }
            DemoRow {
                JButton("Export row → HTML", {
                    val row = selectedSource?.let { sourceRows.getOrNull(it) }
                    if (row == null) {
                        log = "No source row selected"
                    } else {
                        clipboard = "<table><tr>" + row.joinToString("") { "<td>$it</td>" } + "</tr></table>"
                        log = "exportToClipboard: ${row.joinToString()}"
                    }
                })
                JButton("Paste HTML → table", {
                    val cells = Regex("<td>(.*?)</td>").findAll(clipboard).map { it.groupValues[1] }.toList()
                    if (cells.size >= 3) {
                        targetRows = targetRows + listOf(listOf(cells[0], cells[1], cells[2]))
                        log = "importData: ${cells.take(3).joinToString()}"
                    } else {
                        log = "Clipboard does not contain a complete table row"
                    }
                })
            }
            JTextArea(clipboard, {}, modifier = Modifier.fillMaxWidth().height(64.dp), editable = false)
            HintText("The transfer handler converts selected table rows to an HTML <table> fragment and back.")
        }
        OutputBox(log)
    }
}

// ---------------------------------------------------------------------------
// 8. HyperlinkHeaderCellRenderer
// ---------------------------------------------------------------------------

@Composable
fun HyperlinkHeaderCellRendererTip() {
    val headers = listOf("String", "Integer", "Boolean")
    var sortColumn by remember { mutableIntStateOf(0) }
    var ascending by remember { mutableStateOf(true) }
    var log by remember { mutableStateOf("Click a header link to sort; hover shows the hyperlink state.") }
    val rows = remember(sortColumn, ascending) {
        val sorted = if (sortColumn == 1) {
            group11Rows.sortedBy { it[1].toIntOrNull() ?: 0 }
        } else {
            group11Rows.sortedBy { it[sortColumn] }
        }
        if (ascending) sorted else sorted.reversed()
    }
    ScrollableExample {
        DemoSection("Hyperlink table header") {
            Row(Modifier.fillMaxWidth()) {
                headers.forEachIndexed { index, header ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .background(LocalSwingLookAndFeel.current.colors.tableHeaderBackground)
                            .border(1.dp, LocalSwingLookAndFeel.current.colors.tableHeaderBorder)
                            .padding(4.dp),
                    ) {
                        if (sortColumn == index) {
                            G11Link(
                                "$header ${if (ascending) "▲" else "▼"}",
                                { log = "sort: $header (${if (ascending) "ascending" else "descending"})" },
                            )
                        } else {
                            G11Link(header, {
                                sortColumn = index
                                ascending = true
                                log = "header hyperlink activated: $header"
                            })
                        }
                    }
                }
            }
            JScrollPane(Modifier.fillMaxWidth().height(110.dp)) {
                JTable(group11Columns, rows, showHeader = false, alternatingRows = true)
            }
            HintText("A custom header renderer underlines the title on hover and routes a click to the sort action.")
        }
        OutputBox(log)
    }
}

// ---------------------------------------------------------------------------
// 9. HyperlinkHoverEffect
// ---------------------------------------------------------------------------

@Composable
fun HyperlinkHoverEffectTip() {
    var log by remember { mutableStateOf("Move the pointer over a link: it turns red and underlines.") }
    ScrollableExample {
        DemoSection("Hover color effect") {
            G11Link("https://ateraimemo.com/", { log = "browse: https://ateraimemo.com/" })
            G11Link("http://example.com/", { log = "browse: http://example.com/" })
            HintText("The ENTERED/EXITED hyperlink events change the anchor color, then repaint the editor.")
        }
        OutputBox(log)
    }
}

// ---------------------------------------------------------------------------
// 10. HyperlinkInTableCell
// ---------------------------------------------------------------------------

@Composable
fun HyperlinkInTableCellTip() {
    var log by remember { mutableStateOf("Click a URL cell to activate its hyperlink.") }
    val rows = listOf(
        "https://docs.oracle.com/" to "Java documentation",
        "https://ateraimemo.com/" to "Swing tips",
        "http://example.com/" to "Example domain",
        "https://openjdk.org/" to "OpenJDK",
    )
    ScrollableExample {
        DemoSection("Hyperlink cells") {
            Row(
                Modifier
                    .fillMaxWidth()
                    .background(LocalSwingLookAndFeel.current.colors.tableHeaderBackground)
                    .padding(4.dp),
            ) {
                JLabel("URI", modifier = Modifier.weight(1.5f), fontWeight = null)
                JLabel("Description", modifier = Modifier.weight(1f), fontWeight = null)
            }
            rows.forEachIndexed { index, row ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .background(
                            if (index % 2 == 0) Color.White else Color(0xFFF4F4F4),
                        )
                        .padding(horizontal = 4.dp, vertical = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(Modifier.weight(1.5f)) {
                        G11Link(row.first, { log = "activated: ${row.first}" })
                    }
                    JLabel(row.second, modifier = Modifier.weight(1f), color = Color(0xFF333333))
                }
            }
            HintText("Only cells in the URI column are painted as links; the renderer tracks hover per view row and column.")
        }
        OutputBox(log)
    }
}

// ---------------------------------------------------------------------------
// 11. HyperlinkLabel
// ---------------------------------------------------------------------------

@Composable
fun HyperlinkLabelTip() {
    var log by remember { mutableStateOf("Choose one of the hyperlink presentations.") }
    val url = "https://ateraimemo.com/"
    ScrollableExample {
        DemoSection("JEditorPane link") {
            G11Link(url, { log = "JEditorPane: $url" })
        }
        DemoSection("UrlLabel, HyperlinkButton and JButton") {
            G11Link(url, { log = "UrlLabel.mousePressed: $url" }, Modifier.fillMaxWidth())
            JButton("HyperlinkButton: $url", { log = "HyperlinkButton.actionPerformed: $url" })
            JButton("Browse with Desktop", { log = "Desktop.browse($url)" })
            HintText("Labels and buttons can all dispatch the same browse action; only the cursor and painting differ.")
        }
        OutputBox(log)
    }
}

// ---------------------------------------------------------------------------
// 12. HyperlinkListener
// ---------------------------------------------------------------------------

@Composable
fun HyperlinkListenerTip() {
    var log by remember { mutableStateOf("Activate a link in either editor.") }
    val html = "<html><body>" +
        "<a href='https://ateraimemo.com/'>https://ateraimemo.com/</a><br>" +
        "<a href='http://example.com/'>http://example.com/</a>" +
        "</body></html>"
    ScrollableExample {
        DemoSection("Editable editor pane") {
            JEditorPane(
                text = html,
                contentType = JEditorContentType.Html,
                editable = true,
                onHyperlinkActivated = { log = "hyperlinkUpdate(editable): $it" },
                modifier = Modifier.fillMaxWidth().height(64.dp),
            )
        }
        DemoSection("Read-only editor pane") {
            JEditorPane(
                text = html,
                contentType = JEditorContentType.Html,
                editable = false,
                onHyperlinkActivated = { log = "hyperlinkUpdate(read-only): $it" },
                modifier = Modifier.fillMaxWidth().height(64.dp),
            )
            HintText("Both panes share one listener contract; the URL is reported when the anchor is activated.")
        }
        OutputBox(log)
    }
}

// ---------------------------------------------------------------------------
// 13. IIOMetadata
// ---------------------------------------------------------------------------

@Composable
fun IIOMetadataTip() {
    val formats = listOf("javax_imageio_gif_image_1.0", "javax_imageio_1.0", "javax_imageio_jpeg_image_1.0")
    var selectedFormat by remember { mutableIntStateOf(0) }
    var selectedNode by remember(selectedFormat) { mutableStateOf<JTreeNode?>(null) }
    val prototype = remember { g11MetadataRoot(formats.first()) }
    val roots = remember { formats.map { if (it == prototype.label) prototype else prototype.copy(label = it) } }
    val root = roots[selectedFormat]
    val dump = remember(selectedFormat) { g11MetadataText(root) }
    ScrollableExample {
        DemoSection("IIOMetadata formats") {
            JComboBox(
                formats,
                selectedFormat,
                { selectedFormat = it },
                modifier = Modifier.width(300.dp),
            )
            JScrollPane(Modifier.fillMaxWidth().height(130.dp)) {
                JTree(root, selected = selectedNode, onSelectionChange = { selectedNode = it })
            }
            HintText("Selecting a format prints its metadata tree; the text tab flattens the same XML nodes.")
        }
        DemoSection("Metadata text") {
            JScrollPane(Modifier.fillMaxWidth().height(130.dp)) {
                JTextArea(dump, {}, editable = false, lineWrap = true, rows = 8)
            }
        }
        OutputBox(selectedNode?.let { "Selected node: ${it.label}" } ?: "Selected node: (none)")
    }
}

// ---------------------------------------------------------------------------
// 14. IconScrollBar
// ---------------------------------------------------------------------------

@Composable
fun IconScrollBarTip() {
    val look = LocalSwingLookAndFeel.current
    val scrollState = rememberScrollState()
    val viewportFraction = 0.3f
    ScrollableExample {
        DemoSection("Scrollbar thumb with circle icons") {
            Row(Modifier.fillMaxWidth().height(170.dp)) {
                JScrollPane(
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    verticalScrollBarPolicy = SwingScrollBarPolicy.Never,
                    verticalScrollState = scrollState,
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth().height(560.dp).padding(8.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                    ) {
                        repeat(40) { index ->
                            JLabel("row $index — drag the custom thumb on the right")
                        }
                    }
                }
                Canvas(
                    modifier = Modifier
                        .width(20.dp)
                        .fillMaxHeight()
                        .background(look.colors.scrollbarTrack)
                        .pointerInput(Unit) {
                            detectDragGestures { change, drag ->
                                change.consume()
                                val maxValue = scrollState.maxValue
                                if (maxValue > 0) {
                                    val thumbHeight = size.height * viewportFraction
                                    val travel = (size.height - thumbHeight).coerceAtLeast(1f)
                                    scrollState.dispatchRawDelta(drag.y * maxValue / travel)
                                }
                            }
                        },
                ) {
                    val fraction = if (scrollState.maxValue > 0) {
                        scrollState.value.toFloat() / scrollState.maxValue
                    } else {
                        0f
                    }
                    val thumbHeight = size.height * viewportFraction
                    val top = fraction * (size.height - thumbHeight)
                    drawRect(
                        color = look.colors.scrollbarThumb,
                        topLeft = Offset(2f, top),
                        size = Size(size.width - 4f, thumbHeight),
                    )
                    val center = Offset(size.width / 2f, top + thumbHeight / 2f)
                    drawCircle(look.colors.foreground, radius = 6f, center = center)
                    drawCircle(look.colors.fieldBackground, radius = 3f, center = center)
                }
            }
            HintText("A custom thumb paints two concentric circles; dragging scrolls the viewport through the shared ScrollState.")
        }
        OutputBox("Viewport offset: ${scrollState.value} / ${scrollState.maxValue}")
    }
}

// ---------------------------------------------------------------------------
// 15. ImmovableFrame
// ---------------------------------------------------------------------------

@Composable
fun ImmovableFrameTip() {
    var immovable by remember { mutableStateOf(true) }
    var log by remember { mutableStateOf("Title-bar drag listeners disabled.") }
    ScrollableExample {
        DemoSection("Lock the internal frame in place") {
            JCheckBox("immovable (no title-bar drag)", immovable, {
                immovable = it
                log = if (it) "Removed MouseMotionListeners from the title pane" else "Title pane can drag again"
            })
            JDesktopPane(Modifier.fillMaxWidth().height(210.dp)) {
                G11Window(
                    title = if (immovable) "immovable" else "movable",
                    modifier = Modifier.offset(8.dp, 8.dp).width(170.dp).fillMaxHeight().padding(bottom = 8.dp),
                    draggable = !immovable,
                    onSelected = { log = "Frame selected" },
                    closable = false,
                ) {
                    Column(Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        JLabel(if (immovable) "Locked" else "Drag the title bar")
                        JButton("Content button", { log = "Content button pressed" })
                    }
                }
                G11Window(
                    title = "movable document",
                    modifier = Modifier.offset(190.dp, 60.dp).width(190.dp).height(110.dp),
                    draggable = true,
                    closable = false,
                    onSelected = { log = "Movable frame selected" },
                ) {
                    JLabel("A normal frame still moves.", Modifier.padding(8.dp))
                }
            }
            HintText("Removing the title pane's mouse motion listeners leaves the frame fixed while the desktop resizes around it.")
        }
        OutputBox(log)
    }
}

// ---------------------------------------------------------------------------
// 16. ImplicitDownCycleTraversal
// ---------------------------------------------------------------------------

@Composable
fun ImplicitDownCycleTraversalTip() {
    var implicitDown by remember { mutableStateOf(true) }
    var subCycleRoot by remember { mutableStateOf(true) }
    var focusStep by remember { mutableIntStateOf(0) }
    var log by remember { mutableStateOf("Focus is on the ImplicitDownCycleTraversal check box.") }
    val steps = listOf("check1", "sub panel root", "JTextArea", "sub check2", "JButton1", "JButton2")
    fun next() {
        focusStep = when (focusStep) {
            0 -> if (subCycleRoot) 1 else 4
            1 -> if (implicitDown) 2 else 4
            2 -> 3
            3 -> 4
            4 -> 5
            else -> 0
        }
        log = "focus -> ${steps[focusStep]}"
    }
    fun previous() {
        focusStep = when (focusStep) {
            0 -> 5
            4 -> if (subCycleRoot && implicitDown) 3 else 0
            5 -> 4
            else -> focusStep - 1
        }
        log = "focus <- ${steps[focusStep]}"
    }
    ScrollableExample {
        DemoSection("Focus traversal policy") {
            JCheckBox("ImplicitDownCycleTraversal", implicitDown, {
                implicitDown = it
                log = "implicitDownCycleTraversal = $it"
            })
            JPanel(
                modifier = Modifier.fillMaxWidth(),
                border = SwingBorder.Titled("sub panel"),
            ) {
                Column(Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    JLabel(
                        text = if (focusStep in 1..3) "focused: ${steps[focusStep]}" else "sub panel",
                        fontWeight = if (focusStep in 1..3) null else null,
                    )
                    JTextArea(
                        value = "JTextArea",
                        onValueChange = {},
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .border(if (focusStep == 2) 2.dp else 1.dp, LocalSwingLookAndFeel.current.colors.fieldBorder),
                    )
                    JCheckBox("sub.FocusCycleRoot", subCycleRoot, {
                        subCycleRoot = it
                        log = "sub.FocusCycleRoot = $it"
                    })
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                JButton("Focus previous", { previous() })
                JButton("Focus next", { next() })
            }
            HintText("With implicit down-cycle traversal on, reaching the sub focus-cycle root descends into its first child.")
        }
        OutputBox("${log}\nCurrent target: ${steps[focusStep]}")
    }
}

// ---------------------------------------------------------------------------
// 17. IndeterminateRegionPainter
// ---------------------------------------------------------------------------

@Composable
fun IndeterminateRegionPainterTip() {
    var running by remember { mutableStateOf(false) }
    val look = LocalSwingLookAndFeel.current
    val transition = rememberInfiniteTransition(label = "indeterminate")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(900, easing = LinearEasing),
            repeatMode = RepeatMode.Restart,
        ),
        label = "phase",
    )
    ScrollableExample {
        DemoSection("Default indeterminate region") {
            JProgressBar(0, Modifier.fillMaxWidth(), indeterminate = running)
        }
        DemoSection("Custom triangular foreground painter") {
            Canvas(Modifier.fillMaxWidth().height(18.dp)) {
                drawRect(look.colors.progressTrack)
                drawRect(look.colors.border, style = Stroke(1f))
                if (running) {
                    val boxWidth = size.width * 0.32f
                    val start = -boxWidth + phase * (size.width + boxWidth)
                    val step = 12.dp.toPx()
                    var x = start
                    while (x < start + boxWidth) {
                        val path = Path().apply {
                            moveTo(x + step * 0.5f, 0f)
                            lineTo(x + step, size.height)
                            lineTo(x + step * 0.5f, size.height)
                            lineTo(x, 0f)
                            close()
                        }
                        drawPath(path, look.colors.progressBar)
                        x += step
                    }
                }
            }
        }
        DemoRow {
            JButton(if (running) "Stop" else "Test start", {
                running = !running
            })
        }
        HintText("An indeterminate painter can replace the default bouncing box with a repeating zigzag region.")
    }
}

// ---------------------------------------------------------------------------
// 18. IndexColorPalette
// ---------------------------------------------------------------------------

@Composable
fun IndexColorPaletteTip() {
    var selectedIndex by remember { mutableIntStateOf(3) }
    var markTransparent by remember { mutableStateOf(true) }
    var log by remember { mutableStateOf("Selected palette index 3.") }
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("Indexed pixel art") {
            Canvas(Modifier.fillMaxWidth().height(130.dp)) {
                val cell = min(size.width / g11PixelArt.first().size, size.height / g11PixelArt.size)
                val originX = (size.width - cell * g11PixelArt.first().size) / 2f
                val originY = (size.height - cell * g11PixelArt.size) / 2f
                g11PixelArt.forEachIndexed { row, values ->
                    values.forEachIndexed { column, index ->
                        val topLeft = Offset(originX + column * cell, originY + row * cell)
                        if (index == 0) {
                            val half = cell / 2f
                            for (dy in 0 until 2) {
                                for (dx in 0 until 2) {
                                    drawRect(
                                        color = if ((dx + dy) % 2 == 0) Color(0xFFE0E0E0) else Color(0xFFBDBDBD),
                                        topLeft = Offset(topLeft.x + dx * half, topLeft.y + dy * half),
                                        size = Size(half, half),
                                    )
                                }
                            }
                            if (markTransparent) {
                                drawRect(Color(0xFFD32F2F), topLeft, Size(cell, cell))
                            }
                        } else {
                            drawRect(g11Palette[index], topLeft, Size(cell, cell))
                        }
                        if (index == selectedIndex) {
                            drawRect(
                                color = Color(0xFFD50000),
                                topLeft = topLeft,
                                size = Size(cell, cell),
                                style = Stroke(1f),
                            )
                        }
                    }
                }
            }
        }
        DemoSection("Palette (select an entry)") {
            Column(verticalArrangement = Arrangement.spacedBy(3.dp)) {
                for (row in 0 until 2) {
                    Row(horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        for (column in 0 until 6) {
                            val index = row * 6 + column
                            Box(
                                Modifier
                                    .size(20.dp)
                                    .background(if (index == 0) Color(0xFFE0E0E0) else g11Palette[index])
                                    .border(
                                        if (index == selectedIndex) 2.dp else 1.dp,
                                        if (index == selectedIndex) Color(0xFFD50000) else look.colors.border,
                                    )
                                    .clickable {
                                        selectedIndex = index
                                        log = "index $index -> ${if (index == 0) "transparent" else g11Palette[index].toHexRgb()}"
                                    },
                            )
                        }
                    }
                }
            }
            JCheckBox("Paint transparent pixel red", markTransparent, { markTransparent = it })
            HintText("Palette indices are mapped back to the IndexColorModel; the transparent pixel can be highlighted.")
        }
        OutputBox(log)
    }
}

// ---------------------------------------------------------------------------
// 19. InheritsPopupMenu
// ---------------------------------------------------------------------------

@Composable
fun InheritsPopupMenuTip() {
    var rows by remember { mutableStateOf<List<List<String>>>(group11Rows) }
    var selected by remember { mutableStateOf<Int?>(0) }
    var inherit by remember { mutableStateOf(true) }
    var fills by remember { mutableStateOf(true) }
    var menuVisible by remember { mutableStateOf(false) }
    var log by remember { mutableStateOf("Right-click inheritance: table -> viewport -> scroll pane.") }
    ScrollableExample {
        DemoSection("Table and scroll pane popup") {
            DemoRow {
                JCheckBox("InheritsPopupMenu", inherit, { inherit = it })
                JCheckBox("FillsViewportHeight", fills, { fills = it })
            }
            Box(Modifier.fillMaxWidth()) {
                JScrollPane(Modifier.fillMaxWidth().height(150.dp)) {
                    JTable(
                        group11Columns,
                        if (fills) rows else rows.take(2),
                        selectedRow = selected,
                        onSelectedRowChange = { selected = it },
                        alternatingRows = true,
                    )
                }
                JPopupMenu(
                    entries = listOf(
                        JMenuItemModel.Action("add", {
                            rows = rows + listOf(listOf("example", "0", "false"))
                            log = "popup add: one row added"
                            menuVisible = false
                        }),
                        JMenuItemModel.Separator,
                        JMenuItemModel.Action(
                            text = "delete",
                            onClick = {
                                val index = selected
                                if (index != null && index in rows.indices) {
                                    rows = rows.filterIndexed { i, _ -> i != index }
                                    selected = null
                                    log = "popup delete: row $index removed"
                                } else {
                                    log = "popup delete: disabled without a selection"
                                }
                                menuVisible = false
                            },
                            enabled = selected != null,
                        ),
                    ),
                    visible = menuVisible,
                    onDismissRequest = { menuVisible = false },
                    offset = IntOffset(40, 40),
                )
            }
            DemoRow {
                JButton("Show popup at table", {
                    menuVisible = true
                    log = if (inherit) "Popup inherited from JScrollPane" else "Popup shown by the table itself"
                })
            }
            HintText("The table inherits the scroll pane's popup; toggling the checkbox demonstrates the difference.")
        }
        OutputBox(log)
    }
}

// ---------------------------------------------------------------------------
// 20. InputContextCaretColor
// ---------------------------------------------------------------------------

@Composable
fun InputContextCaretColorTip() {
    var text by remember {
        mutableStateOf("When IME is enabled, change the color of the caret.\n\n12345")
    }
    var imeEnabled by remember { mutableStateOf(false) }
    val look = LocalSwingLookAndFeel.current
    val caretColor = if (imeEnabled) Color.Red else look.colors.fieldForeground
    ScrollableExample {
        DemoSection("Caret color follows the input context") {
            JCheckBox("IME composition enabled", imeEnabled, { imeEnabled = it })
            BasicTextField(
                value = text,
                onValueChange = { text = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(110.dp)
                    .background(look.colors.fieldBackground)
                    .border(1.dp, look.colors.fieldBorder)
                    .padding(6.dp),
                textStyle = TextStyle(fontSize = 12.sp, color = look.colors.fieldForeground),
                cursorBrush = SolidColor(caretColor),
            )
            DemoRow {
                JLabel("Caret color:")
                Box(Modifier.size(12.dp).background(caretColor).border(1.dp, look.colors.border))
                JLabel(if (imeEnabled) "RED (composition enabled)" else "default")
            }
            HintText("DefaultCaret.paint checks InputContext.isCompositionEnabled() and swaps the caret color.")
        }
        OutputBox("Caret foreground: ${caretColor.toHexRgb()}")
    }
}

// ---------------------------------------------------------------------------
// 21. InputHintPasswordField
// ---------------------------------------------------------------------------

@Composable
fun InputHintPasswordFieldTip() {
    var plain by remember { mutableStateOf("") }
    var hinted by remember { mutableStateOf("") }
    ScrollableExample {
        DemoSection("JPasswordField") {
            LabeledRow("Password:") {
                JPasswordField(plain, { plain = it }, modifier = Modifier.width(220.dp))
            }
            HintText("The default field shows no hint when it is empty.")
        }
        DemoSection("InputHintPasswordField") {
            JPasswordField(
                value = hinted,
                onValueChange = { hinted = it },
                modifier = Modifier.width(220.dp),
                placeholder = "Password",
            )
            HintText("An empty, unfocused field paints the watermark; entering text removes it.")
        }
        OutputBox("plain length=${plain.length}, hint length=${hinted.length}")
    }
}

// ---------------------------------------------------------------------------
// 22. InputMap
// ---------------------------------------------------------------------------

@Composable
fun InputMapTip() {
    var dialog by remember { mutableIntStateOf(0) }
    var log by remember { mutableStateOf("Open one of the dialogs.") }
    val escapeFocus = remember { FocusRequester() }
    LaunchedEffect(dialog) {
        if (dialog == 3) {
            delay(120)
            escapeFocus.requestFocus()
        }
    }
    ScrollableExample {
        DemoSection("JOptionPane and JDialog input maps") {
            JButton("JOptionPane.showMessageDialog", {
                dialog = 1
                log = "showMessageDialog"
            })
            JButton("Default JDialog", {
                dialog = 2
                log = "JDialog(modal) opened"
            })
            JButton("Close JDialog with ESC", {
                dialog = 3
                log = "JDialog opened; InputMap maps ESC to close-it"
            })
            HintText("The last dialog installs an ESC keystroke in WHEN_ANCESTOR_OF_FOCUSED_COMPONENT.")
        }
        OutputBox(log)
    }
    JOptionPane(
        visible = dialog == 1,
        message = "showMessageDialog",
        onResult = { _, _ ->
            dialog = 0
            log = "OptionPane dismissed"
        },
        title = "title",
    )
    if (dialog == 2) {
        JDialog(
            visible = true,
            onDismissRequest = { dialog = 0; log = "JDialog disposed" },
            title = "title",
        ) {
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                JLabel("Message")
                JButton("OK", {
                    dialog = 0
                    log = "OK action disposed the dialog"
                })
            }
        }
    }
    if (dialog == 3) {
        JDialog(
            visible = true,
            onDismissRequest = { dialog = 0; log = "JDialog disposed" },
            title = "title",
        ) {
            Box(
                Modifier
                    .focusRequester(escapeFocus)
                    .focusable()
                    .onPreviewKeyEvent { event ->
                        if (event.type == KeyEventType.KeyDown && event.key == Key.Escape) {
                            dialog = 0
                            log = "ESC -> close-it"
                            true
                        } else {
                            false
                        }
                    },
            ) {
                Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    JLabel("Press ESC to close this dialog.")
                    JButton("OK", {
                        dialog = 0
                        log = "OK action disposed the dialog"
                    })
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 23. InputTypeCheckBox
// ---------------------------------------------------------------------------

@Composable
fun InputTypeCheckBoxTip() {
    var checks by remember {
        mutableStateOf(listOf(true, false, true, false, true, false, true, false))
    }
    var log by remember { mutableStateOf("Header state: INDETERMINATE") }
    val checkedCount = checks.count { it }
    val headerState = when {
        checks.isEmpty() || checkedCount == 0 -> 0
        checkedCount == checks.size -> 1
        else -> 2
    }
    ScrollableExample {
        DemoSection("Check box column with tri-state header") {
            Row(
                Modifier
                    .fillMaxWidth()
                    .background(LocalSwingLookAndFeel.current.colors.tableHeaderBackground)
                    .padding(horizontal = 4.dp, vertical = 3.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
            ) {
                G11TriState(headerState) {
                    checks = if (headerState == 1) {
                        checks.map { false }
                    } else {
                        checks.map { true }
                    }
                    log = if (headerState == 1) "Header cleared all rows" else "Header selected all rows"
                }
                JLabel("Check All", fontWeight = null)
                Spacer(Modifier.weight(1f))
                JLabel("Integer", fontWeight = null, modifier = Modifier.width(70.dp))
                JLabel("String", fontWeight = null, modifier = Modifier.width(70.dp))
            }
            checks.forEachIndexed { index, checked ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .background(if (index % 2 == 0) Color.White else Color(0xFFF4F4F4))
                        .padding(horizontal = 4.dp, vertical = 2.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    JCheckBox("", checked, {
                        checks = checks.toMutableList().also { list -> list[index] = it }
                        log = "row $index -> $it"
                    })
                    JLabel("${index + 1}", modifier = Modifier.width(70.dp))
                    JLabel("Item ${('A' + index)}", modifier = Modifier.width(70.dp))
                }
            }
            HintText("The header check box reports selected, deselected or indeterminate from the Boolean column.")
        }
        OutputBox(log)
    }
}

// ---------------------------------------------------------------------------
// 24. InputVerifierFocusOrder
// ---------------------------------------------------------------------------

@Composable
fun InputVerifierFocusOrderTip() {
    var first by remember { mutableStateOf("") }
    var second by remember { mutableStateOf("") }
    var usePolicy by remember { mutableStateOf(true) }
    var log by remember { mutableStateOf("Both fields must contain 1-6 characters.") }
    val firstValid = first.trim().isNotEmpty() && first.trim().length <= 6
    val secondValid = second.trim().isNotEmpty() && second.trim().length <= 6
    val allValid = firstValid && secondValid
    ScrollableExample {
        DemoSection("Input verifier gates the Next button") {
            JCheckBox("use FocusTraversalPolicy", usePolicy, { usePolicy = it })
            LabeledRow("First input") {
                JTextField(first, { first = it }, modifier = Modifier.width(210.dp), placeholder = "max 6 chars")
                JLabel(if (firstValid) "valid" else "invalid", color = if (firstValid) LocalSwingLookAndFeel.current.colors.success else LocalSwingLookAndFeel.current.colors.error)
            }
            LabeledRow("Second input") {
                JTextField(second, { second = it }, modifier = Modifier.width(210.dp), placeholder = "max 6 chars")
                JLabel(if (secondValid) "valid" else "invalid", color = if (secondValid) LocalSwingLookAndFeel.current.colors.success else LocalSwingLookAndFeel.current.colors.error)
            }
            DemoRow {
                Spacer(Modifier.weight(1f))
                JButton(
                    "Next",
                    {
                        if (!usePolicy || allValid) {
                            log = "Next: first='${first.trim()}', second='${second.trim()}'"
                        } else {
                            log = "Focus yielded: input verifier rejected an incomplete field"
                        }
                    },
                    enabled = !usePolicy || allValid,
                )
            }
            HintText("shouldYieldFocus recomputes whether every field verifies before enabling the traversal target.")
        }
        OutputBox(log)
    }
}

// ---------------------------------------------------------------------------
// 25. InsertComponentBaseline
// ---------------------------------------------------------------------------

@Composable
fun InsertComponentBaselineTip() {
    var defaultChecked by remember { mutableStateOf(true) }
    var baselineChecked by remember { mutableStateOf(true) }
    var cursorChecked by remember { mutableStateOf(true) }
    ScrollableExample {
        DemoSection("Components embedded in text") {
            Row(verticalAlignment = Alignment.CenterVertically) {
                BasicText("Default: ", style = TextStyle(fontSize = 12.sp))
                JCheckBox("CheckBox", defaultChecked, { defaultChecked = it })
            }
            Row {
                BasicText("Baseline: ", style = TextStyle(fontSize = 12.sp), modifier = Modifier.alignByBaseline())
                JCheckBox("CheckBox", baselineChecked, { baselineChecked = it }, Modifier.alignByBaseline())
            }
            Row {
                BasicText("Baseline + cursor: ", style = TextStyle(fontSize = 12.sp), modifier = Modifier.alignByBaseline())
                JCheckBox("setCursor", cursorChecked, { cursorChecked = it }, Modifier.alignByBaseline())
            }
            HintText("setAlignmentY(baseline / height) aligns an inserted component with the text baseline.")
        }
        OutputBox("default=$defaultChecked, baseline=$baselineChecked, cursor=$cursorChecked")
    }
}

// ---------------------------------------------------------------------------
// 26. InsertHtmlText
// ---------------------------------------------------------------------------

@Composable
fun InsertHtmlTextTip() {
    var rows by remember { mutableStateOf(listOf("#AEEEEE" to "initial row")) }
    var counter by remember { mutableIntStateOf(1) }
    var log by remember { mutableStateOf("The HTML table starts with one row.") }
    val html = buildString {
        append("<html><body>head<table id='log' border='1'>")
        rows.forEach { row ->
            append("<tr bgColor='${row.first}'><td>row ${counter + rows.indexOf(row)}</td><td>${row.second}</td></tr>")
        }
        append("</table>tail</body></html>")
    }
    ScrollableExample {
        DemoSection("Insert rows into an HTML table") {
            JEditorPane(
                text = html,
                contentType = JEditorContentType.Html,
                editable = false,
                modifier = Modifier.fillMaxWidth().height(150.dp),
            )
            DemoRow {
                JButton("insertAfterStart", {
                    rows = (listOf("#AEEEEE" to "insertAfterStart $counter") + rows)
                    counter += 1
                    log = "doc.insertAfterStart(log, <tr>)"
                })
                JButton("insertBeforeEnd", {
                    rows = rows + ("#FFFFFF" to "insertBeforeEnd $counter")
                    counter += 1
                    log = "doc.insertBeforeEnd(log, <tr>)"
                })
                JButton("Reset", {
                    rows = listOf("#AEEEEE" to "initial row")
                    log = "Document reset"
                })
            }
            HintText("Both operations address the table element by its id and insert a complete <tr> fragment.")
        }
        OutputBox("${log}\nRows: ${rows.size}")
    }
}

// ---------------------------------------------------------------------------
// 27. InstalledLookAndFeels
// ---------------------------------------------------------------------------

@Composable
fun InstalledLookAndFeelsTip() {
    var selected by remember { mutableIntStateOf(0) }
    var text by remember { mutableStateOf("Swing KMP") }
    var previewCheck by remember { mutableStateOf(true) }
    var previewRadio by remember { mutableStateOf(true) }
    var previewStatus by remember { mutableStateOf("Preview controls are live.") }
    val themes = SystemSwingLookAndFeels
    val theme: SwingLookAndFeel = themes[selected]
    ScrollableExample {
        DemoSection("Installed look and feels") {
            JComboBox(
                themes.map { it.name },
                selected,
                { selected = it },
                modifier = Modifier.width(240.dp),
            )
            SwingTheme(theme) {
                JPanel(
                    modifier = Modifier.fillMaxWidth(),
                    border = SwingBorder.Titled(theme.name),
                ) {
                    Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        DemoRow {
                            JButton("Button", { previewStatus = "Button pressed in ${theme.name}" })
                            JCheckBox("CheckBox", previewCheck, {
                                previewCheck = it
                                previewStatus = "CheckBox = $it"
                            })
                            JRadioButton("RadioButton", previewRadio, {
                                previewRadio = it
                                previewStatus = "RadioButton = $it"
                            })
                        }
                        JTextField(text, { text = it }, modifier = Modifier.width(220.dp))
                        JProgressBar(66, Modifier.fillMaxWidth())
                        JLabel(previewStatus)
                    }
                }
            }
            HintText("UIManager.getInstalledLookAndFeels() is mirrored by the SystemSwingLookAndFeels presets.")
        }
        OutputBox("${theme.name} (dark=${theme.dark})")
    }
}

// ---------------------------------------------------------------------------
// 28. InterIdeographJustify
// ---------------------------------------------------------------------------

@Composable
fun InterIdeographJustifyTip() {
    var justified by remember { mutableStateOf(true) }
    val labels = listOf("会社名", "所在地", "電話番号", "設立", "代表取締役", "事業内容")
    val meanings = listOf("Company", "Address", "Telephone", "Founded", "Representative", "Business")
    ScrollableExample {
        DemoSection("Ideograph justification") {
            JCheckBox("justify first column", justified, { justified = it })
            Row(
                Modifier
                    .fillMaxWidth()
                    .background(LocalSwingLookAndFeel.current.colors.tableHeaderBackground)
                    .padding(4.dp),
            ) {
                JLabel("Justified", modifier = Modifier.width(110.dp), fontWeight = null)
                JLabel("Default", modifier = Modifier.width(110.dp), fontWeight = null)
                JLabel("Meaning", modifier = Modifier.weight(1f), fontWeight = null)
            }
            labels.forEachIndexed { index, label ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .background(if (index % 2 == 0) Color(0xFFF5F5FF) else Color.White)
                        .padding(vertical = 3.dp, horizontal = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    G11JustifiedText(label, justified, 110.dp, Color(0xFF212121))
                    G11JustifiedText(label, false, 110.dp, Color(0xFF212121))
                    BasicText(meanings[index], style = TextStyle(fontSize = 12.sp, color = Color(0xFF333333)))
                }
            }
            HintText("TextLayout#getJustifiedLayout distributes the extra width between ideographs; Latin words are unaffected.")
        }
        OutputBox("Justification: ${if (justified) "on" else "off"}")
    }
}

// ---------------------------------------------------------------------------
// 29. IntercellSpacing
// ---------------------------------------------------------------------------

@Composable
fun IntercellSpacingTip() {
    var verticalLines by remember { mutableStateOf(false) }
    var horizontalLines by remember { mutableStateOf(false) }
    ScrollableExample {
        DemoSection("Intercell spacing and grid lines") {
            DemoRow {
                JCheckBox("setShowVerticalLines", verticalLines, { verticalLines = it })
                JCheckBox("setShowHorizontalLines", horizontalLines, { horizontalLines = it })
            }
            JScrollPane(Modifier.fillMaxWidth().height(140.dp)) {
                JTable(
                    group11Columns,
                    group11Rows,
                    showVerticalLines = verticalLines,
                    showHorizontalLines = horizontalLines,
                    alternatingRows = true,
                )
            }
            HintText("IntercellSpacing is (1,0) or (0,1) when a grid line is shown, otherwise (0,0).")
        }
        OutputBox("spacing=(${if (verticalLines) 1 else 0}, ${if (horizontalLines) 1 else 0})")
    }
}

// ---------------------------------------------------------------------------
// 30. InternalFrameDropTarget
// ---------------------------------------------------------------------------

@Composable
fun InternalFrameDropTargetTip() {
    var firstRows by remember { mutableStateOf<List<List<String>>>(group11Rows) }
    var secondRows by remember { mutableStateOf<List<List<String>>>(group11Rows.take(2)) }
    var firstSelection by remember { mutableStateOf<Int?>(null) }
    var secondSelection by remember { mutableStateOf<Int?>(null) }
    var log by remember { mutableStateOf("Move a selected row between the two internal frames.") }
    ScrollableExample {
        DemoSection("DROP_MODE.INSERT_ROWS between internal frames") {
            JDesktopPane(Modifier.fillMaxWidth().height(290.dp)) {
                JInternalFrame(
                    title = "11111111",
                    modifier = Modifier.offset(6.dp, 4.dp),
                    closable = false,
                ) {
                    Column(Modifier.padding(4.dp)) {
                        JScrollPane(Modifier.fillMaxWidth().height(100.dp)) {
                            JTable(
                                group11Columns,
                                firstRows,
                                selectedRow = firstSelection,
                                onSelectedRowChange = { firstSelection = it },
                            )
                        }
                    }
                }
                JInternalFrame(
                    title = "22222222",
                    modifier = Modifier.offset(64.dp, 90.dp),
                    closable = false,
                ) {
                    Column(Modifier.padding(4.dp)) {
                        JScrollPane(Modifier.fillMaxWidth().height(100.dp)) {
                            JTable(
                                group11Columns,
                                secondRows,
                                selectedRow = secondSelection,
                                onSelectedRowChange = { secondSelection = it },
                            )
                        }
                    }
                }
            }
            DemoRow {
                JButton("Move selected →", {
                    val index = firstSelection
                    if (index != null && index in firstRows.indices) {
                        val row = firstRows[index]
                        firstRows = firstRows.filterIndexed { i, _ -> i != index }
                        secondRows = secondRows + listOf(row)
                        firstSelection = null
                        log = "drop: ${row.joinToString()} -> frame 2"
                    } else {
                        log = "No row selected in frame 1"
                    }
                })
                JButton("← Move selected", {
                    val index = secondSelection
                    if (index != null && index in secondRows.indices) {
                        val row = secondRows[index]
                        secondRows = secondRows.filterIndexed { i, _ -> i != index }
                        firstRows = firstRows + listOf(row)
                        secondSelection = null
                        log = "drop: ${row.joinToString()} -> frame 1"
                    } else {
                        log = "No row selected in frame 2"
                    }
                })
            }
            HintText("Each frame has its own table with INSERT_ROWS drop mode and a shared row transfer handler.")
        }
        OutputBox(log)
    }
}

// ---------------------------------------------------------------------------
// 31. InternalFrameKeyInputOperation
// ---------------------------------------------------------------------------

@Composable
fun InternalFrameKeyInputOperationTip() {
    var width by remember { mutableIntStateOf(200) }
    var height by remember { mutableIntStateOf(100) }
    var resizableSelected by remember { mutableStateOf(true) }
    var fixedSelected by remember { mutableStateOf(false) }
    var log by remember { mutableStateOf("Click a frame, then press Ctrl+Arrow to shrink it.") }
    val resizableFocus = remember { FocusRequester() }
    ScrollableExample {
        DemoSection("InputMap on JDesktopPane") {
            JDesktopPane(Modifier.fillMaxWidth().height(260.dp)) {
                Box(
                    Modifier
                        .offset(8.dp, 6.dp)
                        .width(width.dp)
                        .height(height.dp)
                        .focusRequester(resizableFocus)
                        .onPreviewKeyEvent { event ->
                            if (event.type == KeyEventType.KeyDown && event.isCtrlPressed) {
                                when (event.key) {
                                    Key.DirectionUp -> {
                                        height = max(60, height - 10)
                                        log = "resizable: shrinkUp -> ${width}x$height"
                                        true
                                    }
                                    Key.DirectionDown -> {
                                        height += 10
                                        log = "resizable: shrinkDown -> ${width}x$height"
                                        true
                                    }
                                    Key.DirectionLeft -> {
                                        width = max(120, width - 10)
                                        log = "resizable: shrinkLeft -> ${width}x$height"
                                        true
                                    }
                                    Key.DirectionRight -> {
                                        width += 10
                                        log = "resizable: shrinkRight -> ${width}x$height"
                                        true
                                    }
                                    else -> false
                                }
                            } else {
                                false
                            }
                        }
                        .focusable(),
                ) {
                    G11Window(
                        title = "resizable: true",
                        modifier = Modifier.fillMaxSize(),
                        selected = resizableSelected,
                        draggable = true,
                        closable = false,
                        onSelected = {
                            resizableSelected = true
                            fixedSelected = false
                            resizableFocus.requestFocus()
                        },
                    ) {
                        Column(Modifier.padding(6.dp)) {
                            JLabel("label")
                            JButton("button", { log = "resizable frame button" })
                            JLabel("${width}x$height")
                        }
                    }
                }
                G11Window(
                    title = "resizable: false",
                    modifier = Modifier.offset(150.dp, 130.dp).width(200.dp).height(100.dp),
                    selected = fixedSelected,
                    draggable = true,
                    closable = false,
                    onSelected = {
                        fixedSelected = true
                        resizableSelected = false
                        log = "Fixed frame selected: Ctrl+Arrow is ignored"
                    },
                ) {
                    Column(Modifier.padding(6.dp)) {
                        JLabel("label")
                        JButton("button", { log = "fixed frame button" })
                    }
                }
            }
            DemoRow {
                JButton("Focus resizable frame", { resizableFocus.requestFocus() })
            }
            HintText("The desktop InputMap maps Ctrl+Up/Down/Left/Right to shrink operations on the selected frame.")
        }
        OutputBox(log)
    }
}

// ---------------------------------------------------------------------------
// 32. InternalFrameLayoutTitlePaneAtOrigin
// ---------------------------------------------------------------------------

@Composable
fun InternalFrameLayoutTitlePaneAtOriginTip() {
    var atOrigin by remember { mutableStateOf(true) }
    ScrollableExample {
        DemoSection("InternalFrame title pane layout") {
            JCheckBox("InternalFrame.layoutTitlePaneAtOrigin", atOrigin, { atOrigin = it })
            JDesktopPane(Modifier.fillMaxWidth().height(250.dp)) {
                G11Window(
                    title = "title pane at origin",
                    modifier = Modifier.offset(10.dp, 8.dp).width(230.dp).height(120.dp),
                    titlePaneInset = if (atOrigin) 0.dp else 4.dp,
                    closable = false,
                ) {
                    JLabel("The title bar starts at the frame origin.", Modifier.padding(8.dp))
                }
                G11Window(
                    title = "title pane inset",
                    modifier = Modifier.offset(60.dp, 130.dp).width(230.dp).height(100.dp),
                    titlePaneInset = if (atOrigin) 4.dp else 0.dp,
                    closable = false,
                ) {
                    JLabel("The title bar is inset from the left border.", Modifier.padding(8.dp))
                }
            }
            HintText("The flag controls whether the title pane's layout starts at the frame's 0,0 or inside the border.")
        }
        OutputBox("layoutTitlePaneAtOrigin = $atOrigin")
    }
}

// ---------------------------------------------------------------------------
// 33. InternalFrameMaximizedListener
// ---------------------------------------------------------------------------

@Composable
fun InternalFrameMaximizedListenerTip() {
    var maximized by remember { mutableStateOf(false) }
    var iconified by remember { mutableStateOf(false) }
    var selected by remember { mutableStateOf(true) }
    var log by remember { mutableStateOf("Listening for isMaximum and internal frame lifecycle events.") }
    ScrollableExample {
        DemoSection("Maximize and iconify listeners") {
            JDesktopPane(Modifier.fillMaxWidth().height(260.dp)) {
                if (!iconified) {
                    G11Window(
                        title = "title",
                        modifier = if (maximized) {
                            Modifier.fillMaxSize().padding(4.dp)
                        } else {
                            Modifier.offset(10.dp, 10.dp).width(230.dp).height(140.dp)
                        },
                        selected = selected,
                        maximizable = true,
                        onSelected = {
                            if (!selected) log = "internalFrameActivated: title"
                            selected = true
                        },
                        onMaximize = {
                            maximized = !maximized
                            log = if (maximized) "propertyChange: isMaximum = true (maximized)" else "propertyChange: isMaximum = false (restored)"
                        },
                        onClose = {
                            log = "internalFrameClosing: title"
                            iconified = true
                        },
                    ) {
                        Column(Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            JLabel("Maximized: $maximized")
                            JButton("Content", { log = "Content clicked while ${if (maximized) "maximized" else "restored"}" })
                        }
                    }
                } else {
                    JLabel("title is iconified", Modifier.padding(20.dp))
                }
            }
            DemoRow {
                JButton("Iconify", {
                    iconified = true
                    log = "internalFrameIconified: title"
                })
                JButton("Deiconify", {
                    iconified = false
                    log = "internalFrameDeiconified: title"
                })
                JButton("Restore", {
                    maximized = false
                    log = "internalFrameDeiconified / isMaximum = false"
                })
            }
            HintText("A property change listener catches isMaximum; internal frame listeners log open, close, iconify and activation.")
        }
        OutputBox(log)
    }
}

// ---------------------------------------------------------------------------
// 34. InternalFrameTitleAlignment
// ---------------------------------------------------------------------------

@Composable
fun InternalFrameTitleAlignmentTip() {
    var alignment by remember { mutableStateOf("CENTER") }
    ScrollableExample {
        DemoSection("Title alignment override") {
            DemoRow {
                JRadioButton("CENTER", alignment == "CENTER", { alignment = "CENTER" })
                JRadioButton("LEADING", alignment == "LEADING", { alignment = "LEADING" })
            }
            JDesktopPane(Modifier.fillMaxWidth().height(240.dp)) {
                G11Window(
                    title = "title: CENTER",
                    modifier = Modifier.offset(8.dp, 8.dp).width(250.dp).height(90.dp),
                    titleAlignment = Alignment.CenterHorizontally,
                    closable = false,
                ) {
                    JLabel("Center alignment", Modifier.padding(8.dp))
                }
                G11Window(
                    title = "title: $alignment",
                    modifier = Modifier.offset(36.dp, 120.dp).width(250.dp).height(90.dp),
                    titleAlignment = if (alignment == "LEADING") Alignment.Start else Alignment.CenterHorizontally,
                    closable = false,
                ) {
                    JLabel("Nimbus titleAlignment override", Modifier.padding(8.dp))
                }
            }
            HintText("InternalFrame:InternalFrameTitlePane.titleAlignment accepts CENTER and LEADING.")
        }
        OutputBox("Second frame title alignment: $alignment")
    }
}

// ---------------------------------------------------------------------------
// 35. InternalFrameTitleBar
// ---------------------------------------------------------------------------

@Composable
fun InternalFrameTitleBarTip() {
    var visible by remember { mutableStateOf(true) }
    var log by remember { mutableStateOf("Drag the title bar to move the window.") }
    ScrollableExample {
        DemoSection("Custom title-bar drag listener") {
            JDesktopPane(Modifier.fillMaxWidth().height(260.dp)) {
                if (visible) {
                    G11Window(
                        title = "InternalFrameTitleBar",
                        modifier = Modifier.offset(20.dp, 12.dp).width(280.dp).height(210.dp),
                        draggable = true,
                        onSelected = { log = "Frame selected while dragging" },
                        onClose = {
                            visible = false
                            log = "windowClosing dispatched"
                        },
                    ) {
                        Column(Modifier.padding(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            JTree(remember { JTreeNode("root", listOf(JTreeNode("child 1"), JTreeNode("child 2"))) })
                            JButton("close", {
                                visible = false
                                log = "close button dispatched WINDOW_CLOSING"
                            })
                        }
                    }
                } else {
                    JLabel("Window closed", Modifier.padding(20.dp))
                }
            }
            DemoRow {
                JButton("Reopen frame", {
                    visible = true
                    log = "Frame reopened"
                })
            }
            HintText("The title bar removes the default mouse listeners and installs a DragWindowListener instead.")
        }
        OutputBox(log)
    }
}

// ---------------------------------------------------------------------------
// 36. InternalFrameTitleButtonToolTipsOn
// ---------------------------------------------------------------------------

@Composable
fun InternalFrameTitleButtonToolTipsOnTip() {
    var toolTips by remember { mutableStateOf(true) }
    var log by remember { mutableStateOf("Hover the title-bar buttons to read their tooltips.") }
    ScrollableExample {
        DemoSection("InternalFrame.titleButtonToolTipsOn") {
            JCheckBox("InternalFrame.titleButtonToolTipsOn", toolTips, { toolTips = it })
            JDesktopPane(Modifier.fillMaxWidth().height(220.dp)) {
                G11Window(
                    title = "JInternalFrame",
                    modifier = Modifier.offset(8.dp, 8.dp).width(260.dp).height(110.dp),
                    titleToolTips = toolTips,
                    maximizable = true,
                    onMaximize = { log = "Maximize button clicked" },
                    onClose = { log = "Close button clicked" },
                ) {
                    JLabel("Title buttons: ${if (toolTips) "tooltips on" else "tooltips off"}", Modifier.padding(8.dp))
                }
                G11Window(
                    title = "Second frame",
                    modifier = Modifier.offset(50.dp, 130.dp).width(230.dp).height(80.dp),
                    titleToolTips = toolTips,
                    onClose = { log = "Second frame close clicked" },
                ) {
                    JLabel("Same tooltip setting", Modifier.padding(8.dp))
                }
            }
            HintText("Disabling the UI default clears the tooltip text installed on every title-bar button.")
        }
        OutputBox(log)
    }
}

// ---------------------------------------------------------------------------
// 37. InternalFrameTitleIcon
// ---------------------------------------------------------------------------

@Composable
fun InternalFrameTitleIconTip() {
    var showIcons by remember { mutableStateOf(true) }
    val colors = listOf(Color.Red, Color.Green, Color.Blue)
    ScrollableExample {
        DemoSection("Frame icon in the title bar") {
            JCheckBox("show frame icons", showIcons, { showIcons = it })
            JDesktopPane(Modifier.fillMaxWidth().height(250.dp)) {
                colors.forEachIndexed { index, color ->
                    G11Window(
                        title = "Document #${index + 1}",
                        modifier = Modifier
                            .offset((8 + index * 18).dp, (8 + index * 32).dp)
                            .width(240.dp)
                            .height(95.dp),
                        iconColor = if (showIcons) color else null,
                        closable = false,
                    ) {
                        JLabel("Icon color ${color.toHexRgb()}", Modifier.padding(8.dp))
                    }
                }
            }
            HintText("setFrameIcon(Icon) paints a 16x16 icon before the title text; each frame can use a different icon.")
        }
        OutputBox("Frame icons: ${if (showIcons) "visible" else "hidden"}")
    }
}

// ---------------------------------------------------------------------------
// 38. InternalFrameTitlePaneHeight
// ---------------------------------------------------------------------------

@Composable
fun InternalFrameTitlePaneHeightTip() {
    var paneHeight by remember { mutableIntStateOf(24) }
    ScrollableExample {
        DemoSection("InternalFrame.titlePaneHeight") {
            LabeledRow("titlePaneHeight") {
                JSpinner(paneHeight, { paneHeight = it }, modifier = Modifier.width(120.dp), min = 16, max = 40)
                JSlider(paneHeight, { paneHeight = it }, modifier = Modifier.width(160.dp), min = 16, max = 40)
            }
            JDesktopPane(Modifier.fillMaxWidth().height(240.dp)) {
                G11Window(
                    title = "JInternalFrame",
                    modifier = Modifier.offset(8.dp, 8.dp).width(250.dp).height(100.dp),
                    titlePaneHeight = paneHeight.dp,
                    closable = false,
                ) {
                    JLabel("Title pane height = ${paneHeight}dp", Modifier.padding(8.dp))
                }
                G11Window(
                    title = "Second frame",
                    modifier = Modifier.offset(40.dp, 125.dp).width(230.dp).height(90.dp),
                    titlePaneHeight = paneHeight.dp,
                    closable = false,
                ) {
                    JLabel("Same UI default", Modifier.padding(8.dp))
                }
            }
            HintText("UIManager.put(\"InternalFrame.titlePaneHeight\", n) changes the title bar geometry of every frame.")
        }
        OutputBox("titlePaneHeight = $paneHeight")
    }
}

// ---------------------------------------------------------------------------
// 39. InvertedProgressBar
// ---------------------------------------------------------------------------

@Composable
fun InvertedProgressBarTip() {
    var value by remember { mutableIntStateOf(60) }
    var flipped by remember { mutableStateOf(false) }
    val fraction = value / 100f
    ScrollableExample {
        DemoSection("Component orientation and vertical flip") {
            JCheckBox("Right-to-left / inverted", flipped, { flipped = it })
            LabeledRow("progress") {
                JProgressBar(value, Modifier.fillMaxWidth(), stringPainted = false)
            }
            LabeledRow("stringPainted") {
                JProgressBar(value, Modifier.fillMaxWidth(), stringPainted = true)
            }
            LabeledRow("custom horizontal") {
                G11FlippedBar(fraction, fromRight = flipped, modifier = Modifier.fillMaxWidth().height(16.dp))
            }
            LabeledRow("custom vertical") {
                Row(Modifier.height(90.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    JProgressBar(
                        value,
                        Modifier.height(90.dp).width(22.dp),
                        orientation = SwingOrientation.Vertical,
                    )
                    G11FlippedVerticalBar(fraction, Modifier.height(90.dp).width(22.dp))
                }
            }
            JSlider(value, { value = it }, modifier = Modifier.fillMaxWidth(), min = 0, max = 100, paintLabels = true)
            HintText("RIGHT_TO_LEFT reverses the horizontal painting; a vertical bar can be flipped with a scale(1,-1) transform.")
        }
        OutputBox("value=$value, orientation=${if (flipped) "RIGHT_TO_LEFT" else "LEFT_TO_RIGHT"}")
    }
}

// ---------------------------------------------------------------------------
// 40. InvokesStopCellEditing
// ---------------------------------------------------------------------------

@Composable
fun InvokesStopCellEditingTip() {
    var labels by remember { mutableStateOf(listOf("child 1", "child 2", "child 3")) }
    var selectedIndex by remember { mutableIntStateOf(0) }
    var editingIndex by remember { mutableStateOf<Int?>(null) }
    var draft by remember { mutableStateOf("") }
    var stopOnClick by remember { mutableStateOf(true) }
    var log by remember { mutableStateOf("Start editing a node, then click elsewhere.") }
    val root = remember(labels) { JTreeNode("root", labels.map { JTreeNode(it) }) }
    var expanded by remember { mutableStateOf(true) }
    fun finishEditing(commit: Boolean, reason: String) {
        val target = editingIndex ?: return
        if (commit && draft.isNotBlank()) {
            labels = labels.toMutableList().apply { set(target, draft) }
            log = "stopCellEditing ($reason): renamed to '$draft'"
        } else {
            log = "cancelCellEditing ($reason): kept '${labels[target]}'"
        }
        editingIndex = null
    }
    ScrollableExample {
        DemoSection("Editable tree and invokesStopCellEditing") {
            JCheckBox("InvokesStopCellEditing", stopOnClick, {
                stopOnClick = it
                log = "tree.setInvokesStopCellEditing($it)"
            })
            JScrollPane(Modifier.fillMaxWidth().height(130.dp)) {
                JTree(
                    root = root,
                    selected = root.children.getOrNull(selectedIndex) ?: root,
                    expandedNodes = if (expanded) setOf(root) else emptySet(),
                    onExpandedChange = { expanded = root in it },
                    onSelectionChange = { node ->
                        val index = root.children.indexOf(node)
                        finishEditing(stopOnClick, "selection changed")
                        selectedIndex = index
                    },
                )
            }
            if (editingIndex != null) {
                JTextField(draft, { draft = it }, modifier = Modifier.fillMaxWidth())
            }
            DemoRow {
                JButton("Start editing", {
                    editingIndex = selectedIndex
                    draft = labels[selectedIndex]
                    log = "startCellEditing: $draft"
                }, enabled = selectedIndex in labels.indices)
                JButton("Commit", {
                    if (editingIndex == null) {
                        log = "No active cell editor"
                    } else {
                        finishEditing(true, "commit button")
                    }
                })
                JButton("Click elsewhere", {
                    if (editingIndex == null) {
                        log = "No active cell editor"
                    } else {
                        finishEditing(stopOnClick, "focus lost")
                    }
                })
            }
            HintText("With invokesStopCellEditing a lost focus stops and commits the editor; otherwise the edit is cancelled.")
        }
        OutputBox(log)
    }
}
