package com.example.finly.views

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.finly.components.AppOutlinedTextField
import com.example.finly.ui.theme.AmazDooMFontFamily
import com.example.finly.ui.theme.FinlyTheme
import com.example.finly.ui.theme.OneSliceFontFamily
import com.example.finly.utils.FrostyFreshFontFamily
import com.example.finly.utils.validatorutil.isValidEmail

@Composable
fun LoginView(navController: NavController) {
    var emailUsuario by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }

    var errorMessage by remember { mutableStateOf<String?>(null) }
    var isLoading by remember { mutableStateOf(false) }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FinlyTheme.gradients.mainBackground)
            .padding(15.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Empujamos todo un poco hacia abajo para que no pegue arriba
        Spacer(modifier = Modifier.height(80.dp))
        
        LoginHeader()
        Spacer(modifier = Modifier.height(70.dp))
        LoginTitle("INICIAR SESION")
        Spacer(modifier = Modifier.height(16.dp))

        errorMessage?.let {
            Text(
                text = it,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(top = 8.dp)
            )
        }
        Spacer(modifier = Modifier.height(16.dp))

        LoginFormFields(
            emailUsuario = emailUsuario,
            onEmailChange = { emailUsuario = it },
            password = password,
            onPasswordChange = { password = it },
            passwordVisible = passwordVisible,
            onPasswordVisibilityChange = { passwordVisible = it },
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(modifier = Modifier.height(16.dp))

        LoginButtonsSection(
            onLoginClick = {
                // Navegamos a la ruta correcta definida en MainActivity
                try {
                    navController.navigate("main_screen") {
                        // Limpiamos el stack para que no se pueda volver al login con el botón atrás
                        popUpTo("login_route") { inclusive = true }
                    }
                } catch (e: Exception) {
                    println("Error de navegación: ${e.message}")
                }
            },
            onForgotPasswordClick = {
                // TODO: Recuperar contraseña
            },
            isLoading = isLoading,
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.weight(1f))

        BottomLogin(
            onRegisterClick = {
                try {
                    navController.navigate("register_route")
                } catch (e: Exception) {
                    println("Error de navegación: ${e.message}")
                }
            }
        )
    }
}

@Composable
fun LoginHeader(modifier: Modifier = Modifier) {
    Text(
        text = "FINLY APP",
        modifier = modifier.padding(2.dp),
        fontSize = 70.sp,
        fontFamily = FrostyFreshFontFamily,
        style = TextStyle(color = MaterialTheme.colorScheme.onBackground)
    )
}

@Composable
fun LoginTitle(title: String, modifier: Modifier = Modifier) {
    Text(
        text = title,
        modifier = modifier.padding(2.dp),
        fontSize = 35.sp,
        fontFamily = FrostyFreshFontFamily,
        style = TextStyle(color = MaterialTheme.colorScheme.onBackground)
    )
}

@Composable
fun LoginFormFields(
    emailUsuario: String,
    onEmailChange: (String) -> Unit,
    password: String,
    onPasswordChange: (String) -> Unit,
    passwordVisible: Boolean,
    onPasswordVisibilityChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    var isEmailError by remember { mutableStateOf(false) }
    var emailErrorMessage by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(emailUsuario) {
        if (emailUsuario.isNotBlank() && !emailUsuario.isValidEmail()) {
            isEmailError = true
            emailErrorMessage = "Formato de correo inválido."
        } else {
            isEmailError = false
            emailErrorMessage = null
        }
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(25.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        AppOutlinedTextField(
            value = emailUsuario,
            onValueChange = onEmailChange,
            singleLine = true,
            isError = isEmailError,
            errorMessage = emailErrorMessage,
            label = "Escribe tu correo aqui...",
            modifier = Modifier.fillMaxWidth()
        )

        AppOutlinedTextField(
            value = password,
            onValueChange = onPasswordChange,
            singleLine = true,
            label = "Escribe tu contraseña aquí...",
            modifier = Modifier.fillMaxWidth(),
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                val image = if (passwordVisible)
                    Icons.Filled.VisibilityOff
                else Icons.Filled.Visibility

                Icon(
                    imageVector = image,
                    contentDescription = if (passwordVisible) "Ocultar" else "Mostrar",
                    modifier = Modifier.clickable {
                        onPasswordVisibilityChange(!passwordVisible)
                    }
                )
            }
        )
    }
}

@Composable
fun LoginButtonsSection(
    onLoginClick: () -> Unit,
    onForgotPasswordClick: () -> Unit,
    isLoading: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Button(
            onClick = onLoginClick,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            ),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            enabled = !isLoading
        ) {
            Text(if (isLoading) "CARGANDO..." else "INICIAR SESION")
        }

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            fontFamily = FrostyFreshFontFamily,
            text = "¿Olvidaste tu contraseña?",
            style = TextStyle(color = MaterialTheme.colorScheme.onBackground),
            modifier = Modifier.clickable(
                onClick = onForgotPasswordClick,
                enabled = !isLoading
            ),
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun BottomLogin(onRegisterClick: () -> Unit) {
    Text(
        fontFamily = FrostyFreshFontFamily,
        text = "¿No tienes una cuenta? REGISTRATE",
        style = TextStyle(color = MaterialTheme.colorScheme.onBackground),
        modifier = Modifier
            .padding(bottom = 20.dp)
            .clickable(onClick = onRegisterClick),
        textAlign = TextAlign.Center
    )
}
