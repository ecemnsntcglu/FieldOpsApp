package com.ec.fieldops.components

import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Text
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
import com.ec.fieldops.ui.theme.darkGreen

@Composable
fun BottomNav(navController: NavController)
{
        val navBackStackEntry = navController.currentBackStackEntryAsState().value //hangi sayfadayiz ona bakiyoruz
        val currentRoute = navBackStackEntry?.destination?.route // sayfanin ismini aliyoruz ki secili mi anlayalim

    NavigationBar(
        containerColor = darkGreen,
        contentColor = Color.White
    ) {
        NavigationBarItem(
            selected = currentRoute == "tasks",
            label = { Text(text = stringResource(R.string.tasks) , color = Color.White) },
            onClick = { navController.navigate("tasks")},
            icon = {Icon(painter = painterResource(R.drawable.tasksicon), modifier = Modifier.size(29.dp), contentDescription = stringResource(R.string.tasks)) },
            alwaysShowLabel = false
        )

        NavigationBarItem(
            selected = currentRoute == "report",
            label = {Text(text = stringResource(R.string.report) , color = Color.White)},
            onClick = {navController.navigate("report")},
            icon = {Icon(painter = painterResource(R.drawable.reporticon), modifier = Modifier.size(29.dp), contentDescription = stringResource(R.string.report))},
            alwaysShowLabel = false
        )

        NavigationBarItem(
            selected = currentRoute == "settings",
            label = {Text(text = stringResource(R.string.settings) , color = Color.White )},
            onClick = {navController.navigate("settings")},
            icon = {Icon(painter = painterResource(R.drawable.settingsicon), modifier = Modifier.size(29.dp), contentDescription = stringResource(R.string.settings))},
            alwaysShowLabel = false
        )
    }
}

@Preview
@Composable
fun BottomNavPreview()
{
    val navController = rememberNavController()
    BottomNav(navController = navController)
}
