package com.example.ui.screens

import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.BookmarkBorder
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.Videocam
import androidx.compose.material.icons.rounded.Bookmark
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Sensors
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.pulltorefresh.PullToRefreshBox
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.AppNotificationEntity
import com.example.data.local.LiveStreamEntity
import com.example.data.local.PostCommentEntity
import com.example.data.local.PulsePostEntity
import com.example.ui.components.Cyber3DButton
import com.example.ui.components.Cyber3DIconButton
import com.example.ui.components.CyberImageBackdrop
import com.example.ui.components.CyberSkeletonCard
import com.example.ui.components.neonGlowBorder
import com.example.data.model.MonetizationCatalog
import com.example.data.model.NearbyCatalog
import com.example.data.model.RevenueShareCalculator
import com.example.ui.theme.CyberMint
import com.example.ui.theme.CyberVoid
import com.example.ui.theme.LaserCrimson
import com.example.ui.theme.NeonAmber
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonMagenta
import com.example.viewmodel.SocialDataState

private enum class PulseFilter(val label: String) {
    ALL("All"),
    TRENDING("Trending"),
    FOLLOWING("Following"),
    VODS("VODs"),
    SAVED("Saved")
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun PulseScreen(
    socialState: SocialDataState,
    isRefreshing: Boolean,
    darkMode: Boolean,
    glowIntensity: Float,
    onRefresh: () -> Unit,
    onOpenGoLive: () -> Unit,
    onOpenLiveStream: (LiveStreamEntity) -> Unit,
    onCreatePost: (caption: String, mediaType: String, mediaUris: List<String>) -> Unit,
    onToggleLikePost: (PulsePostEntity) -> Unit,
    onToggleSavePost: (PulsePostEntity) -> Unit,
    onSharePost: (PulsePostEntity) -> Unit,
    onAddPostComment: (postId: String, text: String) -> Unit,
    onToggleFollow: (profileId: String, name: String, handle: String) -> Unit,
    onMarkNotificationsRead: () -> Unit,
    coinBalance: Int = 0,
    userInterests: List<String> = emptyList(),
    subscribedCreatorIds: Set<String> = emptySet(),
    onOpenWallet: () -> Unit = {},
    onGiftPost: (PulsePostEntity) -> Unit = {},
    onSubscribeCreator: (creatorId: String, name: String, handle: String) -> Unit = { _, _, _ -> },
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var activeFilter by remember { mutableStateOf(PulseFilter.ALL) }
    var visibleLimit by remember { mutableIntStateOf(6) }
    var showComposer by remember { mutableStateOf(false) }
    var showNotifications by remember { mutableStateOf(false) }
    var commentingPost by remember { mutableStateOf<PulsePostEntity?>(null) }

    val filteredPosts = remember(socialState.posts, socialState.follows, activeFilter) {
        when (activeFilter) {
            PulseFilter.ALL -> socialState.posts
            PulseFilter.TRENDING -> socialState.posts.sortedByDescending {
                it.giftCoinTotal * 3 + it.likeCount + it.shareCount * 2
            }
            PulseFilter.FOLLOWING -> socialState.posts.filter {
                it.authorId == "me" || socialState.isFollowing(it.authorId)
            }
            PulseFilter.VODS -> socialState.posts.filter { it.isVod || it.mediaType == "VOD" }
            PulseFilter.SAVED -> socialState.posts.filter { it.savedByUser }
        }
    }

    val suggestedCreators = remember(userInterests) {
        val userSet = userInterests.map { it.lowercase() }.toSet()
        NearbyCatalog.demoProfiles
            .map { profile ->
                val shared = profile.interests.count { it.lowercase() in userSet }
                profile to shared
            }
            .sortedByDescending { it.second }
            .take(6)
    }

    Box(modifier = modifier.fillMaxSize()) {
        if (darkMode) {
            CyberImageBackdrop(imageRes = R.drawable.img_cyber_cube, scrimAlpha = 0.87f)
        } else {
            Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background))
        }

        Column(modifier = Modifier.fillMaxSize()) {
            // Header
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 18.dp, end = 12.dp, top = 10.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "PULSE",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "${socialState.activeLiveStreams.size} live now • ${socialState.posts.size} posts",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                // Coin Wallet Pill
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = NeonAmber.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, NeonAmber.copy(alpha = 0.8f)),
                    onClick = onOpenWallet,
                    modifier = Modifier
                        .padding(end = 4.dp)
                        .testTag("pulse_wallet_pill")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MonetizationOn,
                            contentDescription = "Open wallet",
                            tint = NeonAmber,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "%,d".format(coinBalance),
                            style = MaterialTheme.typography.labelMedium,
                            color = NeonAmber,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }

                // Notifications bell
                IconButton(
                    onClick = {
                        showNotifications = true
                        onMarkNotificationsRead()
                    },
                    modifier = Modifier.testTag("pulse_notifications_button")
                ) {
                    BadgedBox(
                        badge = {
                            if (socialState.unreadNotificationsCount > 0) {
                                Badge(containerColor = NeonMagenta, contentColor = CyberVoid) {
                                    Text("${socialState.unreadNotificationsCount}")
                                }
                            }
                        }
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Notifications,
                            contentDescription = "Notifications",
                            tint = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                // 3D Go Live Button
                Cyber3DButton(
                    onClick = onOpenGoLive,
                    accentColor = LaserCrimson,
                    secondaryAccent = NeonMagenta,
                    faceColor = LaserCrimson,
                    lipColor = Color(0xFF8C0D2E),
                    lipDepth = 3.dp,
                    glowIntensity = glowIntensity,
                    modifier = Modifier
                        .width(106.dp)
                        .testTag("pulse_go_live_button")
                ) {
                    Icon(Icons.Rounded.Sensors, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("LIVE", color = Color.White, fontWeight = FontWeight.Bold, style = MaterialTheme.typography.labelLarge)
                }
            }

            PullToRefreshBox(
                isRefreshing = isRefreshing,
                onRefresh = onRefresh,
                modifier = Modifier.weight(1f)
            ) {
                LazyColumn(
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    // Live Now Discovery Strip
                    item(key = "live_strip") {
                        LiveNowStrip(
                            streams = socialState.activeLiveStreams,
                            glowIntensity = glowIntensity,
                            onGoLive = onOpenGoLive,
                            onOpenStream = onOpenLiveStream
                        )
                    }

                    // Suggested Creators based on shared interests
                    item(key = "suggested_creators") {
                        SuggestedCreatorsStrip(
                            creators = suggestedCreators,
                            isFollowing = { socialState.isFollowing(it) },
                            subscribedCreatorIds = subscribedCreatorIds,
                            onToggleFollow = onToggleFollow,
                            onSubscribe = onSubscribeCreator
                        )
                    }

                    // Filter Chips + Create Post 3D Trigger
                    item(key = "filter_and_compose") {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                items(PulseFilter.entries) { filter ->
                                    FilterChip(
                                        selected = activeFilter == filter,
                                        onClick = { activeFilter = filter },
                                        label = { Text(filter.label) },
                                        modifier = Modifier.testTag("pulse_filter_${filter.name}")
                                    )
                                }
                            }
                            Cyber3DButton(
                                onClick = { showComposer = true },
                                accentColor = NeonCyan,
                                secondaryAccent = NeonMagenta,
                                faceColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                glowIntensity = glowIntensity * 0.7f,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("pulse_create_post_button")
                            ) {
                                Icon(Icons.Rounded.Edit, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = "Drop a status, photos, or video to Pulse…",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                    }

                    if (isRefreshing) {
                        items(2) { CyberSkeletonCard() }
                    } else if (filteredPosts.isEmpty()) {
                        item(key = "empty_pulse") {
                            Surface(
                                shape = RoundedCornerShape(20.dp),
                                color = MaterialTheme.colorScheme.surfaceContainer,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(24.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text("No posts here yet", style = MaterialTheme.typography.titleMedium)
                                    Text(
                                        text = when (activeFilter) {
                                            PulseFilter.TRENDING -> "Send gifts or like posts to push them to Trending!"
                                            PulseFilter.FOLLOWING -> "Follow creators on Pulse or Discover to fill this tab."
                                            PulseFilter.VODS -> "End a live stream and its VOD replay lands right here."
                                            PulseFilter.SAVED -> "Tap the bookmark icon on any Pulse post to save it."
                                            PulseFilter.ALL -> "Be the first to share a post!"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    } else {
                        val pageItems = filteredPosts.take(visibleLimit)
                        items(pageItems, key = { it.id }) { post ->
                            PulsePostCard(
                                post = post,
                                commentCount = socialState.commentsForPost(post.id).size,
                                isFollowing = socialState.isFollowing(post.authorId),
                                glowIntensity = glowIntensity,
                                onToggleLike = { onToggleLikePost(post) },
                                onOpenComments = { commentingPost = post },
                                onShare = {
                                    onSharePost(post)
                                    val send = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_TEXT, "${post.authorName} (${post.authorHandle}) on Nearby Pulse: ${post.caption}")
                                    }
                                    context.startActivity(Intent.createChooser(send, "Share Pulse post"))
                                },
                                onToggleSave = { onToggleSavePost(post) },
                                onToggleFollow = {
                                    onToggleFollow(post.authorId, post.authorName, post.authorHandle)
                                },
                                isSubscribed = post.authorId in subscribedCreatorIds,
                                onGift = { onGiftPost(post) },
                                onSubscribe = {
                                    onSubscribeCreator(post.authorId, post.authorName, post.authorHandle)
                                }
                            )
                        }

                        // Infinite scroll trigger
                        if (filteredPosts.size > visibleLimit) {
                            item(key = "load_more") {
                                OutlinedButton(
                                    onClick = { visibleLimit += 6 },
                                    modifier = Modifier.fillMaxWidth().testTag("pulse_load_more")
                                ) {
                                    Text("Load more posts (${filteredPosts.size - visibleLimit} remaining)")
                                }
                            }
                        }
                    }

                    item { Spacer(Modifier.height(14.dp)) }
                }
            }
        }
    }

    if (showComposer) {
        CreatePostSheet(
            glowIntensity = glowIntensity,
            onDismiss = { showComposer = false },
            onPublish = { caption, mediaType, uris ->
                onCreatePost(caption, mediaType, uris)
                showComposer = false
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

    if (showNotifications) {
        NotificationsSheet(
            notifications = socialState.notifications,
            onDismiss = { showNotifications = false },
            onOpenLive = { id ->
                socialState.liveStreams.find { it.id == id }?.let {
                    showNotifications = false
                    onOpenLiveStream(it)
                }
            }
        )
    }
}

@Composable
private fun LiveNowStrip(
    streams: List<LiveStreamEntity>,
    glowIntensity: Float,
    onGoLive: () -> Unit,
    onOpenStream: (LiveStreamEntity) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Box(modifier = Modifier.size(8.dp).clip(CircleShape).background(LaserCrimson))
                Text("LIVE NOW", style = MaterialTheme.typography.labelMedium, color = LaserCrimson)
            }
            Text("${streams.size} active", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }

        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(streams, key = { it.id }) { stream ->
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    modifier = Modifier
                        .width(210.dp)
                        .neonGlowBorder(
                            primaryColor = LaserCrimson,
                            secondaryColor = NeonMagenta,
                            cornerRadius = 16.dp,
                            borderWidth = 1.5.dp,
                            glowIntensity = glowIntensity * 0.55f
                        )
                        .clip(RoundedCornerShape(16.dp))
                        .clickable { onOpenStream(stream) }
                        .testTag("live_tile_${stream.id}")
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(shape = CircleShape, color = MaterialTheme.colorScheme.secondaryContainer, modifier = Modifier.size(34.dp)) {
                                if (stream.hostPhotoRes != null) {
                                    AsyncImage(model = stream.hostPhotoRes, contentDescription = stream.hostName, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                                } else {
                                    Box(contentAlignment = Alignment.Center) { Text(stream.hostName.take(1), color = NeonMagenta, fontWeight = FontWeight.Bold) }
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(stream.hostName, style = MaterialTheme.typography.titleSmall, maxLines = 1, modifier = Modifier.weight(1f, fill = false))
                                    if (stream.isPrivate) {
                                        Surface(shape = RoundedCornerShape(6.dp), color = NeonMagenta.copy(alpha = 0.22f), border = BorderStroke(1.dp, NeonMagenta)) {
                                            Row(
                                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                                            ) {
                                                Icon(Icons.Rounded.Lock, contentDescription = "Private stream", tint = NeonMagenta, modifier = Modifier.size(10.dp))
                                                Text("PRIV", style = MaterialTheme.typography.labelSmall, color = NeonMagenta)
                                            }
                                        }
                                    }
                                }
                                Text(
                                    text = if (stream.isPrivate) "${stream.allowedViewerIds().size} invited" else "${stream.viewerCount} watching",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (stream.isPrivate) NeonMagenta else LaserCrimson
                                )
                            }
                        }
                        Text(stream.title, style = MaterialTheme.typography.bodySmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        if (stream.giftCoinTotal > 0) {
                            Text(
                                text = "🎁 %,d coins gifted".format(stream.giftCoinTotal),
                                style = MaterialTheme.typography.labelSmall,
                                color = NeonAmber,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
            item(key = "start_live_tile") {
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainerHigh,
                    border = BorderStroke(1.5.dp, NeonCyan.copy(alpha = 0.7f)),
                    modifier = Modifier
                        .width(126.dp)
                        .height(82.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .clickable(onClick = onGoLive)
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
                        Icon(Icons.Outlined.Videocam, contentDescription = null, tint = NeonCyan)
                        Text("Go Live", style = MaterialTheme.typography.labelLarge, color = NeonCyan)
                    }
                }
            }
        }
    }
}

@Composable
private fun SuggestedCreatorsStrip(
    creators: List<Pair<com.example.data.model.DemoProfile, Int>>,
    isFollowing: (String) -> Boolean,
    subscribedCreatorIds: Set<String>,
    onToggleFollow: (profileId: String, name: String, handle: String) -> Unit,
    onSubscribe: (creatorId: String, name: String, handle: String) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("SUGGESTED CREATORS", style = MaterialTheme.typography.labelMedium, color = NeonCyan)
            Text("Matched by interests", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            items(creators, key = { it.first.id }) { (profile, sharedCount) ->
                val offer = MonetizationCatalog.offerForCreator(profile.id, profile.name, "@${profile.name.lowercase()}")
                val following = isFollowing(profile.id)
                val subscribed = profile.id in subscribedCreatorIds
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, if (subscribed) NeonMagenta else MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.width(176.dp)
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Surface(shape = CircleShape, modifier = Modifier.size(34.dp)) {
                                AsyncImage(
                                    model = profile.photoRes,
                                    contentDescription = profile.name,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                Text(profile.name, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, maxLines = 1)
                                Text(
                                    text = if (sharedCount > 0) "$sharedCount shared" else profile.interests.firstOrNull().orEmpty(),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = CyberMint,
                                    maxLines = 1
                                )
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (following) CyberMint.copy(alpha = 0.16f) else NeonCyan.copy(alpha = 0.16f),
                                border = BorderStroke(1.dp, if (following) CyberMint else NeonCyan),
                                onClick = { onToggleFollow(profile.id, profile.name, offer.handle) },
                                modifier = Modifier.weight(1f).height(48.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = if (following) "✓" else "Follow",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (following) CyberMint else NeonCyan,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = if (subscribed) NeonMagenta.copy(alpha = 0.25f) else NeonMagenta.copy(alpha = 0.12f),
                                border = BorderStroke(1.dp, NeonMagenta),
                                onClick = { onSubscribe(profile.id, profile.name, offer.handle) },
                                modifier = Modifier.weight(1.3f).height(48.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = if (subscribed) "Sub ✓" else RevenueShareCalculator.formatUsd(offer.monthlyPriceCents),
                                        style = MaterialTheme.typography.labelSmall,
                                        color = NeonMagenta,
                                        fontWeight = FontWeight.Bold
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
internal fun PulsePostCard(
    post: PulsePostEntity,
    commentCount: Int,
    isFollowing: Boolean,
    glowIntensity: Float,
    onToggleLike: () -> Unit,
    onOpenComments: () -> Unit,
    onShare: () -> Unit,
    onToggleSave: () -> Unit,
    onToggleFollow: () -> Unit,
    isSubscribed: Boolean = false,
    onGift: () -> Unit = {},
    onSubscribe: () -> Unit = {}
) {
    val uriMedia = post.mediaUris()
    val resMedia = post.mediaResList()

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        modifier = Modifier
            .fillMaxWidth()
            .neonGlowBorder(
                primaryColor = if (post.isVod) NeonMagenta.copy(alpha = 0.7f) else NeonCyan.copy(alpha = 0.45f),
                secondaryColor = NeonMagenta.copy(alpha = 0.4f),
                cornerRadius = 20.dp,
                borderWidth = 1.25.dp,
                glowIntensity = glowIntensity * 0.35f
            )
            .testTag("pulse_post_${post.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            // Author Row
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Surface(shape = CircleShape, color = MaterialTheme.colorScheme.primaryContainer, modifier = Modifier.size(42.dp)) {
                    if (post.authorPhotoRes != null) {
                        AsyncImage(model = post.authorPhotoRes, contentDescription = post.authorName, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                    } else {
                        Box(contentAlignment = Alignment.Center) {
                            Text(post.authorName.take(1).uppercase(), color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
                        }
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(post.authorName, style = MaterialTheme.typography.titleSmall)
                        if (post.isVod) {
                            Surface(shape = RoundedCornerShape(6.dp), color = LaserCrimson.copy(alpha = 0.2f), border = BorderStroke(1.dp, LaserCrimson)) {
                                Text("VOD", style = MaterialTheme.typography.labelSmall, color = LaserCrimson, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                            }
                        }
                    }
                    Text(post.authorHandle, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                if (post.authorId != "me") {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (post.authorId.startsWith("demo_")) {
                            IconButton(
                                onClick = onSubscribe,
                                modifier = Modifier.testTag("pulse_sub_${post.authorId}")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = if (isSubscribed) "Subscribed" else "Subscribe to creator",
                                    tint = if (isSubscribed) NeonMagenta else MaterialTheme.colorScheme.onSurfaceVariant,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                        TextButton(
                            onClick = onToggleFollow,
                            modifier = Modifier.testTag("pulse_follow_${post.authorId}")
                        ) {
                            if (isFollowing) {
                                Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.tertiary)
                                Spacer(Modifier.width(3.dp))
                                Text("Following", color = MaterialTheme.colorScheme.tertiary, style = MaterialTheme.typography.labelMedium)
                            } else {
                                Text("+ Follow", color = NeonCyan, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }

            if (post.caption.isNotBlank()) {
                Text(post.caption, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
            }

            // Media Preview (multiple photos, video badge, or VOD replay)
            if (uriMedia.isNotEmpty() || resMedia.isNotEmpty()) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(uriMedia) { uri ->
                        Box(
                            modifier = Modifier
                                .width(250.dp)
                                .height(200.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                        ) {
                            AsyncImage(model = uri, contentDescription = "Post media", contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                            if (post.mediaType == "VIDEO") {
                                Surface(shape = CircleShape, color = CyberVoid.copy(alpha = 0.72f), modifier = Modifier.align(Alignment.Center).size(52.dp)) {
                                    Box(contentAlignment = Alignment.Center) { Icon(Icons.Rounded.PlayArrow, contentDescription = "Video", tint = NeonCyan, modifier = Modifier.size(32.dp)) }
                                }
                            }
                        }
                    }
                    items(resMedia) { resId ->
                        val previewPainter = if (LocalInspectionMode.current) painterResource(resId) else null
                        Box(
                            modifier = Modifier
                                .width(if (resMedia.size == 1) 300.dp else 230.dp)
                                .height(190.dp)
                                .clip(RoundedCornerShape(14.dp))
                        ) {
                            AsyncImage(
                                model = resId,
                                contentDescription = "Post photo",
                                placeholder = previewPainter,
                                error = previewPainter,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            if (post.isVod) {
                                Surface(shape = CircleShape, color = CyberVoid.copy(alpha = 0.75f), modifier = Modifier.align(Alignment.Center).size(54.dp)) {
                                    Box(contentAlignment = Alignment.Center) { Icon(Icons.Rounded.PlayArrow, contentDescription = "VOD Replay", tint = NeonMagenta, modifier = Modifier.size(34.dp)) }
                                }
                                val mins = post.vodDurationSec / 60
                                val secs = post.vodDurationSec % 60
                                Surface(shape = RoundedCornerShape(6.dp), color = CyberVoid.copy(alpha = 0.85f), modifier = Modifier.align(Alignment.BottomEnd).padding(8.dp)) {
                                    Text("%d:%02d".format(mins, secs), style = MaterialTheme.typography.labelSmall, color = Color.White, modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp))
                                }
                            }
                        }
                    }
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            // Action Row: Like, Comment, Share, Save
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                TextButton(onClick = onToggleLike, modifier = Modifier.testTag("post_like_${post.id}")) {
                    Icon(
                        imageVector = if (post.likedByUser) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                        contentDescription = "Like post",
                        tint = if (post.likedByUser) NeonMagenta else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(4.dp))
                    Text("${post.likeCount}")
                }
                TextButton(onClick = onOpenComments, modifier = Modifier.testTag("post_comment_${post.id}")) {
                    Icon(Icons.Outlined.ChatBubbleOutline, contentDescription = "Comments", modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("$commentCount")
                }
                TextButton(onClick = onGift, modifier = Modifier.testTag("post_gift_${post.id}")) {
                    Icon(
                        imageVector = Icons.Rounded.CardGiftcard,
                        contentDescription = "Send gift",
                        tint = NeonAmber,
                        modifier = Modifier.size(18.dp)
                    )
                    if (post.giftCoinTotal > 0) {
                        Spacer(Modifier.width(3.dp))
                        Text("${post.giftCoinTotal}", color = NeonAmber, fontWeight = FontWeight.Bold)
                    }
                }
                TextButton(onClick = onShare, modifier = Modifier.testTag("post_share_${post.id}")) {
                    Icon(Icons.Outlined.Share, contentDescription = "Share post", modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("${post.shareCount}")
                }
                IconButton(onClick = onToggleSave, modifier = Modifier.testTag("post_save_${post.id}")) {
                    Icon(
                        imageVector = if (post.savedByUser) Icons.Rounded.Bookmark else Icons.Outlined.BookmarkBorder,
                        contentDescription = "Save post",
                        tint = if (post.savedByUser) NeonCyan else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
internal fun CreatePostSheet(
    glowIntensity: Float,
    onDismiss: () -> Unit,
    onPublish: (caption: String, mediaType: String, uris: List<String>) -> Unit
) {
    var caption by remember { mutableStateOf("") }
    var selectedUris by remember { mutableStateOf<List<String>>(emptyList()) }
    var mediaType by remember { mutableStateOf("TEXT") }

    val multiPhotoPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickMultipleVisualMedia(maxItems = 10)
    ) { uris: List<Uri> ->
        if (uris.isNotEmpty()) {
            selectedUris = (selectedUris + uris.map { it.toString() }).distinct()
            mediaType = "PHOTOS"
        }
    }

    val videoPicker = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? ->
        if (uri != null) {
            selectedUris = listOf(uri.toString())
            mediaType = "VIDEO"
        }
    }

    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = MaterialTheme.colorScheme.surface) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text("NEW PULSE POST", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
            OutlinedTextField(
                value = caption,
                onValueChange = { caption = it },
                label = { Text("What's your vibe right now?") },
                minLines = 3,
                maxLines = 6,
                modifier = Modifier.fillMaxWidth().testTag("create_post_caption")
            )
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(
                    onClick = {
                        multiPhotoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    }
                ) {
                    Icon(Icons.Outlined.AddPhotoAlternate, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Add Photos")
                }
                OutlinedButton(
                    onClick = {
                        videoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly))
                    }
                ) {
                    Icon(Icons.Outlined.Videocam, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Add Video")
                }
            }
            if (selectedUris.isNotEmpty()) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(selectedUris) { uri ->
                        Box(modifier = Modifier.size(72.dp).clip(RoundedCornerShape(10.dp))) {
                            AsyncImage(model = uri, contentDescription = null, contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
                            IconButton(
                                onClick = {
                                    selectedUris = selectedUris - uri
                                    if (selectedUris.isEmpty()) mediaType = "TEXT"
                                },
                                modifier = Modifier.align(Alignment.TopEnd)
                            ) {
                                Icon(Icons.Rounded.Close, contentDescription = "Remove", tint = Color.White, modifier = Modifier.size(16.dp))
                            }
                        }
                    }
                }
            }
            Cyber3DButton(
                onClick = { onPublish(caption, mediaType, selectedUris) },
                enabled = caption.isNotBlank() || selectedUris.isNotEmpty(),
                accentColor = NeonCyan,
                secondaryAccent = NeonMagenta,
                faceColor = NeonCyan,
                glowIntensity = glowIntensity,
                modifier = Modifier.fillMaxWidth().testTag("create_post_submit")
            ) {
                Text("POST TO PULSE", color = CyberVoid, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun PostCommentsSheet(
    post: PulsePostEntity,
    comments: List<PostCommentEntity>,
    glowIntensity: Float,
    onDismiss: () -> Unit,
    onSendComment: (String) -> Unit
) {
    var draft by remember { mutableStateOf("") }

    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = MaterialTheme.colorScheme.surface) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("COMMENTS (${comments.size})", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            Text(post.caption, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 2, overflow = TextOverflow.Ellipsis)
            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            LazyColumn(
                modifier = Modifier.fillMaxWidth().height(220.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (comments.isEmpty()) {
                    item {
                        Text("No comments yet. Be the first to reply!", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                } else {
                    items(comments, key = { it.id }) { comment ->
                        Surface(shape = RoundedCornerShape(12.dp), color = MaterialTheme.colorScheme.surfaceContainer) {
                            Column(modifier = Modifier.fillMaxWidth().padding(10.dp)) {
                                Text("${comment.authorName} ${comment.authorHandle}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                Text(comment.text, style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = draft,
                    onValueChange = { draft = it },
                    placeholder = { Text("Write a comment…") },
                    singleLine = true,
                    modifier = Modifier.weight(1f).testTag("post_comment_input")
                )
                Cyber3DIconButton(
                    onClick = {
                        if (draft.isNotBlank()) {
                            onSendComment(draft)
                            draft = ""
                        }
                    },
                    accentColor = NeonMagenta,
                    glowIntensity = glowIntensity * 0.6f,
                    modifier = Modifier.testTag("post_comment_send")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Send comment", tint = NeonMagenta, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NotificationsSheet(
    notifications: List<AppNotificationEntity>,
    onDismiss: () -> Unit,
    onOpenLive: (streamId: String) -> Unit
) {
    ModalBottomSheet(onDismissRequest = onDismiss, containerColor = MaterialTheme.colorScheme.surface) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text("NOTIFICATIONS", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
            if (notifications.isEmpty()) {
                Text("All caught up!", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.height(300.dp)) {
                    items(notifications, key = { it.id }) { notif ->
                        val notifAccent = when (notif.type) {
                            "LIVE" -> LaserCrimson
                            "GIFT" -> NeonAmber
                            "SUBSCRIBER" -> NeonMagenta
                            "PAYOUT" -> CyberMint
                            "PRIVATE_SHOW" -> NeonMagenta
                            else -> NeonCyan
                        }
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            border = BorderStroke(1.dp, notifAccent.copy(alpha = 0.65f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    if (notif.type == "LIVE" && notif.relatedId.isNotBlank()) {
                                        onOpenLive(notif.relatedId)
                                    }
                                }
                        ) {
                            Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                                Text(notif.type, style = MaterialTheme.typography.labelSmall, color = notifAccent, fontWeight = FontWeight.Bold)
                                Text(notif.title, style = MaterialTheme.typography.titleSmall)
                                Text(notif.body, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                        }
                    }
                }
            }
        }
    }
}
