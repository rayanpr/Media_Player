package com.example.mediamodern.util

object LrcParser {
    data class LrcLine(val timestampMs: Long, val text: String)

    fun parse(lrcContent: String): List<LrcLine> {
        val lines = mutableListOf<LrcLine>()
        val regex = """\[(\d{2}):(\d{2})\.(\d{2,3})](.*)""".toRegex()
        lrcContent.lines().forEach { line ->
            regex.find(line)?.let { match ->
                val min = match.groupValues[1].toIntOrNull() ?: 0
                val sec = match.groupValues[2].toIntOrNull() ?: 0
                val msStr = match.groupValues[3].padEnd(3, '0').take(3)
                val ms = msStr.toIntOrNull() ?: 0
                val text = match.groupValues[4].trim()
                val totalMs = (min * 60 + sec) * 1000L + ms
                lines.add(LrcLine(totalMs, text))
            }
        }
        return lines.sortedBy { it.timestampMs }
    }
}
