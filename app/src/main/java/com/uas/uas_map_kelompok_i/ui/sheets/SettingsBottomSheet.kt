package com.uas.uas_map_kelompok_i.ui.sheets

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowForwardIos
import androidx.compose.material.icons.filled.DarkMode
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.uas.uas_map_kelompok_i.ui.theme.BrightYellow
import com.uas.uas_map_kelompok_i.viewmodel.AuthViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsBottomSheet(
    viewModel: AuthViewModel,
    onDismiss: () -> Unit,
    onLogout: () -> Unit
) {
    val context = LocalContext.current
    val isDark by viewModel.isDarkMode.collectAsState()
    var showDeleteDialog by remember { mutableStateOf(false) }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Hapus Akun?") },
            text = { Text("Tindakan ini permanen. Semua data postingan dan profilmu akan hilang.") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.deleteAccount(
                            onSuccess = {
                                showDeleteDialog = false
                                onDismiss()
                                onLogout()
                                Toast.makeText(context, "Akun berhasil dihapus", Toast.LENGTH_SHORT).show()
                            },
                            onError = { msg ->
                                showDeleteDialog = false
                                Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
                            }
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                ) { Text("Hapus Permanen", color = Color.White) }
            },
            dismissButton = { TextButton(onClick = { showDeleteDialog = false }) { Text("Batal") } }
        )
    }

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(modifier = Modifier.fillMaxWidth().padding(24.dp)) {

            Text("Pengaturan", fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(24.dp))

            SettingsItem(Icons.Default.Lock, "Ganti Password") {
                val email = viewModel.currentUserData.value?.email ?: ""
                if (email.isNotEmpty()) {
                    viewModel.resetPassword(email)
                    Toast.makeText(context, "Link ganti password dikirim ke email!", Toast.LENGTH_LONG).show()
                }
            }
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            SettingsItem(Icons.Default.Language, "Bahasa", "Indonesia") {
                Toast.makeText(context, "Hanya tersedia Bahasa Indonesia", Toast.LENGTH_SHORT).show()
            }
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { viewModel.toggleDarkMode(!isDark) }
                    .padding(vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Default.DarkMode, contentDescription = null, tint = Color.Gray)
                    Spacer(modifier = Modifier.width(16.dp))
                    Text("Mode Gelap", fontSize = 16.sp)
                }
                Switch(
                    checked = isDark,
                    onCheckedChange = { viewModel.toggleDarkMode(it) },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = BrightYellow,
                        checkedTrackColor = Color.Black
                    )
                )
            }
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            SettingsItem(Icons.Default.Delete, "Hapus Akun", color = Color.Red) {
                showDeleteDialog = true
            }

            Spacer(modifier = Modifier.height(48.dp))
        }
    }
}

@Composable
fun SettingsItem(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    color: Color = Color.Unspecified,
    onClick: () -> Unit
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {

        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = if (color == Color.Unspecified) Color.Gray else color)
            Spacer(modifier = Modifier.width(16.dp))

            Column {
                Text(title, fontSize = 16.sp, color = if (color == Color.Unspecified) Color.Unspecified else color)

                if (subtitle != null) Text(subtitle, fontSize = 12.sp, color = Color.Gray)
            }
        }

        if (subtitle == null && color != Color.Red) {
            Icon(
                Icons.Default.ArrowForwardIos,
                contentDescription = null,
                modifier = Modifier.size(16.dp),
                tint = Color.LightGray
            )
        }
    }
}
