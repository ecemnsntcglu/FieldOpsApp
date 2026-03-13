package com.ec.fieldops.screens

import android.util.Log
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.LocationOn
import com.ec.fieldops.R
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.ec.fieldops.data.enums.TaskState
import com.ec.fieldops.data.enums.TaskStatus
import com.ec.fieldops.data.enums.VisitType
import com.ec.fieldops.data.entities.TaskMedia
import com.ec.fieldops.viewmodel.TaskDetailViewModel
import java.text.SimpleDateFormat
import androidx.compose.runtime.collectAsState
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TaskDetailScreen(
    navController: NavController,
    viewModel: TaskDetailViewModel = hiltViewModel()
) {

    val uiState by viewModel.uiState.collectAsState()
    val checklistItems by viewModel.checklistItems.collectAsState()
    val visitLogs by viewModel.visitLogs.collectAsState(initial = emptyList())
    val taskMediaList by viewModel.taskMedia.collectAsState(initial = emptyList<TaskMedia>())

    val context = LocalContext.current

    var userLat by remember { mutableStateOf<Double?>(null) }
    var userLng by remember { mutableStateOf<Double?>(null) }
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
                        IconButton(onClick = { navController.navigate("create_task?taskId=${task.id}") }) {
                            Icon(Icons.Default.Edit, contentDescription = "Düzenle")
                        }
                    }
                }
            )
        },


        bottomBar = {
            if (uiState is TaskState.SuccessDetail) {
                val task = (uiState as TaskState.SuccessDetail).task

                val lastLog = visitLogs.lastOrNull()

                BottomAppBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                    tonalElevation = 12.dp,
                    modifier = Modifier.height(90.dp)
                ) {
                    Button(
                        onClick = {
                            viewModel.getCurrentLocation(context) { lat, lng ->
                                userLat = lat
                                userLng = lng
                                viewModel.performVisitAction(task, lat, lng)
                            }
                        },
                        modifier = Modifier.fillMaxWidth().padding(16.dp).height(56.dp),
                        enabled = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (lastLog == null || lastLog.type == VisitType.CHECKOUT) Color(0xFF4CAF50) else Color(0xFF2196F3)
                        )
                    ) {
                        val buttonText = if (lastLog == null || lastLog.type == VisitType.CHECKOUT) {
                            "Göreve Başla (Check-in)"
                        } else {
                            "Görevi Bitir (Check-out)"
                        }
                        Text(buttonText, fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.White)
                    }
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(horizontal = 24.dp)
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

                    // harita kismi
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                            .padding(vertical = 12.dp),
                        shape = RoundedCornerShape(16.dp),
                        elevation = CardDefaults.cardElevation(4.dp)
                    ) {
                        LocationPermissionWrapper {
                            MapScreen(
                                modifier = Modifier.fillMaxSize(),
                                taskLat = task.locationLat ?: 39.889,
                                taskLng = task.locationLng ?: 32.751,
                                userLat = userLat,
                                userLng = userLng
                            )
                        }
                    }

                    // fotograf varsa
                    if (taskMediaList.isNotEmpty()) {
                        Text("Görev Fotoğrafı", fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 8.dp))
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp)
                                .padding(vertical = 8.dp),
                            shape = RoundedCornerShape(16.dp),
                            elevation = CardDefaults.cardElevation(4.dp)
                        ) {
                            AsyncImage(
                                // 💡 DÜZELTME 2: (taskMediaList.first() as TaskMedia).uri diyerek açıkça döküyoruz
                                model = (taskMediaList.first() as TaskMedia).uri,
                                contentDescription = "Görev Kanıtı",
                                modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(16.dp)),
                                contentScale = ContentScale.Crop
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    //baslik ve prio
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(text = task.title, style = MaterialTheme.typography.headlineMedium, modifier = Modifier.weight(1f))
                        Surface(modifier = Modifier.size(12.dp), shape = CircleShape, color = task.priority.color) {}
                    }
                    Text(text = task.description ?: "Açıklama bulunmuyor.", style = MaterialTheme.typography.bodyLarge, color = Color.Gray)

                    HorizontalDivider(modifier = Modifier.padding(vertical = 24.dp), thickness = 0.5.dp)

                    // checklist tasarimi
                    Text("Görev Adımları", fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 8.dp))
                    checklistItems.forEach { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 4.dp)
                                .clickable { viewModel.toggleChecklistItem(item) },
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                painter = painterResource(id = if (item.isDone) R.drawable.checked else R.drawable.unchecked),
                                contentDescription = null,
                                tint = if (item.isDone) MaterialTheme.colorScheme.primary else Color.Gray.copy(alpha = 0.4f),
                                modifier = Modifier.size(24.dp)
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

                    // yeni checklist maddesi ekleme kismi
                    Row(modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(painter = painterResource(id = R.drawable.unchecked), contentDescription = null, tint = Color.Gray.copy(alpha = 0.4f), modifier = Modifier.size(24.dp))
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
                            keyboardActions = KeyboardActions(onDone = {
                                if (newItemText.isNotBlank()) {
                                    viewModel.addChecklistItem(newItemText) // 💡 viewModel. eklendi
                                    newItemText = ""
                                }
                            })
                        )
                    }

                    // log gecmisi
                    Spacer(modifier = Modifier.height(32.dp))
                    Text("Ziyaret Geçmişi", fontWeight = FontWeight.Bold, fontSize = 18.sp)

                    if (visitLogs.isEmpty()) {
                        Text("Henüz bir işlem yapılmadı.", color = Color.LightGray, modifier = Modifier.padding(top = 8.dp))
                    } else {
                        visitLogs.forEach { log ->
                            val timeStr = SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date(log.timestamp))
                            Card(
                                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.Gray.copy(alpha = 0.05f))
                            ) {
                                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.LocationOn,
                                        contentDescription = null,
                                        tint = if (log.type == VisitType.CHECKIN) Color(0xFF4CAF50) else Color(0xFFF44336)
                                    )
                                    Column(modifier = Modifier.padding(start = 12.dp)) {
                                        Text(if (log.type == VisitType.CHECKIN) "Check-in (Giriş)" else "Check-out (Çıkış)", fontWeight = FontWeight.Bold)
                                        Text("Saat: $timeStr | Konum: ${"%.4f".format(log.lat)}, ${"%.4f".format(log.lng)}", fontSize = 12.sp, color = Color.Gray)
                                    }
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(100.dp))
                }
                is TaskState.Error -> {
                    Text(text = "Hata: ${state.message}", color = MaterialTheme.colorScheme.error)
                }
                else -> {}
            }
        }
    }
}