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
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.Sensors
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.VideocamOff
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.example.R
import com.example.data.local.LiveChatMessageEntity
import com.example.data.local.LiveStreamEntity
import com.example.ui.components.Cyber3DButton
import com.example.ui.components.Cyber3DIconButton
import com.example.ui.components.CyberImageBackdrop
import com.example.ui.theme.CyberVoid
import com.example.ui.theme.LaserCrimson
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonMagenta
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.roundToInt

private data class FloatingReaction(val id: Long, val emoji: String, val xPercent: Float)

/**
 * Full-screen Go Live setup + broadcast studio with optional CAMERA/RECORD_AUDIO runtime permissions,
 * live viewer count, real-time chat, emoji reaction bursts, and End Stream -> saves VOD.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GoLiveStudioScreen(
    activeStream: LiveStreamEntity?,
    chatMessages: List<LiveChatMessageEntity>,
    glowIntensity: Float,
    onStartBroadcast: (title: String, category: String) -> Unit,
    onEndBroadcast: (streamId: String) -> Unit,
    onSendChat: (streamId: String, text: String) -> Unit,
    onTickStream: (streamId: String, sendChat: Boolean) -> Unit,
    onClose: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onClose() }
    val context = LocalContext.current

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
    var title by remember { mutableStateOf("") }
    var category by remember { mutableStateOf("Chill Chat") }
    var permissionsAsked by remember { mutableStateOf(false) }

    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        hasCamera = results[Manifest.permission.CAMERA] == true
        hasMic = results[Manifest.permission.RECORD_AUDIO] == true
        permissionsAsked = true
    }

    if (activeStream == null) {
        // Pre-Broadcast Setup Screen
        Box(modifier = modifier.fillMaxSize()) {
            CyberImageBackdrop(imageRes = R.drawable.img_cyber_corridor, scrimAlpha = 0.72f)
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("GO LIVE STUDIO", style = MaterialTheme.typography.headlineSmall, color = LaserCrimson)
                    IconButton(onClick = onClose, modifier = Modifier.testTag("go_live_close")) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close studio", tint = Color.White)
                    }
                }

                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.9f),
                    border = BorderStroke(1.5.dp, if (hasCamera && hasMic) NeonCyan else LaserCrimson.copy(alpha = 0.6f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(
                            text = if (hasCamera && hasMic) "Camera & mic ready" else "Enable camera & mic (optional preview)",
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = if (hasCamera && hasMic) {
                                "Simulated broadcast mode — real-time viewer count, live chat, reactions, and VOD replay saving are active."
                            } else {
                                "Grant camera & microphone access to mirror a real broadcast setup. You can also test live studio in audio/demo mode."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        if (!hasCamera || !hasMic) {
                            OutlinedButton(
                                onClick = {
                                    permissionLauncher.launch(
                                        arrayOf(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO)
                                    )
                                },
                                modifier = Modifier.testTag("go_live_permissions_button")
                            ) {
                                Icon(Icons.Rounded.Videocam, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(if (permissionsAsked) "Retry Permissions" else "Grant Camera & Mic")
                            }
                        }
                    }
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = { if (it.length <= 70) title = it },
                    label = { Text("Stream title") },
                    placeholder = { Text("Late-night neon chat & Q&A") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth().testTag("go_live_title_input")
                )

                Text("Category", style = MaterialTheme.typography.titleSmall, color = NeonCyan)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf("Chill Chat", "Music", "Gaming", "Q&A", "Studio Hang").forEach { opt ->
                        FilterChip(
                            selected = category == opt,
                            onClick = { category = opt },
                            label = { Text(opt) }
                        )
                    }
                }

                Spacer(Modifier.weight(1f))

                Cyber3DButton(
                    onClick = { onStartBroadcast(title, category) },
                    accentColor = LaserCrimson,
                    secondaryAccent = NeonMagenta,
                    faceColor = LaserCrimson,
                    lipColor = Color(0xFF8C0D2E),
                    glowIntensity = glowIntensity,
                    modifier = Modifier.fillMaxWidth().testTag("start_broadcast_button")
                ) {
                    Icon(Icons.Rounded.Sensors, contentDescription = null, tint = Color.White)
                    Spacer(Modifier.width(8.dp))
                    Text("START LIVE STREAM", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    } else {
        LiveRoomView(
            stream = activeStream,
            isHost = true,
            isFollowing = false,
            chatMessages = chatMessages,
            camEnabled = camEnabled,
            micEnabled = micEnabled,
            glowIntensity = glowIntensity,
            onToggleCam = { camEnabled = !camEnabled },
            onToggleMic = { micEnabled = !micEnabled },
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
 * Watch Live Viewer + Host Live Room with real-time viewer count, live chat,
 * floating emoji reactions, direct Follow button, and End Stream VOD save.
 */
@Composable
fun LiveRoomView(
    stream: LiveStreamEntity,
    isHost: Boolean,
    isFollowing: Boolean,
    chatMessages: List<LiveChatMessageEntity>,
    camEnabled: Boolean = true,
    micEnabled: Boolean = true,
    glowIntensity: Float,
    onToggleCam: () -> Unit = {},
    onToggleMic: () -> Unit = {},
    onToggleFollow: () -> Unit,
    onSendChat: (String) -> Unit,
    onTick: (sendSimulatedChat: Boolean) -> Unit,
    onExitOrEnd: () -> Unit,
    modifier: Modifier = Modifier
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
        CyberImageBackdrop(
            imageRes = if (isHost) R.drawable.img_cyber_cube else R.drawable.img_cyber_corridor,
            scrimAlpha = if (camEnabled) 0.42f else 0.90f
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(CyberVoid.copy(alpha = 0.7f), Color.Transparent, CyberVoid.copy(alpha = 0.92f))
                    )
                )
        )

        // Floating Emoji Reactions Layer
        reactions.forEach { reaction ->
            FloatingEmojiBubble(reaction = reaction)
        }

        Column(modifier = Modifier.fillMaxSize().padding(14.dp)) {
            // Top HUD: LIVE badge, Host info, Viewer count, Follow button, Close/End
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(shape = RoundedCornerShape(8.dp), color = LaserCrimson) {
                    Text(
                        text = if (isHost) "HOSTING" else "LIVE",
                        style = MaterialTheme.typography.labelSmall,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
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
                text = "${stream.hostName} ${stream.hostHandle} • ${stream.category} • Simulated live room",
                style = MaterialTheme.typography.labelSmall,
                color = NeonCyan
            )

            Spacer(Modifier.weight(1f))

            if (isHost) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(bottom = 10.dp)
                ) {
                    Cyber3DIconButton(
                        onClick = onToggleCam,
                        accentColor = if (camEnabled) NeonCyan else LaserCrimson,
                        glowIntensity = glowIntensity * 0.5f
                    ) {
                        Icon(if (camEnabled) Icons.Rounded.Videocam else Icons.Rounded.VideocamOff, contentDescription = "Toggle camera", tint = if (camEnabled) NeonCyan else LaserCrimson)
                    }
                    Cyber3DIconButton(
                        onClick = onToggleMic,
                        accentColor = if (micEnabled) NeonCyan else LaserCrimson,
                        glowIntensity = glowIntensity * 0.5f
                    ) {
                        Icon(if (micEnabled) Icons.Rounded.Mic else Icons.Rounded.MicOff, contentDescription = "Toggle microphone", tint = if (micEnabled) NeonCyan else LaserCrimson)
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = CyberVoid.copy(alpha = 0.72f),
                        border = BorderStroke(1.dp, NeonMagenta.copy(alpha = 0.5f)),
                        modifier = Modifier.align(Alignment.CenterVertically)
                    ) {
                        Text(
                            text = "Tap red phone to End & Save VOD",
                            style = MaterialTheme.typography.labelSmall,
                            color = NeonMagenta,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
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

            // Emoji Reaction Bar
            Row(
                modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf("🔥", "💜", "⚡", "👏", "😍").forEach { emoji ->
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
            }

            // Live Chat Input
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    placeholder = { Text("Say something live…", color = Color.White.copy(alpha = 0.7f)) },
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .background(CyberVoid.copy(alpha = 0.75f))
                        .testTag("live_chat_input")
                )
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
