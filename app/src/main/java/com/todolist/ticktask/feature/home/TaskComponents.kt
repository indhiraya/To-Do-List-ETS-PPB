package com.todolist.ticktask.feature.home

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PendingActions
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.todolist.ticktask.model.Task
import com.todolist.ticktask.ui.theme.*

@Composable
fun TaskDetailDialog(task: Task, onDismiss: () -> Unit) {
    val parts = task.description.split(" • ")
    val date = parts.getOrNull(0) ?: "-"
    val category = parts.getOrNull(1) ?: "-"
    val priority = parts.getOrNull(2) ?: "-"
    val time = parts.getOrNull(3) ?: "-"

    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Close", color = GreenPrimary, fontWeight = FontWeight.Bold)
            }
        },
        shape = RoundedCornerShape(24.dp),
        containerColor = Color.White,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (task.isCompleted) Icons.Default.CheckCircle else Icons.Default.PendingActions,
                    contentDescription = null,
                    tint = if (task.isCompleted) GreenPrimary else Color.Gray,
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Text(text = "Task Detail", fontSize = 20.sp, fontWeight = FontWeight.Bold)
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                DetailRow(label = "Title", value = task.title, isBold = true)
                DetailRow(
                    label = "Status",
                    value = if (task.isCompleted) "Completed" else "In Progress",
                    valueColor = if (task.isCompleted) GreenPrimary else Color.Red
                )

                HorizontalDivider(color = CreamBackground)

                DetailRow(label = "Category", value = category)
                DetailRow(label = "Priority", value = priority)
                DetailRow(label = "Date", value = date)
                DetailRow(label = "Time", value = time)

                Spacer(modifier = Modifier.height(8.dp))
                Text("Notes:", fontSize = 12.sp, color = Color.Gray)
                Text(
                    text = "No additional notes.",
                    fontSize = 14.sp,
                    color = DarkOliveText
                )
            }
        }
    )
}

@Composable
fun DetailRow(label: String, value: String, isBold: Boolean = false, valueColor: Color = DarkOliveText) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(text = label, fontSize = 14.sp, color = Color.Gray)
        Text(
            text = value,
            fontSize = 14.sp,
            fontWeight = if (isBold) FontWeight.Bold else FontWeight.Medium,
            color = valueColor
        )
    }
}