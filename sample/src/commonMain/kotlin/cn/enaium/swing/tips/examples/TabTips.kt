package cn.enaium.swing.tips.examples

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cn.enaium.swing.components.JButton
import cn.enaium.swing.components.JComboBox
import cn.enaium.swing.components.JLabel
import cn.enaium.swing.components.JTab
import cn.enaium.swing.components.JTabbedPane
import cn.enaium.swing.components.SwingTabLayoutPolicy
import cn.enaium.swing.components.SwingTabPlacement
import cn.enaium.swing.theme.LocalSwingLookAndFeel
import cn.enaium.swing.tips.gallery.DemoRow
import cn.enaium.swing.tips.gallery.DemoSection
import cn.enaium.swing.tips.gallery.HintText
import cn.enaium.swing.tips.gallery.OutputBox
import cn.enaium.swing.tips.gallery.ScrollableExample

@Composable
private fun TipTabRow(
    titles: List<String>,
    selected: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
    centered: Boolean = false,
    tabWidth: Dp? = null,
    stripBackground: Color? = null,
    overlapBorder: Boolean = false,
    content: String = titles.getOrElse(selected) { "" } + " content",
) {
    val look = LocalSwingLookAndFeel.current
    val colors = look.colors
    Column(modifier) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(if (overlapBorder) 36.dp else 32.dp)
                .background(stripBackground ?: colors.tabBackground),
            horizontalArrangement = if (centered) Arrangement.Center else Arrangement.Start,
            verticalAlignment = Alignment.Bottom,
        ) {
            titles.forEachIndexed { index, title ->
                val isSelected = index == selected
                val base = Modifier
                    .then(if (tabWidth != null) Modifier.width(tabWidth) else Modifier)
                    .height(if (overlapBorder && isSelected) 34.dp else 30.dp)
                    .offset(y = if (overlapBorder && isSelected) (-2).dp else 0.dp)
                    .clip(RoundedCornerShape(topStart = 4.dp, topEnd = 4.dp))
                    .background(if (isSelected) colors.tabSelectedBackground else Color.Transparent)
                    .clickable { onSelect(index) }
                    .padding(horizontal = 8.dp)
                Box(base, contentAlignment = Alignment.Center) {
                    JLabel(
                        text = title,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        color = if (isSelected) colors.tabSelectedForeground else colors.foreground,
                    )
                }
            }
        }
        Box(
            Modifier
                .fillMaxWidth()
                .height(90.dp)
                .background(colors.panelBackground),
            contentAlignment = Alignment.Center,
        ) {
            JLabel(content, color = colors.disabledForeground, fontSize = 12.sp)
        }
    }
}

@Composable
fun TabbedPaneTip() {
    var selected by remember { mutableIntStateOf(0) }
    var placement by remember { mutableIntStateOf(0) }
    ScrollableExample {
        DemoSection("JTabbedPane") {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                JLabel("Placement:")
                JComboBox(
                    items = listOf("top", "bottom", "left", "right"),
                    selectedIndex = placement,
                    onSelectedIndexChange = { placement = it },
                    modifier = Modifier.width(130.dp),
                )
            }
            JTabbedPane(
                tabs = listOf(
                    JTab("Tab 1", content = { JLabel("tab content 1", Modifier.padding(16.dp)) }),
                    JTab("Second Tab", content = { JLabel("tab content 2", Modifier.padding(16.dp)) }),
                    JTab("3rd Tab", content = { JLabel("tab content 3", Modifier.padding(16.dp)) }),
                ),
                selectedIndex = selected,
                onSelectedIndexChange = { selected = it },
                modifier = Modifier.fillMaxWidth().height(180.dp),
                tabPlacement = when (placement) {
                    1 -> SwingTabPlacement.Bottom
                    2 -> SwingTabPlacement.Left
                    3 -> SwingTabPlacement.Right
                    else -> SwingTabPlacement.Top
                },
                tabLayoutPolicy = SwingTabLayoutPolicy.Wrap,
            )
            HintText("The core JTabbedPane supports top, bottom, left and right placements.")
        }
        OutputBox("Selected tab: ${selected + 1}")
    }
}

@Composable
fun TabWithCloseButtonTip() {
    var tabs by remember { mutableStateOf(listOf("Tab 1", "Second Tab", "3rd Tab")) }
    var selected by remember { mutableIntStateOf(0) }
    var nextNumber by remember { mutableIntStateOf(4) }
    ScrollableExample {
        DemoSection("Tabs with close buttons") {
            JTabbedPane(
                tabs = tabs.map { title -> JTab(title, content = { JLabel("$title content", Modifier.padding(16.dp)) }) },
                selectedIndex = selected,
                onSelectedIndexChange = { selected = it },
                modifier = Modifier.fillMaxWidth().height(180.dp),
                closable = tabs.isNotEmpty(),
                onTabClose = { index ->
                    tabs = tabs.filterIndexed { i, _ -> i != index }
                    selected = if (index < selected) selected - 1 else selected.coerceAtMost(tabs.lastIndex)
                },
            )
            DemoRow {
                JButton("Add tab", {
                    tabs = tabs + "Tab ${nextNumber++}"
                    if (selected < 0) selected = 0
                })
                JLabel("${tabs.size} tabs")
            }
            HintText("The close glyph is part of the tab strip and removes the corresponding tab.")
        }
    }
}

@Composable
fun ClippedTabLabelTip() {
    var selected by remember { mutableIntStateOf(0) }
    ScrollableExample {
        DemoSection("Clipped tab labels") {
            TipTabRow(
                titles = listOf("Short", "A very long tab title that should be clipped", "Another long label"),
                selected = selected,
                onSelect = { selected = it },
                modifier = Modifier.width(430.dp),
                tabWidth = 120.dp,
            )
            HintText("Fixed tab widths and ellipsis keep long titles from changing the strip layout.")
        }
    }
}

@Composable
fun VisibilityOfTabTip() {
    var tabs by remember { mutableStateOf(listOf("Tab 1", "Second Tab", "3rd Tab")) }
    var selected by remember { mutableIntStateOf(0) }
    ScrollableExample {
        DemoSection("Change tab visibility") {
            JTabbedPane(
                tabs = tabs.map { JTab(it, content = { JLabel("$it content", Modifier.padding(16.dp)) }) },
                selectedIndex = selected.coerceIn(0, tabs.lastIndex.coerceAtLeast(0)),
                onSelectedIndexChange = { selected = it },
                modifier = Modifier.fillMaxWidth().height(160.dp),
            )
            DemoRow {
                JButton("Remove last", {
                    if (tabs.size > 1) {
                        tabs = tabs.dropLast(1)
                        selected = selected.coerceAtMost(tabs.lastIndex)
                    }
                })
                JButton("Add tab", { tabs = tabs + "Tab ${tabs.size + 1}" })
                JButton("Reset", { tabs = listOf("Tab 1", "Second Tab", "3rd Tab"); selected = 0 })
            }
            HintText("Removing and restoring tabs updates the tab count and selected index.")
        }
    }
}

@Composable
fun CenterAlignTabsTip() {
    var selected by remember { mutableIntStateOf(0) }
    ScrollableExample {
        DemoSection("Center-aligned tabs") {
            TipTabRow(
                titles = listOf("Search", "Recents", "Favorites"),
                selected = selected,
                onSelect = { selected = it },
                centered = true,
                tabWidth = 110.dp,
            )
            HintText("A centered row places the tab area in the middle of the available width.")
        }
    }
}

@Composable
fun TabbedPaneTabsOverlapBorderTip() {
    var selected by remember { mutableIntStateOf(0) }
    ScrollableExample {
        DemoSection("Selected tab overlaps border") {
            TipTabRow(
                titles = listOf("Tab 1", "Second Tab", "3rd Tab"),
                selected = selected,
                onSelect = { selected = it },
                overlapBorder = true,
            )
            HintText("The selected tab is raised slightly and overlaps the content border.")
        }
    }
}

@Composable
fun TabAreaBackgroundTip() {
    var selected by remember { mutableIntStateOf(0) }
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("Tab area background") {
            TipTabRow(
                titles = listOf("Tab 1", "Second Tab", "3rd Tab"),
                selected = selected,
                onSelect = { selected = it },
                stripBackground = look.colors.tabHoverBackground,
            )
            HintText("The tab strip background is independent from the selected tab background.")
        }
    }
}
