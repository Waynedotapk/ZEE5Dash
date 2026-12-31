// Copyright (c) 2026 ZEE5Dash Contributors (derived from zyfzsi/NinebotDash, GPL-3.0-only)
// SPDX-License-Identifier: GPL-3.0-only

package com.zyfzsi.ninebotdash.ui

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color as AndroidColor
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import com.zyfzsi.ninebotdash.core.telemetry.TelemetrySnapshot
import com.zyfzsi.ninebotdash.core.telemetry.ZeehoRideCommentTone
import com.zyfzsi.ninebotdash.core.telemetry.ZeehoRideGrade
import com.zyfzsi.ninebotdash.core.telemetry.ZeehoRideGradeAccent
import com.zyfzsi.ninebotdash.core.telemetry.ZeehoRideRecord
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.math.max

/**
 * Renders a high-resolution (1080px wide) obsidian-neon ride report poster PNG
 * suitable for saving to the system photo gallery or sharing to rider groups.
 */
object RideReportCardRenderer {

    fun renderPosterBitmap(
        record: ZeehoRideRecord,
        grade: ZeehoRideGrade,
        quoteIndex: Int,
        packSpecLabel: String
    ): Bitmap {
        val quote = grade.quoteAt(quoteIndex)
        val w = 1080
        val hasDynamics = record.hardAccelCount > 0 || record.hardBrakeCount > 0 || record.peakAccelG != null
        val h = if (hasDynamics) 1540 else 1390
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bmp)

        val accentInt = when (grade.accent) {
            ZeehoRideGradeAccent.CYAN -> AndroidColor.parseColor("#22D3FF")
            ZeehoRideGradeAccent.PURPLE -> AndroidColor.parseColor("#C084FC")
            ZeehoRideGradeAccent.GREEN -> AndroidColor.parseColor("#2EF284")
            ZeehoRideGradeAccent.SLATE -> AndroidColor.parseColor("#94A3B8")
        }
        val secondaryInt = when (grade.accent) {
            ZeehoRideGradeAccent.CYAN -> AndroidColor.parseColor("#7C3AED")
            ZeehoRideGradeAccent.PURPLE -> AndroidColor.parseColor("#FF4D8D")
            ZeehoRideGradeAccent.GREEN -> AndroidColor.parseColor("#22D3FF")
            ZeehoRideGradeAccent.SLATE -> AndroidColor.parseColor("#475569")
        }
        val amberInt = AndroidColor.parseColor("#FFBE24")
        val greenInt = AndroidColor.parseColor("#2EF284")
        val redInt = AndroidColor.parseColor("#FF5263")
        val textPrimary = AndroidColor.parseColor("#F5F8FC")
        val textSecondary = AndroidColor.parseColor("#9AA6B8")
        val textTertiary = AndroidColor.parseColor("#64748B")

        // 1. Background obsidian gradient + subtle atmospheric neon glow
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, w.toFloat(), h.toFloat(),
                intArrayOf(
                    AndroidColor.parseColor("#0B101C"),
                    AndroidColor.parseColor("#070A11"),
                    AndroidColor.parseColor("#0A0D16")
                ),
                floatArrayOf(0f, 0.55f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, w.toFloat(), h.toFloat(), bgPaint)

        val topGlow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                w * 0.82f, 140f, 620f,
                intArrayOf(withAlpha(accentInt, 72), withAlpha(secondaryInt, 24), AndroidColor.TRANSPARENT),
                floatArrayOf(0f, 0.48f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, w.toFloat(), 760f, topGlow)

        val botGlow = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                w * 0.16f, h - 180f, 540f,
                intArrayOf(withAlpha(secondaryInt, 42), AndroidColor.TRANSPARENT),
                floatArrayOf(0f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, h - 680f, w.toFloat(), h.toFloat(), botGlow)

        // Subtle tech grid lines at top
        val gridPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.argb(14, 255, 255, 255)
            strokeWidth = 1.5f
        }
        for (gx in 64..w step 72) {
            canvas.drawLine(gx.toFloat(), 0f, gx.toFloat(), 440f, gridPaint)
        }
        for (gy in 56..420 step 72) {
            canvas.drawLine(0f, gy.toFloat(), w.toFloat(), gy.toFloat(), gridPaint)
        }

        // Outer metallic frame
        val framePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 2.5f
            color = withAlpha(accentInt, 75)
        }
        canvas.drawRoundRect(RectF(28f, 28f, w - 28f, h - 28f), 40f, 40f, framePaint)

        val pad = 64f
        val innerW = w - pad * 2f

        // 2. Top Brand Strip
        val brandPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accentInt
            textSize = 30f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            letterSpacing = 0.08f
        }
        canvas.drawText("ZEE5Dash  ·  ZEEHO AE5i", pad, 108f, brandPaint)

        val metaRight = buildString {
            val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
            if (record.endedAtEpochMs > 0L) append(sdf.format(Date(record.endedAtEpochMs)))
            if (packSpecLabel.isNotBlank()) {
                if (isNotEmpty()) append("  ·  ")
                append(packSpecLabel)
            }
        }
        val metaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textSecondary
            textSize = 24f
            typeface = Typeface.MONOSPACE
            textAlign = Paint.Align.RIGHT
        }
        canvas.drawText(metaRight, w - pad, 106f, metaPaint)

        val dividerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.argb(30, 255, 255, 255)
            strokeWidth = 2f
        }
        canvas.drawLine(pad, 136f, w - pad, 136f, dividerPaint)

        // 3. Hero Grade Card
        val heroTop = 172f
        val heroRect = RectF(pad, heroTop, w - pad, heroTop + 318f)
        drawGlassPanel(canvas, heroRect, 30f, AndroidColor.argb(190, 17, 23, 35), withAlpha(accentInt, 115))

        // Left Grade Square
        val badgeRect = RectF(pad + 30f, heroTop + 34f, pad + 218f, heroTop + 222f)
        val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                badgeRect.left, badgeRect.top, badgeRect.right, badgeRect.bottom,
                accentInt, secondaryInt, Shader.TileMode.CLAMP
            )
        }
        canvas.drawRoundRect(badgeRect, 28f, 28f, badgePaint)

        val gradePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.parseColor("#070A10")
            textSize = 86f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText(grade.grade, badgeRect.centerX(), badgeRect.top + 114f, gradePaint)

        val scorePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.argb(225, 7, 10, 16)
            textSize = 32f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("${grade.score} 分", badgeRect.centerX(), badgeRect.bottom - 26f, scorePaint)

        // Right Title + Tag Pill
        val titleX = pad + 252f
        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textPrimary
            textSize = 52f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        canvas.drawText(quote.title, titleX, heroTop + 98f, titlePaint)

        val toneColor = if (quote.tone == ZeehoRideCommentTone.HUMOR) amberInt else accentInt
        val tagText = "${grade.subTag}  ·  ${quote.tone.badgeLabel}"
        val tagPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = toneColor
            textSize = 25f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val tagW = tagPaint.measureText(tagText) + 36f
        val tagRect = RectF(titleX, heroTop + 124f, titleX + tagW, heroTop + 170f)
        drawGlassPanel(canvas, tagRect, 999f, withAlpha(toneColor, 34), withAlpha(toneColor, 110))
        canvas.drawText(tagText, titleX + 18f, heroTop + 156f, tagPaint)

        // Three Sub-Score Bars inside Hero Card
        val barTop = heroTop + 246f
        val barGap = 24f
        val barW = (innerW - 60f - barGap * 2f) / 3f
        drawSubScoreBar(canvas, pad + 30f, barTop, barW, "爆发", grade.perfScore, accentInt, textSecondary)
        drawSubScoreBar(canvas, pad + 30f + barW + barGap, barTop, barW, "控电", grade.effScore, greenInt, textSecondary)
        drawSubScoreBar(canvas, pad + 30f + (barW + barGap) * 2f, barTop, barW, "从容", grade.smoothScore, amberInt, textSecondary)

        // 4. Quote Panel
        val quoteTop = heroRect.bottom + 28f
        val quoteTextPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = AndroidColor.parseColor("#EEF3FA")
            textSize = 34f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        val quoteText = "“${quote.comment}”"
        val textWidth = (innerW - 88f).toInt().coerceAtLeast(200)
        val staticLayout = StaticLayout.Builder.obtain(quoteText, 0, quoteText.length, quoteTextPaint, textWidth)
            .setAlignment(Layout.Alignment.ALIGN_NORMAL)
            .setLineSpacing(12f, 1.0f)
            .setMaxLines(4)
            .build()
        val quoteBoxH = max(142f, staticLayout.height + 64f)
        val quoteRect = RectF(pad, quoteTop, w - pad, quoteTop + quoteBoxH)
        drawGlassPanel(canvas, quoteRect, 24f, AndroidColor.argb(165, 16, 21, 32), AndroidColor.argb(40, 255, 255, 255))

        // Left Accent Bar on Quote Panel
        val barPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = toneColor }
        canvas.drawRoundRect(
            RectF(quoteRect.left + 20f, quoteRect.top + 26f, quoteRect.left + 28f, quoteRect.bottom - 26f),
            4f, 4f, barPaint
        )
        canvas.save()
        canvas.translate(quoteRect.left + 52f, quoteRect.top + (quoteBoxH - staticLayout.height) * 0.5f)
        staticLayout.draw(canvas)
        canvas.restore()

        // 5. Telemetry Grid (2 rows x 3 columns)
        val gridTop = quoteRect.bottom + 32f
        val tileGap = 20f
        val tileW = (innerW - tileGap * 2f) / 3f
        val tileH = 152f

        val rateText = record.rideWhPerKm?.let { String.format(Locale.US, "%.1f", it) } ?: "--"
        val row1 = listOf(
            Triple("本次里程", String.format(Locale.US, "%.1f", record.distanceKm), "km" to accentInt),
            Triple("骑行用时", formatDurationPoster(record.durationSec), "" to textPrimary),
            Triple("平均速度", String.format(Locale.US, "%.1f", record.avgSpeedKmh), "km/h" to textPrimary)
        )
        val row2 = listOf(
            Triple("最高极速", String.format(Locale.US, "%.0f", record.maxSpeedKmh), "km/h" to amberInt),
            Triple("峰值功率", TelemetrySnapshot.formatPower(record.peakPowerWatts, compact = true), "" to amberInt),
            Triple("实测电耗", rateText, "Wh/km" to greenInt)
        )

        row1.forEachIndexed { idx, (label, value, unitColor) ->
            val left = pad + idx * (tileW + tileGap)
            drawMetricTile(canvas, RectF(left, gridTop, left + tileW, gridTop + tileH), label, value, unitColor.first, unitColor.second, textTertiary)
        }
        val row2Top = gridTop + tileH + tileGap
        row2.forEachIndexed { idx, (label, value, unitColor) ->
            val left = pad + idx * (tileW + tileGap)
            drawMetricTile(canvas, RectF(left, row2Top, left + tileW, row2Top + tileH), label, value, unitColor.first, unitColor.second, textTertiary)
        }

        var nextY = row2Top + tileH + tileGap

        // Optional Row 3: Hard accel / Peak G / Hard brake
        if (hasDynamics) {
            val halfW = (innerW - tileGap) / 2f
            val accelVal = if (record.peakAccelG != null) {
                "${record.hardAccelCount} 次 · ${String.format(Locale.US, "%.2fG", record.peakAccelG)}"
            } else {
                "${record.hardAccelCount} 次"
            }
            drawMetricTile(
                canvas,
                RectF(pad, nextY, pad + halfW, nextY + 132f),
                "急加速 / 推背峰值",
                accelVal,
                "",
                AndroidColor.parseColor("#C084FC"),
                textTertiary
            )
            drawMetricTile(
                canvas,
                RectF(pad + halfW + tileGap, nextY, w - pad, nextY + 132f),
                "急刹记录",
                "${record.hardBrakeCount} 次",
                "",
                if (record.hardBrakeCount >= 3) redInt else greenInt,
                textTertiary
            )
            nextY += 132f + tileGap
        }

        // 6. Footer Signature Strip
        val footerY = h - 78f
        canvas.drawLine(pad, footerY - 46f, w - pad, footerY - 46f, dividerPaint)

        val footLeftPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = textSecondary
            textSize = 24f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val reasonNote = if (record.endReason.isNotBlank()) " · ${record.endReason}" else ""
        canvas.drawText("ZEE5Dash 骑行战报$reasonNote", pad, footerY, footLeftPaint)

        val footRightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = withAlpha(accentInt, 210)
            textSize = 23f
            typeface = Typeface.MONOSPACE
            textAlign = Paint.Align.RIGHT
        }
        canvas.drawText("ZEEHO AE5i · OPEN SOURCE", w - pad, footerY, footRightPaint)

        return bmp
    }

    /** Saves the rendered PNG card into the device's Pictures/ZEE5Dash album. */
    fun saveToGallery(context: Context, bitmap: Bitmap, record: ZeehoRideRecord): Result<String> = runCatching {
        val stamp = SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(
            Date(if (record.endedAtEpochMs > 0L) record.endedAtEpochMs else System.currentTimeMillis())
        )
        val fileName = "ZEE5Dash-RideReport-$stamp.png"
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val values = ContentValues().apply {
                put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
                put(MediaStore.Images.Media.MIME_TYPE, "image/png")
                put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/ZEE5Dash")
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }
            val resolver = context.contentResolver
            val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
                ?: error("无法创建相册图片")
            resolver.openOutputStream(uri)?.use { out ->
                if (!bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)) {
                    error("PNG 压缩写入失败")
                }
            } ?: error("无法写入相册输出流")
            values.clear()
            values.put(MediaStore.Images.Media.IS_PENDING, 0)
            resolver.update(uri, values, null, null)
            "Pictures/ZEE5Dash/$fileName"
        } else {
            val dir = File(
                context.getExternalFilesDir(Environment.DIRECTORY_PICTURES) ?: context.cacheDir,
                "ZEE5Dash"
            ).apply { mkdirs() }
            val outFile = File(dir, fileName)
            FileOutputStream(outFile).use { fos ->
                bitmap.compress(Bitmap.CompressFormat.PNG, 100, fos)
            }
            outFile.absolutePath
        }
    }

    /** Writes a temporary PNG inside cacheDir/exports and launches Android's share sheet. */
    fun shareCard(context: Context, bitmap: Bitmap, record: ZeehoRideRecord): Result<Unit> = runCatching {
        val stamp = SimpleDateFormat("yyyyMMdd-HHmmss", Locale.US).format(
            Date(if (record.endedAtEpochMs > 0L) record.endedAtEpochMs else System.currentTimeMillis())
        )
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(dir, "ZEE5Dash-RideReport-$stamp.png")
        FileOutputStream(file).use { fos ->
            if (!bitmap.compress(Bitmap.CompressFormat.PNG, 100, fos)) {
                error("战报图导出失败")
            }
        }
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "image/png"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "ZEE5Dash 骑行战报")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(intent, "分享 ZEE5Dash 骑行战报").apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }

    private fun drawGlassPanel(canvas: Canvas, rect: RectF, radius: Float, fillColor: Int, strokeColor: Int) {
        val fill = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = fillColor }
        val stroke = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            style = Paint.Style.STROKE
            strokeWidth = 2f
            color = strokeColor
        }
        canvas.drawRoundRect(rect, radius, radius, fill)
        canvas.drawRoundRect(rect, radius, radius, stroke)
    }

    private fun drawSubScoreBar(
        canvas: Canvas,
        left: Float,
        top: Float,
        width: Float,
        label: String,
        score: Int,
        accent: Int,
        labelColor: Int
    ) {
        val lp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = labelColor
            textSize = 23f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
        }
        val vp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accent
            textSize = 24f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
            textAlign = Paint.Align.RIGHT
        }
        canvas.drawText(label, left, top + 20f, lp)
        canvas.drawText("$score", left + width, top + 20f, vp)

        val trackRect = RectF(left, top + 34f, left + width, top + 46f)
        val trackPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = AndroidColor.argb(36, 255, 255, 255) }
        canvas.drawRoundRect(trackRect, 6f, 6f, trackPaint)

        val frac = (score.coerceIn(0, 100) / 100f).coerceAtLeast(0.06f)
        val fillRect = RectF(left, top + 34f, left + width * frac, top + 46f)
        val fillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = accent }
        canvas.drawRoundRect(fillRect, 6f, 6f, fillPaint)
    }

    private fun drawMetricTile(
        canvas: Canvas,
        rect: RectF,
        label: String,
        value: String,
        unit: String,
        accent: Int,
        labelColor: Int
    ) {
        drawGlassPanel(canvas, rect, 22f, AndroidColor.argb(185, 14, 19, 30), AndroidColor.argb(34, 255, 255, 255))
        val lp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = labelColor
            textSize = 24f
            typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
        }
        canvas.drawText(label, rect.left + 26f, rect.top + 48f, lp)

        val vp = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = accent
            textSize = if (value.length >= 10) 36f else 44f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }
        canvas.drawText(value, rect.left + 26f, rect.bottom - 34f, vp)

        if (unit.isNotBlank()) {
            val valW = vp.measureText(value)
            val up = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = AndroidColor.parseColor("#8B98AB")
                textSize = 22f
                typeface = Typeface.MONOSPACE
            }
            canvas.drawText(unit, rect.left + 34f + valW, rect.bottom - 36f, up)
        }
    }

    private fun withAlpha(color: Int, alpha: Int): Int =
        AndroidColor.argb(alpha.coerceIn(0, 255), AndroidColor.red(color), AndroidColor.green(color), AndroidColor.blue(color))

    private fun formatDurationPoster(durationSec: Double): String {
        val total = max(0, durationSec.toInt())
        val h = total / 3600
        val m = (total % 3600) / 60
        val s = total % 60
        return if (h > 0) String.format(Locale.US, "%d:%02d:%02d", h, m, s)
        else String.format(Locale.US, "%02d:%02d", m, s)
    }
}
