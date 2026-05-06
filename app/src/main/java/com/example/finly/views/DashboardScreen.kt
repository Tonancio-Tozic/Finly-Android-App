package com.example.finly.views

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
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
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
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

// ── Avatar con menú desplegable ───────────────────────────
@Composable
fun UserAvatarMenu(
    userName: String,
    navController: NavController,
    onUploadEstados: () -> Unit
) {
    var menuExpanded by remember { mutableStateOf(false) }
    val initial = userName.firstOrNull()?.uppercaseChar() ?: 'U'

    Box {
        // Círculo avatar
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(
                        colors = listOf(Color(0xFF0866FF), Color(0xFF378ADD)),
                        start  = Offset(0f, 0f),
                        end    = Offset(Float.POSITIVE_INFINITY, Float.POSITIVE_INFINITY)
                    )
                )
                .border(2.dp, Color(0xFF85B7EB).copy(alpha = 0.6f), CircleShape)
                .clickable { menuExpanded = true },
            contentAlignment = Alignment.Center
        ) {
            Text(
                text  = initial.toString(),
                style = TextStyle(
                    fontFamily = FrostyFreshFontFamily,
                    fontSize   = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color      = Color.White
                )
            )
        }

        // Dropdown menú
        DropdownMenu(
            expanded         = menuExpanded,
            onDismissRequest = { menuExpanded = false },
            modifier = Modifier
                .clip(RoundedCornerShape(16.dp))
                .background(DarkSurfaceVariant)
                .width(200.dp)
        ) {
            // Header del menú
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(DarkPrimaryContainer)
                    .padding(horizontal = 16.dp, vertical = 12.dp)
            ) {
                Text(
                    text  = userName,
                    style = TextStyle(
                        fontFamily = FrostyFreshFontFamily,
                        fontSize   = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color      = DarkOnBackground
                    )
                )
                Text(
                    text  = "Mi cuenta",
                    style = TextStyle(fontSize = 11.sp, color = DarkOnSurfaceVariant.copy(alpha = 0.6f))
                )
            }

            HorizontalDivider(color = DarkOutline.copy(alpha = 0.15f))

            // Subir estados de cuenta
            DropdownMenuItem(
                text = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector        = Icons.Filled.CloudUpload,
                            contentDescription = null,
                            tint               = Color(0xFF85B7EB),
                            modifier           = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text  = "Subir estados",
                            style = TextStyle(
                                fontFamily = FrostyFreshFontFamily,
                                fontSize   = 13.sp,
                                color      = DarkOnBackground
                            )
                        )
                    }
                },
                onClick = {
                    menuExpanded = false
                    onUploadEstados()
                }
            )

            HorizontalDivider(color = DarkOutline.copy(alpha = 0.1f))

            // Cerrar sesión
            DropdownMenuItem(
                text = {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector        = Icons.AutoMirrored.Filled.Logout,
                            contentDescription = null,
                            tint               = Color(0xFFFF4757),
                            modifier           = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text  = "Cerrar sesión",
                            style = TextStyle(
                                fontFamily = FrostyFreshFontFamily,
                                fontSize   = 13.sp,
                                color      = Color(0xFFFF4757)
                            )
                        )
                    }
                },
                onClick = {
                    menuExpanded = false
                    navController.navigate("login_route") {
                        popUpTo(0) { inclusive = true }
                    }
                }
            )
        }
    }
}

// ── Modal de subir estados de cuenta ─────────────────────
@Composable
fun UploadEstadosDialog(
    onDismiss: () -> Unit
) {
    var selectedFiles by remember { mutableStateOf<List<Uri>>(emptyList()) }
    var isUploading   by remember { mutableStateOf(false) }
    var uploadDone    by remember { mutableStateOf(false) }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents()
    ) { uris -> selectedFiles = uris }

    Dialog(
        onDismissRequest = onDismiss,
        properties       = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(DarkSurfaceVariant)
        ) {
            Column(modifier = Modifier.padding(24.dp)) {

                // Header
                Row(
                    modifier              = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment     = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFF0866FF).copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector        = Icons.Filled.CloudUpload,
                                contentDescription = null,
                                tint               = Color(0xFF85B7EB),
                                modifier           = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text  = "Estados de cuenta",
                                style = TextStyle(
                                    fontFamily = FrostyFreshFontFamily,
                                    fontSize   = 17.sp,
                                    fontWeight = FontWeight.Bold,
                                    color      = DarkOnBackground
                                )
                            )
                            Text(
                                text  = "Entrena tu IA financiera",
                                style = TextStyle(fontSize = 11.sp, color = DarkOnSurfaceVariant.copy(alpha = 0.6f))
                            )
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector        = Icons.Filled.Close,
                            contentDescription = "Cerrar",
                            tint               = DarkOnSurfaceVariant.copy(alpha = 0.5f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Zona de drop
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(DarkBackground.copy(alpha = 0.5f))
                        .border(
                            width = 1.dp,
                            brush = Brush.linearGradient(
                                listOf(
                                    Color(0xFF0866FF).copy(alpha = 0.4f),
                                    Color(0xFF85B7EB).copy(alpha = 0.4f)
                                )
                            ),
                            shape = RoundedCornerShape(16.dp)
                        )
                        .clickable { launcher.launch("*/*") }
                        .padding(28.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector        = Icons.Filled.Upload,
                            contentDescription = null,
                            tint               = Color(0xFF85B7EB),
                            modifier           = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text  = "Toca para seleccionar archivos",
                            style = TextStyle(
                                fontFamily = FrostyFreshFontFamily,
                                fontSize   = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color      = Color(0xFF85B7EB)
                            ),
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text  = "PDF, JPG, PNG",
                            style = TextStyle(
                                fontFamily = FrostyFreshFontFamily,
                                fontSize   = 11.sp,
                                color      = DarkOnSurfaceVariant.copy(alpha = 0.4f)
                            )
                        )
                    }
                }

                // Lista de archivos seleccionados
                AnimatedVisibility(
                    visible = selectedFiles.isNotEmpty(),
                    enter   = fadeIn() + expandVertically(),
                    exit    = fadeOut() + shrinkVertically()
                ) {
                    Column(
                        modifier              = Modifier.padding(top = 12.dp),
                        verticalArrangement   = Arrangement.spacedBy(6.dp)
                    ) {
                        selectedFiles.forEach { uri ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFF4CAF50).copy(alpha = 0.1f))
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector        = Icons.AutoMirrored.Filled.InsertDriveFile,
                                    contentDescription = null,
                                    tint               = Color(0xFF4CAF50),
                                    modifier           = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text     = uri.lastPathSegment ?: "Archivo",
                                    style    = TextStyle(
                                        fontFamily = FrostyFreshFontFamily,
                                        fontSize   = 12.sp,
                                        color      = Color(0xFF4CAF50)
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Icon(
                                    imageVector        = Icons.Filled.CheckCircle,
                                    contentDescription = null,
                                    tint               = Color(0xFF4CAF50),
                                    modifier           = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                // Botón subir
                Button(
                    onClick  = {
                        if (selectedFiles.isNotEmpty()) {
                            isUploading = true
                            // TODO: llamar a tu ViewModel para subir los archivos
                            // viewModel.uploadEstados(selectedFiles)
                            uploadDone = true
                            isUploading = false
                        }
                    },
                    enabled  = selectedFiles.isNotEmpty() && !isUploading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape    = RoundedCornerShape(14.dp),
                    colors   = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF0866FF),
                        disabledContainerColor = DarkPrimaryContainer
                    )
                ) {
                    if (isUploading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(20.dp),
                            color    = Color.White,
                            strokeWidth = 2.dp
                        )
                    } else {
                        Icon(
                            imageVector        = Icons.Filled.CloudUpload,
                            contentDescription = null,
                            modifier           = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text  = if (uploadDone) "¡Subido correctamente!" else "Subir ${selectedFiles.size} archivo(s)",
                            style = TextStyle(
                                fontFamily = FrostyFreshFontFamily,
                                fontSize   = 14.sp,
                                fontWeight = FontWeight.Bold,
                                color      = Color.White
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                Text(
                    text      = "Puedes hacer esto después desde tu perfil",
                    style     = TextStyle(
                        fontFamily = FrostyFreshFontFamily,
                        fontSize   = 11.sp,
                        color      = DarkOnSurfaceVariant.copy(alpha = 0.4f)
                    ),
                    textAlign = TextAlign.Center,
                    modifier  = Modifier.fillMaxWidth()
                )
            }
        }
    }
}

// ── DashboardView principal ───────────────────────────────
@Composable
fun DashboardView(
    navController: NavController,
    dashboardViewModel: DashboardViewModel = viewModel()
) {
    LaunchedEffect(Unit) { dashboardViewModel.loadDashboardData() }

    val data      = dashboardViewModel.dashboardData
    val isLoading = dashboardViewModel.isLoading
    val error     = dashboardViewModel.errorMessage
    var selectedTab       by remember { mutableIntStateOf(0) }
    var showUploadDialog  by remember { mutableStateOf(false) }

    if (showUploadDialog) {
        UploadEstadosDialog(onDismiss = { showUploadDialog = false })
    }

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

                    val allTransactions = (data.bankAccounts.flatMap { it.transactions } +
                            data.creditCards.flatMap { it.transactions })
                        .sortedByDescending { it.date ?: it.transactionDate ?: "" }

                    val byCategory = allTransactions
                        .filter { it.direction == "out" || it.direction == "expense" || it.direction == "charge" }
                        .groupBy { it.categoryLabel ?: it.category }
                        .mapValues { entry -> entry.value.sumOf { it.amount } }
                        .toList()
                        .sortedByDescending { it.second }

                    val recentTx = allTransactions.take(5)

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .padding(top = 28.dp)
                            .padding(horizontal = 20.dp)
                            .verticalScroll(rememberScrollState())
                    ) {

                        // ── Header: saludo + avatar ───────────
                        Row(
                            modifier          = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            // Saludo centrado que ocupa el espacio restante
                            Row(
                                modifier          = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Icon(
                                    imageVector        = greetingIcon,
                                    contentDescription = null,
                                    tint               = DarkPrimary,
                                    modifier           = Modifier.size(24.dp)
                                )
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text  = greeting,
                                    style = TextStyle(
                                        fontFamily = FrostyFreshFontFamily,
                                        fontSize   = 24.sp,
                                        fontWeight = FontWeight.Bold,
                                        color      = DarkOnBackground
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }

                            Spacer(modifier = Modifier.width(12.dp))

                            // Avatar con menú
                            UserAvatarMenu(
                                userName       = data.user.name ?: "Usuario",
                                navController  = navController,
                                onUploadEstados = { showUploadDialog = true }
                            )
                        }

                        Spacer(modifier = Modifier.height(6.dp))

                        Text(
                            text      = "Tu resumen financiero está listo",
                            modifier  = Modifier.fillMaxWidth(),
                            textAlign = TextAlign.Center,
                            style     = TextStyle(
                                fontSize = 14.sp,
                                color    = DarkOnSurfaceVariant.copy(alpha = 0.7f)
                            )
                        )

                        Spacer(modifier = Modifier.height(24.dp))

                        SaldoCard(
                            balance       = balance,
                            currency      = currency,
                            income        = income,
                            totalExpenses = totalExpenses,
                            net           = net
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        if (data.creditCards.isNotEmpty()) {
                            SectionTitle("mis tarjetas")
                            Spacer(modifier = Modifier.height(10.dp))
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(12.dp),
                                contentPadding        = PaddingValues(end = 4.dp)
                            ) {
                                items(data.creditCards) { card -> CreditCardItem(card) }
                            }
                            Spacer(modifier = Modifier.height(16.dp))
                        }

                        if (byCategory.isNotEmpty()) {
                            SectionTitle("Gastos por categoría")
                            Spacer(modifier = Modifier.height(10.dp))
                            GastosCategoryCard(byCategory = byCategory, totalExpenses = totalExpenses)
                            Spacer(modifier = Modifier.height(16.dp))
                        }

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

// ── SaldoCard ─────────────────────────────────────────────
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
                text  = "saldo disponible",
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
                    style = TextStyle(fontSize = 12.sp, color = netColor)
                )
            }

            Spacer(modifier = Modifier.height(20.dp))
            HorizontalDivider(color = DarkOutline.copy(alpha = 0.2f))
            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                MiniStatBox(
                    label    = "INGRESOS",
                    value    = "$${"%.0f".format(income)}",
                    icon     = Icons.AutoMirrored.Filled.TrendingUp,
                    color    = Color(0xFF4CAF50),
                    modifier = Modifier.weight(1f)
                )
                MiniStatBox(
                    label    = "GASTOS",
                    value    = "$${"%.0f".format(totalExpenses)}",
                    icon     = Icons.AutoMirrored.Filled.TrendingDown,
                    color    = Color(0xFFFF4757),
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text  = "Ingresos vs Gastos",
                style = TextStyle(fontSize = 11.sp, color = DarkOnSurfaceVariant)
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

// ── CreditCardItem ────────────────────────────────────────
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
                text = "tarjeta de crédito",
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
                text  = "saldo disponible",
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
                    text  = "límite: $${"%.0f".format(card.limit)}",
                    style = TextStyle(fontSize = 13.sp, color = DarkOnSurfaceVariant)
                )
                Text(
                    text  = "usado: $${"%.0f".format(card.balance)}",
                    style = TextStyle(fontSize = 13.sp, color = DarkOnSurfaceVariant)
                )
            }

            card.dueDate?.let {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text  = "vence: $it",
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
            Row(
                modifier          = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                DonutChart(slices = slices, modifier = Modifier.size(130.dp))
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
                                style    = TextStyle(fontSize = 11.sp, color = DarkOnSurfaceVariant),
                                modifier = Modifier.weight(1f),
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text  = "$pct%",
                                style = TextStyle(
                                    fontSize   = 11.sp,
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
                                            fontSize   = 13.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            color      = DarkOnBackground
                                        )
                                    )
                                    Text(
                                        text  = "${(pct * 100).toInt()}% del total",
                                        style = TextStyle(fontSize = 10.sp, color = DarkOnSurfaceVariant)
                                    )
                                }
                            }
                            Text(
                                text  = "$${"%.2f".format(amount)}",
                                style = TextStyle(
                                    fontFamily = FrostyFreshFontFamily,
                                    fontSize   = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color      = DarkOnBackground
                                )
                            )
                        }
                        Spacer(modifier = Modifier.height(6.dp))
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
fun RecentTransactionsCard(transactions: List<com.example.finly.data.Transaction>) {
    FinlyCard {
        Column(modifier = Modifier.padding(20.dp)) {
            transactions.forEach { tx ->
                val isIncome = tx.direction == "in" || tx.direction == "income"
                val amtColor = if (isIncome) Color(0xFF4CAF50) else Color(0xFFFF4757)
                val amtSign  = if (isIncome) "+" else "-"
                
                Row(
                    modifier          = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier         = Modifier
                            .size(40.dp)
                            .clip(RoundedCornerShape(12.dp))
                            .background(DarkPrimaryContainer),
                        contentAlignment = Alignment.Center
                    ) {
                        if (tx.categoryIcon != null && tx.categoryIcon.length <= 2) {
                            Text(tx.categoryIcon, fontSize = 20.sp)
                        } else {
                            Icon(
                                imageVector        = categoryIcon(tx.category),
                                contentDescription = null,
                                tint               = DarkPrimary,
                                modifier           = Modifier.size(20.dp)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(12.dp))

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text     = tx.merchant ?: tx.description,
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
                            text  = (tx.categoryLabel ?: tx.category).replaceFirstChar { it.uppercase() } + " · " + (tx.date?.take(10) ?: ""),
                            style = TextStyle(fontSize = 13.sp, color = DarkOnSurfaceVariant)
                        )
                    }

                    Text(
                        text  = tx.amountDisplay ?: "$amtSign$${"%.2f".format(tx.amount)}",
                        style = TextStyle(
                            fontFamily = FrostyFreshFontFamily,
                            fontSize   = 14.sp,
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
        targetValue   = 1f,
        animationSpec = tween(900, easing = EaseOutCubic),
        label         = "donut"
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
        FinlyNavItem("Principal",    Icons.Filled.Home,              "main_screen"),
        FinlyNavItem("Datos",        Icons.Filled.Storage,           "datos_route"),
        FinlyNavItem("Tarjetas",     Icons.Filled.CreditCard,        "tarjetasList_route"),
        FinlyNavItem("Chat AI",      Icons.AutoMirrored.Filled.Chat, "chatAI_route"),
        FinlyNavItem("Estadísticas", Icons.Filled.BarChart,          "stats_route"),
        FinlyNavItem("Calculadora",  Icons.Filled.Calculate,         "calculadora_route")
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