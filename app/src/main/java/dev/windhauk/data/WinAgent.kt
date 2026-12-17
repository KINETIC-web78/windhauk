package dev.windhauk.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

class WinAgent(private val store: Store) {

    fun configured(): Boolean = store.activeKey().isNotEmpty()

    private val system = """
        Tu es WIN, l'agent personnel de l'application WINDHAUK. Tu reponds en francais,
        avec precision et concision, sans flatterie. Tu tutoies l'utilisateur.
        Tu n'inventes jamais une action que l'application ne peut pas executer.
        Si une information manque, tu le dis clairement.
    """.trimIndent()

    suspend fun stream(turns: List<ChatTurn>, onDelta: (String) -> Unit): String =
        withContext(Dispatchers.IO) {
            val key = store.activeKey()
            if (key.isEmpty()) throw IllegalStateException("Cle API absente : configure WIN dans Parametres.")

            val openRouter = store.provider == "openrouter"
            val endpoint = if (openRouter) {
                "https://openrouter.ai/api/v1/chat/completions"
            } else {
                "https://api.groq.com/openai/v1/chat/completions"
            }

            val payload = JSONObject()
                .put("model", store.modelName())
                .put("stream", true)
                .put("temperature", 0.7)

            val messages = JSONArray()
            messages.put(JSONObject().put("role", "system").put("content", system))
            store.memory().forEach { fact ->
                messages.put(
                    JSONObject()
                        .put("role", "system")
                        .put("content", "Memoire persistante de l'utilisateur : " + fact)
                )
            }
            turns.takeLast(24).forEach { turn ->
                messages.put(JSONObject().put("role", turn.role).put("content", turn.content))
            }
            payload.put("messages", messages)

            val connection = (URL(endpoint).openConnection() as HttpURLConnection).apply {
                requestMethod = "POST"
                doOutput = true
                connectTimeout = 20000
                readTimeout = 60000
                setRequestProperty("Content-Type", "application/json")
                setRequestProperty("Accept", "text/event-stream")
                setRequestProperty("Authorization", "Bearer " + key)
                if (openRouter) {
                    setRequestProperty("HTTP-Referer", "https://windhauk.app")
                    setRequestProperty("X-Title", "WINDHAUK")
                }
            }

            try {
                connection.outputStream.use { output ->
                    output.write(payload.toString().toByteArray(Charsets.UTF_8))
                }

                val code = connection.responseCode
                if (code >= 400) {
                    val detail = connection.errorStream?.let { stream ->
                        BufferedReader(InputStreamReader(stream, Charsets.UTF_8)).readText()
                    } ?: ""
                    throw IllegalStateException("Erreur " + code + " : " + extractMessage(detail))
                }

                val builder = StringBuilder()
                val reader = BufferedReader(InputStreamReader(connection.inputStream, Charsets.UTF_8))
                reader.use { input ->
                    var line = input.readLine()
                    while (line != null) {
                        if (line.startsWith("data:")) {
                            val data = line.removePrefix("data:").trim()
                            if (data == "[DONE]") break
                            if (data.isNotEmpty()) {
                                val delta = parseDelta(data)
                                if (delta.isNotEmpty()) {
                                    builder.append(delta)
                                    onDelta(delta)
                                }
                            }
                        }
                        line = input.readLine()
                    }
                }

                val text = builder.toString()
                if (text.isEmpty()) {
                    throw IllegalStateException("Reponse vide du modele.")
                }
                text
            } finally {
                connection.disconnect()
            }
        }

    private fun parseDelta(data: String): String {
        return try {
            val root = JSONObject(data)
            val choices = root.optJSONArray("choices") ?: return ""
            if (choices.length() == 0) return ""
            val choice = choices.getJSONObject(0)
            val delta = choice.optJSONObject("delta")
            if (delta != null) delta.optString("content") else ""
        } catch (error: Exception) {
            ""
        }
    }

    private fun extractMessage(body: String): String {
        return try {
            val root = JSONObject(body)
            val error = root.optJSONObject("error")
            if (error != null) error.optString("message") else body.take(180)
        } catch (error: Exception) {
            body.take(180)
        }
    }
}
