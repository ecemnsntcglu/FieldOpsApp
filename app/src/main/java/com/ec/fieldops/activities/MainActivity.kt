package com.ec.fieldops.activities

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import com.ec.fieldops.components.BottomNav
import com.ec.fieldops.components.NavHostScreen
import com.ec.fieldops.ui.theme.FieldOpsTheme
import dagger.hilt.android.AndroidEntryPoint


@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FieldOpsTheme {
                val navController = rememberNavController()
                Scaffold(
                    bottomBar = {
                        BottomNav(navController)
                    }
                )
                { paddingValues ->
                    NavHostScreen(
                        navController = navController,
                        modifier = Modifier.padding(paddingValues)
                    )

                }
            }
        }
    }
}