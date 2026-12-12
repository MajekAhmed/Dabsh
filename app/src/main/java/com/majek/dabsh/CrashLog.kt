package com.majek.dabsh

import android.content.Context
import android.os.Build
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * A crash report that stays on the phone.
 *
 * The app sends nothing anywhere, so when a round dies the reason is written to a file in the
 * app's own folder. The next launch offers it to the owner, who can copy it or clear it. Nothing
 * leaves the device unless he copies it himself.
 */
object CrashLog {

    private const val FILE_NAME = "last-crash.txt"
    private const val MAX_CHARS = 8000

    fun install(context: Context) {
        val app = context.applicationContext
        // Keep whatever handler was already there (the system one in a release build) so the
        // phone still shows its own "app stopped" behaviour.
        val previous = Thread.getDefaultUncaughtExceptionHandler()
        Thread.setDefaultUncaughtExceptionHandler { thread, error ->
            runCatching { write(app, thread, error) }
            previous?.uncaughtException(thread, error)
        }
    }

    private fun write(app: Context, thread: Thread, error: Throwable) {
        val stamp = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date())
        val version = runCatching {
            app.packageManager.getPackageInfo(app.packageName, 0).versionName
        }.getOrNull() ?: "?"
        val body = buildString {
            append("Dabsh crash report\n")
            append("time: ").append(stamp).append('\n')
            append("version: ").append(version).append('\n')
            append("android: ").append(Build.VERSION.RELEASE)
                .append(" (sdk ").append(Build.VERSION.SDK_INT).append(")\n")
            append("device: ").append(Build.MANUFACTURER).append(' ').append(Build.MODEL).append('\n')
            append("thread: ").append(thread.name).append("\n\n")
            append(error.stackTraceToString())
        }
        File(app.filesDir, FILE_NAME).writeText(body.take(MAX_CHARS))
    }

    /** The report from the last crash, or null when the last run ended cleanly. */
    fun pending(context: Context): String? {
        val file = File(context.filesDir, FILE_NAME)
        return if (file.exists()) runCatching { file.readText() }.getOrNull() else null
    }

    fun clear(context: Context) {
        File(context.filesDir, FILE_NAME).delete()
    }
}
