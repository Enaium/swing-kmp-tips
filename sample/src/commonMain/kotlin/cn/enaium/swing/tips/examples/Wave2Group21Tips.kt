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
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isAltPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cn.enaium.swing.SwingBorder
import cn.enaium.swing.components.JButton
import cn.enaium.swing.components.JCheckBox
import cn.enaium.swing.components.JComboBox
import cn.enaium.swing.components.JEditorContentType
import cn.enaium.swing.components.JEditorPane
import cn.enaium.swing.components.JLabel
import cn.enaium.swing.components.JMenuItemModel
import cn.enaium.swing.SwingScrollBarPolicy
import cn.enaium.swing.components.JPanel
import cn.enaium.swing.components.JPopupMenu
import cn.enaium.swing.components.JProgressBar
import cn.enaium.swing.components.JScrollPane
import cn.enaium.swing.components.JSlider
import cn.enaium.swing.components.JTab
import cn.enaium.swing.components.JTabbedPane
import cn.enaium.swing.components.JTable
import cn.enaium.swing.components.JTableColumn
import cn.enaium.swing.components.JTextArea
import cn.enaium.swing.components.JTextField
import cn.enaium.swing.theme.LocalSwingLookAndFeel
import cn.enaium.swing.tips.gallery.ColorSwatch
import cn.enaium.swing.tips.gallery.DemoRow
import cn.enaium.swing.tips.gallery.DemoSection
import cn.enaium.swing.tips.gallery.HintText
import cn.enaium.swing.tips.gallery.LabeledRow
import cn.enaium.swing.tips.gallery.OutputBox
import cn.enaium.swing.tips.gallery.ScrollableExample
import cn.enaium.swing.tips.gallery.toHexRgb
import kotlinx.coroutines.delay
import kotlin.math.max

// ---------------------------------------------------------------------------
// Shared helpers for this group
// ---------------------------------------------------------------------------

private val g21TableRows: List<List<String>> = (1..12).map { row ->
    listOf(row.toString(), "A$row", "B$row", "C$row")
}

private val g21MonthNames = listOf(
    "January", "February", "March", "April", "May", "June",
    "July", "August", "September", "October", "November", "December",
)

private fun g21JavaHtml(): String = buildString {
    append("<html><body>")
    append("<font color='#000088'>public class</font> Sample {<br>")
    append("&nbsp;&nbsp;<font color='#000088'>public static void</font> main(String[] args) {<br>")
    append("&nbsp;&nbsp;&nbsp;&nbsp;System.out.println(<font color='#008800'>\"Hello, Swing\"</font>);<br>")
    append("&nbsp;&nbsp;}<br>")
    append("}<br>")
    append("<font color='#880000'>// highlighted with the HTML editor kit</font>")
    append("</body></html>")
}

private fun g21KotlinHtml(): String = buildString {
    append("<html><body>")
    append("<font color='#000088'>fun</font> main() {<br>")
    append("&nbsp;&nbsp;<font color='#000088'>val</font> greeting = <font color='#008800'>\"Hello, Swing\"</font><br>")
    append("&nbsp;&nbsp;println(greeting)<br>")
    append("}<br>")
    append("<font color='#880000'>// syntax colours come from the stylesheet</font>")
    append("</body></html>")
}

private fun g21JavaPlain(): String = listOf(
    "public class Sample {",
    "  public static void main(String[] args) {",
    "    System.out.println(\"Hello, Swing\");",
    "  }",
    "}",
    "// plain text mode",
).joinToString("\n")

private fun g21KotlinPlain(): String = listOf(
    "fun main() {",
    "  val greeting = \"Hello, Swing\"",
    "  println(greeting)",
    "}",
    "// plain text mode",
).joinToString("\n")

@Composable
private fun G21SkinButton(
    text: String,
    background: Color,
    foreground: Color,
    border: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Box(
        modifier = modifier
            .height(30.dp)
            .background(background)
            .border(1.dp, border)
            .clickable { onClick() }
            .padding(horizontal = 14.dp),
        contentAlignment = Alignment.Center,
    ) {
        JLabel(text, color = foreground, maxLines = 1)
    }
}

@Composable
private fun G21FileIcon(
    extension: String,
    size: Dp,
    modifier: Modifier = Modifier,
) {
    val look = LocalSwingLookAndFeel.current
    Box(modifier.size(size)) {
        Canvas(Modifier.fillMaxSize()) {
            val w = this.size.width
            val h = this.size.height
            val stroke = max(1f, w / 16f)
            drawRect(Color.White, size = Size(w, h))
            drawRect(look.colors.border, style = Stroke(width = stroke))
            drawLine(
                color = look.colors.border,
                start = Offset(w * 0.66f, 0f),
                end = Offset(w * 0.66f, h * 0.30f),
                strokeWidth = stroke,
            )
            drawLine(
                color = look.colors.border,
                start = Offset(w * 0.66f, h * 0.30f),
                end = Offset(w, h * 0.30f),
                strokeWidth = stroke,
            )
        }
        if (size.value >= 24f) {
            JLabel(
                text = extension.take(3).uppercase(),
                modifier = Modifier.align(Alignment.BottomCenter),
                color = look.colors.disabledForeground,
                fontSize = (size.value / 4.5f).sp,
                maxLines = 1,
            )
        }
    }
}

@Composable
private fun G21Thumbnail(
    first: Color,
    second: Color,
    modifier: Modifier = Modifier,
    label: String? = null,
) {
    Box(
        modifier = modifier.background(Brush.linearGradient(listOf(first, second))),
        contentAlignment = Alignment.Center,
    ) {
        if (label != null) {
            JLabel(label, color = Color.White, maxLines = 1)
        }
    }
}

@Composable
private fun G21AnimatedArrow(
    glyph: String,
    onClick: () -> Unit,
    enabled: Boolean = true,
) {
    val look = LocalSwingLookAndFeel.current
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    val highlight by animateFloatAsState(if (hovered && enabled) 1f else 0f)
    Box(
        modifier = Modifier
            .size(28.dp)
            .background(look.colors.tabHoverBackground.copy(alpha = highlight))
            .hoverable(interaction)
            .clickable(enabled = enabled) { onClick() },
        contentAlignment = Alignment.Center,
    ) {
        JLabel(glyph, color = if (enabled) look.colors.foreground else look.colors.disabledForeground)
    }
}

@Composable
private fun G21HoverTab(
    title: String,
    selected: Boolean,
    onSelect: () -> Unit,
) {
    val look = LocalSwingLookAndFeel.current
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    Box(
        modifier = Modifier
            .height(look.metrics.tabHeight + 8.dp)
            .background(
                when {
                    selected -> look.colors.tabSelectedBackground
                    hovered -> look.colors.tabHoverBackground
                    else -> Color.Transparent
                },
            )
            .hoverable(interaction)
            .clickable { onSelect() }
            .padding(horizontal = 10.dp),
        contentAlignment = Alignment.Center,
    ) {
        JLabel(
            text = title,
            color = when {
                hovered -> look.colors.success
                selected -> look.colors.tabSelectedForeground
                else -> look.colors.foreground
            },
            maxLines = 1,
        )
    }
}

// ---------------------------------------------------------------------------
// 1. SynchronizeTabSelection
// ---------------------------------------------------------------------------

@Composable
fun SynchronizeTabSelectionTip() {
    var selected by remember { mutableIntStateOf(0) }
    val javaHtml = remember { g21JavaHtml() }
    val kotlinHtml = remember { g21KotlinHtml() }
    val titles = listOf("Java", "Kotlin")
    fun pages(): List<JTab> = titles.mapIndexed { index, title ->
        JTab(
            title = title,
            content = {
                JScrollPane(Modifier.fillMaxSize(), border = null) {
                    JEditorPane(
                        text = if (index == 0) javaHtml else kotlinHtml,
                        modifier = Modifier.fillMaxSize().padding(4.dp),
                        contentType = JEditorContentType.Html,
                    )
                }
            },
        )
    }
    ScrollableExample {
        DemoSection("One model, two tabbed panes") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Box(Modifier.weight(1f)) {
                    JTabbedPane(
                        tabs = pages(),
                        selectedIndex = selected,
                        onSelectedIndexChange = { selected = it },
                        modifier = Modifier.fillMaxWidth().height(110.dp),
                    )
                }
                Box(Modifier.weight(1f)) {
                    JTabbedPane(
                        tabs = pages(),
                        selectedIndex = selected,
                        onSelectedIndexChange = { selected = it },
                        modifier = Modifier.fillMaxWidth().height(190.dp),
                    )
                }
            }
            HintText("Both panes share the same selected index, so switching a tab in one updates the other.")
        }
        OutputBox("Selected tab: ${titles.getOrElse(selected) { "?" }}")
    }
}

// ---------------------------------------------------------------------------
// 2. SynchronizedScrollingTables
// ---------------------------------------------------------------------------

@Composable
fun SynchronizedScrollingTablesTip() {
    var rows by remember { mutableStateOf(g21TableRows) }
    var selected by remember { mutableStateOf<Int?>(0) }
    val vertical = rememberScrollState()
    val leftColumns = remember {
        listOf(JTableColumn("No", width = 50.dp), JTableColumn("Name", width = 90.dp))
    }
    val rightColumns = remember {
        listOf(JTableColumn("Value A", width = 110.dp), JTableColumn("Value B", width = 110.dp))
    }
    ScrollableExample {
        DemoSection("Synchronized tables") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Box(Modifier.weight(0.4f)) {
                    JScrollPane(Modifier.fillMaxWidth().height(170.dp), border = null,
                        horizontalScrollBarPolicy = SwingScrollBarPolicy.Always, verticalScrollState = vertical) {
                        JTable(
                            columns = leftColumns,
                            rows = rows.map { listOf(it[0], it[1]) },
                            selectedRow = selected,
                            onSelectedRowChange = { selected = it },
                        )
                    }
                }
                Box(Modifier.weight(0.6f)) {
                    JScrollPane(Modifier.fillMaxWidth().height(170.dp), border = null,
                        horizontalScrollBarPolicy = SwingScrollBarPolicy.Always, verticalScrollState = vertical) {
                        JTable(
                            columns = rightColumns,
                            rows = rows.map { listOf(it[2], it[3]) },
                            selectedRow = selected,
                            onSelectedRowChange = { selected = it },
                        )
                    }
                }
            }
            DemoRow {
                JButton("add 100 rows", {
                    val start = rows.size + 1
                    rows = rows + (start until start + 100).map { row ->
                        listOf(row.toString(), "A$row", "B$row", "C$row")
                    }
                })
                JButton("reset", {
                    rows = g21TableRows
                    selected = 0
                })
            }
            HintText("Scroll either table vertically or select a row to move both tables together.")
        }
        OutputBox("Selected row: ${selected?.let { "row ${it + 1} / ${rows.size}" } ?: "none"}")
    }
}

// ---------------------------------------------------------------------------
// 3. SyntaxHighlightingEditorPane
// ---------------------------------------------------------------------------

@Composable
fun SyntaxHighlightingEditorPaneTip() {
    var java by remember { mutableStateOf(true) }
    var highlighted by remember { mutableStateOf(true) }
    val html = if (java) g21JavaHtml() else g21KotlinHtml()
    val plain = if (java) g21JavaPlain() else g21KotlinPlain()
    ScrollableExample {
        DemoSection("Syntax highlighting") {
            DemoRow {
                JButton("Java sample", { java = true })
                JButton("Kotlin sample", { java = false })
                JCheckBox("Highlight", highlighted, { highlighted = it })
            }
            JScrollPane(Modifier.fillMaxWidth().height(190.dp), border = null) {
                JEditorPane(
                    text = if (highlighted) html else plain,
                    modifier = Modifier.fillMaxSize().padding(6.dp),
                    contentType = if (highlighted) JEditorContentType.Html else JEditorContentType.Plain,
                )
            }
            HintText("The HTML editor kit renders keywords, strings and comments with the configured stylesheet colours.")
        }
        OutputBox("Showing ${if (java) "Java" else "Kotlin"} · ${if (highlighted) "HTML highlighted" else "plain text"}")
    }
}

// ---------------------------------------------------------------------------
// 4. SynthLookAndFeel
// ---------------------------------------------------------------------------

@Composable
fun SynthLookAndFeelTip() {
    var accentIndex by remember { mutableIntStateOf(0) }
    var clicks by remember { mutableIntStateOf(0) }
    val look = LocalSwingLookAndFeel.current
    val accents = listOf(look.colors.success, look.colors.info, look.colors.warning)
    val accent = accents[accentIndex]
    val skinText = listOf("green", "blue", "orange")[accentIndex]
    ScrollableExample {
        DemoSection("Synth skin: $skinText") {
            DemoRow {
                JButton("green", { accentIndex = 0 })
                JButton("blue", { accentIndex = 1 })
                JButton("orange", { accentIndex = 2 })
            }
            DemoRow {
                G21SkinButton(
                    text = "JButton1",
                    background = look.colors.buttonBackground,
                    foreground = look.colors.foreground,
                    border = look.colors.buttonBorder,
                    onClick = { clicks += 1 },
                )
                G21SkinButton(
                    text = "JButton2",
                    background = accent.copy(alpha = 0.22f),
                    foreground = look.colors.foreground,
                    border = accent,
                    onClick = { clicks += 1 },
                )
                G21SkinButton(
                    text = "MyButton: class",
                    background = accent,
                    foreground = Color.White,
                    border = accent,
                    onClick = { clicks += 1 },
                )
                G21SkinButton(
                    text = "$skinText:3",
                    background = look.colors.fieldBackground,
                    foreground = accent,
                    border = accent,
                    onClick = { clicks += 1 },
                )
            }
            HintText("A Synth style sheet keys each button by name. Picking a skin recolours every styled button while the plain JButton keeps the default look.")
        }
        OutputBox("$clicks button presses with the $skinText skin")
    }
}

// ---------------------------------------------------------------------------
// 5. SystemClipboard
// ---------------------------------------------------------------------------

@Suppress("DEPRECATION")
@Composable
fun SystemClipboardTip() {
    val clipboard = LocalClipboardManager.current
    var sample by remember { mutableStateOf("Swing clipboard: arbitrary text and images") }
    var status by remember { mutableStateOf("Clipboard has not been read yet.") }
    ScrollableExample {
        DemoSection("System clipboard data flavors") {
            JTextField(sample, { sample = it }, Modifier.fillMaxWidth(), placeholder = "text to place on the clipboard")
            DemoRow {
                JButton("copy text", {
                    clipboard.setText(AnnotatedString(sample))
                    status = "Copied stringFlavor (${sample.length} chars)"
                })
                JButton("get Clipboard DataFlavor", {
                    val incoming = clipboard.getText()?.text
                    status = if (incoming.isNullOrEmpty()) {
                        "No stringFlavor content on the clipboard"
                    } else {
                        "stringFlavor: \"$incoming\" (${incoming.length} chars)"
                    }
                })
            }
            HintText("Reading the clipboard checks the string flavor first, exactly like a Transferable that may hold an image or text.")
        }
        OutputBox(status, emphasis = true)
    }
}

// ---------------------------------------------------------------------------
// 6. SystemColor
// ---------------------------------------------------------------------------

@Composable
fun SystemColorTip() {
    val look = LocalSwingLookAndFeel.current
    val colors = look.colors
    val entries = listOf(
        "desktop" to colors.desktopBackground,
        "activeCaption" to colors.titleBarBackground,
        "activeCaptionText" to colors.titleBarForeground,
        "window" to colors.background,
        "windowText" to colors.foreground,
        "menu" to colors.menuBackground,
        "menuText" to colors.menuForeground,
        "text" to colors.fieldBackground,
        "textText" to colors.fieldForeground,
        "textHighlight" to colors.selectionBackground,
        "textHighlightText" to colors.selectionForeground,
        "control" to colors.controlBackground,
        "controlHighlight" to colors.controlHighlight,
        "controlShadow" to colors.controlShadow,
        "controlText" to colors.foreground,
        "scrollbar" to colors.scrollbarTrack,
        "info" to colors.info,
        "infoText" to colors.fieldForeground,
    )
    ScrollableExample {
        DemoSection("SystemColor values") {
            entries.chunked(2).forEach { pair ->
                DemoRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    pair.forEach { (name, color) ->
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                        ) {
                            ColorSwatch(color, Modifier.size(16.dp))
                            JLabel(name, Modifier.width(130.dp), maxLines = 1)
                            JLabel(color.toHexRgb(), color = colors.disabledForeground, maxLines = 1)
                        }
                    }
                }
            }
            HintText("These are the active look-and-feel system colours, the same palette SystemColor exposes per desktop.")
        }
        OutputBox("${entries.size} system colours resolved from the current Swing look and feel")
    }
}

// ---------------------------------------------------------------------------
// 7. SystemExtensionHiding
// ---------------------------------------------------------------------------

@Composable
fun SystemExtensionHidingTip() {
    var hideExtensions by remember { mutableStateOf(false) }
    val files = remember {
        listOf(
            "README.md", "Main.kt", "notes.txt", "report.txt",
            "photo.png", "logo.svg", "archive.zip", "script.sh",
        )
    }
    var selected by remember { mutableStateOf<String?>(null) }
    fun visibleName(name: String): String =
        if (hideExtensions) name.substringBeforeLast('.', name) else name
    val selectedPath = selected?.let { "Documents/$it" }
    ScrollableExample {
        DemoSection("FileChooser.useSystemExtensionHiding") {
            JCheckBox(
                "FileChooser.useSystemExtensionHiding = $hideExtensions",
                hideExtensions,
                { hideExtensions = it },
            )
            JPanel(
                modifier = Modifier.fillMaxWidth(),
                background = LocalSwingLookAndFeel.current.colors.fieldBackground,
                border = SwingBorder.Line(LocalSwingLookAndFeel.current.colors.fieldBorder),
            ) {
                Column(Modifier.fillMaxWidth().padding(6.dp)) {
                    files.forEach { file ->
                        val active = file == selected
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(if (active) LocalSwingLookAndFeel.current.colors.selectionBackground else Color.Transparent)
                                .clickable { selected = file }
                                .padding(horizontal = 6.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            G21FileIcon(file.substringAfterLast('.'), 16.dp)
                            JLabel(
                                text = visibleName(file),
                                color = if (active) LocalSwingLookAndFeel.current.colors.selectionForeground
                                else LocalSwingLookAndFeel.current.colors.fieldForeground,
                                maxLines = 1,
                            )
                        }
                    }
                }
            }
            HintText("With system extension hiding enabled the chooser shows bare names; the underlying absolute path keeps its extension.")
        }
        OutputBox("selected = ${selectedPath ?: "nothing"}")
    }
}

// ---------------------------------------------------------------------------
// 8. SystemIcon
// ---------------------------------------------------------------------------

@Composable
fun SystemIconTip() {
    var kind by remember { mutableIntStateOf(0) }
    val extensions = listOf("txt", "png", "kt", "zip", "exe")
    val extension = extensions[kind]
    ScrollableExample {
        DemoSection("System file icons") {
            DemoRow {
                JComboBox(extensions, kind, { kind = it }, Modifier.width(120.dp))
                JLabel("small 16 × 16")
                G21FileIcon(extension, 16.dp)
                Spacer(Modifier.width(8.dp))
                JLabel("large 32 × 32")
                G21FileIcon(extension, 32.dp)
            }
            DemoRow {
                JLabel("system icon preview", color = LocalSwingLookAndFeel.current.colors.disabledForeground)
                JPanel(
                    modifier = Modifier.size(48.dp),
                    background = LocalSwingLookAndFeel.current.colors.fieldBackground,
                    border = SwingBorder.Line(LocalSwingLookAndFeel.current.colors.border),
                ) {
                    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        G21FileIcon(extension, 32.dp)
                    }
                }
            }
            HintText("ShellFolder icons are sized per view: the same file type is drawn at 16 and 32 pixels.")
        }
        OutputBox("FileView.${extension}Icon rendered at 16 px and 32 px")
    }
}

// ---------------------------------------------------------------------------
// 9. SystemMenu
// ---------------------------------------------------------------------------

@Composable
fun SystemMenuTip() {
    var open by remember { mutableStateOf(false) }
    var log by remember { mutableStateOf(listOf("SystemMenu hierarchy:")) }
    val look = LocalSwingLookAndFeel.current
    val menuItems = listOf("Restore", "Move", "Size", "Minimize", "Close")
    ScrollableExample {
        DemoSection("Window system menu") {
            Box {
                Column(Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(look.colors.titleBarBackground)
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        JLabel("SystemMenu", color = look.colors.titleBarForeground)
                        Spacer(Modifier.weight(1f))
                        JButton("▣", { open = true }, minWidth = 28.dp)
                    }
                    JPanel(
                        modifier = Modifier.fillMaxWidth().height(80.dp),
                        background = look.colors.background,
                    ) {
                        Box(Modifier.fillMaxSize().padding(10.dp)) {
                            JLabel(
                                "System menu opens from the title bar",
                                color = look.colors.disabledForeground,
                            )
                        }
                    }
                }
                JPopupMenu(
                    entries = listOf(
                        JMenuItemModel.Action("Add to the SystemMenu", {
                            open = false
                            log = log + "added to the SystemMenu"
                        }),
                    ) + menuItems.map { item ->
                        JMenuItemModel.Action(item, {
                            open = false
                            log = log + "system menu: $item"
                        })
                    },
                    visible = open,
                    onDismissRequest = { open = false },
                    minWidth = 190.dp,
                )
            }
            DemoRow {
                JButton("clear log", { log = listOf("SystemMenu hierarchy:") })
            }
            HintText("JFrame.setDefaultLookAndFeelDecorated(true) installs this menu in the native title bar; the extra action is appended at runtime.")
        }
        OutputBox(log.takeLast(4).joinToString("\n"))
    }
}

// ---------------------------------------------------------------------------
// 10. SystemTray
// ---------------------------------------------------------------------------

@Composable
fun SystemTrayTip() {
    var present by remember { mutableStateOf(true) }
    var open by remember { mutableStateOf(false) }
    var status by remember { mutableStateOf("Tray icon installed") }
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("System tray icon") {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
                    .background(look.colors.controlBackground)
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                if (present) {
                    Box {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .background(look.colors.accent.copy(alpha = 0.25f))
                                .border(1.dp, look.colors.accent)
                                .clickable { open = true },
                            contentAlignment = Alignment.Center,
                        ) {
                            JLabel("T", color = look.colors.accent)
                        }
                        JPopupMenu(
                            entries = listOf(
                                JMenuItemModel.Action("OPEN", {
                                    open = false
                                    status = "OPEN: frame restored and made visible"
                                }),
                                JMenuItemModel.Action("EXIT", {
                                    open = false
                                    present = false
                                    status = "EXIT: tray icon removed"
                                }),
                            ),
                            visible = open,
                            onDismissRequest = { open = false },
                            minWidth = 120.dp,
                        )
                    }
                    JLabel("TRAY", color = look.colors.disabledForeground)
                } else {
                    JLabel("no tray icon", color = look.colors.disabledForeground)
                }
                Spacer(Modifier.weight(1f))
                if (!present) {
                    JButton("restore tray icon", {
                        present = true
                        status = "Tray icon installed again"
                    })
                }
            }
            HintText("The tray icon owns a native popup menu with OPEN and EXIT; removing every tray icon detaches the application icon.")
        }
        OutputBox(status, emphasis = true)
    }
}

// ---------------------------------------------------------------------------
// 11. TabAreaContentMargins
// ---------------------------------------------------------------------------

@Composable
fun TabAreaContentMarginsTip() {
    var margin by remember { mutableIntStateOf(0) }
    var selected by remember { mutableIntStateOf(0) }
    val titles = listOf("JTree", "JSplitPane", "JTextArea")
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("TabbedPane:TabbedPaneTabArea.contentMargins") {
            Column(Modifier.fillMaxWidth()) {
                Row(
                    modifier = Modifier.fillMaxWidth().background(look.colors.tabBackground),
                    verticalAlignment = Alignment.Bottom,
                ) {
                    titles.forEachIndexed { index, title ->
                        val active = index == selected
                        Box(
                            modifier = Modifier
                                .height(look.metrics.tabHeight + 8.dp)
                                .background(if (active) look.colors.tabSelectedBackground else Color.Transparent)
                                .clickable { selected = index }
                                .padding(horizontal = margin.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            JLabel(
                                title,
                                color = if (active) look.colors.tabSelectedForeground else look.colors.foreground,
                                maxLines = 1,
                            )
                        }
                    }
                }
                JPanel(Modifier.fillMaxWidth().height(90.dp)) {
                    Box(Modifier.fillMaxSize().padding(10.dp)) {
                        JLabel("${titles[selected]} content")
                    }
                }
            }
            LabeledRow("horizontal inset: ${margin}px") {
                JSlider(margin, { margin = it }, Modifier.width(220.dp), min = 0, max = 30)
            }
            HintText("The override replaces the tab area insets. Widen the horizontal inset to push the tab strip away from its edges.")
        }
        OutputBox("Tab area content margins: left = $margin, right = $margin")
    }
}

// ---------------------------------------------------------------------------
// 12. TabAreaLayout
// ---------------------------------------------------------------------------

@Composable
fun TabAreaLayoutTip() {
    var overlay by remember { mutableStateOf(true) }
    var selected by remember { mutableIntStateOf(0) }
    val titles = listOf("JTree", "JTable", "JTextArea")
    val look = LocalSwingLookAndFeel.current
    @Composable
    fun Strip() {
        Row(
            modifier = Modifier.background(
                if (overlay) look.colors.tabBackground.copy(alpha = 0.88f) else look.colors.tabBackground,
            ),
            verticalAlignment = Alignment.Bottom,
        ) {
            titles.forEachIndexed { index, title ->
                val active = index == selected
                Box(
                    modifier = Modifier
                        .height(look.metrics.tabHeight + 8.dp)
                        .background(if (active) look.colors.tabSelectedBackground else Color.Transparent)
                        .clickable { selected = index }
                        .padding(horizontal = 10.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    JLabel(title, color = if (active) look.colors.tabSelectedForeground else look.colors.foreground)
                }
            }
        }
    }
    @Composable
    fun Body() {
        JPanel(Modifier.fillMaxSize()) {
            Box(Modifier.fillMaxSize().padding(14.dp)) {
                JLabel("${titles[selected]} content area")
            }
        }
    }
    ScrollableExample {
        DemoSection("Card layout vs overlay tab area") {
            JCheckBox("Overlay tab area", overlay, { overlay = it })
            if (overlay) {
                Box(Modifier.fillMaxWidth().height(150.dp)) {
                    Body()
                    Box(Modifier.align(Alignment.TopStart)) { Strip() }
                }
            } else {
                Column(Modifier.fillMaxWidth()) {
                    Strip()
                    Box(Modifier.fillMaxWidth().height(110.dp)) { Body() }
                }
            }
            HintText("Overlay mode floats the tab strip above the card content; card mode gives the strip its own row.")
        }
        OutputBox("Tab area layout: ${if (overlay) "overlay" else "card"} · ${titles[selected]}")
    }
}

// ---------------------------------------------------------------------------
// 13. TabAreaPopupMenu
// ---------------------------------------------------------------------------

@Composable
fun TabAreaPopupMenuTip() {
    var titles by remember { mutableStateOf(listOf("Title: 0")) }
    var selected by remember { mutableIntStateOf(0) }
    var open by remember { mutableStateOf(false) }
    var counter by remember { mutableIntStateOf(1) }
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("Tab area popup menu") {
            Box {
                Row(
                    modifier = Modifier.fillMaxWidth().background(look.colors.tabBackground),
                    verticalAlignment = Alignment.Bottom,
                ) {
                    titles.forEachIndexed { index, title ->
                        val active = index == selected
                        Box(
                            modifier = Modifier
                                .height(look.metrics.tabHeight + 8.dp)
                                .background(if (active) look.colors.tabSelectedBackground else Color.Transparent)
                                .clickable { selected = index }
                                .padding(horizontal = 10.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            JLabel(title, color = if (active) look.colors.tabSelectedForeground else look.colors.foreground)
                        }
                    }
                    Spacer(Modifier.weight(1f))
                    JButton("area ▾", { open = true }, minWidth = 70.dp)
                }
                JPopupMenu(
                    entries = listOf(
                        JMenuItemModel.Action("New tab", {
                            open = false
                            titles = titles + "Title: $counter"
                            counter += 1
                            selected = titles.lastIndex
                        }),
                        JMenuItemModel.Action("Close tab", {
                            open = false
                            titles = titles.toMutableList().also { it.removeAt(selected) }
                            selected = selected.coerceAtMost(titles.lastIndex)
                        }, enabled = titles.isNotEmpty()),
                        JMenuItemModel.Action("Close all", {
                            open = false
                            titles = emptyList()
                            selected = -1
                        }, enabled = titles.isNotEmpty()),
                    ),
                    visible = open,
                    onDismissRequest = { open = false },
                    minWidth = 140.dp,
                )
            }
            JPanel(Modifier.fillMaxWidth().height(100.dp)) {
                Box(Modifier.fillMaxSize().padding(10.dp)) {
                    titles.getOrNull(selected)?.let { JLabel("$it content") }
                }
            }
            HintText("Right-clicking the tab area opens a different menu than right-clicking a tab; this button stands in for that gesture.")
        }
        OutputBox("${titles.size} tab(s) · showing ${titles.getOrNull(selected) ?: "none"}")
    }
}

// ---------------------------------------------------------------------------
// 14. TabAreaScrollBar
// ---------------------------------------------------------------------------

@Composable
fun TabAreaScrollBarTip() {
    var selected by remember { mutableIntStateOf(0) }
    var offset by remember { mutableIntStateOf(0) }
    var hideArrows by remember { mutableStateOf(false) }
    val titles = remember { (0 until 9).map { "Tab $it" } }
    val visibleCount = 3
    val look = LocalSwingLookAndFeel.current
    val window = titles.drop(offset).take(visibleCount)
    ScrollableExample {
        DemoSection("Scrollable tab area") {
            Row(
                modifier = Modifier.fillMaxWidth().background(look.colors.tabBackground),
                verticalAlignment = Alignment.Bottom,
            ) {
                if (!hideArrows) {
                    G21AnimatedArrow("◀", {
                        offset = (offset - 1).coerceAtLeast(0)
                        selected = selected.coerceIn(offset, offset + window.lastIndex)
                    }, enabled = offset > 0)
                }
                window.forEachIndexed { slot, title ->
                    val index = offset + slot
                    val active = index == selected
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(look.metrics.tabHeight + 8.dp)
                            .background(if (active) look.colors.tabSelectedBackground else Color.Transparent)
                            .clickable { selected = index }
                            .padding(horizontal = 6.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        JLabel(title, color = if (active) look.colors.tabSelectedForeground else look.colors.foreground, maxLines = 1)
                    }
                }
                if (!hideArrows) {
                    G21AnimatedArrow("▶", {
                        offset = (offset + 1).coerceAtMost(titles.size - visibleCount)
                        selected = selected.coerceIn(offset, offset + window.lastIndex)
                    }, enabled = offset < titles.size - visibleCount)
                }
            }
            JPanel(Modifier.fillMaxWidth().height(90.dp)) {
                Box(Modifier.fillMaxSize().padding(10.dp)) {
                    JLabel("${titles[selected]} content")
                }
            }
            DemoRow {
                JCheckBox("Hide scroll arrows", hideArrows, { hideArrows = it })
                JLabel("visible: ${offset + 1}..${offset + window.size} of ${titles.size}")
            }
            HintText("The tab area scrolls horizontally and the arrows page the strip one tab at a time.")
        }
        OutputBox("selected ${titles[selected]}")
    }
}

// ---------------------------------------------------------------------------
// 15. TabComponentsOfDifferentSizes
// ---------------------------------------------------------------------------

@Composable
fun TabComponentsOfDifferentSizesTip() {
    var expanded by remember { mutableStateOf(false) }
    var selected by remember { mutableIntStateOf(0) }
    val titles = listOf("computer", "directory", "file")
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("Tabs with different component sizes") {
            Row(Modifier.fillMaxWidth().background(look.colors.tabBackground), verticalAlignment = Alignment.Bottom) {
                titles.forEachIndexed { index, title ->
                    val active = index == selected
                    Box(
                        modifier = Modifier
                            .width(if (active && expanded) 120.dp else 74.dp)
                            .height(look.metrics.tabHeight + 8.dp)
                            .background(if (active) look.colors.tabSelectedBackground else Color.Transparent)
                            .clickable { selected = index }
                            .padding(horizontal = 4.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            G21FileIcon(title.take(1), 14.dp)
                            JLabel(if (active || !expanded) title else title.take(1), maxLines = 1)
                        }
                    }
                }
            }
            JPanel(Modifier.fillMaxWidth().height(95.dp)) {
                Box(Modifier.fillMaxSize().padding(10.dp)) {
                    JLabel("${titles[selected]} content")
                }
            }
            DemoRow {
                JCheckBox("Expand selected tab", expanded, { expanded = it })
            }
            HintText("Each tab component has its own preferred size; the selected one expands while the others stay compact.")
        }
        OutputBox("Selected: ${titles[selected]} · ${if (expanded) "expanded" else "compact"}")
    }
}

// ---------------------------------------------------------------------------
// 16. TabMnemonic
// ---------------------------------------------------------------------------

@Composable
fun TabMnemonicTip() {
    var selected by remember { mutableIntStateOf(0) }
    val entries = listOf(
        Triple("Label", 0, "L"),
        Triple("Tree", 0, "T"),
        Triple("TextField", 4, "F"),
        Triple("Button", 0, "B"),
    )
    val look = LocalSwingLookAndFeel.current
    ScrollableExample(Modifier.onPreviewKeyEvent { event ->
        if (!event.isAltPressed || event.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
        selected = when (event.key) {
            Key.L -> 0
            Key.T -> 1
            Key.F -> 2
            Key.B -> 3
            else -> return@onPreviewKeyEvent false
        }
        true
    }) {
        DemoSection("Tab mnemonics") {
            Row(Modifier.fillMaxWidth().background(look.colors.tabBackground), verticalAlignment = Alignment.Bottom) {
                entries.forEachIndexed { index, (title, mnemonicIndex, _) ->
                    val active = index == selected
                    Box(
                        modifier = Modifier
                            .height(look.metrics.tabHeight + 8.dp)
                            .background(if (active) look.colors.tabSelectedBackground else Color.Transparent)
                            .clickable { selected = index }
                            .padding(horizontal = 10.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        BasicText(
                            text = buildAnnotatedString {
                                append(title.take(mnemonicIndex))
                                withStyle(SpanStyle(textDecoration = TextDecoration.Underline)) {
                                    append(title.drop(mnemonicIndex).take(1))
                                }
                                append(title.drop(mnemonicIndex + 1))
                            },
                            style = TextStyle(
                                color = if (active) look.colors.tabSelectedForeground else look.colors.foreground,
                                fontSize = look.metrics.fontSize,
                            ),
                        )
                    }
                }
            }
            JPanel(Modifier.fillMaxWidth().height(90.dp)) {
                Box(Modifier.fillMaxSize().padding(10.dp)) {
                    JLabel("${entries[selected].first} content")
                }
            }
            DemoRow {
                entries.forEachIndexed { index, entry ->
                    JButton("Alt+${entry.third}", { selected = index })
                }
            }
            HintText("Mnemonic characters are underlined; Alt plus the letter selects the matching tab.")
        }
        OutputBox("Selected mnemonic tab: ${entries[selected].first}")
    }
}

// ---------------------------------------------------------------------------
// 17. TabOrScrollButtonHighlightAnimation
// ---------------------------------------------------------------------------

@Composable
fun TabOrScrollButtonHighlightAnimationTip() {
    var selected by remember { mutableIntStateOf(0) }
    var offset by remember { mutableIntStateOf(0) }
    val titles = listOf("JTree", "JLabel", "JTable", "JTextArea", "JSplitPane")
    val look = LocalSwingLookAndFeel.current
    val window = titles.drop(offset).take(3)
    ScrollableExample {
        DemoSection("Animated highlight") {
            Row(Modifier.fillMaxWidth().background(look.colors.tabBackground), verticalAlignment = Alignment.Bottom) {
                G21AnimatedArrow("◀", {
                    offset = (offset - 1).coerceAtLeast(0)
                    selected = selected.coerceIn(offset, offset + 2)
                }, enabled = offset > 0)
                window.forEachIndexed { slot, title ->
                    val index = offset + slot
                    G21HoverTab(title, selected = index == selected, onSelect = { selected = index })
                }
                G21AnimatedArrow(
                    "▶",
                    {
                        offset = (offset + 1).coerceAtMost(titles.size - 3)
                        selected = selected.coerceIn(offset, offset + 2)
                    },
                    enabled = offset < titles.size - 3,
                )
            }
            JPanel(Modifier.fillMaxWidth().height(95.dp)) {
                Box(Modifier.fillMaxSize().padding(10.dp)) {
                    JLabel("${titles[selected]} content")
                }
            }
            HintText("Hover a tab or a scroll arrow: the background fades in instead of switching instantly.")
        }
        OutputBox("selected ${titles[selected]} · window starting at ${titles[offset]}")
    }
}

// ---------------------------------------------------------------------------
// 18. TabSet
// ---------------------------------------------------------------------------

@Composable
fun TabSetTip() {
    var gridLines by remember { mutableStateOf(true) }
    var selectedColumn by remember { mutableIntStateOf(0) }
    val look = LocalSwingLookAndFeel.current
    val headers = listOf("LEFT", "CENTER", "RIGHT", "3.14")
    val rows = listOf(
        listOf("LEFT1", "CENTER1", "RIGHT1", "3.14"),
        listOf("LEFT22", "CENTER22", "RIGHT22", "12.3"),
        listOf("LEFT333", "CENTER333", "RIGHT333", "123.45"),
        listOf("LEFT4444", "CENTER4444", "RIGHT4444", "0.9876"),
    )
    ScrollableExample {
        DemoSection("TabSet on a text pane") {
            JPanel(
                modifier = Modifier.fillMaxWidth(),
                background = look.colors.fieldBackground,
                border = SwingBorder.Line(look.colors.fieldBorder),
            ) {
                Column(Modifier.fillMaxWidth().padding(4.dp)) {
                    Row(Modifier.fillMaxWidth()) {
                        headers.forEachIndexed { index, header ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(if (index == selectedColumn) look.colors.selectionBackground else Color.Transparent)
                                    .clickable { selectedColumn = index }
                                    .padding(horizontal = 6.dp, vertical = 4.dp),
                                contentAlignment = Alignment.CenterStart,
                            ) {
                                BasicText(
                                    header,
                                    style = TextStyle(
                                        fontFamily = FontFamily.Monospace,
                                        fontSize = 12.sp,
                                        color = if (index == selectedColumn) look.colors.selectionForeground else look.colors.fieldForeground,
                                    ),
                                )
                            }
                        }
                    }
                    rows.forEach { row ->
                        Row(
                            Modifier
                                .fillMaxWidth()
                                .then(
                                    if (gridLines) {
                                        Modifier.border(1.dp, look.colors.tableGrid)
                                    } else {
                                        Modifier
                                    },
                                ),
                        ) {
                            row.forEach { cell ->
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .then(
                                            if (gridLines) {
                                                Modifier.border(1.dp, look.colors.tableGrid)
                                            } else {
                                                Modifier
                                            },
                                        )
                                        .padding(horizontal = 6.dp, vertical = 4.dp),
                                ) {
                                    BasicText(
                                        cell,
                                        style = TextStyle(
                                            fontFamily = FontFamily.Monospace,
                                            fontSize = 12.sp,
                                            color = look.colors.fieldForeground,
                                        ),
                                    )
                                }
                            }
                        }
                    }
                }
            }
            DemoRow {
                JCheckBox("vertical grid lines", gridLines, { gridLines = it })
                JLabel("TabStop(0, 100, 200, 250)")
            }
            HintText("Tab stops line the four columns up at fixed positions; the optional rules make the stops visible.")
        }
        OutputBox("Tab set: left @0, center @100, right @200, decimal @250")
    }
}

// ---------------------------------------------------------------------------
// 19. TabSize
// ---------------------------------------------------------------------------

@Composable
fun TabSizeTip() {
    var tabSize by remember { mutableIntStateOf(4) }
    val source = "JTextArea\n0123\n\t4567\n\t\t89ab"
    val expanded = remember(tabSize) { source.replace("\t", " ".repeat(tabSize)) }
    ScrollableExample {
        DemoSection("Tab size in a text component") {
            LabeledRow("tabSize = $tabSize") {
                JSlider(tabSize, { tabSize = it }, Modifier.width(220.dp), min = 2, max = 8)
            }
            JScrollPane(Modifier.fillMaxWidth().height(90.dp), border = null) {
                JTextArea(
                    expanded,
                    {},
                    Modifier.fillMaxSize(),
                    editable = false,
                    rows = 6,
                )
            }
            JScrollPane(Modifier.fillMaxWidth().height(90.dp), border = null) {
                JTextArea(
                    expanded,
                    {},
                    Modifier.fillMaxSize(),
                    editable = false,
                    rows = 6,
                    toolTipText = "JTextPane with matching TabStop positions",
                )
            }
            HintText("Tabs expand to $tabSize spaces in both components, keeping the tab stops identical.")
        }
        OutputBox("Each tab advances $tabSize columns")
    }
}

// ---------------------------------------------------------------------------
// 20. TabThumbnail
// ---------------------------------------------------------------------------

@Composable
fun TabThumbnailTip() {
    var selected by remember { mutableIntStateOf(0) }
    val look = LocalSwingLookAndFeel.current
    val thumbs = listOf(
        "whale.png" to (Color(0xFF1565C0) to Color(0xFF64B5F6)),
        "reef.jpg" to (Color(0xFF00695C) to Color(0xFF4DB6AC)),
        "dunes.jpg" to (Color(0xFFEF6C00) to (Color(0xFFFFB74D))),
    )
    ScrollableExample {
        DemoSection("Tab thumbnails") {
            Row(Modifier.fillMaxWidth().background(look.colors.tabBackground), verticalAlignment = Alignment.Bottom) {
                thumbs.forEachIndexed { index, (title, colors) ->
                    val active = index == selected
                    Row(
                        modifier = Modifier
                            .height(look.metrics.tabHeight + 14.dp)
                            .background(if (active) look.colors.tabSelectedBackground else Color.Transparent)
                            .clickable { selected = index }
                            .padding(horizontal = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                    ) {
                        G21Thumbnail(colors.first, colors.second, Modifier.size(22.dp))
                        JLabel(
                            title,
                            color = if (active) look.colors.tabSelectedForeground else look.colors.foreground,
                            maxLines = 1,
                        )
                    }
                }
            }
            JPanel(Modifier.fillMaxWidth().height(130.dp)) {
                G21Thumbnail(
                    first = thumbs[selected].second.first,
                    second = thumbs[selected].second.second,
                    modifier = Modifier.fillMaxSize(),
                    label = thumbs[selected].first,
                )
            }
            HintText("Each tab title carries a miniature preview; selecting a tab shows the full-size image.")
        }
        OutputBox("Selected image: ${thumbs[selected].first}")
    }
}

// ---------------------------------------------------------------------------
// 21. TabTitleAlignment
// ---------------------------------------------------------------------------

@Composable
fun TabTitleAlignmentTip() {
    var alignment by remember { mutableIntStateOf(0) }
    var selected by remember { mutableIntStateOf(0) }
    val titles = listOf("1111111111111111111", "2", "33333333333333", "444444444444444", "5")
    val look = LocalSwingLookAndFeel.current
    val contentAlignment = when (alignment) {
        0 -> Alignment.CenterStart
        1 -> Alignment.Center
        else -> Alignment.CenterEnd
    }
    ScrollableExample {
        DemoSection("Tab title alignment") {
            DemoRow {
                JButton("left", { alignment = 0 })
                JButton("center", { alignment = 1 })
                JButton("right", { alignment = 2 })
            }
            Row(Modifier.fillMaxWidth().background(look.colors.tabBackground), verticalAlignment = Alignment.Bottom) {
                titles.forEachIndexed { index, title ->
                    val active = index == selected
                    Box(
                        modifier = Modifier
                            .width(118.dp)
                            .height(look.metrics.tabHeight + 8.dp)
                            .background(if (active) look.colors.tabSelectedBackground else Color.Transparent)
                            .clickable { selected = index }
                            .padding(horizontal = 6.dp),
                        contentAlignment = contentAlignment,
                    ) {
                        JLabel(
                            title,
                            color = if (active) look.colors.tabSelectedForeground else look.colors.foreground,
                            maxLines = 1,
                        )
                    }
                }
            }
            JPanel(Modifier.fillMaxWidth().height(90.dp)) {
                Box(Modifier.fillMaxSize().padding(10.dp)) {
                    JLabel("${titles[selected]} content")
                }
            }
            HintText("A custom tabbed-pane UI lets fixed-width tabs align their titles left, centre or right.")
        }
        OutputBox("Title alignment: ${listOf("left", "center", "right")[alignment]}")
    }
}

// ---------------------------------------------------------------------------
// 22. TabTitleEditor
// ---------------------------------------------------------------------------

@Composable
fun TabTitleEditorTip() {
    var titles by remember { mutableStateOf(listOf("Shortcuts", "JLabel", "JTree", "JSplitPane")) }
    var selected by remember { mutableIntStateOf(0) }
    var draft by remember { mutableStateOf("Shortcuts") }
    var status by remember { mutableStateOf("Select a tab and rename it.") }
    ScrollableExample {
        DemoSection("Edit a tab title") {
            JTabbedPane(
                tabs = titles.map { title ->
                    JTab(
                        title = title,
                        content = {
                            JLabel(
                                "$title content",
                                Modifier.fillMaxSize().padding(12.dp),
                            )
                        },
                    )
                },
                selectedIndex = selected.coerceIn(0, titles.lastIndex),
                onSelectedIndexChange = {
                    selected = it
                    draft = titles[it]
                    status = "Editing ${titles[it]}"
                },
                modifier = Modifier.fillMaxWidth().height(170.dp),
            )
            DemoRow {
                JTextField(draft, { draft = it }, Modifier.width(200.dp), placeholder = "Tab title")
                JButton("commit rename", {
                    if (draft.isNotBlank() && selected in titles.indices) {
                        titles = titles.toMutableList().also { it[selected] = draft.trim() }
                        status = "Renamed tab to ${draft.trim()}"
                    } else {
                        status = "Tab titles cannot be empty"
                    }
                })
            }
            HintText("Double-clicking a tab starts an inline editor in Swing; the field and commit button perform the same rename.")
        }
        OutputBox(status)
    }
}

// ---------------------------------------------------------------------------
// 23. TabTitleHighlight
// ---------------------------------------------------------------------------

@Composable
fun TabTitleHighlightTip() {
    var selected by remember { mutableIntStateOf(0) }
    val titles = listOf("JTree", "JTable", "JSplitPane", "JLabel", "JPanel")
    ScrollableExample {
        DemoSection("Hovered tab title highlight") {
            Row(Modifier.fillMaxWidth().background(LocalSwingLookAndFeel.current.colors.tabBackground), verticalAlignment = Alignment.Bottom) {
                titles.forEachIndexed { index, title ->
                    G21HoverTab(title, selected = index == selected, onSelect = { selected = index })
                }
            }
            JPanel(Modifier.fillMaxWidth().height(100.dp)) {
                Box(Modifier.fillMaxSize().padding(10.dp)) {
                    JLabel("${titles[selected]} content")
                }
            }
            HintText("Moving the pointer over a tab title paints it green; the selected tab keeps its selection colours.")
        }
        OutputBox("Selected tab: ${titles[selected]}")
    }
}

// ---------------------------------------------------------------------------
// 24. TabTitleTextPosition
// ---------------------------------------------------------------------------

@Composable
private fun G21IconText(title: String, position: Int, color: Color) {
    when (position) {
        0 -> Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
            G21FileIcon(title.take(1), 14.dp)
            JLabel(title, color = color, maxLines = 1)
        }
        1 -> Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
            JLabel(title, color = color, maxLines = 1)
            G21FileIcon(title.take(1), 14.dp)
        }
        2 -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
            G21FileIcon(title.take(1), 14.dp)
            JLabel(title, color = color, maxLines = 1)
        }
        else -> Column(horizontalAlignment = Alignment.CenterHorizontally) {
            JLabel(title, color = color, maxLines = 1)
            G21FileIcon(title.take(1), 14.dp)
        }
    }
}

@Composable
fun TabTitleTextPositionTip() {
    var position by remember { mutableIntStateOf(0) }
    var selected by remember { mutableIntStateOf(0) }
    val titles = listOf("JTree", "JTextArea", "Preference", "Help")
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("Text position relative to the icon") {
            DemoRow {
                JButton("top", { position = 2 })
                JButton("bottom", { position = 3 })
                JButton("left", { position = 0 })
                JButton("right", { position = 1 })
            }
            Row(Modifier.fillMaxWidth().background(look.colors.tabBackground), verticalAlignment = Alignment.Bottom) {
                titles.forEachIndexed { index, title ->
                    val active = index == selected
                    Box(
                        modifier = Modifier
                            .height(52.dp)
                            .background(if (active) look.colors.tabSelectedBackground else Color.Transparent)
                            .clickable { selected = index }
                            .padding(horizontal = 8.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        G21IconText(
                            title = title,
                            position = position,
                            color = if (active) look.colors.tabSelectedForeground else look.colors.foreground,
                        )
                    }
                }
            }
            JPanel(Modifier.fillMaxWidth().height(95.dp)) {
                Box(Modifier.fillMaxSize().padding(10.dp)) {
                    JLabel("${titles[selected]} content")
                }
            }
            HintText("A custom tab component places the label above, below, left or right of its icon.")
        }
        OutputBox("Text position: ${listOf("left", "right", "top", "bottom")[position]}")
    }
}

// ---------------------------------------------------------------------------
// 25. TabWidth
// ---------------------------------------------------------------------------

@Composable
fun TabWidthTip() {
    var useMinimum by remember { mutableStateOf(false) }
    var selected by remember { mutableIntStateOf(0) }
    val titles = listOf("111111", "22222222222222", "3")
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("Minimum tab width") {
            Row(Modifier.fillMaxWidth().background(look.colors.tabBackground), verticalAlignment = Alignment.Bottom) {
                titles.forEachIndexed { index, title ->
                    val active = index == selected
                    Box(
                        modifier = Modifier
                            .widthIn(min = if (useMinimum) 100.dp else 0.dp)
                            .height(look.metrics.tabHeight + 8.dp)
                            .background(if (active) look.colors.tabSelectedBackground else Color.Transparent)
                            .clickable { selected = index }
                            .padding(horizontal = 10.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        JLabel(title, color = if (active) look.colors.tabSelectedForeground else look.colors.foreground)
                    }
                }
            }
            JPanel(Modifier.fillMaxWidth().height(90.dp)) {
                Box(Modifier.fillMaxSize().padding(10.dp)) {
                    JLabel("${titles[selected]} content")
                }
            }
            DemoRow {
                JCheckBox("calculateTabWidth >= 100", useMinimum, { useMinimum = it })
            }
            HintText("The UI delegate is overridden to return Math.max(100, super.calculateTabWidth(...)) for every tab.")
        }
        OutputBox("Minimum width: ${if (useMinimum) "100 px" else "default"}")
    }
}

// ---------------------------------------------------------------------------
// 26. TabWithCheckBox
// ---------------------------------------------------------------------------

@Composable
fun TabWithCheckBoxTip() {
    var tabs by remember {
        mutableStateOf(listOf("JTree" to false, "JLabel" to false))
    }
    var selected by remember { mutableIntStateOf(0) }
    var counter by remember { mutableIntStateOf(0) }
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("Check box in the tab component") {
            Row(
                modifier = Modifier.fillMaxWidth().background(look.colors.tabBackground).padding(2.dp),
                verticalAlignment = Alignment.Bottom,
            ) {
                tabs.forEachIndexed { index, entry ->
                    val active = index == selected
                    Row(
                        modifier = Modifier
                            .height(look.metrics.tabHeight + 10.dp)
                            .background(if (active) look.colors.tabSelectedBackground else Color.Transparent)
                            .padding(horizontal = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(2.dp),
                    ) {
                        JCheckBox("", entry.second, { checked ->
                            tabs = tabs.toMutableList().also { list ->
                                list[index] = entry.first to checked
                            }
                        })
                        Box(
                            modifier = Modifier.clickable { selected = index }.padding(horizontal = 4.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            JLabel(
                                entry.first,
                                color = if (active) look.colors.tabSelectedForeground else look.colors.foreground,
                            )
                        }
                    }
                }
            }
            JPanel(Modifier.fillMaxWidth().height(90.dp)) {
                Box(Modifier.fillMaxSize().padding(10.dp)) {
                    JLabel("${tabs[selected].first} content · checked = ${tabs[selected].second}")
                }
            }
            DemoRow {
                JButton("Add", {
                    tabs = tabs + ("Tab$counter" to false)
                    counter += 1
                    selected = tabs.lastIndex
                })
            }
            HintText("Every tab component embeds a check box next to its title; adding a tab creates another checked-box header.")
        }
        OutputBox(tabs.joinToString(" | ") { "${it.first}:${if (it.second) "on" else "off"}" })
    }
}

// ---------------------------------------------------------------------------
// 27. TabWithCloseIcon
// ---------------------------------------------------------------------------

@Composable
fun TabWithCloseIconTip() {
    var titles by remember { mutableStateOf(listOf("aaa", "bb", "c", "dd dd")) }
    var selected by remember { mutableIntStateOf(0) }
    ScrollableExample {
        DemoSection("Tab with close icon") {
            JTabbedPane(
                tabs = titles.map { title ->
                    JTab(
                        title = title,
                        content = {
                            JLabel("JLabel ${title.uppercase()}", Modifier.fillMaxSize().padding(12.dp))
                        },
                    )
                },
                selectedIndex = selected,
                onSelectedIndexChange = { selected = it },
                modifier = Modifier.fillMaxWidth().height(150.dp),
                closable = true,
                onTabClose = { index ->
                    titles = titles.toMutableList().also { it.removeAt(index) }
                    selected = if (index < selected) selected - 1 else selected.coerceAtMost(titles.lastIndex)
                },
            )
            DemoRow {
                JButton("Add tab", {
                    val name = "tab ${titles.size + 1}"
                    titles = titles + name
                    selected = titles.lastIndex
                })
            }
            HintText("The close icon removes its tab. Add tab opens a new one even when the pane is empty.")
        }
        OutputBox("${titles.size} tabs: ${titles.joinToString()}")
    }
}

// ---------------------------------------------------------------------------
// 28. TabbedPaneInputVerifier
// ---------------------------------------------------------------------------

@Composable
fun TabbedPaneInputVerifierTip() {
    var selected by remember { mutableIntStateOf(0) }
    var name by remember { mutableStateOf("---") }
    var age by remember { mutableStateOf("100") }
    var error by remember { mutableStateOf<String?>(null) }
    val ageValue = age.toIntOrNull()
    val formError = if (ageValue == null) "Age must be an integer" else null
    ScrollableExample {
        DemoSection("Input verifier blocks the tab switch") {
            JTabbedPane(
                tabs = listOf(
                    JTab(
                        title = "Form",
                        content = {
                            Column(
                                modifier = Modifier.fillMaxSize().padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                LabeledRow("Name") {
                                    JTextField(name, { name = it }, Modifier.width(150.dp))
                                }
                                LabeledRow("Age") {
                                    JTextField(age, { age = it }, Modifier.width(150.dp), placeholder = "integer")
                                }
                            }
                        },
                    ),
                    JTab(
                        title = "Result",
                        content = {
                            Column(Modifier.fillMaxSize().padding(10.dp)) {
                                JLabel("Name = $name")
                                JLabel("Age = ${ageValue ?: "invalid"}")
                            }
                        },
                    ),
                ),
                selectedIndex = selected,
                onSelectedIndexChange = { index ->
                    if (index == 1 && formError != null) {
                        error = formError
                    } else {
                        selected = index
                        error = null
                    }
                },
                modifier = Modifier.fillMaxWidth().height(160.dp),
            )
            DemoRow {
                JButton("set age 0", {
                    age = "0"
                    error = null
                })
                JButton("make invalid", {
                    age = "?"
                    error = null
                })
            }
            HintText("Leaving the form tab runs the verifier; an invalid integer keeps the selection on Form.")
        }
        OutputBox(error ?: "Verifier accepted the current values", emphasis = error != null)
    }
}

// ---------------------------------------------------------------------------
// 29. TabbedPaneLabelShift
// ---------------------------------------------------------------------------

@Composable
fun TabbedPaneLabelShiftTip() {
    var selectedShift by remember { mutableIntStateOf(0) }
    var labelShift by remember { mutableIntStateOf(0) }
    var selected by remember { mutableIntStateOf(0) }
    val titles = listOf("JTree", "JTable", "JTextArea")
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("TabbedPane.selectedLabelShift / labelShift") {
            Row(Modifier.fillMaxWidth().background(look.colors.tabBackground), verticalAlignment = Alignment.Bottom) {
                titles.forEachIndexed { index, title ->
                    val active = index == selected
                    Box(
                        modifier = Modifier
                            .height(look.metrics.tabHeight + 16.dp)
                            .background(if (active) look.colors.tabSelectedBackground else Color.Transparent)
                            .clickable { selected = index }
                            .padding(horizontal = 10.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        JLabel(
                            title,
                            modifier = Modifier.offset(y = (if (active) selectedShift else labelShift).dp),
                            color = if (active) look.colors.tabSelectedForeground else look.colors.foreground,
                            maxLines = 1,
                        )
                    }
                }
            }
            JPanel(Modifier.fillMaxWidth().height(85.dp)) {
                Box(Modifier.fillMaxSize().padding(10.dp)) {
                    JLabel("${titles[selected]} content")
                }
            }
            LabeledRow("selectedLabelShift = $selectedShift") {
                JSlider(selectedShift, { selectedShift = it }, Modifier.width(200.dp), min = -5, max = 5)
            }
            LabeledRow("labelShift = $labelShift") {
                JSlider(labelShift, { labelShift = it }, Modifier.width(200.dp), min = -5, max = 5)
            }
            HintText("The two look-and-feel offsets move the selected and unselected tab labels vertically.")
        }
        OutputBox("selected shift $selectedShift px · label shift $labelShift px")
    }
}

// ---------------------------------------------------------------------------
// 30. TabbedPaneSelectionFollowsFocus
// ---------------------------------------------------------------------------

@Composable
fun TabbedPaneSelectionFollowsFocusTip() {
    var focused by remember { mutableIntStateOf(0) }
    var selected by remember { mutableIntStateOf(0) }
    var follows by remember { mutableStateOf(false) }
    val titles = listOf("help", "title0", "title1", "title2", "title3")
    val look = LocalSwingLookAndFeel.current
    fun moveFocus(step: Int) {
        focused = (focused + step).coerceIn(0, titles.lastIndex)
        if (follows) {
            selected = focused
        }
    }
    ScrollableExample {
        DemoSection("Selection follows focus") {
            Row(Modifier.fillMaxWidth().background(look.colors.tabBackground), verticalAlignment = Alignment.Bottom) {
                titles.forEachIndexed { index, title ->
                    val isSelected = index == selected
                    val isFocused = index == focused
                    Box(
                        modifier = Modifier
                            .height(look.metrics.tabHeight + 8.dp)
                            .background(if (isSelected) look.colors.tabSelectedBackground else Color.Transparent)
                            .then(if (isFocused) Modifier.border(1.dp, look.colors.focusColor) else Modifier)
                            .clickable {
                                focused = index
                                selected = index
                            }
                            .padding(horizontal = 10.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        JLabel(
                            title,
                            color = if (isSelected) look.colors.tabSelectedForeground else look.colors.foreground,
                            maxLines = 1,
                        )
                    }
                }
            }
            JPanel(Modifier.fillMaxWidth().height(80.dp)) {
                Box(Modifier.fillMaxSize().padding(10.dp)) {
                    JLabel("${titles[selected]} content")
                }
            }
            DemoRow {
                JButton("◀ focus", { moveFocus(-1) })
                JButton("focus ▶", { moveFocus(1) })
                JButton("SPACE", { selected = focused })
                JCheckBox("Selection follows focus", follows, { follows = it })
            }
            HintText("Arrow keys move the focus ring; Space selects the focused tab. Enabling follow-focus makes both move together.")
        }
        OutputBox("focused = ${titles[focused]} · selected = ${titles[selected]}")
    }
}

// ---------------------------------------------------------------------------
// 31. TabbedPaneUseBasicArrows
// ---------------------------------------------------------------------------

@Composable
fun TabbedPaneUseBasicArrowsTip() {
    var basicArrows by remember { mutableStateOf(true) }
    var offset by remember { mutableIntStateOf(0) }
    var selected by remember { mutableIntStateOf(0) }
    val titles = remember { (0 until 20).map { "title$it" } }
    val look = LocalSwingLookAndFeel.current
    val window = titles.drop(offset).take(4)
    val leftGlyph = if (basicArrows) "<" else "◀"
    val rightGlyph = if (basicArrows) ">" else "▶"
    fun move(delta: Int) {
        offset = (offset + delta).coerceIn(0, titles.size - 4)
        selected = selected.coerceIn(offset, offset + 3)
    }
    ScrollableExample {
        DemoSection("TabbedPane.useBasicArrows") {
            Row(Modifier.fillMaxWidth().background(look.colors.tabBackground), verticalAlignment = Alignment.Bottom) {
                G21AnimatedArrow(leftGlyph, { move(-1) }, enabled = offset > 0)
                window.forEachIndexed { slot, title ->
                    val index = offset + slot
                    val active = index == selected
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(look.metrics.tabHeight + 8.dp)
                            .background(if (active) look.colors.tabSelectedBackground else Color.Transparent)
                            .clickable { selected = index }
                            .padding(horizontal = 4.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        JLabel(title, color = if (active) look.colors.tabSelectedForeground else look.colors.foreground, maxLines = 1)
                    }
                }
                G21AnimatedArrow(rightGlyph, { move(1) }, enabled = offset < titles.size - 4)
            }
            JPanel(Modifier.fillMaxWidth().height(85.dp)) {
                Box(Modifier.fillMaxSize().padding(10.dp)) {
                    JLabel("label${titles[selected].removePrefix("title")} content")
                }
            }
            DemoRow {
                JCheckBox("TabbedPane.useBasicArrows = $basicArrows", basicArrows, { basicArrows = it })
            }
            HintText("Basic arrows use simple text glyphs instead of the look-and-feel's triangular scroll buttons.")
        }
        OutputBox("${titles.size} tabs · arrow style: ${if (basicArrows) "basic" else "triangle"}")
    }
}

// ---------------------------------------------------------------------------
// 32. TabbedPaneWithButton
// ---------------------------------------------------------------------------

@Composable
fun TabbedPaneWithButtonTip() {
    var titles by remember { mutableStateOf(listOf("title1", "title2", "title3")) }
    var selected by remember { mutableIntStateOf(0) }
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("Overlay button in the tab area") {
            Row(
                modifier = Modifier.fillMaxWidth().background(look.colors.tabBackground).padding(2.dp),
                verticalAlignment = Alignment.Bottom,
            ) {
                titles.forEachIndexed { index, title ->
                    val active = index == selected
                    Box(
                        modifier = Modifier
                            .height(look.metrics.tabHeight + 8.dp)
                            .background(if (active) look.colors.tabSelectedBackground else Color.Transparent)
                            .clickable { selected = index }
                            .padding(horizontal = 10.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        JLabel(title, color = if (active) look.colors.tabSelectedForeground else look.colors.foreground)
                    }
                }
                Spacer(Modifier.weight(1f))
                JButton("+", {
                    titles = titles + "title${titles.size + 1}"
                    selected = titles.lastIndex
                }, minWidth = 32.dp)
            }
            JPanel(Modifier.fillMaxWidth().height(95.dp)) {
                Box(Modifier.fillMaxSize().padding(10.dp)) {
                    titles.getOrNull(selected)?.let { JLabel("$it content") }
                }
            }
            DemoRow {
                JButton("removeAll", {
                    titles = emptyList()
                    selected = -1
                })
            }
            HintText("The new-tab button is overlaid on the tab area and is padded clear of the last tab.")
        }
        OutputBox("${titles.size} tab(s) · selected ${titles.getOrNull(selected) ?: "none"}")
    }
}

// ---------------------------------------------------------------------------
// 33. TabbedPaneWithCheckBox
// ---------------------------------------------------------------------------

@Composable
fun TabbedPaneWithCheckBoxTip() {
    var details by remember { mutableStateOf(false) }
    var selected by remember { mutableIntStateOf(0) }
    val titles = if (details) listOf("Quick Preferences", "Preferences") else listOf("Quick Preferences")
    ScrollableExample {
        DemoSection("Check box adds a tab") {
            DemoRow {
                JCheckBox("Details", details, {
                    details = it
                    selected = if (it) 1 else 0
                })
            }
            JTabbedPane(
                tabs = titles.map { title ->
                    JTab(
                        title = title,
                        content = {
                            JLabel(
                                if (title == "Preferences") "Preferences panel" else "Quick preferences panel",
                                Modifier.fillMaxSize().padding(12.dp),
                            )
                        },
                    )
                },
                selectedIndex = selected.coerceIn(0, titles.lastIndex),
                onSelectedIndexChange = { selected = it },
                modifier = Modifier.fillMaxWidth().height(130.dp),
            )
            HintText("Ticking Details adds the Preferences tab and selects it; clearing the box removes that tab again.")
        }
        OutputBox("${titles.size} tab(s) · ${titles[selected]}")
    }
}

// ---------------------------------------------------------------------------
// 34. TabbedPaneWithText
// ---------------------------------------------------------------------------

@Composable
fun TabbedPaneWithTextTip() {
    var selected by remember { mutableIntStateOf(0) }
    val titles = listOf("title1", "title2")
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("Text painted in the tab area") {
            Row(
                modifier = Modifier.fillMaxWidth().background(look.colors.tabBackground),
                verticalAlignment = Alignment.Bottom,
            ) {
                titles.forEachIndexed { index, title ->
                    val active = index == selected
                    Box(
                        modifier = Modifier
                            .height(look.metrics.tabHeight + 8.dp)
                            .background(if (active) look.colors.tabSelectedBackground else Color.Transparent)
                            .clickable { selected = index }
                            .padding(horizontal = 10.dp),
                        contentAlignment = Alignment.Center,
                    ) {
                        JLabel(title, color = if (active) look.colors.tabSelectedForeground else look.colors.foreground)
                    }
                }
                Spacer(Modifier.weight(1f))
                JLabel(
                    "<--1234567890",
                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
                    color = look.colors.disabledForeground,
                    maxLines = 1,
                )
            }
            JPanel(Modifier.fillMaxWidth().height(95.dp)) {
                Box(Modifier.fillMaxSize().padding(10.dp)) {
                    JLabel("${titles[selected]} content")
                }
            }
            HintText("Custom painting writes the hint string after the last tab, or at the right edge when there is room.")
        }
        OutputBox("Tab area text: <--1234567890")
    }
}

// ---------------------------------------------------------------------------
// 35. TableBackground
// ---------------------------------------------------------------------------

@Composable
fun TableBackgroundTip() {
    val look = LocalSwingLookAndFeel.current
    val palette = listOf(
        "white" to Color.White,
        "lemon" to Color(0xFFFFF9C4),
        "mint" to Color(0xFFE0F2E9),
        "grey" to Color(0xFFECEFF1),
    )
    var colorIndex by remember { mutableIntStateOf(1) }
    var opaque by remember { mutableStateOf(true) }
    val chosen = palette[colorIndex].second
    val columns = remember {
        listOf(
            JTableColumn("String", width = 90.dp),
            JTableColumn("Integer", width = 80.dp),
            JTableColumn("Boolean", width = 80.dp),
        )
    }
    val rows = remember {
        listOf(
            listOf("aaa", "12", "true"),
            listOf("bbb", "5", "false"),
            listOf("CCC", "92", "true"),
            listOf("DDD", "0", "false"),
        )
    }
    var selected by remember { mutableStateOf<Int?>(0) }
    ScrollableExample {
        DemoSection("Viewport background") {
            JScrollPane(Modifier.fillMaxWidth().height(170.dp), border = null) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(if (opaque) chosen else look.colors.fieldBackground)
                        .padding(8.dp),
                ) {
                    JTable(
                        columns = columns,
                        rows = rows,
                        modifier = Modifier.fillMaxSize(),
                        selectedRow = selected,
                        onSelectedRowChange = { selected = it },
                    )
                }
            }
            DemoRow {
                JCheckBox("viewport setOpaque", opaque, { opaque = it })
                palette.forEachIndexed { index, entry ->
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .background(entry.second)
                            .border(2.dp, if (index == colorIndex) look.colors.focusColor else look.colors.border)
                            .clickable { colorIndex = index },
                    )
                }
                JLabel(palette[colorIndex].first)
            }
            HintText("The viewport colour shows through around the table; clearing setOpaque hides it behind the table background.")
        }
        OutputBox("viewport background = ${palette[colorIndex].first} (${chosen.toHexRgb()}), opaque = $opaque")
    }
}

// ---------------------------------------------------------------------------
// 36. TableCellBorderHoverEffects
// ---------------------------------------------------------------------------

@Composable
private fun G21DayCell(
    day: Int?,
    isSunday: Boolean,
    isSaturday: Boolean,
) {
    val look = LocalSwingLookAndFeel.current
    val interaction = remember { MutableInteractionSource() }
    val hovered by interaction.collectIsHoveredAsState()
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(30.dp)
            .hoverable(interaction)
            .background(if (hovered && day != null) look.colors.selectionBackground.copy(alpha = 0.25f) else Color.Transparent)
            .border(1.dp, if (hovered && day != null) look.colors.accent else Color.Transparent),
        contentAlignment = Alignment.Center,
    ) {
        if (day != null) {
            JLabel(
                "$day",
                color = when {
                    isSunday -> look.colors.error
                    isSaturday -> look.colors.info
                    else -> look.colors.foreground
                },
                maxLines = 1,
            )
        }
    }
}

@Composable
fun TableCellBorderHoverEffectsTip() {
    var monthIndex by remember { mutableIntStateOf(0) }
    val month = g21MonthNames[((monthIndex % 12) + 12) % 12]
    val start = (((monthIndex * 2) % 7) + 7) % 7
    val dayCount = 30
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("Calendar cell hover") {
            DemoRow {
                JButton("<", { monthIndex -= 1 }, minWidth = 34.dp)
                Spacer(Modifier.weight(1f))
                JLabel("2026 / ${month}", fontSize = 15.sp)
                Spacer(Modifier.weight(1f))
                JButton(">", { monthIndex += 1 }, minWidth = 34.dp)
            }
            Row(Modifier.fillMaxWidth().background(look.colors.tableHeaderBackground)) {
                listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri", "Sat").forEachIndexed { index, name ->
                    Box(Modifier.weight(1f).padding(vertical = 3.dp), contentAlignment = Alignment.Center) {
                        JLabel(
                            name,
                            color = when (index) {
                                0 -> look.colors.error
                                6 -> look.colors.info
                                else -> look.colors.tableHeaderForeground
                            },
                        )
                    }
                }
            }
            Column(Modifier.fillMaxWidth().border(1.dp, look.colors.tableGrid)) {
                repeat(6) { row ->
                    Row(Modifier.fillMaxWidth()) {
                        repeat(7) { column ->
                            val day = row * 7 + column - start + 1
                            Box(Modifier.weight(1f)) {
                                G21DayCell(
                                    day = if (day in 1..dayCount) day else null,
                                    isSunday = column == 0,
                                    isSaturday = column == 6,
                                )
                            }
                        }
                    }
                }
            }
            HintText("Pointing at a day paints a spotlight border; Sunday and Saturday keep their holiday colours.")
        }
        OutputBox("2026 / $month · ${dayCount} days displayed")
    }
}

// ---------------------------------------------------------------------------
// 37. TableCellExpandCollapseOnClick
// ---------------------------------------------------------------------------

private data class G21ExpandRow(
    val label: String,
    val description: String,
    val expanded: Boolean = false,
)

@Composable
fun TableCellExpandCollapseOnClickTip() {
    var rows by remember {
        mutableStateOf(
            listOf(
                G21ExpandRow("aaa", "0000\n1\n2\n3\n4\n5\n6\n7\n8\n9\n10"),
                G21ExpandRow("bbb", "1111111"),
                G21ExpandRow("ccc", "2222222222222\n1\n2\n3"),
            ),
        )
    }
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("Click a row header to expand") {
            Row(Modifier.fillMaxWidth().background(look.colors.tableHeaderBackground)) {
                Box(Modifier.width(140.dp).padding(6.dp)) { JLabel("RowHeader") }
                Box(Modifier.weight(1f).padding(6.dp)) { JLabel("Description") }
            }
            Column(Modifier.fillMaxWidth().border(1.dp, look.colors.tableGrid)) {
                rows.forEach { row ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(if (row.expanded) look.colors.selectionBackground.copy(alpha = 0.12f) else Color.Transparent),
                        verticalAlignment = Alignment.Top,
                    ) {
                        Row(
                            modifier = Modifier
                                .width(140.dp)
                                .clickable {
                                    rows = rows.map {
                                        if (it.label == row.label) it.copy(expanded = !it.expanded) else it
                                    }
                                }
                                .padding(6.dp),
                            horizontalArrangement = Arrangement.spacedBy(4.dp),
                        ) {
                            JLabel(if (row.expanded) "▾" else "▸")
                            JLabel(row.label)
                        }
                        Box(Modifier.weight(1f).padding(6.dp)) {
                            JLabel(
                                text = if (row.expanded) row.description else row.description.lineSequence().first(),
                                maxLines = if (row.expanded) Int.MAX_VALUE else 1,
                            )
                        }
                    }
                    Box(Modifier.fillMaxWidth().height(1.dp).background(look.colors.tableGrid))
                }
            }
            DemoRow {
                JButton("expand all", { rows = rows.map { it.copy(expanded = true) } })
                JButton("collapse all", { rows = rows.map { it.copy(expanded = false) } })
            }
            HintText("Clicking the RowHeader cell toggles the row height so the full description becomes visible.")
        }
        OutputBox("expanded: ${rows.filter { it.expanded }.joinToString { it.label }.ifEmpty { "none" }}")
    }
}

// ---------------------------------------------------------------------------
// 38. TableCellHtmlHighlighter
// ---------------------------------------------------------------------------

@Composable
private fun G21HighlightedText(
    text: String,
    regex: Regex?,
    modifier: Modifier = Modifier,
) {
    val look = LocalSwingLookAndFeel.current
    val highlightColor = look.colors.warning.copy(alpha = 0.55f)
    val annotated = remember(text, regex, highlightColor) {
        buildAnnotatedString {
            if (regex == null) {
                append(text)
            } else {
                var last = 0
                regex.findAll(text).forEach { match ->
                    if (match.range.first >= last) {
                        append(text.substring(last, match.range.first))
                        withStyle(SpanStyle(background = highlightColor, color = look.colors.fieldForeground)) {
                            append(match.value)
                        }
                        last = match.range.last + 1
                    }
                }
                append(text.substring(last))
            }
        }
    }
    BasicText(
        text = annotated,
        modifier = modifier,
        style = TextStyle(
            fontFamily = FontFamily.Monospace,
            fontSize = 12.sp,
            color = look.colors.fieldForeground,
        ),
        maxLines = 2,
    )
}

@Composable
fun TableCellHtmlHighlighterTip() {
    val look = LocalSwingLookAndFeel.current
    var pattern by remember { mutableStateOf("ab+") }
    val allRows = remember {
        listOf(
            listOf("aaa", "bb aa cc"),
            listOf("bbb", "def"),
            listOf("ccc bbb aaa bbb aae abe", "xxx"),
            listOf("ddd aaa bbb bbb", "cc bb aa"),
            listOf("cc cc bb bb aaa bb bb e", "xxx"),
            listOf("ddd aaa b bb bb", "cc bb aa"),
        )
    }
    val regex = remember(pattern) {
        if (pattern.isBlank()) null else runCatching { Regex(pattern) }.getOrNull()
    }
    val invalid = pattern.isNotBlank() && regex == null
    val matched = if (pattern.isBlank() || regex == null) allRows
    else allRows.filter { row -> row.any { regex.containsMatchIn(it) } }
    ScrollableExample {
        DemoSection("Search and highlight") {
            LabeledRow("regex pattern") {
                JTextField(pattern, { pattern = it }, Modifier.width(180.dp), placeholder = "regex")
            }
            Row(Modifier.fillMaxWidth().background(look.colors.tableHeaderBackground)) {
                listOf("A", "B").forEachIndexed { index, title ->
                    Box(Modifier.weight(if (index == 0) 1.6f else 1f).padding(6.dp)) { JLabel(title) }
                }
            }
            Column(Modifier.fillMaxWidth().border(1.dp, look.colors.tableGrid)) {
                matched.forEachIndexed { index, row ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(if (index % 2 == 0) look.colors.fieldBackground else look.colors.alternateRowBackground)
                            .padding(vertical = 2.dp),
                    ) {
                        row.forEachIndexed { column, cell ->
                            Box(Modifier.weight(if (column == 0) 1.6f else 1f).padding(6.dp)) {
                                G21HighlightedText(cell, regex)
                            }
                        }
                    }
                }
            }
            DemoRow {
                JButton("ab+", { pattern = "ab+" })
                JButton("bb", { pattern = "bb" })
                JButton("clear", { pattern = "" })
            }
            HintText(
                if (invalid) "Invalid regular expression keeps every row visible."
                else "Matching text gets an HTML-style background highlight; non-matching rows are filtered out.",
            )
        }
        OutputBox("pattern = \"$pattern\" · ${matched.size} of ${allRows.size} rows")
    }
}

// ---------------------------------------------------------------------------
// 39. TableCellOfIndeterminateProgressBar
// ---------------------------------------------------------------------------

private data class G21ProgressRow(
    val id: Int,
    val name: String,
    val running: Boolean,
    val value: Int,
)

@Composable
fun TableCellOfIndeterminateProgressBarTip() {
    var rows by remember {
        mutableStateOf(listOf(G21ProgressRow(0, "Name 1", running = false, value = 100)))
    }
    var nextId by remember { mutableIntStateOf(1) }
    val look = LocalSwingLookAndFeel.current
    ScrollableExample {
        DemoSection("Indeterminate progress column") {
            Row(Modifier.fillMaxWidth().background(look.colors.tableHeaderBackground)) {
                Box(Modifier.width(44.dp).padding(6.dp)) { JLabel("No") }
                Box(Modifier.width(120.dp).padding(6.dp)) { JLabel("Name") }
                Box(Modifier.weight(1f).padding(6.dp)) { JLabel("Progress") }
                Box(Modifier.width(60.dp).padding(6.dp)) { JLabel("") }
            }
            Column(Modifier.fillMaxWidth().border(1.dp, look.colors.tableGrid)) {
                rows.forEach { row ->
                    Row(Modifier.fillMaxWidth().padding(4.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.width(44.dp).padding(horizontal = 4.dp)) { JLabel("${row.id}") }
                        Box(Modifier.width(120.dp).padding(horizontal = 4.dp)) { JLabel(row.name) }
                        Box(Modifier.weight(1f)) {
                            JProgressBar(
                                value = row.value,
                                modifier = Modifier.width(150.dp).height(14.dp),
                                indeterminate = row.running,
                                stringPainted = true,
                                string = if (row.running) "working…" else "${row.value}%",
                            )
                        }
                        JButton(
                            "done",
                            {
                                rows = rows.map {
                                    if (it.id == row.id) it.copy(running = false, value = 100) else it
                                }
                            },
                            minWidth = 56.dp,
                            enabled = row.running,
                        )
                    }
                }
            }
            DemoRow {
                JButton("add", {
                    rows = rows + G21ProgressRow(nextId, "example", running = true, value = 0)
                    nextId += 1
                })
                JButton("finish all", {
                    rows = rows.map { it.copy(running = false, value = 100) }
                })
            }
            HintText("A running worker shows an indeterminate bar in its cell; finishing it paints the determinate value.")
        }
        OutputBox("${rows.count { it.running }} running job(s) · ${rows.size} row(s)")
    }
}

// ---------------------------------------------------------------------------
// 40. TableCellProgressBar
// ---------------------------------------------------------------------------

@Composable
fun TableCellProgressBarTip() {
    var rows by remember {
        mutableStateOf(listOf(G21ProgressRow(0, "Name 1", running = false, value = 100)))
    }
    var nextId by remember { mutableIntStateOf(1) }
    val look = LocalSwingLookAndFeel.current
    LaunchedEffect(Unit) {
        while (true) {
            delay(140)
            if (rows.any { it.running }) {
                rows = rows.map { row ->
                    if (row.running) {
                        val next = (row.value + 7).coerceAtMost(100)
                        row.copy(value = next, running = next < 100)
                    } else {
                        row
                    }
                }
            }
        }
    }
    ScrollableExample {
        DemoSection("Determinate progress column") {
            Row(Modifier.fillMaxWidth().background(look.colors.tableHeaderBackground)) {
                Box(Modifier.width(44.dp).padding(6.dp)) { JLabel("No") }
                Box(Modifier.width(120.dp).padding(6.dp)) { JLabel("Name") }
                Box(Modifier.weight(1f).padding(6.dp)) { JLabel("Progress") }
            }
            Column(Modifier.fillMaxWidth().border(1.dp, look.colors.tableGrid)) {
                rows.forEach { row ->
                    Row(Modifier.fillMaxWidth().padding(4.dp), verticalAlignment = Alignment.CenterVertically) {
                        Box(Modifier.width(44.dp).padding(horizontal = 4.dp)) { JLabel("${row.id}") }
                        Box(Modifier.width(120.dp).padding(horizontal = 4.dp)) { JLabel(row.name) }
                        Box(Modifier.weight(1f)) {
                            JProgressBar(
                                value = row.value,
                                modifier = Modifier.width(190.dp).height(14.dp),
                                stringPainted = true,
                                string = if (row.running) "${row.value}%" else "${row.value}% done",
                            )
                        }
                    }
                }
            }
            DemoRow {
                JButton("add", {
                    rows = rows + G21ProgressRow(nextId, "example", running = true, value = 0)
                    nextId += 1
                })
                JButton("reset", {
                    rows = listOf(G21ProgressRow(0, "Name 1", running = false, value = 100))
                    nextId = 1
                })
            }
            HintText("Each worker reports progress into its table cell; the progress bar advances until the value reaches 100.")
        }
        OutputBox("${rows.count { it.running }} running · ${rows.size} row(s)")
    }
}
