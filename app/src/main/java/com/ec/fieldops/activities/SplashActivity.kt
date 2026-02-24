package com.ec.fieldops.activities

import android.content.Intent
import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.appcompat.app.AppCompatActivity
import com.ec.fieldops.screens.SplashScreen

class SplashActivity : androidx.activity.ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            SplashScreen(onStartClick = {
                startActivity(Intent(this, MainActivity::class.java))
            })
        }
    }
}