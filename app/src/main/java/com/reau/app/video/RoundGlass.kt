package com.reau.app.video

import com.reau.app.dash.DashConfig
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sqrt

/**
 * The round glass layout (12/2026). What the app uses of it now: the margins ([margins]: Android Auto draws in the dome box's shape) and
 * the mapping ([mapping]: all of it on the whole frame); the compositor then bends the picture onto the glass ([DomeWarp]).
 *
 * The safe rectangle and its insets below were the first try, kept for the day Android Auto honours a shaped display: Android Auto lays
 * its whole screen out inside the largest rectangle the rider sees whole on the round glass. The rider found the rectangle too small (the
 * glass around it dark), which is why the picture is bent instead.
 *
 * Three parts, all decided before an Android Auto session starts:
 * - the margins ([margins]): Android Auto draws in the dome box's own shape (800×461 of its 800×480 frame for the 528×304 picture), so the
 *   whole of it goes to the whole frame with nothing cut and nothing stretched ([mapping]);
 * - the safe rectangle ([safeRect]): the largest rectangle the rider sees whole, inside the glass ([DashGlass]) with a small edge
 *   ([GLASS_PAD]), at least [MIN_HEIGHT] tall (Android Auto's side bar needs the height) and clear of the dash's own manoeuvre bubble
 *   ([DashMask.BUBBLE_X]) when the dash draws it;
 * - the insets ([stableInsets]): that rectangle told to Android Auto as its content insets AND its stable content insets, in its own pixels
 *   (Android Auto's UiConfig, field 11 of the video configuration: see [com.reau.app.aa.ServiceDiscoveryResponse]).
 *
 * Tried on a phone with Android Auto 18.1 and Google Maps (17/12/2026): stable insets alone are ignored (the map fills the dome, but the
 * search bar and the side bar stay where the curve cuts them); content insets move all of it inside the rectangle, and the glass around it
 * stays dark. At 220 dpi the side bar's icons overlap in any rectangle the dome holds whole; at 180 they fit once it is [MIN_HEIGHT] tall.
 *
 * No Android in it: tested on the JVM.
 */
object RoundGlass {
    /** Pixels kept between the safe rectangle and the glass's edge (the bezel's shadow eats the outermost pixels). */
    const val GLASS_PAD = 6

    /** Pixels kept around the dash's manoeuvre bubble. */
    const val BUBBLE_PAD = 4

    /** The safe rectangle's smallest side, in dash pixels. */
    private const val MIN_SIDE = 16

    /**
     * The safe rectangle's smallest height, in dash pixels: 250 is 379 of Android Auto's pixels, 337 dp at 180 dpi, where its side bar
     * (status, clock, apps, microphone, launcher) no longer overlaps (it did at 315 dp, and not at 335). With the bubble avoided it costs
     * about 1% of the area; without it, about 10%.
     */
    const val MIN_HEIGHT = 250

    /** The search's step, in dash pixels: two, the frame's own grain (the encoder's chroma is in 2×2 blocks). */
    private const val STEP = 2

    /** Insets in Android Auto's pixels, measured inward from each edge of the area it draws in (after the margins). */
    data class Insets(val top: Int, val bottom: Int, val left: Int, val right: Int)

    /** The margins that give Android Auto's [codedW]×[codedH] frame the shape of the composition [area]. */
    fun margins(codedW: Int, codedH: Int, area: DashConfig.FrameSize): AaMargins = AaMargins.forAspect(codedW, codedH, area.width, area.height)

    /** All of Android Auto's [content] on all of the [area] (the shapes agree, by [margins]): the dome is filled to its edge. */
    fun mapping(content: RectPx, area: DashConfig.FrameSize): FrameFit.Mapping = FrameFit.fillDome(content, area)

    private val safeRects = HashMap<Pair<DashConfig.FrameSize, Boolean>, RectPx>()

    /**
     * The largest rectangle of the [area] that the rider sees whole: every pixel on the glass (less [GLASS_PAD]) and above the bike's
     * band, and, with [avoidBubble], none under the dash's manoeuvre bubble (plus [BUBBLE_PAD]). The search tries every top and bottom
     * edge and takes, for each pair, the widest span the glass allows between them; the result is remembered per area.
     */
    fun safeRect(area: DashConfig.FrameSize, avoidBubble: Boolean): RectPx = synchronized(safeRects) {
        safeRects.getOrPut(area to avoidBubble) { search(area, avoidBubble) }
    }

    private fun search(area: DashConfig.FrameSize, avoidBubble: Boolean): RectPx {
        val r = (DashGlass.RADIUS - GLASS_PAD).toDouble()
        val floor = min(DashGlass.USABLE_BOTTOM, area.height)
        val minHeight = min(MIN_HEIGHT, floor - MIN_SIDE)
        val right = min(DashGlass.FRAME_W, area.width).toDouble()
        val bubbleR = (DashMask.BUBBLE_R + BUBBLE_PAD).toDouble()
        fun half(y: Int): Double {
            val d = (y - DashGlass.CENTER_Y).toDouble()
            return sqrt(max(0.0, r * r - d * d))
        }
        var best = RectPx(0, 0, 0, 0)
        var bestArea = 0.0
        for (top in 0 until floor step STEP) {
            for (bottom in top + minHeight..floor step STEP) {
                // The glass is a circle: between two rows the narrowest is the one farther from its centre.
                val h = min(half(top), half(bottom))
                var x1 = max(0.0, DashGlass.CENTER_X - h)
                val x2 = min(right, DashGlass.CENTER_X + h)
                if (avoidBubble) x1 = max(x1, bubbleRight(top, bottom, bubbleR))
                val w = x2 - x1
                if (w < MIN_SIDE) continue
                val size = w * (bottom - top)
                if (size > bestArea) {
                    bestArea = size
                    val left = kotlin.math.ceil(x1).toInt()
                    best = RectPx(left, top, kotlin.math.floor(x2).toInt() - left, bottom - top)
                }
            }
        }
        return best
    }

    /** How far right the bubble (radius [radius]) reaches between rows [top] and [bottom]; 0 when it is not between them. */
    private fun bubbleRight(top: Int, bottom: Int, radius: Double): Double {
        val lo = max(top.toDouble(), DashMask.BUBBLE_Y - radius)
        val hi = min(bottom.toDouble(), DashMask.BUBBLE_Y + radius)
        if (lo > hi) return 0.0
        val nearest = if (DashMask.BUBBLE_Y in lo..hi) 0.0 else min(kotlin.math.abs(lo - DashMask.BUBBLE_Y), kotlin.math.abs(hi - DashMask.BUBBLE_Y))
        return DashMask.BUBBLE_X + sqrt(max(0.0, radius * radius - nearest * nearest))
    }

    /**
     * The [safe] rectangle (in the [area]'s pixels) as insets of Android Auto's [content] (the area it draws in, after the margins), which
     * [mapping] puts on the whole [area]: each inset is the area's edge to the rectangle's edge, in Android Auto's pixels.
     */
    fun stableInsets(content: RectPx, area: DashConfig.FrameSize, safe: RectPx): Insets {
        val kx = content.w.toDouble() / area.width
        val ky = content.h.toDouble() / area.height
        return Insets(
            top = (safe.y * ky).roundToInt(),
            bottom = ((area.height - safe.bottom) * ky).roundToInt(),
            left = (safe.x * kx).roundToInt(),
            right = ((area.width - safe.right) * kx).roundToInt(),
        )
    }
}
