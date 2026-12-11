package cn.enaium.swing.tips.examples

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import cn.enaium.swing.components.JLabel
import cn.enaium.swing.components.JTextArea
import cn.enaium.swing.components.JToolTip
import cn.enaium.swing.theme.LocalSwingLookAndFeel
import cn.enaium.swing.tips.gallery.DemoSection
import cn.enaium.swing.tips.gallery.HintText
import cn.enaium.swing.tips.gallery.ScrollableExample
import kotlin.math.roundToInt

@Composable
fun SelectableToolTipTip() {
    var text by remember { mutableStateOf("Selectable tooltip text: drag over this content.") }
    ScrollableExample {
        DemoSection("Selectable tooltip") {
            JTextArea(
                value = text,
                onValueChange = { text = it },
                enabled = true,
                editable = false,
                modifier = Modifier
                    .width(360.dp)
                    .height(72.dp)
                    .background(LocalSwingLookAndFeel.current.colors.tooltipBackground)
                    .padding(4.dp),
                rows = 3,
            )
            HintText("The tooltip-like surface keeps the text selectable and copyable.")
        }
    }
}

@Composable
fun DraggableToolTipTip() {
    var position by remember { mutableStateOf(Offset.Zero) }
    var bounds by remember { mutableStateOf(IntSize.Zero) }
    var bubble by remember { mutableStateOf(IntSize.Zero) }
    val maxX = (bounds.width - bubble.width).coerceAtLeast(0).toFloat()
    val maxY = (bounds.height - bubble.height).coerceAtLeast(0).toFloat()
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    ScrollableExample {
        DemoSection("Draggable tooltip") {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(190.dp)
                    .onSizeChanged { bounds = it }
                    .background(LocalSwingLookAndFeel.current.colors.fieldBackground),
            ) {
                Box(
                    Modifier
                        .offset {
                            IntOffset(position.x.coerceIn(0f, maxX).roundToInt(), position.y.coerceIn(0f, maxY).roundToInt())
                        }
                        .onSizeChanged { bubble = it }
                        .pointerInput(maxX, maxY, rtl) {
                            detectDragGestures { change, drag ->
                                change.consume()
                                val dx = if (rtl) -drag.x else drag.x
                                position = Offset(
                                    (position.x.coerceIn(0f, maxX) + dx).coerceIn(0f, maxX),
                                    (position.y.coerceIn(0f, maxY) + drag.y).coerceIn(0f, maxY),
                                )
                            }
                        },
                ) {
                    JToolTip("Drag this tooltip with the mouse.")
                }
            }
            HintText("The bubble follows pointer drags instead of a fixed popup position.")
        }
    }
}
