package com.medremind.app.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.medremind.app.data.local.entity.PasienEntity
import com.medremind.app.ui.components.PrimaryCapsuleButton
import com.medremind.app.ui.theme.*

@Composable
fun MasukScreen(
    pasienList: List<PasienEntity>,
    onLoginDokter: (String) -> Unit,
    onLoginPasien: (String) -> Unit
) {
    var selectedRole by remember { mutableStateOf("pasien") } // "pasien" or "dokter"
    var isRegisterMode by remember { mutableStateOf(false) }

    // Common / Pasien fields
    var emailOrNik by remember { mutableStateOf("budi.santoso@medremind.com") }
    var password by remember { mutableStateOf("123456") }
    var confirmPassword by remember { mutableStateOf("123456") }
    var namaLengkap by remember { mutableStateOf("Budi Santoso") }
    var nikPasien by remember { mutableStateOf("3271012345670001") }

    // Dokter specific fields
    var nomorStr by remember { mutableStateOf("STR-12345678") }
    var jenisDokter by remember { mutableStateOf("Spesialis") } // "Spesialis" or "Dokter Umum"
    var asalFaskes by remember { mutableStateOf("RSUD Dr. Soetomo") }

    // Password visibility states
    var passwordVisible by remember { mutableStateOf(false) }
    var confirmPasswordVisible by remember { mutableStateOf(false) }

    var errorMessage by remember { mutableStateOf<String?>(null) }
    var showGoogleLoginDialog by remember { mutableStateOf(false) }

    val targetPasienId = pasienList.firstOrNull()?.id ?: "p1"
    val scrollState = rememberScrollState()

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = Surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = "MedRemind",
                fontSize = 32.sp,
                fontWeight = FontWeight.Bold,
                color = Primary
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = if (isRegisterMode) {
                    if (selectedRole == "dokter") "Pendaftaran Akun Dokter (STR)" else "Pendaftaran Akun Pasien"
                } else {
                    if (selectedRole == "dokter") "Masuk Portal Dokter (STR)" else "Masuk Akun Pasien"
                },
                fontSize = 14.sp,
                color = TextSecondary,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(20.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = CardSurface),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Role Selector Tabs
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = {
                                selectedRole = "pasien"
                                errorMessage = null
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (selectedRole == "pasien") Primary else LavenderContainer,
                                contentColor = if (selectedRole == "pasien") OnPrimary else OnLavenderContainer
                            ),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Pasien", fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = {
                                selectedRole = "dokter"
                                errorMessage = null
                            },
                            modifier = Modifier.weight(1f),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (selectedRole == "dokter") Primary else LavenderContainer,
                                contentColor = if (selectedRole == "dokter") OnPrimary else OnLavenderContainer
                            ),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Dokter", fontWeight = FontWeight.Bold)
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    if (selectedRole == "pasien") {
                        if (isRegisterMode) {
                            // Register Pasien
                            OutlinedTextField(
                                value = namaLengkap,
                                onValueChange = { namaLengkap = it },
                                label = { Text("Nama Lengkap") },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                singleLine = true
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            OutlinedTextField(
                                value = nikPasien,
                                onValueChange = { nikPasien = it },
                                label = { Text("NIK (Nomor Induk Kependudukan)") },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                singleLine = true
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            OutlinedTextField(
                                value = emailOrNik,
                                onValueChange = { emailOrNik = it },
                                label = { Text("Email") },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                singleLine = true
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            OutlinedTextField(
                                value = password,
                                onValueChange = { password = it },
                                label = { Text("Kata Sandi") },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                trailingIcon = {
                                    TextButton(onClick = { passwordVisible = !passwordVisible }) {
                                        Text(if (passwordVisible) "Sembunyikan" else "Lihat", fontSize = 12.sp, color = Primary)
                                    }
                                },
                                singleLine = true
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            OutlinedTextField(
                                value = confirmPassword,
                                onValueChange = { confirmPassword = it },
                                label = { Text("Konfirmasi Kata Sandi") },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                visualTransformation = if (confirmPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                trailingIcon = {
                                    TextButton(onClick = { confirmPasswordVisible = !confirmPasswordVisible }) {
                                        Text(if (confirmPasswordVisible) "Sembunyikan" else "Lihat", fontSize = 12.sp, color = Primary)
                                    }
                                },
                                singleLine = true
                            )
                        } else {
                            // Login Pasien
                            OutlinedTextField(
                                value = emailOrNik,
                                onValueChange = { emailOrNik = it },
                                label = { Text("Email / NIK") },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                singleLine = true
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            OutlinedTextField(
                                value = password,
                                onValueChange = { password = it },
                                label = { Text("Kata Sandi") },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                trailingIcon = {
                                    TextButton(onClick = { passwordVisible = !passwordVisible }) {
                                        Text(if (passwordVisible) "Sembunyikan" else "Lihat", fontSize = 12.sp, color = Primary)
                                    }
                                },
                                singleLine = true
                            )
                        }
                    } else {
                        // Dokter role
                        if (isRegisterMode) {
                            OutlinedTextField(
                                value = namaLengkap,
                                onValueChange = { namaLengkap = it },
                                label = { Text("Nama Lengkap (Sesuai STR)") },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                singleLine = true
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            OutlinedTextField(
                                value = nomorStr,
                                onValueChange = { nomorStr = it },
                                label = { Text("Nomor STR") },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                singleLine = true
                            )
                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = "Jenis Dokter:",
                                fontSize = 12.sp,
                                color = TextSecondary,
                                modifier = Modifier.align(Alignment.Start)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Button(
                                    onClick = { jenisDokter = "Spesialis" },
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (jenisDokter == "Spesialis") Primary else LavenderContainer,
                                        contentColor = if (jenisDokter == "Spesialis") OnPrimary else OnLavenderContainer
                                    ),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text("Spesialis")
                                }
                                Button(
                                    onClick = { jenisDokter = "Dokter Umum" },
                                    modifier = Modifier.weight(1f),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (jenisDokter == "Dokter Umum") Primary else LavenderContainer,
                                        contentColor = if (jenisDokter == "Dokter Umum") OnPrimary else OnLavenderContainer
                                    ),
                                    shape = RoundedCornerShape(8.dp)
                                ) {
                                    Text("Dokter Umum")
                                }
                            }

                            Spacer(modifier = Modifier.height(12.dp))
                            OutlinedTextField(
                                value = asalFaskes,
                                onValueChange = { asalFaskes = it },
                                label = { Text("Asal Fasilitas Kesehatan") },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                singleLine = true
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            OutlinedTextField(
                                value = password,
                                onValueChange = { password = it },
                                label = { Text("Kata Sandi") },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                trailingIcon = {
                                    TextButton(onClick = { passwordVisible = !passwordVisible }) {
                                        Text(if (passwordVisible) "Sembunyikan" else "Lihat", fontSize = 12.sp, color = Primary)
                                    }
                                },
                                singleLine = true
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            OutlinedTextField(
                                value = confirmPassword,
                                onValueChange = { confirmPassword = it },
                                label = { Text("Konfirmasi Kata Sandi") },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                visualTransformation = if (confirmPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                trailingIcon = {
                                    TextButton(onClick = { confirmPasswordVisible = !confirmPasswordVisible }) {
                                        Text(if (confirmPasswordVisible) "Sembunyikan" else "Lihat", fontSize = 12.sp, color = Primary)
                                    }
                                },
                                singleLine = true
                            )
                        } else {
                            // Login Dokter
                            OutlinedTextField(
                                value = nomorStr,
                                onValueChange = { nomorStr = it },
                                label = { Text("Nomor STR / Email") },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                singleLine = true
                            )
                            Spacer(modifier = Modifier.height(12.dp))
                            OutlinedTextField(
                                value = password,
                                onValueChange = { password = it },
                                label = { Text("Kata Sandi") },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                                trailingIcon = {
                                    TextButton(onClick = { passwordVisible = !passwordVisible }) {
                                        Text(if (passwordVisible) "Sembunyikan" else "Lihat", fontSize = 12.sp, color = Primary)
                                    }
                                },
                                singleLine = true
                            )
                        }
                    }

                    if (errorMessage != null) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = errorMessage!!,
                            color = MaterialTheme.colorScheme.error,
                            fontSize = 12.sp,
                            textAlign = TextAlign.Center
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    PrimaryCapsuleButton(
                        text = if (isRegisterMode) "Daftar Akun" else "Masuk",
                        onClick = {
                            errorMessage = null
                            if (selectedRole == "dokter") {
                                onLoginDokter(if (namaLengkap.isNotBlank()) namaLengkap else "Dr. dr. H. Hendra Sp.PD")
                            } else {
                                onLoginPasien(targetPasienId)
                            }
                        }
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Authentic Google Sign-In Button with Official Google "G" Logo
                    OutlinedButton(
                        onClick = { showGoogleLoginDialog = true },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.outlinedButtonColors(containerColor = Color.White)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            AsyncImage(
                                model = "https://developers.google.com/identity/images/g-logo.png",
                                contentDescription = "Google Logo",
                                modifier = Modifier.size(22.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "Masuk dengan Google",
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp,
                                color = OnSurface
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    TextButton(
                        onClick = {
                            isRegisterMode = !isRegisterMode
                            errorMessage = null
                        }
                    ) {
                        Text(
                            text = if (isRegisterMode) "Sudah punya akun? Masuk" else "Belum punya akun? Daftar",
                            color = Primary,
                            fontSize = 13.sp
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    HorizontalDivider(color = TextSecondary.copy(alpha = 0.2f))
                    Spacer(modifier = Modifier.height(12.dp))

                    // Demo 1-Click Buttons
                    Text(
                        text = "Demo Cepat (Satu Klik):",
                        fontSize = 12.sp,
                        color = TextSecondary,
                        fontWeight = FontWeight.Medium
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
                            onClick = { onLoginDokter("Dr. dr. H. Hendra Sp.PD") },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = Primary)
                        ) {
                            Text("Demo Dokter", fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        Button(
                            onClick = { onLoginPasien(targetPasienId) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp),
                            colors = ButtonDefaults.buttonColors(containerColor = SecondaryHeroText)
                        ) {
                            Text("Demo Pasien", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Surface)
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    // Google Sign-In Interactive Modal Page Dialog (matching user's uploaded image flow)
    if (showGoogleLoginDialog) {
        var googleEmailInput by remember { mutableStateOf("") }
        var isGoogleEmailSubmitted by remember { mutableStateOf(false) }

        AlertDialog(
            onDismissRequest = { showGoogleLoginDialog = false },
            confirmButton = {},
            title = null,
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Official Google Logo
                    AsyncImage(
                        model = "https://developers.google.com/identity/images/g-logo.png",
                        contentDescription = "Google Logo",
                        modifier = Modifier.size(36.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Google",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = OnSurface
                    )
                    Text(
                        text = "Login · Lanjutkan ke MedRemind",
                        fontSize = 13.sp,
                        color = TextSecondary,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(20.dp))

                    if (!isGoogleEmailSubmitted) {
                        OutlinedTextField(
                            value = googleEmailInput,
                            onValueChange = { googleEmailInput = it },
                            label = { Text("Email atau ponsel akun Google") },
                            placeholder = { Text("contoh: harunsyah@gmail.com") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp),
                            singleLine = true
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text = "Lupa email?",
                            color = Primary,
                            fontSize = 12.sp,
                            modifier = Modifier.align(Alignment.Start)
                        )
                        Spacer(modifier = Modifier.height(20.dp))

                        // Quick Account Pickers
                        Text(
                            text = "Atau pilih akun Google di perangkat ini:",
                            fontSize = 12.sp,
                            color = TextSecondary,
                            modifier = Modifier.align(Alignment.Start)
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    showGoogleLoginDialog = false
                                    if (selectedRole == "dokter") onLoginDokter("Dr. Hendra (Google)") else onLoginPasien(targetPasienId)
                                },
                            shape = RoundedCornerShape(8.dp),
                            colors = CardDefaults.cardColors(containerColor = LavenderContainer)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(CircleShape)
                                        .background(Primary),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("G", color = Color.White, fontWeight = FontWeight.Bold)
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text = if (selectedRole == "dokter") "Dr. Hendra Sp.PD" else "Budi Santoso",
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp
                                    )
                                    Text(
                                        text = if (selectedRole == "dokter") "dr.hendra.sp@gmail.com" else "budi.santoso@gmail.com",
                                        fontSize = 11.sp,
                                        color = TextSecondary
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TextButton(onClick = { showGoogleLoginDialog = false }) {
                                Text("Batal", color = TextSecondary)
                            }
                            Button(
                                onClick = {
                                    if (googleEmailInput.isNotBlank()) {
                                        isGoogleEmailSubmitted = true
                                    } else {
                                        showGoogleLoginDialog = false
                                        if (selectedRole == "dokter") onLoginDokter("Dr. Hendra (Google)") else onLoginPasien(targetPasienId)
                                    }
                                },
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Primary)
                            ) {
                                Text("Berikutnya", fontWeight = FontWeight.Bold)
                            }
                        }
                    } else {
                        // Password step for typed Google account
                        Text(
                            text = "Selamat datang",
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = googleEmailInput.ifBlank { "harunsyah@gmail.com" },
                            fontSize = 13.sp,
                            color = TextSecondary
                        )
                        Spacer(modifier = Modifier.height(16.dp))

                        var googlePassword by remember { mutableStateOf("") }
                        OutlinedTextField(
                            value = googlePassword,
                            onValueChange = { googlePassword = it },
                            label = { Text("Masukkan kata sandi Google") },
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(8.dp),
                            visualTransformation = PasswordVisualTransformation(),
                            singleLine = true
                        )
                        Spacer(modifier = Modifier.height(24.dp))

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TextButton(onClick = { isGoogleEmailSubmitted = false }) {
                                Text("Kembali", color = TextSecondary)
                            }
                            Button(
                                onClick = {
                                    showGoogleLoginDialog = false
                                    val userName = googleEmailInput.substringBefore("@").replace(".", " ").replaceFirstChar { it.uppercase() }
                                    if (selectedRole == "dokter") {
                                        onLoginDokter("Dr. $userName (Google)")
                                    } else {
                                        onLoginPasien(targetPasienId)
                                    }
                                },
                                shape = RoundedCornerShape(8.dp),
                                colors = ButtonDefaults.buttonColors(containerColor = Primary)
                            ) {
                                Text("Berikutnya", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            },
            containerColor = Surface,
            shape = RoundedCornerShape(16.dp)
        )
    }
}
