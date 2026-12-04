package com.example.finly

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.finly.ui.theme.FinlyTheme
import com.example.finly.views.*

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FinlyTheme {
                AppNavigation()
            }
        }
    }
}
@Preview
@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "login_route"
    ) {
        composable("login_route") { LoginView(navController = navController) }
        composable("register_route") { RegisterView(navController = navController) }
        composable("main_screen") { DashboardView(navController = navController) }
        composable("chatAI_route") { ChatBoxView(navController = navController) }
        composable("stats_route") { EstadisticasView(navController = navController) }
        composable("datos_route") { DatosView(navController = navController) }
        composable("movimientos_route") { MovimientosView(navController = navController) }
        composable("historial_estados_route") { HistorialEstadosView(navController = navController) }
        composable("all_transactions_route") { AllTransactionsView(navController = navController) }
        composable("bancosList_route") { BancosListView(navController = navController) }

        // Módulo de Gastos
        composable("gastos_route") { GastosView(navController = navController) }
        composable("gastosList_route") { GastosListView(navController = navController) }

        // Módulo de Ingresos
        composable("ingresos_route") { IngresosView(navController = navController) }
        composable("ingresosList_route") { IngresosListView(navController = navController) }

        // Módulo de Suscripciones
        composable("suscripciones_route") { SuscripcionesView(navController = navController) }
        composable("suscripcionesList_route") { SuscripcionesListView(navController = navController) }

        // Módulo de Recordatorios
        composable("recordatorios_route") { RecordatoriosView(navController = navController) }
        composable("recordatoriosList_route") { RecordatoriosListView(navController = navController) }

        // Módulo de Tarjetas
        composable("tarjetas_route") { TarjetasView(navController = navController) }
        composable("tarjetasList_route") { TarjetasListView(navController = navController) }
        
        composable("calculadora_route") {
            CalculadoraView(navController = navController)

        }
    }
}

@Composable
fun PlaceholderScreen(name: String, navController: NavController) {

    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(text = name)
            androidx.compose.material3.Button(onClick = { navController.popBackStack() }) {
                Text("Volver")
            }
        }
    }
}
