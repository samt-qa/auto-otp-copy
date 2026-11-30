// SPDX-License-Identifier: Apache-2.0
package com.samt.otp.data

import com.samt.otp.domain.CodeSink
import com.samt.otp.domain.CodeSource
import com.samt.otp.system.ClearClipboardScheduler
import com.samt.otp.system.CopyFeedback

/** Android side effects of a detected code: clipboard, memory, auto-clear and feedback. */
class AndroidCodeSink(
    private val clipboard: ClipboardWriter,
    private val lastCodeStore: LastCodeStore,
    private val settings: SettingsRepository,
    private val clearScheduler: ClearClipboardScheduler,
    private val feedback: CopyFeedback
) : CodeSink {

    override suspend fun isDuplicate(code: String, nowMillis: Long): Boolean =
        lastCodeStore.isRecent(code, nowMillis, LastCodeStore.DEDUPE_WINDOW_MILLIS)

    override suspend fun deliver(code: String, source: CodeSource, nowMillis: Long) {
        clipboard.copy(code)
        lastCodeStore.save(code, source, nowMillis)
        val s = settings.current()
        if (s.clearDelay == ClearDelay.OFF) {
            clearScheduler.cancel()
        } else {
            clearScheduler.schedule(code, s.clearDelay.seconds.toLong())
        }
        feedback.onCopied(showNotification = s.confirmNotification, vibrate = s.vibrate)
    }
}
