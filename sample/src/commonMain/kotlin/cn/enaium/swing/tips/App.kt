package cn.enaium.swing.tips

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import cn.enaium.swing.flatlaf.FlatLaf
import cn.enaium.swing.theme.InstalledSwingLookAndFeels
import cn.enaium.swing.theme.LocalSwingLookAndFeel
import cn.enaium.swing.theme.MetalLookAndFeel
import cn.enaium.swing.theme.SwingLookAndFeel
import cn.enaium.swing.theme.SwingTheme
import cn.enaium.swing.tips.gallery.TipsGalleryApp

/** Native Swing presets first, followed by every bundled FlatLaf theme. */
val GalleryThemes: List<SwingLookAndFeel> = InstalledSwingLookAndFeels + FlatLaf.themes

@Composable
fun App(onClose: (() -> Unit)? = null) {
    var lookAndFeel by remember { mutableStateOf(MetalLookAndFeel) }
    SwingTheme(lookAndFeel) {
        Box(
            Modifier
                .fillMaxSize()
                .background(LocalSwingLookAndFeel.current.colors.background)
                .safeDrawingPadding(),
        ) {
            TipsGalleryApp(
                onClose = onClose,
                lookAndFeel = lookAndFeel,
                themes = GalleryThemes,
                onLookAndFeelChange = { lookAndFeel = it },
            )
        }
    }
}
