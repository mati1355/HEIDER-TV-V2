package com.heider.tv.ui

import android.widget.Toast
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.heider.tv.R
import com.heider.tv.data.TvRepository
import com.heider.tv.data.local.ChannelEntity
import kotlinx.coroutines.launch

private val BackgroundDark = Color(0xFF060E1A)
private val SurfaceDark = Color(0xFF0D1B2E)
private val CardDark = Color(0xFF13263E)
private val CardSelected = Color(0xFF193554)
private val BorderSubtle = Color(0xFF203A59)
private val AccentCyan = Color(0xFF38BDF8)
private val AccentCyanDark = Color(0xFF0284C7)
private val TextPrimary = Color(0xFFF8FAFC)
private val TextSecondary = Color(0xFF94A3B8)
private val StarGold = Color(0xFFFACC15)
private val ErrorRed = Color(0xFFF87171)

private const val CAT_ALL = "Todos"
private const val CAT_FAVORITES = "Favoritos"
private const val CAT_RECENTS = "Recientes"

private data class CategoryItem(
    val name: String,
    val count: Int
)

private val HeiderDarkColorScheme = darkColorScheme(
    primary = AccentCyan,
    onPrimary = BackgroundDark,
    secondary = AccentCyanDark,
    onSecondary = TextPrimary,
    background = BackgroundDark,
    onBackground = TextPrimary,
    surface = SurfaceDark,
    onSurface = TextPrimary,
    error = ErrorRed
)

@Composable
fun HeiderTvTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = HeiderDarkColorScheme,
        content = content
    )
}

@Composable
fun HeiderTvApp(repository: TvRepository) {
    val isLoggedIn by repository.isLoggedIn.collectAsState(initial = null)
    val hasUser by repository.hasUser.collectAsState(initial = false)
    val savedUsername by repository.username.collectAsState(initial = "")
    val savedPlaylistUrl by repository.playlistUrl.collectAsState(initial = "")

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = BackgroundDark
    ) {
        when (isLoggedIn) {
            null -> {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = AccentCyan)
                }
            }

            false -> {
                AuthScreen(
                    hasUser = hasUser,
                    initialUsername = savedUsername,
                    repository = repository
                )
            }

            true -> {
                MainThreeColumnScreen(
                    username = savedUsername,
                    savedPlaylistUrl = savedPlaylistUrl,
                    repository = repository
                )
            }
        }
    }
}

@Composable
private fun AuthScreen(
    hasUser: Boolean,
    initialUsername: String,
    repository: TvRepository
) {
    val scope = rememberCoroutineScope()
    var isRegisterMode by remember(hasUser) { mutableStateOf(!hasUser) }
    var usernameInput by remember(initialUsername) { mutableStateOf(initialUsername) }
    var passwordInput by remember { mutableStateOf("") }
    var confirmPasswordInput by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    var isBusy by remember { mutableStateOf(false) }
    var errorMessage by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark)
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 420.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(16.dp))
                .background(SurfaceDark)
                .border(1.dp, BorderSubtle, RoundedCornerShape(16.dp))
                .padding(horizontal = 24.dp, vertical = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_heider_tv),
                contentDescription = "HEIDER TV",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(12.dp))
            )
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = if (isRegisterMode) "Crear acceso local" else "Iniciar sesión",
                color = TextPrimary,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Autenticación local protegida con SHA-256",
                color = TextSecondary,
                fontSize = 12.sp
            )

            Spacer(modifier = Modifier.height(14.dp))

            OutlinedTextField(
                value = usernameInput,
                onValueChange = {
                    usernameInput = it
                    errorMessage = null
                },
                label = { Text("Usuario") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedTextField(
                value = passwordInput,
                onValueChange = {
                    passwordInput = it
                    errorMessage = null
                },
                label = { Text("Contraseña") },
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
                            fontSize = 12.sp,
                            color = AccentCyan
                        )
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )

            if (isRegisterMode) {
                Spacer(modifier = Modifier.height(10.dp))
                OutlinedTextField(
                    value = confirmPasswordInput,
                    onValueChange = {
                        confirmPasswordInput = it
                        errorMessage = null
                    },
                    label = { Text("Confirmar contraseña") },
                    singleLine = true,
                    visualTransformation = if (showPassword) {
                        VisualTransformation.None
                    } else {
                        PasswordVisualTransformation()
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            if (errorMessage != null) {
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = errorMessage.orEmpty(),
                    color = ErrorRed,
                    fontSize = 12.sp
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            Button(
                enabled = !isBusy,
                onClick = {
                    scope.launch {
                        isBusy = true
                        errorMessage = null
                        val result = if (isRegisterMode) {
                            if (passwordInput != confirmPasswordInput) {
                                Result.failure(IllegalArgumentException("Las contraseñas no coinciden."))
                            } else {
                                repository.register(usernameInput, passwordInput)
                            }
                        } else {
                            repository.login(usernameInput, passwordInput)
                        }
                        result.onFailure { err ->
                            errorMessage = err.message ?: "No se pudo validar el acceso."
                        }
                        isBusy = false
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = AccentCyan,
                    contentColor = BackgroundDark
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(44.dp)
            ) {
                if (isBusy) {
                    CircularProgressIndicator(
                        color = BackgroundDark,
                        strokeWidth = 2.dp,
                        modifier = Modifier.size(20.dp)
                    )
                } else {
                    Text(
                        text = if (isRegisterMode) "Guardar y entrar" else "Entrar",
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if (hasUser) {
                Spacer(modifier = Modifier.height(6.dp))
                TextButton(
                    onClick = {
                        isRegisterMode = !isRegisterMode
                        errorMessage = null
                        confirmPasswordInput = ""
                    }
                ) {
                    Text(
                        text = if (isRegisterMode) {
                            "Volver a iniciar sesión"
                        } else {
                            "Reemplazar cuenta local"
                        },
                        color = AccentCyan,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}

@Composable
private fun MainThreeColumnScreen(
    username: String,
    savedPlaylistUrl: String,
    repository: TvRepository
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val allChannels by repository.allChannels.collectAsState(initial = emptyList())
    val dbCategories by repository.categories.collectAsState(initial = emptyList())
    val favorites by repository.favorites.collectAsState(initial = emptyList())
    val recents by repository.recents.collectAsState(initial = emptyList())

    var selectedCategory by remember { mutableStateOf(CAT_ALL) }
    var searchQuery by remember { mutableStateOf("") }
    var activeChannelKey by remember { mutableStateOf<Pair<String, String>?>(null) }
    var isFullscreen by remember { mutableStateOf(false) }
    var showPlaylistDialog by remember { mutableStateOf(false) }
    var isRefreshing by remember { mutableStateOf(false) }

    val categoryItems = remember(allChannels, dbCategories, favorites, recents) {
        val countsByGroup = allChannels.groupingBy { it.category }.eachCount()
        buildList {
            add(CategoryItem(CAT_ALL, allChannels.size))
            add(CategoryItem(CAT_FAVORITES, favorites.size))
            add(CategoryItem(CAT_RECENTS, recents.size))
            dbCategories.forEach { group ->
                add(CategoryItem(group, countsByGroup[group] ?: 0))
            }
        }
    }

    val filteredChannels = remember(selectedCategory, searchQuery, allChannels, favorites, recents) {
        val baseList = when (selectedCategory) {
            CAT_ALL -> allChannels
            CAT_FAVORITES -> favorites
            CAT_RECENTS -> recents
            else -> allChannels.filter { it.category == selectedCategory }
        }
        val q = searchQuery.trim()
        if (q.isEmpty()) {
            baseList
        } else {
            baseList.filter {
                it.name.contains(q, ignoreCase = true) ||
                    it.category.contains(q, ignoreCase = true)
            }
        }
    }

    val activeChannel = remember(allChannels, activeChannelKey) {
        activeChannelKey?.let { key ->
            allChannels.firstOrNull { it.streamUrl == key.first && it.category == key.second }
        }
    }

    if (isFullscreen && activeChannel != null) {
        Box(modifier = Modifier.fillMaxSize()) {
            PlayerPane(
                streamUrl = activeChannel.streamUrl,
                channelTitle = activeChannel.name,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xB3060E1A))
                    .border(1.dp, BorderSubtle, RoundedCornerShape(8.dp))
                    .clickable { isFullscreen = false }
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "Volver a la lista",
                    color = TextPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium
                )
            }
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundDark)
    ) {
        // Barra superior
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(SurfaceDark)
                .padding(horizontal = 10.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_heider_tv),
                contentDescription = "HEIDER TV",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size(30.dp)
                    .clip(RoundedCornerShape(6.dp))
            )
            Column {
                Text(
                    text = "HEIDER TV",
                    color = AccentCyan,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold
                )
                if (username.isNotBlank()) {
                    Text(
                        text = username,
                        color = TextSecondary,
                        fontSize = 10.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.width(6.dp))

            // Buscador compacto
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(34.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(CardDark)
                    .border(1.dp, BorderSubtle, RoundedCornerShape(8.dp))
                    .padding(horizontal = 10.dp),
                contentAlignment = Alignment.CenterStart
            ) {
                if (searchQuery.isEmpty()) {
                    Text(
                        text = "Buscar canal...",
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                }
                BasicTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    singleLine = true,
                    textStyle = TextStyle(color = TextPrimary, fontSize = 12.sp),
                    cursorBrush = SolidColor(AccentCyan),
                    modifier = Modifier.fillMaxWidth()
                )
            }

            TopBarActionButton(
                label = "Lista M3U",
                accent = true,
                onClick = { showPlaylistDialog = true }
            )

            TopBarActionButton(
                label = if (isRefreshing) "..." else "Recargar",
                enabled = !isRefreshing && savedPlaylistUrl.isNotBlank(),
                onClick = {
                    scope.launch {
                        isRefreshing = true
                        val res = repository.refreshPlaylist(savedPlaylistUrl)
                        isRefreshing = false
                        res.onSuccess { count ->
                            Toast.makeText(
                                context,
                                "Lista actualizada: $count canales",
                                Toast.LENGTH_SHORT
                            ).show()
                        }.onFailure { err ->
                            Toast.makeText(
                                context,
                                err.message ?: "Error al recargar la lista",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                }
            )

            TopBarActionButton(
                label = "Salir",
                onClick = { scope.launch { repository.logout() } }
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(BorderSubtle)
        )

        // Interfaz horizontal de 3 columnas
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            // Columna 1: Categorías
            Column(
                modifier = Modifier
                    .weight(0.22f)
                    .fillMaxHeight()
                    .background(SurfaceDark)
            ) {
                Text(
                    text = "CATEGORÍAS",
                    color = TextSecondary,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                )
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    items(categoryItems, key = { it.name }) { item ->
                        CategoryRow(
                            item = item,
                            isSelected = selectedCategory == item.name,
                            onClick = { selectedCategory = item.name }
                        )
                    }
                }
            }

            Box(
                modifier = Modifier
                    .width(1.dp)
                    .fillMaxHeight()
                    .background(BorderSubtle)
            )

            // Columna 2: Canales
            Column(
                modifier = Modifier
                    .weight(0.32f)
                    .fillMaxHeight()
                    .background(BackgroundDark)
            ) {
                Text(
                    text = "${selectedCategory.uppercase()} (${filteredChannels.size})",
                    color = TextSecondary,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                )

                if (filteredChannels.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = if (allChannels.isEmpty()) {
                                "Sin canales todavía.\nToca \"Lista M3U\" para cargar tu lista."
                            } else {
                                "No hay canales en esta vista."
                            },
                            color = TextSecondary,
                            fontSize = 12.sp
                        )
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        items(
                            items = filteredChannels,
                            key = { "${it.category}|${it.streamUrl}" }
                        ) { channel ->
                            val isActive = activeChannelKey == (channel.streamUrl to channel.category)
                            ChannelRow(
                                channel = channel,
                                isSelected = isActive,
                                onSelect = {
                                    activeChannelKey = channel.streamUrl to channel.category
                                    scope.launch { repository.markWatched(channel) }
                                },
                                onToggleFavorite = {
                                    scope.launch { repository.toggleFavorite(channel) }
                                }
                            )
                        }
                    }
                }
            }

            Box(
                modifier = Modifier
                    .width(1.dp)
                    .fillMaxHeight()
                    .background(BorderSubtle)
            )

            // Columna 3: Reproductor e información
            Column(
                modifier = Modifier
                    .weight(0.46f)
                    .fillMaxHeight()
                    .background(Color.Black)
            ) {
                PlayerPane(
                    streamUrl = activeChannel?.streamUrl,
                    channelTitle = activeChannel?.name.orEmpty(),
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                )

                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(1.dp)
                        .background(BorderSubtle)
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(SurfaceDark)
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = activeChannel?.name ?: "Ningún canal activo",
                            color = TextPrimary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = activeChannel?.category ?: "Listo para reproducir",
                            color = TextSecondary,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    if (activeChannel != null) {
                        TopBarActionButton(
                            label = if (activeChannel.isFavorite) "★ Fav" else "☆ Fav",
                            onClick = { scope.launch { repository.toggleFavorite(activeChannel) } }
                        )
                        TopBarActionButton(
                            label = "Pantalla",
                            accent = true,
                            onClick = { isFullscreen = true }
                        )
                    }
                }
            }
        }
    }

    if (showPlaylistDialog) {
        PlaylistDialog(
            initialUrl = savedPlaylistUrl,
            repository = repository,
            onDismiss = { showPlaylistDialog = false },
            onLoaded = { count ->
                showPlaylistDialog = false
                Toast.makeText(
                    context,
                    "Se cargaron $count canales.",
                    Toast.LENGTH_SHORT
                ).show()
            },
            onCleared = {
                activeChannelKey = null
                isFullscreen = false
                showPlaylistDialog = false
                Toast.makeText(
                    context,
                    "Lista local borrada.",
                    Toast.LENGTH_SHORT
                ).show()
            }
        )
    }
}

@Composable
private fun CategoryRow(
    item: CategoryItem,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }
    val bgColor = when {
        isSelected -> CardSelected
        isFocused -> CardDark
        else -> Color.Transparent
    }
    val borderColor = when {
        isFocused -> AccentCyan
        isSelected -> AccentCyanDark
        else -> Color.Transparent
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(bgColor)
            .border(1.dp, borderColor, RoundedCornerShape(8.dp))
            .onFocusChanged { isFocused = it.isFocused }
            .clickable(onClick = onClick)
            .focusable()
            .padding(horizontal = 10.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = item.name,
            color = if (isSelected) AccentCyan else TextPrimary,
            fontSize = 12.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = item.count.toString(),
            color = TextSecondary,
            fontSize = 11.sp
        )
    }
}

@Composable
private fun ChannelRow(
    channel: ChannelEntity,
    isSelected: Boolean,
    onSelect: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }
    val bgColor = when {
        isSelected -> CardSelected
        isFocused -> CardDark
        else -> SurfaceDark
    }
    val borderColor = when {
        isFocused -> AccentCyan
        isSelected -> AccentCyanDark
        else -> BorderSubtle
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(bgColor)
            .border(1.dp, borderColor, RoundedCornerShape(8.dp))
            .onFocusChanged { isFocused = it.isFocused }
            .clickable(onClick = onSelect)
            .focusable()
            .padding(horizontal = 8.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(34.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(CardDark),
            contentAlignment = Alignment.Center
        ) {
            val initials = channel.name.trim().take(2).uppercase().ifEmpty { "TV" }
            Text(
                text = initials,
                color = AccentCyan,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold
            )
            if (channel.logoUrl.isNotBlank()) {
                AsyncImage(
                    model = channel.logoUrl,
                    contentDescription = channel.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = channel.name,
                color = if (isSelected) AccentCyan else TextPrimary,
                fontSize = 12.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = channel.category,
                color = TextSecondary,
                fontSize = 10.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .clickable(onClick = onToggleFavorite)
                .padding(horizontal = 6.dp, vertical = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (channel.isFavorite) "★" else "☆",
                color = if (channel.isFavorite) StarGold else TextSecondary,
                fontSize = 16.sp
            )
        }
    }
}

@Composable
private fun TopBarActionButton(
    label: String,
    accent: Boolean = false,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }
    val bgColor = when {
        !enabled -> CardDark.copy(alpha = 0.4f)
        accent -> AccentCyan
        else -> CardDark
    }
    val textColor = when {
        !enabled -> TextSecondary
        accent -> BackgroundDark
        else -> TextPrimary
    }
    val borderColor = if (isFocused) AccentCyan else BorderSubtle

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(bgColor)
            .border(1.dp, borderColor, RoundedCornerShape(8.dp))
            .onFocusChanged { isFocused = it.isFocused }
            .clickable(enabled = enabled, onClick = onClick)
            .focusable(enabled = enabled)
            .padding(horizontal = 10.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = textColor,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1
        )
    }
}

@Composable
private fun PlaylistDialog(
    initialUrl: String,
    repository: TvRepository,
    onDismiss: () -> Unit,
    onLoaded: (Int) -> Unit,
    onCleared: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var urlInput by remember(initialUrl) { mutableStateOf(initialUrl) }
    var isLoading by remember { mutableStateOf(false) }
    var errorText by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = { if (!isLoading) onDismiss() },
        containerColor = SurfaceDark,
        title = {
            Text(
                text = "Cargar lista M3U",
                color = TextPrimary,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Pega la dirección http:// o https:// de tu lista M3U o M3U8.",
                    color = TextSecondary,
                    fontSize = 12.sp
                )
                OutlinedTextField(
                    value = urlInput,
                    onValueChange = {
                        urlInput = it
                        errorText = null
                    },
                    label = { Text("URL de la lista") },
                    singleLine = true,
                    enabled = !isLoading,
                    modifier = Modifier.fillMaxWidth()
                )
                if (errorText != null) {
                    Text(
                        text = errorText.orEmpty(),
                        color = ErrorRed,
                        fontSize = 12.sp
                    )
                }
                if (isLoading) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CircularProgressIndicator(
                            color = AccentCyan,
                            strokeWidth = 2.dp,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Descargando canales...",
                            color = TextSecondary,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !isLoading,
                onClick = {
                    scope.launch {
                        isLoading = true
                        errorText = null
                        val result = repository.refreshPlaylist(urlInput)
                        isLoading = false
                        result.onSuccess { count ->
                            onLoaded(count)
                        }.onFailure { err ->
                            errorText = err.message ?: "No se pudo descargar la lista."
                        }
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = AccentCyan,
                    contentColor = BackgroundDark
                )
            ) {
                Text("Cargar", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedButton(
                    enabled = !isLoading,
                    onClick = {
                        scope.launch {
                            isLoading = true
                            repository.clearChannels()
                            isLoading = false
                            onCleared()
                        }
                    }
                ) {
                    Text("Borrar", color = ErrorRed)
                }
                TextButton(
                    enabled = !isLoading,
                    onClick = onDismiss
                ) {
                    Text("Cerrar", color = TextSecondary)
                }
            }
        }
    )
}
