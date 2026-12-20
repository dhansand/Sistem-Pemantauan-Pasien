package com.medremind.app.ui.dokter

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.medremind.app.data.local.entity.JadwalKontrolEntity
import com.medremind.app.domain.SesiKontrol
import com.medremind.app.notification.ReminderScheduler
import com.medremind.app.ui.components.PrimaryCapsuleButton
import com.medremind.app.ui.theme.*
import java.util.UUID


@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun DokterInputJadwalKontrolScreen(
    pasienId: String,
    onSaveJadwal: (JadwalKontrolEntity) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var lokasi by remember { mutableStateOf("Poli Jantung & Metabolik RS Hermina") }
    var catatan by remember { mutableStateOf("Bawa hasil lab terakhir dan cek tekanan darah") }
    var hariKedepan by remember { mutableStateOf("3") }
    var selectedSesi by remember { mutableStateOf(SesiKontrol.DAFTAR_SESI.first()) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Atur Jadwal Kontrol Pasien", fontWeight = FontWeight.Bold) },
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = lokasi,
                onValueChange = { lokasi = it },
                label = { Text("Lokasi Rumah Sakit / Klinik") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            OutlinedTextField(
                value = hariKedepan,
                onValueChange = { hariKedepan = it },
                label = { Text("Kontrol dalam berapa hari ke depan (Cth: 3)") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            Column {
                Text(
                    text = "Pilih Jam Sesi",
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    color = TextSecondary
                )
                Spacer(modifier = Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SesiKontrol.DAFTAR_SESI.forEach { sesi ->
                        FilterChip(
                            selected = (selectedSesi == sesi),
                            onClick = { selectedSesi = sesi },
                            label = { Text(sesi, fontWeight = FontWeight.Medium) }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = catatan,
                onValueChange = { catatan = it },
                label = { Text("Catatan / Instruksi Kontrol") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(120.dp),
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            PrimaryCapsuleButton(
                text = "Simpan & Jadwalkan Notifikasi (H-3 & H-1)",
                onClick = {
                    val days = hariKedepan.toLongOrNull() ?: 3L
                    val tanggalKontrol = System.currentTimeMillis() + (days * 24 * 60 * 60 * 1000)
                    val jadwalId = "jk_" + UUID.randomUUID().toString().take(6)

                    val jadwal = JadwalKontrolEntity(
                        id = jadwalId,
                        pasienId = pasienId,
                        dokterId = "d1",
                        tanggalKontrol = tanggalKontrol,
                        lokasi = lokasi,
                        sesi = selectedSesi,
                        catatan = catatan,
                        status = "AKAN_DATANG"
                    )

                    // Schedule H-3 and H-1 notifications
                    ReminderScheduler.scheduleAppointmentReminder(context, jadwalId, tanggalKontrol, lokasi)

                    onSaveJadwal(jadwal)
                    onBack()
                }
            )
        }
    }
}
