package cn.enaium.swing.tips.gallery

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.selection.selectable
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.layout
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cn.enaium.swing.SwingOrientation
import cn.enaium.swing.components.JButton
import cn.enaium.swing.components.JComboBox
import cn.enaium.swing.components.JFrame
import cn.enaium.swing.components.JLabel
import cn.enaium.swing.components.JMenuBar
import cn.enaium.swing.components.JMenuItemModel
import cn.enaium.swing.components.JMenuModel
import cn.enaium.swing.components.JOptionPane
import cn.enaium.swing.components.JOptionPaneMessageType
import cn.enaium.swing.components.JOptionPaneOptionType
import cn.enaium.swing.components.JScrollBar
import cn.enaium.swing.components.JSeparator
import cn.enaium.swing.components.JTextField
import cn.enaium.swing.components.JToolBar
import cn.enaium.swing.components.JToolBarSeparator
import cn.enaium.swing.theme.LocalSwingLookAndFeel
import cn.enaium.swing.theme.MetalLookAndFeel
import cn.enaium.swing.theme.SwingLookAndFeel
import cn.enaium.swing.tips.GalleryThemes
import kotlinx.coroutines.launch

private val tipsInNavigatorOrder = tipEntries.sortedBy { it.category.ordinal }
private val navigatorRowHeight = 25.dp

@Composable
fun TipsGalleryApp(
    onClose: (() -> Unit)? = null,
    lookAndFeel: SwingLookAndFeel = MetalLookAndFeel,
    themes: List<SwingLookAndFeel> = GalleryThemes,
    onLookAndFeelChange: (SwingLookAndFeel) -> Unit = {},
) {
    val colors = LocalSwingLookAndFeel.current.colors
    var chosen by remember { mutableStateOf(tipsInNavigatorOrder.first()) }
    var query by remember { mutableStateOf("") }
    var browsing by remember { mutableStateOf(false) }
    var about by remember { mutableStateOf(false) }
    val filter = query.trim()
    val matches = remember(filter) {
        if (filter.isEmpty()) tipsInNavigatorOrder else tipsInNavigatorOrder.filter {
            it.title.contains(filter, ignoreCase = true) || it.description.contains(filter, ignoreCase = true)
        }
    }
    val selectedIndex = remember(matches, chosen) { if (matches.isEmpty()) -1 else matches.indexOf(chosen).coerceAtLeast(0) }
    val selected = matches.getOrNull(selectedIndex)
    var status by remember(selected) { mutableStateOf(selected?.let { "${it.title} loaded." }.orEmpty()) }
    val themeIndex = themes.indexOfFirst { it.id == lookAndFeel.id }.coerceAtLeast(0)

    fun select(entry: TipEntry) {
        chosen = entry
        browsing = false
        status = "${entry.title} loaded."
    }

    val hasPrevious = selectedIndex > 0
    val hasNext = selectedIndex in 0 until matches.lastIndex
    val menuItems = listOf(
        JMenuModel("File", buildList {
            add(JMenuItemModel.Action("Next Tip", { select(matches[selectedIndex + 1]) }, hasNext))
            add(JMenuItemModel.Action("Previous Tip", { select(matches[selectedIndex - 1]) }, hasPrevious))
            if (onClose != null) {
                add(JMenuItemModel.Separator)
                add(JMenuItemModel.Action("Close", onClose))
            }
        }),
        JMenuModel("View", listOf(
            JMenuItemModel.Action("First Tip", { select(matches.first()) }, hasPrevious),
            JMenuItemModel.Action("Last Tip", { select(matches.last()) }, hasNext),
        )),
        JMenuModel("Help", listOf(
            JMenuItemModel.Action("About Swing KMP Tips", { about = true }),
        )),
    )
    val statusSink = remember(selected) { GalleryStatus { status = it } }

    JFrame(
        modifier = Modifier.fillMaxSize(),
        title = "Swing KMP Tips",
        menuBar = { JMenuBar(menuItems) },
        decorated = false,
    ) {
        BoxWithConstraints(Modifier.fillMaxSize().background(colors.background)) {
            val compact = maxWidth < 640.dp
            val showNavigator = !compact || browsing || selected == null
            Column(Modifier.fillMaxSize()) {
                JToolBar {
                    if (compact) {
                        JButton(if (showNavigator) "Back to tip" else "Examples", { browsing = !showNavigator }, enabled = selected != null)
                    }
                    JButton("◀", { select(matches[selectedIndex - 1]) }, minWidth = 32.dp, enabled = hasPrevious, toolTipText = "Previous tip")
                    JButton("▶", { select(matches[selectedIndex + 1]) }, minWidth = 32.dp, enabled = hasNext, toolTipText = "Next tip")
                    if (!compact) {
                        JButton("⌂", { select(matches.first()) }, minWidth = 32.dp, enabled = hasPrevious, toolTipText = "First tip")
                        JToolBarSeparator()
                        JLabel("Swing KMP Tips", fontWeight = FontWeight.Bold)
                        Spacer(Modifier.width(12.dp))
                        JLabel("Theme:", fontSize = 11.sp)
                    }
                    JComboBox(
                        items = remember(themes) { themes.map { it.name } },
                        selectedIndex = themeIndex,
                        onSelectedIndexChange = { index ->
                            themes.getOrNull(index)?.let { theme ->
                                onLookAndFeelChange(theme)
                                status = "${theme.name} theme applied."
                            }
                        },
                        modifier = if (compact) Modifier.weight(1f) else Modifier.width(200.dp),
                        maxVisibleRows = 12,
                        toolTipText = "Switch between native Swing and FlatLaf themes",
                    )
                    if (!compact) Spacer(Modifier.weight(1f))
                    JLabel("${selectedIndex + 1} / ${matches.size}", fontSize = 11.sp)
                }
                Row(Modifier.weight(1f).fillMaxWidth()) {
                    if (showNavigator) {
                        Navigator(
                            entries = matches,
                            selectedIndex = selectedIndex,
                            query = query,
                            onQueryChange = { query = it },
                            onSelect = ::select,
                            modifier = if (compact) Modifier.fillMaxSize() else Modifier.width(286.dp).fillMaxHeight(),
                        )
                    }
                    if (!compact) JSeparator(Modifier.fillMaxHeight(), orientation = SwingOrientation.Vertical)
                    if (selected != null) {
                        // Keep this tip's edits while the compact navigator covers it.
                        val pane = if (compact && showNavigator) Modifier.clearAndSetSemantics {}.layout { _, bounds ->
                            layout(bounds.minWidth, bounds.minHeight) {}
                        } else Modifier
                        Column(Modifier.weight(1f).then(pane).fillMaxHeight().background(colors.panelBackground)) {
                            Column(Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 10.dp)) {
                                JLabel(selected.title, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                                JLabel(selected.description, fontSize = 12.sp, color = colors.disabledForeground, maxLines = 2)
                                JLabel(selected.sourcePath, fontSize = 10.sp, color = colors.disabledForeground)
                            }
                            JSeparator()
                            CompositionLocalProvider(LocalGalleryStatus provides statusSink) {
                                key(selected.id) {
                                    Box(Modifier.fillMaxWidth().weight(1f)) { selected.content() }
                                }
                            }
                        }
                    }
                }
                JSeparator()
                Row(Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                    JLabel(status, modifier = Modifier.weight(1f), fontSize = 11.sp, color = colors.disabledForeground, maxLines = 1)
                    if (!compact) JLabel("${tipEntries.size} ported tips", fontSize = 11.sp, color = colors.disabledForeground)
                }
            }
        }
    }

    JOptionPane(
        visible = about,
        title = "About Swing KMP Tips",
        message = "Swing KMP Tips\n\n${tipEntries.size} examples adapted from aterai/java-swing-tips.",
        messageType = JOptionPaneMessageType.Information,
        optionType = JOptionPaneOptionType.Ok,
        onResult = { _, _ -> about = false },
    )
}

@Composable
private fun Navigator(
    entries: List<TipEntry>,
    selectedIndex: Int,
    query: String,
    onQueryChange: (String) -> Unit,
    onSelect: (TipEntry) -> Unit,
    modifier: Modifier,
) {
    val look = LocalSwingLookAndFeel.current
    val colors = look.colors
    val categories = remember(entries) { entries.groupBy { it.category } }
    val state = rememberLazyListState()
    val selection = entries.getOrNull(selectedIndex)
    LaunchedEffect(entries, selection) {
        if (selectedIndex == 0) {
            state.scrollToItem(0)
        } else if (selection != null) {
            val row = selectedIndex + categories.keys.indexOf(selection.category) + 1
            val layout = state.layoutInfo
            if (layout.visibleItemsInfo.none { it.index == row && it.offset >= 0 && it.offset + it.size <= layout.viewportEndOffset }) {
                state.scrollToItem(row)
            }
        }
    }
    Column(modifier) {
        Column(Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            JLabel("Examples", fontSize = 17.sp, fontWeight = FontWeight.Bold)
            JTextField(
                value = query,
                onValueChange = onQueryChange,
                modifier = Modifier.fillMaxWidth(),
                placeholder = "Filter tips",
                showClearButton = true,
            )
        }
        JSeparator()
        if (entries.isEmpty()) {
            JLabel("No matching tips", Modifier.padding(10.dp), color = colors.disabledForeground)
        } else {
            Row(Modifier.fillMaxWidth().weight(1f).background(colors.fieldBackground)) {
                LazyColumn(
                    modifier = Modifier.weight(1f).fillMaxHeight().semantics { contentDescription = "Tip navigator" },
                    state = state,
                    contentPadding = PaddingValues(horizontal = 6.dp),
                ) {
                    categories.forEach { (category, tips) ->
                        item(key = "category/${category.name}", contentType = "heading") {
                            Box(Modifier.height(navigatorRowHeight).padding(start = 4.dp), contentAlignment = Alignment.CenterStart) {
                                JLabel(category.heading, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = colors.disabledForeground)
                            }
                        }
                        items(tips, key = { it.id }, contentType = { "tip" }) { entry ->
                            val active = entry == selection
                            Box(
                                modifier = Modifier.fillMaxWidth().height(navigatorRowHeight)
                                    .background(if (active) colors.menuSelectionBackground else colors.tabBackground)
                                    .selectable(selected = active, onClick = { onSelect(entry) })
                                    .padding(horizontal = 7.dp),
                                contentAlignment = Alignment.CenterStart,
                            ) {
                                JLabel(entry.title, fontSize = 12.sp, color = if (active) colors.menuSelectionForeground else colors.foreground, maxLines = 1)
                            }
                        }
                    }
                }
                NavigatorScrollBar(state, entries.size + categories.size)
            }
        }
    }
}

@Composable
private fun NavigatorScrollBar(state: LazyListState, rows: Int) {
    val rowHeight = with(LocalDensity.current) { navigatorRowHeight.roundToPx().coerceAtLeast(1) }
    val extent = state.layoutInfo.viewportSize.height
    val max = rows * rowHeight - extent
    if (extent <= 0 || max <= 0) return
    val scope = rememberCoroutineScope()
    JScrollBar(
        value = state.firstVisibleItemIndex * rowHeight + state.firstVisibleItemScrollOffset,
        onValueChange = { offset -> scope.launch { state.scrollToItem(offset / rowHeight, offset % rowHeight) } },
        max = max,
        extent = extent,
        unitIncrement = rowHeight,
        blockIncrement = extent,
    )
}
