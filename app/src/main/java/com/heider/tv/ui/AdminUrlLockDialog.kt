package com.heider.tv.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

internal const val URL_ADMIN_PASSWORD = "Heidertv2027"

internal data class AdminVodEntry(
    val id: String,
    val category: String,
    val seriesName: String,
    val title: String
)

private val QUICK_NUMERIC_PRESETS = listOf(
    "101" to "Colombia",
    "103" to "Español",
    "105" to "Cine",
    "107" to "Cristiano",
    "108" to "Kids",
    "109" to "Deportes"
)

@Composable
internal fun UrlLockPinDialog(
    onDismiss: () -> Unit,
    onUnlocked: () -> Unit
) {
    var passwordInput by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var errorText by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = XuperSurface,
        title = {
            Text(
                text = "Acceso protegido • URLs",
                color = XuperGold,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Ingresa la clave de administrador para agregar listas M3U, códigos numéricos o películas VOD.",
                    color = XuperTextMuted,
                    fontSize = 12.sp
                )
                OutlinedTextField(
                    value = passwordInput,
                    onValueChange = {
                        passwordInput = it
                        errorText = null
                    },
                    label = { Text("Clave") },
                    singleLine = true,
                    visualTransformation = if (showPassword) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    trailingIcon = {
                        TextButton(onClick = { showPassword = !showPassword }) {
                            Text(
                                text = if (showPassword) "Ocultar" else "Ver",
                                color = XuperCyan,
                                fontSize = 11.sp
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )
                if (errorText != null) {
                    Text(
                        text = errorText.orEmpty(),
                        color = XuperRed,
                        fontSize = 11.sp
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (passwordInput.trim() == URL_ADMIN_PASSWORD) {
                        onUnlocked()
                    } else {
                        errorText = "Clave incorrecta."
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = XuperBlue,
                    contentColor = Color.White
                )
            ) {
                Text("Desbloquear", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = XuperTextMuted)
            }
        }
    )
}

@Composable
internal fun AdminUrlManagerDialog(
    savedPlaylistUrls: List<String>,
    vodEntries: List<AdminVodEntry>,
    isLockedUrl: (String) -> Boolean,
    onDismiss: () -> Unit,
    onAddPlaylist: (String, (Boolean, String?) -> Unit) -> Unit,
    onRemovePlaylist: (String) -> Unit,
    onResetCustomPlaylists: () -> Unit,
    onAddVod: (category: String, seriesName: String, title: String, streamUrl: String) -> Unit,
    onRemoveVod: (String) -> Unit
) {
    var activeTab by remember { mutableStateOf(0) } // 0 = Listas M3U, 1 = Catálogo VOD

    var urlOrCodeInput by remember { mutableStateOf("") }
    var m3uError by remember { mutableStateOf<String?>(null) }
    var isSavingM3u by remember { mutableStateOf(false) }

    val vodCategories = listOf("PELICULA", "SERIES", "CRISTIANO", "KIDS", "ANIME")
    var selectedCategory by remember { mutableStateOf("PELICULA") }
    var vodSeriesInput by remember { mutableStateOf("") }
    var vodEpisodeInput by remember { mutableStateOf("") }
    var vodUrlInput by remember { mutableStateOf("") }
    var vodError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = XuperSurface,
        title = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Gestor de URLs • HEIDER TV",
                    color = XuperCyan,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    AdminTabChip(
                        label = "Listas M3U / Códigos",
                        selected = activeTab == 0,
                        onClick = { activeTab = 0 }
                    )
                    AdminTabChip(
                        label = "Películas VOD",
                        selected = activeTab == 1,
                        onClick = { activeTab = 1 }
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (activeTab == 0) {
                    Text(
                        text = "Escribe un código numérico (ej: 101) o pega una URL http:// / https://",
                        color = XuperTextMuted,
                        fontSize = 11.sp
                    )
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        QUICK_NUMERIC_PRESETS.forEach { (code, name) ->
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(XuperCard)
                                    .border(1.dp, XuperBorder, RoundedCornerShape(6.dp))
                                    .clickable {
                                        urlOrCodeInput = code
                                        m3uError = null
                                    }
                                    .padding(horizontal = 8.dp, vertical = 4.dp)
                            ) {
                                Text(
                                    text = "$code • $name",
                                    color = XuperCyan,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }

                    OutlinedTextField(
                        value = urlOrCodeInput,
                        onValueChange = {
                            urlOrCodeInput = it
                            m3uError = null
                        },
                        label = { Text("Código (101) o URL .m3u") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )

                    if (m3uError != null) {
                        Text(m3uError.orEmpty(), color = XuperRed, fontSize = 11.sp)
                    }

                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            enabled = !isSavingM3u,
                            onClick = {
                                val clean = urlOrCodeInput.trim()
                                if (clean.isBlank()) {
                                    m3uError = "Escribe un código numérico o una URL."
                                } else {
                                    isSavingM3u = true
                                    onAddPlaylist(clean) { ok, err ->
                                        isSavingM3u = false
                                        if (ok) {
                                            urlOrCodeInput = ""
                                        } else {
                                            m3uError = err
                                        }
                                    }
                                }
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = XuperBlue,
                                contentColor = Color.White
                            )
                        ) {
                            Text(if (isSavingM3u) "Cargando..." else "Agregar", fontSize = 12.sp)
                        }
                        OutlinedButton(onClick = onResetCustomPlaylists) {
                            Text("Solo base", color = XuperTextPrimary, fontSize = 11.sp)
                        }
                    }

                    if (savedPlaylistUrls.isNotEmpty()) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Listas activas (${savedPlaylistUrls.size}):",
                            color = XuperTextMuted,
                            fontSize = 11.sp
                        )
                        savedPlaylistUrls.forEach { url ->
                            val locked = isLockedUrl(url)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(XuperCard)
                                    .padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = url,
                                    color = XuperTextPrimary,
                                    fontSize = 10.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                    modifier = Modifier.weight(1f)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                if (locked) {
                                    Text("Base", color = XuperGreen, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                                } else {
                                    Text(
                                        text = "Quitar",
                                        color = XuperRed,
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.clickable { onRemovePlaylist(url) }
                                    )
                                }
                            }
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        vodCategories.forEach { cat ->
                            AdminTabChip(
                                label = cat,
                                selected = selectedCategory == cat,
                                onClick = { selectedCategory = cat }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = vodSeriesInput,
                        onValueChange = { vodSeriesInput = it },
                        label = { Text("Título de película o serie") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = vodEpisodeInput,
                        onValueChange = { vodEpisodeInput = it },
                        label = { Text("Capítulo (ej: T1 - E1)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = vodUrlInput,
                        onValueChange = {
                            vodUrlInput = it
                            vodError = null
                        },
                        label = { Text("URL directa .mp4 o .m3u8") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    if (vodError != null) {
                        Text(vodError.orEmpty(), color = XuperRed, fontSize = 11.sp)
                    }
                    Button(
                        onClick = {
                            val title = vodSeriesInput.trim()
                            val ep = vodEpisodeInput.trim().ifBlank { "Completa" }
                            val link = vodUrlInput.trim()
                            if (title.isBlank() || link.isBlank()) {
                                vodError = "Completa el título y la URL del video."
                            } else {
                                onAddVod(selectedCategory, title, ep, link)
                                vodEpisodeInput = ""
                                vodUrlInput = ""
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = XuperGold,
                            contentColor = XuperBg
                        ),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Guardar en catálogo", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                    }

                    if (vodEntries.isNotEmpty()) {
                        Text(
                            text = "Guardados (${vodEntries.size}):",
                            color = XuperTextMuted,
                            fontSize = 11.sp
                        )
                        vodEntries.forEach { entry ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(XuperCard)
                                    .padding(horizontal = 8.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${entry.seriesName} • ${entry.title}",
                                        color = XuperTextPrimary,
                                        fontSize = 11.sp,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(entry.category, color = XuperCyan, fontSize = 9.sp)
                                }
                                Text(
                                    text = "Borrar",
                                    color = XuperRed,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.clickable { onRemoveVod(entry.id) }
                                )
                            }
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Cerrar", color = XuperCyan, fontWeight = FontWeight.Bold)
            }
        }
    )
}

@Composable
private fun AdminTabChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (selected) XuperBlue else XuperCard)
            .border(
                width = 1.dp,
                color = if (selected) XuperCyan else XuperBorder,
                shape = RoundedCornerShape(8.dp)
            )
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 5.dp)
    ) {
        Text(
            text = label,
            color = if (selected) Color.White else XuperTextPrimary,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
