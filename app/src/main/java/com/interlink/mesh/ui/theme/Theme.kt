package com.interlink.mesh.ui.theme

import android.app.Activity
import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext

private val DarkColorScheme = darkColorScheme(
    primary = Purple80,
    secondary = PurpleGrey80,
    tertiary = Pink80
)

private val LightColorScheme = lightColorScheme(
    primary = Purple40,
    secondary = PurpleGrey40,
    tertiary = Pink40

    /* Other default colors to override
    background = Color(0xFFFFFBFE),
    surface = Color(0xFFFFFBFE),
    onPrimary = Color.White,
    onSecondary = Color.White,
    onTertiary = Color.White,
    onBackground = Color(0xFF1C1B1F),
    onSurface = Color(0xFF1C1B1F),
    */
)

@Composable
fun MeshTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    // Dynamic color is available on Android 12+
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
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
package com.example.meshxlogin.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material.Colors
import androidx.compose.material.MaterialTheme
import androidx.compose.material.darkColors
import androidx.compose.material.lightColors
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Define your custom colors
val PrimaryBlue = Color(0xFF1565C0)
val AccentOrange = Color(0xFFFF9800)
val BackgroundGray = Color(0xFFF5F5F5)
val TextWhite = Color(0xFFFFFFFF)
val TextBlack = Color(0xFF000000)

// Light color palette
private val LightColorPalette = lightColors(
    primary = PrimaryBlue,
    primaryVariant = Color(0xFF003c8f),
    secondary = AccentOrange,
    background = BackgroundGray,
    surface = Color.White,
    onPrimary = TextWhite,
    onSecondary = TextBlack,
    onBackground = TextBlack,
    onSurface = TextBlack
)

// Dark color palette
private val DarkColorPalette = darkColors(
    primary = PrimaryBlue,
    primaryVariant = Color(0xFF003c8f),
    secondary = AccentOrange,
    background = Color(0xFF121212),
    surface = Color(0xFF1E1E1E),
    onPrimary = TextWhite,
    onSecondary = TextBlack,
    onBackground = TextWhite,
    onSurface = TextWhite
)
@Composable
fun MeshXTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colors: Colors = if (darkTheme) DarkColorPalette else LightColorPalette

    MaterialTheme(
        colors = colors,
        typography = Typography,   // You can customize Typography.kt
        shapes = Shapes,           // You can customize Shapes.kt
        content = content
    )
}
