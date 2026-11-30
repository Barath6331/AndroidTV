package com.reelora.tv.core.designsystem

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ReeloraEmblem(
    modifier: Modifier = Modifier,
    size: Dp = 56.dp,
    ringRotationDegrees: Float = 0f,
    glowAlpha: Float = 0.45f
) {
    Canvas(modifier = modifier.size(size)) {
        val w = this.size.width
        val h = this.size.height
        val center = Offset(w / 2f, h / 2f)
        val outerRadius = w * 0.42f

        // Ambient violet-cyan radial glow
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(
                    ReeloraColors.AccentViolet.copy(alpha = glowAlpha),
                    ReeloraColors.AccentCyan.copy(alpha = glowAlpha * 0.35f),
                    Color.Transparent
                ),
                center = center,
                radius = w * 0.56f
            ),
            center = center,
            radius = w * 0.56f
        )

        // Rotating outer cinema aperture ring
        rotate(degrees = ringRotationDegrees, pivot = center) {
            drawCircle(
                brush = Brush.sweepGradient(
                    colors = listOf(
                        ReeloraColors.AccentVioletBright,
                        ReeloraColors.AccentCyan,
                        ReeloraColors.AccentViolet,
                        ReeloraColors.AccentVioletBright
                    ),
                    center = center
                ),
                radius = outerRadius,
                center = center,
                style = Stroke(width = w * 0.065f)
            )

            // Inner cinema reel arcs
            val innerArcRadius = outerRadius * 0.72f
            val arcTopLeft = Offset(center.x - innerArcRadius, center.y - innerArcRadius)
            val arcSize = Size(innerArcRadius * 2f, innerArcRadius * 2f)
            drawArc(
                color = ReeloraColors.AccentVioletBright.copy(alpha = 0.85f),
                startAngle = -140f,
                sweepAngle = 100f,
                useCenter = false,
                topLeft = arcTopLeft,
                size = arcSize,
                style = Stroke(width = w * 0.035f, cap = StrokeCap.Round)
            )
            drawArc(
                color = ReeloraColors.AccentCyan.copy(alpha = 0.85f),
                startAngle = 40f,
                sweepAngle = 100f,
                useCenter = false,
                topLeft = arcTopLeft,
                size = arcSize,
                style = Stroke(width = w * 0.035f, cap = StrokeCap.Round)
            )
        }

        // Play prism
        val prismPath = Path().apply {
            val left = center.x - outerRadius * 0.28f
            val right = center.x + outerRadius * 0.44f
            val top = center.y - outerRadius * 0.42f
            val bottom = center.y + outerRadius * 0.42f
            moveTo(left, top)
            lineTo(right, center.y)
            lineTo(left, bottom)
            close()
        }
        drawPath(
            path = prismPath,
            brush = Brush.linearGradient(
                colors = listOf(
                    ReeloraColors.AccentVioletBright,
                    ReeloraColors.AccentViolet,
                    ReeloraColors.AccentCyan
                ),
                start = Offset(0f, 0f),
                end = Offset(w, h)
            )
        )
    }
}

@Composable
fun ReeloraWordmark(
    modifier: Modifier = Modifier,
    emblemSize: Dp = 36.dp,
    fontSize: TextUnit = 22.sp,
    showTagline: Boolean = false,
    ringRotationDegrees: Float = 0f,
    glowAlpha: Float = 0.45f
) {
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.CenterVertically
    ) {
        ReeloraEmblem(
            size = emblemSize,
            ringRotationDegrees = ringRotationDegrees,
            glowAlpha = glowAlpha
        )
        Spacer(modifier = Modifier.width(12.dp))
        Column(verticalArrangement = Arrangement.Center) {
            Text(
                text = "REELORA",
                style = TextStyle(
                    fontFamily = FontFamily.SansSerif,
                    fontWeight = FontWeight.Black,
                    fontSize = fontSize,
                    letterSpacing = 4.sp,
                    brush = Brush.linearGradient(
                        colors = listOf(
                            ReeloraColors.TextPrimary,
                            ReeloraColors.AccentVioletBright,
                            ReeloraColors.AccentCyan
                        )
                    )
                )
            )
            if (showTagline) {
                Text(
                    text = "CINEMA FOR TELEVISION",
                    style = ReeloraTypography.labelSmall.copy(
                        letterSpacing = 2.5.sp,
                        color = ReeloraColors.TextSecondary
                    )
                )
            }
        }
    }
}
