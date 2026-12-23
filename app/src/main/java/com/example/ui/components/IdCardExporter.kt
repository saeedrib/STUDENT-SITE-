package com.example.ui.components

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import com.example.data.model.StudentRecord
import java.io.OutputStream

object IdCardExporter {
    fun renderIdCardBitmap(student: StudentRecord): Bitmap {
        val width = 1080
        val height = 660
        val bitmap = Bitmap.createBitmap(width, height, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(bitmap)

        // Deep Royal Indigo card gradient
        val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = LinearGradient(
                0f, 0f, width.toFloat(), height.toFloat(),
                intArrayOf(Color.parseColor("#243CC4"), Color.parseColor("#14227A")),
                null,
                Shader.TileMode.CLAMP,
            )
        }
        canvas.drawRoundRect(RectF(0f, 0f, width.toFloat(), height.toFloat()), 42f, 42f, bgPaint)

        // Subtle accent circle
        val accentPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(36, 255, 255, 255)
        }
        canvas.drawCircle(960f, 120f, 220f, accentPaint)

        // Header bar
        val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#99F6E4")
            textSize = 26f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText("VERIFIED DIGITAL STUDENT ID CARD", 64f, 88f, headerPaint)

        val schoolPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 36f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val schoolTitle = student.institutionName.ifBlank { student.institutionType }.take(38)
        canvas.drawText(schoolTitle, 64f, 140f, schoolPaint)

        // Verified Blue Pill
        val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#1D9BF0") }
        canvas.drawRoundRect(RectF(835f, 52f, 1020f, 108f), 28f, 28f, badgePaint)
        val badgeText = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 24f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            textAlign = Paint.Align.CENTER
        }
        canvas.drawText("✓ VERIFIED", 927f, 89f, badgeText)

        // Photo frame on left
        val photoFrame = RectF(64f, 200f, 304f, 480f)
        val frameBg = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.argb(55, 255, 255, 255) }
        canvas.drawRoundRect(photoFrame, 26f, 26f, frameBg)

        val decodedPhoto = PortalImageUtils.decodeBase64ToBitmap(student.photoBase64)
        if (decodedPhoto != null) {
            val scaled = Bitmap.createScaledBitmap(decodedPhoto, 224, 264, true)
            canvas.drawBitmap(scaled, 72f, 208f, null)
            scaled.recycle()
            decodedPhoto.recycle()
        } else {
            val initialPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                textSize = 96f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText(student.fullName.take(1).uppercase(), 184f, 372f, initialPaint)
        }

        // Student Info on right
        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(185, 255, 255, 255)
            textSize = 22f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val valuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 38f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        val monoPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.parseColor("#CCFBF1")
            textSize = 34f
            typeface = Typeface.create(Typeface.MONOSPACE, Typeface.BOLD)
        }

        canvas.drawText("STUDENT NAME", 348f, 232f, labelPaint)
        canvas.drawText(student.fullName.take(28), 348f, 276f, valuePaint)

        canvas.drawText("MATRIC / REG NUMBER", 348f, 336f, labelPaint)
        canvas.drawText(student.regNumber.take(26), 348f, 378f, monoPaint)

        if (student.jambNumber.isNotBlank()) {
            canvas.drawText("JAMB REG NUMBER", 348f, 434f, labelPaint)
            canvas.drawText(student.jambNumber.take(20), 348f, 474f, monoPaint)
        }

        // Divider
        val linePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb(65, 255, 255, 255)
            strokeWidth = 2f
        }
        canvas.drawLine(64f, 524f, 1016f, 524f, linePaint)

        // Bottom strip
        val bottomVal = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.WHITE
            textSize = 28f
            typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
        }
        canvas.drawText("DEPARTMENT", 64f, 566f, labelPaint)
        canvas.drawText(student.departmentCode, 64f, 606f, bottomVal)

        canvas.drawText("LEVEL", 410f, 566f, labelPaint)
        canvas.drawText(student.level, 410f, 606f, bottomVal)

        canvas.drawText("TYPE", 740f, 566f, labelPaint)
        canvas.drawText(student.institutionType.take(18), 740f, 606f, bottomVal)

        return bitmap
    }

    /**
     * Saves PNG into Pictures/StudentPortal via MediaStore (zero broad storage permissions on API 29+).
     */
    fun saveToGallery(context: Context, student: StudentRecord): Result<String> = runCatching {
        val bitmap = renderIdCardBitmap(student)
        val fileName = "StudentID_${student.regKey}_${System.currentTimeMillis()}.png"
        val resolver = context.contentResolver
        val contentValues = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, fileName)
            put(MediaStore.Images.Media.MIME_TYPE, "image/png")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/StudentPortal")
                put(MediaStore.Images.Media.IS_PENDING, 1)
            }
        }
        val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
            ?: throw IllegalStateException("Could not create gallery file.")
        val out: OutputStream = resolver.openOutputStream(uri)
            ?: throw IllegalStateException("Could not open gallery stream.")
        out.use {
            bitmap.compress(Bitmap.CompressFormat.PNG, 100, it)
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            contentValues.clear()
            contentValues.put(MediaStore.Images.Media.IS_PENDING, 0)
            resolver.update(uri, contentValues, null, null)
        }
        bitmap.recycle()
        "Saved to Pictures/StudentPortal/$fileName"
    }

    fun shareIdCard(context: Context, student: StudentRecord) {
        val bitmap = renderIdCardBitmap(student)
        val resolver = context.contentResolver
        val contentValues = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, "StudentID_${student.regKey}.png")
            put(MediaStore.Images.Media.MIME_TYPE, "image/png")
        }
        val uri = runCatching {
            val inserted = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
            if (inserted != null) {
                resolver.openOutputStream(inserted)?.use { bitmap.compress(Bitmap.CompressFormat.PNG, 100, it) }
            }
            inserted
        }.getOrNull()
        bitmap.recycle()

        if (uri != null) {
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "image/png"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(
                    Intent.EXTRA_TEXT,
                    "Verified Student ID: ${student.fullName} (${student.regNumber}) - ${student.institutionName.ifBlank { student.institutionType }}",
                )
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            runCatching { context.startActivity(Intent.createChooser(intent, "Share Digital Student ID")) }
        }
    }
}
