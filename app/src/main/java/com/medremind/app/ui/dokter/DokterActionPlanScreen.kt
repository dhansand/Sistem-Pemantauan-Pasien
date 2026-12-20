package com.medremind.app.ui.dokter


import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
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
import com.medremind.app.data.local.entity.ObatEntity
import com.medremind.app.data.local.entity.PasienEntity
import com.medremind.app.ui.components.*
import com.medremind.app.ui.theme.*


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DokterActionPlanScreen(
    pasienId: String,
    pasienList: List<PasienEntity>,
    obatList: List<ObatEntity>,
    onNavigateInputObat: (String) -> Unit,
    onNavigateKirimPengingat: (String) -> Unit,
    onNavigateInputJadwal: (String) -> Unit,
    onNavigateRiwayat: (String) -> Unit,
    onBack: () -> Unit

) {
    val pasien = pasienList.find { it.id == pasienId } ?: PasienEntity(pasienId, "Pasien", "-", "Belum ada riwayat", 80)
    val patientObat = obatList.filter { it.pasienId == pasienId }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Action Plan Pasien", fontWeight = FontWeight.Bold) },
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
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = CardSurface)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text(text = pasien.nama, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = OnSurface)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = "${pasien.usia} Tahun · ${pasien.jenisKelamin}", fontSize = 14.sp, color = Primary, fontWeight = FontWeight.Medium)
                        Spacer(modifier = Modifier.height(8.dp))
                        HorizontalDivider(color = TextSecondary.copy(alpha = 0.2f))
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(text = "NIK: ${pasien.nik}", fontSize = 13.sp, color = TextSecondary)
                        Text(text = "Tanggal Lahir: ${pasien.tanggalLahir}", fontSize = 13.sp, color = TextSecondary)
                        Text(text = "No. Telepon: ${pasien.nomorTelepon}", fontSize = 13.sp, color = TextSecondary)
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(text = "Riwayat: ${pasien.riwayatPenyakit}", fontSize = 14.sp, color = OnSurface, fontWeight = FontWeight.Medium)
                    }
                }
            }

            item {
                HeroSummaryCard(
                    title = "Skor Kepatuhan Mingguan",
                    subtitle = pasien.nama,
                    progressPercentage = pasien.kepatuhanMingguan
                )
            }

            // Horizontal Scrollable Quick Action Bar with neutral/grey outlined style matching the other buttons
            item {
                Text(
                    text = "Aksi Cepat",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = OnSurface
                )
                Spacer(modifier = Modifier.height(8.dp))
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(vertical = 4.dp)
                ) {
                    item {
                        OutlinedButton(
                            onClick = { onNavigateInputObat(pasienId) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.height(44.dp)
                        ) {
                            Text("Input Obat", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Primary)
                        }
                    }
                    item {
                        OutlinedButton(
                            onClick = { onNavigateKirimPengingat(pasienId) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.height(44.dp)
                        ) {
                            Text("Kirim Pesan", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Primary)
                        }
                    }
                    item {
                        OutlinedButton(
                            onClick = { onNavigateInputJadwal(pasienId) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.height(44.dp)
                        ) {
                            Text("Atur Jadwal Kontrol", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Primary)
                        }
                    }
                    item {
                        OutlinedButton(
                            onClick = { onNavigateRiwayat(pasienId) },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.height(44.dp)
                        ) {
                            Text("Cek Riwayat", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = Primary)
                        }
                    }
                }
            }

            item {
                Text(
                    text = "Daftar Obat Aktif",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = OnSurface
                )
            }

            if (patientObat.isEmpty()) {
                item {
                    InfoCalloutBox(text = "Belum ada obat yang diresepkan untuk pasien ini.")
                }
            } else {
                items(patientObat) { obat ->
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
                                StatusBadge(status = if (obat.stok > 3) "Stok: ${obat.stok}" else "Stok Menipis")
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = "Dosis: ${obat.dosis} · ${obat.frekuensi}", fontSize = 14.sp, color = TextSecondary)
                            Text(text = "Aturan: ${obat.aturanKhusus} (${obat.jamMinum})", fontSize = 14.sp, color = TextSecondary)
                        }
                    }
                }
            }
        }
    }
}
