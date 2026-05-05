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
import com.example.finly.ui.theme.*
import com.example.finly.viewModels.TransactionsViewModel
import com.example.finly.utils.FrostyFreshFontFamily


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
                            "Estadísticas",
                            fontFamily = OneSliceFontFamily,
                            fontSize   = 22.sp,
                            color      = Color.White
                        )
                        Text(
                            "Análisis de tus finanzas",
                            fontFamily = FrostyFreshFontFamily,
                            fontSize   = 14.sp,
                            color      = DarkOnSurfaceVariant.copy(alpha = 0.8f)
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
                else -> {
                    // ── Datos procesados ──────────────────────────
                    val transactions = data?.transactions ?: emptyList()

                    val expenses = transactions.filter {
                        it.type == "expense" || it.direction == "out"
                    }
                    val incomes = transactions.filter {
                        it.type == "income" || it.direction == "in"
                    }
                    val payments = transactions.filter { it.type == "payment" }

                    val totalExpenses = expenses.sumOf { it.amount }
                    val totalIncome   = incomes.sumOf { it.amount }
                    val totalPayments = payments.sumOf { it.amount }
                    val totalAll      = (totalExpenses + totalIncome + totalPayments).coerceAtLeast(1.0)

                    // Categorías top
                    val byCategory = expenses
                        .groupBy { it.categoryLabel.ifBlank { it.category } }
                        .mapValues { it.value.sumOf { t -> t.amount } }
                        .toList()
                        .sortedByDescending { it.second }
                        .take(5)

                    // Top comercios
                    val topMerchants = expenses
                        .groupBy { it.merchant.ifBlank { it.description } }
                        .mapValues { it.value.sumOf { t -> t.amount } }
                        .toList()
                        .sortedByDescending { it.second }
                        .take(5)

                    // Gastos por día (últimos 7)
                    val byDate = expenses
                        .groupBy { it.date.split(" ")[0].split("T")[0] }
                        .mapValues { it.value.sumOf { t -> t.amount } }
                        .toList()
                        .sortedBy { it.first }
                        .takeLast(7)

                    // Hormiga
                    val hormigaAmount = data?.hormigaSummary?.totalHormigaFormatted ?: "$0.00"

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .padding(horizontal = 20.dp)
                            .verticalScroll(rememberScrollState())
                    ) {
                        Spacer(modifier = Modifier.height(16.dp))

                        // ── 1. Card hormiga ───────────────────────
                        HormigaCardRediseñada(hormigaAmount)

                        Spacer(modifier = Modifier.height(16.dp))

                        // ── 2. Distribución por tipo ──────────────
                        SectionTitle("Distribución de movimientos")
                        Spacer(modifier = Modifier.height(10.dp))
                        DistribucionTipoCard(
                            gastos   = totalExpenses,
                            ingresos = totalIncome,
                            pagos    = totalPayments,
                            total    = totalAll
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        // ── 3. Gráfica de línea ───────────────────
                        if (byDate.isNotEmpty()) {
                            SectionTitle("Evolución de gastos (7 días)")
                            Spacer(modifier = Modifier.height(10.dp))
                            LineChartCard(byDate)
                            Spacer(modifier = Modifier.height(16.dp))
                        }

                        // ── 4. Barras por categoría ───────────────
                        if (byCategory.isNotEmpty()) {
                            SectionTitle("Top categorías")
                            Spacer(modifier = Modifier.height(10.dp))
                            CategoriasBarCard(
                                byCategory    = byCategory,
                                totalExpenses = totalExpenses
                            )
                            Spacer(modifier = Modifier.height(16.dp))
                        }

                        // ── 5. Top comercios ──────────────────────
                        if (topMerchants.isNotEmpty()) {
                            SectionTitle("Top 5 comercios")
                            Spacer(modifier = Modifier.height(10.dp))
                            TopMerchantsCard(topMerchants)
                            Spacer(modifier = Modifier.height(16.dp))
                        }

                        // ── 6. Heatmap ────────────────────────────
                        SectionTitle("Frecuencia de gastos")
                        Spacer(modifier = Modifier.height(10.dp))
                        HeatmapRediseñado()

                        Spacer(modifier = Modifier.height(16.dp))

                        // ── 7. Meta vs Realidad ───────────────────
                        SectionTitle("Meta vs Realidad")
                        Spacer(modifier = Modifier.height(10.dp))
                        MetaVsRealidadCard()

                        Spacer(modifier = Modifier.height(24.dp))
                    }
                }
            }
        }
    }
}

// ── 1. Hormiga rediseñada ─────────────────────────────────
@Composable
fun HormigaCardRediseñada(amount: String) {
    FinlyCard {
        Row(
            modifier          = Modifier.padding(20.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier         = Modifier
                    .size(52.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color(0xFFFF4757).copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Text("🐜", fontSize = 24.sp)
            }
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text       = "Gastos hormiga",
                    fontFamily = FrostyFreshFontFamily,
                    fontSize   = 14.sp,
                    color      = DarkOnSurfaceVariant
                )
                Text(
                    text       = amount,
                    fontFamily = FrostyFreshFontFamily,
                    fontSize   = 30.sp,
                    fontWeight = FontWeight.Bold,
                    color      = Color.White
                )
                Text(
                    text       = "Pequeños gastos del mes",
                    fontFamily = FrostyFreshFontFamily,
                    fontSize   = 13.sp,
                    color      = DarkOnSurfaceVariant.copy(alpha = 0.7f)
                )
            }
            Icon(
                imageVector        = Icons.AutoMirrored.Filled.TrendingUp,
                contentDescription = null,
                tint               = Color(0xFFFF4757),
                modifier           = Modifier.size(36.dp)
            )
        }
    }
}

// ── 2. Distribución por tipo ──────────────────────────────
@Composable
fun DistribucionTipoCard(
    gastos: Double,
    ingresos: Double,
    pagos: Double,
    total: Double
) {
    val items = listOf(
        Triple("Gastos",   gastos,   Color(0xFFFF4757)),
        Triple("Ingresos", ingresos, Color(0xFF4CAF50)),
        Triple("Pagos",    pagos,    Color(0xFFFFB347))
    )

    FinlyCard {
        Column(modifier = Modifier.padding(20.dp)) {

            // Barra segmentada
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

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly
            ) {
                items.forEach { (label, amount, color) ->
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Box(
                            modifier = Modifier
                                .size(10.dp)
                                .clip(CircleShape)
                                .background(color)
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text       = label,
                            fontFamily = FrostyFreshFontFamily,
                            fontSize   = 13.sp,
                            color      = DarkOnSurfaceVariant
                        )
                        Text(
                            text       = "$${"%.0f".format(amount)}",
                            fontFamily = FrostyFreshFontFamily,
                            fontSize   = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color      = color
                        )
                    }
                }
            }
        }
    }
}

// ── 3. Gráfica de línea ───────────────────────────────────
@Composable
fun LineChartCard(byDate: List<Pair<String, Double>>) {
    val maxVal   = byDate.maxOf { it.second }.toFloat().coerceAtLeast(1f)
    val animPct  by animateFloatAsState(
        targetValue   = 1f,
        animationSpec = tween(1200, easing = EaseOutCubic),
        label         = "line"
    )

    val blue1 = Color(0xFF85B7EB)
    val blue2 = Color(0xFF0866FF)

    FinlyCard {
        Column(modifier = Modifier.padding(20.dp)) {
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(140.dp)
            ) {
                val w        = size.width
                val h        = size.height
                val stepX    = w / (byDate.size - 1).coerceAtLeast(1)
                val points   = byDate.mapIndexed { i, (_, v) ->
                    Offset(i * stepX, h - (v.toFloat() / maxVal) * h * animPct)
                }

                // Área bajo la curva con gradiente
                if (points.size >= 2) {
                    val path = Path().apply {
                        moveTo(points.first().x, h)
                        points.forEach { lineTo(it.x, it.y) }
                        lineTo(points.last().x, h)
                        close()
                    }
                    drawPath(
                        path  = path,
                        brush = Brush.verticalGradient(
                            colors     = listOf(blue2.copy(alpha = 0.4f), Color.Transparent),
                            startY     = 0f,
                            endY       = h
                        )
                    )

                    // Línea
                    val linePath = Path().apply {
                        moveTo(points.first().x, points.first().y)
                        points.drop(1).forEach { lineTo(it.x, it.y) }
                    }
                    drawPath(
                        path        = linePath,
                        brush       = Brush.linearGradient(listOf(blue1, blue2)),
                        style       = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                    )

                    // Puntos
                    points.forEach { pt ->
                        drawCircle(color = blue2, radius = 5.dp.toPx(), center = pt)
                        drawCircle(color = Color.White, radius = 3.dp.toPx(), center = pt)
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Labels de fechas
            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                byDate.forEach { (date, _) ->
                    val displayDate = try {
                        val parts = date.split(Regex("[/-]"))
                        if (parts.size >= 2) {
                            if (parts[0].length == 4) { // YYYY-MM-DD
                                "${parts[2]}/${parts[1]}"
                            } else { // DD/MM/YYYY o DD/MMM/YYYY
                                "${parts[0]}/${parts[1]}"
                            }
                        } else {
                            date.takeLast(5)
                        }
                    } catch (e: Exception) {
                        date.takeLast(5)
                    }

                    Text(
                        text       = displayDate,
                        fontFamily = FrostyFreshFontFamily,
                        fontSize   = 12.sp,
                        color      = DarkOnSurfaceVariant,
                        textAlign  = TextAlign.Center
                    )
                }
            }
        }
    }
}

// ── 4. Barras por categoría ───────────────────────────────
@Composable
fun CategoriasBarCard(
    byCategory: List<Pair<String, Double>>,
    totalExpenses: Double
) {
    val colors = listOf(
        Color(0xFF85B7EB), Color(0xFF0866FF), Color(0xFF08508F),
        Color(0xFF185FA5), Color(0xFF4277AC)
    )

    FinlyCard {
        Column(modifier = Modifier.padding(20.dp)) {
            byCategory.forEachIndexed { i, (cat, amount) ->
                val ratio    = (amount / totalExpenses.coerceAtLeast(1.0)).toFloat()
                val color    = colors[i % colors.size]
                val animRatio by animateFloatAsState(
                    targetValue   = ratio,
                    animationSpec = tween(900, delayMillis = i * 100),
                    label         = "bar$i"
                )

                Column {
                    Row(
                        modifier              = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment     = Alignment.CenterVertically
                    ) {
                        Text(
                            text       = cat.replaceFirstChar { it.uppercase() },
                            fontFamily = FrostyFreshFontFamily,
                            fontSize   = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color      = DarkOnBackground,
                            modifier   = Modifier.weight(1f),
                            maxLines   = 1,
                            overflow   = TextOverflow.Ellipsis
                        )
                        Text(
                            text       = "$${"%.0f".format(amount)}",
                            fontFamily = FrostyFreshFontFamily,
                            fontSize   = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color      = Color.White
                        )
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                            .background(DarkPrimaryContainer)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(animRatio)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(4.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(color.copy(alpha = 0.6f), color)
                                    )
                                )
                        )
                    }
                }

                if (i < byCategory.lastIndex) Spacer(modifier = Modifier.height(14.dp))
            }
        }
    }
}

// ── 5. Top comercios ──────────────────────────────────────
@Composable
fun TopMerchantsCard(topMerchants: List<Pair<String, Double>>) {
    val maxVal = topMerchants.maxOf { it.second }.coerceAtLeast(1.0)

    FinlyCard {
        Column(modifier = Modifier.padding(20.dp)) {
            topMerchants.forEachIndexed { i, (merchant, amount) ->
                val ratio = (amount / maxVal).toFloat()
                val color = when (i) {
                    0    -> Color(0xFFFFD700) // oro
                    1    -> Color(0xFFC0C0C0) // plata
                    2    -> Color(0xFFCD7F32) // bronce
                    else -> Color(0xFF85B7EB)
                }

                Row(
                    modifier          = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Posición
                    Box(
                        modifier         = Modifier
                            .size(32.dp)
                            .clip(CircleShape)
                            .background(color.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text       = "#${i + 1}",
                            fontFamily = FrostyFreshFontFamily,
                            fontSize   = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color      = color
                        )
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text       = merchant,
                            fontFamily = FrostyFreshFontFamily,
                            fontSize   = 15.sp,
                            fontWeight = FontWeight.SemiBold,
                            color      = DarkOnBackground,
                            maxLines   = 1,
                            overflow   = TextOverflow.Ellipsis
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(4.dp)
                                .clip(RoundedCornerShape(2.dp))
                                .background(DarkPrimaryContainer)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth(ratio)
                                    .fillMaxHeight()
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(color)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(10.dp))

                    Text(
                        text       = "$${"%.0f".format(amount)}",
                        fontFamily = FrostyFreshFontFamily,
                        fontSize   = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color      = color
                    )
                }
            }
        }
    }
}

// ── 6. Heatmap rediseñado ─────────────────────────────────
@Composable
fun HeatmapRediseñado() {
    val activityData = listOf(
        2, 0, 5, 8, 10, 0, 3,
        1, 0, 0, 4,  2, 9, 1,
        0, 3, 5, 2,  0, 7, 4,
        2, 1, 0, 6,  3, 0, 0,
        5, 8, 0, 0,  0, 0, 0
    )

    FinlyCard {
        Column(modifier = Modifier.padding(16.dp)) {

            // Días de la semana
            Row(modifier = Modifier.fillMaxWidth()) {
                listOf("L", "M", "X", "J", "V", "S", "D").forEach { dia ->
                    Text(
                        text       = dia,
                        modifier   = Modifier.weight(1f),
                        textAlign  = TextAlign.Center,
                        fontFamily = FrostyFreshFontFamily,
                        fontSize   = 12.sp,
                        color      = DarkOnSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            val chunks = activityData.chunked(7)
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                chunks.forEach { week ->
                    Row(
                        modifier              = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        week.forEach { intensity ->
                            val (bgColor, textColor) = when {
                                intensity == 0  -> Pair(Color.White.copy(alpha = 0.05f), Color.Transparent)
                                intensity <= 3  -> Pair(Color(0xFF085898).copy(alpha = 0.4f), Color(0xFF85B7EB))
                                intensity <= 6  -> Pair(Color(0xFF0866FF).copy(alpha = 0.6f), Color.White)
                                else            -> Pair(Color(0xFF85B7EB), DarkBackground)
                            }
                            Box(
                                modifier         = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(bgColor),
                                contentAlignment = Alignment.Center
                            ) {
                                if (intensity > 0) {
                                    Text(
                                        text      = "$intensity",
                                        fontSize  = 8.sp,
                                        color     = textColor,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                        if (week.size < 7) {
                            repeat(7 - week.size) {
                                Spacer(modifier = Modifier.weight(1f))
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Leyenda
            Row(
                modifier              = Modifier.fillMaxWidth(),
                verticalAlignment     = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.End
            ) {
                Text(
                    "Menos",
                    fontFamily = FrostyFreshFontFamily,
                    fontSize   = 12.sp,
                    color      = DarkOnSurfaceVariant
                )
                Spacer(modifier = Modifier.width(4.dp))
                listOf(0.05f, 0.3f, 0.6f, 1f).forEach { alpha ->
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(RoundedCornerShape(3.dp))
                            .background(Color(0xFF0866FF).copy(alpha = alpha))
                    )
                    Spacer(modifier = Modifier.width(3.dp))
                }
                Text(
                    "Más",
                    fontFamily = FrostyFreshFontFamily,
                    fontSize   = 12.sp,
                    color      = DarkOnSurfaceVariant
                )
            }
        }
    }
}

// ── 7. Meta vs Realidad ───────────────────────────────────
@Composable
fun MetaVsRealidadCard() {
    val items = listOf(
        Triple("Presupuesto mensual", 0.7f,  Color(0xFF85B7EB)),
        Triple("Gastos reales",       0.85f, Color(0xFFFF4757)),
        Triple("Meta de ahorro",      0.45f, Color(0xFF4CAF50))
    )

    FinlyCard {
        Column(modifier = Modifier.padding(20.dp)) {
            items.forEach { (label, progress, color) ->
                val animP by animateFloatAsState(
                    targetValue   = progress,
                    animationSpec = tween(1000),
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
                            fontSize   = 15.sp,
                            color      = DarkOnBackground
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(color.copy(alpha = 0.15f))
                                .padding(horizontal = 8.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text       = "${(progress * 100).toInt()}%",
                                fontFamily = FrostyFreshFontFamily,
                                fontSize   = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color      = color
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(DarkPrimaryContainer)
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(animP)
                                .fillMaxHeight()
                                .clip(RoundedCornerShape(5.dp))
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(color.copy(alpha = 0.5f), color)
                                    )
                                )
                        )
                    }
                }

                if (label != items.last().first) Spacer(modifier = Modifier.height(16.dp))
            }
        }
    }
}