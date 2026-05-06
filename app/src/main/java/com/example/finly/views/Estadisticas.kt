package com.example.finly.views

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.finly.components.FinlyCard
import com.example.finly.components.SectionTitle
import com.example.finly.data.*
import com.example.finly.ui.theme.*
import com.example.finly.viewModels.TransactionsViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EstadisticasView(
    navController: NavController,
    transactionsViewModel: TransactionsViewModel = viewModel()
) {
    LaunchedEffect(Unit) { transactionsViewModel.loadTransactions() }

    val data      = transactionsViewModel.transactionsData
    val isLoading = transactionsViewModel.isLoading
    val error     = transactionsViewModel.errorMessage
    var selectedTab by remember { mutableIntStateOf(4) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            "ESTADÍSTICAS",
                            fontFamily = OneSliceFontFamily,
                            fontSize   = 22.sp,
                            color      = Color.White
                        )
                        Text(
                            "Resumen de movimientos",
                            fontSize   = 12.sp,
                            color      = DarkOnSurfaceVariant.copy(alpha = 0.7f)
                        )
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
        Box(modifier = Modifier.fillMaxSize()) {
            Box(modifier = Modifier.fillMaxSize().background(FinlyTheme.gradients.mainBackground))

            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center), color = DarkPrimary)
            } else if (error != null) {
                Text(text = error, color = MaterialTheme.colorScheme.error, modifier = Modifier.align(Alignment.Center).padding(20.dp), textAlign = TextAlign.Center)
            } else if (data != null) {
                
                val transactions = data.transactions ?: emptyList()
                val expenses = transactions.filter { it.type == "expense" }
                val incomes  = transactions.filter { it.type == "income" }
                val payments = transactions.filter { it.type == "payment" }

                val totalExpenses = expenses.sumOf { kotlin.math.abs(it.amount ?: 0.0) }
                val totalIncome   = incomes.sumOf { it.amount ?: 0.0 }
                val totalPayments = payments.sumOf { kotlin.math.abs(it.amount ?: 0.0) }
                val totalAll      = (totalExpenses + totalIncome + totalPayments).coerceAtLeast(1.0)

                val byCategory = expenses
                    .groupBy { it.categoryLabel ?: "Otros" }
                    .map { (label, items) ->
                        val total = items.sumOf { kotlin.math.abs(it.amount ?: 0.0) }
                        val icon = items.firstOrNull()?.categoryIcon ?: "💰"
                        Triple(label, total, icon)
                    }
                    .sortedByDescending { it.second }.take(5)

                val topMerchants = expenses
                    .groupBy { it.merchant ?: "Otros" }
                    .mapValues { it.value.sumOf { t -> kotlin.math.abs(t.amount ?: 0.0) } }
                    .toList().sortedByDescending { it.second }.take(5)

                val byDate = expenses
                    .filter { it.date != null && it.dateRaw != null }
                    .groupBy { it.date!! }
                    .map { (date, items) ->
                        val amount = items.sumOf { kotlin.math.abs(it.amount ?: 0.0) }
                        val raw = items.first().dateRaw!!
                        Triple(date, amount, raw)
                    }
                    .sortedBy { it.third }
                    .map { it.first to it.second }
                    .takeLast(7)

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(horizontal = 20.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    Spacer(modifier = Modifier.height(16.dp))

                    HormigaCard(data.hormigaSummary)

                    Spacer(modifier = Modifier.height(24.dp))

                    if (data.hormigas?.isNotEmpty() == true) {
                        SectionTitle("Últimos gastos hormiga")
                        HormigasList(data.hormigas)
                        Spacer(modifier = Modifier.height(24.dp))
                    }

                    SectionTitle("Distribución")
                    DistribucionCard(totalExpenses, totalIncome, totalPayments, totalAll)

                    Spacer(modifier = Modifier.height(24.dp))

                    if (byDate.isNotEmpty()) {
                        SectionTitle("Historial de gastos")
                        LineChartCard(byDate)
                        Spacer(modifier = Modifier.height(24.dp))
                    }

                    if (byCategory.isNotEmpty()) {
                        SectionTitle("Top Categorías")
                        CategoriasBarCard(byCategory, totalExpenses)
                        Spacer(modifier = Modifier.height(24.dp))
                    }

                    if (topMerchants.isNotEmpty()) {
                        SectionTitle("Dónde más gastas")
                        MerchantsCard(topMerchants)
                    }

                    Spacer(modifier = Modifier.height(100.dp))
                }
            }
        }
    }
}

@Composable
fun HormigaCard(summary: HormigaSummary?) {
    val amount = summary?.totalHormigaFormatted ?: "$0.00"
    val monthly = summary?.projectionMonthly ?: 0.0
    val yearly = summary?.projectionYearly ?: 0.0

    FinlyCard {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(modifier = Modifier.size(52.dp).background(Color(0xFFFF4757).copy(alpha = 0.1f), RoundedCornerShape(16.dp)), contentAlignment = Alignment.Center) {
                    Text("🐜", fontSize = 24.sp)
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Gastos hormiga", fontSize = 14.sp, color = DarkOnSurfaceVariant)
                    Text(amount, fontFamily = OneSliceFontFamily, fontSize = 28.sp, fontWeight = FontWeight.Bold, color = Color.White)
                }
                Icon(Icons.AutoMirrored.Filled.TrendingUp, null, tint = Color(0xFFFF4757), modifier = Modifier.size(32.dp))
            }

            if (monthly > 0 || yearly > 0) {
                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = Color.White.copy(alpha = 0.05f))
                Spacer(modifier = Modifier.height(12.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column {
                        Text("Proyección mensual", fontSize = 11.sp, color = DarkOnSurfaceVariant)
                        Text("$${monthly.toInt()}", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text("Proyección anual", fontSize = 11.sp, color = DarkOnSurfaceVariant)
                        Text("$${yearly.toInt()}", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
fun HormigasList(hormigas: List<DetailedTransaction>) {
    FinlyCard {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            hormigas.take(5).forEach { transaction ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(32.dp).background(Color(0xFFFF4757).copy(alpha = 0.1f), CircleShape), contentAlignment = Alignment.Center) {
                        Text(transaction.categoryIcon ?: "🐜", fontSize = 16.sp)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(transaction.merchant ?: "Desconocido", color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis, fontSize = 14.sp)
                        Text(transaction.date ?: "", color = DarkOnSurfaceVariant, fontSize = 11.sp)
                    }
                    Text(transaction.amountFormatted ?: "$0.00", fontWeight = FontWeight.Bold, color = Color(0xFFFF4757))
                }
            }
        }
    }
}

@Composable
fun DistribucionCard(gastos: Double, incomes: Double, payments: Double, total: Double) {
    val items = listOf(
        Triple("Gastos", gastos, Color(0xFFFF4757)),
        Triple("Ingresos", incomes, Color(0xFF4CAF50)),
        Triple("Pagos", payments, Color(0xFFFFB347))
    )
    FinlyCard {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(modifier = Modifier.fillMaxWidth().height(12.dp).clip(CircleShape)) {
                items.forEach { (_, amount, color) ->
                    val ratio = (amount / total).toFloat().coerceIn(0.01f, 1f)
                    Box(Modifier.weight(ratio).fillMaxHeight().background(color))
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                items.forEach { (label, amount, color) ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(Modifier.size(10.dp).background(color, CircleShape))
                        Text(label, fontSize = 12.sp, color = DarkOnSurfaceVariant)
                        Text("$${amount.toInt()}", fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
fun LineChartCard(byDate: List<Pair<String, Double>>) {
    val maxVal = byDate.maxOf { it.second }.toFloat().coerceAtLeast(1f)
    FinlyCard {
        Column(modifier = Modifier.padding(20.dp)) {
            Canvas(modifier = Modifier.fillMaxWidth().height(120.dp)) {
                val w = size.width
                val h = size.height
                val stepX = w / (byDate.size - 1).coerceAtLeast(1)
                val points = byDate.mapIndexed { i, (_, v) -> Offset(i * stepX, h - (v.toFloat() / maxVal) * h) }
                val linePath = Path().apply {
                    if (points.isNotEmpty()) {
                        moveTo(points.first().x, points.first().y)
                        points.drop(1).forEach { lineTo(it.x, it.y) }
                    }
                }
                drawPath(linePath, Color(0xFF0866FF), style = Stroke(3.dp.toPx(), cap = StrokeCap.Round))
                points.forEach { drawCircle(Color.White, 4.dp.toPx(), it) }
            }
        }
    }
}

@Composable
fun CategoriasBarCard(categories: List<Triple<String, Double, String>>, total: Double) {
    FinlyCard {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            categories.forEach { (name, amount, icon) ->
                val ratio = (amount / total.coerceAtLeast(1.0)).toFloat().coerceIn(0f, 1f)
                Column {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        Text(icon, fontSize = 16.sp, modifier = Modifier.padding(end = 8.dp))
                        Text(name, color = Color.White, fontSize = 14.sp, maxLines = 1, overflow = TextOverflow.Ellipsis, modifier = Modifier.weight(1f))
                        Text("$${amount.toInt()}", color = DarkOnSurfaceVariant, fontSize = 14.sp)
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    LinearProgressIndicator(progress = { ratio }, modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape), color = DarkPrimary, trackColor = Color.White.copy(alpha = 0.1f))
                }
            }
        }
    }
}

@Composable
fun MerchantsCard(merchants: List<Pair<String, Double>>) {
    FinlyCard {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            merchants.forEach { (name, amount) ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(32.dp).background(DarkPrimaryContainer, CircleShape), contentAlignment = Alignment.Center) {
                        Text(name.take(1).uppercase(), color = DarkPrimary, fontWeight = FontWeight.Bold)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(name, modifier = Modifier.weight(1f), color = Color.White, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text("$${amount.toInt()}", fontWeight = FontWeight.Bold, color = DarkPrimary)
                }
            }
        }
    }
}

@Composable
fun MetaVsRealidadCard() {
    FinlyCard {
        Column(modifier = Modifier.padding(20.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
            val items = listOf("Presupuesto" to 0.7f, "Gastos Reales" to 0.85f)
            items.forEach { (label, progress) ->
                Column {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(label, color = Color.White, fontSize = 14.sp)
                        Text("${(progress * 100).toInt()}%", color = DarkOnSurfaceVariant, fontSize = 14.sp)
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape), color = if (progress > 0.8f) Color(0xFFFF4757) else DarkSecondary, trackColor = Color.White.copy(alpha = 0.1f))
                }
            }
        }
    }
}
