package com.example.ucppam.ui.screens.decks

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.ucppam.data.model.CardDto
import com.example.ucppam.viewmodel.DeckUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DeckEditorScreen(
    uiState: DeckUiState,
    availableCards: List<CardDto>,
    onNameChange: (String) -> Unit,
    onFormatChange: (String) -> Unit,
    onCoverUriChange: (String?) -> Unit,
    onAddCard: (CardDto) -> Unit,
    onDecrementCard: (String) -> Unit,
    onSaveClick: () -> Unit,
    onNavigateBack: () -> Unit
) {
    val context = LocalContext.current
    val formats = listOf("Standard", "Expanded", "GLC")
    var cardSearch by remember { mutableStateOf("") }

    // Android System Photo Picker (REQ-303)
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {
                // Beberapa provider galeri hanya memberikan izin URI sementara
            }
            onCoverUriChange(uri.toString())
        }
    }

    val filteredCatalog = remember(availableCards, cardSearch) {
        if (cardSearch.isBlank()) availableCards
        else availableCards.filter {
            it.name.contains(cardSearch, ignoreCase = true) ||
                    it.cardCode.contains(cardSearch, ignoreCase = true)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(if (uiState.editingDeckId == null) "Rakit Deck Baru" else "Ubah Komposisi Deck")
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                },
                actions = {
                    TextButton(onClick = onSaveClick, enabled = !uiState.isLoading) {
                        Text("SIMPAN", fontWeight = FontWeight.Bold)
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(bottom = 32.dp)
        ) {
            item {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (!uiState.draftCoverUri.isNullOrBlank()) {
                        AsyncImage(
                            model = Uri.parse(uiState.draftCoverUri),
                            contentDescription = "Cover Deck",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .size(84.dp)
                                .clip(RoundedCornerShape(10.dp))
                        )
                    } else {
                        Box(
                            modifier = Modifier
                                .size(84.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.secondaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Image, contentDescription = null)
                        }
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        OutlinedButton(onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        }) {
                            Icon(Icons.Default.PhotoLibrary, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Pilih Cover dari Galeri")
                        }
                        if (uiState.draftCoverUri != null) {
                            TextButton(onClick = { onCoverUriChange(null) }) {
                                Text("Hapus Cover", color = MaterialTheme.colorScheme.error)
                            }
                        }
                    }
                }
            }

            item {
                OutlinedTextField(
                    value = uiState.draftDeckName,
                    onValueChange = onNameChange,
                    label = { Text("Nama Deck (contoh: Mega Lucario Control)") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        formats.forEach { fmt ->
                            FilterChip(
                                selected = uiState.draftFormat == fmt,
                                onClick = { onFormatChange(fmt) },
                                label = { Text(fmt) }
                            )
                        }
                    }
                    AssistChip(
                        onClick = {},
                        label = {
                            Text(
                                text = "${uiState.draftTotalCards} / 60 Kartu",
                                fontWeight = FontWeight.Bold
                            )
                        }
                    )
                }
            }

            uiState.errorMessage?.let { err ->
                item {
                    Text(err, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                }
            }

            // Daftar kartu yang sudah masuk ke dalam deck
            item {
                Text(
                    text = "Komposisi Kartu Terpilih (${uiState.draftCards.size} jenis)",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }

            if (uiState.draftCards.isEmpty()) {
                item {
                    Text(
                        "Belum ada kartu dipilih. Pilih dari katalog di bawah.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                items(uiState.draftCards, key = { it.cardCode }) { item ->
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(item.name, fontWeight = FontWeight.SemiBold)
                                Text(
                                    "${item.cardCode} • ${item.supertype}",
                                    style = MaterialTheme.typography.bodySmall
                                )
                            }
                            IconButton(onClick = { onDecrementCard(item.cardCode) }) {
                                Icon(Icons.Default.RemoveCircleOutline, contentDescription = "Kurangi")
                            }
                            Text("${item.quantity}x", fontWeight = FontWeight.Bold)
                            IconButton(onClick = {
                                availableCards.find { it.cardCode == item.cardCode }?.let { onAddCard(it) }
                            }) {
                                Icon(Icons.Default.AddCircleOutline, contentDescription = "Tambah")
                            }
                        }
                    }
                }
            }

            item {
                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                Text(
                    text = "Tambah Kartu dari Katalog",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(6.dp))
                OutlinedTextField(
                    value = cardSearch,
                    onValueChange = { cardSearch = it },
                    placeholder = { Text("Filter nama/kode kartu...") },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            items(filteredCatalog, key = { it.cardId ?: it.cardCode }) { card ->
                ListItem(
                    headlineContent = { Text(card.name, fontWeight = FontWeight.Medium) },
                    supportingContent = { Text("${card.cardCode} • ${card.supertype} (${card.energyType})") },
                    trailingContent = {
                        FilledTonalIconButton(onClick = { onAddCard(card) }) {
                            Icon(Icons.Default.Add, contentDescription = "Masukkan ke Deck")
                        }
                    }
                )
                HorizontalDivider()
            }
        }
    }
}
