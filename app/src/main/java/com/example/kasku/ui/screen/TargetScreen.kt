package com.example.kasku.ui.screen

import android.app.DatePickerDialog
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.kasku.data.model.DompetDto
import com.example.kasku.data.model.TargetDto
import com.example.kasku.ui.components.DeleteConfirmDialog
import com.example.kasku.ui.components.EmptyStateView
import com.example.kasku.ui.components.KasKuSearchBar
import com.example.kasku.ui.components.LoadingView
import com.example.kasku.ui.navigation.MainScaffold
import com.example.kasku.ui.navigation.Routes
import com.example.kasku.ui.theme.PemasukanGreen
import com.example.kasku.ui.util.Validators
import com.example.kasku.ui.util.formatRupiah
import com.example.kasku.ui.util.formatTanggalIndo
import com.example.kasku.ui.util.todayIsoDate
import com.example.kasku.viewmodel.AppViewModelProvider
import com.example.kasku.viewmodel.TargetViewModel
import java.util.Calendar
import java.util.Locale

@Composable
fun TargetScreen(
    navController: NavController,
    onLogout: () -> Unit,
    viewModel: TargetViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    var showForm by remember { mutableStateOf(false) }
    var editingItem by remember { mutableStateOf<TargetDto?>(null) }
    var deletingItem by remember { mutableStateOf<TargetDto?>(null) }

    LaunchedEffect(Unit) { viewModel.loadAll() }

    LaunchedEffect(uiState.errorMessage, uiState.infoMessage) {
        val msg = uiState.errorMessage ?: uiState.infoMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearMessages()
        }
    }

    MainScaffold(
        title = "Target Tabungan",
        currentRoute = Routes.TARGET,
        role = "pengguna",
        navController = navController,
        onLogout = onLogout,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(onClick = {
                editingItem = null
                showForm = true
            }) {
                Icon(Icons.Default.Add, contentDescription = "Tambah Target")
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
                placeholder = "Cari nama target tabungan..."
            )
            Spacer(modifier = Modifier.height(12.dp))

            when {
                uiState.isLoading && uiState.items.isEmpty() -> LoadingView()
                uiState.items.isEmpty() -> EmptyStateView("Belum ada target tabungan.")
                else -> {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(uiState.items, key = { it.id }) { item ->
                            val ratio = if (item.targetNominal > 0) (item.terkumpul / item.targetNominal).toFloat() else 0f
                            val progress = ratio.coerceIn(0f, 1f)
                            val pct = (ratio * 100).toInt()
                            Card(modifier = Modifier.fillMaxWidth()) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text(item.namaTarget, fontWeight = FontWeight.SemiBold)
                                            Text(
                                                "${item.namaDompet} • Tenggat ${formatTanggalIndo(item.tenggat)}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                            Text(
                                                text = item.status,
                                                style = MaterialTheme.typography.labelSmall,
                                                color = if (item.status == "Tercapai") PemasukanGreen else MaterialTheme.colorScheme.secondary,
                                                fontWeight = FontWeight.Medium
                                            )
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
                                    Spacer(modifier = Modifier.height(6.dp))
                                    LinearProgressIndicator(
                                        progress = { progress },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(8.dp)
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "${formatRupiah(item.terkumpul)} / ${formatRupiah(item.targetNominal)} ($pct%)",
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showForm) {
        TargetFormDialog(
            initial = editingItem,
            dompetList = uiState.dompetList,
            isSaving = uiState.isSaving,
            onDismiss = { showForm = false },
            onSave = { dompetId, nama, targetNom, terkumpul, tenggat, status ->
                viewModel.saveTarget(editingItem?.id, dompetId, nama, targetNom, terkumpul, tenggat, status) {
                    showForm = false
                }
            }
        )
    }

    deletingItem?.let { item ->
        DeleteConfirmDialog(
            message = "Hapus target \"${item.namaTarget}\"?",
            onConfirm = {
                viewModel.deleteTarget(item.id)
                deletingItem = null
            },
            onDismiss = { deletingItem = null }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun TargetFormDialog(
    initial: TargetDto?,
    dompetList: List<DompetDto>,
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onSave: (Int, String, String, String, String, String) -> Unit
) {
    val context = LocalContext.current
    var selectedDompetId by remember { mutableStateOf(initial?.dompetId ?: dompetList.firstOrNull()?.id ?: 0) }
    var dompetExpanded by remember { mutableStateOf(false) }
    var nama by remember { mutableStateOf(initial?.namaTarget ?: "") }
    var targetNom by remember { mutableStateOf(if (initial != null) initial.targetNominal.toLong().toString() else "") }
    var terkumpul by remember { mutableStateOf(if (initial != null) initial.terkumpul.toLong().toString() else "0") }
    var tenggat by remember { mutableStateOf(initial?.tenggat ?: todayIsoDate()) }
    var status by remember { mutableStateOf(initial?.status ?: "Berjalan") }
    var errMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Tambah Target" else "Ubah Target") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = nama,
                    onValueChange = { nama = it; errMsg = null },
                    label = { Text("Nama Target") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                ExposedDropdownMenuBox(
                    expanded = dompetExpanded,
                    onExpandedChange = { dompetExpanded = it }
                ) {
                    val dompetName = dompetList.find { it.id == selectedDompetId }?.nama ?: "Pilih dompet"
                    OutlinedTextField(
                        value = dompetName,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Dompet Tujuan") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = dompetExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = dompetExpanded,
                        onDismissRequest = { dompetExpanded = false }
                    ) {
                        dompetList.forEach { d ->
                            DropdownMenuItem(
                                text = { Text(d.nama) },
                                onClick = {
                                    selectedDompetId = d.id
                                    dompetExpanded = false
                                }
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = targetNom,
                    onValueChange = { targetNom = it; errMsg = null },
                    label = { Text("Nominal Target (Rp)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = terkumpul,
                    onValueChange = { terkumpul = it; errMsg = null },
                    label = { Text("Sudah Terkumpul (Rp)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = tenggat,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Tenggat") },
                    trailingIcon = {
                        IconButton(onClick = {
                            val cal = Calendar.getInstance()
                            DatePickerDialog(
                                context,
                                { _, y, m, d ->
                                    tenggat = String.format(Locale.US, "%04d-%02d-%02d", y, m + 1, d)
                                },
                                cal.get(Calendar.YEAR),
                                cal.get(Calendar.MONTH),
                                cal.get(Calendar.DAY_OF_MONTH)
                            ).show()
                        }) {
                            Icon(Icons.Default.DateRange, contentDescription = "Pilih tenggat")
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = status == "Berjalan",
                        onClick = { status = "Berjalan" },
                        label = { Text("Berjalan") }
                    )
                    FilterChip(
                        selected = status == "Tercapai",
                        onClick = { status = "Tercapai" },
                        label = { Text("Tercapai") }
                    )
                }
                errMsg?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
            }
        },
        confirmButton = {
            Button(
                enabled = !isSaving && dompetList.isNotEmpty(),
                onClick = {
                    when {
                        nama.trim().isEmpty() -> errMsg = "Nama target wajib diisi."
                        Validators.parsePositiveDouble(targetNom) == null -> errMsg = "Nominal target harus > 0."
                        Validators.parseNonNegativeDouble(terkumpul) == null -> errMsg = "Terkumpul harus >= 0."
                        else -> onSave(selectedDompetId, nama, targetNom, terkumpul, tenggat, status)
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