# Swing KMP Tips

Swing KMP Tips is a searchable gallery of 1,212 interactive examples adapted from *Java Swing Tips*. Use it to try a specific interaction, such as filtering a table or synchronizing two scroll panes, and find the Kotlin example that implements it. The gallery runs on desktop, Android, iOS and the web. [Kotlin examples](sample/src/commonMain/kotlin/cn/enaium/swing/tips/examples) · [Original Java examples](https://github.com/aterai/java-swing-tips/tree/588d0d2be28b6dda44019ff715fee026bfb17675/examples)

## Find and use a tip

1. Browse by component family or type a name or phrase into **Filter tips**. The filter searches titles and descriptions.
2. Select a result to open its controls. The page shows the original Java source path below the description. Use the toolbar arrows to move through the filtered results, or the **View** menu to jump to the first or last match.
3. On a narrow screen, use **Examples** to open the navigator. Select a tip to open it, or choose **Back to tip** to return to the one you were using.

Use the toolbar’s theme selector to compare the same example in Metal, a macOS, Windows or GTK style, or one of the 52 FlatLaf themes. The gallery opens in Metal.

## Examples to try

| Search for | What to try |
| --- | --- |
| `RowFilter` | Select **Charlie**, then type `har` in **Filter rows**. Charlie stays selected when it becomes the only visible row. |
| `CommonParentTreePath` | Select two tree nodes with Ctrl-click or Shift-click. The result shows the part of the path they share. |
| `SynchronizedScroll` | Scroll either pane horizontally or vertically. The other pane moves by the same fraction of its own scroll range. |
| `YesLastOptionPane` | Open both input dialogs. Compare the position of **OK**, enter a value and see which result the dialog returns. |
| `ColorChooserRgbaHexCode` | Enter `#33669980`, then move the alpha slider. The hex value and the color preview update together. |

To compare a port with its original, start with `RowFilterTip` and its Java counterpart. [RowFilter in Kotlin](sample/src/commonMain/kotlin/cn/enaium/swing/tips/examples/TableAdvancedTips.kt) · [RowFilter in Java](https://github.com/aterai/java-swing-tips/blob/588d0d2be28b6dda44019ff715fee026bfb17675/examples/RowFilter/src/java/example/MainPanel.java)

The original *Java Swing Tips* examples are by aterai and are licensed under the MIT License. [Third-party notices](THIRD_PARTY_NOTICES.md)
