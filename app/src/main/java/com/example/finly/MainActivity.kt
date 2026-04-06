package com.example.finly

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.finly.ui.theme.FinlyTheme
import com.example.finly.views.ChatBoxView
import com.example.finly.views.DashboardView
import com.example.finly.views.EstadisticasView
import com.example.finly.views.LoginView
import com.example.finly.views.RegisterView
import com.example.finly.views.DatosView
import com.example.finly.views.GastosListView
import com.example.finly.views.GastosView
import com.example.finly.views.IngresosListView
import com.example.finly.views.IngresosView
import com.example.finly.views.RecordatoriosListView
import com.example.finly.views.RecordatoriosView
import com.example.finly.views.SuscripcionesListView
import com.example.finly.views.SuscripcionesView
import com.example.finly.views.TarjetasListView
import com.example.finly.views.TarjetasView



class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FinlyTheme {
                // Quitamos el Scaffold de aquí para que no estorbe con el de las pantallas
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
        composable("login_route") {
            LoginView(navController = navController)
        }

        composable("register_route") {
            RegisterView(navController = navController)
        }

        composable("main_screen") {
            DashboardView(navController = navController)
        }

        composable("chatAI_route") {
            ChatBoxView(navController = navController)
        }

        // Placeholders para evitar crash en rutas que aún no diseñas
        composable("gastos_route") {
            GastosView(navController = navController)
        }
        
        composable("stats_route") {
            EstadisticasView(navController = navController)
        }
        
        composable("datos_route") {
            DatosView(navController = navController)
        }

        composable("gastosList_route") {
            GastosListView(navController = navController)
        }

        composable("ingresos_route") {
            IngresosView(navController = navController)
        }

        composable("ingresosList_route") {
            IngresosListView(navController = navController)
        }

        composable("suscripciones_route") {
            SuscripcionesView(navController = navController)
        }

        composable("suscripcionesList_route") {
            SuscripcionesListView(navController = navController)
        }

        composable("recordatorios_route") {
            RecordatoriosView(navController = navController)
        }

        composable("recordatoriosList_route") {
            RecordatoriosListView(navController = navController)
        }

        composable("tarjetasList_route") {
            TarjetasListView(navController = navController)
        }

        composable("tarjetas_route") {
            TarjetasView(navController = navController)
        }
    }
}

@Composable
fun PlaceholderScreen(name: String, navController: NavController) {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = androidx.compose.ui.Alignment.Center) {
        Column(horizontalAlignment = androidx.compose.ui.Alignment.CenterHorizontally) {
            Text(text = name)
            androidx.compose.material3.Button(onClick = { navController.popBackStack() }) {
                Text("Volver")
            }
        }
    }
}
