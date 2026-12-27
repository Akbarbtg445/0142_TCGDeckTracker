package com.example.ucppam.ui.screens.export

import android.content.Intent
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.ucppam.data.local.LocalDecklistFile
import com.example.ucppam.viewmodel.ExportUiState

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SavedDecklistsScreen(
    uiState: ExportUiState,
    onSearchChange: (String) -> Unit,
    onRefresh: () -> Unit,
    onRenameFile: (LocalDecklistFile, String) -> Unit,
    onDeleteFile: (LocalDecklistFile) -> Unit
) {
    val context = LocalContext.current
    var fileToPreview by remember { mutableStateOf<LocalDecklistFile?>(null) }
    var fileToRename by remember { mutableStateOf<LocalDecklistFile?>(null) }
    var renameText by remember { mutableStateOf("") }
    var fileToDelete by remember { mutableStateOf<LocalDecklistFile?>(null) }

    if (fileToPreview != null) {
        AlertDialog(
            onDismissRequest = { fileToPreview = null },
            title = { Text(fileToPreview!!.displayName, style = MaterialTheme.typography.titleSmall) },
            text = {
                AsyncImage(
                    model = fileToPreview!!.uri,
                    contentDescription = "Preview PNG",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 380.dp)
                )
            },
            confirmButton = {
                TextButton(onClick = { fileToPreview = null }) { Text("Tutup") }
            }
        )
    }

    if (fileToRename != null) {
        AlertDialog(
            onDismissRequest = { fileToRename = null },
            title = { Text("Ubah Nama Berkas PNG") },
            text = {
                OutlinedTextField(
                    value = renameText,
                    onValueChange = { renameText = it },
                    label = { Text("Nama berkas baru") },
                    singleLine = true
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onRenameFile(fileToRename!!, renameText)
                    fileToRename = null
                }) { Text("Simpan") }
            },
            dismissButton = {
                TextButton(onClick = { fileToRename = null }) { Text("Batal") }
            }
        )
    }

    if (fileToDelete != null) {
        AlertDialog(
            onDismissRequest = { fileToDelete = null },
            title = { Text("Hapus Berkas PNG?") },
            text = { Text("Berkas \"${fileToDelete?.displayName}\" akan dihapus dari penyimpanan lokal.") },
            confirmButton = {
                TextButton(onClick = {
                    onDeleteFile(fileToDelete!!)
                    fileToDelete = null
                }) {
                    Text("Hapus", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { fileToDelete = null }) { Text("Batal") }
            }
        )
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Berkas Decklist PNG Lokal") },
                actions = {
                    IconButton(onClick = onRefresh) {
                        Icon(Icons.Default.Refresh, contentDescription = "Muat Ulang")
                    }
                }
            )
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
                placeholder = { Text("Cari nama file PNG tersimpan...") },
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

            if (uiState.files.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        "Belum ada berkas PNG lokal. Ekspor deck Anda melalui tombol unduh di menu My Decks.",
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    items(uiState.files, key = { it.id }) { item ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { fileToPreview = item }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                AsyncImage(
                                    model = item.uri,
                                    contentDescription = item.displayName,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(RoundedCornerShape(6.dp))
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = item.displayName,
                                    style = MaterialTheme.typography.bodyMedium,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(onClick = {
                                    val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "image/png"
                                        putExtra(Intent.EXTRA_STREAM, item.uri)
                                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                    }
                                    context.startActivity(Intent.createChooser(shareIntent, "Bagikan Decklist PNG"))
                                }) {
                                    Icon(Icons.Default.Share, contentDescription = "Bagikan")
                                }
                                IconButton(onClick = {
                                    renameText = item.displayName.removeSuffix(".png")
                                    fileToRename = item
                                }) {
                                    Icon(Icons.Default.Edit, contentDescription = "Ubah Nama")
                                }
                                IconButton(onClick = { fileToDelete = item }) {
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
