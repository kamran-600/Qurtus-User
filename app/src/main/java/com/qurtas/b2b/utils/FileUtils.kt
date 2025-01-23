package com.qurtas.b2b.utils

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import okhttp3.MediaType.Companion.toMediaTypeOrNull
import okhttp3.MultipartBody
import okhttp3.RequestBody.Companion.asRequestBody
import java.io.File

object FileUtils {
    fun getFilePathFromUri(context: Context, uri: Uri): String? {
        return when (uri.scheme) {
            "content" -> {
                val cursor = context.contentResolver.query(uri, null, null, null, null)
                cursor?.use {
                    val nameIndex = it.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    if (it.moveToFirst() && nameIndex >= 0) {
                        val fileName = it.getString(nameIndex)
                        val tempFile = File(context.cacheDir, fileName)
                        context.contentResolver.openInputStream(uri)?.use { inputStream ->
                            tempFile.outputStream().use { outputStream ->
                                inputStream.copyTo(outputStream)
                            }
                        }
                        tempFile.absolutePath
                    } else null
                }
            }

            "file" -> uri.path

            else -> null
        }
    }

    fun createFileParts(filePaths: List<String>): List<MultipartBody.Part> {
        return filePaths.map { filePath ->
            val file = File(filePath)
            val mimeType = when (file.extension.lowercase()) {
                "pdf" -> "application/pdf"
                else -> "image/*" // Default to image MIME type
            }
            val requestFile = file.asRequestBody(mimeType.toMediaTypeOrNull())
            MultipartBody.Part.createFormData("file", file.name, requestFile)
        }
    }
}