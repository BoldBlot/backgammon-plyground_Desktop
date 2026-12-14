package com.boldblot.backgammonplyground.video

import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import java.io.File

class VideoViewsTest {
    @get:Rule val folder = TemporaryFolder()

    @Test
    fun savesAndLoadsRoundTrip() {
        val store = File(folder.root, "nested/video-views.json")
        val video = File(folder.root, "match.mp4")
        val view = VideoView(rotation = 90, zoom = 2.5, panX = 0.125, panY = -0.075)

        val writer = VideoViews(store)
        assertEquals(VideoView(), writer.load(video.path))
        writer.save(video.path, view)

        // Fresh instance reads the persisted JSON from disk.
        val reader = VideoViews(store)
        assertEquals(view, reader.load(video.path))

        // Saving the default view removes the entry.
        reader.save(video.path, VideoView())
        assertEquals(VideoView(), VideoViews(store).load(video.path))
    }
}
