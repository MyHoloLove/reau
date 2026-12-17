package com.reau.app.video

import com.reau.app.aa.AaVideo
import com.reau.app.dash.DashConfig
import com.reau.app.settings.DashView
import com.reau.app.settings.REauSettings
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

/** The round glass layout: Android Auto shaped to the dome and filling it, its buttons kept in the rectangle the rider sees whole. */
class RoundGlassTest {
    private val area = DashConfig.VIDEO_FRAME

    @Test
    fun `Android Auto draws in the dome box's own shape, trimming only its height`() {
        val margins = RoundGlass.margins(AaVideo.WIDTH, AaVideo.HEIGHT, area)
        assertEquals(AaMargins(0, 19), margins) // 800 x 461: 528 / 304 within a pixel
        assertEquals(RectPx(0, 9, 800, 461), margins.contentRect(AaVideo.WIDTH, AaVideo.HEIGHT))
    }

    @Test
    fun `the whole of Android Auto's picture goes to the whole frame, nothing cut and nothing stretched`() {
        val content = RoundGlass.margins(AaVideo.WIDTH, AaVideo.HEIGHT, area).contentRect(AaVideo.WIDTH, AaVideo.HEIGHT)
        val mapping = RoundGlass.mapping(content, area)
        assertEquals(content, mapping.source)
        assertEquals(RectPx(0, 0, area.width, area.height), mapping.dest)
        assertTrue(FrameFit.problems(mapping, AaVideo.WIDTH, AaVideo.HEIGHT, area).toString(), FrameFit.problems(mapping, AaVideo.WIDTH, AaVideo.HEIGHT, area).isEmpty())
    }

    @Test
    fun `the safe rectangle is seen whole, every corner on the glass and above the bike's band`() {
        for (avoid in listOf(false, true)) {
            val r = RoundGlass.safeRect(area, avoid)
            for ((x, y) in listOf(r.x to r.y, r.right to r.y, r.x to r.bottom, r.right to r.bottom)) {
                assertTrue("$r ($avoid): corner $x,$y", DashGlass.isVisible(x.toDouble(), y.toDouble()))
            }
            assertTrue(r.bottom <= DashGlass.USABLE_BOTTOM)
        }
    }

    @Test
    fun `the rectangle is tall enough for Android Auto's side bar, with the bubble and without it`() {
        for (avoid in listOf(false, true)) assertTrue("$avoid", RoundGlass.safeRect(area, avoid).h >= RoundGlass.MIN_HEIGHT)
    }

    @Test
    fun `without the bubble the rectangle is wide and centred, and it takes most of what a rectangle can`() {
        val r = RoundGlass.safeRect(area, avoidBubble = false)
        assertTrue("$r", r.w >= 280 && r.h >= RoundGlass.MIN_HEIGHT)
        val leftGap = r.x
        val rightGap = DashGlass.FRAME_W - r.right
        assertTrue("centred: $leftGap vs $rightGap", kotlin.math.abs(leftGap - rightGap) <= 6)
        // The old "whole image" fit put Android Auto's 800x480 picture, scaled, in 370 x 222. The safe rectangle keeps 6 px off the bezel and
        // is taller (the side bar needs it), so it is a little smaller, but Android Auto lays itself out for it instead of being shrunk.
        assertTrue("${r.w * r.h}", r.w.toLong() * r.h > 370L * 222 * 85 / 100)
    }

    @Test
    fun `with the dash's bubble on, no pixel of the rectangle is under it`() {
        val r = RoundGlass.safeRect(area, avoidBubble = true)
        val radius = DashMask.BUBBLE_R + RoundGlass.BUBBLE_PAD
        for (y in r.y..r.bottom) for (x in r.x..r.right) {
            val dx = x - DashMask.BUBBLE_X
            val dy = y - DashMask.BUBBLE_Y
            assertFalse("$x,$y is under the bubble", dx * dx + dy * dy < radius * radius)
        }
        assertNotEquals(RoundGlass.safeRect(area, avoidBubble = false), r)
    }

    @Test
    fun `the insets put the safe rectangle in Android Auto's own pixels`() {
        val content = RectPx(0, 9, 800, 461)
        val safe = RoundGlass.safeRect(area, avoidBubble = false)
        val insets = RoundGlass.stableInsets(content, area, safe)
        val k = 800.0 / area.width
        assertEquals(safe.w * k, (content.w - insets.left - insets.right).toDouble(), 2.0)
        assertEquals(safe.h * 461.0 / area.height, (content.h - insets.top - insets.bottom).toDouble(), 2.0)
        assertTrue("$insets", insets.left > 0 && insets.right > 0 && insets.top > 0 && insets.bottom >= 0)
    }

    @Test
    fun `classic, the settings keep the rider's margins and fit and tell Android Auto no insets`() {
        val off = REauSettings(marginW = 26, marginH = 4)
        assertEquals(DashView.CLASSIC, off.dashView)
        assertEquals(AaMargins(26, 4), off.aaMargins)
        assertNull(off.curve)
        assertNull(off.safeRect)
        assertNull(off.aaConfig.stableInsets)
        assertNull(off.aaConfig.contentInsets)
    }

    @Test
    fun `every other view takes the dome's margins and fills the frame on every screen`() {
        for (view in DashView.entries - DashView.CLASSIC) {
            val s = REauSettings(marginW = 26, marginH = 4, dashView = view)
            assertEquals(view.name, AaMargins(0, 19), s.aaMargins)
            assertEquals(view.name, s.aaMargins, s.aaConfig.margins)
            val full = RectPx(0, 0, s.frameSize.width, s.frameSize.height)
            for (screen in com.reau.app.aa.AaScreen.entries) assertEquals("${view.name} ${screen.name}", full, s.mappingFor(screen).dest)
        }
    }

    @Test
    fun `fill asks for the safe rectangle as stable insets only, safe area as content insets too`() {
        val fill = REauSettings(dashView = DashView.FILL, maneuverRing = false)
        assertNull(fill.aaConfig.contentInsets)
        assertEquals(RoundGlass.stableInsets(fill.content, fill.frameSize, RoundGlass.safeRect(fill.frameSize, false)), fill.aaConfig.stableInsets)
        val safe = fill.copy(dashView = DashView.SAFE_AREA)
        assertEquals(safe.aaConfig.stableInsets, safe.aaConfig.contentInsets)
        assertTrue(safe.aaConfig.contentInsets != null)
        assertNotEquals("the bubble moves the rectangle", safe.viewInsets, safe.copy(maneuverRing = true).viewInsets)
        assertNull(fill.curve)
        assertNull(safe.curve)
    }

    @Test
    fun `curved bends the picture, with no insets, around the bubble while the ring is on and with the side bar's width for the density`() {
        val on = REauSettings(dashView = DashView.CURVED, maneuverRing = false)
        assertNull(on.aaConfig.stableInsets)
        assertNull(on.aaConfig.contentInsets)
        assertNull(on.safeRect)
        assertEquals(DomeCurve(bubble = false, railShare = DomeWarp.railShare(on.density, AaVideo.WIDTH)), on.curve)
        assertTrue("the bubble bends the left edge", on.copy(maneuverRing = true).curve!!.bubble)
        assertNotEquals("the side bar follows the density", on.curve, on.copy(density = 220).curve)
    }

    @Test
    fun `changing the view starts a new Android Auto session, and the bubble does too except for the curve`() {
        val classic = REauSettings()
        for (view in DashView.entries - DashView.CLASSIC) {
            val steps = com.reau.app.service.LiveTuning.steps(classic, classic.copy(dashView = view))
            assertTrue("${view.name}: $steps", com.reau.app.service.LiveTuning.Step.NEW_ANDROID_AUTO_SESSION in steps)
        }
        val config = com.reau.app.service.LiveTuning.sessionConfig(classic.aaConfig, classic.copy(dashView = DashView.SAFE_AREA))
        assertEquals(AaMargins(0, 19), config.margins)
        assertTrue(config.contentInsets != null && config.stableInsets != null)
        fun ringRestarts(view: DashView): Boolean {
            val s = classic.copy(dashView = view)
            return com.reau.app.service.LiveTuning.Step.NEW_ANDROID_AUTO_SESSION in com.reau.app.service.LiveTuning.steps(s, s.copy(maneuverRing = !s.maneuverRing))
        }
        assertFalse("the curve is bent again at once", ringRestarts(DashView.CURVED))
        assertTrue("the insets move with the bubble", ringRestarts(DashView.SAFE_AREA))
    }
}
