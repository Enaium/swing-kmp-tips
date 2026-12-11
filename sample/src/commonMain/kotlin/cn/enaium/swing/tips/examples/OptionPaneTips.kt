package cn.enaium.swing.tips.examples

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.unit.sp
import cn.enaium.swing.SwingBorder
import cn.enaium.swing.components.JButton
import cn.enaium.swing.components.JLabel
import cn.enaium.swing.components.JDialog
import cn.enaium.swing.components.JTextField
import cn.enaium.swing.components.JPanel
import cn.enaium.swing.theme.LocalSwingLookAndFeel
import cn.enaium.swing.tips.gallery.DemoSection
import cn.enaium.swing.tips.gallery.HintText
import cn.enaium.swing.tips.gallery.OutputBox
import cn.enaium.swing.tips.gallery.ScrollableExample

@Composable
private fun OptionPreview(
    message: String,
    buttons: List<String>,
    width: Int = 360,
    height: Int = 110,
    background: androidx.compose.ui.graphics.Color? = null,
) {
    val look = LocalSwingLookAndFeel.current
    var last by remember { mutableStateOf("No button selected.") }
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        JPanel(
            modifier = Modifier.widthIn(min = width.dp).height(height.dp),
            background = background ?: look.colors.panelBackground,
            border = SwingBorder.Line(look.colors.disabledForeground),
        ) {
            Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                JLabel(message, maxLines = 3)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    buttons.forEach { label ->
                        JButton(label, { last = label }, minWidth = 62.dp)
                    }
                }
            }
        }
        JLabel(last, fontSize = 11.sp, color = look.colors.disabledForeground)
        OutputBox(last)
    }
}

@Composable
fun OptionPaneMinimumSizeTip() {
    ScrollableExample {
        DemoSection("Option pane minimum size") {
            OptionPreview(
                message = "Hello world.",
                buttons = listOf("OK"),
                width = 280,
                height = 96,
            )
            HintText("A minimum size keeps short messages from producing a very small dialog.")
        }
    }
}

@Composable
fun OptionPaneBackgroundTip() {
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("Option pane background") {
            OptionPreview(
                message = "The option pane background follows the active theme.",
                buttons = listOf("OK", "Cancel"),
                background = look.colors.fieldBackground,
            )
            HintText("The preview uses the same field/panel colours as the dialog surface.")
        }
    }
}

@Composable
fun YesLastOptionPaneTip() {
    var affirmativeLast by remember { mutableStateOf<Boolean?>(null) }
    var result by remember { mutableStateOf("No input yet.") }
    ScrollableExample {
        DemoSection("Yes is the last option") {
            JButton("Default button order", { affirmativeLast = false })
            JButton("Affirmative button last", { affirmativeLast = true })
            OutputBox(result)
        }
    }
    val last = affirmativeLast ?: return
    fun cancel() {
        result = "Cancelled"
        affirmativeLast = null
    }
    JDialog(visible = true, onDismissRequest = ::cancel, title = "Input", resizable = false, width = 360.dp) {
        var input by remember { mutableStateOf("") }
        fun accept() {
            result = "Input: $input"
            affirmativeLast = null
        }
        Column(Modifier.fillMaxWidth().padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            JLabel("Enter a value")
            JTextField(input, { input = it }, Modifier.fillMaxWidth().onPreviewKeyEvent { event ->
                if (event.type == KeyEventType.KeyDown && (event.key == Key.Enter || event.key == Key.NumPadEnter)) {
                    accept()
                    true
                } else false
            })
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.End)) {
                if (last) JButton("Cancel", ::cancel)
                JButton("OK", ::accept, isDefault = true)
                if (!last) JButton("Cancel", ::cancel)
            }
        }
    }
}
