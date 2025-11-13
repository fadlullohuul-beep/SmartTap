package com.smarttap.attendance.ui.settings

import android.app.TimePickerDialog
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import java.time.LocalTime
import java.time.format.DateTimeFormatter

private val TimeFormatter: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    viewModel: SettingsViewModel,
    snackbarHostState: SnackbarHostState
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = androidx.compose.ui.platform.LocalContext.current

    LaunchedEffect(uiState.message) {
        val message = uiState.message ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(message)
        viewModel.clearMessage()
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "Pengaturan Absensi",
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = "Sesuaikan jadwal dan aturan",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            TimeGroupCard(
                title = "Jam Masuk",
                description = "Atur rentang kehadiran dan batas terlambat",
                items = listOf(
                    SettingTimeItem(
                        label = "Mulai hadir",
                        time = uiState.checkInStart,
                        onChange = { viewModel.updateCheckInStart(it) }
                    ),
                    SettingTimeItem(
                        label = "Terlambat setelah",
                        time = uiState.checkInLateAfter,
                        onChange = { viewModel.updateCheckInLateAfter(it) }
                    )
                ),
                showTimePicker = { time, onChange ->
                    showTimePickerDialog(context, time, onChange)
                }
            )

            TimeGroupCard(
                title = "Jam Istirahat / Sholat",
                description = "Sistem bisa mengabaikan tap pada rentang ini bila dibutuhkan",
                items = listOf(
                    SettingTimeItem(
                        label = "Mulai",
                        time = uiState.prayerBreakStart,
                        onChange = { viewModel.updatePrayerBreakStart(it) }
                    ),
                    SettingTimeItem(
                        label = "Selesai",
                        time = uiState.prayerBreakEnd,
                        onChange = { viewModel.updatePrayerBreakEnd(it) }
                    )
                ),
                showTimePicker = { time, onChange ->
                    showTimePickerDialog(context, time, onChange)
                }
            )

            TimeGroupCard(
                title = "Jam Pulang",
                description = "Tap setelah jam pulang akan dihitung sebagai pulang",
                items = listOf(
                    SettingTimeItem(
                        label = "Mulai pulang",
                        time = uiState.checkOutStart,
                        onChange = { viewModel.updateCheckOutStart(it) }
                    ),
                    SettingTimeItem(
                        label = "Batas pulang",
                        time = uiState.checkOutEnd,
                        onChange = { viewModel.updateCheckOutEnd(it) }
                    )
                ),
                showTimePicker = { time, onChange ->
                    showTimePickerDialog(context, time, onChange)
                }
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.3f)
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Text(
                        text = "Periode Akademik",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Atur bulan dan tahun berjalan untuk laporan",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        OutlinedButton(onClick = {
                            val nextMonth = uiState.termMonth % 12 + 1
                            viewModel.updateTerm(nextMonth, uiState.termYear + if (nextMonth == 1) 1 else 0)
                        }) {
                            Text("Bulan +1")
                        }
                        OutlinedButton(onClick = {
                            val prevMonth = if (uiState.termMonth == 1) 12 else uiState.termMonth - 1
                            viewModel.updateTerm(prevMonth, uiState.termYear - if (prevMonth == 12) 1 else 0)
                        }) {
                            Text("Bulan -1")
                        }
                    }
                    Text(
                        text = "Saat ini: ${uiState.termMonth.toString().padStart(2, '0')}/${uiState.termYear}",
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                OutlinedButton(
                    modifier = Modifier.weight(1f),
                    enabled = uiState.hasChanges && !uiState.isSaving,
                    onClick = { viewModel.discardChanges() }
                ) {
                    Text("Reset")
                }
                Button(
                    modifier = Modifier.weight(1f),
                    enabled = uiState.hasChanges && !uiState.isSaving,
                    onClick = { viewModel.saveChanges() }
                ) {
                    Text(if (uiState.isSaving) "Menyimpan..." else "Simpan")
                }
            }
        }
    }
}

private fun showTimePickerDialog(
    context: android.content.Context,
    initial: LocalTime,
    onChange: (LocalTime) -> Unit
) {
    TimePickerDialog(
        context,
        { _, hour, minute ->
            onChange(LocalTime.of(hour, minute))
        },
        initial.hour,
        initial.minute,
        true
    ).show()
}

private data class SettingTimeItem(
    val label: String,
    val time: LocalTime,
    val onChange: (LocalTime) -> Unit
)

@Composable
private fun TimeGroupCard(
    title: String,
    description: String,
    items: List<SettingTimeItem>,
    showTimePicker: (LocalTime, (LocalTime) -> Unit) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.25f)
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Text(
                text = description,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.65f)
            )
            items.forEach { item ->
                SettingTimeRow(
                    label = item.label,
                    time = item.time,
                    onClick = { showTimePicker(item.time, item.onChange) }
                )
            }
        }
    }
}

@Composable
private fun SettingTimeRow(
    label: String,
    time: LocalTime,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
            )
            Text(
                text = time.format(TimeFormatter),
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
        }
        OutlinedButton(onClick = onClick) {
            Text("Pilih Jam")
        }
    }
}




