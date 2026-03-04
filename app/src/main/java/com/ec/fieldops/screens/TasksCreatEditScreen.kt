package com.ec.fieldops.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.ec.fieldops.data.enums.Priority
import com.ec.fieldops.data.enums.TaskState
import com.ec.fieldops.viewmodel.AddCreateTaskViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TasksCreateEditScreen(
    navController: NavController,
    viewModel: AddCreateTaskViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (viewModel.taskId == null) "Yeni Görev" else "Düzenle") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Geri")
                    }
                },
                actions = {
                    if (viewModel.taskId != null) {
                        IconButton(onClick = {
                            viewModel.deleteTask {
                                // e2ye doner
                                navController.popBackStack("tasks", inclusive = false)
                            }
                        }) {
                            Icon(Icons.Default.Delete, contentDescription = "Sil", tint = Color.Red)
                        }
                    }
                }
            )
        }
    ) { padding ->
        if (uiState is TaskState.Success) {
            Column(
                modifier = Modifier
                    .padding(padding)
                    .fillMaxSize()
                    .padding(16.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                OutlinedTextField(
                    value = viewModel.title,
                    onValueChange = { viewModel.title = it },
                    label = { Text("Başlık*") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = viewModel.description,
                    onValueChange = { viewModel.description = it },
                    label = { Text("Açıklama") },
                    modifier = Modifier.fillMaxWidth().height(100.dp)
                )

                Text("Öncelik", style = MaterialTheme.typography.titleMedium)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Priority.values().forEach { p ->
                        FilterChip(
                            selected = viewModel.priority == p,
                            onClick = { viewModel.priority = p },
                            label = { Text(p.name) }
                        )
                    }
                }

                Spacer(modifier = Modifier.weight(1f))

                Button(
                    onClick = {
                        viewModel.saveTask {
                            // e2ye doner
                            navController.popBackStack("tasks", inclusive = false)
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = viewModel.title.isNotBlank()
                ) {
                    Text("Kaydet")
                }
            }
        } else {
            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                CircularProgressIndicator()
            }
        }
    }
}