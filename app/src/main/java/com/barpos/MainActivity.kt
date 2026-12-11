package com.barpos

import android.graphics.Color
import android.os.Bundle
import android.view.WindowManager
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.barpos.ui.common.LocalClubName
import com.barpos.ui.common.LocalLogo
import com.barpos.ui.common.SnowOverlay
import com.barpos.ui.common.isDecember
import com.barpos.ui.common.resolveLogo
import com.barpos.ui.navigation.NavGraph
import com.barpos.ui.navigation.Screen
import com.barpos.ui.theme.BarPosTheme
import com.barpos.ui.theme.Night0
import com.barpos.ui.theme.TextHigh

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(Color.TRANSPARENT)
        )
        super.onCreate(savedInstanceState)
        hideSystemBars()
        val application = application as BarApplication
        setContent {
            BarPosTheme {
                BarApp(application)
            }
        }
    }

    @Composable
    private fun BarApp(application: BarApplication) {
        val keepScreenOn by application.uiPrefs.keepScreenOn.collectAsStateWithLifecycle()
        val snowEnabled by application.uiPrefs.snowEnabled.collectAsStateWithLifecycle()
        LaunchedEffect(keepScreenOn) {
            if (keepScreenOn) window.addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            else window.clearFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        }
        val logoId by application.logoStore.selected.collectAsStateWithLifecycle()
        val customLogo by application.logoStore.custom.collectAsStateWithLifecycle()
        val clubName by application.uiPrefs.clubName.collectAsStateWithLifecycle()
        val navController = rememberNavController()
        val route = navController.currentBackStackEntryAsState().value?.destination?.route
        CompositionLocalProvider(
            LocalLogo provides resolveLogo(logoId, customLogo),
            LocalClubName provides clubName
        ) {
            Surface(color = Night0, contentColor = TextHigh, modifier = Modifier.fillMaxSize()) {
                Box(Modifier.imePadding()) {
                    NavGraph(navController = navController, application = application)
                    // December easter egg. Never over the QR code, so phones can scan it cleanly.
                    if (snowEnabled && isDecember() && route != Screen.QRPayment.route) {
                        SnowOverlay()
                    }
                }
            }
        }
    }

    override fun onWindowFocusChanged(hasFocus: Boolean) {
        super.onWindowFocusChanged(hasFocus)
        if (hasFocus) hideSystemBars()
    }

    /** Full screen like a till: the bars come back with a swipe from the edge. */
    private fun hideSystemBars() {
        WindowCompat.getInsetsController(window, window.decorView).apply {
            systemBarsBehavior = WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
            hide(WindowInsetsCompat.Type.systemBars())
        }
    }
}
