package com.example.ucppam.ui.screens.cards

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import com.example.ucppam.data.model.CardDto
import com.example.ucppam.viewmodel.CardUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CardCatalogScreen(
    uiState: CardUiState,
    isAdmin: Boolean,
    onSearchChange: (String) -> Unit,
    onSupertypeChange: (String) -> Unit,
    onEnergyChange: (String) -> Unit,
    onRefresh: () -> Unit,
    onCardClick: (CardDto) -> Unit,
    onAddCardClick: () -> Unit,
    onEditCardClick: (CardDto) -> Unit,
    onDeleteCardClick: (String) -> Unit
) {
    val supertypes = listOf("Semua", "Pokémon", "Trainer", "Energy")
    val energyTypes = listOf("Semua", "Fighting", "Lightning", "Fire", "Water", "Grass", "Psychic", "Darkness", "Metal", "Dragon", "Colorless")
    var cardToDelete by remember { mutableStateOf<CardDto?>(null) }

    if (cardToDelete != null) {
        AlertDialog(
            onDismissRequest = { cardToDelete = null },
            title = { Text("Hapus Kartu?") },
            text = { Text("Kartu \"${cardToDelete?.name}\" (${cardToDelete?.cardCode}) akan dihapus dari katalog master.") },
            confirmButton = {
                TextButton(onClick = {
                    cardToDelete?.cardId?.let { onDeleteCardClick(it) }
                    cardToDelete = null
                }) {
                    Text("Hapus", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { cardToDelete = null }) { Text("Batal") }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Katalog Kartu Pokémon TCG") },
                actions = {
                    IconButton(onClick = onRefresh) {
                        Icon(Icons.Default.Refresh, contentDescription = "Muat Ulang")
                    }
                }
            )
        },
        floatingActionButton = {
            if (isAdmin) {
                FloatingActionButton(onClick = onAddCardClick) {
                    Icon(Icons.Default.Add, contentDescription = "Tambah Kartu")
                }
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
                placeholder = { Text("Cari nama kartu, kode (SVP-001), atau set...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (uiState.searchQuery.isNotEmpty()) {
                        IconButton(onClick = { onSearchChange("") }) {
                            Icon(Icons.Default.Close, contentDescription = "Hapus pencarian")
                        }
                    }
                },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(8.dp))

            // Filter Kategori (Supertype)
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(supertypes) { type ->
                    FilterChip(
                        selected = uiState.selectedSupertype == type,
                        onClick = { onSupertypeChange(type) },
                        label = { Text(type) }
                    )
                }
            }

            // Filter Tipe Energi
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(energyTypes) { energy ->
                    FilterChip(
                        selected = uiState.selectedEnergyType == energy,
                        onClick = { onEnergyChange(energy) },
                        label = { Text(energy) }
                    )
                }
            }

            uiState.errorMessage?.let {
                Text(
                    text = it,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(vertical = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            if (uiState.isLoading) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            } else if (uiState.cards.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Tidak ada kartu yang cocok dengan filter.", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 80.dp)
                ) {
                    items(uiState.cards, key = { it.cardId ?: it.cardCode }) { card ->
                        CardItemRow(
                            card = card,
                            isAdmin = isAdmin,
                            onClick = { onCardClick(card) },
                            onEdit = { onEditCardClick(card) },
                            onDelete = { cardToDelete = card }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CardItemRow(
    card: CardDto,
    isAdmin: Boolean,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = card.imageUrl,
                contentDescription = card.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .width(64.dp)
                    .height(90.dp)
                    .clip(RoundedCornerShape(6.dp))
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = card.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${card.cardCode} • ${card.setName}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    AssistChip(onClick = {}, label = { Text(card.supertype) })
                    AssistChip(onClick = {}, label = { Text(card.energyType) })
                }
            }

            if (isAdmin) {
                Column {
                    IconButton(onClick = onEdit) {
                        Icon(Icons.Default.Edit, contentDescription = "Ubah Kartu")
                    }
                    IconButton(onClick = onDelete) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = "Hapus Kartu",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}
