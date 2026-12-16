package io.github.rasagyavatsal.homeoremedica.ui

import androidx.compose.ui.text.style.TextAlign
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.toShape
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberBottomSheetState
import androidx.compose.material3.SheetValue
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import io.github.rasagyavatsal.homeoremedica.answer.label
import io.github.rasagyavatsal.homeoremedica.answer.parsePassage
import io.github.rasagyavatsal.homeoremedica.api.Citation
import io.github.rasagyavatsal.homeoremedica.api.Rating
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.launch

/**
 * The passages an answer's [count] sources page through, open at [number]: the [numbers] it lists, or every one
 * when [number] is not among them, as from a chip in its text. Sources are numbered from 1.
 */
fun sourcePages(numbers: List<Int>, number: Int, count: Int): List<Int> =
    if (number in numbers) numbers else (1..count).toList()

/**
 * The passage behind one reference in an answer, in a panel beside the chat on wide screens; [number] is its
 * place in the answer, from 1, and [onSelect] moves through [pages]. Phones show [SourceSheet] instead.
 */
@Composable
fun SourcesPanel(
    source: Citation,
    number: Int,
    pages: List<Int>,
    onSelect: (Int) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
    rating: Rating? = null,
    /** Rates the passage; it cannot be rated without this. */
    onRate: ((Rating?) -> Unit)? = null,
) {
    val page = pages.indexOf(number)
    // A card of its own beside the chat, in the brightest container, so the passage stands apart.
    Surface(modifier, shape = MaterialTheme.shapes.extraLarge, color = MaterialTheme.colorScheme.surfaceContainerLow) {
        Column(Modifier.fillMaxHeight()) {
            SourceHeader(source, number, rating, onRate, Modifier.rise(source.id).padding(start = 16.dp, end = 4.dp, top = 12.dp, bottom = 12.dp)) {
                IconButton(onClose, shapes = IconButtonDefaults.shapes()) { Icon(Icons.Close, contentDescription = "Close source") }
            }
            HorizontalDivider()
            Passage(
                source,
                Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .then(if (pages.size > 1) Modifier else Modifier.navigationBarsPadding())
                    .rise(source.id)
                    .padding(start = 16.dp, end = 16.dp, top = 16.dp, bottom = 24.dp),
            )
            // A row of its own under the passage, so the header keeps its width for the source's name and book.
            if (pages.size > 1) {
                HorizontalDivider()
                Row(
                    Modifier.fillMaxWidth().navigationBarsPadding().padding(horizontal = 4.dp, vertical = 4.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    FilledTonalIconButton({ pages.getOrNull(page - 1)?.let(onSelect) }, shapes = IconButtonDefaults.shapes(), enabled = page > 0) {
                        Icon(Icons.ArrowLeft, contentDescription = "Previous source")
                    }
                    PageCount(pages.size, page, Modifier.weight(1f))
                    FilledTonalIconButton({ pages.getOrNull(page + 1)?.let(onSelect) }, shapes = IconButtonDefaults.shapes(), enabled = page in 0 until pages.lastIndex) {
                        Icon(Icons.ArrowRight, contentDescription = "Next source")
                    }
                }
            }
        }
    }
}

/**
 * An answer's passages in a modal bottom sheet over the chat, open at the one numbered [number]; it opens half
 * way and drags up to full height, and swiping sideways moves between the [numbers] the answer lists, which
 * [onSelect] follows. Sources are numbered from 1.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SourceSheet(
    sources: List<Citation>,
    numbers: List<Int>,
    number: Int,
    onSelect: (Int) -> Unit,
    onClose: () -> Unit,
    rating: (Int) -> Rating?,
    /** Rates a passage; they cannot be rated without this. */
    onRate: ((Int, Rating?) -> Unit)?,
) {
    // A number the answer does not list, from a chip in its text, pages through all of them instead.
    val pages = remember(numbers, sources.size) { sourcePages(numbers, number, sources.size) }
    val pager = rememberPagerState(pages.indexOf(number).coerceAtLeast(0)) { pages.size }
    val select by rememberUpdatedState(onSelect)
    val haptics = LocalHapticFeedback.current
    LaunchedEffect(pager, pages) {
        snapshotFlow { pager.settledPage }.drop(1).collect { page -> pages.getOrNull(page)?.let(select) }
    }
    // A tick as each passage settles under the finger.
    LaunchedEffect(pager) {
        snapshotFlow { pager.currentPage }.drop(1).collect { haptics.performHapticFeedback(HapticFeedbackType.SegmentFrequentTick) }
    }
    val sheet = rememberBottomSheetState(SheetValue.Hidden)
    val scope = rememberCoroutineScope()
    val close = { scope.launch { sheet.hide() }.invokeOnCompletion { onClose() } }
    ModalBottomSheet(onClose, sheetState = sheet, modifier = Modifier.semantics { paneTitle = "Source" }) {
        BarsFollowTheme()
        Box(Modifier.fillMaxWidth().padding(horizontal = 8.dp)) {
            if (pages.size > 1) PageCount(pages.size, { pager.currentPage }, Modifier.align(Alignment.Center))
            IconButton({ close() }, shapes = IconButtonDefaults.shapes(), modifier = Modifier.align(Alignment.CenterEnd)) { Icon(Icons.Close, contentDescription = "Close source") }
        }
        HorizontalPager(pager, Modifier.fillMaxSize(), beyondViewportPageCount = 1, overscrollEffect = null, key = { pages[it] }) { page ->
            val shown = pages[page]
            val source = sources[shown - 1]
            Column(Modifier.fillMaxSize()) {
                SourceHeader(
                    source,
                    shown,
                    rating(shown),
                    onRate?.let { rate -> { choice: Rating? -> rate(shown, choice) } },
                    Modifier.padding(start = 24.dp, end = 12.dp, top = 0.dp, bottom = 12.dp),
                )
                HorizontalDivider()
                Passage(
                    source,
                    Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .navigationBarsPadding()
                        .padding(start = 24.dp, end = 24.dp, top = 16.dp, bottom = 24.dp),
                )
            }
        }
    }
}

/** Which of [count] pages shows, as text: Material has no page indicator. */
@Composable
private fun PageCount(count: Int, current: Int, modifier: Modifier = Modifier) {
    PageCount(count, { current }, modifier)
}

@Composable
private fun PageCount(count: Int, current: () -> Int, modifier: Modifier = Modifier) {
    Text(
        "${current() + 1} of $count",
        style = MaterialTheme.typography.labelLarge.copy(fontFeatureSettings = "tnum"),
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
        modifier = modifier,
    )
}

/** The passage's number, remedy or section, and book, then its rating and [trailing]. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun SourceHeader(
    source: Citation,
    number: Int,
    rating: Rating?,
    onRate: ((Rating?) -> Unit)?,
    modifier: Modifier,
    trailing: @Composable () -> Unit = {},
) {
    val colors = MaterialTheme.colorScheme
    // A narrow panel, such as a phone's in landscape, puts the thumbs under the book, so its name keeps its words whole.
    BoxWithConstraints(modifier.fillMaxWidth()) {
        val stacked = maxWidth < 280.dp
        val rate = @Composable { modifier: Modifier ->
            if (onRate != null) RatingButtons(rating, onRate, "Rate this passage", "Relevant", "Not relevant", modifier)
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
            // The passage's number in a four-sided cookie from Material's shape library.
            Surface(
                Modifier.padding(top = 4.dp).size(36.dp),
                shape = MaterialShapes.Cookie4Sided.toShape(),
                color = colors.primary,
                contentColor = colors.onPrimary,
            ) {
                Box(contentAlignment = Alignment.Center) { Text(number.toString(), style = MaterialTheme.typography.titleMediumEmphasized) }
            }
            Column(Modifier.weight(1f).padding(top = 8.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(source.label, style = MaterialTheme.typography.titleLargeEmphasized, modifier = Modifier.semantics { heading() })
                Text(
                    if (source.remedyName != null && source.sectionTitle.isNotEmpty()) "${source.bookTitle} · ${source.sectionTitle}" else source.bookTitle,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.onSurfaceVariant,
                )
                // Lines the first thumb's icon up with the text above, inside its button's touch target.
                if (stacked) rate(Modifier.offset(x = (-12).dp))
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (!stacked) rate(Modifier)
                trailing()
            }
        }
    }
}

@Composable
private fun Passage(source: Citation, modifier: Modifier) {
    val passage = remember(source.text) { parsePassage(source.text) }
    Box(modifier) {
        SelectionContainer { PassageText(passage) }
    }
}
