package io.github.rasagyavatsal.homeoremedica

import androidx.compose.foundation.layout.Column
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.text.TextLayoutResult
import io.github.rasagyavatsal.homeoremedica.answer.Block
import io.github.rasagyavatsal.homeoremedica.answer.Inline
import io.github.rasagyavatsal.homeoremedica.ui.Brand
import io.github.rasagyavatsal.homeoremedica.ui.FormField
import io.github.rasagyavatsal.homeoremedica.ui.MarkdownText
import io.github.rasagyavatsal.homeoremedica.ui.theme.Fonts
import io.github.rasagyavatsal.homeoremedica.ui.theme.HomeoRemedicaTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class TypographyTest {
    @get:Rule val compose = createComposeRule()

    @Test
    fun wordmarkControlsAndAnswersShareTheBodyFont() {
        compose.setContent {
            HomeoRemedicaTheme {
                Column {
                    Brand()
                    FormField("Email", "example", {}, ContentType.EmailAddress)
                    Button(onClick = {}) { Text("Continue") }
                    MarkdownText(
                        blocks = listOf(
                            Block.Heading(1, listOf(Inline.Text("Heading"))),
                            Block.Paragraph(listOf(Inline.Text("See "), Inline.Code("inline"))),
                            Block.CodeBlock("block"),
                        ),
                        onCitation = {},
                        citationLabel = { "" },
                    )
                }
            }
        }
        for (text in listOf("HomeoRemedica", "Email", "example", "Continue", "Heading", "See inline", "block")) {
            val results = mutableListOf<TextLayoutResult>()
            compose.onNodeWithText(text, useUnmergedTree = true)
                .performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(results) }
            val input = results.single().layoutInput
            assertEquals(text, Fonts.sans, input.style.fontFamily)
            for (span in input.text.spanStyles) {
                assertEquals(text, Fonts.sans, span.item.fontFamily ?: input.style.fontFamily)
            }
        }
    }
}
