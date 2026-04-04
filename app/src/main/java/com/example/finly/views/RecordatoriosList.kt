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


// 1. Corregimos el nombre de la data class para que sea coherente
data class Recordatorios(
    val titulo: String,
    val fecha: String,
    val tipo: String

)

@Composable
fun RecordatoriosListView (navController: NavController) {

    // 2. Usamos la clase Gasto (no Ingreso) y corregimos los parámetros
    val listaRecordatorios = listOf (
        Recordatorios(titulo = "Recordatorio 1", fecha = "2026-04-02", tipo = "Tipo 1"),
        Recordatorios(titulo = "Recordatorio 2", fecha = "2026-03-23", tipo = "Tipo 29")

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

                Text(
                    text = "Tus Recordatorios",
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    style = TextStyle(color = DarkOnBackground)
                )

                Spacer(modifier = Modifier.height(16.dp))

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    contentPadding = PaddingValues(bottom = 120.dp)
                ) {
                    items(listaRecordatorios) { recordatorios ->
                        RecordatoriosItem(recordatorios)
                    }
                }
            }

            Button(
                onClick = {
                    navController.navigate("recordatorios_route")
                },
                modifier = Modifier
                    .align(Alignment.BottomEnd) // 3. Corregido: "Alignment" (tenías lignment)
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
                Text(
                    "AGREGAR",
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.sp
                )
            }
        }
}



@Composable
fun RecordatoriosItem(recordatorios: Recordatorios) {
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
                Text(
                    text = "$${recordatorios.titulo.toInt()}",
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Bold,
                    style = TextStyle(color = DarkOnBackground)
                )

                Surface(
                    color = DarkSurfaceVariant.copy(alpha = 0.3f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        text = recordatorios.tipo,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        fontSize = 11.sp,
                        style = TextStyle(color = DarkOnSurfaceVariant)
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = recordatorios.fecha,
                    fontSize = 12.sp,
                    style = TextStyle(color = DarkOnSurfaceVariant.copy(alpha = 0.7f))
                )
            }
        }
    }
}
