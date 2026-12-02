package com.example.escaladeobreiros.utils

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember

@Composable
actual fun rememberShareLauncher(): (String) -> Unit {
    return remember {
        { texto ->
            // Desktop share implementation
        }
    }
}
