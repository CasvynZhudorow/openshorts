package com.openshorts

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL
import java.net.URLEncoder

data class Item(val id: String, val title: String, val desc: String)

/** Internet Archive search + playback. Public domain / open license material only. */
object IaApi {
    private const val FEED_QUERY = "collection:prelinger"
    private const val PER_PAGE = 30

    private fun http(url: String): String {
        val c = URL(url).openConnection() as HttpURLConnection
        c.connectTimeout = 15000
        c.readTimeout = 20000
        c.instanceFollowRedirects = true
        c.setRequestProperty("User-Agent", "OpenShorts/1.0 (Android)")
        try {
            val code = c.responseCode
            if (code !in 200..299) error("HTTP $code")
            return c.inputStream.bufferedReader().use { it.readText() }
        } finally {
            c.disconnect()
        }
    }

    private fun enc(s: String) = URLEncoder.encode(s, "UTF-8")

    private fun text(o: JSONObject, key: String): String = when (val v = o.opt(key)) {
        null, JSONObject.NULL -> ""
        is JSONArray -> (0 until v.length()).joinToString(" ") { v.optString(it) }.trim()
        else -> v.toString()
    }

    suspend fun search(term: String): List<Item> = withContext(Dispatchers.IO) {
        val q = if (term.isBlank()) FEED_QUERY else "$term AND mediatype:movies"
        val body = http(
            "https://archive.org/advancedsearch.php?q=${enc(q)}" +
                "&fl%5B%5D=identifier&fl%5B%5D=title&fl%5B%5D=description&fl%5B%5D=downloads" +
                "&rows=$PER_PAGE&page=1&sort%5B%5D=-downloads&output=json"
        )
        val docs = JSONObject(body).getJSONObject("response").getJSONArray("docs")
        (0 until docs.length()).mapNotNull { i ->
            val d = docs.optJSONObject(i) ?: return@mapNotNull null
            val id = d.optString("identifier")
            if (id.isBlank()) null else Item(id, text(d, "title").ifBlank { id }, text(d, "description"))
        }
    }

    suspend fun playUrl(id: String): String? = withContext(Dispatchers.IO) {
        val files = JSONObject(http("https://archive.org/metadata/$id")).optJSONArray("files")
            ?: return@withContext null
        val names = (0 until files.length()).mapNotNull { files.optJSONObject(it)?.optString("name") }
        val pick = pickPlayable(names) ?: return@withContext null
        appendEncodedPath("https://archive.org/download/$id", pick)
    }

    /** Prefers the 512kb derivative: full size files are often 200MB+. */
    internal fun pickPlayable(names: List<String>): String? {
        var fallback: String? = null
        for (name in names) {
            if (!name.lowercase().endsWith(".mp4")) continue
            if (name.contains("512kb", ignoreCase = true)) return name
            if (fallback == null) fallback = name
        }
        return fallback
    }

    internal fun appendEncodedPath(base: String, name: String): String =
        base + "/" + name.split("/").joinToString("/") { enc(it).replace("+", "%20") }
}
