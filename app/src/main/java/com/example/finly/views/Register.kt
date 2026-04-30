package com.example.finly.views

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.ExperimentalAnimationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.finly.components.AppOutlinedTextField
import com.example.finly.components.FinlyCard
import com.example.finly.ui.theme.FinlyTheme
import com.example.finly.utils.validatorutil.isValidEmail
import com.example.finly.viewModels.RegisterViewModel

@OptIn(ExperimentalAnimationApi::class, ExperimentalMaterial3Api::class)
@Composable
fun RegisterView(
    navController: NavController,
    viewModel: RegisterViewModel = viewModel()
) {
    // --- ESTADOS PASO 1 (USUARIO) ---
    var name by rememberSaveable { mutableStateOf("") }
    var lastname by rememberSaveable { mutableStateOf("") }
    var emailUsuario by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var confirmPassword by rememberSaveable { mutableStateOf("") }
    
    // --- ESTADOS PASO 2 (AI) ---
    var agent_ai by rememberSaveable { mutableStateOf("Serio") }
    
    // --- ESTADOS PASO 3 (ARCHIVOS) ---
    var subirEstadosCuenta by rememberSaveable { mutableStateOf(false) }
    var selectedFilesUris by remember { mutableStateOf<List<Uri>>(emptyList()) }

    // Control de UI
    var currentStep by rememberSaveable { mutableIntStateOf(1) }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }
    var isEmailError by remember { mutableStateOf(false) }

    val isLoading = viewModel.isLoading
    val errorMessage = viewModel.errorMessage
    val registerSuccess = viewModel.registerSuccess

    LaunchedEffect(registerSuccess) {
        if (registerSuccess) {
            navController.navigate("login_route") {
                popUpTo("register_route") { inclusive = true }
            }
        }
    }

    LaunchedEffect(emailUsuario) {
        isEmailError = emailUsuario.isNotBlank() && !emailUsuario.isValidEmail()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(FinlyTheme.gradients.mainBackground)
            .padding(20.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(40.dp))
        StepIndicator(currentStep = currentStep)
        Spacer(modifier = Modifier.height(30.dp))
        RegisterTitle(step = currentStep)

        errorMessage?.let {
            Text(text = it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(8.dp))
        }

        Spacer(modifier = Modifier.height(20.dp))

        Box(modifier = Modifier.weight(1f)) {
            when (currentStep) {
                1 -> StepOneFields(
                    name, { name = it },
                    lastname, { lastname = it },
                    emailUsuario, { emailUsuario = it },
                    isEmailError,
                    password, { password = it },
                    confirmPassword, { confirmPassword = it },
                    passwordVisible, { passwordVisible = it }
                )
                2 -> StepTwoSelection(agent_ai) { agent_ai = it }
                3 -> StepThreeUploadStatements(
                    active = subirEstadosCuenta,
                    onActiveChange = { subirEstadosCuenta = it },
                    files = selectedFilesUris,
                    onFilesSelected = { selectedFilesUris = it }
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            if (currentStep > 1) {
                OutlinedButton(
                    onClick = { currentStep-- },
                    modifier = Modifier.weight(1f),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Default.ArrowBack, null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Atrás")
                }
                Spacer(modifier = Modifier.width(12.dp))
            }

            Button(
                onClick = {
                    if (currentStep < 3) {
                        if (currentStep == 1 && (password != confirmPassword || emailUsuario.isBlank() || isEmailError)) {
                            viewModel.errorMessage = "Valida tus datos primero"
                        } else {
                            viewModel.errorMessage = null
                            currentStep++
                        }
                    } else {
                        // CORRECCIÓN: Ahora pasamos selectedFilesUris al ViewModel
                        viewModel.registrarse(
                            nombres = name,
                            apellidos = lastname,
                            correo = emailUsuario,
                            password = password,
                            personalityName = agent_ai,
                            fileUris = if (subirEstadosCuenta) selectedFilesUris else emptyList()
                        )
                    }
                },
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(14.dp),
                enabled = !isLoading
            ) {
                Text(if (currentStep < 3) "Siguiente" else "Finalizar")
                if (currentStep < 3) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(Icons.Default.ArrowForward, null)
                }
            }
        }
        Spacer(modifier = Modifier.height(20.dp))
    }
}

// ... Las demás funciones auxiliares (StepIndicator, StepThreeUploadStatements, etc.) se mantienen igual
@Composable
fun StepThreeUploadStatements(
    active: Boolean,
    onActiveChange: (Boolean) -> Unit,
    files: List<Uri>,
    onFilesSelected: (List<Uri>) -> Unit
) {
    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents()
    ) { uris ->
        onFilesSelected(uris)
    }

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        FinlyCard(
            containerColor = if (active) MaterialTheme.colorScheme.primary.copy(alpha = 0.1f) else Color.White.copy(alpha = 0.05f)
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Default.CloudUpload, 
                    contentDescription = null, 
                    tint = if (active) MaterialTheme.colorScheme.primary else Color.Gray
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text("Entrenar a la IA", color = Color.White, fontWeight = FontWeight.Bold)
                    Text("Sube tus estados de cuenta (PDF/Imagen) opcionalmente", color = Color.White.copy(alpha = 0.6f), fontSize = 12.sp)
                }
                Switch(checked = active, onCheckedChange = onActiveChange)
            }
        }

        AnimatedVisibility(visible = active) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Button(
                    onClick = { launcher.launch("*/*") },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.secondary),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Default.Add, null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Seleccionar archivos")
                }

                if (files.isNotEmpty()) {
                    Text("${files.size} archivo(s) seleccionados", color = Color.White, fontSize = 14.sp)
                    files.forEach { uri ->
                        Text(
                            text = uri.lastPathSegment ?: "Archivo",
                            color = Color.White.copy(alpha = 0.7f),
                            fontSize = 12.sp,
                            maxLines = 1,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun StepIndicator(currentStep: Int) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        repeat(3) { index ->
            val step = index + 1
            val isActive = step <= currentStep
            Box(
                modifier = Modifier
                    .size(if (step == currentStep) 12.dp else 8.dp)
                    .background(
                        if (isActive) Color.White else Color.White.copy(alpha = 0.3f),
                        CircleShape
                    )
            )
            if (index < 2) {
                Box(
                    modifier = Modifier
                        .width(40.dp)
                        .height(2.dp)
                        .background(if (step < currentStep) Color.White else Color.White.copy(alpha = 0.3f))
                )
            }
        }
    }
}

@Composable
fun RegisterTitle(step: Int) {
    val title = when(step) {
        1 -> "DATOS GENERALES"
        2 -> "PERSONALIDAD AI"
        else -> "ENTRENAMIENTO"
    }
    Text(
        text = title,
        fontSize = 24.sp,
        fontWeight = FontWeight.Bold,
        color = Color.White,
        textAlign = TextAlign.Center
    )
}

@Composable
fun StepOneFields(
    name: String, onNameChange: (String) -> Unit,
    lastname: String, onLastnameChange: (String) -> Unit,
    email: String, onEmailChange: (String) -> Unit,
    isEmailError: Boolean,
    pass: String, onPassChange: (String) -> Unit,
    confirm: String, onConfirmChange: (String) -> Unit,
    visible: Boolean, onVisibleChange: (Boolean) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        AppOutlinedTextField(value = name, onValueChange = onNameChange, label = "Nombre(s)")
        AppOutlinedTextField(value = lastname, onValueChange = onLastnameChange, label = "Apellidos")
        AppOutlinedTextField(
            value = email, 
            onValueChange = onEmailChange, 
            label = "Correo",
            isError = isEmailError,
            errorMessage = if (isEmailError) "Email inválido" else null
        )
        AppOutlinedTextField(
            value = pass, onValueChange = onPassChange, label = "Contraseña",
            visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
            trailingIcon = {
                IconButton(onClick = { onVisibleChange(!visible) }) {
                    Icon(if (visible) Icons.Default.VisibilityOff else Icons.Default.Visibility, null)
                }
            }
        )
        AppOutlinedTextField(
            value = confirm, onValueChange = onConfirmChange, label = "Confirmar Contraseña",
            visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation()
        )
    }
}

@Composable
fun StepTwoSelection(selected: String, onSelect: (String) -> Unit) {
    val personalities = listOf(
        "Serio" to "Enfocado en resultados y ahorro estricto.",
        "Amigable" to "Te motiva con consejos positivos.",
        "Sarcástico" to "Se burla un poco de tus gastos innecesarios.",
        "Coach" to "Disciplina pura para tus metas financieras."
    )

    Column(verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Text("Elige cómo quieres que tu asistente te hable:", color = Color.White.copy(alpha = 0.7f), fontSize = 14.sp)
        personalities.forEach { (name, desc) ->
            val isSelected = selected == name
            FinlyCard(
                containerColor = if (isSelected) MaterialTheme.colorScheme.primary.copy(alpha = 0.2f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.1f),
                modifier = Modifier.clickable { onSelect(name) }.then(
                    if (isSelected) Modifier.border(2.dp, MaterialTheme.colorScheme.primary, RoundedCornerShape(24.dp)) else Modifier
                )
            ) {
                Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected = isSelected, onClick = { onSelect(name) })
                    Column {
                        Text(name, color = Color.White, fontWeight = FontWeight.Bold)
                        Text(desc, color = Color.White.copy(alpha = 0.6f), fontSize = 12.sp)
                    }
                }
            }
        }
    }
}
