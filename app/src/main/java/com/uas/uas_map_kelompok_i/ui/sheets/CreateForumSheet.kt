package com.uas.uas_map_kelompok_i.ui.sheets

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.uas.uas_map_kelompok_i.ui.theme.Black
import com.uas.uas_map_kelompok_i.ui.theme.BrightYellow
import com.uas.uas_map_kelompok_i.viewmodel.ForumViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateForumSheet(
    initialContent: String = "",
    viewModel: ForumViewModel,
    onDismiss: () -> Unit,
    onPost: (String) -> Unit
) {
    var content by remember { mutableStateOf(initialContent) }
    val isValidating by viewModel.isValidating.collectAsState()
    val isToxic by viewModel.isToxicDetected.collectAsState()
    val errorMsg by viewModel.errorMessage.collectAsState()

    DisposableEffect(Unit) {
        viewModel.resetValidationState()
        onDispose { viewModel.resetValidationState() }
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        dragHandle = null
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
                .imePadding()
                .padding(bottom = 16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (initialContent.isNotEmpty()) "Edit Postingan" else "Buat Postingan",
                    fontWeight = FontWeight.Bold, fontSize = 18.sp
                )
                IconButton(onClick = onDismiss) { Icon(Icons.Default.Close, "Tutup") }
            }

            if (isToxic) {
                Card(
                    colors = CardDefaults.cardColors(containerColor = Color(0xFFFDE8E8)),
                    shape = RoundedCornerShape(8.dp),
                    modifier = Modifier.fillMaxWidth().border(1.dp, Color(0xFFF98080), RoundedCornerShape(8.dp))
                ) {
                    Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Close, null, tint = Color(0xFFC81E1E))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Postingan mengandung kata negatif!", color = Color(0xFFC81E1E), fontWeight = FontWeight.Bold, fontSize = 13.sp)
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
            }

            if (errorMsg != null) {
                Text(text = errorMsg!!, color = Color.Red, fontSize = 12.sp, modifier = Modifier.padding(bottom = 8.dp))
            }

            OutlinedTextField(
                value = content,
                onValueChange = {
                    content = it
                },
                placeholder = { Text("Apa yang sedang kamu pikirkan?", color = Color.Gray) },
                modifier = Modifier.fillMaxWidth().height(150.dp),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = if (isToxic) Color.Red else BrightYellow,
                    unfocusedBorderColor = if (isToxic) Color.Red else Color.LightGray,
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFEBF5FF)),
                shape = RoundedCornerShape(8.dp),
                modifier = Modifier.fillMaxWidth().border(1.dp, Color(0xFFA4CAFE), RoundedCornerShape(8.dp))
            ) {
                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.Top) {
                    Icon(Icons.Default.Lightbulb, null, tint = Color(0xFFFFC107), modifier = Modifier.size(20.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Gunakan kata-kata positif untuk menjaga lingkungan yang suportif.", fontSize = 12.sp, color = Color(0xFF1E429F), lineHeight = 16.sp)
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Row(modifier = Modifier.fillMaxWidth()) {
                OutlinedButton(
                    onClick = onDismiss,
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = Black)
                ) { Text("Batal") }

                Spacer(modifier = Modifier.width(16.dp))

                Button(
                    onClick = { if (content.isNotEmpty()) onPost(content) },
                    enabled = content.isNotEmpty() && !isValidating,
                    modifier = Modifier.weight(1f).height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = BrightYellow)
                ) {
                    if (isValidating) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Black, strokeWidth = 2.dp)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Mengecek...", color = Black)
                    } else {
                        Icon(Icons.Default.Send, null, tint = Black, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(if (initialContent.isNotEmpty()) "Simpan" else "Posting", color = Black, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}