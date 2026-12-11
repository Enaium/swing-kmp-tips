package cn.enaium.swing.tips.examples

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.hoverable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsHoveredAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cn.enaium.swing.SwingSelectionMode
import cn.enaium.swing.components.JButton
import cn.enaium.swing.components.JCheckBox
import cn.enaium.swing.components.JComboBox
import cn.enaium.swing.components.JEditorContentType
import cn.enaium.swing.components.JEditorPane
import cn.enaium.swing.components.JFileChooser
import cn.enaium.swing.components.JFileChooserFileSystem
import cn.enaium.swing.components.JFileChooserMode
import cn.enaium.swing.components.JFileEntry
import cn.enaium.swing.components.JLabel
import cn.enaium.swing.components.JList
import cn.enaium.swing.components.JMenuBar
import cn.enaium.swing.components.JMenuItemModel
import cn.enaium.swing.components.JMenuModel
import cn.enaium.swing.components.JOptionPane
import cn.enaium.swing.components.JOptionPaneMessageType
import cn.enaium.swing.components.JOptionPaneOptionType
import cn.enaium.swing.components.JOptionPaneSelection
import cn.enaium.swing.components.JPanel
import cn.enaium.swing.components.JPopupMenu
import cn.enaium.swing.components.JRadioButton
import cn.enaium.swing.components.JScrollPane
import cn.enaium.swing.components.JSpinner
import cn.enaium.swing.components.JTab
import cn.enaium.swing.components.JTabbedPane
import cn.enaium.swing.components.JTable
import cn.enaium.swing.components.JTableColumn
import cn.enaium.swing.components.JTextArea
import cn.enaium.swing.components.JTextField
import cn.enaium.swing.components.JTree
import cn.enaium.swing.components.JTreeNode
import cn.enaium.swing.components.JWindow
import cn.enaium.swing.components.MemoryFileChooserFileSystem
import cn.enaium.swing.components.SwingTabPlacement
import cn.enaium.swing.theme.LocalSwingLookAndFeel
import cn.enaium.swing.tips.gallery.DemoRow
import cn.enaium.swing.tips.gallery.DemoSection
import cn.enaium.swing.tips.gallery.HintText
import cn.enaium.swing.tips.gallery.OutputBox
import cn.enaium.swing.tips.gallery.ScrollableExample
import kotlinx.coroutines.delay

private fun g08FileSystem(): JFileChooserFileSystem = MemoryFileChooserFileSystem(
    homePath = "Documents",
    entries = listOf(
        JFileEntry("Projects", "Documents/Projects", isDirectory = true),
        JFileEntry("Images", "Documents/Images", isDirectory = true),
        JFileEntry("Archive", "Documents/Archive", isDirectory = true),
        JFileEntry("README.md", "Documents/README.md", size = 2840),
        JFileEntry("Main.kt", "Documents/Main.kt", size = 4096),
        JFileEntry("notes.txt", "Documents/notes.txt", size = 512),
        JFileEntry("report.txt", "Documents/report.txt", size = 2048),
        JFileEntry("docs.txt", "Documents/Projects/docs.txt", size = 800),
        JFileEntry("logo.png", "Documents/Images/logo.png", size = 24780),
        JFileEntry("icon.png", "Documents/Images/icon.png", size = 1024),
    ),
)

private fun g08Tree(): JTreeNode = JTreeNode(
    "Root",
    listOf(
        JTreeNode("Set 001", listOf(JTreeNode("111111111"), JTreeNode("22222222222"))),
        JTreeNode("Set 002", listOf(JTreeNode("bbb bbb"), JTreeNode("eee eee eee"))),
        JTreeNode("Set 003", listOf(JTreeNode("aaa aaa aaa"), JTreeNode("ccc ccc ccc"))),
        JTreeNode("Set 004", listOf(JTreeNode("zzz zz zz"))),
    ),
)

private fun g08EditableTree(): JTreeNode = JTreeNode(
    "root",
    listOf(
        JTreeNode("sports", listOf(JTreeNode("soccer"), JTreeNode("tennis"))),
        JTreeNode("food", listOf(JTreeNode("pizza"), JTreeNode("sushi"))),
        JTreeNode("colors", listOf(JTreeNode("blue"), JTreeNode("green"))),
    ),
)

private fun g08AllNodes(node: JTreeNode): Set<JTreeNode> = buildSet {
    add(node)
    node.children.forEach { addAll(g08AllNodes(it)) }
}

private fun g08FindPath(node: JTreeNode, label: String): List<JTreeNode>? {
    if (node.label == label) return listOf(node)
    node.children.forEach { child ->
        val rest = g08FindPath(child, label)
        if (rest != null) return listOf(node) + rest
    }
    return null
}

internal fun renameTipTreeNode(
    node: JTreeNode,
    target: JTreeNode,
    label: String,
    onReplaced: (JTreeNode, JTreeNode) -> Unit,
): JTreeNode {
    if (node == target) {
        return node.copy(label = label).also { onReplaced(node, it) }
    }
    node.children.forEachIndexed { index, child ->
        val updated = renameTipTreeNode(child, target, label, onReplaced)
        if (child != updated) {
            val children = node.children.toMutableList().apply { set(index, updated) }
            return node.copy(children = children).also { onReplaced(node, it) }
        }
    }
    return node
}

@Composable
private fun G08ExtendTabs(
    titles: List<String>,
    selected: Int,
    onSelect: (Int) -> Unit,
    extendToBase: Boolean,
) {
    val look = LocalSwingLookAndFeel.current
    val strip = if (extendToBase) look.colors.tabBackground else Color.Transparent
    Column(Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(30.dp)
                .background(if (extendToBase) look.colors.tabBackground else Color.Transparent),
            verticalAlignment = Alignment.Bottom,
        ) {
            titles.forEachIndexed { index, title ->
                Box(
                    modifier = Modifier
                        .height(30.dp)
                        .background(strip)
                        .clickable { onSelect(index) }
                        .padding(horizontal = 8.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    JLabel(
                        text = title,
                        color = if (index == selected) look.colors.tabSelectedForeground else look.colors.foreground,
                        fontSize = 12.sp,
                    )
                }
            }
        }
        Box(
            Modifier
                .fillMaxWidth()
                .height(if (extendToBase) 10.dp else 2.dp)
                .background(if (extendToBase) look.colors.tabBackground else look.colors.border),
        )
        JPanel(Modifier.fillMaxWidth().height(64.dp)) {
            JLabel(
                text = "${titles[selected]} content",
                modifier = Modifier.padding(10.dp),
                color = look.colors.disabledForeground,
                fontSize = 12.sp,
            )
        }
    }
}

@Composable
private fun G08CollapsibleTabs(
    titles: List<String>,
    selected: Int,
    onSelect: (Int) -> Unit,
) {
    val look = LocalSwingLookAndFeel.current
    Column(Modifier.fillMaxWidth()) {
        Row(
            modifier = Modifier.fillMaxWidth().height(30.dp).background(look.colors.tabBackground),
            verticalAlignment = Alignment.Bottom,
        ) {
            titles.forEachIndexed { index, title ->
                val active = index == selected
                Box(
                    modifier = Modifier
                        .height(30.dp)
                        .width(if (active) 116.dp else 34.dp)
                        .background(if (active) look.colors.tabSelectedBackground else Color.Transparent)
                        .clickable { onSelect(index) },
                    contentAlignment = Alignment.Center,
                ) {
                    JLabel(
                        text = if (active) title else title.take(1),
                        color = if (active) look.colors.tabSelectedForeground else look.colors.foreground,
                        fontSize = 12.sp,
                        maxLines = 1,
                    )
                }
            }
        }
        JPanel(Modifier.fillMaxWidth().height(80.dp)) {
            JLabel(
                text = "${titles[selected]} content",
                modifier = Modifier.padding(12.dp),
                color = look.colors.disabledForeground,
                fontSize = 12.sp,
            )
        }
    }
}

@Composable
private fun G08SplitButton(
    title: String,
    items: List<String>,
    onAction: (String) -> Unit,
) {
    var open by remember { mutableStateOf(false) }
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    Box {
        Row(
            modifier = Modifier.hoverable(interaction),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            JButton(title, { onAction("$title title area clicked") }, minWidth = 112.dp)
            if (hovered) {
                JButton("▾", { open = true }, minWidth = 34.dp)
            }
        }
        JPopupMenu(
            entries = items.map { item ->
                JMenuItemModel.Action(item, {
                    open = false
                    onAction("$item selected")
                })
            },
            visible = open,
            onDismissRequest = { open = false },
            minWidth = 150.dp,
        )
    }
}

@Composable
fun EditTabTitleTip() {
    var titles by remember { mutableStateOf(listOf("Shortcuts", "JLabel", "JTree", "JButton")) }
    var selected by remember { mutableIntStateOf(0) }
    var draft by remember { mutableStateOf("Shortcuts") }
    ScrollableExample {
        DemoSection("Edit a tab title") {
            JTabbedPane(
                tabs = titles.map { title ->
                    JTab(title = title, content = { JLabel("$title content", Modifier.padding(12.dp)) })
                },
                selectedIndex = selected.coerceIn(0, titles.lastIndex),
                onSelectedIndexChange = {
                    selected = it
                    draft = titles[it]
                },
                modifier = Modifier.fillMaxWidth().height(170.dp),
            )
            DemoRow {
                JTextField(draft, { draft = it }, Modifier.width(200.dp), placeholder = "Tab title")
                JButton("Rename tab", {
                    if (draft.isNotBlank() && selected in titles.indices) {
                        titles = titles.toMutableList().also { it[selected] = draft.trim() }
                    }
                })
            }
            HintText("Select a tab, type a new title and apply the rename.")
        }
        OutputBox("Selected tab: ${titles[selected]}")
    }
}

@Composable
fun EditableComboCellEditorTip() {
    val choices = remember {
        mapOf(
            "colors" to listOf("blue", "violet", "red", "yellow"),
            "sports" to listOf("basketball", "soccer", "football", "hockey"),
            "food" to listOf("hot dogs", "pizza", "ravioli", "bananas"),
        )
    }
    var rows by remember {
        mutableStateOf(
            listOf(
                listOf("colors", "blue"),
                listOf("sports", "soccer"),
                listOf("food", "pizza"),
            ),
        )
    }
    var selected by remember { mutableStateOf<Int?>(0) }
    ScrollableExample {
        DemoSection("Combo box cell editor") {
            JScrollPane(Modifier.fillMaxWidth().height(150.dp), border = null) {
                JTable(
                    columns = listOf(
                        JTableColumn("Column1", width = 140.dp),
                        JTableColumn("Column2", width = 180.dp),
                    ),
                    rows = rows,
                    selectedRow = selected,
                    onSelectedRowChange = { selected = it },
                )
            }
            val row = selected
            if (row != null && row in rows.indices) {
                val options = choices[rows[row][0]].orEmpty()
                val current = options.indexOf(rows[row][1]).coerceAtLeast(0)
                JComboBox(
                    items = options,
                    selectedIndex = current,
                    onSelectedIndexChange = { index ->
                        val value = options.getOrNull(index)
                        if (value != null) {
                            rows = rows.toMutableList().also { list ->
                                list[row] = list[row].toMutableList().also { it[1] = value }
                            }
                        }
                    },
                    modifier = Modifier.width(200.dp),
                )
            }
            HintText("Pick a row, then choose its value from the editable combo box below.")
        }
        OutputBox(rows.joinToString(" | ") { "${it[0]}=${it[1]}" })
    }
}

@Composable
fun EditableTreePathTip() {
    val initial = remember { g08EditableTree() }
    var root by remember { mutableStateOf(initial) }
    var expanded by remember { mutableStateOf(g08AllNodes(initial)) }
    var selected by remember { mutableStateOf(initial.children.first().children.first()) }
    var draft by remember { mutableStateOf(selected.label) }
    var log by remember { mutableStateOf(listOf("Select a leaf node.")) }
    ScrollableExample {
        DemoSection("Editable tree path") {
            JScrollPane(Modifier.fillMaxWidth().height(170.dp), border = null) {
                JTree(
                    root = root,
                    selected = selected,
                    onSelectionChange = { node ->
                        selected = node
                        draft = node.label
                        log = (log + "selected ${node.label}").takeLast(5)
                    },
                    expandedNodes = expanded,
                    onExpandedChange = { expanded = it },
                )
            }
            DemoRow {
                JTextField(draft, { draft = it }, Modifier.width(190.dp), placeholder = "Leaf label")
                JButton("Rename leaf", {
                    val target = selected
                    if (target.children.isNotEmpty() || draft.isBlank()) {
                        log = (log + "Only non-empty leaf labels are editable.").takeLast(5)
                    } else {
                        val label = draft.trim()
                        root = renameTipTreeNode(root, target, label) { old, replacement ->
                            if (old in expanded) expanded = expanded - old + replacement
                            if (old == target) selected = replacement
                        }
                        draft = label
                        log = (log + "renamed ${target.label} -> $label").takeLast(5)
                    }
                })
            }
            JTextArea(log.joinToString("\n"), {}, rows = 4, editable = false)
            HintText("JTree.isPathEditable only allows leaf labels; every edit is logged.")
        }
    }
}

@Composable
fun EditorPaneListStyleTip() {
    var bulleted by remember { mutableStateOf(false) }
    val bullet = if (bulleted) "•" else "-"
    val html = "<html><body><h2>H2</h2><p>text</p><ul>" +
        "<li>list: $bullet bullet</li><li>second item</li></ul></body></html>"
    ScrollableExample {
        DemoSection("Editor pane list style") {
            JCheckBox("Use generated bullet marker", bulleted, { bulleted = it })
            JEditorPane(
                text = html,
                modifier = Modifier.fillMaxWidth().height(150.dp),
                contentType = JEditorContentType.Html,
            )
            HintText("The left marker of each list item is swapped in the HTML model.")
        }
        OutputBox(if (bulleted) "list-style marker: •" else "list-style marker: default")
    }
}

@Composable
fun ElementAttributeTip() {
    var message by remember { mutableStateOf("Hover the labels or activate the link.") }
    val html = "<html><body>" +
        "span tag: <span style='background:#88ff88;' title='tooltip: span[@title]'>span</span><br/>" +
        "div tag: div div div<br/>" +
        "<a href='https://ateraimemo.com/' title='Title: JST'>Java Swing Tips</a>" +
        "</body></html>"
    ScrollableExample {
        DemoSection("Element attributes and tooltips") {
            JEditorPane(
                text = html,
                modifier = Modifier.fillMaxWidth().height(130.dp),
                contentType = JEditorContentType.Html,
                onHyperlinkActivated = { message = "Link activated: $it" },
            )
            DemoRow {
                JLabel("span", toolTipText = "tooltip: span[@title]")
                JLabel("div", toolTipText = "tooltip: div[@title]")
                JButton("Inspect span title", { message = "tooltip: span[@title]" })
                JButton("Inspect div title", { message = "tooltip: div[@title]" })
            }
            HintText("HTML title attributes become tooltips; the span and div titles are also exposed above.")
        }
        OutputBox(message)
    }
}

@Composable
fun EmptiesLastTableRowSorterTip() {
    val base = remember {
        listOf("aaa", "ddd", "bbb", "eee", "ccc", "ddd", "fff", "fff", "", "", "", "", "")
    }
    var emptiesLast by remember { mutableStateOf(true) }
    val sorted = remember(base, emptiesLast) {
        if (emptiesLast) {
            base.sortedWith(compareBy<String> { it.isEmpty() }.thenBy { it })
        } else {
            base.sorted()
        }
    }
    ScrollableExample {
        DemoSection("Empties last table row sorter") {
            JCheckBox("Place empty values last", emptiesLast, { emptiesLast = it })
            JScrollPane(Modifier.fillMaxWidth().height(190.dp), border = null) {
                JTable(
                    columns = listOf(JTableColumn("Name", width = 260.dp)),
                    rows = sorted.map { listOf(it) },
                    selectedRow = null,
                    onSelectedRowChange = {},
                )
            }
            HintText("A custom comparator keeps blank rows at the bottom while sorting the rest.")
        }
        OutputBox("${sorted.count { it.isEmpty() }} empty rows at the bottom")
    }
}

@Composable
fun EnableToolTipModeTip() {
    var mode by remember { mutableStateOf("allWindows") }
    ScrollableExample {
        DemoSection("Tooltip mode") {
            DemoRow {
                JRadioButton("allWindows", mode == "allWindows", { if (it) mode = "allWindows" })
                JRadioButton("activeApplication", mode == "activeApplication", { if (it) mode = "activeApplication" })
            }
            DemoRow {
                JLabel("label", toolTipText = "JLabel")
                JTextField("text field", {}, Modifier.width(150.dp), toolTipText = "JTextField")
                JButton("button", {}, toolTipText = "JButton")
            }
            HintText("Hover the label, field and button to see tooltips in the selected mode.")
        }
        OutputBox("ToolTipManager.enableToolTipMode = $mode")
    }
}

@Composable
fun EnabledAtTip() {
    var advanced by remember { mutableStateOf(false) }
    var selected by remember { mutableIntStateOf(0) }
    ScrollableExample {
        DemoSection("Enable a tab at an index") {
            JCheckBox("Enable Advanced tab", advanced, {
                advanced = it
                if (!it && selected == 1) selected = 0
            })
            JTabbedPane(
                tabs = listOf(
                    JTab("Preferences", content = { JLabel("Preferences content", Modifier.padding(14.dp)) }),
                    JTab(
                        title = "Advanced",
                        enabled = advanced,
                        toolTipText = if (advanced) "Available" else "Disabled at index 1",
                        content = { JLabel("Advanced content", Modifier.padding(14.dp)) },
                    ),
                ),
                selectedIndex = selected,
                onSelectedIndexChange = { selected = it },
                modifier = Modifier.fillMaxWidth().height(160.dp),
            )
            HintText("setEnabledAt(1, flag) is represented by the enabled tab model entry.")
        }
        OutputBox("Advanced tab enabled: $advanced")
    }
}

@Composable
fun EnumInputSelectTip() {
    val placements = listOf("TOP", "LEFT", "BOTTOM", "RIGHT")
    var placement by remember { mutableIntStateOf(0) }
    var tabIndex by remember { mutableIntStateOf(0) }
    var menuOpen by remember { mutableStateOf(false) }
    ScrollableExample {
        DemoSection("Select an enum value") {
            DemoRow {
                Box {
                    JButton("Placement menu ▾", { menuOpen = true })
                    JPopupMenu(
                        entries = placements.mapIndexed { index, label ->
                            JMenuItemModel.Radio(label, placement == index, {
                                placement = index
                                menuOpen = false
                            })
                        },
                        visible = menuOpen,
                        onDismissRequest = { menuOpen = false },
                    )
                }
                JComboBox(
                    items = placements,
                    selectedIndex = placement,
                    onSelectedIndexChange = { placement = it },
                    modifier = Modifier.width(130.dp),
                )
                JSpinner(
                    value = placement,
                    onValueChange = { placement = it.coerceIn(0, placements.lastIndex) },
                    min = 0,
                    max = placements.lastIndex,
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                placements.forEachIndexed { index, label ->
                    JRadioButton(label, placement == index, { if (it) placement = index })
                }
            }
            JTabbedPane(
                tabs = listOf(
                    JTab("JTree", content = { JLabel("tree", Modifier.padding(10.dp)) }),
                    JTab("JTable", content = { JLabel("table", Modifier.padding(10.dp)) }),
                    JTab("JButton", content = { JLabel("button", Modifier.padding(10.dp)) }),
                ),
                selectedIndex = tabIndex,
                onSelectedIndexChange = { tabIndex = it },
                modifier = Modifier.fillMaxWidth().height(150.dp),
                tabPlacement = when (placement) {
                    1 -> SwingTabPlacement.Left
                    2 -> SwingTabPlacement.Bottom
                    3 -> SwingTabPlacement.Right
                    else -> SwingTabPlacement.Top
                },
            )
            HintText("Menu radio item, radio buttons, combo box and spinner all drive the same enum state.")
        }
        OutputBox("TabPlacement = ${placements[placement]}")
    }
}

@Composable
fun EnumSetTip() {
    val symbols = listOf("r", "w", "x")
    var permissions by remember {
        mutableStateOf(
            listOf(
                setOf("r", "w", "x"),
                setOf("r"),
                emptySet<String>(),
            ),
        )
    }
    fun toggle(row: Int, symbol: String, checked: Boolean) {
        val next = permissions[row].let { if (checked) it + symbol else it - symbol }
        permissions = permissions.toMutableList().also { it[row] = next }
    }
    fun octal(set: Set<String>): Int =
        (if ("r" in set) 4 else 0) + (if ("w" in set) 2 else 0) + (if ("x" in set) 1 else 0)
    val octalText = permissions.joinToString("") { octal(it).toString() }
    val rwx = permissions.joinToString("") { set ->
        (if ("r" in set) "r" else "-") + (if ("w" in set) "w" else "-") + (if ("x" in set) "x" else "-")
    }
    val owners = listOf("owner", "group", "other")
    ScrollableExample {
        DemoSection("EnumSet permissions") {
            owners.forEachIndexed { row, owner ->
                DemoRow {
                    JLabel(owner, Modifier.width(60.dp))
                    symbols.forEach { symbol ->
                        JCheckBox(symbol, symbol in permissions[row], { toggle(row, symbol, it) })
                    }
                }
            }
            HintText("Each row stores an EnumSet; the octal mode and rwx string are recomputed from it.")
        }
        OutputBox("-$octalText  $rwx", emphasis = true)
    }
}

@Composable
fun EventListenerTip() {
    var fontSize by remember { mutableIntStateOf(12) }
    ScrollableExample {
        DemoSection("Custom event listener") {
            JMenuBar(
                menus = listOf(
                    JMenuModel(
                        "Font",
                        listOf(
                            JMenuItemModel.Action("32pt", { fontSize = 32 }),
                            JMenuItemModel.Action("12pt", { fontSize = 12 }),
                        ),
                    ),
                ),
                modifier = Modifier.fillMaxWidth(),
            )
            DemoRow {
                JLabel("JLabel", fontSize = fontSize.sp)
                JLabel("test test", fontSize = fontSize.sp)
                JLabel("JButton", fontSize = fontSize.sp)
            }
            HintText("A font-change event fans out to every registered listener.")
        }
        OutputBox("Current font size: ${fontSize}pt")
    }
}

@Composable
fun ExpandActiveTabWidthTip() {
    val titles = listOf("Alpha", "Bravo", "Charlie", "Delta", "Echo", "Foxtrot")
    var selected by remember { mutableIntStateOf(0) }
    ScrollableExample {
        DemoSection("Expand only the active tab") {
            G08CollapsibleTabs(titles, selected, { selected = it })
            HintText("Inactive tabs collapse to one glyph; the selected tab expands to its full title.")
        }
    }
}

@Composable
fun ExpandablePanelTip() {
    var expanded by remember { mutableIntStateOf(0) }
    var checkA by remember { mutableStateOf(true) }
    var checkB by remember { mutableStateOf(false) }
    var choice by remember { mutableStateOf("cc") }
    val titles = listOf("Panel1", "Panel2", "Panel3")
    ScrollableExample {
        DemoSection("Expandable panels") {
            titles.forEachIndexed { index, title ->
                DemoRow {
                    JButton(
                        text = (if (expanded == index) "▾ " else "▸ ") + title,
                        onClick = { expanded = if (expanded == index) -1 else index },
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.Start,
                    )
                }
                if (expanded == index) {
                    JPanel(Modifier.fillMaxWidth()) {
                        Column(
                            Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            when (index) {
                                0 -> {
                                    JCheckBox("11111", checkA, { checkA = it })
                                    JCheckBox("2222222222", checkB, { checkB = it })
                                }

                                1 -> (0..5).forEach { JLabel("0$it") }

                                else -> listOf("aa", "bb", "cc").forEach { option ->
                                    JRadioButton(option, choice == option, { if (it) choice = option })
                                }
                            }
                        }
                    }
                }
            }
            HintText("Only one panel is expanded; the other panels collapse in place.")
        }
        OutputBox("Expanded: ${if (expanded in titles.indices) titles[expanded] else "none"}")
    }
}

@Composable
fun ExpandableSplitButtonTip() {
    var message by remember { mutableStateOf("Hover a button, then click its arrow.") }
    ScrollableExample {
        DemoSection("Expandable split button") {
            G08SplitButton("Project", listOf("Edit", "Copy", "Share", "Delete")) { message = it }
            G08SplitButton("Settings", listOf("General", "Security", "Network")) { message = it }
            G08SplitButton("Dashboard", listOf("Overview", "Reports")) { message = it }
            HintText("Hovering reveals the arrow area; clicking it opens the split button's popup menu.")
        }
        OutputBox(message)
    }
}

@Composable
fun ExpandedDescendantsTip() {
    val root = remember { g08Tree() }
    var expanded by remember { mutableStateOf(setOf(root)) }
    var saved by remember { mutableStateOf(setOf(root)) }
    ScrollableExample {
        DemoSection("Save expanded descendants") {
            DemoRow {
                JButton("Save", { saved = expanded })
                JButton("Load", { expanded = saved })
                JButton("Expand", { expanded = g08AllNodes(root) })
                JButton("Collapse", { expanded = emptySet() })
            }
            JScrollPane(Modifier.fillMaxWidth().height(190.dp), border = null) {
                JTree(
                    root = root,
                    expandedNodes = expanded,
                    onExpandedChange = { expanded = it },
                )
            }
            HintText("The expanded path set is saved and restored as a whole.")
        }
        OutputBox("Expanded nodes: ${expanded.size} / saved: ${saved.size}")
    }
}

@Composable
fun ExpandingTextAreaTip() {
    var text by remember { mutableStateOf("The quick brown fox jumps over the lazy dog.") }
    var focused by remember { mutableStateOf(false) }
    var forced by remember { mutableStateOf(false) }
    val rows = if (focused || forced) 5 else 1
    ScrollableExample {
        DemoSection("Expanding text area") {
            JTextArea(
                value = text,
                onValueChange = { text = it },
                modifier = Modifier.fillMaxWidth().onFocusChanged { focused = it.isFocused },
                lineWrap = true,
                rows = rows,
            )
            DemoRow {
                JCheckBox("Force expanded", forced, { forced = it })
                JLabel("rows = $rows")
            }
            HintText("Focusing the text area grows it from one row to five; losing focus shrinks it.")
        }
        OutputBox("Chars: ${text.length}, rows: $rows")
    }
}

@Composable
fun ExpandsSelectedPathsTip() {
    val root = remember { g08EditableTree() }
    var expandedFalse by remember { mutableStateOf(setOf(root)) }
    var expandedTrue by remember { mutableStateOf(setOf(root)) }
    var selectedFalse by remember { mutableStateOf<JTreeNode?>(null) }
    var selectedTrue by remember { mutableStateOf<JTreeNode?>(null) }
    ScrollableExample {
        DemoSection("expandsSelectedPaths") {
            DemoRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    JLabel("false", color = LocalSwingLookAndFeel.current.colors.disabledForeground)
                    JScrollPane(Modifier.fillMaxWidth().height(150.dp), border = null) {
                        JTree(
                            root = root,
                            selected = selectedFalse,
                            onSelectionChange = { selectedFalse = it },
                            expandedNodes = expandedFalse,
                            onExpandedChange = { expandedFalse = it },
                        )
                    }
                }
                Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    JLabel("true", color = LocalSwingLookAndFeel.current.colors.disabledForeground)
                    JScrollPane(Modifier.fillMaxWidth().height(150.dp), border = null) {
                        JTree(
                            root = root,
                            selected = selectedTrue,
                            onSelectionChange = { selectedTrue = it },
                            expandedNodes = expandedTrue,
                            onExpandedChange = { expandedTrue = it },
                        )
                    }
                }
            }
            DemoRow {
                JButton("Select soccer", {
                    val path = g08FindPath(root, "soccer")
                    if (path != null) {
                        selectedFalse = path.last()
                        selectedTrue = path.last()
                        expandedTrue = expandedTrue + path
                    }
                })
                JLabel("Target: soccer")
            }
            HintText("Only the right tree expands the ancestors of the selected path.")
        }
        OutputBox("false: ${selectedFalse?.label ?: "none"}  |  true: ${selectedTrue?.label ?: "none"}")
    }
}

@Composable
fun ExplorerLikeTableTip() {
    var rows by remember {
        mutableStateOf(
            listOf(
                "test1.jpg" to "11111",
                "test1234.jpg" to "",
                "test15354.gif" to "22222",
                "t.png" to "comment",
                "33333.jpg" to "123",
                "4444444444444444.mpg" to "test",
            ),
        )
    }
    var selected by remember { mutableStateOf<Int?>(0) }
    var menuOpen by remember { mutableStateOf(false) }
    ScrollableExample {
        DemoSection("Explorer-like file table") {
            DemoRow {
                Box {
                    JButton("☰", { menuOpen = true }, minWidth = 36.dp)
                    JPopupMenu(
                        entries = listOf(
                            JMenuItemModel.Action("add", {
                                menuOpen = false
                                rows = rows + ("New row" to "${rows.size}")
                            }),
                            JMenuItemModel.Action("delete", {
                                menuOpen = false
                                val index = selected
                                if (index != null && index in rows.indices) {
                                    rows = rows.filterIndexed { i, _ -> i != index }
                                    selected = null
                                }
                            }),
                            JMenuItemModel.Action("clearSelection", {
                                menuOpen = false
                                selected = null
                            }),
                        ),
                        visible = menuOpen,
                        onDismissRequest = { menuOpen = false },
                    )
                }
                JLabel("Name / Comment")
            }
            JScrollPane(Modifier.fillMaxWidth().height(190.dp), border = null) {
                JTable(
                    columns = listOf(
                        JTableColumn("Name", width = 220.dp),
                        JTableColumn("Comment", width = 160.dp),
                    ),
                    rows = rows.map { listOf(it.first, it.second) },
                    selectedRow = selected,
                    onSelectedRowChange = { selected = it },
                )
            }
            HintText("A popup menu adds, deletes and clears the selected file row.")
        }
        OutputBox("${rows.size} files, selected: ${selected?.let { rows.getOrNull(it)?.first } ?: "none"}")
    }
}

@Composable
fun ExportAsDragOrExportToClipboardTip() {
    var items by remember {
        mutableStateOf(listOf("red", "blue", "green", "cyan", "orange", "pink", "magenta"))
    }
    var selected by remember { mutableStateOf<Set<Int>>(emptySet()) }
    var clipboard by remember { mutableStateOf<List<String>>(emptyList()) }
    var dragExport by remember { mutableStateOf(true) }
    var clipExport by remember { mutableStateOf(true) }
    var clipImport by remember { mutableStateOf(true) }
    var message by remember { mutableStateOf("Select one or more colours.") }
    fun export(move: Boolean) {
        val chosen = selected.sorted().mapNotNull { items.getOrNull(it) }
        if (chosen.isEmpty()) {
            message = "Nothing selected."
        } else {
            clipboard = chosen
            if (move) {
                items = items.filterIndexed { index, _ -> index !in selected }
                selected = emptySet()
                message = "Moved ${chosen.size} item(s) to the clipboard."
            } else {
                message = "Copied ${chosen.size} item(s) to the clipboard."
            }
        }
    }
    ScrollableExample {
        DemoSection("Export as drag or to clipboard") {
            DemoRow {
                JCheckBox("canExportAsDrag", dragExport, { dragExport = it })
                JCheckBox("canExportToClipboard", clipExport, { clipExport = it })
                JCheckBox("canImportFromClipboard", clipImport, { clipImport = it })
            }
            DemoRow {
                JScrollPane(Modifier.weight(1f).height(170.dp), border = null) {
                    JList(
                        items = items,
                        selectedIndices = selected,
                        onSelectionChange = { selected = it },
                        selectionMode = SwingSelectionMode.MultipleInterval,
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    JButton("Drag", { if (dragExport) export(false) else message = "Drag export disabled." })
                    JButton("Copy", { if (clipExport) export(false) else message = "Clipboard export disabled." }, enabled = clipExport)
                    JButton("Cut", { if (clipExport) export(true) else message = "Clipboard export disabled." }, enabled = clipExport)
                    JButton("Paste", {
                        if (clipImport && clipboard.isNotEmpty()) {
                            items = items + clipboard
                            message = "Pasted ${clipboard.size} item(s)."
                        } else {
                            message = if (clipboard.isEmpty()) "Clipboard is empty." else "Clipboard import disabled."
                        }
                    }, enabled = clipImport)
                }
            }
            HintText("Each export path is gated by its client property, as in the transfer handler.")
        }
        OutputBox("$message  (clipboard: ${clipboard.size})")
    }
}

@Composable
fun ExportToClipboardTip() {
    var left by remember { mutableStateOf(listOf("red", "blue", "green", "cyan")) }
    var right by remember { mutableStateOf(listOf("orange", "pink", "magenta")) }
    var leftSelected by remember { mutableStateOf<Set<Int>>(emptySet()) }
    var rightSelected by remember { mutableStateOf<Set<Int>>(emptySet()) }
    var clipboard by remember { mutableStateOf<List<String>>(emptyList()) }
    var message by remember { mutableStateOf("Drag or copy items between the two lists.") }
    ScrollableExample {
        DemoSection("Two lists and the clipboard") {
            DemoRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                JScrollPane(Modifier.weight(1f).height(170.dp), border = null) {
                    JList(
                        items = left,
                        selectedIndices = leftSelected,
                        onSelectionChange = { leftSelected = it },
                        selectionMode = SwingSelectionMode.MultipleInterval,
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    JButton(">", {
                        if (leftSelected.isNotEmpty()) {
                            right = right + leftSelected.sorted().map { left[it] }
                            left = left.filterIndexed { index, _ -> index !in leftSelected }
                            leftSelected = emptySet()
                            message = "Moved selection to the right list."
                        }
                    }, minWidth = 36.dp)
                    JButton("<", {
                        if (rightSelected.isNotEmpty()) {
                            left = left + rightSelected.sorted().map { right[it] }
                            right = right.filterIndexed { index, _ -> index !in rightSelected }
                            rightSelected = emptySet()
                            message = "Moved selection to the left list."
                        }
                    }, minWidth = 36.dp)
                }
                JScrollPane(Modifier.weight(1f).height(170.dp), border = null) {
                    JList(
                        items = right,
                        selectedIndices = rightSelected,
                        onSelectionChange = { rightSelected = it },
                        selectionMode = SwingSelectionMode.MultipleInterval,
                    )
                }
            }
            DemoRow {
                JButton("Copy left", {
                    clipboard = leftSelected.sorted().mapNotNull { left.getOrNull(it) }
                    message = "Copied ${clipboard.size} item(s)."
                })
                JButton("Paste right", {
                    if (clipboard.isNotEmpty()) {
                        right = right + clipboard
                        message = "Pasted ${clipboard.size} item(s) into the right list."
                    }
                })
            }
            HintText("Selection transfer and clipboard copy/paste are both available.")
        }
        OutputBox("$message  (left ${left.size}, right ${right.size})")
    }
}

@Composable
fun ExtendTabsToBaseTip() {
    val titles = listOf("JTable", "JTree", "JLabel", "JButton", "JSplitPane")
    var selectedTrue by remember { mutableIntStateOf(0) }
    var selectedFalse by remember { mutableIntStateOf(1) }
    ScrollableExample {
        DemoSection("extendTabsToBase = true") {
            G08ExtendTabs(titles, selectedTrue, { selectedTrue = it }, extendToBase = true)
        }
        DemoSection("extendTabsToBase = false") {
            G08ExtendTabs(titles, selectedFalse, { selectedFalse = it }, extendToBase = false)
        }
        HintText("The true variant paints the tab strip down to the content base; the false variant leaves a border gap.")
    }
}

@Composable
fun ExtraToolBarInTitleBarTip() {
    val look = LocalSwingLookAndFeel.current
    val root = remember { g08Tree() }
    var clicks by remember { mutableIntStateOf(0) }
    var selected by remember { mutableStateOf<JTreeNode?>(null) }
    ScrollableExample {
        DemoSection("Extra toolbar buttons in the title bar") {
            JPanel(Modifier.fillMaxWidth(), background = look.colors.titleBarBackground) {
                Row(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    JLabel(
                        text = "Workspace",
                        modifier = Modifier.weight(1f),
                        color = look.colors.titleBarForeground,
                    )
                    JButton("...", { clicks += 1 }, minWidth = 30.dp, toolTipText = "Extra JButton: ...")
                    JButton("●", { clicks += 1 }, minWidth = 30.dp, toolTipText = "Extra JButton: icon")
                }
            }
            JScrollPane(Modifier.fillMaxWidth().height(170.dp), border = null) {
                JTree(root = root, selected = selected, onSelectionChange = { selected = it })
            }
            HintText("The extra buttons sit in the title bar strip instead of a separate floating window.")
        }
        OutputBox("Extra button clicks: $clicks, selected: ${selected?.label ?: "none"}")
    }
}

@Composable
fun ExtractFramesFromAnimatedGifTip() {
    val look = LocalSwingLookAndFeel.current
    var frame by remember { mutableIntStateOf(0) }
    var playing by remember { mutableStateOf(true) }
    LaunchedEffect(playing) {
        if (playing) {
            while (true) {
                delay(140)
                frame = (frame + 1) % 8
            }
        }
    }
    ScrollableExample {
        DemoSection("Extract frames from an animated image") {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                repeat(8) { index ->
                    val active = index == frame
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .background(look.colors.fieldBackground)
                            .border(
                                width = if (active) 2.dp else 1.dp,
                                color = if (active) look.colors.accent else look.colors.border,
                            )
                            .clickable {
                                frame = index
                                playing = false
                            },
                        contentAlignment = Alignment.Center,
                    ) {
                        Canvas(Modifier.size(30.dp)) {
                            val angle = index * (6.2831855f / 8f)
                            val cx = size.width / 2f + kotlin.math.cos(angle) * size.width * 0.28f
                            val cy = size.height / 2f + kotlin.math.sin(angle) * size.height * 0.28f
                            drawCircle(
                                color = look.colors.accent,
                                radius = size.minDimension * 0.17f,
                                center = Offset(cx, cy),
                            )
                            drawCircle(
                                color = look.colors.border,
                                radius = size.minDimension * 0.36f,
                                center = Offset(size.width / 2f, size.height / 2f),
                            )
                        }
                    }
                }
            }
            DemoRow {
                JButton(if (playing) "Pause" else "Play", { playing = !playing })
                JLabel("frame ${frame + 1} / 8")
            }
            HintText("Frames are generated as positions around a circle; selecting a frame pauses playback.")
        }
        OutputBox("Frame $frame rendered from generated content")
    }
}

@Composable
fun FIFODocumentTip() {
    var running by remember { mutableStateOf(false) }
    var tick by remember { mutableIntStateOf(0) }
    LaunchedEffect(running) {
        while (running) {
            delay(350)
            tick += 1
        }
    }
    val lines = ((tick - 9).coerceAtLeast(1)..tick).map { "event $it" }
    ScrollableExample {
        DemoSection("FIFO document") {
            JTextArea(lines.joinToString("\n"), {}, rows = 8, editable = false)
            DemoRow {
                JButton("Start", { running = true })
                JButton("Stop", { running = false })
                JButton("Clear", { tick = 0 })
                JLabel("lines: ${lines.size}")
            }
            HintText("A document filter removes the oldest lines so at most ten remain.")
        }
        OutputBox("Events: $tick, retained: ${lines.size}")
    }
}

@Composable
fun FadeTip() {
    var shown by remember { mutableStateOf(true) }
    val alpha by animateFloatAsState(if (shown) 1f else 0f, label = "fade")
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("Fade an image") {
            Box(
                modifier = Modifier.fillMaxWidth().height(170.dp).background(Color.Black),
                contentAlignment = Alignment.Center,
            ) {
                Canvas(Modifier.size(110.dp).alpha(alpha)) {
                    drawCircle(look.colors.accent, radius = size.minDimension * 0.46f)
                    drawCircle(Color.Black, radius = size.minDimension * 0.22f)
                    drawCircle(look.colors.warning, radius = size.minDimension * 0.10f)
                }
            }
            JButton(if (shown) "Fade out" else "Fade in", { shown = !shown })
            HintText("The generated graphic is painted over black with an animated alpha composite.")
        }
        OutputBox("Opacity target: ${if (shown) "1.0" else "0.0"}")
    }
}

@Composable
fun FadingOutWindowTip() {
    val look = LocalSwingLookAndFeel.current
    var windowVisible by remember { mutableStateOf(false) }
    var fading by remember { mutableStateOf(false) }
    var windowAlpha by remember { mutableFloatStateOf(1f) }
    var log by remember { mutableStateOf("") }
    LaunchedEffect(fading) {
        if (fading) {
            while (windowAlpha > 0f) {
                delay(55)
                windowAlpha = (windowAlpha - 0.1f).coerceAtLeast(0f)
            }
            windowVisible = false
            fading = false
            windowAlpha = 1f
            log += "JWindow.dispose()\n"
        }
    }
    ScrollableExample {
        DemoSection("Fading out window") {
            JButton("Open JWindow", {
                windowVisible = true
                windowAlpha = 1f
                log += "JWindow.setOpacity(1.0)\n"
            })
            JTextArea(log, {}, rows = 6, editable = false)
            HintText("Closing the small window animates its opacity to zero before it is dismissed.")
        }
    }
    JWindow(
        visible = windowVisible,
        onDismissRequest = { windowVisible = false },
        width = 300.dp,
    ) {
        Column(
            modifier = Modifier
                .alpha(windowAlpha)
                .background(look.colors.panelBackground)
                .padding(10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                JLabel("Fading window", Modifier.weight(1f))
                JButton("X", {
                    fading = true
                    log += "JWindow.setOpacity(0.9)\n"
                }, minWidth = 30.dp)
            }
            JLabel("This content fades with the window.", color = look.colors.disabledForeground)
        }
    }
}

@Composable
fun FastRemoveOfListItemsTip() {
    val strategies = listOf("Individual remove", "Model rebuild", "Batch array model")
    var strategy by remember { mutableIntStateOf(0) }
    var left by remember { mutableStateOf((0 until 120).map { "Item $it" }) }
    var right by remember { mutableStateOf(emptyList<String>()) }
    var leftSelected by remember { mutableStateOf<Set<Int>>(emptySet()) }
    var rightSelected by remember { mutableStateOf<Set<Int>>(emptySet()) }
    var notifications by remember { mutableIntStateOf(0) }
    fun move(toRight: Boolean) {
        if (toRight) {
            if (leftSelected.isEmpty()) return
            val chosen = leftSelected.sorted().map { left[it] }
            right = right + chosen
            left = left.filterIndexed { index, _ -> index !in leftSelected }
            notifications = if (strategy == 0) chosen.size else 1
            leftSelected = emptySet()
        } else {
            if (rightSelected.isEmpty()) return
            val chosen = rightSelected.sorted().map { right[it] }
            left = left + chosen
            right = right.filterIndexed { index, _ -> index !in rightSelected }
            notifications = if (strategy == 0) chosen.size else 1
            rightSelected = emptySet()
        }
    }
    ScrollableExample {
        DemoSection("Fast removal of list items") {
            DemoRow {
                JLabel("Strategy:")
                JComboBox(
                    items = strategies,
                    selectedIndex = strategy,
                    onSelectedIndexChange = { strategy = it },
                    modifier = Modifier.width(190.dp),
                )
                JLabel("notifications: $notifications")
            }
            DemoRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                JScrollPane(Modifier.weight(1f).height(190.dp), border = null) {
                    JList(
                        items = left,
                        selectedIndices = leftSelected,
                        onSelectionChange = { leftSelected = it },
                        selectionMode = SwingSelectionMode.MultipleInterval,
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    JButton(">", { move(true) }, minWidth = 34.dp)
                    JButton("<", { move(false) }, minWidth = 34.dp)
                }
                JScrollPane(Modifier.weight(1f).height(190.dp), border = null) {
                    JList(
                        items = right,
                        selectedIndices = rightSelected,
                        onSelectionChange = { rightSelected = it },
                        selectionMode = SwingSelectionMode.MultipleInterval,
                    )
                }
            }
            HintText("All strategies move the same items; only the model notification count differs.")
        }
        OutputBox("$notifications model notification(s), left ${left.size}, right ${right.size}")
    }
}

@Composable
fun FileAlreadyExistsDialogTip() {
    val fileSystem = remember { g08FileSystem() }
    var visible by remember { mutableStateOf(false) }
    var confirm by remember { mutableStateOf(false) }
    var pending by remember { mutableStateOf<JFileEntry?>(null) }
    var result by remember { mutableStateOf("No file saved.") }
    ScrollableExample {
        DemoSection("Confirm overwriting an existing file") {
            JButton("Save as report.txt…", { visible = true })
            HintText("Approving an existing save target opens a Yes/No confirmation before completing.")
        }
        OutputBox(result)
    }
    JFileChooser(
        visible = visible,
        fileSystem = fileSystem,
        onDismissRequest = { visible = false },
        onApprove = { entries ->
            val entry = entries.firstOrNull()
            when {
                entry == null -> result = "No file selected."
                entry.path == "Documents/report.txt" -> {
                    pending = entry
                    confirm = true
                }

                else -> result = entry.path
            }
        },
        title = "Save As",
        mode = JFileChooserMode.Save,
        initialDirectory = "Documents",
        initialFileName = "report.txt",
    )
    JOptionPane(
        visible = confirm,
        message = "Documents/report.txt already exists.\nDo you want to replace it?",
        onResult = { selection, _ ->
            confirm = false
            if (selection == JOptionPaneSelection.Yes) {
                result = pending?.path ?: "Documents/report.txt"
            } else {
                result = "Save cancelled: file was not replaced."
            }
        },
        title = "Save As",
        messageType = JOptionPaneMessageType.Warning,
        optionType = JOptionPaneOptionType.YesNo,
    )
}

@Composable
fun FileAndTextTransferHandlerTip() {
    val fileSystem = remember { g08FileSystem() }
    var docs by remember { mutableStateOf(listOf<Pair<String, String>>("untitled" to "")) }
    var selected by remember { mutableIntStateOf(0) }
    var visible by remember { mutableStateOf(false) }
    var pasteText by remember { mutableStateOf("setDragEnabled(true)") }
    ScrollableExample {
        DemoSection("File and text transfer") {
            DemoRow {
                JTextField(pasteText, { pasteText = it }, Modifier.weight(1f), placeholder = "Text to import")
                JButton("Open…", { visible = true })
                JButton("Paste as tab", {
                    docs = docs + ("pasted" to pasteText)
                    selected = docs.lastIndex
                })
            }
            JTabbedPane(
                tabs = docs.mapIndexed { index, doc ->
                    JTab(
                        title = doc.first,
                        content = {
                            JTextArea(
                                value = doc.second,
                                onValueChange = { text ->
                                    docs = docs.toMutableList().also { it[index] = Pair(doc.first, text) }
                                },
                                rows = 6,
                            )
                        },
                    )
                },
                selectedIndex = selected.coerceIn(0, docs.lastIndex),
                onSelectedIndexChange = { selected = it },
                modifier = Modifier.fillMaxWidth().height(190.dp),
                closable = docs.size > 1,
                onTabClose = { index ->
                    docs = docs.filterIndexed { i, _ -> i != index }
                    selected = if (index < selected) selected - 1 else selected.coerceAtMost(docs.lastIndex)
                },
            )
            HintText("Opening a file adds a text tab; typed text can also be imported as a new document.")
        }
        OutputBox("${docs.size} document tab(s)")
    }
    JFileChooser(
        visible = visible,
        fileSystem = fileSystem,
        onDismissRequest = { visible = false },
        onApprove = { entries ->
            entries.firstOrNull()?.let { entry ->
                docs = docs + (entry.name to "// Loaded from ${entry.path}\n")
                selected = docs.lastIndex
            }
        },
        title = "Open File",
        mode = JFileChooserMode.Open,
        initialDirectory = "Documents",
    )
}

@Composable
fun FileChooserBottomAccessoryTip() {
    val fileSystem = remember { g08FileSystem() }
    var visible by remember { mutableStateOf(false) }
    var encoding by remember { mutableIntStateOf(0) }
    val encodings = listOf("UTF-8", "UTF-16", "Shift_JIS", "EUC-JP")
    var result by remember { mutableStateOf("No file saved.") }
    ScrollableExample {
        DemoSection("Bottom accessory in the file chooser") {
            DemoRow {
                JLabel("Encoding:")
                JComboBox(
                    items = encodings,
                    selectedIndex = encoding,
                    onSelectedIndexChange = { encoding = it },
                    modifier = Modifier.width(150.dp),
                )
                JButton("Save…", { visible = true })
            }
            HintText("The encoding selector stands in for the chooser's bottom accessory panel.")
        }
        OutputBox(result)
    }
    JFileChooser(
        visible = visible,
        fileSystem = fileSystem,
        onDismissRequest = { visible = false },
        onApprove = { entries ->
            val path = entries.firstOrNull()?.path ?: "No file selected"
            result = "$path\nEncoding: ${encodings[encoding]}"
        },
        title = "Save with Encoding",
        mode = JFileChooserMode.Save,
        initialDirectory = "Documents",
        initialFileName = "export.txt",
    )
}

@Composable
fun FileChooserCancelEditTip() {
    val fileSystem = remember { g08FileSystem() }
    var visible by remember { mutableStateOf(false) }
    var removeEditor by remember { mutableStateOf(false) }
    var log by remember { mutableStateOf("Open the chooser to inspect the editor state.") }
    ScrollableExample {
        DemoSection("Cancel an in-progress filename edit") {
            JCheckBox("removeEditor before opening", removeEditor, { removeEditor = it })
            JButton("Open…", {
                log = "isEditing: ${!removeEditor}"
                visible = true
            })
            JTextArea(log, {}, rows = 4, editable = false)
            HintText("When the editor is removed the chooser opens without a pending filename edit.")
        }
    }
    JFileChooser(
        visible = visible,
        fileSystem = fileSystem,
        onDismissRequest = { visible = false },
        onApprove = { entries ->
            val path = entries.firstOrNull()?.path ?: "No file selected"
            log = "isEditing: ${!removeEditor}\n$path"
        },
        title = "Open File",
        mode = JFileChooserMode.Open,
        initialDirectory = "Documents",
        initialFileName = if (removeEditor) "" else "notes.txt",
    )
}

@Composable
fun FileChooserFileAndFilterAlignmentTip() {
    val fileSystem = remember { g08FileSystem() }
    var visible by remember { mutableStateOf(false) }
    var fileName by remember { mutableStateOf("notes.txt") }
    var alignRight by remember { mutableStateOf(false) }
    var result by remember { mutableStateOf("No file selected.") }
    ScrollableExample {
        DemoSection("File name and filter alignment") {
            JCheckBox("Alignment: right", alignRight, { alignRight = it })
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = if (alignRight) Arrangement.End else Arrangement.Start,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                JLabel("File name:", Modifier.padding(end = 6.dp))
                JTextField(fileName, { fileName = it }, Modifier.width(200.dp))
            }
            JButton("Open…", { visible = true })
            HintText("The file name row flips between left and right alignment.")
        }
        OutputBox(result)
    }
    JFileChooser(
        visible = visible,
        fileSystem = fileSystem,
        onDismissRequest = { visible = false },
        onApprove = { entries ->
            val entry = entries.firstOrNull()
            if (entry != null) {
                fileName = entry.name
                result = entry.path
            }
        },
        title = "Open File",
        mode = JFileChooserMode.Open,
        initialDirectory = "Documents",
    )
}

@Composable
fun FileChooserIconImageTip() {
    val fileSystem = remember { g08FileSystem() }
    val sizes = remember { listOf(16, 18, 20, 24, 32, 40, 64) }
    val colors = remember {
        listOf(
            Color(0xFFFF0000),
            Color(0xFF008000),
            Color(0xFFFFD700),
            Color(0xFFEE82EE),
            Color(0xFFFFA500),
            Color(0xFF00FFFF),
            Color(0xFFFF00FF),
        )
    }
    var chosen by remember { mutableIntStateOf(4) }
    var visible by remember { mutableStateOf(false) }
    var result by remember { mutableStateOf("No file selected.") }
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("Dialog icon image") {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                sizes.forEachIndexed { index, size ->
                    Box(
                        modifier = Modifier
                            .size((size / 2 + 8).dp)
                            .background(colors[index], CircleShape)
                            .border(
                                width = if (index == chosen) 2.dp else 1.dp,
                                color = if (index == chosen) look.colors.accent else look.colors.border,
                                shape = CircleShape,
                            )
                            .clickable { chosen = index },
                        contentAlignment = Alignment.Center,
                    ) {
                        JLabel("$size", fontSize = 8.sp)
                    }
                }
            }
            JButton("Open…", { visible = true })
            HintText("Generated circle icons of several sizes stand in for the dialog icon images.")
        }
        OutputBox("$result (icon ${sizes[chosen]}px)")
    }
    JFileChooser(
        visible = visible,
        fileSystem = fileSystem,
        onDismissRequest = { visible = false },
        onApprove = { entries ->
            result = entries.firstOrNull()?.path ?: "No file selected."
        },
        title = "Open File",
        mode = JFileChooserMode.Open,
        initialDirectory = "Documents",
    )
}

@Composable
fun FileChooserInitialFocusTip() {
    val fileSystem = remember { g08FileSystem() }
    var visible by remember { mutableStateOf(false) }
    var prefill by remember { mutableStateOf(true) }
    var result by remember { mutableStateOf("No file selected.") }
    ScrollableExample {
        DemoSection("Initial focus and selected file") {
            DemoRow {
                JRadioButton("default", !prefill, { if (it) prefill = false })
                JRadioButton("set initial file name", prefill, { if (it) prefill = true })
            }
            JButton("Open…", { visible = true })
            HintText("The selected radio prefills notes.txt so the chooser opens with an active name.")
        }
        OutputBox(if (prefill) "initialFileName = notes.txt" else "initialFileName = (empty)")
        OutputBox(result)
    }
    JFileChooser(
        visible = visible,
        fileSystem = fileSystem,
        onDismissRequest = { visible = false },
        onApprove = { entries ->
            result = entries.firstOrNull()?.path ?: "No file selected."
        },
        title = "Open File",
        mode = JFileChooserMode.Open,
        initialDirectory = "Documents",
        initialFileName = if (prefill) "notes.txt" else "",
    )
}

@Composable
fun FileChooserLayoutOrientationTip() {
    val fileSystem = remember { g08FileSystem() }
    val names = remember { listOf("README.md", "Main.kt", "notes.txt", "report.txt", "logo.png", "icon.png") }
    var visible by remember { mutableStateOf(false) }
    var vertical by remember { mutableStateOf(false) }
    var result by remember { mutableStateOf("No file selected.") }
    ScrollableExample {
        DemoSection("List layout orientation") {
            JCheckBox("LayoutOrientation: VERTICAL", vertical, { vertical = it })
            if (vertical) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    names.chunked(2).forEach { pair ->
                        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            pair.forEach { JLabel(it, Modifier.width(120.dp)) }
                        }
                    }
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    names.forEach { JLabel(it) }
                }
            }
            JButton("Open…", { visible = true })
            HintText("The preview changes from a single column to a vertical grid.")
        }
        OutputBox(result)
    }
    JFileChooser(
        visible = visible,
        fileSystem = fileSystem,
        onDismissRequest = { visible = false },
        onApprove = { entries ->
            result = entries.firstOrNull()?.path ?: "No file selected."
        },
        title = "Open File",
        mode = JFileChooserMode.Open,
        initialDirectory = "Documents",
    )
}

@Composable
fun FileChooserListViewWindowsStyleTip() {
    val fileSystem = remember { g08FileSystem() }
    var visible by remember { mutableStateOf(false) }
    var windowsStyle by remember { mutableStateOf(true) }
    var selected by remember { mutableStateOf<Set<Int>>(emptySet()) }
    var result by remember { mutableStateOf("No file selected.") }
    val names = remember { listOf("README.md", "Main.kt", "notes.txt", "report.txt", "logo.png", "icon.png") }
    ScrollableExample {
        DemoSection("listViewWindowsStyle") {
            DemoRow {
                JCheckBox("listViewWindowsStyle", windowsStyle, { windowsStyle = it })
                JButton("Show chooser", { visible = true })
            }
            JScrollPane(Modifier.fillMaxWidth().height(150.dp), border = null) {
                JList(
                    items = names,
                    selectedIndices = selected,
                    onSelectionChange = { selected = it },
                    alternatingRows = windowsStyle,
                )
            }
            HintText("The Windows-style flag toggles alternating row painting in the preview list.")
        }
        OutputBox(result)
    }
    JFileChooser(
        visible = visible,
        fileSystem = fileSystem,
        onDismissRequest = { visible = false },
        onApprove = { entries ->
            result = entries.firstOrNull()?.path ?: "No file selected."
        },
        title = "Open File",
        mode = JFileChooserMode.Open,
        initialDirectory = "Documents",
    )
}

@Composable
fun FileChooserNewFolderTip() {
    val fileSystem = remember { g08FileSystem() }
    var visible by remember { mutableStateOf(false) }
    var newFolder by remember { mutableStateOf("New Folder") }
    var subsequent by remember { mutableStateOf("New Folder ({0})") }
    var result by remember { mutableStateOf("No file selected.") }
    ScrollableExample {
        DemoSection("New folder labels") {
            JLabel("FileChooser.win32.newFolder")
            JTextField(newFolder, { newFolder = it }, Modifier.fillMaxWidth())
            JLabel("FileChooser.win32.newFolder.subsequent")
            JTextField(subsequent, { subsequent = it }, Modifier.fillMaxWidth())
            DemoRow {
                JButton("Reset", {
                    newFolder = "New Folder"
                    subsequent = "New Folder ({0})"
                })
                JButton("Show chooser", { visible = true })
            }
            HintText("Folder names come from localised UI defaults; {0} is replaced by a sequence number.")
        }
        OutputBox("$newFolder  |  ${subsequent.replace("{0}", "1")}")
        OutputBox(result)
    }
    JFileChooser(
        visible = visible,
        fileSystem = fileSystem,
        onDismissRequest = { visible = false },
        onApprove = { entries ->
            result = entries.firstOrNull()?.path ?: "No file selected."
        },
        title = "Open File",
        mode = JFileChooserMode.Open,
        initialDirectory = "Documents",
    )
}

@Composable
fun FileChooserShortcutPanelFoldersTip() {
    val fileSystem = remember { g08FileSystem() }
    var startDirectory by remember { mutableStateOf("Documents") }
    var visible by remember { mutableStateOf(false) }
    var result by remember { mutableStateOf("No folder selected.") }
    ScrollableExample {
        DemoSection("Shortcut panel folders") {
            DemoRow {
                JButton("Home", { startDirectory = "Documents"; visible = true })
                JButton("Projects", { startDirectory = "Documents/Projects"; visible = true })
                JButton("Images", { startDirectory = "Documents/Images"; visible = true })
            }
            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                JLabel("Documents", Modifier.padding(start = 4.dp))
                JLabel("Documents/Projects", Modifier.padding(start = 4.dp))
                JLabel("Documents/Images", Modifier.padding(start = 4.dp))
            }
            HintText("Each shortcut starts the directory chooser in the corresponding folder.")
        }
        OutputBox(result)
    }
    JFileChooser(
        visible = visible,
        fileSystem = fileSystem,
        onDismissRequest = { visible = false },
        onApprove = { entries ->
            result = entries.firstOrNull()?.path ?: "No folder selected."
        },
        title = "Select Folder",
        mode = JFileChooserMode.SelectDirectory,
        initialDirectory = startDirectory,
    )
}

@Composable
fun FileChooserSortKeysTip() {
    val fileSystem = remember { g08FileSystem() }
    var visible by remember { mutableStateOf(false) }
    var column by remember { mutableIntStateOf(0) }
    var ascending by remember { mutableStateOf(true) }
    var result by remember { mutableStateOf("No file selected.") }
    val entries = remember {
        listOf(
            Triple("README.md", 2840, "Markdown"),
            Triple("Main.kt", 4096, "Kotlin"),
            Triple("notes.txt", 512, "Text"),
            Triple("report.txt", 2048, "Text"),
            Triple("logo.png", 24780, "Image"),
            Triple("icon.png", 1024, "Image"),
        )
    }
    val baseSorted = when (column) {
        0 -> entries.sortedBy { it.first }
        1 -> entries.sortedBy { it.second }
        else -> entries.sortedBy { it.third }
    }
    val sorted = if (ascending) baseSorted else baseSorted.reversed()
    ScrollableExample {
        DemoSection("File chooser sort keys") {
            DemoRow {
                JLabel("SortKey column:")
                JSpinner(column, { column = it }, min = 0, max = 2)
                JComboBox(
                    items = listOf("Ascending", "Descending"),
                    selectedIndex = if (ascending) 0 else 1,
                    onSelectedIndexChange = { ascending = it == 0 },
                    modifier = Modifier.width(140.dp),
                )
                JButton("Open…", { visible = true })
            }
            JScrollPane(Modifier.fillMaxWidth().height(170.dp), border = null) {
                JTable(
                    columns = listOf(
                        JTableColumn("Name", width = 180.dp),
                        JTableColumn("Size", width = 100.dp, horizontalAlignment = Alignment.End),
                        JTableColumn("Type", width = 120.dp),
                    ),
                    rows = sorted.map { listOf(it.first, it.second.toString(), it.third) },
                    selectedRow = null,
                    onSelectedRowChange = {},
                )
            }
            HintText("The preview table applies the chosen sort column and order.")
        }
        OutputBox(result)
    }
    JFileChooser(
        visible = visible,
        fileSystem = fileSystem,
        onDismissRequest = { visible = false },
        onApprove = { selectedEntries ->
            result = selectedEntries.firstOrNull()?.path ?: "No file selected."
        },
        title = "Open File",
        mode = JFileChooserMode.Open,
        initialDirectory = "Documents",
    )
}

@Composable
fun FileChooserToolTipsTip() {
    val fileSystem = remember { g08FileSystem() }
    var visible by remember { mutableStateOf(false) }
    var selectedList by remember { mutableStateOf<Set<Int>>(emptySet()) }
    var selectedRow by remember { mutableStateOf<Int?>(null) }
    var result by remember { mutableStateOf("No file selected.") }
    val longNames = remember {
        listOf(
            "a-very-long-document-name-that-is-clipped.txt",
            "another-long-project-file-name.kt",
            "screenshot-of-the-main-window.png",
            "notes.txt",
        )
    }
    ScrollableExample {
        DemoSection("Tooltips for clipped file names") {
            JScrollPane(Modifier.fillMaxWidth().height(110.dp), border = null) {
                JList(
                    items = longNames,
                    selectedIndices = selectedList,
                    onSelectionChange = { selectedList = it },
                    toolTipText = "Full file name",
                )
            }
            JScrollPane(Modifier.fillMaxWidth().height(130.dp), border = null) {
                JTable(
                    columns = listOf(JTableColumn("File name", width = 320.dp)),
                    rows = longNames.map { listOf(it) },
                    selectedRow = selectedRow,
                    onSelectedRowChange = { selectedRow = it },
                    toolTipText = "Clipped cell text",
                )
            }
            JButton("Open…", { visible = true })
            HintText("Both the list and table surface a tooltip when their cells are clipped.")
        }
        OutputBox(result)
    }
    JFileChooser(
        visible = visible,
        fileSystem = fileSystem,
        onDismissRequest = { visible = false },
        onApprove = { entries ->
            result = entries.firstOrNull()?.path ?: "No file selected."
        },
        title = "Open File",
        mode = JFileChooserMode.Open,
        initialDirectory = "Documents",
    )
}
