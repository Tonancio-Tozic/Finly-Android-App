package com.example.finly.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

val LightPrimary = Color(0xFF042C53)          // Botón registrarse
val LightOnPrimary = Color(0xFFFFFFFF)

val LightPrimaryContainer = Color(0xFF85B7EB) // Fondos inputs / contenedores
val LightOnPrimaryContainer = Color(0xFFFFFFFF)

val LightSecondary = Color(0xFF0866FF)        // Links, estados activos
val LightOnSecondary = Color(0xFFFFFFFF)

val LightBackground = Color(0xFF85B7EB)

val LightBackgroundEnd = Color(0xFFE6F1FB) // Fondo general (degradado base)
val LightOnBackground = Color(0xFF042C53)

val LightBackgroundGradient = Brush.verticalGradient(
    0.34f to LightBackground,
    0.95f to LightBackgroundEnd
)

val LightSurface = Color(0xFFFFFFFF)          // Cards / inputs
val LightOnSurface = Color(0xFF000000)

val LightSurfaceVariant = Color(0xFF85B7EB)   // Bordes / estados suaves
val LightOnSurfaceVariant = Color(0xFF042C53)

val LightOutline = Color(0xFF042C53)


val DarkPrimary = Color(0xFF85B7EB)            // CTA también en dark
val DarkOnPrimary = Color(0xFF000000)

val DarkPrimaryContainer = Color(0xFF042C53)  // Inputs / contenedores
val DarkOnPrimaryContainer = Color(0xFFFFFFFF)

val DarkSecondary = Color(0xFF85B7EB)
val DarkOnSecondary = Color(0xFF042C53)

// Colores para el degradado Dark según tus stops
val DarkBackground = Color(0xFF042C53)         // Fondo principal (Stop 34%)
val DarkBackgroundEnd = Color(0xFF185FA5)      // Fondo secundario (Stop 95%)

// Definición del degradado con los porcentajes exactos (0.34f y 0.95f)
val DarkBackgroundGradient = Brush.verticalGradient(
    0.34f to DarkBackground,
    0.95f to DarkBackgroundEnd
)

val DarkOnBackground = Color(0xFFFFFFFF)

val DarkSurface = Color(0xFF042C53)            // Cards
val DarkOnSurface = Color(0xFFFFFFFF)

val DarkSurfaceVariant = Color(0xFF4277AC)
val DarkOnSurfaceVariant = Color(0xFFFFFFFF)

val DarkOutline = Color(0xFF85B7EB)
