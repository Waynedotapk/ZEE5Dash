// Copyright (c) 2026 ZEE5Dash Contributors (derived from zyfzsi/NinebotDash, GPL-3.0-only)
// SPDX-License-Identifier: GPL-3.0-only

package com.zyfzsi.ninebotdash.core.weather

import com.zyfzsi.ninebotdash.core.telemetry.WeatherReading
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL
import java.util.Locale
import kotlin.math.abs

/**
 * Zero-key live weather fetcher backed by Open-Meteo (`api.open-meteo.com`).
 *
 * - Refreshes silently at most once every 20 minutes (or on >8 km move) when online.
 * - Retains the last valid weather reading for 2 hours so brief offline hotspot rides
 *   still display fresh ambient weather & temperature.
 * - Gracefully degrades to [WeatherReading] (`weatherKind = KIND_OFFLINE`) with zero errors
 *   when offline or unreachable, letting weather themes seamlessly fall back to 24h celestial mode.
 */
class KeylessLiveWeatherService(
    private val wallClockMs: () -> Long = { System.currentTimeMillis() },
    private val fetchJson: (Double, Double) -> String? = ::defaultHttpFetch
) {
    private val lock = Any()
    private var cachedReading: WeatherReading = WeatherReading()
    private var cachedAtMs: Long = 0L
    private var lastAttemptMs: Long = 0L
    private var lastLat: Double = Double.NaN
    private var lastLon: Double = Double.NaN

    companion object {
        private const val REFRESH_INTERVAL_MS = 20L * 60_000L
        private const val RETRY_BACKOFF_MS = 3L * 60_000L
        private const val CACHE_TTL_MS = 2L * 60L * 60_000L

        fun parseOpenMeteoCurrent(json: String): WeatherReading? {
            val currentIdx = json.indexOf("\"current\"")
            if (currentIdx < 0) return null
            val sub = json.substring(currentIdx)
            val tempRegex = Regex("\"temperature_2m\"\\s*:\\s*(-?\\d+(?:\\.\\d+)?)")
            val codeRegex = Regex("\"weather_code\"\\s*:\\s*(\\d+)")
            val code = codeRegex.find(sub)?.groupValues?.getOrNull(1)?.toIntOrNull() ?: return null
            val temp = tempRegex.find(sub)?.groupValues?.getOrNull(1)?.toDoubleOrNull()
            return WeatherReading.fromWmoCode(code, temp)
        }

        private fun defaultHttpFetch(lat: Double, lon: Double): String? {
            val urlStr = String.format(
                Locale.US,
                "https://api.open-meteo.com/v1/forecast?latitude=%.4f&longitude=%.4f&current=temperature_2m,weather_code&timezone=auto",
                lat,
                lon
            )
            var conn: HttpURLConnection? = null
            return try {
                conn = (URL(urlStr).openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 4000
                    readTimeout = 4000
                    setRequestProperty("Accept", "application/json")
                    setRequestProperty("User-Agent", "ZEE5Dash/1.8")
                }
                if (conn.responseCode !in 200..299) return null
                BufferedReader(InputStreamReader(conn.inputStream, Charsets.UTF_8)).use { it.readText() }
            } catch (_: Throwable) {
                null
            } finally {
                conn?.disconnect()
            }
        }
    }

    /** Restores persisted cache on startup if still within the 2-hour TTL. */
    fun seedFromPersisted(weatherKind: Int, conditionText: String, tempC: Double?, savedAtMs: Long) {
        val now = wallClockMs()
        if (weatherKind == WeatherReading.KIND_OFFLINE || savedAtMs <= 0L || (now - savedAtMs) > CACHE_TTL_MS) return
        synchronized(lock) {
            cachedReading = WeatherReading(
                conditionText = conditionText,
                temperatureC = tempC,
                weatherKind = weatherKind
            )
            cachedAtMs = savedAtMs
        }
    }

    fun currentOrOffline(): WeatherReading {
        val now = wallClockMs()
        synchronized(lock) {
            if (cachedReading.weatherKind == WeatherReading.KIND_OFFLINE) return WeatherReading()
            if (cachedAtMs <= 0L || (now - cachedAtMs) > CACHE_TTL_MS) return WeatherReading()
            return cachedReading
        }
    }

    fun needsRefresh(lat: Double, lon: Double): Boolean {
        if (!lat.isFinite() || !lon.isFinite() || (abs(lat) < 0.01 && abs(lon) < 0.01)) return false
        val now = wallClockMs()
        synchronized(lock) {
            if (lastAttemptMs > 0L && (now - lastAttemptMs) < RETRY_BACKOFF_MS) return false
            val movedFar = !lastLat.isFinite() || !lastLon.isFinite() ||
                abs(lat - lastLat) > 0.08 || abs(lon - lastLon) > 0.08
            if (movedFar) return true
            if (cachedAtMs <= 0L) return true
            return (now - cachedAtMs) >= REFRESH_INTERVAL_MS
        }
    }

    fun markAttempt(lat: Double, lon: Double) {
        val now = wallClockMs()
        synchronized(lock) {
            lastAttemptMs = now
            lastLat = lat
            lastLon = lon
        }
    }

    /** Executes the blocking HTTP fetch; returns the fresh [WeatherReading] on success or null on failure. */
    fun refreshBlocking(lat: Double, lon: Double): WeatherReading? {
        val body = fetchJson(lat, lon) ?: return null
        val parsed = parseOpenMeteoCurrent(body) ?: return null
        val now = wallClockMs()
        synchronized(lock) {
            cachedReading = parsed
            cachedAtMs = now
            lastLat = lat
            lastLon = lon
        }
        return parsed
    }
}
