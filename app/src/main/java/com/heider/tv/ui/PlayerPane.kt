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
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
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
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.exoplayer.trackselection.DefaultTrackSelector
import androidx.media3.ui.PlayerView
import com.heider.tv.R
import kotlinx.coroutines.delay
import java.util.Locale

private const val MAX_AUTO_RETRIES = 3

private enum class QualityPreset(
    val label: String,
    val maxWidth: Int?,
    val maxHeight: Int?
) {
    SD_480("480p", 854, 480),
    HD_720("720p", 1280, 720),
    AUTO("Auto", null, null)
}

@OptIn(UnstableApi::class)
@Composable
fun PlayerPane(
    streamUrl: String?,
    channelTitle: String,
    modifier: Modifier = Modifier,
    isFullscreen: Boolean = false,
    onToggleFullscreen: () -> Unit = {}
) {
    val context = LocalContext.current
    val lifecycleOwner = remember(context) { context as? LifecycleOwner }
    val currentUrl by rememberUpdatedState(streamUrl)

    var isBuffering by remember { mutableStateOf(false) }
    var isAutoRetrying by remember { mutableStateOf(false) }
    var autoRetryAttempt by remember { mutableIntStateOf(0) }
    var playbackError by remember { mutableStateOf<String?>(null) }
    var playbackErrorDetail by remember { mutableStateOf<String?>(null) }
    var retryCount by remember { mutableIntStateOf(0) }
    var selectedQuality by remember { mutableStateOf(QualityPreset.SD_480) }
    var speedText by remember { mutableStateOf("0 KB/S") }

    val exoPlayer = remember(context) {
        val httpDataSourceFactory = DefaultHttpDataSource.Factory()
            .setUserAgent(
                "Mozilla/5.0 (Linux; Android 12) AppleWebKit/537.36 " +
                    "(KHTML, like Gecko) Chrome/124.0.0.0 Mobile Safari/537.36"
            )
            .setAllowCrossProtocolRedirects(true)
            .setConnectTimeoutMs(20_000)
            .setReadTimeoutMs(30_000)

        val mediaSourceFactory = DefaultMediaSourceFactory(httpDataSourceFactory)

        val trackSelector = DefaultTrackSelector(context).apply {
            setParameters(
                buildUponParameters()
                    .setMaxVideoSize(854, 480)
            )
        }

        ExoPlayer.Builder(context)
            .setMediaSourceFactory(mediaSourceFactory)
            .setTrackSelector(trackSelector)
            .build()
            .apply {
                playWhenReady = true
            }
    }

    LaunchedEffect(exoPlayer, selectedQuality) {
        val maxW = selectedQuality.maxWidth
        val maxH = selectedQuality.maxHeight
        val baseParams = exoPlayer.trackSelectionParameters.buildUpon()
        val updatedParams = if (maxW != null && maxH != null) {
            baseParams.setMaxVideoSize(maxW, maxH).build()
        } else {
            baseParams.clearVideoSizeConstraints().build()
        }
        exoPlayer.trackSelectionParameters = updatedParams
    }

    DisposableEffect(exoPlayer) {
        val listener = object : Player.Listener {
            override fun onPlaybackStateChanged(playbackState: Int) {
                isBuffering = playbackState == Player.STATE_BUFFERING
                if (playbackState == Player.STATE_READY) {
                    autoRetryAttempt = 0
                    isAutoRetrying = false
                    playbackError = null
                    playbackErrorDetail = null
                }
            }

            override fun onPlayerError(error: PlaybackException) {
                if (isRetryableError(error) && autoRetryAttempt < MAX_AUTO_RETRIES) {
                    autoRetryAttempt += 1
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
            exoPlayer.removeListener(listener)
            exoPlayer.release()
        }
    }

    DisposableEffect(lifecycleOwner, exoPlayer) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_PAUSE,
                Lifecycle.Event.ON_STOP -> exoPlayer.pause()

                Lifecycle.Event.ON_RESUME -> {
                    if (!currentUrl.isNullOrBlank() && playbackError == null) {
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

    LaunchedEffect(streamUrl, retryCount) {
        speedText = "0 KB/S"
        autoRetryAttempt = 0
        isAutoRetrying = false
        playbackError = null
        playbackErrorDetail = null
        if (streamUrl.isNullOrBlank()) {
            isBuffering = false
            exoPlayer.stop()
            exoPlayer.clearMediaItems()
        } else {
            isBuffering = true
            exoPlayer.setMediaItem(MediaItem.fromUri(streamUrl))
            exoPlayer.prepare()
            exoPlayer.playWhenReady = true
        }
    }

    LaunchedEffect(streamUrl, isAutoRetrying, autoRetryAttempt) {
        val url = streamUrl
        if (!isAutoRetrying || url.isNullOrBlank()) return@LaunchedEffect
        delay(1_500L)
        exoPlayer.setMediaItem(MediaItem.fromUri(url))
        exoPlayer.prepare()
        exoPlayer.playWhenReady = true
    }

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
        modifier = modifier.background(Color.Black),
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
                    text = "Selecciona un canal",
                    color = Color(0xFFF8FAFC),
                    fontSize = 16.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Elige una señal a la derecha o carga una lista M3U arriba.",
                    color = Color(0xFF94A3B8),
                    fontSize = 12.sp,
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
                        useController = true
                        player = exoPlayer
                    }
                },
                update = { view ->
                    if (view.player !== exoPlayer) {
                        view.player = exoPlayer
                    }
                    view.useController = playbackError == null
                }
            )

            if (playbackError == null) {
                Row(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xBF060E1A))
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

                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(end = 10.dp, bottom = 52.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0xB3060E1A))
                        .border(1.dp, Color(0x6638BDF8), RoundedCornerShape(6.dp))
                        .clickable(onClick = onToggleFullscreen)
                        .focusable()
                        .padding(6.dp),
                    contentAlignment = Alignment.Center
                ) {
                    FullscreenCornerIcon(
                        isFullscreen = isFullscreen,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            if (isBuffering && playbackError == null) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    CircularProgressIndicator(
                        color = Color(0xFF38BDF8),
                        strokeWidth = 3.5.dp,
                        modifier = Modifier.size(44.dp)
                    )
                    if (isAutoRetrying) {
                        Text(
                            text = "Reconectando ($autoRetryAttempt/$MAX_AUTO_RETRIES)...",
                            color = Color(0xFFFACC15),
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                    if (speedText.isNotBlank()) {
                        Text(
                            text = speedText,
                            color = Color(0xFFF8FAFC),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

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
                    Button(
                        onClick = { retryCount += 1 }
                    ) {
                        Text(text = "Reintentar")
                    }
                }
            }
        }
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
            .padding(horizontal = 8.dp, vertical = 4.dp),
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

@OptIn(UnstableApi::class)
private fun isRetryableError(error: PlaybackException): Boolean {
    val httpCode = (error.cause as? HttpDataSource.InvalidResponseCodeException)?.responseCode
    return when (error.errorCode) {
        PlaybackException.ERROR_CODE_BEHIND_LIVE_WINDOW,
        PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_FAILED,
        PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_TIMEOUT -> true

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
            httpCode == 404 -> "Canal no encontrado o fragmento vencido (404)."
            httpCode != null && httpCode in 500..599 ->
                "El servidor del canal está caído o saturado ($httpCode)."
            else -> "El servidor rechazó el canal (código ${httpCode ?: "?"})."
        }

        PlaybackException.ERROR_CODE_IO_FILE_NOT_FOUND ->
            "El enlace de este canal ya no existe."

        PlaybackException.ERROR_CODE_BEHIND_LIVE_WINDOW ->
            "La transmisión en vivo se desfasó. Toca Reintentar."

        PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_FAILED,
        PlaybackException.ERROR_CODE_IO_NETWORK_CONNECTION_TIMEOUT ->
            "Sin respuesta de red o tiempo agotado (revisa Wi-Fi o señal)."

        PlaybackException.ERROR_CODE_PARSING_CONTAINER_UNSUPPORTED,
        PlaybackException.ERROR_CODE_PARSING_MANIFEST_UNSUPPORTED ->
            "Formato de señal no soportado por el reproductor."

        PlaybackException.ERROR_CODE_DECODER_INIT_FAILED ->
            "El celular no pudo decodificar este video."

        else -> "No se pudo reproducir este canal."
    }
}
