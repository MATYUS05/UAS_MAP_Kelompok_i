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
import androidx.compose.ui.window.Dialog
import androidx.navigation.NavController
import com.uas.uas_map_kelompok_i.ui.theme.Black
import com.uas.uas_map_kelompok_i.ui.theme.BrightYellow
import com.uas.uas_map_kelompok_i.ui.theme.DarkText
import com.uas.uas_map_kelompok_i.viewmodel.AuthState
import com.uas.uas_map_kelompok_i.viewmodel.AuthViewModel

@Composable
fun LoginScreen(navController: NavController, viewModel: AuthViewModel) {
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showForgotPasswordDialog by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val authState by viewModel.authState.collectAsState()

    LaunchedEffect(authState) {
        when (authState) {
            is AuthState.Success -> {
                Toast.makeText(context, "Login Berhasil!", Toast.LENGTH_SHORT).show()
                navController.navigate("home") {
                    popUpTo("login") { inclusive = true }
                }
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
        Text(text = "Selamat Datang Kembali!", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Black)
        Text(text = "Masuk untuk melanjutkan", fontSize = 16.sp, color = DarkText, modifier = Modifier.padding(top = 8.dp, bottom = 48.dp))

        OutlinedTextField(
            value = username,
            onValueChange = { username = it },
            label = { Text("Username") },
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

        Row(modifier = Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.End) {
            Text(text = "Lupa Password?", color = BrightYellow, fontWeight = FontWeight.Bold, fontSize = 14.sp, modifier = Modifier.clickable { showForgotPasswordDialog = true })
        }

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = { viewModel.login(username, password) },
            modifier = Modifier.fillMaxWidth().height(55.dp),
            colors = ButtonDefaults.buttonColors(containerColor = BrightYellow),
            shape = RoundedCornerShape(12.dp),
            enabled = authState !is AuthState.Loading
        ) {
            if (authState is AuthState.Loading) {
                CircularProgressIndicator(color = Black, modifier = Modifier.size(24.dp))
            } else {
                Text(text = "Login", color = Black, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            }
        }

        Row(modifier = Modifier.padding(top = 16.dp)) {
            Text(text = "Belum punya akun? ", color = DarkText)
            Text(text = "Daftar", color = BrightYellow, fontWeight = FontWeight.Bold, modifier = Modifier.clickable { navController.navigate("register") })
        }
    }

    if (showForgotPasswordDialog) {
        ForgotPasswordDialog(onDismiss = { showForgotPasswordDialog = false }, viewModel = viewModel)
    }
}

@Composable
fun ForgotPasswordDialog(onDismiss: () -> Unit, viewModel: AuthViewModel) {
    var emailReset by remember { mutableStateOf("") }
    val resetState by viewModel.resetPasswordState.collectAsState()
    val context = LocalContext.current

    LaunchedEffect(resetState) {
        when (resetState) {
            is AuthState.Success -> {
                Toast.makeText(context, "Link reset password dikirim ke email!", Toast.LENGTH_LONG).show()
                viewModel.resetPasswordStateToIdle()
                onDismiss()
            }
            is AuthState.Error -> {
                Toast.makeText(context, (resetState as AuthState.Error).message, Toast.LENGTH_SHORT).show()
                viewModel.resetPasswordStateToIdle()
            }
            else -> {}
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(text = "Reset Password", fontWeight = FontWeight.Bold) },
        text = {
            Column {
                Text("Masukkan email akunmu. Kami akan mengirimkan link untuk mereset password.")
                Spacer(modifier = Modifier.height(16.dp))
                // Input Email untuk Reset
                OutlinedTextField(
                    value = emailReset,
                    onValueChange = { emailReset = it },
                    label = { Text("Email") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                )
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (emailReset.isNotEmpty()) {
                        viewModel.resetPassword(emailReset)
                    } else {
                        Toast.makeText(context, "Email harus diisi", Toast.LENGTH_SHORT).show()
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = BrightYellow)
            ) {
                if (resetState is AuthState.Loading) {
                    CircularProgressIndicator(color = Black, modifier = Modifier.size(20.dp))
                } else {
                    Text("Kirim", color = Black, fontWeight = FontWeight.Bold)
                }
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal", color = DarkText)
            }
        },
        containerColor = Color.White
    )
}