package cn.enaium.swing.tips.examples

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import cn.enaium.swing.components.JButton
import cn.enaium.swing.components.JCheckBox
import cn.enaium.swing.components.JLabel
import cn.enaium.swing.components.JScrollPane
import cn.enaium.swing.components.JTextField
import cn.enaium.swing.components.JTree
import cn.enaium.swing.components.JTreeNode
import cn.enaium.swing.tips.gallery.DemoRow
import cn.enaium.swing.tips.gallery.DemoSection
import cn.enaium.swing.tips.gallery.HintText
import cn.enaium.swing.tips.gallery.OutputBox
import cn.enaium.swing.tips.gallery.ScrollableExample

private fun tipTreeRoot(): JTreeNode = JTreeNode(
    label = "root",
    children = listOf(
        JTreeNode("colors", listOf(JTreeNode("blue"), JTreeNode("red"))),
        JTreeNode("sports", listOf(JTreeNode("soccer"), JTreeNode("hockey"))),
    ),
)

private fun allNodes(node: JTreeNode): Set<JTreeNode> = buildSet {
    add(node)
    node.children.forEach { addAll(allNodes(it)) }
}

private class EditableTipTree(selectRoot: Boolean) {
    var root by mutableStateOf(tipTreeRoot())
        private set
    var selected by mutableStateOf(root.takeIf { selectRoot })
    var expanded by mutableStateOf(setOf(root))

    fun insert(child: JTreeNode, indexIn: (JTreeNode) -> Int) {
        val nextExpanded = expanded.toMutableSet()
        fun withChildren(node: JTreeNode, children: List<JTreeNode>, expand: Boolean): JTreeNode {
            val replacement = node.copy(children = children)
            if (nextExpanded.remove(node) || expand) nextExpanded.add(replacement)
            if (node == selected) selected = replacement
            return replacement
        }

        fun visit(node: JTreeNode): JTreeNode {
            val index = indexIn(node)
            if (index >= 0) {
                val children = node.children.toMutableList().apply { add(index, child) }
                return withChildren(node, children, expand = true)
            }
            node.children.forEachIndexed { childIndex, current ->
                val updated = visit(current)
                if (updated != current) {
                    val children = node.children.toMutableList().apply { set(childIndex, updated) }
                    return withChildren(node, children, expand = false)
                }
            }
            return node
        }

        root = visit(root)
        expanded = nextExpanded
    }
}

private fun labels(node: JTreeNode, depth: Int = 0): String =
    ("  ".repeat(depth) + node.label) + if (node.children.isEmpty()) "" else
        "\n" + node.children.joinToString("\n") { labels(it, depth + 1) }

@Composable
fun AddNodeTip() {
    val tree = remember { EditableTipTree(selectRoot = true) }
    var name by remember { mutableStateOf("new node") }
    ScrollableExample {
        DemoSection("Add node") {
            DemoRow {
                JTextField(name, { name = it }, Modifier.width(180.dp))
                JButton("Add to selected", {
                    val target = tree.selected ?: tree.root
                    val child = JTreeNode(name.ifBlank { "new node" })
                    tree.insert(child) { if (it == target) it.children.size else -1 }
                })
            }
            JScrollPane(Modifier.fillMaxWidth().height(220.dp), border = null) {
                JTree(
                    root = tree.root,
                    selected = tree.selected,
                    onSelectionChange = { tree.selected = it },
                    expandedNodes = tree.expanded,
                    onExpandedChange = { tree.expanded = it },
                )
            }
            HintText("Select a node, type a label, then add a child to it.")
        }
        OutputBox("Selected: ${tree.selected?.label ?: "(root)"}\nNodes: ${allNodes(tree.root).size}")
    }
}

@Composable
fun ExpandAllNodesTip() {
    var root by remember { mutableStateOf(tipTreeRoot()) }
    var expanded by remember { mutableStateOf(setOf(root)) }
    ScrollableExample {
        DemoSection("Expand all nodes") {
            DemoRow {
                JButton("Expand all", { expanded = allNodes(root) })
                JButton("Collapse all", { expanded = setOf(root) })
            }
            JScrollPane(Modifier.fillMaxWidth().height(220.dp), border = null) {
                JTree(root = root, expandedNodes = expanded, onExpandedChange = { expanded = it })
            }
            HintText("The expansion set is hoisted; all visible descendants are expanded at once.")
        }
    }
}

@Composable
fun InsertNodeIntoTip() {
    val tree = remember { EditableTipTree(selectRoot = true) }
    var name by remember { mutableStateOf("inserted") }
    ScrollableExample {
        DemoSection("Insert node into") {
            DemoRow {
                JTextField(name, { name = it }, Modifier.width(180.dp))
                JButton("Insert first child", {
                    val parent = tree.selected ?: tree.root
                    tree.insert(JTreeNode(name.ifBlank { "inserted" })) { if (it == parent) 0 else -1 }
                })
            }
            JScrollPane(Modifier.fillMaxWidth().height(220.dp), border = null) {
                JTree(tree.root, selected = tree.selected, onSelectionChange = { tree.selected = it }, expandedNodes = tree.expanded, onExpandedChange = { tree.expanded = it })
            }
            HintText("InsertNodeInto is represented by prepending a child to the selected node.")
        }
    }
}

@Composable
fun InsertSiblingNodeTip() {
    val tree = remember { EditableTipTree(selectRoot = false) }
    var name by remember { mutableStateOf("sibling") }
    ScrollableExample {
        DemoSection("Insert sibling node") {
            DemoRow {
                JTextField(name, { name = it }, Modifier.width(180.dp))
                JButton("Insert sibling", {
                    val target = tree.selected
                    if (target != null && target != tree.root) {
                        tree.insert(JTreeNode(name.ifBlank { "sibling" })) { parent ->
                            val index = parent.children.indexOf(target)
                            if (index < 0) -1 else index + 1
                        }
                    }
                })
            }
            JScrollPane(Modifier.fillMaxWidth().height(220.dp), border = null) {
                JTree(tree.root, selected = tree.selected, onSelectionChange = { tree.selected = it }, expandedNodes = tree.expanded, onExpandedChange = { tree.expanded = it })
            }
            HintText("Select a node and insert a sibling immediately after it.")
        }
    }
}

@Composable
fun TraverseAllNodesTip() {
    val root = remember { tipTreeRoot() }
    ScrollableExample {
        DemoSection("Traverse all nodes") {
            JScrollPane(Modifier.fillMaxWidth().height(260.dp), border = null) {
                JTree(root = root)
            }
            HintText("The output below is produced by recursively walking the full tree model.")
        }
        OutputBox(labels(root))
    }
}

@Composable
fun ShowsRootHandlesTip() {
    val root = remember { tipTreeRoot() }
    var show by remember { mutableStateOf(true) }
    ScrollableExample {
        DemoSection("Shows root handles") {
            JCheckBox("Show root handles", show, { show = it })
            JScrollPane(Modifier.fillMaxWidth().height(220.dp), border = null) {
                JTree(root = root, showRootHandles = show)
            }
            HintText("The root handle disappears when showRootHandles is false.")
        }
    }
}

@Composable
fun TreeClearSelectionTip() {
    val root = remember { tipTreeRoot() }
    var selected by remember { mutableStateOf<JTreeNode?>(root) }
    ScrollableExample {
        DemoSection("Clear tree selection") {
            JScrollPane(Modifier.fillMaxWidth().height(220.dp), border = null) {
                JTree(root = root, selected = selected, onSelectionChange = { selected = it })
            }
            DemoRow {
                JButton("Clear selection", { selected = null })
                JLabel("Selected: ${selected?.label ?: "(none)"}")
            }
            HintText("Passing null to the selected state clears the highlight; selection can be restored by clicking.")
        }
    }
}
