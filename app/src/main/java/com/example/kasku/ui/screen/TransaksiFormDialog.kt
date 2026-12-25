package com.example.kasku.ui.screen

import android.app.DatePickerDialog
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.kasku.data.model.DompetDto
import com.example.kasku.data.model.KategoriDto
import com.example.kasku.data.model.TransaksiDto
import com.example.kasku.ui.util.Validators
import com.example.kasku.ui.util.todayIsoDate
import java.util.Calendar
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransaksiFormDialog(
    initial: TransaksiDto?,
    dompetList: List<DompetDto>,
    kategoriList: List<KategoriDto>,
    isSaving: Boolean,
    onDismiss: () -> Unit,
    onSave: (dompetId: Int, kategoriId: Int, jenis: String, nominal: String, tanggal: String, catatan: String) -> Unit
) {
    val context = LocalContext.current
    var jenis by remember { mutableStateOf(initial?.jenis ?: "pengeluaran") }
    var selectedDompetId by remember { mutableStateOf(initial?.dompetId ?: dompetList.firstOrNull()?.id ?: 0) }
    var selectedKategoriId by remember {
        mutableStateOf(
            initial?.kategoriId ?: kategoriList.firstOrNull { it.jenis == jenis }?.id ?: 0
        )
    }
    var nominal by remember {
        mutableStateOf(if (initial != null) initial.nominal.toLong().toString() else "")
    }
    var tanggal by remember { mutableStateOf(initial?.tanggal ?: todayIsoDate()) }
    var catatan by remember { mutableStateOf(initial?.catatan ?: "") }
    var errNominal by remember { mutableStateOf<String?>(null) }

    var dompetExpanded by remember { mutableStateOf(false) }
    var kategoriExpanded by remember { mutableStateOf(false) }

    val filteredKategori = remember(kategoriList, jenis) {
        kategoriList.filter { it.jenis == jenis }
    }

    LaunchedEffect(jenis, filteredKategori) {
        if (filteredKategori.none { it.id == selectedKategoriId }) {
            selectedKategoriId = filteredKategori.firstOrNull()?.id ?: 0
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (initial == null) "Tambah Transaksi" else "Ubah Transaksi") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(
                        selected = jenis == "pengeluaran",
                        onClick = { jenis = "pengeluaran" },
                        label = { Text("Pengeluaran") }
                    )
                    FilterChip(
                        selected = jenis == "pemasukan",
                        onClick = { jenis = "pemasukan" },
                        label = { Text("Pemasukan") }
                    )
                }

                // Dropdown Dompet
                ExposedDropdownMenuBox(
                    expanded = dompetExpanded,
                    onExpandedChange = { dompetExpanded = it }
                ) {
                    val dompetName = dompetList.find { it.id == selectedDompetId }?.nama ?: "Pilih dompet"
                    OutlinedTextField(
                        value = dompetName,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Dompet") },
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

                // Dropdown Kategori
                ExposedDropdownMenuBox(
                    expanded = kategoriExpanded,
                    onExpandedChange = { kategoriExpanded = it }
                ) {
                    val katName = filteredKategori.find { it.id == selectedKategoriId }?.nama ?: "Pilih kategori"
                    OutlinedTextField(
                        value = katName,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Kategori") },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = kategoriExpanded) },
                        modifier = Modifier.menuAnchor().fillMaxWidth()
                    )
                    ExposedDropdownMenu(
                        expanded = kategoriExpanded,
                        onDismissRequest = { kategoriExpanded = false }
                    ) {
                        filteredKategori.forEach { k ->
                            DropdownMenuItem(
                                text = { Text(k.nama) },
                                onClick = {
                                    selectedKategoriId = k.id
                                    kategoriExpanded = false
                                }
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = nominal,
                    onValueChange = {
                        nominal = it
                        errNominal = null
                    },
                    label = { Text("Nominal (Rp)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    isError = errNominal != null,
                    supportingText = errNominal?.let { msg -> { Text(msg) } },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = tanggal,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Tanggal") },
                    trailingIcon = {
                        IconButton(onClick = {
                            val cal = Calendar.getInstance()
                            DatePickerDialog(
                                context,
                                { _, y, m, d ->
                                    tanggal = String.format(Locale.US, "%04d-%02d-%02d", y, m + 1, d)
                                },
                                cal.get(Calendar.YEAR),
                                cal.get(Calendar.MONTH),
                                cal.get(Calendar.DAY_OF_MONTH)
                            ).show()
                        }) {
                            Icon(Icons.Default.DateRange, contentDescription = "Pilih tanggal")
                        }
                    },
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
                enabled = !isSaving && dompetList.isNotEmpty() && filteredKategori.isNotEmpty(),
                onClick = {
                    if (Validators.parsePositiveDouble(nominal) == null) {
                        errNominal = "Nominal harus > 0."
                    } else {
                        onSave(selectedDompetId, selectedKategoriId, jenis, nominal, tanggal, catatan)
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