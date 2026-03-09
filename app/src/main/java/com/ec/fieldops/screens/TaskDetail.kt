package com.ec.fieldops.screens

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit // Kalem ikonu için
import com.ec.fieldops.R
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.ec.fieldops.data.enums.TaskState
import com.ec.fieldops.viewmodel.TaskDetailViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskDetailScreen(
    navController: NavController,
    viewModel: TaskDetailViewModel = hiltViewModel()
) {

    val uiState by viewModel.uiState.collectAsState()
    val checklistItems by viewModel.checklistItems.collectAsState()

    var newItemText by remember { mutableStateOf("") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Görev Detayı") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Geri")
                    }
                },
                actions = {
                    if (uiState is TaskState.SuccessDetail) {
                        val task = (uiState as TaskState.SuccessDetail).task
                        IconButton(onClick = {
                            navController.navigate("create_task?taskId=${task.id}")
                        }) {
                            Icon(Icons.Default.Edit, contentDescription = "Düzenle")
                        }
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(horizontal = 32.dp)
                .verticalScroll(rememberScrollState())
        ) {
            when (val state = uiState) {
                is TaskState.Loading -> {
                    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                        CircularProgressIndicator()
                    }
                }
                is TaskState.SuccessDetail -> {
                    val task = state.task

                    Spacer(modifier = Modifier.height(16.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = task.title,
                            style = MaterialTheme.typography.headlineMedium,
                            modifier = Modifier.weight(1f)
                        )

                        Surface(
                            modifier = Modifier.size(12.dp),
                            shape = CircleShape,
                            color = task.priority.color
                        ) {}
                    }

                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = task.description ?: "Açıklama bulunmuyor.",
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.Gray
                    )


                    HorizontalDivider(modifier = Modifier.padding(vertical = 24.dp), thickness = 0.5.dp)

                    // chechklist
                    checklistItems.forEach { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clickable { viewModel.toggleChecklistItem(item) },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                painter = painterResource(
                                    id = if (item.isDone) R.drawable.checked else R.drawable.unchecked
                                ),
                                contentDescription = null,
                                tint = if (item.isDone) MaterialTheme.colorScheme.primary else Color.Gray.copy(alpha = 0.4f),
                                modifier = Modifier.padding(start = 12.dp).size(24.dp)
                            )

                            Text(
                                text = item.text,
                                style = MaterialTheme.typography.bodyLarge,
                                textDecoration = if (item.isDone) TextDecoration.LineThrough else TextDecoration.None,
                                color = if (item.isDone) Color.Gray else Color.Unspecified,
                                modifier = Modifier.padding(start = 12.dp).weight(1f)
                            )

                            IconButton(onClick = { viewModel.deleteChecklistItem(item) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Sil", tint = Color.LightGray, modifier = Modifier.size(20.dp))
                            }
                        }
                    }

                    // yeni madde ekledik
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            painter = painterResource(id = R.drawable.unchecked),
                            contentDescription = null,
                            tint = Color.Gray.copy(alpha = 0.4f),
                            modifier = Modifier.padding(start = 12.dp).size(24.dp)
                        )

                        TextField(
                            value = newItemText,
                            onValueChange = { newItemText = it },
                            modifier = Modifier.weight(1f),
                            placeholder = { Text("Yeni Madde Ekle", color = Color.LightGray) },
                            colors = TextFieldDefaults.colors(
                                focusedContainerColor = Color.Transparent,
                                unfocusedContainerColor = Color.Transparent,
                                focusedIndicatorColor = Color.Transparent,
                                unfocusedIndicatorColor = Color.Transparent
                            ),
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                            keyboardActions = KeyboardActions(
                                onDone = {
                                    if (newItemText.isNotBlank()) {
                                        viewModel.addChecklistItem(newItemText)
                                        newItemText = ""
                                    }
                                }
                            )
                        )


                    }
                    Spacer(modifier = Modifier.weight(1f))
                    Row(modifier = Modifier.padding(top = 22.dp).fillMaxWidth(),horizontalArrangement = Arrangement.spacedBy(8.dp))
                    {
                        Button(onClick = {viewModel.allCheck()}, modifier = Modifier.weight(1f))
                        {
                            Text("Tümünü İşaretle")
                        }

                        Button(onClick = {viewModel.clearCheck()}, modifier = Modifier.weight(1f))
                        {
                            Text("Temizle")
                        }
                    }
                }

                is TaskState.Error -> {
                    Text(text = "Hata: ${state.message}", color = MaterialTheme.colorScheme.error)
                }
                else -> {}
            }
        }
    }
}
