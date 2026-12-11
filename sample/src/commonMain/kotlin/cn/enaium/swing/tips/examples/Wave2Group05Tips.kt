package cn.enaium.swing.tips.examples

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.zIndex
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cn.enaium.swing.SwingOrientation
import cn.enaium.swing.components.JButton
import cn.enaium.swing.components.JCheckBox
import cn.enaium.swing.components.JComboBox
import cn.enaium.swing.components.JDesktopPane
import cn.enaium.swing.components.JFrame
import cn.enaium.swing.components.JInternalFrame
import cn.enaium.swing.components.JLabel
import cn.enaium.swing.components.JList
import cn.enaium.swing.components.JMenuBar
import cn.enaium.swing.components.JMenuItemModel
import cn.enaium.swing.components.JMenuModel
import cn.enaium.swing.components.JPasswordField
import cn.enaium.swing.components.JScrollPane
import cn.enaium.swing.components.JSpinner
import cn.enaium.swing.components.JTable
import cn.enaium.swing.components.JTableColumn
import cn.enaium.swing.components.JTextField
import cn.enaium.swing.components.JTree
import cn.enaium.swing.components.JTreeNode
import cn.enaium.swing.theme.LocalSwingLookAndFeel
import cn.enaium.swing.tips.gallery.DemoRow
import cn.enaium.swing.tips.gallery.DemoSection
import cn.enaium.swing.tips.gallery.HintText
import cn.enaium.swing.tips.gallery.LabeledRow
import cn.enaium.swing.tips.gallery.OutputBox
import cn.enaium.swing.tips.gallery.ScrollableExample
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
private fun MiniDeleteAction(onClick: () -> Unit) {
    JButton("✕", onClick, minWidth = 24.dp)
}

@Composable
fun CornerRibbonLabelTip() {
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("Corner ribbon label") {
            Box(Modifier.width(260.dp).height(110.dp).background(look.colors.fieldBackground)) {
                Canvas(Modifier.size(60.dp)) {
                    val p = androidx.compose.ui.graphics.Path().apply {
                        moveTo(0f, 0f); lineTo(size.width, 0f); lineTo(0f, size.height); close()
                    }
                    drawPath(p, look.colors.accent)
                }
                JLabel("NEW", Modifier.padding(6.dp), color = Color.White, fontSize = 10.sp)
                JLabel("Corner ribbon", Modifier.align(Alignment.Center), fontWeight = FontWeight.Bold)
            }
            HintText("A ribbon can be painted over a label without adding a Swing component.")
        }
    }
}

@Composable
fun CreateAnimatedGifTip() {
    val look = LocalSwingLookAndFeel.current
    val transition = rememberInfiniteTransition(label = "gif")
    val angle by transition.animateFloat(0f, 360f, infiniteRepeatable(tween(1200, easing = LinearEasing), RepeatMode.Restart), label = "angle")
    ScrollableExample {
        DemoSection("Animated GIF-style icon") {
            Canvas(Modifier.size(90.dp)) {
                drawArc(look.colors.accent, angle, 260f, false, style = Stroke(8.dp.toPx()))
                drawCircle(look.colors.controlShadow, 8.dp.toPx(), Offset(size.width / 2f, size.height / 2f))
            }
            HintText("A frame-driven animation replaces an animated GIF asset.")
        }
    }
}

@Composable
fun CreateFontTip() {
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("Font creation") {
            listOf(FontFamily.SansSerif, FontFamily.Serif, FontFamily.Monospace, FontFamily.Cursive).forEach { family ->
                BasicText(
                    text = "Hello Swing KMP — $family",
                    style = TextStyle(color = look.colors.foreground, fontSize = 18.sp, fontFamily = family),
                )
            }
            HintText("FontFamily and TextStyle create portable font samples.")
        }
    }
}

@Composable
fun CrossMenuMnemonicTip() {
    ScrollableExample {
        DemoSection("Cross menu mnemonic") {
            JMenuBar(
                listOf(
                    JMenuModel("File", listOf(
                        JMenuItemModel.Action("<html><u>N</u>ew</html>", {}),
                        JMenuItemModel.Action("<html><u>O</u>pen</html>", {}),
                    )),
                    JMenuModel("Edit", listOf(JMenuItemModel.Action("<html><u>C</u>opy</html>", {}))),
                ),
                modifier = Modifier.fillMaxWidth(),
            )
            HintText("Underlined mnemonics remain visible in the menu item labels.")
        }
    }
}

@Composable
fun CrossfadeTip() {
    val look = LocalSwingLookAndFeel.current
    var mix by remember { mutableFloatStateOf(0.5f) }
    ScrollableExample {
        DemoSection("Crossfade") {
            Box(Modifier.fillMaxWidth().height(120.dp)) {
                Box(Modifier.matchParentSize().background(look.colors.accent.copy(alpha = 1f - mix)))
                Box(Modifier.matchParentSize().background(Color(0xFF40B6E0).copy(alpha = mix)))
                JLabel("${(mix * 100).toInt()}%", Modifier.align(Alignment.Center), color = Color.White)
            }
            JSpinner((mix * 100).toInt(), { mix = it / 100f }, min = 0, max = 100, modifier = Modifier.width(100.dp))
            HintText("Two layers are cross-faded by complementary alpha values.")
        }
    }
}

@Composable
fun CubeTransitionTip() {
    val look = LocalSwingLookAndFeel.current
    var angle by remember { mutableFloatStateOf(0f) }
    ScrollableExample {
        DemoSection("Cube transition") {
            Box(Modifier.fillMaxWidth().height(130.dp), contentAlignment = Alignment.Center) {
                Box(
                    Modifier.width(180.dp).height(100.dp).graphicsLayer { rotationY = angle }
                        .background(if (angle < 90f) look.colors.accent else Color(0xFF40B6E0)),
                    contentAlignment = Alignment.Center,
                ) { JLabel(if (angle < 90f) "Front" else "Back", color = Color.White) }
            }
            JSpinner(angle.toInt(), { angle = it.toFloat() }, min = 0, max = 180, step = 10, modifier = Modifier.width(100.dp))
            HintText("graphicsLayer.rotationY provides the cube-flip visual.")
        }
    }
}

@Composable
fun CursorEndActionTip() {
    var text by remember { mutableStateOf("Clear me") }
    ScrollableExample {
        DemoSection("Cursor end action") {
            Row(verticalAlignment = Alignment.CenterVertically) {
                JTextField(text, { text = it }, Modifier.weight(1f))
                JButton("Clear", { text = "" }, minWidth = 64.dp)
            }
            HintText("A trailing action is placed directly after the editable field.")
        }
        OutputBox("Text: ${text.ifEmpty { "(empty)" }}")
    }
}

@Composable
fun CursorOfCellComponentTip() {
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("Cell component cursor") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(
                    Modifier.size(100.dp, 60.dp).background(look.colors.fieldBackground)
                        .pointerHoverIcon(PointerIcon.Hand), contentAlignment = Alignment.Center,
                ) { JLabel("Hand cursor") }
                Box(
                    Modifier.size(100.dp, 60.dp).background(look.colors.fieldBackground)
                        .pointerHoverIcon(PointerIcon.Crosshair), contentAlignment = Alignment.Center,
                ) { JLabel("Crosshair") }
            }
            HintText("pointerHoverIcon controls the cursor over a custom cell component.")
        }
    }
}

@Composable
fun CustomCursorTip() {
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("Custom cursor") {
            Box(
                Modifier.fillMaxWidth().height(150.dp).background(look.colors.fieldBackground)
                    .pointerHoverIcon(PointerIcon.Crosshair),
            )
            HintText("Move the pointer over the surface to see the crosshair cursor.")
        }
    }
}

@Composable
fun CustomDecoratedFrameTip() {
    ScrollableExample {
        DemoSection("Custom decorated frame") {
            JFrame(
                Modifier.fillMaxWidth().height(180.dp),
                title = "Decorated JFrame",
                decorated = true,
                closable = false,
            ) {
                JLabel("Custom title bar and border", Modifier.padding(16.dp))
            }
            HintText("The in-app JFrame can paint Swing window decorations.")
        }
    }
}

@Composable
fun CyclingSpinnerModelTip() {
    val values = listOf("Spring", "Summer", "Autumn", "Winter")
    var index by remember { mutableIntStateOf(0) }
    ScrollableExample {
        DemoSection("Cycling spinner model") {
            DemoRow {
                JButton("◀", { index = (index - 1 + values.size) % values.size }, minWidth = 32.dp)
                JLabel(values[index], fontSize = 16.sp)
                JButton("▶", { index = (index + 1) % values.size }, minWidth = 32.dp)
            }
            HintText("The model wraps at both ends.")
        }
    }
}

@Composable
fun DarkModeTip() {
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("Dark mode") {
            Box(Modifier.fillMaxWidth().height(140.dp).background(Color(0xFF202124))) {
                Column(Modifier.padding(12.dp)) {
                    JLabel("Dark surface", color = Color(0xFFE8EAED))
                    JLabel("Secondary text", color = Color(0xFF9AA0A6), fontSize = 11.sp)
                }
            }
            HintText("A dark palette is just another set of SwingColors tokens.")
        }
    }
}

@Composable
fun DashedBorderAnimationForSelectedCellsTip() {
    val look = LocalSwingLookAndFeel.current
    var dropdown by remember { mutableIntStateOf(0) }
    ScrollableExample {
        DemoSection("Animated dashed selected cell") {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                (0..5).forEach { index ->
                    val selected = dropdown == index
                    Box(
                        Modifier.size(54.dp).background(look.colors.fieldBackground)
                            .clickable { dropdown = index }
                            .border(2.dp, if (selected) look.colors.accent else look.colors.border)
                            .padding(8.dp),
                        contentAlignment = Alignment.Center,
                    ) { JLabel("$index") }
                }
            }
            HintText("The selected cell gets an accent border; animation can be applied with Canvas dash phases.")
        }
    }
}

@Composable
fun DashedLineTip() {
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("Dashed line") {
            Canvas(Modifier.fillMaxWidth().height(30.dp)) {
                drawLine(
                    color = look.colors.accent,
                    start = Offset(0f, size.height / 2),
                    end = Offset(size.width, size.height / 2),
                    strokeWidth = 2.dp.toPx(),
                    pathEffect = PathEffect.dashPathEffect(floatArrayOf(8.dp.toPx(), 6.dp.toPx())),
                )
            }
            HintText("PathEffect produces dashed separators and borders.")
        }
    }
}

@Composable
fun DateCellEditorTip() {
    var value by remember { mutableStateOf("2026-11-29") }
    ScrollableExample {
        DemoSection("Date cell editor") {
            JTextField(value, { value = it }, Modifier.width(220.dp))
            DemoRow {
                listOf("2026-11-29", "2026-12-01", "2027-01-15").forEach { date ->
                    JButton(date, { value = date }, minWidth = 110.dp)
                }
            }
            HintText("A text field plus date suggestions represents a table date editor.")
        }
        OutputBox(value)
    }
}

@Composable
fun DateChooserCellEditorTip() {
    val dates = remember { listOf("2026-11-29", "2026-11-30", "2026-12-01", "2026-12-02") }
    var index by remember { mutableIntStateOf(0) }
    ScrollableExample {
        DemoSection("Date chooser cell editor") {
            JComboBox(dates, index, { index = it }, modifier = Modifier.width(180.dp))
            HintText("A combo box of dates acts as an inline date chooser.")
        }
        OutputBox("Selected: ${dates[index]}")
    }
}

@Composable
fun DebugGraphicsTip() {
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("Debug graphics") {
            Canvas(Modifier.fillMaxWidth().height(130.dp)) {
                drawRect(look.colors.fieldBackground)
                val grid = 16.dp.toPx()
                var x = 0f
                while (x < size.width) { drawLine(look.colors.border.copy(alpha = 0.4f), Offset(x, 0f), Offset(x, size.height), 1f); x += grid }
                var y = 0f
                while (y < size.height) { drawLine(look.colors.border.copy(alpha = 0.4f), Offset(0f, y), Offset(size.width, y), 1f); y += grid }
                drawCircle(look.colors.accent, 14.dp.toPx(), Offset(size.width / 2f, size.height / 2f))
            }
            HintText("A grid and bounds overlay visualize drawing operations.")
        }
    }
}

@Composable
fun DecimalFormatSymbolsTip() {
    ScrollableExample {
        DemoSection("Decimal format symbols") {
            JLabel("1,234,567.89")
            JLabel("1.234.567,89")
            JLabel("1 234 567,89")
            HintText("Grouping and decimal separators differ by locale; the text stays explicit.")
        }
    }
}

@Composable
fun DefaultButtonFollowsFocusTip() {
    var focused by remember { mutableIntStateOf(0) }
    ScrollableExample {
        DemoSection("Default button follows focus") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                JButton("First", { focused = 0 }, modifier = Modifier.onFocusChanged { if (it.hasFocus) focused = 0 }, isDefault = focused == 0)
                JButton("Second", { focused = 1 }, modifier = Modifier.onFocusChanged { if (it.hasFocus) focused = 1 }, isDefault = focused == 1)
            }
            HintText("The default-button rendering moves to the most recently focused action.")
        }
        OutputBox("Active button: ${if (focused == 0) "First" else "Second"}")
    }
}

@Suppress("DEPRECATION")
@Composable
fun DefaultEditorKitTip() {
    val clipboard = LocalClipboardManager.current
    var value by remember { mutableStateOf(TextFieldValue("Select and use the buttons")) }
    var action by remember { mutableStateOf("No editor action yet.") }
    val selection = value.selection
    fun replaceSelection(replacement: String) {
        val text = value.text.replaceRange(selection.min, selection.max, replacement)
        value = TextFieldValue(text, TextRange(selection.min + replacement.length))
    }
    fun copySelection() {
        clipboard.setText(AnnotatedString(value.text.substring(selection.min, selection.max)))
    }
    ScrollableExample {
        DemoSection("DefaultEditorKit actions") {
            TipTextField(value, { value = it }, Modifier.fillMaxWidth())
            DemoRow {
                JButton("Cut", {
                    copySelection()
                    replaceSelection("")
                    action = "Cut selection"
                }, enabled = !selection.collapsed)
                JButton("Copy", {
                    copySelection()
                    action = "Copied selection"
                }, enabled = !selection.collapsed)
                JButton("Paste", {
                    val incoming = clipboard.getText()?.text
                    if (incoming != null) {
                        replaceSelection(incoming)
                        action = "Pasted clipboard text"
                    } else {
                        action = "Clipboard is empty"
                    }
                })
                JButton("Select all", {
                    value = value.copy(selection = TextRange(0, value.text.length))
                    action = "Selected all text"
                })
            }
            HintText("Cut and copy use the selected text. Paste replaces the selection or inserts at the caret.")
        }
        OutputBox(action)
    }
}

@Composable
fun DefaultFocusTip() {
    var first by remember { mutableStateOf("") }
    var second by remember { mutableStateOf("") }
    val initialFocus = remember { FocusRequester() }
    LaunchedEffect(Unit) { initialFocus.requestFocus() }
    ScrollableExample {
        DemoSection("Default focus") {
            JTextField(first, { first = it }, Modifier.width(220.dp).focusRequester(initialFocus), placeholder = "First")
            JTextField(second, { second = it }, Modifier.width(220.dp), placeholder = "Second")
            HintText("The first field requests focus when the example opens. Tab moves to the second field.")
        }
    }
}

@Composable
fun DefaultSortingColumnTip() {
    val rows = remember { listOf("Charlie", "Alpha", "Delta", "Bravo") }
    var descending by remember { mutableStateOf(false) }
    val sorted = if (descending) rows.sortedDescending() else rows.sorted()
    ScrollableExample {
        DemoSection("Default sorting column") {
            JCheckBox("Descending", descending, { descending = it })
            JScrollPane(Modifier.fillMaxWidth().height(170.dp), border = null) {
                JTable(
                    listOf(JTableColumn("Name", width = 180.dp)),
                    sorted.map { listOf(it) },
                    selectedRow = null,
                    onSelectedRowChange = {},
                )
            }
            HintText("The row order is sorted by the selected column before rendering.")
        }
    }
}

@Composable
fun DeleteButtonInCellTip() {
    var items by remember { mutableStateOf(listOf("Alpha", "Bravo", "Charlie", "Delta")) }
    ScrollableExample {
        DemoSection("Delete button in a cell") {
            JScrollPane(Modifier.fillMaxWidth().height(180.dp), border = null) {
                JList(
                    items = items,
                    selectedIndices = emptySet(),
                    onSelectionChange = {},
                    cell = { _, item ->
                        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                            JLabel(item, Modifier.weight(1f))
                            MiniDeleteAction { items = items - item }
                        }
                    },
                )
            }
            HintText("A custom cell can host a delete action while the list model stays hoisted.")
        }
    }
}

@Composable
fun DeleteKeyBeepTip() {
    var value by remember { mutableStateOf(TextFieldValue("12345")) }
    var suppress by remember { mutableStateOf(true) }
    var status by remember { mutableStateOf("No delete key pressed.") }
    ScrollableExample {
        DemoSection("Delete key feedback") {
            JCheckBox("Suppress boundary beep", suppress, { suppress = it })
            TipTextField(value, { next ->
                if (next.text.length <= 5) value = next else status = "Beep! Five-character limit"
            }, Modifier.width(240.dp), onKeyEvent = { event ->
                val boundary = value.selection.collapsed && when (event.key) {
                    Key.Backspace -> value.selection.start == 0
                    Key.Delete -> value.selection.end == value.text.length
                    else -> false
                }
                if (boundary && event.type == KeyEventType.KeyDown) {
                    status = if (suppress) "Boundary beep suppressed" else "Beep!"
                    true
                } else false
            })
            HintText("Press Backspace at the start or Delete at the end. Inside the text both keys edit normally.")
        }
        OutputBox(status)
    }
}

@Composable
fun DesktopTip() {
    val titles = remember { listOf("Editor", "Palette") }
    var frames by remember { mutableStateOf(titles) }
    var active by remember { mutableStateOf<String?>(titles.last()) }
    ScrollableExample {
        DemoSection("JDesktopPane") {
            JDesktopPane(Modifier.fillMaxWidth().height(240.dp)) {
                frames.forEach { title ->
                    key(title) {
                        val offset = if (title == "Editor") Modifier.offset(20.dp, 20.dp) else Modifier.offset(300.dp, 70.dp)
                        JInternalFrame(
                            title,
                            modifier = offset.zIndex(if (title == active) 1f else 0f),
                            selected = title == active,
                            onSelected = { active = title },
                            onClose = {
                                frames = frames - title
                                if (active == title) active = frames.lastOrNull()
                            },
                        ) {
                            JLabel("$title content", Modifier.padding(16.dp))
                        }
                    }
                }
            }
            if (frames.size < titles.size) {
                JButton("Restore frames", { frames = titles; active = titles.last() })
            }
            HintText("Multiple internal frames can be positioned inside a desktop pane.")
        }
    }
}

@Composable
fun DesktopIconSizeTip() {
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("Desktop icon size") {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                listOf(24, 48, 72).forEach { size ->
                    Box(
                        Modifier.size(size.dp).background(look.colors.accent.copy(alpha = 0.2f))
                            .border(1.dp, look.colors.accent),
                        contentAlignment = Alignment.Center,
                    ) { JLabel("$size", fontSize = 10.sp) }
                }
            }
            HintText("The icon slot size changes while the desktop remains the same.")
        }
    }
}

@Composable
fun DesktopIconTaskBarTip() {
    var selected by remember { mutableIntStateOf(0) }
    ScrollableExample {
        DemoSection("Desktop icon task bar") {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("Editor", "Palette", "Console").forEachIndexed { index, label ->
                    JButton(label, { selected = index }, isDefault = selected == index)
                }
            }
            JLabel("Active: ${listOf("Editor", "Palette", "Console")[selected]}", fontSize = 13.sp)
            HintText("The task bar selects which internal frame is active.")
        }
    }
}

@Composable
fun DesktopPaneDragModeTip() {
    var open by remember { mutableStateOf(true) }
    ScrollableExample {
        DemoSection("Desktop pane drag mode") {
            JDesktopPane(Modifier.fillMaxWidth().height(220.dp)) {
                if (open) {
                    JInternalFrame("Draggable", modifier = Modifier.offset(30.dp, 30.dp), onClose = { open = false }) {
                        JLabel("Drag me by the title bar", Modifier.padding(16.dp))
                    }
                } else {
                    JButton("New frame", { open = true })
                }
            }
            HintText("JInternalFrame tracks its own offset while dragging the title bar.")
        }
    }
}

@Composable
fun DesktopPropertyTip() {
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("Desktop property") {
            JLabel("Theme: ${look.name}")
            JLabel("Dark: ${look.dark}")
            JLabel("Font: ${look.metrics.fontSize}")
            HintText("Theme/desktop properties are exposed through SwingLookAndFeel.")
        }
    }
}

@Composable
fun DetailsViewFileChooserTip() {
    val look = LocalSwingLookAndFeel.current
    val files = listOf("README.md" to "2.8 KB", "logo.png" to "24 KB", "Main.kt" to "1.2 KB")
    ScrollableExample {
        DemoSection("Details file chooser") {
            Column(Modifier.fillMaxWidth().background(look.colors.fieldBackground)) {
                files.forEach { (name, size) ->
                    Row(Modifier.fillMaxWidth().height(28.dp).padding(horizontal = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        JLabel(name, Modifier.weight(1f))
                        JLabel(size, fontSize = 11.sp, color = look.colors.disabledForeground)
                    }
                }
            }
            HintText("A details-style file list shows the name and size without opening a dialog.")
        }
    }
}

@Composable
fun DetectScrollToBottomTip() {
    val scroll = androidx.compose.foundation.rememberScrollState()
    val atBottom = scroll.maxValue > 0 && scroll.value >= scroll.maxValue - 2
    ScrollableExample {
        DemoSection("Detect scroll to bottom") {
            JScrollPane(
                Modifier.fillMaxWidth().height(140.dp),
                border = null,
                verticalScrollState = scroll,
            ) {
                Box(Modifier.fillMaxWidth().height(500.dp).background(LocalSwingLookAndFeel.current.colors.fieldBackground)) {
                    JLabel("Scroll to the bottom", Modifier.padding(8.dp))
                }
            }
            JLabel(if (atBottom) "Reached the bottom" else "Not at the bottom", fontSize = 12.sp)
            HintText("ScrollState.value and maxValue detect the bottom edge.")
        }
    }
}

@Composable
fun DeviceNameTip() {
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("Device name") {
            JLabel("Compose Multiplatform")
            JLabel("Active theme: ${look.name}")
            JLabel("Font scale: ${look.metrics.fontSize}")
            HintText("Host device metadata is supplied by the platform layer; this page shows portable environment values.")
        }
    }
}

@Composable
fun DiagonalHeaderCellBorderTip() {
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("Diagonal header cell border") {
            Box(Modifier.size(180.dp, 80.dp).background(look.colors.tableHeaderBackground).border(1.dp, look.colors.border)) {
                Canvas(Modifier.matchParentSize()) {
                    drawLine(look.colors.border, Offset(0f, 0f), Offset(size.width, size.height), 1.5.dp.toPx())
                }
                JLabel("Header", Modifier.align(Alignment.Center), fontSize = 11.sp)
            }
            HintText("A diagonal line can be drawn inside a table header cell.")
        }
    }
}

@Composable
fun DiagonallySplitCellCalendarTip() {
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("Diagonally split calendar cell") {
            Box(Modifier.size(130.dp).background(look.colors.fieldBackground).border(1.dp, look.colors.border)) {
                Canvas(Modifier.matchParentSize()) {
                    val p = androidx.compose.ui.graphics.Path().apply {
                        moveTo(size.width, 0f); lineTo(size.width, size.height); lineTo(0f, size.height); close()
                    }
                    drawPath(p, look.colors.accent.copy(alpha = 0.25f))
                }
                JLabel("29", Modifier.padding(8.dp))
                JLabel("Holiday", Modifier.align(Alignment.BottomEnd).padding(8.dp), fontSize = 9.sp)
            }
            HintText("A diagonal split gives a calendar cell two visual regions.")
        }
    }
}

@Composable
fun DialTimePickerTip() {
    val look = LocalSwingLookAndFeel.current
    var hour by remember { mutableIntStateOf(10) }
    ScrollableExample {
        DemoSection("Dial time picker") {
            Box(Modifier.size(160.dp), contentAlignment = Alignment.Center) {
                Canvas(Modifier.fillMaxWidth().height(160.dp)) {
                    drawCircle(look.colors.fieldBackground)
                    drawCircle(look.colors.border, style = Stroke(2.dp.toPx()))
                    repeat(12) { index ->
                        val a = (index * 30 - 90) * PI / 180.0
                        val r = size.minDimension * 0.4f
                        drawCircle(look.colors.accent, 4.dp.toPx(), Offset(size.width / 2f + (cos(a) * r).toFloat(), size.height / 2f + (sin(a) * r).toFloat()))
                    }
                    val a = (hour * 30 - 90) * PI / 180.0
                    drawLine(look.colors.accent, Offset(size.width / 2f, size.height / 2f), Offset(size.width / 2f + (cos(a) * size.minDimension * 0.3f).toFloat(), size.height / 2f + (sin(a) * size.minDimension * 0.3f).toFloat()), 3.dp.toPx())
                }
            }
            JSpinner(hour, { hour = it % 12 }, min = 0, max = 11, modifier = Modifier.width(90.dp))
            HintText("A dial can be painted with Canvas and driven by a spinner.")
        }
    }
}

@Composable
fun DifferentCellHeightTip() {
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("Different cell heights") {
            Column(Modifier.fillMaxWidth().background(look.colors.fieldBackground)) {
                listOf(30 to "Compact row", 46 to "Medium row", 64 to "Tall row").forEach { (height, label) ->
                    Box(Modifier.fillMaxWidth().height(height.dp).border(1.dp, look.colors.border), contentAlignment = Alignment.CenterStart) {
                        JLabel(label, Modifier.padding(8.dp))
                    }
                }
            }
            HintText("A custom list can use a distinct height for each cell.")
        }
    }
}

@Composable
fun DigitColoredPasswordFieldTip() {
    var value by remember { mutableStateOf("1234") }
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("Digit-coloured password field") {
            JPasswordField(value, { value = it }, Modifier.width(220.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                value.forEach { digit ->
                    val color = when (digit) {
                        in '0'..'3' -> Color(0xFFE04B4B)
                        in '4'..'6' -> Color(0xFFE2A53A)
                        else -> Color(0xFF2E9E5B)
                    }
                    Box(Modifier.size(14.dp).background(color), contentAlignment = Alignment.Center) {
                        JLabel(digit.toString(), color = Color.White, fontSize = 9.sp)
                    }
                }
            }
            HintText("The visual digit colours are derived from the hoisted password text.")
        }
    }
}

@Composable
fun DirectoryBreadcrumbTip() {
    var path by remember { mutableStateOf("Documents/Projects/SwingKMP") }
    ScrollableExample {
        DemoSection("Directory breadcrumb") {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                path.split("/").forEachIndexed { index, part ->
                    JButton(part, { path = path.split("/").take(index + 1).joinToString("/") }, minWidth = 0.dp)
                    if (index < path.split("/").lastIndex) JLabel("/")
                }
            }
            HintText("Each breadcrumb segment is a button that truncates the path.")
        }
        OutputBox(path)
    }
}

@Composable
fun DirectoryTreeTip() {
    val root = remember {
        JTreeNode("Documents", listOf(
            JTreeNode("Projects", listOf(JTreeNode("SwingKMP"), JTreeNode("Kotlin"))),
            JTreeNode("Images", listOf(JTreeNode("logo.png"), JTreeNode("screenshot.png"))),
        ))
    }
    ScrollableExample {
        DemoSection("Directory tree") {
            JScrollPane(Modifier.fillMaxWidth().height(220.dp), border = null) {
                JTree(root = root, expandedNodes = setOf(root, root.children[0]))
            }
            HintText("A directory hierarchy is represented by a normal JTreeNode model.")
        }
    }
}

@Composable
fun DisableAnimatedGifTip() {
    val look = LocalSwingLookAndFeel.current
    var animate by remember { mutableStateOf(true) }
    val transition = rememberInfiniteTransition(label = "disable-gif")
    val angle by transition.animateFloat(0f, 360f, infiniteRepeatable(tween(1200, easing = LinearEasing)), label = "disable-gif-angle")
    ScrollableExample {
        DemoSection("Disable animated GIF") {
            JCheckBox("Animate", animate, { animate = it })
            Canvas(Modifier.size(90.dp)) {
                drawArc(look.colors.accent, if (animate) angle else 0f, 260f, false, style = androidx.compose.ui.graphics.drawscope.Stroke(8.dp.toPx()))
            }
            HintText("The animation phase is ignored when the animated toggle is off.")
        }
    }
}
