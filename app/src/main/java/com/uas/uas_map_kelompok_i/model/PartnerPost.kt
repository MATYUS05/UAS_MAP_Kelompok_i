package com.uas.uas_map_kelompok_i.model

data class PartnerPost(
    val id: String = "",
    val userId: String = "",
    val username: String = "",
    val userPhotoUrl: String = "",
    val sport: String = "",
    val schedule: String = "",
    val locationAddress: String = "",
    val latitude: Double = 0.0,
    val longitude: Double = 0.0,
    val participants: List<String> = emptyList(),
    val requests: List<String> = emptyList(),
    val rejectedUsers: List<String> = emptyList(),
    val maxParticipants: Int = 0,
    val autoJoin: Boolean = true,
    val status: String = "Open",
    val note: String = "",
    val timestamp: Long = System.currentTimeMillis()
)