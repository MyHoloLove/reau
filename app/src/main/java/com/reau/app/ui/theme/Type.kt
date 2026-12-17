package com.reau.app.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.reau.app.R

// The fonts live in res/font, inside the APK
// (REau downloads nothing): static instances of Google Fonts' variable files, all OFL 1.1 (licenses/fonts/).
// fraunces_500.ttf, fraunces_600.ttf · hanken_grotesk_400/500/600.ttf · jetbrains_mono_400/500.ttf
val Fraunces = FontFamily(Font(R.font.fraunces_500, FontWeight.Medium), Font(R.font.fraunces_600, FontWeight.SemiBold))
val Hanken = FontFamily(
    Font(R.font.hanken_grotesk_400, FontWeight.Normal),
    Font(R.font.hanken_grotesk_500, FontWeight.Medium),
    Font(R.font.hanken_grotesk_600, FontWeight.SemiBold),
)
val JetBrainsMono = FontFamily(Font(R.font.jetbrains_mono_400, FontWeight.Normal), Font(R.font.jetbrains_mono_500, FontWeight.Medium))

// The Soft redesign (12/2026): Hanken Grotesk everywhere, the large sizes at the regular weight with tight tracking (the reference's
// "Client Dashboard"), section labels in sentence case instead of mono capitals. Fraunces stays declared for the credits' list of fonts.
val REauTypography = Typography(
    // "REau"
    displaySmall = TextStyle(fontFamily = Hanken, fontWeight = FontWeight.SemiBold, fontSize = 30.sp, lineHeight = 32.sp, letterSpacing = (-0.035).em),
    // headline
    headlineLarge = TextStyle(fontFamily = Hanken, fontWeight = FontWeight.Normal, fontSize = 34.sp, lineHeight = 38.sp, letterSpacing = (-0.03).em),
    // bridge card
    headlineMedium = TextStyle(fontFamily = Hanken, fontWeight = FontWeight.Normal, fontSize = 32.sp, lineHeight = 36.sp, letterSpacing = (-0.03).em),
    // screen title
    headlineSmall = TextStyle(fontFamily = Hanken, fontWeight = FontWeight.Normal, fontSize = 27.sp, lineHeight = 31.sp, letterSpacing = (-0.025).em),
    // sheet, dialog
    titleLarge = TextStyle(fontFamily = Hanken, fontWeight = FontWeight.Medium, fontSize = 21.sp, lineHeight = 26.sp, letterSpacing = (-0.015).em),
    // shortcut
    titleMedium = TextStyle(fontFamily = Hanken, fontWeight = FontWeight.Medium, fontSize = 16.sp, lineHeight = 20.sp, letterSpacing = (-0.005).em),
    // row title
    titleSmall = TextStyle(fontFamily = Hanken, fontWeight = FontWeight.Medium, fontSize = 15.5.sp, lineHeight = 20.sp),
    bodyLarge = TextStyle(fontFamily = Hanken, fontWeight = FontWeight.Normal, fontSize = 15.sp, lineHeight = 24.sp),
    bodyMedium = TextStyle(fontFamily = Hanken, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 21.sp),
    // supporting line
    bodySmall = TextStyle(fontFamily = Hanken, fontWeight = FontWeight.Normal, fontSize = 13.sp, lineHeight = 18.sp),
    // buttons
    labelLarge = TextStyle(fontFamily = Hanken, fontWeight = FontWeight.Medium, fontSize = 15.sp, lineHeight = 18.sp),
    // a section's label ("Worked this week" in the reference): small, sentence case, muted
    labelMedium = TextStyle(fontFamily = Hanken, fontWeight = FontWeight.Medium, fontSize = 13.sp, lineHeight = 16.sp, letterSpacing = 0.01.em),
    // the NA HORA chip
    labelSmall = TextStyle(fontFamily = Hanken, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, lineHeight = 16.sp, letterSpacing = 0.02.em),
)

/** REau's own: the log, the technical line, the counters' values. 12 sp is the floor of every text of the app. */
val REauMono = TextStyle(fontFamily = JetBrainsMono, fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 18.sp)

/** [REauMono] on a tighter line, for the technical lines under a title. */
val REauMonoCompact = REauMono.copy(lineHeight = 16.sp)
val REauCounterValue = TextStyle(fontFamily = JetBrainsMono, fontWeight = FontWeight.Medium, fontSize = 18.sp)
