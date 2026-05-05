package com.example.finly.views

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.finly.ui.theme.*
import com.example.finly.utils.SessionManager
import com.example.finly.viewModels.ChatViewModel
import java.text.SimpleDateFormat
import java.util.*
import com.example.finly.utils.FrostyFreshFontFamily

// Sugerencias rápidas
private val sugerenciasRapidas = listOf(
    "¿Cómo reduzco mis gastos?",
    "¿En qué gasto más?",
    "¿Cuánto ahorro este mes?",
    "Analiza mis finanzas",
    "¿Tengo gastos hormiga?",
    "Dame un consejo financiero"
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatBoxView(
    navController: NavController,
    chatViewModel: ChatViewModel = viewModel()
) {
    val context        = LocalContext.current
    val sessionManager = remember { SessionManager(context) }
    val userId         = sessionManager.getUserId() ?: ""

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text       = "FINLY AI",
                            fontFamily = OneSliceFontFamily,
                            fontSize   = 22.sp,
                            color      = Color.White
                        )
                        Row(
                            verticalAlignment     = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(7.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFF4CAF50))
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text       = "En línea",
                                fontFamily = FrostyFreshFontFamily,
                                fontSize   = 11.sp,
                                color      = DarkOnSurfaceVariant.copy(alpha = 0.7f)
                            )
                        }
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(
                            imageVector        = Icons.Default.ArrowBack,
                            contentDescription = "Atrás",
                            tint               = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color.Transparent
                )
            )
        },
        containerColor = Color.Transparent
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(FinlyTheme.gradients.mainBackground)
                .padding(innerPadding)
        ) {
            ChatContent(userId, chatViewModel)
        }
    }
}

@Composable
fun ChatContent(sessionId: String, viewModel: ChatViewModel) {
    var textoUsuario      by remember { mutableStateOf("") }
    val mensajes           = viewModel.mensajes
    val isSending          = viewModel.isSending
    val listState          = rememberLazyListState()
    val mostrarSugerencias = mensajes.isEmpty()

    LaunchedEffect(mensajes.size) {
        if (mensajes.isNotEmpty()) listState.animateScrollToItem(mensajes.size - 1)
    }

    Column(modifier = Modifier.fillMaxSize()) {

        // ── Lista de mensajes ─────────────────────────────
        LazyColumn(
            state          = listState,
            modifier       = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            // Mensaje de bienvenida
            if (mostrarSugerencias) {
                item {
                    BienvenidaMessage()
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }

            items(mensajes) { (texto, esUsuario) ->
                ChatBubble(texto = texto, esUsuario = esUsuario)
            }

            // Indicador escribiendo
            if (isSending) {
                item {
                    TypingIndicator()
                }
            }
        }

        // ── Sugerencias rápidas ───────────────────────────
        if (mostrarSugerencias && !isSending) {
            LazyRow(
                modifier            = Modifier.fillMaxWidth(),
                contentPadding      = PaddingValues(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(sugerenciasRapidas) { sugerencia ->
                    SugerenciaChip(
                        texto   = sugerencia,
                        onClick = {
                            viewModel.enviarMensaje(sugerencia, sessionId)
                        }
                    )
                }
            }
            Spacer(modifier = Modifier.height(10.dp))
        }

        // ── Input area ────────────────────────────────────
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalAlignment = Alignment.Bottom
        ) {
            // Campo de texto
            Box(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(24.dp))
                    .background(DarkSurfaceVariant.copy(alpha = 0.4f))
                    .border(
                        width = 1.dp,
                        color = DarkOutline.copy(alpha = 0.3f),
                        shape = RoundedCornerShape(24.dp)
                    )
                    .padding(horizontal = 16.dp, vertical = 4.dp)
            ) {
                TextField(
                    value         = textoUsuario,
                    onValueChange = { textoUsuario = it },
                    placeholder   = {
                        Text(
                            text       = "Escribe un mensaje...",
                            fontFamily = FrostyFreshFontFamily,
                            fontSize   = 14.sp,
                            color      = DarkOnSurfaceVariant.copy(alpha = 0.5f)
                        )
                    },
                    modifier      = Modifier.fillMaxWidth(),
                    colors        = TextFieldDefaults.colors(
                        focusedContainerColor   = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedIndicatorColor   = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        focusedTextColor        = DarkOnBackground,
                        unfocusedTextColor      = DarkOnBackground,
                        cursorColor             = Color(0xFF85B7EB)
                    ),
                    textStyle     = androidx.compose.ui.text.TextStyle(
                        fontFamily = FrostyFreshFontFamily,
                        fontSize   = 14.sp
                    ),
                    singleLine    = false,
                    maxLines      = 4,
                    enabled       = !isSending
                )
            }

            Spacer(modifier = Modifier.width(10.dp))

            // Botón enviar
            val puedeEnviar = textoUsuario.isNotBlank() && !isSending
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
                    .background(
                        if (puedeEnviar)
                            Brush.linearGradient(listOf(Color(0xFF0866FF), Color(0xFF85B7EB)))
                        else
                            Brush.linearGradient(listOf(
                                DarkSurfaceVariant.copy(alpha = 0.4f),
                                DarkSurfaceVariant.copy(alpha = 0.4f)
                            ))
                    )
                    .clickable(enabled = puedeEnviar) {
                        viewModel.enviarMensaje(textoUsuario, sessionId)
                        textoUsuario = ""
                    },
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector        = Icons.AutoMirrored.Filled.Send,
                    contentDescription = "Enviar",
                    tint               = if (puedeEnviar) Color.White
                    else DarkOnSurfaceVariant.copy(alpha = 0.4f),
                    modifier           = Modifier.size(20.dp)
                )
            }
        }
    }
}

// ── Burbuja de chat ───────────────────────────────────────
@Composable
fun ChatBubble(texto: String, esUsuario: Boolean) {
    val hora = remember {
        SimpleDateFormat("HH:mm", Locale.getDefault()).format(Date())
    }

    Row(
        modifier          = Modifier.fillMaxWidth(),
        horizontalArrangement = if (esUsuario) Arrangement.End else Arrangement.Start,
        verticalAlignment = Alignment.Bottom
    ) {
        // Avatar Finly AI
        if (!esUsuario) {
            Box(
                modifier         = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.linearGradient(listOf(Color(0xFF0866FF), Color(0xFF85B7EB)))
                    ),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text       = "F",
                    fontFamily = OneSliceFontFamily,
                    fontSize   = 14.sp,
                    fontWeight = FontWeight.Bold,
                    color      = Color.White
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
        }

        Column(
            horizontalAlignment = if (esUsuario) Alignment.End else Alignment.Start,
            modifier            = Modifier.widthIn(max = 280.dp)
        ) {
            // Burbuja
            Box(
                modifier = Modifier
                    .clip(
                        RoundedCornerShape(
                            topStart    = 20.dp,
                            topEnd      = 20.dp,
                            bottomStart = if (esUsuario) 20.dp else 4.dp,
                            bottomEnd   = if (esUsuario) 4.dp  else 20.dp
                        )
                    )
                    .background(
                        if (esUsuario)
                            Brush.linearGradient(listOf(Color(0xFF0866FF), Color(0xFF0046CC)))
                        else
                            Brush.linearGradient(listOf(
                                DarkSurfaceVariant.copy(alpha = 0.6f),
                                DarkSurfaceVariant.copy(alpha = 0.4f)
                            ))
                    )
                    .then(
                        if (!esUsuario) Modifier.border(
                            width = 1.dp,
                            color = DarkOutline.copy(alpha = 0.2f),
                            shape = RoundedCornerShape(
                                topStart = 20.dp, topEnd = 20.dp,
                                bottomStart = 4.dp, bottomEnd = 20.dp
                            )
                        ) else Modifier
                    )
                    .padding(horizontal = 14.dp, vertical = 10.dp)
            ) {
                Text(
                    text       = texto,
                    fontFamily = FrostyFreshFontFamily,
                    fontSize   = 14.sp,
                    fontWeight = if (esUsuario) FontWeight.Medium else FontWeight.Normal,
                    color      = Color.White,
                    lineHeight = 20.sp
                )
            }

            Spacer(modifier = Modifier.height(3.dp))

            // Hora
            Text(
                text       = hora,
                fontFamily = FrostyFreshFontFamily,
                fontSize   = 9.sp,
                color      = DarkOnSurfaceVariant.copy(alpha = 0.5f),
                modifier   = Modifier.padding(horizontal = 4.dp)
            )
        }

        // Avatar usuario
        if (esUsuario) {
            Spacer(modifier = Modifier.width(8.dp))
            Box(
                modifier         = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(DarkPrimaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text       = "Tú",
                    fontFamily = FrostyFreshFontFamily,
                    fontSize   = 8.sp,
                    fontWeight = FontWeight.Bold,
                    color      = DarkPrimary
                )
            }
        }
    }
}

// ── Indicador escribiendo ─────────────────────────────────
@Composable
fun TypingIndicator() {
    val infiniteTransition = rememberInfiniteTransition(label = "typing")

    val dot1Alpha by infiniteTransition.animateFloat(
        initialValue   = 0.3f, targetValue = 1f,
        animationSpec  = infiniteRepeatable(
            animation  = tween(600),
            repeatMode = RepeatMode.Reverse
        ), label = "d1"
    )
    val dot2Alpha by infiniteTransition.animateFloat(
        initialValue   = 0.3f, targetValue = 1f,
        animationSpec  = infiniteRepeatable(
            animation  = tween(600, delayMillis = 200),
            repeatMode = RepeatMode.Reverse
        ), label = "d2"
    )
    val dot3Alpha by infiniteTransition.animateFloat(
        initialValue   = 0.3f, targetValue = 1f,
        animationSpec  = infiniteRepeatable(
            animation  = tween(600, delayMillis = 400),
            repeatMode = RepeatMode.Reverse
        ), label = "d3"
    )

    Row(
        modifier          = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.Start,
        verticalAlignment = Alignment.Bottom
    ) {
        // Avatar
        Box(
            modifier         = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(
                    Brush.linearGradient(listOf(Color(0xFF0866FF), Color(0xFF85B7EB)))
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text       = "F",
                fontFamily = OneSliceFontFamily,
                fontSize   = 14.sp,
                fontWeight = FontWeight.Bold,
                color      = Color.White
            )
        }

        Spacer(modifier = Modifier.width(8.dp))

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(topStart = 20.dp, topEnd = 20.dp, bottomEnd = 20.dp, bottomStart = 4.dp))
                .background(DarkSurfaceVariant.copy(alpha = 0.5f))
                .padding(horizontal = 16.dp, vertical = 14.dp)
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(5.dp),
                verticalAlignment     = Alignment.CenterVertically
            ) {
                listOf(dot1Alpha, dot2Alpha, dot3Alpha).forEach { alpha ->
                    Box(
                        modifier = Modifier
                            .size(8.dp)
                            .clip(CircleShape)
                            .background(Color(0xFF85B7EB).copy(alpha = alpha))
                    )
                }
            }
        }
    }
}

// ── Mensaje bienvenida ────────────────────────────────────
@Composable
fun BienvenidaMessage() {
    Column(
        modifier            = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(modifier = Modifier.height(16.dp))

        // Logo AI
        Box(
            modifier         = Modifier
                .size(72.dp)
                .clip(RoundedCornerShape(24.dp))
                .background(
                    Brush.linearGradient(listOf(Color(0xFF0866FF), Color(0xFF85B7EB)))
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text       = "F",
                fontFamily = OneSliceFontFamily,
                fontSize   = 36.sp,
                fontWeight = FontWeight.Bold,
                color      = Color.White
            )
        }

        Spacer(modifier = Modifier.height(14.dp))

        Text(
            text       = "¡Hola! Soy Finly AI 👋",
            fontFamily = FrostyFreshFontFamily,
            fontSize   = 18.sp,
            fontWeight = FontWeight.Bold,
            color      = DarkOnBackground,
            textAlign  = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(6.dp))

        Text(
            text       = "Tu asistente financiero personal.\nPuedo ayudarte a entender tus finanzas,\nreducir gastos y alcanzar tus metas.",
            fontFamily = FrostyFreshFontFamily,
            fontSize   = 13.sp,
            color      = DarkOnSurfaceVariant.copy(alpha = 0.8f),
            textAlign  = TextAlign.Center,
            lineHeight = 18.sp
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text       = "Prueba preguntando:",
            fontFamily = FrostyFreshFontFamily,
            fontSize   = 12.sp,
            color      = DarkOnSurfaceVariant.copy(alpha = 0.6f),
            textAlign  = TextAlign.Center
        )
    }
}

// ── Chip de sugerencia ────────────────────────────────────
@Composable
fun SugerenciaChip(texto: String, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(DarkPrimaryContainer)
            .border(
                width = 1.dp,
                color = DarkOutline.copy(alpha = 0.3f),
                shape = RoundedCornerShape(20.dp)
            )
            .clickable { onClick() }
            .padding(horizontal = 14.dp, vertical = 8.dp)
    ) {
        Text(
            text       = texto,
            fontFamily = FrostyFreshFontFamily,
            fontSize   = 12.sp,
            color      = DarkPrimary,
            maxLines   = 1
        )
    }
}