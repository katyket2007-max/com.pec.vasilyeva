package com.pec.vasilyeva.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.pec.vasilyeva.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ScheduleScreen(onBack: () -> Unit) {
    val scheduleData = listOf(
        ScheduleGroup("ПОНЕДЕЛЬНИК", listOf(
            ScheduleItem("Разговоры о важном", "08:30 - 09:15"),
            ScheduleItem("1 урок", "09:20 - 10:05"),
            ScheduleItem("2 урок", "10:10 - 10:55"),
            ScheduleItem("3 урок", "11:05 - 11:50"),
            ScheduleItem("4 урок", "11:55 - 12:40"),
            ScheduleItem("5 урок", "12:50 - 13:35"),
            ScheduleItem("6 урок", "13:40 - 14:25"),
            ScheduleItem("7 урок", "14:35 - 15:20"),
            ScheduleItem("8 урок", "15:25 - 16:10")
        )),
        ScheduleGroup("ВТОРНИК - ЧЕТВЕРГ", listOf(
            ScheduleItem("1 урок", "08:30 - 09:15"),
            ScheduleItem("2 урок", "09:20 - 10:05"),
            ScheduleItem("3 урок", "10:20 - 11:05"),
            ScheduleItem("4 урок", "11:10 - 11:55"),
            ScheduleItem("5 урок", "12:10 - 12:55"),
            ScheduleItem("6 урок", "13:00 - 13:45"),
            ScheduleItem("7 урок", "13:55 - 14:40"),
            ScheduleItem("8 урок", "14:45 - 15:30")
        )),
        ScheduleGroup("ПЯТНИЦА", listOf(
            ScheduleItem("1 урок", "08:30 - 09:10"),
            ScheduleItem("2 урок", "09:15 - 09:55"),
            ScheduleItem("3 урок", "10:10 - 10:50"),
            ScheduleItem("4 урок", "10:55 - 11:35"),
            ScheduleItem("Воспитательный блок", "11:50 - 12:30"),
            ScheduleItem("5 урок", "12:35 - 13:15"),
            ScheduleItem("6 урок", "13:20 - 14:00"),
            ScheduleItem("7 урок", "14:10 - 14:50"),
            ScheduleItem("8 урок", "14:55 - 15:35")
        )),
        ScheduleGroup("СУББОТА", listOf(
            ScheduleItem("1 урок", "08:30 - 09:05"),
            ScheduleItem("2 урок", "09:10 - 09:45"),
            ScheduleItem("3 урок", "09:55 - 10:30"),
            ScheduleItem("4 урок", "10:35 - 11:10"),
            ScheduleItem("5 урок", "11:20 - 11:55"),
            ScheduleItem("6 урок", "12:00 - 12:35"),
            ScheduleItem("7 урок", "12:45 - 13:20"),
            ScheduleItem("8 урок", "13:25 - 14:00")
        ))
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("РАСПИСАНИЕ ЗВОНКОВ", fontSize = 18.sp, fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = PinkMain,
                    titleContentColor = Black,
                    navigationIconContentColor = Black
                )
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .background(AppGradient)
                .padding(padding)
                .padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(scheduleData) { group ->
                ScheduleCard(group)
            }
        }
    }
}

@Composable
fun ScheduleCard(group: ScheduleGroup) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = White.copy(alpha = 0.9f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(
                text = group.title,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                fontFamily = FontFamily.Monospace,
                color = PinkDark,
                modifier = Modifier.padding(bottom = 8.dp)
            )
            
            group.items.forEach { item ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = item.name,
                        fontFamily = FontFamily.Monospace,
                        color = Black,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.weight(1f)
                    )
                    Text(
                        text = item.time,
                        fontFamily = FontFamily.Monospace,
                        color = GrayText,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = androidx.compose.ui.text.style.TextAlign.End
                    )
                }
                Divider(color = PinkLight.copy(alpha = 0.2f), thickness = 0.5.dp)
            }
        }
    }
}

data class ScheduleGroup(val title: String, val items: List<ScheduleItem>)
data class ScheduleItem(val name: String, val time: String)
