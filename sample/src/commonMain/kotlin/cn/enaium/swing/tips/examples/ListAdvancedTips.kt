package cn.enaium.swing.tips.examples

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cn.enaium.swing.SwingSelectionMode
import cn.enaium.swing.components.JButton
import cn.enaium.swing.components.JLabel
import cn.enaium.swing.components.JList
import cn.enaium.swing.components.JScrollPane
import cn.enaium.swing.components.JTextField
import cn.enaium.swing.theme.LocalSwingLookAndFeel
import cn.enaium.swing.tips.gallery.DemoRow
import cn.enaium.swing.tips.gallery.DemoSection
import cn.enaium.swing.tips.gallery.HintText
import cn.enaium.swing.tips.gallery.OutputBox
import cn.enaium.swing.tips.gallery.ScrollableExample

@Composable
fun ListMoveRowTip() {
    var items by remember { mutableStateOf(listOf("one", "two", "three", "four", "five")) }
    var selected by remember { mutableIntStateOf(1) }
    ScrollableExample {
        DemoSection("Move list rows") {
            DemoRow {
                JButton("Move up", {
                    if (selected > 0) {
                        items = items.toMutableList().also { it.add(selected - 1, it.removeAt(selected)) }
                        selected -= 1
                    }
                })
                JButton("Move down", {
                    if (selected < items.lastIndex) {
                        items = items.toMutableList().also { it.add(selected + 1, it.removeAt(selected)) }
                        selected += 1
                    }
                })
            }
            JScrollPane(Modifier.fillMaxWidth().height(190.dp), border = null) {
                JList(items, setOf(selected), { selected = it.firstOrNull() ?: selected })
            }
            HintText("The list model is reordered and the selection follows the moved row.")
        }
    }
}

@Composable
fun FilterListItemsTip() {
    val all = remember { listOf("Alpha", "Bravo", "Charlie", "Delta", "Echo", "Foxtrot", "Golf") }
    var query by remember { mutableStateOf("") }
    var selected by remember { mutableStateOf<String?>(all.first()) }
    val visible = all.filter { it.contains(query, ignoreCase = true) }
    val selectedIndex = visible.indexOf(selected)
    ScrollableExample {
        DemoSection("Filter list items") {
            JTextField(query, { query = it }, Modifier.width(240.dp), placeholder = "Filter")
            JScrollPane(Modifier.fillMaxWidth().height(190.dp), border = null) {
                JList(visible, if (selectedIndex < 0) emptySet() else setOf(selectedIndex), { indices ->
                    selected = indices.firstOrNull()?.let(visible::get)
                })
            }
            HintText("The filtered list is derived from the original items without changing the source list.")
        }
        OutputBox("Visible: ${visible.joinToString().ifEmpty { "(none)" }}")
    }
}

@Composable
fun CheckBoxCellListTip() {
    val items = remember { listOf("Apples", "Oranges", "Bananas", "Grapes") }
    var checked by remember { mutableStateOf(setOf(1, 3)) }
    ScrollableExample {
        DemoSection("Checkbox cells in a list") {
            JScrollPane(Modifier.fillMaxWidth().height(180.dp), border = null) {
                JList(
                    items = items,
                    selectedIndices = emptySet(),
                    onSelectionChange = {},
                    cell = { index, item ->
                        Row(
                            Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            JLabel(
                                text = if (index in checked) "☑" else "☐",
                                fontSize = 14.sp,
                                modifier = Modifier.clickable {
                                    checked = if (index in checked) checked - index else checked + index
                                },
                            )
                            JLabel(item)
                        }
                    },
                )
            }
            HintText("Each custom list cell owns a checkbox-like clickable indicator.")
        }
        OutputBox("Checked: ${checked.sorted().joinToString { items[it] }.ifEmpty { "(none)" }}")
    }
}

@Composable
fun GroupingListItemsTip() {
    val look = LocalSwingLookAndFeel.current
    val groups = remember {
        listOf("Fruit" to listOf("Apple", "Pear"), "Vegetables" to listOf("Carrot", "Pea"), "Grains" to listOf("Rice", "Wheat"))
    }
    var selected by remember { mutableStateOf("Pear") }
    ScrollableExample {
        DemoSection("Grouping list items") {
            Column(
                Modifier
                    .fillMaxWidth()
                    .background(look.colors.fieldBackground)
                    .padding(6.dp),
            ) {
                groups.forEach { (group, items) ->
                    JLabel(group, fontSize = 11.sp, color = look.colors.disabledForeground, modifier = Modifier.padding(top = 6.dp, bottom = 2.dp))
                    items.forEach { item ->
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .height(24.dp)
                                .background(if (selected == item) look.colors.selectionBackground else androidx.compose.ui.graphics.Color.Transparent)
                                .clickable { selected = item }
                                .padding(horizontal = 8.dp),
                            contentAlignment = Alignment.CenterStart,
                        ) {
                            JLabel(item, color = if (selected == item) look.colors.selectionForeground else look.colors.foreground)
                        }
                    }
                }
            }
            HintText("A grouped list uses headings followed by selectable item rows.")
        }
        OutputBox("Selected: $selected")
    }
}
