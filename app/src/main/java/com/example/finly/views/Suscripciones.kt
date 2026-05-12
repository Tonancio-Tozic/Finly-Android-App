package com.example.finly.views

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ArrowDropDown
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Subscriptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.finly.components.AppOutlinedTextField
import com.example.finly.ui.theme.*
import com.example.finly.utils.FrostyFreshFontFamily
import com.example.finly.viewModels.ManualEntryViewModel
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SuscripcionesView(
    navController: NavController,
    viewModel: ManualEntryViewModel = viewModel()
) {
    val focusManager = androidx.compose.ui.platform.LocalFocusManager.current
    var nombre by rememberSaveable { mutableStateOf("") }
    var monto by rememberSaveable { mutableStateOf("") }
    var frecuencia by rememberSaveable { mutableStateOf("monthly") }
    var fechaCobro by rememberSaveable { mutableStateOf("") }
    var notas by rememberSaveable { mutableStateOf("") }
    var metodoPago by rememberSaveable { mutableStateOf("card") }

    val errorMessage = viewModel.errorMessage
    val isLoading = viewModel.isLoading

    val listaFrecuencias = listOf("monthly", "yearly", "weekly", "quarterly")
    val listaMetodos = listOf("card", "bank", "cash")

    var expandedFreq by remember { mutableStateOf(false) }
    var expandedMetodo by remember { mutableStateOf(false) }

    // Estado para controlar el DatePicker
    var showDatePicker by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState()

    // Formateador de fecha
    val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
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
                            text = "nueva suscripción",
                            fontFamily = OneSliceFontFamily,
                            fontSize = 22.sp,
                            color = DarkOnBackground
                        )
                        Text(
                            text = "Gestiona tus pagos recurrentes",
                            fontFamily = FrostyFreshFontFamily,
                            fontSize = 11.sp,
                            color = DarkOnSurfaceVariant.copy(alpha = 0.6f)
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
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = { focusManager.clearFocus() }
                        )
                    )

                    // Frecuencia Dropdown
                    Box(modifier = Modifier.fillMaxWidth()) {
                        AppOutlinedTextField(
                            value = frecuencia,
                            onValueChange = { },
                            label = "frecuencia",
                            modifier = Modifier.fillMaxWidth(),
                            readOnly = true,
                            enabled = false,
                            trailingIcon = {
                                IconButton(onClick = { expandedFreq = true }) {
                                    Icon(Icons.Default.ArrowDropDown, null, tint = DarkPrimary)
                                }
                            }
                        )
                        Box(modifier = Modifier.matchParentSize().clickable { expandedFreq = true })
                        DropdownMenu(
                            expanded = expandedFreq,
                            onDismissRequest = { expandedFreq = false },
                            modifier = Modifier.fillMaxWidth(0.85f).background(DarkSurfaceVariant)
                        ) {
                            listaFrecuencias.forEach { freq ->
                                DropdownMenuItem(
                                    text = { Text(freq, color = DarkOnBackground, fontFamily = FrostyFreshFontFamily) },
                                    onClick = {
                                        frecuencia = freq
                                        expandedFreq = false
                                    }
                                )
                            }
                        }
                    }

                    // Método de Pago Dropdown
                    Box(modifier = Modifier.fillMaxWidth()) {
                        AppOutlinedTextField(
                            value = metodoPago,
                            onValueChange = { },
                            label = "método de pago",
                            modifier = Modifier.fillMaxWidth(),
                            readOnly = true,
                            enabled = false,
                            trailingIcon = {
                                IconButton(onClick = { expandedMetodo = true }) {
                                    Icon(Icons.Default.ArrowDropDown, null, tint = DarkPrimary)
                                }
                            }
                        )
                        Box(modifier = Modifier.matchParentSize().clickable { expandedMetodo = true })
                        DropdownMenu(
                            expanded = expandedMetodo,
                            onDismissRequest = { expandedMetodo = false },
                            modifier = Modifier.fillMaxWidth(0.85f).background(DarkSurfaceVariant)
                        ) {
                            listaMetodos.forEach { m ->
                                DropdownMenuItem(
                                    text = { Text(m, color = DarkOnBackground, fontFamily = FrostyFreshFontFamily) },
                                    onClick = {
                                        metodoPago = m
                                        expandedMetodo = false
                                    }
                                )
                            }
                        }
                    }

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
                        value = notas,
                        onValueChange = { notas = it },
                        label = "notas (opcional)",
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = false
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
                        val amountVal = monto.replace("$", "").trim().toDoubleOrNull()
                        if (amountVal == null) {
                            viewModel.setManualError("monto inválido")
                            return@Button
                        }
                        if (nombre.isBlank() || fechaCobro.isBlank()) {
                            viewModel.setManualError("campos obligatorios")
                            return@Button
                        }
                        viewModel.saveSubscription(
                            nombre = nombre,
                            monto = amountVal,
                            frecuencia = frecuencia,
                            fecha = fechaCobro,
                            metodoPago = metodoPago,
                            notas = notas,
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
