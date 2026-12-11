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
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.waitForUpOrCancellation
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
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
import androidx.compose.foundation.layout.widthIn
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
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import cn.enaium.swing.SwingBorder
import cn.enaium.swing.SwingScrollBarPolicy
import cn.enaium.swing.SwingSelectionMode
import cn.enaium.swing.components.JButton
import cn.enaium.swing.components.JCheckBox
import cn.enaium.swing.components.JComboBox
import cn.enaium.swing.components.JDialog
import cn.enaium.swing.components.JLabel
import cn.enaium.swing.components.JList
import cn.enaium.swing.components.JMenuItemModel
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
import cn.enaium.swing.components.JTextArea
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
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.round
import kotlin.math.sin
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withTimeoutOrNull

// ---------------------------------------------------------------------------
// Shared helpers for this batch. They are private so the gallery still sees
// exactly one public entry point per upstream example.
// ---------------------------------------------------------------------------

private const val B64_ALPHABET =
    "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789+/"

private fun encodeBase64(text: String): String {
    val bytes = text.encodeToByteArray()
    val out = StringBuilder()
    var i = 0
    while (i < bytes.size) {
        val b0 = bytes[i].toInt() and 0xFF
        val b1 = if (i + 1 < bytes.size) bytes[i + 1].toInt() and 0xFF else -1
        val b2 = if (i + 2 < bytes.size) bytes[i + 2].toInt() and 0xFF else -1
        out.append(B64_ALPHABET[b0 shr 2])
        out.append(B64_ALPHABET[((b0 and 0x03) shl 4) or (if (b1 >= 0) b1 shr 4 else 0)])
        if (b1 >= 0) {
            out.append(B64_ALPHABET[((b1 and 0x0F) shl 2) or (if (b2 >= 0) b2 shr 6 else 0)])
        } else {
            out.append('=')
        }
        if (b2 >= 0) out.append(B64_ALPHABET[b2 and 0x3F]) else out.append('=')
        i += 3
    }
    return out.toString()
}

private fun decodeBase64(text: String): ByteArray {
    val clean = text.filter { !it.isWhitespace() }
    val out = ArrayList<Byte>()
    var i = 0
    while (i + 1 < clean.length) {
        val c0 = B64_ALPHABET.indexOf(clean[i])
        val c1 = B64_ALPHABET.indexOf(clean[i + 1])
        val c2 = if (i + 2 < clean.length) B64_ALPHABET.indexOf(clean[i + 2]) else -1
        val c3 = if (i + 3 < clean.length) B64_ALPHABET.indexOf(clean[i + 3]) else -1
        if (c0 < 0 || c1 < 0) break
        out.add((((c0 shl 2) or (c1 shr 4)) and 0xFF).toByte())
        if (c2 >= 0) out.add((((c1 shl 4) or (c2 shr 2)) and 0xFF).toByte())
        if (c3 >= 0) out.add((((c2 shl 6) or c3) and 0xFF).toByte())
        i += 4
    }
    return out.toByteArray()
}

private fun fixed(value: Double, decimals: Int): String {
    var scale = 1L
    repeat(decimals) { scale *= 10L }
    val scaled = round(value * scale).toLong()
    val sign = if (scaled < 0) "-" else ""
    val magnitude = abs(scaled)
    val whole = magnitude / scale
    val fraction = magnitude % scale
    return sign + whole.toString() + "." + fraction.toString().padStart(decimals, '0')
}

private fun formatScaled(value: Long, decimals: Int): String {
    var scale = 1L
    repeat(decimals) { scale *= 10L }
    val sign = if (value < 0) "-" else ""
    val magnitude = abs(value)
    return sign + (magnitude / scale).toString() + "." +
        (magnitude % scale).toString().padStart(decimals, '0')
}

private fun bitString(bits: List<Boolean>): String =
    bits.joinToString("") { if (it) "1" else "0" }

private fun daysInMonth(year: Int, month: Int): Int = when (month) {
    1, 3, 5, 7, 8, 10, 12 -> 31
    4, 6, 9, 11 -> 30
    else -> if ((year % 4 == 0 && year % 100 != 0) || year % 400 == 0) 29 else 28
}

/** Sunday-based weekday of the first day, using Zeller's congruence. */
private fun firstWeekday(year: Int, month: Int): Int {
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

private fun numberedNode(node: JTreeNode, path: List<Int>): JTreeNode {
    val label = "§" + path.joinToString(".") + " " + node.label
    return JTreeNode(label, node.children.mapIndexed { index, child ->
        numberedNode(child, path + (index + 1))
    })
}

/** A generated, animated status badge used instead of bundled image assets. */
@Composable
private fun AnimatedBadge(
    phase: Float,
    color: Color,
    modifier: Modifier = Modifier,
    size: Dp = 20.dp,
    spinning: Boolean = true,
) {
    Canvas(modifier.size(size)) {
        val stroke = 2.dp.toPx()
        val radius = this.size.minDimension / 2f - stroke / 2f
        drawCircle(color.copy(alpha = 0.22f), radius + stroke, center)
        drawCircle(color.copy(alpha = 0.55f), radius, center, style = Stroke(stroke / 2f))
        if (spinning) {
            drawArc(
                color = color,
                startAngle = phase * 360f,
                sweepAngle = 110f,
                useCenter = false,
                topLeft = Offset(center.x - radius, center.y - radius),
                size = Size(radius * 2f, radius * 2f),
                style = Stroke(stroke, cap = StrokeCap.Round),
            )
        } else {
            drawCircle(color, radius * 0.45f, center)
        }
    }
}

@Composable
private fun CaretPreview(text: String, blink: Boolean, blinkPhase: Float) {
    val look = LocalSwingLookAndFeel.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(26.dp)
            .background(look.colors.fieldBackground),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        JLabel(text)
        Spacer(Modifier.width(2.dp))
        Box(
            Modifier
                .width(1.dp)
                .height(15.dp)
                .background(
                    look.colors.foreground.copy(
                        alpha = if (blink && blinkPhase < 0.5f) 1f else if (blink) 0.05f else 1f,
                    ),
                ),
        )
    }
}

@Composable
private fun AvatarBadge(
    name: String,
    color: Color,
    order: Float,
    offsetX: Dp,
    onClick: () -> Unit,
) {
    Box(
        modifier = Modifier
            .offset(x = offsetX)
            .zIndex(order)
            .size(48.dp)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        Canvas(Modifier.fillMaxSize()) {
            drawCircle(color)
            drawCircle(Color.White.copy(alpha = 0.65f), size.minDimension / 2f, style = Stroke(1.5.dp.toPx()))
        }
        JLabel(
            text = name.take(1).uppercase(),
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalAlignment = Alignment.CenterVertically,
            color = Color.White,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            toolTipText = "User $name",
        )
    }
}

@Composable
private fun RepeatButton(label: String, onRepeat: () -> Unit) {
    val look = LocalSwingLookAndFeel.current
    val latest by rememberUpdatedState(onRepeat)
    JPanel(
        modifier = Modifier.width(54.dp).height(42.dp),
        background = look.colors.buttonBackground,
        border = SwingBorder.Bevel(true),
    ) {
        Box(
            Modifier
                .fillMaxSize()
                .pointerInput(Unit) {
                    awaitEachGesture {
                        awaitFirstDown(requireUnconsumed = false).consume()
                        latest()
                        val releasedEarly = withTimeoutOrNull(300L) { waitForUpOrCancellation() }
                        if (releasedEarly == null) {
                            while (true) {
                                latest()
                                val released = withTimeoutOrNull(60L) { waitForUpOrCancellation() }
                                if (released != null) break
                            }
                        }
                    }
                },
            contentAlignment = Alignment.Center,
        ) {
            JLabel(label, fontSize = 16.sp)
        }
    }
}

@Composable
private fun TooltipListRow(text: String, balloon: Boolean) {
    val look = LocalSwingLookAndFeel.current
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    Box(
        Modifier
            .fillMaxWidth()
            .height(46.dp)
            .hoverable(interaction),
    ) {
        JPanel(
            modifier = Modifier.fillMaxSize().padding(top = 22.dp),
            background = look.colors.fieldBackground,
            border = SwingBorder.Line(look.colors.fieldBorder),
        ) {
            JLabel(text, Modifier.padding(horizontal = 6.dp), maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        if (hovered) {
            JToolTip(
                text = text,
                modifier = Modifier
                    .align(if (balloon) Alignment.TopCenter else Alignment.BottomStart)
                    .widthIn(max = 260.dp),
            )
        }
    }
}

@Composable
private fun TableCellText(text: String, modifier: Modifier = Modifier, wrap: Boolean) {
    val look = LocalSwingLookAndFeel.current
    BasicText(
        text = text,
        modifier = modifier.padding(horizontal = 4.dp, vertical = 3.dp),
        style = TextStyle(
            color = look.colors.fieldForeground,
            fontSize = look.metrics.fontSize,
            fontFamily = look.metrics.fontFamily,
        ),
        softWrap = wrap,
        maxLines = if (wrap) 4 else 1,
        overflow = TextOverflow.Ellipsis,
    )
}

// ---------------------------------------------------------------------------
// 1. AboveCellTreeToolTips
// ---------------------------------------------------------------------------

@Composable
fun AboveCellTreeToolTipsTip() {
    var selected by remember { mutableStateOf<JTreeNode?>(null) }
    val root = remember {
        JTreeNode(
            "Root",
            listOf(
                JTreeNode("Set 00000004", listOf(JTreeNode("222222111111111111111122222"), JTreeNode("1111111111"))),
                JTreeNode("Set 00000001", listOf(JTreeNode("33333333333333333333333333333"), JTreeNode("222222"))),
                JTreeNode("Set 00000002", listOf(JTreeNode("4444444444444"))),
            ),
        )
    }
    ScrollableExample {
        DemoSection("Tooltips for tree cells") {
            JTree(
                root = root,
                modifier = Modifier.fillMaxWidth().height(170.dp),
                selected = selected,
                onSelectionChange = { selected = it },
                toolTipText = "Hover a row: the cell text is the tooltip",
            )
            HintText("The selected node text is also drawn as a tooltip above the tree.")
        }
        DemoSection("Draw directly above the cell") {
            Box(Modifier.fillMaxWidth().height(170.dp)) {
                JTree(
                    root = root,
                    selected = selected,
                    onSelectionChange = { selected = it },
                    toolTipText = null,
                )
                selected?.let { node ->
                    JToolTip(node.label, Modifier.align(Alignment.TopCenter))
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 2. AccordionPanel
// ---------------------------------------------------------------------------

@Composable
fun AccordionPanelTip() {
    var openSections by remember { mutableStateOf(setOf("System Tasks")) }
    fun toggle(name: String) {
        openSections = if (name in openSections) openSections - name else openSections + name
    }
    ScrollableExample {
        DemoSection("Accordion side menu") {
            AccordionSection(
                title = "System Tasks",
                open = "System Tasks" in openSections,
                onToggle = { toggle("System Tasks") },
            ) {
                var first by remember { mutableStateOf(true) }
                var second by remember { mutableStateOf(false) }
                JCheckBox("1111", first, onCheckedChange = { first = it })
                JCheckBox("222222", second, onCheckedChange = { second = it })
            }
            AccordionSection(
                title = "Other Places",
                open = "Other Places" in openSections,
                onToggle = { toggle("Other Places") },
            ) {
                listOf("Desktop", "My Network Places", "My Documents", "Shared Documents").forEach {
                    JLabel(it)
                }
            }
            AccordionSection(
                title = "Details",
                open = "Details" in openSections,
                onToggle = { toggle("Details") },
            ) {
                var selected by remember { mutableIntStateOf(0) }
                listOf("aaa", "bbb", "ccc", "ddd").forEachIndexed { index, label ->
                    JRadioButton(label, selected == index, onSelectedChange = { selected = index })
                }
            }
            HintText("Each header expands or collapses its content; multiple sections may stay open.")
        }
    }
}

@Composable
private fun AccordionSection(
    title: String,
    open: Boolean,
    onToggle: () -> Unit,
    content: @Composable () -> Unit,
) {
    val look = LocalSwingLookAndFeel.current
    Column(Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(look.colors.tabBackground)
                .clickable(onClick = onToggle)
                .padding(horizontal = 6.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            JLabel(if (open) "▼" else "▶", Modifier.width(18.dp))
            JLabel(title)
        }
        if (open) {
            Column(
                Modifier
                    .fillMaxWidth()
                    .background(look.colors.panelBackground)
                    .padding(horizontal = 14.dp, vertical = 4.dp),
            ) {
                content()
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 3. ActionEventModifiers
// ---------------------------------------------------------------------------

@Composable
fun ActionEventModifiersTip() {
    var shiftDown by remember { mutableStateOf(false) }
    var mouseMask by remember { mutableStateOf(false) }
    var log by remember { mutableStateOf("Click the button to inspect the simulated ActionEvent.") }
    ScrollableExample {
        DemoSection("ActionEvent#getModifiers()") {
            DemoRow {
                JCheckBox("Shift down", shiftDown, onCheckedChange = { shiftDown = it })
                JCheckBox("Mouse event mask", mouseMask, onCheckedChange = { mouseMask = it })
            }
            JButton("TEST: ActionEvent#getModifiers()", {
                val modifier = if (shiftDown) "SHIFT_MASK" else "no modifiers"
                val mouse = if (mouseMask) " + MOUSE_EVENT_MASK" else ""
                log = "JButton: $modifier$mouse"
            })
            JTextField(log, {}, editable = false, modifier = Modifier.fillMaxWidth())
            HintText("ActionEvent exposes modifier masks; read the current toggle state as its modifier snapshot.")
        }
    }
}

// ---------------------------------------------------------------------------
// 4. ActionMap
// ---------------------------------------------------------------------------

@Composable
fun ActionMapTip() {
    var email by remember { mutableStateOf("user@example.com") }
    var confirm by remember { mutableStateOf("user@example.com") }
    var clipboard by remember { mutableStateOf("") }
    var actionsBeep by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("Type in either field, then use the action buttons.") }
    fun beep() {
        status = "beep: this action is disabled in the ActionMap"
    }
    ScrollableExample {
        DemoSection("E-mail Address") {
            JTextField(email, { email = it }, modifier = Modifier.fillMaxWidth())
            JLabel("Please enter your email address twice for confirmation:")
            JTextField(confirm, { confirm = it }, modifier = Modifier.fillMaxWidth())
            DemoRow {
                JCheckBox("cut/copy/paste -> beep", actionsBeep, onCheckedChange = { actionsBeep = it })
                JButton("cut", {
                    if (actionsBeep) {
                        beep()
                    } else {
                        clipboard = email
                        email = ""
                        status = "cut: ${clipboard.length} characters"
                    }
                })
                JButton("copy", {
                    if (actionsBeep) {
                        beep()
                    } else {
                        clipboard = email
                        status = "copy: ${clipboard.length} characters"
                    }
                })
                JButton("paste", {
                    if (actionsBeep) {
                        beep()
                    } else {
                        confirm += clipboard
                        status = "paste: inserted the clipboard"
                    }
                })
            }
            HintText("The first field remaps all three edits to BeepAction; the second only disables paste.")
        }
        OutputBox(status)
    }
}

// ---------------------------------------------------------------------------
// 5. ActiveWindowSelectionHighlight
// ---------------------------------------------------------------------------

@Composable
fun ActiveWindowSelectionHighlightTip() {
    val look = LocalSwingLookAndFeel.current
    var windowActive by remember { mutableStateOf(true) }
    val activeSelection = TextSelectionColors(
        handleColor = look.colors.selectionBackground,
        backgroundColor = look.colors.selectionBackground,
    )
    val inactiveSelection = TextSelectionColors(
        handleColor = look.colors.inactiveSelectionBackground,
        backgroundColor = look.colors.inactiveSelectionBackground,
    )
    ScrollableExample {
        DemoSection("Selection highlight follows window focus") {
            JCheckBox("Window is active", windowActive, onCheckedChange = { windowActive = it })
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                JPanel(
                    modifier = Modifier.weight(1f),
                    background = look.colors.fieldBackground,
                    border = SwingBorder.Line(look.colors.fieldBorder),
                ) {
                    CompositionLocalProvider(
                        LocalTextSelectionColors provides if (windowActive) activeSelection else inactiveSelection,
                    ) {
                        var customText by remember { mutableStateOf("FocusOwnerCaret: true - select this text") }
                        BasicTextField(
                            value = customText,
                            onValueChange = { customText = it },
                            modifier = Modifier.fillMaxWidth().padding(4.dp),
                            textStyle = TextStyle(
                                color = look.colors.fieldForeground,
                                fontSize = look.metrics.fontSize,
                                fontFamily = look.metrics.fontFamily,
                            ),
                            singleLine = true,
                            cursorBrush = SolidColor(look.colors.foreground),
                        )
                    }
                }
                JPanel(
                    modifier = Modifier.weight(1f),
                    background = look.colors.fieldBackground,
                    border = SwingBorder.Line(look.colors.fieldBorder),
                ) {
                    var defaultText by remember { mutableStateOf("Default caret - select this text") }
                    BasicTextField(
                        value = defaultText,
                        onValueChange = { defaultText = it },
                        modifier = Modifier.fillMaxWidth().padding(4.dp),
                        textStyle = TextStyle(
                            color = look.colors.fieldForeground,
                            fontSize = look.metrics.fontSize,
                            fontFamily = look.metrics.fontFamily,
                        ),
                        singleLine = true,
                        cursorBrush = SolidColor(look.colors.foreground),
                    )
                }
            }
            HintText("Select text in both fields, then toggle the window state to compare the highlight colour.")
        }
    }
}

// ---------------------------------------------------------------------------
// 6. AdjustPopupLocation
// ---------------------------------------------------------------------------

@Composable
fun AdjustPopupLocationTip() {
    var adjust by remember { mutableStateOf(true) }
    var open by remember { mutableStateOf(false) }
    var click by remember { mutableStateOf(Offset(210f, 105f)) }
    var lastPlacement by remember { mutableStateOf("(right, below)") }
    ScrollableExample {
        DemoSection("Adjust JPopupMenu location") {
            JCheckBox("Adjust JPopupMenu location", adjust, onCheckedChange = { adjust = it })
            BoxWithConstraints(Modifier.fillMaxWidth().height(150.dp)) {
                val widthDp = maxWidth.value
                val heightDp = maxHeight.value
                val popupWidth = 156f
                val popupHeight = 76f
                val x = if (adjust && click.x + popupWidth > widthDp) click.x - popupWidth else click.x
                val y = if (adjust && click.y + popupHeight > heightDp) click.y - popupHeight else click.y
                JPanel(
                    modifier = Modifier.fillMaxSize(),
                    background = cn.enaium.swing.theme.LocalSwingLookAndFeel.current.colors.fieldBackground,
                    border = SwingBorder.Matte(Color(0xFFCC3333), 6.dp),
                ) {
                    Box(
                        Modifier
                            .fillMaxSize()
                            .pointerInput(Unit) {
                                detectTapGestures { position ->
                                    click = position
                                    open = true
                                    lastPlacement = "clicked at (${position.x.toInt()}, ${position.y.toInt()})"
                                }
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        JLabel("JLabel: 1234567890 - click this surface")
                    }
                }
                JPopupMenu(
                    entries = listOf(
                        JMenuItemModel.Action("JMenuItem: 11111", { open = false }),
                        JMenuItemModel.Action("JMenuItem: 222", { open = false }),
                        JMenuItemModel.Action("JMenuItem: 3", { open = false }),
                    ),
                    visible = open,
                    onDismissRequest = { open = false },
                    offset = IntOffset(
                        (if (adjust) x.coerceAtLeast(0f) else click.x).toInt(),
                        (if (adjust) y.coerceAtLeast(0f) else click.y).toInt(),
                    ),
                    minWidth = 150.dp,
                )
            }
            HintText("When enabled, a popup near the right or bottom edge flips to stay inside the label.")
        }
        OutputBox(lastPlacement)
    }
}

// ---------------------------------------------------------------------------
// 7. AdjustRowHeightFillsViewport
// ---------------------------------------------------------------------------

@Composable
fun AdjustRowHeightFillsViewportTip() {
    var rows by remember {
        mutableStateOf<List<List<String>>>(
            listOf(
                listOf("aaa", "12", "true"),
                listOf("bbb", "5", "false"),
                listOf("CCC", "92", "true"),
                listOf("DDD", "0", "false"),
            ),
        )
    }
    var fillViewport by remember { mutableStateOf(true) }
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("Distribute spare height across rows") {
            DemoRow {
                JCheckBox("getScrollableTracksViewportHeight", fillViewport, onCheckedChange = { fillViewport = it })
                JButton("add", {
                    if (rows.size < 9) rows = rows + listOf(listOf("row ${rows.size + 1}", "${rows.size * 7}", "true"))
                })
                JButton("reset", { rows = rows.take(4) })
            }
            Column(
                Modifier
                    .fillMaxWidth()
                    .height(190.dp)
                    .background(look.colors.fieldBackground),
            ) {
                Row(Modifier.fillMaxWidth().height(22.dp).background(look.colors.tableHeaderBackground)) {
                    listOf("String", "Integer", "Boolean").forEach { title ->
                        JLabel(
                            title,
                            Modifier.weight(1f).padding(horizontal = 4.dp),
                            color = look.colors.tableHeaderForeground,
                        )
                    }
                }
                rows.forEachIndexed { index, cells ->
                    val rowModifier = if (fillViewport) {
                        Modifier.weight(1f)
                    } else {
                        Modifier.height(24.dp)
                    }
                    Row(
                        rowModifier
                            .fillMaxWidth()
                            .background(
                                if (index % 2 == 0) look.colors.fieldBackground else look.colors.alternateRowBackground,
                            )
                            .drawBehind {
                                drawLine(
                                    look.colors.tableGrid,
                                    Offset(0f, size.height),
                                    Offset(size.width, size.height),
                                    1f,
                                )
                            },
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        cells.forEach { cell ->
                            JLabel(cell, Modifier.weight(1f).padding(horizontal = 4.dp), maxLines = 1)
                        }
                    }
                }
                if (!fillViewport) Spacer(Modifier.weight(1f))
            }
            HintText("When filling, each row receives an equal share of the viewport and the remainder goes to the first rows.")
        }
    }
}

// ---------------------------------------------------------------------------
// 8. AffineTransformOp
// ---------------------------------------------------------------------------

@Composable
fun AffineTransformOpTip() {
    val look = LocalSwingLookAndFeel.current
    var mode by remember { mutableIntStateOf(0) }
    ScrollableExample {
        DemoSection("Flip a generated image") {
            DemoRow {
                listOf("NONE", "VERTICAL", "HORIZONTAL").forEachIndexed { index, label ->
                    JRadioButton(label, mode == index, onSelectedChange = { mode = index })
                }
            }
            Box(Modifier.fillMaxWidth().height(180.dp), contentAlignment = Alignment.Center) {
                Canvas(
                    Modifier
                        .size(210.dp, 140.dp)
                        .graphicsLayer {
                            scaleX = if (mode == 2) -1f else 1f
                            scaleY = if (mode == 1) -1f else 1f
                        },
                ) {
                    drawRect(look.colors.fieldBackground)
                    drawRect(look.colors.accent.copy(alpha = 0.25f), size = Size(size.width * 0.55f, size.height * 0.5f))
                    drawCircle(look.colors.selectionBackground, size.minDimension * 0.22f, Offset(size.width * 0.68f, size.height * 0.35f))
                    drawLine(
                        look.colors.selectionForeground,
                        Offset(size.width * 0.12f, size.height * 0.75f),
                        Offset(size.width * 0.82f, size.height * 0.7f),
                        3.dp.toPx(),
                        StrokeCap.Round,
                    )
                    drawCircle(look.colors.accent, size.minDimension * 0.07f, Offset(size.width * 0.78f, size.height * 0.72f))
                }
            }
            HintText("Negative x/y scale factors mirror the generated artwork like AffineTransformOp.filter().")
        }
    }
}

// ---------------------------------------------------------------------------
// 9. AfterCheckIconGap
// ---------------------------------------------------------------------------

@Composable
fun AfterCheckIconGapTip() {
    val look = LocalSwingLookAndFeel.current
    var gap by remember { mutableIntStateOf(12) }
    var offset by remember { mutableIntStateOf(6) }
    var checks by remember { mutableStateOf(listOf(true, false)) }
    var radio by remember { mutableIntStateOf(0) }
    ScrollableExample {
        DemoSection("CheckBoxMenuItem.afterCheckIconGap") {
            DemoRow {
                JLabel("checkIconOffset", Modifier.width(112.dp))
                JSpinner(offset, { offset = it }, min = 0, max = 30, modifier = Modifier.width(90.dp))
            }
            DemoRow {
                JLabel("afterCheckIconGap", Modifier.width(112.dp))
                JSlider(gap, { gap = it }, min = 0, max = 30, modifier = Modifier.weight(1f))
            }
            JPanel(
                modifier = Modifier.fillMaxWidth(),
                background = look.colors.menuBackground,
                border = SwingBorder.Line(look.colors.popupBorder),
            ) {
                Column(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    checks.forEachIndexed { index, checked ->
                        MenuPreviewRow(
                            glyph = if (checked) "✓" else "",
                            offset = offset,
                            gap = gap,
                            text = "JCheckBoxMenuItem ${index + 1}",
                            onClick = {
                                checks = checks.mapIndexed { i, value -> if (i == index) !value else value }
                            },
                        )
                    }
                    listOf("JRadioButtonMenuItem 1", "JRadioButtonMenuItem 2").forEachIndexed { index, label ->
                        MenuPreviewRow(
                            glyph = if (radio == index) "●" else "○",
                            offset = offset,
                            gap = gap,
                            text = label,
                            onClick = { radio = index },
                        )
                    }
                }
            }
            HintText("The menu row reserves checkIconOffset, then afterCheckIconGap, before the text.")
        }
    }
}

@Composable
private fun MenuPreviewRow(
    glyph: String,
    offset: Int,
    gap: Int,
    text: String,
    onClick: () -> Unit,
) {
    val look = LocalSwingLookAndFeel.current
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(if (hovered) look.colors.menuSelectionBackground else Color.Transparent)
            .hoverable(interaction)
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        JLabel(glyph, Modifier.width(offset.dp), color = look.colors.menuForeground)
        Spacer(Modifier.width(gap.dp))
        JLabel(text, color = look.colors.menuForeground)
    }
}

// ---------------------------------------------------------------------------
// 10. AlignDecimalCellRenderer
// ---------------------------------------------------------------------------

@Composable
fun AlignDecimalCellRendererTip() {
    var decimalAligned by remember { mutableStateOf(true) }
    val values = listOf("aaa" to 1.4142, "bbb" to 98.765, "CCC" to 1.73, "DDD" to 0.0)
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("Align on the decimal point") {
            JCheckBox("ALIGN_DECIMAL", decimalAligned, onCheckedChange = { decimalAligned = it })
            Column(
                Modifier
                    .fillMaxWidth()
                    .background(look.colors.fieldBackground),
            ) {
                Row(Modifier.fillMaxWidth().height(22.dp).background(look.colors.tableHeaderBackground)) {
                    JLabel("String", Modifier.width(90.dp).padding(horizontal = 4.dp))
                    JLabel("Double", Modifier.weight(1f).padding(horizontal = 4.dp))
                }
                values.forEachIndexed { index, (name, value) ->
                    val text = fixed(value, 4)
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .height(26.dp)
                            .background(
                                if (index % 2 == 0) look.colors.fieldBackground else look.colors.alternateRowBackground,
                            ),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        JLabel(name, Modifier.width(90.dp).padding(horizontal = 4.dp))
                        if (decimalAligned) {
                            val whole = text.substringBefore('.')
                            val fraction = text.substringAfter('.')
                            Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                                Row {
                                    JLabel(whole, Modifier.width(46.dp), textAlign = TextAlign.End)
                                    JLabel(".", Modifier.width(8.dp))
                                    JLabel(fraction)
                                }
                            }
                        } else {
                            JLabel(
                                text,
                                Modifier.weight(1f).padding(horizontal = 4.dp),
                                textAlign = TextAlign.End,
                            )
                        }
                    }
                }
            }
            HintText("The tab-stop renderer is replaced with two fixed-width fragments so the decimal points line up.")
        }
    }
}

// ---------------------------------------------------------------------------
// 11. AllowsAbsolutePositioning
// ---------------------------------------------------------------------------

@Composable
fun AllowsAbsolutePositioningTip() {
    val look = LocalSwingLookAndFeel.current
    val state = rememberScrollState()
    val scope = rememberCoroutineScope()
    val body = (1..60).joinToString("\n") { "line $it - click the track to jump absolutely" }
    ScrollableExample {
        DemoSection("ScrollBar.allowsAbsolutePositioning: true") {
            Row(Modifier.fillMaxWidth().height(170.dp)) {
                JScrollPane(
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    verticalScrollBarPolicy = SwingScrollBarPolicy.Never,
                    verticalScrollState = state,
                    border = SwingBorder.Line(look.colors.fieldBorder),
                ) {
                    JTextArea(body, {}, editable = false, lineWrap = false)
                }
                Box(Modifier.width(18.dp).fillMaxHeight().padding(start = 4.dp)) {
                    Canvas(
                        Modifier
                            .fillMaxSize()
                            .background(look.colors.scrollbarTrack)
                            .pointerInput(state.maxValue) {
                                detectTapGestures { position ->
                                    val fraction = (position.y / size.height).coerceIn(0f, 1f)
                                    scope.launch { state.scrollTo((fraction * state.maxValue).toInt()) }
                                }
                            }
                            .pointerInput(state.maxValue) {
                                detectDragGestures { change, drag ->
                                    change.consume()
                                    state.dispatchRawDelta(drag.y / size.height * state.maxValue.coerceAtLeast(1))
                                }
                            },
                    ) {
                        val fraction = if (state.maxValue == 0) 0f
                        else state.value.toFloat() / state.maxValue.toFloat()
                        val thumbHeight = (size.height * 0.22f).coerceAtLeast(18.dp.toPx())
                        val top = (size.height - thumbHeight) * fraction
                        drawRoundRect(
                            color = look.colors.scrollbarThumb,
                            topLeft = Offset(2.dp.toPx(), top),
                            size = Size(size.width - 4.dp.toPx(), thumbHeight),
                            cornerRadius = androidx.compose.ui.geometry.CornerRadius(3.dp.toPx()),
                        )
                    }
                }
            }
            HintText("Clicking or dragging the custom track maps the pointer directly to the scroll value.")
        }
    }
}

// ---------------------------------------------------------------------------
// 12. AlwaysOnTop
// ---------------------------------------------------------------------------

@Composable
fun AlwaysOnTopTip() {
    val look = LocalSwingLookAndFeel.current
    var alwaysOnTop by remember { mutableStateOf(true) }
    var status by remember { mutableStateOf("The floating window is painted over the main content.") }
    ScrollableExample {
        DemoSection("JFrame#setAlwaysOnTop(boolean)") {
            JCheckBox("Always On Top", alwaysOnTop, onCheckedChange = {
                alwaysOnTop = it
                status = if (it) "Floating window is pinned above the main content."
                else "Floating window moved behind the main content."
            })
            Box(Modifier.fillMaxWidth().height(190.dp).clip(RoundedCornerShape(2.dp))) {
                JPanel(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp)
                        .align(Alignment.BottomCenter),
                    background = look.colors.fieldBackground,
                    border = SwingBorder.Titled("Main window"),
                ) {
                    JLabel("Main application content", Modifier.padding(12.dp))
                }
                JPanel(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .offset(x = 18.dp, y = 10.dp)
                        .width(200.dp)
                        .height(92.dp)
                        .zIndex(if (alwaysOnTop) 2f else -1f),
                    background = look.colors.panelBackground,
                    border = SwingBorder.Titled("Floating window"),
                ) {
                    Column(Modifier.padding(8.dp)) {
                        JLabel("alwaysOnTop = $alwaysOnTop")
                        JLabel("This panel keeps its z-order.", maxLines = 2)
                    }
                }
            }
            HintText("The z-order change mirrors a top-level window being pinned above the frame.")
        }
        OutputBox(status)
    }
}

// ---------------------------------------------------------------------------
// 13. AlwaysShowThumb
// ---------------------------------------------------------------------------

@Composable
fun AlwaysShowThumbTip() {
    val look = LocalSwingLookAndFeel.current
    var always by remember { mutableStateOf(true) }
    var longContent by remember { mutableStateOf(false) }
    val state = rememberScrollState()
    val body = if (longContent) {
        (1..40).joinToString("\n") { "row $it: content taller than the viewport" }
    } else {
        "Only two short lines.\nThere is nothing to scroll here."
    }
    val scope = rememberCoroutineScope()
    ScrollableExample {
        DemoSection("ScrollBar.alwaysShowThumb") {
            DemoRow {
                JCheckBox("alwaysShowThumb", always, onCheckedChange = { always = it })
                JCheckBox("long content", longContent, onCheckedChange = {
                    longContent = it
                    scope.launch { state.scrollTo(0) }
                })
            }
            Row(Modifier.fillMaxWidth().height(170.dp)) {
                JScrollPane(
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    verticalScrollBarPolicy = SwingScrollBarPolicy.Never,
                    verticalScrollState = state,
                    border = SwingBorder.Line(look.colors.fieldBorder),
                ) {
                    JTextArea(body, {}, editable = false, lineWrap = true)
                }
                Canvas(
                    Modifier
                        .width(18.dp)
                        .fillMaxHeight()
                        .padding(start = 4.dp)
                        .background(look.colors.scrollbarTrack),
                ) {
                    val scrollable = state.maxValue > 0
                    if (always || scrollable) {
                        val viewportFraction = if (scrollable) {
                            (state.value.toFloat() / (state.maxValue + 1).toFloat()).coerceIn(0f, 1f)
                        } else {
                            0f
                        }
                        val thumbHeight = if (scrollable) {
                            (size.height * 0.3f).coerceAtLeast(18.dp.toPx())
                        } else {
                            size.height
                        }
                        val top = (size.height - thumbHeight) * viewportFraction
                        drawRoundRect(
                            color = if (scrollable) look.colors.scrollbarThumb else look.colors.scrollbarThumb.copy(alpha = 0.5f),
                            topLeft = Offset(2.dp.toPx(), top),
                            size = Size(size.width - 4.dp.toPx(), thumbHeight),
                            cornerRadius = androidx.compose.ui.geometry.CornerRadius(3.dp.toPx()),
                        )
                    }
                }
            }
            HintText("The thumb stays visible even when the view fits and nothing can be scrolled.")
        }
    }
}

// ---------------------------------------------------------------------------
// 14. AngleDial
// ---------------------------------------------------------------------------

@Composable
fun AngleDialTip() {
    var angle by remember { mutableIntStateOf(90) }
    var canvasSize by remember { mutableStateOf(IntSize.Zero) }
    val look = LocalSwingLookAndFeel.current
    fun angleAt(position: Offset): Int {
        if (canvasSize.width == 0 || canvasSize.height == 0) return angle
        val cx = canvasSize.width / 2f
        val cy = canvasSize.height / 2f
        val degrees = (atan2(position.x - cx, cy - position.y) * 180.0 / PI + 360.0) % 360.0
        return degrees.toInt().coerceIn(0, 359)
    }
    val textMeasurer = rememberTextMeasurer()
    ScrollableExample {
        DemoSection("Shared BoundedRangeModel") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                JSlider(angle, { angle = it }, modifier = Modifier.weight(1f), min = 0, max = 360, paintTicks = true, majorTickSpacing = 90, minorTickSpacing = 30, paintLabels = true)
                JSpinner(angle, { angle = it }, min = 0, max = 360, modifier = Modifier.width(70.dp))
            }
            Box(Modifier.fillMaxWidth().height(230.dp), contentAlignment = Alignment.Center) {
                Canvas(
                    Modifier
                        .fillMaxSize()
                        .onSizeChanged { canvasSize = it }
                        .pointerInput(Unit) {
                            detectTapGestures { angle = angleAt(it) }
                        }
                        .pointerInput(Unit) {
                            detectDragGestures { change, _ ->
                                change.consume()
                                angle = angleAt(change.position)
                            }
                        },
                ) {
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val radius = size.minDimension / 2f - 34.dp.toPx()
                    drawCircle(look.colors.fieldBackground, radius, center)
                    drawCircle(look.colors.border, radius, center, style = Stroke(1.dp.toPx()))
                    for (tick in 0 until 360 step 30) {
                        val major = tick % 90 == 0
                        val length = if (major) 10.dp.toPx() else 5.dp.toPx()
                        rotate(tick.toFloat(), center) {
                            drawLine(
                                if (major) look.colors.foreground else look.colors.disabledForeground,
                                Offset(center.x, center.y - radius),
                                Offset(center.x, center.y - radius + length),
                                if (major) 2f else 1f,
                            )
                        }
                    }
                    for (label in listOf(0, 90, 180, 270)) {
                        val radians = (label - 90) * PI / 180.0
                        val position = Offset(
                            center.x + (radius - 24.dp.toPx()) * cos(radians).toFloat(),
                            center.y + (radius - 24.dp.toPx()) * sin(radians).toFloat(),
                        )
                        val layout = textMeasurer.measure(label.toString(), TextStyle(color = look.colors.foreground, fontSize = 10.sp))
                        drawText(layout, topLeft = position - Offset(layout.size.width / 2f, layout.size.height / 2f))
                    }
                    val radians = (angle - 90) * PI / 180.0
                    val handle = Offset(
                        center.x + radius * cos(radians).toFloat(),
                        center.y + radius * sin(radians).toFloat(),
                    )
                    rotate(angle.toFloat(), center) {
                        drawLine(look.colors.accent, center, Offset(center.x, center.y - radius), 2.dp.toPx(), StrokeCap.Round)
                    }
                    drawCircle(look.colors.accent, 8.dp.toPx(), handle)
                    drawCircle(look.colors.fieldBackground, 3.dp.toPx(), handle)
                    drawCircle(look.colors.foreground, 2.dp.toPx(), center)
                }
            }
            HintText("Drag inside the dial, or use the slider and spinner: all three controls share one angle state.")
        }
    }
}

// ---------------------------------------------------------------------------
// 15. AnimatedGif
// ---------------------------------------------------------------------------

@Composable
fun AnimatedGifTip() {
    val look = LocalSwingLookAndFeel.current
    var running by remember { mutableStateOf(true) }
    val transition = rememberInfiniteTransition(label = "gif-demo")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1200, easing = LinearEasing), RepeatMode.Restart),
        label = "gif-phase",
    )
    val modes = listOf(
        "no_disposal_specified",
        "do_not_dispose",
        "restore_to_background_color",
        "restore_to_previous",
    )
    ScrollableExample {
        DemoSection("Animated GIF disposal modes") {
            JCheckBox("Animate", running, onCheckedChange = { running = it })
            modes.forEachIndexed { index, mode ->
                DemoRow {
                    Box(
                        Modifier
                            .size(34.dp)
                            .background(look.colors.fieldBackground)
                            .padding(3.dp),
                    ) {
                        AnimatedBadge(
                            phase = if (running) (phase + index * 0.18f) % 1f else index * 0.2f,
                            color = when (index) {
                                0 -> look.colors.accent
                                1 -> look.colors.success
                                2 -> look.colors.warning
                                else -> look.colors.selectionBackground
                            },
                            modifier = Modifier.fillMaxSize(),
                            size = 28.dp,
                        )
                    }
                    JLabel(mode)
                }
            }
            HintText("Generated frame animation stands in for the four disposal-mode GIFs.")
        }
    }
}

// ---------------------------------------------------------------------------
// 16. AnimatedIconInComboBox
// ---------------------------------------------------------------------------

@Composable
fun AnimatedIconInComboBoxTip() {
    val look = LocalSwingLookAndFeel.current
    var index by remember { mutableIntStateOf(1) }
    val items = listOf("favicon.png", "animated icon", "static icon")
    val transition = rememberInfiniteTransition(label = "combo-icon")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(900, easing = LinearEasing), RepeatMode.Restart),
        label = "combo-phase",
    )
    ScrollableExample {
        DemoSection("ImageIcon#setImageObserver(ImageObserver)") {
            DemoRow {
                AnimatedBadge(phase, look.colors.accent, Modifier, 20.dp)
                JComboBox(items, index, { index = it }, modifier = Modifier.width(190.dp))
            }
            JList(
                items = items,
                selectedIndices = setOf(index),
                onSelectionChange = { selected -> selected.firstOrNull()?.let { index = it } },
                modifier = Modifier.fillMaxWidth().height(100.dp),
                selectionMode = SwingSelectionMode.Single,
                cell = { row, item ->
                    DemoRow {
                        AnimatedBadge(
                            phase = if (row == index) phase else (phase + 0.4f) % 1f,
                            color = if (row == index) look.colors.accent else look.colors.disabledForeground,
                            size = 16.dp,
                        )
                        JLabel(item)
                    }
                },
            )
            HintText("The popup list repaints its icons from the same animation phase as the selected item.")
        }
    }
}

// ---------------------------------------------------------------------------
// 17. AnimatedIconInTableCell
// ---------------------------------------------------------------------------

@Composable
fun AnimatedIconInTableCellTip() {
    val look = LocalSwingLookAndFeel.current
    var selected by remember { mutableIntStateOf(0) }
    var animate by remember { mutableStateOf(true) }
    val transition = rememberInfiniteTransition(label = "table-icon")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1000, easing = LinearEasing), RepeatMode.Restart),
        label = "table-phase",
    )
    val rows = listOf(
        "Default ImageIcon" to "static",
        "ImageIcon#setImageObserver" to "animated",
        "restore_to_background_color" to "animated",
    )
    ScrollableExample {
        DemoSection("Animated icon inside table cells") {
            JCheckBox("Animate cells", animate, onCheckedChange = { animate = it })
            Column(
                Modifier
                    .fillMaxWidth()
                    .background(look.colors.fieldBackground),
            ) {
                Row(Modifier.fillMaxWidth().height(22.dp).background(look.colors.tableHeaderBackground)) {
                    JLabel("String", Modifier.weight(1f).padding(horizontal = 4.dp))
                    JLabel("ImageIcon", Modifier.width(130.dp).padding(horizontal = 4.dp))
                }
                rows.forEachIndexed { rowIndex, row ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .height(40.dp)
                            .background(
                                when {
                                    rowIndex == selected -> look.colors.selectionBackground
                                    rowIndex % 2 == 1 -> look.colors.alternateRowBackground
                                    else -> look.colors.fieldBackground
                                },
                            )
                            .clickable { selected = rowIndex },
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        val foreground = if (rowIndex == selected) look.colors.selectionForeground else look.colors.fieldForeground
                        JLabel(row.first, Modifier.weight(1f).padding(horizontal = 4.dp), color = foreground)
                        Row(Modifier.width(130.dp).padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                            AnimatedBadge(
                                phase = if (row.second == "animated" && animate) (phase + rowIndex * 0.3f) % 1f else 0.3f,
                                color = if (rowIndex == selected) look.colors.selectionForeground else look.colors.accent,
                                size = 20.dp,
                                spinning = row.second == "animated" && animate,
                            )
                            Spacer(Modifier.width(6.dp))
                            JLabel(if (row.second == "animated") "animated" else "static", color = foreground)
                        }
                    }
                }
            }
            HintText("Only the observer-backed cells repaint on each animation frame; the static icon does not.")
        }
    }
}

// ---------------------------------------------------------------------------
// 18. AnimatedToolTip
// ---------------------------------------------------------------------------

@Composable
fun AnimatedToolTipTip() {
    val look = LocalSwingLookAndFeel.current
    var running by remember { mutableStateOf(true) }
    var dots by remember { mutableIntStateOf(1) }
    val transition = rememberInfiniteTransition(label = "animated-tooltip")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(700, easing = LinearEasing), RepeatMode.Restart),
        label = "tooltip-phase",
    )
    LaunchedEffect(running) {
        while (running) {
            delay(400)
            dots = dots % 3 + 1
        }
    }
    ScrollableExample {
        DemoSection("javax.swing.Timer animated tooltip") {
            JCheckBox("Run animation", running, onCheckedChange = { running = it })
            DemoRow {
                JLabel("Timer Animated ToolTip")
                JToolTip("Test1" + ".".repeat(dots))
            }
            HintText("A timer changes the tooltip text, forcing the tooltip to repaint.")
        }
        DemoSection("Animated GIF tooltip") {
            DemoRow {
                AnimatedBadge(if (running) phase else 0.25f, look.colors.accent, size = 22.dp)
                JToolTip("Test2 - generated animated icon")
            }
            JToolTip("<html><b>Test3</b> - html tooltip content</html>")
            HintText("The same animation phase drives the tooltip icon and its HTML text.")
        }
    }
}

// ---------------------------------------------------------------------------
// 19. AnimatedTrayIcon
// ---------------------------------------------------------------------------

@Composable
fun AnimatedTrayIconTip() {
    val look = LocalSwingLookAndFeel.current
    var running by remember { mutableStateOf(true) }
    var menuOpen by remember { mutableStateOf(false) }
    var dialogOpen by remember { mutableStateOf(false) }
    var notification by remember { mutableStateOf("Tray icon ready") }
    var frame by remember { mutableIntStateOf(0) }
    val transition = rememberInfiniteTransition(label = "tray-icon")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(400, easing = LinearEasing), RepeatMode.Restart),
        label = "tray-phase",
    )
    LaunchedEffect(running) {
        while (running) {
            delay(400)
            frame = (frame + 1) % 4
        }
    }
    ScrollableExample {
        DemoSection("Animated tray icon") {
            JCheckBox("Animation running", running, onCheckedChange = {
                running = it
                notification = if (it) "Animation started" else "Animation stopped; base image restored"
            })
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(190.dp)
                    .background(look.colors.desktopBackground)
                    .padding(10.dp),
            ) {
                Column(Modifier.align(Alignment.BottomEnd)) {
                    if (notification.isNotEmpty()) {
                        JToolTip(notification, Modifier.align(Alignment.End))
                        Spacer(Modifier.height(6.dp))
                    }
                    Box {
                        Row(
                            modifier = Modifier
                                .background(look.colors.panelBackground)
                                .clickable { menuOpen = !menuOpen }
                                .padding(6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            AnimatedBadge(
                                phase = if (running) (phase + frame * 0.25f) % 1f else 0f,
                                color = look.colors.accent,
                                size = 22.dp,
                            )
                            Spacer(Modifier.width(6.dp))
                            JLabel("16x16 tray")
                        }
                        JPopupMenu(
                            entries = listOf(
                                JMenuItemModel.Action("Open:Frame", {
                                    menuOpen = false
                                    notification = "Frame restored"
                                }),
                                JMenuItemModel.Action("Open:Dialog", {
                                    menuOpen = false
                                    dialogOpen = true
                                }),
                                JMenuItemModel.Separator,
                                JMenuItemModel.Action("Animation:Start", {
                                    menuOpen = false
                                    running = true
                                    notification = "Animation started"
                                }),
                                JMenuItemModel.Action("Animation:Stop", {
                                    menuOpen = false
                                    running = false
                                    notification = "Animation stopped"
                                }),
                            ),
                            visible = menuOpen,
                            onDismissRequest = { menuOpen = false },
                            offset = IntOffset(0, -145),
                            minWidth = 150.dp,
                        )
                    }
                }
            }
            HintText("The tray icon cycles through four generated frames; the popup exposes start/stop actions.")
        }
        OutputBox(notification)
    }
    JDialog(
        visible = dialogOpen,
        onDismissRequest = { dialogOpen = false },
        title = "TEST: JDialog",
        width = 280.dp,
    ) {
        Column(Modifier.padding(14.dp)) {
            JLabel("Opened from the tray popup menu.")
            DemoRow {
                JButton("Close", { dialogOpen = false })
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 20. ApproveButtonText
// ---------------------------------------------------------------------------

@Composable
fun ApproveButtonTextTip() {
    var visible by remember { mutableStateOf(false) }
    var customText by remember { mutableStateOf(true) }
    var saveMode by remember { mutableStateOf(false) }
    var selected by remember { mutableStateOf(0) }
    var saveName by remember { mutableStateOf("document.txt") }
    var log by remember { mutableStateOf("No dialog has been approved yet.") }
    val files = listOf("README.md", "LICENSE", "Main.kt", "logo.png")
    ScrollableExample {
        DemoSection("Custom approve button text") {
            DemoRow {
                JCheckBox("Custom text (キャンセル/開く/保存)", customText, onCheckedChange = { customText = it })
                JCheckBox("Save mode", saveMode, onCheckedChange = { saveMode = it })
            }
            JButton(if (saveMode) "showSaveDialog" else "showOpenDialog", { visible = true })
            HintText("A file-chooser shaped dialog uses a localised approve label while keeping the same selection result.")
        }
        OutputBox(log)
    }
    JDialog(
        visible = visible,
        onDismissRequest = {
            visible = false
            log = if (customText) "Cancelled with キャンセル" else "Cancelled"
        },
        title = if (saveMode) "Save" else "Open",
        width = 360.dp,
    ) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            JLabel("Look in: Documents", fontWeight = FontWeight.Normal)
            JList(
                items = files,
                selectedIndices = setOf(selected),
                onSelectionChange = { selected = it.firstOrNull() ?: selected },
                modifier = Modifier.fillMaxWidth().height(120.dp),
                selectionMode = SwingSelectionMode.Single,
            )
            if (saveMode) {
                JTextField(saveName, { saveName = it }, placeholder = "File name")
            }
            DemoRow {
                JButton(
                    text = when {
                        customText && saveMode -> "保存"
                        customText -> "開く"
                        saveMode -> "Save"
                        else -> "Open"
                    },
                    onClick = {
                        visible = false
                        log = if (saveMode) "Saved: $saveName" else "Opened: ${files[selected]}"
                    },
                    isDefault = true,
                )
                JButton(if (customText) "キャンセル" else "Cancel", {
                    visible = false
                    log = "Cancelled"
                })
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 21. ArabicClockFace
// ---------------------------------------------------------------------------

@Composable
fun ArabicClockFaceTip() {
    val look = LocalSwingLookAndFeel.current
    var rotateLabels by remember { mutableStateOf(true) }
    val time = rememberLocalTime()
    val textMeasurer = rememberTextMeasurer()
    val numerals = listOf("12", "1", "2", "3", "4", "5", "6", "7", "8", "9", "10", "11")
    ScrollableExample {
        DemoSection("Arabic clock face") {
            JCheckBox("rotate numerals", rotateLabels, onCheckedChange = { rotateLabels = it })
            Box(Modifier.fillMaxWidth().height(250.dp), contentAlignment = Alignment.Center) {
                Canvas(Modifier.fillMaxSize()) {
                    val center = Offset(size.width / 2f, size.height / 2f)
                    val radius = size.minDimension / 2f - 22.dp.toPx()
                    if (radius <= 0f) return@Canvas
                    drawCircle(look.colors.fieldBackground, radius, center)
                    drawCircle(look.colors.foreground, radius, center, style = Stroke(2.dp.toPx()))
                    for (index in 0 until 60) {
                        val major = index % 5 == 0
                        val length = if (major) 8.dp.toPx() else 4.dp.toPx()
                        rotate(index * 6f, center) {
                            drawLine(
                                if (major) look.colors.foreground else look.colors.border,
                                Offset(center.x, center.y - radius + 3.dp.toPx()),
                                Offset(center.x, center.y - radius + 3.dp.toPx() + length),
                                if (major) 2f else 1f,
                            )
                        }
                    }
                    numerals.forEachIndexed { index, text ->
                        val angle = index * 30f
                        val radians = (angle - 90) * PI / 180.0
                        val labelRadius = radius - 27.dp.toPx()
                        val position = Offset(
                            center.x + labelRadius * cos(radians).toFloat(),
                            center.y + labelRadius * sin(radians).toFloat(),
                        )
                        val layout = textMeasurer.measure(text, TextStyle(color = look.colors.foreground, fontSize = 16.sp))
                        val topLeft = position - Offset(layout.size.width / 2f, layout.size.height / 2f)
                        if (rotateLabels) {
                            rotate(angle, position) { drawText(layout, topLeft = topLeft) }
                        } else {
                            drawText(layout, topLeft = topLeft)
                        }
                    }
                    val secondAngle = time.second * 6f
                    val minute = time.minute + time.second / 60f
                    val minuteAngle = minute * 6f
                    val hourAngle = (time.hour % 12 + minute / 60f) * 30f
                    rotate(secondAngle, center) {
                        drawLine(look.colors.error, center, Offset(center.x, center.y - radius * 0.88f), 1.5.dp.toPx())
                    }
                    rotate(minuteAngle, center) {
                        drawLine(look.colors.foreground, center, Offset(center.x, center.y - radius * 0.72f), 3.dp.toPx(), StrokeCap.Round)
                    }
                    rotate(hourAngle, center) {
                        drawLine(look.colors.foreground, center, Offset(center.x, center.y - radius * 0.5f), 5.dp.toPx(), StrokeCap.Round)
                    }
                    drawCircle(look.colors.accent, 4.dp.toPx(), center)
                }
            }
            HintText("The hands show local time. Rotate numerals changes the orientation of the hour labels.")
        }
    }
}

// ---------------------------------------------------------------------------
// 22. AsksAllowsChildren
// ---------------------------------------------------------------------------

@Composable
fun AsksAllowsChildrenTip() {
    val look = LocalSwingLookAndFeel.current
    var asks by remember { mutableStateOf(false) }
    var open by remember { mutableStateOf(setOf("colors", "sports", "food")) }
    val groups = listOf(
        "colors" to listOf("blue", "violet", "red", "yellow"),
        "sports" to listOf("basketball", "soccer", "football", "hockey"),
        "food" to listOf("hot dogs", "pizza", "ravioli", "bananas"),
        "test" to emptyList(),
    )
    ScrollableExample {
        DemoSection("setAsksAllowsChildren") {
            JCheckBox("setAsksAllowsChildren", asks, onCheckedChange = { asks = it })
            Column(
                Modifier
                    .fillMaxWidth()
                    .background(look.colors.fieldBackground)
                    .padding(6.dp),
            ) {
                JLabel("Root")
                groups.forEach { (group, children) ->
                    val expanded = group in open
                    val folder = children.isNotEmpty() || asks
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clickable {
                                if (children.isNotEmpty()) {
                                    open = if (expanded) open - group else open + group
                                }
                            }
                            .padding(start = 16.dp, top = 2.dp, bottom = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        JLabel(
                            when {
                                children.isNotEmpty() -> if (expanded) "▾" else "▸"
                                folder -> "▸"
                                else -> "•"
                            },
                            Modifier.width(16.dp),
                        )
                        JLabel(group)
                    }
                    if (expanded) {
                        children.forEach { child ->
                            JLabel("• $child", Modifier.padding(start = 38.dp, top = 1.dp, bottom = 1.dp))
                        }
                    }
                }
            }
            HintText("The empty 'test' node is a leaf by default; asksAllowsChildren makes it look like an empty folder.")
        }
    }
}

// ---------------------------------------------------------------------------
// 23. AuditoryCues
// ---------------------------------------------------------------------------

@Composable
fun AuditoryCuesTip() {
    val look = LocalSwingLookAndFeel.current
    var cue by remember { mutableIntStateOf(0) }
    var pulse by remember { mutableStateOf(false) }
    var tick by remember { mutableIntStateOf(0) }
    var paneVisible by remember { mutableStateOf(false) }
    var paneType by remember { mutableStateOf(JOptionPaneMessageType.Information) }
    var log by remember { mutableStateOf("No cue played yet.") }
    val cues = listOf(
        "OptionPane.errorSound",
        "OptionPane.informationSound",
        "OptionPane.questionSound",
        "OptionPane.warningSound",
    )
    LaunchedEffect(tick) {
        if (tick > 0) {
            pulse = true
            delay(420)
            pulse = false
        }
    }
    val glow by animateFloatAsState(if (pulse) 1f else 0f, tween(150), label = "auditory-glow")
    ScrollableExample {
        DemoSection("AuditoryCues.playList") {
            JComboBox(cues, cue, { cue = it }, modifier = Modifier.widthIn(max = 240.dp))
            DemoRow {
                JButton("showMessageDialog", {
                    tick += 1
                    paneType = when (cue) {
                        0 -> JOptionPaneMessageType.Error
                        2 -> JOptionPaneMessageType.Question
                        3 -> JOptionPaneMessageType.Warning
                        else -> JOptionPaneMessageType.Information
                    }
                    paneVisible = true
                    log = "Cue: ${cues[cue]}"
                })
                Box(
                    Modifier
                        .width(90.dp)
                        .height(34.dp)
                        .background(look.colors.fieldBackground)
                        .padding(4.dp),
                ) {
                    Canvas(Modifier.fillMaxSize()) {
                        val bars = 7
                        val gap = size.width / bars
                        for (i in 0 until bars) {
                            val base = 6.dp.toPx() + (i % 3) * 4.dp.toPx()
                            val height = base + (size.height - base) * glow * (0.5f + (i % 4) * 0.15f)
                            drawRoundRect(
                                color = if (pulse) look.colors.accent else look.colors.disabledForeground,
                                topLeft = Offset(i * gap + gap / 4f, size.height - height),
                                size = Size(gap / 2f, height),
                                cornerRadius = androidx.compose.ui.geometry.CornerRadius(gap / 4f),
                            )
                        }
                    }
                }
            }
            HintText("No audio device is assumed in commonMain; a short waveform pulse visualises the selected cue.")
        }
        OutputBox(log)
    }
    JOptionPane(
        visible = paneVisible,
        message = "showMessageDialog: ${cues[cue]}",
        onResult = { selection, _ ->
            paneVisible = false
            log = "Result: ${selection.name}"
        },
        title = "Auditory cue",
        messageType = paneType,
        optionType = JOptionPaneOptionType.Ok,
    )
}

// ---------------------------------------------------------------------------
// 24. AutoChapterNumberingTreeNode
// ---------------------------------------------------------------------------

@Composable
fun AutoChapterNumberingTreeNodeTip() {
    val tree = remember {
        JTreeNode(
            "root",
            listOf(
                JTreeNode("Introduction"),
                numberedNode(
                    JTreeNode(
                        "Part",
                        listOf(
                            JTreeNode("Chapter", listOf(JTreeNode("Section A"), JTreeNode("Section B"), JTreeNode("Section C"))),
                            JTreeNode("Chapter", listOf(JTreeNode("aaa aaa aaa"), JTreeNode("bb bb"), JTreeNode("cc"))),
                        ),
                    ),
                    listOf(2),
                ),
                numberedNode(
                    JTreeNode(
                        "Part",
                        listOf(
                            JTreeNode("Chapter", listOf(JTreeNode("Section A"), JTreeNode("Section B"))),
                            JTreeNode("Chapter", listOf(JTreeNode("ccc"), JTreeNode("dd"))),
                        ),
                    ),
                    listOf(3),
                ),
            ),
        )
    }
    var selected by remember { mutableStateOf<JTreeNode?>(null) }
    ScrollableExample {
        DemoSection("Chapter numbering tree cell renderer") {
            JTree(
                root = tree,
                modifier = Modifier.fillMaxWidth().height(240.dp),
                selected = selected,
                onSelectionChange = { selected = it },
            )
            HintText("Each row label is prefixed with its path, e.g. §2.1, then §2.1.1.")
        }
        OutputBox(selected?.label ?: "Select a chapter entry.")
    }
}

// ---------------------------------------------------------------------------
// 25. AutoRepeatTimer
// ---------------------------------------------------------------------------

@Composable
fun AutoRepeatTimerTip() {
    var value by remember { mutableIntStateOf(0) }
    ScrollableExample {
        DemoSection("Press and hold to auto-repeat") {
            DemoRow(horizontalArrangement = Arrangement.Center) {
                RepeatButton("-5") { value -= 5 }
                RepeatButton("-1") { value -= 1 }
                JPanel(
                    modifier = Modifier.width(110.dp).height(54.dp),
                    background = LocalSwingLookAndFeel.current.colors.fieldBackground,
                    border = SwingBorder.Line(),
                ) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        JLabel(value.toString(), fontSize = 24.sp)
                    }
                }
                RepeatButton("+1") { value += 1 }
                RepeatButton("+5") { value += 5 }
            }
            JButton("reset", { value = 0 })
            HintText("A 300 ms initial delay is followed by a 60 ms repeat while the button remains pressed.")
        }
        OutputBox("value = $value")
    }
}

// ---------------------------------------------------------------------------
// 26. AutoResizeTableHeader
// ---------------------------------------------------------------------------

@Composable
fun AutoResizeTableHeaderTip() {
    val look = LocalSwingLookAndFeel.current
    var year by remember { mutableIntStateOf(2026) }
    var month by remember { mutableIntStateOf(11) }
    val monthNames = listOf(
        "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December",
    )
    fun move(delta: Int) {
        var next = month + delta
        if (next < 1) {
            next = 12
            year -= 1
        } else if (next > 12) {
            next = 1
            year += 1
        }
        month = next
    }
    val days = daysInMonth(year, month)
    val offset = firstWeekday(year, month)
    ScrollableExample {
        DemoSection("Auto-resizing calendar table") {
            DemoRow {
                JButton("<", { move(-1) })
                JLabel("${monthNames[month - 1]} $year", Modifier.weight(1f), textAlign = TextAlign.Center)
                JButton(">", { move(1) })
            }
            Column(
                Modifier
                    .fillMaxWidth()
                    .height(205.dp)
                    .background(look.colors.fieldBackground),
            ) {
                Row(Modifier.fillMaxWidth().weight(0.7f).background(look.colors.tableHeaderBackground)) {
                    listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat").forEach { day ->
                        JLabel(
                            day,
                            Modifier.weight(1f).fillMaxHeight(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalAlignment = Alignment.CenterVertically,
                            fontSize = 10.sp,
                            maxLines = 1,
                        )
                    }
                }
                val totalCells = 42
                for (week in 0 until 6) {
                    Row(Modifier.fillMaxWidth().weight(1f)) {
                        for (dayIndex in 0 until 7) {
                            val cell = week * 7 + dayIndex
                            val day = cell - offset + 1
                            val inMonth = day in 1..days
                            JPanel(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .padding(1.dp),
                                background = if (inMonth) {
                                    if (cell % 2 == 0) look.colors.fieldBackground else look.colors.alternateRowBackground
                                } else {
                                    look.colors.panelBackground
                                },
                                border = SwingBorder.Line(look.colors.tableGrid),
                            ) {
                                if (inMonth) {
                                    JLabel(day.toString(), Modifier.fillMaxSize(), textAlign = TextAlign.Center)
                                }
                            }
                        }
                    }
                }
            }
            HintText("The header and all 42 day cells stretch to fill the available viewport height.")
        }
    }
}

// ---------------------------------------------------------------------------
// 27. AutoScroll
// ---------------------------------------------------------------------------

@Composable
fun AutoScrollTip() {
    val look = LocalSwingLookAndFeel.current
    val horizontal = rememberScrollState()
    val vertical = rememberScrollState()
    val scope = rememberCoroutineScope()
    var dragCount by remember { mutableIntStateOf(0) }
    ScrollableExample {
        DemoSection("Drag the canvas to scroll") {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(230.dp)
                    .background(look.colors.fieldBackground)
                    .verticalScroll(vertical)
                    .horizontalScroll(horizontal)
                    .pointerInput(Unit) {
                        detectDragGestures { change, drag ->
                            change.consume()
                            horizontal.dispatchRawDelta(-drag.x)
                            vertical.dispatchRawDelta(-drag.y)
                            dragCount += 1
                        }
                    },
            ) {
                Canvas(Modifier.size(820.dp, 560.dp)) {
                    drawRect(look.colors.fieldBackground)
                    val step = 40.dp.toPx()
                    var x = 0f
                    while (x < size.width) {
                        drawLine(look.colors.tableGrid.copy(alpha = 0.6f), Offset(x, 0f), Offset(x, size.height), 1f)
                        x += step
                    }
                    var y = 0f
                    while (y < size.height) {
                        drawLine(look.colors.tableGrid.copy(alpha = 0.6f), Offset(0f, y), Offset(size.width, y), 1f)
                        y += step
                    }
                    for (i in 0 until 7) {
                        drawCircle(
                            color = if (i % 2 == 0) look.colors.accent else look.colors.selectionBackground,
                            radius = (24 + i * 5).dp.toPx(),
                            center = Offset((80 + i * 105).dp.toPx(), (110 + (i % 3) * 120).dp.toPx()),
                        )
                    }
                }
            }
            DemoRow {
                JButton("reset", {
                    scope.launch {
                        horizontal.scrollTo(0)
                        vertical.scrollTo(0)
                    }
                })
                JLabel("drag events: $dragCount")
            }
            HintText("A component listener and a viewport listener both end up moving the same scroll states.")
        }
    }
}

// ---------------------------------------------------------------------------
// 28. AutoWrapTableCell
// ---------------------------------------------------------------------------

@Composable
fun AutoWrapTableCellTip() {
    val look = LocalSwingLookAndFeel.current
    var wrap by remember { mutableStateOf(true) }
    val rows = listOf(
        "123456789012345678901234567890" to "123456789012345678901234567890",
        "1111" to "22222222222222222222222222222222222222222222222222222222",
        "3333333" to "----------------------------------------------0",
        "4444444444444444444" to ">>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>>|",
    )
    ScrollableExample {
        DemoSection("Auto-wrapping table cell") {
            JCheckBox("wrap AutoWrap column", wrap, onCheckedChange = { wrap = it })
            Column(
                Modifier
                    .fillMaxWidth()
                    .background(look.colors.fieldBackground),
            ) {
                Row(Modifier.fillMaxWidth().height(22.dp).background(look.colors.tableHeaderBackground)) {
                    JLabel("Default", Modifier.width(120.dp).padding(horizontal = 4.dp))
                    JLabel("AutoWrap", Modifier.weight(1f).padding(horizontal = 4.dp))
                }
                rows.forEachIndexed { index, row ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .background(
                                if (index % 2 == 0) look.colors.fieldBackground else look.colors.alternateRowBackground,
                            ),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Box(Modifier.width(120.dp).height(if (wrap) 54.dp else 22.dp)) {
                            TableCellText(row.first, Modifier.fillMaxSize(), wrap = false)
                        }
                        Box(Modifier.weight(1f).height(if (wrap) 54.dp else 22.dp)) {
                            TableCellText(row.second, Modifier.fillMaxSize(), wrap = wrap)
                        }
                    }
                }
            }
            HintText("The second column is measured with soft wrapping, so long text grows the row instead of being clipped.")
        }
    }
}

// ---------------------------------------------------------------------------
// 29. AutomaticallyCloseDialog
// ---------------------------------------------------------------------------

@Composable
fun AutomaticallyCloseDialogTip() {
    var visible by remember { mutableStateOf(false) }
    var remaining by remember { mutableIntStateOf(5) }
    var log by remember { mutableStateOf("No dialog shown yet.") }
    LaunchedEffect(visible) {
        if (visible) {
            remaining = 5
            while (remaining > 0) {
                delay(1000)
                remaining -= 1
            }
            visible = false
            log = "Closed(automatically) after 5 seconds"
        }
    }
    ScrollableExample {
        DemoSection("HierarchyListener: close after 5 seconds") {
            JButton("show", {
                log = "Dialog opened"
                visible = true
            })
            HintText("Showing the label starts a countdown; leaving the hierarchy would stop it immediately.")
        }
        OutputBox(log)
    }
    JDialog(
        visible = visible,
        onDismissRequest = {
            visible = false
            log = "Cancel"
        },
        title = "Automatically close dialog",
        width = 330.dp,
    ) {
        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            JLabel("Closing in $remaining seconds")
            JProgressBar(value = (5 - remaining) * 20, modifier = Modifier.fillMaxWidth())
            DemoRow {
                JButton("OK", {
                    visible = false
                    log = "OK"
                })
                JButton("Cancel", {
                    visible = false
                    log = "Cancel"
                })
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 30. AuxiliaryLookAndFeel
// ---------------------------------------------------------------------------

@Composable
fun AuxiliaryLookAndFeelTip() {
    val base = LocalSwingLookAndFeel.current
    var auxiliary by remember { mutableStateOf(false) }
    val auxLook = remember(base) {
        base.copy(
            name = base.name + " + Auxiliary",
            colors = base.colors.copy(
                selectionBackground = Color(0xFF7B4FD8),
                selectionForeground = Color.White,
                menuSelectionBackground = Color(0xFF7B4FD8),
                menuSelectionForeground = Color.White,
                accent = Color(0xFF7B4FD8),
            ),
        )
    }
    val items = listOf("aaa aaa", "aaa ab bb", "aaa ab bb cc", "1354123451234513512", "bbb1", "bbb12")
    var index by remember { mutableIntStateOf(0) }
    var text by remember { mutableStateOf(items.first()) }
    ScrollableExample {
        DemoSection("addAuxiliaryLookAndFeel") {
            JCheckBox("<html>addAuxiliaryLookAndFeel<br>(override selection painting)</html>", auxiliary, onCheckedChange = { auxiliary = it })
            CompositionLocalProvider(LocalSwingLookAndFeel provides if (auxiliary) auxLook else base) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    JComboBox(items, index, {
                        index = it
                        text = items[it]
                    }, editable = true, text = text, onTextChange = { text = it }, modifier = Modifier.fillMaxWidth())
                    JLabel("Selection: ${items[index]}")
                    JTree(
                        remember { JTreeNode("Root", listOf(JTreeNode("colors"), JTreeNode("sports"))) },
                        modifier = Modifier.fillMaxWidth().height(100.dp),
                    )
                }
            }
            HintText("The auxiliary look overrides only selection colours while the base theme supplies everything else.")
        }
    }
}

// ---------------------------------------------------------------------------
// 31. Avatars
// ---------------------------------------------------------------------------

@Composable
fun AvatarsTip() {
    val look = LocalSwingLookAndFeel.current
    val names = listOf("Alice", "Bob", "Carol", "Dave", "Eve")
    val colors = listOf(
        Color(0xFFFF6386),
        Color(0xFF36A2EB),
        Color(0xFFFFCE56),
        Color(0xFF4BC0C0),
        Color(0xFF9966FF),
    )
    var clicked by remember { mutableStateOf("(none)") }
    ScrollableExample {
        DemoSection("Stacked avatar group - left is front") {
            Box(Modifier.fillMaxWidth().height(58.dp)) {
                names.forEachIndexed { index, name ->
                    AvatarBadge(
                        name = name,
                        color = colors[index],
                        order = (names.size - index).toFloat(),
                        offsetX = (index * 30).dp,
                        onClick = { clicked = name },
                    )
                }
            }
            HintText("Hover or click an avatar; tooltip text identifies the user.")
        }
        DemoSection("Stacked avatar group - right is front") {
            Box(Modifier.fillMaxWidth().height(58.dp)) {
                names.forEachIndexed { index, name ->
                    AvatarBadge(
                        name = name,
                        color = colors[index],
                        order = (index + 1).toFloat(),
                        offsetX = ((names.lastIndex - index) * 30).dp,
                        onClick = { clicked = name },
                    )
                }
            }
            HintText("The paint order is reversed while the overlap geometry stays the same.")
        }
        OutputBox("selected avatar: $clicked")
    }
}

// ---------------------------------------------------------------------------
// 32. BackupFile
// ---------------------------------------------------------------------------

@Composable
fun BackupFileTip() {
    var keep by remember { mutableIntStateOf(2) }
    var rotation by remember { mutableIntStateOf(2) }
    var sequence by remember { mutableIntStateOf(0) }
    var backups by remember { mutableStateOf(listOf<Int>()) }
    var log by remember { mutableStateOf("No backups created.") }
    val total = keep + rotation
    fun create() {
        sequence += 1
        val all = backups + sequence
        val kept = all.take(keep)
        val candidates = all.drop(kept.size)
        val rotated = candidates.takeLast(rotation)
        val removed = candidates.dropLast(rotated.size)
        backups = kept + rotated
        log = buildString {
            append("Created example.txt backup #$sequence\n")
            if (kept.isNotEmpty()) append("keep: ${kept.joinToString { "#$it" }}\n")
            if (rotated.isNotEmpty()) append("rotate: ${rotated.joinToString { "#$it" }}\n")
            if (removed.isNotEmpty()) append("removed: ${removed.joinToString { "#$it" }}")
        }.trimEnd()
    }
    ScrollableExample {
        DemoSection("Backup rotation settings") {
            DemoRow {
                JLabel("Number of backups to keep:", Modifier.width(200.dp))
                JSpinner(keep, { keep = it }, min = 0, max = 6, modifier = Modifier.width(80.dp))
            }
            DemoRow {
                JLabel("Number of backups to rotate:", Modifier.width(200.dp))
                JSpinner(rotation, { rotation = it }, min = 0, max = 6, modifier = Modifier.width(80.dp))
            }
            DemoRow {
                JLabel("Total number of backups:", Modifier.width(200.dp))
                JLabel(total.toString(), Modifier.width(80.dp))
            }
            DemoRow {
                JButton("Create new example.txt", { create() })
                JButton("clear", {
                    log = ""
                })
            }
            HintText("Files are simulated in memory because commonMain has no platform file-system API; the keep/rotate policy is real.")
        }
        OutputBox(log)
    }
}

// ---------------------------------------------------------------------------
// 33. BalloonToolTip
// ---------------------------------------------------------------------------

@Composable
fun BalloonToolTipTip() {
    val long = "1234567890 abc def ghi jkl mno pqr stu vwx yz"
    ScrollableExample {
        DemoSection("BalloonToolTip") {
            listOf(long, "111222333", "1234567890-+*/=ABC DEF GHI JKL MNO PQR STU VWX YZ").forEach {
                TooltipListRow(it, balloon = true)
            }
            HintText("Hover a clipped row: the balloon-shaped tooltip is drawn above the cell.")
        }
        DemoSection("Default JToolTip") {
            listOf(long, "111222333", "bbb123").forEach {
                TooltipListRow(it, balloon = false)
            }
            HintText("The default variant anchors the tooltip at the bottom edge of the row.")
        }
    }
}

// ---------------------------------------------------------------------------
// 34. Base64Encoder
// ---------------------------------------------------------------------------

@Composable
fun Base64EncoderTip() {
    val look = LocalSwingLookAndFeel.current
    var source by remember { mutableStateOf("SwingKMP Base64 round-trip") }
    var encoded by remember { mutableStateOf("") }
    var decoded by remember { mutableStateOf("") }
    var error by remember { mutableStateOf("") }
    var bytes by remember { mutableStateOf(listOf<Int>()) }
    ScrollableExample {
        DemoSection("File -> String -> ImageIcon") {
            JTextArea(source, { source = it }, modifier = Modifier.fillMaxWidth().height(64.dp), rows = 2)
            DemoRow {
                JButton("encode", {
                    encoded = encodeBase64(source)
                    bytes = source.encodeToByteArray().map { it.toInt() and 0xFF }
                    error = ""
                })
                JButton("decode", {
                    runCatching {
                        val raw = decodeBase64(encoded)
                        decoded = raw.decodeToString()
                        bytes = raw.map { it.toInt() and 0xFF }
                        error = ""
                    }.onFailure {
                        error = "error: invalid base64"
                        decoded = ""
                    }
                })
                JButton("clear", {
                    source = ""
                    encoded = ""
                    decoded = ""
                    bytes = emptyList()
                    error = ""
                })
            }
            JTextArea(encoded, {}, editable = false, modifier = Modifier.fillMaxWidth().height(64.dp), rows = 2, lineWrap = true)
            JTextArea(decoded, {}, editable = false, modifier = Modifier.fillMaxWidth().height(56.dp), rows = 2)
            Canvas(
                Modifier
                    .fillMaxWidth()
                    .height(36.dp)
                    .background(look.colors.fieldBackground)
                    .padding(3.dp),
            ) {
                if (bytes.isNotEmpty()) {
                    val cell = size.width / bytes.size.coerceAtLeast(1)
                    bytes.forEachIndexed { index, value ->
                        drawRect(
                            color = Color(
                                red = (value * 7 % 256) / 255f,
                                green = (value * 13 % 256) / 255f,
                                blue = (value * 29 % 256) / 255f,
                            ),
                            topLeft = Offset(index * cell, 0f),
                            size = Size(cell + 0.5f, size.height),
                        )
                    }
                }
            }
            HintText("Base64 is implemented locally so the round-trip works on every commonMain target.")
        }
        OutputBox(error.ifEmpty { "decoded ${bytes.size} bytes" })
    }
}

// ---------------------------------------------------------------------------
// 35. Beep
// ---------------------------------------------------------------------------

@Composable
fun BeepTip() {
    val look = LocalSwingLookAndFeel.current
    var paneVisible by remember { mutableStateOf(false) }
    var pulse by remember { mutableStateOf(false) }
    var count by remember { mutableIntStateOf(0) }
    LaunchedEffect(count) {
        if (count > 0) {
            pulse = true
            delay(350)
            pulse = false
        }
    }
    val glow by animateFloatAsState(if (pulse) 1f else 0f, tween(120), label = "beep-glow")
    ScrollableExample {
        DemoSection("Toolkit#beep()") {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .background(look.colors.fieldBackground),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(Modifier.size(80.dp)) {
                    val color = look.colors.accent.copy(alpha = 0.35f + glow * 0.65f)
                    drawCircle(color.copy(alpha = 0.15f + glow * 0.25f), size.minDimension * (0.3f + glow * 0.15f), center)
                    drawCircle(color, size.minDimension * 0.12f, center)
                    for (i in 0 until 3) {
                        drawArc(
                            color = color,
                            startAngle = -50f,
                            sweepAngle = 100f,
                            useCenter = false,
                            topLeft = Offset(center.x + size.minDimension * (0.08f + i * 0.1f), center.y - size.minDimension * (0.12f + i * 0.08f)),
                            size = Size(size.minDimension * (0.24f + i * 0.16f), size.minDimension * (0.24f + i * 0.16f)),
                            style = Stroke(2.dp.toPx(), cap = StrokeCap.Round),
                        )
                    }
                }
            }
            JButton("showMessageDialog", {
                count += 1
                paneVisible = true
            })
            HintText("The visual pulse marks the beep that precedes the modal error message.")
        }
        OutputBox("beep count: $count")
    }
    JOptionPane(
        visible = paneVisible,
        message = "Error Message",
        onResult = { _, _ -> paneVisible = false },
        title = "Title",
        messageType = JOptionPaneMessageType.Error,
        optionType = JOptionPaneOptionType.Ok,
    )
}

// ---------------------------------------------------------------------------
// 36. BigDecimalSpinnerModel
// ---------------------------------------------------------------------------

@Composable
fun BigDecimalSpinnerModelTip() {
    var cents by remember { mutableIntStateOf(201) }
    var tenths by remember { mutableIntStateOf(297) }
    val drift = 29.7 - 29.6 - 0.1
    ScrollableExample {
        DemoSection("SpinnerNumberModel(double, ...)") {
            JLabel("Double maths loses exact decimal values:")
            OutputBox(
                "29.7 - 29.6 - 0.1 = $drift\n" +
                    "value >= 0.0: ${drift >= 0.0}\n" +
                    "abs(value) < 1e-14: ${abs(drift) < 1.0e-14}\n" +
                    "abs(value) < 1e-15: ${abs(drift) < 1.0e-15}",
            )
        }
        DemoSection("Exact fixed-point spinner model") {
            DemoRow {
                JButton("-", { if (cents > 200) cents -= 1 })
                JLabel(formatScaled(cents.toLong(), 2), Modifier.width(80.dp), textAlign = TextAlign.Center, fontSize = 18.sp)
                JButton("+", { if (cents < 302) cents += 1 })
                JLabel("step = 0.01", fontWeight = FontWeight.Normal)
            }
            DemoRow {
                JButton("-", { if (tenths > 296) tenths -= 1 })
                JLabel(formatScaled(tenths.toLong(), 1), Modifier.width(80.dp), textAlign = TextAlign.Center, fontSize = 18.sp)
                JButton("+", { if (tenths < 302) tenths += 1 })
                JLabel("step = 0.1", fontWeight = FontWeight.Normal)
            }
            JButton("reset", {
                cents = 201
                tenths = 297
            })
            HintText("Scaling the value to an integer keeps every step exact, which is what a BigDecimal model provides.")
        }
    }
}

// ---------------------------------------------------------------------------
// 37. BitSetCheckBoxes
// ---------------------------------------------------------------------------

@Composable
fun BitSetCheckBoxesTip() {
    val bitLength = 72
    var bits by remember { mutableStateOf(List(bitLength) { it < 9 }) }
    var history by remember { mutableStateOf<List<List<Boolean>>>(emptyList()) }
    var future by remember { mutableStateOf<List<List<Boolean>>>(emptyList()) }
    fun apply(next: List<Boolean>) {
        history = history.toMutableList().also { it.add(bits) }
        future = emptyList()
        bits = next
    }
    ScrollableExample {
        DemoSection("BitSet check boxes with undo/redo") {
            JLabel(bitString(bits), fontSize = 8.sp, maxLines = 2)
            JScrollPane(
                modifier = Modifier.fillMaxWidth().height(190.dp),
                border = SwingBorder.Line(),
            ) {
                Column(Modifier.fillMaxWidth()) {
                    for (row in 0 until bitLength / 8) {
                        Row(Modifier.fillMaxWidth()) {
                            for (column in 0 until 8) {
                                val index = row * 8 + column
                                JCheckBox(
                                    text = index.toString(),
                                    checked = bits[index],
                                    onCheckedChange = { checked ->
                                        apply(bits.mapIndexed { i, old -> if (i == index) checked else old })
                                    },
                                    modifier = Modifier.width(38.dp),
                                )
                            }
                        }
                    }
                }
            }
            DemoRow {
                JButton("undo", {
                    if (history.isNotEmpty()) {
                        val previous = history.last()
                        history = history.dropLast(1)
                        future = future.toMutableList().also { it.add(bits) }
                        bits = previous
                    }
                })
                JButton("redo", {
                    if (future.isNotEmpty()) {
                        val next = future.last()
                        future = future.dropLast(1)
                        history = history.toMutableList().also { it.add(bits) }
                        bits = next
                    }
                })
                JButton("select all", { apply(List(bitLength) { true }) })
                JButton("clear all", { apply(List(bitLength) { false }) })
            }
            HintText("Undo and redo restore whole snapshots, exactly like the BitSet StatusEdit in the original.")
        }
    }
}

// ---------------------------------------------------------------------------
// 38. BlinkRate
// ---------------------------------------------------------------------------

@Composable
fun BlinkRateTip() {
    val transition = rememberInfiniteTransition(label = "caret-blink")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1000, easing = LinearEasing), RepeatMode.Restart),
        label = "caret-phase",
    )
    var text by remember { mutableStateOf("Caret preview") }
    var blinkDefault by remember { mutableStateOf(true) }
    ScrollableExample {
        DemoSection("Default caret") {
            JTextField(text, { text = it }, modifier = Modifier.fillMaxWidth())
            CaretPreview("text|", blink = blinkDefault, blinkPhase = phase)
            HintText("The simulated caret blink is driven by a 1 second animation.")
        }
        DemoSection("Caret#setBlinkRate(0)") {
            JTextField(text, { text = it }, modifier = Modifier.fillMaxWidth())
            CaretPreview("text|", blink = false, blinkPhase = phase)
            JCheckBox("blink default preview", blinkDefault, onCheckedChange = { blinkDefault = it })
            HintText("Blink rate 0 keeps the caret steadily visible instead of cycling.")
        }
    }
}

// ---------------------------------------------------------------------------
// 39. BlockingDialog
// ---------------------------------------------------------------------------

@Composable
fun BlockingDialogTip() {
    val look = LocalSwingLookAndFeel.current
    var visible by remember { mutableStateOf(false) }
    var remaining by remember { mutableIntStateOf(5) }
    var translucent by remember { mutableStateOf(true) }
    var log by remember { mutableStateOf("Application thread is free.") }
    LaunchedEffect(visible) {
        if (visible) {
            remaining = 5
            while (remaining > 0) {
                delay(1000)
                remaining -= 1
            }
            visible = false
            log = "Blocking dialog closed after 5 seconds."
        }
    }
    ScrollableExample {
        DemoSection("Blocking modal dialog") {
            DemoRow {
                JCheckBox("0x22_FF_00_00", translucent, onCheckedChange = { translucent = it })
                JTextField("working...", {}, editable = false, modifier = Modifier.width(120.dp))
                JButton("Stop 5sec", {
                    log = "Modal dialog opened; background input is blocked."
                    visible = true
                })
            }
            JTextArea(
                (1..30).joinToString("\n") { "background content line $it" },
                {},
                editable = false,
                modifier = Modifier.fillMaxWidth().height(120.dp),
                rows = 5,
            )
            HintText("A modal overlay covers the page with a wait cursor and a countdown.")
        }
        OutputBox(log)
    }
    JDialog(
        visible = visible,
        onDismissRequest = {
            visible = false
            log = "Blocking dialog dismissed before the timeout."
        },
        title = "Please wait",
        modal = true,
        resizable = false,
        width = 300.dp,
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(150.dp)
                .background(
                    if (translucent) look.colors.foreground.copy(alpha = 0.18f) else look.colors.fieldBackground,
                ),
        ) {
            Column(
                Modifier.align(Alignment.Center),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                JLabel("Working, please wait…", fontSize = 14.sp)
                JProgressBar(value = (5 - remaining) * 20, modifier = Modifier.width(180.dp), stringPainted = true)
                JLabel("$remaining s", color = look.colors.disabledForeground)
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 40. BlurButton
// ---------------------------------------------------------------------------

@Composable
fun BlurButtonTip() {
    var enabled by remember { mutableStateOf(true) }
    ScrollableExample {
        DemoSection("Apply a blur effect if disabled") {
            Box(
                Modifier
                    .fillMaxWidth()
                    .background(LocalSwingLookAndFeel.current.colors.fieldBackground)
                    .padding(12.dp),
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    DemoRow {
                        JButton("<html>Default <font color='red'>JButton</font></html>", {}, enabled = enabled)
                        JButton(
                            "Blurred JButton",
                            {},
                            enabled = enabled,
                            modifier = if (enabled) Modifier else Modifier.blur(1.5.dp),
                        )
                    }
                    DemoRow {
                        JButton(
                            "Blurred JButton (2px)",
                            {},
                            enabled = enabled,
                            modifier = if (enabled) Modifier else Modifier.blur(2.5.dp),
                        )
                        JButton(
                            "<html>Blurred <font color='blue'>JLayer</font></html>",
                            {},
                            enabled = enabled,
                            modifier = if (enabled) Modifier else Modifier.blur(2.dp),
                        )
                    }
                    JCheckBox("setEnabled", enabled, onCheckedChange = { enabled = it })
                }
            }
            HintText("Disabling the buttons applies a graphics-layer blur to the variants that request it.")
        }
    }
}
