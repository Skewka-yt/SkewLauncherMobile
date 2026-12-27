package com.movtery.zalithlauncher.game.account

import android.content.Context
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

object SkewIdClient {
    private const val PREFS = "skew_id_mobile"
    const val SUPABASE_URL = "https://YOUR_PROJECT.supabase.co"
    const val SUPABASE_ANON_KEY = "YOUR_ANON_KEY"

    fun saveProfile(context: Context, skewId: String, token: String = "") {
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .edit()
            .putString("skew_id", skewId.trim())
            .putString("token", token.trim())
            .apply()
    }

    fun getSkewId(context: Context): String? =
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString("skew_id", null)
            ?.takeIf { it.isNotBlank() }

    fun sendPresence(context: Context, detail: String, appCode: String = "launcher_android") {
        val userId = getSkewId(context) ?: return
        if (SUPABASE_URL.contains("YOUR_PROJECT")) return
        Thread {
            runCatching {
                val url = URL("$SUPABASE_URL/rest/v1/presence?on_conflict=user_id")
                val conn = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "POST"
                    connectTimeout = 5000
                    readTimeout = 5000
                    doOutput = true
                    setRequestProperty("apikey", SUPABASE_ANON_KEY)
                    setRequestProperty("Authorization", "Bearer $SUPABASE_ANON_KEY")
                    setRequestProperty("Content-Type", "application/json")
                    setRequestProperty("Prefer", "resolution=merge-duplicates")
                }
                val body = JSONObject()
                    .put("user_id", userId)
                    .put("app", appCode)
                    .put("detail", detail)
                    .toString()
                conn.outputStream.use { it.write(body.toByteArray(Charsets.UTF_8)) }
                conn.responseCode
                conn.disconnect()
            }
        }.start()
    }
}
