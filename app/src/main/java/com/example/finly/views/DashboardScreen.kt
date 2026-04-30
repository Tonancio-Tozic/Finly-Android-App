package com.example.finly.views

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.finly.ui.theme.*
import com.example.finly.viewModels.DashboardViewModel

@Composable
fun DashboardView(
    navController: NavController,
    dashboardViewModel: DashboardViewModel = viewModel()
) {
    LaunchedEffect(Unit) {
        dashboardViewModel.loadDashboardData()
    }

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
                val balance = mainAccount?.balance ?: 0.0
                
                val income = data.summary?.totalIncome ?: data.financialProfile.monthlyIncome
                val totalExpenses = data.summary?.totalExpenses ?: 0.0
                
                val donutCategories = listOf(
                    DonutSlice("Gastos", totalExpenses, DarkPrimary),
                    DonutSlice("Disponible", balance, DarkSecondary)
                )

                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                        .padding(top = 24.dp)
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

                    FinlyCard {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Text(text = "Saldo total", style = TextStyle(fontSize = 14.sp, color = DarkOnSurfaceVariant))
                            Spacer(modifier = Modifier.height(6.dp))
                            Row(verticalAlignment = Alignment.Bottom) {
                                Text(
                                    text = "$${balance.toInt()}",
                                    style = TextStyle(fontSize = 48.sp, fontWeight = FontWeight.Bold, color = DarkOnBackground)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(
                                    text = mainAccount?.currency ?: "MXN",
                                    modifier = Modifier.padding(bottom = 10.dp),
                                    style = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = DarkOnSurfaceVariant)
                                )
                            }

                            Spacer(modifier = Modifier.height(20.dp))
                            HorizontalDivider(color = DarkOutline.copy(alpha = 0.3f))
                            Spacer(modifier = Modifier.height(20.dp))

                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                DashboardMiniStat(
                                    label = "INGRESOS", 
                                    value = income.toInt(), 
                                    icon = Icons.AutoMirrored.Filled.TrendingUp, 
                                    color = DarkSecondary,
                                    modifier = Modifier.weight(1f)
                                )
                                DashboardMiniStat(
                                    label = "GASTOS", 
                                    value = totalExpenses.toInt(), 
                                    icon = Icons.AutoMirrored.Filled.TrendingDown, 
                                    color = Color(0xFFFF4757),
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(16.dp))

                    FinlyCard {
                        Column(modifier = Modifier.padding(20.dp)) {
                            Text(text = "Resumen de cuenta", style = TextStyle(fontSize = 14.sp, color = DarkOnSurfaceVariant))
                            Spacer(modifier = Modifier.height(16.dp))
                            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                                DonutChart(slices = donutCategories, modifier = Modifier.size(120.dp))
                                Spacer(modifier = Modifier.width(20.dp))
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    donutCategories.forEach { slice ->
                                        DonutLegendItem(slice)
                                    }
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(24.dp))
                }
            }
        }
    }
}

@Composable
fun DashboardMiniStat(label: String, value: Int, icon: ImageVector, color: Color, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .background(DarkPrimaryContainer)
            .padding(14.dp)
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(16.dp))
            Spacer(modifier = Modifier.width(4.dp))
            Text(text = label, style = TextStyle(fontSize = 10.sp, letterSpacing = 1.sp, color = DarkOnSurfaceVariant))
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(text = "$$value", style = TextStyle(fontSize = 20.sp, fontWeight = FontWeight.Bold, color = DarkOnBackground))
    }
}

@Composable
fun DonutLegendItem(slice: DonutSlice) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(modifier = Modifier.size(10.dp).clip(RoundedCornerShape(3.dp)).background(slice.color))
        Spacer(modifier = Modifier.width(6.dp))
        Text(text = slice.label, style = TextStyle(fontSize = 12.sp, color = DarkOnSurfaceVariant))
        Spacer(modifier = Modifier.weight(1f))
        Text(text = "$${slice.value.toInt()}", style = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = DarkOnBackground))
    }
}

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

@Composable
fun FinlyCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(content = content)
    }
}

data class FinlyNavItem(val label: String, val icon: ImageVector, val route: String)

@Composable
fun FinlyBottomNavBar(navController: NavController, selectedTab: Int, onTabSelected: (Int) -> Unit) {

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
                                    .size(32.dp, 4.dp)
                                    .clip(RoundedCornerShape(2.dp))
                                    .background(DarkPrimary)
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                        }
                        Icon(
                            imageVector = item.icon,
                            contentDescription = item.label,
                            modifier = Modifier.size(20.dp)
                        )
                    }
                },
                label = {
                    Text(
                        text = item.label,
                        fontSize = 7.sp, // Un poco más pequeño para que quepan todos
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
