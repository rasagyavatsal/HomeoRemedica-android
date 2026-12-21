package io.github.rasagyavatsal.homeoremedica.ui

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.semantics.Role as SemanticsRole
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonGroupDefaults
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.DropdownMenuGroup
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.DropdownMenuPopup
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorPosition
import androidx.compose.material3.MenuDefaults
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.ToggleButton
import androidx.compose.material3.ToggleButtonDefaults
import androidx.compose.material3.ToggleButtonSize
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.TopAppBarScrollBehavior
import androidx.compose.material3.rememberTopAppBarState
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.rasagyavatsal.homeoremedica.api.AnswerRatings
import io.github.rasagyavatsal.homeoremedica.api.ChatMode
import io.github.rasagyavatsal.homeoremedica.api.FeedbackReason
import io.github.rasagyavatsal.homeoremedica.api.Rating
import io.github.rasagyavatsal.homeoremedica.api.Role
import io.github.rasagyavatsal.homeoremedica.chat.COUNTER_FROM
import io.github.rasagyavatsal.homeoremedica.chat.ChatState
import io.github.rasagyavatsal.homeoremedica.chat.ChatViewModel
import io.github.rasagyavatsal.homeoremedica.chat.MAX_QUESTION_CHARS
import io.github.rasagyavatsal.homeoremedica.chat.Message
import io.github.rasagyavatsal.homeoremedica.chat.MessageStatus
import java.text.NumberFormat

// The chat: a navigation drawer of saved chats beside or over a conversation and its composer.

private val ColumnWidth = 760.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(viewModel: ChatViewModel, footer: (@Composable () -> Unit)? = null) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    ChatScreen(
        state = state,
        onDraftChange = viewModel::updateDraft,
        onModeChange = viewModel::setMode,
        onSubmit = viewModel::submit,
        onStop = viewModel::stop,
        onRetry = viewModel::retry,
        onNewChat = viewModel::newChat,
        onOpenChat = viewModel::openChat,
        onDeleteChat = viewModel::deleteChat,
        onUndoDelete = viewModel::undoDelete,
        onDismissNotice = viewModel::dismissNotice,
        onRate = viewModel::rate,
        onNote = viewModel::note,
        footer = footer,
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(
    state: ChatState,
    onDraftChange: (String) -> Unit,
    onSubmit: (String) -> Unit,
    onStop: () -> Unit,
    onRetry: () -> Unit,
    onNewChat: () -> Unit,
    onOpenChat: (String) -> Unit,
    onDeleteChat: (String) -> Unit,
    onDismissNotice: () -> Unit,
    onModeChange: (ChatMode) -> Unit = {},
    onUndoDelete: () -> Unit = {},
    /** Rates an answer, or one of its legacy sources by number. */
    onRate: (messageId: Long, source: Int?, rating: Rating?) -> Unit = { _, _, _ -> },
    onNote: (messageId: Long, reasons: List<FeedbackReason>?, comment: String?, onSaved: (Boolean) -> Unit) -> Unit = { _, _, _, _ -> },
    footer: (@Composable () -> Unit)? = null,
) {
    val keyboard = LocalSoftwareKeyboardController.current
    val haptics = LocalHapticFeedback.current
    val submit = { text: String ->
        keyboard?.hide()
        if (text.isNotBlank() && !state.busy) haptics.performHapticFeedback(HapticFeedbackType.ContextClick)
        onSubmit(text)
    }
    val compact = LocalCompact.current
    // Phones open the chats in a panel over the whole screen; wide screens keep the rail expanded beside the chat.
    val rail = rememberExpandedRail()
    var panel by rememberSaveable { mutableStateOf(false) }
    val closeRail = { panel = false }
    val pull = remember { PanelPull() }
    var composerHeight by remember { mutableIntStateOf(0) }
    val composerSpace = with(LocalDensity.current) { composerHeight.toDp() }
    val snackbars = remember { SnackbarHostState() }

    // A notice shows as a snackbar, with Undo after a chat is deleted; a new one replaces it.
    LaunchedEffect(state.notice, state.deletions, state.restorable) {
        val notice = state.notice ?: return@LaunchedEffect
        val result = snackbars.showSnackbar(
            notice,
            actionLabel = if (state.restorable) "Undo" else null,
            withDismissAction = !compact,
            duration = SnackbarDuration.Long,
        )
        if (result == SnackbarResult.ActionPerformed) onUndoDelete() else onDismissNotice()
    }

    BoxWithConstraints(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.surface)) {
        val wide = maxWidth >= 640.dp
        val short = maxHeight < 520.dp
        val chatRail = @Composable {
            ChatRail(
                chats = state.chats,
                activeId = state.id,
                onNew = {
                    closeRail()
                    onNewChat()
                },
                onOpen = { id ->
                    closeRail()
                    onOpenChat(id)
                },
                onDelete = onDeleteChat,
                state = rail,
                footer = footer,
                open = panel && compact,
                onClose = closeRail,
                pull = pull,
            )
        }
        val topBarState = rememberTopAppBarState()
        LaunchedEffect(state.id) { topBarState.contentOffset = 0f }
        val scrollBehavior = TopAppBarDefaults.pinnedScrollBehavior(topBarState)
        val chat = @Composable { modifier: Modifier ->
            Column(modifier.nestedScroll(scrollBehavior.nestedScrollConnection).imePadding()) {
                ChatTopBar(
                    state.title.ifEmpty { "New chat" },
                    onMenu = if (compact) ({ panel = true }) else null,
                    // A chat with nothing in it is already new.
                    onNewChat = if (compact && state.messages.isNotEmpty()) onNewChat else null,
                    scrollBehavior = scrollBehavior,
                )
                // Each chat's messages play their entrance when it opens.
                CompositionLocalProvider(LocalEntrances provides remember(state.id) { Entrances() }) {
                    Box(Modifier.weight(1f).fillMaxWidth()) {
                        if (state.messages.isEmpty()) {
                            // Each new chat picks its greeting afresh.
                            key(state.id) { Welcome(composerSpace) }
                        } else {
                            key(state.id) { Conversation(state, wide, composerSpace, onRetry, onRate, onNote) }
                        }
                        ComposerArea(
                            state = state,
                            wide = wide,
                            short = short,
                            onDraftChange = onDraftChange,
                            onModeChange = onModeChange,
                            onSubmit = { submit(state.draft) },
                            onStop = onStop,
                            onHeightChange = { composerHeight = it },
                            modifier = Modifier.align(Alignment.BottomCenter),
                        )
                    }
                }
            }
        }

        if (compact) {
            // A swipe across the chat pulls the panel in, as it did the drawer.
            // Under the open panel, the chat is out of reach of accessibility services too.
            chat(Modifier.fillMaxSize().pullsPanelOpen(pull, enabled = !panel) { panel = true }.then(if (panel) Modifier.clearAndSetSemantics {} else Modifier))
            chatRail()
        } else {
            Row(Modifier.fillMaxSize()) {
                chatRail()
                chat(Modifier.weight(1f).fillMaxHeight())
            }
        }
        // Over the drawer too, so a chat deleted from it can be put back; above the composer, which it would
        // otherwise cover. The composer's height includes the navigation bar, and the keyboard lifts both.
        SnackbarHost(
            snackbars,
            Modifier
                .align(Alignment.BottomCenter)
                .imePadding()
                .padding(bottom = composerSpace)
                .widthIn(max = 640.dp),
        )
    }
}

/**
 * The bar above the chat: on phones, a center-aligned top app bar with the rail's button, the open chat's
 * title and a new chat; on wide screens, a small top app bar with the title alone.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun ChatTopBar(title: String, onMenu: (() -> Unit)?, onNewChat: (() -> Unit)?, scrollBehavior: TopAppBarScrollBehavior) {
    val motion = MaterialTheme.motionScheme
    // A new title, such as a new chat's question, fades through the old one on the effects springs.
    val heading = @Composable {
        AnimatedContent(
            title,
            transitionSpec = { fadeIn(motion.defaultEffectsSpec()) togetherWith fadeOut(motion.fastEffectsSpec()) },
            label = "title",
        ) { shown ->
            Text(shown, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.semantics { heading() })
        }
    }
    val colors = TopAppBarDefaults.topAppBarColors(
        containerColor = MaterialTheme.colorScheme.surface,
        scrolledContainerColor = MaterialTheme.colorScheme.surfaceContainer,
    )
    if (onMenu == null) {
        // The rail beside it takes the start edge, and a display cutout there with it.
        TopAppBar(
            title = heading,
            subtitle = { ModelPicker() },
            colors = colors,
            scrollBehavior = scrollBehavior,
            windowInsets = TopAppBarDefaults.windowInsets.only(WindowInsetsSides.Top),
        )
        return
    }
    TopAppBar(
        title = heading,
        subtitle = { ModelPicker() },
        titleHorizontalAlignment = Alignment.CenterHorizontally,
        navigationIcon = { IconButton(onMenu, shapes = IconButtonDefaults.shapes()) { Icon(Icons.Menu, contentDescription = "Open chats") } },
        actions = {
            // The screen's main action stands out in a tonal container, and grows in and out on the fast springs
            // as a chat starts and a new one opens; leaving, it keeps its last action but no longer takes a tap.
            var newChat by remember { mutableStateOf(onNewChat) }
            if (onNewChat != null) newChat = onNewChat
            AnimatedVisibility(
                onNewChat != null,
                enter = scaleIn(motion.fastSpatialSpec(), initialScale = 0.6f) + fadeIn(motion.fastEffectsSpec()),
                exit = scaleOut(motion.fastSpatialSpec(), targetScale = 0.6f) + fadeOut(motion.fastEffectsSpec()),
            ) {
                FilledTonalIconButton(
                    { newChat?.invoke() },
                    shapes = IconButtonDefaults.shapes(),
                    enabled = onNewChat != null,
                    modifier = Modifier.padding(end = 4.dp),
                ) {
                    Icon(Icons.NewChat, contentDescription = "New chat")
                }
            }
        },
        colors = colors,
        scrollBehavior = scrollBehavior,
    )
}

@Composable
private fun Conversation(
    state: ChatState,
    wide: Boolean,
    bottomPadding: Dp,
    onRetry: () -> Unit,
    onRate: (messageId: Long, source: Int?, rating: Rating?) -> Unit,
    onNote: (messageId: Long, reasons: List<FeedbackReason>?, comment: String?, onSaved: (Boolean) -> Unit) -> Unit,
) {
    val listState = rememberLazyListState()
    val latestQuestion = state.messages.indexOfLast { it.role == Role.User }

    // Bring each new exchange to the top of the view so long answers read from their start.
    LaunchedEffect(state.messages.size) {
        if (latestQuestion >= 0) listState.animateScrollToItem(latestQuestion)
    }

    val itemModifier = Modifier
        .widthIn(max = ColumnWidth)
        .fillMaxWidth()
        .padding(horizontal = if (wide) 24.dp else 16.dp)
        .padding(bottom = if (wide) 32.dp else 24.dp)
    CompositionLocalProvider(LocalGutter provides if (wide) 24.dp else 16.dp) {
        LazyColumn(
            Modifier.fillMaxSize().semantics { contentDescription = "Conversation" },
            state = listState,
            contentPadding = PaddingValues(top = if (wide) 32.dp else 16.dp, bottom = bottomPadding + 16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            itemsIndexed(state.messages, key = { _, message -> message.id }) { index, message ->
                if (message.role == Role.User) {
                    UserMessage(message.content, itemModifier.rise(message.id))
                } else {
                    val question = state.messages.getOrNull(index - 1)?.takeIf { it.role == Role.User }?.content.orEmpty()
                    Reply(
                        question,
                        message,
                        onRetry = onRetry.takeIf { index == state.messages.lastIndex },
                        modifier = itemModifier.rise(message.id),
                        ratings = state.ratings[message.id],
                        onRate = if (state.canRate) ({ rating -> onRate(message.id, null, rating) }) else null,
                        onNote = { reasons, comment, onSaved -> onNote(message.id, reasons, comment, onSaved) },
                        newest = index == state.messages.lastIndex,
                    )
                }
            }
        }
    }
}

/** Lines a question shows before it folds. */
private const val FOLDED_LINES = 8

/** A question, in a primary container bubble at the end of the column, with a tail towards its corner. */
@Composable
private fun UserMessage(content: String, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp, bottomEnd = 8.dp, bottomStart = 28.dp)
    // Long when the fold hides some of the question, measured while folded; a tap opens or closes it.
    var long by remember(content) { mutableStateOf(false) }
    var open by rememberSaveable(content) { mutableStateOf(false) }
    // An open question folds again, even when it opened before a rotation measured it.
    val foldable = long || open
    BoxWithConstraints(modifier, contentAlignment = Alignment.CenterEnd) {
        val bubble = Modifier.widthIn(max = maxWidth * 0.85f)
        val motion = MaterialTheme.motionScheme
        // The chevron turns, and the bubble grows and shrinks, on the spatial spring as the question opens and folds.
        val turn by animateFloatAsState(if (open) 180f else 0f, motion.defaultSpatialSpec(), label = "chevron")
        val text = @Composable {
            Column(
                Modifier
                    .animateContentSize(motion.defaultSpatialSpec())
                    .padding(start = 20.dp, end = 20.dp, top = 14.dp, bottom = if (foldable) 6.dp else 14.dp),
            ) {
                SelectionContainer {
                    Text(
                        content,
                        style = MaterialTheme.typography.bodyLarge,
                        maxLines = if (open) Int.MAX_VALUE else FOLDED_LINES,
                        overflow = TextOverflow.Clip,
                        onTextLayout = { if (!open) long = it.hasVisualOverflow },
                        modifier = Modifier
                            .then(if (long && !open) Modifier.fadeOut() else Modifier)
                            .semantics { contentDescription = "You: $content" },
                    )
                }
                if (foldable) {
                    Icon(
                        Icons.ExpandMore,
                        contentDescription = null,
                        Modifier.align(Alignment.End).offset(x = 6.dp).size(20.dp).rotate(turn),
                    )
                }
            }
        }
        // A long question opens and folds as a clickable surface.
        if (foldable) {
            Surface(
                onClick = { open = !open },
                shape = shape,
                color = colors.primaryContainer,
                contentColor = colors.onPrimaryContainer,
                modifier = bubble.semantics { onClick(label = if (open) "Collapse question" else "Expand question", action = null) },
                content = text,
            )
        } else {
            Surface(shape = shape, color = colors.primaryContainer, contentColor = colors.onPrimaryContainer, modifier = bubble, content = text)
        }
    }
}

/** Fades the bottom of a folded question out. */
private fun Modifier.fadeOut(): Modifier = graphicsLayer { compositingStrategy = CompositingStrategy.Offscreen }
    .drawWithContent {
        drawContent()
        drawRect(Brush.verticalGradient(0.55f to Color.Black, 1f to Color.Transparent), blendMode = BlendMode.DstIn)
    }

private enum class ReplyPhase { Error, Waiting, Content }

@Composable
private fun Reply(
    question: String,
    message: Message,
    onRetry: (() -> Unit)?,
    modifier: Modifier,
    ratings: AnswerRatings?,
    /** Rates the answer; it cannot be rated without this. */
    onRate: ((Rating?) -> Unit)?,
    onNote: (reasons: List<FeedbackReason>?, comment: String?, onSaved: (Boolean) -> Unit) -> Unit,
    newest: Boolean,
) {
    val streaming = message.status == MessageStatus.Streaming
    val phase = when {
        message.status == MessageStatus.Error -> ReplyPhase.Error
        streaming && message.content.isEmpty() -> ReplyPhase.Waiting
        else -> ReplyPhase.Content
    }
    val motion = MaterialTheme.motionScheme
    AnimatedContent(
        phase,
        modifier = modifier,
        transitionSpec = {
            (fadeIn(motion.defaultEffectsSpec()) togetherWith fadeOut(motion.fastEffectsSpec()))
                .using(SizeTransform(clip = false) { _, _ -> motion.defaultSpatialSpec() })
        },
        label = "reply",
    ) { shown ->
        when (shown) {
            ReplyPhase.Error -> ReplyError(message.error.orEmpty(), onRetry, Modifier.fillMaxWidth())
            ReplyPhase.Waiting -> Progress(message.progress ?: "Thinking…", Modifier.fillMaxWidth())
            ReplyPhase.Content -> Column(Modifier.fillMaxWidth()) {
                val note = @Composable {
                    if (message.status == MessageStatus.Stopped || message.content.isEmpty()) {
                        Text(
                            if (message.content.isNotEmpty()) "Stopped before the answer finished." else "Stopped.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 8.dp),
                        )
                    }
                }
                if (message.content.isNotEmpty()) {
                    // Only a finished answer can be rated.
                    val actions: (@Composable (@Composable RowScope.() -> Unit) -> Unit)? =
                        if (onRate != null && message.status == null) {
                            { buttons -> AnswerFeedback(ratings, onRate, onNote, newest, trailing = buttons) }
                        } else {
                            null
                        }
                    Answer(question, message.content, streaming, note = note, actions = actions)
                } else {
                    note()
                }
            }
        }
    }
}

/** What the answer is waiting on, beside Material's contained loading indicator, whose shape morphs cleanly. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun Progress(label: String, modifier: Modifier) {
    Row(
        modifier.semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Polite },
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ContainedLoadingIndicator(Modifier.size(40.dp))
        // Each step's words fade through to the next, on the effects spring.
        val motion = MaterialTheme.motionScheme
        AnimatedContent(
            label,
            transitionSpec = {
                (fadeIn(motion.defaultEffectsSpec()) togetherWith fadeOut(motion.fastEffectsSpec()))
                    .using(SizeTransform(clip = false))
            },
            label = "progress",
        ) { shown ->
            Text(shown, style = MaterialTheme.typography.bodyLargeEmphasized, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun ComposerArea(
    state: ChatState,
    wide: Boolean,
    short: Boolean,
    onDraftChange: (String) -> Unit,
    onModeChange: (ChatMode) -> Unit,
    onSubmit: () -> Unit,
    onStop: () -> Unit,
    onHeightChange: (Int) -> Unit,
    modifier: Modifier,
) {
    val surface = MaterialTheme.colorScheme.surface
    // On an empty chat the question box follows the greeting in.
    val welcome = remember(state.messages.isEmpty()) { Any() }
    Column(
        modifier
            .fillMaxWidth()
            // Content fades out under the composer.
            .drawBehind { drawRect(Brush.verticalGradient(listOf(Color.Transparent, surface), startY = 0f, endY = 24.dp.toPx())) }
            .padding(horizontal = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(Modifier.widthIn(max = ColumnWidth - 48.dp).fillMaxWidth()) {
            Column(
                Modifier
                    .onSizeChanged { onHeightChange(it.height) }
                    .navigationBarsPadding()
                    .padding(top = if (short) 4.dp else 12.dp, bottom = if (short) 6.dp else if (wide) 16.dp else 12.dp),
            ) {
                Box(if (state.messages.isEmpty()) Modifier.rise(welcome, TAGLINE_MILLIS) else Modifier) {
                    Composer(state, short, onDraftChange, onModeChange, onSubmit, onStop)
                }
            }
        }
    }
}

/**
 * Switches HomoeoLM-1 between Fast and Deep as a Material 3 Expressive connected button group: corners morph on press
 * and selection, and the active option turns fully round with a checkmark.
 */
@Composable
private fun ModeToggle(
    selected: ChatMode,
    enabled: Boolean,
    onSelect: (ChatMode) -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val motion = MaterialTheme.motionScheme
    val haptics = LocalHapticFeedback.current
    val last = ChatMode.entries.lastIndex
    Row(
        modifier = modifier
            .selectableGroup()
            .semantics { contentDescription = "Answer mode" },
        horizontalArrangement = Arrangement.spacedBy(ButtonGroupDefaults.ConnectedSpaceBetween),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        ChatMode.entries.forEachIndexed { index, mode ->
            val chosen = mode == selected
            ToggleButton(
                checked = chosen,
                onCheckedChange = {
                    if (!chosen) {
                        haptics.performHapticFeedback(HapticFeedbackType.SegmentTick)
                        onSelect(mode)
                    }
                },
                enabled = enabled,
                buttonSize = ToggleButtonSize.Small,
                shapes = when (index) {
                    0 -> ButtonGroupDefaults.connectedLeadingButtonShapes()
                    last -> ButtonGroupDefaults.connectedTrailingButtonShapes()
                    else -> ButtonGroupDefaults.connectedMiddleButtonShapes()
                },
                colors = ToggleButtonDefaults.colors(
                    containerColor = colors.surface,
                    contentColor = colors.onSurfaceVariant,
                    checkedContainerColor = colors.primaryContainer,
                    checkedContentColor = colors.onPrimaryContainer,
                ),
                modifier = Modifier.semantics { role = SemanticsRole.RadioButton },
            ) {
                // Use the non-bouncy effects spring for width so the gap between Fast and Deep stays steady while toggling.
                AnimatedVisibility(
                    chosen,
                    enter = expandHorizontally(motion.fastEffectsSpec()) + fadeIn(motion.fastEffectsSpec()),
                    exit = shrinkHorizontally(motion.fastEffectsSpec()) + fadeOut(motion.fastEffectsSpec()),
                ) {
                    Icon(
                        Icons.Check,
                        contentDescription = null,
                        Modifier
                            .padding(end = ToggleButtonDefaults.IconSpacing)
                            .size(ToggleButtonDefaults.IconSize),
                    )
                }
                Text(
                    mode.label,
                    style = MaterialTheme.typography.labelLarge,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
    }
}

private const val MODEL_NAME = "HomoeoLM-1"

/**
 * Shows the active model under the chat title and opens a single-item Material 3 Expressive menu below it so the
 * selector reflects that only HomoeoLM-1 is currently available.
 */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun ModelPicker(modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val motion = MaterialTheme.motionScheme
    var open by remember { mutableStateOf(false) }
    val turn by animateFloatAsState(if (open) 180f else 0f, motion.fastSpatialSpec(), label = "modelChevron")
    val position = MenuDefaults.rememberDropdownMenuPopupPositionProvider(MenuAnchorPosition.Below, DpOffset(0.dp, 6.dp))
    Box(modifier) {
        Row(
            Modifier
                .clip(CircleShape)
                .clickable { open = true }
                .semantics(mergeDescendants = true) {
                    role = SemanticsRole.DropdownList
                    contentDescription = "Model: $MODEL_NAME"
                }
                .padding(horizontal = 10.dp, vertical = 2.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(2.dp),
        ) {
            Text(
                MODEL_NAME,
                style = MaterialTheme.typography.labelMedium,
                color = colors.onSurfaceVariant,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis,
            )
            Icon(
                Icons.ExpandMore,
                contentDescription = null,
                tint = colors.onSurfaceVariant,
                modifier = Modifier.size(16.dp).rotate(turn),
            )
        }
        DropdownMenuPopup(open, { open = false }, popupPositionProvider = position) {
            DropdownMenuGroup(
                MenuDefaults.groupShape(0, 1),
                containerColor = colors.surfaceBright,
                shadowElevation = 6.dp,
                border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.45f)),
            ) {
                DropdownMenuItem(
                    onClick = { open = false },
                    text = { Text(MODEL_NAME, style = MaterialTheme.typography.labelLargeEmphasized) },
                    shape = MenuDefaults.standaloneItemShape,
                    trailingContent = { Icon(Icons.Check, contentDescription = null, tint = colors.primary) },
                    modifier = Modifier.semantics { selected = true },
                )
            }
        }
    }
}

/**
 * The message box: an extra large rounded container holding the input text above a compact bottom bar with
 * the Fast/Deep mode switcher, optional character counter, and the send/stop button.
 */
@Composable
private fun Composer(
    state: ChatState,
    short: Boolean,
    onDraftChange: (String) -> Unit,
    onModeChange: (ChatMode) -> Unit,
    onSubmit: () -> Unit,
    onStop: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val compact = LocalCompact.current
    val canSend = !state.busy && state.draft.isNotBlank()
    Surface(
        shape = MaterialTheme.shapes.extraLarge,
        color = colors.surfaceContainerHigh,
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.fillMaxWidth()) {
            BasicTextField(
                value = state.draft,
                onValueChange = onDraftChange,
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = if (short) 96.dp else 200.dp)
                    .padding(start = 18.dp, end = 18.dp, top = if (short) 10.dp else 14.dp, bottom = 6.dp)
                    .onPreviewKeyEvent { event ->
                        // Enter sends; Shift+Enter adds a line.
                        val enter = event.key == Key.Enter || event.key == Key.NumPadEnter
                        if (enter && !event.isShiftPressed) {
                            if (event.type == KeyEventType.KeyDown) onSubmit()
                            true
                        } else {
                            false
                        }
                    }
                    .semantics { contentDescription = "Message" },
                textStyle = MaterialTheme.typography.bodyLarge.copy(color = colors.onSurface),
                cursorBrush = SolidColor(colors.primary),
                maxLines = if (short) 3 else 6,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Send),
                keyboardActions = KeyboardActions(onSend = { onSubmit() }),
                decorationBox = { innerTextField ->
                    Box(Modifier.fillMaxWidth()) {
                        if (state.draft.isEmpty()) {
                            Text(
                                // Short enough for one line of a phone's box.
                                if (compact) "Ask about a remedy or symptom…" else "Ask about a remedy, symptom or principle…",
                                style = MaterialTheme.typography.bodyLarge,
                                color = colors.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        innerTextField()
                    }
                },
            )
            // A count of what is left, on its own line above the controls so it never crowds Fast/Deep at large font scales.
            if (state.draft.length >= COUNTER_FROM) {
                val count = NumberFormat.getIntegerInstance()
                Text(
                    "${count.format(state.draft.length)} / ${count.format(MAX_QUESTION_CHARS)}",
                    textAlign = TextAlign.End,
                    color = colors.onSurfaceVariant,
                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                    maxLines = 1,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp, vertical = 2.dp)
                        .semantics { liveRegion = LiveRegionMode.Polite },
                )
            }
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(start = 10.dp, end = 8.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                ModeToggle(
                    selected = state.mode,
                    enabled = !state.busy,
                    onSelect = onModeChange,
                    modifier = Modifier.weight(1f, fill = false).padding(end = 8.dp),
                )
                // Send and stop trade places by scaling through each other, on the spatial spring.
                val motion = MaterialTheme.motionScheme
                AnimatedContent(
                    state.busy,
                    transitionSpec = {
                        (fadeIn(motion.defaultEffectsSpec()) + scaleIn(motion.defaultSpatialSpec(), initialScale = 0.6f))
                            .togetherWith(fadeOut(motion.fastEffectsSpec()) + scaleOut(motion.fastSpatialSpec(), targetScale = 0.6f))
                    },
                    label = "send",
                ) { busy -> if (busy) StopButton(onStop) else SendButton(canSend, onSubmit) }
            }
        }
    }
}

@Composable
private fun SendButton(enabled: Boolean, onClick: () -> Unit) {
    FilledIconButton(
        onClick,
        shapes = IconButtonDefaults.shapes(
            shape = IconButtonDefaults.smallRoundShape,
            pressedShape = IconButtonDefaults.smallPressedShape,
        ),
        modifier = Modifier.size(IconButtonDefaults.smallContainerSize(IconButtonDefaults.IconButtonWidthOption.Wide)),
        enabled = enabled,
    ) {
        Icon(Icons.ArrowUp, contentDescription = "Send message", Modifier.size(IconButtonDefaults.smallIconSize))
    }
}

@Composable
private fun StopButton(onClick: () -> Unit) {
    FilledTonalIconButton(
        onClick,
        shapes = IconButtonDefaults.shapes(
            shape = IconButtonDefaults.smallRoundShape,
            pressedShape = IconButtonDefaults.smallPressedShape,
        ),
        modifier = Modifier.size(IconButtonDefaults.smallContainerSize(IconButtonDefaults.IconButtonWidthOption.Wide)),
    ) {
        Icon(Icons.Stop, contentDescription = "Stop answering", Modifier.size(IconButtonDefaults.smallIconSize))
    }
}

/** A failed answer in an error container, with a way to ask again when it is the last one. */
@Composable
private fun ReplyError(message: String, onRetry: (() -> Unit)?, modifier: Modifier) {
    val colors = MaterialTheme.colorScheme
    Surface(
        modifier.semantics(mergeDescendants = true) { liveRegion = LiveRegionMode.Assertive },
        shape = MaterialTheme.shapes.large,
        color = colors.errorContainer,
        contentColor = colors.onErrorContainer,
    ) {
        Row(
            Modifier.padding(start = 16.dp, end = 8.dp, top = 8.dp, bottom = 8.dp).heightIn(min = 40.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Alert, contentDescription = null, Modifier.size(20.dp))
            Text(message, style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
            if (onRetry != null) {
                TextButton(onRetry, shapes = ButtonDefaults.shapes(), colors = ButtonDefaults.textButtonColors(contentColor = colors.onErrorContainer)) {
                    Icon(Icons.Retry, contentDescription = null, Modifier.size(ButtonDefaults.IconSize))
                    Text("Try again", Modifier.padding(start = ButtonDefaults.IconSpacing))
                }
            }
        }
    }
}
