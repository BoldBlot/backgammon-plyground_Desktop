package com.boldblot.backgammonplyground.ui.video

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.NavigateBefore
import androidx.compose.material.icons.automirrored.filled.NavigateNext
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asComposeImageBitmap
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.boldblot.backgammonplyground.FileDialogs
import com.boldblot.backgammonplyground.video.PlayerState
import com.boldblot.backgammonplyground.video.VideoPlayer
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import java.io.File

/** "1:02:03.4" (the hours only where there are some). */
fun timeText(ms: Long): String {
    val t = ms / 100
    val (h, m, s) = Triple(t / 36000, t / 600 % 60, t / 10 % 60)
    return (if (h > 0) "$h:${m.toString().padStart(2, '0')}" else "$m") + ":" + s.toString().padStart(2, '0') + "." + t % 10
}

private val SPEEDS = listOf(0.25, 0.5, 0.75, 1.0, 1.25, 1.5, 2.0, 3.0)
private fun speedText(v: Double) = if (v == v.toInt().toDouble()) "${v.toInt()}×" else "$v×"

/** The video and its controls: in the main window beside the board, or in a window of its own. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VideoPanel(session: VideoSession, undocked: Boolean, onUndock: () -> Unit, modifier: Modifier = Modifier) {
    val player = session.player
    val state = player?.state?.collectAsState()?.value ?: PlayerState()
    Column(modifier.padding(4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.weight(1f).fillMaxWidth().background(Color.Black), contentAlignment = Alignment.Center) {
            val problem = player?.unavailable ?: state.error
            when {
                problem != null -> Message(problem)
                player == null -> Message("No video yet. Add one or more files with the folder button below.")
                else -> Picture(session, player)
            }
        }
        val step = session.picked?.size?.takeIf { it < ColourPick.steps.size }
        val prompt = step?.let { "Click ${ColourPick.steps[it]} (${it + 1} of ${ColourPick.steps.size}). The palette button cancels." }
            ?: session.message
        // Two lines while picking, however long the step's text: the picture being clicked must not move.
        if (prompt != null) Text(
            prompt, style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(top = 4.dp), textAlign = TextAlign.Center,
            minLines = if (step != null) 2 else 1,
        )
        val time = if (state.file < 0) "" else "${timeText(state.ms)} / ${timeText(state.length)}" +
            (if (state.fileCount > 1) "  ·  file ${state.file + 1} of ${state.fileCount}" else "") + "  ·  ${state.fileName}"
        Text(time, style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 2.dp))
        FlowRow(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, itemVerticalAlignment = Alignment.CenterVertically) {
            val on = player != null
            Control(on, { session.onPreviousMove() }) { Icon(Icons.Default.SkipPrevious, "Previous move (Up)") }
            Control(on, { player?.step(false) }) { Icon(Icons.AutoMirrored.Filled.NavigateBefore, "One frame back (Left)") }
            TextButton(onClick = { player?.jump(-1000) }, enabled = on) { Text("−1 s") }
            Control(on, { player?.playPause() }) {
                Icon(if (state.paused) Icons.Default.PlayArrow else Icons.Default.Pause, if (state.paused) "Play (Space)" else "Pause (Space)")
            }
            TextButton(onClick = { player?.jump(1000) }, enabled = on) { Text("+1 s") }
            Control(on, { player?.step(true) }) { Icon(Icons.AutoMirrored.Filled.NavigateNext, "One frame on (Right)") }
            Control(on, { session.onNextMove() }) { Icon(Icons.Default.SkipNext, "Next move (Down)") }
            Box {
                var open by remember { mutableStateOf(false) }
                TextButton(onClick = { open = true }, enabled = on) { Text(speedText(state.speed)) }
                DropdownMenu(open, onDismissRequest = { open = false }) {
                    SPEEDS.forEach { v -> DropdownMenuItem(text = { Text(speedText(v)) }, onClick = { open = false; player?.setSpeed(v) }) }
                }
            }
            session.follow?.let { following -> FilterChip(selected = following, onClick = { session.follow = !following }, label = { Text("Follow video") }) }
            Control(true, { session.filesOpen = true }) { Icon(Icons.Default.Folder, "Video files") }
            Control(on, { session.message = null; session.picked = if (session.picked == null) emptyList() else null }) {
                Icon(Icons.Default.Palette, "Match the board's colours to the video")
            }
            if (undocked) TextButton(onClick = onUndock) { Text("Dock") }
            else Control(true, onUndock) { Icon(Icons.AutoMirrored.Filled.OpenInNew, "Undock into its own window") }
        }
    }
    if (session.filesOpen) FilesDialog(session) { session.filesOpen = false }
    // Docking and undocking take the panel away with the dialog still open.
    DisposableEffect(session) { onDispose { session.filesOpen = false } }

    // A message has been read after a while; the room goes back to the picture.
    LaunchedEffect(session.message) {
        if (session.message != null) {
            delay(8000)
            session.message = null
        }
    }

    // The fifth colour picked: the design is made and put in use.
    LaunchedEffect(session.picked) {
        val picked = session.picked?.takeIf { it.size == ColourPick.steps.size } ?: return@LaunchedEffect
        val board = ColourPick.board(picked)
        val fits = ColourPick.apply(session.app.settings.settings.first(), board) != null
        if (fits) session.app.settings.update { ColourPick.apply(it, board) ?: it }
        session.message = if (fits) "The board now has the video's colours (\"${ColourPick.NAME}\" in Preferences → Board)."
        else "All four board design slots are taken. Delete one in Preferences → Board, then pick again."
        session.picked = null
    }
}

@Composable
private fun Message(text: String) {
    Text(text, color = Color.White, textAlign = TextAlign.Center, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.padding(16.dp))
}

@Composable
private fun Control(enabled: Boolean, onClick: () -> Unit, content: @Composable () -> Unit) {
    IconButton(onClick = onClick, enabled = enabled, modifier = Modifier.size(36.dp)) { content() }
}

@Composable
private fun Picture(session: VideoSession, player: VideoPlayer) {
    val frame by player.frame.collectAsState()
    var size by remember { mutableStateOf(IntSize.Zero) }
    Canvas(
        Modifier.fillMaxSize()
            .onSizeChanged { size = it; player.setSize(it.width, it.height) }
            .pointerInput(session, player) {
                detectTapGestures { at ->
                    val picked = session.picked
                    if (picked == null) {
                        player.playPause()
                        return@detectTapGestures
                    }
                    val bitmap = player.frame.value?.bitmap ?: return@detectTapGestures
                    if (size.width == 0 || size.height == 0 || picked.size >= ColourPick.steps.size) return@detectTapGestures
                    val x = (at.x * bitmap.width / size.width).toInt()
                    val y = (at.y * bitmap.height / size.height).toInt()
                    session.picked = picked + average(bitmap, x, y)
                }
            },
    ) {
        frame?.let {
            drawImage(it.bitmap.asComposeImageBitmap(), dstSize = IntSize(this.size.width.toInt(), this.size.height.toInt()))
        }
    }
}

/** The colour around (x, y): a few pixels averaged, against the video's noise. */
private fun average(b: org.jetbrains.skia.Bitmap, x: Int, y: Int): Long {
    var r = 0
    var g = 0
    var bl = 0
    var n = 0
    for (dx in -3..3) for (dy in -3..3) {
        val c = b.getColor((x + dx).coerceIn(0, b.width - 1), (y + dy).coerceIn(0, b.height - 1))
        r += (c shr 16) and 0xff
        g += (c shr 8) and 0xff
        bl += c and 0xff
        n++
    }
    return 0xFF000000L or ((r / n).toLong() shl 16) or ((g / n).toLong() shl 8) or (bl / n).toLong()
}

/** The files of the video, in playing order. */
@Composable
private fun FilesDialog(session: VideoSession, onDismiss: () -> Unit) {
    val files = session.files
    fun move(i: Int, by: Int) = session.changeFiles(files.toMutableList().also { java.util.Collections.swap(it, i, i + by) })
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Video files") },
        text = {
            Column {
                if (files.isEmpty()) Text("No files yet. A match recorded in several files plays as one, in the order listed here.")
                files.forEachIndexed { i, path ->
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "${i + 1}. ${File(path).name}" + if (File(path).isFile) "" else " (not there)",
                            Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.bodyMedium,
                        )
                        Control(i > 0, { move(i, -1) }) { Icon(Icons.Default.ArrowUpward, "Earlier") }
                        Control(i < files.lastIndex, { move(i, 1) }) { Icon(Icons.Default.ArrowDownward, "Later") }
                        // A file that moved: chosen again in its place, so the timestamps stay with it.
                        TextButton(onClick = {
                            FileDialogs.open("Locate ${File(path).name}")?.let { session.relocate(i, it.path) }
                        }) { Text("Locate") }
                        Control(true, { session.changeFiles(files.filterIndexed { k, _ -> k != i }) }) { Icon(Icons.Default.Close, "Remove") }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Done") } },
        dismissButton = {
            TextButton(onClick = {
                val more = FileDialogs.openMany("Video files").sortedBy { it.name }.map { it.path }.filterNot { it in files }
                if (more.isNotEmpty()) session.changeFiles(files + more)
            }) { Text("Add files…") }
        },
    )
}
