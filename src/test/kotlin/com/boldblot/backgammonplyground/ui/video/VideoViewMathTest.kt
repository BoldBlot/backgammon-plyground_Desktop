package com.boldblot.backgammonplyground.ui.video

import com.boldblot.backgammonplyground.video.VideoView
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class VideoViewMathTest {

    @Test
    fun renderSizeSwapsOnQuarterTurns() {
        assertEquals(800 to 400, renderSize(800, 400, 0))
        assertEquals(400 to 800, renderSize(800, 400, 90))
        assertEquals(800 to 400, renderSize(800, 400, 180))
        assertEquals(400 to 800, renderSize(800, 400, 270))
        assertEquals(400 to 800, renderSize(800, 400, -90))
        assertEquals(800 to 400, renderSize(800, 400, 360))
    }

    @Test
    fun canvasToRenderPointMapsEachRotation() {
        // Canvas 800x400; test point near top-right (700, 50) and centre (400, 200).
        assertEquals(700.0 to 50.0, canvasToRenderPoint(700.0, 50.0, 800, 400, 0))
        // 90° CW: render top-left is at canvas top-right; (700, 50) -> (50, 100) in 400x800 render space.
        assertEquals(50.0 to 100.0, canvasToRenderPoint(700.0, 50.0, 800, 400, 90))
        // 180°: (700, 50) -> (100, 350) in 800x400 render space.
        assertEquals(100.0 to 350.0, canvasToRenderPoint(700.0, 50.0, 800, 400, 180))
        // 270° CW: render top-left is at canvas bottom-left; (700, 50) -> (350, 700) in 400x800 render space.
        assertEquals(350.0 to 700.0, canvasToRenderPoint(700.0, 50.0, 800, 400, 270))

        for (rot in listOf(0, 90, 180, 270)) {
            val (rw, rh) = renderSize(800, 400, rot)
            assertEquals(rw / 2.0 to rh / 2.0, canvasToRenderPoint(400.0, 200.0, 800, 400, rot))
        }
    }

    @Test
    fun canvasToRenderDeltaMapsEachRotation() {
        assertEquals(12.0 to -5.0, canvasToRenderDelta(12.0, -5.0, 0))
        assertEquals(-5.0 to -12.0, canvasToRenderDelta(12.0, -5.0, 90))
        assertEquals(-12.0 to 5.0, canvasToRenderDelta(12.0, -5.0, 180))
        assertEquals(5.0 to 12.0, canvasToRenderDelta(12.0, -5.0, 270))
    }

    @Test
    fun canvasToBitmapPixelHitsRotatedCorner() {
        assertNull(canvasToBitmapPixel(10f, 10f, 0, 400, 400, 800, 90))
        assertNull(canvasToBitmapPixel(10f, 10f, 800, 400, 0, 800, 90))
        // At 90°, canvas top-right (799, 0) corresponds to bitmap top-left (0, 0).
        assertEquals(0 to 0, canvasToBitmapPixel(799.5f, 0.5f, 800, 400, 400, 800, 90))
        // At 180°, canvas top-left (0, 0) corresponds to bitmap bottom-right (799, 399).
        assertEquals(799 to 399, canvasToBitmapPixel(0f, 0f, 800, 400, 800, 400, 180))
        // At 270°, canvas bottom-left (0, 399) corresponds to bitmap top-left (0, 0).
        assertEquals(0 to 0, canvasToBitmapPixel(0.5f, 399.5f, 800, 400, 400, 800, 270))
    }

    @Test
    fun clampPanRespectsZoomAndLetterboxing() {
        assertEquals(0.0 to 0.0, clampPan(0.2, -0.3, 1.0, 800, 400, 640, 360))
        // Unmeasured viewport preserves pan.
        assertEquals(0.2 to -0.3, clampPan(0.2, -0.3, 2.0, 0, 400, 640, 360))

        // Render 400x800 (rotated 90° from 800x400 canvas), 640x360 video fits to 400x225; at 2x -> 800x450.
        // Horizontal render axis exceeds 400 -> maxX = (800 - 400) / (2 * 800) = 0.25.
        // Vertical render axis 450 <= 800 -> maxY = 0.0.
        val (px, py) = clampPan(0.5, -0.5, 2.0, 400, 800, 640, 360)
        assertEquals(0.25, px, 1e-6)
        assertEquals(0.0, py, 1e-6)
    }

    @Test
    fun zoomViewKeepsPointUnderCursorFixedForAllRotations() {
        val canvasW = 800
        val canvasH = 400
        val videoW = 640
        val videoH = 360
        val cursorX = 560f
        val cursorY = 120f

        for (rot in listOf(0, 90, 180, 270)) {
            val start = VideoView(rotation = rot, zoom = 1.0)
            // Zoom well inside max so pan won't be clamped: use a mild cursor offset or zoom from 2.0 -> 2.4.
            val zoomedIn = zoomView(start, -5f, cursorX, cursorY, canvasW, canvasH, videoW, videoH)
            assertTrue("zoomed in at rot=$rot", zoomedIn.zoom > 1.5)

            // Verify with a point near centre that does not hit clamp boundaries (at 4x zoom both axes fill the viewport).
            val cx = 440f
            val cy = 220f
            val base = VideoView(rotation = rot, zoom = 4.0)
            val next = zoomView(base, -1f, cx, cy, canvasW, canvasH, videoW, videoH)
            val (rw, rh) = renderSize(canvasW, canvasH, rot)
            val (rx, ry) = canvasToRenderPoint(cx.toDouble(), cy.toDouble(), canvasW, canvasH, rot)
            val (w0, h0) = fittedSize(rw, rh, videoW, videoH)
            val uBefore = (rx - rw / 2.0) / (w0 * base.zoom) - base.panX
            val vBefore = (ry - rh / 2.0) / (h0 * base.zoom) - base.panY
            val uAfter = (rx - rw / 2.0) / (w0 * next.zoom) - next.panX
            val vAfter = (ry - rh / 2.0) / (h0 * next.zoom) - next.panY
            assertEquals("u fixed at rot=$rot", uBefore, uAfter, 1e-9)
            assertEquals("v fixed at rot=$rot", vBefore, vAfter, 1e-9)

            // Zooming all the way out resets pan to zero while keeping rotation.
            val reset = zoomView(zoomedIn, 20f, cx, cy, canvasW, canvasH, videoW, videoH)
            assertEquals(VideoView(rotation = rot), reset)
        }
    }

    @Test
    fun panViewMovesPictureWithDragInEveryRotation() {
        val canvasW = 600
        val canvasH = 600
        val videoW = 600
        val videoH = 600
        // At 4x zoom on a square viewport, plenty of room to pan without clamping.
        for (rot in listOf(0, 90, 180, 270)) {
            val base = VideoView(rotation = rot, zoom = 4.0)
            val panned = panView(base, deltaX = 24f, deltaY = -12f, canvasW, canvasH, videoW, videoH)
            val (expectedDx, expectedDy) = canvasToRenderDelta(24.0, -12.0, rot)
            val scale = 600.0 * 4.0
            assertEquals(expectedDx / scale, panned.panX, 1e-9)
            assertEquals(expectedDy / scale, panned.panY, 1e-9)
        }
        // Zoom = 1.0 ignores pan.
        val unzoomed = VideoView(rotation = 90, zoom = 1.0)
        assertEquals(unzoomed, panView(unzoomed, 20f, 20f, canvasW, canvasH, videoW, videoH))
    }

    @Test
    fun rotateView90AdvancesAndReclampsPan() {
        val start = VideoView(rotation = 0, zoom = 2.0, panX = 0.2, panY = 0.25)
        val r90 = rotateView90(start, 800, 400, 640, 360)
        assertEquals(90, r90.rotation)
        assertEquals(0.2, r90.panX, 1e-9)
        assertEquals(0.0, r90.panY, 1e-9)
        assertEquals(180, rotateView90(r90, 800, 400, 640, 360).rotation)
        assertEquals(270, rotateView90(r90.copy(rotation = 180), 800, 400, 640, 360).rotation)
        assertEquals(0, rotateView90(r90.copy(rotation = 270), 800, 400, 640, 360).rotation)
    }

    @Test
    fun sliderMappingIsLogarithmicAndClamped() {
        assertEquals(0f, zoomToSlider(1.0), 1e-6f)
        assertEquals(0f, zoomToSlider(0.5), 1e-6f)
        assertEquals(1f, zoomToSlider(8.0), 1e-6f)
        assertEquals(1f, zoomToSlider(12.0), 1e-6f)
        assertEquals(1.0 / 3.0, zoomToSlider(2.0).toDouble(), 1e-6)
        assertEquals(2.0 / 3.0, zoomToSlider(4.0).toDouble(), 1e-6)

        assertEquals(1.0, sliderToZoom(0f), 1e-6)
        assertEquals(1.0, sliderToZoom(-0.5f), 1e-6)
        assertEquals(8.0, sliderToZoom(1f), 1e-6)
        assertEquals(8.0, sliderToZoom(1.5f), 1e-6)
        assertEquals(2.0, sliderToZoom(1f / 3f), 1e-5)
        assertEquals(4.0, sliderToZoom(2f / 3f), 1e-5)
        // Equal slider increments give smaller zoom deltas near 1x than near 8x.
        assertTrue(sliderToZoom(0.1f) - sliderToZoom(0.0f) < sliderToZoom(1.0f) - sliderToZoom(0.9f))
    }

    @Test
    fun zoomViewAtCentreKeepsCentrePointFixedAndResetsPanAtOne() {
        val canvasW = 800
        val canvasH = 400
        val videoW = 640
        val videoH = 360
        for (rot in listOf(0, 90, 180, 270)) {
            val base = VideoView(rotation = rot, zoom = 4.0, panX = 0.1, panY = -0.05)
            val zoomedIn = zoomViewAtCentre(base, 6.0, canvasW, canvasH, videoW, videoH)
            val (rw, rh) = renderSize(canvasW, canvasH, rot)
            val (rx, ry) = canvasToRenderPoint(canvasW / 2.0, canvasH / 2.0, canvasW, canvasH, rot)
            val (w0, h0) = fittedSize(rw, rh, videoW, videoH)
            val uBefore = (rx - rw / 2.0) / (w0 * base.zoom) - base.panX
            val vBefore = (ry - rh / 2.0) / (h0 * base.zoom) - base.panY
            val uAfter = (rx - rw / 2.0) / (w0 * zoomedIn.zoom) - zoomedIn.panX
            val vAfter = (ry - rh / 2.0) / (h0 * zoomedIn.zoom) - zoomedIn.panY
            assertEquals("u fixed at centre rot=$rot", uBefore, uAfter, 1e-9)
            assertEquals("v fixed at centre rot=$rot", vBefore, vAfter, 1e-9)
            assertEquals(6.0, zoomedIn.zoom, 1e-9)

            // Going to 1x resets pan while keeping rotation.
            val reset = zoomViewAtCentre(zoomedIn, 1.0, canvasW, canvasH, videoW, videoH)
            assertEquals(VideoView(rotation = rot), reset)
        }
    }
}
