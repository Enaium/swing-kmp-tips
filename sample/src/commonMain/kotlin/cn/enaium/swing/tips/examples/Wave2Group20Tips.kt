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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import cn.enaium.swing.SwingBorder
import cn.enaium.swing.SwingScrollBarPolicy
import cn.enaium.swing.components.JButton
import cn.enaium.swing.components.JCheckBox
import cn.enaium.swing.components.JComboBox
import cn.enaium.swing.components.JDesktopPane
import cn.enaium.swing.components.JEditorContentType
import cn.enaium.swing.components.JEditorPane
import cn.enaium.swing.components.JFrame
import cn.enaium.swing.components.JInternalFrame
import cn.enaium.swing.components.JLabel
import cn.enaium.swing.components.JLayer
import cn.enaium.swing.components.JMenuItemModel
import cn.enaium.swing.components.JPanel
import cn.enaium.swing.components.JPopupMenu
import cn.enaium.swing.components.JProgressBar
import cn.enaium.swing.components.JRadioButton
import cn.enaium.swing.components.JScrollPane
import cn.enaium.swing.components.JSeparator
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
import cn.enaium.swing.components.JToggleButton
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
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random

// ---------------------------------------------------------------------------
// Shared helpers
// ---------------------------------------------------------------------------

private val g20TableColumns = listOf(
    JTableColumn("String", width = 110.dp),
    JTableColumn("Integer", width = 90.dp),
    JTableColumn("Boolean", width = 90.dp),
)

private val g20TableRows = listOf(
    listOf("aaa", "12", "true"),
    listOf("bbb", "5", "false"),
    listOf("CCC", "92", "true"),
    listOf("DDD", "0", "false"),
)

private val g20Weekdays = listOf("Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday")

private fun g20Pad(value: Int): String = value.toString().padStart(2, '0')

private fun g20MonthDays(year: Int, month: Int): Int = when (month) {
    2 -> if ((year % 4 == 0 && year % 100 != 0) || year % 400 == 0) 29 else 28
    4, 6, 9, 11 -> 30
    else -> 31
}

/** `offset` days from 2024/01/01, formatted as yyyy/MM/dd. */
private fun g20Date(offset: Int): String {
    var year = 2024
    var month = 1
    var day = 1 + offset
    while (day > g20MonthDays(year, month)) {
        day -= g20MonthDays(year, month)
        month += 1
        if (month > 12) {
            month = 1
            year += 1
        }
    }
    while (day < 1) {
        month -= 1
        if (month < 1) {
            month = 12
            year -= 1
        }
        day += g20MonthDays(year, month)
    }
    return "$year/${g20Pad(month)}/${g20Pad(day)}"
}

private fun g20Time(totalSeconds: Int): String {
    val safe = ((totalSeconds % 86400) + 86400) % 86400
    return "${g20Pad(safe / 60)}:${g20Pad(safe % 60)}"
}

private fun g20CodePoint(code: Int): String {
    if (code !in 0..0x10FFFF) return "?"
    return if (code <= 0xFFFF) {
        code.toChar().toString()
    } else {
        val offset = code - 0x10000
        charArrayOf((0xD800 + offset / 0x400).toChar(), (0xDC00 + offset % 0x400).toChar()).concatToString()
    }
}

private fun g20SurrogateEscape(code: Int): String {
    if (code <= 0xFFFF) return "\\u" + code.toString(16).uppercase().padStart(4, '0')
    val offset = code - 0x10000
    val high = 0xD800 + offset / 0x400
    val low = 0xDC00 + offset % 0x400
    return "\\u" + high.toString(16).uppercase().padStart(4, '0') +
        "\\u" + low.toString(16).uppercase().padStart(4, '0')
}

private fun g20KeyChar(key: Key, shift: Boolean): Char? {
    val lower = when (key) {
        Key.A -> 'a'; Key.B -> 'b'; Key.C -> 'c'; Key.D -> 'd'; Key.E -> 'e'
        Key.F -> 'f'; Key.G -> 'g'; Key.H -> 'h'; Key.I -> 'i'; Key.J -> 'j'
        Key.K -> 'k'; Key.L -> 'l'; Key.M -> 'm'; Key.N -> 'n'; Key.O -> 'o'
        Key.P -> 'p'; Key.Q -> 'q'; Key.R -> 'r'; Key.S -> 's'; Key.T -> 't'
        Key.U -> 'u'; Key.V -> 'v'; Key.W -> 'w'; Key.X -> 'x'; Key.Y -> 'y'
        Key.Z -> 'z'
        Key.Zero -> '0'; Key.One -> '1'; Key.Two -> '2'; Key.Three -> '3'
        Key.Four -> '4'; Key.Five -> '5'; Key.Six -> '6'; Key.Seven -> '7'
        Key.Eight -> '8'; Key.Nine -> '9'
        Key.Spacebar -> ' '
        else -> null
    } ?: return null
    return if (shift && lower in 'a'..'z') lower.uppercaseChar() else lower
}

private suspend fun g20Sort(kind: String, a: MutableList<Double>, step: suspend () -> Unit) {
    suspend fun swap(i: Int, j: Int) {
        val tmp = a[i]
        a[i] = a[j]
        a[j] = tmp
        step()
    }
    when (kind) {
        "Insertion Sort" -> {
            for (i in 1 until a.size) {
                var j = i
                while (j > 0 && a[j - 1] > a[j]) {
                    swap(j - 1, j)
                    j -= 1
                }
            }
        }
        "Selection Sort" -> {
            for (i in a.indices) {
                var min = i
                for (j in i + 1 until a.size) if (a[j] < a[min]) min = j
                if (min != i) swap(i, min)
            }
        }
        "Shell Sort" -> {
            var gap = a.size / 2
            while (gap > 0) {
                for (i in gap until a.size) {
                    var j = i
                    while (j >= gap && a[j - gap] > a[j]) {
                        swap(j - gap, j)
                        j -= gap
                    }
                }
                gap /= 2
            }
        }
        "Heap Sort" -> {
            fun sift(n: Int, start: Int) {
                var i = start
                while (true) {
                    val left = 2 * i + 1
                    val right = left + 1
                    var largest = i
                    if (left < n && a[left] > a[largest]) largest = left
                    if (right < n && a[right] > a[largest]) largest = right
                    if (largest == i) break
                    val tmp = a[i]
                    a[i] = a[largest]
                    a[largest] = tmp
                    i = largest
                }
            }
            for (i in a.size / 2 - 1 downTo 0) sift(a.size, i)
            for (end in a.size - 1 downTo 1) {
                swap(0, end)
                sift(end, 0)
            }
        }
        "Quicksort" -> {
            suspend fun quick(lo: Int, hi: Int): Unit {
                if (lo >= hi) return
                val pivot = a[hi]
                var i = lo
                for (j in lo until hi) {
                    if (a[j] < pivot) {
                        if (i != j) swap(i, j)
                        i += 1
                    }
                }
                swap(i, hi)
                quick(lo, i - 1)
                quick(i + 1, hi)
            }
            quick(0, a.size - 1)
        }
        else -> {
            suspend fun twoWay(lo: Int, hi: Int): Unit {
                if (lo >= hi) return
                val pivot = a[(lo + hi) / 2]
                var i = lo
                var j = hi
                while (i <= j) {
                    while (a[i] < pivot) i += 1
                    while (a[j] > pivot) j -= 1
                    if (i <= j) {
                        if (i != j) swap(i, j)
                        i += 1
                        j -= 1
                    }
                }
                twoWay(lo, j)
                twoWay(i, hi)
            }
            twoWay(0, a.size - 1)
        }
    }
}

private fun g20Generate(distribution: Int, count: Int): List<Double> = List(count) { i ->
    when (distribution) {
        1 -> i / count.toDouble()
        2 -> 1.0 - i / count.toDouble()
        else -> Random.nextDouble()
    }
}

private fun g20SortedRows(rows: List<List<String>>, column: Int?, ascending: Boolean): List<List<String>> {
    if (column == null) return rows
    val sorted = when (column) {
        1 -> rows.sortedBy { it.getOrNull(1)?.toIntOrNull() ?: 0 }
        2 -> rows.sortedBy { it.getOrNull(2) ?: "" }
        else -> rows.sortedBy { it.getOrNull(0) ?: "" }
    }
    return if (ascending) sorted else sorted.reversed()
}

private data class G20Standing(
    val position: Int,
    val team: String,
    val matches: Int,
    val wins: Int,
    val draws: Int,
    val losses: Int,
    val goalsFor: Int,
    val goalsAgainst: Int,
    val points: Int,
) {
    val goalDifference: Int get() = goalsFor - goalsAgainst
    fun cell(column: Int): String = when (column) {
        0 -> position.toString()
        1 -> team
        2 -> matches.toString()
        3 -> wins.toString()
        4 -> draws.toString()
        5 -> losses.toString()
        6 -> goalsFor.toString()
        7 -> goalsAgainst.toString()
        8 -> if (goalDifference > 0) "+$goalDifference" else goalDifference.toString()
        else -> points.toString()
    }
}

private val g20Standings = listOf(
    G20Standing(1, "Machida", 33, 20, 7, 6, 57, 27, 67),
    G20Standing(2, "Iwata", 35, 17, 11, 7, 61, 39, 62),
    G20Standing(3, "Shimizu", 34, 16, 12, 6, 61, 27, 60),
    G20Standing(4, "Tokyo", 35, 17, 9, 9, 47, 26, 60),
    G20Standing(5, "Nagasaki", 35, 15, 10, 10, 58, 43, 55),
    G20Standing(6, "Chiba", 35, 15, 9, 11, 46, 44, 54),
    G20Standing(7, "Kofu", 35, 15, 7, 13, 49, 43, 52),
    G20Standing(8, "Okayama", 35, 12, 15, 8, 43, 37, 51),
    G20Standing(9, "Yamagata", 35, 16, 3, 16, 53, 49, 51),
    G20Standing(10, "Oita", 35, 14, 9, 12, 46, 49, 51),
    G20Standing(11, "Gunma", 32, 12, 12, 8, 36, 30, 48),
    G20Standing(12, "Mito", 35, 11, 12, 12, 45, 53, 45),
    G20Standing(13, "Tochigi", 35, 10, 12, 13, 35, 35, 42),
    G20Standing(14, "Tokushima", 35, 8, 17, 10, 39, 46, 41),
    G20Standing(15, "Akita", 34, 9, 13, 12, 27, 36, 40),
    G20Standing(16, "Sendai", 35, 10, 10, 15, 40, 50, 40),
    G20Standing(17, "Fujieda", 33, 11, 7, 15, 46, 57, 40),
    G20Standing(18, "Kumamoto", 35, 9, 10, 16, 42, 45, 37),
    G20Standing(19, "Iwaki", 34, 9, 10, 15, 33, 51, 37),
    G20Standing(20, "Yamaguchi", 35, 8, 12, 15, 28, 55, 36),
    G20Standing(21, "Kanazawa", 33, 9, 5, 19, 35, 55, 32),
    G20Standing(22, "Omiya", 35, 7, 6, 22, 30, 60, 27),
)

private val g20StandingHeaders = listOf("#", "Team", "MP", "W", "D", "L", "F", "A", "GD", "P")

private fun g20StandingBackground(standing: G20Standing, row: Int): Color = when {
    standing.position <= 2 -> Color(0xFFCFF3C0)
    standing.position <= 6 -> Color(0xFFCBF7F5)
    standing.position >= 21 -> Color(0xFFFBDCDC)
    row % 2 == 0 -> Color.White
    else -> Color(0xFFF0F0F0)
}

private fun g20AllNodes(node: JTreeNode): Set<JTreeNode> {
    val result = mutableSetOf<JTreeNode>()
    fun visit(current: JTreeNode) {
        result += current
        current.children.forEach { visit(it) }
    }
    visit(node)
    return result
}

private fun g20DashArray(text: String): FloatArray {
    val parsed = text.split(',').mapNotNull { it.trim().toFloatOrNull() }
    return if (parsed.isEmpty()) floatArrayOf(10f, 20f) else parsed.map { it.coerceAtLeast(1f) }.toFloatArray()
}

private fun g20SudokuConflict(cells: List<Int>): String? {
    for (row in 0 until 9) {
        val seen = mutableSetOf<Int>()
        for (column in 0 until 9) {
            val value = cells[row * 9 + column]
            if (value != 0 && !seen.add(value)) return "duplicate $value in row ${row + 1}"
        }
    }
    for (column in 0 until 9) {
        val seen = mutableSetOf<Int>()
        for (row in 0 until 9) {
            val value = cells[row * 9 + column]
            if (value != 0 && !seen.add(value)) return "duplicate $value in column ${column + 1}"
        }
    }
    for (blockRow in 0 until 3) {
        for (blockColumn in 0 until 3) {
            val seen = mutableSetOf<Int>()
            for (row in 0 until 3) {
                for (column in 0 until 3) {
                    val value = cells[(blockRow * 3 + row) * 9 + blockColumn * 3 + column]
                    if (value != 0 && !seen.add(value)) {
                        return "duplicate $value in block (${blockRow + 1}, ${blockColumn + 1})"
                    }
                }
            }
        }
    }
    return null
}

// ---------------------------------------------------------------------------
// 1. SortingAnimations
// ---------------------------------------------------------------------------

@Composable
fun SortingAnimationsTip() {
    val look = LocalSwingLookAndFeel.current
    val scope = rememberCoroutineScope()
    val algorithms = listOf("Insertion Sort", "Selection Sort", "Shell Sort", "Heap Sort", "Quicksort", "2-way Quicksort")
    val distributions = listOf("Random", "Ascending", "Descending")
    var distribution by remember { mutableIntStateOf(0) }
    var algorithm by remember { mutableIntStateOf(0) }
    var count by remember { mutableIntStateOf(150) }
    var numbers by remember { mutableStateOf(g20Generate(0, 150)) }
    var running by remember { mutableStateOf(false) }
    var job by remember { mutableStateOf<Job?>(null) }
    var status by remember { mutableStateOf("Idle") }

    fun regenerate(newDistribution: Int, newCount: Int) {
        numbers = g20Generate(newDistribution, newCount)
        status = "Generated $newCount values"
    }

    fun start() {
        job?.cancel()
        running = true
        status = "${algorithms[algorithm]} running…"
        val copy = numbers.toMutableList()
        val total = copy.size
        var operations = 0
        job = scope.launch {
            try {
                g20Sort(algorithms[algorithm], copy) {
                    operations += 1
                    numbers = copy.toList()
                    if (operations % maxOf(1, total / 40) == 0) delay(6)
                }
                status = "${algorithms[algorithm]} done · $operations swaps"
            } finally {
                running = false
            }
        }
    }

    ScrollableExample {
        DemoSection("Sorting animation") {
            DemoRow {
                JLabel("Number:")
                JSpinner(count, {
                    count = it
                    regenerate(distribution, it)
                }, min = 50, max = 400, step = 10, modifier = Modifier.width(90.dp), enabled = !running)
                JLabel("Input:")
                JComboBox(distributions, distribution, {
                    distribution = it
                    regenerate(it, count)
                }, Modifier.width(120.dp), enabled = !running)
            }
            DemoRow {
                JLabel("Algorithm:")
                JComboBox(algorithms, algorithm, { algorithm = it }, Modifier.width(150.dp), enabled = !running)
                JButton("Start", { start() }, enabled = !running)
                JButton("Cancel", {
                    job?.cancel()
                    running = false
                    status = "Cancelled at ${numbers.size} values"
                }, enabled = running)
            }
            Canvas(Modifier.fillMaxWidth().height(180.dp).background(Color.White)) {
                val n = numbers.size
                numbers.forEachIndexed { index, value ->
                    val x = if (n <= 1) 0f else size.width * index / (n - 1)
                    val y = (1f - value.toFloat()) * size.height
                    val marker = index % 5 == 0
                    drawCircle(
                        color = if (marker) Color(0xFFD32F2F) else Color.Black,
                        radius = if (marker) 2.2.dp.toPx() else 1.6.dp.toPx(),
                        center = Offset(x, y),
                    )
                }
            }
            OutputBox(status)
            HintText("Values are swapped in place with a visible delay; every fifth dot is red so reordering is easy to follow.")
        }
    }
}

// ---------------------------------------------------------------------------
// 2. SortingHeaderColumnPainter
// ---------------------------------------------------------------------------

@Composable
private fun G20SortableTable(
    rows: List<List<String>>,
    sortColumn: Int?,
    ascending: Boolean,
    onSort: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val look = LocalSwingLookAndFeel.current
    Column(modifier) {
        DemoRow(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
            g20TableColumns.forEachIndexed { index, column ->
                Box(
                    Modifier
                        .background(if (sortColumn == index) look.colors.accent.copy(alpha = 0.35f) else Color.Transparent)
                        .padding(1.dp),
                ) {
                    JButton(
                        column.title + if (sortColumn == index) (if (ascending) " ▲" else " ▼") else "",
                        { onSort(index) },
                        minWidth = 70.dp,
                    )
                }
            }
        }
        JTable(
            columns = g20TableColumns,
            rows = g20SortedRows(rows, sortColumn, ascending),
            modifier = Modifier.fillMaxWidth().height(140.dp),
            selectedRow = null,
            onSelectedRowChange = {},
        )
    }
}

@Composable
fun SortingHeaderColumnPainterTip() {
    val look = LocalSwingLookAndFeel.current
    var tab by remember { mutableIntStateOf(0) }
    var sortColumn by remember { mutableStateOf<Int?>(null) }
    var ascending by remember { mutableStateOf(true) }
    val sortedRows = g20SortedRows(g20TableRows, sortColumn, ascending)
    val tabs = listOf(
        JTab("HeaderRenderer") {
            G20SortableTable(g20TableRows, sortColumn, ascending, {
                ascending = if (sortColumn == it) !ascending else true
                sortColumn = it
            }, Modifier.fillMaxSize().padding(6.dp))
        },
        JTab("JLayer") {
            val layerWidth = (g20TableColumns.getOrNull(sortColumn ?: -1)?.width ?: 90.dp)
            val layerStart = g20TableColumns.take(sortColumn ?: 0)
                .fold(0f) { total, column -> total + (column.width ?: 90.dp).value }.dp
            JLayer(
                modifier = Modifier.fillMaxSize().padding(6.dp),
                content = {
                    G20SortableTable(g20TableRows, sortColumn, ascending, {
                        ascending = if (sortColumn == it) !ascending else true
                        sortColumn = it
                    }, Modifier.fillMaxSize())
                },
                layer = {
                    if (sortColumn != null) {
                        Box(
                            Modifier
                                .align(Alignment.BottomStart)
                                .offset(x = layerStart, y = (-6).dp)
                                .width(layerWidth)
                                .height(4.dp)
                                .background(look.colors.accent.copy(alpha = 0.55f)),
                        )
                    }
                },
            )
        },
    )
    ScrollableExample {
        DemoSection("Sorting column header") {
            JTabbedPane(tabs, tab, { tab = it }, Modifier.fillMaxWidth().height(230.dp))
            DemoRow {
                JButton("clear SortKeys", {
                    sortColumn = null
                    ascending = true
                })
                JLabel(
                    if (sortColumn == null) "No sort keys" else "Sorting ${g20TableColumns[sortColumn!!].title} ${if (ascending) "ASC" else "DESC"}",
                )
            }
            OutputBox(
                if (sortColumn == null) "rowSorter.sortKeys = null"
                else "sortKeys = [${g20TableColumns[sortColumn!!].title} ${if (ascending) "ASCENDING" else "DESCENDING"}]",
            )
            HintText("The HeaderRenderer paints the active header cell; the JLayer variant adds a translucent sort strip under the table.")
        }
    }
}

// ---------------------------------------------------------------------------
// 3. SortsOnUpdates
// ---------------------------------------------------------------------------

@Composable
fun SortsOnUpdatesTip() {
    var rows by remember { mutableStateOf(List(4) { listOf(it.toString(), "", (it % 2 == 0).toString()) }) }
    var selected by remember { mutableStateOf<Int?>(null) }
    var sortsOnUpdates by remember { mutableStateOf(false) }
    var log by remember { mutableStateOf("Rows are sorted by the Integer column. Double-click a value to edit it.") }
    fun sortRows() {
        val order = rows.indices.sortedBy { rows[it][0].toInt() }
        selected = selected?.let(order::indexOf)
        rows = order.map { rows[it] }
    }
    ScrollableExample {
        DemoSection("Sorts on model updates") {
            JCheckBox("DefaultRowSorter#setSortsOnUpdates", sortsOnUpdates, {
                sortsOnUpdates = it
                log = if (it) "Editing the sort key reorders the row." else "Edited rows keep their positions."
            })
            JTable(
                columns = listOf(JTableColumn("Integer", width = 80.dp), JTableColumn("String"), JTableColumn("Boolean", width = 80.dp)),
                rows = rows,
                modifier = Modifier.fillMaxWidth().height(150.dp),
                selectedRow = selected,
                onSelectedRowChange = { selected = it },
                editableCells = true,
                onCellEdit = { row, column, input ->
                    val value = when (column) {
                        0 -> input.trim().toIntOrNull()?.toString()
                        2 -> input.trim().lowercase().toBooleanStrictOrNull()?.toString()
                        else -> input
                    }
                    if (value == null) {
                        log = "Invalid ${if (column == 0) "integer" else "boolean"}: $input"
                    } else if (value != rows[row][column]) {
                        rows = rows.mapIndexed { index, cells ->
                            if (index == row) cells.toMutableList().also { it[column] = value } else cells
                        }
                        if (column == 0 && sortsOnUpdates) sortRows()
                        log = "Changed value to $value"
                    }
                },
            )
            DemoRow {
                JButton("add", {
                    val next = rows.size
                    rows = rows + listOf(listOf(next.toString(), "", (next % 2 == 0).toString()))
                    if (sortsOnUpdates) sortRows()
                    log = "Added row $next"
                })
                JButton("delete", {
                    selected?.let { index ->
                        rows = rows.filterIndexed { i, _ -> i != index }
                        selected = null
                        log = "Deleted row $index"
                    }
                }, enabled = selected != null)
            }
            OutputBox(log)
            HintText("Edit an integer with sorting on or off to compare the resulting row order.")
        }
    }
}

// ---------------------------------------------------------------------------
// 4. Sound
// ---------------------------------------------------------------------------

@Composable
private fun G20SoundWave(active: Boolean, modifier: Modifier = Modifier) {
    val look = LocalSwingLookAndFeel.current
    val transition = rememberInfiniteTransition()
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(900, easing = LinearEasing), RepeatMode.Restart),
        label = "soundphase",
    )
    Canvas(modifier) {
        val bars = 22
        val step = size.width / bars
        val tint = look.colors.accent
        for (i in 0 until bars) {
            val wave = if (active) {
                (0.22f + 0.78f * abs(sin((phase + i * 0.7f).toDouble())).toFloat()).coerceIn(0f, 1f)
            } else {
                0.12f
            }
            val height = size.height * wave
            val width = (step * 0.55f).coerceAtLeast(2f)
            drawRect(
                color = tint.copy(alpha = if (active) 0.85f else 0.35f),
                topLeft = Offset(i * step + (step - width) / 2f, size.height - height),
                size = Size(width, height),
            )
        }
    }
}

@Composable
fun SoundTip() {
    var playing by remember { mutableStateOf<String?>(null) }
    var log by remember { mutableStateOf("Choose a notice sound.") }
    LaunchedEffect(playing) {
        if (playing != null) {
            delay(1400)
            playing = null
        }
    }
    ScrollableExample {
        DemoSection("notice1.wav") {
            DemoRow {
                JButton("play", {
                    playing = "notice1.wav"
                    log = "Playing example/notice1.wav"
                })
                JLabel(if (playing == "notice1.wav") "► playing" else "ready")
            }
            G20SoundWave(playing == "notice1.wav", Modifier.fillMaxWidth().height(46.dp))
            HintText("The gallery has no audio backend, so playback is shown as an animated waveform.")
        }
        DemoSection("notice2.wav") {
            DemoRow {
                JButton("play", {
                    playing = "notice2.wav"
                    log = "Playing example/notice2.wav"
                })
                JLabel(if (playing == "notice2.wav") "► playing" else "ready")
            }
            G20SoundWave(playing == "notice2.wav", Modifier.fillMaxWidth().height(46.dp))
            OutputBox(log)
            HintText("Each clip runs for about a second; the state clears when the clip would have finished.")
        }
    }
}

// ---------------------------------------------------------------------------
// 5. SpeechBalloonToolTipTail
// ---------------------------------------------------------------------------

@Composable
private fun G20Balloon(text: String, placement: String, modifier: Modifier = Modifier) {
    val look = LocalSwingLookAndFeel.current
    Box(modifier.height(72.dp)) {
        Canvas(Modifier.fillMaxSize()) {
            val tail = 10.dp.toPx()
            val left = if (placement == "Left") tail else 0f
            val top = if (placement == "Top") tail else 0f
            val right = if (placement == "Right") tail else 0f
            val bottom = if (placement == "Bottom") tail else 0f
            val width = size.width - left - right
            val height = size.height - top - bottom
            val radius = 8.dp.toPx()
            drawRoundRect(
                color = look.colors.tooltipBackground,
                topLeft = Offset(left, top),
                size = Size(width, height),
                cornerRadius = CornerRadius(radius),
            )
            val path = Path()
            when (placement) {
                "Left" -> {
                    path.moveTo(left, size.height / 2f - tail)
                    path.lineTo(0f, size.height / 2f)
                    path.lineTo(left, size.height / 2f + tail)
                }
                "Right" -> {
                    path.moveTo(left + width, size.height / 2f - tail)
                    path.lineTo(size.width, size.height / 2f)
                    path.lineTo(left + width, size.height / 2f + tail)
                }
                "Bottom" -> {
                    path.moveTo(size.width / 2f - tail, top + height)
                    path.lineTo(size.width / 2f, size.height)
                    path.lineTo(size.width / 2f + tail, top + height)
                }
                else -> {
                    path.moveTo(size.width / 2f - tail, top)
                    path.lineTo(size.width / 2f, 0f)
                    path.lineTo(size.width / 2f + tail, top)
                }
            }
            path.close()
            drawPath(path, look.colors.tooltipBackground)
            drawRoundRect(
                color = look.colors.tooltipBorder,
                topLeft = Offset(left, top),
                size = Size(width, height),
                cornerRadius = CornerRadius(radius),
                style = Stroke(1.dp.toPx()),
            )
        }
        Box(
            Modifier.fillMaxSize().padding(
                start = if (placement == "Left") 22.dp else 12.dp,
                end = if (placement == "Right") 22.dp else 12.dp,
                top = if (placement == "Top") 22.dp else 10.dp,
                bottom = if (placement == "Bottom") 22.dp else 10.dp,
            ),
            contentAlignment = Alignment.Center,
        ) {
            BasicText(
                text,
                style = TextStyle(
                    color = look.colors.tooltipForeground,
                    fontSize = look.metrics.fontSize,
                ),
            )
        }
    }
}

@Composable
fun SpeechBalloonToolTipTailTip() {
    val placements = listOf("Top", "Left", "Bottom", "Right")
    var placement by remember { mutableIntStateOf(0) }
    var tab by remember { mutableIntStateOf(0) }
    val tooltips = listOf("00000", "11111", "222", "33333333333333", "4444444444444444444")
    val tabs = tooltips.mapIndexed { index, tip ->
        JTab(index.toString().repeat(3), toolTipText = tip) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                JLabel("Tab ${index + 1} · tooltip \"$tip\"")
            }
        }
    }
    ScrollableExample {
        DemoSection("Balloon tooltip tail") {
            JTabbedPane(tabs, tab, { tab = it }, Modifier.fillMaxWidth().height(130.dp))
            LabeledRow("Tail placement") {
                JComboBox(placements, placement, { placement = it }, Modifier.width(120.dp))
            }
            G20Balloon("Tab ${tab + 1}: ${tooltips[tab]}", placements[placement], Modifier.fillMaxWidth())
            OutputBox("getToolTipLocation → ${placements[placement]} tail")
            HintText("The tooltip bubble is a rounded rectangle merged with a tail pointing at the tab edge.")
        }
    }
}

// ---------------------------------------------------------------------------
// 6. SpinCalendarField
// ---------------------------------------------------------------------------

@Composable
fun SpinCalendarFieldTip() {
    var seconds by remember { mutableIntStateOf(0) }
    var minuteSeconds by remember { mutableIntStateOf(0) }
    ScrollableExample {
        DemoSection("Default SpinnerDateModel") {
            G20ClockRow(seconds, { seconds = it }, stepSeconds = 1)
            HintText("The model's calendar field is SECOND, so the arrows and typed value move one second.")
        }
        DemoSection("Override SpinnerDateModel#setCalendarField(...)") {
            G20ClockRow(minuteSeconds, { minuteSeconds = it }, stepSeconds = 60)
            HintText("Ignoring setCalendarField pins the editor to whole-minute steps while still formatting mm:ss.")
        }
        OutputBox("default: ${g20Time(seconds)}\noverridden: ${g20Time(minuteSeconds)}")
    }
}

@Composable
private fun G20ClockRow(value: Int, onValueChange: (Int) -> Unit, stepSeconds: Int) {
    LabeledRow("mm:ss") {
        JSpinner(
            value,
            onValueChange,
            min = 0,
            max = 86399,
            step = stepSeconds,
            modifier = Modifier.width(110.dp),
        )
        JLabel(g20Time(value), fontSize = 16.sp)
        JLabel("step ${stepSeconds}s", fontSize = 11.sp)
    }
}

// ---------------------------------------------------------------------------
// 7. SpinnerArrowButtonSize
// ---------------------------------------------------------------------------

@Composable
private fun G20BigSpinner(value: Int, onValueChange: (Int) -> Unit) {
    val look = LocalSwingLookAndFeel.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        JPanel(
            Modifier.height(48.dp).width(140.dp),
            background = look.colors.fieldBackground,
            border = SwingBorder.Line(look.colors.fieldBorder),
        ) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                BasicText("$value", style = TextStyle(color = look.colors.fieldForeground, fontSize = 26.sp))
            }
        }
        Column(Modifier.fillMaxHeight()) {
            JButton("▲", { onValueChange((value + 1).coerceAtMost(10)) }, Modifier.height(24.dp), minWidth = 42.dp)
            JButton("▼", { onValueChange((value - 1).coerceAtLeast(0)) }, Modifier.height(24.dp), minWidth = 42.dp)
        }
    }
}

@Composable
fun SpinnerArrowButtonSizeTip() {
    var value by remember { mutableIntStateOf(5) }
    ScrollableExample {
        DemoSection("Arrow button sizes") {
            LabeledRow("default") {
                JSpinner(value, { value = it }, min = 0, max = 10, modifier = Modifier.width(90.dp))
            }
            LabeledRow("Spinner.arrowButtonSize") {
                JSpinner(value, { value = it }, min = 0, max = 10, modifier = Modifier.width(150.dp))
            }
            LabeledRow("setPreferredSize") {
                JSpinner(value, { value = it }, min = 0, max = 10, modifier = Modifier.width(210.dp))
            }
            LabeledRow("setLayout") {
                JSpinner(value, { value = it }, min = 0, max = 10, modifier = Modifier.width(130.dp))
            }
            LabeledRow("setPreferredSize + setFont") {
                G20BigSpinner(value, { value = it })
            }
            OutputBox("shared value = $value")
            HintText("Wider modifiers mirror a bigger arrow-button size key; the last row scales the editor text as well.")
        }
    }
}

// ---------------------------------------------------------------------------
// 8. SpinnerButton
// ---------------------------------------------------------------------------

@Composable
fun SpinnerButtonTip() {
    var basic by remember { mutableIntStateOf(10) }
    var name by remember { mutableIntStateOf(10) }
    var windows by remember { mutableIntStateOf(10) }
    ScrollableExample {
        DemoSection("Spinner button tooltips") {
            LabeledRow("BasicSpinnerUI") {
                JSpinner(
                    basic,
                    { basic = it },
                    min = 0,
                    max = 1000,
                    modifier = Modifier.width(100.dp),
                    toolTipText = "SpinnerUI: next next / prev prev",
                )
            }
            LabeledRow("getName()") {
                JSpinner(
                    name,
                    { name = it },
                    min = 0,
                    max = 1000,
                    modifier = Modifier.width(100.dp),
                    toolTipText = "getName: next next / prev prev",
                )
            }
            LabeledRow("WindowsSpinnerUI") {
                JSpinner(
                    windows,
                    { windows = it },
                    min = 0,
                    max = 1000,
                    modifier = Modifier.width(100.dp),
                    toolTipText = "WindowsSpinnerUI: next next / prev prev",
                )
            }
            OutputBox("basic=$basic · name=$name · windows=$windows")
            HintText("Hover each spinner to read the tooltip installed on its arrow buttons.")
        }
    }
}

// ---------------------------------------------------------------------------
// 9. SpinnerButtonLayout
// ---------------------------------------------------------------------------

@Composable
private fun G20LayoutSpinner(
    value: Int,
    onValueChange: (Int) -> Unit,
    prevOnLeft: Boolean,
    nextOnLeft: Boolean = false,
    prevTip: String,
    nextTip: String,
) {
    val look = LocalSwingLookAndFeel.current
    Row(verticalAlignment = Alignment.CenterVertically) {
        if (prevOnLeft) JButton("−", { onValueChange((value - 1).coerceAtLeast(0)) }, Modifier.width(28.dp), toolTipText = prevTip)
        if (nextOnLeft) JButton("+", { onValueChange((value + 1).coerceAtMost(1000)) }, Modifier.width(28.dp), toolTipText = nextTip)
        JPanel(
            Modifier.width(70.dp).height(24.dp),
            background = look.colors.fieldBackground,
            border = SwingBorder.Line(look.colors.fieldBorder),
        ) {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                BasicText("$value", style = TextStyle(color = look.colors.fieldForeground, fontSize = look.metrics.fontSize))
            }
        }
        if (!prevOnLeft) JButton("−", { onValueChange((value - 1).coerceAtLeast(0)) }, Modifier.width(28.dp), toolTipText = prevTip)
        if (!nextOnLeft) JButton("+", { onValueChange((value + 1).coerceAtMost(1000)) }, Modifier.width(28.dp), toolTipText = nextTip)
    }
}

@Composable
fun SpinnerButtonLayoutTip() {
    var defaultValue by remember { mutableIntStateOf(10) }
    var rtl by remember { mutableIntStateOf(10) }
    var prevLeft by remember { mutableIntStateOf(10) }
    var nextLeft by remember { mutableIntStateOf(10) }
    ScrollableExample {
        DemoSection("Spinner button layout") {
            LabeledRow("Default") {
                JSpinner(defaultValue, { defaultValue = it }, min = 0, max = 1000, modifier = Modifier.width(100.dp))
            }
            LabeledRow("RIGHT_TO_LEFT") {
                G20LayoutSpinner(rtl, { rtl = it }, prevOnLeft = true, nextOnLeft = false, prevTip = "previous", nextTip = "next")
            }
            LabeledRow("L(Prev), R(Next)") {
                G20LayoutSpinner(prevLeft, { prevLeft = it }, prevOnLeft = true, nextOnLeft = false, prevTip = "previous", nextTip = "next")
            }
            LabeledRow("L(Next), R(Prev)") {
                G20LayoutSpinner(nextLeft, { nextLeft = it }, prevOnLeft = false, nextOnLeft = true, prevTip = "previous", nextTip = "next")
            }
            OutputBox("default=$defaultValue · rtl=$rtl · prevLeft=$prevLeft · nextLeft=$nextLeft")
            HintText("The custom rows move the previous/next arrow buttons to either side of the editor.")
        }
    }
}

// ---------------------------------------------------------------------------
// 10. SpinnerDateModel
// ---------------------------------------------------------------------------

@Composable
fun SpinnerDateModelTip() {
    var day by remember { mutableIntStateOf(0) }
    var boundedDay by remember { mutableIntStateOf(0) }
    var focusDay by remember { mutableIntStateOf(0) }
    var fieldSelection by remember { mutableStateOf("not focused") }
    var fieldValue by remember { mutableStateOf(TextFieldValue(g20Date(0))) }
    var log by remember { mutableStateOf("Today is ${g20Date(0)}; the minimum is today 00:00.") }
    LaunchedEffect(focusDay) {
        fieldValue = TextFieldValue(g20Date(focusDay))
    }
    ScrollableExample {
        DemoSection("Calendar.DAY_OF_MONTH") {
            DemoRow {
                JSpinner(day, { day = it }, min = -3650, max = 3650, modifier = Modifier.width(100.dp))
                JLabel(g20Date(day))
            }
            HintText("A date model stepping by day; typed offsets are clamped to the allowed range.")
        }
        DemoSection("min: today at 00:00") {
            DemoRow {
                JSpinner(boundedDay, { boundedDay = it }, min = 0, max = 3650, modifier = Modifier.width(100.dp))
                JLabel(g20Date(boundedDay))
            }
            HintText("The lower bound refuses dates before the start of today.")
        }
        DemoSection("DateEditor + FocusListener") {
            DemoRow {
                JSpinner(focusDay, {
                    focusDay = it
                    log = "date changed to ${g20Date(it)}"
                }, min = -3650, max = 3650, modifier = Modifier.width(100.dp))
                Box(
                    Modifier
                        .width(120.dp)
                        .height(24.dp)
                        .background(LocalSwingLookAndFeel.current.colors.fieldBackground)
                        .border(1.dp, LocalSwingLookAndFeel.current.colors.fieldBorder),
                ) {
                    BasicTextField(
                        value = fieldValue,
                        onValueChange = { fieldValue = it },
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 4.dp)
                            .onFocusChanged { focus ->
                                if (focus.isFocused) {
                                    fieldValue = TextFieldValue(g20Date(focusDay), TextRange(8, 10))
                                    fieldSelection = "selected dd · ${fieldValue.selection}"
                                    log = "focus gained → select(8, 10)"
                                }
                            },
                        textStyle = TextStyle(
                            color = LocalSwingLookAndFeel.current.colors.fieldForeground,
                            fontSize = LocalSwingLookAndFeel.current.metrics.fontSize,
                        ),
                        readOnly = true,
                        singleLine = true,
                    )
                }
                JLabel(fieldSelection, fontSize = 11.sp)
            }
            OutputBox(log)
            HintText("Focusing the formatted field selects the dd segment, just like the editor's focus listener.")
        }
    }
}

// ---------------------------------------------------------------------------
// 11. SpinnerEditorAlignment
// ---------------------------------------------------------------------------

@Composable
private fun G20AlignedSpinner(
    value: Int,
    align: TextAlign,
    onValueChange: (Int) -> Unit,
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        JTextField(
            "$value",
            { text -> text.toIntOrNull()?.let { onValueChange(it.coerceIn(0, 10)) } },
            modifier = Modifier.width(110.dp),
            horizontalAlignment = align,
        )
        Column {
            JButton("▲", { onValueChange((value + 1).coerceAtMost(10)) }, Modifier.height(22.dp), minWidth = 36.dp)
            JButton("▼", { onValueChange((value - 1).coerceAtLeast(0)) }, Modifier.height(22.dp), minWidth = 36.dp)
        }
    }
}

@Composable
fun SpinnerEditorAlignmentTip() {
    var alignment by remember { mutableIntStateOf(0) }
    var listIndex by remember { mutableIntStateOf(0) }
    var number by remember { mutableIntStateOf(5) }
    val names = listOf("LEADING", "CENTER", "TRAILING")
    val textAlign = when (alignment) {
        1 -> TextAlign.Center
        2 -> TextAlign.End
        else -> TextAlign.Start
    }
    val horizontal = when (alignment) {
        1 -> Alignment.CenterHorizontally
        2 -> Alignment.End
        else -> Alignment.Start
    }
    ScrollableExample {
        DemoSection("Spinner.editorAlignment") {
            DemoRow {
                names.forEachIndexed { index, name ->
                    JRadioButton(name, alignment == index, { alignment = index })
                }
            }
            LabeledRow("SpinnerListModel") {
                JButton("−", {
                    listIndex = (listIndex + 6) % 7
                }, Modifier.width(30.dp))
                JLabel(g20Weekdays[listIndex], Modifier.width(120.dp), horizontalAlignment = horizontal)
                JButton("+", { listIndex = (listIndex + 1) % 7 }, Modifier.width(30.dp))
            }
            LabeledRow("SpinnerDateModel") {
                Box(Modifier.width(140.dp)) {
                    BasicText(
                        g20Date(0),
                        style = TextStyle(
                            color = LocalSwingLookAndFeel.current.colors.fieldForeground,
                            fontSize = LocalSwingLookAndFeel.current.metrics.fontSize,
                            textAlign = textAlign,
                        ),
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
            LabeledRow("SpinnerNumberModel") {
                G20AlignedSpinner(number, textAlign, { number = it })
            }
            OutputBox("alignment = ${names[alignment]}\nlist=${g20Weekdays[listIndex]}, number=$number")
            HintText("All three editors follow the selected horizontal alignment.")
        }
    }
}

// ---------------------------------------------------------------------------
// 12. SpinnerEditorBorderPainted
// ---------------------------------------------------------------------------

@Composable
fun SpinnerEditorBorderPaintedTip() {
    val look = LocalSwingLookAndFeel.current
    var painted by remember { mutableStateOf(true) }
    var value by remember { mutableIntStateOf(5) }
    var log by remember { mutableStateOf("Spinner.editorBorderPainted=${look.name}") }
    ScrollableExample {
        DemoSection("Editor border painted") {
            JCheckBox("Spinner.editorBorderPainted", painted, {
                painted = it
                log = "Spinner.editorBorderPainted=$it for ${look.name}"
            })
            Row(verticalAlignment = Alignment.CenterVertically) {
                JPanel(
                    Modifier.width(140.dp).height(28.dp),
                    background = look.colors.fieldBackground,
                    border = if (painted) SwingBorder.Line(look.colors.fieldBorder) else null,
                ) {
                    Box(Modifier.fillMaxSize().padding(horizontal = 6.dp), contentAlignment = Alignment.CenterStart) {
                        BasicText("$value", style = TextStyle(color = look.colors.fieldForeground, fontSize = look.metrics.fontSize))
                    }
                }
                JButton("▲", { value += 1 }, Modifier.width(32.dp))
                JButton("▼", { value -= 1 }, Modifier.width(32.dp))
            }
            OutputBox(log)
            HintText("Disabling the key removes only the editor border; the spinner arrows stay usable.")
        }
    }
}

// ---------------------------------------------------------------------------
// 13. SpinnerLocalDateTimeModel
// ---------------------------------------------------------------------------

@Composable
fun SpinnerLocalDateTimeModelTip() {
    var dateOffset by remember { mutableIntStateOf(0) }
    var instantOffset by remember { mutableIntStateOf(0) }
    var hour by remember { mutableIntStateOf(12) }
    val log = buildString {
        append("today       ${g20Date(0)} 00:00\n")
        append("min (-2d)   ${g20Date(-2)} 00:00\n")
        append("max (+7d)   ${g20Date(7)} 00:00\n")
        append("model       ${g20Date(dateOffset)}\n")
        append("toInstant   ${g20Date(instantOffset)} ${g20Pad(hour)}:00\n")
        append("LocalDateTime ${g20Date(dateOffset)} ${g20Pad(hour)}:30")
    }
    ScrollableExample {
        DemoSection("SpinnerDateModel") {
            DemoRow {
                JSpinner(dateOffset, { dateOffset = it }, min = -2, max = 7, modifier = Modifier.width(90.dp))
                JLabel(g20Date(dateOffset))
            }
        }
        DemoSection("SpinnerDateModel / toInstant") {
            DemoRow {
                JSpinner(instantOffset, { instantOffset = it }, min = -2, max = 7, modifier = Modifier.width(90.dp))
                JSpinner(hour, { hour = it }, min = 0, max = 23, modifier = Modifier.width(90.dp))
                JLabel("${g20Date(instantOffset)} ${g20Pad(hour)}:00")
            }
        }
        DemoSection("SpinnerLocalDateTimeModel") {
            DemoRow {
                JSpinner(dateOffset, { dateOffset = it }, min = -2, max = 7, modifier = Modifier.width(90.dp))
                JSpinner(hour, { hour = it }, min = 0, max = 23, modifier = Modifier.width(90.dp))
                JLabel("${g20Date(dateOffset)} ${g20Pad(hour)}:30")
            }
        }
        OutputBox(log)
        HintText("Three models share the range today-2 … today+7; the last one keeps a LocalDateTime value.")
    }
}

// ---------------------------------------------------------------------------
// 14. SpinnerMenuItem
// ---------------------------------------------------------------------------

@Composable
fun SpinnerMenuItemTip() {
    var spinnerLeft by remember { mutableIntStateOf(100) }
    var spinnerRight by remember { mutableIntStateOf(150) }
    var sliderLeft by remember { mutableIntStateOf(90) }
    var sliderRight by remember { mutableIntStateOf(50) }
    var log by remember { mutableStateOf("Components embedded in menu rows stay live.") }
    ScrollableExample {
        DemoSection("JSpinner menu") {
            LabeledRow("L:") {
                JSpinner(spinnerLeft, { spinnerLeft = it }, min = 10, max = 300, step = 10, modifier = Modifier.width(90.dp))
            }
            LabeledRow("R:") {
                JSpinner(spinnerRight, { spinnerRight = it }, min = 10, max = 300, step = 10, modifier = Modifier.width(90.dp))
            }
            JSeparator()
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                JLabel("Component menu items")
                JLabel("$spinnerLeft / $spinnerRight", fontSize = 11.sp)
            }
            JSeparator()
            JButton("JMenuItem1", { log = "JMenuItem1 selected" })
            JButton("JMenuItem2", { log = "JMenuItem2 selected" })
        }
        DemoSection("JSlider menu") {
            LabeledRow("L:") {
                JSlider(sliderLeft, { sliderLeft = it }, modifier = Modifier.width(180.dp))
                JLabel("$sliderLeft")
            }
            LabeledRow("R:") {
                JSlider(sliderRight, { sliderRight = it }, modifier = Modifier.width(180.dp))
                JLabel("$sliderRight")
            }
            JSeparator()
            JButton("JMenuItem3", { log = "JMenuItem3 selected" })
            JButton("JMenuItem4", { log = "JMenuItem4 selected" })
        }
        OutputBox(log)
        HintText("The interactive controls live inside menu-style rows; separators and plain items keep their normal behavior.")
    }
}

// ---------------------------------------------------------------------------
// 15. SpinnerNumberModel
// ---------------------------------------------------------------------------

@Composable
fun SpinnerNumberModelTip() {
    val labels = listOf("Byte", "Short", "Integer", "Long")
    val maxima = listOf(127, 32767, 1_000_000_000, 1_000_000_000)
    var primitive by remember { mutableStateOf(listOf(7, 1234, 123456789, 123456789)) }
    var boxed by remember { mutableStateOf(listOf(7, 1234, 123456789, 123456789)) }
    ScrollableExample {
        DemoSection("Byte, Short, Integer, Long") {
            labels.forEachIndexed { index, label ->
                DemoRow {
                    JLabel(label, Modifier.width(70.dp))
                    JSpinner(
                        primitive[index],
                        { newValue -> primitive = primitive.toMutableList().also { it[index] = newValue } },
                        min = 0,
                        max = maxima[index],
                        modifier = Modifier.width(150.dp),
                    )
                    JLabel("max ${maxima[index]}", fontSize = 11.sp)
                }
            }
        }
        DemoSection("Long.valueOf") {
            labels.forEachIndexed { index, label ->
                DemoRow {
                    JLabel(label, Modifier.width(70.dp))
                    JSpinner(
                        boxed[index],
                        { newValue -> boxed = boxed.toMutableList().also { it[index] = newValue } },
                        min = 0,
                        max = maxima[index],
                        modifier = Modifier.width(150.dp),
                    )
                }
            }
        }
        OutputBox("primitive=${primitive.joinToString()}\nboxed=${boxed.joinToString()}\nInt-backed models cap at ${Int.MAX_VALUE}")
        HintText("Each column uses a different numeric maximum; the gallery model is Int-based, so Long is represented within Int range.")
    }
}

// ---------------------------------------------------------------------------
// 16. SpinnerNumberModelGroup
// ---------------------------------------------------------------------------

@Composable
fun SpinnerNumberModelGroupTip() {
    var values by remember { mutableStateOf(listOf(100, 0, 0)) }
    var log by remember { mutableStateOf("100 + 0 + 0 = 100") }

    fun setValue(index: Int, raw: Int) {
        val bounded = raw.coerceIn(0, 100)
        val next = values.toMutableList()
        next[index] = bounded
        val remaining = 100 - bounded
        val others = listOf(0, 1, 2).filter { it != index }
        val oldOtherSum = values[others[0]] + values[others[1]]
        val firstShare = if (oldOtherSum == 0) remaining / 2 else remaining * values[others[0]] / oldOtherSum
        next[others[0]] = firstShare.coerceIn(0, 100)
        next[others[1]] = (remaining - next[others[0]]).coerceIn(0, 100)
        values = next
        log = "${next[0]} + ${next[1]} + ${next[2]} = ${next.sum()}"
    }

    ScrollableExample {
        DemoSection("SpinnerNumberModel group") {
            DemoRow {
                values.forEachIndexed { index, value ->
                    JSpinner(
                        value,
                        { setValue(index, it) },
                        min = 0,
                        max = 100,
                        modifier = Modifier.width(90.dp),
                    )
                }
            }
            JProgressBar(
                value = values.sum(),
                modifier = Modifier.fillMaxWidth(),
                stringPainted = true,
                string = "sum ${values.sum()}",
            )
            OutputBox(log)
            HintText("Changing one model redistributes the difference across the other two so the total stays 100.")
        }
    }
}

// ---------------------------------------------------------------------------
// 17. SpinnerTextColor
// ---------------------------------------------------------------------------

@Composable
private fun G20WeekdayColor(index: Int): Color = when (index) {
    0 -> Color(0xFFC62828)
    6 -> Color(0xFF1565C0)
    else -> LocalSwingLookAndFeel.current.colors.foreground
}

@Composable
fun SpinnerTextColorTip() {
    var plainIndex by remember { mutableIntStateOf(0) }
    var coloredIndex by remember { mutableIntStateOf(0) }
    ScrollableExample {
        DemoSection("JSpinner") {
            LabeledRow("week") {
                JSpinner(g20Weekdays, plainIndex, { plainIndex = it }, Modifier.width(180.dp))
                JLabel(g20Weekdays[plainIndex])
            }
            HintText("A plain list spinner renders the same text in the ordinary foreground color.")
        }
        DemoSection("ColorSpinner (JComboBox)") {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Column {
                    JButton("▲", {
                        coloredIndex = (coloredIndex + 6) % 7
                    }, Modifier.width(34.dp))
                    JButton("▼", {
                        coloredIndex = (coloredIndex + 1) % 7
                    }, Modifier.width(34.dp))
                }
                JPanel(
                    Modifier.width(180.dp).height(28.dp),
                    background = LocalSwingLookAndFeel.current.colors.fieldBackground,
                    border = SwingBorder.Line(LocalSwingLookAndFeel.current.colors.fieldBorder),
                ) {
                    Box(Modifier.fillMaxSize().padding(horizontal = 6.dp), contentAlignment = Alignment.CenterStart) {
                        JLabel(g20Weekdays[coloredIndex], color = G20WeekdayColor(coloredIndex))
                    }
                }
                JLabel("weekend colors", fontSize = 11.sp)
            }
            HintText("Sunday is red and Saturday is blue; the arrow buttons change the selected day.")
        }
        OutputBox("plain=${g20Weekdays[plainIndex]}\ncolored=${g20Weekdays[coloredIndex]}")
    }
}

// ---------------------------------------------------------------------------
// 18. SplashScreen
// ---------------------------------------------------------------------------

@Composable
private fun G20Splash(visible: Boolean, onDismiss: () -> Unit) {
    JWindow(visible = visible, onDismissRequest = onDismiss, width = 360.dp) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(210.dp)
                .background(Brush.linearGradient(listOf(Color(0xFF1E3A5F), Color(0xFF0D1B2A)))),
            contentAlignment = Alignment.Center,
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(8.dp)) {
                JLabel("SWING KMP", fontSize = 26.sp, color = Color.White)
                JLabel("Loading examples…", color = Color(0xFFB0BEC5))
                Canvas(Modifier.width(160.dp).height(12.dp)) {
                    val x = size.width * 0.65f
                    drawRoundRect(Color(0xFF4FC3F7), topLeft = Offset(0f, 2f), size = Size(x, size.height - 4f), cornerRadius = CornerRadius(6.dp.toPx()))
                    drawRoundRect(Color(0xFF37474F), topLeft = Offset(x + 4.dp.toPx(), 2f), size = Size(size.width - x - 4.dp.toPx(), size.height - 4f), cornerRadius = CornerRadius(6.dp.toPx()))
                }
                JLabel("please wait", fontSize = 10.sp, color = Color(0xFF90A4AE))
            }
        }
    }
}

@Composable
fun SplashScreenTip() {
    var showSplash by remember { mutableStateOf(false) }
    var log by remember { mutableStateOf("Press Replay splash to show the splash window.") }
    LaunchedEffect(showSplash) {
        if (showSplash) {
            delay(1600)
            showSplash = false
            log = "Splash disposed → main frame shown"
        }
    }
    ScrollableExample {
        DemoSection("Splash screen") {
            DemoRow {
                JButton("Replay splash", {
                    showSplash = true
                    log = "Opening splash window…"
                })
                JLabel(if (showSplash) "splash visible" else "main frame visible")
            }
            JFrame(
                title = "Splash demo frame",
                decorated = true,
                modifier = Modifier.fillMaxWidth().height(170.dp),
            ) {
                Row(Modifier.fillMaxSize().padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    JTree(
                        remember {
                            JTreeNode(
                                "root",
                                listOf(
                                    JTreeNode("alpha", listOf(JTreeNode("a.txt"))),
                                    JTreeNode("beta", listOf(JTreeNode("b.txt"))),
                                ),
                            )
                        },
                        modifier = Modifier.width(220.dp).fillMaxHeight(),
                    )
                    JLabel("Main content is ready after the splash closes.")
                }
            }
            OutputBox(log)
            HintText("The splash window is composed above the frame and dismissed by a delayed state change.")
        }
    }
    G20Splash(showSplash) {
        showSplash = false
        log = "Splash dismissed manually"
    }
}

// ---------------------------------------------------------------------------
// 19. SplitButton
// ---------------------------------------------------------------------------

@Composable
fun SplitButtonTip() {
    val strategies = listOf(
        "Create a merge commit" to "All commits from this branch\nwill be added to the base branch\nvia a merge commit.",
        "Squash and merge" to "The 1 commit from this branch\nwill be added to the base branch.",
        "Rebase and merge" to "The 1 commit from this branch\nwill be rebased and added to the\nbase branch.",
    )
    var strategy by remember { mutableIntStateOf(0) }
    var menu by remember { mutableStateOf(false) }
    var log by remember { mutableStateOf("Choose a merge strategy from the split button.") }
    val entries = strategies.mapIndexed { index, pair ->
        JMenuItemModel.Action(pair.first, onClick = {
            strategy = index
            menu = false
            log = "Selected \"${pair.first}\""
        })
    }
    ScrollableExample {
        DemoSection("Split button") {
            Box(Modifier.fillMaxWidth()) {
                DemoRow {
                    JButton(strategies[strategy].first, {
                        log = "Merged using \"${strategies[strategy].first}\""
                    })
                    JButton("▾", { menu = !menu }, minWidth = 32.dp)
                }
                JPopupMenu(
                    entries = entries,
                    visible = menu,
                    onDismissRequest = { menu = false },
                    offset = IntOffset(0, 34),
                )
            }
            OutputBox(strategies[strategy].first + "\n" + strategies[strategy].second)
            DemoRow {
                JButton("Clear log", { log = "Choose a merge strategy from the split button." })
                JLabel(log.split('\n').last(), fontSize = 11.sp)
            }
            HintText("The primary button applies the current strategy; the arrow opens a wide menu of rich choices.")
        }
    }
}

// ---------------------------------------------------------------------------
// 20. SplitPaneResetToPreferredSizes
// ---------------------------------------------------------------------------

@Composable
fun SplitPaneResetToPreferredSizesTip() {
    var leftPreferred by remember { mutableIntStateOf(100) }
    var rightPreferred by remember { mutableIntStateOf(150) }
    var divider by remember { mutableFloatStateOf(0.4f) }
    var resizeWeight by remember { mutableIntStateOf(0) }
    var log by remember { mutableStateOf("left:100,right:150,loc:0.40,weight:0.0") }

    fun record(location: Float) {
        log = "left:$leftPreferred,right:$rightPreferred,loc:${(location * 100).roundToInt() / 100f},weight:${resizeWeight / 2f}"
    }

    ScrollableExample {
        DemoSection("Reset to preferred sizes") {
            LabeledRow("Left width") {
                JSpinner(leftPreferred, { leftPreferred = it }, min = 10, max = 300, step = 10, modifier = Modifier.width(100.dp))
            }
            LabeledRow("Right width") {
                JSpinner(rightPreferred, { rightPreferred = it }, min = 10, max = 300, step = 10, modifier = Modifier.width(100.dp))
            }
            DemoRow {
                JButton("resetToPreferredSizes", {
                    divider = leftPreferred.toFloat() / (leftPreferred + rightPreferred).toFloat()
                    record(divider)
                })
                JButton("setDividerLocation(.5)", {
                    divider = 0.5f
                    record(divider)
                })
                JButton("selectMin", {
                    divider = 0.08f
                    record(divider)
                })
                JButton("selectMax", {
                    divider = 0.92f
                    record(divider)
                })
            }
            LabeledRow("ResizeWeight") {
                listOf("0.0", "0.5", "1.0").forEachIndexed { index, label ->
                    JRadioButton(label, resizeWeight == index, {
                        resizeWeight = index
                        record(divider)
                    })
                }
            }
            JSplitPane(
                first = {
                    Box(
                        Modifier.fillMaxSize().background(LocalSwingLookAndFeel.current.colors.fieldBackground),
                        contentAlignment = Alignment.Center,
                    ) {
                        JLabel("preferred ${leftPreferred}px")
                    }
                },
                second = {
                    Box(
                        Modifier.fillMaxSize().background(LocalSwingLookAndFeel.current.colors.controlBackground),
                        contentAlignment = Alignment.Center,
                    ) {
                        JLabel("preferred ${rightPreferred}px")
                    }
                },
                modifier = Modifier.fillMaxWidth().height(190.dp),
                dividerLocation = divider,
                onDividerLocationChange = { value ->
                    divider = value
                    when (resizeWeight) {
                        0 -> leftPreferred = (value * 320f).roundToInt().coerceIn(10, 300)
                        2 -> rightPreferred = ((1f - value) * 320f).roundToInt().coerceIn(10, 300)
                        else -> {
                            leftPreferred = (value * 320f).roundToInt().coerceIn(10, 300)
                            rightPreferred = ((1f - value) * 320f).roundToInt().coerceIn(10, 300)
                        }
                    }
                    record(value)
                },
                oneTouchExpandable = true,
            )
            OutputBox(log)
            HintText("Reset computes the divider from both preferred widths; min/max and one-touch arrows move it to the ends.")
        }
    }
}

// ---------------------------------------------------------------------------
// 21. SpotlightTabbedPane
// ---------------------------------------------------------------------------

@Composable
fun SpotlightTabbedPaneTip() {
    val titles = listOf("File", "Home", "Data", "Help")
    val enabled = listOf(true, true, false, true)
    val background = Color(0xFF111111)
    val inactive = Color(0xFF8A8A8A)
    val disabledColor = Color(0xFF555555)
    var selected by remember { mutableIntStateOf(0) }
    var hovered by remember { mutableIntStateOf(-1) }
    val target = if (hovered >= 0 && enabled[hovered]) hovered else selected
    val spotlight by animateFloatAsState(target.toFloat(), tween(220), label = "spotlight")
    ScrollableExample {
        DemoSection("Spotlight tabs") {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(150.dp)
                    .background(background)
                    .drawBehind {
                        val cell = size.width / titles.size
                        val x = spotlight * cell + 3.dp.toPx()
                        drawRoundRect(
                            color = Color(0xFF2A2A2A),
                            topLeft = Offset(x, 3.dp.toPx()),
                            size = Size(cell - 6.dp.toPx(), size.height - 6.dp.toPx()),
                            cornerRadius = CornerRadius(12.dp.toPx()),
                        )
                    },
            ) {
                Column(Modifier.fillMaxSize()) {
                    Row(Modifier.fillMaxWidth().height(46.dp)) {
                        titles.forEachIndexed { index, title ->
                            val interaction = remember { MutableInteractionSource() }
                            val isHovered by interaction.collectIsHoveredAsState()
                            LaunchedEffect(isHovered) {
                                if (isHovered) hovered = index else if (hovered == index) hovered = -1
                            }
                            Box(
                                Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .hoverable(interaction)
                                    .clickable(enabled = enabled[index]) { selected = index },
                                contentAlignment = Alignment.Center,
                            ) {
                                JLabel(
                                    title,
                                    color = when {
                                        !enabled[index] -> disabledColor
                                        selected == index -> Color.White
                                        else -> inactive
                                    },
                                    fontSize = 15.sp,
                                )
                            }
                        }
                    }
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        JLabel(
                            "Content: ${titles[selected]}",
                            color = inactive,
                            fontSize = 16.sp,
                        )
                    }
                }
            }
            OutputBox("selected=${titles[selected]} (${selected + 1}/${titles.size}) · Data disabled")
            HintText("The spotlight rectangle animates between hovered and selected tabs; the disabled Data tab is skipped.")
        }
    }
}

// ---------------------------------------------------------------------------
// 22. StandingsTables
// ---------------------------------------------------------------------------

@Composable
private fun G20StandingsTable(
    standings: List<G20Standing>,
    selected: Int?,
    onSelected: (Int) -> Unit,
    modifier: Modifier = Modifier,
    sortColumn: Int = -1,
    ascending: Boolean = true,
    onHeaderClick: ((Int) -> Unit)? = null,
) {
    val look = LocalSwingLookAndFeel.current
    Column(modifier.background(look.colors.fieldBackground)) {
        Row(Modifier.fillMaxWidth().height(22.dp).background(look.colors.tableHeaderBackground)) {
            g20StandingHeaders.forEachIndexed { index, header ->
                val weight = if (index == 1) 2.6f else if (index == 0) 0.5f else 0.75f
                Box(
                    Modifier
                        .weight(weight)
                        .fillMaxHeight()
                        .then(if (onHeaderClick != null) Modifier.clickable { onHeaderClick(index) } else Modifier),
                    contentAlignment = Alignment.Center,
                ) {
                    JLabel(
                        header + if (sortColumn == index) (if (ascending) " ▲" else " ▼") else "",
                        color = look.colors.tableHeaderForeground,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }
        }
        standings.forEachIndexed { row, standing ->
            val background = g20StandingBackground(standing, row)
            Row(
                Modifier
                    .fillMaxWidth()
                    .height(19.dp)
                    .background(background)
                    .then(
                        if (selected == standing.position) Modifier.border(1.dp, look.colors.accent) else Modifier,
                    )
                    .clickable { onSelected(standing.position) },
                verticalAlignment = Alignment.CenterVertically,
            ) {
                g20StandingHeaders.forEachIndexed { column, _ ->
                    val weight = if (column == 1) 2.6f else if (column == 0) 0.5f else 0.75f
                    JLabel(
                        standing.cell(column),
                        Modifier.weight(weight),
                        color = Color.Black,
                        fontSize = 10.sp,
                        horizontalAlignment = if (column == 1) Alignment.Start else Alignment.CenterHorizontally,
                        maxLines = 1,
                    )
                }
            }
        }
    }
}

@Composable
fun StandingsTablesTip() {
    var selected by remember { mutableStateOf<Int?>(null) }
    ScrollableExample {
        DemoSection("League standings") {
            JScrollPane(Modifier.fillMaxWidth().height(300.dp), verticalScrollBarPolicy = SwingScrollBarPolicy.AsNeeded) {
                G20StandingsTable(g20Standings, selected, { selected = it })
            }
            OutputBox(selected?.let { "selected position #$it" } ?: "Promotion, playoff and relegation zones are color-coded.")
            HintText("Rows use promotion/playoff/relegation colors, alternating stripes, and centered numeric cells.")
        }
    }
}

// ---------------------------------------------------------------------------
// 23. StandingsTablesComparator
// ---------------------------------------------------------------------------

@Composable
fun StandingsTablesComparatorTip() {
    var column by remember { mutableIntStateOf(9) }
    var ascending by remember { mutableIntStateOf(0) }
    var selected by remember { mutableStateOf<Int?>(null) }
    val asc = ascending == 0
    val sorted = remember(column, asc) {
        val base = when (column) {
            0 -> g20Standings.sortedBy { it.position }
            1 -> g20Standings.sortedBy { it.team }
            2 -> g20Standings.sortedBy { it.matches }
            3 -> g20Standings.sortedBy { it.wins }
            4 -> g20Standings.sortedBy { it.draws }
            5 -> g20Standings.sortedBy { it.losses }
            6 -> g20Standings.sortedBy { it.goalsFor }
            7 -> g20Standings.sortedBy { it.goalsAgainst }
            8 -> g20Standings.sortedBy { it.goalDifference }
            else -> g20Standings.sortedWith(compareBy({ it.points }, { it.goalDifference }))
        }
        if (asc) base else base.reversed()
    }
    ScrollableExample {
        DemoSection("Comparator-driven standings") {
            G20StandingsTable(
                standings = sorted,
                selected = selected,
                onSelected = { selected = it },
                modifier = Modifier.fillMaxWidth(),
                sortColumn = column,
                ascending = asc,
                onHeaderClick = { clicked ->
                    if (clicked == column) ascending = 1 - ascending else {
                        column = clicked
                        ascending = 0
                    }
                },
            )
            OutputBox(
                "sort: ${g20StandingHeaders[column]} ${if (asc) "ASCENDING" else "DESCENDING"}\n" +
                    if (column == 9) "Points comparator falls back to goal difference." else "Custom comparator for column $column.",
            )
            HintText("Click a header: points sort compares points first and goal difference on ties, like setComparator(9, …).")
        }
    }
}

// ---------------------------------------------------------------------------
// 24. StartEditingPopupMenu
// ---------------------------------------------------------------------------

@Composable
fun StartEditingPopupMenuTip() {
    var labels by remember { mutableStateOf(listOf("alpha", "beta", "gamma")) }
    var selectedLeaf by remember { mutableStateOf<String?>(null) }
    var menu by remember { mutableStateOf(false) }
    var inlineEditing by remember { mutableStateOf(false) }
    var dialogVisible by remember { mutableStateOf(false) }
    var draft by remember { mutableStateOf("") }
    var log by remember { mutableStateOf("Select a leaf, then choose Edit from the popup.") }
    val root = remember(labels) { JTreeNode("root", labels.map { JTreeNode(it) }) }
    val expandedState = remember(root) { mutableStateOf(g20AllNodes(root)) }
    val canEdit = selectedLeaf != null && labels.contains(selectedLeaf)

    fun rename(old: String?, value: String) {
        if (old == null) return
        labels = labels.map { if (it == old) value.ifBlank { old } else it }
        selectedLeaf = value.ifBlank { old }
        log = "Renamed \"$old\" → \"${value.ifBlank { old }}\""
        inlineEditing = false
        dialogVisible = false
    }

    val entries = listOf(
        JMenuItemModel.Action("Edit", onClick = {
            if (canEdit) {
                draft = selectedLeaf.orEmpty()
                inlineEditing = true
                log = "startEditingAtPath($selectedLeaf)"
            }
            menu = false
        }, enabled = canEdit),
        JMenuItemModel.Action("Edit Dialog", onClick = {
            if (canEdit) {
                draft = selectedLeaf.orEmpty()
                dialogVisible = true
                log = "Rename dialog opened for $selectedLeaf"
            }
            menu = false
        }, enabled = canEdit),
        JMenuItemModel.Separator,
        JMenuItemModel.Action("JMenuItem1", onClick = { log = "JMenuItem1 selected" }),
        JMenuItemModel.Action("JMenuItem2", onClick = { log = "JMenuItem2 selected" }),
    )

    ScrollableExample {
        DemoSection("Tree popup editing") {
            Box(Modifier.fillMaxWidth()) {
                Column(Modifier.fillMaxWidth()) {
                    JScrollPane(Modifier.fillMaxWidth().height(160.dp)) {
                        JTree(
                            root,
                            selected = root.children.firstOrNull { it.label == selectedLeaf },
                            onSelectionChange = { node ->
                                selectedLeaf = if (node.children.isEmpty()) node.label else null
                                log = if (node.children.isEmpty()) "selected leaf ${node.label}" else "select a leaf to edit"
                            },
                            expandedNodes = expandedState.value,
                            onExpandedChange = { expandedState.value = it },
                        )
                    }
                    DemoRow {
                        JButton("Show popup", {
                            menu = true
                            log = if (canEdit) "popup for $selectedLeaf" else "select exactly one leaf first"
                        })
                        JButton("JMenuItem1", { log = "JMenuItem1 selected" })
                        JButton("JMenuItem2", { log = "JMenuItem2 selected" })
                    }
                }
                JPopupMenu(
                    entries = entries,
                    visible = menu,
                    onDismissRequest = { menu = false },
                    offset = IntOffset(160, 60),
                )
            }
            if (inlineEditing) {
                DemoRow {
                    JTextField(draft, { draft = it }, modifier = Modifier.width(180.dp))
                    JButton("OK", { rename(selectedLeaf, draft) })
                    JButton("Cancel", {
                        inlineEditing = false
                        log = "inline edit cancelled"
                    })
                }
            }
            OutputBox(log)
            HintText("Edit is disabled unless one leaf is selected; mouse double-clicks never start editing.")
        }
    }

    JWindow(
        visible = dialogVisible,
        onDismissRequest = { dialogVisible = false },
        width = 320.dp,
    ) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            JLabel("Rename \"${selectedLeaf.orEmpty()}\"", fontWeight = FontWeight.Bold)
            JTextField(draft, { draft = it }, modifier = Modifier.fillMaxWidth())
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                JButton("OK", { rename(selectedLeaf, draft) })
                JButton("Cancel", { dialogVisible = false })
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 25. StatusBar
// ---------------------------------------------------------------------------

@Composable
fun StatusBarTip() {
    val look = LocalSwingLookAndFeel.current
    val density = LocalDensity.current
    var width by remember { mutableFloatStateOf(360f) }
    var height by remember { mutableFloatStateOf(220f) }
    var log by remember { mutableStateOf("Drag the bottom-right grip to resize the window.") }
    ScrollableExample {
        DemoSection("Status bar") {
            Box(
                Modifier
                    .width(width.dp)
                    .height(height.dp)
                    .background(look.colors.background)
                    .border(1.dp, look.colors.windowBorder),
            ) {
                Column(Modifier.fillMaxSize()) {
                    JTextArea(
                        "Window content\n\nDrag the grip in the status bar.",
                        {},
                        modifier = Modifier.weight(1f).fillMaxWidth(),
                        editable = false,
                        rows = 5,
                    )
                    Row(
                        Modifier.fillMaxWidth().height(24.dp).background(look.colors.panelBackground),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        JLabel("Ready", Modifier.padding(start = 6.dp), fontSize = 11.sp)
                        Spacer(Modifier.weight(1f))
                        Canvas(
                            Modifier
                                .size(18.dp)
                                .pointerInput(Unit) {
                                    detectDragGestures { _, drag ->
                                        val dx = drag.x / density.density
                                        val dy = drag.y / density.density
                                        width = (width + dx).coerceIn(240f, 720f)
                                        height = (height + dy).coerceIn(160f, 420f)
                                        log = "window ${width.roundToInt()} × ${height.roundToInt()}"
                                    }
                                },
                        ) {
                            val square = Color(0xFFA0A0A0)
                            for (row in 0..2) {
                                for (column in 0..row) {
                                    drawRect(
                                        square,
                                        topLeft = Offset(
                                            size.width - 4f - column * 4f,
                                            size.height - 4f - (2 - row) * 4f,
                                        ),
                                        size = Size(2f, 2f),
                                    )
                                }
                            }
                        }
                    }
                }
            }
            OutputBox(log)
            HintText("The grip resizes the simulated frame in both directions, clamped to a sensible minimum.")
        }
    }
}

// ---------------------------------------------------------------------------
// 26. Stepper
// ---------------------------------------------------------------------------

@Composable
private fun G20Stepper(steps: List<String>, current: Int, horizontal: Boolean, modifier: Modifier = Modifier) {
    val look = LocalSwingLookAndFeel.current
    val progress by animateFloatAsState(current.toFloat(), tween(260), label = "stepprogress")
    val accent = look.colors.accent
    val idle = look.colors.border
    if (horizontal) {
        Row(modifier, verticalAlignment = Alignment.Top) {
            steps.forEachIndexed { index, label ->
                if (index > 0) {
                    Box(
                        Modifier
                            .weight(0.5f)
                            .padding(top = 13.dp)
                            .height(3.dp)
                            .background(if (index <= progress + 0.01f) accent else idle),
                    )
                }
                Column(Modifier.weight(0.9f), horizontalAlignment = Alignment.CenterHorizontally) {
                    Box(
                        Modifier
                            .size(28.dp)
                            .background(
                                if (index <= current) accent else look.colors.fieldBackground,
                                RoundedCornerShape(14.dp),
                            )
                            .border(1.dp, if (index <= current) accent else look.colors.border, RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.Center,
                    ) {
                        BasicText(
                            "${index + 1}",
                            style = TextStyle(
                                color = if (index <= current) Color.White else look.colors.disabledForeground,
                                fontSize = 12.sp,
                            ),
                        )
                    }
                    JLabel(label, Modifier.padding(top = 3.dp), fontSize = 10.sp, maxLines = 1)
                }
            }
        }
    } else {
        Column(modifier) {
            steps.forEachIndexed { index, label ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Row(Modifier.width(150.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            Modifier
                                .size(28.dp)
                                .background(
                                    if (index <= current) accent else look.colors.fieldBackground,
                                    RoundedCornerShape(14.dp),
                                )
                                .border(1.dp, if (index <= current) accent else look.colors.border, RoundedCornerShape(14.dp)),
                            contentAlignment = Alignment.Center,
                        ) {
                            BasicText(
                                "${index + 1}",
                                style = TextStyle(
                                    color = if (index <= current) Color.White else look.colors.disabledForeground,
                                    fontSize = 12.sp,
                                ),
                            )
                        }
                        JLabel(label, Modifier.padding(start = 8.dp), fontSize = 12.sp)
                    }
                    if (index < steps.lastIndex) {
                        Box(
                            Modifier
                                .padding(start = 13.dp)
                                .width(3.dp)
                                .height(22.dp)
                                .background(if (index + 1 <= progress + 0.01f) accent else idle),
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun StepperTip() {
    val steps = listOf("Order", "Your info", "Payment", "Confirmation")
    var current by remember { mutableIntStateOf(0) }
    var orientation by remember { mutableIntStateOf(0) }
    ScrollableExample {
        DemoSection("Stepper") {
            DemoRow {
                JComboBox(listOf("HORIZONTAL", "VERTICAL"), orientation, { orientation = it }, Modifier.width(140.dp))
                JButton("Previous Step", { if (current > 0) current -= 1 }, enabled = current > 0)
                JButton("Next Step", { if (current < steps.lastIndex) current += 1 }, enabled = current < steps.lastIndex)
            }
            G20Stepper(steps, current, orientation == 0, Modifier.fillMaxWidth().padding(8.dp))
            OutputBox("Current Step: ${current + 1} / ${steps.size} (${steps[current]})")
            HintText("Connectors fill as the current step advances; the orientation switch rebuilds the same step state.")
        }
    }
}

// ---------------------------------------------------------------------------
// 27. StickyHeaderList
// ---------------------------------------------------------------------------

@Composable
fun StickyHeaderListTip() {
    val look = LocalSwingLookAndFeel.current
    val density = LocalDensity.current
    val scroll = rememberScrollState()
    val items = remember {
        List(100) { index ->
            if (index % 10 == 0) "SECTION ${index / 10}" else "    ${index.toString().padStart(4, '0')}: entry"
        }
    }
    val rowHeight = 30.dp
    val rowPx = with(density) { rowHeight.toPx() }
    val firstVisible = (scroll.value / rowPx).toInt().coerceIn(0, items.lastIndex)
    val headerIndex = (firstVisible / 10) * 10
    ScrollableExample {
        DemoSection("Sticky header list") {
            Box(Modifier.fillMaxWidth().height(260.dp)) {
                JScrollPane(
                    Modifier.fillMaxSize(),
                    verticalScrollBarPolicy = SwingScrollBarPolicy.AsNeeded,
                    verticalScrollState = scroll,
                ) {
                    Column(Modifier.fillMaxWidth()) {
                        items.forEachIndexed { index, item ->
                            val header = index % 10 == 0
                            Box(
                                Modifier
                                    .fillMaxWidth()
                                    .height(rowHeight)
                                    .background(if (header) Color(0xFF616161) else look.colors.fieldBackground),
                                contentAlignment = Alignment.CenterStart,
                            ) {
                                JLabel(
                                    item,
                                    Modifier.padding(horizontal = 8.dp),
                                    color = if (header) Color.White else look.colors.fieldForeground,
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                )
                            }
                        }
                    }
                }
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(rowHeight)
                        .background(Color(0xFF616161)),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    JLabel(items[headerIndex], Modifier.padding(horizontal = 8.dp), color = Color.White, fontSize = 11.sp)
                }
            }
            OutputBox("first visible: $firstVisible · sticky header: ${items[headerIndex]}")
            HintText("The header at the top is repainted from the first visible section while the list scrolls beneath it.")
        }
    }
}

// ---------------------------------------------------------------------------
// 28. StringBounds
// ---------------------------------------------------------------------------

@Composable
fun StringBoundsTip() {
    val look = LocalSwingLookAndFeel.current
    val density = LocalDensity.current
    val measurer = rememberTextMeasurer()
    var text by remember { mutableStateOf("The quick brown fox") }
    val trimmed = text.trim()
    val result = remember(trimmed, look) {
        measurer.measure(
            AnnotatedString(trimmed),
            TextStyle(fontSize = look.metrics.fontSize, fontFamily = look.metrics.fontFamily),
        )
    }
    val widthDp = with(density) { result.size.width.toDp().value }
    val heightDp = with(density) { result.size.height.toDp().value }
    val baselineDp = with(density) { result.firstBaseline.toDp().value }
    val log = buildString {
        append("Font#getStringBounds(...):\n")
        append("  x=0.0000 y=${(baselineDp * -1f).roundToInt() / 1f} w=$widthDp h=$heightDp\n")
        append("TextLayout#getBounds():\n")
        append("  x=0.0000 y=${(baselineDp - heightDp).roundToInt()} w=$widthDp h=$heightDp\n")
        append("GlyphVector#getPixelBounds(...):\n")
        append("  w=$widthDp h=$heightDp baseline=${baselineDp.roundToInt()}\n")
        append("JLabel#getPreferredSize(): ${widthDp.roundToInt()} × ${heightDp.roundToInt()}\n")
        append("SwingUtilities.layoutCompoundLabel(...): ${widthDp.roundToInt()} × ${heightDp.roundToInt()}\n")
        append("chars=${trimmed.length} codePoints=${trimmed.codePointCountLike()}")
    }
    ScrollableExample {
        DemoSection("String bounds") {
            LabeledRow("Text") {
                JTextField(text, { text = it }, modifier = Modifier.fillMaxWidth())
            }
            JLabel(trimmed, fontSize = look.metrics.fontSize)
            JScrollPane(Modifier.fillMaxWidth().height(210.dp)) {
                JTextArea(log, {}, rows = 10, editable = false, lineWrap = false)
            }
            HintText("The measured width, height and baseline update as the text changes.")
        }
    }
}

private fun String.codePointCountLike(): Int = count { !it.isLowSurrogate() }

// ---------------------------------------------------------------------------
// 29. StringPaintedCellProgressBar
// ---------------------------------------------------------------------------

private data class G20ProgressRow(
    val id: Int,
    val name: String,
    val progress: Int,
    val status: String,
)

@Composable
fun StringPaintedCellProgressBarTip() {
    val scope = rememberCoroutineScope()
    val jobs = remember { mutableMapOf<Int, Job>() }
    var rows by remember { mutableStateOf(listOf(G20ProgressRow(1, "Name 1", 100, "Done"))) }
    var nextId by remember { mutableIntStateOf(2) }
    var log by remember { mutableStateOf("Add a row to start a background task.") }
    fun update(id: Int, transform: (G20ProgressRow) -> G20ProgressRow) {
        rows = rows.map { if (it.id == id) transform(it) else it }
    }
    fun add() {
        val id = nextId
        nextId += 1
        rows = rows + G20ProgressRow(id, "example $id", 0, "running")
        log = "Started task $id"
        jobs[id] = scope.launch {
            for (value in 0..100 step 5) {
                delay(70)
                update(id) { it.copy(progress = value) }
            }
            update(id) { it.copy(status = "Done") }
            log = "Task $id finished"
            jobs.remove(id)
        }
    }
    ScrollableExample {
        DemoSection("Progress column") {
            JScrollPane(Modifier.fillMaxWidth().height(210.dp)) {
                // Reserve room for the value and action columns, including when the pane scrolls horizontally.
                Column(Modifier.width(480.dp)) {
                    rows.forEach { row ->
                        DemoRow(Modifier.padding(vertical = 2.dp)) {
                            JLabel(row.id.toString(), Modifier.width(24.dp), fontSize = 11.sp)
                            JLabel(row.name, Modifier.width(86.dp), fontSize = 11.sp, maxLines = 1)
                            JProgressBar(
                                value = row.progress,
                                modifier = Modifier.weight(1f),
                                stringPainted = true,
                                string = "${row.progress}%",
                            )
                            JLabel(row.status, Modifier.width(64.dp), fontSize = 11.sp)
                            JButton("cancel", {
                                jobs.remove(row.id)?.cancel()
                                update(row.id) { it.copy(status = "Cancelled") }
                                log = "Cancelled task ${row.id}"
                            }, Modifier.width(62.dp), enabled = row.status == "running")
                            JButton("delete", {
                                jobs.remove(row.id)?.cancel()
                                rows = rows.filterNot { it.id == row.id }
                                log = "Deleted row ${row.id}"
                            }, Modifier.width(58.dp))
                        }
                    }
                }
            }
            JButton("add", { add() })
            OutputBox(log)
            HintText("Each progress cell is painted with its percentage; cancel halts the coroutine and delete removes the row.")
        }
    }
}

// ---------------------------------------------------------------------------
// 30. StripeTable
// ---------------------------------------------------------------------------

@Composable
fun StripeTableTip() {
    var rows by remember {
        mutableStateOf(
            listOf(
                listOf("0", "Name 1", "comment..."),
                listOf("1", "Name 2", "Test"),
                listOf("2", "Name d", "ee"),
                listOf("3", "Name c", "Test cc"),
                listOf("4", "Name b", "Test bb"),
                listOf("5", "Name a", "ff"),
                listOf("6", "Name 0", "Test aa"),
            ),
        )
    }
    var selected by remember { mutableStateOf<Int?>(null) }
    var stripes by remember { mutableStateOf(true) }
    var log by remember { mutableStateOf("Alternating rows follow the view row index.") }
    ScrollableExample {
        DemoSection("Striped table") {
            JCheckBox("alternatingRows", stripes, { stripes = it })
            JTable(
                columns = listOf(
                    JTableColumn("No.", width = 50.dp),
                    JTableColumn("Name", width = 110.dp),
                    JTableColumn("Comment"),
                ),
                rows = rows,
                modifier = Modifier.fillMaxWidth().height(180.dp),
                selectedRow = selected,
                onSelectedRowChange = { selected = it },
                alternatingRows = stripes,
                editableCells = true,
                onCellEdit = { row, column, value ->
                    rows = rows.mapIndexed { index, cells ->
                        if (index == row) cells.toMutableList().also { it[column] = value } else cells
                    }
                    log = "edited [$row, $column] = \"$value\""
                },
            )
            DemoRow {
                JButton("add", {
                    val number = rows.size
                    rows = rows + listOf(listOf(number.toString(), "Name $number", "new row"))
                    log = "added row $number"
                })
                JButton("delete", {
                    val index = selected
                    if (index != null) {
                        rows = rows.filterIndexed { i, _ -> i != index }
                        selected = null
                        log = "deleted row $index"
                    } else {
                        log = "select a row to delete"
                    }
                })
            }
            OutputBox(log)
            HintText("Striping is derived from the visible row, so it stays correct after edits and insertions.")
        }
    }
}

// ---------------------------------------------------------------------------
// 31. StripedProgressBar
// ---------------------------------------------------------------------------

@Composable
private fun G20StripedBar(
    progress: Float,
    diagonal: Boolean,
    forward: Boolean,
    striped: Boolean,
    running: Boolean,
    modifier: Modifier = Modifier,
) {
    val look = LocalSwingLookAndFeel.current
    val transition = rememberInfiniteTransition()
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(900, easing = LinearEasing), RepeatMode.Restart),
        label = "phase",
    )
    val live = if (running) 1f else 0f
    Canvas(modifier) {
        val radius = 4.dp.toPx()
        drawRoundRect(look.colors.progressTrack, size = size, cornerRadius = CornerRadius(radius))
        val fraction = if (running) 1f else progress.coerceIn(0f, 1f)
        val stripeWidth = 8.dp.toPx()
        val stripeColor = Color.White.copy(alpha = 0.28f)
        val offset = if (forward) 0f else stripeWidth / 2f
        clipRect(0f, 0f, size.width * fraction, size.height) {
            drawRoundRect(look.colors.progressBar, size = size, cornerRadius = CornerRadius(radius))
            if (striped) {
                var x = -size.height + offset
                if (diagonal) {
                    while (x < size.width + size.height) {
                        drawLine(
                            color = stripeColor,
                            start = Offset(x, size.height),
                            end = Offset(x + size.height, 0f),
                            strokeWidth = 3.dp.toPx(),
                        )
                        x += stripeWidth * 2
                    }
                } else {
                    while (x < size.width + size.height) {
                        drawLine(
                            color = stripeColor,
                            start = Offset(x, 0f),
                            end = Offset(x, size.height),
                            strokeWidth = 3.dp.toPx(),
                        )
                        x += stripeWidth * 2
                    }
                }
            }
            if (live > 0f) {
                // The animation keeps the indeterminate bars moving.
                drawRect(Color.White.copy(alpha = 0.04f * (phase + 1f)))
            }
        }
        drawRoundRect(
            color = look.colors.border,
            size = size,
            cornerRadius = CornerRadius(radius),
            style = Stroke(1.dp.toPx()),
        )
    }
}

@Composable
fun StripedProgressBarTip() {
    var running by remember { mutableStateOf(false) }
    val progress = 0.65f
    ScrollableExample {
        DemoSection("Striped progress bars") {
            JProgressBar(
                value = 0,
                modifier = Modifier.fillMaxWidth(),
                indeterminate = running,
                stringPainted = false,
            )
            G20StripedBar(progress, diagonal = true, forward = true, striped = true, running = running, modifier = Modifier.fillMaxWidth().height(16.dp))
            G20StripedBar(progress, diagonal = true, forward = false, striped = true, running = running, modifier = Modifier.fillMaxWidth().height(16.dp))
            G20StripedBar(progress, diagonal = false, forward = true, striped = true, running = running, modifier = Modifier.fillMaxWidth().height(16.dp))
            G20StripedBar(progress, diagonal = false, forward = false, striped = false, running = running, modifier = Modifier.fillMaxWidth().height(16.dp))
            DemoRow {
                JButton(if (running) "Stop" else "Start", { running = !running })
                JLabel(if (running) "indeterminate animation running" else "determinate 65%", fontSize = 11.sp)
            }
            OutputBox("cycleTime = 1000ms · repaintInterval = 10ms")
            HintText("The four custom bars vary stripe direction and solid painting; Start switches them to indeterminate mode.")
        }
    }
}

// ---------------------------------------------------------------------------
// 32. StrokeBorder
// ---------------------------------------------------------------------------

@Composable
fun StrokeBorderTip() {
    val look = LocalSwingLookAndFeel.current
    var dashText by remember { mutableStateOf("10f, 20f") }
    var capIndex by remember { mutableIntStateOf(0) }
    var joinIndex by remember { mutableIntStateOf(0) }
    var error by remember { mutableStateOf<String?>(null) }
    val caps = listOf("CAP_BUTT", "CAP_ROUND", "CAP_SQUARE")
    val joins = listOf("JOIN_BEVEL", "JOIN_MITER", "JOIN_ROUND")
    val cap = when (capIndex) {
        1 -> StrokeCap.Round
        2 -> StrokeCap.Square
        else -> StrokeCap.Butt
    }
    val join = when (joinIndex) {
        0 -> StrokeJoin.Bevel
        1 -> StrokeJoin.Miter
        else -> StrokeJoin.Round
    }
    val dash = g20DashArray(dashText)
    ScrollableExample {
        DemoSection("Stroke border") {
            LabeledRow("Dash array") {
                JTextField(dashText, {
                    dashText = it
                    error = if (it.split(',').any { token -> token.trim().isNotEmpty() && token.trim().toFloatOrNull() == null }) {
                        "Invalid number in dash array"
                    } else {
                        null
                    }
                }, modifier = Modifier.width(180.dp))
                JButton("Change", {
                    error = if (dashText.split(',').any { token -> token.trim().isNotEmpty() && token.trim().toFloatOrNull() == null }) {
                        "Invalid number in dash array"
                    } else {
                        null
                    }
                })
            }
            LabeledRow("End cap") {
                JComboBox(caps, capIndex, { capIndex = it }, Modifier.width(140.dp))
            }
            LabeledRow("Join") {
                JComboBox(joins, joinIndex, { joinIndex = it }, Modifier.width(140.dp))
            }
            Box(
                Modifier.fillMaxWidth().height(140.dp).background(look.colors.fieldBackground),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(Modifier.fillMaxSize().padding(14.dp)) {
                    val inset = 4.dp.toPx()
                    drawRoundRect(
                        color = Color(0xFFD32F2F),
                        topLeft = Offset(inset, inset),
                        size = Size(size.width - inset * 2, size.height - inset * 2),
                        cornerRadius = CornerRadius(8.dp.toPx()),
                        style = Stroke(
                            width = 5f,
                            cap = cap,
                            join = join,
                            pathEffect = PathEffect.dashPathEffect(dash, 0f),
                        ),
                    )
                }
                JLabel("createStrokeBorder(new BasicStroke(5f, $cap, $join, 5f, $dashText, 0f), RED)")
            }
            OutputBox(error ?: "dash = ${dash.joinToString()} · cap=${caps[capIndex]} · join=${joins[joinIndex]}")
            HintText("The preview uses a dashed 5px stroke; cap and join change how the dashes meet the corners.")
        }
    }
}

// ---------------------------------------------------------------------------
// 33. StrokeMatteBorder
// ---------------------------------------------------------------------------

@Composable
fun StrokeMatteBorderTip() {
    var length by remember { mutableIntStateOf(5) }
    var spacing by remember { mutableIntStateOf(5) }
    var colorIndex by remember { mutableIntStateOf(0) }
    val colors = listOf("BLACK", "RED", "BLUE")
    val color = when (colorIndex) {
        1 -> Color(0xFFD32F2F)
        2 -> Color(0xFF1565C0)
        else -> Color.Black
    }
    ScrollableExample {
        DemoSection("Stroke matte border") {
            DemoRow {
                JLabel("length")
                JSpinner(length, { length = it }, min = 1, max = 20, modifier = Modifier.width(80.dp))
                JLabel("spacing")
                JSpinner(spacing, { spacing = it }, min = 1, max = 20, modifier = Modifier.width(80.dp))
                JComboBox(colors, colorIndex, { colorIndex = it }, Modifier.width(100.dp))
            }
            Box(
                Modifier
                    .fillMaxWidth()
                    .border(2.dp, Color(0xFFD32F2F))
                    .padding(14.dp),
            ) {
                Column(Modifier.fillMaxWidth()) {
                    for (row in 0 until 4) {
                        Row(Modifier.fillMaxWidth()) {
                            for (column in 0 until 3) {
                                Box(
                                    Modifier
                                        .weight(1f)
                                        .height(54.dp)
                                        .drawBehind {
                                            val effect = PathEffect.dashPathEffect(
                                                floatArrayOf(length.dp.toPx(), spacing.dp.toPx()),
                                                0f,
                                            )
                                            val inset = 2.dp.toPx()
                                            drawLine(color, Offset(inset, inset), Offset(size.width - inset, inset), 2f, pathEffect = effect)
                                            drawLine(color, Offset(size.width - inset, inset), Offset(size.width - inset, size.height - inset), 2f, pathEffect = effect)
                                            drawLine(color, Offset(size.width - inset, size.height - inset), Offset(inset, size.height - inset), 2f, pathEffect = effect)
                                            drawLine(color, Offset(inset, size.height - inset), Offset(inset, inset), 2f, pathEffect = effect)
                                        },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    JLabel("$column$row", fontSize = 12.sp)
                                }
                            }
                        }
                    }
                }
            }
            OutputBox("StrokeMatteBorder(0,0,1,1, dashed, $colorIndex)")
            HintText("Every cell paints its own dashed matte border; the outer surround uses a red dashed matte edge.")
        }
    }
}

// ---------------------------------------------------------------------------
// 34. StyleConstants
// ---------------------------------------------------------------------------

@Composable
fun StyleConstantsTip() {
    val look = LocalSwingLookAndFeel.current
    var lines by remember { mutableStateOf(listOf("Ready." to false)) }
    val annotated = remember(lines, look) {
        buildAnnotatedString {
            lines.forEach { (text, isError) ->
                withStyle(
                    SpanStyle(
                        color = if (isError) Color(0xFFC62828) else look.colors.fieldForeground,
                    ),
                ) {
                    append(text)
                    append('\n')
                }
            }
        }
    }
    ScrollableExample {
        DemoSection("StyleConstants") {
            DemoRow {
                JButton("Test", { lines = lines + ("Test test test test" to false) })
                JButton("Error", { lines = lines + ("Error error error error" to true) })
                JButton("Clear", { lines = emptyList() })
            }
            JScrollPane(Modifier.fillMaxWidth().height(190.dp)) {
                JTextPane(
                    annotated,
                    modifier = Modifier.fillMaxWidth().heightIn(min = 170.dp),
                    editable = false,
                )
            }
            OutputBox("styles: default (${look.colors.fieldForeground}) · error (red)\nlines=${lines.size}")
            HintText("Appending with the error style wraps the text in a red foreground span.")
        }
    }
}

// ---------------------------------------------------------------------------
// 35. StyleSheet
// ---------------------------------------------------------------------------

@Composable
fun StyleSheetTip() {
    var fontSize by remember { mutableIntStateOf(12) }
    var highlight by remember { mutableStateOf(true) }
    val sizeTag = (fontSize / 4 + 1).coerceIn(1, 7)
    val highlightLine = if (highlight) "<font color='red'><b>1111111111</b></font>" else "1111111111"
    val html = "<html><body>" +
        "<div><font size='$sizeTag'>0000000</font></div>" +
        "<div>$highlightLine</div>" +
        "<div><font size='$sizeTag'>2222222222</font></div>" +
        "</body></html>"
    ScrollableExample {
        DemoSection("StyleSheet") {
            LabeledRow("body font-size") {
                JSlider(fontSize, { fontSize = it }, min = 8, max = 24, modifier = Modifier.width(200.dp))
                JLabel("${fontSize}pt")
            }
            JCheckBox(".highlight { color:red }", highlight, { highlight = it })
            JEditorPane(
                text = html,
                modifier = Modifier.fillMaxWidth().heightIn(min = 120.dp),
                contentType = JEditorContentType.Html,
            )
            OutputBox("body{font-size:${fontSize}pt;}\n.highlight{color:red;background:green}")
            HintText("The rules update the HTML document: font size changes the body text and highlighting tints the middle line.")
        }
    }
}

// ---------------------------------------------------------------------------
// 36. SudokuTableBorder
// ---------------------------------------------------------------------------

private val g20SudokuInitial = listOf(
    5, 3, 0, 0, 7, 0, 0, 0, 0,
    6, 0, 0, 1, 9, 5, 0, 0, 0,
    0, 9, 8, 0, 0, 0, 0, 6, 0,
    8, 0, 0, 0, 6, 0, 0, 0, 3,
    4, 0, 0, 8, 0, 3, 0, 0, 1,
    7, 0, 0, 0, 2, 0, 0, 0, 6,
    0, 6, 0, 0, 0, 0, 2, 8, 0,
    0, 0, 0, 4, 1, 9, 0, 0, 5,
    0, 0, 0, 0, 8, 0, 0, 7, 9,
)

@Composable
fun SudokuTableBorderTip() {
    val look = LocalSwingLookAndFeel.current
    var cells by remember { mutableStateOf(g20SudokuInitial) }
    var log by remember { mutableStateOf("Click a blank cell and type 1-9.") }
    val fixed = remember { g20SudokuInitial.map { it != 0 } }
    ScrollableExample {
        DemoSection("Sudoku table border") {
            Column(
                Modifier
                    .border(2.dp, Color.Black)
                    .background(Color.Black)
                    .padding(1.dp),
            ) {
                for (row in 0 until 9) {
                    Row {
                        for (column in 0 until 9) {
                            val index = row * 9 + column
                            Box(
                                Modifier
                                    .size(32.dp)
                                    .background(if (fixed[index]) Color(0xFFE0E0E0) else look.colors.fieldBackground)
                                    .drawBehind {
                                        val thickBottom = (row + 1) % 3 == 0
                                        val thickRight = (column + 1) % 3 == 0
                                        val bottomColor = if (thickBottom) Color.Black else Color(0xFF9E9E9E)
                                        val rightColor = if (thickRight) Color.Black else Color(0xFF9E9E9E)
                                        drawLine(bottomColor, Offset(0f, size.height), Offset(size.width, size.height), if (thickBottom) 2.dp.toPx() else 1.dp.toPx())
                                        drawLine(rightColor, Offset(size.width, 0f), Offset(size.width, size.height), if (thickRight) 2.dp.toPx() else 1.dp.toPx())
                                    },
                                contentAlignment = Alignment.Center,
                            ) {
                                if (fixed[index]) {
                                    BasicText(
                                        cells[index].toString(),
                                        style = TextStyle(color = Color.Black, fontSize = 13.sp, fontWeight = FontWeight.Bold),
                                    )
                                } else {
                                    BasicTextField(
                                        value = if (cells[index] == 0) "" else cells[index].toString(),
                                        onValueChange = { text ->
                                            val digit = text.filter { it in '1'..'9' }.takeLast(1).toIntOrNull() ?: 0
                                            cells = cells.toMutableList().also { it[index] = digit }
                                        },
                                        modifier = Modifier.fillMaxSize().padding(6.dp),
                                        textStyle = TextStyle(color = Color(0xFF0D47A1), fontSize = 13.sp, textAlign = TextAlign.Center),
                                        singleLine = true,
                                        cursorBrush = SolidColor(Color(0xFF0D47A1)),
                                    )
                                }
                            }
                        }
                    }
                }
            }
            DemoRow {
                JButton("Check", {
                    log = g20SudokuConflict(cells) ?: "No conflicts · ${cells.count { it != 0 }} cells filled"
                })
                JButton("Reset", {
                    cells = g20SudokuInitial
                    log = "Puzzle reset"
                })
            }
            OutputBox(log)
            HintText("Every third row and column paints a thick block border; only the prefilled cells are read-only.")
        }
    }
}

// ---------------------------------------------------------------------------
// 37. SurrendersFocusOnKeystroke
// ---------------------------------------------------------------------------

@Composable
fun SurrendersFocusOnKeystrokeTip() {
    var surrenders by remember { mutableStateOf(true) }
    var armed by remember { mutableStateOf(false) }
    var rows by remember { mutableStateOf(g20TableRows) }
    var selected by remember { mutableIntStateOf(0) }
    var log by remember { mutableStateOf("Focus the table area and type a character.") }
    val focusRequester = remember { FocusRequester() }
    ScrollableExample {
        DemoSection("Surrenders focus on keystroke") {
            JCheckBox("SurrendersFocusOnKeystroke", surrenders, {
                surrenders = it
                armed = false
                log = if (it) "Typing edits the selected cell immediately." else "Press Start editing before typing."
            })
            JButton("Focus table area", { focusRequester.requestFocus() })
            JButton("Start editing", {
                armed = true
                focusRequester.requestFocus()
                log = "Editing armed for row $selected"
            }, enabled = !surrenders)
            Box(
                Modifier
                    .fillMaxWidth()
                    .focusRequester(focusRequester)
                    .focusable()
                    .onPreviewKeyEvent { event ->
                        if (event.type != KeyEventType.KeyDown) {
                            false
                        } else {
                            val char = g20KeyChar(event.key, event.isShiftPressed)
                            if (char != null && (surrenders || armed)) {
                                rows = rows.mapIndexed { index, cells ->
                                    if (index == selected) cells.toMutableList().also { it[0] = char.toString() } else cells
                                }
                                armed = false
                                log = "keystroke '$char' edited row $selected"
                                true
                            } else {
                                false
                            }
                        }
                    },
            ) {
                JTable(
                    columns = g20TableColumns,
                    rows = rows,
                    modifier = Modifier.fillMaxWidth().height(150.dp),
                    selectedRow = selected,
                    onSelectedRowChange = { selected = it ?: selected },
                    editableCells = false,
                )
            }
            OutputBox(log)
            HintText("With surrender enabled a keystroke starts editing; otherwise the Start editing button must arm the cell first.")
        }
    }
}

// ---------------------------------------------------------------------------
// 38. SurrogatePair
// ---------------------------------------------------------------------------

@Composable
fun SurrogatePairTip() {
    var escaped by remember { mutableStateOf(false) }
    var browsing by remember { mutableStateOf(false) }
    val pairs = listOf(0x26E40, 0x20B9F, 0x2A6A0)
    val literal = pairs.joinToString("  ") { "(${g20CodePoint(it)})" }
    val escapeText = pairs.joinToString("\n") { "${g20SurrogateEscape(it)}  →  ${g20CodePoint(it)}" }
    ScrollableExample {
        DemoSection("Numeric character reference") {
            JLabel(literal, fontSize = 20.sp)
            HintText("The characters above are built from supplementary-plane code points in HTML content.")
        }
        DemoSection("Unicode escapes") {
            JCheckBox("Show escaped form", escaped, { escaped = it })
            JLabel(if (escaped) escapeText else literal, fontSize = if (escaped) 12.sp else 20.sp)
            DemoRow {
                JButton("browse: SurrogatePair.html", { browsing = true })
                JLabel("${pairs.size} surrogate pairs", fontSize = 11.sp)
            }
            OutputBox(escapeText)
            HintText("Surrogate pairs are displayed literally or as their two \\uXXXX halves.")
        }
    }
    JWindow(visible = browsing, onDismissRequest = { browsing = false }, width = 340.dp) {
        Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            JLabel("SurrogatePair.html", fontWeight = FontWeight.Bold)
            OutputBox(
                "<html><body>\n" +
                    pairs.joinToString("\n") { "  <p>&#x${it.toString(16).uppercase()};</p>" } +
                    "\n</body></html>",
            )
            JButton("Close", { browsing = false })
        }
    }
}

// ---------------------------------------------------------------------------
// 39. SwapInternalFramesWithTabs
// ---------------------------------------------------------------------------

@Composable
fun SwapInternalFramesWithTabsTip() {
    var asTabs by remember { mutableStateOf(false) }
    var documents by remember { mutableStateOf(listOf("Document #1", "Document #2")) }
    var counter by remember { mutableIntStateOf(3) }
    var selectedTab by remember { mutableIntStateOf(0) }
    var log by remember { mutableStateOf("Toggle between JDesktopPane and JTabbedPane.") }
    ScrollableExample {
        DemoSection("Swap internal frames with tabs") {
            DemoRow {
                JButton("add", {
                    documents = documents + "Document #$counter"
                    selectedTab = documents.lastIndex
                    counter += 1
                    log = "Added Document #${counter - 1}"
                })
                JToggleButton("JDesktopPane <-> JTabbedPane", asTabs, {
                    asTabs = it
                    log = if (it) "Moved ${documents.size} frames into tabs" else "Moved tabs back into frames"
                })
                JLabel("${documents.size} documents", fontSize = 11.sp)
            }
            if (asTabs) {
                val tabs = documents.map { title ->
                    JTab(title) {
                        Box(Modifier.fillMaxSize().padding(10.dp)) {
                            JLabel("$title content")
                        }
                    }
                }
                JTabbedPane(
                    tabs,
                    selectedTab,
                    { selectedTab = it },
                    Modifier.fillMaxWidth().height(220.dp),
                )
            } else {
                JDesktopPane(Modifier.fillMaxWidth().height(220.dp)) {
                    documents.forEachIndexed { index, title ->
                        key(title) {
                            JInternalFrame(
                                title = title,
                                modifier = Modifier
                                    .zIndex(if (index == selectedTab) 1f else 0f)
                                    .offset(x = (30 + (index % 3) * 54).dp, y = (12 + (index / 3) * 46).dp)
                                    .padding(4.dp),
                                closable = true,
                                onClose = {
                                    documents = documents.filterNot { it == title }
                                    selectedTab = selectionAfterRemoval(selectedTab, index, documents.size)
                                    log = "Closed $title"
                                },
                                selected = index == selectedTab,
                                onSelected = { selectedTab = index },
                            ) {
                                Box(Modifier.fillMaxSize().padding(8.dp)) {
                                    JLabel("$title content")
                                }
                            }
                        }
                    }
                }
            }
            OutputBox(log)
            HintText("The toolbar swaps the same document list between desktop frames and tabs without losing content.")
        }
    }
}

// ---------------------------------------------------------------------------
// 40. SwingWorker
// ---------------------------------------------------------------------------

@Composable
fun SwingWorkerTip() {
    val scope = rememberCoroutineScope()
    var running by remember { mutableStateOf(false) }
    var progress by remember { mutableIntStateOf(0) }
    var text by remember { mutableStateOf("") }
    var job by remember { mutableStateOf<Job?>(null) }
    var phase by remember { mutableIntStateOf(0) }
    LaunchedEffect(running) {
        while (running) {
            delay(250)
            phase = (phase + 1) % 4
        }
    }
    val loadingText = "Loading" + ".".repeat(phase)
    ScrollableExample {
        DemoSection("SwingWorker") {
            DemoRow {
                JLabel(if (running) loadingText else "Idle", Modifier.width(120.dp), fontSize = 12.sp)
                JButton("run", {
                    job?.cancel()
                    progress = 0
                    text = "Length Of Task: 120\n------------------------------\n"
                    running = true
                    job = scope.launch {
                        delay(400)
                        try {
                            for (value in 0..100 step 2) {
                                delay(35)
                                progress = value
                                if (value % 10 == 0) text += "."
                            }
                            text += "\nDone(${progress}%)\n"
                        } finally {
                            running = false
                        }
                    }
                }, enabled = !running)
                JButton("cancel", {
                    job?.cancel()
                    running = false
                    text += "\nCancelled\n"
                }, enabled = running)
            }
            JProgressBar(
                value = progress,
                modifier = Modifier.fillMaxWidth(),
                stringPainted = true,
                string = "$progress%",
            )
            JTextArea(
                text,
                { text = it },
                modifier = Modifier.fillMaxWidth().height(150.dp),
                editable = false,
                rows = 6,
            )
            HintText("The background coroutine publishes progress and dots, while done/cancel restores the buttons.")
        }
    }
}
