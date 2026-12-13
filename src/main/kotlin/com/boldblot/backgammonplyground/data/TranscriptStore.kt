package com.boldblot.backgammonplyground.data

import com.boldblot.backgammonplyground.AppLog
import com.boldblot.backgammonplyground.DataDirs
import com.boldblot.backgammonplyground.core.GameState
import com.boldblot.backgammonplyground.core.MatchRules
import com.boldblot.backgammonplyground.core.Opponent
import com.boldblot.backgammonplyground.core.Player
import com.boldblot.backgammonplyground.core.Transcript
import kotlinx.serialization.Serializable
import java.io.File
import java.nio.file.Files
import java.nio.file.StandardCopyOption

/**
 * A match of the library, with its [games], as a transcript without video. [playerName] stands for the user's name where
 * the games did not keep one.
 */
fun transcriptOf(m: MatchEntity, games: List<Pair<GameEntity, GameState>>, playerName: String): Transcript {
    val watched = Opponent.watchedNames(m.cpuLevel)
    val user = games.firstNotNullOfOrNull { it.second.importedPlayer }
    val names = watched?.let { listOf(it.first, it.second) }
        ?: listOf(user ?: playerName, Opponent.importedName(m.cpuLevel) ?: Opponent.name(m.cpuLevel))
    return Transcript.of(
        games.map { (e, g) -> Transcript.Companion.SavedGame(e.number, listOf(e.scoreBeforeHuman, e.scoreBeforeCpu), g) },
        names, if (watched != null) -1 else Player.HUMAN, MatchRules(m.length, m.useCube, m.jacoby, m.crawford),
        // A winner short of the match length: the other player gave the match up.
        resigned = m.winner?.takeIf { m.length > 0 && maxOf(m.humanScore, m.cpuScore) < m.length }?.let { Player.other(it) },
    )
}

/**
 * The transcripts (the video's files and the turns' timestamps), one file each in the data folder's `video`, beside the
 * database rather than in it: nothing here is known to Android, .mat files or sync. `<match>.json` belongs to a match of the
 * library; `draft-<match>.json` or `draft-new.json` is work not yet saved there.
 */
class TranscriptStore(private val dir: File = DataDirs.dir("video")) {

    /** [startedAt] tells the match apart from another that got its id (a database put back from a copy). */
    @Serializable
    data class Saved(val startedAt: Long = 0, val transcript: Transcript)

    private fun saved(matchId: Long) = File(dir, "$matchId.json")
    private fun draftFile(matchId: Long?) = File(dir, "draft-${matchId ?: "new"}.json")

    fun load(matchId: Long, startedAt: Long): Transcript? = read(saved(matchId))?.takeIf { it.startedAt == startedAt }?.transcript

    fun save(matchId: Long, startedAt: Long, transcript: Transcript) = write(saved(matchId), Saved(startedAt, transcript))

    fun draft(matchId: Long?, startedAt: Long = 0): Transcript? =
        read(draftFile(matchId))?.takeIf { it.startedAt == startedAt }?.transcript

    fun saveDraft(matchId: Long?, startedAt: Long, transcript: Transcript) = write(draftFile(matchId), Saved(startedAt, transcript))

    fun deleteDraft(matchId: Long?) {
        draftFile(matchId).delete()
    }

    private fun read(f: File): Saved? = if (!f.isFile) null else
        runCatching { AppJson.decodeFromString<Saved>(f.readText()) }.onFailure { AppLog.error("Transcript ${f.name} unreadable", it) }.getOrNull()

    /** Written whole or not at all. */
    private fun write(f: File, s: Saved) {
        dir.mkdirs()
        val part = File(dir, f.name + ".part")
        part.writeText(AppJson.encodeToString(s))
        Files.move(part.toPath(), f.toPath(), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE)
    }
}
