package com.boldblot.backgammonplyground.ui.video

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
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
import androidx.compose.material.icons.automirrored.filled.RotateRight
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import com.boldblot.backgammonplyground.ui.controls.AlertDialog
import com.boldblot.backgammonplyground.ui.controls.DropdownMenu
import com.boldblot.backgammonplyground.ui.controls.DropdownMenuItem
import com.boldblot.backgammonplyground.ui.controls.FilterChip
import androidx.compose.material3.Icon
import com.boldblot.backgammonplyground.ui.controls.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import com.boldblot.backgammonplyground.ui.controls.TextButton
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asComposeImageBitmap
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerIcon
import androidx.compose.ui.input.pointer.isPrimaryPressed
import androidx.compose.ui.input.pointer.isSecondaryPressed
import androidx.compose.ui.input.pointer.pointerHoverIcon
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.boldblot.backgammonplyground.FileDialogs
import com.boldblot.backgammonplyground.core.Stamp
import com.boldblot.backgammonplyground.video.PlayerState
import com.boldblot.backgammonplyground.video.VideoPlayer
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import java.io.File
import java.util.Locale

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
        var dragMs by remember(state.file) { mutableStateOf<Long?>(null) }
        val shownMs = dragMs ?: state.ms
        val time = if (state.file < 0) "" else "${timeText(shownMs)} / ${timeText(state.length)}" +
            (if (state.fileCount > 1) "  ·  file ${state.file + 1} of ${state.fileCount}" else "") + "  ·  ${state.fileName}"
        Text(time, style = MaterialTheme.typography.labelMedium, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.padding(top = 2.dp))
        SeekBar(
            ms = shownMs,
            length = state.length,
            enabled = player != null && state.file >= 0 && state.length > 0L && state.error == null,
            onDrag = { dragMs = it },
            onSeek = { player?.seek(Stamp(state.file, it)) },
            onDragEnd = { dragMs = null },
        )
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
            Control(on, { session.rotate90() }) { Icon(Icons.AutoMirrored.Filled.RotateRight, "Rotate 90°") }
            ZoomBar(zoom = session.view.zoom, enabled = on, onZoom = session::setZoom)
            Control(on, { session.message = null; session.picked = if (session.picked == null) emptyList() else null }) {
                Icon(Icons.Default.Palette, "Match the board's colours to the video")
            }
            if (undocked) TextButton(onClick = onUndock) { Text("Back to tab") }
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
private fun ZoomBar(zoom: Double, enabled: Boolean, onZoom: (Double) -> Unit) {
    Row(
        Modifier.padding(horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp),
    ) {
        CompactSlider(
            fraction = zoomToSlider(zoom),
            enabled = enabled,
            modifier = Modifier.width(100.dp).height(24.dp),
            onStart = { onZoom(sliderToZoom(it)) },
            onChange = { onZoom(sliderToZoom(it)) },
            onEnd = { onZoom(sliderToZoom(it)) },
        )
        Text(
            "%.1f×".format(Locale.ROOT, zoom),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = if (enabled) 1f else 0.38f),
            maxLines = 1,
            modifier = Modifier.width(36.dp),
        )
    }
}

@Composable
private fun SeekBar(
    ms: Long,
    length: Long,
    enabled: Boolean,
    onDrag: (Long) -> Unit,
    onSeek: (Long) -> Unit,
    onDragEnd: () -> Unit,
) {
    val curDrag by rememberUpdatedState(onDrag)
    val curSeek by rememberUpdatedState(onSeek)
    val curEnd by rememberUpdatedState(onDragEnd)
    val curLength by rememberUpdatedState(length)
    var lastSeek by remember { mutableStateOf(0L) }
    fun msAt(fraction: Float) = (fraction * curLength).toLong()
    val ready = enabled && length > 0L
    CompactSlider(
        fraction = if (ready) (ms.toDouble() / length).toFloat().coerceIn(0f, 1f) else 0f,
        enabled = ready,
        modifier = Modifier.fillMaxWidth().height(18.dp).padding(horizontal = 4.dp),
        onStart = {
            curDrag(msAt(it))
            lastSeek = System.nanoTime() / 1_000_000
        },
        onChange = {
            val next = msAt(it)
            curDrag(next)
            val now = System.nanoTime() / 1_000_000
            if (now - lastSeek >= 120) {
                lastSeek = now
                curSeek(next)
            }
        },
        onEnd = {
            curSeek(msAt(it))
            curEnd()
        },
    )
}

@Composable
private fun CompactSlider(
    fraction: Float,
    enabled: Boolean,
    modifier: Modifier,
    onStart: (Float) -> Unit,
    onChange: (Float) -> Unit,
    onEnd: (Float) -> Unit,
) {
    val curStart by rememberUpdatedState(onStart)
    val curChange by rememberUpdatedState(onChange)
    val curEnd by rememberUpdatedState(onEnd)
    val activeColor = if (enabled) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.25f)
    val trackColor = MaterialTheme.colorScheme.onSurface.copy(alpha = if (enabled) 0.18f else 0.08f)
    val hover = if (enabled) Modifier.pointerHoverIcon(PointerIcon(java.awt.Cursor(java.awt.Cursor.HAND_CURSOR))) else Modifier
    Canvas(
        modifier
            .then(hover)
            .pointerInput(enabled) {
                if (!enabled) return@pointerInput
                val pad = 6.dp.toPx()
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    if (!currentEvent.buttons.isPrimaryPressed) return@awaitEachGesture
                    down.consume()
                    fun fractionAt(x: Float): Float {
                        val usable = (size.width - 2 * pad).coerceAtLeast(1f)
                        return ((x - pad) / usable).coerceIn(0f, 1f)
                    }
                    var current = fractionAt(down.position.x)
                    curStart(current)
                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                        if (!change.pressed) {
                            change.consume()
                            break
                        }
                        change.consume()
                        val next = fractionAt(change.position.x)
                        if (next != current) {
                            current = next
                            curChange(current)
                        }
                    }
                    curEnd(current)
                }
            },
    ) {
        val cy = size.height / 2f
        val pad = 6.dp.toPx()
        val trackH = 4.dp.toPx()
        val usable = (size.width - 2 * pad).coerceAtLeast(1f)
        val f = if (enabled) fraction.coerceIn(0f, 1f) else 0f
        val thumbX = pad + usable * f
        drawLine(trackColor, Offset(pad, cy), Offset(size.width - pad, cy), strokeWidth = trackH, cap = StrokeCap.Round)
        if (enabled && f > 0f) {
            drawLine(activeColor, Offset(pad, cy), Offset(thumbX, cy), strokeWidth = trackH, cap = StrokeCap.Round)
        }
        if (enabled) drawCircle(activeColor, 6.dp.toPx(), Offset(thumbX, cy))
    }
}

@Composable
private fun Picture(session: VideoSession, player: VideoPlayer) {
    val frame by player.frame.collectAsState()
    var size by remember { mutableStateOf(IntSize.Zero) }
    val rotation = session.view.rotation
    val picking = session.picked != null
    LaunchedEffect(size, rotation, player) {
        if (size.width > 0 && size.height > 0) {
            val (rw, rh) = renderSize(size.width, size.height, rotation)
            player.setSize(rw, rh)
        }
    }
    Canvas(
        Modifier.fillMaxSize().clipToBounds()
            .onSizeChanged {
                size = it
                val (rw, rh) = renderSize(it.width, it.height, session.view.rotation)
                player.setSize(rw, rh)
                session.setViewportSize(it.width, it.height)
            }
            .pointerInput(session) {
                awaitPointerEventScope {
                    while (true) {
                        val e = awaitPointerEvent()
                        if (e.type == PointerEventType.Scroll) {
                            val c = e.changes.firstOrNull() ?: continue
                            if (c.scrollDelta.y != 0f && size.width > 0 && size.height > 0) {
                                session.zoomBy(c.scrollDelta.y, c.position.x, c.position.y, size.width, size.height)
                                e.changes.forEach { it.consume() }
                            }
                        }
                    }
                }
            }
            .pointerInput(session) {
                awaitEachGesture {
                    val down = awaitFirstDown(requireUnconsumed = false)
                    if (session.picked != null || session.view.zoom <= 1.0) return@awaitEachGesture
                    if (!currentEvent.buttons.isPrimaryPressed || currentEvent.buttons.isSecondaryPressed) return@awaitEachGesture
                    var dragging = false
                    var prev = down.position
                    val slop = viewConfiguration.touchSlop
                    while (true) {
                        val event = awaitPointerEvent()
                        val change = event.changes.firstOrNull { it.id == down.id } ?: break
                        if (!change.pressed || session.picked != null) {
                            if (dragging) change.consume()
                            break
                        }
                        if (!dragging) {
                            if ((change.position - down.position).getDistance() >= slop) {
                                dragging = true
                                prev = change.position
                                change.consume()
                            }
                        } else {
                            val delta = change.position - prev
                            prev = change.position
                            change.consume()
                            if (delta != Offset.Zero) session.panBy(delta.x, delta.y, size.width, size.height)
                        }
                    }
                }
            }
            .pointerInput(session, player, picking) {
                detectTapGestures(
                    onDoubleTap = if (picking) null else { _ -> session.resetView() },
                    onTap = { at ->
                        val picked = session.picked
                        if (picked == null) {
                            player.playPause()
                            return@detectTapGestures
                        }
                        val bitmap = player.frame.value?.bitmap ?: return@detectTapGestures
                        if (picked.size >= ColourPick.steps.size) return@detectTapGestures
                        val (x, y) = canvasToBitmapPixel(
                            at.x, at.y, size.width, size.height, bitmap.width, bitmap.height, session.view.rotation,
                        ) ?: return@detectTapGestures
                        session.picked = picked + average(bitmap, x, y)
                    },
                )
            },
    ) {
        frame?.let {
            val cw = this.size.width
            val ch = this.size.height
            val (rw, rh) = renderSize(cw.toInt(), ch.toInt(), rotation)
            if (rw > 0 && rh > 0) {
                withTransform({
                    rotate(rotation.toFloat(), pivot = center)
                    translate(left = (cw - rw) / 2f, top = (ch - rh) / 2f)
                }) {
                    drawImage(it.bitmap.asComposeImageBitmap(), dstSize = IntSize(rw, rh))
                }
            }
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
                            FileDialogs.open("Locate ${File(path).name}", com.boldblot.backgammonplyground.FileTypes.VIDEO)?.let { session.relocate(i, it.path) }
                        }) { Text("Locate") }
                        Control(true, { session.changeFiles(files.filterIndexed { k, _ -> k != i }) }) { Icon(Icons.Default.Close, "Remove") }
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Done") } },
        dismissButton = {
            TextButton(onClick = {
                val more = FileDialogs.openMany("Video files", com.boldblot.backgammonplyground.FileTypes.VIDEO).sortedBy { it.name }.map { it.path }.filterNot { it in files }
                if (more.isNotEmpty()) session.changeFiles(files + more)
            }) { Text("Add files…") }
        },
    )
}
