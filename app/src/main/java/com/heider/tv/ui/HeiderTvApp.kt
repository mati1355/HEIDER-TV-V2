package com.heider.tv.ui

import android.widget.Toast
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.CircleShape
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
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.heider.tv.R
import com.heider.tv.data.TvRepository
import com.heider.tv.data.local.ChannelEntity
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin

private const val FIXED_USERNAME = "Heidertv"
private const val FIXED_PASSWORD = "Heidertv2027"

private val GOD_MESSAGES = listOf(
    "Que la paz de Dios guarde hoy tu corazón y el de tu familia. No temas ante las dificultades, porque nunca caminas solo.",
    "Dios renueva tus fuerzas cada mañana. Confía en Su tiempo perfecto, porque lo que hoy parece difícil mañana será testimonio.",
    "Aunque el camino se sienta pesado, la gracia de Dios te sostiene. Entrega tus preocupaciones en oración y descansa en Su amor.",
    "Que la bendición de Dios llene tu hogar de salud, armonía y alegría. Agradece lo que hoy tienes y espera con fe lo que viene.",
    "Cuando sientas que no puedes más, recuerda que para Dios nada es imposible. Mantén firme tu fe y sigue adelante con valor.",
    "Cada nuevo día es una muestra del amor y la misericordia de Dios. Camina con humildad, haz el bien y confía siempre en Su guía.",
    "Dios escucha cada oración sincera, incluso las que nacen en silencio. Guarda la calma, porque Él siempre obra a tu favor."
)

private data class PresetPlaylist(
    val label: String,
    val url: String
)

private val DEFAULT_PLAYLIST_URLS = listOf(
    "https://raw.githubusercontent.com/Free-TV/IPTV/master/playlist.m3u8",
    "https://iptv-org.github.io/iptv/countries/co.m3u",
    "https://raw.githubusercontent.com/BuddyChewChew/pluto/refs/heads/main/pluto_mx.m3u",
    "https://iptv-org.github.io/iptv/categories/movies.m3u",
    "https://iptv-org.github.io/iptv/categories/series.m3u"
)

private val PRESET_PLAYLISTS = listOf(
    PresetPlaylist("Todos los países", "https://iptv-org.github.io/iptv/index.country.m3u"),
    PresetPlaylist("Free-TV Mundial", "https://raw.githubusercontent.com/Free-TV/IPTV/master/playlist.m3u8"),
    PresetPlaylist("Pluto Español", "https://raw.githubusercontent.com/BuddyChewChew/pluto/refs/heads/main/pluto_mx.m3u"),
    PresetPlaylist("Pluto Mundial", "https://raw.githubusercontent.com/BuddyChewChew/pluto/refs/heads/main/pluto_all.m3u"),
    PresetPlaylist("Películas", "https://iptv-org.github.io/iptv/categories/movies.m3u"),
    PresetPlaylist("Series/Novelas", "https://iptv-org.github.io/iptv/categories/series.m3u"),
    PresetPlaylist("Español (Todo)", "https://iptv-org.github.io/iptv/languages/spa.m3u"),
    PresetPlaylist("Colombia", "https://iptv-org.github.io/iptv/countries/co.m3u"),
    PresetPlaylist("Fútbol/Deportes", "https://iptv-org.github.io/iptv/categories/sports.m3u"),
    PresetPlaylist("Cristiano/Jesús", "https://iptv-org.github.io/iptv/categories/religious.m3u")
)

private val BackgroundDark = Color(0xFF060E1A)
private val SurfaceDark = Color(0xFF0D1B2E)
private val CardDark = Color(0xFF13263E)
private val CardSelected = Color(0xFF193554)
private val BorderSubtle = Color(0xFF203A59)
private val AccentCyan = Color(0xFF38BDF8)
private val AccentCyanDark = Color(0xFF0284C7)
private val AccentGreen = Color(0xFF22C55E)
private val AccentOrange = Color(0xFFF97316)
private val StarGold = Color(0xFFFACC15)
private val TextPrimary = Color(0xFFF8FAFC)
private val TextSecondary = Color(0xFF94A3B8)
private val ErrorRed = Color(0xFFF87171)

private val MOVIE_KEYWORDS = listOf("movie", "pelicula", "película", "cine", "film", "cinema")
private val SERIES_KEYWORDS = listOf("series", "serie", "novela", "telenovela", "drama", "sitcom")
private val KIDS_KEYWORDS = listOf(
    "kids", "infantil", "niño", "nino", "cartoon", "junior", "nickelodeon", "disney", "nick"
)
private val ANIME_KEYWORDS = listOf(
    "anime", "animation", "animación", "animacion", "manga", "otaku"
)

private enum class SidebarSection(val label: String) {
    TV("TV"),
    GRATIS("GRATIS"),
    DESTACADOS("DESTACADOS"),
    PELICULA("PELICULA"),
    SERIES("SERIES"),
    KIDS("KIDS"),
    ANIME("ANIME"),
    EXPLORAR("EXPLORAR")
}

private enum class TopIconType {
    SEARCH, FAVORITES, RECENTS, REFRESH, PROFILE
}

private sealed class ViewMode {
    data class Section(val section: SidebarSection) : ViewMode()
    object Favorites : ViewMode()
    object Recents : ViewMode()
    data class RawCategory(val name: String) : ViewMode()
}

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
    val savedPlaylistUrls by repository.playlistUrls.collectAsState(initial = emptyList())
    val scope = rememberCoroutineScope()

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
                    onLoginSuccess = {
                        scope.launch {
                            repository.setFixedLoggedIn(FIXED_USERNAME)
                        }
                    }
                )
            }

            true -> {
                MainThreeColumnScreen(
                    username = FIXED_USERNAME,
                    savedPlaylistUrls = savedPlaylistUrls,
                    repository = repository,
                    onLogout = {
                        scope.launch {
                            repository.logoutFixed()
                        }
                    }
                )
            }
        }
    }
}

@Composable
private fun AuthScreen(
    onLoginSuccess: () -> Unit
) {
    var usernameInput by rememberSaveable { mutableStateOf("") }
    var passwordInput by rememberSaveable { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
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
                text = "Iniciar sesión",
                color = TextPrimary,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(6.dp))
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(AccentGreen.copy(alpha = 0.14f))
                    .border(1.dp, AccentGreen.copy(alpha = 0.6f), RoundedCornerShape(12.dp))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "Esta app es totalmente gratis",
                    color = AccentGreen,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Ingresa tu usuario y contraseña para entrar a HEIDER TV",
                color = TextSecondary,
                fontSize = 12.sp,
                textAlign = TextAlign.Center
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
                onClick = {
                    val cleanUser = usernameInput.trim()
                    val cleanPass = passwordInput.trim()
                    when {
                        cleanUser.isEmpty() || cleanPass.isEmpty() -> {
                            errorMessage = "Escribe el usuario y la contraseña."
                        }
                        cleanUser.equals(FIXED_USERNAME, ignoreCase = true) &&
                            cleanPass == FIXED_PASSWORD -> {
                            onLoginSuccess()
                        }
                        else -> {
                            errorMessage = "Usuario o contraseña incorrectos."
                        }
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
                Text(
                    text = "Entrar",
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = "Que Dios bendiga tu hogar hoy y siempre.",
                color = StarGold,
                fontSize = 11.sp,
                fontStyle = FontStyle.Italic,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun MainThreeColumnScreen(
    username: String,
    savedPlaylistUrls: List<String>,
    repository: TvRepository,
    onLogout: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    val allChannels by repository.allChannels.collectAsState(initial = emptyList())
    val dbCategories by repository.categories.collectAsState(initial = emptyList())
    val favorites by repository.favorites.collectAsState(initial = emptyList())
    val recents by repository.recents.collectAsState(initial = emptyList())

    var viewMode by remember { mutableStateOf<ViewMode>(ViewMode.Section(SidebarSection.TV)) }
    var searchQuery by remember { mutableStateOf("") }
    var isSearchOpen by remember { mutableStateOf(false) }
    var activeChannelKey by remember { mutableStateOf<Pair<String, String>?>(null) }
    var isFullscreen by remember { mutableStateOf(false) }
    var showPlaylistDialog by remember { mutableStateOf(false) }
    var showProfileDialog by remember { mutableStateOf(false) }
    var showWelcomeNotice by rememberSaveable { mutableStateOf(true) }
    var messageIndex by rememberSaveable {
        mutableIntStateOf(
            ((System.currentTimeMillis() / 1000L) % GOD_MESSAGES.size.toLong())
                .toInt()
                .coerceIn(0, GOD_MESSAGES.lastIndex)
        )
    }
    var isRefreshing by remember { mutableStateOf(false) }
    var isAutoLoadingDefaults by remember { mutableStateOf(false) }
    var currentClock by remember { mutableStateOf(formatCurrentTime()) }

    LaunchedEffect(Unit) {
        isAutoLoadingDefaults = true
        val result = repository.ensureDefaultPlaylistsLoaded(DEFAULT_PLAYLIST_URLS)
        isAutoLoadingDefaults = false
        result?.onSuccess { summary ->
            Toast.makeText(
                context,
                "Canales gratis cargados: ${summary.totalCount}",
                Toast.LENGTH_SHORT
            ).show()
        }?.onFailure { err ->
            Toast.makeText(
                context,
                err.message ?: "No se pudieron cargar las listas iniciales",
                Toast.LENGTH_SHORT
            ).show()
        }
    }

    LaunchedEffect(Unit) {
        while (true) {
            currentClock = formatCurrentTime()
            delay(15_000L)
        }
    }

    val rawCategoryItems = remember(allChannels, dbCategories) {
        val countsByGroup = allChannels.groupingBy { it.category }.eachCount()
        dbCategories.map { group ->
            CategoryItem(name = group, count = countsByGroup[group] ?: 0)
        }
    }

    val isExploreDirectory = viewMode is ViewMode.Section &&
        (viewMode as ViewMode.Section).section == SidebarSection.EXPLORAR &&
        searchQuery.isBlank()

    val filteredChannels = remember(viewMode, searchQuery, allChannels, favorites, recents) {
        val q = searchQuery.trim()
        if (q.isNotEmpty()) {
            allChannels.filter {
                it.name.contains(q, ignoreCase = true) ||
                    it.category.contains(q, ignoreCase = true)
            }
        } else {
            when (val mode = viewMode) {
                is ViewMode.Favorites -> favorites
                is ViewMode.Recents -> recents
                is ViewMode.RawCategory -> allChannels.filter { it.category == mode.name }
                is ViewMode.Section -> when (mode.section) {
                    SidebarSection.TV -> allChannels
                    SidebarSection.GRATIS -> allChannels.filter {
                        !it.name.contains("not 24/7", ignoreCase = true)
                    }
                    SidebarSection.DESTACADOS -> favorites
                    SidebarSection.PELICULA -> allChannels.filter { it.matchesKeywords(MOVIE_KEYWORDS) }
                    SidebarSection.SERIES -> allChannels.filter { it.matchesKeywords(SERIES_KEYWORDS) }
                    SidebarSection.KIDS -> allChannels.filter { it.matchesKeywords(KIDS_KEYWORDS) }
                    SidebarSection.ANIME -> allChannels.filter { it.matchesKeywords(ANIME_KEYWORDS) }
                    SidebarSection.EXPLORAR -> emptyList()
                }
            }
        }
    }

    val rightPanelTitle = remember(viewMode, searchQuery, filteredChannels.size, rawCategoryItems.size) {
        if (searchQuery.isNotBlank()) {
            "BUSQUEDA (${filteredChannels.size})"
        } else if (isExploreDirectory) {
            "EXPLORAR (${rawCategoryItems.size})"
        } else {
            val base = when (val mode = viewMode) {
                is ViewMode.Favorites -> "FAVORITOS"
                is ViewMode.Recents -> "RECIENTES"
                is ViewMode.RawCategory -> mode.name.uppercase()
                is ViewMode.Section -> mode.section.label
            }
            "$base (${filteredChannels.size})"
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
                isFullscreen = true,
                onToggleFullscreen = { isFullscreen = false },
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
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_heider_tv),
                contentDescription = "HEIDER TV",
                contentScale = ContentScale.Fit,
                modifier = Modifier
                    .size(28.dp)
                    .clip(RoundedCornerShape(6.dp))
            )
            Text(
                text = "HEIDER TV",
                color = AccentCyan,
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1
            )

            TopPillButton(
                label = "Lista M3U",
                onClick = { showPlaylistDialog = true }
            )

            if (isSearchOpen) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(32.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(CardDark)
                        .border(1.dp, AccentCyan, RoundedCornerShape(16.dp))
                        .padding(horizontal = 12.dp),
                    contentAlignment = Alignment.CenterStart
                ) {
                    if (searchQuery.isEmpty()) {
                        Text(
                            text = "Buscar en todos los canales...",
                            color = TextSecondary,
                            fontSize = 11.sp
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
                Text(
                    text = "✕",
                    color = TextSecondary,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clip(CircleShape)
                        .clickable {
                            searchQuery = ""
                            isSearchOpen = false
                        }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                )
            } else {
                Spacer(modifier = Modifier.weight(1f))
            }

            if (!isSearchOpen) {
                TopIconButton(
                    icon = TopIconType.SEARCH,
                    isActive = searchQuery.isNotBlank(),
                    onClick = { isSearchOpen = true }
                )
            }

            TopIconButton(
                icon = TopIconType.FAVORITES,
                isActive = viewMode is ViewMode.Favorites,
                activeColor = StarGold,
                onClick = {
                    searchQuery = ""
                    viewMode = ViewMode.Favorites
                }
            )

            TopIconButton(
                icon = TopIconType.RECENTS,
                isActive = viewMode is ViewMode.Recents,
                onClick = {
                    searchQuery = ""
                    viewMode = ViewMode.Recents
                }
            )

            TopIconButton(
                icon = TopIconType.REFRESH,
                isActive = isRefreshing || isAutoLoadingDefaults,
                enabled = !isRefreshing && !isAutoLoadingDefaults && savedPlaylistUrls.isNotEmpty(),
                onClick = {
                    scope.launch {
                        isRefreshing = true
                        val res = repository.refreshAllPlaylists()
                        isRefreshing = false
                        res.onSuccess { summary ->
                            val msg = if (summary.failedUrls.isEmpty()) {
                                "Listas actualizadas: ${summary.totalCount} canales"
                            } else {
                                "Actualizado (${summary.totalCount} canales). Fallaron ${summary.failedUrls.size} lista(s)."
                            }
                            Toast.makeText(context, msg, Toast.LENGTH_SHORT).show()
                        }.onFailure { err ->
                            Toast.makeText(
                                context,
                                err.message ?: "Error al recargar las listas",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                }
            )

            TopIconButton(
                icon = TopIconType.PROFILE,
                isActive = showProfileDialog,
                onClick = { showProfileDialog = true }
            )

            Box(
                modifier = Modifier
                    .width(1.dp)
                    .height(18.dp)
                    .background(BorderSubtle)
            )

            Text(
                text = currentClock,
                color = TextPrimary,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(1.dp)
                .background(BorderSubtle)
        )

        // Distribución de 3 columnas: Menú | Reproductor grande | Canales
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
        ) {
            LazyColumn(
                modifier = Modifier
                    .weight(0.18f)
                    .fillMaxHeight()
                    .background(SurfaceDark),
                contentPadding = PaddingValues(horizontal = 6.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                items(SidebarSection.values()) { section ->
                    val isSelected = when (val mode = viewMode) {
                        is ViewMode.Section -> mode.section == section
                        is ViewMode.RawCategory -> section == SidebarSection.EXPLORAR
                        else -> false
                    }
                    SidebarSectionRow(
                        section = section,
                        isSelected = isSelected,
                        onClick = {
                            searchQuery = ""
                            viewMode = ViewMode.Section(section)
                        }
                    )
                }
            }

            Box(
                modifier = Modifier
                    .width(1.dp)
                    .fillMaxHeight()
                    .background(BorderSubtle)
            )

            Column(
                modifier = Modifier
                    .weight(0.54f)
                    .fillMaxHeight()
                    .background(Color.Black)
            ) {
                PlayerPane(
                    streamUrl = activeChannel?.streamUrl,
                    channelTitle = activeChannel?.name.orEmpty(),
                    isFullscreen = false,
                    onToggleFullscreen = {
                        if (activeChannel != null) isFullscreen = true
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                )

                if (activeChannel != null) {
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
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = activeChannel.name,
                                color = TextPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = activeChannel.category,
                                color = TextSecondary,
                                fontSize = 10.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                        SmallActionButton(
                            label = if (activeChannel.isFavorite) "★ Fav" else "☆ Fav",
                            onClick = { scope.launch { repository.toggleFavorite(activeChannel) } }
                        )
                        SmallActionButton(
                            label = "Pantalla",
                            accent = true,
                            onClick = { isFullscreen = true }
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

            Column(
                modifier = Modifier
                    .weight(0.28f)
                    .fillMaxHeight()
                    .background(BackgroundDark)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 8.dp, vertical = 7.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (viewMode is ViewMode.RawCategory && searchQuery.isBlank()) {
                        Text(
                            text = "←",
                            color = AccentCyan,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier
                                .clip(RoundedCornerShape(4.dp))
                                .clickable {
                                    viewMode = ViewMode.Section(SidebarSection.EXPLORAR)
                                }
                                .padding(horizontal = 4.dp)
                        )
                    }
                    Text(
                        text = rightPanelTitle,
                        color = TextSecondary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }

                if (isAutoLoadingDefaults && allChannels.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            CircularProgressIndicator(
                                color = AccentCyan,
                                strokeWidth = 2.5.dp,
                                modifier = Modifier.size(28.dp)
                            )
                            Text(
                                text = "Cargando canales gratis de todo el mundo, películas y series...",
                                color = TextSecondary,
                                fontSize = 11.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                } else if (isExploreDirectory) {
                    if (rawCategoryItems.isEmpty()) {
                        EmptyListNotice("Carga una lista M3U desde el botón superior para explorar países y categorías.")
                    } else {
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            items(rawCategoryItems, key = { it.name }) { cat ->
                                ExploreCategoryRow(
                                    item = cat,
                                    onClick = { viewMode = ViewMode.RawCategory(cat.name) }
                                )
                            }
                        }
                    }
                } else if (filteredChannels.isEmpty()) {
                    val emptyMessage = when {
                        allChannels.isEmpty() ->
                            "Sin canales todavía.\nToca \"Lista M3U\" arriba para cargar tus listas gratis."
                        viewMode is ViewMode.Favorites ->
                            "Aún no tienes favoritos.\nToca ☆ en un canal para guardarlo."
                        viewMode is ViewMode.Section &&
                            (viewMode as ViewMode.Section).section == SidebarSection.DESTACADOS ->
                            "Marca canales con ☆ para verlos aquí en Destacados."
                        else ->
                            "No hay canales para esta sección en tus listas actuales."
                    }
                    EmptyListNotice(emptyMessage)
                } else {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(horizontal = 6.dp, vertical = 4.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp)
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
        }
    }

    if (showWelcomeNotice) {
        WelcomeNoticeDialog(
            message = GOD_MESSAGES[messageIndex],
            onNextMessage = {
                messageIndex = (messageIndex + 1) % GOD_MESSAGES.size
            },
            onDismiss = { showWelcomeNotice = false }
        )
    }

    if (showPlaylistDialog) {
        PlaylistDialog(
            savedUrls = savedPlaylistUrls,
            repository = repository,
            onDismiss = { showPlaylistDialog = false },
            onMessage = { message ->
                Toast.makeText(context, message, Toast.LENGTH_SHORT).show()
            },
            onCleared = {
                activeChannelKey = null
                isFullscreen = false
                showPlaylistDialog = false
                Toast.makeText(context, "Listas locales borradas.", Toast.LENGTH_SHORT).show()
            }
        )
    }

    if (showProfileDialog) {
        ProfileDialog(
            username = username,
            playlistsCount = savedPlaylistUrls.size,
            totalChannels = allChannels.size,
            favoritesCount = favorites.size,
            onOpenNotice = {
                showProfileDialog = false
                showWelcomeNotice = true
            },
            onOpenPlaylist = {
                showProfileDialog = false
                showPlaylistDialog = true
            },
            onLogout = {
                showProfileDialog = false
                onLogout()
            },
            onDismiss = { showProfileDialog = false }
        )
    }
}

@Composable
private fun WelcomeNoticeDialog(
    message: String,
    onNextMessage: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceDark,
        title = {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_heider_tv),
                    contentDescription = "HEIDER TV",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier
                        .size(34.dp)
                        .clip(RoundedCornerShape(8.dp))
                )
                Column {
                    Text(
                        text = "AVISO IMPORTANTE",
                        color = AccentCyan,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "HEIDER TV",
                        color = TextSecondary,
                        fontSize = 11.sp
                    )
                }
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(AccentGreen.copy(alpha = 0.14f))
                        .border(1.dp, AccentGreen.copy(alpha = 0.65f), RoundedCornerShape(10.dp))
                        .padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = "ESTA APP ES TOTALMENTE GRATIS",
                        color = AccentGreen,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "No tiene cobros ni suscripciones. Si alguien te pidió dinero por ella, te engañó.",
                        color = TextPrimary,
                        fontSize = 11.sp,
                        textAlign = TextAlign.Center
                    )
                }

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(CardDark)
                        .border(1.dp, StarGold.copy(alpha = 0.55f), RoundedCornerShape(10.dp))
                        .padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "★ Un mensaje de Dios para ti ★",
                        color = StarGold,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center
                    )
                    Text(
                        text = "\"$message\"",
                        color = TextPrimary,
                        fontSize = 12.sp,
                        fontStyle = FontStyle.Italic,
                        textAlign = TextAlign.Center
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onDismiss,
                colors = ButtonDefaults.buttonColors(
                    containerColor = AccentCyan,
                    contentColor = BackgroundDark
                )
            ) {
                Text("Entrar", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onNextMessage) {
                Text("Otro mensaje", color = StarGold, fontSize = 12.sp)
            }
        }
    )
}

@Composable
private fun EmptyListNotice(message: String) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = message,
            color = TextSecondary,
            fontSize = 11.sp,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun SidebarSectionRow(
    section: SidebarSection,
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
    val contentColor = when {
        section == SidebarSection.GRATIS && isSelected -> StarGold
        isSelected -> AccentCyan
        else -> TextPrimary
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
            .padding(horizontal = 8.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        SidebarIcon(
            section = section,
            color = if (section == SidebarSection.GRATIS) AccentOrange else contentColor,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = section.label,
            color = contentColor,
            fontSize = 11.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun ExploreCategoryRow(
    item: CategoryItem,
    onClick: () -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(if (isFocused) CardDark else SurfaceDark)
            .border(1.dp, if (isFocused) AccentCyan else BorderSubtle, RoundedCornerShape(8.dp))
            .onFocusChanged { isFocused = it.isFocused }
            .clickable(onClick = onClick)
            .focusable()
            .padding(horizontal = 10.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = item.name,
            color = TextPrimary,
            fontSize = 11.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = item.count.toString(),
            color = AccentCyan,
            fontSize = 10.sp,
            fontWeight = FontWeight.Bold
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
        isSelected -> AccentCyan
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
            .padding(horizontal = 6.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(width = 40.dp, height = 30.dp)
                .clip(RoundedCornerShape(5.dp))
                .background(CardDark),
            contentAlignment = Alignment.Center
        ) {
            val initials = channel.name.trim().take(2).uppercase().ifEmpty { "TV" }
            Text(
                text = initials,
                color = AccentCyan,
                fontSize = 10.sp,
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

        Spacer(modifier = Modifier.width(7.dp))

        Text(
            text = channel.name,
            color = if (isSelected) AccentCyan else TextPrimary,
            fontSize = 11.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f)
        )

        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(4.dp))
                .clickable(onClick = onToggleFavorite)
                .padding(horizontal = 4.dp, vertical = 2.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = if (channel.isFavorite) "★" else "☆",
                color = if (channel.isFavorite) StarGold else TextSecondary,
                fontSize = 14.sp
            )
        }
    }
}

@Composable
private fun TopPillButton(
    label: String,
    onClick: () -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(if (isFocused) CardSelected else CardDark)
            .border(1.dp, if (isFocused) StarGold else BorderSubtle, RoundedCornerShape(16.dp))
            .onFocusChanged { isFocused = it.isFocused }
            .clickable(onClick = onClick)
            .focusable()
            .padding(horizontal = 12.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Text(
            text = "★",
            color = StarGold,
            fontSize = 11.sp
        )
        Text(
            text = label,
            color = TextPrimary,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1
        )
    }
}

@Composable
private fun TopIconButton(
    icon: TopIconType,
    isActive: Boolean = false,
    activeColor: Color = AccentCyan,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }
    val bgColor = when {
        !enabled -> Color.Transparent
        isActive -> CardSelected
        isFocused -> CardDark
        else -> Color(0xFF102238)
    }
    val tint = when {
        !enabled -> TextSecondary.copy(alpha = 0.45f)
        isActive -> activeColor
        isFocused -> AccentCyan
        else -> TextPrimary
    }
    Box(
        modifier = Modifier
            .size(30.dp)
            .clip(CircleShape)
            .background(bgColor)
            .border(
                width = 1.dp,
                color = if (isFocused || isActive) activeColor else Color.Transparent,
                shape = CircleShape
            )
            .onFocusChanged { isFocused = it.isFocused }
            .clickable(enabled = enabled, onClick = onClick)
            .focusable(enabled = enabled),
        contentAlignment = Alignment.Center
    ) {
        TopBarIcon(
            type = icon,
            color = tint,
            modifier = Modifier.size(16.dp)
        )
    }
}

@Composable
private fun SmallActionButton(
    label: String,
    accent: Boolean = false,
    onClick: () -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (accent) AccentCyan else CardDark)
            .border(1.dp, if (isFocused) AccentCyan else BorderSubtle, RoundedCornerShape(8.dp))
            .onFocusChanged { isFocused = it.isFocused }
            .clickable(onClick = onClick)
            .focusable()
            .padding(horizontal = 9.dp, vertical = 5.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = if (accent) BackgroundDark else TextPrimary,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1
        )
    }
}

@Composable
private fun SidebarIcon(
    section: SidebarSection,
    color: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val s = size.minDimension
        val stroke = Stroke(width = 1.7.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        when (section) {
            SidebarSection.TV -> {
                drawRoundRect(
                    color = color,
                    topLeft = Offset(s * 0.1f, s * 0.18f),
                    size = Size(s * 0.8f, s * 0.54f),
                    cornerRadius = CornerRadius(s * 0.12f, s * 0.12f),
                    style = stroke
                )
                drawLine(
                    color = color,
                    start = Offset(s * 0.34f, s * 0.82f),
                    end = Offset(s * 0.66f, s * 0.82f),
                    strokeWidth = 1.7.dp.toPx(),
                    cap = StrokeCap.Round
                )
                val play = Path().apply {
                    moveTo(s * 0.43f, s * 0.33f)
                    lineTo(s * 0.43f, s * 0.57f)
                    lineTo(s * 0.62f, s * 0.45f)
                    close()
                }
                drawPath(path = play, color = color)
            }

            SidebarSection.GRATIS -> {
                drawRoundRect(
                    color = color,
                    topLeft = Offset(s * 0.1f, s * 0.25f),
                    size = Size(s * 0.8f, s * 0.50f),
                    cornerRadius = CornerRadius(s * 0.16f, s * 0.16f),
                    style = stroke
                )
                drawCircle(color = color, radius = s * 0.1f, center = Offset(s * 0.34f, s * 0.5f))
                drawLine(
                    color = color,
                    start = Offset(s * 0.52f, s * 0.5f),
                    end = Offset(s * 0.74f, s * 0.5f),
                    strokeWidth = 1.7.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }

            SidebarSection.DESTACADOS -> {
                drawStarPath(
                    color = color,
                    center = Offset(s * 0.5f, s * 0.5f),
                    outerRadius = s * 0.42f,
                    filled = true
                )
            }

            SidebarSection.PELICULA -> {
                drawCircle(color = color, radius = s * 0.4f, center = Offset(s * 0.5f, s * 0.5f), style = stroke)
                drawCircle(color = color, radius = s * 0.08f, center = Offset(s * 0.5f, s * 0.30f))
                drawCircle(color = color, radius = s * 0.08f, center = Offset(s * 0.5f, s * 0.70f))
                drawCircle(color = color, radius = s * 0.08f, center = Offset(s * 0.30f, s * 0.5f))
                drawCircle(color = color, radius = s * 0.08f, center = Offset(s * 0.70f, s * 0.5f))
            }

            SidebarSection.SERIES -> {
                drawRoundRect(
                    color = color,
                    topLeft = Offset(s * 0.12f, s * 0.16f),
                    size = Size(s * 0.76f, s * 0.68f),
                    cornerRadius = CornerRadius(s * 0.1f, s * 0.1f),
                    style = stroke
                )
                drawLine(color, Offset(s * 0.3f, s * 0.16f), Offset(s * 0.3f, s * 0.84f), strokeWidth = 1.4.dp.toPx())
                drawLine(color, Offset(s * 0.7f, s * 0.16f), Offset(s * 0.7f, s * 0.84f), strokeWidth = 1.4.dp.toPx())
                drawLine(color, Offset(s * 0.3f, s * 0.5f), Offset(s * 0.7f, s * 0.5f), strokeWidth = 1.4.dp.toPx())
            }

            SidebarSection.KIDS -> {
                drawCircle(color = color, radius = s * 0.38f, center = Offset(s * 0.5f, s * 0.52f), style = stroke)
                drawCircle(color = color, radius = s * 0.06f, center = Offset(s * 0.37f, s * 0.44f))
                drawCircle(color = color, radius = s * 0.06f, center = Offset(s * 0.63f, s * 0.44f))
                drawArc(
                    color = color,
                    startAngle = 20f,
                    sweepAngle = 140f,
                    useCenter = false,
                    topLeft = Offset(s * 0.33f, s * 0.48f),
                    size = Size(s * 0.34f, s * 0.24f),
                    style = stroke
                )
            }

            SidebarSection.ANIME -> {
                drawCircle(color = color, radius = s * 0.14f, center = Offset(s * 0.28f, s * 0.26f), style = stroke)
                drawCircle(color = color, radius = s * 0.14f, center = Offset(s * 0.72f, s * 0.26f), style = stroke)
                drawCircle(color = color, radius = s * 0.32f, center = Offset(s * 0.5f, s * 0.56f), style = stroke)
                drawCircle(color = color, radius = s * 0.05f, center = Offset(s * 0.39f, s * 0.52f))
                drawCircle(color = color, radius = s * 0.05f, center = Offset(s * 0.61f, s * 0.52f))
            }

            SidebarSection.EXPLORAR -> {
                drawCircle(color = color, radius = s * 0.4f, center = Offset(s * 0.5f, s * 0.5f), style = stroke)
                val needle = Path().apply {
                    moveTo(s * 0.64f, s * 0.36f)
                    lineTo(s * 0.54f, s * 0.56f)
                    lineTo(s * 0.36f, s * 0.64f)
                    lineTo(s * 0.46f, s * 0.44f)
                    close()
                }
                drawPath(path = needle, color = color)
            }
        }
    }
}

@Composable
private fun TopBarIcon(
    type: TopIconType,
    color: Color,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val s = size.minDimension
        val stroke = Stroke(width = 1.7.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
        when (type) {
            TopIconType.SEARCH -> {
                drawCircle(color = color, radius = s * 0.28f, center = Offset(s * 0.44f, s * 0.44f), style = stroke)
                drawLine(
                    color = color,
                    start = Offset(s * 0.64f, s * 0.64f),
                    end = Offset(s * 0.86f, s * 0.86f),
                    strokeWidth = 1.8.dp.toPx(),
                    cap = StrokeCap.Round
                )
            }

            TopIconType.FAVORITES -> {
                drawStarPath(
                    color = color,
                    center = Offset(s * 0.5f, s * 0.5f),
                    outerRadius = s * 0.42f,
                    filled = false,
                    strokeWidth = 1.7.dp.toPx()
                )
            }

            TopIconType.RECENTS -> {
                drawCircle(color = color, radius = s * 0.38f, center = Offset(s * 0.5f, s * 0.5f), style = stroke)
                drawLine(color, Offset(s * 0.5f, s * 0.5f), Offset(s * 0.5f, s * 0.28f), strokeWidth = 1.7.dp.toPx(), cap = StrokeCap.Round)
                drawLine(color, Offset(s * 0.5f, s * 0.5f), Offset(s * 0.68f, s * 0.56f), strokeWidth = 1.7.dp.toPx(), cap = StrokeCap.Round)
            }

            TopIconType.REFRESH -> {
                drawArc(
                    color = color,
                    startAngle = 40f,
                    sweepAngle = 285f,
                    useCenter = false,
                    topLeft = Offset(s * 0.16f, s * 0.16f),
                    size = Size(s * 0.68f, s * 0.68f),
                    style = stroke
                )
                val arrow = Path().apply {
                    moveTo(s * 0.84f, s * 0.16f)
                    lineTo(s * 0.86f, s * 0.37f)
                    lineTo(s * 0.66f, s * 0.31f)
                    close()
                }
                drawPath(path = arrow, color = color)
            }

            TopIconType.PROFILE -> {
                drawCircle(color = color, radius = s * 0.18f, center = Offset(s * 0.5f, s * 0.34f), style = stroke)
                drawArc(
                    color = color,
                    startAngle = 195f,
                    sweepAngle = 150f,
                    useCenter = false,
                    topLeft = Offset(s * 0.18f, s * 0.56f),
                    size = Size(s * 0.64f, s * 0.42f),
                    style = stroke
                )
            }
        }
    }
}

private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawStarPath(
    color: Color,
    center: Offset,
    outerRadius: Float,
    filled: Boolean,
    strokeWidth: Float = 0f
) {
    val innerRadius = outerRadius * 0.45f
    val path = Path()
    for (i in 0 until 10) {
        val angle = Math.toRadians((-90 + i * 36).toDouble())
        val r = if (i % 2 == 0) outerRadius else innerRadius
        val x = center.x + (r * cos(angle)).toFloat()
        val y = center.y + (r * sin(angle)).toFloat()
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    if (filled) {
        drawPath(path = path, color = color)
    } else {
        drawPath(path = path, color = color, style = Stroke(width = strokeWidth, join = StrokeJoin.Round))
    }
}

private fun ChannelEntity.matchesKeywords(keywords: List<String>): Boolean {
    return keywords.any { kw ->
        category.contains(kw, ignoreCase = true) ||
            name.contains(kw, ignoreCase = true)
    }
}

private fun formatCurrentTime(): String {
    return SimpleDateFormat("hh:mm a", Locale.US).format(Date())
}

private fun formatUrlLabel(url: String): String {
    val clean = url.trim().trimEnd('/')
    PRESET_PLAYLISTS.firstOrNull { it.url.equals(clean, ignoreCase = true) }?.let {
        return it.label
    }
    val lastPart = clean.substringAfterLast('/').substringBefore('?')
    return lastPart.ifBlank { clean }
}

@Composable
private fun PlaylistDialog(
    savedUrls: List<String>,
    repository: TvRepository,
    onDismiss: () -> Unit,
    onMessage: (String) -> Unit,
    onCleared: () -> Unit
) {
    val scope = rememberCoroutineScope()
    var urlInput by remember { mutableStateOf("") }
    var isLoading by remember { mutableStateOf(false) }
    var statusText by remember { mutableStateOf<String?>(null) }
    var isErrorStatus by remember { mutableStateOf(false) }

    fun addUrl(targetUrl: String, clearInput: Boolean) {
        scope.launch {
            isLoading = true
            statusText = "Descargando ${formatUrlLabel(targetUrl)}..."
            isErrorStatus = false
            val result = repository.addPlaylist(targetUrl)
            isLoading = false
            result.onSuccess { summary ->
                if (clearInput) urlInput = ""
                val msg = "Agregada: ${summary.loadedCount} canales (Total: ${summary.totalCount})"
                statusText = msg
                isErrorStatus = false
                onMessage(msg)
            }.onFailure { err ->
                statusText = err.message ?: "No se pudo descargar la lista."
                isErrorStatus = true
            }
        }
    }

    AlertDialog(
        onDismissRequest = { if (!isLoading) onDismiss() },
        containerColor = SurfaceDark,
        title = {
            Text(
                text = "Listas M3U gratis",
                color = TextPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Toca cualquier botón para sumar países, películas o series gratis:",
                    color = TextSecondary,
                    fontSize = 11.sp
                )

                PRESET_PLAYLISTS.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        pair.forEach { preset ->
                            PresetChipButton(
                                label = preset.label,
                                enabled = !isLoading,
                                onClick = { addUrl(preset.url, clearInput = false) },
                                modifier = Modifier.weight(1f)
                            )
                        }
                        if (pair.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }

                OutlinedTextField(
                    value = urlInput,
                    onValueChange = {
                        urlInput = it
                        statusText = null
                    },
                    label = { Text("O pega otra URL http:// o https://") },
                    singleLine = true,
                    enabled = !isLoading,
                    modifier = Modifier.fillMaxWidth()
                )

                if (savedUrls.isNotEmpty()) {
                    Text(
                        text = "Listas activas (${savedUrls.size}):",
                        color = TextPrimary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    savedUrls.forEach { savedUrl ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(CardDark)
                                .border(1.dp, BorderSubtle, RoundedCornerShape(8.dp))
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = formatUrlLabel(savedUrl),
                                color = AccentCyan,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Text(
                                text = "✕",
                                color = ErrorRed,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .clip(CircleShape)
                                    .clickable(enabled = !isLoading) {
                                        scope.launch {
                                            repository.removePlaylistUrl(savedUrl)
                                            statusText = "Quitada. Toca Recargar todas para limpiar."
                                            isErrorStatus = false
                                        }
                                    }
                                    .padding(horizontal = 6.dp, vertical = 2.dp)
                            )
                        }
                    }

                    OutlinedButton(
                        enabled = !isLoading,
                        onClick = {
                            scope.launch {
                                isLoading = true
                                statusText = "Actualizando todas las listas..."
                                isErrorStatus = false
                                val res = repository.refreshAllPlaylists()
                                isLoading = false
                                res.onSuccess { summary ->
                                    val msg = if (summary.failedUrls.isEmpty()) {
                                        "Todo actualizado: ${summary.totalCount} canales."
                                    } else {
                                        "Actualizado (${summary.totalCount}). Fallaron ${summary.failedUrls.size}."
                                    }
                                    statusText = msg
                                    isErrorStatus = summary.failedUrls.isNotEmpty()
                                    onMessage(msg)
                                }.onFailure { err ->
                                    statusText = err.message ?: "No se pudieron actualizar las listas."
                                    isErrorStatus = true
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Recargar todas", color = AccentCyan, fontSize = 12.sp)
                    }
                }

                if (statusText != null) {
                    Text(
                        text = statusText.orEmpty(),
                        color = if (isErrorStatus) ErrorRed else AccentCyan,
                        fontSize = 11.sp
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
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Procesando canales...",
                            color = TextSecondary,
                            fontSize = 11.sp
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                enabled = !isLoading,
                onClick = { addUrl(urlInput, clearInput = true) },
                colors = ButtonDefaults.buttonColors(
                    containerColor = AccentCyan,
                    contentColor = BackgroundDark
                )
            ) {
                Text("Agregar", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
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
                    Text("Borrar todo", color = ErrorRed, fontSize = 11.sp)
                }
                TextButton(
                    enabled = !isLoading,
                    onClick = onDismiss
                ) {
                    Text("Cerrar", color = TextSecondary, fontSize = 12.sp)
                }
            }
        }
    )
}

@Composable
private fun PresetChipButton(
    label: String,
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(CardDark)
            .border(1.dp, AccentCyanDark, RoundedCornerShape(8.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .focusable(enabled = enabled)
            .padding(horizontal = 8.dp, vertical = 7.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = "+ $label",
            color = if (enabled) AccentCyan else TextSecondary,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun ProfileDialog(
    username: String,
    playlistsCount: Int,
    totalChannels: Int,
    favoritesCount: Int,
    onOpenNotice: () -> Unit,
    onOpenPlaylist: () -> Unit,
    onLogout: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceDark,
        title = {
            Text(
                text = "Perfil local",
                color = TextPrimary,
                fontSize = 17.sp,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Usuario: ${username.ifBlank { "Local" }}",
                    color = AccentCyan,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Text(
                    text = "Listas guardadas: $playlistsCount",
                    color = TextSecondary,
                    fontSize = 12.sp
                )
                Text(
                    text = "Canales cargados: $totalChannels",
                    color = TextSecondary,
                    fontSize = 12.sp
                )
                Text(
                    text = "Favoritos guardados: $favoritesCount",
                    color = TextSecondary,
                    fontSize = 12.sp
                )
                Spacer(modifier = Modifier.height(4.dp))
                TextButton(
                    onClick = onOpenNotice,
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Text(
                        text = "★ Ver aviso gratis y mensaje de Dios",
                        color = StarGold,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onOpenPlaylist,
                colors = ButtonDefaults.buttonColors(
                    containerColor = AccentCyan,
                    contentColor = BackgroundDark
                )
            ) {
                Text("Lista M3U", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                OutlinedButton(onClick = onLogout) {
                    Text("Salir", color = ErrorRed)
                }
                TextButton(onClick = onDismiss) {
                    Text("Cerrar", color = TextSecondary)
                }
            }
        }
    )
}
