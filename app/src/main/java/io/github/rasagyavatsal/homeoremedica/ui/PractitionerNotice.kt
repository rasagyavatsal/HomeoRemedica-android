package io.github.rasagyavatsal.homeoremedica.ui

import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Button
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.dp

/** Historical reference disclaimer, shown until the device has acknowledged it; any way of closing it acknowledges it. */
@Composable
fun PractitionerNotice(onAcknowledge: () -> Unit) {
    val openLegal = LocalOpenLegal.current
    val link = TextLinkStyles(SpanStyle(color = MaterialTheme.colorScheme.primary, textDecoration = TextDecoration.Underline))
    AlertDialog(
        onDismissRequest = onAcknowledge,
        title = { Text("Historical reference only", style = MaterialTheme.typography.headlineSmallEmphasized) },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Text("HomeoRemedica is a reference tool for classical homeopathic texts. It is not intended for self-treatment or medical advice.")
                Text(
                    "Do not enter personal details, such as names, contact details, ID numbers or anything else that " +
                        "identifies anyone. Ask questions in general terms.",
                )
                Text(
                    buildAnnotatedString {
                        append("By using HomeoRemedica, you agree to the ")
                        for ((index, page) in listOf(LegalPageName.Terms, LegalPageName.Privacy).withIndex()) {
                            if (index > 0) append(" and ")
                            withLink(LinkAnnotation.Clickable(page.name, link) { openLegal(page) }) { append(page.title) }
                        }
                        append(".")
                    },
                )
            }
        },
        confirmButton = { Button(onAcknowledge, shapes = ButtonDefaults.shapes()) { Text("I understand") } },
    )
}
