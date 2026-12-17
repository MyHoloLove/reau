package com.reau.app.ui.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

// The Soft palette (12/2026 redesign): a cool grey canvas, white cards without borders, near-black ink, and two accents: lime
// (what is on, chosen or live) and mint (what is ready). Night keeps the same shapes on near-black grounds, with the lime as the fill.
// Every pair is held to the floors by BrandContrastTest and StatusContrastTest: letters 4.5:1, icons 3:1.
val SoftCanvas = Color(0xFFEDEDF0)   // the page
val SoftCard = Color(0xFFFFFFFF)     // cards, sheets, dialogs
val SoftChip = Color(0xFFF2F2F5)     // icon plates, quiet buttons, fields inset on a card
val SoftInk = Color(0xFF141416)      // text, the main button, a chosen tab
val SoftMuted = Color(0xFF616167)    // supporting text (5.3:1 on the canvas, 6.2:1 on a card)
val SoftLine = Color(0xFFE2E2E7)     // the few lines left (between the rows of a group)
val SoftOutline = Color(0xFFC9C9CF)
val Lime = Color(0xFFE2F38A)         // on, chosen, live (always with SoftInk letters)
val Mint = Color(0xFFCFE8DC)         // ready
val NightCanvas = Color(0xFF0E0E10)
val NightCard = Color(0xFF1B1B1F)
val NightChip = Color(0xFF26262B)
val NightInk = Color(0xFFF3F3F5)
val NightMuted = Color(0xFFA2A2AA)
val NightLine = Color(0xFF2C2C32)
val NightOutline = Color(0xFF4A4A52)
val NightMint = Color(0xFF1F2E27)

// Aurum: the brand colours of before the redesign. The app's screens no longer use them; they stay for what draws the DASH's own
// look on the phone (the dash preview's mask, the fuel warning) and for the lock screen's black page.
val Ouro = Color(0xFFE1AD01)
val OuroSuave = Color(0xFFC5A059)
val Carvao = Color(0xFF211D16)
val Grafite = Color(0xFF121212)
val Marfim = Color(0xFFECE7DD)
// The 4 status colours (the same in both themes): the icons, the bridge line, a warning's border.
val StatusErro = Color(0xFFD64A4A)
val StatusSucesso = Color(0xFF3E8C45)
val StatusAtencao = Color(0xFFC26A22)
val StatusInfo = Color(0xFF4A82C3)
// The error colour as TEXT (an experimental row's letters, "Delete", "Forget"): StatusErro reads under the 4.5:1 small text needs on
// the night card and on the canvas. A lighter red at night and a darker one in the day; the status icons keep StatusErro.
val ErroTextoNoEscuro = Color(0xFFE86A6A)
val ErroTextoNoClaro = Color(0xFFB3261E)
// The other states as TEXT at night (a card's title, "Granted", "Servidor ligado"): the brand's green, orange and blue read under
// 4.5:1 on the night card. Lighter ones for the letters; the icons keep the brand's, which read at 3:1 or more on every ground. In the
// day theme the letters are SoftInk (the icon carries the colour).
val SucessoTextoNoEscuro = Color(0xFF52A25A)
val AtencaoTextoNoEscuro = Color(0xFFD2802F)
val InfoTextoNoEscuro = Color(0xFF6296D0)
// The rain pill of the Clima screen: the amount in a deep blue in the day theme (5.3:1 on its pill; the night theme writes it in
// InfoTextoNoEscuro, 4.9:1), on a pill of its own, a faint blue that steps 1.1:1 or more from the card in both themes.
val ChuvaTextoNoClaro = Color(0xFF1A5FA8)
val ChuvaFundoNoEscuro = Color(0xFF1D2733)
val ChuvaFundoNoClaro = Color(0xFFE1EAF6)

/** Lime faint over the night card: a chosen row's tint (the state letters still read 4.5:1 on it). */
private val NightLimeTint = Color(0xFF22261A)

val REauDark = darkColorScheme(
    primary = Lime, onPrimary = SoftInk,
    primaryContainer = NightLimeTint, onPrimaryContainer = Lime,
    secondary = NightMuted, onSecondary = NightCanvas,
    tertiary = Lime, onTertiary = SoftInk,
    tertiaryContainer = NightMint, onTertiaryContainer = NightInk,
    background = NightCanvas, onBackground = NightInk,
    surface = NightCanvas, onSurface = NightInk,
    surfaceVariant = NightChip, onSurfaceVariant = NightMuted,
    surfaceContainerLowest = NightCanvas, surfaceContainerLow = NightCard,
    surfaceContainer = NightCard, surfaceContainerHigh = NightCard, surfaceContainerHighest = NightChip,
    outline = NightOutline, outlineVariant = NightLine,
    error = ErroTextoNoEscuro, onError = NightCanvas,
    inverseSurface = NightInk, inverseOnSurface = NightCanvas, inversePrimary = SoftInk,
)

val REauLight = lightColorScheme(
    primary = SoftInk, onPrimary = SoftCard,            // the main button and a chosen tab are ink pills
    primaryContainer = Lime, onPrimaryContainer = SoftInk,
    secondary = SoftMuted, onSecondary = SoftCard,
    tertiary = Lime, onTertiary = SoftInk,
    tertiaryContainer = Mint, onTertiaryContainer = SoftInk,
    background = SoftCanvas, onBackground = SoftInk,
    surface = SoftCanvas, onSurface = SoftInk,
    surfaceVariant = SoftChip, onSurfaceVariant = SoftMuted,
    surfaceContainerLowest = SoftCard, surfaceContainerLow = SoftCard,
    surfaceContainer = SoftCard, surfaceContainerHigh = SoftCard,
    surfaceContainerHighest = SoftChip,
    outline = SoftOutline, outlineVariant = SoftLine,
    error = ErroTextoNoClaro, onError = SoftCard,
    inverseSurface = SoftInk, inverseOnSurface = SoftCard, inversePrimary = Lime,
)

@Immutable
data class REauStatusColors(
    val success: Color = StatusSucesso,
    val warning: Color = StatusAtencao,
    val info: Color = StatusInfo,
    val error: Color = StatusErro,
    /** The "off" state's colour (icon and border). */
    val idle: Color,
    /** Chrome: the solid plates (a device's circle, a chosen tab): ink in the day, a raised grey at night. */
    val chrome: Color = NightChip,
    val onChrome: Color = NightInk,
    /** The states as text (see [com.reau.app.ui.components.textColor]): 4.5:1 on every ground of the theme. */
    val successText: Color = SucessoTextoNoEscuro,
    val warningText: Color = AtencaoTextoNoEscuro,
    val infoText: Color = InfoTextoNoEscuro,
    val errorText: Color = ErroTextoNoEscuro,
    /** The rain pill's amount ("4,2 mm"): blue in both themes, 4.5:1 on the pill and on the card. */
    val rainText: Color = InfoTextoNoEscuro,
    /** The rain pill's fill: a faint blue, a step from the card, solid. */
    val rainChip: Color = ChuvaFundoNoEscuro,
    /** A side of the main screen's bridge that is ready: mint, the reference's "ready" card. */
    val readyFill: Color = NightMint,
)

val REauStatusDark = REauStatusColors(idle = NightMuted)
val REauStatusLight = REauStatusColors(
    idle = SoftMuted, successText = SoftInk, warningText = SoftInk, infoText = SoftInk, errorText = SoftInk,
    rainText = ChuvaTextoNoClaro, rainChip = ChuvaFundoNoClaro, chrome = SoftInk, onChrome = SoftCard, readyFill = Mint,
)

val LocalREauStatus = staticCompositionLocalOf { REauStatusDark }
