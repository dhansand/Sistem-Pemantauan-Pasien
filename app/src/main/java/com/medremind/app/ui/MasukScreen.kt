package com.medremind.app.ui

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.medremind.app.R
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
    var emailOrNik by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var namaLengkap by remember { mutableStateOf("") }
    var nikPasien by remember { mutableStateOf("") }

    // Dokter specific fields
    var nomorStr by remember { mutableStateOf("") }
    var jenisDokter by remember { mutableStateOf("Spesialis") } // "Spesialis" or "Dokter Umum"
    var asalFaskes by remember { mutableStateOf("") }

    // Password visibility states
    var passwordVisible by remember { mutableStateOf(false) }
    var confirmPasswordVisible by remember { mutableStateOf(false) }

    var errorMessage by remember { mutableStateOf<String?>(null) }
    val defaultPasienId = pasienList.firstOrNull()?.id ?: "p1"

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
                            // Register Pasien: Nama Lengkap, NIK, Email, Kata Sandi, Konfirmasi Kata Sandi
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
                            // Login Pasien: Email, Kata Sandi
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
                        }
                    } else {
                        // Dokter role
                        if (isRegisterMode) {
                            // Register Dokter: Nama lengkap (sesuai STR), Nomor STR, jenis dokter (Spesialis / Dokter Umum buttons), asal faskes, kata sandi, konfirmasi kata sandi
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

                            // Jenis Dokter buttons (Spesialis / Dokter Umum)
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
                            // Login Dokter: Nomor STR, Kata Sandi
                            OutlinedTextField(
                                value = nomorStr,
                                onValueChange = { nomorStr = it },
                                label = { Text("Nomor STR") },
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
                            if (selectedRole == "dokter") {
                                if (isRegisterMode) {
                                    if (namaLengkap.isBlank() || nomorStr.isBlank() || asalFaskes.isBlank() || password.isBlank()) {
                                        errorMessage = "Semua field wajib diisi!"
                                    } else if (password != confirmPassword) {
                                        errorMessage = "Kata sandi dan konfirmasi kata sandi tidak sama!"
                                    } else {
                                        errorMessage = null
                                        onLoginDokter(namaLengkap)
                                    }
                                } else {
                                    if (nomorStr.isBlank() || password.isBlank()) {
                                        errorMessage = "Nomor STR dan Kata Sandi wajib diisi!"
                                    } else {
                                        errorMessage = null
                                        onLoginDokter("Dr. dr. H. Hendra Sp.PD")
                                    }
                                }
                            } else {
                                // Pasien
                                if (isRegisterMode) {
                                    if (namaLengkap.isBlank() || nikPasien.isBlank() || emailOrNik.isBlank() || password.isBlank()) {
                                        errorMessage = "Semua field wajib diisi!"
                                    } else if (password != confirmPassword) {
                                        errorMessage = "Kata sandi dan konfirmasi kata sandi tidak sama!"
                                    } else {
                                        errorMessage = null
                                        onLoginPasien(defaultPasienId)
                                    }
                                } else {
                                    if (emailOrNik.isBlank() || password.isBlank()) {
                                        errorMessage = "Email dan Kata Sandi wajib diisi!"
                                    } else {
                                        errorMessage = null
                                        onLoginPasien(defaultPasienId)
                                    }
                                }
                            }
                        }
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Google Sign-In Button
                    OutlinedButton(
                        onClick = {
                            if (selectedRole == "dokter") {
                                onLoginDokter("Dr. dr. H. Hendra Sp.PD (Google)")
                            } else {
                                onLoginPasien(defaultPasienId)
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.ic_google),
                                contentDescription = "Google Logo",
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text("Masuk dengan Google", fontWeight = FontWeight.Medium, fontSize = 14.sp, color = OnSurface)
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
                        OutlinedButton(
                            onClick = { onLoginDokter("Dr. dr. H. Hendra Sp.PD") },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Demo Dokter", fontSize = 12.sp, color = Primary)
                        }
                        OutlinedButton(
                            onClick = { onLoginPasien(defaultPasienId) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Text("Demo Pasien", fontSize = 12.sp, color = Primary)
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}
