package com.example.kasku.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.kasku.ui.screen.KategoriScreen
import com.example.kasku.ui.screen.LoginScreen
import com.example.kasku.ui.screen.RegisterScreen
import com.example.kasku.viewmodel.AppViewModelProvider
import com.example.kasku.viewmodel.AuthViewModel
import com.example.kasku.ui.screen.DompetScreen
import com.example.kasku.ui.screen.BerandaScreen
import com.example.kasku.ui.screen.TransaksiScreen
import com.example.kasku.ui.screen.AnggaranScreen
import com.example.kasku.ui.screen.TargetScreen

@Composable
fun AppNavHost(
    authViewModel: AuthViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val navController = rememberNavController()
    val session by authViewModel.sessionState.collectAsState()

    val startDestination = when {
        session.accessToken.isNullOrBlank() -> Routes.LOGIN
        session.role == "admin" -> Routes.KATEGORI
        else -> Routes.BERANDA
    }

    val doLogout: () -> Unit = {
        authViewModel.logout {
            navController.navigate(Routes.LOGIN) {
                popUpTo(0) { inclusive = true }
            }
        }
    }

    NavHost(
        navController = navController,
        startDestination = startDestination
    ) {
        composable(Routes.LOGIN) {
            LoginScreen(
                authViewModel = authViewModel,
                onLoginSuccess = { role ->
                    val dest = if (role == "admin") Routes.KATEGORI else Routes.BERANDA
                    navController.navigate(dest) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                },
                onNavigateToRegister = { navController.navigate(Routes.REGISTER) }
            )
        }

        composable(Routes.REGISTER) {
            RegisterScreen(
                authViewModel = authViewModel,
                onRegisterSuccess = { navController.popBackStack() },
                onBack = { navController.popBackStack() }
            )
        }

        composable(Routes.KATEGORI) {
            KategoriScreen(navController = navController, onLogout = doLogout)
        }

        composable(Routes.BERANDA) {
            BerandaScreen(navController = navController, onLogout = doLogout)
        }

        composable(Routes.TRANSAKSI) {
            TransaksiScreen(navController = navController, onLogout = doLogout)
        }

        composable(Routes.DOMPET) {
            DompetScreen(navController = navController, onLogout = doLogout)
        }

        composable(Routes.ANGGARAN) {
            AnggaranScreen(navController = navController, onLogout = doLogout)
        }

        composable(Routes.TARGET) {
            TargetScreen(navController = navController, onLogout = doLogout)
        }
    }
}

@Composable
private fun PlaceholderScreen(
    title: String,
    route: String,
    role: String,
    navController: androidx.navigation.NavController,
    onLogout: () -> Unit
) {
    MainScaffold(
        title = title,
        currentRoute = route,
        role = role,
        navController = navController,
        onLogout = onLogout
    ) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Halaman $title (segera diimplementasikan)")
        }
    }
}