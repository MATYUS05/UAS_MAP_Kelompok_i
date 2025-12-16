package com.uas.uas_map_kelompok_i.ui.screens

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.uas.uas_map_kelompok_i.ui.theme.Black
import com.uas.uas_map_kelompok_i.ui.theme.BrightYellow
import com.uas.uas_map_kelompok_i.ui.theme.DarkText
import com.uas.uas_map_kelompok_i.viewmodel.AuthState
import com.uas.uas_map_kelompok_i.viewmodel.AuthViewModel

@Composable
fun RegisterScreen(navController: NavController, viewModel: AuthViewModel) {
    var username by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    val context = LocalContext.current
    val authState by viewModel.authState.collectAsState()

    LaunchedEffect(authState) {
        when (authState) {
            is AuthState.Success -> {
                Toast.makeText(context, "Registrasi Berhasil! Silakan Login.", Toast.LENGTH_SHORT).show()
                navController.popBackStack() // Kembali ke Login
                viewModel.resetState()
            }
            is AuthState.Error -> {
                Toast.makeText(context, (authState as AuthState.Error).message, Toast.LENGTH_SHORT).show()
                viewModel.resetState()
            }
            else -> {}
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.White)
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(text = "Buat Akun Baru", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Black)
        Spacer(modifier = Modifier.height(32.dp))

        OutlinedTextField(
            value = username,
            onValueChange = { username = it },
            label = { Text("Username") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = email,
            onValueChange = { email = it },
            label = { Text("Email") },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Password") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = confirmPassword,
            onValueChange = { confirmPassword = it },
            label = { Text("Konfirmasi Password") },
            visualTransformation = PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(12.dp)
        )

        Spacer(modifier = Modifier.height(32.dp))

        // Tombol Daftar
        Button(
            onClick = {
                // Logika Validasi Input
                if (username.isNotEmpty() && email.isNotEmpty() && password.isNotEmpty()) {
                    if (password == confirmPassword) {
                        viewModel.register(email, password, username)
                    } else {
                        Toast.makeText(context, "Password tidak sama!", Toast.LENGTH_SHORT).show()
                    }
                } else {
                    Toast.makeText(context, "Semua kolom harus diisi!", Toast.LENGTH_SHORT).show()
                }
            },
            modifier = Modifier.fillMaxWidth().height(55.dp),
            colors = ButtonDefaults.buttonColors(containerColor = BrightYellow),
            shape = RoundedCornerShape(12.dp),
            enabled = authState !is AuthState.Loading // Disable saat loading
        ) {
            // Tampilkan Loading Indicator atau Teks
            if (authState is AuthState.Loading) {
                CircularProgressIndicator(color = Black, modifier = Modifier.size(24.dp))
            } else {
                Text(text = "Daftar", color = Black, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
        }

        // Link navigasi ke halaman Login
        Row(modifier = Modifier.padding(top = 16.dp)) {
            Text(text = "Sudah punya akun? ", color = DarkText)
            Text(
                text = "Masuk",
                color = BrightYellow,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.clickable { navController.popBackStack() } // Kembali ke halaman sebelumnya (Login)
            )
        }
    }
}