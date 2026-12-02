package com.example.escaladeobreiros.escala.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember

@Composable
actual fun rememberFilePicker(
    onFilePicked: (String) -> Unit
): () -> Unit {
    return remember {
        {
            // Implementation for Desktop
        }
    }
}
