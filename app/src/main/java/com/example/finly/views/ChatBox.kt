package com.example.finly.views

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.finly.ui.theme.FinlyTheme
import com.example.finly.ui.theme.OneSliceFontFamily
import com.example.finly.utils.FrostyFreshFontFamily
import com.example.finly.viewModels.ChatViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChatBoxView(navController: NavController, chatViewModel: ChatViewModel = viewModel()) {
    val userId = "usuario123"
    val fuente = FrostyFreshFontFamily

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Text(
                        "Asistente Katia",
                        fontFamily = fuente,
                        fontSize = 24.sp,
                        color = Color.White
                    )
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.Default.ArrowBack, "Atrás", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color.Transparent // Dejamos que se vea el degradado
                )
            )
        },
        containerColor = Color.Transparent // Para ver nuestro degradado de fondo
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(FinlyTheme.gradients.mainBackground)
                .padding(innerPadding)
        ) {
            EnhancedChatContent(userId, chatViewModel)
        }
    }
}

@Composable
fun EnhancedChatContent(sessionId: String, viewModel: ChatViewModel) {
    var textoUsuario by remember { mutableStateOf("") }
    val mensajes = viewModel.mensajes
    val isSending = viewModel.isSending
    val listState = rememberLazyListState()

    LaunchedEffect(mensajes.size) {
        if (mensajes.isNotEmpty()) listState.animateScrollToItem(mensajes.size - 1)
    }

    Column(modifier = Modifier.fillMaxSize()) {
        LazyColumn(
            state = listState,
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(mensajes) { (texto, esUsuario) ->
                EnhancedChatBubble(texto = texto, esUsuario = esUsuario)
            }
        }

        // Área de entrada flotante "Estilo Cápsula"
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 20.dp)
                .shadow(10.dp, CircleShape)
                .background(MaterialTheme.colorScheme.surface.copy(alpha = 0.9f), CircleShape)
                .padding(horizontal = 4.dp, vertical = 4.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                TextField(
                    value = textoUsuario,
                    onValueChange = { textoUsuario = it },
                    placeholder = { Text("Escribe un mensaje...", color = Color.Gray) },
                    modifier = Modifier.weight(1f),
                    colors = TextFieldDefaults.colors(
                        focusedContainerColor = Color.Transparent,
                        unfocusedContainerColor = Color.Transparent,
                        focusedIndicatorColor = Color.Transparent,
                        unfocusedIndicatorColor = Color.Transparent,
                        focusedTextColor = MaterialTheme.colorScheme.onSurface
                    ),
                    singleLine = true,
                    enabled = !isSending
                )
                
                IconButton(
                    onClick = {
                        if (textoUsuario.isNotBlank() && !isSending) {
                            viewModel.enviarMensaje(textoUsuario, sessionId)
                            textoUsuario = ""
                        }
                    },
                    modifier = Modifier
                        .padding(end = 4.dp)
                        .background(MaterialTheme.colorScheme.primary, CircleShape)
                        .size(40.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.Send,
                        contentDescription = "Enviar",
                        tint = Color.White,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun EnhancedChatBubble(texto: String, esUsuario: Boolean) {
    val alignment = if (esUsuario) Alignment.CenterEnd else Alignment.CenterStart
    val fuente = FrostyFreshFontFamily
    
    // Degradado para la burbuja del usuario (usando tus colores primarios)
    val userGradient = Brush.linearGradient(
        colors = listOf(Color(0xFF0866FF), Color(0xFF0046B3))
    )

    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = alignment) {
        Column(horizontalAlignment = if (esUsuario) Alignment.End else Alignment.Start) {
            Box(
                modifier = Modifier
                    .widthIn(max = 280.dp)
                    .clip(
                        RoundedCornerShape(
                            topStart = 18.dp,
                            topEnd = 18.dp,
                            bottomStart = if (esUsuario) 18.dp else 2.dp,
                            bottomEnd = if (esUsuario) 2.dp else 18.dp
                        )
                    )
                    .background(
                        if (esUsuario) userGradient else Brush.linearGradient(
                            listOf(Color.White.copy(alpha = 0.15f), Color.White.copy(alpha = 0.05f))
                        )
                    )
                    .then(
                        if (!esUsuario) Modifier.border(
                            1.dp, 
                            Color.White.copy(alpha = 0.2f), 
                            RoundedCornerShape(18.dp, 18.dp, 18.dp, 2.dp)
                        ) else Modifier
                    )
                    .padding(14.dp)
            ) {
                Text(
                    fontFamily = fuente,
                    text = texto,
                    color = Color.White,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        lineHeight = 22.sp,
                        fontWeight = if (esUsuario) FontWeight.Medium else FontWeight.Normal
                    )
                )
            }
            
            Text(
                fontFamily = fuente,
                text = if (esUsuario) "Tú" else "Finly AI",
                fontSize = 10.sp,
                color = Color.White.copy(alpha = 0.5f),
                modifier = Modifier.padding(top = 4.dp, start = 4.dp, end = 4.dp)
            )
        }
    }
}
