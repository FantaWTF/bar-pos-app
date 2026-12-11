package com.barpos.ui.admin.login

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.keyframes
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import com.barpos.BarApplication
import com.barpos.ui.common.NumberKeypad
import com.barpos.ui.theme.CrimsonGradient
import com.barpos.ui.theme.FknfCrimsonBright
import com.barpos.ui.theme.Rose
import com.barpos.ui.theme.SkyGlow
import com.barpos.ui.theme.TextMuted
import kotlinx.coroutines.launch

private const val MAX_PIN = 8

@Composable
fun AdminLoginScreen(
    application: BarApplication,
    onLoginSuccess: () -> Unit,
    onCancel: () -> Unit
) {
    var pin by remember { mutableStateOf("") }
    var errorMessage by remember { mutableStateOf<String?>(null) }
    var storedPin by remember { mutableStateOf<String?>(null) }
    val shake = remember { Animatable(0f) }
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current

    LaunchedEffect(Unit) {
        storedPin = application.settingsRepository.getSettingsSync()?.adminPin
    }

    fun reject() {
        haptics.performHapticFeedback(HapticFeedbackType.Reject)
        errorMessage = "Forkert PIN-kode"
        pin = ""
        scope.launch {
            shake.animateTo(0f, keyframes {
                durationMillis = 380
                -18f at 50; 16f at 110; -12f at 170; 8f at 230; -4f at 290; 0f at 380
            })
        }
    }

    fun submit() {
        scope.launch {
            val current = storedPin ?: application.settingsRepository.getSettingsSync()?.adminPin
            if (current != null && pin == current) onLoginSuccess() else reject()
        }
    }

    fun press(digit: Char) {
        if (pin.length >= MAX_PIN) return
        errorMessage = null
        pin += digit
        // Unlock as soon as the code is right, no need to press OK.
        if (storedPin != null && pin == storedPin) onLoginSuccess()
    }

    Box(
        Modifier
            .fillMaxSize()
            .background(SkyGlow)
    ) {
        TextButton(
            onClick = onCancel,
            modifier = Modifier
                .padding(16.dp)
                .align(Alignment.TopStart)
        ) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = TextMuted)
            Spacer(Modifier.width(8.dp))
            Text("Tilbage til baren", color = TextMuted, style = MaterialTheme.typography.labelLarge)
        }

        Row(
            Modifier.align(Alignment.Center),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(96.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.width(320.dp)) {
                Box(
                    Modifier
                        .size(88.dp)
                        .clip(CircleShape)
                        .background(CrimsonGradient),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Lock, contentDescription = null, tint = Color.White, modifier = Modifier.size(40.dp))
                }
                Spacer(Modifier.height(20.dp))
                Text("Admin", style = MaterialTheme.typography.headlineLarge)
                Text("Indtast PIN-kode", style = MaterialTheme.typography.bodyLarge, color = TextMuted)
                Spacer(Modifier.height(28.dp))
                Row(
                    Modifier.offset { IntOffset(shake.value.dp.roundToPx(), 0) },
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    val dots = maxOf(4, pin.length)
                    repeat(dots) { i ->
                        val filled = i < pin.length
                        Box(
                            Modifier
                                .size(20.dp)
                                .clip(CircleShape)
                                .background(if (filled) FknfCrimsonBright else Color.Transparent)
                                .border(2.dp, if (filled) FknfCrimsonBright else MaterialTheme.colorScheme.outline, CircleShape)
                        )
                    }
                }
                Spacer(Modifier.height(16.dp))
                Text(
                    errorMessage ?: " ",
                    color = Rose,
                    style = MaterialTheme.typography.titleSmall
                )
            }

            NumberKeypad(
                onDigit = { press(it) },
                onBackspace = {
                    pin = pin.dropLast(1)
                    errorMessage = null
                },
                onOk = { submit() },
                okEnabled = pin.isNotEmpty(),
                okDescription = "Log ind"
            )
        }
    }
}
