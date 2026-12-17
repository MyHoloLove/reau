package com.reau.app.ui.theme

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/**
 * The Soft redesign (12/2026): the main button, a chosen tab and the brand mark take the scheme's primary, an ink pill in the day and
 * lime at night; lime is the accent of both themes (the live chip) and always carries ink letters. What must stay readable stays in
 * the text colour.
 */
class BrandContrastTest {
    private fun contrast(a: Color, b: Color): Double {
        val hi = maxOf(a.luminance(), b.luminance()).toDouble()
        val lo = minOf(a.luminance(), b.luminance()).toDouble()
        return (hi + 0.05) / (lo + 0.05)
    }

    @Test
    fun `the main fill is ink in the day and lime at night, and the accent is lime in both`() {
        assertEquals(SoftInk, REauLight.primary)
        assertEquals(Lime, REauDark.primary)
        assertEquals(Lime, REauLight.tertiary)
        assertEquals(Lime, REauDark.tertiary)
    }

    @Test
    fun `the letters on the main fill and on the lime read at once`() {
        assertTrue(contrast(REauLight.onPrimary, REauLight.primary) >= 7.0)
        assertTrue(contrast(REauDark.onPrimary, REauDark.primary) >= 7.0)
        for (scheme in listOf(REauLight, REauDark)) {
            assertTrue("ink on the live chip: ${contrast(scheme.onTertiary, scheme.tertiary)}", contrast(scheme.onTertiary, scheme.tertiary) >= 7.0)
        }
    }

    @Test
    fun `the RE and the arrow, in the text colour, read at once on both themes`() {
        assertTrue(contrast(REauLight.onSurface, REauLight.surface) >= 7.0)
        assertTrue(contrast(REauDark.onSurface, REauDark.surface) >= 7.0)
    }

    @Test
    fun `at night the lime of the mark reads at once too, and in the day the mark is ink`() {
        assertTrue(contrast(Lime, REauDark.surface) >= 7.0)
        assertTrue("lime is never text or an icon on the light canvas", contrast(Lime, REauLight.background) < 3.0)
    }

    @Test
    fun `cards stand on the page without a border, and the quiet grey steps from the card`() {
        assertTrue("day: white cards on a grey canvas", REauLight.surfaceContainer != REauLight.background)
        assertTrue("night: a raised card on the near-black canvas", REauDark.surfaceContainer.luminance() > REauDark.background.luminance())
        for (scheme in listOf(REauLight, REauDark)) {
            assertTrue("the grey plates step from the card", scheme.surfaceVariant != scheme.surfaceContainer)
            assertTrue("text on a grey plate: ${contrast(scheme.onSurface, scheme.surfaceVariant)}", contrast(scheme.onSurface, scheme.surfaceVariant) >= 7.0)
            assertTrue("muted text on a grey plate", contrast(scheme.onSurfaceVariant, scheme.surfaceVariant) >= 4.5)
        }
    }

    @Test
    fun `the error colour as text reads on every ground it is written on, in both themes`() {
        // Small text needs 4.5:1. The grounds: the page, a card, a dialog and a grey plate (a row's button).
        for (ground in listOf(REauDark.background, REauDark.surfaceVariant, REauDark.surfaceContainerHigh, REauDark.surfaceContainer)) {
            assertTrue("dark, on $ground: ${contrast(REauDark.error, ground)}", contrast(REauDark.error, ground) >= 4.5)
        }
        for (ground in listOf(REauLight.background, REauLight.surfaceContainerHigh, REauLight.primaryContainer, REauLight.surfaceVariant)) {
            assertTrue("light, on $ground: ${contrast(REauLight.error, ground)}", contrast(REauLight.error, ground) >= 4.5)
        }
    }

    @Test
    fun `the brand's status red does not read as text, which is why the text has reds of its own, and the icons keep the brand's`() {
        assertTrue(contrast(StatusErro, NightCard) < 4.5)
        assertTrue(contrast(StatusErro, SoftCanvas) < 4.5)
        assertEquals("icons need 3:1 and keep the brand colour", StatusErro, REauStatusDark.error)
        assertEquals(StatusErro, REauStatusLight.error)
        assertTrue(contrast(StatusErro, SoftCanvas) >= 3.0 && contrast(StatusErro, NightCard) >= 3.0)
    }
}
