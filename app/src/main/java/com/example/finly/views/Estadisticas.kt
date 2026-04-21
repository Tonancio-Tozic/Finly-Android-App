package com.example.finly.views

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.TrendingUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.finly.ui.theme.*
import com.example.finly.utils.FrostyFreshFontFamily

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EstadisticasView(navController: NavController) {
    var selectedTab by remember { mutableStateOf(4) }
    val fuente = FrostyFreshFontFamily
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        "ESTADÍSTICAS",
                        fontFamily = fuente,
                        fontSize = 24.sp,
                        color = Color.White
                    )
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color.Transparent
                )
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(FinlyTheme.gradients.mainBackground)
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
        ) {
            Spacer(modifier = Modifier.height(20.dp))

            // ── Resumen de Ahorro ──────────────────────────────
            SavingsSummaryCard()

            Spacer(modifier = Modifier.height(24.dp))

            // ── Gráfico de Barras Semanal ──────────────────────
            Text(
                fontFamily = fuente,
                text = "Gastos de la Semana",
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                modifier = Modifier.padding(bottom = 16.dp)
            )
            
            WeeklyBarChart(
                data = listOf(450f, 900f, 1200f, 800f, 1500f, 600f, 300f),
                days = listOf("Lun", "Mar", "Mie", "Jue", "Vie", "Sab", "Dom")
            )

            Spacer(modifier = Modifier.height(32.dp))

            // ── Comparativa Mensual ────────────────────────────
            ComparisonCard()
            
            Spacer(modifier = Modifier.height(100.dp)) // Espacio para el BottomBar
        }
    }
}

@Composable
fun SavingsSummaryCard() {
    val fuente = FrostyFreshFontFamily
    FinlyCard {
        Row(
            modifier = Modifier
                .padding(20.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    fontFamily = FrostyFreshFontFamily
                    ,
                    text = "Ahorro total este mes",
                    fontSize = 14.sp,
                    color = DarkOnSurfaceVariant
                )
                Text(
                    fontFamily = FrostyFreshFontFamily,
                    text = "$2,450.00",
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Bold,
                    color = Color.White
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Filled.TrendingUp,
                contentDescription = null,
                tint = DarkSecondary,
                modifier = Modifier.size(48.dp)
            )
        }
    }
}

@Composable
fun WeeklyBarChart(data: List<Float>, days: List<String>) {
    val maxVal = data.maxOrNull() ?: 1f
    
    FinlyCard {
        Row(
            modifier = Modifier
                .padding(20.dp)
                .fillMaxWidth()
                .height(200.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            data.forEachIndexed { index, value ->
                val barHeightPct = value / maxVal
                val animatedHeight by animateFloatAsState(
                    targetValue = barHeightPct,
                    animationSpec = tween(durationMillis = 1000, delayMillis = index * 100),
                    label = "barHeight"
                )

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Bottom,
                    modifier = Modifier.fillMaxHeight()
                ) {
                    Box(
                        modifier = Modifier
                            .width(30.dp)
                            .fillMaxHeight(animatedHeight)
                            .clip(RoundedCornerShape(topStart = 8.dp, topEnd = 8.dp))
                            .background(
                                Brush.verticalGradient(
                                    listOf(DarkPrimary, DarkSecondary)
                                )
                            )
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        fontFamily = FrostyFreshFontFamily,
                        text = days[index],
                        fontSize = 10.sp,
                        color = DarkOnSurfaceVariant
                    )
                }
            }
        }
    }
}

@Composable
fun ComparisonCard() {
    FinlyCard {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                fontFamily = FrostyFreshFontFamily,
                text = "Meta vs Realidad",
                fontSize = 14.sp,
                color = DarkOnSurfaceVariant
            )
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
            modifier = Modifier
                .fillMaxWidth()
                .height(8.dp)
                .clip(RoundedCornerShape(4.dp)),
            color = color,
            trackColor = Color.White.copy(alpha = 0.1f)
        )
    }
}
