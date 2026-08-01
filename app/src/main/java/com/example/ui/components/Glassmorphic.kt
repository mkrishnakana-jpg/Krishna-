package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.ripple.rememberRipple
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TileMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*

@Composable
fun CyberRadialBackground(
    modifier: Modifier = Modifier,
    content: @Composable BoxScope.() -> Unit
) {
    val isDark = isSystemInDarkTheme()
    val baseBgColor = if (isDark) ObsidianDarkBg else HologramLightBg
    val topGlowColor = if (isDark) Color(0x339333EA) else Color(0x119333EA) // purple-600/20 in dark
    val bottomGlowColor = if (isDark) Color(0x1A06B6D4) else Color(0x0A06B6D4) // cyan-500/10 in dark

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(baseBgColor)
            .drawBehind {
                // Drawing dynamic glowing nebulas on Canvas for an atmospheric look
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(topGlowColor, Color.Transparent),
                        center = Offset(size.width * -0.2f, size.height * -0.1f),
                        radius = size.width * 1.0f
                    )
                )
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(bottomGlowColor, Color.Transparent),
                        center = Offset(size.width * 1.2f, size.height * 1.1f),
                        radius = size.width * 1.1f
                    )
                )
            },
        content = content
    )
}

@Composable
fun GlassCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp = 24.dp, // Immersive UI uses more rounded card shapes (rounded-3xl -> 24.dp)
    borderGlowColor: Color = CyberCyan,
    borderWidth: Dp = 1.dp,
    testTag: String = "",
    content: @Composable ColumnScope.() -> Unit
) {
    val isDark = isSystemInDarkTheme()
    val bgOpacity = if (isDark) 0.05f else 0.45f // white/5 in dark
    val bgColor = if (isDark) Color(0xFFFFFFFF) else Color(0xFFFFFFFF)
    val borderColor = if (isDark) borderGlowColor.copy(alpha = 0.2f) else borderGlowColor.copy(alpha = 0.15f)

    Card(
        modifier = modifier
            .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier)
            .border(
                borderWidth,
                Brush.linearGradient(
                    colors = listOf(
                        borderColor,
                        if (isDark) Color(0x0DFFFFFF) else borderGlowColor.copy(alpha = 0.05f) // border-white/5
                    )
                ),
                shape = RoundedCornerShape(cornerRadius)
            ),
        shape = RoundedCornerShape(cornerRadius),
        colors = CardDefaults.cardColors(
            containerColor = bgColor.copy(alpha = bgOpacity)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        content = content
    )
}

@Composable
fun CyberButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    accentColor: Color = CyberPurple,
    enabled: Boolean = true,
    testTag: String = ""
) {
    val isDark = isSystemInDarkTheme()
    val interactionSource = remember { MutableInteractionSource() }

    Box(
        modifier = modifier
            .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier)
            .height(50.dp)
            .clip(RoundedCornerShape(25.dp))
            .background(
                Brush.linearGradient(
                    colors = if (enabled) {
                        listOf(accentColor, CyberPink)
                    } else {
                        listOf(Color.Gray.copy(alpha = 0.5f), Color.DarkGray.copy(alpha = 0.5f))
                    }
                )
            )
            .clickable(
                enabled = enabled,
                onClick = onClick
            )
            .padding(horizontal = 24.dp, vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium.copy(
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 15.sp
            )
        )
    }
}

@Composable
fun NeonTag(
    text: String,
    modifier: Modifier = Modifier,
    glowColor: Color = CyberCyan
) {
    val isDark = isSystemInDarkTheme()
    Box(
        modifier = modifier
            .border(
                BorderStroke(1.dp, glowColor.copy(alpha = if (isDark) 0.6f else 0.3f)),
                shape = RoundedCornerShape(12.dp)
            )
            .background(
                glowColor.copy(alpha = if (isDark) 0.08f else 0.04f),
                shape = RoundedCornerShape(12.dp)
            )
            .padding(horizontal = 10.dp, vertical = 4.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium.copy(
                color = if (isDark) glowColor else glowColor.copy(alpha = 0.85f),
                fontWeight = FontWeight.Bold,
                fontSize = 11.sp
            )
        )
    }
}
