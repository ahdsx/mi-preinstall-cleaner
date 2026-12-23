package com.eynnzerr.telemetrycleaner.data.preferences

import android.content.Context
import android.os.Build
import com.eynnzerr.telemetrycleaner.BuildConfig
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * Local-only error log for failed package operations. Stored in the app-private
 * directory, capped at the most recent [MAX_ENTRIES] entries, never uploaded
 * automatically. Contains no account, phone number, IMEI or location data.
 */
internal object ErrorLogStore {
    private const val MAX_ENTRIES = 200
    private const val SEPARATOR = "\n---\n"

    private fun file(context: Context): File = File(context.filesDir, "error-log.txt")

    @Synchronized
    fun append(context: Context, operation: String, packageName: String, detail: String) {
        runCatching {
            val time = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US).format(Date())
            val entry = buildString {
                append("时间：").append(time).append('\n')
                append("操作：").append(operation).append('\n')
                append("包名：").append(packageName).append('\n')
                append("设备：").append(Build.MANUFACTURER).append(' ').append(Build.MODEL)
                    .append("，Android ").append(Build.VERSION.RELEASE)
                    .append("（SDK ").append(Build.VERSION.SDK_INT).append("）\n")
                append("App版本：").append(BuildConfig.VERSION_NAME).append('\n')
                append("错误：").append(detail.trim())
            }
            val existing = read(context)
            val previous = if (existing.isBlank()) emptyList() else existing.split(SEPARATOR)
            // De-duplicate: identical operation/package/error within 10 minutes is logged once.
            val signature = operation + "|" + packageName + "|" + detail.trim().take(200)
            val recentDuplicate = previous.takeLast(20).any {
                it.contains("操作：" + operation) && it.contains("包名：" + packageName) &&
                    it.contains(detail.trim().take(80)) &&
                    (System.currentTimeMillis() - parseTime(it)) in 0..600_000
            }
            if (recentDuplicate && signature.isNotEmpty()) return@runCatching
            val entries = previous + entry
            file(context).writeText(entries.takeLast(MAX_ENTRIES).joinToString(SEPARATOR))
        }
    }

    /** Parsed entries, newest first, for the recent-records list. */
    fun entries(context: Context): List<String> =
        read(context).takeIf { it.isNotBlank() }?.split(SEPARATOR)?.reversed().orEmpty()

    private fun parseTime(entry: String): Long = runCatching {
        SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.US)
            .parse(entry.lineSequence().first().removePrefix("时间："))?.time ?: 0L
    }.getOrDefault(0L)

    fun read(context: Context): String = runCatching {
        file(context).takeIf { it.exists() }?.readText().orEmpty()
    }.getOrDefault("")

    @Synchronized
    fun clear(context: Context) {
        runCatching { file(context).delete() }
    }
}
