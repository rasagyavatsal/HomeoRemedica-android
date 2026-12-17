package io.github.rasagyavatsal.homeoremedica.ui

import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Badge
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.foundation.text.InlineTextContent
import androidx.compose.foundation.text.appendInlineContent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.Placeholder
import androidx.compose.ui.text.PlaceholderVerticalAlign
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.toUpperCase
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import io.github.rasagyavatsal.homeoremedica.answer.Block
import io.github.rasagyavatsal.homeoremedica.answer.Inline
import androidx.compose.foundation.clickable
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import io.github.rasagyavatsal.homeoremedica.ui.theme.Fonts

// Renders a parsed answer or a passage from the books in Material's type scale.

private const val CITATION_PREFIX = "cite-"

/** Describes a citation chip for screen readers, such as "Source 1: Pulsatilla, Kent, Lectures". */
typealias CitationLabel = (Int) -> String

@Composable
fun MarkdownText(
    blocks: List<Block>,
    onCitation: (Int) -> Unit,
    citationLabel: CitationLabel,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val body = MaterialTheme.typography.bodyLarge.copy(color = colors.onSurface, fontFamily = Fonts.brand)
    Column(modifier) {
        Blocks(blocks, body, colors, onCitation, citationLabel, passage = false)
    }
}

/** A passage from the books: links are plain text and headings are small labels. */
@Composable
fun PassageText(blocks: List<Block>, modifier: Modifier = Modifier) {
    val colors = MaterialTheme.colorScheme
    val body = MaterialTheme.typography.bodyLarge.copy(color = colors.onSurface)
    Column(modifier) {
        Blocks(blocks, body, colors, onCitation = {}, label = { "" }, passage = true)
    }
}

@Composable
private fun Blocks(
    blocks: List<Block>,
    style: TextStyle,
    colors: ColorScheme,
    onCitation: (Int) -> Unit,
    label: CitationLabel,
    passage: Boolean,
) {
    blocks.forEachIndexed { index, block ->
        if (index > 0) {
            val previous = blocks[index - 1]
            Spacer(
                Modifier.height(
                    when {
                        block is Block.Heading -> if (passage) 16.dp else 28.dp
                        previous is Block.Heading -> 10.dp
                        block is Block.Rule || previous is Block.Rule -> 26.dp
                        block is Block.Quote || previous is Block.Quote -> 20.dp
                        else -> 16.dp
                    },
                ),
            )
        }
        BlockView(block, style, colors, onCitation, label, passage)
    }
}

@Composable
private fun BlockView(
    block: Block,
    style: TextStyle,
    colors: ColorScheme,
    onCitation: (Int) -> Unit,
    label: CitationLabel,
    passage: Boolean,
) {
    when (block) {
        is Block.Paragraph -> InlineText(block.inlines, style, colors, onCitation, label, links = !passage)
        is Block.Heading -> InlineText(
            block.inlines,
            when {
                passage -> MaterialTheme.typography.labelMediumEmphasized.copy(color = colors.onSurfaceVariant)
                block.level == 1 -> MaterialTheme.typography.titleLargeEmphasized.copy(color = colors.onSurface)
                else -> MaterialTheme.typography.titleMediumEmphasized.copy(color = colors.onSurface, fontFamily = Fonts.brand)
            },
            colors,
            onCitation,
            label,
            links = !passage,
            uppercase = passage,
        )
        is Block.ListBlock -> Column {
            block.items.forEachIndexed { index, item ->
                if (index > 0) Spacer(Modifier.height(6.dp))
                Row {
                    BasicText(
                        if (block.ordered) "${block.start + index}." else "•",
                        style = style.copy(color = colors.onSurfaceVariant, textAlign = TextAlign.End),
                        modifier = Modifier.width(20.dp).alignByBaseline(),
                    )
                    Column(Modifier.padding(start = 8.dp).alignByBaseline()) {
                        Blocks(item, style, colors, onCitation, label, passage)
                    }
                }
            }
        }
        is Block.Quote -> {
            val line = colors.outlineVariant
            Column(
                Modifier
                    .drawBehind { drawRect(line, size = size.copy(width = 2.dp.toPx())) }
                    .padding(start = 16.dp),
            ) {
                Blocks(block.blocks, style.copy(color = colors.onSurfaceVariant), colors, onCitation, label, passage)
            }
        }
        is Block.CodeBlock -> Surface(Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium, color = colors.surfaceContainerHigh) {
            Box(Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 14.dp)) {
                BasicText(block.code, style = MaterialTheme.typography.bodyMedium.copy(color = colors.onSurface, fontFamily = Fonts.mono), softWrap = false)
            }
        }
        Block.Rule -> HorizontalDivider()
    }
}

@Composable
private fun InlineText(
    inlines: List<Inline>,
    style: TextStyle,
    colors: ColorScheme,
    onCitation: (Int) -> Unit,
    label: CitationLabel,
    links: Boolean,
    uppercase: Boolean = false,
) {
    val text = remember(inlines, colors, links, uppercase) {
        annotate(inlines, colors, links).let { if (uppercase) it.toUpperCase() else it }
    }
    val numbers = remember(inlines) { citations(inlines) }
    // Each chip is as wide as its number set in the badge's own type, plus the badge's padding and the 2dp and 1dp
    // margins beside it, so no digit wraps out of sight whatever the font or its scale.
    val measurer = rememberTextMeasurer()
    val density = LocalDensity.current
    val badge = CitationStyle
    val chips = numbers.associate { number ->
        val digits = measurer.measure(number.toString(), badge, maxLines = 1, softWrap = false).size.width
        val width = with(density) { (maxOf(digits.toDp() + BadgePadding * 2, BadgeMinWidth) + 3.dp).toSp() }
        "$CITATION_PREFIX$number" to InlineTextContent(
            Placeholder(width = width, height = 19.sp, PlaceholderVerticalAlign.TextCenter),
        ) { CitationChip(number, onCitation, label(number)) }
    }
    BasicText(text, style = style, inlineContent = chips)
}

/** A source's number in the text, as a Material badge in the secondary container, that opens the source. */
@Composable
private fun CitationChip(number: Int, onCitation: (Int) -> Unit, description: String) {
    val colors = MaterialTheme.colorScheme
    Box(Modifier.fillMaxSize().padding(start = 2.dp, end = 1.dp), contentAlignment = Alignment.Center) {
        Badge(
            Modifier
                .clip(CircleShape)
                .clickable { onCitation(number) }
                .semantics { contentDescription = description },
            containerColor = colors.secondaryContainer,
            contentColor = colors.onSecondaryContainer,
        ) {
            // Measured without a limit: some system fonts drop the last digit of text laid out to exactly fill its width.
            Text(number.toString(), style = CitationStyle, maxLines = 1, softWrap = false, modifier = Modifier.wrapContentWidth(unbounded = true))
        }
    }
}

/** A citation's number: Material's small label with figures of one width. */
private val CitationStyle: TextStyle @Composable get() = MaterialTheme.typography.labelSmall.copy(fontFeatureSettings = "tnum")

/** Material's badge with a number in it: its padding either side, and its narrowest. */
private val BadgePadding = 4.dp
private val BadgeMinWidth = 16.dp

private fun citations(inlines: List<Inline>): Set<Int> = buildSet {
    for (inline in inlines) {
        when (inline) {
            is Inline.Citation -> add(inline.number)
            is Inline.Emphasis -> addAll(citations(inline.children))
            is Inline.Strong -> addAll(citations(inline.children))
            is Inline.Link -> addAll(citations(inline.children))
            else -> Unit
        }
    }
}

private fun annotate(inlines: List<Inline>, colors: ColorScheme, links: Boolean): AnnotatedString = buildAnnotatedString {
    fun append(inlines: List<Inline>) {
        for ((index, inline) in inlines.withIndex()) {
            when (inline) {
                // A citation keeps to the line of the word before it, so it never starts a line on its own.
                is Inline.Text -> append(
                    if (inlines.getOrNull(index + 1) is Inline.Citation && inline.text.endsWith(' ')) inline.text.dropLast(1) + '\u00A0' else inline.text,
                )
                is Inline.Emphasis -> withStyle(SpanStyle(fontStyle = FontStyle.Italic)) { append(inline.children) }
                is Inline.Strong -> withStyle(SpanStyle(fontWeight = FontWeight.SemiBold)) { append(inline.children) }
                is Inline.Code -> withStyle(SpanStyle(fontFamily = Fonts.mono, fontSize = 0.8.em, background = colors.surfaceContainerHigh)) {
                    append(inline.code)
                }
                is Inline.Link -> if (!links) append(inline.children) else withLink(
                    LinkAnnotation.Url(
                        inline.destination,
                        TextLinkStyles(SpanStyle(color = colors.primary, textDecoration = TextDecoration.Underline)),
                    ),
                ) { append(inline.children) }
                is Inline.Citation -> appendInlineContent("$CITATION_PREFIX${inline.number}", "[${inline.number}]")
                Inline.LineBreak -> append("\n")
            }
        }
    }
    append(inlines)
}
