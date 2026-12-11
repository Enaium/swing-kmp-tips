package cn.enaium.swing.tips.examples

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cn.enaium.swing.components.JButton
import cn.enaium.swing.components.JCheckBox
import cn.enaium.swing.components.JComboBox
import cn.enaium.swing.components.JEditorContentType
import cn.enaium.swing.components.JEditorPane
import cn.enaium.swing.components.JFileChooser
import cn.enaium.swing.components.JFileChooserMode
import cn.enaium.swing.components.JFileEntry
import cn.enaium.swing.components.JLabel
import cn.enaium.swing.components.JList
import cn.enaium.swing.components.JMenuItemModel
import cn.enaium.swing.components.JPanel
import cn.enaium.swing.components.JPopupMenu
import cn.enaium.swing.components.JRadioButton
import cn.enaium.swing.components.JScrollBar
import cn.enaium.swing.components.JScrollPane
import cn.enaium.swing.components.JSplitPane
import cn.enaium.swing.components.JSpinner
import cn.enaium.swing.components.JTab
import cn.enaium.swing.components.JTable
import cn.enaium.swing.components.JTableColumn
import cn.enaium.swing.components.JTabbedPane
import cn.enaium.swing.components.JTextArea
import cn.enaium.swing.components.JTextField
import cn.enaium.swing.components.JToggleButton
import cn.enaium.swing.components.JToolBar
import cn.enaium.swing.components.JTree
import cn.enaium.swing.components.JTreeNode
import cn.enaium.swing.components.MemoryFileChooserFileSystem
import cn.enaium.swing.SwingOrientation
import cn.enaium.swing.theme.LocalSwingLookAndFeel
import cn.enaium.swing.tips.gallery.ColorSwatch
import cn.enaium.swing.tips.gallery.DemoRow
import cn.enaium.swing.tips.gallery.DemoSection
import cn.enaium.swing.tips.gallery.HintText
import cn.enaium.swing.tips.gallery.LabeledRow
import cn.enaium.swing.tips.gallery.OutputBox
import cn.enaium.swing.tips.gallery.ScrollableExample
import cn.enaium.swing.tips.gallery.toHexRgb
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import cn.enaium.swing.SwingBorder

// ---------------------------------------------------------------------------
// Small shared helpers for the group-02 tips.  They stay file-private so they
// never leak into the public tip surface.
// ---------------------------------------------------------------------------

private val tipMonthNames = listOf(
    "January", "February", "March", "April", "May", "June",
    "July", "August", "September", "October", "November", "December",
)

private data class TipCalendarEvent(
    val name: String,
    val startDay: Int,
    val endDay: Int,
    val color: Color,
)

private fun tipIsLeapYear(year: Int): Boolean =
    year % 4 == 0 && (year % 100 != 0 || year % 400 == 0)

private fun tipMonthLength(year: Int, month: Int): Int = when (month) {
    1, 3, 5, 7, 8, 10, 12 -> 31
    4, 6, 9, 11 -> 30
    2 -> if (tipIsLeapYear(year)) 29 else 28
    else -> 30
}

/** Day of week with Sunday = 0. */
private fun tipDayOfWeek(year: Int, month: Int, day: Int): Int {
    var y = year
    var m = month
    if (m < 3) {
        m += 12
        y -= 1
    }
    val k = y % 100
    val j = y / 100
    val h = (day + (13 * (m + 1)) / 5 + k + k / 4 + j / 4 + 5 * j) % 7
    // Zeller's congruence: 0 = Saturday.
    return (h + 6) % 7
}

private fun tipDayOfYear(year: Int, month: Int, day: Int): Int {
    var total = 0
    for (m in 1 until month) total += tipMonthLength(year, m)
    return total + day
}

private fun tipIsoWeeksInYear(year: Int): Int {
    val jan1 = tipDayOfWeek(year, 1, 1)
    return if (jan1 == 4 || (tipIsLeapYear(year) && jan1 == 3)) 53 else 52
}

private fun tipIsoWeekNumber(year: Int, month: Int, day: Int): Int {
    val weekday = (tipDayOfWeek(year, month, day) + 6) % 7 + 1
    var week = (tipDayOfYear(year, month, day) - weekday + 10) / 7
    if (week < 1) week = tipIsoWeeksInYear(year - 1)
    if (week > tipIsoWeeksInYear(year)) week = 1
    return week
}

private fun tipMonthRows(year: Int, month: Int): List<List<Int?>> {
    val offset = (tipDayOfWeek(year, month, 1) + 6) % 7
    val length = tipMonthLength(year, month)
    val cells = ArrayList<Int?>(42)
    repeat(offset) { cells.add(null) }
    for (day in 1..length) cells.add(day)
    while (cells.size % 7 != 0) cells.add(null)
    if (cells.size < 42) repeat(42 - cells.size) { cells.add(null) }
    return cells.chunked(7)
}

@Composable
private fun TipWeekHeader(showWeekNumbers: Boolean, modifier: Modifier = Modifier) {
    val look = LocalSwingLookAndFeel.current
    Row(modifier.fillMaxWidth()) {
        if (showWeekNumbers) {
            Box(Modifier.width(34.dp), contentAlignment = Alignment.Center) {
                JLabel("Wk", fontSize = 10.sp, color = look.colors.disabledForeground)
            }
        }
        listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun").forEach { label ->
            Box(Modifier.weight(1f), contentAlignment = Alignment.Center) {
                JLabel(label, fontSize = 10.sp, color = look.colors.disabledForeground)
            }
        }
    }
}

@Composable
private fun TipCalendarGrid(
    year: Int,
    month: Int,
    selectedDay: Int?,
    onSelectDay: (Int) -> Unit,
    modifier: Modifier = Modifier,
    showWeekNumbers: Boolean = false,
    events: List<TipCalendarEvent> = emptyList(),
) {
    val look = LocalSwingLookAndFeel.current
    val colors = look.colors
    Column(modifier.fillMaxWidth()) {
        TipWeekHeader(showWeekNumbers)
        tipMonthRows(year, month).forEach { week ->
            Row(Modifier.fillMaxWidth().height(28.dp)) {
                if (showWeekNumbers) {
                    val firstDay = week.firstOrNull { it != null } ?: 1
                    Box(Modifier.width(34.dp).fillMaxHeight(), contentAlignment = Alignment.Center) {
                        JLabel(
                            tipIsoWeekNumber(year, month, firstDay).toString(),
                            fontSize = 10.sp,
                            color = colors.disabledForeground,
                        )
                    }
                }
                week.forEach { day ->
                    Box(Modifier.weight(1f).fillMaxHeight().padding(1.dp)) {
                        if (day == null) {
                            Box(Modifier.fillMaxSize().background(colors.panelBackground))
                        } else {
                            val selected = day == selectedDay
                            val dayEvents = events.filter { day in it.startDay..it.endDay }
                            Column(
                                Modifier
                                    .fillMaxSize()
                                    .background(if (selected) colors.selectionBackground else colors.fieldBackground)
                                    .border(1.dp, if (selected) colors.selectionBackground else colors.tableGrid)
                                    .clickable { onSelectDay(day) }
                                    .padding(horizontal = 2.dp, vertical = 1.dp),
                            ) {
                                JLabel(
                                    day.toString(),
                                    fontSize = 10.sp,
                                    fontWeight = null,
                                    color = if (selected) colors.selectionForeground else colors.fieldForeground,
                                )
                                dayEvents.take(2).forEach { event ->
                                    Box(
                                        Modifier
                                            .fillMaxWidth()
                                            .height(3.dp)
                                            .padding(top = 1.dp)
                                            .background(event.color),
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TipColorButton(
    text: String,
    normal: Color,
    pressed: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    borderVisible: Boolean = true,
    contentColor: Color = Color.White,
) {
    val look = LocalSwingLookAndFeel.current
    val interaction = remember { MutableInteractionSource() }
    val isPressed by interaction.collectIsPressedAsState()
    Box(
        modifier = modifier
            .height(28.dp)
            .clip(RoundedCornerShape(2.dp))
            .background(if (isPressed) pressed else normal)
            .then(
                if (borderVisible) {
                    Modifier.border(1.dp, look.colors.buttonBorder)
                } else {
                    Modifier
                },
            )
            .clickable(interactionSource = interaction, indication = null, onClick = onClick)
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        JLabel(text, fontSize = 11.sp, color = contentColor, fontWeight = null)
    }
}

@Composable
private fun TipHtmlButton(enabled: Boolean, onClick: () -> Unit) {
    val look = LocalSwingLookAndFeel.current
    val colors = look.colors
    val interaction = remember { MutableInteractionSource() }
    val isPressed by interaction.collectIsPressedAsState()
    Box(
        Modifier
            .height(28.dp)
            .clip(RoundedCornerShape(2.dp))
            .background(
                when {
                    !enabled -> colors.controlBackground
                    isPressed -> colors.buttonPressedBackground
                    else -> colors.buttonBackground
                },
            )
            .border(1.dp, colors.buttonBorder)
            .clickable(
                enabled = enabled,
                interactionSource = interaction,
                indication = null,
                onClick = onClick,
            )
            .padding(horizontal = 12.dp),
        contentAlignment = Alignment.Center,
    ) {
        BasicText(
            text = buildAnnotatedString {
                append("html ")
                withStyle(SpanStyle(color = if (enabled) Color(0xFF0000FF) else Color(0xFFFF0000))) {
                    append("tag")
                }
            },
            style = TextStyle(
                color = if (enabled) colors.foreground else Color(0xFFFF0000),
                fontSize = 11.sp,
            ),
        )
    }
}

// ---------------------------------------------------------------------------
// 1. BoldMetal
// ---------------------------------------------------------------------------

@Composable
fun BoldMetalTip() {
    var bold by remember { mutableStateOf(true) }
    var selected by remember { mutableIntStateOf(0) }
    val titles = listOf("JTree", "JLabel", "JTextArea", "JButton")
    val look = LocalSwingLookAndFeel.current
    val colors = look.colors
    ScrollableExample {
        DemoSection("swing.boldMetal") {
            JCheckBox("swing.boldMetal", bold, { bold = it })
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                titles.forEachIndexed { index, title ->
                    val active = index == selected
                    Box(
                        Modifier
                            .clip(RoundedCornerShape(topStart = 3.dp, topEnd = 3.dp))
                            .background(if (active) colors.tabSelectedBackground else colors.tabBackground)
                            .clickable { selected = index }
                            .padding(horizontal = 10.dp, vertical = 5.dp),
                    ) {
                        JLabel(
                            text = title,
                            fontWeight = if (bold) FontWeight.Bold else null,
                            color = if (active) colors.tabSelectedForeground else colors.foreground,
                        )
                    }
                }
            }
            JPanel(
                modifier = Modifier.fillMaxWidth().height(140.dp),
                background = colors.fieldBackground,
                border = cn.enaium.swing.SwingBorder.Line(colors.tabBorder),
            ) {
                Box(Modifier.fillMaxSize().padding(8.dp)) {
                    when (selected) {
                        0 -> JTree(
                            root = remember { JTreeNode("root", listOf(JTreeNode("Colors"), JTreeNode("Sports"))) },
                            modifier = Modifier.fillMaxWidth(),
                        )
                        1 -> JLabel(
                            "JLabel sample text",
                            fontWeight = if (bold) FontWeight.Bold else null,
                        )
                        2 -> JTextArea(
                            value = "JTextArea sample text",
                            onValueChange = {},
                            editable = false,
                            rows = 3,
                        )
                        else -> JButton("JButton sample", {}, minWidth = 130.dp)
                    }
                }
            }
            HintText("The checkbox toggles a bold font weight across the previewed components; selected tabs are bolded too.")
        }
    }
}

// ---------------------------------------------------------------------------
// 2. BorderHighlightPainter
// ---------------------------------------------------------------------------

@Composable
fun BorderHighlightPainterTip() {
    val sample = "Trail: Creating a GUI with JFC/Swing\n" +
        "Lesson: Learning Swing by Example\n" +
        "This lesson explains the concepts you need in order to\n" +
        "use Swing components in building a user interface.\n" +
        "We cover buttons, labels and text areas.\n" +
        "Read the Swing tutorial and test yourself."
    var query by remember { mutableStateOf("Swing") }
    var caseSensitive by remember { mutableStateOf(false) }
    var wholeWord by remember { mutableStateOf(false) }
    var current by remember { mutableIntStateOf(0) }
    val matches = remember(query, caseSensitive, wholeWord) {
        if (query.isEmpty()) {
            emptyList()
        } else {
            val pattern = buildString {
                if (wholeWord) append("\\b")
                append(Regex.escape(query))
                if (wholeWord) append("\\b")
            }
            val regex = if (caseSensitive) Regex(pattern) else Regex(pattern, RegexOption.IGNORE_CASE)
            regex.findAll(sample).map { it.range }.toList()
        }
    }
    LaunchedEffect(matches.size) {
        current = if (matches.isEmpty()) -1 else current.coerceIn(0, matches.lastIndex)
    }
    val look = LocalSwingLookAndFeel.current
    val highlighted = remember(sample, matches, current) {
        buildAnnotatedString {
            var cursor = 0
            matches.forEachIndexed { index, range ->
                if (range.first > cursor) append(sample.substring(cursor, range.first))
                val isCurrent = index == current
                withStyle(
                    SpanStyle(
                        background = if (isCurrent) Color(0xFFFF8C00) else Color(0xFFFFE082),
                        textDecoration = if (isCurrent) TextDecoration.Underline else null,
                        color = Color(0xFF000000),
                    ),
                ) {
                    append(sample.substring(range.first, range.last + 1))
                }
                cursor = range.last + 1
            }
            if (cursor < sample.length) append(sample.substring(cursor))
        }
    }
    ScrollableExample {
        DemoSection("Search and highlight") {
            DemoRow {
                JTextField(query, { query = it }, Modifier.width(180.dp), placeholder = "Search")
                JButton("⋀", {
                    if (matches.isNotEmpty()) current = (current - 1 + matches.size) % matches.size
                }, minWidth = 38.dp)
                JButton("⋁", {
                    if (matches.isNotEmpty()) current = (current + 1) % matches.size
                }, minWidth = 38.dp)
            }
            DemoRow {
                JCheckBox("Match case", caseSensitive, { caseSensitive = it })
                JCheckBox("Match whole word only", wholeWord, { wholeWord = it })
            }
            JScrollPane(Modifier.fillMaxWidth().height(170.dp), border = null) {
                Box(Modifier.fillMaxWidth().padding(8.dp)) {
                    BasicText(
                        text = highlighted,
                        style = TextStyle(
                            color = look.colors.fieldForeground,
                            fontSize = 11.sp,
                            lineHeight = 16.sp,
                        ),
                    )
                }
            }
            HintText("Matches are painted with an orange background; the active hit adds a red border-like underline.")
        }
        OutputBox(if (matches.isEmpty()) "00 / 00" else "${current + 1} / ${matches.size} matches")
    }
}

// ---------------------------------------------------------------------------
// 3. BoundedRangeModel
// ---------------------------------------------------------------------------

@Composable
fun BoundedRangeModelTip() {
    val items = remember { (0 until 100).map { if (it % 19 == 0 || it % 17 == 0) "Swing" else "Java" } }
    var highlight by remember { mutableStateOf(false) }
    val scrollState = rememberScrollState()
    val scope = rememberCoroutineScope()
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("BoundedRangeModel") {
            DemoRow {
                JToggleButton("highlight", highlight, { highlight = it })
                JLabel("Rows containing \"Swing\" become yellow.")
            }
            Row(Modifier.fillMaxWidth().height(220.dp)) {
                JScrollPane(
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    border = null,
                    verticalScrollState = scrollState,
                ) {
                    Column(Modifier.fillMaxWidth()) {
                        items.forEachIndexed { index, item ->
                            val emphasize = highlight && item == "Swing"
                            Box(
                                Modifier
                                    .fillMaxWidth()
                                    .height(18.dp)
                                    .background(
                                        if (emphasize) Color(0xFFFFFF00) else look.colors.fieldBackground,
                                    )
                                    .padding(horizontal = 5.dp),
                                contentAlignment = Alignment.CenterStart,
                            ) {
                                JLabel(
                                    "$index: $item",
                                    fontSize = 10.sp,
                                    fontWeight = null,
                                    color = Color(0xFF000000).takeIf { emphasize } ?: look.colors.fieldForeground,
                                )
                            }
                        }
                    }
                }
                JScrollBar(
                    value = scrollState.value,
                    onValueChange = { value -> scope.launch { scrollState.scrollTo(value) } },
                    modifier = Modifier.fillMaxHeight().width(17.dp),
                    max = scrollState.maxValue.coerceAtLeast(1),
                    extent = (scrollState.maxValue / 4).coerceAtLeast(0),
                )
            }
            HintText("The custom scroll bar shares the viewport model: value, extent and maximum drive the thumb size.")
        }
        OutputBox("Range: ${scrollState.value}..${scrollState.maxValue}  highlighted=${if (highlight) items.count { it == "Swing" } else 0}")
    }
}

// ---------------------------------------------------------------------------
// 4. BreadcrumbList
// ---------------------------------------------------------------------------

@Composable
fun BreadcrumbListTip() {
    val root = remember {
        JTreeNode(
            "root",
            listOf(
                JTreeNode("Colors", listOf(JTreeNode("blue"), JTreeNode("red"), JTreeNode("green"))),
                JTreeNode("Sports", listOf(JTreeNode("soccer"), JTreeNode("hockey"))),
            ),
        )
    }
    val path = listOf(root, root.children.first(), root.children.first().children.first())
    var selected by remember { mutableIntStateOf(path.lastIndex) }
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("Breadcrumb list") {
            DemoRow(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                path.forEachIndexed { index, part ->
                    if (index > 0) JLabel("›", color = look.colors.disabledForeground)
                    val active = index == selected
                    Box(
                        Modifier
                            .clip(RoundedCornerShape(3.dp))
                            .background(if (active) look.colors.selectionBackground else look.colors.buttonBackground)
                            .border(1.dp, look.colors.buttonBorder, RoundedCornerShape(3.dp))
                            .clickable { selected = index }
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                    ) {
                        JLabel(
                            part.label,
                            fontSize = 11.sp,
                            fontWeight = if (active) FontWeight.Bold else null,
                            color = if (active) look.colors.selectionForeground else look.colors.foreground,
                        )
                    }
                }
            }
            JTree(
                root = root,
                modifier = Modifier.fillMaxWidth().height(160.dp),
                selected = path[selected],
            )
            HintText("Each crumb is a toggle in a button group; clicking one selects that prefix of the tree path.")
        }
        OutputBox("Path: " + path.take(selected + 1).joinToString(" / ") { it.label })
    }
}

// ---------------------------------------------------------------------------
// 5. BrowserLauncher
// ---------------------------------------------------------------------------

@Composable
fun BrowserLauncherTip() {
    var log by remember { mutableStateOf("Click the HTML link or the launch button.") }
    var launches by remember { mutableIntStateOf(0) }
    val site = "https://ateraimemo.com/"
    ScrollableExample {
        DemoSection("BrowserLauncher.openUrl(...)") {
            JEditorPane(
                text = "<html><a href='$site'>$site</a></html>",
                modifier = Modifier.fillMaxWidth(),
                contentType = JEditorContentType.Html,
                onHyperlinkActivated = { url ->
                    launches += 1
                    log = "HyperlinkEvent: ACTIVATED\nopenUrl(\"$url\") recorded (no native browser in commonMain)"
                },
            )
            JButton("Launch site", {
                launches += 1
                log = "openUrl(\"$site\") recorded (launcher request #$launches)"
            })
            HintText("The KMP implementation records launcher requests instead of spawning a platform browser process.")
        }
        OutputBox(log)
    }
}

// ---------------------------------------------------------------------------
// 6. ButtonBackgroundColor
// ---------------------------------------------------------------------------

@Composable
fun ButtonBackgroundColorTip() {
    var clicks by remember { mutableIntStateOf(0) }
    val bg1 = Color(0xAEFF3200)
    val bg2 = Color(0xFF7D1F00)
    ScrollableExample {
        DemoSection("Button background") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
            ) {
                JButton("Default", { clicks += 1 })
                TipColorButton("setBackground", bg1, bg1.copy(alpha = 1f), { clicks += 1 }, contentColor = Color.White)
                TipColorButton("override paint", bg2, bg1, { clicks += 1 }, contentColor = Color.White)
                TipColorButton("setIcon + pressedIcon", Color(0xCCFF6A00), Color(0xFFFFC400), {
                    clicks += 1
                }, borderVisible = false, contentColor = Color.Black)
            }
            HintText("Four buttons show a default button, a translucent background, a pressed repaint and a borderless icon-like background.")
        }
        OutputBox("Button clicks: $clicks")
    }
}

// ---------------------------------------------------------------------------
// 7. ButtonDisabledHtmlText
// ---------------------------------------------------------------------------

@Composable
fun ButtonDisabledHtmlTextTip() {
    var enabled by remember { mutableStateOf(true) }
    var clicks by remember { mutableIntStateOf(0) }
    ScrollableExample {
        DemoSection("Disabled HTML text") {
            JCheckBox("setEnabled", enabled, { enabled = it })
            DemoRow {
                JButton("Default HTML button", { clicks += 1 }, enabled = enabled)
                TipHtmlButton(enabled) { clicks += 1 }
                JLabel(if (enabled) "enabled" else "disabled")
            }
            HintText("The custom button keeps its blue HTML span while enabled and repaints the disabled text in red at 25% opacity.")
        }
        OutputBox("Clicks: $clicks   enabled=$enabled")
    }
}

// ---------------------------------------------------------------------------
// 8. ButtonGroupFocusTraversalPolicy
// ---------------------------------------------------------------------------

@Composable
fun ButtonGroupFocusTraversalPolicyTip() {
    val options = listOf("aaa", "bbb", "ccc", "ddd", "eee")
    var group1 by remember { mutableStateOf("ccc") }
    var group2 by remember { mutableStateOf("ccc") }
    var note by remember { mutableStateOf("Use the keyboard or the buttons; each group keeps a single selection.") }
    ScrollableExample {
        DemoSection("Default") {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                options.forEach { option ->
                    JRadioButton(option, group1 == option, { if (it) group1 = option })
                }
            }
        }
        DemoSection("FocusTraversalPolicy") {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                options.forEach { option ->
                    JRadioButton(option, group2 == option, { if (it) group2 = option })
                }
            }
        }
        DemoRow {
            JButton("clear selection", {
                group1 = ""
                group2 = ""
                note = "Both button groups cleared."
            })
            JButton("Report default component", {
                note = "Default component: ${group2.ifEmpty { "(none)" }}"
            })
        }
        HintText("The second group is a focus-traversal-policy provider whose default component is the selected radio button.")
        OutputBox("Default: ${group1.ifEmpty { "(none)" }}   Policy: ${group2.ifEmpty { "(none)" }}\n$note")
    }
}

// ---------------------------------------------------------------------------
// 9. ButtonInComboEditor
// ---------------------------------------------------------------------------

@Composable
fun ButtonInComboEditorTip() {
    val sites = listOf(
        "https://ateraimemo.com/",
        "https://ateraimemo.com/Swing.html",
        "https://github.com/aterai/java-swing-tips",
        "https://java-swing-tips.blogspot.com/",
        "http://www.example.com/",
    )
    var index by remember { mutableIntStateOf(0) }
    var text by remember { mutableStateOf(sites.first()) }
    var log by remember { mutableStateOf("Choose a site or type a URL in the combo editor.") }
    ScrollableExample {
        DemoSection("setEditable(true)") {
            JComboBox(
                items = sites,
                selectedIndex = index,
                onSelectedIndexChange = {
                    index = it
                    text = sites.getOrElse(it) { text }
                },
                modifier = Modifier.fillMaxWidth(),
                editable = true,
                text = text,
                onTextChange = { text = it },
            )
            DemoRow {
                JButton("Validate editor text", {
                    log = if (text.contains("://")) "Valid URL: $text" else "Not a URL: $text"
                })
                JButton("Reset", {
                    index = 0
                    text = sites.first()
                    log = "Editor reset to the first site."
                })
            }
            HintText("The editable combo cell combines an icon-bearing site entry with text editing; the button validates the editor value.")
        }
        OutputBox(log)
    }
}

// ---------------------------------------------------------------------------
// 10. ButtonInTableHeader
// ---------------------------------------------------------------------------

@Composable
fun ButtonInTableHeaderTip() {
    val columns = listOf("Boolean", "Integer", "String")
    val baseRows = listOf(
        listOf("true", "1", "BBB"),
        listOf("false", "12", "AAA"),
        listOf("true", "2", "DDD"),
        listOf("false", "5", "CCC"),
        listOf("true", "3", "EEE"),
    )
    var sortColumn by remember { mutableIntStateOf(-1) }
    var ascending by remember { mutableStateOf(true) }
    var popupColumn by remember { mutableIntStateOf(-1) }
    var selectedRow by remember { mutableStateOf<List<String>?>(baseRows.first()) }
    val rows = remember(sortColumn, ascending) {
        if (sortColumn < 0) {
            baseRows
        } else {
            val comparator = Comparator<List<String>> { a, b ->
                val left = a[sortColumn]
                val right = b[sortColumn]
                val li = left.toIntOrNull()
                val ri = right.toIntOrNull()
                if (li != null && ri != null) li.compareTo(ri) else left.compareTo(right)
            }
            if (ascending) baseRows.sortedWith(comparator) else baseRows.sortedWith(comparator.reversed())
        }
    }
    ScrollableExample {
        DemoSection("Buttons in a table header") {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                columns.forEachIndexed { columnIndex, title ->
                    Box {
                        JButton(
                            text = "$title ▾",
                            onClick = { popupColumn = if (popupColumn == columnIndex) -1 else columnIndex },
                            minWidth = 105.dp,
                        )
                        JPopupMenu(
                            entries = listOf(
                                JMenuItemModel.Action("Sort ascending", {
                                    sortColumn = columnIndex
                                    ascending = true
                                    popupColumn = -1
                                }),
                                JMenuItemModel.Action("Sort descending", {
                                    sortColumn = columnIndex
                                    ascending = false
                                    popupColumn = -1
                                }),
                                JMenuItemModel.Separator,
                                JMenuItemModel.Action("Clear sort", {
                                    sortColumn = -1
                                    popupColumn = -1
                                }),
                            ),
                            visible = popupColumn == columnIndex,
                            onDismissRequest = { popupColumn = -1 },
                            offset = IntOffset(0, 28),
                            minWidth = 150.dp,
                        )
                    }
                }
            }
            JScrollPane(Modifier.fillMaxWidth().height(180.dp), border = null) {
                JTable(
                    columns = columns.map { JTableColumn(it, width = 105.dp) },
                    rows = rows,
                    selectedRow = rows.indexOf(selectedRow).takeIf { it >= 0 },
                    onSelectedRowChange = { index -> selectedRow = index?.let(rows::get) },
                )
            }
            HintText("Header buttons open a popup with sort actions, replacing the table's default click-to-sort header.")
        }
        OutputBox("Sort: ${if (sortColumn < 0) "(none)" else columns[sortColumn] + if (ascending) " ↑" else " ↓"}")
    }
}

// ---------------------------------------------------------------------------
// 11. ButtonTableHeaderRenderer
// ---------------------------------------------------------------------------

@Composable
fun ButtonTableHeaderRendererTip() {
    val columns = listOf("String", "Integer", "Boolean")
    val source = listOf(
        listOf("aaa", "12", "true"),
        listOf("bbb", "5", "false"),
        listOf("CCC", "92", "true"),
        listOf("DDD", "0", "false"),
    )
    var sortColumn by remember { mutableIntStateOf(0) }
    var ascending by remember { mutableStateOf(true) }
    val sorted = remember(sortColumn, ascending) {
        val comparator = Comparator<List<String>> { a, b ->
            val left = a[sortColumn]
            val right = b[sortColumn]
            val li = left.toIntOrNull()
            val ri = right.toIntOrNull()
            if (li != null && ri != null) li.compareTo(ri) else left.compareTo(right)
        }
        if (ascending) source.sortedWith(comparator) else source.sortedWith(comparator.reversed())
    }
    var selectedRow by remember { mutableStateOf<List<String>?>(sorted.first()) }
    ScrollableExample {
        DemoSection("Button table header renderer") {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                columns.forEachIndexed { index, title ->
                    val active = index == sortColumn
                    JToggleButton(
                        text = title + if (active) (if (ascending) " ▲" else " ▼") else "",
                        selected = active,
                        onSelectedChange = {
                            if (active) ascending = !ascending else {
                                sortColumn = index
                                ascending = true
                            }
                        },
                        modifier = Modifier.weight(1f),
                        minWidth = 0.dp,
                    )
                }
            }
            JScrollPane(Modifier.fillMaxWidth().height(180.dp), border = null) {
                JTable(
                    columns = columns.map { JTableColumn(it) },
                    rows = sorted,
                    selectedRow = sorted.indexOf(selectedRow).takeIf { it >= 0 },
                    onSelectedRowChange = { index -> selectedRow = index?.let(sorted::get) },
                )
            }
            HintText("Toggle buttons act as header renderers: clicking the active header flips the sort direction.")
        }
        OutputBox("Sorted by ${columns[sortColumn]} (${if (ascending) "ascending" else "descending"})")
    }
}

// ---------------------------------------------------------------------------
// 12. ButtonToolBarBorder
// ---------------------------------------------------------------------------

@Composable
fun ButtonToolBarBorderTip() {
    val look = LocalSwingLookAndFeel.current
    var selected by remember { mutableIntStateOf(3) }
    var clicks by remember { mutableIntStateOf(0) }
    ScrollableExample {
        DemoSection("Tool bar button borders") {
            JToolBar(Modifier.fillMaxWidth()) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    JToggleButton("Tg1", selected == 0, { if (it) selected = 0 }, enabled = false)
                    JToggleButton("Tg2", selected == 1, { if (it) selected = 1 })
                    JToggleButton("Tg3", selected == 2, { if (it) selected = 2 }, toolTipText = "custom border")
                    JToggleButton("Tg4", selected == 3, { if (it) selected = 3 })
                    JToggleButton("Tg5", selected == 4, { if (it) selected = 4 })
                    JButton("Button", { clicks += 1 })
                }
            }
            HintText("In a toolbar, non-rollover buttons use Button.toolBarBorderBackground; disabled buttons use the disabled colour variant.")
            ColorSwatch(Color(0xFFFF0000), Modifier.width(120.dp).height(14.dp))
            JLabel("disabled toolbar border background", fontSize = 10.sp, color = look.colors.disabledForeground)
        }
        OutputBox("Selected toggle: Tg${selected + 1}   Button clicks: $clicks")
    }
}

// ---------------------------------------------------------------------------
// 13. ButtonsInMenuItem
// ---------------------------------------------------------------------------

@Composable
fun ButtonsInMenuItemTip() {
    var buffer by remember { mutableStateOf("Select this text, then Cut or Copy.") }
    var clipboard by remember { mutableStateOf("") }
    var log by remember { mutableStateOf("Clipboard is empty.") }
    ScrollableExample {
        DemoSection("Buttons in a menu item") {
            JToolBar(Modifier.fillMaxWidth()) {
                Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                    JButton("Cut", {
                        clipboard = buffer
                        buffer = ""
                        log = "Cut: \"$clipboard\""
                    })
                    JButton("Copy", {
                        clipboard = buffer
                        log = "Copy: \"$clipboard\""
                    })
                    JButton("Paste", {
                        buffer += clipboard
                        log = "Paste: \"$clipboard\""
                    })
                    JButton("Clear clipboard", {
                        clipboard = ""
                        log = "Clipboard cleared."
                    })
                }
            }
            JTextArea(buffer, { buffer = it }, Modifier.fillMaxWidth(), rows = 3)
            HintText("The button bar mirrors a JMenuItem containing Cut/Copy/Paste buttons; each button is a real editor action.")
            OutputBox(log)
        }
    }
}

// ---------------------------------------------------------------------------
// 14. CalendarHeatmapList
// ---------------------------------------------------------------------------

@Composable
fun CalendarHeatmapListTip() {
    val year = 2026
    val startMonth = 9
    val startDay = 1
    var hovered by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    fun activity(week: Int, day: Int): Int = ((week * 7 + day) * 13 + week * 3) % 5
    val colors = listOf(
        Color(0xFFEBEDF0),
        Color(0xFFC6E48B),
        Color(0xFF7BC96F),
        Color(0xFF239A3B),
        Color(0xFF196127),
    )
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("Calendar heatmap list") {
            Row {
                Column(Modifier.width(22.dp)) {
                    listOf("", "Mon", "", "Wed", "", "Fri", "").forEach { label ->
                        Box(Modifier.height(15.dp), contentAlignment = Alignment.Center) {
                            JLabel(label, fontSize = 8.sp, color = look.colors.disabledForeground)
                        }
                    }
                }
                val startOffset = (tipDayOfWeek(year, startMonth, startDay) + 6) % 7
                Column {
                    repeat(7) { day ->
                        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            repeat(14) { week ->
                                val index = week * 7 + day - startOffset
                                val value = if (index < 0) 0 else activity(week, day)
                                Box(
                                    Modifier
                                        .size(14.dp)
                                        .background(colors[value])
                                        .clickable {
                                            hovered = week to day
                                        },
                                )
                            }
                        }
                        Spacer(Modifier.height(1.dp))
                    }
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                JLabel("Less", fontSize = 9.sp, color = look.colors.disabledForeground)
                colors.forEach { ColorSwatch(it, Modifier.size(11.dp)) }
                JLabel("More", fontSize = 9.sp, color = look.colors.disabledForeground)
            }
            HintText("14 weeks x 7 days are generated deterministically; each square is a clickable contribution cell.")
        }
        OutputBox(hovered?.let { (week, day) ->
            "Week ${week + 1}, ${if (day == 0) "Sunday" else "day $day"}: activity ${activity(week, day)}"
        } ?: "Click a square to inspect its activity level.")
    }
}

// ---------------------------------------------------------------------------
// 15. CalendarTableWithEventBars
// ---------------------------------------------------------------------------

@Composable
fun CalendarTableWithEventBarsTip() {
    val year = 2026
    val month = 11
    var selectedDay by remember { mutableIntStateOf(6) }
    val events = listOf(
        TipCalendarEvent("Project Meeting", 5, 7, Color(0x996496FF.toInt())),
        TipCalendarEvent("New Employee Training", 6, 12, Color(0x99FFB464.toInt())),
        TipCalendarEvent("Exhibition", 20, 21, Color(0x9996FF96.toInt())),
        TipCalendarEvent("Year-End Processing", 18, 30, Color(0x99FF96C8.toInt())),
        TipCalendarEvent("System Maintenance", 22, 26, Color(0x99C896FF.toInt())),
    )
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("${tipMonthNames[month - 1]} $year — event bars") {
            TipCalendarGrid(
                year = year,
                month = month,
                selectedDay = selectedDay,
                onSelectDay = { selectedDay = it },
                events = events,
            )
            HintText("Overlapping events are painted as coloured bars inside each day cell, mirroring the JLayer event bar painter.")
        }
        DemoSection("Legend") {
            events.forEach { event ->
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    ColorSwatch(event.color, Modifier.width(24.dp).height(12.dp))
                    JLabel(
                        "${event.name} (${event.startDay}-${event.endDay})",
                        fontSize = 10.sp,
                        color = look.colors.foreground,
                    )
                }
            }
        }
        OutputBox(
            "Selected: $year-${month.toString().padStart(2, '0')}-${selectedDay.toString().padStart(2, '0')}\n" +
                events.filter { selectedDay in it.startDay..it.endDay }.joinToString { it.name }.ifEmpty { "No events" },
        )
    }
}

// ---------------------------------------------------------------------------
// 16. CalendarViewList
// ---------------------------------------------------------------------------

@Composable
fun CalendarViewListTip() {
    var year by remember { mutableIntStateOf(2026) }
    var month by remember { mutableIntStateOf(11) }
    var selectedDay by remember { mutableIntStateOf(1) }
    var rangeStart by remember { mutableStateOf<Int?>(null) }
    var rangeEnd by remember { mutableStateOf<Int?>(null) }
    fun moveMonth(delta: Int) {
        var y = year
        var m = month + delta
        if (m < 1) {
            m = 12
            y -= 1
        } else if (m > 12) {
            m = 1
            y += 1
        }
        year = y
        month = m
        selectedDay = 1
        rangeStart = null
        rangeEnd = null
    }
    ScrollableExample {
        DemoSection("Calendar view list") {
            DemoRow {
                JButton("<", { moveMonth(-1) }, minWidth = 40.dp)
                JLabel("$year / ${month.toString().padStart(2, '0')}", fontSize = 13.sp)
                JButton(">", { moveMonth(1) }, minWidth = 40.dp)
                JButton("Set range start", {
                    rangeStart = selectedDay
                    rangeEnd = selectedDay
                })
                JButton("Set range end", {
                    val start = rangeStart ?: selectedDay
                    rangeStart = minOf(start, selectedDay)
                    rangeEnd = maxOf(start, selectedDay)
                })
                JButton("Clear range", {
                    rangeStart = null
                    rangeEnd = null
                })
            }
            TipCalendarGrid(
                year = year,
                month = month,
                selectedDay = selectedDay,
                onSelectDay = { selectedDay = it },
            )
            HintText("Arrow buttons change the month; the list model is rebuilt while the lead selection follows the day.")
        }
        val from = rangeStart
        val to = rangeEnd
        OutputBox(
            if (from != null && to != null) {
                "Selected: $year-${month.toString().padStart(2, '0')}-${selectedDay.toString().padStart(2, '0')}\n" +
                    "Range: day $from .. day $to (${to - from} days)"
            } else {
                "Selected: $year-${month.toString().padStart(2, '0')}-${selectedDay.toString().padStart(2, '0')}"
            },
        )
    }
}

// ---------------------------------------------------------------------------
// 17. CalendarViewTable
// ---------------------------------------------------------------------------

@Composable
fun CalendarViewTableTip() {
    var year by remember { mutableIntStateOf(2026) }
    var month by remember { mutableIntStateOf(11) }
    var selectedDay by remember { mutableIntStateOf(29) }
    val look = LocalSwingLookAndFeel.current
    fun shift(delta: Int) {
        var newMonth = month + delta
        if (newMonth < 1) {
            newMonth = 12
            year -= 1
        } else if (newMonth > 12) {
            newMonth = 1
            year += 1
        }
        month = newMonth
        selectedDay = 1
    }
    ScrollableExample {
        DemoSection("Calendar view table") {
            DemoRow {
                JButton("<", { shift(-1) }, minWidth = 40.dp)
                JLabel("$year / ${month.toString().padStart(2, '0')}", fontSize = 13.sp)
                JButton(">", { shift(1) }, minWidth = 40.dp)
                JLabel("${tipMonthLength(year, month)} days", color = look.colors.disabledForeground)
            }
            TipCalendarGrid(
                year = year,
                month = month,
                selectedDay = selectedDay,
                onSelectDay = { selectedDay = it },
            )
            HintText("The table selection tracks both row and column; the status line shows the selected cell's date.")
        }
        OutputBox("Selected date: $year-${month.toString().padStart(2, '0')}-${selectedDay.toString().padStart(2, '0')}")
    }
}

// ---------------------------------------------------------------------------
// 18. CalendarWithWeekNumbers
// ---------------------------------------------------------------------------

@Composable
fun CalendarWithWeekNumbersTip() {
    var year by remember { mutableIntStateOf(2026) }
    var month by remember { mutableIntStateOf(11) }
    var selectedDay by remember { mutableIntStateOf(1) }
    fun shift(delta: Int) {
        var y = year
        var m = month + delta
        if (m < 1) {
            m = 12
            y -= 1
        } else if (m > 12) {
            m = 1
            y += 1
        }
        year = y
        month = m
        selectedDay = 1
    }
    ScrollableExample {
        DemoSection("Calendar with week numbers") {
            DemoRow {
                JButton("<", { shift(-1) }, minWidth = 40.dp)
                JLabel("${tipMonthNames[month - 1]} $year", fontSize = 13.sp)
                JButton(">", { shift(1) }, minWidth = 40.dp)
            }
            TipCalendarGrid(
                year = year,
                month = month,
                selectedDay = selectedDay,
                onSelectDay = { selectedDay = it },
                showWeekNumbers = true,
            )
            HintText("The row header lists ISO-8601 week numbers for the first visible day of each week row.")
        }
        OutputBox(
            "Selected: $year-${month.toString().padStart(2, '0')}-${selectedDay.toString().padStart(2, '0')}\n" +
                "ISO week: W${tipIsoWeekNumber(year, month, selectedDay)}",
        )
    }
}

// ---------------------------------------------------------------------------
// 19. CancelFilePaneCellEditor
// ---------------------------------------------------------------------------

@Composable
fun CancelFilePaneCellEditorTip() {
    val fileSystem = remember {
        MemoryFileChooserFileSystem(
            homePath = "Documents",
            entries = listOf(
                JFileEntry("Projects", "Documents/Projects", isDirectory = true),
                JFileEntry("Images", "Documents/Images", isDirectory = true),
                JFileEntry("README.md", "Documents/README.md", size = 2840),
                JFileEntry("LICENSE", "Documents/LICENSE", size = 1068),
                JFileEntry("Main.kt", "Documents/Projects/Main.kt", size = 1280),
                JFileEntry("logo.png", "Documents/Images/logo.png", size = 24780),
            ),
        )
    }
    var visible by remember { mutableStateOf(false) }
    var cancelOnResize by remember { mutableStateOf(true) }
    var log by remember { mutableStateOf("No file selected.") }
    ScrollableExample {
        DemoSection("Cancel file pane cell editor") {
            JCheckBox("Cancel editing when the chooser resizes", cancelOnResize, { cancelOnResize = it })
            DemoRow {
                JButton("Default chooser", {
                    visible = true
                    log = "Opened a default JFileChooser (no resize listener)."
                })
                JButton("Chooser + ComponentListener", {
                    visible = true
                    log = if (cancelOnResize) {
                        "Opened a chooser that cancels the file-pane cell editor on resize."
                    } else {
                        "Opened a chooser without the resize cancellation listener."
                    }
                })
            }
            HintText("The KMP file chooser does not keep a pending cell editor alive, so resize cancellation is reported instead of leaving a stale editor.")
        }
        OutputBox(log)
    }
    JFileChooser(
        visible = visible,
        fileSystem = fileSystem,
        onDismissRequest = { visible = false },
        onApprove = { entries ->
            visible = false
            log = entries.firstOrNull()?.path ?: "No file selected."
        },
        title = "Open File",
        mode = JFileChooserMode.Open,
    )
}

// ---------------------------------------------------------------------------
// 20. CardLayoutTabbedPane
// ---------------------------------------------------------------------------

@Composable
private fun TipRadioTabs(
    titles: List<String>,
    selected: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    content: @Composable (Int) -> Unit,
) {
    val look = LocalSwingLookAndFeel.current
    Column(modifier.fillMaxWidth()) {
        Row(
            Modifier
                .fillMaxWidth()
                .background(look.colors.tabBackground)
                .padding(3.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            titles.forEachIndexed { index, title ->
                JRadioButton(
                    text = title,
                    selected = index == selected,
                    onSelectedChange = { if (it) onSelect(index) },
                )
            }
        }
        Box(
            Modifier
                .fillMaxWidth()
                .height(92.dp)
                .background(look.colors.panelBackground)
                .border(1.dp, look.colors.tabBorder),
        ) {
            content(selected)
        }
    }
}

@Composable
fun CardLayoutTabbedPaneTip() {
    var selected1 by remember { mutableIntStateOf(0) }
    var selected2 by remember { mutableIntStateOf(0) }
    var buttonClicks by remember { mutableIntStateOf(0) }
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("CardLayout + JRadioButton (windows like)") {
            TipRadioTabs(
                titles = listOf("1111", "5555", "6666", "7777", "8888"),
                selected = selected1,
                onSelect = { selected1 = it },
            ) { index ->
                Box(Modifier.fillMaxSize().padding(8.dp), contentAlignment = Alignment.TopStart) {
                    when (index) {
                        0 -> JLabel("default card (JTabbedPane)", color = look.colors.foreground)
                        1 -> JTree(
                            root = remember { JTreeNode("root", listOf(JTreeNode("Colors"), JTreeNode("Sports"))) },
                            modifier = Modifier.fillMaxWidth(),
                        )
                        2 -> JLabel("JLabel 3", color = look.colors.foreground)
                        3 -> JLabel("JLabel 4", color = look.colors.foreground)
                        else -> JButton("JButton 2", { buttonClicks += 1 })
                    }
                }
            }
        }
        DemoSection("CardLayout + JRadioButton (opera like)") {
            TipRadioTabs(
                titles = listOf("9999", "000000000", "1111", "222"),
                selected = selected2,
                onSelect = { selected2 = it },
            ) { index ->
                Box(Modifier.fillMaxSize().padding(8.dp), contentAlignment = Alignment.TopStart) {
                    when (index) {
                        0 -> JTree(
                            root = remember { JTreeNode("root", listOf(JTreeNode("blue"), JTreeNode("red"))) },
                            modifier = Modifier.fillMaxWidth(),
                        )
                        1 -> JLabel("JLabel 5", color = look.colors.foreground)
                        2 -> JLabel("JLabel 6", color = look.colors.foreground)
                        else -> JButton("JButton 3", { buttonClicks += 1 })
                    }
                }
            }
        }
        HintText("A ButtonGroup of radio buttons is painted like tab headers while a CardLayout-like switch swaps the content.")
        OutputBox("Windows-like: ${selected1 + 1}   Opera-like: ${selected2 + 1}   card button clicks: $buttonClicks")
    }
}

// ---------------------------------------------------------------------------
// 21. CaretSelectionHighlight
// ---------------------------------------------------------------------------

@Composable
private fun TipSelectionField(
    value: TextFieldValue,
    onValueChange: (TextFieldValue) -> Unit,
    modifier: Modifier = Modifier,
    readOnly: Boolean = false,
) {
    val look = LocalSwingLookAndFeel.current
    val style = TextStyle(
        color = look.colors.fieldForeground,
        fontSize = look.metrics.fontSize,
        fontFamily = look.metrics.fontFamily,
    )
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier
            .fillMaxWidth()
            .background(look.colors.fieldBackground)
            .border(1.dp, look.colors.fieldBorder)
            .padding(6.dp),
        readOnly = readOnly,
        textStyle = style,
        singleLine = false,
        cursorBrush = SolidColor(look.colors.fieldForeground),
    )
}

@Composable
fun CaretSelectionHighlightTip() {
    val sample = "aaa\nbbbbbb\ncccccccccccc\n"
    var showSelection by remember { mutableStateOf(true) }
    var defaultValue by remember {
        mutableStateOf(TextFieldValue(sample, TextRange(0, sample.length)))
    }
    var focusValue by remember {
        mutableStateOf(TextFieldValue(sample, TextRange(0, sample.length)))
    }
    fun applySelection(visible: Boolean) {
        defaultValue = defaultValue.copy(
            selection = if (visible) TextRange(0, defaultValue.text.length) else TextRange(0),
        )
        focusValue = focusValue.copy(
            selection = if (visible) TextRange(0, focusValue.text.length) else TextRange(0),
        )
    }
    ScrollableExample {
        DemoSection("Selection highlight") {
            JCheckBox("setSelectionVisible(true)", showSelection, {
                showSelection = it
                applySelection(it)
            })
            LabeledRow("DefaultCaret") {
                TipSelectionField(defaultValue, { defaultValue = it }, Modifier.weight(1f), readOnly = true)
            }
            LabeledRow("FocusCaret") {
                TipSelectionField(focusValue, { focusVal ->
                    focusValue = focusVal
                }, Modifier.weight(1f), readOnly = true)
            }
            HintText("Both fields start with the whole document selected; the checkbox collapses or restores the selection range.")
        }
        OutputBox(
            "Default selection: ${defaultValue.selection.start}..${defaultValue.selection.end}\n" +
                "Focus selection: ${focusValue.selection.start}..${focusValue.selection.end}",
        )
    }
}

// ---------------------------------------------------------------------------
// 22. CaretUpdatePolicy
// ---------------------------------------------------------------------------

@Composable
private fun TipPolicyColumn(
    title: String,
    lines: List<String>,
    scrollState: androidx.compose.foundation.ScrollState,
    modifier: Modifier = Modifier,
) {
    val look = LocalSwingLookAndFeel.current
    Column(modifier) {
        JLabel(title, fontSize = 9.sp, color = look.colors.disabledForeground)
        Box(
            Modifier
                .fillMaxWidth()
                .height(130.dp)
                .background(look.colors.fieldBackground)
                .border(1.dp, look.colors.fieldBorder)
                .verticalScroll(scrollState)
                .padding(4.dp),
        ) {
            Column {
                lines.forEach { line ->
                    JLabel(line, fontSize = 9.sp, fontWeight = null, color = look.colors.fieldForeground)
                }
            }
        }
    }
}

@Composable
fun CaretUpdatePolicyTip() {
    var running by remember { mutableStateOf(false) }
    var onEdt by remember { mutableStateOf(true) }
    var tick by remember { mutableIntStateOf(10) }
    var logs by remember { mutableStateOf(List(3) { (0 until 10).map { it.toString() } }) }
    val updateWhenOnEdt = rememberScrollState()
    val alwaysUpdate = rememberScrollState()
    val neverUpdate = rememberScrollState()
    LaunchedEffect(running) {
        while (running) {
            delay(650)
            if (!running) break
            tick += 1
            logs = logs.map { lines -> lines + tick.toString() }
        }
    }
    LaunchedEffect(logs) {
        if (running) {
            if (onEdt) updateWhenOnEdt.scrollTo(updateWhenOnEdt.maxValue)
            alwaysUpdate.scrollTo(alwaysUpdate.maxValue)
        }
    }
    ScrollableExample {
        DemoSection("Caret update policy") {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                TipPolicyColumn("UPDATE_WHEN_ON_EDT", logs[0], updateWhenOnEdt, Modifier.weight(1f))
                TipPolicyColumn("ALWAYS_UPDATE", logs[1], alwaysUpdate, Modifier.weight(1f))
                TipPolicyColumn("NEVER_UPDATE", logs[2], neverUpdate, Modifier.weight(1f))
            }
            DemoRow {
                JCheckBox("on EDT", onEdt, { onEdt = it })
                JButton("Start", { running = true }, enabled = !running)
                JButton("Stop", { running = false }, enabled = running)
            }
            HintText("Appended lines auto-scroll only in the policy columns that permit it; NEVER_UPDATE leaves the viewport still.")
        }
        OutputBox("Running: $running   appended: ${tick - 10} lines   EDT publish: $onEdt")
    }
}

// ---------------------------------------------------------------------------
// 23. CaretWidth
// ---------------------------------------------------------------------------

@Composable
fun CaretWidthTip() {
    val look = LocalSwingLookAndFeel.current
    var caretWidth by remember { mutableIntStateOf(4) }
    var caretRatio by remember { mutableIntStateOf(40) }
    var fieldText by remember { mutableStateOf("Caret.width: 2") }
    ScrollableExample {
        DemoSection("Caret width") {
            LabeledRow("Caret.width") {
                JSpinner(caretWidth, { caretWidth = it }, min = 1, max = 10, modifier = Modifier.width(80.dp))
                Box(Modifier.width(120.dp).height(24.dp).background(look.colors.fieldBackground), contentAlignment = Alignment.CenterStart) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        JLabel("text", fontSize = 14.sp)
                        Box(
                            Modifier
                                .width(caretWidth.dp)
                                .height(20.dp)
                                .background(look.colors.fieldForeground),
                        )
                    }
                }
            }
            LabeledRow("caretAspectRatio") {
                JSliderRatio(value = caretRatio, onValueChange = { caretRatio = it })
                Box(Modifier.width(120.dp).height(24.dp).background(look.colors.fieldBackground), contentAlignment = Alignment.CenterStart) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        JLabel("text", fontSize = 14.sp)
                        Box(
                            Modifier
                                .width((14 * caretRatio / 100f).dp)
                                .height(20.dp)
                                .background(look.colors.fieldForeground),
                        )
                    }
                }
            }
            BasicTextField(
                value = fieldText,
                onValueChange = { fieldText = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .background(look.colors.fieldBackground)
                    .border(1.dp, look.colors.fieldBorder)
                    .padding(6.dp),
                textStyle = TextStyle(color = Color(0xFFE04B4B), fontSize = 16.sp),
                singleLine = true,
                cursorBrush = SolidColor(Color(0xFFE04B4B)),
            )
            HintText("BasicTextField exposes the caret brush but not its width; the sliders preview the width/aspect-ratio properties.")
        }
        OutputBox("caretWidth=${caretWidth}px   caretAspectRatio=${caretRatio / 100}.${caretRatio % 100}")
    }
}

@Composable
private fun JSliderRatio(value: Int, onValueChange: (Int) -> Unit) {
    cn.enaium.swing.components.JSlider(
        value = value,
        onValueChange = onValueChange,
        min = 10,
        max = 100,
        modifier = Modifier.width(110.dp),
    )
}

// ---------------------------------------------------------------------------
// 24. Cascader
// ---------------------------------------------------------------------------

@Composable
fun CascaderTip() {
    val data: Map<String, Map<String, List<String>>> = mapOf(
        "Japan" to mapOf(
            "Tokyo" to listOf("Chiyoda", "Chuo", "Minato", "Shinjuku", "Shibuya"),
            "Osaka" to listOf("Kita", "Chuo", "Naniwa"),
            "Kyoto" to listOf("Kamigyo", "Nakagyo", "Shimogyo"),
            "Hokkaido" to listOf("Sapporo", "Hakodate"),
        ),
        "USA" to mapOf(
            "California" to listOf("Los Angeles", "San Francisco", "San Diego"),
            "New York" to listOf("New York City", "Buffalo"),
            "Texas" to listOf("Houston", "Austin"),
        ),
        "UK" to mapOf(
            "England" to listOf("London", "Manchester"),
            "Scotland" to listOf("Edinburgh", "Glasgow"),
        ),
    )
    val countries = data.keys.toList()
    var country by remember { mutableIntStateOf(0) }
    var state by remember { mutableIntStateOf(0) }
    var city by remember { mutableIntStateOf(0) }
    var logSelections by remember { mutableStateOf(true) }
    var log by remember { mutableStateOf(listOf("Japan / Tokyo / Chiyoda")) }
    val states = data.getValue(countries[country]).keys.toList()
    val cities = data.getValue(countries[country]).getValue(states[state.coerceIn(states.indices)])
    fun append(path: String) {
        if (logSelections) log = (log + path).takeLast(4)
    }
    ScrollableExample {
        DemoSection("Cascader (expand on click)") {
            DemoRow {
                JComboBox(countries, country, {
                    country = it
                    state = 0
                    city = 0
                    append(countries[it] + " / " + data.getValue(countries[it]).keys.first())
                }, Modifier.width(120.dp))
                JComboBox(states, state, {
                    state = it
                    city = 0
                    append("${countries[country]} / ${states[it]}")
                }, Modifier.width(140.dp))
                JComboBox(cities, city, {
                    city = it
                    append("${countries[country]} / ${states[state]} / ${cities[it]}")
                }, Modifier.width(140.dp))
            }
            JCheckBox("Append selection to log", logSelections, { logSelections = it })
            HintText("Each combo filters the next level from a slash-separated tree model, mirroring the cascader popup.")
        }
        OutputBox("Selected: ${countries[country]} / ${states[state]} / ${cities[city]}\nLog:\n" + log.joinToString("\n"))
    }
}

// ---------------------------------------------------------------------------
// 25. CellEditor
// ---------------------------------------------------------------------------

@Composable
fun CellEditorTip() {
    val columns = listOf("No.", "Name", "Comment")
    var rows by remember {
        mutableStateOf(
            List(6) { index ->
                listOf(index.toString(), "Name ${"abcdef".get(index)}", if (index % 2 == 0) "comment..." else "Test")
            },
        )
    }
    var modelEditable by remember { mutableStateOf(true) }
    var defaultEditor by remember { mutableStateOf(true) }
    var tableEnabled by remember { mutableStateOf(true) }
    var selectedRow by remember { mutableStateOf<Int?>(0) }
    var lastEdit by remember { mutableStateOf("(none)") }
    val editable = modelEditable && defaultEditor && tableEnabled
    ScrollableExample {
        DemoSection("Cell editor enabling") {
            JCheckBox("isCellEditable returns false", !modelEditable, { modelEditable = !it })
            JCheckBox("setDefaultEditor(Object.class, null)", !defaultEditor, { defaultEditor = !it })
            JCheckBox("setEnabled(false)", !tableEnabled, { tableEnabled = !it })
            Box(Modifier.fillMaxWidth().alpha(if (tableEnabled) 1f else 0.5f)) {
                JScrollPane(Modifier.fillMaxWidth().height(190.dp), border = null) {
                    JTable(
                        columns = columns.map { JTableColumn(it) },
                        rows = rows,
                        selectedRow = selectedRow,
                        onSelectedRowChange = { selectedRow = it },
                        editableCells = editable,
                        onCellEdit = { row, column, value ->
                            if (row in rows.indices && column in columns.indices) {
                                rows = rows.toMutableList().also { list ->
                                    list[row] = list[row].toMutableList().also { it[column] = value }
                                }
                                lastEdit = "($row, $column) = $value"
                            }
                        },
                    )
                }
            }
            HintText("The KMP table exposes editableCells and onCellEdit rather than per-column editors; the three checks combine into the editable flag.")
        }
        OutputBox("Editable: $editable   last edit: $lastEdit")
    }
}

// ---------------------------------------------------------------------------
// 26. CellEditorBorder
// ---------------------------------------------------------------------------

@Composable
fun CellEditorBorderTip() {
    val columns = listOf("String", "Integer", "Boolean")
    var rows by remember {
        mutableStateOf(
            listOf(
                listOf("aaa", "12", "true"),
                listOf("bbb", "5", "false"),
                listOf("CCC", "92", "true"),
                listOf("DDD", "0", "false"),
            ),
        )
    }
    val borderColors = listOf("Green" to Color(0xFF2E9E5B), "Red" to Color(0xFFE04B4B), "Blue" to Color(0xFF2675BF))
    var numberIndex by remember { mutableIntStateOf(0) }
    var objectIndex by remember { mutableIntStateOf(1) }
    var selectedRow by remember { mutableStateOf<Int?>(0) }
    var lastEdit by remember { mutableStateOf("(none)") }
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("Editor border colours") {
            LabeledRow("Number editor border") {
                JComboBox(borderColors.map { it.first }, numberIndex, { numberIndex = it }, Modifier.width(120.dp))
                ColorSwatch(borderColors[numberIndex].second, Modifier.size(24.dp, 16.dp))
            }
            LabeledRow("Object editor border") {
                JComboBox(borderColors.map { it.first }, objectIndex, { objectIndex = it }, Modifier.width(120.dp))
                ColorSwatch(borderColors[objectIndex].second, Modifier.size(24.dp, 16.dp))
            }
            JScrollPane(Modifier.fillMaxWidth().height(160.dp), border = null) {
                JTable(
                    columns = columns.map { JTableColumn(it) },
                    rows = rows,
                    selectedRow = selectedRow,
                    onSelectedRowChange = { selectedRow = it },
                    editableCells = true,
                    onCellEdit = { row, column, value ->
                        if (row in rows.indices && column in columns.indices) {
                            rows = rows.toMutableList().also { list ->
                                list[row] = list[row].toMutableList().also { it[column] = value }
                            }
                            lastEdit = "($row, $column) = $value"
                        }
                    },
                )
            }
            DemoRow {
                Box(
                    Modifier
                        .width(150.dp)
                        .height(28.dp)
                        .border(2.dp, borderColors[numberIndex].second)
                        .background(look.colors.fieldBackground)
                        .padding(4.dp),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    JLabel("12", fontSize = 11.sp, fontWeight = null)
                }
                Box(
                    Modifier
                        .width(150.dp)
                        .height(28.dp)
                        .border(2.dp, borderColors[objectIndex].second)
                        .background(look.colors.fieldBackground)
                        .padding(4.dp),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    JLabel("echo text", fontSize = 11.sp, fontWeight = null)
                }
            }
            HintText("prepareEditor borders are previewed around representative editors; the table itself edits through onCellEdit.")
        }
        OutputBox("Number: ${borderColors[numberIndex].first}   Object: ${borderColors[objectIndex].first}\nLast edit: $lastEdit")
    }
}

// ---------------------------------------------------------------------------
// 27. CellEditorFocusCycle
// ---------------------------------------------------------------------------

@Composable
fun CellEditorFocusCycleTip() {
    val users = listOf("owner", "group", "other")
    var permissions by remember {
        mutableStateOf(
            listOf(
                listOf(true, true, true),
                listOf(true, false, false),
                listOf(false, false, false),
            ),
        )
    }
    val bits = listOf("r", "w", "x")
    fun permissionText(): String = users.indices.joinToString(" ") { row ->
        bits.indices.joinToString("") { column -> if (permissions[row][column]) bits[column] else "-" }
    }
    ScrollableExample {
        DemoSection("Cell editor focus cycle") {
            Row(Modifier.fillMaxWidth().background(LocalSwingLookAndFeel.current.colors.tableHeaderBackground)) {
                JLabel("user", Modifier.width(100.dp), fontSize = 11.sp)
                bits.forEach { bit ->
                    JLabel(bit, Modifier.width(90.dp), fontSize = 11.sp)
                }
            }
            users.forEachIndexed { row, user ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    JLabel(user, Modifier.width(100.dp), fontSize = 11.sp, fontWeight = null)
                    bits.forEachIndexed { column, bit ->
                        JCheckBox(
                            text = "",
                            checked = permissions[row][column],
                            onCheckedChange = { checked ->
                                permissions = permissions.toMutableList().also { list ->
                                    list[row] = list[row].toMutableList().also { it[column] = checked }
                                }
                            },
                            modifier = Modifier.width(90.dp),
                            toolTipText = "$user $bit",
                        )
                    }
                }
            }
            DemoRow {
                JButton("Grant all", { permissions = List(users.size) { List(bits.size) { true } } })
                JButton("Revoke all", { permissions = List(users.size) { List(bits.size) { false } } })
            }
            HintText("Tab moves through the checkbox editors; the permission bits stay in the row's model after focus leaves.")
        }
        OutputBox("Permissions: ${permissionText()}")
    }
}

// ---------------------------------------------------------------------------
// 28. CellEditorInputVerifier
// ---------------------------------------------------------------------------

@Composable
fun CellEditorInputVerifierTip() {
    var digits by remember { mutableStateOf("123") }
    var rows by remember { mutableStateOf(List(10) { index -> List(4) { index.toString() } }) }
    var selectedRow by remember { mutableStateOf<Int?>(0) }
    var status by remember { mutableStateOf("Type digits only; non-numeric edits are rejected.") }
    ScrollableExample {
        DemoSection("Input verification") {
            LabeledRow("DocumentFilter") {
                JTextField(
                    value = digits,
                    onValueChange = { input ->
                        if (input.isEmpty() || input.all { it.isDigit() }) {
                            digits = input
                            status = "Accepted \"$input\""
                        } else {
                            status = "Rejected \"$input\" (not an integer)"
                        }
                    },
                    modifier = Modifier.width(160.dp),
                )
            }
            LabeledRow("InputVerifier") {
                JTextField(
                    value = digits,
                    onValueChange = { input ->
                        if (input.isNotEmpty() && input.all { it.isDigit() }) {
                            digits = input
                            status = "Verified integer $input"
                        } else {
                            status = "InputVerifier rejected \"$input\""
                        }
                    },
                    modifier = Modifier.width(160.dp),
                )
            }
            JScrollPane(Modifier.fillMaxWidth().height(160.dp), border = null) {
                JTable(
                    columns = listOf("Default", "DocumentFilter", "InputVerifier", "JFormattedTextField").map {
                        JTableColumn(it)
                    },
                    rows = rows,
                    selectedRow = selectedRow,
                    onSelectedRowChange = { selectedRow = it },
                    editableCells = true,
                    onCellEdit = { row, column, value ->
                        if (value.isNotEmpty() && value.all { it.isDigit() }) {
                            rows = rows.toMutableList().also { list ->
                                list[row] = list[row].toMutableList().also { it[column] = value }
                            }
                            status = "Cell ($row, $column) = $value"
                        } else {
                            status = "Cell ($row, $column) rejected \"$value\""
                        }
                    },
                )
            }
            HintText("Invalid edits leave the previous value intact, which is the observable effect of an input verifier rejecting a commit.")
        }
        OutputBox(status)
    }
}

// ---------------------------------------------------------------------------
// 29. CellEditorLayout
// ---------------------------------------------------------------------------

@Composable
fun CellEditorLayoutTip() {
    var cells by remember {
        mutableStateOf(List(4) { row -> List(4) { column -> "($row,$column)" } })
    }
    var alignment by remember { mutableIntStateOf(0) }
    var customBounds by remember { mutableStateOf(false) }
    var editRow by remember { mutableIntStateOf(0) }
    var editColumn by remember { mutableIntStateOf(0) }
    val textAlign = when (alignment) {
        1 -> TextAlign.Center
        2 -> TextAlign.End
        else -> TextAlign.Start
    }
    ScrollableExample {
        DemoSection("Cell editor layout") {
            DemoRow {
                JLabel("Editor alignment")
                JComboBox(listOf("Left", "Center", "Right"), alignment, { alignment = it }, Modifier.width(110.dp))
                JCheckBox("custom bounds", customBounds, { customBounds = it })
            }
            Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                cells.forEachIndexed { row, line ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        line.forEachIndexed { column, value ->
                            Box(Modifier.weight(1f).padding(if (customBounds) 4.dp else 0.dp)) {
                                JTextField(
                                    value = value,
                                    onValueChange = { input ->
                                        cells = cells.toMutableList().also { list ->
                                            list[row] = list[row].toMutableList().also { it[column] = input }
                                        }
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalAlignment = textAlign,
                                )
                            }
                        }
                    }
                }
            }
            DemoRow {
                JLabel("Inspect")
                JSpinner(editRow, { editRow = it }, min = 0, max = 3, modifier = Modifier.width(64.dp))
                JSpinner(editColumn, { editColumn = it }, min = 0, max = 3, modifier = Modifier.width(64.dp))
            }
            HintText("Editors are laid out inside padded or full-cell bounds and honour start/center/end alignment.")
        }
        OutputBox("($editRow, $editColumn) = ${cells[editRow][editColumn]}\nAlignment=${listOf("Left", "Center", "Right")[alignment]}")
    }
}

// ---------------------------------------------------------------------------
// 30. CellEditorPopupMenu
// ---------------------------------------------------------------------------

@Composable
fun CellEditorPopupMenuTip() {
    var rows by remember {
        mutableStateOf(
            listOf(
                listOf("Undo", "Ctrl Z"),
                listOf("Redo", "Ctrl Y"),
                listOf("AAA", "bbb bbb"),
                listOf("CCC", "ddd ddd"),
            ),
        )
    }
    var selectedRow by remember { mutableIntStateOf(0) }
    var column by remember { mutableIntStateOf(0) }
    var editorText by remember { mutableStateOf(rows[selectedRow][column]) }
    var clipboard by remember { mutableStateOf("") }
    var menuOpen by remember { mutableStateOf(false) }
    var log by remember { mutableStateOf("Open the editor popup to copy, paste or clear.") }
    fun commit() {
        rows = rows.toMutableList().also { list ->
            list[selectedRow] = list[selectedRow].toMutableList().also { it[column] = editorText }
        }
        log = "Committed \"$editorText\" to ($selectedRow, $column)"
    }
    ScrollableExample {
        DemoSection("Cell editor popup menu") {
            JScrollPane(Modifier.fillMaxWidth().height(140.dp), border = null) {
                JTable(
                    columns = listOf(JTableColumn("String"), JTableColumn("String")),
                    rows = rows,
                    selectedRow = selectedRow,
                    onSelectedRowChange = { selected ->
                        selectedRow = selected ?: selectedRow
                        editorText = rows[selectedRow][column]
                    },
                )
            }
            DemoRow {
                JComboBox(listOf("Column 0", "Column 1"), column, {
                    column = it
                    editorText = rows[selectedRow][column]
                }, Modifier.width(120.dp))
                JButton("Edit selected cell", {
                    editorText = rows[selectedRow][column]
                    log = "Loaded ($selectedRow, $column) into the editor."
                })
                Box {
                    JButton("Editor popup ▾", { menuOpen = !menuOpen })
                    JPopupMenu(
                        entries = listOf(
                            JMenuItemModel.Action("Copy", {
                                clipboard = editorText
                                menuOpen = false
                                log = "Copied \"$clipboard\""
                            }),
                            JMenuItemModel.Action("Paste", {
                                editorText += clipboard
                                menuOpen = false
                                log = "Pasted \"$clipboard\""
                            }),
                            JMenuItemModel.Action("Cut", {
                                clipboard = editorText
                                editorText = ""
                                menuOpen = false
                                log = "Cut \"$clipboard\" from the editor."
                            }),
                            JMenuItemModel.Separator,
                            JMenuItemModel.Action("Clear", {
                                editorText = ""
                                menuOpen = false
                                log = "Editor cleared."
                            }),
                        ),
                        visible = menuOpen,
                        onDismissRequest = { menuOpen = false },
                        offset = IntOffset(0, 28),
                        minWidth = 150.dp,
                    )
                }
                JButton("Commit", { commit() })
            }
            JTextField(editorText, { editorText = it }, Modifier.fillMaxWidth())
            HintText("The text editor owns a real popup menu; copy/paste/clear act on the same editor buffer that Commit writes back.")
            OutputBox(log)
        }
    }
}

// ---------------------------------------------------------------------------
// 31. CellEditorTogglePopup
// ---------------------------------------------------------------------------

@Composable
fun CellEditorTogglePopupTip() {
    val model = listOf("Item 0", "Item 1", "Item 2")
    var selections by remember { mutableStateOf(listOf(0, 0, 2, 0)) }
    var enableSelectedRowOnly by remember { mutableStateOf(true) }
    var selectedRow by remember { mutableIntStateOf(0) }
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("Toggle popup availability") {
            JCheckBox("Enable combo editor only in the selected row", enableSelectedRowOnly, { enableSelectedRowOnly = it })
            Row(Modifier.fillMaxWidth().background(look.colors.tableHeaderBackground)) {
                JLabel("setEnabled", Modifier.weight(1f), fontSize = 11.sp)
                JLabel("Default", Modifier.weight(1f), fontSize = 11.sp)
                JLabel("String", Modifier.weight(1f), fontSize = 11.sp)
            }
            repeat(2) { row ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .background(if (selectedRow == row) look.colors.selectionBackground else look.colors.fieldBackground)
                        .clickable { selectedRow = row }
                        .padding(vertical = 3.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    val enabled = !enableSelectedRowOnly || selectedRow == row
                    JComboBox(
                        items = model,
                        selectedIndex = selections[row * 2],
                        onSelectedIndexChange = { index ->
                            selections = selections.toMutableList().also { it[row * 2] = index }
                        },
                        modifier = Modifier.weight(1f),
                        enabled = enabled,
                    )
                    JComboBox(
                        items = model,
                        selectedIndex = selections[row * 2 + 1],
                        onSelectedIndexChange = { index ->
                            selections = selections.toMutableList().also { it[row * 2 + 1] = index }
                        },
                        modifier = Modifier.weight(1f),
                        enabled = enabled,
                    )
                    Box(Modifier.weight(1f)) {
                        JLabel(if (row == 0) "aaa" else "bbb", fontSize = 11.sp, fontWeight = null)
                    }
                }
            }
            HintText("Selecting a row toggles its combo editors from disabled to enabled, mimicking the AncestorListener toggle.")
        }
        OutputBox(
            "Selected row: $selectedRow\n" +
                "Row 0: ${model[selections[0]]}, ${model[selections[1]]}\n" +
                "Row 1: ${model[selections[2]]}, ${model[selections[3]]}",
        )
    }
}

// ---------------------------------------------------------------------------
// 32. CellHighlight
// ---------------------------------------------------------------------------

@Composable
fun CellHighlightTip() {
    val look = LocalSwingLookAndFeel.current
    val colors = look.colors
    var hoveredCell by remember { mutableStateOf<Pair<Int, Int>?>(null) }
    var selectedCell by remember { mutableStateOf(0 to 0) }
    ScrollableExample {
        DemoSection("Cell highlight") {
            Column(Modifier.fillMaxWidth()) {
                repeat(10) { row ->
                    Row(Modifier.fillMaxWidth()) {
                        repeat(10) { column ->
                            val interaction = remember(row, column) { MutableInteractionSource() }
                            val hovered by interaction.collectIsHoveredAsState()
                            LaunchedEffect(hovered) {
                                if (hovered) hoveredCell = row to column
                            }
                            val inCross = hoveredCell?.let { it.first == row || it.second == column } == true
                            val isHover = hoveredCell == (row to column)
                            val selected = selectedCell == (row to column)
                            Box(
                                Modifier
                                    .weight(1f)
                                    .height(22.dp)
                                    .padding(1.dp)
                                    .background(
                                        when {
                                            selected -> colors.selectionBackground
                                            isHover -> colors.inactiveSelectionBackground
                                            inCross -> colors.inactiveSelectionBackground.copy(alpha = 0.45f)
                                            else -> colors.fieldBackground
                                        },
                                    )
                                    .border(1.dp, colors.tableGrid)
                                    .hoverable(interaction)
                                    .clickable { selectedCell = row to column },
                                contentAlignment = Alignment.Center,
                            ) {
                                JLabel(
                                    "$row,$column",
                                    fontSize = 7.sp,
                                    fontWeight = null,
                                    color = if (selected) colors.selectionForeground else colors.fieldForeground,
                                )
                            }
                        }
                    }
                }
            }
            HintText("Hovering a cell highlights its whole row and column; clicking pins the current cell.")
        }
        OutputBox(
            "Hovered: " + (hoveredCell?.let { "(${it.first}, ${it.second})" } ?: "(none)") +
                "   Selected: (${selectedCell.first}, ${selectedCell.second})",
        )
    }
}

// ---------------------------------------------------------------------------
// 33. CenterFrame
// ---------------------------------------------------------------------------

@Composable
fun CenterFrameTip() {
    var frameX by remember { mutableStateOf(24.dp) }
    var frameY by remember { mutableStateOf(24.dp) }
    var locationText by remember { mutableStateOf("frame at an arbitrary location") }
    val animatedX by animateDpAsState(frameX, label = "frame-x")
    val animatedY by animateDpAsState(frameY, label = "frame-y")
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("Center a frame") {
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                val centerX = (maxWidth - 180.dp) / 2f
                Column {
                    DemoRow {
                        JButton("setLocationRelativeTo(null)", {
                            frameX = centerX
                            frameY = 46.dp
                            locationText = "centered on the screen"
                        })
                        JButton("setLocationRelativeTo(button)", {
                            frameX = centerX
                            frameY = 6.dp
                            locationText = "relative to the clicked button"
                        })
                    }
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                            .background(look.colors.desktopBackground)
                            .border(1.dp, look.colors.border),
                    ) {
                        Box(
                            Modifier
                                .offset(x = animatedX, y = animatedY)
                                .width(180.dp)
                                .height(100.dp)
                                .background(look.colors.panelBackground)
                                .border(1.dp, look.colors.windowBorder),
                        ) {
                            Column {
                                Box(
                                    Modifier
                                        .fillMaxWidth()
                                        .height(22.dp)
                                        .background(look.colors.titleBarBackground)
                                        .padding(horizontal = 6.dp),
                                    contentAlignment = Alignment.CenterStart,
                                ) {
                                    JLabel(
                                        "Test - JFrame",
                                        fontSize = 10.sp,
                                        color = look.colors.titleBarForeground,
                                    )
                                }
                                Box(Modifier.fillMaxSize().padding(8.dp)) {
                                    JLabel("Frame content", fontSize = 11.sp, fontWeight = null)
                                }
                            }
                        }
                    }
                }
            }
            HintText("Buttons reposition the mock frame either at the centre of the desktop or near the invoking button.")
        }
        OutputBox("$locationText — x=${frameX.value.toInt()}dp, y=${frameY.value.toInt()}dp")
    }
}

// ---------------------------------------------------------------------------
// 34. CenterOneTouchButtons
// ---------------------------------------------------------------------------

@Composable
fun CenterOneTouchButtonsTip() {
    var oneTouch by remember { mutableStateOf(true) }
    var divider by remember { mutableStateOf(0.5f) }
    val tableRows = remember { List(8) { row -> listOf(row.toString(), "Value $row", if (row % 2 == 0) "true" else "false") } }
    ScrollableExample {
        DemoSection("Center one-touch buttons") {
            JCheckBox("SplitPane.centerOneTouchButtons", oneTouch, { oneTouch = it })
            JSplitPane(
                first = {
                    JScrollPane(Modifier.fillMaxSize(), border = null) {
                        JTable(
                            columns = listOf(JTableColumn("No."), JTableColumn("Value"), JTableColumn("Flag")),
                            rows = tableRows,
                            selectedRow = null,
                            onSelectedRowChange = {},
                        )
                    }
                },
                second = {
                    JScrollPane(Modifier.fillMaxSize(), border = null) {
                        JTree(
                            root = remember {
                                JTreeNode(
                                    "root",
                                    listOf(
                                        JTreeNode("Colors", listOf(JTreeNode("blue"), JTreeNode("red"))),
                                        JTreeNode("Sports", listOf(JTreeNode("soccer"), JTreeNode("hockey"))),
                                    ),
                                )
                            },
                            modifier = Modifier.fillMaxWidth(),
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth().height(220.dp),
                orientation = SwingOrientation.Horizontal,
                dividerLocation = divider,
                onDividerLocationChange = { divider = it },
                oneTouchExpandable = oneTouch,
            )
            HintText("The checkbox enables the split pane's one-touch expand/collapse arrows at the divider centre.")
        }
        OutputBox("oneTouchExpandable=$oneTouch   divider=${(divider * 100).toInt()}%")
    }
}

// ---------------------------------------------------------------------------
// 35. CenteredMultiRowCellEditor
// ---------------------------------------------------------------------------

@Composable
fun CenteredMultiRowCellEditorTip() {
    val palette = listOf(
        "red" to Color(0xFFE04B4B),
        "green" to Color(0xFF2E9E5B),
        "blue" to Color(0xFF2675BF),
        "cyan" to Color(0xFF2AA7A7),
        "magenta" to Color(0xFFB048B0),
        "orange" to Color(0xFFE08A2E),
        "yellow" to Color(0xFFD4B106),
        "black" to Color(0xFF222222),
    )
    var items by remember { mutableStateOf(palette.map { it.first }) }
    var selected by remember { mutableIntStateOf(0) }
    var editorText by remember { mutableStateOf(items[0]) }
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("Centered multi-row cell editor") {
            JScrollPane(Modifier.fillMaxWidth().height(150.dp), border = null) {
                JList(
                    items = items,
                    selectedIndices = setOf(selected),
                    onSelectionChange = { indices ->
                        indices.firstOrNull()?.let { index ->
                            selected = index
                            editorText = items[index]
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    cell = { index, item ->
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            ColorSwatch(palette[index].second, Modifier.size(12.dp))
                            JLabel(item, fontSize = 11.sp, fontWeight = null)
                        }
                    },
                )
            }
            BasicTextField(
                value = editorText,
                onValueChange = { editorText = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(76.dp)
                    .background(look.colors.fieldBackground)
                    .border(1.dp, look.colors.fieldBorder)
                    .padding(6.dp),
                textStyle = TextStyle(
                    color = look.colors.fieldForeground,
                    fontSize = 11.sp,
                    textAlign = TextAlign.Center,
                ),
                singleLine = false,
                cursorBrush = SolidColor(look.colors.fieldForeground),
            )
            DemoRow {
                JButton("Apply", {
                    items = items.toMutableList().also { it[selected] = editorText }
                })
                JButton("Reload", { editorText = items[selected] })
            }
            HintText("The selected list cell opens a centred multi-row editor; Apply writes the text back to the list model.")
        }
        OutputBox("Selected: ${items.getOrElse(selected) { "" }}\nEditor: ${editorText.replace("\n", " \\n ")}")
    }
}

// ---------------------------------------------------------------------------
// 36. ChangeScrollBarWidthOnHover
// ---------------------------------------------------------------------------

@Composable
private fun TipHoverScrollBar(
    scrollState: androidx.compose.foundation.ScrollState,
    modifier: Modifier = Modifier,
) {
    val look = LocalSwingLookAndFeel.current
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    val barWidth by animateDpAsState(if (hovered) 22.dp else 8.dp, label = "scrollbar-width")
    var trackHeight by remember { mutableIntStateOf(0) }
    val scope = rememberCoroutineScope()
    Box(
        modifier = modifier
            .width(barWidth)
            .fillMaxHeight()
            .hoverable(interaction)
            .onSizeChanged { trackHeight = it.height }
            .pointerInput(scrollState.maxValue, trackHeight) {
                detectVerticalDragGestures { _, dragAmount ->
                    val thumb = trackHeight * 0.22f
                    val travel = (trackHeight - thumb).coerceAtLeast(1f)
                    val delta = (dragAmount / travel * scrollState.maxValue).toInt()
                    if (delta != 0) {
                        scope.launch {
                            scrollState.scrollTo((scrollState.value + delta).coerceIn(0, scrollState.maxValue))
                        }
                    }
                }
            },
    ) {
        Canvas(Modifier.fillMaxSize()) {
            val corner = androidx.compose.ui.geometry.CornerRadius(size.width / 2f)
            drawRoundRect(look.colors.scrollbarTrack, cornerRadius = corner)
            val thumbHeight = size.height * 0.22f
            val travel = (size.height - thumbHeight).coerceAtLeast(0f)
            val fraction = if (scrollState.maxValue > 0) {
                scrollState.value.toFloat() / scrollState.maxValue
            } else {
                0f
            }
            drawRoundRect(
                color = if (hovered) look.colors.scrollbarThumbHover else look.colors.scrollbarThumb,
                topLeft = Offset(0f, travel * fraction),
                size = androidx.compose.ui.geometry.Size(size.width, thumbHeight),
                cornerRadius = corner,
            )
        }
    }
}

@Composable
fun ChangeScrollBarWidthOnHoverTip() {
    val scroll = rememberScrollState()
    ScrollableExample {
        DemoSection("Change scroll bar width on hover") {
            Row(Modifier.fillMaxWidth().height(220.dp)) {
                Column(
                    Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .background(LocalSwingLookAndFeel.current.colors.fieldBackground)
                        .verticalScroll(scroll)
                        .padding(4.dp),
                ) {
                    repeat(50) { index ->
                        JLabel(
                            "row ${index.toString().padStart(2, '0')}: hover the right edge to widen the bar",
                            fontSize = 10.sp,
                            fontWeight = null,
                        )
                    }
                }
                TipHoverScrollBar(scroll)
            }
            HintText("The bar grows from 8dp to 22dp while hovered and its thumb can be dragged to scroll the list.")
        }
        OutputBox("Scroll value: ${scroll.value} / ${scroll.maxValue}   (hover widens the thumb track)")
    }
}

// ---------------------------------------------------------------------------
// 37. ChangeSelectedTabAfterClicking
// ---------------------------------------------------------------------------

@Composable
fun ChangeSelectedTabAfterClickingTip() {
    var titles by remember { mutableStateOf(listOf("Tab: 1", "Tab: 2", "Tab: 3")) }
    var contents by remember { mutableStateOf(listOf("1", "2", "3")) }
    var selected by remember { mutableIntStateOf(0) }
    var nextTab by remember { mutableIntStateOf(4) }
    fun addTab() {
        titles = titles + "Title: ${nextTab++}"
        contents = contents + ""
        selected = titles.lastIndex
    }
    fun closeAt(index: Int) {
        if (index !in titles.indices) return
        titles = titles.toMutableList().also { it.removeAt(index) }
        contents = contents.toMutableList().also { it.removeAt(index) }
        selected = if (index < selected) selected - 1 else selected.coerceAtMost(titles.lastIndex.coerceAtLeast(0))
    }
    ScrollableExample {
        DemoSection("Change selected tab after clicking") {
            DemoRow {
                JButton("New tab", { addTab() })
                JButton("Close selected", { closeAt(selected) }, enabled = titles.isNotEmpty())
                JButton("Close others", {
                    titles = listOf(titles[selected])
                    contents = listOf(contents[selected])
                    selected = 0
                }, enabled = titles.size > 1)
            }
            if (titles.isEmpty()) {
                OutputBox("No tabs remain. Use New tab to add one.")
            } else {
                JTabbedPane(
                    tabs = titles.indices.map { index ->
                        JTab(
                            title = titles[index],
                            content = {
                                JTextArea(
                                    value = contents[index],
                                    onValueChange = { value ->
                                        contents = contents.toMutableList().also { it[index] = value }
                                    },
                                    modifier = Modifier.fillMaxWidth(),
                                    rows = 3,
                                )
                            },
                        )
                    },
                    selectedIndex = selected,
                    onSelectedIndexChange = { selected = it },
                    modifier = Modifier.fillMaxWidth(),
                    closable = true,
                    onTabClose = { closeAt(it) },
                )
            }
            HintText("Clicking a tab title selects it; the close glyph, New tab and Close others actions rebuild the tab model.")
        }
        OutputBox("Tabs: ${titles.size}   selected: ${titles.getOrElse(selected) { "(none)" }}")
    }
}

// ---------------------------------------------------------------------------
// 38. ChangeSelection
// ---------------------------------------------------------------------------

@Composable
fun ChangeSelectionTip() {
    val rowCount = 10
    val columnCount = 3
    var anchor by remember { mutableStateOf(1 to 2) }
    var selectedCells by remember { mutableStateOf(setOf(1 to 2)) }
    var targetRow by remember { mutableIntStateOf(1) }
    var targetColumn by remember { mutableIntStateOf(2) }
    var toggle by remember { mutableStateOf(false) }
    var extend by remember { mutableStateOf(false) }
    val look = LocalSwingLookAndFeel.current
    fun applyChangeSelection() {
        val target = targetRow to targetColumn
        selectedCells = when {
            extend -> {
                val rows = minOf(anchor.first, target.first)..maxOf(anchor.first, target.first)
                val columns = minOf(anchor.second, target.second)..maxOf(anchor.second, target.second)
                buildSet {
                    rows.forEach { row -> columns.forEach { column -> add(row to column) } }
                }
            }
            toggle && target in selectedCells -> selectedCells - target
            toggle -> selectedCells + target
            else -> setOf(target)
        }
        anchor = target
    }
    ScrollableExample {
        DemoSection("JTable#changeSelection(int, int, boolean, boolean)") {
            DemoRow {
                JLabel("row:")
                JSpinner(targetRow, { targetRow = it }, min = 0, max = rowCount - 1, modifier = Modifier.width(70.dp))
                JLabel("col:")
                JSpinner(targetColumn, { targetColumn = it }, min = 0, max = columnCount - 1, modifier = Modifier.width(70.dp))
                JCheckBox("toggle", toggle, { toggle = it })
                JCheckBox("extend", extend, { extend = it })
            }
            Column(Modifier.fillMaxWidth()) {
                repeat(rowCount) { row ->
                    Row(Modifier.fillMaxWidth()) {
                        repeat(columnCount) { column ->
                            val selected = (row to column) in selectedCells
                            Box(
                                Modifier
                                    .weight(1f)
                                    .height(22.dp)
                                    .background(
                                        if (selected) look.colors.selectionBackground else look.colors.fieldBackground,
                                    )
                                    .border(
                                        width = if (anchor == (row to column)) 2.dp else 1.dp,
                                        color = if (anchor == (row to column)) look.colors.focusColor else look.colors.tableGrid,
                                    )
                                    .clickable {
                                        targetRow = row
                                        targetColumn = column
                                        selectedCells = setOf(row to column)
                                        anchor = row to column
                                    },
                                contentAlignment = Alignment.Center,
                            ) {
                                JLabel(
                                    "$row, $column",
                                    fontSize = 9.sp,
                                    fontWeight = null,
                                    color = if (selected) look.colors.selectionForeground else look.colors.fieldForeground,
                                )
                            }
                        }
                    }
                }
            }
            DemoRow {
                JButton("changeSelection", { applyChangeSelection() })
                JButton("clear (Esc)", {
                    selectedCells = emptySet()
                })
            }
            HintText("toggle adds or removes the target; extend selects the rectangle from the anchor to the target.")
        }
        OutputBox("Anchor: (${anchor.first}, ${anchor.second})   selected: ${selectedCells.size} cells")
    }
}

// ---------------------------------------------------------------------------
// 39. CharacterAttributes
// ---------------------------------------------------------------------------

@Composable
fun CharacterAttributesTip() {
    val boldStart = 4
    val boldEnd = 15
    val underlineStart = 10
    val underlineEnd = 30
    val text = "The quick brown fox jumps over the lazy dog.\n" +
        "The quick brown fox jumps over the lazy dog."
    var index by remember { mutableIntStateOf(boldStart) }
    val look = LocalSwingLookAndFeel.current
    val styled = remember(text) {
        buildAnnotatedString {
            append(text)
            addStyle(
                SpanStyle(fontWeight = FontWeight.Bold, color = Color(0xFFFF0000)),
                boldStart,
                boldEnd,
            )
            addStyle(
                SpanStyle(textDecoration = TextDecoration.Underline),
                underlineStart,
                underlineEnd,
            )
        }
    }
    val safeIndex = index.coerceIn(0, text.length - 1)
    val isBold = safeIndex in boldStart until boldEnd
    val isUnderline = safeIndex in underlineStart until underlineEnd
    ScrollableExample {
        DemoSection("Character attributes") {
            Box(
                Modifier
                    .fillMaxWidth()
                    .background(look.colors.fieldBackground)
                    .border(1.dp, look.colors.fieldBorder)
                    .padding(8.dp),
            ) {
                BasicText(
                    text = styled,
                    style = TextStyle(
                        color = look.colors.fieldForeground,
                        fontSize = 11.sp,
                        lineHeight = 16.sp,
                    ),
                )
            }
            LabeledRow("Character index") {
                JSpinner(index, { index = it }, min = 0, max = text.length - 1, modifier = Modifier.width(90.dp))
                JLabel("'${text[safeIndex]}'", fontSize = 11.sp)
            }
            HintText("Bold+red and underlined ranges are applied with SpanStyle; moving the character index reports the attributes at that caret.")
        }
        OutputBox(
            "isBold: $isBold\nisUnderline: $isUnderline\n" +
                "Foreground: ${if (isBold) "#FF0000" else look.colors.fieldForeground.toHexRgb()}\n" +
                "FontFamily: ${look.metrics.fontFamily}   FontSize: ${look.metrics.fontSize}",
        )
    }
}

// ---------------------------------------------------------------------------
// 40. CheckBoxCellEditor
// ---------------------------------------------------------------------------

@Composable
fun CheckBoxCellEditorTip() {
    val names = listOf("AAA", "bbb", "CCC", "ddd", "EEE", "fff")
    var checked by remember { mutableStateOf(List(names.size) { it % 2 == 0 }) }
    var selected by remember { mutableIntStateOf(0) }
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("Checkbox cell editor") {
            Row(Modifier.fillMaxWidth().background(look.colors.tableHeaderBackground)) {
                JLabel("String", Modifier.weight(1f), fontSize = 11.sp)
                JLabel("Boolean", Modifier.width(80.dp), fontSize = 11.sp)
            }
            names.forEachIndexed { row, name ->
                Row(
                    Modifier
                        .fillMaxWidth()
                        .height(26.dp)
                        .background(if (selected == row) look.colors.selectionBackground else look.colors.fieldBackground)
                        .clickable { selected = row },
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(Modifier.weight(1f).padding(horizontal = 4.dp)) {
                        JLabel(
                            name,
                            fontSize = 11.sp,
                            fontWeight = null,
                            color = if (selected == row) look.colors.selectionForeground else look.colors.fieldForeground,
                        )
                    }
                    Box(Modifier.width(80.dp)) {
                        JCheckBox(
                            text = "",
                            checked = checked[row],
                            onCheckedChange = { value ->
                                checked = checked.toMutableList().also { it[row] = value }
                            },
                        )
                    }
                }
            }
            HintText("The Boolean column is rendered with a checkbox editor; toggling a cell updates the row model immediately.")
        }
        OutputBox(
            "Selected: ${names[selected]}\n" +
                "Checked: ${names.indices.filter { checked[it] }.joinToString { names[it] }.ifEmpty { "(none)" }}",
        )
    }
}
