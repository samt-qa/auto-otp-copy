// SPDX-License-Identifier: Apache-2.0
package com.samt.otp.ui.home

import android.text.format.DateUtils
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.samt.otp.R
import com.samt.otp.domain.CodeSource
import com.samt.otp.system.SystemIntents
import com.samt.otp.ui.components.AppCard
import com.samt.otp.ui.components.CodeDisplay
import com.samt.otp.ui.components.SectionTitle
import com.samt.otp.ui.components.SourceRow
import com.samt.otp.ui.components.StatusCard
import com.samt.otp.ui.components.StatusTone
import com.samt.otp.ui.components.rememberSmsPermissionRequester

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(viewModel: HomeViewModel, onOpenSettings: () -> Unit, onOpenFix: () -> Unit) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val resources = LocalResources.current
    val snackbar = remember { SnackbarHostState() }

    LifecycleResumeEffect(Unit) {
        viewModel.refreshPermissions()
        onPauseOrDispose { }
    }

    val smsRequester = rememberSmsPermissionRequester { granted ->
        viewModel.refreshPermissions()
        if (granted) viewModel.setSmsEnabled(true)
    }

    LaunchedEffect(Unit) {
        viewModel.events.collect { event ->
            val message = when (event) {
                is HomeEvent.TestFinished -> if (event.copied) R.string.test_result_copied else R.string.test_result_failed
                HomeEvent.CopiedAgain -> R.string.copied_again
            }
            snackbar.showSnackbar(resources.getString(message))
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.app_name), style = MaterialTheme.typography.titleLarge) },
                actions = {
                    IconButton(onClick = onOpenSettings) {
                        Icon(Icons.Filled.Settings, contentDescription = stringResource(R.string.action_settings))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        snackbarHost = { SnackbarHost(snackbar) },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        if (!state.loaded) return@Scaffold
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            when (state.status) {
                HomeStatus.WORKING -> StatusCard(
                    tone = StatusTone.GOOD,
                    title = stringResource(R.string.status_working_title),
                    body = stringResource(R.string.status_working_body),
                    actionLabel = null,
                    onAction = {}
                )

                HomeStatus.NEEDS_SETUP -> StatusCard(
                    tone = StatusTone.WARNING,
                    title = stringResource(R.string.status_setup_title),
                    body = stringResource(R.string.status_setup_body),
                    actionLabel = stringResource(R.string.action_fix),
                    onAction = {
                        if (state.smsEnabled && !state.smsGranted) {
                            smsRequester.request()
                        } else {
                            SystemIntents.openNotificationListenerSettings(context)
                        }
                    }
                )

                HomeStatus.REDACTED -> StatusCard(
                    tone = StatusTone.WARNING,
                    title = stringResource(R.string.status_redacted_title),
                    body = stringResource(R.string.status_redacted_body),
                    actionLabel = stringResource(R.string.action_fix),
                    onAction = onOpenFix
                )
            }

            SectionTitle(stringResource(R.string.sources_title))
            AppCard {
                SourceRow(
                    icon = Icons.Filled.Phone,
                    title = stringResource(R.string.source_sms),
                    subtitle = sourceSubtitle(state.smsEnabled, state.smsGranted),
                    warning = state.smsEnabled && !state.smsGranted,
                    checked = state.smsEnabled,
                    onCheckedChange = { on ->
                        viewModel.setSmsEnabled(on)
                        if (on && !state.smsGranted) smsRequester.request()
                    },
                    onClick = if (state.smsEnabled && !state.smsGranted) ({ smsRequester.request() }) else null
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                SourceRow(
                    icon = Icons.Filled.Notifications,
                    title = stringResource(R.string.source_apps),
                    subtitle = sourceSubtitle(state.appsEnabled, state.appsGranted),
                    warning = state.appsEnabled && !state.appsGranted,
                    checked = state.appsEnabled,
                    onCheckedChange = { on ->
                        viewModel.setAppsEnabled(on)
                        if (on && !state.appsGranted) SystemIntents.openNotificationListenerSettings(context)
                    },
                    onClick = if (state.appsEnabled && !state.appsGranted) {
                        { SystemIntents.openNotificationListenerSettings(context) }
                    } else {
                        null
                    }
                )
            }

            SectionTitle(stringResource(R.string.last_code_title))
            LastCodeCard(state, viewModel)

            Spacer(Modifier.padding(top = 4.dp))
            val template = stringResource(R.string.test_message)
            OutlinedButton(
                onClick = { viewModel.runTest { code -> String.format(template, code) } },
                modifier = Modifier
                    .align(Alignment.CenterHorizontally)
                    .heightIn(min = 48.dp)
            ) {
                Text(stringResource(R.string.action_test))
            }
            Spacer(Modifier.padding(bottom = 16.dp))
        }
    }
}

@Composable
private fun sourceSubtitle(enabled: Boolean, granted: Boolean): String = when {
    !enabled -> stringResource(R.string.source_off)
    !granted -> stringResource(R.string.source_permission_missing)
    else -> stringResource(R.string.source_active)
}

@Composable
private fun LastCodeCard(state: HomeUiState, viewModel: HomeViewModel) {
    val last = state.lastCode
    AppCard {
        if (last == null) {
            Text(
                stringResource(R.string.last_code_empty),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            return@AppCard
        }
        var revealed by rememberSaveable(last.atMillis) { mutableStateOf(false) }
        CodeDisplay(code = last.code, revealed = revealed, onToggleReveal = { revealed = !revealed })
        val sourceLabel = stringResource(
            when (last.source) {
                CodeSource.SMS -> R.string.source_label_sms
                CodeSource.NOTIFICATION -> R.string.source_label_notification
                CodeSource.TEST -> R.string.source_label_test
            }
        )
        val ago = if (state.nowMillis - last.atMillis < DateUtils.MINUTE_IN_MILLIS) {
            stringResource(R.string.time_just_now)
        } else {
            DateUtils.getRelativeTimeSpanString(last.atMillis, state.nowMillis, DateUtils.MINUTE_IN_MILLIS).toString()
        }
        Text(
            stringResource(R.string.last_code_from, sourceLabel, ago),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
        if (!revealed) {
            Text(
                stringResource(R.string.last_code_reveal_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )
        }
        Spacer(Modifier.padding(top = 8.dp))
        FilledTonalButton(
            onClick = { viewModel.copyAgain(last) },
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 48.dp)
        ) {
            Text(stringResource(R.string.action_copy_again))
        }
    }
}
