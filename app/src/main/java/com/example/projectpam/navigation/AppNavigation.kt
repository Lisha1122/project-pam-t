package com.example.projectpam.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.projectpam.ui.DashboardScreen
import com.example.projectpam.ui.LoginScreen
import com.example.projectpam.ui.RegisterScreen
import com.example.projectpam.ui.ListBarangScreen
import com.example.projectpam.ui.ListKasScreen
import com.example.projectpam.ui.KasirScreen
import com.example.projectpam.viewmodel.AuthCheckState
import com.example.projectpam.viewmodel.AuthUiState
import com.example.projectpam.viewmodel.AuthViewModel
import com.example.projectpam.viewmodel.BarangViewModel
import com.example.projectpam.viewmodel.KasViewModel
import com.example.projectpam.viewmodel.KasirViewModel
import com.example.projectpam.viewmodel.ListUiState

@Composable
fun AppNavigation(authViewModel: AuthViewModel = viewModel()) {
    val authCheckState = authViewModel.authCheckState.collectAsStateWithLifecycle()

    when (authCheckState.value) {
        is AuthCheckState.Checking -> {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }
        is AuthCheckState.Authenticated -> {
            MainNavHost(authViewModel, Screen.Dashboard.route)
        }
        is AuthCheckState.NotAuthenticated -> {
            MainNavHost(authViewModel, Screen.Login.route)
        }
    }
}

@Composable
fun MainNavHost(authViewModel: AuthViewModel, startDestination: String) {
    val navController = rememberNavController()
    val email = authViewModel.email.collectAsStateWithLifecycle()
    val password = authViewModel.password.collectAsStateWithLifecycle()
    val uiState = authViewModel.uiState.collectAsStateWithLifecycle()

    LaunchedEffect(uiState.value) {
        if (uiState.value is AuthUiState.Success) {
            navController.navigate(Screen.Dashboard.route) {
                popUpTo(Screen.Login.route) { inclusive = true }
            }
            authViewModel.resetState()
        }
    }

    NavHost(navController = navController, startDestination = startDestination) {
        composable(Screen.Login.route) {
            LoginScreen(
                email = email.value,
                password = password.value,
                uiState = uiState.value,
                onEmailChange = authViewModel::onEmailChange,
                onPasswordChange = authViewModel::onPasswordChange,
                onLoginClick = { authViewModel.login() },
                onNavigateToRegister = { navController.navigate(Screen.Register.route) }
            )
        }

        composable(Screen.Register.route) {
            RegisterScreen(
                email = email.value,
                password = password.value,
                uiState = uiState.value,
                onEmailChange = authViewModel::onEmailChange,
                onPasswordChange = authViewModel::onPasswordChange,
                onRegisterClick = { authViewModel.register() },
                onNavigateToLogin = { navController.popBackStack() }
            )
        }

        composable(Screen.Dashboard.route) {
            DashboardScreen(
                onLogoutClick = {
                    authViewModel.logout()
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Dashboard.route) { inclusive = true }
                    }
                },
                onNavigateToBarang = { navController.navigate(Screen.ListBarang.route) },
                onNavigateToKas = { navController.navigate(Screen.ListKas.route) },
                onNavigateToKasir = { navController.navigate(Screen.Kasir.route) }
            )
        }

        composable(Screen.ListBarang.route) {
            val barangViewModel: BarangViewModel = viewModel()
            val barangUiState = barangViewModel.uiState.collectAsStateWithLifecycle()

            LaunchedEffect(Unit) {
                barangViewModel.loadBarang()
            }

            ListBarangScreen(
                uiState = barangUiState.value,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.ListKas.route) {
            val kasViewModel: KasViewModel = viewModel()
            val kasUiState = kasViewModel.uiState.collectAsStateWithLifecycle()

            LaunchedEffect(Unit) {
                kasViewModel.loadKas()
            }

            ListKasScreen(
                uiState = kasUiState.value,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Screen.Kasir.route) {
            val kasirViewModel: KasirViewModel = viewModel()
            val produkListState = kasirViewModel.produkList.collectAsStateWithLifecycle()
            val keranjangState = kasirViewModel.keranjang.collectAsStateWithLifecycle()
            val jumlahBayarState = kasirViewModel.jumlahBayar.collectAsStateWithLifecycle()
            val kasIdState = kasirViewModel.kasId.collectAsStateWithLifecycle()
            val kasirUiState = kasirViewModel.kasirUiState.collectAsStateWithLifecycle()

            // Mengambil state penampung data kas dari KasViewModel
            val kasViewModel: KasViewModel = viewModel()
            val kasListState = kasViewModel.uiState.collectAsStateWithLifecycle()

            LaunchedEffect(Unit) {
                kasirViewModel.loadProduk()
                kasViewModel.loadKas()
            }

            // Membongkar (unwrap) ListUiState<Kas> menjadi murni List<Kas>
            val daftarKasAsli = when (val state = kasListState.value) {
                is ListUiState.Success -> state.data
                else -> emptyList() // Memberikan list kosong saat Loading / Error agar tidak crash
            }

            KasirScreen(
                produkList = produkListState.value,
                keranjang = keranjangState.value,
                jumlahBayar = jumlahBayarState.value,
                kasId = kasIdState.value,
                kasirUiState = kasirUiState.value,
                kasList = daftarKasAsli, // Data tipe List<Kas> sudah match sempurna di sini!
                totalBelanja = kasirViewModel.totalBelanja,
                kembalian = kasirViewModel.kembalian,
                onTambahProduk = { kasirViewModel.tambahKeKeranjang(it) },
                onKurangiProduk = { kasirViewModel.kurangiDariKeranjang(it) },
                onHapusProduk = { kasirViewModel.hapusDariKeranjang(it) },
                onJumlahBayarChange = { kasirViewModel.onJumlahBayarChange(it) },
                onKasIdChange = { kasirViewModel.onKasIdChange(it) },
                onCheckout = { kasirViewModel.checkout() },
                onTransaksiBaru = { kasirViewModel.resetSemua() },
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}