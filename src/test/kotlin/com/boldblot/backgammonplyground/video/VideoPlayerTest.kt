package com.boldblot.backgammonplyground.video

import com.boldblot.backgammonplyground.core.Stamp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

/**
 * Against the system's libmpv, with two short videos made by ffmpeg; skipped without them. With -Dplyground.requireLibmpv=true
 * (the Windows workflow, which tests the packaged DLLs) a library that does not load fails the test instead of skipping it.
 */
class VideoPlayerTest {
    private val require = System.getProperty("plyground.requireLibmpv") == "true"

    private fun available(player: VideoPlayer) {
        if (require) assertEquals("libmpv must load", null, player.unavailable)
        else assumeTrue("libmpv", player.unavailable == null)
    }

    @get:Rule val folder = TemporaryFolder()

    private fun video(name: String, colour: String): File {
        val out = File(folder.root, name)
        val made = runCatching {
            ProcessBuilder(
                "ffmpeg", "-v", "error", "-f", "lavfi", "-i", "color=c=$colour:s=320x180:r=25:d=4", "-pix_fmt", "yuv420p", out.path,
            ).inheritIO().start().waitFor() == 0
        }.getOrDefault(false)
        if (require) assertTrue("ffmpeg made $name", made) else assumeTrue("ffmpeg", made)
        return out
    }

    private fun await(what: String, check: () -> Boolean) {
        val end = System.currentTimeMillis() + 10_000
        while (!check()) {
            assertTrue("timed out: $what", System.currentTimeMillis() < end)
            Thread.sleep(20)
        }
    }

    /** The picture's middle pixel as (red, green, blue). */
    private fun middle(player: VideoPlayer): Triple<Int, Int, Int> {
        val b = player.frame.value!!.bitmap
        val c = b.getColor(b.width / 2, b.height / 2)
        return Triple((c shr 16) and 0xff, (c shr 8) and 0xff, c and 0xff)
    }

    @Test
    fun playsSeeksAndCrossesFiles() {
        val red = video("first file ą.mp4", "red")
        val blue = video("second.mp4", "blue")
        VideoPlayer(silent = true).use { player ->
            available(player)
            player.setSize(320, 180)
            player.setFiles(listOf(red.path, blue.path))
            await("the first file") { player.state.value.length > 3000 && player.frame.value != null }
            assertEquals(null, player.state.value.error)
            await("red") { middle(player).let { it.first > 200 && it.third < 60 } }
            // Opaque: a see-through picture shows what was on the screen before.
            player.frame.value!!.bitmap.let { assertEquals(0xff, (it.getColor(it.width / 2, it.height / 2) ushr 24) and 0xff) }

            player.seek(Stamp(0, 2000))
            await("2 s") { player.state.value.ms in 1900L..2100L }

            player.jump(-1000)
            await("1 s") { player.state.value.ms in 900L..1100L }

            player.jump(3500)
            await("into the second file") { player.state.value.file == 1 && player.state.value.ms in 300L..700L }
            await("blue") { middle(player).let { it.third > 200 && it.first < 60 } }

            player.jump(-1000)
            await("back into the first") { player.state.value.file == 0 && player.state.value.ms in 3300L..3700L }

            // Quick presses add up, though the video has not caught up with the one before.
            player.seek(Stamp(0, 1000))
            repeat(8) { player.jump(250) }
            await("eight quarters") { player.state.value.ms in 2900L..3100L }
            Thread.sleep(300)
            assertTrue("stayed at ${player.state.value.ms}", player.state.value.ms in 2900L..3100L)
            // Also back over the boundary, where the file before has to load first.
            player.seek(Stamp(1, 500))
            repeat(6) { player.jump(-250) }
            await("a second back into the first") { player.state.value.file == 0 && player.state.value.ms in 2900L..3100L }
            player.seek(Stamp(0, 3500))
            await("3.5 s") { player.state.value.ms in 3400L..3600L }

            player.step(forward = true)
            val before = player.state.value.ms
            await("a frame on") { player.state.value.ms in before + 20..before + 60 }

            player.setSpeed(2.0)
            player.seek(Stamp(0, 3000))
            player.playPause()
            await("playing on into the next file") { player.state.value.file == 1 && !player.state.value.paused }
            // Not only said to be playing: the time moves.
            await("and on through it") { player.state.value.ms > 500 }
        }
    }
    /**
     * The codecs of ordinary screen recordings (and the LGPL libmpv of the packages must play them all): each clip is made
     * with ffmpeg's encoder (skipped where ffmpeg lacks it) and must show its colour and give its length.
     */
    @Test
    fun playsTheCommonCodecs() {
        val clips = listOf(
            "h264.mp4" to listOf("-c:v", "libx264", "-c:a", "aac"),
            "hevc.mkv" to listOf("-c:v", "libx265", "-c:a", "libopus"),
            "vp9.webm" to listOf("-c:v", "libvpx-vp9", "-c:a", "libvorbis"),
            "av1.mp4" to listOf("-c:v", "libsvtav1", "-c:a", "aac"),
        )
        var played = 0
        for ((name, codec) in clips) {
            val out = File(folder.root, name)
            val made = runCatching {
                ProcessBuilder(
                    listOf("ffmpeg", "-v", "error", "-f", "lavfi", "-i", "color=c=green:s=320x180:r=25:d=3", "-f", "lavfi", "-i", "sine=d=3",
                        "-pix_fmt", "yuv420p", "-shortest") + codec + out.path,
                ).inheritIO().start().waitFor() == 0
            }.getOrDefault(false)
            if (!made) continue
            VideoPlayer(silent = true).use { player ->
                available(player)
                player.setSize(320, 180)
                player.setFiles(listOf(out.path))
                await("$name opens") { player.state.value.length > 2000 && player.frame.value != null }
                assertEquals(name, null, player.state.value.error)
                await("$name is green") { middle(player).let { it.second > 100 && it.first < 80 && it.third < 80 } }
                played++
            }
        }
        if (require) assertEquals("clips played", clips.size, played) else assumeTrue("no codec could be made", played > 0)
    }
    /** With a package's resources folder given, the player runs on the library bundled there (the LGPL build), not the system's. */
    @Test
    fun usesTheBundledLibraryWhenThePackageHasOne() {
        val res = System.getProperty("compose.application.resources.dir")
        assumeTrue("no package resources", res != null && File(res, "native/mpv/load-order.txt").isFile)
        VideoPlayer(silent = true).use { player ->
            available(player)
            val maps = File("/proc/self/maps").takeIf { it.isFile }?.readText()
            assumeTrue("Linux only", maps != null)
            assertTrue("the bundled libmpv is not the one loaded", maps!!.contains(File(res, "native/mpv/libmpv.so.2").canonicalPath))
        }
    }
}
