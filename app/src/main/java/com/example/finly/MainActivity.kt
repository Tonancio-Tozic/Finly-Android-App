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
        
        // Rutas adicionales para evitar crashes
        composable("tarjetasList_route") { PlaceholderScreen("Mis Tarjetas", navController) }
        composable("gastos_route") { PlaceholderScreen("Gastos", navController) }
        composable("calculadora_route") { PlaceholderScreen("Calculadora", navController) }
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
