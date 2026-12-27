package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.PrivacyTip
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.ui.components.Cyber3DButton
import com.example.ui.components.CyberImageBackdrop
import com.example.ui.components.neonGlowBorder
import com.example.ui.theme.CyberCardGlass
import com.example.ui.theme.CyberVoid
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonMagenta

const val CURRENT_TERMS_VERSION = "1.0"

@Composable
fun TermsConsentScreen(
    glowIntensity: Float,
    darkMode: Boolean = true,
    onAccept: (analyticsOptIn: Boolean, crashDiagnosticsOptIn: Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    var agreed by remember { mutableStateOf(false) }
    var analyticsOptIn by remember { mutableStateOf(false) }
    var crashDiagnosticsOptIn by remember { mutableStateOf(true) }
    var showPolicyDialog by remember { mutableStateOf<String?>(null) }

    Box(modifier = modifier.fillMaxSize()) {
        if (darkMode) {
            CyberImageBackdrop(imageRes = R.drawable.img_cyber_grid, scrimAlpha = 0.78f)
        } else {
            Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background))
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp, vertical = 28.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Rounded.VerifiedUser,
                contentDescription = null,
                tint = NeonCyan,
                modifier = Modifier.size(44.dp)
            )
            Spacer(Modifier.height(10.dp))
            Text(
                text = "TERMS & PRIVACY",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = "Please review and accept before continuing",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(18.dp))

            Surface(
                shape = RoundedCornerShape(22.dp),
                color = if (darkMode) CyberCardGlass else MaterialTheme.colorScheme.surfaceContainer,
                modifier = Modifier
                    .fillMaxWidth()
                    .neonGlowBorder(
                        primaryColor = NeonCyan,
                        secondaryColor = NeonMagenta,
                        cornerRadius = 22.dp,
                        glowIntensity = glowIntensity * 0.7f
                    )
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Rounded.Shield, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(18.dp))
                        Text("What Nearby collects & protects", style = MaterialTheme.typography.titleSmall)
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "• Account info: Google Sign-In ID & display name used solely to secure and sync your account.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "• Profile & media: Bio, interests, photos, and private messages you choose to share.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "• Approximate location: Coarse area only (never exact GPS pins) and always optional.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "• Zero-tolerance safety: Harassment, illegal content, and underage use (under 18) are strictly prohibited.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { showPolicyDialog = "terms" }
                                .testTag("view_terms_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(Icons.Outlined.Description, contentDescription = null, tint = NeonCyan, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(5.dp))
                                Text("Read T&C", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.secondaryContainer,
                            border = BorderStroke(1.dp, NeonMagenta.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { showPolicyDialog = "privacy" }
                                .testTag("view_privacy_button")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(Icons.Outlined.PrivacyTip, contentDescription = null, tint = NeonMagenta, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(5.dp))
                                Text("Privacy Policy", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.secondary)
                            }
                        }
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Optional usage analytics", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                            Text("Helps improve app features (no ads or sale of data)", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(
                            checked = analyticsOptIn,
                            onCheckedChange = { analyticsOptIn = it },
                            modifier = Modifier.testTag("consent_analytics_switch")
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("Crash diagnostics", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                            Text("Share anonymous crash logs to keep Nearby stable", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(
                            checked = crashDiagnosticsOptIn,
                            onCheckedChange = { crashDiagnosticsOptIn = it },
                            modifier = Modifier.testTag("consent_crash_switch")
                        )
                    }

                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { agreed = !agreed }
                            .padding(vertical = 4.dp)
                            .testTag("terms_checkbox_row"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = agreed,
                            onCheckedChange = { agreed = it },
                            colors = CheckboxDefaults.colors(
                                checkedColor = NeonCyan,
                                checkmarkColor = CyberVoid
                            ),
                            modifier = Modifier.testTag("terms_agree_checkbox")
                        )
                        Text(
                            text = "I am 18+ and agree to the Terms & Conditions (v$CURRENT_TERMS_VERSION) and Privacy Policy.",
                            style = MaterialTheme.typography.bodySmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Cyber3DButton(
                        onClick = { onAccept(analyticsOptIn, crashDiagnosticsOptIn) },
                        enabled = agreed,
                        accentColor = NeonCyan,
                        secondaryAccent = NeonMagenta,
                        faceColor = NeonCyan,
                        glowIntensity = glowIntensity,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("terms_accept_button")
                    ) {
                        Text("AGREE & CONTINUE", color = CyberVoid, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }

    showPolicyDialog?.let { mode ->
        LegalDocumentDialog(
            isTerms = mode == "terms",
            onDismiss = { showPolicyDialog = null }
        )
    }
}

@Composable
fun LegalDocumentDialog(
    isTerms: Boolean,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        title = {
            Text(if (isTerms) "Terms & Conditions (v$CURRENT_TERMS_VERSION)" else "Privacy Policy & Data Safety")
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (isTerms) {
                    Text("1. Eligibility: You must be at least 18 years old to create an account or use Nearby.", style = MaterialTheme.typography.bodySmall)
                    Text("2. Adult Content & Safety Moderation: Consenting adult content between verified 18+ users is permitted where lawful. Moderation strictly targets illegal content, underage users, non-consensual media, harassment, scams, threats, and impersonation — zero tolerance applies.", style = MaterialTheme.typography.bodySmall)
                    Text("3. User Content: You retain ownership of photos, posts, and messages you share while granting Nearby permission to display them to your chosen audience (public or private).", style = MaterialTheme.typography.bodySmall)
                    Text("4. Free Core Features: Private messaging, photo messaging, 1-on-1 video chat, and public/private live streaming are included free for all members.", style = MaterialTheme.typography.bodySmall)
                    Text("5. Coins, Gifts, Subscriptions & Payouts: Virtual gifts & paid private 1-on-1 shows split 70% creator / 30% platform. Creator subscriptions split 80% creator / 20% platform. Minimum payout withdrawal is $50.00. Never store raw card details; live Play Store purchases use Google Play Billing (web/PWA uses Stripe).", style = MaterialTheme.typography.bodySmall)
                    Text("6. VIP Membership: Optional VIP plans unlock the VIP profile badge, 'See Who Hearts You' unblurring, paid-members-only visibility, and exclusive high-tier gifts.", style = MaterialTheme.typography.bodySmall)
                    Text("7. Account Deletion: You may delete your account and cloud data anytime in Settings.", style = MaterialTheme.typography.bodySmall)
                } else {
                    Text("Data We Collect:", style = MaterialTheme.typography.titleSmall)
                    Text("• Identifiers: Google Sign-In UID, email (auth-only, never shown publicly), username, display name.", style = MaterialTheme.typography.bodySmall)
                    Text("• Profile Data: Age (18+), gender, preferences, headline, bio, interests, ZIP area (optional).", style = MaterialTheme.typography.bodySmall)
                    Text("• User Communications: Private messages, optional photo URIs, likes/hearts, comments, live stream titles and viewer lists.", style = MaterialTheme.typography.bodySmall)
                    Text("• Approximate Location: Coarse location only when explicitly permitted; never exact GPS coordinates.", style = MaterialTheme.typography.bodySmall)
                    Text("• Diagnostics & Analytics: Controlled via your opt-in toggles in onboarding and Settings.", style = MaterialTheme.typography.bodySmall)
                    Text("Security & Storage:", style = MaterialTheme.typography.titleSmall)
                    Text("Data is transmitted over TLS and stored in Cloud Firestore protected by per-user zero-trust security rules. You can delete all cloud and local records permanently from Settings > Delete Account.", style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close") }
        }
    )
}
