package com.ec.fieldops.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.ec.fieldops.R
import com.ec.fieldops.ui.theme.darkGreen
import com.ec.fieldops.ui.theme.deepGreen
import com.ec.fieldops.ui.theme.deepSpaceBlue

@Composable
fun SplashScreen(onStartClick: () -> Unit = {}) {
    Box(modifier = Modifier.fillMaxSize()) {

        Image(
            painter = painterResource(R.drawable.splashscreen),
            contentScale = ContentScale.Crop,
            contentDescription = null,
            modifier = Modifier.fillMaxSize()
        )


        Image(
            painter = painterResource(R.drawable.locationicon),
            contentDescription = null,colorFilter = ColorFilter.tint(deepGreen),
            modifier = Modifier.padding(top = 350.dp, start = 90.dp).size(60.dp)

        )

        Text(
            text = stringResource(id = R.string.splashTitle),
            modifier = Modifier.padding(top = 340.dp, start = 150.dp),
            fontSize = 22.sp,
            fontWeight = FontWeight.Bold,
            color = deepGreen
        )

        Text(
            text = stringResource(id = R.string.splashText),
            fontWeight = FontWeight.Normal,
            fontSize = 16.5.sp,
            color = Color.White,
            modifier = Modifier.padding(top = 399.dp, start = 150.dp)
        )


        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 60.dp)
                .width(180.dp)
                .height(55.dp)
                .border(3.dp, deepGreen, RoundedCornerShape(12.dp))
                .clickable { onStartClick() },
            contentAlignment = Alignment.Center
        ) {
            Text(text=stringResource(R.string.splashButton), color = deepGreen, fontSize = 19.sp)
        }
    }
}


@Preview(showBackground = true)
@Composable
fun SplashScreenPreview() {
    SplashScreen(onStartClick = {})
}