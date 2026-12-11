package cn.enaium.swing.tips.examples

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import cn.enaium.swing.components.JButton
import cn.enaium.swing.components.JFileChooser
import cn.enaium.swing.components.JFileChooserFileSystem
import cn.enaium.swing.components.JFileChooserMode
import cn.enaium.swing.components.JFileEntry
import cn.enaium.swing.components.JLabel
import cn.enaium.swing.components.MemoryFileChooserFileSystem
import cn.enaium.swing.tips.gallery.DemoSection
import cn.enaium.swing.tips.gallery.HintText
import cn.enaium.swing.tips.gallery.OutputBox
import cn.enaium.swing.tips.gallery.ScrollableExample

private fun tipFileSystem(): JFileChooserFileSystem = MemoryFileChooserFileSystem(
    homePath = "Documents",
    entries = listOf(
        JFileEntry("Projects", "Documents/Projects", isDirectory = true),
        JFileEntry("Images", "Documents/Images", isDirectory = true),
        JFileEntry("README.md", "Documents/README.md", size = 2840),
        JFileEntry("LICENSE", "Documents/LICENSE", size = 1068),
        JFileEntry("SwingKMP", "Documents/Projects/SwingKMP", isDirectory = true),
        JFileEntry("Kotlin", "Documents/Projects/Kotlin", isDirectory = true),
        JFileEntry("Main.kt", "Documents/Projects/Kotlin/Main.kt", size = 1280),
        JFileEntry("logo.png", "Documents/Images/logo.png", size = 24780),
    ),
)

@Composable
fun FileChooserMultiSelectionTip() {
    val fileSystem = remember { tipFileSystem() }
    var visible by remember { mutableStateOf(false) }
    var result by remember { mutableStateOf("No files selected.") }
    ScrollableExample {
        DemoSection("File chooser multi-selection") {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                JButton("Open files…", { visible = true })
                JLabel("multiSelection = true")
            }
            HintText("Choose multiple entries with the file chooser's multi-selection mode.")
        }
        OutputBox(result)
    }
    JFileChooser(
        visible = visible,
        fileSystem = fileSystem,
        onDismissRequest = { visible = false },
        onApprove = { entries ->
            visible = false
            result = "${entries.size} selected:\n" + entries.joinToString("\n") { it.path }
        },
        title = "Open Files",
        mode = JFileChooserMode.Open,
        multiSelection = true,
    )
}

@Composable
fun FileChooserCurrentDirectoryTip() {
    val fileSystem = remember { tipFileSystem() }
    var visible by remember { mutableStateOf(false) }
    var result by remember { mutableStateOf("No file selected.") }
    ScrollableExample {
        DemoSection("File chooser current directory") {
            JButton("Open in Documents/Projects", { visible = true })
            HintText("initialDirectory starts the chooser inside the selected folder.")
        }
        OutputBox(result)
    }
    JFileChooser(
        visible = visible,
        fileSystem = fileSystem,
        onDismissRequest = { visible = false },
        onApprove = { entries ->
            visible = false
            result = entries.firstOrNull()?.path ?: "No file selected."
        },
        title = "Open Project File",
        mode = JFileChooserMode.Open,
        initialDirectory = "Documents/Projects",
    )
}
