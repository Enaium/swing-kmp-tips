package cn.enaium.swing.tips.examples

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import cn.enaium.swing.SwingOrientation
import cn.enaium.swing.components.JButton
import cn.enaium.swing.components.JCheckBox
import cn.enaium.swing.components.JLabel
import cn.enaium.swing.components.JSplitPane
import cn.enaium.swing.tips.gallery.DemoRow
import cn.enaium.swing.tips.gallery.DemoSection
import cn.enaium.swing.tips.gallery.HintText
import cn.enaium.swing.tips.gallery.OutputBox
import cn.enaium.swing.tips.gallery.ScrollableExample

private @Composable fun colorPane(color: Color, label: String) {
    Box(Modifier.fillMaxSize().background(color), contentAlignment = Alignment.Center) {
        JLabel(label, color = Color.White)
    }
}

@Composable
fun ContinuousLayoutTip() {
    var position by remember { mutableFloatStateOf(0.5f) }
    var continuous by remember { mutableStateOf(true) }
    ScrollableExample {
        DemoSection("Continuous layout") {
            JCheckBox("continuous layout", continuous, { continuous = it })
            JSplitPane(
                first = { colorPane(Color(0xFFD9A343), "LEFT") },
                second = { colorPane(Color(0xFF62B543), "RIGHT") },
                dividerLocation = position,
                onDividerLocationChange = { position = it },
                modifier = Modifier.fillMaxWidth().height(180.dp),
            )
            HintText("A draggable divider reports its position continuously while dragging.")
        }
        OutputBox("Divider: ${(position * 100).toInt()}%")
    }
}

@Composable
fun SwappingSplitPaneTip() {
    var swapped by remember { mutableStateOf(false) }
    var position by remember { mutableFloatStateOf(0.5f) }
    val first = @Composable { colorPane(if (swapped) Color(0xFF40B6E0) else Color(0xFFD9A343), if (swapped) "SECOND" else "FIRST") }
    val second = @Composable { colorPane(if (swapped) Color(0xFFD9A343) else Color(0xFF40B6E0), if (swapped) "FIRST" else "SECOND") }
    ScrollableExample {
        DemoSection("Swapping split panes") {
            DemoRow {
                JButton("Swap", { swapped = !swapped })
                JButton("Reset divider", { position = 0.5f })
            }
            JSplitPane(
                first = first,
                second = second,
                dividerLocation = position,
                onDividerLocationChange = { position = it },
                modifier = Modifier.fillMaxWidth().height(180.dp),
            )
            HintText("Reordering the first/second composables swaps the panes without recreating the split pane.")
        }
    }
}

@Composable
fun DividerSplitRatioTip() {
    var ratio by remember { mutableFloatStateOf(0.25f) }
    ScrollableExample {
        DemoSection("Divider split ratio") {
            DemoRow {
                JButton("25 / 75", { ratio = 0.25f })
                JButton("50 / 50", { ratio = 0.5f })
                JButton("75 / 25", { ratio = 0.75f })
            }
            JSplitPane(
                first = { colorPane(Color(0xFFF26522), "${(ratio * 100).toInt()}%") },
                second = { colorPane(Color(0xFF40B6E0), "${(100 - ratio * 100).toInt()}%") },
                dividerLocation = ratio,
                onDividerLocationChange = { ratio = it },
                modifier = Modifier.fillMaxWidth().height(180.dp),
            )
            HintText("dividerLocation is a fraction of the available main axis.")
        }
    }
}

@Composable
fun OneTouchButtonTip() {
    var position by remember { mutableFloatStateOf(0.5f) }
    ScrollableExample {
        DemoSection("One-touch expandable divider") {
            JSplitPane(
                first = { colorPane(Color(0xFFD9A343), "LEFT") },
                second = { colorPane(Color(0xFF62B543), "RIGHT") },
                dividerLocation = position,
                onDividerLocationChange = { position = it },
                oneTouchExpandable = true,
                modifier = Modifier.fillMaxWidth().height(180.dp),
            )
            HintText("The divider arrows collapse and restore each side.")
        }
    }
}
