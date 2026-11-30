// SPDX-License-Identifier: Apache-2.0
package com.samt.otp.system

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class RedactionDetectorTest {

    @Test
    fun `system placeholder is detected`() {
        assertTrue(RedactionDetector.isRedacted("Sensitive notification content hidden", isMessage = true))
        assertTrue(RedactionDetector.isRedacted("تم إخفاء محتوى الإشعار الحساس", isMessage = false))
    }

    @Test
    fun `empty chat body is treated as hidden`() {
        assertTrue(RedactionDetector.isRedacted("", isMessage = true))
        assertFalse(RedactionDetector.isRedacted("", isMessage = false))
    }

    @Test
    fun `normal text is not redacted`() {
        assertFalse(RedactionDetector.isRedacted("Your code is 123456", isMessage = true))
    }
}
