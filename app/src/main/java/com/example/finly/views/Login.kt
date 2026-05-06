package com.example.finly.views

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Login
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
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
import com.example.finly.viewModels.LoginViewModel
import com.example.finly.utils.FrostyFreshFontFamily

@Composable
fun LoginView(
    navController: NavController,
    viewModel: LoginViewModel = viewModel()
) {
    var emailUsuario    by rememberSaveable { mutableStateOf("") }
    var password        by rememberSaveable { mutableStateOf("") }
    var passwordVisible by rememberSaveable { mutableStateOf(false) }
    var isEmailError    by remember { mutableStateOf(false) }
    var emailErrorMsg   by remember { mutableStateOf<String?>(null) }

    val isLoading    = viewModel.isLoading
    val errorMessage = viewModel.errorMessage
    val loginSuccess = viewModel.loginSuccess

    LaunchedEffect(loginSuccess) {
        if (loginSuccess) {
            navController.navigate("main_screen") {
                popUpTo("login_route") { inclusive = true }
            }
        }
    }

    LaunchedEffect(emailUsuario) {
        isEmailError  = emailUsuario.isNotBlank() && !emailUsuario.isValidEmail()
        emailErrorMsg = if (isEmailError) "Formato de correo inválido." else null
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(FinlyTheme.gradients.mainBackground)
    ) {
        // ── Decoración fondo ──────────────────────────────
        Box(
            modifier = Modifier
                .size(350.dp)
                .align(Alignment.TopCenter)
                .offset(y = (-120).dp)
                .clip(CircleShape)
                .background(Color(0xFF0866FF).copy(alpha = 0.07f))
        )
        Box(
            modifier = Modifier
                .size(180.dp)
                .align(Alignment.BottomStart)
                .offset(x = (-60).dp, y = 60.dp)
                .clip(CircleShape)
                .background(Color(0xFF85B7EB).copy(alpha = 0.06f))
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 28.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Spacer(modifier = Modifier.height(60.dp))

            // ── Header centrado ───────────────────────────
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier            = Modifier.fillMaxWidth()
            ) {
                // Línea decorativa arriba del título
                Row(
                    verticalAlignment     = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.Center
                ) {
                    Box(
                        modifier = Modifier
                            .width(40.dp)
                            .height(2.dp)
                            .clip(RoundedCornerShape(1.dp))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color.Transparent, Color(0xFF85B7EB))
                                )
                            )
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF0866FF))
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Box(
                        modifier = Modifier
                            .width(40.dp)
                            .height(2.dp)
                            .clip(RoundedCornerShape(1.dp))
                            .background(
                                Brush.horizontalGradient(
                                    listOf(Color(0xFF85B7EB), Color.Transparent)
                                )
                            )
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Título principal
                Text(
                    text       = "finly app",
                    fontFamily = AmazDooMFontFamily,
                    fontSize   = 52.sp,
                    color      = DarkOnBackground,
                    fontWeight = FontWeight.Bold,
                    textAlign  = TextAlign.Center
                )

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text       = "Tu dinero, bajo control",
                    fontFamily = FrostyFreshFontFamily,
                    fontSize   = 14.sp,
                    color      = DarkOnSurfaceVariant.copy(alpha = 0.65f),
                    textAlign  = TextAlign.Center
                )
            }

            Spacer(modifier = Modifier.height(48.dp))

            // ── Card del formulario ───────────────────────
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
                Column(horizontalAlignment = Alignment.CenterHorizontally) {

                    // Título sección
                    Text(
                        text       = "Bienvenido de vuelta",
                        fontFamily = FrostyFreshFontFamily,
                        fontSize   = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color      = DarkOnBackground,
                        textAlign  = TextAlign.Center,
                        modifier   = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    Text(
                        text       = "Ingresa tus datos para continuar",
                        fontFamily = FrostyFreshFontFamily,
                        fontSize   = 12.sp,
                        color      = DarkOnSurfaceVariant.copy(alpha = 0.55f),
                        textAlign  = TextAlign.Center,
                        modifier   = Modifier.fillMaxWidth()
                    )

                    Spacer(modifier = Modifier.height(24.dp))

                    // Error banner
                    errorMessage?.let {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFFFF4757).copy(alpha = 0.12f))
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                Icons.Filled.Warning, null,
                                tint     = Color(0xFFFF4757),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(
                                text       = it,
                                fontFamily = FrostyFreshFontFamily,
                                fontSize   = 12.sp,
                                color      = Color(0xFFFF4757)
                            )
                        }
                        Spacer(modifier = Modifier.height(16.dp))
                    }

                    // ── Campo correo ──────────────────────
                    LoginInputField(
                        value         = emailUsuario,
                        onValueChange = { emailUsuario = it },
                        label         = "Correo electrónico",
                        placeholder   = "tucorreo@ejemplo.com",
                        leadingIcon   = {
                            Icon(
                                Icons.Filled.Email, null,
                                tint     = if (emailUsuario.isNotBlank())
                                    Color(0xFF85B7EB)
                                else DarkOnSurfaceVariant.copy(alpha = 0.4f),
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        isError      = isEmailError,
                        errorMessage = emailErrorMsg
                    )

                    Spacer(modifier = Modifier.height(14.dp))

                    // ── Campo contraseña ──────────────────
                    LoginInputField(
                        value         = password,
                        onValueChange = { password = it },
                        label         = "Contraseña",
                        placeholder   = "••••••••",
                        leadingIcon   = {
                            Icon(
                                Icons.Filled.Lock, null,
                                tint     = if (password.isNotBlank())
                                    Color(0xFF85B7EB)
                                else DarkOnSurfaceVariant.copy(alpha = 0.4f),
                                modifier = Modifier.size(18.dp)
                            )
                        },
                        trailingIcon = {
                            Icon(
                                imageVector = if (passwordVisible)
                                    Icons.Filled.VisibilityOff
                                else Icons.Filled.Visibility,
                                contentDescription = null,
                                tint     = DarkOnSurfaceVariant.copy(alpha = 0.5f),
                                modifier = Modifier
                                    .size(18.dp)
                                    .clickable { passwordVisible = !passwordVisible }
                            )
                        },
                        visualTransformation = if (passwordVisible)
                            VisualTransformation.None
                        else PasswordVisualTransformation()
                    )

                    Spacer(modifier = Modifier.height(10.dp))

                    // ── Olvidé contraseña ─────────────────
                    Box(
                        modifier          = Modifier.fillMaxWidth(),
                        contentAlignment  = Alignment.CenterEnd
                    ) {
                        Text(
                            text       = "¿Olvidaste tu contraseña?",
                            fontFamily = FrostyFreshFontFamily,
                            fontSize   = 11.sp,
                            color      = Color(0xFF85B7EB),
                            modifier   = Modifier.clickable { }
                        )
                    }

                    Spacer(modifier = Modifier.height(28.dp))

                    // ── Botón login ───────────────────────
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(
                                if (!isLoading)
                                    Brush.horizontalGradient(
                                        listOf(Color(0xFF0866FF), Color(0xFF85B7EB))
                                    )
                                else
                                    Brush.horizontalGradient(
                                        listOf(
                                            DarkSurfaceVariant.copy(alpha = 0.4f),
                                            DarkSurfaceVariant.copy(alpha = 0.4f)
                                        )
                                    )
                            )
                            .clickable(enabled = !isLoading) {
                                if (emailUsuario.isNotBlank() && password.isNotBlank()) {
                                    viewModel.iniciarSesion(emailUsuario, password)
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
                                Spacer(modifier = Modifier.width(10.dp))
                                Text(
                                    text       = "iniciando sesión...",
                                    fontFamily = FrostyFreshFontFamily,
                                    fontSize   = 14.sp,
                                    fontWeight = FontWeight.Bold,
                                    color      = Color.White
                                )
                            }
                        } else {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.AutoMirrored.Filled.Login, null,
                                    tint     = Color.White,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text       = "iniciar sesión",
                                    fontFamily = FrostyFreshFontFamily,
                                    fontSize   = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                    color      = Color.White
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(28.dp))

            // ── Registro ──────────────────────────────────
            Row(
                horizontalArrangement = Arrangement.Center,
                verticalAlignment     = Alignment.CenterVertically
            ) {
                Text(
                    text       = "¿No tienes cuenta?  ",
                    fontFamily = FrostyFreshFontFamily,
                    fontSize   = 13.sp,
                    color      = DarkOnSurfaceVariant.copy(alpha = 0.6f)
                )
                Text(
                    text       = "Regístrate aquí",
                    fontFamily = FrostyFreshFontFamily,
                    fontSize   = 13.sp,
                    fontWeight = FontWeight.Bold,
                    color      = Color(0xFF85B7EB),
                    modifier   = Modifier.clickable {
                        navController.navigate("register_route")
                    }
                )
            }

            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

// ── Campo de input ────────────────────────────────────────
@Composable
fun LoginInputField(
    value                : String,
    onValueChange        : (String) -> Unit,
    label                : String,
    placeholder          : String                = "",
    leadingIcon          : @Composable (() -> Unit)? = null,
    trailingIcon         : @Composable (() -> Unit)? = null,
    isError              : Boolean               = false,
    errorMessage         : String?               = null,
    visualTransformation : VisualTransformation  = VisualTransformation.None
) {
    val borderColor = when {
        isError            -> Color(0xFFFF4757)
        value.isNotBlank() -> Color(0xFF0866FF).copy(alpha = 0.8f)
        else               -> DarkOutline.copy(alpha = 0.25f)
    }

    Column(modifier = Modifier.fillMaxWidth()) {
        Text(
            text       = label,
            fontFamily = FrostyFreshFontFamily,
            fontSize   = 12.sp,
            fontWeight = FontWeight.SemiBold,
            color      = DarkOnSurfaceVariant.copy(alpha = 0.75f),
            modifier   = Modifier.padding(bottom = 6.dp, start = 2.dp)
        )

        OutlinedTextField(
            value                = value,
            onValueChange        = onValueChange,
            placeholder          = {
                Text(
                    text       = placeholder,
                    fontFamily = FrostyFreshFontFamily,
                    fontSize   = 13.sp,
                    color      = DarkOnSurfaceVariant.copy(alpha = 0.3f)
                )
            },
            leadingIcon          = leadingIcon,
            trailingIcon         = trailingIcon,
            visualTransformation = visualTransformation,
            isError              = isError,
            singleLine           = true,
            modifier             = Modifier
                .fillMaxWidth()
                .border(1.dp, borderColor, RoundedCornerShape(14.dp)),
            shape  = RoundedCornerShape(14.dp),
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
            textStyle      = TextStyle(
                fontFamily = FrostyFreshFontFamily,
                fontSize   = 14.sp,
                color      = DarkOnBackground
            ),
            supportingText = if (isError && errorMessage != null) ({
                Text(
                    text       = errorMessage,
                    fontFamily = FrostyFreshFontFamily,
                    fontSize   = 11.sp,
                    color      = Color(0xFFFF4757)
                )
            }) else null
        )
    }
}