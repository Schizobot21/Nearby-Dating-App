package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Close
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CardGiftcard
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.local.WalletTransactionEntity
import com.example.data.model.CoinPack
import com.example.data.model.MonetizationCatalog
import com.example.data.model.RevenueShareCalculator
import com.example.ui.components.Cyber3DButton
import com.example.ui.theme.CyberMint
import com.example.ui.theme.CyberVoid
import com.example.ui.theme.LaserCrimson
import com.example.ui.theme.NeonAmber
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonMagenta
import com.example.viewmodel.MonetizationDataState
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WalletAndCoinsSheet(
    state: MonetizationDataState,
    glowIntensity: Float,
    onBuyPack: (CoinPack) -> Unit,
    onOpenCreatorDashboard: () -> Unit,
    onDismiss: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var tabIndex by remember { mutableIntStateOf(0) }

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
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    Box(
                        modifier = Modifier
                            .size(40.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(NeonAmber, NeonMagenta))),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AccountBalanceWallet,
                            contentDescription = "Wallet",
                            tint = CyberVoid,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Column {
                        Text(
                            text = "Wallet & Coins",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Text(
                            text = "70% of gifts & private shows go to creators",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("wallet_close_button")
                ) {
                    Icon(Icons.Outlined.Close, contentDescription = "Close wallet")
                }
            }

            Spacer(Modifier.height(12.dp))

            // Balance Hero Card
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = MaterialTheme.colorScheme.surfaceContainerHigh,
                border = BorderStroke(
                    1.5.dp,
                    Brush.linearGradient(listOf(NeonAmber.copy(alpha = 0.8f), NeonCyan.copy(alpha = 0.6f)))
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "COIN BALANCE",
                            style = MaterialTheme.typography.labelSmall,
                            color = NeonAmber,
                            fontWeight = FontWeight.Bold
                        )
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            Icon(
                                imageVector = Icons.Rounded.MonetizationOn,
                                contentDescription = null,
                                tint = NeonAmber,
                                modifier = Modifier.size(26.dp)
                            )
                            Text(
                                text = "%,d".format(state.wallet.coinBalance),
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Black,
                                modifier = Modifier.testTag("wallet_coin_balance")
                            )
                        }
                        Text(
                            text = "Creator payout ready: ${RevenueShareCalculator.formatUsd(state.wallet.pendingCreatorCents)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = CyberMint,
                            fontWeight = FontWeight.SemiBold
                        )
                    }

                    Cyber3DButton(
                        onClick = {
                            onDismiss()
                            onOpenCreatorDashboard()
                        },
                        accentColor = CyberMint,
                        secondaryAccent = NeonCyan,
                        faceColor = MaterialTheme.colorScheme.surfaceContainerHighest,
                        glowIntensity = glowIntensity * 0.7f,
                        modifier = Modifier
                            .width(126.dp)
                            .testTag("wallet_open_creator_studio_button")
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.TrendingUp,
                            contentDescription = null,
                            tint = CyberMint,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(4.dp))
                        Text(
                            text = "Studio",
                            style = MaterialTheme.typography.labelLarge,
                            color = CyberMint,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(Modifier.height(12.dp))

            // Tabs: Buy Coins | History
            TabRow(
                selectedTabIndex = tabIndex,
                containerColor = Color.Transparent,
                contentColor = NeonCyan
            ) {
                Tab(
                    selected = tabIndex == 0,
                    onClick = { tabIndex = 0 },
                    text = { Text("Buy Coins", fontWeight = FontWeight.Bold) },
                    modifier = Modifier.testTag("wallet_tab_buy_coins")
                )
                Tab(
                    selected = tabIndex == 1,
                    onClick = { tabIndex = 1 },
                    text = { Text("History (${state.transactions.size})", fontWeight = FontWeight.Bold) },
                    modifier = Modifier.testTag("wallet_tab_history")
                )
            }

            Spacer(Modifier.height(12.dp))

            if (tabIndex == 0) {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(bottom = 12.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(320.dp)
                ) {
                    items(MonetizationCatalog.coinPacks, key = { it.id }) { pack ->
                        CoinPackCard(
                            pack = pack,
                            glowIntensity = glowIntensity,
                            onBuy = { onBuyPack(pack) }
                        )
                    }
                }

                // Billing compliance / security note (never stores card numbers)
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Shield,
                            contentDescription = null,
                            tint = NeonCyan,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Preview mode — Nearby never stores card numbers. Live Play Store digital coins use Google Play Billing; web/PWA uses Stripe checkout.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            } else {
                if (state.transactions.isEmpty()) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(260.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.ReceiptLong,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(44.dp)
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            text = "No transactions yet",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Coin purchases, gifts, subscriptions & payouts appear here.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(bottom = 16.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(350.dp)
                    ) {
                        items(state.transactions, key = { it.id }) { tx ->
                            TransactionRowCard(tx = tx)
                        }
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun CoinPackCard(
    pack: CoinPack,
    glowIntensity: Float,
    onBuy: () -> Unit
) {
    val accent = when (pack.badge) {
        "POPULAR" -> NeonMagenta
        "BEST VALUE" -> CyberMint
        else -> NeonAmber
    }
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surfaceContainer,
        border = BorderStroke(1.2.dp, accent.copy(alpha = if (pack.badge != null) 0.7f else 0.35f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = pack.label,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
                pack.badge?.let { badge ->
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = accent.copy(alpha = 0.2f),
                        border = BorderStroke(1.dp, accent.copy(alpha = 0.6f))
                    ) {
                        Text(
                            text = badge,
                            style = MaterialTheme.typography.labelSmall,
                            color = accent,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                Icon(Icons.Rounded.MonetizationOn, contentDescription = null, tint = NeonAmber, modifier = Modifier.size(18.dp))
                Text(
                    text = "%,d".format(pack.totalCoins),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Black
                )
            }
            Text(
                text = if (pack.bonusCoins > 0) "Includes +${pack.bonusCoins} bonus" else "Base pack",
                style = MaterialTheme.typography.labelSmall,
                color = if (pack.bonusCoins > 0) CyberMint else MaterialTheme.colorScheme.onSurfaceVariant
            )

            Cyber3DButton(
                onClick = onBuy,
                accentColor = accent,
                secondaryAccent = NeonCyan,
                faceColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                lipDepth = 3.dp,
                glowIntensity = glowIntensity * 0.65f,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("buy_coin_pack_${pack.id}")
            ) {
                Text(
                    text = pack.priceLabel,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = accent
                )
            }
        }
    }
}

@Composable
private fun TransactionRowCard(tx: WalletTransactionEntity) {
    val dateFmt = remember { SimpleDateFormat("MMM d, h:mm a", Locale.getDefault()) }
    val isCredit = tx.coinDelta > 0 || tx.type in setOf("GIFT_RECEIVED", "SUB_EARNED", "PRIVATE_SHOW_EARNED")
    val tint = when (tx.type) {
        "COIN_PURCHASE" -> NeonAmber
        "GIFT_RECEIVED", "SUB_EARNED", "PRIVATE_SHOW_EARNED" -> CyberMint
        "GIFT_SENT", "SUB_PURCHASE", "PRIVATE_SHOW_SENT" -> NeonMagenta
        "PAYOUT_REQUEST", "PAYOUT_COMPLETED" -> NeonCyan
        else -> LaserCrimson
    }
    val icon = when (tx.type) {
        "GIFT_SENT", "GIFT_RECEIVED" -> Icons.Rounded.CardGiftcard
        "COIN_PURCHASE" -> Icons.Rounded.MonetizationOn
        "PAYOUT_REQUEST", "PAYOUT_COMPLETED" -> Icons.Rounded.Payments
        else -> Icons.Rounded.AutoAwesome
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
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(CircleShape)
                    .background(tint.copy(alpha = 0.16f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(19.dp))
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(
                    text = tx.title,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val splitDetail = if (tx.creatorShareCents > 0 && tx.platformShareCents > 0) {
                    " • Split ${RevenueShareCalculator.formatUsd(tx.creatorShareCents)} / ${RevenueShareCalculator.formatUsd(tx.platformShareCents)}"
                } else {
                    ""
                }
                Text(
                    text = "${dateFmt.format(Date(tx.timestamp))}$splitDetail",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Column(horizontalAlignment = Alignment.End) {
                val mainValue = when {
                    tx.coinDelta != 0 -> "${if (tx.coinDelta > 0) "+" else ""}${tx.coinDelta} 🪙"
                    tx.type in setOf("GIFT_RECEIVED", "SUB_EARNED", "PRIVATE_SHOW_EARNED") ->
                        "+${RevenueShareCalculator.formatUsd(tx.creatorShareCents)}"
                    else -> RevenueShareCalculator.formatUsd(tx.grossCents)
                }
                Text(
                    text = mainValue,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.ExtraBold,
                    color = if (isCredit) CyberMint else tint
                )
                Text(
                    text = tx.status,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
