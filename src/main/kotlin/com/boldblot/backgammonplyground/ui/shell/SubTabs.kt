package com.boldblot.backgammonplyground.ui.shell

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.boldblot.backgammonplyground.ui.components.LocalToolIcons
import com.boldblot.backgammonplyground.ui.components.ToolButton
import com.boldblot.backgammonplyground.ui.components.Tooltip
import com.boldblot.backgammonplyground.ui.learning.TempMapState

/** The side panel's sub-tabs besides the view itself, in their order; [key] is how a closed one is remembered. */
enum class SubTabKind(val key: String, /** Short, to fit the side panel. */ val label: String, val title: String) {
    SUMMARY("summary", "Summary", "Summary"),
    TEMP_MAP(Tool.TEMP_MAP.key, "Temp. map", Tool.TEMP_MAP.title),
    RACE(Tool.RACE.key, "Race", Tool.RACE.title),
    PRACTICE("practice", "Practice", Tool.PRACTICE_TITLE),
    HITS("hits", "Hits", Tool.HITS_TITLE),
    QUEUE(Tool.QUEUE.key, "Queue", Tool.QUEUE.title);

    val tool: Tool? get() = Tool.entries.firstOrNull { it.key == key }
}

/**
 * The sub-tabs to show: what is [open] always; the others the view can offer ([offered]) unless the user [closed] them. A menu brings a
 * closed one back.
 */
fun subTabs(offered: Set<SubTabKind>, open: Set<SubTabKind>, closed: Set<String>): List<SubTabKind> =
    SubTabKind.entries.filter { it in open || it in offered && it.key !in closed }

/**
 * A part of a view with a sub-tab of its own: [content] takes the place of the view's panel; without it that panel shows the part.
 * [onWindow] moves it to a window, [onClose] ends it.
 */
class ViewTab(
    val kind: SubTabKind, val selected: Boolean, val onSelect: () -> Unit, val onClose: () -> Unit, val onWindow: (() -> Unit)? = null,
    val content: (@Composable () -> Unit)? = null,
)

/** The practice's sub-tab, while there is one. */
fun practiceTab(temp: TempMapState, shell: ShellState): List<ViewTab> =
    if (!temp.isOpen) emptyList()
    else listOf(ViewTab(if (temp.hits) SubTabKind.HITS else SubTabKind.PRACTICE, temp.front, onSelect = { shell.showView(); temp.front = true }, onClose = temp::close))

/**
 * The sub-tabs at the top of the side panel: the view itself, its [views], and the tools. They switch only what the panel shows. Views of a
 * position offer the learning tools; elsewhere the row is there only while something is open besides the view.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun SubTabs(shell: ShellState, kind: TabKind, views: List<ViewTab>, tool: Tool?, onView: () -> Unit) {
    val cmds = LocalCommands.current
    val settings by shell.app.settings.settings.collectAsState(initial = null)
    val learning = settings?.learningButton != false && (kind == TabKind.MATCH || kind == TabKind.POSITION || kind == TabKind.ANALYZE)
    val here = LocalTab.current?.tools.orEmpty()
    val offered = buildSet {
        views.forEach { add(it.kind) }
        if (learning) {
            add(SubTabKind.TEMP_MAP); add(SubTabKind.RACE)
            if (cmds.enabled(Cmd.TEMP_PRACTICE)) add(SubTabKind.PRACTICE)
            if (cmds.enabled(Cmd.TEMP_HITS)) add(SubTabKind.HITS)
        }
    }
    val open = views.filter { it.selected || it.content == null }.map { it.kind } + here.mapNotNull { t -> SubTabKind.entries.firstOrNull { it.tool == t } }
    val shown = subTabs(offered, open.toSet(), shell.closedSubTabs)
    if (shown.isEmpty()) return
    val picked = views.firstOrNull { it.selected }.takeIf { tool == null }
    Row(
        Modifier.fillMaxWidth().heightIn(min = 38.dp).background(MaterialTheme.colorScheme.surfaceContainer).padding(start = 6.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        FlowRow(Modifier.weight(1f), horizontalArrangement = Arrangement.spacedBy(3.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
            val own = if (kind == TabKind.MATCH) "Review" else if (kind == TabKind.PLAY) "Game" else kind.title
            SubTab(own, own, tool == null && picked == null, onClose = null) { onView(); shell.showView() }
            for (k in shown) {
                val view = views.firstOrNull { it.kind == k }
                val t = k.tool
                val out = t != null && shell.tool(t).let { it.open && it.out }
                SubTab(
                    if (out) "${k.label} ↗" else k.label, k.title, if (t != null) t == tool else view != null && view === picked,
                    onClose = {
                        if (t != null) shell.closeTool(t) else view?.onClose?.invoke()
                        shell.closeSubTab(k)
                    },
                ) {
                    when {
                        t != null -> {
                            // The map ends a practice, whose values it would give away.
                            if (t == Tool.TEMP_MAP) views.firstOrNull { it.content == null }?.onClose?.invoke()
                            shell.openTool(t, inTab = true)
                        }
                        view != null -> view.onSelect()
                        else -> cmds.run(if (k == SubTabKind.HITS) Cmd.TEMP_HITS else Cmd.TEMP_PRACTICE)
                    }
                }
            }
        }
        val window: (() -> Unit)? = if (tool != null) ({ shell.moveTool(tool, out = true) }) else picked?.onWindow
        // Its place is kept where there is none to offer, so that the sub-tabs stay where they are.
        Box(Modifier.width(34.dp), contentAlignment = Alignment.Center) {
            if (window != null) CompositionLocalProvider(LocalToolIcons provides 16) {
                ToolButton(Icons.AutoMirrored.Filled.OpenInNew, "Open ${tool?.title ?: picked?.kind?.title.orEmpty()} in a window", iconOnly = true, onClick = window)
            }
        }
    }
}

@Composable
private fun SubTab(label: String, title: String, on: Boolean, onClose: (() -> Unit)?, go: () -> Unit) {
    val shape = RoundedCornerShape(5.dp)
    val colours = MaterialTheme.colorScheme
    val ink = if (on) colours.onSecondaryContainer else colours.onSurfaceVariant
    Row(
        Modifier.height(24.dp).clip(shape).background(if (on) colours.secondaryContainer else colours.surfaceContainerLow)
            .border(1.dp, if (on) colours.primary else colours.outline, shape).clickable(onClick = go).padding(start = 6.dp, end = if (onClose == null) 6.dp else 1.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val text: @Composable () -> Unit = {
            Text(label, maxLines = 1, style = MaterialTheme.typography.labelMedium, fontWeight = if (on) FontWeight.SemiBold else FontWeight.Normal, color = ink)
        }
        if (label == title) text() else Tooltip(title) { text() }
        onClose?.let {
            Box(Modifier.size(17.dp).clip(RoundedCornerShape(3.dp)).clickable(onClick = it), contentAlignment = Alignment.Center) {
                Icon(Icons.Default.Close, "Close $title", Modifier.size(12.dp), tint = ink)
            }
        }
    }
}
