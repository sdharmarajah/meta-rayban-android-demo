package com.meta.wearable.dat.externalsampleapps.cameraaccess.utils


import android.content.ContentResolver
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import java.io.ByteArrayOutputStream
import java.io.InputStream
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ImageCompressor @Inject constructor(
    private val contentResolver: ContentResolver
) {

    data class CompressedImage(
        val bytes: ByteArray,
        val contentType: String,
        val originalSize: Long,
        val compressedSize: Long
    )

    suspend fun compressImage(
        imageUri: Uri,
        maxWidth: Int = 1920,
        maxHeight: Int = 1920,
        quality: Int = 85,
        maxFileSizeMB: Int = 5
    ): CompressedImage? {
        val inputStream: InputStream? = contentResolver.openInputStream(imageUri)
        val originalBytes = inputStream?.readBytes()
        inputStream?.close()

        if (originalBytes == null) return null

        val originalSize = originalBytes.size.toLong()

        // Decode bounds first
        val options = BitmapFactory.Options().apply {
            inJustDecodeBounds = true
        }
        BitmapFactory.decodeByteArray(originalBytes, 0, originalBytes.size, options)

        // Calculate sample size
        var sampleSize = 1
        while ((options.outWidth / sampleSize > maxWidth) ||
            (options.outHeight / sampleSize > maxHeight)) {
            sampleSize *= 2
        }

        // Decode with sample size
        options.inJustDecodeBounds = false
        options.inSampleSize = sampleSize

        var bitmap = BitmapFactory.decodeByteArray(originalBytes, 0, originalBytes.size, options)

        // Compress to JPEG
        var compressedBytes = compressToJpeg(bitmap, quality)

        // Reduce quality if still too large
        var currentQuality = quality
        while (compressedBytes.size > maxFileSizeMB * 1024 * 1024 && currentQuality > 30) {
            currentQuality -= 10
            compressedBytes = compressToJpeg(bitmap, currentQuality)
        }

        bitmap.recycle()

        return CompressedImage(
            bytes = compressedBytes,
            contentType = "image/jpeg",
            originalSize = originalSize,
            compressedSize = compressedBytes.size.toLong()
        )
    }

    private fun compressToJpeg(bitmap: Bitmap, quality: Int): ByteArray {
        val stream = ByteArrayOutputStream()
        bitmap.compress(Bitmap.CompressFormat.JPEG, quality, stream)
        return stream.toByteArray()
    }
}