package com.diengcyber.jamsekolah.utils

import android.content.Context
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
            val fileName = "${prefixName}_${System.currentTimeMillis()}${if (ext.isNotEmpty()) ".$ext" else ""}"
            val targetFile = File(targetDir, fileName)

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
