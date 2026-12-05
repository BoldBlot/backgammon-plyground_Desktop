package com.boldblot.backgammonplyground.ui.review

import com.boldblot.backgammonplyground.core.PositionIds
import com.boldblot.backgammonplyground.core.Severity
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** Edit → Copy position: the text eXtreme Gammon copies (the tester's sample, work order 2026-12-05). */
class PositionTextTest {
    private val xgid = "XGID=---a-BD-B-A-cF-a-b-d-bb---:0:0:1:65:0:0:0:3:6"

    @Test fun boardAsXgDrawsIt() {
        val expected = """
             +24-23-22-21-20-19------18-17-16-15-14-13-+
             |       O  O     O |   |    O     O     X |
             |       O  O     O |   |    O           X |
             |                O |   |                X |
             |                O |   |                X |
             |                  |   |                6 |
             |                  |BAR|                  |
             |                  |   |                  |
             |                X |   |                  |
             |                X |   |                O |
             |             X  X |   |    X           O |
             |       O     X  X |   |    X     X     O |
             +-1--2--3--4--5--6-------7--8--9-10-11-12-+
        """.trimIndent().lines().map { " $it" }
        assertEquals(expected, PositionText.board(PositionIds.parseXgid(xgid)))
    }

    @Test fun headingAndPlays() {
        val lines = listOf(
            PositionShare.Line("1. 13/2", -0.154f, 0f, Severity.NONE, false, depth = "4-ply", probs = listOf(0.4333f, 0.0425f, 0.0005f, 0.0625f, 0.0008f)),
            PositionShare.Line("2. 13/7 10/5", -0.334f, -0.179f, Severity.NONE, false, depth = "4-ply"),
        )
        val t = PositionText.of(xgid, lines, "PureTD 4-ply", "Backgammon PlyGround 0.4.1").lines()
        assertEquals(xgid, t[0])
        assertEquals("Score is X:0 O:0 3 pt.(s) match.", t[2])
        assertTrue(t.contains("Pip count  X: 138  O: 125 X-O: 0-0/3"))
        assertTrue(t.contains("Cube: 1"))
        assertTrue(t.contains("X to play 65"))
        assertTrue(t.contains("    1. 4-ply       13/2                         eq:-0.154"))
        assertTrue(t.contains("      Player:   43.33% (G:4.25% B:0.05%)"))
        assertTrue(t.contains("      Opponent: 56.67% (G:6.25% B:0.08%)"))
        assertTrue(t.contains("    2. 4-ply       13/7 10/5                    eq:-0.334 (-0.179)"))
        assertTrue(t.contains("Backgammon PlyGround 0.4.1, PureTD 4-ply, MET: Kazaross XG2"))
    }

    @Test fun cubeDecision() {
        val id = "XGID=---a-BD-B-A-cF-a-b-d-bb---:1:1:1:00:0:0:0:3:6"
        val lines = listOf(
            PositionShare.Line("No double", 0.409f, 0f, Severity.NONE, false),
            PositionShare.Line("Double, take", 0.343f, -0.066f, Severity.NONE, false),
            PositionShare.Line("Double, pass", 1.0f, 0.591f, Severity.NONE, false),
            PositionShare.Line("Chances: …", 0f, 0f, Severity.NONE, false, note = true, probs = listOf(0.6148f, 0.1055f, 0.004f, 0.0233f, 0.0002f)),
        )
        val t = PositionText.of(id, lines, null, "Backgammon PlyGround").lines()
        assertTrue(t.contains("Cube: 2, X own cube"))
        assertTrue(t.contains("X on roll, cube action"))
        assertTrue(t.contains("Player Winning Chances:   61.48% (G:10.55% B:0.40%)"))
        assertTrue(t.contains("       Double/Take:   +0.343 (-0.066)"))
        assertTrue(t.contains("Best Cube action: No double / Take"))
        // O owns the cube: X cannot double.
        val owned = PositionText.of(id.replace(":1:1:1:00:", ":1:-1:1:00:"), lines, null, "").lines()
        assertTrue(owned.contains("Best Cube action: Cube not available"))
    }
}
