package com.example.finly.views

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.snapping.rememberSnapFlingBehavior
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.finly.components.FinlyCard
import com.example.finly.ui.theme.*
import com.example.finly.viewModels.TransactionsViewModel

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun EstadisticasView(
    navController: NavController,
    transactionsViewModel: TransactionsViewModel = viewModel()
) {
    // Sincronizar al entrar
    LaunchedEffect(Unit) {
        transactionsViewModel.loadTransactions()
    }

    val data = transactionsViewModel.transactionsData
    val isLoading = transactionsViewModel.isLoading
    val error = transactionsViewModel.errorMessage

    var selectedTab by remember { mutableIntStateOf(4) }
    val lazyListState = rememberLazyListState()
    val configuration = LocalConfiguration.current
    val screenWidth = configuration.screenWidthDp.dp

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("ESTADÍSTICAS", fontFamily = OneSliceFontFamily, fontSize = 24.sp, color = Color.White) },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(containerColor = Color.Transparent)
            )
        },
        bottomBar = {
            FinlyBottomNavBar(
                navController = navController,
                selectedTab = selectedTab,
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
                Text(text = error, color = MaterialTheme.colorScheme.error, modifier = Modifier.align(Alignment.Center))
            } else if (data != null) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .verticalScroll(rememberScrollState())
                ) {
                    Spacer(modifier = Modifier.height(20.dp))

                    // ── Resumen Hormiga (Datos Reales de n8n) ────────────────
                    Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                        HormigaSummaryCard(data.hormigaSummary?.totalHormigaFormatted ?: "$0.00")
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // ── Heatmap de Actividad (Basado en volumen de transacciones) ──
                    Text(
                        text = "Frecuencia de Gastos",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 20.dp).padding(bottom = 12.dp)
                    )
                    Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                        ActivityHeatmap() // Aquí podrías pasarle data.transactions para intensidad real
                    }

                    Spacer(modifier = Modifier.height(32.dp))

                    // ── Carrusel de Gráficas Reales ──────────────────
                    Text(
                        text = "Análisis por Categoría",
                        style = MaterialTheme.typography.titleMedium,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 20.dp).padding(bottom = 12.dp)
                    )

                    LazyRow(
                        state = lazyListState,
                        flingBehavior = rememberSnapFlingBehavior(lazyListState = lazyListState),
                        contentPadding = PaddingValues(horizontal = 20.dp),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        item {
                            // Gráfica de Categorías con datos de n8n
                            val categories = data.transactions
                                .filter { it.type == "expense" }
                                .groupBy { it.categoryLabel }
                                .mapValues { it.value.sumOf { t -> t.amount } }
                                .toList()
                                .sortedByDescending { it.second }
                                .take(5)

                            Column(modifier = Modifier.width(screenWidth - 40.dp)) {
                                Text("Top Gastos", color = DarkSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Spacer(modifier = Modifier.height(8.dp))
                                WeeklyBarChart(
                                    data = categories.map { it.second.toFloat() },
                                    days = categories.map { it.first }
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(32.dp))

                    Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                        ComparisonCard()
                    }
                    
                    Spacer(modifier = Modifier.height(100.dp))
                }
            }
        }
    }
}

@Composable
fun HormigaSummaryCard(amount: String) {
    FinlyCard {
        Row(
            modifier = Modifier.padding(20.dp).fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = "Gastos hormiga del mes", fontSize = 14.sp, color = DarkOnSurfaceVariant)
                Text(text = amount, fontSize = 32.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.TrendingUp,
                contentDescription = null,
                tint = Color(0xFFFF4757),
                modifier = Modifier.size(48.dp)
            )
        }
    }
}

@Composable
fun ActivityHeatmap() {
    // Datos simulados (puedes pasarlos desde el ViewModel después)
    val activityData = listOf(2, 0, 5, 8, 10, 0, 3, 1, 0, 0, 4, 2, 9, 1, 0, 3, 5, 2, 0, 7, 4, 2, 1, 0, 6, 3, 0, 0, 5, 8)

    FinlyCard {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(modifier = Modifier.fillMaxWidth()) {
                listOf("L", "M", "M", "J", "V", "S", "D").forEach { dia ->
                    Text(text = dia, modifier = Modifier.weight(1f), textAlign = TextAlign.Center, fontSize = 10.sp, color = DarkOnSurfaceVariant)
                }
            }
            Spacer(modifier = Modifier.height(8.dp))
            val chunks = activityData.chunked(7)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                chunks.forEach { week ->
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        week.forEach { intensity ->
                            val color = when {
                                intensity == 0 -> Color.White.copy(alpha = 0.05f)
                                intensity <= 3 -> DarkPrimary.copy(alpha = 0.3f)
                                intensity <= 6 -> DarkPrimary.copy(alpha = 0.6f)
                                else -> DarkPrimary
                            }
                            Box(modifier = Modifier.weight(1f).aspectRatio(1f).clip(RoundedCornerShape(4.dp)).background(color))
                        }
                        if (week.size < 7) repeat(7 - week.size) { Spacer(modifier = Modifier.weight(1f)) }
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.End, modifier = Modifier.fillMaxWidth()) {
                Text("Menos", fontSize = 10.sp, color = DarkOnSurfaceVariant)
                Spacer(modifier = Modifier.width(4.dp))
                listOf(0.05f, 0.3f, 0.6f, 1f).forEach { alpha ->
                    Box(modifier = Modifier.size(10.dp).clip(RoundedCornerShape(2.dp)).background(DarkPrimary.copy(alpha = alpha)))
                    Spacer(modifier = Modifier.width(2.dp))
                }
                Text("Más", fontSize = 10.sp, color = DarkOnSurfaceVariant)
            }
        }
    }
}

@Composable
fun WeeklyBarChart(data: List<Float>, days: List<String>) {
    val maxVal = data.maxOrNull() ?: 1f
    FinlyCard {
        Row(
            modifier = Modifier.padding(20.dp).fillMaxWidth().height(200.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            data.forEachIndexed { index, value ->
                val barHeightPct = value / maxVal
                val animatedHeight by animateFloatAsState(targetValue = barHeightPct, animationSpec = tween(1000, delayMillis = index * 100), label = "h")
                val barColor = if (index % 2 == 0) DarkPrimary else DarkSecondary
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxHeight().weight(1f)) {
                    Box(modifier = Modifier.weight(1f).fillMaxWidth(), contentAlignment = Alignment.BottomCenter) {
                        Box(modifier = Modifier.width(24.dp).fillMaxHeight(animatedHeight).clip(RoundedCornerShape(6.dp)).background(barColor))
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(text = days[index], fontSize = 9.sp, fontWeight = FontWeight.Medium, color = DarkOnSurfaceVariant, maxLines = 1, textAlign = TextAlign.Center)
                }
            }
        }
    }
}

@Composable
fun ComparisonCard() {
    FinlyCard {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(text = "Meta vs Realidad", fontSize = 14.sp, color = DarkOnSurfaceVariant)
            Spacer(modifier = Modifier.height(16.dp))
            LinearProgressItem("Presupuesto", 0.7f, DarkSecondary)
            Spacer(modifier = Modifier.height(12.dp))
            LinearProgressItem("Gastos Reales", 0.85f, Color(0xFFFF4757))
        }
    }
}

@Composable
fun LinearProgressItem(label: String, progress: Float, color: Color) {
    Column {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(text = label, fontSize = 12.sp, color = Color.White)
            Text(text = "${(progress * 100).toInt()}%", fontSize = 12.sp, color = Color.White)
        }
        Spacer(modifier = Modifier.height(4.dp))
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
            color = color,
            trackColor = Color.White.copy(alpha = 0.1f)
        )
    }
}
