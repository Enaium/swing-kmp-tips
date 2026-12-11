package cn.enaium.swing.tips.examples

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cn.enaium.swing.components.JButton
import cn.enaium.swing.components.JCheckBox
import cn.enaium.swing.components.JLabel
import cn.enaium.swing.components.JMenuItemModel
import cn.enaium.swing.components.JPopupMenu
import cn.enaium.swing.components.JSpinner
import cn.enaium.swing.theme.LocalSwingLookAndFeel
import cn.enaium.swing.tips.gallery.DemoRow
import cn.enaium.swing.tips.gallery.DemoSection
import cn.enaium.swing.tips.gallery.HintText
import cn.enaium.swing.tips.gallery.OutputBox
import cn.enaium.swing.tips.gallery.ScrollableExample
import kotlinx.coroutines.delay

@Composable
fun MenuItemToolTipTextTip() {
    val look = LocalSwingLookAndFeel.current
    var selected by remember { mutableStateOf("(none)") }
    ScrollableExample {
        DemoSection("Menu item tooltips") {
            Column(Modifier.width(240.dp)) {
                listOf(
                    "New file" to "Create a new file",
                    "Open file" to "Open an existing file",
                    "Save" to "Save the current document",
                ).forEach { (label, tip) ->
                    Box(
                        Modifier
                            .fillMaxWidth()
                            .height(28.dp)
                            .background(look.colors.menuBackground)
                            .padding(horizontal = 8.dp),
                        contentAlignment = Alignment.CenterStart,
                    ) {
                        JButton(label, { selected = label }, minWidth = 0.dp, toolTipText = tip)
                    }
                }
            }
            HintText("Hover an item to show its tooltip; the menu-shaped rows remain interactive.")
        }
        OutputBox("Selected: $selected")
    }
}

@Composable
fun MenuDelayBeforePoppedUpTip() {
    var delayMs by remember { mutableIntStateOf(300) }
    var open by remember { mutableStateOf(false) }
    var requestedDelay by remember { mutableStateOf<Int?>(null) }
    var buttonHeight by remember { mutableIntStateOf(0) }
    LaunchedEffect(requestedDelay) {
        val duration = requestedDelay ?: return@LaunchedEffect
        delay(duration.toLong())
        open = true
        requestedDelay = null
    }
    ScrollableExample {
        DemoSection("Delayed popup") {
            DemoRow {
                JSpinner(delayMs, { delayMs = it }, min = 0, max = 1500, step = 50, modifier = Modifier.width(110.dp))
                Box {
                    JButton("Open after ${delayMs}ms", { requestedDelay = delayMs },
                        modifier = Modifier.onSizeChanged { buttonHeight = it.height }, enabled = requestedDelay == null)
                    JPopupMenu(
                        entries = listOf(
                            JMenuItemModel.Action("First item", { open = false }),
                            JMenuItemModel.Action("Second item", { open = false }),
                        ),
                        visible = open,
                        onDismissRequest = { open = false },
                        offset = IntOffset(0, buttonHeight),
                    )
                }
            }
            HintText("A coroutine delay postpones the popup, mimicking menu popup delays.")
        }
    }
}

@Composable
fun MenuBarOverflowMenuTip() {
    val menus = listOf("File", "Edit", "View", "Tools", "Window", "Help")
    var selected by remember { mutableStateOf("(none)") }
    ScrollableExample {
        DemoSection("Menu bar overflow") {
            BoxWithConstraints(Modifier.fillMaxWidth()) {
                val gap = 2.dp
                val buttonWidth = 68.dp
                val overflowWidth = 34.dp
                val count = if (maxWidth >= (buttonWidth + gap) * menus.size - gap) menus.size
                    else ((maxWidth - overflowWidth) / (buttonWidth + gap)).toInt().coerceIn(0, menus.size)
                Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                    menus.take(count).forEach { label ->
                        JButton(label, { selected = label }, Modifier.width(buttonWidth))
                    }
                    if (count < menus.size) {
                        var open by remember { mutableStateOf(false) }
                        var buttonHeight by remember { mutableIntStateOf(0) }
                        Box {
                            JButton("»", { open = true }, Modifier.width(overflowWidth).onSizeChanged { buttonHeight = it.height })
                            JPopupMenu(
                                entries = menus.drop(count).map { label -> JMenuItemModel.Action(label, { selected = label }) },
                                visible = open,
                                onDismissRequest = { open = false },
                                offset = IntOffset(0, buttonHeight),
                            )
                        }
                    }
                }
            }
            HintText("Overflow items move into a trailing popup when the menu bar is too narrow.")
        }
        OutputBox("Selected: $selected")
    }
}

@Composable
fun PopupLocationRelativeToCellTip() {
    val look = LocalSwingLookAndFeel.current
    var selectedCell by remember { mutableStateOf(0) }
    var open by remember { mutableStateOf(false) }
    var lastAction by remember { mutableStateOf("(none)") }
    val cells = (0 until 9).toList()
    ScrollableExample {
        DemoSection("Popup relative to a cell") {
            Box {
                Column(Modifier.width(270.dp)) {
                    cells.chunked(3).forEach { row ->
                        Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                            row.forEach { index ->
                                Box(
                                    Modifier
                                        .width(86.dp)
                                        .height(42.dp)
                                        .background(if (selectedCell == index) look.colors.selectionBackground.copy(alpha = 0.3f) else look.colors.fieldBackground)
                                        .clickable {
                                            selectedCell = index
                                            open = true
                                        },
                                    contentAlignment = Alignment.Center,
                                ) {
                                    if (open && selectedCell == index) {
                                        JPopupMenu(
                                            entries = listOf("Action for cell ${index + 1}", "Another action").map { action ->
                                                JMenuItemModel.Action(action, { lastAction = "Cell ${index + 1}: $action" })
                                            },
                                            visible = true,
                                            onDismissRequest = { open = false },
                                            offset = IntOffset(0, with(androidx.compose.ui.platform.LocalDensity.current) { 42.dp.roundToPx() }),
                                            minWidth = 180.dp,
                                        )
                                    }
                                    JLabel("Cell ${index + 1}", fontSize = 11.sp)
                                }
                            }
                        }
                    }
                }
            }
            HintText("Click a cell to open its menu directly below it.")
        }
        OutputBox(lastAction)
    }
}

@Composable
fun StayOpenCheckBoxMenuItemTip() {
    var checks by remember { mutableStateOf(listOf(true, false, false)) }
    ScrollableExample {
        DemoSection("Stay-open checkbox menu") {
            TipMenuPopupButton("Show options") {
                checks.forEachIndexed { index, checked ->
                    JCheckBox(
                        text = "Option ${index + 1}",
                        checked = checked,
                        onCheckedChange = { value ->
                            checks = checks.mapIndexed { i, old -> if (i == index) value else old }
                        },
                    )
                }
            }
            HintText("Toggle multiple options, then click outside the popup to dismiss it.")
        }
        OutputBox(checks.mapIndexed { i, checked -> "Option ${i + 1}: $checked" }.joinToString("\n"))
    }
}
