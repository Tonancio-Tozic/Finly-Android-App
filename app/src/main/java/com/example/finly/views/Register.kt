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
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.finly.components.AppOutlinedTextField
import com.example.finly.ui.theme.FinlyTheme
import com.example.finly.utils.FrostyFreshFontFamily
import com.example.finly.utils.validatorutil.isValidEmail

@Composable
fun RegisterView(navController: NavController) {
    var name by rememberSaveable { mutableStateOf("") }
    var emailUsuario by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var confirmPassword by rememberSaveable { mutableStateOf("") }
    var edad by rememberSaveable { mutableStateOf("") }
    var ingresoMensual by rememberSaveable { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FinlyTheme.gradients.mainBackground)
            .padding(15.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        RegisterTitle()
        Spacer(modifier = Modifier.height(24.dp))

        RegisterFields(
            name = name,
            onNameChange = { name = it },
            emailUsuario = emailUsuario,
            onEmailChange = { emailUsuario = it },
            password = password,
            onPasswordChange = { password = it },
            confirmPassword = confirmPassword,
            onConfirmPasswordChange = { confirmPassword = it },
            edad = edad,
            // AQUÍ MANEJAMOS EL LÍMITE: Solo números y máximo 3 caracteres
            onEdadChange = { newValue ->
                if (newValue.all { it.isDigit() } && newValue.length <= 2) {
                    edad = newValue
                }
            },
            ingresoMensual = ingresoMensual,
            onIngresoChange = { if (it.all { char -> char.isDigit() }) ingresoMensual = it },
            passwordVisible = passwordVisible,
            onPasswordVisibilityChange = { passwordVisible = it },
            modifier = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(24.dp))

        RegisterButtonsSection(
            onRegisterClick = {
                navController.navigate("login_route")
            },
            onLoginClick = {
                navController.navigate("login_route")
            },
            isLoading = isLoading,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun RegisterTitle() {
    Text(
        text = "REGISTRARSE",
        fontSize = 28.sp,
        style = MaterialTheme.typography.titleLarge,
        color = MaterialTheme.colorScheme.onBackground,
        fontFamily = FrostyFreshFontFamily,
        textAlign = TextAlign.Center
    )
}

@Composable
fun RegisterFields(
    name: String,
    onNameChange: (String) -> Unit,
    emailUsuario: String,
    onEmailChange: (String) -> Unit,
    password: String,
    onPasswordChange: (String) -> Unit,
    confirmPassword: String,
    onConfirmPasswordChange: (String) -> Unit,
    edad: String,
    onEdadChange: (String) -> Unit,
    ingresoMensual: String,
    onIngresoChange: (String) -> Unit,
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
            label = "Nombre completo",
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
                value = edad,
                onValueChange = onEdadChange, // Pasamos la función limpia
                label = "Edad",
                modifier = Modifier.weight(1f),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
            )
            AppOutlinedTextField(
                value = ingresoMensual,
                onValueChange = onIngresoChange,
                label = "Ingreso mensual",
                modifier = Modifier.weight(2f),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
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
            fontFamily = FrostyFreshFontFamily,
            style = TextStyle(color = MaterialTheme.colorScheme.onBackground),
            modifier = Modifier.clickable(onClick = onLoginClick),
            textAlign = TextAlign.Center
        )
    }
}
