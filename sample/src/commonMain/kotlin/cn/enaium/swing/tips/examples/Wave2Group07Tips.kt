package cn.enaium.swing.tips.examples

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.layout.positionInRoot
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cn.enaium.swing.components.JButton
import cn.enaium.swing.components.JCheckBox
import cn.enaium.swing.components.JComboBox
import cn.enaium.swing.components.JFileChooser
import cn.enaium.swing.components.JFileChooserMode
import cn.enaium.swing.components.JFileEntry
import cn.enaium.swing.components.JLabel
import cn.enaium.swing.components.JRadioButton
import cn.enaium.swing.components.JSlider
import cn.enaium.swing.components.JTextField
import cn.enaium.swing.components.MemoryFileChooserFileSystem
import cn.enaium.swing.theme.LocalSwingLookAndFeel
import cn.enaium.swing.tips.gallery.DemoRow
import cn.enaium.swing.tips.gallery.DemoSection
import cn.enaium.swing.tips.gallery.HintText
import cn.enaium.swing.tips.gallery.OutputBox
import cn.enaium.swing.tips.gallery.ScrollableExample
import kotlin.math.roundToInt
import kotlin.math.sqrt
import cn.enaium.swing.components.JInternalFrame
import cn.enaium.swing.components.JWindow

// ---------------------------------------------------------------------------
// Shared helpers
// ---------------------------------------------------------------------------

private val g7Accents = listOf(
    Color(0xFF1E88E5),
    Color(0xFF43A047),
    Color(0xFF8E24AA),
    Color(0xFFFB8C00),
    Color(0xFFD81B60),
)

@Composable
private fun ReorderableTabStrip(
    titles: List<String>,
    selected: Int,
    onSelect: (Int) -> Unit,
    onReorder: (Int, Int) -> Unit,
    modifier: Modifier = Modifier,
    closable: Boolean = false,
    onClose: (Int) -> Unit = {},
    onEmptyDoubleClick: (() -> Unit)? = null,
    onTabBounds: (Int, Rect) -> Unit = { _, _ -> },
) {
    val look = LocalSwingLookAndFeel.current
    Row(
        modifier
            .fillMaxWidth()
            .background(look.colors.tabBackground)
            .border(1.dp, look.colors.tabBorder),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        titles.forEachIndexed { index, title ->
            var dragX by remember(titles, index) { mutableFloatStateOf(0f) }
            Row(
                Modifier
                    .height(26.dp)
                    .offset { IntOffset(dragX.roundToInt(), 0) }
                    .onGloballyPositioned { onTabBounds(index, it.boundsInRoot()) }
                    .background(
                        if (index == selected) look.colors.tabSelectedBackground else look.colors.tabBackground,
                    )
                    .border(1.dp, look.colors.tabBorder)
                    .pointerInput(titles) {
                        detectDragGestures(
                            onDragEnd = {
                                val steps = (dragX / 70.dp.toPx()).roundToInt()
                                if (steps != 0) {
                                    val target = (index + steps).coerceIn(titles.indices)
                                    onReorder(index, target)
                                    onSelect(target)
                                }
                                dragX = 0f
                            },
                            onDragCancel = { dragX = 0f },
                        ) { change, drag ->
                            change.consume()
                            dragX += drag.x
                        }
                    }
                    .clickable { onSelect(index) }
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                JLabel(
                    title,
                    color = if (index == selected) look.colors.tabSelectedForeground else look.colors.foreground,
                )
                if (closable) {
                    Box(
                        Modifier
                            .padding(start = 6.dp)
                            .size(14.dp)
                            .clickable { onClose(index) },
                        contentAlignment = Alignment.Center,
                    ) {
                        BasicText("x", style = TextStyle(color = look.colors.foreground, fontSize = 10.sp))
                    }
                }
            }
        }
        Box(
            Modifier
                .weight(1f)
                .height(26.dp)
                .pointerInput(onEmptyDoubleClick) {
                    detectTapGestures(onDoubleTap = { onEmptyDoubleClick?.invoke() })
                },
        )
    }
}

@Composable
private fun ReorderList(
    items: List<String>,
    onReorder: (Int, Int) -> Unit,
    modifier: Modifier = Modifier,
    selectedIndex: Int = -1,
    onSelect: (Int) -> Unit = {},
    dropLineColor: Color? = null,
    rowHeight: Dp = 26.dp,
    monospace: Boolean = false,
) {
    val look = LocalSwingLookAndFeel.current
    Column(modifier.border(1.dp, look.colors.border)) {
        items.forEachIndexed { index, text ->
            var dragY by remember(items, index) { mutableFloatStateOf(0f) }
            Row(
                Modifier
                    .fillMaxWidth()
                    .height(rowHeight)
                    .offset { IntOffset(0, dragY.roundToInt()) }
                    .background(
                        if (index == selectedIndex) look.colors.selectionBackground else look.colors.fieldBackground,
                    )
                    .pointerInput(items, index) {
                        detectDragGestures(
                            onDragEnd = {
                                val steps = (dragY / rowHeight.toPx()).roundToInt()
                                if (steps != 0) {
                                    val target = (index + steps).coerceIn(items.indices)
                                    onReorder(index, target)
                                    onSelect(target)
                                }
                                dragY = 0f
                            },
                            onDragCancel = { dragY = 0f },
                        ) { change, drag ->
                            change.consume()
                            dragY += drag.y
                        }
                    }
                    .clickable { onSelect(index) }
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                JLabel(
                    text,
                    color = if (index == selectedIndex) look.colors.selectionForeground else look.colors.fieldForeground,
                    fontSize = if (monospace) 11.sp else look.metrics.fontSize,
                    fontWeight = if (monospace) FontWeight.Normal else null,
                )
            }
            if (dropLineColor != null && index == selectedIndex) {
                Box(Modifier.fillMaxWidth().height(2.dp).background(dropLineColor))
            }
        }
    }
}

@Composable
private fun MiniFrame(
    title: String,
    x: Float,
    y: Float,
    onMove: (Float, Float) -> Unit,
    modifier: Modifier = Modifier,
    active: Boolean = true,
    translucent: Boolean = false,
    width: Dp = 190.dp,
    onDragStateChange: (Boolean) -> Unit = {},
    content: @Composable ColumnScope.() -> Unit = {},
) {
    val look = LocalSwingLookAndFeel.current
    Column(
        modifier
            .width(width)
            .offset { IntOffset(x.roundToInt(), y.roundToInt()) }
            .alpha(if (translucent) 0.3f else 1f)
            .border(1.dp, look.colors.windowBorder)
            .background(look.colors.panelBackground),
    ) {
        Box(
            Modifier
                .fillMaxWidth()
                .height(24.dp)
                .background(
                    if (active) look.colors.titleBarBackground else look.colors.titleBarInactiveBackground,
                )
                .pointerInput(Unit) {
                    detectDragGestures(
                        onDragStart = { onDragStateChange(true) },
                        onDragEnd = { onDragStateChange(false) },
                        onDragCancel = { onDragStateChange(false) },
                    ) { change, drag ->
                        change.consume()
                        onMove(drag.x, drag.y)
                    }
                },
        ) {
            JLabel(
                title,
                Modifier.align(Alignment.CenterStart).padding(start = 6.dp),
                color = if (active) look.colors.titleBarForeground else look.colors.titleBarInactiveForeground,
                fontSize = 11.sp,
            )
        }
        Column(Modifier.padding(6.dp), content = content)
    }
}

private fun moveItem(list: List<String>, from: Int, to: Int): List<String> {
    if (from == to || from !in list.indices || to !in list.indices) return list
    val result = list.toMutableList()
    val item = result.removeAt(from)
    result.add(to, item)
    return result
}

private fun moveRow(list: List<List<String>>, from: Int, to: Int): List<List<String>> {
    if (from == to || from !in list.indices || to !in list.indices) return list
    val result = list.toMutableList()
    val item = result.removeAt(from)
    result.add(to, item)
    return result
}

private val g7DigitPatterns = listOf(
    listOf("111", "101", "101", "101", "111"),
    listOf("001", "001", "001", "001", "001"),
    listOf("111", "001", "111", "100", "111"),
    listOf("111", "001", "111", "001", "111"),
    listOf("101", "101", "111", "001", "001"),
    listOf("111", "100", "111", "001", "111"),
    listOf("111", "100", "111", "101", "111"),
    listOf("111", "001", "001", "001", "001"),
    listOf("111", "101", "111", "101", "111"),
    listOf("111", "101", "111", "001", "111"),
)

private val g7SampleText = listOf(
    "Trail: Creating a GUI with JFC/Swing",
    "Lesson: Learning Swing by Example",
    "This lesson explains the concepts you need to",
    " use Swing components in building a user interface.",
    " First we examine the simplest Swing application you can write.",
    " Then we present several progressively complicated examples.",
    " The handling of events is also discussed, as are layout",
    " management and accessibility.",
).joinToString("\n")

// ---------------------------------------------------------------------------
// 1. DnDTabbedPane
// ---------------------------------------------------------------------------

@Composable
fun DnDTabbedPaneTip() {
    val look = LocalSwingLookAndFeel.current
    var tabs by remember { mutableStateOf(listOf("Title aa", "Title bb", "Title cc", "Title dd")) }
    var selected by remember { mutableIntStateOf(0) }
    var ghost by remember { mutableStateOf(true) }
    var debugPaint by remember { mutableStateOf(true) }
    ScrollableExample {
        DemoSection("Drag a tab horizontally to reorder it") {
            DemoRow {
                JCheckBox("Tab ghost", ghost, { ghost = it })
                JCheckBox("Debug paint", debugPaint, { debugPaint = it })
                JLabel("selected: ${tabs.getOrNull(selected).orEmpty()}")
            }
            ReorderableTabStrip(
                titles = tabs,
                selected = selected,
                onSelect = { selected = it },
                onReorder = { from, to -> tabs = moveItem(tabs, from, to) },
                modifier = Modifier.alpha(if (ghost) 1f else 0.86f),
            )
            if (debugPaint) {
                Box(Modifier.fillMaxWidth().height(2.dp).background(look.colors.accent))
            }
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(110.dp)
                    .background(look.colors.fieldBackground)
                    .border(1.dp, look.colors.fieldBorder),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    JLabel(tabs.getOrNull(selected).orEmpty(), fontSize = 15.sp)
                    JLabel("tab ${selected + 1} of ${tabs.size}", color = look.colors.disabledForeground)
                }
            }
        }
        HintText("The tab strip supports horizontal drag reordering, a selected tab, and optional debug painting.")
    }
}

// ---------------------------------------------------------------------------
// 2. DnDTable
// ---------------------------------------------------------------------------

@Composable
fun DnDTableTip() {
    val look = LocalSwingLookAndFeel.current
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
    var selected by remember { mutableIntStateOf(0) }
    val display = rows.map { it[0].padEnd(8) + it[1].padStart(4) + "   " + it[2] }
    ScrollableExample {
        DemoSection("Drag a row to move it inside the table") {
            Row(
                Modifier
                    .fillMaxWidth()
                    .height(24.dp)
                    .background(look.colors.tableHeaderBackground),
            ) {
                listOf("String", "Integer", "Boolean").forEach { title ->
                    Box(Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.Center) {
                        JLabel(title, color = look.colors.tableHeaderForeground, fontWeight = FontWeight.Bold)
                    }
                }
            }
            ReorderList(
                items = display,
                onReorder = { from, to -> rows = moveRow(rows, from, to) },
                selectedIndex = selected,
                onSelect = { selected = it },
                monospace = true,
            )
        }
        OutputBox("Selected row: ${rows.getOrNull(selected)?.joinToString(" | ").orEmpty()}")
        HintText("Drag rows to reorder them; the Boolean and Integer cells keep their model values.")
    }
}

// ---------------------------------------------------------------------------
// 3. DnDTree
// ---------------------------------------------------------------------------

@Composable
fun DnDTreeTip() {
    var nodes by remember {
        mutableStateOf(
            listOf(
                "Root",
                "  Set 001",
                "    111111111",
                "    22222222222",
                "  Set 002",
                "    33333",
                "  Set 003",
            ),
        )
    }
    var selected by remember { mutableIntStateOf(0) }
    ScrollableExample {
        DemoSection("Drag a node to reorder the tree") {
            ReorderList(
                items = nodes,
                onReorder = { from, to -> nodes = moveItem(nodes, from, to) },
                selectedIndex = selected,
                onSelect = { selected = it },
                rowHeight = 24.dp,
            )
        }
        OutputBox("Dropped node: ${nodes.getOrNull(selected)?.trim().orEmpty()}")
        HintText("This tree keeps the visible node order in a flat list, so dragging moves an entry and its label.")
    }
}

// ---------------------------------------------------------------------------
// 4. DockAndUndockTabs
// ---------------------------------------------------------------------------

@Composable
fun DockAndUndockTabsTip() {
    var mainTabs by remember { mutableStateOf(listOf("JTree 00", "JLabel 01", "JTable 02", "JTextArea 03")) }
    var dockTabs by remember { mutableStateOf(listOf("Title aa", "Title bb")) }
    var mainSelected by remember { mutableIntStateOf(0) }
    var dockSelected by remember { mutableIntStateOf(0) }
    var log by remember { mutableStateOf("Tabs are docked in two panes.") }
    ScrollableExample {
        DemoSection("Dock and undock tabs between panes") {
            DemoRow {
                JButton("Dock selected >", {
                    val title = mainTabs.getOrNull(mainSelected) ?: return@JButton
                    mainTabs = mainTabs.filterIndexed { index, _ -> index != mainSelected }
                    dockTabs = dockTabs + title
                    mainSelected = mainSelected.coerceAtMost(mainTabs.lastIndex.coerceAtLeast(0))
                    dockSelected = dockTabs.lastIndex
                    log = "Docked $title"
                }, enabled = mainTabs.isNotEmpty())
                JButton("< Undock selected", {
                    val title = dockTabs.getOrNull(dockSelected) ?: return@JButton
                    dockTabs = dockTabs.filterIndexed { index, _ -> index != dockSelected }
                    mainTabs = mainTabs + title
                    dockSelected = dockSelected.coerceAtMost(dockTabs.lastIndex.coerceAtLeast(0))
                    mainSelected = mainTabs.lastIndex
                    log = "Undocked $title"
                }, enabled = dockTabs.isNotEmpty())
            }
            JLabel("main pane")
            ReorderableTabStrip(
                titles = mainTabs,
                selected = mainSelected,
                onSelect = { mainSelected = it },
                onReorder = { from, to -> mainTabs = moveItem(mainTabs, from, to) },
            )
            Box(
                Modifier.fillMaxWidth().height(52.dp).background(LocalSwingLookAndFeel.current.colors.fieldBackground)
                    .border(1.dp, LocalSwingLookAndFeel.current.colors.fieldBorder),
                contentAlignment = Alignment.Center,
            ) {
                JLabel((mainTabs.getOrNull(mainSelected) ?: "(empty)") + " content")
            }
            JLabel("docked pane")
            ReorderableTabStrip(
                titles = dockTabs,
                selected = dockSelected,
                onSelect = { dockSelected = it },
                onReorder = { from, to -> dockTabs = moveItem(dockTabs, from, to) },
            )
            Box(
                Modifier.fillMaxWidth().height(42.dp).background(LocalSwingLookAndFeel.current.colors.fieldBackground)
                    .border(1.dp, LocalSwingLookAndFeel.current.colors.fieldBorder),
                contentAlignment = Alignment.Center,
            ) {
                JLabel((dockTabs.getOrNull(dockSelected) ?: "(empty)") + " content")
            }
        }
        OutputBox(log)
        HintText("Tabs can be moved between the two strips, and each strip can still reorder itself by dragging.")
    }
}

// ---------------------------------------------------------------------------
// 5. DockingConstraint
// ---------------------------------------------------------------------------

@Composable
fun DockingConstraintTip() {
    val look = LocalSwingLookAndFeel.current
    var dock by remember { mutableStateOf("North") }
    var comboIndex by remember { mutableIntStateOf(0) }
    var message by remember { mutableStateOf("Dockable: North and South. East/West are rejected.") }
    val tools = listOf("1111111", "22222", "3333333333333333")
    val bar: @Composable () -> Unit = {
        Row(
            Modifier
                .fillMaxWidth()
                .background(look.colors.controlBackground)
                .border(1.dp, look.colors.border)
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            JLabel("label")
            JButton("button", { message = "Toolbar button clicked" })
            JComboBox(tools, comboIndex, { comboIndex = it })
            Spacer(Modifier.weight(1f))
            JLabel("combo: ${tools[comboIndex]} / orientation: horizontal",
                color = look.colors.disabledForeground)
        }
    }
    ScrollableExample {
        DemoSection("A toolbar that only accepts horizontal docking") {
            DemoRow {
                listOf("North", "South", "East", "West").forEach { side ->
                    JButton("Dock $side", {
                        if (side == "North" || side == "South") {
                            dock = side
                            message = "Toolbar docked to $side"
                        } else {
                            message = "Cannot dock to $side: the toolbar keeps its horizontal orientation"
                        }
                    })
                }
            }
            Column(
                Modifier
                    .fillMaxWidth()
                    .border(1.dp, look.colors.border)
                    .background(look.colors.panelBackground),
            ) {
                if (dock == "North") bar()
                Box(
                    Modifier.fillMaxWidth().height(90.dp).background(look.colors.fieldBackground),
                    contentAlignment = Alignment.Center,
                ) {
                    JLabel("content area") 
                }
                if (dock == "South") bar()
            }
        }
        OutputBox(message)
        HintText("East/West docking is refused, mirroring BasicToolBarUI#canDock overriding in the original example.")
    }
}

// ---------------------------------------------------------------------------
// 6. DockingFrames
// ---------------------------------------------------------------------------

@Composable
fun DockingFramesTip() {
    var frame1X by remember { mutableFloatStateOf(12f) }
    var frame1Y by remember { mutableFloatStateOf(18f) }
    var frame2X by remember { mutableFloatStateOf(230f) }
    var frame2Y by remember { mutableFloatStateOf(18f) }
    var docked by remember { mutableStateOf(false) }
    ScrollableExample {
        DemoSection("Drag the primary frame; the child can stay docked") {
            DemoRow {
                JButton(if (docked) "Undock" else "Dock below", {
                    docked = !docked
                    if (docked) {
                        frame2X = frame1X
                        frame2Y = frame1Y + 126f
                    }
                })
                JLabel(if (docked) "child follows the primary frame" else "free positioning")
            }
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(250.dp)
                    .background(LocalSwingLookAndFeel.current.colors.desktopBackground)
                    .border(1.dp, LocalSwingLookAndFeel.current.colors.border),
            ) {
                MiniFrame(
                    title = "frame1",
                    x = frame1X,
                    y = frame1Y,
                    onMove = { dx, dy ->
                        frame1X += dx
                        frame1Y += dy
                        if (docked) {
                            frame2X = frame1X
                            frame2Y = frame1Y + 126f
                        }
                    },
                ) {
                    JLabel("main window")
                    JLabel("size 320 x 100")
                }
                MiniFrame(
                    title = "sub frame",
                    x = frame2X,
                    y = frame2Y,
                    active = false,
                    onMove = { dx, dy ->
                        frame2X += dx
                        frame2Y += dy
                        if (docked) docked = false
                    },
                ) {
                    JLabel("docked companion")
                }
            }
        }
        HintText("Dragging the sub frame undocks it. Re-dock from the button to make both frames move together.")
    }
}

// ---------------------------------------------------------------------------
// 7. DotMatrixLedDigitalClock
// ---------------------------------------------------------------------------

@Composable
fun DotMatrixLedDigitalClockTip() {
    val look = LocalSwingLookAndFeel.current
    val now = rememberLocalTime()
    val time = listOf(now.hour, now.minute, now.second).joinToString(":") { it.toString().padStart(2, '0') }
    ScrollableExample {
        DemoSection("Dot-matrix clock (updates every second)") {
            Canvas(
                Modifier
                    .fillMaxWidth()
                    .height(96.dp)
                    .background(Color.Black)
                    .border(1.dp, LocalSwingLookAndFeel.current.colors.border),
            ) {
                val dot = size.height / 13f
                val gap = dot * 1.35f
                var x = size.width / 2f - (6 * 3 + 2 + 7) * gap * 0.5f + gap
                val top = size.height / 2f - 2.5f * gap
                time.forEach { ch ->
                    if (ch == ':') {
                        drawCircle(Color(0xFF39FF14), dot * 0.55f, Offset(x, top + gap * 1.2f))
                        drawCircle(Color(0xFF39FF14), dot * 0.55f, Offset(x, top + gap * 3.2f))
                        x += gap * 1.6f
                    } else {
                        val pattern = g7DigitPatterns[ch - '0']
                        pattern.forEachIndexed { row, line ->
                            line.forEachIndexed { col, bit ->
                                val on = bit == '1'
                                drawCircle(
                                    color = if (on) Color(0xFF39FF14) else Color(0xFF102A10),
                                    radius = dot * 0.5f,
                                    center = Offset(x + col * gap, top + row * gap),
                                )
                            }
                        }
                        x += 3 * gap + gap * 0.8f
                    }
                }
            }
            DemoRow {
                BasicText(
                    "HH:MM:SS",
                    style = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 11.sp, color = look.colors.foreground),
                )
                BasicText(
                    time,
                    style = TextStyle(fontFamily = FontFamily.Monospace, fontSize = 18.sp, color = Color(0xFF39FF14)),
                )
            }
        }
        HintText("The canvas lights a 3 x 5 dot pattern for each digit and a pair of dots for each colon.")
    }
}

// ---------------------------------------------------------------------------
// 8. DotNavigationSlideshow
// ---------------------------------------------------------------------------

@Composable
fun DotNavigationSlideshowTip() {
    val slides = listOf("Mountains", "Coastline", "Desert", "Forest", "City")
    val colors = listOf(
        Color(0xFF1565C0),
        Color(0xFF00838F),
        Color(0xFFEF6C00),
        Color(0xFF2E7D32),
        Color(0xFF6A1B9A),
    )
    var index by remember { mutableIntStateOf(0) }
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("Navigate with arrows or the dots") {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(150.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .border(1.dp, look.colors.border),
            ) {
                slides.forEachIndexed { slideIndex, title ->
                    val visible by animateFloatAsState(
                        if (slideIndex == index) 1f else 0f,
                        tween(320),
                        label = "slide-$slideIndex",
                    )
                    if (visible > 0.01f) {
                        Box(
                            Modifier
                                .fillMaxSize()
                                .alpha(visible)
                                .background(colors[slideIndex]),
                            contentAlignment = Alignment.Center,
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                JLabel(title, color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold)
                                JLabel("slide ${slideIndex + 1} / ${slides.size}", color = Color.White.copy(alpha = 0.75f))
                            }
                        }
                    }
                }
                JButton("<", { index = (index - 1 + slides.size) % slides.size },
                    Modifier.align(Alignment.CenterStart).padding(4.dp), minWidth = 30.dp)
                JButton(">", { index = (index + 1) % slides.size },
                    Modifier.align(Alignment.CenterEnd).padding(4.dp), minWidth = 30.dp)
            }
            DemoRow(horizontalArrangement = Arrangement.Center) {
                slides.indices.forEach { dot ->
                    Box(
                        Modifier
                            .size(if (dot == index) 14.dp else 10.dp)
                            .clip(CircleShape)
                            .background(if (dot == index) look.colors.accent else look.colors.controlShadow)
                            .clickable { index = dot },
                    )
                }
            }
        }
        OutputBox("Showing ${slides[index]} (${index + 1}/${slides.size})")
        HintText("The selected slide fades in while the dot row tracks and controls the current index.")
    }
}

// ---------------------------------------------------------------------------
// 9. DoubleClick
// ---------------------------------------------------------------------------

@Composable
fun DoubleClickTip() {
    val look = LocalSwingLookAndFeel.current
    val rows = listOf(
        listOf("aaa", "1", "eee"),
        listOf("bbb", "2", "FFF"),
        listOf("CCC", "0", "GGG"),
        listOf("DDD", "3", "hhh"),
    )
    var selected by remember { mutableIntStateOf(-1) }
    var message by remember { mutableStateOf("Double-click a row to open it.") }
    ScrollableExample {
        DemoSection("Double-click detection on table rows") {
            Column(Modifier.border(1.dp, look.colors.border)) {
                Row(Modifier.fillMaxWidth().height(24.dp).background(look.colors.tableHeaderBackground)) {
                    listOf("String", "Integer", "String").forEach { title ->
                        Box(Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.Center) {
                            JLabel(title, color = look.colors.tableHeaderForeground, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                rows.forEachIndexed { index, row ->
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .height(26.dp)
                            .background(if (selected == index) look.colors.selectionBackground else look.colors.fieldBackground)
                            .pointerInput(index) {
                                detectTapGestures(
                                    onTap = { selected = index },
                                    onDoubleTap = {
                                        selected = index
                                        message = "${row[0]} (${row[1]}) opened by double-click"
                                    },
                                )
                            }
                            .padding(horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        row.forEach { value ->
                            Box(Modifier.weight(1f)) {
                                JLabel(
                                    value,
                                    color = if (selected == index) look.colors.selectionForeground else look.colors.fieldForeground,
                                )
                            }
                        }
                    }
                }
            }
        }
        OutputBox(message)
        HintText("A single click selects the row; a second click within the double-click interval opens its summary.")
    }
}

// ---------------------------------------------------------------------------
// 10. DoubleClickInTabAreaToCreateNewTab
// ---------------------------------------------------------------------------

@Composable
fun DoubleClickInTabAreaToCreateNewTabTip() {
    val look = LocalSwingLookAndFeel.current
    var tabs by remember { mutableStateOf(listOf("Title")) }
    var selected by remember { mutableIntStateOf(0) }
    var counter by remember { mutableIntStateOf(1) }
    ScrollableExample {
        DemoSection("Double-click the empty tab strip area to add a tab") {
            ReorderableTabStrip(
                titles = tabs,
                selected = selected,
                onSelect = { selected = it },
                onReorder = { from, to -> tabs = moveItem(tabs, from, to) },
                closable = true,
                onClose = { index ->
                    tabs = tabs.filterIndexed { i, _ -> i != index }
                    selected = if (index < selected) selected - 1 else selected.coerceAtMost(tabs.lastIndex)
                },
                onEmptyDoubleClick = {
                    tabs = tabs + "Untitled-${counter++}"
                    selected = tabs.lastIndex
                },
            )
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .background(look.colors.fieldBackground)
                    .border(1.dp, look.colors.fieldBorder),
                contentAlignment = Alignment.Center,
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    JLabel(tabs.getOrNull(selected).orEmpty(), fontSize = 15.sp)
                    JLabel("Double-click the strip after the last tab to create a new one.")
                }
            }
        }
        OutputBox("${tabs.size} tab(s); selected: ${tabs.getOrNull(selected).orEmpty()}")
        HintText("Closing a tab uses the small x; double-clicking empty strip space is the shortcut from the original example.")
    }
}

// ---------------------------------------------------------------------------
// 11. DragDropEndNewFrame
// ---------------------------------------------------------------------------

@Composable
fun DragDropEndNewFrameTip() {
    val look = LocalSwingLookAndFeel.current
    var tabs by remember { mutableStateOf(listOf("JTree 00", "JLabel 01", "JTable 02", "JTextArea 03")) }
    var floating by remember { mutableStateOf(listOf<String>()) }
    var selected by remember { mutableIntStateOf(0) }
    var dragY by remember { mutableFloatStateOf(0f) }
    var dragTitle by remember { mutableStateOf<String?>(null) }
    val positions = remember { mutableStateMapOf<String, Pair<Float, Float>>() }
    ScrollableExample {
        DemoSection("Drag a tab out of the strip to detach it into a frame") {
            Row(
                Modifier
                    .fillMaxWidth()
                    .background(look.colors.tabBackground)
                    .border(1.dp, look.colors.tabBorder),
            ) {
                tabs.forEachIndexed { index, title ->
                    Box(
                        Modifier
                            .height(28.dp)
                            .offset { IntOffset(0, if (dragTitle == title) dragY.roundToInt() else 0) }
                            .background(if (index == selected) look.colors.tabSelectedBackground else look.colors.tabBackground)
                            .border(1.dp, look.colors.tabBorder)
                            .pointerInput(tabs) {
                                detectDragGestures(
                                    onDragStart = { dragTitle = title },
                                    onDragEnd = {
                                        if (dragY > 46f) {
                                            tabs = tabs.filter { it != title }
                                            floating = floating + title
                                            positions[title] = 12f + positions.size * 26f to 120f
                                            selected = if (index < selected) selected - 1 else selected.coerceAtMost(tabs.lastIndex)
                                        }
                                        dragY = 0f
                                        dragTitle = null
                                    },
                                    onDragCancel = {
                                        dragY = 0f
                                        dragTitle = null
                                    },
                                ) { change, drag ->
                                    change.consume()
                                    dragY += drag.y
                                }
                            }
                            .clickable { selected = index }
                            .padding(horizontal = 8.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        JLabel(title)
                    }
                }
                Spacer(Modifier.weight(1f))
            }
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(190.dp)
                    .background(look.colors.desktopBackground)
                    .border(1.dp, look.colors.border),
            ) {
                if (tabs.isEmpty()) {
                    JLabel("All tabs were detached", Modifier.align(Alignment.Center), color = look.colors.disabledForeground)
                }
                floating.forEach { title ->
                    val position = positions[title] ?: (12f to 20f)
                    MiniFrame(
                        title = title,
                        x = position.first,
                        y = position.second,
                        onMove = { dx, dy ->
                            val current = positions[title] ?: (12f to 20f)
                            positions[title] = (current.first + dx) to (current.second + dy)
                        },
                    ) {
                        JLabel("$title content")
                    }
                }
            }
        }
        OutputBox("Detached frames: ${if (floating.isEmpty()) "(none)" else floating.joinToString()}")
        HintText("Dragging a tab more than 46 px downward removes it from the strip and opens a floating frame.")
    }
}

// ---------------------------------------------------------------------------
// 12. DragEnabledTextComponent
// ---------------------------------------------------------------------------

@Composable
fun DragEnabledTextComponentTip() {
    val look = LocalSwingLookAndFeel.current
    var normal by remember { mutableStateOf("Initially has a transfer handler") }
    var noTransfer by remember { mutableStateOf("setTransferHandler(null)") }
    var dragX by remember { mutableFloatStateOf(0f) }
    var dragY by remember { mutableFloatStateOf(0f) }
    var lastLocal by remember { mutableStateOf(Offset.Zero) }
    var labelOrigin by remember { mutableStateOf(Offset.Zero) }
    var dropBounds by remember { mutableStateOf(Rect.Zero) }
    var dropText by remember { mutableStateOf("Drop a text label here") }
    ScrollableExample {
        DemoSection("Only properly configured components export text") {
            DemoRow {
                JLabel("editable", Modifier.width(90.dp))
                JTextField(normal, { normal = it }, Modifier.weight(1f))
            }
            DemoRow {
                JLabel("read-only", Modifier.width(90.dp))
                JTextField("setEditable(false)", {}, Modifier.weight(1f), editable = false)
            }
            DemoRow {
                JLabel("disabled", Modifier.width(90.dp))
                JTextField("setEnabled(false)", {}, Modifier.weight(1f), enabled = false)
            }
            DemoRow {
                JLabel("no transfer", Modifier.width(90.dp))
                JTextField(noTransfer, { noTransfer = it }, Modifier.weight(1f))
            }
        }
        DemoSection("Drag this label to the drop target") {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    Modifier
                        .width(210.dp)
                        .height(28.dp)
                        .offset { IntOffset(dragX.roundToInt(), dragY.roundToInt()) }
                        .onGloballyPositioned { labelOrigin = it.positionInRoot() }
                        .background(look.colors.controlBackground)
                        .border(1.dp, look.colors.border)
                        .pointerInput(Unit) {
                            detectDragGestures(
                                onDragEnd = {
                                    if (dropBounds.contains(labelOrigin + lastLocal)) {
                                        dropText = "Imported: $normal"
                                    }
                                    dragX = 0f
                                    dragY = 0f
                                    lastLocal = Offset.Zero
                                },
                                onDragCancel = {
                                    dragX = 0f
                                    dragY = 0f
                                },
                            ) { change, drag ->
                                change.consume()
                                dragX += drag.x
                                dragY += drag.y
                                lastLocal = change.position
                            }
                        }
                        .padding(horizontal = 8.dp),
                    contentAlignment = Alignment.CenterStart,
                ) {
                    JLabel("drag-enabled text")
                }
                Spacer(Modifier.width(30.dp))
                Box(
                    Modifier
                        .weight(1f)
                        .height(60.dp)
                        .onGloballyPositioned { dropBounds = it.boundsInRoot() }
                        .background(look.colors.fieldBackground)
                        .border(1.dp, look.colors.fieldBorder)
                        .padding(6.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    JLabel(dropText, color = look.colors.fieldForeground)
                }
            }
        }
        HintText("Disabled and read-only fields do not export data, while the editable field can be dragged into the target.")
    }
}

// ---------------------------------------------------------------------------
// 13. DragHereIcon
// ---------------------------------------------------------------------------

@Composable
fun DragHereIconTip() {
    val look = LocalSwingLookAndFeel.current
    val files = listOf("wi0009.png", "wi0054.png", "wi0062.png")
    var dropped by remember { mutableStateOf(listOf<String>()) }
    var zoneBounds by remember { mutableStateOf(Rect.Zero) }
    var dragX by remember { mutableFloatStateOf(0f) }
    var dragY by remember { mutableFloatStateOf(0f) }
    var lastLocal by remember { mutableStateOf(Offset.Zero) }
    var chipOrigin by remember { mutableStateOf(Offset.Zero) }
    ScrollableExample {
        DemoSection("Drag a file chip into the dashed drop area") {
            DemoRow {
                files.forEach { file ->
                    var origin by remember { mutableStateOf(Offset.Zero) }
                    Box(
                        Modifier
                            .offset { IntOffset(dragX.roundToInt(), dragY.roundToInt()) }
                            .onGloballyPositioned {
                                origin = it.positionInRoot()
                                chipOrigin = origin
                            }
                            .background(look.colors.controlBackground)
                            .border(1.dp, look.colors.border)
                            .pointerInput(file) {
                                detectDragGestures(
                                    onDragEnd = {
                                        if (zoneBounds.contains(origin + lastLocal)) {
                                            dropped = (dropped + file).distinct()
                                        }
                                        dragX = 0f
                                        dragY = 0f
                                        lastLocal = Offset.Zero
                                    },
                                    onDragCancel = {
                                        dragX = 0f
                                        dragY = 0f
                                    },
                                ) { change, drag ->
                                    change.consume()
                                    dragX += drag.x
                                    dragY += drag.y
                                    lastLocal = change.position
                                }
                            }
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                    ) {
                        JLabel(file)
                    }
                }
            }
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .onGloballyPositioned { zoneBounds = it.boundsInRoot() },
                contentAlignment = Alignment.Center,
            ) {
                Canvas(Modifier.fillMaxSize()) {
                    drawRoundRect(
                        color = Color(0xFF808080),
                        topLeft = Offset(4.dp.toPx(), 4.dp.toPx()),
                        size = androidx.compose.ui.geometry.Size(
                            size.width - 8.dp.toPx(),
                            size.height - 8.dp.toPx(),
                        ),
                        cornerRadius = androidx.compose.ui.geometry.CornerRadius(10.dp.toPx()),
                        style = androidx.compose.ui.graphics.drawscope.Stroke(
                            width = 2.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(8f, 6f)),
                        ),
                    )
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    BasicText(
                        "Drag Files Here",
                        style = TextStyle(
                            color = look.colors.disabledForeground,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                        ),
                    )
                    JLabel(if (dropped.isEmpty()) "no files yet" else dropped.joinToString(", "))
                }
            }
        }
        OutputBox("Dropped files: ${if (dropped.isEmpty()) "(none)" else dropped.joinToString()}")
        HintText("The dashed icon marks a file drop target; releasing a chip inside the rectangle adds it to the list.")
    }
}

// ---------------------------------------------------------------------------
// 14. DragInternalFrameTranslucency
// ---------------------------------------------------------------------------

@Composable
fun DragInternalFrameTranslucencyTip() {
    val look = LocalSwingLookAndFeel.current
    var x1 by remember { mutableFloatStateOf(16f) }
    var y1 by remember { mutableFloatStateOf(20f) }
    var x2 by remember { mutableFloatStateOf(90f) }
    var y2 by remember { mutableFloatStateOf(64f) }
    var dragging1 by remember { mutableStateOf(false) }
    var dragging2 by remember { mutableStateOf(false) }
    ScrollableExample {
        DemoSection("The frame being dragged becomes translucent") {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(230.dp)
                    .background(look.colors.desktopBackground)
                    .border(1.dp, look.colors.border),
            ) {
                MiniFrame(
                    title = "Frame1",
                    x = x1,
                    y = y1,
                    translucent = dragging1,
                    onDragStateChange = { dragging1 = it },
                    onMove = { dx, dy ->
                        x1 += dx
                        y1 += dy
                    },
                ) {
                    JLabel("drag me")
                    JLabel("alpha = 0.3 while dragging", fontSize = 10.sp)
                }
                MiniFrame(
                    title = "Frame2",
                    x = x2,
                    y = y2,
                    active = false,
                    translucent = dragging2,
                    onDragStateChange = { dragging2 = it },
                    onMove = { dx, dy ->
                        x2 += dx
                        y2 += dy
                    },
                ) {
                    JLabel("second frame")
                }
            }
        }
        OutputBox(
            when {
                dragging1 -> "Dragging Frame1: translucent"
                dragging2 -> "Dragging Frame2: translucent"
                else -> "Release a title bar to restore full opacity"
            },
        )
        HintText("The original example applies an AlphaComposite while a JInternalFrame is being dragged.")
    }
}

// ---------------------------------------------------------------------------
// 15. DragLimitedSlider
// ---------------------------------------------------------------------------

@Composable
fun DragLimitedSliderTip() {
    var free by remember { mutableIntStateOf(40) }
    var limited by remember { mutableIntStateOf(40) }
    val labels = (0..100 step 10).associateWith { it.toString() }
    ScrollableExample {
        DemoSection("Free slider") {
            JSlider(
                value = free,
                onValueChange = { free = it },
                paintTicks = true,
                paintLabels = true,
                majorTickSpacing = 10,
                labelTable = labels,
            )
        }
        DemoSection("Drag-limited slider (40 - 80)") {
            JSlider(
                value = limited,
                onValueChange = { limited = it.coerceIn(40, 80) },
                paintTicks = true,
                paintLabels = true,
                majorTickSpacing = 10,
                labelTable = labels,
            )
        }
        OutputBox("free = $free, limited = $limited (${if (limited in 40..80) "inside" else "outside"} 40..80)")
        HintText("The second slider clamps every value change, including keyboard and scroll-wheel changes, to 40..80.")
    }
}

// ---------------------------------------------------------------------------
// 16. DragRowsAnotherTable
// ---------------------------------------------------------------------------

@Composable
private fun DragTablePane(
    rows: List<List<String>>,
    selected: Int,
    onSelect: (Int) -> Unit,
    onMoveRow: (Int, Offset) -> Unit,
    onBounds: (Rect) -> Unit,
    modifier: Modifier = Modifier,
) {
    val look = LocalSwingLookAndFeel.current
    Column(modifier.border(1.dp, look.colors.border).onGloballyPositioned { onBounds(it.boundsInRoot()) }) {
        Row(Modifier.fillMaxWidth().height(22.dp).background(look.colors.tableHeaderBackground)) {
            listOf("String", "Int", "Bool").forEach { title ->
                Box(Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.Center) {
                    JLabel(title, color = look.colors.tableHeaderForeground, fontWeight = FontWeight.Bold, fontSize = 10.sp)
                }
            }
        }
        rows.forEachIndexed { index, row ->
            var dx by remember(rows, index) { mutableFloatStateOf(0f) }
            var dy by remember(rows, index) { mutableFloatStateOf(0f) }
            var origin by remember { mutableStateOf(Offset.Zero) }
            var lastPoint by remember { mutableStateOf(Offset.Zero) }
            Row(
                Modifier
                    .fillMaxWidth()
                    .height(22.dp)
                    .offset { IntOffset(dx.roundToInt(), dy.roundToInt()) }
                    .onGloballyPositioned { origin = it.positionInRoot() }
                    .background(if (selected == index) look.colors.selectionBackground else look.colors.fieldBackground)
                    .pointerInput(rows, index) {
                        detectDragGestures(
                            onDragStart = { lastPoint = it },
                            onDragEnd = {
                                onMoveRow(index, origin + lastPoint)
                                dx = 0f
                                dy = 0f
                            },
                            onDragCancel = {
                                dx = 0f
                                dy = 0f
                            },
                        ) { change, drag ->
                            change.consume()
                            dx += drag.x
                            dy += drag.y
                            lastPoint = change.position
                        }
                    }
                    .clickable { onSelect(index) }
                    .padding(horizontal = 3.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                row.forEach { value ->
                    Box(Modifier.weight(1f)) {
                        JLabel(
                            value,
                            color = if (selected == index) look.colors.selectionForeground else look.colors.fieldForeground,
                            fontSize = 10.sp,
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DragRowsAnotherTableTip() {
    var left by remember {
        mutableStateOf<List<List<String>>>(
            listOf(
                listOf("AAA", "12", "true"),
                listOf("aaa", "1", "false"),
                listOf("BBB", "13", "true"),
                listOf("bbb", "2", "false"),
            ),
        )
    }
    var right by remember {
        mutableStateOf<List<List<String>>>(listOf(listOf("CCC", "15", "true"), listOf("ccc", "3", "false")))
    }
    var leftSel by remember { mutableIntStateOf(0) }
    var rightSel by remember { mutableIntStateOf(0) }
    var leftBounds by remember { mutableStateOf(Rect.Zero) }
    var rightBounds by remember { mutableStateOf(Rect.Zero) }
    var message by remember { mutableStateOf("Drag a row to the other table to move it.") }
    ScrollableExample {
        DemoSection("Drag rows between two tables") {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                DragTablePane(
                    rows = left,
                    selected = leftSel,
                    onSelect = { leftSel = it },
                    onBounds = { leftBounds = it },
                    onMoveRow = { index, point ->
                        if (rightBounds.contains(point) && index in left.indices) {
                            val row = left[index]
                            left = left.filterIndexed { i, _ -> i != index }
                            right = right + listOf(row)
                            leftSel = leftSel.coerceAtMost(left.lastIndex.coerceAtLeast(0))
                            rightSel = right.lastIndex
                            message = "Moved ${row[0]} to the right table"
                        }
                    },
                    modifier = Modifier.weight(1f),
                )
                DragTablePane(
                    rows = right,
                    selected = rightSel,
                    onSelect = { rightSel = it },
                    onBounds = { rightBounds = it },
                    onMoveRow = { index, point ->
                        if (leftBounds.contains(point) && index in right.indices) {
                            val row = right[index]
                            right = right.filterIndexed { i, _ -> i != index }
                            left = left + listOf(row)
                            rightSel = rightSel.coerceAtMost(right.lastIndex.coerceAtLeast(0))
                            leftSel = left.lastIndex
                            message = "Moved ${row[0]} to the left table"
                        }
                    },
                    modifier = Modifier.weight(1f),
                )
            }
            JLabel("Drop rows on the opposite table; the source table updates immediately.")
        }
        OutputBox(message)
        HintText("Both tables share the same transfer handler; releases inside the other table's bounds move the dragged row.")
    }
}

// ---------------------------------------------------------------------------
// 17. DragScrollLayer
// ---------------------------------------------------------------------------

@Composable
fun DragScrollLayerTip() {
    val look = LocalSwingLookAndFeel.current
    val scroll = rememberScrollState()
    var dragging by remember { mutableStateOf(false) }
    var checks by remember { mutableStateOf(setOf<Int>()) }
    ScrollableExample {
        DemoSection("Drag anywhere in the viewport to scroll") {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .background(look.colors.fieldBackground)
                    .border(1.dp, look.colors.fieldBorder)
                    .pointerInput(Unit) {
                        detectDragGestures(
                            onDragStart = { dragging = true },
                            onDragEnd = { dragging = false },
                            onDragCancel = { dragging = false },
                        ) { change, drag ->
                            change.consume()
                            scroll.dispatchRawDelta(-drag.y)
                        }
                    },
            ) {
                Column(Modifier.fillMaxWidth().verticalScroll(scroll).padding(8.dp)) {
                    repeat(12) { index ->
                        JLabel("Row $index: drag the surface to scroll the content", Modifier.fillMaxWidth().height(26.dp))
                        if (index % 3 == 1) {
                            JCheckBox("check $index", index in checks, {
                                checks = if (index in checks) checks - index else checks + index
                            })
                        }
                    }
                }
            }
        }
        OutputBox(if (dragging) "dragging: viewport follows the pointer" else "drag the content to scroll")
        HintText("The DragScrollLayerUI equivalent forwards mouse drags to the viewport's scroll position.")
    }
}

// ---------------------------------------------------------------------------
// 18. DragSelectDropReordering
// ---------------------------------------------------------------------------

@Composable
fun DragSelectDropReorderingTip() {
    val look = LocalSwingLookAndFeel.current
    var items by remember { mutableStateOf((1..12).map { "Item $it" }) }
    var selected by remember { mutableStateOf(setOf(0)) }
    var dragging by remember { mutableStateOf(false) }
    val columns = 4
    fun indexAt(position: Offset, width: Int, rowHeight: Float): Int {
        val cellWidth = width / columns.toFloat()
        val column = (position.x / cellWidth).toInt().coerceIn(0, columns - 1)
        val row = (position.y / rowHeight).toInt()
        return (row * columns + column).coerceIn(0, items.lastIndex)
    }
    ScrollableExample {
        DemoSection("Drag across the tiles to select, release to reorder") {
            Column(
                Modifier
                    .fillMaxWidth()
                    .background(look.colors.fieldBackground)
                    .border(1.dp, look.colors.fieldBorder)
                    .padding(6.dp)
                    .pointerInput(items) {
                        detectDragGestures(
                            onDragStart = { position ->
                                dragging = true
                                selected = setOf(indexAt(position, size.width, 54.dp.toPx()))
                            },
                            onDragEnd = {
                                if (selected.size > 1) {
                                    val picked = items.filterIndexed { index, _ -> index in selected }
                                    items = picked + items.filterIndexed { index, _ -> index !in selected }
                                    selected = picked.indices.toSet()
                                }
                                dragging = false
                            },
                            onDragCancel = { dragging = false },
                        ) { change, _ ->
                            change.consume()
                            val index = indexAt(change.position, size.width, 54.dp.toPx())
                            selected = selected + index
                        }
                    },
            ) {
                items.chunked(columns).forEach { row ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        row.forEach { item ->
                            val index = items.indexOf(item)
                            Box(
                                Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(
                                        if (index in selected) look.colors.selectionBackground else look.colors.controlBackground,
                                    )
                                    .border(1.dp, look.colors.border),
                                contentAlignment = Alignment.Center,
                            ) {
                                JLabel(
                                    item,
                                    color = if (index in selected) look.colors.selectionForeground else look.colors.foreground,
                                    fontSize = 10.sp,
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(6.dp))
                }
            }
            DemoRow {
                JButton("Clear selection", { selected = emptySet() })
                JLabel("selected: ${selected.size} tile(s)")
            }
        }
        OutputBox(
            if (dragging) "rubber-band selection in progress"
            else "selected ${selected.size}; order starts with ${items.first()}",
        )
        HintText("Dragging creates a growing selection; releasing moves all selected tiles to the front of the list.")
    }
}

// ---------------------------------------------------------------------------
// 19. DragSource
// ---------------------------------------------------------------------------

@Composable
fun DragSourceTip() {
    val look = LocalSwingLookAndFeel.current
    var file by remember { mutableStateOf<String?>(null) }
    var sourceOrigin by remember { mutableStateOf(Offset.Zero) }
    var dropBounds by remember { mutableStateOf(Rect.Zero) }
    var dragX by remember { mutableFloatStateOf(0f) }
    var dragY by remember { mutableFloatStateOf(0f) }
    var lastLocal by remember { mutableStateOf(Offset.Zero) }
    var message by remember { mutableStateOf("Create a temp file, then drag the label.") }
    ScrollableExample {
        DemoSection("Drag source label exporting a file") {
            Column(
                Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .background(look.colors.fieldBackground)
                    .border(1.dp, look.colors.fieldBorder),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Box(
                    Modifier
                        .padding(top = 14.dp)
                        .offset { IntOffset(dragX.roundToInt(), dragY.roundToInt()) }
                        .onGloballyPositioned { sourceOrigin = it.positionInRoot() }
                        .background(look.colors.selectionBackground)
                        .border(1.dp, look.colors.border)
                        .pointerInput(file) {
                            if (file == null) return@pointerInput
                            detectDragGestures(
                                onDragEnd = {
                                    if (dropBounds.contains(sourceOrigin + lastLocal)) {
                                        message = "Dropped ${file} on the target; source cleared"
                                        file = null
                                    } else {
                                        message = "Drop outside the target keeps the file"
                                    }
                                    dragX = 0f
                                    dragY = 0f
                                    lastLocal = Offset.Zero
                                },
                                onDragCancel = {
                                    dragX = 0f
                                    dragY = 0f
                                },
                            ) { change, drag ->
                                change.consume()
                                dragX += drag.x
                                dragY += drag.y
                                lastLocal = change.position
                            }
                        }
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                ) {
                    JLabel(file ?: "(no file)", color = look.colors.selectionForeground)
                }
            }
            DemoRow {
                JButton("Create Temp File", {
                    file = "temp-1234.txt"
                    message = "Created $file"
                })
                JButton("Clear", {
                    file = null
                    message = "File cleared"
                })
            }
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(64.dp)
                    .onGloballyPositioned { dropBounds = it.boundsInRoot() }
                    .background(look.colors.controlBackground)
                    .border(1.dp, look.colors.border),
                contentAlignment = Alignment.Center,
            ) {
                JLabel("Drop target: release here to complete a MOVE")
            }
        }
        OutputBox(message)
        HintText("The drag source exports a file transferable; a successful drop clears the source, like exportDone(MOVE).")
    }
}

// ---------------------------------------------------------------------------
// 20. DragSourceMotionListener
// ---------------------------------------------------------------------------

@Composable
fun DragSourceMotionListenerTip() {
    val look = LocalSwingLookAndFeel.current
    var sourceOrigin by remember { mutableStateOf(Offset.Zero) }
    var leftBounds by remember { mutableStateOf(Rect.Zero) }
    var rightBounds by remember { mutableStateOf(Rect.Zero) }
    var dragX by remember { mutableFloatStateOf(0f) }
    var dragY by remember { mutableFloatStateOf(0f) }
    var lastLocal by remember { mutableStateOf(Offset.Zero) }
    var motion by remember { mutableStateOf(Offset.Zero) }
    var droppedIn by remember { mutableStateOf("none") }
    ScrollableExample {
        DemoSection("Drag the label and watch the motion coordinates") {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .background(look.colors.fieldBackground)
                    .border(1.dp, look.colors.fieldBorder),
            ) {
                Box(
                    Modifier
                        .offset { IntOffset(dragX.roundToInt(), dragY.roundToInt()) }
                        .onGloballyPositioned { sourceOrigin = it.positionInRoot() }
                        .background(look.colors.controlBackground)
                        .border(1.dp, look.colors.border)
                        .pointerInput(Unit) {
                            detectDragGestures(
                                onDragEnd = {
                                    val point = sourceOrigin + lastLocal
                                    droppedIn = when {
                                        leftBounds.contains(point) -> "left panel"
                                        rightBounds.contains(point) -> "right panel"
                                        else -> "outside"
                                    }
                                    dragX = 0f
                                    dragY = 0f
                                    lastLocal = Offset.Zero
                                },
                                onDragCancel = {
                                    dragX = 0f
                                    dragY = 0f
                                },
                            ) { change, drag ->
                                change.consume()
                                dragX += drag.x
                                dragY += drag.y
                                lastLocal = change.position
                                motion = change.position
                            }
                        }
                        .padding(horizontal = 8.dp, vertical = 4.dp),
                ) {
                    JLabel("dragging label")
                }
                Row(
                    Modifier.fillMaxSize().padding(top = 44.dp, start = 8.dp, end = 8.dp, bottom = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    Box(
                        Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .onGloballyPositioned { leftBounds = it.boundsInRoot() }
                            .background(look.colors.panelBackground)
                            .border(1.dp, look.colors.border),
                        contentAlignment = Alignment.Center,
                    ) {
                        JLabel("panel 1")
                    }
                    Box(
                        Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .onGloballyPositioned { rightBounds = it.boundsInRoot() }
                            .background(look.colors.panelBackground)
                            .border(1.dp, look.colors.border),
                        contentAlignment = Alignment.Center,
                    ) {
                        JLabel("panel 2")
                    }
                }
            }
        }
        OutputBox("motion: (${motion.x.roundToInt()}, ${motion.y.roundToInt()}); dropped in: $droppedIn")
        HintText("DragSourceMotionListener reports pointer updates during the drag even before the drop completes.")
    }
}

// ---------------------------------------------------------------------------
// 21. DragWindow
// ---------------------------------------------------------------------------

@Composable
fun DragWindowTip() {
    val look = LocalSwingLookAndFeel.current
    var visible by remember { mutableStateOf(true) }
    var x by remember { mutableFloatStateOf(40f) }
    var y by remember { mutableFloatStateOf(20f) }
    ScrollableExample {
        DemoSection("Move the undecorated window by its title bar") {
            DemoRow {
                JButton(if (visible) "Exit" else "Restore", { visible = !visible })
                JLabel("Alt+Space would open the system menu.")
            }
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .background(look.colors.desktopBackground)
                    .border(1.dp, look.colors.border),
            ) {
                if (visible) {
                    MiniFrame(
                        title = "Draggable Label (@title@)",
                        x = x,
                        y = y,
                        width = 240.dp,
                        onMove = { dx, dy ->
                            x += dx
                            y += dy
                        },
                    ) {
                        JLabel("This label acts as a drag handle.")
                        JLabel("Drag the title bar to move the window.")
                        DemoRow { JButton("Exit", { visible = false }) }
                    }
                } else {
                    JLabel("Window hidden", Modifier.align(Alignment.Center), color = look.colors.disabledForeground)
                }
            }
        }
        HintText("The title bar is a draggable label; the Exit button hides the window instead of terminating the app.")
    }
}

// ---------------------------------------------------------------------------
// 22. DraggableLinkButton
// ---------------------------------------------------------------------------

@Composable
fun DraggableLinkButtonTip() {
    val look = LocalSwingLookAndFeel.current
    val site = "https://ateraimemo.com/"
    var linkOrigin by remember { mutableStateOf(Offset.Zero) }
    var browserBounds by remember { mutableStateOf(Rect.Zero) }
    var dragX by remember { mutableFloatStateOf(0f) }
    var dragY by remember { mutableFloatStateOf(0f) }
    var lastLocal by remember { mutableStateOf(Offset.Zero) }
    var message by remember { mutableStateOf("Drag the hyperlink into the browser area.") }
    ScrollableExample {
        DemoSection("Draggable hyperlink") {
            Box(
                Modifier
                    .offset { IntOffset(dragX.roundToInt(), dragY.roundToInt()) }
                    .onGloballyPositioned { linkOrigin = it.positionInRoot() }
                    .background(look.colors.controlBackground)
                    .border(1.dp, look.colors.border)
                    .pointerInput(Unit) {
                        detectDragGestures(
                            onDragEnd = {
                                if (browserBounds.contains(linkOrigin + lastLocal)) {
                                    message = "Browser opened $site"
                                } else {
                                    message = "Drop the link inside the browser area"
                                }
                                dragX = 0f
                                dragY = 0f
                                lastLocal = Offset.Zero
                            },
                            onDragCancel = {
                                dragX = 0f
                                dragY = 0f
                            },
                        ) { change, drag ->
                            change.consume()
                            dragX += drag.x
                            dragY += drag.y
                            lastLocal = change.position
                        }
                    }
                    .padding(horizontal = 8.dp, vertical = 4.dp),
            ) {
                BasicText(
                    site,
                    style = TextStyle(color = Color(0xFF1E88E5), textDecoration = androidx.compose.ui.text.style.TextDecoration.Underline),
                )
            }
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(90.dp)
                    .onGloballyPositioned { browserBounds = it.boundsInRoot() }
                    .background(look.colors.fieldBackground)
                    .border(1.dp, look.colors.fieldBorder),
                contentAlignment = Alignment.Center,
            ) {
                JLabel("Drop target: Web Browser")
            }
        }
        OutputBox(message)
        HintText("The link is exported with a text/uri-list style flavor; the drop target represents the browser.")
    }
}

// ---------------------------------------------------------------------------
// 23. DraggableMenu
// ---------------------------------------------------------------------------

@Composable
fun DraggableMenuTip() {
    val look = LocalSwingLookAndFeel.current
    var menus by remember { mutableStateOf(listOf("File", "Edit", "Code", "Analyze", "Refactor", "Help")) }
    var open by remember { mutableStateOf<Int?>(null) }
    var message by remember { mutableStateOf("Drag a menu title to reorder it; click to open it.") }
    ScrollableExample {
        DemoSection("Reorder the menu bar by dragging titles") {
            Row(
                Modifier
                    .fillMaxWidth()
                    .background(look.colors.menuBarBackground)
                    .border(1.dp, look.colors.border),
            ) {
                menus.forEachIndexed { index, title ->
                    var dragX by remember(menus, index) { mutableFloatStateOf(0f) }
                    Box(
                        Modifier
                            .offset { IntOffset(dragX.roundToInt(), 0) }
                            .background(if (open == index) look.colors.menuSelectionBackground else Color.Transparent)
                            .pointerInput(menus) {
                                detectDragGestures(
                                    onDragEnd = {
                                        val steps = (dragX / 70.dp.toPx()).roundToInt()
                                        if (steps != 0) {
                                            menus = moveItem(menus, index, (index + steps).coerceIn(0, menus.lastIndex))
                                            open = null
                                        }
                                        dragX = 0f
                                    },
                                    onDragCancel = { dragX = 0f },
                                ) { change, drag ->
                                    change.consume()
                                    dragX += drag.x
                                }
                            }
                            .clickable { open = if (open == index) null else index }
                            .padding(horizontal = 10.dp, vertical = 4.dp),
                    ) {
                        JLabel(
                            title,
                            color = if (open == index) look.colors.menuSelectionForeground else look.colors.menuForeground,
                        )
                    }
                }
            }
            if (open != null) {
                Column(
                    Modifier
                        .width(170.dp)
                        .background(look.colors.popupBackground)
                        .border(1.dp, look.colors.popupBorder)
                        .padding(4.dp),
                ) {
                    repeat(3) { item ->
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .clickable {
                                    message = "${menus[open!!]} > MenuItem ${item + 1}"
                                    open = null
                                }
                                .padding(6.dp),
                        ) {
                            JLabel("MenuItem ${item + 1}")
                        }
                    }
                }
            }
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(100.dp)
                    .background(look.colors.fieldBackground)
                    .border(1.dp, look.colors.fieldBorder),
                contentAlignment = Alignment.Center,
            ) {
                JLabel("menu content area")
            }
        }
        OutputBox(message)
        HintText("The menu bar behaves like the draggable-menu overlay: a dragged title leaves a ghost and is inserted at the drop index.")
    }
}

// ---------------------------------------------------------------------------
// 24. DraggablePopupMenu
// ---------------------------------------------------------------------------

@Composable
fun DraggablePopupMenuTip() {
    val look = LocalSwingLookAndFeel.current
    var visible by remember { mutableStateOf(false) }
    var popupX by remember { mutableFloatStateOf(0f) }
    var popupY by remember { mutableFloatStateOf(0f) }
    var message by remember { mutableStateOf("Open the popup, then drag its header.") }
    ScrollableExample {
        DemoSection("Popup menu with a draggable header") {
            Box(Modifier.fillMaxWidth().height(170.dp)) {
                Row(Modifier.align(Alignment.BottomCenter), verticalAlignment = Alignment.CenterVertically) {
                    JButton("JToggleButton", { visible = !visible })
                    Spacer(Modifier.width(8.dp))
                    JLabel("JFrame Footer")
                }
                if (visible) {
                    Column(
                        Modifier
                            .offset { IntOffset(popupX.roundToInt(), popupY.roundToInt()) }
                            .width(190.dp)
                            .shadow(8.dp)
                            .background(look.colors.popupBackground)
                            .border(1.dp, look.colors.popupBorder),
                    ) {
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .height(24.dp)
                                .background(look.colors.menuSelectionBackground)
                                .pointerInput(Unit) {
                                    detectDragGestures { change, drag ->
                                        change.consume()
                                        popupX += drag.x
                                        popupY += drag.y
                                    }
                                }
                                .padding(horizontal = 6.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            JLabel("Header (drag me)", color = look.colors.menuSelectionForeground)
                        }
                        listOf("JMenuItem", "JCheckBoxMenuItem", "JRadioButtonMenuItem", "JMenu >").forEach { item ->
                            Box(
                                Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        message = "Selected $item"
                                        visible = false
                                    }
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                            ) {
                                JLabel(item)
                            }
                        }
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .clickable { visible = false }
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                        ) {
                            JLabel("Close", color = look.colors.disabledForeground)
                        }
                    }
                }
            }
        }
        OutputBox(message)
        HintText("Dragging the header offsets the whole popup, matching the JWindow-backed popup header in the original.")
    }
}

// ---------------------------------------------------------------------------
// 25. DraggableTitleBarComponents
// ---------------------------------------------------------------------------

@Composable
fun DraggableTitleBarComponentsTip() {
    val look = LocalSwingLookAndFeel.current
    var x by remember { mutableFloatStateOf(10f) }
    var y by remember { mutableFloatStateOf(10f) }
    var comboIndex by remember { mutableIntStateOf(0) }
    var checked by remember { mutableStateOf(true) }
    val titles = listOf("Document", "Document (1)", "Document (2)", "Document (3)")
    ScrollableExample {
        DemoSection("Interactive controls inside a draggable title bar") {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(230.dp)
                    .background(look.colors.desktopBackground)
                    .border(1.dp, look.colors.border),
            ) {
                Column(
                    Modifier
                        .width(300.dp)
                        .offset { IntOffset(x.roundToInt(), y.roundToInt()) }
                        .border(1.dp, look.colors.windowBorder)
                        .background(look.colors.panelBackground),
                ) {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .height(28.dp)
                            .background(look.colors.titleBarBackground),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .pointerInput(Unit) {
                                    detectDragGestures { change, drag ->
                                        change.consume()
                                        x += drag.x
                                        y += drag.y
                                    }
                                }
                                .padding(start = 8.dp),
                            contentAlignment = Alignment.CenterStart,
                        ) {
                            JLabel("drag title bar", color = look.colors.titleBarForeground)
                        }
                        JComboBox(titles, comboIndex, { comboIndex = it }, Modifier.width(130.dp))
                        Spacer(Modifier.width(6.dp))
                        JCheckBox("check", checked, { checked = it })
                        Spacer(Modifier.width(6.dp))
                    }
                    Box(
                        Modifier.fillMaxWidth().height(160.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            JLabel("undecorated frame content")
                            JLabel("combo: ${titles[comboIndex]}, check: $checked")
                        }
                    }
                }
            }
        }
        OutputBox("title combo = ${titles[comboIndex]}; check = $checked")
        HintText("Only the empty title-bar area drags the window, so the combo box and check box stay fully interactive.")
    }
}

// ---------------------------------------------------------------------------
// 26. Drawer
// ---------------------------------------------------------------------------

@Composable
fun DrawerTip() {
    val look = LocalSwingLookAndFeel.current
    var open by remember { mutableStateOf(false) }
    var left by remember { mutableStateOf(true) }
    var message by remember { mutableStateOf("Open the drawer from the left or right.") }
    val animated by androidx.compose.animation.core.animateDpAsState(
        targetValue = if (open) 0.dp else 180.dp,
        animationSpec = tween(300),
        label = "drawer-offset",
    )
    val items = listOf("Dashboard", "Messages", "Analytics", "Settings", "Logout")
    ScrollableExample {
        DemoSection("Animated overlay drawer") {
            DemoRow {
                JButton(if (open) "Close Menu" else "Open Menu", { open = !open })
                JRadioButton("Left", left, { if (it) left = true })
                JRadioButton("Right", !left, { if (it) left = false })
            }
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(210.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(look.colors.desktopBackground)
                    .border(1.dp, look.colors.border),
            ) {
                JLabel("main content", Modifier.align(Alignment.Center))
                if (open) {
                    Box(
                        Modifier
                            .fillMaxSize()
                            .background(Color.Black.copy(alpha = 0.28f))
                            .clickable { open = false },
                    )
                }
                Column(
                    Modifier
                        .align(if (left) Alignment.CenterStart else Alignment.CenterEnd)
                        .offset {
                            IntOffset(
                                if (left) -animated.roundToPx() else animated.roundToPx(),
                                0,
                            )
                        }
                        .width(180.dp)
                        .fillMaxHeight()
                        .background(Color(0xFF212529)),
                ) {
                    items.forEach { item ->
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .clickable {
                                    message = "Drawer item: $item"
                                    open = false
                                }
                                .padding(horizontal = 14.dp, vertical = 10.dp),
                        ) {
                            JLabel(item, color = Color(0xFFF8F9FA))
                        }
                    }
                }
            }
        }
        OutputBox(message)
        HintText("The drawer slides from the selected side over a dimming overlay; clicking the overlay closes it.")
    }
}

// ---------------------------------------------------------------------------
// 27. DrawsLayeredHighlights
// ---------------------------------------------------------------------------

@Composable
fun DrawsLayeredHighlightsTip() {
    val look = LocalSwingLookAndFeel.current
    var pattern by remember { mutableStateOf("Swing") }
    var layered by remember { mutableStateOf(true) }
    var selectedMatch by remember { mutableIntStateOf(0) }
    val regex = remember(pattern) {
        runCatching { Regex(pattern, RegexOption.IGNORE_CASE) }.getOrNull()
    }
    val matches = remember(pattern) {
        regex?.findAll(g7SampleText)?.map { it.range }?.toList().orEmpty()
    }
    val annotated = remember(matches, layered, selectedMatch, look) {
        buildAnnotatedString {
            var cursor = 0
            matches.forEachIndexed { index, range ->
                if (range.first > cursor) append(g7SampleText.substring(cursor, range.first))
                val current = index == selectedMatch
                withStyle(
                    SpanStyle(
                        background = if (current && !layered) look.colors.selectionBackground else Color(0xFFFFF176),
                        color = if (current && !layered) look.colors.selectionForeground else Color.Black,
                        fontWeight = if (current) FontWeight.Bold else null,
                    ),
                ) {
                    append(g7SampleText.substring(range.first, range.last + 1))
                }
                cursor = range.last + 1
            }
            if (cursor < g7SampleText.length) append(g7SampleText.substring(cursor))
        }
    }
    ScrollableExample {
        DemoSection("Search and highlight") {
            DemoRow {
                JTextField(pattern, { pattern = it; selectedMatch = 0 }, Modifier.weight(1f), placeholder = "regex pattern")
                JLabel("${matches.size} match(es)")
            }
            JCheckBox("setDrawsLayeredHighlights", layered, { layered = it })
            BasicText(
                annotated,
                Modifier
                    .fillMaxWidth()
                    .height(170.dp)
                    .verticalScroll(rememberScrollState())
                    .background(look.colors.fieldBackground)
                    .border(1.dp, look.colors.fieldBorder)
                    .padding(6.dp),
                style = TextStyle(fontSize = 11.sp, color = look.colors.fieldForeground),
            )
            DemoRow {
                if (matches.isEmpty()) {
                    JLabel("no highlights")
                } else {
                    matches.indices.take(5).forEach { index ->
                        JButton("match ${index + 1}", { selectedMatch = index })
                    }
                }
            }
        }
        OutputBox(
            if (regex == null) "Invalid regular expression"
            else "Highlighting ${matches.size} match(es); layered = $layered",
        )
        HintText("Layered highlights paint above the selection; turning the option off lets the selection cover the match color.")
    }
}

// ---------------------------------------------------------------------------
// 28. DrawsTreeFocus
// ---------------------------------------------------------------------------

@Composable
fun DrawsTreeFocusTip() {
    val look = LocalSwingLookAndFeel.current
    var focusBorder by remember { mutableStateOf(true) }
    var dashedIndicator by remember { mutableStateOf(false) }
    var selected by remember { mutableIntStateOf(2) }
    val nodes = listOf(
        "Root" to 0,
        "Set 001" to 1,
        "111111111" to 2,
        "22222222222" to 2,
        "Set 002" to 1,
        "asd fas df as" to 2,
        "Set 003" to 1,
    )
    ScrollableExample {
        DemoSection("Toggle the tree focus decorations") {
            JCheckBox("Tree.drawsFocusBorderAroundIcon", focusBorder, { focusBorder = it })
            JCheckBox("Tree.drawDashedFocusIndicator", dashedIndicator, { dashedIndicator = it })
            Column(
                Modifier
                    .fillMaxWidth()
                    .background(look.colors.fieldBackground)
                    .border(1.dp, look.colors.fieldBorder)
                    .padding(4.dp),
            ) {
                nodes.forEachIndexed { index, node ->
                    val isSelected = index == selected
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(22.dp)
                            .padding(start = (node.second * 14).dp)
                            .clickable { selected = index }
                            .background(if (isSelected) look.colors.selectionBackground.copy(alpha = 0.35f) else Color.Transparent)
                            .drawBehind {
                                if (isSelected) {
                                    if (focusBorder) {
                                        drawRect(
                                            color = look.colors.focusColor,
                                            style = androidx.compose.ui.graphics.drawscope.Stroke(1.5f),
                                        )
                                    }
                                    if (dashedIndicator) {
                                        drawLine(
                                            color = look.colors.selectionBackground,
                                            start = Offset(0f, size.height - 1f),
                                            end = Offset(size.width, size.height - 1f),
                                            strokeWidth = 1f,
                                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f, 4f)),
                                        )
                                    }
                                }
                            }
                            .padding(horizontal = 4.dp),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            if (node.second < 2) {
                                JLabel(if (node.second == 0) "▾" else "▾", color = look.colors.treeLine)
                                Spacer(Modifier.width(4.dp))
                            }
                            JLabel(
                                node.first,
                                color = look.colors.fieldForeground,
                                fontWeight = if (isSelected) FontWeight.Bold else null,
                            )
                        }
                    }
                }
            }
        }
        OutputBox("focus border = $focusBorder; dashed indicator = $dashedIndicator; selected = ${nodes[selected].first}")
        HintText("The focus rectangle appears only on the selected row and can be swapped for a dashed underline.")
    }
}

// ---------------------------------------------------------------------------
// 29. DropDownHeightResizing
// ---------------------------------------------------------------------------

@Composable
fun DropDownHeightResizingTip() {
    val look = LocalSwingLookAndFeel.current
    val fonts = listOf("Dialog", "Serif", "SansSerif", "Monospaced", "Serif.plain", "DialogInput", "Symbol")
    var selected by remember { mutableIntStateOf(0) }
    var expanded by remember { mutableStateOf(false) }
    var popupHeight by remember { mutableFloatStateOf(110f) }
    ScrollableExample {
        DemoSection("Resize the dropdown with its bottom grip") {
            Box(Modifier.fillMaxWidth().height(190.dp)) {
                Row(
                    Modifier
                        .width(220.dp)
                        .height(26.dp)
                        .background(look.colors.fieldBackground)
                        .border(1.dp, look.colors.fieldBorder)
                        .clickable { expanded = !expanded }
                        .padding(horizontal = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    JLabel(fonts[selected], Modifier.weight(1f))
                    JLabel("▼", color = look.colors.disabledForeground)
                }
                if (expanded) {
                    Column(
                        Modifier
                            .padding(top = 28.dp)
                            .width(220.dp)
                            .height(popupHeight.dp)
                            .shadow(6.dp)
                            .background(look.colors.popupBackground)
                            .border(1.dp, look.colors.popupBorder),
                    ) {
                        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                            fonts.forEachIndexed { index, font ->
                                Box(
                                    Modifier
                                        .fillMaxWidth()
                                        .background(if (index == selected) look.colors.selectionBackground else Color.Transparent)
                                        .clickable {
                                            selected = index
                                            expanded = false
                                        }
                                        .padding(horizontal = 6.dp, vertical = 3.dp),
                                ) {
                                    JLabel(
                                        font,
                                        color = if (index == selected) look.colors.selectionForeground else look.colors.popupBackground.let { look.colors.foreground },
                                    )
                                }
                            }
                        }
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .height(14.dp)
                                .background(look.colors.controlBackground)
                                .border(1.dp, look.colors.border)
                                .pointerInput(Unit) {
                                    detectDragGestures { change, drag ->
                                        change.consume()
                                        popupHeight = (popupHeight + drag.y).coerceIn(60f, 185f)
                                    }
                                },
                            contentAlignment = Alignment.Center,
                        ) {
                            BasicText(
                                "≡",
                                style = TextStyle(color = look.colors.disabledForeground, fontSize = 10.sp),
                            )
                        }
                    }
                }
            }
        }
        OutputBox("selected font: ${fonts[selected]}; popup height: ${popupHeight.roundToInt()} px")
        HintText("Dragging the grip changes the popup's height while the font list keeps scrolling inside it.")
    }
}

// ---------------------------------------------------------------------------
// 30. DropDownHistory
// ---------------------------------------------------------------------------

@Composable
fun DropDownHistoryTip() {
    val look = LocalSwingLookAndFeel.current
    var history by remember { mutableStateOf(listOf("swing", "table", "tree")) }
    var selected by remember { mutableIntStateOf(0) }
    var query by remember { mutableStateOf("swing") }
    var committed by remember { mutableStateOf("swing") }
    val regex = remember(committed) {
        runCatching { Regex(committed, RegexOption.IGNORE_CASE) }.getOrNull()
    }
    val matches = remember(committed) {
        regex?.findAll(g7SampleText)?.map { it.range }?.toList().orEmpty()
    }
    val highlighted = remember(matches, look) {
        buildAnnotatedString {
            var cursor = 0
            matches.forEach { range ->
                if (range.first > cursor) append(g7SampleText.substring(cursor, range.first))
                withStyle(SpanStyle(background = Color(0xFFFFF176), color = Color.Black)) {
                    append(g7SampleText.substring(range.first, range.last + 1))
                }
                cursor = range.last + 1
            }
            if (cursor < g7SampleText.length) append(g7SampleText.substring(cursor))
        }
    }
    fun search() {
        val value = query.trim()
        if (value.isEmpty()) return
        history = (listOf(value) + history.filter { it != value }).take(4)
        selected = 0
        committed = value
    }
    ScrollableExample {
        DemoSection("Search with a four-entry drop-down history") {
            DemoRow {
                JLabel("Search History:")
                JComboBox(
                    items = history,
                    selectedIndex = selected,
                    onSelectedIndexChange = {
                        selected = it
                        query = history.getOrElse(it) { query }
                        committed = query
                    },
                    modifier = Modifier.weight(1f),
                    editable = true,
                    text = query,
                    onTextChange = { query = it },
                )
                JButton("Search", { search() })
            }
            BasicText(
                highlighted,
                Modifier
                    .fillMaxWidth()
                    .height(170.dp)
                    .verticalScroll(rememberScrollState())
                    .background(look.colors.fieldBackground)
                    .border(1.dp, look.colors.fieldBorder)
                    .padding(6.dp),
                style = TextStyle(fontSize = 11.sp, color = look.colors.fieldForeground),
            )
        }
        OutputBox("history: ${history.joinToString()} | matches: ${matches.size}")
        HintText("Each search is promoted to the top of the editable combo box, duplicates are removed, and old entries fall off after four.")
    }
}

// ---------------------------------------------------------------------------
// 31. DropFileOnFileChooser
// ---------------------------------------------------------------------------

private fun g7FileSystem(): MemoryFileChooserFileSystem = MemoryFileChooserFileSystem(
    homePath = "Documents",
    entries = listOf(
        JFileEntry("Projects", "Documents/Projects", isDirectory = true),
        JFileEntry("Images", "Documents/Images", isDirectory = true),
        JFileEntry("README.md", "Documents/README.md", size = 2840),
        JFileEntry("Main.kt", "Documents/Main.kt", size = 4096),
        JFileEntry("notes.txt", "Documents/notes.txt", size = 512),
        JFileEntry("docs.txt", "Documents/Projects/docs.txt", size = 800),
    ),
)

@Composable
fun DropFileOnFileChooserTip() {
    val look = LocalSwingLookAndFeel.current
    val fileSystem = remember { g7FileSystem() }
    var visible by remember { mutableStateOf(false) }
    var multi by remember { mutableStateOf(false) }
    var initialName by remember { mutableStateOf("") }
    var log by remember { mutableStateOf("Open the chooser, or drop a file name to preselect it.") }
    var dropBounds by remember { mutableStateOf(Rect.Zero) }
    var chipOrigin by remember { mutableStateOf(Offset.Zero) }
    var dragY by remember { mutableFloatStateOf(0f) }
    var dragX by remember { mutableFloatStateOf(0f) }
    var lastLocal by remember { mutableStateOf(Offset.Zero) }
    ScrollableExample {
        DemoSection("Drop a file onto the chooser panel") {
            DemoRow {
                JButton("Open Chooser", {
                    initialName = ""
                    visible = true
                })
                JCheckBox("isMultiSelection", multi, { multi = it })
                JLabel("initial: ${initialName.ifEmpty { "(none)" }}")
            }
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(80.dp)
                    .onGloballyPositioned { dropBounds = it.boundsInRoot() }
                    .background(look.colors.fieldBackground)
                    .border(1.dp, look.colors.fieldBorder),
                contentAlignment = Alignment.Center,
            ) {
                JLabel("Drop a file here (Notes.txt chip above)")
            }
            Box(
                Modifier
                    .offset { IntOffset(dragX.roundToInt(), dragY.roundToInt()) }
                    .onGloballyPositioned { chipOrigin = it.positionInRoot() }
                    .background(look.colors.controlBackground)
                    .border(1.dp, look.colors.border)
                    .pointerInput(Unit) {
                        detectDragGestures(
                            onDragEnd = {
                                if (dropBounds.contains(chipOrigin + lastLocal)) {
                                    initialName = "notes.txt"
                                    log = "Dropped notes.txt on the chooser; opening with that file selected."
                                    visible = true
                                }
                                dragX = 0f
                                dragY = 0f
                                lastLocal = Offset.Zero
                            },
                            onDragCancel = {
                                dragX = 0f
                                dragY = 0f
                            },
                        ) { change, drag ->
                            change.consume()
                            dragX += drag.x
                            dragY += drag.y
                            lastLocal = change.position
                        }
                    }
                    .padding(horizontal = 8.dp, vertical = 4.dp),
            ) {
                JLabel("notes.txt (drag me)")
            }
        }
        OutputBox(log)
        HintText("The drop target sets the chooser's initial file and opens it; multi-selection reports every approved file.")
    }
    JFileChooser(
        visible = visible,
        fileSystem = fileSystem,
        onDismissRequest = {
            visible = false
            log = "Chooser cancelled"
        },
        onApprove = { files ->
            visible = false
            log = if (files.isEmpty()) {
                "No file selected"
            } else {
                files.joinToString("\n") { it.path }
            }
        },
        title = "DropFileOnFileChooser",
        mode = JFileChooserMode.Open,
        multiSelection = multi,
        initialFileName = initialName,
    )
}

// ---------------------------------------------------------------------------
// 32. DropLineColor
// ---------------------------------------------------------------------------

@Composable
fun DropLineColorTip() {
    val look = LocalSwingLookAndFeel.current
    var rows by remember { mutableStateOf(listOf("1111", "22222222", "333333333333", "****")) }
    var selected by remember { mutableIntStateOf(0) }
    var lineColor by remember { mutableStateOf(Color(0xFF1E88E5)) }
    ScrollableExample {
        DemoSection("Choose the color of the drop line") {
            DemoRow {
                listOf(
                    "Blue" to Color(0xFF1E88E5),
                    "Green" to Color(0xFF43A047),
                    "Red" to Color(0xFFE53935),
                    "Hidden" to Color.Transparent,
                ).forEach { entry ->
                    JButton(entry.first, { lineColor = entry.second })
                }
            }
            ReorderList(
                items = rows,
                onReorder = { from, to -> rows = moveItem(rows, from, to) },
                selectedIndex = selected,
                onSelect = { selected = it },
                dropLineColor = if (lineColor == Color.Transparent) null else lineColor,
            )
            Row(Modifier.fillMaxWidth().height(18.dp), verticalAlignment = Alignment.CenterVertically) {
                JLabel("drop line:", Modifier.width(70.dp))
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(if (lineColor == Color.Transparent) 0.dp else 3.dp)
                        .background(lineColor),
                )
            }
        }
        OutputBox(
            if (lineColor == Color.Transparent) "The drop line is hidden."
            else "Drop line color: #${lineColor.value.toString(16).take(8)}",
        )
        HintText("Selecting a list row paints the configured drop line under it; choosing Hidden removes the line entirely.")
    }
}

// ---------------------------------------------------------------------------
// 33. DropOnTabTitle
// ---------------------------------------------------------------------------

@Composable
fun DropOnTabTitleTip() {
    val look = LocalSwingLookAndFeel.current
    var tabs by remember { mutableStateOf(listOf("Tab:000", "Tab:001", "Tab:002")) }
    var tabItems by remember {
        mutableStateOf(
            listOf(
                listOf("0 - 1111", "0 - 22222222"),
                listOf("1 - 333333333333", "1 - ----------"),
                listOf("2 - +++++++++++++++", "2 - ****"),
            ),
        )
    }
    var pool by remember { mutableStateOf(listOf("3 - 1111", "3 - 22222222", "3 - 333333333333")) }
    var selected by remember { mutableIntStateOf(0) }
    var message by remember { mutableStateOf("Drag an item onto a tab title to move it there.") }
    val tabBounds = remember { mutableStateMapOf<Int, Rect>() }
    ScrollableExample {
        DemoSection("Drag list items onto tab titles") {
            ReorderableTabStrip(
                titles = tabs,
                selected = selected,
                onSelect = { selected = it },
                onTabBounds = { index, rect -> if (tabBounds[index] != rect) tabBounds[index] = rect },
                onReorder = { from, to ->
                    val newTabs = moveItem(tabs, from, to)
                    val newItems = moveItem(tabItems.map { it.joinToString("\u0001") }, from, to)
                        .map { if (it.isEmpty()) emptyList<String>() else it.split("\u0001") }
                    tabs = newTabs
                    tabItems = newItems
                    tabBounds.clear()
                    selected = to
                },
            )
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(80.dp)
                    .background(look.colors.fieldBackground)
                    .border(1.dp, look.colors.fieldBorder)
                    .padding(6.dp),
            ) {
                Column {
                    JLabel(tabs.getOrNull(selected).orEmpty(), fontWeight = FontWeight.Bold)
                    (tabItems.getOrNull(selected) ?: emptyList()).forEach { item -> JLabel(item) }
                }
            }
            JLabel("Draggable list:")
            Column(Modifier.fillMaxWidth().border(1.dp, look.colors.border)) {
                pool.forEachIndexed { index, item ->
                    var origin by remember { mutableStateOf(Offset.Zero) }
                    var dx by remember(pool, index) { mutableFloatStateOf(0f) }
                    var dy by remember(pool, index) { mutableFloatStateOf(0f) }
                    var lastPoint by remember { mutableStateOf(Offset.Zero) }
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .height(24.dp)
                            .offset { IntOffset(dx.roundToInt(), dy.roundToInt()) }
                            .onGloballyPositioned { origin = it.positionInRoot() }
                            .background(look.colors.fieldBackground)
                            .pointerInput(pool, index) {
                                detectDragGestures(
                                    onDragStart = { lastPoint = it },
                                    onDragEnd = {
                                        val point = origin + lastPoint
                                        val target = tabBounds.entries.firstOrNull { it.value.contains(point) }?.key
                                        if (target != null && target in tabs.indices && index in pool.indices) {
                                            val moved = pool[index]
                                            pool = pool.filterIndexed { i, _ -> i != index }
                                            tabItems = tabItems.mapIndexed { i, list ->
                                                if (i == target) list + moved else list
                                            }
                                            selected = target
                                            message = "Moved \"$moved\" to ${tabs[target]}"
                                        }
                                        dx = 0f
                                        dy = 0f
                                    },
                                    onDragCancel = {
                                        dx = 0f
                                        dy = 0f
                                    },
                                ) { change, drag ->
                                    change.consume()
                                    dx += drag.x
                                    dy += drag.y
                                    lastPoint = change.position
                                }
                            }
                            .padding(horizontal = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        JLabel(item)
                    }
                }
            }
        }
        OutputBox(message)
        HintText("Releasing over a tab title moves the item into that tab's content; dropping elsewhere leaves it in the list.")
    }
}

// ---------------------------------------------------------------------------
// 34. DropShadowPopup
// ---------------------------------------------------------------------------

@Composable
fun DropShadowPopupTip() {
    val look = LocalSwingLookAndFeel.current
    var visible by remember { mutableStateOf(false) }
    var shadow by remember { mutableStateOf(true) }
    var message by remember { mutableStateOf("Open the popup and switch the shadow on or off.") }
    ScrollableExample {
        DemoSection("Popup menu with an optional drop shadow") {
            DemoRow {
                JButton("Show popup", { visible = !visible })
                JCheckBox("Paint Shadow", shadow, { shadow = it })
            }
            Box(Modifier.fillMaxWidth().height(160.dp)) {
                if (visible) {
                    Column(
                        Modifier
                            .width(170.dp)
                            .shadow(if (shadow) 10.dp else 0.dp, RoundedCornerShape(2.dp))
                            .background(look.colors.popupBackground)
                            .border(1.dp, look.colors.popupBorder),
                    ) {
                        listOf("Open (sample)", "Save (sample)", "Close (sample)").forEach { item ->
                            Box(
                                Modifier
                                    .fillMaxWidth()
                                    .clickable {
                                        message = "Clicked $item"
                                        visible = false
                                    }
                                    .padding(horizontal = 8.dp, vertical = 4.dp),
                            ) {
                                JLabel(item)
                            }
                        }
                        Box(Modifier.fillMaxWidth().height(1.dp).background(look.colors.border))
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .clickable {
                                    message = "Exit selected"
                                    visible = false
                                }
                                .padding(horizontal = 8.dp, vertical = 4.dp),
                        ) {
                            JLabel("Exit")
                        }
                    }
                }
                JLabel("content area", Modifier.align(Alignment.Center))
            }
        }
        OutputBox(message)
        HintText("The DropShadowPopupMenu equivalent wraps the popup in a shadowed panel; unchecking it removes the shadow.")
    }
}

// ---------------------------------------------------------------------------
// 35. DropcapLabel
// ---------------------------------------------------------------------------

@Composable
fun DropcapLabelTip() {
    val look = LocalSwingLookAndFeel.current
    val text = "This lesson provides an introduction to Graphical User Interface (GUI) " +
        "programming with Swing and the NetBeans IDE. The first letter is enlarged and " +
        "the remaining text flows beside it."
    var fontSize by remember { mutableIntStateOf(15) }
    ScrollableExample {
        DemoSection("A drop cap made from the first letter") {
            DemoRow {
                JLabel("font size: $fontSize")
                JSlider(fontSize, { fontSize = it.coerceIn(10, 24) }, Modifier.weight(1f), min = 10, max = 24)
            }
            Row(
                Modifier
                    .fillMaxWidth()
                    .background(Color(0xFFF7FAFC))
                    .border(8.dp, Color(0x6464C8C8))
                    .padding(8.dp),
            ) {
                BasicText(
                    "T",
                    style = TextStyle(
                        fontSize = (fontSize * 3.6).sp,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF222222),
                    ),
                )
                Spacer(Modifier.width(8.dp))
                BasicText(
                    text.drop(1),
                    style = TextStyle(fontSize = fontSize.sp, color = Color(0xFF222222), lineHeight = (fontSize + 4).sp),
                )
            }
        }
        OutputBox("Drop cap glyph: T, body size: ${fontSize}sp")
        HintText("The first glyph is scaled and drawn separately while the paragraph keeps normal line spacing.")
    }
}

// ---------------------------------------------------------------------------
// 36. DropdownTableComboBox
// ---------------------------------------------------------------------------

private data class g7PaperSize(val name: String, val width: Int, val height: Int)

@Composable
fun DropdownTableComboBoxTip() {
    val look = LocalSwingLookAndFeel.current
    val sizes = listOf(
        g7PaperSize("A5", 148, 210),
        g7PaperSize("A4", 210, 297),
        g7PaperSize("A3", 297, 420),
        g7PaperSize("Letter", 216, 279),
        g7PaperSize("Legal", 216, 356),
    )
    var selected by remember { mutableIntStateOf(1) }
    var expanded by remember { mutableStateOf(false) }
    ScrollableExample {
        DemoSection("A combo box whose dropdown is a table") {
            Box(Modifier.fillMaxWidth().height(220.dp)) {
                Row(
                    Modifier
                        .width(180.dp)
                        .height(26.dp)
                        .background(look.colors.fieldBackground)
                        .border(1.dp, look.colors.fieldBorder)
                        .clickable { expanded = !expanded }
                        .padding(horizontal = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    JLabel(sizes[selected].name, Modifier.weight(1f))
                    JLabel("▼", color = look.colors.disabledForeground)
                }
                if (expanded) {
                    Column(
                        Modifier
                            .padding(top = 28.dp)
                            .width(250.dp)
                            .background(look.colors.popupBackground)
                            .border(1.dp, look.colors.popupBorder),
                    ) {
                        Row(Modifier.fillMaxWidth().height(22.dp).background(look.colors.tableHeaderBackground)) {
                            listOf("A series", "width", "height").forEach { title ->
                                Box(Modifier.weight(1f).fillMaxHeight(), contentAlignment = Alignment.Center) {
                                    JLabel(title, color = look.colors.tableHeaderForeground, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                        sizes.forEachIndexed { index, size ->
                            Row(
                                Modifier
                                    .fillMaxWidth()
                                    .height(22.dp)
                                    .background(if (index == selected) look.colors.selectionBackground else look.colors.fieldBackground)
                                    .clickable {
                                        selected = index
                                        expanded = false
                                    },
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                listOf(size.name, size.width.toString(), size.height.toString()).forEach { value ->
                                    Box(Modifier.weight(1f)) {
                                        JLabel(
                                            value,
                                            color = if (index == selected) look.colors.selectionForeground else look.colors.fieldForeground,
                                            fontSize = 10.sp,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
            DemoRow {
                JLabel("width: ${sizes[selected].width}")
                JLabel("height: ${sizes[selected].height}")
            }
        }
        OutputBox("Selected paper: ${sizes[selected].name} (${sizes[selected].width} x ${sizes[selected].height})")
        HintText("The dropdown renders the same rows as the table model and the selected row updates both dimension fields.")
    }
}

// ---------------------------------------------------------------------------
// 37. DropdownTimepicker
// ---------------------------------------------------------------------------

@Composable
fun DropdownTimepickerTip() {
    val look = LocalSwingLookAndFeel.current
    var hour by remember { mutableIntStateOf(9) }
    var minute by remember { mutableIntStateOf(30) }
    var am by remember { mutableStateOf(true) }
    var expanded by remember { mutableStateOf(false) }
    val time = "${hour.toString().padStart(2, '0')}:${minute.toString().padStart(2, '0')} ${if (am) "AM" else "PM"}"
    ScrollableExample {
        DemoSection("Select an hour, minute and AM/PM") {
            Box(Modifier.fillMaxWidth().height(190.dp)) {
                Row(
                    Modifier
                        .width(180.dp)
                        .height(26.dp)
                        .background(look.colors.fieldBackground)
                        .border(1.dp, look.colors.fieldBorder)
                        .clickable { expanded = !expanded }
                        .padding(horizontal = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    JLabel(time, Modifier.weight(1f))
                    JLabel("▼", color = look.colors.disabledForeground)
                }
                if (expanded) {
                    Row(
                        Modifier
                            .padding(top = 28.dp)
                            .width(210.dp)
                            .height(140.dp)
                            .shadow(6.dp)
                            .background(look.colors.popupBackground)
                            .border(1.dp, look.colors.popupBorder)
                            .padding(4.dp),
                    ) {
                        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                            (1..12).forEach { value ->
                                Box(
                                    Modifier
                                        .fillMaxWidth()
                                        .background(if (value == hour) look.colors.selectionBackground else Color.Transparent)
                                        .clickable { hour = value }
                                        .padding(2.dp),
                                ) {
                                    JLabel(
                                        value.toString().padStart(2, '0'),
                                        color = if (value == hour) look.colors.selectionForeground else look.colors.foreground,
                                    )
                                }
                            }
                        }
                        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
                            listOf(0, 15, 30, 45).forEach { value ->
                                Box(
                                    Modifier
                                        .fillMaxWidth()
                                        .background(if (value == minute) look.colors.selectionBackground else Color.Transparent)
                                        .clickable { minute = value }
                                        .padding(2.dp),
                                ) {
                                    JLabel(
                                        value.toString().padStart(2, '0'),
                                        color = if (value == minute) look.colors.selectionForeground else look.colors.foreground,
                                    )
                                }
                            }
                        }
                        Column(Modifier.weight(1f)) {
                            listOf(true to "AM", false to "PM").forEach { entry ->
                                Box(
                                    Modifier
                                        .fillMaxWidth()
                                        .background(if (entry.first == am) look.colors.selectionBackground else Color.Transparent)
                                        .clickable {
                                            am = entry.first
                                            expanded = false
                                        }
                                        .padding(2.dp),
                                ) {
                                    JLabel(
                                        entry.second,
                                        color = if (entry.first == am) look.colors.selectionForeground else look.colors.foreground,
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
        OutputBox("Selected time: $time")
        HintText("The popup offers three columns; choosing AM or PM closes it, like the original time picker's final selection.")
    }
}

// ---------------------------------------------------------------------------
// 38. EaseInOut
// ---------------------------------------------------------------------------

@Composable
fun EaseInOutTip() {
    val look = LocalSwingLookAndFeel.current
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    val progress by animateFloatAsState(
        targetValue = if (hovered) 1f else 0f,
        animationSpec = tween(420),
        label = "caption-ease",
    )
    ScrollableExample {
        DemoSection("Hover the image to ease the caption in and out") {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(190.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color(0xFF263238))
                    .border(1.dp, look.colors.border)
                    .hoverable(interaction),
            ) {
                Canvas(Modifier.fillMaxSize()) {
                    drawRect(Color(0xFF37474F))
                    drawCircle(Color(0xFF546E7A), size.minDimension / 4f, Offset(size.width * 0.72f, size.height * 0.35f))
                    drawRect(Color(0xFF455A64), topLeft = Offset(0f, size.height * 0.68f), size = androidx.compose.ui.geometry.Size(size.width, size.height * 0.32f))
                }
                JLabel(
                    "Mini-size 86Key Japanese Keyboard",
                    Modifier.align(Alignment.TopStart).padding(10.dp),
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                )
                Column(
                    Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .offset { IntOffset(0, ((1f - progress) * 34.dp.toPx()).roundToInt()) }
                        .alpha(progress)
                        .background(Color.Black.copy(alpha = 0.62f))
                        .padding(8.dp),
                ) {
                    JLabel("Model No: DE-SK-86BK", color = Color.White, fontSize = 11.sp)
                    JLabel("SERIAL NO: 0000", color = Color.White, fontSize = 11.sp)
                }
            }
            JLabel(if (hovered) "hover: caption visible" else "not hovered: caption slides away")
        }
        HintText("The caption slides up and fades in with an ease-in-out curve; leaving the image reverses it.")
    }
}

// ---------------------------------------------------------------------------
// 39. EditColumnName
// ---------------------------------------------------------------------------

@Composable
fun EditColumnNameTip() {
    val look = LocalSwingLookAndFeel.current
    var headers by remember { mutableStateOf(listOf("AAA", "BBB", "CCC")) }
    var rows by remember {
        mutableStateOf(
            listOf(
                listOf("aaa", "eee", "fff"),
                listOf("bbb", "lll", "kk"),
                listOf("CCC", "g", "hh"),
                listOf("DDD", "ii", "j"),
            ),
        )
    }
    var editing by remember { mutableStateOf<Int?>(null) }
    var draft by remember { mutableStateOf("") }
    var message by remember { mutableStateOf("Click a column header to rename it.") }
    ScrollableExample {
        DemoSection("Click a header to edit its name") {
            Column(Modifier.border(1.dp, look.colors.border)) {
                Row(Modifier.fillMaxWidth().height(34.dp).background(look.colors.tableHeaderBackground)) {
                    headers.forEachIndexed { index, header ->
                        Box(
                            Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .clickable {
                                    editing = index
                                    draft = header
                                }
                                .padding(2.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            if (editing == index) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    JTextField(draft, { draft = it }, Modifier.weight(1f))
                                    JButton("OK", {
                                        val value = draft.trim()
                                        if (value.isNotEmpty()) {
                                            headers = headers.toMutableList().also { it[index] = value }
                                            message = "Column ${index + 1} renamed to \"$value\""
                                        }
                                        editing = null
                                    }, minWidth = 34.dp)
                                }
                            } else {
                                JLabel(header, color = look.colors.tableHeaderForeground, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
                rows.forEach { row ->
                    Row(Modifier.fillMaxWidth().height(24.dp).background(look.colors.fieldBackground)) {
                        row.forEach { value ->
                            Box(Modifier.weight(1f).fillMaxHeight().padding(horizontal = 4.dp), contentAlignment = Alignment.CenterStart) {
                                JLabel(value, color = look.colors.fieldForeground)
                            }
                        }
                    }
                }
            }
            DemoRow {
                JLabel("Editing: ${editing?.let { headers.getOrNull(it) } ?: "(none)"}")
                JButton("Reset names", {
                    headers = listOf("AAA", "BBB", "CCC")
                    editing = null
                })
            }
        }
        OutputBox("headers: ${headers.joinToString()} | $message")
        HintText("Renaming a header swaps the header cell for a text field and applies the value to the table model.")
    }
}

// ---------------------------------------------------------------------------
// 40. EditInternalFrameTitle
// ---------------------------------------------------------------------------

private data class g7Frame(val title: String, val x: Float, val y: Float)

@Composable
fun EditInternalFrameTitleTip() {
    val look = LocalSwingLookAndFeel.current
    var frames by remember {
        mutableStateOf(
            listOf(
                g7Frame("title #1", 12f, 16f),
                g7Frame("title #0", 70f, 60f),
            ),
        )
    }
    var editing by remember { mutableStateOf<Int?>(null) }
    var draft by remember { mutableStateOf("") }
    var counter by remember { mutableIntStateOf(2) }
    var message by remember { mutableStateOf("Double-click a frame title to edit it.") }
    ScrollableExample {
        DemoSection("Edit internal frame titles in place") {
            DemoRow {
                JButton("add", {
                    frames = frames + g7Frame("#$counter", 20f + counter * 26f, 120f)
                    counter++
                })
                JLabel("Double-click a title bar to rename the frame.")
            }
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(240.dp)
                    .background(look.colors.desktopBackground)
                    .border(1.dp, look.colors.border),
            ) {
                frames.forEachIndexed { index, frame ->
                    Column(
                        Modifier
                            .width(190.dp)
                            .offset { IntOffset(frame.x.roundToInt(), frame.y.roundToInt()) }
                            .border(1.dp, look.colors.windowBorder)
                            .background(look.colors.panelBackground),
                    ) {
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .height(26.dp)
                                .background(look.colors.titleBarBackground),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            if (editing == index) {
                                JTextField(draft, { draft = it }, Modifier.weight(1f))
                                JButton("OK", {
                                    val value = draft.trim()
                                    if (value.isNotEmpty()) {
                                        frames = frames.toMutableList().also { it[index] = frame.copy(title = value) }
                                        message = "Frame ${index + 1} renamed to \"$value\""
                                    }
                                    editing = null
                                }, minWidth = 34.dp)
                            } else {
                                Box(
                                    Modifier
                                        .weight(1f)
                                        .fillMaxHeight()
                                        .pointerInput(index) {
                                            detectTapGestures(
                                                onDoubleTap = {
                                                    editing = index
                                                    draft = frames.getOrNull(index)?.title.orEmpty()
                                                },
                                            )
                                        }
                                        .pointerInput(index) {
                                            detectDragGestures { change, drag ->
                                                change.consume()
                                                val current = frames.getOrNull(index) ?: return@detectDragGestures
                                                frames = frames.toMutableList().also {
                                                    it[index] = current.copy(x = current.x + drag.x, y = current.y + drag.y)
                                                }
                                            }
                                        }
                                        .padding(start = 6.dp),
                                    contentAlignment = Alignment.CenterStart,
                                ) {
                                    JLabel(frame.title, color = look.colors.titleBarForeground)
                                }
                            }
                        }
                        Box(
                            Modifier.fillMaxWidth().height(52.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            JLabel("frame ${index + 1}")
                        }
                    }
                }
            }
        }
        OutputBox("${frames.size} frames; $message")
        HintText("Double-clicking the title swaps it for an editor; the OK button commits the new title to the frame model.")
    }
}
