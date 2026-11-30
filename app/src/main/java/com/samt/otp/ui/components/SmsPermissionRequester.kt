// SPDX-License-Identifier: Apache-2.0
package com.samt.otp.ui.components

import android.Manifest
import androidx.activity.compose.LocalActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.core.app.ActivityCompat
import com.samt.otp.system.SystemIntents

/** Requests RECEIVE_SMS; once Android stops showing the dialog, opens app settings instead. */
class SmsPermissionRequester(val permanentlyDenied: Boolean, val request: () -> Unit)

@Composable
fun rememberSmsPermissionRequester(onResult: (Boolean) -> Unit): SmsPermissionRequester {
    val activity = LocalActivity.current
    val context = LocalContext.current
    var permanentlyDenied by rememberSaveable { mutableStateOf(false) }
    val launcher = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        if (!granted && activity != null) {
            permanentlyDenied = !ActivityCompat.shouldShowRequestPermissionRationale(activity, Manifest.permission.RECEIVE_SMS)
        }
        onResult(granted)
    }
    return SmsPermissionRequester(permanentlyDenied) {
        if (permanentlyDenied) SystemIntents.openAppInfo(context) else launcher.launch(Manifest.permission.RECEIVE_SMS)
    }
}
