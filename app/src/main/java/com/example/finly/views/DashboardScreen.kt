package com.example.finly.views

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.finly.ui.theme.*
import com.example.finly.utils.FrostyFreshFontFamily

@Composable
fun DashboardView(navController: NavController) {
    val fuente = FrostyFreshFontFamily

    val userName   = "Thomas S."
    val balance    = 6000.0
    val netBalance = 1230.0
    val ingresos   = 5000.0
    val gastos     = 3770.0

    val donutCategories = listOf(
        DonutSlice("Comida",         1200.0, Color(0xFF85B7EB)),
        DonutSlice("Transporte",      800.0, Color(0xFF0866FF)),
        DonutSlice("Entretenimiento", 600.0, Color(0xFF08508F)),
        DonutSlice("Servicios",       700.0, Color(0xFF042C53)),
        DonutSlice("Otros",           470.0, Color(0xFF185FA5))
    )

    var selectedTab by remember { mutableStateOf(0) }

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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(FinlyTheme.gradients.mainBackground)
                .padding(innerPadding)
                .padding(top = 48.dp)
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState())
        ) {

            // ── Título ────────────────────────────────────────
            Text(
                text = "Bienvenida $userName",
                modifier = Modifier.fillMaxWidth(),
                textAlign = TextAlign.Center,
                style = TextStyle(
                    fontFamily = fuente,
                    fontSize = 28.sp,
                    color = DarkOnBackground
                )
            )

            Spacer(modifier = Modifier.height(24.dp))

            // ── Card grande: Te quedan + Ingresos/Gastos ─────
            FinlyCard {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        fontFamily = fuente,
                        text = "Te quedan",
                        style = TextStyle(fontSize = 14.sp, color = DarkOnSurfaceVariant)
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            fontFamily = fuente,
                            text = "$${balance.toInt()}",
                            style = TextStyle(
                                fontSize = 48.sp,
                                fontWeight = FontWeight.Bold,
                                color = DarkOnBackground
                            )
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            fontFamily = fuente,
                            text = "MXN",
                            modifier = Modifier.padding(bottom = 10.dp),
                            style = TextStyle(
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = DarkOnSurfaceVariant
                            )
                        )
                    }

                    Spacer(modifier = Modifier.height(20.dp))
                    HorizontalDivider(color = DarkOutline.copy(alpha = 0.3f))
                    Spacer(modifier = Modifier.height(20.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Ingresos
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(DarkPrimaryContainer)
                                .padding(14.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.TrendingUp,
                                    contentDescription = null,
                                    tint = DarkSecondary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    fontFamily = fuente,
                                    text = "INGRESOS",
                                    style = TextStyle(
                                        fontSize = 10.sp,
                                        letterSpacing = 1.sp,
                                        color = DarkOnSurfaceVariant
                                    )
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                fontFamily = fuente,
                                text = "$${ingresos.toInt()}",
                                style = TextStyle(
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DarkOnBackground
                                )
                            )
                        }

                        // Gastos
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(14.dp))
                                .background(DarkPrimaryContainer)
                                .padding(14.dp)
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = Icons.Filled.TrendingDown,
                                    contentDescription = null,
                                    tint = Color(0xFFFF4757),
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    fontFamily = fuente,
                                    text = "GASTOS",
                                    style = TextStyle(
                                        fontSize = 10.sp,
                                        letterSpacing = 1.sp,
                                        color = DarkOnSurfaceVariant
                                    )
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                fontFamily = fuente,
                                text = "$${gastos.toInt()}",
                                style = TextStyle(
                                    fontSize = 22.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = DarkOnBackground
                                )
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // ── Card: Balance ─────────────────────────────────
            FinlyCard {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        fontFamily = fuente,
                        text = "Balance",
                        style = TextStyle(fontSize = 14.sp, color = DarkOnSurfaceVariant)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        fontFamily = fuente,
                        text = "+$${netBalance.toInt()}",
                        style = TextStyle(
                            fontSize = 36.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkOnBackground
                        )
                    )
                    Spacer(modifier = Modifier.height(12.dp))

                    val total         = ingresos + gastos
                    val ingresosRatio = (ingresos / total).toFloat()
                    val gastosRatio   = (gastos   / total).toFloat()

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(8.dp)
                            .clip(RoundedCornerShape(4.dp))
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(ingresosRatio)
                                .fillMaxHeight()
                                .background(DarkSecondary)
                        )
                        Box(
                            modifier = Modifier
                                .weight(gastosRatio)
                                .fillMaxHeight()
                                .background(Color(0xFFFF4757))
                        )
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(DarkSecondary)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                fontFamily = fuente,
                                text = "Ingresos",
                                style = TextStyle(fontSize = 11.sp, color = DarkOnSurfaceVariant)
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(Color(0xFFFF4757))
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                fontFamily = fuente,
                                text = "Gastos",
                                style = TextStyle(fontSize = 11.sp, color = DarkOnSurfaceVariant)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // ── Card: Dona ────────────────────────────────────
            FinlyCard {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(fontFamily = fuente,
                        text = "Categorías de gastos",
                        style = TextStyle(fontSize = 14.sp, color = DarkOnSurfaceVariant)
                    )
                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        DonutChart(
                            slices = donutCategories,
                            modifier = Modifier.size(140.dp)
                        )

                        Spacer(modifier = Modifier.width(20.dp))

                        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            donutCategories.forEach { slice ->
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(10.dp)
                                            .clip(RoundedCornerShape(3.dp))
                                            .background(slice.color)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        fontFamily = fuente,
                                        text = slice.label,
                                        style = TextStyle(
                                            fontSize = 12.sp,
                                            color = DarkOnSurfaceVariant
                                        )
                                    )
                                    Spacer(modifier = Modifier.weight(1f))
                                    Text(
                                        fontFamily = fuente,
                                        text = "$${slice.value.toInt()}",
                                        style = TextStyle(
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color = DarkOnBackground
                                        )
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

// ── Donut Chart ───────────────────────────────────────────
data class DonutSlice(val label: String, val value: Double, val color: Color)

@Composable
fun DonutChart(slices: List<DonutSlice>, modifier: Modifier = Modifier) {
    val total   = slices.sumOf { it.value }.toFloat()
    val animPct by animateFloatAsState(
        targetValue = 1f,
        animationSpec = tween(durationMillis = 900, easing = EaseOutCubic),
        label = "donut"
    )

    Canvas(modifier = modifier) {
        val stroke     = size.minDimension * 0.18f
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
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.75f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(content = content)
    }
}

// ── Bottom Nav ────────────────────────────────────────────
data class FinlyNavItem(val label: String, val icon: ImageVector, val route: String)

@Composable
fun FinlyBottomNavBar(navController: NavController, selectedTab: Int, onTabSelected: (Int) -> Unit) {

    val items = listOf(
        FinlyNavItem("Principal",    Icons.Filled.Home,        "main_screen"),
        FinlyNavItem("Datos",        Icons.Filled.AttachMoney, "datos_route"),
        FinlyNavItem("Tarjetas",     Icons.Filled.Person,      "tarjetasList_route"),
        FinlyNavItem("Chat AI",      Icons.Filled.Chat,        "chatAI_route"),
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
                        popUpTo(navController.graph.startDestinationId) {
                            saveState = true
                        }
                        launchSingleTop = true
                        restoreState = true
                    }
                },
                icon = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        if (selected) {
                            Box(
                                modifier = Modifier
                                    .size(36.dp, 4.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(DarkPrimary)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                        }
                        Icon(
                            imageVector = item.icon,
                            contentDescription = item.label,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                },
                label = {
                    Text(
                        text = item.label,
                        fontSize = 7.5.sp,
                        maxLines = 1,
                        softWrap = false,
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
