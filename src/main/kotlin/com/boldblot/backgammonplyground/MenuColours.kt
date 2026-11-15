package com.boldblot.backgammonplyground

import javax.swing.JFrame
import javax.swing.SwingUtilities
import javax.swing.UIManager
import javax.swing.plaf.ColorUIResource

/**
 * The menu bar is Swing's. Compose would switch Swing to the system's look (on Cinnamon or GNOME the GTK one), which
 * draws menus from the desktop theme: dark or light whatever the app shows, and with unavailable items looking like
 * the rest in some themes. So Main keeps Java's own look (skiko.rendering.laf.global = false), and this colours its
 * menus as the app's theme: light or dark, with unavailable items plainly grey.
 */
object MenuColours {
    private val keys = listOf("Menu", "MenuItem", "CheckBoxMenuItem", "RadioButtonMenuItem")

    fun apply(dark: Boolean) {
        val bg = if (dark) 0x232428 else 0xF2F2F2
        val fg = if (dark) 0xE6E6E6 else 0x1A1A1A
        val off = if (dark) 0x6E7177 else 0xA8A8A8
        val selBg = if (dark) 0x3A3E45 else 0xD5DBE5
        val accel = if (dark) 0x9AA4B5 else 0x5A6B85
        fun put(key: String, rgb: Int) = UIManager.put(key, ColorUIResource(rgb))
        put("MenuBar.background", bg)
        put("MenuBar.foreground", fg)
        put("MenuBar.borderColor", if (dark) 0x3A3E45 else 0xD0D0D0)
        put("PopupMenu.background", bg)
        put("PopupMenu.foreground", fg)
        put("Separator.foreground", if (dark) 0x45484E else 0xC8C8C8)
        put("Separator.background", bg)
        for (k in keys) {
            put("$k.background", bg)
            put("$k.foreground", fg)
            put("$k.disabledForeground", off)
            put("$k.selectionBackground", selBg)
            put("$k.selectionForeground", fg)
            put("$k.acceleratorForeground", accel)
            put("$k.acceleratorSelectionForeground", accel)
        }
        // Menus made before the change take the new colours too.
        SwingUtilities.invokeLater {
            for (w in java.awt.Window.getWindows()) (w as? JFrame)?.jMenuBar?.let { bar ->
                SwingUtilities.updateComponentTreeUI(bar)
                // A plain colour, not the look's own: Metal paints its gradient over the bar while the background is the default.
                bar.background = java.awt.Color(bg)
            }
        }
    }
}
