package com.example.projectpam.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.projectpam.model.Kas
import com.example.projectpam.viewmodel.ListUiState

@Composable
fun ListKasScreen(
    uiState: ListUiState<Kas>,
    onNavigateBack: () -> Unit
) {
    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onNavigateBack) { Text("← Kembali") }
            Spacer(Modifier.width(8.dp))
            Text("Daftar Kas", style = MaterialTheme.typography.headlineSmall)
        }
        Spacer(Modifier.height(12.dp))

        when (uiState) {
            is ListUiState.Loading -> {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            is ListUiState.Error -> {
                Text(text = uiState.message, color = MaterialTheme.colorScheme.error)
            }
            is ListUiState.Success -> {
                if (uiState.data.isEmpty()) {
                    Text("Belum ada kas.")
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(uiState.data) { kas ->
                            KasItem(kas = kas)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun KasItem(kas: Kas) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(text = kas.nama, style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(4.dp))
            Text(text = "Saldo: Rp ${kas.saldo.toLong()}", style = MaterialTheme.typography.bodyMedium)
            Text(
                text = if (kas.isActive) "Aktif" else "Tidak Aktif",
                style = MaterialTheme.typography.bodySmall,
                color = if (kas.isActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
            )
        }
    }
}