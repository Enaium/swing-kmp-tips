package cn.enaium.swing.tips.examples

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cn.enaium.swing.components.JLabel
import cn.enaium.swing.components.JSlider
import cn.enaium.swing.theme.LocalSwingLookAndFeel
import cn.enaium.swing.theme.SwingTheme
import cn.enaium.swing.tips.gallery.ColorSwatch
import cn.enaium.swing.tips.gallery.DemoRow
import cn.enaium.swing.tips.gallery.DemoSection
import cn.enaium.swing.tips.gallery.HintText
import cn.enaium.swing.tips.gallery.LabeledRow
import cn.enaium.swing.tips.gallery.OutputBox
import cn.enaium.swing.tips.gallery.ScrollableExample

@Composable
fun InvertedSliderTip() {
    var normal by remember { mutableIntStateOf(25) }
    var inverted by remember { mutableIntStateOf(25) }
    ScrollableExample {
        DemoSection("Inverted slider") {
            LabeledRow("Normal:") {
                JSlider(normal, { normal = it }, Modifier.width(360.dp))
                JLabel(normal.toString())
            }
            LabeledRow("Inverted:") {
                JSlider(100 - inverted, { inverted = 100 - it }, Modifier.width(360.dp))
                JLabel(inverted.toString())
            }
            HintText("The inverted slider maps the UI value through 100 - value.")
        }
        OutputBox("Normal: $normal\nInverted: $inverted")
    }
}

@Composable
fun SliderPaintValueTip() {
    var value by remember { mutableIntStateOf(35) }
    ScrollableExample {
        DemoSection("Paint the current value") {
            JSlider(value, { value = it }, Modifier.fillMaxWidth(), paintTicks = true, paintLabels = true)
            JLabel("Current value: $value")
            HintText("The value is painted next to the slider instead of inside the track.")
        }
    }
}

@Composable
fun SliderTickColorTip() {
    val look = LocalSwingLookAndFeel.current
    var normal by remember { mutableIntStateOf(30) }
    var custom by remember { mutableIntStateOf(30) }
    ScrollableExample {
        DemoSection("Slider colours") {
            DemoRow {
                JSlider(normal, { normal = it }, Modifier.width(340.dp), paintTicks = true, paintLabels = true)
                ColorSwatch(look.colors.sliderTrack, Modifier.width(26.dp).height(18.dp))
                JLabel("track")
                ColorSwatch(look.colors.sliderThumb, Modifier.width(26.dp).height(18.dp))
                JLabel("thumb")
            }
            SwingTheme(look.copy(colors = look.colors.copy(sliderThumbBorder = Color.Red, controlDarkShadow = Color.Red))) {
                JSlider(custom, { custom = it }, Modifier.width(340.dp), paintTicks = true, paintLabels = true)
            }
            HintText("Compare the active theme's tick marks with the red ticks on the second slider.")
        }
    }
}

@Composable
fun SliderToolTipsTip() {
    var value by remember { mutableIntStateOf(20) }
    ScrollableExample {
        DemoSection("Slider tooltip") {
            JSlider(
                value,
                { value = it },
                Modifier.width(360.dp),
                toolTipText = "Slider value: $value",
            )
            JLabel("Hover the slider to see its tooltip.")
            HintText("Tooltips are updated whenever the bound value changes.")
        }
        OutputBox("Value: $value")
    }
}

@Composable
fun UpdateSliderLabelTip() {
    var value by remember { mutableIntStateOf(5000) }
    val labels = remember { (0..10000 step 2500).associateWith { (it / 100).toString() } }
    ScrollableExample {
        DemoSection("Update slider label") {
            JSlider(
                value,
                { value = it },
                Modifier.width(360.dp),
                min = 0,
                max = 10000,
                paintTicks = true,
                majorTickSpacing = 2500,
                minorTickSpacing = 500,
                paintLabels = true,
                labelTable = labels,
            )
            JLabel("Selected: $value", fontSize = 12.sp)
            HintText("Major tick labels show the slider value divided by 100.")
        }
    }
}
