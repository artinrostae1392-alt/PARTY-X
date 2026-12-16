package com.partyx.app

import android.content.Context
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.os.Build
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object PartyXApi {
    private const val PREFS = "partyx_settings"
    fun server(context: Context): String = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString("server_url", "http://127.0.0.1:8787")!!.trimEnd('/')
    fun saveServer(context: Context, value: String) { context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString("server_url", value.trim().trimEnd('/')).apply() }
    fun isLightTheme(context: Context): Boolean = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean("light_theme", false)
    fun saveLightTheme(context: Context, enabled: Boolean) { context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putBoolean("light_theme", enabled).apply() }
    fun isMusicEnabled(context: Context): Boolean = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getBoolean("music_enabled", true)
    fun saveMusicEnabled(context: Context, enabled: Boolean) { context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putBoolean("music_enabled", enabled).apply() }
    fun musicVolume(context: Context): Float = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getFloat("music_volume", 0.28f)
    fun saveMusicVolume(context: Context, value: Float) { context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putFloat("music_volume", value.coerceIn(0f, 1f)).apply() }
    fun performanceLevel(context: Context): Int = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getInt("performance_level", 3).coerceIn(1, 5)
    fun savePerformanceLevel(context: Context, value: Int) { context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putInt("performance_level", value.coerceIn(1, 5)).apply() }
    fun gamePollIntervalMs(context: Context): Long = when (performanceLevel(context)) { 1 -> 2500L; 2 -> 1800L; 3 -> 1200L; 4 -> 950L; else -> 750L }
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
            else "ارتباط با سرور برقرار نبود؛ ممکن است سرور خاموش یا در دسترس نباشد."
        } catch (_: Exception) {
            "ارتباط با سرور برقرار نبود؛ اتصال اینترنت و روشن بودن سرور را بررسی کن."
        }
    }
    fun username(context: Context): String = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString("username", "") ?: ""
    fun token(context: Context): String = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).getString("session_token", "") ?: ""
    fun saveSession(context: Context, username: String, token: String) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString("username", username).putString("session_token", token).apply()
    }
    fun clearSession(context: Context) { context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().remove("username").remove("session_token").apply() }
    suspend fun authenticate(context: Context, path: String, data: JSONObject): JSONObject = requestInternal(context, path, data, false)
    suspend fun request(context: Context, path: String, data: JSONObject? = null): JSONObject = requestInternal(context, path, data, true)
    private suspend fun requestInternal(context: Context, path: String, data: JSONObject?, authenticated: Boolean): JSONObject = withContext(Dispatchers.IO) {
        val connection = (URL(server(context) + path).openConnection() as HttpURLConnection).apply {
            connectTimeout = 5000; readTimeout = 5000
            requestMethod = if (data == null) "GET" else "POST"
            setRequestProperty("Accept", "application/json")
            if (authenticated && token(context).isNotBlank()) setRequestProperty("Authorization", "Bearer " + token(context))
            if (data != null) {
                doOutput = true; setRequestProperty("Content-Type", "application/json; charset=utf-8")
                outputStream.use { it.write(data.toString().toByteArray(Charsets.UTF_8)) }
            }
        }
        try {
            val stream = if (connection.responseCode in 200..299) connection.inputStream else connection.errorStream
            val result = stream?.bufferedReader()?.use { it.readText() } ?: "{}"
            JSONObject(result)
        } finally { connection.disconnect() }
    }
}