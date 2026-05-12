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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.border
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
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

    val creditCards  = viewModel.creditCards
    val isLoading    = viewModel.isLoading
    val error        = viewModel.errorMessage
    
    var selectedTab by remember { mutableIntStateOf(2) }
    var showUploadDialog by remember { mutableStateOf(false) }

    if (showUploadDialog) {
        // Obtenemos una instancia para limpiar el estado
        val manualViewModel: com.example.finly.viewModels.ManualEntryViewModel = viewModel()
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
                        // Acción 2: Agregar Tarjeta (Estilo Login, integrado en la lista)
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
                                balance  = card.limit - card.available, // Calculamos el saldo usado
                                limit    = card.limit,
                                available = card.available,
                                currency = card.currency,
                                periodos = card.periods?.map { it.periodo ?: "Sin nombre" } ?: emptyList(),
                                onEliminar = { 
                                    // Aquí se llamaría al ViewModel para borrar
                                }
                            )
                        }
                    }
                    
                    item { Spacer(modifier = Modifier.height(80.dp)) }
                }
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
    limit: Double,
    available: Double,
    currency: String,
    periodos: List<String>,
    onEliminar: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    var mostrarConfirmacion by remember { mutableStateOf(false) }

    if (mostrarConfirmacion) {
        AlertDialog(
            onDismissRequest = { mostrarConfirmacion = false },
            containerColor = DarkPrimaryContainer,
            title = { Text("Eliminar tarjeta", fontFamily = FrostyFreshFontFamily, color = DarkOnBackground) },
            text = { Text("¿Estás seguro de que quieres eliminar esta tarjeta? Esta acción no se puede deshacer.", fontFamily = FrostyFreshFontFamily, color = DarkOnSurfaceVariant) },
            confirmButton = {
                TextButton(onClick = { 
                    onEliminar()
                    mostrarConfirmacion = false 
                }) {
                    Text("Eliminar", color = Color(0xFFFF4757), fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarConfirmacion = false }) {
                    Text("Cancelar", color = DarkOnSurfaceVariant)
                }
            }
        )
    }
    
    val isCredit = tipo.contains("Crédito", ignoreCase = true)
    
    // Gradientes diagonales: Sapphire Midnight (Oscurecido y con más profundidad)
    val cardGradient = if (isCredit) {
        Brush.linearGradient(
            colors = listOf(Color(0xFF163E71), Color(0xFF041021)), // Deep Sapphire to Midnight
            start = Offset(0f, 0f),
            end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
        )
    } else {
        Brush.linearGradient(
            colors = listOf(Color(0xFF1A2980), Color(0xFF26D0CE)), // Indigo to Turquoise
            start = Offset(0f, 0f),
            end = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
        )
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(cardGradient)
            // Borde de luz para separación total del fondo
            .border(
                width = 1.2.dp,
                color = Color.White.copy(alpha = 0.25f),
                shape = RoundedCornerShape(24.dp)
            )
            .clickable { expanded = !expanded }
    ) {
        // Capa de brillo diagonal (Shine effect)
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.linearGradient(
                        colors = listOf(Color.White.copy(alpha = 0.1f), Color.Transparent, Color.White.copy(alpha = 0.05f)),
                        start = Offset(0f, 0f),
                        end = Offset(1000f, 1000f)
                    )
                )
        )

        Column(modifier = Modifier.padding(24.dp)) {
            // Header: Banco + Tipo + Icono + Borrar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = banco,
                        fontFamily = FrostyFreshFontFamily,
                        fontSize   = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color      = Color.White
                    )
                    Text(
                        text = tipo,
                        fontFamily = FrostyFreshFontFamily,
                        fontSize   = 12.sp,
                        color      = Color.White.copy(alpha = 0.85f),
                        letterSpacing = 0.5.sp
                    )
                }
                
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = { mostrarConfirmacion = true }) {
                        Icon(
                            imageVector = Icons.Default.Delete,
                            contentDescription = "Eliminar",
                            tint = Color.White.copy(alpha = 0.6f),
                            modifier = Modifier.size(20.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Box(
                        modifier = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(Color.White.copy(alpha = 0.18f))
                            .border(0.5.dp, Color.White.copy(alpha = 0.2f), RoundedCornerShape(14.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if(isCredit) Icons.Default.CreditCard else Icons.Default.AccountBalance,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }
            
            Spacer(modifier = Modifier.height(28.dp))
            
            // Número de tarjeta con espaciado pro
            Text(
                text = numero,
                fontFamily = FrostyFreshFontFamily,
                fontSize = 24.sp,
                letterSpacing = 2.5.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White,
                modifier = Modifier.shadow(2.dp, RoundedCornerShape(4.dp), ambientColor = Color.Black)
            )
            
            Spacer(modifier = Modifier.height(20.dp))

            // Fila de información financiera
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                if (isCredit) {
                    Column {
                        Text("Límite", fontSize = 9.sp, color = Color.White.copy(alpha = 0.7f))
                        Text("$${"%.0f".format(limit)}", color = Color.White, fontFamily = FrostyFreshFontFamily, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Usado", fontSize = 9.sp, color = Color.White.copy(alpha = 0.7f))
                        Text("$${"%.0f".format(balance)}", color = Color.White, fontFamily = FrostyFreshFontFamily, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Disponible", fontSize = 9.sp, color = Color.White.copy(alpha = 0.7f))
                        Text("$${"%.0f".format(available)} $currency", color = Color.White, fontFamily = FrostyFreshFontFamily, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                    }
                } else {
                    Column {
                        Text("Saldo disponible", fontSize = 10.sp, color = Color.White.copy(alpha = 0.7f))
                        Text("$${"%.2f".format(balance)} $currency", color = Color.White, fontFamily = FrostyFreshFontFamily, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Fila inferior: Titular + Flecha expansión
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "titular",
                        fontFamily = FrostyFreshFontFamily,
                        fontSize = 10.sp,
                        color = Color.White.copy(alpha = 0.7f),
                        fontWeight = FontWeight.Medium
                    )
                    Text(
                        text = titular,
                        fontFamily = FrostyFreshFontFamily,
                        fontSize   = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color      = Color.White
                    )
                }
                
                // Botón de expansión más visible
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.1f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            
            // ── Lista de periodos (Desplegable con diseño limpio) ───
            AnimatedVisibility(
                visible = expanded,
                enter   = fadeIn() + expandVertically(),
                exit    = fadeOut() + shrinkVertically()
            ) {
                Column(modifier = Modifier.padding(top = 20.dp)) {
                    HorizontalDivider(color = Color.White.copy(alpha = 0.2f))
                    Spacer(modifier = Modifier.height(16.dp))
                    
                    Text(
                        text = "historial de estados",
                        fontFamily = FrostyFreshFontFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White.copy(alpha = 0.9f)
                    )
                    
                    if (periodos.isEmpty()) {
                        Text(
                            "Sin archivos procesados aún",
                            fontFamily = FrostyFreshFontFamily,
                            fontSize = 13.sp,
                            color = Color.White.copy(alpha = 0.6f),
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    } else {
                        Column(
                            modifier = Modifier.padding(top = 8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            periodos.forEach { period ->
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(12.dp))
                                        .background(Color.White.copy(alpha = 0.15f))
                                        .padding(horizontal = 14.dp, vertical = 12.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.History, 
                                        contentDescription = null, 
                                        tint = Color.White, 
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(10.dp))
                                    Text(
                                        text = period,
                                        fontFamily = FrostyFreshFontFamily,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = Color.White
                                    )
                                    Spacer(modifier = Modifier.weight(1f))
                                    Icon(
                                        imageVector = Icons.Default.ChevronRight,
                                        contentDescription = null,
                                        tint = Color.White.copy(alpha = 0.5f),
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
