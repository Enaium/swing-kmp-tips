package cn.enaium.swing.tips.examples

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cn.enaium.swing.components.JLabel
import cn.enaium.swing.components.JProgressBar
import cn.enaium.swing.components.JSlider
import cn.enaium.swing.components.JSpinner
import cn.enaium.swing.theme.LocalSwingLookAndFeel
import cn.enaium.swing.theme.SwingTheme
import cn.enaium.swing.tips.gallery.ColorSwatch
import cn.enaium.swing.tips.gallery.DemoRow
import cn.enaium.swing.tips.gallery.DemoSection
import cn.enaium.swing.tips.gallery.HintText
import cn.enaium.swing.tips.gallery.ScrollableExample

@Composable
fun ProgressBarSelectionColorTip() {
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("Progress bar and selection colours") {
            DemoRow {
                JProgressBar(60, Modifier.width(320.dp), stringPainted = true)
                ColorSwatch(look.colors.progressBar, Modifier.width(26.dp).height(18.dp))
                JLabel("progressBar")
            }
            DemoRow {
                ColorSwatch(look.colors.selectionBackground, Modifier.width(26.dp).height(18.dp))
                JLabel("selectionBackground")
                ColorSwatch(look.colors.progressTrack, Modifier.width(26.dp).height(18.dp))
                JLabel("progressTrack")
            }
            HintText("The selected theme controls both the filled progress and the track colour.")
        }
    }
}

@Composable
fun AnimatedCircleProgressBarTip() {
    var value by remember { mutableIntStateOf(35) }
    val look = LocalSwingLookAndFeel.current
    val transition = rememberInfiniteTransition(label = "circle-progress")
    val shimmer by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1400, easing = LinearEasing), RepeatMode.Restart),
        label = "shimmer",
    )
    ScrollableExample {
        DemoSection("Animated circular progress") {
            JSlider(value, { value = it }, Modifier.width(320.dp))
            Box(contentAlignment = Alignment.Center, modifier = Modifier.size(140.dp)) {
                Canvas(Modifier.size(120.dp)) {
                    val stroke = 10.dp.toPx()
                    drawArc(
                        color = look.colors.progressTrack,
                        startAngle = -90f,
                        sweepAngle = 360f,
                        useCenter = false,
                        style = Stroke(stroke),
                    )
                    drawArc(
                        color = look.colors.progressBar.copy(alpha = 0.75f + shimmer * 0.25f),
                        startAngle = -90f,
                        sweepAngle = 360f * (value / 100f),
                        useCenter = false,
                        style = Stroke(stroke),
                    )
                }
                JLabel("$value%", fontSize = 20.sp)
            }
            HintText("Canvas + infinite animation provides a circular progress indicator.")
        }
    }
}

@Composable
fun IndeterminateCycleTimeTip() {
    val look = LocalSwingLookAndFeel.current
    var cycleMillis by remember(look.metrics.progressCycleMillis) {
        mutableIntStateOf(look.metrics.progressCycleMillis.coerceIn(1000, 10000))
    }
    ScrollableExample {
        DemoSection("Indeterminate cycle") {
            DemoRow {
                JLabel("Cycle time (ms)")
                JSpinner(cycleMillis, { cycleMillis = it }, Modifier.width(120.dp), min = 1000, max = 10000, step = 100)
            }
            SwingTheme(look.copy(metrics = look.metrics.copy(progressCycleMillis = cycleMillis))) {
                JProgressBar(value = 0, modifier = Modifier.width(360.dp), indeterminate = true)
            }
            HintText("The indeterminate block completes one round trip in $cycleMillis ms.")
        }
    }
}

@Composable
fun TabWithProgressBarTip() {
    var selected by remember { mutableIntStateOf(0) }
    var progress by remember { mutableIntStateOf(45) }
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("Progress inside a tab header") {
            Column(Modifier.fillMaxWidth()) {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .height(34.dp)
                        .background(look.colors.tabBackground),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                    listOf("Download", "Details", "Log").forEachIndexed { index, title ->
                        Row(
                            Modifier
                                .background(if (selected == index) look.colors.tabSelectedBackground else Color.Transparent)
                                .selectable(selected == index, role = Role.Tab, onClick = { selected = index })
                                .height(32.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            JLabel(
                                title,
                                Modifier.padding(7.dp),
                                color = if (selected == index) look.colors.tabSelectedForeground else look.colors.foreground,
                                fontSize = 12.sp,
                            )
                            if (index == 0 && progress < 100) {
                                JProgressBar(progress, Modifier.width(72.dp), stringPainted = true)
                            }
                        }
                    }
                }
                JLabel(when (selected) {
                    0 -> if (progress < 100) "Downloading…" else "Download complete"
                    1 -> "Download progress: $progress%"
                    else -> if (progress < 100) "Download in progress" else "Finished"
                }, Modifier.padding(7.dp))
                JSlider(progress, { progress = it }, Modifier.fillMaxWidth())
            }
            HintText("A progress bar can be composed inside a custom tab header row.")
        }
    }
}
