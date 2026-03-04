package com.ec.fieldops.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.ec.fieldops.screens.ExportScreen
import com.ec.fieldops.screens.ImportScreen
import com.ec.fieldops.screens.ReportScreen
import com.ec.fieldops.screens.SettingsScreen
import com.ec.fieldops.screens.TaskDetailScreen
import com.ec.fieldops.screens.TasksCreateEditScreen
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

        composable("report") {
            ReportScreen(navController)
        }

        composable("settings")
        {
            SettingsScreen(navController)
        }

        composable(
            route = "task_detail/{taskId}",
            arguments = listOf(navArgument("taskId") { type = NavType.IntType })
        ) {
            TaskDetailScreen(navController)
        }

        composable("export")
        {
            ExportScreen(navController)
        }

        composable("import")
        {
            ImportScreen(navController)
        }

        composable(
            route = "create_task?taskId={taskId}",
            arguments = listOf(
                navArgument("taskId") {
                    type = NavType.StringType
                    nullable = true
                    defaultValue = null
                }
            )
        ) {
            TasksCreateEditScreen(navController)
        }

    }
}