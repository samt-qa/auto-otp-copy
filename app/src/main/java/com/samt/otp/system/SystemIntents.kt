// SPDX-License-Identifier: Apache-2.0
package com.samt.otp.system

import android.annotation.SuppressLint
import android.content.ActivityNotFoundException
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.provider.Settings
import androidx.core.net.toUri

/** Opens system screens and external links. No INTERNET permission: links go to the browser. */
object SystemIntents {
    const val RELEASES_URL = "https://github.com/samt-qa/auto-otp-copy/releases"
    const val SOURCE_URL = "https://github.com/samt-qa/auto-otp-copy"
    const val DONT_KILL_URL = "https://dontkillmyapp.com"

    fun openAppInfo(context: Context) = start(
        context,
        Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS, Uri.fromParts("package", context.packageName, null))
    )

    fun openNotificationListenerSettings(context: Context) {
        if (!start(context, Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS))) openAppInfo(context)
    }

    @SuppressLint("BatteryLife") // Core feature: codes must be caught while the phone sleeps.
    fun requestIgnoreBatteryOptimizations(context: Context) {
        val direct = Intent(Settings.ACTION_REQUEST_IGNORE_BATTERY_OPTIMIZATIONS, "package:${context.packageName}".toUri())
        if (!start(context, direct)) start(context, Intent(Settings.ACTION_IGNORE_BATTERY_OPTIMIZATION_SETTINGS))
    }

    fun openUrl(context: Context, url: String) = start(context, Intent(Intent.ACTION_VIEW, url.toUri()))

    private fun start(context: Context, intent: Intent): Boolean = try {
        if (context !is android.app.Activity) intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(intent)
        true
    } catch (_: ActivityNotFoundException) {
        false
    } catch (_: SecurityException) {
        false
    }
}
