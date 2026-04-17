package com.example.itinera.presentation.screens

import android.util.Patterns
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.itinera.R
import com.example.itinera.presentation.viewmodel.ThemeViewModel
import com.example.itinera.ui.theme.OffBlack
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AuthScreen(
    themeViewModel: ThemeViewModel,
    onAuthenticated: () -> Unit,
    onNavigateToRegistration: () -> Unit
) {
    val uiState by themeViewModel.uiState.collectAsState()
    val scope = rememberCoroutineScope()

    var email by rememberSaveable { mutableStateOf(uiState.userProfile.email) }
    var password by rememberSaveable { mutableStateOf("") }
    var emailError by rememberSaveable { mutableStateOf<String?>(null) }
    var passwordError by rememberSaveable { mutableStateOf<String?>(null) }
    var authError by rememberSaveable { mutableStateOf<String?>(null) }
    var forgotMessage by rememberSaveable { mutableStateOf<String?>(null) }
    var isLoading by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(uiState.userProfile.email) {
        if (email.isBlank() && uiState.userProfile.email.isNotBlank()) {
            email = uiState.userProfile.email
        }
    }

    GradientScaffold(
        destination = null,
        modifier = Modifier.fillMaxSize()
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 28.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 20.dp)
                    .shadow(
                        elevation = 20.dp,
                        shape = RoundedCornerShape(32.dp),
                        spotColor = Color(0x33003049),
                        ambientColor = Color(0x11003049)
                    )
                    .clip(RoundedCornerShape(32.dp))
                    .border(1.dp, Color.White.copy(alpha = 0.5f), RoundedCornerShape(32.dp))
            ) {
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(Color(0xFFFAEBE6).copy(alpha = 0.25f))
                )

                Column(
                    modifier = Modifier.padding(horizontal = 28.dp, vertical = 38.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.itinera_logo),
                        contentDescription = "Itinera Logo",
                        modifier = Modifier
                            .size(100.dp)
                            .shadow(8.dp, RoundedCornerShape(20.dp), spotColor = Color(0x55000000))
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color.White.copy(alpha = 0.9f))
                            .padding(10.dp),
                        contentScale = ContentScale.Fit
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text = "Welcome back",
                        fontSize = 28.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color(0xFF1D263B)
                    )
                    Text(
                        text = "Continue your journey \u2708\uFE0F",
                        fontSize = 16.sp,
                        color = Color(0xFF34455E),
                        fontWeight = FontWeight.Medium
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    GlowingTextField(
                        value = email,
                        onValueChange = {
                            email = it
                            emailError = null
                            authError = null
                            forgotMessage = null
                        },
                        label = "Email",
                        keyboardType = KeyboardType.Email,
                        enabled = !isLoading,
                        errorMessage = emailError
                    )

                    GlowingTextField(
                        value = password,
                        onValueChange = {
                            password = it
                            passwordError = null
                            authError = null
                        },
                        label = "Password",
                        isPassword = true,
                        enabled = !isLoading,
                        errorMessage = passwordError
                    )

                    TextButton(
                        onClick = {
                            forgotMessage = when {
                                email.isBlank() -> "Enter your email first to receive reset instructions."
                                !Patterns.EMAIL_ADDRESS.matcher(email.trim()).matches() -> "Enter a valid email to receive reset instructions."
                                else -> "Password reset instructions sent to ${email.trim()}."
                            }
                        },
                        enabled = !isLoading,
                        modifier = Modifier.align(Alignment.End)
                    ) {
                        Text(
                            "Forgot password?",
                            color = Color(0xFF0077B6),
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }

                    forgotMessage?.let { message ->
                        Text(
                            text = message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF1D3557),
                            textAlign = TextAlign.Center
                        )
                    }

                    authError?.let { message ->
                        Text(
                            text = message,
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.error,
                            textAlign = TextAlign.Center
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Button(
                        onClick = {
                            val trimmedEmail = email.trim()
                            val enteredPassword = password

                            emailError = when {
                                trimmedEmail.isBlank() -> "Email is required."
                                !Patterns.EMAIL_ADDRESS.matcher(trimmedEmail).matches() -> "Enter a valid email address."
                                else -> null
                            }
                            passwordError = when {
                                enteredPassword.isBlank() -> "Password is required."
                                else -> null
                            }

                            if (emailError != null || passwordError != null) {
                                authError = null
                                return@Button
                            }

                            authError = null
                            forgotMessage = null
                            isLoading = true

                            scope.launch {
                                val result = themeViewModel.login(trimmedEmail, enteredPassword)
                                isLoading = false
                                if (result.success) {
                                    onAuthenticated()
                                } else {
                                    authError = result.message
                                }
                            }
                        },
                        enabled = !isLoading,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(60.dp)
                            .shadow(12.dp, RoundedCornerShape(18.dp), spotColor = Color(0x660077B6)),
                        shape = RoundedCornerShape(18.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
                        contentPadding = PaddingValues()
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    brush = Brush.horizontalGradient(
                                        colors = listOf(
                                            Color(0xFFE9C46A),
                                            Color(0xFF2A9D8F),
                                            Color(0xFF0077B6)
                                        )
                                    )
                                ),
                            contentAlignment = Alignment.Center
                        ) {
                            if (isLoading) {
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(20.dp),
                                        color = Color.White,
                                        strokeWidth = 2.dp
                                    )
                                    Text(
                                        text = "Signing In...",
                                        color = Color.White,
                                        fontSize = 18.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            } else {
                                Text(
                                    text = "Sign In",
                                    color = Color.White,
                                    fontSize = 19.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }

                    if (!uiState.hasRegisteredAccount) {
                        Text(
                            text = "No account found yet. Create one to unlock your dashboard.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFF34455E),
                            textAlign = TextAlign.Center
                        )
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "New around here?",
                            fontSize = 15.sp,
                            color = Color(0xFF34455E),
                            fontWeight = FontWeight.Medium
                        )
                        Spacer(modifier = Modifier.size(6.dp))
                        Text(
                            text = "Create account",
                            fontSize = 15.sp,
                            color = Color(0xFFE76F51),
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.clickable(enabled = !isLoading) {
                                forgotMessage = null
                                authError = null
                                onNavigateToRegistration()
                            }
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GlowingTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    isPassword: Boolean = false,
    keyboardType: KeyboardType = if (isPassword) KeyboardType.Password else KeyboardType.Text,
    enabled: Boolean = true,
    errorMessage: String? = null
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isFocused by interactionSource.collectIsFocusedAsState()
    val isError = errorMessage != null
    val fieldShape = RoundedCornerShape(20.dp)
    val borderColor = when {
        isError -> MaterialTheme.colorScheme.error
        isFocused -> Color(0xFF00B4D8)
        else -> Color.White.copy(alpha = 0.5f)
    }

    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .then(
                    if (isFocused && !isError) {
                        Modifier.shadow(
                            elevation = 16.dp,
                            shape = fieldShape,
                            ambientColor = Color(0xFF00B4D8),
                            spotColor = Color(0xFF00B4D8)
                        )
                    } else {
                        Modifier
                    }
                )
                .border(
                    width = if (isFocused || isError) 2.dp else 1.dp,
                    color = borderColor,
                    shape = fieldShape
                )
        ) {
            OutlinedTextField(
                value = value,
                onValueChange = onValueChange,
                modifier = Modifier.fillMaxWidth(),
                label = { Text(label, fontWeight = if (isFocused) FontWeight.Bold else FontWeight.Medium) },
                interactionSource = interactionSource,
                visualTransformation = if (isPassword) PasswordVisualTransformation() else androidx.compose.ui.text.input.VisualTransformation.None,
                keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(keyboardType = keyboardType),
                enabled = enabled,
                isError = isError,
                shape = fieldShape,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedContainerColor = Color.White.copy(alpha = 0.85f),
                    unfocusedContainerColor = Color.White.copy(alpha = 0.6f),
                    disabledContainerColor = Color.White.copy(alpha = 0.45f),
                    errorContainerColor = Color.White.copy(alpha = 0.85f),
                    focusedBorderColor = Color.Transparent,
                    unfocusedBorderColor = Color.Transparent,
                    disabledBorderColor = Color.Transparent,
                    errorBorderColor = Color.Transparent,
                    cursorColor = Color(0xFF0077B6),
                    focusedLabelColor = Color(0xFF0077B6),
                    unfocusedLabelColor = Color(0xFF455A64),
                    errorLabelColor = MaterialTheme.colorScheme.error,
                    focusedTextColor = OffBlack,
                    unfocusedTextColor = OffBlack,
                    disabledTextColor = OffBlack.copy(alpha = 0.7f),
                    errorTextColor = OffBlack
                ),
                singleLine = true
            )
        }

        errorMessage?.let {
            Text(
                text = it,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.error
            )
        }
    }
}
