// SPDX-License-Identifier: Apache-2.0
package com.samt.otp.system

import android.Manifest
import android.app.AppOpsManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.os.PowerManager
import android.os.Process
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat

/** Whether Android 15+ lets this app see OTP content inside other apps' notifications. */
enum class SensitiveAccess { NOT_NEEDED, ALLOWED, BLOCKED, UNKNOWN }

data class PermissionState(
    val smsGranted: Boolean = false,
    val notificationAccess: Boolean = false,
    val postNotifications: Boolean = false,
    val ignoringBatteryOptimizations: Boolean = false,
    val sensitiveAccess: SensitiveAccess = SensitiveAccess.UNKNOWN
)

class PermissionChecker(private val context: Context) {

    fun current(): PermissionState = PermissionState(
        smsGranted = isGranted(Manifest.permission.RECEIVE_SMS),
        notificationAccess = NotificationManagerCompat.getEnabledListenerPackages(context).contains(context.packageName),
        postNotifications = NotificationManagerCompat.from(context).areNotificationsEnabled(),
        ignoringBatteryOptimizations = context.getSystemService(PowerManager::class.java)
            ?.isIgnoringBatteryOptimizations(context.packageName) == true,
        sensitiveAccess = sensitiveAccess()
    )

    private fun isGranted(permission: String) = ContextCompat.checkSelfPermission(context, permission) == PackageManager.PERMISSION_GRANTED

    @Suppress("DEPRECATION") // unsafeCheckOpNoThrow is the only public check for a hidden op string.
    private fun sensitiveAccess(): SensitiveAccess {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.VANILLA_ICE_CREAM) return SensitiveAccess.NOT_NEEDED
        return try {
            val appOps = context.getSystemService(AppOpsManager::class.java)
            when (appOps.unsafeCheckOpNoThrow(OP_RECEIVE_SENSITIVE_NOTIFICATIONS, Process.myUid(), context.packageName)) {
                AppOpsManager.MODE_ALLOWED -> SensitiveAccess.ALLOWED
                AppOpsManager.MODE_IGNORED, AppOpsManager.MODE_ERRORED -> SensitiveAccess.BLOCKED
                else -> SensitiveAccess.UNKNOWN
            }
        } catch (_: IllegalArgumentException) {
            SensitiveAccess.UNKNOWN
        } catch (_: SecurityException) {
            SensitiveAccess.UNKNOWN
        }
    }

    companion object {
        /** Hidden AppOp; the string is stable since Android 15. */
        const val OP_RECEIVE_SENSITIVE_NOTIFICATIONS = "android:receive_sensitive_notifications"

        fun adbCommand(packageName: String) = "adb shell cmd appops set --user 0 $packageName RECEIVE_SENSITIVE_NOTIFICATIONS allow"
    }
}
