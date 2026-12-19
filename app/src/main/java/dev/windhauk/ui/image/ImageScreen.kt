package dev.windhauk.ui.image

import android.content.Context
import android.graphics.BitmapFactory
import android.util.Base64
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.windhauk.data.Store
import dev.windhauk.ui.glass.GlassSurface
import dev.windhauk.ui.theme.Alpha
import dev.windhauk.ui.theme.Chip
import dev.windhauk.ui.theme.FieldLabel
import dev.windhauk.ui.theme.Ink
import dev.windhauk.ui.theme.PrimaryAction
import dev.windhauk.ui.theme.Radius
import dev.windhauk.ui.theme.ScreenHeader
import dev.windhauk.ui.theme.SectionTitle
import dev.windhauk.ui.theme.Space
import dev.windhauk.ui.theme.TextAction
import dev.windhauk.ui.theme.Type
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.File
import java.net.HttpURLConnection
import java.net.URL

private val styles = listOf("minimal", "editorial", "cinématique", "produit", "abstrait")
private val sizes = listOf("1024x1024", "1024x1536", "1536x1024")
private val sizeLabels = mapOf("1024x1024" to "Carré", "1024x1536" to "Portrait", "1536x1024" to "Paysage")

fun imageFolder(context: Context): File {
    val folder = File(context.filesDir, "images")
    if (!folder.exists()) folder.mkdirs()
    return folder
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ImageScreen(store: Store, onMenu: () -> Unit, onOpenSettings: () -> Unit) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var prompt by remember { mutableStateOf(store.readText("image_prompt")) }
    var style by remember { mutableStateOf(styles[0]) }
    var size by remember { mutableStateOf(sizes[0]) }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var resultFile by remember { mutableStateOf<String?>(null) }
    fun collectHistory(): List<String> = imageFolder(context).listFiles()?.sortedByDescending { it.name }?.take(6)?.map { it.absolutePath } ?: emptyList()
    var history by remember { mutableStateOf(collectHistory()) }

    fun generate() {
        val text = prompt.trim()
        if (text.isEmpty() || busy) return
        if (store.imageKey.isEmpty()) {
            error = "Génération non configurée : ajoute une clé OpenAI dans Paramètres."
            return
        }
        busy = true
        error = null
        scope.launch {
            try {
                val path = withContext(Dispatchers.IO) { requestImage(store, text, style, size, context) }
                resultFile = path
                history = collectHistory()
            } catch (failure: Exception) {
                error = failure.message ?: "Échec de la génération."
            } finally {
                busy = false
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = Space.l)
    ) {
        Spacer(Modifier.height(Space.xxl))

        ScreenHeader(title = "Image Studio", onMenu = onMenu)

        Spacer(Modifier.height(Space.l))

        FieldLabel("Ton idée")
        Spacer(Modifier.height(Space.s))
        OutlinedTextField(
            value = prompt,
            onValueChange = { prompt = it; store.writeText("image_prompt", it) },
            placeholder = { Text("Décris l'image en une phrase", color = Ink.copy(alpha = Alpha.tertiary), fontSize = Type.body) },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            textStyle = TextStyle(color = Ink, fontSize = Type.body),
            maxLines = 4
        )

        Spacer(Modifier.height(Space.l))

        FieldLabel("Style")
        Spacer(Modifier.height(Space.s))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(Space.s),
            verticalArrangement = Arrangement.spacedBy(Space.s)
        ) {
            styles.forEach { item ->
                Chip(item.replaceFirstChar { it.uppercase() }, selected = style == item) { style = item }
            }
        }

        Spacer(Modifier.height(Space.l))

        FieldLabel("Format")
        Spacer(Modifier.height(Space.s))
        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(Space.s),
            verticalArrangement = Arrangement.spacedBy(Space.s)
        ) {
            sizes.forEach { item ->
                Chip(sizeLabels[item] ?: item, selected = size == item) { size = item }
            }
        }

        Spacer(Modifier.height(Space.xl))

        val ready = store.imageKey.isNotEmpty()
        PrimaryAction(
            label = when {
                busy -> "Génération en cours…"
                !ready -> "Non configuré"
                else -> "Générer l'image"
            },
            enabled = ready && !busy
        ) { generate() }

        if (!ready) {
            Spacer(Modifier.height(Space.xs))
            TextAction("Ouvrir les paramètres") { onOpenSettings() }
        }

        if (error != null) {
            Spacer(Modifier.height(Space.s))
            Text(error ?: "", color = Ink.copy(alpha = Alpha.secondary), fontSize = Type.caption)
            TextAction("Ouvrir les paramètres") { onOpenSettings() }
        }

        if (resultFile != null) {
            Spacer(Modifier.height(Space.xl))
            val bitmap = remember(resultFile) { BitmapFactory.decodeFile(resultFile) }
            if (bitmap != null) {
                Image(
                    bitmap = bitmap.asImageBitmap(),
                    contentDescription = "Image générée",
                    contentScale = ContentScale.FillWidth,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height((bitmap.height.toFloat() / bitmap.width.toFloat() * 320f).dp)
                        .clip(RoundedCornerShape(24.dp))
                )
            }
        }

        if (history.isNotEmpty()) {
            Spacer(Modifier.height(Space.xl))
            SectionTitle("Dernières images")
            Spacer(Modifier.height(Space.m))
            Row(horizontalArrangement = Arrangement.spacedBy(Space.s)) {
                history.take(3).forEach { path ->
                    val thumb = remember(path) { BitmapFactory.decodeFile(path) }
                    if (thumb != null) {
                        Image(
                            bitmap = thumb.asImageBitmap(),
                            contentDescription = "Historique",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .width(96.dp)
                                .height(96.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .clickable { resultFile = path }
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(Space.xxl))
    }
}

private fun requestImage(store: Store, prompt: String, style: String, size: String, context: Context): String {
    val key = store.imageKey
    if (key.isEmpty()) throw IllegalStateException("Clé OpenAI absente.")

    val fullPrompt = prompt + ". Style : " + style + ". Palette monochrome noir et blanc, lumiere maitrisee."
    val payload = JSONObject()
        .put("model", store.imageModel)
        .put("prompt", fullPrompt)
        .put("n", 1)
        .put("size", size)

    val connection = (URL("https://api.openai.com/v1/images/generations").openConnection() as HttpURLConnection).apply {
        requestMethod = "POST"
        doOutput = true
        connectTimeout = 20000
        readTimeout = 120000
        setRequestProperty("Content-Type", "application/json")
        setRequestProperty("Authorization", "Bearer " + key)
    }

    try {
        connection.outputStream.use { output -> output.write(payload.toString().toByteArray(Charsets.UTF_8)) }
        val code = connection.responseCode
        val body = (if (code >= 400) connection.errorStream else connection.inputStream)
            ?.bufferedReader()?.use { it.readText() } ?: ""

        if (code >= 400) {
            val message = try {
                JSONObject(body).optJSONObject("error")?.optString("message") ?: body.take(160)
            } catch (failure: Exception) {
                body.take(160)
            }
            throw IllegalStateException("Erreur " + code + " : " + message)
        }

        val data = JSONObject(body).optJSONArray("data") ?: throw IllegalStateException("Réponse inattendue.")
        if (data.length() == 0) throw IllegalStateException("Aucune image renvoyée.")
        val first = data.getJSONObject(0)

        val bytes: ByteArray = if (first.has("b64_json")) {
            Base64.decode(first.getString("b64_json"), Base64.DEFAULT)
        } else {
            val url = first.optString("url")
            if (url.isEmpty()) throw IllegalStateException("Aucune image renvoyée.")
            (URL(url).openConnection() as HttpURLConnection).apply { requestMethod = "GET" }.inputStream.use { it.readBytes() }
        }

        val file = File(imageFolder(context), "windhauk_" + System.currentTimeMillis() + ".png")
        file.writeBytes(bytes)
        return file.absolutePath
    } finally {
        connection.disconnect()
    }
}
