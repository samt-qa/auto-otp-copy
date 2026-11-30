// SPDX-License-Identifier: Apache-2.0
package com.samt.otp.ui.onboarding

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.samt.otp.R
import com.samt.otp.system.PermissionChecker
import com.samt.otp.system.SystemIntents
import com.samt.otp.ui.components.AppCard
import com.samt.otp.ui.components.ExpandableHelp
import com.samt.otp.ui.components.OfflineBadge
import com.samt.otp.ui.components.rememberSmsPermissionRequester
import com.samt.otp.ui.theme.LocalStatusColors

private const val STEPS = 3

@Composable
fun OnboardingScreen(permissionChecker: PermissionChecker, onFinish: () -> Unit) {
    var step by rememberSaveable { mutableIntStateOf(0) }
    var permissions by remember { mutableStateOf(permissionChecker.current()) }
    LifecycleResumeEffect(Unit) {
        permissions = permissionChecker.current()
        onPauseOrDispose { }
    }

    val notificationsLauncher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { onFinish() }
    val finish = {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU && !permissions.postNotifications) {
            notificationsLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            onFinish()
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .safeDrawingPadding()
            .padding(20.dp)
    ) {
        Text(
            stringResource(R.string.onb_step, step + 1, STEPS),
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.padding(top = 8.dp))
        LinearProgressIndicator(progress = { (step + 1f) / STEPS }, modifier = Modifier.fillMaxWidth())
        Spacer(Modifier.padding(top = 24.dp))

        AnimatedContent(
            targetState = step,
            transitionSpec = { fadeIn() togetherWith fadeOut() },
            modifier = Modifier.weight(1f),
            label = "step"
        ) { current ->
            Column(
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                when (current) {
                    0 -> WelcomeStep()

                    1 -> SmsStep(granted = permissions.smsGranted, onChanged = { permissions = permissionChecker.current() })

                    else -> AppsStep(
                        notificationAccess = permissions.notificationAccess,
                        batteryOk = permissions.ignoringBatteryOptimizations
                    )
                }
            }
        }

        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            if (step == 1 && !permissions.smsGranted) {
                TextButton(onClick = { step++ }, modifier = Modifier.heightIn(min = 48.dp)) {
                    Text(stringResource(R.string.action_skip))
                }
            }
            Spacer(Modifier.weight(1f))
            Button(
                onClick = { if (step < STEPS - 1) step++ else finish() },
                modifier = Modifier.heightIn(min = 52.dp)
            ) {
                Text(stringResource(if (step < STEPS - 1) R.string.action_next else R.string.onb_finish))
            }
        }
    }
}

@Composable
private fun ColumnScope.WelcomeStep() {
    Spacer(Modifier.padding(top = 24.dp))
    Icon(
        painter = painterResource(R.drawable.ic_launcher_foreground),
        contentDescription = null,
        tint = androidx.compose.ui.graphics.Color.Unspecified,
        modifier = Modifier
            .size(140.dp)
            .align(Alignment.CenterHorizontally)
    )
    Text(stringResource(R.string.onb_welcome_title), style = MaterialTheme.typography.headlineMedium)
    Text(stringResource(R.string.onb_welcome_body), style = MaterialTheme.typography.bodyLarge)
    OfflineBadge()
}

@Composable
private fun SmsStep(granted: Boolean, onChanged: () -> Unit) {
    val context = LocalContext.current
    val requester = rememberSmsPermissionRequester { onChanged() }
    Text(stringResource(R.string.onb_sms_title), style = MaterialTheme.typography.headlineMedium)
    Text(stringResource(R.string.onb_sms_body), style = MaterialTheme.typography.bodyLarge)
    if (granted) {
        GrantedRow(stringResource(R.string.onb_sms_granted))
    } else {
        Button(onClick = requester.request, modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)) {
            Text(stringResource(if (requester.permanentlyDenied) R.string.action_open_settings else R.string.action_allow))
        }
        if (requester.permanentlyDenied) {
            Text(stringResource(R.string.onb_sms_denied_forever), style = MaterialTheme.typography.bodyMedium)
        }
        RestrictedSettingsHelp(onOpenAppInfo = { SystemIntents.openAppInfo(context) })
    }
}

@Composable
private fun AppsStep(notificationAccess: Boolean, batteryOk: Boolean) {
    val context = LocalContext.current
    Text(stringResource(R.string.onb_apps_title), style = MaterialTheme.typography.headlineMedium)
    Text(stringResource(R.string.onb_apps_body), style = MaterialTheme.typography.bodyLarge)
    if (notificationAccess) {
        GrantedRow(stringResource(R.string.onb_apps_granted))
    } else {
        Button(
            onClick = { SystemIntents.openNotificationListenerSettings(context) },
            modifier = Modifier.fillMaxWidth().heightIn(min = 52.dp)
        ) {
            Text(stringResource(R.string.action_open_notification_access))
        }
        RestrictedSettingsHelp(onOpenAppInfo = { SystemIntents.openAppInfo(context) })
    }

    AppCard {
        Text(stringResource(R.string.battery_title), style = MaterialTheme.typography.titleMedium)
        Spacer(Modifier.padding(top = 4.dp))
        Text(stringResource(R.string.battery_body), style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.padding(top = 12.dp))
        if (batteryOk) {
            GrantedRow(stringResource(R.string.battery_ok))
        } else {
            OutlinedButton(
                onClick = { SystemIntents.requestIgnoreBatteryOptimizations(context) },
                modifier = Modifier.fillMaxWidth().heightIn(min = 48.dp)
            ) {
                Text(stringResource(R.string.action_battery))
            }
        }
    }
    VendorTips()
}

@Composable
fun VendorTips() {
    val context = LocalContext.current
    ExpandableHelp(
        title = stringResource(R.string.vendor_tips_title),
        body = listOf(
            stringResource(R.string.vendor_samsung),
            stringResource(R.string.vendor_xiaomi),
            stringResource(R.string.vendor_oppo),
            stringResource(R.string.vendor_honor)
        ).joinToString("\n\n")
    ) {
        TextButton(onClick = { SystemIntents.openUrl(context, SystemIntents.DONT_KILL_URL) }) {
            Text(stringResource(R.string.action_dontkillmyapp))
        }
    }
}

@Composable
private fun RestrictedSettingsHelp(onOpenAppInfo: () -> Unit) {
    ExpandableHelp(
        title = stringResource(R.string.restricted_help_title),
        body = stringResource(R.string.restricted_help_body)
    ) {
        TextButton(onClick = onOpenAppInfo) { Text(stringResource(R.string.action_open_app_info)) }
    }
}

@Composable
private fun GrantedRow(text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(Icons.Filled.CheckCircle, contentDescription = null, tint = LocalStatusColors.current.success)
        Spacer(Modifier.width(8.dp))
        Text(text, style = MaterialTheme.typography.titleMedium)
    }
}
