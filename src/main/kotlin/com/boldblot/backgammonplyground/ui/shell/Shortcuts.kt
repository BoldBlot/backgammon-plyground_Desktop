package com.boldblot.backgammonplyground.ui.shell

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.boldblot.backgammonplyground.KeyActions
import com.boldblot.backgammonplyground.ui.components.desktopVerticalScroll
import com.boldblot.backgammonplyground.ui.controls.AlertDialog
import com.boldblot.backgammonplyground.ui.controls.TextButton
import com.boldblot.backgammonplyground.ui.game.GameViewModel

/**
 * The shortcuts of the view on show ([viewKeys], those its own handler takes, then its commands), and the general ones
 * ([commands] that are not the view's, and a few keys with no menu item). A key is listed once, as the view takes it.
 */
fun shortcutLists(viewKeys: List<Pair<String, String>>, commands: List<AppCommand>): Pair<List<Pair<String, String>>, List<Pair<String, String>>> {
    val taken = viewKeys.flatMapTo(HashSet()) { it.first.split(", ") }
    val usable = commands.filter { it.enabled && it.keys != null && it.keys.split(", ").none(taken::contains) }
    val view = viewKeys + usable.filter { it.ofView }.map { it.keys!! to it.name }
    val general = usable.filterNot { it.ofView }.map { it.keys!! to it.name } +
        listOfNotNull(("Ctrl+Shift+Tab" to "Previous tab").takeIf { commands.any { it.keys == "Ctrl+Tab" && it.enabled } }, "Esc" to "Cancel, or go back")
    return view to general
}

/** Ctrl+/: the shortcuts that work now. */
@Composable
fun ShortcutsDialog(shell: ShellState, gameVm: GameViewModel, onFullScreen: () -> Unit, onQuit: () -> Unit) {
    val commands = rememberAppCommands(shell, gameVm, onFullScreen, onQuit)
    val viewKeys = remember { KeyActions.help() }
    val (view, general) = shortcutLists(viewKeys, commands)
    val close = { shell.shortcutsOpen = false }
    AlertDialog(
        onDismissRequest = close, maxWidth = 840.dp,
        title = { Text("Shortcuts") },
        text = {
            BoxWithConstraints {
                val two = maxWidth >= 640.dp && view.isNotEmpty()
                Column(Modifier.desktopVerticalScroll().padding(end = 12.dp)) {
                    if (two) Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                        ShortcutList("In this view", view, Modifier.weight(1f))
                        ShortcutList("Everywhere", general, Modifier.weight(1f))
                    } else {
                        if (view.isNotEmpty()) ShortcutList("In this view", view, Modifier.fillMaxWidth().padding(bottom = 12.dp))
                        ShortcutList("Everywhere", general, Modifier.fillMaxWidth())
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = close) { Text("Close") } },
    )
}

@Composable
private fun ShortcutList(title: String, keys: List<Pair<String, String>>, modifier: Modifier) {
    Column(modifier) {
        Text(title, style = MaterialTheme.typography.titleSmall, modifier = Modifier.padding(bottom = 4.dp))
        for ((key, what) in keys) {
            Row(Modifier.fillMaxWidth().padding(vertical = 2.dp)) {
                Text(key, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.width(170.dp).padding(end = 8.dp))
                Text(what, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
            }
        }
    }
}
