package com.boldblot.backgammonplyground.ui.shell

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.lifecycle.ViewModelStore
import androidx.lifecycle.ViewModelStoreOwner
import androidx.navigation.NavHostController

/** What a tab of the main window shows. [title] is its name until the view knows a better one. */
enum class TabKind(val title: String) {
    PLAY("Play"), PRACTICE("Practice"), LIBRARY("Match Library"), POSITIONS("My positions"), STATISTICS("Statistics"),
    MATCH("Match"), POSITION("Position"), ANALYZE("Set up position"), QUIZ("Quiz"), SET("Set"), DEEP_DIVE("Deep dive"), TRANSCRIPTION("Transcription");

    /** A list, which can also have a window of its own; the others are views of the board. */
    val isList: Boolean get() = this == LIBRARY || this == POSITIONS || this == STATISTICS
}

/** The empty start of a tab's history; getting back to it closes the tab. */
const val ROOT_ROUTE = "root"

/** A tab of the main window. A board tab has its own history ([nav]) and keeps its views' state while another tab is on show. */
class WorkTab(val key: String, val kind: TabKind, /** The tab this one was opened from. */ var parent: String? = null) {
    var title by mutableStateOf(kind.title)
    /** The name the user gave the tab; null: [title]. */
    var name by mutableStateOf<String?>(null)
    /** The tab's name as it is shown. */
    val label: String get() = name ?: title
    /** The route that brings the tab back as it is now (File → Reopen last tabs); null: nothing would (a quiz, a deep dive). */
    var place by mutableStateOf<String?>(null)
    /** The tool on show in this tab in place of the view's own panel (null: the view's). */
    var dockTab by mutableStateOf<Tool?>(null)
    /** The tools opened in this tab, each with a sub-tab. */
    val tools = mutableStateListOf<Tool>()
    /** What a list keeps while another tab is on show (see [rememberInTab]). */
    val kept = HashMap<String, Any>()
    val owner = object : ViewModelStoreOwner { override val viewModelStore = ViewModelStore() }
    var nav: NavHostController? = null
    var graph: androidx.navigation.NavGraph? = null
    /** Routes asked for, which the tab goes to once it is on show. */
    val requests = mutableStateListOf<String>()
    /** It has shown a view: back at [ROOT_ROUTE] it can close. */
    var entered = false
}

val LocalTab = staticCompositionLocalOf<WorkTab?> { null }

/** [make]'s value, the same one for as long as the tab is open, also while other tabs are on show; in a window of its own, for as long as that is. */
@androidx.compose.runtime.Composable
fun <T : Any> rememberInTab(key: String, make: () -> T): T {
    val tab = LocalTab.current
    @Suppress("UNCHECKED_CAST")
    return androidx.compose.runtime.remember(tab) { if (tab == null) make() else tab.kept.getOrPut(key, make) as T }
}

/** A tab to open again: its [place] is a route, or a list's key; [name] is what the user called it, [title] what the view did. */
data class SavedTab(val place: String, val name: String?, val front: Boolean, val title: String? = null)

/** The tabs in one line of the view's file, and back. */
fun encodeTabs(tabs: List<SavedTab>): String = tabs.joinToString(" ") { t ->
    listOf(t.place, t.name.orEmpty(), if (t.front) "front" else "", t.title.orEmpty()).joinToString("|") { java.net.URLEncoder.encode(it, Charsets.UTF_8) }
}

fun decodeTabs(text: String): List<SavedTab> = text.split(' ').filter { it.isNotBlank() }.mapNotNull { e ->
    val parts = runCatching { e.split('|').map { java.net.URLDecoder.decode(it, Charsets.UTF_8) } }.getOrNull()?.takeIf { it.size in 3..4 && it[0].isNotBlank() }
    parts?.let { SavedTab(it[0], it[1].ifBlank { null }, it[2] == "front", it.getOrNull(3)?.ifBlank { null }) }
}

/**
 * How wide each tab is in a row of [room]: as wide as its name needs ([natural]) while they all fit; else the widest give up room first,
 * so that short names stay whole.
 */
fun tabWidths(natural: List<Int>, room: Int): List<Int> {
    if (natural.sum() <= room || natural.isEmpty()) return natural
    var left = room
    var most = 0
    val byWidth = natural.sorted()
    for ((i, w) in byWidth.withIndex()) {
        most = left / (byWidth.size - i)
        if (w > most) break
        left -= w
    }
    return natural.map { it.coerceAtMost(most) }
}

/** Which tab a route belongs to: its key and kind. */
fun tabFor(route: String): Pair<String, TabKind> {
    fun arg(prefix: String) = route.removePrefix(prefix).substringBefore('/').substringBefore('?')
    return when {
        route.startsWith("review/") -> "match-${arg("review/")}" to TabKind.MATCH
        route.startsWith("practice/") -> "practice-${arg("practice/")}" to TabKind.PRACTICE
        route.startsWith("deepdive/") -> "deepdive-${arg("deepdive/")}" to TabKind.DEEP_DIVE
        route.startsWith("sets/") -> "set-${arg("sets/")}" to TabKind.SET
        route.startsWith("transcribe") -> "transcription" to TabKind.TRANSCRIPTION
        route.startsWith("positions/quiz/") || route.startsWith("gamequiz") || route.startsWith("setquiz/") -> "quiz" to TabKind.QUIZ
        route.startsWith("positions/item/") || route.startsWith("blunder/") -> "position" to TabKind.POSITION
        route == "position" -> "analyze" to TabKind.ANALYZE
        else -> PLAY_TAB to TabKind.PLAY
    }
}

const val PLAY_TAB = "play"

/** A match opened from the library, with nothing said about where to start. */
fun plainReview(id: Long) = "review/$id?game=1"

/** The main window's tabs: Play, always there and first, and what was opened. */
class WorkTabs(/** Told when a tab has closed. */ private val onClosed: (WorkTab) -> Unit = {}) {
    val list = mutableStateListOf(WorkTab(PLAY_TAB, TabKind.PLAY))
    var current by mutableStateOf(PLAY_TAB)
        private set
    /** The tabs in the order they were last on show, for the one to go to when the current closes. */
    private val shown = ArrayList<String>().apply { add(PLAY_TAB) }

    val selected: WorkTab get() = list.first { it.key == current }

    operator fun get(key: String): WorkTab? = list.firstOrNull { it.key == key }

    fun select(key: String) {
        if (get(key) == null) return
        shown.remove(key)
        shown.add(key)
        current = key
    }

    /** Selects the tab of [key], opening it beside the current one if it isn't there. */
    fun show(key: String, kind: TabKind): WorkTab {
        val tab = get(key) ?: WorkTab(key, kind, parent = current).also { list.add(list.indexOfFirst { t -> t.key == current } + 1, it) }
        select(key)
        return tab
    }

    /** Shows [route] in its tab. A match that is open already stays where it was, unless a certain place in it is asked for. */
    fun open(route: String) {
        val (key, kind) = tabFor(route)
        val there = get(key) != null
        val tab = show(key, kind)
        if (there && kind == TabKind.MATCH && route == plainReview(key.removePrefix("match-").toLongOrNull() ?: -1L)) return
        if (kind == TabKind.POSITION || kind == TabKind.SET || kind == TabKind.ANALYZE || kind == TabKind.MATCH) tab.place = route
        tab.requests.add(route)
    }

    /** Play stays. The tab that was on show before comes back. */
    fun close(key: String) {
        val tab = get(key)?.takeIf { it.kind != TabKind.PLAY } ?: return
        shown.remove(key)
        if (current == key) current = shown.last()
        list.remove(tab)
        tab.owner.viewModelStore.clear()
        onClosed(tab)
    }

    /** What is open now, for [SavedTab]. */
    fun saved(): List<SavedTab> = list.filter { it.kind != TabKind.PLAY }.mapNotNull { t ->
        (if (t.kind.isList) t.key else t.place)?.let { SavedTab(it, t.name, t.key == current, t.title.takeIf { n -> n != t.kind.title }) }
    }

    /** Opens [tabs] again, those not open yet; the one that was in front comes to the front. */
    fun reopen(tabs: List<SavedTab>) {
        var front: String? = null
        for (s in tabs) {
            val listKind = TabKind.entries.firstOrNull { it.isList && it.name.equals(s.place, ignoreCase = true) }
            val key = if (listKind != null) s.place else tabFor(s.place).first
            if (get(key) == null) {
                // At the end of the row, in the order they had.
                select(list.last().key)
                if (listKind != null) show(key, listKind) else open(s.place)
                s.name?.let { get(key)?.name = it }
                s.title?.let { get(key)?.title = it }
                get(key)?.parent = null
            }
            if (s.front) front = key
        }
        front?.let(::select)
    }

    fun closeOthers(key: String) = list.map { it.key }.filter { it != key }.forEach(::close)

    /** The tab [by] places on, round the end. */
    fun step(by: Int) {
        val i = list.indexOfFirst { it.key == current }
        select(list[(i + by).mod(list.size)].key)
    }

    /** The app is closing: every tab's views end. */
    fun clear() = list.forEach { it.owner.viewModelStore.clear() }
}

/** A step of the path shown above the side panel; [go] is null for the view on show. */
data class PathStep(val label: String, val go: (() -> Unit)?)

val LocalPath = staticCompositionLocalOf<List<PathStep>> { emptyList() }

/** The name of the view [route] shows, for the path of a view opened over it. */
fun routeName(route: String?): String = when {
    route == null -> "Back"
    route == "game" -> "Game"
    route == START_ROUTE -> "Start"
    route.startsWith("review/") -> "Review"
    route.startsWith("practice/") -> "Practice"
    route.startsWith("positions/quiz/") || route.startsWith("gamequiz/") || route.startsWith("setquiz/") -> "Quiz"
    route.startsWith("gamequizmenu") -> "Quiz setup"
    route.startsWith("sets/") -> "Set"
    route.startsWith("positions/item/") || route.startsWith("blunder/") -> "Position"
    else -> "Back"
}

/** A match's name on its tab: who played, and to how many points. */
fun matchTitle(m: com.boldblot.backgammonplyground.data.MatchEntity): String {
    val names = com.boldblot.backgammonplyground.core.Opponent.watchedNames(m.cpuLevel)
    val who = if (names != null) "${names.first} – ${names.second}" else com.boldblot.backgammonplyground.core.Opponent.displayName(m.cpuLevel)
    return who + if (m.length > 0) " · ${m.length} pt" else " · money"
}

/** A position's name on its tab: its roll or the cube, and the score. */
fun positionTitle(p: com.boldblot.backgammonplyground.core.StudyPosition): String {
    val s = p.setup
    return positionTitle(p.dice?.highFirst?.joinToString(""), p.doubled, s.matchLength, s.score)
}

fun positionTitle(dice: String?, doubled: Boolean, matchLength: Int, score: List<Int>): String =
    (dice ?: if (doubled) "Take or pass" else "Cube") + if (matchLength > 0) " · ${score[0]}–${score[1]} to $matchLength" else " · money"

/** The list a tab's view comes from, where the path starts: the library for a match and a set, My positions for a position. */
fun homeOf(kind: TabKind): TabKind? = when (kind) {
    TabKind.MATCH, TabKind.SET -> TabKind.LIBRARY
    TabKind.POSITION -> TabKind.POSITIONS
    else -> null
}
