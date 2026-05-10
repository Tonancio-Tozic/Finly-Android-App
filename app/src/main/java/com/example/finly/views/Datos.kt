package com.example.finly.views

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.finly.ui.theme.*
import com.example.finly.utils.FrostyFreshFontFamily

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DatosView(navController: NavController) {
    var selectedTab by remember { mutableIntStateOf(1) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text       = "tus datos",
                            fontFamily = OneSliceFontFamily,
                            fontSize   = 22.sp,
                            color      = DarkOnBackground
                        )
                        Text(
                            text       = "centro de gestión financiera",
                            fontFamily = FrostyFreshFontFamily,
                            fontSize   = 14.sp,
                            color      = DarkOnSurfaceVariant.copy(alpha = 0.8f)
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = DarkOnBackground)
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
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(FinlyTheme.gradients.mainBackground)
                .padding(innerPadding)
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            // ── Sección: Registro de movimientos ──────────
            DatosSectionHeader("registro de movimientos")
            Spacer(modifier = Modifier.height(12.dp))

            // Movimientos
            DatosCardPremium(
                titulo      = "movimientos",
                descripcion = "registra ingresos, gastos o sube estados",
                icon        = Icons.AutoMirrored.Filled.ReceiptLong,
                iconColor   = Color(0xFF4CAF50),
                onClick     = { navController.navigate("movimientos_route") }
            )

            Spacer(modifier = Modifier.height(28.dp))

            // ── Sección: Administración ───────────────────
            DatosSectionHeader("administración")
            Spacer(modifier = Modifier.height(12.dp))

            // Suscripciones
            DatosCardPremium(
                titulo      = "suscripciones",
                descripcion = "administra tus pagos recurrentes",
                icon        = Icons.Filled.Subscriptions,
                iconColor   = Color(0xFFFF4757),
                onClick     = { navController.navigate("suscripcionesList_route") }
            )

            Spacer(modifier = Modifier.height(16.dp))

            // Recordatorios
            DatosCardPremium(
                titulo      = "recordatorios",
                descripcion = "alertas de pago y metas de ahorro",
                icon        = Icons.Filled.NotificationsActive,
                iconColor   = Color(0xFFFFB347),
                onClick     = { navController.navigate("recordatoriosList_route") }
            )

            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
fun DatosSectionHeader(text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(4.dp, 16.dp)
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
            fontSize   = 14.sp,
            fontWeight = FontWeight.Bold,
            color      = DarkPrimary
        )
    }
}

@Composable
fun DatosBannerPremium() {
    Row(
        modifier          = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text       = "centro de control",
                fontFamily = FrostyFreshFontFamily,
                fontSize   = 12.sp,
                fontWeight = FontWeight.Bold,
                color      = DarkPrimary.copy(alpha = 0.9f),
                letterSpacing = 1.2.sp
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text       = "registra y controla\ntus finanzas",
                fontFamily = FrostyFreshFontFamily,
                fontSize   = 26.sp,
                fontWeight = FontWeight.Bold,
                color      = DarkOnBackground,
                lineHeight = 32.sp
            )
        }
        
        Box(
            modifier = Modifier
                .size(60.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(DarkPrimary.copy(alpha = 0.1f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Filled.AccountBalanceWallet,
                contentDescription = null,
                tint = DarkPrimary,
                modifier = Modifier.size(30.dp)
            )
        }
    }
}

// BannerBadge ya no es necesario si quitamos los chips del banner para máxima limpieza
// pero lo mantengo por si lo usas en otro lado o lo quitamos después.

@Composable
fun BannerBadge(text: String) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .background(Color.White.copy(alpha = 0.15f))
            .padding(horizontal = 10.dp, vertical = 4.dp)
    ) {
        Text(
            text       = text,
            fontFamily = FrostyFreshFontFamily,
            fontSize   = 11.sp,
            color      = Color.White,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
fun DatosCardPremium(
    titulo: String,
    descripcion: String,
    icon: ImageVector,
    iconColor: Color,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(24.dp),
        color = DarkSurfaceVariant.copy(alpha = 0.35f),
        border = androidx.compose.foundation.BorderStroke(1.dp, DarkOutline.copy(alpha = 0.1f))
    ) {
        Row(
            modifier = Modifier
                .padding(20.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(iconColor.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconColor,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = titulo,
                    fontFamily = FrostyFreshFontFamily,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkOnBackground
                )
                Text(
                    text = descripcion,
                    fontFamily = FrostyFreshFontFamily,
                    fontSize = 13.sp,
                    color = DarkOnSurfaceVariant.copy(alpha = 0.7f),
                    lineHeight = 18.sp
                )
            }
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = DarkOnSurfaceVariant.copy(alpha = 0.3f),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}
