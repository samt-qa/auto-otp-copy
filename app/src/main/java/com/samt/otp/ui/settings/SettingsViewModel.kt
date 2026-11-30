// SPDX-License-Identifier: Apache-2.0
package com.samt.otp.ui.settings

import androidx.appcompat.app.AppCompatDelegate
import androidx.core.os.LocaleListCompat
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.samt.otp.data.ClearDelay
import com.samt.otp.data.Settings
import com.samt.otp.data.ThemeMode
import com.samt.otp.di.AppContainer
import com.samt.otp.system.PermissionState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class AppLanguage(val tag: String) { SYSTEM(""), ARABIC("ar"), ENGLISH("en") }

data class SettingsUiState(
    val settings: Settings? = null,
    val language: AppLanguage = AppLanguage.SYSTEM,
    val permissions: PermissionState = PermissionState()
)

fun ThemeMode.toNightMode(): Int = when (this) {
    ThemeMode.SYSTEM -> AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
    ThemeMode.LIGHT -> AppCompatDelegate.MODE_NIGHT_NO
    ThemeMode.DARK -> AppCompatDelegate.MODE_NIGHT_YES
}

class SettingsViewModel(private val container: AppContainer) : ViewModel() {

    private val language = MutableStateFlow(currentLanguage())
    private val permissions = MutableStateFlow(container.permissionChecker.current())

    val uiState: StateFlow<SettingsUiState> =
        combine(container.settings.settings, language, permissions) { s, l, p -> SettingsUiState(s, l, p) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SettingsUiState())

    fun refreshPermissions() {
        permissions.value = container.permissionChecker.current()
    }

    fun setTheme(mode: ThemeMode) {
        viewModelScope.launch { container.settings.setThemeMode(mode) }
        AppCompatDelegate.setDefaultNightMode(mode.toNightMode())
    }

    fun setDynamicColor(on: Boolean) = viewModelScope.launch { container.settings.setDynamicColor(on) }
    fun setClearDelay(delay: ClearDelay) = viewModelScope.launch { container.settings.setClearDelay(delay) }
    fun setConfirmNotification(on: Boolean) = viewModelScope.launch { container.settings.setConfirmNotification(on) }
    fun setVibrate(on: Boolean) = viewModelScope.launch { container.settings.setVibrate(on) }
    fun setAppAllowed(pkg: String, on: Boolean) = viewModelScope.launch { container.settings.setAppAllowed(pkg, on) }

    fun setLanguage(lang: AppLanguage) {
        language.value = lang
        val locales = if (lang == AppLanguage.SYSTEM) LocaleListCompat.getEmptyLocaleList() else LocaleListCompat.forLanguageTags(lang.tag)
        AppCompatDelegate.setApplicationLocales(locales)
    }

    private fun currentLanguage(): AppLanguage {
        val tags = AppCompatDelegate.getApplicationLocales().toLanguageTags()
        return when {
            tags.startsWith("ar") -> AppLanguage.ARABIC
            tags.startsWith("en") -> AppLanguage.ENGLISH
            else -> AppLanguage.SYSTEM
        }
    }
}
