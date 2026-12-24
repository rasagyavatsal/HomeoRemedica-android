package io.github.rasagyavatsal.homeoremedica.ui

import io.github.rasagyavatsal.homeoremedica.ui.theme.themeFade
import androidx.compose.ui.input.nestedscroll.nestedScroll
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.LargeFlexibleTopAppBar
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp

// The privacy policy and terms of use, as the web app shows them.

enum class LegalPageName(val title: String) {
    Privacy("Privacy Policy"),
    Terms("Terms of Use"),
}

/** Opens a legal page over the app, from the practitioner notice or the account menu. */
val LocalOpenLegal = compositionLocalOf<(LegalPageName) -> Unit> { {} }

private const val EFFECTIVE = "24 December 2026"
private const val CONTACT = "rasagyavatsal16@gmail.com"

/** One block of a legal page. */
private sealed interface Section {
    data class Heading(val text: String) : Section
    data class Paragraph(val text: Text) : Section
    data class Bullets(val items: List<Text>) : Section
}

/** A run of text that may hold bold leads, the contact address and links to the other page. */
private class Text(val build: AnnotatedString.Builder.(Links) -> Unit)

private class Links(val colors: ColorScheme, val open: (LegalPageName) -> Unit)

private fun AnnotatedString.Builder.bold(text: String) = withStyle(SpanStyle(fontWeight = FontWeight.SemiBold)) { append(text) }

private fun AnnotatedString.Builder.mail(links: Links) = withLink(
    LinkAnnotation.Url("mailto:$CONTACT", TextLinkStyles(SpanStyle(color = links.colors.primary, textDecoration = TextDecoration.Underline))),
) { append(CONTACT) }

private fun AnnotatedString.Builder.page(links: Links, page: LegalPageName) = withLink(
    LinkAnnotation.Clickable(
        page.name,
        TextLinkStyles(SpanStyle(color = links.colors.primary, textDecoration = TextDecoration.Underline)),
    ) { links.open(page) },
) { append(page.title) }

private fun p(text: String) = Section.Paragraph(Text { append(text) })

private fun p(build: AnnotatedString.Builder.(Links) -> Unit) = Section.Paragraph(Text(build))

private fun h(text: String) = Section.Heading(text)

private fun ul(vararg items: AnnotatedString.Builder.(Links) -> Unit) = Section.Bullets(items.map(::Text))

/** A bullet that starts with a bold lead. */
private fun lead(lead: String, rest: String): AnnotatedString.Builder.(Links) -> Unit = {
    bold(lead)
    append(" $rest")
}

private fun plain(text: String): AnnotatedString.Builder.(Links) -> Unit = { append(text) }

private val Privacy = listOf(
    h("Who we are"),
    p {
        append("HomeoRemedica is operated by Rasagya Vatsal, Mandi, Himachal Pradesh, India. Write to ")
        mail(it)
        append(" about this policy or your data. The same address reaches our grievance officer.")
    },
    h("What we collect"),
    ul(
        lead(
            "Account.",
            "Your email address and how you sign in: a password, or the name and email Google shares when you continue with " +
                "Google. Firebase Authentication holds these; we never see your password.",
        ),
        lead(
            "Chats.",
            "Your questions and the answers are saved to your account, or to an anonymous session on our servers when you use " +
                "the app without signing in. If you sign in later, your anonymous session moves into your account.",
        ),
        lead(
            "Ratings.",
            "When you rate an answer, we keep the question, the answer, your rating, the reasons you chose and any comment.",
        ),
        lead(
            "Billing.",
            "If you subscribe on our website, we store your subscription status, Dodo Payments customer and subscription IDs, " +
                "billing period dates, and monthly Fast and Deep question counts. We never receive or store your card or UPI details.",
        ),
        lead("Technical.", "Your IP address, held briefly in memory to enforce rate limits and never saved."),
    ),
    p(
        "The app also stores on your device your theme, that you have seen the reference notice, the open chat and your " +
            "sign-in session. We use no advertising, analytics or tracking cookies, and we do not sell data.",
    ),
    h("How we use it"),
    p(
        "To answer your questions, keep your chats on every device you sign in on, prevent abuse, and improve answers using " +
            "your ratings.",
    ),
    h("Who processes it"),
    ul(
        lead(
            "Google Cloud and Firebase",
            "host the service and HomeoLM-1 memory model, sign you in and store accounts, chats and ratings.",
        ),
        lead("OpenRouter", "receives each question, recent conversation context, and retrieved historical notes to prepare the answer."),
        lead("Dodo Payments", "processes web subscription payments, taxes, invoices and billing portal sessions as Merchant of Record."),
    ),
    p("These providers may process data outside India under their own terms."),
    h("Personal health information"),
    p(
        "Do not enter personal or private health information, such as names, contact details, ID numbers, or medical records. " +
            "If you do, you are responsible for having a lawful basis to share it.",
    ),
    h("How long we keep it"),
    p(
        "Until you delete it. Deleting a chat removes it. Deleting all chats removes your chats and ratings. Deleting your " +
            "account removes your chats, your ratings and your sign-in.",
    ),
    h("Your rights"),
    p {
        append("You can ask to see, correct or erase your data, withdraw consent, or raise a grievance by writing to ")
        mail(it)
        append(". We respond within 30 days. You may also complain to the Data Protection Board of India.")
    },
    h("Changes"),
    p("We will update the effective date above and tell you in the app about significant changes."),
)

private val Terms = listOf(
    p {
        append("HomeoRemedica is operated by Rasagya Vatsal, Mandi, Himachal Pradesh, India. By using it you agree to these terms and to the ")
        page(it, LegalPageName.Privacy)
        append(".")
    },
    h("Who may use it"),
    p(
        "HomeoRemedica is an educational reference tool for readers aged 18 or over who want to explore classical homeopathic " +
            "literature. It is not intended for medical use or self-treatment.",
    ),
    h("Not medical advice"),
    p(
        "HomeoRemedica is a historical book reference only and does not provide medical advice, diagnosis, or treatment. " +
            "Answers are generated by AI (HomeoLM-1) from public-domain historical texts by Allen, Boenninghausen, Boericke, " +
            "Boger and Kent. They can be incomplete or wrong, and the texts reflect the knowledge of their time. Always " +
            "consult a qualified healthcare professional for any health or medical concern.",
    ),
    h("Your account"),
    p("Keep your sign-in secure. You are responsible for what happens on your account."),
    h("Acceptable use"),
    ul(
        plain("Do not enter personal or private health information that identifies any person."),
        plain("Do not use the service for anything unlawful."),
        plain("Do not scrape it, query it in bulk by automated means, or try to get around its rate limits."),
        plain("Do not try to disrupt, probe or gain unauthorised access to it."),
    ),
    h("Content"),
    p(
        "The source texts are in the public domain. The app, its code and how it arranges the texts belong to Rasagya " +
            "Vatsal. You may use the answers for personal study, research, or reference.",
    ),
    h("Plans and billing"),
    p(
        "HomeoRemedica offers a Free plan (15 Fast questions and 2 Deep analyses per calendar month) and a Pro monthly subscription " +
            "at ₹999 per month (unlimited fair-use Fast questions and 60 Deep analyses per billing period). Paid subscriptions are " +
            "purchased and managed on our website through Dodo Payments, which acts as Merchant of Record and handles taxes, invoices " +
            "and payment processing.",
    ),
    p {
        append(
            "Subscriptions renew automatically each billing period unless cancelled before renewal through the billing portal on our website. " +
                "When you cancel, access continues until the end of the current paid period. Deleting your account removes your saved chats and " +
                "account data; cancel any active subscription on our website first so it does not renew. For billing or refund questions, contact ",
        )
        mail(it)
        append(".")
    },
    h("Availability"),
    p(
        "The service is provided as is, without any guarantee that it will be available, accurate or fit for a " +
            "particular purpose. We may change, limit or end it at any time.",
    ),
    h("Suspension"),
    p("We may suspend or delete accounts that break these terms."),
    h("Liability"),
    p(
        "To the fullest extent the law allows, HomeoRemedica and its operator are not liable for any loss or damage arising " +
            "from your use of the service, including decisions made on the basis of its answers.",
    ),
    h("Governing law"),
    p("These terms are governed by the laws of India. Courts in Mandi, Himachal Pradesh have exclusive jurisdiction."),
    h("Changes"),
    p(
        "We will update the effective date above when these terms change. Using the service after a change means you accept " +
            "the new terms.",
    ),
    h("Contact"),
    p { mail(it) },
)

/** A legal page over the app, in a full-screen dialog; [onOpen] shows the other one from a link in its text and [onClose] returns to the app. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LegalPage(page: LegalPageName, onOpen: (LegalPageName) -> Unit, onClose: () -> Unit) {
    // A full-screen dialog, so it opens over whatever opened it: the chats rail, the sign-in page or a notice.
    FullScreenDialog(onClose) { close ->
        BarsFollowTheme()
        val colors = MaterialTheme.colorScheme
        val links = Links(colors, onOpen)
        val scroll = key(page) { rememberScrollState() }
        LaunchedEffect(page) { scroll.scrollTo(0) }

        val compact = LocalCompact.current
        val type = MaterialTheme.typography
        val bar = TopAppBarDefaults.exitUntilCollapsedScrollBehavior()
        Scaffold(
            modifier = Modifier.themeFade(colors.surface).nestedScroll(bar.nestedScrollConnection),
            topBar = {
                // A large flexible bar names the page, so the page does not repeat it, and collapses as it scrolls;
                // phones choose the theme in the account sheet.
                LargeFlexibleTopAppBar(
                    title = { Text(page.title, modifier = Modifier.semantics { heading() }) },
                    subtitle = { Text("Effective $EFFECTIVE") },
                    scrollBehavior = bar,
                    navigationIcon = { IconButton(close, shapes = IconButtonDefaults.shapes()) { Icon(Icons.ArrowLeft, contentDescription = "Back to HomeoRemedica") } },
                    actions = { if (!compact) ThemeToggle() },
                )
            },
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
        ) { padding ->
            Box(Modifier.padding(padding).fillMaxSize().verticalScroll(scroll), contentAlignment = Alignment.TopCenter) {
                Column(
                    Modifier
                        .widthIn(max = 736.dp)
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(horizontal = if (compact) 16.dp else 24.dp),
                ) {
                    val body = type.bodyLarge.copy(color = colors.onSurface)
                    SelectionContainer {
                        Column(Modifier.padding(top = 8.dp, bottom = 48.dp)) {
                            for (section in if (page == LegalPageName.Privacy) Privacy else Terms) {
                                when (section) {
                                    is Section.Heading -> Text(
                                        section.text,
                                        style = type.titleMediumEmphasized,
                                        color = colors.onSurface,
                                        modifier = Modifier.padding(top = 28.dp).semantics { heading() },
                                    )
                                    is Section.Paragraph -> Text(
                                        buildAnnotatedString { section.text.build(this, links) },
                                        style = body,
                                        modifier = Modifier.padding(top = 12.dp),
                                    )
                                    is Section.Bullets -> Column(Modifier.padding(top = 12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                        for (item in section.items) {
                                            Row {
                                                Text("•", style = body, modifier = Modifier.padding(start = 8.dp).widthIn(min = 16.dp))
                                                Text(buildAnnotatedString { item.build(this, links) }, style = body)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
