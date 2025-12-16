package com.uas.uas_map_kelompok_i.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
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
import com.uas.uas_map_kelompok_i.model.ForumPost
import com.uas.uas_map_kelompok_i.ui.theme.Black
import com.uas.uas_map_kelompok_i.ui.theme.Gray

@Composable
fun ForumItemCard(
    post: ForumPost,
    isLiked: Boolean,
    isOwnPost: Boolean,
    timeAgo: String,
    onLikeClick: () -> Unit,
    onDeleteClick: () -> Unit,
    onEditClick: () -> Unit,
    onCommentClick: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }

    Surface(
        color = MaterialTheme.colorScheme.background,
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCommentClick() }
    ) {
        Column {
            Row(
                modifier = Modifier
                    .padding(horizontal = 16.dp, vertical = 12.dp)
                    .fillMaxWidth(),
                verticalAlignment = Alignment.Top
            ) {
                AsyncImage(
                    model = post.userPhotoUrl,
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(Color.LightGray)
                )
                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = post.username,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp,
                                color = MaterialTheme.colorScheme.onBackground
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "· $timeAgo",
                                fontSize = 13.sp,
                                color = Gray
                            )
                        }

                        if (isOwnPost) {
                            Box {
                                Icon(
                                    imageVector = Icons.Default.MoreVert,
                                    contentDescription = "More",
                                    tint = Gray,
                                    modifier = Modifier
                                        .size(20.dp)
                                        .clickable { menuExpanded = true }
                                )
                                DropdownMenu(
                                    expanded = menuExpanded,
                                    onDismissRequest = { menuExpanded = false },
                                    modifier = Modifier.background(MaterialTheme.colorScheme.surface)
                                ) {
                                    DropdownMenuItem(
                                        text = { Text("Edit Postingan") },
                                        onClick = { menuExpanded = false; onEditClick() },
                                        leadingIcon = {
                                            Icon(
                                                Icons.Default.Edit,
                                                null,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    )
                                    DropdownMenuItem(
                                        text = { Text("Hapus", color = Color.Red) },
                                        onClick = { menuExpanded = false; onDeleteClick() },
                                        leadingIcon = {
                                            Icon(
                                                Icons.Default.Delete,
                                                null,
                                                tint = Color.Red,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = post.content,
                        style = MaterialTheme.typography.bodyMedium,
                        lineHeight = 22.sp,
                        color = MaterialTheme.colorScheme.onBackground,
                        fontSize = 15.sp
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FeedActionButton(
                            icon = if (isLiked)
                                Icons.Default.Favorite
                            else
                                Icons.Outlined.FavoriteBorder,
                            count = post.likes.size,
                            activeColor = Color.Red,
                            isActive = isLiked,
                            onClick = onLikeClick
                        )

                        Spacer(modifier = Modifier.width(32.dp))

                        FeedActionButton(
                            icon = Icons.Outlined.ChatBubbleOutline,
                            count = post.commentCount,
                            activeColor = Black,
                            isActive = false,
                            onClick = onCommentClick
                        )
                    }
                }
            }

            Divider(
                color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.2f),
                thickness = 1.dp
            )
        }
    }
}

@Composable
fun FeedActionButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    count: Int,
    activeColor: Color,
    isActive: Boolean,
    onClick: () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .clip(MaterialTheme.shapes.small)
            .clickable(onClick = onClick)
            .padding(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = if (isActive) activeColor else Gray,
            modifier = Modifier.size(18.dp)
        )

        if (count > 0 || isActive) {
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = count.toString(),
                fontSize = 13.sp,
                color = if (isActive) activeColor else Gray,
                fontWeight = if (isActive)
                    FontWeight.SemiBold
                else
                    FontWeight.Normal
            )
        }
    }
}
