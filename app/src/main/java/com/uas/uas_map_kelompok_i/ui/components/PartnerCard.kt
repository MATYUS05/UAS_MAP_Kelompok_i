package com.uas.uas_map_kelompok_i.ui.components

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.google.firebase.auth.FirebaseAuth
import com.uas.uas_map_kelompok_i.model.PartnerPost
import com.uas.uas_map_kelompok_i.model.User
import com.uas.uas_map_kelompok_i.ui.theme.Black
import com.uas.uas_map_kelompok_i.ui.theme.BrightYellow
import com.uas.uas_map_kelompok_i.ui.theme.White
import com.uas.uas_map_kelompok_i.viewmodel.PartnerViewModel

@Composable
fun PartnerCard(
    post: PartnerPost,
    isOwnPost: Boolean,
    onJoinClick: () -> Unit,
    onRequestClick: () -> Unit,
    onCancelRequest: () -> Unit,
    onLeaveClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onEditClick: () -> Unit,
    viewModel: PartnerViewModel = viewModel()
) {
    val context = LocalContext.current
    val currentUserId = FirebaseAuth.getInstance().currentUser?.uid ?: ""
    val isParticipant = post.participants.contains(currentUserId)
    val hasRequested = post.requests.contains(currentUserId)
    val isOpen = post.autoJoin
    val isFull = post.participants.size >= post.maxParticipants
    val statusColor = if (isOpen) Color(0xFFE8F5E9) else Color(0xFFFFF3E0)
    val statusTextColor = if (isOpen) Color(0xFF2E7D32) else Color(0xFFE65100)
    val statusText = if (isOpen) "Open" else "Request"
    var showParticipantsDialog by remember { mutableStateOf(false) }

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        Column {
            Column(modifier = Modifier.padding(16.dp)) {

                Row(verticalAlignment = Alignment.Top) {
                    AsyncImage(
                        model = post.userPhotoUrl,
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Color.LightGray)
                    )

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = post.username,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )
                        Text(
                            text = post.sport,
                            color = Color(0xFFFF9800),
                            fontWeight = FontWeight.Medium,
                            fontSize = 14.sp
                        )
                    }

                    Surface(color = statusColor, shape = RoundedCornerShape(4.dp)) {
                        Text(
                            text = statusText,
                            color = statusTextColor,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                InfoRow(icon = Icons.Default.AccessTime, text = post.schedule)

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .padding(bottom = 4.dp)
                        .clickable {
                            if (post.latitude != 0.0) {
                                val uri = Uri.parse(
                                    "geo:${post.latitude},${post.longitude}?q=${
                                        Uri.encode(post.locationAddress)
                                    }"
                                )
                                val intent = Intent(Intent.ACTION_VIEW, uri).apply {
                                    setPackage("com.google.android.apps.maps")
                                }
                                try {
                                    context.startActivity(intent)
                                } catch (e: Exception) {
                                    context.startActivity(
                                        Intent(
                                            Intent.ACTION_VIEW,
                                            Uri.parse("http://googleusercontent.com/maps.google.com/maps?q=${post.latitude},${post.longitude}")
                                        )
                                    )
                                }
                            }
                        }
                ) {
                    Icon(
                        Icons.Default.LocationOn,
                        null,
                        tint = if (post.latitude != 0.0) Color.Red else Color.Gray,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = post.locationAddress.ifEmpty { "Lokasi tidak tersedia" },
                        fontSize = 12.sp,
                        color = if (post.latitude != 0.0) Color.Blue else Color.Gray,
                        maxLines = 1
                    )
                }

                InfoRow(
                    icon = Icons.Default.Group,
                    text = "${post.participants.size}/${post.maxParticipants} peserta",
                    textColor = if (isFull) Color.Red else Color.Gray
                )

                Spacer(modifier = Modifier.height(16.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (isOwnPost) {
                        Button(
                            onClick = { showParticipantsDialog = true },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Visibility, null)
                        }

                        Button(
                            onClick = onEditClick,
                            modifier = Modifier.weight(1f)
                        ) { Text("Edit") }

                        Button(
                            onClick = onDeleteClick,
                            modifier = Modifier.weight(1f)
                        ) { Text("Hapus", color = Color.Red) }
                    } else {
                        when {
                            isParticipant -> {
                                Button(onClick = onLeaveClick, modifier = Modifier.weight(1f)) {
                                    Text("Batal Join", color = Color.Red)
                                }
                            }
                            hasRequested -> {
                                Button(onClick = onCancelRequest, modifier = Modifier.weight(1f)) {
                                    Text("Batal Request", color = Color.Red)
                                }
                            }
                            isFull -> {
                                Button(onClick = {}, enabled = false, modifier = Modifier.weight(1f)) {
                                    Text("Kuota Penuh")
                                }
                            }
                            else -> {
                                val btnText = if (isOpen) "Join Sekarang" else "Request Join"
                                val btnAction = if (isOpen) onJoinClick else onRequestClick
                                Button(onClick = btnAction, modifier = Modifier.weight(1f)) {
                                    Text(btnText)
                                }
                            }
                        }
                    }
                }
            }

            if (isOwnPost && post.requests.isNotEmpty()) {
                HorizontalDivider()
                Column(
                    modifier = Modifier
                        .background(Color(0xFFFFF8E1))
                        .padding(16.dp)
                ) {
                    Text(
                        "Permintaan Masuk (${post.requests.size})",
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    post.requests.forEach { requesterId ->
                        RequesterRow(requesterId, post, viewModel)
                    }
                }
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(statusColor)
                    .padding(8.dp)
            ) {
                Text(
                    text = if (isOpen)
                        "✓ Join langsung tanpa approval"
                    else
                        "⏳ Perlu approval owner",
                    fontSize = 10.sp,
                    color = statusTextColor
                )
            }
        }
    }

    if (showParticipantsDialog) {
        ParticipantsListDialog(
            participantsIds = post.participants,
            viewModel = viewModel,
            onDismiss = { showParticipantsDialog = false }
        )
    }
}

@Composable
fun ParticipantsListDialog(
    participantsIds: List<String>,
    viewModel: PartnerViewModel,
    onDismiss: () -> Unit
) {
    var participantsList by remember { mutableStateOf<List<User>>(emptyList()) }

    LaunchedEffect(participantsIds) {
        viewModel.getParticipantsInfo(participantsIds) {
            participantsList = it
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Daftar Peserta (${participantsIds.size})") },
        text = {
            LazyColumn {
                items(participantsList) { user ->
                    Row(
                        modifier = Modifier.padding(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        AsyncImage(
                            model = user.photoUrl,
                            contentDescription = null,
                            modifier = Modifier
                                .size(40.dp)
                                .clip(CircleShape)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(user.username, fontWeight = FontWeight.Bold)
                            Text(user.bio, fontSize = 12.sp)
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Tutup") }
        }
    )
}

@Composable
fun RequesterRow(
    requesterId: String,
    post: PartnerPost,
    viewModel: PartnerViewModel
) {
    var requesterUser by remember { mutableStateOf<User?>(null) }

    LaunchedEffect(requesterId) {
        viewModel.getUserInfo(requesterId) {
            requesterUser = it
        }
    }

    requesterUser?.let { user ->
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = user.photoUrl,
                contentDescription = null,
                modifier = Modifier.size(32.dp).clip(CircleShape)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(user.username, modifier = Modifier.weight(1f))

            IconButton(onClick = { viewModel.approveRequest(post, requesterId) }) {
                Icon(Icons.Default.Check, null, tint = Color.Green)
            }
            IconButton(onClick = { viewModel.rejectRequest(post.id, requesterId) }) {
                Icon(Icons.Default.Close, null, tint = Color.Red)
            }
        }
    }
}

@Composable
fun InfoRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String,
    textColor: Color = Color.Gray
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier.padding(bottom = 4.dp)
    ) {
        Icon(icon, null, tint = textColor, modifier = Modifier.size(14.dp))
        Spacer(modifier = Modifier.width(6.dp))
        Text(text, fontSize = 12.sp, color = textColor)
    }
}
