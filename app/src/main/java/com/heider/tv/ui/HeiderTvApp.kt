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
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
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
import androidx.compose.ui.graphics.Brush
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
import com.heider.tv.data.BuiltinServerList
import com.heider.tv.data.BuiltinServers
import com.heider.tv.data.TvRepository
import com.heider.tv.data.local.ChannelEntity
import com.heider.tv.data.local.CustomVodRecord
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.cos
import kotlin.math.sin

private const val FIXED_USERNAME = "Heidertv"
private const val FIXED_PASSWORD = "Heidertv2027"
private const val ADMIN_LOCK_PASSWORD = "Heider2027"
private const val APP_CREATOR_TEXT = "Creada por Heider Mati"
private const val APP_CREATED_DATE = "30 de diciembre de 2026"

private val GOD_MESSAGES = listOf(
    "Que la paz de Dios guarde hoy tu corazón y el de tu familia. No temas ante las dificultades, porque nunca caminas solo.",
    "Dios renueva tus fuerzas cada mañana. Confía en Su tiempo perfecto, porque lo que hoy parece difícil mañana será testimonio.",
    "Aunque el camino se sienta pesado, la gracia de Dios te sostiene. Entrega tus preocupaciones en oración y descansa en Su amor.",
    "Que la bendición de Dios llene tu hogar de salud, armonía y alegría. Agradece lo que hoy tienes y espera con fe lo que viene.",
    "Cuando sientas que no puedes más, recuerda que para Dios nada es imposible. Mantén firme tu fe y sigue adelante con valor.",
    "Cada nuevo día es una muestra del amor y la misericordia de Dios. Camina con humildad, haz el bien y confía siempre en Su guía.",
    "Dios escucha cada oración sincera, incluso las que nacen en silencio. Guarda la calma, porque Él siempre obra a tu favor."
)

private data class VodEpisode(
    val title: String,
    val streamUrl: String
)

private data class VodCatalogItem(
    val id: String,
    val title: String,
    val category: String, // PELICULA, SERIES, CRISTIANO, KIDS, ANIME
    val badge: String,
    val description: String,
    val accentHex: Long,
    val episodes: List<VodEpisode>,
    val isBuiltin: Boolean = true
)

private data class ActiveVodPlayback(
    val item: VodCatalogItem,
    val episodeIndex: Int
)

// Catálogo base con videos libres estables (0% error 404) para probar portadas, capítulos y guardado de minuto.
// Desde el panel Admin (clave Heider2027) puedes agregar tus propias películas cristianas y series en .mp4 / .m3u8.
private val BUILTIN_VOD_CATALOG = listOf(
    VodCatalogItem(
        id = "builtin_sintel",
        title = "Sintel: El Dragón Perdido",
        category = "PELICULA",
        badge = "PELÍCULA HD",
        description = "Aventura fantástica grabada completa desde el principio.",
        accentHex = 0xFF9A3412,
        episodes = listOf(
            VodEpisode(
                title = "Película completa",
                streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/Sintel.mp4"
            )
        )
    ),
    VodCatalogItem(
        id = "builtin_tears",
        title = "Lágrimas de Acero",
        category = "PELICULA",
        badge = "CIENCIA FICCIÓN",
        description = "Película grabada de acción y ciencia ficción.",
        accentHex = 0xFF1E3A8A,
        episodes = listOf(
            VodEpisode(
                title = "Película completa",
                streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/TearsOfSteel.mp4"
            )
        )
    ),
    VodCatalogItem(
        id = "builtin_kids_bunny",
        title = "El Gran Conejo Valiente",
        category = "KIDS",
        badge = "INFANTIL",
        description = "Película animada familiar para niños.",
        accentHex = 0xFF15803D,
        episodes = listOf(
            VodEpisode(
                title = "Película completa",
                streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4"
            )
        )
    ),
    VodCatalogItem(
        id = "builtin_anime_dream",
        title = "Sueño de Máquinas",
        category = "ANIME",
        badge = "ANIMACIÓN",
        description = "Historia animada grabada desde el minuto cero.",
        accentHex = 0xFF6B21A8,
        episodes = listOf(
            VodEpisode(
                title = "Película completa",
                streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4"
            )
        )
    ),
    VodCatalogItem(
        id = "builtin_series_cronicas",
        title = "Crónicas del Horizonte",
        category = "SERIES",
        badge = "SERIE • 3 CAPS",
        description = "Serie por capítulos con avance automático y guardado de minuto.",
        accentHex = 0xFF0E7490,
        episodes = listOf(
            VodEpisode(
                title = "Capítulo 1 • El comienzo",
                streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4"
            ),
            VodEpisode(
                title = "Capítulo 2 • El viaje",
                streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/Sintel.mp4"
            ),
            VodEpisode(
                title = "Capítulo 3 • El desenlace",
                streamUrl = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/TearsOfSteel.mp4"
            )
        )
    )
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
private val CHRISTIAN_KEYWORDS = listOf(
    "crist", "jesus", "jesús", "dios", "fe", "enlace", "tbn", "ejtv",
    "relig", "biblia", "iglesia", "gospel", "esperanza", "nuevo tiempo", "ewtn", "bethel", "avila"
)
private val KIDS_KEYWORDS = listOf(
    "kids", "infantil", "niño", "nino", "cartoon", "junior", "nickelodeon", "disney", "nick"
)
private val ANIME_KEYWORDS = listOf(
    "anime", "animation", "animación", "animacion", "manga", "otaku"
)

private enum class SidebarSection(val label: String, val supportsVodGrid: Boolean) {
    TV("TV", false),
    GRATIS("GRATIS", false),
    DESTACADOS("DESTACADOS", false),
    PELICULA("PELICULA", true),
    SERIES("SERIES", true),
    CRISTIANO("CRISTIANO", true),
    KIDS("KIDS", true),
    ANIME("ANIME", true),
    EXPLORAR("EXPLORAR", false)
}

private enum class TopIconType {
    SEARCH, FAVORITES, RECENTS, REFRESH, LOCK, PROFILE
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
    val activeServerSlot by repository.activeServerSlot.collectAsState(initial = 0)
    val lastWatchedKey by repository.lastWatchedKey.collectAsState(initial = "")
    val playbackPositions by repository.playbackPositions.collectAsState(initial = emptyMap())
    val customVodRecords by repository.customVodItems.collectAsState(initial = emptyList())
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
                    activeServerSlot = activeServerSlot,
                    lastWatchedKey = lastWatchedKey,
                    playbackPositions = playbackPositions,
                    customVodRecords = customVodRecords,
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
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "HEIDER TV",
                color = TextPrimary,
                fontSize = 19.sp,
                fontWeight = FontWeight.Bold
            )
            Spacer(modifier = Modifier.height(4.dp))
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
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = "$APP_CREATOR_TEXT • $APP_CREATED_DATE",
                color = TextSecondary,
                fontSize = 11.sp,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(12.dp))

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
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = errorMessage.orEmpty(),
                    color = ErrorRed,
                    fontSize = 12.sp
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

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

            Spacer(modifier = Modifier.height(8.dp))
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
    activeServerSlot: Int,
    lastWatchedKey: String,
    playbackPositions: Map<String, Long>,
    customVodRecords: List<CustomVodRecord>,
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
    var folderShowLive by remember { mutableStateOf(false) }
    var searchQuery by remember { mutableStateOf("") }
    var isSearchOpen by remember { mutableStateOf(false) }
    var activeChannelKey by remember { mutableStateOf<Pair<String, String>?>(null) }
    var activeVod by remember { mutableStateOf<ActiveVodPlayback?>(null) }
    var selectedVodForEpisodes by remember { mutableStateOf<VodCatalogItem?>(null) }
    var isFullscreen by remember { mutableStateOf(false) }
    var hasRestoredLastSession by remember { mutableStateOf(false) }

    var showServerSwitcherDialog by remember { mutableStateOf(false) }
    var showAdminPinDialog by remember { mutableStateOf(false) }
    var showAdminPanelDialog by remember { mutableStateOf(false) }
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

    val fullVodCatalog = remember(customVodRecords, allChannels) {
        buildVodCatalog(customVodRecords, allChannels)
    }

    // Carga automática inicial de listas incorporadas en español
    LaunchedEffect(Unit) {
        isAutoLoadingDefaults = true
        val result = repository.ensureBuiltinLoaded()
        isAutoLoadingDefaults = false
        result?.onSuccess { summary ->
            Toast.makeText(
                context,
                "Listas en español cargadas: ${summary.totalCount} canales",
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

    // Retoma automáticamente el último canal o película/capítulo donde quedaste
    LaunchedEffect(lastWatchedKey, allChannels, fullVodCatalog) {
        if (hasRestoredLastSession || lastWatchedKey.isBlank()) return@LaunchedEffect
        val parts = lastWatchedKey.split("|")
        when (parts.firstOrNull()) {
            "VOD" -> {
                val vodId = parts.getOrNull(1).orEmpty()
                val epIndex = parts.getOrNull(2)?.toIntOrNull() ?: 0
                val foundVod = fullVodCatalog.firstOrNull { it.id == vodId }
                if (foundVod != null) {
                    val safeIdx = epIndex.coerceIn(0, foundVod.episodes.lastIndex)
                    activeVod = ActiveVodPlayback(foundVod, safeIdx)
                    activeChannelKey = null
                    hasRestoredLastSession = true
                }
            }

            "LIVE" -> {
                val cat = parts.getOrNull(1).orEmpty()
                val url = parts.drop(2).joinToString("|")
                val foundChannel = allChannels.firstOrNull {
                    it.streamUrl == url && it.category == cat
                }
                if (foundChannel != null) {
                    activeChannelKey = foundChannel.streamUrl to foundChannel.category
                    activeVod = null
                    hasRestoredLastSession = true
                }
            }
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

    val currentSection = (viewMode as? ViewMode.Section)?.section
    val isVodGridMode = currentSection != null &&
        currentSection.supportsVodGrid &&
        !folderShowLive &&
        searchQuery.isBlank()

    val isExploreDirectory = currentSection == SidebarSection.EXPLORAR && searchQuery.isBlank()

    val filteredVodItems = remember(currentSection, fullVodCatalog, searchQuery) {
        val q = searchQuery.trim()
        if (q.isNotEmpty()) {
            fullVodCatalog.filter {
                it.title.contains(q, ignoreCase = true) ||
                    it.category.contains(q, ignoreCase = true)
            }
        } else if (currentSection != null && currentSection.supportsVodGrid) {
            fullVodCatalog.filter { it.category.equals(currentSection.name, ignoreCase = true) }
        } else {
            emptyList()
        }
    }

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
                    SidebarSection.CRISTIANO -> allChannels.filter { it.matchesKeywords(CHRISTIAN_KEYWORDS) }
                    SidebarSection.KIDS -> allChannels.filter { it.matchesKeywords(KIDS_KEYWORDS) }
                    SidebarSection.ANIME -> allChannels.filter { it.matchesKeywords(ANIME_KEYWORDS) }
                    SidebarSection.EXPLORAR -> emptyList()
                }
            }
        }
    }

    val rightPanelTitle = remember(viewMode, searchQuery, filteredChannels.size, rawCategoryItems.size) {
        if (searchQuery.isNotBlank()) {
            "BÚSQUEDA (${filteredChannels.size})"
        } else if (isExploreDirectory) {
            "EXPLORAR (${rawCategoryItems.size})"
        } else {
            val base = when (val mode = viewMode) {
                is ViewMode.Favorites -> "FAVORITOS"
                is ViewMode.Recents -> "RECIENTES"
                is ViewMode.RawCategory -> mode.name.uppercase()
                is ViewMode.Section -> "${mode.section.label} EN VIVO"
            }
            "$base (${filteredChannels.size})"
        }
    }

    val activeChannel = remember(allChannels, activeChannelKey) {
        activeChannelKey?.let { key ->
            allChannels.firstOrNull { it.streamUrl == key.first && it.category == key.second }
        }
    }

    fun selectLiveChannel(channel: ChannelEntity) {
        activeVod = null
        activeChannelKey = channel.streamUrl to channel.category
        scope.launch {
            repository.markWatched(channel)
            repository.saveLastWatchedKey("LIVE|${channel.category}|${channel.streamUrl}")
        }
    }

    fun selectVodEpisode(item: VodCatalogItem, epIndex: Int, openFullscreen: Boolean = true) {
        val safeIdx = epIndex.coerceIn(0, item.episodes.lastIndex)
        activeChannelKey = null
        activeVod = ActiveVodPlayback(item, safeIdx)
        isFullscreen = openFullscreen
        scope.launch {
            repository.saveLastWatchedKey("VOD|${item.id}|$safeIdx")
        }
    }

    val activeChannelIndex = remember(filteredChannels, activeChannelKey) {
        activeChannelKey?.let { key ->
            filteredChannels.indexOfFirst { it.streamUrl == key.first && it.category == key.second }
        } ?: -1
    }

    val currentVodPlay = activeVod
    val playerUrl = currentVodPlay?.let { it.item.episodes.getOrNull(it.episodeIndex)?.streamUrl }
        ?: activeChannel?.streamUrl
    val playerTitle = currentVodPlay?.item?.title ?: activeChannel?.name.orEmpty()
    val playerSubtitle = currentVodPlay?.let {
        it.item.episodes.getOrNull(it.episodeIndex)?.title.orEmpty()
    } ?: activeChannel?.category.orEmpty()
    val isCurrentVod = currentVodPlay != null
    val initialSeekPos = if (isCurrentVod && playerUrl != null) {
        playbackPositions[playerUrl] ?: 0L
    } else {
        0L
    }

    val hasPrev = if (currentVodPlay != null) {
        currentVodPlay.episodeIndex > 0
    } else {
        activeChannelIndex > 0
    }
    val hasNext = if (currentVodPlay != null) {
        currentVodPlay.episodeIndex < currentVodPlay.item.episodes.lastIndex
    } else {
        activeChannelIndex >= 0 && activeChannelIndex < filteredChannels.lastIndex
    }

    fun handlePrevious() {
        if (currentVodPlay != null) {
            if (currentVodPlay.episodeIndex > 0) {
                selectVodEpisode(currentVodPlay.item, currentVodPlay.episodeIndex - 1, openFullscreen = isFullscreen)
            }
        } else if (activeChannelIndex > 0) {
            selectLiveChannel(filteredChannels[activeChannelIndex - 1])
        }
    }

    fun handleNext() {
        if (currentVodPlay != null) {
            if (currentVodPlay.episodeIndex < currentVodPlay.item.episodes.lastIndex) {
                selectVodEpisode(currentVodPlay.item, currentVodPlay.episodeIndex + 1, openFullscreen = isFullscreen)
            }
        } else if (activeChannelIndex >= 0 && activeChannelIndex < filteredChannels.lastIndex) {
            selectLiveChannel(filteredChannels[activeChannelIndex + 1])
        }
    }

    val activeServerInfo = remember(activeServerSlot) { BuiltinServers.bySlot(activeServerSlot) }

    // Vista a pantalla completa (Live o Película/Serie grabada)
    if (isFullscreen && !playerUrl.isNullOrBlank()) {
        Box(modifier = Modifier.fillMaxSize()) {
            PlayerPane(
                streamUrl = playerUrl,
                channelTitle = playerTitle,
                subtitle = playerSubtitle,
                isVod = isCurrentVod,
                initialPositionMs = initialSeekPos,
                isFullscreen = true,
                hasPrevious = hasPrev,
                hasNext = hasNext,
                onPrevious = { handlePrevious() },
                onNext = { handleNext() },
                onSavePosition = { pos ->
                    if (isCurrentVod && !playerUrl.isNullOrBlank()) {
                        scope.launch { repository.savePlaybackPosition(playerUrl, pos) }
                    }
                },
                onPlaybackEnded = {
                    if (currentVodPlay != null &&
                        currentVodPlay.episodeIndex < currentVodPlay.item.episodes.lastIndex
                    ) {
                        selectVodEpisode(
                            currentVodPlay.item,
                            currentVodPlay.episodeIndex + 1,
                            openFullscreen = true
                        )
                    }
                },
                onToggleFullscreen = { isFullscreen = false },
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(12.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xCC060E1A))
                    .border(1.dp, BorderSubtle, RoundedCornerShape(8.dp))
                    .clickable { isFullscreen = false }
                    .padding(horizontal = 12.dp, vertical = 6.dp)
            ) {
                Text(
                    text = "← Volver",
                    color = TextPrimary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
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
        // Barra superior profesional
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(SurfaceDark)
                .padding(horizontal = 10.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(7.dp)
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

            // Botón rápido para cambiar entre las 3 listas incorporadas (protegidas)
            TopPillButton(
                iconText = "⇄",
                label = activeServerInfo.shortName,
                onClick = { showServerSwitcherDialog = true }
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
                            text = "Buscar canales, novelas o películas...",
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
                enabled = !isRefreshing && !isAutoLoadingDefaults,
                onClick = {
                    scope.launch {
                        isRefreshing = true
                        val res = repository.refreshActiveList()
                        isRefreshing = false
                        
