package io.github.rasagyavatsal.homeoremedica.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.animation.core.animate
import androidx.compose.runtime.Stable
import androidx.activity.compose.PredictiveBackHandler
import androidx.compose.animation.core.Animatable
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Surface
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.derivedStateOf
import androidx.compose.ui.focus.focusProperties
import androidx.compose.foundation.focusGroup
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import kotlin.coroutines.cancellation.CancellationException
import kotlin.math.abs
import kotlinx.coroutines.launch
import androidx.compose.material3.DropdownMenuGroup
import androidx.compose.material3.DropdownMenuPopup
import androidx.compose.foundation.text.input.clearText
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.material3.rememberSearchBarState
import androidx.compose.material3.SearchBar
import androidx.compose.material3.SmallExtendedFloatingActionButton
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FloatingActionButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.LoadingIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.SearchBarDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.WideNavigationRail
import androidx.compose.material3.WideNavigationRailDefaults
import androidx.compose.material3.WideNavigationRailState
import androidx.compose.material3.WideNavigationRailValue
import androidx.compose.material3.rememberWideNavigationRailState
import androidx.compose.ui.graphics.Color
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import io.github.rasagyavatsal.homeoremedica.chat.ChatSummary
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.time.format.FormatStyle
import java.util.Locale

// The saved chats, in Material 3 Expressive's expanded navigation rail, which takes the navigation drawer's place.

/** Wide screens' list offers a search once it has this many chats; phones' offers it from the first. */
private const val SEARCH_FROM = 6

/**
 * Saved chats in an expanded navigation rail: its header holds the name, a new chat as an extended floating action
 * button and a search, then come the chats by age as rail items, and [footer] at its foot. On phones it is the
 * modal rail, which [state] opens over the chat; on wide screens it stays expanded beside it.
 */
@Composable
fun ChatRail(
    /** Saved chats, newest first; null while they load. */
    chats: List<ChatSummary>?,
    activeId: String,
    onNew: () -> Unit,
    onOpen: (String) -> Unit,
    onDelete: (String) -> Unit,
    state: WideNavigationRailState,
    footer: (@Composable () -> Unit)? = null,
    /** Whether phones' full-screen panel is open, and how it asks to close. */
    open: Boolean = false,
    onClose: () -> Unit = {},
    /** How far a swipe across the chat has pulled phones' panel open. */
    pull: PanelPull = remember { PanelPull() },
) {
    val compact = LocalCompact.current
    val search = rememberTextFieldState()
    val query = search.text.toString()
    // Everything lines up on the 20dp that a rail item keeps before its indicator. Phones' panel keeps it on both
    // sides; the wide rail is always that much wider than its content, on the end side, so takes it at the start.
    val margins = if (compact) PaddingValues(horizontal = RailMargin) else PaddingValues(start = RailMargin)
    val width = if (compact) Modifier.fillMaxWidth() else Modifier.width(RailWidth)
    val header = @Composable {
        Column(width, verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                Modifier.fillMaxWidth().heightIn(min = 64.dp).padding(start = 24.dp, end = if (compact) 4.dp else 0.dp, top = 8.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Brand(Modifier.weight(1f).padding(end = 8.dp))
                // Phones choose the theme in the account sheet, and close the panel here, as it covers the chat.
                if (compact) {
                    IconButton(onClose, shapes = IconButtonDefaults.shapes()) { Icon(Icons.Close, contentDescription = "Close chats") }
                } else {
                    ThemeToggle()
                }
            }
            NewChatButton(onNew, Modifier.padding(margins))
            if (compact && !chats.isNullOrEmpty() || chats != null && chats.size >= SEARCH_FROM) {
                SearchField(search, Modifier.padding(margins))
            }
        }
    }
    // The foot keeps clear of the navigation bar itself, in the rail and the panel alike.
    val bottom = WindowInsets.navigationBars.asPaddingValues().calculateBottomPadding()
    // The header goes in with the chats rather than in the rail's header slot, whose gap below it the rail
    // leaves out of its items' height, which would push the foot off the screen.
    val content = @Composable {
        Column(width.fillMaxHeight()) {
            header()
            RailChats(chats, query.trim(), activeId, onOpen, onDelete, footer, bottom, margins, Modifier.weight(1f))
        }
    }
    if (compact) {
        ChatPanel(open, onClose, pull) {
            Box(Modifier.windowInsetsPadding(WindowInsets.safeDrawing.only(WindowInsetsSides.Top + WindowInsetsSides.Horizontal))) { content() }
        }
    } else {
        WideNavigationRail(
            state = state,
            colors = WideNavigationRailDefaults.colors(containerColor = MaterialTheme.colorScheme.surfaceContainerLow),
            windowInsets = RailInsets,
            contentPadding = PaddingValues(0.dp),
            modifier = Modifier.fillMaxHeight().semantics { contentDescription = "Chats" },
            content = content,
        )
    }
}

/**
 * Phones' chats: a panel over the whole screen, as Material's modal rail stops at 360dp. It slides in from the
 * start edge on the spatial spring as a scrim deepens over the chat, and goes back with the close button, a
 * drag towards the start edge that follows the finger, or Back, whose predictive gesture draws it aside first.
 */
@Composable
private fun ChatPanel(open: Boolean, onClose: () -> Unit, pull: PanelPull, content: @Composable () -> Unit) {
    val motion = MaterialTheme.motionScheme
    val scope = rememberCoroutineScope()
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    // How far in the panel is: 0 off the screen, 1 covering it, less how far a finger has dragged it back.
    val shown = remember { Animatable(if (open) 1f else 0f) }
    var dragged by remember { mutableFloatStateOf(0f) }
    var width by remember { mutableIntStateOf(0) }
    // A swipe across the chat pulls it in with the finger before it opens.
    val fraction = { maxOf((shown.value - dragged).coerceIn(0f, 1f), pull.fraction) }
    LaunchedEffect(open) {
        // Opened by a swipe, it carries on from where the finger let go.
        if (open && pull.fraction > shown.value) shown.snapTo(pull.fraction)
        pull.fraction = 0f
        shown.animateTo(if (open) 1f else 0f, if (open) motion.defaultSpatialSpec() else motion.fastSpatialSpec())
    }
    PredictiveBackHandler(enabled = open) { progress ->
        try {
            progress.collect { event -> shown.snapTo(1f - PeekFraction * event.progress) }
            onClose()
        } catch (cancelled: CancellationException) {
            scope.launch { shown.animateTo(1f, motion.fastSpatialSpec()) }
            throw cancelled
        }
    }
    // The panel stays composed while it is away, as Material's drawers do, so opening it starts its slide at
    // once rather than after composing every chat; the spring is read only where the panel is drawn.
    val away by remember { derivedStateOf { shown.value == 0f } }
    val scrim = MaterialTheme.colorScheme.scrim
    Box(Modifier.fillMaxSize()) {
        Box(Modifier.fillMaxSize().drawBehind { drawRect(scrim, alpha = ScrimAlpha * fraction()) })
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainer,
            modifier = Modifier
                .fillMaxSize()
                .onSizeChanged { width = it.width }
                // The spring's overshoot would open a gap at the start edge, so the panel stops at the edge. Moved
                // off the screen, it takes no touches either.
                .graphicsLayer {
                    val hidden = (1f - fraction()) * size.width
                    translationX = if (rtl) hidden else -hidden
                    alpha = if (fraction() == 0f) 0f else 1f
                }
                .draggable(
                    // The finger moves the panel as it goes; letting go hands its place back to the spring.
                    rememberDraggableState { delta ->
                        if (width > 0) dragged = (dragged - (if (rtl) -delta else delta) / width).coerceIn(0f, shown.value)
                    },
                    Orientation.Horizontal,
                    enabled = open,
                    onDragStopped = { velocity ->
                        val at = fraction()
                        shown.snapTo(at)
                        dragged = 0f
                        val towardsEdge = if (rtl) velocity > 0 else velocity < 0
                        if (at < 0.5f || towardsEdge && abs(velocity) > FlingVelocity) onClose()
                        else shown.animateTo(1f, motion.fastSpatialSpec())
                    },
                )
                // Closed, it is out of reach of accessibility services and of keyboard focus.
                .then(if (open) Modifier.semantics { contentDescription = "Chats" } else Modifier.clearAndSetSemantics {})
                .focusProperties { onEnter = { if (!open || away) cancelFocusChange() } }
                .focusGroup(),
            content = content,
        )
    }
}

/** How far Back's predictive gesture draws the panel aside before it lets go. */
private const val PeekFraction = 0.1f

/** The scrim over the chat when the panel is fully in, as for Material's modal sheets. */
private const val ScrimAlpha = 0.32f

/** Pixels a second of a drag towards the start edge that closes the panel wherever it is let go. */
private const val FlingVelocity = 1000f

/** The side margin of the rail and panel, which Material's rail items keep before their indicators. */
private val RailMargin = 20.dp

/** The rail's width when expanded, inside Material's range of 220 to 360dp. */
private val RailWidth = 300.dp

/** The wide rail's insets, all but the bottom, which [RailChats] keeps clear of the navigation bar itself. */
private val RailInsets: WindowInsets
    @Composable get() = WideNavigationRailDefaults.windowInsets.only(WindowInsetsSides.Top + WindowInsetsSides.Start)

/** A rail that starts expanded, for wide screens. */
@Composable
fun rememberExpandedRail(): WideNavigationRailState = rememberWideNavigationRailState(WideNavigationRailValue.Expanded)

/** The chats by age under their labels, or a line saying there are none, then [footer]. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun RailChats(
    chats: List<ChatSummary>?,
    search: String,
    activeId: String,
    onOpen: (String) -> Unit,
    onDelete: (String) -> Unit,
    footer: (@Composable () -> Unit)?,
    /** Room at the foot for the navigation bar. */
    bottom: Dp,
    /** The panel's or rail's side margins, which the chats and the foot line up on. */
    margins: PaddingValues,
    modifier: Modifier,
) {
    val filtered = chats.orEmpty().filter { it.title.contains(search, ignoreCase = true) }
    val empty = when {
        chats == null -> "Loading chats…"
        chats.isEmpty() -> "Your chats will appear here."
        filtered.isEmpty() -> "No chats match “$search”."
        else -> null
    }
    // The line saying there are none and the list fade through each other on the effects springs.
    val motion = MaterialTheme.motionScheme
    var shownEmpty by remember { mutableStateOf("") }
    if (empty != null) shownEmpty = empty
    Column(modifier.fillMaxWidth()) {
        AnimatedContent(
            empty != null,
            Modifier.weight(1f),
            transitionSpec = { fadeIn(motion.defaultEffectsSpec()) togetherWith fadeOut(motion.fastEffectsSpec()) },
            label = "chats",
        ) { none ->
            if (none) {
                Row(
                    Modifier
                        .fillMaxSize()
                        .padding(horizontal = 24.dp, vertical = 16.dp)
                        .semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.Top,
                ) {
                    if (chats == null) LoadingIndicator(Modifier.size(24.dp))
                    Text(
                        shownEmpty,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
                return@AnimatedContent
            }
            // Each item keeps the margin before its indicator itself; the menu buttons' icons end on the margin.
            // Chats added, removed or moved to another day fade and slide into place on Material's springs.
            val fadeIn = motion.defaultEffectsSpec<Float>()
            val place = motion.defaultSpatialSpec<IntOffset>()
            val fadeOut = motion.fastEffectsSpec<Float>()
            LazyColumn(
                Modifier.fillMaxSize(),
                contentPadding = PaddingValues(bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
                for (group in groupByAge(filtered)) {
                    item(key = group.label) {
                        Text(
                            group.label,
                            style = MaterialTheme.typography.labelLargeEmphasized,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier
                                .animateItem(fadeIn, place, fadeOut)
                                .padding(start = 24.dp, end = 16.dp, top = 16.dp, bottom = 8.dp)
                                .semantics { heading() },
                        )
                    }
                    items(group.chats, key = { it.id }) { chat ->
                        ChatItem(
                            chat,
                            chat.id == activeId,
                            onOpen = { onOpen(chat.id) },
                            onDelete = { onDelete(chat.id) },
                            Modifier.animateItem(fadeIn, place, fadeOut).padding(margins),
                        )
                    }
                }
            }
        }
        if (footer != null) Box(Modifier.fillMaxWidth().padding(bottom = bottom).padding(margins).padding(vertical = 12.dp)) { footer() }
    }
}

/** How far a swipe across the chat has pulled phones' chats panel open, from 0 to 1, before it opens. */
@Stable
class PanelPull {
    var fraction by mutableFloatStateOf(0f)
}

/**
 * Lets a horizontal swipe across this pull phones' chats panel open with the finger: let go past halfway, or with
 * a fling towards the end, and it opens through [onOpen]; otherwise it slides back on the fast spatial spring.
 */
@Composable
fun Modifier.pullsPanelOpen(pull: PanelPull, enabled: Boolean, onOpen: () -> Unit): Modifier {
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val motion = MaterialTheme.motionScheme
    var width by remember { mutableIntStateOf(0) }
    return onSizeChanged { width = it.width }.draggable(
        rememberDraggableState { delta ->
            if (width > 0) pull.fraction = (pull.fraction + (if (rtl) -delta else delta) / width).coerceIn(0f, 1f)
        },
        Orientation.Horizontal,
        enabled = enabled,
        onDragStopped = { velocity ->
            val towardsEnd = if (rtl) velocity < 0 else velocity > 0
            if (pull.fraction > 0.5f || pull.fraction > 0f && towardsEnd && abs(velocity) > FlingVelocity) {
                onOpen()
            } else {
                animate(pull.fraction, 0f, animationSpec = motion.fastSpatialSpec()) { value, _ -> pull.fraction = value }
            }
        },
    )
}

/**
 * Starts a new chat: the rail's small extended floating action button, flat within it. It fills the content slot
 * itself: the text-and-icon overload clears its label's semantics, which leaves the button without a name.
 */
@Composable
private fun NewChatButton(onClick: () -> Unit, modifier: Modifier = Modifier) {
    SmallExtendedFloatingActionButton(
        onClick = onClick,
        modifier = modifier,
        containerColor = MaterialTheme.colorScheme.primaryContainer,
        elevation = FloatingActionButtonDefaults.bottomAppBarFabElevation(),
    ) {
        Icon(Icons.NewChat, contentDescription = null)
        Spacer(Modifier.width(12.dp))
        Text("New chat")
    }
}

/** Filters the chats by title: Material's search bar, which stays collapsed to its input field. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SearchField(search: TextFieldState, modifier: Modifier) {
    val bar = rememberSearchBarState()
    val colors = SearchBarDefaults.colors(containerColor = MaterialTheme.colorScheme.surfaceContainerHigh)
    SearchBar(
        state = bar,
        modifier = modifier.fillMaxWidth(),
        colors = colors,
        inputField = {
            SearchBarDefaults.InputField(
                textFieldState = search,
                searchBarState = bar,
                onSearch = {},
                placeholder = { Text("Search chats") },
                leadingIcon = { Icon(Icons.Search, contentDescription = null) },
                trailingIcon = {
                    val motion = MaterialTheme.motionScheme
                    Box(Modifier.size(48.dp), contentAlignment = Alignment.Center) {
                        AnimatedVisibility(
                            search.text.isNotEmpty(),
                            enter = scaleIn(motion.fastSpatialSpec(), initialScale = 0.6f) + fadeIn(motion.fastEffectsSpec()),
                            exit = scaleOut(motion.fastSpatialSpec(), targetScale = 0.6f) + fadeOut(motion.fastEffectsSpec()),
                        ) {
                            IconButton({ search.clearText() }, shapes = IconButtonDefaults.shapes()) {
                                Icon(Icons.Close, contentDescription = "Clear search")
                            }
                        }
                    }
                },
                colors = colors.inputFieldColors,
                modifier = Modifier.semantics { contentDescription = "Search chats" },
            )
        },
    )
}

/**
 * A chat as a full-width pill list item, enclosing its icon, title and menu button together so the selected pill
 * spans cleanly across the row; tapping opens it, and its menu offers to delete it.
 */
@Composable
private fun ChatItem(chat: ChatSummary, active: Boolean, onOpen: () -> Unit, onDelete: () -> Unit, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    var menu by rememberSaveable { mutableStateOf(false) }
    val contentColor = if (active) colors.onSecondaryContainer else colors.onSurfaceVariant
    ListItem(
        onClick = onOpen,
        shapes = ListItemDefaults.shapes(shape = CircleShape),
        colors = ListItemDefaults.colors(
            containerColor = if (active) colors.secondaryContainer else Color.Transparent,
            contentColor = contentColor,
            leadingContentColor = contentColor,
            trailingContentColor = contentColor,
        ),
        contentPadding = PaddingValues(start = 16.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
        leadingContent = { Icon(if (active) Icons.ChatChosen else Icons.Chat, contentDescription = null) },
        trailingContent = {
            Box {
                IconButton({ menu = true }, shapes = IconButtonDefaults.shapes()) {
                    Icon(Icons.MoreVert, contentDescription = "Actions for “${chat.title}”")
                }
                DropdownMenuPopup(menu, { menu = false }) {
                    DropdownMenuGroup(
                        MenuDefaults.groupShape(0, 1),
                        containerColor = colors.surfaceContainerHigh,
                    ) {
                        DropdownMenuItem(
                            onClick = {
                                menu = false
                                onDelete()
                            },
                            text = { Text("Delete chat") },
                            shape = MenuDefaults.standaloneItemShape,
                            leadingIcon = { Icon(Icons.Trash, contentDescription = null) },
                            colors = MenuDefaults.itemColors(textColor = colors.error, leadingIconColor = colors.error),
                        )
                    }
                }
            }
        },
        modifier = modifier.fillMaxWidth().semantics { onClick(label = "Open chat", action = null) },
    ) {
        Text(
            chat.title,
            style = if (active) MaterialTheme.typography.labelLargeEmphasized else MaterialTheme.typography.labelLarge,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

/** When a chat was last used, as short as its age allows: the time today, the weekday this week, else the date. */
fun chatTime(
    updatedAt: Long,
    today: LocalDate = LocalDate.now(),
    zone: ZoneId = ZoneId.systemDefault(),
    locale: Locale = Locale.getDefault(),
): String {
    val at = Instant.ofEpochMilli(updatedAt).atZone(zone)
    val pattern = when {
        at.toLocalDate() == today -> DateTimeFormatter.ofLocalizedTime(FormatStyle.SHORT)
        at.toLocalDate() > today.minusDays(7) -> DateTimeFormatter.ofPattern("EEE")
        at.year == today.year -> DateTimeFormatter.ofPattern("d MMM")
        else -> DateTimeFormatter.ofPattern("d MMM yyyy")
    }
    return pattern.withLocale(locale).format(at)
}

/** A run of chats of about the same age, under its label. */
data class ChatGroup(val label: String, val chats: List<ChatSummary>)

/** Split chats, newest first, into Today, Yesterday, Previous 7 days and Older. */
fun groupByAge(chats: List<ChatSummary>, today: LocalDate = LocalDate.now(), zone: ZoneId = ZoneId.systemDefault()): List<ChatGroup> {
    fun start(daysAgo: Long) = today.minusDays(daysAgo).atStartOfDay(zone).toInstant().toEpochMilli()
    val bounds = listOf("Today" to start(0), "Yesterday" to start(1), "Previous 7 days" to start(7))
    val groups = mutableListOf<ChatGroup>()
    for (chat in chats) {
        val label = bounds.firstOrNull { (_, from) -> chat.updatedAt >= from }?.first ?: "Older"
        val last = groups.lastOrNull()
        if (last?.label == label) groups[groups.lastIndex] = last.copy(chats = last.chats + chat)
        else groups += ChatGroup(label, listOf(chat))
    }
    return groups
}
