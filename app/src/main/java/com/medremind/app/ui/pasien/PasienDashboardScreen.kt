package com.medremind.app.ui.pasien

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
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
    onNavigateDaftarObat: () -> Unit,
    onNavigateDetailResep: () -> Unit,
    onNavigateJadwalKontrol: (String) -> Unit,
    onNavigateKonfirmasiDosis: (String) -> Unit,
    onNavigateRiwayat: (String) -> Unit,
    onNavigatePengaturan: (String, String) -> Unit
) {
    val context = LocalContext.current
    val pasien = pasienList.find { id -> id.id == pasienId } ?: pasienList.firstOrNull() ?: PasienEntity(pasienId, "Budi Santoso", "", "Diabetes Tipe 2", 88)
    val patientObat = obatList.filter { it.pasienId == pasien.id }
    val lowStockObat = patientObat.filter { it.stok <= 3 }

    // Target specific time slot for pengingat (e.g. 19:00 as specified in requirement)
    var selectedJamTarget by remember { mutableStateOf("19:00") }
    val timeOptions = listOf("08:00", "13:00", "19:00", "21:00")
    val filteredObatPengingat = patientObat.filter { it.jamMinum.contains(selectedJamTarget) }.ifEmpty {
        if (patientObat.isNotEmpty()) listOf(patientObat.first()) else emptyList()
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

            // Action buttons: "Daftar Obat" and "Resep Apotek"
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Button(
                        onClick = onNavigateDaftarObat,
                        modifier = Modifier.weight(1f).height(46.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Primary)
                    ) {
                        Text("Daftar Obat", fontWeight = FontWeight.Bold)
                    }
                    OutlinedButton(
                        onClick = onNavigateDetailResep,
                        modifier = Modifier.weight(1f).height(46.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Resep Apotek", color = Primary, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // Button for "Jadwal Kontrol Dokter"
            item {
                Button(
                    onClick = { onNavigateJadwalKontrol(pasien.id) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = SecondaryHeroText)
                ) {
                    Icon(Icons.Default.DateRange, contentDescription = null, tint = Surface)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Jadwal Kontrol Dokter Saya", fontWeight = FontWeight.Bold, color = Surface)
                }
            }

            // Button for "Cek Riwayat Kesehatan (Riwayat Sakit)"
            item {
                OutlinedButton(
                    onClick = { onNavigateRiwayat(pasien.id) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Text("Cek Riwayat Kesehatan (Riwayat Sakit)", fontWeight = FontWeight.Bold, color = Primary)
                }
            }

            // Emergency / Hospital Quick Contact Callout Card
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.4f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Panggilan Darurat / Dokter",
                                fontWeight = FontWeight.Bold,
                                fontSize = 14.sp,
                                color = MaterialTheme.colorScheme.error
                            )
                            Text(
                                text = "RSUD Dr. Soetomo (0812-3456-7890)",
                                fontSize = 12.sp,
                                color = OnSurface
                            )
                        }
                        Button(
                            onClick = {
                                val intent = Intent(Intent.ACTION_DIAL).apply {
                                    data = Uri.parse("tel:081234567890")
                                }
                                context.startActivity(intent)
                            },
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                        ) {
                            Icon(Icons.Default.Call, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Panggil", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        }
                    }
                }
            }

            // Heading: "Daftar Pengingat Obat"
            item {
                Column {
                    Text(
                        text = "Daftar Pengingat Obat",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = OnSurface
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Menampilkan obat yang harus diminum pada jam pilihan ($selectedJamTarget WIB)",
                        fontSize = 13.sp,
                        color = TextSecondary
                    )
                }
            }

            // Aesthetic Horizontal Scrollable Time Tabs (LazyRow)
            item {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    contentPadding = PaddingValues(vertical = 4.dp)
                ) {
                    items(timeOptions) { jam ->
                        val isSelected = selectedJamTarget == jam
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(20.dp))
                                .background(if (isSelected) Primary else LavenderContainer)
                                .border(
                                    width = 1.dp,
                                    color = if (isSelected) Primary else Primary.copy(alpha = 0.2f),
                                    shape = RoundedCornerShape(20.dp)
                                )
                                .clickable { selectedJamTarget = jam }
                                .padding(horizontal = 16.dp, vertical = 10.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Notifications,
                                    contentDescription = null,
                                    tint = if (isSelected) OnPrimary else Primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = "Jam $jam",
                                    color = if (isSelected) OnPrimary else OnLavenderContainer,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            if (filteredObatPengingat.isEmpty()) {
                item {
                    InfoCalloutBox(text = "Tidak ada jadwal minum obat pada jam $selectedJamTarget.")
                }
            } else {
                items(filteredObatPengingat) { obat ->
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = CardSurface),
                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                    ) {
                        Column(modifier = Modifier.padding(18.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = obat.namaObat,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 17.sp,
                                    color = OnSurface
                                )
                                StatusBadge(status = "Pengingat $selectedJamTarget")
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(16.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "💊 Dosis: ${obat.dosis}",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = Primary
                                )
                                Text(
                                    text = "🍽️ ${obat.aturanKhusus}",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.Medium,
                                    color = TextSecondary
                                )
                            }
                            Spacer(modifier = Modifier.height(14.dp))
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
