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
import com.example.finly.viewModels.DashboardViewModel

// ── Mapa de iconos por categoría ──────────────────────────
private fun categoryIcon(category: String?): ImageVector = when (category?.lowercase()) {
    "food", "comida", "restaurante" -> Icons.Filled.Restaurant
    "transport", "transporte", "uber" -> Icons.Filled.DirectionsCar
    "entertainment", "entretenimiento" -> Icons.Filled.Movie
    "health", "salud" -> Icons.Filled.LocalHospital
    "shopping", "compras" -> Icons.Filled.ShoppingBag
    "services", "servicios" -> Icons.Filled.Bolt
    else -> Icons.Filled.AttachMoney
}

private fun categoryColor(index: Int): Color = when (index % 6) {
    0 -> Color(0xFF85B7EB)
    1 -> Color(0xFF0866FF)
    2 -> Color(0xFF08508F)
    3 -> Color(0xFF185FA5)
    4 -> Color(0xFF4277AC)
    else -> Color(0xFF042C53)
}

@Composable
fun DashboardView(
    navController: NavController,
    dashboardViewModel: DashboardViewModel = viewModel()
) {
    LaunchedEffect(Unit) { dashboardViewModel.loadDashboardData() }

    val data = dashboardViewModel.dashboardData
    val isLoading = dashboardViewModel.isLoading
    val error = dashboardViewModel.errorMessage
    var selectedTab by remember { mutableIntStateOf(0) }

    Scaffold(
        containerColor = Color.Transparent,
        bottomBar = {
            FinlyBottomNavBar(
                navController = navController,
                selectedTab = selectedTab,
                onTabSelected = { selectedTab = it }
            )
        }
    ) { innerPadding ->
        Box(modifier = Modifier.fillMaxSize()) {
            Box(modifier = Modifier.fillMaxSize().background(FinlyTheme.gradients.mainBackground))

            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center), color = DarkPrimary)
            } else if (error != null) {
                Text(text = error, color = MaterialTheme.colorScheme.error, modifier = Modifier.align(Alignment.Center).padding(20.dp), textAlign = TextAlign.Center)
            } else if (data != null) {
                
                val userName = data.user.name?.split(" ")?.firstOrNull() ?: "Usuario"
                val mainAccount = data.bankAccounts.firstOrNull()
                val mainCard = data.creditCards.firstOrNull()
                val balance = mainAccount?.balance ?: mainCard?.available ?: 0.0
                val currency = mainAccount?.currency ?: "MXN"
                
                val income = data.summary?.totalIncome ?: 0.0
                val expenses = data.summary?.totalExpenses ?: 0.0
                val net = data.summary?.net ?: (income - expenses)

                // UNIMOS TODAS LAS TRANSACCIONES (BANCO + TARJETAS)
                val allTransactions = (data.bankAccounts.flatMap { it.transactions } + 
                                       data.creditCards.flatMap { it.transactions })
                    .sortedByDescending { it.date ?: it.transactionDate ?: "" }

                val byCategory = allTransactions
                    .filter { it.type == "expense" }
                    .groupBy { it.categoryLabel ?: it.category }
                    .mapValues { it.value.sumOf { t -> kotlin.math.abs(t.amount) } }
                    .toList()
                    .sortedByDescending { it.second }

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(top = 28.dp)
                        .padding(horizontal = 20.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Text(
                        text = "Bienvenido $userName",
                        modifier = Modifier.fillMaxWidth(),
                        textAlign = TextAlign.Center,
                        style = TextStyle(fontFamily = OneSliceFontFamily, fontSize = 28.sp, color = DarkOnBackground)
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    SaldoCard(balance, currency, income, expenses, net)

                    Spacer(modifier = Modifier.height(16.dp))

                    if (data.creditCards.isNotEmpty()) {
                        SectionTitle("mis tarjetas")
                        Spacer(modifier = Modifier.height(10.dp))
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            items(data.creditCards) { card -> CreditCardItem(card) }
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    if (byCategory.isNotEmpty()) {
                        SectionTitle("Gastos por categoría")
                        Spacer(modifier = Modifier.height(10.dp))
                        GastosCategoryCard(byCategory, expenses)
                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    if (allTransactions.isNotEmpty()) {
                        SectionTitle("Movimientos recientes")
                        Spacer(modifier = Modifier.height(10.dp))
                        RecentTransactionsCard(allTransactions.take(5))
                    }
                    
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
}

@Composable
fun SaldoCard(balance: Double, currency: String, income: Double, expenses: Double, net: Double) {
    val total = (income + expenses).coerceAtLeast(1.0)
    val incomeRatio = (income / total).toFloat()
    val expRatio = (expenses / total).toFloat()
    val netColor = if (net >= 0) Color(0xFF4CAF50) else Color(0xFFFF4757)

    FinlyCard {
        Column(modifier = Modifier.padding(20.dp)) {
            Text("Saldo disponible", fontSize = 15.sp, color = DarkOnSurfaceVariant)
            Text("$${"%.2f".format(balance)}", fontFamily = OneSliceFontFamily, fontSize = 42.sp, color = DarkOnBackground)
            
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(if (net >= 0) Icons.AutoMirrored.Filled.TrendingUp else Icons.AutoMirrored.Filled.TrendingDown, null, tint = netColor, modifier = Modifier.size(16.dp))
                Text(" ${if (net >= 0) "+" else ""}$${"%.2f".format(net)} neto", color = netColor, fontSize = 14.sp)
            }

            Spacer(modifier = Modifier.height(16.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                MiniStatBox("Ingresos", "$${income.toInt()}", Icons.AutoMirrored.Filled.TrendingUp, Color(0xFF4CAF50), Modifier.weight(1f))
                MiniStatBox("Gastos", "$${expenses.toInt()}", Icons.AutoMirrored.Filled.TrendingDown, Color(0xFFFF4757), Modifier.weight(1f))
            }

            Spacer(modifier = Modifier.height(16.dp))
            Row(modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp))) {
                Box(Modifier.weight(incomeRatio.coerceAtLeast(0.01f)).fillMaxHeight().background(Color(0xFF4CAF50)))
                Box(Modifier.weight(expRatio.coerceAtLeast(0.01f)).fillMaxHeight().background(Color(0xFFFF4757)))
            }
        }
    }
}

@Composable
fun CreditCardItem(card: CreditCard) {
    val usedRatio = if (card.limit > 0) (card.balance / card.limit).toFloat().coerceIn(0f, 1f) else 0f
    val usedColor = when {
        usedRatio > 0.8f -> Color(0xFFFF4757)
        usedRatio > 0.5f -> Color(0xFFFFB347)
        else -> Color(0xFF4CAF50)
    }
    Box(modifier = Modifier.width(240.dp).clip(RoundedCornerShape(20.dp)).background(DarkSurfaceVariant.copy(alpha = 0.5f)).padding(18.dp)) {
        Column {
            Text(card.name, fontFamily = OneSliceFontFamily, fontSize = 18.sp, color = DarkOnBackground)
            Text("Disponible: $${"%.2f".format(card.available)}", fontSize = 14.sp, color = DarkOnSurfaceVariant)
            Spacer(modifier = Modifier.height(10.dp))
            Box(Modifier.fillMaxWidth().height(6.dp).clip(RoundedCornerShape(3.dp)).background(DarkPrimaryContainer)) {
                Box(Modifier.fillMaxWidth(usedRatio).fillMaxHeight().background(usedColor))
            }
        }
    }
}

@Composable
fun GastosCategoryCard(byCategory: List<Pair<String, Double>>, totalExpenses: Double) {
    val slices = byCategory.mapIndexed { i, (cat, amount) -> DonutSlice(cat, amount, categoryColor(i)) }
    FinlyCard {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                DonutChart(slices = slices, modifier = Modifier.size(100.dp))
                Spacer(modifier = Modifier.width(16.dp))
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    slices.take(4).forEach { slice ->
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(Modifier.size(8.dp).clip(RoundedCornerShape(2.dp)).background(slice.color))
                            Spacer(Modifier.width(6.dp))
                            Text(text = slice.label.replaceFirstChar { it.uppercase() }, style = TextStyle(fontSize = 13.sp, color = DarkOnSurfaceVariant), modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun RecentTransactionsCard(transactions: List<Transaction>) {
    FinlyCard {
        Column(modifier = Modifier.padding(20.dp)) {
            transactions.forEach { tx ->
                val isIncome = tx.type == "income"
                val amtColor = if (isIncome) Color(0xFF4CAF50) else Color(0xFFFF4757)
                val amtSign  = if (isIncome) "+" else "-"
                
                Row(modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(40.dp).background(DarkPrimaryContainer, RoundedCornerShape(12.dp)), contentAlignment = Alignment.Center) {
                        if (tx.categoryIcon != null) Text(tx.categoryIcon, fontSize = 20.sp)
                        else Icon(categoryIcon(tx.category), null, tint = DarkPrimary, modifier = Modifier.size(20.dp))
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(tx.merchant ?: tx.description, fontWeight = FontWeight.Bold, color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text((tx.categoryLabel ?: tx.category).replaceFirstChar { it.uppercase() } + " · " + (tx.date?.take(10) ?: tx.transactionDate?.take(10) ?: ""), style = TextStyle(fontSize = 12.sp, color = DarkOnSurfaceVariant))
                    }
                    Text(text = tx.amountDisplay ?: "$amtSign$${"%.2f".format(tx.amount)}", fontWeight = FontWeight.Bold, color = amtColor)
                }
                if (transactions.last() != tx) HorizontalDivider(color = DarkOutline.copy(alpha = 0.1f))
            }
        }
    }
}

@Composable
fun SectionTitle(text: String) {
    Text(text.uppercase(), style = TextStyle(fontFamily = OneSliceFontFamily, fontSize = 20.sp, color = DarkOnBackground))
}

@Composable
fun MiniStatBox(label: String, value: String, icon: ImageVector, color: Color, modifier: Modifier) {
    Column(modifier.background(DarkPrimaryContainer, RoundedCornerShape(14.dp)).padding(12.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = color, modifier = Modifier.size(14.dp))
            Text(" $label", fontSize = 11.sp, color = DarkOnSurfaceVariant)
        }
        Text(value, style = TextStyle(fontFamily = OneSliceFontFamily, fontSize = 18.sp, color = Color.White))
    }
}

@Composable
fun DonutChart(slices: List<DonutSlice>, modifier: Modifier) {
    val total = slices.sumOf { it.value }.toFloat().coerceAtLeast(1f)
    val animPct by animateFloatAsState(targetValue = 1f, animationSpec = tween(900, easing = EaseOutCubic), label = "donut")
    Canvas(modifier) {
        val stroke = size.minDimension * 0.16f
        val diameter = size.minDimension - stroke
        val topLeft = Offset((size.width - diameter) / 2f, (size.height - diameter) / 2f)
        val arcSize = Size(diameter, diameter)
        var startAngle = -90f
        slices.forEach { slice ->
            val sweep = (slice.value.toFloat() / total) * 360f * animPct
            drawArc(color = slice.color, startAngle = startAngle, sweepAngle = sweep - 2f, useCenter = false, topLeft = topLeft, size = arcSize, style = Stroke(width = stroke, cap = StrokeCap.Round))
            startAngle += sweep
        }
    }
}

@Composable
fun FinlyCard(modifier: Modifier = Modifier, content: @Composable ColumnScope.() -> Unit) {
    Card(modifier = modifier.fillMaxWidth(), shape = RoundedCornerShape(24.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)), elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)) {
        Column(content = content)
    }
}

data class DonutSlice(val label: String, val value: Double, val color: Color)
data class FinlyNavItem(val label: String, val icon: ImageVector, val route: String)

@Composable
fun FinlyBottomNavBar(navController: NavController, selectedTab: Int, onTabSelected: (Int) -> Unit) {
    val items = listOf(
        FinlyNavItem("Principal", Icons.Filled.Home, "main_screen"),
        FinlyNavItem("Datos", Icons.Filled.Storage, "datos_route"),
        FinlyNavItem("Tarjetas", Icons.Filled.CreditCard, "tarjetasList_route"),
        FinlyNavItem("Chat AI", Icons.AutoMirrored.Filled.Chat, "chatAI_route"),
        FinlyNavItem("Estadísticas", Icons.Filled.BarChart, "stats_route"),
        FinlyNavItem("Calculadora", Icons.Filled.Calculate, "calculadora_route")
    )
    NavigationBar(modifier = Modifier.padding(horizontal = 8.dp).padding(bottom = 24.dp).clip(RoundedCornerShape(28.dp)), containerColor = DarkBackground, tonalElevation = 0.dp) {
        items.forEachIndexed { index, item ->
            val selected = selectedTab == index
            NavigationBarItem(
                selected = selected,
                onClick  = { onTabSelected(index); navController.navigate(item.route) { popUpTo(navController.graph.startDestinationId) { saveState = true }; launchSingleTop = true; restoreState = true } },
                icon = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        if (selected) { Box(modifier = Modifier.size(32.dp, 3.dp).clip(RoundedCornerShape(2.dp)).background(DarkPrimary)); Spacer(modifier = Modifier.height(2.dp)) }
                        Icon(imageVector = item.icon, contentDescription = item.label, modifier = Modifier.size(20.dp))
                    }
                },
                label = { Text(text = item.label, fontSize = 10.sp, maxLines = 1, softWrap = false, textAlign = TextAlign.Center) },
                colors = NavigationBarItemDefaults.colors(selectedIconColor = DarkPrimary, selectedTextColor = DarkPrimary, unselectedIconColor = DarkOnSurfaceVariant.copy(alpha = 0.5f), unselectedTextColor = DarkOnSurfaceVariant.copy(alpha = 0.5f), indicatorColor = Color.Transparent)
            )
        }
    }
}
