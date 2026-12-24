package io.github.rasagyavatsal.homeoremedica.ui

import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.launch
import androidx.compose.ui.window.DialogWindowProvider
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.remember
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.setValue
import androidx.compose.runtime.getValue
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.layout.Box
import androidx.compose.animation.core.animate
import androidx.compose.animation.core.Animatable
import androidx.activity.compose.PredictiveBackHandler
import androidx.activity.BackEventCompat
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialogDefaults
import androidx.compose.material3.BasicAlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties

/**
 * A task such as signing in: Material's full-screen dialog on phones, with a close button in its top app bar
 * and room for the keyboard, and a basic dialog on wide screens. When [onClose] is null, the task is mandatory:
 * it renders directly as a full-screen surface with no close button or scrim dismissal, and system Back follows
 * normal Activity behavior instead of dismissing into the app.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskPage(title: String, onClose: (() -> Unit)?, header: @Composable () -> Unit, content: @Composable () -> Unit) {
    if (!LocalCompact.current) {
        val card: @Composable (short: Boolean) -> Unit = { short ->
            Surface(
                shape = AlertDialogDefaults.shape,
                color = AlertDialogDefaults.containerColor,
                tonalElevation = AlertDialogDefaults.TonalElevation,
            ) {
                // Two panes: the header on the left and the form, which scrolls on short screens, on the right.
                Row(
                    Modifier.padding(if (short) 20.dp else 32.dp),
                    horizontalArrangement = Arrangement.spacedBy(if (short) 24.dp else 32.dp),
                ) {
                    Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) { header() }
                    Column(
                        Modifier.weight(1f).verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(if (short) 12.dp else 20.dp),
                    ) { content() }
                }
            }
        }
        if (onClose == null) {
            BoxWithConstraints(
                Modifier
                    .fillMaxSize()
                    .background(MaterialTheme.colorScheme.surface)
                    .imePadding()
                    .navigationBarsPadding()
                    .statusBarsPadding()
                    .semantics { paneTitle = title },
                contentAlignment = Alignment.Center,
            ) {
                val short = maxHeight < 520.dp
                Box(Modifier.padding(if (short) 12.dp else 24.dp).widthIn(max = 760.dp)) { card(short) }
            }
            return
        }
        BasicAlertDialog(
            onDismissRequest = onClose,
            modifier = Modifier.padding(24.dp).widthIn(max = 760.dp).semantics { paneTitle = title },
            properties = DialogProperties(usePlatformDefaultWidth = false),
        ) {
            card(false)
        }
        return
    }
    val phonePage: @Composable (close: (() -> Unit)?) -> Unit = { close ->
        val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior()
        Scaffold(
            modifier = Modifier.nestedScroll(scrollBehavior.nestedScrollConnection).semantics { paneTitle = title },
            // The content pads itself for the keyboard and the navigation bar.
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            topBar = {
                if (close != null) {
                    // Only the way out: the header below names the page.
                    TopAppBar(
                        title = {},
                        subtitle = {},
                        navigationIcon = {
                            IconButton(close, shapes = IconButtonDefaults.shapes()) { Icon(Icons.Close, contentDescription = "Close") }
                        },
                        colors = TopAppBarDefaults.topAppBarColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                            scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                        ),
                        scrollBehavior = scrollBehavior,
                        windowInsets = TopAppBarDefaults.windowInsets,
                    )
                }
            },
        ) { padding ->
            BoxWithConstraints(
                Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .then(if (close == null) Modifier.statusBarsPadding() else Modifier)
                    .imePadding(),
            ) {
                // The header at the top and the form at the bottom, within a thumb's reach and just above the
                // keyboard once it opens; the page scrolls when the two do not fit.
                Column(
                    Modifier
                        .verticalScroll(rememberScrollState())
                        .heightIn(min = maxHeight)
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = 24.dp, vertical = 16.dp),
                    verticalArrangement = Arrangement.SpaceBetween,
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Column(Modifier.widthIn(max = 440.dp).fillMaxWidth().padding(bottom = 32.dp)) { header() }
                    Column(Modifier.widthIn(max = 440.dp).fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(20.dp)) { content() }
                }
            }
        }
    }
    if (onClose == null) {
        phonePage(null)
        return
    }
    FullScreenDialog(onClose) { close ->
        // It draws under the system bars, which take their icons' colour from this window, not the app's.
        BarsFollowTheme()
        phonePage(close)
    }
}

/**
 * A full-screen dialog in Material's motion: it rises in on the default spatial spring, follows a back gesture as
 * Material's predictive back does for full-screen surfaces, shrinking, shifting with the gesture and rounding its
 * corners, and falls away on the fast spring once closed. [content] is given the way to close it with that motion.
 */
@Composable
fun FullScreenDialog(onClose: () -> Unit, content: @Composable (close: () -> Unit) -> Unit) {
    var closing by remember { mutableStateOf(false) }
    val leave = remember { Animatable(1f) }
    val leaveFade = remember { Animatable(1f) }
    val scope = rememberCoroutineScope()
    val motion = MaterialTheme.motionScheme
    val close: () -> Unit = {
        if (!closing) {
            closing = true
            scope.launch {
                launch { leaveFade.animateTo(0f, motion.fastEffectsSpec()) }
                leave.animateTo(0f, motion.fastSpatialSpec())
                onClose()
            }
        }
    }
    Dialog(onDismissRequest = close, properties = DialogProperties(usePlatformDefaultWidth = false, decorFitsSystemWindows = false)) {
        // The window's own animation gives way to the springs below.
        val view = LocalView.current
        SideEffect {
            generateSequence(view.parent) { it.parent }.filterIsInstance<DialogWindowProvider>().firstOrNull()?.window?.setWindowAnimations(0)
        }
        val enter = remember { Animatable(0f) }
        val enterFade = remember { Animatable(0f) }
        LaunchedEffect(Unit) {
            launch { enterFade.animateTo(1f, motion.defaultEffectsSpec()) }
            enter.animateTo(1f, motion.defaultSpatialSpec())
        }
        // How far a back gesture has gone, and from which edge.
        var back by remember { mutableFloatStateOf(0f) }
        var fromLeft by remember { mutableStateOf(true) }
        PredictiveBackHandler(enabled = !closing) { progress ->
            try {
                progress.collect { event ->
                    fromLeft = event.swipeEdge == BackEventCompat.EDGE_LEFT
                    back = event.progress
                }
                close()
            } catch (cancelled: CancellationException) {
                scope.launch { animate(back, 0f, animationSpec = motion.fastSpatialSpec()) { value, _ -> back = value } }
                throw cancelled
            }
        }
        val corner = with(LocalDensity.current) { BackCorner.toPx() }
        Box(
            Modifier.fillMaxSize().graphicsLayer {
                alpha = (enterFade.value * leaveFade.value).coerceIn(0f, 1f)
                // In from, and out to, a little below where it rests; spatial spring keeps its natural settle.
                val lift = enter.value * leave.value
                translationY = (1f - lift) * RiseFraction * size.height
                val scale = 1f - BackScale * back
                scaleX = scale
                scaleY = scale
                // It follows the finger, to at most a twentieth of the width less 8dp.
                translationX = back * (size.width / 20f - 8.dp.toPx()).coerceAtLeast(0f) * if (fromLeft) 1f else -1f
                shape = RoundedCornerShape(corner * back)
                clip = back > 0f
            },
        ) { content(close) }
    }
}

/** How far a full-screen dialog rises in from, as a share of its height. */
private const val RiseFraction = 0.06f

/** How much a full-screen dialog shrinks, and how round its corners grow, as a back gesture completes. */
private const val BackScale = 0.1f
private val BackCorner = 28.dp
