package cn.enaium.swing.tips.examples

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.isSecondaryPressed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.unit.round
import androidx.compose.ui.window.Popup
import androidx.compose.ui.window.PopupProperties
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cn.enaium.swing.components.JButton
import cn.enaium.swing.components.JLabel
import cn.enaium.swing.components.JMenuItemModel
import cn.enaium.swing.components.JPopupMenu
import cn.enaium.swing.components.JTextField
import cn.enaium.swing.theme.LocalSwingLookAndFeel
import cn.enaium.swing.tips.gallery.DemoRow
import cn.enaium.swing.tips.gallery.DemoSection
import cn.enaium.swing.tips.gallery.HintText
import cn.enaium.swing.tips.gallery.OutputBox
import cn.enaium.swing.tips.gallery.ScrollableExample

@Composable
private fun MenuButton(
    label: String,
    entries: List<JMenuItemModel>,
    modifier: Modifier = Modifier,
    minWidth: Int = 160,
) {
    var open by remember { mutableStateOf(false) }
    var buttonHeight by remember { mutableIntStateOf(0) }
    Box(modifier) {
        JButton(label, { open = !open }, Modifier.onSizeChanged { buttonHeight = it.height }, minWidth = 180.dp)
        JPopupMenu(
            entries = entries,
            visible = open,
            onDismissRequest = { open = false },
            offset = IntOffset(0, buttonHeight),
            minWidth = minWidth.dp,
        )
    }
}

@Composable
internal fun TipMenuPopupButton(label: String, content: @Composable (dismiss: () -> Unit) -> Unit) {
    val colors = LocalSwingLookAndFeel.current.colors
    var open by remember { mutableStateOf(false) }
    var buttonHeight by remember { mutableIntStateOf(0) }
    Box {
        JButton(label, { open = true }, Modifier.onSizeChanged { buttonHeight = it.height })
        if (open) {
            Popup(offset = IntOffset(0, buttonHeight), onDismissRequest = { open = false }, properties = PopupProperties(focusable = true)) {
                Column(Modifier.width(220.dp).background(colors.popupBackground).border(1.dp, colors.popupBorder).padding(4.dp)) {
                    content { open = false }
                }
            }
        }
    }
}

@Composable
fun PopupMenuSeparatorTip() {
    var status by remember { mutableStateOf("No command selected.") }
    ScrollableExample {
        DemoSection("Popup menu separators") {
            MenuButton(
                "Show menu",
                listOf(
                    JMenuItemModel.Action("New", { status = "New selected" }),
                    JMenuItemModel.Action("Open", { status = "Open selected" }),
                    JMenuItemModel.Separator,
                    JMenuItemModel.Action("Save", { status = "Save selected" }),
                    JMenuItemModel.Separator,
                    JMenuItemModel.Action("Exit", { status = "Exit selected" }),
                ),
            )
            HintText("Separator entries group related actions and do not dismiss the popup.")
        }
        OutputBox(status)
    }
}

@Composable
fun PopupMenuTitleTip() {
    var selected by remember { mutableStateOf("(none)") }
    ScrollableExample {
        DemoSection("Popup menu title") {
            MenuButton(
                "Show titled menu",
                listOf(
                    JMenuItemModel.Action("Recent documents", {}, enabled = false),
                    JMenuItemModel.Separator,
                ) + listOf("Alpha", "Beta", "Gamma").map { label -> JMenuItemModel.Action(label, { selected = label }) },
            )
            HintText("A disabled first item acts as a visual heading for the popup menu.")
        }
        OutputBox("Selected: $selected")
    }
}

@Composable
fun PopupMenuLayoutTip() {
    var selected by remember { mutableStateOf("(none)") }
    ScrollableExample {
        DemoSection("Popup menu layout") {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                MenuButton(
                    "Compact",
                    (1..5).map { JMenuItemModel.Action("Item $it", { selected = "Item $it" }) },
                    minWidth = 90,
                )
                MenuButton(
                    "Wide",
                    listOf("A very wide menu item", "Another wide item").map { label -> JMenuItemModel.Action(label, { selected = label }) },
                    minWidth = 260,
                )
            }
            HintText("Popup minWidth and item content control the width of the menu layout.")
        }
        OutputBox("Selected: $selected")
    }
}

@Composable
fun MenuItemTextAlignmentTip() {
    var selected by remember { mutableStateOf("(none)") }
    ScrollableExample {
        DemoSection("Menu item text alignment") {
            TipMenuPopupButton("Aligned text") { dismiss ->
                listOf("Left" to Alignment.Start, "Center" to Alignment.CenterHorizontally, "Right" to Alignment.End).forEach { (name, alignment) ->
                    JLabel("$name aligned", Modifier.fillMaxWidth().clickable { selected = name; dismiss() }.padding(6.dp), horizontalAlignment = alignment)
                }
            }
            HintText("Each menu label aligns within the full width of its row.")
        }
        OutputBox("Selected: $selected")
    }
}

@Composable
fun FilterPopupMenuItemsTip() {
    val items = remember { listOf("Apple", "Apricot", "Banana", "Blueberry", "Cherry", "Date") }
    var query by remember { mutableStateOf("") }
    var selected by remember { mutableStateOf("(none)") }
    val filtered = items.filter { it.contains(query, ignoreCase = true) }
    ScrollableExample {
        DemoSection("Filter popup menu items") {
            DemoRow {
                JTextField(query, { query = it }, Modifier.width(220.dp), placeholder = "Filter")
                MenuButton(
                    "Filtered menu",
                    filtered.map { JMenuItemModel.Action(it, { selected = it }) },
                )
            }
            HintText("The popup entry list is rebuilt from the current text filter.")
        }
        OutputBox("Selected: $selected")
    }
}

@Suppress("DEPRECATION")
@Composable
fun ComponentPopupMenuTip() {
    var open by remember { mutableStateOf(false) }
    var popupOffset by remember { mutableStateOf(IntOffset.Zero) }
    var field by remember { mutableStateOf(TextFieldValue("Right-click this text")) }
    val clipboard = LocalClipboardManager.current
    fun replaceSelection(replacement: String) {
        val start = field.selection.min
        val text = field.text.replaceRange(start, field.selection.max, replacement)
        field = TextFieldValue(text, TextRange(start + replacement.length))
    }
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("Component popup menu") {
            Box(
                Modifier
                    .fillMaxWidth()
                    .height(120.dp)
                    .background(look.colors.fieldBackground)
                    .pointerInput(Unit) {
                        awaitPointerEventScope {
                            while (true) {
                                val event = awaitPointerEvent(PointerEventPass.Initial)
                                if (event.type == PointerEventType.Press && event.buttons.isSecondaryPressed) {
                                    popupOffset = event.changes.first().position.round()
                                    open = true
                                    event.changes.forEach { it.consume() }
                                }
                            }
                        }
                    },
                contentAlignment = Alignment.Center,
            ) {
                BasicTextField(field, { field = it }, Modifier.fillMaxSize().padding(8.dp),
                    textStyle = TextStyle(color = look.colors.fieldForeground, fontSize = look.metrics.fontSize))
                JPopupMenu(
                    entries = listOf(
                        JMenuItemModel.Action("Cut", {
                            clipboard.setText(AnnotatedString(field.text.substring(field.selection.min, field.selection.max)))
                            replaceSelection("")
                        }, enabled = !field.selection.collapsed),
                        JMenuItemModel.Action("Copy", {
                            clipboard.setText(AnnotatedString(field.text.substring(field.selection.min, field.selection.max)))
                        }, enabled = !field.selection.collapsed),
                        JMenuItemModel.Action("Paste", { clipboard.getText()?.let { replaceSelection(it.text) } }),
                        JMenuItemModel.Action("Select all", { field = field.copy(selection = TextRange(0, field.text.length)) }),
                    ),
                    visible = open,
                    onDismissRequest = { open = false },
                    offset = popupOffset,
                    minWidth = 140.dp,
                )
            }
            HintText("Right-click in the editor to cut, copy, paste or select its text.")
        }
    }
}
