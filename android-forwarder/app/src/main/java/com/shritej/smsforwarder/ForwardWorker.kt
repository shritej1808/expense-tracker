package com.shritej.smsforwarder

import android.content.Context
import androidx.work.Worker
import androidx.work.WorkerParameters
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

class ForwardWorker(context: Context, params: WorkerParameters) : Worker(context, params) {
    override fun doWork(): Result {
        val prefs = Prefs(applicationContext)
        val code = try {
            post(prefs, inputData.getString("body").orEmpty(), inputData.getString("receivedAt"))
        } catch (e: java.io.IOException) {
            return Result.retry()
        }
        return when {
            code in 200..299 -> { prefs.forwarded = prefs.forwarded + 1; Result.success() }
            code >= 500 -> Result.retry()
            else -> Result.failure()
        }
    }

    companion object {
        fun post(prefs: Prefs, body: String, receivedAt: String?): Int {
            val json = JSONObject().put("body", body).put("source", "SMS")
            if (receivedAt != null) json.put("receivedAt", receivedAt)
            val conn = URL(prefs.serverUrl + "/api/ingest/alert").openConnection() as HttpURLConnection
            return try {
                conn.requestMethod = "POST"
                conn.connectTimeout = 15000
                conn.readTimeout = 15000
                conn.doOutput = true
                conn.setRequestProperty("Content-Type", "application/json")
                conn.setRequestProperty("X-Ingest-Token", prefs.token)
                conn.outputStream.use { it.write(json.toString().toByteArray()) }
                conn.responseCode
            } finally {
                conn.disconnect()
            }
        }
    }
}
