package cn.enaium.swing.tips.examples

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.rememberScrollState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.dp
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
import kotlinx.coroutines.launch

@Composable
fun EmptySelectionListTip() {
    val items = remember { listOf("item 1", "item 2", "item 3", "item 4", "item 5") }
    var selected by remember { mutableStateOf<Set<Int>>(emptySet()) }
    ScrollableExample {
        DemoSection("Empty list selection") {
            JScrollPane(Modifier.fillMaxWidth().height(160.dp), border = null) {
                JList(
                    items = items,
                    selectedIndices = selected,
                    onSelectionChange = { selected = it },
                    selectionMode = SwingSelectionMode.MultipleInterval,
                )
            }
            DemoRow {
                JButton("Clear selection", { selected = emptySet() })
                JLabel("Selected: ${selected.size}")
            }
            HintText("Ctrl-click toggles rows; the selection model also accepts an empty set.")
        }
        OutputBox("Selected items: ${selected.sorted().joinToString { items[it] }.ifEmpty { "(none)" }}")
    }
}

@Composable
fun VisibleListSizeInScrollPaneTip() {
    val items = remember { (1..30).map { "Row $it" } }
    var selected by remember { mutableIntStateOf(0) }
    ScrollableExample {
        DemoSection("Visible list size") {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Top) {
                listOf(60.dp to "3 rows", 100.dp to "5 rows", 140.dp to "7 rows").forEach { (height, label) ->
                    Column {
                        JLabel(label)
                        JScrollPane(Modifier.width(150.dp).height(height), border = null) {
                            JList(
                                items = items,
                                selectedIndices = setOf(selected),
                                onSelectionChange = { selected = it.firstOrNull() ?: selected },
                            )
                        }
                    }
                }
            }
            HintText("JScrollPane height controls how many fixed-height rows are visible.")
        }
        OutputBox("Selected: ${items[selected]}")
    }
}

@Composable
fun SelectionKeeperTip() {
    val allItems = remember { listOf("Alpha", "Bravo", "Charlie", "Delta", "Echo", "Foxtrot") }
    var query by remember { mutableStateOf("") }
    var selectedName by remember { mutableStateOf("Bravo") }
    val visible = allItems.filter { it.contains(query, ignoreCase = true) }
    val selectedIndex = visible.indexOf(selectedName)
    ScrollableExample {
        DemoSection("Keep selection while filtering") {
            JTextField(query, { query = it }, Modifier.width(220.dp), placeholder = "Filter")
            JScrollPane(Modifier.fillMaxWidth().height(170.dp), border = null) {
                JList(
                    items = visible,
                    selectedIndices = if (selectedIndex >= 0) setOf(selectedIndex) else emptySet(),
                    onSelectionChange = { indices ->
                        indices.firstOrNull()?.let { selectedName = visible[it] }
                    },
                )
            }
            HintText("The selected item name is kept in the hoisted state and restored when it remains visible.")
        }
        OutputBox("Selected: $selectedName\nVisible items: ${visible.size}")
    }
}

@Composable
fun ButtonsInListCellTip() {
    val items = remember { listOf("Copy", "Paste", "Delete", "Rename") }
    var selected by remember { mutableStateOf<Set<Int>>(emptySet()) }
    var action by remember { mutableStateOf("No action yet.") }
    ScrollableExample {
        DemoSection("Buttons in a list cell") {
            JScrollPane(Modifier.fillMaxWidth().height(170.dp), border = null) {
                JList(
                    items = items,
                    selectedIndices = selected,
                    onSelectionChange = { selected = it },
                    cell = { _, item ->
                        Row(
                            Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            JLabel(item)
                            MiniActionButton("Run") { action = "Run $item" }
                        }
                    },
                )
            }
            HintText("A custom JList cell can host interactive controls while row selection remains available.")
        }
        OutputBox(action)
    }
}

@Composable
private fun MiniActionButton(text: String, onClick: () -> Unit) {
    val look = LocalSwingLookAndFeel.current
    Box(
        modifier = Modifier
            .height(18.dp)
            .clip(androidx.compose.foundation.shape.RoundedCornerShape(if (look.flat) 3.dp else 0.dp))
            .background(look.colors.controlBackground)
            .border(1.dp, look.colors.buttonBorder)
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp),
        contentAlignment = Alignment.Center,
    ) {
        JLabel(text, fontSize = 10.sp)
    }
}

@Composable
fun AutoScrollOnFocusTip() {
    val items = remember { (1..40).map { "Row $it" } }
    var selected by remember { mutableIntStateOf(0) }
    val scroll = rememberScrollState()
    val rowHeight = LocalSwingLookAndFeel.current.metrics.listRowHeight
    val density = LocalDensity.current
    LaunchedEffect(selected) {
        scroll.animateScrollTo(with(density) { (rowHeight * selected.toFloat()).roundToPx() })
    }
    ScrollableExample {
        DemoSection("Auto scroll on focus") {
            JScrollPane(
                Modifier.fillMaxWidth().height(170.dp),
                border = null,
                verticalScrollState = scroll,
            ) {
                JList(
                    items = items,
                    selectedIndices = setOf(selected),
                    onSelectionChange = { selected = it.firstOrNull() ?: selected },
                )
            }
            DemoRow {
                JButton("Previous", { selected = (selected - 1).coerceAtLeast(0) })
                JButton("Next", { selected = (selected + 1).coerceAtMost(items.lastIndex) })
                JButton("Row 39", { selected = 38 })
            }
            HintText("Selection changes are followed by a scroll to the selected row.")
        }
    }
}

@Composable
fun ListMouseSelectionTip() {
    val items = remember { listOf("one", "two", "three", "four", "five", "six") }
    var single by remember { mutableStateOf(setOf(1)) }
    var multiple by remember { mutableStateOf(setOf(1, 3, 4)) }
    ScrollableExample {
        DemoSection("Mouse selection modes") {
            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Column(Modifier.width(210.dp)) {
                    JLabel("Single")
                    JScrollPane(Modifier.fillMaxWidth().height(150.dp), border = null) {
                        JList(items, single, { single = it }, selectionMode = SwingSelectionMode.Single)
                    }
                }
                Column(Modifier.width(210.dp)) {
                    JLabel("Multiple interval")
                    JScrollPane(Modifier.fillMaxWidth().height(150.dp), border = null) {
                        JList(items, multiple, { multiple = it }, selectionMode = SwingSelectionMode.MultipleInterval)
                    }
                }
            }
            HintText("Single selection replaces the row; multiple interval supports Ctrl and Shift clicks.")
        }
    }
}
