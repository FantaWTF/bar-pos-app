package com.barpos.ui.common

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Small display preferences for this tablet. Kept in SharedPreferences rather than the
 * Room database so the database schema (and existing data) stays untouched.
 */
class UiPrefs(context: Context) {
    private val prefs = context.getSharedPreferences("ui_prefs", Context.MODE_PRIVATE)

    private val _snowEnabled = MutableStateFlow(prefs.getBoolean(KEY_SNOW, true))
    val snowEnabled: StateFlow<Boolean> = _snowEnabled.asStateFlow()

    private val _keepScreenOn = MutableStateFlow(prefs.getBoolean(KEY_KEEP_ON, true))
    val keepScreenOn: StateFlow<Boolean> = _keepScreenOn.asStateFlow()

    private val _clubName = MutableStateFlow(prefs.getString(KEY_CLUB, "") ?: "")
    /** The club's name, shown under the bar's name. Empty when the club has not set one. */
    val clubName: StateFlow<String> = _clubName.asStateFlow()

    fun setClubName(name: String) {
        val value = name.trim()
        prefs.edit().putString(KEY_CLUB, value).apply()
        _clubName.value = value
    }

    private val _productLayout = MutableStateFlow(ProductLayout.fromId(prefs.getString(KEY_LAYOUT, null)))
    val productLayout: StateFlow<ProductLayout> = _productLayout.asStateFlow()

    fun setProductLayout(layout: ProductLayout) {
        prefs.edit().putString(KEY_LAYOUT, layout.id).apply()
        _productLayout.value = layout
    }

    /** False until the first-run setup guide has been completed on this tablet. */
    val setupDone: Boolean get() = prefs.getBoolean(KEY_SETUP_DONE, false)

    fun setSetupDone(done: Boolean) {
        prefs.edit().putBoolean(KEY_SETUP_DONE, done).apply()
    }

    fun setSnowEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_SNOW, enabled).apply()
        _snowEnabled.value = enabled
    }

    fun setKeepScreenOn(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_KEEP_ON, enabled).apply()
        _keepScreenOn.value = enabled
    }

    private companion object {
        const val KEY_SNOW = "december_snow"
        const val KEY_KEEP_ON = "keep_screen_on"
        const val KEY_SETUP_DONE = "setup_done"
        const val KEY_LAYOUT = "product_layout"
        const val KEY_CLUB = "club_name"
    }
}
