package com.uas.uas_map_kelompok_i.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.firebase.auth.FirebaseAuth
import com.uas.uas_map_kelompok_i.R
import com.uas.uas_map_kelompok_i.model.PartnerPost
import com.uas.uas_map_kelompok_i.ui.components.PartnerCard
import com.uas.uas_map_kelompok_i.ui.sheets.CreatePartnerSheet
import com.uas.uas_map_kelompok_i.ui.sheets.EditPartnerSheet // Import Edit Sheet
import com.uas.uas_map_kelompok_i.ui.theme.Black
import com.uas.uas_map_kelompok_i.ui.theme.BrightYellow
import com.uas.uas_map_kelompok_i.ui.theme.White
import com.uas.uas_map_kelompok_i.viewmodel.PartnerViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PartnerScreen(viewModel: PartnerViewModel = viewModel()) {
    val posts by viewModel.partners.collectAsState()
    val currentUserId = FirebaseAuth.getInstance().currentUser?.uid ?: ""
    var showCreateSheet by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedTab by remember { mutableStateOf(0) }
    var showRequestDialog by remember { mutableStateOf(false) }
    var showLeaveDialog by remember { mutableStateOf(false) }
    var selectedPostForAction by remember { mutableStateOf<PartnerPost?>(null) }
    var showEditSheet by remember { mutableStateOf(false) }
    var selectedPostToEdit by remember { mutableStateOf<PartnerPost?>(null) }

    val filteredPosts = posts.filter {
        it.sport.contains(searchQuery, ignoreCase = true) || it.username.contains(searchQuery, ignoreCase = true)
    }

    val incomingRequestsPosts = posts.filter { it.userId == currentUserId && it.requests.isNotEmpty() }
    if (showRequestDialog && selectedPostForAction != null) {
        AlertDialog(
            onDismissRequest = { showRequestDialog = false },
            title = { Text("Request Join?") },
            text = { Text("Apakah Anda yakin ingin mengirim permintaan bergabung untuk olahraga ini?") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.requestJoin(selectedPostForAction!!)
                        showRequestDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = BrightYellow)
                ) {
                    Text("Ya, Request", color = Black)
                }
            },
            dismissButton = { TextButton(onClick = { showRequestDialog = false }) { Text("Batal", color = Black) } },
            containerColor = White
        )
    }

    if (showLeaveDialog && selectedPostForAction != null) {
        AlertDialog(
            onDismissRequest = { showLeaveDialog = false },
            title = { Text("Batal Bergabung?") },
            text = { Text("Jika Anda keluar, jadwal ini juga akan dihapus dari kalender Anda.") },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.leavePartner(selectedPostForAction!!)
                        showLeaveDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                ) { Text("Ya, Keluar", color = White) }
            },
            dismissButton = { TextButton(onClick = { showLeaveDialog = false }) { Text("Batal", color = Black) } },
            containerColor = White
        )
    }

    if (showEditSheet && selectedPostToEdit != null) {
        EditPartnerSheet(
            post = selectedPostToEdit!!,
            onDismiss = { showEditSheet = false },
            onSave = { updatedPost ->
                viewModel.updatePartner(updatedPost)
                showEditSheet = false
            }
        )
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier.padding(innerPadding).padding(horizontal = 16.dp)
        ) {
            item {
                Spacer(modifier = Modifier.height(16.dp))
                Text("Partner Olahraga", fontWeight = FontWeight.Bold, fontSize = 24.sp)

                Row(modifier = Modifier.padding(vertical = 16.dp)) {
                    TabButton("Jelajah", selectedTab == 0) { selectedTab = 0 }
                    Spacer(modifier = Modifier.width(16.dp))
                    TabButton("Permintaan Masuk", selectedTab == 1) { selectedTab = 1 }
                }
            }

            if (selectedTab == 0) {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF9C4)),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth().height(120.dp)
                    ) {
                        Box(modifier = Modifier.fillMaxSize()) {
                            Image(
                                painter = painterResource(id = R.drawable.fitmate_splash_screen),
                                contentDescription = null, contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize().alpha(0.2f)
                            )
                            Row(
                                modifier = Modifier.fillMaxSize().padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Cari Partner Olahraga", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                    Text("Temukan teman baru atau buat ajakan!", fontSize = 12.sp, color = Color.Gray)
                                }
                                SmallFloatingActionButton(
                                    onClick = { showCreateSheet = true },
                                    containerColor = BrightYellow, contentColor = Black
                                ) { Icon(Icons.Default.Add, contentDescription = "Add") }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                }

                item {
                    OutlinedTextField(
                        value = searchQuery, onValueChange = { searchQuery = it },
                        placeholder = { Text("Cari nama partner...") },
                        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                        modifier = Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.surface, RoundedCornerShape(8.dp)),
                        colors = OutlinedTextFieldDefaults.colors(
                            unfocusedBorderColor = Color.LightGray,
                            focusedBorderColor = BrightYellow,
                            focusedTextColor = MaterialTheme.colorScheme.onSurface,
                            unfocusedTextColor = MaterialTheme.colorScheme.onSurface
                        ),
                        shape = RoundedCornerShape(8.dp)
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                }

                items(filteredPosts) { post ->
                    PartnerCard(
                        post = post,
                        isOwnPost = post.userId == currentUserId,
                        onJoinClick = { viewModel.joinPartner(post) },
                        onRequestClick = {
                            selectedPostForAction = post
                            showRequestDialog = true
                        },
                        onCancelRequest = { viewModel.cancelRequest(post) },
                        onLeaveClick = {
                            selectedPostForAction = post
                            showLeaveDialog = true
                        },
                        onDeleteClick = { viewModel.deletePartner(post.id) },
                        onEditClick = {
                            selectedPostToEdit = post
                            showEditSheet = true
                        }
                    )
                }
            } else {
                if (incomingRequestsPosts.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier.fillMaxWidth().height(300.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Tidak ada permintaan masuk.", color = Color.Gray)
                        }
                    }
                } else {
                    items(incomingRequestsPosts) { post ->
                        PartnerCard(
                            post = post,
                            isOwnPost = true,
                            onJoinClick = {}, onRequestClick = {}, onCancelRequest = {}, onLeaveClick = {},
                            onDeleteClick = { viewModel.deletePartner(post.id) },
                            onEditClick = {
                                selectedPostToEdit = post
                                showEditSheet = true
                            },
                            viewModel = viewModel
                        )
                    }
                }
            }

            item { Spacer(modifier = Modifier.height(80.dp)) }
        }
    }

    if (showCreateSheet) {
        CreatePartnerSheet(
            onDismiss = { showCreateSheet = false },
            onSave = { sport, schedule, address, lat, lng, max, autoJoin ->
                viewModel.createPartnerPost(sport, schedule, address, lat, lng, max, autoJoin)
                showCreateSheet = false
            }
        )
    }
}

@Composable
fun TabButton(text: String, isSelected: Boolean, onClick: () -> Unit) {
    val backgroundColor = if (isSelected) BrightYellow else Color.White
    val contentColor = if (isSelected) Black else Color.Gray
    val borderColor = if (isSelected) BrightYellow else Color.LightGray

    Surface(
        modifier = Modifier.clickable { onClick() },
        shape = RoundedCornerShape(50),
        color = backgroundColor,
        border = androidx.compose.foundation.BorderStroke(1.dp, borderColor),
        shadowElevation = if (isSelected) 4.dp else 0.dp
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 20.dp, vertical = 10.dp),
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            color = contentColor,
            fontSize = 14.sp
        )
    }
}