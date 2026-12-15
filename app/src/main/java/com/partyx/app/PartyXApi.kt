package com.partyx.app

import android.content.Context
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

object PartyXApi {
    private const val PREFS = "partyx_settings"
    fun server(context: Context): String = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        .getString("server_url", "http://127.0.0.1:8787")!!.trimEnd('/')
    fun saveServer(context: Context, value: String) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString("server_url", value.trim().trimEnd('/')).apply()
    }
    fun username(context: Context): String = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        .getString("username", "Artin") ?: "Artin"
    fun saveUsername(context: Context, value: String) {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().putString("username", value.trim().take(24)).apply()
    }

    suspend fun request(context: Context, path: String, data: JSONObject? = null): JSONObject = withContext(Dispatchers.IO) {
        val connection = (URL(server(context) + path).openConnection() as HttpURLConnection).apply {
            connectTimeout = 6000
            readTimeout = 6000
            requestMethod = if (data == null) "GET" else "POST"
            setRequestProperty("Accept", "application/json")
            if (data != null) {
                doOutput = true
                setRequestProperty("Content-Type", "application/json; charset=utf-8")
                outputStream.use { it.write(data.toString().toByteArray(Charsets.UTF_8)) }
            }
        }
        try {
            val stream = if (connection.responseCode in 200..299) connection.inputStream else connection.errorStream
            val text = stream?.bufferedReader()?.use { it.readText() } ?: "{}"
            JSONObject(text)
        } finally { connection.disconnect() }
    }
}
