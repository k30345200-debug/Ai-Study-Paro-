package com.example.ui.screens

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.components.CosmicTheme
import kotlinx.coroutines.delay

@Composable
fun SplashScreen(
    onTimeout: () -> Unit,
    modifier: Modifier = Modifier
) {
    // Timeout behavior
    LaunchedEffect(Unit) {
        delay(3000) // 3 seconds splash
        onTimeout()
    }

    // Animation states
    val infiniteTransition = rememberInfiniteTransition(label = "Splash Infinite Pulse")
    val pulseScale by infiniteTransition.animateFloat(
        initialValue = 0.95f,
        targetValue = 1.05f,
        animationSpec = infiniteRepeatable(
            animation = tween(1200, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "Logo Scale Pulse"
    )

    val sweepAngleState = remember { Animatable(0f) }
    LaunchedEffect(Unit) {
        sweepAngleState.animateTo(
            targetValue = 360f,
            animationSpec = tween(1800, easing = LinearEasing)
        )
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(CosmicTheme.BackgroundBrush),
        contentAlignment = Alignment.Center
    ) {
        // Decorative background grids/stars/glows
        Box(
            modifier = Modifier
                .size(400.dp)
                .background(
                    Brush.radialGradient(
                        colors = listOf(
                            CosmicTheme.AccentLight.copy(alpha = 0.25f),
                            Color.Transparent
                        )
                    )
                )
        )

        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Animated Shield Circuit Logo Container
            Box(
                modifier = Modifier
                    .size(170.dp)
                    .scale(pulseScale),
                contentAlignment = Alignment.Center
            ) {
                // Outer glowing circle
                Canvas(modifier = Modifier.fillMaxSize()) {
                    drawCircle(
                        brush = Brush.sweepGradient(
                            colors = listOf(
                                CosmicTheme.Accent,
                                CosmicTheme.Blue,
                                CosmicTheme.Purple,
                                CosmicTheme.Accent
                            )
                        ),
                        radius = size.minDimension / 2.1f,
                        style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round),
                        alpha = 0.7f
                    )
                }

                // Cyber Shield Drawing Canvas
                Canvas(
                    modifier = Modifier
                        .size(110.dp)
                ) {
                    val w = size.width
                    val h = size.height

                    // Drawing beautiful Shield Path
                    val shieldPath = Path().apply {
                        moveTo(w * 0.5f, h * 0.05f) // Top peak
                        quadraticTo(w * 0.85f, h * 0.05f, w * 0.9f, h * 0.35f) // Top-right curve
                        quadraticTo(w * 0.9f, h * 0.75f, w * 0.5f, h * 0.95f) // Bottom-right point
                        quadraticTo(w * 0.1f, h * 0.75f, w * 0.1f, h * 0.35f) // Bottom-left point
                        quadraticTo(w * 0.15f, h * 0.05f, w * 0.5f, h * 0.05f) // Top-left curve
                        close()
                    }

                    // Fill shield with metallic/gradient background
                    drawPath(
                        path = shieldPath,
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF1E293B), // Slate Dark
                                Color(0xFF0F172A)  // Darker Slate
                            )
                        )
                    )

                    // Draw Shield Border
                    drawPath(
                        path = shieldPath,
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color(0xFFFFFFFF), // Silver
                                CosmicTheme.Blue,  // Electric Blue
                                CosmicTheme.Accent // Accent Purple
                            )
                        ),
                        style = Stroke(width = 4.dp.toPx())
                    )

                    // Circuitry lines decoration inside the Shield
                    // Center vertical trunk
                    drawLine(
                        color = CosmicTheme.Blue.copy(alpha = 0.8f),
                        start = Offset(w * 0.5f, h * 0.25f),
                        end = Offset(w * 0.5f, h * 0.70f),
                        strokeWidth = 2.dp.toPx()
                    )

                    // Branch 1 - right
                    drawLine(
                        color = CosmicTheme.Blue.copy(alpha = 0.8f),
                        start = Offset(w * 0.5f, h * 0.4f),
                        end = Offset(w * 0.75f, h * 0.3f),
                        strokeWidth = 2.dp.toPx()
                    )
                    drawCircle(
                        color = CosmicTheme.Blue,
                        radius = 3.dp.toPx(),
                        center = Offset(w * 0.75f, h * 0.3f)
                    )

                    // Branch 2 - left
                    drawLine(
                        color = CosmicTheme.Blue.copy(alpha = 0.8f),
                        start = Offset(w * 0.5f, h * 0.55f),
                        end = Offset(w * 0.25f, h * 0.45f),
                        strokeWidth = 2.dp.toPx()
                    )
                    drawCircle(
                        color = CosmicTheme.Blue,
                        radius = 3.dp.toPx(),
                        center = Offset(w * 0.25f, h * 0.45f)
                    )

                    // Upper arrowhead pointing up/right (from user logo)
                    val arrowPath = Path().apply {
                        moveTo(w * 0.4f, h * 0.5f)
                        lineTo(w * 0.75f, h * 0.22f) // Arrow body leading up-right
                    }
                    drawPath(
                        path = arrowPath,
                        color = Color.White,
                        style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round)
                    )

                    // Arrowhead
                    val arrowHead = Path().apply {
                        moveTo(w * 0.55f, h * 0.18f)
                        lineTo(w * 0.78f, h * 0.20f)
                        lineTo(w * 0.75f, h * 0.42f)
                    }
                    drawPath(
                        path = arrowHead,
                        color = Color.White,
                        style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round)
                    )
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // Brand Typography
            Text(
                text = "TECH LEADER",
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontWeight = FontWeight.Black,
                    letterSpacing = 4.sp,
                    color = Color.White
                )
            )

            Text(
                text = "STUDYAI PRO PLATFORM",
                style = MaterialTheme.typography.labelMedium.copy(
                    fontWeight = FontWeight.SemiBold,
                    letterSpacing = 3.sp,
                    color = CosmicTheme.Blue
                ),
                modifier = Modifier.padding(top = 4.dp)
            )

            Spacer(modifier = Modifier.height(48.dp))

            // Indian localization prompt or loading indicator
            CircularProgressIndicator(
                color = CosmicTheme.Accent,
                strokeWidth = 3.dp,
                modifier = Modifier.size(28.dp)
            )

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "सुरक्षित सिंक हो रहा है...",
                color = CosmicTheme.TextMuted,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                letterSpacing = 0.5.sp
            )
        }

        // Footer Brand Note
        Text(
            text = "PREMIUM EXPERT SYSTEM",
            color = CosmicTheme.TextMutedDark,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 2.sp,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .padding(bottom = 30.dp)
        )
    }
}
