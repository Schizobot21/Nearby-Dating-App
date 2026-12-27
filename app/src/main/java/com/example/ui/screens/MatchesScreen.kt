package com.example.ui.screens

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.ReportProblem
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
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
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.MatchMessageEntity
import com.example.data.model.DemoProfile
import com.example.data.model.NearbyCatalog
import com.example.ui.components.BlockReportDialog
import com.example.ui.components.Cyber3DButton
import com.example.ui.components.CyberImageBackdrop
import com.example.ui.components.EarlyContactWarningBanner
import com.example.ui.components.ProfilePortraitVisual
import com.example.ui.components.SimulatedDemoPill
import com.example.ui.components.neonGlowBorder
import com.example.ui.theme.CyberVoid
import com.example.ui.theme.LaserCrimson
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonMagenta

@Composable
fun MatchesScreen(
    matchedProfiles: List<DemoProfile>,
    heartsYouProfiles: List<DemoProfile>,
    isPaidMember: Boolean,
    allMessages: List<MatchMessageEntity>,
    selectedProfileId: String?,
    prefillDraft: String?,
    glowIntensity: Float,
    darkMode: Boolean = true,
    onSelectProfile: (String?) -> Unit,
    onMarkThreadRead: (String) -> Unit,
    onConsumePrefill: () -> Unit,
    onSendMatchMessage: (profileId: String, text: String, imageUri: String?) -> Unit,
    onLikeBack: (DemoProfile) -> Unit,
    onStartVideoCall: (DemoProfile) -> Unit,
    onOpenPaywall: () -> Unit,
    onAskIcebreakers: (DemoProfile) -> Unit,
    onBlockOrReport: (DemoProfile, String?) -> Unit,
    onOpenDiscover: () -> Unit,
    onOpenSafety: () -> Unit,
    onOpenAiCoach: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val selectedProfile = matchedProfiles.find { it.id == selectedProfileId }
    var inboxTab by remember { mutableIntStateOf(0) } // 0 = Chats, 1 = Hearts You

    LaunchedEffect(selectedProfileId) {
        if (selectedProfileId != null) {
            onMarkThreadRead(selectedProfileId)
        }
    }

    if (selectedProfile != null) {
        MatchThreadView(
            profile = selectedProfile,
            messages = allMessages.filter { it.profileId == selectedProfile.id },
            prefillDraft = prefillDraft,
            onConsumePrefill = onConsumePrefill,
            onBack = { onSelectProfile(null) },
            onSend = { text, imageUri -> onSendMatchMessage(selectedProfile.id, text, imageUri) },
            onStartVideoCall = { onStartVideoCall(selectedProfile) },
            onAskIcebreakers = { onAskIcebreakers(selectedProfile) },
            onBlockOrReport = { reason ->
                onBlockOrReport(selectedProfile, reason)
                onSelectProfile(null)
            },
            onOpenSafety = onOpenSafety,
            modifier = modifier
        )
        return
    }

    Box(modifier = modifier.fillMaxSize()) {
        if (darkMode) {
            CyberImageBackdrop(
                imageRes = R.drawable.img_cyber_corridor,
                scrimAlpha = 0.87f
            )
        } else {
            Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background))
        }
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 18.dp, end = 10.dp, top = 10.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "INBOX",
                            style = MaterialTheme.typography.headlineMedium,
                            color = MaterialTheme.colorScheme.primary
                        )
                        if (isPaidMember) {
                            VipCrownBadge(compact = true)
                        }
                    }
                    Text(
                        text = "${matchedProfiles.size} chats • ${heartsYouProfiles.size} heart${if (heartsYouProfiles.size == 1) "" else "s"} you",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(
                    onClick = onOpenAiCoach,
                    modifier = Modifier.testTag("matches_open_ai_coach_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AutoAwesome,
                        contentDescription = "Open optional AI Coach",
                        tint = MaterialTheme.colorScheme.secondary
                    )
                }
                IconButton(
                    onClick = onOpenSafety,
                    modifier = Modifier.testTag("matches_safety_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Shield,
                        contentDescription = "Open Safety Center",
                        tint = MaterialTheme.colorScheme.tertiary
                    )
                }
            }

            // Segmented Tabs: Chats | Hearts You
            SingleChoiceSegmentedButtonRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp)
            ) {
                SegmentedButton(
                    selected = inboxTab == 0,
                    onClick = { inboxTab = 0 },
                    shape = SegmentedButtonDefaults.itemShape(0, 2),
                    modifier = Modifier.testTag("inbox_tab_chats")
                ) {
                    Text("Chats (${matchedProfiles.size})")
                }
                SegmentedButton(
                    selected = inboxTab == 1,
                    onClick = { inboxTab = 1 },
                    shape = SegmentedButtonDefaults.itemShape(1, 2),
                    icon = {
                        Icon(
                            imageVector = if (isPaidMember) Icons.Rounded.Favorite else Icons.Rounded.Lock,
                            contentDescription = null,
                            tint = if (isPaidMember) NeonMagenta else VipGold,
                            modifier = Modifier.size(16.dp)
                        )
                    },
                    modifier = Modifier.testTag("inbox_tab_hearts")
                ) {
                    Text("Hearts You (${heartsYouProfiles.size})")
                }
            }

            if (inboxTab == 1) {
                HeartsYouTabContent(
                    hearts = heartsYouProfiles,
                    isPaidMember = isPaidMember,
                    glowIntensity = glowIntensity,
                    onOpenPaywall = onOpenPaywall,
                    onLikeBack = { profile ->
                        onLikeBack(profile)
                        inboxTab = 0
                    },
                    onOpenDiscover = onOpenDiscover
                )
            } else if (matchedProfiles.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Surface(
                        shape = RoundedCornerShape(22.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .neonGlowBorder(glowIntensity = glowIntensity)
                    ) {
                        Column(
                            modifier = Modifier.padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Surface(
                                shape = CircleShape,
                                color = MaterialTheme.colorScheme.secondaryContainer,
                                modifier = Modifier.size(64.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(
                                        imageVector = Icons.Outlined.FavoriteBorder,
                                        contentDescription = null,
                                        tint = NeonMagenta,
                                        modifier = Modifier.size(30.dp)
                                    )
                                }
                            }
                            Text("Inbox is quiet", style = MaterialTheme.typography.titleLarge)
                            Text(
                                text = "Swipe right on Discover or unlock Hearts You to start free messaging, photo chat & 1-on-1 video calls.",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Cyber3DButton(
                                onClick = onOpenDiscover,
                                accentColor = NeonCyan,
                                secondaryAccent = NeonMagenta,
                                faceColor = NeonCyan,
                                glowIntensity = glowIntensity,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("matches_go_discover_button")
                            ) {
                                Icon(Icons.Rounded.Explore, contentDescription = null, tint = CyberVoid, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text("Go to Discover", color = CyberVoid, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            } else {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    item(key = "matches_demo_pill") {
                        SimulatedDemoPill(text = "Free messaging • Free photo chat • Free video calls")
                    }

                    items(matchedProfiles, key = { it.id }) { profile ->
                        val threadMsgs = allMessages.filter { it.profileId == profile.id }
                        val lastMsg = threadMsgs.lastOrNull()
                        val unreadCount = threadMsgs.count { !it.fromUser && !it.isRead }

                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            modifier = Modifier
                                .fillMaxWidth()
                                .neonGlowBorder(
                                    primaryColor = if (unreadCount > 0) NeonMagenta else NeonCyan.copy(alpha = 0.55f),
                                    secondaryColor = NeonCyan.copy(alpha = 0.4f),
                                    cornerRadius = 18.dp,
                                    borderWidth = if (unreadCount > 0) 1.5.dp else 1.dp,
                                    glowIntensity = if (unreadCount > 0) glowIntensity else glowIntensity * 0.4f
                                )
                                .clip(RoundedCornerShape(18.dp))
                                .clickable { onSelectProfile(profile.id) }
                                .testTag("match_row_${profile.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(14.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                Box {
                                    ProfilePortraitVisual(
                                        profile = profile,
                                        showMonogramCaption = false,
                                        modifier = Modifier
                                            .size(58.dp)
                                            .clip(CircleShape)
                                    )
                                    if (unreadCount > 0) {
                                        Box(
                                            modifier = Modifier
                                                .size(14.dp)
                                                .align(Alignment.TopEnd)
                                                .clip(CircleShape)
                                                .background(NeonMagenta)
                                        )
                                    }
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Text(
                                            text = "${profile.name}, ${profile.age}",
                                            style = MaterialTheme.typography.titleMedium,
                                            color = MaterialTheme.colorScheme.onSurface
                                        )
                                        if (profile.isPaidMember) {
                                            VipCrownBadge(compact = true)
                                        }
                                        Text(
                                            text = "${profile.approxDistanceKm} km",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    Text(
                                        text = when {
                                            lastMsg?.imageUri != null && lastMsg.content == "Sent a photo" -> "Photo attachment"
                                            lastMsg != null -> lastMsg.content
                                            else -> profile.headline
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (unreadCount > 0) MaterialTheme.colorScheme.onSurface else MaterialTheme.colorScheme.onSurfaceVariant,
                                        fontWeight = if (unreadCount > 0) FontWeight.SemiBold else FontWeight.Normal,
                                        maxLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                                IconButton(
                                    onClick = { onStartVideoCall(profile) },
                                    modifier = Modifier.testTag("match_row_video_${profile.id}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Videocam,
                                        contentDescription = "Free video chat with ${profile.name}",
                                        tint = NeonCyan
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HeartsYouTabContent(
    hearts: List<DemoProfile>,
    isPaidMember: Boolean,
    glowIntensity: Float,
    onOpenPaywall: () -> Unit,
    onLikeBack: (DemoProfile) -> Unit,
    onOpenDiscover: () -> Unit
) {
    if (hearts.isEmpty()) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            contentAlignment = Alignment.Center
        ) {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(Icons.Rounded.Favorite, contentDescription = null, tint = NeonMagenta, modifier = Modifier.size(34.dp))
                    Text("No new hearts right now", style = MaterialTheme.typography.titleMedium)
                    Text(
                        "Keep exploring Discover and updating your 15-slot Photo Vault!",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    OutlinedButton(onClick = onOpenDiscover) {
                        Text("Back to Discover")
                    }
                }
            }
        }
        return
    }

    LazyVerticalGrid(
        columns = GridCells.Fixed(2),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        modifier = Modifier.fillMaxSize()
    ) {
        if (!isPaidMember) {
            item(span = { GridItemSpan(2) }) {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = VipGold.copy(alpha = 0.12f),
                    modifier = Modifier
                        .fillMaxWidth()
                        .neonGlowBorder(
                            primaryColor = VipGold,
                            secondaryColor = NeonMagenta,
                            cornerRadius = 18.dp,
                            glowIntensity = glowIntensity * 0.6f
                        )
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(Icons.Rounded.WorkspacePremium, contentDescription = null, tint = VipGold)
                            Text(
                                text = "${hearts.size} members hearted your page!",
                                style = MaterialTheme.typography.titleSmall,
                                color = VipGold,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            text = "Upgrade to VIP to unblur who likes you, wear the VIP crown badge, and optionally stay visible only to other paid members.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Cyber3DButton(
                            onClick = onOpenPaywall,
                            accentColor = VipGold,
                            secondaryAccent = NeonMagenta,
                            faceColor = VipGold,
                            glowIntensity = glowIntensity,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("hearts_unlock_vip_button")
                        ) {
                            Icon(Icons.Rounded.Lock, contentDescription = null, tint = CyberVoid, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("UNLOCK WITH VIP", color = CyberVoid, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        items(hearts, key = { it.id }) { profile ->
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, if (isPaidMember) NeonMagenta.copy(alpha = 0.6f) else VipGold.copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .clickable { if (!isPaidMember) onOpenPaywall() else onLikeBack(profile) }
                    .testTag("heart_card_${profile.id}")
            ) {
                Column {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .aspectRatio(0.84f)
                    ) {
                        ProfilePortraitVisual(
                            profile = profile,
                            showMonogramCaption = false,
                            modifier = Modifier
                                .fillMaxSize()
                                .then(if (!isPaidMember) Modifier.blur(18.dp) else Modifier)
                        )
                        if (!isPaidMember) {
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(CyberVoid.copy(alpha = 0.48f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                    Surface(shape = CircleShape, color = VipGold.copy(alpha = 0.22f), border = BorderStroke(1.dp, VipGold)) {
                                        Box(modifier = Modifier.padding(10.dp)) {
                                            Icon(Icons.Rounded.Lock, contentDescription = "Locked", tint = VipGold, modifier = Modifier.size(22.dp))
                                        }
                                    }
                                    Text("Tap to reveal", style = MaterialTheme.typography.labelSmall, color = Color.White, fontWeight = FontWeight.Bold)
                                }
                            }
                        } else {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(56.dp)
                                    .align(Alignment.BottomCenter)
                                    .background(Brush.verticalGradient(listOf(Color.Transparent, Color(0xE0050610))))
                            )
                            if (profile.isPaidMember) {
                                VipCrownBadge(
                                    compact = true,
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(8.dp)
                                )
                            }
                            Text(
                                text = "${profile.name}, ${profile.age}",
                                style = MaterialTheme.typography.titleSmall,
                                color = Color.White,
                                modifier = Modifier
                                    .align(Alignment.BottomStart)
                                    .padding(10.dp)
                            )
                        }
                    }

                    if (isPaidMember) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(8.dp),
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Cyber3DButton(
                                onClick = { onLikeBack(profile) },
                                accentColor = NeonMagenta,
                                secondaryAccent = NeonCyan,
                                faceColor = NeonMagenta,
                                lipDepth = 2.dp,
                                glowIntensity = glowIntensity * 0.5f,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Icon(Icons.Rounded.Favorite, contentDescription = null, tint = CyberVoid, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Like Back", color = CyberVoid, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MatchThreadView(
    profile: DemoProfile,
    messages: List<MatchMessageEntity>,
    prefillDraft: String?,
    onConsumePrefill: () -> Unit,
    onBack: () -> Unit,
    onSend: (text: String, imageUri: String?) -> Unit,
    onStartVideoCall: () -> Unit,
    onAskIcebreakers: () -> Unit,
    onBlockOrReport: (String?) -> Unit,
    onOpenSafety: () -> Unit,
    modifier: Modifier = Modifier
) {
    BackHandler { onBack() }

    var draft by remember { mutableStateOf("") }
    var attachedImageUri by remember { mutableStateOf<String?>(null) }
    var menuOpen by remember { mutableStateOf(false) }
    var showReportDialog by remember { mutableStateOf(false) }
    val listState = rememberLazyListState()

    val photoPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            attachedImageUri = uri.toString()
        }
    }

    LaunchedEffect(prefillDraft) {
        if (!prefillDraft.isNullOrBlank()) {
            draft = prefillDraft
            onConsumePrefill()
        }
    }

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    val contactWarning = remember(draft) { NearbyCatalog.detectEarlyContactInfo(draft) }
    val canSend = draft.isNotBlank() || !attachedImageUri.isNullOrBlank()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .imePadding()
    ) {
        Surface(
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("match_thread_back")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back to inbox", tint = MaterialTheme.colorScheme.primary)
                }
                ProfilePortraitVisual(
                    profile = profile,
                    showMonogramCaption = false,
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                )
                Spacer(Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text("${profile.name}, ${profile.age}", style = MaterialTheme.typography.titleMedium)
                        if (profile.isPaidMember) {
                            VipCrownBadge(compact = true)
                        }
                    }
                    Text(
                        text = "${profile.approxDistanceKm} km • Free chat & video",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                IconButton(
                    onClick = onStartVideoCall,
                    modifier = Modifier.testTag("thread_video_call_button")
                ) {
                    Icon(Icons.Rounded.Videocam, contentDescription = "Start free video chat", tint = NeonCyan)
                }
                IconButton(onClick = onAskIcebreakers, modifier = Modifier.testTag("thread_icebreaker_button")) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = "AI icebreakers", tint = MaterialTheme.colorScheme.secondary)
                }
                Box {
                    IconButton(onClick = { menuOpen = true }) {
                        Icon(Icons.Outlined.MoreVert, contentDescription = "Safety options")
                    }
                    DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                        DropdownMenuItem(
                            text = { Text("Safety Center") },
                            leadingIcon = { Icon(Icons.Outlined.Shield, contentDescription = null) },
                            onClick = { menuOpen = false; onOpenSafety() }
                        )
                        DropdownMenuItem(
                            text = { Text("Block or report ${profile.name}") },
                            leadingIcon = { Icon(Icons.Rounded.ReportProblem, contentDescription = null, tint = LaserCrimson) },
                            onClick = { menuOpen = false; showReportDialog = true }
                        )
                    }
                }
            }
        }

        Surface(
            color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.55f),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Outlined.Shield, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(16.dp))
                Text(
                    text = "Meet in public first & wait before sharing phone, email, or address.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )
            }
        }

        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(messages, key = { it.id }) { msg ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = if (msg.fromUser) Arrangement.End else Arrangement.Start
                ) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (msg.fromUser) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(
                            1.dp,
                            if (msg.fromUser) NeonMagenta.copy(alpha = 0.65f) else NeonCyan.copy(alpha = 0.45f)
                        ),
                        modifier = Modifier.widthIn(max = 290.dp)
                    ) {
                        Column(
                            modifier = Modifier.padding(if (msg.imageUri != null) 8.dp else 12.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (!msg.imageUri.isNullOrBlank()) {
                                AsyncImage(
                                    model = msg.imageUri,
                                    contentDescription = "Private message photo",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(190.dp)
                                        .clip(RoundedCornerShape(12.dp))
                                )
                            }
                            if (msg.content.isNotBlank() && !(msg.imageUri != null && msg.content == "Sent a photo")) {
                                Text(
                                    text = msg.content,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = if (msg.imageUri != null) 4.dp else 0.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        if (contactWarning != null) {
            EarlyContactWarningBanner(
                detectedType = contactWarning,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
            )
        }

        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(bottom = 6.dp)
            ) {
                OutlinedButton(
                    onClick = onAskIcebreakers,
                    shape = RoundedCornerShape(50),
                    border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.6f)),
                    modifier = Modifier.testTag("thread_fresh_icebreakers_chip")
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("AI Icebreakers", color = MaterialTheme.colorScheme.primary)
                }
            }

            if (attachedImageUri != null) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.5f)),
                    modifier = Modifier.padding(bottom = 6.dp)
                ) {
                    Box(modifier = Modifier.size(86.dp).padding(4.dp)) {
                        AsyncImage(
                            model = attachedImageUri,
                            contentDescription = "Selected photo preview",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(10.dp))
                        )
                        IconButton(
                            onClick = { attachedImageUri = null },
                            modifier = Modifier.align(Alignment.TopEnd)
                        ) {
                            Surface(shape = CircleShape, color = CyberVoid.copy(alpha = 0.8f), modifier = Modifier.size(24.dp)) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Rounded.Close, contentDescription = "Remove attached photo", tint = Color.White, modifier = Modifier.size(14.dp))
                                }
                            }
                        }
                    }
                }
            }

            Surface(
                color = MaterialTheme.colorScheme.surfaceContainer,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                shape = RoundedCornerShape(26.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(start = 6.dp, end = 6.dp, top = 4.dp, bottom = 4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            photoPicker.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        modifier = Modifier.testTag("match_attach_photo_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.AddPhotoAlternate,
                            contentDescription = "Send a picture privately",
                            tint = NeonCyan
                        )
                    }
                    OutlinedTextField(
                        value = draft,
                        onValueChange = { draft = it },
                        placeholder = { Text("Message ${profile.name}…") },
                        maxLines = 3,
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = Color.Transparent,
                            unfocusedBorderColor = Color.Transparent,
                            focusedContainerColor = Color.Transparent,
                            unfocusedContainerColor = Color.Transparent
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("match_message_input")
                    )
                    IconButton(
                        onClick = {
                            if (canSend) {
                                onSend(draft, attachedImageUri)
                                draft = ""
                                attachedImageUri = null
                            }
                        },
                        enabled = canSend,
                        modifier = Modifier.testTag("match_send_button")
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = if (canSend) NeonMagenta else MaterialTheme.colorScheme.surfaceContainerHigh,
                            modifier = Modifier.size(40.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.Send,
                                    contentDescription = "Send message",
                                    tint = if (canSend) CyberVoid else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showReportDialog) {
        BlockReportDialog(
            profile = profile,
            onDismiss = { showReportDialog = false },
            onBlockOnly = { showReportDialog = false; onBlockOrReport(null) },
            onReportAndBlock = { reason -> showReportDialog = false; onBlockOrReport(reason) }
        )
    }
}
