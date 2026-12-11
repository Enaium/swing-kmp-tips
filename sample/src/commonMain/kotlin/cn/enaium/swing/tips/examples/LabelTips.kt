package cn.enaium.swing.tips.examples

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isAltPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cn.enaium.swing.components.JLabel
import cn.enaium.swing.components.JTextField
import cn.enaium.swing.theme.LocalSwingLookAndFeel
import cn.enaium.swing.tips.gallery.DemoRow
import cn.enaium.swing.tips.gallery.DemoSection
import cn.enaium.swing.tips.gallery.HintText
import cn.enaium.swing.tips.gallery.OutputBox
import cn.enaium.swing.tips.gallery.ScrollableExample

@Composable
fun AlignedLabelTip() {
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("Horizontal label alignment") {
            listOf(
                Alignment.Start to "Leading",
                Alignment.CenterHorizontally to "Center",
                Alignment.End to "Trailing",
            ).forEach { (alignment, text) ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    JLabel(text, modifier = Modifier.width(80.dp))
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .background(look.colors.fieldBackground)
                            .padding(6.dp),
                    ) {
                        JLabel(text, Modifier.fillMaxWidth(), horizontalAlignment = alignment)
                    }
                }
            }
            HintText("JLabel horizontalAlignment controls the text inside its allocated width.")
        }
    }
}

@Composable
fun HtmlLabelTextTip() {
    ScrollableExample {
        DemoSection("HTML text in JLabel") {
            JLabel("<html><b>Bold</b>, <i>italic</i>, <u>underline</u><br>and a second line.</html>")
            JLabel("<html><font color='#c0392b'>Red</font> <font color='#2675bf'>blue</font> text</html>")
            HintText("The Swing KMP HTML subset renders common label markup without AWT.")
        }
    }
}

@Composable
fun HtmlDisableTip() {
    ScrollableExample {
        DemoSection("Disabled HTML label") {
            JLabel("<html>Enabled <a href=\"#\">link</a></html>")
            JLabel("<html>Disabled <a href=\"#\">link</a></html>", enabled = false)
            HintText("A disabled label uses the theme's disabled foreground while preserving its HTML structure.")
        }
    }
}

@Composable
fun BlinkLabelTip() {
    val transition = rememberInfiniteTransition(label = "blink-label")
    val alpha by transition.animateFloat(
        initialValue = 1f,
        targetValue = 0.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(700, easing = LinearEasing),
            repeatMode = RepeatMode.Reverse,
        ),
        label = "label-alpha",
    )
    val color = LocalSwingLookAndFeel.current.colors.foreground
    ScrollableExample {
        DemoSection("Blinking label") {
            JLabel(
                "<html><b>Blinking label</b> — this text fades in and out.</html>",
                color = color.copy(alpha = alpha),
                fontSize = 16.sp,
            )
            HintText("The original Swing tip uses a Timer; this KMP version uses Compose animation.")
        }
    }
}

@Composable
fun AllFontsTip() {
    val look = LocalSwingLookAndFeel.current
    val families = listOf(
        "SansSerif" to FontFamily.SansSerif,
        "Serif" to FontFamily.Serif,
        "Monospace" to FontFamily.Monospace,
        "Cursive" to FontFamily.Cursive,
    )
    ScrollableExample {
        DemoSection("Font families") {
            families.forEach { (name, family) ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    JLabel(name, modifier = Modifier.width(100.dp))
                    BasicText(
                        text = "The quick brown fox jumps over the lazy dog 0123456789",
                        style = TextStyle(
                            color = look.colors.foreground,
                            fontSize = 15.sp,
                            fontFamily = family,
                        ),
                    )
                }
            }
            HintText("Compose exposes portable generic font families; the host platform supplies the actual face.")
        }
    }
}

@Composable
fun LabelForDisplayedMnemonicTip() {
    var text by remember { mutableStateOf("") }
    val focusRequester = remember { FocusRequester() }
    ScrollableExample(Modifier.onPreviewKeyEvent { event ->
        if (event.key == Key.N && event.isAltPressed && event.type == KeyEventType.KeyDown) {
            focusRequester.requestFocus()
            true
        } else false
    }) {
        DemoSection("Displayed mnemonic") {
            DemoRow {
                Box(Modifier.clickable { focusRequester.requestFocus() }) {
                    JLabel("<html><u>N</u>ame:</html>")
                }
                JTextField(
                    value = text,
                    onValueChange = { text = it },
                    modifier = Modifier.width(260.dp).focusRequester(focusRequester),
                )
            }
            HintText("Click Name or press Alt+N within the example to focus the field.")
        }
        OutputBox("Name: ${text.ifEmpty { "(empty)" }}")
    }
}

@Composable
fun HtmlColorCodesTip() {
    ScrollableExample {
        DemoSection("HTML colour codes") {
            JLabel("<html><font color='#e74c3c'>#e74c3c</font> red</html>")
            JLabel("<html><font color='#2ecc71'>#2ecc71</font> green</html>")
            JLabel("<html><font color='#3498db'>#3498db</font> blue</html>")
            JLabel("<html><span style='background-color:#f1c40f;'>highlighted</span></html>")
            HintText("Basic HTML colours and inline spans are supported by the built-in HTML subset.")
        }
    }
}
