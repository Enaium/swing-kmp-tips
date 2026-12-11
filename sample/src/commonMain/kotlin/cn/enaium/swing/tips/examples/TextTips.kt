package cn.enaium.swing.tips.examples

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import cn.enaium.swing.components.JButton
import cn.enaium.swing.components.JCheckBox
import cn.enaium.swing.components.JComboBox
import cn.enaium.swing.components.JLabel
import cn.enaium.swing.components.JPasswordField
import cn.enaium.swing.components.JSpinner
import cn.enaium.swing.components.JTextField
import cn.enaium.swing.theme.LocalSwingLookAndFeel
import cn.enaium.swing.tips.gallery.DemoRow
import cn.enaium.swing.tips.gallery.DemoSection
import cn.enaium.swing.tips.gallery.HintText
import cn.enaium.swing.tips.gallery.LabeledRow
import cn.enaium.swing.tips.gallery.OutputBox
import cn.enaium.swing.tips.gallery.ScrollableExample

@Composable
fun CaretColorTip() {
    var index by remember { mutableIntStateOf(1) }
    var value by remember { mutableStateOf(TextFieldValue("Caret colour example")) }
    val look = LocalSwingLookAndFeel.current
    val colors = listOf(
        "Theme foreground" to look.colors.fieldForeground,
        "Red" to Color(0xFFE04B4B),
        "Blue" to Color(0xFF2675BF),
        "Green" to Color(0xFF2E9E5B),
    )
    ScrollableExample {
        DemoSection("Caret colour") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                JComboBox(colors.map { it.first }, index, { index = it }, modifier = Modifier.width(190.dp))
                JLabel("Focus the field to see the caret colour.")
            }
            TipTextField(value, { value = it }, caretColor = colors[index].second)
            HintText("BasicTextField.cursorBrush controls the caret colour in the KMP implementation.")
        }
    }
}

@Composable
fun CaretPositionTip() {
    var value by remember { mutableStateOf(TextFieldValue("Move my caret")) }
    val caret = value.selection.end
    ScrollableExample {
        DemoSection("Caret position") {
            TipTextField(value, { value = it })
            DemoRow {
                JButton("◀", {
                    val position = (value.selection.end - 1).coerceAtLeast(0)
                    value = value.copy(selection = TextRange(position))
                }, minWidth = 38.dp)
                JButton("▶", {
                    val position = (value.selection.end + 1).coerceAtMost(value.text.length)
                    value = value.copy(selection = TextRange(position))
                }, minWidth = 38.dp)
                JButton("End", {
                    value = value.copy(selection = TextRange(value.text.length))
                }, minWidth = 56.dp)
            }
            HintText("Selection is hoisted as TextFieldValue.selection, mirroring Caret#setDot.")
        }
        OutputBox("Caret index: $caret / ${value.text.length}")
    }
}

@Composable
fun HideCaretTip() {
    var hidden by remember { mutableStateOf(false) }
    var value by remember { mutableStateOf(TextFieldValue("Click the field")) }
    ScrollableExample {
        DemoSection("Hide caret") {
            JCheckBox("Hide caret", hidden, { hidden = it })
            TipTextField(
                value = value,
                onValueChange = { value = it },
                caretColor = if (hidden) Color.Transparent else LocalSwingLookAndFeel.current.colors.fieldForeground,
            )
            HintText("A transparent cursor brush hides the caret while keeping the field editable.")
        }
    }
}

@Composable
fun SelectAllTip() {
    var value by remember { mutableStateOf(TextFieldValue("Select all of this text")) }
    var lastAction by remember { mutableStateOf("Press Ctrl+A or use the button.") }
    ScrollableExample {
        DemoSection("Select all") {
            TipTextField(
                value = value,
                onValueChange = { value = it },
                onKeyEvent = { event ->
                    if (event.type == KeyEventType.KeyDown && event.key == Key.A &&
                        event.isCtrlPressed
                    ) {
                        value = value.copy(selection = TextRange(0, value.text.length))
                        lastAction = "Ctrl+A selected ${value.text.length} characters"
                        true
                    } else {
                        false
                    }
                },
            )
            DemoRow {
                JButton("Select all", {
                    value = value.copy(selection = TextRange(0, value.text.length))
                    lastAction = "Selected ${value.text.length} characters"
                })
                JLabel("Selection: ${value.selection.start}..${value.selection.end}")
            }
            HintText("The field keeps the full TextFieldValue so selection can be changed programmatically.")
        }
        OutputBox(lastAction)
    }
}

@Composable
fun SelectAllButtonTip() {
    var value by remember { mutableStateOf(TextFieldValue("Select all with a button")) }
    ScrollableExample {
        DemoSection("JButton select all") {
            TipTextField(value, { value = it })
            DemoRow {
                JButton("Select all", {
                    value = value.copy(selection = TextRange(0, value.text.length))
                })
                JButton("Clear selection", {
                    val caret = value.selection.end.coerceIn(0, value.text.length)
                    value = value.copy(selection = TextRange(caret))
                })
            }
            HintText("This variant moves all selection handling into an external JButton.")
        }
        OutputBox("Selected ${value.selection.length} characters")
    }
}

@Composable
fun TextFieldActionListenerTip() {
    var value by remember { mutableStateOf(TextFieldValue("Type and press Enter")) }
    var actions by remember { mutableIntStateOf(0) }
    var message by remember { mutableStateOf("No action yet.") }
    ScrollableExample {
        DemoSection("Action listener") {
            TipTextField(
                value = value,
                onValueChange = { value = it },
                onKeyEvent = { event ->
                    if (event.type == KeyEventType.KeyDown && event.key == Key.Enter) {
                        actions += 1
                        message = "Enter action #$actions: \"${value.text}\""
                        true
                    } else {
                        false
                    }
                },
            )
            HintText("The Enter key is handled at the field edge, equivalent to JTextField#addActionListener.")
        }
        OutputBox(message)
    }
}

@Composable
fun TextFieldMarginTip() {
    var margin by remember { mutableIntStateOf(8) }
    var value by remember { mutableStateOf(TextFieldValue("TextField margin")) }
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("Text field margin") {
            LabeledRow("Margin:") {
                JSpinner(margin, { margin = it }, min = 0, max = 28, step = 2, modifier = Modifier.width(90.dp))
                JLabel("${margin}dp")
            }
            Box(
                Modifier
                    .fillMaxWidth()
                    .background(look.colors.fieldBackground)
                    .border(1.dp, look.colors.fieldBorder)
                    .padding(margin.dp),
            ) {
                BasicTextField(
                    value = value,
                    onValueChange = { value = it },
                    modifier = Modifier.fillMaxWidth(),
                    textStyle = TextStyle(
                        color = look.colors.fieldForeground,
                        fontSize = look.metrics.fontSize,
                        fontFamily = look.metrics.fontFamily,
                    ),
                    cursorBrush = SolidColor(look.colors.fieldForeground),
                    singleLine = true,
                )
            }
            HintText("Padding is applied outside the editable text while the frame remains fixed.")
        }
    }
}

@Composable
fun PasswordViewTip() {
    var value by remember { mutableStateOf("password") }
    var showReveal by remember { mutableStateOf(true) }
    ScrollableExample {
        DemoSection("Password reveal button") {
            JCheckBox("Show reveal button", showReveal, { showReveal = it })
            JPasswordField(
                value = value,
                onValueChange = { value = it },
                modifier = Modifier.width(260.dp),
                showRevealButton = showReveal,
            )
            HintText("Use the eye button to switch between the mask and plain text.")
        }
        OutputBox("Password length: ${value.length}")
    }
}

@Composable
fun WatermarkInTextFieldTip() {
    var empty by remember { mutableStateOf("") }
    var filled by remember { mutableStateOf("Filled text") }
    ScrollableExample {
        DemoSection("Placeholder / watermark") {
            JTextField(empty, { empty = it }, Modifier.fillMaxWidth(), placeholder = "Search")
            JTextField(filled, { filled = it }, Modifier.fillMaxWidth(), placeholder = "Search")
            HintText("The placeholder is shown only while the field is empty.")
        }
        OutputBox("Empty: \"$empty\"\nFilled: \"$filled\"")
    }
}
