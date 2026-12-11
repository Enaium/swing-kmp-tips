package cn.enaium.swing.tips.examples

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import cn.enaium.swing.components.JButton
import cn.enaium.swing.components.JComboBox
import cn.enaium.swing.components.JLabel
import cn.enaium.swing.components.JMenuItemModel
import cn.enaium.swing.components.JPopupMenu
import cn.enaium.swing.components.JSpinner
import cn.enaium.swing.components.JTextField
import cn.enaium.swing.tips.gallery.DemoRow
import cn.enaium.swing.tips.gallery.DemoSection
import cn.enaium.swing.tips.gallery.HintText
import cn.enaium.swing.tips.gallery.LabeledRow
import cn.enaium.swing.tips.gallery.OutputBox
import cn.enaium.swing.tips.gallery.ScrollableExample

@Composable
fun MaximumRowCountTip() {
    val items = remember { (1..20).map { "Item $it" } }
    var selected by remember { mutableIntStateOf(0) }
    var rows by remember { mutableIntStateOf(6) }
    ScrollableExample {
        DemoSection("Maximum row count") {
            LabeledRow("Visible rows:") {
                JSpinner(rows, { rows = it }, min = 2, max = 15, step = 1, modifier = Modifier.width(90.dp))
                JComboBox(
                    items = items,
                    selectedIndex = selected,
                    onSelectedIndexChange = { selected = it },
                    maxVisibleRows = rows,
                    modifier = Modifier.width(220.dp),
                )
            }
            HintText("Open the combo popup after changing the maximum row count.")
        }
        OutputBox("Selected: ${items[selected]}")
    }
}

@Composable
fun ComboBoxAsButtonWhenNotEditableTip() {
    val items = listOf("Kotlin", "Java", "Swing", "Compose")
    var selected by remember { mutableIntStateOf(0) }
    var popup by remember { mutableStateOf(false) }
    ScrollableExample {
        DemoSection("ComboBox rendered as a button") {
            Box {
                JButton(
                    text = "${items[selected]}  ▼",
                    onClick = { popup = !popup },
                    minWidth = 180.dp,
                    horizontalAlignment = Alignment.Start,
                )
                JPopupMenu(
                    entries = items.mapIndexed { index, item ->
                        JMenuItemModel.Action(item, {
                            selected = index
                            popup = false
                        })
                    },
                    visible = popup,
                    onDismissRequest = { popup = false },
                    offset = IntOffset(0, 28),
                    minWidth = 180.dp,
                )
            }
            HintText("A non-editable combo can be painted and interacted with as a button.")
        }
        OutputBox("Selected: ${items[selected]}")
    }
}

@Composable
fun ClearComboBoxItemSelectionTip() {
    val items = listOf("A", "B", "C")
    var selected by remember { mutableIntStateOf(0) }
    ScrollableExample {
        DemoSection("Clear combo selection") {
            DemoRow {
                JComboBox(
                    items = items,
                    selectedIndex = selected,
                    onSelectedIndexChange = { selected = it },
                    modifier = Modifier.width(200.dp),
                )
                JButton("Clear", { selected = -1 })
            }
            HintText("Clearing the selection sets the selected index to -1.")
        }
        OutputBox("Selection: ${items.getOrNull(selected) ?: "(none)"}")
    }
}

@Composable
fun ComboBoxEnterSelectablePopupTip() {
    val items = remember { mutableStateOf(listOf("Bird", "Cat", "Dog")) }
    var selected by remember { mutableIntStateOf(0) }
    var text by remember { mutableStateOf("Dog") }
    ScrollableExample {
        DemoSection("Editable combo and popup selection") {
            JComboBox(
                items = items.value,
                selectedIndex = selected,
                onSelectedIndexChange = {
                    selected = it
                    text = items.value[it]
                },
                editable = true,
                text = text,
                onTextChange = { text = it },
                modifier = Modifier.width(240.dp),
            )
            DemoRow {
                JButton("Select typed value", {
                    val newItems = if (text !in items.value) items.value + text else items.value
                    items.value = newItems
                    selected = newItems.indexOf(text)
                })
                JButton("Reject typed value", {
                    text = items.value.getOrElse(selected) { "" }
                })
            }
            HintText("An editable combo keeps the typed text and the selected item as separate state.")
        }
        OutputBox("Text: $text\nSelected: ${items.value.getOrElse(selected) { "(none)" }}")
    }
}

@Composable
fun LoopComboBoxTip() {
    val items = listOf("A", "B", "C", "D")
    var selected by remember { mutableIntStateOf(0) }
    ScrollableExample {
        DemoSection("Looping combo selection") {
            DemoRow {
                JButton("◀", { selected = (selected - 1 + items.size) % items.size }, minWidth = 36.dp)
                JComboBox(
                    items = items,
                    selectedIndex = selected,
                    onSelectedIndexChange = { selected = it },
                    modifier = Modifier.width(140.dp),
                )
                JButton("▶", { selected = (selected + 1) % items.size }, minWidth = 36.dp)
            }
            HintText("Next and previous wrap around instead of stopping at the ends.")
        }
        OutputBox("Selected: ${items[selected]}")
    }
}

@Composable
fun BasicComboPopupTip() {
    val items = (1..8).map { "Choice $it" }
    var selected by remember { mutableIntStateOf(0) }
    var popup by remember { mutableStateOf(false) }
    ScrollableExample {
        DemoSection("BasicComboPopup-style list") {
            Box {
                JButton(
                    text = "Choice list  ▼",
                    onClick = { popup = !popup },
                    minWidth = 190.dp,
                    horizontalAlignment = Alignment.Start,
                )
                JPopupMenu(
                    entries = items.mapIndexed { index, item ->
                        JMenuItemModel.Action(item, {
                            selected = index
                            popup = false
                        })
                    },
                    visible = popup,
                    onDismissRequest = { popup = false },
                    offset = IntOffset(0, 28),
                    minWidth = 190.dp,
                )
            }
            HintText("A popup list managed by the example mirrors the basic combo popup structure.")
        }
        OutputBox("Selected: ${items[selected]}")
    }
}

@Composable
fun KeySelectionManagerTip() {
    val items = remember { listOf("January", "June", "July", "March", "May", "November") }
    var selected by remember { mutableIntStateOf(0) }
    var typed by remember { mutableStateOf("January") }
    ScrollableExample {
        DemoSection("Key selection manager") {
            JComboBox(
                items = items,
                selectedIndex = selected,
                onSelectedIndexChange = { index ->
                    selected = index
                    typed = items[index]
                },
                editable = true,
                text = typed,
                onTextChange = { value ->
                    typed = value
                    val match = items.indexOfFirst { it.startsWith(value, ignoreCase = true) }
                    if (match >= 0) selected = match
                },
                modifier = Modifier.width(220.dp),
            )
            JTextField(
                value = typed,
                onValueChange = {
                    typed = it
                    val match = items.indexOfFirst { name -> name.startsWith(it, ignoreCase = true) }
                    if (match >= 0) selected = match
                },
                modifier = Modifier.width(220.dp),
                placeholder = "Type a month",
            )
            HintText("Typing a prefix selects the first matching item, simulating KeySelectionManager.")
        }
        OutputBox("Typed: ${typed.ifEmpty { "(empty)" }}\nSelected: ${items[selected]}")
    }
}
