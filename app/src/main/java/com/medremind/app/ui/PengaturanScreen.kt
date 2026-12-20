package com.medremind.app.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.medremind.app.ui.components.PrimaryCapsuleButton
import com.medremind.app.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PengaturanScreen(
    roleTitle: String,
    initialName: String,
    initialIdOrEmail: String,
    onLogout: () -> Unit,
    onBack: () -> Unit
) {
    var nama by remember { mutableStateOf(initialName) }
    var idOrEmail by remember { mutableStateOf(initialIdOrEmail) }
    var notifObatEnabled by remember { mutableStateOf(true) }
    var notifKontrolEnabled by remember { mutableStateOf(true) }
    var savedMessage by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Pengaturan $roleTitle", fontWeight = FontWeight.Bold) },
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
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CardSurface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(text = "Edit Profil Akun", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = OnSurface)

                    OutlinedTextField(
                        value = nama,
                        onValueChange = { nama = it },
                        label = { Text("Nama Lengkap") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )

                    OutlinedTextField(
                        value = idOrEmail,
                        onValueChange = { idOrEmail = it },
                        label = { Text("Email / Identitas STR") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        singleLine = true
                    )

                    PrimaryCapsuleButton(
                        text = "Simpan Perubahan Profil",
                        onClick = { savedMessage = true }
                    )

                    if (savedMessage) {
                        Text(text = "Profil berhasil diperbarui!", color = Success, fontSize = 12.sp)
                    }
                }
            }

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CardSurface)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Text(text = "Pengaturan Notifikasi & Pengingat", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = OnSurface)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "Pengingat Jadwal Minum Obat", fontSize = 14.sp)
                        Switch(
                            checked = notifObatEnabled,
                            onCheckedChange = { notifObatEnabled = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color(0xFF6B7280),
                                checkedTrackColor = Color(0xFFE5E7EB)
                            )
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = "Pengingat Jadwal Kontrol (H-3 & H-1)", fontSize = 14.sp)
                        Switch(
                            checked = notifKontrolEnabled,
                            onCheckedChange = { notifKontrolEnabled = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color(0xFF6B7280),
                                checkedTrackColor = Color(0xFFE5E7EB)
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick = onLogout,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(48.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
            ) {
                Text(text = "Keluar Akun (Logout)", fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onError)
            }
        }
    }
}
