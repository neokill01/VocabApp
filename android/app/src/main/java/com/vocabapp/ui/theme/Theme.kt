package com.vocabapp.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val LightColorScheme =
    lightColorScheme(
        primary = Blue700,
        onPrimary = androidx.compose.ui.graphics.Color.White,
        primaryContainer = Blue100,
        secondary = Orange500,
        onSecondary = androidx.compose.ui.graphics.Color.White,
        background = Gray50,
        surface = androidx.compose.ui.graphics.Color.White,
        onBackground = Gray900,
        onSurface = Gray900,
        error = Red500,
    )

private val DarkColorScheme =
    darkColorScheme(
        primary = Blue500,
        onPrimary = androidx.compose.ui.graphics.Color.White,
        primaryContainer = DarkBlue900,
        secondary = Orange500,
        onSecondary = androidx.compose.ui.graphics.Color.White,
        background = DarkGray900,
        surface = DarkGray800,
        onBackground = Gray100,
        onSurface = Gray100,
        error = Red500,
    )

@Composable
fun VocabAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit,
) {
    val colorScheme =
        when {
            dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
                val context = LocalContext.current
                if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
            }
            darkTheme -> DarkColorScheme
            else -> LightColorScheme
        }

    MaterialTheme(
        colorScheme = colorScheme,
        content = content,
    )
}
