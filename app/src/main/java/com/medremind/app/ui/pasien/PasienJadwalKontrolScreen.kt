package com.medremind.app.ui.pasien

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
import com.medremind.app.notification.ReminderScheduler
import com.medremind.app.ui.components.InfoCalloutBox
import com.medremind.app.ui.components.PrimaryCapsuleButton
import com.medremind.app.ui.theme.*
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PasienJadwalKontrolScreen(
    pasienId: String,
    onSaveJadwal: (JadwalKontrolEntity) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val dokterName = "Dr. dr. H. Hendra Sp.PD" // Patient connected to 1 doctor

    val rumahSakitOptions = listOf(
        "RSUD Dr. Soetomo - Surabaya",
        "RS Hermina - Surabaya",
        "RS Siloam Hospitals - Surabaya",
        "RS Mayapada - Surabaya"
    )
    var selectedRumahSakit by remember { mutableStateOf(rumahSakitOptions.first()) }
    var expandedHospitalDropdown by remember { mutableStateOf(false) }

    val sesiJamOptions = listOf(
        "Sesi 1 (08:00 - 09:00)",
        "Sesi 2 (10:00 - 11:00)",
        "Sesi 3 (13:00 - 14:00)",
        "Sesi 4 (15:00 - 16:00)"
    )
    var selectedSesiJam by remember { mutableStateOf(sesiJamOptions[2]) } // Default 13:00 - 14:00

    var hariKedepan by remember { mutableStateOf("3") }
    var catatan by remember { mutableStateOf("Kontrol rutin kesehatan & bawa hasil lab / resep obat") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Jadwal Kontrol Dokter", fontWeight = FontWeight.Bold) },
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
            InfoCalloutBox(
                text = "Pendaftaran Jadwal Kontrol Pasien: Anda terhubung langsung dengan dokter spesialis penanggung jawab Anda."
            )

            // 1. Fixed Assigned Doctor Information
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(containerColor = CardSurface)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(text = "Dokter Penanggung Jawab", fontSize = 12.sp, color = TextSecondary)
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(text = dokterName, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Primary)
                    Text(text = "Spesialis Penyakit Dalam (Sp.PD)", fontSize = 13.sp, color = OnSurface)
                }
            }

            // 2. Dropdown Pilih Rumah Sakit Tempat Dokter
            Text(text = "Pilih Rumah Sakit Dokter", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = OnSurface)
            ExposedDropdownMenuBox(
                expanded = expandedHospitalDropdown,
                onExpandedChange = { expandedHospitalDropdown = !expandedHospitalDropdown },
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = selectedRumahSakit,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Rumah Sakit Tempat Praktek") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedHospitalDropdown) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(),
                    shape = RoundedCornerShape(12.dp)
                )
                ExposedDropdownMenu(
                    expanded = expandedHospitalDropdown,
                    onDismissRequest = { expandedHospitalDropdown = false }
                ) {
                    rumahSakitOptions.forEach { rs ->
                        DropdownMenuItem(
                            text = { Text(rs) },
                            onClick = {
                                selectedRumahSakit = rs
                                expandedHospitalDropdown = false
                            }
                        )
                    }
                }
            }

            // 3. Choice Options for 4 Time Sessions
            Text(text = "Pilih Sesi Jam Kontrol (4 Pilihan)", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = OnSurface)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                sesiJamOptions.forEach { sesi ->
                    val isSelected = selectedSesiJam == sesi
                    OutlinedButton(
                        onClick = { selectedSesiJam = sesi },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (isSelected) Primary.copy(alpha = 0.12f) else Surface,
                            contentColor = if (isSelected) Primary else OnSurface
                        ),
                        border = ButtonDefaults.outlinedButtonBorder.copy(
                            brush = androidx.compose.ui.graphics.SolidColor(if (isSelected) Primary else TextSecondary.copy(alpha = 0.3f))
                        )
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(text = sesi, fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal)
                            if (isSelected) {
                                Text("✓ Terpilih", color = Primary, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            // 4. Hari Kedepan
            OutlinedTextField(
                value = hariKedepan,
                onValueChange = { hariKedepan = it },
                label = { Text("Kontrol Dalam Berapa Hari Ke Depan (Cth: 3)") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            // 5. Catatan
            OutlinedTextField(
                value = catatan,
                onValueChange = { catatan = it },
                label = { Text("Catatan Keluhan / Instruksi") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(100.dp),
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(12.dp))

            // 6. Save Button
            PrimaryCapsuleButton(
                text = "Simpan Jadwal Kontrol Saya",
                onClick = {
                    val days = hariKedepan.toLongOrNull() ?: 3L
                    val tanggalKontrol = System.currentTimeMillis() + (days * 24 * 60 * 60 * 1000)
                    val jadwalId = "jk_" + UUID.randomUUID().toString().take(6)

                    val jadwal = JadwalKontrolEntity(
                        id = jadwalId,
                        pasienId = pasienId,
                        tanggalKontrol = tanggalKontrol,
                        lokasi = selectedRumahSakit,
                        status = "AKAN_DATANG",
                        namaDokter = dokterName,
                        sesiJam = selectedSesiJam
                    )

                    ReminderScheduler.scheduleAppointmentReminder(context, jadwalId, tanggalKontrol, selectedRumahSakit)

                    onSaveJadwal(jadwal)
                    onBack()
                }
            )
        }
    }
}
