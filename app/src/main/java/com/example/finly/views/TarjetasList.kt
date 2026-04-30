package com.example.finly.views

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.finly.ui.theme.*
import com.example.finly.utils.FrostyFreshFontFamily

data class Tarjeta(
    val titular: String,
    val nombreBanco: String,
    val numeroTarjeta: String,
    val claveInterbancaria: String,
    val tipo: String
)

@Composable
fun TarjetasListView(navController: NavController) {
    // Estado para la pestaña seleccionada (usamos 4 para Datos/Ajustes)
    var selectedTab by remember { mutableIntStateOf(2) }

    val tarjetas = listOf(
        Tarjeta(titular = "Thomas S.", nombreBanco = "Banco de México", numeroTarjeta = "**** **** **** 1234",
            claveInterbancaria = "1234567890", tipo = "Crédito"),
        Tarjeta(titular = "Thomas S.", nombreBanco = "Banco de México", numeroTarjeta = "**** **** **** 5678",
            claveInterbancaria = "0987654321", tipo = "Débito"),
        Tarjeta(titular = "Thomas S.", nombreBanco = "Banco de México", numeroTarjeta = "**** **** **** 1234",
            claveInterbancaria = "1234567890", tipo = "Crédito"),
        Tarjeta(titular = "Thomas S.", nombreBanco = "Banco de México", numeroTarjeta = "**** **** **** 5678",
            claveInterbancaria = "0987654321", tipo = "Débito")
    )

    Scaffold(
        bottomBar = {
            FinlyBottomNavBar(
                navController = navController,
                selectedTab = selectedTab,
                onTabSelected = { selectedTab = it }
            )
        },
        containerColor = Color.Transparent // Para que se vea el degradado del fondo
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(FinlyTheme.gradients.mainBackground)
                .padding(innerPadding) // Evita que la barra tape el contenido
                .padding(horizontal = 20.dp)
        ) {
            Column(modifier = Modifier.fillMaxSize()) {
                Spacer(modifier = Modifier.height(32.dp))

                // Flecha regresar
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                    contentDescription = "Regresar",
                    tint = DarkOnBackground,
                    modifier = Modifier
                        .size(28.dp)
                        .clickable { navController.popBackStack() }
                )

                Spacer(modifier = Modifier.height(24.dp))

                // Título
                Text(
                    text = "Mis Tarjetas",
                    fontFamily = FrostyFreshFontFamily,
                    style = MaterialTheme.typography.titleLarge.copy(
                        color = DarkOnBackground
                    )
                )

                Spacer(modifier = Modifier.height(16.dp))

                // LISTA
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    contentPadding = PaddingValues(bottom = 100.dp)
                ) {
                    items(tarjetas) { tarjeta ->
                        TarjetaItem(tarjeta)
                    }
                }
            }

            // Botón AGREGAR
            Button(
                onClick = { navController.navigate("tarjetas_route") },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(bottom = 16.dp, end = 8.dp),
                shape = RoundedCornerShape(24.dp),
                elevation = ButtonDefaults.buttonElevation(8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = DarkPrimary,
                    contentColor = DarkOnPrimary
                ),
                contentPadding = PaddingValues(horizontal = 24.dp, vertical = 14.dp)
            ) {
                Icon(imageVector = Icons.Default.Add, contentDescription = null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("AGREGAR",fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun TarjetaItem(tarjeta: Tarjeta) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        color = DarkPrimaryContainer,
        tonalElevation = 2.dp
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = tarjeta.nombreBanco,
                    fontFamily = FrostyFreshFontFamily,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        color = DarkOnSurfaceVariant,
                        fontWeight = FontWeight.Bold
                    )
                )
                Text(
                    fontFamily = FrostyFreshFontFamily,
                    text = tarjeta.tipo,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        color = DarkPrimary,
                        fontWeight = FontWeight.Bold
                    )
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                fontFamily = FrostyFreshFontFamily,
                text = tarjeta.numeroTarjeta,
                style = MaterialTheme.typography.headlineMedium.copy(
                    color = DarkOnBackground,
                    letterSpacing = 2.sp
                )
            )

        }
    }
}
