// SPDX-License-Identifier: Apache-2.0
package com.samt.otp.ui.home

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.samt.otp.data.LastCode
import com.samt.otp.data.LastCodeStore
import com.samt.otp.di.AppContainer
import com.samt.otp.domain.CodeSource
import com.samt.otp.domain.PipelineResult
import com.samt.otp.system.PermissionState
import com.samt.otp.system.SensitiveAccess
import kotlin.random.Random
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class HomeStatus { WORKING, NEEDS_SETUP, REDACTED }

data class HomeUiState(
    val loaded: Boolean = false,
    val status: HomeStatus = HomeStatus.NEEDS_SETUP,
    val smsEnabled: Boolean = true,
    val smsGranted: Boolean = false,
    val appsEnabled: Boolean = true,
    val appsGranted: Boolean = false,
    val lastCode: LastCode? = null,
    val nowMillis: Long = 0L
)

sealed interface HomeEvent {
    data class TestFinished(val copied: Boolean) : HomeEvent
    data object CopiedAgain : HomeEvent
}

class HomeViewModel(private val container: AppContainer) : ViewModel() {

    private val permissions = MutableStateFlow(container.permissionChecker.current())

    private val ticker = flow {
        while (true) {
            val now = System.currentTimeMillis()
            container.lastCodeStore.purgeIfOlderThan(now, LastCodeStore.DISPLAY_WINDOW_MILLIS)
            emit(now)
            delay(TICK_MILLIS)
        }
    }

    private val _events = MutableSharedFlow<HomeEvent>(extraBufferCapacity = 4)
    val events: SharedFlow<HomeEvent> = _events

    val uiState: StateFlow<HomeUiState> = combine(
        container.settings.settings,
        container.lastCodeStore.lastCode,
        permissions,
        ticker
    ) { s, last, p, _ ->
        // The ticker only forces a refresh; always compare against the real clock so a code that
        // arrives between ticks is shown immediately.
        val now = System.currentTimeMillis()
        val visibleCode = last?.takeIf { now - it.atMillis in 0 until LastCodeStore.DISPLAY_WINDOW_MILLIS }
        HomeUiState(
            loaded = true,
            status = statusOf(s.smsEnabled, s.notificationsEnabled, s.redactedAtMillis, p, now),
            smsEnabled = s.smsEnabled,
            smsGranted = p.smsGranted,
            appsEnabled = s.notificationsEnabled,
            appsGranted = p.notificationAccess,
            lastCode = visibleCode,
            nowMillis = now
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HomeUiState())

    fun refreshPermissions() {
        permissions.value = container.permissionChecker.current()
    }

    fun setSmsEnabled(on: Boolean) = viewModelScope.launch { container.settings.setSmsEnabled(on) }

    fun setAppsEnabled(on: Boolean) = viewModelScope.launch { container.settings.setNotificationsEnabled(on) }

    fun copyAgain(code: LastCode) = viewModelScope.launch {
        container.pipeline.recopy(code.code, code.source)
        _events.emit(HomeEvent.CopiedAgain)
    }

    /** Runs a fake message through the exact same pipeline as real SMS and notifications. */
    fun runTest(messageTemplate: (String) -> String) = viewModelScope.launch {
        val code = Random.nextInt(100_000, 1_000_000).toString()
        val result = container.pipeline.process(messageTemplate(code), CodeSource.TEST)
        _events.emit(HomeEvent.TestFinished(result is PipelineResult.Copied))
    }

    companion object {
        private const val TICK_MILLIS = 15_000L
        private const val REDACTION_RECENT_MILLIS = 7L * 24 * 60 * 60 * 1000

        fun statusOf(smsEnabled: Boolean, appsEnabled: Boolean, redactedAt: Long, p: PermissionState, now: Long): HomeStatus {
            val smsWorks = smsEnabled && p.smsGranted
            val appsWork = appsEnabled && p.notificationAccess
            val smsMissing = smsEnabled && !p.smsGranted
            return when {
                appsWork && redactedAt > 0 && now - redactedAt < REDACTION_RECENT_MILLIS &&
                    p.sensitiveAccess != SensitiveAccess.ALLOWED -> HomeStatus.REDACTED

                smsMissing || (!smsWorks && !appsWork) -> HomeStatus.NEEDS_SETUP

                else -> HomeStatus.WORKING
            }
        }
    }
}
