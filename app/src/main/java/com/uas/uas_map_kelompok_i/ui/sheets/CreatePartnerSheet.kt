package com.uas.uas_map_kelompok_i.ui.sheets

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.widget.DatePicker
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.uas.uas_map_kelompok_i.ui.components.LocationPicker // Pastikan file LocationPicker sudah ada
import com.uas.uas_map_kelompok_i.ui.theme.Black
import com.uas.uas_map_kelompok_i.ui.theme.BrightYellow
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreatePartnerSheet(
    onDismiss: () -> Unit,
    onSave: (String, String, String, Double, Double, Int, Boolean) -> Unit
) {
    var sport by remember { mutableStateOf("") }
    var maxParticipants by remember { mutableStateOf("4") }
    var autoJoin by remember { mutableStateOf(true) }
    var selectedDate by remember { mutableStateOf("") }
    var selectedTime by remember { mutableStateOf("") }
    var address by remember { mutableStateOf("") }
    var latitude by remember { mutableStateOf(0.0) }
    var longitude by remember { mutableStateOf(0.0) }
    var showMapPicker by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val calendar = Calendar.getInstance()

    val datePickerDialog = DatePickerDialog(
        context,
        { _: DatePicker, year: Int, month: Int, dayOfMonth: Int ->
            val monthNames = listOf("Jan", "Feb", "Mar", "Apr", "Mei", "Jun", "Jul", "Agust", "Sep", "Okt", "Nov", "Des")
            selectedDate = "$dayOfMonth ${monthNames[month]} $year"
        },
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH),
        calendar.get(Calendar.DAY_OF_MONTH)
    )

    val timePickerDialog = TimePickerDialog(
        context,
        { _, hourOfDay, minute ->
            selectedTime = String.format("%02d:%02d", hourOfDay, minute)
        },
        calendar.get(Calendar.HOUR_OF_DAY),
        calendar.get(Calendar.MINUTE),
        true
    )

    if (showMapPicker) {
        LocationPicker(
            onDismiss = { showMapPicker = false },
            onLocationSelected = { addr, lat, lng ->
                address = addr
                latitude = lat
                longitude = lng
                showMapPicker = false
            }
        )
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = Color.White
    ) {
        Column(
            modifier = Modifier
                .padding(24.dp)
                .imePadding()
        ) {
            Text("Buat Ajakan Baru", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = sport,
                onValueChange = { sport = it },
                label = { Text("Jenis Olahraga") },
                modifier = Modifier.fillMaxWidth(),
                shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = selectedDate,
                onValueChange = {},
                label = { Text("Pilih Tanggal") },
                readOnly = true,
                trailingIcon = { Icon(Icons.Default.CalendarToday, null, Modifier.clickable { datePickerDialog.show() }) },
                modifier = Modifier.fillMaxWidth().clickable { datePickerDialog.show() },
                enabled = false, // Biar klik tembus ke modifier
                colors = OutlinedTextFieldDefaults.colors(
                    disabledTextColor = Black,
                    disabledBorderColor = MaterialTheme.colorScheme.outline,
                    disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    disabledPlaceholderColor = Color.Gray
                ),
                shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = selectedTime,
                onValueChange = {},
                label = { Text("Pilih Jam") },
                readOnly = true,
                trailingIcon = { Icon(Icons.Default.Schedule, null, Modifier.clickable { timePickerDialog.show() }) },
                modifier = Modifier.fillMaxWidth().clickable { timePickerDialog.show() },
                enabled = false,
                colors = OutlinedTextFieldDefaults.colors(
                    disabledTextColor = Black,
                    disabledBorderColor = MaterialTheme.colorScheme.outline,
                    disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant
                ),
                shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = address,
                onValueChange = {},
                label = { Text("Lokasi (Pilih dari Peta)") },
                placeholder = { Text("Klik untuk buka peta") },
                readOnly = true,
                trailingIcon = { Icon(Icons.Default.LocationOn, null, tint = Color.Red, modifier = Modifier.clickable { showMapPicker = true }) },
                modifier = Modifier.fillMaxWidth().clickable { showMapPicker = true },
                enabled = false,
                colors = OutlinedTextFieldDefaults.colors(
                    disabledTextColor = Black,
                    disabledBorderColor = MaterialTheme.colorScheme.outline,
                    disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                    disabledPlaceholderColor = Color.Gray
                ),
                shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp)
            )

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = maxParticipants,
                onValueChange = { maxParticipants = it },
                label = { Text("Maksimal Peserta") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text("Tipe Join:", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = autoJoin,
                    onClick = { autoJoin = true },
                    label = { Text("Langsung (Open)") },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = BrightYellow, selectedLabelColor = Black)
                )
                FilterChip(
                    selected = !autoJoin,
                    onClick = { autoJoin = false },
                    label = { Text("Request (Approval)") },
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = BrightYellow, selectedLabelColor = Black)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    if (sport.isNotEmpty() && selectedDate.isNotEmpty() && selectedTime.isNotEmpty() && address.isNotEmpty()) {
                        val finalSchedule = "$selectedDate, $selectedTime"
                        onSave(sport, finalSchedule, address, latitude, longitude, maxParticipants.toIntOrNull() ?: 4, autoJoin)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = BrightYellow),
                modifier = Modifier.fillMaxWidth(),
                shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp)
            ) {
                Text("Buat Ajakan", color = Black, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(48.dp))
        }
    }
}