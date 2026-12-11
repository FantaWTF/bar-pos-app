package com.barpos.ui.common

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Cookie
import androidx.compose.material.icons.filled.Icecream
import androidx.compose.material.icons.filled.Liquor
import androidx.compose.material.icons.filled.LocalBar
import androidx.compose.material.icons.filled.LocalCafe
import androidx.compose.material.icons.filled.LocalDrink
import androidx.compose.material.icons.filled.LunchDining
import androidx.compose.material.icons.filled.SportsBar
import androidx.compose.material.icons.filled.WaterDrop
import androidx.compose.material.icons.filled.WineBar
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.barpos.R
import com.barpos.ui.theme.CrimsonGradient
import com.barpos.ui.theme.Mint
import com.barpos.ui.theme.Rose
import com.barpos.ui.theme.TextMuted
import com.barpos.ui.theme.accentFor
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToLong

/** The app's own name, used where the app talks about itself rather than about the club. */
const val APP_NAME = "Bar POS"

/** The club's name from the setup guide or Indstillinger; empty when not set. */
val LocalClubName = compositionLocalOf { "" }

/** The bar's logo, as chosen in the setup guide or under Admin › Indstillinger. */
@Composable
fun BrandMark(size: Dp = 44.dp, modifier: Modifier = Modifier) {
    LogoMark(LocalLogo.current, size, modifier)
}

private val danishLocale: Locale = Locale.forLanguageTag("da-DK")

/** "1.250 kr", "12,50 kr", "-45 kr". */
fun formatKr(amount: Double): String {
    val cents = (amount * 100).roundToLong()
    val hasFraction = cents % 100 != 0L
    val nf = NumberFormat.getNumberInstance(danishLocale).apply {
        minimumFractionDigits = if (hasFraction) 2 else 0
        maximumFractionDigits = 2
    }
    return nf.format(cents / 100.0) + " kr"
}

/** Colour for a member balance: owes money (negative) = rose, in credit = mint. */
fun balanceColor(balance: Double): Color = when {
    balance < -0.004 -> Rose
    balance > 0.004 -> Mint
    else -> TextMuted
}

fun balanceLabel(balance: Double): String =
    if (abs(balance) < 0.005) "Saldo 0 kr" else "Saldo ${formatKr(balance)}"

fun initialsOf(name: String): String {
    val parts = name.trim().split(Regex("\\s+")).filter { it.isNotEmpty() }
    return when {
        parts.isEmpty() -> "?"
        parts.size == 1 -> parts[0].take(2).uppercase()
        else -> (parts.first().take(1) + parts.last().take(1)).uppercase()
    }
}

fun firstNameOf(name: String): String = name.trim().split(Regex("\\s+")).firstOrNull().orEmpty()

@Composable
fun Avatar(name: String, size: Dp = 40.dp, modifier: Modifier = Modifier, highlighted: Boolean = false) {
    val accent = accentFor(name)
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(accent.copy(alpha = if (highlighted) 0.95f else 0.18f))
            .then(if (highlighted) Modifier else Modifier.border(1.dp, accent.copy(alpha = 0.35f), CircleShape)),
        contentAlignment = Alignment.Center
    ) {
        Text(
            initialsOf(name),
            color = if (highlighted) Color(0xFF14101A) else accent,
            fontWeight = FontWeight.Bold,
            fontSize = (size.value * 0.36f).sp
        )
    }
}

/** What kind of thing a product is, guessed from its own name or its category name. */
data class ProductKind(val icon: ImageVector, val color: Color)

private val kinds: List<Pair<List<String>, ProductKind>> = listOf(
    listOf("energi", "energy", "red bull", "monster", "cult") to ProductKind(Icons.Filled.Bolt, Color(0xFF6EE7A8)),
    listOf("sodavand", "soda", "cola", "fanta", "sprite", "faxe", "squash", "lemon", "sport") to ProductKind(Icons.Filled.LocalDrink, Color(0xFF4FD1E8)),
    listOf("øl", "beer", "fadøl", "pils", "ipa", "ale", "tuborg", "carlsberg", "classic", "grøn", "heineken", "stout", "porter") to ProductKind(Icons.Filled.SportsBar, Color(0xFFFFB547)),
    listOf("vand", "water", "kildevand", "danskvand") to ProductKind(Icons.Filled.WaterDrop, Color(0xFF7AA7FF)),
    listOf("kaffe", "coffee", "te", "the", "kakao", "varm", "cappuccino", "latte") to ProductKind(Icons.Filled.LocalCafe, Color(0xFFFF9F5A)),
    listOf("vin", "wine", "bobler", "cava", "prosecco", "rosé", "champagne") to ProductKind(Icons.Filled.WineBar, Color(0xFFB48CFF)),
    listOf("shot", "shots", "spiritus", "gin", "rom", "vodka", "whisky", "drink", "drinks", "cocktail", "fernet", "jäger", "jager", "snaps", "cider") to ProductKind(Icons.Filled.Liquor, Color(0xFFFF6FA8)),
    listOf("is", "ice", "kongeis", "magnum") to ProductKind(Icons.Filled.Icecream, Color(0xFFFF8FC8)),
    listOf("mad", "toast", "pølse", "burger", "sandwich", "pizza", "fritter", "pommes") to ProductKind(Icons.Filled.LunchDining, Color(0xFFFF9F5A)),
    listOf("snack", "snacks", "chips", "slik", "nødder", "peanuts", "chokolade", "kiks", "mars", "snickers", "lakrids") to ProductKind(Icons.Filled.Cookie, Color(0xFFFFD75E)),
)

private fun matchKind(text: String): ProductKind? {
    val lower = text.lowercase(danishLocale)
    val words = lower.split(Regex("[^\\p{L}0-9]+")).filter { it.isNotEmpty() }.toSet()
    for ((keys, kind) in kinds) {
        for (key in keys) {
            // Short keys must match a whole word ("is" must not match "classic").
            val hit = if (key.length <= 3 || key.contains(' ')) {
                if (key.contains(' ')) lower.contains(key) else key in words
            } else {
                lower.contains(key)
            }
            if (hit) return kind
        }
    }
    return null
}

fun productKind(productName: String, categoryName: String?): ProductKind =
    matchKind(productName)
        ?: categoryName?.let { matchKind(it) }
        ?: ProductKind(Icons.Filled.LocalBar, accentFor(categoryName ?: productName))

@Composable
fun SectionLabel(text: String, modifier: Modifier = Modifier) {
    Text(
        text.uppercase(danishLocale),
        modifier = modifier,
        style = MaterialTheme.typography.labelSmall,
        color = TextMuted,
        letterSpacing = 1.2.sp
    )
}

@Composable
fun EmptyState(icon: ImageVector, title: String, hint: String, modifier: Modifier = Modifier) {
    Box(modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        androidx.compose.foundation.layout.Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = TextMuted, modifier = Modifier.size(34.dp))
            }
            Spacer(Modifier.height(14.dp))
            Text(title, style = MaterialTheme.typography.titleMedium)
            Spacer(Modifier.height(4.dp))
            Text(hint, style = MaterialTheme.typography.bodyMedium, color = TextMuted)
        }
    }
}

@Composable
fun CountPill(count: Int, modifier: Modifier = Modifier) {
    Box(
        modifier
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.surfaceContainerHigh)
            .padding(horizontal = 10.dp, vertical = 2.dp)
    ) {
        Text("$count", style = MaterialTheme.typography.labelMedium, color = TextMuted)
    }
}

@Composable
fun KeyValueRow(label: String, value: String, valueColor: Color = Color.Unspecified, modifier: Modifier = Modifier) {
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = TextMuted, modifier = Modifier.width(140.dp))
        Text(value, style = MaterialTheme.typography.titleSmall, color = valueColor)
    }
}
