package com.jessedev.munoxtv

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val SplashBlack = Color(0xFF0A0A0A)
private val SplashSecondary = Color(0xB3FFFFFF)
private val SplashLogoFont = FontFamily(Font(R.font.montserrat_900, FontWeight.Black))

// Port of the Muno X Android splash; TV identity and accent applied.
@Composable
internal fun MunoXTvSplashScreen(onFinish: () -> Unit) {
    val titleSize = if (androidx.compose.ui.platform.LocalConfiguration.current.screenWidthDp < 360) 28.sp else 34.sp
    val alphaAnim = remember { Animatable(0f) }
    val scaleAnim = remember { Animatable(0.85f) }

    LaunchedEffect(Unit) {
        launch {
            alphaAnim.animateTo(1f, animationSpec = tween(700))
        }
        launch {
            scaleAnim.animateTo(1f, animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow))
        }
        delay(2200)
        alphaAnim.animateTo(0f, animationSpec = tween(400))
        onFinish()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(SplashBlack)
            .clickable { onFinish() },
        contentAlignment = Alignment.Center
    ) {
        // Background movie poster with cinematic gradient
        Image(
            painter = painterResource(id = R.drawable.splash_poster),
            contentDescription = "Splash Background",
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .alpha(0.35f)
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            SplashBlack.copy(alpha = 0.85f),
                            SplashBlack.copy(alpha = 0.6f),
                            SplashBlack.copy(alpha = 0.95f)
                        )
                    )
                )
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier
                .graphicsLayer {
                    alpha = alphaAnim.value
                    scaleX = scaleAnim.value
                    scaleY = scaleAnim.value
                }
                .padding(horizontal = 16.dp, vertical = 32.dp)
        ) {
            // Centered Muno X Monogram Logo
            Box(
                modifier = Modifier
                    .size(110.dp)
                    .shadow(24.dp, shape = RoundedCornerShape(28.dp), spotColor = yellow, ambientColor = yellow)
                    .background(Color(0xFF14130D), RoundedCornerShape(28.dp))
                    .border(2.dp, yellow.copy(alpha = 0.6f), RoundedCornerShape(28.dp)),
                contentAlignment = Alignment.Center
            ) {
                Image(
                    painter = painterResource(id = R.drawable.brand),
                    contentDescription = "Muno X TV Logo",
                    modifier = Modifier
                        .size(90.dp)
                        .clip(RoundedCornerShape(22.dp)),
                    contentScale = ContentScale.Fit
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = "MUNO",
                    color = Color.White,
                    fontFamily = SplashLogoFont,
                    fontSize = titleSize,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 3.sp
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "X TV",
                    color = yellow,
                    fontFamily = SplashLogoFont,
                    fontSize = titleSize,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 3.sp
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = "LUXURY STREAMING",
                color = SplashSecondary,
                style = MaterialTheme.typography.labelMedium,
                letterSpacing = 3.sp,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
