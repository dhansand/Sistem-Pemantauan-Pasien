package com.medremind.app.ui.dokter

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.medremind.app.data.local.entity.ObatEntity
import com.medremind.app.data.local.entity.ResepEntity
import com.medremind.app.ui.components.*
import com.medremind.app.ui.theme.*
import java.util.UUID


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DokterInputObatScreen(
    pasienId: String,
    onSaveObat: (ObatEntity, ResepEntity?) -> Unit,
    onBack: () -> Unit
) {
    var namaObat by remember { mutableStateOf("") }
    var dosis by remember { mutableStateOf("") }
    var frekuensi by remember { mutableStateOf("2x Sehari") }
    var jamMinum by remember { mutableStateOf("08:00, 19:00") }
    var aturanKhusus by remember { mutableStateOf("Sesudah makan") }
    var stok by remember { mutableStateOf("15") }
    var fotoResepUri by remember { mutableStateOf<Uri?>(null) }

    val imagePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            fotoResepUri = uri
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Input Obat & Resep", fontWeight = FontWeight.Bold) },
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
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = namaObat,
                onValueChange = { namaObat = it },
                label = { Text("Nama Obat") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            OutlinedTextField(
                value = dosis,
                onValueChange = { dosis = it },
                label = { Text("Dosis (Contoh: 1 Tablet)") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            OutlinedTextField(
                value = frekuensi,
                onValueChange = { frekuensi = it },
                label = { Text("Frekuensi (Contoh: 2x Sehari)") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            OutlinedTextField(
                value = jamMinum,
                onValueChange = { jamMinum = it },
                label = { Text("Jam Minum (Contoh: 08:00, 19:00)") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            OutlinedTextField(
                value = aturanKhusus,
                onValueChange = { aturanKhusus = it },
                label = { Text("Aturan Khusus (Contoh: Sesudah makan)") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            OutlinedTextField(
                value = stok,
                onValueChange = { stok = it },
                label = { Text("Jumlah Stok Awal") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                singleLine = true
            )

            OutlinedButton(
                onClick = { imagePickerLauncher.launch("image/*") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text(if (fotoResepUri == null) "Pilih Foto Resep Dokter" else "Foto Resep Terpilih ✓")
            }

            Spacer(modifier = Modifier.height(16.dp))

            PrimaryCapsuleButton(
                text = "Simpan & Kirim Resep",
                onClick = {
                    val obatId = "o_" + UUID.randomUUID().toString().take(6)
                    val resepId = "r_" + UUID.randomUUID().toString().take(6)
                    val obat = ObatEntity(
                        id = obatId,
                        resepId = resepId,
                        pasienId = pasienId,
                        namaObat = namaObat.ifBlank { "Paracetamol 500mg" },
                        dosis = dosis.ifBlank { "1 Tablet" },
                        frekuensi = frekuensi,
                        jamMinum = jamMinum,
                        aturanKhusus = aturanKhusus,
                        stok = stok.toIntOrNull() ?: 15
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

