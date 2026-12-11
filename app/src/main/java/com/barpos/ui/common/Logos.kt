package com.barpos.ui.common

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.net.Uri
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Anchor
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Celebration
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Cloud
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Flight
import androidx.compose.material.icons.filled.Landscape
import androidx.compose.material.icons.filled.Liquor
import androidx.compose.material.icons.filled.LocalBar
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.NightsStay
import androidx.compose.material.icons.filled.Paragliding
import androidx.compose.material.icons.filled.RocketLaunch
import androidx.compose.material.icons.filled.SportsBar
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.WineBar
import androidx.compose.material.icons.outlined.AddPhotoAlternate
import androidx.compose.material.icons.outlined.FileUpload
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.barpos.R
import com.barpos.ui.theme.FknfCrimsonBright
import com.barpos.ui.theme.Rose
import com.barpos.ui.theme.TextMuted
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import kotlin.math.min

/** A built-in logo: a glyph (or the app's own parachute art) on a gradient tile. */
class LogoOption(
    val id: String,
    val name: String,
    val colors: List<Color>,
    val icon: ImageVector? = null,
    val tint: Color = Color.White,
) {
    /** Null icon means the app's own parachute-and-beer art. */
    val isParachute: Boolean get() = icon == null
}

const val CUSTOM_LOGO_ID = "custom"

/** Twenty logos to choose from. The first one is the default. */
val BUILT_IN_LOGOS: List<LogoOption> = listOf(
    LogoOption("fknf", "FKNF faldskærm", listOf(Color(0xFFFF2A72), Color(0xFFC60751), Color(0xFF8E0539))),
    LogoOption("chute_night", "Faldskærm, nat", listOf(Color(0xFF3B4C8C), Color(0xFF141B33))),
    LogoOption("chute_sky", "Faldskærm, himmel", listOf(Color(0xFF4FB6FF), Color(0xFF1661C4))),
    LogoOption("beer", "Ølkrus", listOf(Color(0xFFFFC24A), Color(0xFFD9780F)), Icons.Filled.SportsBar),
    LogoOption("cocktail", "Cocktail", listOf(Color(0xFFB36BFF), Color(0xFF5B21B6)), Icons.Filled.LocalBar),
    LogoOption("wine", "Vin", listOf(Color(0xFFE0475F), Color(0xFF6E0F25)), Icons.Filled.WineBar),
    LogoOption("coffee", "Kaffe", listOf(Color(0xFFC08A5B), Color(0xFF5A3418)), Icons.Filled.LocalCafe),
    LogoOption("bottle", "Flaske", listOf(Color(0xFF2DD4BF), Color(0xFF0F6B63)), Icons.Filled.Liquor),
    LogoOption("paraglider", "Paraglider", listOf(Color(0xFF38BDF8), Color(0xFF0369A1)), Icons.Filled.Paragliding),
    LogoOption("plane", "Fly", listOf(Color(0xFF60A5FA), Color(0xFF1E3A8A)), Icons.Filled.Flight),
    LogoOption("rocket", "Raket", listOf(Color(0xFFFF8A4C), Color(0xFFC2410C)), Icons.Filled.RocketLaunch),
    LogoOption("cloud", "Sky", listOf(Color(0xFF93C5FD), Color(0xFF2563EB)), Icons.Filled.Cloud),
    LogoOption("star", "Stjerne", listOf(Color(0xFFFDE68A), Color(0xFFF59E0B)), Icons.Filled.Star),
    LogoOption("bolt", "Lyn", listOf(Color(0xFF374151), Color(0xFF0B0F1A)), Icons.Filled.Bolt, tint = Color(0xFFFFC857)),
    LogoOption("flame", "Flamme", listOf(Color(0xFFFF7A45), Color(0xFFD61F1F)), Icons.Filled.LocalFireDepartment),
    LogoOption("party", "Fest", listOf(Color(0xFFF472B6), Color(0xFFA21CAF)), Icons.Filled.Celebration),
    LogoOption("diamond", "Diamant", listOf(Color(0xFF67E8F9), Color(0xFF0E7490)), Icons.Filled.Diamond),
    LogoOption("anchor", "Anker", listOf(Color(0xFF3B5B8C), Color(0xFF0F1F3D)), Icons.Filled.Anchor),
    LogoOption("mountain", "Bjerge", listOf(Color(0xFF4ADE80), Color(0xFF166534)), Icons.Filled.Landscape),
    LogoOption("moon", "Nat", listOf(Color(0xFF818CF8), Color(0xFF312E81)), Icons.Filled.NightsStay),
)

/** What the app shows as its logo right now. */
sealed interface Logo {
    val name: String

    class BuiltIn(val option: LogoOption) : Logo {
        override val name: String get() = option.name
    }

    class Custom(val image: ImageBitmap) : Logo {
        override val name: String get() = "Eget billede"
    }
}

fun resolveLogo(id: String, custom: ImageBitmap?): Logo =
    if (id == CUSTOM_LOGO_ID && custom != null) Logo.Custom(custom)
    else Logo.BuiltIn(BUILT_IN_LOGOS.firstOrNull { it.id == id } ?: BUILT_IN_LOGOS.first())

val LocalLogo = compositionLocalOf<Logo> { Logo.BuiltIn(BUILT_IN_LOGOS.first()) }

/**
 * Remembers which logo is chosen, and keeps an uploaded picture as a 512 px square PNG
 * in the app's own storage. SharedPreferences, so the database schema is untouched.
 */
class LogoStore(context: Context) {
    private val prefs = context.getSharedPreferences("ui_prefs", Context.MODE_PRIVATE)
    private val resolver = context.contentResolver
    private val file = File(context.filesDir, "custom_logo.png")

    private val _custom = MutableStateFlow(if (file.exists()) BitmapFactory.decodeFile(file.path)?.asImageBitmap() else null)
    val custom: StateFlow<ImageBitmap?> = _custom.asStateFlow()

    private val _selected = MutableStateFlow(prefs.getString(KEY_LOGO, null) ?: BUILT_IN_LOGOS.first().id)
    val selected: StateFlow<String> = _selected.asStateFlow()

    fun select(id: String) {
        if (id == CUSTOM_LOGO_ID && _custom.value == null) return
        prefs.edit().putString(KEY_LOGO, id).apply()
        _selected.value = id
    }

    /** Crops the picture to a centred square and makes it the logo. False if it cannot be read. */
    suspend fun importImage(uri: Uri): Boolean = withContext(Dispatchers.IO) {
        val source = decode(uri) ?: return@withContext false
        val side = min(source.width, source.height)
        val square = Bitmap.createBitmap(source, (source.width - side) / 2, (source.height - side) / 2, side, side)
        val scaled = Bitmap.createScaledBitmap(square, LOGO_PX, LOGO_PX, true)
        file.outputStream().use { scaled.compress(Bitmap.CompressFormat.PNG, 100, it) }
        _custom.value = scaled.asImageBitmap()
        select(CUSTOM_LOGO_ID)
        true
    }

    private fun decode(uri: Uri): Bitmap? {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            // ImageDecoder also turns phone photos the right way up.
            runCatching {
                return ImageDecoder.decodeBitmap(ImageDecoder.createSource(resolver, uri)) { decoder, info, _ ->
                    decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                    val longest = maxOf(info.size.width, info.size.height)
                    if (longest > 2048) decoder.setTargetSampleSize(longest / 2048)
                }
            }
        }
        return runCatching { resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it) } }.getOrNull()
    }

    private companion object {
        const val KEY_LOGO = "logo"
        const val LOGO_PX = 512
    }
}

/** Draws a logo as a rounded tile. */
@Composable
fun LogoMark(logo: Logo, size: Dp, modifier: Modifier = Modifier) {
    val shape = RoundedCornerShape(size * 0.3f)
    when (logo) {
        is Logo.Custom -> Image(
            bitmap = logo.image,
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = modifier.size(size).clip(shape)
        )
        is Logo.BuiltIn -> Box(
            modifier
                .size(size)
                .clip(shape)
                .background(Brush.linearGradient(logo.option.colors)),
            contentAlignment = Alignment.Center
        ) {
            val icon = logo.option.icon
            if (icon == null) {
                Image(
                    painter = painterResource(R.drawable.ic_launcher_foreground),
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Icon(icon, contentDescription = null, tint = logo.option.tint, modifier = Modifier.size(size * 0.56f))
            }
        }
    }
}

/**
 * The twenty logos plus the club's own picture. Choosing one takes effect at once,
 * everywhere in the app.
 */
@Composable
fun LogoPicker(
    store: LogoStore,
    modifier: Modifier = Modifier,
    columns: Int = 7,
    tileSize: Dp = 72.dp,
    gap: Dp = 14.dp,
) {
    val selectedId by store.selected.collectAsStateWithLifecycle()
    val custom by store.custom.collectAsStateWithLifecycle()
    val scope = rememberCoroutineScope()
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    val picker = rememberLauncherForActivityResult(ActivityResultContracts.PickVisualMedia()) { uri ->
        if (uri != null) scope.launch {
            busy = true
            error = null
            if (!store.importImage(uri)) error = "Billedet kunne ikke bruges. Prøv et andet."
            busy = false
        }
    }
    val openPicker = {
        picker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
    }

    Column(modifier) {
        // Twenty built-in logos, then one slot for the club's own picture.
        val slots: List<LogoOption?> = BUILT_IN_LOGOS + listOf(null)
        slots.chunked(columns).forEachIndexed { r, row ->
            if (r > 0) Spacer(Modifier.height(gap))
            Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                row.forEach { option ->
                    if (option != null) {
                        LogoTile(
                            selected = selectedId == option.id,
                            tileSize = tileSize,
                            tag = "logo-${option.id}",
                            description = option.name,
                            onClick = { store.select(option.id) }
                        ) { LogoMark(Logo.BuiltIn(option), tileSize) }
                    } else {
                        val image = custom
                        if (image != null) {
                            LogoTile(
                                selected = selectedId == CUSTOM_LOGO_ID,
                                tileSize = tileSize,
                                tag = "logo-custom",
                                description = "Eget billede",
                                onClick = { store.select(CUSTOM_LOGO_ID) }
                            ) { LogoMark(Logo.Custom(image), tileSize) }
                        } else {
                            UploadTile(tileSize = tileSize, enabled = !busy, onClick = openPicker)
                        }
                    }
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                "Valgt: " + resolveLogo(selectedId, custom).name,
                style = MaterialTheme.typography.titleSmall,
                color = TextMuted
            )
            Spacer(Modifier.width(20.dp))
            TextButton(onClick = openPicker, enabled = !busy) {
                Icon(Icons.Outlined.FileUpload, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(Modifier.width(8.dp))
                Text(
                    when {
                        busy -> "Henter billedet …"
                        custom == null -> "Upload eget billede"
                        else -> "Skift eget billede"
                    },
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
        if (error != null) Text(error!!, color = Rose, style = MaterialTheme.typography.bodyMedium)
    }
}

@Composable
private fun LogoTile(
    selected: Boolean,
    tileSize: Dp,
    tag: String,
    description: String,
    onClick: () -> Unit,
    content: @Composable () -> Unit,
) {
    val outer = tileSize + 10.dp
    Box(Modifier.size(outer)) {
        Box(
            Modifier
                .size(outer)
                .clip(RoundedCornerShape(outer * 0.3f))
                .then(
                    if (selected) Modifier.border(3.dp, FknfCrimsonBright, RoundedCornerShape(outer * 0.3f))
                    else Modifier
                )
                .clickable(onClickLabel = description, onClick = onClick)
                .testTag(tag)
                .padding(5.dp),
            contentAlignment = Alignment.Center
        ) { content() }
        if (selected) {
            Box(
                Modifier
                    .align(Alignment.TopEnd)
                    .offset(x = 4.dp, y = (-4).dp)
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(FknfCrimsonBright),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Filled.Check, contentDescription = "Valgt", tint = Color.White, modifier = Modifier.size(16.dp))
            }
        }
    }
}

@Composable
private fun UploadTile(tileSize: Dp, enabled: Boolean, onClick: () -> Unit) {
    val outer = tileSize + 10.dp
    Box(
        Modifier
            .size(outer)
            .padding(5.dp)
            .clip(RoundedCornerShape(tileSize * 0.3f))
            .border(2.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(tileSize * 0.3f))
            .clickable(enabled = enabled, onClickLabel = "Upload eget billede", onClick = onClick)
            .testTag("logo-upload"),
        contentAlignment = Alignment.Center
    ) {
        Icon(Icons.Outlined.AddPhotoAlternate, contentDescription = "Upload eget billede", tint = TextMuted, modifier = Modifier.size(tileSize * 0.42f))
    }
}
