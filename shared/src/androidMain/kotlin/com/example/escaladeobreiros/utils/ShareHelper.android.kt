package com.example.escaladeobreiros.utils

import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

@Composable
actual fun rememberShareLauncher(): (String) -> Unit {
    val context = LocalContext.current
    return remember(context) {
        { texto ->
            val sendIntent = Intent().apply {
                action = Intent.ACTION_SEND
                putExtra(Intent.EXTRA_TEXT, texto)
                type = "text/plain"
            }
            val shareIntent = Intent.createChooser(sendIntent, "Compartilhar Código da Igreja")
            context.startActivity(shareIntent)
        }
    }
}
