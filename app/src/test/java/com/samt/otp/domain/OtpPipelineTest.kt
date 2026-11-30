// SPDX-License-Identifier: Apache-2.0
package com.samt.otp.domain

import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class OtpPipelineTest {

    private class FakeSink(private val windowMillis: Long = 120_000) : CodeSink {
        val delivered = mutableListOf<Pair<String, CodeSource>>()
        private var last: Pair<String, Long>? = null

        override suspend fun isDuplicate(code: String, nowMillis: Long): Boolean {
            val l = last ?: return false
            return l.first == code && nowMillis - l.second < windowMillis
        }

        override suspend fun deliver(code: String, source: CodeSource, nowMillis: Long) {
            delivered += code to source
            last = code to nowMillis
        }
    }

    @Test
    fun `same code from two sources is copied once`() = runBlocking {
        var now = 1_000L
        val sink = FakeSink()
        val logs = mutableListOf<String>()
        val pipeline = OtpPipeline(DefaultOtpExtractor(), sink, { logs += it }, { now })

        val first = pipeline.process("Your code is 482913", CodeSource.SMS)
        now += 3_000
        val second = pipeline.process("WhatsApp: your code is 482913", CodeSource.NOTIFICATION)

        assertEquals(PipelineResult.Copied("482913"), first)
        assertEquals(PipelineResult.Duplicate, second)
        assertEquals(1, sink.delivered.size)
    }

    @Test
    fun `same code after the window is copied again`() = runBlocking {
        var now = 0L
        val sink = FakeSink()
        val pipeline = OtpPipeline(DefaultOtpExtractor(), sink, {}, { now })
        pipeline.process("Your code is 1234", CodeSource.SMS)
        now += 121_000
        assertTrue(pipeline.process("Your code is 1234", CodeSource.SMS) is PipelineResult.Copied)
    }

    @Test
    fun `logs never contain the code`() = runBlocking {
        val logs = mutableListOf<String>()
        val pipeline = OtpPipeline(DefaultOtpExtractor(), FakeSink(), { logs += it })
        pipeline.process("Your code is 482913", CodeSource.SMS)
        assertTrue(logs.isNotEmpty())
        assertFalse(logs.any { it.contains("482913") })
    }

    @Test
    fun `text without a code does nothing`() = runBlocking {
        val sink = FakeSink()
        val pipeline = OtpPipeline(DefaultOtpExtractor(), sink, {})
        assertEquals(PipelineResult.NoCode, pipeline.process("Hello there", CodeSource.SMS))
        assertTrue(sink.delivered.isEmpty())
    }
}
