package com.example.kasku.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.kasku.data.model.KategoriDto
import com.example.kasku.ui.components.DeleteConfirmDialog
import com.example.kasku.ui.components.EmptyStateView
import com.example.kasku.ui.components.KasKuSearchBar
import com.example.kasku.ui.components.LoadingView
import com.example.kasku.ui.navigation.MainScaffold
import com.example.kasku.ui.navigation.Routes
import com.example.kasku.ui.theme.PemasukanGreen
import com.example.kasku.ui.theme.PengeluaranRed
import com.example.kasku.viewmodel.AppViewModelProvider
import com.example.kasku.viewmodel.KategoriViewModel

@Composable
fun KategoriScreen(
    navController: NavController,
    onLogout: () -> Unit,
    viewModel: KategoriViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    var showForm by remember { mutableStateOf(false) }
    var editingItem by remember { mutableStateOf<KategoriDto?>(null) }
    var deletingItem by remember { mutableStateOf<KategoriDto?>(null) }

    LaunchedEffect(uiState.errorMessage, uiState.infoMessage) {
        val msg = uiState.errorMessage ?: uiState.infoMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearMessages()
        }
    }

    MainScaffold(
        title = "Kelola Kategori (Admin)",
        currentRoute = Routes.KATEGORI,
        role = "admin",
        navController = navController,
        onLogout = onLogout,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(onClick = {
                editingItem = null
                showForm = true
            }) {
                Icon(Icons.Default.Add, contentDescription = "Tambah Kategori")
            }
        }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            KasKuSearchBar(
                query = uiState.query,
                onQueryChange = viewModel::onQueryChange,
                placeholder = "Cari nama atau deskripsi kategori..."
            )
            Spacer(modifier = Modifier.height(12.dp))

            when {
                uiState.isLoading && uiState.items.isEmpty() -> LoadingView()
                uiState.items.isEmpty() -> EmptyStateView("Kategori tidak ditemukan.")
                else -> {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(uiState.items, key = { it.id }) { item ->
                            Card(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            text = item.nama,
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.SemiBold
                                        )
                                        Text(
                                            text = item.jenis.replaceFirstChar { it.uppercase() },
                                            color = if (item.jenis == "pemasukan") PemasukanGreen else PengeluaranRed,
                                            style = MaterialTheme.typography.bodySmall,
                                            fontWeight = FontWeight.Medium
                                        )
                                        if (!item.deskripsi.isNullOrBlank()) {
                                            Text(
                                                text = item.deskripsi,
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    Row {
                                        IconButton(onClick = {
                                            editingItem = item
                                            showForm = true
                                        }) {
                                            Icon(Icons.Default.Edit, contentDescription = "Edit")
                                        }
                                        IconButton(onClick = { deletingItem = item }) {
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
    }

    if (showForm) {
        KategoriFormDialog(
            initial = editingItem,
            isSaving = uiState.isSaving,
            onDismiss = { showForm = false },
            onSave = { nama, jenis, deskripsi ->
                viewModel.saveKategori(editingItem?.id, nama, jenis, deskripsi) {
                    showForm = false
                }
            }
        )
    }

    deletingItem?.let { item ->
        DeleteConfirmDialog(
            message = "Hapus kategori \"${item.nama}\"?",
            onConfirm = {
                viewModel.deleteKategori(item.id)
                deletingItem = null
            },
            onDismiss = { deletingItem = null }
        )
    }
}

@Composable
private fun KategoriFormDialog(
    initial: KategoriDto?,
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onSave: (String, String, String) -> Unit
) {
    var nama by remember { mutableStateOf(initial?.nama ?: "") }
    var jenis by remember { mutableStateOf(initial?.jenis ?: "pengeluaran") }
    var deskripsi by remember { mutableStateOf(initial?.deskripsi ?: "") }
    var errorNama by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Tambah Kategori" else "Ubah Kategori") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = nama,
                    onValueChange = {
                        nama = it
                        errorNama = null
                    },
                    label = { Text("Nama Kategori") },
                    isError = errorNama != null,
                    supportingText = errorNama?.let { msg -> { Text(msg) } },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = jenis == "pemasukan",
                        onClick = { jenis = "pemasukan" },
                        label = { Text("Pemasukan") }
                    )
                    FilterChip(
                        selected = jenis == "pengeluaran",
                        onClick = { jenis = "pengeluaran" },
                        label = { Text("Pengeluaran") }
                    )
                }
                OutlinedTextField(
                    value = deskripsi,
                    onValueChange = { deskripsi = it },
                    label = { Text("Deskripsi (opsional)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                enabled = !isSaving,
                onClick = {
                    if (nama.trim().isEmpty()) {
                        errorNama = "Nama kategori wajib diisi."
                    } else {
                        onSave(nama, jenis, deskripsi)
                    }
                }
            ) {
                Text(if (isSaving) "Menyimpan..." else "Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Batal") }
        }
    )
}