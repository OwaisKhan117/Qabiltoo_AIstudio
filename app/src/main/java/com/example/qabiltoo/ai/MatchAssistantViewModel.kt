package com.example.qabiltoo.ai

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.qabiltoo.MemberProfile
import com.google.firebase.ai.type.QuotaExceededException
import com.google.firebase.ai.type.RequestTimeoutException
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Job
import kotlinx.coroutines.TimeoutCancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface AssistantMessageItem {
    val id: String

    data class UserKeywords(
        override val id: String,
        val text: String,
    ) : AssistantMessageItem

    data class AiSuggestion(
        override val id: String,
        val reply: String,
        val recommendations: List<AiProfileRecommendation>,
        val suggestedKeywords: List<String>,
        val extractedFilters: AiExtractedFilters?,
    ) : AssistantMessageItem
}

sealed interface AssistantStatus {
    data object Idle : AssistantStatus
    data object Thinking : AssistantStatus
    data class Error(val message: String, val lastQuery: String) : AssistantStatus
}

data class MatchAssistantUiState(
    val messages: List<AssistantMessageItem> = emptyList(),
    val status: AssistantStatus = AssistantStatus.Idle,
    val draftInput: String = "",
)

class MatchAssistantViewModel(
    private val aiService: MatchmakerAiService = MatchmakerAiService(),
) : ViewModel() {

    private val _uiState = MutableStateFlow(MatchAssistantUiState())
    val uiState: StateFlow<MatchAssistantUiState> = _uiState.asStateFlow()

    private var activeJob: Job? = null
    private var messageCounter: Long = 0L

    fun updateDraftInput(value: String) {
        _uiState.update { it.copy(draftInput = value) }
    }

    fun sendKeywords(
        rawQuery: String,
        myProfile: MemberProfile?,
        directoryProfiles: List<MemberProfile>,
    ) {
        val query = rawQuery.trim()
        if (query.isEmpty() || _uiState.value.status is AssistantStatus.Thinking) return

        val historySnapshot = _uiState.value.messages.map { item ->
            when (item) {
                is AssistantMessageItem.UserKeywords -> AssistantTurnHistory(fromUser = true, text = item.text)
                is AssistantMessageItem.AiSuggestion -> AssistantTurnHistory(fromUser = false, text = item.reply)
            }
        }

        val userMsg = AssistantMessageItem.UserKeywords(
            id = "u_${++messageCounter}",
            text = query,
        )

        _uiState.update {
            it.copy(
                messages = it.messages + userMsg,
                draftInput = "",
                status = AssistantStatus.Thinking,
            )
        }

        requestMatches(
            query = query,
            myProfile = myProfile,
            directoryProfiles = directoryProfiles,
            history = historySnapshot,
        )
    }

    fun retryLastQuery(
        myProfile: MemberProfile?,
        directoryProfiles: List<MemberProfile>,
    ) {
        val currentError = _uiState.value.status as? AssistantStatus.Error ?: return
        val historySnapshot = _uiState.value.messages.dropLast(1).map { item ->
            when (item) {
                is AssistantMessageItem.UserKeywords -> AssistantTurnHistory(fromUser = true, text = item.text)
                is AssistantMessageItem.AiSuggestion -> AssistantTurnHistory(fromUser = false, text = item.reply)
            }
        }
        _uiState.update { it.copy(status = AssistantStatus.Thinking) }
        requestMatches(
            query = currentError.lastQuery,
            myProfile = myProfile,
            directoryProfiles = directoryProfiles,
            history = historySnapshot,
        )
    }

    fun resetConversation() {
        activeJob?.cancel()
        _uiState.value = MatchAssistantUiState()
    }

    private fun requestMatches(
        query: String,
        myProfile: MemberProfile?,
        directoryProfiles: List<MemberProfile>,
        history: List<AssistantTurnHistory>,
    ) {
        activeJob?.cancel()
        activeJob = viewModelScope.launch {
            val result = aiService.findMatches(
                userKeywords = query,
                myProfile = myProfile,
                directoryProfiles = directoryProfiles,
                recentHistory = history,
            )
            result.onSuccess { response ->
                val aiMsg = AssistantMessageItem.AiSuggestion(
                    id = "a_${++messageCounter}",
                    reply = response.reply,
                    recommendations = response.recommendations,
                    suggestedKeywords = response.suggestedKeywords,
                    extractedFilters = response.extractedFilters,
                )
                _uiState.update {
                    it.copy(
                        messages = it.messages + aiMsg,
                        status = AssistantStatus.Idle,
                    )
                }
            }.onFailure { err ->
                if (err is CancellationException) throw err
                val friendlyMessage = buildFriendlyErrorMessage(err)
                _uiState.update {
                    it.copy(
                        status = AssistantStatus.Error(
                            message = friendlyMessage,
                            lastQuery = query,
                        ),
                    )
                }
            }
        }
    }

    private fun buildFriendlyErrorMessage(err: Throwable): String {
        val raw = err.localizedMessage.orEmpty()
        return when {
            raw.contains("403") || raw.contains("App Check", ignoreCase = true) ->
                "AI Matchmaker could not verify App Check attestation. Please retry in a moment."
            err is TimeoutCancellationException ||
                err is RequestTimeoutException ||
                raw.contains("timeout", ignoreCase = true) ||
                raw.contains("timed out", ignoreCase = true) ->
                "The AI Matchmaker took too long to respond. Tap Retry to try again."
            err is QuotaExceededException ||
                raw.contains("429") ||
                raw.contains("quota", ignoreCase = true) ->
                "AI Matchmaker is handling high demand right now. Please tap Retry in a moment."
            raw.contains("network", ignoreCase = true) || raw.contains("unable to resolve host", ignoreCase = true) ->
                "No internet connection detected. Please check your connection and retry."
            raw.isNotBlank() ->
                "AI Matchmaker couldn't complete your request: $raw"
            else ->
                "Something went wrong while finding matches. Please tap Retry."
        }
    }
}
