package com.example.finly.views

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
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
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.finly.components.AppOutlinedTextField
import com.example.finly.ui.theme.FinlyTheme
import com.example.finly.utils.validatorutil.isValidEmail
import com.example.finly.viewModels.RegisterViewModel

@Composable
fun RegisterView(
    navController: NavController,
    viewModel: RegisterViewModel = viewModel() // 1. Cambiado a RegisterViewModel
) {
    var name by rememberSaveable { mutableStateOf("") }
    var lastname by rememberSaveable { mutableStateOf("") }
    var emailUsuario by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var confirmPassword by rememberSaveable { mutableStateOf("") }
    var fechaNacimiento by rememberSaveable { mutableStateOf("") }
    var agent_ai by rememberSaveable { mutableStateOf("") }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }

    // 2. Observamos los estados del ViewModel
    val isLoading = viewModel.isLoading
    val errorMessage = viewModel.errorMessage
    val registerSuccess = viewModel.registerSuccess

    // 3. Reaccionamos al éxito del registro
    LaunchedEffect(registerSuccess) {
        if (registerSuccess) {
            navController.navigate("login_route") {
                popUpTo("register_route") { inclusive = true }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FinlyTheme.gradients.mainBackground)
            .padding(15.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        RegisterTitle()
        
        errorMessage?.let {
            Text(
                text = it,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.padding(vertical = 8.dp),
                textAlign = TextAlign.Center
            )
        }

        Spacer(modifier = Modifier.height(16.dp))

        RegisterFields(
            name = name,
            onNameChange = { name = it },
            lastname = lastname,
            onLastnameChange = { lastname = it },
            emailUsuario = emailUsuario,
            onEmailChange = { emailUsuario = it },
            password = password,
            onPasswordChange = { password = it },
            confirmPassword = confirmPassword,
            onConfirmPasswordChange = { confirmPassword = it },
            fechaNacimiento = fechaNacimiento,
            onfechaNacimientoChange = { fechaNacimiento = it },
            agent_ai = agent_ai,
            onAgent_aiChange = { agent_ai = it },
            passwordVisible = passwordVisible,
            onPasswordVisibilityChange = { passwordVisible = it },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(24.dp))

        RegisterButtonsSection(
            onRegisterClick = {
                // 4. Llamamos a la función correcta con todos los datos
                if (password == confirmPassword) {
                    viewModel.registrarse(
                        nombres = name,
                        apellidos = lastname,
                        correo = emailUsuario,
                        fecha_nacimiento = fechaNacimiento,
                        password = password,
                        agent_id = agent_ai
                    )
                } else {
                    // Validación local rápida
                    viewModel.errorMessage = "Las contraseñas no coinciden"
                }
            },
            onLoginClick = {
                navController.navigate("login_route")
            },
            isLoading = isLoading,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

// ... resto de las funciones (RegisterTitle, RegisterFields, RegisterButtonsSection) se mantienen igual
@Composable
fun RegisterTitle() {
    Text(
        text = "REGISTRARSE",
        fontSize = 28.sp,
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onBackground,
        textAlign = TextAlign.Center
    )
}

@Composable
fun RegisterFields(
    name: String,
    onNameChange: (String) -> Unit,
    lastname: String,
    onLastnameChange: (String) -> Unit,
    emailUsuario: String,
    onEmailChange: (String) -> Unit,
    password: String,
    onPasswordChange: (String) -> Unit,
    confirmPassword: String,
    onConfirmPasswordChange: (String) -> Unit,
    fechaNacimiento: String,
    onfechaNacimientoChange: (String) -> Unit,
    agent_ai: String,
    onAgent_aiChange: (String) -> Unit,
    passwordVisible: Boolean,
    onPasswordVisibilityChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier
) {
    var isEmailError by remember { mutableStateOf(false) }

    LaunchedEffect(emailUsuario) {
        isEmailError = emailUsuario.isNotBlank() && !emailUsuario.isValidEmail()
    }

    Column(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        AppOutlinedTextField(
            value = name,
            onValueChange = onNameChange,
            label = "Nombre(s)",
            modifier = Modifier.fillMaxWidth()
        )

        AppOutlinedTextField(
            value = lastname,
            onValueChange = onLastnameChange,
            label = "Apellidos",
            modifier = Modifier.fillMaxWidth()
        )

        AppOutlinedTextField(
            value = emailUsuario,
            onValueChange = onEmailChange,
            label = "Correo electrónico",
            isError = isEmailError,
            errorMessage = if (isEmailError) "Email inválido" else null,
            modifier = Modifier.fillMaxWidth()
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            AppOutlinedTextField(
                value = fechaNacimiento,
                onValueChange = onfechaNacimientoChange,
                label = "Fecha de Nacimiento",
                modifier = Modifier.weight(1f),
            )
            AppOutlinedTextField(
                value = agent_ai,
                onValueChange = onAgent_aiChange,
                label = "Agent AI",
                modifier = Modifier.weight(2f),
            )
        }

        AppOutlinedTextField(
            value = password,
            onValueChange = onPasswordChange,
            label = "Contraseña",
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                val image = if (passwordVisible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility
                Icon(
                    imageVector = image,
                    contentDescription = null,
                    modifier = Modifier.clickable { onPasswordVisibilityChange(!passwordVisible) }
                )
            },
            modifier = Modifier.fillMaxWidth()
        )

        AppOutlinedTextField(
            value = confirmPassword,
            onValueChange = onConfirmPasswordChange,
            label = "Confirmar contraseña",
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun RegisterButtonsSection(
    onRegisterClick: () -> Unit,
    onLoginClick: () -> Unit,
    isLoading: Boolean,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Button(
            onClick = onRegisterClick,
            colors = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
            ),
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            enabled = !isLoading
        ) {
            Text(if (isLoading) "PROCESANDO..." else "REGISTRARSE")
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "¿Ya tienes una cuenta? INICIA SESIÓN AQUÍ",
            style = TextStyle(color = MaterialTheme.colorScheme.onBackground),
            modifier = Modifier.clickable(onClick = onLoginClick),
            textAlign = TextAlign.Center
        )
    }
}
