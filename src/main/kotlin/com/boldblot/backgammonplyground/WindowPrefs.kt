package com.boldblot.backgammonplyground

import java.io.File
import java.util.Properties

/** The window's size, position and maximized state, remembered between runs (a small file in the data folder). */
object WindowPrefs {
    /** The main window can't get smaller than this: room for the board and the side panel. */
    const val MIN_WIDTH = 900
    const val MIN_HEIGHT = 600

    data class Saved(val width: Int, val height: Int, val x: Int?, val y: Int?, val maximized: Boolean)

    /** [name] is a separate window's; none is the main window's. */
    private fun file(name: String?) = DataDirs.file(if (name == null) "window.properties" else "window-$name.properties")

    fun load(name: String? = null, minWidth: Int = MIN_WIDTH, minHeight: Int = MIN_HEIGHT): Saved? = runCatching {
        val p = Properties().also { pr -> file(name).inputStream().use { pr.load(it) } }
        Saved(
            p.getProperty("width").toInt().coerceIn(minWidth, 10_000), p.getProperty("height").toInt().coerceIn(minHeight, 10_000),
            p.getProperty("x")?.toIntOrNull(), p.getProperty("y")?.toIntOrNull(), p.getProperty("maximized") == "true",
        )
    }.getOrNull()

    fun save(s: Saved, name: String? = null) {
        runCatching {
            val p = Properties()
            p["width"] = s.width.toString(); p["height"] = s.height.toString(); p["maximized"] = s.maximized.toString()
            s.x?.let { p["x"] = it.toString() }; s.y?.let { p["y"] = it.toString() }
            file(name).outputStream().use { p.store(it, "Backgammon PlyGround window") }
        }
    }
}

/** How the toolbar's buttons look: the size of the icons, in dp. */
enum class ToolbarIcons(val label: String, val size: Int) { SMALL("Small", 16), MEDIUM("Medium", 20), LARGE("Large", 26) }

/** How the lists look: My positions and the Match Library. Sizes are in dp. */
data class ListPrefs(
    /** My positions as board tiles instead of a table, and how wide a tile is. */
    val tiles: Boolean = false, val tileSize: Int = 180,
    val preview: Boolean = true, val previewWidth: Int = 380,
    /** The filter section of My positions' sidebar is unfolded. */
    val filtersOpen: Boolean = true,
    /** The Match Library's columns, in order: "NAME:width", a hidden one with "-" before it. Empty: as made. */
    val columns: String = "",
    val libraryPreview: Boolean = true, val libraryPreviewWidth: Int = 360, val libraryPreviewHeight: Int = 260,
)

/** The View menu's choices, remembered between runs (a small file in the data folder). */
object ViewPrefs {
    data class Saved(
        val panel: Boolean = true, val toolbar: Boolean = true,
        /** The lists shown in windows of their own instead of tabs. */
        val ownWindows: Set<String> = emptySet(),
        val toolbarIcons: ToolbarIcons = ToolbarIcons.SMALL,
        /** Names beside the toolbar's icons, where there is room. */
        val toolbarNames: Boolean = true,
        /** What can be done in the view on show, in the status bar. */
        val hints: Boolean = true,
        /** The side panel's width in dp where the user dragged it, by the kind of view. */
        val panelWidths: Map<String, Int> = emptyMap(),
        /** The matches opened last, newest first. */
        val recent: List<Long> = emptyList(),
        /** A review's analysis under the board instead of under the list of moves. */
        val analysisUnder: Boolean = false,
        /** The list of moves' part of the side panel, in percent, and the height of the analysis under the board, in dp. */
        val listShare: Int = 50, val analysisHeight: Int = 230,
        /** Analyze Position's setup part of the side panel, in percent; 0: as tall as it is. */
        val setupShare: Int = 0,
        val lists: ListPrefs = ListPrefs(),
        /** Statistics → Games as a dashboard, else as cards in two columns. */
        val statsDashboard: Boolean = true,
        /** The tabs of the last time any were open (File → Reopen last tabs). */
        val lastTabs: String = "",
        /** The tool windows shown as windows instead of docked in the side panel. */
        val toolsOut: Set<String> = emptySet(),
        /** The side panel's sub-tabs the user closed, until a menu opens them again. */
        val closedSubTabs: Set<String> = emptySet(),
    )

    private val file get() = DataDirs.file("view.properties")

    fun read(p: Properties): Saved = Saved(
        panel = p.getProperty("panel") != "false", toolbar = p.getProperty("toolbar") != "false",
        ownWindows = p.getProperty("ownWindows").orEmpty().split(',').filter { it.isNotBlank() }.toSet(),
        toolbarIcons = ToolbarIcons.entries.firstOrNull { it.name == p.getProperty("toolbarIcons") } ?: ToolbarIcons.SMALL,
        toolbarNames = p.getProperty("toolbarNames") != "false", hints = p.getProperty("hints") != "false",
        panelWidths = p.getProperty("panelWidths").orEmpty().split(',').mapNotNull { e ->
            val (k, w) = e.split(':').takeIf { it.size == 2 } ?: return@mapNotNull null
            w.toIntOrNull()?.let { k to it }
        }.toMap(),
        recent = p.getProperty("recent").orEmpty().split(',').mapNotNull { it.toLongOrNull() },
        analysisUnder = p.getProperty("analysisUnder") == "true",
        listShare = p.getProperty("listShare")?.toIntOrNull() ?: 50, analysisHeight = p.getProperty("analysisHeight")?.toIntOrNull() ?: 230,
        setupShare = p.getProperty("setupShare")?.toIntOrNull()?.coerceIn(0, 85) ?: 0,
        statsDashboard = p.getProperty("statsDashboard") != "false",
        lastTabs = p.getProperty("lastTabs").orEmpty(),
        toolsOut = p.getProperty("toolsOut").orEmpty().split(',').filter { it.isNotBlank() }.toSet(),
        closedSubTabs = p.getProperty("closedSubTabs").orEmpty().split(',').filter { it.isNotBlank() }.toSet(),
        lists = ListPrefs().let { d ->
            fun int(k: String, v: Int) = p.getProperty(k)?.toIntOrNull() ?: v
            ListPrefs(
                tiles = p.getProperty("tiles") == "true", tileSize = int("tileSize", d.tileSize).coerceIn(120, 320),
                preview = p.getProperty("preview") != "false", previewWidth = int("previewWidth", d.previewWidth),
                filtersOpen = p.getProperty("filtersOpen") != "false", columns = p.getProperty("libraryColumns").orEmpty(),
                libraryPreview = p.getProperty("libraryPreview") != "false",
                libraryPreviewWidth = int("libraryPreviewWidth", d.libraryPreviewWidth), libraryPreviewHeight = int("libraryPreviewHeight", d.libraryPreviewHeight),
            )
        },
    )

    fun write(s: Saved): Properties = Properties().also { p ->
        p["panel"] = s.panel.toString(); p["toolbar"] = s.toolbar.toString()
        p["ownWindows"] = s.ownWindows.joinToString(",")
        p["toolbarIcons"] = s.toolbarIcons.name; p["toolbarNames"] = s.toolbarNames.toString(); p["hints"] = s.hints.toString()
        p["panelWidths"] = s.panelWidths.entries.joinToString(",") { "${it.key}:${it.value}" }
        p["recent"] = s.recent.joinToString(",")
        p["analysisUnder"] = s.analysisUnder.toString(); p["listShare"] = s.listShare.toString(); p["analysisHeight"] = s.analysisHeight.toString()
        p["setupShare"] = s.setupShare.toString(); p["statsDashboard"] = s.statsDashboard.toString()
        p["lastTabs"] = s.lastTabs; p["toolsOut"] = s.toolsOut.joinToString(","); p["closedSubTabs"] = s.closedSubTabs.joinToString(",")
        val l = s.lists
        p["tiles"] = l.tiles.toString(); p["tileSize"] = l.tileSize.toString(); p["preview"] = l.preview.toString(); p["previewWidth"] = l.previewWidth.toString()
        p["filtersOpen"] = l.filtersOpen.toString(); p["libraryColumns"] = l.columns; p["libraryPreview"] = l.libraryPreview.toString()
        p["libraryPreviewWidth"] = l.libraryPreviewWidth.toString(); p["libraryPreviewHeight"] = l.libraryPreviewHeight.toString()
    }

    private fun properties(): Properties = Properties().also { p -> runCatching { file.inputStream().use { p.load(it) } } }

    fun load(): Saved = runCatching { read(properties()) }.getOrDefault(Saved())

    /** Over what the file holds, so that the keys [Saved] doesn't have (the file dialogs' folders) stay. */
    fun save(s: Saved) = store(write(s))

    private fun store(changed: Properties) {
        runCatching {
            val p = properties().also { it.putAll(changed) }
            file.outputStream().use { p.store(it, "Backgammon PlyGround view") }
        }
    }

    /** The folder the last file dialog of this [kind] was left in, if it is still there. */
    fun folder(kind: DialogFolder): File? = properties().getProperty(kind.key)?.let(::File)?.takeIf { it.isDirectory }

    fun keepFolder(kind: DialogFolder, folder: File) = store(Properties().also { it[kind.key] = folder.absolutePath })
}

/** The file dialogs remember where to start: one folder for what is read, one for what is written. */
enum class DialogFolder(val key: String) { IMPORT("importFolder"), EXPORT("exportFolder") }
