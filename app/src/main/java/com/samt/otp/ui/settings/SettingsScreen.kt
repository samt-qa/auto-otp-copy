// SPDX-License-Identifier: Apache-2.0
package com.samt.otp.ui.settings

import android.os.Build
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.samt.otp.R
import com.samt.otp.data.ClearDelay
import com.samt.otp.data.MonitoredApps
import com.samt.otp.data.ThemeMode
import com.samt.otp.system.SystemIntents
import com.samt.otp.ui.components.AppCard
import com.samt.otp.ui.components.SectionTitle
import com.samt.otp.ui.onboarding.VendorTips

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(viewModel: SettingsViewModel, onBack: () -> Unit, onOpenFix: () -> Unit) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val s = state.settings
    val context = LocalContext.current
    val version = remember {
        runCatching { context.packageManager.getPackageInfo(context.packageName, 0).versionName }.getOrNull().orEmpty()
    }
    LifecycleResumeEffect(Unit) {
        viewModel.refreshPermissions()
        onPauseOrDispose { }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.action_settings)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.action_back))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        if (s == null) return@Scaffold
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            SectionTitle(stringResource(R.string.settings_appearance))
            AppCard {
                Choice(
                    options = ThemeMode.entries,
                    selected = s.themeMode,
                    label = {
                        when (it) {
                            ThemeMode.SYSTEM -> R.string.theme_system
                            ThemeMode.LIGHT -> R.string.theme_light
                            ThemeMode.DARK -> R.string.theme_dark
                        }
                    },
                    onSelect = viewModel::setTheme
                )
                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                    Spacer(Modifier.padding(top = 8.dp))
                    SwitchRow(stringResource(R.string.dynamic_color), null, s.dynamicColor, viewModel::setDynamicColor)
                }
            }

            SectionTitle(stringResource(R.string.settings_language))
            AppCard {
                Choice(
                    options = AppLanguage.entries,
                    selected = state.language,
                    label = {
                        when (it) {
                            AppLanguage.SYSTEM -> R.string.lang_system
                            AppLanguage.ARABIC -> R.string.lang_ar
                            AppLanguage.ENGLISH -> R.string.lang_en
                        }
                    },
                    onSelect = viewModel::setLanguage
                )
            }

            SectionTitle(stringResource(R.string.settings_clear))
            AppCard {
                Choice(
                    options = ClearDelay.entries,
                    selected = s.clearDelay,
                    label = {
                        when (it) {
                            ClearDelay.S30 -> R.string.clear_30s
                            ClearDelay.S60 -> R.string.clear_60s
                            ClearDelay.M2 -> R.string.clear_2m
                            ClearDelay.OFF -> R.string.clear_off
                        }
                    },
                    onSelect = viewModel::setClearDelay
                )
                Spacer(Modifier.padding(top = 8.dp))
                Text(
                    stringResource(R.string.clear_note),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            SectionTitle(stringResource(R.string.settings_feedback))
            AppCard {
                SwitchRow(
                    stringResource(R.string.confirm_notification),
                    stringResource(R.string.confirm_notification_desc),
                    s.confirmNotification,
                    viewModel::setConfirmNotification
                )
                HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                SwitchRow(stringResource(R.string.vibration), null, s.vibrate, viewModel::setVibrate)
            }

            SectionTitle(stringResource(R.string.settings_apps))
            AppCard {
                MonitoredApps.all.forEachIndexed { i, app ->
                    if (i > 0) HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
                    SwitchRow(stringResource(app.label), null, app.packageName in s.allowedPackages) {
                        viewModel.setAppAllowed(app.packageName, it)
                    }
                }
            }

            AppCard {
                NavRow(stringResource(R.string.settings_fix), onOpenFix)
            }
            VendorTips()

            SectionTitle(stringResource(R.string.settings_about))
            AppCard {
                Text(stringResource(R.string.app_name), style = MaterialTheme.typography.titleMedium)
                Text(stringResource(R.string.about_version, version), style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.padding(top = 8.dp))
                Text(
                    stringResource(R.string.about_tagline),
                    style = MaterialTheme.typography.bodyLarge,
                    color = MaterialTheme.colorScheme.primary
                )
                Text(stringResource(R.string.about_company), style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.padding(top = 8.dp))
                TextButton(onClick = { SystemIntents.openUrl(context, SystemIntents.RELEASES_URL) }) {
                    Text(stringResource(R.string.action_check_updates))
                }
                TextButton(onClick = { SystemIntents.openUrl(context, SystemIntents.SOURCE_URL) }) {
                    Text(stringResource(R.string.action_source_code))
                }
                Text(
                    stringResource(R.string.about_licenses),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(Modifier.padding(bottom = 16.dp))
        }
    }
}

@Composable
private fun <T> Choice(options: List<T>, selected: T, label: (T) -> Int, onSelect: (T) -> Unit) {
    SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
        options.forEachIndexed { index, option ->
            SegmentedButton(
                selected = option == selected,
                onClick = { onSelect(option) },
                shape = SegmentedButtonDefaults.itemShape(index, options.size)
            ) {
                Text(stringResource(label(option)), maxLines = 1)
            }
        }
    }
}

@Composable
private fun SwitchRow(title: String, subtitle: String?, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 56.dp)
            .clickable(role = Role.Switch) { onChange(!checked) }
            .padding(vertical = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge)
            if (subtitle != null) {
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Switch(checked = checked, onCheckedChange = null)
    }
}

@Composable
private fun NavRow(title: String, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .heightIn(min = 48.dp)
            .clickable(onClick = onClick),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
        Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null)
    }
}
