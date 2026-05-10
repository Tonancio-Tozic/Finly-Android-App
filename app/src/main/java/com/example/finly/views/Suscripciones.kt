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
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.finly.components.AppOutlinedTextField
import com.example.finly.ui.theme.DarkOnBackground
import com.example.finly.ui.theme.FinlyTheme
import com.example.finly.utils.FrostyFreshFontFamily
import com.example.finly.viewModels.ManualEntryViewModel
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale


@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SuscripcionesView(
    navController: NavController,
    viewModel: ManualEntryViewModel = viewModel()
) {
    var nombre by rememberSaveable { mutableStateOf("") }
    var monto by rememberSaveable { mutableStateOf("") }
    var frecuencia by rememberSaveable { mutableStateOf("") }
    var fechaCobro by rememberSaveable { mutableStateOf("") }
    var descripcion by rememberSaveable { mutableStateOf("") }

    val errorMessage = viewModel.errorMessage
    val isLoading = viewModel.isLoading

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
                        fechaCobro = formatter.format(selectedDate)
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
                text = "Registrar Suscripción",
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
                    value = nombre,
                    onValueChange = { nombre = it },
                    label = "Nombre (ej. Netflix)",
                    modifier = Modifier.fillMaxWidth()
                )

                AppOutlinedTextField(
                    value = monto,
                    onValueChange = { monto = it },
                    label = "Monto (ej. 500)",
                    modifier = Modifier.fillMaxWidth()
                )

                AppOutlinedTextField(
                    value = frecuencia,
                    onValueChange = { frecuencia = it },
                    label = "Frecuencia (ej. Mensual)",
                    modifier = Modifier.fillMaxWidth()
                )

                // Campo de fecha con clic para abrir calendario
                Box(modifier = Modifier.fillMaxWidth().clickable { showDatePicker = true }) {
                    AppOutlinedTextField(
                        value = fechaCobro,
                        onValueChange = { },
                        label = "Fecha",
                        modifier = Modifier.fillMaxWidth(),
                        readOnly = true,
                        enabled = false,
                        trailingIcon = {
                            Icon(
                                imageVector = Icons.Default.CalendarMonth,
                                contentDescription = "Seleccionar fecha"
                            )
                        }
                    )
                    Box(modifier = Modifier.matchParentSize().clickable { showDatePicker = true })
                }

                AppOutlinedTextField(
                    value = descripcion,
                    onValueChange = { descripcion = it },
                    label = "Descripción",
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // BOTÓN
            Button(
                onClick = {
                    val amountVal = monto.toDoubleOrNull()
                    if (amountVal == null) {
                        viewModel.errorMessage = "Monto inválido"
                        return@Button
                    }
                    if (nombre.isBlank() || frecuencia.isBlank() || fechaCobro.isBlank()) {
                        viewModel.errorMessage = "Campos obligatorios"
                        return@Button
                    }

                    viewModel.saveSubscription(
                        nombre = nombre,
                        monto = amountVal,
                        frecuencia = frecuencia,
                        fecha = fechaCobro,
                        desc = descripcion,
                        onComplete = {
                            navController.popBackStack()
                        }
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                enabled = !isLoading
            ) {
                Text(if (isLoading) "Guardando..." else "Guardar suscripción")
            }
        }
    }
}
