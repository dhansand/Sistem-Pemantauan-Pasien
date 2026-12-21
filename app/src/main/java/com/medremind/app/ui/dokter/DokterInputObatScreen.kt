package com.medremind.app.ui.dokter

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.medremind.app.data.local.entity.ObatEntity
import com.medremind.app.data.local.entity.ResepEntity
import com.medremind.app.ui.components.*
import com.medremind.app.ui.theme.*
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun DokterInputObatScreen(
    pasienId: String,
    onSaveObat: (ObatEntity, ResepEntity?) -> Unit,
    onBack: () -> Unit
) {
    var jenisObat by remember { mutableStateOf("Obat Tablet") } // "Obat Tablet" or "Obat Sirup"

    var namaObat by remember { mutableStateOf("") }
    var dosisCount by remember { mutableIntStateOf(1) } // For +/- dosage counter
    var dosisUnit by remember { mutableStateOf("Tablet") }

    var frekuensiCount by remember { mutableIntStateOf(2) } // 2x Sehari
    var hariCount by remember { mutableIntStateOf(3) } // 3 Hari

    var jamChips by remember { mutableStateOf(listOf("08:00", "19:00")) }
    var newJamInput by remember { mutableStateOf("") }

    var aturanKhusus by remember { mutableStateOf("Sesudah Makan") } // "Sebelum Makan" or "Sesudah Makan"
    var stokInput by remember { mutableStateOf("15") }

    var fotoResepUri by remember { mutableStateOf<Uri?>(null) }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            fotoResepUri = uri
        }
    }

    // Update dosage unit when switching jenis obat
    LaunchedEffect(jenisObat) {
        if (jenisObat == "Obat Tablet") {
            dosisUnit = "Tablet"
            if (namaObat.isBlank() || namaObat == "Sirup Paracetamol 120mg/5ml") namaObat = "Metformin 500mg"
        } else {
            dosisUnit = "ml"
            if (namaObat.isBlank() || namaObat == "Metformin 500mg") namaObat = "Sirup Paracetamol 120mg/5ml"
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Input Obat Dokter", fontWeight = FontWeight.Bold) },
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
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(18.dp)
        ) {
            // 1. Filter buttons: Obat Tablet vs Obat Sirup
            Text("Pilih Jenis Obat", fontWeight = FontWeight.Bold, fontSize = 15.sp, color = OnSurface)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                listOf("Obat Tablet", "Obat Sirup").forEach { type ->
                    val isSelected = jenisObat == type
                    Button(
                        onClick = { jenisObat = type },
                        modifier = Modifier.weight(1f).height(46.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isSelected) Primary else LavenderContainer,
                            contentColor = if (isSelected) OnPrimary else OnLavenderContainer
                        )
                    ) {
                        Text(text = type, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    }
                }
            }

            // 2. Form Nama Obat
            OutlinedTextField(
                value = namaObat,
                onValueChange = { namaObat = it },
                label = { Text("Nama Obat") },
                placeholder = { Text(if (jenisObat == "Obat Tablet") "Metformin 500mg" else "Sirup Paracetamol") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            // 3. Dosis (Tambah Kurang Counter Shopee Style)
            Text(text = "Dosis Obat ($dosisUnit)", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = OnSurface)
            QuantityPicker(
                label = "$dosisCount $dosisUnit",
                onDecrease = { if (dosisCount > 1) dosisCount-- },
                onIncrease = { dosisCount++ }
            )

            // 4. Frekuensi & Hari (Berhubungan Langsung)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = "Frekuensi Obat", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = OnSurface)
                    Spacer(modifier = Modifier.height(4.dp))
                    QuantityPicker(
                        label = "${frekuensiCount}x Sehari",
                        onDecrease = { if (frekuensiCount > 1) frekuensiCount-- },
                        onIncrease = { frekuensiCount++ }
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(text = "Durasi Hari", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = OnSurface)
                    Spacer(modifier = Modifier.height(4.dp))
                    QuantityPicker(
                        label = "$hariCount Hari",
                        onDecrease = { if (hariCount > 1) hariCount-- },
                        onIncrease = { hariCount++ }
                    )
                }
            }

            // 5. Input Chip Jam Minum Obat
            Text(text = "Jam Minum Obat (Input Chip)", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = OnSurface)
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                jamChips.forEach { jam ->
                    InputChip(
                        selected = true,
                        onClick = {},
                        label = { Text(jam, fontWeight = FontWeight.Bold) },
                        trailingIcon = {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Hapus Jam",
                                modifier = Modifier
                                    .size(16.dp)
                                    .clickable {
                                        jamChips = jamChips.filter { it != jam }
                                    }
                            )
                        },
                        colors = InputChipDefaults.inputChipColors(
                            selectedContainerColor = Primary.copy(alpha = 0.15f),
                            selectedLabelColor = Primary
                        ),
                        shape = RoundedCornerShape(20.dp)
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = newJamInput,
                    onValueChange = { newJamInput = it },
                    placeholder = { Text("Contoh: 13:00") },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true
                )
                Button(
                    onClick = {
                        if (newJamInput.isNotBlank() && !jamChips.contains(newJamInput.trim())) {
                            jamChips = jamChips + newJamInput.trim()
                            newJamInput = ""
                        }
                    },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = Primary)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Tambah")
                }
            }

            // Quick Jam Preset Chips
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf("08:00", "13:00", "19:00", "21:00").forEach { preset ->
                    SuggestionChip(
                        onClick = {
                            if (!jamChips.contains(preset)) {
                                jamChips = jamChips + preset
                            }
                        },
                        label = { Text("+ $preset", fontSize = 12.sp) }
                    )
                }
            }

            // 6. Aturan Khusus: Sebelum Makan vs Sesudah Makan
            Text(text = "Aturan Minum Obat", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = OnSurface)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                listOf("Sebelum Makan", "Sesudah Makan").forEach { option ->
                    val isSelected = aturanKhusus == option
                    OutlinedButton(
                        onClick = { aturanKhusus = option },
                        modifier = Modifier.weight(1f).height(44.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = if (isSelected) Primary.copy(alpha = 0.1f) else Surface,
                            contentColor = if (isSelected) Primary else TextSecondary
                        ),
                        border = ButtonDefaults.outlinedButtonBorder.copy(
                            brush = androidx.compose.ui.graphics.SolidColor(if (isSelected) Primary else TextSecondary.copy(alpha = 0.4f))
                        )
                    ) {
                        Text(text = option, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
            }

            // 7. Jumlah Stok Yang Harus Dihabiskan (Tambah Kurang + Manual Field)
            Text(text = "Jumlah Stok Yang Harus Dihabiskan", fontWeight = FontWeight.Bold, fontSize = 14.sp, color = OnSurface)
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                val currentStokVal = stokInput.toIntOrNull() ?: 0
                IconButton(
                    onClick = {
                        if (currentStokVal > 0) stokInput = (currentStokVal - 1).toString()
                    },
                    modifier = Modifier
                        .size(44.dp)
                        .background(LavenderContainer, CircleShape)
                ) {
                    Text("-", fontSize = 22.sp, fontWeight = FontWeight.Bold, color = Primary)
                }

                OutlinedTextField(
                    value = stokInput,
                    onValueChange = { stokInput = it },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(12.dp),
                    singleLine = true,
                    label = { Text("Jumlah Stok") }
                )

                IconButton(
                    onClick = {
                        stokInput = (currentStokVal + 1).toString()
                    },
                    modifier = Modifier
                        .size(44.dp)
                        .background(LavenderContainer, CircleShape)
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Tambah Stok", tint = Primary)
                }
            }

            // 8. Pilih Foto Resep Dokter
            OutlinedButton(
                onClick = { imagePickerLauncher.launch("image/*") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(if (fotoResepUri == null) "Pilih Foto Resep Dokter" else "Foto Resep Terpilih ✓")
            }

            Spacer(modifier = Modifier.height(8.dp))

            // 9. Simpan dan Kirim Resep
            PrimaryCapsuleButton(
                text = "Simpan dan Kirim Resep",
                onClick = {
                    val obatId = "o_" + UUID.randomUUID().toString().take(6)
                    val resepId = "r_" + UUID.randomUUID().toString().take(6)
                    val jamFormatted = jamChips.ifEmpty { listOf("08:00", "19:00") }.joinToString(", ")
                    val obat = ObatEntity(
                        id = obatId,
                        resepId = resepId,
                        pasienId = pasienId,
                        namaObat = namaObat.ifBlank { if (jenisObat == "Obat Tablet") "Metformin 500mg" else "Sirup Paracetamol 120mg" },
                        dosis = "$dosisCount $dosisUnit",
                        frekuensi = "${frekuensiCount}x Sehari ($hariCount Hari)",
                        jamMinum = jamFormatted,
                        aturanKhusus = aturanKhusus,
                        stok = stokInput.toIntOrNull() ?: 15
                    )
                    val resep = ResepEntity(
                        id = resepId,
                        pasienId = pasienId,
                        namaDokter = "Dr. dr. H. Hendra Sp.PD",
                        tanggalResep = System.currentTimeMillis(),
                        fotoResepUri = fotoResepUri?.toString() ?: ""
                    )
                    onSaveObat(obat, resep)
                    onBack()
                }
            )
        }
    }
}

@Composable
fun QuantityPicker(
    label: String,
    onDecrease: () -> Unit,
    onIncrease: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = CardSurface),
        border = CardDefaults.outlinedCardBorder()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onDecrease,
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(LavenderContainer)
            ) {
                Text("-", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Primary)
            }

            Text(
                text = label,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                color = OnSurface
            )

            IconButton(
                onClick = onIncrease,
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(LavenderContainer)
            ) {
                Icon(Icons.Default.Add, contentDescription = "Tambah", tint = Primary, modifier = Modifier.size(18.dp))
            }
        }
    }
}
