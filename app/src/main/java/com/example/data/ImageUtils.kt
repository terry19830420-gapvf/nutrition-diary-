package com.example.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.media.ExifInterface
import android.net.Uri
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.util.UUID
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Handles dual-tier image compression per specification:
 * - Meal photo analysis: long edge ~1024px (fast, low quota)
 * - Menu photo analysis: long edge ~1800px (crisp small text & footnotes)
 * Also creates compact local thumbnails (320px) for Room history display.
 */
object ImageUtils {
    const val MEAL_MAX_EDGE = 1024
    const val MENU_MAX_EDGE = 1800
    const val THUMBNAIL_MAX_EDGE = 360

    fun createCameraOutputUri(context: Context): Pair<Uri, File> {
        val dir = File(context.cacheDir, "camera").apply { mkdirs() }
        val file = File(dir, "capture_${System.currentTimeMillis()}.jpg")
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            file
        )
        return uri to file
    }

    suspend fun loadCompressedBitmap(
        context: Context,
        uri: Uri,
        maxEdge: Int
    ): Bitmap = withContext(Dispatchers.IO) {
        val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        context.contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, boundsOpts)
        }

        val rawW = boundsOpts.outWidth.coerceAtLeast(1)
        val rawH = boundsOpts.outHeight.coerceAtLeast(1)
        var sampleSize = 1
        val longest = max(rawW, rawH)
        while (longest / (sampleSize * 2) >= maxEdge) {
            sampleSize *= 2
        }

        val decodeOpts = BitmapFactory.Options().apply {
            inSampleSize = sampleSize
            inPreferredConfig = Bitmap.Config.ARGB_8888
        }
        val decoded = context.contentResolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, decodeOpts)
        } ?: throw IllegalStateException("無法讀取所選圖片，請重新拍照或選擇其他相片。")

        val rotation = readExifRotation(context, uri)
        val rotated = if (rotation != 0f) {
            val matrix = Matrix().apply { postRotate(rotation) }
            val result = Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, matrix, true)
            if (result != decoded) decoded.recycle()
            result
        } else {
            decoded
        }

        val currentMax = max(rotated.width, rotated.height)
        if (currentMax <= maxEdge) {
            rotated
        } else {
            val scale = maxEdge.toFloat() / currentMax.toFloat()
            val targetW = (rotated.width * scale).roundToInt().coerceAtLeast(1)
            val targetH = (rotated.height * scale).roundToInt().coerceAtLeast(1)
            val scaled = Bitmap.createScaledBitmap(rotated, targetW, targetH, true)
            if (scaled != rotated) rotated.recycle()
            scaled
        }
    }

    suspend fun saveThumbnail(context: Context, source: Bitmap): String = withContext(Dispatchers.IO) {
        val dir = File(context.filesDir, "meal_thumbs").apply { mkdirs() }
        val file = File(dir, "thumb_${UUID.randomUUID()}.jpg")
        val currentMax = max(source.width, source.height)
        val thumb = if (currentMax > THUMBNAIL_MAX_EDGE) {
            val scale = THUMBNAIL_MAX_EDGE.toFloat() / currentMax.toFloat()
            Bitmap.createScaledBitmap(
                source,
                (source.width * scale).roundToInt().coerceAtLeast(1),
                (source.height * scale).roundToInt().coerceAtLeast(1),
                true
            )
        } else {
            source
        }
        FileOutputStream(file).use { out ->
            thumb.compress(Bitmap.CompressFormat.JPEG, 78, out)
        }
        if (thumb != source) thumb.recycle()
        file.absolutePath
    }

    private fun readExifRotation(context: Context, uri: Uri): Float = runCatching {
        context.contentResolver.openInputStream(uri)?.use { stream ->
            val exif = ExifInterface(stream)
            when (exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
                ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                else -> 0f
            }
        } ?: 0f
    }.getOrDefault(0f)
}
