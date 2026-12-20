package com.medremind.app.ui.pasien

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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

private data class JamObatItem(
    val jam: String,
    val obat: ObatEntity
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PasienDashboardScreen(
    pasienId: String,
    pasienList: List<PasienEntity>,
    obatList: List<ObatEntity>,
    onNavigateDaftarObat: () -> Unit,
    onNavigateDetailResep: () -> Unit,
    onNavigateJadwalKontrol: (String) -> Unit,
    onNavigateRiwayat: (String) -> Unit,
    onNavigatePengaturan: (String, String) -> Unit
) {
    val pasien = pasienList.find { id -> id.id == pasienId } ?: pasienList.firstOrNull() ?: PasienEntity(pasienId, "Budi Santoso", "", "Diabetes", 88)
    val patientObat = obatList.filter { it.pasienId == pasien.id }
    val lowStockObat = patientObat.filter { it.stok <= 3 }

    val jamObatList = remember(patientObat) {
        patientObat.flatMap { obat ->
            obat.jamMinum.split(",").mapNotNull { j ->
                val trimmed = j.trim()
                if (trimmed.isNotEmpty()) JamObatItem(trimmed, obat) else null
            }
        }.sortedBy { it.jam }
    }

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
                        onClick = onNavigateDaftarObat,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Primary)
                    ) {
                        Text("Daftar Obat")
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
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedButton(
                        onClick = { onNavigateRiwayat(pasien.id) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Cek Riwayat Kesehatan Saya", fontWeight = FontWeight.Bold, color = Primary)
                    }
                    OutlinedButton(
                        onClick = { onNavigateJadwalKontrol(pasien.id) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Jadwal Kontrol", fontWeight = FontWeight.Bold, color = Primary)
                    }
                }
            }

            item {
                Text(
                    text = "Daftar Pengingat Obat",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = OnSurface
                )
            }

            if (jamObatList.isEmpty()) {
                item {
                    InfoCalloutBox(text = "Belum ada obat terjadwal.")
                }
            } else {
                items(jamObatList) { item ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = CardSurface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(
                                text = item.jam,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold,
                                color = Primary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "${item.jam} · ${item.obat.namaObat} · ${item.obat.dosis}",
                                fontSize = 14.sp,
                                color = TextSecondary,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }
    }
}
