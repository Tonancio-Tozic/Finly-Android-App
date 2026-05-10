package com.example.finly.views

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TarjetasView(
    navController: NavController,
    viewModel: ManualEntryViewModel = viewModel()
) {
    val context = androidx.compose.ui.platform.LocalContext.current
    val sessionManager = remember { com.example.finly.utils.SessionManager(context) }
    val focusManager = androidx.compose.ui.platform.LocalFocusManager.current
    
    var titular by rememberSaveable { mutableStateOf(sessionManager.getUserName()) }
    var nombreBanco by rememberSaveable { mutableStateOf("") }
    var numeroTarjeta by rememberSaveable { mutableStateOf("") }
    var claveInterbancaria by rememberSaveable { mutableStateOf("") }
    var tipo by rememberSaveable { mutableStateOf("") }

    val errorMessage = viewModel.errorMessage
    val isLoading = viewModel.isLoading

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text       = "Nueva tarjeta",
                            fontFamily = OneSliceFontFamily,
                            fontSize   = 22.sp,
                            color      = DarkOnBackground
                        )
                        Text(
                            text       = "Registra un nuevo método de pago",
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
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color.Transparent
                )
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
                Spacer(modifier = Modifier.height(16.dp))

                // Vista previa de tarjeta dinámica
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(180.dp)
                        .background(
                            Brush.linearGradient(listOf(Color(0xFF0866FF), Color(0xFF85B7EB))),
                            shape = RoundedCornerShape(24.dp)
                        )
                        .padding(24.dp)
                ) {
                    Column(verticalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxSize()) {
                        Text(
                            nombreBanco.ifBlank { "Nombre del banco" },
                            color = Color.White,
                            fontFamily = FrostyFreshFontFamily,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            numeroTarjeta.ifBlank { "**** **** **** ****" },
                            color = Color.White,
                            fontFamily = FrostyFreshFontFamily,
                            fontSize = 22.sp,
                            letterSpacing = 2.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            titular.ifBlank { "Nombre del titular" },
                            color = Color.White,
                            fontFamily = FrostyFreshFontFamily,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Spacer(modifier = Modifier.height(32.dp))

                // FORMULARIO
                Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    AppOutlinedTextField(
                        value = titular,
                        onValueChange = { titular = it },
                        label = "Nombre del titular",
                        modifier = Modifier.fillMaxWidth()
                    )

                    AppOutlinedTextField(
                        value = nombreBanco,
                        onValueChange = { nombreBanco = it },
                        label = "Nombre del banco",
                        modifier = Modifier.fillMaxWidth()
                    )

                    AppOutlinedTextField(
                        value = numeroTarjeta,
                        onValueChange = { numeroTarjeta = it },
                        label = "Número de tarjeta",
                        modifier = Modifier.fillMaxWidth()
                    )

                    AppOutlinedTextField(
                        value = claveInterbancaria,
                        onValueChange = { claveInterbancaria = it },
                        label = "Clabe interbancaria",
                        modifier = Modifier.fillMaxWidth()
                    )

                    AppOutlinedTextField(
                        value = tipo,
                        onValueChange = { tipo = it },
                        label = "Tipo de tarjeta (crédito / débito)",
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                if (errorMessage != null) {
                    Spacer(modifier = Modifier.height(16.dp))
                    Text(text = errorMessage, color = MaterialTheme.colorScheme.error, fontSize = 14.sp)
                }

                Spacer(modifier = Modifier.height(32.dp))

                // BOTÓN GUARDAR
                Button(
                    onClick = {
                        focusManager.clearFocus()
                        if (titular.isBlank() || nombreBanco.isBlank() || numeroTarjeta.isBlank() || claveInterbancaria.isBlank() || tipo.isBlank()) {
                            viewModel.errorMessage = "Campos incompletos"
                            return@Button
                        }
                        
                        viewModel.saveTarjeta(
                            titular = titular,
                            banco = nombreBanco,
                            numero = numeroTarjeta,
                            clabe = claveInterbancaria,
                            tipo = tipo,
                            onComplete = {
                                navController.popBackStack()
                            }
                        )
                    },
                    modifier = Modifier.fillMaxWidth().height(54.dp),
                    shape = RoundedCornerShape(16.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = DarkPrimary),
                    enabled = !isLoading
                ) {
                    Text(
                        if (isLoading) "Guardando..." else "Guardar tarjeta",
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
