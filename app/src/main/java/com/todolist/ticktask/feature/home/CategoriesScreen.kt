package com.todolist.ticktask.feature.home

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.todolist.ticktask.DatabaseHelper
import com.todolist.ticktask.model.Task
import com.todolist.ticktask.ui.theme.*
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter

@Composable
fun CategoriesScreen(username: String = "User", onTasksChanged: () -> Unit = {}) {
    val context = LocalContext.current
    val dbHelper = remember { DatabaseHelper(context) }

    var allTasks by remember { mutableStateOf(dbHelper.getAllTasks(username)) }
    var selectedCategory by remember { mutableStateOf<String?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var sortOrder by remember { mutableStateOf("Terdekat") }
    var selectedTaskForDetail by remember { mutableStateOf<Task?>(null) }

    val refresh = {
        allTasks = dbHelper.getAllTasks(username)
        onTasksChanged()
    }

    fun parseToDateTime(description: String): LocalDateTime {
        return try {
            val parts = description.split(" • ")
            val dateStr = parts.getOrNull(0)?.trim() ?: ""
            val timeStr = parts.getOrNull(3)?.trim() ?: "00:00"

            val dateFormatter = if (dateStr.contains("/")) {
                DateTimeFormatter.ofPattern("MM/dd/yyyy")
            } else {
                DateTimeFormatter.ofPattern("MMddyyyy")
            }

            val date = LocalDate.parse(dateStr, dateFormatter)
            val time = LocalTime.parse(timeStr, DateTimeFormatter.ofPattern("HH:mm"))

            LocalDateTime.of(date, time)
        } catch (e: Exception) {
            LocalDateTime.MIN
        }
    }

    val categoriesMap = allTasks.groupBy {
        it.description.split(" • ").getOrNull(1)?.trim() ?: "Uncategorized"
    }

    Column(
        modifier = Modifier.fillMaxSize().background(CreamBackground).padding(horizontal = 24.dp)
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        if (selectedCategory == null) {
            Text("Categories", fontSize = 28.sp, fontWeight = FontWeight.Bold, color = DarkOliveText)
            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text("Search your categories...", color = Color.Gray) },
                leadingIcon = { Icon(Icons.Default.Search, null, tint = GreenPrimary) },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White,
                    unfocusedContainerColor = Color.White,
                    focusedBorderColor = GreenPrimary
                )
            )

            Spacer(modifier = Modifier.height(24.dp))

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                StatCard(label = "TOTAL TASKS", count = allTasks.size.toString(), modifier = Modifier.weight(1f))
                StatCard(label = "COMPLETED", count = allTasks.count { it.isCompleted }.toString(), modifier = Modifier.weight(1f), isHighlighted = true)
            }

            Spacer(modifier = Modifier.height(24.dp))

            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                contentPadding = PaddingValues(bottom = 100.dp)
            ) {
                categoriesMap.forEach { (name, tasks) ->
                    if (name.contains(searchQuery, ignoreCase = true)) {
                        item {
                            CategoryCard(
                                name = name,
                                taskCount = tasks.size,
                                icon = getIconForCategory(name),
                                onClick = { selectedCategory = name }
                            )
                        }
                    }
                }
            }
        } else {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = { selectedCategory = null }) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                }
                Text(text = selectedCategory!!, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = DarkOliveText)
            }

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Terdekat", "Terlama", "Prioritas", "Selesai", "Belum Selesai").forEach { label ->
                    FilterChip(
                        selected = sortOrder == label,
                        onClick = { sortOrder = label },
                        label = { Text(label, fontSize = 12.sp) }
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            val categoryTasks = allTasks.filter {
                it.description.split(" • ").getOrNull(1)?.trim() == selectedCategory
            }

            val displayedTasks = when (sortOrder) {
                "Terdekat" -> categoryTasks.sortedBy { parseToDateTime(it.description) }
                "Terlama" -> categoryTasks.sortedByDescending { parseToDateTime(it.description) }
                "Prioritas" -> categoryTasks.sortedBy { task ->
                    val p = task.description.split(" • ").getOrNull(2)?.trim() ?: "Low"
                    when(p) { "High" -> 0; "Medium" -> 1; else -> 2 }
                }
                "Selesai" -> categoryTasks.filter { it.isCompleted }
                "Belum Selesai" -> categoryTasks.filter { !it.isCompleted }
                else -> categoryTasks
            }

            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 100.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                if (displayedTasks.isEmpty()) {
                    item {
                        Box(modifier = Modifier.fillParentMaxSize(), contentAlignment = Alignment.Center) {
                            Text("No tasks found", color = Color.Gray)
                        }
                    }
                } else {
                    items(displayedTasks) { task ->
                        TaskItemCard(
                            task = task,
                            onStatusClick = {
                                dbHelper.updateTaskStatus(task.id, !task.isCompleted)
                                refresh()
                            },
                            onDeleteClick = {
                                dbHelper.deleteTask(task.id)
                                refresh()
                                Toast.makeText(context, "Task deleted", Toast.LENGTH_SHORT).show()
                            },
                            onCardClick = { selectedTaskForDetail = task }
                        )
                    }
                }
            }
        }
    }

    selectedTaskForDetail?.let { task ->
        TaskDetailDialog(task = task, onDismiss = { selectedTaskForDetail = null })
    }
}

@Composable
fun CategoryCard(name: String, taskCount: Int, icon: ImageVector, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(140.dp)
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp).fillMaxSize(),
            verticalArrangement = Arrangement.Center
        ) {
            Box(
                modifier = Modifier.size(40.dp).background(GreenPrimary.copy(alpha = 0.1f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, null, tint = GreenPrimary, modifier = Modifier.size(20.dp))
            }
            Spacer(modifier = Modifier.height(12.dp))
            Text(name, fontWeight = FontWeight.Bold, color = DarkOliveText, fontSize = 16.sp)
            Text("$taskCount tasks", color = Color.Gray, fontSize = 12.sp)
        }
    }
}

@Composable
fun StatCard(label: String, count: String, modifier: Modifier, isHighlighted: Boolean = false) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Text(label, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = if (isHighlighted) GreenPrimary else Color.Gray)
            Text(count, fontSize = 24.sp, fontWeight = FontWeight.Bold, color = DarkOliveText)
        }
    }
}

fun getIconForCategory(name: String): ImageVector {
    return when (name.lowercase()) {
        "work" -> Icons.Default.Work
        "personal" -> Icons.Default.Person
        "shopping" -> Icons.Default.ShoppingCart
        "health" -> Icons.Default.Favorite
        "fitness" -> Icons.Default.FitnessCenter
        "ideas" -> Icons.Default.Lightbulb
        else -> Icons.Default.Folder
    }
}