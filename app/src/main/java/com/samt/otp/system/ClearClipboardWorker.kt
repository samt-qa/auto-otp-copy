// SPDX-License-Identifier: Apache-2.0
package com.samt.otp.system

import android.content.Context
import androidx.work.CoroutineWorker
import androidx.work.ExistingWorkPolicy
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import androidx.work.WorkerParameters
import androidx.work.workDataOf
import com.samt.otp.OtpCopyApp
import java.security.MessageDigest
import java.util.concurrent.TimeUnit

/**
 * Clears the clipboard after the user-chosen delay.
 *
 * Android 10+ hides the clipboard from apps that are not in the foreground, so in the
 * background we cannot tell whether the user copied something else in the meantime. When the
 * clip is visible (app in the foreground) we only clear it if it is still our code. Only a hash
 * of the code is stored in WorkManager, never the code itself.
 */
class ClearClipboardWorker(context: Context, params: WorkerParameters) : CoroutineWorker(context, params) {

    override suspend fun doWork(): Result {
        val container = (applicationContext as OtpCopyApp).container
        val expectedHash = inputData.getString(KEY_HASH) ?: return Result.success()
        val visible = container.clipboardWriter.readIfVisible()
        if (visible != null && sha256(visible) != expectedHash) {
            container.logger.log("Clipboard changed by user, not clearing")
            return Result.success()
        }
        container.clipboardWriter.clear()
        container.logger.log("Clipboard cleared")
        return Result.success()
    }

    companion object {
        const val KEY_HASH = "code_hash"
        const val UNIQUE_NAME = "clear_clipboard"

        fun sha256(value: String): String =
            MessageDigest.getInstance("SHA-256").digest(value.toByteArray()).joinToString("") { "%02x".format(it) }
    }
}

class ClearClipboardScheduler(context: Context) {
    private val workManager = WorkManager.getInstance(context.applicationContext)

    fun schedule(code: String, delaySeconds: Long) {
        val request = OneTimeWorkRequestBuilder<ClearClipboardWorker>()
            .setInitialDelay(delaySeconds, TimeUnit.SECONDS)
            .setInputData(workDataOf(ClearClipboardWorker.KEY_HASH to ClearClipboardWorker.sha256(code)))
            .build()
        workManager.enqueueUniqueWork(ClearClipboardWorker.UNIQUE_NAME, ExistingWorkPolicy.REPLACE, request)
    }

    fun cancel() {
        workManager.cancelUniqueWork(ClearClipboardWorker.UNIQUE_NAME)
    }
}
