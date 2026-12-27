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

data class PlayerCloudSync(
    val normalScore: Int,
    val hardScore: Int,
    val playerName: String?,
)

/**
 * Global leaderboard backed by Firebase Realtime Database (free-forever Spark plan) via REST API.
 * - Uses a privacy-hashed reinstall-persistent playerId (SHA-256 of app-scoped ANDROID_ID) so
 *   uninstalling & reinstalling still maps to the same player entry.
 * - Enforces case-insensitive unique usernames via /usernames/<lowercaseName> = "<playerId>"
 *   both client-side and server-side in Firebase Rules (prevents name copying / impersonation).
 * - Maintains separate Normal (/leaderboard) and Hard (/leaderboard_hard) leaderboards.
 */
class LeaderboardRepository(
    private val preferences: GamePreferences,
    firebaseDatabaseUrl: String,
) {
    private val normalizedBaseUrl: String = firebaseDatabaseUrl.trim().trimEnd('/')

    val isCloudConfigured: Boolean
        get() = isFirebaseUrlConfigured(normalizedBaseUrl)

    private class HttpStatusException(val statusCode: Int) : IllegalStateException("HTTP $statusCode")

    /**
     * Silently recovers this device's existing cloud scores & reserved username on startup
     * (including right after an uninstall + reinstall).
     */
    suspend fun syncCurrentPlayerFromCloud(): PlayerCloudSync? = withContext(Dispatchers.IO) {
        if (!isCloudConfigured) return@withContext null
        return@withContext try {
            val playerId = preferences.playerId
            val normalRaw = httpGet("$normalizedBaseUrl/leaderboard/$playerId.json")
            val hardRaw = httpGet("$normalizedBaseUrl/leaderboard_hard/$playerId.json")
            val normalEntry = parseSingleEntryJson(playerId, normalRaw)
            val hardEntry = parseSingleEntryJson(playerId, hardRaw)

            val normalScore = normalEntry?.score ?: 0
            val hardScore = hardEntry?.score ?: 0
            preferences.lastUploadedLeaderboardScore = normalScore
            preferences.lastUploadedHardLeaderboardScore = hardScore

            val recoveredName = normalEntry?.name?.takeIf { it.isNotBlank() }
                ?: hardEntry?.name?.takeIf { it.isNotBlank() }
            if (preferences.playerName.isBlank() && recoveredName != null) {
                preferences.playerName = recoveredName
            }

            PlayerCloudSync(
                normalScore = normalScore,
                hardScore = hardScore,
                playerName = recoveredName,
            )
        } catch (_: Exception) {
            null
        }
    }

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
        } catch (_: Exception) {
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
            val nameKey = cleanName.lowercase()
            val now = System.currentTimeMillis()
            val node = if (isHardMode) "leaderboard_hard" else "leaderboard"

            if (!isCloudConfigured) {
                val existingLocal = parseEntriesJson(preferences.localLeaderboardJson) +
                    parseEntriesJson(preferences.localHardLeaderboardJson)
                val takenByOther = existingLocal.any {
                    it.playerId != playerId && it.name.equals(cleanName, ignoreCase = true)
                }
                if (takenByOther) {
                    return@withContext Result.failure(
                        IllegalArgumentException("Name \"$cleanName\" is already taken! Try another.")
                    )
                }

                preferences.playerName = cleanName
                upsertLocalEntry(
                    entry = LeaderboardEntry(
                        playerId = playerId,
                        name = cleanName,
                        score = score,
                        updatedAt = now,
                    ),
                    isHardMode = isHardMode,
                )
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

            // Step 1: Reserve / verify unique username case-insensitively at /usernames/<lowercaseName>
            try {
                val ownerRaw = httpGet("$normalizedBaseUrl/usernames/$nameKey.json")
                val existingOwner = parseJsonStringValue(ownerRaw)
                if (existingOwner != null && existingOwner != playerId) {
                    return@withContext Result.failure(
                        IllegalArgumentException("Name \"$cleanName\" is already taken! Try another.")
                    )
                }
                if (existingOwner == null) {
                    httpPut("$normalizedBaseUrl/usernames/$nameKey.json", "\"$playerId\"")
                }
            } catch (e: HttpStatusException) {
                if (e.statusCode == 401 || e.statusCode == 403) {
                    return@withContext Result.failure(
                        IllegalArgumentException("Name \"$cleanName\" is already taken! Try another.")
                    )
                }
                return@withContext Result.failure(
                    Exception("Upload failed. Check your internet connection.", e)
                )
            } catch (e: Exception) {
                return@withContext Result.failure(
                    Exception("Upload failed. Check your internet connection.", e)
                )
            }

            // Step 2: Write/replace player's score entry on the chosen mode leaderboard
            try {
                val payload = JSONObject().apply {
                    put("name", cleanName)
                    put("score", score)
                    put("updatedAt", now)
                }.toString()

                val endpoint = "$normalizedBaseUrl/$node/$playerId.json"
                httpPut(endpoint, payload)

                preferences.playerName = cleanName
                upsertLocalEntry(
                    entry = LeaderboardEntry(
                        playerId = playerId,
                        name = cleanName,
                        score = score,
                        updatedAt = now,
                    ),
                    isHardMode = isHardMode,
                )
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
            } catch (e: HttpStatusException) {
                if (e.statusCode == 401 || e.statusCode == 403) {
                    // Check if server rejected because an equal/higher score already exists (e.g., after reinstall)
                    val existing = runCatching {
                        parseSingleEntryJson(playerId, httpGet("$normalizedBaseUrl/$node/$playerId.json"))
                    }.getOrNull()
                    if (existing != null && existing.score >= score) {
                        if (isHardMode) {
                            preferences.lastUploadedHardLeaderboardScore = existing.score
                        } else {
                            preferences.lastUploadedLeaderboardScore = existing.score
                        }
                        return@withContext Result.failure(
                            IllegalArgumentException("Your leaderboard score (${existing.score}) is already higher!")
                        )
                    }
                    return@withContext Result.failure(
                        IllegalArgumentException("Upload rejected by server rules. Pick a unique name or update rules.")
                    )
                }
                Result.failure(Exception("Upload failed. Check your internet connection.", e))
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
                throw HttpStatusException(code)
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
                throw HttpStatusException(code)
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

        internal fun isFirebaseUrlConfigured(url: String): Boolean {
            val clean = url.trim().trimEnd('/')
            return clean.startsWith("https://") &&
                (clean.contains("firebaseio.com", ignoreCase = true) ||
                    clean.contains("firebasedatabase.app", ignoreCase = true))
        }

        /** Allows only ASCII letters (A-Z, a-z) and digits (0-9), capped at 15 characters. */
        fun sanitizePlayerName(raw: String): String =
            raw.filter { it in 'A'..'Z' || it in 'a'..'z' || it in '0'..'9' }
                .take(MAX_NAME_LENGTH)

        fun isValidPlayerName(name: String): Boolean =
            name.length in 1..MAX_NAME_LENGTH &&
                name.all { it in 'A'..'Z' || it in 'a'..'z' || it in '0'..'9' }

        internal fun parseJsonStringValue(raw: String): String? {
            val trimmed = raw.trim()
            if (trimmed.isEmpty() || trimmed == "null") return null
            if (trimmed.length >= 2 && trimmed.first() == '"' && trimmed.last() == '"') {
                return trimmed.substring(1, trimmed.length - 1).takeIf { it.isNotEmpty() }
            }
            return null
        }

        internal fun parseSingleEntryJson(playerId: String, rawJson: String): LeaderboardEntry? {
            val trimmed = rawJson.trim()
            if (trimmed.isEmpty() || trimmed == "null" || !trimmed.startsWith("{")) return null
            val obj = runCatching { JSONObject(trimmed) }.getOrNull() ?: return null
            val name = sanitizePlayerName(obj.optString("name", ""))
            val score = obj.optInt("score", 0)
            val updatedAt = obj.optLong("updatedAt", 0L)
            return if (name.isNotEmpty() && score > 0) {
                LeaderboardEntry(
                    playerId = playerId,
                    name = name,
                    score = score,
                    updatedAt = updatedAt,
                )
            } else {
                null
            }
        }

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
