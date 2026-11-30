// SPDX-License-Identifier: Apache-2.0
package com.samt.otp.ui.settings

import android.content.ClipData
import android.content.ClipboardManager
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.LifecycleResumeEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.samt.otp.R
import com.samt.otp.system.PermissionChecker
import com.samt.otp.system.SensitiveAccess
import com.samt.otp.ui.components.AppCard
import com.samt.otp.ui.theme.JetBrainsMono
import com.samt.otp.ui.theme.LocalStatusColors
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FixNotificationsScreen(viewModel: SettingsViewModel, onBack: () -> Unit) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val command = remember { PermissionChecker.adbCommand(context.packageName) }
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val copiedMessage = stringResource(R.string.command_copied)
    LifecycleResumeEffect(Unit) {
        viewModel.refreshPermissions()
        onPauseOrDispose { }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.fix_title)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = stringResource(R.string.action_back))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.background)
            )
        },
        snackbarHost = { SnackbarHost(snackbar) },
        containerColor = MaterialTheme.colorScheme.background
    ) { padding ->
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val status = LocalStatusColors.current
            AppCard {
                Text(stringResource(R.string.fix_status_label), style = MaterialTheme.typography.titleSmall)
                val (text, color) = when (state.permissions.sensitiveAccess) {
                    SensitiveAccess.NOT_NEEDED -> stringResource(R.string.fix_not_needed) to status.success
                    SensitiveAccess.ALLOWED -> stringResource(R.string.fix_status_ok) to status.success
                    SensitiveAccess.BLOCKED -> stringResource(R.string.fix_status_blocked) to status.warning
                    SensitiveAccess.UNKNOWN -> stringResource(R.string.fix_status_unknown) to MaterialTheme.colorScheme.onSurfaceVariant
                }
                Text(text, style = MaterialTheme.typography.titleLarge, color = color)
            }

            Text(stringResource(R.string.fix_intro), style = MaterialTheme.typography.bodyLarge)

            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
                Surface(shape = MaterialTheme.shapes.small, color = MaterialTheme.colorScheme.surfaceVariant) {
                    Box(Modifier.padding(16.dp)) {
                        SelectionContainer {
                            Text(command, fontFamily = JetBrainsMono, fontSize = 14.sp, lineHeight = 20.sp)
                        }
                    }
                }
            }
            Button(
                onClick = {
                    context.getSystemService(ClipboardManager::class.java)
                        .setPrimaryClip(ClipData.newPlainText("adb", command))
                    scope.launch { snackbar.showSnackbar(copiedMessage) }
                },
                modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
            ) {
                Text(stringResource(R.string.action_copy_command))
            }

            AppCard {
                Text(stringResource(R.string.fix_steps_title), style = MaterialTheme.typography.titleMedium)
                Text(stringResource(R.string.fix_steps), style = MaterialTheme.typography.bodyMedium)
            }
            AppCard {
                Text(stringResource(R.string.fix_oem_note), style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}
