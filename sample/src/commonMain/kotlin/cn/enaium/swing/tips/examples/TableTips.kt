package cn.enaium.swing.tips.examples

import androidx.compose.foundation.layout.Arrangement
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
import cn.enaium.swing.SwingBorder
import cn.enaium.swing.components.JButton
import cn.enaium.swing.components.JCheckBox
import cn.enaium.swing.components.JComboBox
import cn.enaium.swing.components.JLabel
import cn.enaium.swing.components.JScrollPane
import cn.enaium.swing.components.JTable
import cn.enaium.swing.components.JTableColumn
import cn.enaium.swing.tips.gallery.DemoRow
import cn.enaium.swing.tips.gallery.DemoSection
import cn.enaium.swing.tips.gallery.HintText
import cn.enaium.swing.tips.gallery.OutputBox
import cn.enaium.swing.tips.gallery.ScrollableExample

private val sampleColumns = listOf(
    JTableColumn("Name", width = 130.dp),
    JTableColumn("Price", width = 90.dp),
    JTableColumn("Stock", width = 80.dp),
)

private val sampleRows: List<List<String>> = listOf(
    listOf("Laptop", "$1,299", "24"),
    listOf("Monitor", "$399", "108"),
    listOf("Keyboard", "$99", "0"),
    listOf("Mouse", "$59", "312"),
)

@Composable
fun TableBorderTip() {
    var borderIndex by remember { mutableIntStateOf(0) }
    val border = when (borderIndex) {
        1 -> SwingBorder.Etched
        2 -> SwingBorder.Matte(androidx.compose.ui.graphics.Color(0xFF7A7A7A))
        3 -> SwingBorder.Titled("Table border")
        else -> SwingBorder.Line()
    }
    ScrollableExample {
        DemoSection("Table borders") {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                JLabel("Border:")
                JComboBox(
                    items = listOf("Line", "Etched", "Matte", "Titled"),
                    selectedIndex = borderIndex,
                    onSelectedIndexChange = { borderIndex = it },
                    modifier = Modifier.width(140.dp),
                )
            }
            JScrollPane(modifier = Modifier.fillMaxWidth().height(180.dp), border = border) {
                JTable(sampleColumns, sampleRows, selectedRow = null, onSelectedRowChange = {})
            }
            HintText("JScrollPane borders surround the table viewport.")
        }
    }
}

@Composable
fun RemoveTableHeaderTip() {
    var showHeader by remember { mutableStateOf(true) }
    ScrollableExample {
        DemoSection("Remove table header") {
            JCheckBox("Show JTableHeader", showHeader, { showHeader = it })
            JScrollPane(Modifier.fillMaxWidth().height(180.dp), border = null) {
                JTable(
                    columns = sampleColumns,
                    rows = sampleRows,
                    showHeader = showHeader,
                    selectedRow = null,
                    onSelectedRowChange = {},
                )
            }
            HintText("Hiding the header leaves the columns and body intact.")
        }
    }
}

@Composable
fun TableHeaderAndFooterTip() {
    val totalStock = sampleRows.sumOf { it[2].toIntOrNull() ?: 0 }
    ScrollableExample {
        DemoSection("Header and footer") {
            JScrollPane(Modifier.fillMaxWidth().height(180.dp), border = null) {
                JTable(sampleColumns, sampleRows, selectedRow = null, onSelectedRowChange = {})
            }
            Row(
                Modifier.fillMaxWidth().padding(top = 4.dp),
                horizontalArrangement = Arrangement.End,
            ) {
                JLabel("Total stock: $totalStock", fontSize = 12.sp, modifier = Modifier.padding(4.dp))
            }
            HintText("A footer can be composed below the table while the header remains scrollable.")
        }
    }
}

@Composable
fun AddRemoveTableColumnTip() {
    var columns by remember { mutableStateOf(sampleColumns) }
    var rows by remember { mutableStateOf(sampleRows) }
    var counter by remember { mutableIntStateOf(1) }
    ScrollableExample {
        DemoSection("Add and remove table columns") {
            DemoRow {
                JButton("Add column", {
                    val name = "Extra $counter"
                    counter += 1
                    columns = columns + JTableColumn(name, width = 90.dp)
                    rows = rows.map { it + "new" }
                })
                JButton("Remove last column", {
                    if (columns.size > 1) {
                        columns = columns.dropLast(1)
                        rows = rows.map { it.dropLast(1) }
                    }
                }, enabled = columns.size > 1)
            }
            JScrollPane(Modifier.fillMaxWidth().height(180.dp), border = null) {
                JTable(columns, rows, selectedRow = null, onSelectedRowChange = {})
            }
            HintText("Columns and row cells are hoisted state, so adding a column keeps both aligned.")
        }
    }
}

@Composable
fun AddRowTip() {
    var rows by remember { mutableStateOf<List<List<String>>>(sampleRows) }
    var next by remember { mutableIntStateOf(5) }
    var selected by remember { mutableStateOf<Int?>(null) }
    ScrollableExample {
        DemoSection("Add rows") {
            DemoRow {
                JButton("Add row", {
                    val newRow: List<String> = listOf("Item $next", "$next", "${next * 2}")
                    rows = rows.toMutableList().also { it.add(newRow) }
                    next += 1
                })
                JButton("Remove selected", {
                    val index = selected
                    if (index != null && index in rows.indices) {
                        rows = rows.filterIndexed { i, _ -> i != index }
                        selected = null
                    }
                }, enabled = selected != null)
            }
            JScrollPane(Modifier.fillMaxWidth().height(190.dp), border = null) {
                JTable(
                    columns = sampleColumns,
                    rows = rows,
                    selectedRow = selected,
                    onSelectedRowChange = { selected = it },
                )
            }
            HintText("The table model is a mutable list; selecting a row allows removal.")
        }
        OutputBox("Rows: ${rows.size}")
    }
}

@Composable
fun ClearTableTip() {
    var rows by remember { mutableStateOf(sampleRows) }
    ScrollableExample {
        DemoSection("Clear table") {
            DemoRow {
                JButton("Clear", { rows = emptyList() })
                JButton("Restore", { rows = sampleRows })
                JLabel("${rows.size} rows")
            }
            JScrollPane(Modifier.fillMaxWidth().height(180.dp), border = null) {
                JTable(sampleColumns, rows, selectedRow = null, onSelectedRowChange = {})
            }
            HintText("Clearing the row model removes the body but keeps the columns and header.")
        }
    }
}

@Composable
fun SelectNextRowTip() {
    var selected by remember { mutableStateOf(0) }
    ScrollableExample {
        DemoSection("Select next row") {
            DemoRow {
                JButton("Previous", { selected = (selected - 1).coerceAtLeast(0) })
                JButton("Next", { selected = (selected + 1).coerceAtMost(sampleRows.lastIndex) })
                JLabel("Row ${selected + 1} of ${sampleRows.size}")
            }
            JScrollPane(Modifier.fillMaxWidth().height(180.dp), border = null) {
                JTable(
                    columns = sampleColumns,
                    rows = sampleRows,
                    selectedRow = selected,
                    onSelectedRowChange = { selected = it ?: selected },
                    showHorizontalLines = true,
                    showVerticalLines = true,
                    alternatingRows = true,
                )
            }
            HintText("The example drives selection externally; arrow keys also move the selected row.")
        }
    }
}
