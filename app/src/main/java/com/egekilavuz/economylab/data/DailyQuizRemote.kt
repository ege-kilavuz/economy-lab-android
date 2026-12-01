package com.egekilavuz.economylab.data

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import java.io.File
import java.net.HttpURLConnection
import java.net.URL
import kotlin.random.Random

@Serializable
data class DailyQuizPayload(
    @SerialName("_version") val version: Int = 0,
    val months: Map<String, List<JsonDailyQuestion>> = emptyMap()
)

/** GitHub Pages üzerindeki günlük quiz verisini ayrıştırır. */
fun parseDailyQuizPayload(jsonText: String): DailyQuizPayload? {
    return try {
        val payload = Json { ignoreUnknownKeys = true }
            .decodeFromString<DailyQuizPayload>(jsonText)
        if (payload.months.isEmpty()) null else payload
    } catch (_: Exception) {
        null
    }
}

/**
 * Bir ayın havuzundan bugün için 5 soru seçer.
 * Daha önce görülen sorular mümkünse atlanır.
 */
fun pickDailyQuestions(
    pool: List<JsonDailyQuestion>,
    usedIds: Set<String>,
    monthKey: String,
    dayOfMonth: Int,
    count: Int = 5
): List<JsonDailyQuestion> {
    if (pool.isEmpty()) return emptyList()

    val rng = Random(monthKey.hashCode() * 31 + dayOfMonth)
    val unseen = pool.filter { it.id !in usedIds }
    val source = if (unseen.size >= count) unseen else pool
    return source.shuffled(rng).take(count)
}

/**
 * Günlük quiz verisini GitHub Pages'ten çeker.
 *
 * - Başarılı olursa cihazda `daily_quiz.json` olarak önbelleğe alır.
 * - Ağ yoksa/başarısızsa son önbelleği döndürür; o da yoksa uygulama
 *   APK içindeki `content.json` havuzuna düşer.
 */
object DailyQuizRemote {

    private const val ENDPOINT =
        "https://ege-kilavuz.github.io/economy-lab-android/daily_quiz.json"
    private const val CACHE_FILE = "daily_quiz.json"

    private val json = Json { ignoreUnknownKeys = true }

    fun loadCached(context: Context): DailyQuizPayload? {
        val file = File(context.filesDir, CACHE_FILE)
        if (!file.exists()) return null
        return try {
            val payload = json.decodeFromString<DailyQuizPayload>(file.readText())
            if (payload.months.isEmpty()) null else payload
        } catch (_: Exception) {
            file.delete()
            null
        }
    }

    fun refresh(context: Context, callback: (DailyQuizPayload?, String?) -> Unit) {
        GlobalScope.launch(Dispatchers.IO) {
            var result: DailyQuizPayload? = null
            var error: String? = null

            try {
                val connection = URL(ENDPOINT).openConnection() as HttpURLConnection
                connection.instanceFollowRedirects = true
                connection.connectTimeout = 8_000
                connection.readTimeout = 12_000
                connection.setRequestProperty("Accept", "application/json")
                connection.setRequestProperty("User-Agent", "economy-lab-android")

                if (connection.responseCode !in 200..299) {
                    throw IllegalStateException("HTTP ${connection.responseCode}")
                }

                val text = connection.inputStream.bufferedReader().use { it.readText() }
                val remote = parseDailyQuizPayload(text)
                if (remote == null) throw IllegalStateException("Geçersiz quiz verisi")

                val cached = loadCached(context)
                if (cached == null || remote.version >= cached.version) {
                    File(context.filesDir, CACHE_FILE).writeText(text)
                    result = remote
                } else {
                    result = cached
                }
            } catch (e: Exception) {
                error = e.localizedMessage ?: "Günlük quiz verisi alınamadı"
                result = loadCached(context)
            }

            withContext(Dispatchers.Main) {
                callback(result, error)
            }
        }
    }
}
