package com.medremind.app.ui.pasien

import android.Manifest
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.provider.Settings
import androidx.activity.compose.BackHandler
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

// Folder harus "images/" agar cocok dengan res/xml/file_paths.xml.
// Memakai filesDir (bukan cacheDir) supaya foto bukti tidak dihapus otomatis oleh sistem.
private fun buatFileFoto(context: Context): File {
    val folder = File(context.filesDir, "images").apply { mkdirs() }
    return File(folder, "bukti_${System.currentTimeMillis()}.jpg")
}

private fun uriFoto(context: Context, path: String): Uri =
    FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", File(path))

/** Konfirmasi dosis dengan foto bukti dari kamera, termasuk permintaan izin kamera. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PasienKonfirmasiDosisKameraScreen(
    obatId: String,
    obatList: List<ObatEntity>,
    onKonfirmasi: (LogKonsumsiEntity, ObatEntity) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    val obat = obatList.find { it.id == obatId }

    // Disimpan dengan rememberSaveable karena activity bisa dibuat ulang selama kamera terbuka.
    var fotoPath by rememberSaveable { mutableStateOf<String?>(null) }
    var fotoSementaraPath by rememberSaveable { mutableStateOf<String?>(null) }
    var pesanError by rememberSaveable { mutableStateOf<String?>(null) }
    var izinDitolak by rememberSaveable { mutableStateOf(false) }
    var sudahDikirim by remember { mutableStateOf(false) }

    val kameraLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { berhasil ->
        val hasil = fotoSementaraPath
        fotoSementaraPath = null
        if (hasil != null) {
            if (berhasil && File(hasil).length() > 0) {
                fotoPath?.let { File(it).delete() }
                fotoPath = hasil
            } else {
                File(hasil).delete()
            }
        }
    }

    fun bukaKamera() {
        pesanError = null
        izinDitolak = false
        val file = buatFileFoto(context)
        fotoSementaraPath = file.absolutePath
        try {
            kameraLauncher.launch(uriFoto(context, file.absolutePath))
        } catch (e: ActivityNotFoundException) {
            fotoSementaraPath = null
            pesanError = "Aplikasi kamera tidak ditemukan di perangkat ini."
        }
    }

    val izinLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { diizinkan ->
        if (diizinkan) {
            bukaKamera()
        } else {
            izinDitolak = true
            pesanError = "Izin kamera diperlukan untuk mengambil foto bukti."
        }
    }

    fun ambilFoto() {
        val izin = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA)
        if (izin == PackageManager.PERMISSION_GRANTED) {
            bukaKamera()
        } else {
            izinLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    fun kembaliTanpaSimpan() {
        if (sudahDikirim) return
        sudahDikirim = true
        fotoPath?.let { File(it).delete() }
        onBack()
    }

    fun simpan(obatDipilih: ObatEntity, diminum: Boolean) {
        if (sudahDikirim) return // cegah log ganda saat tombol ditekan dua kali
        sudahDikirim = true
        val path = fotoPath
        if (!diminum && path != null) File(path).delete()
        val sekarang = System.currentTimeMillis()
        val log = LogKonsumsiEntity(
            id = "log_" + UUID.randomUUID().toString(),
            obatId = obatDipilih.id,
            pasienId = obatDipilih.pasienId,
            waktuTerjadwal = sekarang,
            waktuAktual = sekarang,
            status = if (diminum) "DIMINUM" else "TERLEWAT",
            fotoBuktiUri = if (diminum && path != null) uriFoto(context, path).toString() else null
        )
        val obatBaru = if (diminum) {
            obatDipilih.copy(stok = (obatDipilih.stok - 1).coerceAtLeast(0))
        } else {
            obatDipilih
        }
        onKonfirmasi(log, obatBaru)
        onBack()
    }

    BackHandler { kembaliTanpaSimpan() }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Konfirmasi Dosis Obat", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { kembaliTanpaSimpan() }) {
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
        if (obat == null) {
            Box(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentAlignment = Alignment.Center
            ) {
                Text("Memuat data obat...", color = TextSecondary)
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(24.dp)
        ) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CardSurface)
            ) {
                Column(modifier = Modifier.padding(24.dp)) {
                    Text(obat.namaObat, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = OnSurface)
                    Spacer(Modifier.height(4.dp))
                    Text("Dosis: ${obat.dosis} · Sisa Stok: ${obat.stok}", fontSize = 14.sp, color = TextSecondary)
                    Spacer(Modifier.height(16.dp))

                    fotoPath?.let { path ->
                        AsyncImage(
                            model = File(path),
                            contentDescription = "Foto bukti minum obat",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(220.dp)
                                .clip(RoundedCornerShape(12.dp))
                        )
                        Spacer(Modifier.height(12.dp))
                    }

                    OutlinedButton(
                        onClick = { ambilFoto() },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(if (fotoPath == null) "Ambil Foto Bukti Minum Obat" else "Ambil Ulang Foto")
                    }

                    pesanError?.let { pesan ->
                        Spacer(Modifier.height(8.dp))
                        Text(pesan, fontSize = 13.sp, color = MaterialTheme.colorScheme.error)
                        if (izinDitolak) {
                            // Setelah ditolak permanen, dialog izin tidak muncul lagi.
                            TextButton(onClick = {
                                context.startActivity(
                                    Intent(
                                        Settings.ACTION_APPLICATION_DETAILS_SETTINGS,
                                        Uri.fromParts("package", context.packageName, null)
                                    )
                                )
                            }) {
                                Text("Buka Pengaturan Izin")
                            }
                        }
                    }

                    Spacer(Modifier.height(24.dp))
                    PrimaryCapsuleButton(
                        text = "Sudah Diminum",
                        onClick = { simpan(obat, diminum = true) }
                    )
                    Spacer(Modifier.height(12.dp))
                    OutlinedButton(
                        onClick = { simpan(obat, diminum = false) },
                        modifier = Modifier.fillMaxWidth().height(48.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Tandai Terlewat", color = MaterialTheme.colorScheme.error)
                    }
                }
            }
        }
    }
}
