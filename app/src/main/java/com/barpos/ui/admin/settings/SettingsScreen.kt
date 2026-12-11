@file:OptIn(ExperimentalMaterial3Api::class)

package com.barpos.ui.admin.settings

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.barpos.BarApplication
import com.barpos.ui.common.MOBILEPAY_PHONE
import com.barpos.ui.common.MobilePayLengthToggle
import com.barpos.ui.common.isDecember
import com.barpos.ui.common.mobilePayLengthOf
import com.barpos.ui.theme.fknfTopBarColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(
    application: BarApplication,
    onNavigateBack: () -> Unit,
    viewModel: SettingsViewModel = viewModel(factory = SettingsViewModel.Factory(application))
) {
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val saveSuccess by viewModel.saveSuccess.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var barName by remember(settings) { mutableStateOf(settings?.barName ?: "") }
    val savedMobilePay = settings?.mobilepayNumber.orEmpty().filter(Char::isDigit)
    var mobilePayNumber by remember(settings) { mutableStateOf(savedMobilePay) }
    var mobilePayDigits by remember(settings) { mutableIntStateOf(mobilePayLengthOf(savedMobilePay)) }
    var currentPin by remember { mutableStateOf("") }
    var newPin by remember { mutableStateOf("") }
    var confirmPin by remember { mutableStateOf("") }
    var pinError by remember { mutableStateOf<String?>(null) }
    var showSuccessSnackbar by remember { mutableStateOf(false) }

    LaunchedEffect(saveSuccess) {
        if (saveSuccess) {
            showSuccessSnackbar = true
            viewModel.clearSaveSuccess()
            currentPin = ""
            newPin = ""
            confirmPin = ""
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Indstillinger") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Tilbage")
                    }
                },
                colors = fknfTopBarColors()
            )
        },
        snackbarHost = {
            if (showSuccessSnackbar) {
                Snackbar(
                    modifier = Modifier.padding(16.dp),
                    action = {
                        TextButton(onClick = { showSuccessSnackbar = false }) {
                            Text("OK")
                        }
                    }
                ) {
                    Text("Indstillinger gemt!")
                }
                LaunchedEffect(showSuccessSnackbar) {
                    kotlinx.coroutines.delay(3000)
                    showSuccessSnackbar = false
                }
            }
        }
    ) { paddingValues ->
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(24.dp),
            horizontalArrangement = Arrangement.spacedBy(24.dp)
        ) {
            // Left column
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // Logo
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            "Logo",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "Vælg et af de 20 logoer, eller upload klubbens eget billede. Det skifter med det samme.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        com.barpos.ui.common.LogoPicker(
                            store = application.logoStore,
                            columns = 7,
                            tileSize = 58.dp,
                            gap = 10.dp
                        )
                    }
                }

                // Bar name
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            "Bar-navn",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "Navnet vises i app-headeren og som kommentar i MobilePay",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = barName,
                                onValueChange = { barName = it },
                                label = { Text("Bar-navn") },
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )
                            Button(
                                onClick = { viewModel.updateBarName(barName) },
                                enabled = barName.isNotBlank()
                            ) {
                                Text("Gem")
                            }
                        }
                    }
                }

                // Club name (optional, shown under the bar's name)
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            "Klubnavn",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "Står under barens navn øverst i appen. Lad feltet stå tomt for at skjule det.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        val savedClub by application.uiPrefs.clubName.collectAsStateWithLifecycle()
                        var clubName by remember(savedClub) { mutableStateOf(savedClub) }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = clubName,
                                onValueChange = { clubName = it.take(50) },
                                label = { Text("Klubnavn") },
                                modifier = Modifier.weight(1f),
                                singleLine = true
                            )
                            Button(
                                onClick = { application.uiPrefs.setClubName(clubName) },
                                enabled = clubName.trim() != savedClub
                            ) {
                                Text("Gem")
                            }
                        }
                    }
                }

                // MobilePay
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            "MobilePay",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "Nummeret medlemmerne betaler til, når de scanner QR-koden. Et MobilePay-nummer har 5 cifre, et telefonnummer 8.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        MobilePayLengthToggle(
                            digits = mobilePayDigits,
                            onChange = { mobilePayDigits = it; mobilePayNumber = mobilePayNumber.take(it) }
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = mobilePayNumber,
                                onValueChange = { mobilePayNumber = it.filter(Char::isDigit).take(mobilePayDigits) },
                                label = {
                                    Text(
                                        if (mobilePayDigits == MOBILEPAY_PHONE) "Telefonnummer (8 cifre)"
                                        else "MobilePay-nummer (5 cifre)"
                                    )
                                },
                                modifier = Modifier.weight(1f),
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                leadingIcon = { Icon(Icons.Default.Phone, contentDescription = null) }
                            )
                            Button(
                                onClick = { viewModel.updateMobilePayNumber(mobilePayNumber) },
                                enabled = mobilePayNumber.length == mobilePayDigits && mobilePayNumber != savedMobilePay
                            ) {
                                Text("Gem")
                            }
                        }
                    }
                }
            }

            // Right column
            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                // Product layout
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            "Visning af varer",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "Sådan står varerne i baren. Det skifter med det samme.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(14.dp))
                        val layout by application.uiPrefs.productLayout.collectAsStateWithLifecycle()
                        com.barpos.ui.common.ProductLayoutPicker(
                            selected = layout,
                            onSelect = application.uiPrefs::setProductLayout
                        )
                    }
                }

                // Tablet
                val snowOn by application.uiPrefs.snowEnabled.collectAsStateWithLifecycle()
                val keepOn by application.uiPrefs.keepScreenOn.collectAsStateWithLifecycle()
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            "Tablet",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        SettingSwitch(
                            title = "Sne i december",
                            description = if (isDecember()) "Let sne falder over skærmen hele december"
                            else "Slås til af sig selv i december",
                            checked = snowOn,
                            onCheckedChange = application.uiPrefs::setSnowEnabled
                        )
                        SettingSwitch(
                            title = "Hold skærmen tændt",
                            description = "Skærmen slukker ikke, mens appen er åben",
                            checked = keepOn,
                            onCheckedChange = application.uiPrefs::setKeepScreenOn
                        )
                    }
                }

                // Change PIN
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            "Skift PIN-kode",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        OutlinedTextField(
                            value = currentPin,
                            onValueChange = {
                                currentPin = it
                                pinError = null
                            },
                            label = { Text("Nuværende PIN") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = newPin,
                            onValueChange = {
                                newPin = it
                                pinError = null
                            },
                            label = { Text("Ny PIN (min. 4 cifre)") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword)
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        OutlinedTextField(
                            value = confirmPin,
                            onValueChange = {
                                confirmPin = it
                                pinError = null
                            },
                            label = { Text("Bekræft ny PIN") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true,
                            visualTransformation = PasswordVisualTransformation(),
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                            isError = pinError != null,
                            supportingText = pinError?.let { { Text(it) } }
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = {
                                when {
                                    currentPin != settings?.adminPin -> pinError = "Forkert nuværende PIN"
                                    newPin.length < 4 -> pinError = "PIN skal være mindst 4 cifre"
                                    newPin != confirmPin -> pinError = "De to PIN-koder matcher ikke"
                                    else -> viewModel.updatePin(newPin)
                                }
                            },
                            modifier = Modifier.fillMaxWidth(),
                            enabled = currentPin.isNotBlank() && newPin.isNotBlank() && confirmPin.isNotBlank()
                        ) {
                            Text("Skift PIN-kode")
                        }
                    }
                }

                // Export
                Card(modifier = Modifier.fillMaxWidth()) {
                    Column(modifier = Modifier.padding(20.dp)) {
                        Text(
                            "Eksporter data",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            "Eksporter alle transaktioner som CSV-fil",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.height(12.dp))
                        Button(
                            onClick = { viewModel.exportCsv(context) },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Default.FileDownload, contentDescription = null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Eksporter CSV")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingSwitch(
    title: String,
    description: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        verticalAlignment = androidx.compose.ui.Alignment.CenterVertically
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium)
            Text(
                description,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(checked = checked, onCheckedChange = onCheckedChange)
    }
}
