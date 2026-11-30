// SPDX-License-Identifier: Apache-2.0
package com.samt.otp

import android.app.Application
import com.samt.otp.di.AppContainer

class OtpCopyApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        container.feedback.createChannel()
    }
}
