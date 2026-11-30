// SPDX-License-Identifier: Apache-2.0
package com.samt.otp.data

import androidx.annotation.StringRes
import com.samt.otp.R

/** Apps whose notifications may carry OTP codes. The user can switch each one off. */
object MonitoredApps {
    data class App(val packageName: String, @StringRes val label: Int)

    val all: List<App> = listOf(
        App("com.whatsapp", R.string.app_whatsapp),
        App("com.whatsapp.w4b", R.string.app_whatsapp_business),
        App("org.telegram.messenger", R.string.app_telegram),
        App("com.google.android.gm", R.string.app_gmail),
        App("com.microsoft.office.outlook", R.string.app_outlook),
        App("com.google.android.apps.messaging", R.string.app_google_messages),
        App("com.samsung.android.messaging", R.string.app_samsung_messages)
    )

    val defaultPackages: Set<String> = all.map { it.packageName }.toSet()
}
