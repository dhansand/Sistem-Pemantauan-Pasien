package com.medremind.app.ui.pasien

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
import com.medremind.app.data.local.entity.LogKonsumsiEntity
import com.medremind.app.data.local.entity.ObatEntity
import com.medremind.app.data.local.entity.PasienEntity
import com.medremind.app.ui.components.*
import com.medremind.app.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PasienRiwayatKesehatanScreen(
    pasienId: String,
    pasienList: List<PasienEntity>,
    obatList: List<ObatEntity>,
    logList: List<LogKonsumsiEntity>,
    onBack: () -> Unit
) {
    val pasien = pasienList.find { it.id == pasienId } ?: pasienList.firstOrNull() ?: PasienEntity(pasienId, "Pasien", "", "Riwayat", 88)
    val patientLogs = remember(logList, pasienId) {
        logList.filter { it.pasienId == pasienId }
            .sortedByDescending { if (it.waktuAktual > 0) it.waktuAktual else it.waktuTerjadwal }
    }
    val penyakitList = remember(pasien.riwayatPenyakit) {
        pasien.riwayatPenyakit.split("·").map { it.trim() }.filter { it.isNotEmpty() }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Riwayat Kesehatan & Kepatuhan", fontWeight = FontWeight.Bold) },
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
                    val namaObat = obatList.find { it.id == log.obatId }?.namaObat ?: "Obat ${log.obatId}"
                    val waktu = if (log.waktuAktual > 0) log.waktuAktual else log.waktuTerjadwal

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
                                Text(text = namaObat, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                StatusBadge(status = log.status)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Waktu Konfirmasi: ${SimpleDateFormat("dd MMM yyyy, HH:mm", Locale.getDefault()).format(Date(waktu))}",
                                fontSize = 13.sp,
                                color = TextSecondary
                            )
                        }
                    }
                }
            }

            item {
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Penyakit Saat Ini",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = OnSurface
                )
            }

            if (penyakitList.isEmpty()) {
                item {
                    InfoCalloutBox(text = "Tidak ada riwayat penyakit tercatat.")
                }
            } else {
                item {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        penyakitList.forEach { penyakit ->
                            AssistChip(
                                onClick = { },
                                label = { Text(penyakit, fontWeight = FontWeight.SemiBold) },
                                colors = AssistChipDefaults.assistChipColors(
                                    containerColor = LavenderContainer,
                                    labelColor = OnLavenderContainer
                                )
                            )
                        }
                    }
                }
            }
        }
    }
}
