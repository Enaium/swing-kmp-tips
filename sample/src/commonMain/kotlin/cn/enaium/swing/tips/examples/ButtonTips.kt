package cn.enaium.swing.tips.examples

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cn.enaium.swing.components.JButton
import cn.enaium.swing.components.JLabel
import cn.enaium.swing.components.JRadioButton
import cn.enaium.swing.components.JSpinner
import cn.enaium.swing.components.JToggleButton
import cn.enaium.swing.theme.LocalSwingLookAndFeel
import cn.enaium.swing.tips.gallery.ColorSwatch
import cn.enaium.swing.tips.gallery.DemoRow
import cn.enaium.swing.tips.gallery.DemoSection
import cn.enaium.swing.tips.gallery.HintText
import cn.enaium.swing.tips.gallery.LabeledRow
import cn.enaium.swing.tips.gallery.OutputBox
import cn.enaium.swing.tips.gallery.ScrollableExample

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ButtonWidthTip() {
    var status by remember { mutableStateOf("Compare natural width and a fixed 120dp width.") }
    ScrollableExample {
        DemoSection("Natural and fixed widths") {
            DemoRow {
                JButton("default", { status = "Natural-width button clicked" })
                JButton("a", { status = "Short button clicked" })
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                JButton("120dp", { status = "Fixed-width button clicked" }, minWidth = 120.dp)
                JButton("xxx", { status = "Second fixed-width button clicked" }, minWidth = 120.dp)
                JButton("Right aligned", { status = "Right-aligned button clicked" }, minWidth = 120.dp, horizontalAlignment = Alignment.End)
            }
            HintText("The second row uses JButton.minWidth to make different labels share the same width.")
        }
        OutputBox(status)
    }
}

@Composable
fun DefaultButtonTip() {
    var defaultIndex by remember { mutableIntStateOf(0) }
    var status by remember { mutableStateOf("No button is the default yet.") }
    ScrollableExample(Modifier.onPreviewKeyEvent { event ->
        if (defaultIndex != 0 && (event.key == Key.Enter || event.key == Key.NumPadEnter)) {
            if (event.type == KeyEventType.KeyDown) status = "Button$defaultIndex activated"
            true
        } else false
    }) {
        DemoSection("JRootPane default button") {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                JRadioButton("null", defaultIndex == 0, { defaultIndex = 0 })
                JRadioButton("Button1", defaultIndex == 1, { defaultIndex = 1 })
                JRadioButton("Button2", defaultIndex == 2, { defaultIndex = 2 })
            }
            DemoRow {
                JButton(
                    "Button1",
                    { status = "Button1 activated" },
                    isDefault = defaultIndex == 1,
                )
                JButton(
                    "Button2",
                    { status = "Button2 activated" },
                    isDefault = defaultIndex == 2,
                )
            }
            HintText("Choose a default button and press Enter while a control in this example has focus.")
        }
        OutputBox(status)
    }
}

@Composable
fun MultiClickThreshholdTip() {
    var threshold by remember { mutableIntStateOf(300) }
    var clicks by remember { mutableIntStateOf(0) }
    var status by remember { mutableStateOf("Click the button repeatedly to see multi-click handling.") }
    ScrollableExample {
        DemoSection("Multi-click threshold") {
            LabeledRow("Threshold (ms):") {
                JSpinner(threshold, { threshold = it }, min = 0, max = 2000, step = 50, modifier = Modifier.width(100.dp))
            }
            DemoRow {
                JButton("click", {
                    clicks++
                    status = "Button activated $clicks time(s)"
                }, Modifier.pointerInput(threshold) {
                    var lastPress: Long? = null
                    awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
                        val interval = lastPress?.let { down.uptimeMillis - it }
                        lastPress = down.uptimeMillis
                        if (interval != null && interval < threshold) {
                            down.consume()
                            status = "Repeated press ignored after ${interval}ms"
                        }
                    }
                })
                JLabel("Clicks: $clicks")
            }
            HintText("Presses closer together than the threshold suppress repeated activations. A threshold of zero accepts every press.")
        }
        OutputBox(status)
    }
}

@Composable
fun ToggleButtonGroupTip() {
    var normal by remember { mutableIntStateOf(0) }
    var clearable by remember { mutableStateOf<Int?>(0) }
    ScrollableExample {
        DemoSection("Default ButtonGroup") {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("aaa", "bbb", "ccc").forEachIndexed { index, label ->
                    JToggleButton(label, normal == index, { normal = index })
                }
            }
            HintText("A normal group always keeps one toggle selected.")
        }
        DemoSection("Custom group that clears the selection") {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("aaa", "bbb", "ccc").forEachIndexed { index, label ->
                    JToggleButton(label, clearable == index, {
                        clearable = if (clearable == index) null else index
                    })
                }
            }
            HintText("Clicking the selected toggle again clears the group.")
        }
        OutputBox(
            "Default: ${listOf("aaa", "bbb", "ccc")[normal]}\n" +
                "Clearable: ${clearable?.let { listOf("aaa", "bbb", "ccc")[it] } ?: "none"}",
        )
    }
}

@Composable
fun ButtonGroupEmptySelectionTip() {
    val options = listOf("A", "B", "C")
    var selected by remember { mutableStateOf<Int?>(null) }
    var result by remember { mutableStateOf("Please select one of the options above.") }
    ScrollableExample {
        DemoSection("Custom ButtonGroup") {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                options.forEachIndexed { index, label ->
                    JToggleButton(label, selected == index, {
                        selected = if (selected == index) null else index
                    })
                }
            }
            DemoRow {
                JButton("check", {
                    result = selected?.let { "\"${options[it]}\" isSelected." }
                        ?: "Please select one of the options above."
                })
                HintText("The selection may intentionally be empty.")
            }
        }
        OutputBox(result)
    }
}

@Composable
fun RadioCardTip() {
    var selected by remember { mutableIntStateOf(0) }
    val look = LocalSwingLookAndFeel.current
    val cards = listOf(
        "Button title 001" to "1234567890\n123456789012345\n1234567890",
        "Button title 002" to "123456789090",
    )
    ScrollableExample {
        DemoSection("RadioCard with JToggleButton and JRadioButton") {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                cards.forEachIndexed { index, (title, help) ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(if (look.flat) 6.dp else 0.dp))
                            .background(
                                if (selected == index) look.colors.selectionBackground.copy(alpha = 0.15f)
                                else look.colors.fieldBackground,
                            )
                            .clickable { selected = index }
                            .padding(12.dp),
                    ) {
                        Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            JRadioButton("", selected == index, { selected = index })
                            Column {
                                JLabel(title, fontWeight = FontWeight.Bold)
                                JLabel(help, fontSize = 11.sp, color = look.colors.disabledForeground)
                            }
                        }
                    }
                }
            }
            HintText("A JRadioButton indicator is combined with a large clickable card.")
        }
        OutputBox("Selected card: ${cards[selected].first}")
    }
}

@Composable
fun FocusColorTip() {
    val look = LocalSwingLookAndFeel.current
    var text by remember { mutableStateOf("focus me") }
    ScrollableExample {
        DemoSection("Focus colour tokens") {
            DemoRow {
                ColorSwatch(look.colors.focusColor, Modifier.width(26.dp).height(18.dp))
                JLabel("focusColor")
                ColorSwatch(look.colors.fieldFocusedBorder, Modifier.width(26.dp).height(18.dp))
                JLabel("fieldFocusedBorder")
                ColorSwatch(look.colors.buttonFocusedBorder, Modifier.width(26.dp).height(18.dp))
                JLabel("buttonFocusedBorder")
            }
            HintText("Focus the text field or button below to see the theme's focus ring and border colours.")
            DemoRow {
                cn.enaium.swing.components.JTextField(
                    value = text,
                    onValueChange = { text = it },
                    modifier = Modifier.width(220.dp),
                )
                JButton("Button", {}, minWidth = 90.dp)
            }
        }
    }
}
