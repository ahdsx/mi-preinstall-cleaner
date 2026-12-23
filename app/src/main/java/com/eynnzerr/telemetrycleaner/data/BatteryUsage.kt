package com.eynnzerr.telemetrycleaner.data

/**
 * Measured on-device battery usage for one package, parsed from the system's
 * batterystats dump (statistics since last charge). All values are system
 * estimates; any field may be missing when the OEM dump does not provide it.
 * Nothing here is uploaded or logged.
 */
internal data class MeasuredUsage(
    val milliAmpHours: Double? = null,
    val cpuMillis: Long? = null,
    val wakeLockMillis: Long? = null,
) {
    val hasData: Boolean
        get() = (milliAmpHours ?: 0.0) > 0.0 || (cpuMillis ?: 0L) > 0L || (wakeLockMillis ?: 0L) > 0L
}

/**
 * Pure parser for `dumpsys batterystats --charged` output. Kept free of
 * Android APIs so it can be unit-tested on the JVM with sample dumps.
 *
 * Sources inside the dump:
 * - "Estimated power use (mAh):" section: per-package mAh estimate.
 * - Per-UID "Proc <name>:" blocks: CPU user+system time per process.
 * - Per-UID "Wake lock ...:" lines: attributed to a package only when the
 *   UID block contains processes of exactly one base package, so shared-UID
 *   wake time is never guessed onto the wrong app.
 */
internal object BatteryStatsParser {

    private val estimatedHeader = Regex("""^Estimated power use \(mAh\).*""")
    private val estimatedLine = Regex("""^\s{2,}([A-Za-z][\w.]*):\s*([\d.]+)\b.*""")
    private val uidHeader = Regex("""^\s{2}(u\d+a\d+|UID \d+|\d+):\s*$""")
    private val procLine = Regex("""^\s+Proc\s+([^\s:]+)(?::[^\s]*)?:\s*$""")
    private val cpuLine = Regex("""^\s+CPU:\s*(.+)$""")
    private val wakeLockLine = Regex("""^\s+Wake lock\s+.+?:\s*([0-9hmsd .]+?)(?:\s*\(|\s+(?:realtime|partial|full)\b|\s*$).*""")
    private val durationToken = Regex("""(\d+(?:\.\d+)?)\s*(ms|d|h|m|s)\b""")

    /** Parses batterystats lines into per-package measured usage. Unknown formats yield an empty map. */
    fun parse(lines: Sequence<String>): Map<String, MeasuredUsage> {
        val mah = mutableMapOf<String, Double>()
        val cpu = mutableMapOf<String, Long>()
        val wake = mutableMapOf<String, Long>()

        var inEstimated = false
        var currentProc: String? = null
        // Current UID block buffering for wake-lock attribution.
        var blockPackages = mutableSetOf<String>()
        var blockWakeMillis = 0L
        var inUidBlock = false

        fun flushBlock() {
            if (inUidBlock && blockWakeMillis > 0 && blockPackages.size == 1) {
                val pkg = blockPackages.single()
                wake[pkg] = (wake[pkg] ?: 0L) + blockWakeMillis
            }
            blockPackages = mutableSetOf()
            blockWakeMillis = 0L
            inUidBlock = false
        }

        for (line in lines) {
            when {
                estimatedHeader.matches(line.trim()) -> {
                    flushBlock()
                    inEstimated = true
                    currentProc = null
                    continue
                }
                inEstimated -> {
                    val match = estimatedLine.matchEntire(line)
                    if (match != null) {
                        val name = match.groupValues[1]
                        // Skip aggregate rows (Screen, Wifi, Capacity, ...) and UID rows;
                        // only dotted package names are attributable to a list entry.
                        if ('.' in name && !name.startsWith("u0a")) {
                            match.groupValues[2].toDoubleOrNull()?.let { value ->
                                if (value > 0.0) mah[name] = (mah[name] ?: 0.0) + value
                            }
                        }
                        continue
                    }
                    if (line.isBlank()) {
                        inEstimated = false
                        continue
                    }
                    // Non-matching indented lines inside the section are ignored;
                    // a non-indented line ends the section and falls through.
                    if (line.firstOrNull()?.isWhitespace() == true) continue
                    inEstimated = false
                }
            }

            if (uidHeader.matches(line)) {
                flushBlock()
                inUidBlock = true
                currentProc = null
                continue
            }
            // A new top-level section (no indent, ends with ':') ends the UID block.
            if (line.isNotEmpty() && !line.first().isWhitespace() && line.trimEnd().endsWith(":")) {
                flushBlock()
                currentProc = null
                continue
            }

            procLine.matchEntire(line)?.let { match ->
                val base = match.groupValues[1]
                currentProc = base
                if (inUidBlock && '.' in base) blockPackages += base
                return@let
            } ?: run {
                cpuLine.matchEntire(line)?.let { match ->
                    val pkg = currentProc
                    if (pkg != null && '.' in pkg) {
                        parseCpuMillis(match.groupValues[1])?.let { ms ->
                            if (ms > 0) cpu[pkg] = (cpu[pkg] ?: 0L) + ms
                        }
                    }
                    return@run
                }
                wakeLockLine.matchEntire(line)?.let { match ->
                    if (inUidBlock) {
                        parseDurationMillis(match.groupValues[1])?.let { blockWakeMillis += it }
                    }
                }
            }
        }
        flushBlock()

        val packages = mah.keys + cpu.keys + wake.keys
        return packages.associateWith { pkg ->
            MeasuredUsage(mah[pkg], cpu[pkg], wake[pkg])
        }.filterValues { it.hasData }
    }

    /** "12m 3s 400ms usr + 5m 0s sys = 17m 3s 400ms" -> total millis (the part after '=' if present). */
    internal fun parseCpuMillis(text: String): Long? {
        val total = text.substringAfterLast('=', "").trim()
        if (total.isNotEmpty()) parseDurationMillis(total)?.let { return it }
        // No total: sum usr + sys parts.
        val parts = text.split('+')
        if (parts.size < 2) return parseDurationMillis(text)
        var sum = 0L
        var found = false
        for (part in parts) {
            parseDurationMillis(part)?.let { sum += it; found = true }
        }
        return if (found) sum else null
    }

    /** Parses Android duration text such as "1h 2m 3s 400ms", "45s" or "300ms" into millis. */
    internal fun parseDurationMillis(text: String): Long? {
        var total = 0.0
        var found = false
        for (match in durationToken.findAll(text)) {
            val value = match.groupValues[1].toDoubleOrNull() ?: continue
            val factor = when (match.groupValues[2]) {
                "d" -> 86_400_000.0
                "h" -> 3_600_000.0
                "m" -> 60_000.0
                "s" -> 1_000.0
                else -> 1.0 // ms
            }
            total += value * factor
            found = true
        }
        return if (found) total.toLong() else null
    }
}
