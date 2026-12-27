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
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.AddAPhoto
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.R
import com.example.data.local.UserProfileEntity
import com.example.data.model.NearbyCatalog
import com.example.ui.components.Cyber3DButton
import com.example.ui.components.CyberImageBackdrop
import com.example.ui.components.neonGlowBorder
import com.example.ui.theme.CyberCardGlass
import com.example.ui.theme.CyberVoid
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonMagenta

@OptIn(ExperimentalLayoutApi::class, ExperimentalMaterial3Api::class)
@Composable
fun ProfileWizardScreen(
    initialProfile: UserProfileEntity,
    glowIntensity: Float,
    onFinish: (profile: UserProfileEntity, skippedToEditAll: Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    var step by remember { mutableIntStateOf(0) }
    val totalSteps = 5

    var gender by remember { mutableStateOf(initialProfile.genderIdentity.ifBlank { "Woman" }) }
    var orientation by remember { mutableStateOf(initialProfile.sexualOrientation.ifBlank { "Everyone" }) }
    var birthdayIso by remember { mutableStateOf(initialProfile.birthdayIso.ifBlank { "1998-05-14" }) }
    var zipCode by remember { mutableStateOf(initialProfile.zipCode) }
    var height by remember { mutableStateOf(initialProfile.height.ifBlank { "5'6\"" }) }
    var bodyType by remember { mutableStateOf(initialProfile.bodyType.ifBlank { "Average" }) }
    var eyeColor by remember { mutableStateOf(initialProfile.eyeColor.ifBlank { "Brown" }) }
    var race by remember { mutableStateOf(initialProfile.race.ifBlank { "Prefer not to say" }) }
    var photoUri1 by remember { mutableStateOf(initialProfile.photoUri1) }
    var photoUri2 by remember { mutableStateOf(initialProfile.photoUri2) }
    var headline by remember { mutableStateOf(initialProfile.headline) }
    var bio by remember { mutableStateOf(initialProfile.bio) }
    var stepError by remember { mutableStateOf<String?>(null) }

    val picker1 = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? -> if (uri != null) photoUri1 = uri.toString() }

    val picker2 = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri: Uri? -> if (uri != null) photoUri2 = uri.toString() }

    fun buildProfile(): UserProfileEntity = initialProfile.copy(
        genderIdentity = gender,
        sexualOrientation = orientation,
        birthdayIso = birthdayIso,
        age = (NearbyCatalog.calculateAge(birthdayIso) ?: initialProfile.age).coerceIn(18, 99),
        zipCode = zipCode.trim(),
        height = height,
        bodyType = bodyType,
        eyeColor = eyeColor,
        race = race,
        photoUri1 = photoUri1,
        photoUri2 = photoUri2,
        headline = headline.trim(),
        bio = bio.trim()
    )

    Box(modifier = modifier.fillMaxSize()) {
        CyberImageBackdrop(
            imageRes = R.drawable.img_cyber_grid,
            scrimAlpha = 0.72f
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 18.dp)
        ) {
            // Top bar with step count + Skip to Edit All
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "SETUP • STEP ${step + 1} OF $totalSteps",
                    style = MaterialTheme.typography.labelMedium,
                    color = NeonCyan
                )
                TextButton(
                    onClick = { onFinish(buildProfile(), true) },
                    modifier = Modifier.testTag("wizard_skip_all_button")
                ) {
                    Text("Skip & Edit All", color = NeonMagenta)
                }
            }

            LinearProgressIndicator(
                progress = { (step + 1f) / totalSteps.toFloat() },
                color = NeonCyan,
                trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(50))
            )

            Spacer(Modifier.height(16.dp))

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
            ) {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = CyberCardGlass,
                    modifier = Modifier
                        .fillMaxWidth()
                        .neonGlowBorder(
                            primaryColor = NeonCyan,
                            secondaryColor = NeonMagenta,
                            cornerRadius = 22.dp,
                            glowIntensity = glowIntensity
                        )
                ) {
                    Column(
                        modifier = Modifier.padding(20.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        when (step) {
                            0 -> {
                                Text("Identity & Orientation", style = MaterialTheme.typography.headlineSmall)
                                Text(
                                    "Are you a man or woman (or non-binary), and who are you interested in?",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text("I am a…", style = MaterialTheme.typography.titleSmall, color = NeonCyan)
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    NearbyCatalog.userGenderOptions.forEach { opt ->
                                        FilterChip(
                                            selected = gender == opt,
                                            onClick = { gender = opt },
                                            label = { Text(opt) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                                selectedLabelColor = NeonCyan
                                            ),
                                            modifier = Modifier.testTag("wizard_gender_$opt")
                                        )
                                    }
                                }

                                Text("Looking for (sexual orientation)", style = MaterialTheme.typography.titleSmall, color = NeonMagenta)
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                    NearbyCatalog.orientationOptions.forEach { opt ->
                                        FilterChip(
                                            selected = orientation == opt,
                                            onClick = { orientation = opt },
                                            label = { Text(opt) },
                                            colors = FilterChipDefaults.filterChipColors(
                                                selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                                                selectedLabelColor = NeonMagenta
                                            ),
                                            modifier = Modifier.testTag("wizard_orientation_$opt")
                                        )
                                    }
                                }
                            }

                            1 -> {
                                Text("Birthday & ZIP Code", style = MaterialTheme.typography.headlineSmall)
                                Text(
                                    "Confirm your birthday (18+ only) and add your ZIP code to show nearby matches closest to furthest.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                OutlinedTextField(
                                    value = birthdayIso,
                                    onValueChange = { birthdayIso = it },
                                    label = { Text("Birthday (YYYY-MM-DD)") },
                                    placeholder = { Text("1997-08-21") },
                                    singleLine = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("wizard_birthday_input")
                                )
                                val computedAge = NearbyCatalog.calculateAge(birthdayIso)
                                if (computedAge != null) {
                                    Text(
                                        text = "Age on profile: $computedAge years old",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = if (computedAge >= 18) MaterialTheme.colorScheme.tertiary else MaterialTheme.colorScheme.error
                                    )
                                }
                                OutlinedTextField(
                                    value = zipCode,
                                    onValueChange = { if (it.length <= 10) zipCode = it.filter(Char::isDigit) },
                                    label = { Text("ZIP Code") },
                                    placeholder = { Text("94107") },
                                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                    singleLine = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("wizard_zip_input")
                                )
                            }

                            2 -> {
                                Text("Physical Details", style = MaterialTheme.typography.headlineSmall)
                                Text(
                                    "Add your height, body type, eye color, and race / ethnicity.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                CyberDropdownField(
                                    label = "Height",
                                    selected = height,
                                    options = NearbyCatalog.heightOptions,
                                    onSelect = { height = it },
                                    testTag = "wizard_height_dropdown"
                                )
                                CyberDropdownField(
                                    label = "Body Type",
                                    selected = bodyType,
                                    options = NearbyCatalog.bodyTypeOptions,
                                    onSelect = { bodyType = it },
                                    testTag = "wizard_bodytype_dropdown"
                                )
                                CyberDropdownField(
                                    label = "Eye Color",
                                    selected = eyeColor,
                                    options = NearbyCatalog.eyeColorOptions,
                                    onSelect = { eyeColor = it },
                                    testTag = "wizard_eyecolor_dropdown"
                                )
                                CyberDropdownField(
                                    label = "Race / Ethnicity",
                                    selected = race,
                                    options = NearbyCatalog.raceOptions,
                                    onSelect = { race = it },
                                    testTag = "wizard_race_dropdown"
                                )
                            }

                            3 -> {
                                Text("Add 2 Photos (or Skip)", style = MaterialTheme.typography.headlineSmall)
                                Text(
                                    "Pick up to 2 pictures from your gallery. Uses the zero-permission Android Photo Picker — or skip and add later.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    PhotoSlotCard(
                                        label = "Photo 1",
                                        uri = photoUri1,
                                        onClick = {
                                            picker1.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("wizard_photo_1")
                                    )
                                    PhotoSlotCard(
                                        label = "Photo 2",
                                        uri = photoUri2,
                                        onClick = {
                                            picker2.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .testTag("wizard_photo_2")
                                    )
                                }
                            }

                            4 -> {
                                Text("Headline & Bio (or Skip)", style = MaterialTheme.typography.headlineSmall)
                                Text(
                                    "Give people an easy hook to start a chat — or skip and customize everything with CSS inside your Profile tab.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                OutlinedTextField(
                                    value = headline,
                                    onValueChange = { if (it.length <= 80) headline = it },
                                    label = { Text("Headline") },
                                    placeholder = { Text("Late-night synthwave & coffee walks") },
                                    singleLine = true,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("wizard_headline_input")
                                )
                                OutlinedTextField(
                                    value = bio,
                                    onValueChange = { bio = it },
                                    label = { Text("Bio") },
                                    placeholder = { Text("Tell potential matches a bit about your vibe…") },
                                    minLines = 3,
                                    maxLines = 5,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("wizard_bio_input")
                                )
                            }
                        }

                        if (stepError != null) {
                            Text(
                                text = stepError.orEmpty(),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }

            Spacer(Modifier.height(14.dp))

            // Footer Navigation
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (step > 0) {
                    OutlinedButton(
                        onClick = { stepError = null; step-- },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .height(50.dp)
                            .testTag("wizard_back_button")
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Back")
                    }
                }

                if (step >= 3) {
                    OutlinedButton(
                        onClick = {
                            if (step < totalSteps - 1) step++
                            else onFinish(buildProfile(), false)
                        },
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .height(50.dp)
                            .testTag("wizard_skip_step_button")
                    ) {
                        Text("Skip")
                    }
                }

                Cyber3DButton(
                    onClick = {
                        stepError = null
                        if (step == 1) {
                            val age = NearbyCatalog.calculateAge(birthdayIso)
                            if (age == null || age < 18) {
                                stepError = "Enter a valid birthday (YYYY-MM-DD) for age 18+."
                                return@Cyber3DButton
                            }
                        }
                        if (step < totalSteps - 1) {
                            step++
                        } else {
                            onFinish(buildProfile(), false)
                        }
                    },
                    accentColor = if (step == totalSteps - 1) NeonMagenta else NeonCyan,
                    secondaryAccent = if (step == totalSteps - 1) NeonCyan else NeonMagenta,
                    faceColor = if (step == totalSteps - 1) NeonMagenta else NeonCyan,
                    glowIntensity = glowIntensity,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("wizard_next_button")
                ) {
                    Text(
                        text = if (step == totalSteps - 1) "FINISH" else "NEXT",
                        color = CyberVoid,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(Modifier.width(6.dp))
                    Icon(
                        imageVector = if (step == totalSteps - 1) Icons.Rounded.Check else Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = CyberVoid,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CyberDropdownField(
    label: String,
    selected: String,
    options: List<String>,
    onSelect: (String) -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = modifier.fillMaxWidth()
    ) {
        OutlinedTextField(
            value = selected,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier
                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                .fillMaxWidth()
                .testTag(testTag)
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { opt ->
                DropdownMenuItem(
                    text = { Text(opt) },
                    onClick = {
                        onSelect(opt)
                        expanded = false
                    }
                )
            }
        }
    }
}

@Composable
fun PhotoSlotCard(
    label: String,
    uri: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceContainerHigh,
        border = BorderStroke(
            width = 1.dp,
            color = if (uri != null) NeonCyan else MaterialTheme.colorScheme.outline
        ),
        modifier = modifier
            .aspectRatio(3f / 4f)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
    ) {
        if (!uri.isNullOrBlank()) {
            AsyncImage(
                model = uri,
                contentDescription = "$label preview",
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
        } else {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(12.dp),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Outlined.AddAPhoto,
                    contentDescription = "Add $label",
                    tint = NeonCyan,
                    modifier = Modifier.size(30.dp)
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Tap to pick",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
