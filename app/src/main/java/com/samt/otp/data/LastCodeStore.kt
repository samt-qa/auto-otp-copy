// SPDX-License-Identifier: Apache-2.0
package com.samt.otp.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.samt.otp.domain.CodeSource
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

data class LastCode(val code: String, val source: CodeSource, val atMillis: Long)

private val Context.lastCodeStore: DataStore<Preferences> by preferencesDataStore(name = "last_code")

/**
 * Remembers only the most recent code: for de-duplication (120 s) and for the home screen
 * (shown for 10 minutes). There is no history. Kept in memory and in DataStore so a code that
 * arrives by SMS and then by notification is still de-duplicated if the process restarts.
 */
class LastCodeStore(context: Context) {
    private val store = context.applicationContext.lastCodeStore

    @Volatile
    private var memory: LastCode? = null

    private object Keys {
        val code = stringPreferencesKey("code")
        val source = stringPreferencesKey("source")
        val at = longPreferencesKey("at")
    }

    val lastCode: Flow<LastCode?> = store.data.map { p ->
        val code = p[Keys.code] ?: return@map null
        val source = p[Keys.source]?.let { runCatching { CodeSource.valueOf(it) }.getOrNull() } ?: CodeSource.SMS
        LastCode(code, source, p[Keys.at] ?: 0L)
    }

    suspend fun isRecent(code: String, nowMillis: Long, windowMillis: Long): Boolean {
        val last = memory ?: lastCode.first()
        return last != null && last.code == code && nowMillis - last.atMillis in 0 until windowMillis
    }

    suspend fun save(code: String, source: CodeSource, atMillis: Long) {
        memory = LastCode(code, source, atMillis)
        store.edit {
            it[Keys.code] = code
            it[Keys.source] = source.name
            it[Keys.at] = atMillis
        }
    }

    /** Drops a code older than the display window so it does not linger on disk. */
    suspend fun purgeIfOlderThan(nowMillis: Long, maxAgeMillis: Long) {
        val last = lastCode.first() ?: return
        if (nowMillis - last.atMillis >= maxAgeMillis) {
            memory = null
            store.edit { it.clear() }
        }
    }

    companion object {
        const val DEDUPE_WINDOW_MILLIS = 120_000L
        const val DISPLAY_WINDOW_MILLIS = 10 * 60_000L
    }
}
