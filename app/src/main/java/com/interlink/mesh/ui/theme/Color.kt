package com.interlink.mesh.ui.theme

import androidx.compose.ui.graphics.Color

val Purple80 = Color(0xFFD0BCFF)
val PurpleGrey80 = Color(0xFFCCC2DC)
val Pink80 = Color(0xFFEFB8C8)

val Purple40 = Color(0xFF6650a4)
val PurpleGrey40 = Color(0xFF625b71)
val Pink40 = Color(0xFF7D5260)
// Custom theme colors
private val PrimaryBlue = Color(0xFF1565C0)
private val AccentOrange = Color(0xFFFF9800)
private val BackgroundGray = Color(0xFFF5F5F5)

@Composable
fun MeshXTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colors = lightColors(
            primary = PrimaryBlue,
            secondary = AccentOrange,
            background = BackgroundGray,
            surface = Color.White,
            onPrimary = Color.White,
            onSecondary = Color.Black
        ),
        content = content
    )
}
