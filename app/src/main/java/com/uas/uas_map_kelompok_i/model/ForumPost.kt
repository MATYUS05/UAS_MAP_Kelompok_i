package com.uas.uas_map_kelompok_i.model

data class ForumPost(
    val id: String = "",
    val userId: String = "",
    val username: String = "",
    val userPhotoUrl: String = "",
    val content: String = "",
    val timestamp: Long = 0,
    val likes: List<String> = emptyList(),
    val commentCount: Int = 0
)