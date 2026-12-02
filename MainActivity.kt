package com.momentum.tracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import org.json.JSONObject
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

private val Ink = Color(0xFF171326)
private val Panel = Color(0xFF241D38)
private val Panel2 = Color(0xFF302644)
private val Teal = Color(0xFF53D6C5)
private val Muted = Color(0xFFAAA2BA)
private val White = Color(0xFFF7F4FC)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val prefs = getSharedPreferences("momentum_local", MODE_PRIVATE)
        setContent {
            var selectedDate by remember { mutableStateOf(LocalDate.now()) }
            var records by remember { mutableStateOf(JSONObject(prefs.getString("records", "{}") ?: "{}")) }
            val key = selectedDate.toString()
            val day = remember(records, key) { records.optJSONObject(key) ?: JSONObject() }
            fun saveDay(updated: JSONObject) {
                records.put(key, updated)
                prefs.edit().putString("records", records.toString()).apply()
                records = JSONObject(records.toString())
            }
            MaterialTheme(colorScheme = darkColorScheme(
                background = Ink, surface = Panel, primary = Teal,
                onBackground = White, onSurface = White
            )) {
                MomentumScreen(
                    date = selectedDate,
                    day = day,
                    onPrevious = { selectedDate = selectedDate.minusDays(1) },
                    onNext = { selectedDate = selectedDate.plusDays(1) },
                    onToday = { selectedDate = LocalDate.now() },
                    onToggle = { id, checked ->
                        val copy = JSONObject(day.toString()).put(id, checked)
                        saveDay(copy)
                    },
                    onText = { id, value ->
                        val copy = JSONObject(day.toString()).put(id, value)
                        saveDay(copy)
                    }
                )
            }
        }
    }
}

private data class HabitGroup(val title: String, val items: List<Pair<String, String>>)
private val groups = listOf(
    HabitGroup("🕌  THE FIVE DAILY PRAYERS", listOf("Fajr" to "Fajr", "Dhuhr" to "Dhuhr", "Asr" to "Asr", "Maghrib" to "Maghrib", "Isha" to "Isha")),
    HabitGroup("⚡  DAILY FOUNDATIONS", listOf("wake" to "Wake up early", "meals" to "Eat planned meals", "productive" to "Meaningful productivity")),
    HabitGroup("💪  FITNESS & RECOVERY", listOf("gym" to "Gym / planned training", "cardio" to "Cardio / movement", "sleep" to "Protect sleep routine")),
    HabitGroup("🧠  LEARNING & GROWTH", listOf("spanish" to "Spanish practice", "programming" to "Programming", "reading" to "Reading / learning")),
    HabitGroup("🌱  PERSONAL", listOf("development" to "Personal development", "reflection" to "Daily reflection"))
)

@Composable
private fun MomentumScreen(
    date: LocalDate, day: JSONObject,
    onPrevious: () -> Unit, onNext: () -> Unit, onToday: () -> Unit,
    onToggle: (String, Boolean) -> Unit, onText: (String, String) -> Unit
) {
    val all = groups.flatMap { it.items }
    val done = all.count { day.optBoolean(it.first, false) }
    val pct = if (all.isEmpty()) 0 else done * 100 / all.size
    val dateLabel = date.format(DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Locale.ENGLISH))
    LazyColumn(
        modifier = Modifier.fillMaxSize().background(Ink),
        contentPadding = PaddingValues(18.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("MOMENTUM", color = Teal, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 3.sp)
            Text("Your day. Your progress.", color = White, fontSize = 25.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(12.dp))
            CardBox {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                    Text("‹", color = Teal, fontSize = 34.sp, modifier = Modifier.clickable { onPrevious() }.padding(horizontal = 8.dp))
                    Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.weight(1f)) {
                        Text(dateLabel, color = White, fontWeight = FontWeight.SemiBold)
                        Text("Tap arrows to move through any date", color = Muted, fontSize = 11.sp)
                    }
                    Text("›", color = Teal, fontSize = 34.sp, modifier = Modifier.clickable { onNext() }.padding(horizontal = 8.dp))
                }
                Text("TODAY", color = Teal, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.align(Alignment.CenterHorizontally).clickable { onToday() }.padding(6.dp))
            }
        }
        item {
            CardBox {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(contentAlignment = Alignment.Center, modifier = Modifier.size(88.dp).background(Panel2, CircleShape)) {
                        Text("$pct%", color = Teal, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    }
                    Spacer(Modifier.width(18.dp))
                    Column {
                        Text("DAILY COMPLETION", color = Muted, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        Text("$done of ${all.size} habits completed", color = White, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
                        Text(if (pct == 100) "Excellent work. Keep it going." else "Small steps build momentum.", color = Muted, fontSize = 12.sp)
                    }
                }
                Spacer(Modifier.height(12.dp))
                LinearProgressIndicator(progress = { pct / 100f }, modifier = Modifier.fillMaxWidth().height(7.dp), color = Teal, trackColor = Panel2)
            }
        }
        groups.forEach { group ->
            item {
                CardBox {
                    Text(group.title, color = Teal, fontSize = 12.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.sp)
                    Spacer(Modifier.height(8.dp))
                    group.items.forEach { (id, label) ->
                        Row(
                            modifier = Modifier.fillMaxWidth().clickable { onToggle(id, !day.optBoolean(id, false)) }.padding(vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(checked = day.optBoolean(id, false), onCheckedChange = { onToggle(id, it) }, colors = CheckboxDefaults.colors(checkedColor = Teal, uncheckedColor = Muted))
                            Text(label, color = White, modifier = Modifier.weight(1f), fontSize = 14.sp)
                        }
                        HorizontalDivider(color = Panel2)
                    }
                }
            }
        }
        item {
            CardBox {
                Text("🌤️  DAILY CHECK-IN", color = Teal, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                listOf("mood" to "Mood (1–10)", "energy" to "Energy (1–10)", "sleepQuality" to "Sleep quality (1–10)", "productivityScore" to "Productivity (1–10)").forEach { (id, label) ->
                    var value by remember(date, day.toString(), id) { mutableStateOf(day.optInt(id, 5).coerceIn(1,10)) }
                    Text("$label: $value", color = White, fontSize = 13.sp)
                    Slider(value = value.toFloat(), onValueChange = { value = it.toInt().coerceIn(1,10) }, onValueChangeFinished = { onText(id, value.toString()) }, valueRange = 1f..10f, colors = SliderDefaults.colors(thumbColor = Teal, activeTrackColor = Teal))
                }
            }
        }
        item {
            CardBox {
                Text("🎯  TOP 3 PRIORITIES", color = Teal, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                (1..3).forEach { n ->
                    var value by remember(date, day.toString(), n) { mutableStateOf(day.optString("priority$n", "")) }
                    OutlinedTextField(value = value, onValueChange = { value = it; onText("priority$n", it) }, label = { Text("Priority $n") }, modifier = Modifier.fillMaxWidth().padding(top = 8.dp), colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Teal, unfocusedBorderColor = Muted, focusedTextColor = White, unfocusedTextColor = White, focusedLabelColor = Teal, unfocusedLabelColor = Muted))
                }
            }
        }
        item {
            CardBox {
                Text("📓  DAILY REFLECTION", color = Teal, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                var reflection by remember(date, day.toString()) { mutableStateOf(day.optString("reflection", "")) }
                OutlinedTextField(value = reflection, onValueChange = { reflection = it; onText("reflection", it) }, label = { Text("What went well? What can improve?") }, minLines = 3, modifier = Modifier.fillMaxWidth().padding(top = 8.dp), colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Teal, unfocusedBorderColor = Muted, focusedTextColor = White, unfocusedTextColor = White, focusedLabelColor = Teal, unfocusedLabelColor = Muted))
            }
        }
        item { Text("Your entries are saved privately on this device.", color = Muted, fontSize = 11.sp, modifier = Modifier.padding(bottom = 20.dp)) }
    }
}

@Composable
private fun CardBox(content: @Composable ColumnScope.() -> Unit) {
    Column(
        modifier = Modifier.fillMaxWidth().background(Panel, RoundedCornerShape(18.dp)).padding(16.dp),
        content = content
    )
}
