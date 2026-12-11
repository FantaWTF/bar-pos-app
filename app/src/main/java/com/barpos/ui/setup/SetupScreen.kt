package com.barpos.ui.setup

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.outlined.AcUnit
import androidx.compose.material.icons.outlined.Celebration
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.LightMode
import androidx.compose.material.icons.outlined.LocalBar
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Palette
import androidx.compose.material.icons.outlined.QrCode2
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.barpos.BarApplication
import com.barpos.data.database.entity.AdminSettings
import com.barpos.ui.common.BrandMark
import com.barpos.ui.common.LocalLogo
import com.barpos.ui.common.LogoPicker
import com.barpos.ui.common.MOBILEPAY_PHONE
import com.barpos.ui.common.MOBILEPAY_SHORT
import com.barpos.ui.common.MobilePayLengthToggle
import com.barpos.ui.common.NumberKeypad
import com.barpos.ui.common.formatMobilePay
import com.barpos.ui.common.formatPhone
import com.barpos.ui.common.mobilePayLengthOf
import com.barpos.ui.pos.BigButton
import com.barpos.ui.theme.CrimsonGradient
import com.barpos.ui.theme.FknfCrimsonBright
import com.barpos.ui.theme.Gold
import com.barpos.ui.theme.Mint
import com.barpos.ui.theme.NightOutlineVariant
import com.barpos.ui.theme.Rose
import com.barpos.ui.theme.SkyGlow
import com.barpos.ui.theme.TextHigh
import com.barpos.ui.theme.TextMuted
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private const val MIN_PIN = 4
private const val MAX_PIN = 8
private const val DEFAULT_PIN = "1234"

private class StepInfo(val title: String, val hint: String, val icon: ImageVector)

private val STEPS = listOf(
    StepInfo("Barens navn", "Står øverst i appen", Icons.Outlined.LocalBar),
    StepInfo("Logo", "20 at vælge mellem, eller eget", Icons.Outlined.Palette),
    StepInfo("MobilePay", "Nummeret der betales til", Icons.Outlined.QrCode2),
    StepInfo("Admin-PIN", "Låser Admin op", Icons.Outlined.Lock),
    StepInfo("Klar", "Tjek og start baren", Icons.Outlined.Celebration),
)

/**
 * First-run guide on a fresh tablet: bar name, MobilePay number and a new admin PIN,
 * so nobody is left with the default PIN or an empty MobilePay number.
 * Everything can be changed later under Admin › Indstillinger.
 */
@Composable
fun SetupScreen(application: BarApplication, onFinished: (openAdmin: Boolean) -> Unit) {
    val scope = rememberCoroutineScope()
    val haptics = LocalHapticFeedback.current

    var step by rememberSaveable { mutableIntStateOf(0) }
    var barName by rememberSaveable { mutableStateOf("") }
    var clubName by rememberSaveable { mutableStateOf(application.uiPrefs.clubName.value) }
    var phone by rememberSaveable { mutableStateOf("") }
    var phoneDigits by rememberSaveable { mutableIntStateOf(MOBILEPAY_SHORT) }
    var prefilled by rememberSaveable { mutableStateOf(false) }

    // PIN: typed twice. pinFirst holds the first entry while waiting for the repeat.
    var pin by rememberSaveable { mutableStateOf("") }
    var pinDraft by rememberSaveable { mutableStateOf("") }
    var pinFirst by rememberSaveable { mutableStateOf<String?>(null) }
    var pinError by remember { mutableStateOf<String?>(null) }
    val shake = remember { Animatable(0f) }

    var saving by remember { mutableStateOf(false) }
    val snow by application.uiPrefs.snowEnabled.collectAsStateWithLifecycle()
    val keepOn by application.uiPrefs.keepScreenOn.collectAsStateWithLifecycle()

    // An app updated from an older version keeps what was already set.
    LaunchedEffect(Unit) {
        if (prefilled) return@LaunchedEffect
        application.settingsRepository.getSettingsSync()?.let { s ->
            if (s.barName.isNotBlank() && s.barName != AdminSettings().barName) barName = s.barName
            phoneDigits = mobilePayLengthOf(s.mobilepayNumber)
            phone = s.mobilepayNumber.filter(Char::isDigit).take(phoneDigits)
        }
        prefilled = true
    }

    fun rejectPin(message: String) {
        haptics.performHapticFeedback(HapticFeedbackType.Reject)
        pinError = message
        pinDraft = ""
        scope.launch {
            shake.animateTo(0f, keyframes {
                durationMillis = 380
                -18f at 50; 16f at 110; -12f at 170; 8f at 230; -4f at 290; 0f at 380
            })
        }
    }

    fun confirmPinEntry() {
        val first = pinFirst
        when {
            first == null && pinDraft.length < MIN_PIN -> rejectPin("Koden skal være mindst $MIN_PIN cifre")
            first == null && pinDraft == DEFAULT_PIN -> rejectPin("$DEFAULT_PIN er standardkoden. Vælg en anden.")
            first == null -> {
                pinFirst = pinDraft
                pinDraft = ""
                pinError = null
            }
            pinDraft == first -> {
                haptics.performHapticFeedback(HapticFeedbackType.Confirm)
                pin = first
                pinFirst = null
                pinDraft = ""
                pinError = null
            }
            else -> {
                pinFirst = null
                rejectPin("Koderne var ikke ens. Start forfra.")
            }
        }
    }

    fun finish(openAdmin: Boolean) {
        if (saving) return
        saving = true
        scope.launch {
            val repo = application.settingsRepository
            val current = repo.getSettingsSync() ?: AdminSettings()
            repo.updateSettings(
                current.copy(
                    barName = barName.trim(),
                    mobilepayNumber = if (phone.length == phoneDigits) phone else current.mobilepayNumber,
                    adminPin = pin
                )
            )
            application.uiPrefs.setClubName(clubName)
            application.uiPrefs.setSetupDone(true)
            // Navigation must happen on the main thread, whatever thread the database resumed on.
            withContext(Dispatchers.Main.immediate) { onFinished(openAdmin) }
        }
    }

    val nameOk = barName.isNotBlank()
    val phoneOk = phone.length == phoneDigits
    val pinOk = pin.isNotEmpty()

    Row(
        Modifier
            .fillMaxSize()
            .background(SkyGlow)
    ) {
        // ------------------------------------------------------------ steps
        Column(
            Modifier
                .width(380.dp)
                .fillMaxHeight()
                .verticalScroll(rememberScrollState())
                .padding(start = 48.dp, top = 48.dp, end = 28.dp, bottom = 32.dp)
        ) {
            // No logo here: it is chosen in step 2.
            Text("Velkommen", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            Text(
                "Lad os gøre tabletten klar til baren.",
                style = MaterialTheme.typography.bodyLarge,
                color = TextMuted
            )
            Spacer(Modifier.height(28.dp))
            STEPS.forEachIndexed { i, info ->
                StepRow(
                    number = i + 1,
                    info = info,
                    done = i < step,
                    current = i == step,
                    onClick = if (i < step) ({ step = i }) else null
                )
                if (i < STEPS.lastIndex) Spacer(Modifier.height(6.dp))
            }
            Spacer(Modifier.height(20.dp))
            Text(
                "Alt kan ændres senere under Admin › Indstillinger.",
                style = MaterialTheme.typography.bodySmall,
                color = TextMuted
            )
        }

        // ------------------------------------------------------------ content
        Surface(
            shape = RoundedCornerShape(32.dp),
            color = MaterialTheme.colorScheme.surfaceContainer,
            border = BorderStroke(1.dp, NightOutlineVariant),
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .padding(top = 32.dp, end = 32.dp, bottom = 32.dp)
        ) {
            Column(Modifier.fillMaxSize().padding(horizontal = 48.dp, vertical = 36.dp)) {
                Text(
                    "Trin ${step + 1} af ${STEPS.size}",
                    style = MaterialTheme.typography.labelLarge,
                    color = FknfCrimsonBright
                )
                Spacer(Modifier.height(8.dp))
                AnimatedContent(
                    targetState = step,
                    modifier = Modifier.weight(1f).fillMaxWidth(),
                    transitionSpec = {
                        val dir = if (targetState > initialState) 1 else -1
                        (slideInHorizontally(tween(260)) { it / 8 * dir } + fadeIn(tween(260))) togetherWith
                            (slideOutHorizontally(tween(200)) { -it / 8 * dir } + fadeOut(tween(160)))
                    },
                    label = "setupStep"
                ) { s ->
                    when (s) {
                        0 -> NameStep(
                            barName = barName,
                            clubName = clubName,
                            onChange = { barName = it.take(30) },
                            onClubChange = { clubName = it.take(50) },
                            onDone = { if (nameOk) step = 1 }
                        )
                        1 -> LogoStep(application, barName, clubName)
                        2 -> PhoneStep(
                            phone = phone,
                            digits = phoneDigits,
                            onDigitsChange = { phoneDigits = it; phone = phone.take(it) },
                            onDigit = { if (phone.length < phoneDigits) phone += it },
                            onBackspace = { phone = phone.dropLast(1) },
                            onOk = { if (phoneOk) step = 3 }
                        )
                        3 -> PinStep(
                            pinChosen = pinOk,
                            draftLength = pinDraft.length,
                            waitingForRepeat = pinFirst != null,
                            error = pinError,
                            shakeOffset = shake.value,
                            onDigit = {
                                if (!pinOk && pinDraft.length < MAX_PIN) {
                                    pinDraft += it
                                    pinError = null
                                }
                            },
                            onBackspace = { pinDraft = pinDraft.dropLast(1); pinError = null },
                            onOk = { confirmPinEntry() },
                            onChooseAgain = { pin = ""; pinFirst = null; pinDraft = ""; pinError = null }
                        )
                        else -> DoneStep(
                            barName = barName.trim(),
                            clubName = clubName.trim(),
                            phone = phone.takeIf { phoneOk },
                            pinLength = pin.length,
                            snow = snow,
                            onSnow = application.uiPrefs::setSnowEnabled,
                            keepOn = keepOn,
                            onKeepOn = application.uiPrefs::setKeepScreenOn
                        )
                    }
                }
                Spacer(Modifier.height(20.dp))

                // ------------------------------------------------------ bottom bar
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (step > 0) {
                        TextButton(onClick = { step -= 1 }) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = null, tint = TextMuted)
                            Spacer(Modifier.width(8.dp))
                            Text("Tilbage", color = TextMuted, style = MaterialTheme.typography.labelLarge)
                        }
                    }
                    Spacer(Modifier.weight(1f))
                    when (step) {
                        0 -> BigButton("Næste", onClick = { step = 1 }, enabled = nameOk, modifier = Modifier.width(300.dp))
                        1 -> BigButton("Næste", onClick = { step = 2 }, modifier = Modifier.width(300.dp))
                        2 -> {
                            if (!phoneOk) {
                                TextButton(onClick = { step = 3 }) {
                                    Text("Spring over", color = TextMuted, style = MaterialTheme.typography.labelLarge)
                                }
                                Spacer(Modifier.width(16.dp))
                            }
                            BigButton("Næste", onClick = { step = 3 }, enabled = phoneOk, modifier = Modifier.width(300.dp))
                        }
                        3 -> BigButton("Næste", onClick = { step = 4 }, enabled = pinOk, modifier = Modifier.width(300.dp))
                        else -> {
                            SecondaryButton("Åbn baren", enabled = !saving, onClick = { finish(openAdmin = false) })
                            Spacer(Modifier.width(16.dp))
                            BigButton(
                                "Opret medlemmer og produkter",
                                onClick = { finish(openAdmin = true) },
                                enabled = !saving,
                                modifier = Modifier.width(380.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

// ---------------------------------------------------------------- left column

@Composable
private fun StepRow(number: Int, info: StepInfo, done: Boolean, current: Boolean, onClick: (() -> Unit)?) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(if (current) MaterialTheme.colorScheme.surfaceContainerHigh else Color.Transparent)
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(horizontal = 14.dp, vertical = 12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier
                .size(40.dp)
                .clip(CircleShape)
                .then(
                    when {
                        done -> Modifier.background(Mint)
                        current -> Modifier.background(CrimsonGradient)
                        else -> Modifier.border(2.dp, MaterialTheme.colorScheme.outline, CircleShape)
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            if (done) {
                Icon(Icons.Default.Check, contentDescription = "Færdig", tint = Color(0xFF06281B), modifier = Modifier.size(22.dp))
            } else {
                Text(
                    "$number",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (current) Color.White else TextMuted
                )
            }
        }
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f)) {
            Text(
                info.title,
                style = MaterialTheme.typography.titleMedium,
                color = if (current || done) TextHigh else TextMuted
            )
            Text(info.hint, style = MaterialTheme.typography.bodySmall, color = TextMuted)
        }
        Icon(info.icon, contentDescription = null, tint = if (current) FknfCrimsonBright else TextMuted.copy(alpha = 0.5f))
    }
}

// ---------------------------------------------------------------- steps

@Composable
private fun StepHeader(title: String, text: String) {
    Text(title, style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
    Spacer(Modifier.height(8.dp))
    Text(text, style = MaterialTheme.typography.bodyLarge, color = TextMuted, modifier = Modifier.widthIn(max = 560.dp))
}

@Composable
private fun NameStep(
    barName: String,
    clubName: String,
    onChange: (String) -> Unit,
    onClubChange: (String) -> Unit,
    onDone: () -> Unit
) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        StepHeader(
            "Hvad skal baren hedde?",
            "Navnet står øverst i appen og som besked i MobilePay, når et medlem betaler sin saldo. Klubbens navn står under, hvis I vil have det med."
        )
        Spacer(Modifier.height(28.dp))
        OutlinedTextField(
            value = barName,
            onValueChange = onChange,
            singleLine = true,
            textStyle = MaterialTheme.typography.headlineSmall,
            shape = RoundedCornerShape(18.dp),
            leadingIcon = { Icon(Icons.Outlined.LocalBar, contentDescription = null) },
            placeholder = { Text("Barens navn", style = MaterialTheme.typography.headlineSmall) },
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Next),
            modifier = Modifier.fillMaxWidth().widthIn(max = 560.dp).testTag("setup-bar-name")
        )
        Spacer(Modifier.height(14.dp))
        OutlinedTextField(
            value = clubName,
            onValueChange = onClubChange,
            singleLine = true,
            textStyle = MaterialTheme.typography.titleLarge,
            shape = RoundedCornerShape(18.dp),
            leadingIcon = { Icon(Icons.Outlined.Groups, contentDescription = null) },
            placeholder = { Text("Klubbens navn (kan udelades)", style = MaterialTheme.typography.titleLarge) },
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Done),
            keyboardActions = KeyboardActions(onDone = { onDone() }),
            modifier = Modifier.fillMaxWidth().widthIn(max = 560.dp).testTag("setup-club-name")
        )
        Spacer(Modifier.height(32.dp))
        Text("Sådan ser det ud", style = MaterialTheme.typography.labelLarge, color = TextMuted)
        Spacer(Modifier.height(12.dp))
        Row(
            Modifier
                .widthIn(min = 360.dp)
                .clip(RoundedCornerShape(22.dp))
                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                .padding(horizontal = 20.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            // The logo is chosen in the next step, so only an empty place for it here.
            LogoPlaceholder(size = 48.dp)
            Spacer(Modifier.width(16.dp))
            Column {
                Text(
                    barName.ifBlank { "Barens navn" },
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                if (clubName.isNotBlank()) {
                    Text(clubName.trim(), style = MaterialTheme.typography.bodySmall, color = TextMuted)
                }
            }
        }
        Spacer(Modifier.height(10.dp))
        Text("Logo vælger du i næste trin", style = MaterialTheme.typography.bodySmall, color = TextMuted)
    }
}

/** Dashed, empty logo tile: shown where the logo goes before one is chosen. */
@Composable
private fun LogoPlaceholder(size: Dp) {
    val outline = MaterialTheme.colorScheme.outline
    Box(
        Modifier
            .size(size)
            .drawBehind {
                drawRoundRect(
                    color = outline,
                    cornerRadius = CornerRadius(this.size.minDimension * 0.3f),
                    style = Stroke(
                        width = 1.5.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(5.dp.toPx(), 4.dp.toPx()))
                    )
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Icon(Icons.Outlined.Palette, contentDescription = "Logo vælges i næste trin", tint = TextMuted, modifier = Modifier.size(size * 0.46f))
    }
}

@Composable
private fun LogoStep(application: BarApplication, barName: String, clubName: String) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        StepHeader(
            "Vælg et logo",
            "Logoet står øverst i appen. Vælg et af de 20, eller upload klubbens eget billede."
        )
        Spacer(Modifier.height(24.dp))
        LogoPicker(store = application.logoStore, columns = 7, tileSize = 70.dp, gap = 14.dp)
        Spacer(Modifier.height(20.dp))
        Row(
            Modifier
                .clip(RoundedCornerShape(22.dp))
                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            BrandMark(size = 48.dp)
            Spacer(Modifier.width(16.dp))
            Column {
                Text(barName.ifBlank { "Barens navn" }, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                if (clubName.isNotBlank()) {
                    Text(clubName.trim(), style = MaterialTheme.typography.bodySmall, color = TextMuted)
                }
            }
        }
    }
}

@Composable
private fun PhoneStep(
    phone: String,
    digits: Int,
    onDigitsChange: (Int) -> Unit,
    onDigit: (Char) -> Unit,
    onBackspace: () -> Unit,
    onOk: () -> Unit
) {
    val ok = phone.length == digits
    val isPhone = digits == MOBILEPAY_PHONE
    Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.Top) {
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            StepHeader(
                "MobilePay-nummer",
                "Det nummer, medlemmerne betaler deres saldo til, når de scanner QR-koden på tabletten. Et MobilePay-nummer har 5 cifre, et telefonnummer 8."
            )
            Spacer(Modifier.height(24.dp))
            MobilePayLengthToggle(digits = digits, onChange = onDigitsChange)
            Spacer(Modifier.height(18.dp))
            Row(
                Modifier
                    .widthIn(min = 380.dp)
                    .height(84.dp)
                    .clip(RoundedCornerShape(20.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                    .border(2.dp, if (ok) Mint else FknfCrimsonBright, RoundedCornerShape(20.dp))
                    .padding(horizontal = 24.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Outlined.QrCode2, contentDescription = null, tint = TextMuted)
                Spacer(Modifier.width(16.dp))
                if (isPhone) {
                    Text("+45", style = MaterialTheme.typography.headlineSmall, color = TextMuted)
                    Spacer(Modifier.width(14.dp))
                }
                Text(
                    when {
                        phone.isNotEmpty() -> if (isPhone) formatPhone(phone) else phone
                        isPhone -> "__ __ __ __"
                        else -> "_ _ _ _ _"
                    },
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = if (phone.isEmpty()) TextMuted.copy(alpha = 0.5f) else TextHigh
                )
            }
            Spacer(Modifier.height(14.dp))
            Text(
                if (ok) "Nummeret er klar" else "${phone.length} af $digits cifre",
                style = MaterialTheme.typography.titleSmall,
                color = if (ok) Mint else TextMuted
            )
            Spacer(Modifier.height(24.dp))
            Text(
                "Kender du ikke nummeret endnu? Tryk Spring over, og sæt det senere under Admin › Indstillinger.",
                style = MaterialTheme.typography.bodyMedium,
                color = TextMuted,
                modifier = Modifier.widthIn(max = 420.dp)
            )
        }
        Spacer(Modifier.width(32.dp))
        NumberKeypad(
            onDigit = onDigit,
            onBackspace = onBackspace,
            onOk = onOk,
            okEnabled = ok,
            okDescription = "Næste",
            keySize = 80.dp,
            gap = 14.dp
        )
    }
}

@Composable
private fun PinStep(
    pinChosen: Boolean,
    draftLength: Int,
    waitingForRepeat: Boolean,
    error: String?,
    shakeOffset: Float,
    onDigit: (Char) -> Unit,
    onBackspace: () -> Unit,
    onOk: () -> Unit,
    onChooseAgain: () -> Unit,
) {
    Row(Modifier.fillMaxSize(), verticalAlignment = Alignment.Top) {
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            StepHeader(
                "Vælg en admin-PIN",
                "Koden låser Admin op, hvor medlemmer, priser og indstillinger rettes. $MIN_PIN til $MAX_PIN cifre."
            )
            Spacer(Modifier.height(32.dp))
            Text(
                when {
                    pinChosen -> "PIN-koden er valgt"
                    waitingForRepeat -> "Tast koden igen for at bekræfte"
                    else -> "Tast en ny kode, og tryk på fluebenet"
                },
                style = MaterialTheme.typography.titleMedium,
                color = if (pinChosen) Mint else TextHigh
            )
            Spacer(Modifier.height(18.dp))
            Row(
                Modifier.offset { IntOffset(shakeOffset.dp.roundToPx(), 0) },
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                val dots = if (pinChosen) MIN_PIN else maxOf(MIN_PIN, draftLength)
                repeat(dots) { i ->
                    val filled = pinChosen || i < draftLength
                    val color = if (pinChosen) Mint else FknfCrimsonBright
                    Box(
                        Modifier
                            .size(22.dp)
                            .clip(CircleShape)
                            .background(if (filled) color else Color.Transparent)
                            .border(2.dp, if (filled) color else MaterialTheme.colorScheme.outline, CircleShape)
                    )
                }
            }
            Spacer(Modifier.height(16.dp))
            Text(error ?: " ", color = Rose, style = MaterialTheme.typography.titleSmall)
            if (pinChosen) {
                Spacer(Modifier.height(4.dp))
                TextButton(onClick = onChooseAgain) {
                    Text("Vælg en anden kode", style = MaterialTheme.typography.labelLarge)
                }
            } else {
                Spacer(Modifier.height(8.dp))
                Text(
                    "Skriv koden ned et sikkert sted. Den skal bruges, hver gang Admin åbnes.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextMuted,
                    modifier = Modifier.widthIn(max = 420.dp)
                )
            }
        }
        Spacer(Modifier.width(32.dp))
        NumberKeypad(
            onDigit = onDigit,
            onBackspace = onBackspace,
            onOk = onOk,
            okEnabled = !pinChosen && draftLength > 0,
            okDescription = if (waitingForRepeat) "Bekræft" else "Videre",
            keySize = 80.dp,
            gap = 14.dp
        )
    }
}

@Composable
private fun DoneStep(
    barName: String,
    clubName: String,
    phone: String?,
    pinLength: Int,
    snow: Boolean,
    onSnow: (Boolean) -> Unit,
    keepOn: Boolean,
    onKeepOn: (Boolean) -> Unit,
) {
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState())) {
        StepHeader(
            "Så er baren klar",
            "Tjek det hele. Bagefter opretter du medlemmer og produkter under Admin."
        )
        Spacer(Modifier.height(28.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
            Column(
                Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(22.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                    .padding(horizontal = 24.dp, vertical = 18.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                SummaryRow(Icons.Outlined.LocalBar, "Barens navn", barName)
                SummaryRow(Icons.Outlined.Groups, "Klub", clubName.ifBlank { "Ikke sat" })
                Row(verticalAlignment = Alignment.CenterVertically) {
                    BrandMark(size = 22.dp)
                    Spacer(Modifier.width(14.dp))
                    Column {
                        Text("Logo", style = MaterialTheme.typography.bodySmall, color = TextMuted)
                        Text(LocalLogo.current.name, style = MaterialTheme.typography.titleMedium)
                    }
                }
                SummaryRow(
                    Icons.Outlined.QrCode2,
                    "MobilePay",
                    phone?.let { formatMobilePay(it) } ?: "Ikke sat endnu",
                    valueColor = if (phone == null) Gold else TextHigh
                )
                SummaryRow(Icons.Outlined.Lock, "Admin-PIN", "•".repeat(pinLength) + "  ($pinLength cifre)")
            }
            Column(
                Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(22.dp))
                    .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                    .padding(horizontal = 24.dp, vertical = 10.dp)
            ) {
                ToggleRow(Icons.Outlined.AcUnit, "Sne i december", "Let sne over skærmen hele december", snow, onSnow)
                ToggleRow(Icons.Outlined.LightMode, "Hold skærmen tændt", "Tabletten går ikke i dvale, mens baren er åben", keepOn, onKeepOn)
            }
        }
    }
}

@Composable
private fun SummaryRow(icon: ImageVector, label: String, value: String, valueColor: Color = TextHigh) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = TextMuted, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(14.dp))
        Column {
            Text(label, style = MaterialTheme.typography.bodySmall, color = TextMuted)
            Text(value, style = MaterialTheme.typography.titleMedium, color = valueColor)
        }
    }
}

@Composable
private fun ToggleRow(icon: ImageVector, title: String, text: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = TextMuted, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(14.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(text, style = MaterialTheme.typography.bodySmall, color = TextMuted)
        }
        Switch(checked = checked, onCheckedChange = onChange)
    }
}

@Composable
private fun SecondaryButton(text: String, enabled: Boolean, onClick: () -> Unit) {
    Box(
        Modifier
            .height(66.dp)
            .clip(RoundedCornerShape(20.dp))
            .border(2.dp, MaterialTheme.colorScheme.outline, RoundedCornerShape(20.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 32.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(text, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
    }
}
