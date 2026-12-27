package com.example.ui.components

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.outlined.AddAPhoto
import androidx.compose.material.icons.outlined.ChatBubbleOutline
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.FavoriteBorder
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.util.lerp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import coil.compose.AsyncImage
import com.example.data.local.GalleryPhotoEntity
import com.example.data.local.PhotoCommentEntity
import com.example.ui.theme.CyberVoid
import com.example.ui.theme.LaserCrimson
import com.example.ui.theme.NeonAmber
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonMagenta
import kotlin.math.absoluteValue

/**
 * 15-slot profile photo grid (minimum 12-15 slots required) where every slot opens
 * a smooth 3D carousel with individual per-photo likes & comment threads.
 */
@Composable
fun GalleryFifteenSlotGrid(
    photos: List<GalleryPhotoEntity>,
    isOwnProfile: Boolean,
    glowIntensity: Float,
    onPickSlot: (slotIndex: Int) -> Unit,
    onOpenPhoto: (indexInFilled: Int) -> Unit,
    modifier: Modifier = Modifier,
    photoComments: List<PhotoCommentEntity> = emptyList(),
    showEmptySlots: Boolean = true
) {
    val bySlot = remember(photos) { photos.associateBy { it.slotIndex } }
    val filledList = remember(photos) { photos.sortedBy { it.slotIndex } }
    val commentCounts = remember(photoComments) { photoComments.groupingBy { it.photoId }.eachCount() }

    val displaySlots: List<Int> = remember(filledList, showEmptySlots) {
        if (showEmptySlots) (0 until 15).toList() else filledList.map { it.slotIndex }
    }

    if (displaySlots.isEmpty()) {
        Surface(
            shape = RoundedCornerShape(16.dp),
            color = MaterialTheme.colorScheme.surfaceContainerHigh.copy(alpha = 0.65f),
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
            modifier = modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Outlined.AddAPhoto,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(28.dp)
                )
                Text(
                    text = "No photos added yet",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Tap + Add Photo to start filling your 15-slot gallery.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
        return
    }

    val rows = (displaySlots.size + 2) / 3
    Column(modifier = modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        for (row in 0 until rows) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                for (col in 0 until 3) {
                    val pos = row * 3 + col
                    val slotIndex = displaySlots.getOrNull(pos)
                    if (slotIndex == null) {
                        Spacer(modifier = Modifier.weight(1f))
                    } else {
                        val photo = bySlot[slotIndex]
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .aspectRatio(0.86f)
                                .clip(RoundedCornerShape(12.dp))
                                .neonGlowBorder(
                                    primaryColor = if (photo != null) NeonCyan.copy(alpha = 0.65f) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.6f),
                                    secondaryColor = if (photo != null) NeonMagenta.copy(alpha = 0.45f) else MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.3f),
                                    cornerRadius = 12.dp,
                                    borderWidth = if (photo != null) 1.25.dp else 1.dp,
                                    glowIntensity = if (photo != null) glowIntensity * 0.35f else 0f
                                )
                                .background(
                                    if (photo != null) MaterialTheme.colorScheme.surfaceContainerHigh
                                    else MaterialTheme.colorScheme.surfaceContainer.copy(alpha = 0.72f)
                                )
                                .clickable {
                                    if (photo != null) {
                                        val idx = filledList.indexOfFirst { it.id == photo.id }.coerceAtLeast(0)
                                        onOpenPhoto(idx)
                                    } else if (isOwnProfile) {
                                        onPickSlot(slotIndex)
                                    }
                                }
                                .testTag("gallery_slot_$slotIndex")
                        ) {
                            if (photo != null) {
                                val model: Any? = photo.uri ?: photo.photoRes
                                val previewPainter = if (LocalInspectionMode.current && photo.photoRes != null) {
                                    painterResource(photo.photoRes)
                                } else null
                                AsyncImage(
                                    model = model,
                                    contentDescription = "Gallery photo ${slotIndex + 1}",
                                    placeholder = previewPainter,
                                    error = previewPainter,
                                    contentScale = ContentScale.Crop,
                                    modifier = Modifier.fillMaxSize()
                                )
                                val cCount = commentCounts[photo.id] ?: 0
                                // Compact social metrics overlay
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = CyberVoid.copy(alpha = 0.74f),
                                    modifier = Modifier
                                        .align(Alignment.BottomStart)
                                        .padding(5.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(2.dp)
                                        ) {
                                            Icon(
                                                imageVector = if (photo.likedByUser) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                                                contentDescription = null,
                                                tint = if (photo.likedByUser) NeonMagenta else Color.White,
                                                modifier = Modifier.size(10.dp)
                                            )
                                            Text(
                                                text = "${photo.likeCount}",
                                                style = MaterialTheme.typography.labelSmall,
                                                color = Color.White
                                            )
                                        }
                                        if (cCount > 0) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Outlined.ChatBubbleOutline,
                                                    contentDescription = null,
                                                    tint = NeonCyan,
                                                    modifier = Modifier.size(10.dp)
                                                )
                                                Text(
                                                    text = "$cCount",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = Color.White
                                                )
                                            }
                                        }
                                        if (photo.giftCoinTotal > 0) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(2.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.CardGiftcard,
                                                    contentDescription = null,
                                                    tint = NeonAmber,
                                                    modifier = Modifier.size(10.dp)
                                                )
                                                Text(
                                                    text = "${photo.giftCoinTotal}",
                                                    style = MaterialTheme.typography.labelSmall,
                                                    color = NeonAmber
                                                )
                                            }
                                        }
                                    }
                                }
                                // Tiny slot badge top-right
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = CyberVoid.copy(alpha = 0.62f),
                                    modifier = Modifier
                                        .align(Alignment.TopEnd)
                                        .padding(4.dp)
                                ) {
                                    Text(
                                        text = "${slotIndex + 1}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White.copy(alpha = 0.85f),
                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                                    )
                                }
                            } else {
                                Column(
                                    modifier = Modifier.fillMaxSize(),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    if (isOwnProfile) {
                                        Surface(
                                            shape = CircleShape,
                                            color = MaterialTheme.colorScheme.primary.copy(alpha = 0.14f),
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = Icons.Outlined.AddAPhoto,
                                                    contentDescription = "Add photo to slot ${slotIndex + 1}",
                                                    tint = MaterialTheme.colorScheme.primary,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                            }
                                        }
                                        Spacer(Modifier.height(4.dp))
                                        Text(
                                            text = "Slot ${slotIndex + 1}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    } else {
                                        Text(
                                            text = "${slotIndex + 1}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.outline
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
}

/**
 * Full-screen 3D-transition Media Carousel with individual per-photo Likes and Comment threads.
 */
@Composable
fun PhotoCarouselDialog(
    photos: List<GalleryPhotoEntity>,
    initialIndex: Int,
    allPhotoComments: List<PhotoCommentEntity>,
    isOwnProfile: Boolean,
    glowIntensity: Float,
    onDismiss: () -> Unit,
    onToggleLike: (GalleryPhotoEntity) -> Unit,
    onAddComment: (photoId: String, text: String) -> Unit,
    onDeletePhoto: (photoId: String) -> Unit,
    onSendGiftClick: ((GalleryPhotoEntity) -> Unit)? = null
) {
    if (photos.isEmpty()) {
        onDismiss()
        return
    }
    val safeInitial = initialIndex.coerceIn(0, photos.lastIndex)
    val pagerState = rememberPagerState(initialPage = safeInitial) { photos.size }
    var commentDraft by remember { mutableStateOf("") }

    val currentPhoto = photos[pagerState.currentPage.coerceIn(0, photos.lastIndex)]
    val currentComments = remember(allPhotoComments, currentPhoto.id) {
        allPhotoComments.filter { it.photoId == currentPhoto.id }
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxSize()
                .imePadding(),
            color = CyberVoid.copy(alpha = 0.97f)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                // Top Bar
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "PHOTO ${pagerState.currentPage + 1} / ${photos.size}",
                        style = MaterialTheme.typography.titleSmall,
                        color = NeonCyan
                    )
                    Row {
                        if (isOwnProfile) {
                            IconButton(
                                onClick = {
                                    onDeletePhoto(currentPhoto.id)
                                    if (photos.size <= 1) onDismiss()
                                }
                            ) {
                                Icon(Icons.Outlined.DeleteOutline, contentDescription = "Remove photo", tint = LaserCrimson)
                            }
                        }
                        IconButton(onClick = onDismiss, modifier = Modifier.testTag("carousel_close_button")) {
                            Icon(Icons.Rounded.Close, contentDescription = "Close carousel", tint = Color.White)
                        }
                    }
                }

                // Smooth 3D Carousel Pager
                HorizontalPager(
                    state = pagerState,
                    contentPadding = PaddingValues(horizontal = 28.dp),
                    pageSpacing = 14.dp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1.1f)
                ) { page ->
                    val photo = photos[page]
                    val pageOffset = ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction).absoluteValue
                    val scale = lerp(0.88f, 1f, (1f - pageOffset).coerceIn(0f, 1f))
                    val rotY = ((pagerState.currentPage - page) + pagerState.currentPageOffsetFraction) * 14f

                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .graphicsLayer {
                                scaleX = scale
                                scaleY = scale
                                rotationY = rotY
                                cameraDistance = 14f * density
                            }
                            .clip(RoundedCornerShape(22.dp))
                            .neonGlowBorder(
                                primaryColor = NeonCyan,
                                secondaryColor = NeonMagenta,
                                cornerRadius = 22.dp,
                                glowIntensity = glowIntensity * 0.7f
                            )
                    ) {
                        val model: Any? = photo.uri ?: photo.photoRes
                        AsyncImage(
                            model = model,
                            contentDescription = photo.caption.ifBlank { "Photo ${page + 1}" },
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    }
                }

                // Per-Photo Action Bar + Comment Thread
                Surface(
                    shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(0.9f)
                        .padding(top = 12.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = currentPhoto.caption.ifBlank { "Slot #${currentPhoto.slotIndex + 1}" },
                                    style = MaterialTheme.typography.titleSmall,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (currentPhoto.giftCoinTotal > 0) {
                                        "${currentComments.size} ${if (currentComments.size == 1) "comment" else "comments"} • 🎁 ${currentPhoto.giftCoinTotal}"
                                    } else {
                                        "${currentComments.size} ${if (currentComments.size == 1) "comment" else "comments"}"
                                    },
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (currentPhoto.giftCoinTotal > 0) NeonAmber else MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                if (onSendGiftClick != null) {
                                    Cyber3DIconButton(
                                        onClick = { onSendGiftClick(currentPhoto) },
                                        accentColor = NeonAmber,
                                        glowIntensity = glowIntensity * 0.7f,
                                        modifier = Modifier.testTag("photo_gift_button")
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.CardGiftcard,
                                            contentDescription = "Send gift on this photo",
                                            tint = NeonAmber,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                                Cyber3DButton(
                                    onClick = { onToggleLike(currentPhoto) },
                                    accentColor = if (currentPhoto.likedByUser) NeonMagenta else NeonCyan,
                                    secondaryAccent = NeonMagenta,
                                    faceColor = if (currentPhoto.likedByUser) NeonMagenta else MaterialTheme.colorScheme.surfaceContainerHigh,
                                    lipDepth = 3.dp,
                                    glowIntensity = glowIntensity * 0.7f,
                                    modifier = Modifier
                                        .width(96.dp)
                                        .testTag("photo_like_button")
                                ) {
                                    Icon(
                                        imageVector = if (currentPhoto.likedByUser) Icons.Rounded.Favorite else Icons.Outlined.FavoriteBorder,
                                        contentDescription = "Like this photo",
                                        tint = if (currentPhoto.likedByUser) CyberVoid else NeonMagenta,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(Modifier.width(5.dp))
                                    Text(
                                        text = "${currentPhoto.likeCount}",
                                        color = if (currentPhoto.likedByUser) CyberVoid else MaterialTheme.colorScheme.onSurface,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }

                        HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (currentComments.isEmpty()) {
                                item {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                                        modifier = Modifier.padding(vertical = 8.dp)
                                    ) {
                                        Icon(Icons.Outlined.ChatBubbleOutline, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(16.dp))
                                        Text(
                                            text = "No comments on this photo yet. Start the thread!",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            } else {
                                items(currentComments, key = { it.id }) { comment ->
                                    Surface(
                                        shape = RoundedCornerShape(12.dp),
                                        color = MaterialTheme.colorScheme.surfaceContainer
                                    ) {
                                        Column(modifier = Modifier.fillMaxWidth().padding(10.dp)) {
                                            Text(comment.authorName, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                                            Text(comment.text, style = MaterialTheme.typography.bodySmall)
                                        }
                                    }
                                }
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = commentDraft,
                                onValueChange = { commentDraft = it },
                                placeholder = { Text("Comment on this photo…") },
                                singleLine = true,
                                modifier = Modifier.weight(1f).testTag("photo_comment_input")
                            )
                            Cyber3DIconButton(
                                onClick = {
                                    if (commentDraft.isNotBlank()) {
                                        onAddComment(currentPhoto.id, commentDraft)
                                        commentDraft = ""
                                    }
                                },
                                accentColor = NeonCyan,
                                glowIntensity = glowIntensity * 0.6f,
                                modifier = Modifier.testTag("photo_comment_send")
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = "Post comment", tint = NeonCyan, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }
        }
    }
}
