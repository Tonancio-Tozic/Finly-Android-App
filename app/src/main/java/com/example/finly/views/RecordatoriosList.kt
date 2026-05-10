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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.finly.ui.theme.*
import com.example.finly.utils.FrostyFreshFontFamily
import com.example.finly.viewModels.ManualEntryViewModel

@Composable
fun RecordatoriosListView(
    navController: NavController,
    viewModel: ManualEntryViewModel = viewModel()
) {
    LaunchedEffect(Unit) { viewModel.loadAll() }
    val listaRecordatorios = viewModel.recordatorios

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
                fontFamily = FrostyFreshFontFamily,
                text = "Tus Recordatorios",
                style = MaterialTheme.typography.titleLarge.copy(
                    color = DarkOnBackground
                )
            )

            Spacer(modifier = Modifier.height(16.dp))

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(bottom = 120.dp)
            ) {
                items(listaRecordatorios) { recordatorio ->
                    RecordatoriosItem(recordatorio)
                }
            }
        }

        Button(
            onClick = {
                navController.navigate("recordatorios_route")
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
fun RecordatoriosItem(recordatorio: com.example.finly.data.Recordatorio) {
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
                    fontFamily = FrostyFreshFontFamily,
                    text = recordatorio.titulo,
                    style = MaterialTheme.typography.headlineSmall.copy(
                        color = DarkOnBackground,
                        fontWeight = FontWeight.Bold
                    )
                )

                Surface(
                    color = DarkSurfaceVariant.copy(alpha = 0.3f),
                    shape = RoundedCornerShape(8.dp)
                ) {
                    Text(
                        fontFamily = FrostyFreshFontFamily,
                        text = recordatorio.tipo,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        style = MaterialTheme.typography.labelSmall.copy(
                            color = DarkOnSurfaceVariant
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                fontFamily = FrostyFreshFontFamily,
                text = "Vence el: ${recordatorio.fecha}",
                style = MaterialTheme.typography.bodyMedium.copy(
                    color = DarkOnSurfaceVariant.copy(alpha = 0.7f)
                )
            )
        }
    }
}
