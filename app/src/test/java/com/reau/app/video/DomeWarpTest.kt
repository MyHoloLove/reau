package com.reau.app.video

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** The curved picture: Android Auto's whole screen bent row by row onto the round glass, nothing cut off and nothing under the dash's bubble. */
class DomeWarpTest {
    private val w = 528
    private val share = DomeWarp.railShare(220, 800)

    @Test
    fun `the side bar is about 80 dp, 110 of Android Auto's 800 pixels at 220 dpi`() {
        assertEquals(0.1375f, share, 0.0001f)
        assertEquals(0.1125f, DomeWarp.railShare(180, 800), 0.0001f)
    }

    @Test
    fun `every pixel that shows picture is on the glass and takes it from inside Android Auto's screen`() {
        for (bubble in listOf(false, true)) for (y in 0 until 304) for (x in 0 until w) {
            val s = DomeWarp.source(x + 0.5f, y + 0.5f, w, bubble, share) ?: continue
            assertTrue("$x,$y is off the glass", DashGlass.isVisible(x + 0.5, y + 0.5))
            assertTrue("$x,$y -> $s", s.first in 0f..1f && s.second in 0f..1f)
        }
    }

    @Test
    fun `each row holds the whole row of Android Auto's screen, left edge to right edge, never folding back`() {
        for (y in listOf(40f, 120f, 200f, 290f)) {
            val r = DomeWarp.row(y, w, false, share * w)!!
            assertEquals(0f, DomeWarp.source(r.left, y, w, false, share)!!.first, 0.001f)
            assertEquals(1f, DomeWarp.source(r.right, y, w, false, share)!!.first, 0.001f)
            var last = -1f
            var x = r.left
            while (x <= r.right) {
                val u = DomeWarp.source(x, y, w, false, share)!!.first
                assertTrue("row $y folds back at $x", u >= last)
                last = u
                x += 0.5f
            }
        }
    }

    @Test
    fun `the rows run from Android Auto's top to its bottom, and nothing above the first row or under the bike's band`() {
        assertNull(DomeWarp.source(263f, DomeWarp.TOP - 1, w, false, share))
        assertNull(DomeWarp.source(263f, 300.5f, w, false, share))
        assertEquals(0f, DomeWarp.source(263f, DomeWarp.TOP, w, false, share)!!.second, 0.001f)
        assertEquals(1f, DomeWarp.source(263f, 299.999f, w, false, share)!!.second, 0.01f)
    }

    @Test
    fun `with the dash bubble on, no pixel under it shows picture, and the left edge bends to it smoothly`() {
        val r = DashMask.BUBBLE_R + DomeWarp.BUBBLE_PAD
        for (y in 150 until 300) for (x in 0 until 160) {
            val dx = x + 0.5f - DashMask.BUBBLE_X
            val dy = y + 0.5f - DashMask.BUBBLE_Y
            if (dx * dx + dy * dy < r * r) assertNull("$x,$y is under the bubble", DomeWarp.source(x + 0.5f, y + 0.5f, w, true, share))
        }
        // No jump: from one row to the next the left edge moves by a few pixels at most.
        var last = DomeWarp.row(100f, w, true, share * w)!!.left
        for (y in 101 until 300) {
            val left = DomeWarp.row(y.toFloat(), w, true, share * w)!!.left
            assertTrue("the left edge jumps at row $y: $last -> $left", kotlin.math.abs(left - last) < 4f)
            last = left
        }
    }

    @Test
    fun `the side bar keeps its width where the row has room, and is squeezed only near the top`() {
        val wide = DomeWarp.row(280f, w, false, share * w)!!
        assertEquals(share * w, wide.railW, 0.01f)
        // At 220 dpi the bar (72.6 px) fits every row that shows picture; a wider one (a high density) is squeezed on the narrow top rows.
        val wideBar = 0.2f * w
        val narrow = DomeWarp.row(30f, w, false, wideBar)!!
        assertTrue("${narrow.railW}", narrow.railW < wideBar && narrow.railW == narrow.width * DomeWarp.RAIL_MAX_SHARE)
        assertNotNull(DomeWarp.source(narrow.right - 1, 30f, w, false, 0.2f))
    }
}
