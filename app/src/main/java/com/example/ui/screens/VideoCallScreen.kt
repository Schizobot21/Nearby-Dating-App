package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CallEnd
import androidx.compose.material.icons.rounded.Cameraswitch
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MicOff
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.VideocamOff
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.data.model.DemoProfile
import com.example.ui.components.Cyber3DIconButton
import com.example.ui.components.CyberImageBackdrop
import com.example.ui.components.LiveCameraPreview
import com.example.ui.components.ProfilePortraitVisual
import com.example.ui.theme.CyberVoid
import com.example.ui.theme.LaserCrimson
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonMagenta
import kotlinx.coroutines.delay

/**
 * FREE 1-on-1 Video Chat overlay using real CameraX self-view, front/back switch,
 * mic/cam toggles, call duration timer, and graceful remote peer preview state.
 */
@Composable
fun VideoCallScreen(
    peer: DemoProfile,
    glowIntensity: Float,
    onEndCall: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onEndCall() }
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
    var camOn by remember { mutableStateOf(true) }
    var micOn by remember { mutableStateOf(true) }
    var useFront by remember { mutableStateOf(true) }
    var cameraError by remember { mutableStateOf<String?>(null) }
    var elapsedSec by remember { mutableIntStateOf(0) }
    var permissionsAsked by remember { mutableStateOf(false) }

    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestMultiplePermissions()
    ) { results ->
        hasCamera = results[Manifest.permission.CAMERA] == true ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        hasMic = results[Manifest.permission.RECORD_AUDIO] == true ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
    }

    LaunchedEffect(Unit) {
        if (!hasCamera && !permissionsAsked) {
            permissionsAsked = true
            launcher.launch(arrayOf(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO))
        }
        while (true) {
            delay(1000L)
            elapsedSec++
        }
    }

    val timerText = "%02d:%02d".format(elapsedSec / 60, elapsedSec % 60)

    Box(modifier = modifier.fillMaxSize()) {
        // Remote peer stage backdrop
        CyberImageBackdrop(imageRes = R.drawable.img_cyber_corridor, scrimAlpha = 0.65f)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(CyberVoid.copy(alpha = 0.72f), Color.Transparent, CyberVoid.copy(alpha = 0.90f))
                    )
                )
        )

        // Centered remote peer preview card
        Column(
            modifier = Modifier.align(Alignment.Center),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Surface(
                shape = CircleShape,
                border = BorderStroke(3.dp, NeonMagenta),
                color = CyberVoid.copy(alpha = 0.5f),
                modifier = Modifier.size(132.dp)
            ) {
                ProfilePortraitVisual(
                    profile = peer,
                    showMonogramCaption = false,
                    modifier = Modifier.fillMaxSize().clip(CircleShape)
                )
            }
            Text(
                text = peer.name,
                style = MaterialTheme.typography.headlineSmall,
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
            Surface(
                shape = RoundedCornerShape(50),
                color = CyberVoid.copy(alpha = 0.76f),
                border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.5f))
            ) {
                Text(
                    text = if (elapsedSec < 3) "Connecting video chat… • $timerText" else "Connected (preview peer) • $timerText",
                    style = MaterialTheme.typography.labelMedium,
                    color = NeonCyan,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                )
            }
            if (!hasCamera || !hasMic) {
                OutlinedButton(
                    onClick = { launcher.launch(arrayOf(Manifest.permission.CAMERA, Manifest.permission.RECORD_AUDIO)) },
                    border = BorderStroke(1.dp, NeonCyan)
                ) {
                    Icon(Icons.Rounded.Videocam, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Enable Camera & Mic", color = NeonCyan)
                }
            }
            Text(
                text = "Local camera is live • Remote peer uses simulated preview until WebRTC TURN server is attached.",
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.65f)
            )
        }

        // Top HUD
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(
                shape = RoundedCornerShape(50),
                color = NeonCyan.copy(alpha = 0.18f),
                border = BorderStroke(1.dp, NeonCyan)
            ) {
                Text(
                    text = "FREE VIDEO CHAT",
                    style = MaterialTheme.typography.labelSmall,
                    color = NeonCyan,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                )
            }
            Text(timerText, style = MaterialTheme.typography.titleMedium, color = Color.White)
        }

        // Live CameraX Self-View PIP (top right)
        if (hasCamera && camOn && cameraError == null) {
            Surface(
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(2.dp, NeonCyan),
                color = CyberVoid,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 68.dp, end = 16.dp)
                    .width(108.dp)
                    .height(152.dp)
            ) {
                LiveCameraPreview(
                    useFrontCamera = useFront,
                    onCameraError = { cameraError = it },
                    modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(16.dp))
                )
            }
        }

        // Bottom call controls
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(horizontal = 24.dp, vertical = 32.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Cyber3DIconButton(
                onClick = { micOn = !micOn },
                accentColor = if (micOn) NeonCyan else LaserCrimson,
                containerColor = CyberVoid.copy(alpha = 0.85f),
                glowIntensity = glowIntensity * 0.6f,
                modifier = Modifier.testTag("video_call_mic_toggle")
            ) {
                Icon(
                    if (micOn) Icons.Rounded.Mic else Icons.Rounded.MicOff,
                    contentDescription = "Toggle mic",
                    tint = if (micOn) NeonCyan else LaserCrimson
                )
            }
            Cyber3DIconButton(
                onClick = { camOn = !camOn },
                accentColor = if (camOn) NeonCyan else LaserCrimson,
                containerColor = CyberVoid.copy(alpha = 0.85f),
                glowIntensity = glowIntensity * 0.6f,
                modifier = Modifier.testTag("video_call_cam_toggle")
            ) {
                Icon(
                    if (camOn) Icons.Rounded.Videocam else Icons.Rounded.VideocamOff,
                    contentDescription = "Toggle camera",
                    tint = if (camOn) NeonCyan else LaserCrimson
                )
            }
            Cyber3DIconButton(
                onClick = {
                    cameraError = null
                    useFront = !useFront
                },
                accentColor = NeonMagenta,
                containerColor = CyberVoid.copy(alpha = 0.85f),
                glowIntensity = glowIntensity * 0.6f,
                modifier = Modifier.testTag("video_call_flip_camera")
            ) {
                Icon(Icons.Rounded.Cameraswitch, contentDescription = "Switch camera", tint = NeonMagenta)
            }
            Cyber3DIconButton(
                onClick = onEndCall,
                accentColor = LaserCrimson,
                containerColor = LaserCrimson,
                glowIntensity = glowIntensity,
                modifier = Modifier.testTag("video_call_end_button")
            ) {
                Icon(Icons.Rounded.CallEnd, contentDescription = "End video call", tint = Color.White)
            }
        }
    }
}
