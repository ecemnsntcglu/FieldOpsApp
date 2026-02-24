package com.ec.fieldops.components

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.ec.fieldops.screens.ReportScreen
import com.ec.fieldops.screens.SettingsScreen
import com.ec.fieldops.screens.SplashScreen
import com.ec.fieldops.screens.TaskDetailScreen
import com.ec.fieldops.screens.TasksScreen

@Composable
fun NavHostScreen(navController: NavHostController,modifier: Modifier = Modifier)
{
    NavHost(
        navController = navController,
        startDestination = "tasks",
        modifier = modifier
    )

    {

        composable("tasks")
        {
            TasksScreen(navController)
        }

        composable("report")
        {
            ReportScreen(navController)
        }

        composable("settings")
        {
            SettingsScreen(navController)
        }

        composable("task detail")
        {
            TaskDetailScreen(navController)
        }

    }
}