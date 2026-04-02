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

@Composable
fun DatosView(navController: NavController) {
    var selectedTab by remember { mutableIntStateOf(4) }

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
                .padding(horizontal = 16.dp) // Reducido un poco para que sean más anchos
        ) {
            Spacer(modifier = Modifier.height(32.dp))

            // 🔙 Flecha regresar (Versión AutoMirrored para evitar advertencias)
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

            Spacer(modifier = Modifier.height(20.dp))

            // 📝 Título
            Text(
                text = "Registra tus datos",
                style = TextStyle(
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
                DatosItem(
                    titulo = "Ingresos",
                    descripcion = "Aquí puedes ver y agregar ingresos que has tenido"
                )

                DatosItem(
                    titulo = "Gastos",
                    descripcion = "Aquí puedes ver y agregar gastos que has tenido"
                )

                DatosItem(
                    titulo = "Suscripciones",
                    descripcion = "Aquí puedes ver y agregar tus suscripciones"
                )

                DatosItem(
                    titulo = "Recordatorios",
                    descripcion = "Aquí puedes ver y agregar tus recordatorios"
                )
            }
        }
    }
}

@Composable
fun DatosItem(
    titulo: String,
    descripcion: String
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .height(110.dp) // Aumentamos la altura para que se vean más "grandes" y estéticos
            .clickable { /* Acción */ },
        shape = RoundedCornerShape(24.dp),
        color = DarkPrimaryContainer,
        tonalElevation = 4.dp // Un poco de elevación visual
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 24.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = titulo,
                    style = TextStyle(
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkOnBackground
                    )
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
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
