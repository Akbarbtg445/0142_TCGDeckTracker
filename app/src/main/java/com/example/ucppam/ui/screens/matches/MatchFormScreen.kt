package com.example.ucppam.ui.screens.matches

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.ucppam.data.model.DeckDto
import com.example.ucppam.data.model.MatchHistoryDto
import com.example.ucppam.viewmodel.MatchUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MatchFormScreen(
    uiState: MatchUiState,
    userDecks: List<DeckDto>,
    matchToEdit: MatchHistoryDto?,
    onSaveClick: (
        matchId: String?,
        deckId: String,
        tournamentName: String,
        opponentDeck: String,
        result: String,
        notes: String
    ) -> Unit,
    onNavigateBack: () -> Unit
) {
    var selectedDeckId by remember {
        mutableStateOf(matchToEdit?.deckId ?: userDecks.firstOrNull()?.deckId.orEmpty())
    }
    var expandedDeck by remember { mutableStateOf(false) }
    var tournamentName by remember { mutableStateOf(matchToEdit?.tournamentName ?: "") }
    var opponentDeck by remember { mutableStateOf(matchToEdit?.opponentDeck ?: "") }
    var result by remember { mutableStateOf(matchToEdit?.result ?: "WIN") }
    var notes by remember { mutableStateOf(matchToEdit?.notes ?: "") }

    val selectedDeckName = userDecks.find { it.deckId == selectedDeckId }?.deckName
        ?: if (userDecks.isEmpty()) "Buat deck terlebih dahulu di menu My Decks" else "Pilih Deck"

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (matchToEdit == null) "Catat Hasil Pertandingan" else "Ubah Catatan Pertandingan") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ExposedDropdownMenuBox(
                expanded = expandedDeck,
                onExpandedChange = { if (userDecks.isNotEmpty()) expandedDeck = !expandedDeck }
            ) {
                OutlinedTextField(
                    value = selectedDeckName,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Deck yang Digunakan") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedDeck) },
                    modifier = Modifier
                        .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                        .fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = expandedDeck,
                    onDismissRequest = { expandedDeck = false }
                ) {
                    userDecks.forEach { deck ->
                        DropdownMenuItem(
                            text = { Text("${deck.deckName} (${deck.format})") },
                            onClick = {
                                selectedDeckId = deck.deckId.orEmpty()
                                expandedDeck = false
                            }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = tournamentName,
                onValueChange = { tournamentName = it },
                label = { Text("Nama Turnamen / Gym Battle") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = opponentDeck,
                onValueChange = { opponentDeck = it },
                label = { Text("Archetype Deck Lawan (contoh: Charizard ex)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Text("Hasil Pertandingan", style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("WIN", "LOSS", "DRAW").forEach { status ->
                    FilterChip(
                        selected = result == status,
                        onClick = { result = status },
                        label = { Text(status) }
                    )
                }
            }

            OutlinedTextField(
                value = notes,
                onValueChange = { notes = it },
                label = { Text("Catatan Evaluasi Pertandingan (opsional)") },
                minLines = 3,
                modifier = Modifier.fillMaxWidth()
            )

            uiState.errorMessage?.let { err ->
                Text(err, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }

            Button(
                onClick = {
                    onSaveClick(
                        matchToEdit?.matchId,
                        selectedDeckId,
                        tournamentName,
                        opponentDeck,
                        result,
                        notes
                    )
                },
                enabled = !uiState.isLoading && userDecks.isNotEmpty(),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                Text(if (matchToEdit == null) "Simpan Hasil Pertandingan" else "Simpan Perubahan")
            }
        }
    }
}
