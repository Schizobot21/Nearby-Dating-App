package com.example.ui.screens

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
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.data.local.FollowEntity
import com.example.data.local.UserProfileEntity
import com.example.data.model.CyberBackgroundPreset
import com.example.data.model.NearbyCatalog
import com.example.data.model.RelationshipGoal
import com.example.data.style.ProfileCssParser
import com.example.ui.components.Cyber3DButton
import com.example.ui.components.neonGlowBorder
import com.example.ui.theme.CyberVoid
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonMagenta
import com.example.viewmodel.BioPolishState

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
internal fun EditProfileSheet(
    userProfile: UserProfileEntity,
    bioPolishState: BioPolishState,
    glowIntensity: Float,
    onDismiss: () -> Unit,
    onSave: (UserProfileEntity) -> Unit,
    onRequestBioPolish: (UserProfileEntity) -> Unit,
    onDismissBioPolish: () -> Unit,
    onAddCustomInterest: (String) -> Unit,
    onRemoveCustomInterest: (String) -> Unit
) {
    var displayName by remember(userProfile.displayName) { mutableStateOf(userProfile.displayName) }
    var birthdayIso by remember(userProfile.birthdayIso) { mutableStateOf(userProfile.birthdayIso.ifBlank { "1998-05-14" }) }
    var gender by remember(userProfile.genderIdentity) { mutableStateOf(userProfile.genderIdentity.ifBlank { "Woman" }) }
    var orientation by remember(userProfile.sexualOrientation) { mutableStateOf(userProfile.sexualOrientation.ifBlank { "Everyone" }) }
    var height by remember(userProfile.height) { mutableStateOf(userProfile.height.ifBlank { "5'6\"" }) }
    var bodyType by remember(userProfile.bodyType) { mutableStateOf(userProfile.bodyType.ifBlank { "Average" }) }
    var eyeColor by remember(userProfile.eyeColor) { mutableStateOf(userProfile.eyeColor.ifBlank { "Brown" }) }
    var race by remember(userProfile.race) { mutableStateOf(userProfile.race.ifBlank { "Prefer not to say" }) }
    var zipCode by remember(userProfile.zipCode) { mutableStateOf(userProfile.zipCode) }
    var goal by remember(userProfile.relationshipGoal) { mutableStateOf(userProfile.goalEnum()) }
    var headline by remember(userProfile.headline) { mutableStateOf(userProfile.headline) }
    var bio by remember(userProfile.bio) { mutableStateOf(userProfile.bio) }
    var selectedInterests by remember(userProfile.interestsCsv) { mutableStateOf(userProfile.interestList().toSet()) }
    var customInterestInput by remember { mutableStateOf("") }

    fun buildDraft(): UserProfileEntity = userProfile.copy(
        displayName = displayName.trim(),
        birthdayIso = birthdayIso.trim(),
        age = (NearbyCatalog.calculateAge(birthdayIso) ?: userProfile.age).coerceIn(18, 99),
        genderIdentity = gender,
        sexualOrientation = orientation,
        height = height,
        bodyType = bodyType,
        eyeColor = eyeColor,
        race = race,
        zipCode = zipCode.trim(),
        relationshipGoal = goal.name,
        headline = headline.trim(),
        bio = bio.trim(),
        interestsCsv = selectedInterests.joinToString(",")
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("EDIT PROFILE", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close editor")
                }
            }

            OutlinedTextField(
                value = displayName,
                onValueChange = { displayName = it },
                label = { Text("Display Name") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("profile_name_input")
            )
            OutlinedTextField(
                value = headline,
                onValueChange = { if (it.length <= 80) headline = it },
                label = { Text("Headline") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth().testTag("profile_headline_input")
            )
            OutlinedTextField(
                value = bio,
                onValueChange = { bio = it },
                label = { Text("Bio") },
                minLines = 3,
                maxLines = 5,
                modifier = Modifier.fillMaxWidth().testTag("profile_bio_input")
            )

            OutlinedButton(
                onClick = { onRequestBioPolish(buildDraft()) },
                enabled = bioPolishState !is BioPolishState.Loading && bioPolishState !is BioPolishState.Streaming,
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary),
                modifier = Modifier.fillMaxWidth().testTag("polish_bio_button")
            ) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("Optional: Polish Bio with AI", color = MaterialTheme.colorScheme.secondary)
            }

            when (bioPolishState) {
                is BioPolishState.Loading -> Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.primary)
                    Text("Drafting bio…", style = MaterialTheme.typography.bodySmall)
                }
                is BioPolishState.Streaming -> Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Text("${bioPolishState.text} ▍", modifier = Modifier.padding(10.dp), style = MaterialTheme.typography.bodySmall)
                }
                is BioPolishState.Ready -> Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    border = BorderStroke(1.dp, NeonMagenta.copy(alpha = 0.5f))
                ) {
                    Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(bioPolishState.text, style = MaterialTheme.typography.bodyMedium)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            Button(onClick = { bio = bioPolishState.text; onDismissBioPolish() }) {
                                Text("Apply Bio")
                            }
                            TextButton(onClick = onDismissBioPolish) { Text("Dismiss") }
                        }
                    }
                }
                is BioPolishState.Error -> Text(bioPolishState.message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                BioPolishState.Idle -> Unit
            }

            HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = birthdayIso,
                    onValueChange = { birthdayIso = it },
                    label = { Text("Birthday (YYYY-MM-DD)") },
                    singleLine = true,
                    modifier = Modifier.weight(1.3f)
                )
                OutlinedTextField(
                    value = zipCode,
                    onValueChange = { if (it.length <= 10) zipCode = it.filter(Char::isDigit) },
                    label = { Text("ZIP") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    singleLine = true,
                    modifier = Modifier.weight(1f)
                )
            }

            CyberDropdownField("Gender", gender, NearbyCatalog.userGenderOptions, { gender = it }, "edit_gender")
            CyberDropdownField("Looking for", orientation, NearbyCatalog.orientationOptions, { orientation = it }, "edit_orientation")
            CyberDropdownField("Height", height, NearbyCatalog.heightOptions, { height = it }, "edit_height")
            CyberDropdownField("Body Type", bodyType, NearbyCatalog.bodyTypeOptions, { bodyType = it }, "edit_bodytype")
            CyberDropdownField("Eye Color", eyeColor, NearbyCatalog.eyeColorOptions, { eyeColor = it }, "edit_eyecolor")
            CyberDropdownField("Race / Ethnicity", race, NearbyCatalog.raceOptions, { race = it }, "edit_race")

            Text("Relationship Goal", style = MaterialTheme.typography.labelLarge)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                RelationshipGoal.entries.filter { it != RelationshipGoal.ANY }.forEach { opt ->
                    FilterChip(
                        selected = goal == opt,
                        onClick = { goal = opt },
                        label = { Text(opt.label) }
                    )
                }
            }

            Text("Interests (predefined + custom)", style = MaterialTheme.typography.labelLarge)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                NearbyCatalog.allInterests.forEach { interest ->
                    val active = interest in selectedInterests
                    FilterChip(
                        selected = active,
                        onClick = {
                            selectedInterests = if (active) selectedInterests - interest
                            else selectedInterests + interest
                        },
                        label = { Text(interest) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = MaterialTheme.colorScheme.primaryContainer)
                    )
                }
                userProfile.customInterestList().forEach { custom ->
                    FilterChip(
                        selected = true,
                        onClick = { onRemoveCustomInterest(custom) },
                        label = { Text("$custom ×") },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer)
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
                    label = { Text("Add any custom interest") },
                    singleLine = true,
                    modifier = Modifier.weight(1f).testTag("edit_custom_interest_input")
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
                    modifier = Modifier.width(86.dp).testTag("edit_custom_interest_add_button")
                ) {
                    Text("+ Add", color = CyberVoid, fontWeight = FontWeight.Bold)
                }
            }

            Cyber3DButton(
                onClick = {
                    onSave(buildDraft())
                    onDismiss()
                },
                accentColor = NeonCyan,
                secondaryAccent = NeonMagenta,
                faceColor = NeonCyan,
                glowIntensity = glowIntensity,
                modifier = Modifier.fillMaxWidth().testTag("save_profile_button")
            ) {
                Text("SAVE PROFILE", color = CyberVoid, fontWeight = FontWeight.Bold)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
internal fun ProfileStyleEditorSection(
    backgroundPresetId: String,
    customBackgroundUri: String?,
    customCss: String,
    glowIntensity: Float,
    onSelectPreset: (String) -> Unit,
    onSetCustomBackground: (String) -> Unit,
    onCssChange: (String) -> Unit,
    onSaveStyle: () -> Unit
) {
    val bgPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
        if (uri != null) onSetCustomBackground(uri.toString())
    }

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        // Cover Background Picker Card
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    text = "Profile Cover Background",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.primary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    CyberBackgroundPreset.entries.forEach { preset ->
                        val selected = customBackgroundUri == null && backgroundPresetId == preset.id
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(76.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .neonGlowBorder(
                                    primaryColor = if (selected) NeonCyan else MaterialTheme.colorScheme.outline,
                                    secondaryColor = if (selected) NeonMagenta else MaterialTheme.colorScheme.outline,
                                    cornerRadius = 12.dp,
                                    borderWidth = if (selected) 2.dp else 1.dp,
                                    glowIntensity = if (selected) glowIntensity else 0f
                                )
                                .clickable { onSelectPreset(preset.id) }
                                .testTag("bg_preset_${preset.id}")
                        ) {
                            val previewPainter = if (LocalInspectionMode.current) {
                                painterResource(preset.drawableRes)
                            } else null
                            AsyncImage(
                                model = preset.drawableRes,
                                contentDescription = preset.label,
                                placeholder = previewPainter,
                                error = previewPainter,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier.fillMaxSize()
                            )
                            Box(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .background(CyberVoid.copy(alpha = 0.35f)),
                                contentAlignment = Alignment.BottomCenter
                            ) {
                                Text(
                                    text = preset.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color.White,
                                    modifier = Modifier.padding(bottom = 4.dp)
                                )
                            }
                        }
                    }
                }
                OutlinedButton(
                    onClick = {
                        bgPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.secondary),
                    modifier = Modifier.fillMaxWidth().testTag("pick_custom_background_button")
                ) {
                    Icon(
                        Icons.Outlined.AddPhotoAlternate,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.secondary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = if (customBackgroundUri != null) "Change Custom Background" else "Upload Custom Background Image",
                        color = MaterialTheme.colorScheme.secondary
                    )
                }
            }
        }

        // Live CSS Editor Card
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Live CSS Theme",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    TextButton(
                        onClick = { onCssChange(ProfileCssParser.DEFAULT_CSS) },
                        modifier = Modifier.testTag("reset_css_button")
                    ) {
                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Reset")
                    }
                }

                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ProfileCssParser.presets.forEach { preset ->
                        FilterChip(
                            selected = customCss.trim() == preset.css.trim(),
                            onClick = { onCssChange(preset.css) },
                            label = { Text(preset.name) },
                            leadingIcon = {
                                Box(
                                    modifier = Modifier
                                        .size(10.dp)
                                        .clip(CircleShape)
                                        .background(preset.previewColor)
                                )
                            },
                            modifier = Modifier.testTag("css_preset_${preset.name}")
                        )
                    }
                }

                OutlinedTextField(
                    value = customCss,
                    onValueChange = onCssChange,
                    textStyle = TextStyle(
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 12.sp,
                        lineHeight = 18.sp,
                        color = NeonCyan
                    ),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedContainerColor = CyberVoid,
                        unfocusedContainerColor = CyberVoid,
                        focusedBorderColor = NeonCyan,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outline
                    ),
                    minLines = 9,
                    maxLines = 15,
                    modifier = Modifier.fillMaxWidth().testTag("profile_css_editor")
                )

                Text(
                    text = "Supports: background-color, background-opacity, color, accent-color, border-color, border-width, border-radius, font-size, text-align, glow",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )

                Cyber3DButton(
                    onClick = onSaveStyle,
                    accentColor = NeonMagenta,
                    secondaryAccent = NeonCyan,
                    faceColor = NeonMagenta,
                    glowIntensity = glowIntensity,
                    modifier = Modifier.fillMaxWidth().testTag("save_css_button")
                ) {
                    Text("APPLY & SAVE STYLE", color = CyberVoid, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun FollowListSheet(
    mode: String,
    items: List<FollowEntity>,
    onDismiss: () -> Unit,
    onToggleFollow: (profileId: String, name: String, handle: String) -> Unit
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = if (mode == "followers") "FOLLOWERS (${items.size})" else "FOLLOWING (${items.size})",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.primary
            )
            if (items.isEmpty()) {
                Text(
                    "No accounts here yet.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                items.forEach { entry ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(entry.targetName, style = MaterialTheme.typography.titleSmall)
                            Text(
                                entry.targetHandle,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        OutlinedButton(
                            onClick = { onToggleFollow(entry.targetProfileId, entry.targetName, entry.targetHandle) }
                        ) {
                            Text(if (entry.isFollowing) "Unfollow" else "Follow Back")
                        }
                    }
                }
            }
        }
    }
}
