package com.example.laporwarga.util

import android.content.Context
import android.net.Uri
import android.provider.OpenableColumns
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.MultipartBody
import okhttp3.RequestBody
import okhttp3.RequestBody.Companion.toRequestBody

object MultipartHelper {

    private const val MAX_FILE_SIZE_BYTES = 5 * 1024 * 1024 // 5 MB
    private val ALLOWED_MIME_TYPES = setOf("image/jpeg", "image/jpg", "image/png")

    fun String.toPlainTextBody(): RequestBody =
        this.toRequestBody("text/plain".toMediaType())

    fun getFileName(context: Context, uri: Uri): String {
        var name = "foto_bukti.jpg"
        context.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
            val nameIndex = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
            if (nameIndex >= 0 && cursor.moveToFirst()) {
                val found = cursor.getString(nameIndex)
                if (!found.isNullOrBlank()) {
                    name = found
                }
            }
        }
        return name
    }

    fun uriToFotoPart(context: Context, uri: Uri): Result<MultipartBody.Part> {
        val resolver = context.contentResolver
        val rawMime = resolver.getType(uri)?.lowercase()
        val fileName = getFileName(context, uri)
        val ext = fileName.substringAfterLast('.', "").lowercase()

        val resolvedMime = when {
            rawMime in ALLOWED_MIME_TYPES -> rawMime!!
            ext == "png" -> "image/png"
            ext == "jpg" || ext == "jpeg" -> "image/jpeg"
            else -> return Result.failure(
                IllegalArgumentException("Format foto tidak valid. Pilih berkas gambar JPG atau PNG.")
            )
        }

        val safeName = if (ext in setOf("jpg", "jpeg", "png")) {
            fileName
        } else {
            val suffix = if (resolvedMime == "image/png") "png" else "jpg"
            "foto_bukti_${System.currentTimeMillis()}.$suffix"
        }

        val bytes = try {
            resolver.openInputStream(uri)?.use { it.readBytes() }
        } catch (e: Exception) {
            return Result.failure(
                IllegalStateException("Gagal membaca berkas foto dari galeri perangkat.")
            )
        } ?: return Result.failure(
            IllegalStateException("Berkas foto tidak dapat dibuka.")
        )

        if (bytes.isEmpty()) {
            return Result.failure(IllegalArgumentException("Berkas foto kosong."))
        }

        if (bytes.size > MAX_FILE_SIZE_BYTES) {
            return Result.failure(
                IllegalArgumentException("Ukuran foto melebihi batas maksimal 5 MB.")
            )
        }

        val requestBody = bytes.toRequestBody(resolvedMime.toMediaType())
        val part = MultipartBody.Part.createFormData("foto", safeName, requestBody)
        return Result.success(part)
    }
}
