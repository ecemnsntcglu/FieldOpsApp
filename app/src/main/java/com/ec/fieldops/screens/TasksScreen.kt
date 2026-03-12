package com.ec.fieldops.screens

import android.util.Log
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.ec.fieldops.data.converters.toFormattedDate
import com.ec.fieldops.data.enums.TaskState
import com.ec.fieldops.data.entities.Task
import com.ec.fieldops.data.enums.TaskStatus
import com.ec.fieldops.ui.theme.darkGreen
import com.ec.fieldops.ui.theme.deepSpaceBlue
import com.ec.fieldops.viewmodel.TaskViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TasksScreen(navController: NavController, viewModel: TaskViewModel = hiltViewModel()) {
    val uiState by viewModel.uiState.collectAsState()
    var isSearchActive by remember { mutableStateOf(false) }
    var searchText by remember { mutableStateOf("") }
    var selectedFilter by remember { mutableStateOf("Tümü") }
    val currentDate = remember {
        SimpleDateFormat("dd MMM yyyy", Locale("tr")).format(Date())
    }
    var isAscending by remember { mutableStateOf(true) }
    var cachedTodayCount by remember { mutableIntStateOf(0) }

    LaunchedEffect(uiState) {
        if (uiState is TaskState.Success && selectedFilter == "Tümü") {
            val allTasks = (uiState as TaskState.Success).tasks
            val todayStr = SimpleDateFormat("dd MMM yyyy", Locale("tr")).format(Date())
            cachedTodayCount = allTasks.count { it.dueAt.toFormattedDate() == todayStr }
        }
    }

    val filters = listOf("Tümü", "Bugün", "Yaklaşan", "Bitenler")

    Column(modifier = Modifier.fillMaxSize().background(Color(0xFFFBFBFF))) {
        // ust kiism
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(darkGreen, RoundedCornerShape(bottomStart = 32.dp, bottomEnd = 32.dp))
                .padding(bottom = 24.dp)
        ) {
            Column(modifier = Modifier.padding(top = 16.dp, start = 24.dp, end = 24.dp)) {
                Text(currentDate, color = Color.White.copy(alpha = 0.8f))
                Spacer(modifier = Modifier.height(12.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("Bugün", color = Color.White, fontSize = 28.sp, fontWeight = FontWeight.Bold)
                        Text("$cachedTodayCount Görev", color = Color.White.copy(alpha = 0.9f))
                    }
                    Button(
                        onClick = { navController.navigate("create_task") },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text("Yeni Görev", color = deepSpaceBlue, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // sekmeler
        LazyRow(
            modifier = Modifier.padding(vertical = 20.dp),
            contentPadding = PaddingValues(horizontal = 24.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(filters) { filter ->
                FilterChip(
                    selected = selectedFilter == filter,
                    onClick = {
                        selectedFilter = filter
                        when(filter) {
                            "Tümü" -> viewModel.getTasks()
                            "Bugün" -> viewModel.getTaskForToday()
                            "Yaklaşan" -> viewModel.getProcessingTasks()
                            "Bitenler" -> viewModel.getDoneTask()
                        }
                    },
                    label = { Text(filter) },
                    shape = RoundedCornerShape(12.dp),
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = deepSpaceBlue,
                        selectedLabelColor = Color.White
                    )
                )
            }
        }

        // tasklar ve arama
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 24.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = { isAscending = !isAscending }) {
                Icon(
                    modifier = Modifier.size(24.dp),
                    painter = painterResource(id = com.ec.fieldops.R.drawable.filterlisticon),
                    contentDescription = "Sırala",
                    tint = if (isAscending) darkGreen else Color.Gray
                )
            }
            Text("Görevlerim", fontSize = 20.sp, fontWeight = FontWeight.Bold)
            IconButton(onClick = { isSearchActive = !isSearchActive }) {
                Icon(Icons.Default.Search, contentDescription = "Ara", tint = Color.Gray)
            }
        }

        if (isSearchActive) {
            Box(modifier = Modifier.padding(horizontal = 24.dp, vertical = 8.dp)) {
                SearchField(searchText) {
                    searchText = it
                    viewModel.searchTasks(it)
                }
            }
        }

        //list
        Box(modifier = Modifier.weight(1f)) {
            when (val state = uiState) {
                is TaskState.Loading -> CircularProgressIndicator(Modifier.align(Alignment.Center), color = darkGreen)
                is TaskState.Success -> {
                    val sortedList = if (isAscending) {
                        state.tasks.sortedBy { it.priority }
                    } else {
                        state.tasks.sortedByDescending { it.priority }
                    }
                    TaskLazyList(sortedList, navController, viewModel)
                }
                is TaskState.Error -> Text("Hata: ${state.message}", Modifier.align(Alignment.Center))
                else -> Log.e("Unknown state", "${state.javaClass.simpleName}")
            }
        }
    }
}

@Composable
fun TaskLazyList(tasks: List<Task>, navController: NavController, viewModel: TaskViewModel) {
    if (tasks.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text("Henüz görev bulunmuyor.", color = Color.Gray)
        }
    } else {
        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 32.dp, start = 24.dp, end = 24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items(tasks) { task ->
                TaskItem(
                    task = task,
                    onClick = { navController.navigate("task_detail/${task.id}") },
                    onStatusChange = { viewModel.toggleTaskStatus(task) } // ViewModel artık burada tanımlı! ✅
                )
            }
        }
    }
}

@Composable
fun TaskItem(task: Task, onClick: () -> Unit, onStatusChange: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(modifier = Modifier.size(10.dp).background(task.priority.color, CircleShape))
            Column(modifier = Modifier.padding(start = 16.dp).weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = task.title,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp,
                        color = Color(0xFF2C3E50),
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = task.dueAt?.toFormattedDate() ?: "",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.Gray,
                        modifier = Modifier.padding(start = 8.dp)
                    )
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = task.description ?: "",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.Gray,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            // check durumunu burda degistirdjk
            val isCompleted = task.status == TaskStatus.DONE
            IconButton(onClick = { onStatusChange() }) {
                Icon(
                    imageVector = if (isCompleted) Icons.Default.CheckCircle else Icons.Default.Check,
                    contentDescription = null,
                    tint = if (isCompleted) darkGreen else Color.LightGray,
                    modifier = Modifier.size(28.dp)
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SearchField(query: String, onQueryChange: (String) -> Unit) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier.fillMaxWidth(),
        placeholder = { Text("Görevlerde ara...", fontSize = 14.sp) },
        shape = RoundedCornerShape(12.dp),
        singleLine = true,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = Color(0xFF9161F3),
            unfocusedBorderColor = Color.LightGray,
            focusedContainerColor = Color.White,
            unfocusedContainerColor = Color.White
        )
    )
}