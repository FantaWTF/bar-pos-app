package com.barpos.ui.common

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Backspace
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.barpos.ui.theme.CrimsonGradient
import com.barpos.ui.theme.FknfCrimsonBright
import com.barpos.ui.theme.TextMuted

/**
 * A big on-screen number pad. Used for PIN codes and the MobilePay number, so the
 * system keyboard never has to cover half of the tablet screen.
 */
@Composable
fun NumberKeypad(
    onDigit: (Char) -> Unit,
    onBackspace: () -> Unit,
    onOk: () -> Unit,
    okEnabled: Boolean,
    okDescription: String,
    modifier: Modifier = Modifier,
    keySize: Dp = 92.dp,
    gap: Dp = 16.dp,
) {
    val haptics = LocalHapticFeedback.current
    Column(modifier, verticalArrangement = Arrangement.spacedBy(gap)) {
        listOf("123", "456", "789").forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
                row.forEach { d ->
                    KeypadKey(label = "$d", size = keySize, tag = "key-$d", onClick = {
                        haptics.performHapticFeedback(HapticFeedbackType.VirtualKey)
                        onDigit(d)
                    })
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(gap)) {
            KeypadKey(
                icon = Icons.AutoMirrored.Filled.Backspace,
                description = "Slet",
                size = keySize,
                tag = "key-back",
                onClick = onBackspace
            )
            KeypadKey(label = "0", size = keySize, tag = "key-0", onClick = {
                haptics.performHapticFeedback(HapticFeedbackType.VirtualKey)
                onDigit('0')
            })
            KeypadKey(
                icon = Icons.Default.Check,
                description = okDescription,
                primary = true,
                enabled = okEnabled,
                size = keySize,
                tag = "key-ok",
                onClick = onOk
            )
        }
    }
}

@Composable
private fun KeypadKey(
    onClick: () -> Unit,
    size: Dp,
    tag: String,
    label: String? = null,
    icon: ImageVector? = null,
    description: String? = null,
    primary: Boolean = false,
    enabled: Boolean = true,
) {
    Surface(
        onClick = onClick,
        enabled = enabled,
        shape = CircleShape,
        color = if (primary && enabled) FknfCrimsonBright else MaterialTheme.colorScheme.surfaceContainerHigh,
        modifier = Modifier.size(size).testTag(tag)
    ) {
        Box(contentAlignment = Alignment.Center) {
            when {
                label != null -> Text(label, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.SemiBold)
                icon != null -> Icon(
                    icon,
                    contentDescription = description,
                    modifier = Modifier.size(size * 0.33f),
                    tint = if (primary && enabled) Color.White else if (enabled) MaterialTheme.colorScheme.onSurface else TextMuted
                )
            }
        }
    }
}

/** "12345678" → "12 34 56 78" (Danish phone style). */
fun formatPhone(digits: String): String = digits.chunked(2).joinToString(" ")

/** A bar is paid either to a 5-digit MobilePay number (the default) or to an 8-digit phone number. */
const val MOBILEPAY_SHORT = 5
const val MOBILEPAY_PHONE = 8

/** "12345" stays "12345"; "12345678" → "+45 12 34 56 78". */
fun formatMobilePay(digits: String): String =
    if (digits.length == MOBILEPAY_PHONE) "+45 " + formatPhone(digits) else digits

/** Length of a saved number's kind: 8 for a phone number, otherwise the 5-digit default. */
fun mobilePayLengthOf(number: String?): Int =
    if (number.orEmpty().count(Char::isDigit) == MOBILEPAY_PHONE) MOBILEPAY_PHONE else MOBILEPAY_SHORT

/** Two pills to choose between a 5-digit MobilePay number and an 8-digit phone number. */
@Composable
fun MobilePayLengthToggle(digits: Int, onChange: (Int) -> Unit, modifier: Modifier = Modifier) {
    Row(
        modifier
            .clip(RoundedCornerShape(26.dp))
            .background(MaterialTheme.colorScheme.surfaceContainer)
            .padding(4.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        listOf(MOBILEPAY_SHORT to "5 cifre", MOBILEPAY_PHONE to "8 cifre (telefon)").forEach { (n, label) ->
            val selected = n == digits
            Box(
                Modifier
                    .height(44.dp)
                    .clip(RoundedCornerShape(22.dp))
                    .then(if (selected) Modifier.background(CrimsonGradient) else Modifier)
                    .selectable(selected = selected, role = Role.RadioButton, onClick = { onChange(n) })
                    .testTag("mp-$n")
                    .padding(horizontal = 20.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    label,
                    style = MaterialTheme.typography.labelLarge,
                    color = if (selected) Color.White else TextMuted
                )
            }
        }
    }
}
