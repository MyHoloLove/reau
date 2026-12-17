package com.reau.app.ui.components

import android.provider.Settings
import androidx.annotation.DrawableRes
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.reau.app.R
import com.reau.app.ui.theme.LocalREauDark
import com.reau.app.ui.theme.LocalREauStatus
import com.reau.app.ui.theme.REauPill

/** A Material Symbols Rounded icon (res/drawable/ic_ms_*, inside the APK) at [size], in [tint]. */
@Composable
fun MsIcon(@DrawableRes icon: Int, size: Dp, tint: Color, modifier: Modifier = Modifier, description: String? = null) {
    Icon(painterResource(icon), description, modifier.size(size), tint = tint)
}

/** A status's colour: off takes the theme's idle colour (Ouro suave in the dark one). */
@Composable
fun StatusKind.color(): Color {
    val status = LocalREauStatus.current
    return when (this) {
        StatusKind.IDLE -> status.idle
        StatusKind.CONNECTING -> status.warning
        StatusKind.OK -> status.success
        StatusKind.ERROR -> status.error
    }
}

/**
 * A status as TEXT: the dark theme's lighter tone (4.5:1 on its grounds, where the icon's own colour reads at 4:1 or less); in
 * the light theme the text colour, with the icon carrying the colour. Off is the text colour in both.
 */
@Composable
fun StatusKind.textColor(): Color {
    val status = LocalREauStatus.current
    return when (this) {
        StatusKind.IDLE -> MaterialTheme.colorScheme.onSurface
        StatusKind.CONNECTING -> status.warningText
        StatusKind.OK -> status.successText
        StatusKind.ERROR -> status.errorText
    }
}

/** A status's icon: the colour never goes without it. */
@DrawableRes
fun StatusKind.icon(): Int = when (this) {
    StatusKind.IDLE -> R.drawable.ic_ms_power_settings_new
    StatusKind.CONNECTING -> R.drawable.ic_ms_sync
    StatusKind.OK -> R.drawable.ic_ms_check_circle
    StatusKind.ERROR -> R.drawable.ic_ms_error
}

/** Whether Android lets the screen move: "remove animations" (animator scale 0) stops the spinning and the sliding. */
@Composable
fun rememberAnimationsOn(): Boolean {
    val resolver = LocalContext.current.contentResolver
    return remember(resolver) {
        ComponentLogic.animationsOn(Settings.Global.getFloat(resolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f))
    }
}

/**
 * A status's icon in its colour; connecting, it turns once every 1.4 s (unless animations are off). The angle is read inside the
 * layer's block (the draw step), so the turning redraws the icon and recomposes nothing, not even this function.
 */
@Composable
fun StatusIcon(kind: StatusKind, size: Dp, modifier: Modifier = Modifier) {
    val turn = if (kind == StatusKind.CONNECTING && rememberAnimationsOn()) {
        rememberInfiniteTransition(label = "spin")
            .animateFloat(0f, FULL_TURN, infiniteRepeatable(tween(SPIN_MS, easing = LinearEasing), RepeatMode.Restart), label = "spin")
    } else {
        null
    }
    MsIcon(kind.icon(), size, kind.color(), modifier.graphicsLayer { rotationZ = turn?.value ?: 0f })
}

/**
 * A thin line's colour (the Soft redesign has almost none: cards carry no border). [darkAlpha] still says how much the line must show:
 * under 0.4 the faint line between rows ([androidx.compose.material3.ColorScheme.outlineVariant]), from 0.4 the outline of a control.
 * [lightAlpha] is kept for the callers; both themes use solid colours.
 */
@Suppress("UNUSED_PARAMETER") // the callers' second value is from before the redesign; the line no longer depends on it
@Composable
fun hairline(darkAlpha: Float, lightAlpha: Float = 1f): Color =
    if (darkAlpha >= STRONG_LINE) MaterialTheme.colorScheme.outline else MaterialTheme.colorScheme.outlineVariant

private const val STRONG_LINE = 0.4f

/** An accent icon on a surface: lime at night, ink in the day (lime is never an icon on the light canvas). */
@Composable
fun accentTint(): Color = if (LocalREauDark.current) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface

/** The brand mark's accent on a surface (the "au" and the crown): the main button's colour, lime at night and ink in the day. */
@Composable
fun brandGold(): Color = MaterialTheme.colorScheme.primary

/** The "NA HORA" chip: the setting takes effect at once, with the projection on. A lime pill with ink letters, as the reference's badges. */
@Composable
fun NowChip(modifier: Modifier = Modifier) {
    Text(
        stringResource(R.string.now_chip),
        style = MaterialTheme.typography.labelSmall,
        color = MaterialTheme.colorScheme.onTertiary,
        modifier = modifier.background(MaterialTheme.colorScheme.tertiary, REauPill).padding(horizontal = 8.dp, vertical = 2.dp),
    )
}

private const val FULL_TURN = 360f
private const val SPIN_MS = 1400
