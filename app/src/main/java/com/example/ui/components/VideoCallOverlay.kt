package com.example.ui.components

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import coil.compose.AsyncImage
import com.example.ui.VybeViewModel
import com.example.ui.theme.CyberCyan
import com.example.ui.theme.CyberPink
import com.example.ui.theme.CyberPurple
import kotlinx.coroutines.delay

@OptIn(ExperimentalAnimationApi::class)
@Composable
fun VideoCallOverlay(
    viewModel: VybeViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val activeParticipant by viewModel.videoCallParticipant.collectAsState()
    val isMuted by viewModel.videoCallMuted.collectAsState()
    val isCameraOn by viewModel.videoCallCameraOn.collectAsState()
    val isScreenSharing by viewModel.videoCallScreenSharing.collectAsState()
    val isFriendOnlyMode by viewModel.isFriendOnlyCallMode.collectAsState()
    val verifiedFriends by viewModel.verifiedFriends.collectAsState()
    val isAiCallParticipantActive by viewModel.isAiCallParticipantActive.collectAsState()
    val aiCallLanguage by viewModel.aiCallLanguage.collectAsState()
    val aiCallSpeakingText by viewModel.aiCallSpeakingText.collectAsState()
    val isAiCallSpeaking by viewModel.isAiCallSpeaking.collectAsState()
    val isAiCallThinking by viewModel.isAiCallThinking.collectAsState()

    // Screen sharing simulated variables
    var activeShareFrame by remember { mutableStateOf(0) }
    LaunchedEffect(isScreenSharing) {
        if (isScreenSharing) {
            while (true) {
                delay(1200)
                activeShareFrame = (activeShareFrame + 1) % 4
            }
        }
    }

    // Permission state
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.CAMERA
            ) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { granted ->
            hasCameraPermission = granted
        }
    )

    // Trigger permission request on launch
    LaunchedEffect(Unit) {
        if (!hasCameraPermission) {
            permissionLauncher.launch(Manifest.permission.CAMERA)
        }
    }

    var customAiPromptText by remember { mutableStateOf("") }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF07050D))
    ) {
        // 1. MAIN FEED CONTAINER
        if (isScreenSharing) {
            // Screen Share simulation takes main stage
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF0F0E1B)),
                contentAlignment = Alignment.Center
            ) {
                // Background visual coding streams / charts
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp)
                        .padding(top = 100.dp, bottom = 180.dp),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "LIVE SCREEN SHARING STREAM 📲",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = CyberCyan,
                                fontWeight = FontWeight.Black,
                                fontFamily = FontFamily.Monospace
                            )
                        )
                        Text(
                            text = "FPS: 60 // RES: 1080p",
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = Color.White.copy(alpha = 0.5f),
                                fontFamily = FontFamily.Monospace
                            )
                        )
                    }

                    // Simulated screen sharing canvas
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .padding(vertical = 16.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color(0xFF131124))
                            .border(1.5.dp, CyberCyan.copy(alpha = 0.3f), RoundedCornerShape(20.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        AnimatedContent(
                            targetState = activeShareFrame,
                            transitionSpec = {
                                fadeIn() with fadeOut()
                            },
                            label = "screenShareFrame"
                        ) { frame ->
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                modifier = Modifier.padding(24.dp)
                            ) {
                                when (frame) {
                                    0 -> {
                                        Text("🪐 VYBE METAVERSE SOCIAL MAP", color = CyberCyan, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                        Spacer(modifier = Modifier.height(12.dp))
                                        Icon(Icons.Filled.Hub, contentDescription = "Map", tint = CyberCyan, modifier = Modifier.size(72.dp))
                                        Spacer(modifier = Modifier.height(12.dp))
                                        Text("Visualizing real-time orbital resonance with active matches...", color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp, textAlign = TextAlign.Center)
                                    }
                                    1 -> {
                                        Text("📊 LIVE COMPATIBILITY GRAPH", color = CyberPink, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                        Spacer(modifier = Modifier.height(12.dp))
                                        Icon(Icons.Filled.AutoAwesome, contentDescription = "Stats", tint = CyberPink, modifier = Modifier.size(72.dp))
                                        Spacer(modifier = Modifier.height(12.dp))
                                        Text("Alex & You: 98% Resonance Score on Music and Beats preferences!", color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp, textAlign = TextAlign.Center)
                                    }
                                    2 -> {
                                        Text("🎵 LO-FI AUDIO SYNC MATRIX", color = CyberPurple, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                        Spacer(modifier = Modifier.height(12.dp))
                                        Icon(Icons.Filled.GraphicEq, contentDescription = "Audio Matrix", tint = CyberPurple, modifier = Modifier.size(72.dp))
                                        Spacer(modifier = Modifier.height(12.dp))
                                        Text("Streaming spatial audio surround feeds over p2p nodes...", color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp, textAlign = TextAlign.Center)
                                    }
                                    else -> {
                                        Text("👾 RETRO METAVERSE ARCADE", color = Color.Yellow, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                                        Spacer(modifier = Modifier.height(12.dp))
                                        Icon(Icons.Filled.SportsEsports, contentDescription = "Game", tint = Color.Yellow, modifier = Modifier.size(72.dp))
                                        Spacer(modifier = Modifier.height(12.dp))
                                        Text("Syncing gameplay frames directly from simulated emulator...", color = Color.White.copy(alpha = 0.7f), fontSize = 12.sp, textAlign = TextAlign.Center)
                                    }
                                }
                            }
                        }
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color.White.copy(alpha = 0.05f), RoundedCornerShape(12.dp))
                            .border(1.dp, Color.White.copy(alpha = 0.1f), RoundedCornerShape(12.dp))
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Filled.Monitor, contentDescription = "Sharing State", tint = CyberCyan, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = "You are currently sharing your simulated spatial workbench feed.",
                            style = MaterialTheme.typography.bodySmall.copy(color = Color.White.copy(alpha = 0.8f))
                        )
                    }
                }
            }
        } else {
            // Normal call layout: Remote Participant Full-Screen Video Background
            Box(modifier = Modifier.fillMaxSize()) {
                AsyncImage(
                    model = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&q=80&w=600",
                    contentDescription = "Participant Video",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .blur(if (isCameraOn) 0.dp else 25.dp)
                )

                // Atmospheric neon gradient tint
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(
                                    Color.Black.copy(alpha = 0.5f),
                                    Color.Transparent,
                                    Color.Black.copy(alpha = 0.85f)
                                )
                            )
                        )
                )
            }
        }

        // 2. MAIN HEADER & FRIEND-ONLY SECURITY CONTROLS PANEL
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Main Top Badges Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Room Title
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .background(Color.Black.copy(alpha = 0.5f), RoundedCornerShape(20.dp))
                        .border(1.dp, CyberCyan.copy(alpha = 0.2f), RoundedCornerShape(20.dp))
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .background(if (isScreenSharing) CyberCyan else CyberPink, CircleShape)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (isScreenSharing) "VYBE SHARING LIVE" else "VYBE METAVERSE ROOM",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.5.sp
                        )
                    )
                }

                // Friend-Only Verification Shield Badge (Clickable to toggle setting directly in call)
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier
                        .background(
                            if (isFriendOnlyMode) Color(0xFF0D2418).copy(alpha = 0.8f) else Color(0xFF2E151E).copy(alpha = 0.8f),
                            RoundedCornerShape(20.dp)
                        )
                        .border(
                            1.dp,
                            if (isFriendOnlyMode) Color(0xFF1B8A4A) else CyberPink,
                            RoundedCornerShape(20.dp)
                        )
                        .clickable { viewModel.toggleFriendOnlyCallMode() }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = if (isFriendOnlyMode) Icons.Default.Shield else Icons.Default.LockOpen,
                        contentDescription = "Security Policy",
                        tint = if (isFriendOnlyMode) Color(0xFF2ECC71) else CyberPink,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (isFriendOnlyMode) "FRIEND-ONLY 🛡️" else "PUBLIC CALLS 🔓",
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = if (isFriendOnlyMode) Color(0xFF2ECC71) else CyberPink,
                            fontWeight = FontWeight.Bold,
                            fontSize = 9.sp
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Glassmorphism System Policy & Connection Detail Overlay Card
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.Black.copy(alpha = 0.45f))
                    .border(
                        1.dp,
                        Brush.linearGradient(
                            colors = listOf(
                                Color.White.copy(alpha = 0.12f),
                                Color.White.copy(alpha = 0.02f)
                            )
                        ),
                        RoundedCornerShape(16.dp)
                    )
                    .padding(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(
                                text = activeParticipant ?: "Anonymous Vyber",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontWeight = FontWeight.Black,
                                    color = Color.White
                                )
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            // Status badge indicating peer relationship
                            val isVerifiedFriend = verifiedFriends.any { 
                                it.equals(activeParticipant, ignoreCase = true) || 
                                (activeParticipant ?: "").contains(it, ignoreCase = true) 
                            }
                            Box(
                                modifier = Modifier
                                    .background(
                                        if (isVerifiedFriend) Color(0xFF0F3622) else Color(0xFF3B1E1E),
                                        RoundedCornerShape(6.dp)
                                    )
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            ) {
                                Text(
                                    text = if (isVerifiedFriend) "MUTUAL BESTIE ✅" else "UNVERIFIED PEER",
                                    color = if (isVerifiedFriend) Color(0xFF2ECC71) else CyberPink,
                                    fontSize = 8.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        
                        Text(
                            text = if (isFriendOnlyMode) {
                                "Secure Link Enforced: Mutual Instagram Friends Only."
                            } else {
                                "Unrestricted Mode Active. Anyone with your Vybe portal can call."
                            },
                            style = MaterialTheme.typography.labelSmall.copy(
                                color = Color.White.copy(alpha = 0.6f),
                                fontSize = 10.sp
                            )
                        )
                    }

                    // Simple quick button to toggle peer status
                    Switch(
                        checked = isFriendOnlyMode,
                        onCheckedChange = { viewModel.toggleFriendOnlyCallMode() },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color(0xFF2ECC71),
                            checkedTrackColor = Color(0xFF0F3622),
                            uncheckedThumbColor = CyberPink,
                            uncheckedTrackColor = Color(0xFF3B1E1E)
                        ),
                        modifier = Modifier.scale(0.8f)
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.Black.copy(alpha = 0.55f))
                    .border(
                        1.dp,
                        Brush.linearGradient(
                            colors = listOf(
                                CyberPurple.copy(alpha = 0.3f),
                                Color.White.copy(alpha = 0.02f)
                            )
                        ),
                        RoundedCornerShape(16.dp)
                    )
                    .padding(12.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Default.RecordVoiceOver,
                                contentDescription = "AI Companion",
                                tint = CyberPurple,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Column {
                                Text(
                                    text = "Multilingual Voice AI 🪐",
                                    style = MaterialTheme.typography.titleSmall.copy(
                                        fontWeight = FontWeight.Bold,
                                        color = Color.White,
                                        fontSize = 13.sp
                                    )
                                )
                                Text(
                                    text = "AI talks friendly in English, Hindi & Telugu!",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = Color.White.copy(alpha = 0.5f),
                                        fontSize = 9.sp
                                    )
                                )
                            }
                        }

                        // Toggle switch to invite/remove AI in call
                        Button(
                            onClick = { viewModel.toggleAiCallParticipant() },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (isAiCallParticipantActive) Color(0xFF3B1E1E) else CyberPurple
                            ),
                            shape = RoundedCornerShape(12.dp),
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                            modifier = Modifier.height(32.dp)
                        ) {
                            Text(
                                text = if (isAiCallParticipantActive) "Mute AI 🔇" else "Invite AI 🪐",
                                color = Color.White,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    AnimatedVisibility(visible = isAiCallParticipantActive) {
                        Column(modifier = Modifier.padding(top = 10.dp)) {
                            HorizontalDivider(color = Color.White.copy(alpha = 0.1f), thickness = 1.dp)
                            Spacer(modifier = Modifier.height(8.dp))

                            // Language Pill Selector
                            Text(
                                text = "SELECT AI LANGUAGE:",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = CyberCyan,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.5.sp,
                                    fontSize = 8.sp
                                )
                            )
                            Spacer(modifier = Modifier.height(6.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf("English", "Hindi", "Telugu").forEach { lang ->
                                    val isSelected = aiCallLanguage.equals(lang, ignoreCase = true)
                                    val flag = when (lang) {
                                        "Hindi" -> "🇮🇳"
                                        "Telugu" -> "🇮🇳"
                                        else -> "🇬🇧"
                                    }
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(if (isSelected) CyberPurple else Color.White.copy(alpha = 0.05f))
                                            .border(1.dp, if (isSelected) CyberPurple else Color.White.copy(alpha = 0.15f), RoundedCornerShape(8.dp))
                                            .clickable { viewModel.setAiCallLanguage(lang) }
                                            .padding(vertical = 6.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = "$lang $flag",
                                            color = if (isSelected) Color.White else Color.White.copy(alpha = 0.7f),
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            // Quick speak queries based on chosen language
                            Text(
                                text = "TAP TO CHAT / TEST AI VOICE:",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = CyberCyan,
                                    fontWeight = FontWeight.Bold,
                                    letterSpacing = 0.5.sp,
                                    fontSize = 8.sp
                                )
                            )
                            Spacer(modifier = Modifier.height(6.dp))

                            // Define contextual quick suggestions
                            val quickPhrases = when (aiCallLanguage.lowercase()) {
                                "hindi" -> listOf(
                                    "आज का दिन कैसा है?" to "आज का दिन कैसा है, बेस्टी?",
                                    "एक गाना सुझाओ" to "इस कॉल के लिए एक गाना बताओ!",
                                    "वेलनेस टिप दो ✨" to "मुझे एक सेहत की टिप दो!"
                                )
                                "telugu" -> listOf(
                                    "రోజు ఎలా ఉంది?" to "ఈ రోజు ఎలా ఉంది, బెస్టీ?",
                                    "పాట చెప్పు 🎧" to "ఈ కాల్ కోసం ఒక మంచి పాట చెప్పు!",
                                    "హెల్త్ టిప్ చెప్పు ✨" to "నాకు ఒక హెల్త్ టిప్ చెప్పు!"
                                )
                                else -> listOf(
                                    "How's your day?" to "How is your day, bestie?",
                                    "Suggest track 🎧" to "Suggest a lofi track for this call!",
                                    "Wellness tip ✨" to "Give me a digital wellness tip!"
                                )
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                quickPhrases.forEach { (label, query) ->
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(6.dp))
                                            .background(Color.White.copy(alpha = 0.08f))
                                            .border(0.5.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(6.dp))
                                            .clickable { viewModel.sendVoicePromptToAi(query) }
                                            .padding(vertical = 5.dp, horizontal = 4.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = label,
                                            color = Color.White,
                                            fontSize = 9.sp,
                                            fontWeight = FontWeight.Medium,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            // Custom speak query entry
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = customAiPromptText,
                                    onValueChange = { customAiPromptText = it },
                                    placeholder = {
                                        Text(
                                            text = when (aiCallLanguage.lowercase()) {
                                                "hindi" -> "यहाँ कुछ टाइप करें..."
                                                "telugu" -> "ఇక్కడ ఏదైనా టైప్ చేయండి..."
                                                else -> "Type to ask AI guest..."
                                            },
                                            fontSize = 10.sp,
                                            color = Color.White.copy(alpha = 0.4f)
                                        )
                                    },
                                    textStyle = MaterialTheme.typography.bodySmall.copy(color = Color.White, fontSize = 11.sp),
                                    colors = OutlinedTextFieldDefaults.colors(
                                        focusedBorderColor = CyberPurple,
                                        unfocusedBorderColor = Color.White.copy(alpha = 0.15f),
                                        focusedContainerColor = Color.Black.copy(alpha = 0.3f),
                                        unfocusedContainerColor = Color.Black.copy(alpha = 0.3f)
                                    ),
                                    singleLine = true,
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(42.dp),
                                    shape = RoundedCornerShape(10.dp)
                                )

                                Spacer(modifier = Modifier.width(8.dp))

                                IconButton(
                                    onClick = {
                                        if (customAiPromptText.isNotBlank()) {
                                            viewModel.sendVoicePromptToAi(customAiPromptText)
                                            customAiPromptText = ""
                                        }
                                    },
                                    modifier = Modifier
                                        .size(36.dp)
                                        .background(CyberPurple, RoundedCornerShape(10.dp))
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Send,
                                        contentDescription = "Speak to AI",
                                        tint = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // 3. PICTURE-IN-PICTURE (PIP) FLOATING FEEDS (TOP RIGHT SIDEBAR)
        Column(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(top = 180.dp, end = 16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
            horizontalAlignment = Alignment.End
        ) {
            // Self-Camera Feed (Local View Card)
            Box(
                modifier = Modifier
                    .size(width = 100.dp, height = 135.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.Black.copy(alpha = 0.5f))
                    .border(1.5.dp, CyberPink.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
                    .shadow(10.dp, RoundedCornerShape(16.dp))
            ) {
                if (isCameraOn && hasCameraPermission) {
                    CameraPreviewView(modifier = Modifier.fillMaxSize())
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color(0xFF151221)),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = if (!isCameraOn) Icons.Default.VideocamOff else Icons.Default.NoPhotography,
                                contentDescription = "Camera Disabled",
                                tint = Color.White.copy(alpha = 0.4f),
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = if (!isCameraOn) "Self-Cam Off" else "No Camera",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = Color.White.copy(alpha = 0.4f),
                                    fontSize = 8.sp
                                ),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
                
                // Overlay label
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(6.dp)
                        .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(4.dp))
                        .padding(horizontal = 4.dp, vertical = 2.dp)
                ) {
                    Text("You (Self)", color = Color.White, fontSize = 7.sp, fontWeight = FontWeight.Bold)
                }
            }

            // Remote Participant PIP (Only visible when Screen Sharing is ACTIVE, because sharing takes center)
            AnimatedVisibility(
                visible = isScreenSharing,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 100.dp, height = 135.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.Black.copy(alpha = 0.5f))
                        .border(1.5.dp, CyberCyan.copy(alpha = 0.6f), RoundedCornerShape(16.dp))
                        .shadow(10.dp, RoundedCornerShape(16.dp))
                ) {
                    AsyncImage(
                        model = "https://images.unsplash.com/photo-1534528741775-53994a69daeb?auto=format&fit=crop&q=80&w=300",
                        contentDescription = "Participant Video PIP",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )

                    // Overlay label
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(6.dp)
                            .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = (activeParticipant ?: "Alex").take(6) + "..",
                            color = Color.White,
                            fontSize = 7.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            // AI Best Friend PIP Card
            AnimatedVisibility(
                visible = isAiCallParticipantActive,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Box(
                    modifier = Modifier
                        .size(width = 100.dp, height = 135.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xFF130C2E), Color(0xFF07050D))
                            )
                        )
                        .border(1.5.dp, CyberPurple, RoundedCornerShape(16.dp))
                        .shadow(10.dp, RoundedCornerShape(16.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    // Pulsing animated gradient voice waves representing active AI
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        if (isAiCallThinking) {
                            BrainPulseAnimation(active = true)
                        } else {
                            // Pulse circle 1
                            val pulseScale1 by rememberInfiniteTransition().animateFloat(
                                initialValue = 0.8f,
                                targetValue = 1.3f,
                                animationSpec = infiniteRepeatable(
                                    animation = tween(1200, easing = LinearEasing),
                                    repeatMode = RepeatMode.Reverse
                                ),
                                label = "pulse_scale_1"
                            )
                            val pulseAlpha1 by rememberInfiniteTransition().animateFloat(
                                initialValue = 0.2f,
                                targetValue = 0.6f,
                                animationSpec = infiniteRepeatable(
                                    animation = tween(1200, easing = LinearEasing),
                                    repeatMode = RepeatMode.Reverse
                                ),
                                label = "pulse_alpha_1"
                            )

                            // Pulse circle 2
                            val pulseScale2 by rememberInfiniteTransition().animateFloat(
                                initialValue = 0.9f,
                                targetValue = if (isAiCallSpeaking) 1.6f else 1.2f,
                                animationSpec = infiniteRepeatable(
                                    animation = tween(if (isAiCallSpeaking) 700 else 1800, easing = LinearEasing),
                                    repeatMode = RepeatMode.Reverse
                                ),
                                label = "pulse_scale_2"
                            )
                            val pulseAlpha2 by rememberInfiniteTransition().animateFloat(
                                initialValue = 0.1f,
                                targetValue = if (isAiCallSpeaking) 0.8f else 0.4f,
                                animationSpec = infiniteRepeatable(
                                    animation = tween(if (isAiCallSpeaking) 700 else 1800, easing = LinearEasing),
                                    repeatMode = RepeatMode.Reverse
                                ),
                                label = "pulse_alpha_2"
                            )

                            Box(
                                modifier = Modifier
                                    .size(60.dp)
                                    .scale(pulseScale2)
                                    .background(CyberPurple.copy(alpha = pulseAlpha2), CircleShape)
                            )
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .scale(pulseScale1)
                                    .background(CyberCyan.copy(alpha = pulseAlpha1), CircleShape)
                            )

                            // Center solid icon
                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .background(Color.Black, CircleShape)
                                    .border(1.dp, Color.White.copy(alpha = 0.3f), CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.AutoAwesome,
                                    contentDescription = "AI Bestie",
                                    tint = if (isAiCallSpeaking) CyberPink else Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    // Pulsing/dancing 5-bar visual voice waveform
                    Row(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = 26.dp),
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val isWaving = isAiCallSpeaking || (aiCallSpeakingText != null && !aiCallSpeakingText.isNullOrBlank())
                        val transition = rememberInfiniteTransition(label = "voice_waveform")
                        
                        val heightsMultiplier = List(5) { index ->
                            val duration = when (index) {
                                0 -> 350
                                1 -> 500
                                2 -> 400
                                3 -> 600
                                else -> 450
                            }
                            if (isWaving) {
                                transition.animateFloat(
                                    initialValue = 0.15f,
                                    targetValue = 1.0f,
                                    animationSpec = infiniteRepeatable(
                                        animation = tween(durationMillis = duration, easing = FastOutSlowInEasing),
                                        repeatMode = RepeatMode.Reverse
                                    ),
                                    label = "bar_$index"
                                )
                            } else {
                                remember { mutableStateOf(0.15f) }
                            }
                        }

                        val barColors = listOf(
                            CyberPink,
                            CyberPurple,
                            CyberCyan,
                            CyberPurple,
                            CyberPink
                        )

                        heightsMultiplier.forEachIndexed { idx, heightMultiplierState ->
                            val multiplier = heightMultiplierState.value
                            val maxHeight = when (idx) {
                                0 -> 22.dp
                                1 -> 30.dp
                                2 -> 26.dp
                                3 -> 28.dp
                                else -> 20.dp
                            }
                            val calculatedHeight = maxHeight * multiplier
                            Box(
                                modifier = Modifier
                                    .width(3.dp)
                                    .height(calculatedHeight)
                                    .clip(RoundedCornerShape(50))
                                    .background(
                                        Brush.verticalGradient(
                                            colors = listOf(
                                                barColors[idx],
                                                barColors[idx].copy(alpha = 0.4f)
                                            )
                                        )
                                    )
                            )
                        }
                    }

                    // Top Status Overlay
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(6.dp)
                            .background(Color.Black.copy(alpha = 0.6f), RoundedCornerShape(4.dp))
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = when (aiCallLanguage) {
                                "Hindi" -> "HI 🇮🇳"
                                "Telugu" -> "TE 🇮🇳"
                                else -> "EN 🇬🇧"
                            },
                            color = Color.White,
                            fontSize = 7.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    // Bottom Label Overlay
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .padding(6.dp)
                            .background(
                                if (isAiCallThinking) CyberCyan.copy(alpha = 0.85f)
                                else if (isAiCallSpeaking) CyberPink.copy(alpha = 0.85f)
                                else CyberPurple.copy(alpha = 0.8f),
                                RoundedCornerShape(4.dp)
                            )
                            .padding(horizontal = 4.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = if (isAiCallThinking) "Thinking... 🧠" else if (isAiCallSpeaking) "Speaking..." else "AI Bestie 🪐",
                            color = Color.White,
                            fontSize = 7.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // 4. FLOATING CALL ACTION CONTROLS BAR (BOTTOM CONTAINER)
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(bottom = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            val aiCallSpeakingText by viewModel.aiCallSpeakingText.collectAsState()

            AnimatedVisibility(
                visible = isAiCallParticipantActive && aiCallSpeakingText != null,
                enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(0.9f)
                        .padding(bottom = 12.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(Color.Black.copy(alpha = 0.85f))
                        .border(1.5.dp, CyberPurple.copy(alpha = 0.8f), RoundedCornerShape(16.dp))
                        .padding(14.dp)
                ) {
                    Column {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(16.dp)
                                        .background(CyberPurple, CircleShape),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.AutoAwesome,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(10.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = "Vybe AI Bestie 🪐",
                                    style = MaterialTheme.typography.labelSmall.copy(
                                        color = CyberCyan,
                                        fontWeight = FontWeight.Bold
                                    )
                                )
                            }
                            // Small tag displaying selected language
                            Text(
                                text = "Speaking in $aiCallLanguage",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    color = Color.White.copy(alpha = 0.5f),
                                    fontSize = 8.sp,
                                    fontFamily = FontFamily.Monospace
                                )
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (isAiCallThinking) {
                                ThinkingDotsAnimation(dotColor = CyberCyan)
                            }
                            Text(
                                text = aiCallSpeakingText ?: "",
                                style = MaterialTheme.typography.bodyMedium.copy(
                                    color = Color.White,
                                    fontWeight = FontWeight.Medium,
                                    lineHeight = 18.sp
                                ),
                                modifier = Modifier.weight(1f, fill = false)
                            )
                        }
                    }
                }
            }

            // Audio wave pulse animation indicators
            Row(
                modifier = Modifier.padding(bottom = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                val transition = rememberInfiniteTransition(label = "bottom_audio_pulse")
                val isWaveActive = !isMuted || isAiCallSpeaking || (aiCallSpeakingText != null && !aiCallSpeakingText.isNullOrBlank())
                
                repeat(6) { i ->
                    val duration = when (i) {
                        0 -> 400
                        1 -> 550
                        2 -> 450
                        3 -> 600
                        4 -> 350
                        else -> 500
                    }
                    val heightMultiplier by if (isWaveActive) {
                        transition.animateFloat(
                            initialValue = 0.2f,
                            targetValue = 1.0f,
                            animationSpec = infiniteRepeatable(
                                animation = tween(durationMillis = duration, easing = FastOutSlowInEasing),
                                repeatMode = RepeatMode.Reverse
                            ),
                            label = "bottom_bar_$i"
                        )
                    } else {
                        remember { mutableStateOf(0.2f) }
                    }
                    
                    val maxHeight = when (i) {
                        0 -> 24.dp
                        1 -> 36.dp
                        2 -> 28.dp
                        3 -> 34.dp
                        4 -> 20.dp
                        else -> 30.dp
                    }
                    val currentHeight = if (isMuted && !isAiCallSpeaking) 4.dp else maxHeight * heightMultiplier

                    Box(
                        modifier = Modifier
                            .width(3.dp)
                            .height(currentHeight)
                            .background(
                                if (isMuted && !isAiCallSpeaking) Color.White.copy(alpha = 0.3f) 
                                else if (isAiCallSpeaking) CyberPink 
                                else CyberCyan, 
                                CircleShape
                            )
                    )
                }
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = if (isMuted && !isAiCallSpeaking) "Microphone Muted" 
                           else if (isAiCallSpeaking) "Vybe AI Speaking... 🎙️" 
                           else "Spatial Audio Synced 🎙️",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = if (isMuted && !isAiCallSpeaking) Color.White.copy(alpha = 0.4f) 
                                else if (isAiCallSpeaking) CyberPink 
                                else CyberCyan,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace,
                        fontSize = 9.sp
                    )
                )
            }

            // Central glassmorphic control row
            Row(
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .background(Color(0xFF0D0A1C).copy(alpha = 0.82f), RoundedCornerShape(32.dp))
                    .border(
                        1.dp,
                        Brush.linearGradient(
                            listOf(
                                Color.White.copy(alpha = 0.22f),
                                Color.White.copy(alpha = 0.05f)
                            )
                        ),
                        RoundedCornerShape(32.dp)
                    )
                    .shadow(12.dp, RoundedCornerShape(32.dp))
                    .padding(horizontal = 20.dp, vertical = 10.dp)
            ) {
                // Mic toggle
                IconButton(
                    onClick = { viewModel.toggleMute() },
                    modifier = Modifier
                        .size(46.dp)
                        .background(
                            if (isMuted) Color.White.copy(alpha = 0.1f) else CyberCyan.copy(alpha = 0.15f),
                            CircleShape
                        )
                        .border(1.dp, if (isMuted) Color.White.copy(alpha = 0.2f) else CyberCyan, CircleShape)
                ) {
                    Icon(
                        imageVector = if (isMuted) Icons.Default.MicOff else Icons.Default.Mic,
                        contentDescription = "Mute Microphone",
                        tint = if (isMuted) Color.White else CyberCyan,
                        modifier = Modifier.size(20.dp)
                    )
                }

                // Camera toggle
                IconButton(
                    onClick = { viewModel.toggleCamera() },
                    modifier = Modifier
                        .size(46.dp)
                        .background(
                            if (!isCameraOn) Color.White.copy(alpha = 0.1f) else CyberPurple.copy(alpha = 0.15f),
                            CircleShape
                        )
                        .border(1.dp, if (!isCameraOn) Color.White.copy(alpha = 0.2f) else CyberPurple, CircleShape)
                ) {
                    Icon(
                        imageVector = if (isCameraOn) Icons.Default.Videocam else Icons.Default.VideocamOff,
                        contentDescription = "Toggle Camera",
                        tint = if (isCameraOn) CyberPurple else Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }

                // Screen Share toggle (Requested Feature)
                IconButton(
                    onClick = { viewModel.toggleScreenSharing() },
                    modifier = Modifier
                        .size(46.dp)
                        .background(
                            if (isScreenSharing) CyberCyan.copy(alpha = 0.25f) else Color.White.copy(alpha = 0.08f),
                            CircleShape
                        )
                        .border(
                            1.dp,
                            if (isScreenSharing) CyberCyan else Color.White.copy(alpha = 0.2f),
                            CircleShape
                        )
                ) {
                    Icon(
                        imageVector = if (isScreenSharing) Icons.Default.StopScreenShare else Icons.Default.ScreenShare,
                        contentDescription = "Toggle Screen Sharing",
                        tint = if (isScreenSharing) CyberCyan else Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }

                // Divider line
                Box(
                    modifier = Modifier
                        .width(1.dp)
                        .height(24.dp)
                        .background(Color.White.copy(alpha = 0.2f))
                )

                // End call / Hangup
                IconButton(
                    onClick = { viewModel.endVideoCall() },
                    modifier = Modifier
                        .size(54.dp)
                        .background(
                            Brush.linearGradient(listOf(CyberPink, Color.Red)),
                            CircleShape
                        )
                        .shadow(8.dp, CircleShape)
                ) {
                    Icon(
                        imageVector = Icons.Default.CallEnd,
                        contentDescription = "End Call",
                        tint = Color.White,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }
        }
    }
}

// Standard scale used directly

@Composable
fun CameraPreviewView(
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val cameraProviderFuture = remember { ProcessCameraProvider.getInstance(context) }

    AndroidView(
        factory = { ctx ->
            PreviewView(ctx).apply {
                scaleType = PreviewView.ScaleType.FILL_CENTER
            }
        },
        modifier = modifier,
        update = { previewView ->
            cameraProviderFuture.addListener({
                val cameraProvider = cameraProviderFuture.get()
                val preview = Preview.Builder().build().also {
                    it.setSurfaceProvider(previewView.surfaceProvider)
                }

                val cameraSelector = CameraSelector.DEFAULT_FRONT_CAMERA

                try {
                    cameraProvider.unbindAll()
                    cameraProvider.bindToLifecycle(
                        lifecycleOwner,
                        cameraSelector,
                        preview
                    )
                } catch (e: Exception) {
                    e.printStackTrace()
                }
            }, ContextCompat.getMainExecutor(context))
        }
    )
}
