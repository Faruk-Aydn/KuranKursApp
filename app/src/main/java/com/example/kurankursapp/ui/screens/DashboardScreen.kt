package com.example.kurankursapp.ui.screens

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun DashboardScreen(
    displayName: String?,
    onAddStudentClick: () -> Unit,
    onStudentsClick: () -> Unit,
    onAttendanceClick: () -> Unit,
    onStatsClick: () -> Unit,
    onLogout: () -> Unit
) {
    val colors = MaterialTheme.colorScheme

    // --- Animasyon Durumları ---
    var animationPlayed by remember { mutableStateOf(false) }

    // Her bir grup için animasyon değerlerini hesapla
    val alphaAnim1 by animateFloatAsState(
        targetValue = if (animationPlayed) 1f else 0f,
        animationSpec = tween(durationMillis = 300, delayMillis = 100), label = ""
    )
    val offsetYAnim1 by animateDpAsState(
        targetValue = if (animationPlayed) 0.dp else 30.dp,
        animationSpec = tween(durationMillis = 300, delayMillis = 100), label = ""
    )

    val alphaAnim2 by animateFloatAsState(
        targetValue = if (animationPlayed) 1f else 0f,
        animationSpec = tween(durationMillis = 300, delayMillis = 250), label = ""
    )
    val offsetYAnim2 by animateDpAsState(
        targetValue = if (animationPlayed) 0.dp else 30.dp,
        animationSpec = tween(durationMillis = 300, delayMillis = 250), label = ""
    )

    val alphaAnim3 by animateFloatAsState(
        targetValue = if (animationPlayed) 1f else 0f,
        animationSpec = tween(durationMillis = 300, delayMillis = 400), label = ""
    )
    val offsetYAnim3 by animateDpAsState(
        targetValue = if (animationPlayed) 0.dp else 30.dp,
        animationSpec = tween(durationMillis = 300, delayMillis = 400), label = ""
    )

    val alphaAnimButton by animateFloatAsState(
        targetValue = if (animationPlayed) 1f else 0f,
        animationSpec = tween(durationMillis = 300, delayMillis = 500), label = ""
    )

    LaunchedEffect(Unit) {
        animationPlayed = true
    }

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = colors.background
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 24.dp)
        ) {
            // YENİ: Başlığı aşağı itmek için boşluk eklendi.
            Spacer(Modifier.height(16.dp))

            // --- Başlık Bölümü ---
            Text(
                text = "Hoş Geldin,",
                style = MaterialTheme.typography.headlineSmall,
                color = colors.onSurface.copy(alpha = 0.7f)
            )
            Text(
                text = displayName?.takeIf { it.isNotBlank() }?.let { formatDisplayName(it) } ?: "Öğretmen",
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                color = colors.onSurface
            )
            Spacer(Modifier.height(24.dp))

            // --- Grid Bölümü ---

            // 1. Satır: İkili kartlar
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .alpha(alphaAnim1)
                    .offset(y = offsetYAnim1),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                DashboardTile(
                    title = "Öğrenci Ekle",
                    onClick = onAddStudentClick,
                    modifier = Modifier.weight(1f),
                    icon = { Icon(Icons.Outlined.PersonAdd, contentDescription = null, modifier = Modifier.size(36.dp)) }
                )
                DashboardTile(
                    title = "Öğrenciler",
                    subtitle = "Tüm Liste",
                    onClick = onStudentsClick,
                    modifier = Modifier.weight(1f),
                    icon = { Icon(Icons.Outlined.Groups, contentDescription = null, modifier = Modifier.size(36.dp)) }
                )
            }
            Spacer(Modifier.height(16.dp))

            // 2. Öne Çıkan Kart: Yoklama
            FeaturedDashboardTile(
                title = "Bugünün Yoklaması",
                subtitle = "Dersi başlatmak ve yoklamayı almak için dokunun.",
                onClick = onAttendanceClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .alpha(alphaAnim2)
                    .offset(y = offsetYAnim2)
            )
            Spacer(Modifier.height(16.dp))

            // 3. Son Tekli Kart: İstatistik
            DashboardTile(
                title = "İstatistik",
                subtitle = "Genel Durum",
                onClick = onStatsClick,
                modifier = Modifier
                    .fillMaxWidth()
                    .alpha(alphaAnim3)
                    .offset(y = offsetYAnim3),
                icon = { Icon(Icons.Outlined.Leaderboard, contentDescription = null, modifier = Modifier.size(36.dp)) }
            )

            Spacer(Modifier.weight(1f))

            // --- Çıkış Butonu ---
            OutlinedButton(
                onClick = onLogout,
                modifier = Modifier
                    .fillMaxWidth()
                    .alpha(alphaAnimButton),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, colors.error),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = colors.error)
            ) {
                Icon(Icons.Outlined.Logout, contentDescription = "Çıkış Yap", modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text("Güvenli Çıkış Yap", fontWeight = FontWeight.SemiBold, fontSize = 16.sp)
            }
        }
    }
}

private fun formatDisplayName(name: String): String {
    return name.split(" ").joinToString(" ") { it.replaceFirstChar { char -> char.uppercase() } }
}

@Composable
private fun DashboardTile(
    title: String,
    subtitle: String? = null,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: (@Composable () -> Unit)? = null
) {
    val colors = MaterialTheme.colorScheme
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.97f else 1f,
        label = "scaleAnimation"
    )

    Card(
        modifier = modifier
            .scale(scale)
            .height(150.dp)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onClick()
                }
            ),
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        colors = CardDefaults.cardColors(
            containerColor = colors.surfaceVariant
        ),
        border = BorderStroke(1.dp, colors.outline.copy(alpha = 0.2f))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (icon != null) {
                CompositionLocalProvider(LocalContentColor provides colors.primary) {
                    icon()
                }
                Spacer(Modifier.height(12.dp))
            }
            Text(
                text = title,
                color = colors.onSurface,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                fontSize = 16.sp
            )
            if (subtitle != null) {
                Spacer(Modifier.height(4.dp))
                Text(
                    text = subtitle,
                    color = colors.onSurfaceVariant,
                    fontSize = 12.sp,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

@Composable
fun FeaturedDashboardTile(
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.98f else 1f,
        label = "featuredScaleAnimation"
    )

    Card(
        modifier = modifier
            .scale(scale)
            .height(130.dp)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    onClick()
                }
            ),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = colors.surfaceContainer
        ),
        border = BorderStroke(1.dp, colors.primary.copy(alpha = 0.4f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = title,
                    color = colors.onSurface,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = subtitle,
                    color = colors.onSurfaceVariant,
                    fontSize = 14.sp,
                    lineHeight = 18.sp
                )
            }
            Spacer(Modifier.width(16.dp))
            Icon(
                Icons.Outlined.FactCheck,
                contentDescription = null,
                modifier = Modifier.size(48.dp),
                tint = colors.primary
            )
        }
    }
}