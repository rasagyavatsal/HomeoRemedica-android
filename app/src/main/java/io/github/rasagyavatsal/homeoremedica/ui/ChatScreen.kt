package io.github.rasagyavatsal.homeoremedica.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TextField
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ContainedLoadingIndicator
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.SnackbarResult
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.runtime.saveable.listSaver
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.rasagyavatsal.homeoremedica.answer.citedNumbers
import io.github.rasagyavatsal.homeoremedica.answer.referencedNumbers
import io.github.rasagyavatsal.homeoremedica.api.AnswerRatings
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

/** The reference open in the sources panel: an answer and one of its sources. */
private data class OpenSource(val messageId: Long, val number: Int)

private val OpenSourceSaver = listSaver<OpenSource?, Long>(
    save = { open -> open?.let { listOf(it.messageId, it.number.toLong()) }.orEmpty() },
    restore = { saved -> OpenSource(saved[0], saved[1].toInt()) },
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatScreen(viewModel: ChatViewModel, footer: (@Composable () -> Unit)? = null) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    ChatScreen(
        state = state,
        onDraftChange = viewModel::updateDraft,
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
    onUndoDelete: () -> Unit = {},
    /** Rates an answer, or one of its sources by number. */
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
    var openSource by rememberSaveable(stateSaver = OpenSourceSaver) { mutableStateOf(null) }
    // Another chat closes the passage open from this one.
    var sourceChat by rememberSaveable { mutableStateOf(state.id) }
    if (sourceChat != state.id) {
        sourceChat = state.id
        openSource = null
    }
    val open = openSource
    val source = open?.let { state.messages.find { message -> message.id == it.messageId }?.sources?.getOrNull(it.number - 1) }
    // Tapping the open reference again closes the panel.
    val showSource = { messageId: Long, number: Int ->
        val next = OpenSource(messageId, number)
        openSource = if (openSource == next) null else next
    }
    val closeSource = { openSource = null }
    val sourceRating = open?.let { state.ratings[it.messageId]?.sources?.get(it.number) }
    // A passage is rated with its answer, so only a finished answer's can be.
    val sourceAnswer = open?.let { state.messages.find { message -> message.id == it.messageId } }
    val rateSource = if (open != null && state.canRate && sourceAnswer?.status == null) {
        { rating: Rating? -> onRate(open.messageId, open.number, rating) }
    } else {
        null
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
        val panelWidth = (maxWidth * 0.32f).coerceIn(288.dp, 400.dp)
        BackHandler(enabled = source != null && !compact, onBack = closeSource)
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
                            key(state.id) { Conversation(state, wide, composerSpace, open, showSource, onRetry, onRate, onNote) }
                        }
                        ComposerArea(
                            state = state,
                            wide = wide,
                            onDraftChange = onDraftChange,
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
                // Beside the chat on wide screens.
                if (source != null) {
                    val sources = sourceAnswer?.sources.orEmpty()
                    val listed = remember(sourceAnswer?.content, sources.size) {
                        referencedNumbers(sources.size, citedNumbers(sourceAnswer?.content.orEmpty(), sources.size))
                    }
                    key(source.id) {
                        SourcesPanel(
                            source,
                            open.number,
                            remember(listed, open.number) { sourcePages(listed, open.number, sources.size) },
                            { number -> openSource = OpenSource(open.messageId, number) },
                            closeSource,
                            // The bars' insets pad the card's margin, so the passage inside needs none of its own.
                            Modifier.width(panelWidth).fillMaxHeight().statusBarsPadding().navigationBarsPadding().padding(top = 8.dp, end = 12.dp, bottom = 12.dp),
                            sourceRating,
                            rateSource,
                        )
                    }
                }
            }
        }
        // A sheet over the chat on phones, which swipes between the answer's passages.
        if (source != null && sourceAnswer != null && compact) {
            val sources = sourceAnswer.sources.orEmpty()
            val ratings = state.ratings[open.messageId]?.sources
            key(open.messageId) {
                SourceSheet(
                    sources = sources,
                    numbers = remember(sourceAnswer.content, sources.size) {
                        referencedNumbers(sources.size, citedNumbers(sourceAnswer.content, sources.size))
                    },
                    number = open.number,
                    onSelect = { number -> openSource = OpenSource(open.messageId, number) },
                    onClose = closeSource,
                    rating = { number -> ratings?.get(number) },
                    onRate = if (state.canRate && sourceAnswer.status == null) {
                        { number, rating -> onRate(open.messageId, number, rating) }
                    } else {
                        null
                    },
                )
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
            subtitle = {},
            colors = colors,
            scrollBehavior = scrollBehavior,
            windowInsets = TopAppBarDefaults.windowInsets.only(WindowInsetsSides.Top),
        )
        return
    }
    TopAppBar(
        title = heading,
        subtitle = {},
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
    openSource: OpenSource?,
    onSource: (messageId: Long, number: Int) -> Unit,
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
                        activeSource = openSource?.takeIf { it.messageId == message.id }?.number,
                        onSource = { number -> onSource(message.id, number) },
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
    activeSource: Int?,
    onSource: (Int) -> Unit,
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
            ReplyPhase.Waiting -> Progress(
                // The books have nothing on a message that gets no sources; it gets a short reply.
                when {
                    message.sources == null -> "Searching the books…"
                    message.sources.isNotEmpty() -> "Reading the passages…"
                    else -> "Writing a reply…"
                },
                Modifier.fillMaxWidth(),
            )
            ReplyPhase.Content -> Column(Modifier.fillMaxWidth()) {
                val note = @Composable {
                    if (message.status == MessageStatus.Stopped) {
                        Text(
                            if (message.content.isNotEmpty()) "Stopped before the answer finished." else "Stopped.",
                            style = MaterialTheme.typography.bodyMedium.copy(fontStyle = FontStyle.Italic),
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
                    Answer(question, message.content, message.sources.orEmpty(), streaming, activeSource, onSource, note = note, actions = actions)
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
    onDraftChange: (String) -> Unit,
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
                    .padding(top = 16.dp, bottom = if (wide) 16.dp else 12.dp),
            ) {
                Box(if (state.messages.isEmpty()) Modifier.rise(welcome, TAGLINE_MILLIS) else Modifier) {
                    Composer(state, onDraftChange, onSubmit, onStop)
                }
            }
        }
    }
}

/**
 * The message box: an extra large rounded container, its text and, at its end, a wide filled icon button to send,
 * or a tonal one to stop, whose shapes morph as they are pressed.
 */
@Composable
private fun Composer(state: ChatState, onDraftChange: (String) -> Unit, onSubmit: () -> Unit, onStop: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val compact = LocalCompact.current
    val canSend = !state.busy && state.draft.isNotBlank()
    val container = colors.surfaceContainerHigh
    TextField(
        value = state.draft,
        onValueChange = onDraftChange,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = 240.dp)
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
        textStyle = MaterialTheme.typography.bodyLarge,
        placeholder = {
            Text(
                // Short enough for one line of a phone's box.
                if (compact) "Ask about a remedy or symptom…" else "Ask about a remedy, symptom or principle…",
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        },
        trailingIcon = {
            // Send and stop trade places by scaling through each other, on the spatial spring.
            val motion = MaterialTheme.motionScheme
            AnimatedContent(
                state.busy,
                Modifier.padding(end = 4.dp),
                transitionSpec = {
                    (fadeIn(motion.defaultEffectsSpec()) + scaleIn(motion.defaultSpatialSpec(), initialScale = 0.6f))
                        .togetherWith(fadeOut(motion.fastEffectsSpec()) + scaleOut(motion.fastSpatialSpec(), targetScale = 0.6f))
                },
                label = "send",
            ) { busy -> if (busy) StopButton(onStop) else SendButton(canSend, onSubmit) }
        },
        // A count of what is left, once the question nears its limit.
        supportingText = if (state.draft.length >= COUNTER_FROM) {
            {
                val count = NumberFormat.getIntegerInstance()
                Text(
                    "${count.format(state.draft.length)} / ${count.format(MAX_QUESTION_CHARS)}",
                    textAlign = TextAlign.End,
                    style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"),
                    modifier = Modifier.fillMaxWidth().semantics { liveRegion = LiveRegionMode.Polite },
                )
            }
        } else {
            null
        },
        maxLines = 6,
        shape = MaterialTheme.shapes.extraLarge,
        colors = TextFieldDefaults.colors(
            focusedContainerColor = container,
            unfocusedContainerColor = container,
            disabledContainerColor = container,
            focusedIndicatorColor = Color.Transparent,
            unfocusedIndicatorColor = Color.Transparent,
            disabledIndicatorColor = Color.Transparent,
        ),
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Send),
        keyboardActions = KeyboardActions(onSend = { onSubmit() }),
    )
}

@Composable
private fun SendButton(enabled: Boolean, onClick: () -> Unit) {
    FilledIconButton(
        onClick,
        shapes = IconButtonDefaults.shapes(
            shape = IconButtonDefaults.mediumRoundShape,
            pressedShape = IconButtonDefaults.mediumPressedShape,
        ),
        modifier = Modifier.size(IconButtonDefaults.mediumContainerSize(IconButtonDefaults.IconButtonWidthOption.Wide)),
        enabled = enabled,
    ) {
        Icon(Icons.ArrowUp, contentDescription = "Send message", Modifier.size(IconButtonDefaults.mediumIconSize))
    }
}

@Composable
private fun StopButton(onClick: () -> Unit) {
    FilledTonalIconButton(
        onClick,
        shapes = IconButtonDefaults.shapes(
            shape = IconButtonDefaults.mediumRoundShape,
            pressedShape = IconButtonDefaults.mediumPressedShape,
        ),
        modifier = Modifier.size(IconButtonDefaults.mediumContainerSize(IconButtonDefaults.IconButtonWidthOption.Wide)),
    ) {
        Icon(Icons.Stop, contentDescription = "Stop answering", Modifier.size(IconButtonDefaults.mediumIconSize))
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
