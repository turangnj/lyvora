package app.lyvora.music

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URLEncoder
import java.net.URL

data class TimedLyricLine(val timeMs: Long, val text: String)
data class LyricsDocument(val lines: List<TimedLyricLine>, val source: String, val synced: Boolean)

object LyricsRepository {
    private const val gateway = "http://127.0.0.1:8787/v1/lyrics"
    private val memoryCache = LinkedHashMap<String, LyricsDocument>(32, .75f, true)

    suspend fun get(track: String, artist: String, duration: Int = 228): LyricsDocument = withContext(Dispatchers.IO) {
        val key = "${track.lowercase()}|${artist.lowercase()}|$duration"
        synchronized(memoryCache) { memoryCache[key] }?.let { return@withContext it }

        val remote = runCatching { requestGateway(track, artist, duration) }.getOrNull()
        val result = remote?.takeIf { it.lines.isNotEmpty() } ?: demoLyrics()
        synchronized(memoryCache) {
            memoryCache[key] = result
            while (memoryCache.size > 32) memoryCache.remove(memoryCache.keys.first())
        }
        result
    }

    private fun requestGateway(track: String, artist: String, duration: Int): LyricsDocument? {
        val query = "track=${encode(track)}&artist=${encode(artist)}&duration=$duration"
        val connection = URL("$gateway?$query").openConnection() as HttpURLConnection
        connection.connectTimeout = 3500
        connection.readTimeout = 6000
        connection.setRequestProperty("Accept", "application/json")
        connection.setRequestProperty("User-Agent", "LYVORA-Android/0.1")
        return try {
            if (connection.responseCode != 200) return null
            val root = JSONObject(connection.inputStream.bufferedReader().use { it.readText() }).getJSONObject("data")
            val synced = root.optString("syncedLyrics").takeIf { it.isNotBlank() && it != "null" }
            val plain = root.optString("plainLyrics").takeIf { it.isNotBlank() && it != "null" }
            when {
                synced != null -> LyricsDocument(parseLrc(synced), root.optString("source", "LRCLIB"), true)
                plain != null -> LyricsDocument(plain.lines().filter { it.isNotBlank() }.mapIndexed { index, line -> TimedLyricLine(index * 4200L, line) }, root.optString("source", "LRCLIB"), false)
                else -> null
            }
        } finally {
            connection.disconnect()
        }
    }

    private fun parseLrc(value: String): List<TimedLyricLine> {
        val timestamp = Regex("\\[(\\d{1,2}):(\\d{2})(?:[.:](\\d{1,3}))?]")
        return value.lineSequence().mapNotNull { row ->
            val match = timestamp.find(row) ?: return@mapNotNull null
            val fraction = match.groupValues[3].padEnd(3, '0').take(3).toLongOrNull() ?: 0L
            val millis = match.groupValues[1].toLong() * 60_000 + match.groupValues[2].toLong() * 1000 + fraction
            row.substring(match.range.last + 1).trim().takeIf { it.isNotEmpty() }?.let { TimedLyricLine(millis, it) }
        }.sortedBy { it.timeMs }.toList()
    }

    private fun encode(value: String) = URLEncoder.encode(value, Charsets.UTF_8.name())

    private fun demoLyrics() = LyricsDocument(
        listOf(
            TimedLyricLine(0, "Past the edge of silence"),
            TimedLyricLine(4200, "I found a light"),
            TimedLyricLine(7000, "that moves with me"),
            TimedLyricLine(10600, "Every shadow turns to color"),
            TimedLyricLine(14800, "when the night begins to breathe"),
            TimedLyricLine(19400, "We are echoes in the violet"),
            TimedLyricLine(23600, "falling upward through the sound"),
            TimedLyricLine(28200, "Nothing here can hold us down")
        ),
        source = "LYVORA DEMO",
        synced = true
    )
}
