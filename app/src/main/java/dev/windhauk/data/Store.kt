package dev.windhauk.data

import android.content.Context
import org.json.JSONArray
import org.json.JSONObject

data class Task(val id: String, val title: String, val done: Boolean = false)

class Store(context: Context) {

    private val prefs = context.getSharedPreferences("windhauk", Context.MODE_PRIVATE)

    fun tasks(): List<Task> {
        val raw = prefs.getString("tasks", "[]") ?: "[]"
        val array = JSONArray(raw)
        return (0 until array.length()).map { index ->
            val item = array.getJSONObject(index)
            Task(
                id = item.optString("id"),
                title = item.optString("title"),
                done = item.optBoolean("done")
            )
        }
    }

    fun saveTasks(list: List<Task>) {
        val array = JSONArray()
        list.forEach { task ->
            array.put(
                JSONObject()
                    .put("id", task.id)
                    .put("title", task.title)
                    .put("done", task.done)
            )
        }
        prefs.edit().putString("tasks", array.toString()).apply()
    }

    var groqKey: String
        get() = prefs.getString("key_groq", "") ?: ""
        set(value) = prefs.edit().putString("key_groq", value).apply()

    var openRouterKey: String
        get() = prefs.getString("key_openrouter", "") ?: ""
        set(value) = prefs.edit().putString("key_openrouter", value).apply()
}
