package com.example.finly.views

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.finly.ui.theme.*
import com.example.finly.utils.validatorutil.isValidEmail
import com.example.finly.viewModels.RegisterViewModel
import com.example.finly.utils.FrostyFreshFontFamily

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RegisterView(
    navController: NavController,
    viewModel: RegisterViewModel = viewModel()
) {
    var name            by rememberSaveable { mutableStateOf("") }
    var lastname        by rememberSaveable { mutableStateOf("") }
    var emailUsuario    by rememberSaveable { mutableStateOf("") }
    var password        by rememberSaveable { mutableStateOf("") }
    var confirmPassword by rememberSaveable { mutableStateOf("") }
    var agent_ai        by rememberSaveable { mutableStateOf("Serio") }
    var subirEstados    by rememberSaveable { mutableStateOf(false) }
    var selectedFiles   by remember { mutableStateOf<List<Uri>>(emptyList()) }
    var aceptaTerminos  by rememberSaveable { mutableStateOf(false) }
    var currentStep     by rememberSaveable { mutableIntStateOf(1) }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }
    var isEmailError    by remember { mutableStateOf(false) }

    val isLoading       = viewModel.isLoading
    val errorMessage    = viewModel.errorMessage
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

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(FinlyTheme.gradients.mainBackground)
    ) {
        // ── Decoración fondo ──────────────────────────────
        Box(
            modifier = Modifier
                .size(300.dp)
                .align(Alignment.TopEnd)
                .offset(x = 80.dp, y = (-80).dp)
                .clip(CircleShape)
                .background(Color(0xFF0866FF).copy(alpha = 0.06f))
        )
        Box(
            modifier = Modifier
                .size(200.dp)
                .align(Alignment.BottomStart)
                .offset(x = (-60).dp, y = 60.dp)
                .clip(CircleShape)
                .background(Color(0xFF85B7EB).copy(alpha = 0.05f))
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(52.dp))

            // ── Header ────────────────────────────────────
            Text(
                text       = "FINLY APP",
                fontFamily = AmazDooMFontFamily,
                fontSize   = 38.sp,
                fontWeight = FontWeight.Bold,
                color      = DarkOnBackground,
                textAlign  = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text       = "Crea tu cuenta en minutos",
                fontFamily = FrostyFreshFontFamily,
                fontSize   = 13.sp,
                color      = DarkOnSurfaceVariant.copy(alpha = 0.6f),
                textAlign  = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(28.dp))

            // ── Step indicator mejorado ───────────────────
            StepIndicatorMejorado(currentStep = currentStep)

            Spacer(modifier = Modifier.height(24.dp))

            // ── Card formulario ───────────────────────────
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(28.dp))
                    .background(DarkSurfaceVariant.copy(alpha = 0.25f))
                    .border(
                        width = 1.dp,
                        brush = Brush.verticalGradient(
                            listOf(
                                Color(0xFF85B7EB).copy(alpha = 0.3f),
                                Color.Transparent
                            )
                        ),
                        shape = RoundedCornerShape(28.dp)
                    )
                    .padding(24.dp)
            ) {
                Column {
                    // Título del paso
                    val (stepTitle, stepSubtitle, stepIcon) = when (currentStep) {
                        1    -> Triple("Datos personales", "Cuéntanos quién eres", Icons.Filled.Person)
                        2    -> Triple("Tu asistente AI", "Elige cómo quieres que te hable", Icons.Filled.SmartToy)
                        else -> Triple("Entrena a la IA", "Sube tus estados de cuenta", Icons.Filled.CloudUpload)
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier         = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFF0866FF).copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector        = stepIcon,
                                contentDescription = null,
                                tint               = Color(0xFF85B7EB),
                                modifier           = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text       = stepTitle,
                                fontFamily = FrostyFreshFontFamily,
                                fontSize   = 18.sp,
                                fontWeight = FontWeight.Bold,
                                color      = DarkOnBackground
                            )
                            Text(
                                text       = stepSubtitle,
                                fontFamily = FrostyFreshFontFamily,
                                fontSize   = 11.sp,
                                color      = DarkOnSurfaceVariant.copy(alpha = 0.55f)
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(20.dp))

                    // Error
                    errorMessage?.let {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (it.contains("exitoso"))
                                        Color(0xFF4CAF50).copy(alpha = 0.12f)
                                    else
                                        Color(0xFFFF4757).copy(alpha = 0.12f)
                                )
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (it.contains("exitoso"))
                                    Icons.Filled.CheckCircle else Icons.Filled.Warning,
                                contentDescription = null,
                                tint     = if (it.contains("exitoso"))
                                    Color(0xFF4CAF50) else Color(0xFFFF4757),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text       = it,
                                fontFamily = FrostyFreshFontFamily,
                                fontSize   = 12.sp,
                                color      = if (it.contains("exitoso"))
                                    Color(0xFF4CAF50) else Color(0xFFFF4757)
                            )
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                    }

                    // Contenido del paso
                    when (currentStep) {
                        1 -> StepOneMejorado(
                            name, { name = it },
                            lastname, { lastname = it },
                            emailUsuario, { emailUsuario = it },
                            isEmailError,
                            password, { password = it },
                            confirmPassword, { confirmPassword = it },
                            passwordVisible, { passwordVisible = it }
                        )
                        2 -> StepDosMejorado(agent_ai) { agent_ai = it }
                        3 -> StepTresMejorado(
                            active         = subirEstados,
                            onActiveChange = { subirEstados = it },
                            files          = selectedFiles,
                            onFilesSelected= { selectedFiles = it }
                        )
                    }

                    Spacer(modifier = Modifier.height(24.dp))

                    // Términos y condiciones — solo en paso 3
                    if (currentStep == 3) {
                        TerminosYCondiciones(
                            aceptado  = aceptaTerminos,
                            onToggle  = { aceptaTerminos = it }
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    // Botones navegación
                    Row(
                        modifier              = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        if (currentStep > 1) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .height(50.dp)
                                    .clip(RoundedCornerShape(14.dp))
                                    .border(
                                        1.dp,
                                        DarkOutline.copy(alpha = 0.4f),
                                        RoundedCornerShape(14.dp)
                                    )
                                    .clickable { currentStep-- },
                                contentAlignment = Alignment.Center
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(
                                        Icons.Filled.ArrowBack, null,
                                        tint     = DarkOnSurfaceVariant,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text       = "Atrás",
                                        fontFamily = FrostyFreshFontFamily,
                                        fontSize   = 14.sp,
                                        color      = DarkOnSurfaceVariant
                                    )
                                }
                            }
                        }

                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(50.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(
                                    if (!isLoading)
                                        Brush.horizontalGradient(
                                            listOf(Color(0xFF0866FF), Color(0xFF85B7EB))
                                        )
                                    else
                                        Brush.horizontalGradient(
                                            listOf(
                                                DarkSurfaceVariant.copy(alpha = 0.5f),
                                                DarkSurfaceVariant.copy(alpha = 0.5f)
                                            )
                                        )
                                )
                                .clickable(enabled = !isLoading) {
                                    if (currentStep < 3) {
                                        if (currentStep == 1 &&
                                            (password != confirmPassword ||
                                                    emailUsuario.isBlank() || isEmailError)
                                        ) {
                                            viewModel.errorMessage = "Valida tus datos primero"
                                        } else {
                                            viewModel.errorMessage = null
                                            currentStep++
                                        }
                                    } else {
                                        if (!aceptaTerminos) {
                                            viewModel.errorMessage = "Debes aceptar los términos y condiciones"
                                        } else {
                                            viewModel.registrarse(
                                                nombres         = name,
                                                apellidos       = lastname,
                                                correo          = emailUsuario,
                                                password        = password,
                                                personalityName = agent_ai,
                                                fileUris        = if (subirEstados) selectedFiles else emptyList()
                                            )
                                        }
                                    }
                                },
                            contentAlignment = Alignment.Center
                        ) {
                            if (isLoading) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    CircularProgressIndicator(
                                        modifier    = Modifier.size(18.dp),
                                        color       = Color.White,
                                        strokeWidth = 2.dp
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text       = "Procesando...",
                                        fontFamily = FrostyFreshFontFamily,
                                        fontSize   = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color      = Color.White
                                    )
                                }
                            } else {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text       = if (currentStep < 3) "Siguiente" else "Crear cuenta",
                                        fontFamily = FrostyFreshFontFamily,
                                        fontSize   = 14.sp,
                                        fontWeight = FontWeight.Bold,
                                        color      = Color.White
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Icon(
                                        imageVector = if (currentStep < 3)
                                            Icons.Filled.ArrowForward
                                        else Icons.Filled.Check,
                                        contentDescription = null,
                                        tint     = Color.White,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            // ── Ya tengo cuenta ───────────────────────────
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment     = Alignment.CenterVertically
            ) {
                Text(
                    text       = "¿Ya tienes cuenta?  ",
                    fontFamily = FrostyFreshFontFamily,
                    fontSize   = 13.sp,
                    color      = DarkOnSurfaceVariant.copy(alpha = 0.6f)
                )
                Text(
                    text       = "Inicia sesión",
                    fontFamily = FrostyFreshFontFamily,
                    fontSize   = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color      = Color(0xFF85B7EB),
                    modifier   = Modifier.clickable {
                        navController.navigate("login_route")
                    }
                )
            }

            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

// ── Step Indicator mejorado ───────────────────────────────
@Composable
fun StepIndicatorMejorado(currentStep: Int) {
    val steps = listOf("Datos", "AI", "Archivos")

    Row(
        modifier              = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment     = Alignment.CenterVertically
    ) {
        steps.forEachIndexed { index, label ->
            val step      = index + 1
            val isActive  = step == currentStep
            val isDone    = step < currentStep
            val stepColor by animateColorAsState(
                targetValue   = when {
                    isActive -> Color(0xFF0866FF)
                    isDone   -> Color(0xFF4CAF50)
                    else     -> DarkPrimaryContainer
                },
                animationSpec = tween(300),
                label         = "step$step"
            )

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    modifier         = Modifier
                        .size(if (isActive) 38.dp else 32.dp)
                        .clip(CircleShape)
                        .background(stepColor)
                        .then(
                            if (isActive) Modifier.border(
                                2.dp,
                                Color(0xFF85B7EB).copy(alpha = 0.5f),
                                CircleShape
                            ) else Modifier
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    if (isDone) {
                        Icon(
                            Icons.Filled.Check, null,
                            tint     = Color.White,
                            modifier = Modifier.size(16.dp)
                        )
                    } else {
                        Text(
                            text       = "$step",
                            fontFamily = FrostyFreshFontFamily,
                            fontSize   = if (isActive) 15.sp else 13.sp,
                            fontWeight = FontWeight.Bold,
                            color      = Color.White
                        )
                    }
                }
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text       = label,
                    fontFamily = FrostyFreshFontFamily,
                    fontSize   = 10.sp,
                    color      = when {
                        isActive -> Color(0xFF85B7EB)
                        isDone   -> Color(0xFF4CAF50)
                        else     -> DarkOnSurfaceVariant.copy(alpha = 0.4f)
                    }
                )
            }

            if (index < steps.lastIndex) {
                Box(
                    modifier = Modifier
                        .padding(bottom = 16.dp)
                        .weight(1f)
                        .height(2.dp)
                        .clip(RoundedCornerShape(1.dp))
                        .background(
                            if (isDone) Color(0xFF4CAF50)
                            else DarkPrimaryContainer
                        )
                )
            }
        }
    }
}

// ── Step 1: Datos personales ──────────────────────────────
@Composable
fun StepOneMejorado(
    name: String,            onNameChange: (String) -> Unit,
    lastname: String,        onLastnameChange: (String) -> Unit,
    email: String,           onEmailChange: (String) -> Unit,
    isEmailError: Boolean,
    pass: String,            onPassChange: (String) -> Unit,
    confirm: String,         onConfirmChange: (String) -> Unit,
    visible: Boolean,        onVisibleChange: (Boolean) -> Unit
) {
    val passwordsMatch = confirm.isBlank() || pass == confirm

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            RegisterField(
                value         = name,
                onValueChange = onNameChange,
                label         = "Nombre(s)",
                placeholder   = "María",
                leadingIcon   = Icons.Filled.Person,
                modifier      = Modifier.weight(1f)
            )
            RegisterField(
                value         = lastname,
                onValueChange = onLastnameChange,
                label         = "Apellidos",
                placeholder   = "García",
                leadingIcon   = Icons.Filled.Person,
                modifier      = Modifier.weight(1f)
            )
        }

        RegisterField(
            value         = email,
            onValueChange = onEmailChange,
            label         = "Correo electrónico",
            placeholder   = "tucorreo@ejemplo.com",
            leadingIcon   = Icons.Filled.Email,
            isError       = isEmailError,
            errorMessage  = if (isEmailError) "Email inválido" else null
        )

        RegisterField(
            value                = pass,
            onValueChange        = onPassChange,
            label                = "Contraseña",
            placeholder          = "Mínimo 6 caracteres",
            leadingIcon          = Icons.Filled.Lock,
            visualTransformation = if (visible) VisualTransformation.None
            else PasswordVisualTransformation(),
            trailingIcon         = {
                Icon(
                    imageVector = if (visible) Icons.Filled.VisibilityOff
                    else Icons.Filled.Visibility,
                    contentDescription = null,
                    tint     = DarkOnSurfaceVariant.copy(alpha = 0.5f),
                    modifier = Modifier
                        .size(18.dp)
                        .clickable { onVisibleChange(!visible) }
                )
            }
        )

        RegisterField(
            value                = confirm,
            onValueChange        = onConfirmChange,
            label                = "Confirmar contraseña",
            placeholder          = "Repite tu contraseña",
            leadingIcon          = Icons.Filled.Lock,
            isError              = !passwordsMatch,
            errorMessage         = if (!passwordsMatch) "Las contraseñas no coinciden" else null,
            visualTransformation = if (visible) VisualTransformation.None
            else PasswordVisualTransformation(),
            trailingIcon         = if (confirm.isNotBlank() && passwordsMatch) ({
                Icon(
                    Icons.Filled.CheckCircle, null,
                    tint     = Color(0xFF4CAF50),
                    modifier = Modifier.size(18.dp)
                )
            }) else null
        )
    }
}

// ── Step 2: Personalidad AI ───────────────────────────────
@Composable
fun StepDosMejorado(selected: String, onSelect: (String) -> Unit) {
    data class Personality(
        val name : String,
        val desc : String,
        val emoji: String,
        val color: Color
    )

    val personalities = listOf(
        Personality("Serio",      "Enfocado en resultados y ahorro estricto.",    "📊", Color(0xFF0866FF)),
        Personality("Amigable",   "Te motiva con consejos positivos y cálidos.",  "😊", Color(0xFF4CAF50)),
        Personality("Sarcástico", "Se burla un poco de tus gastos innecesarios.", "😏", Color(0xFFFFB347)),
        Personality("Coach",      "Disciplina pura para alcanzar tus metas.",     "💪", Color(0xFFFF4757))
    )

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text       = "¿Cómo quieres que tu IA te hable?",
            fontFamily = FrostyFreshFontFamily,
            fontSize   = 13.sp,
            color      = DarkOnSurfaceVariant.copy(alpha = 0.7f)
        )

        personalities.forEach { p ->
            val isSelected = selected == p.name
            val bgColor by animateColorAsState(
                targetValue   = if (isSelected) p.color.copy(alpha = 0.15f)
                else DarkBackground.copy(alpha = 0.4f),
                animationSpec = tween(250),
                label         = p.name
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(bgColor)
                    .border(
                        width = if (isSelected) 1.5.dp else 1.dp,
                        color = if (isSelected) p.color.copy(alpha = 0.6f)
                        else DarkOutline.copy(alpha = 0.2f),
                        shape = RoundedCornerShape(16.dp)
                    )
                    .clickable { onSelect(p.name) }
                    .padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Emoji en círculo
                Box(
                    modifier         = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(p.color.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(text = p.emoji, fontSize = 22.sp)
                }

                Spacer(modifier = Modifier.width(14.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text       = p.name,
                        fontFamily = FrostyFreshFontFamily,
                        fontSize   = 15.sp,
                        fontWeight = FontWeight.Bold,
                        color      = if (isSelected) p.color else DarkOnBackground
                    )
                    Text(
                        text       = p.desc,
                        fontFamily = FrostyFreshFontFamily,
                        fontSize   = 11.sp,
                        color      = DarkOnSurfaceVariant.copy(alpha = 0.6f),
                        lineHeight = 15.sp
                    )
                }

                if (isSelected) {
                    Icon(
                        Icons.Filled.CheckCircle, null,
                        tint     = p.color,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}

// ── Step 3: Archivos ──────────────────────────────────────
@Composable
fun StepTresMejorado(
    active: Boolean,
    onActiveChange: (Boolean) -> Unit,
    files: List<Uri>,
    onFilesSelected: (List<Uri>) -> Unit
) {
    val launcher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetMultipleContents()
    ) { onFilesSelected(it) }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {

        // Explicación
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xFF0866FF).copy(alpha = 0.08f))
                .padding(14.dp),
            verticalAlignment = Alignment.Top
        ) {
            Icon(
                Icons.Filled.Info, null,
                tint     = Color(0xFF85B7EB),
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text       = "Sube tus estados de cuenta para que Finly AI aprenda de tus hábitos financieros y te dé consejos más personalizados.",
                fontFamily = FrostyFreshFontFamily,
                fontSize   = 12.sp,
                color      = DarkOnSurfaceVariant.copy(alpha = 0.8f),
                lineHeight = 17.sp
            )
        }

        // Toggle
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(
                    if (active) Color(0xFF0866FF).copy(alpha = 0.12f)
                    else DarkBackground.copy(alpha = 0.4f)
                )
                .border(
                    1.dp,
                    if (active) Color(0xFF85B7EB).copy(alpha = 0.4f)
                    else DarkOutline.copy(alpha = 0.2f),
                    RoundedCornerShape(14.dp)
                )
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                Icons.Filled.CloudUpload, null,
                tint     = if (active) Color(0xFF85B7EB) else DarkOnSurfaceVariant.copy(alpha = 0.4f),
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text       = "Entrenar a la IA",
                    fontFamily = FrostyFreshFontFamily,
                    fontSize   = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color      = DarkOnBackground
                )
                Text(
                    text       = "PDF o imagen de tus estados (opcional)",
                    fontFamily = FrostyFreshFontFamily,
                    fontSize   = 11.sp,
                    color      = DarkOnSurfaceVariant.copy(alpha = 0.5f)
                )
            }
            Switch(
                checked         = active,
                onCheckedChange = onActiveChange,
                colors          = SwitchDefaults.colors(
                    checkedThumbColor   = Color.White,
                    checkedTrackColor   = Color(0xFF0866FF),
                    uncheckedThumbColor = DarkOnSurfaceVariant.copy(alpha = 0.5f),
                    uncheckedTrackColor = DarkPrimaryContainer
                )
            )
        }

        // Área de subida
        AnimatedVisibility(
            visible = active,
            enter   = fadeIn() + expandVertically()
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(DarkBackground.copy(alpha = 0.4f))
                        .border(
                            width = 1.dp,
                            brush = Brush.linearGradient(
                                listOf(Color(0xFF0866FF).copy(alpha = 0.4f), Color(0xFF85B7EB).copy(alpha = 0.4f))
                            ),
                            shape = RoundedCornerShape(14.dp)
                        )
                        .clickable { launcher.launch("*/*") }
                        .padding(24.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            Icons.Filled.Upload, null,
                            tint     = Color(0xFF85B7EB),
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(
                            text       = "Toca para seleccionar archivos",
                            fontFamily = FrostyFreshFontFamily,
                            fontSize   = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color      = Color(0xFF85B7EB),
                            textAlign  = TextAlign.Center
                        )
                        Text(
                            text       = "PDF, JPG, PNG",
                            fontFamily = FrostyFreshFontFamily,
                            fontSize   = 11.sp,
                            color      = DarkOnSurfaceVariant.copy(alpha = 0.5f),
                            textAlign  = TextAlign.Center
                        )
                    }
                }

                if (files.isNotEmpty()) {
                    files.forEach { uri ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFF4CAF50).copy(alpha = 0.1f))
                                .padding(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Filled.InsertDriveFile, null,
                                tint     = Color(0xFF4CAF50),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text       = uri.lastPathSegment ?: "Archivo",
                                fontFamily = FrostyFreshFontFamily,
                                fontSize   = 12.sp,
                                color      = Color(0xFF4CAF50),
                                maxLines   = 1,
                                modifier   = Modifier.weight(1f)
                            )
                            Icon(
                                Icons.Filled.CheckCircle, null,
                                tint     = Color(0xFF4CAF50),
                                modifier = Modifier.size(14.dp)
                            )
                        }
                    }
                }
            }
        }

        // Opción de saltar
        Text(
            text       = "Puedes hacer esto después desde la app",
            fontFamily = FrostyFreshFontFamily,
            fontSize   = 11.sp,
            color      = DarkOnSurfaceVariant.copy(alpha = 0.4f),
            textAlign  = TextAlign.Center,
            modifier   = Modifier.fillMaxWidth()
        )
    }
}

// ── Campo de registro ─────────────────────────────────────
@Composable
fun RegisterField(
    value                : String,
    onValueChange        : (String) -> Unit,
    label                : String,
    placeholder          : String                    = "",
    leadingIcon          : ImageVector?              = null,
    trailingIcon         : @Composable (() -> Unit)? = null,
    isError              : Boolean                   = false,
    errorMessage         : String?                   = null,
    visualTransformation : VisualTransformation      = VisualTransformation.None,
    modifier             : Modifier                  = Modifier.fillMaxWidth()
) {
    val borderColor = when {
        isError            -> Color(0xFFFF4757)
        value.isNotBlank() -> Color(0xFF0866FF).copy(alpha = 0.7f)
        else               -> DarkOutline.copy(alpha = 0.25f)
    }

    Column(modifier = modifier) {
        Text(
            text       = label,
            fontFamily = FrostyFreshFontFamily,
            fontSize   = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color      = DarkOnSurfaceVariant.copy(alpha = 0.7f),
            modifier   = Modifier.padding(bottom = 5.dp, start = 2.dp)
        )
        OutlinedTextField(
            value                = value,
            onValueChange        = onValueChange,
            placeholder          = {
                Text(
                    text       = placeholder,
                    fontFamily = FrostyFreshFontFamily,
                    fontSize   = 12.sp,
                    color      = DarkOnSurfaceVariant.copy(alpha = 0.3f)
                )
            },
            leadingIcon          = leadingIcon?.let { icon -> {
                Icon(
                    icon, null,
                    tint     = if (value.isNotBlank()) Color(0xFF85B7EB)
                    else DarkOnSurfaceVariant.copy(alpha = 0.4f),
                    modifier = Modifier.size(17.dp)
                )
            }},
            trailingIcon         = trailingIcon,
            visualTransformation = visualTransformation,
            isError              = isError,
            singleLine           = true,
            modifier             = Modifier
                .fillMaxWidth()
                .border(1.dp, borderColor, RoundedCornerShape(12.dp)),
            shape  = RoundedCornerShape(12.dp),
            colors = OutlinedTextFieldDefaults.colors(
                focusedContainerColor   = DarkBackground.copy(alpha = 0.5f),
                unfocusedContainerColor = DarkBackground.copy(alpha = 0.3f),
                focusedTextColor        = DarkOnBackground,
                unfocusedTextColor      = DarkOnBackground,
                focusedBorderColor      = Color.Transparent,
                unfocusedBorderColor    = Color.Transparent,
                errorBorderColor        = Color.Transparent,
                cursorColor             = Color(0xFF85B7EB)
            ),
            textStyle      = androidx.compose.ui.text.TextStyle(
                fontFamily = FrostyFreshFontFamily,
                fontSize   = 13.sp,
                color      = DarkOnBackground
            ),
            supportingText = if (isError && errorMessage != null) ({
                Text(
                    text       = errorMessage,
                    fontFamily = FrostyFreshFontFamily,
                    fontSize   = 10.sp,
                    color      = Color(0xFFFF4757)
                )
            }) else null
        )
    }
}

@Composable
fun TerminosYCondiciones(
    aceptado : Boolean,
    onToggle : (Boolean) -> Unit
) {
    var mostrarDialog by remember { mutableStateOf(false) }

    // ── Dialog con los términos ───────────────────────
    if (mostrarDialog) {
        AlertDialog(
            onDismissRequest = { mostrarDialog = false },
            containerColor   = DarkPrimaryContainer,
            shape            = RoundedCornerShape(24.dp),
            title            = {
                Text(
                    text       = "Términos y condiciones",
                    fontFamily = FrostyFreshFontFamily,
                    fontSize   = 18.sp,
                    fontWeight = FontWeight.Bold,
                    color      = DarkOnBackground
                )
            },
            text = {
                Column(
                    modifier = Modifier.verticalScroll(rememberScrollState())
                ) {
                    TerminosSeccion(
                        titulo  = "1. Uso de la aplicación",
                        cuerpo  = "Finly es una aplicación de gestión financiera personal. Al registrarte, aceptas usar la plataforma únicamente para fines personales y legales relacionados con el control de tus finanzas."
                    )
                    TerminosSeccion(
                        titulo  = "2. Privacidad de datos",
                        cuerpo  = "Tus datos financieros son confidenciales. Finly no comparte tu información con terceros sin tu consentimiento. Los estados de cuenta que subas se usan exclusivamente para personalizar tu experiencia con la IA."
                    )
                    TerminosSeccion(
                        titulo  = "3. Inteligencia artificial",
                        cuerpo  = "Las recomendaciones de Finly AI son orientativas y no constituyen asesoría financiera profesional. Siempre consulta a un experto antes de tomar decisiones financieras importantes."
                    )
                    TerminosSeccion(
                        titulo  = "4. Seguridad",
                        cuerpo  = "Eres responsable de mantener la confidencialidad de tu contraseña. Finly no se hace responsable por accesos no autorizados derivados del uso negligente de tus credenciales."
                    )
                    TerminosSeccion(
                        titulo  = "5. Modificaciones",
                        cuerpo  = "Finly se reserva el derecho de actualizar estos términos. Te notificaremos de cambios importantes a través de la aplicación."
                    )
                }
            },
            confirmButton = {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(14.dp))
                        .background(
                            Brush.horizontalGradient(
                                listOf(Color(0xFF0866FF), Color(0xFF85B7EB))
                            )
                        )
                        .clickable {
                            onToggle(true)
                            mostrarDialog = false
                        }
                        .padding(vertical = 12.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text       = "Aceptar y continuar",
                        fontFamily = FrostyFreshFontFamily,
                        fontSize   = 14.sp,
                        fontWeight = FontWeight.Bold,
                        color      = Color.White
                    )
                }
            },
            dismissButton = {
                TextButton(onClick = { mostrarDialog = false }) {
                    Text(
                        text       = "Cerrar",
                        fontFamily = FrostyFreshFontFamily,
                        fontSize   = 13.sp,
                        color      = DarkOnSurfaceVariant.copy(alpha = 0.6f)
                    )
                }
            }
        )
    }

    // ── Row del checkbox ──────────────────────────────
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(
                if (aceptado) Color(0xFF0866FF).copy(alpha = 0.08f)
                else DarkPrimaryContainer.copy(alpha = 0.5f)
            )
            .border(
                width = 1.dp,
                color = if (aceptado) Color(0xFF85B7EB).copy(alpha = 0.4f)
                        else DarkOutline.copy(alpha = 0.2f),
                shape = RoundedCornerShape(16.dp)
            )
            .padding(14.dp)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier          = Modifier.fillMaxWidth()
        ) {
            // Checkbox custom
            Box(
                modifier = Modifier
                    .size(22.dp)
                    .clip(RoundedCornerShape(6.dp))
                    .background(
                        if (aceptado)
                            Brush.linearGradient(listOf(Color(0xFF0866FF), Color(0xFF85B7EB)))
                        else
                            Brush.linearGradient(
                                listOf(DarkBackground.copy(alpha = 0.5f), DarkBackground.copy(alpha = 0.5f))
                            )
                    )
                    .border(
                        1.dp,
                        if (aceptado) Color.Transparent else DarkOutline.copy(alpha = 0.4f),
                        RoundedCornerShape(6.dp)
                    )
                    .clickable { onToggle(!aceptado) },
                contentAlignment = Alignment.Center
            ) {
                if (aceptado) {
                    Icon(
                        Icons.Filled.Check,
                        null,
                        tint     = Color.White,
                        modifier = Modifier.size(14.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            // Texto con enlace
            Row(
                modifier          = Modifier.weight(1f),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text       = "He leído y acepto los ",
                    fontFamily = FrostyFreshFontFamily,
                    fontSize   = 13.sp,
                    color      = DarkOnSurfaceVariant.copy(alpha = 0.8f)
                )
                Text(
                    text       = "términos y condiciones",
                    fontFamily = FrostyFreshFontFamily,
                    fontSize   = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color      = Color(0xFF85B7EB),
                    modifier   = Modifier.clickable { mostrarDialog = true }
                )
            }
        }
    }
}

@Composable
fun TerminosSeccion(titulo: String, cuerpo: String) {
    Column(modifier = Modifier.padding(bottom = 16.dp)) {
        Text(
            text       = titulo,
            fontFamily = FrostyFreshFontFamily,
            fontSize   = 13.sp,
            fontWeight = FontWeight.Bold,
            color      = Color(0xFF85B7EB)
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text       = cuerpo,
            fontFamily = FrostyFreshFontFamily,
            fontSize   = 12.sp,
            color      = DarkOnSurfaceVariant.copy(alpha = 0.8f),
            lineHeight = 18.sp
        )
    }
}