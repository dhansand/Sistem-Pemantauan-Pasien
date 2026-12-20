package com.medremind.app.ui.dokter

import android.content.Intent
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
import com.medremind.app.ui.components.PrimaryCapsuleButton
import com.medremind.app.ui.theme.*


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DokterKirimPengingatScreen(
    pasienId: String,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var pesan by remember { mutableStateOf("Halo, mohon ingat untuk rutin minum obat sesuai jadwal hari ini ya. Jaga kesehatan!") }
    var jenisPengingat by remember { mutableStateOf("Minum Obat") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Kirim Pengingat Dokter", fontWeight = FontWeight.Bold) },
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
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Pilih Jenis Pengingat",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = OnSurface
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Minum Obat", "Jadwal Kontrol", "Pesan Umum").forEach { jenis ->
                    FilterChip(
                        selected = jenisPengingat == jenis,
                        onClick = { jenisPengingat = jenis },
                        label = { Text(jenis) }
                    )
                }
            }

            OutlinedTextField(
                value = pesan,
                onValueChange = { pesan = it },
                label = { Text("Isi Pesan / Instruksi") },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp),
                shape = RoundedCornerShape(12.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            PrimaryCapsuleButton(
                text = "Kirim Notifikasi & Bagikan via WhatsApp/Intent",
                onClick = {
                    val intent = Intent(Intent.ACTION_SEND).apply {
                        type = "text/plain"
                        putExtra(Intent.EXTRA_TEXT, "[MedRemind - Pesan Dokter]\n$pesan")
                    }
                    val chooser = Intent.createChooser(intent, "Bagikan Pengingat")
                    context.startActivity(chooser)
                    onBack()
                }
            )
        }
    }
}

