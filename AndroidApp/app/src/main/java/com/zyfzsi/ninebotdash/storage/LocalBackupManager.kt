// Copyright (c) 2026 ZEE5Dash Contributors (derived from zyfzsi/NinebotDash, GPL-3.0-only)
// SPDX-License-Identifier: GPL-3.0-only

package com.zyfzsi.ninebotdash.storage

import android.content.Context
import android.content.SharedPreferences
import com.zyfzsi.ninebotdash.core.telemetry.ZeehoRideRecord
import com.zyfzsi.ninebotdash.core.telemetry.ZeehoRideRecordCodec
import org.json.JSONArray
import org.json.JSONObject

/**
 * Self-contained JSON backup & restore for ZEE5Dash local settings, learned range curves,
 * starred themes, custom powertrain redlines, backup hotspot credentials, P2P pairing,
 * and archived ride history.
 */
object LocalBackupManager {

    const val FORMAT_TAG = "zee5dash_backup_v1"
    const val SCHEMA_VERSION = 1

    private val PREFS_STORE_NAMES = listOf(
        "ninebotdash_prefs",
        "ninebotdash_p2p"
    )

    data class RestoreSummary(
        val restoredPrefEntries: Int,
        val mergedRideRecords: Int,
        val totalRideRecords: Int
    )

    fun exportJson(
        context: Context,
        rideRecords: List<ZeehoRideRecord>,
        appVersion: String
    ): String {
        val root = JSONObject()
        root.put("format", FORMAT_TAG)
        root.put("schemaVersion", SCHEMA_VERSION)
        root.put("exportedAtEpochMs", System.currentTimeMillis())
        root.put("appVersion", appVersion)

        val prefsRoot = JSONObject()
        val appCtx = context.applicationContext
        for (storeName in PREFS_STORE_NAMES) {
            val sp = appCtx.getSharedPreferences(storeName, Context.MODE_PRIVATE)
            prefsRoot.put(storeName, serializePrefs(sp))
        }
        root.put("prefs", prefsRoot)

        val ridesArray = JSONArray()
        for (rec in rideRecords) {
            ridesArray.put(ZeehoRideRecordCodec.encode(rec))
        }
        root.put("rideHistory", ridesArray)
        return root.toString(2)
    }

    fun importJson(
        context: Context,
        jsonText: String,
        rideHistory: RideHistoryRepository
    ): Result<RestoreSummary> = runCatching {
        val root = JSONObject(jsonText)
        val format = root.optString("format", "")
        require(format == FORMAT_TAG) { "文件格式不受支持（非 ZEE5Dash 备份文件）" }

        var restoredEntries = 0
        val prefsRoot = root.optJSONObject("prefs")
        val appCtx = context.applicationContext
        if (prefsRoot != null) {
            for (storeName in PREFS_STORE_NAMES) {
                val storeObj = prefsRoot.optJSONObject(storeName) ?: continue
                val sp = appCtx.getSharedPreferences(storeName, Context.MODE_PRIVATE)
                restoredEntries += deserializePrefs(sp, storeObj)
            }
        }

        val parsedRides = ArrayList<ZeehoRideRecord>()
        val ridesArray = root.optJSONArray("rideHistory")
        if (ridesArray != null) {
            for (i in 0 until ridesArray.length()) {
                val line = ridesArray.optString(i, "")
                if (line.isNotBlank()) {
                    ZeehoRideRecordCodec.decodeOrNull(line)?.let { parsedRides.add(it) }
                }
            }
        }
        val mergedCount = rideHistory.mergeRecords(parsedRides)
        val totalCount = rideHistory.records.value.size
        RestoreSummary(
            restoredPrefEntries = restoredEntries,
            mergedRideRecords = mergedCount,
            totalRideRecords = totalCount
        )
    }

    private fun serializePrefs(sp: SharedPreferences): JSONObject {
        val obj = JSONObject()
        for ((k, v) in sp.all) {
            if (v == null) continue
            val entry = JSONObject()
            when (v) {
                is String -> {
                    entry.put("t", "s")
                    entry.put("v", v)
                }
                is Int -> {
                    entry.put("t", "i")
                    entry.put("v", v)
                }
                is Long -> {
                    entry.put("t", "l")
                    entry.put("v", v)
                }
                is Float -> {
                    entry.put("t", "f")
                    entry.put("v", v.toDouble())
                }
                is Boolean -> {
                    entry.put("t", "b")
                    entry.put("v", v)
                }
                is Set<*> -> {
                    val arr = JSONArray()
                    v.filterIsInstance<String>().forEach { arr.put(it) }
                    entry.put("t", "ss")
                    entry.put("v", arr)
                }
                else -> continue
            }
            obj.put(k, entry)
        }
        return obj
    }

    private fun deserializePrefs(sp: SharedPreferences, obj: JSONObject): Int {
        val editor = sp.edit()
        var count = 0
        val keys = obj.keys()
        while (keys.hasNext()) {
            val k = keys.next()
            val entry = obj.optJSONObject(k) ?: continue
            when (entry.optString("t")) {
                "s" -> {
                    editor.putString(k, entry.optString("v", ""))
                    count++
                }
                "i" -> {
                    editor.putInt(k, entry.optInt("v", 0))
                    count++
                }
                "l" -> {
                    editor.putLong(k, entry.optLong("v", 0L))
                    count++
                }
                "f" -> {
                    editor.putFloat(k, entry.optDouble("v", 0.0).toFloat())
                    count++
                }
                "b" -> {
                    editor.putBoolean(k, entry.optBoolean("v", false))
                    count++
                }
                "ss" -> {
                    val arr = entry.optJSONArray("v")
                    val set = LinkedHashSet<String>()
                    if (arr != null) {
                        for (i in 0 until arr.length()) {
                            arr.optString(i, null)?.let { set.add(it) }
                        }
                    }
                    editor.putStringSet(k, set)
                    count++
                }
            }
        }
        editor.commit()
        return count
    }
}
