package com.example.kasku.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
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
import com.example.kasku.data.model.AnggaranDto
import com.example.kasku.data.model.KategoriDto
import com.example.kasku.ui.components.DeleteConfirmDialog
import com.example.kasku.ui.components.EmptyStateView
import com.example.kasku.ui.components.KasKuSearchBar
import com.example.kasku.ui.components.LoadingView
import com.example.kasku.ui.navigation.MainScaffold
import com.example.kasku.ui.navigation.Routes
import com.example.kasku.ui.theme.PengeluaranRed
import com.example.kasku.ui.util.Validators
import com.example.kasku.ui.util.formatRupiah
import com.example.kasku.viewmodel.AnggaranViewModel
import com.example.kasku.viewmodel.AppViewModelProvider
import java.util.Calendar

@Composable
fun AnggaranScreen(
    navController: NavController,
    onLogout: () -> Unit,
    viewModel: AnggaranViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    var showForm by remember { mutableStateOf(false) }
    var editingItem by remember { mutableStateOf<AnggaranDto?>(null) }
    var deletingItem by remember { mutableStateOf<AnggaranDto?>(null) }

    LaunchedEffect(Unit) { viewModel.loadAll() }

    LaunchedEffect(uiState.errorMessage, uiState.infoMessage) {
        val msg = uiState.errorMessage ?: uiState.infoMessage
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearMessages()
        }
    }

    MainScaffold(
        title = "Anggaran Bulanan",
        currentRoute = Routes.ANGGARAN,
        role = "pengguna",
        navController = navController,
        onLogout = onLogout,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(onClick = {
                editingItem = null
                showForm = true
            }) {
                Icon(Icons.Default.Add, contentDescription = "Tambah Anggaran")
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
                placeholder = "Cari kategori atau catatan..."
            )
            Spacer(modifier = Modifier.height(12.dp))

            when {
                uiState.isLoading && uiState.items.isEmpty() -> LoadingView()
                uiState.items.isEmpty() -> EmptyStateView("Belum ada anggaran bulanan.")
                else -> {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(uiState.items, key = { it.id }) { item ->
                            val ratio = if (item.batasNominal > 0) (item.terpakai / item.batasNominal).toFloat() else 0f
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
                                            Text(item.namaKategori, fontWeight = FontWeight.SemiBold)
                                            Text(
                                                "Periode: ${item.bulan}/${item.tahun}",
                                                style = MaterialTheme.typography.bodySmall,
                                                color = MaterialTheme.colorScheme.onSurfaceVariant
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
                                            .height(8.dp),
                                        color = if (ratio > 1f) PengeluaranRed else MaterialTheme.colorScheme.primary
                                    )
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = "${formatRupiah(item.terpakai)} / ${formatRupiah(item.batasNominal)} ($pct%)",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (ratio > 1f) PengeluaranRed else MaterialTheme.colorScheme.onSurface
                                    )
                                    if (!item.catatan.isNullOrBlank()) {
                                        Text(
                                            text = item.catatan,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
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

    if (showForm) {
        AnggaranFormDialog(
            initial = editingItem,
            kategoriList = uiState.kategoriList,
            isSaving = uiState.isSaving,
            onDismiss = { showForm = false },
            onSave = { katId, bulan, tahun, batas, terpakai, catatan ->
                viewModel.saveAnggaran(editingItem?.id, katId, bulan, tahun, batas, terpakai, catatan) {
                    showForm = false
                }
            }
        )
    }

    deletingItem?.let { item ->
        DeleteConfirmDialog(
            message = "Hapus anggaran ${item.namaKategori} (${item.bulan}/${item.tahun})?",
            onConfirm = {
                viewModel.deleteAnggaran(item.id)
                deletingItem = null
            },
            onDismiss = { deletingItem = null }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AnggaranFormDialog(
    initial: AnggaranDto?,
    kategoriList: List<KategoriDto>,
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onSave: (Int, String, String, String, String, String) -> Unit
) {
    val now = Calendar.getInstance()
    var selectedKatId by remember { mutableStateOf(initial?.kategoriId ?: kategoriList.firstOrNull()?.id ?: 0) }
    var katExpanded by remember { mutableStateOf(false) }
    var bulan by remember { mutableStateOf(initial?.bulan?.toString() ?: (now.get(Calendar.MONTH) + 1).toString()) }
    var tahun by remember { mutableStateOf(initial?.tahun?.toString() ?: now.get(Calendar.YEAR).toString()) }
    var batas by remember { mutableStateOf(if (initial != null) initial.batasNominal.toLong().toString() else "") }
    var terpakai by remember { mutableStateOf(if (initial != null) initial.terpakai.toLong().toString() else "0") }
    var catatan by remember { mutableStateOf(initial?.catatan ?: "") }
    var errMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Tambah Anggaran" else "Ubah Anggaran") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ExposedDropdownMenuBox(
                    expanded = katExpanded,
                    onExpandedChange = { katExpanded = it }
                ) {
                    val katName = kategoriList.find { it.id == selectedKatId }?.nama ?: "Pilih kategori"
                    OutlinedTextField(
                        value = katName,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Kategori") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = katExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = katExpanded,
                        onDismissRequest = { katExpanded = false }
                    ) {
                        kategoriList.forEach { k ->
                            DropdownMenuItem(
                                text = { Text("${k.nama} (${k.jenis})") },
                                onClick = {
                                    selectedKatId = k.id
                                    katExpanded = false
                                }
                            )
                        }
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = bulan,
                        onValueChange = { bulan = it; errMsg = null },
                        label = { Text("Bulan (1-12)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = tahun,
                        onValueChange = { tahun = it; errMsg = null },
                        label = { Text("Tahun") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                OutlinedTextField(
                    value = batas,
                    onValueChange = { batas = it; errMsg = null },
                    label = { Text("Batas Nominal (Rp)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = terpakai,
                    onValueChange = { terpakai = it; errMsg = null },
                    label = { Text("Sudah Terpakai (Rp)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = catatan,
                    onValueChange = { catatan = it },
                    label = { Text("Catatan (opsional)") },
                    modifier = Modifier.fillMaxWidth()
                )
                errMsg?.let { Text(it, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
            }
        },
        confirmButton = {
            Button(
                enabled = !isSaving && kategoriList.isNotEmpty(),
                onClick = {
                    when {
                        Validators.isValidBulan(bulan) == null -> errMsg = "Bulan harus 1–12."
                        Validators.isValidTahun(tahun) == null -> errMsg = "Tahun tidak valid."
                        Validators.parsePositiveDouble(batas) == null -> errMsg = "Batas nominal harus > 0."
                        Validators.parseNonNegativeDouble(terpakai) == null -> errMsg = "Terpakai harus >= 0."
                        else -> onSave(selectedKatId, bulan, tahun, batas, terpakai, catatan)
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