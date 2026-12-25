// Copyright (c) 2026 AE5iDash Contributors (derived from zyfzsi/NinebotDash, GPL-3.0-only)
// Created on 2026-12-24 for AE5iDash (unofficial ZEEHO AE5i derivative, GPL-3.0-only).
// SPDX-License-Identifier: GPL-3.0-only

package com.zyfzsi.ninebotdash

import com.zyfzsi.ninebotdash.stream.ZeehoHotspotAutoConnector
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class ZeehoHotspotAutoConnectorTest {

    @Test
    fun normalizeSsidStripsQuotesAndUnknownPlaceholder() {
        assertEquals("ZEEHO-AE5i88", ZeehoHotspotAutoConnector.normalizeSsid("\"ZEEHO-AE5i88\""))
        assertEquals("ZEEHO-123456", ZeehoHotspotAutoConnector.normalizeSsid("  ZEEHO-123456  "))
        assertEquals("", ZeehoHotspotAutoConnector.normalizeSsid("<unknown ssid>"))
        assertEquals("", ZeehoHotspotAutoConnector.normalizeSsid("\"<unknown ssid>\""))
        assertEquals("", ZeehoHotspotAutoConnector.normalizeSsid(null))
    }

    @Test
    fun looksLikeZeehoSsidMatchesZeehoAndRejectsUnrelated() {
        assertTrue(ZeehoHotspotAutoConnector.looksLikeZeehoSsid("\"ZEEHO-1A2B3C\""))
        assertTrue(ZeehoHotspotAutoConnector.looksLikeZeehoSsid("AE5i-Pro-Dash"))
        assertTrue(ZeehoHotspotAutoConnector.looksLikeZeehoSsid("CFMOTO-MotoPlay"))
        assertFalse(ZeehoHotspotAutoConnector.looksLikeZeehoSsid("HomeWiFi_5G"))
        assertFalse(ZeehoHotspotAutoConnector.looksLikeZeehoSsid("<unknown ssid>"))
    }

    @Test
    fun parseZeehoQrPayloadExtractsMacSsidAndPassword() {
        val sample = "https://zeeho.example/cast?v=1&action=9&modelId=AE5I&ssid=ZEEHO-AE5I99&pwd=12345678&mac=aa-bb-cc-dd-ee-ff&sn=SN1234"
        val parsed = ZeehoHotspotAutoConnector.parseZeehoQrPayload(sample)
        assertEquals("AE5I", parsed?.modelId)
        assertEquals("ZEEHO-AE5I99", parsed?.ssid)
        assertEquals("12345678", parsed?.password)
        assertEquals("AA:BB:CC:DD:EE:FF", parsed?.p2pMac)
        assertEquals("SN1234", parsed?.serial)
    }

    @Test
    fun shouldMatchPassiveWifiRejectsUnknownSsidAndMismatchedSavedSsid() {
        // Unknown/masked SSID on an arbitrary 192.168.0.x router must never match.
        assertFalse(ZeehoHotspotAutoConnector.shouldMatchPassiveWifi("", null))
        assertFalse(ZeehoHotspotAutoConnector.shouldMatchPassiveWifi("", ""))
        assertFalse(ZeehoHotspotAutoConnector.shouldMatchPassiveWifi("", "<unknown ssid>"))
        assertFalse(ZeehoHotspotAutoConnector.shouldMatchPassiveWifi("ZEEHO-20315a", "<unknown ssid>"))
        // Configured savedSsid matches only that exact SSID (case-insensitive), not another bike.
        assertTrue(ZeehoHotspotAutoConnector.shouldMatchPassiveWifi("ZEEHO-20315a", "\"zeeho-20315A\""))
        assertFalse(ZeehoHotspotAutoConnector.shouldMatchPassiveWifi("ZEEHO-20315a", "ZEEHO-999999"))
        // Without savedSsid, only explicit ZEEHO/AE5/CFMOTO/MotoPlay prefixes match.
        assertTrue(ZeehoHotspotAutoConnector.shouldMatchPassiveWifi("", "ZEEHO-20315a"))
        assertFalse(ZeehoHotspotAutoConnector.shouldMatchPassiveWifi("", "HomeRouter_5G"))
    }
}
