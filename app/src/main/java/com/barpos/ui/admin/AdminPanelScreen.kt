@file:OptIn(ExperimentalMaterial3Api::class)

package com.barpos.ui.admin

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.barpos.BuildConfigInfo
import com.barpos.ui.common.APP_NAME
import com.barpos.ui.theme.AccentPalette
import com.barpos.ui.theme.SkyGlow
import com.barpos.ui.theme.TextMuted
import com.barpos.ui.theme.fknfTopBarColors

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminPanelScreen(
    onNavigateToMembers: () -> Unit,
    onNavigateToProducts: () -> Unit,
    onNavigateToStats: () -> Unit,
    onNavigateToSettings: () -> Unit,
    onNavigateBack: () -> Unit
) {
    Scaffold(
        containerColor = Color.Transparent,
        modifier = Modifier.background(SkyGlow),
        topBar = {
            TopAppBar(
                title = { Text("Admin") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Tilbage")
                    }
                },
                colors = fknfTopBarColors()
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 40.dp, vertical = 24.dp),
            verticalArrangement = Arrangement.Center
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(20.dp)
            ) {
                AdminMenuCard("Medlemmer", "Opret og ret medlemmer", Icons.Default.Groups, AccentPalette[1], onNavigateToMembers, Modifier.weight(1f))
                AdminMenuCard("Produkter", "Sortiment, priser og kategorier", Icons.Default.LocalBar, AccentPalette[0], onNavigateToProducts, Modifier.weight(1f))
                AdminMenuCard("Statistik", "Omsætning og topsælgere", Icons.Default.Insights, AccentPalette[2], onNavigateToStats, Modifier.weight(1f))
                AdminMenuCard("Indstillinger", "Bar-navn, MobilePay, PIN og sne", Icons.Default.Tune, AccentPalette[3], onNavigateToSettings, Modifier.weight(1f))
            }
            Spacer(Modifier.height(36.dp))
            // The app's own name and version; nothing about the club, which the bar can change.
            Text(
                "$APP_NAME  ·  version ${BuildConfigInfo.versionName}",
                style = MaterialTheme.typography.bodyMedium,
                color = TextMuted
            )
        }
    }
}

@Composable
private fun AdminMenuCard(
    title: String,
    description: String,
    icon: ImageVector,
    accent: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(250.dp),
        shape = RoundedCornerShape(28.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outlineVariant)
    ) {
        Box(Modifier.background(Brush.verticalGradient(listOf(accent.copy(alpha = 0.14f), Color.Transparent)))) {
            Column(Modifier.padding(24.dp)) {
                Box(
                    Modifier
                        .size(60.dp)
                        .clip(CircleShape)
                        .background(accent.copy(alpha = 0.2f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(icon, contentDescription = null, tint = accent, modifier = Modifier.size(32.dp))
                }
                Spacer(Modifier.weight(1f))
                Text(title, style = MaterialTheme.typography.headlineSmall)
                Spacer(Modifier.height(4.dp))
                Text(description, style = MaterialTheme.typography.bodyMedium, color = TextMuted)
                Spacer(Modifier.height(14.dp))
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = accent)
            }
        }
    }
}
