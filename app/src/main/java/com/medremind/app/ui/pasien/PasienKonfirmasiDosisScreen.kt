package com.medremind.app.ui.pasien

import android.Manifest
import android.content.pm.PackageManager
import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import coil.compose.AsyncImage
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

    var capturedImageUriString by rememberSaveable { mutableStateOf<String?>(null) }
    val capturedImageUri = remember(capturedImageUriString) { capturedImageUriString?.let { Uri.parse(it) } }

    val photoFile = remember {
        val imagesDir = File(context.cacheDir, "images").apply { mkdirs() }
        File(imagesDir, "img_bukti_${obatId}.jpg")
    }
    val photoUri = remember {
        try {
            FileProvider.getUriForFile(
                context,
                "${context.packageName}.fileprovider",
                photoFile
            )
        } catch (_: Exception) {
            null
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success && photoUri != null) {
            capturedImageUriString = photoUri.toString()
        }
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted && photoUri != null) {
            try {
                cameraLauncher.launch(photoUri)
            } catch (_: Exception) {
                Toast.makeText(context, "Kamera tidak tersedia, silakan gunakan Galeri", Toast.LENGTH_SHORT).show()
            }
        } else {
            Toast.makeText(context, "Izin kamera ditolak", Toast.LENGTH_SHORT).show()
        }
    }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            capturedImageUriString = uri.toString()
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
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CardSurface)
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(text = obat.namaObat, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = OnSurface)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = "Dosis: ${obat.dosis} · Sisa Stok: ${obat.stok}", fontSize = 14.sp, color = TextSecondary)
                    Spacer(modifier = Modifier.height(16.dp))

                    // Image preview if captured/selected
                    if (capturedImageUri != null) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(180.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            AsyncImage(
                                model = capturedImageUri,
                                contentDescription = "Foto Bukti Minum Obat",
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(12.dp)),
                                contentScale = ContentScale.Crop
                            )
                        }
                        Spacer(modifier = Modifier.height(12.dp))
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                if (photoUri == null) {
                                    Toast.makeText(context, "Gagal menyiapkan file foto", Toast.LENGTH_SHORT).show()
                                    return@OutlinedButton
                                }
                                val permissionCheck = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA)
                                if (permissionCheck == PackageManager.PERMISSION_GRANTED) {
                                    try {
                                        cameraLauncher.launch(photoUri)
                                    } catch (_: Exception) {
                                        Toast.makeText(context, "Kamera tidak tersedia, silakan gunakan Galeri", Toast.LENGTH_SHORT).show()
                                    }
                                } else {
                                    cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(if (capturedImageUri == null) "Ambil Foto" else "Ulangi Foto", fontSize = 13.sp)
                        }

                        OutlinedButton(
                            onClick = { galleryLauncher.launch("image/*") },
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Pilih Galeri", fontSize = 13.sp)
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    PrimaryCapsuleButton(
                        text = "Sudah Diminum",
                        onClick = {
                            val targetObat = obatList.find { it.id == obatId } ?: obat
                            val updatedObat = targetObat.copy(stok = if (targetObat.stok > 0) targetObat.stok - 1 else 0)
                            val log = LogKonsumsiEntity(
                                id = "log_" + UUID.randomUUID().toString().take(6),
                                obatId = targetObat.id,
                                pasienId = targetObat.pasienId,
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
                            val targetObat = obatList.find { it.id == obatId } ?: obat
                            val log = LogKonsumsiEntity(
                                id = "log_" + UUID.randomUUID().toString().take(6),
                                obatId = targetObat.id,
                                pasienId = targetObat.pasienId,
                                waktuTerjadwal = System.currentTimeMillis(),
                                waktuAktual = System.currentTimeMillis(),
                                status = "TERLEWAT",
                                fotoBuktiUri = null
                            )
                            onKonfirmasi(log, targetObat)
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
