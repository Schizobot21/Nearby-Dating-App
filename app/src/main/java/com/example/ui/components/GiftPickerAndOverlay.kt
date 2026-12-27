package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.model.CreatorOffer
import com.example.data.model.MonetizationCatalog
import com.example.data.model.RevenueShareCalculator
import com.example.data.model.VirtualGift
import com.example.ui.theme.CyberMint
import com.example.ui.theme.CyberVoid
import com.example.ui.theme.NeonAmber
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonMagenta
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GiftPickerSheet(
    recipientName: String,
    contextLabel: String, // e.g., "Live Stream", "Pulse Post", "Gallery Photo"
    coinBalance: Int,
    isVip: Boolean,
    glowIntensity: Float,
    onSendGift: (VirtualGift) -> Unit,
    onTopUpCoins: () -> Unit,
    onUpgradeVip: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var selectedGift by remember { mutableStateOf(MonetizationCatalog.giftCatalog.first()) }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(
                        text = "Send Gift to $recipientName",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.ExtraBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "$contextLabel • 70% goes directly to creator",
                        style = MaterialTheme.typography.bodySmall,
                        color = CyberMint,
                        fontWeight = FontWeight.SemiBold
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Outlined.Close, contentDescription = "Close gift picker")
                }
            }

            Spacer(Modifier.height(8.dp))

            // Balance Bar + Quick Top-up
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                border = BorderStroke(1.dp, NeonAmber.copy(alpha = 0.5f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Rounded.MonetizationOn, contentDescription = null, tint = NeonAmber, modifier = Modifier.size(20.dp))
                        Text(
                            text = "%,d coins".format(coinBalance),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = NeonAmber.copy(alpha = 0.18f),
                        border = BorderStroke(1.dp, NeonAmber),
                        modifier = Modifier
                            .height(48.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(onClick = onTopUpCoins)
                            .testTag("gift_picker_topup_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, tint = NeonAmber, modifier = Modifier.size(16.dp))
                            Text(
                                text = "Get Coins",
                                style = MaterialTheme.typography.labelMedium,
                                color = NeonAmber,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            // 12-Gift Grid (3 columns)
            LazyVerticalGrid(
                columns = GridCells.Fixed(3),
                contentPadding = PaddingValues(bottom = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(310.dp)
            ) {
                items(MonetizationCatalog.giftCatalog, key = { it.id }) { gift ->
                    val isSelected = selectedGift.id == gift.id
                    val locked = gift.vipOnly && !isVip
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (isSelected) gift.accentColor.copy(alpha = 0.18f) else MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(
                            width = if (isSelected) 2.dp else 1.dp,
                            color = if (isSelected) gift.accentColor else MaterialTheme.colorScheme.outlineVariant
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable { selectedGift = gift }
                            .testTag("gift_item_${gift.id}")
                    ) {
                        Box(modifier = Modifier.padding(8.dp)) {
                            if (gift.vipOnly) {
                                Surface(
                                    shape = RoundedCornerShape(6.dp),
                                    color = NeonAmber.copy(alpha = 0.25f),
                                    modifier = Modifier.align(Alignment.TopEnd)
                                ) {
                                    Icon(
                                        imageVector = if (locked) Icons.Outlined.Lock else Icons.Rounded.WorkspacePremium,
                                        contentDescription = "VIP gift",
                                        tint = NeonAmber,
                                        modifier = Modifier
                                            .padding(2.dp)
                                            .size(12.dp)
                                    )
                                }
                            }
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(text = gift.emoji, fontSize = 28.sp)
                                Text(
                                    text = gift.name,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = "%,d".format(gift.coinPrice),
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NeonAmber,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }
                }
            }

            Spacer(Modifier.height(6.dp))

            val lockedSelected = selectedGift.vipOnly && !isVip
            val canAfford = coinBalance >= selectedGift.coinPrice
            val split = RevenueShareCalculator.splitGift(selectedGift.coinPrice)

            Text(
                text = "${selectedGift.tagline} • Creator earns ${RevenueShareCalculator.formatUsd(split.creatorCents)} (70%) / Platform ${RevenueShareCalculator.formatUsd(split.platformCents)} (30%)",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(Modifier.height(10.dp))

            when {
                lockedSelected -> {
                    Cyber3DButton(
                        onClick = onUpgradeVip,
                        accentColor = NeonAmber,
                        secondaryAccent = NeonMagenta,
                        faceColor = NeonAmber,
                        glowIntensity = glowIntensity,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("gift_upgrade_vip_button")
                    ) {
                        Icon(Icons.Rounded.WorkspacePremium, contentDescription = null, tint = CyberVoid, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text("Unlock VIP Gifts", color = CyberVoid, fontWeight = FontWeight.ExtraBold)
                    }
                }
                !canAfford -> {
                    Cyber3DButton(
                        onClick = onTopUpCoins,
                        accentColor = NeonAmber,
                        secondaryAccent = NeonCyan,
                        faceColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                        glowIntensity = glowIntensity,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("gift_need_coins_button")
                    ) {
                        Icon(Icons.Rounded.MonetizationOn, contentDescription = null, tint = NeonAmber, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            "Need ${selectedGift.coinPrice - coinBalance} more coins — Top Up",
                            color = NeonAmber,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
                else -> {
                    Cyber3DButton(
                        onClick = { onSendGift(selectedGift) },
                        accentColor = selectedGift.accentColor,
                        secondaryAccent = NeonCyan,
                        faceColor = selectedGift.accentColor,
                        glowIntensity = glowIntensity,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("gift_send_confirm_button")
                    ) {
                        Icon(Icons.Rounded.CardGiftcard, contentDescription = null, tint = CyberVoid, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(6.dp))
                        Text(
                            "Send ${selectedGift.emoji} ${selectedGift.name} (${selectedGift.coinPrice})",
                            color = CyberVoid,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}

/**
 * Floating neon burst overlay triggered whenever a gift is sent on a live stream or feed item.
 */
@Composable
fun AnimatedGiftBurstOverlay(
    gift: VirtualGift?,
    recipientName: String,
    onFinished: () -> Unit,
    modifier: Modifier = Modifier
) {
    val rise = remember(gift?.id, recipientName) { Animatable(0f) }
    val alpha = remember(gift?.id, recipientName) { Animatable(1f) }

    LaunchedEffect(gift) {
        if (gift != null) {
            rise.snapTo(0f)
            alpha.snapTo(1f)
            rise.animateTo(1f, tween(durationMillis = 1600, easing = FastOutSlowInEasing))
            delay(450)
            alpha.animateTo(0f, tween(durationMillis = 450))
            onFinished()
        }
    }

    AnimatedVisibility(
        visible = gift != null,
        enter = fadeIn(tween(150)) + scaleIn(initialScale = 0.7f),
        exit = fadeOut(tween(250)),
        modifier = modifier
    ) {
        if (gift != null) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .alpha(alpha.value),
                contentAlignment = Alignment.Center
            ) {
                // Rising particle emojis
                listOf(-90, -45, 0, 45, 90).forEachIndexed { idx, dx ->
                    val offsetY = -(rise.value * (120f + idx * 24f)).dp
                    val offsetX = (dx * (0.4f + rise.value * 0.8f)).dp
                    Text(
                        text = gift.emoji,
                        fontSize = (28 + (idx % 2) * 8).sp,
                        modifier = Modifier
                            .offset(x = offsetX, y = offsetY)
                            .alpha((1f - rise.value * 0.65f).coerceIn(0f, 1f))
                    )
                }

                // Glowing gift announcement pill
                Surface(
                    shape = RoundedCornerShape(24.dp),
                    color = Color(0xEE0B0E22),
                    border = BorderStroke(
                        2.dp,
                        Brush.linearGradient(listOf(gift.accentColor, NeonCyan))
                    ),
                    modifier = Modifier
                        .offset(y = (40 - rise.value * 30).dp)
                        .scale(0.95f + (1f - rise.value) * 0.1f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 20.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text(gift.emoji, fontSize = 32.sp)
                        Column {
                            Text(
                                text = "Sent ${gift.name}!",
                                style = MaterialTheme.typography.titleMedium,
                                color = gift.accentColor,
                                fontWeight = FontWeight.Black
                            )
                            Text(
                                text = "${gift.coinPrice} coins → $recipientName",
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White.copy(alpha = 0.9f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreatorSubscribeSheet(
    offer: CreatorOffer,
    isSubscribed: Boolean,
    glowIntensity: Float,
    onSubscribe: () -> Unit,
    onUnsubscribe: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val split = RevenueShareCalculator.splitSubscription(offer.monthlyPriceCents)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surfaceContainerLow,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(NeonMagenta, NeonCyan))),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Rounded.Star, contentDescription = null, tint = CyberVoid, modifier = Modifier.size(24.dp))
                    }
                    Column {
                        Text(
                            text = "Subscribe to ${offer.displayName}",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "${offer.handle} • ${offer.monthlySubscribers} subscribers",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Outlined.Close, contentDescription = "Close")
                }
            }

            Surface(
                shape = RoundedCornerShape(18.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                border = BorderStroke(1.5.dp, NeonMagenta.copy(alpha = 0.6f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Text(
                            text = "${RevenueShareCalculator.formatUsd(offer.monthlyPriceCents)} / month",
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Black,
                            color = NeonMagenta
                        )
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = CyberMint.copy(alpha = 0.18f),
                            border = BorderStroke(1.dp, CyberMint)
                        ) {
                            Text(
                                text = "80% TO CREATOR",
                                style = MaterialTheme.typography.labelSmall,
                                color = CyberMint,
                                fontWeight = FontWeight.ExtraBold,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                    }
                    Text(
                        text = offer.perks,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Revenue split: ${RevenueShareCalculator.formatUsd(split.creatorCents)} to ${offer.displayName} • ${RevenueShareCalculator.formatUsd(split.platformCents)} platform fee",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            listOf(
                "Subscriber badge next to your name in live chat & comments",
                "Access to subscriber-only private livestreams & exclusive posts",
                "Cancel anytime — messaging, video calls & public lives stay free"
            ).forEach { perk ->
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = CyberMint, modifier = Modifier.size(18.dp))
                    Text(perk, style = MaterialTheme.typography.bodySmall)
                }
            }

            if (isSubscribed) {
                Cyber3DButton(
                    onClick = {
                        onUnsubscribe()
                        onDismiss()
                    },
                    accentColor = NeonCyan,
                    secondaryAccent = NeonMagenta,
                    faceColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                    glowIntensity = glowIntensity * 0.6f,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("creator_unsubscribe_button")
                ) {
                    Text("Subscribed • Cancel Plan", color = NeonCyan, fontWeight = FontWeight.Bold)
                }
            } else {
                Cyber3DButton(
                    onClick = {
                        onSubscribe()
                        onDismiss()
                    },
                    accentColor = NeonMagenta,
                    secondaryAccent = NeonCyan,
                    faceColor = NeonMagenta,
                    glowIntensity = glowIntensity,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("creator_subscribe_confirm_button")
                ) {
                    Text(
                        "Subscribe • ${RevenueShareCalculator.formatUsd(offer.monthlyPriceCents)}/mo",
                        color = CyberVoid,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
            }
            Text(
                text = "Preview mode — Play Store recurring billing requires Google Play Billing; web/PWA uses Stripe.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(Modifier.height(12.dp))
        }
    }
}
