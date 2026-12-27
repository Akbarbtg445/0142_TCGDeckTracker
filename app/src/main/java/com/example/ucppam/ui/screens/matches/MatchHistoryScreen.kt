package com.example.ucppam.ui.screens.matches

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ucppam.data.model.DeckDto
import com.example.ucppam.data.model.MatchHistoryDto
import com.example.ucppam.viewmodel.MatchUiState
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MatchHistoryScreen(
    uiState: MatchUiState,
    userDecks: List<DeckDto>,
    onSearchChange: (String) -> Unit,
    onResultFilterChange: (String) -> Unit,
    onRefresh: () -> Unit,
    onAddMatchClick: () -> Unit,
    onEditMatchClick: (MatchHistoryDto) -> Unit,
    onDeleteMatchClick: (String) -> Unit
) {
    val resultFilters = listOf("Semua", "WIN", "LOSS", "DRAW")
    var matchToDelete by remember { mutableStateOf<MatchHistoryDto?>(null) }
    val deckNameMap = remember(userDecks) { userDecks.associate { (it.deckId ?: "") to it.deckName } }

    if (matchToDelete != null) {
        AlertDialog(
            onDismissRequest = { matchToDelete = null },
            title = { Text("Hapus Catatan Pertandingan?") },
            text = { Text("Catatan melawan ${matchToDelete?.opponentDeck} di ${matchToDelete?.tournamentName} akan dihapus.") },
            confirmButton = {
                TextButton(onClick = {
                    matchToDelete?.matchId?.let { onDeleteMatchClick(it) }
                    matchToDelete = null
                }) {
                    Text("Hapus", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { matchToDelete = null }) { Text("Batal") }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Riwayat Turnamen & Win Rate") },
                actions = {
                    IconButton(onClick = onRefresh) {
                        Icon(Icons.Default.Refresh, contentDescription = "Muat Ulang")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddMatchClick) {
                Icon(Icons.Default.Add, contentDescription = "Catat Pertandingan")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {
            // Kartu Statistik Win Rate (REQ-404)
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Total Win Rate", style = MaterialTheme.typography.labelLarge)
                        Text(
                            text = String.format(Locale.getDefault(), "%.1f%%", uiState.winRatePercent),
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = "${uiState.totalWins}W - ${uiState.totalLosses}L - ${uiState.totalDraws}D",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text("Cari turnamen atau deck lawan...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(6.dp))

            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(resultFilters) { filter ->
                    FilterChip(
                        selected = uiState.selectedResultFilter == filter,
                        onClick = { onResultFilterChange(filter) },
                        label = { Text(filter) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (uiState.isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else if (uiState.matches.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Belum ada catatan pertandingan.")
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 80.dp)
                ) {
                    items(uiState.matches, key = { it.matchId ?: it.hashCode() }) { match ->
                        val usedDeckName = deckNameMap[match.deckId] ?: "Deck Terpilih"
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onEditMatchClick(match) }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        AssistChip(onClick = {}, label = { Text(match.result, fontWeight = FontWeight.Bold) })
                                        Text(
                                            text = "vs ${match.opponentDeck}",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Text(
                                        text = "${match.tournamentName} • Deck: $usedDeckName",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    if (match.notes.isNotBlank()) {
                                        Text(
                                            text = "Catatan: ${match.notes}",
                                            style = MaterialTheme.typography.bodySmall
                                        )
                                    }
                                }
                                IconButton(onClick = { matchToDelete = match }) {
                                    Icon(
                                        Icons.Default.Delete,
                                        contentDescription = "Hapus",
                                        tint = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
