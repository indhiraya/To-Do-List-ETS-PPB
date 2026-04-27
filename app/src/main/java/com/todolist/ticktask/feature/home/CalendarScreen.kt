package com.todolist.ticktask.feature.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.todolist.ticktask.DatabaseHelper
import com.todolist.ticktask.model.Task
import com.todolist.ticktask.ui.theme.*
import java.time.LocalDate
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.time.format.TextStyle
import java.util.*

@Composable
fun CalendarScreen(username: String = "User", onTasksChanged: () -> Unit) {
    val context = LocalContext.current
    val dbHelper = remember { DatabaseHelper(context) }
    var currentMonthYear by remember { mutableStateOf(YearMonth.now()) }
    var selectedDate by remember { mutableStateOf(LocalDate.now()) }
    var allUserTasks by remember { mutableStateOf(dbHelper.getAllTasks(username)) }
    var selectedTaskForDetail by remember { mutableStateOf<Task?>(null) }
    val refreshTasks = {
        allUserTasks = dbHelper.getAllTasks(username)
        onTasksChanged()
    }
    val tasksForSelectedDate = allUserTasks.filter { task ->
        try {
            val datePart = task.description.split(" • ").getOrNull(0)?.trim() ?: ""
            val formatterPlain = DateTimeFormatter.ofPattern("MMddyyyy")
            val formatterSlash = DateTimeFormatter.ofPattern("MM/dd/yyyy")
            val taskDate = if (datePart.contains("/")) {
                LocalDate.parse(datePart, formatterSlash)
            } else {
                LocalDate.parse(datePart, formatterPlain)
            }
            taskDate == selectedDate
        } catch (e: Exception) {
            false
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(CreamBackground)
            .padding(horizontal = 24.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        Card(
            colors = CardDefaults.cardColors(containerColor = Color.White),
            shape = RoundedCornerShape(24.dp),
            elevation = CardDefaults.cardElevation(2.dp),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${currentMonthYear.month.getDisplayName(TextStyle.FULL, Locale.getDefault())} ${currentMonthYear.year}",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkOliveText
                    )
                    Row {
                        IconButton(onClick = { currentMonthYear = currentMonthYear.minusMonths(1) }) {
                            Icon(Icons.Default.ChevronLeft, contentDescription = null, tint = Color.Gray)
                        }
                        IconButton(onClick = { currentMonthYear = currentMonthYear.plusMonths(1) }) {
                            Icon(Icons.Default.ChevronRight, contentDescription = null, tint = Color.Gray)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))

                val daysOfWeek = listOf("Mon", "Tue", "Wed", "Thu", "Fri", "Sat", "Sun")
                Row(modifier = Modifier.fillMaxWidth()) {
                    daysOfWeek.forEach { day ->
                        Text(
                            text = day,
                            modifier = Modifier.weight(1f),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                            fontSize = 12.sp,
                            color = Color.Gray,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                CalendarMonthGrid(
                    currentMonth = currentMonthYear,
                    selectedDate = selectedDate,
                    onDateSelected = { selectedDate = it },
                    allTasks = allUserTasks
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "${selectedDate.dayOfWeek.getDisplayName(TextStyle.FULL, Locale.getDefault())}, ${selectedDate.dayOfMonth} ${selectedDate.month.getDisplayName(TextStyle.SHORT, Locale.getDefault())}",
            fontSize = 20.sp,
            fontWeight = FontWeight.Bold,
            color = DarkOliveText
        )
        Text(
            text = "${tasksForSelectedDate.size} tasks scheduled",
            fontSize = 14.sp,
            color = Color.Gray
        )

        Spacer(modifier = Modifier.height(16.dp))

        if (tasksForSelectedDate.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("No tasks for this day", color = Color.Gray)
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 100.dp)
            ) {
                items(tasksForSelectedDate) { task ->
                    TaskItemCard(
                        task = task,
                        onStatusClick = {
                            dbHelper.updateTaskStatus(task.id, !task.isCompleted)
                            refreshTasks()
                        },
                        onDeleteClick = {
                            dbHelper.deleteTask(task.id)
                            refreshTasks()
                        },
                        onCardClick = { selectedTaskForDetail = task }
                    )
                }
            }
        }
    }
    selectedTaskForDetail?.let { task ->
        TaskDetailDialog(
            task = task,
            onDismiss = { selectedTaskForDetail = null }
        )
    }
}

@Composable
fun CalendarMonthGrid(
    currentMonth: YearMonth,
    selectedDate: LocalDate,
    onDateSelected: (LocalDate) -> Unit,
    allTasks: List<Task>
) {
    val daysInMonth = currentMonth.lengthOfMonth()
    val firstDayOfMonth = currentMonth.atDay(1).dayOfWeek.value
    val offset = firstDayOfMonth - 1
    val rows = (daysInMonth + offset + 6) / 7

    Column {
        for (row in 0 until rows) {
            Row(modifier = Modifier.fillMaxWidth()) {
                for (column in 0 until 7) {
                    val cellIndex = row * 7 + column
                    val dayValue = cellIndex - offset + 1

                    if (dayValue in 1..daysInMonth) {
                        val date = currentMonth.atDay(dayValue)
                        val isSelected = date == selectedDate

                        val hasTask = allTasks.any { task ->
                            try {
                                val datePart = task.description.split(" • ").getOrNull(0)?.trim() ?: ""
                                val formatterPlain = DateTimeFormatter.ofPattern("MMddyyyy")
                                val formatterSlash = DateTimeFormatter.ofPattern("MM/dd/yyyy")

                                val taskDate = if (datePart.contains("/")) {
                                    LocalDate.parse(datePart, formatterSlash)
                                } else {
                                    LocalDate.parse(datePart, formatterPlain)
                                }
                                taskDate == date
                            } catch (e: Exception) { false }
                        }

                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(0.8f)
                                .clickable { onDateSelected(date) },
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(CircleShape)
                                    .background(if (isSelected) GreenPrimary else Color.Transparent),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = dayValue.toString(),
                                    color = if (isSelected) Color.White else DarkOliveText,
                                    fontSize = 14.sp,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                )
                            }

                            if (hasTask) {
                                Spacer(modifier = Modifier.height(4.dp))
                                Box(
                                    modifier = Modifier
                                        .size(4.dp)
                                        .clip(CircleShape)
                                        .background(if (isSelected) GreenPrimary else GreenPrimary.copy(alpha = 0.5f))
                                )
                            }
                        }
                    } else {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}