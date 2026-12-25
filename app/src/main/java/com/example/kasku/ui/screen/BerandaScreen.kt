package com.example.kasku.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.kasku.ui.components.EmptyStateView
import com.example.kasku.ui.components.LoadingView
import com.example.kasku.ui.navigation.MainScaffold
import com.example.kasku.ui.navigation.Routes
import com.example.kasku.ui.theme.PemasukanGreen
import com.example.kasku.ui.theme.PengeluaranRed
import com.example.kasku.ui.util.formatRupiah
import com.example.kasku.ui.util.formatTanggalIndo
import com.example.kasku.viewmodel.AppViewModelProvider
import com.example.kasku.viewmodel.BerandaViewModel

@Composable
fun BerandaScreen(
    navController: NavController,
    onLogout: () -> Unit,
    viewModel: BerandaViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val uiState by viewModel.uiState.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.loadBeranda()
    }

    LaunchedEffect(uiState.errorMessage) {
        uiState.errorMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearError()
        }
    }

    MainScaffold(
        title = "Beranda KasKu",
        currentRoute = Routes.BERANDA,
        role = "pengguna",
        navController = navController,
        onLogout = onLogout,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        actions = {
            IconButton(onClick = { viewModel.loadBeranda() }) {
                Icon(Icons.Default.Refresh, contentDescription = "Segarkan")
            }
        }
    ) {
        if (uiState.isLoading && uiState.recentTransaksi.isEmpty()) {
            LoadingView()
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text("Selisih Pemasukan & Pengeluaran", style = MaterialTheme.typography.labelMedium)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = formatRupiah(uiState.ringkasan.selisih),
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text("Total Pemasukan", style = MaterialTheme.typography.labelSmall)
                                    Text(
                                        text = formatRupiah(uiState.ringkasan.totalPemasukan),
                                        color = PemasukanGreen,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("Total Pengeluaran", style = MaterialTheme.typography.labelSmall)
                                    Text(
                                        text = formatRupiah(uiState.ringkasan.totalPengeluaran),
                                        color = PengeluaranRed,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }

                item {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Transaksi Terbaru",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.SemiBold
                        )
                        TextButton(onClick = { navController.navigate(Routes.TRANSAKSI) }) {
                            Text("Lihat Semua")
                        }
                    }
                }

                if (uiState.recentTransaksi.isEmpty()) {
                    item { EmptyStateView("Belum ada transaksi tercatat.") }
                } else {
                    items(uiState.recentTransaksi, key = { it.id }) { trx ->
                        Card(modifier = Modifier.fillMaxWidth()) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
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