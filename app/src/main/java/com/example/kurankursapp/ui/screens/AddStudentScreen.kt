package com.example.kurankursapp.ui.screens

import android.graphics.Bitmap
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import com.example.kurankursapp.data.entity.Student
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.kurankursapp.util.ImageUtils
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddStudentScreen(
    onBack: () -> Unit,
    onSave: (Student) -> Unit,
) {
    val colors = MaterialTheme.colorScheme
    var firstName by remember { mutableStateOf("") }
    var lastName by remember { mutableStateOf("") }
    var clazz by remember { mutableStateOf("") }
    var guardianName by remember { mutableStateOf("") }
    var guardianPhone by remember { mutableStateOf("") }
    var tcKimlik by remember { mutableStateOf("") }

    var firstNameError by remember { mutableStateOf<String?>(null) }
    var lastNameError by remember { mutableStateOf<String?>(null) }
    var clazzError by remember { mutableStateOf<String?>(null) }

    var photoBase64 by remember { mutableStateOf<String?>(null) }
    var previewBitmap by remember { mutableStateOf<Bitmap?>(null) }
    val context = LocalContext.current

    // --- YENİ: Durumlar ---
    val coroutineScope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }
    var isLoading by remember { mutableStateOf(false) }
    var animationPlayed by remember { mutableStateOf(false) }

    // --- YENİ: Animasyon Değerleri ---
    val animDelay = 150 // Animasyonlar arası gecikme
    val animDuration = 400
    val alphaAnim1 by animateFloatAsState(targetValue = if (animationPlayed) 1f else 0f, animationSpec = tween(animDuration, delayMillis = animDelay * 1))
    val offsetYAnim1 by animateDpAsState(targetValue = if (animationPlayed) 0.dp else 20.dp, animationSpec = tween(animDuration, delayMillis = animDelay * 1))
    // ... (diğer elemanlar için de benzer animasyonlar)
    val alphaAnim2 by animateFloatAsState(targetValue = if (animationPlayed) 1f else 0f, animationSpec = tween(animDuration, delayMillis = animDelay * 2))
    val offsetYAnim2 by animateDpAsState(targetValue = if (animationPlayed) 0.dp else 20.dp, animationSpec = tween(animDuration, delayMillis = animDelay * 2))

    val alphaAnim3 by animateFloatAsState(targetValue = if (animationPlayed) 1f else 0f, animationSpec = tween(animDuration, delayMillis = animDelay * 3))
    val offsetYAnim3 by animateDpAsState(targetValue = if (animationPlayed) 0.dp else 20.dp, animationSpec = tween(animDuration, delayMillis = animDelay * 3))

    val alphaAnimButton by animateFloatAsState(targetValue = if (animationPlayed) 1f else 0f, animationSpec = tween(animDuration, delayMillis = animDelay * 4))


    // YENİ: Ekran açıldığında animasyonu bir kez başlat
    LaunchedEffect(Unit) {
        animationPlayed = true
    }

    var showPickerSheet by remember { mutableStateOf(false) }
    val sheetState = rememberModalBottomSheetState()

    val galleryLauncher = rememberLauncherForActivityResult(ActivityResultContracts.GetContent()) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.openInputStream(uri)?.use { stream ->
                    val bytes = stream.readBytes()
                    val bmp = ImageUtils.decodeBitmapCorrectOrientation(bytes)
                    previewBitmap = bmp
                    photoBase64 = ImageUtils.bitmapToBase64(bmp)
                }
            } catch (_: Exception) {}
        }
    }
    val cameraLauncher = rememberLauncherForActivityResult(ActivityResultContracts.TakePicturePreview()) { bmp: Bitmap? ->
        if (bmp != null) {
            previewBitmap = bmp
            photoBase64 = ImageUtils.bitmapToBase64(bmp)
        }
    }

    val isValid = firstName.isNotBlank() && lastName.isNotBlank() && clazz.isNotBlank()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Öğrenci Ekle") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Geri")
                    }
                }
            )
        },
        // YENİ: Snackbar'ı Scaffold'a ekliyoruz
        snackbarHost = { SnackbarHost(snackbarHostState) },
        containerColor = colors.surface
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(Modifier.height(24.dp))

            Box(modifier = Modifier.alpha(alphaAnim1).offset(y = offsetYAnim1)) {
                ProfileImagePicker(
                    bitmap = previewBitmap,
                    onClick = { showPickerSheet = true }
                )
            }

            Spacer(Modifier.height(24.dp))

            // DEĞİŞTİ: TextFields'ları animasyon için grupladık
            Column(modifier = Modifier.alpha(alphaAnim2).offset(y = offsetYAnim2)) {
                OutlinedTextField(value = firstName, onValueChange = { firstName = it; firstNameError = null }, label = { Text("Ad") }, leadingIcon = { Icon(Icons.Outlined.Person, contentDescription = null) }, singleLine = true, modifier = Modifier.fillMaxWidth(), isError = firstNameError != null, supportingText = { if (firstNameError != null) Text(firstNameError!!) }, keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Next))
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(value = lastName, onValueChange = { lastName = it; lastNameError = null }, label = { Text("Soyad") }, leadingIcon = { Icon(Icons.Outlined.Person, contentDescription = null) }, singleLine = true, modifier = Modifier.fillMaxWidth(), isError = lastNameError != null, supportingText = { if (lastNameError != null) Text(lastNameError!!) }, keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Next))
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(value = clazz, onValueChange = { clazz = it; clazzError = null }, label = { Text("Sınıf") }, leadingIcon = { Icon(Icons.Outlined.School, contentDescription = null) }, singleLine = true, modifier = Modifier.fillMaxWidth(), isError = clazzError != null, supportingText = { if (clazzError != null) Text(clazzError!!) }, keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences, imeAction = ImeAction.Next))
            }

            Spacer(Modifier.height(12.dp))

            Column(modifier = Modifier.alpha(alphaAnim3).offset(y = offsetYAnim3)) {
                OutlinedTextField(value = guardianName, onValueChange = { guardianName = it }, label = { Text("Veli Adı (opsiyonel)") }, leadingIcon = { Icon(Icons.Outlined.SupervisorAccount, contentDescription = null) }, singleLine = true, modifier = Modifier.fillMaxWidth(), keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Next))
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = guardianPhone,
                    onValueChange = { guardianPhone = it.filter { ch -> ch.isDigit() }.take(11) },
                    label = { Text("Veli Telefonu (opsiyonel)") },
                    leadingIcon = { Icon(Icons.Outlined.Phone, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done)
                )
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = tcKimlik,
                    onValueChange = { tcKimlik = it.filter { ch -> ch.isDigit() }.take(11) },
                    label = { Text("T.C. Kimlik No (opsiyonel)") },
                    leadingIcon = { Icon(Icons.Outlined.AssignmentInd, contentDescription = null) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done)
                )
            }


            Spacer(Modifier.weight(1f))

            Box(modifier = Modifier.alpha(alphaAnimButton)) {
                Button(
                    onClick = {
                        if (isLoading) return@Button // Yükleme sırasında tekrar tıklamayı engelle

                        // Hata kontrolleri
                        if (firstName.isBlank()) { firstNameError = "Ad boş olamaz."; return@Button }
                        if (lastName.isBlank()) { lastNameError = "Soyad boş olamaz."; return@Button }
                        if (clazz.isBlank()) { clazzError = "Sınıf boş olamaz."; return@Button }

                        // Öğrenci nesnesini oluştur ve kaydet
                        val student = Student(
                            name = "$firstName $lastName".trim(),
                            clazz = clazz,
                            contactInfo = guardianName.takeIf { it.isNotBlank() },
                            parentPhone = guardianPhone.ifBlank { "" },
                            photoBase64 = photoBase64,
                            tcKimlikNo = tcKimlik.takeIf { it.isNotBlank() }
                        )
                        onSave(student)
                        onBack() // İşlem tamamlandıktan sonra geri dön
                    },
                    enabled = isValid && !isLoading, // DEĞİŞTİ: Yükleme sırasında butonu pasif yap
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 16.dp)
                        .height(50.dp)
                ) {
                    // YENİ: Yükleme durumuna göre buton içeriğini değiştir
                    if (isLoading) {
                        CircularProgressIndicator(
                            color = MaterialTheme.colorScheme.onPrimary,
                            strokeWidth = 3.dp,
                            modifier = Modifier.size(24.dp)
                        )
                    } else {
                        Text("Kaydet", style = MaterialTheme.typography.bodyLarge)
                    }
                }
            }
        }
    }

    if (showPickerSheet) {
        ModalBottomSheet(onDismissRequest = { showPickerSheet = false }, sheetState = sheetState) {
            Column(modifier = Modifier.padding(bottom = 32.dp)) {
                ListItem(headlineContent = { Text("Kamerayı Kullan") }, leadingContent = { Icon(Icons.Outlined.PhotoCamera, contentDescription = null) }, modifier = Modifier.clickable { coroutineScope.launch { sheetState.hide() }.invokeOnCompletion { cameraLauncher.launch(null); showPickerSheet = false } })
                ListItem(headlineContent = { Text("Galeriden Seç") }, leadingContent = { Icon(Icons.Outlined.PhotoLibrary, contentDescription = null) }, modifier = Modifier.clickable { coroutineScope.launch { sheetState.hide() }.invokeOnCompletion { galleryLauncher.launch("image/*"); showPickerSheet = false } })
            }
        }
    }
}

@Composable
private fun ProfileImagePicker(bitmap: Bitmap?, onClick: () -> Unit) {
    val colors = MaterialTheme.colorScheme
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(targetValue = if (isPressed) 0.95f else 1f, label = "scale")

    Box(
        modifier = Modifier.size(120.dp).scale(scale).clip(CircleShape).background(colors.secondaryContainer).clickable(interactionSource = interactionSource, indication = null, onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        if (bitmap != null) {
            Image(bitmap = bitmap.asImageBitmap(), contentDescription = "Profil Fotoğrafı", contentScale = ContentScale.Crop, modifier = Modifier.fillMaxSize())
        } else {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(Icons.Outlined.AddAPhoto, contentDescription = "Fotoğraf Ekle", modifier = Modifier.size(32.dp), tint = colors.onSecondaryContainer)
                Spacer(Modifier.height(4.dp))
                Text("Fotoğraf Ekle", style = MaterialTheme.typography.bodyMedium, color = colors.onSecondaryContainer)
            }
        }
    }
}