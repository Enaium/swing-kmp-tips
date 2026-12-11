package cn.enaium.swing.tips.examples

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Outline
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.Placeable
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import cn.enaium.swing.SwingBorder
import cn.enaium.swing.components.JButton
import cn.enaium.swing.components.JComboBox
import cn.enaium.swing.components.JLabel
import cn.enaium.swing.components.JPanel
import cn.enaium.swing.components.JSlider
import cn.enaium.swing.theme.LocalSwingLookAndFeel
import cn.enaium.swing.tips.gallery.DemoRow
import cn.enaium.swing.tips.gallery.DemoSection
import cn.enaium.swing.tips.gallery.HintText
import cn.enaium.swing.tips.gallery.OutputBox
import cn.enaium.swing.tips.gallery.ScrollableExample
import kotlin.math.PI
import kotlin.math.roundToInt
import kotlin.math.sin

/** A small themed cell used by the grid and brick demos. */
@Composable
private fun GridCell(
    text: String,
    modifier: Modifier = Modifier,
    background: Color = LocalSwingLookAndFeel.current.colors.controlBackground,
) {
    JPanel(
        modifier = modifier,
        background = background,
        border = SwingBorder.Line(LocalSwingLookAndFeel.current.colors.border),
    ) {
        JLabel(
            text = text,
            modifier = Modifier.align(Alignment.Center),
            color = LocalSwingLookAndFeel.current.colors.foreground,
            fontSize = 10.sp,
        )
    }
}

@Composable
fun GridBagLayoutTip() {
    var gap by remember { mutableIntStateOf(8) }
    var weight by remember { mutableIntStateOf(2) }
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("GridBag layout") {
            DemoRow {
                JLabel("Gap: ${gap}dp", Modifier.width(84.dp))
                JSlider(gap, { gap = it }, Modifier.width(160.dp), min = 0, max = 20)
                JLabel("Weight: $weight", Modifier.width(88.dp))
                JSlider(weight, { weight = it }, Modifier.width(140.dp), min = 1, max = 4)
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(look.colors.fieldBackground)
                    .padding(gap.dp),
                verticalArrangement = Arrangement.spacedBy(gap.dp),
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(gap.dp),
                ) {
                    GridCell("0,0  weight $weight", Modifier.weight(weight.toFloat()).height(38.dp))
                    GridCell("1,0  weight 1", Modifier.weight(1f).height(38.dp))
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(gap.dp),
                ) {
                    GridCell("wide cell 0,1", Modifier.weight(2f).height(38.dp))
                    GridCell("1,1", Modifier.weight(1f).height(38.dp))
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(gap.dp),
                ) {
                    GridCell("0,2", Modifier.weight(1f).height(38.dp))
                    GridCell("1,2  weight $weight", Modifier.weight(weight.toFloat()).height(38.dp))
                    GridCell("2,2", Modifier.weight(1f).height(38.dp))
                }
            }
            HintText("GridBag weights distribute the extra width between cells; the gap stands in for the grid's insets.")
        }
    }
}

@Composable
private fun ParallelCell(text: String, width: Dp, height: Dp, color: Color) {
    val look = LocalSwingLookAndFeel.current
    JPanel(
        modifier = Modifier.width(width).height(height),
        background = color.copy(alpha = 0.30f),
        border = SwingBorder.Line(color),
    ) {
        JLabel(text, Modifier.align(Alignment.Center), color = look.colors.foreground)
    }
}

@Composable
fun GroupLayoutTip() {
    var gap by remember { mutableIntStateOf(10) }
    var alignmentIndex by remember { mutableIntStateOf(1) }
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("GroupLayout groups") {
            DemoRow {
                JComboBox(
                    items = listOf("start", "center", "end"),
                    selectedIndex = alignmentIndex,
                    onSelectedIndexChange = { alignmentIndex = it },
                    modifier = Modifier.width(120.dp),
                )
                JLabel("Gap: ${gap}dp", Modifier.width(80.dp))
                JSlider(gap, { gap = it }, Modifier.width(180.dp), min = 0, max = 24)
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(look.colors.fieldBackground)
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(gap.dp),
            ) {
                JLabel("Sequential group", fontSize = 11.sp)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(gap.dp),
                    verticalAlignment = when (alignmentIndex) {
                        0 -> Alignment.Top
                        2 -> Alignment.Bottom
                        else -> Alignment.CenterVertically
                    },
                ) {
                    ParallelCell("A", 100.dp, 42.dp, look.colors.accent)
                    ParallelCell("B", 100.dp, 62.dp, look.colors.info)
                    ParallelCell("C", 100.dp, 50.dp, look.colors.success)
                }
                JLabel("Parallel group", fontSize = 11.sp)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(gap.dp),
                ) {
                    repeat(3) { index ->
                        GridCell(
                            "P$index",
                            Modifier.weight(1f).height(32.dp),
                            if (index == 1) look.colors.controlHighlight else look.colors.controlBackground,
                        )
                    }
                }
            }
            HintText("The combo box changes the parallel group's cross-axis alignment; the slider sizes the sequential gap.")
        }
    }
}

@Composable
fun BrickLayoutTip() {
    var brickWidth by remember { mutableIntStateOf(52) }
    var gap by remember { mutableIntStateOf(6) }
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("Brick layout") {
            DemoRow {
                JLabel("Width: ${brickWidth}dp", Modifier.width(100.dp))
                JSlider(brickWidth, { brickWidth = it }, Modifier.width(150.dp), min = 40, max = 60)
                JLabel("Gap: ${gap}dp", Modifier.width(76.dp))
                JSlider(gap, { gap = it }, Modifier.width(140.dp), min = 0, max = 16)
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(look.colors.fieldBackground)
                    .padding(10.dp),
                verticalArrangement = Arrangement.spacedBy(gap.dp),
            ) {
                repeat(4) { rowIndex ->
                    val offset = rowIndex % 2 == 1
                    Row(horizontalArrangement = Arrangement.spacedBy(gap.dp)) {
                        if (offset) Spacer(Modifier.width((brickWidth / 2).dp))
                        repeat(if (offset) 4 else 5) { columnIndex ->
                            val highlighted = (rowIndex + columnIndex) % 3 == 0
                            GridCell(
                                text = "$rowIndex:$columnIndex",
                                modifier = Modifier.width(brickWidth.dp).height(26.dp),
                                background = if (highlighted) {
                                    look.colors.accent.copy(alpha = 0.28f)
                                } else {
                                    look.colors.controlBackground
                                },
                            )
                        }
                    }
                }
            }
            HintText("Odd rows shift by half a brick, so the courses interlock while the width and gap stay adjustable.")
        }
    }
}

@Composable
fun CenterLayoutTip() {
    var percent by remember { mutableIntStateOf(60) }
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("Center layout") {
            DemoRow {
                JLabel("Center size: ${percent}%", Modifier.width(140.dp))
                JSlider(percent, { percent = it }, Modifier.width(220.dp), min = 20, max = 100)
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .background(look.colors.fieldBackground),
                contentAlignment = Alignment.Center,
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(percent / 100f)
                        .fillMaxHeight(percent / 100f)
                        .background(look.colors.accent.copy(alpha = 0.22f))
                        .border(1.dp, look.colors.accent),
                    contentAlignment = Alignment.Center,
                ) {
                    JLabel("$percent%", fontSize = 16.sp)
                }
            }
            HintText("CenterLayout keeps its single child at the preferred size and centres it on both axes.")
        }
    }
}

@Composable
fun CarouselCardLayoutTip() {
    var selected by remember { mutableIntStateOf(0) }
    val look = LocalSwingLookAndFeel.current
    val titles = listOf("One", "Two", "Three", "Four", "Five", "Six")
    ScrollableExample {
        DemoSection("Carousel cards") {
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                titles.forEachIndexed { index, title ->
                    val active = index == selected
                    JPanel(
                        modifier = Modifier
                            .width(112.dp)
                            .height(92.dp)
                            .clickable { selected = index },
                        background = if (active) look.colors.selectionBackground else look.colors.controlBackground,
                        border = SwingBorder.Line(if (active) look.colors.accent else look.colors.border),
                    ) {
                        Column(
                            modifier = Modifier.fillMaxSize().padding(8.dp),
                            verticalArrangement = Arrangement.Center,
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            JLabel(
                                text = title,
                                color = if (active) look.colors.selectionForeground else look.colors.foreground,
                            )
                            JLabel(
                                text = "${index + 1}",
                                color = if (active) look.colors.selectionForeground else look.colors.disabledForeground,
                                fontSize = 22.sp,
                            )
                        }
                    }
                }
            }
            DemoRow {
                JButton("Prev", { selected = (selected - 1 + titles.size) % titles.size })
                JButton("Next", { selected = (selected + 1) % titles.size })
                JLabel("Card ${selected + 1} of ${titles.size}")
            }
            HintText("Cards share one horizontal track; click a card or use Prev/Next to change the highlighted card.")
        }
    }
}

@Composable
private fun CurveLayout(
    curve: Int,
    items: List<Pair<Color, String>>,
    modifier: Modifier = Modifier,
) {
    val liftPx = with(LocalDensity.current) { curve.dp.roundToPx() }
    Layout(
        modifier = modifier,
        content = {
            items.forEach { (color, label) ->
                Box(
                    modifier = Modifier.size(56.dp).background(color),
                    contentAlignment = Alignment.Center,
                ) {
                    JLabel(label, color = Color.White, fontSize = 10.sp)
                }
            }
        },
    ) { measurables, constraints ->
        val placeables = measurables.map { it.measure(Constraints()) }
        val width = constraints.maxWidth
        val height = if (constraints.hasBoundedHeight) {
            constraints.maxHeight
        } else {
            placeables.maxOfOrNull { it.height } ?: 0
        }
        val step = if (placeables.isEmpty()) 0f else width.toFloat() / placeables.size
        layout(width, height) {
            placeables.forEachIndexed { index, placeable ->
                val t = if (placeables.size <= 1) 0.5f else index.toFloat() / (placeables.size - 1)
                val lift = (sin(t * PI).toFloat() * liftPx).roundToInt()
                val x = (step * index + (step - placeable.width) / 2f).roundToInt()
                val y = (height - placeable.height - lift).coerceAtLeast(0)
                placeable.placeRelative(x, y)
            }
        }
    }
}

@Composable
fun CurveLayoutTip() {
    var curve by remember { mutableIntStateOf(36) }
    val look = LocalSwingLookAndFeel.current
    val items = listOf(
        look.colors.accent to "A",
        look.colors.info to "B",
        look.colors.success to "C",
        look.colors.warning to "D",
        look.colors.error to "E",
    )
    ScrollableExample {
        DemoSection("Curve layout") {
            DemoRow {
                JLabel("Curvature: ${curve}dp", Modifier.width(120.dp))
                JSlider(curve, { curve = it }, Modifier.width(220.dp), min = 0, max = 70)
            }
            CurveLayout(
                curve = curve,
                items = items,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .background(look.colors.fieldBackground),
            )
            HintText("Each card is measured, then placed on a sine curve whose amplitude follows the slider.")
        }
    }
}

private object HexagonShape : Shape {
    override fun createOutline(size: Size, layoutDirection: LayoutDirection, density: Density): Outline {
        val path = Path().apply {
            moveTo(size.width * 0.25f, 0f)
            lineTo(size.width * 0.75f, 0f)
            lineTo(size.width, size.height * 0.5f)
            lineTo(size.width * 0.75f, size.height)
            lineTo(size.width * 0.25f, size.height)
            lineTo(0f, size.height * 0.5f)
            close()
        }
        return Outline.Generic(path)
    }
}

@Composable
fun HoneycombHexagonLayoutTip() {
    var cellSize by remember { mutableIntStateOf(46) }
    var selected by remember { mutableIntStateOf(0) }
    val look = LocalSwingLookAndFeel.current
    val palette = listOf(look.colors.accent, look.colors.info, look.colors.success, look.colors.warning)
    val rowSizes = listOf(4, 4, 2)
    ScrollableExample {
        DemoSection("Honeycomb hexagon layout") {
            DemoRow {
                JLabel("Cell: ${cellSize}dp", Modifier.width(96.dp))
                JSlider(cellSize, { cellSize = it }, Modifier.width(210.dp), min = 34, max = 54)
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(look.colors.fieldBackground)
                    .padding(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(3.dp),
            ) {
                rowSizes.forEachIndexed { rowIndex, count ->
                    val start = rowSizes.take(rowIndex).sum()
                    Row(
                        modifier = Modifier.offset(x = if (rowIndex % 2 == 0) 0.dp else (cellSize / 2).dp),
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        repeat(count) { columnIndex ->
                            val index = start + columnIndex
                            val active = index == selected
                            Box(
                                modifier = Modifier
                                    .size(cellSize.dp)
                                    .clip(HexagonShape)
                                    .background(if (active) look.colors.foreground else palette[index % palette.size])
                                    .border(1.dp, look.colors.border, HexagonShape)
                                    .clickable { selected = index },
                                contentAlignment = Alignment.Center,
                            ) {
                                JLabel(
                                    text = "${index + 1}",
                                    color = if (active) look.colors.background else Color.White,
                                    fontSize = 11.sp,
                                )
                            }
                        }
                    }
                }
            }
            OutputBox("Selected hexagon: ${selected + 1}")
            HintText("Hexagons are clipped with a custom Shape; alternate rows shift by half a cell to interlock.")
        }
    }
}

@Composable
private fun MasonryGrid(
    columns: Int,
    gap: Dp,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    Layout(content = content, modifier = modifier) { measurables, constraints ->
        val gapPx = gap.roundToPx()
        val columnCount = columns.coerceAtLeast(1)
        val columnWidth = ((constraints.maxWidth - gapPx * (columnCount - 1)) / columnCount).coerceAtLeast(1)
        val columnHeights = IntArray(columnCount)
        val placements = ArrayList<Triple<Placeable, Int, Int>>(measurables.size)
        measurables.forEach { measurable ->
            val placeable = measurable.measure(Constraints.fixedWidth(columnWidth))
            val shortest = columnHeights.indices.minByOrNull { columnHeights[it] } ?: 0
            placements.add(Triple(placeable, shortest * (columnWidth + gapPx), columnHeights[shortest]))
            columnHeights[shortest] += placeable.height + gapPx
        }
        val contentHeight = (columnHeights.maxOrNull()?.minus(gapPx) ?: 0).coerceAtLeast(0)
        layout(constraints.maxWidth, contentHeight) {
            placements.forEach { (placeable, x, y) -> placeable.placeRelative(x, y) }
        }
    }
}

@Composable
fun MasonryLayoutTip() {
    var columns by remember { mutableIntStateOf(3) }
    val look = LocalSwingLookAndFeel.current
    val heights = listOf(64, 96, 52, 84, 112, 70, 90, 60)
    ScrollableExample {
        DemoSection("Masonry layout") {
            DemoRow {
                JLabel("Columns: $columns", Modifier.width(100.dp))
                JSlider(columns, { columns = it }, Modifier.width(190.dp), min = 2, max = 4)
            }
            MasonryGrid(
                columns = columns,
                gap = 8.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(look.colors.fieldBackground)
                    .padding(8.dp),
            ) {
                heights.forEachIndexed { index, height ->
                    JPanel(
                        modifier = Modifier.fillMaxWidth().height(height.dp),
                        background = if (index % 2 == 0) {
                            look.colors.controlBackground
                        } else {
                            look.colors.alternateRowBackground
                        },
                        border = SwingBorder.Line(look.colors.border),
                    ) {
                        JLabel(
                            text = "${index + 1}",
                            modifier = Modifier.align(Alignment.Center),
                            fontSize = 14.sp,
                        )
                    }
                }
            }
            HintText("Children are packed into the shortest column, so changing the column count reflows the variable-height cards.")
        }
    }
}

@Composable
private fun WrapLayout(
    gap: Dp,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit,
) {
    val gapPx = with(LocalDensity.current) { gap.roundToPx() }
    Layout(content = content, modifier = modifier) { measurables, constraints ->
        val maxWidth = constraints.maxWidth
        val placeables = measurables.map { it.measure(Constraints()) }
        val placements = ArrayList<Triple<Placeable, Int, Int>>(placeables.size)
        var x = 0
        var y = 0
        var lineHeight = 0
        placeables.forEach { placeable ->
            if (x > 0 && x + placeable.width > maxWidth) {
                x = 0
                y += lineHeight + gapPx
                lineHeight = 0
            }
            placements.add(Triple(placeable, x, y))
            x += placeable.width + gapPx
            lineHeight = maxOf(lineHeight, placeable.height)
        }
        val totalHeight = if (placeables.isEmpty()) 0 else y + lineHeight
        layout(maxWidth, totalHeight) {
            placements.forEach { (placeable, px, py) -> placeable.placeRelative(px, py) }
        }
    }
}

@Composable
fun DynamicLayoutTip() {
    val items = remember { mutableStateListOf("Alpha", "Beta", "Gamma") }
    var nextIndex by remember { mutableIntStateOf(4) }
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("Dynamic layout") {
            DemoRow {
                JButton(
                    text = "Add",
                    onClick = {
                        if (items.size < 12) {
                            items.add("Item $nextIndex")
                            nextIndex += 1
                        }
                    },
                    enabled = items.size < 12,
                )
                JButton(
                    text = "Remove",
                    onClick = { if (items.isNotEmpty()) items.removeAt(items.lastIndex) },
                    enabled = items.isNotEmpty(),
                )
                JButton(
                    text = "Reset",
                    onClick = {
                        items.clear()
                        items.addAll(listOf("Alpha", "Beta", "Gamma"))
                        nextIndex = 4
                    },
                )
                JLabel("${items.size} children")
            }
            WrapLayout(
                gap = 6.dp,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(look.colors.fieldBackground)
                    .padding(8.dp),
            ) {
                items.forEachIndexed { index, label ->
                    JPanel(
                        background = if (index % 2 == 0) {
                            look.colors.controlBackground
                        } else {
                            look.colors.controlHighlight
                        },
                        border = SwingBorder.Line(look.colors.border),
                    ) {
                        JLabel(
                            text = label,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                            fontSize = 11.sp,
                        )
                    }
                }
            }
            HintText("The custom wrap layout measures whatever children exist, so Add/Remove reflows them immediately.")
        }
    }
}

@Composable
private fun OverlayCard(
    title: String,
    offsetX: Int,
    offsetY: Int,
    selected: Boolean,
    color: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
) {
    val look = LocalSwingLookAndFeel.current
    JPanel(
        modifier = modifier
            .size(170.dp, 100.dp)
            .offset(x = offsetX.dp, y = offsetY.dp)
            .zIndex(if (selected) 1f else 0f)
            .clickable(onClick = onClick),
        background = if (selected) color else look.colors.controlBackground,
        border = SwingBorder.Line(if (selected) look.colors.accent else look.colors.border),
    ) {
        JLabel(
            text = title,
            modifier = Modifier.align(Alignment.Center),
            color = if (selected) Color.White else look.colors.foreground,
        )
    }
}

@Composable
fun OverlayCardLayoutTip() {
    var alignmentIndex by remember { mutableIntStateOf(2) }
    var fan by remember { mutableIntStateOf(16) }
    var selected by remember { mutableIntStateOf(2) }
    val look = LocalSwingLookAndFeel.current
    val positions = listOf("top-left", "top-right", "center", "bottom-left", "bottom-right")
    val alignments = listOf(
        Alignment.TopStart,
        Alignment.TopEnd,
        Alignment.Center,
        Alignment.BottomStart,
        Alignment.BottomEnd,
    )
    val spread = fan / 2
    val xDirection = if (alignmentIndex == 1 || alignmentIndex == 4) -1 else 1
    val yDirection = if (alignmentIndex >= 3) -1 else 1
    val centered = alignmentIndex == 2
    fun offsetFor(index: Int): Pair<Int, Int> {
        if (centered) {
            val value = (index - 1) * spread
            return value to value
        }
        val value = index * spread
        return value * xDirection to value * yDirection
    }
    val backOffset = offsetFor(0)
    val middleOffset = offsetFor(1)
    val frontOffset = offsetFor(2)
    ScrollableExample {
        DemoSection("Overlay card layout") {
            DemoRow {
                JComboBox(
                    items = positions,
                    selectedIndex = alignmentIndex,
                    onSelectedIndexChange = { alignmentIndex = it },
                    modifier = Modifier.width(130.dp),
                )
                JLabel("Fan: ${fan}dp", Modifier.width(76.dp))
                JSlider(fan, { fan = it }, Modifier.width(160.dp), min = 0, max = 40)
            }
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(230.dp)
                    .background(look.colors.fieldBackground),
                contentAlignment = alignments[alignmentIndex],
            ) {
                OverlayCard(
                    title = "Back",
                    offsetX = backOffset.first,
                    offsetY = backOffset.second,
                    selected = selected == 0,
                    color = look.colors.warning,
                    onClick = { selected = 0 },
                )
                OverlayCard(
                    title = "Middle",
                    offsetX = middleOffset.first,
                    offsetY = middleOffset.second,
                    selected = selected == 1,
                    color = look.colors.info,
                    onClick = { selected = 1 },
                )
                OverlayCard(
                    title = "Front",
                    offsetX = frontOffset.first,
                    offsetY = frontOffset.second,
                    selected = selected == 2,
                    color = look.colors.accent,
                    onClick = { selected = 2 },
                )
            }
            OutputBox("Top card: ${listOf("Back", "Middle", "Front")[selected]}")
            HintText("The combo box anchors the whole stack; the slider fans the cards apart and clicking one brings it to the front.")
        }
    }
}
