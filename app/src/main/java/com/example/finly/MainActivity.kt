package com.example.finly

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.finly.ui.theme.FinlyTheme
import com.example.finly.views.ChatBoxView
import com.example.finly.views.LoginView
import com.example.finly.views.RegisterView
import com.example.finly.views.DashboardView

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FinlyTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Box(modifier = Modifier.padding(innerPadding)) {
                        AppNavigation()
                    }
                }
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

        composable("dashboard_route") {
            DashboardView(navController = navController)
        }

        composable("main_screen") {
            // Placeholder
            Box(modifier = Modifier.fillMaxSize()) {
                androidx.compose.material3.Text("Pantalla Principal")
            }
        }
    }
}
