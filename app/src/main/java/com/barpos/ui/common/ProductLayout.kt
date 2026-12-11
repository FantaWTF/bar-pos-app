package com.barpos.ui.common

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.barpos.ui.theme.FknfCrimsonBright
import com.barpos.ui.theme.TextHigh
import com.barpos.ui.theme.TextMuted

/** How the products are laid out on the bar screen. Chosen under Admin › Indstillinger. */
enum class ProductLayout(val id: String, val title: String, val hint: String) {
    TILES("tiles", "Fliser", "Ikon, navn og pris i fire kolonner. Standard."),
    LARGE("large", "Store fliser", "Tre kolonner med stor tekst. Lette at ramme."),
    COMPACT("compact", "Kompakt", "Fem kolonner uden ikon. Flest varer på skærmen."),
    LIST("list", "Liste", "Rækker med navn og pris i to kolonner."),
    GROUPED("grouped", "Grupperet", "Fliser med en overskrift for hver kategori.");

    companion object {
        fun fromId(id: String?): ProductLayout = entries.firstOrNull { it.id == id } ?: TILES
    }
}

/** A row of small drawings, one per layout. Tapping one switches the bar screen at once. */
@Composable
fun ProductLayoutPicker(selected: ProductLayout, onSelect: (ProductLayout) -> Unit, modifier: Modifier = Modifier) {
    Column(modifier) {
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
            ProductLayout.entries.forEach { layout ->
                val isSelected = layout == selected
                val shape = RoundedCornerShape(16.dp)
                Column(
                    Modifier
                        .weight(1f)
                        .clip(shape)
                        .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                        .border(if (isSelected) 2.dp else 1.dp, if (isSelected) FknfCrimsonBright else MaterialTheme.colorScheme.outlineVariant, shape)
                        .clickable(onClickLabel = layout.title) { onSelect(layout) }
                        .testTag("layout-${layout.id}")
                        .padding(horizontal = 8.dp, vertical = 10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box(Modifier.fillMaxWidth().height(54.dp), contentAlignment = Alignment.Center) {
                        LayoutSketch(layout, if (isSelected) FknfCrimsonBright else TextMuted.copy(alpha = 0.55f))
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(
                        layout.title,
                        style = MaterialTheme.typography.labelLarge,
                        color = if (isSelected) TextHigh else TextMuted,
                        textAlign = TextAlign.Center,
                        maxLines = 1
                    )
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        Text(selected.hint, style = MaterialTheme.typography.bodySmall, color = TextMuted)
    }
}

@Composable
private fun LayoutSketch(layout: ProductLayout, color: Color) {
    Canvas(Modifier.size(width = 76.dp, height = 50.dp)) {
        val g = 3.dp.toPx()
        when (layout) {
            ProductLayout.TILES -> grid(4, 2, 0f, size.height, g, color)
            ProductLayout.LARGE -> grid(3, 2, 0f, size.height, g, color)
            ProductLayout.COMPACT -> grid(5, 3, 0f, size.height, g, color)
            ProductLayout.LIST -> grid(2, 5, 0f, size.height, g, color)
            ProductLayout.GROUPED -> {
                val half = (size.height - g) / 2
                val bar = 3.dp.toPx()
                drawRoundRect(color, Offset(0f, 0f), Size(size.width * 0.4f, bar), CornerRadius(bar / 2))
                grid(4, 1, bar + g, half - bar - g, g, color)
                drawRoundRect(color, Offset(0f, half + g), Size(size.width * 0.4f, bar), CornerRadius(bar / 2))
                grid(4, 1, half + g + bar + g, half - bar - g, g, color)
            }
        }
    }
}

private fun DrawScope.grid(cols: Int, rows: Int, top: Float, height: Float, gap: Float, color: Color) {
    val w = (size.width - gap * (cols - 1)) / cols
    val h = (height - gap * (rows - 1)) / rows
    val r = CornerRadius(minOf(w, h) * 0.22f)
    for (row in 0 until rows) for (col in 0 until cols) {
        drawRoundRect(color, Offset(col * (w + gap), top + row * (h + gap)), Size(w, h), r)
    }
}
