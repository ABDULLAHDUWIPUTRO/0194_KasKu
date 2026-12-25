package com.example.kasku.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.kasku.data.model.DompetDto
import com.example.kasku.ui.components.DeleteConfirmDialog
import com.example.kasku.ui.components.EmptyStateView
import com.example.kasku.ui.components.KasKuSearchBar
import com.example.kasku.ui.components.LoadingView
import com.example.kasku.ui.navigation.MainScaffold
import com.example.kasku.ui.navigation.Routes
import com.example.kasku.ui.util.Validators
import com.example.kasku.ui.util.formatRupiah
import com.example.kasku.viewmodel.AppViewModelProvider
import com.example.kasku.viewmodel.DompetViewModel

@Composable
fun DompetScreen(
    navController: NavController,
    onLogout: () -> Unit,
    viewModel: DompetViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    var showForm by remember { mutableStateOf(false) }
    var editingItem by remember { mutableStateOf<DompetDto?>(null) }
    var deletingItem by remember { mutableStateOf<DompetDto?>(null) }

    LaunchedEffect(uiState.errorMessage, uiState.infoMessage) {
        val msg = uiState.errorMessage ?: uiState.infoMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearMessages()
        }
    }

    MainScaffold(
        title = "Dompet",
        currentRoute = Routes.DOMPET,
        role = "pengguna",
        navController = navController,
        onLogout = onLogout,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(onClick = {
                editingItem = null
                showForm = true
            }) {
                Icon(Icons.Default.Add, contentDescription = "Tambah Dompet")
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
                placeholder = "Cari nama dompet..."
            )
            Spacer(modifier = Modifier.height(12.dp))

            when {
                uiState.isLoading && uiState.items.isEmpty() -> LoadingView()
                uiState.items.isEmpty() -> EmptyStateView("Belum ada dompet. Tekan + untuk menambah.")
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
                                            text = item.jenisDompet,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.secondary
                                        )
                                        Text(
                                            text = formatRupiah(item.saldo),
                                            style = MaterialTheme.typography.titleSmall,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        if (!item.catatan.isNullOrBlank()) {
                                            Text(
                                                text = item.catatan,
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
        DompetFormDialog(
            initial = editingItem,
            isSaving = uiState.isSaving,
            onDismiss = { showForm = false },
            onSave = { nama, jenis, saldo, catatan ->
                viewModel.saveDompet(editingItem?.id, nama, jenis, saldo, catatan) {
                    showForm = false
                }
            }
        )
    }

    deletingItem?.let { item ->
        DeleteConfirmDialog(
            message = "Hapus dompet \"${item.nama}\"?",
            onConfirm = {
                viewModel.deleteDompet(item.id)
                deletingItem = null
            },
            onDismiss = { deletingItem = null }
        )
    }
}

@Composable
private fun DompetFormDialog(
    initial: DompetDto?,
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String) -> Unit
) {
    val jenisList = listOf("Tunai", "Bank", "E-Wallet")
    var nama by remember { mutableStateOf(initial?.nama ?: "") }
    var jenis by remember { mutableStateOf(initial?.jenisDompet ?: "Tunai") }
    var saldo by remember {
        mutableStateOf(if (initial != null) initial.saldo.toLong().toString() else "0")
    }
    var catatan by remember { mutableStateOf(initial?.catatan ?: "") }
    var errNama by remember { mutableStateOf<String?>(null) }
    var errSaldo by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Tambah Dompet" else "Ubah Dompet") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = nama,
                    onValueChange = {
                        nama = it
                        errNama = null
                    },
                    label = { Text("Nama Dompet") },
                    isError = errNama != null,
                    supportingText = errNama?.let { msg -> { Text(msg) } },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    jenisList.forEach { opsi ->
                        FilterChip(
                            selected = jenis == opsi,
                            onClick = { jenis = opsi },
                            label = { Text(opsi) }
                        )
                    }
                }
                OutlinedTextField(
                    value = saldo,
                    onValueChange = {
                        saldo = it
                        errSaldo = null
                    },
                    label = { Text("Saldo (Rp)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    isError = errSaldo != null,
                    supportingText = errSaldo?.let { msg -> { Text(msg) } },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = catatan,
                    onValueChange = { catatan = it },
                    label = { Text("Catatan (opsional)") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(
                enabled = !isSaving,
                onClick = {
                    var valid = true
                    if (nama.trim().isEmpty()) {
                        errNama = "Nama dompet wajib diisi."
                        valid = false
                    }
                    if (Validators.parseNonNegativeDouble(saldo) == null) {
                        errSaldo = "Saldo harus angka >= 0."
                        valid = false
                    }
                    if (valid) onSave(nama, jenis, saldo, catatan)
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