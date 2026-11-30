// SPDX-License-Identifier: Apache-2.0
package com.samt.otp.system

/**
 * Detects notifications whose content Android 15+ hid from us ("Sensitive notification
 * content hidden"). Pure Kotlin so it can be unit-tested.
 */
object RedactionDetector {
    private val phrases = listOf(
        "sensitive notification content hidden",
        "notification content hidden",
        "content hidden",
        "محتوى الإشعار الحساس",
        "المحتوى الحساس",
        "تم إخفاء محتوى"
    )

    /**
     * @param bodyText the text, big text and last message joined (title excluded).
     * @param isMessage whether the notification category is "msg".
     */
    fun isRedacted(bodyText: String, isMessage: Boolean): Boolean {
        val lower = bodyText.lowercase().trim()
        if (phrases.any { lower.contains(it) }) return true
        // A chat notification with a title but no body at all is also treated as hidden.
        return isMessage && lower.isEmpty()
    }
}
