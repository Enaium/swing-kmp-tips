package cn.enaium.swing.tips.examples

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cn.enaium.swing.components.JButton
import cn.enaium.swing.components.JCheckBox
import cn.enaium.swing.components.JComboBox
import cn.enaium.swing.components.JLabel
import cn.enaium.swing.components.JScrollPane
import cn.enaium.swing.components.JTextField
import cn.enaium.swing.components.JTree
import cn.enaium.swing.components.JTreeNode
import cn.enaium.swing.theme.LocalSwingLookAndFeel
import cn.enaium.swing.tips.gallery.DemoRow
import cn.enaium.swing.tips.gallery.DemoSection
import cn.enaium.swing.tips.gallery.HintText
import cn.enaium.swing.tips.gallery.OutputBox
import cn.enaium.swing.tips.gallery.ScrollableExample

private fun treeModel(): JTreeNode = JTreeNode(
    "root",
    listOf(
        JTreeNode("zebra", listOf(JTreeNode("zoo"), JTreeNode("zone"))),
        JTreeNode("alpha", listOf(JTreeNode("apple"), JTreeNode("apricot"))),
        JTreeNode("mango", listOf(JTreeNode("melon"))),
    ),
)

private fun allNodeSet(node: JTreeNode): Set<JTreeNode> = buildSet {
    add(node)
    node.children.forEach { addAll(allNodeSet(it)) }
}

private fun pathsFrom(root: JTreeNode): Map<JTreeNode, List<JTreeNode>> = buildMap {
    fun visit(node: JTreeNode, parents: List<JTreeNode>) {
        val path = parents + node
        put(node, path)
        node.children.forEach { visit(it, path) }
    }
    visit(root, emptyList())
}

private fun sortTree(node: JTreeNode): JTreeNode =
    node.copy(children = node.children.map { sortTree(it) }.sortedBy { it.label })

private fun filterTree(node: JTreeNode, query: String): JTreeNode? {
    val children = node.children.mapNotNull { filterTree(it, query) }
    return if (query.isBlank() || node.label.contains(query, ignoreCase = true) || children.isNotEmpty()) {
        node.copy(children = children)
    } else {
        null
    }
}

private fun limitDepth(node: JTreeNode, depth: Int): JTreeNode =
    if (depth <= 0) node.copy(children = emptyList())
    else node.copy(children = node.children.map { limitDepth(it, depth - 1) })

@Composable
fun AlternateRowColorTreeTip() {
    val root = remember { treeModel() }
    var alternating by remember { mutableStateOf(true) }
    ScrollableExample {
        DemoSection("Alternating tree row colours") {
            JCheckBox("Alternating rows", alternating, { alternating = it })
            JScrollPane(Modifier.fillMaxWidth().height(230.dp), border = null) {
                JTree(root = root, alternatingRows = alternating)
            }
            HintText("The tree paints alternate row backgrounds when enabled.")
        }
    }
}

@Composable
fun SortTreeTip() {
    var root by remember { mutableStateOf(treeModel()) }
    var expanded by remember { mutableStateOf(allNodeSet(root)) }
    ScrollableExample {
        DemoSection("Sort tree nodes") {
            DemoRow {
                JButton("Sort alphabetically", {
                    root = sortTree(root)
                    expanded = allNodeSet(root)
                })
                JButton("Reset", {
                    root = treeModel()
                    expanded = allNodeSet(root)
                })
            }
            JScrollPane(Modifier.fillMaxWidth().height(230.dp), border = null) {
                JTree(root = root, expandedNodes = expanded, onExpandedChange = { expanded = it })
            }
            HintText("The model is rebuilt with every child list sorted by label.")
        }
    }
}

@Composable
fun TreeNodeFilterTip() {
    val original = remember { treeModel() }
    var query by remember { mutableStateOf("") }
    val root = remember(query) { filterTree(original, query) ?: JTreeNode("(no matches)") }
    var expanded by remember(root) { mutableStateOf(allNodeSet(root)) }
    ScrollableExample {
        DemoSection("Filter tree nodes") {
            JTextField(query, { query = it }, Modifier.width(240.dp), placeholder = "Filter nodes")
            JScrollPane(Modifier.fillMaxWidth().height(230.dp), border = null) {
                JTree(root = root, expandedNodes = expanded, onExpandedChange = { expanded = it })
            }
            HintText("Matching nodes and their ancestors are retained in the filtered model.")
        }
    }
}

@Composable
fun TreeNodeMaxLevelTip() {
    var level by remember { mutableIntStateOf(1) }
    val root = remember(level) { limitDepth(treeModel(), level) }
    ScrollableExample {
        DemoSection("Limit tree levels") {
            DemoRow {
                JButton("Level 1", { level = 1 })
                JButton("Level 2", { level = 2 })
                JButton("Level 3", { level = 3 })
                JLabel("max level: $level")
            }
            JScrollPane(Modifier.fillMaxWidth().height(230.dp), border = null) {
                JTree(root = root)
            }
            HintText("limitDepth copies the model and removes children beyond the selected level.")
        }
    }
}

@Composable
fun CommonParentTreePathTip() {
    val root = remember { treeModel() }
    val paths = remember(root) { pathsFrom(root) }
    var selected by remember { mutableStateOf(emptySet<JTreeNode>()) }
    var expanded by remember { mutableStateOf(allNodeSet(root)) }
    val common = remember(selected, paths) {
        selected.firstOrNull()?.let { first ->
            paths.getValue(first).takeWhile { ancestor -> selected.all { ancestor in paths.getValue(it) } }
        }.orEmpty()
    }
    ScrollableExample {
        DemoSection("Common parent tree path") {
            JScrollPane(Modifier.fillMaxWidth().height(230.dp), border = null) {
                JTree(
                    root = root, selectedNodes = selected, onSelectedNodesChange = { selected = it },
                    expandedNodes = expanded, onExpandedChange = { expanded = it },
                )
            }
            HintText("Use Ctrl-click or Shift-click to select multiple nodes and see the path they share.")
        }
        OutputBox(if (common.isEmpty()) "No selection" else "Shared path: ${common.joinToString(" / ") { it.label }}")
    }
}

private class TipNodeIcon(private val fill: Color, private val ring: Color) : Painter() {
    override val intrinsicSize: Size = Size(14f, 14f)
    override fun DrawScope.onDraw() {
        drawCircle(fill, radius = size.minDimension * 0.36f, center = Offset(size.width / 2f, size.height / 2f))
        drawCircle(ring, radius = size.minDimension * 0.36f, center = Offset(size.width / 2f, size.height / 2f), style = Stroke(1.2.dp.toPx()))
    }
}

@Composable
fun TreeExpandedIconTip() {
    var showIcon by remember { mutableStateOf(false) }
    val root = remember { JTreeNode("Colors", listOf(JTreeNode("Blue"), JTreeNode("Green"), JTreeNode("Red"))) }
    var selected by remember { mutableStateOf(root) }
    ScrollableExample {
        DemoSection("Expanded tree icon") {
            JCheckBox("Paint expansion icon", showIcon, { showIcon = it })
            JScrollPane(Modifier.fillMaxWidth().height(210.dp), border = null) {
                JTree(root = root, selected = selected, onSelectionChange = { selected = it }, showRootHandles = showIcon)
            }
            HintText("Select Colors and use the Left and Right arrow keys to collapse and expand it with either setting.")
        }
    }
}

@Composable
fun TreeLeafIconTip() {
    val look = LocalSwingLookAndFeel.current
    val leaf = remember(look) { TipNodeIcon(look.colors.success.copy(alpha = 0.35f), look.colors.success) }
    val root = remember(leaf) {
        JTreeNode("Leaf icons", children = (1..5).map { JTreeNode("Leaf $it", icon = leaf) })
    }
    ScrollableExample {
        DemoSection("Tree leaf icon") {
            JScrollPane(Modifier.fillMaxWidth().height(200.dp), border = null) {
                JTree(root = root)
            }
            HintText("Each leaf node can use its own Painter icon.")
        }
    }
}

@Composable
fun TreeComboBoxTip() {
    val root = remember { treeModel() }
    val paths = remember(root) { pathsFrom(root) }
    val nodes = remember(paths) { paths.keys.toList() }
    var expanded by remember { mutableStateOf(allNodeSet(root)) }
    var selected by remember { mutableStateOf(root) }
    val index = nodes.indexOf(selected).coerceAtLeast(0)
    ScrollableExample {
        DemoSection("Tree combo box") {
            JComboBox(
                items = nodes.map { it.label },
                selectedIndex = index,
                onSelectedIndexChange = {
                    selected = nodes[it]
                    expanded = expanded + paths.getValue(selected).dropLast(1)
                },
                modifier = Modifier.width(220.dp),
            )
            JScrollPane(Modifier.fillMaxWidth().height(220.dp), border = null) {
                JTree(
                    root = root,
                    selected = selected,
                    onSelectionChange = { selected = it },
                    expandedNodes = expanded,
                    onExpandedChange = { expanded = it },
                )
            }
            HintText("Selecting a combo item selects the matching node in the tree.")
        }
    }
}
