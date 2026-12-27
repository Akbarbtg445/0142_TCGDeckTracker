package com.example.ucppam.ui.screens.decks

import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.ucppam.data.model.DeckDto
import com.example.ucppam.viewmodel.DeckUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeckListScreen(
    uiState: DeckUiState,
    onSearchChange: (String) -> Unit,
    onRefresh: () -> Unit,
    onCreateDeckClick: () -> Unit,
    onEditDeckClick: (DeckDto) -> Unit,
    onExportDeckClick: (DeckDto) -> Unit,
    onDeleteDeckClick: (String) -> Unit
) {
    var deckToDelete by remember { mutableStateOf<DeckDto?>(null) }

    if (deckToDelete != null) {
        AlertDialog(
            onDismissRequest = { deckToDelete = null },
            title = { Text("Hapus Deck?") },
            text = { Text("Deck \"${deckToDelete?.deckName}\" beserta riwayat pertandingan terkait akan dihapus.") },
            confirmButton = {
                TextButton(onClick = {
                    deckToDelete?.deckId?.let { onDeleteDeckClick(it) }
                    deckToDelete = null
                }) {
                    Text("Hapus", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { deckToDelete = null }) { Text("Batal") }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Koleksi Deck Saya") },
                actions = {
                    IconButton(onClick = onRefresh) {
                        Icon(Icons.Default.Refresh, contentDescription = "Muat Ulang")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onCreateDeckClick) {
                Icon(Icons.Default.Add, contentDescription = "Rakit Deck Baru")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {
            OutlinedTextField(
                value = uiState.searchQuery,
                onValueChange = onSearchChange,
                placeholder = { Text("Cari nama deck (contoh: Mega Lucario)...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            uiState.successMessage?.let {
                Spacer(modifier = Modifier.height(6.dp))
                Text(it, color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.bodySmall)
            }
            uiState.errorMessage?.let {
                Spacer(modifier = Modifier.height(6.dp))
                Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }

            Spacer(modifier = Modifier.height(12.dp))

            if (uiState.isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else if (uiState.decks.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Belum ada deck tersimpan. Tekan + untuk merakit deck baru.")
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 80.dp)
                ) {
                    items(uiState.decks, key = { it.deckId ?: it.deckName }) { deck ->
                        DeckCardRow(
                            deck = deck,
                            onEdit = { onEditDeckClick(deck) },
                            onExport = { onExportDeckClick(deck) },
                            onDelete = { deckToDelete = deck }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun DeckCardRow(
    deck: DeckDto,
    onEdit: () -> Unit,
    onExport: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onEdit)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (!deck.coverImageUri.isNullOrBlank()) {
                AsyncImage(
                    model = Uri.parse(deck.coverImageUri),
                    contentDescription = deck.deckName,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(68.dp)
                        .clip(RoundedCornerShape(8.dp))
                )
            } else {
                Box(
                    modifier = Modifier
                        .size(68.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(MaterialTheme.colorScheme.secondaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Default.Layers,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSecondaryContainer
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = deck.deckName,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Format: ${deck.format} • ${deck.totalCards}/60 Kartu",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            IconButton(onClick = onExport) {
                Icon(Icons.Default.Download, contentDescription = "Ekspor ke PNG")
            }
            IconButton(onClick = onEdit) {
                Icon(Icons.Default.Edit, contentDescription = "Ubah Deck")
            }
            IconButton(onClick = onDelete) {
                Icon(
                    Icons.Default.Delete,
                    contentDescription = "Hapus Deck",
                    tint = MaterialTheme.colorScheme.error
                )
            }
        }
    }
}
