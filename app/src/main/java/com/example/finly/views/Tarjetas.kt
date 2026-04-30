package com.example.finly.views
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.finly.components.AppOutlinedTextField
import com.example.finly.ui.theme.DarkOnBackground
import com.example.finly.ui.theme.FinlyTheme
import com.example.finly.utils.FrostyFreshFontFamily
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


@Composable
fun TarjetasView (navController: NavController) {



    var titular by rememberSaveable { mutableStateOf("") }
    var nombreBanco by rememberSaveable { mutableStateOf("") }
    var numeroTarjeta by rememberSaveable { mutableStateOf("") }
    var claveInterbancaria by rememberSaveable { mutableStateOf("") }
    var tipo by rememberSaveable { mutableStateOf("") }


    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }


    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(FinlyTheme.gradients.mainBackground)
            .padding(20.dp)
    ) {
        // 🔙 Flecha regresar en la esquina superior izquierda
        Icon(
            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = "Regresar",
            tint = DarkOnBackground,
            modifier = Modifier
                .padding(top = 40.dp)
                .size(28.dp)
                .clickable {
                    navController.popBackStack()
                }
                .align(Alignment.TopStart)
        )

        Column(
            modifier = Modifier.fillMaxSize(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Spacer(modifier = Modifier.height(80.dp))

            Text(
                text = "Registrar Tarjeta",
                fontFamily = FrostyFreshFontFamily,
                fontSize = 28.sp,
                style = TextStyle(color = MaterialTheme.colorScheme.onBackground)
            )

            Spacer(modifier = Modifier.height(24.dp))

            // Mensaje de error
            errorMessage?.let {
                Text(
                    text = it,
                    color = MaterialTheme.colorScheme.error
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // FORMULARIO
            Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {

                AppOutlinedTextField(
                    value = titular,
                    onValueChange = { titular = it },
                    label = "Nombre del titular",
                    modifier = Modifier.fillMaxWidth()
                )

                AppOutlinedTextField(
                    value = nombreBanco,
                    onValueChange = { nombreBanco = it },
                    label = "Nombre del Banco",
                    modifier = Modifier.fillMaxWidth()
                )

                AppOutlinedTextField(
                    value = numeroTarjeta,
                        onValueChange = { numeroTarjeta = it },
                    label = "Número de la Tarjeta (ej. 1234 5678 9012 3456)",
                    modifier = Modifier.fillMaxWidth()
                )

                AppOutlinedTextField(
                    value = claveInterbancaria,
                    onValueChange = { claveInterbancaria = it },
                    label = "Clabe Interbancaria (ej. 1234567890)",
                    modifier = Modifier.fillMaxWidth()
                )

                AppOutlinedTextField(
                    value = tipo,
                    onValueChange = { tipo = it },
                    label = "Tipo (ej. Debito/Credito)",
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // BOTÓN
            Button(
                onClick = {
                    if (titular.isBlank() || nombreBanco.isBlank() || numeroTarjeta.isBlank() || claveInterbancaria.isBlank() || tipo.isBlank()) {
                        errorMessage = "Todos los campos son obligatorios"
                        return@Button
                    }

                    isLoading = true
                    println("Titular: $titular, Nombre del Banco: $nombreBanco, Número de la Tarjeta: $numeroTarjeta, Clabe Interbancaria: $claveInterbancaria, Tipo: $tipo")
                    isLoading = false

                    titular = ""
                    nombreBanco = ""
                    numeroTarjeta = ""
                    claveInterbancaria = ""
                    tipo = ""


                    errorMessage = null
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                enabled = !isLoading
            ) {
                Text(if (isLoading) "Guardando..." else "Guardar gasto")
            }
        }
    }
}