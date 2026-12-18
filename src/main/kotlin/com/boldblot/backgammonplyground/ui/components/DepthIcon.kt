package com.boldblot.backgammonplyground.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.boldblot.backgammonplyground.core.Depth
import kotlin.math.roundToInt
import org.jetbrains.skia.Paint
import org.jetbrains.skia.PaintMode
import org.jetbrains.skia.PathBuilder
import org.jetbrains.skia.RRect

/** Visual shape of [DepthIcon], derived purely from [Depth]. */
sealed interface DepthIconSpec {
    val incomplete: Boolean

    data class PlyBars(val filled: Int, override val incomplete: Boolean) : DepthIconSpec
    data class TRoller(val dots: Int, override val incomplete: Boolean) : DepthIconSpec
    /** eXtreme Gammon's Rollers, in analyses read from .xg files: "XG", with 0 (Roller), 1 (+) or 2 (++) dots. */
    data class XgRoller(val dots: Int) : DepthIconSpec { override val incomplete: Boolean get() = false }
    /** A play from XG's opening book: an open book. */
    data object Book : DepthIconSpec { override val incomplete: Boolean get() = false }
    /** A play XG rolled out: a die. */
    data object Rollout : DepthIconSpec { override val incomplete: Boolean get() = false }
}

/** Maps an analysis [Depth] (1-4 ply, T-Roller, or legacy game search) to its icon shape. */
fun depthIconSpec(depth: Depth, xg: Int? = null, book: Boolean = false, rollout: Boolean = false): DepthIconSpec {
    if (book) return DepthIconSpec.Book
    if (rollout) return DepthIconSpec.Rollout
    if (xg != null) return DepthIconSpec.XgRoller(xg)
    val search = depth.search
    return if (search != null && search.games > 0) {
        val dots = when {
            search.games <= 48 -> 1
            search.games <= 144 -> 2
            else -> 3
        }
        DepthIconSpec.TRoller(dots = dots, incomplete = depth.incomplete)
    } else {
        val plies = search?.plies ?: depth.plies
        DepthIconSpec.PlyBars(filled = plies.coerceIn(1, 4), incomplete = depth.incomplete)
    }
}

/**
 * Compact monochrome analysis-depth icon: 4 stacked horizontal bars for 1-4 ply searches, or a
 * T badge with 1-3 dots for T-Roller and legacy game searches.
 */
@Composable
fun DepthIcon(depth: Depth, modifier: Modifier = Modifier.size(width = 12.dp, height = 14.dp), cube: Boolean = false, xg: Int? = null, book: Boolean = false, rollout: Boolean = false) {
    val spec = depthIconSpec(depth, xg, book, rollout)
    val ink = MaterialTheme.colorScheme.onSurface
    val cutout = MaterialTheme.colorScheme.surface
    val desc = if (book) "XG opening book" else if (rollout) "XG rollout" else if (xg != null) "XG Roller" + "+".repeat(xg) else depth.label(cube = cube)
    Canvas(modifier.semantics { contentDescription = desc }) {
        val sx = size.width / 12f
        val sy = size.height / 14f
        when (spec) {
            is DepthIconSpec.Book -> {
                for (page in BOOK_PAGES) {
                    val p = Path().apply {
                        moveTo(page[0] * sx, page[1] * sy)
                        for (i in 2 until page.size step 2) lineTo(page[i] * sx, page[i + 1] * sy)
                        close()
                    }
                    drawPath(p, color = ink)
                }
                val lines = Path().apply {
                    for (s in BOOK_LINES) { moveTo(s[0] * sx, s[1] * sy); lineTo(s[2] * sx, s[3] * sy) }
                }
                drawPath(lines, color = cutout, style = Stroke(width = 0.8f * sx))
            }
            is DepthIconSpec.Rollout -> {
                drawRoundRect(color = ink, topLeft = Offset(0.8f * sx, 2f * sy), size = Size(10.4f * sx, 10f * sy), cornerRadius = CornerRadius(2.2f * sx, 2.2f * sy))
                for (c in ROLLOUT_PIPS) drawCircle(color = cutout, radius = 1.05f * sx, center = Offset(c[0] * sx, c[1] * sy))
            }
            is DepthIconSpec.XgRoller -> {
                drawRoundRect(color = ink, topLeft = Offset(0f, 0.6f * sy), size = Size(12f * sx, 9.4f * sy), cornerRadius = CornerRadius(2.1f * sx, 2.1f * sy))
                val letters = Path().apply {
                    for (s in XG_LETTERS) {
                        moveTo(s[0] * sx, s[1] * sy)
                        for (i in 2 until s.size step 2) lineTo(s[i] * sx, s[i + 1] * sy)
                    }
                }
                drawPath(letters, color = cutout, style = Stroke(width = XG_STROKE * sx))
                for (cx in xgDots(spec.dots)) drawCircle(color = ink, radius = 1.15f * sx, center = Offset(cx * sx, 12.5f * sy))
            }
            is DepthIconSpec.PlyBars -> {
                val ys = floatArrayOf(10.6f, 7.4f, 4.2f, 1.0f)
                for (i in 0..3) {
                    val active = i < spec.filled
                    val topIncomplete = spec.incomplete && i == spec.filled - 1
                    if (topIncomplete) {
                        drawRoundRect(
                            color = ink.copy(alpha = 0.75f),
                            topLeft = Offset(1.2f * sx, (ys[i] + 0.3f) * sy),
                            size = Size(9.6f * sx, 1.7f * sy),
                            cornerRadius = CornerRadius(0.8f * sx, 0.8f * sy),
                            style = Stroke(width = 0.7f * sx),
                        )
                    } else {
                        drawRoundRect(
                            color = if (active) ink else ink.copy(alpha = 0.18f),
                            topLeft = Offset(1f * sx, ys[i] * sy),
                            size = Size(10f * sx, 2.3f * sy),
                            cornerRadius = CornerRadius(0.9f * sx, 0.9f * sy),
                        )
                    }
                }
            }
            is DepthIconSpec.TRoller -> {
                drawRoundRect(
                    color = if (spec.incomplete) ink.copy(alpha = 0.72f) else ink,
                    topLeft = Offset(0.8f * sx, 0.6f * sy),
                    size = Size(10.4f * sx, 9.4f * sy),
                    cornerRadius = CornerRadius(2.1f * sx, 2.1f * sy),
                )
                val tPath = Path().apply {
                    moveTo(3.1f * sx, 2.7f * sy)
                    lineTo(8.9f * sx, 2.7f * sy)
                    lineTo(8.9f * sx, 4.1f * sy)
                    lineTo(6.75f * sx, 4.1f * sy)
                    lineTo(6.75f * sx, 8.4f * sy)
                    lineTo(5.25f * sx, 8.4f * sy)
                    lineTo(5.25f * sx, 4.1f * sy)
                    lineTo(3.1f * sx, 4.1f * sy)
                    close()
                }
                drawPath(tPath, color = cutout)
                val dotXs = when (spec.dots) {
                    1 -> floatArrayOf(6.0f)
                    2 -> floatArrayOf(4.1f, 7.9f)
                    else -> floatArrayOf(2.6f, 6.0f, 9.4f)
                }
                for (cx in dotXs) {
                    if (spec.incomplete) {
                        drawCircle(
                            color = ink,
                            radius = 1.05f * sx,
                            center = Offset(cx * sx, 12.5f * sy),
                            style = Stroke(width = 0.65f * sx),
                        )
                    } else {
                        drawCircle(
                            color = ink,
                            radius = 1.15f * sx,
                            center = Offset(cx * sx, 12.5f * sy),
                        )
                    }
                }
            }
        }
    }
}

/** The two pages of the open book on the icon's 12 x 14 grid (x, y pairs), and the text lines (x1, y1, x2, y2) cut out of them. */
private val BOOK_PAGES = listOf(
    floatArrayOf(0.6f, 2.0f, 5.5f, 3.4f, 5.5f, 11.6f, 0.6f, 10.2f),
    floatArrayOf(6.5f, 3.4f, 11.4f, 2.0f, 11.4f, 10.2f, 6.5f, 11.6f),
)
private val BOOK_LINES = listOf(
    floatArrayOf(1.9f, 4.6f, 4.3f, 5.3f), floatArrayOf(1.9f, 6.8f, 4.3f, 7.5f), floatArrayOf(1.9f, 9.0f, 4.3f, 9.7f),
    floatArrayOf(7.7f, 5.3f, 10.1f, 4.6f), floatArrayOf(7.7f, 7.5f, 10.1f, 6.8f), floatArrayOf(7.7f, 9.7f, 10.1f, 9.0f),
)

/** The pips (x, y) of the die of the rollout icon, on the 12 x 14 grid: a three, corner to corner. */
private val ROLLOUT_PIPS = listOf(floatArrayOf(3.6f, 4.6f), floatArrayOf(6f, 7f), floatArrayOf(8.4f, 9.4f))

/** "XG" as strokes on the icon's 12 x 14 grid (x, y pairs): the two strokes of the X, then the G. */
private val XG_LETTERS = listOf(
    floatArrayOf(1.5f, 2.6f, 5.0f, 8.0f),
    floatArrayOf(5.0f, 2.6f, 1.5f, 8.0f),
    floatArrayOf(10.6f, 3.1f, 8.0f, 2.8f, 6.9f, 4.0f, 6.9f, 6.6f, 8.0f, 7.8f, 10.3f, 7.6f, 10.3f, 5.6f, 8.8f, 5.6f),
)
private const val XG_STROKE = 1.15f

private fun xgDots(n: Int): FloatArray = when (n) {
    0 -> floatArrayOf()
    1 -> floatArrayOf(6.0f)
    else -> floatArrayOf(4.1f, 7.9f)
}

private fun argbWithAlpha(argb: Int, alpha: Float): Int =
    (((argb ushr 24) * alpha).roundToInt().coerceIn(0, 255) shl 24) or (argb and 0xFFFFFF)

/**
 * Draws the analysis-depth icon for [depth] onto a Skia canvas (the shared pictures) inside
 * `[left, left + width] × [top, top + height]`, reusing [depthIconSpec] and the same geometry as [DepthIcon].
 */
fun drawDepthIcon(
    canvas: org.jetbrains.skia.Canvas,
    depth: Depth,
    left: Float,
    top: Float,
    width: Float,
    height: Float,
    ink: Int,
    cutout: Int,
    xg: Int? = null,
    book: Boolean = false,
    rollout: Boolean = false,
) {
    val spec = depthIconSpec(depth, xg, book, rollout)
    val sx = width / 12f
    val sy = height / 14f
    fun fill(argb: Int) = Paint().apply { color = argb; isAntiAlias = true }
    fun stroke(argb: Int, w: Float) = Paint().apply { color = argb; isAntiAlias = true; mode = PaintMode.STROKE; strokeWidth = w }
    fun round(x0: Float, y0: Float, x1: Float, y1: Float, r: Float, paint: Paint) =
        canvas.drawRRect(RRect.makeLTRB(left + x0 * sx, top + y0 * sy, left + x1 * sx, top + y1 * sy, r * sx), paint)
    fun dot(cx: Float, r: Float, paint: Paint) = canvas.drawCircle(left + cx * sx, top + 12.5f * sy, r * sx, paint)
    fun path(points: FloatArray, close: Boolean) = PathBuilder().apply {
        moveTo(left + points[0] * sx, top + points[1] * sy)
        for (i in 2 until points.size step 2) lineTo(left + points[i] * sx, top + points[i + 1] * sy)
        if (close) closePath()
    }.detach()
    when (spec) {
        is DepthIconSpec.Book -> {
            for (page in BOOK_PAGES) canvas.drawPath(path(page, true), fill(ink))
            for (l in BOOK_LINES) canvas.drawPath(path(floatArrayOf(l[0], l[1], l[2], l[3]), false), stroke(cutout, 0.8f * sx))
        }
        is DepthIconSpec.Rollout -> {
            round(0.8f, 2f, 11.2f, 12f, 2.2f, fill(ink))
            for (c in ROLLOUT_PIPS) canvas.drawCircle(left + c[0] * sx, top + c[1] * sy, 1.05f * sx, fill(cutout))
        }
        is DepthIconSpec.XgRoller -> {
            round(0f, 0.6f, 12f, 10.0f, 2.1f, fill(ink))
            for (letter in XG_LETTERS) canvas.drawPath(path(letter, false), stroke(cutout, XG_STROKE * sx))
            for (cx in xgDots(spec.dots)) dot(cx, 1.15f, fill(ink))
        }
        is DepthIconSpec.PlyBars -> {
            val ys = floatArrayOf(10.6f, 7.4f, 4.2f, 1.0f)
            for (i in 0..3) {
                val y = ys[i]
                if (spec.incomplete && i == spec.filled - 1) {
                    round(1.2f, y + 0.3f, 10.8f, y + 2.0f, 0.8f, stroke(argbWithAlpha(ink, 0.75f), 0.7f * sx))
                } else {
                    round(1f, y, 11f, y + 2.3f, 0.9f, fill(if (i < spec.filled) ink else argbWithAlpha(ink, 0.18f)))
                }
            }
        }
        is DepthIconSpec.TRoller -> {
            round(0.8f, 0.6f, 11.2f, 10.0f, 2.1f, fill(if (spec.incomplete) argbWithAlpha(ink, 0.72f) else ink))
            canvas.drawPath(path(floatArrayOf(3.1f, 2.7f, 8.9f, 2.7f, 8.9f, 4.1f, 6.75f, 4.1f, 6.75f, 8.4f, 5.25f, 8.4f, 5.25f, 4.1f, 3.1f, 4.1f), true), fill(cutout))
            val dotXs = when (spec.dots) {
                1 -> floatArrayOf(6.0f)
                2 -> floatArrayOf(4.1f, 7.9f)
                else -> floatArrayOf(2.6f, 6.0f, 9.4f)
            }
            for (cx in dotXs) if (spec.incomplete) dot(cx, 1.05f, stroke(ink, 0.65f * sx)) else dot(cx, 1.15f, fill(ink))
        }
    }
}
