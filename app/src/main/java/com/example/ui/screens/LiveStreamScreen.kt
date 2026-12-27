package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.CallEnd
import androidx.compose.material.icons.rounded.Cameraswitch
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Sensors
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.VideocamOff
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.R
import com.example.data.local.LiveChatMessageEntity
import com.example.data.local.LiveStreamEntity
import com.example.data.model.DemoProfile
import com.example.data.model.VirtualGift
import com.example.ui.components.AnimatedGiftBurstOverlay
import com.example.ui.components.Cyber3DButton
import com.example.ui.components.Cyber3DIconButton
import com.example.ui.components.CyberImageBackdrop
import com.example.ui.components.LiveCameraPreview
import com.example.ui.theme.CyberVoid
import com.example.ui.theme.LaserCrimson
import com.example.ui.theme.NeonAmber
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonMagenta
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private data class FloatingReaction(val id: Long, val emoji: String, val xPercent: Float)

/**
 * Full-screen Go Live setup + broadcast studio with real CameraX live camera preview,
 * front/back camera switching, CAMERA/RECORD_AUDIO runtime permissions, live viewer count,
 * real-time chat, emoji reaction bursts, and End Stream -> saves VOD.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GoLiveStudioScreen(
    activeStream: LiveStreamEntity?,
    chatMessages: List<LiveChatMessageEntity>,
    invitableMembers: List<DemoProfile> = emptyList(),
    glowIntensity: Float,
    onStartBroadcast: (title: String, category: String, isPrivate: Boolean, allowedViewerIds: List<String>) -> Unit,
    onEndBroadcast: (streamId: String) -> Unit,
    onSendChat: (streamId: String, text: String) -> Unit,
    onTickStream: (streamId: String, sendChat: Boolean) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onClose() }
    val context = LocalContext.current
    val lifecycleOwner = LocalLifecycleOwner.current

    var hasCamera by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        )
    }
    var hasMic by remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        )
    }
    var camEnabled by remember { mutableStateOf(true) }
    var micEnabled by remember { mutableStateOf(true) }
    var useFrontCamera by remember { mutableStateOf(true) }
    var cameraError by remember { mutableStateOf<String?>(null) }
    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Chill Chat") }
    var isPrivateStream by remember { mutableStateOf(false) }
    val invitedMemberIds = remember { mutableStateListOf<String>() }
    var permissionsAsked by remember { mutableStateOf(false) }

    // Re-check permissions if user returns from system app settings
    DisposableEffect(lifecycleOwner, context) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                hasCamera = ContextCompat.checkSelfPermission(
                    context, Manifest.permission.CAMERA
                ) == PackageManager.PERMISSION_GRANTED
                hasMic = ContextCompat.checkSelfPermission(
                    context, Manifest.permission.RECORD_AUDIO
                ) == PackageManager.PERMISSION_GRANTED
                if (hasCamera) cameraError = null
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        hasCamera = results[Manifest.permission.CAMERA] == true ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        hasMic = results[Manifest.permission.RECORD_AUDIO] == true ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        permissionsAsked = true
        if (hasCamera) cameraError = null
    }

    fun requestMediaPermissions() {
        permissionLauncher.launch(
            arrayOf(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO)
        )
    }

    // Prompt once on entering the studio so the camera feed lights up right away
    LaunchedEffect(Unit) {
        if (!hasCamera && !permissionsAsked) {
            permissionsAsked = true
            requestMediaPermissions()
        }
    }

    if (activeStream == null) {
        // Pre-Broadcast Setup Screen with live full-bleed camera preview behind controls
        Box(modifier = modifier.fillMaxSize().imePadding()) {
            if (hasCamera && camEnabled && cameraError == null) {
                LiveCameraPreview(
                    useFrontCamera = useFrontCamera,
                    onCameraError = { msg -> cameraError = msg },
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                CyberImageBackdrop(imageRes = R.drawable.img_cyber_corridor, scrimAlpha = 0.72f)
            }

            // Readability gradient over camera feed
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                CyberVoid.copy(alpha = 0.72f),
                                CyberVoid.copy(alpha = 0.18f),
                                CyberVoid.copy(alpha = 0.88f)
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text("GO LIVE STUDIO", style = MaterialTheme.typography.headlineSmall, color = LaserCrimson)
                        Text(
                            text = when {
                                hasCamera && camEnabled && cameraError == null -> if (useFrontCamera) "Front camera live preview" else "Back camera live preview"
                                cameraError != null -> cameraError.orEmpty()
                                hasCamera && !camEnabled -> "Camera paused"
                                else -> "Camera permission needed for live video"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = if (hasCamera && camEnabled && cameraError == null) NeonCyan else Color.White.copy(alpha = 0.82f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                        if (hasCamera) {
                            Cyber3DIconButton(
                                onClick = {
                                    cameraError = null
                                    useFrontCamera = !useFrontCamera
                                },
                                accentColor = NeonCyan,
                                containerColor = CyberVoid.copy(alpha = 0.75f),
                                glowIntensity = glowIntensity * 0.5f,
                                modifier = Modifier.testTag("go_live_flip_camera")
                            ) {
                                Icon(Icons.Rounded.Cameraswitch, contentDescription = "Switch camera", tint = NeonCyan)
                            }
                        }
                        IconButton(onClick = onClose, modifier = Modifier.testTag("go_live_close")) {
                            Surface(shape = CircleShape, color = CyberVoid.copy(alpha = 0.7f), modifier = Modifier.size(36.dp)) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Close studio", tint = Color.White)
                                }
                            }
                        }
                    }
                }

                // Only show permission prompt card when camera isn't live yet
                if (!hasCamera || !hasMic || cameraError != null) {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = CyberVoid.copy(alpha = 0.82f),
                        border = BorderStroke(1.5.dp, LaserCrimson.copy(alpha = 0.7f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = when {
                                    cameraError != null -> "Camera preview unavailable"
                                    !hasCamera -> "Turn on your camera"
                                    else -> "Enable microphone"
                                },
                                style = MaterialTheme.typography.titleSmall,
                                color = Color.White
                            )
                            Text(
                                text = cameraError ?: "Allow camera and microphone access to show your real video feed during the broadcast.",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.8f)
                            )
                            if (!hasCamera || !hasMic) {
                                OutlinedButton(
                                    onClick = { requestMediaPermissions() },
                                    border = BorderStroke(1.dp, NeonCyan),
                                    modifier = Modifier.testTag("go_live_permissions_button")
                                ) {
                                    Icon(Icons.Rounded.Videocam, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Allow Camera & Mic", color = NeonCyan)
                                }
                            }
                        }
                    }
                }

                Spacer(Modifier.weight(1f))

                // Quick preview controls over bottom panel
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = CyberVoid.copy(alpha = 0.78f),
                    border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.45f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = title,
                            onValueChange = { if (it.length <= 70) title = it },
                            label = { Text("Stream title", color = Color.White.copy(alpha = 0.8f)) },
                            placeholder = { Text("Late-night neon chat & Q&A", color = Color.White.copy(alpha = 0.5f)) },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                focusedBorderColor = NeonCyan,
                                unfocusedBorderColor = NeonCyan.copy(alpha = 0.45f)
                            ),
                            modifier = Modifier.fillMaxWidth().testTag("go_live_title_input")
                        )

                        Text("Category", style = MaterialTheme.typography.labelLarge, color = NeonCyan)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Chill Chat", "Music", "Gaming", "Q&A", "Studio Hang").forEach { opt ->
                                FilterChip(
                                    selected = category == opt,
                                    onClick = { category = opt },
                                    label = { Text(opt) },
                                    colors = FilterChipDefaults.filterChipColors(
                                        selectedContainerColor = NeonMagenta.copy(alpha = 0.25f),
                                        selectedLabelColor = NeonMagenta,
                                        labelColor = Color.White
                                    )
                                )
                            }
                        }

                        Text("Audience (Always Free)", style = MaterialTheme.typography.labelLarge, color = NeonCyan)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            FilterChip(
                                selected = !isPrivateStream,
                                onClick = { isPrivateStream = false },
                                leadingIcon = { Icon(Icons.Rounded.Public, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                label = { Text("Public") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = NeonCyan.copy(alpha = 0.25f),
                                    selectedLabelColor = NeonCyan,
                                    labelColor = Color.White
                                ),
                                modifier = Modifier.testTag("go_live_public_chip")
                            )
                            FilterChip(
                                selected = isPrivateStream,
                                onClick = { isPrivateStream = true },
                                leadingIcon = { Icon(Icons.Rounded.Lock, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                label = { Text("Private (${invitedMemberIds.size})") },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = NeonMagenta.copy(alpha = 0.28f),
                                    selectedLabelColor = NeonMagenta,
                                    labelColor = Color.White
                                ),
                                modifier = Modifier.testTag("go_live_private_chip")
                            )
                        }

                        if (isPrivateStream) {
                            Text(
                                text = "Choose invited member(s):",
                                style = MaterialTheme.typography.labelSmall,
                                color = Color.White.copy(alpha = 0.85f)
                            )
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                invitableMembers.forEach { member ->
                                    val selected = member.id in invitedMemberIds
                                    FilterChip(
                                        selected = selected,
                                        onClick = {
                                            if (selected) invitedMemberIds.remove(member.id)
                                            else invitedMemberIds.add(member.id)
                                        },
                                        leadingIcon = if (selected) {
                                            { Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(14.dp)) }
                                        } else null,
                                        label = { Text(member.name) },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = NeonMagenta.copy(alpha = 0.30f),
                                            selectedLabelColor = Color.White,
                                            labelColor = Color.White.copy(alpha = 0.85f)
                                        ),
                                        modifier = Modifier.testTag("invite_member_${member.id}")
                                    )
                                }
                            }
                        }

                        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
                            if (hasCamera) {
                                Cyber3DIconButton(
                                    onClick = { camEnabled = !camEnabled },
                                    accentColor = if (camEnabled) NeonCyan else LaserCrimson,
                                    containerColor = CyberVoid.copy(alpha = 0.8f),
                                    glowIntensity = glowIntensity * 0.45f
                                ) {
                                    Icon(
                                        if (camEnabled) Icons.Rounded.Videocam else Icons.Rounded.VideocamOff,
                                        contentDescription = "Toggle camera preview",
                                        tint = if (camEnabled) NeonCyan else LaserCrimson
                                    )
                                }
                            }
                            Cyber3DIconButton(
                                onClick = { micEnabled = !micEnabled },
                                accentColor = if (micEnabled && hasMic) NeonCyan else LaserCrimson,
                                containerColor = CyberVoid.copy(alpha = 0.8f),
                                glowIntensity = glowIntensity * 0.45f
                            ) {
                                Icon(
                                    if (micEnabled && hasMic) Icons.Rounded.Mic else Icons.Rounded.MicOff,
                                    contentDescription = "Toggle microphone",
                                    tint = if (micEnabled && hasMic) NeonCyan else LaserCrimson
                                )
                            }
                            Cyber3DButton(
                                onClick = {
                                    onStartBroadcast(
                                        title,
                                        category,
                                        isPrivateStream,
                                        if (isPrivateStream) invitedMemberIds.toList() else emptyList()
                                    )
                                },
                                enabled = !isPrivateStream || invitedMemberIds.isNotEmpty(),
                                accentColor = if (isPrivateStream) NeonMagenta else LaserCrimson,
                                secondaryAccent = NeonCyan,
                                faceColor = if (isPrivateStream) NeonMagenta else LaserCrimson,
                                lipColor = if (isPrivateStream) Color(0xFF6B0F4A) else Color(0xFF8C0D2E),
                                glowIntensity = glowIntensity,
                                modifier = Modifier.weight(1f).testTag("start_broadcast_button")
                            ) {
                                Icon(
                                    imageVector = if (isPrivateStream) Icons.Rounded.Lock else Icons.Rounded.Sensors,
                                    contentDescription = null,
                                    tint = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = if (isPrivateStream) "GO PRIVATE" else "GO LIVE",
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }
        }
    } else {
        LiveRoomView(
            stream = activeStream,
            isHost = true,
            isFollowing = false,
            chatMessages = chatMessages,
            hasCameraPermission = hasCamera,
            camEnabled = camEnabled,
            micEnabled = micEnabled,
            useFrontCamera = useFrontCamera,
            cameraError = cameraError,
            glowIntensity = glowIntensity,
            onToggleCam = { camEnabled = !camEnabled },
            onToggleMic = { micEnabled = !micEnabled },
            onFlipCamera = {
                cameraError = null
                useFrontCamera = !useFrontCamera
            },
            onCameraError = { cameraError = it },
            onRequestPermissions = { requestMediaPermissions() },
            onToggleFollow = {},
            onSendChat = { onSendChat(activeStream.id, it) },
            onTick = { sendChat -> onTickStream(activeStream.id, sendChat) },
            onExitOrEnd = {
                onEndBroadcast(activeStream.id)
                onClose()
            },
            modifier = modifier
        )
    }
}

/**
 * Watch Live Viewer + Host Live Room with real CameraX feed for hosts, front/back switch,
 * real-time viewer count, live chat, floating emoji reactions, direct Follow button, and End Stream VOD save.
 */
@Composable
fun LiveRoomView(
    stream: LiveStreamEntity,
    isHost: Boolean,
    isFollowing: Boolean,
    chatMessages: List<LiveChatMessageEntity>,
    hasCameraPermission: Boolean = false,
    camEnabled: Boolean = true,
    micEnabled: Boolean = true,
    useFrontCamera: Boolean = true,
    cameraError: String? = null,
    glowIntensity: Float,
    onToggleCam: () -> Unit = {},
    onToggleMic: () -> Unit = {},
    onFlipCamera: () -> Unit = {},
    onCameraError: (String) -> Unit = {},
    onRequestPermissions: () -> Unit = {},
    onToggleFollow: () -> Unit,
    onSendChat: (String) -> Unit,
    onTick: (sendSimulatedChat: Boolean) -> Unit,
    onExitOrEnd: () -> Unit,
    modifier: Modifier = Modifier,
    lastSentGift: VirtualGift? = null,
    onClearSentGift: () -> Unit = {},
    onOpenGiftPicker: (() -> Unit)? = null,
    onBookPrivateShow: (() -> Unit)? = null,
    privateShowCoins: Int = 500
) {
    BackHandler { onExitOrEnd() }
    var draft by remember { mutableStateOf("") }
    var tickCount by remember { mutableIntStateOf(0) }
    val reactions = remember { mutableStateListOf<FloatingReaction>() }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()

    LaunchedEffect(stream.id) {
        while (stream.isLive) {
            delay(3800)
            tickCount++
            onTick(tickCount % 2 == 0)
        }
    }

    LaunchedEffect(chatMessages.size) {
        if (chatMessages.isNotEmpty()) {
            listState.animateScrollToItem(chatMessages.lastIndex)
        }
    }

    fun emitEmoji(emoji: String) {
        val id = System.nanoTime()
        val xPct = (55..90).random() / 100f
        reactions.add(FloatingReaction(id, emoji, xPct))
        scope.launch {
            delay(1800)
            reactions.removeAll { it.id == id }
        }
    }

    Box(modifier = modifier.fillMaxSize().imePadding()) {
        if (isHost && hasCameraPermission && camEnabled && cameraError == null) {
            LiveCameraPreview(
                useFrontCamera = useFrontCamera,
                onCameraError = onCameraError,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            CyberImageBackdrop(
                imageRes = if (isHost) R.drawable.img_cyber_cube else R.drawable.img_cyber_corridor,
                scrimAlpha = if (camEnabled) 0.42f else 0.90f
            )
        }

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(CyberVoid.copy(alpha = 0.72f), Color.Transparent, CyberVoid.copy(alpha = 0.92f))
                    )
                )
        )

        // Floating Emoji Reactions Layer
        reactions.forEach { reaction ->
            FloatingEmojiBubble(reaction = reaction)
        }

        // Animated Virtual Gift Burst Layer
        AnimatedGiftBurstOverlay(
            gift = lastSentGift,
            recipientName = stream.hostName,
            onFinished = onClearSentGift
        )

        Column(modifier = Modifier.fillMaxSize().padding(14.dp)) {
            // Top HUD: LIVE badge, Host info, Viewer count, Follow button, Close/End
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(shape = RoundedCornerShape(8.dp), color = if (stream.isPrivate) NeonMagenta else LaserCrimson) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        if (stream.isPrivate) {
                            Icon(Icons.Rounded.Lock, contentDescription = "Private stream", tint = Color.White, modifier = Modifier.size(12.dp))
                        }
                        Text(
                            text = if (stream.isPrivate) "PRIVATE" else "LIVE",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = CyberVoid.copy(alpha = 0.8f),
                    border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.6f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Rounded.Visibility, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(14.dp))
                        Text("${stream.viewerCount}", style = MaterialTheme.typography.labelSmall, color = Color.White)
                    }
                }
                if (stream.giftCoinTotal > 0) {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = CyberVoid.copy(alpha = 0.8f),
                        border = BorderStroke(1.dp, NeonAmber.copy(alpha = 0.8f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(Icons.Rounded.CardGiftcard, contentDescription = null, tint = NeonAmber, modifier = Modifier.size(13.dp))
                            Text("%,d".format(stream.giftCoinTotal), style = MaterialTheme.typography.labelSmall, color = NeonAmber, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Spacer(Modifier.weight(1f))
                if (!isHost) {
                    Cyber3DButton(
                        onClick = onToggleFollow,
                        accentColor = if (isFollowing) NeonCyan else NeonMagenta,
                        secondaryAccent = NeonCyan,
                        faceColor = if (isFollowing) MaterialTheme.colorScheme.surfaceContainerHigh else NeonMagenta,
                        lipDepth = 2.dp,
                        glowIntensity = glowIntensity * 0.6f,
                        modifier = Modifier.width(106.dp).testTag("live_follow_button")
                    ) {
                        if (isFollowing) {
                            Icon(Icons.Rounded.Check, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(3.dp))
                            Text("Following", color = NeonCyan, style = MaterialTheme.typography.labelSmall)
                        } else {
                            Text("+ Follow", color = CyberVoid, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
                Cyber3DIconButton(
                    onClick = onExitOrEnd,
                    accentColor = if (isHost) LaserCrimson else Color.White,
                    containerColor = if (isHost) LaserCrimson else CyberVoid.copy(alpha = 0.8f),
                    glowIntensity = glowIntensity * 0.6f,
                    modifier = Modifier.testTag(if (isHost) "end_stream_button" else "leave_stream_button")
                ) {
                    Icon(
                        imageVector = if (isHost) Icons.Rounded.CallEnd else Icons.Rounded.Close,
                        contentDescription = if (isHost) "End stream and save VOD" else "Leave stream",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Spacer(Modifier.height(10.dp))
            Text(stream.title, style = MaterialTheme.typography.titleMedium, color = Color.White)
            Text(
                text = buildString {
                    append("${stream.hostName} ${stream.hostHandle} • ${stream.category}")
                    if (isHost && hasCameraPermission && camEnabled && cameraError == null) {
                        append(if (useFrontCamera) " • Front Cam" else " • Back Cam")
                    }
                },
                style = MaterialTheme.typography.labelSmall,
                color = NeonCyan
            )

            Spacer(Modifier.weight(1f))

            if (isHost) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(bottom = 10.dp)
                ) {
                    if (hasCameraPermission) {
                        Cyber3DIconButton(
                            onClick = onToggleCam,
                            accentColor = if (camEnabled) NeonCyan else LaserCrimson,
                            containerColor = CyberVoid.copy(alpha = 0.8f),
                            glowIntensity = glowIntensity * 0.5f,
                            modifier = Modifier.testTag("live_toggle_cam")
                        ) {
                            Icon(if (camEnabled) Icons.Rounded.Videocam else Icons.Rounded.VideocamOff, contentDescription = "Toggle camera", tint = if (camEnabled) NeonCyan else LaserCrimson)
                        }
                        Cyber3DIconButton(
                            onClick = onFlipCamera,
                            accentColor = NeonCyan,
                            containerColor = CyberVoid.copy(alpha = 0.8f),
                            glowIntensity = glowIntensity * 0.5f,
                            modifier = Modifier.testTag("live_flip_camera")
                        ) {
                            Icon(Icons.Rounded.Cameraswitch, contentDescription = "Switch front or back camera", tint = NeonCyan)
                        }
                    } else {
                        OutlinedButton(
                            onClick = onRequestPermissions,
                            border = BorderStroke(1.dp, NeonCyan),
                            modifier = Modifier.height(48.dp)
                        ) {
                            Icon(Icons.Rounded.Videocam, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Enable Cam", color = NeonCyan)
                        }
                    }
                    Cyber3DIconButton(
                        onClick = onToggleMic,
                        accentColor = if (micEnabled) NeonCyan else LaserCrimson,
                        containerColor = CyberVoid.copy(alpha = 0.8f),
                        glowIntensity = glowIntensity * 0.5f,
                        modifier = Modifier.testTag("live_toggle_mic")
                    ) {
                        Icon(if (micEnabled) Icons.Rounded.Mic else Icons.Rounded.MicOff, contentDescription = "Toggle microphone", tint = if (micEnabled) NeonCyan else LaserCrimson)
                    }
                    Spacer(Modifier.weight(1f))
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = CyberVoid.copy(alpha = 0.72f),
                        border = BorderStroke(1.dp, NeonMagenta.copy(alpha = 0.5f))
                    ) {
                        Text(
                            text = "End & Save VOD →",
                            style = MaterialTheme.typography.labelSmall,
                            color = NeonMagenta,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            // Real-time Live Chat Overlay
            LazyColumn(
                state = listState,
                contentPadding = PaddingValues(vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.fillMaxWidth().height(175.dp)
            ) {
                items(chatMessages, key = { it.id }) { msg ->
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = CyberVoid.copy(alpha = 0.68f),
                        border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.25f))
                    ) {
                        Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(msg.senderName, style = MaterialTheme.typography.labelMedium, color = NeonCyan, fontWeight = FontWeight.Bold)
                            Text(msg.text, style = MaterialTheme.typography.bodySmall, color = Color.White)
                        }
                    }
                }
            }

            // Emoji Reaction Bar + Private 1-on-1 Paid Show Offer (Viewers)
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                listOf("🔥", "💜", "⚡", "👏").forEach { emoji ->
                    Surface(
                        shape = CircleShape,
                        color = CyberVoid.copy(alpha = 0.72f),
                        border = BorderStroke(1.dp, NeonMagenta.copy(alpha = 0.5f)),
                        modifier = Modifier.size(48.dp)
                    ) {
                        IconButton(onClick = { emitEmoji(emoji) }) {
                            Text(emoji, fontSize = 18.sp)
                        }
                    }
                }
                if (!isHost && onBookPrivateShow != null) {
                    Spacer(Modifier.weight(1f))
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = NeonMagenta.copy(alpha = 0.25f),
                        border = BorderStroke(1.dp, NeonMagenta),
                        onClick = onBookPrivateShow,
                        modifier = Modifier.height(48.dp).testTag("live_book_private_show_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Rounded.Lock, contentDescription = null, tint = NeonMagenta, modifier = Modifier.size(14.dp))
                            Text("1-on-1 • $privateShowCoins", style = MaterialTheme.typography.labelSmall, color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }

            // Live Chat Input
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    placeholder = { Text("Say something live…", color = Color.White.copy(alpha = 0.7f)) },
                    singleLine = true,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = NeonCyan,
                        unfocusedBorderColor = NeonCyan.copy(alpha = 0.45f)
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(CyberVoid.copy(alpha = 0.75f))
                        .testTag("live_chat_input")
                )
                if (onOpenGiftPicker != null) {
                    Cyber3DIconButton(
                        onClick = onOpenGiftPicker,
                        accentColor = NeonAmber,
                        containerColor = CyberVoid.copy(alpha = 0.85f),
                        glowIntensity = glowIntensity * 0.8f,
                        modifier = Modifier.testTag("live_gift_button")
                    ) {
                        Icon(Icons.Rounded.CardGiftcard, contentDescription = "Send virtual gift", tint = NeonAmber, modifier = Modifier.size(20.dp))
                    }
                }
                Cyber3DIconButton(
                    onClick = {
                        if (draft.isNotBlank()) {
                            onSendChat(draft)
                            draft = ""
                        }
                    },
                    accentColor = NeonCyan,
                    glowIntensity = glowIntensity * 0.7f,
                    modifier = Modifier.testTag("live_chat_send")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send live chat", tint = NeonCyan, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
private fun FloatingEmojiBubble(reaction: FloatingReaction) {
    val rise = remember(reaction.id) { Animatable(0f) }
    LaunchedEffect(reaction.id) {
        rise.animateTo(1f, animationSpec = tween(durationMillis = 1750))
    }
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(end = 24.dp, bottom = 140.dp)
    ) {
        Text(
            text = reaction.emoji,
            fontSize = 28.sp,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .offset {
                    IntOffset(
                        x = (-(1f - reaction.xPercent) * 180f).roundToInt(),
                        y = (-rise.value * 520f).roundToInt()
                    )
                }
                .alpha(1f - rise.value)
        )
    }
}
