package com.ec.fieldops.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.ec.fieldops.R
import com.ec.fieldops.data.entities.Task
import com.ec.fieldops.ui.theme.sp

@Composable
fun TasksScreen(navController: NavController) {
    Box(modifier=Modifier.fillMaxSize().background(color = Color.White))
    {
        //Image(painterResource(R.drawable.splashscreen), contentDescription = null, modifier = Modifier.fillMaxSize(), contentScale = ContentScale.Crop)

        FloatingActionButton(modifier = Modifier.align(Alignment.BottomEnd)
            .padding(bottom=30.dp, end = 30.dp)
            .size(56.dp),
            onClick = {navController.navigate("task create edit")}
        )
        {
            Icon(painterResource(R.drawable.fabicon), contentDescription = null)
        }
    }
}

@Preview
@Composable
fun pres()
{
    val navcontroller = rememberNavController()
    TasksScreen(navcontroller)

}