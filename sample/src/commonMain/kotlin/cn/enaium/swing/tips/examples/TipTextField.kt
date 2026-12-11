package cn.enaium.swing.tips.examples

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.key.KeyEvent
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import cn.enaium.swing.theme.LocalSwingLookAndFeel

/**
 * A small BasicTextField wrapper used by the text-component tips.
 *
 * It keeps caret color, selection and Enter handling under the example's
 * control while using the active Swing KMP theme for its frame.
 */
@Composable
fun TipTextField(
    value: TextFieldValue,
    onValueChange: (TextFieldValue) -> Unit,
    modifier: Modifier = Modifier,
    caretColor: Color = LocalSwingLookAndFeel.current.colors.fieldForeground,
    enabled: Boolean = true,
    placeholder: String? = null,
    focusRequester: FocusRequester? = null,
    readOnly: Boolean = false,
    fontFamily: androidx.compose.ui.text.font.FontFamily? = null,
    onKeyEvent: ((KeyEvent) -> Boolean)? = null,
) {
    val look = LocalSwingLookAndFeel.current
    val colors = look.colors
    var focused by remember { mutableStateOf(false) }
    val style = TextStyle(
        color = if (enabled) colors.fieldForeground else colors.disabledForeground,
        fontSize = look.metrics.fontSize,
        fontFamily = fontFamily ?: look.metrics.fontFamily,
    )
    val base = Modifier
        .fillMaxWidth()
        .background(colors.fieldBackground)
        .border(
            width = 1.dp,
            color = if (focused) colors.fieldFocusedBorder else colors.fieldBorder,
        )
    val focusModifier = if (focusRequester != null) Modifier.focusRequester(focusRequester) else Modifier
    var readOnlyLayout by remember { mutableStateOf<TextLayoutResult?>(null) }
    val keyModifier = if (onKeyEvent != null) Modifier.onPreviewKeyEvent(onKeyEvent) else Modifier
    BasicTextField(
        value = value,
        onValueChange = onValueChange,
        modifier = modifier
            .then(base)
            .then(focusModifier)
            .then(keyModifier)
            .onFocusChanged { focused = it.isFocused },
        textStyle = style,
        enabled = enabled,
        readOnly = readOnly,
        singleLine = true,
        onTextLayout = { if (readOnly) readOnlyLayout = it },
        cursorBrush = SolidColor(caretColor),
        decorationBox = { innerTextField ->
            Box(Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 5.dp)) {
                if (value.text.isEmpty() && placeholder != null) {
                    BasicText(placeholder, style = style.copy(color = colors.disabledForeground))
                }
                if (readOnly) {
                    BoxWithConstraints(Modifier.fillMaxWidth()) {
                        Box(Modifier.horizontalScroll(rememberScrollState()).widthIn(min = maxWidth).drawWithContent {
                            drawContent()
                            if (focused && value.selection.collapsed) {
                                val layout = readOnlyLayout ?: return@drawWithContent
                                val caret = layout.getCursorRect(value.selection.end.coerceAtMost(layout.layoutInput.text.length))
                                val x = caret.left.coerceIn(0f, (size.width - 1.dp.toPx()).coerceAtLeast(0f))
                                drawLine(caretColor, Offset(x, caret.top), Offset(x, caret.bottom), 2.dp.toPx())
                            }
                        }) { innerTextField() }
                    }
                } else {
                    innerTextField()
                }
            }
        },
    )
}
