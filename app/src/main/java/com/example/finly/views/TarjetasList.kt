package com.example.finly.views

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.finly.ui.theme.*
import com.example.finly.utils.FrostyFreshFontFamily
import com.example.finly.viewModels.TarjetasViewModel
import com.example.finly.viewModels.ManualEntryViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TarjetasListView(
    navController: NavController,
    viewModel: TarjetasViewModel = viewModel()
) {
    LaunchedEffect(Unit) { viewModel.loadTarjetas() }

    val bankAccounts = viewModel.bankAccounts
    val creditCards  = viewModel.creditCards
    val isLoading    = viewModel.isLoading
    val error        = viewModel.errorMessage
    
    var selectedTab by remember { mutableIntStateOf(2) }
    var showUploadDialog by remember { mutableStateOf(false) }

    if (showUploadDialog) {
        val manualViewModel: ManualEntryViewModel = viewModel()
        LaunchedEffect(Unit) {
            manualViewModel.resetUploadState()
        }
        UploadEstadosDialog(
            viewModel = manualViewModel,
            isCreditCard = true,
            onDismiss = { showUploadDialog = false }
        )
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text       = "mis tarjetas",
                            fontFamily = OneSliceFontFamily,
                            fontSize   = 22.sp,
                            color      = DarkOnBackground
                        )
                        Text(
                            text       = "Cuentas y tarjetas registradas",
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
        bottomBar = {
            FinlyBottomNavBar(
                navController = navController,
                selectedTab   = selectedTab,
                onTabSelected = { selectedTab = it }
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
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(20.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                item {
                    // Acciones rápidas (Subir Estado)
                    MovimientoItemOption(
                        titulo = "subir estados de cuenta",
                        descripcion = "Sincroniza tus tarjetas automáticamente",
                        icon = Icons.Filled.CloudUpload,
                        color = Color(0xFF0866FF),
                        onClick = { showUploadDialog = true }
                    )
                }

                item {
                    // Acción 2: Agregar Tarjeta
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(54.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color(0xFF0866FF), Color(0xFF85B7EB))
                                )
                            )
                            .clickable { navController.navigate("tarjetas_route") },
                        contentAlignment = Alignment.Center
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Add, null, tint = Color.White, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text = "agregar tarjeta",
                                fontFamily = FrostyFreshFontFamily,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }

                // ── Lógica de contenido ──
                if (isLoading) {
                    item {
                        Box(Modifier.fillMaxWidth().padding(vertical = 40.dp), contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(color = DarkPrimary)
                        }
                    }
                } else if (error != null) {
                    // Si hay error, mostramos un mensaje formal en lugar del error técnico rancio
                    item {
                        Box(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 40.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No existen tarjetas registradas",
                                fontFamily = FrostyFreshFontFamily,
                                fontSize = 14.sp,
                                color = DarkOnSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 32.dp)
                            )
                        }
                    }
                } else if (bankAccounts.isEmpty() && creditCards.isEmpty()) {
                    item {
                        Box(
                            modifier = Modifier.fillMaxWidth().padding(vertical = 40.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "No se encontraron registros de tarjetas o cuentas bancarias vinculadas a su perfil.",
                                fontFamily = FrostyFreshFontFamily,
                                fontSize = 14.sp,
                                color = DarkOnSurfaceVariant,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(horizontal = 32.dp)
                            )
                        }
                    }
                } else {
                    // ── CUENTAS BANCARIAS ───────────────
                    if (bankAccounts.isNotEmpty()) {
                        item { Spacer(modifier = Modifier.height(8.dp)) }
                        item { HistorialListHeader("cuentas bancarias") }
                        items(bankAccounts) { account ->
                            TarjetaItemHistorial(
                                titular  = account.titular ?: "Titular",
                                banco    = account.banco,
                                numero   = account.accountNumber ?: "****",
                                tipo     = "Débito",
                                balance  = account.periods.firstOrNull()?.saldoFinal?.toDoubleOrNull() ?: 0.0,
                                currency = account.currency,
                                periodos = account.periods.map { it.periodo ?: "Sin nombre" },
                                onEliminar = { }
                            )
                        }
                    }

                    // ── TARJETAS DE CRÉDITO ───────────────
                    if (creditCards.isNotEmpty()) {
                        item { Spacer(modifier = Modifier.height(8.dp)) }
                        item { HistorialListHeader("tarjetas de crédito") }
                        items(creditCards) { card ->
                            TarjetaItemHistorial(
                                titular  = card.titular ?: "Titular",
                                banco    = card.banco,
                                numero   = "**** ${card.cardNumberLast4 ?: "XXXX"}",
                                tipo     = "Crédito",
                                balance  = card.periods?.firstOrNull()?.saldoFinal ?: 0.0,
                                currency = card.currency,
                                periodos = card.periods?.map { it.periodo ?: "Sin nombre" } ?: emptyList(),
                                onEliminar = { }
                            )
                        }
                    }
                }
                
                item { Spacer(modifier = Modifier.height(80.dp)) }
            }
        }
    }
}

@Composable
fun HistorialListHeader(text: String) {
    Text(
        text = text.uppercase(),
        fontFamily = FrostyFreshFontFamily,
        fontSize = 13.sp,
        fontWeight = FontWeight.Bold,
        color = DarkPrimary,
        modifier = Modifier.padding(start = 8.dp, bottom = 4.dp),
        letterSpacing = 1.sp
    )
}

@Composable
fun TarjetaItemHistorial(
    titular: String,
    banco: String,
    numero: String,
    tipo: String,
    balance: Double,
    currency: String,
    periodos: List<String>,
    onEliminar: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    
    val cardGradient = if (tipo.lowercase().contains("debito") || tipo.lowercase().contains("débito")) {
        Brush.linearGradient(listOf(Color(0xFF08508F), Color(0xFF185FA5)))
    } else {
        Brush.linearGradient(listOf(Color(0xFF0866FF), Color(0xFF378ADD)))
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(28.dp))
            .clickable { expanded = !expanded },
        color = DarkSurfaceVariant.copy(alpha = 0.4f),
        border = androidx.compose.foundation.BorderStroke(1.dp, DarkOutline.copy(alpha = 0.1f))
    ) {
        Column {
            // ── Card Header (Visual de Tarjeta) ──
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .background(cardGradient)
                    .padding(20.dp)
            ) {
                Column(verticalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxSize()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = banco,
                            color = Color.White,
                            fontFamily = FrostyFreshFontFamily,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Icon(
                            imageVector = Icons.Default.CreditCard,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.8f),
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Text(
                        text = numero,
                        color = Color.White,
                        fontFamily = FrostyFreshFontFamily,
                        fontSize = 20.sp,
                        letterSpacing = 2.sp,
                        fontWeight = FontWeight.Bold
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Column {
                            Text("Titular", fontSize = 10.sp, color = Color.White.copy(alpha = 0.6f))
                            Text(titular, color = Color.White, fontFamily = FrostyFreshFontFamily, fontSize = 14.sp)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Saldo actual", fontSize = 10.sp, color = Color.White.copy(alpha = 0.6f))
                            Text(
                                text = "$${"%.2f".format(balance)} $currency",
                                color = Color.White,
                                fontFamily = OneSliceFontFamily,
                                fontSize = 18.sp
                            )
                        }
                    }
                }
            }

            // ── Sección Expandible (Periodos) ──
            AnimatedVisibility(
                visible = expanded,
                enter = fadeIn() + expandVertically(),
                exit = fadeOut() + shrinkVertically()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "Estados de cuenta procesados",
                        fontFamily = FrostyFreshFontFamily,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkOnBackground
                    )
                    
                    Spacer(modifier = Modifier.height(12.dp))
                    
                    if (periodos.isEmpty()) {
                        Text(
                            "No hay periodos registrados aún",
                            fontSize = 12.sp,
                            color = DarkOnSurfaceVariant.copy(alpha = 0.6f)
                        )
                    } else {
                        periodos.forEach { period ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(DarkPrimary.copy(alpha = 0.1f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.History, null, tint = DarkPrimary, modifier = Modifier.size(16.dp))
                                }
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(
                                    text = period,
                                    fontFamily = FrostyFreshFontFamily,
                                    fontSize = 14.sp,
                                    color = DarkOnBackground,
                                    modifier = Modifier.weight(1f)
                                )
                                Icon(
                                    imageVector = Icons.Default.ChevronRight,
                                    contentDescription = null,
                                    tint = DarkOnSurfaceVariant.copy(alpha = 0.4f),
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            if (periodos.last() != period) {
                                HorizontalDivider(color = DarkOutline.copy(alpha = 0.1f))
                            }
                        }
                    }
                    
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    // Botón eliminar cuenta
                    TextButton(
                        onClick = onEliminar,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.textButtonColors(contentColor = Color(0xFFFF4757))
                    ) {
                        Icon(Icons.Default.Delete, null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("ELIMINAR ESTA CUENTA", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }
                }
            }
        }
    }
}
