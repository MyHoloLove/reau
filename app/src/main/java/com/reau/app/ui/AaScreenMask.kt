package com.reau.app.ui

import com.reau.app.video.FrameFit

/**
 * The dash's mask over the "Tela do Android Auto": [on] as saved, the settings' fit [mapping] of Android Auto's
 * [sourceW]×[sourceH] frame, and [onChange] for the switch.
 */
// What the mask draws (the fit, the frame's size, the area, the safe rectangle) and its switch: each one is needed, none belongs with another.
@Suppress("LongParameterList")
class AaScreenMask(
    val on: Boolean,
    val mapping: FrameFit.Mapping,
    val sourceW: Int,
    val sourceH: Int,
    /** The area the fit is made for and the dash's video is composed in ([REauSettings.frameSize]). */
    val area: com.reau.app.dash.DashConfig.FrameSize = com.reau.app.dash.DashConfig.FULL_FRAME,
    /** With the round glass layout, the rectangle where Android Auto keeps its buttons ([com.reau.app.video.RoundGlass.safeRect]), outlined. */
    val safe: com.reau.app.video.RectPx? = null,
    /** Whether the dash draws its manoeuvre bubble (the rider's "Anel de manobras"): off, the mask leaves it out too. */
    val bubble: Boolean = true,
    val onChange: (Boolean) -> Unit,
)
