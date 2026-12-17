package dev.windhauk.data

import android.content.Context
import dev.windhauk.notify.Notifications
import dev.windhauk.widget.WinWidgetProvider
import org.json.JSONArray
import org.json.JSONObject

data class Task(val id: String, val title: String, val done: Boolean = false)

data class ChatTurn(val role: String, val content: String)

class Store(context: Context) {

    private val app: Context = context.applicationContext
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
        runCatching { WinWidgetProvider.refreshAll(app) }
    }

    var groqKey: String
        get() = Secure.decrypt(prefs.getString("key_groq", "") ?: "")
        set(value) = prefs.edit().putString("key_groq", Secure.encrypt(value)).apply()

    var openRouterKey: String
        get() = Secure.decrypt(prefs.getString("key_openrouter", "") ?: "")
        set(value) = prefs.edit().putString("key_openrouter", Secure.encrypt(value)).apply()

    var imageKey: String
        get() = Secure.decrypt(prefs.getString("key_image", "") ?: "")
        set(value) = prefs.edit().putString("key_image", Secure.encrypt(value)).apply()

    var imageModel: String
        get() = prefs.getString("image_model", "gpt-image-1") ?: "gpt-image-1"
        set(value) = prefs.edit().putString("image_model", value).apply()

    var provider: String
        get() = prefs.getString("provider", "groq") ?: "groq"
        set(value) = prefs.edit().putString("provider", value).apply()

    fun activeKey(): String = if (provider == "openrouter") openRouterKey else groqKey

    fun modelName(): String {
        val custom = prefs.getString("model", "") ?: ""
        if (custom.isNotEmpty()) return custom
        return if (provider == "openrouter") "meta-llama/llama-3.3-70b-instruct" else "llama-3.3-70b-versatile"
    }

    fun history(): List<ChatTurn> {
        val raw = prefs.getString("chat", "[]") ?: "[]"
        return try {
            val array = JSONArray(raw)
            (0 until array.length()).map { index ->
                val item = array.getJSONObject(index)
                ChatTurn(item.optString("role"), item.optString("content"))
            }
        } catch (error: Exception) {
            emptyList()
        }
    }

    fun saveHistory(turns: List<ChatTurn>) {
        val kept = if (turns.size > 120) turns.subList(turns.size - 120, turns.size) else turns
        val array = JSONArray()
        kept.forEach { turn ->
            array.put(JSONObject().put("role", turn.role).put("content", turn.content))
        }
        prefs.edit().putString("chat", array.toString()).apply()

        val last = kept.lastOrNull()
        if (last != null &&
            last.role == "assistant" &&
            last.content.isNotBlank() &&
            !AppState.foreground &&
            readText("notify_reply") != "0"
        ) {
            runCatching { Notifications.post(app, "WIN", last.content.take(220)) }
        }
    }

    fun clearHistory() = prefs.edit().putString("chat", "[]").apply()

    fun memory(): List<String> {
        val raw = prefs.getString("memory", "[]") ?: "[]"
        return try {
            val array = JSONArray(raw)
            (0 until array.length()).map { array.getString(it) }
        } catch (error: Exception) {
            emptyList()
        }
    }

    fun remember(fact: String) {
        val text = fact.trim()
        if (text.isEmpty()) return
        val list = memory().toMutableList()
        if (!list.contains(text)) list.add(text)
        val array = JSONArray()
        list.takeLast(60).forEach { array.put(it) }
        prefs.edit().putString("memory", array.toString()).apply()
    }

    fun forget(fact: String) {
        val list = memory().filterNot { it == fact }
        val array = JSONArray()
        list.forEach { array.put(it) }
        prefs.edit().putString("memory", array.toString()).apply()
    }

    fun readText(key: String): String = prefs.getString(key, "") ?: ""

    fun writeText(key: String, value: String) {
        prefs.edit().putString(key, value).apply()
    }
}
