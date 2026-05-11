package com.example.finly.views

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.finly.data.CreditCard
import com.example.finly.data.Transaction
import com.example.finly.ui.theme.*
import com.example.finly.utils.FrostyFreshFontFamily
import com.example.finly.viewModels.DashboardViewModel

// ── Mapa de iconos por categoría ──────────────────────────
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

private fun categoryColor(index: Int): Color = when (index % 6) {
    0    -> Color(0xFF007AFF) // Azul Eléctrico
    1    -> Color(0xFF00D2FF) // Cian Neón
    2    -> Color(0xFF5AC8FA) // Azul Turquesa
    3    -> Color(0xFF1D4ED8) // Azul Cobalto Vibrante
    4    -> Color(0xFF00C7FF) // Azul Celeste Brillante
    else -> Color(0xFF3498DB) // Azul Acero Claro
}

// ── Avatar con menú desplegable ───────────────────────────
@Composable
fun UserAvatarMenu(
    userName: String,
    navController: NavController,
    onUploadEstados: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }
    val initial = userName.firstOrNull()?.uppercaseChar() ?: 'U'

    Box {
        // Círculo avatar
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        colors = listOf(Color(0xFF0866FF), Color(0xFF378ADD)),
                        start  = Offset(0f, 0f),
                        end    = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
                    )
                )
                .border(2.dp, Color(0xFF85B7EB).copy(alpha = 0.6f), CircleShape)
                .clickable { menuExpanded = true },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text  = initial.toString(),
                style = TextStyle(
                    fontFamily = FrostyFreshFontFamily,
                    fontSize   = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color      = Color.White
                )
            )
        }

        // Dropdown menú
        DropdownMenu(
            expanded         = menuExpanded,
            onDismissRequest = { menuExpanded = false },
            modifier = Modifier
                .clip(RoundedCornerShape(16.dp))
                .background(DarkSurfaceVariant)
                .width(200.dp)
        ) {
            // Header del menú
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(DarkPrimaryContainer)
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Text(
                    text  = userName,
                    style = TextStyle(
                        fontFamily = FrostyFreshFontFamily,
                        fontSize   = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color      = DarkOnBackground
                    )
                )
                Text(
                    text  = "Mi cuenta",
                    style = TextStyle(fontSize = 11.sp, color = DarkOnSurfaceVariant.copy(alpha = 0.6f))
                )
            }

            HorizontalDivider(color = DarkOutline.copy(alpha = 0.15f))

            // Subir estados de cuenta
            DropdownMenuItem(
                text = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector        = Icons.Filled.CloudUpload,
                            contentDescription = null,
                            tint               = Color(0xFF85B7EB),
                            modifier           = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text  = "Subir estados",
                            style = TextStyle(
                                fontFamily = FrostyFreshFontFamily,
                                fontSize   = 13.sp,
                                color      = DarkOnBackground
                            )
                        )
                    }
                },
                onClick = {
                    menuExpanded = false
                    onUploadEstados()
                }
            )

            HorizontalDivider(color = DarkOutline.copy(alpha = 0.1f))

            // Cerrar sesión
            DropdownMenuItem(
                text = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector        = Icons.AutoMirrored.Filled.Logout,
                            contentDescription = null,
                            tint               = Color(0xFFFF4757),
                            modifier           = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text  = "Cerrar sesión",
                            style = TextStyle(
                                fontFamily = FrostyFreshFontFamily,
                                fontSize   = 13.sp,
                                color      = Color(0xFFFF4757)
                            )
                        )
                    }
                },
                onClick = {
                    menuExpanded = false
                    val context = navController.context
                    val sessionManager = com.example.finly.utils.SessionManager(context)
                    sessionManager.logout()
                    navController.navigate("login_route") {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
    }
}

// ── DashboardView principal ───────────────────────────────
@Composable
fun DashboardView(
    navController: NavController,
    dashboardViewModel: DashboardViewModel = viewModel()
) {
    LaunchedEffect(Unit) { dashboardViewModel.loadDashboardData() }

    val data      = dashboardViewModel.dashboardData
    val isLoading = dashboardViewModel.isLoading
    val error     = dashboardViewModel.errorMessage
    var selectedTab       by remember { mutableIntStateOf(0) }
    var showUploadDialog  by remember { mutableStateOf(false) }

    if (showUploadDialog) {
        val manualViewModel: com.example.finly.viewModels.ManualEntryViewModel = viewModel()
        LaunchedEffect(Unit) {
            manualViewModel.resetUploadState()
        }
        UploadEstadosDialog(
            viewModel = manualViewModel,
            onDismiss = { showUploadDialog = false }
        )
    }

    Scaffold(
        containerColor = Color.Transparent,
        bottomBar = {
            FinlyBottomNavBar(
                navController   = navController,
                selectedTab     = selectedTab,
                onTabSelected   = { selectedTab = it }
            )
        }
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize()) {

            Box(modifier = Modifier.fillMaxSize().background(FinlyTheme.gradients.mainBackground))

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

                    val userName      = data.user.name?.split(" ")?.firstOrNull() ?: "Usuario"
                    val hour          = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
                    val (greeting, greetingIcon) = when (hour) {
                        in 0..11  -> "Buenos días, $userName" to Icons.Filled.WbSunny
                        in 12..18 -> "Buenas tardes, $userName" to Icons.Filled.WbCloudy
                        else      -> "Buenas noches, $userName" to Icons.Filled.NightsStay
                    }

                    val income        = data.summary?.totalIncome ?: data.financialProfile?.monthlyIncome ?: 0.0
                    val mainAccount   = data.bankAccounts.firstOrNull()
                    val balance       = mainAccount?.balance ?: 0.0
                    val currency      = mainAccount?.currency ?: "MXN"
                    val totalExpenses = data.summary?.totalExpenses ?: 0.0
                    val net           = income - totalExpenses

                    val allTransactions = (data.bankAccounts.flatMap { it.transactions } +
                            data.creditCards.flatMap { it.transactions })
                        .sortedByDescending { it.date ?: it.transactionDate ?: "" }

                    val byCategory = allTransactions
                        .filter { 
                            val dir = it.direction.lowercase()
                            dir == "out" || dir == "expense" || dir == "charge" || dir == "debit" 
                        }
                        .groupBy { it.categoryLabel ?: it.category }
                        .mapValues { entry -> entry.value.sumOf { kotlin.math.abs(it.amount) } }
                        .toList()
                        .sortedByDescending { it.second }

                    val totalExpensesCalculated = byCategory.sumOf { it.second }

                    val recentTx = allTransactions.take(5)

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .padding(top = 28.dp)
                            .padding(horizontal = 20.dp)
                            .verticalScroll(rememberScrollState())
                    ) {

                        // ── Header: saludo + avatar ───────────
                        Row(
                            modifier          = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Saludo centrado que ocupa el espacio restante
                            Row(
                                modifier          = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector        = greetingIcon,
                                    contentDescription = null,
                                    tint               = DarkPrimary,
                                    modifier           = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text  = greeting,
                                    style = TextStyle(
                                        fontFamily = FrostyFreshFontFamily,
                                        fontSize   = 24.sp,
                                        fontWeight = FontWeight.Bold,
                                        color      = DarkOnBackground
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            // Avatar con menú
                            UserAvatarMenu(
                                userName       = data.user.name ?: "Usuario",
                                navController  = navController,
                                onUploadEstados = { showUploadDialog = true }
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text      = "Tu resumen financiero está listo",
                            modifier  = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center,
                            style     = TextStyle(
                                fontSize = 14.sp,
                                color    = DarkOnSurfaceVariant.copy(alpha = 0.7f)
                            )
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        SaldoCard(
                            balance       = balance,
                            currency      = currency,
                            income        = income,
                            totalExpenses = totalExpenses,
                            net           = net
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        if (data.creditCards.isNotEmpty()) {
                            SectionTitle("mis tarjetas")
                            Spacer(modifier = Modifier.height(10.dp))
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                contentPadding        = PaddingValues(end = 4.dp)
                            ) {
                                items(data.creditCards) { card -> CreditCardItem(card) }
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                        }

                        if (byCategory.isNotEmpty()) {
                            SectionTitle("Gastos por categoría")
                            Spacer(modifier = Modifier.height(10.dp))
                            GastosCategoryCard(byCategory = byCategory, totalExpenses = totalExpensesCalculated)
                            Spacer(modifier = Modifier.height(16.dp))
                        }

                        if (recentTx.isNotEmpty()) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                SectionTitle("Movimientos recientes")
                                Text(
                                    text = "ver más",
                                    fontFamily = FrostyFreshFontFamily,
                                    fontSize = 14.sp,
                                    color = DarkPrimary,
                                    modifier = Modifier.clickable { 
                                        navController.navigate("all_transactions_route") 
                                    }
                                )
                            }
                            Spacer(modifier = Modifier.height(10.dp))
                            RecentTransactionsCard(transactions = recentTx)
                        }

                        Spacer(modifier = Modifier.height(24.dp))
                    }
                }
            }
        }
    }
}

// ── SaldoCard ─────────────────────────────────────────────
@Composable
fun SaldoCard(
    balance: Double,
    currency: String,
    income: Double,
    totalExpenses: Double,
    net: Double
) {
    val total       = (income + totalExpenses).coerceAtLeast(1.0)
    val incomeRatio = (income / total).toFloat().coerceIn(0f, 1f)
    val expRatio    = (totalExpenses / total).toFloat().coerceIn(0f, 1f)
    val netColor    = if (net >= 0) Color(0xFF4CAF50) else Color(0xFFFF4757)

    FinlyCard {
        Column(modifier = Modifier.padding(20.dp)) {

            Text(
                text       = "saldo disponible",
                fontFamily = FrostyFreshFontFamily,
                fontSize   = 13.sp,
                color      = DarkOnSurfaceVariant.copy(alpha = 0.7f)
            )
            Spacer(modifier = Modifier.height(4.dp))

            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text       = "$${"%.2f".format(balance)}",
                    fontFamily = FrostyFreshFontFamily,
                    fontSize   = 40.sp,
                    fontWeight = FontWeight.Bold,
                    color      = DarkOnBackground
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text     = currency,
                    modifier = Modifier.padding(bottom = 7.dp),
                    style    = TextStyle(
                        fontFamily = FrostyFreshFontFamily,
                        fontSize   = 14.sp,
                        fontWeight = FontWeight.SemiBold,
                        color      = DarkOnSurfaceVariant
                    )
                )
            }

            // Balance neto pill
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(20.dp))
                    .background(netColor.copy(alpha = 0.12f))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = if (net >= 0) Icons.AutoMirrored.Filled.TrendingUp
                                      else Icons.AutoMirrored.Filled.TrendingDown,
                        contentDescription = null,
                        tint     = netColor,
                        modifier = Modifier.size(14.dp)
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(
                        text       = "${if (net >= 0) "+" else ""}$${"%.2f".format(net)} balance neto",
                        fontFamily = FrostyFreshFontFamily,
                        fontSize   = 12.sp,
                        color      = netColor,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))
            HorizontalDivider(color = DarkOutline.copy(alpha = 0.15f))
            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                MiniStatBox(
                    label    = "ingresos",
                    value    = "$${"%.0f".format(income)}",
                    icon     = Icons.AutoMirrored.Filled.TrendingUp,
                    color    = Color(0xFF4CAF50),
                    modifier = Modifier.weight(1f)
                )
                MiniStatBox(
                    label    = "gastos",
                    value    = "$${"%.0f".format(totalExpenses)}",
                    icon     = Icons.AutoMirrored.Filled.TrendingDown,
                    color    = Color(0xFFFF4757),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text       = "ingresos vs gastos",
                fontFamily = FrostyFreshFontFamily,
                fontSize   = 11.sp,
                color      = DarkOnSurfaceVariant.copy(alpha = 0.6f)
            )
            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
            ) {
                if (incomeRatio > 0f) Box(
                    modifier = Modifier
                        .weight(incomeRatio)
                        .fillMaxHeight()
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFF2E7D32), Color(0xFF4CAF50))
                            )
                        )
                )
                if (expRatio > 0f) Box(
                    modifier = Modifier
                        .weight(expRatio)
                        .fillMaxHeight()
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFFFF4757), Color(0xFFFF6B6B))
                            )
                        )
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                LegendDot("ingresos", Color(0xFF4CAF50))
                LegendDot("gastos",   Color(0xFFFF4757))
            }
        }
    }
}

// ── CreditCardItem ────────────────────────────────────────
@Composable
fun CreditCardItem(card: CreditCard) {
    val usedRatio = if (card.limit > 0) (card.balance / card.limit).toFloat().coerceIn(0f, 1f) else 0f
    val usedColor = when {
        usedRatio > 0.8f -> Color(0xFFFF4757)
        usedRatio > 0.5f -> Color(0xFFFFB347)
        else             -> Color(0xFF4CAF50)
    }

    Box(
        modifier = Modifier
            .width(240.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(DarkSurfaceVariant.copy(alpha = 0.5f))
            .padding(18.dp)
    ) {
        Column {
            Text(
                text = "tarjeta de crédito",
                style = TextStyle(
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkPrimary.copy(alpha = 0.8f),
                    letterSpacing = 0.2.sp
                )
            )

            Spacer(modifier = Modifier.height(2.dp))

            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment     = Alignment.CenterVertically
            ) {
                Text(
                    text  = card.name,
                    style = TextStyle(
                        fontFamily = FrostyFreshFontFamily,
                        fontSize   = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color      = DarkOnBackground
                    ),
                    maxLines  = 1,
                    overflow  = TextOverflow.Ellipsis,
                    modifier  = Modifier.weight(1f)
                )
                Icon(
                    imageVector        = Icons.Filled.CreditCard,
                    contentDescription = null,
                    tint               = DarkPrimary,
                    modifier           = Modifier.size(20.dp)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text  = "saldo disponible",
                style = TextStyle(fontSize = 14.sp, color = DarkOnSurfaceVariant)
            )
            Text(
                text  = "$${"%.2f".format(card.available)}",
                style = TextStyle(
                    fontFamily = FrostyFreshFontFamily,
                    fontSize   = 24.sp,
                    fontWeight = FontWeight.Bold,
                    color      = DarkOnBackground
                )
            )

            Spacer(modifier = Modifier.height(10.dp))

            // Barra de uso
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(RoundedCornerShape(3.dp))
                    .background(DarkPrimaryContainer)
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth(usedRatio)
                        .fillMaxHeight()
                        .clip(RoundedCornerShape(3.dp))
                        .background(usedColor)
                )
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text  = "límite: $${"%.0f".format(card.limit)}",
                    style = TextStyle(fontSize = 13.sp, color = DarkOnSurfaceVariant)
                )
                Text(
                    text  = "usado: $${"%.0f".format(card.balance)}",
                    style = TextStyle(fontSize = 13.sp, color = DarkOnSurfaceVariant)
                )
            }

            card.dueDate?.let {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text  = "vence: $it",
                    style = TextStyle(fontSize = 13.sp, color = Color(0xFFFFB347))
                )
            }
        }
    }
}

// ── Gastos por categoría con dona ─────────────────────────
@Composable
fun GastosCategoryCard(
    byCategory: List<Pair<String, Double>>,
    totalExpenses: Double
) {
    val slices = byCategory.mapIndexed { i, (cat, amount) ->
        DonutSlice(cat, amount, categoryColor(i))
    }

    FinlyCard {
        Column(modifier = Modifier.padding(20.dp)) {

            // ── Dona centrada con total en el medio ───────
            Box(
                modifier          = Modifier.fillMaxWidth(),
                contentAlignment  = Alignment.Center
            ) {
                DonutChart(
                    slices   = slices,
                    modifier = Modifier.size(160.dp)
                )
                // Total en el centro de la dona
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text       = "total",
                        fontFamily = FrostyFreshFontFamily,
                        fontSize   = 10.sp,
                        color      = DarkOnSurfaceVariant.copy(alpha = 0.6f)
                    )
                    Text(
                        text       = "$${"%.0f".format(totalExpenses)}",
                        fontFamily = FrostyFreshFontFamily,
                        fontSize   = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color      = DarkOnBackground
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            // ── Chips de leyenda horizontal (Centrados y más grandes) ───
            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment     = Alignment.CenterVertically
            ) {
                slices.take(4).forEach { slice ->
                    val pct = if (totalExpenses > 0)
                        (slice.value / totalExpenses * 100).toInt() else 0
                    Row(
                        modifier = Modifier
                            .padding(horizontal = 5.dp)
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color.White.copy(alpha = 0.1f))
                            .padding(horizontal = 12.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(slice.color)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text       = "$pct%",
                            fontFamily = FrostyFreshFontFamily,
                            fontSize   = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color      = Color.White
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = DarkOutline.copy(alpha = 0.15f))
            Spacer(modifier = Modifier.height(14.dp))

            // ── Lista de categorías rediseñada ────────────
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                byCategory.forEachIndexed { i, (cat, amount) ->
                    val pct        = if (totalExpenses > 0)
                        (amount / totalExpenses).toFloat() else 0f
                    val color      = categoryColor(i)
                    val animRatio  by animateFloatAsState(
                        targetValue   = pct,
                        animationSpec = tween(800, delayMillis = i * 80),
                        label         = "cat$i"
                    )

                    Row(
                        modifier          = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        // Ícono sobre base clara suavizada para contraste
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color.White.copy(alpha = 0.35f))
                                .border(1.dp, color.copy(alpha = 0.4f), RoundedCornerShape(12.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector        = categoryIcon(cat),
                                contentDescription = null,
                                tint               = color,
                                modifier           = Modifier.size(18.dp)
                            )
                        }

                        Spacer(modifier = Modifier.width(12.dp))

                        // Nombre + barra
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                modifier              = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment     = Alignment.CenterVertically
                            ) {
                                Text(
                                    text       = cat.lowercase()
                                        .replaceFirstChar { it.uppercase() },
                                    fontFamily = FrostyFreshFontFamily,
                                    fontSize   = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color      = DarkOnBackground,
                                    maxLines   = 1,
                                    overflow   = TextOverflow.Ellipsis,
                                    modifier   = Modifier.weight(1f)
                                )
                                Text(
                                    text       = "$${"%.0f".format(amount)}",
                                    fontFamily = FrostyFreshFontFamily,
                                    fontSize   = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color      = DarkOnBackground
                                )
                            }

                            Spacer(modifier = Modifier.height(5.dp))

                            // Barra con gradiente animada
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(5.dp)
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(DarkPrimaryContainer.copy(alpha = 0.5f))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(animRatio)
                                        .fillMaxHeight()
                                        .clip(RoundedCornerShape(3.dp))
                                        .background(
                                            Brush.horizontalGradient(
                                                listOf(color.copy(alpha = 0.5f), color)
                                            )
                                        )
                                )
                            }

                            Spacer(modifier = Modifier.height(2.dp))

                            Text(
                                text       = "${(pct * 100).toInt()}% del total",
                                fontFamily = FrostyFreshFontFamily,
                                fontSize   = 10.sp,
                                color      = DarkOnSurfaceVariant.copy(alpha = 0.5f)
                            )
                        }
                    }
                }
            }
        }
    }
}

// ── Transacciones recientes ───────────────────────────────
@Composable
fun RecentTransactionsCard(transactions: List<Transaction>) {
    FinlyCard {
        Column(modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)) {
            transactions.forEachIndexed { index, tx ->
                val direction = tx.direction.lowercase()
                val isIncome = direction == "in" || 
                              direction == "income" || 
                              direction == "credit" || 
                              direction == "payment" || 
                              direction == "refund"

                val amtColor = if (isIncome) Color(0xFF4CAF50) else Color(0xFFFF4757)
                val amtSign  = if (isIncome) "+" else "-"

                Row(
                    modifier          = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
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
                        if (tx.categoryIcon != null && tx.categoryIcon.length <= 2) {
                            Text(tx.categoryIcon, fontSize = 20.sp)
                        } else {
                            Icon(
                                imageVector        = categoryIcon(tx.category),
                                contentDescription = null,
                                tint               = amtColor,
                                modifier           = Modifier.size(22.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text       = tx.merchant ?: tx.description,
                            fontFamily = FrostyFreshFontFamily,
                            fontSize   = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color      = DarkOnBackground,
                            maxLines   = 1,
                            overflow   = TextOverflow.Ellipsis
                        )
                        Text(
                            text       = (tx.categoryLabel ?: tx.category)
                                .lowercase()
                                .replaceFirstChar { it.uppercase() } +
                                " · " + ((tx.transactionDate ?: tx.date)?.take(10) ?: ""),
                            fontFamily = FrostyFreshFontFamily,
                            fontSize   = 11.sp,
                            color      = DarkOnSurfaceVariant.copy(alpha = 0.6f)
                        )
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    // Monto con pill de color
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(amtColor.copy(alpha = 0.10f))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text       = "$amtSign$${"%.2f".format(kotlin.math.abs(tx.amount))}",
                            fontFamily = FrostyFreshFontFamily,
                            fontSize   = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color      = amtColor
                        )
                    }
                }

                if (index < transactions.lastIndex) {
                    HorizontalDivider(
                        color    = DarkOutline.copy(alpha = 0.08f),
                        modifier = Modifier.padding(start = 54.dp)
                    )
                }
            }
        }
    }
}

// ── Componentes auxiliares ────────────────────────────────
@Composable
fun SectionTitle(text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(4.dp, 18.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xFF0866FF), Color(0xFF85B7EB))
                    )
                )
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text       = text.lowercase().replaceFirstChar { it.uppercase() },
            fontFamily = FrostyFreshFontFamily,
            fontSize   = 17.sp,
            fontWeight = FontWeight.Bold,
            color      = DarkOnBackground
        )
    }
}

@Composable
fun MiniStatBox(
    label: String,
    value: String,
    icon: ImageVector,
    color: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(
                Brush.verticalGradient(
                    listOf(
                        color.copy(alpha = 0.12f),
                        DarkPrimaryContainer
                    )
                )
            )
            .padding(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier         = Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(color.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector        = icon,
                    contentDescription = null,
                    tint               = color,
                    modifier           = Modifier.size(13.dp)
                )
            }
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text       = label,
                fontFamily = FrostyFreshFontFamily,
                fontSize   = 11.sp,
                color      = DarkOnSurfaceVariant.copy(alpha = 0.7f)
            )
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text  = value,
            fontFamily = FrostyFreshFontFamily,
            fontSize   = 20.sp,
            fontWeight = FontWeight.Bold,
            color      = DarkOnBackground
        )
    }
}

@Composable
fun LegendDot(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text       = label,
            fontFamily = FrostyFreshFontFamily,
            fontSize   = 11.sp,
            color      = DarkOnSurfaceVariant.copy(alpha = 0.7f)
        )
    }
}

// ── DonutSlice + DonutChart ───────────────────────────────
data class DonutSlice(val label: String, val value: Double, val color: Color)

@Composable
fun DonutChart(slices: List<DonutSlice>, modifier: Modifier = Modifier) {
    val total   = slices.sumOf { it.value }.toFloat().coerceAtLeast(1f)
    val animPct by animateFloatAsState(
        targetValue   = 1f,
        animationSpec = tween(900, easing = EaseOutCubic),
        label         = "donut"
    )
    Canvas(modifier = modifier) {
        val stroke     = size.minDimension * 0.16f
        val diameter   = size.minDimension - stroke
        val topLeft    = Offset((size.width - diameter) / 2f, (size.height - diameter) / 2f)
        val arcSize    = Size(diameter, diameter)
        var startAngle = -90f
        slices.forEach { slice ->
            val sweep = (slice.value.toFloat() / total) * 360f * animPct
            drawArc(
                color      = slice.color,
                startAngle = startAngle,
                sweepAngle = sweep - 2f,
                useCenter  = false,
                topLeft    = topLeft,
                size       = arcSize,
                style      = Stroke(width = stroke, cap = StrokeCap.Round)
            )
            startAngle += sweep
        }
    }
}

// ── FinlyCard ─────────────────────────────────────────────
@Composable
fun FinlyCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier  = modifier.fillMaxWidth(),
        shape     = RoundedCornerShape(24.dp),
        colors    = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(content = content)
    }
}

// ── NavBar ────────────────────────────────────────────────
data class FinlyNavItem(val label: String, val icon: ImageVector, val route: String)

@Composable
fun FinlyBottomNavBar(
    navController: NavController,
    selectedTab: Int,
    onTabSelected: (Int) -> Unit
) {
    val items = listOf(
        FinlyNavItem("Principal",    Icons.Filled.Home,              "main_screen"),
        FinlyNavItem("Datos",        Icons.Filled.Storage,           "datos_route"),
        FinlyNavItem("Tarjetas",     Icons.Filled.CreditCard,        "tarjetasList_route"),
        FinlyNavItem("Chat AI",      Icons.AutoMirrored.Filled.Chat, "chatAI_route"),
        FinlyNavItem("Estadísticas", Icons.Filled.BarChart,          "stats_route"),
        FinlyNavItem("Calculadora",  Icons.Filled.Calculate,         "calculadora_route")
    )

    NavigationBar(
        modifier = Modifier
            .padding(horizontal = 8.dp)
            .padding(bottom = 24.dp)
            .clip(RoundedCornerShape(28.dp)),
        containerColor = DarkBackground,
        tonalElevation = 0.dp
    ) {
        items.forEachIndexed { index, item ->
            val selected = selectedTab == index
            NavigationBarItem(
                selected = selected,
                onClick  = {
                    onTabSelected(index)
                    navController.navigate(item.route) {
                        popUpTo(navController.graph.startDestinationId) { saveState = true }
                        launchSingleTop = true
                        restoreState    = true
                    }
                },
                icon = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        if (selected) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp, 3.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(DarkPrimary)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                        }
                        Icon(
                            imageVector        = item.icon,
                            contentDescription = item.label,
                            modifier           = Modifier.size(20.dp)
                        )
                    }
                },
                label = {
                    Text(
                        text      = item.label,
                        fontSize  = 10.sp,
                        maxLines  = 1,
                        softWrap  = false,
                        textAlign = TextAlign.Center
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor   = DarkPrimary,
                    selectedTextColor   = DarkPrimary,
                    unselectedIconColor = DarkOnSurfaceVariant.copy(alpha = 0.5f),
                    unselectedTextColor = DarkOnSurfaceVariant.copy(alpha = 0.5f),
                    indicatorColor      = Color.Transparent
                )
            )
        }
    }
}