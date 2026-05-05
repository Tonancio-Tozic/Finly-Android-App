package com.example.finly.views

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.finly.ui.theme.*
import com.example.finly.utils.FrostyFreshFontFamily

// ── Modelos ───────────────────────────────────────────────
data class ResultadoIntereses(
    val saldoNoPagado  : Double,
    val intereses      : Double,
    val nuevoSaldo     : Double,
    val pagoMinimo     : Double,
    val mesesParaPagar : Int
)

data class DatosTarjeta(
    val nombre          : String = "",
    val cat             : String = "",
    val tasaMensual     : String = "",
    val anualidad       : String = "",
    val comision        : String = "",
    val pagoMinimoPct   : String = "",
    val periodoGracia   : String = "",
    val msiDisponibles  : String = "",
    val penalizacion    : String = "",
    val limiteCredito   : String = ""
)

data class ResultadoTarjeta(
    val nombre           : String,
    val interesesAnuales : Double,
    val costoTotalAnual  : Double,
    val costoEfectivo    : Double,
    val pagoMinimoMonto  : Double,
    val mesesParaLiquidar: Int,
    val conviene         : Boolean,
    val score            : Int
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CalculadoraView(navController: NavController) {

    // Tabs
    var tabSeleccionado by remember { mutableIntStateOf(0) }
    var selectedTab     by remember { mutableIntStateOf(5) }

    val tabs = listOf("Intereses", "Analizar", "Comparar")

    Scaffold(
        containerColor = Color.Transparent,
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text       = "Calculadora",
                            fontFamily = OneSliceFontFamily,
                            fontSize   = 22.sp,
                            color      = DarkOnBackground
                        )
                        Text(
                            text       = "Herramientas para tu tarjeta",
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
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(FinlyTheme.gradients.mainBackground)
                .padding(innerPadding)
        ) {
            // ── Tabs ──────────────────────────────────────
            Row(
                modifier = Modifier
                    .padding(horizontal = 20.dp, vertical = 12.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(DarkPrimaryContainer)
                    .padding(4.dp)
            ) {
                tabs.forEachIndexed { index, label ->
                    val selected = tabSeleccionado == index
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .background(
                                if (selected)
                                    Brush.horizontalGradient(listOf(Color(0xFF0866FF), Color(0xFF85B7EB)))
                                else
                                    Brush.horizontalGradient(listOf(Color.Transparent, Color.Transparent))
                            )
                            .clickable { tabSeleccionado = index },
                        contentAlignment = Alignment.Center
                    ) {
                        TextButton(
                            onClick = { tabSeleccionado = index },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text       = label,
                                fontFamily = FrostyFreshFontFamily,
                                fontSize   = 15.sp,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Normal,
                                color      = if (selected) Color.White else DarkOnSurfaceVariant
                            )
                        }
                    }
                }
            }

            // ── Contenido por tab ─────────────────────────
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 20.dp)
                    .verticalScroll(rememberScrollState())
            ) {
                when (tabSeleccionado) {
                    0 -> TabIntereses()
                    1 -> TabAnalizarTarjeta()
                    2 -> TabCompararTarjetas()
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

// ─────────────────────────────────────────────────────────
// TAB 1: Intereses por pago parcial
// ─────────────────────────────────────────────────────────
@Composable
fun TabIntereses() {
    val focusManager = androidx.compose.ui.platform.LocalFocusManager.current
    var pagoSinIntereses by remember { mutableStateOf("") }
    var pagoRealizado    by remember { mutableStateOf("") }
    var tasaMensual      by remember { mutableStateOf("") }
    var resultado        by remember { mutableStateOf<ResultadoIntereses?>(null) }

    Spacer(modifier = Modifier.height(10.dp))

    // Header card
    CalcSectionHeader(
        icon       = Icons.Filled.CreditCard,
        iconColor  = Color(0xFF0866FF),
        titulo     = "Intereses por pago parcial",
        subtitulo  = "Calcula cuánto pagarás por no cubrir tu saldo"
    )

    Spacer(modifier = Modifier.height(20.dp))

    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        CalcField(
            value         = pagoSinIntereses,
            onValueChange = { pagoSinIntereses = it },
            label         = "Pago para no generar intereses",
            prefix        = "$",
            placeholder   = "Ej. 5000"
        )
        CalcField(
            value         = pagoRealizado,
            onValueChange = { pagoRealizado = it },
            label         = "Lo que puedes pagar ahora",
            prefix        = "$",
            placeholder   = "Ej. 1000"
        )
        CalcField(
            value         = tasaMensual,
            onValueChange = { tasaMensual = it },
            label         = "Tasa de interés mensual %",
            placeholder   = "Ej. 6.4"
        )
        Spacer(modifier = Modifier.height(8.dp))

        CalcButton("Calcular intereses", Icons.Filled.Calculate) {
            focusManager.clearFocus()
            val pSinInt = pagoSinIntereses.toDoubleOrNull() ?: 0.0
            val pReal   = pagoRealizado.toDoubleOrNull()    ?: 0.0
            val tasa    = tasaMensual.toDoubleOrNull()       ?: 0.0
            if (pSinInt > 0 && pReal >= 0 && tasa > 0 && pReal < pSinInt) {
                val saldoNoPagado = pSinInt - pReal
                val intereses     = saldoNoPagado * (tasa / 100)
                val nuevoSaldo    = saldoNoPagado + intereses
                // Pago mínimo = 10% del saldo o $200, lo que sea mayor
                val pagoMinimo    = maxOf(nuevoSaldo * 0.10, 200.0)
                // Meses para liquidar pagando mínimo
                val meses = calcularMesesParaLiquidar(nuevoSaldo, tasa / 100, pagoMinimo)
                resultado = ResultadoIntereses(saldoNoPagado, intereses, nuevoSaldo, pagoMinimo, meses)
            }
        }
    }

    // Resultado
    AnimatedVisibility(
        visible = resultado != null,
        enter   = fadeIn() + expandVertically()
    ) {
        resultado?.let { r ->
            Spacer(modifier = Modifier.height(16.dp))

            // Alerta
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFFFF4757).copy(alpha = 0.12f))
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.Warning, null, tint = Color(0xFFFF4757), modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text       = "Pagarás intereses este mes",
                    fontFamily = FrostyFreshFontFamily,
                    fontSize   = 15.sp,
                    fontWeight = FontWeight.Bold,
                    color      = Color(0xFFFF4757)
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            CalcCardContainer {
                ResultadoRow("Saldo no cubierto",   "$${"%.2f".format(r.saldoNoPagado)}", DarkOnBackground)
                CalcDivider()
                ResultadoRow("Intereses generados", "$${"%.2f".format(r.intereses)}",     Color(0xFFFF4757))
                CalcDivider()
                ResultadoRow(
                    label    = "Nuevo saldo a pagar",
                    valor    = "$${"%.2f".format(r.nuevoSaldo)}",
                    color    = DarkOnBackground,
                    grande   = true
                )
                CalcDivider()
                ResultadoRow("Pago mínimo sugerido", "$${"%.2f".format(r.pagoMinimo)}", Color(0xFFFFB347))
                CalcDivider()
                ResultadoRow(
                    label = "Meses para liquidar (pago mínimo)",
                    valor = "${r.mesesParaPagar} meses",
                    color = if (r.mesesParaPagar > 12) Color(0xFFFF4757) else Color(0xFF4CAF50)
                )

                Spacer(modifier = Modifier.height(14.dp))

                // Barra deuda vs intereses
                Text(
                    text       = "Composición del saldo",
                    fontFamily = FrostyFreshFontFamily,
                    fontSize   = 14.sp,
                    color      = DarkOnSurfaceVariant
                )
                Spacer(modifier = Modifier.height(6.dp))
                val ratio = (r.saldoNoPagado / r.nuevoSaldo).toFloat().coerceIn(0f, 1f)
                BarraBicolor(ratio, Color(0xFF0866FF), Color(0xFFFF4757))
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier              = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    LegendaDot("Deuda original", Color(0xFF0866FF))
                    LegendaDot("Intereses",      Color(0xFFFF4757))
                }
            }
        }
    }
}

// ─────────────────────────────────────────────────────────
// TAB 2: Analizar tarjeta
// ─────────────────────────────────────────────────────────
@Composable
fun TabAnalizarTarjeta() {
    val focusManager = androidx.compose.ui.platform.LocalFocusManager.current
    var datos     by remember { mutableStateOf(DatosTarjeta()) }
    var resultado by remember { mutableStateOf<ResultadoTarjeta?>(null) }
    var montoUsar by remember { mutableStateOf("") }

    Spacer(modifier = Modifier.height(10.dp))

    CalcSectionHeader(
        icon      = Icons.Filled.Analytics,
        iconColor = Color(0xFF85B7EB),
        titulo    = "¿Conviene esta tarjeta?",
        subtitulo = "Analiza el costo real antes de adquirirla"
    )

    Spacer(modifier = Modifier.height(20.dp))

    // Agrupamos los campos de forma más estética y compacta
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        
        CalcField(
            value         = montoUsar,
            onValueChange = { montoUsar = it },
            label         = "Monto que planeas usar",
            prefix        = "$",
            placeholder   = "Ej. 10000"
        )

        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text       = "Costos y tasas",
            fontFamily = FrostyFreshFontFamily,
            fontSize   = 14.sp,
            fontWeight = FontWeight.Bold,
            color      = Color(0xFF85B7EB).copy(alpha = 0.8f),
            modifier   = Modifier.padding(horizontal = 4.dp)
        )

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            CalcField(
                value         = datos.cat,
                onValueChange = { datos = datos.copy(cat = it) },
                label         = "CAT %",
                placeholder   = "89",
                modifier      = Modifier.weight(1f)
            )
            CalcField(
                value         = datos.tasaMensual,
                onValueChange = { datos = datos.copy(tasaMensual = it) },
                label         = "Tasa mensual %",
                placeholder   = "6.5",
                modifier      = Modifier.weight(1f)
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            CalcField(
                value         = datos.anualidad,
                onValueChange = { datos = datos.copy(anualidad = it) },
                label         = "Anualidad $",
                placeholder   = "1200",
                modifier      = Modifier.weight(1f)
            )
            CalcField(
                value         = datos.comision,
                onValueChange = { datos = datos.copy(comision = it) },
                label         = "Comisión apertura $",
                placeholder   = "500",
                modifier      = Modifier.weight(1f)
            )
        }

        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text       = "Condiciones de pago",
            fontFamily = FrostyFreshFontFamily,
            fontSize   = 14.sp,
            fontWeight = FontWeight.Bold,
            color      = Color(0xFF85B7EB).copy(alpha = 0.8f),
            modifier   = Modifier.padding(horizontal = 4.dp)
        )

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            CalcField(
                value         = datos.pagoMinimoPct,
                onValueChange = { datos = datos.copy(pagoMinimoPct = it) },
                label         = "Pago mínimo %",
                placeholder   = "10",
                modifier      = Modifier.weight(1f)
            )
            CalcField(
                value         = datos.periodoGracia,
                onValueChange = { datos = datos.copy(periodoGracia = it) },
                label         = "Periodo gracia (días)",
                placeholder   = "20",
                modifier      = Modifier.weight(1f)
            )
        }

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            CalcField(
                value         = datos.msiDisponibles,
                onValueChange = { datos = datos.copy(msiDisponibles = it) },
                label         = "MSI (meses)",
                placeholder   = "12",
                modifier      = Modifier.weight(1f)
            )
            CalcField(
                value         = datos.penalizacion,
                onValueChange = { datos = datos.copy(penalizacion = it) },
                label         = "Penalización $",
                placeholder   = "300",
                modifier      = Modifier.weight(1f)
            )
        }

        CalcField(
            value         = datos.limiteCredito,
            onValueChange = { datos = datos.copy(limiteCredito = it) },
            label         = "Límite de crédito $",
            placeholder   = "50000"
        )

        Spacer(modifier = Modifier.height(12.dp))

        CalcButton("Analizar tarjeta", Icons.Filled.Search) {
            focusManager.clearFocus()
            val monto      = montoUsar.toDoubleOrNull()          ?: 0.0
            val tasa       = datos.tasaMensual.toDoubleOrNull()  ?: 0.0
            val catVal     = datos.cat.toDoubleOrNull()          ?: 0.0
            val anualVal   = datos.anualidad.toDoubleOrNull()    ?: 0.0
            val comisionVal= datos.comision.toDoubleOrNull()     ?: 0.0
            val pagoMinPct = datos.pagoMinimoPct.toDoubleOrNull()?: 10.0
            val limiteVal  = datos.limiteCredito.toDoubleOrNull()?: monto

            if (monto > 0 && tasa > 0) {
                val interesesAnuales   = monto * (tasa / 100) * 12
                val costoTotalAnual    = interesesAnuales + anualVal + comisionVal
                val costoEfectivo      = (costoTotalAnual / monto) * 100
                val pagoMinimoMonto    = maxOf(monto * (pagoMinPct / 100), 200.0)
                val mesesParaLiquidar  = calcularMesesParaLiquidar(monto, tasa / 100, pagoMinimoMonto)
                val utilizacion        = if (limiteVal > 0) (monto / limiteVal) * 100 else 0.0

                val score = maxOf(0, (100
                        - (catVal / 2).toInt()
                        - (costoEfectivo / 3).toInt()
                        - (utilizacion / 5).toInt()).coerceIn(0, 100))

                resultado = ResultadoTarjeta(
                    nombre            = datos.nombre.ifBlank { "Tarjeta analizada" },
                    interesesAnuales  = interesesAnuales,
                    costoTotalAnual   = costoTotalAnual,
                    costoEfectivo     = costoEfectivo,
                    pagoMinimoMonto   = pagoMinimoMonto,
                    mesesParaLiquidar = mesesParaLiquidar,
                    conviene          = score >= 50,
                    score             = score
                )
            }
        }
    }

    // Resultado
    AnimatedVisibility(
        visible = resultado != null,
        enter   = fadeIn() + expandVertically()
    ) {
        resultado?.let { r ->
            Spacer(modifier = Modifier.height(16.dp))
            ResultadoTarjetaCard(r)
        }
    }
}

// ─────────────────────────────────────────────────────────
// TAB 3: Comparar tarjetas
// ─────────────────────────────────────────────────────────
@Composable
fun TabCompararTarjetas() {
    val focusManager = androidx.compose.ui.platform.LocalFocusManager.current
    var tarjeta1    by remember { mutableStateOf(DatosTarjeta(nombre = "Tarjeta A")) }
    var tarjeta2    by remember { mutableStateOf(DatosTarjeta(nombre = "Tarjeta B")) }
    var montoUsar   by remember { mutableStateOf("") }
    var resultado1  by remember { mutableStateOf<ResultadoTarjeta?>(null) }
    var resultado2  by remember { mutableStateOf<ResultadoTarjeta?>(null) }

    Spacer(modifier = Modifier.height(10.dp))

    CalcSectionHeader(
        icon      = Icons.AutoMirrored.Filled.CompareArrows,
        iconColor = Color(0xFF4CAF50),
        titulo    = "Comparar tarjetas",
        subtitulo = "Decide cuál tarjeta te conviene más"
    )

    Spacer(modifier = Modifier.height(20.dp))

    CalcField(montoUsar, { montoUsar = it }, "Monto a usar en ambas tarjetas", prefix = "$", placeholder = "Ej. 10000")

    Spacer(modifier = Modifier.height(16.dp))

    // Tarjetas en columnas
    Row(
        modifier              = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        listOf(
            Triple(tarjeta1, { t: DatosTarjeta -> tarjeta1 = t }, Color(0xFF0866FF)),
            Triple(tarjeta2, { t: DatosTarjeta -> tarjeta2 = t }, Color(0xFF85B7EB))
        ).forEach { (datos, onUpdate, color) ->
            Column(modifier = Modifier.weight(1f)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp))
                        .background(color)
                        .padding(vertical = 10.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text       = datos.nombre,
                        fontFamily = FrostyFreshFontFamily,
                        fontSize   = 13.sp,
                        fontWeight = FontWeight.Bold,
                        color      = Color.White
                    )
                }
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(bottomStart = 16.dp, bottomEnd = 16.dp))
                        .background(DarkPrimaryContainer.copy(alpha = 0.5f))
                        .padding(12.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        MiniCalcField(datos.cat,          { onUpdate(datos.copy(cat = it)) },          "CAT %")
                        MiniCalcField(datos.tasaMensual,  { onUpdate(datos.copy(tasaMensual = it)) },  "Tasa %")
                        MiniCalcField(datos.anualidad,    { onUpdate(datos.copy(anualidad = it)) },    "Anualidad $")
                        MiniCalcField(datos.comision,     { onUpdate(datos.copy(comision = it)) },     "Comisión $")
                        MiniCalcField(datos.pagoMinimoPct,{ onUpdate(datos.copy(pagoMinimoPct = it)) },"Pago mín %")
                        MiniCalcField(datos.penalizacion, { onUpdate(datos.copy(penalizacion = it)) }, "Penaliz. $")
                    }
                }
            }
        }
    }

    Spacer(modifier = Modifier.height(20.dp))

    CalcButton("Comparar tarjetas", Icons.AutoMirrored.Filled.CompareArrows) {
        focusManager.clearFocus()
        val monto = montoUsar.toDoubleOrNull() ?: 0.0
        listOf(tarjeta1 to { r: ResultadoTarjeta -> resultado1 = r },
            tarjeta2 to { r: ResultadoTarjeta -> resultado2 = r }
        ).forEach { (datos, setResult) ->
            val tasa        = datos.tasaMensual.toDoubleOrNull()  ?: 0.0
            val catVal      = datos.cat.toDoubleOrNull()          ?: 0.0
            val anualVal    = datos.anualidad.toDoubleOrNull()    ?: 0.0
            val comisionVal = datos.comision.toDoubleOrNull()     ?: 0.0
            val pagoMinPct  = datos.pagoMinimoPct.toDoubleOrNull()?: 10.0
            if (monto > 0 && tasa > 0) {
                val interesesAnuales  = monto * (tasa / 100) * 12
                val costoTotalAnual   = interesesAnuales + anualVal + comisionVal
                val costoEfectivo     = (costoTotalAnual / monto) * 100
                val pagoMinimoMonto   = maxOf(monto * (pagoMinPct / 100), 200.0)
                val meses             = calcularMesesParaLiquidar(monto, tasa / 100, pagoMinimoMonto)
                val score             = maxOf(0, (100 - (catVal / 2).toInt() - (costoEfectivo / 3).toInt()).coerceIn(0, 100))
                setResult(ResultadoTarjeta(datos.nombre, interesesAnuales, costoTotalAnual, costoEfectivo, pagoMinimoMonto, meses, score >= 50, score))
            }
        }
    }

    // Comparación lado a lado
    AnimatedVisibility(
        visible = resultado1 != null && resultado2 != null,
        enter   = fadeIn() + expandVertically()
    ) {
        val r1 = resultado1
        val r2 = resultado2
        if (r1 != null && r2 != null) {
            Spacer(modifier = Modifier.height(16.dp))
            ComparacionCard(r1, r2)
        }
    }
}

// ── Resultado tarjeta card ────────────────────────────────
@Composable
fun ResultadoTarjetaCard(r: ResultadoTarjeta) {
    val veredictoColor = if (r.conviene) Color(0xFF4CAF50) else Color(0xFFFF4757)
    val veredictoTexto = if (r.conviene) "✅ Podría convenirte" else "❌ Cuidado, es costosa"
    val scoreColor     = when {
        r.score >= 70 -> Color(0xFF4CAF50)
        r.score >= 40 -> Color(0xFFFFB347)
        else          -> Color(0xFFFF4757)
    }

    CalcCardContainer {
        // Score circular
        Row(
            modifier          = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier         = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(scoreColor.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text       = r.score.toString(),
                        fontFamily = FrostyFreshFontFamily,
                        fontSize   = 26.sp,
                        fontWeight = FontWeight.Bold,
                        color      = scoreColor
                    )
                    Text(
                        text       = "Score",
                        fontFamily = FrostyFreshFontFamily,
                        fontSize   = 12.sp,
                        color      = scoreColor.copy(alpha = 0.7f)
                    )
                }
            }

            Spacer(modifier = Modifier.width(14.dp))

            Column {
                Text(
                    text       = veredictoTexto,
                    fontFamily = FrostyFreshFontFamily,
                    fontSize   = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color      = veredictoColor
                )
                Text(
                    text       = "Basado en CAT, costo efectivo y condiciones",
                    fontFamily = FrostyFreshFontFamily,
                    fontSize   = 13.sp,
                    color      = DarkOnSurfaceVariant.copy(alpha = 0.7f)
                )
            }
        }

        CalcDivider()

        ResultadoRow("Intereses anuales estimados", "$${"%.2f".format(r.interesesAnuales)}", Color(0xFFFF4757))
        CalcDivider()
        ResultadoRow("Costo total anual",           "$${"%.2f".format(r.costoTotalAnual)}",  DarkOnBackground)
        CalcDivider()
        ResultadoRow("Costo efectivo anual",        "${"%.1f".format(r.costoEfectivo)}%",    Color(0xFF85B7EB))
        CalcDivider()
        ResultadoRow("Pago mínimo mensual",         "$${"%.2f".format(r.pagoMinimoMonto)}",  Color(0xFFFFB347))
        CalcDivider()
        ResultadoRow(
            label = "Meses para liquidar (pago mínimo)",
            valor = "${r.mesesParaLiquidar} meses",
            color = if (r.mesesParaLiquidar > 24) Color(0xFFFF4757) else Color(0xFF4CAF50)
        )
    }
}

// ── Comparación lado a lado ───────────────────────────────
@Composable
fun ComparacionCard(r1: ResultadoTarjeta, r2: ResultadoTarjeta) {
    val ganadora = if (r1.score >= r2.score) r1 else r2

    // Banner ganadora
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp))
            .background(
                Brush.horizontalGradient(listOf(Color(0xFF0866FF), Color(0xFF85B7EB)))
            )
            .padding(14.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text       = "🏆 ${ganadora.nombre} es la mejor opción",
            fontFamily = FrostyFreshFontFamily,
            fontSize   = 16.sp,
            fontWeight = FontWeight.Bold,
            color      = Color.White,
            textAlign  = TextAlign.Center
        )
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 20.dp, bottomEnd = 20.dp))
            .background(DarkPrimaryContainer.copy(alpha = 0.6f))
            .padding(16.dp)
    ) {
        Column {
            // Headers
            Row(modifier = Modifier.fillMaxWidth()) {
                Text("", modifier = Modifier.weight(1.4f))
                Text(
                    r1.nombre,
                    modifier   = Modifier.weight(1f),
                    textAlign  = TextAlign.Center,
                    fontFamily = FrostyFreshFontFamily,
                    fontSize   = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color      = Color(0xFF0866FF)
                )
                Text(
                    r2.nombre,
                    modifier   = Modifier.weight(1f),
                    textAlign  = TextAlign.Center,
                    fontFamily = FrostyFreshFontFamily,
                    fontSize   = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color      = Color(0xFF85B7EB)
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Filas comparativas
            listOf(
                Triple("Score",         "${r1.score}",                            "${r2.score}"),
                Triple("Costo anual",   "$${"%.0f".format(r1.costoTotalAnual)}", "$${"%.0f".format(r2.costoTotalAnual)}"),
                Triple("Costo ef.",     "${"%.1f".format(r1.costoEfectivo)}%",   "${"%.1f".format(r2.costoEfectivo)}%"),
                Triple("Pago mínimo",   "$${"%.0f".format(r1.pagoMinimoMonto)}", "$${"%.0f".format(r2.pagoMinimoMonto)}"),
                Triple("Meses liquida", "${r1.mesesParaLiquidar}",               "${r2.mesesParaLiquidar}")
            ).forEach { (label, v1, v2) ->
                Row(
                    modifier          = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        label,
                        modifier   = Modifier.weight(1.4f),
                        fontFamily = FrostyFreshFontFamily,
                        fontSize   = 13.sp,
                        color      = DarkOnSurfaceVariant
                    )
                    Text(
                        v1,
                        modifier   = Modifier.weight(1f),
                        textAlign  = TextAlign.Center,
                        fontFamily = FrostyFreshFontFamily,
                        fontSize   = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color      = if (r1.score >= r2.score) Color(0xFF4CAF50) else Color.White
                    )
                    Text(
                        v2,
                        modifier   = Modifier.weight(1f),
                        textAlign  = TextAlign.Center,
                        fontFamily = FrostyFreshFontFamily,
                        fontSize   = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color      = if (r2.score >= r1.score) Color(0xFF4CAF50) else Color.White
                    )
                }
                HorizontalDivider(color = DarkOutline.copy(alpha = 0.1f))
            }
        }
    }
}

// ── Componentes reutilizables ─────────────────────────────
@Composable
fun CalcSectionHeader(
    icon: ImageVector,
    iconColor: Color,
    titulo: String,
    subtitulo: String
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier         = Modifier
                .size(46.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(iconColor.copy(alpha = 0.15f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(icon, null, tint = iconColor, modifier = Modifier.size(24.dp))
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column {
            Text(
                text       = titulo,
                fontFamily = FrostyFreshFontFamily,
                fontSize   = 19.sp,
                fontWeight = FontWeight.Bold,
                color      = DarkOnBackground
            )
            Text(
                text       = subtitulo,
                fontFamily = FrostyFreshFontFamily,
                fontSize   = 14.sp,
                color      = DarkOnSurfaceVariant.copy(alpha = 0.8f)
            )
        }
    }
}

@Composable
fun CalcCardContainer(content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier  = Modifier.fillMaxWidth(),
        shape     = RoundedCornerShape(20.dp),
        colors    = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
        ),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp), content = content)
    }
}

@Composable
fun CalcSubtitle(text: String) {
    Text(
        text       = text,
        fontFamily = FrostyFreshFontFamily,
        fontSize   = 14.sp,
        fontWeight = FontWeight.Bold,
        color      = Color(0xFF85B7EB).copy(alpha = 0.8f),
        modifier   = Modifier.padding(horizontal = 4.dp)
    )
}

@Composable
fun CalcField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    prefix: String = "",
    suffix: String = "",
    placeholder: String = ""
) {
    OutlinedTextField(
        value         = value,
        onValueChange = onValueChange,
        label         = { Text(label, fontFamily = FrostyFreshFontFamily, fontSize = 14.sp) },
        placeholder   = {
            Text(placeholder, fontFamily = FrostyFreshFontFamily,
                fontSize = 14.sp, color = DarkOnSurfaceVariant.copy(alpha = 0.4f))
        },
        leadingIcon   = if (prefix.isNotEmpty()) ({
            Text(prefix, fontFamily = FrostyFreshFontFamily,
                fontSize = 15.sp, color = DarkOnSurfaceVariant, fontWeight = FontWeight.Bold)
        }) else null,
        trailingIcon  = if (suffix.isNotEmpty()) ({
            Text(suffix, fontFamily = FrostyFreshFontFamily,
                fontSize = 14.sp, color = DarkOnSurfaceVariant)
        }) else null,
        modifier      = modifier.fillMaxWidth().height(62.dp),
        shape         = RoundedCornerShape(12.dp),
        singleLine    = true,
        textStyle     = androidx.compose.ui.text.TextStyle(
            fontSize   = 16.sp,
            fontFamily = FrostyFreshFontFamily,
            color      = DarkOnBackground
        ),
        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
            keyboardType = KeyboardType.Decimal
        ),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor   = DarkPrimaryContainer.copy(alpha = 0.5f),
            unfocusedContainerColor = DarkPrimaryContainer.copy(alpha = 0.4f),
            focusedTextColor        = DarkOnBackground,
            unfocusedTextColor      = DarkOnBackground,
            focusedLabelColor       = Color(0xFF85B7EB),
            unfocusedLabelColor     = DarkOnSurfaceVariant.copy(alpha = 0.6f),
            focusedBorderColor      = Color(0xFF0866FF),
            unfocusedBorderColor    = DarkOutline.copy(alpha = 0.2f),
            cursorColor             = Color(0xFF85B7EB)
        )
    )
}

@Composable
fun MiniCalcField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String
) {
    OutlinedTextField(
        value           = value,
        onValueChange   = onValueChange,
        label           = { Text(label, fontSize = 13.sp, fontFamily = FrostyFreshFontFamily) },
        modifier        = Modifier.fillMaxWidth(),
        shape           = RoundedCornerShape(10.dp),
        singleLine      = true,
        textStyle       = androidx.compose.ui.text.TextStyle(
            fontSize   = 15.sp,
            fontFamily = FrostyFreshFontFamily,
            color      = DarkOnBackground
        ),
        keyboardOptions = androidx.compose.foundation.text.KeyboardOptions(
            keyboardType = KeyboardType.Decimal
        ),
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor   = DarkBackground.copy(alpha = 0.5f),
            unfocusedContainerColor = DarkBackground.copy(alpha = 0.4f),
            focusedTextColor        = DarkOnBackground,
            unfocusedTextColor      = DarkOnBackground,
            focusedLabelColor       = Color(0xFF85B7EB),
            unfocusedLabelColor     = DarkOnSurfaceVariant.copy(alpha = 0.7f),
            focusedBorderColor      = Color(0xFF0866FF),
            unfocusedBorderColor    = DarkOutline.copy(alpha = 0.2f),
            cursorColor             = Color(0xFF85B7EB)
        )
    )
}

@Composable
fun CalcButton(texto: String, icon: ImageVector, onClick: () -> Unit) {
    Button(
        onClick  = onClick,
        modifier = Modifier.fillMaxWidth().height(52.dp),
        shape    = RoundedCornerShape(14.dp),
        colors   = ButtonDefaults.buttonColors(containerColor = Color.Transparent),
        contentPadding = PaddingValues(0.dp)
    ) {
        Box(
            modifier         = Modifier
                .fillMaxSize()
                .background(
                    Brush.horizontalGradient(listOf(Color(0xFF0866FF), Color(0xFF85B7EB)))
                ),
            contentAlignment = Alignment.Center
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(icon, null, tint = Color.White, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text       = texto,
                    fontFamily = FrostyFreshFontFamily,
                    fontSize   = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color      = Color.White
                )
            }
        }
    }
}

@Composable
fun ResultadoRow(
    label: String,
    valor: String,
    color: Color,
    grande: Boolean = false
) {
    Row(
        modifier              = Modifier.fillMaxWidth().padding(vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment     = Alignment.CenterVertically
    ) {
        Text(
            text       = label,
            fontFamily = FrostyFreshFontFamily,
            fontSize   = if (grande) 16.sp else 15.sp,
            color      = if (grande) DarkOnBackground else DarkOnSurfaceVariant,
            fontWeight = if (grande) FontWeight.Bold else FontWeight.Normal,
            modifier   = Modifier.weight(1f)
        )
        Text(
            text       = valor,
            fontFamily = FrostyFreshFontFamily,
            fontSize   = if (grande) 22.sp else 17.sp,
            fontWeight = FontWeight.Bold,
            color      = color
        )
    }
}

@Composable
fun CalcDivider() {
    HorizontalDivider(
        modifier = Modifier.padding(vertical = 2.dp),
        color    = DarkOutline.copy(alpha = 0.15f)
    )
}

@Composable
fun BarraBicolor(ratio: Float, color1: Color, color2: Color) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(10.dp)
            .clip(RoundedCornerShape(5.dp))
    ) {
        Box(modifier = Modifier.weight(ratio).fillMaxHeight().background(color1))
        Box(modifier = Modifier.weight(1f - ratio).fillMaxHeight().background(color2))
    }
}

@Composable
fun LegendaDot(label: String, color: Color) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(8.dp)
                .clip(RoundedCornerShape(2.dp))
                .background(color)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(
            text       = label,
            fontFamily = FrostyFreshFontFamily,
            fontSize   = 12.sp,
            color      = DarkOnSurfaceVariant
        )
    }
}

// ── Lógica ────────────────────────────────────────────────
fun calcularMesesParaLiquidar(saldo: Double, tasaMensual: Double, pagoMensual: Double): Int {
    if (pagoMensual <= saldo * tasaMensual) return 999
    var s = saldo
    var meses = 0
    while (s > 0.01 && meses < 600) {
        s = s * (1 + tasaMensual) - pagoMensual
        meses++
    }
    return meses
}