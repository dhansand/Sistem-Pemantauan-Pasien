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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.medremind.app.data.local.entity.ObatEntity
import com.medremind.app.data.local.entity.ResepEntity
import com.medremind.app.ui.components.InfoCalloutBox
import com.medremind.app.ui.components.PrimaryCapsuleButton
import com.medremind.app.ui.theme.*
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PasienDetailObatScreen(
    obatId: String,
    obatList: List<ObatEntity>,
    resepList: List<ResepEntity>,
    onNavigateKonfirmasiDosis: (String) -> Unit,
    onBack: () -> Unit
) {
    val obat = obatList.find { it.id == obatId }
    val resep = obat?.let { o -> resepList.find { it.id == o.resepId } }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Detail Obat", fontWeight = FontWeight.Bold) },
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
        if (obat == null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .padding(16.dp)
            ) {
                InfoCalloutBox(text = "Data obat tidak ditemukan.")
            }
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(padding)
                    .verticalScroll(rememberScrollState())
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    colors = CardDefaults.cardColors(containerColor = CardSurface)
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = obat.namaObat,
                            fontSize = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color = OnSurface
                        )
                        HorizontalDivider(color = Primary.copy(alpha = 0.2f))

                        DetailRow(label = "Dosis", value = obat.dosis)
                        DetailRow(label = "Frekuensi", value = obat.frekuensi)

                        Column {
                            Text(
                                text = "Jam Minum",
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Medium,
                                color = TextSecondary
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            val jamChips = obat.jamMinum.split(",").map { it.trim() }.filter { it.isNotEmpty() }
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                jamChips.forEach { jam ->
                                    AssistChip(
                                        onClick = { },
                                        label = { Text(jam, fontWeight = FontWeight.Bold) },
                                        colors = AssistChipDefaults.assistChipColors(
                                            containerColor = LavenderContainer,
                                            labelColor = OnLavenderContainer
                                        )
                                    )
                                }
                            }
                        }

                        DetailRow(label = "Aturan Khusus / Tata Cara", value = obat.aturanKhusus)
                        DetailRow(label = "Sisa Stok", value = "${obat.stok} unit")

                        HorizontalDivider(color = Primary.copy(alpha = 0.2f))

                        DetailRow(
                            label = "Dokter Resep",
                            value = resep?.namaDokter ?: "Dr. dr. H. Hendra Sp.PD"
                        )
                        DetailRow(
                            label = "Tanggal Resep",
                            value = resep?.tanggalResep?.let {
                                SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(Date(it))
                            } ?: "-"
                        )
                    }
                }

                Spacer(modifier = Modifier.weight(1f, fill = false))

                PrimaryCapsuleButton(
                    text = "Konfirmasi Minum & Ambil Foto Bukti",
                    onClick = { onNavigateKonfirmasiDosis(obat.id) }
                )
            }
        }
    }
}

@Composable
private fun DetailRow(label: String, value: String) {
    Column {
        Text(
            text = label,
            fontSize = 13.sp,
            fontWeight = FontWeight.Medium,
            color = TextSecondary
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            fontSize = 15.sp,
            fontWeight = FontWeight.SemiBold,
            color = OnSurface
        )
    }
}
