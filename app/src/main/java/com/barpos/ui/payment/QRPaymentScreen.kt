package com.barpos.ui.payment

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PhoneIphone
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.barpos.BarApplication
import com.barpos.ui.common.Avatar
import com.barpos.ui.common.SectionLabel
import com.barpos.ui.common.formatKr
import com.barpos.ui.common.formatMobilePay
import com.barpos.ui.pos.BigButton
import com.barpos.ui.theme.Night0
import com.barpos.ui.theme.Rose
import com.barpos.ui.theme.SkyGlow
import com.barpos.ui.theme.TextMuted
import kotlin.math.abs

@Composable
fun QRPaymentScreen(
    application: BarApplication,
    memberId: Long,
    onPaymentComplete: () -> Unit,
    onCancel: () -> Unit,
    viewModel: QRPaymentViewModel = viewModel(
        factory = QRPaymentViewModel.Factory(application, memberId)
    )
) {
    val member by viewModel.member.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val qrBitmap by viewModel.qrBitmap.collectAsStateWithLifecycle()
    val paymentAmount by viewModel.paymentAmount.collectAsStateWithLifecycle()
    val mobilePayNumber = settings?.mobilepayNumber.orEmpty()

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
            Modifier
                .align(Alignment.Center)
                .padding(horizontal = 64.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(56.dp)
        ) {
            // QR code on white, so every phone camera reads it
            Surface(
                shape = RoundedCornerShape(36.dp),
                color = Color.White,
                modifier = Modifier.size(440.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    val bitmap = qrBitmap
                    when {
                        bitmap != null -> Image(
                            bitmap = bitmap.asImageBitmap(),
                            contentDescription = "MobilePay QR-kode",
                            filterQuality = FilterQuality.None,
                            modifier = Modifier.size(380.dp)
                        )
                        settings != null && mobilePayNumber.isBlank() -> Text(
                            "MobilePay-nummer mangler.\nSæt det under Admin › Indstillinger.",
                            color = Night0,
                            style = MaterialTheme.typography.titleMedium,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(32.dp)
                        )
                        else -> CircularProgressIndicator(color = Night0)
                    }
                }
            }

            Column(Modifier.widthIn(max = 460.dp)) {
                SectionLabel("Betal med MobilePay")
                Spacer(Modifier.height(14.dp))
                member?.let { m ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Avatar(m.name, size = 48.dp, highlighted = true)
                        Spacer(Modifier.width(14.dp))
                        Text(m.name, style = MaterialTheme.typography.headlineSmall)
                    }
                }
                Spacer(Modifier.height(10.dp))
                Text(
                    formatKr(abs(paymentAmount)),
                    style = MaterialTheme.typography.displayLarge,
                    color = Rose
                )
                Spacer(Modifier.height(20.dp))
                Step(1, "Scan QR-koden med telefonens kamera")
                Step(2, "Godkend beløbet i MobilePay")
                Step(3, "Tryk \"Betaling modtaget\", når pengene er kommet")
                if (mobilePayNumber.isNotBlank()) {
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.PhoneIphone, contentDescription = null, tint = TextMuted, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Eller send til ${formatMobilePay(mobilePayNumber.filter(Char::isDigit))}", style = MaterialTheme.typography.bodyMedium, color = TextMuted)
                    }
                }
                Spacer(Modifier.height(28.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    OutlinedButton(
                        onClick = onCancel,
                        modifier = Modifier
                            .weight(1f)
                            .height(66.dp),
                        shape = RoundedCornerShape(20.dp),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline)
                    ) {
                        Text("Annuller", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                    }
                    BigButton(
                        text = "Betaling modtaget",
                        icon = Icons.Default.CheckCircle,
                        enabled = member != null && paymentAmount > 0.0,
                        onClick = { viewModel.confirmPayment(onPaymentComplete) },
                        modifier = Modifier.weight(1.4f)
                    )
                }
            }
        }
    }
}

@Composable
private fun Step(number: Int, text: String) {
    Row(Modifier.padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(
            Modifier
                .size(30.dp)
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceContainerHigh),
            contentAlignment = Alignment.Center
        ) {
            Text("$number", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
        }
        Spacer(Modifier.width(14.dp))
        Text(text, style = MaterialTheme.typography.bodyLarge)
    }
}
