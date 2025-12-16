package com.uas.uas_map_kelompok_i.ui.sheets

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.uas.uas_map_kelompok_i.model.Schedule
import com.uas.uas_map_kelompok_i.ui.components.ScheduleItemCard
import com.uas.uas_map_kelompok_i.ui.theme.White

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AllSchedulesBottomSheet(
    schedules: List<Schedule>,
    onDismiss: () -> Unit,
    onToggleStatus: (Schedule) -> Unit,
    onDelete: (String) -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .padding(horizontal = 16.dp)
                .fillMaxHeight(0.85f)
        ) {
            Text(
                text = "Semua Jadwal",
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(bottom = 16.dp)
            )

            if (schedules.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("Belum ada jadwal tersimpan.", color = Color.Gray)
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(bottom = 24.dp)
                ) {
                    items(schedules) { schedule ->
                        ScheduleItemCard(
                            schedule = schedule,
                            onToggleStatus = { onToggleStatus(schedule) },
                            onDelete = { onDelete(schedule.id) },
                            onEdit = { /* ... */ }
                        )
                    }
                }
            }
        }
    }
}