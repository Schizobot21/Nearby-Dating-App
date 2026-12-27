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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.Code
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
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
import androidx.compose.ui.graphics.Brush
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
import com.example.R
import com.example.data.local.GalleryPhotoEntity
import com.example.data.local.UserProfileEntity
import com.example.data.model.CyberBackgroundPreset
import com.example.data.model.NearbyCatalog
import com.example.data.model.RelationshipGoal
import com.example.data.style.ProfileCssParser
import com.example.ui.components.Cyber3DButton
import com.example.ui.components.CyberImageBackdrop
import com.example.ui.components.GalleryFifteenSlotGrid
import com.example.ui.components.PhotoCarouselDialog
import com.example.ui.components.neonGlowBorder
import com.example.ui.theme.CyberMidnight
import com.example.ui.theme.CyberVoid
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonMagenta
import com.example.viewmodel.BioPolishState
import com.example.viewmodel.SocialDataState

@OptIn(ExperimentalLayoutApi::class, androidx.compose.material3.ExperimentalMaterial3Api::class)
@Composable
fun ProfileCustomizeScreen(
    userProfile: UserProfileEntity,
    socialState: SocialDataState,
    bioPolishState: BioPolishState,
    glowIntensity: Float,
    darkMode: Boolean,
    onSaveProfile: (UserProfileEntity) -> Unit,
    onRequestBioPolish: (UserProfileEntity) -> Unit,
    onDismissBioPolish: () -> Unit,
    onSetGalleryPhoto: (slotIndex: Int, uri: String) -> Unit,
    onToggleLikeGalleryPhoto: (GalleryPhotoEntity) -> Unit,
    onAddPhotoComment: (photoId: String, text: String) -> Unit,
    onDeleteGalleryPhoto: (photoId: String) -> Unit,
    onToggleFollow: (profileId: String, name: String, handle: String) -> Unit,
    onAddCustomInterest: (String) -> Unit,
    onRemoveCustomInterest: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var activeTab by remember { mutableStateOf(0) } // 0 = Vault & Social, 1 = Edit All, 2 = CSS & BG
    var pickingSlotIndex by remember { mutableStateOf(0) }
    var carouselStartIndex by remember { mutableStateOf<Int?>(null) }
    var showFollowSheetMode by remember { mutableStateOf<String?>(null) } // "followers" or "following"
    var customInterestInput by remember { mutableStateOf("") }

    // Live editable draft of all profile fields + background + CSS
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
    var photoUri1 by remember(userProfile.photoUri1) { mutableStateOf(userProfile.photoUri1) }
    var photoUri2 by remember(userProfile.photoUri2) { mutableStateOf(userProfile.photoUri2) }
    var backgroundPresetId by remember(userProfile.backgroundPresetId) { mutableStateOf(userProfile.backgroundPresetId) }
    var customBackgroundUri by remember(userProfile.customBackgroundUri) { mutableStateOf(userProfile.customBackgroundUri) }
    var customCss by remember(userProfile.customCss) { mutableStateOf(userProfile.customCss) }
    var selectedInterests by remember(userProfile.interestsCsv) { mutableStateOf(userProfile.interestList().toSet()) }

    val parsedStyle = remember(customCss) { ProfileCssParser.parse(customCss) }

    val picker1 = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
        if (uri != null) photoUri1 = uri.toString()
    }
    val picker2 = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
        if (uri != null) photoUri2 = uri.toString()
    }
    val bgPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
        if (uri != null) customBackgroundUri = uri.toString()
    }
    val vaultPicker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri: Uri? ->
        if (uri != null) onSetGalleryPhoto(pickingSlotIndex, uri.toString())
    }

    fun currentDraft(): UserProfileEntity = userProfile.copy(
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
        photoUri1 = photoUri1,
        photoUri2 = photoUri2,
        backgroundPresetId = backgroundPresetId,
        customBackgroundUri = customBackgroundUri,
        customCss = customCss,
        interestsCsv = selectedInterests.joinToString(",")
    )

    Box(modifier = modifier.fillMaxSize()) {
        if (darkMode) {
            CyberImageBackdrop(
                imageRes = R.drawable.img_cyber_cube,
                scrimAlpha = 0.88f
            )
        } else {
            Box(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background))
        }
        Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("PROFILE", style = MaterialTheme.typography.headlineMedium, color = NeonCyan)
                Button(
                    onClick = { onSaveProfile(currentDraft()) },
                    colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = CyberVoid),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.testTag("save_profile_button")
                ) {
                    Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Save", fontWeight = FontWeight.Bold)
                }
            }

            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = activeTab == 0,
                    onClick = { activeTab = 0 },
                    shape = SegmentedButtonDefaults.itemShape(0, 3),
                    modifier = Modifier.testTag("profile_tab_vault")
                ) { Text("Vault (15)") }
                SegmentedButton(
                    selected = activeTab == 1,
                    onClick = { activeTab = 1 },
                    shape = SegmentedButtonDefaults.itemShape(1, 3),
                    icon = { Icon(Icons.Outlined.Edit, contentDescription = null, modifier = Modifier.size(14.dp)) },
                    modifier = Modifier.testTag("profile_tab_edit_all")
                ) { Text("Edit All") }
                SegmentedButton(
                    selected = activeTab == 2,
                    onClick = { activeTab = 2 },
                    shape = SegmentedButtonDefaults.itemShape(2, 3),
                    icon = { Icon(Icons.Outlined.Code, contentDescription = null, modifier = Modifier.size(14.dp)) },
                    modifier = Modifier.testTag("profile_tab_css")
                ) { Text("CSS/BG") }
            }
        }

        LazyColumn(
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // LIVE CUSTOMIZED CYBERPUNK PROFILE PREVIEW CARD
            item(key = "live_preview") {
                LiveStyledProfilePreview(
                    draft = currentDraft(),
                    style = parsedStyle,
                    globalGlow = glowIntensity
                )
            }

            // Followers / Following / VODs Stats Row
            item(key = "social_stats") {
                val myVods = socialState.posts.count { it.authorId == "me" && it.isVod }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.5f)),
                        modifier = Modifier.weight(1f).clickable { showFollowSheetMode = "followers" }.testTag("profile_followers_stat")
                    ) {
                        Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("${socialState.followerCount}", style = MaterialTheme.typography.titleMedium, color = NeonCyan)
                            Text("Followers", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(1.dp, NeonMagenta.copy(alpha = 0.5f)),
                        modifier = Modifier.weight(1f).clickable { showFollowSheetMode = "following" }.testTag("profile_following_stat")
                    ) {
                        Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("${socialState.followingCount}", style = MaterialTheme.typography.titleMedium, color = NeonMagenta)
                            Text("Following", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.weight(1f)
                    ) {
                        Column(modifier = Modifier.padding(10.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("$myVods", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.tertiary)
                            Text("VODs", style = MaterialTheme.typography.labelSmall)
                        }
                    }
                }
            }

            if (activeTab == 0) {
                item(key = "vault_15_slots") {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            GalleryFifteenSlotGrid(
                                photos = socialState.myGalleryPhotos(),
                                isOwnProfile = true,
                                glowIntensity = glowIntensity,
                                onPickSlot = { slotIdx ->
                                    pickingSlotIndex = slotIdx
                                    vaultPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                },
                                onOpenPhoto = { idx -> carouselStartIndex = idx }
                            )
                        }
                    }
                }
                item(key = "my_vods_section") {
                    val myVods = socialState.posts.filter { it.authorId == "me" && it.isVod }
                    if (myVods.isNotEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = MaterialTheme.colorScheme.surfaceContainer,
                            border = BorderStroke(1.dp, NeonMagenta.copy(alpha = 0.45f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                Text("Your Saved Live VODs", style = MaterialTheme.typography.titleSmall, color = NeonMagenta)
                                myVods.forEach { vod ->
                                    Text("• ${vod.caption}", style = MaterialTheme.typography.bodySmall)
                                }
                            }
                        }
                    }
                }
            } else if (activeTab == 1) {
                // EDIT ALL FIELDS AT ONCE
                item(key = "photos_section") {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Your 2 Profile Photos", style = MaterialTheme.typography.titleSmall, color = NeonCyan)
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                PhotoSlotCard(
                                    label = "Photo 1",
                                    uri = photoUri1,
                                    onClick = { picker1.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                                    modifier = Modifier.weight(1f).testTag("edit_photo_1")
                                )
                                PhotoSlotCard(
                                    label = "Photo 2",
                                    uri = photoUri2,
                                    onClick = { picker2.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)) },
                                    modifier = Modifier.weight(1f).testTag("edit_photo_2")
                                )
                            }
                        }
                    }
                }

                item(key = "all_details_form") {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Text("All Profile Details", style = MaterialTheme.typography.titleMedium, color = NeonCyan)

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
                                onClick = { onRequestBioPolish(currentDraft()) },
                                enabled = bioPolishState !is BioPolishState.Loading && bioPolishState !is BioPolishState.Streaming,
                                border = BorderStroke(1.dp, NeonMagenta),
                                modifier = Modifier.fillMaxWidth().testTag("polish_bio_button")
                            ) {
                                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = NeonMagenta, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Optional: Polish Bio with AI", color = NeonMagenta)
                            }

                            when (bioPolishState) {
                                is BioPolishState.Loading -> Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = NeonCyan)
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

                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                OutlinedTextField(
                                    value = birthdayIso,
                                    onValueChange = { birthdayIso = it },
                                    label = { Text("Birthday") },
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
                                    modifier = Modifier.weight(1f).testTag("custom_interest_input")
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
                                    modifier = Modifier.width(86.dp).testTag("custom_interest_add_button")
                                ) {
                                    Text("+ Add", color = CyberVoid, fontWeight = FontWeight.Bold)
                                }
                            }

                            Button(
                                onClick = { onSaveProfile(currentDraft()) },
                                colors = ButtonDefaults.buttonColors(containerColor = NeonCyan, contentColor = CyberVoid),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth().height(50.dp)
                            ) {
                                Text("SAVE ALL CHANGES", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            } else {
                // LIVE CSS & BACKGROUND IMAGE CUSTOMIZER
                item(key = "background_picker") {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Text("Profile Background Image", style = MaterialTheme.typography.titleMedium, color = NeonCyan)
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
                                            .clickable {
                                                backgroundPresetId = preset.id
                                                customBackgroundUri = null
                                            }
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
                                border = BorderStroke(1.dp, NeonMagenta),
                                modifier = Modifier.fillMaxWidth().testTag("pick_custom_background_button")
                            ) {
                                Icon(Icons.Outlined.AddPhotoAlternate, contentDescription = null, tint = NeonMagenta, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(8.dp))
                                Text(
                                    text = if (customBackgroundUri != null) "Change Custom Background" else "Upload Custom Background Image",
                                    color = NeonMagenta
                                )
                            }
                        }
                    }
                }

                item(key = "css_editor_card") {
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
                                Text("Live CSS Editor", style = MaterialTheme.typography.titleMedium, color = NeonCyan)
                                TextButton(
                                    onClick = { customCss = ProfileCssParser.DEFAULT_CSS },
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
                                        onClick = { customCss = preset.css },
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
                                onValueChange = { customCss = it },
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
                                minLines = 10,
                                maxLines = 16,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("profile_css_editor")
                            )

                            Text(
                                text = "Supported properties: background-color, background-opacity, color, accent-color, border-color, border-width, border-radius, font-size, text-align, glow",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )

                            Button(
                                onClick = { onSaveProfile(currentDraft()) },
                                colors = ButtonDefaults.buttonColors(containerColor = NeonMagenta, contentColor = CyberVoid),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("save_css_button")
                            ) {
                                Text("APPLY & SAVE STYLE", fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }
            }

            item(key = "profile_bottom_pad") { Spacer(Modifier.height(12.dp)) }
        }
        }
    }

    carouselStartIndex?.let { startIdx ->
        PhotoCarouselDialog(
            photos = socialState.myGalleryPhotos(),
            initialIndex = startIdx,
            allPhotoComments = socialState.photoComments,
            isOwnProfile = true,
            glowIntensity = glowIntensity,
            onDismiss = { carouselStartIndex = null },
            onToggleLike = onToggleLikeGalleryPhoto,
            onAddComment = onAddPhotoComment,
            onDeletePhoto = onDeleteGalleryPhoto
        )
    }

    showFollowSheetMode?.let { mode ->
        val items = if (mode == "followers") {
            socialState.follows.filter { it.followsYou }
        } else {
            socialState.follows.filter { it.isFollowing }
        }
        androidx.compose.material3.ModalBottomSheet(
            onDismissRequest = { showFollowSheetMode = null },
            containerColor = MaterialTheme.colorScheme.surface
        ) {
            Column(
                modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp).padding(bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = if (mode == "followers") "FOLLOWERS (${items.size})" else "FOLLOWING (${items.size})",
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                if (items.isEmpty()) {
                    Text("No accounts here yet.", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                } else {
                    items.forEach { entry ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(entry.targetName, style = MaterialTheme.typography.titleSmall)
                                Text(entry.targetHandle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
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
}

@Composable
private fun LiveStyledProfilePreview(
    draft: UserProfileEntity,
    style: com.example.data.style.ParsedProfileStyle,
    globalGlow: Float
) {
    val bgPreset = draft.backgroundPreset()
    val effectiveGlow = (style.glowDp / 16f) * globalGlow
    val radius = style.borderRadiusDp.dp

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(radius))
            .neonGlowBorder(
                primaryColor = style.borderColor,
                secondaryColor = style.accentColor,
                cornerRadius = radius,
                borderWidth = style.borderWidthDp.dp,
                glowIntensity = effectiveGlow
            )
    ) {
        // Background Layer (custom gallery URI or one of the 3 attached neon images)
        val model: Any = draft.customBackgroundUri ?: bgPreset.drawableRes
        val previewPainter = if (LocalInspectionMode.current && draft.customBackgroundUri == null) {
            painterResource(bgPreset.drawableRes)
        } else null
        AsyncImage(
            model = model,
            contentDescription = "Profile background preview",
            placeholder = previewPainter,
            error = previewPainter,
            contentScale = ContentScale.Crop,
            modifier = Modifier.matchParentSize()
        )

        // CSS-controlled glass overlay panel
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(style.backgroundColor.copy(alpha = style.backgroundOpacity))
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    border = BorderStroke(2.dp, style.accentColor),
                    color = CyberVoid,
                    modifier = Modifier.size(62.dp)
                ) {
                    if (!draft.photoUri1.isNullOrBlank()) {
                        AsyncImage(
                            model = draft.photoUri1,
                            contentDescription = "Primary profile photo",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = draft.displayName.take(1).uppercase().ifBlank { "?" },
                                style = MaterialTheme.typography.headlineSmall,
                                color = style.accentColor
                            )
                        }
                    }
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${draft.displayName.ifBlank { "Your Name" }}, ${draft.age}",
                        style = MaterialTheme.typography.titleLarge,
                        color = style.textColor,
                        textAlign = style.textAlign,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(
                        text = "${draft.genderIdentity} • Seeking ${draft.sexualOrientation} • ZIP ${draft.zipCode.ifBlank { "—" }}",
                        style = MaterialTheme.typography.labelSmall,
                        color = style.accentColor,
                        textAlign = style.textAlign,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                if (!draft.photoUri2.isNullOrBlank()) {
                    AsyncImage(
                        model = draft.photoUri2,
                        contentDescription = "Second profile photo",
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(10.dp))
                    )
                }
            }

            if (draft.headline.isNotBlank()) {
                Text(
                    text = draft.headline,
                    style = MaterialTheme.typography.titleSmall,
                    color = style.accentColor,
                    textAlign = style.textAlign,
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Text(
                text = draft.bio.ifBlank { "Add a bio or customize this card with live CSS below." },
                fontSize = style.fontSizeSp.sp,
                lineHeight = (style.fontSizeSp + 6f).sp,
                color = style.textColor.copy(alpha = 0.92f),
                textAlign = style.textAlign,
                modifier = Modifier.fillMaxWidth()
            )

            Text(
                text = "${draft.height} • ${draft.bodyType} • ${draft.eyeColor} eyes • ${draft.race}",
                style = MaterialTheme.typography.labelSmall,
                color = style.textColor.copy(alpha = 0.72f),
                textAlign = style.textAlign,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
