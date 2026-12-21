package io.github.rasagyavatsal.homeoremedica.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.foundation.text.BasicText
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextGeometricTransform
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import io.github.rasagyavatsal.homeoremedica.ui.theme.Fonts

/** Keys that have already played their entrance, so items scrolled back into view do not replay it. */
class Entrances {
    private val seen = mutableSetOf<Any>()
    fun first(key: Any): Boolean = seen.add(key)
}

val LocalEntrances = compositionLocalOf { Entrances() }

/**
 * An entrance: up 12dp on the expressive spatial spring, which settles with a little bounce, as it fades in on the
 * effects spring; after [delayMillis] and once the launch screen lifts.
 */
@Composable
fun Modifier.rise(key: Any, delayMillis: Int = 0): Modifier {
    val entrances = LocalEntrances.current
    val launching = LocalLaunching.current
    val motion = MaterialTheme.motionScheme
    val first = remember(key) { entrances.first(key) }
    val lift = remember(key) { Animatable(if (first) 1f else 0f) }
    val fade = remember(key) { Animatable(if (first) 0f else 1f) }
    LaunchedEffect(key, launching) {
        if (launching || fade.value == 1f) return@LaunchedEffect
        delay(delayMillis.toLong())
        launch { fade.animateTo(1f, motion.defaultEffectsSpec()) }
        lift.animateTo(0f, motion.defaultSpatialSpec())
    }
    return graphicsLayer {
        alpha = fade.value
        translationY = lift.value * 12.dp.toPx()
    }
}

// How long the pen takes to write the name and the greeting, and its curve.
const val PEN_MILLIS = 1300
val PenEasing = CubicBezierEasing(0.65f, 0f, 0.35f, 1f)

/** Draws only the first [pen] of this, from the left, as if written out with a pen. */
fun Modifier.penStroke(pen: () -> Float): Modifier = drawWithContent {
    clipRect(right = size.width * pen(), top = -size.height, bottom = size.height * 2) { this@drawWithContent.drawContent() }
}

/**
 * The name: italic Homeo in the primary colour followed by Remedica. [pen] is how much of it is written
 * out, left to right.
 */
@Composable
fun Brand(modifier: Modifier = Modifier, fontSize: TextUnit = 23.sp, pen: () -> Float = { 1f }) {
    val colors = MaterialTheme.colorScheme
    BasicText(
        buildAnnotatedString {
            // Slant the same Manrope face so Android keeps the wordmark at one weight.
            val homeo = SpanStyle(color = colors.primary, textGeometricTransform = TextGeometricTransform(skewX = -0.2f))
            withStyle(homeo) { append("Homeo") }
            append("Remedica")
        },
        style = TextStyle(
            color = colors.onSurface,
            fontFamily = Fonts.brand,
            fontWeight = FontWeight.SemiBold,
            fontSize = fontSize,
            letterSpacing = (-0.02).em,
        ),
        maxLines = 1,
        overflow = TextOverflow.Ellipsis,
        modifier = modifier
            .semantics { heading() }
            .penStroke(pen),
    )
}
