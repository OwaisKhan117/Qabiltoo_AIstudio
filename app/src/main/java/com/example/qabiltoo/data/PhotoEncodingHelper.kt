package com.example.qabiltoo.data

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.util.Base64
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream
import kotlin.math.max
import kotlin.math.roundToInt

/**
 * Compresses user-selected photos from the Android Photo Picker off the main thread
 * into compact JPEG data URIs (~25-45 KB each) so up to 3 member photos fit safely
 * within Firestore document limits and render rapidly via Coil or Bitmap decoding.
 */
object PhotoEncodingHelper {
    private const val MAX_DIMENSION = 480
    private const val MAX_BASE64_LENGTH = 60_000
    private const val DATA_URI_PREFIX = "data:image/jpeg;base64,"

    suspend fun encodeUriToDataUri(context: Context, uri: Uri): String? = withContext(Dispatchers.IO) {
        runCatching {
            val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { input ->
                BitmapFactory.decodeStream(input, null, boundsOpts)
            }
            val srcWidth = boundsOpts.outWidth
            val srcHeight = boundsOpts.outHeight
            if (srcWidth <= 0 || srcHeight <= 0) return@withContext null

            var sampleSize = 1
            val longest = max(srcWidth, srcHeight)
            while (longest / sampleSize > MAX_DIMENSION * 2) {
                sampleSize *= 2
            }

            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val decoded = context.contentResolver.openInputStream(uri)?.use { input ->
                BitmapFactory.decodeStream(input, null, decodeOpts)
            } ?: return@withContext null

            val scale = minOf(
                1f,
                MAX_DIMENSION.toFloat() / max(decoded.width, decoded.height).toFloat(),
            )
            val scaled = if (scale < 1f) {
                Bitmap.createScaledBitmap(
                    decoded,
                    max(1, (decoded.width * scale).roundToInt()),
                    max(1, (decoded.height * scale).roundToInt()),
                    true,
                ).also { if (it !== decoded) decoded.recycle() }
            } else {
                decoded
            }

            var quality = 76
            var result: String? = null
            while (quality >= 36) {
                val out = ByteArrayOutputStream()
                scaled.compress(Bitmap.CompressFormat.JPEG, quality, out)
                val b64 = Base64.encodeToString(out.toByteArray(), Base64.NO_WRAP)
                val dataUri = DATA_URI_PREFIX + b64
                if (dataUri.length <= MAX_BASE64_LENGTH) {
                    result = dataUri
                    break
                }
                quality -= 12
            }
            scaled.recycle()
            result
        }.getOrNull()
    }

    private val decodedCache = object : LinkedHashMap<String, ByteArray>(32, 0.75f, true) {
        override fun removeEldestEntry(eldest: MutableMap.MutableEntry<String, ByteArray>?): Boolean = size > 32
    }

    fun cacheKeyForDataUri(dataUri: String): String =
        "b64_${dataUri.length}_${dataUri.hashCode()}"

    fun peekCachedBytes(dataUri: String?): ByteArray? {
        if (dataUri == null || !dataUri.startsWith("data:image/")) return null
        val key = cacheKeyForDataUri(dataUri)
        synchronized(decodedCache) {
            return decodedCache[key]
        }
    }

    suspend fun decodeDataUriAsync(dataUri: String?): ByteArray? {
        if (dataUri == null || !dataUri.startsWith("data:image/")) return null
        peekCachedBytes(dataUri)?.let { return it }
        return withContext(Dispatchers.Default) {
            decodeDataUriToBytes(dataUri)
        }
    }

    fun decodeDataUriToBytes(dataUri: String): ByteArray? {
        if (!dataUri.startsWith("data:image/")) return null
        val key = cacheKeyForDataUri(dataUri)
        synchronized(decodedCache) {
            decodedCache[key]?.let { return it }
        }
        val commaIndex = dataUri.indexOf(',')
        if (commaIndex == -1 || commaIndex >= dataUri.lastIndex) return null
        val bytes = runCatching {
            Base64.decode(dataUri.substring(commaIndex + 1), Base64.DEFAULT)
        }.getOrNull() ?: return null
        synchronized(decodedCache) {
            decodedCache[key] = bytes
        }
        return bytes
    }
}
