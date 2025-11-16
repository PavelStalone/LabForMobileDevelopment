package com.example.lab1.store.file

import android.content.Context
import kotlinx.serialization.KSerializer
import kotlinx.serialization.json.Json

class InternalFileStorage(
    private val context: Context,
    private val fileName: String,
) {

    fun <T> writeToFile(value: T, serializer: KSerializer<T>): Boolean = runCatching {
        context.openFileOutput(fileName, Context.MODE_PRIVATE).use { output ->
            output.write(Json.encodeToString(serializer, value).toByteArray())
        }

        true
    }.getOrDefault(false)

    fun <T> readFromFile(serializer: KSerializer<T>): T? = runCatching {
        context.openFileInput(fileName).bufferedReader().use { input ->
            Json.decodeFromString(serializer, input.readText())
        }
    }.getOrNull()

    fun fileExists(): Boolean = context.getFileStreamPath(fileName)
        .exists()

    fun deleteFile(): Boolean = context.deleteFile(fileName)
}
