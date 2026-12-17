package com.reau.app.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.unit.dp

// The Soft redesign: soft, deep corners (the reference's cards are about 28 dp) and pill buttons ([REauPill]).
val REauShapes = Shapes(
    extraSmall = RoundedCornerShape(10.dp),  // chips
    small = RoundedCornerShape(16.dp),       // counters, fields
    medium = RoundedCornerShape(24.dp),      // shortcuts, state indicators
    large = RoundedCornerShape(28.dp),       // group cards
    extraLarge = RoundedCornerShape(32.dp),  // bridge card, sheets
)

/** Every button of the app: a pill. */
val REauPill = RoundedCornerShape(percent = 50)

object REauSpace { val xs = 4.dp; val s = 8.dp; val m = 12.dp; val l = 16.dp; val xl = 20.dp; val xxl = 24.dp; val touch = 48.dp }

/**
 * The Soft theme (light canvas and white cards in the day, near-black at night), dark first. The app passes [dark] from the rider's "Tema" ([LocalREauNight]); without it, the system's.
 */
@Composable
fun REauTheme(dark: Boolean = isSystemInDarkTheme(), content: @Composable () -> Unit) {
    CompositionLocalProvider(LocalREauStatus provides if (dark) REauStatusDark else REauStatusLight, LocalREauDark provides dark) {
        MaterialTheme(
            colorScheme = if (dark) REauDark else REauLight,
            typography = REauTypography,
            shapes = REauShapes,
            content = content,
        )
    }
}

/** Whether the theme in force is the dark one: the components draw borders and gold differently in each. */
val LocalREauDark = staticCompositionLocalOf { true }

/** Whether it is night for the app's theme (the rider's "Tema", by the sun or fixed): dark at night. Dark by default. */
val LocalREauNight = staticCompositionLocalOf { true }
