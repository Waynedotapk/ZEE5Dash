// Copyright (c) 2026 Fancy (zyfzsi) <https://github.com/zyfzsi/NinebotDash>
// SPDX-License-Identifier: GPL-3.0-only
// Licensed under the GNU General Public License v3.0 with additional terms under Section 7 (see NOTICE).

package com.zyfzsi.ninebotdash.ui

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

/**
 * ZEEHODash B1 Obsidian-Titanium Minimalist design tokens.
 *
 * 95% achromatic matte obsidian + titanium silver surfaces with porcelain-white primary controls,
 * one disciplined ZEEHO hairline accent (#FF5A1F), and semantic status colors only.
 */
object DashColors {
    // Surfaces
    val BgObsidian = Color(0xFF07080A)
    val BgTopAmbient = Color(0xFF14161B)
    val CardSurface = Color(0xFF111318)
    val CardSurfaceHigh = Color(0xFF1A1D24)
    val CardBorder = Color(0x14FFFFFF)
    val CardTopHighlight = Color(0x1CFFFFFF)
    val Separator = Color(0x10FFFFFF)

    // Monochrome primary + disciplined accents
    val Cyan = Color(0xFFF5F6F8)          // Porcelain titanium white (primary interactive accent)
    val CyanMuted = Color(0x16FFFFFF)     // Translucent titanium pill background
    val AccentHairline = Color(0xFFFF5A1F) // Disciplined ZEEHO orange spark (active tab indicator)
    val Blue = Color(0xFF9EA6B4)          // Desaturated titanium silver-slate
    val Green = Color(0xFF34D399)         // Semantic connected indicator
    val Amber = Color(0xFFFBBF24)         // Semantic connecting / warning
    val Red = Color(0xFFEF4444)           // Semantic stop / error
    val Purple = Color(0xFFC4B5FD)        // Muted lavender (demo / nitro only)

    // Text
    val TextPrimary = Color(0xFFF5F6F8)
    val TextSecondary = Color(0xFF8B929E)
    val TextTertiary = Color(0xFF5A616E)

    /** Foreground used on top of a filled porcelain-white [Cyan] surface. */
    val OnCyan = Color(0xFF090A0C)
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

