package com.boldblot.backgammonplyground.ui.learning

import com.boldblot.backgammonplyground.ui.shell.LocalShell
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import com.boldblot.backgammonplyground.PlyGroundApp
import com.boldblot.backgammonplyground.ui.shell.Cmd
import com.boldblot.backgammonplyground.ui.shell.RegisterCommand
import com.boldblot.backgammonplyground.ui.shell.SubTabKind

/**
 * The learning tools of one screen on the main board: the practice and "Mark the rolls that hit" open in the side panel
 * in place of the screen's own content ([TempMapPanel]); the Temperature map has a window of its own, which follows the
 * screen's position; the Match equity table is [Cmd.MET_TABLE]. A request is null while the screen has no position for
 * the tool.
 */
@Composable
fun rememberTempMap(app: PlyGroundApp): TempMapState {
    val scope = rememberCoroutineScope()
    return remember(app) { TempMapState(app, scope) }
}

/** Offers the three tools to the Study menu and the toolbar's book button while the screen is on show. */
@Composable
fun RegisterLearning(temp: TempMapState, depth: Int, map: TempRequest?, practice: TempRequest?, hits: TempRequest?) {
    val shell = LocalShell.current
    OfferTempMap(map, hidden = temp.isOpen && !temp.showsValues)
    RegisterCommand(Cmd.TEMP_MAP, enabled = map != null) { temp.close(); shell.openTempMap() }
    RegisterCommand(Cmd.TEMP_PRACTICE, enabled = practice != null) { practice?.let { shell.reviveSubTab(SubTabKind.PRACTICE); shell.showView(); temp.open(it, depth) } }
    RegisterCommand(Cmd.TEMP_HITS, enabled = hits != null) { hits?.let { shell.reviveSubTab(SubTabKind.HITS); shell.showView(); temp.open(it, depth) } }
}

/** Gives the Temperature map's window the position of the screen on show. */
@Composable
fun OfferTempMap(map: TempRequest?, hidden: Boolean = false) {
    val shell = LocalShell.current
    SideEffect {
        shell.tempSource = map
        shell.tempHidden = hidden
    }
    DisposableEffect(shell) { onDispose { shell.tempSource = null; shell.tempHidden = false } }
}
