package com.medremind.app.ui.pasien

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.medremind.app.data.local.entity.ObatEntity
import com.medremind.app.ui.components.StatusBadge
import com.medremind.app.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PasienActionPlanScreen(
    pasienId: String,
    obatList: List<ObatEntity>,
    onBack: () -> Unit,
    onNavigateKonfirmasiDosis: (String) -> Unit
) {
    val patientObat = obatList.filter { it.pasienId == pasienId }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Action Plan & Jadwal Harian", fontWeight = FontWeight.Bold) },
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
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            item {
                Text(
                    text = "Jadwal Konsumsi Hari Ini",
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color = OnSurface
                )
            }

            items(patientObat) { obat ->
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
                            Text(text = obat.namaObat, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                            StatusBadge(status = "Akan Datang")
                        }
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(text = "Jam: ${obat.jamMinum}", fontSize = 14.sp, color = Primary, fontWeight = FontWeight.SemiBold)
                        Text(text = "Dosis: ${obat.dosis} (${obat.aturanKhusus})", fontSize = 14.sp, color = TextSecondary)
                        Spacer(modifier = Modifier.height(8.dp))
                        TextButton(onClick = { onNavigateKonfirmasiDosis(obat.id) }) {
                            Text("Konfirmasi Dosis Sekarang →", color = Primary)
                        }
                    }
                }
            }
        }
    }
}
