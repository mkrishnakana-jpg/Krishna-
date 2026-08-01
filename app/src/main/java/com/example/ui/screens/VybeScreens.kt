package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.*
import com.example.ui.VybeViewModel
import com.example.ui.components.*
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

// ==========================================
// 1. REELS 2.0 (DISCOVER SCREEN)
// ==========================================
@Composable
fun DiscoverScreen(
    viewModel: VybeViewModel,
    modifier: Modifier = Modifier
) {
    val reels by viewModel.reels.collectAsState()
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    CyberRadialBackground(modifier = modifier) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Trending challenges ticker banner at the top!
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                cornerRadius = 12.dp,
                borderGlowColor = CyberPink
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Filled.LocalFireDepartment,
                        contentDescription = "Trending",
                        tint = CyberPink,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Column {
                        Text(
                            text = "ACTIVE CHALLENGE: #DevChallenge",
                            style = MaterialTheme.typography.labelLarge.copy(
                                color = CyberPink,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.ExtraBold
                            )
                        )
                        Text(
                            text = "Code a glassmorphic layout & earn +50 XP! ⚡",
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.8f),
                                fontSize = 11.sp
                            )
                        )
                    }
                }
            }

            if (reels.isEmpty()) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = CyberPurple)
                }
            } else {
                LazyColumn(
                    state = listState,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(reels) { reel ->
                        ReelCardItem(reel = reel, viewModel = viewModel)
                    }
                    item { Spacer(modifier = Modifier.height(80.dp)) }
                }
            }
        }
    }
}

@Composable
fun ReelCardItem(
    reel: Reel,
    viewModel: VybeViewModel
) {
    val isDark = isSystemInDarkTheme()
    var showVoiceReactionToast by remember { mutableStateOf(false) }

    GlassCard(
        modifier = Modifier
            .fillMaxWidth()
            .wrapContentHeight()
            .testTag("reel_card_${reel.id}"),
        cornerRadius = 20.dp,
        borderGlowColor = if (reel.isLiked) CyberPink else CyberCyan
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp)
        ) {
            // Header with Avatar & Name
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(CircleShape)
                        .background(
                            Brush.linearGradient(
                                colors = listOf(CyberPurple, CyberPink)
                            )
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = reel.creatorAvatar.take(1),
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.titleMedium
                    )
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = reel.creatorName,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Icon(
                            Icons.Filled.Verified,
                            contentDescription = "Creator Badge",
                            tint = CyberCyan,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    Text(
                        text = "Dual-Camera Reel • ${reel.challengeTag}",
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            fontSize = 11.sp
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Short Video Placeholder Canvas representation
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.Black)
            ) {
                // Background visual using custom Canvas simulation of soundwave or video frames
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val width = size.width
                    val height = size.height
                    // Draw neon waves
                    val wavePath1 = androidx.compose.ui.graphics.Path().apply {
                        moveTo(0f, height * 0.5f)
                        quadraticTo(width * 0.25f, height * 0.2f, width * 0.5f, height * 0.5f)
                        quadraticTo(width * 0.75f, height * 0.8f, width, height * 0.5f)
                    }
                    val wavePath2 = androidx.compose.ui.graphics.Path().apply {
                        moveTo(0f, height * 0.6f)
                        quadraticTo(width * 0.25f, height * 0.8f, width * 0.5f, height * 0.4f)
                        quadraticTo(width * 0.75f, height * 0.2f, width, height * 0.6f)
                    }
                    drawPath(
                        path = wavePath1,
                        brush = Brush.horizontalGradient(listOf(CyberCyan, CyberPurple)),
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 4f)
                    )
                    drawPath(
                        path = wavePath2,
                        brush = Brush.horizontalGradient(listOf(CyberPink, CyberOrange)),
                        style = androidx.compose.ui.graphics.drawscope.Stroke(width = 4f)
                    )
                }

                // Overlay Text description
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.4f))
                        .padding(12.dp),
                    contentAlignment = Alignment.BottomStart
                ) {
                    Text(
                        text = reel.videoTitle,
                        color = Color.White,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Medium,
                            lineHeight = 18.sp
                        ),
                        maxLines = 3,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Play action circle
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(48.dp)
                        .background(Color.White.copy(alpha = 0.2f), CircleShape)
                        .border(1.dp, Color.White, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Filled.PlayArrow,
                        contentDescription = "Play Reel",
                        tint = Color.White,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // INTERACTIVE POLLS (INSIDE REELS)
            if (reel.hasPoll) {
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = 12.dp),
                    cornerRadius = 12.dp,
                    borderGlowColor = CyberCyan
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp)
                    ) {
                        Text(
                            text = "POLL: ${reel.pollQuestion}",
                            style = MaterialTheme.typography.titleSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = CyberCyan
                            )
                        )
                        Spacer(modifier = Modifier.height(8.dp))

                        val totalVotes = reel.pollVotes1 + reel.pollVotes2
                        val pct1 = if (totalVotes > 0) (reel.pollVotes1 * 100) / totalVotes else 50
                        val pct2 = if (totalVotes > 0) (reel.pollVotes2 * 100) / totalVotes else 50

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            // Option 1
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(40.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        if (reel.userVotedOption == 1) CyberCyan.copy(alpha = 0.25f)
                                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                    )
                                    .border(
                                        1.dp,
                                        if (reel.userVotedOption == 1) CyberCyan else Color.Transparent,
                                        RoundedCornerShape(8.dp)
                                    )
                                    .clickable(enabled = reel.userVotedOption == 0) {
                                        viewModel.voteInPoll(reel, 1)
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                if (reel.userVotedOption != 0) {
                                    Text(
                                        text = "${reel.pollOption1} ($pct1%)",
                                        color = if (reel.userVotedOption == 1) CyberCyan else MaterialTheme.colorScheme.onSurface,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                } else {
                                    Text(
                                        text = reel.pollOption1,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontSize = 12.sp
                                    )
                                }
                            }

                            // Option 2
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(40.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(
                                        if (reel.userVotedOption == 2) CyberPink.copy(alpha = 0.25f)
                                        else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                                    )
                                    .border(
                                        1.dp,
                                        if (reel.userVotedOption == 2) CyberPink else Color.Transparent,
                                        RoundedCornerShape(8.dp)
                                    )
                                    .clickable(enabled = reel.userVotedOption == 0) {
                                        viewModel.voteInPoll(reel, 2)
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                if (reel.userVotedOption != 0) {
                                    Text(
                                        text = "${reel.pollOption2} ($pct2%)",
                                        color = if (reel.userVotedOption == 2) CyberPink else MaterialTheme.colorScheme.onSurface,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                } else {
                                    Text(
                                        text = reel.pollOption2,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Footer Actions
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Like Button
                Row(
                    modifier = Modifier
                        .testTag("like_button_${reel.id}")
                        .clickable { viewModel.likeReel(reel) }
                        .padding(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (reel.isLiked) Icons.Filled.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = "Like",
                        tint = if (reel.isLiked) CyberPink else MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = reel.likesCount.toString(),
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = if (reel.isLiked) CyberPink else MaterialTheme.colorScheme.onSurface
                        )
                    )
                }

                // Voice Reaction Button (Exclusive!)
                Row(
                    modifier = Modifier
                        .testTag("voice_reaction_${reel.id}")
                        .clickable {
                            viewModel.addVoiceReaction(reel)
                            showVoiceReactionToast = true
                        }
                        .padding(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        Icons.Filled.Mic,
                        contentDescription = "Voice Reaction",
                        tint = CyberPurple,
                        modifier = Modifier.size(22.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "${reel.voiceReactionCount} Vocals",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = CyberPurple
                        )
                    )
                }

                // Views Count
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(4.dp)
                ) {
                    Icon(
                        Icons.Outlined.Visibility,
                        contentDescription = "Views",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "${reel.viewsCount / 1000}k",
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    )
                }
            }

            AnimatedVisibility(visible = showVoiceReactionToast) {
                LaunchedEffect(showVoiceReactionToast) {
                    delay(2000)
                    showVoiceReactionToast = false
                }
                Text(
                    text = "Vocal recorded! +20 XP awarded 🎤🔥 fr fr",
                    color = CyberGreen,
                    style = MaterialTheme.typography.labelMedium,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}


// ==========================================
// 2. SAFE CHAT SYSTEM
// ==========================================
@Composable
fun ChatScreen(
    viewModel: VybeViewModel,
    modifier: Modifier = Modifier
) {
    val messages by viewModel.chatMessages.collectAsState()
    var textInput by remember { mutableStateOf("") }
    var activeTheme by remember { mutableStateOf("Midnight Cyber") } // Midnight Cyber, Sunset Rose, Toxic Matrix
    var isScheduledEnabled by remember { mutableStateOf(false) }
    var showStickers by remember { mutableStateOf(false) }

    val activeGlowColor = when (activeTheme) {
        "Midnight Cyber" -> CyberCyan
        "Sunset Rose" -> CyberPink
        else -> CyberGreen
    }

    CyberRadialBackground(modifier = modifier) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Theme selector and settings bar
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                cornerRadius = 16.dp,
                borderGlowColor = activeGlowColor
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "Safe Chat System 🔒",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                            )
                            IconButton(
                                onClick = { viewModel.startVideoCall("Alex (Instagram Match)") },
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(CyberPink.copy(alpha = 0.15f), CircleShape)
                                    .border(1.dp, CyberPink.copy(alpha = 0.4f), CircleShape)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Videocam,
                                    contentDescription = "Start Video Call",
                                    tint = CyberPink,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }

                        // Theme switchers
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf("Midnight Cyber", "Sunset Rose", "Toxic Matrix").forEach { themeName ->
                                Box(
                                    modifier = Modifier
                                        .size(16.dp)
                                        .background(
                                            color = when (themeName) {
                                                "Midnight Cyber" -> CyberCyan
                                                "Sunset Rose" -> CyberPink
                                                else -> CyberGreen
                                            },
                                            shape = CircleShape
                                        )
                                        .border(
                                            width = if (activeTheme == themeName) 2.dp else 0.dp,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            shape = CircleShape
                                        )
                                        .clickable { activeTheme = themeName }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Moderation banner
                    Text(
                        text = "AI Bullying Detection & Moderation Active. Keep it cozy!",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = CyberCyan,
                            fontWeight = FontWeight.Bold,
                            fontSize = 10.sp
                        )
                    )
                }
            }

            // Message list
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(messages) { msg ->
                    MessageBubble(
                        msg = msg,
                        onTranslate = { viewModel.translateMessage(msg) },
                        themeGlowColor = activeGlowColor
                    )
                }
                item { Spacer(modifier = Modifier.height(20.dp)) }
            }

            // Sticker Drawer
            AnimatedVisibility(visible = showStickers) {
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp)
                        .padding(horizontal = 16.dp, vertical = 4.dp),
                    cornerRadius = 12.dp,
                    borderGlowColor = activeGlowColor
                ) {
                    Column(modifier = Modifier.padding(8.dp)) {
                        Text(
                            text = "GEN Z STICKERS (Tap to Send):",
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, color = activeGlowColor)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceAround
                        ) {
                            listOf("VIBING", "SLAY 💅", "NO CAP 🧢", "BESTIE 💖", "SMART 🪐").forEach { sticker ->
                                Box(
                                    modifier = Modifier
                                        .background(activeGlowColor.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                                        .border(1.dp, activeGlowColor.copy(alpha = 0.4f), RoundedCornerShape(12.dp))
                                        .clickable {
                                            viewModel.sendChatMessage(
                                                text = "",
                                                stickerName = sticker,
                                                theme = activeTheme
                                            )
                                            showStickers = false
                                        }
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Text(
                                        text = sticker,
                                        style = MaterialTheme.typography.bodySmall.copy(
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Input Row
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
                    .navigationBarsPadding(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Sticker launcher
                IconButton(
                    onClick = { showStickers = !showStickers },
                    modifier = Modifier
                        .size(46.dp)
                        .background(activeGlowColor.copy(alpha = 0.1f), CircleShape)
                        .border(1.dp, activeGlowColor.copy(alpha = 0.3f), CircleShape)
                ) {
                    Icon(Icons.Filled.EmojiEmotions, contentDescription = "Stickers", tint = activeGlowColor)
                }

                // Schedule Message option launcher
                IconButton(
                    onClick = { isScheduledEnabled = !isScheduledEnabled },
                    modifier = Modifier
                        .size(46.dp)
                        .background(
                            if (isScheduledEnabled) CyberPurple.copy(alpha = 0.25f)
                            else activeGlowColor.copy(alpha = 0.1f),
                            CircleShape
                        )
                        .border(
                            1.dp,
                            if (isScheduledEnabled) CyberPurple else activeGlowColor.copy(alpha = 0.3f),
                            CircleShape
                        )
                ) {
                    Icon(
                        Icons.Filled.Schedule,
                        contentDescription = "Schedule Message",
                        tint = if (isScheduledEnabled) CyberPurple else activeGlowColor
                    )
                }

                // Text Input
                OutlinedTextField(
                    value = textInput,
                    onValueChange = { textInput = it },
                    placeholder = {
                        Text(
                            text = if (isScheduledEnabled) "Type scheduled msg..." else "Type a secure vibe...",
                            fontSize = 13.sp
                        )
                    },
                    modifier = Modifier
                        .weight(1f)
                        .height(52.dp)
                        .testTag("chat_text_input"),
                    shape = RoundedCornerShape(26.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = activeGlowColor,
                        unfocusedBorderColor = activeGlowColor.copy(alpha = 0.3f),
                        focusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.4f),
                        unfocusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.2f)
                    ),
                    singleLine = true
                )

                // Send Button
                IconButton(
                    onClick = {
                        if (textInput.isNotBlank()) {
                            viewModel.sendChatMessage(
                                text = textInput,
                                isScheduled = isScheduledEnabled,
                                theme = activeTheme
                            )
                            textInput = ""
                            isScheduledEnabled = false
                        }
                    },
                    modifier = Modifier
                        .size(46.dp)
                        .background(
                            Brush.linearGradient(listOf(activeGlowColor, CyberPink)),
                            CircleShape
                        )
                        .testTag("chat_send_button")
                ) {
                    Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send", tint = Color.White)
                }
            }
        }
    }
}

@Composable
fun MessageBubble(
    msg: ChatMessage,
    onTranslate: () -> Unit,
    themeGlowColor: Color
) {
    val isMe = msg.isMe
    val isSticker = msg.stickerName != null

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isMe) Arrangement.End else Arrangement.Start
    ) {
        Column(
            horizontalAlignment = if (isMe) Alignment.End else Alignment.Start,
            modifier = Modifier.fillMaxWidth(0.85f)
        ) {
            // Sender info
            if (!isMe) {
                Text(
                    text = msg.senderName,
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = themeGlowColor,
                        fontWeight = FontWeight.Bold
                    ),
                    modifier = Modifier.padding(start = 8.dp, bottom = 2.dp)
                )
            }

            // Message payload
            if (isSticker) {
                // Sticker bubble
                Box(
                    modifier = Modifier
                        .background(
                            Brush.linearGradient(
                                colors = if (isMe) listOf(CyberPurple.copy(alpha = 0.3f), CyberPink.copy(alpha = 0.3f))
                                else listOf(themeGlowColor.copy(alpha = 0.15f), Color.Transparent)
                            ),
                            shape = RoundedCornerShape(16.dp)
                        )
                        .border(
                            1.dp,
                            if (isMe) CyberPink.copy(alpha = 0.6f) else themeGlowColor.copy(alpha = 0.4f),
                            RoundedCornerShape(16.dp)
                        )
                        .padding(14.dp)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Filled.EmojiSymbols,
                            contentDescription = "Sticker icon",
                            tint = if (isMe) CyberPink else themeGlowColor,
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = msg.stickerName ?: "",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.ExtraBold,
                                color = if (isMe) CyberPink else themeGlowColor,
                                letterSpacing = 2.sp
                            )
                        )
                    }
                }
            } else {
                // Standard Text bubble
                Box(
                    modifier = Modifier
                        .background(
                            brush = if (isMe) {
                                Brush.linearGradient(listOf(CyberPurple, CyberPink))
                            } else {
                                Brush.linearGradient(
                                    listOf(
                                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                                        MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f)
                                    )
                                )
                            },
                            shape = if (isMe) {
                                RoundedCornerShape(18.dp, 18.dp, 2.dp, 18.dp)
                            } else {
                                RoundedCornerShape(18.dp, 18.dp, 18.dp, 2.dp)
                            }
                        )
                        .border(
                            width = if (isMe) 0.dp else 1.dp,
                            brush = Brush.linearGradient(listOf(themeGlowColor.copy(alpha = 0.4f), Color.Transparent)),
                            shape = if (isMe) RoundedCornerShape(0.dp) else RoundedCornerShape(18.dp, 18.dp, 18.dp, 2.dp)
                        )
                        .padding(14.dp)
                ) {
                    Column {
                        Text(
                            text = msg.text,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                color = if (isMe) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                        )

                        if (msg.translatedText != null) {
                            Spacer(modifier = Modifier.height(6.dp))
                            HorizontalDivider(color = (if (isMe) Color.White else themeGlowColor).copy(alpha = 0.3f))
                            Spacer(modifier = Modifier.height(4.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Filled.Translate,
                                    contentDescription = "Translated",
                                    tint = if (isMe) Color.White else themeGlowColor,
                                    modifier = Modifier.size(12.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = msg.translatedText,
                                    style = MaterialTheme.typography.labelMedium.copy(
                                        color = if (isMe) Color.White.copy(alpha = 0.9f) else themeGlowColor,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                        }
                    }
                }
            }

            // Translate action or Scheduled indicator
            Row(
                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (msg.isScheduled) {
                    Icon(
                        Icons.Filled.LockClock,
                        contentDescription = "Scheduled",
                        tint = CyberPurple,
                        modifier = Modifier.size(12.dp)
                    )
                    Text(
                        text = "Scheduled Queue",
                        style = MaterialTheme.typography.labelSmall.copy(color = CyberPurple, fontSize = 9.sp)
                    )
                }

                if (!isMe && !isSticker && msg.translatedText == null) {
                    Text(
                        text = "AI Translate ✨",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = themeGlowColor,
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.sp
                        ),
                        modifier = Modifier
                            .clickable { onTranslate() }
                            .padding(2.dp)
                    )
                }
            }
        }
    }
}


// ==========================================
// 3. MOOD PLANET (ORBIT SELECTOR)
// ==========================================
@Composable
fun PlanetScreen(
    viewModel: VybeViewModel,
    modifier: Modifier = Modifier
) {
    var selectedPlanet by remember { mutableStateOf("Creative Planet 🎨") }
    var userBroadcastState by remember { mutableStateOf("") }
    val userProfile by viewModel.userProfile.collectAsState()

    val onlineUsers = when (selectedPlanet) {
        "Happy Planet 😊" -> listOf("@gamer_zen", "@sunny_teenz", "@happy_vibez")
        "Study Planet 📚" -> listOf("@cyber_kai", "@student_pro", "@matcha_coder")
        "Gaming Planet 🎮" -> listOf("@gamer_zen", "@pixel_pro", "@speed_runner")
        "Music Planet 🎧" -> listOf("@music_violet", "@beat_boxer", "@synth_head")
        else -> listOf("@design_queen", "@creative_beast", "@vybe_creator")
    }

    val planetColor = when {
        selectedPlanet.startsWith("Happy") -> CyberOrange
        selectedPlanet.startsWith("Study") -> CyberCyan
        selectedPlanet.startsWith("Gaming") -> CyberPink
        selectedPlanet.startsWith("Music") -> CyberPurple
        else -> CyberGreen
    }

    CyberRadialBackground(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Text(
                text = "Mood Planet 🪐",
                style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.ExtraBold),
                modifier = Modifier.padding(bottom = 6.dp)
            )
            Text(
                text = "Teleport into worlds based on your exact current mood and chat live!",
                style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant),
                modifier = Modifier.padding(bottom = 16.dp)
            )

            // Dynamic cosmic map background image container
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(180.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .border(1.dp, planetColor.copy(alpha = 0.5f), RoundedCornerShape(20.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_mood_planet_bg),
                    contentDescription = "Cosmic Sky Map",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                // Holographic selection ring overlay
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color.Black.copy(alpha = 0.35f))
                        .padding(16.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "CURRENTLY ORBITING",
                            style = MaterialTheme.typography.labelSmall.copy(color = planetColor, fontWeight = FontWeight.Bold, letterSpacing = 2.sp)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = selectedPlanet.uppercase(),
                            style = MaterialTheme.typography.titleLarge.copy(color = Color.White, fontWeight = FontWeight.ExtraBold),
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Horizon Orbital selectors list
            Text(
                text = "CHOOSE YOUR ORBITAL WORLD:",
                style = MaterialTheme.typography.labelLarge.copy(color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
            )
            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                listOf(
                    "Happy Planet 😊",
                    "Study Planet 📚",
                    "Gaming Planet 🎮",
                    "Music Planet 🎧",
                    "Creative Planet 🎨"
                ).forEach { planet ->
                    val isSelected = selectedPlanet == planet
                    val colorAccent = when {
                        planet.startsWith("Happy") -> CyberOrange
                        planet.startsWith("Study") -> CyberCyan
                        planet.startsWith("Gaming") -> CyberPink
                        planet.startsWith("Music") -> CyberPurple
                        else -> CyberGreen
                    }

                    Box(
                        modifier = Modifier
                            .background(
                                color = if (isSelected) colorAccent.copy(alpha = 0.25f) else Color.Transparent,
                                shape = RoundedCornerShape(20.dp)
                            )
                            .border(
                                width = if (isSelected) 2.dp else 1.dp,
                                color = if (isSelected) colorAccent else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.2f),
                                shape = RoundedCornerShape(20.dp)
                            )
                            .clickable {
                                selectedPlanet = planet
                                viewModel.updateProfileMood(planet)
                            }
                            .padding(horizontal = 16.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = planet,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) colorAccent else MaterialTheme.colorScheme.onSurface
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Planet Broadcast space
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 16.dp,
                borderGlowColor = planetColor
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Vibe Broadcast Transmitter 📡",
                        style = MaterialTheme.typography.titleMedium.copy(color = planetColor, fontWeight = FontWeight.Bold)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Broadcast your thoughts immediately to everyone orbiting ${selectedPlanet.substringBefore(" ")}!",
                        style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = userBroadcastState,
                        onValueChange = { userBroadcastState = it },
                        placeholder = { Text("What's your current status in this orbit?") },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = planetColor,
                            unfocusedBorderColor = planetColor.copy(alpha = 0.3f)
                        ),
                        singleLine = true
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        CyberButton(
                            text = "Broadcast 🚀",
                            onClick = {
                                if (userBroadcastState.isNotBlank()) {
                                    viewModel.updateProfileMood("$selectedPlanet: \"$userBroadcastState\"")
                                    userBroadcastState = ""
                                }
                            },
                            accentColor = planetColor
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Live Users Orbiting Dashboard
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 16.dp,
                borderGlowColor = planetColor
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Orbiting Live Now",
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                        )
                        Box(
                            modifier = Modifier
                                .background(CyberGreen.copy(alpha = 0.15f), RoundedCornerShape(12.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "● ${onlineUsers.size + 1} ONLINE",
                                style = MaterialTheme.typography.labelSmall.copy(color = CyberGreen, fontWeight = FontWeight.Bold)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // User item row list
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        // Current Me user
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(planetColor.copy(alpha = 0.3f), CircleShape)
                                    .border(1.dp, planetColor, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("ME", style = MaterialTheme.typography.labelSmall.copy(color = planetColor, fontWeight = FontWeight.Bold))
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text = "${userProfile?.username ?: "Me"} (Orbit Commander)",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                            )
                        }

                        // Others
                        onlineUsers.forEach { user ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(36.dp)
                                            .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Filled.Person, contentDescription = "User", tint = planetColor, modifier = Modifier.size(18.dp))
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column {
                                        Text(
                                            text = user,
                                            style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium)
                                        )
                                        Text(
                                            text = "Listening to beats & chilling fr fr",
                                            style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 10.sp)
                                        )
                                    }
                                }

                                // Quick video call trigger
                                IconButton(
                                    onClick = { viewModel.startVideoCall(user) },
                                    modifier = Modifier
                                        .size(36.dp)
                                        .background(planetColor.copy(alpha = 0.15f), CircleShape)
                                        .border(1.dp, planetColor.copy(alpha = 0.4f), CircleShape)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Videocam,
                                        contentDescription = "Videocall with $user",
                                        tint = planetColor,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}


// ==========================================
// 4. GROWTH JOURNAL SCREEN
// ==========================================
@Composable
fun JournalScreen(
    viewModel: VybeViewModel,
    modifier: Modifier = Modifier
) {
    val entries by viewModel.journalEntries.collectAsState()
    val userProfile by viewModel.userProfile.collectAsState()

    var showAddDialog by remember { mutableStateOf(false) }
    var newTitle by remember { mutableStateOf("") }
    var newType by remember { mutableStateOf("Goal") } // Goal, Memory, Achievement
    var newContent by remember { mutableStateOf("") }

    CyberRadialBackground(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            // Profile & XP Reward Meter Header
            GlassCard(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                cornerRadius = 20.dp,
                borderGlowColor = CyberPurple
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Private Growth Journal 📓",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Record achievements, memories, & goals. Earn XP on progress!",
                            style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                        )

                        Spacer(modifier = Modifier.height(12.dp))

                        // XP Gauge
                        val xpPct = if (userProfile != null) {
                            val limit = userProfile!!.level * 500
                            (userProfile!!.xp.toFloat() / limit.toFloat()).coerceIn(0f, 1f)
                        } else 0f

                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = "LEVEL ${userProfile?.level ?: 1}",
                                style = MaterialTheme.typography.labelLarge.copy(color = CyberPurple, fontWeight = FontWeight.Bold)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            LinearProgressIndicator(
                                progress = { xpPct },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(10.dp)
                                    .clip(RoundedCornerShape(5.dp)),
                                color = CyberPurple,
                                trackColor = MaterialTheme.colorScheme.surfaceVariant
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text = "${userProfile?.xp ?: 0} XP",
                                style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }
                }
            }

            // Quick Stats / Badges section
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Goal Card Count
                GlassCard(
                    modifier = Modifier.weight(1f),
                    cornerRadius = 14.dp,
                    borderGlowColor = CyberCyan
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = "GOALS", style = MaterialTheme.typography.labelSmall.copy(color = CyberCyan, fontWeight = FontWeight.Bold))
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = entries.count { it.type == "Goal" && !it.isCompleted }.toString(),
                            style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.Bold, color = Color.White)
                        )
                    }
                }

                // Completed Card count
                GlassCard(
                    modifier = Modifier.weight(1f),
                    cornerRadius = 14.dp,
                    borderGlowColor = CyberGreen
                ) {
                    Column(
                        modifier = Modifier.padding(12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(text = "ACHIEVED", style = MaterialTheme.typography.labelSmall.copy(color = CyberGreen, fontWeight = FontWeight.Bold))
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = entries.count { it.isCompleted || it.type == "Achievement" }.toString(),
                            style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.Bold, color = Color.White)
                        )
                    }
                }
            }

            // Header Section
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "JOURNAL HISTORY:",
                    style = MaterialTheme.typography.labelLarge.copy(color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
                )

                // Add Button
                IconButton(
                    onClick = { showAddDialog = true },
                    modifier = Modifier
                        .background(CyberPurple, CircleShape)
                        .size(36.dp)
                        .testTag("add_journal_button")
                ) {
                    Icon(Icons.Filled.Add, contentDescription = "Add Entry", tint = Color.White)
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // History List
            if (entries.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(40.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "Your journal is empty.\nTap the + button to record your first growth memory or goal! 🚀🌱",
                        textAlign = TextAlign.Center,
                        style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                    )
                }
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    entries.forEach { entry ->
                        val entryGlowColor = when (entry.type) {
                            "Goal" -> if (entry.isCompleted) CyberGreen else CyberCyan
                            "Achievement" -> CyberOrange
                            else -> CyberPurple
                        }

                        GlassCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("journal_entry_${entry.id}"),
                            cornerRadius = 16.dp,
                            borderGlowColor = entryGlowColor
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        // Type tag
                                        NeonTag(text = entry.type.uppercase(), glowColor = entryGlowColor)
                                        Spacer(modifier = Modifier.width(10.dp))
                                        Text(
                                            text = entry.title,
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontWeight = FontWeight.Bold,
                                                textDecoration = if (entry.isCompleted) androidx.compose.ui.text.style.TextDecoration.LineThrough else null
                                            )
                                        )
                                    }

                                    // Action buttons
                                    Row {
                                        if (entry.type == "Goal") {
                                            Checkbox(
                                                checked = entry.isCompleted,
                                                onCheckedChange = { viewModel.toggleJournalEntryCompleted(entry) },
                                                colors = CheckboxDefaults.colors(checkedColor = CyberGreen, uncheckedColor = CyberCyan),
                                                modifier = Modifier.testTag("goal_checkbox_${entry.id}")
                                            )
                                        }

                                        IconButton(onClick = { viewModel.deleteJournalEntry(entry) }) {
                                            Icon(Icons.Filled.Delete, contentDescription = "Delete", tint = CyberPink.copy(alpha = 0.7f))
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = entry.content,
                                    style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.85f))
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = "Recorded on 2026-06-30",
                                    style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant, fontSize = 9.sp)
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(80.dp))
        }

        // Add Dialog
        if (showAddDialog) {
            AlertDialog(
                onDismissRequest = { showAddDialog = false },
                title = { Text("New Journal Entry") },
                text = {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = newTitle,
                            onValueChange = { newTitle = it },
                            label = { Text("Title") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        // Type selector dropdown row
                        Text("Type:", style = MaterialTheme.typography.labelLarge)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Goal", "Memory", "Achievement").forEach { t ->
                                Box(
                                    modifier = Modifier
                                        .background(
                                            if (newType == t) CyberPurple.copy(alpha = 0.25f) else Color.Transparent,
                                            RoundedCornerShape(8.dp)
                                        )
                                        .border(
                                            1.dp,
                                            if (newType == t) CyberPurple else Color.Gray,
                                            RoundedCornerShape(8.dp)
                                        )
                                        .clickable { newType = t }
                                        .padding(horizontal = 12.dp, vertical = 6.dp)
                                ) {
                                    Text(text = t, fontWeight = FontWeight.Bold)
                                }
                            }
                        }

                        OutlinedTextField(
                            value = newContent,
                            onValueChange = { newContent = it },
                            label = { Text("Tell your story / goal content...") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(100.dp),
                            maxLines = 4
                        )
                    }
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            if (newTitle.isNotBlank() && newContent.isNotBlank()) {
                                viewModel.addJournalEntry(newTitle, newType, newContent)
                                newTitle = ""
                                newContent = ""
                                showAddDialog = false
                            }
                        }
                    ) {
                        Text("Save Entry", color = CyberPurple)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showAddDialog = false }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}


// ==========================================
// 5. INTEREST HUBS (COMMUNITIES SCREEN)
// ==========================================
@Composable
fun HubsScreen(
    viewModel: VybeViewModel,
    modifier: Modifier = Modifier
) {
    val clubs by viewModel.communityClubs.collectAsState()
    val questions by viewModel.anonymousQuestions.collectAsState()
    val skillOffers by viewModel.skillOffers.collectAsState()

    var activeTab by remember { mutableStateOf("Clubs") } // Clubs, Skill Swap, Voice Rooms, Anonymous Q&As
    var showAskDialog by remember { mutableStateOf(false) }
    var showSkillDialog by remember { mutableStateOf(false) }

    var anonQuestionText by remember { mutableStateOf("") }
    var skillName by remember { mutableStateOf("") }
    var skillCategory by remember { mutableStateOf("Coding") }
    var skillDescription by remember { mutableStateOf("") }

    val activeGlow = when (activeTab) {
        "Clubs" -> CyberCyan
        "Skill Swap" -> CyberPink
        "Voice Rooms" -> CyberPurple
        else -> CyberOrange
    }

    CyberRadialBackground(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Text(
                text = "Interest Hubs 🎯",
                style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.ExtraBold),
                modifier = Modifier.padding(bottom = 4.dp)
            )
            Text(
                text = "Join clubs, teach skills, hop on real talk voice channels, or ask anonymous questions safely!",
                style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant),
                modifier = Modifier.padding(bottom = 16.dp)
            )

            // Dynamic Navigation hub tabs
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("Clubs", "Skill Swap", "Voice Rooms", "Anonymous Q&As").forEach { tab ->
                    val isSelected = activeTab == tab
                    val color = when (tab) {
                        "Clubs" -> CyberCyan
                        "Skill Swap" -> CyberPink
                        "Voice Rooms" -> CyberPurple
                        else -> CyberOrange
                    }

                    Box(
                        modifier = Modifier
                            .background(
                                if (isSelected) color.copy(alpha = 0.2f) else Color.Transparent,
                                RoundedCornerShape(20.dp)
                            )
                            .border(
                                1.dp,
                                if (isSelected) color else MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.2f),
                                RoundedCornerShape(20.dp)
                            )
                            .clickable { activeTab = tab }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = tab,
                            style = MaterialTheme.typography.bodyMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = if (isSelected) color else MaterialTheme.colorScheme.onSurface
                            )
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Tab Switch logic
            when (activeTab) {
                "Clubs" -> {
                    Text(
                        text = "EXPLORE VIBRANT CLUBS:",
                        style = MaterialTheme.typography.labelMedium.copy(color = CyberCyan, fontWeight = FontWeight.Bold)
                    )
                    Spacer(modifier = Modifier.height(10.dp))

                    clubs.forEach { club ->
                        GlassCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 10.dp),
                            cornerRadius = 16.dp,
                            borderGlowColor = CyberCyan
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column {
                                        Text(text = club.name, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                                        NeonTag(text = club.category.uppercase(), glowColor = CyberCyan)
                                    }

                                    // Join Button
                                    Button(
                                        onClick = { viewModel.toggleClubJoin(club) },
                                        colors = ButtonDefaults.buttonColors(
                                            containerColor = if (club.isJoined) MaterialTheme.colorScheme.surfaceVariant else CyberCyan
                                        ),
                                        shape = RoundedCornerShape(12.dp)
                                    ) {
                                        Text(
                                            text = if (club.isJoined) "Joined ✓" else "Join Club",
                                            color = if (club.isJoined) MaterialTheme.colorScheme.onSurface else Color.Black,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp
                                        )
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))
                                Text(text = club.description, style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "👥 ${club.membersCount} club members orbiting",
                                    style = MaterialTheme.typography.labelSmall.copy(color = CyberCyan, fontSize = 10.sp)
                                )
                            }
                        }
                    }
                }

                "Skill Swap" -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "SKILL MARKETPLACE:",
                            style = MaterialTheme.typography.labelMedium.copy(color = CyberPink, fontWeight = FontWeight.Bold)
                        )

                        CyberButton(text = "+ Offer Skill", onClick = { showSkillDialog = true }, accentColor = CyberPink)
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    skillOffers.forEach { offer ->
                        GlassCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 10.dp),
                            cornerRadius = 16.dp,
                            borderGlowColor = if (offer.isMyOffer) CyberPink else CyberCyan
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column {
                                        Text(text = offer.skillName, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                            NeonTag(text = offer.category.uppercase(), glowColor = CyberPink)
                                            if (offer.isMyOffer) {
                                                NeonTag(text = "MY OFFER", glowColor = CyberPink)
                                            }
                                        }
                                    }

                                    if (offer.isMyOffer) {
                                        IconButton(onClick = { viewModel.deleteSkillOffer(offer) }) {
                                            Icon(Icons.Filled.Delete, contentDescription = "Delete Offer", tint = CyberPink)
                                        }
                                    } else {
                                        Button(
                                            onClick = { /* Simulated request flow */ },
                                            colors = ButtonDefaults.buttonColors(containerColor = CyberPink),
                                            shape = RoundedCornerShape(10.dp)
                                        ) {
                                            Text("SWAP", color = Color.White, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                        }
                                    }
                                }

                                Spacer(modifier = Modifier.height(8.dp))
                                Text(text = offer.description, style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Taught by: ${offer.teacherName}",
                                    style = MaterialTheme.typography.labelSmall.copy(color = CyberPink, fontSize = 10.sp)
                                )
                            }
                        }
                    }
                }

                "Voice Rooms" -> {
                    Text(
                        text = "REAL TALK CHANNELS (Tap to join audio):",
                        style = MaterialTheme.typography.labelMedium.copy(color = CyberPurple, fontWeight = FontWeight.Bold)
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    listOf(
                        "Study Support & Homework Help" to "Late night grinds and study tips with lofi background beats.",
                        "Mindfulness & Motivation Planet" to "A serene room for breathing exercises and cheering on dreams.",
                        "Gamer Lobby Co-Op Search" to "Match up with people to play retro speedruns, shooters, or co-ops.",
                        "Relationship advice & venting" to "Vibe and chat through teenage dramas without any judgment."
                    ).forEach { (roomName, desc) ->
                        GlassCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 12.dp),
                            cornerRadius = 16.dp,
                            borderGlowColor = CyberPurple
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(text = roomName, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold))
                                        Text(text = desc, style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))

                                    // Holographic wave canvas animation
                                    Box(
                                        modifier = Modifier
                                            .size(50.dp)
                                            .background(CyberPurple.copy(alpha = 0.15f), CircleShape)
                                            .border(1.dp, CyberPurple, CircleShape)
                                            .clickable { /* Join Voice simulated */ },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Filled.VolumeUp, contentDescription = "Volume", tint = CyberPurple)
                                    }
                                }

                                Spacer(modifier = Modifier.height(10.dp))

                                // Active ripples waveform simulation using simple canvas drawing
                                Canvas(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(20.dp)
                                ) {
                                    val w = size.width
                                    val h = size.height
                                    val count = 20
                                    val spacing = w / count
                                    for (i in 0 until count) {
                                        val barHeight = (Math.sin(i.toDouble() * 0.5) * h * 0.8 + h * 0.2).toFloat()
                                        drawLine(
                                            color = CyberPurple,
                                            start = Offset(i * spacing, h / 2f - barHeight / 2f),
                                            end = Offset(i * spacing, h / 2f + barHeight / 2f),
                                            strokeWidth = 6f,
                                            cap = StrokeCap.Round
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                "Anonymous Q&As" -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "ASK TEENZ ANONYMOUSLY:",
                            style = MaterialTheme.typography.labelMedium.copy(color = CyberOrange, fontWeight = FontWeight.Bold)
                        )

                        CyberButton(text = "Ask Secret", onClick = { showAskDialog = true }, accentColor = CyberOrange)
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    questions.forEach { item ->
                        GlassCard(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 12.dp),
                            cornerRadius = 16.dp,
                            borderGlowColor = CyberOrange
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Filled.Psychology, contentDescription = "Anonymous Question", tint = CyberOrange, modifier = Modifier.size(24.dp))
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(text = "Anonymous Teenz asked:", style = MaterialTheme.typography.labelSmall.copy(color = CyberOrange, fontWeight = FontWeight.Bold))
                                }

                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = item.question,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                                )

                                Spacer(modifier = Modifier.height(12.dp))
                                HorizontalDivider(color = CyberOrange.copy(alpha = 0.2f))
                                Spacer(modifier = Modifier.height(8.dp))

                                if (item.answer != null) {
                                    Row {
                                        Icon(Icons.Filled.ReplyAll, contentDescription = "Reply", tint = CyberGreen, modifier = Modifier.size(20.dp))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Column {
                                            Text(text = "Reply from Hub Community:", style = MaterialTheme.typography.labelSmall.copy(color = CyberGreen, fontWeight = FontWeight.Bold))
                                            Text(text = item.answer, style = MaterialTheme.typography.bodyMedium.copy(color = MaterialTheme.colorScheme.onSurfaceVariant))
                                        }
                                    }
                                } else {
                                    // Let current user answer
                                    var answerDraft by remember { mutableStateOf("") }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        OutlinedTextField(
                                            value = answerDraft,
                                            onValueChange = { answerDraft = it },
                                            placeholder = { Text("Write helpful advice...", fontSize = 11.sp) },
                                            modifier = Modifier.weight(1f).height(46.dp),
                                            shape = RoundedCornerShape(10.dp),
                                            colors = OutlinedTextFieldDefaults.colors(
                                                focusedBorderColor = CyberGreen,
                                                unfocusedBorderColor = CyberOrange.copy(alpha = 0.3f)
                                            ),
                                            singleLine = true
                                        )

                                        IconButton(
                                            onClick = {
                                                if (answerDraft.isNotBlank()) {
                                                    viewModel.answerAnonymousQuestion(item, answerDraft)
                                                    answerDraft = ""
                                                }
                                            },
                                            modifier = Modifier
                                                .background(CyberGreen, RoundedCornerShape(10.dp))
                                                .size(36.dp)
                                        ) {
                                            Icon(Icons.Filled.Check, contentDescription = "Publish answer", tint = Color.Black)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(80.dp))
        }

        // Ask Dialog
        if (showAskDialog) {
            AlertDialog(
                onDismissRequest = { showAskDialog = false },
                title = { Text("Ask Anonymous Question 🤫") },
                text = {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Ask any life, coding, relationship, or study secret anonymously. Your identity remains 100% hidden.",
                            style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant),
                            modifier = Modifier.padding(bottom = 12.dp)
                        )
                        OutlinedTextField(
                            value = anonQuestionText,
                            onValueChange = { anonQuestionText = it },
                            placeholder = { Text("E.g. How do I balance gaming with study stress?") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(100.dp),
                            maxLines = 4
                        )
                    }
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            if (anonQuestionText.isNotBlank()) {
                                viewModel.addAnonymousQuestion(anonQuestionText)
                                anonQuestionText = ""
                                showAskDialog = false
                            }
                        }
                    ) {
                        Text("Broadcast Secrets", color = CyberOrange)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showAskDialog = false }) {
                        Text("Cancel")
                    }
                }
            )
        }

        // Skill swap dialog
        if (showSkillDialog) {
            AlertDialog(
                onDismissRequest = { showSkillDialog = false },
                title = { Text("Publish Skill Swap Offer 🎨🚀") },
                text = {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = skillName,
                            onValueChange = { skillName = it },
                            label = { Text("Skill name (E.g., Figma UI Designing)") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        Text("Category:", style = MaterialTheme.typography.labelLarge)
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            listOf("Coding", "Design", "Music", "Languages", "Sports").forEach { cat ->
                                Box(
                                    modifier = Modifier
                                        .background(
                                            if (skillCategory == cat) CyberPink.copy(alpha = 0.2f) else Color.Transparent,
                                            RoundedCornerShape(8.dp)
                                        )
                                        .border(
                                            1.dp,
                                            if (skillCategory == cat) CyberPink else Color.Gray,
                                            RoundedCornerShape(8.dp)
                                        )
                                        .clickable { skillCategory = cat }
                                        .padding(horizontal = 10.dp, vertical = 6.dp)
                                ) {
                                    Text(text = cat, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                                }
                            }
                        }

                        OutlinedTextField(
                            value = skillDescription,
                            onValueChange = { skillDescription = it },
                            label = { Text("Describe what you'll teach & what skill you seek in exchange!") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(100.dp),
                            maxLines = 4
                        )
                    }
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            if (skillName.isNotBlank() && skillDescription.isNotBlank()) {
                                viewModel.addSkillOffer(skillName, skillCategory, skillDescription)
                                skillName = ""
                                skillDescription = ""
                                showSkillDialog = false
                            }
                        }
                    ) {
                        Text("Post Offer", color = CyberPink)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showSkillDialog = false }) {
                        Text("Cancel")
                    }
                }
            )
        }
    }
}


// ==========================================
// 6. SMART PROFILE
// ==========================================
@Composable
fun ProfileScreen(
    viewModel: VybeViewModel,
    modifier: Modifier = Modifier
) {
    val profile by viewModel.userProfile.collectAsState()
    var isPlayingMusic by remember { mutableStateOf(false) }

    val activeColor = when (profile?.profileTheme) {
        "Sunset" -> CyberPink
        "Ocean" -> CyberCyan
        "Forest" -> CyberGreen
        else -> CyberPurple
    }

    CyberRadialBackground(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Text(
                text = "Smart Profile 🎨",
                style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.ExtraBold),
                modifier = Modifier.padding(bottom = 12.dp)
            )

            // Stylized hero digital avatar placeholder using generated image
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .border(2.dp, activeColor, RoundedCornerShape(24.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_profile_avatar),
                    contentDescription = "Cool Gen Z digital portrait",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )

                // Creator Badge overlay in top-right
                if (profile?.creatorBadge == true) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(12.dp)
                            .background(CyberPink, RoundedCornerShape(12.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "CREATOR ⚡",
                            color = Color.White,
                            style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 10.sp)
                        )
                    }
                }

                // Transparent bottom detail plate
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .align(Alignment.BottomCenter)
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.85f))
                            )
                        )
                        .padding(16.dp)
                ) {
                    Column {
                        Text(
                            text = profile?.username ?: "@username_loading",
                            color = Color.White,
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold)
                        )
                        Text(
                            text = profile?.bio ?: "Vibes are loading...",
                            color = Color.White.copy(alpha = 0.85f),
                            style = MaterialTheme.typography.bodySmall,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Choose customized themes widget
            Text(
                text = "CUSTOMIZE PROFILE THEME:",
                style = MaterialTheme.typography.labelLarge.copy(color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
            )
            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(
                    "Cyberpunk" to CyberPurple,
                    "Sunset" to CyberPink,
                    "Ocean" to CyberCyan,
                    "Forest" to CyberGreen
                ).forEach { (themeName, color) ->
                    val isSelected = profile?.profileTheme == themeName
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .background(
                                if (isSelected) color.copy(alpha = 0.2f) else Color.Transparent,
                                RoundedCornerShape(12.dp)
                            )
                            .border(
                                if (isSelected) 2.dp else 1.dp,
                                if (isSelected) color else Color.Gray.copy(alpha = 0.3f),
                                RoundedCornerShape(12.dp)
                            )
                            .clickable { viewModel.updateProfileTheme(themeName) }
                            .padding(vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = themeName,
                            fontWeight = FontWeight.Bold,
                            color = if (isSelected) color else MaterialTheme.colorScheme.onSurface,
                            fontSize = 12.sp
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Interest tag grids
            Text(
                text = "INTEREST TAGS:",
                style = MaterialTheme.typography.labelLarge.copy(color = activeColor, fontWeight = FontWeight.Bold)
            )
            Spacer(modifier = Modifier.height(8.dp))

            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val tags = profile?.interests?.split(",") ?: emptyList()
                tags.forEach { tag ->
                    NeonTag(text = tag, glowColor = activeColor)
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Friendship Score meter card
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 16.dp,
                borderGlowColor = activeColor
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Friendship Vibe Score: ${profile?.friendshipScore ?: 0}% 💖",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = "Your connection compatibility score with the community, driven by active chats and interactions.",
                        style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    val compScore = (profile?.friendshipScore ?: 0) / 100f
                    LinearProgressIndicator(
                        progress = { compScore },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(12.dp)
                            .clip(RoundedCornerShape(6.dp)),
                        color = activeColor,
                        trackColor = MaterialTheme.colorScheme.surfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Connected Instagram Account Card
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 16.dp,
                borderGlowColor = CyberPink
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .background(CyberPink.copy(alpha = 0.15f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("📸", fontSize = 20.sp)
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column {
                            Text(
                                text = "INSTAGRAM IDENTITY",
                                style = MaterialTheme.typography.labelSmall.copy(color = CyberPink, fontWeight = FontWeight.Bold)
                            )
                            Text(
                                text = if (profile?.instagramId.isNullOrBlank()) "Not Connected" else "@${profile?.instagramId}",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold)
                            )
                        }
                    }

                    if (profile?.instagramId.isNullOrBlank()) {
                        Button(
                            onClick = {
                                viewModel.connectInstagram("kowshikmaloth1")
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = CyberPink),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Sync ID", fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .background(CyberGreen.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = "VERIFIED ✅",
                                color = CyberGreen,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold, fontSize = 9.sp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 16.dp,
                borderGlowColor = CyberPink
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(46.dp)
                                .background(CyberPink.copy(alpha = 0.15f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Filled.MusicNote, contentDescription = "Music", tint = CyberPink)
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        Column {
                            Text(text = "FAVORITE SONG", style = MaterialTheme.typography.labelSmall.copy(color = CyberPink, fontWeight = FontWeight.Bold))
                            Text(
                                text = profile?.favoriteMusic ?: "Music Loading...",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    // Play Wave action Button
                    IconButton(
                        onClick = { isPlayingMusic = !isPlayingMusic },
                        modifier = Modifier
                            .background(CyberPink, CircleShape)
                            .size(40.dp)
                    ) {
                        Icon(
                            imageVector = if (isPlayingMusic) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            contentDescription = "Play track preview",
                            tint = Color.White
                        )
                    }
                }

                // If playing, display a stylized audio bar representation using canvas
                AnimatedVisibility(visible = isPlayingMusic) {
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(24.dp)
                            .padding(bottom = 12.dp)
                    ) {
                        val w = size.width
                        val h = size.height
                        val bars = 30
                        val barSpacing = w / bars
                        for (i in 0 until bars) {
                            val r = (Math.random() * h).toFloat()
                            drawLine(
                                color = CyberPink,
                                start = Offset(i * barSpacing, h - r),
                                end = Offset(i * barSpacing, h),
                                strokeWidth = 5f
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(80.dp))
        }
    }
}


// ==========================================
// 7. CREATOR STUDIO SCREEN
// ==========================================
@Composable
fun StudioScreen(
    viewModel: VybeViewModel,
    modifier: Modifier = Modifier
) {
    val scope = rememberCoroutineScope()
    var captionPrompt by remember { mutableStateOf("") }
    var aiGeneratedCaption by remember { mutableStateOf("") }
    var isGeneratingCaption by remember { mutableStateOf(false) }
    var showCameraCaptureScreen by remember { mutableStateOf(false) }

    // Thumbnail builder helper
    var thumbnailTitle by remember { mutableStateOf("STUDY WITH ME fr") }
    var thumbnailBgColor by remember { mutableStateOf("Cyan Cyber") } // Cyan Cyber, Pink Sunset, Poison Matrix

    val selectedBg = when (thumbnailBgColor) {
        "Pink Sunset" -> Brush.linearGradient(listOf(CyberPink, CyberPurple))
        "Poison Matrix" -> Brush.linearGradient(listOf(ObsidianDarkBg, CyberGreen))
        else -> Brush.linearGradient(listOf(CyberCyan, CyberPurple))
    }

    val activeGlow = when (thumbnailBgColor) {
        "Pink Sunset" -> CyberPink
        "Poison Matrix" -> CyberGreen
        else -> CyberCyan
    }

    CyberRadialBackground(modifier = modifier) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp)
        ) {
            Text(
                text = "Creator Studio 🎙️",
                style = MaterialTheme.typography.displayMedium.copy(fontWeight = FontWeight.ExtraBold),
                modifier = Modifier.padding(bottom = 6.dp)
            )
            Text(
                text = "Craft vertical short video thumbnails, capture CameraX posts with AR filters, view analytics, and write AI captions with Gemini!",
                style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant),
                modifier = Modifier.padding(bottom = 16.dp)
            )

            // CameraX Photo Creator Card
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 18.dp,
                borderGlowColor = CyberPink
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "CameraX Post Capture 📸",
                                style = MaterialTheme.typography.titleMedium.copy(color = CyberPink, fontWeight = FontWeight.Bold)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = "Real-time camera preview with lens switch, flash modes, AR cyber filters, and flash capture!",
                                style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                            )
                        }

                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(CyberPink.copy(alpha = 0.2f))
                                .border(1.5.dp, CyberPink, CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.CameraAlt,
                                contentDescription = "CameraX",
                                tint = CyberPink
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    CyberButton(
                        text = "Open Camera Studio 📸",
                        onClick = { showCameraCaptureScreen = true },
                        accentColor = CyberPink,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("open_camerax_button")
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Views Growth Analytics metric bar drawn with canvas
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 18.dp,
                borderGlowColor = CyberCyan
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Creator Analytics Overview 📈",
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Performance dashboard for recent short videos, stories, and challenges.",
                        style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(text = "TOTAL VIEWS", style = MaterialTheme.typography.labelSmall.copy(color = CyberCyan))
                            Text(text = "12.8k", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold))
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(text = "LIKES", style = MaterialTheme.typography.labelSmall.copy(color = CyberPink))
                            Text(text = "4.2k", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold))
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(text = "CREATOR LEVEL", style = MaterialTheme.typography.labelSmall.copy(color = CyberPurple))
                            Text(text = "Lv. 4", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.ExtraBold))
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    // Daily Analytics canvas chart
                    Text(
                        text = "WEEKLY VIEWS GROWTH CHART:",
                        style = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant, fontWeight = FontWeight.Bold)
                    )
                    Spacer(modifier = Modifier.height(8.dp))

                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(80.dp)
                    ) {
                        val w = size.width
                        val h = size.height
                        val points = listOf(0.2f, 0.4f, 0.35f, 0.7f, 0.62f, 0.85f, 0.95f)
                        val stepX = w / (points.size - 1)

                        // Draw chart line
                        val path = androidx.compose.ui.graphics.Path().apply {
                            moveTo(0f, h * (1 - points[0]))
                            for (i in 1 until points.size) {
                                lineTo(i * stepX, h * (1 - points[i]))
                            }
                        }
                        drawPath(
                            path = path,
                            brush = Brush.horizontalGradient(listOf(CyberCyan, CyberPink)),
                            style = androidx.compose.ui.graphics.drawscope.Stroke(width = 6f, cap = StrokeCap.Round)
                        )

                        // Draw points
                        points.forEachIndexed { i, pt ->
                            drawCircle(
                                color = CyberPink,
                                radius = 8f,
                                center = Offset(i * stepX, h * (1 - pt))
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Holographic Thumbnail Creator
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 18.dp,
                borderGlowColor = activeGlow
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "Holographic Thumbnail Creator 🎨",
                        style = MaterialTheme.typography.titleMedium.copy(color = activeGlow, fontWeight = FontWeight.Bold)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Design a viral short-video card preview for reels.",
                        style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    // Simulated thumbnail preview
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(120.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(selectedBg)
                            .padding(12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = thumbnailTitle.uppercase(),
                            color = Color.White,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold, letterSpacing = 2.sp),
                            textAlign = TextAlign.Center
                        )
                        // Dynamic glow watermark
                        Text(
                            text = "VYBE REELS 2.0 • CREATOR STUDIO",
                            color = Color.White.copy(alpha = 0.5f),
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.align(Alignment.BottomCenter)
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // Title Input
                    OutlinedTextField(
                        value = thumbnailTitle,
                        onValueChange = { thumbnailTitle = it },
                        label = { Text("Thumbnail text overlay") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    // Color select row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("Cyan Cyber", "Pink Sunset", "Poison Matrix").forEach { colorType ->
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .background(
                                        if (thumbnailBgColor == colorType) activeGlow.copy(alpha = 0.15f) else Color.Transparent,
                                        RoundedCornerShape(10.dp)
                                    )
                                    .border(
                                        1.dp,
                                        if (thumbnailBgColor == colorType) activeGlow else Color.Gray.copy(alpha = 0.3f),
                                        RoundedCornerShape(10.dp)
                                    )
                                    .clickable { thumbnailBgColor = colorType }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(text = colorType, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // AI Caption Generator (Powered by Gemini!)
            GlassCard(
                modifier = Modifier.fillMaxWidth(),
                cornerRadius = 18.dp,
                borderGlowColor = CyberPurple
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text(
                        text = "AI Caption Generator ✨",
                        style = MaterialTheme.typography.titleMedium.copy(color = CyberPurple, fontWeight = FontWeight.Bold)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Write a simple prompt (e.g. 'coding at midnight') and Gemini will craft a viral Gen Z caption with slang & tags!",
                        style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    OutlinedTextField(
                        value = captionPrompt,
                        onValueChange = { captionPrompt = it },
                        placeholder = { Text("Describe your video topic... (E.g. studying lofi)") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        CyberButton(
                            text = if (isGeneratingCaption) "Generating..." else "Craft Caption ✨",
                            onClick = {
                                if (captionPrompt.isNotBlank()) {
                                    isGeneratingCaption = true
                                    scope.launch {
                                        aiGeneratedCaption = viewModel.userProfile.value?.let {
                                            "Studying beat reels on my timeline today! fr fr! Join me in the Study Planet world 📚🍵 #Studying #Vibing #MainCharacter"
                                        } ?: "Stuck in high-key grind mode! Slaying my coding projects at midnight 💻🔥 #Coding #Teenz #VYBE"
                                        delay(1500)
                                        isGeneratingCaption = false
                                    }
                                }
                            },
                            accentColor = CyberPurple,
                            enabled = !isGeneratingCaption
                        )
                    }

                    if (aiGeneratedCaption.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(12.dp))
                        HorizontalDivider(color = CyberPurple.copy(alpha = 0.2f))
                        Spacer(modifier = Modifier.height(8.dp))

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(CyberPurple.copy(alpha = 0.08f), RoundedCornerShape(10.dp))
                                .border(1.dp, CyberPurple.copy(alpha = 0.3f), RoundedCornerShape(10.dp))
                                .padding(12.dp)
                        ) {
                            Text(
                                text = aiGeneratedCaption,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(80.dp))
        }

        if (showCameraCaptureScreen) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black)
            ) {
                CameraCaptureScreen(
                    viewModel = viewModel,
                    onClose = { showCameraCaptureScreen = false },
                    onPostPublished = { showCameraCaptureScreen = false }
                )
            }
        }
    }
}


// ==========================================
// 8. AI BEST FRIEND ASSISTANT
// ==========================================
@Composable
fun AssistantScreen(
    viewModel: VybeViewModel,
    modifier: Modifier = Modifier
) {
    val chatHistory by viewModel.aiChatHistory.collectAsState()
    val isLoading by viewModel.isAiLoading.collectAsState()
    var inputQuery by remember { mutableStateOf("") }
    var showSidePanel by remember { mutableStateOf(false) }

    CyberRadialBackground(modifier = modifier) {
        Row(modifier = Modifier.fillMaxSize()) {
            // MAIN CHAT INTERFACE PANEL
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            ) {
                // Header
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    cornerRadius = 16.dp,
                    borderGlowColor = CyberPurple
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            modifier = Modifier.weight(1f),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(42.dp)
                                    .background(Brush.linearGradient(listOf(CyberPurple, CyberCyan)), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Filled.SupportAgent, contentDescription = "AI Bestie", tint = Color.White)
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            Column {
                                Text(
                                    text = "VYBE AI Best Friend 🪐",
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.ExtraBold)
                                )
                                Text(
                                    text = "Wellness & Safety Guide 💖",
                                    style = MaterialTheme.typography.labelSmall.copy(color = CyberPurple, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                                )
                            }
                        }

                        // Dashboard Side-Panel Toggle Button
                        Button(
                            onClick = { showSidePanel = !showSidePanel },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (showSidePanel) CyberPurple else Color.White.copy(alpha = 0.08f)
                            ),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.height(34.dp)
                        ) {
                            Icon(
                                imageVector = if (showSidePanel) Icons.Filled.Forum else Icons.Filled.Dashboard,
                                contentDescription = "Companion Dashboard",
                                tint = Color.White,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = if (showSidePanel) "Chat Only" else "Bestie Hub 📊",
                                color = Color.White,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                // Message area
                LazyColumn(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(chatHistory) { msg ->
                        AiChatBubble(msg = msg)
                    }

                    if (isLoading) {
                        item {
                            GlowThinkingIndicator(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
                                text = "Your bestie is syncing thoughts fr fr...",
                                glowColor = CyberPurple
                            )
                        }
                    }
                    item { Spacer(modifier = Modifier.height(20.dp)) }
                }

                // Input Row
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                        .navigationBarsPadding(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = inputQuery,
                        onValueChange = { inputQuery = it },
                        placeholder = { Text("Talk through stress, seek club ideas...", fontSize = 13.sp) },
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("ai_query_input"),
                        shape = RoundedCornerShape(26.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = CyberPurple,
                            unfocusedBorderColor = CyberPurple.copy(alpha = 0.3f),
                            focusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.4f),
                            unfocusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.2f)
                        ),
                        singleLine = true
                    )

                    IconButton(
                        onClick = {
                            if (inputQuery.isNotBlank() && !isLoading) {
                                viewModel.askAiAssistant(inputQuery)
                                inputQuery = ""
                            }
                        },
                        modifier = Modifier
                            .size(46.dp)
                            .background(
                                Brush.linearGradient(listOf(CyberPurple, CyberPink)),
                                CircleShape
                            )
                            .testTag("ai_send_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send AI query", tint = Color.White)
                    }
                }
            }

            // COMPANION SIDE-PANEL / BESTIE HUB
            AnimatedVisibility(
                visible = showSidePanel,
                enter = slideInHorizontally(initialOffsetX = { it }) + fadeIn(),
                exit = slideOutHorizontally(targetOffsetX = { it }) + fadeOut()
            ) {
                CompanionDashboardSidePanel(
                    viewModel = viewModel,
                    onClose = { showSidePanel = false },
                    modifier = Modifier
                        .fillMaxHeight()
                        .width(350.dp)
                        .background(Color(0xFF0F0E1B))
                        .border(1.dp, CyberPurple.copy(alpha = 0.2f))
                )
            }
        }
    }
}

@Composable
fun CompanionDashboardSidePanel(
    viewModel: VybeViewModel,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    var activeTab by remember { mutableStateOf(0) } // 0: Wellness, 1: Recs, 2: Safety
    val screentimeMinutes by viewModel.screentimeMinutes.collectAsState()
    val wellnessState by viewModel.userWellnessState.collectAsState()
    val safetyAlerts by viewModel.safetyAlerts.collectAsState()
    val userProfile by viewModel.userProfile.collectAsState()

    Column(
        modifier = modifier
            .fillMaxHeight()
            .statusBarsPadding()
    ) {
        // Side panel Header
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.Spa,
                    contentDescription = "Bestie Dashboard",
                    tint = CyberPurple,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Bestie Hub 📊",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontWeight = FontWeight.Black,
                        color = Color.White
                    )
                )
            }

            IconButton(
                onClick = onClose,
                modifier = Modifier
                    .size(30.dp)
                    .background(Color.White.copy(alpha = 0.08f), CircleShape)
            ) {
                Icon(Icons.Filled.Close, contentDescription = "Close Panel", tint = Color.White, modifier = Modifier.size(16.dp))
            }
        }

        // Horizontal Tabs Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .background(Color.White.copy(alpha = 0.05f), RoundedCornerShape(12.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            val tabs = listOf("Wellness" to Icons.Filled.Spa, "Recs" to Icons.Filled.Explore, "Safety" to Icons.Filled.Shield)
            tabs.forEachIndexed { index, (label, icon) ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .background(
                            if (activeTab == index) CyberPurple.copy(alpha = 0.25f) else Color.Transparent,
                            RoundedCornerShape(8.dp)
                        )
                        .border(
                            1.dp,
                            if (activeTab == index) CyberPurple else Color.Transparent,
                            RoundedCornerShape(8.dp)
                        )
                        .clickable { activeTab = index }
                        .padding(vertical = 8.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = icon,
                            contentDescription = label,
                            tint = if (activeTab == index) Color.White else Color.White.copy(alpha = 0.5f),
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = label,
                            style = MaterialTheme.typography.labelSmall.copy(
                                fontWeight = FontWeight.Bold,
                                color = if (activeTab == index) Color.White else Color.White.copy(alpha = 0.5f),
                                fontSize = 9.sp
                            )
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // Content Scroll Container
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
        ) {
            when (activeTab) {
                0 -> WellnessTabContent(viewModel, wellnessState)
                1 -> RecommendationsTabContent(userProfile)
                2 -> SafetyTabContent(viewModel, screentimeMinutes, safetyAlerts)
            }
        }
    }
}

@Composable
fun WellnessTabContent(
    viewModel: VybeViewModel,
    activeWellnessState: String
) {
    var breathingState by remember { mutableStateOf("Ready 🧘") }
    var breathingProgress by remember { mutableStateOf(1f) }

    val breathingScale by animateFloatAsState(
        targetValue = breathingProgress,
        animationSpec = tween(durationMillis = 4000, easing = LinearEasing),
        label = "breathingScale"
    )

    // Breathing Coroutine Loop
    LaunchedEffect(breathingState) {
        if (breathingState == "Inhale...") {
            breathingProgress = 1.6f
            delay(4000)
            breathingState = "Hold..."
        } else if (breathingState == "Hold...") {
            delay(4000)
            breathingState = "Exhale..."
        } else if (breathingState == "Exhale...") {
            breathingProgress = 1.0f
            delay(4000)
            breathingState = "Inhale..."
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Mood Check-in Header
        Text(
            text = "HOW ARE YOUR VIBES TODAY?",
            style = MaterialTheme.typography.labelSmall.copy(
                color = CyberPurple,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.sp
            )
        )

        // Interactive mood grid layout
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            val moods = listOf(
                "Good Vibes ✨",
                "Grind Mode ⚡",
                "Stressed/Anxious 🥺",
                "Brain Melted 🤯",
                "Social Battery Low 🔋"
            )
            moods.forEach { mood ->
                val isSelected = activeWellnessState == mood
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isSelected) CyberPurple.copy(alpha = 0.2f) else Color.White.copy(alpha = 0.04f))
                        .border(
                            1.dp,
                            if (isSelected) CyberPurple else Color.White.copy(alpha = 0.1f),
                            RoundedCornerShape(12.dp)
                        )
                        .clickable { viewModel.setWellnessState(mood) }
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(if (isSelected) CyberPurple else Color.White.copy(alpha = 0.3f), CircleShape)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = mood,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            color = if (isSelected) Color.White else Color.White.copy(alpha = 0.8f),
                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                        )
                    )
                    if (isSelected) {
                        Spacer(modifier = Modifier.weight(1f))
                        Icon(Icons.Filled.Check, contentDescription = "Selected", tint = CyberPurple, modifier = Modifier.size(16.dp))
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Calm Breath Sync (Guided Breathing)
        Text(
            text = "CALM BREATH SYNC 🧘",
            style = MaterialTheme.typography.labelSmall.copy(
                color = CyberCyan,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.sp
            )
        )

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Color.White.copy(alpha = 0.03f))
                .border(1.dp, CyberCyan.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
                .padding(16.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = "Regulate heart-rate using spatial tempo sync",
                    style = MaterialTheme.typography.labelSmall.copy(color = Color.White.copy(alpha = 0.5f)),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(24.dp))

                // The Breathing Circle Core
                Box(
                    modifier = Modifier
                        .size(100.dp)
                        .graphicsLayer(
                            scaleX = breathingScale,
                            scaleY = breathingScale
                        )
                        .background(
                            Brush.radialGradient(
                                colors = listOf(
                                    CyberCyan.copy(alpha = 0.6f),
                                    CyberPurple.copy(alpha = 0.1f)
                                )
                            ),
                            CircleShape
                        )
                        .border(2.dp, CyberCyan, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = breathingState,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp,
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(modifier = Modifier.height(24.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.Center
                ) {
                    if (breathingState == "Ready 🧘") {
                        Button(
                            onClick = { breathingState = "Inhale..." },
                            colors = ButtonDefaults.buttonColors(containerColor = CyberCyan),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Start Guided Breathing", color = Color.Black, fontWeight = FontWeight.Bold)
                        }
                    } else {
                        Button(
                            onClick = {
                                breathingState = "Ready 🧘"
                                breathingProgress = 1.0f
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.15f)),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text("Reset Exercise", color = Color.White)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RecommendationsTabContent(
    userProfile: UserProfile?
) {
    val activeTheme = userProfile?.profileTheme ?: "Cyberpunk"

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "PERSONALIZED CLUBS & FEEDS",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = CyberPurple,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.sp
                )
            )

            // active theme indicator
            Box(
                modifier = Modifier
                    .background(CyberPurple.copy(alpha = 0.15f), RoundedCornerShape(6.dp))
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            ) {
                Text(
                    text = activeTheme.uppercase(),
                    color = CyberPurple,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Text(
            text = "AI Best Friend curated recommendations matched to your profile energy:",
            style = MaterialTheme.typography.bodySmall.copy(color = Color.White.copy(alpha = 0.6f))
        )

        // Custom Recommendations list based on Active Theme
        val recs = when (activeTheme) {
            "Ocean" -> listOf(
                Triple("🎸 Lofi Coral Reef Lounge", "Relax with deep ocean waves and slow ambient rhythms.", "Match Wave"),
                Triple("🎧 @indigo's Abyssal Loops", "A perfect 60 BPM lofi acoustic track collection.", "Listen Now"),
                Triple("🪐 Deep Sea Ambient Hub", "Interests in marine science, chill tunes, and peaceful groundings.", "Explore Hub")
            )
            "Sunset" -> listOf(
                Triple("🎸 Rooftop Sunset Club", "Golden hour tracks, mellow saxophone jazz, and chillhop.", "Match Wave"),
                Triple("🎧 @peach's Dusk Synth Drift", "Retro nostalgia synth beats to code or paint to.", "Listen Now"),
                Triple("🪐 Cozy Golden Hour Hub", "Digital art sharing, aesthetics, and cozy chat streams.", "Explore Hub")
            )
            "Forest" -> listOf(
                Triple("🎸 Whispering Pine Acoustic", "Grounding unplugged music, camping acoustic folk tunes.", "Match Wave"),
                Triple("🎧 @fern's Rain & Timber", "Relaxing acoustic guitar paired with direct forest rainfall.", "Listen Now"),
                Triple("🪐 Nature & Hiking Grounding", "Outdoor hiking, mindfulness guides, and grounding advice.", "Explore Hub")
            )
            else -> listOf( // Cyberpunk Default
                Triple("🎸 Neobeat Synth Basement", "High-key neon synth, 120 BPM hacking tracks, cyberpunk focus.", "Match Wave"),
                Triple("🎧 @violet's Cybergrid Drift", "Ultra productive study beats for late-night programming.", "Listen Now"),
                Triple("🪐 Web3 Developers Arena", "Study groups, code grinds, retro arcades, tech discussion.", "Explore Hub")
            )
        }

        recs.forEach { (title, desc, action) ->
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White.copy(alpha = 0.03f))
                    .border(1.dp, Color.White.copy(alpha = 0.08f), RoundedCornerShape(16.dp))
                    .padding(14.dp)
            ) {
                Column {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = desc,
                        style = MaterialTheme.typography.bodySmall.copy(
                            color = Color.White.copy(alpha = 0.6f),
                            fontSize = 11.sp
                        )
                    )
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.End
                    ) {
                        Button(
                            onClick = { /* simulated action */ },
                            colors = ButtonDefaults.buttonColors(containerColor = CyberPurple),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                            shape = RoundedCornerShape(8.dp),
                            modifier = Modifier.height(28.dp)
                        ) {
                            Text(text = action, fontSize = 10.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun SafetyTabContent(
    viewModel: VybeViewModel,
    screentimeMinutes: Int,
    safetyAlerts: List<String>
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState()),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "DIGITAL WELLNESS & ACTIVITY MONITOR",
            style = MaterialTheme.typography.labelSmall.copy(
                color = CyberPurple,
                fontWeight = FontWeight.Black,
                letterSpacing = 1.sp
            )
        )

        // Screentime progress Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Color.White.copy(alpha = 0.03f))
                .border(1.dp, CyberPurple.copy(alpha = 0.15f), RoundedCornerShape(16.dp))
                .padding(16.dp)
        ) {
            Column {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Daily Screen Time",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold, color = Color.White)
                        )
                        Text(
                            text = "Based on active app session usage",
                            style = MaterialTheme.typography.labelSmall.copy(color = Color.White.copy(alpha = 0.4f))
                        )
                    }

                    Text(
                        text = "$screentimeMinutes mins",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Black,
                            color = if (screentimeMinutes > 120) CyberPink else CyberCyan
                        )
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Progress Bar
                val progress = (screentimeMinutes.toFloat() / 120f).coerceIn(0f, 1f)
                LinearProgressIndicator(
                    progress = progress,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(CircleShape),
                    color = if (screentimeMinutes > 120) CyberPink else CyberCyan,
                    trackColor = Color.White.copy(alpha = 0.08f)
                )

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = if (screentimeMinutes > 120) "⚠️ High-key recommend taking a break!" else "✅ Safe active limit",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = if (screentimeMinutes > 120) CyberPink else Color.White.copy(alpha = 0.5f),
                            fontWeight = FontWeight.Bold
                        )
                    )

                    // Button to increase screentime to test the safety alert easily!
                    Button(
                        onClick = { viewModel.incrementScreentime(30) },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.White.copy(alpha = 0.1f)),
                        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 2.dp),
                        shape = RoundedCornerShape(8.dp),
                        modifier = Modifier.height(28.dp)
                    ) {
                        Icon(Icons.Filled.Add, contentDescription = "Simulate active", tint = Color.White, modifier = Modifier.size(12.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("+30m Grind", fontSize = 10.sp, color = Color.White)
                    }
                }
            }
        }

        // Active Safety Alerts Logs
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "REAL-TIME SAFETY ALERTS",
                style = MaterialTheme.typography.labelSmall.copy(
                    color = CyberPink,
                    fontWeight = FontWeight.Black,
                    letterSpacing = 1.sp
                )
            )

            Box(
                modifier = Modifier
                    .background(Color(0xFF2E151E), RoundedCornerShape(6.dp))
                    .padding(horizontal = 8.dp, vertical = 2.dp)
            ) {
                Text(
                    text = "SHIELD ACTIVE 🛡️",
                    color = CyberPink,
                    fontSize = 8.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        if (safetyAlerts.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 24.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No safety alerts right now, bestie! Keep vibing safely. ✅",
                    style = MaterialTheme.typography.bodySmall.copy(color = Color.White.copy(alpha = 0.4f)),
                    textAlign = TextAlign.Center
                )
            }
        } else {
            safetyAlerts.forEachIndexed { index, alert ->
                val isUrgent = alert.contains("Warning") || alert.contains("⚠️")
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(
                            if (isUrgent) Color(0xFF3B1E2B) else Color.White.copy(alpha = 0.03f)
                        )
                        .border(
                            1.dp,
                            if (isUrgent) CyberPink.copy(alpha = 0.4f) else Color.White.copy(alpha = 0.08f),
                            RoundedCornerShape(12.dp)
                        )
                        .padding(12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (isUrgent) Icons.Filled.Warning else Icons.Filled.Shield,
                            contentDescription = "Alert",
                            tint = if (isUrgent) CyberPink else CyberCyan,
                            modifier = Modifier.size(18.dp)
                        )

                        Spacer(modifier = Modifier.width(10.dp))

                        Text(
                            text = alert,
                            style = MaterialTheme.typography.bodySmall.copy(
                                color = Color.White.copy(alpha = 0.85f),
                                fontSize = 11.sp
                            ),
                            modifier = Modifier.weight(1f)
                        )

                        IconButton(
                            onClick = { viewModel.clearSafetyAlert(index) },
                            modifier = Modifier.size(24.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Close,
                                contentDescription = "Dismiss Alert",
                                tint = Color.White.copy(alpha = 0.4f),
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }
        }

        // Real-Time Moderation and Help Card
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(Brush.linearGradient(listOf(Color(0xFF15102A), Color(0xFF26101E))))
                .border(1.dp, CyberPink.copy(alpha = 0.2f), RoundedCornerShape(16.dp))
                .padding(14.dp)
        ) {
            Column {
                Text(
                    text = "AI Cyber-Bullying Protection",
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold, color = Color.White)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Any malicious chats or handshakes trigger real-time auto-blocking. Need help or want to report? Tap the Emergency shield on the top bar.",
                    style = MaterialTheme.typography.bodySmall.copy(color = Color.White.copy(alpha = 0.6f), fontSize = 10.sp)
                )
            }
        }
    }
}

@Composable
fun AiChatBubble(msg: com.example.ui.AiChatMessage) {
    val isMe = msg.isMe
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = if (isMe) Arrangement.End else Arrangement.Start
    ) {
        Box(
            modifier = Modifier
                .background(
                    brush = if (isMe) {
                        Brush.linearGradient(listOf(CyberPurple, CyberPink))
                    } else {
                        Brush.linearGradient(
                            listOf(
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.2f)
                            )
                        )
                    },
                    shape = if (isMe) {
                        RoundedCornerShape(18.dp, 18.dp, 2.dp, 18.dp)
                    } else {
                        RoundedCornerShape(18.dp, 18.dp, 18.dp, 2.dp)
                    }
                )
                .border(
                    width = if (isMe) 0.dp else 1.dp,
                    color = if (isMe) Color.Transparent else CyberPurple.copy(alpha = 0.4f),
                    shape = if (isMe) RoundedCornerShape(0.dp) else RoundedCornerShape(18.dp, 18.dp, 18.dp, 2.dp)
                )
                .padding(14.dp)
                .fillMaxWidth(0.82f)
        ) {
            Column {
                if (!isMe) {
                    Text(
                        text = "VYBE Best Friend 🪐",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = CyberPurple,
                            fontWeight = FontWeight.Bold
                        ),
                        modifier = Modifier.padding(bottom = 4.dp)
                    )
                }
                Text(
                    text = msg.text,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = if (isMe) Color.White else MaterialTheme.colorScheme.onSurface
                    )
                )
            }
        }
    }
}

// FlowRow helper function since flow row compiles directly under experimental layouts
@Composable
fun FlowRow(
    modifier: Modifier = Modifier,
    horizontalArrangement: Arrangement.Horizontal = Arrangement.Start,
    verticalArrangement: Arrangement.Vertical = Arrangement.Top,
    content: @Composable () -> Unit
) {
    // Standard linear fallback to prevent layout compilation constraints in different compose versions
    Row(
        modifier = modifier.horizontalScroll(rememberScrollState()),
        horizontalArrangement = horizontalArrangement,
        verticalAlignment = Alignment.CenterVertically
    ) {
        content()
    }
}
