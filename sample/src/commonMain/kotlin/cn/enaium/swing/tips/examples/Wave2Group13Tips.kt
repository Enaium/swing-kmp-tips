package cn.enaium.swing.tips.examples

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.scrollBy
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isAltPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.isPrimaryPressed
import androidx.compose.ui.input.pointer.isSecondaryPressed
import androidx.compose.ui.input.pointer.isShiftPressed
import androidx.compose.ui.input.pointer.isTertiaryPressed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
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
import cn.enaium.swing.components.JDialog
import cn.enaium.swing.components.JEditorContentType
import cn.enaium.swing.components.JEditorPane
import cn.enaium.swing.components.JFormattedTextField
import cn.enaium.swing.components.JInternalFrame
import cn.enaium.swing.components.JLabel
import cn.enaium.swing.components.JList
import cn.enaium.swing.components.JMenuBar
import cn.enaium.swing.components.JMenuModel
import cn.enaium.swing.components.JMenuItemModel
import cn.enaium.swing.components.JOptionPane
import cn.enaium.swing.components.JOptionPaneMessageType
import cn.enaium.swing.components.JOptionPaneOptionType
import cn.enaium.swing.components.JOptionPaneSelection
import cn.enaium.swing.components.JPanel
import cn.enaium.swing.components.JPopupMenu
import cn.enaium.swing.components.JProgressBar
import cn.enaium.swing.components.JRadioButton
import cn.enaium.swing.components.JScrollPane
import cn.enaium.swing.components.JSlider
import cn.enaium.swing.components.JSpinner
import cn.enaium.swing.components.JSplitPane
import cn.enaium.swing.components.JTab
import cn.enaium.swing.components.JTabbedPane
import cn.enaium.swing.components.JTable
import cn.enaium.swing.components.JTableColumn
import cn.enaium.swing.components.JTextArea
import cn.enaium.swing.components.JTextField
import cn.enaium.swing.components.JTextPane
import cn.enaium.swing.components.JToolTip
import cn.enaium.swing.components.JTree
import cn.enaium.swing.components.JTreeNode
import cn.enaium.swing.components.SwingTabLayoutPolicy
import cn.enaium.swing.components.SwingTabPlacement
import cn.enaium.swing.theme.LocalSwingLookAndFeel
import cn.enaium.swing.tips.gallery.ColorSwatch
import cn.enaium.swing.tips.gallery.DemoSection
import cn.enaium.swing.tips.gallery.HintText
import cn.enaium.swing.tips.gallery.OutputBox
import cn.enaium.swing.tips.gallery.ScrollableExample
import cn.enaium.swing.tips.gallery.toHexRgb
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.minus
import kotlinx.datetime.number
import kotlinx.datetime.plus
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Clock

// ---------------------------------------------------------------------------
// Shared helpers for group 13. Public surface stays exactly one XTip per
// upstream example.
// ---------------------------------------------------------------------------

private data class G13ImageRow(
    val id: Int,
    val file: String,
    val width: String,
    val height: String,
    val status: String,
)

private data class G13Entry(val text: String, val accelerator: String)

private fun g13Action(text: String, onClick: () -> Unit): JMenuItemModel =
    JMenuItemModel.Action(text, onClick)

private fun g13IsLeap(year: Int): Boolean =
    year % 4 == 0 && (year % 100 != 0 || year % 400 == 0)

private fun g13DaysInMonth(year: Int, month: Int): Int = when (month) {
    1, 3, 5, 7, 8, 10, 12 -> 31
    4, 6, 9, 11 -> 30
    2 -> if (g13IsLeap(year)) 29 else 28
    else -> 30
}

/** Sakamoto's algorithm; 0 = Sunday. */
private fun g13DayOfWeek(year: Int, month: Int, day: Int): Int {
    val offsets = intArrayOf(0, 3, 2, 5, 0, 3, 5, 1, 4, 6, 2, 4)
    val y = if (month < 3) year - 1 else year
    return (y + y / 4 - y / 100 + y / 400 + offsets[month - 1] + day) % 7
}

private fun g13Two(value: Int): String = value.toString().padStart(2, '0')

private fun g13MonthRows(year: Int, month: Int, accept: (Int) -> Boolean = { true }): List<List<String>> {
    val firstDow = g13DayOfWeek(year, month, 1)
    val days = g13DaysInMonth(year, month)
    return (0 until 6).map { week ->
        (0 until 7).map { dow ->
            val day = week * 7 + dow - firstDow + 1
            if (day in 1..days && accept(day)) day.toString() else ""
        }
    }
}

private fun g13Wrap(text: String, width: Int): String {
    val words = text.split(' ')
    val out = StringBuilder()
    var lineLength = 0
    words.forEach { word ->
        if (lineLength > 0 && lineLength + 1 + word.length > width) {
            out.append('\n')
            lineLength = 0
        } else if (lineLength > 0) {
            out.append(' ')
            lineLength += 1
        }
        out.append(word)
        lineLength += word.length
    }
    return out.toString()
}

private fun g13Mix(a: Color, b: Color, t: Float): Color {
    val f = t.coerceIn(0f, 1f)
    return Color(
        red = a.red + (b.red - a.red) * f,
        green = a.green + (b.green - a.green) * f,
        blue = a.blue + (b.blue - a.blue) * f,
        alpha = a.alpha + (b.alpha - a.alpha) * f,
    )
}

private class G13RootIcon(
    private val color: Color,
    private val centered: Boolean,
) : Painter() {
    override val intrinsicSize: Size = Size(14f, 14f)

    override fun DrawScope.onDraw() {
        val blockWidth = size.width * 0.55f
        val left = if (centered) (size.width - blockWidth) / 2f else 0f
        drawRect(
            color = color,
            topLeft = Offset(left, size.height * 0.15f),
            size = Size(blockWidth, size.height * 0.7f),
        )
    }
}

@Composable
private fun G13MenuPreview(
    entries: List<G13Entry>,
    rightAligned: Boolean,
    emphasize: Boolean = false,
) {
    val look = LocalSwingLookAndFeel.current
    Column(Modifier.fillMaxWidth()) {
        entries.forEach { entry ->
            Row(
                Modifier
                    .fillMaxWidth()
                    .height(24.dp)
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                JLabel(entry.text, fontWeight = null)
                if (rightAligned) {
                    Spacer(Modifier.weight(1f))
                } else {
                    Spacer(Modifier.width(if (emphasize) 6.dp else 16.dp))
                }
                JLabel(
                    text = entry.accelerator,
                    color = if (emphasize) look.colors.accent else look.colors.menuAcceleratorForeground,
                    fontSize = if (emphasize) 9.sp else look.metrics.fontSize,
                    fontWeight = null,
                )
            }
        }
    }
}

@Composable
private fun G13CustomScrollBar(
    scrollState: androidx.compose.foundation.ScrollState,
    modifier: Modifier = Modifier,
    minimumRatio: Float? = null,
    minimumSize: Dp? = null,
) {
    val look = LocalSwingLookAndFeel.current
    val density = androidx.compose.ui.platform.LocalDensity.current
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    Canvas(
        modifier
            .width(if (look.flat) 11.dp else 14.dp)
            .fillMaxHeight()
            .hoverable(interaction)
            .pointerInput(scrollState, minimumRatio, minimumSize) {
                detectDragGestures { change, drag ->
                    change.consume()
                    val track = size.height.toFloat()
                    val viewport = scrollState.viewportSize.toFloat().coerceAtLeast(1f)
                    val maxValue = scrollState.maxValue.toFloat().coerceAtLeast(1f)
                    val ratio = (viewport / (viewport + maxValue)).coerceIn(0f, 1f)
                    val minPx = minimumSize?.let { with(density) { it.toPx() } }
                        ?: minimumRatio?.let { track * it }
                        ?: 0f
                    val thumb = (track * ratio).coerceIn(minPx.coerceAtMost(track), track)
                    val travel = (track - thumb).coerceAtLeast(1f)
                    val deltaValue = drag.y / travel * (scrollState.maxValue + scrollState.viewportSize)
                    scrollState.dispatchRawDelta(deltaValue)
                }
            },
    ) {
        drawRect(look.colors.scrollbarTrack)
        val track = size.height
        val viewport = scrollState.viewportSize.toFloat().coerceAtLeast(1f)
        val maxValue = scrollState.maxValue.toFloat().coerceAtLeast(1f)
        val ratio = (viewport / (viewport + maxValue)).coerceIn(0f, 1f)
        val minPx = minimumSize?.toPx() ?: minimumRatio?.let { track * it } ?: 0f
        val thumb = (track * ratio).coerceIn(minPx.coerceAtMost(track), track)
        val travel = (track - thumb).coerceAtLeast(0f)
        val top = if (scrollState.maxValue <= 0) 0f else travel * scrollState.value / scrollState.maxValue
        drawRoundRect(
            color = if (hovered) look.colors.scrollbarThumbHover else look.colors.scrollbarThumb,
            topLeft = Offset(1.dp.toPx(), top + 1.dp.toPx()),
            size = Size(size.width - 2.dp.toPx(), (thumb - 2.dp.toPx()).coerceAtLeast(4.dp.toPx())),
            cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx()),
        )
    }
}

private fun Modifier.g13HoverHighlight(
    interaction: MutableInteractionSource,
    highlight: Boolean,
    color: Color,
): Modifier = this.then(
    if (highlight) Modifier.background(color) else Modifier,
)

// ---------------------------------------------------------------------------
// 1. LoadsSynchronously
// ---------------------------------------------------------------------------

@Composable
fun LoadsSynchronouslyTip() {
    val look = LocalSwingLookAndFeel.current
    var selected by remember { mutableIntStateOf(0) }
    val tabs = listOf("default", "<img width='...'>", "LoadsSynchronously")
    ScrollableExample {
        DemoSection("HTMLEditorKit image view") {
            JTabbedPane(
                tabs = tabs.mapIndexed { index, title ->
                    JTab(title) {
                        Column(
                            Modifier
                                .fillMaxWidth()
                                .height(160.dp)
                                .background(look.colors.fieldBackground)
                                .padding(8.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            repeat(if (index == 0) 2 else 3) {
                                JLabel("1111111111111111111111111 111111111111111111111")
                            }
                            val imageHeight = when (index) {
                                0 -> 18.dp
                                1 -> 72.dp
                                else -> 96.dp
                            }
                            Box(
                                Modifier
                                    .fillMaxWidth()
                                    .height(imageHeight)
                                    .background(Color(0xFF2E7D32)),
                                contentAlignment = Alignment.Center,
                            ) {
                                JLabel("GIANT_TCR1_2013.jpg", color = Color.White, fontWeight = null)
                            }
                            if (index == 0) {
                                repeat(4) {
                                    JLabel("1111111111111111111111111 111111111111111111111")
                                }
                            }
                        }
                    }
                },
                selectedIndex = selected,
                onSelectedIndexChange = { selected = it },
                modifier = Modifier.fillMaxWidth(),
            )
            HintText("Without a width/height the ImageView admits a zero height while loading (JDK-8223384), so the page jumps when it arrives.")
        }
        DemoSection("What each tab shows") {
            OutputBox(
                when (selected) {
                    0 -> "default: image size is unknown until the synchronous load finishes"
                    1 -> "explicit width/height reserve the image box before loading"
                    else -> "LoadsSynchronously kit: the view is measured after the image arrives"
                },
            )
        }
    }
}

// ---------------------------------------------------------------------------
// 2. LocalDateFilter
// ---------------------------------------------------------------------------

@Composable
fun LocalDateFilterTip() {
    val today = remember { Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date }
    var year by remember { mutableIntStateOf(today.year) }
    var month by remember { mutableIntStateOf(today.month.number) }
    var filter by remember { mutableIntStateOf(0) }
    val filters = listOf(
        "1 month",
        "within 3 days before",
        "within 1 week before",
        "1 week before and after",
        "within 1 week after",
    )
    val range = when (filter) {
        1 -> today.minus(2, DateTimeUnit.DAY)..today
        2 -> today.minus(6, DateTimeUnit.DAY)..today
        3 -> today.minus(3, DateTimeUnit.DAY)..today.plus(3, DateTimeUnit.DAY)
        4 -> today..today.plus(6, DateTimeUnit.DAY)
        else -> null
    }
    val rows = g13MonthRows(year, month) { day ->
        range == null || LocalDate(year, month, day) in range
    }.map { week ->
        week.map { day ->
            if (year == today.year && month == today.month.number && day == today.day.toString()) "$day*" else day
        }
    }
    val matched = rows.sumOf { week -> week.count { it.isNotEmpty() } }
    val columns = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat").map {
        JTableColumn(it, width = 40.dp, horizontalAlignment = Alignment.CenterHorizontally)
    }
    ScrollableExample {
        DemoSection("JTable with RowFilter<LocalDate>") {
            JComboBox(
                items = filters,
                selectedIndex = filter,
                onSelectedIndexChange = { filter = it },
                modifier = Modifier.fillMaxWidth(),
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                JButton("<", {
                    filter = 0
                    month -= 1
                    if (month < 1) {
                        month = 12
                        year -= 1
                    }
                })
                JButton(">", {
                    filter = 0
                    month += 1
                    if (month > 12) {
                        month = 1
                        year += 1
                    }
                })
                JLabel("$year/${g13Two(month)}", fontWeight = null)
            }
            JTable(
                columns = columns,
                rows = rows,
                modifier = Modifier.fillMaxWidth(),
                showHeader = true,
            )
            HintText("Dates outside the selected range are filtered out. * marks today ($today).")
        }
        DemoSection("Filter range") {
            OutputBox(
                buildString {
                    append("realLocalDate = $today\n")
                    append("filter = ${filters[filter]}\n")
                    if (range == null) {
                        append("range = whole month")
                    } else {
                        append("range = ${range.start} .. ${range.endInclusive}")
                    }
                    append("\nvisible cells = $matched")
                },
            )
        }
    }
}

// ---------------------------------------------------------------------------
// 3. LocalizedYearMonthPattern
// ---------------------------------------------------------------------------

@Composable
fun LocalizedYearMonthPatternTip() {
    var year by remember { mutableIntStateOf(2026) }
    var month by remember { mutableIntStateOf(11) }
    var localeIndex by remember { mutableIntStateOf(0) }
    val locales = listOf("ja-JP", "en-US", "fr-FR")
    val yearFirst = localeIndex == 0
    val monthName = when (localeIndex) {
        0 -> "${month}月"
        1 -> listOf("Jan", "Feb", "Mar", "Apr", "May", "Jun", "Jul", "Aug", "Sep", "Oct", "Nov", "Dec")[month - 1]
        else -> listOf("janv.", "févr.", "mars", "avr.", "mai", "juin", "juil.", "août", "sept.", "oct.", "nov.", "déc.")[month - 1]
    }
    val pattern = if (yearFirst) "yyyy/MMM" else "MMM/yyyy"
    val label = if (yearFirst) "$year/$monthName" else "$monthName/$year"
    val rows = g13MonthRows(year, month)
    val columns = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat").map {
        JTableColumn(it, width = 40.dp, horizontalAlignment = Alignment.CenterHorizontally)
    }
    ScrollableExample {
        DemoSection("Localized year-month pattern") {
            JComboBox(locales, localeIndex, { localeIndex = it }, modifier = Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                JButton("<", {
                    month -= 1
                    if (month < 1) {
                        month = 12
                        year -= 1
                    }
                })
                JButton(">", {
                    month += 1
                    if (month > 12) {
                        month = 1
                        year += 1
                    }
                })
                JLabel(label, fontWeight = FontWeight.Bold)
            }
            JTable(columns = columns, rows = rows, modifier = Modifier.fillMaxWidth())
            HintText("The month header follows the locale's year/month order; the pattern is '$pattern'.")
        }
        DemoSection("CalendarUtils.isYearFirst") {
            OutputBox(
                "Locale.JAPAN   ja-JP  2026/11月  isYearFirst? true\n" +
                    "Locale.US      en-US  Nov/2026   isYearFirst? false\n" +
                    "Locale.FRANCE  fr-FR  nov./2026  isYearFirst? false\n" +
                    "current: ${locales[localeIndex]} -> $label",
            )
        }
    }
}

// ---------------------------------------------------------------------------
// 4. LockToPositionOnScroll
// ---------------------------------------------------------------------------

@Composable
fun LockToPositionOnScrollTip() {
    val look = LocalSwingLookAndFeel.current
    val density = androidx.compose.ui.platform.LocalDensity.current
    var lock by remember { mutableStateOf(true) }
    var selected by remember { mutableIntStateOf(0) }
    val scrollState = rememberScrollState()
    val items = remember { (0 until 500).map { it.toString() } }
    LaunchedEffect(selected, lock) {
        if (lock) {
            delay(24)
            val max = scrollState.maxValue
            if (max <= 0 || max == Int.MAX_VALUE) return@LaunchedEffect
            val rowPx = with(density) { look.metrics.listRowHeight.toPx() }
            scrollState.scrollTo(
                (selected * rowPx).roundToInt().coerceIn(0, max),
            )
        }
    }
    ScrollableExample {
        DemoSection("List.lockToPositionOnScroll") {
            JCheckBox("List.lockToPositionOnScroll", lock, { lock = it })
            JScrollPane(
                modifier = Modifier.fillMaxWidth().height(210.dp),
                verticalScrollState = scrollState,
                border = SwingBorder.Line(look.colors.fieldBorder),
            ) {
                JList(
                    items = items,
                    selectedIndices = setOf(selected),
                    onSelectionChange = { selected = it.firstOrNull() ?: 0 },
                )
            }
            HintText("With locking on, selecting an item scrolls its row to the top of the viewport.")
        }
        DemoSection("Selection") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                JButton("Select 40", { selected = 40 })
                JButton("Select 200", { selected = 200 })
                JButton("Select 450", { selected = 450 })
            }
            OutputBox("selected = $selected   scroll = ${scrollState.value} / ${scrollState.maxValue}   lock = $lock")
        }
    }
}

// ---------------------------------------------------------------------------
// 5. LookAndFeel
// ---------------------------------------------------------------------------

@Composable
fun LookAndFeelTip() {
    val base = LocalSwingLookAndFeel.current
    var variant by remember { mutableIntStateOf(0) }
    val variants = remember(base) {
        listOf(
            "Metal" to base,
            "Ocean" to base.copy(
                name = "Ocean",
                colors = base.colors.copy(
                    selectionBackground = Color(0xFF3B6EA5),
                    selectionForeground = Color.White,
                    accent = Color(0xFF3B6EA5),
                ),
            ),
            "High contrast" to base.copy(
                name = "High contrast",
                colors = base.colors.copy(
                    background = Color(0xFF101010),
                    panelBackground = Color(0xFF1A1A1A),
                    fieldBackground = Color(0xFF202020),
                    fieldForeground = Color(0xFFFFE082),
                    foreground = Color(0xFFF5F5F5),
                    menuBarBackground = Color(0xFF000000),
                    selectionBackground = Color(0xFFFFC107),
                    selectionForeground = Color.Black,
                    accent = Color(0xFFFFC107),
                ),
            ),
            "Mac-like" to base.copy(
                name = "Mac-like",
                colors = base.colors.copy(
                    selectionBackground = Color(0xFF0A84FF),
                    menuSelectionBackground = Color(0xFF0A84FF),
                    accent = Color(0xFF0A84FF),
                    controlBackground = Color(0xFFE9E9E9),
                ),
            ),
        )
    }
    val active = variants[variant].second
    val sampleColors = listOf(
        "desktop" to active.colors.desktopBackground,
        "window" to active.colors.panelBackground,
        "menu" to active.colors.menuBarBackground,
        "text" to active.colors.fieldBackground,
        "textHighlight" to active.colors.selectionBackground,
        "control" to active.colors.controlBackground,
        "scrollbar" to active.colors.scrollbarThumb,
        "info" to active.colors.info,
    )
    ScrollableExample {
        DemoSection("LookAndFeel menu") {
            JComboBox(variants.map { it.first }, variant, { variant = it }, modifier = Modifier.fillMaxWidth())
            HintText("Changing the selected look and feel updates the whole sample tree.")
        }
        DemoSection("Sample components") {
            CompositionLocalProvider(LocalSwingLookAndFeel provides active) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        JButton("OK", {})
                        JButton("Disabled", {}, enabled = false)
                        JCheckBox("Check", true, {})
                    }
                    JTextField("JTextField", {}, modifier = Modifier.fillMaxWidth())
                    JComboBox(listOf("aaa", "bbb", "ccc"), 0, {})
                    JProgressBar(65, modifier = Modifier.fillMaxWidth(), stringPainted = true)
                }
            }
        }
        DemoSection("UIManager colours") {
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                sampleColors.chunked(2).forEach { pair ->
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        pair.forEach { (name, color) ->
                            Row(
                                Modifier.width(140.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                ColorSwatch(color, Modifier.size(16.dp))
                                JLabel(name, fontWeight = null, fontSize = 11.sp)
                                JLabel(color.toHexRgb(), fontWeight = null, fontSize = 10.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 6. LookAndFeelChangeListener
// ---------------------------------------------------------------------------

@Composable
fun LookAndFeelChangeListenerTip() {
    val base = LocalSwingLookAndFeel.current
    var dark by remember { mutableStateOf(false) }
    var focusBorder by remember { mutableStateOf(true) }
    var dashedIndent by remember { mutableStateOf(false) }
    var log by remember { mutableStateOf("MainPanel: init") }
    fun append(message: String) {
        log = log + "\n" + message
        if (log.length > 700) log = log.takeLast(700)
    }
    val active = remember(base, dark) {
        if (dark) {
            base.copy(
                name = "Dark variant",
                colors = base.colors.copy(
                    panelBackground = Color(0xFF2B2B2B),
                    fieldBackground = Color(0xFF1E1E1E),
                    fieldForeground = Color(0xFFE8E8E8),
                    foreground = Color(0xFFF0F0F0),
                    treeLine = Color(0xFF6A6A6A),
                    selectionBackground = Color(0xFF4A6FA5),
                    selectionForeground = Color.White,
                    accent = Color(0xFF7AA2F7),
                ),
            )
        } else {
            base
        }
    }
    val root = remember { JTreeNode("Root", listOf(JTreeNode("colors"), JTreeNode("sports"))) }
    LaunchedEffect(dark) {
        append("UIManager: propertyChange -> lookAndFeel = ${active.name}")
    }
    ScrollableExample {
        DemoSection("Tree drawing keys") {
            JCheckBox("Tree.paintLines", focusBorder, {
                focusBorder = it
                append("Tree.paintLines = $it")
            })
            JCheckBox("Tree.lineTypeDashed", dashedIndent, {
                dashedIndent = it
                append("Tree.lineTypeDashed = $it")
            })
            CompositionLocalProvider(LocalSwingLookAndFeel provides active) {
                JTree(
                    root = root,
                    modifier = Modifier.fillMaxWidth().height(130.dp),
                    expandedNodes = setOf(root, root.children[0], root.children[1]),
                )
            }
        }
        DemoSection("Look and feel change listener") {
            JCheckBox("Dark variant", dark, { dark = it })
            HintText("Each theme switch appends a UIManager propertyChange entry, mirroring updateUI notifications.")
        }
        OutputBox(log)
    }
}

// ---------------------------------------------------------------------------
// 7. MagneticFrame
// ---------------------------------------------------------------------------

@Composable
private fun G13MagneticWindow(
    title: String,
    offsetPx: IntOffset,
    onMove: (IntOffset) -> Unit,
    desktopSize: IntSize,
    frameSize: IntSize,
    magnetic: Boolean,
) {
    val look = LocalSwingLookAndFeel.current
    val density = androidx.compose.ui.platform.LocalDensity.current
    val currentOffset by rememberUpdatedState(offsetPx)
    Column(
        Modifier
            .offset { currentOffset }
            .zIndex(1f)
            .width(with(density) { frameSize.width.toDp() })
            .height(with(density) { frameSize.height.toDp() })
            .background(look.colors.panelBackground)
            .border(1.dp, look.colors.windowBorder),
    ) {
        Row(
            Modifier
                .fillMaxWidth()
                .height(20.dp)
                .background(look.colors.titleBarBackground)
                .pointerInput(desktopSize, frameSize, magnetic) {
                    detectDragGestures { change, drag ->
                        change.consume()
                        var x = (currentOffset.x + drag.x).roundToInt()
                        var y = (currentOffset.y + drag.y).roundToInt()
                        val maxX = (desktopSize.width - frameSize.width).coerceAtLeast(0)
                        val maxY = (desktopSize.height - frameSize.height).coerceAtLeast(0)
                        if (magnetic) {
                            if (abs(x) < 10) x = 0
                            if (abs(x - maxX) < 10) x = maxX
                            if (abs(y) < 10) y = 0
                            if (abs(y - maxY) < 10) y = maxY
                        }
                        onMove(IntOffset(x.coerceIn(0, maxX), y.coerceIn(0, maxY)))
                    }
                },
            verticalAlignment = Alignment.CenterVertically,
        ) {
            JLabel(title, Modifier.padding(horizontal = 4.dp), color = look.colors.titleBarForeground, fontWeight = null, fontSize = 11.sp)
        }
        JLabel("drag the title bar", Modifier.padding(6.dp), fontWeight = null, fontSize = 11.sp)
    }
}

@Composable
fun MagneticFrameTip() {
    val density = androidx.compose.ui.platform.LocalDensity.current
    var desktopSize by remember { mutableStateOf(IntSize(640, 360)) }
    var magnetic by remember { mutableStateOf(true) }
    var frame1 by remember { mutableStateOf(IntOffset(30, 10)) }
    var frame2 by remember { mutableStateOf(IntOffset(50, 30)) }
    val frameSize = with(density) { IntSize(180.dp.roundToPx(), 90.dp.roundToPx()) }
    ScrollableExample {
        DemoSection("DesktopManager snapping") {
            JCheckBox("Magnetic edges (within 10 px)", magnetic, { magnetic = it })
            JDesktopPane(
                Modifier
                    .fillMaxWidth()
                    .height(250.dp)
                    .onSizeChanged { desktopSize = it },
            ) {
                G13MagneticWindow("Frame1", frame1, { frame1 = it }, desktopSize, frameSize, magnetic)
                G13MagneticWindow("Frame2", frame2, { frame2 = it }, desktopSize, frameSize, magnetic)
            }
            HintText("Frames snap to the desktop borders when dragged within 10 pixels.")
        }
        OutputBox("Frame1 = (${frame1.x}, ${frame1.y})\nFrame2 = (${frame2.x}, ${frame2.y})\ndesktop = ${desktopSize.width}x${desktopSize.height}")
    }
}

// ---------------------------------------------------------------------------
// 8. MajorTickOnTrack
// ---------------------------------------------------------------------------

@Composable
fun MajorTickOnTrackTip() {
    val look = LocalSwingLookAndFeel.current
    var value by remember { mutableIntStateOf(35) }
    val textMeasurer = rememberTextMeasurer()
    ScrollableExample {
        DemoSection("Default JSlider") {
            JSlider(value, { value = it }, paintTicks = true, paintLabels = true, majorTickSpacing = 10, minorTickSpacing = 5, modifier = Modifier.fillMaxWidth())
        }
        DemoSection("Major tick marks on the track") {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(74.dp),
            ) {
                Canvas(Modifier.fillMaxSize()) {
                    val trackLeft = 14.dp.toPx()
                    val trackRight = size.width - 14.dp.toPx()
                    val trackY = size.height * 0.5f
                    val trackHeight = 8.dp.toPx()
                    drawRoundRect(
                        color = look.colors.sliderTrack,
                        topLeft = Offset(trackLeft, trackY - trackHeight / 2f),
                        size = Size(trackRight - trackLeft, trackHeight),
                        cornerRadius = CornerRadius(trackHeight / 2f, trackHeight / 2f),
                    )
                    val fraction = value / 100f
                    val thumbX = trackLeft + (trackRight - trackLeft) * fraction
                    drawRoundRect(
                        color = look.colors.sliderThumb,
                        topLeft = Offset(trackLeft, trackY - trackHeight / 2f),
                        size = Size((thumbX - trackLeft).coerceAtLeast(0f), trackHeight),
                        cornerRadius = CornerRadius(trackHeight / 2f, trackHeight / 2f),
                    )
                    for (tick in 0..100 step 10) {
                        val x = trackLeft + (trackRight - trackLeft) * tick / 100f
                        drawLine(
                            color = look.colors.accent,
                            start = Offset(x, trackY - trackHeight),
                            end = Offset(x, trackY + trackHeight),
                            strokeWidth = if (tick <= value) 2.dp.toPx() else 1.dp.toPx(),
                        )
                    }
                    drawCircle(look.colors.sliderThumb, 13.dp.toPx(), Offset(thumbX, trackY))
                    drawCircle(look.colors.sliderThumbBorder, 13.dp.toPx(), Offset(thumbX, trackY), style = Stroke(1.dp.toPx()))
                    val layout = textMeasurer.measure(
                        value.toString(),
                        style = TextStyle(color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold),
                    )
                    drawText(layout, topLeft = Offset(thumbX - layout.size.width / 2f, trackY - layout.size.height / 2f))
                }
            }
            JSlider(value, { value = it }, modifier = Modifier.fillMaxWidth())
            HintText("The track is filled up to the thumb, every major tick is painted on the track itself, and the thumb shows its value.")
        }
        OutputBox("value = $value")
    }
}

// ---------------------------------------------------------------------------
// 9. MaskForButton
// ---------------------------------------------------------------------------

@Composable
fun MaskForButtonTip() {
    val look = LocalSwingLookAndFeel.current
    var tabs by remember { mutableStateOf(listOf("Title1", "Title2", "Title3")) }
    var selected by remember { mutableIntStateOf(0) }
    var log by remember { mutableStateOf("MouseInfo.getNumberOfButtons: 3") }
    fun append(message: String) {
        log = log + "\n" + message
        if (log.length > 500) log = log.takeLast(500)
    }
    fun close(index: Int) {
        if (tabs.size <= 1) return
        val title = tabs[index]
        tabs = tabs.filterIndexed { i, _ -> i != index }
        selected = if (index < selected) selected - 1 else selected.coerceAtMost(tabs.lastIndex)
        append("close tab: $title")
    }
    ScrollableExample {
        DemoSection("Close a tab with the middle button or left double click") {
            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                tabs.forEachIndexed { index, title ->
                    Box(
                        Modifier
                            .weight(1f)
                            .height(30.dp)
                            .background(if (index == selected) look.colors.tabSelectedBackground else look.colors.tabBackground)
                            .border(1.dp, look.colors.tabBorder)
                            .pointerInput(tabs, index) {
                                awaitPointerEventScope {
                                    while (true) {
                                        val event = awaitPointerEvent(PointerEventPass.Initial)
                                        if (event.type == PointerEventType.Press) {
                                            val middle = event.buttons.isTertiaryPressed
                                            append(if (middle) "BUTTON2" else if (event.buttons.isPrimaryPressed) "BUTTON1" else "BUTTON")
                                            append("Middle mousePressed: $middle")
                                            if (middle) {
                                                event.changes.forEach { it.consume() }
                                                close(index)
                                            }
                                        } else if (event.type == PointerEventType.Release) {
                                            append("Middle mouseReleased: ${event.buttons.isTertiaryPressed}")
                                        }
                                    }
                                }
                            }
                            .pointerInput(tabs, index) {
                                detectTapGestures(
                                    onDoubleTap = {
                                        if (index < tabs.size) close(index)
                                    },
                                    onTap = { selected = index },
                                )
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        JLabel(title, fontWeight = null)
                    }
                }
            }
            HintText("Middle-click a tab title or double-click it with the left button to close the tab.")
        }
        OutputBox(log)
    }
}

// ---------------------------------------------------------------------------
// 10. MaskFormatterPlaceholder
// ---------------------------------------------------------------------------

@Composable
fun MaskFormatterPlaceholderTip() {
    var value0 by remember { mutableStateOf("") }
    var value1 by remember { mutableStateOf("") }
    var value2 by remember { mutableStateOf("") }
    ScrollableExample {
        DemoSection("new MaskFormatter(\"###-####\")") {
            JFormattedTextField(value0, { value0 = it }, mask = "###-####", placeholder = "   -    ", modifier = Modifier.fillMaxWidth())
            OutputBox("raw value: \"$value0\"")
        }
        DemoSection("setPlaceholderCharacter('_')") {
            JFormattedTextField(value1, { value1 = it }, mask = "###-####", placeholder = "___-____", modifier = Modifier.fillMaxWidth())
            OutputBox("raw value: \"$value1\"")
        }
        DemoSection("setPlaceholder(\"000-0000\")") {
            JFormattedTextField(value2, { value2 = it }, mask = "###-####", placeholder = "000-0000", modifier = Modifier.fillMaxWidth())
            OutputBox("raw value: \"$value2\"")
        }
        HintText("Each field accepts digits only and shows its placeholder while empty. The third one starts with the literal 000-0000.")
    }
}

// ---------------------------------------------------------------------------
// 11. MaxWidthWrapOptionPane
// ---------------------------------------------------------------------------

@Composable
fun MaxWidthWrapOptionPaneTip() {
    val longText = "This is a long error message. 1, 22, 333, 4444, 55555. ".repeat(10)
    var message by remember { mutableStateOf("") }
    var visible by remember { mutableStateOf(false) }
    var result by remember { mutableStateOf("") }
    ScrollableExample {
        DemoSection("Message viewport width") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                JButton("JOptionPane: long", {
                    message = g13Wrap(longText, 64)
                    visible = true
                })
                JButton("JOptionPane: short", {
                    message = "This is a short error message."
                    visible = true
                })
            }
            JTextArea(
                value = if (message.isEmpty()) "Click a button..." else message,
                onValueChange = {},
                editable = false,
                rows = 6,
                modifier = Modifier.fillMaxWidth(),
            )
            HintText("The message viewport keeps a bounded width so long text wraps instead of stretching the dialog.")
        }
        OutputBox(if (result.isEmpty()) "No dialog shown yet" else result)
    }
    JOptionPane(
        visible = visible,
        message = message,
        title = "Error",
        messageType = JOptionPaneMessageType.Error,
        optionType = JOptionPaneOptionType.Ok,
        onResult = { selection, _ ->
            result = "dialog closed: $selection"
            visible = false
        },
    )
}

// ---------------------------------------------------------------------------
// 12. MediaTracker
// ---------------------------------------------------------------------------

@Composable
fun MediaTrackerTip() {
    val scope = rememberCoroutineScope()
    var rows by remember { mutableStateOf(listOf<G13ImageRow>()) }
    var nextId by remember { mutableIntStateOf(0) }
    var selectedRow by remember { mutableStateOf<Int?>(null) }
    fun addImage(name: String) {
        val id = nextId++
        rows = rows + G13ImageRow(id, name, "?", "?", "waiting for ID $id")
        scope.launch {
            delay(700)
            val width = 1024 + id * 256
            val height = 640 + id * 144
            rows = rows.map {
                if (it.id == id) it.copy(width = width.toString(), height = height.toString(), status = "loaded") else it
            }
        }
    }
    val columns = listOf(
        JTableColumn("id", width = 44.dp),
        JTableColumn("file"),
        JTableColumn("width", width = 60.dp),
        JTableColumn("height", width = 60.dp),
        JTableColumn("status"),
    )
    ScrollableExample {
        DemoSection("MediaTracker.addImage / waitForID") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                JButton("Add test.png", { addImage("test.png") })
                JButton("Drop photo.jpg", { addImage("photo.jpg") })
                JButton("Clear", {
                    rows = emptyList()
                    selectedRow = null
                })
            }
            JScrollPane(modifier = Modifier.fillMaxWidth().height(180.dp)) {
                JTable(
                    columns = columns,
                    rows = rows.map { listOf(it.id.toString(), it.file, it.width, it.height, it.status) },
                    selectedRow = selectedRow,
                    onSelectedRowChange = { selectedRow = it },
                )
            }
            HintText("Image dimensions arrive asynchronously, as if a background MediaTracker waiter filled them in.")
        }
        OutputBox("images = ${rows.size}   loaded = ${rows.count { it.status == "loaded" }}")
    }
}

// ---------------------------------------------------------------------------
// 13. MemoryImageSource
// ---------------------------------------------------------------------------

@Composable
fun MemoryImageSourceTip() {
    val look = LocalSwingLookAndFeel.current
    var frame by remember { mutableIntStateOf(0) }
    var running by remember { mutableStateOf(true) }
    var speed by remember { mutableIntStateOf(8) }
    LaunchedEffect(running, speed) {
        while (running) {
            delay((1000 / speed.coerceAtLeast(1)).toLong())
            frame += 1
        }
    }
    ScrollableExample {
        DemoSection("MemoryImageSource: animated pixel buffer") {
            Canvas(
                Modifier
                    .fillMaxWidth()
                    .height(190.dp)
                    .background(Color.Black),
            ) {
                val cells = 40
                val cellW = size.width / cells
                val cellH = size.height / cells
                for (y in 0 until cells) {
                    for (x in 0 until cells) {
                        val t = frame / 20f
                        val wave = sin((x + y) * 0.35f + t) * 0.5f + 0.5f
                        val red = (wave * 255).roundToInt().coerceIn(0, 255)
                        val green = ((1f - wave) * 220).roundToInt().coerceIn(0, 255)
                        val blue = ((x / cells.toFloat()) * 255).roundToInt().coerceIn(0, 255)
                        drawRect(
                            color = Color(red, green, blue),
                            topLeft = Offset(x * cellW, y * cellH),
                            size = Size(cellW + 1f, cellH + 1f),
                        )
                    }
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                JCheckBox("running", running, { running = it })
                JLabel("speed", fontWeight = null)
                JSlider(speed, { speed = it }, min = 1, max = 20, modifier = Modifier.width(160.dp))
            }
            HintText("Each frame regenerates the int[] pixels and pushes them through MemoryImageSource; the Canvas is the consumer.")
        }
        OutputBox("frame = $frame   pixels = 40x40   running = $running   look = ${look.name}")
    }
}

// ---------------------------------------------------------------------------
// 14. MenuBarBackground
// ---------------------------------------------------------------------------

@Composable
fun MenuBarBackgroundTip() {
    val look = LocalSwingLookAndFeel.current
    var textured by remember { mutableStateOf(true) }
    var log by remember { mutableStateOf("choose a menu item") }
    val menus = remember {
        listOf(
            JMenuModel(
                "File",
                listOf(
                    g13Action("JMenuItem1") { log = "File > JMenuItem1" },
                    g13Action("JMenuItem2") { log = "File > JMenuItem2" },
                    g13Action("JMenuItem3") { log = "File > JMenuItem3" },
                ),
            ),
            JMenuModel("Edit", listOf(g13Action("JMenuItem1") { log = "Edit > JMenuItem1" })),
            JMenuModel("Help", listOf(g13Action("About") { log = "Help > About" })),
        )
    }
    val barLook = remember(look) {
        look.copy(
            name = look.name + " (transparent menu bar)",
            colors = look.colors.copy(menuBarBackground = Color.Transparent),
        )
    }
    ScrollableExample {
        DemoSection("TexturePaint on JMenuBar") {
            JCheckBox("checker texture", textured, { textured = it })
            Box(Modifier.fillMaxWidth()) {
                if (textured) {
                    Canvas(Modifier.matchParentSize()) {
                        val cell = 6.dp.toPx()
                        drawRect(Color(0xFF32C896))
                        var i = 0
                        var y = 0f
                        while (y < size.height) {
                            var x = 0f
                            var j = 0
                            while (x < size.width) {
                                if ((i + j) % 2 == 0) {
                                    drawRect(Color(0xAA32C896), Offset(x, y), Size(cell, cell))
                                }
                                x += cell
                                j++
                            }
                            y += cell
                            i++
                        }
                    }
                }
                CompositionLocalProvider(LocalSwingLookAndFeel provides barLook) {
                    JMenuBar(menus, Modifier.fillMaxWidth())
                }
            }
            HintText("The menu bar itself is non-opaque; a checker TexturePaint is filled behind it.")
        }
        OutputBox(log)
    }
}

// ---------------------------------------------------------------------------
// 15. MenuBarLayout
// ---------------------------------------------------------------------------

@Composable
fun MenuBarLayoutTip() {
    var twoRows by remember { mutableStateOf(true) }
    var log by remember { mutableStateOf("MenuBarLayout(2, 2)") }
    fun menu(name: String) = JMenuModel(
        name,
        listOf(
            g13Action("JMenuItem1") { log = "$name > JMenuItem1" },
            g13Action("JMenuItem2") { log = "$name > JMenuItem2" },
            g13Action("JMenuItem3") { log = "$name > JMenuItem3" },
        ),
    )
    val titles = listOf("File", "Edit", "View", "Navigate", "Code", "Analyze", "Refactor", "Build", "Run", "Help")
    ScrollableExample {
        DemoSection("Wrapping menu bar") {
            JCheckBox("two rows", twoRows, { twoRows = it })
            Column(verticalArrangement = Arrangement.spacedBy(2.dp), modifier = Modifier.fillMaxWidth()) {
                if (twoRows) {
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        Box(Modifier.weight(1f)) { JMenuBar(titles.take(5).map { menu(it) }, Modifier.fillMaxWidth()) }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        Box(Modifier.weight(1f)) { JMenuBar(titles.drop(5).map { menu(it) }, Modifier.fillMaxWidth()) }
                    }
                } else {
                    Box(Modifier.fillMaxWidth().horizontalScroll(rememberScrollState())) {
                        JMenuBar(titles.map { menu(it) })
                    }
                }
            }
            HintText("Compare a single row (scrolling horizontally) with a two-row menu bar that wraps to the available width.")
        }
        OutputBox("rows = ${if (twoRows) 2 else 1}, hgap = 2, vgap = 2\n$log")
    }
}

// ---------------------------------------------------------------------------
// 16. MenuCancelMode
// ---------------------------------------------------------------------------

@Composable
fun MenuCancelModeTip() {
    var hideMenuTree by remember { mutableStateOf(true) }
    var log by remember { mutableStateOf("Test > JMenuItem1") }
    val menus = remember {
        listOf(
            JMenuModel(
                "Test",
                listOf(
                    g13Action("JMenuItem1") { log = "JMenuItem1" },
                    g13Action("JMenuItem2") { log = "JMenuItem2" },
                    JMenuItemModel.SubMenu(
                        "JMenu",
                        listOf(
                            g13Action("JMenuItem4") { log = "JMenu > JMenuItem4" },
                            g13Action("JMenuItem5") { log = "JMenu > JMenuItem5" },
                        ),
                    ),
                    g13Action("JMenuItem3") { log = "JMenuItem3" },
                ),
            ),
        )
    }
    ScrollableExample {
        DemoSection("Menu.cancelMode") {
            JRadioButton("hideMenuTree", hideMenuTree, { if (it) hideMenuTree = true })
            JRadioButton("hideLastSubmenu", !hideMenuTree, { if (it) hideMenuTree = false })
            HintText("Select a mode, then open Test > JMenu and press Escape or click outside to see the configured cancel behaviour.")
        }
        DemoSection("Sample menu bar") {
            JMenuBar(menus)
        }
        OutputBox(
            "Menu.cancelMode = ${if (hideMenuTree) "hideMenuTree" else "hideLastSubmenu"}\n" +
                "last action = $log",
        )
    }
}

// ---------------------------------------------------------------------------
// 17. MenuItemAcceleratorAlignment
// ---------------------------------------------------------------------------

@Composable
fun MenuItemAcceleratorAlignmentTip() {
    val entries = listOf(
        G13Entry("MenuItem", "alt N"),
        G13Entry("aaa", "alt ESCAPE"),
        G13Entry("12345", "alt ctrl SPACE"),
        G13Entry("c", "alt ctrl shift BACK_SPACE"),
    )
    var rightAlignDefault by remember { mutableStateOf(false) }
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("Default vs RightAlign") {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(Modifier.weight(1f)) {
                    JLabel("Default", Modifier.fillMaxWidth(), fontWeight = FontWeight.Bold)
                    JPanel(
                        Modifier.fillMaxWidth(),
                        background = look.colors.popupBackground,
                        border = SwingBorder.Line(look.colors.popupBorder),
                    ) {
                        Column(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                            G13MenuPreview(entries, rightAligned = rightAlignDefault)
                        }
                    }
                }
                Column(Modifier.weight(1f)) {
                    JLabel("RightAlign", Modifier.fillMaxWidth(), fontWeight = FontWeight.Bold)
                    JPanel(
                        Modifier.fillMaxWidth(),
                        background = look.colors.popupBackground,
                        border = SwingBorder.Line(look.colors.popupBorder),
                    ) {
                        Column(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                            G13MenuPreview(entries, rightAligned = true)
                        }
                    }
                }
            }
            JCheckBox("right-align the Default column too", rightAlignDefault, { rightAlignDefault = it })
            HintText("Stock JMenuItem alignment depends on the look and feel; RightAlignedAcceleratorItem always paints the accelerator at the trailing edge.")
        }
    }
}

// ---------------------------------------------------------------------------
// 18. MenuItemAcceleratorFont
// ---------------------------------------------------------------------------

@Composable
fun MenuItemAcceleratorFontTip() {
    val entries = listOf(
        G13Entry("MenuItem1", "1"),
        G13Entry("MenuItem2", "ctrl 2"),
        G13Entry("MenuItem3", "shift 3"),
        G13Entry("JCheckBoxMenuItem", "C"),
        G13Entry("JRadioButtonMenuItem", "R"),
    )
    var emphasize by remember { mutableStateOf(true) }
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("acceleratorFont and acceleratorForeground") {
            JCheckBox("change accelerator", emphasize, { emphasize = it })
            JPanel(
                Modifier.fillMaxWidth(),
                background = look.colors.popupBackground,
                border = SwingBorder.Line(look.colors.popupBorder),
            ) {
                Column(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    G13MenuPreview(entries, rightAligned = true, emphasize = emphasize)
                }
            }
            HintText("The checkbox switches the three MenuItem accelerator keys between the theme defaults and a 9pt accent font.")
        }
        OutputBox(
            if (emphasize) {
                "MenuItem.acceleratorFont = 9pt\nacceleratorForeground = ${look.colors.accent.toHexRgb()}"
            } else {
                "default accelerator font/foreground"
            },
        )
    }
}

// ---------------------------------------------------------------------------
// 19. MenuItemMinimumTextOffset
// ---------------------------------------------------------------------------

@Composable
fun MenuItemMinimumTextOffsetTip() {
    val look = LocalSwingLookAndFeel.current
    var minimumOffset by remember { mutableStateOf(true) }
    var strokeIndex by remember { mutableIntStateOf(2) }
    val strokes = listOf("0.5 pt", "0.75 pt", "1 pt", "1.5 pt", "2.25 pt", "3 pt")
    val strokeWidths = listOf(0.7f, 1f, 1.4f, 2f, 3f, 4f)
    ScrollableExample {
        DemoSection("RadioButtonMenuItem.margin") {
            JCheckBox("minimumTextOffset = 10", minimumOffset, { minimumOffset = it })
            JPanel(
                Modifier.fillMaxWidth(),
                background = look.colors.popupBackground,
                border = SwingBorder.Line(look.colors.popupBorder),
            ) {
                Column(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    strokes.forEachIndexed { index, label ->
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .height(26.dp)
                                .background(if (strokeIndex == index) look.colors.menuSelectionBackground.copy(alpha = 0.35f) else Color.Transparent)
                                .clickable { strokeIndex = index }
                                .padding(horizontal = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Box(
                                Modifier
                                    .width(if (minimumOffset) 22.dp else 30.dp)
                                    .height(18.dp),
                                contentAlignment = Alignment.CenterStart,
                            ) {
                                Canvas(Modifier.width(30.dp).height(18.dp)) {
                                    val y = size.height / 2f
                                    drawLine(
                                        color = look.colors.foreground,
                                        start = Offset(0f, y),
                                        end = Offset(size.width, y),
                                        strokeWidth = strokeWidths[index].dp.toPx(),
                                    )
                                }
                            }
                            JLabel(label, fontWeight = null, fontSize = 11.sp)
                        }
                    }
                }
            }
            HintText("The check icon is replaced by an EmptyIcon, the minimum text offset is 10 px and afterCheckIconGap/checkIconOffset are 0.")
        }
        OutputBox("minimumTextOffset = ${if (minimumOffset) 10 else 0}\nselected stroke = ${strokes[strokeIndex]}")
    }
}

// ---------------------------------------------------------------------------
// 20. MenuLocation
// ---------------------------------------------------------------------------

@Composable
fun MenuLocationTip() {
    val density = androidx.compose.ui.platform.LocalDensity.current
    var openFile by remember { mutableStateOf(false) }
    var openHamburger by remember { mutableStateOf(false) }
    var log by remember { mutableStateOf("submenuPopupOffsetX = -16, submenuPopupOffsetY = -3") }
    val fileMenu = listOf(
        g13Action("Item 1") { log = "Item 1"; openFile = false },
        g13Action("Item 2") { log = "Item 2"; openFile = false },
        JMenuItemModel.SubMenu("Bookmarks", listOf(g13Action("Bookmark A") { log = "Bookmark A"; openFile = false })),
        g13Action("Item 5") { log = "Item 5"; openFile = false },
    )
    val rightMenu = listOf(
        g13Action("Help 1") { log = "Help 1"; openHamburger = false },
        g13Action("Help 2") { log = "Help 2"; openHamburger = false },
        g13Action("Help 3") { log = "Help 3"; openHamburger = false },
    )
    ScrollableExample {
        DemoSection("Keep a popup inside the window") {
            BoxWithConstraints(
                Modifier
                    .fillMaxWidth()
                    .height(170.dp)
                    .background(LocalSwingLookAndFeel.current.colors.panelBackground)
                    .border(1.dp, LocalSwingLookAndFeel.current.colors.border),
            ) {
                val popupWidth = 150.dp
                val rightOffsetX = with(density) { (maxWidth - popupWidth).toPx().toInt() }
                Row(Modifier.fillMaxWidth().height(30.dp)) {
                    Box(
                        Modifier
                            .height(30.dp)
                            .clickable { openFile = !openFile; openHamburger = false }
                            .padding(horizontal = 10.dp),
                        contentAlignment = Alignment.Center,
                    ) { JLabel("File", fontWeight = null) }
                    Spacer(Modifier.weight(1f))
                    Box(
                        Modifier
                            .height(30.dp)
                            .clickable { openHamburger = !openHamburger; openFile = false }
                            .padding(horizontal = 10.dp),
                        contentAlignment = Alignment.Center,
                    ) { JLabel("☰", fontWeight = null) }
                }
                JPopupMenu(
                    entries = fileMenu,
                    visible = openFile,
                    onDismissRequest = { openFile = false },
                    offset = IntOffset(0, with(density) { 30.dp.toPx().toInt() }),
                    minWidth = popupWidth,
                )
                JPopupMenu(
                    entries = rightMenu,
                    visible = openHamburger,
                    onDismissRequest = { openHamburger = false },
                    offset = IntOffset(rightOffsetX, with(density) { 30.dp.toPx().toInt() }),
                    minWidth = popupWidth,
                )
            }
            HintText("The ☰ menu would overflow on the right, so its location is shifted left by the popup width.")
        }
        OutputBox(log)
    }
}

// ---------------------------------------------------------------------------
// 21. MenuSelectionIndicator
// ---------------------------------------------------------------------------

@Composable
private fun G13TopLevelMenu(
    title: String,
    selected: Boolean,
    onSelect: () -> Unit,
) {
    val look = LocalSwingLookAndFeel.current
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    Box(
        Modifier
            .height(28.dp)
            .hoverable(interaction)
            .clickable(onClick = onSelect)
            .background(
                when {
                    selected -> look.colors.menuSelectionBackground
                    hovered -> look.colors.menuHoverBackground
                    else -> look.colors.menuBarBackground
                },
            )
            .padding(horizontal = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        JLabel(
            title,
            fontWeight = null,
            color = if (selected) look.colors.menuSelectionForeground else look.colors.menuForeground,
        )
        if (selected) {
            Box(
                Modifier
                    .align(Alignment.BottomCenter)
                    .fillMaxWidth()
                    .height(2.dp)
                    .background(look.colors.accent),
            )
        }
    }
}

@Composable
fun MenuSelectionIndicatorTip() {
    val look = LocalSwingLookAndFeel.current
    var open by remember { mutableIntStateOf(-1) }
    var log by remember { mutableStateOf("menu selection cleared") }
    val titles = listOf("File", "Edit", "Help")
    val entries = remember {
        listOf(
            listOf(
                g13Action("Open") { log = "File > Open"; open = -1 },
                g13Action("Save") { log = "File > Save"; open = -1 },
            ),
            listOf(g13Action("Cut") { log = "Edit > Cut"; open = -1 }, g13Action("Copy") { log = "Edit > Copy"; open = -1 }),
            listOf(g13Action("About") { log = "Help > About"; open = -1 }),
        )
    }
    ScrollableExample {
        DemoSection("SelectionIndicatorMenuBar") {
            Box(Modifier.fillMaxWidth()) {
                Row(Modifier.fillMaxWidth().background(look.colors.menuBarBackground)) {
                    titles.forEachIndexed { index, title ->
                        G13TopLevelMenu(title, open == index) {
                            open = if (open == index) -1 else index
                        }
                    }
                }
                JPopupMenu(
                    entries = if (open in entries.indices) entries[open] else emptyList(),
                    visible = open in entries.indices,
                    onDismissRequest = { open = -1 },
                    offset = IntOffset(
                        (0 until open.coerceAtLeast(0)).sumOf { titles[it].length * 12 + 20 } + 4,
                        28,
                    ),
                )
            }
            HintText("The active top-level menu paints a selection background and an accent underline.")
        }
        DemoSection("Bottom menu bar highlight") {
            Row(
                Modifier
                    .fillMaxWidth()
                    .background(look.colors.menuBarBackground)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                titles.forEachIndexed { index, title ->
                    Box(
                        Modifier
                            .background(if (open == index) look.colors.menuSelectionBackground else Color.Transparent)
                            .clickable { open = if (open == index) -1 else index }
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                    ) {
                        JLabel(title, fontWeight = null)
                    }
                }
            }
        }
        OutputBox(log)
    }
}

// ---------------------------------------------------------------------------
// 22. MenuWithShadow
// ---------------------------------------------------------------------------

@Composable
fun MenuWithShadowTip() {
    val look = LocalSwingLookAndFeel.current
    var open by remember { mutableStateOf(false) }
    var shadow by remember { mutableStateOf(true) }
    var log by remember { mutableStateOf("File") }
    val items = listOf("Open", "Save", "Close", "Exit")
    ScrollableExample {
        DemoSection("Popup shadow") {
            JCheckBox("drop shadow", shadow, { shadow = it })
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(190.dp)
                    .background(look.colors.fieldBackground)
                    .border(1.dp, look.colors.fieldBorder),
            ) {
                Row(Modifier.fillMaxWidth().height(28.dp).background(look.colors.menuBarBackground)) {
                    Box(
                        Modifier
                            .height(28.dp)
                            .clickable { open = !open }
                            .padding(horizontal = 10.dp),
                        contentAlignment = Alignment.Center,
                    ) { JLabel("File", fontWeight = null) }
                }
                if (open) {
                    Column(
                        Modifier
                            .align(Alignment.TopStart)
                            .offset(x = 4.dp, y = 30.dp)
                            .width(150.dp)
                            .then(if (shadow) Modifier.shadow(10.dp, RoundedCornerShape(2.dp)) else Modifier)
                            .background(look.colors.popupBackground)
                            .border(1.dp, look.colors.popupBorder),
                    ) {
                        items.forEach { item ->
                            Box(
                                Modifier
                                    .fillMaxWidth()
                                    .height(26.dp)
                                    .clickable {
                                        log = "File > $item"
                                        open = false
                                    }
                                    .padding(horizontal = 8.dp),
                                contentAlignment = Alignment.CenterStart,
                            ) { JLabel(item, fontWeight = null) }
                        }
                    }
                }
            }
            HintText("The popup is a real composable surface, so it can cast a shadow over the content behind it.")
        }
        OutputBox(log)
    }
}

// ---------------------------------------------------------------------------
// 23. MetalTheme
// ---------------------------------------------------------------------------

@Composable
fun MetalThemeTip() {
    val base = LocalSwingLookAndFeel.current
    var frameCount by remember { mutableIntStateOf(2) }
    var selectedFrame by remember { mutableIntStateOf(0) }
    var colorIndex by remember { mutableIntStateOf(0) }
    val titleColors = listOf(Color(0xFF2E7D32), Color(0xFFEF6C00), Color(0xFFFFFFFF))
    val names = listOf("green", "orange", "white")
    val themed = remember(base, colorIndex) {
        base.copy(
            name = "MetalTheme title",
            colors = base.colors.copy(titleBarForeground = titleColors[colorIndex]),
        )
    }
    ScrollableExample {
        DemoSection("InternalFrame title colour") {
            JComboBox(names, colorIndex, { colorIndex = it }, modifier = Modifier.widthIn(max = 200.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                JButton("Add frame", { frameCount += 1 })
                JButton("Remove frame", { if (frameCount > 1) frameCount -= 1 })
            }
            CompositionLocalProvider(LocalSwingLookAndFeel provides themed) {
                JDesktopPane(Modifier.fillMaxWidth().height(230.dp)) {
                    repeat(frameCount) { index ->
                        JInternalFrame(
                            title = "JInternalFrame ${index + 1}",
                            modifier = Modifier.offset(x = (10 + 60 * (index % 3)).dp, y = (8 + 80 * (index / 3)).dp),
                            closable = false,
                            resizable = false,
                            selected = index == selectedFrame,
                            onSelected = { selectedFrame = index },
                        ) {
                            Row(
                                Modifier.padding(6.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                JLabel("label", fontWeight = null)
                                JButton("button", {})
                            }
                        }
                    }
                }
            }
            HintText("The selected colour is injected into the InternalFrame title pane, exactly where a custom MetalTheme would supply it.")
        }
        OutputBox("titlePane foreground = ${names[colorIndex]} ${titleColors[colorIndex].toHexRgb()}\nframes = $frameCount, selected = ${selectedFrame + 1}")
    }
}

// ---------------------------------------------------------------------------
// 24. MiddleXOfRootNodeIcon
// ---------------------------------------------------------------------------

@Composable
fun MiddleXOfRootNodeIconTip() {
    val look = LocalSwingLookAndFeel.current
    var centered by remember { mutableStateOf(true) }
    val root = remember {
        JTreeNode("Root", listOf(JTreeNode("colors"), JTreeNode("sports"), JTreeNode("music")))
    }
    val rootIcon = remember(centered) { G13RootIcon(Color(0x5522AA55), centered) }
    ScrollableExample {
        DemoSection("Root node icon alignment") {
            JCheckBox("center the root icon", centered, { centered = it })
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Column(Modifier.weight(1f)) {
                    JLabel("normal", fontWeight = FontWeight.Bold)
                    JPanel(
                        Modifier.fillMaxWidth().height(150.dp),
                        background = look.colors.fieldBackground,
                        border = SwingBorder.Line(look.colors.fieldBorder),
                    ) {
                        JTree(root, Modifier.fillMaxSize())
                    }
                }
                Column(Modifier.weight(1f)) {
                    JLabel("centered", fontWeight = FontWeight.Bold)
                    JPanel(
                        Modifier.fillMaxWidth().height(150.dp),
                        background = look.colors.fieldBackground,
                        border = SwingBorder.Line(look.colors.fieldBorder),
                    ) {
                        JTree(
                            remember(root, rootIcon) { JTreeNode("Root", root.children, icon = rootIcon) },
                            Modifier.fillMaxSize(),
                        )
                    }
                }
            }
            HintText("The original widens the root icon to 32 px and adds half the extra width to the tree border. Here the custom Painter offsets the block instead.")
        }
        OutputBox("root icon width = ${if (centered) "32 px equivalent (centered)" else "14 px"}\nleft icon colour = #44AA44")
    }
}

// ---------------------------------------------------------------------------
// 25. MidiPlayer
// ---------------------------------------------------------------------------

@Composable
fun MidiPlayerTip() {
    var position by remember { mutableFloatStateOf(0f) }
    var playing by remember { mutableStateOf(false) }
    val length = 1000f
    LaunchedEffect(playing) {
        while (playing && position < length) {
            delay(50)
            position = (position + 12.5f).coerceAtMost(length)
            if (position >= length) playing = false
        }
    }
    ScrollableExample {
        DemoSection("Sequencer timeline") {
            JTextArea(
                value = "Wolfgang Amadeus Mozart\nPiano Sonata No. 11 in A major, K 331\n(Turkish Rondo)",
                onValueChange = {},
                editable = false,
                rows = 3,
                modifier = Modifier.fillMaxWidth(),
            )
            JSlider(position.roundToInt(), { position = it.toFloat() }, min = 0, max = length.toInt(), modifier = Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                JButton(if (playing) "Pause" else "Play", {
                    if (!playing && position >= length) position = 0f
                    playing = !playing
                })
                JButton("Stop", {
                    playing = false
                    position = 0f
                })
                JLabel("tick ${position.roundToInt()} / ${length.toInt()}", fontWeight = null)
            }
            HintText("Playback is simulated on the Compose clock; the slider seeks by setting the sequencer tick position.")
        }
        OutputBox("state = ${if (playing) "running" else "stopped"}   position = ${position.roundToInt()}")
    }
}

// ---------------------------------------------------------------------------
// 26. MidiSystem
// ---------------------------------------------------------------------------

@Composable
fun MidiSystemTip() {
    var status by remember { mutableIntStateOf(0) } // 0 stopped, 1 running, 2 paused
    var tick by remember { mutableIntStateOf(0) }
    LaunchedEffect(status) {
        while (status == 1) {
            delay(60)
            tick = (tick + 1).coerceAtMost(100)
            if (tick == 100) status = 0
        }
    }
    ScrollableExample {
        DemoSection("MidiSystem sequencer buttons") {
            JTextArea(
                value = "Wolfgang Amadeus Mozart\nPiano Sonata No. 11 in A major, K 331\n(Turkish Rondo)",
                onValueChange = {},
                editable = false,
                rows = 3,
                modifier = Modifier.fillMaxWidth(),
            )
            JProgressBar(tick, modifier = Modifier.fillMaxWidth(), stringPainted = true, string = "tick $tick / 100")
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                JButton("start", { status = 1 }, enabled = status != 1)
                JButton("pause", { status = 2 }, enabled = status == 1)
                JButton("reset", {
                    status = 0
                    tick = 0
                })
            }
            HintText("start opens the sequencer, pause freezes its tick position and reset returns to zero.")
        }
        OutputBox("sequencer = ${when (status) { 1 -> "running"; 2 -> "paused"; else -> "stopped" }}   tick = $tick")
    }
}

// ---------------------------------------------------------------------------
// 27. MillisToDecideToPopup
// ---------------------------------------------------------------------------

@Composable
fun MillisToDecideToPopupTip() {
    val scope = rememberCoroutineScope()
    var decideMillis by remember { mutableIntStateOf(500) }
    var popupMillis by remember { mutableIntStateOf(1500) }
    var progress by remember { mutableIntStateOf(0) }
    var monitorVisible by remember { mutableStateOf(false) }
    var running by remember { mutableStateOf(false) }
    var runId by remember { mutableIntStateOf(0) }
    var log by remember { mutableStateOf("ready") }
    fun run() {
        val id = ++runId
        running = true
        progress = 0
        monitorVisible = false
        log = "worker started; decide=$decideMillis popup=$popupMillis"
        scope.launch {
            delay(decideMillis.toLong())
            if (runId == id && running) {
                delay(popupMillis.toLong().coerceAtLeast(0))
                if (runId == id && running) monitorVisible = true
            }
            for (step in 1..20) {
                if (runId != id) return@launch
                delay(100)
                progress = step * 5
            }
            monitorVisible = false
            running = false
            log = "worker done; monitor shown=${monitorVisible}"
        }
    }
    ScrollableExample {
        DemoSection("ProgressMonitor timing") {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                JLabel("MillisToDecideToPopup:", Modifier.width(150.dp), fontWeight = null)
                JSpinner(decideMillis, { decideMillis = it }, min = 0, max = 5000, step = 100)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                JLabel("MillisToPopup:", Modifier.width(150.dp), fontWeight = null)
                JSpinner(popupMillis, { popupMillis = it }, min = 0, max = 5000, step = 100)
            }
            JButton("run", { run() }, enabled = !running)
            if (monitorVisible) {
                JPanel(
                    Modifier.fillMaxWidth(),
                    border = SwingBorder.Titled("message"),
                ) {
                    Column(Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        JLabel("note: processing chunk ${progress / 5} of 20", fontWeight = null)
                        JProgressBar(progress, modifier = Modifier.fillMaxWidth(), stringPainted = true)
                    }
                }
            }
            HintText("The monitor appears only if the task is still running after the decide delay, then waits the popup delay.")
        }
        OutputBox("$log\nprogress = $progress%   monitor = $monitorVisible")
    }
}

// ---------------------------------------------------------------------------
// 28. MiniMap
// ---------------------------------------------------------------------------

@Composable
fun MiniMapTip() {
    val look = LocalSwingLookAndFeel.current
    val scope = rememberCoroutineScope()
    var showMiniMap by remember { mutableStateOf(true) }
    val scroll = rememberScrollState()
    val text = remember {
        (1..60).joinToString("\n") { line ->
            "line ${g13Two(line)}  " + "Lorem ipsum dolor sit amet, consectetur adipiscing elit. ".repeat(if (line % 4 == 0) 2 else 1)
        }
    }
    ScrollableExample {
        DemoSection("Editor and minimap") {
            JCheckBox("show minimap", showMiniMap, { showMiniMap = it })
            Row(Modifier.fillMaxWidth().height(200.dp)) {
                JScrollPane(
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    verticalScrollState = scroll,
                    border = SwingBorder.Line(look.colors.fieldBorder),
                ) {
                    JTextArea(text, {}, editable = false, lineWrap = false, rows = 30, modifier = Modifier.fillMaxWidth())
                }
                if (showMiniMap) {
                    Canvas(
                        Modifier
                            .width(58.dp)
                            .fillMaxHeight()
                            .background(look.colors.fieldBackground)
                            .border(1.dp, look.colors.fieldBorder)
                            .pointerInput(scroll.maxValue) {
                                detectTapGestures { point ->
                                    val fraction = (point.y / size.height).coerceIn(0f, 1f)
                                    scope.launch { scroll.scrollTo((fraction * scroll.maxValue).roundToInt()) }
                                }
                            },
                    ) {
                        val lineCount = 60
                        val lineHeight = size.height / lineCount
                        for (line in 0 until lineCount) {
                            val widthFraction = when {
                                line % 7 == 0 -> 0.9f
                                line % 3 == 0 -> 0.72f
                                else -> 0.5f
                            }
                            drawRect(
                                color = look.colors.foreground.copy(alpha = 0.45f),
                                topLeft = Offset(3.dp.toPx(), line * lineHeight + 1f),
                                size = Size((size.width - 6.dp.toPx()) * widthFraction, (lineHeight - 1.2f).coerceAtLeast(0.6f)),
                            )
                        }
                        val viewportFraction = scroll.viewportSize.toFloat() / (scroll.viewportSize + scroll.maxValue).coerceAtLeast(1)
                        val windowHeight = (size.height * viewportFraction).coerceIn(12.dp.toPx(), size.height)
                        val maxTop = (size.height - windowHeight).coerceAtLeast(0f)
                        val top = if (scroll.maxValue <= 0) 0f else maxTop * scroll.value / scroll.maxValue
                        drawRect(
                            color = look.colors.accent.copy(alpha = 0.22f),
                            topLeft = Offset(0f, top),
                            size = Size(size.width, windowHeight),
                        )
                        drawRect(
                            color = look.colors.accent,
                            topLeft = Offset(0f, top),
                            size = Size(size.width, windowHeight),
                            style = Stroke(1.dp.toPx()),
                        )
                    }
                }
            }
            HintText("The mini map redraws with a viewport window; click it to jump to another part of the document.")
        }
        OutputBox("scroll = ${scroll.value} / ${scroll.maxValue}   minimap = $showMiniMap")
    }
}

// ---------------------------------------------------------------------------
// 29. MinimalHTMLWriter
// ---------------------------------------------------------------------------

@Composable
fun MinimalHTMLWriterTip() {
    val look = LocalSwingLookAndFeel.current
    var showMarkup by remember { mutableStateOf(true) }
    var greenIndex by remember { mutableIntStateOf(1) }
    val greenColors = listOf("00C800", "008800", "00A0A0")
    val greenNames = listOf("bright green", "dark green", "teal")
    val html = "<html><body><p><font color='#FF0000'>red</font> " +
        "<font color='#${greenColors[greenIndex]}'>green</font>, " +
        "<font color='#0000FF'>blue</font>.</p></body></html>"
    val styled = buildAnnotatedString {
        withStyle(SpanStyle(color = Color(0xFFFF0000))) { append("red") }
        append(" ")
        withStyle(SpanStyle(color = Color(0xFF000000.toInt() or greenColors[greenIndex].toInt(16)))) { append("green") }
        append(", ")
        withStyle(SpanStyle(color = Color(0xFF0000FF))) { append("blue") }
        append(".")
    }
    ScrollableExample {
        DemoSection("StyledDocument -> minimal HTML") {
            JComboBox(greenNames, greenIndex, { greenIndex = it }, modifier = Modifier.widthIn(max = 220.dp))
            JPanel(
                Modifier.fillMaxWidth(),
                background = look.colors.fieldBackground,
                border = SwingBorder.Line(look.colors.fieldBorder),
            ) {
                JTextPane(styled, Modifier.fillMaxWidth(), editable = false)
            }
            JCheckBox("show generated HTML", showMarkup, { showMarkup = it })
            if (showMarkup) {
                JTextArea(html, {}, editable = false, rows = 4, modifier = Modifier.fillMaxWidth())
            }
            JEditorPane(html, modifier = Modifier.fillMaxWidth(), contentType = JEditorContentType.Html)
            HintText("Only style spans, paragraphs and font colours are emitted; everything else in the StyledDocument is dropped.")
        }
    }
}

// ---------------------------------------------------------------------------
// 30. MinimumFrame
// ---------------------------------------------------------------------------

@Composable
fun MinimumFrameTip() {
    val density = androidx.compose.ui.platform.LocalDensity.current
    var width by remember { mutableFloatStateOf(280f) }
    var height by remember { mutableFloatStateOf(180f) }
    var enforceDuringResize by remember { mutableStateOf(true) }
    var initialMinimumApplied by remember { mutableStateOf(false) }
    val minWidth = 300f
    val minHeight = 200f
    fun applyLegacyMinimum() {
        width = maxOf(width, minWidth)
        height = maxOf(height, minHeight)
        initialMinimumApplied = true
    }
    ScrollableExample {
        DemoSection("Minimum window size") {
            JCheckBox("minimum size $minWidth x $minHeight (legacy)", initialMinimumApplied, {
                initialMinimumApplied = it
                if (it) applyLegacyMinimum()
            })
            JCheckBox("setMinimumSize during resize", enforceDuringResize, { enforceDuringResize = it })
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(250.dp)
                    .background(LocalSwingLookAndFeel.current.colors.desktopBackground),
            ) {
                Box(
                    Modifier
                        .width(width.dp)
                        .height(height.dp)
                        .background(LocalSwingLookAndFeel.current.colors.panelBackground)
                        .border(1.dp, LocalSwingLookAndFeel.current.colors.windowBorder),
                ) {
                    Column(Modifier.fillMaxSize()) {
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .height(22.dp)
                                .background(LocalSwingLookAndFeel.current.colors.titleBarBackground),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            JLabel(
                                "the minimum size of this window",
                                Modifier.padding(horizontal = 4.dp),
                                color = LocalSwingLookAndFeel.current.colors.titleBarForeground,
                                fontWeight = null,
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                            JLabel("${width.roundToInt()} x ${height.roundToInt()}", fontWeight = null)
                        }
                    }
                    Box(
                        Modifier
                            .align(Alignment.BottomEnd)
                            .size(16.dp)
                            .background(LocalSwingLookAndFeel.current.colors.controlShadow)
                            .pointerInput(enforceDuringResize) {
                                detectDragGestures { change, drag ->
                                    change.consume()
                                    val dw = drag.x / density.density
                                    val dh = drag.y / density.density
                                    val nextW = width + dw
                                    val nextH = height + dh
                                    width = if (enforceDuringResize) nextW.coerceIn(minWidth, 420f) else nextW.coerceIn(120f, 420f)
                                    height = if (enforceDuringResize) nextH.coerceIn(minHeight, 260f) else nextH.coerceIn(80f, 260f)
                                }
                            },
                    )
                }
            }
            HintText("Drag the bottom-right grip. The legacy checkbox only enforces the size once, matching initFrameSize.")
        }
        OutputBox("size = ${width.roundToInt()} x ${height.roundToInt()}   min = ${if (enforceDuringResize) "$minWidth x $minHeight" else "disabled"}")
    }
}

// ---------------------------------------------------------------------------
// 31. MinimumThumbRatio
// ---------------------------------------------------------------------------

@Composable
fun MinimumThumbRatioTip() {
    val text = remember { (0 until 300).joinToString("\n") { "line $it" } }
    ScrollableExample {
        DemoSection("getMinimumThumbSize -> height / 12") {
            Row(Modifier.fillMaxWidth().height(190.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Column(Modifier.weight(1f).fillMaxHeight()) {
                    JLabel("default", fontWeight = FontWeight.Bold)
                    Row(Modifier.fillMaxSize()) {
                        val scroll = rememberScrollState()
                        JScrollPane(
                            modifier = Modifier.weight(1f).fillMaxHeight(),
                            verticalScrollBarPolicy = SwingScrollBarPolicy.Never,
                            verticalScrollState = scroll,
                        ) {
                            JTextArea(text, {}, editable = false, lineWrap = false, rows = 40, modifier = Modifier.fillMaxWidth())
                        }
                        G13CustomScrollBar(scroll, minimumRatio = 0f)
                    }
                }
                Column(Modifier.weight(1f).fillMaxHeight()) {
                    JLabel("ratio 1/12", fontWeight = FontWeight.Bold)
                    Row(Modifier.fillMaxSize()) {
                        val scroll = rememberScrollState()
                        JScrollPane(
                            modifier = Modifier.weight(1f).fillMaxHeight(),
                            verticalScrollBarPolicy = SwingScrollBarPolicy.Never,
                            verticalScrollState = scroll,
                        ) {
                            JTextArea(text, {}, editable = false, lineWrap = false, rows = 40, modifier = Modifier.fillMaxWidth())
                        }
                        G13CustomScrollBar(scroll, minimumRatio = 1f / 12f)
                    }
                }
            }
            HintText("The right scroll bar never shrinks below one twelfth of the track, so long documents keep a grabbable thumb.")
        }
    }
}

// ---------------------------------------------------------------------------
// 32. MinimumThumbSize
// ---------------------------------------------------------------------------

@Composable
fun MinimumThumbSizeTip() {
    val text = remember { (0 until 300).joinToString("\n") { "line $it" } }
    ScrollableExample {
        DemoSection("ScrollBar.minimumThumbSize = 32 x 32") {
            Row(Modifier.fillMaxWidth().height(190.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Column(Modifier.weight(1f).fillMaxHeight()) {
                    JLabel("default", fontWeight = FontWeight.Bold)
                    Row(Modifier.fillMaxSize()) {
                        val scroll = rememberScrollState()
                        JScrollPane(
                            modifier = Modifier.weight(1f).fillMaxHeight(),
                            verticalScrollBarPolicy = SwingScrollBarPolicy.Never,
                            verticalScrollState = scroll,
                        ) {
                            JTextArea(text, {}, editable = false, lineWrap = false, rows = 40, modifier = Modifier.fillMaxWidth())
                        }
                        G13CustomScrollBar(scroll)
                    }
                }
                Column(Modifier.weight(1f).fillMaxHeight()) {
                    JLabel("minimum 32 dp", fontWeight = FontWeight.Bold)
                    Row(Modifier.fillMaxSize()) {
                        val scroll = rememberScrollState()
                        JScrollPane(
                            modifier = Modifier.weight(1f).fillMaxHeight(),
                            verticalScrollBarPolicy = SwingScrollBarPolicy.Never,
                            verticalScrollState = scroll,
                        ) {
                            JTextArea(text, {}, editable = false, lineWrap = false, rows = 40, modifier = Modifier.fillMaxWidth())
                        }
                        G13CustomScrollBar(scroll, minimumSize = 32.dp)
                    }
                }
            }
            HintText("The right thumb keeps a 32 dp minimum, independent of the document length.")
        }
    }
}

// ---------------------------------------------------------------------------
// 33. MnemonicToolTip
// ---------------------------------------------------------------------------

@Composable
fun MnemonicToolTipTip() {
    val look = LocalSwingLookAndFeel.current
    var firstIndex by remember { mutableIntStateOf(4) }
    var secondIndex by remember { mutableIntStateOf(0) }
    val keys = remember { listOf(Key.A, Key.B, Key.C, Key.D, Key.E, Key.F, Key.G, Key.H, Key.I, Key.J, Key.K) }
    fun next(index: Int) = if (index == keys.lastIndex) -1 else index + 1
    fun shortcut(index: Int) = if (index < 0) "none" else "Alt+${'A' + index}"
    fun tooltip(index: Int) = if (index < 0) "tooltip" else "tooltip (${shortcut(index)})"
    val secondText = "abcdefghijk"
    val annotated = buildAnnotatedString {
        append(secondText)
        if (secondIndex >= 0) addStyle(SpanStyle(textDecoration = TextDecoration.Underline), secondIndex, secondIndex + 1)
    }
    ScrollableExample(Modifier.onPreviewKeyEvent { event ->
        if (event.type != KeyEventType.KeyDown || !event.isAltPressed) return@onPreviewKeyEvent false
        val pressed = keys.indexOf(event.key)
        if (pressed < 0) return@onPreviewKeyEvent false
        when (pressed) {
            firstIndex -> firstIndex = next(firstIndex)
            secondIndex -> secondIndex = next(secondIndex)
            else -> return@onPreviewKeyEvent false
        }
        true
    }) {
        DemoSection("Tooltip that shows the mnemonic") {
            JButton(
                "Hello World",
                { firstIndex = next(firstIndex) },
                toolTipText = tooltip(firstIndex),
            )
            Spacer(Modifier.height(12.dp))
            JButton(
                secondText,
                { secondIndex = next(secondIndex) },
                toolTipText = tooltip(secondIndex),
            )
            JToolTip(tooltip(secondIndex), Modifier.padding(top = 4.dp))
            HintText("Focus a button and press the displayed shortcut, or click it. Its mnemonic cycles through K, clears, and starts again at A.")
        }
        DemoSection("Custom MnemonicToolTip content") {
            JPanel(
                Modifier.fillMaxWidth(),
                background = look.colors.tooltipBackground,
                border = SwingBorder.Line(look.colors.tooltipBorder),
            ) {
                JTextPane(annotated, Modifier.fillMaxWidth(), enabled = true)
            }
            OutputBox("Hello World -> ${shortcut(firstIndex)}\nabcdefghijk -> ${shortcut(secondIndex)}")
        }
    }
}

// ---------------------------------------------------------------------------
// 34. ModalInternalFrame
// ---------------------------------------------------------------------------

@Composable
fun ModalInternalFrameTip() {
    var dialogVisible by remember { mutableStateOf(false) }
    var frameCount by remember { mutableIntStateOf(1) }
    var selectedFrame by remember { mutableIntStateOf(0) }
    var log by remember { mutableStateOf("desktop ready") }
    fun addFrame() {
        frameCount += 1
        selectedFrame = frameCount - 1
        log = "new internal frame #$frameCount"
    }
    ScrollableExample {
        DemoSection("Modal internal frame") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                JButton("New Frame", { addFrame() })
                JButton("Beep", { log = "DefaultEditorKit.BeepAction" })
            }
            JDesktopPane(Modifier.fillMaxWidth().height(230.dp)) {
                repeat(frameCount) { index ->
                    JInternalFrame(
                        title = if (index == 0) "Button" else "frame $index",
                        modifier = Modifier.offset(x = (16 + 26 * index).dp, y = (12 + 24 * index).dp),
                        closable = index != 0,
                        resizable = false,
                        selected = index == selectedFrame,
                        onSelected = { selectedFrame = index },
                        onClose = {
                            frameCount = (frameCount - 1).coerceAtLeast(1)
                            selectedFrame = selectedFrame.coerceAtMost(frameCount - 1)
                            log = "closed frame $index"
                        },
                    ) {
                        if (index == 0) {
                            Column(Modifier.padding(8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                JButton("Show", {
                                    dialogVisible = true
                                    log = "modal3: showInternalMessageDialog"
                                })
                                JLabel("blocks the desktop", fontWeight = null, fontSize = 11.sp)
                            }
                        } else {
                            JLabel("new frame", Modifier.padding(8.dp), fontWeight = null)
                        }
                    }
                }
            }
            HintText("While the dialog is open the internal frames cannot be used; the dialog is the modal glass pane.")
        }
        OutputBox(log)
    }
    JDialog(
        visible = dialogVisible,
        onDismissRequest = {
            dialogVisible = false
            log = "modal3 closed"
        },
        title = "modal3",
        modal = true,
        width = 260.dp,
    ) {
        Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            JLabel("Hello, World", fontWeight = null)
            JButton("OK", {
                dialogVisible = false
                log = "modal3: OK"
            }, modifier = Modifier.align(Alignment.End))
        }
    }
}

// ---------------------------------------------------------------------------
// 35. MosaicImageFilter
// ---------------------------------------------------------------------------

@Composable
fun MosaicImageFilterTip() {
    var block by remember { mutableIntStateOf(16) }
    var mosaicEnabled by remember { mutableStateOf(true) }
    val gradientStart = Color(0xFF1B5E20)
    val gradientEnd = Color(0xFFFF8F00)
    fun sampleColor(t: Float): Color = g13Mix(gradientStart, gradientEnd, t)
    ScrollableExample {
        DemoSection("MosaicImageFilter") {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                JCheckBox("mosaic", mosaicEnabled, { mosaicEnabled = it })
                JLabel("block = $block", fontWeight = null)
                JSlider(block, { block = it.coerceAtLeast(1) }, min = 1, max = 48, modifier = Modifier.width(170.dp))
            }
            JSplitPane(
                first = {
                    Canvas(Modifier.fillMaxSize()) {
                        val stripes = 48
                        for (i in 0 until stripes) {
                            drawRect(
                                color = sampleColor(i / stripes.toFloat()),
                                topLeft = Offset(size.width * i / stripes, 0f),
                                size = Size(size.width / stripes + 1f, size.height),
                            )
                        }
                    }
                },
                second = {
                    Canvas(Modifier.fillMaxSize()) {
                        if (!mosaicEnabled) {
                            val stripes = 48
                            for (i in 0 until stripes) {
                                drawRect(
                                    color = sampleColor(i / stripes.toFloat()),
                                    topLeft = Offset(size.width * i / stripes, 0f),
                                    size = Size(size.width / stripes + 1f, size.height),
                                )
                            }
                        } else {
                            val cell = block.dp.toPx().coerceAtLeast(4f)
                            var y = 0f
                            while (y < size.height) {
                                var x = 0f
                                while (x < size.width) {
                                    drawRect(
                                        color = sampleColor((x + cell / 2f) / size.width),
                                        topLeft = Offset(x, y),
                                        size = Size(cell + 1f, cell + 1f),
                                    )
                                    x += cell
                                }
                                y += cell
                            }
                        }
                    }
                },
                modifier = Modifier.fillMaxWidth().height(170.dp),
                dividerLocation = 0.5f,
            )
            HintText("The right side averages each block before painting, the same idea as MosaicImageFilter(16) over an ImageProducer.")
        }
        OutputBox("block size = $block px   filter = ${if (mosaicEnabled) "MosaicImageFilter($block)" else "none"}")
    }
}

// ---------------------------------------------------------------------------
// 36. MouseClickVisualizer
// ---------------------------------------------------------------------------

@Composable
fun MouseClickVisualizerTip() {
    var left by remember { mutableStateOf(false) }
    var middle by remember { mutableStateOf(false) }
    var right by remember { mutableStateOf(false) }
    var wheelOffset by remember { mutableFloatStateOf(0f) }
    var wheelPulse by remember { mutableIntStateOf(0) }
    var log by remember { mutableStateOf("press a mouse button over the icon") }
    LaunchedEffect(wheelPulse) {
        if (wheelPulse > 0) {
            delay(280)
            wheelOffset = 0f
        }
    }
    ScrollableExample {
        DemoSection("Mouse button visualizer") {
            Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                Canvas(
                    Modifier
                        .size(96.dp, 140.dp)
                        .pointerInput(Unit) {
                            awaitPointerEventScope {
                                while (true) {
                                    val event = awaitPointerEvent()
                                    when (event.type) {
                                        PointerEventType.Press -> {
                                            left = event.buttons.isPrimaryPressed
                                            middle = event.buttons.isTertiaryPressed
                                            right = event.buttons.isSecondaryPressed
                                            log = buildString {
                                                if (left) append("Pressed: LEFT\n")
                                                if (middle) append("Pressed: MIDDLE\n")
                                                if (right) append("Pressed: RIGHT\n")
                                            }.ifEmpty { "Pressed: NOBUTTON" }
                                        }
                                        PointerEventType.Release -> {
                                            val released = buildString {
                                                if (left) append("Released: LEFT\n")
                                                if (middle) append("Released: MIDDLE\n")
                                                if (right) append("Released: RIGHT\n")
                                            }
                                            left = false
                                            middle = false
                                            right = false
                                            log = released.ifEmpty { "Released" }
                                        }
                                        PointerEventType.Scroll -> {
                                            val delta = event.changes.firstOrNull()?.scrollDelta?.y ?: 0f
                                            if (delta != 0f) {
                                                wheelOffset = if (delta < 0f) -7f else 7f
                                                wheelPulse += 1
                                                log = "Wheel Moved: ${if (delta < 0f) "UP" else "DOWN"} (Amount: $delta)"
                                            }
                                        }
                                    }
                                }
                            }
                        },
                ) {
                    val bodyWidth = size.width
                    val bodyHeight = size.height
                    val stroke = 2.dp.toPx()
                    val radius = 26.dp.toPx()
                    drawRoundRect(
                        color = Color.White,
                        topLeft = Offset(stroke, stroke),
                        size = Size(bodyWidth - stroke * 2, bodyHeight - stroke * 2),
                        cornerRadius = CornerRadius(radius, radius),
                    )
                    val halfW = (bodyWidth - stroke * 2) / 2f
                    val halfH = (bodyHeight - stroke * 2) / 2.2f
                    if (left) {
                        drawRect(Color(0xFF64B5F6), Offset(stroke, stroke), Size(halfW, halfH))
                    }
                    if (right) {
                        drawRect(Color(0xFF64B5F6), Offset(stroke + halfW, stroke), Size(halfW, halfH))
                    }
                    if (middle) {
                        drawRect(Color(0xFFFFB74D), Offset(stroke, stroke), Size(halfW, halfH))
                    }
                    drawRoundRect(
                        color = Color(0xFF263238),
                        topLeft = Offset(stroke, stroke),
                        size = Size(bodyWidth - stroke * 2, bodyHeight - stroke * 2),
                        cornerRadius = CornerRadius(radius, radius),
                        style = Stroke(stroke),
                    )
                    drawLine(Color(0xFF263238), Offset(bodyWidth / 2f, stroke), Offset(bodyWidth / 2f, stroke + halfH), stroke)
                    drawLine(Color(0xFF263238), Offset(stroke, stroke + halfH), Offset(bodyWidth - stroke, stroke + halfH), stroke)
                    drawRoundRect(
                        color = if (middle) Color(0xFFFFB74D) else Color(0xFF90A4AE),
                        topLeft = Offset(bodyWidth / 2f - 6.dp.toPx(), stroke + halfH * 0.35f + wheelOffset),
                        size = Size(12.dp.toPx(), 34.dp.toPx()),
                        cornerRadius = CornerRadius(6.dp.toPx(), 6.dp.toPx()),
                    )
                }
            }
            HintText("Left, middle and right presses light up their button; wheel movement shifts the wheel for a moment.")
            OutputBox(log)
        }
    }
}

// ---------------------------------------------------------------------------
// 37. MouseInfo
// ---------------------------------------------------------------------------

@Composable
fun MouseInfoTip() {
    val look = LocalSwingLookAndFeel.current
    var position by remember { mutableStateOf(IntOffset(0, 0)) }
    var inside by remember { mutableStateOf(false) }
    ScrollableExample {
        DemoSection("MouseInfo.getPointerInfo()") {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .background(look.colors.fieldBackground)
                    .border(1.dp, look.colors.fieldBorder)
                    .pointerInput(Unit) {
                        awaitPointerEventScope {
                            while (true) {
                                val event = awaitPointerEvent()
                                if (event.type == PointerEventType.Exit) {
                                    inside = false
                                } else {
                                    event.changes.firstOrNull()?.position?.let { p ->
                                        position = IntOffset(p.x.roundToInt(), p.y.roundToInt())
                                        inside = true
                                    }
                                }
                            }
                        }
                    },
            ) {
                Canvas(Modifier.fillMaxSize()) {
                    if (inside) {
                        val x = position.x.toFloat()
                        val y = position.y.toFloat()
                        drawCircle(Color(0xFF1E88E5), 10.dp.toPx(), Offset(x, y))
                        drawLine(Color(0xFF1E88E5), Offset(x, y), Offset(x + 28.dp.toPx(), y + 28.dp.toPx()), 3.dp.toPx())
                        drawCircle(Color(0xFF1E88E5), 7.dp.toPx(), Offset(x + 28.dp.toPx(), y + 28.dp.toPx()), style = Stroke(2.dp.toPx()))
                    }
                }
                JLabel(
                    if (inside) "racket follows the pointer" else "move the pointer here",
                    Modifier.align(Alignment.BottomStart).padding(6.dp),
                    fontWeight = null,
                    fontSize = 11.sp,
                )
            }
            HintText("Common Compose exposes window-relative pointer positions; the absolute reading below adds a fixed window origin.")
        }
        OutputBox(
            "absolute: (${position.x + 320}, ${position.y + 180})\n" +
                "relative: (${position.x}, ${position.y})\ninside = $inside",
        )
    }
}

// ---------------------------------------------------------------------------
// 38. MouseOverPainter
// ---------------------------------------------------------------------------

@Composable
fun MouseOverPainterTip() {
    val look = LocalSwingLookAndFeel.current
    var hoveredLine by remember { mutableIntStateOf(-1) }
    val lines = listOf(
        "MouseOver Painter Test",
        "",
        "Hover a line to paint its background.",
        "**********************",
        "The painter is installed on the text area,",
        "so no extra mouse listener is required.",
        "Swing repaints the affected line only.",
        "Compose instead hoists the hovered index",
        "and recomposes just that row.",
        "",
        "The caret is still driven by the field,",
        "the highlight is purely decorative.",
    )
    ScrollableExample {
        DemoSection("HighlightCursorTextArea") {
            JPanel(
                Modifier.fillMaxWidth(),
                background = look.colors.fieldBackground,
                border = SwingBorder.Line(look.colors.fieldBorder),
            ) {
                Column(Modifier.fillMaxWidth().padding(vertical = 4.dp)) {
                    lines.forEachIndexed { index, line ->
                        val interaction = remember(index) { MutableInteractionSource() }
                        val hovered by interaction.collectIsHoveredAsState()
                        LaunchedEffect(hovered) {
                            if (hovered) hoveredLine = index
                        }
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .height(20.dp)
                                .g13HoverHighlight(
                                    interaction = interaction,
                                    highlight = hovered || hoveredLine == index,
                                    color = look.colors.selectionBackground.copy(alpha = 0.25f),
                                )
                                .hoverable(interaction)
                                .padding(horizontal = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            JLabel(
                                line.ifEmpty { " " },
                                color = if (hoveredLine == index) look.colors.selectionForeground else look.colors.fieldForeground,
                                fontWeight = null,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
            HintText("Moving the pointer across rows updates a single hoisted index, so only the affected row changes.")
        }
        OutputBox("hovered line = ${if (hoveredLine < 0) "none" else (hoveredLine + 1)}")
    }
}

// ---------------------------------------------------------------------------
// 39. MouseWheelScroll
// ---------------------------------------------------------------------------

@Composable
fun MouseWheelScrollTip() {
    val look = LocalSwingLookAndFeel.current
    val scope = rememberCoroutineScope()
    var policy by remember { mutableIntStateOf(0) }
    var log by remember { mutableStateOf("wheel: vertical | shift+wheel: horizontal") }
    val vertical = rememberScrollState()
    val horizontal = rememberScrollState()
    val barPolicy = when (policy) {
        1 -> SwingScrollBarPolicy.Always
        2 -> SwingScrollBarPolicy.Never
        else -> SwingScrollBarPolicy.AsNeeded
    }
    fun scrollBy(x: Float, y: Float) {
        scope.launch {
            if (x != 0f) horizontal.scrollBy(x)
            if (y != 0f) vertical.scrollBy(y)
        }
    }
    ScrollableExample {
        DemoSection("Wheel and Shift+Wheel scrolling") {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                JRadioButton("AsNeeded bars", policy == 0, { if (it) policy = 0 })
                JRadioButton("Always bars", policy == 1, { if (it) policy = 1 })
                JRadioButton("Never bars", policy == 2, { if (it) policy = 2 })
            }
            JScrollPane(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(190.dp)
                    .pointerInput(policy) {
                        awaitPointerEventScope {
                            while (true) {
                                val event = awaitPointerEvent(PointerEventPass.Initial)
                                if (event.type == PointerEventType.Scroll) {
                                    val delta = event.changes.firstOrNull()?.scrollDelta?.y ?: 0f
                                    if (delta != 0f) {
                                        event.changes.forEach { it.consume() }
                                        if (event.keyboardModifiers.isShiftPressed) {
                                            scrollBy(delta * 40f, 0f)
                                            log = "shift+wheel -> horizontal scroll"
                                        } else {
                                            scrollBy(0f, delta * 40f)
                                            log = "wheel -> vertical scroll"
                                        }
                                    }
                                }
                            }
                        }
                    },
                verticalScrollBarPolicy = barPolicy,
                horizontalScrollBarPolicy = barPolicy,
                verticalScrollState = vertical,
                horizontalScrollState = horizontal,
                border = SwingBorder.Line(look.colors.fieldBorder),
            ) {
                Canvas(Modifier.width(620.dp).height(360.dp).background(look.colors.fieldBackground)) {
                    val step = 40.dp.toPx()
                    var x = 0f
                    while (x < size.width) {
                        drawLine(look.colors.border, Offset(x, 0f), Offset(x, size.height), 1f)
                        x += step
                    }
                    var y = 0f
                    while (y < size.height) {
                        drawLine(look.colors.border, Offset(0f, y), Offset(size.width, y), 1f)
                        y += step
                    }
                    drawCircle(Color(0xFF1E88E5), 54.dp.toPx(), Offset(size.width * 0.55f, size.height * 0.5f))
                    drawCircle(Color(0xFF0D47A1), 54.dp.toPx(), Offset(size.width * 0.55f, size.height * 0.5f), style = Stroke(2.dp.toPx()))
                }
            }
            HintText("Hold Shift while wheeling to pan horizontally; bars can be hidden while the canvas still scrolls.")
        }
        OutputBox("$log\nv = ${vertical.value}/${vertical.maxValue}   h = ${horizontal.value}/${horizontal.maxValue}")
    }
}

// ---------------------------------------------------------------------------
// 40. MouseWheelTabCycling
// ---------------------------------------------------------------------------

@Composable
fun MouseWheelTabCyclingTip() {
    val look = LocalSwingLookAndFeel.current
    var selected by remember { mutableIntStateOf(0) }
    var scrollTabs by remember { mutableStateOf(true) }
    var placementIndex by remember { mutableIntStateOf(0) }
    var log by remember { mutableStateOf("wheel over the tab strip to cycle") }
    val placements = listOf("Top", "Bottom", "Left", "Right")
    val placement = when (placementIndex) {
        1 -> SwingTabPlacement.Bottom
        2 -> SwingTabPlacement.Left
        3 -> SwingTabPlacement.Right
        else -> SwingTabPlacement.Top
    }
    val tabs = remember {
        (1..8).map { index ->
            JTab("JLabel$index") {
                Column(Modifier.padding(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    JLabel("JLabel$index content")
                    JLabel("Wheel over the tab strip to navigate.", fontWeight = null, fontSize = 11.sp)
                }
            }
        }
    }
    fun step(direction: Int) {
        if (tabs.isEmpty()) return
        var next = selected
        for (i in tabs.indices) {
            next = (next + direction + tabs.size) % tabs.size
            if (next != selected) break
        }
        selected = next
        log = if (scrollTabs) "scrollTabs${if (direction > 0) "Forward" else "Backward"}Action -> ${tabs[next].title}"
        else "navigate${if (direction > 0) "Next" else "Previous"} -> ${tabs[next].title}"
    }
    ScrollableExample {
        DemoSection("Wheel over the tab area") {
            JCheckBox("scrollTabs (else navigate)", scrollTabs, { scrollTabs = it })
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                JLabel("TabPlacement:", fontWeight = null)
                JComboBox(placements, placementIndex, { placementIndex = it }, modifier = Modifier.width(120.dp))
            }
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .background(look.colors.panelBackground)
                    .border(1.dp, look.colors.border)
                    .pointerInput(placement, scrollTabs) {
                        awaitPointerEventScope {
                            while (true) {
                                val event = awaitPointerEvent(PointerEventPass.Initial)
                                if (event.type == PointerEventType.Scroll) {
                                    val change = event.changes.firstOrNull()
                                    if (change != null) {
                                        val strip = 34.dp.toPx()
                                        val inTabArea = when (placement) {
                                            SwingTabPlacement.Bottom -> change.position.y >= size.height - strip
                                            SwingTabPlacement.Left -> change.position.x < strip
                                            SwingTabPlacement.Right -> change.position.x >= size.width - strip
                                            else -> change.position.y < strip
                                        }
                                        val delta = change.scrollDelta.y
                                        if (inTabArea && delta != 0f) {
                                            change.consume()
                                            step(if (delta < 0f) -1 else 1)
                                        }
                                    }
                                }
                            }
                        }
                    },
            ) {
                JTabbedPane(
                    tabs = tabs,
                    selectedIndex = selected,
                    onSelectedIndexChange = { selected = it },
                    modifier = Modifier.fillMaxSize(),
                    tabPlacement = placement,
                    tabLayoutPolicy = SwingTabLayoutPolicy.Scroll,
                )
            }
            HintText("A MouseWheelListener on the tab strip invokes the scrollTabs or navigate actions; disabled tabs stay disabled.")
        }
        OutputBox("$log\nselected = ${tabs.getOrNull(selected)?.title}")
    }
}
