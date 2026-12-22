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
import androidx.compose.material3.LinearProgressIndicator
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
    Column(Modifier.fillMaxSize().padding(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                when {
                    q.left > 0 -> "${q.done} of ${q.total} done"
                    q.done > 0 -> "Done: ${q.done} analyzed"
                    else -> "Nothing in the queue"
                },
                Modifier.weight(1f), style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.SemiBold,
            )
            TextButton(onClick = app.queue::stop, enabled = q.left > 0) { Text("Stop all") }
        }
        if (q.left > 0) LinearProgressIndicator(progress = { q.done / q.total.toFloat() }, modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp))
        Text(
            if (q.left > 0) "It goes on in the background while you play or review. Closing PlyGround empties the queue; what is done is kept."
            else "In a review, right-click a decision and choose Add to the analysis queue.",
            style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        HorizontalDivider(Modifier.padding(vertical = 8.dp))
        fun open(d: QueuedDecision) = shell.open("review/${d.game.matchId}?game=${d.game.number}&decision=${d.index}")
        ScrollingLazyColumn(Modifier.weight(1f).fillMaxWidth()) {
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
