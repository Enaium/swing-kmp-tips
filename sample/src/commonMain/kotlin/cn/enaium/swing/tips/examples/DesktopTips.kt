package cn.enaium.swing.tips.examples

import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.absoluteOffset
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.zIndex
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cn.enaium.swing.components.JButton
import cn.enaium.swing.components.JCheckBox
import cn.enaium.swing.components.JDesktopPane
import cn.enaium.swing.components.JFrame
import cn.enaium.swing.components.JInternalFrame
import cn.enaium.swing.components.JLabel
import cn.enaium.swing.theme.LocalSwingLookAndFeel
import cn.enaium.swing.tips.gallery.DemoSection
import cn.enaium.swing.tips.gallery.HintText
import cn.enaium.swing.tips.gallery.ScrollableExample

@Composable
fun PaletteInternalFrameTip() {
    var paletteVisible by remember { mutableStateOf(true) }
    var editorVisible by remember { mutableStateOf(true) }
    ScrollableExample {
        DemoSection("Palette internal frame") {
            JCheckBox("Show palette", paletteVisible, { paletteVisible = it })
            if (!editorVisible) JButton("Open editor", { editorVisible = true })
            JDesktopPane(Modifier.fillMaxWidth().height(280.dp)) {
                if (paletteVisible) JInternalFrame(
                    title = "Palette",
                    modifier = Modifier.offset(x = 20.dp, y = 20.dp).size(150.dp, 128.dp).zIndex(1f),
                    resizable = false,
                    onClose = { paletteVisible = false },
                    content = {
                        Column(
                            Modifier.padding(8.dp),
                        ) {
                            JLabel("Colors", fontSize = 11.sp)
                            JLabel("Borders", fontSize = 11.sp)
                            JLabel("Components", fontSize = 11.sp)
                        }
                    },
                )
                if (editorVisible) JInternalFrame(
                    title = "Editor",
                    modifier = Modifier.offset(x = 120.dp, y = 80.dp),
                    onClose = { editorVisible = false },
                    content = {
                        JLabel("Main workspace", Modifier.padding(16.dp))
                    },
                )
            }
            HintText("A narrow internal frame can act as a palette next to a larger editor frame.")
        }
    }
}

@Composable
fun ShowDesktopTip() {
    var visible by remember { mutableStateOf(true) }
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("Show desktop") {
            JButton(if (visible) "Hide internal frame" else "Show internal frame", { visible = !visible })
            JDesktopPane(Modifier.fillMaxWidth().height(240.dp)) {
                if (visible) {
                    JInternalFrame(
                        title = "Internal frame",
                        modifier = Modifier.offset(x = 40.dp, y = 40.dp),
                        onClose = { visible = false },
                        content = {
                            JLabel("Visible workspace", Modifier.padding(16.dp))
                        },
                    )
                } else {
                    JLabel("Desktop is empty", Modifier.padding(16.dp), color = look.colors.disabledForeground)
                }
            }
            HintText("Hiding all internal frames exposes the desktop background.")
        }
    }
}

@Composable
fun DesktopMinOnScreenInsetsTip() {
    ScrollableExample {
        DemoSection("Desktop insets") {
            JDesktopPane(Modifier.fillMaxWidth().height(250.dp)) {
                BoxWithConstraints(Modifier.fillMaxSize()) {
                    val frameWidth = minOf(240.dp, maxWidth)
                    val visibleWidth = minOf(16.dp, frameWidth)
                    val left = visibleWidth - frameWidth
                    val right = maxWidth - visibleWidth
                    val bottom = (maxHeight - 28.dp).coerceAtLeast(0.dp)
                    var x by remember { mutableStateOf(12.dp) }
                    var y by remember { mutableStateOf(12.dp) }
                    JFrame(
                        title = "Edge frame",
                        decorated = true,
                        modifier = Modifier.absoluteOffset(x.coerceIn(left, right), y.coerceIn(0.dp, bottom))
                            .size(frameWidth, 140.dp)
                            .pointerInput(left, right, bottom) {
                                detectDragGestures { change, delta ->
                                    change.consume()
                                    x = (x.coerceIn(left, right) + delta.x.toDp()).coerceIn(left, right)
                                    y = (y.coerceIn(0.dp, bottom) + delta.y.toDp()).coerceIn(0.dp, bottom)
                                }
                            },
                    ) {
                        JLabel("Drag the frame toward a desktop edge.", Modifier.padding(12.dp))
                    }
                }
            }
            HintText("At least 16 dp of the frame and the height of its title bar stay within the desktop so you can drag it back.")
        }
    }
}
