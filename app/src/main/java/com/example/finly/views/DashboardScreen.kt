package com.example.finly.views

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Chat
import androidx.compose.material.icons.automirrored.filled.TrendingDown
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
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
    0    -> Color(0xFF85B7EB)
    1    -> Color(0xFF0866FF)
    2    -> Color(0xFF08508F)
    3    -> Color(0xFF185FA5)
    4    -> Color(0xFF4277AC)
    else -> Color(0xFF042C53)
}

@Composable
fun DashboardView(
    navController: NavController,
    dashboardViewModel: DashboardViewModel = viewModel()
) {
    LaunchedEffect(Unit) { dashboardViewModel.loadDashboardData() }

    val data      = dashboardViewModel.dashboardData
    val isLoading = dashboardViewModel.isLoading
    val error     = dashboardViewModel.errorMessage
    var selectedTab by remember { mutableIntStateOf(0) }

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

                    // ── Datos procesados ──────────────────────────
                    val userName      = data.user.name?.split(" ")?.firstOrNull() ?: "Usuario"
                    val hour          = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
                    
                    val (greeting, greetingIcon) = when (hour) {
                        in 0..11  -> "Buenos días, $userName" to Icons.Filled.WbSunny
                        in 12..18 -> "Buenas tardes, $userName" to Icons.Filled.WbCloudy
                        else      -> "Buenas noches, $userName" to Icons.Filled.NightsStay
                    }

                    val mainAccount   = data.bankAccounts.firstOrNull()
                    val balance       = mainAccount?.balance ?: 0.0
                    val currency      = mainAccount?.currency ?: "MXN"
                    val income        = data.summary?.totalIncome ?: data.financialProfile.monthlyIncome
                    val totalExpenses = data.summary?.totalExpenses ?: 0.0
                    val net           = income - totalExpenses

                    // Todas las transacciones de todas las cuentas
                    val allTransactions = data.bankAccounts
                        .flatMap { it.transactions }
                        .sortedByDescending { it.date }

                    // Agrupadas por categoría (solo gastos)
                    val byCategory = allTransactions
                        .filter { it.direction == "out" || it.direction == "expense" }
                        .groupBy { it.category }
                        .mapValues { entry -> entry.value.sumOf { it.amount } }
                        .toList()
                        .sortedByDescending { it.second }

                    // Últimas 5 transacciones
                    val recentTx = allTransactions.take(5)

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .padding(top = 28.dp)
                            .padding(horizontal = 20.dp)
                            .verticalScroll(rememberScrollState())
                    ) {

                        // ── Saludo ────────────────────────────────
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = greetingIcon,
                                contentDescription = null,
                                tint = DarkPrimary,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Text(
                                text     = greeting,
                                style    = TextStyle(
                                    fontFamily = FrostyFreshFontFamily,
                                    fontSize   = 28.sp,
                                    fontWeight = FontWeight.Bold,
                                    color      = DarkOnBackground
                                )
                            )
                        }
                        
                        Text(
                            text     = "Tu resumen financiero está listo",
                            modifier = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center,
                            style    = TextStyle(
                                fontSize = 16.sp,
                                color    = DarkOnSurfaceVariant.copy(alpha = 0.8f)
                            )
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        // ── Card: Saldo + Ingresos/Gastos ─────────
                        SaldoCard(
                            balance       = balance,
                            currency      = currency,
                            income        = income,
                            totalExpenses = totalExpenses,
                            net           = net
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // ── Cards deslizables de tarjetas ─────────
                        if (data.creditCards.isNotEmpty()) {
                            SectionTitle("mis tarjetas")
                            Spacer(modifier = Modifier.height(10.dp))
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                contentPadding        = PaddingValues(end = 4.dp)
                            ) {
                                items(data.creditCards) { card ->
                                    CreditCardItem(card)
                                }
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                        }

                        // ── Dona + categorías ─────────────────────
                        if (byCategory.isNotEmpty()) {
                            SectionTitle("Gastos por categoría")
                            Spacer(modifier = Modifier.height(10.dp))
                            GastosCategoryCard(
                                byCategory    = byCategory,
                                totalExpenses = totalExpenses
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                        }

                        // ── Transacciones recientes ───────────────
                        if (recentTx.isNotEmpty()) {
                            SectionTitle("Movimientos recientes")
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

// ── Saldo Card ────────────────────────────────────────────
@Composable
fun SaldoCard(
    balance: Double,
    currency: String,
    income: Double,
    totalExpenses: Double,
    net: Double
) {
    val total        = (income + totalExpenses).coerceAtLeast(1.0)
    val incomeRatio  = (income / total).toFloat().coerceIn(0f, 1f)
    val expRatio     = (totalExpenses / total).toFloat().coerceIn(0f, 1f)
    val netColor     = if (net >= 0) Color(0xFF4CAF50) else Color(0xFFFF4757)

    FinlyCard {
        Column(modifier = Modifier.padding(20.dp)) {

            Text(
                text  = "Saldo disponible",
                style = TextStyle(fontSize = 15.sp, color = DarkOnSurfaceVariant)
            )
            Spacer(modifier = Modifier.height(4.dp))

            Row(verticalAlignment = Alignment.Bottom) {
                Text(
                    text  = "$${"%.2f".format(balance)}",
                    style = TextStyle(
                        fontFamily = FrostyFreshFontFamily,
                        fontSize   = 42.sp,
                        fontWeight = FontWeight.Bold,
                        color      = DarkOnBackground
                    )
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text     = currency,
                    modifier = Modifier.padding(bottom = 8.dp),
                    style    = TextStyle(
                        fontSize   = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        color      = DarkOnSurfaceVariant
                    )
                )
            }

            Spacer(modifier = Modifier.height(4.dp))

            // Balance neto
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = if (net >= 0) Icons.AutoMirrored.Filled.TrendingUp
                    else Icons.AutoMirrored.Filled.TrendingDown,
                    contentDescription = null,
                    tint     = netColor,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text  = "${if (net >= 0) "+" else ""}$${"%.2f".format(net)} balance neto",
                    style = TextStyle(fontSize = 14.sp, color = netColor)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))
            HorizontalDivider(color = DarkOutline.copy(alpha = 0.2f))
            Spacer(modifier = Modifier.height(16.dp))

            // Mini stats
            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MiniStatBox(
                    label    = "Ingresos",
                    value    = "$${"%.0f".format(income)}",
                    icon     = Icons.AutoMirrored.Filled.TrendingUp,
                    color    = Color(0xFF4CAF50),
                    modifier = Modifier.weight(1f)
                )
                MiniStatBox(
                    label    = "Gastos",
                    value    = "$${"%.0f".format(totalExpenses)}",
                    icon     = Icons.AutoMirrored.Filled.TrendingDown,
                    color    = Color(0xFFFF4757),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Barra ingresos vs gastos
            Text(
                text  = "Ingresos vs Gastos",
                style = TextStyle(fontSize = 14.sp, color = DarkOnSurfaceVariant)
            )
            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(8.dp)
                    .clip(RoundedCornerShape(4.dp))
            ) {
                if (incomeRatio > 0f) Box(
                    modifier = Modifier.weight(incomeRatio).fillMaxHeight()
                        .background(Color(0xFF4CAF50))
                )
                if (expRatio > 0f) Box(
                    modifier = Modifier.weight(expRatio).fillMaxHeight()
                        .background(Color(0xFFFF4757))
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                LegendDot("Ingresos", Color(0xFF4CAF50))
                LegendDot("Gastos",   Color(0xFFFF4757))
            }
        }
    }
}

// ── Credit Card Item ──────────────────────────────────────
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
                text = "Tarjeta de crédito",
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
                text  = "Saldo disponible",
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
                    text  = "Límite: $${"%.0f".format(card.limit)}",
                    style = TextStyle(fontSize = 13.sp, color = DarkOnSurfaceVariant)
                )
                Text(
                    text  = "Usado: $${"%.0f".format(card.balance)}",
                    style = TextStyle(fontSize = 13.sp, color = DarkOnSurfaceVariant)
                )
            }

            card.dueDate?.let {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text  = "Vence: $it",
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

            // Dona centrada
            Row(
                modifier          = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                DonutChart(
                    slices   = slices,
                    modifier = Modifier.size(130.dp)
                )

                Spacer(modifier = Modifier.width(16.dp))

                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    slices.take(4).forEach { slice ->
                        val pct = if (totalExpenses > 0)
                            (slice.value / totalExpenses * 100).toInt() else 0
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(slice.color)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text     = slice.label.replaceFirstChar { it.uppercase() },
                                style    = TextStyle(fontSize = 13.sp, color = DarkOnSurfaceVariant),
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text  = "$pct%",
                                style = TextStyle(
                                    fontSize   = 13.sp,
                                    fontWeight = FontWeight.Bold,
                                    color      = DarkOnBackground
                                )
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            HorizontalDivider(color = DarkOutline.copy(alpha = 0.2f))
            Spacer(modifier = Modifier.height(14.dp))

            // Lista completa abajo
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                byCategory.forEachIndexed { i, (cat, amount) ->
                    val pct   = if (totalExpenses > 0) (amount / totalExpenses).toFloat() else 0f
                    val color = categoryColor(i)

                    Column {
                        Row(
                            modifier              = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment     = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier
                                        .size(32.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(color.copy(alpha = 0.2f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector        = categoryIcon(cat),
                                        contentDescription = null,
                                        tint               = color,
                                        modifier           = Modifier.size(16.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column {
                                    Text(
                                        text  = cat.replaceFirstChar { it.uppercase() },
                                        style = TextStyle(
                                            fontFamily = FrostyFreshFontFamily,
                                            fontSize   = 16.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color      = DarkOnBackground
                                        )
                                    )
                                    Text(
                                        text  = "${(pct * 100).toInt()}% del total",
                                        style = TextStyle(fontSize = 13.sp, color = DarkOnSurfaceVariant)
                                    )
                                }
                            }
                            Text(
                                text  = "$${"%.2f".format(amount)}",
                                style = TextStyle(
                                    fontFamily = FrostyFreshFontFamily,
                                    fontSize   = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    color      = DarkOnBackground
                                )
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        // Barra de progreso por categoría
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(DarkPrimaryContainer)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(pct)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(color)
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
        Column(modifier = Modifier.padding(20.dp)) {
            transactions.forEach { tx ->
                val isIncome = tx.direction == "in" || tx.direction == "income"
                val amtColor = if (isIncome) Color(0xFF4CAF50) else Color(0xFFFF4757)
                val amtSign  = if (isIncome) "+" else "-"
                val icon     = categoryIcon(tx.category)

                Row(
                    modifier          = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Ícono categoría
                    Box(
                        modifier         = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(DarkPrimaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector        = icon,
                            contentDescription = null,
                            tint               = DarkPrimary,
                            modifier           = Modifier.size(20.dp)
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    // Descripción y fecha
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text     = tx.merchantName ?: tx.description,
                            style    = TextStyle(
                                fontFamily = FrostyFreshFontFamily,
                                fontSize   = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                                color      = DarkOnBackground
                            ),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text  = tx.category.replaceFirstChar { it.uppercase() } + " · " + tx.date.take(10),
                            style = TextStyle(fontSize = 13.sp, color = DarkOnSurfaceVariant)
                        )
                    }

                    // Monto
                    Text(
                        text  = "$amtSign$${"%.2f".format(tx.amount)}",
                        style = TextStyle(
                            fontFamily = FrostyFreshFontFamily,
                            fontSize   = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color      = amtColor
                        )
                    )
                }

                if (transactions.last() != tx) {
                    HorizontalDivider(color = DarkOutline.copy(alpha = 0.1f))
                }
            }
        }
    }
}

// ── Componentes auxiliares ────────────────────────────────
@Composable
fun SectionTitle(text: String) {
    Text(
        text  = text,
        style = TextStyle(
            fontFamily = FrostyFreshFontFamily,
            fontSize   = 20.sp,
            fontWeight = FontWeight.Bold,
            color      = DarkOnBackground
        )
    )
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
            .clip(RoundedCornerShape(14.dp))
            .background(DarkPrimaryContainer)
            .padding(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(14.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(text = label, style = TextStyle(fontSize = 12.sp, letterSpacing = 0.8.sp, color = DarkOnSurfaceVariant))
        }
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text  = value,
            style = TextStyle(
                fontFamily = FrostyFreshFontFamily,
                fontSize   = 20.sp,
                fontWeight = FontWeight.Bold,
                color      = DarkOnBackground
            )
        )
    }
}

@Composable
fun LegendDot(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(8.dp).clip(RoundedCornerShape(2.dp)).background(color))
        Spacer(modifier = Modifier.width(4.dp))
        Text(text = label, style = TextStyle(fontSize = 13.sp, color = DarkOnSurfaceVariant))
    }
}

// ── DonutSlice + DonutChart ───────────────────────────────
data class DonutSlice(val label: String, val value: Double, val color: Color)

@Composable
fun DonutChart(slices: List<DonutSlice>, modifier: Modifier = Modifier) {
    val total   = slices.sumOf { it.value }.toFloat().coerceAtLeast(1f)
    val animPct by animateFloatAsState(
        targetValue    = 1f,
        animationSpec  = tween(900, easing = EaseOutCubic),
        label          = "donut"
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
        FinlyNavItem("Principal",    Icons.Filled.Home,        "main_screen"),
        FinlyNavItem("Datos",        Icons.Filled.Storage,     "datos_route"),
        FinlyNavItem("Tarjetas",     Icons.Filled.CreditCard,  "tarjetasList_route"),
        FinlyNavItem("Chat AI",      Icons.AutoMirrored.Filled.Chat, "chatAI_route"),
        FinlyNavItem("Estadísticas", Icons.Filled.BarChart,    "stats_route"),
        FinlyNavItem("Calculadora",  Icons.Filled.Calculate,   "calculadora_route")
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