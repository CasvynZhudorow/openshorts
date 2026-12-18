package com.openshorts

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

/** Last played items, stored locally. No account, no server. */
object History {
    private const val PREFS = "history"
    private const val KEY = "items"
    private const val MAX = 12

    fun recent(ctx: Context): List<Item> {
        val raw = ctx.getSharedPreferences(PREFS, 0).getString(KEY, null) ?: return emptyList()
        val arr = runCatching { JSONArray(raw) }.getOrNull() ?: return emptyList()
        return (0 until arr.length()).mapNotNull { i ->
            val o = arr.optJSONObject(i) ?: return@mapNotNull null
            val id = o.optString("id")
            if (id.isBlank()) null else Item(id, o.optString("title"), "")
        }
    }

    fun add(ctx: Context, item: Item) {
        val next = (listOf(item) + recent(ctx).filterNot { it.id == item.id }).take(MAX)
        val arr = JSONArray()
        next.forEach { arr.put(JSONObject().put("id", it.id).put("title", it.title)) }
        ctx.getSharedPreferences(PREFS, 0).edit().putString(KEY, arr.toString()).apply()
    }
}
