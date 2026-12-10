package io.github.rasagyavatsal.homeoremedica.ui.theme

import androidx.compose.animation.core.Animatable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.isSpecified
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.layer.GraphicsLayer
import androidx.compose.ui.graphics.layer.drawLayer
import androidx.compose.ui.graphics.rememberGraphicsLayer
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.launch
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.TextStyle
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import android.os.Build
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialExpressiveTheme
import androidx.compose.material3.MotionScheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.platform.LocalContext
import io.github.rasagyavatsal.homeoremedica.R

/** Faces beside Material's type scale: monospace for code, and the serif of the name and the greeting. */
object Fonts {
    val mono: FontFamily = FontFamily.Monospace
    /** The wordmark's face only. */
    val brand: FontFamily = FontFamily(Font(R.font.instrument_serif), Font(R.font.instrument_serif_italic, style = FontStyle.Italic))
}

// Material 3 colour schemes generated from the brand's herb green, #3D6B4F, with Material's tonal spot scheme.

private val LightScheme = lightColorScheme(
    primary = Color(0xFF2A6A47),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFAEF2C5),
    onPrimaryContainer = Color(0xFF0A5131),
    inversePrimary = Color(0xFF93D5AA),
    secondary = Color(0xFF4E6354),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFD1E8D5),
    onSecondaryContainer = Color(0xFF374B3E),
    tertiary = Color(0xFF3B6471),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFBFE9F8),
    onTertiaryContainer = Color(0xFF224C58),
    background = Color(0xFFF6FBF4),
    onBackground = Color(0xFF181D19),
    surface = Color(0xFFF6FBF4),
    onSurface = Color(0xFF181D19),
    surfaceVariant = Color(0xFFDCE5DC),
    onSurfaceVariant = Color(0xFF414942),
    surfaceTint = Color(0xFF2A6A47),
    inverseSurface = Color(0xFF2C322D),
    inverseOnSurface = Color(0xFFEDF2EB),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF93000A),
    outline = Color(0xFF717972),
    outlineVariant = Color(0xFFC0C9C0),
    scrim = Color(0xFF000000),
    surfaceBright = Color(0xFFF6FBF4),
    surfaceDim = Color(0xFFD6DBD5),
    surfaceContainer = Color(0xFFEAEFE8),
    surfaceContainerHigh = Color(0xFFE4EAE3),
    surfaceContainerHighest = Color(0xFFDFE4DD),
    surfaceContainerLow = Color(0xFFF0F5EE),
    surfaceContainerLowest = Color(0xFFFFFFFF),
)

private val DarkScheme = darkColorScheme(
    primary = Color(0xFF93D5AA),
    onPrimary = Color(0xFF00391F),
    primaryContainer = Color(0xFF0A5131),
    onPrimaryContainer = Color(0xFFAEF2C5),
    inversePrimary = Color(0xFF2A6A47),
    secondary = Color(0xFFB5CCBA),
    onSecondary = Color(0xFF213528),
    secondaryContainer = Color(0xFF374B3E),
    onSecondaryContainer = Color(0xFFD1E8D5),
    tertiary = Color(0xFFA3CDDB),
    onTertiary = Color(0xFF033541),
    tertiaryContainer = Color(0xFF224C58),
    onTertiaryContainer = Color(0xFFBFE9F8),
    background = Color(0xFF0F1511),
    onBackground = Color(0xFFDFE4DD),
    surface = Color(0xFF0F1511),
    onSurface = Color(0xFFDFE4DD),
    surfaceVariant = Color(0xFF414942),
    onSurfaceVariant = Color(0xFFC0C9C0),
    surfaceTint = Color(0xFF93D5AA),
    inverseSurface = Color(0xFFDFE4DD),
    inverseOnSurface = Color(0xFF2C322D),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6),
    outline = Color(0xFF8A938B),
    outlineVariant = Color(0xFF414942),
    scrim = Color(0xFF000000),
    surfaceBright = Color(0xFF353B36),
    surfaceDim = Color(0xFF0F1511),
    surfaceContainer = Color(0xFF1B211D),
    surfaceContainerHigh = Color(0xFF262B27),
    surfaceContainerHighest = Color(0xFF313632),
    surfaceContainerLow = Color(0xFF181D19),
    surfaceContainerLowest = Color(0xFF0A0F0C),
)

/** Whether this device can take its colours from the wallpaper, which Android offers from 12. */
val DynamicColorAvailable: Boolean get() = Build.VERSION.SDK_INT >= Build.VERSION_CODES.S

/** The light and dark schemes: the wallpaper's when [dynamic] and the device offers them, else the brand's. */
@Composable
private fun colorSchemes(dynamic: Boolean): Pair<ColorScheme, ColorScheme> {
    if (dynamic && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val context = LocalContext.current
        return dynamicLightColorScheme(context) to dynamicDarkColorScheme(context)
    }
    return LightScheme to DarkScheme
}

/** The colour behind the app's window before Compose draws, for [dark] or light. */
fun windowBackground(dark: Boolean): Color = if (dark) DarkScheme.surface else LightScheme.surface

/**
 * Material's type scale in the system's sans face, with its emphasized styles for what leads a screen; the name
 * uses [Fonts.brand]. Typography() leaves each emphasized style equal to its baseline one, so they are spelled
 * out here with Material 3 Expressive's weights: medium for display, headline, title large and body, bold for
 * the smaller titles and the labels.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
private val Typography = Typography().let { base ->
    fun TextStyle.weighted(weight: FontWeight) = copy(fontWeight = weight)
    Typography(
        displayLarge = base.displayLarge,
        displayMedium = base.displayMedium,
        displaySmall = base.displaySmall,
        headlineLarge = base.headlineLarge,
        headlineMedium = base.headlineMedium,
        headlineSmall = base.headlineSmall,
        titleLarge = base.titleLarge,
        titleMedium = base.titleMedium,
        titleSmall = base.titleSmall,
        bodyLarge = base.bodyLarge,
        bodyMedium = base.bodyMedium,
        bodySmall = base.bodySmall,
        labelLarge = base.labelLarge,
        labelMedium = base.labelMedium,
        labelSmall = base.labelSmall,
        displayLargeEmphasized = base.displayLarge.weighted(FontWeight.Medium),
        displayMediumEmphasized = base.displayMedium.weighted(FontWeight.Medium),
        displaySmallEmphasized = base.displaySmall.weighted(FontWeight.Medium),
        headlineLargeEmphasized = base.headlineLarge.weighted(FontWeight.Medium),
        headlineMediumEmphasized = base.headlineMedium.weighted(FontWeight.Medium),
        headlineSmallEmphasized = base.headlineSmall.weighted(FontWeight.Medium),
        titleLargeEmphasized = base.titleLarge.weighted(FontWeight.Medium),
        titleMediumEmphasized = base.titleMedium.weighted(FontWeight.Bold),
        titleSmallEmphasized = base.titleSmall.weighted(FontWeight.Bold),
        bodyLargeEmphasized = base.bodyLarge.weighted(FontWeight.Medium),
        bodyMediumEmphasized = base.bodyMedium.weighted(FontWeight.Medium),
        bodySmallEmphasized = base.bodySmall.weighted(FontWeight.Medium),
        labelLargeEmphasized = base.labelLarge.weighted(FontWeight.Bold),
        labelMediumEmphasized = base.labelMedium.weighted(FontWeight.Bold),
        labelSmallEmphasized = base.labelSmall.weighted(FontWeight.Bold),
    )
}

/** Material 3 Expressive's spring motion, which every component and the app's own animations follow. */
private val Motion = MotionScheme.expressive()

/** Material's shape scale, made once so the theme hands its readers the same one each time. */
private val AppShapes = Shapes()

/** The colour theme: the system's, or one the reader chose. */
enum class ThemeChoice(val key: String, val label: String) {
    System("system", "System theme"),
    Light("light", "Light theme"),
    Dark("dark", "Dark theme");

    /** The next theme the toggle steps to. */
    val next: ThemeChoice get() = entries[(ordinal + 1) % entries.size]
}

/**
 * The chosen theme and a way to choose another, for the theme toggle and picker, and whether colours come from
 * the wallpaper.
 */
class ThemeControl(
    val choice: ThemeChoice,
    val dynamic: Boolean = false,
    val setDynamic: (Boolean) -> Unit = {},
    val choose: (ThemeChoice) -> Unit,
) {
    /** Step to the next theme, as the toggle does. */
    val cycle: () -> Unit = { choose(choice.next) }
}

val LocalThemeControl = staticCompositionLocalOf { ThemeControl(ThemeChoice.System, choose = {}) }

/**
 * Material 3 Expressive in the brand's colours, or the wallpaper's when [dynamic]: its springs, its rounder shape
 * scale and its type scale with emphasized styles.
 */
@Composable
fun HomeoRemedicaTheme(dark: Boolean = isSystemInDarkTheme(), dynamic: Boolean = false, content: @Composable () -> Unit) {
    val schemes = colorSchemes(dynamic)
    MaterialExpressiveTheme(
        colorScheme = if (dark) schemes.second else schemes.first,
        motionScheme = Motion,
        shapes = AppShapes,
        typography = Typography,
        content = content,
    )
}

/**
 * Crossfades a change of theme: [change] takes a picture of each window drawn with [Modifier.themeFade], makes the
 * change, which is then drawn once, and fades the pictures out over it on the slow effects spring. Blending the
 * colours themselves would recompose and redraw the whole app on every frame of the fade.
 */
@Stable
class ThemeFade internal constructor(private val scope: CoroutineScope) {
    private val layers = mutableListOf<GraphicsLayer>()
    private var pictures by mutableStateOf<Map<GraphicsLayer, ImageBitmap>>(emptyMap())
    private val cover = Animatable(0f)
    private var fading: Job? = null
    // Changes not yet made, which a change made while the pictures are taken carries along with its own.
    private val pending = mutableListOf<() -> Unit>()

    fun change(apply: () -> Unit) {
        pending += apply
        fading?.cancel()
        fading = scope.launch {
            pictures = layers.mapNotNull { layer -> runCatching { layer to layer.toImageBitmap() }.getOrNull() }.toMap()
            cover.snapTo(1f)
            pending.forEach { it() }
            pending.clear()
            try {
                cover.animateTo(0f, Motion.slowEffectsSpec())
            } finally {
                pictures = emptyMap()
            }
        }
    }

    internal fun add(layer: GraphicsLayer) = layers.add(layer)
    internal fun remove(layer: GraphicsLayer) = layers.remove(layer)
    internal fun DrawScope.drawPicture(layer: GraphicsLayer) {
        pictures[layer]?.let { drawImage(it, alpha = cover.value) }
    }
}

@Composable
fun rememberThemeFade(): ThemeFade {
    val scope = rememberCoroutineScope()
    return remember(scope) { ThemeFade(scope) }
}

val LocalThemeFade = staticCompositionLocalOf<ThemeFade?> { null }

/**
 * Draws a window's content, over [background] if it has none of its own, under the picture of it that a change of
 * theme fades out. Each window the theme can change under, such as a sheet with the theme picker, takes this at
 * its root.
 */
@Composable
fun Modifier.themeFade(background: Color = Color.Unspecified): Modifier {
    val fade = LocalThemeFade.current ?: return this
    val layer = rememberGraphicsLayer()
    DisposableEffect(fade, layer) {
        fade.add(layer)
        onDispose { fade.remove(layer) }
    }
    return drawWithContent {
        layer.record {
            if (background.isSpecified) drawRect(background)
            this@drawWithContent.drawContent()
        }
        drawLayer(layer)
        with(fade) { drawPicture(layer) }
    }
}
