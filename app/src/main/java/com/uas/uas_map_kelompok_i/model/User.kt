package com.uas.uas_map_kelompok_i.model

data class User(
    val id: String = "",
    val username: String = "",
    val email: String = "",
    val photoUrl: String = "",
    val bio: String = "Penggemar olahraga",
    val joinDate: Long = System.currentTimeMillis()
)