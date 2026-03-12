package com.ec.fieldops.screens

import android.content.Context
import android.content.pm.PackageManager
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import org.osmdroid.config.Configuration
import org.osmdroid.tileprovider.tilesource.TileSourceFactory
import org.osmdroid.util.GeoPoint
import org.osmdroid.views.MapView
import org.osmdroid.views.overlay.Marker

@Composable
fun MapScreen(
    modifier: Modifier = Modifier,
    taskLat: Double?,
    taskLng: Double?,
    userLat: Double? = null,
    userLng: Double? = null
) {
    val context = LocalContext.current

    // 💡 DOKUNUŞ 1: Haritayı hatırlıyoruz ki her güncellemede "Factory" boşuna çalışmasın
    val mapView = remember { MapView(context) }

    AndroidView(
        modifier = modifier,
        factory = {
            Log.d("MAP_LOG", "Factory: Harita ilk kez oluşturuluyor...")

            Configuration.getInstance().load(
                context,
                context.getSharedPreferences("osmdroid", Context.MODE_PRIVATE)
            )
            // 💡 DOKUNUŞ 2: Daha sağlam bir UserAgent ismi
            Configuration.getInstance().userAgentValue = "FieldOps_Mobile_Tracker_v1"

            mapView.apply {
                setTileSource(TileSourceFactory.MAPNIK)
                setMultiTouchControls(true)
                controller.setZoom(16.5) // Pini net gör diye biraz daha yakınlaştırdım
            }
        },
        update = { map ->
            Log.d("MAP_LOG", "Update: Konumlar güncelleniyor...")
            Log.d("MAP_LOG", "Gelen Task: $taskLat, $taskLng | Gelen User: $userLat, $userLng")

            // Mevcut pinleri temizle ki üst üste binmesinler
            map.overlays.clear()

            // 1. GÖREV KONUMU (Hedef Pin - Kırmızı/Varsayılan)
            if (taskLat != null && taskLng != null) {
                val taskPoint = GeoPoint(taskLat, taskLng)
                val taskMarker = Marker(map).apply {
                    position = taskPoint
                    title = "Görev Konumu"
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                }
                map.overlays.add(taskMarker)

                // Eğer kullanıcı konumu henüz gelmediyse, harita göreve odaklansın
                if (userLat == null) {
                    map.controller.setCenter(taskPoint)
                }
            }

            // 2. KULLANICI KONUMU (Mavi Nokta/Senin Yerin)
            if (userLat != null && userLng != null) {
                val userPoint = GeoPoint(userLat, userLng)
                val userMarker = Marker(map).apply {
                    position = userPoint
                    title = "Şu an buradasınız"
                    // Kullanıcı marker'ı için farklı bir ikon veya renk verilebilir
                    setAnchor(Marker.ANCHOR_CENTER, Marker.ANCHOR_BOTTOM)
                }
                map.overlays.add(userMarker)

                // 💡 DOKUNUŞ 3: Haritayı kullanıcıya yumuşak bir şekilde kaydır (Animate)
                map.controller.animateTo(userPoint)
                Log.d("MAP_LOG", "İşlem: Harita kullanıcıya kaydırıldı.")
            }

            map.invalidate() // Haritayı tazeleyelim
        }
    )
}

@Composable
fun LocationPermissionWrapper(content: @Composable () -> Unit) {
    val context = LocalContext.current
    var hasPermission by remember { mutableStateOf(false) }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) { perms ->
        hasPermission = perms[android.Manifest.permission.ACCESS_FINE_LOCATION] == true ||
                perms[android.Manifest.permission.ACCESS_COARSE_LOCATION] == true
    }

    LaunchedEffect(Unit) {
        val fine = ContextCompat.checkSelfPermission(context, android.Manifest.permission.ACCESS_FINE_LOCATION)
        val coarse = ContextCompat.checkSelfPermission(context, android.Manifest.permission.ACCESS_COARSE_LOCATION)

        if (fine == PackageManager.PERMISSION_GRANTED || coarse == PackageManager.PERMISSION_GRANTED) {
            hasPermission = true
        } else {
            launcher.launch(arrayOf(
                android.Manifest.permission.ACCESS_FINE_LOCATION,
                android.Manifest.permission.ACCESS_COARSE_LOCATION
            ))
        }
    }

    if (hasPermission) {
        content()
    } else {
        Text("Haritayı ve konumunuzu görmek için lütfen izin veriniz.")
    }
}