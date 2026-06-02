package com.multichessclock.util

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.GlobalScope
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

object DebugSessionLog {
    private const val TAG = "DebugB51a48"
    private const val SESSION = "b51a48"
    private const val ENDPOINT = "http://127.0.0.1:7538/ingest/2df4cb0f-3f42-4376-8661-c884a219e261"
    private const val ENDPOINT_EMULATOR = "http://10.0.2.2:7538/ingest/2df4cb0f-3f42-4376-8661-c884a219e261"

    fun log(
        hypothesisId: String,
        location: String,
        message: String,
        data: Map<String, Any?> = emptyMap(),
        runId: String = "post-fix",
    ) {
        val payload = JSONObject().apply {
            put("sessionId", SESSION)
            put("runId", runId)
            put("hypothesisId", hypothesisId)
            put("location", location)
            put("message", message)
            put("timestamp", System.currentTimeMillis())
            put("data", JSONObject(data))
        }
        Log.i(TAG, payload.toString())
        GlobalScope.launch(Dispatchers.IO) {
            post(ENDPOINT_EMULATOR, payload)
            post(ENDPOINT, payload)
        }
    }

    private fun post(url: String, payload: JSONObject) {
        try {
            val conn = (URL(url).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                setRequestProperty("Content-Type", "application/json")
                setRequestProperty("X-Debug-Session-Id", SESSION)
                doOutput = true
                connectTimeout = 2000
                readTimeout = 2000
            }
            conn.outputStream.use { it.write(payload.toString().toByteArray()) }
            conn.responseCode
            conn.disconnect()
        } catch (_: Exception) { }
    }
}
