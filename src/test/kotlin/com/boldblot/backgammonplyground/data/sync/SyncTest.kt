package com.boldblot.backgammonplyground.data.sync

import androidx.room.testing.MigrationTestHelper
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import androidx.sqlite.execSQL
import com.boldblot.backgammonplyground.core.GameState
import com.boldblot.backgammonplyground.data.AppDatabase
import com.boldblot.backgammonplyground.data.AppDatabase_Impl
import com.boldblot.backgammonplyground.data.AppJson
import com.boldblot.backgammonplyground.data.BlunderEntity
import com.boldblot.backgammonplyground.data.CategoryEntity
import com.boldblot.backgammonplyground.data.GameEntity
import com.boldblot.backgammonplyground.data.MatchEntity
import com.boldblot.backgammonplyground.data.MatchStatus
import com.boldblot.backgammonplyground.data.PositionCategoryEntity
import com.boldblot.backgammonplyground.data.PositionEntity
import com.boldblot.backgammonplyground.data.PositionSetEntity
import com.boldblot.backgammonplyground.data.PositionsRepository
import com.boldblot.backgammonplyground.data.QuizAnswerEntity
import com.boldblot.backgammonplyground.data.Repository
import com.boldblot.backgammonplyground.data.SetPositionEntity
import java.io.File
import java.net.InetAddress
import java.net.ServerSocket
import java.nio.file.Files
import kotlin.concurrent.thread
import com.boldblot.backgammonplyground.sync.SyncServer
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.delay
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SyncTest {

    private val dir: File = Files.createTempDirectory("sync").toFile()
    private val devices = ArrayList<Device>()

    @After
    fun cleanUp() {
        devices.forEach { it.db.close() }
        dir.deleteRecursively()
    }

    private inner class Device(override val deviceName: String) : SyncHost {
        val db = AppDatabase.create(File(dir, "$deviceName.db").path)
        val repository = Repository(db)
        val positions = PositionsRepository(db)
        var prefs = Prefs()
        var max = 0
        var choice = CapChoice.DELETE_OLDEST
        var asked = 0
        var keep = 50

        init {
            devices += this
            repository.libraryMax = { max }
        }

        override val appVersion = "test"
        override suspend fun deviceId() = deviceName
        override suspend fun prefs() = prefs
        override suspend fun savePrefs(prefs: Prefs) {
            this.prefs = prefs
        }
        override suspend fun libraryMax() = max
        override suspend fun libraryCount() = repository.history().size
        override suspend fun setLibraryMax(max: Int) {
            this.max = max
        }
        override suspend fun askCap(total: Int, max: Int): CapChoice {
            asked++
            return choice
        }
        override suspend fun applied() {
            repository.enforceLibraryLimit()
            positions.trimLearned(keep)
            repository.recomputeRatings()
        }

        suspend fun match(started: Long, level: String = "L$started"): Long {
            val id = db.matches().insertMatch(
                MatchEntity(
                    startedAt = started, finishedAt = started, length = 5, cpuLevel = level, useCube = true, jacoby = false,
                    crawford = true, status = MatchStatus.FINISHED, winner = 0, games = 1, inStats = false,
                ),
            )
            db.matches().insertGame(
                GameEntity(
                    matchId = id, number = 1, finishedAt = started, winner = 0, winType = "SINGLE", points = 1, summary = "{}",
                    record = AppJson.encodeToString(GameState()), scoreBeforeHuman = 0, scoreBeforeCpu = 0,
                ),
            )
            return id
        }

        suspend fun position(xgid: String, note: String = "", answer: String? = null): Long =
            db.positions().insert(PositionEntity(xgid = xgid, note = note, myAnswer = answer, savedAt = 1))

        suspend fun folder(name: String): Long = db.positions().insertCategory(CategoryEntity(name = name))

        suspend fun all() = db.positions().all()
        suspend fun byXgid(xgid: String) = db.sync().positions().single { it.xgid == xgid }
        suspend fun folders() = db.positions().categories().map { it.name to it.count }
        suspend fun matches() = repository.history()

        /** Makes every change recorded so far [by] ms older, so that what follows is clearly newer. */
        suspend fun age(by: Long = 60_000) = db.sync().times().forEach { db.sync().putTime(it.copy(at = it.at - by)) }
    }

    private fun sync(computer: Device, phone: Device, key: ByteArray = SyncLink.newKey(), phoneKey: ByteArray = key) = runBlocking {
        ServerSocket(0, 1, InetAddress.getByName("127.0.0.1")).use { server ->
            val a = async(Dispatchers.IO) {
                SyncChannel(server.accept(), key, computer = true).use { SyncSession(SyncStore(computer.db.sync()), computer).run(it, true) }
            }
            val b = async(Dispatchers.IO) {
                SyncChannel(SyncChannel.connect("127.0.0.1", server.localPort, 2000), phoneKey, computer = false).use {
                    SyncSession(SyncStore(phone.db.sync()), phone).run(it, false)
                }
            }
            a.await() to b.await()
        }
    }

    private fun assertQuiet(a: Device, b: Device) {
        val (x, y) = sync(a, b)
        assertTrue("computer again: ${x.summary}", x.summary.isEmpty)
        assertTrue("phone again: ${y.summary}", y.summary.isEmpty)
    }

    @Test
    fun everythingGoesBothWaysAndASecondSyncDoesNothing() = runBlocking {
        val pc = Device("pc")
        val phone = Device("phone")
        pc.match(1000)
        val p = pc.position("aaa", note = "from pc")
        val f = pc.folder("Primes")
        pc.db.positions().link(PositionCategoryEntity(p, f))
        phone.match(2000)
        val q = phone.position("bbb")
        phone.db.positions().insertAnswer(QuizAnswerEntity(at = 5, positionId = q, verdict = "RIGHT", error = 0f, cube = false, match = true))
        phone.db.sets().create(PositionSetEntity(name = "Set", createdAt = 3), listOf(SetPositionEntity(setId = 0, number = 1, xgid = "ccc")))
        phone.db.matches().insertBlunder(
            BlunderEntity(matchId = 999, gameNumber = 1, decisionIndex = 0, playedAt = 4, matchLength = 5, cpuLevel = "x", error = 0.2f, record = "{}"),
        )

        sync(pc, phone)

        for (d in listOf(pc, phone)) {
            assertEquals(d.deviceName, 2, d.matches().size)
            assertEquals(1, d.db.matches().games(d.matches().first().id).size)
            assertEquals(setOf("aaa", "bbb"), d.all().map { it.xgid }.toSet())
            assertEquals(listOf("Primes" to 1), d.folders())
            assertEquals(d.byXgid("bbb").id, d.db.positions().quizAnswers().single().positionId)
            assertEquals(1, d.db.sets().sets().single().count)
            assertEquals(1, d.db.matches().blunders().size)
        }
        assertEquals("from pc", phone.byXgid("aaa").note)
        assertQuiet(pc, phone)
    }

    @Test
    fun deletionsCrossOver() = runBlocking {
        val pc = Device("pc")
        val phone = Device("phone")
        val m = pc.match(1000)
        val p = pc.position("aaa")
        val f = pc.folder("Primes")
        pc.db.positions().link(PositionCategoryEntity(p, f))
        pc.db.sets().create(PositionSetEntity(name = "Set", createdAt = 3), listOf(SetPositionEntity(setId = 0, number = 1, xgid = "ccc")))
        sync(pc, phone)
        assertEquals(1, phone.matches().size)

        pc.repository.deleteMatch(m)
        pc.positions.remove(p)
        pc.db.sets().deleteSet(pc.db.sets().sets().single().id)
        sync(pc, phone)

        assertTrue(phone.matches().isEmpty())
        assertTrue(phone.all().isEmpty())
        assertTrue(phone.db.sets().sets().isEmpty())
        assertEquals(listOf("Primes" to 0), phone.folders())
        assertTrue(pc.matches().isEmpty())
        assertQuiet(pc, phone)
    }

    @Test
    fun theNewerChangeOfEachPartWins() = runBlocking {
        val pc = Device("pc")
        val phone = Device("phone")
        pc.position("aaa")
        pc.folder("Old name")
        sync(pc, phone)

        // Changed on both: the note on the phone later, the answer only on the computer.
        pc.positions.setNote(pc.byXgid("aaa").id, "first")
        pc.db.sync().update(pc.byXgid("aaa").copy(myAnswer = "A"))
        pc.age()
        phone.positions.setNote(phone.byXgid("aaa").id, "second")
        phone.positions.renameCategory(phone.db.positions().categories().single().id, "New name")
        sync(pc, phone)

        for (d in listOf(pc, phone)) {
            assertEquals("second", d.byXgid("aaa").note)
            assertEquals("A", d.byXgid("aaa").myAnswer)
            assertEquals(listOf("New name" to 0), d.folders())
        }
        assertQuiet(pc, phone)
    }

    @Test
    fun theSameThingMadeOnBothBecomesOne() = runBlocking {
        val pc = Device("pc")
        val phone = Device("phone")
        pc.match(1000, "imported:Ann")
        phone.match(5000, "imported:Ann")
        val a = pc.position("aaa", note = "pc note")
        val b = phone.position("aaa", answer = "A")
        pc.db.positions().link(PositionCategoryEntity(a, pc.folder("Primes")))
        phone.db.positions().link(PositionCategoryEntity(b, phone.folder("Primes")))

        sync(pc, phone)

        for (d in listOf(pc, phone)) {
            assertEquals(1, d.matches().size)
            assertEquals("pc note", d.all().single().note)
            assertEquals("A", d.all().single().myAnswer)
            assertEquals(listOf("Primes" to 1), d.folders())
        }
        assertQuiet(pc, phone)
    }

    @Test
    fun anUndoneDeletionComesBack() = runBlocking {
        val pc = Device("pc")
        val phone = Device("phone")
        val p = pc.position("aaa", note = "keep me")
        sync(pc, phone)

        val deleted = pc.positions.removeForUndo(p)!!
        sync(pc, phone)
        assertTrue(phone.all().isEmpty())
        pc.age()
        phone.age()
        pc.positions.restore(deleted)
        sync(pc, phone)

        assertEquals("keep me", phone.all().single().note)
        assertEquals(1, pc.all().size)
        assertQuiet(pc, phone)
    }

    @Test
    fun aLimitOnOneDeviceDoesNotDeleteOnTheOther() = runBlocking {
        val pc = Device("pc")
        val phone = Device("phone")
        pc.match(1000)
        pc.match(2000)
        sync(pc, phone)
        phone.max = 1
        assertEquals(1, phone.repository.enforceLibraryLimit())

        sync(pc, phone)

        assertEquals(2, pc.matches().size)
        assertEquals(1, phone.matches().size)
        assertEquals(0, phone.asked)
    }

    @Test
    fun learnedLimitStaysLocalToo() = runBlocking {
        val pc = Device("pc")
        val phone = Device("phone")
        val a = pc.position("aaa")
        val b = pc.position("bbb")
        sync(pc, phone)
        pc.positions.learn(a, 5)
        pc.positions.learn(b, 5)
        sync(pc, phone)
        assertEquals(2, phone.positions.learned().size.let { phone.db.positions().learned().size })

        phone.positions.trimLearned(1)
        sync(pc, phone)

        assertEquals(2, pc.db.positions().learned().size)
        assertEquals(1, phone.db.positions().learned().size)
    }

    @Test
    fun theLimitOnNewErrorsStaysLocalToo() = runBlocking {
        val pc = Device("pc")
        val phone = Device("phone")
        pc.db.matches().insertBlunder(
            BlunderEntity(matchId = pc.match(1000), gameNumber = 1, decisionIndex = 0, playedAt = 4, matchLength = 5, cpuLevel = "x", error = 0.2f, record = "{}"),
        )
        sync(pc, phone)
        phone.repository.trimBlunders(phone.db.matches().blunders().map { it.id })
        sync(pc, phone)
        assertEquals(1, pc.db.matches().blunders().size)
        assertTrue(phone.db.matches().blunders().isEmpty())
    }

    @Test
    fun overTheMatchLimitTheDeviceAsks() = runBlocking {
        for (choice in CapChoice.entries) {
            val pc = Device("pc-$choice")
            val phone = Device("phone-$choice")
            pc.match(1000)
            pc.match(2000)
            phone.match(3000)
            phone.max = 2
            phone.choice = choice

            sync(pc, phone)

            assertEquals(1, phone.asked)
            when (choice) {
                CapChoice.DELETE_OLDEST -> {
                    assertEquals(listOf(3000L, 2000L), phone.matches().map { it.startedAt })
                    assertEquals(3, pc.matches().size)
                }
                CapChoice.RAISE_LIMIT -> {
                    assertEquals(3, phone.matches().size)
                    assertEquals(3, phone.max)
                }
                CapChoice.CANCEL -> assertEquals(1, phone.matches().size)
            }
        }
    }

    @Test
    fun labelsAndBoardsCross() = runBlocking {
        val pc = Device("pc")
        val phone = Device("phone")
        pc.prefs = Prefs(labels = listOf("A"), boards = listOf("one", null))
        phone.prefs = Prefs(labels = listOf("B"), boards = listOf(null, "two"))
        sync(pc, phone)
        assertEquals(listOf("A", "B").toSet(), phone.prefs.labels.toSet())
        assertEquals(listOf("one", "two"), pc.prefs.boards)

        pc.prefs = pc.prefs.copy(labels = listOf("Renamed"), labelsAt = System.currentTimeMillis())
        sync(pc, phone)
        assertEquals(listOf("Renamed"), phone.prefs.labels)
    }

    @Test
    fun aMatchInProgressStaysWhereItIs() = runBlocking {
        val pc = Device("pc")
        val phone = Device("phone")
        pc.db.matches().insertMatch(
            MatchEntity(startedAt = 1, length = 5, cpuLevel = "x", useCube = true, jacoby = false, crawford = true),
        )
        sync(pc, phone)
        assertTrue(phone.db.matches().allMatches().isEmpty())
    }

    @Test
    fun aNewAnalysisCrossesButClearedRecordsDoNot() = runBlocking {
        val pc = Device("pc")
        val phone = Device("phone")
        pc.match(1000)
        sync(pc, phone)

        val game = pc.db.matches().games(pc.matches().single().id).single()
        pc.db.matches().updateGame(game.copy(summary = """{"again":true}"""))
        sync(pc, phone)
        assertEquals("""{"again":true}""", phone.db.matches().games(phone.matches().single().id).single().summary)

        pc.db.matches().clearRecords(Long.MAX_VALUE)
        sync(pc, phone)
        assertTrue(phone.db.matches().games(phone.matches().single().id).single().record.isNotEmpty())
    }

    @Test
    fun takingOutOfAFolderCrossesAndCanBeUndone() = runBlocking {
        val pc = Device("pc")
        val phone = Device("phone")
        val p = pc.position("aaa")
        val f = pc.folder("Primes")
        pc.db.positions().link(PositionCategoryEntity(p, f))
        sync(pc, phone)

        pc.positions.removeFromFolder(listOf(p), f)
        sync(pc, phone)
        assertEquals(listOf("Primes" to 0), phone.folders())
        pc.age()
        phone.age()
        phone.db.positions().link(PositionCategoryEntity(phone.byXgid("aaa").id, phone.db.positions().categories().single().id))
        sync(pc, phone)
        assertEquals(listOf("Primes" to 1), pc.folders())
        assertQuiet(pc, phone)
    }

    @Test
    fun matchesDroppedAtASyncStayDropped() = runBlocking {
        val pc = Device("pc")
        val phone = Device("phone")
        pc.match(1000)
        pc.match(2000)
        phone.max = 1
        sync(pc, phone)
        sync(pc, phone)
        assertEquals(listOf(2000L), phone.matches().map { it.startedAt })
        assertEquals(2, pc.matches().size)
        assertEquals(1, phone.asked)
    }

    @Test
    fun thePhoneReachesTheServerByItsLink() = runBlocking {
        val pc = Device("pc")
        val phone = Device("phone")
        pc.position("aaa")
        val key = SyncLink.newKey()
        SyncServer.open(key).use { server ->
            val link = SyncLink.parse(SyncLink(listOf("127.0.0.1"), server.port, key, "pc", "The computer").encode())!!
            val served = async(Dispatchers.IO) { server.serve(SyncSession(SyncStore(pc.db.sync()), pc)) {} }
            PhoneConnect(link, SyncSession(SyncStore(phone.db.sync()), phone)).use { it.run(onWaiting = {}, onPeer = {}) }
            served.await()
        }
        assertEquals(1, phone.all().size)
    }

    @Test
    fun aSilentConnectionDoesNotKeepThePhoneWaiting() = runBlocking {
        val pc = Device("pc")
        val phone = Device("phone")
        pc.position("aaa")
        val key = SyncLink.newKey()
        SyncServer.open(key).use { server ->
            val served = async(Dispatchers.IO) { server.serve(SyncSession(SyncStore(pc.db.sync()), pc)) {} }
            SyncChannel.connect("127.0.0.1", server.port, 1000).use {
                delay(300)
                val start = System.currentTimeMillis()
                val link = SyncLink(listOf("127.0.0.1"), server.port, key, "pc", "The computer")
                PhoneConnect(link, SyncSession(SyncStore(phone.db.sync()), phone)).use { c -> c.run(onWaiting = {}, onPeer = {}) }
                served.await()
                assertTrue("waited ${System.currentTimeMillis() - start} ms", System.currentTimeMillis() - start < 5000)
            }
        }
        assertEquals(1, phone.all().size)
    }

    @Test
    fun whenThePhoneCannotConnectTheComputerConnectsToIt() = runBlocking {
        val pc = Device("pc")
        val phone = Device("phone")
        pc.position("aaa")
        val key = SyncLink.newKey()
        SyncServer.open(key).use { server ->
            // A port where nothing listens stands in for a firewall; the phone then waits on it.
            val port = ServerSocket(0).use { it.localPort }
            val link = SyncLink(listOf("127.0.0.1"), port, key, "pc", "The computer")
            val served = async(Dispatchers.IO) { server.serve(SyncSession(SyncStore(pc.db.sync()), pc)) {} }
            val waiting = CompletableDeferred<Unit>()
            val asPhone = async(Dispatchers.IO) {
                PhoneConnect(link, SyncSession(SyncStore(phone.db.sync()), phone)).use { c ->
                    c.run(onWaiting = { waiting.complete(Unit) }, onPeer = {})
                }
            }
            waiting.await()
            delay(300)
            val socket = SyncChannel.connect("127.0.0.1", port, 1000)
            server.offer(socket)
            asPhone.await()
            served.await()
        }
        assertEquals(1, phone.all().size)
    }

    @Test
    fun onlyLocalAddressesAndWholeLinksAreTaken() {
        assertTrue(isLocalAddress(InetAddress.getByName("192.168.1.5")))
        assertTrue(isLocalAddress(InetAddress.getByName("10.0.2.2")))
        assertTrue(!isLocalAddress(InetAddress.getByName("8.8.8.8")))
        val link = SyncLink(listOf("192.168.1.5", "10.0.0.2"), 47470, SyncLink.newKey(), "id", "A & B's computer")
        assertEquals(link, SyncLink.parse(link.encode()))
        assertNull(SyncLink.parse("https://example.com"))
        assertNull(SyncLink.parse(link.encode().replace("192.168.1.5,10.0.0.2", "example.com")))
    }

    @Test
    fun anOldQrCodeIsRefused() = runBlocking {
        val pc = Device("pc")
        val phone = Device("phone")
        phone.position("aaa")
        // Both ends are told apart from a broken network, and nothing moves.
        val failures = ArrayList<SyncException.Reason>()
        ServerSocket(0, 1, InetAddress.getByName("127.0.0.1")).use { server ->
            val other = thread {
                runCatching {
                    SyncChannel(server.accept(), SyncLink.newKey(), computer = true).use {
                        runBlocking { SyncSession(SyncStore(pc.db.sync()), pc).run(it, true) }
                    }
                }
            }
            runCatching {
                SyncChannel(SyncChannel.connect("127.0.0.1", server.localPort, 2000), SyncLink.newKey(), computer = false).use {
                    SyncSession(SyncStore(phone.db.sync()), phone).run(it, false)
                }
            }.exceptionOrNull()?.let { failures += (it as SyncException).reason }
            other.join()
        }
        assertEquals(listOf(SyncException.Reason.WRONG_KEY), failures)
        assertTrue(pc.all().isEmpty())
    }

    @Test
    fun aVersion13LibraryGetsItsIds() = runBlocking {
        val file = File(dir, "old.db")
        val helper = MigrationTestHelper(
            schemaDirectoryPath = File("schemas").toPath(), databasePath = file.toPath(), driver = BundledSQLiteDriver(),
            databaseClass = AppDatabase::class, databaseFactory = { AppDatabase_Impl() },
        )
        helper.createDatabase(13).use {
            it.execSQL("INSERT INTO positions (id, xgid, doubled, beavers, note, source, savedAt) VALUES (7, 'aaa', 0, 0, '', '', 1)")
            it.execSQL("INSERT INTO categories (id, name, sort) VALUES (3, 'Primes', 0)")
            it.execSQL("INSERT INTO position_categories (positionId, categoryId) VALUES (7, 3)")
        }
        val db = AppDatabase.create(file.path)
        // Version 0.4 can still be gone back to: the data as it was is kept.
        BundledSQLiteDriver().open(File(dir, AppDatabase.BEFORE_SYNC).path).use { c ->
            c.prepare("PRAGMA user_version").use { it.step(); assertEquals(13L, it.getLong(0)) }
            c.prepare("SELECT COUNT(*) FROM positions").use { it.step(); assertEquals(1L, it.getLong(0)) }
        }
        try {
            val manifest = SyncStore(db.sync()).manifest()
            assertEquals(listOf(Kind.CATEGORY, Kind.POSITION, Kind.LINK), manifest.rows.map { it.kind })
            assertTrue(manifest.rows.all { it.live && it.uid.length >= 32 })
            assertNull(manifest.rows.first().times[Field.BODY])
        } finally {
            db.close()
        }
    }

    @Test
    fun schema16PlayedAtRoundTripsAndOldPeerPreservesItAndProfiles() = runBlocking {
        val a = Device("s16-a")
        val id = a.db.matches().insertMatch(
            MatchEntity(
                startedAt = 1_700_000_000_000L, finishedAt = 1_700_000_060_000L,
                playedAt = 1_699_000_000_000L,
                length = 5, cpuLevel = "Alice|Bob", useCube = true, jacoby = false,
                crawford = true, status = MatchStatus.FINISHED, winner = 0, games = 1,
                inStats = false, imported = true,
            ),
        )
        assertEquals(1_699_000_000_000L, a.db.matches().match(id)?.playedAt)

        // An update from a v15-style peer (playedAt = null) keeps the local playedAt intact.
        val store = SyncStore(a.db.sync())
        val uid = store.manifest().rows.first { it.kind == Kind.MATCH }.uid
        val v15Match = a.db.matches().match(id)!!.copy(playedAt = null, favourite = true, status = MatchStatus.FINISHED)
        val ref = Ref(Kind.MATCH, uid)
        store.apply(
            plan = Plan(fetch = listOf(ref)),
            rows = listOf(RowData(kind = Kind.MATCH, uid = uid, times = mapOf(Field.FAVOURITE to 1_700_000_120_000L, Field.BODY to 1_700_000_120_000L), match = v15Match)),
            offset = 0L,
        )
        val after = a.db.matches().match(id)!!
        assertEquals(1_699_000_000_000L, after.playedAt)
        assertTrue(after.favourite)

        // Prefs.profiles merges cleanly with an older peer whose Prefs has no profiles fields.
        val profileJson = """{"id":"p1","name":"Alice","aliases":[],"isMe":false}"""
        val local = Prefs(
            profiles = listOf(profileJson),
            profilesAt = 100L,
        )
        val oldPeer = Prefs()
        val merged = SyncPlan.prefs(local, oldPeer, offset = 0L)
        assertEquals(local.profiles, merged.profiles)
        assertEquals(local.profilesAt, merged.profilesAt)
    }
}
