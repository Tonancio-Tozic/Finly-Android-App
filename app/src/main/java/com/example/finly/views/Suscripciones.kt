package com.example.finly.views

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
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
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SuscripcionesView(
    navController: NavController,
    viewModel: ManualEntryViewModel = viewModel()
) {
    val focusManager = androidx.compose.ui.platform.LocalFocusManager.current
    
    // Cargar métodos de pago al iniciar
    LaunchedEffect(Unit) { viewModel.loadAll() }

    var nombre by rememberSaveable { mutableStateOf("") }
    var descripcion by rememberSaveable { mutableStateOf("") }
    var monto by rememberSaveable { mutableStateOf("") }
    var categoria by rememberSaveable { mutableStateOf("") }
    var frecuenciaLabel by rememberSaveable { mutableStateOf("Mensual") }
    var frecuenciaValue by rememberSaveable { mutableStateOf("monthly") }
    var fechaCobro by rememberSaveable { mutableStateOf("") }
    var isActive by rememberSaveable { mutableStateOf(true) }
    
    // Método de pago
    var selectedPaymentLabel by rememberSaveable { mutableStateOf("Efectivo") }
    var paymentMethodType by rememberSaveable { mutableStateOf("cash") }
    var selectedCardId by rememberSaveable { mutableStateOf<String?>(null) }
    var selectedAccountId by rememberSaveable { mutableStateOf<String?>(null) }

    val errorMessage = viewModel.errorMessage
    val isLoading = viewModel.isLoading

    // Dropdowns states
    var catExpanded by remember { mutableStateOf(false) }
    var freqExpanded by remember { mutableStateOf(false) }
    var payExpanded by remember { mutableStateOf(false) }

    val categorias = listOf("Entretenimiento", "Streaming", "Música", "Videojuegos", "Productividad", "Educación", "Salud", "Gym", "Cloud", "Otros")
    val frecuencias = listOf(
        "Mensual" to "monthly",
        "Anual" to "yearly",
        "Semanal" to "weekly",
        "Trimestral" to "quarterly"
    )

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
                            text       = "Gestiona tus pagos recurrentes",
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
                    // 1. Nombre
                    AppOutlinedTextField(
                        value = nombre,
                        onValueChange = { if (it.length <= 120) nombre = it },
                        label = "nombre del servicio (ej. Netflix)",
                        modifier = Modifier.fillMaxWidth()
                    )

                    // 2. Descripción
                    AppOutlinedTextField(
                        value = descripcion,
                        onValueChange = { if (it.length <= 300) descripcion = it },
                        label = "descripción (opcional)",
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = false
                    )

                    // 3. Monto
                    AppOutlinedTextField(
                        value = monto,
                        onValueChange = { 
                            if (it.isEmpty() || (it.toDoubleOrNull() != null && it.toDouble() >= 0)) {
                                monto = it
                            }
                        },
                        label = "monto del pago (MXN)",
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                    )

                    // 4. Categoría Dropdown
                    ExposedDropdownMenuBox(
                        expanded = catExpanded,
                        onExpandedChange = { catExpanded = !catExpanded }
                    ) {
                        OutlinedTextField(
                            value = categoria,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("categoría") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = catExpanded) },
                            modifier = Modifier.menuAnchor().fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                unfocusedBorderColor = Color.Gray.copy(alpha = 0.5f)
                            )
                        )
                        ExposedDropdownMenu(
                            expanded = catExpanded,
                            onDismissRequest = { catExpanded = false }
                        ) {
                            categorias.forEach { selectionOption ->
                                DropdownMenuItem(
                                    text = { Text(selectionOption) },
                                    onClick = {
                                        categoria = selectionOption
                                        catExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    // 5. Frecuencia Dropdown
                    ExposedDropdownMenuBox(
                        expanded = freqExpanded,
                        onExpandedChange = { freqExpanded = !freqExpanded }
                    ) {
                        OutlinedTextField(
                            value = frecuenciaLabel,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("frecuencia") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = freqExpanded) },
                            modifier = Modifier.menuAnchor().fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                unfocusedBorderColor = Color.Gray.copy(alpha = 0.5f)
                            )
                        )
                        ExposedDropdownMenu(
                            expanded = freqExpanded,
                            onDismissRequest = { freqExpanded = false }
                        ) {
                            frecuencias.forEach { (label, value) ->
                                DropdownMenuItem(
                                    text = { Text(label) },
                                    onClick = {
                                        frecuenciaLabel = label
                                        frecuenciaValue = value
                                        freqExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    // 6. Fecha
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

                    // 7. Método de pago Dropdown
                    ExposedDropdownMenuBox(
                        expanded = payExpanded,
                        onExpandedChange = { payExpanded = !payExpanded }
                    ) {
                        OutlinedTextField(
                            value = selectedPaymentLabel,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("método de pago") },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = payExpanded) },
                            modifier = Modifier.menuAnchor().fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedTextColor = Color.White,
                                unfocusedTextColor = Color.White,
                                unfocusedBorderColor = Color.Gray.copy(alpha = 0.5f)
                            )
                        )
                        ExposedDropdownMenu(
                            expanded = payExpanded,
                            onDismissRequest = { payExpanded = false }
                        ) {
                            // Opción Efectivo
                            DropdownMenuItem(
                                text = { Text("Efectivo") },
                                onClick = {
                                    selectedPaymentLabel = "Efectivo"
                                    paymentMethodType = "cash"
                                    selectedCardId = null
                                    selectedAccountId = null
                                    payExpanded = false
                                }
                            )
                            
                            // Cuentas de Débito
                            viewModel.misCuentas.forEach { account ->
                                DropdownMenuItem(
                                    text = { Text("${account.banco} Débito ****${account.accountNumber?.takeLast(4) ?: ""}") },
                                    onClick = {
                                        selectedPaymentLabel = "${account.banco} Débito ****${account.accountNumber?.takeLast(4) ?: ""}"
                                        paymentMethodType = "debit"
                                        selectedAccountId = account.id
                                        selectedCardId = null
                                        payExpanded = false
                                    }
                                )
                            }

                            // Tarjetas de Crédito
                            viewModel.misTarjetas.forEach { card ->
                                DropdownMenuItem(
                                    text = { Text("${card.banco} Crédito ****${card.cardNumberLast4 ?: ""}") },
                                    onClick = {
                                        selectedPaymentLabel = "${card.banco} Crédito ****${card.cardNumberLast4 ?: ""}"
                                        paymentMethodType = "credit"
                                        selectedCardId = card.id
                                        selectedAccountId = null
                                        payExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    // 8. Estado activo
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "suscripción activa",
                            fontFamily = FrostyFreshFontFamily,
                            fontSize = 16.sp,
                            color = DarkOnBackground
                        )
                        Switch(
                            checked = isActive,
                            onCheckedChange = { isActive = it },
                            colors = SwitchDefaults.colors(
                                checkedThumbColor = Color.White,
                                checkedTrackColor = DarkPrimary
                            )
                        )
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
                        val amountVal = monto.toDoubleOrNull()
                        if (amountVal == null) {
                            viewModel.setManualError("monto inválido")
                            return@Button
                        }
                        if (nombre.isBlank() || categoria.isBlank() || fechaCobro.isBlank()) {
                            viewModel.setManualError("campos obligatorios faltantes")
                            return@Button
                        }
                        viewModel.saveSubscription(
                            nombre = nombre,
                            monto = amountVal,
                            frecuencia = frecuenciaValue,
                            fecha = fechaCobro,
                            desc = descripcion,
                            categoria = categoria,
                            paymentMethodType = paymentMethodType,
                            cardId = selectedCardId,
                            accountId = selectedAccountId,
                            isActive = isActive,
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
