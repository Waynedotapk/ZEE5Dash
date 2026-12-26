// Copyright (c) 2026 ZEE5Dash Contributors (derived from zyfzsi/NinebotDash, GPL-3.0-only)
// SPDX-License-Identifier: GPL-3.0-only

package com.zyfzsi.ninebotdash.storage

import android.content.Context
import com.zyfzsi.ninebotdash.core.telemetry.ZeehoRideRecord
import com.zyfzsi.ninebotdash.core.telemetry.ZeehoRideRecordCodec
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File
import java.io.FileOutputStream
import java.util.concurrent.ExecutorService
import java.util.concurrent.Executors

/**
 * Append-only local JSONL repository for all archived ZEE5Dash rides (`filesDir/ride_history.jsonl`).
 *
 * Writes run on a dedicated single-thread background executor; corrupted trailing lines are
 * silently skipped on read so power loss can never break previous ride history.
 */
class RideHistoryRepository(
    private val historyFile: File,
    private val ioExecutor: ExecutorService = Executors.newSingleThreadExecutor { r ->
        Thread(r, "ZEE5Dash-RideHistoryIO").apply { isDaemon = true }
    }
) {
    constructor(context: Context) : this(File(context.applicationContext.filesDir, FILE_NAME))

    companion object {
        const val FILE_NAME = "ride_history.jsonl"
    }

    private val lock = Any()
    private val _records = MutableStateFlow<List<ZeehoRideRecord>>(emptyList())
    val records: StateFlow<List<ZeehoRideRecord>> = _records.asStateFlow()

    init {
        ioExecutor.execute {
            val loaded = loadFromDisk()
            synchronized(lock) {
                if (_records.value.isEmpty() && loaded.isNotEmpty()) {
                    _records.value = loaded
                }
            }
        }
    }

    fun append(record: ZeehoRideRecord) {
        synchronized(lock) {
            val current = _records.value
            if (current.any { it.id == record.id }) return
            _records.value = listOf(record) + current
        }
        ioExecutor.execute {
            runCatching {
                historyFile.parentFile?.mkdirs()
                val line = ZeehoRideRecordCodec.encode(record) + "\n"
                FileOutputStream(historyFile, true).use { fos ->
                    fos.write(line.toByteArray(Charsets.UTF_8))
                    fos.flush()
                }
            }
        }
    }

    fun delete(id: Long) {
        val updated: List<ZeehoRideRecord>
        synchronized(lock) {
            updated = _records.value.filterNot { it.id == id }
            _records.value = updated
        }
        rewriteAsync(updated)
    }

    fun clearAll() {
        synchronized(lock) {
            _records.value = emptyList()
        }
        ioExecutor.execute {
            runCatching {
                if (historyFile.exists()) historyFile.delete()
            }
        }
    }

    /** Synchronous helper intended for deterministic JVM unit tests. */
    internal fun reloadSync(): List<ZeehoRideRecord> {
        val loaded = loadFromDisk()
        synchronized(lock) {
            _records.value = loaded
        }
        return loaded
    }

    private fun rewriteAsync(listNewestFirst: List<ZeehoRideRecord>) {
        ioExecutor.execute {
            runCatching {
                historyFile.parentFile?.mkdirs()
                val tmp = File(historyFile.parentFile, "$FILE_NAME.tmp")
                FileOutputStream(tmp, false).use { fos ->
                    for (r in listNewestFirst.asReversed()) {
                        fos.write((ZeehoRideRecordCodec.encode(r) + "\n").toByteArray(Charsets.UTF_8))
                    }
                    fos.flush()
                }
                if (historyFile.exists()) historyFile.delete()
                tmp.renameTo(historyFile)
            }
        }
    }

    private fun loadFromDisk(): List<ZeehoRideRecord> {
        if (!historyFile.isFile) return emptyList()
        return runCatching {
            val parsed = ArrayList<ZeehoRideRecord>()
            historyFile.bufferedReader(Charsets.UTF_8).useLines { seq ->
                seq.forEach { line ->
                    if (line.isNotBlank()) {
                        ZeehoRideRecordCodec.decodeOrNull(line)?.let { parsed.add(it) }
                    }
                }
            }
            parsed.sortedByDescending { it.endedAtEpochMs }
        }.getOrDefault(emptyList())
    }
}
