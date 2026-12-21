package io.github.rasagyavatsal.homeoremedica.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.BasicText
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import io.github.rasagyavatsal.homeoremedica.answer.Block
import io.github.rasagyavatsal.homeoremedica.answer.Inline
import io.github.rasagyavatsal.homeoremedica.answer.TableAlign
import io.github.rasagyavatsal.homeoremedica.answer.TableCell
import io.github.rasagyavatsal.homeoremedica.ui.theme.Fonts

// Renders a parsed answer in Material's type scale.

@Composable
fun MarkdownText(
    blocks: List<Block>,
    modifier: Modifier = Modifier,
) {
    val colors = MaterialTheme.colorScheme
    val body = MaterialTheme.typography.bodyLarge.copy(color = colors.onSurface, fontFamily = Fonts.brand)
    Column(modifier) {
        Blocks(blocks, body, colors)
    }
}

@Composable
private fun Blocks(
    blocks: List<Block>,
    style: TextStyle,
    colors: ColorScheme,
) {
    blocks.forEachIndexed { index, block ->
        if (index > 0) {
            val previous = blocks[index - 1]
            Spacer(
                Modifier.height(
                    when {
                        block is Block.Heading -> 28.dp
                        previous is Block.Heading -> 10.dp
                        block is Block.Rule || previous is Block.Rule -> 18.dp
                        block is Block.Table || previous is Block.Table -> 18.dp
                        block is Block.Quote || previous is Block.Quote -> 20.dp
                        else -> 16.dp
                    },
                ),
            )
        }
        BlockView(block, style, colors)
    }
}

@Composable
private fun BlockView(
    block: Block,
    style: TextStyle,
    colors: ColorScheme,
) {
    when (block) {
        is Block.Paragraph -> InlineText(block.inlines, style, colors)
        is Block.Heading -> InlineText(
            block.inlines,
            if (block.level == 1) {
                MaterialTheme.typography.titleLargeEmphasized.copy(color = colors.onSurface)
            } else {
                MaterialTheme.typography.titleMediumEmphasized.copy(color = colors.onSurface, fontFamily = Fonts.brand)
            },
            colors,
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
                        Blocks(item, style, colors)
                    }
                }
            }
        }
        is Block.Table -> TableView(block, colors)
        is Block.Quote -> {
            val line = colors.outlineVariant
            Column(
                Modifier
                    .drawBehind { drawRect(line, size = size.copy(width = 2.dp.toPx())) }
                    .padding(start = 16.dp),
            ) {
                Blocks(block.blocks, style.copy(color = colors.onSurfaceVariant), colors)
            }
        }
        is Block.CodeBlock -> Surface(Modifier.fillMaxWidth(), shape = MaterialTheme.shapes.medium, color = colors.surfaceContainerHigh) {
            Box(Modifier.horizontalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 14.dp)) {
                BasicText(block.code, style = MaterialTheme.typography.bodyMedium.copy(color = colors.onSurface), softWrap = false)
            }
        }
        Block.Rule -> HorizontalDivider(color = colors.outlineVariant.copy(alpha = 0.45f))
    }
}

private class TableLayoutMetrics(var rowHeights: IntArray = IntArray(0))

@Composable
private fun TableView(table: Block.Table, colors: ColorScheme) {
    val allRows = remember(table) {
        buildList {
            if (table.headers.isNotEmpty()) add(table.headers)
            addAll(table.rows)
        }
    }
    val colCount = allRows.maxOfOrNull { it.size } ?: 0
    if (colCount == 0) return
    val hasHeader = table.headers.isNotEmpty()
    val headerStyle = MaterialTheme.typography.labelLargeEmphasized.copy(color = colors.onSurface, fontFamily = Fonts.brand)
    val cellStyle = MaterialTheme.typography.bodyMedium.copy(color = colors.onSurface, fontFamily = Fonts.brand)
    val dividerColor = colors.outlineVariant.copy(alpha = 0.5f)
    val headerBg = colors.surfaceContainerHigh
    val rowBg = colors.surfaceContainerLow
    val metrics = remember(table) { TableLayoutMetrics() }

    Surface(
        Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        color = rowBg,
        border = BorderStroke(1.dp, colors.outlineVariant.copy(alpha = 0.6f)),
    ) {
        BoxWithConstraints(Modifier.fillMaxWidth()) {
            val minTableWidth = maxWidth
            Box(Modifier.horizontalScroll(rememberScrollState())) {
                Layout(
                    modifier = Modifier.drawBehind {
                        val heights = metrics.rowHeights
                        if (heights.isEmpty()) return@drawBehind
                        val strokePx = 1.dp.toPx()
                        var y = 0f
                        heights.forEachIndexed { rowIndex, h ->
                            val height = h.toFloat()
                            if (hasHeader && rowIndex == 0) {
                                drawRect(
                                    color = headerBg,
                                    topLeft = androidx.compose.ui.geometry.Offset.Zero,
                                    size = androidx.compose.ui.geometry.Size(size.width, height),
                                )
                            }
                            if (rowIndex > 0) {
                                drawLine(
                                    color = dividerColor,
                                    start = androidx.compose.ui.geometry.Offset(0f, y),
                                    end = androidx.compose.ui.geometry.Offset(size.width, y),
                                    strokeWidth = strokePx,
                                )
                            }
                            y += height
                        }
                    },
                    content = {
                        allRows.forEachIndexed { rowIndex, row ->
                            val isHeader = hasHeader && rowIndex == 0
                            for (colIndex in 0 until colCount) {
                                val cell = row.getOrNull(colIndex) ?: TableCell(emptyList())
                                val textAlign = when (cell.align) {
                                    TableAlign.Center -> TextAlign.Center
                                    TableAlign.End -> TextAlign.End
                                    TableAlign.Start -> TextAlign.Start
                                }
                                Box(Modifier.padding(horizontal = 12.dp, vertical = 10.dp)) {
                                    InlineText(
                                        cell.inlines,
                                        (if (isHeader) headerStyle else cellStyle).copy(textAlign = textAlign),
                                        colors,
                                        modifier = Modifier.fillMaxWidth(),
                                    )
                                }
                            }
                        }
                    },
                ) { measurables, _ ->
                    val minColPx = 96.dp.roundToPx()
                    val maxColPx = 220.dp.roundToPx()
                    val minTablePx = minTableWidth.roundToPx()
                    val rowCount = allRows.size

                    val colWidths = IntArray(colCount) { col ->
                        var width = minColPx
                        for (row in 0 until rowCount) {
                            val natural = measurables[row * colCount + col].maxIntrinsicWidth(Constraints.Infinity)
                            if (natural > width) width = natural
                        }
                        width.coerceAtMost(maxColPx)
                    }
                    // Expand columns proportionally to fill the card width when a table has fewer/narrower columns.
                    val naturalTotal = colWidths.sum()
                    if (naturalTotal < minTablePx) {
                        var remaining = minTablePx - naturalTotal
                        for (col in 0 until colCount) {
                            val share = if (col == colCount - 1) remaining else (minTablePx - naturalTotal) / colCount
                            colWidths[col] += share
                            remaining -= share
                        }
                    }
                    val rowHeights = IntArray(rowCount)
                    val placeables = Array(measurables.size) { index ->
                        val row = index / colCount
                        val col = index % colCount
                        val p = measurables[index].measure(Constraints(minWidth = colWidths[col], maxWidth = colWidths[col]))
                        if (p.height > rowHeights[row]) rowHeights[row] = p.height
                        p
                    }
                    metrics.rowHeights = rowHeights
                    val totalWidth = colWidths.sum()
                    val totalHeight = rowHeights.sum()
                    layout(totalWidth, totalHeight) {
                        var y = 0
                        for (row in 0 until rowCount) {
                            var x = 0
                            for (col in 0 until colCount) {
                                placeables[row * colCount + col].placeRelative(x, y)
                                x += colWidths[col]
                            }
                            y += rowHeights[row]
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun InlineText(
    inlines: List<Inline>,
    style: TextStyle,
    colors: ColorScheme,
    modifier: Modifier = Modifier,
) {
    val text = remember(inlines, colors) { annotate(inlines, colors) }
    BasicText(text, modifier = modifier, style = style)
}

private fun annotate(inlines: List<Inline>, colors: ColorScheme): AnnotatedString = buildAnnotatedString {
    fun append(inlines: List<Inline>) {
        for (inline in inlines) {
            when (inline) {
                is Inline.Text -> append(inline.text)
                is Inline.Emphasis -> withStyle(SpanStyle(fontWeight = FontWeight.Medium)) { append(inline.children) }
                is Inline.Strong -> withStyle(SpanStyle(fontWeight = FontWeight.SemiBold)) { append(inline.children) }
                is Inline.Code -> withStyle(SpanStyle(fontSize = 0.8.em, background = colors.surfaceContainerHigh)) {
                    append(inline.code)
                }
                is Inline.Link -> withLink(
                    LinkAnnotation.Url(
                        inline.destination,
                        TextLinkStyles(SpanStyle(color = colors.primary, textDecoration = TextDecoration.Underline)),
                    ),
                ) { append(inline.children) }
                is Inline.Citation -> append("[${inline.number}]")
                Inline.LineBreak -> append("\n")
            }
        }
    }
    append(inlines)
}
