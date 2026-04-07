package com.example.finly.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

val LightPrimary = Color(0xFF042C53)
val LightOnPrimary = Color(0xFFFFFFFF)

val LightPrimaryContainer = Color(0xFF85B7EB)
val LightOnPrimaryContainer = Color(0xFFFFFFFF)

val LightSecondary = Color(0xFF0866FF)
val LightOnSecondary = Color(0xFFFFFFFF)

val LightBackground = Color(0xFF85B7EB)
val LightBackgroundEnd = Color(0xFFE6F1FB)
val LightOnBackground = Color(0xFF042C53)

val LightBackgroundGradient = Brush.verticalGradient(
    0.34f to LightBackground,
    0.95f to LightBackgroundEnd
)

val LightSurface = Color(0xFFFFFFFF)
val LightOnSurface = Color(0xFF000000)

val LightSurfaceVariant = Color(0xFF85B7EB)
val LightOnSurfaceVariant = Color(0xFF042C53)

val LightOutline = Color(0xFF042C53)

// --- COLORES DARK CORREGIDOS ---
val DarkPrimary = Color(0xFF85B7EB)            // Azul Intenso (Contraste)
val DarkOnPrimary = Color(0xFFFFFFFF)

val DarkPrimaryContainer = Color(0xFF042C53)
val DarkOnPrimaryContainer = Color(0xFFFFFFFF)

val DarkSecondary = Color(0xFF0866FF)          // Azul Claro (Original)
val DarkOnSecondary = Color(0xFF042C53)

val DarkBackground = Color(0xFF042C53)
val DarkBackgroundEnd = Color(0xFF185FA5)

val DarkBackgroundGradient = Brush.verticalGradient(
    0.34f to DarkBackground,
    0.95f to DarkBackgroundEnd
)

val DarkOnBackground = Color(0xFFFFFFFF)

val DarkSurface = Color(0xFF042C53)
val DarkOnSurface = Color(0xFFFFFFFF)

val DarkSurfaceVariant = Color(0xFF4277AC)
val DarkOnSurfaceVariant = Color(0xFFFFFFFF)

val DarkOutline = Color(0xFF85B7EB)
