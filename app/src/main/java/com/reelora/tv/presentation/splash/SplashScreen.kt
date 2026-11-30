package com.reelora.tv.presentation.splash

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.reelora.tv.core.designsystem.ReeloraColors
import com.reelora.tv.core.designsystem.ReeloraEmblem
import com.reelora.tv.core.designsystem.ReeloraTypography
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun SplashScreen(
    onFinished: () -> Unit,
    splashDurationMs: Long = 1600L
) {
    val scaleAnim = remember { Animatable(0.74f) }
    val alphaAnim = remember { Animatable(0f) }
    val progressAnim = remember { Animatable(0f) }

    val infiniteTransition = rememberInfiniteTransition(label = "splash_bg")
    val ringRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "ring_rotation"
    )
    val glowPulse by infiniteTransition.animateFloat(
        initialValue = 0.28f,
        targetValue = 0.65f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1500, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "glow_pulse"
    )

    LaunchedEffect(Unit) {
        launch {
            scaleAnim.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 700, easing = FastOutSlowInEasing)
            )
        }
        launch {
            alphaAnim.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 650)
            )
        }
        launch {
            progressAnim.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = (splashDurationMs - 200).coerceAtLeast(400L).toInt())
            )
        }
        delay(splashDurationMs)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(ReeloraColors.BackgroundDeep)
            .testTag("splash_screen"),
        contentAlignment = Alignment.Center
    ) {
        // Subtle animated cinematic radial aura
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        ReeloraColors.AccentViolet.copy(alpha = glowPulse * 0.35f),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.35f, h * 0.42f),
                    radius = w * 0.48f
                ),
                center = Offset(w * 0.35f, h * 0.42f),
                radius = w * 0.48f
            )
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        ReeloraColors.AccentCyan.copy(alpha = glowPulse * 0.22f),
                        Color.Transparent
                    ),
                    center = Offset(w * 0.68f, h * 0.60f),
                    radius = w * 0.42f
                ),
                center = Offset(w * 0.68f, h * 0.60f),
                radius = w * 0.42f
            )
        }

        Column(
            modifier = Modifier
                .scale(scaleAnim.value)
                .alpha(alphaAnim.value),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            ReeloraEmblem(
                size = 116.dp,
                ringRotationDegrees = ringRotation,
                glowAlpha = glowPulse
            )
            Spacer(modifier = Modifier.height(24.dp))
            Text(
                text = "REELORA",
                style = TextStyle(
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Black,
                    fontSize = 46.sp,
                    letterSpacing = 9.sp,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            ReeloraColors.TextPrimary,
                            ReeloraColors.AccentVioletBright,
                            ReeloraColors.AccentCyan
                        )
                    )
                )
            )
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "CINEMA REIMAGINED FOR TELEVISION",
                style = ReeloraTypography.labelMedium.copy(
                    letterSpacing = 3.5.sp,
                    color = ReeloraColors.TextSecondary
                )
            )
            Spacer(modifier = Modifier.height(34.dp))
            Box(
                modifier = Modifier
                    .width(220.dp)
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(ReeloraColors.SurfaceCard)
            ) {
                Box(
                    modifier = Modifier
                        .width((220f * progressAnim.value).dp)
                        .height(4.dp)
                        .clip(RoundedCornerShape(2.dp))
                        .background(
                            brush = Brush.horizontalGradient(
                                colors = listOf(
                                    ReeloraColors.AccentViolet,
                                    ReeloraColors.AccentCyan
                                )
                            )
                        )
                )
            }
        }
    }
}
