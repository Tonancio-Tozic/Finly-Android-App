package com.example.finly.views

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import com.example.finly.data.*
import com.example.finly.ui.theme.*
import com.example.finly.viewModels.TransactionsViewModel
import com.example.finly.utils.FrostyFreshFontFamily

// Colores por categoría (Azules vibrantes)
private fun statCategoryColor(index: Int): Color = when (index % 5) {
    0    -> Color(0xFF007AFF) // Azul Eléctrico
    1    -> Color(0xFF00D2FF) // Cian Neón
    2    -> Color(0xFF5AC8FA) // Azul Turquesa
    3    -> Color(0xFF1D4ED8) // Azul Cobalto
    else -> Color(0xFF00C7FF) // Azul Celeste
}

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
                            text       = "estadísticas",
                            fontFamily = FrostyFreshFontFamily,
                            fontSize   = 22.sp,
                            fontWeight = FontWeight.Bold,
                            color      = Color.White
                        )
                        Text(
                            text       = "resumen de movimientos",
                            fontFamily = FrostyFreshFontFamily,
                            fontSize   = 11.sp,
                            color      = DarkOnSurfaceVariant.copy(alpha = 0.6f)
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
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(FinlyTheme.gradients.mainBackground)
            )

            when {
                isLoading -> CircularProgressIndicator(
                    modifier = Modifier.align(Alignment.Center),
                    color    = DarkPrimary
                )
                error != null -> Text(
                    text      = error,
                    color     = MaterialTheme.colorScheme.error,
                    modifier  = Modifier
                        .align(Alignment.Center)
                        .padding(20.dp),
                    textAlign = TextAlign.Center
                )
                data != null  -> {
                    // Filtramos transacciones válidas
                    val validTransactions = (data.transactions ?: emptyList()).filter { 
                        it.amount != null && it.amount != 0.0 && !it.amountFormatted.isNullOrEmpty() && !it.amountFormatted.contains("NaN")
                    }
                    
                    val expenses      = validTransactions.filter { 
                        it.type == "expense" || it.tipoMovimiento == "gasto" || 
                        it.direction == "out" || it.direction == "charge" || it.direction == "debit"
                    }
                    val incomes       = validTransactions.filter { 
                        it.type == "income" || it.tipoMovimiento == "ingreso" ||
                        it.direction == "in" || it.direction == "credit" || it.direction == "payment" || it.direction == "refund"
                    }
                    val payments      = validTransactions.filter { it.type == "payment" }

                    val totalExpenses = expenses.sumOf { kotlin.math.abs(it.amount ?: 0.0) }
                    val totalIncome   = incomes.sumOf { it.amount ?: 0.0 }
                    val totalPayments = payments.sumOf { kotlin.math.abs(it.amount ?: 0.0) }
                    val totalAll      = (totalExpenses + totalIncome + totalPayments).coerceAtLeast(1.0)

                    val byCategory = expenses
                        .groupBy { it.categoryLabel ?: it.category ?: "Otros" }
                        .map { (label, items) ->
                            Triple(
                                label,
                                items.sumOf { kotlin.math.abs(it.amount ?: 0.0) },
                                items.firstOrNull()?.categoryIcon ?: "💰"
                            )
                        }
                        .sortedByDescending { it.second }
                        .take(5)

                    val topMerchants = expenses
                        .groupBy { it.merchant ?: it.description ?: "Otros" }
                        .mapValues { it.value.sumOf { t -> kotlin.math.abs(t.amount ?: 0.0) } }
                        .toList()
                        .sortedByDescending { it.second }
                        .take(5)

                    val byDate = expenses
                        .filter { it.date != null }
                        .groupBy { it.date!!.split(" ")[0].split("T")[0] }
                        .map { (date, items) ->
                            date to items.sumOf { kotlin.math.abs(it.amount ?: 0.0) }
                        }
                        .sortedBy { it.first }
                        .takeLast(7)

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .padding(horizontal = 20.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        Spacer(modifier = Modifier.height(12.dp))

                        // ── 1. Hormiga ────────────────────────────
                        HormigaCardMejorada(data.hormigaSummary)

                        Spacer(modifier = Modifier.height(20.dp))

                        // ── 2. Lista hormigas ─────────────────────
                        if (data.hormigas?.isNotEmpty() == true) {
                            StatSectionTitle("últimos gastos hormiga")
                            Spacer(modifier = Modifier.height(10.dp))
                            HormigasListMejorada(data.hormigas)
                            Spacer(modifier = Modifier.height(20.dp))
                        }

                        // ── 3. Distribución ───────────────────────
                        StatSectionTitle("distribución de movimientos")
                        Spacer(modifier = Modifier.height(10.dp))
                        DistribucionCardMejorada(
                            gastos   = totalExpenses,
                            ingresos = totalIncome,
                            pagos    = totalPayments,
                            total    = totalAll
                        )

                        Spacer(modifier = Modifier.height(20.dp))

                        // ── 4. Línea de gastos ────────────────────
                        if (byDate.isNotEmpty()) {
                            StatSectionTitle("evolución de gastos")
                            Spacer(modifier = Modifier.height(10.dp))
                            LineChartCardMejorada(byDate)
                            Spacer(modifier = Modifier.height(20.dp))
                        }

                        // ── 5. Categorías ─────────────────────────
                        if (byCategory.isNotEmpty()) {
                            StatSectionTitle("top categorías")
                            Spacer(modifier = Modifier.height(10.dp))
                            CategoriasBarCardMejorada(byCategory, totalExpenses)
                            Spacer(modifier = Modifier.height(20.dp))
                        }

                        // ── 6. Comercios ──────────────────────────
                        if (topMerchants.isNotEmpty()) {
                            StatSectionTitle("donde más gastas")
                            Spacer(modifier = Modifier.height(10.dp))
                            MerchantsCardMejorada(topMerchants)
                            Spacer(modifier = Modifier.height(20.dp))
                        }

                        // ── 7. Meta vs Realidad ───────────────────
                        StatSectionTitle("meta vs realidad")
                        Spacer(modifier = Modifier.height(10.dp))
                        MetaVsRealidadCardMejorada()

                        Spacer(modifier = Modifier.height(24.dp))
                    }
                }
            }
        }
    }
}

// ── Section Title ─────────────────────────────────────────
@Composable
fun StatSectionTitle(text: String) {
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
            text       = text,
            fontFamily = FrostyFreshFontFamily,
            fontSize   = 16.sp,
            fontWeight = FontWeight.Bold,
            color      = DarkOnBackground
        )
    }
}

// ── 1. Hormiga Card ───────────────────────────────────────
@Composable
fun HormigaCardMejorada(summary: HormigaSummary?) {
    val amount  = summary?.totalHormigaFormatted ?: "$0.00"
    val monthly = summary?.projectionMonthly     ?: 0.0
    val yearly  = summary?.projectionYearly      ?: 0.0

    FinlyCard {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier         = Modifier
                        .size(54.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color.White.copy(alpha = 0.35f))
                        .border(1.dp, Color(0xFFFF4757).copy(alpha = 0.4f), RoundedCornerShape(18.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("🐜", fontSize = 26.sp)
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text       = "gastos hormiga",
                        fontFamily = FrostyFreshFontFamily,
                        fontSize   = 12.sp,
                        color      = DarkOnSurfaceVariant.copy(alpha = 0.7f)
                    )
                    Text(
                        text       = amount,
                        fontFamily = FrostyFreshFontFamily,
                        fontSize   = 30.sp,
                        fontWeight = FontWeight.Bold,
                        color      = Color.White
                    )
                    Text(
                        text       = "pequeños gastos del mes",
                        fontFamily = FrostyFreshFontFamily,
                        fontSize   = 11.sp,
                        color      = DarkOnSurfaceVariant.copy(alpha = 0.5f)
                    )
                }
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color.White.copy(alpha = 0.35f))
                        .border(1.dp, Color(0xFFFF4757).copy(alpha = 0.4f), RoundedCornerShape(10.dp))
                        .padding(8.dp)
                ) {
                    Icon(
                        Icons.AutoMirrored.Filled.TrendingUp,
                        null,
                        tint     = Color(0xFFFF4757),
                        modifier = Modifier.size(22.dp)
                    )
                }
            }

            if (monthly > 0 || yearly > 0) {
                Spacer(modifier = Modifier.height(16.dp))
                HorizontalDivider(color = DarkOutline.copy(alpha = 0.12f))
                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier              = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    ProyeccionBox("proyección mensual", "$${"%.0f".format(monthly)}", Color(0xFFFFB347))
                    ProyeccionBox("proyección anual",   "$${"%.0f".format(yearly)}",  Color(0xFFFF4757), align = Alignment.End)
                }
            }
        }
    }
}

@Composable
fun ProyeccionBox(label: String, value: String, color: Color, align: Alignment.Horizontal = Alignment.Start) {
    Column(horizontalAlignment = align) {
        Text(
            text       = label,
            fontFamily = FrostyFreshFontFamily,
            fontSize   = 10.sp,
            color      = DarkOnSurfaceVariant.copy(alpha = 0.6f)
        )
        Text(
            text       = value,
            fontFamily = FrostyFreshFontFamily,
            fontSize   = 16.sp,
            fontWeight = FontWeight.Bold,
            color      = color
        )
    }
}

// ── 2. Lista hormigas ─────────────────────────────────────
@Composable
fun HormigasListMejorada(hormigas: List<DetailedTransaction>) {
    FinlyCard {
        Column(
            modifier            = Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(0.dp)
        ) {
            hormigas.take(5).forEachIndexed { index, tx ->
                Row(
                    modifier          = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier         = Modifier
                            .size(42.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White.copy(alpha = 0.35f))
                            .border(1.dp, Color(0xFFFF4757).copy(alpha = 0.4f), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(tx.categoryIcon ?: "🐜", fontSize = 20.sp)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text       = tx.merchant ?: tx.description ?: "Otros",
                            fontFamily = FrostyFreshFontFamily,
                            fontSize   = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color      = DarkOnBackground,
                            maxLines   = 1,
                            overflow   = TextOverflow.Ellipsis
                        )
                        Text(
                            text       = tx.date ?: "",
                            fontFamily = FrostyFreshFontFamily,
                            fontSize   = 11.sp,
                            color      = DarkOnSurfaceVariant.copy(alpha = 0.5f)
                        )
                    }
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFFFF4757).copy(alpha = 0.10f))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text       = tx.amountFormatted ?: "$0.00",
                            fontFamily = FrostyFreshFontFamily,
                            fontSize   = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color      = Color(0xFFFF4757)
                        )
                    }
                }
                if (index < hormigas.take(5).lastIndex) {
                    HorizontalDivider(
                        color    = DarkOutline.copy(alpha = 0.08f),
                        modifier = Modifier.padding(start = 50.dp)
                    )
                }
            }
        }
    }
}

// ── 3. Distribución ───────────────────────────────────────
@Composable
fun DistribucionCardMejorada(
    gastos: Double,
    ingresos: Double,
    pagos: Double,
    total: Double
) {
    val items = listOf(
        Triple("gastos",   gastos,   Color(0xFFFF4757)),
        Triple("ingresos", ingresos, Color(0xFF4CAF50)),
        Triple("pagos",    pagos,    Color(0xFFFFB347))
    )

    FinlyCard {
        Column(modifier = Modifier.padding(20.dp)) {

            // Barra segmentada con gradiente
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(12.dp)
                    .clip(RoundedCornerShape(6.dp))
            ) {
                items.forEach { (_, amount, color) ->
                    val ratio = (amount / total).toFloat().coerceIn(0.01f, 1f)
                    Box(
                        modifier = Modifier
                            .weight(ratio)
                            .fillMaxHeight()
                            .background(color)
                    )
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                items.forEach { (label, amount, color) ->
                    val pct = ((amount / total) * 100).toInt()
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(color.copy(alpha = 0.12f))
                                .padding(horizontal = 10.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text       = "$pct%",
                                fontFamily = FrostyFreshFontFamily,
                                fontSize   = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color      = color
                            )
                        }
                        Spacer(modifier = Modifier.height(5.dp))
                        Text(
                            text       = label,
                            fontFamily = FrostyFreshFontFamily,
                            fontSize   = 11.sp,
                            color      = DarkOnSurfaceVariant.copy(alpha = 0.7f)
                        )
                        Text(
                            text       = "$${"%.0f".format(amount)}",
                            fontFamily = FrostyFreshFontFamily,
                            fontSize   = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color      = Color.White
                        )
                    }
                }
            }
        }
    }
}

// ── 4. Línea de gastos ────────────────────────────────────
@Composable
fun LineChartCardMejorada(byDate: List<Pair<String, Double>>) {
    val maxVal  = byDate.maxOf { it.second }.toFloat().coerceAtLeast(1f)
    val animPct by animateFloatAsState(
        targetValue   = 1f,
        animationSpec = tween(1000, easing = EaseOutCubic),
        label         = "line"
    )
    val blue1 = Color(0xFF85B7EB)
    val blue2 = Color(0xFF0866FF)

    FinlyCard {
        Column(modifier = Modifier.padding(20.dp)) {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp) // Aumentado para dar espacio a los montos
            ) {
                val w     = size.width
                val h     = size.height
                val paddingY = 30.dp.toPx() // Espacio arriba para los montos
                val chartH = h - paddingY
                
                val stepX = w / (byDate.size - 1).coerceAtLeast(1)
                val pts   = byDate.mapIndexed { i, (_, v) ->
                    Offset(i * stepX, h - (v.toFloat() / maxVal) * chartH * animPct)
                }

                if (pts.size >= 2) {
                    // Área bajo la curva
                    val area = Path().apply {
                        moveTo(pts.first().x, h)
                        pts.forEach { lineTo(it.x, it.y) }
                        lineTo(pts.last().x, h)
                        close()
                    }
                    drawPath(
                        path  = area,
                        brush = Brush.verticalGradient(
                            listOf(blue2.copy(alpha = 0.35f), Color.Transparent),
                            startY = paddingY, endY = h
                        )
                    )

                    // Línea
                    val line = Path().apply {
                        moveTo(pts.first().x, pts.first().y)
                        pts.drop(1).forEach { lineTo(it.x, it.y) }
                    }
                    drawPath(
                        path  = line,
                        brush = Brush.linearGradient(listOf(blue1, blue2)),
                        style = Stroke(3.dp.toPx(), cap = StrokeCap.Round)
                    )

                    // Puntos
                    pts.forEach { pt ->
                        drawCircle(blue2,        6.dp.toPx(), pt)
                        drawCircle(Color.White,  3.dp.toPx(), pt)
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Labels con fecha y monto
            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                byDate.forEach { (date, amount) ->
                    val displayDate = try {
                        val parts = date.split(Regex("[/-]"))
                        if (parts.size >= 3) {
                            if (parts[0].length == 4) "${parts[2]}/${parts[1]}" else "${parts[0]}/${parts[1]}"
                        } else date.takeLast(5)
                    } catch (e: Exception) {
                        date.takeLast(5)
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text       = "$${amount.toInt()}",
                            fontFamily = FrostyFreshFontFamily,
                            fontSize   = 10.sp,
                            fontWeight = FontWeight.Bold,
                            color      = Color.White
                        )
                        Text(
                            text       = displayDate,
                            fontFamily = FrostyFreshFontFamily,
                            fontSize   = 9.sp,
                            color      = DarkOnSurfaceVariant.copy(alpha = 0.7f),
                            textAlign  = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

// ── 5. Categorías con barras ──────────────────────────────
@Composable
fun CategoriasBarCardMejorada(
    categories: List<Triple<String, Double, String>>,
    total: Double
) {
    FinlyCard {
        Column(
            modifier            = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            categories.forEachIndexed { index, (name, amount, icon) ->
                val ratio    = (amount / total.coerceAtLeast(1.0)).toFloat().coerceIn(0f, 1f)
                val color    = statCategoryColor(index)
                val animRatio by animateFloatAsState(
                    targetValue   = ratio,
                    animationSpec = tween(800, delayMillis = index * 100),
                    label         = "bar$index"
                )

                Row(
                    modifier          = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Emoji en caja con efecto glass
                    Box(
                        modifier         = Modifier
                            .size(44.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color.White.copy(alpha = 0.35f))
                            .border(1.dp, color.copy(alpha = 0.4f), RoundedCornerShape(12.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(icon, fontSize = 20.sp)
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Row(
                            modifier              = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment     = Alignment.CenterVertically
                        ) {
                            Text(
                                text       = name.lowercase().replaceFirstChar { it.uppercase() },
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

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(6.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(DarkPrimaryContainer.copy(alpha = 0.8f))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(animRatio)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(3.dp))
                                    .background(
                                        Brush.horizontalGradient(
                                            listOf(color.copy(alpha = 0.7f), color)
                                        )
                                    )
                            )
                        }

                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text       = "${(ratio * 100).toInt()}% del total",
                            fontFamily = FrostyFreshFontFamily,
                            fontSize   = 10.sp,
                            color      = DarkOnSurfaceVariant.copy(alpha = 0.45f)
                        )
                    }
                }
            }
        }
    }
}

// ── 6. Comercios ──────────────────────────────────────────
@Composable
fun MerchantsCardMejorada(merchants: List<Pair<String, Double>>) {
    val maxVal = merchants.maxOf { it.second }.coerceAtLeast(1.0)

    FinlyCard {
        Column(
            modifier            = Modifier.padding(horizontal = 20.dp, vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(0.dp)
        ) {
            merchants.forEachIndexed { index, (name, amount) ->
                val ratio    = (amount / maxVal).toFloat()
                val medalColor = when (index) {
                    0    -> Color(0xFFFFD700)
                    1    -> Color(0xFFC0C0C0)
                    2    -> Color(0xFFCD7F32)
                    else -> Color(0xFF85B7EB)
                }

                Row(
                    modifier          = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Medalla posición con efecto glass
                    Box(
                        modifier         = Modifier
                            .size(38.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.35f))
                            .border(1.dp, medalColor.copy(alpha = 0.4f), CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text       = "#${index + 1}",
                            fontFamily = FrostyFreshFontFamily,
                            fontSize   = 12.sp,
                            fontWeight = FontWeight.Bold,
                            color      = medalColor
                        )
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text       = name,
                            fontFamily = FrostyFreshFontFamily,
                            fontSize   = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color      = DarkOnBackground,
                            maxLines   = 1,
                            overflow   = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(DarkPrimaryContainer.copy(alpha = 0.5f))
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(ratio)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(medalColor)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Text(
                        text       = "$${"%.0f".format(amount)}",
                        fontFamily = FrostyFreshFontFamily,
                        fontSize   = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color      = medalColor
                    )
                }

                if (index < merchants.lastIndex) {
                    HorizontalDivider(
                        color    = DarkOutline.copy(alpha = 0.08f),
                        modifier = Modifier.padding(start = 46.dp)
                    )
                }
            }
        }
    }
}

// ── 7. Meta vs Realidad ───────────────────────────────────
@Composable
fun MetaVsRealidadCardMejorada() {
    val items = listOf(
        Triple("presupuesto mensual", 0.7f,  Color(0xFF85B7EB)),
        Triple("gastos reales",       0.85f, Color(0xFFFF4757)),
        Triple("meta de ahorro",      0.45f, Color(0xFF4CAF50))
    )

    FinlyCard {
        Column(
            modifier            = Modifier.padding(20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            items.forEach { (label, progress, color) ->
                val animP by animateFloatAsState(
                    targetValue   = progress,
                    animationSpec = tween(900),
                    label         = label
                )

                Column {
                    Row(
                        modifier              = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment     = Alignment.CenterVertically
                    ) {
                        Text(
                            text       = label,
                            fontFamily = FrostyFreshFontFamily,
                            fontSize   = 13.sp,
                            color      = DarkOnBackground
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(color.copy(alpha = 0.12f))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text(
                                text       = "${(progress * 100).toInt()}%",
                                fontFamily = FrostyFreshFontFamily,
                                fontSize   = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color      = color
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(DarkPrimaryContainer.copy(alpha = 0.5f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(animP)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(4.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(color.copy(alpha = 0.5f), color)
                                    )
                                )
                        )
                    }
                }
            }
        }
    }
}
