package com.example.kasku.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavController

private data class BottomNavItem(
    val route: String,
    val label: String,
    val icon: ImageVector
)

private val userBottomItems = listOf(
    BottomNavItem(Routes.BERANDA, "Beranda", Icons.Default.Home),
    BottomNavItem(Routes.TRANSAKSI, "Transaksi", Icons.Default.ReceiptLong),
    BottomNavItem(Routes.DOMPET, "Dompet", Icons.Default.AccountBalanceWallet),
    BottomNavItem(Routes.ANGGARAN, "Anggaran", Icons.Default.PieChart),
    BottomNavItem(Routes.TARGET, "Target", Icons.Default.Savings),
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainScaffold(
    title: String,
    currentRoute: String,
    role: String,
    navController: NavController,
    onLogout: () -> Unit,
    floatingActionButton: @Composable () -> Unit = {},
    actions: @Composable () -> Unit = {},
    snackbarHost: @Composable () -> Unit = {},
    content: @Composable (Modifier) -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(title) },
                actions = {
                    actions()
                    IconButton(onClick = onLogout) {
                        Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = "Logout")
                    }
                }
            )
        },
        floatingActionButton = floatingActionButton,
        snackbarHost = snackbarHost,
        bottomBar = {
            if (role == "pengguna") {
                NavigationBar {
                    userBottomItems.forEach { item ->
                        NavigationBarItem(
                            selected = currentRoute == item.route,
                            onClick = {
                                if (currentRoute != item.route) {
                                    navController.navigate(item.route) {
                                        popUpTo(Routes.BERANDA) { saveState = true }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                }
                            },
                            icon = { Icon(item.icon, contentDescription = item.label) },
                            label = { Text(item.label, maxLines = 1) }
                        )
                    }
                }
            }
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            content(Modifier)
        }
    }
}