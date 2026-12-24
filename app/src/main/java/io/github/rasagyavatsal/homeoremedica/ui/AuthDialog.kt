package io.github.rasagyavatsal.homeoremedica.ui

import androidx.graphics.shapes.toPath
import androidx.graphics.shapes.RoundedPolygon
import androidx.graphics.shapes.Morph
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.asComposePath
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.runtime.remember
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.material3.MaterialShapes
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.foundation.layout.Box
import androidx.compose.animation.togetherWith
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.scaleOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.fadeIn
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.SizeTransform
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.autofill.ContentType
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.text.LinkAnnotation
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.TextLinkStyles
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.withLink
import androidx.compose.ui.unit.dp
import io.github.rasagyavatsal.homeoremedica.account.AuthClient
import io.github.rasagyavatsal.homeoremedica.account.AuthException
import io.github.rasagyavatsal.homeoremedica.account.authFormError
import kotlinx.coroutines.launch

// Signing in, creating an account and resetting a password: a full-screen dialog on phones.

/** Material's medium button height, for the page's main actions. */
private val MediumButton = ButtonDefaults.MediumContainerHeight

private enum class Mode(val title: String, val lead: String) {
    SignIn("Sign in", "Sign in with Google or a verified email address to ask questions and sync your chats."),
    SignUp("Create an account", "Create an account to ask questions and sync your chats."),
    Reset("Reset your password", "We’ll email you a link to choose a new one."),
}

@Composable
fun AuthDialog(auth: AuthClient, onClose: (() -> Unit)? = null, notice: String? = null) {
    val context = LocalContext.current
    val focus = LocalFocusManager.current
    val scope = rememberCoroutineScope()
    var mode by rememberSaveable { mutableStateOf(Mode.SignIn) }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var error by rememberSaveable { mutableStateOf<String?>(null) }
    var sent by rememberSaveable { mutableStateOf(false) }
    var working by rememberSaveable { mutableStateOf(false) }

    fun attempt(action: suspend () -> Unit, after: (() -> Unit)? = onClose) {
        if (working) return
        working = true
        error = null
        scope.launch {
            try {
                action()
                after?.invoke()
            } catch (failure: AuthException) {
                error = failure.message
            } finally {
                working = false
            }
        }
    }

    fun submit() {
        val address = email.trim()
        val invalid = authFormError(address, password.takeUnless { mode == Mode.Reset }, signingUp = mode == Mode.SignUp)
        if (invalid != null) {
            error = invalid
            return
        }
        focus.clearFocus()
        when (mode) {
            Mode.Reset -> attempt({ auth.resetPassword(address) }) { sent = true }
            Mode.SignUp -> attempt({ auth.signUp(address, password) })
            Mode.SignIn -> attempt({ auth.signIn(address, password) })
        }
    }

    fun switchTo(next: Mode) {
        mode = next
        error = null
        sent = false
    }

    TaskPage(mode.title, onClose, header = { AuthHeader(mode) }) {
        val motion = MaterialTheme.motionScheme
        val expand = expandVertically(motion.defaultSpatialSpec()) + fadeIn(motion.defaultEffectsSpec())
        val shrink = shrinkVertically(motion.fastSpatialSpec()) + fadeOut(motion.fastEffectsSpec())
        AnimatedVisibility(notice != null && error == null && !sent, enter = expand, exit = shrink) {
            FormMessage(notice.orEmpty(), success = true)
        }
        AnimatedVisibility(mode != Mode.Reset && auth.google, enter = expand, exit = shrink) {
            Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
                OutlinedButton(
                    { attempt({ auth.signInWithGoogle(context) }) },
                    shapes = ButtonDefaults.shapesFor(MediumButton),
                    modifier = Modifier.fillMaxWidth().heightIn(min = MediumButton),
                    enabled = !working,
                    contentPadding = ButtonDefaults.contentPaddingFor(MediumButton),
                ) {
                    // Google's mark keeps its own colours.
                    Icon(Icons.Google, contentDescription = null, tint = Color.Unspecified, modifier = Modifier.size(ButtonDefaults.iconSizeFor(MediumButton)))
                    Text(
                        "Continue with Google",
                        style = ButtonDefaults.textStyleFor(MediumButton),
                        modifier = Modifier.padding(start = ButtonDefaults.iconSpacingFor(MediumButton)),
                    )
                }
                LabelledDivider("or with email")
            }
        }

        Column(
            Modifier.animateContentSize(motion.defaultSpatialSpec()),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            FormField(
                "Email",
                email,
                { email = it },
                ContentType.EmailAddress,
                keyboardType = KeyboardType.Email,
                imeAction = if (mode == Mode.Reset) ImeAction.Send else ImeAction.Next,
                onAction = { if (mode == Mode.Reset) submit() else focus.moveFocus(FocusDirection.Down) },
            )
            AnimatedVisibility(mode != Mode.Reset, enter = expand, exit = shrink) {
                FormField(
                    "Password",
                    password,
                    { password = it },
                    if (mode == Mode.SignUp) ContentType.NewPassword else ContentType.Password,
                    keyboardType = KeyboardType.Password,
                    password = true,
                    imeAction = ImeAction.Done,
                    onAction = ::submit,
                )
            }
            var shownError by remember { mutableStateOf("") }
            if (error != null) shownError = error.orEmpty()
            AnimatedVisibility(error != null, enter = expand, exit = shrink) { FormMessage(shownError) }
            AnimatedVisibility(sent, enter = expand, exit = shrink) {
                FormMessage("If an account uses ${email.trim()}, a reset link is on its way.", success = true)
            }
            // The page's main action: a medium button whose round shape squares off as it is pressed.
            Button(
                ::submit,
                shapes = ButtonDefaults.shapesFor(MediumButton),
                modifier = Modifier.fillMaxWidth().heightIn(min = MediumButton),
                enabled = !working,
                contentPadding = ButtonDefaults.contentPaddingFor(MediumButton),
            ) {
                Text(if (mode == Mode.Reset) "Send reset link" else mode.title, style = ButtonDefaults.textStyleFor(MediumButton))
            }
        }

        AnimatedContent(
            mode,
            transitionSpec = { fadeIn(motion.defaultEffectsSpec()) togetherWith fadeOut(motion.fastEffectsSpec()) },
            label = "links",
        ) { shown -> AuthLinks(shown, ::switchTo) }

        AnimatedVisibility(mode != Mode.Reset, enter = expand, exit = shrink) { LegalNote() }
    }
}

/** Mandatory full-screen gate shown for email/password accounts until the email address is verified. */
@Composable
fun VerifyEmailScreen(
    email: String?,
    onCheckVerification: suspend () -> Boolean,
    onResendVerification: suspend () -> Unit,
    onSignOut: () -> Unit,
    onDeleteAccount: () -> Unit,
) {
    val scope = rememberCoroutineScope()
    var working by rememberSaveable { mutableStateOf(false) }
    var status by rememberSaveable { mutableStateOf<String?>(null) }
    var error by rememberSaveable { mutableStateOf<String?>(null) }

    fun runAction(block: suspend () -> Unit) {
        if (working) return
        working = true
        error = null
        status = null
        scope.launch {
            try {
                block()
            } catch (failure: AuthException) {
                error = failure.message ?: "Please try again."
            } finally {
                working = false
            }
        }
    }

    val compact = LocalCompact.current
    TaskPage(
        title = "Verify your email",
        onClose = null,
        header = {
            Column(verticalArrangement = Arrangement.spacedBy(if (compact) 24.dp else 16.dp)) {
                AuthEmblem(Mode.Reset, if (compact) 96.dp else 64.dp)
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "Verify your email",
                        style = if (compact) MaterialTheme.typography.displaySmallEmphasized else MaterialTheme.typography.headlineMediumEmphasized,
                        modifier = Modifier.semantics { heading() },
                    )
                    Text(
                        "We sent a verification link to ${email ?: "your email address"}. Open the link to ask questions and sync your chats.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        },
    ) {
        val motion = MaterialTheme.motionScheme
        val expand = expandVertically(motion.defaultSpatialSpec()) + fadeIn(motion.defaultEffectsSpec())
        val shrink = shrinkVertically(motion.fastSpatialSpec()) + fadeOut(motion.fastEffectsSpec())
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            var shownError by remember { mutableStateOf("") }
            if (error != null) shownError = error.orEmpty()
            AnimatedVisibility(error != null, enter = expand, exit = shrink) { FormMessage(shownError) }
            var shownStatus by remember { mutableStateOf("") }
            if (status != null) shownStatus = status.orEmpty()
            AnimatedVisibility(status != null, enter = expand, exit = shrink) { FormMessage(shownStatus, success = true) }

            Button(
                onClick = {
                    runAction {
                        val verified = onCheckVerification()
                        if (!verified) {
                            status = "Your email address is not verified yet. Open the link in your inbox and try again."
                        }
                    }
                },
                shapes = ButtonDefaults.shapesFor(MediumButton),
                modifier = Modifier.fillMaxWidth().heightIn(min = MediumButton),
                enabled = !working,
                contentPadding = ButtonDefaults.contentPaddingFor(MediumButton),
            ) {
                Text("I verified my email", style = ButtonDefaults.textStyleFor(MediumButton))
            }

            OutlinedButton(
                onClick = {
                    runAction {
                        onResendVerification()
                        status = "A new verification link was sent to ${email ?: "your email address"}."
                    }
                },
                shapes = ButtonDefaults.shapesFor(MediumButton),
                modifier = Modifier.fillMaxWidth().heightIn(min = MediumButton),
                enabled = !working,
                contentPadding = ButtonDefaults.contentPaddingFor(MediumButton),
            ) {
                Text("Resend verification email", style = ButtonDefaults.textStyleFor(MediumButton))
            }
        }

        if (compact) {
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                TextButton(onSignOut, shapes = ButtonDefaults.shapes(), enabled = !working) { Text("Sign out") }
                TextButton(
                    onDeleteAccount,
                    shapes = ButtonDefaults.shapes(),
                    enabled = !working,
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                ) { Text("Delete account…") }
            }
        } else {
            FlowRow(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalArrangement = Arrangement.spacedBy(4.dp),
                itemVerticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(onSignOut, shapes = ButtonDefaults.shapes(), enabled = !working) { Text("Sign out") }
                TextButton(
                    onDeleteAccount,
                    shapes = ButtonDefaults.shapes(),
                    enabled = !working,
                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
                ) { Text("Delete account…") }
            }
        }

        LegalNote()
    }
}

/**
 * The page's hero: an emblem that morphs from one of Material's shapes to another as the page moves between
 * signing in, signing up and resetting a password, over the page's name in emphasized type and a line on why.
 */
@Composable
private fun AuthHeader(mode: Mode) {
    val compact = LocalCompact.current
    val motion = MaterialTheme.motionScheme
    Column(verticalArrangement = Arrangement.spacedBy(if (compact) 24.dp else 16.dp)) {
        AuthEmblem(mode, if (compact) 96.dp else 64.dp)
        AnimatedContent(
            mode,
            transitionSpec = {
                (fadeIn(motion.defaultEffectsSpec()) + slideInVertically(motion.defaultSpatialSpec()) { it / 4 })
                    .togetherWith(fadeOut(motion.fastEffectsSpec()))
                    .using(SizeTransform(clip = false) { _, _ -> motion.defaultSpatialSpec() })
            },
            label = "heading",
        ) { shown ->
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    shown.title,
                    style = if (compact) MaterialTheme.typography.displaySmallEmphasized else MaterialTheme.typography.headlineMediumEmphasized,
                    modifier = Modifier.semantics { heading() },
                )
                Text(shown.lead, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}

/** Each page's shape and icon. */
@OptIn(ExperimentalMaterial3ExpressiveApi::class)
private val Mode.shape: RoundedPolygon
    get() = when (this) {
        Mode.SignIn -> MaterialShapes.Cookie9Sided
        Mode.SignUp -> MaterialShapes.Clover8Leaf
        Mode.Reset -> MaterialShapes.SoftBurst
    }

private val Mode.icon: ImageVector
    @Composable get() = when (this) {
        Mode.SignIn -> Icons.SignIn
        Mode.SignUp -> Icons.User
        Mode.Reset -> Icons.Mail
    }

/**
 * The page's shape in the primary container, which grows in when the page opens and, when the page changes,
 * morphs into the next page's shape with a quarter turn on the expressive spatial spring.
 */
@Composable
private fun AuthEmblem(mode: Mode, size: Dp) {
    val colors = MaterialTheme.colorScheme
    val motion = MaterialTheme.motionScheme
    val spatial = motion.slowSpatialSpec<Float>()
    val grow = remember { Animatable(0f) }
    val fade = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        launch { fade.animateTo(1f, motion.slowEffectsSpec()) }
        grow.animateTo(1f, spatial)
    }
    // The morph runs from the shape shown last to the page's own, as progress goes from 0 to 1.
    var from by remember { mutableStateOf(mode) }
    var to by remember { mutableStateOf(mode) }
    val progress = remember { Animatable(1f) }
    val turn = remember { Animatable(0f) }
    LaunchedEffect(mode) {
        if (mode == to) return@LaunchedEffect
        from = to
        to = mode
        progress.snapTo(0f)
        launch { turn.animateTo(turn.targetValue + 90f, motion.defaultSpatialSpec()) }
        progress.animateTo(1f, motion.defaultSpatialSpec())
    }
    val morph = remember(from, to) { Morph(from.shape, to.shape) }
    val container = colors.primaryContainer
    Box(
        Modifier
            .size(size)
            .graphicsLayer {
                scaleX = grow.value
                scaleY = grow.value
                alpha = fade.value
            },
        contentAlignment = Alignment.Center,
    ) {
        Box(
            Modifier
                .matchParentSize()
                .graphicsLayer { rotationZ = turn.value - 90f * (1 - grow.value) }
                .drawWithCache {
                    val path = Path()
                    val scale = Matrix().apply { scale(this@drawWithCache.size.width, this@drawWithCache.size.height) }
                    onDrawBehind {
                        // The shapes are drawn in a unit square, scaled up to the emblem's size.
                        path.reset()
                        path.addPath(morph.toPath(progress.value).asComposePath())
                        path.transform(scale)
                        drawPath(path, container)
                    }
                },
        )
        AnimatedContent(
            mode,
            transitionSpec = {
                (fadeIn(motion.defaultEffectsSpec()) + scaleIn(motion.defaultSpatialSpec(), initialScale = 0.6f))
                    .togetherWith(fadeOut(motion.fastEffectsSpec()) + scaleOut(motion.fastSpatialSpec(), targetScale = 0.6f))
            },
            label = "emblem",
        ) { shown ->
            Icon(shown.icon, contentDescription = null, tint = colors.onPrimaryContainer, modifier = Modifier.size(size * 0.4f))
        }
    }
}

/** The other ways through the dialog, as text buttons. */
@Composable
private fun AuthLinks(mode: Mode, switchTo: (Mode) -> Unit) {
    val prompt = @Composable { text: String ->
        Text(text, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
    if (LocalCompact.current) {
        // One under another on phones, where a row would squeeze them.
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            when (mode) {
                Mode.SignIn -> {
                    TextButton({ switchTo(Mode.SignUp) }, shapes = ButtonDefaults.shapes()) { Text("Create an account") }
                    TextButton({ switchTo(Mode.Reset) }, shapes = ButtonDefaults.shapes()) { Text("Forgot password?") }
                }
                Mode.SignUp -> Row(verticalAlignment = Alignment.CenterVertically) {
                    prompt("Already have an account?")
                    TextButton({ switchTo(Mode.SignIn) }, shapes = ButtonDefaults.shapes()) { Text("Sign in") }
                }
                Mode.Reset -> TextButton({ switchTo(Mode.SignIn) }, shapes = ButtonDefaults.shapes()) { Text("Back to sign in") }
            }
        }
        return
    }
    FlowRow(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalArrangement = Arrangement.spacedBy(4.dp),
        itemVerticalAlignment = Alignment.CenterVertically,
    ) {
        when (mode) {
            Mode.SignIn -> {
                TextButton({ switchTo(Mode.Reset) }, shapes = ButtonDefaults.shapes()) { Text("Forgot password?") }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    prompt("New here?")
                    TextButton({ switchTo(Mode.SignUp) }, shapes = ButtonDefaults.shapes()) { Text("Create an account") }
                }
            }
            Mode.SignUp -> Row(verticalAlignment = Alignment.CenterVertically) {
                prompt("Already have an account?")
                TextButton({ switchTo(Mode.SignIn) }, shapes = ButtonDefaults.shapes()) { Text("Sign in") }
            }
            Mode.Reset -> TextButton({ switchTo(Mode.SignIn) }, shapes = ButtonDefaults.shapes()) { Text("Back to sign in") }
        }
    }
}

/** What signing in agrees to. */
@Composable
private fun LegalNote() {
    val openLegal = LocalOpenLegal.current
    val link = TextLinkStyles(SpanStyle(color = MaterialTheme.colorScheme.primary, textDecoration = TextDecoration.Underline))
    Text(
        buildAnnotatedString {
            append("By continuing, you agree to the ")
            for ((index, page) in listOf(LegalPageName.Terms, LegalPageName.Privacy).withIndex()) {
                if (index > 0) append(" and ")
                withLink(LinkAnnotation.Clickable(page.name, link) { openLegal(page) }) { append(page.title) }
            }
            append(".")
        },
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
    )
}
