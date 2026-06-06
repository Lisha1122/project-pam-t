package com.example.projectpam.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.projectpam.model.Barang
import com.example.projectpam.model.Kas
import com.example.projectpam.model.PenjualanItem
import com.example.projectpam.viewmodel.KasirUiState
import java.text.NumberFormat
import java.util.Locale
import androidx.compose.foundation.BorderStroke

// Helper format Rupiah
fun formatRupiah(amount: Double): String {
    val format = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
    return format.format(amount)
}

@Composable
fun KasirScreen(
    produkList: List<Barang>,
    keranjang: List<PenjualanItem>,
    kasList: List<Kas>,
    kasId: String,
    jumlahBayar: String,
    totalBelanja: Double,
    kembalian: Double,
    kasirUiState: KasirUiState,
    onTambahProduk: (Barang) -> Unit,
    onKurangiProduk: (String) -> Unit,
    onHapusProduk: (String) -> Unit,
    onKasIdChange: (String) -> Unit,
    onJumlahBayarChange: (String) -> Unit,
    onCheckout: () -> Unit,
    onTransaksiBaru: () -> Unit,
    onNavigateBack: () -> Unit
) {
    // Tampilkan struk sukses komplit jika checkout berhasil
    if (kasirUiState is KasirUiState.Success) {
        StrukSukses(
            state = kasirUiState,
            keranjang = keranjang,
            kasList = kasList,
            kasId = kasId,
            onTransaksiBaru = onTransaksiBaru,
            onKembali = onNavigateBack
        )
        return
    }

    Column(modifier = Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background)) {

        // --- Top Bar ---
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(MaterialTheme.colorScheme.primary)
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(onClick = onNavigateBack) {
                Text("←", color = MaterialTheme.colorScheme.onPrimary, fontSize = 18.sp)
            }
            Text(
                text = "Kasir",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onPrimary,
                modifier = Modifier.weight(1f),
                textAlign = TextAlign.Center
            )
            Text(
                text = "${keranjang.size} item",
                color = MaterialTheme.colorScheme.onPrimary.copy(alpha = 0.7f),
                fontSize = 13.sp
            )
        }

        Column(modifier = Modifier.weight(1f)) {
            LazyColumn(modifier = Modifier.fillMaxSize()) {

                // --- Pilih Produk ---
                item {
                    SectionHeader(title = "Pilih Produk")
                }
                item {
                    if (produkList.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxWidth().padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) { CircularProgressIndicator() }
                    } else {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(produkList) { barang ->
                                ProdukCard(
                                    barang = barang,
                                    qtyDiKeranjang = keranjang.find { it.produkId == barang.id }?.qty?.toInt() ?: 0,
                                    onTambah = { onTambahProduk(barang) }
                                )
                            }
                        }
                    }
                }

                // --- Keranjang ---
                item { SectionHeader(title = "Keranjang Belanja") }

                if (keranjang.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                "Belum ada produk dipilih",
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                            )
                        }
                    }
                } else {
                    items(keranjang) { item ->
                        KeranjangItem(
                            item = item,
                            onTambah = {
                                val barang = produkList.find { it.id == item.produkId }
                                barang?.let { onTambahProduk(it) }
                            },
                            onKurangi = { onKurangiProduk(item.produkId) },
                            onHapus = { onHapusProduk(item.produkId) }
                        )
                    }
                }

                // --- Ringkasan Total ---
                item {
                    SectionHeader(title = "Ringkasan Pembayaran")
                    RingkasanPembayaran(
                        kasList = kasList,
                        kasId = kasId,
                        jumlahBayar = jumlahBayar,
                        totalBelanja = totalBelanja,
                        kembalian = kembalian,
                        onKasIdChange = onKasIdChange,
                        onJumlahBayarChange = onJumlahBayarChange
                    )
                }

                // --- Error ---
                if (kasirUiState is KasirUiState.Error) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 4.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
                        ) {
                            Text(
                                text = kasirUiState.message,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(12.dp),
                                fontSize = 13.sp
                            )
                        }
                    }
                }

                // --- Tombol Checkout ---
                item {
                    Spacer(Modifier.height(8.dp))

                    // Tombol aktif jika keranjang tidak kosong, nominal uang pas/lebih, dan sedang tidak loading
                    val inputUangValid = (jumlahBayar.toDoubleOrNull() ?: 0.0) >= totalBelanja

                    Button(
                        onClick = onCheckout,
                        enabled = keranjang.isNotEmpty() && inputUangValid && kasirUiState !is KasirUiState.Loading,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 8.dp)
                            .height(52.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        if (kasirUiState is KasirUiState.Loading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                            Spacer(Modifier.width(8.dp))
                            Text("Memproses...", fontSize = 16.sp)
                        } else {
                            Text(
                                "Proses Pembayaran  •  ${formatRupiah(totalBelanja)}",
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                }
            }
        }
    }
}

@Composable
fun SectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
        modifier = Modifier.padding(start = 16.dp, top = 16.dp, bottom = 4.dp)
    )
}

@Composable
fun ProdukCard(barang: Barang, qtyDiKeranjang: Int, onTambah: () -> Unit) {
    val stokHabis = barang.stok.toInt() <= 0
    Card(
        modifier = Modifier
            .width(140.dp)
            .clickable(enabled = !stokHabis) { onTambah() },
        colors = CardDefaults.cardColors(
            containerColor = if (stokHabis)
                MaterialTheme.colorScheme.surfaceVariant
            else
                MaterialTheme.colorScheme.surface
        ),
        border = if (qtyDiKeranjang > 0)
            BorderStroke(1.5.dp, MaterialTheme.colorScheme.primary)
        else null
    ) {
        Column(modifier = Modifier.padding(10.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(60.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = barang.nama.take(2).uppercase(),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            Spacer(Modifier.height(8.dp))
            Text(
                text = barang.nama,
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                color = if (stokHabis) MaterialTheme.colorScheme.onSurface.copy(alpha = 0.4f)
                else MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = formatRupiah(barang.harga),
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Medium
            )
            Spacer(Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (stokHabis) "Habis" else "Stok: ${barang.stok.toInt()}",
                    fontSize = 11.sp,
                    color = if (stokHabis) MaterialTheme.colorScheme.error
                    else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
                )
                if (qtyDiKeranjang > 0) {
                    Box(
                        modifier = Modifier
                            .size(20.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = "$qtyDiKeranjang",
                            fontSize = 11.sp,
                            color = MaterialTheme.colorScheme.onPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun KeranjangItem(
    item: PenjualanItem,
    onTambah: () -> Unit,
    onKurangi: () -> Unit,
    onHapus: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(MaterialTheme.colorScheme.surface)
            .border(0.5.dp, MaterialTheme.colorScheme.outlineVariant, RoundedCornerShape(10.dp))
            .padding(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.namaProduk,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = formatRupiah(item.hargaSatuan) + " / pcs",
                fontSize = 12.sp,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f)
            )
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onKurangi, modifier = Modifier.size(32.dp)) {
                Text("−", fontSize = 18.sp, color = MaterialTheme.colorScheme.primary)
            }
            Text(
                text = "${item.qty.toInt()}",
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.widthIn(min = 28.dp),
                textAlign = TextAlign.Center
            )
            IconButton(onClick = onTambah, modifier = Modifier.size(32.dp)) {
                Text("+", fontSize = 18.sp, color = MaterialTheme.colorScheme.primary)
            }
            Spacer(Modifier.width(8.dp))
            Text(
                text = formatRupiah(item.subtotal),
                fontSize = 13.sp,
                fontWeight = FontWeight.Medium,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.widthIn(min = 80.dp),
                textAlign = TextAlign.End
            )
            IconButton(onClick = onHapus, modifier = Modifier.size(32.dp)) {
                Text("×", fontSize = 18.sp, color = MaterialTheme.colorScheme.error)
            }
        }
    }
}

@Composable
fun RingkasanPembayaran(
    kasList: List<Kas>,
    kasId: String,
    jumlahBayar: String,
    totalBelanja: Double,
    kembalian: Double,
    onKasIdChange: (String) -> Unit,
    onJumlahBayarChange: (String) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {

            // Pilih Kas
            if (kasList.isNotEmpty()) {
                Text("Pilih Kas", fontSize = 12.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f))
                Spacer(Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(kasList) { kas ->
                        val selected = kas.id == kasId
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(
                                    if (selected) MaterialTheme.colorScheme.primary
                                    else MaterialTheme.colorScheme.surfaceVariant
                                )
                                .clickable { onKasIdChange(kas.id) }
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                        ) {
                            Text(
                                text = kas.nama,
                                fontSize = 13.sp,
                                color = if (selected) MaterialTheme.colorScheme.onPrimary
                                else MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
                Spacer(Modifier.height(12.dp))
            }

            HorizontalDivider()
            Spacer(Modifier.height(10.dp))

            // Total
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Total Belanja", fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f))
                Text(formatRupiah(totalBelanja), fontSize = 14.sp, fontWeight = FontWeight.Medium)
            }
            Spacer(Modifier.height(12.dp))

            // Input Bayar
            OutlinedTextField(
                value = jumlahBayar,
                onValueChange = onJumlahBayarChange,
                label = { Text("Jumlah Bayar") },
                prefix = { Text("Rp ") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            Spacer(Modifier.height(10.dp))

            // Kembalian
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(8.dp))
                    .background(
                        if (kembalian >= 0) MaterialTheme.colorScheme.secondaryContainer
                        else MaterialTheme.colorScheme.errorContainer
                    )
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    "Kembalian",
                    fontWeight = FontWeight.Medium,
                    color = if (kembalian >= 0) MaterialTheme.colorScheme.onSecondaryContainer
                    else MaterialTheme.colorScheme.onErrorContainer
                )
                Text(
                    formatRupiah(kembalian),
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = if (kembalian >= 0) MaterialTheme.colorScheme.onSecondaryContainer
                    else MaterialTheme.colorScheme.onErrorContainer
                )
            }
        }
    }
}

@Composable
fun StrukSukses(
    state: KasirUiState.Success,
    keranjang: List<PenjualanItem>,
    kasList: List<Kas>,
    kasId: String,
    onTransaksiBaru: () -> Unit,
    onKembali: () -> Unit
) {
    val kasTerpilih = kasList.find { it.id == kasId }?.nama ?: "Umum"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        // Icon sukses
        Box(
            modifier = Modifier
                .size(72.dp)
                .clip(RoundedCornerShape(36.dp))
                .background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center
        ) {
            Text("✓", fontSize = 32.sp, color = MaterialTheme.colorScheme.primary)
        }
        Spacer(Modifier.height(16.dp))
        Text("Transaksi Berhasil!", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(4.dp))
        Text(
            "ID Transaksi: ${state.penjualanId}",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.5f),
            textAlign = TextAlign.Center
        )
        Text(
            "Metode Kas: $kasTerpilih",
            fontSize = 12.sp,
            color = MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Medium
        )
        Spacer(Modifier.height(20.dp))

        // Card Invoice / Struk Fisik Digital
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    text = "RINCIAN ITEM",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
                Spacer(Modifier.height(8.dp))

                // Menampilkan rincian daftar barang belanjaan
                keranjang.forEach { item ->
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${item.namaProduk} x${item.qty.toInt()}",
                            fontSize = 13.sp,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = formatRupiah(item.subtotal),
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Medium
                        )
                    }
                }

                Spacer(Modifier.height(12.dp))
                HorizontalDivider(thickness = 1.dp)
                Spacer(Modifier.height(12.dp))

                // Rincian Akuntansi Kasir
                StrukRow("Total Belanja", formatRupiah(state.total))
                Spacer(Modifier.height(8.dp))
                StrukRow("Jumlah Bayar", formatRupiah(state.jumlahBayar))
                Spacer(Modifier.height(8.dp))

                HorizontalDivider(modifier = Modifier.padding(vertical = 4.dp))
                Spacer(Modifier.height(4.dp))

                StrukRow(
                    label = "Kembalian",
                    value = formatRupiah(state.kembalian),
                    highlight = true
                )
            }
        }

        Spacer(Modifier.height(24.dp))
        Button(
            onClick = onTransaksiBaru,
            modifier = Modifier.fillMaxWidth().height(48.dp),
            shape = RoundedCornerShape(12.dp)
        ) {
            Text("Transaksi Baru", fontSize = 15.sp, fontWeight = FontWeight.SemiBold)
        }
        Spacer(Modifier.height(8.dp))
        TextButton(onClick = onKembali, modifier = Modifier.fillMaxWidth()) {
            Text("Kembali ke Dashboard")
        }
    }
}

@Composable
fun StrukRow(label: String, value: String, highlight: Boolean = false) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            fontSize = if (highlight) 15.sp else 14.sp,
            fontWeight = if (highlight) FontWeight.Bold else FontWeight.Normal,
            color = if (highlight) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
        )
        Text(
            text = value,
            fontSize = if (highlight) 16.sp else 14.sp,
            fontWeight = if (highlight) FontWeight.Bold else FontWeight.Medium,
            color = if (highlight) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
        )
    }
}