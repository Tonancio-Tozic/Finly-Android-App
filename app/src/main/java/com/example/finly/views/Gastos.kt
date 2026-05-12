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
import androidx.compose.material.icons.filled.LocalAtm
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
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GastosView(
    navController: NavController,
    viewModel: ManualEntryViewModel = viewModel()
) {
    val focusManager = androidx.compose.ui.platform.LocalFocusManager.current
    var monto by rememberSaveable { mutableStateOf("") }
    var descripcion by rememberSaveable { mutableStateOf("") }
    var categoria by rememberSaveable { mutableStateOf("") }
    var fecha by rememberSaveable { mutableStateOf("") }

    val errorMessage = viewModel.errorMessage
    val isLoading = viewModel.isLoading

    var showDatePicker by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState()
    val formatter = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).apply {
        timeZone = TimeZone.getTimeZone("UTC")
    }

    // Lista de categorías para el dropdown
    val listaCategorias = listOf(
        "suscripciones", "transporte", "supermercado", "comida", "salud", "ropa",
        "compras_online", "servicios", "seguros", "educacion", "retiros",
        "transferencias", "comisiones", "pagos", "devoluciones", "ingresos",
        "prestamos", "otros"
    )
    var expanded by remember { mutableStateOf(false) }

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let { millis ->
                        val calendar = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
                        calendar.timeInMillis = millis
                        fecha = formatter.format(calendar.time)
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
                            text       = "registrar gasto",
                            fontFamily = OneSliceFontFamily,
                            fontSize   = 22.sp,
                            color      = DarkOnBackground
                        )
                        Text(
                            text       = "Registra tus salidas de dinero",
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
                        .background(Color(0xFFFF4757).copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.LocalAtm,
                        contentDescription = null,
                        tint = Color(0xFFFF4757),
                        modifier = Modifier.size(40.dp)
                    )
                }

                Spacer(modifier = Modifier.height(32.dp))

                Column(verticalArrangement = Arrangement.spacedBy(18.dp)) {
                    AppOutlinedTextField(
                        value = monto,
                        onValueChange = { monto = it },
                        label = "monto del gasto",
                        modifier = Modifier.fillMaxWidth(),
                        keyboardOptions = KeyboardOptions(
                            keyboardType = KeyboardType.Number,
                            imeAction = ImeAction.Done
                        ),
                        keyboardActions = KeyboardActions(
                            onDone = { focusManager.clearFocus() }
                        )
                    )

                    AppOutlinedTextField(
                        value = descripcion,
                        onValueChange = { descripcion = it },
                        label = "descripción",
                        modifier = Modifier.fillMaxWidth()
                    )

                    // Selector de categoría con Dropdown
                    Box(modifier = Modifier.fillMaxWidth()) {
                        AppOutlinedTextField(
                            value = categoria,
                            onValueChange = { },
                            label = "categoría",
                            modifier = Modifier.fillMaxWidth(),
                            readOnly = true,
                            enabled = false,
                            trailingIcon = {
                                IconButton(onClick = { expanded = true }) {
                                    Icon(Icons.Default.ArrowDropDown, null, tint = DarkPrimary)
                                }
                            }
                        )
                        Box(modifier = Modifier.matchParentSize().clickable { expanded = true })
                        
                        DropdownMenu(
                            expanded = expanded,
                            onDismissRequest = { expanded = false },
                            modifier = Modifier
                                .fillMaxWidth(0.85f)
                                .background(DarkSurfaceVariant)
                        ) {
                            listaCategorias.forEach { cat ->
                                DropdownMenuItem(
                                    text = { 
                                        Text(
                                            cat, 
                                            fontFamily = FrostyFreshFontFamily,
                                            color = DarkOnBackground
                                        ) 
                                    },
                                    onClick = {
                                        categoria = cat
                                        expanded = false
                                    }
                                )
                            }
                        }
                    }

                    Box(modifier = Modifier.fillMaxWidth().clickable { showDatePicker = true }) {
                        AppOutlinedTextField(
                            value = fecha,
                            onValueChange = { },
                            label = "fecha",
                            modifier = Modifier.fillMaxWidth(),
                            readOnly = true,
                            enabled = false,
                            trailingIcon = {
                                Icon(Icons.Default.CalendarMonth, null, tint = DarkPrimary)
                            }
                        )
                        Box(modifier = Modifier.matchParentSize().clickable { showDatePicker = true })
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
                        if (descripcion.isBlank() || fecha.isBlank() || categoria.isBlank()) {
                            viewModel.setManualError("campos obligatorios")
                            return@Button
                        }
                        viewModel.saveCashTransaction(
                            amount = amountVal,
                            desc = descripcion,
                            cat = categoria,
                            date = fecha,
                            type = "gasto",
                            onComplete = { navController.popBackStack() }
                        )
                    },
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = DarkPrimary),
                    enabled = !isLoading
                ) {
                    Text(
                        if (isLoading) "guardando..." else "guardar gasto",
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
