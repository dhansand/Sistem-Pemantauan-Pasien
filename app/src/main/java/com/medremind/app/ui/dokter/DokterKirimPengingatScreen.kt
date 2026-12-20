package com.medremind.app.ui.dokter

import android.content.Intent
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
    var expanded by remember { mutableStateOf(false) }
    val opsiPengingat = listOf("Minum Obat", "Jadwal Kontrol", "Anjuran Diet", "Kontrol Tekanan Darah", "Pesan Umum")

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
                .verticalScroll(rememberScrollState())
                .padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "Pilih Jenis Pengingat",
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = OnSurface
            )

            ExposedDropdownMenuBox(
                expanded = expanded,
                onExpandedChange = { expanded = !expanded },
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = jenisPengingat,
                    onValueChange = {},
                    readOnly = true,
                    label = { Text("Jenis Pengingat") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .menuAnchor(),
                    shape = RoundedCornerShape(12.dp)
                )
                ExposedDropdownMenu(
                    expanded = expanded,
                    onDismissRequest = { expanded = false }
                ) {
                    opsiPengingat.forEach { item ->
                        DropdownMenuItem(
                            text = { Text(item) },
                            onClick = {
                                jenisPengingat = item
                                expanded = false
                                pesan = when (item) {
                                    "Minum Obat" -> "Halo, mohon ingat untuk rutin minum obat sesuai jadwal hari ini ya. Jaga kesehatan!"
                                    "Jadwal Kontrol" -> "Halo, jangan lupa jadwal kontrol kesehatan Anda terdekat. Harap hadir tepat waktu."
                                    "Anjuran Diet" -> "Halo, mohon jaga pola makan dan kurangi konsumsi garam/gula sesuai anjuran."
                                    "Kontrol Tekanan Darah" -> "Halo, harap lakukan pengecekan tekanan darah secara berkala dan catat hasilnya."
                                    else -> "Halo, pesan penting dari dokter penanggung jawab Anda."
                                }
                            }
                        )
                    }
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
                        putExtra(Intent.EXTRA_TEXT, "[MedRemind - Dokter: $jenisPengingat]\n$pesan")
                    }
                    val chooser = Intent.createChooser(intent, "Bagikan Pengingat")
                    context.startActivity(chooser)
                    onBack()
                }
            )
        }
    }
}
