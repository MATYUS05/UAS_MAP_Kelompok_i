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
import androidx.compose.material.icons.filled.Lock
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
import com.uas.uas_map_kelompok_i.model.PartnerPost
import com.uas.uas_map_kelompok_i.ui.components.LocationPicker
import com.uas.uas_map_kelompok_i.ui.theme.Black
import com.uas.uas_map_kelompok_i.ui.theme.BrightYellow
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditPartnerSheet(
    post: PartnerPost,
    onDismiss: () -> Unit,
    onSave: (PartnerPost) -> Unit
) {
    var sport by remember { mutableStateOf(post.sport) }
    val maxParticipants = post.maxParticipants.toString()

    var autoJoin by remember { mutableStateOf(post.autoJoin) }
    val scheduleParts = post.schedule.split(",")
    var selectedDate by remember { mutableStateOf(scheduleParts.getOrElse(0) { "" }.trim()) }
    var selectedTime by remember { mutableStateOf(scheduleParts.getOrElse(1) { "" }.trim()) }
    var address by remember { mutableStateOf(post.locationAddress) }
    var latitude by remember { mutableStateOf(post.latitude) }
    var longitude by remember { mutableStateOf(post.longitude) }
    var showMapPicker by remember { mutableStateOf(false) }
    val context = LocalContext.current
    val calendar = Calendar.getInstance()

    val datePickerDialog = DatePickerDialog(
        context,
        { _: DatePicker, year: Int, month: Int, dayOfMonth: Int ->
            val monthNames = listOf("jan", "feb", "mar", "apr", "mei", "jun", "jul", "agust", "sep", "okt", "nov", "des")
            selectedDate = "$dayOfMonth ${monthNames[month]} $year"
        },
        calendar.get(Calendar.YEAR),
        calendar.get(Calendar.MONTH),
        calendar.get(Calendar.DAY_OF_MONTH)
    )

    val timePickerDialog = TimePickerDialog(
        context,
        { _, hour, minute ->
            selectedTime = String.format("%02d:%02d", hour, minute)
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
            Text("Edit Ajakan Olahraga", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = sport, onValueChange = { sport = it },
                label = { Text("jenis olahraga") }, modifier = Modifier.fillMaxWidth(),
                shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = selectedDate, onValueChange = {}, label = { Text("tanggal") }, readOnly = true,
                trailingIcon = { Icon(Icons.Default.CalendarToday, null, Modifier.clickable { datePickerDialog.show() }) },
                modifier = Modifier.fillMaxWidth().clickable { datePickerDialog.show() }, enabled = false,
                colors = OutlinedTextFieldDefaults.colors(disabledTextColor = Black, disabledBorderColor = MaterialTheme.colorScheme.outline, disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant),
                shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = selectedTime, onValueChange = {}, label = { Text("jam") }, readOnly = true,
                trailingIcon = { Icon(Icons.Default.Schedule, null, Modifier.clickable { timePickerDialog.show() }) },
                modifier = Modifier.fillMaxWidth().clickable { timePickerDialog.show() }, enabled = false,
                colors = OutlinedTextFieldDefaults.colors(disabledTextColor = Black, disabledBorderColor = MaterialTheme.colorScheme.outline, disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant),
                shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = address, onValueChange = {}, label = { Text("lokasi") }, readOnly = true,
                trailingIcon = { Icon(Icons.Default.LocationOn, null, tint = Color.Red, modifier = Modifier.clickable { showMapPicker = true }) },
                modifier = Modifier.fillMaxWidth().clickable { showMapPicker = true }, enabled = false,
                colors = OutlinedTextFieldDefaults.colors(disabledTextColor = Black, disabledBorderColor = MaterialTheme.colorScheme.outline, disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant),
                shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp)
            )
            Spacer(modifier = Modifier.height(8.dp))

            OutlinedTextField(
                value = "$maxParticipants Orang",
                onValueChange = {},
                enabled = false,
                readOnly = true,
                leadingIcon = { Icon(Icons.Default.Lock, null, tint = Color.Gray) }, // Kasih icon Gembok
                label = { Text("maksimal peserta (Terkunci)") },
                modifier = Modifier.fillMaxWidth(),
                shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    disabledContainerColor = Color(0xFFEEEEEE),
                    disabledTextColor = Color.Gray,
                    disabledBorderColor = Color.LightGray,
                    disabledLabelColor = Color.Gray
                )
            )
            Text(
                text = "*Kuota tidak dapat diubah setelah posting",
                color = Color.Red,
                fontSize = 11.sp,
                modifier = Modifier.padding(start = 4.dp, top = 4.dp)
            )

            Spacer(modifier = Modifier.height(16.dp))

            Text("tipe join", fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(selected = autoJoin, onClick = { autoJoin = true }, label = { Text("langsung open") }, colors = FilterChipDefaults.filterChipColors(selectedContainerColor = BrightYellow, selectedLabelColor = Black))
                FilterChip(selected = !autoJoin, onClick = { autoJoin = false }, label = { Text("request approval") }, colors = FilterChipDefaults.filterChipColors(selectedContainerColor = BrightYellow, selectedLabelColor = Black))
            }

            Spacer(modifier = Modifier.height(24.dp))

            Button(
                onClick = {
                    if (sport.isNotEmpty() && selectedDate.isNotEmpty() && selectedTime.isNotEmpty() && address.isNotEmpty()) {
                        val updatedPost = post.copy(
                            sport = sport,
                            schedule = "$selectedDate, $selectedTime",
                            locationAddress = address,
                            latitude = latitude,
                            longitude = longitude,
                            // Pastikan pakai nilai lama, jangan ambil dari input
                            maxParticipants = post.maxParticipants,
                            autoJoin = autoJoin,
                            note = if (autoJoin) "langsung join tanpa approval" else "perlu approval owner"
                        )
                        onSave(updatedPost)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = BrightYellow),
                modifier = Modifier.fillMaxWidth(),
                shape = androidx.compose.foundation.shape.RoundedCornerShape(8.dp)
            ) {
                Text("simpan perubahan", color = Black, fontWeight = FontWeight.Bold)
            }

            Spacer(modifier = Modifier.height(48.dp))
        }
    }
}