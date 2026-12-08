package com.example.calculadora.ui.tools

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import androidx.core.content.FileProvider
import java.io.File
import java.io.FileOutputStream

private fun Paint.text(
    color: Int,
    size: Float,
    bold: Boolean = false,
    align: Paint.Align = Paint.Align.LEFT
) = apply {
    isAntiAlias = true
    this.color = color
    textSize = size
    textAlign = align
    typeface = if (bold) Typeface.create(Typeface.DEFAULT, Typeface.BOLD) else Typeface.DEFAULT
}

private fun roundedCard(canvas: Canvas, color: Int, left: Float, top: Float, right: Float, bottom: Float) {
    val paint = Paint().apply { isAntiAlias = true; this.color = color }
    canvas.drawRoundRect(RectF(left, top, right, bottom), 44f, 44f, paint)
}

private fun shareBitmap(context: Context, bitmap: Bitmap, fileName: String) {
    val dir = File(context.cacheDir, "shared").apply { mkdirs() }
    val file = File(dir, fileName)
    FileOutputStream(file).use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
    val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "image/png"
        putExtra(Intent.EXTRA_STREAM, uri)
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
    }
    runCatching { context.startActivity(Intent.createChooser(intent, "Compartir")) }
}

data class ShareCardColors(
    val background: Int,
    val card: Int,
    val accent: Int,
    val textPrimary: Int,
    val textSecondary: Int,
    val textMuted: Int,
    val divider: Int,
    val onAccent: Int
)

private fun drawFooter(canvas: Canvas, width: Int, height: Int, colors: ShareCardColors) {
    val paint = Paint().text(colors.textMuted, 26f, align = Paint.Align.CENTER)
    canvas.drawText("Desarrollado por IvanRubert", width / 2f, height - 34f, paint)
}

fun shareAgeImage(
    context: Context,
    colors: ShareCardColors,
    ageYears: Int,
    ageMonths: Int,
    ageDays: Int,
    nextWeekday: String,
    untilMonths: Int,
    untilDays: Int,
    totalYears: Int,
    totalMonths: Int,
    weeks: Long,
    days: Long,
    hours: Long,
    minutes: Long
) {
    val w = 1080
    val h = 900
    val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    canvas.drawColor(colors.background)
    roundedCard(canvas, colors.card, 40f, 40f, w - 40f, h - 90f)

    val title = Paint().text(colors.textPrimary, 44f, bold = true)
    canvas.drawText("Edad", 100f, 170f, title)

    val number = Paint().text(colors.accent, 120f, bold = true)
    canvas.drawText("$ageYears", 100f, 320f, number)
    val numberWidth = number.measureText("$ageYears")
    val years = Paint().text(colors.textPrimary, 38f)
    canvas.drawText("años", 108f + numberWidth, 320f, years)

    val sub = Paint().text(colors.textPrimary, 36f)
    canvas.drawText("$ageMonths meses  |  $ageDays días", 100f, 400f, sub)

    val divider = Paint().apply { isAntiAlias = true; color = colors.divider; strokeWidth = 2f }
    canvas.drawLine(540f, 110f, 540f, 450f, divider)

    val rightTitle = Paint().text(colors.accent, 34f)
    canvas.drawText("Próximo cumpleaños", 600f, 170f, rightTitle)

    val circle = Paint().apply { isAntiAlias = true; color = colors.accent; alpha = 45 }
    canvas.drawCircle(640f, 245f, 42f, circle)
    val cakePaint = Paint().apply { isAntiAlias = true; color = colors.accent }
    canvas.drawRoundRect(RectF(612f, 250f, 668f, 282f), 7f, 7f, cakePaint)
    canvas.drawRect(637f, 226f, 643f, 252f, cakePaint)
    canvas.drawCircle(640f, 222f, 6f, cakePaint)

    val weekday = Paint().text(colors.textPrimary, 42f)
    canvas.drawText(nextWeekday, 600f, 350f, weekday)
    val until = Paint().text(colors.textPrimary, 36f)
    canvas.drawText("$untilMonths meses  |  $untilDays días", 600f, 410f, until)

    val summaryTitle = Paint().text(colors.accent, 34f, align = Paint.Align.CENTER)
    canvas.drawText("Resumen", w / 2f, 530f, summaryTitle)

    val label = Paint().text(colors.textSecondary, 28f, align = Paint.Align.CENTER)
    val value = Paint().text(colors.textPrimary, 44f, bold = true, align = Paint.Align.CENTER)
    val columns = listOf(220f, 540f, 860f)
    val row1 = listOf("Años" to "$totalYears", "Meses" to "$totalMonths", "Semanas" to "$weeks")
    val row2 = listOf("Días" to "$days", "Horas" to "$hours", "Minutos" to "$minutes")
    row1.forEachIndexed { i, (l, v) ->
        canvas.drawText(l, columns[i], 600f, label)
        canvas.drawText(v, columns[i], 660f, value)
    }
    row2.forEachIndexed { i, (l, v) ->
        canvas.drawText(l, columns[i], 740f, label)
        canvas.drawText(v, columns[i], 800f, value)
    }

    drawFooter(canvas, w, h, colors)
    shareBitmap(context, bitmap, "edad.png")
}

fun shareDateImage(
    context: Context,
    colors: ShareCardColors,
    years: Int,
    months: Int,
    days: Int,
    fromDate: String,
    toDate: String,
    longFrom: String,
    longTo: String
) {
    val w = 1080
    val h = 820
    val bitmap = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    canvas.drawColor(colors.background)
    roundedCard(canvas, colors.card, 40f, 40f, w - 40f, h - 90f)

    val title = Paint().text(colors.accent, 40f, bold = true, align = Paint.Align.CENTER)
    canvas.drawText("Fecha", w / 2f, 150f, title)

    val label = Paint().text(colors.textSecondary, 28f, align = Paint.Align.CENTER)
    val value = Paint().text(colors.textPrimary, 66f, bold = true, align = Paint.Align.CENTER)
    val columns = listOf(230f, 540f, 850f)
    listOf("Años" to "$years", "Meses" to "$months", "Días" to "$days").forEachIndexed { i, (l, v) ->
        canvas.drawText(l, columns[i], 260f, label)
        canvas.drawText(v, columns[i], 350f, value)
    }

    val divider = Paint().apply { isAntiAlias = true; color = colors.divider; strokeWidth = 2f }
    canvas.drawLine(100f, 420f, w - 100f, 420f, divider)

    val fromLabel = Paint().text(colors.accent, 34f)
    val toLabel = Paint().text(colors.textSecondary, 34f)
    val dateText = Paint().text(colors.textPrimary, 34f, align = Paint.Align.RIGHT)
    canvas.drawText("Desde", 100f, 500f, fromLabel)
    canvas.drawText(fromDate, w - 100f, 500f, dateText)
    canvas.drawText("A", 100f, 570f, toLabel)
    canvas.drawText(toDate, w - 100f, 570f, dateText)

    val detail = Paint().text(colors.textMuted, 25f, align = Paint.Align.CENTER)
    canvas.drawText(longFrom, w / 2f, 650f, detail)
    canvas.drawText(longTo, w / 2f, 690f, detail)

    drawFooter(canvas, w, h, colors)
    shareBitmap(context, bitmap, "fecha.png")
}
