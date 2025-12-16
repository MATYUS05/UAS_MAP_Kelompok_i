package com.uas.uas_map_kelompok_i.ui.screens

import android.widget.Toast
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.google.firebase.auth.FirebaseAuth
import com.uas.uas_map_kelompok_i.model.ForumPost
import com.uas.uas_map_kelompok_i.ui.components.ForumItemCard
import com.uas.uas_map_kelompok_i.ui.sheets.CommentSheet
import com.uas.uas_map_kelompok_i.ui.sheets.CreateForumSheet
import com.uas.uas_map_kelompok_i.ui.theme.Black
import com.uas.uas_map_kelompok_i.ui.theme.BrightYellow
import com.uas.uas_map_kelompok_i.viewmodel.ForumViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ForumScreen(viewModel: ForumViewModel = viewModel()) {
    val posts by viewModel.posts.collectAsState()
    val currentUserId = FirebaseAuth.getInstance().currentUser?.uid ?: ""
    val context = LocalContext.current
    val validationMessage by viewModel.validationState.collectAsState(initial = null)

    LaunchedEffect(validationMessage) {
        validationMessage?.let { msg ->
            Toast.makeText(context, msg, Toast.LENGTH_LONG).show()
        }
    }

    var showCreateSheet by remember { mutableStateOf(false) }
    var showEditSheet by remember { mutableStateOf(false) }
    var postToEdit by remember { mutableStateOf<ForumPost?>(null) }
    var showCommentSheet by remember { mutableStateOf(false) }
    var selectedPostIdForComment by remember { mutableStateOf("") }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            Column {
                TopAppBar(
                    title = {
                        Text(
                            text = "Forum Fitmate",
                            fontWeight = FontWeight.Bold,
                            fontSize = 22.sp
                        )
                    },
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = MaterialTheme.colorScheme.background
                    )
                )
                Divider(
                    color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f)
                )
            }
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = { showCreateSheet = true },
                containerColor = BrightYellow,
                contentColor = Black,
                shape = MaterialTheme.shapes.medium
            ) {
                Icon(Icons.Default.Edit, contentDescription = "Buat Post")
            }
        }

    ) { innerPadding ->
        if (posts.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding),
                contentAlignment = Alignment.Center
            ) {
                Text("Belum ada diskusi", color = Color.Gray)
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                items(posts) { post ->
                    ForumItemCard(
                        post = post,
                        isLiked = post.likes.contains(currentUserId),
                        isOwnPost = post.userId == currentUserId,
                        timeAgo = viewModel.getRelativeTime(post.timestamp),
                        onLikeClick = { viewModel.toggleLike(post) },
                        onDeleteClick = { viewModel.deletePost(post.id) },
                        onEditClick = {
                            postToEdit = post
                            showEditSheet = true
                        },
                        onCommentClick = {
                            selectedPostIdForComment = post.id
                            showCommentSheet = true
                        }
                    )
                }
                item {
                    Spacer(modifier = Modifier.height(80.dp))
                }
            }
        }
    }

    if (showCreateSheet) {
        CreateForumSheet(
            initialContent = "",
            viewModel = viewModel,
            onDismiss = { showCreateSheet = false },
            onPost = { content ->
                viewModel.createPost(content) {
                    showCreateSheet = false
                }
            }
        )
    }

    if (showEditSheet && postToEdit != null) {
        CreateForumSheet(
            initialContent = postToEdit!!.content,
            viewModel = viewModel,
            onDismiss = { showEditSheet = false },
            onPost = { newContent ->
                viewModel.updatePost(postToEdit!!.id, newContent) {
                    showEditSheet = false
                }
            }
        )
    }

    if (showCommentSheet && selectedPostIdForComment.isNotEmpty()) {
        CommentSheet(
            postId = selectedPostIdForComment,
            viewModel = viewModel,
            onDismiss = { showCommentSheet = false }
        )
    }
}
