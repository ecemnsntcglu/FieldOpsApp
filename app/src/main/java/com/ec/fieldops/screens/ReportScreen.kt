package com.ec.fieldops.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.ec.fieldops.data.enums.TaskState
import com.ec.fieldops.ui.theme.deepGreen
import com.ec.fieldops.ui.theme.deepSpaceBlue
import com.ec.fieldops.viewmodel.ReportViewModel

@Composable
fun ReportScreen(
    navController: NavController,
    viewModel: ReportViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {
        Text("Rapor", style = typography.headlineMedium)
        Spacer(modifier = Modifier.height(32.dp))

        when (val state = uiState) {
            is TaskState.Loading -> {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator()
                }
            }
            is TaskState.Success -> {
                // Grafiği çiziyoruz
                ReportDashboard(
                    done = state.doneTaskCount,
                    processing = state.processingTaskCount,
                    total = state.totalTaskCount
                )

                Spacer(modifier = Modifier.height(40.dp))

                // Alt detay kısmını buraya ekliyoruz (Senin kodunda Success içindeydi ama çağrılmıyordu)
                ReportDetailSection(state)
            }
            is TaskState.Error -> {
                Text("Hata: ${state.message}", color = Color.Red)
            }
            else -> {}
        }
    }
}

@Composable
fun ReportDashboard(done: Int, processing: Int, total: Int) {
    // Önemli: Float casting ekledik. yoksa (0/5)*100 her zaman 0 çıkar.
    val donePercentage = if (total > 0) (done.toFloat() / total.toFloat()) * 100f else 0f

    Box(contentAlignment = Alignment.Center, modifier = Modifier.fillMaxWidth().height(200.dp)) {
        Canvas(modifier = Modifier.size(150.dp)) {
            // Arka Plan Halkası (Açık bir gri/yeşil yaparak doluluğu belli ediyoruz)
            drawArc(
                color = Color.LightGray.copy(alpha = 0.3f),
                startAngle = 0f,
                sweepAngle = 360f,
                useCenter = false,
                style = Stroke(width = 35f)
            )

            // Tamamlanan (Done) Kısmı
            drawArc(
                color = deepSpaceBlue,
                startAngle = -90f,
                sweepAngle = (donePercentage / 100f) * 360f,
                useCenter = false,
                style = Stroke(width = 35f, cap = StrokeCap.Round)
            )
        }

        // Merkeze Yüzdeyi Yazdırıyoruz
        Text(
            text = "%${donePercentage.toInt()}",
            style = typography.headlineLarge,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun ReportDetailSection(state: TaskState.Success) {
    Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 8.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            ReportItem(label = "Tamamlanan", value = "${state.doneTaskCount} Görev", color = deepSpaceBlue)
            // Processing için farklı bir renk verdik ki ayırt edilsin
            ReportItem(label = "Devam Eden", value = "${state.processingTaskCount} Görev", color = deepGreen)
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Toplam Kayıtlı Görev: ${state.totalTaskCount}",
            style = typography.bodyMedium,
            color = Color.Gray
        )
    }
}

@Composable
fun ReportItem(label: String, value: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(14.dp).background(color, shape = CircleShape))
        Spacer(modifier = Modifier.width(8.dp))
        Column {
            Text(label, style = typography.bodySmall, color = Color.Gray)
            Text(value, style = typography.bodyLarge, fontWeight = FontWeight.Bold)
        }
    }
}