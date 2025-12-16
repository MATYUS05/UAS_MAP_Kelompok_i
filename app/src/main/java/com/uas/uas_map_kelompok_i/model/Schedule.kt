package com.uas.uas_map_kelompok_i.model

data class Schedule(
    val id: String = "",
    val userId: String = "",
    val activityName: String = "",
    val day: String = "",
    val time: String = "",
    val isCompleted: Boolean = false,
    val partnerPostId: String = "",
    val status: String = "Pribadi",
    val timestamp: Long = System.currentTimeMillis()
)