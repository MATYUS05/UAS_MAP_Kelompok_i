package com.uas.uas_map_kelompok_i.model

data class Comment(
    val id: String = "",
    val userId: String = "",
    val username: String = "",
    val userPhotoUrl: String = "",
    val content: String = "",
    val timestamp: Long = 0
)