package com.example.ui

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.ui.components.*
import com.example.ui.screens.*
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun MainScreen(
    viewModel: VybeViewModel = viewModel(),
    onThemeToggle: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var isLoggedIn by remember { mutableStateOf(false) }
    var selectedTab by remember { mutableStateOf(0) } // 0=Discover, 1=Chat, 2=Mood Planet, 3=Hubs, 4=Profile
    var showCreatorStudioOverlay by remember { mutableStateOf(false) }
    var showAiAssistantOverlay by remember { mutableStateOf(false) }

    // Onboarding Quick Sign-up state
    var usernameInput by remember { mutableStateOf("") }
    var selectedThemeOnboarding by remember { mutableStateOf("Cyberpunk") }
    var signupMethodSimulated by remember { mutableStateOf("") } // Instagram, Google, Apple
    var showEmergencyAlert by remember { mutableStateOf(false) }

    // Instagram sign-up Dialog state
    var showInstagramLoginDialog by remember { mutableStateOf(false) }
    var instagramIdInput by remember { mutableStateOf("") }
    var instagramPasswordInput by remember { mutableStateOf("") }
    var isInstagramAuthenticating by remember { mutableStateOf(false) }
    var instagramAuthStep by remember { mutableStateOf(0) }

    val activeGlow = when (selectedTab) {
        0 -> CyberCyan
        1 -> CyberPink
        2 -> CyberOrange
        3 -> CyberGreen
        else -> CyberPurple
    }

    if (!isLoggedIn) {
        // QUICK SIGN-UP LOGIN SCREEN
        CyberRadialBackground {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp)
                    .windowInsetsPadding(WindowInsets.safeDrawing),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                // Large visual hero illustration
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(140.dp)
                        .clip(RoundedCornerShape(16.dp))
                ) {
                    androidx.compose.foundation.Image(
                        painter = painterResource(id = R.drawable.img_vybe_hero),
                        contentDescription = "VYBE Hero banner",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = "VYBE",
                    style = MaterialTheme.typography.displayLarge.copy(
                        color = Color.White,
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = 2.sp
                    ),
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "Be Real. Be Heard. Be You.",
                    style = MaterialTheme.typography.labelMedium.copy(
                        color = CyberPink,
                        fontWeight = FontWeight.Bold,
                        letterSpacing = 2.sp
                    ),
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(bottom = 24.dp)
                )

                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 24.dp,
                    borderGlowColor = CyberPink
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "QUICK SIGN-UP",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontWeight = FontWeight.Bold,
                                color = CyberCyan
                            )
                        )
                        Spacer(modifier = Modifier.height(16.dp))

                        if (signupMethodSimulated.isEmpty()) {
                            // Social sign-up choices
                            Text(
                                text = "Choose a secure social portal to join instantly:",
                                style = MaterialTheme.typography.bodySmall,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(bottom = 12.dp)
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                // Instagram
                                Button(
                                    onClick = {
                                        showInstagramLoginDialog = true
                                        instagramIdInput = ""
                                        instagramPasswordInput = ""
                                        isInstagramAuthenticating = false
                                        instagramAuthStep = 0
                                    },
                                    modifier = Modifier.weight(1f).height(46.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = CyberPink),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("Instagram", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = Color.White)
                                }
                                // Google
                                Button(
                                    onClick = { signupMethodSimulated = "Google" },
                                    modifier = Modifier.weight(1f).height(46.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = CyberCyan),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("Google", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = Color.Black)
                                }
                                // Apple
                                Button(
                                    onClick = { signupMethodSimulated = "Apple" },
                                    modifier = Modifier.weight(1f).height(46.dp),
                                    colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("Apple", fontWeight = FontWeight.Bold, fontSize = 11.sp, color = Color.Black)
                                }
                            }
                        } else {
                            // Username creation & theme config
                            Text(
                                text = "Connected via $signupMethodSimulated!",
                                style = MaterialTheme.typography.labelSmall.copy(color = CyberGreen, fontWeight = FontWeight.Bold)
                            )
                            Spacer(modifier = Modifier.height(10.dp))

                            OutlinedTextField(
                                value = usernameInput,
                                onValueChange = { usernameInput = it },
                                label = { Text("Create Username") },
                                placeholder = { Text("E.g. @cyber_star") },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("onboarding_username_input"),
                                shape = RoundedCornerShape(12.dp),
                                singleLine = true
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            Text(
                                text = "Choose Profile Accent Vibe:",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold)
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                listOf("Cyberpunk", "Sunset", "Ocean").forEach { themeName ->
                                    val isSelected = selectedThemeOnboarding == themeName
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .background(
                                                if (isSelected) CyberPurple.copy(alpha = 0.2f) else Color.Transparent,
                                                RoundedCornerShape(8.dp)
                                            )
                                            .border(
                                                1.dp,
                                                if (isSelected) CyberPurple else Color.Gray,
                                                RoundedCornerShape(8.dp)
                                            )
                                            .clickable { selectedThemeOnboarding = themeName }
                                            .padding(vertical = 8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(text = themeName, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(20.dp))

                            CyberButton(
                                text = "Enter VYBE Universe 🚀",
                                onClick = {
                                    if (usernameInput.isNotBlank()) {
                                        scope.launch {
                                            val current = viewModel.userProfile.value
                                            if (current != null) {
                                                viewModel.saveProfile(
                                                    current.copy(
                                                        username = if (usernameInput.startsWith("@")) usernameInput else "@$usernameInput",
                                                        profileTheme = selectedThemeOnboarding
                                                    )
                                                )
                                            }
                                            isLoggedIn = true
                                        }
                                    }
                                },
                                modifier = Modifier.fillMaxWidth(),
                                testTag = "onboarding_submit"
                            )
                        }
                    }
                }
            }
        }
    } else {
        // AUTHENTICATED PLATFORM HUB
        Scaffold(
            topBar = {
                Box(
                    modifier = Modifier
                        .background(MaterialTheme.colorScheme.background)
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Title Logo with display design (Immersive UI brand styling)
                        Column {
                            Text(
                                text = "VIBE CHECK",
                                style = MaterialTheme.typography.labelSmall.copy(
                                    fontWeight = FontWeight.Bold,
                                    color = CyberCyan.copy(alpha = 0.8f),
                                    letterSpacing = 2.sp
                                )
                            )
                            Text(
                                text = "VYBE",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Black,
                                    color = activeGlow,
                                    letterSpacing = (-1).sp
                                )
                            )
                        }

                        // Top header Actions
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Creative Studio Launcher Icon
                            IconButton(
                                onClick = { showCreatorStudioOverlay = true },
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(
                                        CyberPink.copy(alpha = if (showCreatorStudioOverlay) 0.3f else 0.1f),
                                        CircleShape
                                    )
                                    .border(1.dp, CyberPink.copy(alpha = 0.4f), CircleShape)
                            ) {
                                Icon(Icons.Filled.VideoCameraFront, contentDescription = "Creator Studio", tint = CyberPink)
                            }

                            // Safety Emergency Tool Trigger Red Badge
                            IconButton(
                                onClick = { showEmergencyAlert = true },
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(Color.Red.copy(alpha = 0.15f), CircleShape)
                                    .border(1.dp, Color.Red, CircleShape)
                            ) {
                                Icon(Icons.Filled.Shield, contentDescription = "Emergency safety tools", tint = Color.Red)
                            }

                            // Dark / Light Theme Toggle
                            IconButton(
                                onClick = onThemeToggle,
                                modifier = Modifier
                                    .size(40.dp)
                                    .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)
                            ) {
                                Icon(
                                    imageVector = if (isSystemInDarkTheme()) Icons.Filled.LightMode else Icons.Filled.DarkMode,
                                    contentDescription = "Toggle theme"
                                )
                            }
                        }
                    }
                }
            },
            bottomBar = {
                val isDark = isSystemInDarkTheme()
                NavigationBar(
                    modifier = Modifier
                        .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                        .border(
                            width = 1.dp,
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    if (isDark) Color(0x1AFFFFFF) else Color(0x11000000), // border-white/10 in dark mode
                                    Color.Transparent
                                )
                            ),
                            shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp)
                        )
                        .windowInsetsPadding(WindowInsets.navigationBars),
                    containerColor = if (isDark) Color(0x99000000) else MaterialTheme.colorScheme.surface.copy(alpha = 0.85f),
                    tonalElevation = 0.dp
                ) {
                    // Discover
                    NavigationBarItem(
                        selected = selectedTab == 0,
                        onClick = { selectedTab = 0 },
                        icon = { Icon(Icons.Filled.Explore, contentDescription = "Discover Reels") },
                        label = { Text("Reels", fontSize = 11.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = CyberCyan,
                            selectedTextColor = CyberCyan,
                            indicatorColor = CyberCyan.copy(alpha = 0.15f)
                        )
                    )

                    // Safe Chat
                    NavigationBarItem(
                        selected = selectedTab == 1,
                        onClick = { selectedTab = 1 },
                        icon = { Icon(Icons.Filled.ChatBubble, contentDescription = "Safe Chat") },
                        label = { Text("Chat", fontSize = 11.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = CyberPink,
                            selectedTextColor = CyberPink,
                            indicatorColor = CyberPink.copy(alpha = 0.15f)
                        )
                    )

                    // Mood Planet
                    NavigationBarItem(
                        selected = selectedTab == 2,
                        onClick = { selectedTab = 2 },
                        icon = { Icon(Icons.Filled.Public, contentDescription = "Mood Planets") },
                        label = { Text("Planets", fontSize = 11.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = CyberOrange,
                            selectedTextColor = CyberOrange,
                            indicatorColor = CyberOrange.copy(alpha = 0.15f)
                        )
                    )

                    // Interest Hubs
                    NavigationBarItem(
                        selected = selectedTab == 3,
                        onClick = { selectedTab = 3 },
                        icon = { Icon(Icons.Filled.AutoAwesome, contentDescription = "Interest Hubs") },
                        label = { Text("Hubs", fontSize = 11.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = CyberGreen,
                            selectedTextColor = CyberGreen,
                            indicatorColor = CyberGreen.copy(alpha = 0.15f)
                        )
                    )

                    // Smart Profile
                    NavigationBarItem(
                        selected = selectedTab == 4,
                        onClick = { selectedTab = 4 },
                        icon = { Icon(Icons.Filled.AccountCircle, contentDescription = "Smart Profile") },
                        label = { Text("Profile", fontSize = 11.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = CyberPurple,
                            selectedTextColor = CyberPurple,
                            indicatorColor = CyberPurple.copy(alpha = 0.15f)
                        )
                    )
                }
            },
            floatingActionButton = {
                // Floating launcher icon for AI Assistant Bestie!
                FloatingActionButton(
                    onClick = { showAiAssistantOverlay = true },
                    containerColor = CyberPurple,
                    contentColor = Color.White,
                    shape = CircleShape,
                    modifier = Modifier
                        .scale(0.9f)
                        .padding(bottom = 12.dp)
                ) {
                    Icon(Icons.Filled.Psychology, contentDescription = "AI Assistant", modifier = Modifier.size(28.dp))
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                // Tab switcher mapping
                when (selectedTab) {
                    0 -> DiscoverScreen(viewModel = viewModel)
                    1 -> ChatScreen(viewModel = viewModel)
                    2 -> PlanetScreen(viewModel = viewModel)
                    3 -> HubsScreen(viewModel = viewModel)
                    else -> ProfileScreen(viewModel = viewModel)
                }

                // CREATOR STUDIO FULL-SCREEN OVERLAY
                AnimatedVisibility(
                    visible = showCreatorStudioOverlay,
                    enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                    exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.background)
                    ) {
                        StudioScreen(viewModel = viewModel)

                        // Close overlay button
                        IconButton(
                            onClick = { showCreatorStudioOverlay = false },
                            modifier = Modifier
                                .statusBarsPadding()
                                .padding(16.dp)
                                .align(Alignment.TopEnd)
                                .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)
                        ) {
                            Icon(Icons.Filled.Close, contentDescription = "Close Creator Studio")
                        }
                    }
                }

                // AI ASSISTANT FULL-SCREEN OVERLAY
                AnimatedVisibility(
                    visible = showAiAssistantOverlay,
                    enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                    exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(MaterialTheme.colorScheme.background)
                    ) {
                        AssistantScreen(viewModel = viewModel)

                        // Close overlay button
                        IconButton(
                            onClick = { showAiAssistantOverlay = false },
                            modifier = Modifier
                                .statusBarsPadding()
                                .padding(16.dp)
                                .align(Alignment.TopEnd)
                                .background(MaterialTheme.colorScheme.surfaceVariant, CircleShape)
                        ) {
                            Icon(Icons.Filled.Close, contentDescription = "Close Assistant")
                        }
                    }
                }
            }
        }

        // Safety Emergency Dialog popup
        if (showEmergencyAlert) {
            AlertDialog(
                onDismissRequest = { showEmergencyAlert = false },
                title = { Text("Emergency Safety System 🔒🛡️", color = Color.Red, fontWeight = FontWeight.Bold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "VYBE has 100% active zero-tolerance protection for teenz. Tap below to execute swift protection safety measures:",
                            style = MaterialTheme.typography.bodyMedium
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "1. AI Mod-Lock: Lock your private thread instantly from any incoming requests.\n" +
                                    "2. Freeze Orbit Location: Temporarily vanish your presence from friendship maps.\n" +
                                    "3. Stealth Block: Block and automatically report the recent sender to administrators.",
                            style = MaterialTheme.typography.bodySmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = { showEmergencyAlert = false },
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Red)
                    ) {
                        Text("Trigger Mod-Lock 🔒", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                },
                dismissButton = {
                    TextButton(onClick = { showEmergencyAlert = false }) {
                        Text("Dismiss")
                    }
                }
            )
        }

        // --- INSTAGRAM ID AUTH LOGIN DIALOG ---
        if (showInstagramLoginDialog) {
            androidx.compose.ui.window.Dialog(
                onDismissRequest = { if (!isInstagramAuthenticating) showInstagramLoginDialog = false }
            ) {
                GlassCard(
                    modifier = Modifier
                        .fillMaxWidth()
                        .wrapContentHeight()
                        .padding(16.dp),
                    cornerRadius = 24.dp,
                    borderGlowColor = CyberPink
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        if (!isInstagramAuthenticating) {
                            Text(
                                text = "📸",
                                fontSize = 42.sp,
                                modifier = Modifier.padding(bottom = 8.dp)
                            )
                            Text(
                                text = "Instagram Portal",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontWeight = FontWeight.Black,
                                    color = Color.White
                                )
                            )
                            Text(
                                text = "Secure login via OAuth Peer Sync",
                                style = MaterialTheme.typography.bodySmall.copy(
                                    color = Color.White.copy(alpha = 0.5f),
                                    fontSize = 11.sp
                                ),
                                modifier = Modifier.padding(bottom = 20.dp)
                            )

                            OutlinedTextField(
                                value = instagramIdInput,
                                onValueChange = { instagramIdInput = it },
                                label = { Text("Instagram ID / Username") },
                                placeholder = { Text("E.g. kowshikmaloth1") },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = CyberPink,
                                    unfocusedBorderColor = Color.White.copy(alpha = 0.3f),
                                    focusedLabelColor = CyberPink
                                ),
                                singleLine = true
                            )

                            Spacer(modifier = Modifier.height(12.dp))

                            OutlinedTextField(
                                value = instagramPasswordInput,
                                onValueChange = { instagramPasswordInput = it },
                                label = { Text("Password") },
                                placeholder = { Text("••••••••") },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(12.dp),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = CyberPink,
                                    unfocusedBorderColor = Color.White.copy(alpha = 0.3f),
                                    focusedLabelColor = CyberPink
                                ),
                                visualTransformation = androidx.compose.ui.text.input.PasswordVisualTransformation(),
                                singleLine = true
                            )

                            Spacer(modifier = Modifier.height(24.dp))

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                TextButton(
                                    onClick = { showInstagramLoginDialog = false },
                                    modifier = Modifier.weight(1.0f)
                                ) {
                                    Text("Cancel", color = Color.White.copy(alpha = 0.6f))
                                }

                                Button(
                                    onClick = {
                                        if (instagramIdInput.isNotBlank()) {
                                            isInstagramAuthenticating = true
                                            scope.launch {
                                                instagramAuthStep = 1
                                                delay(1000)
                                                instagramAuthStep = 2
                                                delay(1000)
                                                instagramAuthStep = 3
                                                delay(1000)

                                                val cleanId = if (instagramIdInput.startsWith("@")) instagramIdInput else "@$instagramIdInput"
                                                usernameInput = cleanId
                                                signupMethodSimulated = "Instagram"

                                                viewModel.connectInstagram(instagramIdInput)

                                                isInstagramAuthenticating = false
                                                showInstagramLoginDialog = false
                                            }
                                        }
                                    },
                                    enabled = instagramIdInput.isNotBlank(),
                                    colors = ButtonDefaults.buttonColors(containerColor = CyberPink),
                                    shape = RoundedCornerShape(12.dp),
                                    modifier = Modifier.weight(1.5f).height(46.dp)
                                ) {
                                    Text("Authenticate", fontWeight = FontWeight.Bold, color = Color.White)
                                }
                            }
                        } else {
                            Spacer(modifier = Modifier.height(16.dp))
                            CircularProgressIndicator(
                                color = CyberPink,
                                modifier = Modifier.size(48.dp)
                            )
                            Spacer(modifier = Modifier.height(24.dp))

                            val stepText = when (instagramAuthStep) {
                                1 -> "Connecting to Meta secure handshake gateway..."
                                2 -> "Validating encrypted login token & credentials..."
                                3 -> "Importing profile details & matching friends..."
                                else -> "Finalizing secure connection..."
                            }

                            Text(
                                text = stepText,
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 8.dp)
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                            Text(
                                text = "Please do not close this window",
                                style = MaterialTheme.typography.labelSmall.copy(color = Color.White.copy(alpha = 0.4f)),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }

        // --- ENCRYPTED VIDEO CALL OVERLAY ---
        val isVideoCallActive by viewModel.isVideoCallActive.collectAsState()
        AnimatedVisibility(
            visible = isVideoCallActive,
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
        ) {
            VideoCallOverlay(
                viewModel = viewModel,
                modifier = Modifier.fillMaxSize()
            )
        }

        // --- FRIEND-ONLY CALL BLOCKED DIALOG ---
        val videoCallError by viewModel.videoCallError.collectAsState()
        if (videoCallError != null) {
            AlertDialog(
                onDismissRequest = { viewModel.clearVideoCallError() },
                title = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Shield, contentDescription = "Shield", tint = CyberPink, modifier = Modifier.size(24.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Friend-Only Security 🛡️", color = Color.White, fontWeight = FontWeight.Bold)
                    }
                },
                text = {
                    Text(
                        text = videoCallError ?: "",
                        style = MaterialTheme.typography.bodyMedium.copy(color = Color.White.copy(alpha = 0.85f))
                    )
                },
                confirmButton = {
                    Button(
                        onClick = { viewModel.clearVideoCallError() },
                        colors = ButtonDefaults.buttonColors(containerColor = CyberPink)
                    ) {
                        Text("Got It", fontWeight = FontWeight.Bold, color = Color.White)
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            viewModel.toggleFriendOnlyCallMode()
                            viewModel.clearVideoCallError()
                        }
                    ) {
                        Text("Disable Friend-Only Filter", color = CyberCyan, fontWeight = FontWeight.Bold)
                    }
                },
                containerColor = Color(0xFF0F0E1B),
                titleContentColor = Color.White,
                textContentColor = Color.White.copy(alpha = 0.8f),
                shape = RoundedCornerShape(24.dp),
                modifier = Modifier.border(1.5.dp, CyberPink.copy(alpha = 0.4f), RoundedCornerShape(24.dp))
            )
        }
    }
}
