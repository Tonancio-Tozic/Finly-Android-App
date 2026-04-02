package com.example.finly.views

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.finly.components.AppOutlinedTextField
import com.example.finly.ui.theme.DarkOnBackground
import com.example.finly.ui.theme.FinlyTheme
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IngresosView(navController: NavController) {

    var monto by rememberSaveable { mutableStateOf("") }
    var descripcion by rememberSaveable { mutableStateOf("") }
    var fecha by rememberSaveable { mutableStateOf("") }

    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }

    // Estado para controlar el DatePicker
    var showDatePicker by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState()

    // Formateador de fecha
    val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        val selectedDate = Date(millis)
                        fecha = formatter.format(selectedDate)
                    }
                    showDatePicker = false
                }) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancelar")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FinlyTheme.gradients.mainBackground)
            .padding(20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        Spacer(modifier = Modifier.height(60.dp))

        // 🔙 Flecha regresar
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

        Text(
            text = "Registrar Ingreso",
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
                value = monto,
                onValueChange = { monto = it },
                label = "Monto (ej. 500)",
                modifier = Modifier.fillMaxWidth()
            )

            AppOutlinedTextField(
                value = descripcion,
                onValueChange = { descripcion = it },
                label = "Descripción",
                modifier = Modifier.fillMaxWidth()
            )

            // Campo de fecha con clic para abrir calendario
            Box(modifier = Modifier.fillMaxWidth().clickable { showDatePicker = true }) {
                AppOutlinedTextField(
                    value = fecha,
                    onValueChange = { },
                    label = "Fecha",
                    modifier = Modifier.fillMaxWidth(),
                    readOnly = true, // Evita que se abra el teclado
                    enabled = false, // Hace que el clic lo capture el Box
                    trailingIcon = {
                        Icon(
                            imageVector = Icons.Default.CalendarMonth,
                            contentDescription = "Seleccionar fecha"
                        )
                    }
                )
                // Capa invisible para detectar el clic en todo el campo
                Box(modifier = Modifier.matchParentSize().clickable { showDatePicker = true })
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // BOTÓN
        Button(
            onClick = {
                if (monto.isBlank() || descripcion.isBlank() || fecha.isBlank()) {
                    errorMessage = "Todos los campos son obligatorios"
                    return@Button
                }

                if (monto.toDoubleOrNull() == null) {
                    errorMessage = "El monto debe ser numérico"
                    return@Button
                }

                isLoading = true
                println("Monto: $monto, Desc: $descripcion, Fecha: $fecha")
                isLoading = false

                monto = ""
                descripcion = ""
                fecha = ""
                errorMessage = null
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            enabled = !isLoading
        ) {
            Text(if (isLoading) "Guardando..." else "Guardar ingreso")
        }
    }
}
