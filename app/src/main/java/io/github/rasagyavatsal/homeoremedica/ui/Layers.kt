package io.github.rasagyavatsal.homeoremedica.ui

import io.github.rasagyavatsal.homeoremedica.ui.theme.themeFade
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/** From this width the window is Material's expanded size class, where the app lays out for tablets and the like. */
val ExpandedFrom = 840.dp

/**
 * Whether the window is narrower than [ExpandedFrom], Material's compact and medium size classes, where the app
 * uses a phone's ways of showing things: a modal drawer and bottom sheets.
 */
val LocalCompact = compositionLocalOf { true }

/** The app's frame: it says whether the window is [LocalCompact]. */
@Composable
fun AppFrame(content: @Composable () -> Unit) {
    BoxWithConstraints(Modifier.fillMaxSize().themeFade(MaterialTheme.colorScheme.surface)) {
        CompositionLocalProvider(LocalCompact provides (maxWidth < ExpandedFrom), content = content)
    }
}
