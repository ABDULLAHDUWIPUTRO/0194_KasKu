package com.example.kasku.ui.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.kasku.data.model.TransaksiDto
import com.example.kasku.ui.components.DeleteConfirmDialog
import com.example.kasku.ui.components.EmptyStateView
import com.example.kasku.ui.components.KasKuSearchBar
import com.example.kasku.ui.components.LoadingView
import com.example.kasku.ui.navigation.MainScaffold
import com.example.kasku.ui.navigation.Routes
import com.example.kasku.ui.theme.PemasukanGreen
import com.example.kasku.ui.theme.PengeluaranRed
import com.example.kasku.ui.util.formatRupiah
import com.example.kasku.ui.util.formatTanggalIndo
import com.example.kasku.viewmodel.AppViewModelProvider
import com.example.kasku.viewmodel.TransaksiViewModel

@Composable
fun TransaksiScreen(
    navController: NavController,
    onLogout: () -> Unit,
    viewModel: TransaksiViewModel = viewModel(factory = AppViewModelProvider.Factory),
    topBarActions: @Composable (List<TransaksiDto>) -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    var showForm by remember { mutableStateOf(false) }
    var editingItem by remember { mutableStateOf<TransaksiDto?>(null) }
    var detailItem by remember { mutableStateOf<TransaksiDto?>(null) }
    var deletingItem by remember { mutableStateOf<TransaksiDto?>(null) }

    LaunchedEffect(Unit) {
        viewModel.loadAll()
    }

    LaunchedEffect(uiState.errorMessage, uiState.infoMessage) {
        val msg = uiState.errorMessage ?: uiState.infoMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearMessages()
        }
    }

    MainScaffold(
        title = "Transaksi",
        currentRoute = Routes.TRANSAKSI,
        role = "pengguna",
        navController = navController,
        onLogout = onLogout,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        actions = { topBarActions(uiState.items) },
        floatingActionButton = {
            FloatingActionButton(onClick = {
                editingItem = null
                showForm = true
            }) {
                Icon(Icons.Default.Add, contentDescription = "Tambah Transaksi")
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
                placeholder = "Cari kategori, dompet, atau catatan..."
            )
            Spacer(modifier = Modifier.height(12.dp))

            when {
                uiState.isLoading && uiState.items.isEmpty() -> LoadingView()
                uiState.items.isEmpty() -> EmptyStateView("Transaksi tidak ditemukan.")
                else -> {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(uiState.items, key = { it.id }) { trx ->
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { detailItem = trx }
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(trx.namaKategori, fontWeight = FontWeight.SemiBold)
                                        Text(
                                            "${trx.namaDompet} • ${formatTanggalIndo(trx.tanggal)}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        if (!trx.catatan.isNullOrBlank()) {
                                            Text(
                                                trx.catatan,
                                                style = MaterialTheme.typography.bodySmall,
                                                maxLines = 1
                                            )
                                        }
                                    }
                                    Text(
                                        text = (if (trx.jenis == "pemasukan") "+ " else "- ") + formatRupiah(trx.nominal),
                                        color = if (trx.jenis == "pemasukan") PemasukanGreen else PengeluaranRed,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    detailItem?.let { trx ->
        AlertDialog(
            onDismissRequest = { detailItem = null },
            title = { Text("Detail Transaksi") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Jenis: ${trx.jenis.replaceFirstChar { it.uppercase() }}")
                    Text("Kategori: ${trx.namaKategori}")
                    Text("Dompet: ${trx.namaDompet}")
                    Text("Nominal: ${formatRupiah(trx.nominal)}", fontWeight = FontWeight.Bold)
                    Text("Tanggal: ${formatTanggalIndo(trx.tanggal)}")
                    Text("Catatan: ${trx.catatan ?: "-"}")
                }
            },
            confirmButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = {
                        deletingItem = trx
                        detailItem = null
                    }) {
                        Text("Hapus", color = MaterialTheme.colorScheme.error)
                    }
                    Button(onClick = {
                        editingItem = trx
                        detailItem = null
                        showForm = true
                    }) {
                        Text("Ubah")
                    }
                }
            },
            dismissButton = {
                TextButton(onClick = { detailItem = null }) { Text("Tutup") }
            }
        )
    }

    if (showForm) {
        TransaksiFormDialog(
            initial = editingItem,
            dompetList = uiState.dompetList,
            kategoriList = uiState.kategoriList,
            isSaving = uiState.isSaving,
            onDismiss = { showForm = false },
            onSave = { dompetId, kategoriId, jenis, nominal, tanggal, catatan ->
                viewModel.saveTransaksi(editingItem?.id, dompetId, kategoriId, jenis, nominal, tanggal, catatan) {
                    showForm = false
                }
            }
        )
    }

    deletingItem?.let { trx ->
        DeleteConfirmDialog(
            message = "Hapus transaksi ${trx.namaKategori} (${formatRupiah(trx.nominal)})?",
            onConfirm = {
                viewModel.deleteTransaksi(trx.id)
                deletingItem = null
            },
            onDismiss = { deletingItem = null }
        )
    }
}