package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.drawIntoCanvas
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

@Composable
fun ThinkingDotsAnimation(
    modifier: Modifier = Modifier,
    dotColor: Color = CyberCyan
) {
    val transition = rememberInfiniteTransition(label = "thinking_dots_transition")
    
    val dots = List(3) { index ->
        transition.animateFloat(
            initialValue = 0.3f,
            targetValue = 1.0f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = 650,
                    delayMillis = index * 160,
                    easing = FastOutSlowInEasing
                ),
                repeatMode = RepeatMode.Reverse
            ),
            label = "dot_scale_$index"
        )
    }

    Row(
        modifier = modifier,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        dots.forEach { dotScaleState ->
            Box(
                modifier = Modifier
                    .size(6.dp)
                    .scale(dotScaleState.value)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            colors = listOf(
                                dotColor,
                                dotColor.copy(alpha = 0.4f)
                            )
                        )
                    )
            )
        }
    }
}

@Composable
fun GlowThinkingIndicator(
    modifier: Modifier = Modifier,
    text: String = "AI bestie is syncing thoughts...",
    glowColor: Color = CyberPurple
) {
    val transition = rememberInfiniteTransition(label = "indicator_glow_transition")
    
    // Shimmer gradient animation
    val shimmerTranslateX by transition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer_x"
    )

    // Pulse scale animation
    val pulseScale by transition.animateFloat(
        initialValue = 0.98f,
        targetValue = 1.02f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1200, easing = EaseInOutSine),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulse_scale"
    )

    val shimmerBrush = Brush.linearGradient(
        colors = listOf(
            glowColor.copy(alpha = 0.1f),
            CyberPink.copy(alpha = 0.35f),
            CyberCyan.copy(alpha = 0.1f)
        ),
        start = androidx.compose.ui.geometry.Offset(shimmerTranslateX - 300f, 0f),
        end = androidx.compose.ui.geometry.Offset(shimmerTranslateX, 100f)
    )

    Box(
        modifier = modifier
            .scale(pulseScale)
            .clip(RoundedCornerShape(14.dp))
            .background(Color.Black.copy(alpha = 0.75f))
            .background(shimmerBrush)
            .border(
                width = 1.5.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        glowColor,
                        CyberPink.copy(alpha = 0.5f),
                        CyberCyan
                    )
                ),
                shape = RoundedCornerShape(14.dp)
            )
            .padding(horizontal = 14.dp, vertical = 10.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .background(
                        Brush.linearGradient(listOf(CyberPurple, CyberPink)),
                        CircleShape
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = Color.White,
                    modifier = Modifier.size(12.dp)
                )
            }

            Text(
                text = text,
                style = MaterialTheme.typography.bodySmall.copy(
                    color = Color.White,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.SansSerif
                ),
                modifier = Modifier.weight(1f)
            )

            ThinkingDotsAnimation(dotColor = CyberCyan)
        }
    }
}

@Composable
fun BrainPulseAnimation(
    modifier: Modifier = Modifier,
    active: Boolean = true
) {
    if (!active) return

    val transition = rememberInfiniteTransition(label = "brain_pulse")
    
    val rotation by transition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 6000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation"
    )

    val scalePulse by transition.animateFloat(
        initialValue = 0.85f,
        targetValue = 1.15f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "scale"
    )

    val alphaPulse by transition.animateFloat(
        initialValue = 0.2f,
        targetValue = 0.7f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 900, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "alpha"
    )

    Box(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        // Glowing spinning orbit aura
        Box(
            modifier = Modifier
                .size(68.dp)
                .scale(scalePulse)
                .drawBehind {
                    drawCircle(
                        brush = Brush.sweepGradient(
                            colors = listOf(
                                CyberPurple.copy(alpha = alphaPulse),
                                CyberPink.copy(alpha = alphaPulse * 0.5f),
                                CyberCyan.copy(alpha = alphaPulse),
                                CyberPurple.copy(alpha = alphaPulse)
                            )
                        ),
                        alpha = alphaPulse
                    )
                }
                .scale(scalePulse)
        )

        // Center visual core
        Box(
            modifier = Modifier
                .size(42.dp)
                .background(Color.Black, CircleShape)
                .border(1.5.dp, CyberCyan, CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.AutoAwesome,
                contentDescription = "AI Processing",
                tint = CyberPink,
                modifier = Modifier
                    .size(20.dp)
                    .scale(scalePulse)
            )
        }
    }
}
