package io.github.rasagyavatsal.homeoremedica.ui

import androidx.compose.ui.unit.constrainWidth
import androidx.compose.ui.unit.offset
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.layout.layout
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.heightIn
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ButtonGroupMenuState
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.material3.Badge
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.OutlinedButton
import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.Intent
import android.content.Context
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.ui.semantics.onClick
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.ClipEntry
import androidx.compose.ui.platform.LocalClipboard
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import io.github.rasagyavatsal.homeoremedica.BuildConfig
import io.github.rasagyavatsal.homeoremedica.answer.citedNumbers
import io.github.rasagyavatsal.homeoremedica.answer.label
import io.github.rasagyavatsal.homeoremedica.answer.parseAnswer
import io.github.rasagyavatsal.homeoremedica.answer.referencedNumbers
import io.github.rasagyavatsal.homeoremedica.api.Citation
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// An answer, its references and its actions.

/**
 * An answer's Markdown, with source labels such as `[2]` as chips, then [note]. Once it has stopped
 * streaming, its references follow; [onSource] opens one of them, and [activeSource] is the one open.
 */
@Composable
fun Answer(
    question: String,
    content: String,
    sources: List<Citation>,
    streaming: Boolean,
    activeSource: Int?,
    onSource: (Int) -> Unit,
    modifier: Modifier = Modifier,
    note: @Composable () -> Unit = {},
    /** Lays out the answer's buttons, such as beside its ratings; by default they sit at the end. */
    actions: (@Composable (buttons: @Composable RowScope.() -> Unit) -> Unit)? = null,
) {
    val blocks = remember(content, sources.size) { parseAnswer(content, sources.size) }
    Column(modifier) {
        SelectionContainer {
            MarkdownText(
                blocks,
                onCitation = onSource,
                citationLabel = { number ->
                    sources.getOrNull(number - 1)?.let { "Source $number: ${it.label}, ${it.bookTitle}" } ?: "Source $number"
                },
            )
        }
        note()
        // Listed once the answer is done, so the list does not shift while it streams.
        if (!streaming) {
            val compact = LocalCompact.current
            val references = @Composable {
                if (sources.isNotEmpty()) {
                    References(sources, remember(content, sources.size) { citedNumbers(content, sources.size) }, activeSource, onSource)
                }
            }
            val copy = GroupItem({ m, source -> CopyButton(content, m, source) }, { menu -> CopyMenuItem(content, menu) })
            val share = GroupItem({ m, source -> ShareButton(content, m, source) }, { menu -> ShareMenuItem(content, menu) })
            val flag = GroupItem({ m, source -> ReportButton(question, content, m, source) }, { menu -> ReportMenuItem(question, content, menu) })
            val buttons: @Composable RowScope.() -> Unit = {
                ActionGroup(if (compact) listOf(copy, share, flag) else listOf(flag, copy))
            }
            val row = @Composable {
                if (actions != null) {
                    // On phones the first and last icons line up with the answer's text on either side.
                    Box(if (compact) Modifier.padding(top = 4.dp).bleed(ActionInset) else Modifier.padding(top = 8.dp)) { actions(buttons) }
                } else if (compact) {
                    // The first icon lines up with the answer's text.
                    Row(Modifier.fillMaxWidth().padding(top = 4.dp).offset(x = -ActionInset), content = buttons)
                } else {
                    Row(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.End, content = buttons)
                }
            }
            // Phones put the answer's actions straight under it, where a thumb expects them.
            if (compact) {
                row()
                references()
            } else {
                references()
                row()
            }
        }
    }
}

/** A phone's action icon, and how far it sits in from the edge of its 48dp target. */
private val ActionIcon = 24.dp
private val ActionInset = (48.dp - ActionIcon) / 2

/** Widens the content by [inset] on either side, beyond the space it is given, so its edges reach past its own. */
private fun Modifier.bleed(inset: Dp) = layout { measurable, constraints ->
    val px = inset.roundToPx()
    val placeable = measurable.measure(constraints.offset(horizontal = px * 2))
    layout(constraints.constrainWidth(placeable.width - px * 2), placeable.height) { placeable.placeRelative(-px, 0) }
}

/** How far the conversation's items sit from the screen's sides, which a row that scrolls sideways reaches past. */
val LocalGutter = compositionLocalOf { 16.dp }

/**
 * An extra-small expressive button under an answer, its first few numbers in badges, that counts the passages it
 * cites, or every passage it retrieved if it cites none; it opens the first of them, and the sheet swipes between the rest.
 */
@Composable
private fun References(sources: List<Citation>, cited: Set<Int>, active: Int?, onOpen: (Int) -> Unit) {
    val colors = MaterialTheme.colorScheme
    val listed = referencedNumbers(sources.size, cited)
    val first = listed.firstOrNull() ?: return
    val highlighted = active in listed
    val count = if (listed.size == 1) "1 reference" else "${listed.size} references"
    val height = ButtonDefaults.ExtraSmallContainerHeight
    OutlinedButton(
        onClick = { onOpen(first) },
        shapes = ButtonDefaults.shapesFor(height),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = if (highlighted) colors.secondaryContainer else colors.surfaceContainerLow,
            contentColor = if (highlighted) colors.onSecondaryContainer else colors.onSurface,
        ),
        border = if (highlighted) null else BorderStroke(1.dp, colors.outlineVariant),
        contentPadding = ButtonDefaults.contentPaddingFor(height),
        modifier = Modifier
            .padding(top = if (LocalCompact.current) 8.dp else 16.dp)
            .heightIn(min = height)
            .rise(sources)
            .semantics(mergeDescendants = true) {
                contentDescription = count
                onClick(label = "Open references", action = null)
            },
    ) {
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
            Row(horizontalArrangement = Arrangement.spacedBy(2.dp)) {
                for (number in listed.take(3)) {
                    Badge(containerColor = colors.secondaryContainer, contentColor = colors.onSecondaryContainer) {
                        Text(number.toString(), style = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum"))
                    }
                }
            }
            Text(count, style = ButtonDefaults.textStyleFor(height))
            Icon(Icons.Chevron, contentDescription = null, Modifier.size(ButtonDefaults.iconSizeFor(height)))
        }
    }
}

private const val REPORT_EMAIL = "rasagyavatsal@outlook.com"

/** Play requires a way to report AI answers: this drafts an email with the exchange, or shares it without an email app. */
private fun report(context: Context, question: String, answer: String) {
    val subject = "Report: HomeoRemedica answer"
    val body = "What is wrong with this answer?\n\n\n" +
        "---\nQuestion:\n$question\n\nAnswer:\n$answer\n\nApp version ${BuildConfig.VERSION_NAME}"
    val email = Intent(Intent.ACTION_SENDTO, "mailto:".toUri())
        .putExtra(Intent.EXTRA_EMAIL, arrayOf(REPORT_EMAIL))
        .putExtra(Intent.EXTRA_SUBJECT, subject)
        .putExtra(Intent.EXTRA_TEXT, body)
    try {
        context.startActivity(email)
    } catch (_: ActivityNotFoundException) {
        val share = Intent(Intent.ACTION_SEND)
            .setType("text/plain")
            .putExtra(Intent.EXTRA_SUBJECT, subject)
            .putExtra(Intent.EXTRA_TEXT, "To: $REPORT_EMAIL\n\n$body")
        context.startActivity(Intent.createChooser(share, "Report answer"))
    }
}

/** Offers the answer to another app through the system's share sheet. */
private fun share(context: Context, answer: String) {
    val send = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, answer)
    context.startActivity(Intent.createChooser(send, "Share answer"))
}

/** One of an answer's actions: a standard icon button, whose round shape squares off as it is pressed. */
@Composable
private fun ActionButton(
    icon: ImageVector,
    label: String,
    modifier: Modifier,
    interactions: MutableInteractionSource,
    description: String = label,
    onClick: () -> Unit,
) {
    val compact = LocalCompact.current
    IconButton(
        onClick,
        shapes = IconButtonDefaults.shapes(),
        interactionSource = interactions,
        modifier = modifier.semantics { onClick(label = label, action = null) },
    ) {
        // A new icon, such as the tick once copied, scales and fades through the old one on the fast springs.
        val motion = MaterialTheme.motionScheme
        AnimatedContent(
            icon,
            transitionSpec = {
                (fadeIn(motion.fastEffectsSpec()) + scaleIn(motion.fastSpatialSpec(), initialScale = 0.6f))
                    .togetherWith(fadeOut(motion.fastEffectsSpec()) + scaleOut(motion.fastSpatialSpec(), targetScale = 0.6f))
            },
            label = "action",
        ) { shown ->
            Icon(shown, contentDescription = description, Modifier.size(if (compact) ActionIcon else 20.dp), tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun ReportButton(question: String, answer: String, modifier: Modifier, interactions: MutableInteractionSource) {
    val context = LocalContext.current
    ActionButton(Icons.Flag, "Report answer", modifier, interactions) { report(context, question, answer) }
}

@Composable
private fun ReportMenuItem(question: String, answer: String, menu: ButtonGroupMenuState) {
    val context = LocalContext.current
    GroupMenuItem("Report answer", menu) { report(context, question, answer) }
}

@Composable
private fun ShareButton(answer: String, modifier: Modifier, interactions: MutableInteractionSource) {
    val context = LocalContext.current
    ActionButton(Icons.Share, "Share answer", modifier, interactions) { share(context, answer) }
}

@Composable
private fun ShareMenuItem(answer: String, menu: ButtonGroupMenuState) {
    val context = LocalContext.current
    GroupMenuItem("Share answer", menu) { share(context, answer) }
}

@Composable
private fun CopyButton(text: String, modifier: Modifier, interactions: MutableInteractionSource) {
    val clipboard = LocalClipboard.current
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()
    var copied by remember { mutableStateOf(false) }
    LaunchedEffect(copied) {
        if (copied) {
            delay(1600)
            copied = false
        }
    }
    ActionButton(if (copied) Icons.Check else Icons.Copy, "Copy answer", modifier, interactions, if (copied) "Copied" else "Copy answer") {
        haptics.performHapticFeedback(HapticFeedbackType.Confirm)
        scope.launch {
            clipboard.setClipEntry(ClipEntry(ClipData.newPlainText("HomeoRemedica answer", text)))
            copied = true
        }
    }
}

@Composable
private fun CopyMenuItem(text: String, menu: ButtonGroupMenuState) {
    val clipboard = LocalClipboard.current
    val scope = rememberCoroutineScope()
    GroupMenuItem("Copy answer", menu) {
        scope.launch { clipboard.setClipEntry(ClipEntry(ClipData.newPlainText("HomeoRemedica answer", text))) }
    }
}
