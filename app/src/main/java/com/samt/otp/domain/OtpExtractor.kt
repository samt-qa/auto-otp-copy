// SPDX-License-Identifier: Apache-2.0
package com.samt.otp.domain

data class OtpMatch(val code: String, val confidence: Int, val source: String)

interface OtpExtractor {
    fun extract(text: String, sourceLabel: String): OtpMatch?
}

/**
 * Keyword-gated, score-based OTP extractor. See docs/OTP_Copy_Spec.md §3.
 *
 * A text with no OTP keyword never yields a code. Each candidate gets a score from keyword
 * proximity and length; amounts, phone numbers, dates, masked cards and references are
 * penalised out. The best candidate wins if it reaches [MIN_SCORE].
 */
class DefaultOtpExtractor : OtpExtractor {

    override fun extract(text: String, sourceLabel: String): OtpMatch? {
        val normalized = TextNormalizer.normalize(text)
        if (normalized.isEmpty()) return null

        val keywords = findKeywords(normalized)
        if (keywords.isEmpty()) return null

        val candidates = findNumericCandidates(normalized) + findAlphanumericCandidates(normalized, keywords)
        var best: Candidate? = null
        var bestScore = Int.MIN_VALUE
        for (c in candidates) {
            val s = score(normalized, c, keywords)
            // Strictly greater: on a tie the earlier candidate wins.
            if (s > bestScore) {
                best = c
                bestScore = s
            }
        }
        if (best == null || bestScore < MIN_SCORE) return null
        return OtpMatch(code = best.code, confidence = bestScore, source = sourceLabel)
    }

    private data class Span(val start: Int, val end: Int)

    private data class Candidate(val code: String, val start: Int, val end: Int, val alphanumeric: Boolean = false)

    private fun findKeywords(text: String): List<Span> {
        val spans = mutableListOf<Span>()
        latinKeywords.findAll(text).forEach { spans += Span(it.range.first, it.range.last + 1) }
        for (kw in arabicKeywords) {
            var idx = text.indexOf(kw)
            while (idx >= 0) {
                spans += Span(idx, idx + kw.length)
                idx = text.indexOf(kw, idx + kw.length)
            }
        }
        return spans
    }

    private fun findNumericCandidates(text: String): List<Candidate> {
        val result = mutableListOf<Candidate>()
        val grouped = mutableListOf<IntRange>()
        groupedDigits.findAll(text).forEach { m ->
            val code = m.groupValues[1] + m.groupValues[2]
            if (code.length in 6..8) {
                result += Candidate(code, m.range.first, m.range.last + 1)
                grouped += m.range
            }
        }
        plainDigits.findAll(text).forEach { m ->
            if (grouped.none { m.range.first in it }) {
                result += Candidate(m.value, m.range.first, m.range.last + 1)
            }
        }
        return result
    }

    /** Alphanumeric codes are accepted only right after a keyword, e.g. "code: AB12CD". */
    private fun findAlphanumericCandidates(text: String, keywords: List<Span>): List<Candidate> = keywords.mapNotNull { kw ->
        val m = afterKeyword.matchAt(text, kw.end) ?: return@mapNotNull null
        val token = m.groups[1] ?: return@mapNotNull null
        val value = token.value
        if (value.any { it.isDigit() } && value.any { it.isLetter() }) {
            Candidate(value, token.range.first, token.range.last + 1, alphanumeric = true)
        } else {
            null
        }
    }

    private fun score(text: String, c: Candidate, keywords: List<Span>): Int {
        var score = 0

        val gap = keywords.minOf { kw ->
            when {
                kw.end <= c.start -> c.start - kw.end
                c.end <= kw.start -> kw.start - c.end
                else -> Int.MAX_VALUE // keyword overlaps the candidate itself
            }
        }
        score += when {
            gap <= NEAR_GAP -> 50
            gap <= FAR_GAP -> 30
            else -> 0
        }
        // "code: 1234" (keyword before) is a stronger signal than a number before the keyword.
        if (keywords.any { it.end <= c.start && c.start - it.end <= NEAR_GAP }) score += 5

        score += when (c.code.length) {
            6 -> 15
            4, 8 -> 5
            else -> 3
        }
        if (c.alphanumeric) score += 5

        if (isExcluded(text, c)) score -= 100
        return score
    }

    private fun isExcluded(text: String, c: Candidate): Boolean {
        val before = text.substring(maxOf(0, c.start - CONTEXT), c.start)
        val after = text.substring(c.end, minOf(text.length, c.end + CONTEXT))
        val beforeLower = before.lowercase()
        val afterLower = after.lowercase()

        // Money: currency right next to the number, or a decimal part around it.
        if (currencyBefore.containsMatchIn(beforeLower) || currencyAfter.containsMatchIn(afterLower)) return true
        if (decimalAfter.containsMatchIn(after) || decimalBefore.containsMatchIn(before)) return true

        // Phone numbers. Qatar mobiles start with 3/5/6/7 and landlines with 4.
        if (before.endsWith("+") || c.code.startsWith("00")) return true
        if (c.code.length == 8 && c.code.first() in "34567" && callWords.containsMatchIn(text.lowercase())) return true

        // Dates and times: 12/05, 10:30, 2026-11-29.
        if (dateAfter.containsMatchIn(after) || dateBefore.containsMatchIn(before)) return true

        // Masked card numbers: ****1234, xxxx1234.
        if (maskedBefore.containsMatchIn(before)) return true

        // Reference / order numbers.
        if (referenceBefore.containsMatchIn(beforeLower)) return true

        return false
    }

    companion object {
        const val MIN_SCORE = 40
        private const val NEAR_GAP = 40
        private const val FAR_GAP = 80
        private const val CONTEXT = 24

        private val latinKeywords = Regex(
            "(?<![\\p{L}])(security code|login code|verification code|one[- ]time|passcode|verification|verify|codes?|otp|pin|2fa)(?![\\p{L}])",
            RegexOption.IGNORE_CASE
        )

        // Arabic words take prefixes (ال، ب، و، ل), so they are matched as substrings.
        private val arabicKeywords = listOf(
            "رمز",
            "كود",
            "التحقق",
            "تحقق",
            "كلمة المرور لمرة واحدة",
            "رقم سري",
            "الرقم السري",
            "للتفعيل",
            "تفعيل"
        )

        private val groupedDigits = Regex("(?<![A-Za-z\\d])(\\d{3,4})[- ](\\d{3,4})(?![A-Za-z\\d])")
        private val plainDigits = Regex("(?<![A-Za-z\\d])\\d{4,8}(?![A-Za-z\\d])")
        private val afterKeyword = Regex(
            "\\s*(?:is|هو)?\\s*[:\\-]?\\s*([A-Za-z0-9]{4,8})(?![A-Za-z0-9])",
            RegexOption.IGNORE_CASE
        )

        private const val CURRENCY = "qar|ر\\.?\\s?ق|ريال|sar|usd|aed|eur|kwd|bhd|omr|درهم|دينار|\\$"
        private val currencyBefore = Regex("(?:$CURRENCY)\\s*$")
        private val currencyAfter = Regex("^\\s*(?:$CURRENCY)")
        private val decimalAfter = Regex("^[.,]\\d")
        private val decimalBefore = Regex("\\d[.,]$")
        private val callWords = Regex("اتصل|call|هاتف|phone|tel")
        private val dateAfter = Regex("^[/:.\\-]\\d")
        private val dateBefore = Regex("\\d[/:.\\-]$")
        private val maskedBefore = Regex("[*xX•]{2,}\\s?$")
        private val referenceBefore = Regex(
            "(?:ref(?:erence)?|مرجع|المرجع|رقم العملية|order|طلب|الطلب|invoice|فاتورة|#)\\s*(?:no\\.?|number|رقم)?\\s*[:#]?\\s*$"
        )
    }
}
