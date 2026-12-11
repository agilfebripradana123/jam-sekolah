package com.diengcyber.jamsekolah.utils

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.webkit.MimeTypeMap
import java.io.File
import java.io.FileOutputStream

object InternalStorageHelper {

    fun copyUriToInternalStorage(
        context: Context,
        sourceUri: Uri,
        subFolder: String,
        prefixName: String
    ): String? {
        return try {
            val targetDir = File(context.filesDir, subFolder)
            if (!targetDir.exists()) targetDir.mkdirs()

            // Hapus file lama di folder logo agar tidak menumpuk
            if (subFolder == "logos") {
                targetDir.listFiles()?.forEach { it.delete() }
            }

            val ext = getExtension(context, sourceUri)
            val isBg = subFolder == "backgrounds"
            val fileName = "${prefixName}_${System.currentTimeMillis()}${if (isBg) ".jpg" else if (ext.isNotEmpty()) ".$ext" else ""}"
            val targetFile = File(targetDir, fileName)

            if (isBg && trySaveCompressedBackground(context, sourceUri, targetFile)) {
                return targetFile.absolutePath
            }

            context.contentResolver.openInputStream(sourceUri)?.use { input ->
                FileOutputStream(targetFile).use { output ->
                    input.copyTo(output)
                }
            } ?: return null

            targetFile.absolutePath
        } catch (_: Exception) {
            null
        }
    }

    fun deleteFileIfExists(path: String?) {
        if (path.isNullOrBlank()) return
        try {
            val file = File(path)
            if (file.exists()) file.delete()
        } catch (_: Exception) {
            // Abaikan kegagalan hapus file
        }
    }

    fun clearFolder(context: Context, subFolder: String) {
        try {
            val targetDir = File(context.filesDir, subFolder)
            if (targetDir.exists()) {
                targetDir.listFiles()?.forEach { it.delete() }
            }
        } catch (_: Exception) {
            // Abaikan kegagalan hapus folder
        }
    }

    private fun trySaveCompressedBackground(context: Context, sourceUri: Uri, targetFile: File): Boolean {
        return try {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(sourceUri)?.use {
                BitmapFactory.decodeStream(it, null, bounds)
            } ?: return false
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return false

            var sampleSize = 1
            while ((bounds.outWidth / sampleSize) > 1920 || (bounds.outHeight / sampleSize) > 1080) {
                sampleSize *= 2
            }

            val decodeOpts = BitmapFactory.Options().apply { inSampleSize = sampleSize }
            val decoded = context.contentResolver.openInputStream(sourceUri)?.use {
                BitmapFactory.decodeStream(it, null, decodeOpts)
            } ?: return false

            val scale = minOf(1920f / decoded.width, 1080f / decoded.height, 1f)
            val finalBitmap = if (scale < 1f) {
                Bitmap.createScaledBitmap(
                    decoded,
                    (decoded.width * scale).toInt().coerceAtLeast(1),
                    (decoded.height * scale).toInt().coerceAtLeast(1),
                    true
                ).also { if (it !== decoded) decoded.recycle() }
            } else {
                decoded
            }

            FileOutputStream(targetFile).use { out ->
                finalBitmap.compress(Bitmap.CompressFormat.JPEG, 85, out)
            }
            finalBitmap.recycle()
            true
        } catch (_: Exception) {
            false
        }
    }

    private fun getExtension(context: Context, uri: Uri): String {
        val mime = context.contentResolver.getType(uri)
        if (mime != null) {
            MimeTypeMap.getSingleton().getExtensionFromMimeType(mime)?.let { return it }
        }
        val path = uri.path ?: return ""
        val dot = path.lastIndexOf('.')
        return if (dot != -1 && dot < path.length - 1) path.substring(dot + 1) else ""
    }
}
