package com.boldblot.backgammonplyground

import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.boldblot.backgammonplyground.ui.shell.ShellState
import java.awt.datatransfer.DataFlavor
import java.awt.dnd.DnDConstants
import java.awt.dnd.DropTarget
import java.awt.dnd.DropTargetAdapter
import java.awt.dnd.DropTargetDragEvent
import java.awt.dnd.DropTargetDropEvent
import java.awt.dnd.DropTargetEvent
import java.io.File

/**
 * Match and position files dropped on [window] are imported, with a border round the window while files are over it.
 * Composed last in the window's content, so that the border is on top.
 */
@Composable
fun FileDrop(window: java.awt.Window, shell: ShellState) {
    var over by remember { mutableStateOf(false) }
    DisposableEffect(window) {
        val target = DropTarget(window, DnDConstants.ACTION_COPY, object : DropTargetAdapter() {
            override fun dragEnter(e: DropTargetDragEvent) { over = e.isDataFlavorSupported(DataFlavor.javaFileListFlavor) }
            override fun dragExit(e: DropTargetEvent) { over = false }
            override fun drop(e: DropTargetDropEvent) {
                over = false
                e.acceptDrop(DnDConstants.ACTION_COPY)
                val files = runCatching { (e.transferable.getTransferData(DataFlavor.javaFileListFlavor) as List<*>).filterIsInstance<File>() }.getOrNull()
                e.dropComplete(files != null)
                val (real, others) = files.orEmpty().partition { it.isFile }
                if (real.isNotEmpty()) shell.app.openFiles(real)
                others.forEach { shell.app.openArgument(it.path) }
                window.toFront()
                window.requestFocus()
            }
        })
        onDispose { target.component?.dropTarget = null }
    }
    if (over) Box(Modifier.fillMaxSize().border(4.dp, MaterialTheme.colorScheme.primary))
}
