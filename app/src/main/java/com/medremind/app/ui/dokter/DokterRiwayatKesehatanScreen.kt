package com.medremind.app.ui.dokter

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.medremind.app.data.local.entity.JadwalKontrolEntity
import com.medremind.app.data.local.entity.LogKonsumsiEntity
import com.medremind.app.data.local.entity.PasienEntity
import com.medremind.app.ui.components.*
import com.medremind.app.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DokterRiwayatKesehatanScreen(
    pasienId: String,
    pasienList: List<PasienEntity>,
    logList: List<LogKonsumsiEntity>,
    jadwalList: List<JadwalKontrolEntity>,
    onBack: () -> Unit
) {
    val pasien = pasienList.find { it.id == pasienId } ?: pasienList.firstOrNull() ?: PasienEntity(pasienId, "Pasien", "", "Riwayat", 88)
    val patientLogs = logList.filter { it.pasienId == pasienId }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Riwayat Kesehatan: ${pasien.nama}", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Kembali",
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
                    title = "Skor Kepatuhan Pasien",
                    subtitle = pasien.nama,
                    progressPercentage = pasien.kepatuhanMingguan
                )
                if (pasien.kepatuhanMingguan < 80) {
                    Spacer(modifier = Modifier.height(8.dp))
                    InfoCalloutBox(text = "Perhatian: Kepatuhan pasien di bawah 80%. Perlu evaluasi resep atau pengingat tambahan.")
                }
            }

            // 1. Riwayat Penyakit Pasien Saat Ini
            item {
                Text(
                    text = "Riwayat Penyakit & Diagnosa Pasien",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = OnSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = CardSurface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(text = "Diagnosa / Riwayat Sakit Saat Ini:", fontSize = 13.sp, color = TextSecondary)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = pasien.riwayatPenyakit.ifBlank { "Belum ada riwayat penyakit tercatat." },
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Primary
                        )
                    }
                }
            }

            // 2. Riwayat Obat / Konfirmasi Konsumsi
            item {
                Text(
                    text = "Riwayat Konsumsi Obat Pasien",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = OnSurface
                )
            }

            if (patientLogs.isEmpty()) {
                item {
                    InfoCalloutBox(text = "Belum ada catatan konfirmasi konsumsi obat dari pasien ini.")
                }
            } else {
                items(patientLogs) { log ->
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
                                Text(text = "ID Obat: ${log.obatId}", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                StatusBadge(status = log.status)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Waktu: ${java.text.SimpleDateFormat("dd MMM yyyy, HH:mm", java.util.Locale.getDefault()).format(java.util.Date(log.waktuAktual))}",
                                fontSize = 13.sp,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }
        }
    }
}
