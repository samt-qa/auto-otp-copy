// SPDX-License-Identifier: Apache-2.0
package com.samt.otp.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

enum class ThemeMode { SYSTEM, LIGHT, DARK }

enum class ClearDelay(val seconds: Int) { S30(30), S60(60), M2(120), OFF(0) }

data class Settings(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val dynamicColor: Boolean = false,
    val clearDelay: ClearDelay = ClearDelay.S60,
    val confirmNotification: Boolean = true,
    val vibrate: Boolean = true,
    val smsEnabled: Boolean = true,
    val notificationsEnabled: Boolean = true,
    val allowedPackages: Set<String> = MonitoredApps.defaultPackages,
    val onboardingDone: Boolean = false,
    val redactedAtMillis: Long = 0L
)

private val Context.settingsStore: DataStore<Preferences> by preferencesDataStore(name = "settings")

class SettingsRepository(context: Context) {
    private val store = context.applicationContext.settingsStore

    private object Keys {
        val theme = stringPreferencesKey("theme_mode")
        val dynamic = booleanPreferencesKey("dynamic_color")
        val clear = stringPreferencesKey("clear_delay")
        val confirm = booleanPreferencesKey("confirm_notification")
        val vibrate = booleanPreferencesKey("vibrate")
        val sms = booleanPreferencesKey("sms_enabled")
        val notifications = booleanPreferencesKey("notifications_enabled")
        val allowed = stringSetPreferencesKey("allowed_packages")
        val onboarding = booleanPreferencesKey("onboarding_done")
        val redacted = longPreferencesKey("redacted_at")
    }

    val settings: Flow<Settings> = store.data.map { p ->
        val d = Settings()
        Settings(
            themeMode = p[Keys.theme]?.let { runCatching { ThemeMode.valueOf(it) }.getOrNull() } ?: d.themeMode,
            dynamicColor = p[Keys.dynamic] ?: d.dynamicColor,
            clearDelay = p[Keys.clear]?.let { runCatching { ClearDelay.valueOf(it) }.getOrNull() } ?: d.clearDelay,
            confirmNotification = p[Keys.confirm] ?: d.confirmNotification,
            vibrate = p[Keys.vibrate] ?: d.vibrate,
            smsEnabled = p[Keys.sms] ?: d.smsEnabled,
            notificationsEnabled = p[Keys.notifications] ?: d.notificationsEnabled,
            allowedPackages = p[Keys.allowed] ?: d.allowedPackages,
            onboardingDone = p[Keys.onboarding] ?: d.onboardingDone,
            redactedAtMillis = p[Keys.redacted] ?: d.redactedAtMillis
        )
    }

    suspend fun current(): Settings = settings.first()

    suspend fun setThemeMode(mode: ThemeMode) = store.edit { it[Keys.theme] = mode.name }
    suspend fun setDynamicColor(on: Boolean) = store.edit { it[Keys.dynamic] = on }
    suspend fun setClearDelay(delay: ClearDelay) = store.edit { it[Keys.clear] = delay.name }
    suspend fun setConfirmNotification(on: Boolean) = store.edit { it[Keys.confirm] = on }
    suspend fun setVibrate(on: Boolean) = store.edit { it[Keys.vibrate] = on }
    suspend fun setSmsEnabled(on: Boolean) = store.edit { it[Keys.sms] = on }
    suspend fun setNotificationsEnabled(on: Boolean) = store.edit { it[Keys.notifications] = on }
    suspend fun setOnboardingDone() = store.edit { it[Keys.onboarding] = true }
    suspend fun markRedacted(atMillis: Long) = store.edit { it[Keys.redacted] = atMillis }

    suspend fun setAppAllowed(packageName: String, allowed: Boolean) = store.edit { p ->
        val currentSet = p[Keys.allowed] ?: MonitoredApps.defaultPackages
        p[Keys.allowed] = if (allowed) currentSet + packageName else currentSet - packageName
    }
}
