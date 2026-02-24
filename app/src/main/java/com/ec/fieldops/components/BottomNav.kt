package com.ec.fieldops.components

import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.ec.fieldops.R
import com.ec.fieldops.ui.theme.bottomGren

@Composable
fun BottomNav(navController: NavController)
{
        val navBackStackEntry = navController.currentBackStackEntryAsState().value
        val currentRoute = navBackStackEntry?.destination?.route

    NavigationBar(
        containerColor = bottomGren,
        contentColor = Color.White
    ) {
        NavigationBarItem(
            selected = currentRoute == "tasks",
            onClick = { navController.navigate("tasks")},
            icon = {Icon(painter = painterResource(R.drawable.tasksicon), modifier = Modifier.size(24.dp), contentDescription = stringResource(R.string.tasks)) }
        )

        NavigationBarItem(
            selected = currentRoute == "report",
            onClick = {navController.navigate("report")},
            icon = {Icon(painter = painterResource(R.drawable.reporticon), modifier = Modifier.size(24.dp), contentDescription = stringResource(R.string.report))}
        )

        NavigationBarItem(
            selected = currentRoute == "settings",
            onClick = {navController.navigate("settings")},
            icon = {Icon(painter = painterResource(R.drawable.settingsicon), modifier = Modifier.size(24.dp), contentDescription = stringResource(R.string.settings))}
        )
    }
}

@Preview
@Composable
fun BottomNavPre()
{
    val navController = rememberNavController()

    BottomNav(navController = navController)
}
