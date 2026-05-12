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
import androidx.compose.material.icons.filled.NotificationsActive
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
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
import java.util.Date
import java.util.Locale
import java.util.TimeZone

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecordatoriosView(
    navController: NavController,
    viewModel: ManualEntryViewModel = viewModel(),
) {
    val focusManager = androidx.compose.ui.platform.LocalFocusManager.current
    var titulo by rememberSaveable { mutableStateOf("") }
    var descripcion by rememberSaveable { mutableStateOf("") }
    var monto by rememberSaveable { mutableStateOf("") }
    var categoria by rememberSaveable { mutableStateOf("") }
    var frecuencia by rememberSaveable { mutableStateOf("") }
    var reminderDate by rememberSaveable { mutableStateOf("") }
    var nextReminderDate by rememberSaveable { mutableStateOf("") }

    val errorMessage = viewModel.errorMessage
    val isLoading = viewModel.isLoading

    val listaCategorias = listOf(
        "suscripciones", "transporte", "supermercado", "comida", "salud", "ropa",
        "compras_online", "servicios", "seguros", "educacion", "retiros",
        "transferencias", "comisiones", "pagos", "devoluciones", "ingresos",
        "prestamos", "otros"
    )
    val listaFrecuencias = listOf("once", "daily", "weekly", "biweekly", "monthly", "yearly")

    var expandedCat by remember { mutableStateOf(false) }
    var expandedFreq by remember { mutableStateOf(false) }

    // Date pickers
    var showReminderDatePicker by remember { mutableStateOf(false) }
    var showNextReminderDatePicker by remember { mutableStateOf(false) }
    val reminderDatePickerState = rememberDatePickerState()
    val nextReminderDatePickerState = rememberDatePickerState()
    val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }

    if (showReminderDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showReminderDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        reminderDatePickerState.selectedDateMillis?.let { millis ->
                            reminderDate = formatter.format(Date(millis))
                        }
                        showReminderDatePicker = false
                    }
                ) { Text("ok") }
            },
            dismissButton = {
                TextButton(onClick = { showReminderDatePicker = false }) { Text("cancelar") }
            }
        ) { DatePicker(state = reminderDatePickerState) }
    }

    if (showNextReminderDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showNextReminderDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        nextReminderDatePickerState.selectedDateMillis?.let { millis ->
                            nextReminderDate = formatter.format(Date(millis))
                        }
                        showNextReminderDatePicker = false
                    }
                ) { Text("ok") }
            },
            dismissButton = {
                TextButton(onClick = { showNextReminderDatePicker = false }) { Text("cancelar") }
            }
        ) { DatePicker(state = nextReminderDatePickerState) }
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "nuevo recordatorio",
                            fontFamily = OneSliceFontFamily,
                            fontSize = 22.sp,
                            color = DarkOnBackground
                        )
                        Text(
                            text = "Establece tus próximas alertas",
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
                        imageVector = Icons.Filled.NotificationsActive,
                        contentDescription = null,
                        tint = Color(0xFF0866FF),
                        modifier = Modifier.size(40.dp)
                    )
                }

                Spacer(modifier = Modifier.height(32.dp))

                Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
                    AppOutlinedTextField(
                        value = titulo,
                        onValueChange = { titulo = it },
                        label = "título",
                        modifier = Modifier.fillMaxWidth()
                    )

                    AppOutlinedTextField(
                        value = descripcion,
                        onValueChange = { descripcion = it },
                        label = "descripción",
                        modifier = Modifier.fillMaxWidth()
                    )

                    AppOutlinedTextField(
                        value = monto,
                        onValueChange = { monto = it },
                        label = "monto",
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = { focusManager.clearFocus() }
                        )
                    )

                    // Categoría Dropdown
                    Box(modifier = Modifier.fillMaxWidth()) {
                        AppOutlinedTextField(
                            value = categoria,
                            onValueChange = { },
                            label = "categoría",
                            modifier = Modifier.fillMaxWidth(),
                            readOnly = true,
                            enabled = false,
                            trailingIcon = {
                                IconButton(onClick = { expandedCat = true }) {
                                    Icon(Icons.Default.ArrowDropDown, null, tint = DarkPrimary)
                                }
                            }
                        )
                        Box(modifier = Modifier.matchParentSize().clickable { expandedCat = true })
                        DropdownMenu(
                            expanded = expandedCat,
                            onDismissRequest = { expandedCat = false },
                            modifier = Modifier.fillMaxWidth(0.85f).background(DarkSurfaceVariant)
                        ) {
                            listaCategorias.forEach { cat ->
                                DropdownMenuItem(
                                    text = { Text(cat, color = DarkOnBackground, fontFamily = FrostyFreshFontFamily) },
                                    onClick = {
                                        categoria = cat
                                        expandedCat = false
                                    }
                                )
                            }
                        }
                    }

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

                    // Reminder Date (Fecha inicial)
                    Box(modifier = Modifier.fillMaxWidth().clickable { showReminderDatePicker = true }) {
                        AppOutlinedTextField(
                            value = reminderDate,
                            onValueChange = { },
                            label = "fecha de inicio",
                            modifier = Modifier.fillMaxWidth(),
                            readOnly = true,
                            enabled = false,
                            trailingIcon = {
                                Icon(Icons.Default.CalendarMonth, null, tint = DarkPrimary)
                            }
                        )
                        Box(modifier = Modifier.matchParentSize().clickable { showReminderDatePicker = true })
                    }

                    // Next Reminder Date (Próximo recordatorio)
                    Box(modifier = Modifier.fillMaxWidth().clickable { showNextReminderDatePicker = true }) {
                        AppOutlinedTextField(
                            value = nextReminderDate,
                            onValueChange = { },
                            label = "próxima alerta",
                            modifier = Modifier.fillMaxWidth(),
                            readOnly = true,
                            enabled = false,
                            trailingIcon = {
                                Icon(Icons.Default.CalendarMonth, null, tint = DarkPrimary)
                            }
                        )
                        Box(modifier = Modifier.matchParentSize().clickable { showNextReminderDatePicker = true })
                    }
                }

                errorMessage?.let {
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(text = it, color = MaterialTheme.colorScheme.error, fontSize = 14.sp)
                }

                Spacer(modifier = Modifier.height(40.dp))

                Button(
                    onClick = {
                        focusManager.clearFocus()
                        val mStr = monto.replace("$", "").trim()
                        val m = mStr.toDoubleOrNull() ?: 0.0
                        if (titulo.isBlank() || frecuencia.isBlank() || reminderDate.isBlank()) {
                            viewModel.setManualError("Título, frecuencia y fecha son obligatorios")
                            return@Button
                        }
                        viewModel.saveReminder(
                            titulo = titulo,
                            descripcion = descripcion,
                            monto = m,
                            categoria = categoria,
                            frecuencia = frecuencia,
                            reminderDate = reminderDate,
                            nextReminderDate = nextReminderDate,
                            onComplete = { navController.popBackStack() }
                        )
                    },
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = DarkPrimary),
                    enabled = !isLoading
                ) {
                    Text(
                        if (isLoading) "guardando..." else "guardar recordatorio",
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
