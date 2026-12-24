package io.github.rasagyavatsal.homeoremedica.account

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow

/** An [AuthClient] whose account the test sets. */
class FakeAuth(account: Account? = null) : AuthClient {
    override val account = MutableStateFlow(account)
    override val google = false
    var verifiedOnRefresh = false
    var failure: AuthException? = null
    var pendingMerge: String? = null
    var anonymousUid = "anon-1"
    val calls = mutableListOf<String>()

    override suspend fun token(): String = failure?.let { throw it } ?: "token-${account.value?.uid}"

    override suspend fun signInAnonymously() {
        calls += "signInAnonymously"
        failure?.let { throw it }
        if (account.value == null) account.value = Account(anonymousUid, null, null, verified = false, anonymous = true)
    }

    override fun pendingMergeToken(): String? = pendingMerge

    override fun clearPendingMergeToken(token: String) {
        if (pendingMerge == token) pendingMerge = null
    }

    override suspend fun signIn(email: String, password: String) {
        calls += "signIn"
    }

    override suspend fun signUp(email: String, password: String) {
        calls += "signUp"
    }

    override suspend fun signInWithGoogle(context: Context) {
        calls += "google"
    }

    override suspend fun sendVerification() {
        calls += "sendVerification"
        failure?.let { throw it }
    }

    override suspend fun refresh(): Boolean {
        calls += "refresh"
        failure?.let { throw it }
        if (verifiedOnRefresh) account.value = account.value?.copy(verified = true)
        return account.value?.verified == true
    }

    override suspend fun resetPassword(email: String) {
        calls += "resetPassword"
    }

    /** Runs once signing out has changed the account, as the app reacts to it. */
    var onSignOut: suspend () -> Unit = {}

    override suspend fun signOut() {
        calls += "signOut"
        account.value = null
        onSignOut()
    }
}
