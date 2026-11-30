// SPDX-License-Identifier: Apache-2.0
package com.samt.otp.domain

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class OtpExtractorTest {

    private val extractor = DefaultOtpExtractor()

    private fun code(text: String): String? = extractor.extract(text, "TEST")?.code

    /** Table of (message, expected code or null). Every row must pass. */
    private val cases: List<Pair<String, String?>> = listOf(
        // Mandatory cases from the spec (§3).
        "رمز التحقق الخاص بك هو 482913. لا تشاركه مع أحد" to "482913",
        "Your WhatsApp code: 123-456" to "123456",
        "G-738201 is your Google verification code." to "738201",
        "رمز التحقق: ٤٨٢٩١٣" to "482913",
        "تم خصم 250.00 ر.ق من بطاقتك ****4321. رمز العملية 7781" to "7781",
        "OTP for your transaction of QAR 1500 is 990011. Valid for 5 min" to "990011",
        "اتصل بنا على 44556677" to null,
        "موعدك يوم 12/05 الساعة 10:30" to null,
        "Your order #558812 has shipped" to null,
        // English formats.
        "Your verification code is 1234" to "1234",
        "Use 5678 to verify your account" to "5678",
        "Telegram login code: 77889. Do not give this code to anyone" to "77889",
        "Your one-time passcode: 12345678" to "12345678",
        "123 456 is your Instagram code" to "123456",
        "Your Microsoft security code is 4821" to "4821",
        "2FA code 135-790" to "135790",
        "Your login code is 908172\n\nSent at 10:45" to "908172",
        "Your code: AB12CD" to "AB12CD",
        // Arabic formats and digit systems.
        "كود التفعيل الخاص بك 6543" to "6543",
        "رمز الدخول ۴۵۶۷۸۹" to "456789",
        "رمز التحقق: ‏482913‎" to "482913",
        "رقم سري لمرة واحدة 4590" to "4590",
        "رمز التحقق للعملية رقم المرجع 445566 هو 1290" to "1290",
        // Full-width digits and colon (NFKC).
        "Your code is １２３４５６" to "123456",
        "Your code：654321" to "654321",
        // Banking noise: amounts, masked cards, accounts, phones, references.
        "OTP 334455 for purchase of USD 120.50 at AMAZON. Card xxxx9876" to "334455",
        "Your balance is QAR 2500. Use code 8899 to login" to "8899",
        "Your code is 4455. For help call 55123456" to "4455",
        "Verification code 2468, ref 99887766" to "2468",
        "Account 12345678 credited with QAR 500. Use OTP 112233" to "112233",
        "Your Amazon OTP is 1234. Do not share it. Order 445566778" to "1234",
        // No code expected.
        "" to null,
        "Hello, your appointment is on 2026-11-29 at 10:30" to null,
        "Your PIN reset was successful" to null,
        "The code is valid for 10 minutes" to null,
        "Shopping list: 4 apples and 1200 grams of rice" to null,
        "تم إيداع 5000 ريال في حسابك" to null
    )

    @Test
    fun `table of real-world messages`() {
        assertTrue("spec requires at least 30 cases", cases.size >= 30)
        val failures = cases.mapNotNull { (text, expected) ->
            val actual = code(text)
            if (actual != expected) "\"$text\" → expected=$expected actual=$actual" else null
        }
        assertTrue("Failures:\n" + failures.joinToString("\n"), failures.isEmpty())
    }

    @Test
    fun `amount and masked card are never returned`() {
        val text = "تم خصم 250.00 ر.ق من بطاقتك ****4321. رمز العملية 7781"
        assertEquals("7781", code(text))
    }

    @Test
    fun `no keyword means no copy`() {
        assertNull(code("482913"))
        assertNull(code("Meet me at gate 4521"))
    }

    @Test
    fun `confidence reaches the threshold and source label is kept`() {
        val match = extractor.extract("Your code is 482913", "SMS")!!
        assertTrue(match.confidence >= DefaultOtpExtractor.MIN_SCORE)
        assertEquals("SMS", match.source)
    }
}
