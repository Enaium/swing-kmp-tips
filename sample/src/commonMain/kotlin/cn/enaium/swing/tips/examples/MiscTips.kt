package cn.enaium.swing.tips.examples

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cn.enaium.swing.components.JComboBox
import cn.enaium.swing.components.JLabel
import cn.enaium.swing.theme.LocalSwingLookAndFeel
import cn.enaium.swing.tips.gallery.DemoRow
import cn.enaium.swing.tips.gallery.DemoSection
import cn.enaium.swing.tips.gallery.HintText
import cn.enaium.swing.tips.gallery.OutputBox
import cn.enaium.swing.tips.gallery.ScrollableExample

@Composable
fun LocaleTip() {
    var index by remember { mutableIntStateOf(0) }
    val locales = listOf(
        "en-US" to ("1,234.56" to "November 29, 2026"),
        "de-DE" to ("1.234,56" to "29. November 2026"),
        "ja-JP" to ("1,234.56" to "2026年11月29日"),
        "fr-FR" to ("1 234,56" to "29 novembre 2026"),
    )
    ScrollableExample {
        DemoSection("Locale-sensitive display") {
            JComboBox(
                items = locales.map { it.first },
                selectedIndex = index,
                onSelectedIndexChange = { index = it },
                modifier = Modifier.width(160.dp),
            )
            Column(verticalArrangement = androidx.compose.foundation.layout.Arrangement.spacedBy(6.dp)) {
                JLabel("Number: ${locales[index].second.first}")
                JLabel("Date: ${locales[index].second.second}")
            }
            HintText("The samples show how number separators and date text vary by locale.")
        }
    }
}

@Composable
fun UnicodeBlockTip() {
    var index by remember { mutableIntStateOf(0) }
    val blocks = listOf(
        "Basic Latin" to "A B C a b c 0 1 2",
        "Greek" to "α β γ δ ε ζ η θ",
        "Cyrillic" to "А Б В Г Д Е Ж З",
        "Hiragana" to "あ い う え お か き く",
        "Symbols" to "✓ ★ ♥ ☀ ☁ ⚙ ⚡ ✎",
    )
    ScrollableExample {
        DemoSection("Unicode blocks") {
            JComboBox(
                items = blocks.map { it.first },
                selectedIndex = index,
                onSelectedIndexChange = { index = it },
                modifier = Modifier.width(180.dp),
            )
            JLabel(blocks[index].second, fontSize = 24.sp)
            HintText("Characters from several Unicode blocks rendered by the host font.")
        }
        OutputBox(blocks[index].second)
    }
}

@Composable
fun ScreenResolutionTip() {
    val density = LocalDensity.current
    val windowSize = LocalWindowInfo.current.containerSize
    BoxWithConstraints {
        val availableWidth = maxWidth
        val availableHeight = maxHeight
        val widthPx = with(density) { availableWidth.toPx() }.toInt()
        val heightPx = with(density) { availableHeight.toPx() }.toInt()
        ScrollableExample {
            DemoSection("Screen resolution") {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .height(130.dp)
                        .background(LocalSwingLookAndFeel.current.colors.fieldBackground),
                    contentAlignment = Alignment.Center,
                ) {
                    JLabel("Available size: ${availableWidth.value.toInt()} × ${availableHeight.value.toInt()} dp", fontSize = 14.sp)
                }
                DemoRow {
                    JLabel("Panel pixels: $widthPx × $heightPx")
                    JLabel("Density: ${density.density}")
                }
                JLabel("Window pixels: ${windowSize.width} × ${windowSize.height}")
                HintText("Density converts the available panel size from dp to pixels. Resize the window to compare the two sizes.")
            }
        }
    }
}
