// SPDX-License-Identifier: Apache-2.0
package com.samt.otp.di

import android.content.Context
import android.util.Log
import com.samt.otp.data.AndroidCodeSink
import com.samt.otp.data.ClipboardWriter
import com.samt.otp.data.LastCodeStore
import com.samt.otp.data.SettingsRepository
import com.samt.otp.domain.DefaultOtpExtractor
import com.samt.otp.domain.OtpPipeline
import com.samt.otp.domain.SafeLogger
import com.samt.otp.system.ClearClipboardScheduler
import com.samt.otp.system.CopyFeedback
import com.samt.otp.system.PermissionChecker
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

/** Manual dependency injection. Built once in [com.samt.otp.OtpCopyApp.onCreate] on the main thread. */
class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    /** Logs events only. Callers must never pass a code. */
    val logger = SafeLogger { Log.i(TAG, it) }

    val settings = SettingsRepository(appContext)
    val lastCodeStore = LastCodeStore(appContext)
    val clipboardWriter = ClipboardWriter(appContext)
    val permissionChecker = PermissionChecker(appContext)
    val feedback = CopyFeedback(appContext)
    private val clearScheduler = ClearClipboardScheduler(appContext)

    val pipeline = OtpPipeline(
        extractor = DefaultOtpExtractor(),
        sink = AndroidCodeSink(clipboardWriter, lastCodeStore, settings, clearScheduler, feedback),
        logger = logger
    )

    companion object {
        private const val TAG = "OtpCopy"
    }
}
