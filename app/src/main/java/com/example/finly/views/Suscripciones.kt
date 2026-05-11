package com.example.finly.views

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Subscriptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.finly.components.AppOutlinedTextField
import com.example.finly.ui.theme.*
import com.example.finly.utils.FrostyFreshFontFamily
import com.example.finly.viewModels.ManualEntryViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SuscripcionesView(
    navController: NavController,
    viewModel: ManualEntryViewModel = viewModel()
) {
    val focusManager = androidx.compose.ui.platform.LocalFocusManager.current
    var nombre by rememberSaveable { mutableStateOf("") }
    var monto by rememberSaveable { mutableStateOf("") }
    var frecuencia by rememberSaveable { mutableStateOf("") }
    var fechaCobro by rememberSaveable { mutableStateOf("") }
    var descripcion by rememberSaveable { mutableStateOf("") }

    val errorMessage = viewModel.errorMessage
    val isLoading = viewModel.isLoading

    var showDatePicker by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState()
    val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        // Corrección: Usar Calendar en UTC para evitar el desfase de un día
                        val calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
                        calendar.timeInMillis = millis
                        fechaCobro = formatter.format(calendar.time)
                    }
                    showDatePicker = false
                }) { Text("ok") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("cancelar") }
            }
        ) { DatePicker(state = datePickerState) }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text       = "nueva suscripción",
                            fontFamily = OneSliceFontFamily,
                            fontSize   = 22.sp,
                            color      = DarkOnBackground
                        )
                        Text(
                            text       = "Registra tus pagos recurrentes",
                            fontFamily = FrostyFreshFontFamily,
                            fontSize   = 14.sp,
                            color      = DarkOnSurfaceVariant.copy(alpha = 0.8f)
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = DarkOnBackground)
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color.Transparent)
            )
        },
        containerColor = Color.Transparent
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(FinlyTheme.gradients.mainBackground)
                .padding(innerPadding)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 24.dp)
                    .verticalScroll(rememberScrollState()),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.height(20.dp))

                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color(0xFF0866FF).copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.Subscriptions,
                        contentDescription = null,
                        tint = Color(0xFF0866FF),
                        modifier = Modifier.size(40.dp)
                    )
                }

                Spacer(modifier = Modifier.height(32.dp))

                Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
                    AppOutlinedTextField(
                        value = nombre,
                        onValueChange = { nombre = it },
                        label = "nombre del servicio (ej. Netflix)",
                        modifier = Modifier.fillMaxWidth()
                    )

                    AppOutlinedTextField(
                        value = monto,
                        onValueChange = { monto = it },
                        label = "monto del pago",
                        modifier = Modifier.fillMaxWidth()
                    )

                    AppOutlinedTextField(
                        value = frecuencia,
                        onValueChange = { frecuencia = it },
                        label = "frecuencia (mensual, anual)",
                        modifier = Modifier.fillMaxWidth()
                    )

                    Box(modifier = Modifier.fillMaxWidth().clickable { showDatePicker = true }) {
                        AppOutlinedTextField(
                            value = fechaCobro,
                            onValueChange = { },
                            label = "próximo cobro",
                            modifier = Modifier.fillMaxWidth(),
                            readOnly = true,
                            enabled = false,
                            trailingIcon = {
                                Icon(Icons.Default.CalendarMonth, null, tint = DarkPrimary)
                            }
                        )
                        Box(modifier = Modifier.matchParentSize().clickable { showDatePicker = true })
                    }

                    AppOutlinedTextField(
                        value = descripcion,
                        onValueChange = { descripcion = it },
                        label = "descripción (opcional)",
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                errorMessage?.let {
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(text = it, color = MaterialTheme.colorScheme.error, fontSize = 14.sp)
                }

                Spacer(modifier = Modifier.height(40.dp))

                Button(
                    onClick = {
                        focusManager.clearFocus()
                        val amountVal = monto.toDoubleOrNull()
                        if (amountVal == null) {
                            viewModel.errorMessage = "monto inválido"
                            return@Button
                        }
                        if (nombre.isBlank() || frecuencia.isBlank() || fechaCobro.isBlank()) {
                            viewModel.errorMessage = "campos obligatorios"
                            return@Button
                        }
                        viewModel.saveSubscription(
                            nombre = nombre,
                            monto = amountVal,
                            frecuencia = frecuencia,
                            fecha = fechaCobro,
                            desc = descripcion,
                            onComplete = { navController.popBackStack() }
                        )
                    },
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = DarkPrimary),
                    enabled = !isLoading
                ) {
                    Text(
                        if (isLoading) "guardando..." else "guardar suscripción",
                        fontFamily = FrostyFreshFontFamily,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}
