package com.example.ucppam.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ucppam.data.model.MatchHistoryDto
import com.example.ucppam.data.repository.MatchRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class MatchUiState(
    val matches: List<MatchHistoryDto> = emptyList(),
    val selectedMatch: MatchHistoryDto? = null,
    val searchQuery: String = "",
    val selectedResultFilter: String = "Semua",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
) {
    val totalMatches: Int get() = matches.size
    val totalWins: Int get() = matches.count { it.result == "WIN" }
    val totalLosses: Int get() = matches.count { it.result == "LOSS" }
    val totalDraws: Int get() = matches.count { it.result == "DRAW" }
    val winRatePercent: Double
        get() = if (totalMatches == 0) 0.0 else (totalWins.toDouble() / totalMatches.toDouble()) * 100.0
}

class MatchViewModel(private val repository: MatchRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(MatchUiState())
    val uiState: StateFlow<MatchUiState> = _uiState.asStateFlow()

    init {
        loadMatches()
    }

    fun loadMatches() {
        val current = _uiState.value
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            repository.getMatches(current.searchQuery, current.selectedResultFilter)
                .onSuccess { list -> _uiState.update { it.copy(isLoading = false, matches = list) } }
                .onFailure { err -> _uiState.update { it.copy(isLoading = false, errorMessage = err.message) } }
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        loadMatches()
    }

    fun onResultFilterChange(filter: String) {
        _uiState.update { it.copy(selectedResultFilter = filter) }
        loadMatches()
    }

    fun selectMatch(match: MatchHistoryDto?) {
        _uiState.update { it.copy(selectedMatch = match, errorMessage = null) }
    }

    fun saveMatch(
        matchId: String?,
        deckId: String,
        tournamentName: String,
        opponentDeck: String,
        result: String,
        notes: String,
        onSuccessNavigateBack: () -> Unit
    ) {
        if (deckId.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Pilih deck yang digunakan terlebih dahulu") }
            return
        }
        if (tournamentName.trim().isEmpty() || opponentDeck.trim().isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Nama turnamen dan deck lawan wajib diisi") }
            return
        }

        val payload = MatchHistoryDto(
            matchId = matchId,
            userId = "",
            deckId = deckId,
            tournamentName = tournamentName.trim(),
            opponentDeck = opponentDeck.trim(),
            result = result,
            notes = notes.trim()
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val apiResult = if (matchId == null) {
                repository.createMatch(payload)
            } else {
                repository.updateMatch(matchId, payload)
            }

            apiResult.onSuccess {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        successMessage = if (matchId == null) "Hasil pertandingan dicatat" else "Catatan pertandingan diperbarui"
                    )
                }
                loadMatches()
                onSuccessNavigateBack()
            }.onFailure { err ->
                _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
            }
        }
    }

    fun deleteMatch(matchId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            repository.deleteMatch(matchId)
                .onSuccess {
                    _uiState.update { it.copy(isLoading = false, successMessage = "Riwayat pertandingan dihapus") }
                    loadMatches()
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
                }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }

    companion object {
        fun provideFactory(repository: MatchRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return MatchViewModel(repository) as T
                }
            }
    }
}
