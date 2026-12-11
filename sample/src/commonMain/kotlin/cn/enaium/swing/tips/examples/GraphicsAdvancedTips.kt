package cn.enaium.swing.tips.examples

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.State
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cn.enaium.swing.SwingOrientation
import cn.enaium.swing.components.Icon
import cn.enaium.swing.components.JButton
import cn.enaium.swing.components.JLabel
import cn.enaium.swing.components.JProgressBar
import cn.enaium.swing.components.JScrollPane
import cn.enaium.swing.components.JSeparator
import cn.enaium.swing.components.JSlider
import cn.enaium.swing.components.JSplitPane
import cn.enaium.swing.components.JTree
import cn.enaium.swing.components.JTreeNode
import cn.enaium.swing.theme.LocalSwingLookAndFeel
import cn.enaium.swing.tips.gallery.DemoRow
import cn.enaium.swing.tips.gallery.DemoSection
import cn.enaium.swing.tips.gallery.HintText
import cn.enaium.swing.tips.gallery.OutputBox
import cn.enaium.swing.tips.gallery.ScrollableExample
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun AnimatedCursorTip() {
    val look = LocalSwingLookAndFeel.current
    var target by remember { mutableStateOf(Offset(0.5f, 0.5f)) }
    var style by remember { mutableIntStateOf(0) }
    val x by animateFloatAsState(
        targetValue = target.x,
        animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMediumLow),
        label = "cursor-x",
    )
    val y by animateFloatAsState(
        targetValue = target.y,
        animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessMediumLow),
        label = "cursor-y",
    )
    val transition = rememberInfiniteTransition(label = "cursor-pulse")
    val pulse by transition.animateFloat(
        initialValue = 0.55f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(800, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "cursor-pulse-value",
    )
    ScrollableExample {
        DemoSection("Animated cursor") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(look.colors.fieldBackground)
                    .pointerInput(Unit) {
                        awaitPointerEventScope {
                            while (true) {
                                val event = awaitPointerEvent()
                                val change = event.changes.firstOrNull() ?: continue
                                target = Offset(
                                    (change.position.x / size.width.toFloat()).coerceIn(0f, 1f),
                                    (change.position.y / size.height.toFloat()).coerceIn(0f, 1f),
                                )
                            }
                        }
                    },
            ) {
                Canvas(Modifier.fillMaxSize()) {
                    val step = 28.dp.toPx()
                    var gx = step / 2f
                    while (gx < size.width) {
                        var gy = step / 2f
                        while (gy < size.height) {
                            drawCircle(look.colors.border.copy(alpha = 0.3f), 1.dp.toPx(), Offset(gx, gy))
                            gy += step
                        }
                        gx += step
                    }
                    val position = Offset(x * size.width, y * size.height)
                    val accent = look.colors.accent
                    when (style) {
                        0 -> {
                            drawCircle(accent.copy(alpha = 0.22f * pulse), 15.dp.toPx(), position)
                            drawCircle(accent, 5.dp.toPx(), position)
                            drawCircle(Color.White, 2.dp.toPx(), position)
                        }

                        1 -> {
                            drawCircle(accent.copy(alpha = 0.18f * pulse), 17.dp.toPx(), position)
                            drawLine(
                                accent,
                                position - Offset(12.dp.toPx(), 0f),
                                position + Offset(12.dp.toPx(), 0f),
                                2.dp.toPx(),
                                StrokeCap.Round,
                            )
                            drawLine(
                                accent,
                                position - Offset(0f, 12.dp.toPx()),
                                position + Offset(0f, 12.dp.toPx()),
                                2.dp.toPx(),
                                StrokeCap.Round,
                            )
                            drawCircle(accent, 3.dp.toPx(), position)
                        }

                        else -> {
                            drawCircle(accent.copy(alpha = 0.16f * pulse), 19.dp.toPx(), position)
                            drawCircle(accent, 13.dp.toPx(), position, style = Stroke(1.5.dp.toPx()))
                            drawCircle(accent, 4.dp.toPx(), position)
                        }
                    }
                }
                JLabel(
                    text = "Move the pointer inside this panel",
                    modifier = Modifier.padding(8.dp),
                    color = look.colors.disabledForeground,
                    fontSize = 11.sp,
                )
            }
            DemoRow {
                JButton("Dot", { style = 0 })
                JButton("Crosshair", { style = 1 })
                JButton("Ring", { style = 2 })
                JLabel("Cursor: ${when (style) { 0 -> "dot"; 1 -> "crosshair"; else -> "ring" }}")
            }
            HintText("Swing swaps native cursor images; here the pointer position feeds a spring-smoothed Canvas cursor.")
        }
    }
}

private class PulsingNodeIcon(
    private val phase: State<Float>,
    private val fill: Color,
    private val ring: Color,
) : Painter() {
    override val intrinsicSize: Size = Size(16f, 16f)

    override fun DrawScope.onDraw() {
        val p = phase.value
        val center = Offset(size.width / 2f, size.height / 2f)
        val radius = size.minDimension * (0.27f + 0.06f * p)
        drawCircle(fill.copy(alpha = 0.18f + 0.22f * p), radius * 1.7f, center)
        drawCircle(fill, radius, center)
        drawCircle(ring, radius, center, style = Stroke(1.2.dp.toPx()))
    }
}

private fun flattenTreeNodes(node: JTreeNode): Set<JTreeNode> = buildSet {
    add(node)
    node.children.forEach { addAll(flattenTreeNodes(it)) }
}

@Composable
fun AnimatedTreeNodeTip() {
    val look = LocalSwingLookAndFeel.current
    val transition = rememberInfiniteTransition(label = "tree-node-pulse")
    val phase = transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(900, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "tree-node-phase",
    )
    val root = remember(look, phase) {
        val branchIcon = PulsingNodeIcon(phase, look.colors.selectionBackground, look.colors.selectionBackground)
        val leafIcon = PulsingNodeIcon(phase, look.colors.success, look.colors.success)
        JTreeNode(
            label = "Animated tree",
            icon = branchIcon,
            children = listOf(
                JTreeNode(
                    label = "Branch A",
                    icon = branchIcon,
                    children = listOf(
                        JTreeNode("Leaf A1", icon = leafIcon),
                        JTreeNode("Leaf A2", icon = leafIcon),
                    ),
                ),
                JTreeNode(
                    label = "Branch B",
                    icon = branchIcon,
                    children = listOf(JTreeNode("Leaf B1", icon = leafIcon)),
                ),
            ),
        )
    }
    val allNodes = remember(root) { flattenTreeNodes(root) }
    var expanded by remember(root) { mutableStateOf(setOf(root)) }
    var selected by remember(root) { mutableStateOf<JTreeNode?>(null) }
    ScrollableExample {
        DemoSection("Animated tree node icons") {
            DemoRow {
                JButton("Expand all", { expanded = allNodes })
                JButton("Collapse", { expanded = setOf(root) })
                JButton("Select leaf", {
                    selected = allNodes.lastOrNull { it.children.isEmpty() }
                })
            }
            JScrollPane(Modifier.fillMaxWidth().height(210.dp), border = null) {
                JTree(
                    root = root,
                    selected = selected,
                    onSelectionChange = { selected = it },
                    expandedNodes = expanded,
                    onExpandedChange = { expanded = it },
                )
            }
            HintText("Node icons are Painters reading an infinite transition, so the tree model stays untouched.")
        }
        OutputBox("Selected: ${selected?.label ?: "(none)"} • Expanded: ${expanded.size}")
    }
}

private class SpinningStarIcon(
    private val phase: State<Float>,
    private val fill: Color,
) : Painter() {
    override val intrinsicSize: Size = Size(18f, 18f)

    override fun DrawScope.onDraw() {
        val p = phase.value
        val center = Offset(size.width / 2f, size.height / 2f)
        drawCircle(fill.copy(alpha = 0.16f), size.minDimension * 0.5f, center)
        rotate(degrees = p * 360f, pivot = center) {
            val outer = size.minDimension * 0.46f
            val inner = outer * 0.44f
            val star = Path()
            repeat(10) { index ->
                val angle = (-90f + index * 36f) * PI.toFloat() / 180f
                val radius = if (index % 2 == 0) outer else inner
                val point = Offset(center.x + cos(angle) * radius, center.y + sin(angle) * radius)
                if (index == 0) star.moveTo(point.x, point.y) else star.lineTo(point.x, point.y)
            }
            star.close()
            drawPath(star, fill)
            drawPath(star, Color.White.copy(alpha = 0.35f), style = Stroke(size.minDimension * 0.04f))
        }
    }
}

@Composable
fun AnimeIconTip() {
    val look = LocalSwingLookAndFeel.current
    val transition = rememberInfiniteTransition(label = "anime-icon")
    val phase = transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1600, easing = LinearEasing), RepeatMode.Restart),
        label = "anime-icon-phase",
    )
    var paletteIndex by remember { mutableIntStateOf(0) }
    var clicks by remember { mutableIntStateOf(0) }
    val palettes = listOf(look.colors.accent, look.colors.success, look.colors.warning, look.colors.error)
    val icon = remember(phase, paletteIndex, look) {
        SpinningStarIcon(phase, palettes[paletteIndex])
    }
    ScrollableExample {
        DemoSection("Anime icon") {
            DemoRow {
                JButton(
                    text = {
                        Icon(painter = icon, modifier = Modifier.size(20.dp))
                        JLabel("Anime")
                    },
                    onClick = {
                        clicks += 1
                        paletteIndex = (paletteIndex + 1) % palettes.size
                    },
                )
                Image(painter = icon, contentDescription = null, modifier = Modifier.size(64.dp))
                JLabel("Clicks: $clicks")
            }
            HintText("A custom Painter renders the spinning star; JButton and Image accept it at any size.")
        }
    }
}

private class GradientBadgeIcon(
    private val start: Color,
    private val end: Color,
) : Painter() {
    override val intrinsicSize: Size = Size(18f, 18f)

    override fun DrawScope.onDraw() {
        drawRoundRect(
            brush = Brush.linearGradient(
                colors = listOf(start, end),
                start = Offset.Zero,
                end = Offset(size.width, size.height),
            ),
            cornerRadius = CornerRadius(size.minDimension * 0.25f),
        )
        val check = Path().apply {
            moveTo(size.width * 0.24f, size.height * 0.52f)
            lineTo(size.width * 0.44f, size.height * 0.72f)
            lineTo(size.width * 0.78f, size.height * 0.30f)
        }
        drawPath(
            path = check,
            color = Color.White,
            style = Stroke(width = size.minDimension * 0.12f, cap = StrokeCap.Round),
        )
    }
}

@Composable
fun BackgroundButtonIconTip() {
    val look = LocalSwingLookAndFeel.current
    var warm by remember { mutableStateOf(true) }
    var downloads by remember { mutableIntStateOf(0) }
    val icon = remember(warm, look) {
        if (warm) {
            GradientBadgeIcon(look.colors.accent, look.colors.success)
        } else {
            GradientBadgeIcon(look.colors.warning, look.colors.error)
        }
    }
    ScrollableExample {
        DemoSection("Background-painted button icon") {
            DemoRow {
                JButton(
                    text = {
                        Icon(painter = icon, modifier = Modifier.size(18.dp))
                        JLabel("Download")
                    },
                    onClick = { downloads += 1 },
                )
                Image(painter = icon, contentDescription = null, modifier = Modifier.size(52.dp))
                JButton("Swap gradient", { warm = !warm })
                JLabel("Downloads: $downloads")
            }
            HintText("The icon background is a generated gradient badge; no image asset is loaded.")
        }
        OutputBox("Icon palette: ${if (warm) "accent → success" else "warning → error"}")
    }
}

@Composable
fun ButtonPaintedTip() {
    val look = LocalSwingLookAndFeel.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val hovered by interaction.collectIsHoveredAsState()
    val pressProgress by animateFloatAsState(if (pressed) 1f else 0f, tween(90), label = "button-press")
    val hoverProgress by animateFloatAsState(if (hovered) 1f else 0f, tween(160), label = "button-hover")
    var clicks by remember { mutableIntStateOf(0) }
    ScrollableExample {
        DemoSection("Painted button") {
            Box(
                modifier = Modifier
                    .width(220.dp)
                    .height(46.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .hoverable(interaction)
                    .clickable(interactionSource = interaction, indication = null) { clicks += 1 },
                contentAlignment = Alignment.Center,
            ) {
                Canvas(Modifier.fillMaxSize()) {
                    val corner = CornerRadius(6.dp.toPx())
                    drawRoundRect(
                        brush = Brush.verticalGradient(
                            listOf(
                                look.colors.accent.copy(alpha = 0.9f),
                                look.colors.selectionBackground,
                            ),
                        ),
                        cornerRadius = corner,
                    )
                    if (hoverProgress > 0f) {
                        drawRoundRect(
                            brush = Brush.verticalGradient(
                                listOf(Color.White.copy(alpha = 0.18f * hoverProgress), Color.Transparent),
                            ),
                            cornerRadius = corner,
                        )
                    }
                    if (pressProgress > 0f) {
                        drawRoundRect(
                            color = Color.Black.copy(alpha = 0.16f * pressProgress),
                            cornerRadius = corner,
                        )
                    }
                    drawRoundRect(
                        color = Color.White.copy(alpha = 0.4f),
                        cornerRadius = corner,
                        style = Stroke(1.dp.toPx()),
                    )
                    drawLine(
                        color = Color.White.copy(alpha = 0.5f),
                        start = Offset(8.dp.toPx(), 2.dp.toPx()),
                        end = Offset(size.width - 8.dp.toPx(), 2.dp.toPx()),
                        strokeWidth = 1.dp.toPx(),
                    )
                }
                JLabel("Painted button", color = Color.White, fontSize = 13.sp)
            }
            JLabel("Clicks: $clicks")
            HintText("No Swing chrome: hover and press states drive Brush fills and bevel highlights on Canvas.")
        }
    }
}

@Composable
fun FocusBorderAnimationTip() {
    val look = LocalSwingLookAndFeel.current
    val focusRequester = remember { FocusRequester() }
    val focusManager = LocalFocusManager.current
    var focused by remember { mutableStateOf(false) }
    val glow by animateFloatAsState(if (focused) 1f else 0f, tween(320), label = "focus-glow")
    val transition = rememberInfiniteTransition(label = "focus-dash")
    val dashPhase = transition.animateFloat(
        initialValue = 0f,
        targetValue = 24f,
        animationSpec = infiniteRepeatable(tween(700, easing = LinearEasing), RepeatMode.Restart),
        label = "focus-dash-phase",
    )
    ScrollableExample {
        DemoSection("Animated focus border") {
            Box(
                modifier = Modifier
                    .width(320.dp)
                    .height(92.dp)
                    .focusRequester(focusRequester)
                    .onFocusChanged { focused = it.isFocused }
                    .focusable()
                    .clip(RoundedCornerShape(4.dp))
                    .background(look.colors.fieldBackground),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(Modifier.fillMaxSize()) {
                    val corner = CornerRadius(4.dp.toPx())
                    drawRoundRect(
                        color = look.colors.fieldBorder,
                        cornerRadius = corner,
                        style = Stroke(1.dp.toPx()),
                    )
                    if (glow > 0f) {
                        drawRoundRect(
                            color = look.colors.focusColor.copy(alpha = 0.22f + 0.4f * glow),
                            cornerRadius = corner,
                            style = Stroke(1.dp.toPx() + 2.dp.toPx() * glow),
                        )
                        val phase = dashPhase.value
                        val dashWidth = 26.dp.toPx()
                        val gap = 10.dp.toPx()
                        val step = dashWidth + gap
                        var start = -dashWidth + (phase / 24f) * step
                        while (start < size.width) {
                            val from = start.coerceAtLeast(0f)
                            val to = (start + dashWidth).coerceAtMost(size.width)
                            if (to > from) {
                                drawLine(
                                    color = look.colors.focusColor,
                                    start = Offset(from, 1.5.dp.toPx()),
                                    end = Offset(to, 1.5.dp.toPx()),
                                    strokeWidth = 2.dp.toPx(),
                                    cap = StrokeCap.Round,
                                )
                            }
                            start += step
                        }
                    }
                }
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    JLabel("Focusable canvas panel")
                    JLabel(
                        text = if (focused) "focused" else "not focused",
                        color = look.colors.disabledForeground,
                        fontSize = 11.sp,
                    )
                }
            }
            DemoRow {
                JButton("Focus", { focusRequester.requestFocus() })
                JButton("Clear", { focusManager.clearFocus() })
            }
            HintText("Focus state animates a glow and a marching dash border around a focusable Box.")
        }
    }
}

@Composable
private fun GeneratedArt(seed: Int, modifier: Modifier = Modifier) {
    val look = LocalSwingLookAndFeel.current
    Canvas(modifier) {
        if (seed % 2 == 0) {
            drawRect(
                brush = Brush.linearGradient(
                    listOf(look.colors.accent, look.colors.selectionBackground, look.colors.success),
                ),
            )
            repeat(6) { index ->
                drawCircle(
                    color = Color.White.copy(alpha = 0.06f + index * 0.02f),
                    radius = size.minDimension * (0.12f + index * 0.07f),
                    center = Offset(size.width * 0.3f, size.height * 0.42f),
                    style = Stroke(2.dp.toPx()),
                )
            }
            drawCircle(
                color = Color(0xFFFFE08A),
                radius = size.minDimension * 0.14f,
                center = Offset(size.width * 0.7f, size.height * 0.3f),
            )
            val hills = Path().apply {
                moveTo(0f, size.height)
                lineTo(size.width * 0.33f, size.height * 0.56f)
                lineTo(size.width * 0.6f, size.height * 0.78f)
                lineTo(size.width, size.height * 0.46f)
                lineTo(size.width, size.height)
                close()
            }
            drawPath(hills, look.colors.fieldBackground.copy(alpha = 0.34f))
        } else {
            drawRect(
                brush = Brush.radialGradient(
                    colors = listOf(look.colors.warning, look.colors.error, Color(0xFF2B1B2F)),
                    center = Offset(size.width * 0.42f, size.height * 0.4f),
                    radius = size.maxDimension * 0.85f,
                ),
            )
            val cell = 16.dp.toPx()
            var row = 0
            var y = 0f
            while (y < size.height) {
                var x = if (row % 2 == 0) 0f else cell
                while (x < size.width) {
                    drawRect(
                        color = look.colors.fieldBackground.copy(alpha = 0.1f),
                        topLeft = Offset(x, y),
                        size = Size(cell, cell),
                    )
                    x += cell * 2f
                }
                y += cell
                row += 1
            }
            drawCircle(
                color = Color.White.copy(alpha = 0.22f),
                radius = size.minDimension * 0.17f,
                center = Offset(size.width * 0.7f, size.height * 0.62f),
            )
        }
    }
}

@Composable
fun ImageComparisonSplitPaneTip() {
    var split by remember { mutableFloatStateOf(0.5f) }
    var swapped by remember { mutableStateOf(false) }
    ScrollableExample {
        DemoSection("Image comparison split pane") {
            DemoRow {
                JButton("Swap", { swapped = !swapped })
                JButton("Reset divider", { split = 0.5f })
                JLabel("Split: ${(split * 100).roundToInt()}%")
            }
            JSplitPane(
                first = { GeneratedArt(if (swapped) 1 else 0, Modifier.fillMaxSize()) },
                second = { GeneratedArt(if (swapped) 0 else 1, Modifier.fillMaxSize()) },
                dividerLocation = split,
                onDividerLocationChange = { split = it },
                oneTouchExpandable = true,
                modifier = Modifier.fillMaxWidth().height(220.dp),
            )
            HintText("A JSplitPane divider compares two generated artworks without loading image files.")
        }
    }
}

@Composable
fun MotionPathAnimationTip() {
    val look = LocalSwingLookAndFeel.current
    var running by remember { mutableStateOf(true) }
    var speed by remember { mutableIntStateOf(3) }
    var frozen by remember { mutableFloatStateOf(0f) }
    val transition = rememberInfiniteTransition(label = "motion-path")
    val live by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            tween(((3600f / speed).roundToInt().coerceAtLeast(1)), easing = LinearEasing),
            RepeatMode.Restart,
        ),
        label = "motion-path-progress",
    )
    val progress = if (running) live else frozen
    ScrollableExample {
        DemoSection("Motion path animation") {
            Canvas(Modifier.fillMaxWidth().height(220.dp)) {
                val margin = 30.dp.toPx()
                val start = Offset(margin, size.height * 0.5f)
                val control1 = Offset(size.width * 0.3f, margin)
                val control2 = Offset(size.width * 0.7f, size.height - margin)
                val end = Offset(size.width - margin, size.height * 0.5f)
                val guide = Path().apply {
                    moveTo(start.x, start.y)
                    cubicTo(control1.x, control1.y, control2.x, control2.y, end.x, end.y)
                }
                drawPath(guide, look.colors.border, style = Stroke(1.5.dp.toPx()))
                drawCircle(look.colors.border.copy(alpha = 0.5f), 3.dp.toPx(), start)
                drawCircle(look.colors.border.copy(alpha = 0.5f), 3.dp.toPx(), end)
                val t = progress
                val u = 1f - t
                val position = start * (u * u * u) +
                    control1 * (3f * u * u * t) +
                    control2 * (3f * u * t * t) +
                    end * (t * t * t)
                drawCircle(look.colors.accent.copy(alpha = 0.18f), 17.dp.toPx(), position)
                drawCircle(look.colors.accent, 8.dp.toPx(), position)
                drawCircle(Color.White, 3.dp.toPx(), position)
            }
            DemoRow {
                JButton(if (running) "Pause" else "Resume", {
                    if (running) {
                        frozen = live
                        running = false
                    } else {
                        running = true
                    }
                })
                JLabel("Speed:")
                JSlider(speed, { speed = it }, Modifier.width(180.dp), min = 1, max = 6)
                JButton("Reset", { frozen = 0f; running = false })
            }
            HintText("An Animatable follows a cubic Bezier; pausing cancels the coroutine and freezes the marker.")
        }
    }
}

@Composable
fun MouseDrivenImageRotationTip() {
    val look = LocalSwingLookAndFeel.current
    var rotationTarget by remember { mutableFloatStateOf(0f) }
    var tiltTarget by remember { mutableFloatStateOf(0f) }
    var sensitivity by remember { mutableIntStateOf(40) }
    val rotation by animateFloatAsState(
        targetValue = rotationTarget,
        animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessLow),
        label = "image-rotation",
    )
    val tilt by animateFloatAsState(
        targetValue = tiltTarget,
        animationSpec = spring(dampingRatio = Spring.DampingRatioNoBouncy, stiffness = Spring.StiffnessLow),
        label = "image-tilt",
    )
    ScrollableExample {
        DemoSection("Mouse-driven image rotation") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(260.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(look.colors.fieldBackground)
                    .pointerInput(sensitivity) {
                        awaitPointerEventScope {
                            while (true) {
                                val event = awaitPointerEvent()
                                val change = event.changes.firstOrNull() ?: continue
                                val nx = (change.position.x / size.width.toFloat() - 0.5f) * 2f
                                val ny = (change.position.y / size.height.toFloat() - 0.5f) * 2f
                                rotationTarget = nx * sensitivity
                                tiltTarget = -ny * sensitivity * 0.6f
                            }
                        }
                    },
                contentAlignment = Alignment.Center,
            ) {
                Canvas(
                    Modifier
                        .size(190.dp)
                        .graphicsLayer {
                            rotationZ = rotation
                            rotationY = tilt
                            cameraDistance = 16f * density
                        },
                ) {
                    drawRect(
                        brush = Brush.linearGradient(
                            listOf(look.colors.accent, look.colors.selectionBackground),
                        ),
                    )
                    drawCircle(
                        color = Color(0xFFFFD166),
                        radius = size.minDimension * 0.18f,
                        center = Offset(size.width * 0.7f, size.height * 0.3f),
                    )
                    val hills = Path().apply {
                        moveTo(0f, size.height * 0.72f)
                        lineTo(size.width * 0.3f, size.height * 0.42f)
                        lineTo(size.width * 0.55f, size.height * 0.64f)
                        lineTo(size.width * 0.8f, size.height * 0.38f)
                        lineTo(size.width, size.height * 0.6f)
                        lineTo(size.width, size.height)
                        lineTo(0f, size.height)
                        close()
                    }
                    drawPath(hills, look.colors.success.copy(alpha = 0.85f))
                    drawRect(
                        color = Color.White.copy(alpha = 0.85f),
                        topLeft = Offset(8.dp.toPx(), 8.dp.toPx()),
                        size = Size(size.width - 16.dp.toPx(), size.height - 16.dp.toPx()),
                        style = Stroke(2.dp.toPx()),
                    )
                }
                JLabel(
                    text = "Move across the panel: x rotates Z, y tilts Y",
                    modifier = Modifier.align(Alignment.TopStart).padding(8.dp),
                    color = look.colors.disabledForeground,
                    fontSize = 11.sp,
                )
            }
            DemoRow {
                JLabel("Sensitivity:")
                JSlider(sensitivity, { sensitivity = it }, Modifier.width(200.dp), min = 10, max = 80)
                JButton("Reset", { rotationTarget = 0f; tiltTarget = 0f })
                JLabel("Z ${rotation.roundToInt()}°")
            }
            HintText("Pointer position feeds graphicsLayer rotationZ/rotationY; springs smooth the motion.")
        }
    }
}

@Composable
fun GradientPaletteProgressBarTip() {
    val look = LocalSwingLookAndFeel.current
    val palettes = remember(look) {
        listOf(
            "Accent" to listOf(look.colors.accent, look.colors.success),
            "Sunset" to listOf(Color(0xFFFFB347), Color(0xFFFF4E50)),
            "Ocean" to listOf(Color(0xFF36D1DC), Color(0xFF5B86E5)),
            "Mono" to listOf(look.colors.controlBackground, look.colors.foreground),
        )
    }
    var paletteIndex by remember { mutableIntStateOf(0) }
    var value by remember { mutableIntStateOf(62) }
    val animated by animateFloatAsState(value / 100f, tween(320), label = "gradient-progress")
    val palette = palettes[paletteIndex].second
    ScrollableExample {
        DemoSection("Gradient palette progress bar") {
            DemoRow(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                palettes.forEachIndexed { index, (name, colors) ->
                    Row(
                        modifier = Modifier.clickable { paletteIndex = index },
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        Box(
                            Modifier
                                .size(22.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(Brush.linearGradient(colors)),
                        )
                        JLabel(name, fontSize = 11.sp)
                    }
                }
            }
            Box(Modifier.fillMaxWidth().height(28.dp)) {
                Canvas(Modifier.fillMaxSize()) {
                    val radius = CornerRadius(size.height / 2f)
                    drawRoundRect(look.colors.progressTrack, cornerRadius = radius)
                    val fillWidth = size.width * animated
                    if (fillWidth > 1f) {
                        drawRoundRect(
                            brush = Brush.horizontalGradient(
                                colors = palette,
                                startX = 0f,
                                endX = fillWidth,
                            ),
                            size = Size(fillWidth, size.height),
                            cornerRadius = radius,
                        )
                        drawRoundRect(
                            color = Color.White.copy(alpha = 0.2f),
                            size = Size(fillWidth, size.height / 2f),
                            cornerRadius = radius,
                        )
                    }
                }
            }
            JSlider(value, { value = it }, Modifier.fillMaxWidth())
            JLabel("Palette: ${palettes[paletteIndex].first} • $value%")
            HintText("The bar is painted from the selected gradient; a slider drives the filled fraction.")
        }
    }
}

@Composable
fun GradientSeparatorTip() {
    val look = LocalSwingLookAndFeel.current
    var vertical by remember { mutableStateOf(false) }
    var thickness by remember { mutableIntStateOf(4) }
    val palette = listOf(look.colors.accent, look.colors.selectionBackground.copy(alpha = 0.4f), look.colors.accent)
    ScrollableExample {
        DemoSection("Gradient separator") {
            Box(
                modifier = Modifier.fillMaxWidth().height(if (vertical) 140.dp else 40.dp),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(Modifier.fillMaxSize()) {
                    val stroke = thickness.dp.toPx()
                    if (vertical) {
                        val x = size.width / 2f
                        drawLine(
                            brush = Brush.verticalGradient(colors = palette, startY = 0f, endY = size.height),
                            start = Offset(x, 0f),
                            end = Offset(x, size.height),
                            strokeWidth = stroke,
                            cap = StrokeCap.Round,
                        )
                    } else {
                        val y = size.height / 2f
                        drawLine(
                            brush = Brush.horizontalGradient(colors = palette, startX = 0f, endX = size.width),
                            start = Offset(0f, y),
                            end = Offset(size.width, y),
                            strokeWidth = stroke,
                            cap = StrokeCap.Round,
                        )
                    }
                }
            }
            DemoRow {
                JButton(if (vertical) "Switch to horizontal" else "Switch to vertical", { vertical = !vertical })
                JLabel("Thickness:")
                JSlider(thickness, { thickness = it }, Modifier.width(180.dp), min = 1, max = 12)
            }
            JLabel(
                text = "Swing JSeparator for comparison:",
                color = look.colors.disabledForeground,
                fontSize = 11.sp,
            )
            JSeparator(Modifier.fillMaxWidth(), orientation = SwingOrientation.Horizontal)
            HintText("JSeparator paints theme chrome; the Canvas variant fades a gradient along the divider.")
        }
    }
}

@Composable
fun GradientTrackSliderTip() {
    val look = LocalSwingLookAndFeel.current
    var value by remember { mutableIntStateOf(35) }
    var warm by remember { mutableStateOf(true) }
    val palette = if (warm) {
        listOf(look.colors.accent, look.colors.success)
    } else {
        listOf(look.colors.warning, look.colors.error)
    }
    ScrollableExample {
        DemoSection("Gradient track slider") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .pointerInput(Unit) {
                        fun update(pointerX: Float) {
                            value = ((pointerX / size.width) * 100f).roundToInt().coerceIn(0, 100)
                        }
                        detectDragGestures(
                            onDragStart = { offset -> update(offset.x) },
                            onDrag = { change, _ ->
                                update(change.position.x)
                                change.consume()
                            },
                        )
                    }
                    .pointerInput(Unit) {
                        detectTapGestures { offset ->
                            value = ((offset.x / size.width) * 100f).roundToInt().coerceIn(0, 100)
                        }
                    },
            ) {
                Canvas(Modifier.fillMaxSize()) {
                    val trackHeight = 10.dp.toPx()
                    val top = (size.height - trackHeight) / 2f
                    val radius = CornerRadius(trackHeight / 2f)
                    drawRoundRect(
                        brush = Brush.horizontalGradient(colors = palette, startX = 0f, endX = size.width),
                        topLeft = Offset(0f, top),
                        size = Size(size.width, trackHeight),
                        cornerRadius = radius,
                        alpha = 0.45f,
                    )
                    val thumbX = size.width * value / 100f
                    val thumbCenter = Offset(thumbX, size.height / 2f)
                    val thumbRadius = 10.dp.toPx()
                    drawCircle(
                        color = look.colors.controlShadow.copy(alpha = 0.35f),
                        radius = thumbRadius + 2.dp.toPx(),
                        center = thumbCenter,
                    )
                    drawCircle(Color.White, thumbRadius, thumbCenter)
                    drawCircle(
                        color = palette.last(),
                        radius = thumbRadius,
                        center = thumbCenter,
                        style = Stroke(2.dp.toPx()),
                    )
                }
            }
            DemoRow {
                JButton(if (warm) "Cool palette" else "Warm palette", { warm = !warm })
                JLabel("Value: $value%")
            }
            HintText("Pointer drag and click map the thumb fraction; the track is a horizontal gradient brush.")
        }
        OutputBox("Position: $value%")
    }
}

@Composable
fun IndeterminateAnimationTip() {
    val look = LocalSwingLookAndFeel.current
    var running by remember { mutableStateOf(true) }
    var speed by remember { mutableIntStateOf(3) }
    var frozen by remember { mutableFloatStateOf(0f) }
    val transition = rememberInfiniteTransition(label = "indeterminate")
    val live by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            tween(durationMillis = 2400 / speed, easing = LinearEasing),
            RepeatMode.Restart,
        ),
        label = "indeterminate-phase",
    )
    val phase = if (running) live else frozen
    ScrollableExample {
        DemoSection("Indeterminate animation") {
            JProgressBar(value = 0, modifier = Modifier.fillMaxWidth(), indeterminate = running)
            Canvas(Modifier.fillMaxWidth().height(26.dp)) {
                val radius = CornerRadius(size.height / 2f)
                drawRoundRect(look.colors.progressTrack, cornerRadius = radius)
                val block = 26.dp.toPx()
                val gap = 8.dp.toPx()
                val span = block + gap
                val travel = size.width + 3f * span
                val offset = phase * travel - 3f * span
                repeat(3) { index ->
                    val x = offset + index * span
                    val from = x.coerceAtLeast(0f)
                    val to = (x + block).coerceAtMost(size.width)
                    if (to > from) {
                        drawRoundRect(
                            brush = Brush.horizontalGradient(
                                colors = listOf(
                                    look.colors.progressBar.copy(alpha = 0.3f),
                                    look.colors.progressBar,
                                    look.colors.progressBar.copy(alpha = 0.3f),
                                ),
                                startX = from,
                                endX = to,
                            ),
                            topLeft = Offset(from, 0f),
                            size = Size(to - from, size.height),
                            cornerRadius = radius,
                        )
                    }
                }
            }
            DemoRow {
                JButton(if (running) "Pause" else "Resume", {
                    if (running) {
                        frozen = live
                        running = false
                    } else {
                        running = true
                    }
                })
                JLabel("Speed:")
                JSlider(speed, { speed = it }, Modifier.width(180.dp), min = 1, max = 6)
            }
            HintText("The indeterminate state is a phase-driven block train; pause freezes it, speed rescales the tween.")
        }
    }
}

@Composable
fun LayoutAnimationTip() {
    val look = LocalSwingLookAndFeel.current
    var expanded by remember { mutableStateOf(false) }
    var shifted by remember { mutableStateOf(false) }
    val items = listOf("Alpha", "Beta", "Gamma", "Delta", "Epsilon")
    val cardWidth by animateDpAsState(
        targetValue = if (expanded) 104.dp else 66.dp,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "layout-card-width",
    )
    val gap by animateDpAsState(
        targetValue = if (shifted) 18.dp else 6.dp,
        animationSpec = tween(420, easing = FastOutSlowInEasing),
        label = "layout-gap",
    )
    ScrollableExample {
        DemoSection("Layout animation") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(gap),
                verticalAlignment = Alignment.Bottom,
            ) {
                items.forEachIndexed { index, label ->
                    val cardHeight by animateDpAsState(
                        targetValue = if (expanded) (56 + index * 18).dp else 44.dp,
                        animationSpec = spring(
                            dampingRatio = Spring.DampingRatioMediumBouncy,
                            stiffness = Spring.StiffnessLow,
                        ),
                        label = "layout-card-height-$index",
                    )
                    Box(
                        modifier = Modifier
                            .width(cardWidth)
                            .height(cardHeight)
                            .clip(RoundedCornerShape(4.dp))
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        look.colors.accent.copy(alpha = 0.85f),
                                        look.colors.selectionBackground,
                                    ),
                                ),
                            ),
                        contentAlignment = Alignment.Center,
                    ) {
                        JLabel(label, color = Color.White, fontSize = 11.sp)
                    }
                }
            }
            DemoRow {
                JButton(if (expanded) "Compact" else "Expand", { expanded = !expanded })
                JButton(if (shifted) "Tighten gaps" else "Widen gaps", { shifted = !shifted })
            }
            HintText("animateDpAsState animates each card's width, height and the row spacing for a smooth reflow.")
        }
    }
}

private data class PaintStroke(
    val points: List<Offset>,
    val color: Color,
    val widthDp: Int,
)

private fun DrawScope.drawPaintStroke(stroke: PaintStroke) {
    val strokeWidth = stroke.widthDp.dp.toPx()
    val points = stroke.points
    if (points.size == 1) {
        drawCircle(stroke.color, strokeWidth / 2f, points.first())
    } else {
        points.zipWithNext { from, to ->
            drawLine(stroke.color, from, to, strokeWidth, StrokeCap.Round)
        }
    }
}

@Composable
fun PaintPanelTip() {
    val look = LocalSwingLookAndFeel.current
    val palette = remember(look) {
        listOf(
            look.colors.accent,
            look.colors.success,
            look.colors.warning,
            look.colors.error,
            look.colors.foreground,
        )
    }
    var strokes by remember { mutableStateOf(listOf<PaintStroke>()) }
    var active by remember { mutableStateOf<PaintStroke?>(null) }
    var colorIndex by remember { mutableIntStateOf(0) }
    var brushWidth by remember { mutableIntStateOf(4) }
    var showGrid by remember { mutableStateOf(true) }
    ScrollableExample {
        DemoSection("Paint panel") {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(260.dp)
                    .clip(RoundedCornerShape(4.dp))
                    .background(look.colors.fieldBackground),
            ) {
                Canvas(
                    Modifier
                        .fillMaxSize()
                        .pointerInput(colorIndex, brushWidth) {
                            detectDragGestures(
                                onDragStart = { offset ->
                                    active = PaintStroke(listOf(offset), palette[colorIndex], brushWidth)
                                },
                                onDrag = { change, _ ->
                                    val current = active
                                    if (current != null) {
                                        active = current.copy(points = current.points + change.position)
                                        change.consume()
                                    }
                                },
                                onDragEnd = {
                                    active?.let { strokes = strokes + it }
                                    active = null
                                },
                                onDragCancel = { active = null },
                            )
                        },
                ) {
                    if (showGrid) {
                        val step = 24.dp.toPx()
                        var x = step
                        while (x < size.width) {
                            drawLine(
                                color = look.colors.border.copy(alpha = 0.16f),
                                start = Offset(x, 0f),
                                end = Offset(x, size.height),
                                strokeWidth = 1f,
                            )
                            x += step
                        }
                        var y = step
                        while (y < size.height) {
                            drawLine(
                                color = look.colors.border.copy(alpha = 0.16f),
                                start = Offset(0f, y),
                                end = Offset(size.width, y),
                                strokeWidth = 1f,
                            )
                            y += step
                        }
                    }
                    strokes.forEach { drawPaintStroke(it) }
                    active?.let { drawPaintStroke(it) }
                }
                JLabel(
                    text = "Drag to paint",
                    modifier = Modifier.padding(8.dp),
                    color = look.colors.disabledForeground,
                    fontSize = 11.sp,
                )
            }
            DemoRow {
                palette.forEachIndexed { index, color ->
                    Box(
                        modifier = Modifier
                            .size(22.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(color)
                            .clickable { colorIndex = index }
                            .then(
                                if (colorIndex == index) {
                                    Modifier.border(2.dp, look.colors.foreground, RoundedCornerShape(3.dp))
                                } else {
                                    Modifier
                                },
                            ),
                    )
                }
                JButton("Clear", { strokes = emptyList(); active = null })
                JButton(if (showGrid) "Hide grid" else "Show grid", { showGrid = !showGrid })
            }
            DemoRow {
                JLabel("Brush:")
                JSlider(brushWidth, { brushWidth = it }, Modifier.width(180.dp), min = 1, max = 14)
                JLabel("$brushWidth dp")
            }
            HintText("detectDragGestures records pointer points; each stroke keeps its own colour and brush width.")
        }
        OutputBox("Strokes: ${strokes.size}")
    }
}
