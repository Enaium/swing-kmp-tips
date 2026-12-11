package cn.enaium.swing.tips.examples

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.selection.LocalTextSelectionColors
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isCtrlPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cn.enaium.swing.components.JLabel
import cn.enaium.swing.components.JPasswordField
import cn.enaium.swing.components.JTextArea
import cn.enaium.swing.components.JTextField
import cn.enaium.swing.theme.LocalSwingLookAndFeel
import cn.enaium.swing.tips.gallery.DemoRow
import cn.enaium.swing.tips.gallery.DemoSection
import cn.enaium.swing.tips.gallery.HintText
import cn.enaium.swing.tips.gallery.OutputBox
import cn.enaium.swing.tips.gallery.ScrollableExample

@Composable
fun MonospacedTextFieldTip() {
    var value by remember { mutableStateOf(TextFieldValue("val answer = 42")) }
    ScrollableExample {
        DemoSection("Monospaced text field") {
            TipTextField(
                value = value,
                onValueChange = { value = it },
                fontFamily = FontFamily.Monospace,
            )
            HintText("A monospaced family makes code-like input align by character.")
        }
        OutputBox(value.text)
    }
}

@Composable
fun NumericTextFieldTip() {
    var value by remember { mutableStateOf("123") }
    ScrollableExample {
        DemoSection("Numeric text field") {
            JTextField(
                value = value,
                onValueChange = { input -> value = input.filter { it.isDigit() } },
                modifier = Modifier.width(240.dp),
                placeholder = "Only digits",
            )
            HintText("The onValueChange callback filters every non-digit character.")
        }
        OutputBox("Number: ${value.ifEmpty { "(empty)" }}")
    }
}

@Composable
fun ExpandableTextFieldTip() {
    var value by remember { mutableStateOf("Type several lines…") }
    ScrollableExample {
        DemoSection("Expandable text field") {
            JTextArea(
                value = value,
                onValueChange = { value = it },
                modifier = Modifier.fillMaxWidth(),
                rows = 2,
            )
            HintText("The text area grows with its content, like an expandable JTextField.")
        }
    }
}

@Composable
fun NoWrapTextPaneTip() {
    val look = LocalSwingLookAndFeel.current
    val text = "A long line that should stay on one line and scroll horizontally: " +
        "supercalifragilisticexpialidocious"
    ScrollableExample {
        DemoSection("No-wrap text pane") {
            androidx.compose.foundation.layout.Box(
                Modifier
                    .fillMaxWidth()
                    .background(look.colors.fieldBackground)
                    .padding(8.dp)
                    .horizontalScroll(androidx.compose.foundation.rememberScrollState()),
            ) {
                BasicText(
                    text = text,
                    style = TextStyle(
                        color = look.colors.fieldForeground,
                        fontSize = look.metrics.fontSize,
                        fontFamily = FontFamily.Monospace,
                    ),
                )
            }
            HintText("The text keeps one long line; a horizontal scroll state exposes the overflow.")
        }
    }
}

@Composable
fun DisabledTextColorTip() {
    val look = LocalSwingLookAndFeel.current
    var enabledText by remember { mutableStateOf("Enabled") }
    ScrollableExample {
        DemoSection("Disabled text colour") {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                JTextField(enabledText, { enabledText = it }, Modifier.width(180.dp))
                JTextField("Disabled", {}, Modifier.width(180.dp), enabled = false)
            }
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                BasicText("disabledForeground", style = TextStyle(color = look.colors.disabledForeground, fontSize = 12.sp))
                BasicText(look.colors.disabledForeground.toString(), style = TextStyle(color = look.colors.disabledForeground, fontSize = 11.sp))
            }
            HintText("Disabled text fields use the disabledForeground colour token.")
        }
    }
}

@Composable
fun AnchorTextColorTip() {
    ScrollableExample {
        DemoSection("Anchor text colour") {
            JLabel("<html><a href=\"#\">Default link</a><br><font color='#c0392b'><a href=\"#\">Coloured link</a></font></html>")
            JLabel("<html>Inline <a href=\"#\">link</a> inside normal text.</html>")
            HintText("The HTML subset styles anchors with the theme's link colour.")
        }
    }
}

@Composable
fun SelectedTextColorTip() {
    var value by remember { mutableStateOf(TextFieldValue("Select a range of this text")) }
    val look = LocalSwingLookAndFeel.current
    val colors = TextSelectionColors(
        handleColor = look.colors.selectionBackground,
        backgroundColor = look.colors.selectionBackground.copy(alpha = 0.35f),
    )
    ScrollableExample {
        DemoSection("Selected text colour") {
            CompositionLocalProvider(LocalTextSelectionColors provides colors) {
                TipTextField(value, { value = it })
            }
            HintText("LocalTextSelectionColors overrides the selection highlight for this field.")
        }
    }
}

@Composable
fun NonEditableTextFieldCaretTip() {
    var value by remember { mutableStateOf(TextFieldValue("Read-only, but the caret is visible")) }
    ScrollableExample {
        DemoSection("Read-only text field caret") {
            TipTextField(value, { value = it }, readOnly = true)
            HintText("BasicTextField readOnly keeps navigation and selection while rejecting edits.")
        }
    }
}

@Composable
fun InsertTabIntoTextFieldTip() {
    var value by remember { mutableStateOf(TextFieldValue("code")) }
    ScrollableExample {
        DemoSection("Insert tab into text field") {
            TipTextField(
                value = value,
                onValueChange = { value = it },
                onKeyEvent = { event ->
                    if (event.type == KeyEventType.KeyDown && event.key == Key.I && event.isCtrlPressed) {
                        val at = value.selection.end
                        value = TextFieldValue(
                            text = value.text.replaceRange(at, at, "\t"),
                            selection = TextRange(at + 1),
                        )
                        true
                    } else {
                        false
                    }
                },
            )
            HintText("Press Ctrl+I to insert a tab at the caret. Tab moves focus to the next control.")
        }
        OutputBox("Text: ${value.text.replace("\t", "\\t")}")
    }
}

@Composable
fun ShowHidePasswordFieldTip() {
    var value by remember { mutableStateOf("secret") }
    ScrollableExample {
        DemoSection("Show/hide password field") {
            DemoRow {
                JPasswordField(
                    value = value,
                    onValueChange = { value = it },
                    modifier = Modifier.width(240.dp),
                    showRevealButton = true,
                )
                JLabel("use the eye button")
            }
            HintText("JPasswordField exposes a reveal affordance; the value stays in hoisted state.")
        }
        OutputBox("Length: ${value.length}")
    }
}
