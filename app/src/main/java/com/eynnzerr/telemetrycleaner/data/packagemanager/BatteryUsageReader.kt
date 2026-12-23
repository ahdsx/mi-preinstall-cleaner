package com.eynnzerr.telemetrycleaner.data.packagemanager

import android.content.Context
import com.eynnzerr.telemetrycleaner.data.BatteryStatsParser
import com.eynnzerr.telemetrycleaner.data.MeasuredUsage
import com.eynnzerr.telemetrycleaner.data.preferences.ErrorLogStore
import java.util.concurrent.FutureTask
import java.util.concurrent.TimeUnit

/**
 * Reads measured battery usage (since last charge) through the authorized
 * Shizuku shell identity by streaming `dumpsys batterystats --charged`.
 * Data stays on the device: it is only shown in the list, never uploaded,
 * and never written into the error log. Any failure degrades to an empty
 * result (the type-based runtime badge remains) and is recorded locally.
 */
internal object BatteryUsageReader {

    private const val TIMEOUT_SECONDS = 25L
    private const val MAX_LINES = 2_000_000

    sealed interface Result {
        data class Loaded(val usage: Map<String, MeasuredUsage>) : Result
        data object Unavailable : Result
    }

    /** Blocking; call off the main thread. */
    fun read(context: Context): Result {
        val process = try {
            startShizukuProcess(arrayOf("/system/bin/dumpsys", "batterystats", "--charged"))
        } catch (failure: Exception) {
            ErrorLogStore.append(context, "读取实测耗电", "-", "Shizuku 未运行或未授权：$failure")
            return Result.Unavailable
        }
        val task = FutureTask {
            process.inputStream.bufferedReader().useLines { lines ->
                BatteryStatsParser.parse(lines.take(MAX_LINES))
            }
        }
        return try {
            Thread(task, "battery-usage-read").apply { isDaemon = true }.start()
            val usage = task.get(TIMEOUT_SECONDS, TimeUnit.SECONDS)
            val exit = runCatching { process.waitFor() }.getOrDefault(-1)
            if (usage.isEmpty() && exit != 0) {
                ErrorLogStore.append(context, "读取实测耗电", "-", "dumpsys batterystats 退出码 $exit，无可用数据")
                Result.Unavailable
            } else {
                Result.Loaded(usage)
            }
        } catch (failure: Exception) {
            ErrorLogStore.append(context, "读取实测耗电", "-", "读取或解析失败：$failure")
            Result.Unavailable
        } finally {
            task.cancel(true)
            runCatching { process.destroy() }
        }
    }
}
