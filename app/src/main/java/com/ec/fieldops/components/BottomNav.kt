import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.ec.fieldops.R
import com.ec.fieldops.data.BottomItem

@Composable
@Preview
fun BottomNavScreen() {
    val navController = rememberNavController()

    Scaffold(
        bottomBar = {
            BottomNav(navController = navController)
        }
    ) { paddingValues ->
        NavHost(
            navController = navController,
            startDestination = "Görev", //baslangici burda yaptik
            modifier = Modifier.padding(paddingValues)
        ) {
            composable("Görev") {
            }
            composable("Rapor") {
            }
            composable("Ayarlar") {
            }
        }
    }
}

@Composable
fun BottomNav(navController: NavController) {
    val bottomItems = listOf(
        BottomItem("Görev", R.drawable.tasksicon, R.drawable.tasksicon),
        BottomItem("Rapor", R.drawable.reporticon, R.drawable.reporticon),
        BottomItem("Ayarlar", R.drawable.settingsicon, R.drawable.settingsicon)
    )

    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    NavigationBar {
        bottomItems.forEach { item ->
            val isSelected = currentRoute == item.title

            NavigationBarItem(
                selected = isSelected,
                label = { Text(text = item.title) },
                icon = {
                    Icon(
                        painter = painterResource(
                            id = if (isSelected) item.selectedIcon else item.unSelectedIcon
                        ),
                        contentDescription = item.title
                    )
                },
                onClick = {
                    if (currentRoute != item.title) {
                        navController.navigate(item.title) {
                            popUpTo(navController.graph.startDestinationId) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                }
            )
        }
    }
}