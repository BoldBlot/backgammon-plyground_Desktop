package com.boldblot.backgammonplyground.ui.sync

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import com.boldblot.backgammonplyground.ui.controls.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import com.boldblot.backgammonplyground.ui.controls.OutlinedButton
import com.boldblot.backgammonplyground.ui.controls.OutlinedTextField
import androidx.compose.material3.Text
import com.boldblot.backgammonplyground.ui.controls.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import com.boldblot.backgammonplyground.AppLog
import com.boldblot.backgammonplyground.BuildConfig
import com.boldblot.backgammonplyground.PlyGroundApp
import com.boldblot.backgammonplyground.data.sync.AppSyncHost
import com.boldblot.backgammonplyground.data.sync.CapChoice
import com.boldblot.backgammonplyground.data.sync.SyncLink
import com.boldblot.backgammonplyground.data.sync.SyncSession
import com.boldblot.backgammonplyground.data.sync.SyncStore
import com.boldblot.backgammonplyground.data.sync.localAddresses
import com.boldblot.backgammonplyground.sync.Firewall
import com.boldblot.backgammonplyground.sync.SyncServer
import io.nayuki.qrcodegen.QrCode
import java.net.InetAddress
import java.util.concurrent.atomic.AtomicReference
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull

/** How long the code is good for while nothing connects. */
private const val WAIT_MS = 5 * 60_000L

private sealed interface SyncStep {
    data object Starting : SyncStep
    data class Waiting(val link: String, val address: String, val firewall: String?) : SyncStep
    data class Working(val peer: String, val stage: String) : SyncStep
    data class Done(val result: SyncSession.Result) : SyncStep
    data class Failed(val message: String) : SyncStep
}

/** Sync with phone: the QR code for the phone to scan, then what the sync does. Closing the window stops it. */
@Composable
fun SyncContent(app: PlyGroundApp, onClose: () -> Unit) {
    var step by remember { mutableStateOf<SyncStep>(SyncStep.Starting) }
    var attempt by remember { mutableStateOf(0) }
    var cap by remember { mutableStateOf<Pair<Pair<Int, Int>, CompletableDeferred<CapChoice>>?>(null) }
    val server = remember { AtomicReference<SyncServer?>(null) }
    val scope = rememberCoroutineScope()

    // A closed window stops a sync waiting on the network too.
    DisposableEffect(Unit) { onDispose { server.get()?.close() } }

    LaunchedEffect(attempt) {
        step = SyncStep.Starting
        var peer = ""
        try {
            val addresses = withContext(Dispatchers.IO) { localAddresses() }
            if (addresses.isEmpty()) {
                step = SyncStep.Failed("This computer is not on a network. Connect it to the same network as your phone and try again.")
                return@LaunchedEffect
            }
            val key = SyncLink.newKey()
            SyncServer.open(key).use { s ->
                server.set(s)
                val host = AppSyncHost(
                    app.repository, app.positions, app.settings,
                    deviceName = withContext(Dispatchers.IO) { runCatching { InetAddress.getLocalHost().hostName }.getOrDefault("Computer") },
                    appVersion = BuildConfig.VERSION_NAME,
                    ask = { total, max ->
                        val answer = CompletableDeferred<CapChoice>()
                        cap = (total to max) to answer
                        answer.await().also { cap = null }
                    },
                    onStage = { step = SyncStep.Working(peer, it) },
                    onLog = AppLog::i,
                )
                val link = SyncLink(addresses.map { it.ip }, s.port, key, host.deviceId(), host.deviceName)
                val firewall = withContext(Dispatchers.IO) { Firewall.command(s.port) }
                step = SyncStep.Waiting(link.encode(), "${addresses.joinToString { it.ip }} port ${s.port}", firewall)
                AppLog.i("Sync: waiting on ${addresses.map { it.ip }} port ${s.port}" + (firewall?.let { ", firewall on" } ?: ""))
                // The code expires if nothing comes; a sync under way takes as long as it takes.
                // Matches deleted a moment ago go for good first: the sync must not send them.
                app.deletions.finishAll()
                val session = SyncSession(SyncStore(app.database.sync()), host)
                val connected = CompletableDeferred<Unit>()
                val watch = launch {
                    if (withTimeoutOrNull(WAIT_MS) { connected.await() } == null) {
                        s.close()
                        step = SyncStep.Failed("The code has expired.")
                    }
                }
                try {
                    val result = s.serve(session) { name ->
                        peer = name
                        connected.complete(Unit)
                        step = SyncStep.Working(name, "Connected")
                    }
                    step = SyncStep.Done(result)
                } finally {
                    watch.cancel()
                }
            }
        } catch (e: CancellationException) {
            if (step !is SyncStep.Failed) throw e
        } catch (e: Exception) {
            if (step !is SyncStep.Failed) {
                AppLog.error("Sync failed", e)
                step = SyncStep.Failed(e.message ?: "The sync didn't work.")
            }
        } finally {
            server.set(null)
        }
    }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        val small = MaterialTheme.typography.bodySmall
        when (val now = step) {
            SyncStep.Starting -> CircularProgressIndicator()
            is SyncStep.Waiting -> {
                Text("On your phone, open PlyGround, tap \"Sync with desktop\" on the main menu, and scan this code.")
                QrImage(now.link, Modifier.size(300.dp))
                Text("Both must be on the same network. Nothing goes over the internet.", style = small)
                Text("This computer: ${now.address}", style = small)
                now.firewall?.let {
                    Text("This computer's firewall is on. If the phone can't connect, run this in a terminal:", style = small)
                    SelectionContainer { Text(it, style = small.copy(fontFamily = FontFamily.Monospace)) }
                }
                var help by remember { mutableStateOf(false) }
                if (!help) TextButton(onClick = { help = true }) { Text("The phone can't connect?") }
                else {
                    Text("If the phone says it is waiting, search for it, or type the address it shows.", style = small)
                    var address by remember { mutableStateOf("") }
                    var searching by remember { mutableStateOf(false) }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        OutlinedTextField(address, { address = it }, label = { Text("Phone's address") }, singleLine = true)
                        OutlinedButton(enabled = address.isNotBlank(), onClick = { scope.launch { server.get()?.connectTo(address) } }) { Text("Connect") }
                    }
                    OutlinedButton(enabled = !searching, onClick = {
                        searching = true
                        scope.launch {
                            server.get()?.searchNetwork()
                            delay(500)
                            searching = false
                        }
                    }) { Text(if (searching) "Searching…" else "Search the network") }
                }
            }
            is SyncStep.Working -> {
                val question = cap
                if (question == null) {
                    CircularProgressIndicator()
                    Text(now.stage)
                    Text("With ${now.peer}", style = small)
                } else {
                    val (numbers, answer) = question
                    val (total, max) = numbers
                    Text("After this sync the Match Library here would hold $total matches, and it keeps $max.", Modifier.fillMaxWidth())
                    Button(onClick = { answer.complete(CapChoice.RAISE_LIMIT) }) { Text("Keep all (raise the limit to $total)") }
                    OutlinedButton(onClick = { answer.complete(CapChoice.DELETE_OLDEST) }) { Text("Delete the oldest ${total - max} here") }
                    TextButton(onClick = { answer.complete(CapChoice.CANCEL) }) { Text("Cancel: change nothing here") }
                }
            }
            is SyncStep.Done -> {
                Text("Sync finished", style = MaterialTheme.typography.titleMedium)
                Text("On this computer", style = MaterialTheme.typography.titleSmall)
                now.result.summary.lines().forEach { Text(it) }
                Text("On ${now.result.peer}", style = MaterialTheme.typography.titleSmall)
                now.result.theirs.lines().forEach { Text(it) }
                Button(onClick = onClose) { Text("Close") }
            }
            is SyncStep.Failed -> {
                Text(now.message)
                Button(onClick = { attempt++ }) { Text("Show a new code") }
            }
        }
    }
}

/** [text] as a QR code, black on white with the margin scanners need. */
@Composable
private fun QrImage(text: String, modifier: Modifier) {
    val qr = remember(text) { QrCode.encodeText(text, QrCode.Ecc.MEDIUM) }
    Canvas(modifier.background(Color.White)) {
        val margin = 4
        val module = size.minDimension / (qr.size + 2 * margin)
        for (y in 0 until qr.size) for (x in 0 until qr.size) {
            // A hair over, so that no seams show between modules.
            if (qr.getModule(x, y)) drawRect(Color.Black, Offset((x + margin) * module, (y + margin) * module), Size(module + 0.5f, module + 0.5f))
        }
    }
}
