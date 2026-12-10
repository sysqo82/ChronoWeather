package com.chronoweather.app.data

import android.content.ContentValues
import android.content.Context
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.util.Log
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/** Appends one line per location lookup to Downloads/chronoweather-place-log.txt (app files dir below Android 10). */
class PlaceLog(private val context: Context) {
    fun append(line: String) {
        Log.i("PlaceName", line)
        runCatching {
            val text = "${SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date())} $line\n"
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                context.contentResolver.openOutputStream(downloadsUri(), "wa")?.use { it.write(text.toByteArray()) }
            } else {
                File(context.getExternalFilesDir(null), FILE_NAME).appendText(text)
            }
        }.onFailure { Log.w("PlaceName", "Could not write log file", it) }
    }

    private fun downloadsUri(): Uri {
        val resolver = context.contentResolver
        val collection = MediaStore.Downloads.EXTERNAL_CONTENT_URI
        resolver.query(
            collection, arrayOf(MediaStore.Downloads._ID),
            "${MediaStore.Downloads.DISPLAY_NAME}=?", arrayOf(FILE_NAME), null,
        )?.use { if (it.moveToFirst()) return Uri.withAppendedPath(collection, it.getLong(0).toString()) }
        val values = ContentValues().apply {
            put(MediaStore.Downloads.DISPLAY_NAME, FILE_NAME)
            put(MediaStore.Downloads.MIME_TYPE, "text/plain")
            put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
        }
        return checkNotNull(resolver.insert(collection, values))
    }

    private companion object {
        const val FILE_NAME = "chronoweather-place-log.txt"
    }
}
