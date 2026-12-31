package com.heider.tv.ui

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.heider.tv.R
import com.heider.tv.data.BuiltinServers
import com.heider.tv.data.TvRepository
import com.heider.tv.data.local.ChannelEntity
import com.heider.tv.data.local.CustomVodRecord
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val FIXED_USERNAME = "Heidertv"
private const val FIXED_PASSWORD = "Heidertv2027"
private const val APP_CREATOR_TEXT = "Creada por Heider Mati"
private const val APP_CREATED_DATE = "30 de diciembre de 2026"

private val GOD_MESSAGES = listOf(
    "Que la paz de Dios guarde hoy tu corazón y el de tu familia. No temas avanzar.",
    "Dios renueva tus fuerzas cada mañana. Confía en Su tiempo perfecto.",
    "Aunque el camino se sienta pesado, la gracia de Dios te sostiene.",
    "Que la bendición de Dios llene tu hogar de salud, armonía y alegría.",
    "Cuando sientas que no puedes más, recuerda que para Dios nada es imposible.",
    "Cada nuevo día es una muestra del amor y la misericordia de Dios.",
    "Dios escucha cada oración sincera, incluso las que nacen en silencio."
)

private data class PlayableMedia(
    val id: String,
    val title: String,
    val subtitle: String,
    val streamUrl: String,
    val isVod: Boolean,
    val channel: ChannelEntity? = null
)

@Composable
fun HeiderTvTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = XuperBlue,
            secondary = XuperCyan,
            background = XuperBg,
            surface = XuperSurface,
            onPrimary = Color.White,
            onBackground = XuperTextPrimary,
            onSurface = XuperTextPrimary
        ),
        content = content
    )
}

@Composable
fun HeiderTvApp(repository: TvRepository) {
    val scope = rememberCoroutineScope()

    val isLoggedIn by repository.isLoggedIn.collectAsState(initial = false)
    val username by repository.username.collectAsState(initial = "")
    val allChannels by repository.allChannels.collectAsState(initial = emptyList())
    val favorites by repository.favorites.collectAsState(initial = emptyList())
    val recents by repository.recents.collectAsState(initial = emptyList())
    val playlistUrls by repository.playlistUrls.collectAsState(initial = emptyList())
    val activeServerSlot by repository.activeServerSlot.collectAsState(initial = 0)
    val playbackPositions by repository.playbackPositions.collectAsState(initial = emptyMap())
    val customVodItems by repository.customVodItems.collectAsState(initial = emptyList())

    var selectedSection by remember { mutableStateOf(XuperSection.TV) }
    var activeMedia by remember { mutableStateOf<PlayableMedia?>(null) }
    var isFullscreen by rememberSaveable { mutableStateOf(false) }
    var isSearchOpen by rememberSaveable { mutableStateOf(false) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var isBusy by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf<String?>(null) }
    var clockText by remember { mutableStateOf(currentClockText()) }

    var showWelcomeNotice by rememberSaveable { mutableStateOf(true) }
    val welcomeMessage = remember { GOD_MESSAGES.random() }
    var showServerDialog by remember { mutableStateOf(false) }
    var showPinDialog by remember { mutableStateOf(false) }
    var showAdminDialog by remember { mutableStateOf(false) }
    var showAccountHub by remember { mutableStateOf(false) }
    var accountInitialTab by remember { mutableStateOf(AccountHubTab.MI_CUENTA) }
    var historyClearedAt by remember { mutableStateOf(0L) }

    LaunchedEffect(Unit) {
        while (true) {
            clockText = currentClockText()
            delay(15_000L)
        }
    }

    LaunchedEffect(isLoggedIn) {
        if (isLoggedIn) {
            isBusy = true
            val res = repository.ensureBuiltinLoaded()
            isBusy = false
            res?.onFailure { statusMessage = it.message ?: "Error cargando canales." }
        }
    }

    LaunchedEffect(statusMessage) {
        if (statusMessage != null) {
            delay(4_500L)
            statusMessage = null
        }
    }

    val filteredChannels = remember(allChannels, selectedSection, searchQuery) {
        val q = searchQuery.trim()
        allChannels.filter { ch ->
            matchesSection(ch, selectedSection) && (
                q.isBlank() ||
                    ch.name.contains(q, ignoreCase = true) ||
                    ch.category.contains(q, ignoreCase = true)
                )
        }
    }

    val filteredVod = remember(customVodItems, selectedSection, searchQuery) {
        val q = searchQuery.trim()
        customVodItems.filter { vod ->
            val catOk = when (selectedSection) {
                XuperSection.DESTACADOS, XuperSection.GRATIS, XuperSection.EXPLORAR -> true
                else -> vod.category.equals(selectedSection.label, ignoreCase = true)
            }
            catOk && (
                q.isBlank() ||
                    vod.seriesName.contains(q, ignoreCase = true) ||
                    vod.title.contains(q, ignoreCase = true)
                )
        }
    }

    fun playChannel(ch: ChannelEntity) {
        val id = channelPosterId(ch)
        activeMedia = PlayableMedia(
            id = id,
            title = ch.name,
            subtitle = ch.category.ifBlank { "En vivo" },
            streamUrl = ch.streamUrl,
            isVod = false,
            channel = ch
        )
        scope.launch {
            repository.markWatched(ch)
            repository.saveLastWatchedKey(id)
        }
    }

    fun playVod(vod: CustomVodRecord) {
        val id = "vod:${vod.id}"
        activeMedia = PlayableMedia(
            id = id,
            title = vod.seriesName.ifBlank { vod.title },
            subtitle = vod.title.ifBlank { vod.category },
            streamUrl = vod.streamUrl,
            isVod = true
        )
        scope.launch { repository.saveLastWatchedKey(id) }
    }

    fun playPosterById(posterId: String) {
        if (posterId.startsWith("vod:")) {
            val vodId = posterId.removePrefix("vod:")
            customVodItems.firstOrNull { it.id == vodId }?.let { playVod(it) }
        } else {
            allChannels.firstOrNull { channelPosterId(it) == posterId }?.let { playChannel(it) }
        }
    }

    fun triggerRefresh() {
        if (isBusy) return
        scope.launch {
            isBusy = true
            statusMessage = "Actualizando listas..."
            val res = repository.refreshActiveList()
            isBusy = false
            res.onSuccess { statusMessage = "Listas actualizadas: ${it.totalCount} canales." }
                .onFailure { statusMessage = it.message ?: "No se pudo actualizar." }
        }
    }

    Surface(modifier = Modifier.fillMaxSize(), color = XuperBg) {
        if (!isLoggedIn) {
            HeiderLoginScreen(
                onLoginSuccess = { user ->
                    scope.launch { repository.setFixedLoggedIn(user) }
                }
            )
            return@Surface
        }

        if (isFullscreen && activeMedia != null) {
            BackHandler { isFullscreen = false }
            val currentIdx = filteredChannels.indexOfFirst { channelPosterId(it) == activeMedia?.id }
            PlayerPane(
                streamUrl = activeMedia?.streamUrl,
                channelTitle = activeMedia?.title.orEmpty(),
                subtitle = activeMedia?.subtitle.orEmpty(),
                isVod = activeMedia?.isVod == true,
                initialPositionMs = if (activeMedia?.isVod == true) {
                    playbackPositions[activeMedia?.streamUrl] ?: 0L
                } else {
                    0L
                },
                isFullscreen = true,
                hasPrevious = currentIdx > 0,
                hasNext = currentIdx in 0 until filteredChannels.lastIndex,
                onPrevious = { if (currentIdx > 0) playChannel(filteredChannels[currentIdx - 1]) },
                onNext = {
                    if (currentIdx in 0 until filteredChannels.lastIndex) {
                        playChannel(filteredChannels[currentIdx + 1])
                    }
                },
                onSavePosition = { pos ->
                    val url = activeMedia?.streamUrl
                    if (!url.isNullOrBlank()) {
                        scope.launch { repository.savePlaybackPosition(url, pos) }
                    }
                },
                onToggleFullscreen = { isFullscreen = false },
                modifier = Modifier.fillMaxSize()
            )
            return@Surface
        }

        if (showAccountHub) {
            BackHandler { showAccountHub = false }
            val vodHistory = customVodItems
                .filter { (playbackPositions[it.streamUrl] ?: 0L) > 3_000L }
                .map { vodToPoster(it, playbackPositions) }
            val liveHistory = recents
                .filter { it.lastWatched > historyClearedAt }
                .map { channelToPoster(it, "Visto") }
            val historyPosters = (vodHistory + liveHistory).distinctBy { it.id }
            val favoritePosters = favorites
                .map { channelToPoster(it, "★ Favorito") }
                .distinctBy { it.id }

            AccountHubScreen(
                initialTab = accountInitialTab,
                userName = username.ifBlank { FIXED_USERNAME },
                userEmail = "$FIXED_USERNAME@heidertv.app",
                activeListsCount = playlistUrls.size,
                totalChannelsCount = allChannels.size,
                historyItems = historyPosters,
                favoriteItems = favoritePosters,
                onBack = { showAccountHub = false },
                onSelectPoster = { poster ->
                    playPosterById(poster.id)
                    showAccountHub = false
                },
                onClearHistory = {
                    historyClearedAt = System.currentTimeMillis()
                    scope.launch {
                        customVodItems.forEach { repository.savePlaybackPosition(it.streamUrl, 0L) }
                    }
                    statusMessage = "Historial limpiado."
                },
                onRefreshLists = { triggerRefresh() },
                onOpenUrlLock = { showPinDialog = true },
                onLogout = {
                    showAccountHub = false
                    activeMedia = null
                    scope.launch { repository.logoutFixed() }
                }
            )
        } else {
            Row(modifier = Modifier.fillMaxSize()) {
                XuperSidebar(
                    selected = selectedSection,
                    onSelect = { selectedSection = it }
                )

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxHeight()
                        .background(XuperBg)
                ) {
                    XuperTopBar(
                        clockText = clockText,
                        serverLabel = BuiltinServers.bySlot(activeServerSlot).shortName,
                        isSearchOpen = isSearchOpen,
                        searchQuery = searchQuery,
                        isBusy = isBusy,
                        onSearchChange = { searchQuery = it },
                        onToggleSearch = { isSearchOpen = it },
                        onOpenServers = { showServerDialog = true },
                        onOpenLockUrl = { showPinDialog = true },
                        onOpenHistory = {
                            accountInitialTab = AccountHubTab.MI_LISTA
                            showAccountHub = true
                        },
                        onRefresh = { triggerRefresh() },
                        onOpenAccount = {
                            accountInitialTab = AccountHubTab.MI_CUENTA
                            showAccountHub = true
                        }
                    )

                    if (statusMessage != null || isBusy) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(XuperCard)
                                .padding(horizontal = 12.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            if (isBusy) {
                                CircularProgressIndicator(
                                    modifier = Modifier.size(14.dp),
                                    color = XuperCyan,
                                    strokeWidth = 2.dp
                                )
                            }
                            Text(
                                text = statusMessage ?: "Cargando canales...",
                                color = XuperCyan,
                                fontSize = 11.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    if (activeMedia != null) {
                        val currentChannel = activeMedia?.channel?.let { ch ->
                            allChannels.firstOrNull { channelPosterId(it) == channelPosterId(ch) } ?: ch
                        }
                        val currentIdx = filteredChannels.indexOfFirst { channelPosterId(it) == activeMedia?.id }

                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(208.dp)
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .border(1.dp, XuperBorder, RoundedCornerShape(10.dp))
                        ) {
                            PlayerPane(
                                streamUrl = activeMedia?.streamUrl,
                                channelTitle = activeMedia?.title.orEmpty(),
                                subtitle = activeMedia?.subtitle.orEmpty(),
                                isVod = activeMedia?.isVod == true,
                                initialPositionMs = if (activeMedia?.isVod == true) {
                                    playbackPositions[activeMedia?.streamUrl] ?: 0L
                                } else {
                                    0L
                                },
                                isFullscreen = false,
                                hasPrevious = currentIdx > 0,
                                hasNext = currentIdx in 0 until filteredChannels.lastIndex,
                                onPrevious = { if (currentIdx > 0) playChannel(filteredChannels[currentIdx - 1]) },
                                onNext = {
                                    if (currentIdx in 0 until filteredChannels.lastIndex) {
                                        playChannel(filteredChannels[currentIdx + 1])
                                    }
                                },
                                onSavePosition = { pos ->
                                    val url = activeMedia?.streamUrl
                                    if (!url.isNullOrBlank()) {
                                        scope.launch { repository.savePlaybackPosition(url, pos) }
                                    }
                                },
                                onToggleFullscreen = { isFullscreen = true },
                                modifier = Modifier.fillMaxSize()
                            )

                            Row(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .padding(8.dp),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                if (currentChannel != null) {
                                    MiniActionPill(
                                        label = if (currentChannel.isFavorite) "★ Fav" else "☆ Fav",
                                        color = if (currentChannel.isFavorite) XuperGold else XuperTextPrimary,
                                        onClick = { scope.launch { repository.toggleFavorite(currentChannel) } }
                                    )
                                }
                                MiniActionPill(
                                    label = "✕",
                                    color = XuperRed,
                                    onClick = { activeMedia = null }
                                )
                            }
                        }
                    }

                    val groupedRows = remember(filteredChannels, filteredVod, playbackPositions, selectedSection) {
                        val rows = mutableListOf<Pair<String, List<XuperPosterData>>>()
                        if (filteredVod.isNotEmpty()) {
                            rows.add(
                                "Mi Catálogo VOD (${filteredVod.size})" to
                                    filteredVod.map { vodToPoster(it, playbackPositions) }.distinctBy { it.id }
                            )
                        }
                        val byCat = filteredChannels.groupBy { it.category.ifBlank { "General" } }
                        byCat.entries
                            .sortedByDescending { it.value.size }
                            .take(18)
                            .forEach { (cat, list) ->
                                rows.add(
                                    "$cat (${list.size})" to
                                        list.take(35).map { channelToPoster(it) }.distinctBy { it.id }
                                )
                            }
                        rows
                    }

                    if (groupedRows.isEmpty()) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth()
                                .padding(20.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = if (isBusy) {
                                        "Descargando canales..."
                                    } else {
                                        "Sin contenido en ${selectedSection.label}"
                                    },
                                    color = XuperTextMuted,
                                    fontSize = 14.sp
                                )
                                Button(
                                    onClick = { showPinDialog = true },
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = XuperBlue,
                                        contentColor = Color.White
                                    )
                                ) {
                                    Text("Agregar código o URL", fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    } else {
                        LazyColumn(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxWidth(),
                            contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(16.dp)
                        ) {
                            items(groupedRows, key = { it.first }) { (title, posters) ->
                                XuperPosterRow(
                                    sectionTitle = title,
                                    items = posters,
                                    onItemClick = { playPosterById(it.id) }
                                )
                            }
                        }
                    }
                }
            }
        }

        if (showWelcomeNotice) {
            AlertDialog(
                onDismissRequest = { showWelcomeNotice = false },
                containerColor = XuperSurface,
                title = {
                    Text(
                        text = "Bienvenido a HEIDER TV",
                        color = XuperCyan,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(welcomeMessage, color = XuperTextPrimary, fontSize = 13.sp)
                        Text(
                            text = "$APP_CREATOR_TEXT • $APP_CREATED_DATE",
                            color = XuperTextMuted,
                            fontSize = 11.sp
                        )
                    }
                },
                confirmButton = {
                    Button(
                        onClick = { showWelcomeNotice = false },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = XuperBlue,
                            contentColor = Color.White
                        )
                    ) {
                        Text("Entrar", fontWeight = FontWeight.Bold)
                    }
                }
            )
        }

        if (showServerDialog) {
            AlertDialog(
                onDismissRequest = { showServerDialog = false },
                containerColor = XuperSurface,
                title = {
                    Text("Servidores Gratis • HEIDER TV", color = XuperGold, fontWeight = FontWeight.Bold)
                },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        BuiltinServers.OPTIONS.forEach { server ->
                            val selected = server.slot == activeServerSlot
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (selected) XuperBlue else XuperCard)
                                    .border(1.dp, if (selected) XuperCyan else XuperBorder, RoundedCornerShape(8.dp))
                                    .clickable {
                                        showServerDialog = false
                                        scope.launch {
                                            isBusy = true
                                            statusMessage = "Cargando ${server.shortName}..."
                                            val res = repository.switchToServerSlot(server.slot)
                                            isBusy = false
                                            res.onSuccess { statusMessage = "${server.shortName}: ${it.totalCount} canales." }
                                                .onFailure { statusMessage = it.message ?: "Error al cambiar lista." }
                                        }
                                    }
                                    .focusable()
                                    .padding(10.dp)
                            ) {
                                Text(server.title, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                Text(server.description, color = XuperTextMuted, fontSize = 10.sp)
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showServerDialog = false }) {
                        Text("Cerrar", color = XuperCyan)
                    }
                }
            )
        }

        if (showPinDialog) {
            UrlLockPinDialog(
                onDismiss = { showPinDialog = false },
                onUnlocked = {
                    showPinDialog = false
                    showAdminDialog = true
                }
            )
        }

        if (showAdminDialog) {
            AdminUrlManagerDialog(
                savedPlaylistUrls = playlistUrls,
                vodEntries = customVodItems.map { AdminVodEntry(it.id, it.category, it.seriesName, it.title) },
                isLockedUrl = { BuiltinServers.isLockedUrl(it) },
                onDismiss = { showAdminDialog = false },
                onAddPlaylist = { input, done ->
                    scope.launch {
                        val res = repository.addCustomPlaylist(input)
                        res.onSuccess {
                            statusMessage = "Lista agregada: ${it.loadedCount} canales."
                            done(true, null)
                        }.onFailure {
                            done(false, it.message ?: "No se pudo cargar la lista.")
                        }
                    }
                },
                onRemovePlaylist = { url ->
                    scope.launch {
                        if (repository.removeCustomPlaylistUrl(url)) {
                            repository.refreshActiveList()
                            statusMessage = "Lista eliminada."
                        }
                    }
                },
                onResetCustomPlaylists = {
                    scope.launch {
                        isBusy = true
                        repository.clearCustomPlaylistsOnly()
                        isBusy = false
                        statusMessage = "Listas restauradas a la base."
                    }
                },
                onAddVod = { cat, series, title, link ->
                    scope.launch {
                        repository.addCustomVodItem(cat, series, title, link)
                        statusMessage = "Agregado a $cat."
                    }
                },
                onRemoveVod = { id ->
                    scope.launch {
                        repository.removeCustomVodItem(id)
                        statusMessage = "Elemento eliminado."
                    }
                }
            )
        }
    }
}

@Composable
private fun HeiderLoginScreen(onLoginSuccess: (String) -> Unit) {
    var userInput by rememberSaveable { mutableStateOf(FIXED_USERNAME) }
    var passInput by rememberSaveable { mutableStateOf("") }
    var showPass by rememberSaveable { mutableStateOf(false) }
    var errorText by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(XuperBg)
            .padding(20.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(
            modifier = Modifier
                .widthIn(max = 360.dp)
                .fillMaxWidth()
                .clip(RoundedCornerShape(14.dp))
                .background(XuperSurface)
                .border(1.dp, XuperBorder, RoundedCornerShape(14.dp))
                .padding(20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_heider_tv),
                contentDescription = "HEIDER TV",
                contentScale = ContentScale.Fit,
                modifier = Modifier.size(64.dp)
            )
            Text("HEIDER TV", color = XuperTextPrimary, fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
            OutlinedTextField(
                value = userInput,
                onValueChange = { userInput = it; errorText = null },
                label = { Text("Usuario") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = passInput,
                onValueChange = { passInput = it; errorText = null },
                label = { Text("Contraseña") },
                singleLine = true,
                visualTransformation = if (showPass) VisualTransformation.None else PasswordVisualTransformation(),
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                trailingIcon = {
                    TextButton(onClick = { showPass = !showPass }) {
                        Text(if (showPass) "Ocultar" else "Ver", color = XuperCyan, fontSize = 11.sp)
                    }
                },
                modifier = Modifier.fillMaxWidth()
            )
            if (errorText != null) {
                Text(errorText.orEmpty(), color = XuperRed, fontSize = 11.sp)
            }
            Button(
                onClick = {
                    if (userInput.trim().equals(FIXED_USERNAME, ignoreCase = true) &&
                        passInput.trim() == FIXED_PASSWORD
                    ) {
                        onLoginSuccess(FIXED_USERNAME)
                    } else {
                        errorText = "Usuario o contraseña incorrectos."
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = XuperBlue, contentColor = Color.White),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Ingresar a HEIDER TV", fontWeight = FontWeight.Bold)
            }
            Text("$APP_CREATOR_TEXT • $APP_CREATED_DATE", color = XuperTextMuted, fontSize = 10.sp)
        }
    }
}

@Composable
private fun MiniActionPill(label: String, color: Color, onClick: () -> Unit) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(Color(0xCC090D12))
            .border(1.dp, XuperBorder, RoundedCornerShape(6.dp))
            .clickable(onClick = onClick)
            .focusable()
            .padding(horizontal = 8.dp, vertical = 4.dp)
    ) {
        Text(label, color = color, fontSize = 10.sp, fontWeight = FontWeight.Bold)
    }
}

private fun channelPosterId(ch: ChannelEntity): String = "ch:${ch.streamUrl}|${ch.category}"

private fun matchesSection(ch: ChannelEntity, section: XuperSection): Boolean {
    val text = "${ch.category} ${ch.name}".lowercase(Locale.ROOT)
    return when (section) {
        XuperSection.TV, XuperSection.GRATIS, XuperSection.DESTACADOS, XuperSection.EXPLORAR -> true
        XuperSection.PELICULA -> listOf("cine", "peli", "movie", "film").any { text.contains(it) }
        XuperSection.SERIES -> listOf("serie", "novela", "drama").any { text.contains(it) }
        XuperSection.CRISTIANO -> listOf("crist", "relig", "dios", "jesus", "enlace", "evang").any { text.contains(it) }
        XuperSection.KIDS -> listOf("kid", "infant", "niñ", "cartoon", "disney").any { text.contains(it) }
        XuperSection.ANIME -> listOf("anime", "animac", "manga").any { text.contains(it) }
    }
}

private fun channelToPoster(ch: ChannelEntity, badgeOverride: String? = null): XuperPosterData {
    val cat = ch.category.lowercase(Locale.ROOT)
    val accent = when {
        cat.contains("deport") || cat.contains("sport") -> 0xFF14532D
        cat.contains("cine") || cat.contains("movie") -> 0xFF4C1D95
        cat.contains("crist") || cat.contains("relig") -> 0xFF78350F
        cat.contains("kid") || cat.contains("infant") -> 0xFF0369A1
        else -> 0xFF1E293B
    }
    return XuperPosterData(
        id = channelPosterId(ch),
        title = ch.name,
        badge = badgeOverride ?: ch.category.ifBlank { "EN VIVO" },
        imageUrl = ch.logoUrl,
        accentHex = accent
    )
}

private fun vodToPoster(vod: CustomVodRecord, positions: Map<String, Long>): XuperPosterData {
    val pos = positions[vod.streamUrl] ?: 0L
    val progress = if (pos > 3_000L) "Ya miró hasta ${formatMs(pos)}" else ""
    return XuperPosterData(
        id = "vod:${vod.id}",
        title = vod.seriesName.ifBlank { vod.title },
        badge = vod.title.ifBlank { vod.category },
        accentHex = 0xFF1D4ED8,
        progressLabel = progress
    )
}

private fun currentClockText(): String =
    SimpleDateFormat("hh:mm a", Locale.US).format(Date())

private fun formatMs(ms: Long): String {
    val totalSec = (ms / 1000L).coerceAtLeast(0L)
    val h = totalSec / 3600L
    val m = (totalSec % 3600L) / 60L
    val s = totalSec % 60L
    return if (h > 0) {
        String.format(Locale.US, "%02d:%02d:%02d", h, m, s)
    } else {
        String.format(Locale.US, "%02d:%02d", m, s)
    }
}
