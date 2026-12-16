package io.github.rasagyavatsal.homeoremedica.ui

import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.SegmentedListItem
import androidx.compose.ui.semantics.role
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CheckableDropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.ui.text.style.TextOverflow
import kotlinx.coroutines.launch
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.window.DialogWindowProvider
import androidx.core.view.WindowCompat
import io.github.rasagyavatsal.homeoremedica.ui.theme.DynamicColorAvailable
import io.github.rasagyavatsal.homeoremedica.ui.theme.LocalThemeControl
import io.github.rasagyavatsal.homeoremedica.ui.theme.ThemeChoice

/** An icon button that steps through the system, light and dark themes. */
@Composable
fun ThemeToggle(modifier: Modifier = Modifier) {
    val control = LocalThemeControl.current
    val choice = control.choice
    // Each new icon turns in; the first one shows at once.
    val first = remember { mutableStateOf(true) }
    SideEffect { first.value = false }
    IconButton(control.cycle, shapes = IconButtonDefaults.shapes(), modifier = modifier) {
        key(choice) {
            val motion = MaterialTheme.motionScheme
            val turn = remember { Animatable(if (first.value) 1f else 0f) }
            val fade = remember { Animatable(if (first.value) 1f else 0f) }
            LaunchedEffect(Unit) {
                launch { fade.animateTo(1f, motion.fastEffectsSpec()) }
                turn.animateTo(1f, motion.fastSpatialSpec())
            }
            Icon(
                choice.icon,
                contentDescription = choice.label,
                modifier = Modifier.graphicsLayer {
                    alpha = fade.value
                    rotationZ = -90f * (1 - turn.value)
                    val scale = 0.6f + 0.4f * turn.value
                    scaleX = scale
                    scaleY = scale
                },
            )
        }
    }
}

/**
 * The system, light and dark themes as a connected button group, Material 3 Expressive's single choice in place of
 * segmented buttons: the chosen one turns fully round.
 */
@Composable
fun ThemePicker(modifier: Modifier = Modifier) {
    val control = LocalThemeControl.current
    val haptics = LocalHapticFeedback.current
    val last = ThemeChoice.entries.lastIndex
    Row(
        modifier.fillMaxWidth().selectableGroup(),
        horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
    ) {
        ThemeChoice.entries.forEachIndexed { index, choice ->
            val chosen = choice == control.choice
            ToggleButton(
                checked = chosen,
                onCheckedChange = {
                    if (!chosen) haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
                    control.choose(choice)
                },
                shapes = when (index) {
                    0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                    last -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                    else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                },
                colors = ToggleButtonDefaults.colors(
                    containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    checkedContainerColor = MaterialTheme.colorScheme.primary,
                    checkedContentColor = MaterialTheme.colorScheme.onPrimary,
                ),
                modifier = Modifier
                    .weight(1f)
                    .semantics {
                        role = Role.RadioButton
                        contentDescription = choice.label
                    },
            ) {
                val motion = MaterialTheme.motionScheme
                AnimatedContent(
                    chosen,
                    transitionSpec = {
                        (fadeIn(motion.fastEffectsSpec()) + scaleIn(motion.fastSpatialSpec(), initialScale = 0.6f))
                            .togetherWith(fadeOut(motion.fastEffectsSpec()) + scaleOut(motion.fastSpatialSpec(), targetScale = 0.6f))
                    },
                    label = "themeIcon",
                ) { selected ->
                    Icon(if (selected) Icons.Check else choice.icon, contentDescription = null, Modifier.size(ButtonDefaults.IconSize))
                }
                Spacer(Modifier.size(ButtonDefaults.IconSpacing))
                Text(choice.name, maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
            }
        }
    }
}

/** A switch that takes the app's colours from the wallpaper, where Android offers them, as a segmented list item. */
@Composable
fun DynamicColorSwitch(modifier: Modifier = Modifier) {
    if (!DynamicColorAvailable) return
    val control = LocalThemeControl.current
    SegmentedListItem(
        checked = control.dynamic,
        onCheckedChange = { control.setDynamic(it) },
        shapes = ListItemDefaults.segmentedShapes(0, 1),
        colors = ListItemDefaults.segmentedColors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh),
        leadingContent = { Icon(Icons.Palette, contentDescription = null) },
        supportingContent = { Text("Match the app to your wallpaper") },
        trailingContent = { ExpressiveSwitch(checked = control.dynamic) },
        modifier = modifier,
    ) {
        Text("Wallpaper colours")
    }
}

/** The same switch as a checkable item of the account menu on wide screens. */
@Composable
fun DynamicColorMenuItem() {
    val control = LocalThemeControl.current
    CheckableDropdownMenuItem(
        checked = control.dynamic,
        onCheckedChange = { control.setDynamic(it) },
        text = { Text("Wallpaper colours") },
        shapes = MenuDefaults.itemShape(0, 1),
        leadingIcon = { Icon(Icons.Palette, contentDescription = null) },
        trailingContent = { ExpressiveSwitch(checked = control.dynamic) },
    )
}

/** Material 3 Expressive switch with a checkmark in the thumb when on. */
@Composable
private fun ExpressiveSwitch(checked: Boolean) {
    Switch(
        checked = checked,
        onCheckedChange = null,
        thumbContent = if (checked) {
            { Icon(Icons.Check, contentDescription = null, Modifier.size(SwitchDefaults.IconSize)) }
        } else {
            null
        },
    )
}

private val ThemeChoice.icon: ImageVector @Composable get() = when (this) {
    ThemeChoice.System -> Icons.Monitor
    ThemeChoice.Light -> Icons.Sun
    ThemeChoice.Dark -> Icons.Moon
}

/**
 * Keeps the status and navigation bar icons of the modal sheet or dialog this is composed in readable as the theme
 * changes. A modal bottom sheet sets them only when it opens, and the theme can change from a picker inside it.
 */
@Composable
fun BarsFollowTheme() {
    val view = LocalView.current
    val dark = MaterialTheme.colorScheme.surface.luminance() < 0.5f
    SideEffect {
        val window = generateSequence(view.parent) { it.parent }.filterIsInstance<DialogWindowProvider>().firstOrNull()?.window
            ?: return@SideEffect
        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = !dark
            isAppearanceLightNavigationBars = !dark
        }
    }
}
