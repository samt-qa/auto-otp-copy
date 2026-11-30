// SPDX-License-Identifier: Apache-2.0
package com.samt.otp.sources

import android.app.Notification
import android.os.Build
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import androidx.core.app.NotificationCompat
import com.samt.otp.OtpCopyApp
import com.samt.otp.data.Settings
import com.samt.otp.domain.CodeSource
import com.samt.otp.system.RedactionDetector
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/**
 * Reads new notifications from allow-listed apps (WhatsApp, Telegram, email, RCS chats).
 * Settings are cached from a Flow so the binder thread never blocks on disk.
 */
class OtpNotificationListener : NotificationListenerService() {

    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    @Volatile
    private var cachedSettings: Settings? = null

    private val container get() = (application as OtpCopyApp).container

    override fun onCreate() {
        super.onCreate()
        scope.launch { container.settings.settings.collect { cachedSettings = it } }
    }

    override fun onDestroy() {
        scope.cancel()
        super.onDestroy()
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        if (sbn == null || sbn.packageName == packageName) return
        val notification = sbn.notification ?: return
        val flags = notification.flags
        if (flags and Notification.FLAG_GROUP_SUMMARY != 0 || flags and Notification.FLAG_ONGOING_EVENT != 0) return

        val content = NotificationContent.from(notification)
        val pkg = sbn.packageName

        scope.launch {
            val s = cachedSettings ?: container.settings.settings.first()
            if (!s.notificationsEnabled || pkg !in s.allowedPackages) return@launch

            val isMessage = notification.category == Notification.CATEGORY_MESSAGE
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.VANILLA_ICE_CREAM &&
                content.title.isNotBlank() &&
                RedactionDetector.isRedacted(content.body, isMessage)
            ) {
                container.logger.log("Notification content redacted by system, source=NOTIFICATION")
                container.settings.markRedacted(System.currentTimeMillis())
                return@launch
            }
            container.pipeline.process(content.joined, CodeSource.NOTIFICATION)
        }
    }
}

/** Text pulled from a notification: title, text, big text and the last MessagingStyle message. */
data class NotificationContent(val title: String, val body: String) {
    val joined: String get() = listOf(title, body).filter { it.isNotBlank() }.joinToString("\n")

    companion object {
        fun from(notification: Notification): NotificationContent {
            val extras = notification.extras
            val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty()
            val text = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString().orEmpty()
            val bigText = extras.getCharSequence(Notification.EXTRA_BIG_TEXT)?.toString().orEmpty()
            val lastMessage = runCatching {
                NotificationCompat.MessagingStyle.extractMessagingStyleFromNotification(notification)
                    ?.messages?.lastOrNull()?.text?.toString()
            }.getOrNull().orEmpty()

            val parts = linkedSetOf<String>()
            // Big text usually contains the short text; avoid analysing the same words twice.
            if (bigText.isNotBlank()) {
                parts += bigText
            } else if (text.isNotBlank()) {
                parts += text
            }
            if (lastMessage.isNotBlank() && parts.none { it.contains(lastMessage) }) parts += lastMessage
            return NotificationContent(title, parts.joinToString("\n"))
        }
    }
}
