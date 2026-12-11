package cn.enaium.swing.tips.examples

import androidx.compose.foundation.ScrollState
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cn.enaium.swing.SwingBorder
import cn.enaium.swing.SwingOrientation
import cn.enaium.swing.SwingScrollBarPolicy
import cn.enaium.swing.components.JButton
import cn.enaium.swing.components.JComboBox
import cn.enaium.swing.components.JLabel
import cn.enaium.swing.components.JScrollBar
import cn.enaium.swing.components.JScrollPane
import cn.enaium.swing.theme.LocalSwingLookAndFeel
import cn.enaium.swing.tips.gallery.DemoRow
import cn.enaium.swing.tips.gallery.DemoSection
import cn.enaium.swing.tips.gallery.HintText
import cn.enaium.swing.tips.gallery.OutputBox
import cn.enaium.swing.tips.gallery.ScrollableExample
import kotlin.math.roundToInt

@Composable
private fun TallContent(label: String, height: Int = 700) {
    val look = LocalSwingLookAndFeel.current
    Box(
        Modifier
            .fillMaxWidth()
            .height(height.dp)
            .background(look.colors.fieldBackground),
    ) {
        JLabel(
            text = label,
            modifier = Modifier.padding(8.dp),
            fontSize = 12.sp,
        )
    }
}

@Composable
fun ViewportBorderTip() {
    var borderIndex by remember { mutableIntStateOf(0) }
    val border = when (borderIndex) {
        1 -> SwingBorder.Etched
        2 -> SwingBorder.Matte(androidx.compose.ui.graphics.Color(0xFF8A8A8A))
        3 -> SwingBorder.Titled("Viewport")
        else -> SwingBorder.Line()
    }
    ScrollableExample {
        DemoSection("Viewport border") {
            JComboBox(
                items = listOf("Line", "Etched", "Matte", "Titled"),
                selectedIndex = borderIndex,
                onSelectedIndexChange = { borderIndex = it },
                modifier = Modifier.width(150.dp),
            )
            JScrollPane(
                Modifier.fillMaxWidth().height(180.dp),
                border = border,
            ) {
                TallContent("Scrollable viewport content", 500)
            }
            HintText("JScrollPane border paints around the viewport and scrollbars.")
        }
    }
}

@Composable
private fun SynchronizeScrollAxis(first: ScrollState, second: ScrollState) {
    val firstMax = first.maxValue
    val secondMax = second.maxValue
    LaunchedEffect(first, second, firstMax, secondMax) {
        if (firstMax !in 1 until Int.MAX_VALUE || secondMax !in 1 until Int.MAX_VALUE) return@LaunchedEffect
        var previousFirst = -1
        var previousSecond = second.value
        snapshotFlow { first.value to second.value }.collect { (a, b) ->
            if (a != previousFirst) {
                val target = (a.toDouble() / firstMax * secondMax).roundToInt()
                second.dispatchRawDelta((target - b).toFloat())
            } else if (b != previousSecond) {
                val target = (b.toDouble() / secondMax * firstMax).roundToInt()
                first.dispatchRawDelta((target - a).toFloat())
            }
            previousFirst = first.value
            previousSecond = second.value
        }
    }
}

@Composable
private fun ScrollGrid(label: String, width: Int, height: Int) {
    val colors = LocalSwingLookAndFeel.current.colors
    Column(Modifier.width(width.dp).height(height.dp), verticalArrangement = Arrangement.SpaceBetween) {
        repeat(10) { row ->
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                repeat(5) { column -> JLabel("$label ${row + 1}.${column + 1}", color = colors.fieldForeground) }
            }
        }
    }
}

@Composable
fun SynchronizedScrollTip() {
    val leftX = rememberScrollState()
    val leftY = rememberScrollState()
    val rightX = rememberScrollState()
    val rightY = rememberScrollState()
    SynchronizeScrollAxis(leftX, rightX)
    SynchronizeScrollAxis(leftY, rightY)
    ScrollableExample {
        DemoSection("Synchronized scrolling") {
            DemoRow {
                JScrollPane(
                    Modifier.weight(1f).height(150.dp),
                    border = null,
                    verticalScrollState = leftY,
                    horizontalScrollState = leftX,
                ) { ScrollGrid("Left", 1200, 600) }
                JScrollPane(
                    Modifier.weight(1f).height(150.dp),
                    border = null,
                    verticalScrollState = rightY,
                    horizontalScrollState = rightX,
                ) { ScrollGrid("Right", 600, 1200) }
            }
            HintText("Scroll either pane. Each axis moves the same fraction of the other pane's scroll range.")
        }
    }
}

@Composable
fun WheelOverNestedScrollPaneTip() {
    ScrollableExample {
        DemoSection("Nested scroll panes") {
            JScrollPane(
                Modifier.fillMaxWidth().height(260.dp),
                border = null,
            ) {
                Column(Modifier.fillMaxWidth()) {
                    JLabel("Outer scroll content", modifier = Modifier.padding(8.dp))
                    JScrollPane(
                        Modifier.fillMaxWidth().height(140.dp),
                        border = null,
                    ) { TallContent("Inner scroll content", 500) }
                    TallContent("Outer content after the inner pane", 300)
                }
            }
            HintText("Mouse-wheel events first reach the inner pane, then the outer pane.")
        }
    }
}

@Composable
fun MouseWheelTip() {
    val scroll = rememberScrollState()
    ScrollableExample {
        DemoSection("Mouse wheel scrolling") {
            JScrollPane(
                Modifier.fillMaxWidth().height(180.dp),
                border = null,
                verticalScrollState = scroll,
            ) { TallContent("Wheel over this content   \n     ↓\n\n".repeat(1), 800) }
            JLabel("Scroll offset: ${scroll.value} / ${scroll.maxValue}", fontSize = 11.sp)
            HintText("Scroll the mouse wheel; the offset label updates from the ScrollState.")
        }
    }
}

@Composable
fun ArrowButtonlessScrollBarTip() {
    var value by remember { mutableIntStateOf(30) }
    ScrollableExample {
        DemoSection("Scrollbar without arrow buttons") {
            Row(
                Modifier.fillMaxWidth().height(220.dp),
                horizontalArrangement = Arrangement.spacedBy(20.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                JScrollBar(
                    value = value,
                    onValueChange = { value = it },
                    modifier = Modifier.height(180.dp),
                    max = 100,
                )
                JLabel("Value: $value\n\nThe FlatLaf theme paints a modern thumb\nwithout the Metal arrow buttons.")
            }
            HintText("A theme can replace the scrollbar arrow buttons with a slim thumb-only track.")
        }
    }
}

@Composable
fun HorizontalMouseWheelTip() {
    ScrollableExample {
        DemoSection("Horizontal scroll pane") {
            JScrollPane(
                Modifier.fillMaxWidth().height(120.dp),
                border = null,
                horizontalScrollBarPolicy = SwingScrollBarPolicy.Always,
            ) {
                Box(
                    Modifier
                        .width(1100.dp)
                        .height(50.dp)
                        .background(LocalSwingLookAndFeel.current.colors.fieldBackground),
                ) {
                    JLabel("A wide row that requires horizontal scrolling", Modifier.padding(8.dp))
                }
            }
            HintText("Horizontal scrollbars are enabled with the Always policy in Swing KMP.")
        }
    }
}
