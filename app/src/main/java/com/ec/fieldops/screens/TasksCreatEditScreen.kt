package com.ec.fieldops.screens

import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.DateRange // 💡 Eklendi
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.ec.fieldops.data.enums.Priority
import com.ec.fieldops.data.enums.TaskState
import com.ec.fieldops.viewmodel.AddCreateTaskViewModel
import java.text.SimpleDateFormat // 💡 Eklendi
import java.util.* // 💡 Eklendi

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TasksCreateEditScreen(
    navController: NavController,
    viewModel: AddCreateTaskViewModel = hiltViewModel()
) {

    val context = LocalContext.current

    // 💡 Tarih Seçici Durumu ve Geçmiş Tarih Engeli (E9-E11 Uyumu için)
    val datePickerState = rememberDatePickerState(
        selectableDates = object : SelectableDates {
            override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                // Bugün ve sonrasını seçilebilir yapar
                return utcTimeMillis >= System.currentTimeMillis() - 86400000
            }
        }
    )
    var showDatePicker by remember { mutableStateOf(false) }
    val dateFormatter = remember { SimpleDateFormat("dd MMMM yyyy", Locale("tr")) }

    val galleryLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let {
            // kalıcı izin
            try {
                val contentResolver = context.contentResolver
                val takeFlags: Int = Intent.FLAG_GRANT_READ_URI_PERMISSION
                contentResolver.takePersistableUriPermission(it, takeFlags)
            } catch (e: Exception) {
                Log.e("URI_LOG", "Kalıcı izin alınamadı: ${e.message}")
            }

            viewModel.selectedImageUri = it
        }
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.TakePicture()
    ) { success ->
        if (success) {
            viewModel.selectedImageUri = viewModel.tempCameraUri
        }
    }
    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            // izin verildiyse ac
            viewModel.prepareCameraUri(context)
            viewModel.tempCameraUri?.let { cameraLauncher.launch(it) }
        } else {
            // reddedilsye mesaj gonder
            Log.e("CAMERA_LOG", "Kamera izni reddedildi.")
        }
    }

    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (viewModel.taskId == null) "Yeni Görev" else "Görevi Düzenle") },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Geri")
                    }
                },
                actions = {

                    if (viewModel.taskId != null) {

                        IconButton(onClick = {

                            viewModel.deleteTask {

                                navController.popBackStack("tasks", inclusive = false)

                            }

                        }) {

                            Icon(
                                Icons.Default.Delete,
                                contentDescription = "Sil",
                                tint = Color.Red
                            )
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
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(100.dp)
                )

                Text(
                    "Öncelik",
                    style = MaterialTheme.typography.titleMedium
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {

                    Priority.values().forEach { p ->

                        FilterChip(
                            selected = viewModel.priority == p,
                            onClick = { viewModel.priority = p },
                            label = { Text(p.name) }
                        )
                    }
                }

                // tarih secme alani
                Text(
                    "Bitiş Tarihi (Deadline)",
                    style = MaterialTheme.typography.titleMedium
                )
                OutlinedCard(
                    onClick = { showDatePicker = true },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.DateRange, contentDescription = null)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(
                            text = viewModel.dueAt?.let { dateFormatter.format(Date(it)) } ?: "Bitiş Tarihi Seçin"
                        )
                    }
                }

                if (showDatePicker) {
                    DatePickerDialog(
                        onDismissRequest = { showDatePicker = false },
                        confirmButton = {
                            TextButton(onClick = {
                                viewModel.dueAt = datePickerState.selectedDateMillis
                                showDatePicker = false
                            }) { Text("Tamam") }
                        },
                        dismissButton = {
                            TextButton(onClick = { showDatePicker = false }) { Text("İptal") }
                        }
                    ) {
                        DatePicker(state = datePickerState)
                    }
                }


                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp)
                ) {

                    Button(
                        onClick = { galleryLauncher.launch("image/*") },
                        modifier = Modifier
                            .weight(1f)
                            .padding(end = 8.dp)
                    ) {

                        Icon(
                            Icons.Default.PhotoLibrary,
                            contentDescription = null,
                            modifier = Modifier.padding(end = 4.dp)
                        )

                        Text("Galeriden Seç")
                    }

                    Button(
                        onClick = {
                            val permissionCheckResult = ContextCompat.checkSelfPermission(context, android.Manifest.permission.CAMERA)
                            if (permissionCheckResult == PackageManager.PERMISSION_GRANTED) {
                                // izin varsa hemen ac
                                viewModel.prepareCameraUri(context)
                                viewModel.tempCameraUri?.let { cameraLauncher.launch(it) }
                            } else {
                                // izin yoksa iste
                                cameraPermissionLauncher.launch(android.Manifest.permission.CAMERA)
                            }
                        },
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(Icons.Default.AddAPhoto, contentDescription = null, modifier = Modifier.padding(end = 4.dp))
                        Text("Fotoğraf Çek")
                    }
                }

                viewModel.selectedImageUri?.let { uri ->

                    AsyncImage(
                        model = uri,
                        contentDescription = "Seçilen Fotoğraf",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(200.dp)
                            .padding(vertical = 8.dp)
                            .clip(RoundedCornerShape(12.dp)),
                        contentScale = ContentScale.Crop
                    )
                }

                Spacer(modifier = Modifier.weight(1f))

                Button(
                    onClick = {

                        viewModel.saveTask {

                            navController.popBackStack("tasks", false)

                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {

                    Text("Kaydet")
                }
            }

        } else {

            Box(
                Modifier.fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {

                CircularProgressIndicator()
            }
        }
    }
}