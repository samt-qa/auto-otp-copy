// SPDX-License-Identifier: Apache-2.0
package com.samt.otp.data

import android.content.ClipData
import android.content.ClipDescription
import android.content.ClipboardManager
import android.content.Context
import android.os.Build
import android.os.PersistableBundle
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Writes codes to the clipboard. Writing is allowed from the background; reading is not,
 * and this app never reads the clipboard content.
 */
class ClipboardWriter(context: Context) {
    // Created on the main thread (AppContainer) because some OEM builds need a Looper here.
    private val clipboard = context.getSystemService(ClipboardManager::class.java)

    suspend fun copy(code: String) = withContext(Dispatchers.Main) {
        val clip = ClipData.newPlainText(CLIP_LABEL, code).apply {
            description.extras = PersistableBundle().apply {
                // Hides the preview in the system clipboard UI (honoured on API 33+).
                putBoolean(EXTRA_IS_SENSITIVE, true)
            }
        }
        clipboard.setPrimaryClip(clip)
    }

    fun clear() {
        clipboard.clearPrimaryClip()
    }

    /**
     * Returns the current clip text if this app is allowed to see it (only while it is in the
     * foreground), or null when Android hides it.
     */
    fun readIfVisible(): String? = runCatching {
        clipboard.primaryClip?.takeIf { it.itemCount > 0 }?.getItemAt(0)?.text?.toString()
    }.getOrNull()

    companion object {
        const val CLIP_LABEL = "OTP"

        private val EXTRA_IS_SENSITIVE =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                ClipDescription.EXTRA_IS_SENSITIVE
            } else {
                "android.content.extra.IS_SENSITIVE"
            }
    }
}
