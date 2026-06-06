package com.example.projectpam.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

@Composable
fun DashboardScreen(
    onLogoutClick: () -> Unit,
    onNavigateToBarang: () -> Unit,
    onNavigateToKas: () -> Unit,
    onNavigateToKasir: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),

        horizontalAlignment = Alignment.CenterHorizontally,

        verticalArrangement = Arrangement.Center
    ) {

        Text(
            "Dashboard",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(Modifier.height(24.dp))

        // Tombol menuju List Barang
        Button(
            onClick = onNavigateToBarang,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Lihat Daftar Barang")
        }

        Spacer(Modifier.height(12.dp))

        // Tombol menuju List Kas
        Button(
            onClick = onNavigateToKas,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Lihat Daftar Kas")
        }

        Spacer(Modifier.height(12.dp))

        // Tombol menuju halaman Kasir
        Button(
            onClick = onNavigateToKasir,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Buka Mesin Kasir")
        }

        Spacer(Modifier.height(24.dp))

        // Logout
        TextButton(onClick = onLogoutClick) {
            Text("Logout")
        }
    }
}