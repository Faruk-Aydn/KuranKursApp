package com.example.kurankursapp.ui.screens

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.*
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterScreen(
    onBack: () -> Unit,
    onRegister: (String, String, String, String) -> Unit, // firstName, lastName, email, password
) {
    var firstName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var confirm by remember { mutableStateOf("") }

    // YENİ: Alan bazlı hata yönetimi
    var firstNameError by remember { mutableStateOf<String?>(null) }
    var lastNameError by remember { mutableStateOf<String?>(null) }
    var emailError by remember { mutableStateOf<String?>(null) }
    var passwordError by remember { mutableStateOf<String?>(null) }
    var confirmPasswordError by remember { mutableStateOf<String?>(null) }

    var isPasswordVisible by remember { mutableStateOf(false) }
    var isConfirmPasswordVisible by remember { mutableStateOf(false) }

    val isValid = firstName.isNotBlank() && lastName.isNotBlank() &&
            email.isNotBlank() && password.length >= 6 && password == confirm

    // --- YENİ: Animasyon Durumları ---
    var animationPlayed by remember { mutableStateOf(false) }
    val alphaAnimHeader by animateFloatAsState(targetValue = if (animationPlayed) 1f else 0f, animationSpec = tween(600, delayMillis = 200))
    val offsetYAnimHeader by animateDpAsState(targetValue = if (animationPlayed) 0.dp else 20.dp, animationSpec = tween(600, delayMillis = 200))
    val alphaAnimFields by animateFloatAsState(targetValue = if (animationPlayed) 1f else 0f, animationSpec = tween(600, delayMillis = 400))
    val offsetYAnimFields by animateDpAsState(targetValue = if (animationPlayed) 0.dp else 20.dp, animationSpec = tween(600, delayMillis = 400))

    LaunchedEffect(Unit) {
        animationPlayed = true
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Hesap Oluştur") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Geri")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 24.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(Modifier.height(16.dp))

            // --- YENİ: Başlık Bölümü ---
            Column(
                modifier = Modifier
                    .alpha(alphaAnimHeader)
                    .offset(y = offsetYAnimHeader)
            ) {
                Text(
                    text = "Yeni Hesap Oluşturun",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = "Başlamak için bilgilerinizi girin.",
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            Spacer(Modifier.height(32.dp))

            // --- YENİ: Geliştirilmiş Form Alanları ---
            Column(
                modifier = Modifier
                    .alpha(alphaAnimFields)
                    .offset(y = offsetYAnimFields)
            ) {
                OutlinedTextField(value = firstName, onValueChange = { firstName = it; firstNameError = null }, label = { Text("Ad") }, leadingIcon = { Icon(Icons.Outlined.Person, contentDescription = null) }, singleLine = true, modifier = Modifier.fillMaxWidth(), isError = firstNameError != null, supportingText = { if(firstNameError != null) Text(firstNameError!!) })
                Spacer(Modifier.height(16.dp))
                OutlinedTextField(value = lastName, onValueChange = { lastName = it; lastNameError = null }, label = { Text("Soyad") }, leadingIcon = { Icon(Icons.Outlined.Person, contentDescription = null) }, singleLine = true, modifier = Modifier.fillMaxWidth(), isError = lastNameError != null, supportingText = { if(lastNameError != null) Text(lastNameError!!) })
                Spacer(Modifier.height(16.dp))
                OutlinedTextField(value = email, onValueChange = { email = it; emailError = null }, label = { Text("E-posta") }, leadingIcon = { Icon(Icons.Outlined.Email, contentDescription = null) }, singleLine = true, modifier = Modifier.fillMaxWidth(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email), isError = emailError != null, supportingText = { if(emailError != null) Text(emailError!!) })
                Spacer(Modifier.height(16.dp))
                OutlinedTextField(value = password, onValueChange = { password = it; passwordError = null }, label = { Text("Şifre") }, leadingIcon = { Icon(Icons.Outlined.Lock, contentDescription = null) }, singleLine = true, visualTransformation = if (isPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password), trailingIcon = { IconButton(onClick = { isPasswordVisible = !isPasswordVisible }) { Icon(if (isPasswordVisible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility, "Şifre görünürlüğü") } }, modifier = Modifier.fillMaxWidth(), isError = passwordError != null, supportingText = { if(passwordError != null) Text(passwordError!!) })
                Spacer(Modifier.height(16.dp))
                OutlinedTextField(value = confirm, onValueChange = { confirm = it; confirmPasswordError = null }, label = { Text("Şifre Tekrar") }, leadingIcon = { Icon(Icons.Outlined.Lock, contentDescription = null) }, singleLine = true, visualTransformation = if (isConfirmPasswordVisible) VisualTransformation.None else PasswordVisualTransformation(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password), trailingIcon = { IconButton(onClick = { isConfirmPasswordVisible = !isConfirmPasswordVisible }) { Icon(if (isConfirmPasswordVisible) Icons.Outlined.VisibilityOff else Icons.Outlined.Visibility, "Şifre görünürlüğü") } }, modifier = Modifier.fillMaxWidth(), isError = confirmPasswordError != null, supportingText = { if(confirmPasswordError != null) Text(confirmPasswordError!!) })
            }

            Spacer(Modifier.height(32.dp))

            Button(
                onClick = {
                    // YENİ: Alan bazlı hata kontrolü
                    if (firstName.isBlank()) firstNameError = "Ad boş olamaz."
                    else if (lastName.isBlank()) lastNameError = "Soyad boş olamaz."
                    else if (email.isBlank()) emailError = "E-posta boş olamaz."
                    else if (password.length < 6) passwordError = "Şifre en az 6 karakter olmalı."
                    else if (password != confirm) confirmPasswordError = "Şifreler uyuşmuyor."
                    else {
                        onRegister(firstName.trim(), lastName.trim(), email.trim(), password)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .alpha(alphaAnimFields)
            ) {
                Text("Kayıt Ol", style = MaterialTheme.typography.bodyLarge)
            }

            Spacer(Modifier.weight(1f))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 16.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Zaten bir hesabınız var mı?", style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.width(4.dp))
                TextButton(onClick = onBack) {
                    Text("Giriş Yapın", fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}