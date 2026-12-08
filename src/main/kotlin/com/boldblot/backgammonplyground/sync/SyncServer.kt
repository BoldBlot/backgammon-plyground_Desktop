package com.boldblot.backgammonplyground.sync

import com.boldblot.backgammonplyground.AppLog
import com.boldblot.backgammonplyground.data.sync.SyncChannel
import com.boldblot.backgammonplyground.data.sync.SyncException
import com.boldblot.backgammonplyground.data.sync.SyncSession
import com.boldblot.backgammonplyground.data.sync.isLocalAddress
import com.boldblot.backgammonplyground.data.sync.localAddresses
import java.io.File
import java.io.IOException
import java.net.InetSocketAddress
import java.net.ServerSocket
import java.net.Socket
import java.util.concurrent.ConcurrentHashMap
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withPermit

/** The port sync listens on (a firewall rule for it then lasts), and the next few if it is taken. */
const val SYNC_PORT = 47470
private const val SYNC_PORTS = 5

/**
 * Waits for the phone while the sync window is open. The phone normally connects here. When a firewall stops that,
 * the phone waits for a connection instead, and this end looks for it among its neighbours on the network.
 */
class SyncServer private constructor(private val socket: ServerSocket, private val key: ByteArray) : AutoCloseable {

    val port: Int get() = socket.localPort

    private val found = Channel<Socket>(Channel.UNLIMITED)
    /** Every connection not yet closed, so that stopping can free those still being waited on. */
    private val connections: MutableSet<Socket> = ConcurrentHashMap.newKeySet()

    /** A connection to try. */
    internal fun offer(s: Socket) {
        connections += s
        if (found.trySend(s).isFailure) s.close()
    }

    /**
     * Runs one sync with the first connection that shows it holds the key; anything else that connects is turned
     * away and the wait goes on.
     */
    suspend fun serve(session: SyncSession, onPeer: (String) -> Unit): SyncSession.Result = coroutineScope {
        val accepting = launch(Dispatchers.IO) {
            while (isActive) {
                val s = try {
                    socket.accept()
                } catch (e: IOException) {
                    break
                }
                if (isLocalAddress(s.inetAddress) && isLocalAddress(s.localAddress)) offer(s) else s.close()
            }
        }
        val looking = launch(Dispatchers.IO) {
            delay(NEIGHBOUR_DELAY_MS)
            while (isActive) {
                tryAll(neighbours())
                delay(NEIGHBOUR_EVERY_MS)
            }
        }
        // Each connection's opening runs by itself: one that says nothing must not keep the phone waiting.
        val ready = Channel<Pair<Socket, SyncChannel>>(Channel.UNLIMITED)
        val opening = launch(Dispatchers.IO) {
            for (s in found) launch {
                try {
                    ready.send(s to SyncChannel(s, key, computer = true))
                } catch (e: IOException) {
                    AppLog.i("Sync: turned away ${s.inetAddress?.hostAddress}: ${e.message}")
                    s.close()
                }
            }
        }
        // Once no more can come (the window closed, the code expired), the wait ends.
        opening.invokeOnCompletion { ready.close() }
        try {
            var result: SyncSession.Result? = null
            while (result == null) {
                val (s, channel) = ready.receive()
                var trusted = false
                try {
                    result = channel.use {
                        session.run(it, computer = true) { name ->
                            trusted = true
                            looking.cancel()
                            onPeer(name)
                        }
                    }
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    if (trusted || (e as? SyncException)?.reason == SyncException.Reason.VERSION) throw e
                    AppLog.i("Sync: turned away ${s.inetAddress?.hostAddress}: ${e.message}")
                } finally {
                    s.close()
                }
            }
            result
        } finally {
            // Also frees the threads waiting for connections or their first bytes, so that the sync can end.
            socket.close()
            found.close()
            connections.forEach { it.close() }
            accepting.cancel()
            looking.cancel()
            opening.cancel()
        }
    }

    /** Looks on every address of this computer's network for the waiting phone (on the player's request). */
    suspend fun searchNetwork() {
        val mine = localAddresses()
        val all = mine.flatMap { a ->
            // Home-sized networks only.
            if (a.prefix < 22 || a.prefix > 30) return@flatMap emptyList()
            val ip = a.ip.split('.').fold(0L) { n, part -> (n shl 8) + part.toLong() }
            val size = 1L shl (32 - a.prefix)
            val base = ip - ip % size
            (1 until size - 1).map { base + it }.filter { it != ip }.map { n -> (3 downTo 0).joinToString(".") { ((n shr (8 * it)) and 255).toString() } }
        }
        AppLog.i("Sync: searching ${all.size} addresses")
        tryAll(all)
    }

    /** Connects to the address the player typed (the phone shows it). */
    suspend fun connectTo(host: String) = tryAll(listOf(host.trim()))

    private suspend fun tryAll(hosts: List<String>) = coroutineScope {
        val limit = Semaphore(64)
        hosts.distinct().map { host ->
            async(Dispatchers.IO) {
                limit.withPermit {
                    runCatching { SyncChannel.connect(host, port, CONNECT_MS) }.getOrNull()?.let { offer(it) }
                }
            }
        }.awaitAll()
        Unit
    }

    /** The addresses the system has heard from lately; a phone that tried to connect is likely among them. */
    private fun neighbours(): List<String> = runCatching {
        val mine = localAddresses().mapTo(HashSet()) { it.ip }
        val all = if (com.boldblot.backgammonplyground.DataDirs.isWindows) {
            val p = ProcessBuilder("arp", "-a").redirectErrorStream(true).start()
            val out = p.inputStream.bufferedReader().readText()
            p.waitFor(3, java.util.concurrent.TimeUnit.SECONDS)
            windowsArpNeighbours(out)
        } else {
            File("/proc/net/arp").readLines().drop(1).mapNotNull { line -> line.trim().split(Regex("\\s+")).firstOrNull() }
        }
        all.filter { it !in mine }
    }.getOrDefault(emptyList())

    /** Stops waiting, and any sync under way. */
    override fun close() {
        socket.close()
        found.close()
        connections.forEach { it.close() }
    }

    companion object {
        private const val CONNECT_MS = 1000
        private const val NEIGHBOUR_DELAY_MS = 8000L
        private const val NEIGHBOUR_EVERY_MS = 4000L

        fun open(key: ByteArray): SyncServer {
            var last: IOException? = null
            for (port in SYNC_PORT until SYNC_PORT + SYNC_PORTS) {
                val socket = ServerSocket()
                try {
                    socket.reuseAddress = true
                    socket.bind(InetSocketAddress(port))
                    return SyncServer(socket, key)
                } catch (e: IOException) {
                    socket.close()
                    last = e
                }
            }
            throw IOException("Ports $SYNC_PORT to ${SYNC_PORT + SYNC_PORTS - 1} are all in use", last)
        }
    }
}

/**
 * The addresses in Windows' `arp -a` output: rows of an IPv4 address and a hardware address, without broadcast and
 * multicast ones. The type column ("dynamic") is translated on other Windows languages, so it isn't read.
 */
internal fun windowsArpNeighbours(out: String): List<String> {
    val ip = Regex("""\d{1,3}(\.\d{1,3}){3}""")
    val mac = Regex("""[0-9a-fA-F]{2}(-[0-9a-fA-F]{2}){5}""")
    return out.lineSequence().mapNotNull { line ->
        val cols = line.trim().split(Regex("\\s+"))
        if (cols.size < 2 || !ip.matches(cols[0]) || !mac.matches(cols[1])) return@mapNotNull null
        val hw = cols[1].lowercase()
        if (hw == "ff-ff-ff-ff-ff-ff" || hw.startsWith("01-00-5e")) null else cols[0]
    }.distinct().toList()
}
