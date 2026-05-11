package com.example.finly.components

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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.InsertDriveFile
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Upload
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.finly.ui.theme.DarkBackground
import com.example.finly.ui.theme.DarkOnBackground
import com.example.finly.ui.theme.DarkOnSurfaceVariant
import com.example.finly.ui.theme.DarkOutline
import com.example.finly.ui.theme.DarkPrimaryContainer
import com.example.finly.ui.theme.OneSliceFontFamily
import com.example.finly.utils.FrostyFreshFontFamily

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AppOutlinedTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    singleLine: Boolean = true, // Cambiado a true por defecto como sugirió el usuario
    isError: Boolean = false,
    errorMessage: String? = null,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default, // <--- Nuevo parámetro
    readOnly: Boolean = false,
    enabled: Boolean = true,
    maxLength: Int? = null
) {
    OutlinedTextField(
        value = value,
        onValueChange = {
            if (maxLength == null || it.length <= maxLength) {
                onValueChange(it)
            }
        },
        label = { Text(label) },
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        singleLine = singleLine,
        isError = isError,
        readOnly = readOnly,
        enabled = enabled,
        leadingIcon = leadingIcon,
        trailingIcon = trailingIcon,
        visualTransformation = visualTransformation,
        keyboardOptions = keyboardOptions,
        keyboardActions = keyboardActions, // <--- Aplicado aquí
        colors = OutlinedTextFieldDefaults.colors(
            focusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.1f),
            unfocusedContainerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.05f),
            focusedTextColor = Color.White,
            unfocusedTextColor = Color.White,
            focusedLabelColor = MaterialTheme.colorScheme.primary,
            unfocusedLabelColor = Color.Gray,
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = Color.Gray.copy(alpha = 0.5f),
            disabledTextColor = Color.White.copy(alpha = 0.6f),
            disabledBorderColor = Color.Gray.copy(alpha = 0.3f),
            disabledLabelColor = Color.Gray
        ),
        supportingText = {
            if (isError && errorMessage != null) {
                Text(
                    text = errorMessage,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }
        }
    )
}

@Composable
fun FinlyCard(
    modifier: Modifier = Modifier,
    containerColor: Color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f),
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(containerColor = containerColor),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
    ) {
        Column(content = content)
    }
}

@Composable
fun SectionTitle(text: String, modifier: Modifier = Modifier) {
    Text(
        text = text.uppercase(),
        style = TextStyle(
            fontFamily = OneSliceFontFamily,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = DarkOnBackground
        ),
        modifier = modifier.padding(bottom = 8.dp)
    )
}

// ── Modal de subir estados de cuenta (Componente Compartido) ─
@Composable
fun UploadEstadosDialog(
    onDismiss: () -> Unit
) {
    var selectedFiles by remember { mutableStateOf<List<Uri>>(emptyList()) }
    var isUploading   by remember { mutableStateOf(false) }
    var uploadDone    by remember { mutableStateOf(false) }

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
                .background(MaterialTheme.colorScheme.surfaceVariant)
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
                                color      = DarkOnSurfaceVariant.copy(alpha = 0.4f)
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
                            isUploading = true
                            uploadDone = true
                            isUploading = false
                        }
                    },
                    enabled  = selectedFiles.isNotEmpty() && !isUploading,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape    = RoundedCornerShape(14.dp),
                    colors   = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF0866FF),
                        disabledContainerColor = DarkPrimaryContainer
                    )
                ) {
                    if (isUploading) {
                        CircularProgressIndicator(modifier = Modifier.size(20.dp), color = Color.White, strokeWidth = 2.dp)
                    } else {
                        Icon(Icons.Filled.CloudUpload, null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text  = if (uploadDone) "¡subido correctamente!" else "subir archivos",
                            style = TextStyle(fontFamily = FrostyFreshFontFamily, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
                        )
                    }
                }
            }
        }
    }
}
