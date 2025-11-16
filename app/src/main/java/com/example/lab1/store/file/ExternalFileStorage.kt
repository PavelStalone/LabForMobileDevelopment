package com.example.lab1.store.file

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.provider.MediaStore
import android.util.Log
import kotlinx.serialization.KSerializer
import kotlinx.serialization.json.Json
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ExternalFileStorage(
    context: Context,
    private val fileName: String,
    private val directoryUri: Uri = MediaStore.Downloads.EXTERNAL_CONTENT_URI
) {

    private val resolver = context.contentResolver

    fun findFileUri(): Uri? {
        val projection = arrayOf(MediaStore.MediaColumns._ID)
        val selection = "${MediaStore.MediaColumns.DISPLAY_NAME} LIKE ?"
        val selectionArgs = arrayOf("$fileName%")

        resolver.query(
            directoryUri,
            projection,
            selection,
            selectionArgs,
            null,
        ).use { cursor ->
            Log.d("ExternalFile", "Cursor: $cursor")
            return if (cursor != null && cursor.moveToFirst()) {
                val id = cursor.getLong(cursor.getColumnIndexOrThrow(MediaStore.MediaColumns._ID))
                Log.d("ExternalFile", "id: $id")
                Uri.withAppendedPath(directoryUri, id.toString())
            } else null
        }
    }

    fun createFile(): Uri? {
        val values = ContentValues().apply {
            put(MediaStore.MediaColumns.DISPLAY_NAME, fileName)
            put(MediaStore.MediaColumns.MIME_TYPE, "text/plain")
        }

        return resolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
    }

    fun <T> writeToFile(value: T, serializer: KSerializer<T>) {
        val jsonString = Json.encodeToString(serializer, value)

        val uri = requireNotNull(getOrCreateFile())
        Log.d("ExternalFile", "Uri to write: $uri")
        resolver.openOutputStream(uri)?.bufferedWriter().use { it?.write(jsonString) }
    }

    fun <T> readFromFile(serializer: KSerializer<T>): T? = runCatching {
        val uri = requireNotNull(findFileUri())
        Log.i("ExternalFileStorage", "Uri: $uri")

        return resolver.openInputStream(uri)?.bufferedReader().use { reader ->
            reader?.readText()?.let { Json.decodeFromString(serializer, it) }
        }
    }.getOrNull()

    fun getFileCreationDateString(): String? = runCatching {
        val uri = requireNotNull(findFileUri())

        val projection = arrayOf(MediaStore.MediaColumns.DATE_MODIFIED)
        resolver.query(uri, projection, null, null, null).use { cursor ->
            if (cursor != null && cursor.moveToFirst()) {
                val dateModifiedIndex = cursor.getColumnIndex(MediaStore.MediaColumns.DATE_MODIFIED)
                val dateModifiedSec =
                    if (dateModifiedIndex != -1) cursor.getLong(dateModifiedIndex) else null

                val timestampMs = when {
                    dateModifiedSec != null && dateModifiedSec > 0 -> dateModifiedSec * 1000
                    else -> null
                }

                timestampMs?.let {
                    val sdf = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault())
                    return@runCatching sdf.format(Date(it))
                }
            }
        }
        null
    }.getOrNull()

    fun deleteFile(): Boolean = runCatching {
        val uri = requireNotNull(findFileUri())
        val rowsDeleted = resolver.delete(uri, null, null)

        rowsDeleted > 0
    }.getOrDefault(false)


    private fun getOrCreateFile(): Uri? {
        val existingUri = findFileUri()

        return existingUri ?: createFile()
    }
}
