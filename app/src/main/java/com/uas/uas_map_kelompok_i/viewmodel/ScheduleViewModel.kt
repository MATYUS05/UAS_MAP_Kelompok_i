package com.uas.uas_map_kelompok_i.viewmodel

import androidx.lifecycle.ViewModel
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.uas.uas_map_kelompok_i.model.Schedule
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class ScheduleViewModel : ViewModel() {
    private val firestore = FirebaseFirestore.getInstance()
    private val auth = FirebaseAuth.getInstance()

    private val _schedules = MutableStateFlow<List<Schedule>>(emptyList())
    val schedules = _schedules.asStateFlow()

    init {
        fetchSchedules()
    }

    private fun fetchSchedules() {
        val uid = auth.currentUser?.uid ?: return
        firestore.collection("schedules")
            .whereEqualTo("userId", uid)
            .addSnapshotListener { snapshot, _ ->
                if (snapshot != null) {
                    val list = snapshot.documents.mapNotNull { doc ->
                        doc.toObject(Schedule::class.java)?.copy(id = doc.id)
                    }
                    _schedules.value = list.sortedBy { it.time }
                }
            }
    }

    fun updateSchedule(id: String, activityName: String, day: String, time: String) {
        val updates = mapOf(
            "activityName" to activityName,
            "day" to day,
            "time" to time
        )
        firestore.collection("schedules").document(id).update(updates)
    }

    fun addSchedule(activityName: String, day: String, time: String) {
        val uid = auth.currentUser?.uid ?: return
        val newSchedule = Schedule(
            userId = uid,
            activityName = activityName,
            day = day,
            time = time,
            isCompleted = false,
            status = "Pribadi"
        )
        firestore.collection("schedules").add(newSchedule)
    }

    fun toggleStatus(schedule: Schedule) {
        firestore.collection("schedules").document(schedule.id)
            .update("isCompleted", !schedule.isCompleted)
    }

    fun deleteSchedule(scheduleId: String) {
        firestore.collection("schedules").document(scheduleId).delete()
    }

    fun isScheduleToday(scheduleDayString: String): Boolean {
        val todayName = getTodayDayName()
        if (scheduleDayString.equals(todayName, ignoreCase = true)) return true
        val normalizedDay = getNormalizedDayName(scheduleDayString)
        return normalizedDay.equals(todayName, ignoreCase = true)
    }

    fun getTodayDayName(): String {
        val calendar = Calendar.getInstance()
        return getDayNameFromCalendar(calendar)
    }

    fun getNormalizedDayName(dateString: String): String {
        val days = listOf("Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu", "Minggu")
        if (days.any { it.equals(dateString, ignoreCase = true) }) {
            return dateString
        }

        return try {
            val datePart = dateString.split(",")[0].trim()
            val sdf = SimpleDateFormat("d MMM yyyy", Locale("id", "ID"))
            val date = sdf.parse(datePart)

            if (date != null) {
                val calendar = Calendar.getInstance()
                calendar.time = date
                getDayNameFromCalendar(calendar)
            } else {
                ""
            }
        } catch (e: Exception) {
            ""
        }
    }

    private fun getDayNameFromCalendar(calendar: Calendar): String {
        return when (calendar.get(Calendar.DAY_OF_WEEK)) {
            Calendar.MONDAY -> "Senin"
            Calendar.TUESDAY -> "Selasa"
            Calendar.WEDNESDAY -> "Rabu"
            Calendar.THURSDAY -> "Kamis"
            Calendar.FRIDAY -> "Jumat"
            Calendar.SATURDAY -> "Sabtu"
            Calendar.SUNDAY -> "Minggu"
            else -> ""
        }
    }
}
