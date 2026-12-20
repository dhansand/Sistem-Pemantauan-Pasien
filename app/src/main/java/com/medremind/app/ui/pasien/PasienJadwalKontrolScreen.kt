package com.medremind.app.ui.pasien

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.medremind.app.data.local.entity.DokterEntity
import com.medremind.app.data.local.entity.JadwalKontrolEntity
import com.medremind.app.data.local.entity.PasienEntity
import com.medremind.app.domain.SesiKontrol
import com.medremind.app.notification.ReminderScheduler
import com.medremind.app.ui.components.*
import com.medremind.app.ui.theme.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PasienJadwalKontrolScreen(
    pasienId: String,
    pasienList: List<PasienEntity>,
    dokterList: List<DokterEntity>,
    jadwalList: List<JadwalKontrolEntity>,
    onSaveJadwal: (JadwalKontrolEntity) -> Unit,
    onCheckConflict: suspend (dokterId: String, sesi: String, startOfDay: Long, endOfDay: Long) -> Boolean,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val pasien = pasienList.find { it.id == pasienId } ?: pasienList.firstOrNull() ?: PasienEntity(pasienId, "Pasien", "", "", 88)
    val dokter = dokterList.find { it.id == pasien.dokterId } ?: dokterList.firstOrNull() ?: DokterEntity("d1", "Dr. dr. H. Hendra Sp.PD", "Spesialis Penyakit Dalam", "RS Hermina Yogyakarta | RSUP Dr. Sardjito")

    val patientJadwal = remember(jadwalList, pasienId) {
        jadwalList.filter { it.pasienId == pasienId }
            .sortedBy { it.tanggalKontrol }
    }

    var showForm by remember { mutableStateOf(false) }

    // Form states
    var selectedRumahSakit by remember { mutableStateOf("") }
    var selectedDateMillis by remember { mutableStateOf<Long?>(null) }
    var selectedSesi by remember { mutableStateOf("") }
    var catatanText by remember { mutableStateOf("") }

    var expandedHospital by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isCheckingConflict by remember { mutableStateOf(false) }
    val coroutineScope = rememberCoroutineScope()

    val hospitalOptions = remember(dokter) {
        dokter.rumahSakit.split("|").map { it.trim() }.filter { it.isNotEmpty() }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = selectedDateMillis ?: System.currentTimeMillis()
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        val sel = datePickerState.selectedDateMillis
                        if (sel != null) {
                            selectedDateMillis = sel
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Batal")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Jadwal Kontrol", fontWeight = FontWeight.Bold) },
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Jadwal Kontrol Terdaftar",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = OnSurface
                    )
                    Button(
                        onClick = { showForm = !showForm },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Primary)
                    ) {
                        Text(if (showForm) "Tutup Form" else "Buat Jadwal Kontrol")
                    }
                }
            }

            if (patientJadwal.isEmpty()) {
                item {
                    InfoCalloutBox(text = "Belum ada jadwal kontrol terdaftar.")
                }
            } else {
                items(patientJadwal) { jadwal ->
                    val dokterNama = dokterList.find { it.id == jadwal.dokterId }?.nama ?: dokter.nama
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
                                Text(
                                    text = SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(jadwal.tanggalKontrol)),
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 16.sp,
                                    color = OnSurface
                                )
                                StatusBadge(status = jadwal.status)
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            if (jadwal.sesi.isNotBlank()) {
                                Text(text = "Sesi: ${jadwal.sesi}", fontSize = 14.sp, color = Primary, fontWeight = FontWeight.SemiBold)
                            }
                            Text(text = "Rumah Sakit: ${jadwal.lokasi}", fontSize = 14.sp, color = TextSecondary)
                            Text(text = "Dokter: $dokterNama", fontSize = 14.sp, color = TextSecondary)
                            if (jadwal.catatan.isNotBlank()) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(text = "Catatan: ${jadwal.catatan}", fontSize = 13.sp, color = TextSecondary)
                            }
                        }
                    }
                }
            }

            if (showForm) {
                item {
                    HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
                    Text(
                        text = "Form Pengajuan Jadwal Kontrol",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = OnSurface
                    )
                }

                if (errorMessage != null) {
                    item {
                        InfoCalloutBox(text = "Error: $errorMessage")
                    }
                }

                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = CardSurface)
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            // Dokter (Read only)
                            OutlinedTextField(
                                value = "${dokter.nama} (${dokter.spesialisasi})",
                                onValueChange = {},
                                label = { Text("Dokter Penanggung Jawab") },
                                readOnly = true,
                                enabled = false,
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            )

                            // Dropdown Rumah Sakit
                            ExposedDropdownMenuBox(
                                expanded = expandedHospital,
                                onExpandedChange = { expandedHospital = !expandedHospital }
                            ) {
                                OutlinedTextField(
                                    value = selectedRumahSakit,
                                    onValueChange = {},
                                    readOnly = true,
                                    label = { Text("Pilih Rumah Sakit *") },
                                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedHospital) },
                                    modifier = Modifier
                                        .menuAnchor()
                                        .fillMaxWidth(),
                                    shape = RoundedCornerShape(12.dp)
                                )
                                ExposedDropdownMenu(
                                    expanded = expandedHospital,
                                    onDismissRequest = { expandedHospital = false }
                                ) {
                                    hospitalOptions.forEach { option ->
                                        DropdownMenuItem(
                                            text = { Text(option) },
                                            onClick = {
                                                selectedRumahSakit = option
                                                expandedHospital = false
                                            }
                                        )
                                    }
                                }
                            }

                            // Tanggal
                            val dateText = selectedDateMillis?.let {
                                SimpleDateFormat("dd MMMM yyyy", Locale.getDefault()).format(Date(it))
                            } ?: ""

                            OutlinedTextField(
                                value = dateText,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text("Pilih Tanggal Kontrol *") },
                                trailingIcon = {
                                    IconButton(onClick = { showDatePicker = true }) {
                                        Icon(Icons.Default.DateRange, contentDescription = "Pilih Tanggal")
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp)
                            )

                            // Jam Sesi
                            Column {
                                Text(
                                    text = "Pilih Jam Sesi *",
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

                            // Catatan
                            OutlinedTextField(
                                value = catatanText,
                                onValueChange = { catatanText = it },
                                label = { Text("Catatan / Keluhan (Opsional)") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(100.dp),
                                shape = RoundedCornerShape(12.dp)
                            )

                            Spacer(modifier = Modifier.height(8.dp))

                            PrimaryCapsuleButton(
                                text = if (isCheckingConflict) "Memeriksa..." else "Ajukan Jadwal Kontrol",
                                enabled = !isCheckingConflict,
                                onClick = {
                                    errorMessage = null
                                    if (selectedRumahSakit.isBlank() || selectedDateMillis == null || selectedSesi.isBlank()) {
                                        errorMessage = "Rumah sakit, tanggal, dan jam sesi wajib diisi."
                                        return@PrimaryCapsuleButton
                                    }

                                    val dateMillis = selectedDateMillis!!
                                    val nowCal = Calendar.getInstance().apply {
                                        set(Calendar.HOUR_OF_DAY, 0)
                                        set(Calendar.MINUTE, 0)
                                        set(Calendar.SECOND, 0)
                                        set(Calendar.MILLISECOND, 0)
                                    }

                                    if (dateMillis < nowCal.timeInMillis) {
                                        errorMessage = "Tanggal kontrol hanya boleh hari ini atau setelahnya."
                                        return@PrimaryCapsuleButton
                                    }

                                    val cal = Calendar.getInstance().apply {
                                        timeInMillis = dateMillis
                                        set(Calendar.HOUR_OF_DAY, 0)
                                        set(Calendar.MINUTE, 0)
                                        set(Calendar.SECOND, 0)
                                        set(Calendar.MILLISECOND, 0)
                                    }
                                    val startOfDay = cal.timeInMillis

                                    cal.set(Calendar.HOUR_OF_DAY, 23)
                                    cal.set(Calendar.MINUTE, 59)
                                    cal.set(Calendar.SECOND, 59)
                                    cal.set(Calendar.MILLISECOND, 999)
                                    val endOfDay = cal.timeInMillis

                                    isCheckingConflict = true
                                    coroutineScope.launch(Dispatchers.Main) {
                                        val hasConflict = onCheckConflict(dokter.id, selectedSesi, startOfDay, endOfDay)
                                        isCheckingConflict = false
                                        if (hasConflict) {
                                            errorMessage = "Jadwal pada tanggal dan sesi ini sudah terisi pasien lain. Silakan pilih sesi atau tanggal lain."
                                        } else {
                                            val jadwalId = "jk_" + UUID.randomUUID().toString().take(6)
                                            val jadwal = JadwalKontrolEntity(
                                                id = jadwalId,
                                                pasienId = pasienId,
                                                dokterId = dokter.id,
                                                tanggalKontrol = dateMillis,
                                                lokasi = selectedRumahSakit,
                                                sesi = selectedSesi,
                                                catatan = catatanText,
                                                status = "AKAN_DATANG"
                                            )

                                            ReminderScheduler.scheduleAppointmentReminder(context, jadwalId, dateMillis, selectedRumahSakit)
                                            onSaveJadwal(jadwal)
                                            showForm = false
                                            selectedRumahSakit = ""
                                            selectedDateMillis = null
                                            selectedSesi = ""
                                            catatanText = ""
                                        }
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
