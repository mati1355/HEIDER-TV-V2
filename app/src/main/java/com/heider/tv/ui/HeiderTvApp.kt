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
    "
