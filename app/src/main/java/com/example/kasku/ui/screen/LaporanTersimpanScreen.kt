package com.example.kasku.ui.screen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.kasku.KasKuApplication
import com.example.kasku.ui.components.DeleteConfirmDialog
import com.example.kasku.ui.components.EmptyStateView
import java.io.File

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LaporanTersimpanScreen(
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val helper = remember { (context.applicationContext as KasKuApplication).container.csvReportHelper }
    var files by remember { mutableStateOf(helper.listReports()) }
    var selectedFile by remember { mutableStateOf<File?>(null) }
    var deletingFile by remember { mutableStateOf<File?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }
    var message by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(message) {
        message?.let {
            snackbarHostState.showSnackbar(it)
            message = null
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Laporan Tersimpan (.csv)") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            if (files.isEmpty()) {
                EmptyStateView("Belum ada laporan .csv tersimpan.")
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(files, key = { it.absolutePath }) { file ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedFile = file }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Default.Description, contentDescription = null)
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Column {
                                        Text(file.name, fontWeight = FontWeight.SemiBold)
                                        Text(
                                            "${file.length()} bytes • Offline",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                IconButton(onClick = { deletingFile = file }) {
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

    selectedFile?.let { file ->
        val rows = remember(file) { helper.readReportRows(file) }
        AlertDialog(
            onDismissRequest = { selectedFile = null },
            title = { Text(file.name) },
            text = {
                if (rows.isEmpty()) {
                    Text("Berkas kosong.")
                } else {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 360.dp)
                            .verticalScroll(rememberScrollState())
                            .horizontalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        rows.forEachIndexed { idx, row ->
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                row.forEach { cell ->
                                    Text(
                                        text = cell,
                                        fontWeight = if (idx == 0) FontWeight.Bold else FontWeight.Normal,
                                        style = MaterialTheme.typography.bodySmall,
                                        modifier = Modifier.widthIn(min = 80.dp)
                                    )
                                }
                            }
                            if (idx == 0) HorizontalDivider()
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedFile = null }) { Text("Tutup") }
            }
        )
    }

    deletingFile?.let { file ->
        DeleteConfirmDialog(
            message = "Hapus berkas ${file.name}?",
            onConfirm = {
                helper.deleteReport(file)
                files = helper.listReports()
                deletingFile = null
                message = "Laporan dihapus."
            },
            onDismiss = { deletingFile = null }
        )
    }
}