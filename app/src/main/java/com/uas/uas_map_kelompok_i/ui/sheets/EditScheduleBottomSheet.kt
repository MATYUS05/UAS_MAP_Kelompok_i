package com.uas.uas_map_kelompok_i.ui.sheets

import android.app.TimePickerDialog
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.uas.uas_map_kelompok_i.model.Schedule
import com.uas.uas_map_kelompok_i.ui.theme.Black
import com.uas.uas_map_kelompok_i.ui.theme.BrightYellow
import com.uas.uas_map_kelompok_i.ui.theme.White
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditScheduleBottomSheet(
    schedule: Schedule,
    onDismiss: () -> Unit,
    onSave: (String, String, String, String) -> Unit
) {

    var activityName by remember { mutableStateOf(schedule.activityName) }
    var selectedDay by remember { mutableStateOf(schedule.day) }
    var selectedTime by remember { mutableStateOf(schedule.time) }
    var expandedDay by remember { mutableStateOf(false) }
    val days = listOf("Senin", "Selasa", "Rabu", "Kamis", "Jumat", "Sabtu", "Minggu")
    val context = LocalContext.current
    val calendar = Calendar.getInstance()

    val timePickerDialog = TimePickerDialog(
        context,
        { _, hour, minute -> selectedTime = String.format("%02d:%02d", hour, minute) },
        calendar.get(Calendar.HOUR_OF_DAY),
        calendar.get(Calendar.MINUTE),
        true
    )

    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = White) {
        Column(modifier = Modifier.padding(24.dp).imePadding()) {
            Text("Edit Jadwal", fontSize = 20.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(24.dp))

            OutlinedTextField(
                value = activityName, onValueChange = { activityName = it },
                label = { Text("Nama Olahraga") },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(8.dp)
            )
            Spacer(modifier = Modifier.height(16.dp))

            val isManualDay = days.contains(selectedDay)

            if (isManualDay) {
                ExposedDropdownMenuBox(expanded = expandedDay, onExpandedChange = { expandedDay = !expandedDay }) {
                    OutlinedTextField(
                        value = selectedDay, onValueChange = {}, readOnly = true,
                        label = { Text("Pilih Hari") },
                        trailingIcon = { Icon(Icons.Default.ArrowDropDown, null) },
                        modifier = Modifier.fillMaxWidth().menuAnchor(),
                        shape = RoundedCornerShape(8.dp)
                    )
                    ExposedDropdownMenu(
                        expanded = expandedDay,
                        onDismissRequest = { expandedDay = false },
                        modifier = Modifier.background(White)
                    ) {
                        days.forEach { day ->
                            DropdownMenuItem(
                                text = { Text(day) },
                                onClick = { selectedDay = day; expandedDay = false }
                            )
                        }
                    }
                }
            } else {
                OutlinedTextField(
                    value = selectedDay, onValueChange = {}, readOnly = true, enabled = false,
                    label = { Text("Tanggal (Dari Partner)") },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = selectedTime, onValueChange = {}, readOnly = true,
                label = { Text("Pilih Jam") },
                trailingIcon = { Icon(Icons.Default.Schedule, null, Modifier.clickable { timePickerDialog.show() }) },
                modifier = Modifier.fillMaxWidth().clickable { timePickerDialog.show() },
                enabled = false,
                colors = OutlinedTextFieldDefaults.colors(
                    disabledTextColor = Black,
                    disabledBorderColor = MaterialTheme.colorScheme.outline,
                    disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                shape = RoundedCornerShape(8.dp)
            )
            Spacer(modifier = Modifier.height(32.dp))

            Button(
                onClick = {
                    if (activityName.isNotEmpty() && selectedTime.isNotEmpty()) {
                        onSave(schedule.id, activityName, selectedDay, selectedTime)
                    }
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                colors = ButtonDefaults.buttonColors(containerColor = BrightYellow),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("Simpan Perubahan", color = Black, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(48.dp))
        }
    }
}
