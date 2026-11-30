// SPDX-License-Identifier: Apache-2.0
package com.samt.otp.domain

import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** Where a code came from. The label is safe to log; the code never is. */
enum class CodeSource(val label: String) { SMS("SMS"), NOTIFICATION("NOTIFICATION"), TEST("TEST") }

sealed interface PipelineResult {
    data class Copied(val code: String) : PipelineResult
    data object Duplicate : PipelineResult
    data object NoCode : PipelineResult
}

/** Side effects the pipeline needs, implemented in the Android layer. */
interface CodeSink {
    suspend fun isDuplicate(code: String, nowMillis: Long): Boolean
    suspend fun deliver(code: String, source: CodeSource, nowMillis: Long)
}

fun interface SafeLogger {
    fun log(message: String)
}

/**
 * The only path that copies a code: extract → dedupe → copy and notify.
 * Called by the SMS receiver, the notification listener and the in-app test button.
 */
class OtpPipeline(
    private val extractor: OtpExtractor,
    private val sink: CodeSink,
    private val logger: SafeLogger,
    private val clock: () -> Long = System::currentTimeMillis
) {
    // SMS and notification for the same code can arrive at the same moment.
    private val mutex = Mutex()

    suspend fun process(text: String, source: CodeSource): PipelineResult {
        val match = extractor.extract(text, source.label) ?: return PipelineResult.NoCode
        // Never log the code itself.
        logger.log("OTP detected, len=${match.code.length}, source=${source.label}, score=${match.confidence}")
        return mutex.withLock {
            val now = clock()
            if (sink.isDuplicate(match.code, now)) {
                logger.log("OTP duplicate ignored, source=${source.label}")
                PipelineResult.Duplicate
            } else {
                sink.deliver(match.code, source, now)
                PipelineResult.Copied(match.code)
            }
        }
    }

    /** "Copy again" from the home screen: a code the user already saw, no extraction needed. */
    suspend fun recopy(code: String, source: CodeSource) = mutex.withLock {
        sink.deliver(code, source, clock())
    }
}
