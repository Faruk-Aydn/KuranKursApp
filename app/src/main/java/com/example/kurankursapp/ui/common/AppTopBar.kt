package com.example.kurankursapp.ui.common

import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.text.style.TextOverflow

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppTopBar(
    title: String,
    onBack: (() -> Unit)? = null,
    actions: @Composable () -> Unit = {}
) {
    val colors = MaterialTheme.colorScheme
    TopAppBar(
        title = { Text(title, color = colors.onSurface, maxLines = 1, overflow = TextOverflow.Ellipsis) },
        navigationIcon = {
            if (onBack != null) {
                TextButton(onClick = onBack) { Text("Geri") }
            }
        },
        actions = { actions() }
    )
}
