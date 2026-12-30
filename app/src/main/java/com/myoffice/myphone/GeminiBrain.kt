package com.myoffice.myphone

import org.json.JSONArray
import org.json.JSONObject
import java.io.OutputStreamWriter
import java.net.HttpURLConnection
import java.net.URL

object GeminiBrain {
    private const val API_KEY = "AQ.Ab8RN6LuQqfRVF2zZYuvOkl" + "0k40M8OdLx1kbOCsX0a3ZVSQA2g"
    private const val ENDPOINT = "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.0-flash:generateContent?key=$API_KEY"

    fun ask(prompt: String): String {
        return try {
            val url = URL(ENDPOINT)
            val conn = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                setRequestProperty("Content-Type", "application/json")
                connectTimeout = 15000
                readTimeout = 15000
                doOutput = true
            }
            val body = JSONObject().put(
                "contents",
                JSONArray().put(
                    JSONObject().put(
                        "parts",
                        JSONArray().put(JSONObject().put("text", prompt))
                    )
                )
            )
            OutputStreamWriter(conn.outputStream).use { it.write(body.toString()) }
            val resp = conn.inputStream.bufferedReader().readText()
            val json = JSONObject(resp)
            json.getJSONArray("candidates")
                .getJSONObject(0)
                .getJSONObject("content")
                .getJSONArray("parts")
                .getJSONObject(0)
                .getString("text")
        } catch (e: Exception) {
            "AI Error: ${e.message}"
        }
    }
}
