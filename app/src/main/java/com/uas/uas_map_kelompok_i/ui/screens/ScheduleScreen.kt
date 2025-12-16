package com.uas.uas_map_kelompok_i.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.uas.uas_map_kelompok_i.model.Schedule
import com.uas.uas_map_kelompok_i.ui.components.ScheduleItemCard
import com.uas.uas_map_kelompok_i.ui.sheets.AddScheduleBottomSheet
import com.uas.uas_map_kelompok_i.ui.sheets.AllSchedulesBottomSheet // Import Sheet Baru
import com.uas.uas_map_kelompok_i.ui.sheets.EditScheduleBottomSheet
import com.uas.uas_map_kelompok_i.ui.theme.Black
import com.uas.uas_map_kelompok_i.ui.theme.BrightYellow
import com.uas.uas_map_kelompok_i.ui.theme.Gray
import com.uas.uas_map_kelompok_i.ui.theme.White
import com.uas.uas_map_kelompok_i.viewmodel.ScheduleViewModel
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScheduleScreen(viewModel: ScheduleViewModel = viewModel()) {
    val schedules by viewModel.schedules.collectAsState()
    var showAddSheet by remember { mutableStateOf(false) }
    var showAllSheet by remember { mutableStateOf(false) } // [BARU] State Lihat Semua
    var showEditSheet by remember { mutableStateOf(false) }
    var selectedScheduleToEdit by remember { mutableStateOf<Schedule?>(null) }
    val todayName = viewModel.getTodayDayName()

    val todaysSchedules = schedules.filter {
        viewModel.isScheduleToday(it.day) && !it.isCompleted
    }

    val countActive = schedules.count { !it.isCompleted && it.status != "Pending" }
    val countPending = schedules.count { it.status == "Pending" }
    val countPribadi = schedules.count { it.status == "Pribadi" }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddSheet = true }, containerColor = BrightYellow, contentColor = Black) {
                Icon(Icons.Default.Add, "Tambah")
            }
        }
    ) { innerPadding ->
        LazyColumn(modifier = Modifier.padding(innerPadding).padding(horizontal = 16.dp)) {
            item {
                Spacer(modifier = Modifier.height(16.dp))
                Text("Jadwal Olahraga", fontWeight = FontWeight.Bold, fontSize = 24.sp, color = MaterialTheme.colorScheme.onBackground)
                Spacer(modifier = Modifier.height(16.dp))
            }

            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                    shape = RoundedCornerShape(16.dp),
                    elevation = CardDefaults.cardElevation(2.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Text("Minggu Ini", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = MaterialTheme.colorScheme.onSurface)
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            val days = listOf("Sen", "Sel", "Rab", "Kam", "Jum", "Sab", "Min")
                            val fullDays = listOf("Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu", "Minggu")

                            days.forEachIndexed { index, dayShort ->
                                val fullDayName = fullDays[index]
                                val isToday = fullDayName.equals(todayName, ignoreCase = true)
                                val daySchedules = schedules.filter {
                                    val dayName = viewModel.getNormalizedDayName(it.day)
                                    dayName.equals(fullDayName, ignoreCase = true) && !it.isCompleted
                                }

                                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(44.dp)) {
                                    Box(modifier = Modifier.size(32.dp).clip(CircleShape).background(if (isToday) BrightYellow else Color.Transparent), contentAlignment = Alignment.Center) {
                                        Text(text = dayShort, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = if(isToday) Black else MaterialTheme.colorScheme.onSurface)
                                    }
                                    Spacer(modifier = Modifier.height(8.dp))
                                    daySchedules.forEach { sch ->
                                        val isPending = sch.status == "Pending"
                                        val bgColor = if (isPending) MaterialTheme.colorScheme.surface else BrightYellow
                                        val borderColor = if (isPending) BrightYellow else Color.Transparent
                                        Box(modifier = Modifier.padding(bottom = 4.dp).fillMaxWidth().height(36.dp).clip(RoundedCornerShape(6.dp)).background(bgColor).then(if(isPending) Modifier.border(1.dp, borderColor, RoundedCornerShape(6.dp)) else Modifier), contentAlignment = Alignment.Center) {
                                            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(2.dp)) {
                                                Text(text = sch.activityName, fontSize = 8.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis, color = if(isPending) MaterialTheme.colorScheme.onSurface else Black)
                                                Text(text = sch.time, fontSize = 7.sp, color = if(isPending) Gray else Black, maxLines = 1)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(24.dp))
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Jadwal Hari Ini", fontWeight = FontWeight.Bold, fontSize = 18.sp, color = MaterialTheme.colorScheme.onBackground)

                    TextButton(onClick = { showAllSheet = true }) {
                        Text("Lihat Semua", color = Color.Blue)
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
            }

            if (todaysSchedules.isEmpty()) {
                item { Box(modifier = Modifier.fillMaxWidth().height(80.dp), contentAlignment = Alignment.Center) { Text("Kosong.", color = Gray) } }
            } else {
                items(todaysSchedules) { schedule ->
                    ScheduleItemCard(
                        schedule = schedule,
                        onToggleStatus = { viewModel.toggleStatus(schedule) },
                        onDelete = { viewModel.deleteSchedule(schedule.id) },
                        onEdit = {
                            selectedScheduleToEdit = schedule
                            showEditSheet = true
                        }
                    )
                }
            }

            item {
                Spacer(modifier = Modifier.height(24.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    StatCard("Total Aktif", countActive.toString(), Color(0xFFE8F5E9), Color(0xFF2E7D32))
                    StatCard("Pending", countPending.toString(), Color(0xFFFFF3E0), Color(0xFFE65100))
                    StatCard("Pribadi", countPribadi.toString(), Color(0xFFE3F2FD), Color(0xFF1565C0))
                }
                Spacer(modifier = Modifier.height(80.dp))
            }
        }
    }

    if (showAddSheet) {
        AddScheduleBottomSheet(
            onDismiss = { showAddSheet = false },
            onSave = { activity, day, time -> viewModel.addSchedule(activity, day, time); showAddSheet = false }
        )
    }

    if (showEditSheet && selectedScheduleToEdit != null) {
        EditScheduleBottomSheet(
            schedule = selectedScheduleToEdit!!,
            onDismiss = { showEditSheet = false },
            onSave = { id, activity, day, time ->
                viewModel.updateSchedule(id, activity, day, time)
                showEditSheet = false
            }
        )
    }

    if (showAllSheet) {
        AllSchedulesBottomSheet(
            schedules = schedules,
            onDismiss = { showAllSheet = false },
            onToggleStatus = { viewModel.toggleStatus(it) },
            onDelete = { viewModel.deleteSchedule(it) }
        )
    }
}

@Composable
fun RowScope.StatCard(label: String, count: String, bgColor: Color, textColor: Color) {
    Card(
        modifier = Modifier.weight(1f).height(80.dp),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = bgColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(8.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = count, fontWeight = FontWeight.Bold, fontSize = 22.sp, color = textColor)
            Text(text = label, fontSize = 11.sp, color = textColor, fontWeight = FontWeight.Medium)
        }
    }
}