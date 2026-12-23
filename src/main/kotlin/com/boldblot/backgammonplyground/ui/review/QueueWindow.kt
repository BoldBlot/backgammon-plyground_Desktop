package com.boldblot.backgammonplyground.ui.review

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.HorizontalDivider
import com.boldblot.backgammonplyground.ui.controls.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.boldblot.backgammonplyground.PlyGroundApp
import com.boldblot.backgammonplyground.data.QueuedDecision
import com.boldblot.backgammonplyground.ui.components.ScrollingLazyColumn
import com.boldblot.backgammonplyground.ui.components.ToolButton
import com.boldblot.backgammonplyground.ui.controls.TextButton
import com.boldblot.backgammonplyground.ui.shell.ShellState

/** The analysis queue: what is being analyzed and what waits. A click on a row opens the decision in its review. */
@Composable
fun QueueContent(app: PlyGroundApp, shell: ShellState) {
    val q by app.queue.state.collectAsState()
    val work by app.work.items.collectAsState()
    val folder by com.boldblot.backgammonplyground.ui.positions.FolderAnalysis.progress.collectAsState()
    val finished by app.work.finished.collectAsState()
    val jobs = work.values.sortedBy { it.kind.ordinal }
    val count = com.boldblot.backgammonplyground.ui.shell.analysisCount(work.values, q.done, q.total, folder?.let { it.done to it.total }, finished)
    Column(Modifier.fillMaxSize().padding(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                when {
                    count != null -> "Analyzing: ${count.first} of ${count.second}"
                    jobs.isNotEmpty() -> "Analyzing"
                    q.done > 0 -> "Done: ${q.done} analyzed"
                    else -> "Nothing is being analyzed"
                },
                Modifier.weight(1f), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold,
            )
            TextButton(
                onClick = { app.queue.stop(); app.work.stopAll(); if (folder != null) com.boldblot.backgammonplyground.ui.positions.FolderAnalysis.stop() },
                enabled = q.left > 0 || jobs.isNotEmpty() || folder != null,
            ) { Text("Stop all") }
        }
        if (count != null) LinearProgressIndicator(progress = { count.first / count.second.coerceAtLeast(1).toFloat() }, modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp))
        Text(
            if (count != null) "It goes on in the background while you play or review. What is done is kept."
            else "Imported matches and the game you play are analyzed here by themselves. To queue a decision, right-click it in a review.",
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        HorizontalDivider(Modifier.padding(vertical = 8.dp))
        fun open(d: QueuedDecision) = shell.open("review/${d.game.matchId}?game=${d.game.number}&decision=${d.index}")
        ScrollingLazyColumn(Modifier.weight(1f).fillMaxWidth()) {
            items(jobs, key = { it.key }) { w -> JobRow(app, w) }
            folder?.let { f ->
                item(key = "folder") { StopRow("Folder “${f.folder}”, analyzed again: ${f.done} of ${f.total}") { com.boldblot.backgammonplyground.ui.positions.FolderAnalysis.stop() } }
            }
            q.running?.let { d -> item(key = "running") { QueueRow(d, running = true, onOpen = { open(d) }) } }
            items(q.waiting, key = { "${it.game}-${it.index}" }) { d ->
                QueueRow(d, running = false, onOpen = { open(d) }) {
                    ToolButton(Icons.Default.KeyboardArrowUp, "Do this one next", enabled = d != q.waiting.first(), iconOnly = true) { app.queue.toTop(d) }
                    ToolButton(Icons.Default.Close, "Take out of the queue", iconOnly = true) { app.queue.remove(d) }
                }
            }
        }
    }
}

/** A match or a set in the background analysis, by its name. */
@Composable
private fun JobRow(app: PlyGroundApp, w: com.boldblot.backgammonplyground.engine.WorkItem) {
    val id = w.key.takeIf { it.startsWith("match-") }?.removePrefix("match-")?.toLongOrNull()
    val name by androidx.compose.runtime.produceState<String?>(null, id) { value = id?.let { app.repository.match(it) }?.let { m -> com.boldblot.backgammonplyground.ui.shell.matchTitle(m) } }
    val line = com.boldblot.backgammonplyground.ui.components.workLine(w)
    StopRow(name?.let { n -> (if (w.label == "Your match") "Your match, $n" else n) + line.removePrefix(w.label) } ?: line, w.stop)
}

@Composable
private fun StopRow(text: String, onStop: () -> Unit) {
    Row(Modifier.fillMaxWidth().height(34.dp).padding(horizontal = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(text, Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.bodyMedium)
        TextButton(onClick = onStop) { Text("Stop") }
    }
}

@Composable
private fun QueueRow(d: QueuedDecision, running: Boolean, onOpen: () -> Unit, buttons: @Composable () -> Unit = {}) {
    Row(Modifier.fillMaxWidth().clickable(onClick = onOpen).height(34.dp).padding(horizontal = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Text(d.match, Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.width(8.dp))
        Text(d.text, Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis, style = MaterialTheme.typography.bodyMedium, fontWeight = if (running) FontWeight.SemiBold else FontWeight.Normal)
        Spacer(Modifier.width(8.dp))
        Text(if (running) "${d.level} · now" else d.level, maxLines = 1, style = MaterialTheme.typography.labelMedium)
        buttons()
    }
}
