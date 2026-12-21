package com.medremind.app.ui.pasien

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.medremind.app.data.local.entity.ObatEntity
import com.medremind.app.ui.components.PrimaryCapsuleButton
import com.medremind.app.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PasienActionPlanScreen(
    pasienId: String,
    obatList: List<ObatEntity>,
    onBack: () -> Unit
) {
    val patientObat = obatList.filter { it.pasienId == pasienId }
    var selectedObatForDetail by remember { mutableStateOf<ObatEntity?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Daftar Obat", fontWeight = FontWeight.Bold) },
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = "Jadwal Konsumsi Obat",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = OnSurface
                )
            }

            if (patientObat.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = CardDefaults.cardColors(containerColor = CardSurface)
                    ) {
                        Box(modifier = Modifier.padding(24.dp), contentAlignment = Alignment.Center) {
                            Text("Belum ada daftar obat dari dokter.", color = TextSecondary)
                        }
                    }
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
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(text = obat.namaObat, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                // Status badge "Akan Datang" removed as requested
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(text = "Jam Minum: ${obat.jamMinum}", fontSize = 14.sp, color = Primary, fontWeight = FontWeight.SemiBold)
                            Text(text = "Dosis: ${obat.dosis} (${obat.aturanKhusus})", fontSize = 14.sp, color = TextSecondary)
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                Button(
                                    onClick = { selectedObatForDetail = obat },
                                    shape = RoundedCornerShape(10.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Primary)
                                ) {
                                    Icon(Icons.Default.Info, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Detail", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    // Detail Modal Dialog for showing scheduling details & instructions
    selectedObatForDetail?.let { obat ->
        AlertDialog(
            onDismissRequest = { selectedObatForDetail = null },
            confirmButton = {
                PrimaryCapsuleButton(
                    text = "Tutup Detail",
                    onClick = { selectedObatForDetail = null }
                )
            },
            title = {
                Text(
                    text = "Detail Penggunaan Obat",
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(text = obat.namaObat, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Primary)
                    HorizontalDivider(color = TextSecondary.copy(alpha = 0.2f))

                    Text(text = "• Dosis Obat: ${obat.dosis}", fontSize = 14.sp, color = OnSurface)
                    Text(text = "• Frekuensi: ${obat.frekuensi}", fontSize = 14.sp, color = OnSurface)
                    Text(text = "• Jam Minum Terjadwal: ${obat.jamMinum}", fontSize = 14.sp, color = OnSurface)
                    Text(text = "• Aturan Khusus: ${obat.aturanKhusus}", fontSize = 14.sp, color = OnSurface)
                    Text(text = "• Sisa Stok Obat: ${obat.stok} unit", fontSize = 14.sp, color = OnSurface)

                    Spacer(modifier = Modifier.height(4.dp))
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(8.dp),
                        colors = CardDefaults.cardColors(containerColor = LavenderContainer)
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(text = "Tata Cara Minum Obat:", fontWeight = FontWeight.Bold, fontSize = 13.sp, color = OnLavenderContainer)
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "1. Minum obat tepat pada jam terjadwal (${obat.jamMinum}).\n2. Konsumsi obat ${obat.aturanKhusus.lowercase()}.\n3. Konfirmasi setelah minum obat dengan menyertakan foto bukti.",
                                fontSize = 12.sp,
                                color = OnLavenderContainer
                            )
                        }
                    }
                }
            },
            containerColor = Surface,
            shape = RoundedCornerShape(16.dp)
        )
    }
}
