package com.boldblot.backgammonplyground.ui.learning

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import com.boldblot.backgammonplyground.PlyGroundApp
import com.boldblot.backgammonplyground.ui.shell.Cmd
import com.boldblot.backgammonplyground.ui.shell.RegisterCommand

/**
 * The learning tools of one screen on the main board: the Temperature map, its practice and "Mark the rolls that hit"
 * open in the side panel in place of the screen's own content ([TempMapPanel]); the Match equity table is
 * [Cmd.MET_TABLE]. A request is null while the screen has no position for the tool.
 */
@Composable
fun rememberTempMap(app: PlyGroundApp): TempMapState {
    val scope = rememberCoroutineScope()
    return remember(app) { TempMapState(app, scope) }
}

/** Offers the three tools to the Study menu and the toolbar's book button while the screen is on show. */
@Composable
fun RegisterLearning(temp: TempMapState, depth: Int, map: TempRequest?, practice: TempRequest?, hits: TempRequest?) {
    RegisterCommand(Cmd.TEMP_MAP, enabled = map != null) { map?.let { temp.open(it, depth) } }
    RegisterCommand(Cmd.TEMP_PRACTICE, enabled = practice != null) { practice?.let { temp.open(it, depth) } }
    RegisterCommand(Cmd.TEMP_HITS, enabled = hits != null) { hits?.let { temp.open(it, depth) } }
}
