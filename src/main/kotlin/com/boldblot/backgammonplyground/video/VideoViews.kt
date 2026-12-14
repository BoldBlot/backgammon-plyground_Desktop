package com.boldblot.backgammonplyground.video

import com.boldblot.backgammonplyground.AppLog
import com.boldblot.backgammonplyground.DataDirs
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.File
import java.nio.file.Files
import java.nio.file.StandardCopyOption

/** Per-video view adjustments: clockwise [rotation] in degrees (0/90/180/270), [zoom] (1.0..8.0), and display pan. */
@Serializable
data class VideoView(
    val rotation: Int = 0,
    val zoom: Double = 1.0,
    val panX: Double = 0.0,
    val panY: Double = 0.0,
)

/**
 * Remembers each video's [VideoView] (keyed by the first file's absolute path) in a JSON map in the app data folder.
 */
class VideoViews(private val file: File = DataDirs.file("video-views.json")) {

    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }
    private var cache: MutableMap<String, VideoView>? = null

    @Synchronized
    fun load(firstFile: String): VideoView = entries()[keyOf(firstFile)] ?: VideoView()

    @Synchronized
    fun save(firstFile: String, view: VideoView) {
        val map = entries()
        val key = keyOf(firstFile)
        if (view == VideoView()) {
            if (map.remove(key) == null) return
        } else {
            if (map[key] == view) return
            map[key] = view
        }
        write(map)
    }

    private fun keyOf(path: String): String = File(path).absolutePath

    private fun entries(): MutableMap<String, VideoView> {
        cache?.let { return it }
        val loaded = if (!file.isFile) mutableMapOf() else runCatching {
            json.decodeFromString<Map<String, VideoView>>(file.readText()).toMutableMap()
        }.onFailure { AppLog.error("Video views unreadable", it) }.getOrElse { mutableMapOf() }
        cache = loaded
        return loaded
    }

    private fun write(map: Map<String, VideoView>) {
        runCatching {
            file.parentFile?.mkdirs()
            val part = File(file.parentFile, file.name + ".part")
            part.writeText(json.encodeToString(map))
            runCatching {
                Files.move(part.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE)
            }.onFailure {
                Files.move(part.toPath(), file.toPath(), StandardCopyOption.REPLACE_EXISTING)
            }
        }.onFailure { AppLog.error("Video views could not be written", it) }
    }

    companion object {
        val default = VideoViews()
    }
}
