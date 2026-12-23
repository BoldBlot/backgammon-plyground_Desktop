package com.boldblot.backgammonplyground

import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.border
import androidx.compose.foundation.draganddrop.dragAndDropTarget
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.ExperimentalComposeUiApi
import androidx.compose.ui.Modifier
import androidx.compose.ui.draganddrop.DragAndDropEvent
import androidx.compose.ui.draganddrop.DragAndDropTarget
import androidx.compose.ui.draganddrop.awtTransferable
import androidx.compose.ui.unit.dp
import com.boldblot.backgammonplyground.ui.shell.ShellState
import java.awt.datatransfer.DataFlavor
import java.io.File

/**
 * Match and position files dropped on [window] are imported, with a border round the window while files are over it.
 * Composed last in the window's content, so that the border is on top. The target is Compose's own: it covers the window's content with
 * a drop target of its own, and an AWT one on the window itself never hears of a drop.
 */
@OptIn(ExperimentalFoundationApi::class, ExperimentalComposeUiApi::class)
@Composable
fun FileDrop(window: java.awt.Window, shell: ShellState) {
    var over by remember { mutableStateOf(false) }
    val target = remember(window, shell) {
        object : DragAndDropTarget {
            override fun onEntered(event: DragAndDropEvent) { over = true }
            override fun onExited(event: DragAndDropEvent) { over = false }
            override fun onEnded(event: DragAndDropEvent) { over = false }
            override fun onDrop(event: DragAndDropEvent): Boolean {
                over = false
                val files = runCatching { (event.awtTransferable.getTransferData(DataFlavor.javaFileListFlavor) as List<*>).filterIsInstance<File>() }
                    .onFailure { AppLog.w("Files dropped could not be read: $it") }.getOrNull() ?: return false
                val (real, others) = files.partition { it.isFile }
                if (real.isNotEmpty()) shell.app.openFiles(real)
                others.forEach { shell.app.openArgument(it.path) }
                window.toFront()
                window.requestFocus()
                return true
            }
        }
    }
    Box(
        Modifier.fillMaxSize().dragAndDropTarget({ runCatching { it.awtTransferable.isDataFlavorSupported(DataFlavor.javaFileListFlavor) }.getOrDefault(false) }, target)
            .then(if (over) Modifier.border(4.dp, MaterialTheme.colorScheme.primary) else Modifier),
    )
}
