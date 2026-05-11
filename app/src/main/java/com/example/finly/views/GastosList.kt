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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.compose.runtime.LaunchedEffect
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.finly.viewModels.ManualEntryViewModel
import com.example.finly.ui.theme.*
import com.example.finly.utils.FrostyFreshFontFamily

data class Gasto(
    val monto: Double,
    val descripcion: String,
    val categoria: String,
    val fecha: String
)

@Composable
fun GastosListView(
    navController: NavController,
    viewModel: ManualEntryViewModel = viewModel()
) {
    LaunchedEffect(Unit) { viewModel.loadAll() }
    val listaGastos = viewModel.gastos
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

            // Usamos titleLarge del tema para el título
            Text(
                fontFamily = FrostyFreshFontFamily,
                text = "Tus Gastos",
                style = MaterialTheme.typography.titleLarge.copy(
                    color = DarkOnBackground
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            if (isLoading) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = DarkPrimary)
                }
            } else if (error != null) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(error, color = MaterialTheme.colorScheme.error, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
                }
            } else if (listaGastos.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No hay gastos registrados", color = DarkOnSurfaceVariant)
                }
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 120.dp)
                ) {
                    items(listaGastos) { gasto ->
                        GastosItem(gasto)
                    }
                }
            }
        }

        Button(
            onClick = {
                navController.navigate("gastos_route")
            },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(bottom = 64.dp, end = 8.dp),
            shape = RoundedCornerShape(24.dp),
            elevation = ButtonDefaults.buttonElevation(8.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = DarkPrimary,
                contentColor = DarkOnPrimary
            ),
            contentPadding = PaddingValues(horizontal = 24.dp, vertical = 14.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            // Usamos labelLarge para el botón
            Text(
                "AGREGAR",
                style = MaterialTheme.typography.labelLarge.copy(
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            )
        }
    }
}

@Composable
fun GastosItem(gasto: com.example.finly.data.DetailedTransaction) {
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
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Usamos headlineMedium para el monto
                Text(
                    fontFamily = FrostyFreshFontFamily,
                    text = gasto.amountFormatted ?: "$${gasto.amount?.toInt() ?: 0}",
                    style = MaterialTheme.typography.headlineMedium.copy(
                        color = DarkOnBackground
                    )
                )

                Surface(
                    color = DarkSurfaceVariant.copy(alpha = 0.3f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    // Usamos labelSmall para la categoría
                    Text(
                        fontFamily = FrostyFreshFontFamily,
                        text = gasto.categoryLabel ?: gasto.category ?: "Otros",
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = DarkOnSurfaceVariant
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                // Usamos bodyLarge para la descripción
                Text(
                    fontFamily = FrostyFreshFontFamily,
                    text = gasto.merchant ?: gasto.description ?: "",
                    style = MaterialTheme.typography.bodyLarge.copy(
                        color = DarkOnSurfaceVariant
                    )
                )
                
                // Usamos labelSmall para la fecha
                Text(
                    fontFamily = FrostyFreshFontFamily,
                    text = gasto.date ?: "",
                    style = MaterialTheme.typography.labelSmall.copy(
                        color = DarkOnSurfaceVariant.copy(alpha = 0.7f)
                    )
                )
            }
        }
    }
}
