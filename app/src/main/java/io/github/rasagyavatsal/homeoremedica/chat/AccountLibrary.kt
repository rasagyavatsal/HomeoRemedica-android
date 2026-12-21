package io.github.rasagyavatsal.homeoremedica.chat

import io.github.rasagyavatsal.homeoremedica.account.AuthException
import io.github.rasagyavatsal.homeoremedica.account.SIGN_IN_AGAIN
import io.github.rasagyavatsal.homeoremedica.api.AnswerRatings
import io.github.rasagyavatsal.homeoremedica.api.ApiException
import io.github.rasagyavatsal.homeoremedica.api.Feedback
import io.github.rasagyavatsal.homeoremedica.api.HomeoRemedicaApi
import io.github.rasagyavatsal.homeoremedica.api.Role
import io.github.rasagyavatsal.homeoremedica.api.SavedChatBody
import io.github.rasagyavatsal.homeoremedica.api.SavedMessage
import io.github.rasagyavatsal.homeoremedica.api.SavedMessageStatus
import io.github.rasagyavatsal.homeoremedica.api.toSaved
import java.io.IOException

// Ports the web app's account library (src/web/library.ts).

/**
 * Chats and ratings saved to Firebase through the API. When [hasSession] is false (a guest who has not
 * saved or rated anything yet), reads stay empty and the first write calls [ensureSession] to start an
 * anonymous Firebase session.
 */
class AccountLibrary(
    private val api: HomeoRemedicaApi,
    private val token: suspend () -> String,
    private val hasSession: () -> Boolean = { true },
    private val ensureSession: suspend () -> Unit = {},
) : ChatLibrary, RatingClient {
    private suspend fun signedIn(createIfMissing: Boolean = false): String = try {
        if (createIfMissing && !hasSession()) ensureSession()
        token()
    } catch (failure: AuthException) {
        throw ApiException(failure.message ?: SIGN_IN_AGAIN, 401)
    }

    override suspend fun list(): List<ChatSummary> =
        if (!hasSession()) emptyList()
        else api.listChats(signedIn()).map { ChatSummary(it.id, it.title, it.updatedAt) }

    override suspend fun open(id: String): SavedChat? {
        if (!hasSession()) return null
        val chat = api.getChat(signedIn(), id) ?: return null
        val messages = chat.messages.map {
            Message(
                it.id,
                it.role,
                it.content,
                it.sources?.map { source -> source.toCitation() },
                status = if (it.status == SavedMessageStatus.Stopped) MessageStatus.Stopped else null,
            )
        }
        val title = titleFrom(messages.firstOrNull { it.role == Role.User }?.content.orEmpty())
        return SavedChat(id, title, chat.updatedAt, messages, chat.history, chat.summary)
    }

    override suspend fun save(chat: SavedChat) {
        val messages = savedMessages(chat.messages).map {
            SavedMessage(
                it.id,
                it.role,
                it.content,
                it.sources?.map { source -> source.toSaved() },
                status = if (it.status == MessageStatus.Stopped) SavedMessageStatus.Stopped else null,
            )
        }
        api.putChat(signedIn(createIfMissing = true), chat.id, SavedChatBody(chat.title, chat.updatedAt, messages, chat.history, chat.summary))
    }

    override suspend fun remove(id: String) {
        if (!hasSession()) return
        api.deleteChat(signedIn(), id)
    }

    /** Save the ratings of one answer, replacing any sent for it before. */
    override suspend fun rate(id: String, feedback: Feedback) =
        api.putFeedback(signedIn(createIfMissing = true), id, feedback)

    override suspend fun ratings(chatId: String): Map<Long, AnswerRatings> =
        if (!hasSession()) emptyMap()
        else api.chatRatings(signedIn(), chatId)

    /** Move an anonymous guest session's chats and ratings into this signed-in account. */
    suspend fun merge(fromToken: String) = api.mergeAccount(signedIn(), fromToken)

    /** Delete every chat and then the account itself. */
    suspend fun deleteAccount() = api.deleteAccount(signedIn())
}

/**
 * Library used while an email sign-up is unverified: reads include guest chats already linked to
 * the account on the server, while new saves stay on the device until the email is verified.
 */
class UnverifiedLibrary(
    private val local: ChatLibrary,
    private val remote: ChatLibrary,
) : ChatLibrary {
    override suspend fun list(): List<ChatSummary> {
        val device = local.list()
        val account = try {
            remote.list()
        } catch (_: IOException) {
            emptyList()
        } catch (_: ApiException) {
            emptyList()
        }
        return (device + account).distinctBy { it.id }.sortedByDescending { it.updatedAt }
    }

    override suspend fun open(id: String): SavedChat? =
        local.open(id) ?: try {
            remote.open(id)
        } catch (_: IOException) {
            null
        } catch (_: ApiException) {
            null
        }

    override suspend fun save(chat: SavedChat) = local.save(chat)

    override suspend fun remove(id: String) {
        val onDevice = local.open(id) != null
        if (onDevice) local.remove(id)
        try {
            remote.remove(id)
        } catch (failure: IOException) {
            if (!onDevice) throw failure
        } catch (failure: ApiException) {
            if (!onDevice) throw failure
        }
    }
}

/**
 * Move the chats saved on the device into the account, removing each from the device once it is
 * saved. Returns how many could not be moved; they stay on the device.
 */
suspend fun moveIntoAccount(local: ChatLibrary, account: ChatLibrary): Int {
    var failed = 0
    for (summary in local.list()) {
        try {
            val chat = local.open(summary.id) ?: continue
            account.save(chat)
            local.remove(chat.id)
        } catch (_: IOException) {
            failed++
        } catch (_: ApiException) {
            failed++
        }
    }
    return failed
}
