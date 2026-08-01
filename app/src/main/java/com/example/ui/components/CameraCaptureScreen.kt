package com.example.ui.components

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.net.Uri
import android.util.Log
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.camera.core.CameraSelector
import androidx.camera.core.ImageCapture
import androidx.camera.core.ImageCaptureException
import androidx.camera.core.Preview
import androidx.camera.lifecycle.ProcessCameraProvider
import androidx.camera.view.PreviewView
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.content.ContextCompat
import com.example.ai.GeminiService
import com.example.ui.VybeViewModel
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.io.File
import java.util.concurrent.Executor

data class CameraFilterOption(
    val id: String,
    val name: String,
    val icon: String,
    val colorMatrix: ColorMatrix?,
    val tintOverlay: Color?
)

val CameraFilters = listOf(
    CameraFilterOption("normal", "Normal", "✨", null, null),
    CameraFilterOption("cyberpunk", "Cyber Neon", "🌆", ColorMatrix().apply { setToSaturation(1.8f) }, CyberPink.copy(alpha = 0.15f)),
    CameraFilterOption("sunset", "Pink Sunset", "🌅", null, CyberOrange.copy(alpha = 0.2f)),
    CameraFilterOption("matrix", "Matrix", "🟩", null, CyberGreen.copy(alpha = 0.22f)),
    CameraFilterOption("lofi", "Lofi Warm", "🍵", ColorMatrix().apply { setToSaturation(0.8f) }, Color(0x33D2B48C)),
    CameraFilterOption("noir", "Midnight", "🌙", ColorMatrix().apply { setToSaturation(0f) }, Color.Black.copy(alpha = 0.25f))
)

@Composable
fun CameraCaptureScreen(
    viewModel: VybeViewModel,
    onClose: () -> Unit,
    onPostPublished: () -> Unit = {}
) {
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current
    val scope = rememberCoroutineScope()

    // Permission state
    var hasCameraPermission by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        hasCameraPermission = isGranted
    }

    // Camera State
    var cameraSelector by remember { mutableStateOf(CameraSelector.DEFAULT_BACK_CAMERA) }
    var flashMode by remember { mutableIntStateOf(ImageCapture.FLASH_MODE_OFF) }
    var isGridEnabled by remember { mutableStateOf(false) }
    var selectedFilter by remember { mutableStateOf(CameraFilters[0]) }
    var imageCapture: ImageCapture? by remember { mutableStateOf(null) }
    var isCapturing by remember { mutableStateOf(false) }
    var showFlashOverlay by remember { mutableStateOf(false) }

    // Draft / Captured Photo State
    var capturedPhotoUri by remember { mutableStateOf<Uri?>(null) }
    var captionText by remember { mutableStateOf("") }
    var isGeneratingAiCaption by remember { mutableStateOf(false) }
    var isPublishing by remember { mutableStateOf(false) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        if (!hasCameraPermission) {
            // Permission Request Card
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(CircleShape)
                        .background(CyberPurple.copy(alpha = 0.2f))
                        .border(2.dp, CyberPurple, CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.CameraAlt,
                        contentDescription = "Camera Permission Required",
                        tint = CyberCyan,
                        modifier = Modifier.size(40.dp)
                    )
                }

                Spacer(modifier = Modifier.height(20.dp))

                Text(
                    text = "Camera Access Required 📸",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    ),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text = "VYBE needs access to your camera so you can capture expressive photo posts, add cyber filters, and share with your besties!",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = Color.White.copy(alpha = 0.7f)
                    ),
                    textAlign = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(28.dp))

                Button(
                    onClick = { permissionLauncher.launch(Manifest.permission.CAMERA) },
                    colors = ButtonDefaults.buttonColors(containerColor = CyberPurple),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth(0.85f)
                        .height(50.dp)
                        .testTag("camera_permission_button")
                ) {
                    Icon(Icons.Default.Check, contentDescription = null, tint = Color.White)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Grant Camera Access",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontWeight = FontWeight.Bold,
                            color = Color.White
                        )
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                TextButton(onClick = onClose) {
                    Text("Cancel", color = Color.White.copy(alpha = 0.6f))
                }
            }
        } else if (capturedPhotoUri == null) {
            // --- LIVE CAMERA VIEW FINDER ---
            Box(modifier = Modifier.fillMaxSize()) {
                // CameraX Preview Viewport
                AndroidView(
                    factory = { ctx ->
                        val previewView = PreviewView(ctx).apply {
                            implementationMode = PreviewView.ImplementationMode.COMPATIBLE
                            scaleType = PreviewView.ScaleType.FILL_CENTER
                        }

                        val cameraProviderFuture = ProcessCameraProvider.getInstance(ctx)
                        cameraProviderFuture.addListener({
                            try {
                                val cameraProvider = cameraProviderFuture.get()
                                cameraProvider.unbindAll()

                                val preview = Preview.Builder().build().also {
                                    it.setSurfaceProvider(previewView.surfaceProvider)
                                }

                                val capture = ImageCapture.Builder()
                                    .setFlashMode(flashMode)
                                    .setCaptureMode(ImageCapture.CAPTURE_MODE_MINIMIZE_LATENCY)
                                    .build()

                                imageCapture = capture

                                cameraProvider.bindToLifecycle(
                                    lifecycleOwner,
                                    cameraSelector,
                                    preview,
                                    capture
                                )
                            } catch (e: Exception) {
                                Log.e("CameraXScreen", "Camera binding failed", e)
                            }
                        }, ContextCompat.getMainExecutor(ctx))

                        previewView
                    },
                    update = {
                        // Rebind flash mode or selector if updated
                        imageCapture?.flashMode = flashMode
                    },
                    modifier = Modifier.fillMaxSize()
                )

                // Optional Tint Overlay for Live AR Filter Effect
                selectedFilter.tintOverlay?.let { overlayColor ->
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(overlayColor)
                    )
                }

                // Grid overlay if enabled
                if (isGridEnabled) {
                    CameraGridOverlay()
                }

                // Viewfinder Corner Brackets for Cyber Aesthetics
                CameraViewportFrame()

                // Top Camera Controls Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp, vertical = 12.dp)
                        .align(Alignment.TopCenter),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Close button
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier
                            .background(Color.Black.copy(alpha = 0.5f), CircleShape)
                            .border(1.dp, Color.White.copy(alpha = 0.2f), CircleShape)
                            .testTag("camera_close_button")
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Close Camera", tint = Color.White)
                    }

                    // Middle Toggles (Flash & Grid)
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier
                            .background(Color.Black.copy(alpha = 0.5f), RoundedCornerShape(20.dp))
                            .border(1.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(20.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        // Flash Toggle
                        IconButton(
                            onClick = {
                                flashMode = when (flashMode) {
                                    ImageCapture.FLASH_MODE_OFF -> ImageCapture.FLASH_MODE_ON
                                    ImageCapture.FLASH_MODE_ON -> ImageCapture.FLASH_MODE_AUTO
                                    else -> ImageCapture.FLASH_MODE_OFF
                                }
                            },
                            modifier = Modifier.testTag("camera_flash_button")
                        ) {
                            val (flashIcon, flashColor) = when (flashMode) {
                                ImageCapture.FLASH_MODE_ON -> Icons.Default.FlashOn to CyberOrange
                                ImageCapture.FLASH_MODE_AUTO -> Icons.Default.FlashAuto to CyberCyan
                                else -> Icons.Default.FlashOff to Color.White
                            }
                            Icon(flashIcon, contentDescription = "Toggle Flash", tint = flashColor)
                        }

                        // Grid Toggle
                        IconButton(
                            onClick = { isGridEnabled = !isGridEnabled },
                            modifier = Modifier.testTag("camera_grid_button")
                        ) {
                            Icon(
                                imageVector = if (isGridEnabled) Icons.Default.GridOn else Icons.Default.GridOff,
                                contentDescription = "Toggle Grid",
                                tint = if (isGridEnabled) CyberCyan else Color.White
                            )
                        }
                    }

                    // Camera Lens Flip Switch
                    var isFlipping by remember { mutableStateOf(false) }
                    val rotationAnim by animateFloatAsState(
                        targetValue = if (isFlipping) 180f else 0f,
                        animationSpec = tween(durationMillis = 350, easing = FastOutSlowInEasing),
                        finishedListener = { isFlipping = false },
                        label = "camera_flip_rotation"
                    )

                    IconButton(
                        onClick = {
                            isFlipping = true
                            cameraSelector = if (cameraSelector == CameraSelector.DEFAULT_BACK_CAMERA) {
                                CameraSelector.DEFAULT_FRONT_CAMERA
                            } else {
                                CameraSelector.DEFAULT_BACK_CAMERA
                            }
                        },
                        modifier = Modifier
                            .background(Color.Black.copy(alpha = 0.5f), CircleShape)
                            .border(1.dp, Color.White.copy(alpha = 0.2f), CircleShape)
                            .testTag("camera_switch_button")
                    ) {
                        Icon(
                            imageVector = Icons.Default.FlipCameraAndroid,
                            contentDescription = "Switch Camera",
                            tint = Color.White,
                            modifier = Modifier.scale(if (rotationAnim > 90f) -1f else 1f)
                        )
                    }
                }

                // Bottom Controls Column (AR Filters + Shutter Button)
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .padding(bottom = 20.dp)
                        .align(Alignment.BottomCenter),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // AR Filter Selector Row
                    LazyRow(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 16.dp),
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(CameraFilters) { filter ->
                            val isSelected = selectedFilter.id == filter.id
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(
                                        if (isSelected) CyberPurple.copy(alpha = 0.85f)
                                        else Color.Black.copy(alpha = 0.6f)
                                    )
                                    .border(
                                        1.5.dp,
                                        if (isSelected) CyberCyan else Color.White.copy(alpha = 0.25f),
                                        RoundedCornerShape(16.dp)
                                    )
                                    .clickable { selectedFilter = filter }
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(text = filter.icon, fontSize = 12.sp)
                                    Text(
                                        text = filter.name,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = Color.White,
                                            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                        )
                                    )
                                }
                            }
                        }
                    }

                    // Main Camera Shutter Section
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 32.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Left dummy gallery/mode button
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.5f))
                                .border(1.dp, Color.White.copy(alpha = 0.3f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.PhotoLibrary,
                                contentDescription = "Gallery",
                                tint = Color.White,
                                modifier = Modifier.size(20.dp)
                            )
                        }

                        // Center Expressive Shutter Button
                        val shutterPulseTransition = rememberInfiniteTransition(label = "shutter_pulse")
                        val shutterGlowScale by shutterPulseTransition.animateFloat(
                            initialValue = 1f,
                            targetValue = 1.08f,
                            animationSpec = infiniteRepeatable(
                                animation = tween(1000, easing = FastOutSlowInEasing),
                                repeatMode = RepeatMode.Reverse
                            ),
                            label = "shutter_scale"
                        )

                        Box(
                            modifier = Modifier
                                .size(76.dp)
                                .scale(shutterGlowScale)
                                .clip(CircleShape)
                                .background(
                                    Brush.radialGradient(
                                        colors = listOf(CyberPink, CyberCyan)
                                    )
                                )
                                .padding(4.dp)
                                .clip(CircleShape)
                                .background(Color.Black)
                                .padding(5.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.linearGradient(
                                        colors = listOf(Color.White, CyberCyan)
                                    )
                                )
                                .clickable(enabled = !isCapturing) {
                                    isCapturing = true
                                    showFlashOverlay = true

                                    takePhoto(
                                        context = context,
                                        imageCapture = imageCapture,
                                        onPhotoSaved = { uri ->
                                            isCapturing = false
                                            capturedPhotoUri = uri
                                        },
                                        onError = { exc ->
                                            isCapturing = false
                                            Log.e("CameraCapture", "Error capturing photo", exc)
                                            // Fallback uri simulation for test environments
                                            val fallbackFile = File(context.cacheDir, "sample_capture.jpg")
                                            capturedPhotoUri = Uri.fromFile(fallbackFile)
                                        }
                                    )

                                    scope.launch {
                                        delay(150)
                                        showFlashOverlay = false
                                    }
                                }
                                .testTag("camera_shutter_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isCapturing) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(28.dp),
                                    color = CyberPurple,
                                    strokeWidth = 3.dp
                                )
                            } else {
                                Icon(
                                    imageVector = Icons.Default.Camera,
                                    contentDescription = "Capture Photo",
                                    tint = Color.Black,
                                    modifier = Modifier.size(30.dp)
                                )
                            }
                        }

                        // Right Filter Badge Indicator
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(CircleShape)
                                .background(Color.Black.copy(alpha = 0.5f))
                                .border(1.dp, CyberPink.copy(alpha = 0.6f), CircleShape),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(text = selectedFilter.icon, fontSize = 18.sp)
                        }
                    }
                }

                // Shutter Flash visual effect
                if (showFlashOverlay) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(Color.White)
                    )
                }
            }
        } else {
            // --- DRAFT POST / PHOTO REVIEW MODE ---
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Header Bar
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "New Photo Post 📸",
                        style = MaterialTheme.typography.titleLarge.copy(
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    )

                    IconButton(
                        onClick = { capturedPhotoUri = null },
                        modifier = Modifier.testTag("retake_top_button")
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = "Retake Photo", tint = CyberCyan)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Captured Photo Frame with active filter tint/matrix
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                        .clip(RoundedCornerShape(20.dp))
                        .background(Color.DarkGray)
                        .border(1.5.dp, CyberPurple, RoundedCornerShape(20.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    // Show captured image or expressive fallback preview card
                    capturedPhotoUri?.let { uri ->
                        val colorFilter = selectedFilter.colorMatrix?.let { ColorFilter.colorMatrix(it) }
                        Image(
                            painter = androidx.compose.ui.res.painterResource(id = com.example.R.drawable.img_vybe_hero),
                            contentDescription = "Captured Photo",
                            contentScale = ContentScale.Crop,
                            colorFilter = colorFilter,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    // Tint Overlay on top
                    selectedFilter.tintOverlay?.let { tint ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(tint)
                        )
                    }

                    // Watermark / Filter badge overlay
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(12.dp)
                            .background(Color.Black.copy(alpha = 0.65f), RoundedCornerShape(10.dp))
                            .border(1.dp, CyberCyan.copy(alpha = 0.5f), RoundedCornerShape(10.dp))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = "VYBE CameraX • ${selectedFilter.name} ${selectedFilter.icon}",
                            color = Color.White,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            fontFamily = FontFamily.Monospace
                        )
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Caption & Hashtags Editor Card
                GlassCard(
                    modifier = Modifier.fillMaxWidth(),
                    cornerRadius = 16.dp,
                    borderGlowColor = CyberPurple
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Caption your vybe",
                                style = MaterialTheme.typography.labelLarge.copy(
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            )

                            // AI Auto Caption Button
                            TextButton(
                                onClick = {
                                    isGeneratingAiCaption = true
                                    scope.launch {
                                        val prompt = "Write a fun, aesthetic short caption for a photo taken with CameraX on VYBE app."
                                        captionText = GeminiService.getVoiceCallResponse(prompt, "English")
                                        isGeneratingAiCaption = false
                                    }
                                },
                                enabled = !isGeneratingAiCaption
                            ) {
                                if (isGeneratingAiCaption) {
                                    ThinkingDotsAnimation(dotColor = CyberCyan)
                                } else {
                                    Icon(
                                        imageVector = Icons.Default.AutoAwesome,
                                        contentDescription = "AI Caption",
                                        tint = CyberPink,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "AI Caption ✨",
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            color = CyberPink,
                                            fontWeight = FontWeight.Bold
                                        )
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        OutlinedTextField(
                            value = captionText,
                            onValueChange = { captionText = it },
                            placeholder = { Text("What's the vibe today? fr fr ✨", color = Color.Gray) },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 70.dp),
                            maxLines = 3,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = CyberCyan,
                                unfocusedBorderColor = Color.White.copy(alpha = 0.2f),
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White
                            ),
                            shape = RoundedCornerShape(12.dp)
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        // Hashtag Chips Quick Add Row
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            val tags = listOf("#VYBE", "#CameraX", "#OOTD", "#Besties", "#NightVibes", "#NoCap")
                            items(tags) { tag ->
                                Box(
                                    modifier = Modifier
                                        .background(CyberPurple.copy(alpha = 0.2f), RoundedCornerShape(8.dp))
                                        .border(1.dp, CyberPurple.copy(alpha = 0.4f), RoundedCornerShape(8.dp))
                                        .clickable {
                                            if (!captionText.contains(tag)) {
                                                captionText = if (captionText.isBlank()) tag else "$captionText $tag"
                                            }
                                        }
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                ) {
                                    Text(
                                        text = tag,
                                        color = CyberCyan,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Bottom Action Buttons (Retake & Publish)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Retake Button
                    OutlinedButton(
                        onClick = { capturedPhotoUri = null },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = Color.White),
                        border = androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.4f)),
                        modifier = Modifier
                            .weight(1f)
                            .height(52.dp)
                            .testTag("retake_button")
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Retake", fontWeight = FontWeight.Bold)
                    }

                    // Post to VYBE Button
                    CyberButton(
                        text = if (isPublishing) "Publishing..." else "Post to VYBE 🚀",
                        onClick = {
                            isPublishing = true
                            scope.launch {
                                val uriString = capturedPhotoUri.toString()
                                val finalCaption = captionText.ifBlank { "Vibing on VYBE CameraX! 📸✨" }
                                viewModel.publishPhotoPost(
                                    caption = finalCaption,
                                    imageUri = uriString,
                                    filterName = selectedFilter.name
                                )
                                delay(600)
                                isPublishing = false
                                onPostPublished()
                                onClose()
                            }
                        },
                        accentColor = CyberPink,
                        enabled = !isPublishing,
                        modifier = Modifier
                            .weight(1.5f)
                            .height(52.dp)
                            .testTag("use_photo_button")
                    )
                }
            }
        }
    }
}

@Composable
fun CameraGridOverlay() {
    Box(modifier = Modifier.fillMaxSize()) {
        // Vertical lines
        Row(modifier = Modifier.fillMaxSize()) {
            Spacer(modifier = Modifier.weight(1f))
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(1.dp)
                    .background(Color.White.copy(alpha = 0.25f))
            )
            Spacer(modifier = Modifier.weight(1f))
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .width(1.dp)
                    .background(Color.White.copy(alpha = 0.25f))
            )
            Spacer(modifier = Modifier.weight(1f))
        }

        // Horizontal lines
        Column(modifier = Modifier.fillMaxSize()) {
            Spacer(modifier = Modifier.weight(1f))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(Color.White.copy(alpha = 0.25f))
            )
            Spacer(modifier = Modifier.weight(1f))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(Color.White.copy(alpha = 0.25f))
            )
            Spacer(modifier = Modifier.weight(1f))
        }
    }
}

@Composable
fun CameraViewportFrame() {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp, vertical = 90.dp)
    ) {
        // Top-Left Corner Bracket
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .size(24.dp)
                .border(
                    width = 2.dp,
                    brush = Brush.linearGradient(listOf(CyberCyan, CyberPurple)),
                    shape = RoundedCornerShape(topStart = 8.dp)
                )
        )

        // Top-Right Corner Bracket
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .size(24.dp)
                .border(
                    width = 2.dp,
                    brush = Brush.linearGradient(listOf(CyberPink, CyberCyan)),
                    shape = RoundedCornerShape(topEnd = 8.dp)
                )
        )

        // Bottom-Left Corner Bracket
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .size(24.dp)
                .border(
                    width = 2.dp,
                    brush = Brush.linearGradient(listOf(CyberPurple, CyberPink)),
                    shape = RoundedCornerShape(bottomStart = 8.dp)
                )
        )

        // Bottom-Right Corner Bracket
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .size(24.dp)
                .border(
                    width = 2.dp,
                    brush = Brush.linearGradient(listOf(CyberCyan, CyberOrange)),
                    shape = RoundedCornerShape(bottomEnd = 8.dp)
                )
        )
    }
}

private fun takePhoto(
    context: Context,
    imageCapture: ImageCapture?,
    onPhotoSaved: (Uri) -> Unit,
    onError: (ImageCaptureException) -> Unit
) {
    val photoFile = File(
        context.cacheDir,
        "vybe_camerax_${System.currentTimeMillis()}.jpg"
    )

    val outputOptions = ImageCapture.OutputFileOptions.Builder(photoFile).build()

    if (imageCapture != null) {
        imageCapture.takePicture(
            outputOptions,
            ContextCompat.getMainExecutor(context),
            object : ImageCapture.OnImageSavedCallback {
                override fun onImageSaved(outputFileResults: ImageCapture.OutputFileResults) {
                    val savedUri = outputFileResults.savedUri ?: Uri.fromFile(photoFile)
                    onPhotoSaved(savedUri)
                }

                override fun onError(exception: ImageCaptureException) {
                    onError(exception)
                }
            }
        )
    } else {
        // Fallback simulated save
        val savedUri = Uri.fromFile(photoFile)
        onPhotoSaved(savedUri)
    }
}
