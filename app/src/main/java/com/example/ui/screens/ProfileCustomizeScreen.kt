package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddAPhoto
import androidx.compose.material.icons.outlined.DynamicFeed
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.PersonOutline
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CameraAlt
import androidx.compose.material.icons.rounded.DynamicFeed
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Sensors
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Verified
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.GalleryPhotoEntity
import com.example.data.local.PulsePostEntity
import com.example.data.local.UserProfileEntity
import com.example.data.style.ParsedProfileStyle
import com.example.data.style.ProfileCssParser
import com.example.ui.components.Cyber3DButton
import com.example.ui.components.CyberImageBackdrop
import com.example.ui.components.GalleryFifteenSlotGrid
import com.example.ui.components.PhotoCarouselDialog
import com.example.ui.components.neonGlowBorder
import com.example.data.model.RevenueShareCalculator
import com.example.ui.theme.CyberMint
import com.example.ui.theme.CyberVoid
import com.example.ui.theme.LaserCrimson
import com.example.ui.theme.NeonAmber
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonMagenta
import com.example.viewmodel.BioPolishState
import com.example.viewmodel.SocialDataState

private enum class ProfilePageTab(
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
) {
    POSTS("Posts", Icons.Rounded.DynamicFeed, Icons.Outlined.DynamicFeed, "profile_tab_posts"),
    PHOTOS("Photos", Icons.Rounded.PhotoLibrary, Icons.Outlined.PhotoLibrary, "profile_tab_photos"),
    ABOUT("About", Icons.Rounded.Person, Icons.Outlined.PersonOutline, "profile_tab_about"),
    STYLE("Style", Icons.Rounded.Palette, Icons.Outlined.Palette, "profile_tab_style")
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProfileCustomizeScreen(
    userProfile: UserProfileEntity,
    socialState: SocialDataState,
    bioPolishState: BioPolishState,
    glowIntensity: Float,
    darkMode: Boolean,
    username: String? = null,
    onSaveProfile: (UserProfileEntity) -> Unit,
    onRequestBioPolish: (UserProfileEntity) -> Unit,
    onDismissBioPolish: () -> Unit,
    onSetGalleryPhoto: (slotIndex: Int, uri: String) -> Unit,
    onToggleLikeGalleryPhoto: (GalleryPhotoEntity) -> Unit,
    onAddPhotoComment: (photoId: String, text: String) -> Unit,
    onDeleteGalleryPhoto: (photoId: String) -> Unit,
    onToggleFollow: (profileId: String, name: String, handle: String) -> Unit,
    onAddCustomInterest: (String) -> Unit,
    onRemoveCustomInterest: (String) -> Unit,
    onCreatePost: (caption: String, mediaType: String, mediaUris: List<String>) -> Unit = { _, _, _ -> },
    onToggleLikePost: (PulsePostEntity) -> Unit = {},
    onToggleSavePost: (PulsePostEntity) -> Unit = {},
    onSharePost: (PulsePostEntity) -> Unit = {},
    onAddPostComment: (postId: String, text: String) -> Unit = { _, _ -> },
    onOpenGoLive: () -> Unit = {},
    isPaidMember: Boolean = false,
    onlyVisibleToPaidMembers: Boolean = false,
    onOpenPaywall: () -> Unit = {},
    coinBalance: Int = 0,
    pendingCreatorCents: Long = 0L,
    onOpenWallet: () -> Unit = {},
    onOpenCreatorDashboard: () -> Unit = {},
    onGiftPhoto: ((GalleryPhotoEntity) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var activeTab by remember { mutableStateOf(ProfilePageTab.POSTS) }
    var showEditSheet by remember { mutableStateOf(false) }
    var showPostComposer by remember { mutableStateOf(false) }
    var commentingPost by remember { mutableStateOf<PulsePostEntity?>(null) }
    var pickingSlotIndex by remember { mutableStateOf(0) }
    var carouselStartIndex by remember { mutableStateOf<Int?>(null) }
    var showFollowSheetMode by remember { mutableStateOf<String?>(null) }
    var showEmptyPhotoSlots by remember { mutableStateOf(true) }
    var customInterestInput by remember { mutableStateOf("") }

    // Live style draft (updates hero cover & bio instantly before saving)
    var backgroundPresetId by remember(userProfile.backgroundPresetId) { mutableStateOf(userProfile.backgroundPresetId) }
    var customBackgroundUri by remember(userProfile.customBackgroundUri) { mutableStateOf(userProfile.customBackgroundUri) }
    var customCss by remember(userProfile.customCss) { mutableStateOf(userProfile.customCss) }
    val parsedStyle = remember(customCss) { ProfileCssParser.parse(customCss) }

    val styledProfile = remember(userProfile, backgroundPresetId, customBackgroundUri, customCss) {
        userProfile.copy(
            backgroundPresetId = backgroundPresetId,
            customBackgroundUri = customBackgroundUri,
            customCss = customCss
        )
    }

    val myGalleryPhotos = remember(socialState.galleryPhotos) { socialState.myGalleryPhotos() }
    val myPosts = remember(socialState.posts) { socialState.posts.filter { it.authorId == "me" } }
    val myVods = remember(myPosts) { myPosts.filter { it.isVod } }
    val nextEmptySlot = remember(myGalleryPhotos) {
        val used = myGalleryPhotos.map { it.slotIndex }.toSet()
        (0 until 15).firstOrNull { it !in used } ?: 0
    }

    val displayName = userProfile.displayName.ifBlank { username ?: "Nearby Member" }
    val handle = "@${(username ?: displayName.lowercase().replace(" ", "_")).ifBlank { "you" }}"
    val allInterests = remember(userProfile.interestsCsv, userProfile.customInterestsCsv) {
        (userProfile.interestList() + userProfile.customInterestList()).distinct()
    }

    val avatarPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
        if (uri != null) onSaveProfile(styledProfile.copy(photoUri1 = uri.toString()))
    }
    val photo2Picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
        if (uri != null) onSaveProfile(styledProfile.copy(photoUri2 = uri.toString()))
    }
    val vaultPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
        if (uri != null) onSetGalleryPhoto(pickingSlotIndex, uri.toString())
    }

    Box(modifier = modifier.fillMaxSize()) {
        if (darkMode) {
            CyberImageBackdrop(imageRes = R.drawable.img_cyber_cube, scrimAlpha = 0.88f)
        } else {
            Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background))
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // 1. SOCIAL MEDIA HERO HEADER (Cover Banner + Overlapping Avatar + Bio + Stats + Actions)
            item(key = "social_hero") {
                SocialProfileHero(
                    profile = styledProfile,
                    displayName = displayName,
                    handle = handle,
                    style = parsedStyle,
                    globalGlow = glowIntensity,
                    postCount = myPosts.size,
                    photoCount = myGalleryPhotos.size,
                    followerCount = socialState.followerCount,
                    followingCount = socialState.followingCount,
                    interests = allInterests,
                    onChangeAvatar = {
                        avatarPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    onOpenStyle = { activeTab = ProfilePageTab.STYLE },
                    onShareProfile = {
                        val send = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_TEXT, "Check out $displayName ($handle) on Nearby: ${userProfile.headline}")
                        }
                        context.startActivity(Intent.createChooser(send, "Share profile"))
                    },
                    onTapPosts = { activeTab = ProfilePageTab.POSTS },
                    onTapPhotos = { activeTab = ProfilePageTab.PHOTOS },
                    onTapFollowers = { showFollowSheetMode = "followers" },
                    onTapFollowing = { showFollowSheetMode = "following" },
                    onEditProfile = { showEditSheet = true },
                    onNewPost = { showPostComposer = true },
                    onGoLive = onOpenGoLive,
                    isPaidMember = isPaidMember,
                    onlyVisibleToPaidMembers = onlyVisibleToPaidMembers,
                    onOpenPaywall = onOpenPaywall
                )
            }

            // 1.5. WALLET & CREATOR STUDIO QUICK BAR
            item(key = "monetization_quick_bar") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Cyber3DButton(
                        onClick = onOpenWallet,
                        accentColor = NeonAmber,
                        secondaryAccent = NeonMagenta,
                        faceColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        glowIntensity = glowIntensity * 0.65f,
                        modifier = Modifier.weight(1f).testTag("profile_open_wallet_button")
                    ) {
                        Icon(Icons.Rounded.MonetizationOn, contentDescription = null, tint = NeonAmber, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("%,d Coins".format(coinBalance), color = NeonAmber, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
                    }
                    Cyber3DButton(
                        onClick = onOpenCreatorDashboard,
                        accentColor = CyberMint,
                        secondaryAccent = NeonCyan,
                        faceColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        glowIntensity = glowIntensity * 0.65f,
                        modifier = Modifier.weight(1f).testTag("profile_open_creator_studio_button")
                    ) {
                        Icon(Icons.Rounded.TrendingUp, contentDescription = null, tint = CyberMint, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(5.dp))
                        Text("Studio ${RevenueShareCalculator.formatUsd(pendingCreatorCents)}", color = CyberMint, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
                    }
                }
            }

            // 2. CLEAN 4-TAB SOCIAL MENU: Posts | Photos | About | Style
            item(key = "profile_tabs") {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(4.dp),
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        ProfilePageTab.entries.forEach { tab ->
                            val selected = activeTab == tab
                            Surface(
                                shape = RoundedCornerShape(12.dp),
                                color = if (selected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent,
                                border = if (selected) BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)) else null,
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .clickable { activeTab = tab }
                                    .testTag(tab.testTag)
                            ) {
                                Column(
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Icon(
                                        imageVector = if (selected) tab.selectedIcon else tab.unselectedIcon,
                                        contentDescription = tab.label,
                                        tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = if (tab == ProfilePageTab.PHOTOS && myGalleryPhotos.isNotEmpty()) {
                                            "Photos (${myGalleryPhotos.size})"
                                        } else {
                                            tab.label
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // 3. TAB CONTENT
            when (activeTab) {
                ProfilePageTab.POSTS -> {
                    if (myPosts.isEmpty()) {
                        item(key = "empty_my_posts") {
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = MaterialTheme.colorScheme.surfaceContainer,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Outlined.DynamicFeed,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.primary,
                                        modifier = Modifier.size(34.dp)
                                    )
                                    Text(
                                        text = "Share your first post",
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Text(
                                        text = "Updates, photo drops, videos, and saved Live VODs appear right on your profile page.",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        textAlign = TextAlign.Center
                                    )
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Cyber3DButton(
                                            onClick = { showPostComposer = true },
                                            accentColor = NeonCyan,
                                            secondaryAccent = NeonMagenta,
                                            faceColor = NeonCyan,
                                            glowIntensity = glowIntensity * 0.8f,
                                            modifier = Modifier.weight(1f).testTag("profile_empty_post_button")
                                        ) {
                                            Icon(Icons.Rounded.Add, contentDescription = null, tint = CyberVoid, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("New Post", color = CyberVoid, fontWeight = FontWeight.Bold)
                                        }
                                        OutlinedButton(
                                            onClick = onOpenGoLive,
                                            border = BorderStroke(1.dp, LaserCrimson),
                                            modifier = Modifier.weight(1f).height(48.dp)
                                        ) {
                                            Icon(Icons.Rounded.Sensors, contentDescription = null, tint = LaserCrimson, modifier = Modifier.size(16.dp))
                                            Spacer(Modifier.width(4.dp))
                                            Text("Go Live", color = LaserCrimson)
                                        }
                                    }
                                }
                            }
                        }
                    } else {
                        items(myPosts, key = { it.id }) { post ->
                            Box(modifier = Modifier.padding(horizontal = 14.dp)) {
                                PulsePostCard(
                                    post = post,
                                    commentCount = socialState.commentsForPost(post.id).size,
                                    isFollowing = false,
                                    glowIntensity = glowIntensity,
                                    onToggleLike = { onToggleLikePost(post) },
                                    onOpenComments = { commentingPost = post },
                                    onShare = {
                                        onSharePost(post)
                                        val send = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_TEXT, "$displayName ($handle) on Nearby: ${post.caption}")
                                        }
                                        context.startActivity(Intent.createChooser(send, "Share post"))
                                    },
                                    onToggleSave = { onToggleSavePost(post) },
                                    onToggleFollow = {}
                                )
                            }
                        }
                    }
                }

                // NEAT "PHOTOS" MENU WITH PORTRAITS + 15-SLOT GALLERY
                ProfilePageTab.PHOTOS -> {
                    item(key = "photos_menu_card") {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                // Header + +Add button
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Text(
                                                text = "Photos",
                                                style = MaterialTheme.typography.titleMedium,
                                                color = MaterialTheme.colorScheme.primary
                                            )
                                            Surface(
                                                shape = RoundedCornerShape(50),
                                                color = MaterialTheme.colorScheme.primaryContainer
                                            ) {
                                                Text(
                                                    text = "${myGalleryPhotos.size} / 15",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                        Text(
                                            text = "Tap any photo for 3D view, likes & comments",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Cyber3DButton(
                                        onClick = {
                                            pickingSlotIndex = nextEmptySlot
                                            vaultPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                        },
                                        accentColor = NeonMagenta,
                                        secondaryAccent = NeonCyan,
                                        faceColor = NeonMagenta,
                                        lipDepth = 2.dp,
                                        glowIntensity = glowIntensity * 0.65f,
                                        modifier = Modifier
                                            .width(96.dp)
                                            .testTag("photos_add_next_button")
                                    ) {
                                        Icon(Icons.Rounded.Add, contentDescription = null, tint = CyberVoid, modifier = Modifier.size(16.dp))
                                        Spacer(Modifier.width(2.dp))
                                        Text("Add", color = CyberVoid, fontWeight = FontWeight.Bold)
                                    }
                                }

                                // Compact Featured Portraits Row (Main Avatar + Portrait 2)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    CompactPortraitSlot(
                                        label = "Main Avatar",
                                        uri = userProfile.photoUri1,
                                        onClick = {
                                            avatarPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                        },
                                        modifier = Modifier.weight(1f).testTag("photos_main_avatar_slot")
                                    )
                                    CompactPortraitSlot(
                                        label = "Featured #2",
                                        uri = userProfile.photoUri2,
                                        onClick = {
                                            photo2Picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                        },
                                        modifier = Modifier.weight(1f).testTag("photos_featured_2_slot")
                                    )
                                }

                                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                                // Filter Chips: All 15 Slots vs Uploaded Only
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    FilterChip(
                                        selected = showEmptyPhotoSlots,
                                        onClick = { showEmptyPhotoSlots = true },
                                        label = { Text("All Slots (15)") },
                                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = MaterialTheme.colorScheme.primaryContainer),
                                        modifier = Modifier.testTag("photos_filter_all")
                                    )
                                    FilterChip(
                                        selected = !showEmptyPhotoSlots,
                                        onClick = { showEmptyPhotoSlots = false },
                                        label = { Text("Uploaded (${myGalleryPhotos.size})") },
                                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = MaterialTheme.colorScheme.primaryContainer),
                                        modifier = Modifier.testTag("photos_filter_uploaded")
                                    )
                                }

                                // Neat 3-column Photo Grid
                                GalleryFifteenSlotGrid(
                                    photos = myGalleryPhotos,
                                    photoComments = socialState.photoComments,
                                    isOwnProfile = true,
                                    glowIntensity = glowIntensity,
                                    showEmptySlots = showEmptyPhotoSlots,
                                    onPickSlot = { slotIdx ->
                                        pickingSlotIndex = slotIdx
                                        vaultPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                    },
                                    onOpenPhoto = { idx -> carouselStartIndex = idx }
                                )
                            }
                        }
                    }
                }

                // CLEAN SOCIAL "ABOUT" TAB
                ProfilePageTab.ABOUT -> {
                    item(key = "about_details") {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("About", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                                    OutlinedButton(onClick = { showEditSheet = true }) {
                                        Icon(Icons.Outlined.Edit, contentDescription = null, modifier = Modifier.size(15.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Edit")
                                    }
                                }
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    listOf(
                                        "Gender" to userProfile.genderIdentity.ifBlank { "—" },
                                        "Looking for" to userProfile.sexualOrientation.ifBlank { "—" },
                                        "Goal" to userProfile.goalEnum().label,
                                        "Birthday" to userProfile.birthdayIso.ifBlank { "—" },
                                        "ZIP" to userProfile.zipCode.ifBlank { "—" },
                                        "Height" to userProfile.height.ifBlank { "—" },
                                        "Body" to userProfile.bodyType.ifBlank { "—" },
                                        "Eyes" to userProfile.eyeColor.ifBlank { "—" },
                                        "Race" to userProfile.race.ifBlank { "—" }
                                    ).forEach { (k, v) ->
                                        Surface(
                                            shape = RoundedCornerShape(12.dp),
                                            color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                                        ) {
                                            Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)) {
                                                Text(k.uppercase(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                Text(v, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurface)
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    item(key = "about_interests") {
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 14.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text("Interests", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.secondary)
                                FlowRow(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    userProfile.interestList().forEach { interest ->
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = MaterialTheme.colorScheme.primaryContainer
                                        ) {
                                            Text(
                                                text = interest,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.primary,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                            )
                                        }
                                    }
                                    userProfile.customInterestList().forEach { custom ->
                                        FilterChip(
                                            selected = true,
                                            onClick = { onRemoveCustomInterest(custom) },
                                            label = { Text("$custom ×") },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer
                                            )
                                        )
                                    }
                                }
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedTextField(
                                        value = customInterestInput,
                                        onValueChange = { customInterestInput = it },
                                        label = { Text("Add custom interest") },
                                        singleLine = true,
                                        modifier = Modifier.weight(1f).testTag("custom_interest_input")
                                    )
                                    Cyber3DButton(
                                        onClick = {
                                            if (customInterestInput.isNotBlank()) {
                                                onAddCustomInterest(customInterestInput)
                                                customInterestInput = ""
                                            }
                                        },
                                        accentColor = NeonMagenta,
                                        secondaryAccent = NeonCyan,
                                        faceColor = NeonMagenta,
                                        lipDepth = 2.dp,
                                        glowIntensity = glowIntensity * 0.5f,
                                        modifier = Modifier.width(86.dp).testTag("custom_interest_add_button")
                                    ) {
                                        Text("+ Add", color = CyberVoid, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }

                    if (myVods.isNotEmpty()) {
                        item(key = "about_vods") {
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = MaterialTheme.colorScheme.surfaceContainer,
                                border = BorderStroke(1.dp, NeonMagenta.copy(alpha = 0.45f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 14.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text("Saved Live VODs (${myVods.size})", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.secondary)
                                    myVods.forEach { vod ->
                                        Text("• ${vod.caption}", style = MaterialTheme.typography.bodySmall)
                                    }
                                }
                            }
                        }
                    }
                }

                // LIVE CSS & COVER BACKGROUND CUSTOMIZER
                ProfilePageTab.STYLE -> {
                    item(key = "style_editor") {
                        Box(modifier = Modifier.padding(horizontal = 14.dp)) {
                            ProfileStyleEditorSection(
                                backgroundPresetId = backgroundPresetId,
                                customBackgroundUri = customBackgroundUri,
                                customCss = customCss,
                                glowIntensity = glowIntensity,
                                onSelectPreset = {
                                    backgroundPresetId = it
                                    customBackgroundUri = null
                                },
                                onSetCustomBackground = { customBackgroundUri = it },
                                onCssChange = { customCss = it },
                                onSaveStyle = { onSaveProfile(styledProfile) }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showEditSheet) {
        EditProfileSheet(
            userProfile = styledProfile,
            bioPolishState = bioPolishState,
            glowIntensity = glowIntensity,
            onDismiss = { showEditSheet = false },
            onSave = onSaveProfile,
            onRequestBioPolish = onRequestBioPolish,
            onDismissBioPolish = onDismissBioPolish,
            onAddCustomInterest = onAddCustomInterest,
            onRemoveCustomInterest = onRemoveCustomInterest
        )
    }

    if (showPostComposer) {
        CreatePostSheet(
            glowIntensity = glowIntensity,
            onDismiss = { showPostComposer = false },
            onPublish = { caption, mediaType, uris ->
                onCreatePost(caption, mediaType, uris)
                showPostComposer = false
                activeTab = ProfilePageTab.POSTS
            }
        )
    }

    commentingPost?.let { post ->
        PostCommentsSheet(
            post = post,
            comments = socialState.commentsForPost(post.id),
            glowIntensity = glowIntensity,
            onDismiss = { commentingPost = null },
            onSendComment = { text -> onAddPostComment(post.id, text) }
        )
    }

    carouselStartIndex?.let { startIdx ->
        PhotoCarouselDialog(
            photos = myGalleryPhotos,
            initialIndex = startIdx,
            allPhotoComments = socialState.photoComments,
            isOwnProfile = true,
            glowIntensity = glowIntensity,
            onDismiss = { carouselStartIndex = null },
            onToggleLike = onToggleLikeGalleryPhoto,
            onAddComment = onAddPhotoComment,
            onDeletePhoto = onDeleteGalleryPhoto,
            onSendGiftClick = onGiftPhoto
        )
    }

    showFollowSheetMode?.let { mode ->
        val items = if (mode == "followers") {
            socialState.follows.filter { it.followsYou }
        } else {
            socialState.follows.filter { it.isFollowing }
        }
        FollowListSheet(
            mode = mode,
            items = items,
            onDismiss = { showFollowSheetMode = null },
            onToggleFollow = onToggleFollow
        )
    }
}

@Composable
private fun SocialProfileHero(
    profile: UserProfileEntity,
    displayName: String,
    handle: String,
    style: ParsedProfileStyle,
    globalGlow: Float,
    postCount: Int,
    photoCount: Int,
    followerCount: Int,
    followingCount: Int,
    interests: List<String>,
    onChangeAvatar: () -> Unit,
    onOpenStyle: () -> Unit,
    onShareProfile: () -> Unit,
    onTapPosts: () -> Unit,
    onTapPhotos: () -> Unit,
    onTapFollowers: () -> Unit,
    onTapFollowing: () -> Unit,
    onEditProfile: () -> Unit,
    onNewPost: () -> Unit,
    onGoLive: () -> Unit,
    isPaidMember: Boolean = false,
    onlyVisibleToPaidMembers: Boolean = false,
    onOpenPaywall: () -> Unit = {}
) {
    val bgPreset = profile.backgroundPreset()
    val effectiveGlow = (style.glowDp / 16f) * globalGlow

    Surface(
        shape = RoundedCornerShape(bottomStart = 26.dp, bottomEnd = 26.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, style.borderColor.copy(alpha = 0.45f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            // Cover Banner + Overlapping Avatar Row (clean Box overlay, zero dead whitespace)
            Box(modifier = Modifier.fillMaxWidth()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(148.dp)
                ) {
                    val model: Any = profile.customBackgroundUri ?: bgPreset.drawableRes
                    val previewPainter = if (LocalInspectionMode.current && profile.customBackgroundUri == null) {
                        painterResource(bgPreset.drawableRes)
                    } else null
                    AsyncImage(
                        model = model,
                        contentDescription = "Profile cover background",
                        placeholder = previewPainter,
                        error = previewPainter,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    listOf(
                                        style.backgroundColor.copy(alpha = (style.backgroundOpacity * 0.35f).coerceIn(0.15f, 0.7f)),
                                        style.backgroundColor.copy(alpha = (style.backgroundOpacity * 0.85f).coerceIn(0.45f, 0.95f))
                                    )
                                )
                            )
                    )

                    // Top-right Share & Style quick buttons (48dp touch targets)
                    Row(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(horizontal = 8.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        IconButton(
                            onClick = onOpenStyle,
                            modifier = Modifier.testTag("profile_cover_style_button")
                        ) {
                            Surface(shape = CircleShape, color = CyberVoid.copy(alpha = 0.65f), modifier = Modifier.size(36.dp)) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Outlined.Palette, contentDescription = "Customize style", tint = NeonCyan, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                        IconButton(
                            onClick = onShareProfile,
                            modifier = Modifier.testTag("profile_share_button")
                        ) {
                            Surface(shape = CircleShape, color = CyberVoid.copy(alpha = 0.65f), modifier = Modifier.size(36.dp)) {
                                Box(contentAlignment = Alignment.Center) {
                                    Icon(Icons.Outlined.Share, contentDescription = "Share profile", tint = Color.White, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }

                // Overlapping Avatar + Badges Row positioned neatly over cover edge
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 104.dp, start = 16.dp, end = 16.dp),
                    verticalAlignment = Alignment.Bottom,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Box(
                        modifier = Modifier
                            .size(92.dp)
                            .clickable(onClick = onChangeAvatar)
                            .testTag("profile_avatar_edit")
                    ) {
                        Box(
                            modifier = Modifier
                                .size(92.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.surface)
                                .padding(4.dp)
                                .neonGlowBorder(
                                    primaryColor = style.accentColor,
                                    secondaryColor = style.borderColor,
                                    cornerRadius = 46.dp,
                                    borderWidth = 2.5.dp,
                                    glowIntensity = effectiveGlow
                                )
                                .clip(CircleShape)
                                .background(CyberVoid)
                        ) {
                            if (!profile.photoUri1.isNullOrBlank()) {
                                AsyncImage(
                                    model = profile.photoUri1,
                                    contentDescription = "Profile photo",
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                    Text(
                                        text = displayName.take(1).uppercase(),
                                        style = MaterialTheme.typography.headlineLarge,
                                        color = style.accentColor
                                    )
                                }
                            }
                        }
                        Surface(
                            shape = CircleShape,
                            color = style.accentColor,
                            border = BorderStroke(2.dp, MaterialTheme.colorScheme.surface),
                            modifier = Modifier
                                .align(Alignment.BottomEnd)
                                .size(28.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(Icons.Rounded.CameraAlt, contentDescription = "Change profile photo", tint = CyberVoid, modifier = Modifier.size(14.dp))
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.padding(bottom = 8.dp),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = NeonMagenta.copy(alpha = 0.16f),
                            border = BorderStroke(1.dp, NeonMagenta.copy(alpha = 0.65f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(3.dp)
                            ) {
                                Icon(Icons.Rounded.Verified, contentDescription = null, tint = NeonMagenta, modifier = Modifier.size(13.dp))
                                Text("18+", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary, fontWeight = FontWeight.Bold)
                            }
                        }
                        if (isPaidMember) {
                            VipCrownBadge(
                                modifier = Modifier
                                    .clickable(onClick = onOpenPaywall)
                                    .testTag("profile_vip_badge")
                            )
                        } else {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = VipGold.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, VipGold.copy(alpha = 0.65f)),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(50))
                                    .clickable(onClick = onOpenPaywall)
                                    .testTag("profile_get_vip_chip")
                            ) {
                                Text(
                                    text = "Get VIP",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = VipGold,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                        if (isPaidMember && onlyVisibleToPaidMembers) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = NeonCyan.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.6f))
                            ) {
                                Text(
                                    text = "VIP Only",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NeonCyan,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 4.dp)
                                )
                            }
                        }
                        if (profile.zipCode.isNotBlank()) {
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.primaryContainer
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(3.dp)
                                ) {
                                    Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(13.dp))
                                    Text(profile.zipCode, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                    }
                }
            }

            // Identity + Bio + Interests
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text(
                    text = "$displayName, ${profile.age}",
                    style = MaterialTheme.typography.headlineSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    textAlign = style.textAlign,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = "$handle • ${profile.genderIdentity.ifBlank { "Member" }}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    textAlign = style.textAlign,
                    modifier = Modifier.fillMaxWidth()
                )
                if (profile.headline.isNotBlank()) {
                    Text(
                        text = profile.headline,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.secondary,
                        textAlign = style.textAlign,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                Text(
                    text = profile.bio.ifBlank { "Tap Edit Profile to introduce yourself or drop your first post below." },
                    fontSize = style.fontSizeSp.sp,
                    lineHeight = (style.fontSizeSp + 5f).sp,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.9f),
                    textAlign = style.textAlign,
                    modifier = Modifier.fillMaxWidth()
                )

                if (interests.isNotEmpty()) {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        modifier = Modifier.padding(top = 4.dp)
                    ) {
                        items(interests.take(8)) { interest ->
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
                            ) {
                                Text(
                                    text = interest,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(Modifier.height(4.dp))

                // 4-Column Social Stats Row
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        StatCell("$postCount", "Posts", MaterialTheme.colorScheme.onSurface, onTapPosts, "profile_posts_stat", Modifier.weight(1f))
                        StatCell("$photoCount", "Photos", MaterialTheme.colorScheme.primary, onTapPhotos, "profile_photos_stat", Modifier.weight(1f))
                        StatCell("$followerCount", "Followers", MaterialTheme.colorScheme.secondary, onTapFollowers, "profile_followers_stat", Modifier.weight(1f))
                        StatCell("$followingCount", "Following", MaterialTheme.colorScheme.tertiary, onTapFollowing, "profile_following_stat", Modifier.weight(1f))
                    }
                }

                Spacer(Modifier.height(4.dp))

                // 3D Action Bar: Edit Profile | New Post | LIVE
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Cyber3DButton(
                        onClick = onEditProfile,
                        accentColor = NeonCyan,
                        secondaryAccent = NeonMagenta,
                        faceColor = NeonCyan,
                        lipDepth = 3.dp,
                        glowIntensity = globalGlow * 0.7f,
                        modifier = Modifier.weight(1f).testTag("profile_edit_button")
                    ) {
                        Icon(Icons.Outlined.Edit, contentDescription = null, tint = CyberVoid, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Edit Profile", color = CyberVoid, fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                    Cyber3DButton(
                        onClick = onNewPost,
                        accentColor = NeonMagenta,
                        secondaryAccent = NeonCyan,
                        faceColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        lipDepth = 3.dp,
                        glowIntensity = globalGlow * 0.55f,
                        modifier = Modifier.weight(1f).testTag("profile_new_post_button")
                    ) {
                        Icon(Icons.Rounded.Add, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Post", color = MaterialTheme.colorScheme.onSurface, fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                    Cyber3DButton(
                        onClick = onGoLive,
                        accentColor = LaserCrimson,
                        secondaryAccent = NeonMagenta,
                        faceColor = LaserCrimson,
                        lipColor = Color(0xFF8C0D2E),
                        lipDepth = 3.dp,
                        glowIntensity = globalGlow * 0.75f,
                        modifier = Modifier.width(88.dp).testTag("profile_go_live_button")
                    ) {
                        Icon(Icons.Rounded.Sensors, contentDescription = null, tint = Color.White, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(3.dp))
                        Text("LIVE", color = Color.White, fontWeight = FontWeight.Bold, maxLines = 1)
                    }
                }
            }
        }
    }
}

@Composable
private fun StatCell(
    count: String,
    label: String,
    valueColor: Color,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 4.dp)
            .testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = count, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = valueColor)
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun CompactPortraitSlot(
    label: String,
    uri: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(
            width = 1.dp,
            color = if (!uri.isNullOrBlank()) MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)
            else MaterialTheme.colorScheme.outlineVariant
        ),
        modifier = modifier
            .height(92.dp)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.fillMaxSize().padding(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainer),
                contentAlignment = Alignment.Center
            ) {
                if (!uri.isNullOrBlank()) {
                    AsyncImage(
                        model = uri,
                        contentDescription = label,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Icon(
                        imageVector = Icons.Outlined.AddAPhoto,
                        contentDescription = "Add $label",
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(label, style = MaterialTheme.typography.labelLarge, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    text = if (!uri.isNullOrBlank()) "Tap to change" else "Tap to upload",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1
                )
            }
        }
    }
}
