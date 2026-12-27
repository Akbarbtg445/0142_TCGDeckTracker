package com.example.ucppam.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ucppam.data.model.CardDto
import com.example.ucppam.data.model.DeckCardItem
import com.example.ucppam.data.model.DeckDto
import com.example.ucppam.data.repository.DeckRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class DeckUiState(
    val decks: List<DeckDto> = emptyList(),
    val editingDeckId: String? = null,
    val draftDeckName: String = "",
    val draftFormat: String = "Standard",
    val draftCoverUri: String? = null,
    val draftCards: List<DeckCardItem> = emptyList(),
    val searchQuery: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
) {
    val draftTotalCards: Int
        get() = draftCards.sumOf { it.quantity }
}

class DeckViewModel(private val repository: DeckRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(DeckUiState())
    val uiState: StateFlow<DeckUiState> = _uiState.asStateFlow()

    init {
        loadDecks()
    }

    fun loadDecks() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            repository.getMyDecks(_uiState.value.searchQuery)
                .onSuccess { list -> _uiState.update { it.copy(isLoading = false, decks = list) } }
                .onFailure { err -> _uiState.update { it.copy(isLoading = false, errorMessage = err.message) } }
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        loadDecks()
    }

    fun startNewDeck() {
        _uiState.update {
            it.copy(
                editingDeckId = null,
                draftDeckName = "",
                draftFormat = "Standard",
                draftCoverUri = null,
                draftCards = emptyList(),
                errorMessage = null,
                successMessage = null
            )
        }
    }

    fun startEditDeck(deck: DeckDto) {
        _uiState.update {
            it.copy(
                editingDeckId = deck.deckId,
                draftDeckName = deck.deckName,
                draftFormat = deck.format,
                draftCoverUri = deck.coverImageUri,
                draftCards = deck.cardsComposition,
                errorMessage = null,
                successMessage = null
            )
        }
    }

    fun onDraftNameChange(name: String) {
        _uiState.update { it.copy(draftDeckName = name, errorMessage = null) }
    }

    fun onDraftFormatChange(format: String) {
        _uiState.update { it.copy(draftFormat = format) }
    }

    fun onDraftCoverUriChange(uri: String?) {
        _uiState.update { it.copy(draftCoverUri = uri) }
    }

    fun addCardToDraft(card: CardDto) {
        val cardId = card.cardId ?: card.cardCode
        val currentList = _uiState.value.draftCards.toMutableList()
        val totalNow = currentList.sumOf { it.quantity }

        if (totalNow >= 60) {
            _uiState.update { it.copy(errorMessage = "Batas maksimal 60 kartu per deck telah tercapai (REQ-302)") }
            return
        }

        val isBasicEnergy = card.supertype.equals("Energy", ignoreCase = true) &&
                card.name.contains("Basic", ignoreCase = true)
        val existingIndex = currentList.indexOfFirst { it.cardCode == card.cardCode }

        if (existingIndex >= 0) {
            val existing = currentList[existingIndex]
            if (!isBasicEnergy && existing.quantity >= 4) {
                _uiState.update { it.copy(errorMessage = "Maksimal 4 salinan untuk kartu ${card.name}") }
                return
            }
            currentList[existingIndex] = existing.copy(quantity = existing.quantity + 1)
        } else {
            currentList.add(
                DeckCardItem(
                    cardId = cardId,
                    cardCode = card.cardCode,
                    name = card.name,
                    supertype = card.supertype,
                    imageUrl = card.imageUrl,
                    quantity = 1
                )
            )
        }

        _uiState.update { it.copy(draftCards = currentList, errorMessage = null) }
    }

    fun decrementCardInDraft(cardCode: String) {
        val currentList = _uiState.value.draftCards.toMutableList()
        val idx = currentList.indexOfFirst { it.cardCode == cardCode }
        if (idx >= 0) {
            val item = currentList[idx]
            if (item.quantity > 1) {
                currentList[idx] = item.copy(quantity = item.quantity - 1)
            } else {
                currentList.removeAt(idx)
            }
            _uiState.update { it.copy(draftCards = currentList, errorMessage = null) }
        }
    }

    fun saveDraftDeck(onSuccessNavigateBack: () -> Unit) {
        val state = _uiState.value
        if (state.draftDeckName.trim().isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Nama deck wajib diisi") }
            return
        }
        if (state.draftCards.isEmpty()) {
            _uiState.update { it.copy(errorMessage = "Tambahkan minimal 1 kartu ke dalam deck") }
            return
        }
        if (state.draftTotalCards > 60) {
            _uiState.update { it.copy(errorMessage = "Total kartu tidak boleh melebihi 60 lembar") }
            return
        }

        val payload = DeckDto(
            deckId = state.editingDeckId,
            userId = "",
            deckName = state.draftDeckName.trim(),
            format = state.draftFormat,
            coverImageUri = state.draftCoverUri,
            cardsComposition = state.draftCards
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = if (state.editingDeckId == null) {
                repository.createDeck(payload)
            } else {
                repository.updateDeck(state.editingDeckId, payload)
            }

            result.onSuccess {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        successMessage = if (state.editingDeckId == null) "Deck baru berhasil disimpan" else "Perubahan deck disimpan"
                    )
                }
                loadDecks()
                onSuccessNavigateBack()
            }.onFailure { err ->
                _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
            }
        }
    }

    fun deleteDeck(deckId: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            repository.deleteDeck(deckId)
                .onSuccess {
                    _uiState.update { it.copy(isLoading = false, successMessage = "Deck berhasil dihapus") }
                    loadDecks()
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
        fun provideFactory(repository: DeckRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return DeckViewModel(repository) as T
                }
            }
    }
}
