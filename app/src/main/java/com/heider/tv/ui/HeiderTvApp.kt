package com.heider.tv.ui

import android.widget.Toast
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.horizontalScroll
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
    val category: String,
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
                        res.onSuccess { summary ->
                            Toast.makeText(
                                context,
                                "Actualizado: ${summary.totalCount} canales",
                                Toast.LENGTH_SHORT
                            ).show()
                        }.onFailure { err ->
                            Toast.makeText(
                                context,
                                err.message ?: "Error al actualizar la lista",
                                Toast.LENGTH_SHORT
                            ).show()
                        }
                    }
                }
            )

            TopIconButton(
                icon = TopIconType.LOCK,
                isActive = showAdminPanelDialog,
                activeColor = AccentOrange,
                onClick = { showAdminPinDialog = true }
            )

            TopIconButton(
                icon = TopIconType.PROFILE,
                isActive = showProfileDialog,
                onClick = { showProfileDialog = true }
            )

            Text(
                text = currentClock,
                color = TextSecondary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1
            )
        }

        // Cuerpo principal de 3 columnas
        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            // Columna 1: Menú lateral de secciones
            LazyColumn(
                modifier = Modifier
                    .width(108.dp)
                    .fillMaxHeight()
                    .background(SurfaceDark)
                    .padding(vertical = 8.dp, horizontal = 6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                items(SidebarSection.values().toList()) { section ->
                    val isSelected = currentSection == section && searchQuery.isBlank()
                    SidebarItemButton(
                        label = section.label,
                        isSelected = isSelected,
                        onClick = {
                            searchQuery = ""
                            viewMode = ViewMode.Section(section)
                            folderShowLive = false
                        }
                    )
                }
            }

            // Columnas 2 y 3: Catálogo VOD o Vista TV (Reproductor + Lista)
            if (isVodGridMode && currentSection != null) {
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .padding(10.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(bottom = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "${currentSection.label} • CATÁLOGO VOD",
                                color = AccentCyan,
                                fontSize = 14.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Toca una portada para reproducir o ver capítulos",
                                color = TextSecondary,
                                fontSize = 11.sp
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            TopPillButton(
                                iconText = "●",
                                label = "Canales en vivo (${filteredChannels.size})",
                                onClick = { folderShowLive = true }
                            )
                            TopPillButton(
                                iconText = "+",
                                label = "Agregar",
                                onClick = { showAdminPinDialog = true }
                            )
                        }
                    }

                    if (filteredVodItems.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(SurfaceDark)
                                .border(1.dp, BorderSubtle, RoundedCornerShape(14.dp))
                                .padding(20.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = "Aún no hay videos grabados en ${currentSection.label}",
                                    color = TextPrimary,
                                    fontSize = 14.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Puedes ver los canales en vivo de esta sección o agregar tus propios enlaces .mp4 / .m3u8 desde el candado Admin.",
                                    color = TextSecondary,
                                    fontSize = 12.sp,
                                    textAlign = TextAlign.Center
                                )
                                Spacer(modifier = Modifier.height(12.dp))
                                Button(
                                    onClick = { folderShowLive = true },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = AccentCyan,
                                        contentColor = BackgroundDark
                                    )
                                ) {
                                    Text(
                                        text = "Ver canales en vivo (${filteredChannels.size})",
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    } else {
                        LazyVerticalGrid(
                            columns = GridCells.Adaptive(minSize = 145.dp),
                            contentPadding = PaddingValues(bottom = 12.dp),
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp),
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                        ) {
                            items(filteredVodItems, key = { it.id }) { item ->
                                val firstUrl = item.episodes.firstOrNull()?.streamUrl.orEmpty()
                                val savedPos = playbackPositions[firstUrl] ?: 0L
                                VodPosterCard(
                                    item = item,
                                    savedPosMs = savedPos,
                                    onClick = {
                                        if (item.episodes.size <= 1) {
                                            selectVodEpisode(item, 0, openFullscreen = true)
                                        } else {
                                            selectedVodForEpisodes = item
                                        }
                                    }
                                )
                            }
                        }
                    }
                }
            } else {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                ) {
                    // Columna 2: Reproductor central
                    Column(
                        modifier = Modifier
                            .weight(1.15f)
                            .fillMaxHeight()
                            .padding(8.dp)
                    ) {
                        if (currentSection != null && currentSection.supportsVodGrid && folderShowLive) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(bottom = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = "${currentSection.label} • TV EN VIVO",
                                    color = AccentCyan,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                TopPillButton(
                                    iconText = "←",
                                    label = "Portadas VOD",
                                    onClick = { folderShowLive = false }
                                )
                            }
                        }

                        PlayerPane(
                            streamUrl = playerUrl,
                            channelTitle = playerTitle,
                            subtitle = playerSubtitle,
                            isVod = isCurrentVod,
                            initialPositionMs = initialSeekPos,
                            isFullscreen = false,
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
                                        openFullscreen = false
                                    )
                                }
                            },
                            onToggleFullscreen = {
                                if (!playerUrl.isNullOrBlank()) {
                                    isFullscreen = true
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .border(1.dp, BorderSubtle, RoundedCornerShape(12.dp))
                        )

                        // Barra de estado bajo el reproductor
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(top = 6.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(SurfaceDark)
                                .border(1.dp, BorderSubtle, RoundedCornerShape(10.dp))
                                .padding(horizontal = 10.dp, vertical = 7.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = playerTitle.ifBlank { "Sin señal seleccionada" },
                                    color = TextPrimary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = playerSubtitle.ifBlank { activeServerInfo.title },
                                    color = TextSecondary,
                                    fontSize = 10.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            if (activeChannel != null) {
                                Text(
                                    text = if (activeChannel.isFavorite) "★ Favorito" else "☆ Guardar",
                                    color = if (activeChannel.isFavorite) StarGold else TextSecondary,
                                    fontSize = 11.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(CardDark)
                                        .clickable {
                                            scope.launch { repository.toggleFavorite(activeChannel) }
                                        }
                                        .padding(horizontal = 9.dp, vertical = 5.dp)
                                )
                            }
                        }
                    }

                    // Columna 3: Lista de canales o categorías
                    Column(
                        modifier = Modifier
                            .weight(0.85f)
                            .fillMaxHeight()
                            .background(SurfaceDark)
                            .padding(8.dp)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(bottom = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = rightPanelTitle,
                                color = AccentCyan,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            if (viewMode is ViewMode.RawCategory) {
                                Text(
                                    text = "← Grupos",
                                    color = TextPrimary,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(CardDark)
                                        .clickable {
                                            viewMode = ViewMode.Section(SidebarSection.EXPLORAR)
                                        }
                                        .padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }

                        if (isAutoLoadingDefaults && allChannels.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth(),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    CircularProgressIndicator(
                                        color = AccentCyan,
                                        modifier = Modifier.size(30.dp)
                                    )
                                    Spacer(modifier = Modifier.height(8.dp))
                                    Text(
                                        text = "Cargando listas en español...",
                                        color = TextSecondary,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        } else if (isExploreDirectory) {
                            LazyColumn(
                                verticalArrangement = Arrangement.spacedBy(5.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                items(rawCategoryItems, key = { it.name }) { cat ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(CardDark)
                                            .border(1.dp, BorderSubtle, RoundedCornerShape(8.dp))
                                            .clickable { viewMode = ViewMode.RawCategory(cat.name) }
                                            .padding(horizontal = 10.dp, vertical = 9.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Text(
                                            text = cat.name,
                                            color = TextPrimary,
                                            fontSize = 12.sp,
                                            fontWeight = FontWeight.Medium,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f)
                                        )
                                        Text(
                                            text = "${cat.count}",
                                            color = AccentCyan,
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        } else if (filteredChannels.isEmpty() && filteredVodItems.isEmpty()) {
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxWidth(),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = "No hay canales en esta sección.",
                                    color = TextSecondary,
                                    fontSize = 12.sp,
                                    textAlign = TextAlign.Center
                                )
                            }
                        } else {
                            LazyColumn(
                                verticalArrangement = Arrangement.spacedBy(5.dp),
                                modifier = Modifier.weight(1f)
                            ) {
                                if (searchQuery.isNotBlank() && filteredVodItems.isNotEmpty()) {
                                    items(filteredVodItems, key = { "vod_${it.id}" }) { vod ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .clip(RoundedCornerShape(8.dp))
                                                .background(Color(vod.accentHex).copy(alpha = 0.28f))
                                                .border(1.dp, AccentCyan.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                                                .clickable {
                                                    if (vod.episodes.size <= 1) {
                                                        selectVodEpisode(vod, 0, openFullscreen = true)
                                                    } else {
                                                        selectedVodForEpisodes = vod
                                                    }
                                                }
                                                .padding(horizontal = 9.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Text(
                                                text = "VOD",
                                                color = StarGold,
                                                fontSize = 9.sp,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier
                                                    .clip(RoundedCornerShape(4.dp))
                                                    .background(BackgroundDark)
                                                    .padding(horizontal = 5.dp, vertical = 2.dp)
                                            )
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Column(modifier = Modifier.weight(1f)) {
                                                Text(
                                                    text = vod.title,
                                                    color = TextPrimary,
                                                    fontSize = 12.sp,
                                                    fontWeight = FontWeight.SemiBold,
                                                    maxLines = 1,
                                                    overflow = TextOverflow.Ellipsis
                                                )
                                                Text(
                                                    text = vod.badge,
                                                    color = TextSecondary,
                                                    fontSize = 10.sp,
                                                    maxLines = 1
                                                )
                                            }
                                        }
                                    }
                                }

                                items(
                                    items = filteredChannels,
                                    key = { "${it.category}|${it.streamUrl}" }
                                ) { channel ->
                                    val isSelected = activeChannelKey != null &&
                                        activeChannelKey?.first == channel.streamUrl &&
                                        activeChannelKey?.second == channel.category
                                    ChannelListRow(
                                        channel = channel,
                                        isSelected = isSelected,
                                        onClick = { selectLiveChannel(channel) },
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
        }
    }

    // Diálogo de bienvenida con aviso gratuito y mensaje de Dios rotativo
    if (showWelcomeNotice) {
        AlertDialog(
            onDismissRequest = { showWelcomeNotice = false },
            containerColor = SurfaceDark,
            title = {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    Text(
                        text = "Bienvenido a HEIDER TV",
                        color = AccentCyan,
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(AccentGreen.copy(alpha = 0.16f))
                            .border(1.dp, AccentGreen, RoundedCornerShape(10.dp))
                            .padding(horizontal = 10.dp, vertical = 3.dp)
                    ) {
                        Text(
                            text = "Esta app es totalmente gratis",
                            color = AccentGreen,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "$APP_CREATOR_TEXT • $APP_CREATED_DATE",
                        color = TextSecondary,
                        fontSize = 11.sp,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(CardDark)
                            .border(1.dp, StarGold.copy(alpha = 0.5f), RoundedCornerShape(12.dp))
                            .padding(12.dp)
                    ) {
                        Text(
                            text = "Palabra de bendición para hoy",
                            color = StarGold,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = GOD_MESSAGES[messageIndex % GOD_MESSAGES.size],
                            color = TextPrimary,
                            fontSize = 13.sp,
                            fontStyle = FontStyle.Italic
                        )
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = { showWelcomeNotice = false },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = AccentCyan,
                        contentColor = BackgroundDark
                    )
                ) {
                    Text("Entrar", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        messageIndex = (messageIndex + 1) % GOD_MESSAGES.size
                    }
                ) {
                    Text("Otro mensaje", color = StarGold)
                }
            }
        )
    }

    // Diálogo selector de las 3 listas incorporadas
    if (showServerSwitcherDialog) {
        ServerSwitcherDialog(
            activeSlot = activeServerSlot,
            isBusy = isRefreshing,
            onDismiss = { showServerSwitcherDialog = false },
            onSelectSlot = { slot ->
                scope.launch {
                    isRefreshing = true
                    val res = repository.switchToServerSlot(slot)
                    isRefreshing = false
                    res.onSuccess { summary ->
                        Toast.makeText(
                            context,
                            "Cargados ${summary.totalCount} canales",
                            Toast.LENGTH_SHORT
                        ).show()
                        showServerSwitcherDialog = false
                    }.onFailure { err ->
                        Toast.makeText(
                            context,
                            err.message ?: "No se pudo cambiar de lista",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
            }
        )
    }

    // Diálogo de capítulos para series / novelas VOD
    val episodesVod = selectedVodForEpisodes
    if (episodesVod != null) {
        AlertDialog(
            onDismissRequest = { selectedVodForEpisodes = null },
            containerColor = SurfaceDark,
            title = {
                Column {
                    Text(
                        text = episodesVod.title,
                        color = TextPrimary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = episodesVod.description,
                        color = TextSecondary,
                        fontSize = 11.sp
                    )
                }
            },
            text = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    episodesVod.episodes.forEachIndexed { idx, ep ->
                        val savedMs = playbackPositions[ep.streamUrl] ?: 0L
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(CardDark)
                                .border(1.dp, BorderSubtle, RoundedCornerShape(8.dp))
                                .clickable {
                                    selectedVodForEpisodes = null
                                    selectVodEpisode(episodesVod, idx, openFullscreen = true)
                                }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = ep.title,
                                    color = TextPrimary,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                                if (savedMs > 3_000L) {
                                    Text(
                                        text = "Continuar desde ${formatMiniDuration(savedMs)}",
                                        color = AccentCyan,
                                        fontSize = 10.sp
                                    )
                                }
                            }
                            Text(
                                text = "▶",
                                color = AccentCyan,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedVodForEpisodes = null }) {
                    Text("Cerrar", color = AccentCyan)
                }
            }
        )
    }

    // Diálogo de clave Admin
    if (showAdminPinDialog) {
        AdminPinDialog(
            onDismiss = { showAdminPinDialog = false },
            onUnlocked = {
                showAdminPinDialog = false
                showAdminPanelDialog = true
            }
        )
    }

    // Panel Admin (Listas M3U + Catálogo VOD propio)
    if (showAdminPanelDialog) {
        AdminPanelDialog(
            savedPlaylistUrls = savedPlaylistUrls,
            customVodRecords = customVodRecords,
            onDismiss = { showAdminPanelDialog = false },
            onAddPlaylist = { url, onDone ->
                scope.launch {
                    val res = repository.addCustomPlaylist(url)
                    res.onSuccess { summary ->
                        Toast.makeText(
                            context,
                            "Lista agregada (${summary.totalCount} canales totales)",
                            Toast.LENGTH_SHORT
                        ).show()
                        onDone(true, null)
                    }.onFailure { err ->
                        onDone(false, err.message ?: "No se pudo cargar esa lista")
                    }
                }
            },
            onRemovePlaylist = { url ->
                scope.launch {
                    val removed = repository.removeCustomPlaylistUrl(url)
                    if (removed) {
                        repository.refreshActiveList()
                        Toast.makeText(context, "Lista eliminada", Toast.LENGTH_SHORT).show()
                    } else {
                        Toast.makeText(context, "Lista base protegida", Toast.LENGTH_SHORT).show()
                    }
                }
            },
            onResetCustomPlaylists = {
                scope.launch {
                    repository.clearCustomPlaylistsOnly()
                    Toast.makeText(context, "Restauradas solo listas base", Toast.LENGTH_SHORT).show()
                }
            },
            onAddVod = { cat, series, title, url ->
                scope.launch {
                    repository.addCustomVodItem(cat, series, title, url)
                    Toast.makeText(context, "Video VOD agregado a $cat", Toast.LENGTH_SHORT).show()
                }
            },
            onRemoveVod = { id ->
                scope.launch {
                    repository.removeCustomVodItem(id)
                    Toast.makeText(context, "Video VOD eliminado", Toast.LENGTH_SHORT).show()
                }
            }
        )
    }

    // Diálogo de perfil y cierre de sesión
    if (showProfileDialog) {
        AlertDialog(
            onDismissRequest = { showProfileDialog = false },
            containerColor = SurfaceDark,
            title = {
                Text(
                    text = "Perfil • $username",
                    color = AccentCyan,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Esta app es totalmente gratis.",
                        color = AccentGreen,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "$APP_CREATOR_TEXT • $APP_CREATED_DATE",
                        color = TextSecondary,
                        fontSize = 11.sp
                    )
                    Text(
                        text = "Lista activa: ${activeServerInfo.title}",
                        color = TextPrimary,
                        fontSize = 12.sp
                    )
                    Text(
                        text = "Canales disponibles: ${allChannels.size}",
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                    OutlinedButton(
                        onClick = {
                            showProfileDialog = false
                            messageIndex = (messageIndex + 1) % GOD_MESSAGES.size
                            showWelcomeNotice = true
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Ver mensaje de Dios", color = StarGold)
                    }
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        showProfileDialog = false
                        onLogout()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = ErrorRed,
                        contentColor = BackgroundDark
                    )
                ) {
                    Text("Cerrar sesión", fontWeight = FontWeight.Bold)
                }
            },
            dismissButton = {
                TextButton(onClick = { showProfileDialog = false }) {
                    Text("Cerrar", color = AccentCyan)
                }
            }
        )
    }
}

@Composable
private fun SidebarItemButton(
    label: String,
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
        isSelected || isFocused -> AccentCyan
        else -> BorderSubtle.copy(alpha = 0.4f)
    }

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(bgColor)
            .border(1.dp, borderColor, RoundedCornerShape(8.dp))
            .onFocusChanged { isFocused = it.isFocused }
            .clickable(onClick = onClick)
            .focusable()
            .padding(horizontal = 8.dp, vertical = 9.dp),
        contentAlignment = Alignment.CenterStart
    ) {
        Text(
            text = label,
            color = if (isSelected) AccentCyan else TextPrimary,
            fontSize = 11.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun ChannelListRow(
    channel: ChannelEntity,
    isSelected: Boolean,
    onClick: () -> Unit,
    onToggleFavorite: () -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }
    val initials = channel.name
        .trim()
        .split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercaseChar().toString() }
        .ifBlank { "TV" }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(if (isSelected) CardSelected else CardDark)
            .border(
                width = 1.dp,
                color = if (isSelected || isFocused) AccentCyan else BorderSubtle,
                shape = RoundedCornerShape(8.dp)
            )
            .onFocusChanged { isFocused = it.isFocused }
            .clickable(onClick = onClick)
            .focusable()
            .padding(horizontal = 8.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(if (isSelected) AccentCyan else BackgroundDark),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = initials,
                color = if (isSelected) BackgroundDark else AccentCyan,
                fontSize = 10.sp,
                fontWeight = FontWeight.Bold
            )
        }
        Spacer(modifier = Modifier.width(8.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = channel.name,
                color = if (isSelected) AccentCyan else TextPrimary,
                fontSize = 12.sp,
                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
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
        Text(
            text = if (channel.isFavorite) "★" else "☆",
            color = if (channel.isFavorite) StarGold else TextSecondary,
            fontSize = 15.sp,
            modifier = Modifier
                .clip(CircleShape)
                .clickable(onClick = onToggleFavorite)
                .padding(horizontal = 6.dp, vertical = 2.dp)
        )
    }
}

@Composable
private fun VodPosterCard(
    item: VodCatalogItem,
    savedPosMs: Long,
    onClick: () -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }
    val accentColor = Color(item.accentHex)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(176.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(
                Brush.verticalGradient(
                    listOf(accentColor.copy(alpha = 0.85f), SurfaceDark)
                )
            )
            .border(
                width = if (isFocused) 2.dp else 1.dp,
                color = if (isFocused) AccentCyan else BorderSubtle,
                shape = RoundedCornerShape(12.dp)
            )
            .onFocusChanged { isFocused = it.isFocused }
            .clickable(onClick = onClick)
            .focusable()
            .padding(10.dp),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color(0xB3060E1A))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(
                    text = item.badge,
                    color = AccentCyan,
                    fontSize = 9.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1
                )
            }
            if (item.episodes.size > 1) {
                Text(
                    text = "${item.episodes.size} caps",
                    color = StarGold,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Column {
            Text(
                text = item.title,
                color = TextPrimary,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(3.dp))
            Text(
                text = if (savedPosMs > 3_000L) {
                    "Continuar en ${formatMiniDuration(savedPosMs)}"
                } else {
                    item.description
                },
                color = if (savedPosMs > 3_000L) AccentCyan else TextSecondary,
                fontSize = 10.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun ServerSwitcherDialog(
    activeSlot: Int,
    isBusy: Boolean,
    onDismiss: () -> Unit,
    onSelectSlot: (Int) -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceDark,
        title = {
            Text(
                text = "Listas incorporadas en español",
                color = AccentCyan,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.verticalScroll(rememberScrollState())
            ) {
                BuiltinServers.OPTIONS.forEach { option ->
                    val isCurrent = option.slot == activeSlot
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isCurrent) CardSelected else CardDark)
                            .border(
                                width = 1.dp,
                                color = if (isCurrent) AccentCyan else BorderSubtle,
                                shape = RoundedCornerShape(10.dp)
                            )
                            .clickable(enabled = !isBusy) { onSelectSlot(option.slot) }
                            .padding(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = option.title,
                                color = if (isCurrent) AccentCyan else TextPrimary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold
                            )
                            if (isCurrent) {
                                Text(
                                    text = "ACTIVA",
                                    color = AccentGreen,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = option.description,
                            color = TextSecondary,
                            fontSize = 11.sp
                        )
                    }
                }
                if (isBusy) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        CircularProgressIndicator(color = AccentCyan, modifier = Modifier.size(18.dp))
                        Text("Descargando canales...", color = TextSecondary, fontSize = 12.sp)
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Cerrar", color = AccentCyan)
            }
        }
    )
}

@Composable
private fun AdminPinDialog(
    onDismiss: () -> Unit,
    onUnlocked: () -> Unit
) {
    var pinInput by remember { mutableStateOf("") }
    var pinError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceDark,
        title = {
            Text(
                text = "Panel Admin protegido",
                color = AccentOrange,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Ingresa la clave de administrador para gestionar listas M3U o agregar películas y series VOD.",
                    color = TextSecondary,
                    fontSize = 12.sp
                )
                OutlinedTextField(
                    value = pinInput,
                    onValueChange = {
                        pinInput = it
                        pinError = null
                    },
                    label = { Text("Clave Admin") },
                    singleLine = true,
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    modifier = Modifier.fillMaxWidth()
                )
                if (pinError != null) {
                    Text(
                        text = pinError.orEmpty(),
                        color = ErrorRed,
                        fontSize = 11.sp
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (pinInput.trim() == ADMIN_LOCK_PASSWORD) {
                        onUnlocked()
                    } else {
                        pinError = "Clave incorrecta."
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = AccentCyan,
                    contentColor = BackgroundDark
                )
            ) {
                Text("Desbloquear", fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = TextSecondary)
            }
        }
    )
}

@Composable
private fun AdminPanelDialog(
    savedPlaylistUrls: List<String>,
    customVodRecords: List<CustomVodRecord>,
    onDismiss: () -> Unit,
    onAddPlaylist: (String, (Boolean, String?) -> Unit) -> Unit,
    onRemovePlaylist: (String) -> Unit,
    onResetCustomPlaylists: () -> Unit,
    onAddVod: (category: String, seriesName: String, title: String, streamUrl: String) -> Unit,
    onRemoveVod: (String) -> Unit
) {
    var m3uInput by remember { mutableStateOf("") }
    var m3uError by remember { mutableStateOf<String?>(null) }
    var isAddingM3u by remember { mutableStateOf(false) }

    val vodCategories = listOf("PELICULA", "SERIES", "CRISTIANO", "KIDS", "ANIME")
    var selectedVodCat by remember { mutableStateOf("PELICULA") }
    var vodSeriesInput by remember { mutableStateOf("") }
    var vodTitleInput by remember { mutableStateOf("") }
    var vodUrlInput by remember { mutableStateOf("") }
    var vodError by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = SurfaceDark,
        title = {
            Text(
                text = "Administrador HEIDER TV",
                color = AccentCyan,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "1. Agregar lista M3U personalizada",
                    color = AccentCyan,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
                OutlinedTextField(
                    value = m3uInput,
                    onValueChange = {
                        m3uInput = it
                        m3uError = null
                    },
                    label = { Text("URL lista .m3u o .m3u8") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                if (m3uError != null) {
                    Text(m3uError.orEmpty(), color = ErrorRed, fontSize = 11.sp)
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(
                        enabled = !isAddingM3u,
                        onClick = {
                            val clean = m3uInput.trim()
                            if (clean.isBlank()) {
                                m3uError = "Pega una URL válida."
                            } else {
                                isAddingM3u = true
                                onAddPlaylist(clean) { ok, err ->
                                    isAddingM3u = false
                                    if (ok) {
                                        m3uInput = ""
                                    } else {
                                        m3uError = err
                                    }
                                }
                            }
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = AccentCyan,
                            contentColor = BackgroundDark
                        )
                    ) {
                        Text(if (isAddingM3u) "Cargando..." else "Agregar M3U", fontSize = 12.sp)
                    }
                    OutlinedButton(onClick = onResetCustomPlaylists) {
                        Text("Solo base", fontSize = 11.sp, color = TextPrimary)
                    }
                }

                if (savedPlaylistUrls.isNotEmpty()) {
                    Text(
                        text = "Listas activas (${savedPlaylistUrls.size}):",
                        color = TextSecondary,
                        fontSize = 11.sp
                    )
                    savedPlaylistUrls.forEach { url ->
                        val locked = BuiltinServers.isLockedUrl(url)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(6.dp))
                                .background(CardDark)
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = url,
                                color = TextPrimary,
                                fontSize = 10.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                                modifier = Modifier.weight(1f)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            if (locked) {
                                Text("Base", color = AccentGreen, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                            } else {
                                Text(
                                    text = "Quitar",
                                    color = ErrorRed,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.clickable { onRemovePlaylist(url) }
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "2. Agregar película o capítulo VOD",
                    color = StarGold,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    vodCategories.forEach { cat ->
                        val selected = selectedVodCat == cat
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (selected) AccentCyan else CardDark)
                                .clickable { selectedVodCat = cat }
                                .padding(horizontal = 9.dp, vertical = 5.dp)
                        ) {
                            Text(
                                text = cat,
                                color = if (selected) BackgroundDark else TextPrimary,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
                OutlinedTextField(
                    value = vodSeriesInput,
                    onValueChange = { vodSeriesInput = it },
                    label = { Text("Nombre de película o serie") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = vodTitleInput,
                    onValueChange = { vodTitleInput = it },
                    label = { Text("Título del capítulo (ej. Cap 1)") },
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
                    Text(vodError.orEmpty(), color = ErrorRed, fontSize = 11.sp)
                }
                Button(
                    onClick = {
                        val sName = vodSeriesInput.trim()
                        val epTitle = vodTitleInput.trim().ifBlank { "Película completa" }
                        val sUrl = vodUrlInput.trim()
                        if (sName.isBlank() || sUrl.isBlank()) {
                            vodError = "Escribe el nombre y la URL del video."
                        } else {
                            onAddVod(selectedVodCat, sName, epTitle, sUrl)
                            vodTitleInput = ""
                            vodUrlInput = ""
                        }
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = StarGold,
                        contentColor = BackgroundDark
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Guardar en catálogo VOD", fontWeight = FontWeight.Bold, fontSize = 12.sp)
                }

                if (customVodRecords.isNotEmpty()) {
                    Text(
                        text = "Videos VOD agregados (${customVodRecords.size}):",
                        color = TextSecondary,
                        fontSize = 11.sp
                    )
                    customVodRecords.forEach { rec ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(6.dp))
                                .background(CardDark)
                                .padding(horizontal = 8.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = "${rec.seriesName} • ${rec.title}",
                                    color = TextPrimary,
                                    fontSize = 11.sp,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = rec.category,
                                    color = AccentCyan,
                                    fontSize = 9.sp
                                )
                            }
                            Text(
                                text = "Borrar",
                                color = ErrorRed,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.clickable { onRemoveVod(rec.id) }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Listo", color = AccentCyan, fontWeight = FontWeight.Bold)
            }
        }
    )
}

@Composable
private fun TopPillButton(
    iconText: String,
    label: String,
    onClick: () -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(16.dp))
            .background(if (isFocused) CardSelected else CardDark)
            .border(
                width = 1.dp,
                color = if (isFocused) AccentCyan else BorderSubtle,
                shape = RoundedCornerShape(16.dp)
            )
            .onFocusChanged { isFocused = it.isFocused }
            .clickable(onClick = onClick)
            .focusable()
            .padding(horizontal = 10.dp, vertical = 5.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Text(
            text = iconText,
            color = AccentCyan,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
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
    val tint = when {
        !enabled -> TextSecondary.copy(alpha = 0.45f)
        isActive -> activeColor
        isFocused -> AccentCyan
        else -> TextPrimary
    }

    Box(
        modifier = Modifier
            .size(32.dp)
            .clip(CircleShape)
            .background(if (isActive || isFocused) CardSelected else CardDark)
            .border(
                width = 1.dp,
                color = if (isActive || isFocused) activeColor else BorderSubtle,
                shape = CircleShape
            )
            .onFocusChanged { isFocused = it.isFocused }
            .clickable(enabled = enabled, onClick = onClick)
            .focusable(enabled = enabled),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.size(16.dp)) {
            val s = size.minDimension
            val stroke = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round)
            when (icon) {
                TopIconType.SEARCH -> {
                    val r = s * 0.30f
                    val cx = s * 0.42f
                    val cy = s * 0.42f
                    drawCircle(color = tint, radius = r, center = Offset(cx, cy), style = stroke)
                    drawLine(
                        color = tint,
                        start = Offset(cx + r * 0.72f, cy + r * 0.72f),
                        end = Offset(s * 0.88f, s * 0.88f),
                        strokeWidth = stroke.width,
                        cap = StrokeCap.Round
                    )
                }

                TopIconType.FAVORITES -> {
                    val path = Path()
                    val cx = s * 0.5f
                    val cy = s * 0.52f
                    val outerR = s * 0.42f
                    val innerR = s * 0.19f
                    for (i in 0 until 10) {
                        val angle = -Math.PI / 2.0 + i * Math.PI / 5.0
                        val r = if (i % 2 == 0) outerR else innerR
                        val x = cx + (cos(angle) * r).toFloat()
                        val y = cy + (sin(angle) * r).toFloat()
                        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                    }
                    path.close()
                    drawPath(path = path, color = tint, style = stroke)
                }

                TopIconType.RECENTS -> {
                    val cx = s * 0.5f
                    val cy = s * 0.5f
                    drawCircle(color = tint, radius = s * 0.40f, center = Offset(cx, cy), style = stroke)
                    drawLine(
                        color = tint,
                        start = Offset(cx, cy),
                        end = Offset(cx, cy - s * 0.22f),
                        strokeWidth = stroke.width,
                        cap = StrokeCap.Round
                    )
                    drawLine(
                        color = tint,
                        start = Offset(cx, cy),
                        end = Offset(cx + s * 0.18f, cy + s * 0.10f),
                        strokeWidth = stroke.width,
                        cap = StrokeCap.Round
                    )
                }

                TopIconType.REFRESH -> {
                    drawArc(
                        color = tint,
                        startAngle = -50f,
                        sweepAngle = 285f,
                        useCenter = false,
                        topLeft = Offset(s * 0.14f, s * 0.14f),
                        size = Size(s * 0.72f, s * 0.72f),
                        style = stroke
                    )
                    val tipX = s * 0.80f
                    val tipY = s * 0.24f
                    drawLine(tint, Offset(tipX, tipY), Offset(tipX, tipY - s * 0.14f), stroke.width, StrokeCap.Round)
                    drawLine(tint, Offset(tipX, tipY), Offset(tipX - s * 0.14f, tipY), stroke.width, StrokeCap.Round)
                }

                TopIconType.LOCK -> {
                    drawRoundRect(
                        color = tint,
                        topLeft = Offset(s * 0.20f, s * 0.46f),
                        size = Size(s * 0.60f, s * 0.42f),
                        cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx()),
                        style = stroke
                    )
                    drawArc(
                        color = tint,
                        startAngle = 180f,
                        sweepAngle = 180f,
                        useCenter = false,
                        topLeft = Offset(s * 0.30f, s * 0.16f),
                        size = Size(s * 0.40f, s * 0.42f),
                        style = stroke
                    )
                }

                TopIconType.PROFILE -> {
                    drawCircle(
                        color = tint,
                        radius = s * 0.18f,
                        center = Offset(s * 0.5f, s * 0.32f),
                        style = stroke
                    )
                    drawArc(
                        color = tint,
                        startAngle = 180f,
                        sweepAngle = 180f,
                        useCenter = false,
                        topLeft = Offset(s * 0.18f, s * 0.56f),
                        size = Size(s * 0.64f, s * 0.44f),
                        style = stroke
                    )
                }
            }
        }
    }
}

private fun buildVodCatalog(
    customVodRecords: List<CustomVodRecord>,
    allChannels: List<ChannelEntity>
): List<VodCatalogItem> {
    val grouped = customVodRecords.groupBy { rec ->
        val cat = rec.category.trim().uppercase().ifBlank { "PELICULA" }
        val series = rec.seriesName.trim().ifBlank { rec.title.trim() }
        cat to series
    }

    val customItems = grouped.entries.mapIndexed { index, (key, records) ->
        val (cat, seriesName) = key
        val accent = when (cat) {
            "CRISTIANO" -> 0xFFB45309
            "SERIES" -> 0xFF0E7490
            "KIDS" -> 0xFF15803D
            "ANIME" -> 0xFF6B21A8
            else -> 0xFF1E3A8A
        }
        val episodes = records.map { rec ->
            VodEpisode(
                title = rec.title.ifBlank { "Video" },
                streamUrl = rec.streamUrl
            )
        }
        val badgeText = if (episodes.size > 1) "$cat • ${episodes.size} CAPS" else cat
        VodCatalogItem(
            id = "custom_${index}_${seriesName.lowercase().hashCode()}",
            title = seriesName,
            category = cat,
            badge = badgeText,
            description = if (episodes.size > 1) {
                "Serie personalizada con ${episodes.size} capítulos."
            } else {
                "Película agregada desde el panel Admin."
            },
            accentHex = accent,
            episodes = episodes,
            isBuiltin = false
        )
    }

    return customItems + BUILTIN_VOD_CATALOG
}

private fun ChannelEntity.matchesKeywords(keywords: List<String>): Boolean {
    val haystack = "${this.name} ${this.category}".lowercase(Locale.getDefault())
    return keywords.any { haystack.contains(it.lowercase(Locale.getDefault())) }
}

private fun formatMiniDuration(ms: Long): String {
    val totalSec = (ms / 1000L).coerceAtLeast(0L)
    val hours = totalSec / 3600L
    val minutes = (totalSec % 3600L) / 60L
    val seconds = totalSec % 60L
    return if (hours > 0L) {
        String.format(Locale.US, "%d:%02d:%02d", hours, minutes, seconds)
    } else {
        String.format(Locale.US, "%02d:%02d", minutes, seconds)
    }
}

private fun formatCurrentTime(): String {
    return SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())
}
