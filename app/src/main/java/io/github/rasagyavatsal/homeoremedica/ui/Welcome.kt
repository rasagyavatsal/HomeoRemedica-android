package io.github.rasagyavatsal.homeoremedica.ui

import androidx.compose.material3.Surface
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.requiredSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.BasicText
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.toShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.drawscope.clipRect
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.launch
import java.time.LocalTime

// The empty chat.

/** When the greeting is half written, so the composer can rise in under it. */
const val TAGLINE_MILLIS = PEN_MILLIS / 2

/**
 * The empty chat, its hero moment: a leaf in a cookie of Material's shape library, which springs in, over a time-of-day
 * greeting personalized with the reader's name when available. On phones it sits by the message box.
 */
@Composable
fun Welcome(bottomPadding: Dp, userName: String? = null) {
    val openedAt = remember { LocalTime.now() }
    val line = greeting(openedAt, userName)
    val compact = LocalCompact.current
    Box(
        Modifier.fillMaxSize().padding(start = 24.dp, end = 24.dp, bottom = bottomPadding),
        contentAlignment = if (compact) Alignment.BottomStart else Alignment.Center,
    ) {
        Column(
            Modifier.verticalScroll(rememberScrollState()).padding(vertical = if (compact) 32.dp else 64.dp),
            verticalArrangement = Arrangement.spacedBy(24.dp),
            horizontalAlignment = if (compact) Alignment.Start else Alignment.CenterHorizontally,
        ) {
            Emblem(if (compact) 88.dp else 112.dp)
            Tagline(line, if (compact) TextAlign.Start else TextAlign.Center, Modifier)
        }
    }
}

/** The app's leaf in a nine-sided cookie, which turns and grows in on the slow spatial spring once the launch screen lifts. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun Emblem(size: Dp) {
    val colors = MaterialTheme.colorScheme
    val launching = LocalLaunching.current
    val motion = MaterialTheme.motionScheme
    val grow = remember { Animatable(0f) }
    val fade = remember { Animatable(0f) }
    LaunchedEffect(launching) {
        if (!launching) {
            launch { fade.animateTo(1f, motion.slowEffectsSpec()) }
            grow.animateTo(1f, motion.slowSpatialSpec())
        }
    }
    Box(
        Modifier
            .requiredSize(size)
            .graphicsLayer {
                scaleX = grow.value
                scaleY = grow.value
                alpha = fade.value
            },
        contentAlignment = Alignment.Center,
    ) {
        Surface(
            Modifier
                .matchParentSize()
                .graphicsLayer { rotationZ = -120f * (1 - grow.value) },
            shape = MaterialShapes.Cookie9Sided.toShape(),
            color = colors.primaryContainer,
        ) {}
        Icon(Icons.Leaf, contentDescription = null, tint = colors.onPrimaryContainer, modifier = Modifier.size(size * 0.45f))
    }
}

/**
 * The greeting in Material's emphasized display type, written out as the name is once the launch screen lifts:
 * one line after another, as a pen would.
 */
@Composable
private fun Tagline(text: String, align: TextAlign, modifier: Modifier) {
    val launching = LocalLaunching.current
    val pen = remember { Animatable(0f) }
    LaunchedEffect(launching) { if (!launching) pen.animateTo(1f, tween(PEN_MILLIS, easing = PenEasing)) }
    var layout by remember { mutableStateOf<TextLayoutResult?>(null) }
    BasicText(
        text,
        style = (if (LocalCompact.current) MaterialTheme.typography.displaySmallEmphasized else MaterialTheme.typography.displayMediumEmphasized).copy(
            color = MaterialTheme.colorScheme.onSurface,
            textAlign = align,
        ),
        onTextLayout = { layout = it },
        modifier = modifier.semantics { heading() }.drawWithContent {
            val lines = layout ?: return@drawWithContent
            // The pen's progress runs along the lines laid end to end.
            var ink = pen.value * (0 until lines.lineCount).sumOf { (lines.getLineRight(it) - lines.getLineLeft(it)).toDouble() }.toFloat()
            for (index in 0 until lines.lineCount) {
                if (ink <= 0f) break
                val left = lines.getLineLeft(index)
                val width = lines.getLineRight(index) - left
                // Serif tails can reach past the outer lines' boxes, so those keep a little room; inner edges stay
                // exact so one line's pen never shows the next.
                val slack = (lines.getLineBottom(index) - lines.getLineTop(index)) * 0.2f
                val top = lines.getLineTop(index) - if (index == 0) slack else 0f
                val bottom = lines.getLineBottom(index) + if (index == lines.lineCount - 1) slack else 0f
                clipRect(left, top, left + minOf(ink, width), bottom) {
                    this@drawWithContent.drawContent()
                }
                ink -= width
            }
        },
    )
}
