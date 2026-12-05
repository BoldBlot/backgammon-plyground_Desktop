package com.boldblot.backgammonplyground.ui.review

import com.boldblot.backgammonplyground.core.BAR
import com.boldblot.backgammonplyground.core.Player
import com.boldblot.backgammonplyground.core.PositionIds
import com.boldblot.backgammonplyground.core.PositionSetup
import java.util.Locale

/**
 * One position as text, laid out as eXtreme Gammon copies it (Edit → Copy position, Ctrl+C), for forums and other
 * programs: the XGID, the score, the board in ASCII, the pip counts, the cube and who is on roll, then the analysis shown
 * for it (the top plays or the cube actions). X is the bottom player ([Player.HUMAN]), O the top one, as in the XGID;
 * X's points are numbered 1 to 24, 1 at the bottom left.
 *
 * One position at a time only: analyses never leave the app in bulk (the PureTD licence, see Android's 0.10.0).
 */
object PositionText {
    /** The program line's start: "Backgammon PlyGround 0.4.1 (A0.10.2)". */
    val PROGRAM = "Backgammon PlyGround ${com.boldblot.backgammonplyground.BuildConfig.VERSION_NAME}"

    /** [xgid] with [lines] (from [PositionShare.analysisLines]), [analysisLabel] ("PureTD 3-ply") and [program] at the end. */
    fun of(xgid: String, lines: List<PositionShare.Line>, analysisLabel: String?, program: String): String {
        val s = PositionIds.parseXgid(xgid)
        val me = side(s.onRoll)
        val other = side(Player.other(s.onRoll))
        val out = mutableListOf(xgid, "")
        out += score(s)
        out += board(s)
        val pips = "Pip count  X: ${s.board.pipCount(Player.HUMAN)}  O: ${s.board.pipCount(Player.CPU)}"
        out += if (s.matchLength > 0) "$pips X-O: ${s.score[0]}-${s.score[1]}/${s.matchLength}" else pips
        out += "Cube: ${s.cube.value}" + if (s.cube.value > 1 && s.cube.owner != -1) ", ${side(s.cube.owner)} own cube" else ""
        out += when {
            s.doubled -> "$me doubles, $other to take or pass"
            s.dice != null -> "$me to play ${maxOf(s.dice.d1, s.dice.d2)}${minOf(s.dice.d1, s.dice.d2)}"
            else -> "$me on roll, cube action"
        }
        out += ""
        val rows = lines.filter { !it.note }
        val chances = lines.firstOrNull { it.note }?.probs
        if (rows.isNotEmpty()) {
            out += if (rows.first().text.firstOrNull()?.isDigit() == true) plays(rows) else cube(rows, chances, mayDouble = s.doubled || (!s.crawford && s.cube.owner != Player.other(s.onRoll)))
            out += ""
        }
        out += listOfNotNull(program, analysisLabel, "MET: Kazaross XG2".takeIf { s.matchLength > 0 }).joinToString(", ")
        return out.joinToString("\n") + "\n"
    }

    private fun side(player: Int) = if (player == Player.HUMAN) "X" else "O"

    private fun score(s: PositionSetup): List<String> = listOf(
        if (s.matchLength > 0) "Score is X:${s.score[0]} O:${s.score[1]} ${s.matchLength} pt.(s) match." + if (s.crawford) " Crawford game." else ""
        else "Money game" + if (s.jacoby) ", Jacoby rule." else ".",
    )

    /** The board: 24 to 13 along the top, 1 to 12 along the bottom, five checkers a point (a number on the fifth if more). */
    fun board(s: PositionSetup): List<String> {
        val b = s.board
        // X's point p (1..24): X's checkers on its own point p, O's on its own point 25 - p.
        fun x(p: Int) = b.count(Player.HUMAN, p - 1)
        fun o(p: Int) = b.count(Player.CPU, 24 - p)
        // The column of a point's checkers: the second character of its number above or below.
        fun col(p: Int): Int {
            val k = if (p >= 13) (if (p >= 19) 24 - p else 18 - p + 6) else (if (p <= 6) p - 1 else p - 7 + 6)
            return if (k < 6) 3 + 3 * k else 26 + 3 * (k - 6)
        }
        val barCol = 22
        fun edge(top: Boolean): String {
            val c = CharArray(44) { '-' }
            c[0] = ' '; c[1] = '+'; c[43] = '+'
            for (p in if (top) 13..24 else 1..12) {
                val n = p.toString()
                n.forEachIndexed { i, ch -> c[col(p) - n.length + 1 + i] = ch }
            }
            return String(c)
        }
        fun blank(): CharArray = " |                  |   |                  |".toCharArray()
        // Row r of a stack of n (0 = the edge of the board): a checker, the count on the fifth row if more than five.
        fun put(row: CharArray, at: Int, n: Int, r: Int, mark: Char) {
            if (n <= r) return
            if (r == 4 && n > 5) n.toString().let { t -> t.forEachIndexed { i, ch -> row[at - t.length + 1 + i] = ch } }
            else row[at] = mark
        }
        val top = List(5) { r ->
            val row = blank()
            for (p in 13..24) { put(row, col(p), x(p), r, 'X'); put(row, col(p), o(p), r, 'O') }
            put(row, barCol, b.count(Player.CPU, BAR), r, 'O')
            String(row)
        }
        val bottom = List(5) { i ->
            val r = 4 - i
            val row = blank()
            for (p in 1..12) { put(row, col(p), x(p), r, 'X'); put(row, col(p), o(p), r, 'O') }
            put(row, barCol, b.count(Player.HUMAN, BAR), r, 'X')
            String(row)
        }
        return listOf(edge(true)) + top + " |                  |BAR|                  |" + bottom + edge(false)
    }

    private fun eq(v: Float) = String.format(Locale.ROOT, "%+.3f", v)
    private fun pct(v: Float) = String.format(Locale.ROOT, "%.2f%%", v * 100)

    private fun chances(p: List<Float>): Pair<String, String> =
        "${pct(p[0])} (G:${pct(p[1])} B:${pct(p[2])})" to "${pct(1f - p[0])} (G:${pct(p[3])} B:${pct(p[4])})"

    private fun plays(rows: List<PositionShare.Line>): List<String> = rows.flatMap { l ->
        val rank = l.text.substringBefore(". ")
        val move = l.text.substringAfter(". ")
        val head = String.format(Locale.ROOT, "    %s. %-11s %-28s eq:%s", rank, l.depth.orEmpty(), move, eq(l.equity)) +
            if (l.diff != 0f) " (${eq(l.diff)})" else ""
        listOf(head) + (l.probs?.let { chances(it) }?.let { (me, them) -> listOf("      Player:   $me", "      Opponent: $them") }.orEmpty()) + ""
    }.dropLast(1)

    private fun cube(rows: List<PositionShare.Line>, probs: List<Float>?, mayDouble: Boolean): List<String> {
        val out = mutableListOf<String>()
        probs?.let { chances(it) }?.let { (me, them) ->
            out += "Player Winning Chances:   $me"
            out += "Opponent Winning Chances: $them"
            out += ""
        }
        out += "Cubeful Equities:"
        val names = rows.map { it.text.replace(", take", "/Take").replace(", pass", "/Pass") }
        val width = names.maxOf { it.length } + 1
        rows.forEachIndexed { i, l ->
            out += "       " + "${names[i]}:".padEnd(width + 1) + "  " + eq(l.equity) + if (l.diff != 0f) " (${eq(l.diff)})" else ""
        }
        out += ""
        out += "Best Cube action: " + if (mayDouble) best(rows) else "Cube not available"
        return out
    }

    /** "No double / Take", "Double / Pass", "Too good / Pass"; for an answer, the best answer. */
    private fun best(rows: List<PositionShare.Line>): String {
        val by = rows.associateBy { it.text }
        val nd = by["No double"]; val dt = by["Double, take"]; val dp = by["Double, pass"]
        if (nd == null || dt == null || dp == null) return rows.maxBy { it.equity }.text
        val take = dt.equity <= dp.equity
        val afterDouble = minOf(dt.equity, dp.equity)
        return when {
            afterDouble > nd.equity -> if (take) "Double / Take" else "Double / Pass"
            take -> "No double / Take"
            else -> "Too good / Pass"
        }
    }
}
