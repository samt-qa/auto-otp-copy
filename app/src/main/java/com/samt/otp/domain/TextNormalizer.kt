// SPDX-License-Identifier: Apache-2.0
package com.samt.otp.domain

import java.text.Normalizer

/**
 * Turns raw message text into a predictable form before OTP extraction.
 * Pure Kotlin/JVM: no Android dependencies.
 */
object TextNormalizer {
    private val bidiControls = Regex("[\\u061C\\u200E\\u200F\\u202A-\\u202E\\u2066-\\u2069\\uFEFF]")
    private val whitespace = Regex("\\s+")

    fun normalize(input: String): String {
        // NFKC folds full-width digits and punctuation (for example "１２３" and "：") into ASCII.
        val folded = Normalizer.normalize(input, Normalizer.Form.NFKC)
        val sb = StringBuilder(folded.length)
        for (ch in folded) {
            sb.append(
                when (ch) {
                    // Arabic-Indic digits
                    in '٠'..'٩' -> '0' + (ch - '٠')

                    // Extended (Persian) digits
                    in '۰'..'۹' -> '0' + (ch - '۰')

                    // Arabic decimal separator
                    '٫' -> '.'

                    // Arabic thousands separator
                    '٬' -> ','

                    else -> ch
                }
            )
        }
        return sb.toString()
            .replace(bidiControls, "")
            .replace(whitespace, " ")
            .trim()
    }
}
