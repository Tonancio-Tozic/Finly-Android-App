package com.example.finly.views

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.finly.ui.theme.*
import com.example.finly.viewModels.StatementsViewModel
import com.example.finly.utils.FrostyFreshFontFamily

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HistorialEstadosView(
    navController: NavController,
    viewModel: StatementsViewModel = viewModel()
) {
    LaunchedEffect(Unit) { viewModel.loadAllStatementData() }

    val bankAccounts = viewModel.bankAccounts
    val creditCards  = viewModel.creditCards
    val isLoading    = viewModel.isLoading
    val error        = viewModel.errorMessage

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text       = "historial",
                            fontFamily = OneSliceFontFamily,
                            fontSize   = 22.sp,
                            color      = DarkOnBackground
                        )
                        Text(
                            text       = "Tus estados de cuenta procesados",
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
            when {
                isLoading -> CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                    color    = DarkPrimary
                )
                error != null -> Text(
                    text      = error,
                    color     = MaterialTheme.colorScheme.error,
                    modifier  = Modifier.align(Alignment.Center).padding(20.dp)
                )
                bankAccounts.isEmpty() && creditCards.isEmpty() -> {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            Icons.Filled.History, null,
                            tint = DarkOnSurfaceVariant.copy(alpha = 0.3f),
                            modifier = Modifier.size(64.dp)
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Text(
                            "No hay estados cargados aún",
                            color = DarkOnSurfaceVariant.copy(alpha = 0.6f),
                            fontFamily = FrostyFreshFontFamily
                        )
                    }
                }
                else -> {
                    LazyColumn(
                        modifier            = Modifier.fillMaxSize(),
                        contentPadding      = PaddingValues(20.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // ── CUENTAS DE BANCO ──────────────────
                        if (bankAccounts.isNotEmpty()) {
                            item { HistorialSectionHeader("Cuentas bancarias", Icons.Filled.AccountBalance) }
                            items(bankAccounts) { account ->
                                AccountStatementItem(
                                    name     = account.banco,
                                    subtitle = account.accountNumber ?: "Débito",
                                    periods  = account.periods?.map { it.periodo ?: "Sin fecha" } ?: emptyList()
                                )
                            }
                        }

                        // ── TARJETAS DE CRÉDITO ───────────────
                        if (creditCards.isNotEmpty()) {
                            item { HistorialSectionHeader("Tarjetas de crédito", Icons.Filled.CreditCard) }
                            items(creditCards) { card ->
                                AccountStatementItem(
                                    name     = card.banco,
                                    subtitle = "**** ${card.cardNumberLast4 ?: "XXXX"}",
                                    periods  = card.periods?.map { it.periodo ?: "Sin fecha" } ?: emptyList()
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun HistorialSectionHeader(text: String, icon: ImageVector) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier          = Modifier.padding(bottom = 8.dp, start = 4.dp)
    ) {
        Icon(icon, null, tint = DarkPrimary, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text       = text.lowercase(),
            fontFamily = FrostyFreshFontFamily,
            fontSize   = 14.sp,
            fontWeight = FontWeight.Bold,
            color      = DarkPrimary
        )
    }
}

@Composable
fun AccountStatementItem(
    name: String,
    subtitle: String,
    periods: List<String>
) {
    var expanded by remember { mutableStateOf(false) }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .clickable { expanded = !expanded },
        color  = DarkSurfaceVariant.copy(alpha = 0.35f),
        border = androidx.compose.foundation.BorderStroke(1.dp, DarkOutline.copy(alpha = 0.1f))
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier          = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(DarkPrimary.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Filled.AccountBalance,
                        contentDescription = null,
                        tint = DarkPrimary,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Spacer(modifier = Modifier.width(16.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text       = name,
                        fontFamily = FrostyFreshFontFamily,
                        fontSize   = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color      = DarkOnBackground
                    )
                    Text(
                        text       = subtitle,
                        fontFamily = FrostyFreshFontFamily,
                        fontSize   = 13.sp,
                        color      = DarkOnSurfaceVariant.copy(alpha = 0.7f)
                    )
                }
                Icon(
                    imageVector = if (expanded) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = null,
                    tint = DarkOnSurfaceVariant.copy(alpha = 0.5f)
                )
            }

            AnimatedVisibility(
                visible = expanded,
                enter   = fadeIn() + expandVertically()
            ) {
                Column(
                    modifier = Modifier.padding(top = 16.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    HorizontalDivider(color = DarkOutline.copy(alpha = 0.1f))
                    Spacer(modifier = Modifier.height(4.dp))
                    
                    if (periods.isEmpty()) {
                        Text(
                            "No hay periodos registrados",
                            fontSize = 12.sp,
                            color = DarkOnSurfaceVariant.copy(alpha = 0.5f),
                            modifier = Modifier.padding(start = 4.dp)
                        )
                    }

                    periods.forEach { period ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(DarkBackground.copy(alpha = 0.3f))
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Filled.History, null,
                                tint = DarkPrimary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(
                                text       = period,
                                fontFamily = FrostyFreshFontFamily,
                                fontSize   = 14.sp,
                                color      = DarkOnBackground
                            )
                            Spacer(modifier = Modifier.weight(1f))
                            Icon(
                                imageVector = Icons.Default.ChevronRight,
                                contentDescription = null,
                                tint = DarkOnSurfaceVariant.copy(alpha = 0.3f),
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}
 