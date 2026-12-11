package cn.enaium.swing.tips.examples

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.selection.triStateToggleable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.state.ToggleableState
import androidx.compose.ui.unit.dp
import cn.enaium.swing.SwingScrollBarPolicy
import cn.enaium.swing.components.JButton
import cn.enaium.swing.components.JCheckBox
import cn.enaium.swing.components.JLabel
import cn.enaium.swing.components.JScrollPane
import cn.enaium.swing.components.JTable
import cn.enaium.swing.components.JTableColumn
import cn.enaium.swing.components.JTextField
import cn.enaium.swing.theme.LocalSwingLookAndFeel
import cn.enaium.swing.tips.gallery.DemoRow
import cn.enaium.swing.tips.gallery.DemoSection
import cn.enaium.swing.tips.gallery.HintText
import cn.enaium.swing.tips.gallery.OutputBox
import cn.enaium.swing.tips.gallery.ScrollableExample

private val names = listOf("Alpha", "Bravo", "Charlie", "Delta", "Echo", "Foxtrot")

@Composable
fun CellTextAlignmentTip() {
    ScrollableExample {
        DemoSection("Cell text alignment") {
            JScrollPane(Modifier.fillMaxWidth().height(190.dp), border = null) {
                JTable(
                    columns = listOf(
                        JTableColumn("Left", width = 120.dp, horizontalAlignment = Alignment.Start),
                        JTableColumn("Center", width = 120.dp, horizontalAlignment = Alignment.CenterHorizontally),
                        JTableColumn("Right", width = 120.dp, horizontalAlignment = Alignment.End),
                    ),
                    rows = names.take(4).map { listOf(it, it, it) },
                    selectedRow = null,
                    onSelectedRowChange = {},
                )
            }
            HintText("JTableColumn.horizontalAlignment controls the header and cell text alignment.")
        }
    }
}

@Composable
fun InsertTableColumnTip() {
    var columns by remember {
        mutableStateOf(listOf(JTableColumn("Name", width = 130.dp), JTableColumn("Value", width = 100.dp)))
    }
    var rows by remember { mutableStateOf(names.map { listOf(it, it.length.toString()) }) }
    var counter by remember { mutableIntStateOf(1) }
    ScrollableExample {
        DemoSection("Insert table column") {
            DemoRow {
                JButton("Insert before last", {
                    if (columns.size >= 1) {
                        columns = columns.dropLast(1) +
                            JTableColumn("Extra $counter", width = 90.dp) +
                            columns.takeLast(1)
                        val insertAt = rows.first().size - 1
                        rows = rows.map { cells -> cells.take(insertAt) + "x" + cells.drop(insertAt) }
                        counter += 1
                    }
                })
                JLabel("${columns.size} columns")
            }
            JScrollPane(Modifier.fillMaxWidth().height(180.dp), border = null) {
                JTable(columns, rows, selectedRow = null, onSelectedRowChange = {})
            }
            HintText("Insert a column definition and insert a matching cell value in every row.")
        }
    }
}

@Composable
fun MoveRowTip() {
    var rows by remember { mutableStateOf(names) }
    var selected by remember { mutableStateOf(0) }
    ScrollableExample {
        DemoSection("Move row") {
            DemoRow {
                JButton("Move up", {
                    if (selected > 0) {
                        rows = rows.toMutableList().also { it.add(selected - 1, it.removeAt(selected)) }
                        selected -= 1
                    }
                })
                JButton("Move down", {
                    if (selected < rows.lastIndex) {
                        rows = rows.toMutableList().also { it.add(selected + 1, it.removeAt(selected)) }
                        selected += 1
                    }
                })
            }
            JScrollPane(Modifier.fillMaxWidth().height(190.dp), border = null) {
                JTable(
                    columns = listOf(JTableColumn("Row", width = 160.dp), JTableColumn("Value", width = 100.dp)),
                    rows = rows.map { listOf(it, it.length.toString()) },
                    selectedRow = selected,
                    onSelectedRowChange = { selected = it ?: selected },
                )
            }
            HintText("The row model is reordered while the selected index follows the moved row.")
        }
    }
}

@Composable
fun RowFilterTip() {
    var query by remember { mutableStateOf("") }
    var selected by remember { mutableStateOf<String?>(null) }
    val rows = names.filter { it.contains(query, ignoreCase = true) }
    ScrollableExample {
        DemoSection("Filter table rows") {
            JTextField(query, { query = it }, Modifier.width(240.dp), placeholder = "Filter rows")
            JScrollPane(Modifier.fillMaxWidth().height(180.dp), border = null) {
                JTable(
                    columns = listOf(JTableColumn("Name", width = 160.dp), JTableColumn("Length", width = 90.dp)),
                    rows = rows.map { listOf(it, it.length.toString()) },
                    selectedRow = rows.indexOf(selected).takeIf { it >= 0 },
                    onSelectedRowChange = { index -> selected = index?.let(rows::get) },
                )
            }
            HintText("The row list is filtered before it is passed to the JTable.")
        }
        OutputBox("${rows.size} rows visible")
    }
}

@Composable
fun TableHeaderCheckBoxTip() {
    var checked by remember { mutableStateOf(emptySet<String>()) }
    val header = when (checked.size) {
        0 -> ToggleableState.Off
        names.size -> ToggleableState.On
        else -> ToggleableState.Indeterminate
    }
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("Checkbox in the table header") {
            Row(
                Modifier.fillMaxWidth().background(look.colors.tableHeaderBackground).padding(4.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                val mark = when (header) {
                    ToggleableState.On -> "☑"
                    ToggleableState.Off -> "☐"
                    ToggleableState.Indeterminate -> "▣"
                }
                JLabel("$mark Select all rows", Modifier.weight(1f).triStateToggleable(header, role = Role.Checkbox) {
                    checked = if (header == ToggleableState.Off) names.toSet() else emptySet()
                })
                JLabel("Value", Modifier.width(100.dp))
            }
            JScrollPane(
                Modifier.fillMaxWidth().height(190.dp),
                horizontalScrollBarPolicy = SwingScrollBarPolicy.Never,
                border = null,
            ) {
                Column(Modifier.fillMaxWidth().background(look.colors.fieldBackground)) {
                    names.forEach { name ->
                        Row(Modifier.fillMaxWidth().padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                            JCheckBox(name, name in checked, { on ->
                                checked = if (on) checked + name else checked - name
                            }, Modifier.weight(1f))
                            JLabel(name.length.toString(), Modifier.width(100.dp))
                        }
                    }
                }
            }
            HintText("The header reflects the row checkboxes. Click a mixed header to clear the checked rows.")
        }
    }
}

@Composable
fun BooleanCellEditorTip() {
    var rows by remember {
        mutableStateOf(
            listOf(
                listOf("Alpha", "true"),
                listOf("Bravo", "false"),
                listOf("Charlie", "true"),
            ),
        )
    }
    var selected by remember { mutableStateOf<Int?>(0) }
    ScrollableExample {
        DemoSection("Boolean cell editor") {
            DemoRow {
                JButton("Toggle selected", {
                    val index = selected
                    if (index != null && index in rows.indices) {
                        rows = rows.mapIndexed { i, cells ->
                            if (i == index) listOf(cells[0], if (cells[1] == "true") "false" else "true") else cells
                        }
                    }
                })
                JLabel("Selected row: ${selected?.plus(1) ?: "none"}")
            }
            JScrollPane(Modifier.fillMaxWidth().height(180.dp), border = null) {
                JTable(
                    columns = listOf(JTableColumn("Name", width = 170.dp), JTableColumn("Boolean", width = 100.dp)),
                    rows = rows,
                    selectedRow = selected,
                    onSelectedRowChange = { selected = it },
                )
            }
            HintText("The boolean editor is represented by an external toggle that updates the cell model.")
        }
    }
}
