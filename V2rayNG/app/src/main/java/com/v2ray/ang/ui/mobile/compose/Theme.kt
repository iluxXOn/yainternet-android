package com.v2ray.ang.ui.mobile.compose

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.v2ray.ang.AppConfig
import com.v2ray.ang.handler.AppNotificationManager
import com.v2ray.ang.handler.MmkvManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

// «Я Интернет» brand palette, taken from the subscription page: dark green ground, lime accent.
val BrandBackground = Color(0xFF0A120B)
val BrandBackgroundGlow = Color(0xFF1A3319)
val BrandCard = Color(0xFF121C13)
val BrandCardBorder = Color(0xFF2A3D22)
val BrandLime = Color(0xFFB6EF3A)
val BrandLimeBright = Color(0xFFC8F550)
val BrandOnLime = Color(0xFF10200A)
val BrandText = Color(0xFFF1F5EE)
val BrandTextMuted = Color(0xFFA3AD9F)
val BrandAmber = Color(0xFFF2C94C)
val BrandOrange = Color(0xFFFF9A62)

private val DarkColor = darkColorScheme(
    primary = BrandLime,
    onPrimary = BrandOnLime,
    primaryContainer = Color(0xFF2A4117),
    onPrimaryContainer = Color(0xFFD4FF7A),
    secondary = Color(0xFF9FD62E),
    onSecondary = BrandOnLime,
    secondaryContainer = Color(0xFF1F3318),
    onSecondaryContainer = Color(0xFFD4FF7A),
    tertiary = BrandAmber,
    onTertiary = Color(0xFF2B2100),
    tertiaryContainer = Color(0xFF3D3313),
    onTertiaryContainer = Color(0xFFFFE9A6),
    error = Color(0xFFFFB4AB),
    errorContainer = Color(0xFF93000A),
    onError = Color(0xFF690005),
    onErrorContainer = Color(0xFFFFDAD6),
    background = BrandBackground,
    onBackground = BrandText,
    surface = BrandBackground,
    onSurface = BrandText,
    surfaceVariant = Color(0xFF1A261B),
    onSurfaceVariant = BrandTextMuted,
    outline = Color(0xFF4F6A45),
    outlineVariant = Color(0xFF26361F),
    inverseSurface = Color(0xFFE9F7D4),
    inverseOnSurface = BrandOnLime,
    inversePrimary = Color(0xFF4C7A10),
    scrim = Color(0xFF000000),
    surfaceTint = BrandLime,
    surfaceContainerLowest = Color(0xFF070C08),
    surfaceContainerLow = Color(0xFF0F1910),
    surfaceContainer = BrandCard,
    surfaceContainerHigh = Color(0xFF182619),
    surfaceContainerHighest = Color(0xFF1E2E1F),
)

private val BrandShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(20.dp),
    large = RoundedCornerShape(28.dp),
    extraLarge = RoundedCornerShape(32.dp),
)

// Semantic Colors
val colorPing = BrandLime
val colorPingRed = BrandOrange
val colorConfigType = Color(0xFF9FD62E)
val colorFabActive = BrandLime
val colorFabInactiveLight = Color(0xFF9C9C9C) // Gray
val colorFabInactiveDark = Color(0xFF2A3D22)
val dividerColorLight = Color(0xFFE0E0E0) // Light Gray
val dividerColorDark = Color(0xFF1F2E1F)

object ThemeManager {
    private val _themeMode = MutableStateFlow(
        MmkvManager.decodeSettingsString(AppConfig.PREF_UI_MODE_NIGHT, "0") ?: "0"
    )
    val themeMode: StateFlow<String> = _themeMode.asStateFlow()

    private val _dynamicColorEnabled = MutableStateFlow(
        MmkvManager.decodeSettingsBool(AppConfig.PREF_DYNAMIC_COLOR, true)
    )
    val dynamicColorEnabled: StateFlow<Boolean> = _dynamicColorEnabled.asStateFlow()

    fun setThemeMode(mode: String) {
        MmkvManager.encodeSettings(AppConfig.PREF_UI_MODE_NIGHT, mode)
        _themeMode.value = mode
    }

    fun setDynamicColorEnabled(enabled: Boolean) {
        MmkvManager.encodeSettings(AppConfig.PREF_DYNAMIC_COLOR, enabled)
        _dynamicColorEnabled.value = enabled
    }

    fun refresh() {
        _themeMode.value =
            MmkvManager.decodeSettingsString(AppConfig.PREF_UI_MODE_NIGHT, "0") ?: "0"
        _dynamicColorEnabled.value =
            MmkvManager.decodeSettingsBool(AppConfig.PREF_DYNAMIC_COLOR, true)
    }
}

@Composable
fun resolveDarkTheme(): Boolean {
    val mode by ThemeManager.themeMode.collectAsState()
    return when (mode) {
        "1" -> false
        "2" -> true
        else -> isSystemInDarkTheme()
    }
}

val LocalDarkTheme = compositionLocalOf { false }

/**
 * The app always uses the «Я Интернет» brand look (dark green with lime), whatever the system theme
 * or the old light/dark and dynamic-color settings say: the brand has no light variant.
 */
@Composable
fun AppTheme(
    content: @Composable () -> Unit
) {
    val darkTheme = true
    val colorScheme = DarkColor
    val view = LocalView.current
    if (!view.isInEditMode) {
        SideEffect {
            val activity = view.context as? Activity ?: return@SideEffect
            val window = activity.window
            WindowCompat.getInsetsController(window, view).apply {
                isAppearanceLightStatusBars = !darkTheme
                isAppearanceLightNavigationBars = !darkTheme
            }
        }
    }

    CompositionLocalProvider(
        LocalDarkTheme provides darkTheme,
        LocalAppNotification provides AppNotificationManager
    ) {
        MaterialTheme(
            colorScheme = colorScheme,
            shapes = BrandShapes
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                AppNotificationBridge()
                content()
            }
        }
    }
}
