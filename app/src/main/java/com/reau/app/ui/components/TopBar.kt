@file:Suppress("LongParameterList") // a component takes one parameter per thing it shows, each with its default (as Material 3's)

package com.reau.app.ui.components

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.IconButton
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.vector.PathParser
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.reau.app.R

/** The top bar's height, the same on every screen: the main screen's ("REau" centred), which the inner screens' bars match. */
val TopBarHeight = 56.dp

/**
 * The fixed top bar (only the content under it scrolls), on the page's own canvas with no line under it (the Soft redesign). Without
 * [title], the main screen's: the launcher mark and "REau" at the start (a back button before them when [onBack] is given) and
 * [actions] at the end ([TopBarAction]: round white plates). With it, an inner screen's: back ([onBack], tag [backTag]) on its
 * round plate and the title ([titleTag], [titleStyle]), then [actions]. [markBesideName] is kept for the callers: the mark is always
 * beside the name now.
 */
@Suppress("UNUSED_PARAMETER") // markBesideName: the callers still pass it
@Composable
fun REauTopBar(
    title: String? = null,
    onBack: (() -> Unit)? = null,
    titleTag: String = "screen_title",
    backTag: String = "back",
    titleStyle: TextStyle = MaterialTheme.typography.headlineSmall,
    markBesideName: Boolean = false,
    actions: @Composable RowScope.() -> Unit = {},
) {
    val ink = MaterialTheme.colorScheme.onSurface
    Column(Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.background).statusBarsPadding().testTag("top_bar")) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = TopBarHeight + 8.dp).padding(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            if (onBack != null) TopBarAction(R.drawable.ic_ms_arrow_back, stringResource(R.string.action_back), onBack, backTag)
            if (title == null) {
                Row(Modifier.weight(1f), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    BrandIcon(32.dp, ink = ink)
                    BrandName(26.sp)
                }
            } else {
                Text(brandTitle(title, brandGold()), style = titleStyle, color = ink, modifier = Modifier.weight(1f).semantics { heading() }.testTag(titleTag))
            }
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                CompositionLocalProvider(LocalContentColor provides ink) { actions() }
            }
        }
    }
}

/** An action of the top bar: the [icon] on a round white plate, 44 dp inside its 48 dp touch target (the reference's round buttons). */
@Composable
fun TopBarAction(@DrawableRes icon: Int, description: String, onClick: () -> Unit, tag: String) {
    IconButton(onClick = onClick, modifier = Modifier.size(48.dp).testTag(tag)) {
        Box(Modifier.size(44.dp).background(MaterialTheme.colorScheme.surfaceContainer, CircleShape), contentAlignment = Alignment.Center) {
            MsIcon(icon, 22.dp, MaterialTheme.colorScheme.onSurface, description = description)
        }
    }
}

/** A title with the app's name in it ("O REau e os seus dados"): the "au" of every "REau" in [gold], as on the main screen. */
internal fun brandTitle(title: String, gold: Color): AnnotatedString = buildAnnotatedString {
    var from = 0
    while (true) {
        val at = title.indexOf("REau", from)
        if (at < 0) {
            append(title.substring(from))
            break
        }
        append(title.substring(from, at + 2))
        withStyle(SpanStyle(color = gold)) { append("au") }
        from = at + 4
    }
}

/** The paths of the launcher icon's drawing (`ic_launcher_foreground`, a 108 x 108 canvas), parsed once. */
private class BrandMark(
    val ring: Path = path("M34,61 A20,20 0 1,1 74,61 A20,20 0 1,1 34,61 Z"),
    val crown: Path = path("M38,46 L35,31 L45.5,38.5 L54,25.5 L62.5,38.5 L73,31 L70,46 Z"),
    val dots: Path = path(
        "M32.4,30.2 A2.6,2.6 0 1,1 37.6,30.2 A2.6,2.6 0 1,1 32.4,30.2 Z M51.4,24.3 A2.6,2.6 0 1,1 56.6,24.3 " +
            "A2.6,2.6 0 1,1 51.4,24.3 Z M70.4,30.2 A2.6,2.6 0 1,1 75.6,30.2 A2.6,2.6 0 1,1 70.4,30.2 Z",
    ),
    val arrow: Path = path("M54,50.5 L62,70 L54,65.5 L46,70 Z"),
)

private fun path(data: String): Path = PathParser().parsePathString(data).toPath()

/**
 * The launcher icon's drawing (the crown over the ring, and the arrow) without its black plate, in the theme's colours: the
 * crown and the ring in [brandGold], the arrow in [ink] (the text colour of where it sits). [height] is its height; it is 50/64 as wide (the drawing's
 * own box, cut out of the 108 dp canvas).
 */
@Composable
fun BrandIcon(
    height: Dp,
    modifier: Modifier = Modifier,
    tag: String = "brand_icon",
    ink: Color = MaterialTheme.colorScheme.onSurface,
) {
    val gold = brandGold()
    val mark = remember { BrandMark() }
    Canvas(modifier.size(width = height * 50f / 64f, height = height).testTag(tag)) {
        val k = size.height / 64f
        withTransform({
            scale(k, k, Offset.Zero)
            translate(-29f, -20.5f)
        }) {
            drawPath(mark.ring, gold, style = Stroke(width = 5f))
            drawPath(mark.crown, gold)
            drawPath(mark.dots, gold)
            drawPath(mark.arrow, ink)
        }
    }
}

/** "REau" in Hanken 600: "RE" in [re], "au" in [au] (the brand accent: lime at night, ink in the day). */
@Composable
fun BrandName(
    size: TextUnit,
    modifier: Modifier = Modifier,
    re: Color = MaterialTheme.colorScheme.onSurface,
    au: Color = MaterialTheme.colorScheme.primary,
    tag: String = "title",
) {
    val gold = au
    Text(
        buildAnnotatedString {
            withStyle(SpanStyle(color = re)) { append("RE") }
            withStyle(SpanStyle(color = gold)) { append("au") }
        },
        style = MaterialTheme.typography.displaySmall.copy(fontSize = size, lineHeight = size),
        modifier = modifier.testTag(tag),
    )
}
