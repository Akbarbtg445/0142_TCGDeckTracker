package com.example.ucppam.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ucppam.data.model.CardDto
import com.example.ucppam.data.repository.CardRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class CardUiState(
    val cards: List<CardDto> = emptyList(),
    val selectedCard: CardDto? = null,
    val searchQuery: String = "",
    val selectedSupertype: String = "Semua",
    val selectedEnergyType: String = "Semua",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class CardViewModel(private val repository: CardRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(CardUiState())
    val uiState: StateFlow<CardUiState> = _uiState.asStateFlow()

    init {
        loadCards()
    }

    fun loadCards() {
        val current = _uiState.value
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            repository.getCards(
                query = current.searchQuery,
                supertype = current.selectedSupertype,
                energyType = current.selectedEnergyType
            ).onSuccess { list ->
                _uiState.update { it.copy(isLoading = false, cards = list) }
            }.onFailure { err ->
                _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
            }
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        loadCards()
    }

    fun onSupertypeChange(supertype: String) {
        _uiState.update { it.copy(selectedSupertype = supertype) }
        loadCards()
    }

    fun onEnergyTypeChange(energyType: String) {
        _uiState.update { it.copy(selectedEnergyType = energyType) }
        loadCards()
    }

    fun selectCard(card: CardDto?) {
        _uiState.update { it.copy(selectedCard = card) }
    }

    fun saveCard(
        cardId: String?,
        cardCode: String,
        name: String,
        supertype: String,
        energyType: String,
        setName: String,
        rarity: String,
        imageUrl: String,
        onSuccessNavigateBack: () -> Unit
    ) {
        if (cardCode.isBlank() || name.isBlank() || setName.isBlank() || rarity.isBlank()) {
            _uiState.update { it.copy(errorMessage = "Semua kolom teks kartu wajib diisi") }
            return
        }
        if (!imageUrl.startsWith("http://") && !imageUrl.startsWith("https://")) {
            _uiState.update { it.copy(errorMessage = "URL gambar kartu harus diawali http:// atau https://") }
            return
        }

        val payload = CardDto(
            cardCode = cardCode.trim().uppercase(),
            name = name.trim(),
            supertype = supertype,
            energyType = energyType,
            setName = setName.trim(),
            rarity = rarity.trim(),
            imageUrl = imageUrl.trim()
        )

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            val result = if (cardId == null) {
                repository.createCard(payload)
            } else {
                repository.updateCard(cardId, payload)
            }

            result.onSuccess { savedCard ->
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        selectedCard = savedCard,
                        successMessage = if (cardId == null) "Kartu berhasil ditambahkan" else "Kartu berhasil diperbarui"
                    )
                }
                loadCards()
                onSuccessNavigateBack()
            }.onFailure { err ->
                _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
            }
        }
    }

    fun deleteCard(cardId: String, onDeleted: () -> Unit = {}) {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, errorMessage = null) }
            repository.deleteCard(cardId)
                .onSuccess {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            selectedCard = null,
                            successMessage = "Kartu berhasil dihapus"
                        )
                    }
                    loadCards()
                    onDeleted()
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
        fun provideFactory(repository: CardRepository): ViewModelProvider.Factory =
            object : ViewModelProvider.Factory {
                @Suppress("UNCHECKED_CAST")
                override fun <T : ViewModel> create(modelClass: Class<T>): T {
                    return CardViewModel(repository) as T
                }
            }
    }
}

