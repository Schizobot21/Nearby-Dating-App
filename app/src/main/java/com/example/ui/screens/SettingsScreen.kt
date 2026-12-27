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
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Shield
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.R
import com.example.data.local.DiscoveryPreferencesEntity
import com.example.data.local.MatchInteractionEntity
import com.example.data.local.UserAccountEntity
import com.example.data.model.DemoProfile
import com.example.data.model.NearbyCatalog
import com.example.ui.components.Cyber3DButton
import com.example.ui.components.CyberImageBackdrop
import com.example.ui.theme.CyberMidnight
import com.example.ui.theme.CyberVoid
import com.example.ui.theme.LaserCrimson
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonMagenta

@Composable
fun SettingsScreen(
    activeAccount: UserAccountEntity?,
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
    onChangePassword: (current: String, new: String, callback: (Boolean, String) -> Unit) -> Unit,
    onLogout: () -> Unit,
    onRestartOnboarding: () -> Unit,
    onResetLocalAccount: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showPasswordDialog by remember { mutableStateOf(false) }
    var showResetConfirm by remember { mutableStateOf(false) }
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
                text = "Account, appearance, location & safety controls",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        LazyColumn(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Account & Security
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
                            Text("Account & Security", style = MaterialTheme.typography.titleMedium)
                        }
                        if (activeAccount != null) {
                            Text(
                                text = "@${activeAccount.username}",
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.secondary
                            )
                            Text(
                                text = "${activeAccount.contactType.replaceFirstChar(Char::uppercase)}: ${activeAccount.contactValue}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            OutlinedButton(
                                onClick = { showPasswordDialog = true },
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("settings_change_password_button")
                            ) {
                                Icon(Icons.Outlined.Lock, contentDescription = null, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Password")
                            }
                            Cyber3DButton(
                                onClick = onLogout,
                                accentColor = NeonMagenta,
                                secondaryAccent = NeonCyan,
                                faceColor = NeonMagenta,
                                glowIntensity = glowIntensity,
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("settings_logout_button")
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.Logout, contentDescription = null, tint = CyberVoid, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Log Out", color = CyberVoid, fontWeight = FontWeight.Bold)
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

            // Data & Reset Controls
            item(key = "data_controls") {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surfaceContainer,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Data & Privacy", style = MaterialTheme.typography.titleMedium)
                        OutlinedButton(
                            onClick = onClearAiChat,
                            modifier = Modifier.fillMaxWidth().testTag("clear_chat_button")
                        ) {
                            Icon(Icons.Outlined.DeleteOutline, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Clear AI Coach History")
                        }
                        OutlinedButton(
                            onClick = { showResetConfirm = true },
                            border = BorderStroke(1.dp, LaserCrimson),
                            modifier = Modifier.fillMaxWidth().testTag("reset_local_account_button")
                        ) {
                            Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = LaserCrimson, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Delete Local Account & Reset", color = LaserCrimson)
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
                            text = "Pulse feed, 15-slot Photo Vault with 3D carousel, Go Live Studio & VODs, Discover swipe & grid with Follow, Inbox, optional AI Coach, Dark/Light mode, 3D neon buttons, and live CSS profile styling.",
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
                            Text("Re-run 18+ Gate & Setup", color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }

            item { Spacer(Modifier.height(14.dp)) }
        }
        }
    }

    if (showPasswordDialog) {
        ChangePasswordDialog(
            onDismiss = { showPasswordDialog = false },
            onSubmit = { current, updated, done ->
                onChangePassword(current, updated, done)
            }
        )
    }

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            containerColor = MaterialTheme.colorScheme.surface,
            title = { Text("Delete local account?") },
            text = { Text("This clears your local account credentials, profile customization, and AI chat history on this device.") },
            confirmButton = {
                Button(
                    onClick = { showResetConfirm = false; onResetLocalAccount() },
                    colors = ButtonDefaults.buttonColors(containerColor = LaserCrimson)
                ) { Text("Delete & Reset") }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun ChangePasswordDialog(
    onDismiss: () -> Unit,
    onSubmit: (current: String, updated: String, onComplete: (Boolean, String) -> Unit) -> Unit
) {
    var current by remember { mutableStateOf("") }
    var newPass by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }
    var feedback by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = { Text("Change Password") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = current,
                    onValueChange = { current = it },
                    label = { Text("Current password") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = newPass,
                    onValueChange = { newPass = it },
                    label = { Text("New password (min 6 chars)") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true
                )
                OutlinedTextField(
                    value = confirm,
                    onValueChange = { confirm = it },
                    label = { Text("Confirm new password") },
                    visualTransformation = PasswordVisualTransformation(),
                    singleLine = true
                )
                if (feedback != null) {
                    Text(feedback.orEmpty(), style = MaterialTheme.typography.bodySmall, color = LaserCrimson)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (newPass.length < 6) {
                        feedback = "New password must be at least 6 characters."
                        return@Button
                    }
                    if (newPass != confirm) {
                        feedback = "New passwords do not match."
                        return@Button
                    }
                    onSubmit(current, newPass) { ok, msg ->
                        if (ok) onDismiss() else feedback = msg
                    }
                }
            ) { Text("Update") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
