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
import androidx.navigation.NavController
import com.example.finly.components.FinlyCard
import com.example.finly.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class, ExperimentalFoundationApi::class)
@Composable
fun EstadisticasView(navController: NavController) {
    var selectedTab by remember { mutableIntStateOf(4) }
    val lazyListState = rememberLazyListState()
    val configuration = LocalConfiguration.current
    val screenWidth = configuration.screenWidthDp.dp

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        "ESTADÍSTICAS",
                        fontFamily = OneSliceFontFamily,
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
        ) {
            Spacer(modifier = Modifier.height(20.dp))

            Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                SavingsSummaryCard()
            }

            Spacer(modifier = Modifier.height(24.dp))

            Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                MonthlyEvolutionChart(
                    data = listOf(2000f, 2500f, 2200f, 3000f, 3500f, 3200f, 4500f)
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            // ── Heatmap de Actividad Corregido ────────────────
            Text(
                text = "Intensidad de Gastos (Mes)",
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                modifier = Modifier.padding(horizontal = 20.dp).padding(bottom = 12.dp)
            )
            Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                ActivityHeatmap()
            }

            Spacer(modifier = Modifier.height(32.dp))

            Text(
                text = "Análisis Detallado",
                style = MaterialTheme.typography.titleMedium,
                color = Color.White,
                modifier = Modifier
                    .padding(horizontal = 20.dp)
                    .padding(bottom = 12.dp)
            )

            LazyRow(
                state = lazyListState,
                flingBehavior = rememberSnapFlingBehavior(lazyListState = lazyListState),
                contentPadding = PaddingValues(horizontal = 20.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                item {
                    Column(modifier = Modifier.width(screenWidth - 40.dp)) {
                        Text("Semanal", color = DarkSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        WeeklyBarChart(
                            data = listOf(450f, 900f, 1200f, 800f, 1500f, 600f, 300f),
                            days = listOf("Lun", "Mar", "Mie", "Jue", "Vie", "Sab", "Dom")
                        )
                    }
                }

                item {
                    Column(modifier = Modifier.width(screenWidth - 40.dp)) {
                        Text("Mensual (6 meses)", color = DarkSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        WeeklyBarChart(
                            data = listOf(8000f, 12000f, 9500f, 11000f, 13000f, 10500f),
                            days = listOf("Ene", "Feb", "Mar", "Abr", "May", "Jun")
                        )
                    }
                }

                item {
                    Column(modifier = Modifier.width(screenWidth - 40.dp)) {
                        Text("Por Categoría", color = DarkSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(8.dp))
                        WeeklyBarChart(
                            data = listOf(3000f, 1500f, 2000f, 1200f, 800f),
                            days = listOf("Comida", "Ropa", "Ocio", "Gym", "Otros")
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Box(modifier = Modifier.padding(horizontal = 20.dp)) {
                ComparisonCard()
            }
            
            Spacer(modifier = Modifier.height(100.dp))
        }
    }
}

@Composable
fun ActivityHeatmap() {
    val activityData = remember {
        listOf(
            2, 0, 5, 8, 10, 0, 3, // Sem 1
            1, 0, 0, 4, 2, 9, 1, // Sem 2
            0, 3, 5, 2, 0, 7, 4, // Sem 3
            2, 1, 0, 6, 3, 0, 0, // Sem 4
            5, 8                 // Sem 5 (Incompleta)
        )
    }

    FinlyCard {
        Column(modifier = Modifier.padding(16.dp)) {
            // Títulos de los días para que se entienda la cuadrícula
            Row(modifier = Modifier.fillMaxWidth()) {
                listOf("L", "M", "M", "J", "V", "S", "D").forEach { dia ->
                    Text(
                        text = dia,
                        modifier = Modifier.weight(1f),
                        textAlign = TextAlign.Center,
                        fontSize = 10.sp,
                        color = DarkOnSurfaceVariant
                    )
                }
            }
            
            Spacer(modifier = Modifier.height(8.dp))

            // Cambiamos a Column externa para que cada chunk sea una FILA (Semana)
            val chunks = activityData.chunked(7)
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                chunks.forEach { week ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        week.forEach { intensity ->
                            val color = when {
                                intensity == 0 -> Color.White.copy(alpha = 0.05f)
                                intensity <= 3 -> DarkPrimary.copy(alpha = 0.3f)
                                intensity <= 6 -> DarkPrimary.copy(alpha = 0.6f)
                                else -> DarkPrimary
                            }
                            Box(
                                modifier = Modifier
                                    .weight(1f) // Estira los cuadros proporcionalmente
                                    .aspectRatio(1f) // Los hace cuadrados perfectos
                                    .clip(RoundedCornerShape(4.dp))
                                    .background(color)
                            )
                        }
                        // Si la última fila está incompleta, rellenamos con espacios para no romper el diseño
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
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.End,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Menos", fontSize = 10.sp, color = DarkOnSurfaceVariant)
                Spacer(modifier = Modifier.width(4.dp))
                listOf(0.05f, 0.3f, 0.6f, 1f).forEach { alpha ->
                    Box(
                        modifier = Modifier
                            .size(10.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(DarkPrimary.copy(alpha = alpha))
                    )
                    Spacer(modifier = Modifier.width(2.dp))
                }
                Spacer(modifier = Modifier.width(4.dp))
                Text("Más", fontSize = 10.sp, color = DarkOnSurfaceVariant)
            }
        }
    }
}

@Composable
fun MonthlyEvolutionChart(data: List<Float>) {
    val maxVal = data.maxOrNull() ?: 1f
    
    FinlyCard {
        Column(modifier = Modifier.padding(20.dp)) {
            Text(
                text = "Evolución de Saldo",
                fontSize = 14.sp,
                color = DarkOnSurfaceVariant
            )
            Spacer(modifier = Modifier.height(16.dp))
            
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
            ) {
                val width = size.width
                val height = size.height
                val spacing = width / (data.size - 1)
                
                val path = Path()
                val fillPath = Path()
                
                data.forEachIndexed { index, value ->
                    val x = index * spacing
                    val y = height - (value / maxVal * height)
                    
                    if (index == 0) {
                        path.moveTo(x, y)
                        fillPath.moveTo(x, height)
                        fillPath.lineTo(x, y)
                    } else {
                        path.lineTo(x, y)
                        fillPath.lineTo(x, y)
                    }
                    
                    if (index == data.size - 1) {
                        fillPath.lineTo(x, height)
                        fillPath.close()
                    }
                }
                
                drawPath(
                    path = fillPath,
                    color = DarkSecondary.copy(alpha = 0.2f)
                )
                
                drawPath(
                    path = path,
                    color = Color.White,
                    style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round)
                )
            }
        }
    }
}

@Composable
fun SavingsSummaryCard() {
    FinlyCard {
        Row(
            modifier = Modifier
                .padding(20.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Ahorro total este mes",
                    fontSize = 14.sp,
                    color = DarkOnSurfaceVariant
                )
                Text(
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

                val barColor = if (index % 2 == 0) DarkPrimary else DarkSecondary

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier
                        .fillMaxHeight()
                        .weight(1f) 
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth(),
                        contentAlignment = Alignment.BottomCenter
                    ) {
                        Box(
                            modifier = Modifier
                                .width(24.dp)
                                .fillMaxHeight(animatedHeight)
                                .clip(RoundedCornerShape(6.dp))
                                .background(barColor)
                        )
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = days[index],
                        fontSize = 9.sp,
                        fontWeight = FontWeight.Medium,
                        color = DarkOnSurfaceVariant,
                        maxLines = 1,
                        textAlign = TextAlign.Center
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
