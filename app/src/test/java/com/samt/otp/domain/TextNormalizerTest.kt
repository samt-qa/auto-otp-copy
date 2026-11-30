// SPDX-License-Identifier: Apache-2.0
package com.samt.otp.domain

import org.junit.Assert.assertEquals
import org.junit.Test

class TextNormalizerTest {

    @Test
    fun `arabic-indic and persian digits become ascii`() {
        assertEquals("0123456789", TextNormalizer.normalize("٠١٢٣٤٥٦٧٨٩"))
        assertEquals("0123456789", TextNormalizer.normalize("۰۱۲۳۴۵۶۷۸۹"))
    }

    @Test
    fun `bidi marks are removed`() {
        assertEquals("a1b", TextNormalizer.normalize("‎a‫1‬⁦b⁩‏"))
    }

    @Test
    fun `whitespace is collapsed and trimmed`() {
        assertEquals("a b c", TextNormalizer.normalize("  a\n\n b\t c  "))
    }

    @Test
    fun `full-width characters are folded`() {
        assertEquals("123:", TextNormalizer.normalize("１２３："))
    }

    @Test
    fun `arabic decimal separator becomes a dot`() {
        assertEquals("250.00", TextNormalizer.normalize("٢٥٠٫٠٠"))
    }
}
