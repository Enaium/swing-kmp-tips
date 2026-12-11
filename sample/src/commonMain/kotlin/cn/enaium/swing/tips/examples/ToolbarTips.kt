package cn.enaium.swing.tips.examples

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import cn.enaium.swing.components.JButton
import cn.enaium.swing.components.JCheckBox
import cn.enaium.swing.components.JLabel
import cn.enaium.swing.components.JMenuBar
import cn.enaium.swing.components.JMenuItemModel
import cn.enaium.swing.components.JMenuModel
import cn.enaium.swing.components.JToolBar
import cn.enaium.swing.components.JToolBarSeparator
import cn.enaium.swing.tips.gallery.DemoSection
import cn.enaium.swing.tips.gallery.HintText
import cn.enaium.swing.tips.gallery.OutputBox
import cn.enaium.swing.tips.gallery.ScrollableExample

@Composable
fun ToolBarBorderTip() {
    var painted by remember { mutableStateOf(true) }
    ScrollableExample {
        DemoSection("Toolbar border") {
            JCheckBox("borderPainted", painted, { painted = it })
            JToolBar(Modifier.fillMaxWidth(), borderPainted = painted) {
                JButton("New", {}, minWidth = 70.dp)
                JButton("Open", {}, minWidth = 70.dp)
                JToolBarSeparator()
                JButton("Save", {}, minWidth = 70.dp)
            }
            HintText("The toolbar border can be painted or left transparent.")
        }
    }
}

@Composable
fun RolloverModeToolBarTip() {
    var clicks by remember { mutableStateOf(0) }
    ScrollableExample {
        DemoSection("Toolbar rollover mode") {
            JToolBar(Modifier.fillMaxWidth()) {
                JButton("◀", { clicks += 1 }, minWidth = 30.dp, toolTipText = "Back")
                JButton("▶", { clicks += 1 }, minWidth = 30.dp, toolTipText = "Forward")
                JToolBarSeparator()
                JButton("Copy", { clicks += 1 }, minWidth = 64.dp)
                JButton("Paste", { clicks += 1 }, minWidth = 64.dp)
            }
            HintText("Hover a toolbar button to see the rollover border and background.")
        }
        OutputBox("Toolbar actions: $clicks")
    }
}

@Composable
fun MenuAndToolBarSwitchingTip() {
    var showMenu by remember { mutableStateOf(true) }
    var showToolbar by remember { mutableStateOf(false) }
    ScrollableExample {
        DemoSection("Switch menu and toolbar") {
            JCheckBox("Show menu bar", showMenu, { showMenu = it })
            JCheckBox("Show toolbar", showToolbar, { showToolbar = it })
            if (showMenu) {
                JMenuBar(
                    listOf(
                        JMenuModel("File", listOf(
                            JMenuItemModel.Action("New", {}),
                            JMenuItemModel.Action("Open", {}),
                        )),
                        JMenuModel("Help", listOf(JMenuItemModel.Action("About", {}))),
                    ),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            if (showToolbar) {
                JToolBar(Modifier.fillMaxWidth()) {
                    JButton("New", {}, minWidth = 64.dp)
                    JButton("Open", {}, minWidth = 64.dp)
                    JToolBarSeparator()
                    JLabel("Quick actions")
                }
            }
            HintText("Applications can show either a menu bar or a toolbar, or both.")
        }
    }
}
