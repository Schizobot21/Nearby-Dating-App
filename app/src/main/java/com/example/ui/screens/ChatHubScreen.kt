package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.outlined.Explore
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.ChatBubbleOutline
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.AssistChip
import androidx.compose.material3.AssistChipDefaults
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.ChatMessageEntity
import com.example.ui.components.neonGlowBorder
import com.example.ui.theme.CyberMidnight
import com.example.ui.theme.CyberVoid
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonMagenta

private data class QuickPromptChip(
    val label: String,
    val prompt: String,
    val icon: ImageVector,
    val testTag: String
)

private val quickStartChips = listOf(
    QuickPromptChip(
        label = "Improve profile",
        prompt = "Help me improve my dating profile headline, bio, or photo tips. Ask me one clear question first!",
        icon = Icons.Rounded.EditNote,
        testTag = "quick_chip_profile"
    ),
    QuickPromptChip(
        label = "Discover tips",
        prompt = "Give me quick advice for tuning my nearby discovery preferences and picking great matches.",
        icon = Icons.Rounded.Explore,
        testTag = "quick_chip_discover"
    ),
    QuickPromptChip(
        label = "Openers",
        prompt = "Give me a few warm, respectful conversation starters and natural icebreaker ideas.",
        icon = Icons.Rounded.ChatBubbleOutline,
        testTag = "quick_chip_tips"
    ),
    QuickPromptChip(
        label = "Safety check",
        prompt = "Share your best safety checklist reminders for moving a chat to a first public meetup.",
        icon = Icons.Rounded.Shield,
        testTag = "quick_chip_safety"
    )
)

@Composable
fun ChatHubScreen(
    messages: List<ChatMessageEntity>,
    isLoading: Boolean,
    streamingReply: String?,
    errorMessage: String?,
    locationEnabled: Boolean,
    approxAreaLabel: String,
    glowIntensity: Float,
    onSendPrompt: (String) -> Unit,
    onRetry: () -> Unit,
    onResetChat: () -> Unit,
    onNavigateToDiscover: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onNavigateToSafety: () -> Unit,
    modifier: Modifier = Modifier
) {
    var inputText by rememberSaveable { mutableStateOf("") }
    val listState = rememberLazyListState()

    val totalItems = messages.size + (if (isLoading) 1 else 0) + (if (errorMessage != null) 1 else 0)
    LaunchedEffect(totalItems, streamingReply?.length) {
        if (totalItems > 0) {
            listState.animateScrollToItem((totalItems - 1).coerceAtLeast(0))
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(CyberMidnight, CyberVoid)))
            .imePadding()
    ) {
        // Cyberpunk Neon Header Banner
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
                .clip(RoundedCornerShape(20.dp))
                .height(98.dp)
                .neonGlowBorder(
                    primaryColor = NeonCyan,
                    secondaryColor = NeonMagenta,
                    cornerRadius = 20.dp,
                    glowIntensity = glowIntensity * 0.7f
                )
        ) {
            val previewPainter = if (LocalInspectionMode.current) {
                painterResource(R.drawable.img_cyber_cube)
            } else null

            AsyncImage(
                model = R.drawable.img_cyber_cube,
                contentDescription = "Cyberpunk neon backdrop",
                placeholder = previewPainter,
                error = previewPainter,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                CyberVoid.copy(alpha = 0.90f),
                                CyberVoid.copy(alpha = 0.70f),
                                CyberVoid.copy(alpha = 0.45f)
                            )
                        )
                    )
            )
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "AI COACH",
                        style = MaterialTheme.typography.headlineMedium,
                        color = NeonCyan
                    )
                    Text(
                        text = if (locationEnabled) {
                            "Optional wingmate • $approxAreaLabel"
                        } else {
                            "Optional • Ask anytime for tips & openers"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White.copy(alpha = 0.85f)
                    )
                }
                Row {
                    IconButton(
                        onClick = onNavigateToSafety,
                        modifier = Modifier.testTag("chat_safety_button")
                    ) {
                        Icon(Icons.Outlined.Shield, contentDescription = "Open Safety Center", tint = MaterialTheme.colorScheme.tertiary)
                    }
                    IconButton(
                        onClick = onResetChat,
                        modifier = Modifier.testTag("chat_reset_button")
                    ) {
                        Icon(Icons.Outlined.Refresh, contentDescription = "Reset AI session", tint = NeonCyan)
                    }
                }
            }
        }

        // Quick-start Action Chips
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(quickStartChips, key = { it.label }) { chip ->
                AssistChip(
                    onClick = { onSendPrompt(chip.prompt) },
                    enabled = !isLoading,
                    label = { Text(chip.label, style = MaterialTheme.typography.labelLarge) },
                    leadingIcon = {
                        Icon(chip.icon, contentDescription = null, modifier = Modifier.size(18.dp), tint = NeonCyan)
                    },
                    shape = RoundedCornerShape(50),
                    colors = AssistChipDefaults.assistChipColors(
                        containerColor = MaterialTheme.colorScheme.surfaceContainer
                    ),
                    border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.45f)),
                    modifier = Modifier.testTag(chip.testTag)
                )
            }
        }

        // Chat Transcript
        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(messages, key = { it.id }) { msg ->
                ChatBubbleRow(
                    message = msg,
                    onNavigateToDiscover = onNavigateToDiscover,
                    onNavigateToProfile = onNavigateToProfile,
                    onNavigateToSafety = onNavigateToSafety
                )
            }

            if (isLoading) {
                item(key = "streaming_indicator") {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
                        Surface(
                            shape = RoundedCornerShape(topStart = 6.dp, topEnd = 18.dp, bottomEnd = 18.dp, bottomStart = 18.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.6f)),
                            modifier = Modifier.widthIn(max = 310.dp)
                        ) {
                            if (streamingReply.isNullOrEmpty()) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 14.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    CircularProgressIndicator(modifier = Modifier.size(16.dp), strokeWidth = 2.dp, color = NeonCyan)
                                    Text("Nearby AI is thinking…", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            } else {
                                Text(
                                    text = "$streamingReply ▍",
                                    style = MaterialTheme.typography.bodyLarge,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
                                )
                            }
                        }
                    }
                }
            }

            if (errorMessage != null) {
                item(key = "error_banner") {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.errorContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(errorMessage, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onErrorContainer)
                            Button(onClick = onRetry, modifier = Modifier.testTag("chat_retry_button")) {
                                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Retry")
                            }
                        }
                    }
                }
            }
        }

        // Composer Row
        Surface(
            color = MaterialTheme.colorScheme.surfaceContainer,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            shape = RoundedCornerShape(26.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 12.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { inputText = it },
                    placeholder = {
                        Text("Ask your optional AI coach anything…", style = MaterialTheme.typography.bodyMedium)
                    },
                    modifier = Modifier
                        .weight(1f)
                        .testTag("chat_message_input"),
                    maxLines = 4,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent,
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent
                    ),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Send),
                    keyboardActions = KeyboardActions(
                        onSend = {
                            if (inputText.isNotBlank() && !isLoading) {
                                onSendPrompt(inputText)
                                inputText = ""
                            }
                        }
                    )
                )
                IconButton(
                    onClick = {
                        if (inputText.isNotBlank() && !isLoading) {
                            onSendPrompt(inputText)
                            inputText = ""
                        }
                    },
                    enabled = inputText.isNotBlank() && !isLoading,
                    modifier = Modifier.testTag("chat_send_button")
                ) {
                    Surface(
                        shape = CircleShape,
                        color = if (inputText.isNotBlank() && !isLoading) NeonCyan else MaterialTheme.colorScheme.surfaceContainerHigh,
                        modifier = Modifier.size(40.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.Send,
                                contentDescription = "Send message",
                                tint = if (inputText.isNotBlank() && !isLoading) CyberVoid else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ChatBubbleRow(
    message: ChatMessageEntity,
    onNavigateToDiscover: () -> Unit,
    onNavigateToProfile: () -> Unit,
    onNavigateToSafety: () -> Unit
) {
    val isUser = message.role == "user"
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = if (isUser) Alignment.End else Alignment.Start
    ) {
        if (!isUser) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.padding(start = 4.dp, bottom = 4.dp)
            ) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(14.dp))
                Text(
                    text = "Nearby AI",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = NeonCyan
                )
            }
        }

        Surface(
            shape = RoundedCornerShape(
                topStart = if (isUser) 18.dp else 6.dp,
                topEnd = if (isUser) 6.dp else 18.dp,
                bottomStart = 18.dp,
                bottomEnd = 18.dp
            ),
            color = if (isUser) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainer,
            border = BorderStroke(
                1.dp,
                if (isUser) NeonMagenta.copy(alpha = 0.65f) else NeonCyan.copy(alpha = 0.45f)
            ),
            modifier = Modifier.widthIn(max = 316.dp)
        ) {
            Text(
                text = message.content,
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.padding(horizontal = 16.dp, vertical = 12.dp)
            )
        }

        AnimatedVisibility(visible = !isUser && message.actionHint != null, enter = fadeIn(), exit = fadeOut()) {
            Row(modifier = Modifier.padding(top = 6.dp)) {
                when (message.actionHint) {
                    "safety" -> OutlinedButton(
                        onClick = onNavigateToSafety,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary),
                        modifier = Modifier.testTag("inline_open_safety_button")
                    ) {
                        Icon(Icons.Rounded.Shield, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Safety Center", color = MaterialTheme.colorScheme.tertiary)
                    }
                    "discover" -> OutlinedButton(
                        onClick = onNavigateToDiscover,
                        modifier = Modifier.testTag("inline_open_discover_button")
                    ) {
                        Icon(Icons.Outlined.Explore, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Discover")
                    }
                    "profile" -> OutlinedButton(
                        onClick = onNavigateToProfile,
                        modifier = Modifier.testTag("inline_open_profile_button")
                    ) {
                        Icon(Icons.Outlined.Person, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Edit Profile")
                    }
                }
            }
        }
    }
}
