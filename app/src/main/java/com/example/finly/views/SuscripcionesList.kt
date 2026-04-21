package com.example.finly.views

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.finly.ui.theme.DarkOnBackground
import com.example.finly.ui.theme.DarkOnPrimary
import com.example.finly.ui.theme.DarkOnSurfaceVariant
import com.example.finly.ui.theme.DarkPrimary
import com.example.finly.ui.theme.DarkPrimaryContainer
import com.example.finly.ui.theme.DarkSurfaceVariant
import com.example.finly.ui.theme.FinlyTheme
import com.example.finly.utils.FrostyFreshFontFamily


// 1. Corregimos el nombre de la data class para que sea coherente
data class Suscripciones(
    val nombre: String,
    val monto: Double,
    val frecuencia: String,
    val fechaCobro: String,
    val descripcion: String

)

@Composable
fun SuscripcionesListView (navController: NavController) {
    val suscripciones = listOf(
        Suscripciones(nombre = "HBO", monto = 400.0, frecuencia = "Mensual", fechaCobro = "2026-04-02", descripcion = "pago de hbo"),
        Suscripciones(nombre = "Suscripción 1", monto = 400.0, frecuencia = "Mensual", fechaCobro = "2026-04-02", descripcion = "Descripción de la suscripción 1"),
        Suscripciones(nombre = "Suscripción 1", monto = 400.0, frecuencia = "Mensual", fechaCobro = "2026-04-02", descripcion = "Descripción de la suscripción 1"),
        Suscripciones(nombre = "Suscripción 1", monto = 400.0, frecuencia = "Mensual", fechaCobro = "2026-04-02", descripcion = "Descripción de la suscripción 1"),
        Suscripciones(nombre = "Suscripción 1", monto = 400.0, frecuencia = "Mensual", fechaCobro = "2026-04-02", descripcion = "Descripción de la suscripción 1"),
        Suscripciones(nombre = "Suscripción 1", monto = 400.0, frecuencia = "Mensual", fechaCobro = "2026-04-02", descripcion = "Descripción de la suscripción 1"),
        Suscripciones(nombre = "Suscripción 1", monto = 400.0, frecuencia = "Mensual", fechaCobro = "2026-04-02", descripcion = "Descripción de la suscripción 1"),
        Suscripciones(nombre = "Suscripción 1", monto = 400.0, frecuencia = "Mensual", fechaCobro = "2026-04-02", descripcion = "Descripción de la suscripción 1"),
        Suscripciones(nombre = "Suscripción 1", monto = 400.0, frecuencia = "Mensual", fechaCobro = "2026-04-02", descripcion = "Descripción de la suscripción 1")

    )

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(FinlyTheme.gradients.mainBackground)
            .padding(horizontal = 20.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize()
        ) {
            Spacer(modifier = Modifier.height(48.dp))

            // Solo la flecha en la parte superior
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Regresar",
                tint = DarkOnBackground,
                modifier = Modifier
                    .size(28.dp)
                    .clickable {
                        navController.popBackStack()
                    }
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Título
            Text(
                text = "Tus Suscripciones",
                fontSize = 24.sp,
                fontFamily = FrostyFreshFontFamily,
                fontWeight = FontWeight.Bold,
                style = TextStyle(color = DarkOnBackground)
            )

            Spacer(modifier = Modifier.height(16.dp))

            // LISTA
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 120.dp)
            ) {
                items(suscripciones) { suscripciones ->
                    SuscripcionesItem(suscripciones)
                }
            }
        }

        // Botón AGREGAR con color más claro (DarkPrimary) para que resalte sobre las cards
        Button(
            onClick = {
                navController.navigate("suscripciones_route")
            },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(bottom = 64.dp, end = 8.dp),
            shape = RoundedCornerShape(24.dp),
            elevation = ButtonDefaults.buttonElevation(8.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = DarkPrimary, // Tono claro (Azul cielo)
                contentColor = DarkOnPrimary   // Texto oscuro para contraste
            ),
            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 14.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                fontFamily = FrostyFreshFontFamily,
                text = "AGREGAR",
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
        }
    }
}



@Composable
fun SuscripcionesItem(suscripciones: Suscripciones) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = DarkPrimaryContainer,
                shape = RoundedCornerShape(20.dp)
            )
            .padding(20.dp)
    ) {
        Column {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "$${suscripciones.monto.toInt()}",
                    fontFamily = FrostyFreshFontFamily,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    style = TextStyle(color = DarkOnBackground)
                )

                Text(
                    text = suscripciones.fechaCobro,
                    fontFamily = FrostyFreshFontFamily,
                    fontSize = 12.sp,
                    style = TextStyle(color = DarkOnSurfaceVariant)
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = suscripciones.nombre,
                fontFamily = FrostyFreshFontFamily,
                fontSize = 14.sp,
                style = TextStyle(color = DarkOnSurfaceVariant)
            )

             Text(
                 text = suscripciones.frecuencia,
                 fontFamily = FrostyFreshFontFamily,
                 fontSize = 14.sp,
                 style = TextStyle(color = DarkOnSurfaceVariant)
             )
        }
    }
}
