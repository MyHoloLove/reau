package com.reau.app.aa

import com.reau.app.aa.proto.Control
import com.reau.app.aa.proto.Media
import com.reau.app.video.AaMargins
import com.reau.app.video.RoundGlass
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

/** The round glass layout on the wire: UiConfig as field 11 of the video configuration, and nothing new when it is off. */
class ServiceDiscoveryRoundGlassTest {
    private fun video(config: AaConfig): Control.Service.MediaSinkService.VideoConfiguration =
        ServiceDiscoveryResponse(config).parse(Control.ServiceDiscoveryResponse.newBuilder()).build()
            .servicesList.single { it.id == Channel.ID_VID }.mediaSinkService.videoConfigsList.single()

    @Test
    fun `off, the video configuration carries no field the proto does not know, the bytes of before`() {
        val v = video(AaConfig(margins = AaMargins(26, 4)))
        assertTrue(v.unknownFields.asMap().isEmpty())
    }

    @Test
    fun `on, field 11 is a UiConfig with the same margins and the safe rectangle as both the content and the stable insets`() {
        val insets = RoundGlass.Insets(top = 136, bottom = 6, left = 111, right = 114)
        val v = video(AaConfig(margins = AaMargins(0, 19), stableInsets = insets, contentInsets = insets))
        assertEquals(0, v.marginWidth)
        assertEquals(19, v.marginHeight)
        val raw = v.unknownFields.getField(11).lengthDelimitedList.single()
        val ui = Media.UiConfig.parseFrom(raw)
        // Split as Android Auto splits margin_height: 9 above, 10 below (the odd pixel at the bottom), as AaMargins.contentRect places the picture.
        assertEquals(listOf(9, 10, 0, 0), listOf(ui.margins.top, ui.margins.bottom, ui.margins.left, ui.margins.right))
        // Content insets too: Android Auto 18.1 ignored stable insets alone (17/12/2026); content insets move its whole screen inside.
        assertEquals(listOf(136, 6, 111, 114), listOf(ui.contentInsets.top, ui.contentInsets.bottom, ui.contentInsets.left, ui.contentInsets.right))
        val s = ui.stableContentInsets
        assertEquals(listOf(136, 6, 111, 114), listOf(s.top, s.bottom, s.left, s.right))
        assertTrue("no theme: Android Auto keeps its own", !ui.hasUiTheme())
        assertEquals(AaMargins(0, 19).contentRect(AaVideo.WIDTH, AaVideo.HEIGHT).y, ui.margins.top)
    }

    @Test
    fun `the fill view sends the stable insets alone, with zero content insets`() {
        val insets = RoundGlass.Insets(top = 136, bottom = 6, left = 111, right = 114)
        val ui = Media.UiConfig.parseFrom(video(AaConfig(margins = AaMargins(0, 19), stableInsets = insets)).unknownFields.getField(11).lengthDelimitedList.single())
        assertEquals(listOf(0, 0, 0, 0), listOf(ui.contentInsets.top, ui.contentInsets.bottom, ui.contentInsets.left, ui.contentInsets.right))
        assertEquals(listOf(136, 6, 111, 114), listOf(ui.stableContentInsets.top, ui.stableContentInsets.bottom, ui.stableContentInsets.left, ui.stableContentInsets.right))
    }
}
