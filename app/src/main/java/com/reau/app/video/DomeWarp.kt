package com.reau.app.video

import kotlin.math.max
import kotlin.math.min
import kotlin.math.sqrt

/**
 * The curved picture (12/2026): Android Auto's whole screen bent row by row onto the dash's round glass, so the map reaches the curved
 * edge and nothing of Android Auto's screen is cut off or hidden, with no rectangle of "safe area" in the middle.
 *
 * Each row of the dash's picture shows the whole matching row of Android Auto's screen, squeezed into the part of that row the rider sees:
 * the glass's chord ([DashGlass]), a little inside its edge ([EDGE]), and, while the dash draws its manoeuvre bubble, to the right of it
 * (the left edge bends around the bubble, [bubbleLeft], instead of jumping at its top). Android Auto's side bar (its right [railShare] of the
 * screen) keeps its own width while the row has room ([RAIL_MAX_SHARE]): its icons run down the curved right edge at their size, and only
 * the map takes the squeeze. Rows above [TOP] stay dark: the glass is too narrow there to hold a row of Android Auto.
 *
 * The dash has no touch screen and Android Auto is driven by the joystick (focus moves, not positions), so bending the picture changes
 * nothing of how it is used. The GPU draws it ([CompositorGl.drawCurved], whose shader repeats [source]); this is the same arithmetic
 * on the JVM, for the tests and for the phone's preview. No Android in it.
 */
/** The curved picture as the compositor takes it: the dash's bubble avoided or not, and the side bar's share of Android Auto's screen. */
data class DomeCurve(val bubble: Boolean, val railShare: Float)

object DomeWarp {
    /** The first row with picture: above it the glass's chord is under half the frame's width. */
    const val TOP = 24f

    /** Pixels kept between the picture and the glass's edge. */
    const val EDGE = 2f

    /** Pixels kept around the dash's manoeuvre bubble. */
    const val BUBBLE_PAD = 3f

    /** Rows above the bubble over which the left edge starts bending from the glass towards it. */
    const val BUBBLE_RAMP = 40f

    /**
     * Rows below the bubble's top where the bend joins its edge: at the very top a circle's edge is vertical, and joining there jumps by a
     * dozen pixels from one row to the next.
     */
    const val BUBBLE_JOIN = 20f

    /** The most of a row the side bar may take; on narrower rows (the top ones) it is squeezed too. */
    const val RAIL_MAX_SHARE = 0.35f

    /**
     * Android Auto's side bar as a share of its screen's width: about 80 dp wide at any density ([density] dots per inch), on a screen
     * [contentW] pixels wide (800). Measured on Android Auto 18.1: 110 px at 220 dpi.
     */
    fun railShare(density: Int, contentW: Int): Float = (RAIL_DP * density / BASE_DPI / contentW).coerceIn(0f, MAX_RAIL_SHARE)

    private const val RAIL_DP = 80f
    private const val BASE_DPI = 160f
    private const val MAX_RAIL_SHARE = 0.3f

    /** The part of a dash row that shows picture: from [left] to [right], dash pixels; the side bar takes [railW] of it at the right. */
    data class Row(val left: Float, val right: Float, val railW: Float) {
        val width: Float get() = right - left
    }

    private val radius: Float get() = DashGlass.RADIUS - EDGE
    private val floor: Float get() = DashGlass.USABLE_BOTTOM.toFloat()

    /** The glass's chord at row [y]: half its width. */
    private fun half(y: Float): Float {
        val d = y - DashGlass.CENTER_Y
        return sqrt(max(0f, radius * radius - d * d))
    }

    /**
     * The left edge the dash's bubble leaves at row [y]: its right side, reached smoothly, from [BUBBLE_RAMP] rows above its top to
     * [BUBBLE_JOIN] rows below it, and never left of its edge. Near its bottom (the last [BUBBLE_JOIN] rows of it, where its edge turns
     * vertical again) the edge is held, down to the bike's band.
     */
    fun bubbleLeft(y: Float): Float {
        val r = DashMask.BUBBLE_R + BUBBLE_PAD
        val top = DashMask.BUBBLE_Y - r
        val glass = DashGlass.CENTER_X - half(y)
        fun edge(at: Float): Float {
            val d = at - DashMask.BUBBLE_Y
            return DashMask.BUBBLE_X + sqrt(max(0f, r * r - d * d))
        }
        val from = top - BUBBLE_RAMP
        val join = top + BUBBLE_JOIN
        val hold = DashMask.BUBBLE_Y + r - BUBBLE_JOIN
        return when {
            y < from -> glass
            y < join -> {
                val t = (y - from) / (join - from)
                val s = t * t * (3 - 2 * t) // smoothstep: no kink where it leaves the glass
                val bent = max(glass, glass + (edge(join) - glass) * s)
                if (y >= top) max(bent, edge(y)) else bent
            }
            else -> max(glass, edge(min(y, hold)))
        }
    }

    /**
     * The visible part of row [y] of an [areaW]-pixel-wide picture, with the dash's bubble on or not ([bubble]) and the side bar [railDest]
     * dash pixels wide at full size; null where the row shows nothing (above [TOP], below the bike's band, or too narrow).
     */
    fun row(y: Float, areaW: Int, bubble: Boolean, railDest: Float): Row? {
        if (y < TOP || y >= floor) return null
        val h = half(y)
        val left = if (bubble) bubbleLeft(y) else DashGlass.CENTER_X - h
        val right = min(areaW.toFloat(), DashGlass.CENTER_X + h)
        val width = right - left
        if (width < MIN_ROW) return null
        return Row(left, right, min(railDest, width * RAIL_MAX_SHARE))
    }

    private const val MIN_ROW = 4f

    /**
     * Where the dash pixel ([x], [y]) takes its colour from in Android Auto's screen: (u, v) from 0 to 1 across and down it, or null for a
     * dark pixel. [railShare] is the side bar's share of the screen ([railShare]).
     */
    @Suppress("LongParameterList") // the pixel, the picture's width, the bubble and the side bar: all are needed
    fun source(x: Float, y: Float, areaW: Int, bubble: Boolean, railShare: Float): Pair<Float, Float>? {
        val railDest = railShare * areaW
        val r = row(y, areaW, bubble, railDest)?.takeIf { x >= it.left && x <= it.right } ?: return null
        val pos = x - r.left
        val mapW = r.width - r.railW
        val u = if (pos < mapW || r.railW <= 0f) pos / mapW * (1 - railShare) else (1 - railShare) + (pos - mapW) / r.railW * railShare
        val v = (y - TOP) / (floor - TOP)
        return u.coerceIn(0f, 1f) to v.coerceIn(0f, 1f)
    }
}
