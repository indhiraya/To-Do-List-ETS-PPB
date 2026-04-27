package com.todolist.ticktask.feature.home

import android.widget.Toast
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.todolist.ticktask.DatabaseHelper
import com.todolist.ticktask.R
import com.todolist.ticktask.model.Task
import com.todolist.ticktask.ui.theme.*
import java.util.Calendar

@Composable
fun HomeScreen(username: String = "User", onLogout: () -> Unit) {
    val context = LocalContext.current
    val dbHelper = remember { DatabaseHelper(context) }
    var taskList by remember { mutableStateOf(dbHelper.getAllTasks(username)) }
    var selectedTab by remember { mutableIntStateOf(0) }
    var showAddDialog by remember { mutableStateOf(false) }
    var selectedTaskForDetail by remember { mutableStateOf<Task?>(null) }

    fun refreshTasks() {
        taskList = dbHelper.getAllTasks(username)
    }

    Scaffold(
        bottomBar = {
            AnimatedBottomBar(
                selectedIndex = selectedTab,
                onItemSelected = { selectedTab = it },
                onAddClick = { showAddDialog = true }
            )
        },
        containerColor = CreamBackground
    ) { paddingValues ->
        Box(modifier = Modifier.padding(paddingValues)) {
            val onStatusChange: (Task) -> Unit = { task ->
                dbHelper.updateTaskStatus(task.id, !task.isCompleted)
                refreshTasks()
            }

            val onDelete: (Task) -> Unit = { task ->
                dbHelper.deleteTask(task.id)
                refreshTasks()
                Toast.makeText(context, "Task deleted", Toast.LENGTH_SHORT).show()
            }
            when (selectedTab) {
                0 -> HomeContent(
                    username = username,
                    taskList = taskList,
                    onTaskStatusChange = { task ->
                        dbHelper.updateTaskStatus(task.id, !task.isCompleted)
                        refreshTasks()
                    },
                    onDeleteTask = { task ->
                        dbHelper.deleteTask(task.id)
                        refreshTasks()
                        Toast.makeText(context, "Task deleted", Toast.LENGTH_SHORT).show()
                    },
                    onTaskClick = { selectedTaskForDetail = it }
                )
                1 -> CalendarScreen(
                    username = username,
                    onTasksChanged = { refreshTasks() }
                )
                3 -> CategoriesScreen(
                username = username,
                onTasksChanged = { refreshTasks() }
            )
                4 -> ProfileScreen(username, onLogout = onLogout)
                else -> HomeContent(
                    username = username,
                    taskList = taskList,
                    onTaskStatusChange = onStatusChange,
                    onDeleteTask = onDelete,
                    onTaskClick = { selectedTaskForDetail = it }
                )
            }
        }
    }

    selectedTaskForDetail?.let { task ->
        TaskDetailDialog(
            task = task,
            onDismiss = { selectedTaskForDetail = null }
        )
    }

    if (showAddDialog) {
        AddTaskDialog(
            onDismiss = { showAddDialog = false },
            onSave = { title, desc ->
                dbHelper.addTask(Task(title = title, description = desc), username)
                taskList = dbHelper.getAllTasks(username)
                refreshTasks()
                showAddDialog = false
            }
        )
    }
}

@Composable
fun HomeContent(username: String, taskList: List<Task>, onTaskStatusChange: (Task) -> Unit, onDeleteTask: (Task) -> Unit, onTaskClick: (Task) -> Unit) {
    val totalTasks = taskList.size
    val completedTasks = taskList.count { it.isCompleted }
    val progressFraction = if (totalTasks > 0) completedTasks.toFloat() / totalTasks else 0f
    val greeting = when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
        in 0..11 -> "Good morning"
        in 12..15 -> "Good afternoon"
        else -> "Good evening"
    }
    var sortOrder by remember { mutableStateOf("Terdekat") }
    var expanded by remember { mutableStateOf(false) }

    fun parseToDateTime(description: String): java.time.LocalDateTime {
        return try {
            val parts = description.split(" • ")
            val dateStr = parts.getOrNull(0)?.trim() ?: ""
            val timeStr = parts.getOrNull(3)?.trim() ?: "00:00"
            val dateFormatter = if (dateStr.contains("/")) {
                java.time.format.DateTimeFormatter.ofPattern("MM/dd/yyyy")
            } else {
                java.time.format.DateTimeFormatter.ofPattern("MMddyyyy")
            }
            val date = java.time.LocalDate.parse(dateStr, dateFormatter)
            val time = java.time.LocalTime.parse(timeStr, java.time.format.DateTimeFormatter.ofPattern("HH:mm"))
            java.time.LocalDateTime.of(date, time)
        } catch (e: Exception) {
            java.time.LocalDateTime.MAX
        }
    }

    val displayedTasks = when (sortOrder) {
        "Terdekat" -> taskList.sortedBy { parseToDateTime(it.description) }
        "Terlama" -> taskList.sortedByDescending { parseToDateTime(it.description) }
        "Prioritas" -> taskList.sortedBy { task ->
            val p = task.description.split(" • ").getOrNull(2)?.trim() ?: "Low"
            when(p) { "High" -> 0; "Medium" -> 1; else -> 2 }
        }
        "Selesai" -> taskList.filter { it.isCompleted }
        "Belum Selesai" -> taskList.filter { !it.isCompleted }
        else -> taskList
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        item {
            Spacer(modifier = Modifier.height(16.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Image(painter = painterResource(id = R.drawable.logo), contentDescription = "Logo", modifier = Modifier.size(24.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("TickTask", fontWeight = FontWeight.Bold, color = DarkOliveText)
            }
        }

        item {
            Column {
                Text(text = "$greeting, $username!", fontSize = if (username.length > 10) 22.sp else 28.sp, fontWeight = FontWeight.Bold, color = DarkOliveText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(text = "Ready to conquer your day?", fontSize = 14.sp, color = Color.Gray)
            }
        }

        item {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color.White),
                shape = RoundedCornerShape(16.dp),
                elevation = CardDefaults.cardElevation(2.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Daily Progress", color = GreenPrimary, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("$completedTasks of $totalTasks tasks completed", color = DarkOliveText, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                        Spacer(modifier = Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { progressFraction },
                            modifier = Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(4.dp)),
                            color = GreenPrimary,
                            trackColor = CreamBackground
                        )
                    }
                    Spacer(modifier = Modifier.width(16.dp))
                    Box(contentAlignment = Alignment.Center) {
                        CircularProgressIndicator(
                            progress = { progressFraction },
                            modifier = Modifier.size(50.dp),
                            color = GreenPrimary,
                            trackColor = CreamBackground,
                            strokeWidth = 5.dp
                        )
                        Text("${(progressFraction * 100).toInt()}%", fontSize = 12.sp, fontWeight = FontWeight.Bold, color = DarkOliveText)
                    }
                }
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
                Text("Today's Tasks", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = DarkOliveText)
                Box {
                    Row(
                        modifier = Modifier.clickable { expanded = true },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(text = sortOrder, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = GreenPrimary)
                        Icon(Icons.Default.FilterList, contentDescription = null, tint = GreenPrimary, modifier = Modifier.size(16.dp))
                    }

                    DropdownMenu(
                        expanded = expanded,
                        onDismissRequest = { expanded = false },
                        modifier = Modifier.background(Color.White)
                    ) {
                        listOf("Terdekat", "Terlama", "Prioritas", "Selesai", "Belum Selesai").forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option, fontSize = 14.sp) },
                                onClick = {
                                    sortOrder = option
                                    expanded = false
                                }
                            )
                        }
                    }
                }
            }
        }

        if (displayedTasks.isEmpty()) {
            item {
                val emptyMessage = if (taskList.isEmpty())
                    "No tasks yet. Tap Add Task to start!"
                else
                    "No tasks match the filter '$sortOrder'."

                Text(
                    text = emptyMessage,
                    color = Color.Gray,
                    modifier = Modifier.padding(top = 20.dp)
                )
            }
        } else {
            items(displayedTasks) { task ->
                TaskItemCard(
                    task = task,
                    onStatusClick = { onTaskStatusChange(task) },
                    onDeleteClick = { onDeleteTask(task) },
                    onCardClick = { onTaskClick(task) }
                )
            }
        }

        item { Spacer(modifier = Modifier.height(32.dp)) }
    }
}

@Composable
fun AnimatedBottomBar(
    selectedIndex: Int,
    onItemSelected: (Int) -> Unit,
    onAddClick: () -> Unit
) {
    val navItems = listOf(
        Triple("Home", Icons.Default.Home, 0),
        Triple("Calendar", Icons.Default.CalendarToday, 1),
        Triple("Add Task", Icons.Default.Add, 2),
        Triple("Categories", Icons.Default.Category, 3),
        Triple("Profile", Icons.Default.Person, 4)
    )

    Box(
        modifier = Modifier.fillMaxWidth().height(100.dp),
        contentAlignment = Alignment.BottomCenter
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(80.dp)
                .background(Color.White, RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
        )

        Row(
            modifier = Modifier.fillMaxWidth().height(80.dp),
            horizontalArrangement = Arrangement.SpaceAround,
            verticalAlignment = Alignment.CenterVertically
        ) {
            navItems.forEach { item ->
                val isSelected = selectedIndex == item.third
                val isAddButton = item.third == 2
                val offsetBy by animateDpAsState(targetValue = if (isSelected) (-30).dp else 0.dp, label = "")

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .offset(y = offsetBy)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null
                        ) {
                            onItemSelected(item.third)
                            if (isAddButton) onAddClick()
                        }
                ) {
                    if (isSelected) {
                        Box(
                            modifier = Modifier
                                .size(60.dp)
                                .background(CreamBackground, CircleShape)
                                .padding(4.dp)
                                .background(GreenPrimary, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(imageVector = item.second, contentDescription = null, tint = Color.White, modifier = Modifier.size(28.dp))
                        }
                    } else {
                        Icon(
                            imageVector = item.second,
                            contentDescription = null,
                            tint = if (isAddButton) GreenPrimary else Color.Gray,
                            modifier = Modifier.size(if (isAddButton) 32.dp else 24.dp)
                        )
                        Text(
                            text = item.first,
                            fontSize = 10.sp,
                            color = if (isAddButton) GreenPrimary else Color.Gray,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TaskItemCard(task: Task, onStatusClick: () -> Unit, onDeleteClick: () -> Unit, onCardClick: () -> Unit) {
    val backgroundColor = if (task.isCompleted) Color(0xFFF0F0F0) else Color.White
    val contentAlpha = if (task.isCompleted) 0.6f else 1f
    val textDecoration = if (task.isCompleted) TextDecoration.LineThrough else TextDecoration.None
    val mainTextColor = if (task.isCompleted) Color.DarkGray else DarkOliveText
    val parts = task.description.split(" • ")
    val dateStr = parts.getOrNull(0) ?: ""
    val category = parts.getOrNull(1) ?: "General"
    val priority = parts.getOrNull(2) ?: "Medium"
    val time = parts.getOrNull(3) ?: "--:--"
    val priorityColor = when (priority.trim()) {
        "High" -> Color(0xFFFFE5E5)
        "Medium" -> Color(0xFFFFF4E5)
        "Low" -> Color(0xFFE5F9E5)
        else -> CreamBackground
    }
    val priorityTextColor = when (priority.trim()) {
        "High" -> Color.Red
        "Medium" -> Color(0xFFFFA500)
        "Low" -> GreenPrimary
        else -> Color.Gray
    }

    Card(
        colors = CardDefaults.cardColors(containerColor = backgroundColor),
        elevation = CardDefaults.cardElevation(if (task.isCompleted) 0.dp else 2.dp),
        shape = RoundedCornerShape(16.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onCardClick() }
    ) {
        Row(
            modifier = Modifier
                .padding(16.dp)
                .graphicsLayer(alpha = contentAlpha),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = if (task.isCompleted) Icons.Default.CheckCircle else Icons.Outlined.RadioButtonUnchecked,
                contentDescription = null,
                tint = if (task.isCompleted) GreenPrimary else Color.Gray,
                modifier = Modifier
                    .size(28.dp)
                    .clickable { onStatusClick() }
            )

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = task.title,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    color = mainTextColor,
                    textDecoration = textDecoration
                )

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(CreamBackground)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(text = category, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = DarkOliveText)
                    }

                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(6.dp))
                            .background(if (task.isCompleted) Color.Transparent else priorityColor)
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(text = priority, fontSize = 10.sp, fontWeight = FontWeight.ExtraBold, color = priorityTextColor)
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.CalendarToday, null, tint = Color.Gray, modifier = Modifier.size(12.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = dateStr, fontSize = 10.sp, color = Color.Gray)
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Schedule, null, tint = Color.Gray, modifier = Modifier.size(12.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(text = time, fontSize = 10.sp, color = Color.Gray)
                    }
                }
            }

            IconButton(onClick = onDeleteClick) {
                Icon(Icons.Default.DeleteOutline, "Delete", tint = Color.Red.copy(alpha = 0.6f))
            }
        }
    }
}

@Composable
fun AddTaskDialog(onDismiss: () -> Unit, onSave: (String, String) -> Unit) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var date by remember { mutableStateOf("") }
    var time by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Work") }

    var selectedPriority by remember { mutableIntStateOf(1) }
    val context = LocalContext.current
    var imageUri by remember { mutableStateOf<android.net.Uri?>(null) }

    val galleryLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.GetContent()
    ) { uri -> imageUri = uri }

    val cameraLauncher = androidx.activity.compose.rememberLauncherForActivityResult(
        contract = androidx.activity.result.contract.ActivityResultContracts.TakePicturePreview()
    ) { bitmap ->
        if (bitmap != null) {
            Toast.makeText(context, "Photo captured!", Toast.LENGTH_SHORT).show()
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Color.White,
        shape = RoundedCornerShape(28.dp),
        title = {
            Column {
                Text("Add New Task", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = DarkOliveText)
                Text("Capture your thoughts and stay productive.", fontSize = 12.sp, color = Color.Gray)
            }
        },
        text = {
            LazyColumn(modifier = Modifier.fillMaxWidth()) {
                item {
                    Text("Task Title", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = DarkOliveText)
                    OutlinedTextField(
                        value = title, onValueChange = { title = it },
                        placeholder = { Text("What needs to be done?", color = Color.LightGray) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = GreenPrimary)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text("Description", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = DarkOliveText)
                    OutlinedTextField(
                        value = description, onValueChange = { description = it },
                        placeholder = { Text("Add more details...", color = Color.LightGray) },
                        modifier = Modifier.fillMaxWidth().height(80.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = GreenPrimary)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Date", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = DarkOliveText)
                            OutlinedTextField(
                                value = date, onValueChange = { date = it },
                                placeholder = { Text("mm/dd/yyyy", fontSize = 11.sp) },
                                leadingIcon = { Icon(Icons.Default.CalendarMonth, null, tint = GreenPrimary, modifier = Modifier.size(18.dp)) },
                                shape = RoundedCornerShape(12.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Time", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = DarkOliveText)
                            OutlinedTextField(
                                value = time, onValueChange = { time = it },
                                placeholder = { Text("-- : --", fontSize = 11.sp) },
                                leadingIcon = { Icon(Icons.Default.AccessTime, null, tint = GreenPrimary, modifier = Modifier.size(18.dp)) },
                                shape = RoundedCornerShape(12.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text("Category", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = DarkOliveText)
                    OutlinedTextField(
                        value = category, onValueChange = { category = it },
                        placeholder = { Text("Work, Personal, Health...", color = Color.LightGray) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        leadingIcon = { Icon(Icons.Default.Category, null, tint = GreenPrimary, modifier = Modifier.size(18.dp)) },
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = GreenPrimary)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Text("Priority", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = DarkOliveText)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf("Low", "Medium", "High").forEachIndexed { index, label ->
                            val isSelected = selectedPriority == index
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(40.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) GreenPrimary.copy(alpha = 0.1f) else Color.Transparent)
                                    .border(1.dp, if (isSelected) GreenPrimary else Color.LightGray, RoundedCornerShape(8.dp))
                                    .clickable { selectedPriority = index },
                                contentAlignment = Alignment.Center
                            ) {
                                Text(label, color = if (isSelected) GreenPrimary else Color.Gray, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Text("Attachments", fontSize = 13.sp, fontWeight = FontWeight.Bold, color = DarkOliveText)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { galleryLauncher.launch("image/*") },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.Default.Image, null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Gallery", fontSize = 11.sp)
                        }
                        OutlinedButton(
                            onClick = { cameraLauncher.launch(null) },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(8.dp)
                        ) {
                            Icon(Icons.Default.PhotoCamera, null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Camera", fontSize = 11.sp)
                        }
                    }

                    imageUri?.let {
                        Text("Image selected!", color = GreenPrimary, fontSize = 11.sp, modifier = Modifier.padding(top = 4.dp))
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (title.isNotBlank() && date.isNotBlank()) {
                        val priorityLabel = when(selectedPriority) {
                            0 -> "Low"
                            2 -> "High"
                            else -> "Medium"
                        }
                        val fullDescription = "$date • $category • $priorityLabel • $time"
                        onSave(title, fullDescription)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = GreenPrimary),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.fillMaxWidth().height(50.dp)
            ) {
                Icon(Icons.Default.Check, null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Save Task", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) {
                Text("Cancel", color = Color.Gray)
            }
        }
    )
}