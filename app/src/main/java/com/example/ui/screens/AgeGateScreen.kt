package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.R
import com.example.data.model.NearbyCatalog
import com.example.ui.components.Cyber3DButton
import com.example.ui.components.CyberImageBackdrop
import com.example.ui.components.neonGlowBorder
import com.example.ui.theme.CyberCardGlass
import com.example.ui.theme.CyberVoid
import com.example.ui.theme.LaserCrimson
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonMagenta

@Composable
fun AgeGateScreen(
    glowIntensity: Float,
    onVerified: (birthdayIso: String, computedAge: Int) -> Unit,
    modifier: Modifier = Modifier
) {
    var yearText by remember { mutableStateOf("") }
    var monthText by remember { mutableStateOf("") }
    var dayText by remember { mutableStateOf("") }
    var confirmedAdult by remember { mutableStateOf(false) }
    var errorText by remember { mutableStateOf<String?>(null) }

    Box(modifier = modifier.fillMaxSize()) {
        CyberImageBackdrop(
            imageRes = R.drawable.img_cyber_corridor,
            scrimAlpha = 0.62f
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 32.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Surface(
                shape = CircleShape,
                color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.9f),
                modifier = Modifier
                    .size(72.dp)
                    .neonGlowBorder(
                        primaryColor = NeonMagenta,
                        secondaryColor = NeonCyan,
                        cornerRadius = 36.dp,
                        glowIntensity = glowIntensity
                    )
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Text(
                        text = "18+",
                        style = MaterialTheme.typography.headlineSmall,
                        color = NeonCyan
                    )
                }
            }

            Spacer(Modifier.height(18.dp))

            Text(
                text = "NEARBY",
                style = MaterialTheme.typography.displaySmall,
                color = MaterialTheme.colorScheme.onBackground
            )
            Text(
                text = "ADULT DATING • VERIFICATION REQUIRED",
                style = MaterialTheme.typography.labelMedium,
                color = NeonCyan
            )
            Spacer(Modifier.height(8.dp))
            Surface(
                shape = RoundedCornerShape(50),
                color = NeonCyan.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, NeonCyan.copy(alpha = 0.55f))
            ) {
                Text(
                    text = "CYBER EDITION • v${BuildConfig.VERSION_NAME}",
                    style = MaterialTheme.typography.labelSmall,
                    color = NeonCyan,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                )
            }

            Spacer(Modifier.height(24.dp))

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
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.tertiary,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = "Confirm your date of birth",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Text(
                        text = "You must be at least 18 years old to enter Nearby. Your birthday stays private on this device.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        OutlinedTextField(
                            value = monthText,
                            onValueChange = { if (it.length <= 2) monthText = it.filter(Char::isDigit) },
                            label = { Text("MM") },
                            placeholder = { Text("05") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = NeonCyan,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("age_gate_month")
                        )
                        OutlinedTextField(
                            value = dayText,
                            onValueChange = { if (it.length <= 2) dayText = it.filter(Char::isDigit) },
                            label = { Text("DD") },
                            placeholder = { Text("14") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = NeonCyan,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("age_gate_day")
                        )
                        OutlinedTextField(
                            value = yearText,
                            onValueChange = { if (it.length <= 4) yearText = it.filter(Char::isDigit) },
                            label = { Text("YYYY") },
                            placeholder = { Text("1997") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = NeonCyan,
                                unfocusedBorderColor = MaterialTheme.colorScheme.outline
                            ),
                            modifier = Modifier
                                .weight(1.4f)
                                .testTag("age_gate_year")
                        )
                    }

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { confirmedAdult = !confirmedAdult }
                            .padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = confirmedAdult,
                            onCheckedChange = { confirmedAdult = it },
                            modifier = Modifier.testTag("age_gate_checkbox")
                        )
                        Text(
                            text = "I confirm I am 18 years or older and agree to respectful conduct.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    if (errorText != null) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.errorContainer,
                            border = BorderStroke(1.dp, LaserCrimson.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.WarningAmber,
                                    contentDescription = null,
                                    tint = LaserCrimson,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = errorText.orEmpty(),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer
                                )
                            }
                        }
                    }

                    Cyber3DButton(
                        onClick = {
                            val mm = monthText.toIntOrNull()
                            val dd = dayText.toIntOrNull()
                            val yyyy = yearText.toIntOrNull()
                            if (mm == null || dd == null || yyyy == null || mm !in 1..12 || dd !in 1..31 || yyyy < 1900 || yyyy > 2026) {
                                errorText = "Please enter a valid date of birth (MM / DD / YYYY)."
                                return@Cyber3DButton
                            }
                            val iso = "%04d-%02d-%02d".format(yyyy, mm, dd)
                            val age = NearbyCatalog.calculateAge(iso)
                            if (age == null || age < 18) {
                                errorText = "Access restricted. Nearby is strictly for adults 18 and older."
                                return@Cyber3DButton
                            }
                            if (!confirmedAdult) {
                                errorText = "Please check the 18+ confirmation box to continue."
                                return@Cyber3DButton
                            }
                            errorText = null
                            onVerified(iso, age)
                        },
                        accentColor = NeonCyan,
                        secondaryAccent = NeonMagenta,
                        faceColor = NeonCyan,
                        glowIntensity = glowIntensity,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("age_gate_verify_button")
                    ) {
                        Icon(
                            Icons.Rounded.VerifiedUser,
                            contentDescription = null,
                            tint = CyberVoid,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = "VERIFY & ENTER",
                            color = CyberVoid,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            Text(
                text = "Simulated demo profiles • Safety-first • AI Coach is optional",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}
