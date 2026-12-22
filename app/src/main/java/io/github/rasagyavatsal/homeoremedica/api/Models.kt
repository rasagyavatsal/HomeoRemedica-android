package io.github.rasagyavatsal.homeoremedica.api

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

// Mirrors the server contracts (src/contracts.ts).

@Serializable
enum class Role {
    @SerialName("user") User,
    @SerialName("assistant") Assistant,
}

@Serializable
enum class ChatMode(val label: String) {
    @SerialName("fast") Fast("Fast"),
    @SerialName("deep") Deep("Deep"),
}

/** `GET /api/config`: the oldest Android versionCode the server still serves; 0 serves every build. */
@Serializable
data class ClientConfig(
    val minAndroidVersionCode: Long = 0,
    val billingEnabled: Boolean = false,
)

@Serializable
data class ChatTurn(val role: Role, val content: String)

@Serializable
data class Citation(
    val id: String,
    val bookId: String,
    val bookTitle: String,
    val author: String? = null,
    val remedyName: String? = null,
    val sectionTitle: String,
    val passageIndexes: List<Int> = emptyList(),
    val text: String,
)

@Serializable
data class ChatRequest(
    val message: String,
    val history: List<ChatTurn>,
    /** What the server condensed the chat's earlier turns into. */
    val summary: String? = null,
    /** Retrieval depth for HomeoLM-1: fast unified refinement or deep multi-round verification. */
    val mode: ChatMode = ChatMode.Fast,
)

/** `POST /api/chat`: the answer plus the trimmed history and the summary to send with the next question. */
@Serializable
data class ChatResponse(
    val answer: String,
    val corpusVersion: String,
    val model: String,
    val sources: List<Citation>,
    val history: List<ChatTurn>,
    /** What the chat's earlier turns were condensed into, now or before. */
    val summary: String? = null,
)
