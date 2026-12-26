package pl.klamry.smieci

import android.Manifest
import android.os.Build
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import java.time.LocalDate
import java.time.temporal.ChronoUnit

class MainActivity : ComponentActivity() {

    private val requestNotificationPermission =
        registerForActivityResult(ActivityResultContracts.RequestPermission()) { }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            requestNotificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
        }

        ReminderScheduler.scheduleAll(this)

        setContent {
            val today = LocalDate.now()

            var selectedLocation by remember { mutableStateOf(ReminderScheduler.getLocation(this)) }
            var daysBefore by remember { mutableIntStateOf(ReminderScheduler.getDaysBefore(this)) }
            var hour by remember { mutableIntStateOf(ReminderScheduler.getHour(this)) }
            var showScheduleDialog by remember { mutableStateOf(false) }
            var statusMessage by remember { mutableStateOf<String?>(null) }

            val upcoming = remember(selectedLocation) {
                ScheduleData.getEventsForLocation(selectedLocation).filter { !it.date.isBefore(today) }
            }
            val nextPickup = upcoming.firstOrNull()

            if (showScheduleDialog) {
                var draftLocation by remember(selectedLocation) { mutableStateOf(selectedLocation) }
                var draftDays by remember(daysBefore) { mutableIntStateOf(daysBefore) }
                var draftHour by remember(hour) { mutableIntStateOf(hour) }

                AlertDialog(
                    onDismissRequest = { showScheduleDialog = false },
                    title = { Text("Zmiana harmonogramu") },
                    text = {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text(
                                text = "Miejscowość",
                                style = MaterialTheme.typography.labelLarge
                            )
                            LazyColumn(
                                modifier = Modifier.heightIn(max = 220.dp),
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                items(ScheduleData.allLocations) { location ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        RadioButton(
                                            selected = draftLocation == location,
                                            onClick = { draftLocation = location }
                                        )
                                        Text(
                                            text = location,
                                            modifier = Modifier.padding(start = 6.dp)
                                        )
                                    }
                                }
                            }

                            Text(
                                text = "Wyprzedzenie powiadomienia",
                                style = MaterialTheme.typography.labelLarge
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                listOf(1, 2, 3).forEach { option ->
                                    val label = if (option == 1) "1 dzień" else "$option dni"
                                    FilterChip(
                                        selected = draftDays == option,
                                        onClick = { draftDays = option },
                                        label = { Text(label) }
                                    )
                                }
                            }

                            Text(
                                text = "Godzina: ${draftHour.toString().padStart(2, '0')}:00",
                                style = MaterialTheme.typography.labelLarge
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                listOf(18, 19, 20, 21).forEach { h ->
                                    FilterChip(
                                        selected = draftHour == h,
                                        onClick = { draftHour = h },
                                        label = { Text("$h:00") }
                                    )
                                }
                            }
                        }
                    },
                    confirmButton = {
                        Button(
                            onClick = {
                                selectedLocation = draftLocation
                                daysBefore = draftDays
                                hour = draftHour
                                ReminderScheduler.saveSettings(
                                    this@MainActivity,
                                    selectedLocation,
                                    daysBefore,
                                    hour,
                                    0
                                )
                                ReminderScheduler.scheduleAll(this@MainActivity)
                                showScheduleDialog = false
                                statusMessage = "Zapisano: $selectedLocation, $daysBefore dni przed o ${hour}:00"
                            }
                        ) {
                            Text("Zapisz")
                        }
                    },
                    dismissButton = {
                        TextButton(onClick = { showScheduleDialog = false }) {
                            Text("Anuluj")
                        }
                    }
                )
            }

            Surface(modifier = Modifier.fillMaxSize()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Harmonogram śmieci — $selectedLocation",
                        style = MaterialTheme.typography.headlineSmall
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        colors = CardDefaults.cardColors(
                            containerColor = MaterialTheme.colorScheme.surfaceVariant
                        )
                    ) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = "Najbliższy wywóz",
                                style = MaterialTheme.typography.labelLarge
                            )
                            if (nextPickup != null) {
                                val daysLeft = ChronoUnit.DAYS.between(today, nextPickup.date)
                                val countdown = when (daysLeft) {
                                    0L -> "dzisiaj"
                                    1L -> "jutro"
                                    else -> "za $daysLeft dni"
                                }
                                Text(
                                    text = nextPickup.fraction.label,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = Color(nextPickup.fraction.colorHex),
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                                Text(
                                    text = "${nextPickup.date} ($countdown)",
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.padding(top = 2.dp)
                                )
                            } else {
                                Text(
                                    text = "Brak nadchodzących terminów w harmonogramie.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    modifier = Modifier.padding(top = 4.dp)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    Button(
                        onClick = { showScheduleDialog = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Zmiana harmonogramu")
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = {
                                ReminderScheduler.sendTestNotification(this@MainActivity)
                                statusMessage = "Wysłano testowe powiadomienie."
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Testuj")
                        }
                        OutlinedButton(
                            onClick = {
                                ReminderScheduler.scheduleAll(this@MainActivity)
                                statusMessage = "Odświeżono alarmy i widget."
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Odśwież")
                        }
                    }

                    if (statusMessage != null) {
                        Text(
                            text = statusMessage!!,
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.padding(top = 6.dp)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        items(upcoming) { item ->
                            Card(modifier = Modifier.fillMaxWidth()) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(12.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(text = item.date.toString())
                                    Text(
                                        text = item.fraction.label,
                                        color = Color(item.fraction.colorHex)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
