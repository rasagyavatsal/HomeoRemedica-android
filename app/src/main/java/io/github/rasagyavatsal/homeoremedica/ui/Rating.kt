package io.github.rasagyavatsal.homeoremedica.ui

import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.expandHorizontally
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkHorizontally
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import kotlinx.coroutines.delay
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.isShiftPressed
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import io.github.rasagyavatsal.homeoremedica.api.AnswerRatings
import io.github.rasagyavatsal.homeoremedica.api.FeedbackReason
import io.github.rasagyavatsal.homeoremedica.api.MAX_FEEDBACK_COMMENT_CHARS
import io.github.rasagyavatsal.homeoremedica.api.Rating
import io.github.rasagyavatsal.homeoremedica.chat.Unrated
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.IconToggleButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.material3.SheetValue
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.paneTitle
import kotlinx.coroutines.launch

// Ratings for answers and passages, and the feedback that follows them.


/**
 * Thumbs up and down. Pressing the chosen thumb again takes the rating back, unless [clears] is false;
 * [wave] waves the up thumb once while nothing is rated, as on the newest answer.
 */
@Composable
fun RatingButtons(
    rating: Rating?,
    onRate: (Rating?) -> Unit,
    label: String,
    up: String,
    down: String,
    modifier: Modifier = Modifier,
    clears: Boolean = true,
    wave: Boolean = false,
) {
    val haptics = LocalHapticFeedback.current
    val choose = { choice: Rating ->
        val next = if (rating == choice && clears) null else choice
        if (next != rating) haptics.performHapticFeedback(if (next == null) HapticFeedbackType.ToggleOff else HapticFeedbackType.ToggleOn)
        onRate(next)
    }
    // The two thumbs as a standard button group, which widens the one pressed.
    ActionGroup(
        listOf(
            GroupItem(
                { m, source -> Thumb(Rating.Up, rating, up, wave && rating == null, m, source) { choose(Rating.Up) } },
                { menu -> GroupMenuItem(up, menu) { choose(Rating.Up) } },
            ),
            GroupItem(
                { m, source -> Thumb(Rating.Down, rating, down, wave = false, m, source) { choose(Rating.Down) } },
                { menu -> GroupMenuItem(down, menu) { choose(Rating.Down) } },
            ),
        ),
        modifier.semantics { contentDescription = label },
    )
}

@Composable
private fun Thumb(
    choice: Rating,
    rating: Rating?,
    label: String,
    wave: Boolean,
    modifier: Modifier,
    interactions: MutableInteractionSource,
    onClick: () -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    val springs = MaterialTheme.motionScheme
    val chosen = rating == choice
    // Once rated, the other thumb steps back.
    val alpha by animateFloatAsState(if (rating != null && !chosen) 0.45f else 1f, springs.defaultEffectsSpec(), label = "thumb")
    // Out on the fast spring and back on the default one, which overshoots a little on its way home.
    val motion = remember { Animatable(0f) }
    LaunchedEffect(chosen) {
        if (!chosen) return@LaunchedEffect
        motion.animateTo(1f, springs.fastSpatialSpec())
        motion.animateTo(0f, springs.defaultSpatialSpec())
    }
    val waving = remember { Animatable(0f) }
    LaunchedEffect(wave) {
        if (!wave) return@LaunchedEffect
        waving.snapTo(0f)
        waving.animateTo(
            0f,
            keyframes {
                durationMillis = 900
                delayMillis = 1800
                0f at 0
                -16f at 180
                10f at 360
                -6f at 540
                2f at 720
                0f at 900
            },
        )
    }
    val compact = LocalCompact.current
    // The chosen thumb fills a container whose round shape morphs to a square.
    IconToggleButton(
        checked = chosen,
        onCheckedChange = { onClick() },
        shapes = IconButtonDefaults.toggleableShapes(),
        colors = IconButtonDefaults.iconToggleButtonColors(
            contentColor = colors.onSurfaceVariant,
            checkedContainerColor = if (choice == Rating.Up) colors.primaryContainer else colors.secondaryContainer,
            checkedContentColor = if (choice == Rating.Up) colors.onPrimaryContainer else colors.onSecondaryContainer,
        ),
        modifier = modifier.graphicsLayer { this.alpha = alpha },
        interactionSource = interactions,
    ) {
        val icon: ImageVector = when (choice) {
            Rating.Up -> if (chosen) Icons.ThumbUpChosen else Icons.ThumbUp
            Rating.Down -> if (chosen) Icons.ThumbDownChosen else Icons.ThumbDown
        }
        Icon(
            icon,
            contentDescription = label,
            modifier = Modifier.size(if (compact) 24.dp else 20.dp).graphicsLayer {
                // A pop for a thumb up and a dip for a thumb down.
                val peak = motion.value
                if (choice == Rating.Up) {
                    scaleX = 1 + 0.32f * peak
                    scaleY = scaleX
                    rotationZ = -14f * peak + waving.value
                    transformOrigin = if (waving.value != 0f) TransformOrigin(0.3f, 0.85f) else TransformOrigin.Center
                } else {
                    scaleX = 1 - 0.12f * peak
                    scaleY = scaleX
                    rotationZ = 8f * peak
                    translationY = 2.dp.toPx() * peak
                }
            },
        )
    }
}

/**
 * Thumbs for an answer, then [trailing]. Choosing one asks for a comment, with reasons to pick when the
 * answer was rated down: in a sheet on phones, where choosing the rated thumb again takes the rating back,
 * and in a box under the thumbs on wide screens, where it does so while the box is open. [onNote] says
 * whether the note was saved.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnswerFeedback(
    ratings: AnswerRatings?,
    onRate: (Rating?) -> Unit,
    onNote: (reasons: List<FeedbackReason>?, comment: String?, onSaved: (Boolean) -> Unit) -> Unit,
    newest: Boolean,
    modifier: Modifier = Modifier,
    trailing: @Composable RowScope.() -> Unit = {},
) {
    val compact = LocalCompact.current
    val (rating, _, reasons, comment) = ratings ?: Unrated
    var open by rememberSaveable { mutableStateOf(false) }
    var draft by rememberSaveable { mutableStateOf("") }
    // Counts comments sent, so each one plays its check afresh.
    var sent by remember { mutableIntStateOf(0) }
    // A rating undone because it could not be saved closes the box too.
    val shown = open && rating != null
    val field = remember { FocusRequester() }
    // A thumb rated up plays its pop before the sheet covers it.
    var asking by remember { mutableStateOf<Rating?>(null) }
    LaunchedEffect(asking) {
        if (asking == Rating.Up) delay(450)
        if (asking != null) {
            open = true
            asking = null
        }
    }

    val choose = { next: Rating? ->
        if (next == null) {
            open = false
            onRate(null)
        } else {
            if (next != rating) onRate(next)
            if (!shown) {
                // A new rating starts a new comment: the saved one goes with the rating it explained.
                draft = if (next == rating) comment.orEmpty() else ""
                sent = 0
            }
            if (compact) asking = next else open = true
        }
    }
    val changed = draft.trim() != comment.orEmpty()
    val send = {
        if (changed) {
            sent++
            // Reopen with the text still there if it could not be saved.
            onNote(null, draft) { saved -> if (!saved) open = true }
        }
    }
    val submit = {
        open = false
        send()
    }
    BackHandler(enabled = shown && !compact) { open = false }
    LaunchedEffect(shown) { if (shown && !compact) runCatching { field.requestFocus() } }

    val reasonChips = @Composable {
        FlowRow(
            Modifier.semantics { contentDescription = "What went wrong" },
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            FeedbackReason.entries.filter { it != FeedbackReason.IrrelevantSources }.forEachIndexed { index, reason ->
                ReasonChip(reason.label, reason in reasons, Modifier.rise(reason, 40 * index)) {
                    onNote(if (reason in reasons) reasons - reason else reasons + reason, null) {}
                }
            }
        }
    }

    Column(modifier.fillMaxWidth()) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            // Settles in just after the answer finishes, once the reader reaches the end.
            RatingButtons(
                rating,
                choose,
                "Rate this answer",
                "Helpful",
                "Not helpful",
                Modifier.rise("rating", 400),
                clears = shown || compact,
                wave = newest,
            )
            if (sent > 0 && !shown) key(sent) { SentCheck() }
            Spacer(Modifier.weight(1f))
            trailing()
        }
        if (compact) {
            if (shown) {
                val sheet = rememberBottomSheetState(SheetValue.Hidden, enabledValues = setOf(SheetValue.Hidden, SheetValue.Expanded))
                val scope = rememberCoroutineScope()
                ModalBottomSheet({ open = false }, sheetState = sheet) {
                    BarsFollowTheme()
                    Column(
                        Modifier
                            .verticalScroll(rememberScrollState())
                            .imePadding()
                            .padding(start = 24.dp, end = 24.dp, bottom = 24.dp)
                            .semantics { paneTitle = "Feedback" },
                        verticalArrangement = Arrangement.spacedBy(16.dp),
                    ) {
                        Text(
                            if (rating == Rating.Down) "What went wrong?" else "What helped?",
                            style = MaterialTheme.typography.headlineSmallEmphasized,
                            modifier = Modifier.semantics { heading() },
                        )
                        if (rating == Rating.Down) reasonChips()
                        CommentBox(
                            draft,
                            { draft = it.take(MAX_FEEDBACK_COMMENT_CHARS) },
                            "Add a comment",
                            changed,
                            {
                                send()
                                scope.launch { sheet.hide() }.invokeOnCompletion { open = false }
                            },
                            Modifier,
                        )
                    }
                }
            }
            return@Column
        }
        AnimatedVisibility(
            shown,
            enter = expandVertically(MaterialTheme.motionScheme.defaultSpatialSpec()) + fadeIn(MaterialTheme.motionScheme.defaultEffectsSpec()),
            exit = shrinkVertically(MaterialTheme.motionScheme.fastSpatialSpec()) + fadeOut(MaterialTheme.motionScheme.fastEffectsSpec()),
        ) {
            Column(Modifier.widthIn(max = 680.dp)) {
                if (rating == Rating.Down) Box(Modifier.padding(top = 8.dp)) { reasonChips() }
                CommentBox(
                    draft,
                    { draft = it.take(MAX_FEEDBACK_COMMENT_CHARS) },
                    if (rating == Rating.Down) "What was missing or wrong?" else "What helped?",
                    changed,
                    submit,
                    Modifier.focusRequester(field),
                )
            }
        }
    }
}

/** A check that springs in and fades out after a comment is sent. */
@Composable
private fun SentCheck() {
    val motion = MaterialTheme.motionScheme
    val alpha = remember { Animatable(0f) }
    val scale = remember { Animatable(0.6f) }
    LaunchedEffect(Unit) {
        launch { scale.animateTo(1f, motion.fastSpatialSpec()) }
        alpha.animateTo(1f, motion.fastEffectsSpec())
        delay(1600)
        alpha.animateTo(0f, motion.defaultEffectsSpec())
    }
    Icon(
        Icons.Check,
        contentDescription = null,
        Modifier.size(18.dp).graphicsLayer {
            this.alpha = alpha.value
            scaleX = scale.value
            scaleY = scale.value
        },
        tint = MaterialTheme.colorScheme.primary,
    )
}

@Composable
private fun ReasonChip(text: String, chosen: Boolean, modifier: Modifier, onClick: () -> Unit) {
    val motion = MaterialTheme.motionScheme
    val radius by animateDpAsState(if (chosen) 20.dp else 8.dp, motion.fastSpatialSpec(), label = "chipShape")
    FilterChip(
        selected = chosen,
        onClick = onClick,
        label = { Text(text) },
        shape = RoundedCornerShape(radius),
        // The check grows in on the spatial spring, so the chips after it slide over rather than jump.
        leadingIcon = {
            AnimatedVisibility(
                chosen,
                enter = expandHorizontally(motion.fastSpatialSpec()) + fadeIn(motion.fastEffectsSpec()),
                exit = shrinkHorizontally(motion.fastSpatialSpec()) + fadeOut(motion.fastEffectsSpec()),
            ) {
                Icon(Icons.Check, contentDescription = null, Modifier.size(FilterChipDefaults.IconSize))
            }
        },
        modifier = modifier,
    )
}

/** A comment's outlined field, with a button at its end that sends it. */
@Composable
private fun CommentBox(
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    canSend: Boolean,
    onSend: () -> Unit,
    fieldModifier: Modifier,
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        placeholder = { Text(placeholder) },
        shape = MaterialTheme.shapes.extraLarge,
        trailingIcon = {
            FilledIconButton(onSend, shapes = IconButtonDefaults.shapes(), enabled = canSend, modifier = Modifier.padding(end = 4.dp)) {
                Icon(Icons.ArrowUp, contentDescription = "Send comment")
            }
        },
        maxLines = 5,
        keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Send),
        keyboardActions = KeyboardActions(onSend = { onSend() }),
        modifier = fieldModifier
            .padding(top = 8.dp)
            .fillMaxWidth()
            .onPreviewKeyEvent { event ->
                // Enter sends; Shift+Enter adds a line.
                val enter = event.key == Key.Enter || event.key == Key.NumPadEnter
                if (enter && !event.isShiftPressed) {
                    if (event.type == KeyEventType.KeyDown) onSend()
                    true
                } else {
                    false
                }
            }
            .semantics { contentDescription = "Comment" },
    )
}
