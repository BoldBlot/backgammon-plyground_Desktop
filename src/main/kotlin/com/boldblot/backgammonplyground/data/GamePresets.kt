package com.boldblot.backgammonplyground.data

import com.boldblot.backgammonplyground.core.CpuLevel
import com.boldblot.backgammonplyground.core.EngineKind
import com.boldblot.backgammonplyground.core.MatchRules
import com.boldblot.backgammonplyground.core.MistakeRate
import kotlinx.serialization.Serializable

/** What a new game is started with: the choices of the Start page. */
@Serializable
data class GameChoices(
    /** Points; 0 = money game. */
    val length: Int = 5,
    val level: CpuLevel = CpuLevel.MISTAKES,
    val useCube: Boolean = true,
    val jacoby: Boolean = true,
    val crawford: Boolean = true,
    val beavers: Boolean = false,
    val raccoons: Boolean = false,
    val autoDoubles: Int = 0,
    val mistakes: MistakeRate = MistakeRate.PR8,
    val engine: EngineKind = EngineKind.PURETD,
) {
    fun rules() = MatchRules(length = length, useCube = useCube, jacoby = jacoby, crawford = crawford, beavers = beavers, raccoons = raccoons, autoDoubles = autoDoubles)

    /** [s] with these choices remembered. */
    fun remembered(s: Settings) = s.copy(
        matchLength = length, cpuLevel = level, useCube = useCube, jacoby = jacoby, crawford = crawford,
        beavers = beavers, raccoons = raccoons, autoDoubles = autoDoubles, mistakes = mistakes, opponentEngine = engine,
    )

    companion object {
        /** The choices used last. An opponent level that is no longer offered becomes the mistake-rate opponent. */
        fun of(s: Settings) = GameChoices(
            s.matchLength,
            if (s.cpuLevel == CpuLevel.MAXIMUM || s.cpuLevel == CpuLevel.STRONG || s.cpuLevel == CpuLevel.NEW_BEST) s.cpuLevel else CpuLevel.MISTAKES,
            s.useCube, s.jacoby, s.crawford, s.beavers, s.raccoons, s.autoDoubles, s.mistakes, s.opponentEngine,
        )
    }
}

/** Choices saved under a name, to start such a game with one click. */
@Serializable
data class GamePreset(val name: String, val choices: GameChoices)

/** The saved presets, kept as one setting ([Settings.gamePresets]). */
object GamePresets {
    const val MAX = 12

    /** The presets of [text]; none when it can't be read. */
    fun decode(text: String): List<GamePreset> =
        runCatching { AppJson.decodeFromString<List<GamePreset>>(text) }.getOrDefault(emptyList()).take(MAX)

    fun encode(presets: List<GamePreset>): String = AppJson.encodeToString(presets.take(MAX))
}
