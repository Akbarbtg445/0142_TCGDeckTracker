package com.example.ucppam.ui.screens.cards

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.ucppam.data.model.CardDto
import com.example.ucppam.viewmodel.CardUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CardFormScreen(
    uiState: CardUiState,
    cardToEdit: CardDto?,
    onSaveClick: (
        cardId: String?,
        cardCode: String,
        name: String,
        supertype: String,
        energyType: String,
        setName: String,
        rarity: String,
        imageUrl: String
    ) -> Unit,
    onNavigateBack: () -> Unit,
    onClearMessages: () -> Unit
) {
    var cardCode by remember { mutableStateOf(cardToEdit?.cardCode ?: "") }
    var name by remember { mutableStateOf(cardToEdit?.name ?: "") }
    var supertype by remember { mutableStateOf(cardToEdit?.supertype ?: "Pokémon") }
    var energyType by remember { mutableStateOf(cardToEdit?.energyType ?: "Fighting") }
    var setName by remember { mutableStateOf(cardToEdit?.setName ?: "") }
    var rarity by remember { mutableStateOf(cardToEdit?.rarity ?: "Double Rare") }
    var imageUrl by remember { mutableStateOf(cardToEdit?.imageUrl ?: "") }

    val supertypes = listOf("Pokémon", "Trainer", "Energy")
    val energyTypes = listOf("Fighting", "Lightning", "Fire", "Water", "Grass", "Psychic", "Darkness", "Metal", "Dragon", "Colorless")
    var expandedEnergy by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (cardToEdit == null) "Tambah Kartu Baru" else "Ubah Data Kartu") },
                navigationIcon = {
                    IconButton(onClick = {
                        onClearMessages()
                        onNavigateBack()
                    }) {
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
            if (imageUrl.startsWith("http")) {
                AsyncImage(
                    model = imageUrl,
                    contentDescription = "Preview Kartu",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .height(180.dp)
                        .align(Alignment.CenterHorizontally)
                        .clip(RoundedCornerShape(8.dp))
                )
            }

            OutlinedTextField(
                value = cardCode,
                onValueChange = { cardCode = it; onClearMessages() },
                label = { Text("Kode Kartu (contoh: SVP-001)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = name,
                onValueChange = { name = it; onClearMessages() },
                label = { Text("Nama Kartu (contoh: Mega Lucario ex)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Text("Kategori Kartu (Supertype)", style = MaterialTheme.typography.labelLarge)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                supertypes.forEach { item ->
                    FilterChip(
                        selected = supertype == item,
                        onClick = { supertype = item },
                        label = { Text(item) }
                    )
                }
            }

            ExposedDropdownMenuBox(
                expanded = expandedEnergy,
                onExpandedChange = { expandedEnergy = !expandedEnergy }
            ) {
                OutlinedTextField(
                    value = energyType,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Tipe Energi") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedEnergy) },
                    modifier = Modifier
                        .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                        .fillMaxWidth()
                )
                ExposedDropdownMenu(
                    expanded = expandedEnergy,
                    onDismissRequest = { expandedEnergy = false }
                ) {
                    energyTypes.forEach { energy ->
                        DropdownMenuItem(
                            text = { Text(energy) },
                            onClick = {
                                energyType = energy
                                expandedEnergy = false
                            }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = setName,
                onValueChange = { setName = it; onClearMessages() },
                label = { Text("Nama Set / Ekspansi (contoh: Evolusi Mega M-P)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = rarity,
                onValueChange = { rarity = it; onClearMessages() },
                label = { Text("Kelangkaan / Rarity (contoh: Double Rare, Promo)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = imageUrl,
                onValueChange = { imageUrl = it; onClearMessages() },
                label = { Text("URL Gambar Kartu (https://...)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            uiState.errorMessage?.let { error ->
                Text(text = error, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
            }

            Button(
                onClick = {
                    onSaveClick(
                        cardToEdit?.cardId,
                        cardCode,
                        name,
                        supertype,
                        energyType,
                        setName,
                        rarity,
                        imageUrl
                    )
                },
                enabled = !uiState.isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp)
            ) {
                if (uiState.isLoading) {
                    CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                } else {
                    Text(if (cardToEdit == null) "Simpan Kartu Baru" else "Simpan Perubahan")
                }
            }
        }
    }
}
