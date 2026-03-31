package com.example.finly.views

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

@Composable
fun RegisterView(navController: NavController) {
    // La Cardd ahora ocupará el espacio que le des
    Cardd(
        modifier = Modifier
            .padding(16.dp)
    )
}

@Composable
fun Cardd(modifier: Modifier) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        // ES OBLIGATORIO PONER CONTENIDO DENTRO DE LA CARD
        Column(
            modifier = Modifier.padding(24.dp),
        ) {
            Text(text = "Te quedan", color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(text = "3 intentos", color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}
