package com.medremind.app.ui.dokter

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.medremind.app.data.local.entity.PasienEntity
import com.medremind.app.ui.components.*
import com.medremind.app.ui.theme.*


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DokterDashboardScreen(
    pasienList: List<PasienEntity>,
    onNavigateDaftarPasien: () -> Unit,
    onNavigateActionPlan: (String) -> Unit,
    onNavigatePengaturan: () -> Unit
) {
    val avgKepatuhan = if (pasienList.isNotEmpty()) pasienList.map { it.kepatuhanMingguan }.average().toInt() else 85
    val perluPerhatian = pasienList.filter { it.kepatuhanMingguan < 75 }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Dashboard Dokter", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = onNavigatePengaturan) {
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
                    title = "Ringkasan Pemantauan",
                    subtitle = "${pasienList.size} Pasien Aktif Terdaftar",
                    progressPercentage = avgKepatuhan
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Pasien Perlu Perhatian",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = OnSurface
                    )
                    TextButton(onClick = onNavigateDaftarPasien) {
                        Text("Lihat Semua", color = Primary)
                    }
                }
            }

            if (perluPerhatian.isEmpty()) {
                item {
                    InfoCalloutBox(text = "Semua pasien saat ini memiliki tingkat kepatuhan yang baik.")
                }
            } else {
                items(perluPerhatian) { pasien ->
                    PasienCardItem(pasien = pasien, onClick = { onNavigateActionPlan(pasien.id) })
                }
            }

            item {
                Spacer(modifier = Modifier.height(8.dp))
                PrimaryCapsuleButton(
                    text = "Kelola & Cari Daftar Pasien",
                    onClick = onNavigateDaftarPasien
                )
            }
        }
    }
}

@Composable
fun PasienCardItem(
    pasien: PasienEntity,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = CardSurface),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = pasien.nama,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color = OnSurface
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${pasien.usia} Tahun · ${pasien.jenisKelamin} · Telp: ${pasien.nomorTelepon}",
                    fontSize = 12.sp,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "Riwayat: ${pasien.riwayatPenyakit}",
                    fontSize = 12.sp,
                    color = TextSecondary
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            StatusBadge(
                status = if (pasien.kepatuhanMingguan >= 75) "Terkendali" else "Perlu Perhatian"
            )
        }
    }
}
