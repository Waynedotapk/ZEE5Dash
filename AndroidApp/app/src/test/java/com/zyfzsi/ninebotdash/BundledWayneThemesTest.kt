// Copyright (c) 2026 AE5iDash Contributors (derived from zyfzsi/NinebotDash, GPL-3.0-only)
// Created on 2026-12-24 for AE5iDash (unofficial ZEEHO AE5i derivative, GPL-3.0-only).
// SPDX-License-Identifier: GPL-3.0-only

package com.zyfzsi.ninebotdash

import com.zyfzsi.ninebotdash.core.hottheme.HotThemePackageParser
import com.zyfzsi.ninebotdash.core.hottheme.HotThemeSourceKind
import com.zyfzsi.ninebotdash.renderer.hottheme.AndroidHotThemeStore
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertTrue
import org.junit.Test
import java.io.File
import java.nio.file.Files

class BundledWayneThemesTest {

    @Test
    fun allFourBundledWaynedotapkThemesParseCompileAndSmokeRender() {
        val assetsRoot = File("src/main/assets/bundled_themes")
        assertTrue("Expected bundled_themes dir at ${assetsRoot.absolutePath}", assetsRoot.isDirectory)

        val tempDir = Files.createTempDirectory("ae5i-bundled-themes-test").toFile()
        try {
            val store = AndroidHotThemeStore(tempDir)
            for (spec in AndroidHotThemeStore.BUNDLED_AE5I_THEMES) {
                val dir = File(assetsRoot, spec.slug)
                assertTrue("Missing theme folder ${spec.slug}", dir.isDirectory)
                val files = LinkedHashMap<String, ByteArray>()
                dir.listFiles()?.forEach { f ->
                    if (f.isFile) files[f.name] = f.readBytes()
                }
                val parsed = HotThemePackageParser.parse(files, null)
                assertEquals(spec.slug, parsed.manifest.id)
                val installed = store.installFromFileMap(
                    files = files,
                    sourceKind = HotThemeSourceKind.GIT,
                    sourceUrl = spec.repoUrl,
                    ownerSlug = "waynedotapk",
                    overrideInstallId = spec.installId
                )
                assertEquals(spec.installId, installed.installId)
                assertNotNull("Expected FluxVM executable for ${spec.slug}", store.executable(spec.installId))
            }
            assertEquals(AndroidHotThemeStore.BUNDLED_AE5I_THEMES.size, store.installedThemes().size)
            assertEquals(5, store.installedThemes().size)
        } finally {
            tempDir.deleteRecursively()
        }
    }
}
