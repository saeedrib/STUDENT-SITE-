package com.example.ui.components

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.Base64
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import java.io.ByteArrayOutputStream
import java.io.File
import java.text.NumberFormat
import java.util.Locale
import kotlin.math.max

object PortalImageUtils {
    /**
     * Reads a zero-permission Photo Picker Uri and adaptively chooses the highest resolution/quality
     * JPEG Base64 that fits safely under maxBase64Bytes (for crisp HD feed & marketplace images).
     */
    fun uriToCompactBase64(
        context: Context,
        uri: Uri,
        maxDimension: Int = 1080,
        jpegQuality: Int = 82,
        maxBase64Bytes: Int = 650_000,
    ): String? = try {
        val rawBytes = context.contentResolver.openInputStream(uri)?.use { it.readBytes() }
            ?: return null
        val decoded = BitmapFactory.decodeByteArray(rawBytes, 0, rawBytes.size) ?: return null

        val attempts = listOf(
            maxDimension to jpegQuality,
            900 to 76,
            760 to 70,
            620 to 64,
            480 to 58,
        ).distinct()

        var best: String? = null
        for ((targetDim, quality) in attempts) {
            val scale = targetDim.toFloat() / max(decoded.width, decoded.height).coerceAtLeast(1)
            val scaled = if (scale < 1f) {
                Bitmap.createScaledBitmap(
                    decoded,
                    (decoded.width * scale).toInt().coerceAtLeast(1),
                    (decoded.height * scale).toInt().coerceAtLeast(1),
                    true,
                )
            } else {
                decoded
            }
            val out = ByteArrayOutputStream()
            scaled.compress(Bitmap.CompressFormat.JPEG, quality, out)
            if (scaled !== decoded) scaled.recycle()
            val encoded = Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
            if (encoded.length <= maxBase64Bytes) {
                best = encoded
                break
            }
        }
        decoded.recycle()
        best
    } catch (_: Exception) {
        null
    }

    /**
     * Reads a zero-permission short video clip Uri into Base64 if within Firestore's safe clip cap.
     * Returns null when the clip exceeds maxRawBytes (default 450 KB raw ~= 600 KB Base64).
     */
    fun videoUriToCompactBase64(
        context: Context,
        uri: Uri,
        maxRawBytes: Int = 450_000,
    ): Result<String> = runCatching {
        val rawBytes = context.contentResolver.openInputStream(uri)?.use { input ->
            val buffer = ByteArrayOutputStream()
            val chunk = ByteArray(8192)
            var total = 0
            while (true) {
                val read = input.read(chunk)
                if (read == -1) break
                total += read
                if (total > maxRawBytes) {
                    throw IllegalArgumentException("Video is larger than 450 KB. Please choose a shorter clip or paste a video link (https://).")
                }
                buffer.write(chunk, 0, read)
            }
            buffer.toByteArray()
        } ?: throw IllegalStateException("Could not read video file.")
        if (rawBytes.isEmpty()) throw IllegalArgumentException("Selected video is empty.")
        Base64.encodeToString(rawBytes, Base64.NO_WRAP)
    }

    fun writeVideoBase64ToCacheFile(context: Context, key: String, videoBase64: String): File? {
        if (videoBase64.isBlank()) return null
        return runCatching {
            val safeKey = key.replace(Regex("[^a-zA-Z0-9_-]"), "_").take(32)
            val file = File(context.cacheDir, "clip_$safeKey.mp4")
            if (!file.exists() || file.length() == 0L) {
                val bytes = Base64.decode(videoBase64, Base64.NO_WRAP)
                file.writeBytes(bytes)
            }
            file
        }.getOrNull()
    }

    fun decodeBase64ToImageBitmap(base64: String): ImageBitmap? {
        if (base64.isBlank()) return null
        return try {
            val bytes = Base64.decode(base64, Base64.NO_WRAP)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)?.asImageBitmap()
        } catch (_: Exception) {
            null
        }
    }

    fun decodeBase64ToBitmap(base64: String): Bitmap? {
        if (base64.isBlank()) return null
        return try {
            val bytes = Base64.decode(base64, Base64.NO_WRAP)
            BitmapFactory.decodeByteArray(bytes, 0, bytes.size)
        } catch (_: Exception) {
            null
        }
    }
}

fun sharePostWithOptionalImage(context: Context, text: String, imageBase64: String) {
    val bitmap = PortalImageUtils.decodeBase64ToBitmap(imageBase64)
    if (bitmap != null) {
        val resolver = context.contentResolver
        val contentValues = ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, "StudentPortal_${System.currentTimeMillis()}.jpg")
            put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/StudentPortal")
            }
        }
        val uri = runCatching {
            val inserted = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, contentValues)
            if (inserted != null) {
                resolver.openOutputStream(inserted)?.use { bitmap.compress(Bitmap.CompressFormat.JPEG, 92, it) }
            }
            inserted
        }.getOrNull()
        bitmap.recycle()

        if (uri != null) {
            val intent = Intent(Intent.ACTION_SEND).apply {
                type = "image/jpeg"
                putExtra(Intent.EXTRA_STREAM, uri)
                putExtra(Intent.EXTRA_TEXT, text)
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            runCatching { context.startActivity(Intent.createChooser(intent, "Share Post")) }
            return
        }
    }
    val intent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_TEXT, text)
    }
    runCatching { context.startActivity(Intent.createChooser(intent, "Share Post")) }
}

fun formatNaira(amount: Long): String {
    val formatter = NumberFormat.getNumberInstance(Locale("en", "NG"))
    return "₦${formatter.format(amount)}"
}

fun openWhatsAppChat(context: Context, rawPhone: String, message: String) {
    val digits = rawPhone.filter { it.isDigit() }
    val normalized = when {
        digits.startsWith("234") -> digits
        digits.startsWith("0") && digits.length >= 10 -> "234${digits.drop(1)}"
        else -> digits
    }
    if (normalized.length < 10) return
    val url = "https://wa.me/$normalized?text=${Uri.encode(message)}"
    val intent = Intent(Intent.ACTION_VIEW, Uri.parse(url))
    runCatching { context.startActivity(intent) }
}

fun dialSellerPhone(context: Context, rawPhone: String) {
    val digits = rawPhone.filter { it.isDigit() || it == '+' }
    if (digits.length < 7) return
    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:$digits"))
    runCatching { context.startActivity(intent) }
}

fun openSafeExternalUrl(context: Context, rawUrl: String): Boolean {
    val trimmed = rawUrl.trim()
    val valid = trimmed.startsWith("https://", ignoreCase = true) ||
        trimmed.startsWith("http://", ignoreCase = true)
    if (!valid) return false
    return runCatching {
        context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse(trimmed)))
        true
    }.getOrDefault(false)
}
