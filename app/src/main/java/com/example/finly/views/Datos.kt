package com.example.finly.views

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowForwardIos
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.finly.ui.theme.*
import com.example.finly.utils.FrostyFreshFontFamily

@Composable
fun DatosView(navController: NavController) {
    var selectedTab by remember { mutableIntStateOf(1) }
    val fuente = FrostyFreshFontFamily

    Scaffold(
        bottomBar = {
            FinlyBottomNavBar(
                navController = navController,
                selectedTab = selectedTab,
                onTabSelected = { selectedTab = it }
            )
        },
        containerColor = Color.Transparent
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(FinlyTheme.gradients.mainBackground)
                .padding(innerPadding)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(modifier = Modifier.height(32.dp))

            // 📝 Título
            Text(
                fontFamily = fuente,
                text = "Registra tus datos",
                style = TextStyle(
                    fontFamily = fuente,
                    fontSize = 28.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = DarkOnBackground
                )
            )

            // Contenedor que distribuye los items equitativamente
            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(vertical = 24.dp),
                verticalArrangement = Arrangement.SpaceEvenly
            ) {
                // Pasamos la acción de navegación en el parámetro onClick
                DatosItem(
                    titulo = "Ingresos",
                    descripcion = "Aquí puedes ver y agregar ingresos que has tenido",
                    onClick = { navController.navigate("ingresosList_route") }
                )

                DatosItem(
                    titulo = "Gastos",
                    descripcion = "Aquí puedes ver y agregar gastos que has tenido",
                    onClick = {  navController.navigate("gastosList_route")  }
                )

                DatosItem(
                    titulo = "Suscripciones",
                    descripcion = "Aquí puedes ver y agregar tus suscripciones",
                    onClick = { navController.navigate("suscripcionesList_route") }
                )

                DatosItem(
                    titulo = "Recordatorios",
                    descripcion = "Aquí puedes ver y agregar tus recordatorios",
                    onClick = {  navController.navigate("recordatoriosList_route" )  }
                )
            }
        }
    }
}

@Composable
fun DatosItem(
    titulo: String,
    descripcion: String,
    onClick: () -> Unit // 1. Agregamos el parámetro de acción
) {
    val fuente = FrostyFreshFontFamily
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(110.dp)
            .clickable { onClick() }, // 2. Ejecutamos la acción al hacer clic
        shape = RoundedCornerShape(24.dp),
        color = DarkPrimaryContainer,
        tonalElevation = 4.dp
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    fontFamily = fuente,
                    text = titulo,
                    style = TextStyle(
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkOnBackground
                    )
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    fontFamily = fuente,
                    text = descripcion,
                    style = TextStyle(
                        fontSize = 14.sp,
                        color = DarkOnSurfaceVariant.copy(alpha = 0.8f)
                    ),
                    lineHeight = 18.sp
                )
            }

            Icon(
                imageVector = Icons.Default.ArrowForwardIos,
                contentDescription = null,
                tint = DarkOnBackground.copy(alpha = 0.7f),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
