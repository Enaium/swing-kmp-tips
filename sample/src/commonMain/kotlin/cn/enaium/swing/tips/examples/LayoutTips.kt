package cn.enaium.swing.tips.examples

import androidx.compose.foundation.background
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cn.enaium.swing.SwingBorder
import cn.enaium.swing.components.JCheckBox
import cn.enaium.swing.components.JComboBox
import cn.enaium.swing.components.JLabel
import cn.enaium.swing.components.JPanel
import cn.enaium.swing.components.JSlider
import cn.enaium.swing.theme.LocalSwingLookAndFeel
import cn.enaium.swing.tips.gallery.DemoRow
import cn.enaium.swing.tips.gallery.DemoSection
import cn.enaium.swing.tips.gallery.HintText
import cn.enaium.swing.tips.gallery.ScrollableExample

@Composable
private fun ColorBox(color: Color, text: String) {
    Box(Modifier.size(52.dp).background(color), contentAlignment = Alignment.Center) {
        JLabel(text, color = Color.White, fontSize = 10.sp)
    }
}

@Composable
fun BoxLayoutAlignmentTip() {
    var index by remember { mutableIntStateOf(0) }
    ScrollableExample {
        DemoSection("Box layout alignment") {
            JComboBox(
                items = listOf("top", "center", "bottom"),
                selectedIndex = index,
                onSelectedIndexChange = { index = it },
                modifier = Modifier.width(140.dp),
            )
            Row(
                Modifier.fillMaxWidth().height(170.dp).background(LocalSwingLookAndFeel.current.colors.fieldBackground),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = when (index) {
                    1 -> Alignment.CenterVertically
                    2 -> Alignment.Bottom
                    else -> Alignment.Top
                },
            ) {
                ColorBox(Color(0xFFD9A343), "A")
                ColorBox(Color(0xFF62B543), "B")
                ColorBox(Color(0xFF40B6E0), "C")
            }
            HintText("The cross-axis alignment mirrors BoxLayout's Y alignment for a horizontal box.")
        }
    }
}

@Composable
fun OverlayLayoutTip() {
    var index by remember { mutableIntStateOf(1) }
    ScrollableExample {
        DemoSection("Overlay layout") {
            JComboBox(
                items = listOf("top-left", "center", "bottom-right"),
                selectedIndex = index,
                onSelectedIndexChange = { index = it },
                modifier = Modifier.width(160.dp),
            )
            Box(
                Modifier.fillMaxWidth().height(190.dp).background(LocalSwingLookAndFeel.current.colors.fieldBackground),
                contentAlignment = when (index) {
                    0 -> Alignment.TopStart
                    2 -> Alignment.BottomEnd
                    else -> Alignment.Center
                },
            ) {
                Box(Modifier.size(220.dp, 140.dp).background(Color(0xFFD9A343)))
                Box(Modifier.size(160.dp, 100.dp).background(Color(0xFF62B543)))
                Box(Modifier.size(100.dp, 60.dp).background(Color(0xFF40B6E0)))
            }
            HintText("OverlayLayout aligns all child components in the same rectangle.")
        }
    }
}

@Composable
fun SpringLayoutTip() {
    var gap by remember { mutableIntStateOf(12) }
    ScrollableExample {
        DemoSection("Spring-like layout") {
            Row(verticalAlignment = Alignment.CenterVertically) {
                JLabel("Gap: $gap dp")
                JSlider(gap, { gap = it }, Modifier.width(260.dp))
            }
            Row(
                Modifier.fillMaxWidth().height(100.dp).background(LocalSwingLookAndFeel.current.colors.fieldBackground).padding(gap.dp),
                horizontalArrangement = Arrangement.spacedBy(gap.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                ColorBox(Color(0xFFD9A343), "1")
                ColorBox(Color(0xFF62B543), "2")
                ColorBox(Color(0xFF40B6E0), "3")
            }
            HintText("The gap acts as a simple spring constraint between the boxes.")
        }
    }
}

@Composable
fun CompoundBorderTip() {
    ScrollableExample {
        DemoSection("Compound border") {
            JPanel(
                modifier = Modifier.fillMaxWidth(),
                border = SwingBorder.Compound(
                    outer = SwingBorder.Line(),
                    inner = SwingBorder.Empty(8.dp, 8.dp, 8.dp, 8.dp),
                ),
            ) {
                JLabel("A compound border combines an outer line with inner padding.", Modifier.padding(14.dp))
            }
            HintText("SwingBorder.Compound composes two independent border implementations.")
        }
    }
}

@Composable
fun MatteBorderTip() {
    var thickness by remember { mutableIntStateOf(6) }
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("Matte border") {
            Row(verticalAlignment = Alignment.CenterVertically) {
                JLabel("Thickness: $thickness")
                JSlider(thickness, { thickness = it }, Modifier.width(220.dp))
            }
            JPanel(
                modifier = Modifier.fillMaxWidth(),
                border = SwingBorder.Matte(look.colors.accent, thickness.dp),
            ) {
                JLabel("Matte border content", Modifier.padding(16.dp))
            }
            HintText("MatteBorder paints a solid colour with configurable thickness.")
        }
    }
}

@Composable
fun TitledBorderToolTipTip() {
    ScrollableExample {
        DemoSection("Titled border tooltip") {
            JPanel(
                modifier = Modifier.fillMaxWidth(),
                border = SwingBorder.Titled("TitledBorder"),
            ) {
                JLabel(
                    "Hover the button to see its tooltip.",
                    Modifier.padding(12.dp),
                    toolTipText = "Tooltip attached to the bordered content",
                )
            }
            HintText("The tooltip is attached to the content inside a titled border.")
        }
    }
}

@Composable
fun PositionInGridLayoutTip() {
    var columns by remember { mutableIntStateOf(3) }
    ScrollableExample {
        DemoSection("Position in a grid layout") {
            JComboBox(
                items = listOf("2", "3", "4"),
                selectedIndex = columns - 2,
                onSelectedIndexChange = { columns = it + 2 },
                modifier = Modifier.width(100.dp),
            )
            Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                (0 until 12).chunked(columns).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                        row.forEach { index ->
                            Box(
                                Modifier.size(60.dp).background(LocalSwingLookAndFeel.current.colors.fieldBackground),
                                contentAlignment = Alignment.Center,
                            ) {
                                JLabel("${index / columns},${index % columns}", fontSize = 10.sp)
                            }
                        }
                    }
                }
            }
            HintText("Each label shows its row and column position in the grid.")
        }
    }
}
