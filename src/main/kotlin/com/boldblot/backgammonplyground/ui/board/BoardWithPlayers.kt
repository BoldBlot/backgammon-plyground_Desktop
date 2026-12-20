package com.boldblot.backgammonplyground.ui.board

import androidx.compose.ui.graphics.Color

/** Content of one player band above or below a board (pure helper shared with tests; desktop renders [BoardWithNames]). */
data class PlayerStripInfo(
    val name: String,
    val detail: String = "",
    val score: String = "",
    val away: String = "",
    val tag: String? = null,
    val checker: Color,
    val rim: Color,
    val onRoll: Boolean = false,
)

/** Formats a player's score for the strip: net points in unlimited games, "2-away" or "3/5" in matches. */
fun stripScoreParts(
    score: Int,
    oppScore: Int,
    matchLength: Int,
    scoreAway: Boolean,
): Pair<String, String> = when {
    matchLength <= 0 -> {
        val net = score - oppScore
        (if (net > 0) "+$net" else "$net") to ""
    }
    scoreAway -> "" to "${(matchLength - score).coerceAtLeast(0)}-away"
    else -> "$score/$matchLength" to "${(matchLength - score).coerceAtLeast(0)}-away"
}

/** Returns "Crawford" or "Post-Crawford" when applicable to a match score. */
fun stripMatchTag(matchLength: Int, score: Int, oppScore: Int, crawford: Boolean): String? {
    if (matchLength <= 0) return null
    val oneAway = minOf(matchLength - score, matchLength - oppScore) == 1
    return when {
        crawford -> "Crawford"
        oneAway -> "Post-Crawford"
        else -> null
    }
}

/** Cuts [name] to at most [max] characters for compact chart axis labels. */
fun shortPlayerName(name: String, max: Int = 10): String {
    val clean = name.trim().ifEmpty { "Player" }
    return if (clean.length <= max) clean else clean.take(max - 1) + "…"
}

/** Helper to build a [PlayerStripInfo] from match score values. */
fun playerStripInfo(
    name: String,
    score: Int,
    oppScore: Int,
    matchLength: Int,
    scoreAway: Boolean,
    crawford: Boolean,
    checker: Color,
    rim: Color,
    onRoll: Boolean,
    detail: String = "",
): PlayerStripInfo {
    val (sc, away) = stripScoreParts(score, oppScore, matchLength, scoreAway)
    return PlayerStripInfo(
        name = name.ifBlank { "Player" },
        detail = detail,
        score = sc,
        away = away,
        tag = stripMatchTag(matchLength, score, oppScore, crawford),
        checker = checker,
        rim = rim,
        onRoll = onRoll,
    )
}
