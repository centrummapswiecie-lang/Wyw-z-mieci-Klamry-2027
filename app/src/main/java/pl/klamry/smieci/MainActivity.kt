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
            val upcoming = remember { ScheduleData.allEvents.filter { !it.date.isBefore(today) } }
            val nextPickup = upcoming.firstOrNull()

            var daysBefore by remember { mutableIntStateOf(ReminderScheduler.getDaysBefore(this)) }
            var hour by remember { mutableIntStateOf(ReminderScheduler.getHour(this)) }
            var statusMessage by remember { mutableStateOf<String?>(null) }

            Surface(modifier = Modifier.fillMaxSize()) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Harmonogram śmieci — Klamry",
                        style = MaterialTheme.typography.headlineSmall
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Szybki przegląd najbliższego wywozu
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

                    Spacer(modifier = Modifier.height(12.dp))

                    // Ustawienia: ile dni przed wywozem + godzina
                    Card(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(14.dp)) {
                            Text(
                                text = "Wyprzedzenie powiadomienia",
                                style = MaterialTheme.typography.labelLarge
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 8.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf(0, 1, 2).forEach { option ->
                                    val label = when (option) {
                                        0 -> "W dniu"
                                        1 -> "1 dzień"
                                        else -> "2 dni"
                                    }
                                    FilterChip(
                                        selected = daysBefore == option,
                                        onClick = {
                                            daysBefore = option
                                            ReminderScheduler.saveSettings(this@MainActivity, daysBefore, hour, 0)
                                            ReminderScheduler.scheduleAll(this@MainActivity)
                                            statusMessage = "Zapisano: $label przed o ${hour}:00"
                                        },
                                        label = { Text(label) }
                                    )
                                }
                            }

                            Text(
                                text = "Godzina powiadomienia: ${hour.toString().padStart(2, '0')}:00",
                                style = MaterialTheme.typography.bodyMedium,
                                modifier = Modifier.padding(top = 10.dp)
                            )
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(top = 6.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf(18, 19, 20, 21).forEach { h ->
                                    FilterChip(
                                        selected = hour == h,
                                        onClick = {
                                            hour = h
                                            ReminderScheduler.saveSettings(this@MainActivity, daysBefore, hour, 0)
                                            ReminderScheduler.scheduleAll(this@MainActivity)
                                            statusMessage = "Zapisano godzinę: ${hour}:00"
                                        },
                                        label = { Text("$h:00") }
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(10.dp))

                    // Szybki test + odświeżenie
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Button(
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
                                statusMessage = "Odświeżono alarmy."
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
