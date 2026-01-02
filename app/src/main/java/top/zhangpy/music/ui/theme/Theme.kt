package top.zhangpy.music.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = SkyBlue,
    onPrimary = PlayerBackground,
    primaryContainer = DeepOceanDark,
    onPrimaryContainer = SkyBlueLight,
    secondary = Coral,
    onSecondary = PlayerBackground,
    secondaryContainer = CoralDark,
    onSecondaryContainer = CoralLight,
    tertiary = DeepOceanLight,
    onTertiary = TextPrimaryDark,
    background = BackgroundDark,
    onBackground = TextPrimaryDark,
    surface = SurfaceDark,
    onSurface = TextPrimaryDark,
    surfaceVariant = DeepOceanDark,
    onSurfaceVariant = TextSecondaryDark,
    error = Error,
    onError = BackgroundLight
)

private val LightColorScheme = lightColorScheme(
    primary = DeepOcean,
    onPrimary = BackgroundLight,
    primaryContainer = SkyBlueLight,
    onPrimaryContainer = DeepOceanDark,
    secondary = Coral,
    onSecondary = BackgroundLight,
    secondaryContainer = CoralLight,
    onSecondaryContainer = CoralDark,
    tertiary = SkyBlue,
    onTertiary = DeepOceanDark,
    background = BackgroundLight,
    onBackground = TextPrimaryLight,
    surface = SurfaceLight,
    onSurface = TextPrimaryLight,
    surfaceVariant = SurfaceLight,
    onSurfaceVariant = TextSecondaryLight,
    error = Error,
    onError = BackgroundLight
)

@Composable
fun MusicTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        // Dynamic color on Android 12+
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColorScheme
        else -> LightColorScheme
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
