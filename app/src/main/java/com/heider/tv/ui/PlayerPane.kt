package com.heider.tv.ui

import android.net.TrafficStats
import android.os.Process
import android.view.ViewGroup
import androidx.annotation.OptIn
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.LifecycleOwner
import androidx.media3.common.MediaItem
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.datasource.HttpDataSource
import androidx.media3.exoplayer.DefaultLoadControl
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.exoplayer.trackselection.DefaultTrackSelector
import androidx.media3.ui.PlayerView
import com.heider.tv.R
import kotlinx.coroutines.delay
import java.util.Locale

private const val MAX_AUTO_RETRIES = 5

private enum class QualityPreset(
    val label: String,
    val maxWidth: Int?,
    val maxHeight: Int?,
    val maxBitrate: Int?,
    val forceLowest: Boolean
) {
    LOW_360("360p", 640, 360, 900_000, true),
    SD_480("480p", 854, 480, 1_800_000, false),
    HD_720("720p", 1280, 720, 3_500_000, false),
    AUTO("Auto", null, null, null, false)
}

@OptIn(UnstableApi::class)
@Composable
fun PlayerPane(
    streamUrl: String?,
    channelTitle: String,
    modifier: Modifier = Modifier,
    subtitle: String = "",
    isVod: Boolean = false,
    initialPositionMs: Long = 0L,
    isFullscreen: Boolean = false,
    hasPrevious: Boolean = false,
    hasNext: Boolean = false,
    onPrevious: () -> Unit = {},
    onNext: () -> Unit = {},
    onSavePosition: (Long) -> Unit = {},
    onPlaybackEnded: () -> Unit = {},
    onToggleFullscreen: () -> Unit = {}
) {
    val context = LocalContext.current
    val lifecycleOwner = remember(context) { context as? LifecycleOwner }

    val latestUrl by rememberUpdatedState(streamUrl)
    val latestIsVod by rememberUpdatedState(isVod)
    val latestSavePosition by rememberUpdatedState(onSavePosition)
    val latestPlaybackEnded by rememberUpdatedState(onPlaybackEnded)

    var isBuffering by remember { mutableStateOf(false) }
    var isPlaying by remember { mutableStateOf(false) }
    var isAutoRetrying by remember { mutableStateOf(false) }
    var autoRetryAttempt by remember { mutableIntStateOf(0) }
    var retryNeedsLiveReset by remember { mutableStateOf(false) }
    var playbackError by remember { mutableStateOf<String?>(null) }
    var playbackErrorDetail by remember { mutableStateOf<String?>(null) }
    var retryCount by remember { mutableIntStateOf(0) }
    var selectedQuality by remember { mutableStateOf(QualityPreset.LOW_360) }
    var speedText by remember { mutableStateOf("0 KB/S") }
    var showControls by remember { mutableStateOf(true) }
    var currentPosMs by remember { mutableStateOf(0L) }
    var durationMs by remember { mutableStateOf(0L) }
    var isDraggingSlider by remember { mutableStateOf(false) }
    var sliderPosMs by remember { mutableStateOf(0L) }

    val exoPlayer = remember(context) {
        val httpDataSourceFactory = DefaultHttpDataSource.Factory()
            .setUserAgent(
                "Mozilla/5.0 (Linux; Android 12) AppleWebKit/537.36 " +
                    "(KHTML, like Gecko) Chrome/124.0.0.0 Mobile Safari/537.36"
            )
            .setAllowCrossProtocolRedirects(true)
            .setConnectTimeoutMs(25_000)
            .setReadTimeoutMs(35_000)

        val mediaSourceFactory = DefaultMediaSourceFactory(httpDataSourceFactory)

        // Búfer ampliado para sostener la reproducción con poca señal
        val loadControl = DefaultLoadControl.Builder()
            .setBufferDurationsMs(
                15_000,
                60_000,
                1_500,
                3_000
            )
            .setPrioritizeTimeOverSizeThresholds(true)
            .build()

        val trackSelector = DefaultTrackSelector(context).apply {
            setParameters(
                buildUponParameters()
                    .setMaxVideoSize(640, 360)
                    .setMaxVideoBitrate(900_000)
                    .setForceLowestBitrate(true)
            )
        }

        ExoPlayer.Builder(context)
            .setMediaSourceFactory(mediaSourceFactory)
            .setLoadControl(loadControl)
            .setTrackSelector(trackSelector)
            .build()
            .apply {
                playWhenReady = true
            }
    }

    LaunchedEffect(exoPlayer, selectedQuality) {
        val baseParams = exoPlayer.trackSelectionParameters.buildUpon()
            .setForceLowestBitrate(selectedQuality.forceLowest)
        val maxW = selectedQuality.maxWidth
        val maxH = selectedQuality.maxHeight
        val maxBr = selectedQuality.maxBitrate
        if (maxW != null && maxH != null) {
            baseParams.setMaxVideoSize(maxW, maxH)
        } else {
            baseParams.clearVideoSizeConstraints()
        }
        if (maxBr != null) {
            baseParams.setMaxVideoBitrate(maxBr)
        } else {
            baseParams.setMaxVideoBitrate(Int.MAX_VALUE)
        }
        exoPlayer.trackSelectionParameters = baseParams.build()
    }

    DisposableEffect(exoPlayer) {
        val listener = object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                isBuffering = playbackState == Player.STATE_BUFFERING
                isPlaying = exoPlayer.isPlaying
                if (playbackState == Player.STATE_READY) {
                    autoRetryAttempt = 0
                    isAutoRetrying = false
                    retryNeedsLiveReset = false
                    playbackError = null
                    playbackErrorDetail = null
                } else if (playbackState == Player.STATE_ENDED && latestIsVod) {
                    latestSavePosition(0L)
                    latestPlaybackEnded()
                }
            }

            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
            }

            override fun onPlayerError(error: PlaybackException) {
                if (isRetryableError(error) && autoRetryAttempt < MAX_AUTO_RETRIES) {
                    autoRetryAttempt += 1
                    retryNeedsLiveReset =
                        error.errorCode == PlaybackException.ERROR_CODE_BEHIND_LIVE_WINDOW
                    isAutoRetrying = true
                    isBuffering = true
                    playbackError = null
                    playbackErrorDetail = null
                } else {
                    isAutoRetrying = false
                    isBuffering = false
                    playbackError = buildReadableError(error)
                    val causeText = error.cause?.message?.take(120)
                    playbackErrorDetail = if (!causeText.isNullOrBlank()) {
                        "${error.errorCodeName} • $causeText"
                    } else {
                        error.errorCodeName
                    }
                }
            }
        }
        exoPlayer.addListener(listener)
        onDispose {
            if (latestIsVod && exoPlayer.currentPosition > 3_000L) {
                latestSavePosition(exoPlayer.currentPosition)
            }
            exoPlayer.removeListener(listener)
            exoPlayer.release()
        }
    }

    DisposableEffect(lifecycleOwner, exoPlayer) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE,
                Lifecycle.Event.ON_STOP -> {
                    if (latestIsVod && exoPlayer.currentPosition > 3_000L) {
                        latestSavePosition(exoPlayer.currentPosition)
                    }
                    exoPlayer.pause()
                }

                Lifecycle.Event.ON_RESUME -> {
                    if (!latestUrl.isNullOrBlank() && playbackError == null) {
                        exoPlayer.play()
                    }
                }

                else -> Unit
            }
        }
        lifecycleOwner?.lifecycle?.addObserver(observer)
        onDispose {
            lifecycleOwner?.lifecycle?.removeObserver(observer)
        }
    }

    DisposableEffect(streamUrl) {
        onDispose {
            if (latestIsVod && exoPlayer.currentPosition > 3_000L &&
                exoPlayer.playbackState != Player.STATE_ENDED
            ) {
                latestSavePosition(exoPlayer.currentPosition)
            }
        }
    }

    LaunchedEffect(streamUrl, retryCount) {
        speedText = "0 KB/S"
        autoRetryAttempt = 0
        isAutoRetrying = false
        retryNeedsLiveReset = false
        playbackError = null
        playbackErrorDetail = null
        showControls = true
        currentPosMs = if (isVod) initialPositionMs.coerceAtLeast(0L) else 0L
        durationMs = 0L

        if (streamUrl.isNullOrBlank()) {
            isBuffering = false
            exoPlayer.stop()
            exoPlayer.clearMediaItems()
        } else {
            isBuffering = true
            val mediaItem = MediaItem.fromUri(streamUrl)
            if (isVod && initialPositionMs > 3_000L) {
                exoPlayer.setMediaItem(mediaItem, initialPositionMs)
            } else {
                exoPlayer.setMediaItem(mediaItem)
            }
            exoPlayer.prepare()
            exoPlayer.playWhenReady = true
        }
    }

    LaunchedEffect(streamUrl, isAutoRetrying, autoRetryAttempt) {
        val url = streamUrl
        if (!isAutoRetrying || url.isNullOrBlank()) return@LaunchedEffect
        val waitMs = (1_200L * autoRetryAttempt).coerceAtMost(5_000L)
        delay(waitMs)
        val resumePos = if (isVod) exoPlayer.currentPosition.coerceAtLeast(initialPositionMs) else 0L
        if (retryNeedsLiveReset && !isVod) {
            exoPlayer.seekToDefaultPosition()
            exoPlayer.prepare()
        } else {
            val mediaItem = MediaItem.fromUri(url)
            if (isVod && resumePos > 3_000L) {
                exoPlayer.setMediaItem(mediaItem, resumePos)
            } else {
                exoPlayer.setMediaItem(mediaItem)
            }
            exoPlayer.prepare()
        }
        exoPlayer.playWhenReady = true
    }

    // Actualiza barra de tiempo y guarda el punto exacto cada 4 segundos para no repetir
    LaunchedEffect(exoPlayer, streamUrl, isVod) {
        if (streamUrl.isNullOrBlank()) return@LaunchedEffect
        var tick = 0
        while (true) {
            delay(500L)
            val pos = exoPlayer.currentPosition.coerceAtLeast(0L)
            val dur = exoPlayer.duration.coerceAtLeast(0L)
            if (!isDraggingSlider) {
                currentPosMs = pos
            }
            durationMs = dur
            isPlaying = exoPlayer.isPlaying
            tick += 1
            if (isVod && tick >= 8 && exoPlayer.isPlaying && pos > 3_000L) {
                tick = 0
                latestSavePosition(pos)
            }
        }
    }

    // Oculta controles automáticamente después de 5 segundos reproduciendo
    LaunchedEffect(showControls, isPlaying, isBuffering, playbackError, isDraggingSlider) {
        if (showControls && isPlaying && !isBuffering && playbackError == null && !isDraggingSlider) {
            delay(5_000L)
            showControls = false
        }
    }

    // Velocidad de red en vivo
    LaunchedEffect(streamUrl, isBuffering, playbackError) {
        if (streamUrl.isNullOrBlank() || playbackError != null) {
            speedText = "0 KB/S"
            return@LaunchedEffect
        }
        if (!isBuffering) return@LaunchedEffect

        val uid = Process.myUid()
        var lastBytes = TrafficStats.getUidRxBytes(uid)
        var lastTime = System.currentTimeMillis()
        if (lastBytes < 0L) {
            speedText = ""
            return@LaunchedEffect
        }

        while (true) {
            delay(1_000L)
            val nowBytes = TrafficStats.getUidRxBytes(uid)
            val nowTime = System.currentTimeMillis()
            val deltaMs = (nowTime - lastTime).coerceAtLeast(1L)
            if (nowBytes >= lastBytes) {
                val kbps = ((nowBytes - lastBytes) * 1000.0 / deltaMs) / 1024.0
                speedText = if (kbps >= 1024.0) {
                    String.format(Locale.US, "%.1f MB/S", kbps / 1024.0)
                } else {
                    String.format(Locale.US, "%.0f KB/S", kbps)
                }
            }
            lastBytes = nowBytes
            lastTime = nowTime
        }
    }

    Box(
        modifier = modifier
            .background(Color.Black)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) {
                if (!streamUrl.isNullOrBlank() && playbackError == null) {
                    showControls = !showControls
                }
            },
        contentAlignment = Alignment.Center
    ) {
        if (streamUrl.isNullOrBlank()) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center,
                modifier = Modifier.padding(20.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.ic_heider_tv),
                    contentDescription = "HEIDER TV",
                    contentScale = ContentScale.Fit,
                    modifier = Modifier.size(84.dp)
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = "Selecciona un canal o película",
                    color = Color(0xFFF8FAFC),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.SemiBold,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Elige una señal a la derecha o abre Películas, Series o Cristiano.",
                    color = Color(0xFF94A3B8),
                    fontSize = 11.sp,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            AndroidView(
                modifier = Modifier.fillMaxSize(),
                factory = { viewContext ->
                    PlayerView(viewContext).apply {
                        layoutParams = ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                        )
                        useController = false
                        player = exoPlayer
                    }
                },
                update = { view ->
                    if (view.player !== exoPlayer) {
                        view.player = exoPlayer
                    }
                    view.useController = false
                }
            )

            // Controles profesionales sobre el video
            if (playbackError == null && (showControls || !isPlaying)) {
                // Barra superior del reproductor: título + calidad (poca señal)
                Row(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color(0xD9060E1A), Color.Transparent)
                            )
                        )
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = channelTitle.ifBlank { "HEIDER TV" },
                            color = Color.White,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        if (subtitle.isNotBlank()) {
                            Text(
                                text = subtitle,
                                color = Color(0xFFCBD5E1),
                                fontSize = 10.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xCC060E1A))
                            .border(1.dp, Color(0xFF203A59), RoundedCornerShape(8.dp))
                            .padding(3.dp),
                        horizontalArrangement = Arrangement.spacedBy(3.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        QualityPreset.values().forEach { preset ->
                            QualityChip(
                                label = preset.label,
                                isSelected = selectedQuality == preset,
                                onClick = { selectedQuality = preset }
                            )
                        }
                    }
                }

                // Controles centrales profesionales: Anterior | -10s | Play/Pausa | +10s | Siguiente
                Row(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .clip(RoundedCornerShape(28.dp))
                        .background(Color(0xB3060E1A))
                        .border(1.dp, Color(0x5538BDF8), RoundedCornerShape(28.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    TransportCircleButton(
                        symbol = "⏮",
                        enabled = hasPrevious,
                        sizeDp = 38,
                        onClick = {
                            showControls = true
                            onPrevious()
                        }
                    )

                    if (isVod) {
                        TransportTextButton(
                            label = "-10s",
                            onClick = {
                                showControls = true
                                val target = (exoPlayer.currentPosition - 10_000L).coerceAtLeast(0L)
                                exoPlayer.seekTo(target)
                                currentPosMs = target
                                latestSavePosition(target)
                            }
                        )
                    }

                    TransportCircleButton(
                        symbol = if (isPlaying) "⏸" else "▶",
                        enabled = true,
                        isPrimary = true,
                        sizeDp = 48,
                        onClick = {
                            showControls = true
                            if (exoPlayer.isPlaying) {
                                if (isVod && exoPlayer.currentPosition > 3_000L) {
                                    latestSavePosition(exoPlayer.currentPosition)
                                }
                                exoPlayer.pause()
                            } else {
                                if (exoPlayer.playbackState == Player.STATE_ENDED) {
                                    exoPlayer.seekTo(0L)
                                }
                                exoPlayer.play()
                            }
                        }
                    )

                    if (isVod) {
                        TransportTextButton(
                            label = "+10s",
                            onClick = {
                                showControls = true
                                val dur = exoPlayer.duration
                                val raw = exoPlayer.currentPosition + 10_000L
                                val target = if (dur > 0L) raw.coerceAtMost(dur) else raw
                                exoPlayer.seekTo(target)
                                currentPosMs = target
                                latestSavePosition(target)
                            }
                        )
                    }

                    TransportCircleButton(
                        symbol = "⏭",
                        enabled = hasNext,
                        sizeDp = 38,
                        onClick = {
                            showControls = true
                            onNext()
                        }
                    )
                }

                // Barra inferior: progreso (VOD) o insignia EN VIVO + reiniciar + pantalla completa
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, Color(0xE6060E1A))
                            )
                        )
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    if (isVod && durationMs > 0L) {
                        val shownPos = if (isDraggingSlider) sliderPosMs else currentPosMs
                        Slider(
                            value = shownPos.toFloat().coerceIn(0f, durationMs.toFloat()),
                            onValueChange = {
                                isDraggingSlider = true
                                sliderPosMs = it.toLong()
                                showControls = true
                            },
                            onValueChangeFinished = {
                                isDraggingSlider = false
                                exoPlayer.seekTo(sliderPosMs)
                                currentPosMs = sliderPosMs
                                latestSavePosition(sliderPosMs)
                            },
                            valueRange = 0f..durationMs.toFloat(),
                            colors = SliderDefaults.colors(
                                thumbColor = Color(0xFF38BDF8),
                                activeTrackColor = Color(0xFF38BDF8),
                                inactiveTrackColor = Color(0x6694A3B8)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(26.dp)
                        )
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        if (isVod) {
                            Text(
                                text = "${formatDuration(currentPosMs)} / ${formatDuration(durationMs)}",
                                color = Color(0xFFF8FAFC),
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Medium
                            )
                            if (currentPosMs > 5_000L) {
                                Box(
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(6.dp))
                                        .background(Color(0x9913263E))
                                        .border(1.dp, Color(0xFF38BDF8), RoundedCornerShape(6.dp))
                                        .clickable {
                                            exoPlayer.seekTo(0L)
                                            currentPosMs = 0L
                                            latestSavePosition(0L)
                                            exoPlayer.play()
                                        }
                                        .padding(horizontal = 7.dp, vertical = 3.dp)
                                ) {
                                    Text(
                                        text = "Desde 0",
                                        color = Color(0xFF38BDF8),
                                        fontSize = 10.sp,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        } else {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color(0xCCDC2626))
                                    .padding(horizontal = 7.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "● EN VIVO",
                                    color = Color.White,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Text(
                                text = "Modo ${selectedQuality.label}",
                                color = Color(0xFFCBD5E1),
                                fontSize = 10.sp
                            )
                        }

                        Spacer(modifier = Modifier.weight(1f))

                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xB3060E1A))
                                .border(1.dp, Color(0x8838BDF8), RoundedCornerShape(6.dp))
                                .clickable(onClick = onToggleFullscreen)
                                .focusable()
                                .padding(6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            FullscreenCornerIcon(
                                isFullscreen = isFullscreen,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }
            }

            // Indicador de carga / reconexión por poca señal
            if (isBuffering && playbackError == null) {
                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xB3060E1A))
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
                    CircularProgressIndicator(
                        color = Color(0xFF38BDF8),
                        strokeWidth = 3.dp,
                        modifier = Modifier.size(36.dp)
                    )
                    if (isAutoRetrying) {
                        Text(
                            text = "Estabilizando señal ($autoRetryAttempt/$MAX_AUTO_RETRIES)...",
                            color = Color(0xFFFACC15),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    if (speedText.isNotBlank()) {
                        Text(
                            text = speedText,
                            color = Color(0xFFF8FAFC),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            // Pantalla de error si los 5 reintentos fallan
            if (playbackError != null) {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(Color(0xE6060E1A))
                        .padding(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Text(
                        text = channelTitle.ifBlank { "Error de señal" },
                        color = Color(0xFFF8FAFC),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold,
                        textAlign = TextAlign.Center
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = playbackError.orEmpty(),
                        color = Color(0xFFF87171),
                        fontSize = 13.sp,
                        textAlign = TextAlign.Center
                    )
                    if (!playbackErrorDetail.isNullOrBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = playbackErrorDetail.orEmpty(),
                            color = Color(0xFF94A3B8),
                            fontSize = 10.sp,
                            textAlign = TextAlign.Center
                        )
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { retryCount += 1 },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF38BDF8),
                                contentColor = Color(0xFF060E1A)
                            )
                        ) {
                            Text(text = "Reintentar", fontWeight = FontWeight.Bold)
                        }
                        if (hasNext) {
                            Button(
                                onClick = onNext,
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color(0xFF13263E),
                                    contentColor = Color(0xFFF8FAFC)
                                )
                            ) {
                                Text(text = "Siguiente ⏭")
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TransportCircleButton(
    symbol: String,
    enabled: Boolean,
    isPrimary: Boolean = false,
    sizeDp: Int = 40,
    onClick: () -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }
    val bgColor = when {
        !enabled -> Color(0x4413263E)
        isPrimary -> Color(0xFF38BDF8)
        isFocused -> Color(0xFF193554)
        else -> Color(0xCC13263E)
    }
    val textColor = when {
        !enabled -> Color(0x6694A3B8)
        isPrimary -> Color(0xFF060E1A)
        else -> Color.White
    }

    Box(
        modifier = Modifier
            .size(sizeDp.dp)
            .clip(CircleShape)
            .background(bgColor)
            .border(
                width = 1.dp,
                color = if (isFocused || isPrimary) Color(0xFF38BDF8) else Color(0xFF203A59),
                shape = CircleShape
            )
            .onFocusChanged { isFocused = it.isFocused }
            .clickable(enabled = enabled, onClick = onClick)
            .focusable(enabled = enabled),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = symbol,
            color = textColor,
            fontSize = if (isPrimary) 19.sp else 15.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
private fun TransportTextButton(
    label: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xCC13263E))
            .border(1.dp, Color(0xFF203A59), RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .focusable()
            .padding(horizontal = 8.dp, vertical = 6.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = Color.White,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold
        )
    }
}

@Composable
private fun QualityChip(
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    var isFocused by remember { mutableStateOf(false) }
    val bgColor = if (isSelected) Color(0xFF38BDF8) else Color.Transparent
    val textColor = if (isSelected) Color(0xFF060E1A) else Color(0xFFF8FAFC)
    val borderColor = if (isFocused) Color(0xFF38BDF8) else Color.Transparent

    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .background(bgColor)
            .border(1.dp, borderColor, RoundedCornerShape(6.dp))
            .onFocusChanged { isFocused = it.isFocused }
            .clickable(onClick = onClick)
            .focusable()
            .padding(horizontal = 7.dp, vertical = 3.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            color = textColor,
            fontSize = 10.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium
        )
    }
}

@Composable
private fun FullscreenCornerIcon(
    isFullscreen: Boolean,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val s = size.minDimension
        val stroke = Stroke(
            width = 2.dp.toPx(),
            cap = StrokeCap.Round,
            join = StrokeJoin.Round
        )
        val pad = s * 0.14f
        val len = s * 0.24f
        val c = Color.White
        val path = Path().apply {
            if (!isFullscreen) {
                moveTo(pad, pad + len); lineTo(pad, pad); lineTo(pad + len, pad)
                moveTo(s - pad - len, pad); lineTo(s - pad, pad); lineTo(s - pad, pad + len)
                moveTo(pad, s - pad - len); lineTo(pad, s - pad); lineTo(pad + len, s - pad)
                moveTo(s - pad - len, s - pad); lineTo(s - pad, s - pad); lineTo(s - pad, s - pad - len)
            } else {
                moveTo(pad, pad + len); lineTo(pad + len, pad + len); lineTo(pad + len, pad)
                moveTo(s - pad - len, pad); lineTo(s - pad - len, pad + len); lineTo(s - pad, pad + len)
                moveTo(pad, s - pad - len); lineTo(pad + len, s - pad - len); lineTo(pad + len, s - pad)
                moveTo(s - pad - len, s - pad); lineTo(s - pad - len, s - pad - len); lineTo(s - pad, s - pad - len)
            }
        }
        drawPath(path = path, color = c, style = stroke)
    }
}

private fun formatDuration(ms: Long): String {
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

@OptIn(UnstableApi::class)
private fun isRetryableError(error: PlaybackException): Boolean {
    val httpCode = (error.cause as? HttpDataSource.InvalidResponseCodeException)?.responseCode
    return when (error.errorCode) {
        PlaybackException.ERROR_CODE_BEHIND_LIVE_WINDOW,
        PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_FAILED,
        PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_TIMEOUT,
        PlaybackException.ERROR_CODE_IO_UNSPECIFIED -> true

        PlaybackException.ERROR_CODE_IO_BAD_HTTP_STATUS ->
            httpCode == 404 || (httpCode != null && httpCode in 500..599)

        else -> false
    }
}

@OptIn(UnstableApi::class)
private fun buildReadableError(error: PlaybackException): String {
    val httpCode = (error.cause as? HttpDataSource.InvalidResponseCodeException)?.responseCode
    return when (error.errorCode) {
        PlaybackException.ERROR_CODE_IO_CLEARTEXT_NOT_PERMITTED ->
            "El canal usa http:// y la app bloqueó esa conexión."

        PlaybackException.ERROR_CODE_IO_BAD_HTTP_STATUS -> when {
            httpCode == 403 -> "El servidor bloqueó el acceso a este canal (403)."
            httpCode == 404 -> "Señal temporalmente caída o vencida (404)."
            httpCode != null && httpCode in 500..599 ->
                "El servidor del canal está saturado ($httpCode)."
            else -> "El servidor rechazó la señal (código ${httpCode ?: "?"})."
        }

        PlaybackException.ERROR_CODE_IO_FILE_NOT_FOUND ->
            "El enlace de esta señal ya no existe."

        PlaybackException.ERROR_CODE_BEHIND_LIVE_WINDOW ->
            "La transmisión en vivo se desfasó. Toca Reintentar."

        PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_FAILED,
        PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_TIMEOUT ->
            "Señal débil o sin respuesta de red. Cambia a 360p o reintenta."

        PlaybackException.ERROR_CODE_PARSING_CONTAINER_UNSUPPORTED,
        PlaybackException.ERROR_CODE_PARSING_MANIFEST_UNSUPPORTED ->
            "Formato de señal no soportado."

        PlaybackException.ERROR_CODE_DECODER_INIT_FAILED ->
            "El dispositivo no pudo decodificar este video."

        else -> "No se pudo reproducir esta señal."
    }
}
