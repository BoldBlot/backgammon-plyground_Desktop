package com.boldblot.backgammonplyground.ui.video

import com.boldblot.backgammonplyground.video.VideoView
import kotlin.math.ln
import kotlin.math.pow

internal const val MAX_ZOOM = 8.0
internal const val ZOOM_STEP = 1.1

/** Normalises [rotation] in degrees to 0, 90, 180 or 270. */
fun normaliseRotation(rotation: Int): Int = ((rotation % 360) + 360) % 360

/** Render size mpv should draw into before Compose rotates the bitmap to fill ([canvasW], [canvasH]). */
fun renderSize(canvasW: Int, canvasH: Int, rotation: Int): Pair<Int, Int> =
    if (normaliseRotation(rotation) % 180 != 0) canvasH to canvasW else canvasW to canvasH

/** Maps a point ([x], [y]) in canvas space ([canvasW], [canvasH]) into unrotated render space. */
fun canvasToRenderPoint(x: Double, y: Double, canvasW: Int, canvasH: Int, rotation: Int): Pair<Double, Double> =
    when (normaliseRotation(rotation)) {
        90 -> y to (canvasW - x)
        180 -> (canvasW - x) to (canvasH - y)
        270 -> (canvasH - y) to x
        else -> x to y
    }

/** Maps a pointer delta ([dx], [dy]) in canvas space into unrotated render space. */
fun canvasToRenderDelta(dx: Double, dy: Double, rotation: Int): Pair<Double, Double> =
    when (normaliseRotation(rotation)) {
        90 -> dy to -dx
        180 -> -dx to -dy
        270 -> -dy to dx
        else -> dx to dy
    }

/** Maps a canvas tap ([x], [y]) onto a pixel coordinate in the unrotated rendered [bitmapW]x[bitmapH] frame. */
fun canvasToBitmapPixel(
    x: Float,
    y: Float,
    canvasW: Int,
    canvasH: Int,
    bitmapW: Int,
    bitmapH: Int,
    rotation: Int,
): Pair<Int, Int>? {
    if (canvasW <= 0 || canvasH <= 0 || bitmapW <= 0 || bitmapH <= 0) return null
    val (rw, rh) = renderSize(canvasW, canvasH, rotation)
    if (rw <= 0 || rh <= 0) return null
    val (rx, ry) = canvasToRenderPoint(x.toDouble(), y.toDouble(), canvasW, canvasH, rotation)
    val bx = (rx * bitmapW / rw).toInt().coerceIn(0, bitmapW - 1)
    val by = (ry * bitmapH / rh).toInt().coerceIn(0, bitmapH - 1)
    return bx to by
}

/** Unzoomed fitted video dimensions inside ([renderW], [renderH]) for an unrotated video ([videoW], [videoH]). */
fun fittedSize(renderW: Int, renderH: Int, videoW: Int, videoH: Int): Pair<Double, Double> {
    val w = renderW.toDouble()
    val h = renderH.toDouble()
    if (videoW <= 0 || videoH <= 0) return w to h
    val scale = minOf(w / videoW, h / videoH)
    return (videoW * scale) to (videoH * scale)
}

/** Clamps mpv pan fractions so the zoomed video stays within ([renderW], [renderH]). */
fun clampPan(
    panX: Double,
    panY: Double,
    zoom: Double,
    renderW: Int,
    renderH: Int,
    videoW: Int,
    videoH: Int,
): Pair<Double, Double> {
    if (renderW <= 0 || renderH <= 0) return panX to panY
    if (zoom <= 1.0) return 0.0 to 0.0
    val (w0, h0) = fittedSize(renderW, renderH, videoW, videoH)
    val sw = w0 * zoom
    val sh = h0 * zoom
    val maxX = if (sw <= renderW + 1e-6) 0.0 else (sw - renderW) / (2.0 * sw)
    val maxY = if (sh <= renderH + 1e-6) 0.0 else (sh - renderH) / (2.0 * sh)
    return panX.coerceIn(-maxX, maxX) to panY.coerceIn(-maxY, maxY)
}

/** Maps a zoom factor in `1.0..MAX_ZOOM` logarithmically onto a `0f..1f` slider fraction. */
fun zoomToSlider(zoom: Double): Float =
    (ln(zoom.coerceIn(1.0, MAX_ZOOM)) / ln(MAX_ZOOM)).toFloat().coerceIn(0f, 1f)

/** Maps a `0f..1f` slider fraction logarithmically onto a zoom factor in `1.0..MAX_ZOOM`. */
fun sliderToZoom(fraction: Float): Double =
    MAX_ZOOM.pow(fraction.coerceIn(0f, 1f).toDouble()).coerceIn(1.0, MAX_ZOOM)

/** Updates [current] by zooming around canvas cursor ([cursorX], [cursorY]). */
fun zoomView(
    current: VideoView,
    scrollDeltaY: Float,
    cursorX: Float,
    cursorY: Float,
    canvasW: Int,
    canvasH: Int,
    videoW: Int,
    videoH: Int,
): VideoView {
    if (canvasW <= 0 || canvasH <= 0 || scrollDeltaY == 0f) return current
    val oldZoom = current.zoom.coerceIn(1.0, MAX_ZOOM)
    val newZoom = (oldZoom * ZOOM_STEP.pow(-scrollDeltaY.toDouble())).coerceIn(1.0, MAX_ZOOM)
    return zoomViewAt(current, newZoom, cursorX, cursorY, canvasW, canvasH, videoW, videoH)
}

/** Updates [current] to [targetZoom], keeping the point at the canvas centre fixed (and resetting pan at 1×). */
fun zoomViewAtCentre(
    current: VideoView,
    targetZoom: Double,
    canvasW: Int,
    canvasH: Int,
    videoW: Int,
    videoH: Int,
): VideoView = zoomViewAt(current, targetZoom, canvasW / 2f, canvasH / 2f, canvasW, canvasH, videoW, videoH)

private fun zoomViewAt(
    current: VideoView,
    targetZoom: Double,
    cursorX: Float,
    cursorY: Float,
    canvasW: Int,
    canvasH: Int,
    videoW: Int,
    videoH: Int,
): VideoView {
    val newZoom = targetZoom.coerceIn(1.0, MAX_ZOOM)
    if (newZoom <= 1.001) return current.copy(zoom = 1.0, panX = 0.0, panY = 0.0)
    if (canvasW <= 0 || canvasH <= 0) return current.copy(zoom = newZoom)
    val oldZoom = current.zoom.coerceIn(1.0, MAX_ZOOM)
    val (rw, rh) = renderSize(canvasW, canvasH, current.rotation)
    val (rx, ry) = canvasToRenderPoint(cursorX.toDouble(), cursorY.toDouble(), canvasW, canvasH, current.rotation)
    val (w0, h0) = fittedSize(rw, rh, videoW, videoH)
    val rawX = current.panX + ((rx - rw / 2.0) / w0) * (1.0 / newZoom - 1.0 / oldZoom)
    val rawY = current.panY + ((ry - rh / 2.0) / h0) * (1.0 / newZoom - 1.0 / oldZoom)
    val (px, py) = clampPan(rawX, rawY, newZoom, rw, rh, videoW, videoH)
    return current.copy(zoom = newZoom, panX = px, panY = py)
}

/** Updates [current] by panning ([deltaX], [deltaY]) canvas pixels. */
fun panView(
    current: VideoView,
    deltaX: Float,
    deltaY: Float,
    canvasW: Int,
    canvasH: Int,
    videoW: Int,
    videoH: Int,
): VideoView {
    if (canvasW <= 0 || canvasH <= 0 || current.zoom <= 1.0) return current
    val (rw, rh) = renderSize(canvasW, canvasH, current.rotation)
    val (drx, dry) = canvasToRenderDelta(deltaX.toDouble(), deltaY.toDouble(), current.rotation)
    val (w0, h0) = fittedSize(rw, rh, videoW, videoH)
    val rawX = current.panX + drx / (w0 * current.zoom)
    val rawY = current.panY + dry / (h0 * current.zoom)
    val (px, py) = clampPan(rawX, rawY, current.zoom, rw, rh, videoW, videoH)
    return current.copy(panX = px, panY = py)
}

/** Advances rotation by 90° clockwise and re-clamps pan to the swapped render viewport. */
fun rotateView90(current: VideoView, canvasW: Int, canvasH: Int, videoW: Int, videoH: Int): VideoView {
    val next = (normaliseRotation(current.rotation) + 90) % 360
    val (rw, rh) = renderSize(canvasW, canvasH, next)
    val (px, py) = clampPan(current.panX, current.panY, current.zoom, rw, rh, videoW, videoH)
    return current.copy(rotation = next, panX = px, panY = py)
}
