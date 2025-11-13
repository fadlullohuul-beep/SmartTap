package com.smarttap.attendance.ui.attendance

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.smarttap.attendance.data.local.entity.AttendanceStatus
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AttendanceScreen(
    viewModel: AttendanceViewModel,
    snackbarHostState: SnackbarHostState
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    var showDatePicker by remember { mutableStateOf(false) }
    val context = androidx.compose.ui.platform.LocalContext.current

    LaunchedEffect(uiState.scanFeedback) {
        val feedback = uiState.scanFeedback ?: return@LaunchedEffect
        scope.launch {
            snackbarHostState.showSnackbar(
                message = "${feedback.title} • ${feedback.message}"
            )
        }
        viewModel.clearFeedback()
    }

    LaunchedEffect(showDatePicker) {
        if (showDatePicker) {
            val selected = uiState.selectedDate
            val calendar = Calendar.getInstance().apply {
                set(Calendar.YEAR, selected.year)
                set(Calendar.MONTH, selected.monthValue - 1)
                set(Calendar.DAY_OF_MONTH, selected.dayOfMonth)
            }
            DatePickerDialog(
                context,
                { _, year, month, day ->
                    viewModel.selectDate(LocalDate.of(year, month + 1, day))
                },
                calendar.get(Calendar.YEAR),
                calendar.get(Calendar.MONTH),
                calendar.get(Calendar.DAY_OF_MONTH)
            ).apply {
                setOnDismissListener { showDatePicker = false }
                show()
            }
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "Absensi Siswa",
                            style = MaterialTheme.typography.titleLarge
                        )
                        Text(
                            text = uiState.selectedDate.format(DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy")),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                        )
                    }
                },
                actions = {
                    IconButton(onClick = { showDatePicker = true }) {
                        androidx.compose.material3.Icon(
                            imageVector = Icons.Outlined.CalendarMonth,
                            contentDescription = "Pilih tanggal"
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = MaterialTheme.colorScheme.surface,
                    titleContentColor = MaterialTheme.colorScheme.onSurface
                )
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(uiState.rows, key = { it.student.id }) { row ->
                AttendanceStudentCard(
                    item = row,
                    onChangeStatus = { status ->
                        viewModel.manuallySetStatus(row.student.id, status)
                    },
                    onSetRemarkTime = { isCheckIn ->
                        val initial = if (isCheckIn) row.checkInTime else row.checkOutTime
                        val current = initial ?: LocalTime.now()
                        TimePickerDialog(
                            context,
                            { _, hour, minute ->
                                val time = LocalTime.of(hour, minute)
                                if (isCheckIn) {
                                    viewModel.manuallySetStatus(
                                        row.student.id,
                                        AttendanceStatus.PRESENT,
                                        "Waktu masuk diatur: ${time.format(TimeFormat)}"
                                    )
                                } else {
                                    viewModel.manuallySetStatus(
                                        row.student.id,
                                        row.status,
                                        "Waktu pulang diatur: ${time.format(TimeFormat)}"
                                    )
                                }
                            },
                            current.hour,
                            current.minute,
                            true
                        ).show()
                    }
                )
            }
            item {
                Spacer(modifier = Modifier.height(64.dp))
            }
        }
    }
}

@Composable
private fun AttendanceStudentCard(
    item: AttendanceStudentRow,
    onChangeStatus: (AttendanceStatus) -> Unit,
    onSetRemarkTime: (Boolean) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.student.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = item.student.className,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
                AssistChip(
                    onClick = {},
                    label = { Text(statusLabel(item.status)) },
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = statusColor(item.status).copy(alpha = 0.22f),
                        labelColor = statusColor(item.status)
                    )
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Jam Masuk",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                    Text(
                        text = item.checkInTime?.format(TimeFormat) ?: "Belum tercatat",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
                    )
                }
                AssistChip(
                    onClick = { onSetRemarkTime(true) },
                    label = { Text("Atur") }
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Jam Pulang",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                    Text(
                        text = item.checkOutTime?.format(TimeFormat) ?: "Belum tercatat",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.SemiBold)
                    )
                }
                AssistChip(
                    onClick = { onSetRemarkTime(false) },
                    label = { Text("Atur") }
                )
            }

            FlowStatusChips(
                current = item.status,
                onChangeStatus = onChangeStatus
            )
        }
    }
}

private val TimeFormat: DateTimeFormatter = DateTimeFormatter.ofPattern("HH:mm")

private fun statusLabel(status: AttendanceStatus): String = when (status) {
    AttendanceStatus.PRESENT -> "Hadir"
    AttendanceStatus.LATE -> "Terlambat"
    AttendanceStatus.ALPHA -> "Alfa"
    AttendanceStatus.PERMIT -> "Izin"
    AttendanceStatus.SICK -> "Sakit"
}

private fun statusColor(status: AttendanceStatus): Color = when (status) {
    AttendanceStatus.PRESENT -> Color(0xFF4CAF50)
    AttendanceStatus.LATE -> Color(0xFFFFA000)
    AttendanceStatus.ALPHA -> Color(0xFFE53935)
    AttendanceStatus.PERMIT -> Color(0xFF4F83FF)
    AttendanceStatus.SICK -> Color(0xFF7E57C2)
}

@Composable
@OptIn(ExperimentalLayoutApi::class)
private fun FlowStatusChips(
    current: AttendanceStatus,
    onChangeStatus: (AttendanceStatus) -> Unit
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        AttendanceStatus.entries.forEach { status ->
            AssistChip(
                onClick = { onChangeStatus(status) },
                label = { Text(statusLabel(status)) },
                colors = AssistChipDefaults.assistChipColors(
                    containerColor = if (status == current) statusColor(status).copy(alpha = 0.2f)
                    else MaterialTheme.colorScheme.surface,
                    labelColor = if (status == current) statusColor(status)
                    else MaterialTheme.colorScheme.onSurface.copy(alpha = 0.7f)
                )
            )
        }
    }
}



