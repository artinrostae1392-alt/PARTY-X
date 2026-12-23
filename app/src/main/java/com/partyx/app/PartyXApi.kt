package com.partyx.app

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import org.json.JSONObject
import org.json.JSONArray
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.delay

object PartyXApi {
    private const val PREFS = "partyx_settings"
    private const val KEY_SELECTED = "server_url"
    private const val KEY_PERSONAL_ENDPOINTS = "personal_endpoints"
    private const val KEY_BLOCKED_ENDPOINTS = "blocked_endpoints"
    private const val KEY_OFFICIAL_ENDPOINTS = "official_endpoints"

    private fun prefs(context: Context) = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
    private fun normalize(value: String): String = value.trim().trimEnd('/')

    fun server(context: Context): String = normalize(prefs(context).getString(KEY_SELECTED, "http://127.0.0.1:8787") ?: "http://127.0.0.1:8787")
    fun saveServer(context: Context, value: String) { prefs(context).edit().putString(KEY_SELECTED, normalize(value)).apply() }

    fun personalEndpoints(context: Context): List<String> {
        val raw = prefs(context).getString(KEY_PERSONAL_ENDPOINTS, "[]") ?: "[]"
        return try {
            val a = JSONArray(raw)
            (0 until a.length()).map { normalize(a.optString(it)) }.filter { it.startsWith("http://") || it.startsWith("https://") }.distinct()
        } catch (_: Exception) { emptyList() }
    }

    fun officialEndpoints(context: Context): List<String> {
        val raw = prefs(context).getString(KEY_OFFICIAL_ENDPOINTS, "[]") ?: "[]"
        return try {
            val a = JSONArray(raw)
            (0 until a.length()).map { normalize(a.optString(it)) }
                .filter { (it.startsWith("http://") || it.startsWith("https://")) && it.length >= 12 }
                .distinct()
        } catch (_: Exception) { emptyList() }
    }

    private suspend fun refreshOfficialEndpoints(context: Context, source: String = server(context)) = withContext(Dispatchers.IO) {
        var connection: HttpURLConnection? = null
        try {
            connection = (URL(normalize(source) + "/api/endpoints").openConnection() as HttpURLConnection).apply {
                connectTimeout = 1800
                readTimeout = 1800
                requestMethod = "GET"
                setRequestProperty("Accept", "application/json")
            }
            if (connection.responseCode in 200..299) {
                val json = JSONObject(connection.inputStream.bufferedReader().use { it.readText() })
                val array = json.optJSONArray("endpoints") ?: JSONArray()
                val cleaned = (0 until array.length()).map { normalize(array.optString(it)) }
                    .filter { (it.startsWith("http://") || it.startsWith("https://")) && it.length >= 12 }
                    .distinct()
                prefs(context).edit().putString(KEY_OFFICIAL_ENDPOINTS, JSONArray(cleaned).toString()).apply()
            }
        } catch (_: Exception) {
            // Keep the last known official list for failover when the primary server is offline.
        } finally {
            connection?.disconnect()
        }
    }

    fun blockedEndpoints(context: Context): Set<String> {
        val raw = prefs(context).getString(KEY_BLOCKED_ENDPOINTS, "[]") ?: "[]"
        return try {
            val a = JSONArray(raw)
            (0 until a.length()).map { normalize(a.optString(it)) }.toSet()
        } catch (_: Exception) { emptySet() }
    }

    fun addPersonalEndpoint(context: Context, value: String): Boolean {
        val endpoint = normalize(value)
        if (!(endpoint.startsWith("http://") || endpoint.startsWith("https://")) || endpoint.length < 12) return false
        val list = (personalEndpoints(context) + endpoint).distinct()
        prefs(context).edit().putString(KEY_PERSONAL_ENDPOINTS, JSONArray(list).toString()).apply()
        return true
    }

    fun removePersonalEndpoint(context: Context, value: String) {
        val endpoint = normalize(value)
        val list = personalEndpoints(context).filterNot { it == endpoint }
        val blocked = blockedEndpoints(context) - endpoint
        prefs(context).edit()
            .putString(KEY_PERSONAL_ENDPOINTS, JSONArray(list).toString())
            .putString(KEY_BLOCKED_ENDPOINTS, JSONArray(blocked.toList()).toString())
            .apply()
        if (server(context) == endpoint) {
            val next = (list - blocked).firstOrNull()
            if (next != null) saveServer(context, next)
        }
    }

    fun setEndpointBlocked(context: Context, value: String, blocked: Boolean) {
        val endpoint = normalize(value)
        val set = blockedEndpoints(context).toMutableSet()
        if (blocked) set.add(endpoint) else set.remove(endpoint)
        prefs(context).edit().putString(KEY_BLOCKED_ENDPOINTS, JSONArray(set.toList()).toString()).apply()
        if (blocked && server(context) == endpoint) {
            val next = (candidateEndpoints(context).filterNot { it == endpoint }).firstOrNull()
            if (next != null) saveServer(context, next)
        }
    }

    fun candidateEndpoints(context: Context): List<String> {
        val blocked = blockedEndpoints(context)
        return (listOf(server(context)) + officialEndpoints(context) + personalEndpoints(context)).map(::normalize).distinct().filter { it !in blocked }
    }

    suspend fun probeEndpoint(endpointInput: String): Boolean = withContext(Dispatchers.IO) {
        val endpoint = normalize(endpointInput)
        try {
            val connection = (URL("$endpoint/health").openConnection() as HttpURLConnection).apply {
                connectTimeout = 2200
                readTimeout = 2200
                requestMethod = "GET"
            }
            try { connection.responseCode in 200..299 } finally { connection.disconnect() }
        } catch (_: Exception) { false }
    }

    suspend fun selectFirstWorkingEndpoint(context: Context): String? = withContext(Dispatchers.IO) {
        // First refresh the full official list from the currently selected address.
        // Then probe every saved/official candidate instead of trusting only the
        // address shown in the connection field.
        refreshOfficialEndpoints(context)
        val endpoints = candidateEndpoints(context)
        for (endpoint in endpoints) {
            var healthOk = false
            var configOk = false
            try {
                val health = (URL("$endpoint/health").openConnection() as HttpURLConnection).apply {
                    connectTimeout = 1800
                    readTimeout = 1800
                    requestMethod = "GET"
                }
                try { healthOk = health.responseCode in 200..299 } finally { health.disconnect() }
                if (!healthOk) continue

                // A live web server is not necessarily a working PARTY X server.
                // Verify its game API before switching the selected endpoint.
                val config = (URL("$endpoint/api/config").openConnection() as HttpURLConnection).apply {
                    connectTimeout = 2200
                    readTimeout = 2200
                    requestMethod = "GET"
                    setRequestProperty("Accept", "application/json")
                }
                try {
                    if (config.responseCode in 200..299) {
                        val body = config.inputStream.bufferedReader().use { it.readText() }
                        configOk = body.isNotBlank() && body.trim().startsWith("{")
                    }
                } finally { config.disconnect() }
            } catch (_: Exception) {
                configOk = false
            }
            if (healthOk && configOk) {
                saveServer(context, endpoint)
                // Refresh the official list from the endpoint that actually works.
                refreshOfficialEndpoints(context, endpoint)
                return@withContext endpoint
            }
        }
        null
    }

    fun isLightTheme(context: Context): Boolean = prefs(context).getBoolean("light_theme", true)
    fun saveLightTheme(context: Context, enabled: Boolean) { prefs(context).edit().putBoolean("light_theme", enabled).apply() }
    fun isMusicEnabled(context: Context): Boolean = prefs(context).getBoolean("music_enabled", true)
    fun saveMusicEnabled(context: Context, enabled: Boolean) { prefs(context).edit().putBoolean("music_enabled", enabled).apply() }
    fun musicVolume(context: Context): Float = prefs(context).getFloat("music_volume", 0.20f).coerceIn(0f, 1f)
    fun saveMusicVolume(context: Context, value: Float) { prefs(context).edit().putFloat("music_volume", value.coerceIn(0f, 1f)).apply() }
    fun areSoundEffectsEnabled(context: Context): Boolean = prefs(context).getBoolean("sound_effects_enabled", true)
    fun saveSoundEffectsEnabled(context: Context, enabled: Boolean) { prefs(context).edit().putBoolean("sound_effects_enabled", enabled).apply() }
    fun soundEffectsVolume(context: Context): Float = prefs(context).getFloat("sound_effects_volume", 0.65f).coerceIn(0f, 1f)
    fun saveSoundEffectsVolume(context: Context, value: Float) { prefs(context).edit().putFloat("sound_effects_volume", value.coerceIn(0f, 1f)).apply() }
    fun areVisualEffectsEnabled(context: Context): Boolean = prefs(context).getBoolean("visual_effects_enabled", true)
    fun saveVisualEffectsEnabled(context: Context, enabled: Boolean) { prefs(context).edit().putBoolean("visual_effects_enabled", enabled).apply() }
    fun performanceLevel(context: Context): Int = prefs(context).getInt("performance_level", 3).coerceIn(1, 5)
    fun savePerformanceLevel(context: Context, value: Int) { prefs(context).edit().putInt("performance_level", value.coerceIn(1, 5)).apply() }
    fun gamePollIntervalMs(context: Context): Long = when (performanceLevel(context)) { 1 -> 2000L; 2 -> 1500L; 3 -> 1100L; 4 -> 850L; else -> 650L }
    fun connectionHint(context: Context): String {
        return try {
            val manager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as ConnectivityManager
            val connected = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                val network = manager.activeNetwork
                val caps = network?.let { manager.getNetworkCapabilities(it) }
                caps?.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET) == true &&
                    caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)
            } else {
                @Suppress("DEPRECATION")
                manager.activeNetworkInfo?.isConnected == true
            }
            if (!connected) "اینترنت ضعیف یا خاموش است؛ اتصال اینترنت را بررسی کن."
            else "ارتباط با همه آدرس‌های سرور برقرار نشد؛ آدرس‌ها یا روشن بودن سرور را بررسی کن."
        } catch (_: Exception) {
            "ارتباط با سرور برقرار نبود؛ اتصال اینترنت و روشن بودن سرور را بررسی کن."
        }
    }
    fun username(context: Context): String = prefs(context).getString("username", "") ?: ""
    fun token(context: Context): String = prefs(context).getString("session_token", "") ?: ""
    fun saveSession(context: Context, username: String, token: String) {
        prefs(context).edit().putString("username", username).putString("session_token", token).apply()
    }
    fun clearSession(context: Context) { prefs(context).edit().remove("username").remove("session_token").apply() }

    suspend fun authenticate(context: Context, path: String, data: JSONObject): JSONObject = requestInternal(context, path, data, false)
    suspend fun request(context: Context, path: String, data: JSONObject? = null): JSONObject = requestInternal(context, path, data, true)

    private suspend fun requestInternal(context: Context, path: String, data: JSONObject?, authenticated: Boolean): JSONObject = withContext(Dispatchers.IO) {
        if (authenticated && token(context).isBlank()) {
            clearSession(context)
            return@withContext JSONObject().put("error", "unauthorized")
        }
        var lastError: Exception? = null
        var unauthorizedResult: String? = null
        // Live match traffic should fail over quickly instead of spending several
        // long retry rounds on an unavailable phone-hosted endpoint.
        val realtimeGameRequest = path.startsWith("/api/game/")
        val retryRounds = if (realtimeGameRequest) 1 else 3
        repeat(retryRounds) { round ->
            val endpoints = candidateEndpoints(context)
            for (endpoint in endpoints) {
                var connection: HttpURLConnection? = null
                try {
                    connection = (URL(endpoint + path).openConnection() as HttpURLConnection).apply {
                        connectTimeout = if (realtimeGameRequest) 1800 else 4500
                        readTimeout = if (realtimeGameRequest) 2800 else 5500
                        requestMethod = if (data == null) "GET" else "POST"
                        setRequestProperty("Accept", "application/json")
                        if (authenticated && token(context).isNotBlank()) setRequestProperty("Authorization", "Bearer " + token(context))
                        if (data != null) {
                            doOutput = true
                            setRequestProperty("Content-Type", "application/json; charset=utf-8")
                            outputStream.use { it.write(data.toString().toByteArray(Charsets.UTF_8)) }
                        }
                    }
                    val status = connection.responseCode
                    val stream = if (status in 200..299) connection.inputStream else connection.errorStream
                    val result = stream?.bufferedReader()?.use { it.readText() } ?: "{}"
                    if (authenticated && status == HttpURLConnection.HTTP_UNAUTHORIZED) {
                        // A reachable endpoint may be an old phone/IP instance. Try every
                        // saved endpoint before deciding that this account session is invalid.
                        unauthorizedResult = result
                        continue
                    }
                    if (status in 200..299) {
                        saveServer(context, endpoint)
                        if (path == "/api/profile" || path == "/api/config") refreshOfficialEndpoints(context, endpoint)
                    }
                    return@withContext JSONObject(result)
                } catch (e: Exception) {
                    lastError = e
                } finally {
                    connection?.disconnect()
                }
            }
            // Non-game requests may refresh endpoint discovery and retry.
            // Live game requests leave recovery to the match screen, avoiding a long
            // stall on every polling tick when the host is offline.
            if (!realtimeGameRequest) {
                for (source in endpoints) refreshOfficialEndpoints(context, source)
                if (round < retryRounds - 1) delay(250L * (round + 1))
            }
        }
        if (unauthorizedResult != null) {
            clearSession(context)
            return@withContext JSONObject(unauthorizedResult!!)
        }
        throw (lastError ?: IllegalStateException("No available server endpoint"))
    }
}
