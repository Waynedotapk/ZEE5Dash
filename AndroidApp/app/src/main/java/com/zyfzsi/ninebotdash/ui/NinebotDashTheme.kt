// Copyright (c) 2026 ZEE5Dash Contributors (derived from zyfzsi/NinebotDash, GPL-3.0-only)
// SPDX-License-Identifier: GPL-3.0-only

package com.zyfzsi.ninebotdash.ui

import android.graphics.Bitmap
import android.graphics.Color as AndroidColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import kotlin.math.max
import kotlin.math.min

/**
 * ZEE5Dash Liquid Glass Obsidian design tokens + dynamic theme-reactive ambient color extraction.
 */
object DashColors {
    // Deep OLED obsidian base + translucent glass layers
    val BgObsidian = Color(0xFF05060A)
    val BgTopAmbient = Color(0xFF10131C)
    val CardSurface = Color(0xFF10131B)
    val CardSurfaceHigh = Color(0xFF191D28)
    val CardBorder = Color(0x20FFFFFF)
    val CardTopHighlight = Color(0x36FFFFFF)
    val Separator = Color(0x14FFFFFF)

    // Liquid Glass translucent gradient stops
    val GlassFillTop = Color(0x1AFFFFFF)
    val GlassFillBottom = Color(0x09FFFFFF)
    val GlassBorderTop = Color(0x38FFFFFF)
    val GlassBorderMid = Color(0x16FFFFFF)
    val GlassBorderBottom = Color(0x0CFFFFFF)
    val GlassPillFill = Color(0x18FFFFFF)
    val GlassPillBorder = Color(0x2BFFFFFF)

    // Monochrome primary + semantic status accents
    val Cyan = Color(0xFFF5F7FB)           // Porcelain titanium white (primary interactive accent)
    val CyanMuted = Color(0x18FFFFFF)      // Translucent glass pill background
    val AccentHairline = Color(0xFFFF5A1F) // Disciplined ZEEHO orange spark
    val Blue = Color(0xFF9EA6B4)           // Desaturated titanium silver-slate
    val Green = Color(0xFF34D399)          // Semantic connected indicator
    val Amber = Color(0xFFFBBF24)          // Semantic connecting / warning
    val Red = Color(0xFFEF4444)            // Semantic stop / error
    val Purple = Color(0xFFC4B5FD)         // Muted lavender (demo / nitro / twilight)

    // Text
    val TextPrimary = Color(0xFFF6F8FC)
    val TextSecondary = Color(0xFF959DAA)
    val TextTertiary = Color(0xFF5F6878)

    /** Foreground used on top of a filled porcelain-white [Cyan] surface. */
    val OnCyan = Color(0xFF07080C)
}

/** Dual-tone ambient glow extracted for the active or inspected dashboard theme. */
data class ThemeAmbientPalette(
    val primaryGlow: Color,
    val secondaryGlow: Color,
    val accentHighlight: Color
)

/**
 * Resolves a curated dual-color ambient glow for all 39 bundled ZEE5Dash themes,
 * and falls back to live pixel-dominant sampling on [previewBitmap] for external hot themes.
 */
fun resolveThemeAmbientPalette(
    themeId: String,
    previewBitmap: Bitmap? = null
): ThemeAmbientPalette {
    val slug = themeId.substringAfterLast('.').lowercase()
    val curated: ThemeAmbientPalette? = when (slug) {
        "solar_eclipse" -> ThemeAmbientPalette(Color(0xFFFF652A), Color(0xFF38BDF8), Color(0xFFFF8A52))
        "outrun" -> ThemeAmbientPalette(Color(0xFFA855F7), Color(0xFFFF4D8D), Color(0xFF38E8FF))
        "aero_weather" -> ThemeAmbientPalette(Color(0xFF38BDF8), Color(0xFFA855F7), Color(0xFF7DD3FC))
        "material_weather" -> ThemeAmbientPalette(Color(0xFF818CF8), Color(0xFFF472B6), Color(0xFFBAC3FF))
        "nocturne" -> ThemeAmbientPalette(Color(0xFF38BDF8), Color(0xFFFF4D8D), Color(0xFF38E8FF))
        "noir" -> ThemeAmbientPalette(Color(0xFFF59E0B), Color(0xFF475569), Color(0xFFFBBF24))
        "ferro" -> ThemeAmbientPalette(Color(0xFFC084FC), Color(0xFF22D3EE), Color(0xFFD8B4FE))
        "telemetry" -> ThemeAmbientPalette(Color(0xFF22D3EE), Color(0xFF34D399), Color(0xFF38E8FF))
        "tide" -> ThemeAmbientPalette(Color(0xFF0EA5E9), Color(0xFFF97316), Color(0xFF38BDF8))
        "topo" -> ThemeAmbientPalette(Color(0xFF14B8A6), Color(0xFFFB7185), Color(0xFF5EEAD4))
        "gulf_gt40", "livery" -> ThemeAmbientPalette(Color(0xFF38BDF8), Color(0xFFFF7A1A), Color(0xFF7DD3FC))
        "martini_917" -> ThemeAmbientPalette(Color(0xFF2563EB), Color(0xFFEF4444), Color(0xFF60A5FA))
        "jps_lotus72" -> ThemeAmbientPalette(Color(0xFFEAB308), Color(0xFF78350F), Color(0xFFFDE047))
        "alitalia_stratos" -> ThemeAmbientPalette(Color(0xFF16A34A), Color(0xFFEF4444), Color(0xFF4ADE80))
        "marlboro_mp4" -> ThemeAmbientPalette(Color(0xFFEF4444), Color(0xFFF97316), Color(0xFFFCA5A5))
        "veilside_rx7" -> ThemeAmbientPalette(Color(0xFFFF6A13), Color(0xFFDC2626), Color(0xFFFFB56B))
        "bayside_r34" -> ThemeAmbientPalette(Color(0xFF2563EB), Color(0xFF38BDF8), Color(0xFF60A5FA))
        "rally_555" -> ThemeAmbientPalette(Color(0xFF1D4ED8), Color(0xFFFACC15), Color(0xFF60A5FA))
        "night_rotor" -> ThemeAmbientPalette(Color(0xFF22D3EE), Color(0xFF34D399), Color(0xFF67E8F9))
        "lfa_zeeho_sport" -> ThemeAmbientPalette(Color(0xFFFF5A1F), Color(0xFF38BDF8), Color(0xFFFF7849))
        "lfa_cluster" -> ThemeAmbientPalette(Color(0xFF60A5FA), Color(0xFFF97316), Color(0xFF93C5FD))
        "zeeho_lyric" -> ThemeAmbientPalette(Color(0xFF38BDF8), Color(0xFFA855F7), Color(0xFF7DD3FC))
        "vanta" -> ThemeAmbientPalette(Color(0xFF94A3B8), Color(0xFF38BDF8), Color(0xFFCBD5E1))
        "axiom" -> ThemeAmbientPalette(Color(0xFF38BDF8), Color(0xFF6366F1), Color(0xFF7DD3FC))
        "ronin" -> ThemeAmbientPalette(Color(0xFFEF4444), Color(0xFF991B1B), Color(0xFFF87171))
        "spectra" -> ThemeAmbientPalette(Color(0xFFEC4899), Color(0xFF38BDF8), Color(0xFFF472B6))
        "monolith" -> ThemeAmbientPalette(Color(0xFF64748B), Color(0xFF94A3B8), Color(0xFFE2E8F0))
        "gt" -> ThemeAmbientPalette(Color(0xFFEF4444), Color(0xFFF59E0B), Color(0xFFFCA5A5))
        "muscle" -> ThemeAmbientPalette(Color(0xFFDC2626), Color(0xFFF97316), Color(0xFFF87171))
        "rocket" -> ThemeAmbientPalette(Color(0xFF38BDF8), Color(0xFFF43F5E), Color(0xFF7DD3FC))
        "walnut" -> ThemeAmbientPalette(Color(0xFFD97706), Color(0xFF78350F), Color(0xFFFBBF24))
        "mini" -> ThemeAmbientPalette(Color(0xFF10B981), Color(0xFFF59E0B), Color(0xFF6EE7B7))
        "rallye" -> ThemeAmbientPalette(Color(0xFFFACC15), Color(0xFF2563EB), Color(0xFFFDE047))
        "transit" -> ThemeAmbientPalette(Color(0xFF34D399), Color(0xFF0EA5E9), Color(0xFF6EE7B7))
        "asphalt" -> ThemeAmbientPalette(Color(0xFFF59E0B), Color(0xFF475569), Color(0xFFFBBF24))
        "op" -> ThemeAmbientPalette(Color(0xFF38BDF8), Color(0xFFA855F7), Color(0xFF7DD3FC))
        "grid" -> ThemeAmbientPalette(Color(0xFFFF5A1F), Color(0xFF64748B), Color(0xFFFF8A5B))
        "comic" -> ThemeAmbientPalette(Color(0xFFFACC15), Color(0xFFEF4444), Color(0xFFFDE047))
        else -> null
    }
    if (curated != null) return curated

    // Dynamic dominant color fallback for user-imported external hot themes
    val sampled = previewBitmap?.let { sampleDominantVividColor(it) }
    if (sampled != null) {
        return ThemeAmbientPalette(
            primaryGlow = sampled,
            secondaryGlow = sampled.copy(alpha = 0.7f),
            accentHighlight = sampled
        )
    }
    return ThemeAmbientPalette(
        primaryGlow = Color(0xFF38BDF8),
        secondaryGlow = Color(0xFF6366F1),
        accentHighlight = Color(0xFF7DD3FC)
    )
}

private fun sampleDominantVividColor(bitmap: Bitmap): Color? {
    if (bitmap.isRecycled || bitmap.width < 8 || bitmap.height < 8) return null
    return runCatching {
        val cols = 12
        val rows = 6
        var bestScore = -1f
        var bestColor = 0
        val hsv = FloatArray(3)
        for (ry in 0 until rows) {
            val y = ((ry + 0.5f) / rows * bitmap.height).toInt().coerceIn(0, bitmap.height - 1)
            for (cx in 0 until cols) {
                val x = ((cx + 0.5f) / cols * bitmap.width).toInt().coerceIn(0, bitmap.width - 1)
                val px = bitmap.getPixel(x, y)
                AndroidColor.colorToHSV(px, hsv)
                val sat = hsv[1]
                val v = hsv[2]
                if (v < 0.22f || sat < 0.25f) continue
                val score = sat * 1.4f + v * 0.8f
                if (score > bestScore) {
                    bestScore = score
                    hsv[1] = min(0.88f, max(0.55f, sat))
                    hsv[2] = min(0.95f, max(0.75f, v))
                    bestColor = AndroidColor.HSVToColor(hsv)
                }
            }
        }
        if (bestScore > 0f) Color(bestColor) else null
    }.getOrNull()
}

private val DarkScheme = darkColorScheme(
    primary = DashColors.Cyan,
    onPrimary = DashColors.OnCyan,
    primaryContainer = DashColors.CyanMuted,
    onPrimaryContainer = DashColors.Cyan,
    secondary = DashColors.Blue,
    background = DashColors.BgObsidian,
    surface = DashColors.CardSurface,
    surfaceVariant = DashColors.CardSurfaceHigh,
    surfaceContainer = DashColors.CardSurface,
    surfaceContainerHigh = DashColors.CardSurfaceHigh,
    surfaceContainerLow = DashColors.BgObsidian,
    onBackground = DashColors.TextPrimary,
    onSurface = DashColors.TextPrimary,
    onSurfaceVariant = DashColors.TextSecondary,
    outline = Color(0x33FFFFFF),
    outlineVariant = DashColors.CardBorder,
    error = DashColors.Red
)

@Composable
fun NinebotDashTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = DarkScheme,
        content = content
    )
}
