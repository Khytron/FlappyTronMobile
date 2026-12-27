package com.khytron.flappytron.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

data class LeaderboardEntry(
    val playerId: String,
    val name: String,
    val score: Int,
    val updatedAt: Long,
)

data class LeaderboardFetchResult(
    val entries: List<LeaderboardEntry>,
    val isGlobalCloud: Boolean,
    val errorMessage: String? = null,
)

/**
 * Global leaderboard backed by Firebase Realtime Database (free-forever Spark plan) via REST API.
 * Uses each install's stable playerId as the record key so uploading a new PB automatically
 * replaces that player's previous leaderboard entry instead of creating duplicates.
 * Falls back gracefully to local storage until firebase_leaderboard_url is configured.
 */
class LeaderboardRepository(
    private val preferences: GamePreferences,
    firebaseDatabaseUrl: String,
) {
    private val normalizedBaseUrl: String = firebaseDatabaseUrl.trim().trimEnd('/')

    val isCloudConfigured: Boolean
        get() = normalizedBaseUrl.startsWith("https://") &&
            (normalizedBaseUrl.contains("firebaseio.com", ignoreCase = true) ||
                normalizedBaseUrl.contains("firebasedatabase.app", ignoreCase = true))

    suspend fun fetchTopScores(
        isHardMode: Boolean = false,
        limit: Int = 50,
    ): LeaderboardFetchResult = withContext(Dispatchers.IO) {
        val localJson = if (isHardMode) preferences.localHardLeaderboardJson else preferences.localLeaderboardJson
        val node = if (isHardMode) "leaderboard_hard" else "leaderboard"

        if (!isCloudConfigured) {
            return@withContext LeaderboardFetchResult(
                entries = parseEntriesJson(localJson).take(limit),
                isGlobalCloud = false,
            )
        }

        try {
            val endpoint = "$normalizedBaseUrl/$node.json?orderBy=%22score%22&limitToLast=$limit"
            val responseText = httpGet(endpoint)
            val entries = parseEntriesJson(responseText).take(limit)
            val myScore = entries.firstOrNull { it.playerId == preferences.playerId }?.score
            if (isHardMode) {
                if (myScore != null) {
                    preferences.lastUploadedHardLeaderboardScore = myScore
                } else if (entries.size < limit) {
                    preferences.lastUploadedHardLeaderboardScore = 0
                }
            } else {
                if (myScore != null) {
                    preferences.lastUploadedLeaderboardScore = myScore
                } else if (entries.size < limit) {
                    preferences.lastUploadedLeaderboardScore = 0
                }
            }
            LeaderboardFetchResult(
                entries = entries,
                isGlobalCloud = true,
            )
        } catch (e: Exception) {
            LeaderboardFetchResult(
                entries = parseEntriesJson(localJson).take(limit),
                isGlobalCloud = false,
                errorMessage = "Offline — showing cached scores",
            )
        }
    }

    suspend fun uploadPersonalBest(
        rawName: String,
        score: Int,
        isHardMode: Boolean = false,
    ): Result<LeaderboardFetchResult> =
        withContext(Dispatchers.IO) {
            val cleanName = sanitizePlayerName(rawName)
            if (!isValidPlayerName(cleanName)) {
                return@withContext Result.failure(
                    IllegalArgumentException("Name must be 1–15 letters or numbers only.")
                )
            }
            if (score <= 0) {
                return@withContext Result.failure(
                    IllegalArgumentException("Score must be greater than 0 to upload.")
                )
            }

            val playerId = preferences.playerId
            val now = System.currentTimeMillis()
            preferences.playerName = cleanName

            // Always upsert into local cache by playerId (replaces previous entry in that mode)
            upsertLocalEntry(
                entry = LeaderboardEntry(
                    playerId = playerId,
                    name = cleanName,
                    score = score,
                    updatedAt = now,
                ),
                isHardMode = isHardMode,
            )

            val node = if (isHardMode) "leaderboard_hard" else "leaderboard"
            if (!isCloudConfigured) {
                if (isHardMode) {
                    if (score > preferences.lastUploadedHardLeaderboardScore) {
                        preferences.lastUploadedHardLeaderboardScore = score
                    }
                } else {
                    if (score > preferences.lastUploadedLeaderboardScore) {
                        preferences.lastUploadedLeaderboardScore = score
                    }
                }
                val updatedLocal = if (isHardMode) preferences.localHardLeaderboardJson else preferences.localLeaderboardJson
                return@withContext Result.success(
                    LeaderboardFetchResult(
                        entries = parseEntriesJson(updatedLocal),
                        isGlobalCloud = false,
                    )
                )
            }

            try {
                val payload = JSONObject().apply {
                    put("name", cleanName)
                    put("score", score)
                    put("updatedAt", now)
                }.toString()

                // PUT to /leaderboard[_hard]/<playerId>.json replaces this player's old entry cleanly
                val endpoint = "$normalizedBaseUrl/$node/$playerId.json"
                httpPut(endpoint, payload)
                if (isHardMode) {
                    if (score > preferences.lastUploadedHardLeaderboardScore) {
                        preferences.lastUploadedHardLeaderboardScore = score
                    }
                } else {
                    if (score > preferences.lastUploadedLeaderboardScore) {
                        preferences.lastUploadedLeaderboardScore = score
                    }
                }
                Result.success(fetchTopScores(isHardMode = isHardMode))
            } catch (e: Exception) {
                Result.failure(Exception("Upload failed. Check your internet connection.", e))
            }
        }

    private fun upsertLocalEntry(entry: LeaderboardEntry, isHardMode: Boolean) {
        val currentJson = if (isHardMode) preferences.localHardLeaderboardJson else preferences.localLeaderboardJson
        val root = runCatching { JSONObject(currentJson) }
            .getOrDefault(JSONObject())
        root.put(
            entry.playerId,
            JSONObject().apply {
                put("name", entry.name)
                put("score", entry.score)
                put("updatedAt", entry.updatedAt)
            },
        )
        if (isHardMode) {
            preferences.localHardLeaderboardJson = root.toString()
        } else {
            preferences.localLeaderboardJson = root.toString()
        }
    }

    private fun httpGet(urlString: String): String {
        val conn = (URL(urlString).openConnection() as HttpURLConnection).apply {
            requestMethod = "GET"
            connectTimeout = 7000
            readTimeout = 7000
        }
        try {
            val code = conn.responseCode
            if (code !in 200..299) {
                throw IllegalStateException("HTTP $code")
            }
            BufferedReader(InputStreamReader(conn.inputStream)).use { reader ->
                return reader.readText()
            }
        } finally {
            conn.disconnect()
        }
    }

    private fun httpPut(urlString: String, jsonBody: String): String {
        val conn = (URL(urlString).openConnection() as HttpURLConnection).apply {
            requestMethod = "PUT"
            doOutput = true
            connectTimeout = 7000
            readTimeout = 7000
            setRequestProperty("Content-Type", "application/json; charset=UTF-8")
        }
        try {
            OutputStreamWriter(conn.outputStream, Charsets.UTF_8).use { writer ->
                writer.write(jsonBody)
            }
            val code = conn.responseCode
            if (code !in 200..299) {
                throw IllegalStateException("HTTP $code")
            }
            BufferedReader(InputStreamReader(conn.inputStream)).use { reader ->
                return reader.readText()
            }
        } finally {
            conn.disconnect()
        }
    }

    companion object {
        const val MAX_NAME_LENGTH = 15

        /** Allows only ASCII letters (A-Z, a-z) and digits (0-9), capped at 15 characters. */
        fun sanitizePlayerName(raw: String): String =
            raw.filter { it in 'A'..'Z' || it in 'a'..'z' || it in '0'..'9' }
                .take(MAX_NAME_LENGTH)

        fun isValidPlayerName(name: String): Boolean =
            name.length in 1..MAX_NAME_LENGTH &&
                name.all { it in 'A'..'Z' || it in 'a'..'z' || it in '0'..'9' }

        fun parseEntriesJson(rawJson: String): List<LeaderboardEntry> {
            val trimmed = rawJson.trim()
            if (trimmed.isEmpty() || trimmed == "null" || !trimmed.startsWith("{")) {
                return emptyList()
            }
            val root = runCatching { JSONObject(trimmed) }.getOrNull() ?: return emptyList()
            val results = mutableListOf<LeaderboardEntry>()
            val keys = root.keys()
            while (keys.hasNext()) {
                val playerId = keys.next()
                val obj = root.optJSONObject(playerId) ?: continue
                val name = sanitizePlayerName(obj.optString("name", ""))
                val score = obj.optInt("score", 0)
                val updatedAt = obj.optLong("updatedAt", 0L)
                if (name.isNotEmpty() && score > 0) {
                    results.add(
                        LeaderboardEntry(
                            playerId = playerId,
                            name = name,
                            score = score,
                            updatedAt = updatedAt,
                        )
                    )
                }
            }
            return results.sortedWith(
                compareByDescending<LeaderboardEntry> { it.score }
                    .thenBy { it.updatedAt }
            )
        }
    }
}
