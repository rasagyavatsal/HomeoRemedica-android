package io.github.rasagyavatsal.homeoremedica.account

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import io.github.rasagyavatsal.homeoremedica.api.ApiException
import io.github.rasagyavatsal.homeoremedica.api.BillingStatus
import io.github.rasagyavatsal.homeoremedica.chat.AccountLibrary
import io.github.rasagyavatsal.homeoremedica.chat.ChatLibrary
import io.github.rasagyavatsal.homeoremedica.chat.LastChat
import io.github.rasagyavatsal.homeoremedica.chat.Workspace
import io.github.rasagyavatsal.homeoremedica.chat.moveIntoAccount
import java.io.IOException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.NonCancellable
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** Who is signed in, and what the account menu shows. */
data class AccountState(
    /** Whether this build has accounts; without them chats stay on the device. */
    val available: Boolean,
    val account: Account?,
    /** Current subscription and usage allowance for a verified account, when billing is enabled. */
    val billing: BillingStatus? = null,
)

private sealed interface Session {
    data object Guest : Session
    data class Anonymous(val uid: String) : Session
    data class Unverified(val uid: String) : Session
    data class Verified(val uid: String) : Session
}

private fun Account?.toSession(): Session = when {
    this == null -> Session.Guest
    anonymous -> Session.Anonymous(uid)
    verified -> Session.Verified(uid)
    else -> Session.Unverified(uid)
}

// Ports the web app's account handling (src/web/App.tsx).
class AccountViewModel(
    /** Null when this build has no accounts. */
    val auth: AuthClient?,
    private val workspace: Workspace,
    /** Legacy chats saved on the device, moved into the account once verified. */
    private val local: ChatLibrary,
    /** The signed-in account's chats. */
    private val remote: (AuthClient) -> AccountLibrary,
    private val lastChat: LastChat,
    private val loadBilling: (suspend (AuthClient) -> BillingStatus?)? = null,
) : ViewModel() {
    private val _billing = MutableStateFlow<BillingStatus?>(null)
    private val _gateNotice = MutableStateFlow<String?>(null)
    /** Short status shown on the sign-in screen (for example after deleting an account). */
    val gateNotice: StateFlow<String?> = _gateNotice.asStateFlow()

    val state: StateFlow<AccountState> = combine(auth?.account ?: MutableStateFlow(null), _billing) { account, billing ->
        AccountState(auth != null, account, billing)
    }.stateIn(viewModelScope, SharingStarted.Eagerly, AccountState(auth != null, auth?.account?.value))

    init {
        if (auth == null) {
            workspace.useLibrary(local, fresh = false)
        } else {
            // Only verified accounts attach a remote library; signed-out, anonymous, and unverified sessions stay gated.
            viewModelScope.launch {
                var previous: Session? = null
                state.map { it.account.toSession() }.distinctUntilChanged().collectLatest { session ->
                    val from = previous
                    previous = session
                    when (session) {
                        Session.Guest, is Session.Anonymous -> {
                            val fresh = from is Session.Verified || from is Session.Unverified
                            workspace.useLibrary(null, fresh)
                        }
                        is Session.Unverified -> {
                            _gateNotice.value = null
                            val fresh = from != null && from !is Session.Anonymous && from !is Session.Guest
                            workspace.useLibrary(null, fresh)
                        }
                        is Session.Verified -> {
                            _gateNotice.value = null
                            val pendingMerge = auth.pendingMergeToken()
                            val fresh = from != null && from !is Session.Anonymous && (from !is Session.Unverified || from.uid != session.uid)
                            workspace.useLibrary(null, fresh)
                            val account = remote(auth)
                            if (pendingMerge != null) mergeGuest(auth, account, pendingMerge)
                            moveLocal(account)
                            workspace.useLibrary(account, fresh = false)
                        }
                    }
                }
            }
            // Refresh subscription and monthly allowance whenever a verified user signs in.
            viewModelScope.launch {
                state.map { it.account?.takeIf { account -> !account.anonymous && account.verified }?.uid }.distinctUntilChanged().collect { uid ->
                    if (uid == null) _billing.value = null else refreshBilling()
                }
            }
        }
    }

    /** Load the signed-in user's plan and remaining usage allowance. */
    fun refreshBilling() {
        val auth = auth ?: return
        val loader = loadBilling ?: return
        val current = state.value.account ?: return
        if (current.anonymous || !current.verified) {
            _billing.value = null
            return
        }
        viewModelScope.launch {
            val loaded = loader(auth)
            if (state.value.account?.uid == current.uid && loaded != null) {
                _billing.value = loaded
            }
        }
    }

    private suspend fun moveLocal(account: AccountLibrary) {
        val failed = moveIntoAccount(local, account)
        if (failed > 0) {
            workspace.notify("${if (failed == 1) "One chat" else "$failed chats"} on this device could not be moved into your account.")
        }
    }

    private suspend fun mergeGuest(auth: AuthClient, account: AccountLibrary, fromToken: String) {
        try {
            account.merge(fromToken)
            auth.clearPendingMergeToken(fromToken)
        } catch (_: IOException) {
            workspace.notify("Your guest chats could not be moved into your account.")
        } catch (_: ApiException) {
            workspace.notify("Your guest chats could not be moved into your account.")
        }
    }

    /** Check for a verification made elsewhere, such as from the link in the email, when the app returns. */
    fun refresh() {
        val auth = auth ?: return
        val current = state.value.account ?: return
        if (current.anonymous) return
        if (current.verified) {
            refreshBilling()
            return
        }
        viewModelScope.launch {
            try {
                auth.refresh()
            } catch (_: AuthException) {
                // Checked again the next time the app returns.
            }
        }
    }

    fun signOut() {
        val auth = auth ?: return
        viewModelScope.launch {
            try {
                auth.signOut()
            } catch (failure: AuthException) {
                workspace.notify("Signing out failed. ${failure.message ?: "Please try again."}")
            }
        }
    }

    /** Check whether the email address has been verified since sign-in, throwing [AuthException] on failure. */
    suspend fun checkVerification(): Boolean {
        val auth = auth ?: return false
        return auth.refresh()
    }

    /** Send another verification link, throwing [AuthException] on failure. */
    suspend fun sendVerificationEmail() {
        val auth = auth ?: return
        auth.sendVerification()
    }

    fun clearGateNotice() {
        _gateNotice.value = null
    }

    /** Delete the account and every chat saved to it; throws [ApiException] with a message to show if it cannot. */
    suspend fun deleteAccount() {
        val auth = auth ?: return
        // An unverified account has no chats in it yet, but can still be deleted.
        remote(auth).deleteAccount()
        // Signing out closes the dialog that asked, cancelling its scope, which may be the caller's: finish anyway.
        withContext(NonCancellable) {
            lastChat.set(null)
            try {
                auth.signOut()
            } catch (_: AuthException) {
                // The account is gone either way.
            }
            val message = "Your account and its chats were deleted."
            _gateNotice.value = message
            workspace.notify(message)
        }
    }

    fun resendVerification() {
        val auth = auth ?: return
        viewModelScope.launch {
            try {
                auth.sendVerification()
                workspace.notify("A new verification link was sent to ${state.value.account?.email ?: "your email address"}.")
            } catch (failure: AuthException) {
                workspace.notify(failure.message ?: "The link could not be sent. Please try again.")
            }
        }
    }
}
