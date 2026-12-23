package com.boldblot.backgammonplyground.ui.stats

import com.boldblot.backgammonplyground.core.Elo
import com.boldblot.backgammonplyground.core.Opponent
import com.boldblot.backgammonplyground.data.MatchEntity
import com.boldblot.backgammonplyground.data.MatchStatus

/** Whether there is anything to show statistics of, and the imported matches that could still be counted. */
data class StatsGate(val noMatches: Boolean = false, val nothingCounted: Boolean = false, val uncounted: List<Long> = emptyList()) {
    /** The tiles and cards would all be empty: one block says why instead. */
    val blocked: Boolean get() = noMatches || (nothingCounted && uncounted.isNotEmpty())

    fun blockText(): String =
        if (noMatches) "Play or import a match and its numbers show here." else uncountedText(uncounted.size) + " in your statistics."
}

fun statsGate(matches: List<MatchEntity>): StatsGate = StatsGate(
    noMatches = matches.isEmpty(),
    // A match just started, with no game finished, has no numbers yet.
    nothingCounted = matches.none { it.inStats && (it.status == MatchStatus.FINISHED || it.games > 0) },
    // A watched match is not the user's, so it can't count.
    uncounted = matches.filter {
        it.imported && !it.inStats && it.status != MatchStatus.IN_PROGRESS && !Opponent.isWatched(it.cpuLevel)
    }.map { it.id },
)

/** "4 imported matches are not counted", without the full stop. */
fun uncountedText(n: Int): String = if (n == 1) "1 imported match is not counted" else "$n imported matches are not counted"

/** One of the ratings on a player's page. */
data class RatingFigure(val name: String, val rating: Double, val experience: Int)

/** The user has a stored rating (matches against the computer) besides the one replayed from all matches. */
fun ratingFigures(storedRating: Double?, storedExperience: Int?, allRating: Double?, allExperience: Int?): List<RatingFigure> =
    listOfNotNull(
        storedRating?.let { RatingFigure("Against the computer", it, storedExperience ?: 0) },
        allRating?.let { RatingFigure("All matches", it, allExperience ?: 0) },
    ).ifEmpty { listOf(RatingFigure("All matches", Elo.START, 0)) }
