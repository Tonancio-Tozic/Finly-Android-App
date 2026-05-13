package com.example.finly.views

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.finly.components.*
import com.example.finly.ui.theme.*
import com.example.finly.utils.FrostyFreshFontFamily
import com.example.finly.viewModels.ManualEntryViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BancosListView(
    navController: NavController,
    viewModel: com.example.finly.viewModels.StatementsViewModel = viewModel()
) {
    LaunchedEffect(Unit) { viewModel.loadAllStatementData() }

    val bankAccounts = viewModel.bankAccounts
    val isLoading    = viewModel.isLoading
    val error        = viewModel.errorMessage
    
    var showUploadDialog by remember { mutableStateOf(false) }

    if (showUploadDialog) {
        val manualViewModel: ManualEntryViewModel = viewModel()
        LaunchedEffect(Unit) {
            manualViewModel.resetUploadState()
        }
        UploadEstadosDialog(
            viewModel = manualViewModel,
            isCreditCard = false,
            onDismiss = { showUploadDialog = false }
        )
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text       = "tus cuentas",
                            fontFamily = OneSliceFontFamily,
                            fontSize   = 22.sp,
                            color      = DarkOnBackground
                        )
                        Text(
                            text       = "Cuentas bancarias de débito",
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
            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center), color = DarkPrimary)
            } else if (error != null) {
                Text(text = error, color = MaterialTheme.colorScheme.error, modifier = Modifier.align(Alignment.Center).padding(20.dp))
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    item {
                        // Acción Principal: Subir Estado
                        MovimientoItemOption(
                            titulo = "subir estados de cuenta",
                            descripcion = "Sincroniza tus cuentas automáticamente",
                            icon = Icons.Filled.CloudUpload,
                            color = Color(0xFF0866FF),
                            onClick = { showUploadDialog = true }
                        )
                    }

                    if (bankAccounts.isEmpty()) {
                        item {
                            Box(modifier = Modifier.fillMaxWidth().padding(top = 40.dp), contentAlignment = Alignment.Center) {
                                Text("No hay cuentas bancarias registradas", color = DarkOnSurfaceVariant.copy(alpha = 0.6f), fontFamily = FrostyFreshFontFamily)
                            }
                        }
                    } else {
                        item { HistorialListHeader("mis cuentas") }
                        items(bankAccounts) { account ->
                            TarjetaItemHistorial(
                                titular  = account.titular ?: "Titular",
                                banco    = account.banco,
                                numero   = account.accountNumber ?: "**** ****",
                                tipo     = "Débito",
                                balance  = account.periods.firstOrNull()?.saldoFinal?.toDoubleOrNull() ?: 0.0,
                                currency = account.currency,
                                periodos = account.periods.map { it.periodo ?: "Sin nombre" },
                                onEliminar = { 
                                    // Lógica para borrar
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
