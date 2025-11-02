package com.example.todolist.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.unit.dp
import com.example.todolist.data.TodoEntity
import com.example.todolist.model.Priority
import com.example.todolist.ui.TodoViewModel
import com.example.todolist.ui.components.TaskDialog
import com.example.todolist.ui.components.TodoRow

private enum class SortOption { NEWEST, OLDEST, AZ, ZA }
private enum class FilterOption { ALL, COMPLETED, ACTIVE }

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TodoScreen(
    vm: TodoViewModel,
    onSignOut: () -> Unit
) {
    val cs = MaterialTheme.colorScheme
    val items by vm.items.collectAsState()

    // gradient giống login
    val headerBrush = remember(cs.primary, cs.tertiary) {
        Brush.linearGradient(listOf(cs.primary.copy(.85f), cs.tertiary.copy(.85f)))
    }
    val overlayBrush = remember(cs.onPrimary) {
        Brush.linearGradient(listOf(cs.onPrimary.copy(.06f), cs.onPrimary.copy(.03f)))
    }

    // tìm kiếm + sắp xếp + lọc
    var query by remember { mutableStateOf("") }
    var sort by remember { mutableStateOf(SortOption.NEWEST) }
    var sortMenuExpanded by remember { mutableStateOf(false) }
    var filter by remember { mutableStateOf(FilterOption.ALL) }

    // dialog
    var showAddDialog by remember { mutableStateOf(false) }
    var editing by remember { mutableStateOf<TodoEntity?>(null) }

    // áp dụng search/sort/filter
    val displayList by remember(items, query, sort, filter) {
        derivedStateOf {
            val searched = if (query.isBlank()) items else
                items.filter { it.text.contains(query, ignoreCase = true) }

            val filtered = when (filter) {
                FilterOption.ALL       -> searched
                FilterOption.COMPLETED -> searched.filter { it.done }
                FilterOption.ACTIVE    -> searched.filter { !it.done }
            }

            when (sort) {
                SortOption.NEWEST -> filtered.sortedByDescending { it.createdAt }
                SortOption.OLDEST -> filtered.sortedBy { it.createdAt }
                SortOption.AZ     -> filtered.sortedBy { it.text.lowercase() }
                SortOption.ZA     -> filtered.sortedByDescending { it.text.lowercase() }
            }
        }
    }

    // NỀN
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(cs.surface)
    ) {
        WaveBackground(
            modifier = Modifier
                .fillMaxWidth()
                .height(220.dp),
            headerBrush = headerBrush,
            overlayBrush = overlayBrush,
            bg = cs.surface
        )

        Scaffold(
            containerColor = androidx.compose.ui.graphics.Color.Transparent,
            topBar = {
                CenterAlignedTopAppBar(
                    title = { Text("To-Do List") },
                    colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                        containerColor = cs.surface.copy(alpha = .40f)
                    ),
                    actions = {
                        IconButton(onClick = onSignOut) { Icon(Icons.Filled.Logout, contentDescription = "Đăng xuất") }
                    }
                )
            },
            floatingActionButton = {
                ExtendedFloatingActionButton(
                    onClick = { showAddDialog = true },
                    shape = CircleShape,
                    containerColor = cs.primary,
                    contentColor = cs.onPrimary,
                    text = { Text("Add") },
                    icon = { Icon(Icons.Default.Add, contentDescription = null) }
                )
            }
        ) { innerPadding ->
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // THẺ TÌM KIẾM + SẮP XẾP + LỌC
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 4.dp),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = cs.background)
                ) {
                    Column(
                        Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            OutlinedTextField(
                                value = query,
                                onValueChange = { query = it },
                                singleLine = true,
                                leadingIcon = { Icon(Icons.Default.Search, null) },
                                label = { Text("Tìm kiếm") },
                                shape = RoundedCornerShape(18.dp),
                                modifier = Modifier.weight(1f)
                            )
                            ExposedDropdownMenuBox(
                                expanded = sortMenuExpanded,
                                onExpandedChange = { sortMenuExpanded = !sortMenuExpanded }
                            ) {
                                OutlinedTextField(
                                    readOnly = true,
                                    value = when (sort) {
                                        SortOption.NEWEST -> "NEW"
                                        SortOption.OLDEST -> "LAST"
                                        SortOption.AZ -> "A → Z"
                                        SortOption.ZA -> "Z → A"
                                    },
                                    onValueChange = {},
                                    label = { Text("Sắp xếp") },
                                    modifier = Modifier
                                        .menuAnchor()
                                        .widthIn(min = 140.dp),
                                    shape = RoundedCornerShape(18.dp)
                                )
                                ExposedDropdownMenu(
                                    expanded = sortMenuExpanded,
                                    onDismissRequest = { sortMenuExpanded = false }
                                ) {
                                    DropdownMenuItem(text = { Text("NEW") }, onClick = {
                                        sort = SortOption.NEWEST; sortMenuExpanded = false
                                    })
                                    DropdownMenuItem(text = { Text("LAST") }, onClick = {
                                        sort = SortOption.OLDEST; sortMenuExpanded = false
                                    })
                                    DropdownMenuItem(text = { Text("A → Z") }, onClick = {
                                        sort = SortOption.AZ; sortMenuExpanded = false
                                    })
                                    DropdownMenuItem(text = { Text("Z → A") }, onClick = {
                                        sort = SortOption.ZA; sortMenuExpanded = false
                                    })
                                }
                            }
                        }

                        Row(
                            Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FilterChip(
                                selected = filter == FilterOption.ALL,
                                onClick = { filter = FilterOption.ALL },
                                label = { Text("All") }
                            )
                            FilterChip(
                                selected = filter == FilterOption.COMPLETED,
                                onClick = { filter = FilterOption.COMPLETED },
                                label = { Text("Completed") }
                            )
                            FilterChip(
                                selected = filter == FilterOption.ACTIVE,
                                onClick = { filter = FilterOption.ACTIVE },
                                label = { Text("Active") }
                            )
                        }
                    }
                }

                // DANH SÁCH
                Card(
                    modifier = Modifier.fillMaxSize(),
                    shape = RoundedCornerShape(24.dp),
                    colors = CardDefaults.cardColors(containerColor = cs.background)
                ) {
                    if (displayList.isEmpty()) {
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            contentAlignment = Alignment.Center
                        ) { Text("Không có việc nào phù hợp. Nhấn Add để thêm.") }
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(vertical = 10.dp, horizontal = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(displayList, key = { it.id }) { item ->
                                TodoRow(
                                    item = item,
                                    onComplete = { vm.toggleDone(item) },
                                    onUpdate = { editing = item },
                                    onDelete = { vm.delete(item) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    // Dialog THÊM
    if (showAddDialog) {
        com.example.todolist.ui.components.TaskDialog(
            title = "New Task",
            onDismiss = { showAddDialog = false },
            onConfirm = { t, d, p, s, e ->
                vm.add(t, d, p, s, e); showAddDialog = false
            }
        )
    }

    // Dialog SỬA
    editing?.let { cur ->
        com.example.todolist.ui.components.TaskDialog(
            title = "Edit Task",
            initial = cur,
            onDismiss = { editing = null },
            onConfirm = { t, d, p, s, e ->
                vm.update(cur.copy(text = t, description = d, priority = p, startDate = s, endDate = e))
                editing = null
            }
        )
    }
}

/* --------- decor nền giống login ---------- */
@Composable
private fun WaveBackground(
    modifier: Modifier,
    headerBrush: Brush,
    overlayBrush: Brush,
    bg: androidx.compose.ui.graphics.Color
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        drawRect(brush = headerBrush)

        val path = Path().apply {
            moveTo(0f, h * .55f)
            quadraticBezierTo(w * .25f, h * .35f, w * .50f, h * .45f)
            quadraticBezierTo(w * .80f, h * .60f, w, h * .35f)
            lineTo(w, 0f); lineTo(0f, 0f); close()
        }
        drawPath(path = path, color = bg, style = Fill)

        drawCircle(brush = overlayBrush, radius = h * .9f, center = Offset(w * .2f, h * .9f))
        drawCircle(brush = overlayBrush, radius = h * .7f, center = Offset(w * .9f, -h * .2f))
    }
}
