package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.ui.components.Cyber3DButton
import com.example.ui.components.neonGlowBorder
import com.example.ui.theme.CyberVoid
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonMagenta

val VipGold = Color(0xFFFFC857)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MembershipPaywallSheet(
    currentTier: String,
    glowIntensity: Float,
    onDismiss: () -> Unit,
    onSelectTier: (tier: String) -> Unit,
    onCancelMembership: () -> Unit
) {
    var selectedTier by remember(currentTier) {
        mutableStateOf(if (currentTier == "MONTHLY") "MONTHLY" else "ANNUAL")
    }
    val isActive = currentTier != "NONE"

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
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = VipGold.copy(alpha = 0.16f),
                    border = BorderStroke(1.5.dp, VipGold)
                ) {
                    Box(modifier = Modifier.padding(10.dp)) {
                        Icon(
                            imageVector = Icons.Rounded.WorkspacePremium,
                            contentDescription = null,
                            tint = VipGold,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
                Column {
                    Text(
                        text = if (isActive) "NEARBY VIP ACTIVE" else "UPGRADE TO VIP",
                        style = MaterialTheme.typography.titleLarge,
                        color = VipGold,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (isActive) "Current plan: $currentTier" else "Unlock hearts, privacy & profile badge",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // VIP Exclusives
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier
                    .fillMaxWidth()
                    .neonGlowBorder(
                        primaryColor = VipGold,
                        secondaryColor = NeonMagenta,
                        cornerRadius = 16.dp,
                        glowIntensity = glowIntensity * 0.5f
                    )
            ) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("VIP UNLOCKS", style = MaterialTheme.typography.labelMedium, color = VipGold)
                    PerkRow(Icons.Rounded.Favorite, "See Who Hearts You", "Unblur everyone who liked your page and match instantly", NeonMagenta)
                    PerkRow(Icons.Rounded.WorkspacePremium, "VIP Profile Badge", "Glowing crown badge shown on your profile & Discover card", VipGold)
                    PerkRow(Icons.Rounded.VisibilityOff, "Members-Only Visibility", "Option to appear exclusively to other paid VIP members", NeonCyan)
                }
            }

            // Explicitly highlight everything included FREE
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.4f),
                border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(16.dp))
                        Text("ALWAYS FREE FOR EVERYONE", style = MaterialTheme.typography.labelSmall, color = NeonCyan, fontWeight = FontWeight.Bold)
                    }
                    Text(
                        text = "Unlimited messaging • Send pictures in private chat • 1-on-1 video chat • Public & private invite-only live streaming • 15-slot photo vault • Pulse feed",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            // Tier selector
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                PlanOptionCard(
                    title = "Monthly",
                    price = "$9.99/mo",
                    badge = null,
                    selected = selectedTier == "MONTHLY",
                    onClick = { selectedTier = "MONTHLY" },
                    modifier = Modifier.weight(1f).testTag("vip_plan_monthly")
                )
                PlanOptionCard(
                    title = "Annual",
                    price = "$59.99/yr",
                    badge = "SAVE 50%",
                    selected = selectedTier == "ANNUAL",
                    onClick = { selectedTier = "ANNUAL" },
                    modifier = Modifier.weight(1f).testTag("vip_plan_annual")
                )
            }

            Cyber3DButton(
                onClick = { onSelectTier(selectedTier) },
                accentColor = VipGold,
                secondaryAccent = NeonMagenta,
                faceColor = VipGold,
                glowIntensity = glowIntensity,
                modifier = Modifier.fillMaxWidth().testTag("vip_activate_button")
            ) {
                Icon(Icons.Rounded.WorkspacePremium, contentDescription = null, tint = CyberVoid, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(
                    text = if (currentTier == selectedTier) "VIP $selectedTier ACTIVE" else "UNLOCK VIP ($selectedTier)",
                    color = CyberVoid,
                    fontWeight = FontWeight.Bold
                )
            }

            if (isActive) {
                OutlinedButton(
                    onClick = onCancelMembership,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth().testTag("vip_cancel_button")
                ) {
                    Text("Switch back to Free Plan")
                }
            } else {
                TextButton(
                    onClick = { onSelectTier("MONTHLY") },
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Text("Restore Purchases", color = MaterialTheme.colorScheme.primary)
                }
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
            Text(
                text = "Preview Billing Mode: Membership activation saves to your profile and Firestore instantly. Connect Google Play Billing subscription SKUs in Play Console before live launch.",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun PerkRow(icon: ImageVector, title: String, subtitle: String, tint: Color) {
    Row(verticalAlignment = Alignment.Top, horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp).padding(top = 2.dp))
        Column {
            Text(title, style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.onSurface)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun PlanOptionCard(
    title: String,
    price: String,
    badge: String?,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = if (selected) VipGold.copy(alpha = 0.14f) else MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(if (selected) 2.dp else 1.dp, if (selected) VipGold else MaterialTheme.colorScheme.outlineVariant),
        modifier = modifier
            .height(92.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (badge != null) {
                Surface(shape = RoundedCornerShape(50), color = NeonMagenta) {
                    Text(
                        badge,
                        style = MaterialTheme.typography.labelSmall,
                        color = CyberVoid,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }
                Spacer(Modifier.height(4.dp))
            }
            Text(title, style = MaterialTheme.typography.labelLarge, color = if (selected) VipGold else MaterialTheme.colorScheme.onSurface)
            Text(price, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun VipCrownBadge(modifier: Modifier = Modifier, compact: Boolean = false) {
    Surface(
        shape = RoundedCornerShape(50),
        color = VipGold.copy(alpha = 0.18f),
        border = BorderStroke(1.dp, VipGold),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = if (compact) 6.dp else 8.dp, vertical = if (compact) 2.dp else 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(3.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.WorkspacePremium,
                contentDescription = "VIP Member",
                tint = VipGold,
                modifier = Modifier.size(if (compact) 12.dp else 14.dp)
            )
            Text(
                text = "VIP",
                style = MaterialTheme.typography.labelSmall,
                color = VipGold,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
