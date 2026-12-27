package com.example.ucppam.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.ucppam.data.local.LocalDecklistFile
import com.example.ucppam.data.local.LocalDecklistStorage
import com.example.ucppam.data.local.TokenManager
import com.example.ucppam.data.model.DeckDto
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ExportUiState(
    val files: List<LocalDecklistFile> = emptyList(),
    val searchQuery: String = "",
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val successMessage: String? = null
)

class ExportViewModel(
    private val storage: LocalDecklistStorage,
    private val tokenManager: TokenManager
) : ViewModel() {

    private val _uiState = MutableStateFlow(ExportUiState())
    val uiState: StateFlow<ExportUiState> = _uiState.asStateFlow()

    init {
        loadSavedFiles()
    }

    fun loadSavedFiles() {
        viewModelScope.launch(Dispatchers.IO) {
            _uiState.update { it.copy(isLoading = true) }
            val list = storage.getSavedDecklists(_uiState.value.searchQuery)
            _uiState.update { it.copy(isLoading = false, files = list) }
        }
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        loadSavedFiles()
    }

    fun exportDeck(deck: DeckDto, onExported: () -> Unit = {}) {
        viewModelScope.launch(Dispatchers.IO) {
            _uiState.update { it.copy(isLoading = true, errorMessage = null, successMessage = null) }
            storage.exportDeckToPng(deck, tokenManager.getUsername())
                .onSuccess { file ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            successMessage = "Decklist berhasil disimpan ke galeri: ${file.displayName}"
                        )
                    }
                    loadSavedFiles()
                    launch(Dispatchers.Main) { onExported() }
                }
                .onFailure { err ->
                    _uiState.update { it.copy(isLoading = false, errorMessage = err.message) }
                }
        }
    }

    fun renameFile(item: LocalDecklistFile, newName: String) {
        viewModelScope.launch(Dispatchers.IO) {
            storage.renameDecklist(item, newName)
                .onSuccess {
                    _uiState.update { it.copy(successMessage = "Nama berkas lokal diperbarui") }
                    loadSavedFiles()
                }
                .onFailure { err ->
                    _uiState.update { it.copy(errorMessage = err.message) }
                }
        }
    }

    fun deleteFile(item: LocalDecklistFile) {
        viewModelScope.launch(Dispatchers.IO) {
            storage.deleteDecklist(item)
                .onSuccess {
                    _uiState.update { it.copy(successMessage = "Berkas PNG lokal dihapus") }
                    loadSavedFiles()
                }
                .onFailure { err ->
                    _uiState.update { it.copy(errorMessage = err.message) }
                }
        }
    }

    fun clearMessages() {
        _uiState.update { it.copy(errorMessage = null, successMessage = null) }
    }

    companion object {
        fun provideFactory(
            storage: LocalDecklistStorage,
            tokenManager: TokenManager
        ): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return ExportViewModel(storage, tokenManager) as T
            }
        }
    }
}
