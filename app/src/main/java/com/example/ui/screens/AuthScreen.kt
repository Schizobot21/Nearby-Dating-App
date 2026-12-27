package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Phone
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.R
import com.example.ui.components.Cyber3DButton
import com.example.ui.components.CyberImageBackdrop
import com.example.ui.components.neonGlowBorder
import com.example.ui.theme.CyberCardGlass
import com.example.ui.theme.CyberVoid
import com.example.ui.theme.LaserCrimson
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonMagenta

@Composable
fun AuthScreen(
    glowIntensity: Float,
    isLoading: Boolean,
    errorMessage: String?,
    onClearError: () -> Unit,
    onLogin: (identifier: String, password: String) -> Unit,
    onCreateAccount: (username: String, contactType: String, contactValue: String, password: String) -> Unit,
    modifier: Modifier = Modifier
) {
    var isCreateMode by remember { mutableStateOf(true) }

    // Login fields
    var loginIdentifier by remember { mutableStateOf("") }
    var loginPassword by remember { mutableStateOf("") }

    // Signup fields
    var username by remember { mutableStateOf("") }
    var usePhone by remember { mutableStateOf(false) }
    var email by remember { mutableStateOf("") }
    var phone by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirmPassword by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var localValidationError by remember { mutableStateOf<String?>(null) }

    val displayError = localValidationError ?: errorMessage

    Box(modifier = modifier.fillMaxSize()) {
        CyberImageBackdrop(
            imageRes = R.drawable.img_cyber_cube,
            scrimAlpha = 0.68f
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 22.dp, vertical = 28.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "NEARBY",
                style = MaterialTheme.typography.displaySmall,
                color = NeonCyan
            )
            Text(
                text = "SIGN IN OR BUILD YOUR PROFILE",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(8.dp))
            Surface(
                shape = RoundedCornerShape(50),
                color = NeonMagenta.copy(alpha = 0.14f),
                border = BorderStroke(1.dp, NeonMagenta.copy(alpha = 0.55f))
            ) {
                Text(
                    text = "CYBER EDITION • v${BuildConfig.VERSION_NAME}",
                    style = MaterialTheme.typography.labelSmall,
                    color = NeonMagenta,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                )
            }

            Spacer(Modifier.height(20.dp))

            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                SegmentedButton(
                    selected = !isCreateMode,
                    onClick = {
                        isCreateMode = false
                        localValidationError = null
                        onClearError()
                    },
                    shape = SegmentedButtonDefaults.itemShape(0, 2),
                    modifier = Modifier.testTag("auth_tab_login")
                ) {
                    Text("Log In")
                }
                SegmentedButton(
                    selected = isCreateMode,
                    onClick = {
                        isCreateMode = true
                        localValidationError = null
                        onClearError()
                    },
                    shape = SegmentedButtonDefaults.itemShape(1, 2),
                    modifier = Modifier.testTag("auth_tab_signup")
                ) {
                    Text("Create Profile")
                }
            }

            Spacer(Modifier.height(16.dp))

            Surface(
                shape = RoundedCornerShape(22.dp),
                color = CyberCardGlass,
                modifier = Modifier
                    .fillMaxWidth()
                    .neonGlowBorder(
                        primaryColor = if (isCreateMode) NeonMagenta else NeonCyan,
                        secondaryColor = if (isCreateMode) NeonCyan else NeonMagenta,
                        cornerRadius = 22.dp,
                        glowIntensity = glowIntensity
                    )
            ) {
                Column(
                    modifier = Modifier.padding(20.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    if (!isCreateMode) {
                        Text(
                            text = "Welcome back",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        OutlinedTextField(
                            value = loginIdentifier,
                            onValueChange = { loginIdentifier = it },
                            label = { Text("Username, email, or phone") },
                            leadingIcon = { Icon(Icons.Outlined.Person, contentDescription = null) },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("login_identifier_input")
                        )
                        OutlinedTextField(
                            value = loginPassword,
                            onValueChange = { loginPassword = it },
                            label = { Text("Password") },
                            leadingIcon = { Icon(Icons.Outlined.Lock, contentDescription = null) },
                            trailingIcon = {
                                IconButton(onClick = { showPassword = !showPassword }) {
                                    Icon(
                                        imageVector = if (showPassword) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                        contentDescription = "Toggle password visibility"
                                    )
                                }
                            },
                            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("login_password_input")
                        )
                    } else {
                        Text(
                            text = "Create your account",
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        OutlinedTextField(
                            value = username,
                            onValueChange = { username = it.filter { ch -> ch.isLetterOrDigit() || ch == '_' } },
                            label = { Text("Choose a username") },
                            leadingIcon = { Icon(Icons.Outlined.Person, contentDescription = null) },
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("signup_username_input")
                        )

                        Text(
                            text = "Sign up with Email OR Phone number",
                            style = MaterialTheme.typography.labelMedium,
                            color = NeonCyan
                        )

                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            SegmentedButton(
                                selected = !usePhone,
                                onClick = { usePhone = false; localValidationError = null },
                                shape = SegmentedButtonDefaults.itemShape(0, 2),
                                icon = { Icon(Icons.Outlined.Email, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                modifier = Modifier.testTag("signup_mode_email")
                            ) {
                                Text("Email")
                            }
                            SegmentedButton(
                                selected = usePhone,
                                onClick = { usePhone = true; localValidationError = null },
                                shape = SegmentedButtonDefaults.itemShape(1, 2),
                                icon = { Icon(Icons.Outlined.Phone, contentDescription = null, modifier = Modifier.size(16.dp)) },
                                modifier = Modifier.testTag("signup_mode_phone")
                            ) {
                                Text("Phone")
                            }
                        }

                        if (!usePhone) {
                            OutlinedTextField(
                                value = email,
                                onValueChange = { email = it },
                                label = { Text("Email address") },
                                leadingIcon = { Icon(Icons.Outlined.Email, contentDescription = null) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("signup_email_input")
                            )
                        } else {
                            OutlinedTextField(
                                value = phone,
                                onValueChange = { phone = it.filter { ch -> ch.isDigit() || ch in "+- ()" } },
                                label = { Text("Phone number") },
                                leadingIcon = { Icon(Icons.Outlined.Phone, contentDescription = null) },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                                singleLine = true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("signup_phone_input")
                            )
                        }

                        OutlinedTextField(
                            value = password,
                            onValueChange = { password = it },
                            label = { Text("Pick a password (min 6 chars)") },
                            leadingIcon = { Icon(Icons.Outlined.Lock, contentDescription = null) },
                            trailingIcon = {
                                IconButton(onClick = { showPassword = !showPassword }) {
                                    Icon(
                                        imageVector = if (showPassword) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                        contentDescription = "Toggle password visibility"
                                    )
                                }
                            },
                            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("signup_password_input")
                        )
                        OutlinedTextField(
                            value = confirmPassword,
                            onValueChange = { confirmPassword = it },
                            label = { Text("Confirm password") },
                            leadingIcon = { Icon(Icons.Outlined.Lock, contentDescription = null) },
                            visualTransformation = if (showPassword) VisualTransformation.None else PasswordVisualTransformation(),
                            singleLine = true,
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("signup_confirm_password_input")
                        )
                    }

                    if (displayError != null) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.errorContainer,
                            border = BorderStroke(1.dp, LaserCrimson.copy(alpha = 0.5f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = displayError,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }

                    Cyber3DButton(
                        onClick = {
                            localValidationError = null
                            if (!isCreateMode) {
                                if (loginIdentifier.isBlank() || loginPassword.isBlank()) {
                                    localValidationError = "Enter both your identifier and password."
                                    return@Cyber3DButton
                                }
                                onLogin(loginIdentifier, loginPassword)
                            } else {
                                if (username.length < 3) {
                                    localValidationError = "Username must be at least 3 characters."
                                    return@Cyber3DButton
                                }
                                val contactValue = if (usePhone) phone.trim() else email.trim()
                                if (!usePhone && !Regex("""^[A-Za-z0-9._%+\-]+@[A-Za-z0-9.\-]+\.[A-Za-z]{2,}$""").matches(contactValue)) {
                                    localValidationError = "Please enter a valid email address."
                                    return@Cyber3DButton
                                }
                                if (usePhone && contactValue.count(Char::isDigit) < 7) {
                                    localValidationError = "Please enter a valid phone number."
                                    return@Cyber3DButton
                                }
                                if (password.length < 6) {
                                    localValidationError = "Password must be at least 6 characters."
                                    return@Cyber3DButton
                                }
                                if (password != confirmPassword) {
                                    localValidationError = "Passwords do not match."
                                    return@Cyber3DButton
                                }
                                onCreateAccount(
                                    username,
                                    if (usePhone) "phone" else "email",
                                    contactValue,
                                    password
                                )
                            }
                        },
                        enabled = !isLoading,
                        accentColor = if (isCreateMode) NeonMagenta else NeonCyan,
                        secondaryAccent = if (isCreateMode) NeonCyan else NeonMagenta,
                        faceColor = if (isCreateMode) NeonMagenta else NeonCyan,
                        glowIntensity = glowIntensity,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("auth_submit_button")
                    ) {
                        if (isLoading) {
                            CircularProgressIndicator(
                                modifier = Modifier.size(20.dp),
                                strokeWidth = 2.dp,
                                color = CyberVoid
                            )
                        } else {
                            Text(
                                text = if (isCreateMode) "CONTINUE TO PROFILE SETUP" else "LOG IN",
                                color = CyberVoid,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Text(
                        text = "Stored securely on this device using salted PBKDF2 password hashing.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        }
    }
}
