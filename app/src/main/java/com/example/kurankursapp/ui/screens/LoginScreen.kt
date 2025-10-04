package com.example.kurankursapp.ui.screens

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp

@Composable
fun LoginScreen(
    onLogin: (String, String) -> Unit,
    onNavigateRegister: () -> Unit,
    errorMessage: String? = null,
    onClearError: () -> Unit = {},
) {
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isPasswordVisible by remember { mutableStateOf(false) }
    var localError by remember { mutableStateOf<String?>(null) }

    val isValid = email.isNotBlank() && password.length >= 6
    val combinedError = localError ?: errorMessage
    val colors = MaterialTheme.colorScheme

    // Animasyon durumları
    var animationPlayed by remember { mutableStateOf(false) }
    val alphaAnimHeader by animateFloatAsState(targetValue = if (animationPlayed) 1f else 0f, animationSpec = tween(600, delayMillis = 200))
    val offsetYAnimHeader by animateDpAsState(targetValue = if (animationPlayed) 0.dp else 20.dp, animationSpec = tween(600, delayMillis = 200))
    val alphaAnimFields by animateFloatAsState(targetValue = if (animationPlayed) 1f else 0f, animationSpec = tween(600, delayMillis = 400))
    val offsetYAnimFields by animateDpAsState(targetValue = if (animationPlayed) 0.dp else 20.dp, animationSpec = tween(600, delayMillis = 400))
    val alphaAnimButtons by animateFloatAsState(targetValue = if (animationPlayed) 1f else 0f, animationSpec = tween(600, delayMillis = 600))

    LaunchedEffect(Unit) { animationPlayed = true }

    Scaffold(containerColor = colors.background) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(Modifier.height(64.dp))

            // Başlık
            Column(
                modifier = Modifier
                    .alpha(alphaAnimHeader)
                    .offset(y = offsetYAnimHeader)
            ) {
                Text(
                    text = "Tekrar Hoş Geldiniz",
                    style = MaterialTheme.typography.headlineLarge,
                    fontWeight = FontWeight.Bold,
                    color = colors.onBackground
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Bilgilerinizle devam edin.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.onSurfaceVariant
                )
            }

            Spacer(Modifier.height(48.dp))

            // Form Alanları
            Column(
                modifier = Modifier
                    .alpha(alphaAnimFields)
                    .offset(y = offsetYAnimFields)
            ) {
                OutlinedTextField(
                    value = email,
                    onValueChange = { email = it; localError = null; onClearError() },
                    label = { Text("E-posta") },
                    leadingIcon = { Icon(Icons.Outlined.Email, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                )
                Spacer(Modifier.height(16.dp))
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it; localError = null; onClearError() },
                    label = { Text("Şifre") },
                    leadingIcon = { Icon(Icons.Outlined.Lock, contentDescription = null) },
                    singleLine = true,
                    visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    trailingIcon = {
                        IconButton(onClick = { isPasswordVisible = !isPasswordVisible }) {
                            Icon(
                                imageVector = if (isPasswordVisible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility,
                                contentDescription = "Şifreyi göster/gizle"
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    isError = combinedError != null,
                    supportingText = { if (combinedError != null) Text(combinedError!!) }
                )
            }

            Spacer(Modifier.height(32.dp))

            // Butonlar
            Column(
                modifier = Modifier
                    .alpha(alphaAnimButtons)
            ) {
                Button(
                    onClick = {
                        if (!isValid) {
                            localError = "E-posta ve şifre alanları doğru doldurulmalıdır."
                        } else {
                            localError = null
                            onClearError()
                            onLogin(email.trim(), password)
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                ) {
                    Text("Giriş Yap", style = MaterialTheme.typography.bodyLarge)
                }
            }

            Spacer(Modifier.weight(1f))

            // Kayıt yönlendirme
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp)
                    .alpha(alphaAnimButtons),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Hesabınız yok mu?", style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.width(4.dp))
                TextButton(onClick = onNavigateRegister) {
                    Text("Kayıt Olun", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}