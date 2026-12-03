package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import java.io.File
import java.io.FileOutputStream
import kotlin.math.max

object ProfilePhotoStorage {
    private const val MAX_AVATAR_DIMENSION_PX = 512

    internal fun sanitizeStorageId(userId: String): String =
        userId.replace(Regex("[^a-zA-Z0-9_-]"), "_").ifBlank { "default" }.take(64)

    private fun photoFile(context: Context, userId: String): File {
        val baseDir = context.applicationContext.filesDir
        val safeId = sanitizeStorageId(userId)
        val candidate = File(baseDir, "profile_photo_$safeId.jpg")
        val baseCanonical = baseDir.canonicalPath
        val targetCanonical = candidate.canonicalPath
        require(targetCanonical.startsWith(baseCanonical + File.separator)) {
            "Resolved photo path escaped app internal storage directory."
        }
        return candidate
    }

    fun saveProfilePhoto(context: Context, userId: String, uri: Uri): ImageBitmap? {
        val scheme = uri.scheme?.lowercase().orEmpty()
        if (scheme !in setOf("content", "android.resource")) {
            return null
        }
        return runCatching {
            val resolver = context.applicationContext.contentResolver
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            resolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, bounds)
            }

            val sampleSize = calculateInSampleSize(bounds.outWidth, bounds.outHeight, MAX_AVATAR_DIMENSION_PX)
            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val decoded = resolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOpts)
            } ?: return null

            val scaled = scaleDownIfNeeded(decoded, MAX_AVATAR_DIMENSION_PX)
            val targetFile = photoFile(context, userId)
            FileOutputStream(targetFile).use { out ->
                scaled.compress(Bitmap.CompressFormat.JPEG, 88, out)
            }
            if (scaled !== decoded) {
                decoded.recycle()
            }
            scaled.asImageBitmap()
        }.getOrNull()
    }

    fun loadProfilePhoto(context: Context, userId: String): ImageBitmap? {
        return runCatching {
            val file = photoFile(context, userId)
            if (!file.exists()) return null
            BitmapFactory.decodeFile(file.absolutePath)?.asImageBitmap()
        }.getOrNull()
    }

    fun clearProfilePhoto(context: Context, userId: String) {
        runCatching {
            val file = photoFile(context, userId)
            if (file.exists()) file.delete()
        }
    }

    private fun calculateInSampleSize(width: Int, height: Int, maxDim: Int): Int {
        var inSampleSize = 1
        if (width > maxDim || height > maxDim) {
            val halfW = width / 2
            val halfH = height / 2
            while ((halfW / inSampleSize) >= maxDim && (halfH / inSampleSize) >= maxDim) {
                inSampleSize *= 2
            }
        }
        return inSampleSize.coerceAtLeast(1)
    }

    private fun scaleDownIfNeeded(bitmap: Bitmap, maxDim: Int): Bitmap {
        val largest = max(bitmap.width, bitmap.height)
        if (largest <= maxDim || largest <= 0) return bitmap
        val ratio = maxDim.toFloat() / largest.toFloat()
        val targetW = (bitmap.width * ratio).toInt().coerceAtLeast(1)
        val targetH = (bitmap.height * ratio).toInt().coerceAtLeast(1)
        return Bitmap.createScaledBitmap(bitmap, targetW, targetH, true)
    }
}
