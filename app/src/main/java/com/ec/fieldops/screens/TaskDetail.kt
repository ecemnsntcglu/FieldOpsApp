package com.ec.fieldops.screens

import android.util.Log
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.filled.Event // 💡 Tarih ikonu için eklendi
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
import androidx.compose.ui.window.Dialog
import com.ec.fieldops.ui.theme.deepGreen
import com.ec.fieldops.ui.theme.deepSpaceBlue
import java.util.*

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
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
                            containerColor = if (lastLog == null || lastLog.type == VisitType.CHECKOUT) deepGreen else deepSpaceBlue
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
                        Text("Görev Fotoğrafları", fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 16.dp, bottom = 8.dp))

                        // grid gorunumu
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                        ) {
                            taskMediaList.forEach { media ->
                                var showFullScreen by remember { mutableStateOf(false) }

                                Box(modifier = Modifier.size(100.dp).padding(bottom = 8.dp)) {
                                    AsyncImage(
                                        model = media.uri,
                                        contentDescription = null,
                                        modifier = Modifier
                                            .fillMaxSize()
                                            .clip(RoundedCornerShape(8.dp))
                                            .clickable { showFullScreen = true }, // 💡 BASINCA TAM EKRAN
                                        contentScale = ContentScale.Crop
                                    )

                                    // silme button
                                    IconButton(
                                        onClick = { viewModel.deleteMedia(media) },
                                        modifier = Modifier.align(Alignment.TopEnd).size(24.dp).background(Color.Black.copy(alpha = 0.5f), CircleShape)
                                    ) {
                                        Icon(Icons.Default.Delete, contentDescription = "Sil", tint = Color.White, modifier = Modifier.size(16.dp))
                                    }
                                }

                                // fullscren prev
                                if (showFullScreen) {
                                    Dialog(onDismissRequest = { showFullScreen = false }) {
                                        Box(modifier = Modifier.fillMaxSize().clickable { showFullScreen = false }) {
                                            AsyncImage(
                                                model = media.uri,
                                                contentDescription = null,
                                                modifier = Modifier.fillMaxWidth().align(Alignment.Center),
                                                contentScale = ContentScale.Fit
                                            )
                                        }
                                    }
                                }
                            }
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

                    // hedef bitisi gosteriyoruz burda
                    task.dueAt?.let { due ->
                        val df = SimpleDateFormat("dd MMMM yyyy", Locale("tr"))
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 12.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = deepGreen.copy(alpha = 0.2f)
                            )
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Event,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Column {
                                    Text(
                                        text = "Hedef Bitiş Tarihi",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = deepSpaceBlue
                                    )
                                    Text(
                                        text = df.format(Date(due)),
                                        style = MaterialTheme.typography.bodyMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }

                    HorizontalDivider(modifier = Modifier.padding(vertical = 24.dp), thickness = 0.5.dp)

                    // checklist tasarimi
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Görev Adımları", fontWeight = FontWeight.Bold)
                        Row {
                            TextButton(onClick = { viewModel.allCheck() }) {
                                Text("Hepsini Seç", fontSize = 12.sp)
                            }
                            TextButton(onClick = { viewModel.clearCheck() }) {
                                Text("Temizle", fontSize = 12.sp, color = Color.Gray)
                            }
                        }
                    }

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
                                colors = CardDefaults.cardColors(containerColor = _root_ide_package_.com.ec.fieldops.ui.theme.sage.copy(alpha = 0.05f))
                            ) {
                                Row(modifier = Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        imageVector = Icons.Default.LocationOn,
                                        contentDescription = null,
                                        tint = if (log.type == VisitType.CHECKIN) deepGreen else deepSpaceBlue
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