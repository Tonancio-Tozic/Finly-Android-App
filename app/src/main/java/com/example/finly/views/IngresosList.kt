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
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.finly.ui.theme.*
import com.example.finly.utils.FrostyFreshFontFamily
import com.example.finly.viewModels.ManualEntryViewModel

@Composable
fun IngresosListView(
    navController: NavController,
    viewModel: ManualEntryViewModel = viewModel()
) {
    LaunchedEffect(Unit) { viewModel.loadAll() }
    val ingresos = viewModel.ingresos
    val isLoading = viewModel.isLoading
    val error = viewModel.errorMessage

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
                fontFamily = FrostyFreshFontFamily,
                text = "Tus Ingresos",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                style = TextStyle(color = DarkOnBackground)
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (isLoading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = DarkPrimary)
                }
            } else if (error != null) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(error, color = MaterialTheme.colorScheme.error, textAlign = TextAlign.Center)
                }
            } else if (ingresos.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No hay ingresos registrados", color = DarkOnSurfaceVariant)
                }
            } else {
                // LISTA
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 120.dp)
                ) {
                    items(ingresos) { ingreso ->
                        IngresoItem(ingreso)
                    }
                }
            }
        }

        // Botón AGREGAR con color más claro (DarkPrimary) para que resalte sobre las cards
        Button(
            onClick = {
                navController.navigate("ingresos_route")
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

                "AGREGAR",
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.sp
            )
        }
    }
}

@Composable
fun IngresoItem(ingreso: com.example.finly.data.DetailedTransaction) {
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
                    fontFamily = FrostyFreshFontFamily,
                    text = ingreso.amountFormatted ?: "$${ingreso.amount?.toInt() ?: 0}",
                    fontSize = 28.sp,
                    fontWeight = FontWeight.Bold,
                    style = TextStyle(color = DarkOnBackground)
                )

                Text(
                    fontFamily = FrostyFreshFontFamily,
                    text = ingreso.date ?: "",
                    fontSize = 12.sp,
                    style = TextStyle(color = DarkOnSurfaceVariant)
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                fontFamily = FrostyFreshFontFamily,
                text = ingreso.merchant ?: ingreso.description ?: "",
                fontSize = 14.sp,
                style = TextStyle(color = DarkOnSurfaceVariant)
            )
        }
    }
}
