package com.example.finly.views

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.finly.ui.theme.*
import com.example.finly.utils.FrostyFreshFontFamily

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalculadoraView(navController: NavController) {

    val fuente = FrostyFreshFontFamily
    var selectedTab by remember { mutableStateOf(5) }

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        text = "Calculadora",
                        fontFamily = fuente,
                        fontSize = 22.sp,
                        color = DarkOnBackground
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            imageVector = Icons.Filled.ArrowBack,
                            contentDescription = "Atrás",
                            tint = DarkOnBackground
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
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // ── Card 1: Intereses por pago parcial ───────────
            InteresesPagoParcialCard()

            Spacer(modifier = Modifier.height(16.dp))

            // ── Card 2: ¿Conviene esta tarjeta? ──────────────
            PenalizacionTarjetaCard()

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

// ─────────────────────────────────────────────────────────
// CARD 1: Intereses por pago parcial
// ─────────────────────────────────────────────────────────
@Composable
fun InteresesPagoParcialCard() {
    val fuente = FrostyFreshFontFamily

    var pagoSinIntereses  by remember { mutableStateOf("") }
    var pagoRealizado     by remember { mutableStateOf("") }
    var tasaMensual       by remember { mutableStateOf("") }
    var resultado         by remember { mutableStateOf<ResultadoIntereses?>(null) }

    FinlyCard {
        Column(modifier = Modifier.padding(20.dp)) {

            // Header
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.CreditCard,
                    contentDescription = null,
                    tint = DarkPrimary,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        text = "Intereses por pago parcial",
                        style = TextStyle(
                            fontFamily = fuente,
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkOnBackground
                        )
                    )
                    Text(
                        text = "¿Cuánto pagarás por no cubrir tu deuda?",
                        style = TextStyle(
                            fontFamily = fuente,
                            fontSize = 11.sp,
                            color = DarkOnSurfaceVariant
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            CalcTextField(
                value = pagoSinIntereses,
                onValueChange = { pagoSinIntereses = it },
                label = "Pago para no generar intereses ($)",
                placeholder = "Ej. 3890.87"
            )

            Spacer(modifier = Modifier.height(12.dp))

            CalcTextField(
                value = pagoRealizado,
                onValueChange = { pagoRealizado = it },
                label = "Lo que puedes pagar ($)",
                placeholder = "Ej. 987.00"
            )

            Spacer(modifier = Modifier.height(12.dp))

            CalcTextField(
                value = tasaMensual,
                onValueChange = { tasaMensual = it },
                label = "Tasa de interés mensual (%)",
                placeholder = "Ej. 6.5"
            )

            Spacer(modifier = Modifier.height(20.dp))

            CalcButton(texto = "CALCULAR INTERESES") {
                val pSinInt = pagoSinIntereses.toDoubleOrNull() ?: 0.0
                val pReal   = pagoRealizado.toDoubleOrNull()    ?: 0.0
                val tasa    = tasaMensual.toDoubleOrNull()       ?: 0.0

                if (pSinInt > 0 && pReal >= 0 && tasa > 0 && pReal < pSinInt) {
                    val saldoNoPagado = pSinInt - pReal
                    val intereses     = saldoNoPagado * (tasa / 100)
                    val nuevoSaldo    = pSinInt + intereses
                    resultado = ResultadoIntereses(
                        saldoNoPagado = saldoNoPagado,
                        intereses     = intereses,
                        nuevoSaldo    = nuevoSaldo
                    )
                }
            }

            // Resultado
            resultado?.let { r ->
                Spacer(modifier = Modifier.height(20.dp))
                HorizontalDivider(color = DarkOutline.copy(alpha = 0.2f))
                Spacer(modifier = Modifier.height(16.dp))

                // Alerta visual
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFFFF4757).copy(alpha = 0.15f))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Filled.Warning,
                        contentDescription = null,
                        tint = Color(0xFFFF4757),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Pagarás intereses este mes",
                        style = TextStyle(
                            fontFamily = fuente,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color(0xFFFF4757)
                        )
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                ResultRow("Saldo no cubierto",  "$${"%.2f".format(r.saldoNoPagado)}", DarkOnSurfaceVariant)
                Spacer(modifier = Modifier.height(10.dp))
                ResultRow("Intereses generados", "$${"%.2f".format(r.intereses)}",    Color(0xFFFF4757))
                Spacer(modifier = Modifier.height(10.dp))
                ResultRow("Nuevo saldo total",   "$${"%.2f".format(r.nuevoSaldo)}",   DarkOnBackground)

                Spacer(modifier = Modifier.height(16.dp))

                // Barra visual
                val ratio = (r.saldoNoPagado / r.nuevoSaldo).toFloat().coerceIn(0f, 1f)
                Text(
                    fontFamily = fuente,
                    text = "Deuda original vs Intereses",
                    style = TextStyle(fontSize = 11.sp, color = DarkOnSurfaceVariant)
                )
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp))
                ) {
                    Box(
                        modifier = Modifier
                            .weight(ratio)
                            .fillMaxHeight()
                            .background(DarkSecondary)
                    )
                    Box(
                        modifier = Modifier
                            .weight(1f - ratio)
                            .fillMaxHeight()
                            .background(Color(0xFFFF4757))
                    )
                }
                Spacer(modifier = Modifier.height(6.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    LegendItem("Deuda", DarkSecondary)
                    LegendItem("Intereses", Color(0xFFFF4757))
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────
// CARD 2: ¿Conviene esta tarjeta?
// ─────────────────────────────────────────────────────────
@Composable
fun PenalizacionTarjetaCard() {

    val fuente = FrostyFreshFontFamily

    var cat               by remember { mutableStateOf("") }
    var anualidad         by remember { mutableStateOf("") }
    var tasaMensual       by remember { mutableStateOf("") }
    var comisionApertura  by remember { mutableStateOf("") }
    var montoUsar         by remember { mutableStateOf("") }
    var resultado         by remember { mutableStateOf<ResultadoConveniencia?>(null) }

    FinlyCard {
        Column(modifier = Modifier.padding(20.dp)) {

            // Header
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Filled.CreditCard,
                    contentDescription = null,
                    tint = DarkSecondary,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Column {
                    Text(
                        fontFamily = fuente,
                        text = "¿Conviene esta tarjeta?",
                        style = TextStyle(
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = DarkOnBackground
                        )
                    )
                    Text(
                        text = "Analiza el costo real antes de adquirirla",
                        fontFamily = fuente,
                        style = TextStyle(
                            fontSize = 11.sp,
                            color = DarkOnSurfaceVariant
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            CalcTextField(
                value = cat,
                onValueChange = { cat = it },
                label = "CAT (%)",
                placeholder = "Ej. 89.0"
            )
            Spacer(modifier = Modifier.height(12.dp))

            CalcTextField(
                value = tasaMensual,
                onValueChange = { tasaMensual = it },
                label = "Tasa de interés mensual (%)",
                placeholder = "Ej. 6.5"
            )
            Spacer(modifier = Modifier.height(12.dp))

            CalcTextField(
                value = anualidad,
                onValueChange = { anualidad = it },
                label = "Anualidad ($)",
                placeholder = "Ej. 1200"
            )
            Spacer(modifier = Modifier.height(12.dp))

            CalcTextField(
                value = comisionApertura,
                onValueChange = { comisionApertura = it },
                label = "Comisión por apertura ($)",
                placeholder = "Ej. 500"
            )
            Spacer(modifier = Modifier.height(12.dp))

            CalcTextField(
                value = montoUsar,
                onValueChange = { montoUsar = it },
                label = "Monto que planeas usar ($)",
                placeholder = "Ej. 10000"
            )

            Spacer(modifier = Modifier.height(20.dp))

            CalcButton(texto = "ANALIZAR TARJETA") {
                val catVal      = cat.toDoubleOrNull()              ?: 0.0
                val tasaVal     = tasaMensual.toDoubleOrNull()      ?: 0.0
                val anualVal    = anualidad.toDoubleOrNull()        ?: 0.0
                val comisionVal = comisionApertura.toDoubleOrNull() ?: 0.0
                val montoVal    = montoUsar.toDoubleOrNull()        ?: 0.0

                if (montoVal > 0 && tasaVal > 0) {
                    val interesesAnuales  = montoVal * (tasaVal / 100) * 12
                    val costoTotalAnual   = interesesAnuales + anualVal + comisionVal
                    val costoEfectivo     = (costoTotalAnual / montoVal) * 100
                    val conviene          = catVal < 50 && costoEfectivo < 40

                    resultado = ResultadoConveniencia(
                        interesesAnuales = interesesAnuales,
                        costoTotalAnual  = costoTotalAnual,
                        costoEfectivo    = costoEfectivo,
                        conviene         = conviene
                    )
                }
            }

            // Resultado
            resultado?.let { r ->
                Spacer(modifier = Modifier.height(20.dp))
                HorizontalDivider(color = DarkOutline.copy(alpha = 0.2f))
                Spacer(modifier = Modifier.height(16.dp))

                // Veredicto
                val veredictoColor = if (r.conviene) Color(0xFF4CAF50) else Color(0xFFFF4757)
                val veredictoTexto = if (r.conviene) "✓ Podría convenirte" else "✗ Cuidado, es costosa"

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(veredictoColor.copy(alpha = 0.15f))
                        .padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Text(
                        fontFamily = fuente,
                        text = veredictoTexto,
                        style = TextStyle(
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            color = veredictoColor
                        ),
                        textAlign = TextAlign.Center
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                ResultRow("Intereses anuales estimados", "$${"%.2f".format(r.interesesAnuales)}", Color(0xFFFF4757))
                Spacer(modifier = Modifier.height(10.dp))
                ResultRow("Costo total anual",           "$${"%.2f".format(r.costoTotalAnual)}",  DarkOnBackground)
                Spacer(modifier = Modifier.height(10.dp))
                ResultRow("Costo efectivo anual",        "${"%.1f".format(r.costoEfectivo)}%",    DarkPrimary)
            }
        }
    }
}

// ── Componentes reutilizables ─────────────────────────────
@Composable
fun CalcTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    placeholder: String
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(label, fontSize = 12.sp) },
        placeholder = {
            Text(
                placeholder,
                style = TextStyle(
                    color = DarkOnSurfaceVariant.copy(alpha = 0.4f),
                    fontSize = 12.sp
                )
            )
        },
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor   = DarkPrimaryContainer,
            unfocusedContainerColor = DarkPrimaryContainer,
            focusedTextColor        = DarkOnBackground,
            unfocusedTextColor      = DarkOnBackground,
            focusedLabelColor       = DarkPrimary,
            unfocusedLabelColor     = DarkOnSurfaceVariant,
            focusedBorderColor      = DarkPrimary,
            unfocusedBorderColor    = DarkOutline.copy(alpha = 0.4f),
            cursorColor             = DarkPrimary
        )
    )
}

@Composable
fun CalcButton(texto: String, onClick: () -> Unit) {
    Button(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = DarkSecondary,
            contentColor   = DarkOnBackground
        )
    ) {
        val fuente = FrostyFreshFontFamily
        Text(
            text = texto,
            fontFamily = fuente,
            fontSize = 13.sp
        )
    }
}

@Composable
fun ResultRow(label: String, valor: String, color: Color) {
    val fuente = FrostyFreshFontFamily
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            fontFamily = fuente,
            text = label,
            style = TextStyle(fontSize = 13.sp, color = DarkOnSurfaceVariant),
            modifier = Modifier.weight(1f)
        )
        Text(
            fontFamily = fuente,
            text = valor,
            style = TextStyle(
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                color = color
            )
        )
    }
}

@Composable
fun LegendItem(label: String, color: Color) {
    val fuente = FrostyFreshFontFamily
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(color)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            fontFamily = fuente,
            text = label,
            style = TextStyle(fontSize = 10.sp, color = DarkOnSurfaceVariant)
        )
    }
}

// ── Modelos de datos ──────────────────────────────────────
data class ResultadoIntereses(
    val saldoNoPagado : Double,
    val intereses     : Double,
    val nuevoSaldo    : Double
)

data class ResultadoConveniencia(
    val interesesAnuales : Double,
    val costoTotalAnual  : Double,
    val costoEfectivo    : Double,
    val conviene         : Boolean
)