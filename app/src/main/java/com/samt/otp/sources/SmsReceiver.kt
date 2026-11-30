// SPDX-License-Identifier: Apache-2.0
package com.samt.otp.sources

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.provider.Telephony
import com.samt.otp.OtpCopyApp
import com.samt.otp.domain.CodeSource
import kotlinx.coroutines.launch

/**
 * Manifest-declared SMS_RECEIVED receiver. Works with any default SMS app and wakes the
 * process even when the app is closed. Multipart messages are joined per sender first.
 */
class SmsReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Telephony.Sms.Intents.SMS_RECEIVED_ACTION) return
        val container = (context.applicationContext as OtpCopyApp).container

        val messages = runCatching { Telephony.Sms.Intents.getMessagesFromIntent(intent) }.getOrNull()
        if (messages.isNullOrEmpty()) return
        val bodies = messages
            .filterNotNull()
            .groupBy { it.displayOriginatingAddress.orEmpty() }
            .values
            .map { parts -> parts.joinToString(separator = "") { it.displayMessageBody.orEmpty() } }
            .filter { it.isNotBlank() }
        if (bodies.isEmpty()) return

        val pending = goAsync()
        container.applicationScope.launch {
            try {
                if (container.settings.current().smsEnabled) {
                    bodies.forEach { container.pipeline.process(it, CodeSource.SMS) }
                }
            } finally {
                pending.finish()
            }
        }
    }
}
