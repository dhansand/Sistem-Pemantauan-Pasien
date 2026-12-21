package com.medremind.app.ui.pasien

import android.content.Intent
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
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
fun PasienRiwayatKesehatanScreen(
    pasienId: String,
    pasienList: List<PasienEntity>,
    logList: List<LogKonsumsiEntity>,
    jadwalList: List<JadwalKontrolEntity>,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val pasien = pasienList.find { it.id == pasienId } ?: pasienList.firstOrNull() ?: PasienEntity(pasienId, "Budi Santoso", "", "Diabetes Tipe 2", 88)
    val patientLogs = logList.filter { it.pasienId == pasienId }
    val patientJadwal = jadwalList.filter { it.pasienId == pasienId }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Riwayat Kesehatan & Sakit", fontWeight = FontWeight.Bold) },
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
                    title = "Statistik Kepatuhan Pasien",
                    subtitle = pasien.nama,
                    progressPercentage = pasien.kepatuhanMingguan
                )
            }

            // Button "Bagikan Laporan Kesehatan (WhatsApp/Text)"
            item {
                PrimaryCapsuleButton(
                    text = "Bagikan Laporan Kesehatan (WhatsApp / Text)",
                    onClick = {
                        val reportText = buildString {
                            appendLine("📋 [MedRemind - Laporan Kepatuhan & Kesehatan Pasien]")
                            appendLine("• Nama Pasien: ${pasien.nama}")
                            appendLine("• Usia / Gender: ${pasien.usia} Tahun (${pasien.jenisKelamin})")
                            appendLine("• Diagnosa / Riwayat Sakit: ${pasien.riwayatPenyakit}")
                            appendLine("• Tingkat Kepatuhan Minum Obat: ${pasien.kepatuhanMingguan}%")
                            appendLine("• Total Catatan Konsumsi Obat: ${patientLogs.size} kali konfirmasi")
                            if (patientJadwal.isNotEmpty()) {
                                val latestJadwal = patientJadwal.first()
                                appendLine("• Jadwal Kontrol Terdekat: ${latestJadwal.lokasi} (${latestJadwal.sesiJam}) - Dokter: ${latestJadwal.namaDokter}")
                            }
                            appendLine("\nLaporan dikirim otomatis via aplikasi MedRemind.")
                        }

                        val intent = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, reportText)
                        }
                        val chooser = Intent.createChooser(intent, "Bagikan Laporan Kesehatan")
                        context.startActivity(chooser)
                    }
                )
            }

            // 1. Current Diseases / Illness History
            item {
                Text(
                    text = "Penyakit Saat Ini & Diagnosa Sakit",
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
                        Text(text = "Diagnosis / Riwayat Penyakit:", fontSize = 13.sp, color = TextSecondary)
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = pasien.riwayatPenyakit.ifBlank { "Tidak ada catatan riwayat penyakit khusus." },
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = Primary
                        )
                    }
                }
            }

            // 2. Medicine Consumption Log History
            item {
                Text(
                    text = "Riwayat Konsumsi Obat",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = OnSurface
                )
            }

            if (patientLogs.isEmpty()) {
                item {
                    InfoCalloutBox(text = "Belum ada riwayat konsumsi obat tercatat.")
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
                                Text(text = "Obat ID: ${log.obatId}", fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                StatusBadge(status = log.status)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Waktu Konfirmasi: ${java.text.SimpleDateFormat("dd MMM yyyy, HH:mm", java.util.Locale.getDefault()).format(java.util.Date(log.waktuAktual))}",
                                fontSize = 13.sp,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }

            // 3. Patient Control Schedule History
            item {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Jadwal Kontrol Kesehatan",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = OnSurface
                )
            }

            if (patientJadwal.isEmpty()) {
                item {
                    InfoCalloutBox(text = "Belum ada jadwal kontrol terdaftar.")
                }
            } else {
                items(patientJadwal) { jadwal ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = CardSurface)
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Text(text = jadwal.lokasi, fontWeight = FontWeight.Bold, fontSize = 15.sp, color = OnSurface)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(text = "Dokter: ${jadwal.namaDokter} (${jadwal.sesiJam})", fontSize = 13.sp, color = Primary, fontWeight = FontWeight.Medium)
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Tanggal: ${java.text.SimpleDateFormat("dd MMM yyyy", java.util.Locale.getDefault()).format(java.util.Date(jadwal.tanggalKontrol))}",
                                fontSize = 13.sp,
                                color = TextSecondary
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            StatusBadge(status = jadwal.status)
                        }
                    }
                }
            }
        }
    }
}
