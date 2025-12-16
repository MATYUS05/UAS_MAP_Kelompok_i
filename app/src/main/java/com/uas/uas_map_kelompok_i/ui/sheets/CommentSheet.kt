package com.uas.uas_map_kelompok_i.ui.sheets

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.google.firebase.auth.FirebaseAuth
import com.uas.uas_map_kelompok_i.model.Comment
import com.uas.uas_map_kelompok_i.ui.theme.Black
import com.uas.uas_map_kelompok_i.ui.theme.BrightYellow
import com.uas.uas_map_kelompok_i.ui.theme.Gray
import com.uas.uas_map_kelompok_i.viewmodel.ForumViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CommentSheet(
    postId: String,
    viewModel: ForumViewModel,
    onDismiss: () -> Unit
) {
    val comments by viewModel.comments.collectAsState()
    var commentText by remember { mutableStateOf("") }
    val currentUserId = FirebaseAuth.getInstance().currentUser?.uid ?: ""
    val isValidating by viewModel.isValidating.collectAsState()
    val isToxic by viewModel.isToxicDetected.collectAsState()
    val errorMsg by viewModel.errorMessage.collectAsState()
    var showEditDialog by remember { mutableStateOf(false) }
    var selectedCommentToEdit by remember { mutableStateOf<Comment?>(null) }
    var editCommentText by remember { mutableStateOf("") }

    LaunchedEffect(postId) { viewModel.fetchComments(postId) }

    DisposableEffect(Unit) {
        viewModel.resetValidationState()
        onDispose { viewModel.resetValidationState() }
    }

    if (showEditDialog && selectedCommentToEdit != null) {
        AlertDialog(
            onDismissRequest = { showEditDialog = false },
            title = { Text("Edit Komentar", fontWeight = FontWeight.Bold) },
            text = {
                OutlinedTextField(
                    value = editCommentText,
                    onValueChange = { editCommentText = it },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp)
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        if (editCommentText.isNotEmpty()) {
                            viewModel.updateComment(postId, selectedCommentToEdit!!.id, editCommentText)
                            showEditDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BrightYellow)
                ) { Text("Simpan", color = Black) }
            },
            dismissButton = {
                TextButton(onClick = { showEditDialog = false }) { Text("Batal", color = Gray) }
            },
            containerColor = MaterialTheme.colorScheme.surface
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        dragHandle = { BottomSheetDefaults.DragHandle() },
        shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxHeight(0.9f).imePadding()
        ) {
            Box(modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp), contentAlignment = Alignment.Center) {
                Text("Komentar (${comments.size})", fontSize = 16.sp, fontWeight = FontWeight.Bold)
            }
            Divider(color = Color.LightGray.copy(alpha = 0.2f))

            if (comments.isEmpty()) {
                Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.Center) {
                    Text("Belum ada komentar", color = Gray)
                }
            } else {
                LazyColumn(modifier = Modifier.weight(1f)) {
                    items(comments) { comment ->
                        CommentItem(
                            comment = comment,
                            isOwnComment = comment.userId == currentUserId,
                            timeAgo = viewModel.getRelativeTime(comment.timestamp),
                            onDelete = { viewModel.deleteComment(postId, comment.id) },
                            onEdit = {
                                selectedCommentToEdit = comment
                                editCommentText = comment.content
                                showEditDialog = true
                            }
                        )
                        Divider(color = Color.LightGray.copy(alpha = 0.1f), thickness = 0.5.dp)
                    }
                }
            }

            Surface(shadowElevation = 8.dp, color = MaterialTheme.colorScheme.surface) {
                Column(modifier = Modifier.padding(12.dp)) {
                    if (isToxic) {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = Color(0xFFFDE8E8)),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.fillMaxWidth().border(1.dp, Color(0xFFF98080), RoundedCornerShape(8.dp)).padding(bottom = 8.dp)
                        ) {
                            Row(modifier = Modifier.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Close, null, tint = Color(0xFFC81E1E), modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(8.dp))
                                Text("Komentar toxic ditolak!", color = Color(0xFFC81E1E), fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    if (errorMsg != null) {
                        Text(text = errorMsg!!, color = Color.Red, fontSize = 11.sp, modifier = Modifier.padding(bottom = 8.dp))
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        TextField(
                            value = commentText,
                            onValueChange = { commentText = it }, // Hapus reset agar pesan merah awet
                            placeholder = { Text("Tambahkan komentar...", fontSize = 14.sp, color = Gray) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(24.dp),
                            colors = TextFieldDefaults.colors(
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent,
                                disabledIndicatorColor = Color.Transparent,
                                focusedContainerColor = if (isToxic) Color(0xFFFDE8E8) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f),
                                unfocusedContainerColor = if (isToxic) Color(0xFFFDE8E8) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                            ),
                            maxLines = 4
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        IconButton(
                            onClick = {
                                if (commentText.isNotBlank()) {
                                    viewModel.sendComment(postId, commentText) {
                                        commentText = ""
                                    }
                                }
                            },
                            enabled = commentText.isNotBlank() && !isValidating
                        ) {
                            if (isValidating) {
                                CircularProgressIndicator(modifier = Modifier.size(20.dp), strokeWidth = 2.dp, color = BrightYellow)
                            } else {
                                Icon(Icons.Default.Send, "Kirim", tint = if (commentText.isNotBlank()) BrightYellow else Gray)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun CommentItem(comment: Comment, isOwnComment: Boolean, timeAgo: String, onDelete: () -> Unit, onEdit: () -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 12.dp),
        verticalAlignment = Alignment.Top
    ) {
        AsyncImage(
            model = comment.userPhotoUrl,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.size(32.dp).clip(CircleShape).background(Color.LightGray)
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(text = comment.username, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                Spacer(modifier = Modifier.width(6.dp))
                Text(text = timeAgo, fontSize = 11.sp, color = Gray)
            }
            Spacer(modifier = Modifier.height(2.dp))
            Text(text = comment.content, fontSize = 14.sp, lineHeight = 20.sp)

            if (isOwnComment) {
                Spacer(modifier = Modifier.height(4.dp))
                Row {
                    Text("Edit", fontSize = 11.sp, color = Gray, fontWeight = FontWeight.Bold, modifier = Modifier.clickable { onEdit() })
                    Spacer(modifier = Modifier.width(12.dp))
                    Text("Hapus", fontSize = 11.sp, color = Gray, fontWeight = FontWeight.Bold, modifier = Modifier.clickable { onDelete() })
                }
            }
        }
    }
}