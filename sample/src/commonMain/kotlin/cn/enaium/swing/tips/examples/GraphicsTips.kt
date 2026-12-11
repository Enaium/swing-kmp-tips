package cn.enaium.swing.tips.examples

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cn.enaium.swing.components.JButton
import cn.enaium.swing.components.JLabel
import cn.enaium.swing.theme.LocalSwingLookAndFeel
import cn.enaium.swing.tips.gallery.DemoSection
import cn.enaium.swing.tips.gallery.HintText
import cn.enaium.swing.tips.gallery.ScrollableExample
import kotlinx.datetime.LocalTime
import kotlinx.datetime.format.char
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin

@Composable
fun AnimatedCounterTip() {
    val transition = rememberInfiniteTransition(label = "counter")
    val value by transition.animateFloat(
        initialValue = 0f,
        targetValue = 100f,
        animationSpec = infiniteRepeatable(tween(2200, easing = LinearEasing), RepeatMode.Restart),
        label = "counter-value",
    )
    ScrollableExample {
        DemoSection("Animated counter") {
            JLabel("${value.roundToInt()}", fontSize = 38.sp)
            JLabel("A Compose animation drives the displayed number.")
            HintText("The original example uses a Swing Timer; this version uses an infinite transition.")
        }
    }
}

@Composable
fun AnimatedToggleSwitchTip() {
    var on by remember { mutableStateOf(true) }
    val look = LocalSwingLookAndFeel.current
    val transition = rememberInfiniteTransition(label = "switch-glow")
    val glow by transition.animateFloat(
        initialValue = 0.2f,
        targetValue = 0.8f,
        animationSpec = infiniteRepeatable(tween(900), RepeatMode.Reverse),
        label = "glow",
    )
    ScrollableExample {
        DemoSection("Animated toggle switch") {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Box(
                    Modifier
                        .width(58.dp)
                        .height(30.dp)
                        .clip(RoundedCornerShape(999.dp))
                        .background(if (on) look.colors.accent.copy(alpha = 0.4f + glow * 0.4f) else look.colors.controlBackground)
                        .clickable { on = !on }
                        .padding(3.dp),
                ) {
                    Box(
                        Modifier
                            .size(24.dp)
                            .align(if (on) Alignment.CenterEnd else Alignment.CenterStart)
                            .clip(RoundedCornerShape(999.dp))
                            .background(Color.White),
                    )
                }
                JLabel(if (on) "ON" else "OFF")
            }
            HintText("The thumb position and track colour change together.")
        }
    }
}

@Composable
fun BouncingDotsTip() {
    val look = LocalSwingLookAndFeel.current
    val transition = rememberInfiniteTransition(label = "dots")
    val phase by transition.animateFloat(
        initialValue = 0f,
        targetValue = (2 * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(1400, easing = LinearEasing), RepeatMode.Restart),
        label = "dots-phase",
    )
    ScrollableExample {
        DemoSection("Bouncing dots") {
            Canvas(Modifier.width(260.dp).height(80.dp)) {
                val centerY = size.height / 2f
                repeat(3) { index ->
                    val y = centerY + sin(phase + index * 1.4f) * 18.dp.toPx()
                    drawCircle(look.colors.accent, 9.dp.toPx(), Offset(size.width * (0.25f + index * 0.25f), y))
                }
            }
            HintText("A sine wave animates the vertical position of three dots.")
        }
    }
}

private val clockTimeFormat = LocalTime.Format {
    hour()
    char(':')
    minute()
    char(':')
    second()
}

@Composable
fun AnalogClockTip() {
    val time = rememberLocalTime()
    ScrollableExample {
        DemoSection("Analog clock") {
            AnalogClockFace(time, Modifier.size(180.dp))
            JLabel("Local time: ${clockTimeFormat.format(time)}")
        }
    }
}

@Composable
internal fun AnalogClockFace(time: LocalTime, modifier: Modifier) {
    val colors = LocalSwingLookAndFeel.current.colors
    Canvas(modifier) {
        val radius = size.minDimension / 2f
        drawCircle(colors.fieldBackground, radius)
        drawCircle(colors.border, radius, style = Stroke(2.dp.toPx()))
        repeat(60) { minute ->
            val angle = minute * PI / 30.0
            val direction = Offset(sin(angle).toFloat(), -cos(angle).toFloat())
            val innerRadius = radius * if (minute % 5 == 0) 0.80f else 0.87f
            drawLine(colors.foreground, center + direction * innerRadius, center + direction * (radius * 0.93f), 1.5.dp.toPx())
        }
        val minutes = time.minute + time.second / 60f
        val hours = time.hour % 12 + minutes / 60f
        rotate(hours * 30f, center) {
            drawLine(colors.foreground, center, center - Offset(0f, radius * 0.5f), 5.dp.toPx(), StrokeCap.Round)
        }
        rotate(minutes * 6f, center) {
            drawLine(colors.foreground, center, center - Offset(0f, radius * 0.78f), 3.dp.toPx(), StrokeCap.Round)
        }
        rotate(time.second * 6f, center) {
            drawLine(colors.error, center + Offset(0f, radius * 0.16f), center - Offset(0f, radius * 0.83f), 1.5.dp.toPx())
        }
        drawCircle(colors.error, 3.dp.toPx(), center)
    }
}

@Composable
fun ArrowLinesTip() {
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("Arrow lines") {
            Canvas(Modifier.fillMaxWidth().height(120.dp)) {
                val y = size.height / 2f
                for (i in 0..5) {
                    val x = 20.dp.toPx() + i * (size.width - 40.dp.toPx()) / 5
                    val color = if (i % 2 == 0) look.colors.accent else look.colors.foreground
                    drawLine(color, Offset(x - 20.dp.toPx(), y - 24.dp.toPx()), Offset(x, y), 2.dp.toPx())
                    drawLine(color, Offset(x, y), Offset(x - 20.dp.toPx(), y + 24.dp.toPx()), 2.dp.toPx())
                }
            }
            HintText("StrokeCap and line geometry are enough to draw custom arrow decorations.")
        }
    }
}

@Composable
fun BackgroundImageTip() {
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("Painted background") {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .background(
                        Brush.linearGradient(
                            listOf(look.colors.accent.copy(alpha = 0.7f), look.colors.controlBackground),
                        ),
                    ),
                contentAlignment = Alignment.Center,
            ) {
                JLabel("A generated gradient stands in for a bitmap background.", color = Color.White)
            }
            HintText("Backgrounds can be painted with Compose brushes instead of loading images.")
        }
    }
}

@Composable
fun TexturePaintTip() {
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("Texture paint") {
            Canvas(Modifier.fillMaxWidth().height(160.dp)) {
                val cell = 14.dp.toPx()
                var y = 0f
                var row = 0
                while (y < size.height) {
                    var x = if (row % 2 == 0) 0f else cell / 2f
                    while (x < size.width) {
                        drawCircle(
                            color = if (row % 2 == 0) look.colors.controlShadow else look.colors.border,
                            radius = 2.dp.toPx(),
                            center = Offset(x, y),
                        )
                        x += cell
                    }
                    y += cell
                    row += 1
                }
            }
            HintText("A repeated dot pattern simulates TexturePaint without a bitmap.")
        }
    }
}
