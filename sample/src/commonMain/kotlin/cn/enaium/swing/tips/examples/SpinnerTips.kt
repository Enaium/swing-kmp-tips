package cn.enaium.swing.tips.examples

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cn.enaium.swing.components.JComboBox
import cn.enaium.swing.components.JLabel
import cn.enaium.swing.components.JSpinner
import cn.enaium.swing.theme.LocalSwingLookAndFeel
import cn.enaium.swing.tips.gallery.DemoRow
import cn.enaium.swing.tips.gallery.DemoSection
import cn.enaium.swing.tips.gallery.HintText
import cn.enaium.swing.tips.gallery.LabeledRow
import cn.enaium.swing.tips.gallery.OutputBox
import cn.enaium.swing.tips.gallery.ScrollableExample

@Composable
private fun TipSpinner(
    value: Int,
    onValueChange: (Int) -> Unit,
    modifier: Modifier = Modifier,
    editable: Boolean = true,
    reverse: Boolean = false,
    padding: Int = 4,
    min: Int = Int.MIN_VALUE,
    max: Int = Int.MAX_VALUE,
) {
    val look = LocalSwingLookAndFeel.current
    val colors = look.colors
    fun adjust(delta: Int) {
        val next = value.toLong() + if (reverse) -delta else delta
        onValueChange(next.coerceIn(min.toLong(), max.toLong()).toInt())
    }
    Row(
        modifier = modifier
            .height(28.dp)
            .background(colors.fieldBackground)
            .border(1.dp, colors.fieldBorder)
            .padding(horizontal = padding.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (editable) {
            var draft by remember { mutableStateOf(value.toString()) }
            LaunchedEffect(value) { if (draft.toIntOrNull() != value) draft = value.toString() }
            BasicTextField(
                value = draft,
                onValueChange = { text ->
                    val number = text.toIntOrNull()
                    if (text.isEmpty() || text == "-" && min < 0 || number != null && number in min..max) {
                        draft = text
                        if (number != null) onValueChange(number)
                    }
                },
                modifier = Modifier.weight(1f).onFocusChanged { if (!it.isFocused) draft = value.toString() },
                textStyle = TextStyle(color = colors.fieldForeground, fontSize = 12.sp),
                cursorBrush = SolidColor(colors.fieldForeground),
                singleLine = true,
            )
        } else {
            JLabel("$value  (read-only)", Modifier.weight(1f), fontSize = 12.sp)
        }
        Column {
            SpinnerArrow("▲") { adjust(1) }
            SpinnerArrow("▼") { adjust(-1) }
        }
    }
}

@Composable
private fun SpinnerArrow(text: String, onClick: () -> Unit) {
    val look = LocalSwingLookAndFeel.current
    Box(
        Modifier
            .width(18.dp)
            .height(12.dp)
            .clip(androidx.compose.foundation.shape.RoundedCornerShape(if (look.flat) 2.dp else 0.dp))
            .background(look.colors.controlBackground)
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center,
    ) {
        JLabel(text, fontSize = 7.sp)
    }
}

@Composable
fun NumberEditorTip() {
    var value by remember { mutableIntStateOf(42) }
    ScrollableExample {
        DemoSection("Number editor") {
            LabeledRow("JSpinner:") {
                JSpinner(value, { value = it }, min = 0, max = 9999, step = 1, modifier = Modifier.width(120.dp))
                JLabel("formatted: ${value.toString().padStart(4, '0')}")
            }
            HintText("A number editor commits a parsed value and displays it with custom formatting.")
        }
        OutputBox("Value: $value")
    }
}

@Composable
fun ReverseDirectionSpinnerTip() {
    var normal by remember { mutableIntStateOf(5) }
    var reverse by remember { mutableIntStateOf(5) }
    ScrollableExample {
        DemoSection("Reverse spinner direction") {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Column {
                    JLabel("normal")
                    TipSpinner(normal, { normal = it }, Modifier.width(120.dp), min = 0, max = 10)
                }
                Column {
                    JLabel("reverse")
                    TipSpinner(reverse, { reverse = it }, Modifier.width(120.dp), reverse = true, min = 0, max = 10)
                }
            }
            HintText("The reverse variant swaps the increment and decrement attached to the arrows.")
        }
        OutputBox("Normal: $normal\nReverse: $reverse")
    }
}

@Composable
fun PartiallyNonEditableSpinnerTip() {
    var value by remember { mutableIntStateOf(12) }
    ScrollableExample {
        DemoSection("Partially non-editable spinner") {
            TipSpinner(value, { value = it }, Modifier.width(160.dp), editable = false)
            HintText("The value display is read-only while the arrow controls remain interactive.")
        }
        OutputBox("Value: $value")
    }
}

@Composable
fun InactiveSpinnerInsetsTip() {
    var value by remember { mutableIntStateOf(12) }
    var padding by remember { mutableIntStateOf(2) }
    ScrollableExample {
        DemoSection("Spinner insets") {
            LabeledRow("Horizontal padding:") {
                JSpinner(padding, { padding = it }, min = 0, max = 16, step = 1, modifier = Modifier.width(90.dp))
                JLabel("${padding}dp")
            }
            TipSpinner(value, { value = it }, Modifier.width(160.dp), padding = padding)
            HintText("The same value control can render with tighter or looser horizontal insets.")
        }
    }
}

@Composable
fun CalendarFieldStepSizeTip() {
    var field by remember { mutableIntStateOf(1) }
    val fields = listOf("Minutes", "Seconds", "Milliseconds")
    ScrollableExample {
        DemoSection("Calendar field step size") {
            LabeledRow("Field:") {
                JComboBox(fields, field, { field = it }, Modifier.width(150.dp))
            }
            listOf(false, true).forEach { custom ->
                var time by remember { mutableIntStateOf(0) }
                val step = when (field) {
                    0 -> 60000
                    1 -> if (custom) 30000 else 1000
                    else -> if (custom) 500 else 1
                }
                LabeledRow(if (custom) "Custom step:" else "Default step:") {
                    val minutes = (time / 60000).toString().padStart(2, '0')
                    val seconds = (time / 1000 % 60).toString().padStart(2, '0')
                    val millis = (time % 1000).toString().padStart(3, '0')
                    JLabel("$minutes:$seconds, $millis", Modifier.width(100.dp))
                    Column {
                        SpinnerArrow("▲") { time = (time + step) % 3600000 }
                        SpinnerArrow("▼") { time = (time - step + 3600000) % 3600000 }
                    }
                }
            }
            HintText("The custom spinner advances by 30 seconds or 500 milliseconds when that field is selected.")
        }
    }
}
