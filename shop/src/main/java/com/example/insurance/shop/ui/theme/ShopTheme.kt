package com.example.insurance.shop.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat
import com.example.insurance.ui.theme.Typography
import com.example.insurance.ui.theme.errorLight

// Deep Violet & Plum — Executive SaaS Partner Palette
val shopHeroGradientStart = Color(0xFF4C1D95)
val shopHeroGradientEnd = Color(0xFF7C3AED)
val shopVerifiedBadgeTint = Color(0xFFDDD6FE)

private val ShopLightColorScheme = lightColorScheme(
    primary = Color(0xFF6D28D9),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFEDE9FE),
    onPrimaryContainer = Color(0xFF4C1D95),
    secondary = Color(0xFF7C3AED),
    onSecondary = Color(0xFFFFFFFF),
    background = Color(0xFFF6F5FA),
    onBackground = Color(0xFF0F172A),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF0F172A),
    surfaceVariant = Color(0xFFF3EFFB),
    onSurfaceVariant = Color(0xFF64617A),
    outlineVariant = Color(0xFFE4DFF0),
    error = errorLight
)

private val ShopDarkColorScheme = darkColorScheme(
    primary = Color(0xFFA78BFA),
    onPrimary = Color(0xFF1E1038),
    primaryContainer = Color(0xFF3B0764),
    onPrimaryContainer = Color(0xFFEDE9FE),
    secondary = Color(0xFFC4B5FD),
    onSecondary = Color(0xFF1E1038),
    background = Color(0xFF0F0B1A),
    onBackground = Color(0xFFF5F3FF),
    surface = Color(0xFF1A142B),
    onSurface = Color(0xFFF5F3FF),
    surfaceVariant = Color(0xFF251D3D),
    onSurfaceVariant = Color(0xFFA7A1BD),
    outlineVariant = Color(0xFF2F254A),
    error = errorLight
)

@Composable
fun ShopTheme(
    darkTheme: Boolean = false,
    dynamicColor: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> ShopDarkColorScheme
        else -> ShopLightColorScheme
    }

    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as? Activity)?.window ?: return@SideEffect
            val insetsController = WindowCompat.getInsetsController(window, view)
            insetsController.isAppearanceLightStatusBars = !darkTheme
            insetsController.isAppearanceLightNavigationBars = !darkTheme
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
