package com.example.itinera.presentation.screens

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Train
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.sp
import androidx.compose.ui.unit.dp
import com.example.itinera.R
import com.example.itinera.ui.theme.DeepTeal
import com.example.itinera.ui.theme.GoldAccent
import com.example.itinera.ui.theme.Ivory
import com.example.itinera.ui.theme.RoseSmoke
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.StateFlow

@Composable
fun SplashScreen(
    destination: StateFlow<String?>,
    onFinished: () -> Unit
) {
    destination.collectAsState()
    val logoScale = remember { Animatable(0.82f) }
    val logoGlow = remember { Animatable(0.4f) }
    val logoAlpha = remember { Animatable(0f) }
    val backgroundMotion = rememberInfiniteTransition(label = "bg")
    val drift by backgroundMotion.animateFloat(
        initialValue = -12f,
        targetValue = 12f,
        animationSpec = infiniteRepeatable(tween(2600, easing = LinearEasing), RepeatMode.Reverse),
        label = "drift"
    )
    val transportShift by backgroundMotion.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(3200, easing = FastOutSlowInEasing), RepeatMode.Reverse),
        label = "transport"
    )

    LaunchedEffect(Unit) {
        logoAlpha.animateTo(1f, tween(800, easing = FastOutSlowInEasing))
        logoScale.animateTo(1f, tween(1800, easing = FastOutSlowInEasing))
        logoGlow.animateTo(1f, tween(2000, easing = FastOutSlowInEasing))
        delay(3400)
        onFinished()
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.bg_travel),
            contentDescription = "Background",
            modifier = Modifier.fillMaxSize().blur(16.dp),
            contentScale = ContentScale.Crop
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color(0xFFFFF8E1).copy(alpha = 0.5f),
                            Color(0xFFFCE4EC).copy(alpha = 0.6f),
                            Color(0xFFE3F2FD).copy(alpha = 0.75f)
                        )
                    )
                )
        )
        SoftBackgroundIcon(Icons.Default.Explore, Modifier.align(Alignment.TopStart).offset((18 + drift).dp, 54.dp))
        SoftBackgroundIcon(Icons.Default.Description, Modifier.align(Alignment.TopEnd).offset((-18 + drift * -0.6f).dp, 60.dp))
        SoftBackgroundIcon(Icons.Default.Map, Modifier.align(Alignment.BottomStart).offset(30.dp, (-86 + drift * 0.8f).dp))

        Icon(
            imageVector = Icons.Default.Flight,
            contentDescription = null,
            tint = GoldAccent.copy(alpha = 0.65f),
            modifier = Modifier
                .align(Alignment.Center)
                .offset(y = (-150 + 20 * transportShift).dp, x = (90 * transportShift).dp)
                .size(26.dp)
        )
        Icon(
            imageVector = Icons.Default.Train,
            contentDescription = null,
            tint = DeepTeal.copy(alpha = 0.35f),
            modifier = Modifier
                .align(Alignment.Center)
                .offset(y = (118 - 10 * transportShift).dp, x = (-86 + 44 * transportShift).dp)
                .size(24.dp)
        )

        Box(
            modifier = Modifier
                .align(Alignment.Center)
                .size(260.dp)
                .scale(1.02f + 0.05f * logoGlow.value)
                .alpha(0.28f + 0.18f * logoGlow.value)
                .background(
                    Brush.radialGradient(
                        colors = listOf(GoldAccent.copy(alpha = 0.55f), Color.Transparent)
                    ),
                    CircleShape
                )
                .blur(18.dp)
        )

        Image(
            painter = painterResource(R.drawable.itinera_logo),
            contentDescription = "Itinera logo",
            modifier = Modifier
                .align(Alignment.Center)
                .padding(horizontal = 28.dp)
                .alpha(logoAlpha.value)
                .scale(logoScale.value),
            contentScale = ContentScale.Fit
        )

        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 22.dp, start = 18.dp, end = 18.dp)
                .background(
                    color = Color.White.copy(alpha = 0.28f),
                    shape = CircleShape
                )
                .padding(horizontal = 18.dp, vertical = 10.dp)
        ) {
            Text(
                text = "Developed by Rudrani Chavan\nGuided by Dr.Rupa Karnik\nDepartment of Computer Applications",
                style = MaterialTheme.typography.labelSmall,
                fontSize = 12.sp,
                color = Color(0xFF1D263B).copy(alpha = 0.70f),
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}

@Composable
private fun SoftBackgroundIcon(icon: androidx.compose.ui.graphics.vector.ImageVector, modifier: Modifier = Modifier) {
    Icon(
        imageVector = icon,
        contentDescription = null,
        tint = GoldAccent.copy(alpha = 0.36f),
        modifier = modifier
            .size(52.dp)
            .blur(8.dp)
            .alpha(0.7f)
    )
}
