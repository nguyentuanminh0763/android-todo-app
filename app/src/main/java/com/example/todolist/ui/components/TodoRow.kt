package com.example.todolist.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import com.example.todolist.data.TodoEntity
import com.example.todolist.model.Priority
import java.time.format.DateTimeFormatter

@Composable
fun TodoRow(
    item: TodoEntity,
    onComplete: (TodoEntity) -> Unit,
    onUpdate: (TodoEntity) -> Unit,
    onDelete: (TodoEntity) -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val fmt = remember { DateTimeFormatter.ofPattern("yyyy-MM-dd") }
    var confirm by remember { mutableStateOf(false) }

    ElevatedCard(modifier = Modifier.fillMaxWidth()) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp)
        ) {
            Row(
                Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = item.text,
                    color = if (item.done) cs.outline else cs.onSurface,
                    textDecoration = if (item.done) TextDecoration.LineThrough else TextDecoration.None,
                    style = MaterialTheme.typography.titleMedium,
                    modifier = Modifier.weight(1f).padding(end = 8.dp)
                )

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {

                    // ✅ COMPLETE = GREEN
                    Button(
                        onClick = { onComplete(item) },
                        contentPadding = PaddingValues(6.dp),
                        modifier = Modifier.size(40.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF2E7D32), // Green 700
                            contentColor = Color.White
                        ),
                        shape = CircleShape
                    ) { Icon(Icons.Filled.Check, contentDescription = "Complete") }

                    // ✅ EDIT = AMBER/YELLOW
                    Button(
                        onClick = { onUpdate(item) },
                        contentPadding = PaddingValues(6.dp),
                        modifier = Modifier.size(40.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFFFB300), // Amber 600
                            contentColor = Color.Black
                        ),
                        shape = CircleShape
                    ) { Icon(Icons.Filled.Edit, contentDescription = "Edit") }

                    // ✅ DELETE = RED
                    Button(
                        onClick = { confirm = true },
                        contentPadding = PaddingValues(6.dp),
                        modifier = Modifier.size(40.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFD32F2F), // Red 700
                            contentColor = Color.White
                        ),
                        shape = CircleShape
                    ) { Icon(Icons.Filled.Delete, contentDescription = "Delete") }
                }
            }

            if (item.description.isNotBlank()) {
                Spacer(Modifier.height(4.dp))
                Text(item.description, style = MaterialTheme.typography.bodySmall, color = cs.onSurfaceVariant)
            }

            Spacer(Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                PriorityChip(item.priority)
                item.startDate?.let { AssistChip(onClick = {}, label = { Text("Start: ${fmt.format(it)}") }) }
                item.endDate?.let { AssistChip(onClick = {}, label = { Text("End: ${fmt.format(it)}") }) }
            }
        }
    }

    if (confirm) {
        AlertDialog(
            onDismissRequest = { confirm = false },
            title = { Text("Xoá công việc?") },
            text = { Text("Bạn chắc chắn muốn xoá \"${item.text}\"?") },
            confirmButton = { Button(onClick = { onDelete(item); confirm = false }) { Text("Xoá") } },
            dismissButton = { OutlinedButton(onClick = { confirm = false }) { Text("Huỷ") } }
        )
    }
}

@Composable
private fun PriorityChip(p: Priority) {
    // tone sáng cho nền + màu chữ đậm
    val (bg, fg, label) = when (p) {
        Priority.LOW -> Triple(Color(0xFFE8F5E9), Color(0xFF2E7D32), "Low")         // xanh lá nhạt + chữ xanh đậm
        Priority.MEDIUM -> Triple(Color(0xFFFFF8E1), Color(0xFFF57C00), "Medium")   // vàng nhạt + chữ vàng đậm
        Priority.HIGH -> Triple(Color(0xFFFFEBEE), Color(0xFFC62828), "High")       // đỏ nhạt + chữ đỏ đậm
    }
    Surface(
        color = bg,
        contentColor = fg,
        shape = CircleShape,
        tonalElevation = 0.dp,
        shadowElevation = 0.dp
    ) {
        Text(
            text = label,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
            style = MaterialTheme.typography.labelMedium
        )
    }
}

