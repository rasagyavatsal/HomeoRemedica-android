package io.github.rasagyavatsal.homeoremedica.ui

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay

private const val HOLD_MILLIS = 250

/** Whether the launch screen still covers the app, so entrances underneath wait to be seen. */
val LocalLaunching = compositionLocalOf { false }

/**
 * The whole name written out left to right, as with a pen, over the app as it opens, with Homeo above Remedica so
 * it fits narrow screens. It calls [onReveal] as it starts to fade and show the app, and [onDone] once it is gone.
 */
@Composable
fun LaunchScreen(onReveal: () -> Unit, onDone: () -> Unit) {
    val motion = MaterialTheme.motionScheme
    val pen = remember { Animatable(0f) }
    val shown = remember { Animatable(1f) }
    LaunchedEffect(Unit) {
        pen.animateTo(1f, tween(PEN_MILLIS, easing = PenEasing))
        delay(HOLD_MILLIS.toLong())
        onReveal()
        shown.animateTo(0f, motion.slowEffectsSpec())
        onDone()
    }
    Box(
        Modifier
            .fillMaxSize()
            .graphicsLayer { alpha = shown.value }
            .background(MaterialTheme.colorScheme.surface)
            // The app underneath is not touched through it.
            .pointerInput(Unit) { awaitPointerEventScope { while (true) awaitPointerEvent().changes.forEach { it.consume() } } }
            .padding(horizontal = 24.dp),
        contentAlignment = Alignment.Center,
    ) {
        Brand(fontSize = 48.sp, pen = { pen.value }, stacked = true)
    }
}
