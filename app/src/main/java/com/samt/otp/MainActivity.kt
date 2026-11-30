// SPDX-License-Identifier: Apache-2.0
package com.samt.otp

import android.os.Bundle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.samt.otp.data.Settings
import com.samt.otp.di.AppContainer
import com.samt.otp.ui.home.HomeScreen
import com.samt.otp.ui.home.HomeViewModel
import com.samt.otp.ui.onboarding.OnboardingScreen
import com.samt.otp.ui.settings.FixNotificationsScreen
import com.samt.otp.ui.settings.SettingsScreen
import com.samt.otp.ui.settings.SettingsViewModel
import com.samt.otp.ui.settings.toNightMode
import com.samt.otp.ui.theme.OtpCopyTheme
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        val container = (application as OtpCopyApp).container
        // One small local read so the first frame already uses the chosen theme.
        val initial = runBlocking { container.settings.current() }
        AppCompatDelegate.setDefaultNightMode(initial.themeMode.toNightMode())
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { AppRoot(container, initial) }
    }
}

private enum class Screen { HOME, SETTINGS, FIX }

@Composable
private fun AppRoot(container: AppContainer, initial: Settings) {
    val settings by container.settings.settings.collectAsStateWithLifecycle(initial)
    val scope = rememberCoroutineScope()
    var stack by rememberSaveable { mutableStateOf(listOf(Screen.HOME)) }
    val screen = stack.last()

    OtpCopyTheme(dynamicColor = settings.dynamicColor) {
        // Surface (not a plain background) so text defaults to onBackground in dark mode.
        Surface(Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            Box(Modifier.fillMaxSize()) {
                if (!settings.onboardingDone) {
                    OnboardingScreen(
                        permissionChecker = container.permissionChecker,
                        onFinish = { scope.launch { container.settings.setOnboardingDone() } }
                    )
                    return@Box
                }

                BackHandler(enabled = stack.size > 1) { stack = stack.dropLast(1) }
                val push: (Screen) -> Unit = { stack = stack + it }
                val pop: () -> Unit = { stack = stack.dropLast(1) }

                when (screen) {
                    Screen.HOME -> HomeScreen(
                        viewModel = viewModel { HomeViewModel(container) },
                        onOpenSettings = { push(Screen.SETTINGS) },
                        onOpenFix = { push(Screen.FIX) }
                    )

                    Screen.SETTINGS -> SettingsScreen(
                        viewModel = viewModel { SettingsViewModel(container) },
                        onBack = pop,
                        onOpenFix = { push(Screen.FIX) }
                    )

                    Screen.FIX -> FixNotificationsScreen(
                        viewModel = viewModel { SettingsViewModel(container) },
                        onBack = pop
                    )
                }
            }
        }
    }
}
