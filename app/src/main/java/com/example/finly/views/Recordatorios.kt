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
fun RecordatoriosView(
    navController: NavController,
    viewModel: ManualEntryViewModel = viewModel()
) {
    var titulo by rememberSaveable { mutableStateOf("") }
    var fecha by rememberSaveable { mutableStateOf("") }
    var tipo by rememberSaveable { mutableStateOf("") }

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
                fontFamily = FrostyFreshFontFamily,
                text = "Registrar Recordatorio",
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
                    value = titulo,
                    onValueChange = { titulo = it },
                    label = "Titulo (ej. Pago internet)",
                    modifier = Modifier.fillMaxWidth()
                )

                // Campo de fecha con clic para abrir calendario
                Box(modifier = Modifier.fillMaxWidth().clickable { showDatePicker = true }) {
                    AppOutlinedTextField(
                        value = fecha,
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
                    value = tipo,
                    onValueChange = { tipo = it },
                    label = "Tipo (ej. pago/suscripción)",
                    modifier = Modifier.fillMaxWidth()
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // BOTÓN
            Button(
                onClick = {
                    if (titulo.isBlank() || fecha.isBlank() || tipo.isBlank()) {
                        viewModel.errorMessage = "Campos incompletos"
                        return@Button
                    }

                    viewModel.saveReminder(
                        titulo = titulo,
                        fecha = fecha,
                        tipo = tipo,
                        onComplete = {
                            navController.popBackStack()
                        }
                    )
                },
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                enabled = !isLoading
            ) {
                Text(if (isLoading) "Guardando..." else "Guardar recordatorio")
            }
        }
    }
}
