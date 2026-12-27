package com.example.ui.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.rounded.CloudDone
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.MonetizationOn
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material.icons.rounded.WorkspacePremium
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.R
import com.example.data.local.AppSessionEntity
import com.example.data.local.DiscoveryPreferencesEntity
import com.example.data.local.MatchInteractionEntity
import com.example.data.model.DemoProfile
import com.example.data.model.NearbyCatalog
import com.example.data.model.RevenueShareCalculator
import com.example.ui.components.Cyber3DButton
import com.example.ui.components.CyberImageBackdrop
import com.example.ui.components.neonGlowBorder
import com.example.ui.theme.CyberMint
import com.example.ui.theme.CyberVoid
import com.example.ui.theme.LaserCrimson
import com.example.ui.theme.NeonAmber
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonMagenta

@Composable
fun SettingsScreen(
    session: AppSessionEntity,
    signedInEmail: String?,
    signedInUid: String?,
    preferences: DiscoveryPreferencesEntity,
    glowIntensity: Float,
    darkMode: Boolean,
    blockedProfiles: List<Pair<DemoProfile, MatchInteractionEntity>>,
    onGlowIntensityChange: (Float) -> Unit,
    onDarkModeChange: (Boolean) -> Unit,
    onLocationPermissionResult: (Boolean) -> Unit,
    onDisableLocation: () -> Unit,
    onResetPreferences: () -> Unit,
    onResetSkippedDeck: () -> Unit,
    onClearAiChat: () -> Unit,
    onUnblockProfile: (String, String) -> Unit,
    onTalkSafetyWithAi: () -> Unit,
    onOpenPaywall: () -> Unit,
    onToggleOnlyVisibleToPaid: (Boolean) -> Unit,
    onToggleAnalytics: (Boolean) -> Unit,
    onToggleCrashDiagnostics: (Boolean) -> Unit,
    onLogout: () -> Unit,
    onRestartOnboarding: () -> Unit,
    onDeleteAccountAndCloudData: () -> Unit,
    coinBalance: Int = 0,
    pendingCreatorCents: Long = 0L,
    onOpenWallet: () -> Unit = {},
    onOpenCreatorDashboard: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var showPolicyMode by remember { mutableStateOf<String?>(null) }

    val checklistItems = remember {
        listOf(
            "Meet in a busy public cafe, arcade, or park",
            "Arrange my own transportation there and home",
            "Tell a trusted friend my plan & check-in time",
            "Keep phone, email, and address private at first"
        )
    }
    val checkedMap = remember { mutableStateMapOf<Int, Boolean>() }

    val locationLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission(),
        onResult = { granted -> onLocationPermissionResult(granted) }
    )

    Box(modifier = modifier.fillMaxSize()) {
        if (darkMode) {
            CyberImageBackdrop(
                imageRes = R.drawable.img_cyber_grid,
                scrimAlpha = 0.88f
            )
        } else {
            Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background))
        }
        Column(modifier = Modifier.fillMaxSize()) {
            Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp)) {
                Text("SETTINGS", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
                Text(
                    text = "Membership, privacy, legal, location & safety",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // VIP Membership & Visibility Controls
                item(key = "membership_card") {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        modifier = Modifier
                            .fillMaxWidth()
                            .neonGlowBorder(
                                primaryColor = if (session.isPaidMember) VipGold else NeonMagenta,
                                secondaryColor = NeonCyan,
                                cornerRadius = 18.dp,
                                glowIntensity = glowIntensity * 0.55f
                            )
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    Icon(Icons.Rounded.WorkspacePremium, contentDescription = null, tint = VipGold)
                                    Text("VIP Membership", style = MaterialTheme.typography.titleMedium, color = VipGold)
                                }
                                if (session.isPaidMember) {
                                    VipCrownBadge(compact = true)
                                } else {
                                    Text("FREE PLAN", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            Text(
                                text = if (session.isPaidMember) {
                                    "Plan: ${session.membershipTier} • Hearts You unblurred & VIP badge active."
                                } else {
                                    "Messaging, photo chat, video calls & public/private live streaming are always FREE. Upgrade for VIP badge, Hearts You & members-only visibility."
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Only visible to paid VIP members", style = MaterialTheme.typography.bodyMedium)
                                    Text(
                                        text = if (session.isPaidMember) "Hide your profile from free accounts" else "VIP perk — tap to unlock",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Switch(
                                    checked = session.isPaidMember && session.onlyVisibleToPaidMembers,
                                    onCheckedChange = { enable ->
                                        if (!session.isPaidMember) onOpenPaywall() else onToggleOnlyVisibleToPaid(enable)
                                    },
                                    modifier = Modifier.testTag("settings_vip_only_switch")
                                )
                            }
                            Cyber3DButton(
                                onClick = onOpenPaywall,
                                accentColor = VipGold,
                                secondaryAccent = NeonMagenta,
                                faceColor = VipGold,
                                glowIntensity = glowIntensity * 0.8f,
                                modifier = Modifier.fillMaxWidth().testTag("settings_manage_vip_button")
                            ) {
                                Icon(Icons.Rounded.WorkspacePremium, contentDescription = null, tint = CyberVoid, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(
                                    text = if (session.isPaidMember) "MANAGE VIP PLAN" else "UPGRADE TO VIP",
                                    color = CyberVoid,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                // Wallet, Coins & Creator Studio Quick Card
                item(key = "wallet_creator_card") {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(1.dp, NeonAmber.copy(alpha = 0.55f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Wallet & Creator Monetization", style = MaterialTheme.typography.titleMedium, color = NeonAmber)
                            Text(
                                text = "Coins: %,d • Creator payout ready: ${RevenueShareCalculator.formatUsd(pendingCreatorCents)}. Nearby never stores raw card or bank account numbers.".format(coinBalance),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                Cyber3DButton(
                                    onClick = onOpenWallet,
                                    accentColor = NeonAmber,
                                    secondaryAccent = NeonMagenta,
                                    faceColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                    glowIntensity = glowIntensity * 0.65f,
                                    modifier = Modifier.weight(1f).testTag("settings_open_wallet_button")
                                ) {
                                    Icon(Icons.Rounded.MonetizationOn, contentDescription = null, tint = NeonAmber, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Wallet", color = NeonAmber, fontWeight = FontWeight.Bold)
                                }
                                Cyber3DButton(
                                    onClick = onOpenCreatorDashboard,
                                    accentColor = CyberMint,
                                    secondaryAccent = NeonCyan,
                                    faceColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                                    glowIntensity = glowIntensity * 0.65f,
                                    modifier = Modifier.weight(1f).testTag("settings_open_creator_studio_button")
                                ) {
                                    Icon(Icons.Rounded.TrendingUp, contentDescription = null, tint = CyberMint, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Studio", color = CyberMint, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    }
                }

                // Account & Cloud Security
                item(key = "account_card") {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Outlined.Person, contentDescription = null, tint = MaterialTheme.colorScheme.primary)
                                Text("Account & Cloud Sync", style = MaterialTheme.typography.titleMedium)
                            }
                            if (!session.activeUsername.isNullOrBlank()) {
                                Text(
                                    text = "@${session.activeUsername}",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                            }
                            if (!signedInEmail.isNullOrBlank()) {
                                Text(
                                    text = "Google Account: $signedInEmail",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (!signedInUid.isNullOrBlank()) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(Icons.Rounded.CloudDone, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(16.dp))
                                    Text(
                                        text = "Firestore synced • UID ${signedInUid.take(10)}…",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = NeonCyan
                                    )
                                }
                            }
                            Cyber3DButton(
                                onClick = onLogout,
                                accentColor = NeonMagenta,
                                secondaryAccent = NeonCyan,
                                faceColor = NeonMagenta,
                                glowIntensity = glowIntensity,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("settings_logout_button")
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, tint = CyberVoid, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Sign Out", color = CyberVoid, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                // Legal, Data Collection & Privacy Controls
                item(key = "privacy_legal_card") {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Privacy, Data Collection & Legal", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                            Text(
                                text = "T&C v${session.termsVersion} accepted • TLS encrypted Firestore storage",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Optional usage analytics", style = MaterialTheme.typography.bodyMedium)
                                    Text("No ads or data broker sharing", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Switch(
                                    checked = session.analyticsOptIn,
                                    onCheckedChange = onToggleAnalytics,
                                    modifier = Modifier.testTag("settings_analytics_switch")
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("Crash diagnostics", style = MaterialTheme.typography.bodyMedium)
                                    Text("Anonymous stability reports", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Switch(
                                    checked = session.crashDiagnosticsOptIn,
                                    onCheckedChange = onToggleCrashDiagnostics,
                                    modifier = Modifier.testTag("settings_crash_switch")
                                )
                            }
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                OutlinedButton(
                                    onClick = { showPolicyMode = "terms" },
                                    modifier = Modifier.weight(1f).testTag("settings_terms_button")
                                ) {
                                    Icon(Icons.Outlined.Description, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("T&C")
                                }
                                OutlinedButton(
                                    onClick = { showPolicyMode = "privacy" },
                                    modifier = Modifier.weight(1f).testTag("settings_privacy_button")
                                ) {
                                    Icon(Icons.Outlined.PrivacyTip, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Privacy")
                                }
                            }
                        }
                    }
                }

                // Cyberpunk Glow & Appearance
                item(key = "appearance_card") {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text("Cyberpunk Appearance", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column {
                                    Text("Dark Mode (Default)", style = MaterialTheme.typography.bodyLarge)
                                    Text(
                                        text = if (darkMode) "Cyberpunk neon dark" else "Ice-Cyber light mode",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Switch(
                                    checked = darkMode,
                                    onCheckedChange = onDarkModeChange,
                                    modifier = Modifier.testTag("settings_dark_mode_switch")
                                )
                            }
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            Text(
                                text = "Neon border glow intensity: ${(glowIntensity * 100).toInt()}%",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Slider(
                                value = glowIntensity,
                                onValueChange = onGlowIntensityChange,
                                valueRange = 0f..1f,
                                modifier = Modifier.testTag("settings_glow_slider")
                            )
                        }
                    }
                }

                // Location & Discovery
                item(key = "location_card") {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    modifier = Modifier.weight(1f),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Icon(Icons.Outlined.LocationOn, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
                                    Column {
                                        Text("Approximate Location", style = MaterialTheme.typography.bodyLarge)
                                        Text(
                                            text = if (preferences.locationEnabled) preferences.approxAreaLabel else "Off (manual demo zone)",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                                Switch(
                                    checked = preferences.locationEnabled,
                                    onCheckedChange = { enable ->
                                        if (enable) locationLauncher.launch(Manifest.permission.ACCESS_COARSE_LOCATION)
                                        else onDisableLocation()
                                    },
                                    modifier = Modifier.testTag("settings_location_switch")
                                )
                            }
                            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                                OutlinedButton(
                                    onClick = onResetPreferences,
                                    modifier = Modifier.weight(1f).testTag("settings_reset_filters")
                                ) {
                                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(Modifier.width(4.dp))
                                    Text("Reset Filters")
                                }
                                OutlinedButton(
                                    onClick = onResetSkippedDeck,
                                    modifier = Modifier.weight(1f).testTag("settings_refresh_deck")
                                ) {
                                    Text("Restore Passed")
                                }
                            }
                        }
                    }
                }

                // Safety Center Section
                item(key = "safety_hero") {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.tertiaryContainer.copy(alpha = 0.65f),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.tertiary.copy(alpha = 0.5f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Rounded.Shield, contentDescription = null, tint = MaterialTheme.colorScheme.tertiary)
                                Text("Safety Center", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.tertiary)
                            }
                            checklistItems.forEachIndexed { idx, label ->
                                val isChecked = checkedMap[idx] == true
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable { checkedMap[idx] = !isChecked },
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Checkbox(checked = isChecked, onCheckedChange = { checkedMap[idx] = it })
                                    Text(label, style = MaterialTheme.typography.bodySmall)
                                }
                            }
                            Cyber3DButton(
                                onClick = onTalkSafetyWithAi,
                                accentColor = MaterialTheme.colorScheme.tertiary,
                                secondaryAccent = NeonCyan,
                                faceColor = MaterialTheme.colorScheme.tertiary,
                                glowIntensity = glowIntensity * 0.8f,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("safety_talk_ai_button")
                            ) {
                                Icon(Icons.Rounded.Forum, contentDescription = null, tint = CyberVoid, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Open AI Coach for Safety Advice", color = CyberVoid, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                items(NearbyCatalog.safetyTips, key = { it.title }) { tip ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                            Text(tip.category.uppercase(), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.tertiary)
                            Text(tip.title, style = MaterialTheme.typography.titleSmall)
                            Text(tip.summary, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                    }
                }

                // Blocked Profiles
                item(key = "blocked_section") {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Icon(Icons.Outlined.Shield, contentDescription = null, tint = LaserCrimson)
                                Text("Blocked & Reported", style = MaterialTheme.typography.titleMedium)
                            }
                            if (blockedProfiles.isEmpty()) {
                                Text(
                                    "No blocked profiles. Block or report anytime from Discover or Inbox.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            } else {
                                blockedProfiles.forEach { (profile, interaction) ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Column(modifier = Modifier.weight(1f)) {
                                            Text("${profile.name} (${interaction.status.lowercase().replaceFirstChar(Char::uppercase)})")
                                            if (!interaction.reportReason.isNullOrBlank()) {
                                                Text(interaction.reportReason, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                            }
                                        }
                                        TextButton(onClick = { onUnblockProfile(profile.id, profile.name) }) {
                                            Text("Unblock", color = MaterialTheme.colorScheme.primary)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                // Data & Account Deletion Controls (Google Play requirement)
                item(key = "data_controls") {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Data & Account Deletion", style = MaterialTheme.typography.titleMedium)
                            OutlinedButton(
                                onClick = onClearAiChat,
                                modifier = Modifier.fillMaxWidth().testTag("clear_chat_button")
                            ) {
                                Icon(Icons.Outlined.DeleteOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Clear AI Coach History")
                            }
                            OutlinedButton(
                                onClick = { showDeleteConfirm = true },
                                border = BorderStroke(1.dp, LaserCrimson),
                                modifier = Modifier.fillMaxWidth().testTag("delete_account_button")
                            ) {
                                Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = LaserCrimson, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Delete Account & Cloud Data", color = LaserCrimson)
                            }
                        }
                    }
                }

                // Version & Onboarding Replay
                item(key = "version_about_card") {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            Text(
                                text = "Nearby Cyberpunk v${BuildConfig.VERSION_NAME} (Build ${BuildConfig.VERSION_CODE})",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(
                                text = "Secured with Google Sign-In, Firestore rules & T&C consent. Messaging, photo chat, 1-on-1 video chat, and public/private live streaming are included free. VIP unlocks Crown Badge, Hearts You & Paid-Only Visibility.",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            OutlinedButton(
                                onClick = onRestartOnboarding,
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.7f)),
                                modifier = Modifier.fillMaxWidth().testTag("settings_replay_onboarding_button")
                            ) {
                                Icon(Icons.Rounded.Refresh, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Re-run 18+ Gate & T&C Review", color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                }

                item { Spacer(Modifier.height(14.dp)) }
            }
        }
    }

    showPolicyMode?.let { mode ->
        LegalDocumentDialog(
            isTerms = mode == "terms",
            onDismiss = { showPolicyMode = null }
        )
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text("Delete account & cloud data?") },
            text = {
                Text("This permanently deletes your Firestore profile, consent records, messages, hearts, live directory entries, and local device data, then signs you out.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteConfirm = false
                        onDeleteAccountAndCloudData()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = LaserCrimson)
                ) { Text("Delete Everything") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancel") }
            }
        )
    }
}
