package com.uas.uas_map_kelompok_i.ui.screens

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.ExitToApp
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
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
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.google.firebase.auth.FirebaseAuth
import com.uas.uas_map_kelompok_i.model.ForumPost
import com.uas.uas_map_kelompok_i.model.PartnerPost
import com.uas.uas_map_kelompok_i.ui.components.ForumItemCard // Import Komponen Forum
import com.uas.uas_map_kelompok_i.ui.components.PartnerCard
import com.uas.uas_map_kelompok_i.ui.sheets.CommentSheet // Import Sheet Komen
import com.uas.uas_map_kelompok_i.ui.sheets.CreateForumSheet // Import Sheet Edit Forum
import com.uas.uas_map_kelompok_i.ui.sheets.EditProfileBottomSheet
import com.uas.uas_map_kelompok_i.ui.sheets.SettingsBottomSheet
import com.uas.uas_map_kelompok_i.ui.theme.Black
import com.uas.uas_map_kelompok_i.ui.theme.BrightYellow
import com.uas.uas_map_kelompok_i.ui.theme.White
import com.uas.uas_map_kelompok_i.viewmodel.AuthViewModel
import com.uas.uas_map_kelompok_i.viewmodel.ForumViewModel // Import ViewModel
import com.uas.uas_map_kelompok_i.viewmodel.PartnerViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    navController: NavController,
    viewModel: AuthViewModel,
    partnerViewModel: PartnerViewModel,
    forumViewModel: ForumViewModel
) {
    var menuExpanded by remember { mutableStateOf(false) }
    var selectedTabIndex by remember { mutableStateOf(0) }
    var showEditSheet by remember { mutableStateOf(false) }
    var showSettingsSheet by remember { mutableStateOf(false) }
    val tabs = listOf("Partner", "Forum", "Riwayat")
    val userData by viewModel.currentUserData.collectAsState()
    val context = LocalContext.current
    val currentUserId = FirebaseAuth.getInstance().currentUser?.uid ?: ""
    val allPartners by partnerViewModel.partners.collectAsState()
    val myPartners = allPartners.filter { it.userId == currentUserId }

    val myHistoryPosts = allPartners.filter {
        it.participants.contains(currentUserId) ||
                it.rejectedUsers.contains(currentUserId) ||
                it.requests.contains(currentUserId)
    }

    val allForumPosts by forumViewModel.posts.collectAsState()
    val myForumPosts = allForumPosts.filter { it.userId == currentUserId }
    var showForumEditSheet by remember { mutableStateOf(false) }
    var forumPostToEdit by remember { mutableStateOf<ForumPost?>(null) }
    var showCommentSheet by remember { mutableStateOf(false) }
    var selectedForumPostId by remember { mutableStateOf("") }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
        onResult = { uri ->
            if (uri != null && userData != null) {
                Toast.makeText(context, "Mengupload gambar...", Toast.LENGTH_SHORT).show()
                viewModel.uploadProfilePicture(uri, userData!!.id)
            }
        }
    )

    if (showEditSheet && userData != null) {
        EditProfileBottomSheet(
            currentName = userData!!.username,
            currentBio = userData!!.bio,
            onDismiss = { showEditSheet = false },
            onSave = { newName, newBio ->
                if (newName.isNotEmpty()) {
                    viewModel.updateProfile(userData!!.id, newName, newBio)
                    showEditSheet = false
                } else Toast.makeText(context, "Nama tidak boleh kosong", Toast.LENGTH_SHORT).show()
            }
        )
    }

    if (showSettingsSheet) {
        SettingsBottomSheet(
            viewModel = viewModel,
            onDismiss = { showSettingsSheet = false },
            onLogout = {
                viewModel.logout()
                navController.navigate("login") { popUpTo(0) }
            }
        )
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Profil", fontWeight = FontWeight.Bold) },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
                actions = {
                    IconButton(onClick = { menuExpanded = true }) {
                        Icon(Icons.Default.MoreVert, contentDescription = "Menu")
                    }
                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = { menuExpanded = false },
                        modifier = Modifier.background(MaterialTheme.colorScheme.surface)
                    ) {
                        DropdownMenuItem(
                            text = { Text("Pengaturan Aplikasi") },
                            onClick = { menuExpanded = false; showSettingsSheet = true },
                            leadingIcon = { Icon(Icons.Default.Settings, contentDescription = null) }
                        )
                        Divider()
                        DropdownMenuItem(
                            text = { Text("Keluar (Logout)", color = Color.Red) },
                            onClick = { menuExpanded = false; viewModel.logout(); navController.navigate("login") { popUpTo(0) } },
                            leadingIcon = { Icon(Icons.Outlined.ExitToApp, contentDescription = null, tint = Color.Red) }
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            Box(
                contentAlignment = Alignment.BottomEnd,
                modifier = Modifier.size(120.dp).clickable {
                    photoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                }
            ) {
                if (userData?.photoUrl != null) {
                    AsyncImage(
                        model = userData!!.photoUrl, contentDescription = "Foto Profil",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize().clip(CircleShape).border(2.dp, BrightYellow, CircleShape)
                    )
                } else {
                    CircularProgressIndicator(color = BrightYellow, modifier = Modifier.align(Alignment.Center))
                }
                Icon(Icons.Default.Edit, contentDescription = "Ganti", tint = Black, modifier = Modifier.size(32.dp).clip(CircleShape).background(BrightYellow).padding(6.dp))
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text(text = userData?.username ?: "Memuat...", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onBackground)
            Text(text = userData?.bio ?: "-", style = MaterialTheme.typography.bodyMedium, color = Color.Gray, modifier = Modifier.padding(top = 4.dp))

            Spacer(modifier = Modifier.height(16.dp))
            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 24.dp)) {
                Icon(Icons.Outlined.Info, contentDescription = null, tint = Color.Gray, modifier = Modifier.size(16.dp))
                Spacer(modifier = Modifier.width(4.dp))
                val joinYear = if (userData != null) viewModel.getMemberSinceYear(userData!!.joinDate) else "..."
                Text("Member sejak $joinYear", style = MaterialTheme.typography.bodySmall, color = Color.Gray)
            }

            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp), horizontalArrangement = Arrangement.Center) {
                OutlinedButton(
                    onClick = { showEditSheet = true },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.onBackground)
                ) { Text("Edit Profil") }
            }

            Spacer(modifier = Modifier.height(24.dp))

            TabRow(
                selectedTabIndex = selectedTabIndex,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = MaterialTheme.colorScheme.onSurface,
                indicator = { tabPositions ->
                    TabRowDefaults.Indicator(modifier = Modifier.tabIndicatorOffset(tabPositions[selectedTabIndex]), color = BrightYellow, height = 3.dp)
                }
            ) {
                tabs.forEachIndexed { index, title ->
                    Tab(
                        selected = selectedTabIndex == index,
                        onClick = { selectedTabIndex = index },
                        text = { Text(title, fontWeight = if (selectedTabIndex == index) FontWeight.Bold else FontWeight.Normal, color = if (selectedTabIndex == index) MaterialTheme.colorScheme.onBackground else Color.Gray) }
                    )
                }
            }

            when (selectedTabIndex) {
                0 -> {
                    if (myPartners.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize().padding(top = 48.dp), contentAlignment = Alignment.TopCenter) {
                            Text("Belum ada ajakan partner.", color = Color.Gray)
                        }
                    } else {
                        LazyColumn(contentPadding = PaddingValues(bottom = 80.dp), modifier = Modifier.fillMaxSize()) {
                            items(myPartners) { partner ->
                                PartnerCard(
                                    post = partner, isOwnPost = true,
                                    onJoinClick = {}, onRequestClick = {}, onCancelRequest = {}, onLeaveClick = {},
                                    onDeleteClick = { partnerViewModel.deletePartner(partner.id) },
                                    onEditClick = { /* TODO */ }
                                )
                            }
                        }
                    }
                }
                1 -> {
                    if (myForumPosts.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize().padding(top=48.dp), contentAlignment = Alignment.TopCenter) {
                            Text("Belum ada postingan forum.", color = Color.Gray)
                        }
                    } else {
                        LazyColumn(contentPadding = PaddingValues(bottom = 80.dp), modifier = Modifier.fillMaxSize()) {
                            items(myForumPosts) { post ->
                                ForumItemCard(
                                    post = post,
                                    isLiked = post.likes.contains(currentUserId),
                                    isOwnPost = true, // Di profil pasti own post
                                    timeAgo = forumViewModel.getRelativeTime(post.timestamp),
                                    onLikeClick = { forumViewModel.toggleLike(post) },
                                    onDeleteClick = { forumViewModel.deletePost(post.id) },
                                    onEditClick = {
                                        forumPostToEdit = post
                                        showForumEditSheet = true
                                    },
                                    onCommentClick = {
                                        selectedForumPostId = post.id
                                        showCommentSheet = true
                                    }
                                )
                            }
                        }
                    }
                }
                2 -> {
                    if (myHistoryPosts.isEmpty()) {
                        Box(modifier = Modifier.fillMaxSize().padding(top = 48.dp), contentAlignment = Alignment.TopCenter) {
                            Text("Belum ada riwayat request.", color = Color.Gray)
                        }
                    } else {
                        LazyColumn(contentPadding = PaddingValues(bottom = 80.dp), modifier = Modifier.fillMaxSize()) {
                            items(myHistoryPosts) { post ->
                                HistoryItemCard(post = post, currentUserId = currentUserId)
                            }
                        }
                    }
                }
            }
        }
    }

    if (showForumEditSheet && forumPostToEdit != null) {
        CreateForumSheet(
            initialContent = forumPostToEdit!!.content,
            viewModel = forumViewModel,
            onDismiss = { showForumEditSheet = false },
            onPost = { newContent ->
                forumViewModel.updatePost(forumPostToEdit!!.id, newContent) {
                    showForumEditSheet = false
                }
            }
        )
    }

    if (showCommentSheet && selectedForumPostId.isNotEmpty()) {
        CommentSheet(
            postId = selectedForumPostId,
            viewModel = forumViewModel,
            onDismiss = { showCommentSheet = false }
        )
    }
}

@Composable
fun HistoryItemCard(post: PartnerPost, currentUserId: String) {
    val (statusText, statusColor, statusTextColor) = when {
        post.participants.contains(currentUserId) -> Triple("Bergabung", Color(0xFFE8F5E9), Color(0xFF2E7D32))
        post.rejectedUsers.contains(currentUserId) -> Triple("Ditolak", Color(0xFFFFEBEE), Color(0xFFC62828))
        post.requests.contains(currentUserId) -> Triple("Menunggu", Color(0xFFFFF3E0), Color(0xFFE65100))
        else -> Triple("-", Color.Gray, Color.White)
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        shape = RoundedCornerShape(12.dp),
        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp, horizontal = 16.dp)
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = post.sport, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = MaterialTheme.colorScheme.onSurface)
                Text(text = "Oleh: ${post.username}", fontSize = 12.sp, color = Color.Gray)
                Text(text = post.schedule, fontSize = 12.sp, color = Color.Gray)
            }
            Surface(color = statusColor, shape = RoundedCornerShape(16.dp)) {
                Text(text = statusText, color = statusTextColor, fontSize = 12.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp))
            }
        }
    }
}