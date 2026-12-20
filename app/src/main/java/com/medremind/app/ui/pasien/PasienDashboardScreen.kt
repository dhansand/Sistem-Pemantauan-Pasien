package com.medremind.app.ui.pasien

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.medremind.app.data.local.entity.ObatEntity
import com.medremind.app.data.local.entity.PasienEntity
import com.medremind.app.ui.components.*
import com.medremind.app.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PasienDashboardScreen(
    pasienId: String,
    pasienList: List<PasienEntity>,
    obatList: List<ObatEntity>,
    onNavigateActionPlan: () -> Unit,
    onNavigateDetailResep: () -> Unit,
    onNavigateKonfirmasiDosis: (String) -> Unit,
    onNavigateRiwayat: (String) -> Unit,
    onNavigatePengaturan: (String, String) -> Unit
) {
    val pasien = pasienList.find { id -> id.id == pasienId } ?: pasienList.firstOrNull() ?: PasienEntity(pasienId, "Budi Santoso", "", "Diabetes", 88)
    val patientObat = obatList.filter { it.pasienId == pasien.id }
    val lowStockObat = patientObat.filter { it.stok <= 3 }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Dashboard Pasien", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = { onNavigatePengaturan(pasien.id, pasien.nama) }) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = "Pengaturan",
                            tint = OnSurface
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = Surface)
            )
        },
        containerColor = Surface
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                HeroSummaryCard(
                    title = "Halo, ${pasien.nama}",
                    subtitle = "Jadwal Minum Obat Hari Ini",
                    progressPercentage = pasien.kepatuhanMingguan
                )
            }

            if (lowStockObat.isNotEmpty()) {
                item {
                    InfoCalloutBox(text = "Peringatan: Stok obat ${lowStockObat.joinToString { it.namaObat }} tersisa sedikit. Segera tebus di apotek menggunakan foto resep!")
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = onNavigateActionPlan,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Primary)
                    ) {
                        Text("Action Plan")
                    }
                    OutlinedButton(
                        onClick = onNavigateDetailResep,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Resep Apotek", color = Primary)
                    }
                }
            }

            item {
                OutlinedButton(
                    onClick = { onNavigateRiwayat(pasien.id) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Cek Riwayat Kesehatan Saya", fontWeight = FontWeight.Bold, color = Primary)
                }
            }

            item {
                Text(
                    text = "Daftar Obat Anda",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = OnSurface
                )
            }

            if (patientObat.isEmpty()) {
                item {
                    InfoCalloutBox(text = "Belum ada obat terjadwal.")
                }
            } else {
                items(patientObat.size) { index ->
                    val obat = patientObat[index]
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = CardSurface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(text = obat.namaObat, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                StatusBadge(status = "Aktif")
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = "Aturan: ${obat.aturanKhusus} · Jam: ${obat.jamMinum}", fontSize = 14.sp, color = TextSecondary)
                            Spacer(modifier = Modifier.height(12.dp))
                            PrimaryCapsuleButton(
                                text = "Konfirmasi Minum & Ambil Foto Bukti",
                                onClick = { onNavigateKonfirmasiDosis(obat.id) }
                            )
                        }
                    }
                }
            }
        }
    }
}
