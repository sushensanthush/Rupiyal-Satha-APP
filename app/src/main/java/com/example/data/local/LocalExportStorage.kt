package com.example.data.local

import android.content.ContentValues
import android.content.Context
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class LocalExportResult(
    val fileName: String,
    val folderDisplayPath: String,
    val recordCount: Int
)

/**
 * Saves CSV and JSON exports strictly to a local device folder without requesting
 * legacy storage permissions or sending any data off the device.
 */
object LocalExportStorage {

    const val EXPORT_FOLDER_NAME = "RupiyalSatha"

    fun buildExportFileName(
        profileSlug: String,
        extension: String,
        timestampMillis: Long = System.currentTimeMillis()
    ): String {
        val safeSlug = profileSlug
            .trim()
            .lowercase(Locale.US)
            .replace(Regex("[^a-z0-9]+"), "_")
            .trim('_')
            .ifBlank { "profile" }
        val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date(timestampMillis))
        val cleanExt = extension.trimStart('.').lowercase(Locale.US)
        return "rupiyal_satha_${safeSlug}_$stamp.$cleanExt"
    }

    suspend fun saveToLocalDeviceFolder(
        context: Context,
        fileName: String,
        mimeType: String,
        content: String,
        recordCount: Int
    ): Result<LocalExportResult> = withContext(Dispatchers.IO) {
        runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                val resolver = context.contentResolver
                val relativePath = "${Environment.DIRECTORY_DOWNLOADS}/$EXPORT_FOLDER_NAME"
                val values = ContentValues().apply {
                    put(MediaStore.Downloads.DISPLAY_NAME, fileName)
                    put(MediaStore.Downloads.MIME_TYPE, mimeType)
                    put(MediaStore.Downloads.RELATIVE_PATH, relativePath)
                    put(MediaStore.Downloads.IS_PENDING, 1)
                }
                val uri = resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
                    ?: error("Unable to create file in $relativePath")
                try {
                    resolver.openOutputStream(uri)?.use { stream ->
                        stream.write(content.toByteArray(Charsets.UTF_8))
                        stream.flush()
                    } ?: error("Unable to open output stream for $fileName")
                    val readyValues = ContentValues().apply {
                        put(MediaStore.Downloads.IS_PENDING, 0)
                    }
                    resolver.update(uri, readyValues, null, null)
                } catch (t: Throwable) {
                    runCatching { resolver.delete(uri, null, null) }
                    throw t
                }
                LocalExportResult(
                    fileName = fileName,
                    folderDisplayPath = "Downloads/$EXPORT_FOLDER_NAME/$fileName",
                    recordCount = recordCount
                )
            } else {
                val baseDir = context.getExternalFilesDir(Environment.DIRECTORY_DOCUMENTS)
                    ?: context.filesDir
                val exportDir = File(baseDir, EXPORT_FOLDER_NAME)
                writeToDirectory(exportDir, fileName, content, recordCount)
            }
        }
    }

    /**
     * Pure JVM-testable helper that writes UTF-8 export content directly into a target local directory.
     */
    fun writeToDirectory(
        directory: File,
        fileName: String,
        content: String,
        recordCount: Int
    ): LocalExportResult {
        if (!directory.exists()) {
            directory.mkdirs()
        }
        val targetFile = File(directory, fileName)
        targetFile.writeText(content, Charsets.UTF_8)
        return LocalExportResult(
            fileName = fileName,
            folderDisplayPath = targetFile.absolutePath,
            recordCount = recordCount
        )
    }
}
