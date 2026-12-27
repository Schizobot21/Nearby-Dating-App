package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.outlined.ArrowBack
import androidx.compose.material.icons.outlined.ContentCopy
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.Group
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.PayoutRequestEntity
import com.example.data.model.RevenueShareCalculator
import com.example.ui.components.Cyber3DButton
import com.example.ui.theme.CyberMint
import com.example.ui.theme.CyberVoid
import com.example.ui.theme.NeonAmber
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonMagenta
import com.example.viewmodel.MonetizationDataState
import com.example.viewmodel.SocialDataState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.roundToInt

@Composable
fun CreatorDashboardScreen(
    monetizationState: MonetizationDataState,
    socialState: SocialDataState,
    glowIntensity: Float,
    onSaveSettings: (
        monthlySubPriceCents: Long,
        privateShowRateCoins: Int,
        privateShowsEnabled: Boolean,
        subscriberOnlyLivesEnabled: Boolean,
        payoutMethodLabel: String
    ) -> Unit,
    onRequestPayout: (amountCents: Long, destinationLabel: String) -> Unit,
    onOpenWallet: () -> Unit,
    onTrackReferralShare: () -> Unit,
    onClose: () -> Unit
) {
    BackHandler(onBack = onClose)
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current

    val settings = monetizationState.creatorSettings
    val wallet = monetizationState.wallet

    var subPriceDollars by remember(settings.monthlySubPriceCents) {
        mutableFloatStateOf(settings.monthlySubPriceCents / 100f)
    }
    var privateShowCoins by remember(settings.privateShowRateCoins) {
        mutableFloatStateOf(settings.privateShowRateCoins.toFloat())
    }
    var privateShowsEnabled by remember(settings.privateShowsEnabled) {
        mutableStateOf(settings.privateShowsEnabled)
    }
    var subLivesEnabled by remember(settings.subscriberOnlyLivesEnabled) {
        mutableStateOf(settings.subscriberOnlyLivesEnabled)
    }
    var payoutMethodLabel by remember(settings.payoutMethodLabel) {
        mutableStateOf(settings.payoutMethodLabel)
    }

    val myLikes = socialState.posts.filter { it.authorId == "me" }.sumOf { it.likeCount } +
        socialState.myGalleryPhotos().sumOf { it.likeCount }
    val myPostGifts = socialState.posts.filter { it.authorId == "me" }.sumOf { it.giftCoinTotal } +
        socialState.myGalleryPhotos().sumOf { it.giftCoinTotal } +
        socialState.liveStreams.filter { it.hostId == "me" }.sumOf { it.giftCoinTotal }
    val totalComments = socialState.postComments.size + socialState.photoComments.size

    Surface(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding(),
        color = MaterialTheme.colorScheme.background
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Top bar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 12.dp, vertical = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    IconButton(
                        onClick = onClose,
                        modifier = Modifier.testTag("creator_dashboard_back")
                    ) {
                        Icon(Icons.AutoMirrored.Outlined.ArrowBack, contentDescription = "Back")
                    }
                    Column {
                        Text(
                            text = "Creator Studio",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Black
                        )
                        Text(
                            text = "70% gifts & shows • 80% subscriptions",
                            style = MaterialTheme.typography.labelSmall,
                            color = CyberMint,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = NeonAmber.copy(alpha = 0.16f),
                    border = BorderStroke(1.dp, NeonAmber),
                    onClick = onOpenWallet,
                    modifier = Modifier.testTag("creator_dashboard_wallet_pill")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(Icons.Rounded.MonetizationOn, contentDescription = null, tint = NeonAmber, modifier = Modifier.size(16.dp))
                        Text(
                            text = "%,d".format(wallet.coinBalance),
                            style = MaterialTheme.typography.labelLarge,
                            color = NeonAmber,
                            fontWeight = FontWeight.ExtraBold
                        )
                    }
                }
            }

            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier.fillMaxSize()
            ) {
                // Earnings Overview (Today / 7D / 30D / All-Time)
                item {
                    SectionTitle("Earnings Overview", Icons.Rounded.TrendingUp, CyberMint)
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StatMetricTile("Today", RevenueShareCalculator.formatUsd(monetizationState.earningsTodayCents), NeonCyan, Modifier.weight(1f))
                        StatMetricTile("7 Days", RevenueShareCalculator.formatUsd(monetizationState.earningsWeekCents), NeonMagenta, Modifier.weight(1f))
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        StatMetricTile("30 Days", RevenueShareCalculator.formatUsd(monetizationState.earningsMonthCents), NeonAmber, Modifier.weight(1f))
                        StatMetricTile("All-Time", RevenueShareCalculator.formatUsd(monetizationState.earningsAllTimeCents), CyberMint, Modifier.weight(1f))
                    }
                }

                // Revenue Breakdown (Gifts / Subscriptions / Private 1-on-1 Shows)
                item {
                    val total = (wallet.giftEarningsCents + wallet.subscriptionEarningsCents + wallet.privateShowEarningsCents).coerceAtLeast(1L)
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("Revenue Breakdown", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            BreakdownBar("Virtual Gifts (70%)", wallet.giftEarningsCents, total, NeonMagenta, Icons.Rounded.CardGiftcard)
                            BreakdownBar("Subscriptions (80%)", wallet.subscriptionEarningsCents, total, NeonCyan, Icons.Rounded.Star)
                            BreakdownBar("Private 1-on-1 Shows (70%)", wallet.privateShowEarningsCents, total, NeonAmber, Icons.Rounded.Videocam)
                        }
                    }
                }

                // Follower Growth & Content Performance
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            SectionTitle("Growth & Content", Icons.Rounded.Group, NeonCyan)
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                MiniPerfBox("Followers", "${socialState.followerCount}", NeonCyan, Modifier.weight(1f))
                                MiniPerfBox("Post Likes", "$myLikes", NeonMagenta, Modifier.weight(1f))
                                MiniPerfBox("Gift Coins", "%,d".format(myPostGifts), NeonAmber, Modifier.weight(1f))
                                MiniPerfBox("Comments", "$totalComments", CyberMint, Modifier.weight(1f))
                            }
                        }
                    }
                }

                // Payout Request ($50.00 Minimum Threshold)
                item {
                    val pending = wallet.pendingCreatorCents
                    val progress = (pending.toFloat() / RevenueShareCalculator.MIN_PAYOUT_CENTS.toFloat()).coerceIn(0f, 1f)
                    val eligible = pending >= RevenueShareCalculator.MIN_PAYOUT_CENTS
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surfaceContainerHigh,
                        border = BorderStroke(1.5.dp, if (eligible) CyberMint else NeonAmber.copy(alpha = 0.6f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                SectionTitle("Creator Payouts", Icons.Rounded.Payments, CyberMint)
                                Text(
                                    text = "Min $50.00",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = NeonAmber,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = "Available: ${RevenueShareCalculator.formatUsd(pending)}",
                                style = MaterialTheme.typography.headlineSmall,
                                fontWeight = FontWeight.Black,
                                color = if (eligible) CyberMint else MaterialTheme.colorScheme.onSurface
                            )
                            LinearProgressIndicator(
                                progress = { progress },
                                color = if (eligible) CyberMint else NeonAmber,
                                trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(RoundedCornerShape(4.dp))
                            )
                            Text(
                                text = if (eligible) {
                                    "You've passed the $50 minimum payout threshold. Paid to date: ${RevenueShareCalculator.formatUsd(wallet.totalPaidOutCents)}"
                                } else {
                                    "Earn ${RevenueShareCalculator.formatUsd(RevenueShareCalculator.MIN_PAYOUT_CENTS - pending)} more to unlock payout withdrawal."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            OutlinedTextField(
                                value = payoutMethodLabel,
                                onValueChange = { payoutMethodLabel = it.take(80) },
                                label = { Text("Payout Method Label (never raw card/acct #)") },
                                leadingIcon = { Icon(Icons.Rounded.AccountBalance, contentDescription = null) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Cyber3DButton(
                                onClick = { onRequestPayout(pending, payoutMethodLabel) },
                                enabled = eligible,
                                accentColor = CyberMint,
                                secondaryAccent = NeonCyan,
                                faceColor = if (eligible) CyberMint else MaterialTheme.colorScheme.surfaceContainerHighest,
                                glowIntensity = glowIntensity,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("creator_request_payout_button")
                            ) {
                                Text(
                                    text = if (eligible) "Request Payout (${RevenueShareCalculator.formatUsd(pending)})" else "Minimum $50.00 Required",
                                    color = if (eligible) CyberVoid else MaterialTheme.colorScheme.onSurfaceVariant,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }
                    }
                }

                // Creator Pricing Controls
                item {
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Pricing & Access Controls", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)

                            val subCents = (subPriceDollars * 100f).roundToInt().toLong()
                                .coerceIn(RevenueShareCalculator.MIN_SUB_PRICE_CENTS, RevenueShareCalculator.MAX_SUB_PRICE_CENTS)
                            val subSplit = RevenueShareCalculator.splitSubscription(subCents)
                            Text(
                                text = "Monthly Subscription: ${RevenueShareCalculator.formatUsd(subCents)}/mo (you keep ${RevenueShareCalculator.formatUsd(subSplit.creatorCents)})",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Slider(
                                value = subPriceDollars,
                                onValueChange = { subPriceDollars = it },
                                valueRange = 4.99f..49.99f,
                                colors = SliderDefaults.colors(thumbColor = NeonMagenta, activeTrackColor = NeonMagenta)
                            )

                            val showCoins = (privateShowCoins / 50f).roundToInt().coerceAtLeast(1) * 50
                            val showSplit = RevenueShareCalculator.splitPrivateShow(showCoins)
                            Text(
                                text = "Private 1-on-1 Show: $showCoins coins (you keep ${RevenueShareCalculator.formatUsd(showSplit.creatorCents)})",
                                style = MaterialTheme.typography.bodyMedium,
                                fontWeight = FontWeight.SemiBold
                            )
                            Slider(
                                value = privateShowCoins.coerceIn(100f, 5000f),
                                onValueChange = { privateShowCoins = it },
                                valueRange = 100f..5000f,
                                colors = SliderDefaults.colors(thumbColor = NeonAmber, activeTrackColor = NeonAmber)
                            )

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Offer Paid Private 1-on-1 Shows", style = MaterialTheme.typography.bodyMedium)
                                Switch(checked = privateShowsEnabled, onCheckedChange = { privateShowsEnabled = it })
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Subscriber-Only Private Lives", style = MaterialTheme.typography.bodyMedium)
                                Switch(checked = subLivesEnabled, onCheckedChange = { subLivesEnabled = it })
                            }

                            Cyber3DButton(
                                onClick = {
                                    onSaveSettings(subCents, showCoins, privateShowsEnabled, subLivesEnabled, payoutMethodLabel)
                                },
                                accentColor = NeonCyan,
                                secondaryAccent = NeonMagenta,
                                faceColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                glowIntensity = glowIntensity * 0.75f,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("creator_save_pricing_button")
                            ) {
                                Text("Save Creator Settings", color = NeonCyan, fontWeight = FontWeight.ExtraBold)
                            }
                        }
                    }
                }

                // Invite / Referral Tracking Link
                item {
                    val referralUrl = monetizationState.referralUrl
                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(1.2.dp, NeonCyan.copy(alpha = 0.55f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Invite & Referral Tracking", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Surface(
                                    shape = RoundedCornerShape(8.dp),
                                    color = NeonCyan.copy(alpha = 0.16f)
                                ) {
                                    Text(
                                        text = "${wallet.referralInvitesCount} shares",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = NeonCyan,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                    )
                                }
                            }
                            Text(
                                text = referralUrl,
                                style = MaterialTheme.typography.bodySmall,
                                color = NeonCyan,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Cyber3DButton(
                                    onClick = {
                                        clipboard.setText(AnnotatedString(referralUrl))
                                        onTrackReferralShare()
                                    },
                                    accentColor = NeonCyan,
                                    secondaryAccent = CyberMint,
                                    faceColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                    glowIntensity = glowIntensity * 0.6f,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("creator_copy_referral_button")
                                ) {
                                    Icon(Icons.Outlined.ContentCopy, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Copy", color = NeonCyan, fontWeight = FontWeight.Bold)
                                }
                                Cyber3DButton(
                                    onClick = {
                                        val share = Intent(Intent.ACTION_SEND).apply {
                                            type = "text/plain"
                                            putExtra(Intent.EXTRA_TEXT, "Come join me on Nearby! $referralUrl")
                                        }
                                        context.startActivity(Intent.createChooser(share, "Share Nearby invite link"))
                                        onTrackReferralShare()
                                    },
                                    accentColor = NeonMagenta,
                                    secondaryAccent = NeonCyan,
                                    faceColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                    glowIntensity = glowIntensity * 0.6f,
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("creator_share_referral_button")
                                ) {
                                    Icon(Icons.Outlined.Share, contentDescription = null, tint = NeonMagenta, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(6.dp))
                                    Text("Share", color = NeonMagenta, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                // Payout History
                if (monetizationState.payoutRequests.isNotEmpty()) {
                    item {
                        Text("Payout History", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    }
                    items(monetizationState.payoutRequests, key = { it.id }) { payout ->
                        PayoutHistoryRow(payout)
                    }
                }

                // Tax & Safety compliance note
                item {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Compliance Note: Creators remain responsible for local tax reporting (e.g., IRS 1099-NEC in the US once annual payouts hit reporting thresholds). Refunds/chargebacks adjust pending creator balance. Raw card/bank numbers are never stored in Nearby.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                    Spacer(Modifier.height(20.dp))
                }
            }
        }
    }
}

@Composable
private fun SectionTitle(text: String, icon: ImageVector, tint: Color) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(18.dp))
        Text(text, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.ExtraBold)
    }
}

@Composable
private fun StatMetricTile(label: String, value: String, accent: Color, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.2.dp, accent.copy(alpha = 0.5f)),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(label.uppercase(), style = MaterialTheme.typography.labelSmall, color = accent, fontWeight = FontWeight.Bold)
            Text(value, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Black)
        }
    }
}

@Composable
private fun BreakdownBar(label: String, cents: Long, totalCents: Long, color: Color, icon: ImageVector) {
    val ratio = (cents.toFloat() / totalCents.toFloat()).coerceIn(0f, 1f)
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(16.dp))
                Text(label, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
            }
            Text(
                text = RevenueShareCalculator.formatUsd(cents),
                style = MaterialTheme.typography.labelLarge,
                color = color,
                fontWeight = FontWeight.ExtraBold
            )
        }
        LinearProgressIndicator(
            progress = { ratio },
            color = color,
            trackColor = MaterialTheme.colorScheme.surfaceContainerHighest,
            modifier = Modifier
                .fillMaxWidth()
                .height(6.dp)
                .clip(RoundedCornerShape(3.dp))
        )
    }
}

@Composable
private fun MiniPerfBox(label: String, value: String, accent: Color, modifier: Modifier = Modifier) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(value, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Black, color = accent)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
        }
    }
}

@Composable
private fun PayoutHistoryRow(payout: PayoutRequestEntity) {
    val fmt = remember { SimpleDateFormat("MMM d, yyyy", Locale.getDefault()) }
    val statusColor = when (payout.status) {
        "COMPLETED" -> CyberMint
        "PENDING", "PROCESSING" -> NeonAmber
        else -> NeonMagenta
    }
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(statusColor.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Rounded.Payments, contentDescription = null, tint = statusColor, modifier = Modifier.size(18.dp))
                }
                Column {
                    Text(payout.destinationLabel, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                    Text(fmt.format(Date(payout.requestedAt)), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    RevenueShareCalculator.formatUsd(payout.amountCents),
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Black
                )
                Text(payout.status, style = MaterialTheme.typography.labelSmall, color = statusColor, fontWeight = FontWeight.Bold)
            }
        }
    }
}
