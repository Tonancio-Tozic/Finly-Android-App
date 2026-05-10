package com.example.finly.views

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CreditCard
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.finly.ui.theme.*
import com.example.finly.utils.FrostyFreshFontFamily
import com.example.finly.viewModels.DashboardViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TarjetasListView(
    navController: NavController,
    viewModel: DashboardViewModel = viewModel()
) {
    LaunchedEffect(Unit) { viewModel.loadDashboardData() }

    val bankAccounts = viewModel.dashboardData?.bankAccounts ?: emptyList()
    val creditCards  = viewModel.dashboardData?.creditCards ?: emptyList()
    val isLoading    = viewModel.isLoading
    val error        = viewModel.errorMessage
    
    var selectedTab by remember { mutableIntStateOf(2) }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text       = "mis tarjetas",
                            fontFamily = OneSliceFontFamily,
                            fontSize   = 22.sp,
                            color      = DarkOnBackground
                        )
                        Text(
                            text       = "Cuentas y plásticos registrados",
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
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(FinlyTheme.gradients.mainBackground)
                .padding(innerPadding)
        ) {
            if (isLoading) {
                CircularProgressIndicator(modifier = Modifier.align(Alignment.Center), color = DarkPrimary)
            } else if (error != null) {
                Text(text = error, color = MaterialTheme.colorScheme.error, modifier = Modifier.align(Alignment.Center).padding(20.dp))
            } else if (bankAccounts.isEmpty() && creditCards.isEmpty()) {
                Text("No hay tarjetas registradas", modifier = Modifier.align(Alignment.Center), color = DarkOnSurfaceVariant)
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(20.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    items(bankAccounts) { account ->
                        TarjetaItem(
                            titular = viewModel.dashboardData?.user?.name ?: "Titular",
                            banco = account.name,
                            numero = "**** ****", // Oculto por seguridad
                            tipo = "Débito",
                            balance = account.balance,
                            currency = account.currency
                        )
                    }
                    items(creditCards) { card ->
                        TarjetaItem(
                            titular = viewModel.dashboardData?.user?.name ?: "Titular",
                            banco = card.name,
                            numero = "**** ****",
                            tipo = "Crédito",
                            balance = card.balance,
                            currency = "MXN"
                        )
                    }
                    
                    item { Spacer(modifier = Modifier.height(80.dp)) }
                }
            }

            // Botón flotante para agregar
            Button(
                onClick = { navController.navigate("tarjetas_route") },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(24.dp),
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(containerColor = DarkPrimary)
            ) {
                Icon(Icons.Default.Add, null)
                Spacer(modifier = Modifier.width(8.dp))
                Text("AGREGAR", fontWeight = FontWeight.Bold)
            }
        }
    }
}

@Composable
fun TarjetaItem(
    titular: String,
    banco: String,
    numero: String,
    tipo: String,
    balance: Double,
    currency: String
) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        color = DarkSurfaceVariant.copy(alpha = 0.35f),
        border = androidx.compose.foundation.BorderStroke(1.dp, DarkOutline.copy(alpha = 0.1f))
    ) {
        Column(modifier = Modifier.padding(20.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = banco,
                        fontFamily = FrostyFreshFontFamily,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        color = DarkOnBackground
                    )
                    Text(
                        text = tipo,
                        fontFamily = FrostyFreshFontFamily,
                        fontSize = 12.sp,
                        color = DarkPrimary
                    )
                }
                Icon(Icons.Default.CreditCard, null, tint = DarkPrimary, modifier = Modifier.size(32.dp))
            }
            
            Spacer(modifier = Modifier.height(20.dp))
            
            Text(
                text = numero,
                fontFamily = FrostyFreshFontFamily,
                fontSize = 20.sp,
                letterSpacing = 2.sp,
                color = DarkOnBackground
            )
            
            Spacer(modifier = Modifier.height(12.dp))
            
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column {
                    Text("Titular", fontSize = 10.sp, color = DarkOnSurfaceVariant)
                    Text(titular, fontFamily = FrostyFreshFontFamily, fontSize = 14.sp, color = DarkOnBackground)
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text("Saldo", fontSize = 10.sp, color = DarkOnSurfaceVariant)
                    Text("$${"%.2f".format(balance)} $currency", fontFamily = OneSliceFontFamily, fontSize = 20.sp, color = DarkOnBackground)
                }
            }
        }
    }
}
