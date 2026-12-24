package io.github.rasagyavatsal.homeoremedica

import io.github.rasagyavatsal.homeoremedica.ui.theme.LocalThemeFade
import io.github.rasagyavatsal.homeoremedica.ui.theme.rememberThemeFade
import android.graphics.Color
import android.graphics.drawable.ColorDrawable
import android.os.Bundle
import android.os.SystemClock
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.graphics.toArgb
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import io.github.rasagyavatsal.homeoremedica.account.AccountViewModel
import io.github.rasagyavatsal.homeoremedica.account.FirebaseAuthClient
import io.github.rasagyavatsal.homeoremedica.account.SignInPrompt
import io.github.rasagyavatsal.homeoremedica.account.resolveSignInPrompt
import io.github.rasagyavatsal.homeoremedica.api.HomeoRemedicaApi
import io.github.rasagyavatsal.homeoremedica.chat.AccountLibrary
import io.github.rasagyavatsal.homeoremedica.chat.ChatViewModel
import io.github.rasagyavatsal.homeoremedica.chat.FileChatLibrary
import io.github.rasagyavatsal.homeoremedica.chat.FilePendingAnswerStore
import io.github.rasagyavatsal.homeoremedica.ui.AccountControls
import io.github.rasagyavatsal.homeoremedica.ui.AppFrame
import io.github.rasagyavatsal.homeoremedica.ui.AuthDialog
import io.github.rasagyavatsal.homeoremedica.ui.DeleteAccountDialog
import io.github.rasagyavatsal.homeoremedica.ui.ChatScreen
import io.github.rasagyavatsal.homeoremedica.ui.LaunchScreen
import io.github.rasagyavatsal.homeoremedica.ui.LocalLaunching
import io.github.rasagyavatsal.homeoremedica.ui.LegalPage
import io.github.rasagyavatsal.homeoremedica.ui.LegalPageName
import io.github.rasagyavatsal.homeoremedica.ui.LocalOpenLegal
import io.github.rasagyavatsal.homeoremedica.ui.PractitionerNotice
import io.github.rasagyavatsal.homeoremedica.ui.UpdateRequired
import io.github.rasagyavatsal.homeoremedica.ui.theme.HomeoRemedicaTheme
import io.github.rasagyavatsal.homeoremedica.ui.theme.LocalThemeControl
import io.github.rasagyavatsal.homeoremedica.ui.theme.ThemeChoice
import io.github.rasagyavatsal.homeoremedica.ui.theme.ThemeControl
import io.github.rasagyavatsal.homeoremedica.ui.theme.windowBackground
import java.io.File
import java.util.UUID
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    private val preferences by lazy { Preferences(getSharedPreferences("homeoremedica", MODE_PRIVATE)) }

    private val api by lazy {
        val client = if (BuildConfig.E2E) HomeoRemedicaApi.e2eClient(UUID.randomUUID().toString()) else HomeoRemedicaApi.defaultClient()
        HomeoRemedicaApi(BuildConfig.API_BASE_URL, client)
    }

    private val updater = AppUpdater(this)

    // The account view model tells it where chats are saved once it knows who is signed in.
    private val viewModel: ChatViewModel by viewModels {
        viewModelFactory {
            initializer {
                ChatViewModel(
                    api,
                    null,
                    preferences.lastChat,
                    initialMode = preferences.mode,
                    onModeChange = { preferences.mode = it },
                    pendingStore = FilePendingAnswerStore(File(noBackupFilesDir, "pending.json")),
                    authToken = {
                        val auth = accounts.auth
                        if (auth?.account?.value != null) runCatching { auth.token() }.getOrNull() else null
                    },
                    onAnswerSettled = { accounts.refreshBilling() },
                )
            }
        }
    }

    private val accounts: AccountViewModel by viewModels {
        viewModelFactory {
            initializer {
                val local = FileChatLibrary(File(noBackupFilesDir, "chats.json"))
                AccountViewModel(
                    FirebaseAuthClient.create(applicationContext),
                    viewModel,
                    local,
                    remote = { auth ->
                        AccountLibrary(
                            api,
                            token = auth::token,
                            hasSession = { auth.account.value != null },
                            ensureSession = auth::signInAnonymously,
                        )
                    },
                    lastChat = preferences.lastChat,
                    loadBilling = { auth -> runCatching { api.billingStatus(auth.token()) }.getOrNull() },
                )
            }
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.auto(Color.TRANSPARENT, Color.TRANSPARENT),
        )
        super.onCreate(savedInstanceState)
        setContent {
            var theme by remember { mutableStateOf(preferences.theme) }
            val dark = when (theme) {
                ThemeChoice.System -> isSystemInDarkTheme()
                ThemeChoice.Light -> false
                ThemeChoice.Dark -> true
            }
            // The system bars and the window behind the app follow the chosen theme, not only the system's.
            LaunchedEffect(dark) {
                val bars = if (dark) SystemBarStyle.dark(Color.TRANSPARENT) else SystemBarStyle.light(Color.TRANSPARENT, Color.TRANSPARENT)
                enableEdgeToEdge(statusBarStyle = bars, navigationBarStyle = bars)
                window.setBackgroundDrawable(ColorDrawable(windowBackground(dark).toArgb()))
            }
            // A chosen theme crossfades in over a picture of the old one.
            val fade = rememberThemeFade()
            val control = remember(theme) {
                ThemeControl(
                    theme,
                    choose = { choice ->
                        fade.change { theme = choice }
                        preferences.theme = choice
                    },
                )
            }
            // A legal page shows over the chat, which keeps answering underneath.
            var legal by rememberSaveable { mutableStateOf<LegalPageName?>(null) }
            var notice by remember { mutableStateOf(!preferences.noticeAcknowledged) }
            var signingIn by rememberSaveable { mutableStateOf(false) }
            var signInPrompted by rememberSaveable { mutableStateOf(false) }
            var deleting by rememberSaveable { mutableStateOf(false) }
            var launching by rememberSaveable { mutableStateOf(true) }
            var covered by rememberSaveable { mutableStateOf(true) }
            val account by accounts.state.collectAsStateWithLifecycle()
            val auth = accounts.auth
            // Asked once a launch; a build the server no longer serves is blocked until it is updated.
            var updateRequired by rememberSaveable { mutableStateOf<Boolean?>(null) }
            val scope = rememberCoroutineScope()
            LaunchedEffect(Unit) {
                if (updateRequired == null) {
                    updateRequired = updater.required(api)
                    if (updateRequired == true) updater.start(orListing = false)
                }
            }
            // Latch the initial sign-in prompt into signingIn immediately so AuthDialog stays composed
            // while sign-up finishes sending the verification email (instead of disappearing mid-coroutine
            // as soon as createUserWithEmailAndPassword emits a non-null account).
            val readyForSignIn = !launching && updateRequired != true
            LaunchedEffect(readyForSignIn, account.available, account.account?.uid, account.account?.anonymous) {
                if (readyForSignIn && !signInPrompted) {
                    val next = resolveSignInPrompt(
                        SignInPrompt(open = signingIn, prompted = signInPrompted),
                        ready = true,
                        available = account.available,
                        account = account.account,
                    )
                    signInPrompted = next.prompted
                    signingIn = next.open
                }
            }
            val autoSignIn = readyForSignIn && !signInPrompted &&
                account.available && (account.account == null || account.account?.anonymous == true)
            val showSignIn = (signingIn || autoSignIn) && auth != null
            // A verification made from the link in the email shows when the app comes back.
            LifecycleResumeEffect(Unit) {
                accounts.refresh()
                onPauseOrDispose {}
            }
            var lastWarmupAt by remember { mutableLongStateOf(0L) }
            val warmOnComposerFocus = {
                val current = account.account
                val now = SystemClock.elapsedRealtime()
                if (auth != null && current != null && !current.anonymous && current.verified &&
                    (lastWarmupAt == 0L || now - lastWarmupAt >= 30_000L)
                ) {
                    lastWarmupAt = now
                    scope.launch {
                        val token = runCatching { auth.token() }.getOrNull()
                        if (token == null) {
                            lastWarmupAt = 0L
                        } else {
                            api.warmup(token)
                        }
                    }
                }
            }
            CompositionLocalProvider(LocalThemeControl provides control, LocalThemeFade provides fade, LocalOpenLegal provides { legal = it }, LocalLaunching provides covered) {
                HomeoRemedicaTheme(dark) {
                    AppFrame {
                        ChatScreen(
                            viewModel,
                            onSignIn = if (account.available) ({ signingIn = true }) else null,
                            onComposerFocus = warmOnComposerFocus,
                            userName = account.account?.takeUnless { it.anonymous }?.name,
                        ) {
                            AccountControls(
                                account.account,
                                billing = account.billing,
                                onSignIn = if (account.available) ({ signingIn = true }) else null,
                                onResendVerification = accounts::resendVerification,
                                onSignOut = accounts::signOut,
                                onDeleteAccount = { deleting = true },
                            )
                        }
                        if (showSignIn) {
                            AuthDialog(auth) {
                                signInPrompted = true
                                signingIn = false
                            }
                        }
                        if (deleting && account.account != null && !account.account!!.anonymous) {
                            DeleteAccountDialog(
                                onDelete = {
                                    accounts.deleteAccount()
                                    deleting = false
                                },
                                onClose = { deleting = false },
                            )
                        }
                        // The sign-in screen appears first for new signed-out users; the notice waits for it.
                        if (notice && !launching && updateRequired != true && !showSignIn) {
                            PractitionerNotice {
                                preferences.acknowledgeNotice()
                                notice = false
                            }
                        }
                        legal?.let { page -> LegalPage(page, onOpen = { legal = it }, onClose = { legal = null }) }
                        if (updateRequired == true && !launching) UpdateRequired { scope.launch { updater.start(orListing = true) } }
                        if (launching) LaunchScreen(onReveal = { covered = false }, onDone = { launching = false })
                    }
                }
            }
        }
    }
}
