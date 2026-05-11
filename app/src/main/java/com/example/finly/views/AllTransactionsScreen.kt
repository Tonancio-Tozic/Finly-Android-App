package com.example.finly.views

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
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
import com.example.finly.viewModels.DashboardViewModel

// ── Mapa de iconos por categoría (Consistente) ──────────
private fun categoryIcon(category: String): ImageVector = when (category.lowercase()) {
    "food", "comida", "restaurante", "restaurant" -> Icons.Filled.Restaurant
    "transport", "transporte", "uber", "taxi"     -> Icons.Filled.DirectionsCar
    "entertainment", "entretenimiento"             -> Icons.Filled.Movie
    "health", "salud", "farmacia"                  -> Icons.Filled.LocalHospital
    "shopping", "compras", "ropa"                  -> Icons.Filled.ShoppingBag
    "services", "servicios", "internet", "luz"     -> Icons.Filled.Bolt
    "education", "educacion", "escuela"            -> Icons.Filled.School
    else                                            -> Icons.Filled.AttachMoney
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AllTransactionsView(
    navController: NavController,
    viewModel: DashboardViewModel = viewModel()
) {
    LaunchedEffect(Unit) { viewModel.loadDashboardData() }

    val data      = viewModel.dashboardData
    val isLoading = viewModel.isLoading
    val error     = viewModel.errorMessage

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text       = "movimientos",
                            fontFamily = OneSliceFontFamily,
                            fontSize   = 22.sp,
                            color      = DarkOnBackground
                        )
                        Text(
                            text       = "historial completo",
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
                    modifier  = Modifier.align(Alignment.Center).padding(20.dp),
                    textAlign = TextAlign.Center
                )
                data != null -> {
                    val allTransactions = (data.bankAccounts.flatMap { it.transactions } +
                            data.creditCards.flatMap { it.transactions })
                        .sortedByDescending { it.date ?: it.transactionDate ?: "" }

                    if (allTransactions.isEmpty()) {
                        Text(
                            text     = "no se encontraron movimientos",
                            modifier = Modifier.align(Alignment.Center),
                            fontFamily = FrostyFreshFontFamily,
                            color    = DarkOnSurfaceVariant
                        )
                    } else {
                        LazyColumn(
                            modifier       = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(20.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            itemsIndexed(allTransactions) { _, tx ->
                                TransactionFullItem(tx)
                            }
                            item { Spacer(modifier = Modifier.height(20.dp)) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun TransactionFullItem(tx: com.example.finly.data.Transaction) {
    val direction = tx.direction.lowercase()
    val isIncome = direction == "in" || 
                  direction == "income" || 
                  direction == "credit" || 
                  direction == "payment" || 
                  direction == "refund"

    val amtColor = if (isIncome) Color(0xFF4CAF50) else Color(0xFFFF4757)
    val amtSign  = if (isIncome) "+" else "-"

    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape    = RoundedCornerShape(20.dp),
        color    = DarkSurfaceVariant.copy(alpha = 0.35f),
        border   = androidx.compose.foundation.BorderStroke(1.dp, DarkOutline.copy(alpha = 0.1f))
    ) {
        Row(
            modifier          = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Ícono sobre base clara suavizada para contraste (Efecto Glass)
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color.White.copy(alpha = 0.35f))
                    .border(1.dp, amtColor.copy(alpha = 0.4f), RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = categoryIcon(tx.category), 
                    contentDescription = null,
                    tint = amtColor,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.width(16.dp))

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text       = tx.merchant ?: tx.description,
                    fontFamily = FrostyFreshFontFamily,
                    fontSize   = 16.sp,
                    fontWeight = FontWeight.Bold,
                    color      = DarkOnBackground,
                    maxLines   = 1,
                    overflow   = TextOverflow.Ellipsis
                )
                Text(
                    text       = (tx.categoryLabel ?: tx.category).lowercase() + " · " + ((tx.transactionDate ?: tx.date)?.take(10) ?: ""),
                    fontFamily = FrostyFreshFontFamily,
                    fontSize   = 12.sp,
                    color      = DarkOnSurfaceVariant.copy(alpha = 0.7f)
                )
            }

            Text(
                text       = "$amtSign$${"%.2f".format(kotlin.math.abs(tx.amount))}",
                fontFamily = FrostyFreshFontFamily,
                fontSize   = 16.sp,
                fontWeight = FontWeight.Bold,
                color      = amtColor
            )
        }
    }
}
