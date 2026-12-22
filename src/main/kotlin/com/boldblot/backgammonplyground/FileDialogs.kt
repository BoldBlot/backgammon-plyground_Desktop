package com.boldblot.backgammonplyground

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import java.awt.EventQueue
import java.awt.FileDialog
import java.awt.Frame
import java.awt.Toolkit
import java.io.File
import javax.swing.JFileChooser
import kotlin.concurrent.thread

/** The file types the dialogs show, by extension; none: every file. */
object FileTypes {
    /** Match files; .txt too, as some sites save .mat exports under it. */
    val MATCHES = listOf("mat", "xg", "txt")
    /** What "Import positions" reads (matches among them go to the Match Library). */
    val POSITIONS = listOf("txt", "json", "mat", "xg", "xgid")
    val SET = listOf("txt")
    val VIDEO = listOf("mp4", "m4v", "mkv", "webm", "mov", "avi", "mpg", "mpeg", "ts", "mts", "m2ts", "flv", "wmv", "ogv", "3gp", "vob")

    /** Whether a file of this [name] is one of [types]. */
    fun matches(name: String, types: List<String>): Boolean = types.isEmpty() || name.substringAfterLast('.', "").lowercase() in types
}

/**
 * The system file dialogs: AWT's FileDialog (GTK's on Linux, Windows' own there). It can't choose a folder: on Linux GTK's
 * dialog is asked for through zenity, and where that isn't there a Swing chooser serves. Each starts in the folder last used
 * for importing or for exporting. They block until closed: call them from the UI thread.
 */
object FileDialogs {
    private val windows get() = System.getProperty("os.name").startsWith("Windows")

    fun open(title: String, types: List<String> = emptyList()): File? = load(title, types, many = false).firstOrNull()

    /** Several files at once (an empty list when cancelled). */
    fun openMany(title: String, types: List<String> = emptyList()): List<File> = load(title, types, many = true)

    private fun load(title: String, types: List<String>, many: Boolean): List<File> {
        val d = FileDialog(null as Frame?, title, FileDialog.LOAD)
        d.isMultipleMode = many
        ViewPrefs.folder(DialogFolder.IMPORT)?.let { d.directory = it.path }
        if (types.isNotEmpty()) {
            // Windows ignores the filter and takes the pattern in the file name's box instead.
            if (windows) d.file = types.joinToString(";") { "*.$it" }
            else d.setFilenameFilter { _, name -> FileTypes.matches(name, types) }
        }
        d.isVisible = true
        val files = d.files?.toList().orEmpty()
        files.firstOrNull()?.parentFile?.let { ViewPrefs.keepFolder(DialogFolder.IMPORT, it) }
        return files
    }

    fun save(title: String, suggestedName: String): File? {
        val d = FileDialog(null as Frame?, title, FileDialog.SAVE)
        ViewPrefs.folder(DialogFolder.EXPORT)?.let { d.directory = it.path }
        d.file = suggestedName
        d.isVisible = true
        val file = d.file?.let { File(d.directory, it) }
        file?.parentFile?.let { ViewPrefs.keepFolder(DialogFolder.EXPORT, it) }
        return file
    }

    private var choosingFolder = false

    /** A folder to write into. */
    fun folder(title: String): File? {
        if (choosingFolder) return null
        choosingFolder = true
        try {
            val start = ViewPrefs.folder(DialogFolder.EXPORT)
            val gtk = if (windows) null else gtkFolder(title, start)
            val picked = if (gtk != null) gtk.folder else swingFolder(title, start)
            picked?.let { ViewPrefs.keepFolder(DialogFolder.EXPORT, it) }
            return picked
        } finally {
            choosingFolder = false
        }
    }

    /** What GTK's dialog answered: a folder, or nothing when cancelled. */
    private class Answer(val folder: File?)

    /** Null when GTK's dialog can't be shown this way. The app keeps painting while it is open. */
    private fun gtkFolder(title: String, start: File?): Answer? {
        val command = listOfNotNull("zenity", "--file-selection", "--directory", "--title=$title", start?.let { "--filename=${it.path}/" })
        val process = runCatching { ProcessBuilder(command).redirectError(ProcessBuilder.Redirect.DISCARD).start() }.getOrNull() ?: return null
        var out = ""
        var code = -1
        fun read() {
            out = process.inputStream.bufferedReader().readText().trim()
            code = process.waitFor()
        }
        if (EventQueue.isDispatchThread()) {
            val loop = Toolkit.getDefaultToolkit().systemEventQueue.createSecondaryLoop()
            thread(isDaemon = true) {
                runCatching(::read)
                // Queued, so it runs inside the loop, never before it is entered.
                EventQueue.invokeLater { loop.exit() }
            }
            loop.enter()
        } else read()
        return when (code) {
            0 -> Answer(out.takeIf { it.isNotEmpty() }?.let(::File))
            1 -> Answer(null)
            else -> null
        }
    }

    private fun swingFolder(title: String, start: File?): File? {
        val c = JFileChooser(start).apply {
            dialogTitle = title
            fileSelectionMode = JFileChooser.DIRECTORIES_ONLY
        }
        return if (c.showOpenDialog(null) == JFileChooser.APPROVE_OPTION) c.selectedFile else null
    }
}

/** What Android's activity-result launchers were: call [launch] to show the dialog; the result goes to the callback. */
class FileLauncher<I>(private val action: (I) -> Unit) {
    fun launch(input: I) = action(input)
}

@Composable
fun rememberOpenFile(title: String, types: List<String> = emptyList(), onPicked: (File) -> Unit): FileLauncher<Unit> {
    val cb = rememberUpdatedState(onPicked)
    return remember(title) { FileLauncher<Unit> { FileDialogs.open(title, types)?.let(cb.value) } }
}

/** The input is the suggested file name. */
@Composable
fun rememberSaveFile(title: String, onPicked: (File) -> Unit): FileLauncher<String> {
    val cb = rememberUpdatedState(onPicked)
    return remember(title) { FileLauncher<String> { name -> FileDialogs.save(title, name)?.let(cb.value) } }
}

@Composable
fun rememberPickFolder(title: String, onPicked: (File) -> Unit): FileLauncher<Unit> {
    val cb = rememberUpdatedState(onPicked)
    return remember(title) { FileLauncher<Unit> { FileDialogs.folder(title)?.let(cb.value) } }
}
