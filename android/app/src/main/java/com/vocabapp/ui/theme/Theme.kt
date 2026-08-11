package com.vocabapp.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

// ══════════════════════════════════════════════════════════════════
// VocabApp - 词汇星球主题 (Vocabulary Planet Theme)
// ══════════════════════════════════════════════════════════════════

private val LightColorScheme =
    lightColorScheme(
        // 主色调 - 宇宙紫
        primary = CosmicPurple,
        onPrimary = Color.White,
        primaryContainer = CosmicPurpleLight,
        onPrimaryContainer = CosmicPurpleDark,
        
        // 辅助色 - 日落橙
        secondary = SunsetOrange,
        onSecondary = Color.White,
        secondaryContainer = SunsetOrangeLight,
        onSecondaryContainer = SunsetOrangeDark,
        
        // 第三色 - 星辰蓝
        tertiary = StarBlue,
        onTertiary = Color.White,
        tertiaryContainer = StarBlueLight,
        onTertiaryContainer = StarBlueDark,
        
        // 背景
        background = CosmicPaper,
        onBackground = Space900,
        
        // 表面
        surface = CosmicWhite,
        onSurface = Space900,
        surfaceVariant = CosmicCream,
        onSurfaceVariant = Space600,
        
        // 边框
        outline = Space300,
        outlineVariant = Space200,
        
        // 错误
        error = AlertRed,
        errorContainer = AlertRedLight,
        
        // 反色
        inverseSurface = Space900,
        inverseOnSurface = CosmicWhite,
    )

private val DarkColorScheme =
    darkColorScheme(
        // 主色调 - 亮紫
        primary = Color(0xFFBB86FC),
        onPrimary = Space900,
        primaryContainer = CosmicPurple,
        onPrimaryContainer = CosmicPurpleLight,
        
        // 辅助色 - 日落橙
        secondary = SunsetOrange,
        onSecondary = Color.White,
        secondaryContainer = SunsetOrangeDark,
        onSecondaryContainer = SunsetOrangeLight,
        
        // 第三色 - 星辰蓝
        tertiary = Color(0xFF64B5F6),
        onTertiary = Space900,
        tertiaryContainer = StarBlueDark,
        onTertiaryContainer = StarBlueLight,
        
        // 背景
        background = DarkSpace,
        onBackground = Color(0xFFE2E8F0),
        
        // 表面
        surface = DarkSpaceHigh,
        onSurface = Color(0xFFE2E8F0),
        surfaceVariant = DarkSpaceMid,
        onSurfaceVariant = Space400,
        
        // 边框
        outline = Space600,
        outlineVariant = Space700,
        
        // 错误
        error = AlertRed,
        errorContainer = Color(0xFF7F1D1D),
        
        // 反色
        inverseSurface = CosmicWhite,
        inverseOnSurface = Space900,
    )

@Composable
fun VocabAppTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = false,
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
