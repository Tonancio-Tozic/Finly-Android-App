package com.example.finly.views

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import com.example.finly.ui.theme.*
import com.example.finly.utils.FrostyFreshFontFamily
import com.example.finly.viewModels.ManualEntryViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MovimientosView(
    navController: NavController,
    viewModel: ManualEntryViewModel = viewModel()
) {
    var showUploadDialog by remember { mutableStateOf(false) }

    if (showUploadDialog) {
        // Limpiamos el estado justo antes de mostrar el diálogo
        LaunchedEffect(Unit) {
            viewModel.resetUploadState()
        }
        UploadEstadosDialog(
            viewModel = viewModel,
            onDismiss = { showUploadDialog = false }
        )
    }

    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text       = "movimientos",
                            fontFamily = OneSliceFontFamily,
                            fontSize   = 22.sp,
                            color      = DarkOnBackground
                        )
                        Text(
                            text       = "Gestiona tus ingresos y gastos",
                            fontFamily = FrostyFreshFontFamily,
                            fontSize   = 14.sp,
                            color      = DarkOnSurfaceVariant.copy(alpha = 0.8f)
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, null, tint = DarkOnBackground)
                    }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = Color.Transparent
                )
            )
        },
        containerColor = Color.Transparent
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(FinlyTheme.gradients.mainBackground)
                .padding(innerPadding)
                .padding(horizontal = 20.dp)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            // ── Acción principal: Subir Estados ──────────────
            MovimientoItemOption(
                titulo = "subir estados de cuenta",
                descripcion = "Sincroniza tus datos automáticamente",
                icon = Icons.Filled.CloudUpload,
                color = Color(0xFF0866FF),
                onClick = { showUploadDialog = true }
            )

            Spacer(modifier = Modifier.height(16.dp))

            // ── Nueva opción: Historial ──────────────
            MovimientoItemOption(
                titulo = "historial de estados",
                descripcion = "Consulta tus archivos procesados",
                icon = Icons.Filled.History,
                color = Color(0xFF85B7EB),
                onClick = { navController.navigate("historial_estados_route") }
            )

            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = "opciones manuales",
                fontFamily = FrostyFreshFontFamily,
                fontSize   = 14.sp,
                fontWeight = FontWeight.Bold,
                color      = DarkPrimary,
                modifier   = Modifier.padding(start = 4.dp, bottom = 12.dp)
            )

            // ── Opción: Ingresos ───────────────────────────
            MovimientoItemOption(
                titulo = "Ingresos",
                descripcion = "Registra entradas de dinero",
                icon = Icons.AutoMirrored.Filled.TrendingUp,
                color = Color(0xFF4CAF50),
                onClick = { navController.navigate("ingresosList_route") }
            )

            Spacer(modifier = Modifier.height(16.dp))

            // ── Opción: Gastos ─────────────────────────────
            MovimientoItemOption(
                titulo = "Gastos",
                descripcion = "Registra tus consumos diarios",
                icon = Icons.AutoMirrored.Filled.TrendingDown,
                color = Color(0xFFFF4757),
                onClick = { navController.navigate("gastosList_route") }
            )

            Spacer(modifier = Modifier.height(40.dp))
        }
    }
}

@Composable
fun MovimientoItemOption(
    titulo: String,
    descripcion: String,
    icon: ImageVector,
    color: Color,
    onClick: () -> Unit
) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(24.dp),
        color = DarkSurfaceVariant.copy(alpha = 0.4f),
        border = androidx.compose.foundation.BorderStroke(1.dp, DarkOutline.copy(alpha = 0.1f))
    ) {
        Row(
            modifier = Modifier
                .padding(20.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(color.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = color,
                    modifier = Modifier.size(24.dp)
                )
            }
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = titulo,
                    fontFamily = FrostyFreshFontFamily,
                    fontSize = 17.sp,
                    fontWeight = FontWeight.Bold,
                    color = DarkOnBackground
                )
                Text(
                    text = descripcion,
                    fontFamily = FrostyFreshFontFamily,
                    fontSize = 13.sp,
                    color = DarkOnSurfaceVariant.copy(alpha = 0.7f)
                )
            }
            Icon(
                imageVector = Icons.Filled.ChevronRight,
                contentDescription = null,
                tint = DarkOnSurfaceVariant.copy(alpha = 0.4f),
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

// ── Modal de subir estados de cuenta (Unificado aquí) ─────
@Composable
fun UploadEstadosDialog(
    viewModel: ManualEntryViewModel = viewModel(),
    isCreditCard: Boolean = false,
    onDismiss: () -> Unit
) {
    var selectedFiles by remember { mutableStateOf<List<Uri>>(emptyList()) }
    val isLoading = viewModel.isLoading
    val successMessage = viewModel.successMessage
    val errorMessage = viewModel.errorMessage

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.GetMultipleContents()
    ) { uris -> selectedFiles = uris }

    Dialog(
        onDismissRequest = onDismiss,
        properties       = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .clip(RoundedCornerShape(28.dp))
                .background(DarkSurfaceVariant)
        ) {
            Column(modifier = Modifier.padding(24.dp)) {

                // Header
                Row(
                    modifier              = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment     = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(42.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFF0866FF).copy(alpha = 0.15f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector        = Icons.Filled.CloudUpload,
                                contentDescription = null,
                                tint               = Color(0xFF85B7EB),
                                modifier           = Modifier.size(22.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(
                                text  = "estados de cuenta",
                                style = TextStyle(
                                    fontFamily = FrostyFreshFontFamily,
                                    fontSize   = 17.sp,
                                    fontWeight = FontWeight.Bold,
                                    color      = DarkOnBackground
                                )
                            )
                            Text(
                                text  = "Sincronización automática",
                                style = TextStyle(fontSize = 11.sp, color = DarkOnSurfaceVariant.copy(alpha = 0.6f))
                            )
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector        = Icons.Filled.Close,
                            contentDescription = "Cerrar",
                            tint               = DarkOnSurfaceVariant.copy(alpha = 0.5f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                if (successMessage != null) {
                    Text(
                        text = successMessage,
                        color = Color(0xFF4CAF50),
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                }

                if (errorMessage != null) {
                    Text(
                        text = errorMessage,
                        color = MaterialTheme.colorScheme.error,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                }

                // Zona de drop
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(16.dp))
                        .background(DarkBackground.copy(alpha = 0.5f))
                        .border(
                            width = 1.dp,
                            brush = Brush.linearGradient(
                                listOf(
                                    Color(0xFF0866FF).copy(alpha = 0.4f),
                                    Color(0xFF85B7EB).copy(alpha = 0.4f)
                                )
                            ),
                            shape = RoundedCornerShape(16.dp)
                        )
                        .clickable { launcher.launch("*/*") }
                        .padding(28.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector        = Icons.Filled.Upload,
                            contentDescription = null,
                            tint               = Color(0xFF85B7EB),
                            modifier           = Modifier.size(36.dp)
                        )
                        Spacer(modifier = Modifier.height(10.dp))
                        Text(
                            text  = "toca para seleccionar archivos",
                            style = TextStyle(
                                fontFamily = FrostyFreshFontFamily,
                                fontSize   = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                color      = Color(0xFF85B7EB)
                            ),
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text  = "pdf, jpg, png",
                            style = TextStyle(
                                fontFamily = FrostyFreshFontFamily,
                                fontSize   = 11.sp,
                                color = DarkOnSurfaceVariant.copy(alpha = 0.4f)
                            )
                        )
                    }
                }

                // Lista de archivos
                AnimatedVisibility(
                    visible = selectedFiles.isNotEmpty(),
                    enter   = fadeIn() + expandVertically(),
                    exit    = fadeOut() + shrinkVertically()
                ) {
                    Column(
                        modifier              = Modifier.padding(top = 12.dp),
                        verticalArrangement   = Arrangement.spacedBy(6.dp)
                    ) {
                        selectedFiles.forEach { uri ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(Color(0xFF4CAF50).copy(alpha = 0.1f))
                                    .padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector        = Icons.AutoMirrored.Filled.InsertDriveFile,
                                    contentDescription = null,
                                    tint               = Color(0xFF4CAF50),
                                    modifier           = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Text(
                                    text     = uri.lastPathSegment ?: "Archivo",
                                    style    = TextStyle(
                                        fontFamily = FrostyFreshFontFamily,
                                        fontSize   = 12.sp,
                                        color      = Color(0xFF4CAF50)
                                    ),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Icon(
                                    imageVector        = Icons.Filled.CheckCircle,
                                    contentDescription = null,
                                    tint               = Color(0xFF4CAF50),
                                    modifier           = Modifier.size(14.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(20.dp))

                Button(
                    onClick  = {
                        if (selectedFiles.isNotEmpty()) {
                            viewModel.uploadStatements(selectedFiles, isCreditCard) {
                                // No cerramos para que vea el mensaje de éxito
                            }
                        }
                    },
                    enabled  = selectedFiles.isNotEmpty() && !isLoading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape    = RoundedCornerShape(14.dp),
                    colors   = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF0866FF),
                        disabledContainerColor = DarkPrimaryContainer
                    )
                ) {
                    if (isLoading) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Filled.CloudUpload, null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text  = "subir archivos",
                            style = TextStyle(fontFamily = FrostyFreshFontFamily, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        )
                    }
                }
            }
        }
    }
}
