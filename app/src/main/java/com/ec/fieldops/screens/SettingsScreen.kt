package com.ec.fieldops.screens

import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.ec.fieldops.ui.theme.deepGreen
import com.ec.fieldops.ui.theme.deepSpaceBlue
import com.ec.fieldops.viewmodel.SettingsViewModel

@Composable
fun SettingsScreen(
        navController: NavController,
        viewModel: SettingsViewModel = hiltViewModel()
) {
        val context = LocalContext.current

        //mesajlari gosteriyo
        LaunchedEffect(Unit) {
                viewModel.messageEvent.collect { message ->
                        Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
                }
        }

        // export olusturucu
        val exportLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.CreateDocument("application/json")
        ) { uri ->
                uri?.let { viewModel.getBackupData { json ->
                        context.contentResolver.openOutputStream(it)?.use { out -> out.write(json.toByteArray()) }
                }}
        }

        //import dosyasi secici
        val importLauncher = rememberLauncherForActivityResult(
                contract = ActivityResultContracts.GetContent()
        ) { uri ->
                uri?.let {
                        val json = context.contentResolver.openInputStream(it)?.bufferedReader()?.use { r -> r.readText() }
                        if (json != null) viewModel.importData(json)
                }
        }

        Column(
                modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
                Text("Ayarlar", style = MaterialTheme.typography.headlineMedium)

                // export button
                Button(
                        onClick = { exportLauncher.launch("fieldops_backup.json") },
                        colors = ButtonDefaults.buttonColors(containerColor = deepGreen),
                        modifier = Modifier.fillMaxWidth()
                ) {
                        Text("Verileri Dışa Aktar (JSON Export)")
                }

                // import button
                Button(
                        onClick = { importLauncher.launch("application/json") },
                        colors = ButtonDefaults.buttonColors(containerColor = deepGreen),
                        modifier = Modifier.fillMaxWidth()
                ) {
                        Text("Verileri İçe Aktar (JSON Import)")
                }

                Spacer(modifier = Modifier.weight(1f))
                Button(
                        onClick = { viewModel.clearAllData { } },
                        colors = ButtonDefaults.buttonColors(containerColor = deepSpaceBlue),
                        modifier = Modifier.fillMaxWidth()
                ) {
                        Text("Tüm Veriyi Sıfırla", color = Color.White)
                }
        }
}