package com.example.ui.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.GridView
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Style
import androidx.compose.material.icons.outlined.Tune
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.ReportProblem
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.DiscoveryPreferencesEntity
import com.example.data.model.DemoProfile
import com.example.data.model.GenderFilterOption
import com.example.data.model.NearbyCatalog
import com.example.data.model.MonetizationCatalog
import com.example.data.model.RelationshipGoal
import com.example.data.model.RevenueShareCalculator
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Star
import com.example.ui.components.BlockReportDialog
import com.example.ui.components.Cyber3DButton
import com.example.ui.components.Cyber3DIconButton
import com.example.ui.components.CyberImageBackdrop
import com.example.ui.components.ProfilePortraitVisual
import com.example.ui.components.SimulatedDemoPill
import com.example.ui.components.neonGlowBorder
import com.example.ui.theme.CyberMint
import com.example.ui.theme.CyberMidnight
import com.example.ui.theme.CyberVoid
import com.example.ui.theme.LaserCrimson
import com.example.ui.theme.NeonAmber
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonMagenta
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DiscoverScreen(
    profiles: List<DemoProfile>,
    preferences: DiscoveryPreferencesEntity,
    userInterests: Set<String>,
    activeFilterCount: Int,
    glowIntensity: Float,
    darkMode: Boolean = true,
    isFollowing: (String) -> Boolean = { false },
    onToggleFollow: (profileId: String, name: String, handle: String) -> Unit = { _, _, _ -> },
    onLocationPermissionResult: (Boolean) -> Unit,
    onSavePreferences: (DiscoveryPreferencesEntity) -> Unit,
    onResetPreferences: () -> Unit,
    onLikeProfile: (DemoProfile) -> Unit,
    onPassProfile: (DemoProfile) -> Unit,
    onResetPassed: () -> Unit,
    onAskIcebreakers: (DemoProfile) -> Unit,
    onBlockOrReport: (DemoProfile, String?) -> Unit,
    subscribedCreatorIds: Set<String> = emptySet(),
    onSubscribeCreator: (DemoProfile) -> Unit = {},
    onSendGiftToProfile: (DemoProfile) -> Unit = {},
    modifier: Modifier = Modifier
) {
    var showGridView by remember { mutableStateOf(false) }
    var showFilterSheet by remember { mutableStateOf(false) }
    var reportTarget by remember { mutableStateOf<DemoProfile?>(null) }
    var inspectingProfile by remember { mutableStateOf<DemoProfile?>(null) }

    val locationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { granted -> onLocationPermissionResult(granted) }
    )

    Box(modifier = modifier.fillMaxSize()) {
        if (darkMode) {
            CyberImageBackdrop(
                imageRes = R.drawable.img_cyber_grid,
                scrimAlpha = 0.86f
            )
        } else {
            Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background))
        }

        Column(modifier = Modifier.fillMaxSize()) {
        // Header Row
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 18.dp, end = 10.dp, top = 10.dp, bottom = 6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "DISCOVER",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(
                    text = if (preferences.locationEnabled) {
                        "${preferences.approxAreaLabel} • Closest → Furthest"
                    } else {
                        "Demo Grid • Within ${preferences.maxDistanceKm} km"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            if (!preferences.locationEnabled) {
                IconButton(
                    onClick = { locationLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION) },
                    modifier = Modifier.testTag("discover_location_button")
                ) {
                    Icon(
                        imageVector = Icons.Outlined.LocationOn,
                        contentDescription = "Enable approximate location",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }
            IconButton(
                onClick = { showFilterSheet = true },
                modifier = Modifier.testTag("discover_filter_button")
            ) {
                BadgedBox(
                    badge = {
                        if (activeFilterCount > 0) {
                            Badge(containerColor = NeonMagenta, contentColor = CyberVoid) {
                                Text("$activeFilterCount")
                            }
                        }
                    }
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Tune,
                        contentDescription = "Open discovery filters",
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }

        // Swipe vs Nearby Grid Toggle
        SingleChoiceSegmentedButtonRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp)
        ) {
            SegmentedButton(
                selected = !showGridView,
                onClick = { showGridView = false },
                shape = SegmentedButtonDefaults.itemShape(0, 2),
                icon = { Icon(Icons.Outlined.Style, contentDescription = null, modifier = Modifier.size(16.dp)) },
                modifier = Modifier.testTag("discover_mode_swipe")
            ) {
                Text("Swipe Deck")
            }
            SegmentedButton(
                selected = showGridView,
                onClick = { showGridView = true },
                shape = SegmentedButtonDefaults.itemShape(1, 2),
                icon = { Icon(Icons.Outlined.GridView, contentDescription = null, modifier = Modifier.size(16.dp)) },
                modifier = Modifier.testTag("discover_mode_grid")
            ) {
                Text("All Nearby")
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SimulatedDemoPill(
                text = "Simulated • Closest → Furthest",
                modifier = Modifier.weight(1f)
            )
            if (profiles.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.6f))
                ) {
                    Text(
                        text = if (!showGridView) "1 / ${profiles.size}" else "${profiles.size} near",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
        }

        if (profiles.isEmpty()) {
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
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = NeonCyan,
                            modifier = Modifier.size(38.dp)
                        )
                        Text("Grid cleared", style = MaterialTheme.typography.titleLarge)
                        Text(
                            text = "No more simulated profiles match your filters. Refresh skipped profiles or widen your distance range.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedButton(
                                onClick = { showFilterSheet = true },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("empty_open_filters_button")
                            ) { Text("Filters") }
                            Cyber3DButton(
                                onClick = onResetPassed,
                                accentColor = NeonCyan,
                                secondaryAccent = NeonMagenta,
                                faceColor = NeonCyan,
                                glowIntensity = glowIntensity,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("empty_refresh_deck_button")
                            ) {
                                Icon(Icons.Rounded.Refresh, contentDescription = null, tint = CyberVoid, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Refresh", color = CyberVoid, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }
        } else if (!showGridView) {
            // SWIPE DECK MODE
            SwipeDeckView(
                profiles = profiles,
                userInterests = userInterests,
                glowIntensity = glowIntensity,
                onLike = onLikeProfile,
                onPass = onPassProfile,
                onAskIcebreakers = onAskIcebreakers,
                onReport = { reportTarget = it },
                onInspect = { inspectingProfile = it },
                modifier = Modifier.weight(1f)
            )
        } else {
            // ALL NEARBY GRID MODE (Closest to Furthest)
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 160.dp),
                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.weight(1f)
            ) {
                item(span = { GridItemSpan(maxLineSpan) }) {
                    Text(
                        text = "${profiles.size} nearby • closest first",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                    )
                }
                items(profiles, key = { it.id }) { profile ->
                    NearbyGridTile(
                        profile = profile,
                        glowIntensity = glowIntensity,
                        onOpen = { inspectingProfile = profile },
                        onPass = { onPassProfile(profile) },
                        onLike = { onLikeProfile(profile) }
                    )
                }
            }
        }
        }
    }

    if (showFilterSheet) {
        FilterPreferencesSheet(
            initial = preferences,
            onDismiss = { showFilterSheet = false },
            onApply = { updated ->
                onSavePreferences(updated)
                showFilterSheet = false
            },
            onReset = {
                onResetPreferences()
                showFilterSheet = false
            }
        )
    }

    inspectingProfile?.let { profile ->
        ProfileDetailBottomSheet(
            profile = profile,
            userInterests = userInterests,
            following = isFollowing(profile.id),
            glowIntensity = glowIntensity,
            onDismiss = { inspectingProfile = null },
            onToggleFollow = {
                val handle = "@${profile.name.lowercase().replace(" ", "_")}"
                onToggleFollow(profile.id, profile.name, handle)
            },
            onPass = {
                inspectingProfile = null
                onPassProfile(profile)
            },
            onLike = {
                inspectingProfile = null
                onLikeProfile(profile)
            },
            onIcebreakers = {
                inspectingProfile = null
                onAskIcebreakers(profile)
            },
            onReport = {
                inspectingProfile = null
                reportTarget = profile
            },
            isSubscribed = profile.id in subscribedCreatorIds,
            onSubscribe = {
                inspectingProfile = null
                onSubscribeCreator(profile)
            },
            onSendGift = {
                inspectingProfile = null
                onSendGiftToProfile(profile)
            }
        )
    }

    reportTarget?.let { target ->
        BlockReportDialog(
            profile = target,
            onDismiss = { reportTarget = null },
            onBlockOnly = {
                onBlockOrReport(target, null)
                reportTarget = null
            },
            onReportAndBlock = { reason ->
                onBlockOrReport(target, reason)
                reportTarget = null
            }
        )
    }
}

@Composable
private fun SwipeDeckView(
    profiles: List<DemoProfile>,
    userInterests: Set<String>,
    glowIntensity: Float,
    onLike: (DemoProfile) -> Unit,
    onPass: (DemoProfile) -> Unit,
    onAskIcebreakers: (DemoProfile) -> Unit,
    onReport: (DemoProfile) -> Unit,
    onInspect: (DemoProfile) -> Unit,
    modifier: Modifier = Modifier
) {
    val topProfile = profiles.first()
    val nextProfile = profiles.getOrNull(1)
    val scope = rememberCoroutineScope()
    val offsetX = remember(topProfile.id) { Animatable(0f) }

    LaunchedEffect(topProfile.id) {
        offsetX.snapTo(0f)
    }

    val likeAlpha = ((offsetX.value - 25f) / 220f).coerceIn(0f, 1f)
    val passAlpha = ((-offsetX.value - 25f) / 220f).coerceIn(0f, 1f)

    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(horizontal = 16.dp, vertical = 8.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            // Preview card underneath
            if (nextProfile != null) {
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier
                        .fillMaxSize()
                        .graphicsLayer {
                            scaleX = 0.94f
                            scaleY = 0.94f
                            translationY = 18f
                            alpha = 0.65f
                        }
                ) {
                    ProfilePortraitVisual(profile = nextProfile, modifier = Modifier.fillMaxSize())
                }
            }

            // Draggable Top Card
            Surface(
                shape = RoundedCornerShape(24.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier
                    .fillMaxSize()
                    .offset { IntOffset(offsetX.value.roundToInt(), 0) }
                    .graphicsLayer {
                        rotationZ = (offsetX.value / 32f).coerceIn(-14f, 14f)
                    }
                    .neonGlowBorder(
                        primaryColor = if (likeAlpha > passAlpha) NeonMagenta else NeonCyan,
                        secondaryColor = if (passAlpha > 0.2f) LaserCrimson else NeonMagenta,
                        cornerRadius = 24.dp,
                        glowIntensity = glowIntensity
                    )
                    .pointerInput(topProfile.id) {
                        detectDragGestures(
                            onDragEnd = {
                                scope.launch {
                                    when {
                                        offsetX.value > 220f -> {
                                            offsetX.animateTo(900f)
                                            onLike(topProfile)
                                        }
                                        offsetX.value < -220f -> {
                                            offsetX.animateTo(-900f)
                                            onPass(topProfile)
                                        }
                                        else -> {
                                            offsetX.animateTo(0f, spring())
                                        }
                                    }
                                }
                            },
                            onDragCancel = {
                                scope.launch { offsetX.animateTo(0f, spring()) }
                            },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                scope.launch {
                                    offsetX.snapTo(offsetX.value + dragAmount.x)
                                }
                            }
                        )
                    }
                    .clickable { onInspect(topProfile) }
                    .testTag("swipe_card_${topProfile.id}")
            ) {
                Box(modifier = Modifier.fillMaxSize()) {
                    ProfilePortraitVisual(
                        profile = topProfile,
                        modifier = Modifier.fillMaxSize()
                    )

                    // Bottom Gradient Scrim + Rich Info
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(230.dp)
                            .align(Alignment.BottomCenter)
                            .background(
                                Brush.verticalGradient(
                                    listOf(Color.Transparent, Color(0xCC060712), Color(0xF5050610))
                                )
                            )
                    )

                    // Distance Pill
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = CyberVoid.copy(alpha = 0.82f),
                        border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.7f)),
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(14.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(14.dp))
                            Text(
                                text = "~${topProfile.approxDistanceKm} km • ${topProfile.zipArea}",
                                style = MaterialTheme.typography.labelMedium,
                                color = NeonCyan
                            )
                        }
                    }

                    // Report Icon
                    IconButton(
                        onClick = { onReport(topProfile) },
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(6.dp)
                            .testTag("swipe_report_${topProfile.id}")
                    ) {
                        Surface(
                            shape = CircleShape,
                            color = CyberVoid.copy(alpha = 0.72f),
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    Icons.Rounded.ReportProblem,
                                    contentDescription = "Block or report ${topProfile.name}",
                                    tint = LaserCrimson,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }

                    // Dynamic LIKE / PASS Neon Stamps
                    if (likeAlpha > 0.05f) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = NeonMagenta.copy(alpha = 0.18f * likeAlpha),
                            border = BorderStroke(2.5.dp, NeonMagenta.copy(alpha = likeAlpha)),
                            modifier = Modifier
                                .align(Alignment.TopStart)
                                .padding(top = 64.dp, start = 20.dp)
                                .graphicsLayer { rotationZ = -14f }
                        ) {
                            Text(
                                text = "LIKE",
                                style = MaterialTheme.typography.headlineSmall,
                                color = NeonMagenta.copy(alpha = likeAlpha),
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                            )
                        }
                    }
                    if (passAlpha > 0.05f) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = LaserCrimson.copy(alpha = 0.18f * passAlpha),
                            border = BorderStroke(2.5.dp, LaserCrimson.copy(alpha = passAlpha)),
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = 64.dp, end = 20.dp)
                                .graphicsLayer { rotationZ = 14f }
                        ) {
                            Text(
                                text = "PASS",
                                style = MaterialTheme.typography.headlineSmall,
                                color = LaserCrimson.copy(alpha = passAlpha),
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                            )
                        }
                    }

                    // Bottom Profile Details
                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = "${topProfile.name}, ${topProfile.age}",
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color.White
                            )
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = NeonCyan.copy(alpha = 0.18f),
                                border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.5f))
                            ) {
                                Text(
                                    text = topProfile.pronouns,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NeonCyan,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                            if (topProfile.isPaidMember) {
                                VipCrownBadge(compact = true)
                            }
                        }
                        Text(
                            text = topProfile.headline,
                            style = MaterialTheme.typography.titleSmall,
                            color = NeonMagenta,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${topProfile.height} • ${topProfile.bodyType} • ${topProfile.eyeColor} eyes",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                        Text(
                            text = topProfile.shortBio,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.82f),
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "Tap card for full profile • Drag or tap X / ♥",
                            style = MaterialTheme.typography.labelSmall,
                            color = NeonCyan.copy(alpha = 0.78f)
                        )
                    }
                }
            }
        }

        // Tactile 3D X / AI Opener / Heart Action Controls
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // 3D X (Swipe Left / Pass)
            Cyber3DIconButton(
                onClick = {
                    scope.launch {
                        offsetX.animateTo(-900f)
                        onPass(topProfile)
                    }
                },
                size = 66.dp,
                accentColor = LaserCrimson,
                containerColor = MaterialTheme.colorScheme.surfaceContainer,
                glowIntensity = glowIntensity,
                modifier = Modifier.testTag("swipe_pass_x_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Pass on ${topProfile.name}",
                    tint = LaserCrimson,
                    modifier = Modifier.size(32.dp)
                )
            }

            // 3D Optional AI Opener Button
            Cyber3DIconButton(
                onClick = { onAskIcebreakers(topProfile) },
                size = 54.dp,
                accentColor = NeonCyan,
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                glowIntensity = glowIntensity,
                modifier = Modifier.testTag("swipe_ai_opener_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.AutoAwesome,
                    contentDescription = "Ask AI for icebreakers",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
            }

            // 3D Heart (Like / Match)
            Cyber3DIconButton(
                onClick = {
                    scope.launch {
                        offsetX.animateTo(900f)
                        onLike(topProfile)
                    }
                },
                size = 66.dp,
                accentColor = NeonMagenta,
                containerColor = NeonMagentaContainerSafe,
                glowIntensity = glowIntensity,
                modifier = Modifier.testTag("swipe_like_heart_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Favorite,
                    contentDescription = "Like ${topProfile.name}",
                    tint = NeonMagenta,
                    modifier = Modifier.size(32.dp)
                )
            }
        }
    }
}

private val NeonMagentaContainerSafe = Color(0xFF3E0B2A)

@Composable
private fun NearbyGridTile(
    profile: DemoProfile,
    glowIntensity: Float,
    onOpen: () -> Unit,
    onPass: () -> Unit,
    onLike: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier
            .fillMaxWidth()
            .neonGlowBorder(
                primaryColor = NeonCyan.copy(alpha = 0.65f),
                secondaryColor = NeonMagenta.copy(alpha = 0.55f),
                cornerRadius = 18.dp,
                borderWidth = 1.dp,
                glowIntensity = glowIntensity * 0.6f
            )
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onOpen)
            .testTag("grid_tile_${profile.id}")
    ) {
        Column {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(0.88f)
            ) {
                ProfilePortraitVisual(
                    profile = profile,
                    showMonogramCaption = false,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(64.dp)
                        .align(Alignment.BottomCenter)
                        .background(
                            Brush.verticalGradient(listOf(Color.Transparent, Color(0xE0050610)))
                        )
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = CyberVoid.copy(alpha = 0.85f),
                    border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(8.dp)
                ) {
                    Text(
                        text = "${profile.approxDistanceKm} km",
                        style = MaterialTheme.typography.labelSmall,
                        color = NeonCyan,
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                    )
                }
                if (profile.isPaidMember) {
                    VipCrownBadge(
                        compact = true,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(8.dp)
                    )
                }
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(horizontal = 10.dp, vertical = 8.dp)
                ) {
                    Text(
                        text = "${profile.name}, ${profile.age}",
                        style = MaterialTheme.typography.titleSmall,
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = profile.headline,
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.8f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 4.dp, vertical = 2.dp),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                IconButton(
                    onClick = onPass,
                    modifier = Modifier.testTag("grid_pass_${profile.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = "Pass on ${profile.name}",
                        tint = LaserCrimson,
                        modifier = Modifier.size(22.dp)
                    )
                }
                IconButton(
                    onClick = onLike,
                    modifier = Modifier.testTag("grid_like_${profile.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Favorite,
                        contentDescription = "Like ${profile.name}",
                        tint = NeonMagenta,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun ProfileDetailBottomSheet(
    profile: DemoProfile,
    userInterests: Set<String>,
    following: Boolean,
    glowIntensity: Float,
    onDismiss: () -> Unit,
    onToggleFollow: () -> Unit,
    onPass: () -> Unit,
    onLike: () -> Unit,
    onIcebreakers: () -> Unit,
    onReport: () -> Unit,
    isSubscribed: Boolean = false,
    onSubscribe: () -> Unit = {},
    onSendGift: () -> Unit = {}
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            ProfilePortraitVisual(
                profile = profile,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(220.dp)
                    .clip(RoundedCornerShape(18.dp))
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("${profile.name}, ${profile.age}", style = MaterialTheme.typography.headlineSmall)
                    Text(
                        "${profile.pronouns} • ~${profile.approxDistanceKm} km • ZIP ${profile.zipArea}",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
                IconButton(onClick = onReport) {
                    Icon(Icons.Rounded.ReportProblem, contentDescription = "Block or report", tint = LaserCrimson)
                }
            }
            Text(profile.headline, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.secondary)
            Text(profile.shortBio, style = MaterialTheme.typography.bodyLarge)

            Cyber3DButton(
                onClick = onToggleFollow,
                accentColor = if (following) MaterialTheme.colorScheme.tertiary else NeonCyan,
                secondaryAccent = NeonMagenta,
                faceColor = if (following) MaterialTheme.colorScheme.tertiaryContainer else MaterialTheme.colorScheme.surfaceContainerHigh,
                glowIntensity = glowIntensity * 0.75f,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("detail_follow_button")
            ) {
                Icon(
                    imageVector = if (following) Icons.Rounded.Check else Icons.Rounded.PersonAdd,
                    contentDescription = null,
                    tint = if (following) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(6.dp))
                Text(
                    text = if (following) "FOLLOWING ${profile.name.uppercase()}" else "FOLLOW ${profile.name.uppercase()}",
                    color = if (following) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.onSurface,
                    fontWeight = FontWeight.Bold
                )
            }

            // Creator Subscribe + Virtual Gift Row
            val offer = MonetizationCatalog.offerForCreator(profile.id, profile.name, "@${profile.name.lowercase()}")
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Cyber3DButton(
                    onClick = onSubscribe,
                    accentColor = if (isSubscribed) CyberMint else NeonMagenta,
                    secondaryAccent = NeonCyan,
                    faceColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    glowIntensity = glowIntensity * 0.65f,
                    modifier = Modifier.weight(1.3f).testTag("detail_subscribe_button")
                ) {
                    Icon(Icons.Rounded.Star, contentDescription = null, tint = if (isSubscribed) CyberMint else NeonMagenta, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(
                        text = if (isSubscribed) "Subscribed" else "Sub ${RevenueShareCalculator.formatUsd(offer.monthlyPriceCents)}",
                        color = if (isSubscribed) CyberMint else NeonMagenta,
                        fontWeight = FontWeight.Bold,
                        style = MaterialTheme.typography.labelLarge
                    )
                }
                Cyber3DButton(
                    onClick = onSendGift,
                    accentColor = NeonAmber,
                    secondaryAccent = NeonMagenta,
                    faceColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    glowIntensity = glowIntensity * 0.65f,
                    modifier = Modifier.weight(1f).testTag("detail_send_gift_button")
                ) {
                    Icon(Icons.Rounded.CardGiftcard, contentDescription = null, tint = NeonAmber, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Gift", color = NeonAmber, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(profile.height, profile.bodyType, "${profile.eyeColor} eyes", profile.race, profile.relationshipGoal.label)
                    .forEach { stat ->
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = MaterialTheme.colorScheme.surfaceContainerHigh
                        ) {
                            Text(
                                text = stat,
                                style = MaterialTheme.typography.labelMedium,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                            )
                        }
                    }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                profile.interests.forEach { interest ->
                    val shared = interest in userInterests
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = if (shared) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainer
                    ) {
                        Text(
                            text = if (shared) "★ $interest" else interest,
                            style = MaterialTheme.typography.labelMedium,
                            color = if (shared) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedButton(
                    onClick = onPass,
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = null, tint = LaserCrimson)
                    Spacer(Modifier.width(4.dp))
                    Text("Pass", color = LaserCrimson)
                }
                OutlinedButton(
                    onClick = onIcebreakers,
                    modifier = Modifier.weight(1f).height(48.dp)
                ) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(4.dp))
                    Text("AI Opener", color = MaterialTheme.colorScheme.primary)
                }
                Cyber3DButton(
                    onClick = onLike,
                    accentColor = NeonMagenta,
                    secondaryAccent = NeonCyan,
                    faceColor = NeonMagenta,
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Rounded.Favorite, contentDescription = null, tint = CyberVoid, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Like", color = CyberVoid, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun FilterPreferencesSheet(
    initial: DiscoveryPreferencesEntity,
    onDismiss: () -> Unit,
    onApply: (DiscoveryPreferencesEntity) -> Unit,
    onReset: () -> Unit
) {
    var distance by remember { mutableFloatStateOf(initial.maxDistanceKm.toFloat()) }
    var ageRange by remember { mutableStateOf(initial.minAge.toFloat()..initial.maxAge.toFloat()) }
    var gender by remember { mutableStateOf(initial.genderFilterEnum()) }
    var goal by remember { mutableStateOf(initial.goalFilterEnum()) }
    var bodyType by remember { mutableStateOf(initial.preferredBodyType) }
    var selectedInterests by remember { mutableStateOf(initial.preferredInterests().toSet()) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Text("DISCOVERY FILTERS", style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
                TextButton(onClick = onReset, modifier = Modifier.testTag("filter_reset_button")) {
                    Text("Reset", color = NeonMagenta)
                }
            }

            Column {
                Text("Max distance: ${distance.roundToInt()} km", style = MaterialTheme.typography.titleSmall)
                Slider(value = distance, onValueChange = { distance = it }, valueRange = 1f..50f)
            }

            Column {
                Text(
                    "Age range: ${ageRange.start.roundToInt()} – ${ageRange.endInclusive.roundToInt()}",
                    style = MaterialTheme.typography.titleSmall
                )
                RangeSlider(value = ageRange, onValueChange = { ageRange = it }, valueRange = 18f..65f)
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Looking for", style = MaterialTheme.typography.titleSmall)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GenderFilterOption.entries.forEach { opt ->
                        FilterChip(
                            selected = gender == opt,
                            onClick = { gender = opt },
                            label = { Text(opt.label) },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = MaterialTheme.colorScheme.primaryContainer)
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Body type", style = MaterialTheme.typography.titleSmall)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    (listOf("Any") + NearbyCatalog.bodyTypeOptions.filter { it != "Prefer not to say" }).forEach { opt ->
                        FilterChip(
                            selected = bodyType == opt,
                            onClick = { bodyType = opt },
                            label = { Text(opt) }
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Goal", style = MaterialTheme.typography.titleSmall)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    RelationshipGoal.entries.forEach { opt ->
                        FilterChip(
                            selected = goal == opt,
                            onClick = { goal = opt },
                            label = { Text(opt.label) }
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("Interests", style = MaterialTheme.typography.titleSmall)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    NearbyCatalog.allInterests.forEach { interest ->
                        val active = interest in selectedInterests
                        FilterChip(
                            selected = active,
                            onClick = {
                                selectedInterests = if (active) selectedInterests - interest
                                else selectedInterests + interest
                            },
                            label = { Text(interest) }
                        )
                    }
                }
            }

            Cyber3DButton(
                onClick = {
                    onApply(
                        initial.copy(
                            maxDistanceKm = distance.roundToInt().coerceIn(1, 50),
                            minAge = ageRange.start.roundToInt().coerceAtLeast(18),
                            maxAge = ageRange.endInclusive.roundToInt().coerceAtLeast(ageRange.start.roundToInt()),
                            genderPreference = gender.name,
                            relationshipGoalFilter = goal.name,
                            preferredBodyType = bodyType,
                            preferredInterestsCsv = selectedInterests.joinToString(",")
                        )
                    )
                },
                accentColor = NeonCyan,
                secondaryAccent = NeonMagenta,
                faceColor = NeonCyan,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("apply_filters_button")
            ) {
                Text("APPLY FILTERS", color = CyberVoid, fontWeight = FontWeight.Bold)
            }
        }
    }
}
