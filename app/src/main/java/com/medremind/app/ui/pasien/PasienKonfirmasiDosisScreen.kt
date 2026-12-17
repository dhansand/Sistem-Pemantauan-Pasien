package com.medremind.app.ui.pasien

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.medremind.app.data.local.entity.LogKonsumsiEntity
import com.medremind.app.data.local.entity.ObatEntity
import com.medremind.app.ui.components.PrimaryCapsuleButton
import com.medremind.app.ui.theme.*
import java.io.File
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PasienKonfirmasiDosisScreen(
    obatId: String,
    obatList: List<ObatEntity>,
    onKonfirmasi: (LogKonsumsiEntity, ObatEntity) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val obat = obatList.find { it.id == obatId } ?: obatList.firstOrNull() ?: ObatEntity(obatId, "r1", "p1", "Metformin", "1 Tablet", "2x", "08:00", "Sesudah makan", 14)

    var capturedImageUri by remember { mutableStateOf<Uri?>(null) }
    val photoFile = remember {
        File(context.cacheDir, "images_${System.currentTimeMillis()}.jpg").apply {
            parentFile?.mkdirs()
        }
    }
    val photoUri = remember {
        FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            photoFile
        )
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            capturedImageUri = photoUri
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Konfirmasi Dosis Obat", fontWeight = FontWeight.Bold) },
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
                .padding(24.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CardSurface)
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Text(text = obat.namaObat, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = OnSurface)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = "Dosis: ${obat.dosis} · Sisa Stok: ${obat.stok}", fontSize = 14.sp, color = TextSecondary)
                    Spacer(modifier = Modifier.height(16.dp))

                    OutlinedButton(
                        onClick = { cameraLauncher.launch(photoUri) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(if (capturedImageUri == null) "Ambil Foto Bukti Minum Obat" else "Foto Bukti Diambil ✓")
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    PrimaryCapsuleButton(
                        text = "Sudah Diminum",
                        onClick = {
                            val updatedObat = obat.copy(stok = if (obat.stok > 0) obat.stok - 1 else 0)
                            val log = LogKonsumsiEntity(
                                id = "log_" + UUID.randomUUID().toString().take(6),
                                obatId = obat.id,
                                pasienId = obat.pasienId,
                                waktuTerjadwal = System.currentTimeMillis(),
                                waktuAktual = System.currentTimeMillis(),
                                status = "DIMINUM",
                                fotoBuktiUri = capturedImageUri?.toString()
                            )
                            onKonfirmasi(log, updatedObat)
                            onBack()
                        }
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    OutlinedButton(
                        onClick = {
                            val log = LogKonsumsiEntity(
                                id = "log_" + UUID.randomUUID().toString().take(6),
                                obatId = obat.id,
                                pasienId = obat.pasienId,
                                waktuTerjadwal = System.currentTimeMillis(),
                                waktuAktual = System.currentTimeMillis(),
                                status = "TERLEWAT",
                                fotoBuktiUri = null
                            )
                            onKonfirmasi(log, obat)
                            onBack()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Tandai Terlewat", color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}
