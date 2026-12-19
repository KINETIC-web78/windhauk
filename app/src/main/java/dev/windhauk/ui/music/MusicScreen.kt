package dev.windhauk.ui.music

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import dev.windhauk.data.Store
import dev.windhauk.ui.glass.GlassSurface
import dev.windhauk.ui.theme.Alpha
import dev.windhauk.ui.theme.Ink
import dev.windhauk.ui.theme.Radius
import dev.windhauk.ui.theme.Space
import dev.windhauk.ui.theme.Type
import org.json.JSONObject

@Composable
fun MusicScreen(store: Store, onMenu: () -> Unit) {
    val context = LocalContext.current
    val saved = remember { store.readText("music_draft") }
    val initial = remember {
        try {
            JSONObject(if (saved.isEmpty()) "{}" else saved)
        } catch (error: Exception) {
            JSONObject()
        }
    }

    var title by remember { mutableStateOf(initial.optString("title")) }
    var style by remember { mutableStateOf(initial.optString("style")) }
    var mood by remember { mutableStateOf(initial.optString("mood")) }
    var bpm by remember { mutableStateOf(initial.optInt("bpm", 96)) }
    var sections by remember { mutableStateOf(initial.optString("sections", "Intro, Couplet, Refrain").split(", ").filter { it.isNotEmpty() }) }
    var notice by remember { mutableStateOf<String?>(null) }

    val available = listOf("Intro", "Couplet", "Refrain", "Pont", "Outro")

    fun brief(): String {
        val builder = StringBuilder()
        builder.append("BRIEF MUSICAL WINDHAUK\n")
        builder.append("Titre : ").append(if (title.isBlank()) "(sans titre)" else title).append("\n")
        builder.append("Style : ").append(if (style.isBlank()) "(a preciser)" else style).append("\n")
        builder.append("Ambiance : ").append(if (mood.isBlank()) "(a preciser)" else mood).append("\n")
        builder.append("Tempo : ").append(bpm).append(" BPM\n")
        builder.append("Structure : ").append(sections.joinToString(" - ")).append("\n")
        builder.append("\nDirection : production instrumentale, aucun sample protege, boucle exportable.\n")
        builder.append("Le morceau doit rester coherent avec l'identite monochrome de WINDHAUK.\n")
        return builder.toString()
    }

    fun persist() {
        val payload = JSONObject()
            .put("title", title)
            .put("style", style)
            .put("mood", mood)
            .put("bpm", bpm)
            .put("sections", sections.joinToString(", "))
        store.writeText("music_draft", payload.toString())
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = Space.l)
    ) {
        Spacer(Modifier.height(Space.xxl))

        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Music Studio", color = Ink, fontSize = Type.title, fontWeight = FontWeight.Light)
            Text(
                "Menu",
                color = Ink.copy(alpha = Alpha.secondary),
                fontSize = Type.caption,
                modifier = Modifier
                    .clickable(onClick = onMenu)
                    .padding(8.dp)
            )
        }

        Spacer(Modifier.height(Space.l))

        OutlinedTextField(
            value = title,
            onValueChange = { title = it; persist() },
            placeholder = { Text("Titre du morceau", color = Ink.copy(alpha = Alpha.tertiary), fontSize = Type.body) },
            modifier = Modifier.fillMaxWidth(),
            textStyle = TextStyle(color = Ink, fontSize = Type.body),
            singleLine = true
        )

        Spacer(Modifier.height(Space.s))

        OutlinedTextField(
            value = style,
            onValueChange = { style = it; persist() },
            placeholder = { Text("Style : ambient, drill, piano...", color = Ink.copy(alpha = Alpha.tertiary), fontSize = Type.body) },
            modifier = Modifier.fillMaxWidth(),
            textStyle = TextStyle(color = Ink, fontSize = Type.body),
            singleLine = true
        )

        Spacer(Modifier.height(Space.s))

        OutlinedTextField(
            value = mood,
            onValueChange = { mood = it; persist() },
            placeholder = { Text("Ambiance : nocturne, tendue, lumineuse...", color = Ink.copy(alpha = Alpha.tertiary), fontSize = Type.body) },
            modifier = Modifier.fillMaxWidth(),
            textStyle = TextStyle(color = Ink, fontSize = Type.body),
            singleLine = true
        )

        Spacer(Modifier.height(Space.l))

        Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
            Text("Tempo", color = Ink.copy(alpha = Alpha.secondary), fontSize = Type.caption)
            Spacer(Modifier.width(Space.m))
            GlassSurface(
                Modifier.clickable { bpm = (bpm - 2).coerceAtLeast(50); persist() },
                RoundedCornerShape(Radius.small)
            ) {
                Text("-", color = Ink, fontSize = Type.title, modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp))
            }
            Spacer(Modifier.width(Space.m))
            Text(bpm.toString() + " BPM", color = Ink, fontSize = Type.body)
            Spacer(Modifier.width(Space.m))
            GlassSurface(
                Modifier.clickable { bpm = (bpm + 2).coerceAtMost(200); persist() },
                RoundedCornerShape(Radius.small)
            ) {
                Text("+", color = Ink, fontSize = Type.title, modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp))
            }
        }

        Spacer(Modifier.height(Space.l))

        Text("Structure", color = Ink.copy(alpha = Alpha.secondary), fontSize = Type.caption)
        Spacer(Modifier.height(Space.s))

        Column(verticalArrangement = Arrangement.spacedBy(Space.xs)) {
            available.forEach { section ->
                val active = sections.contains(section)
                GlassSurface(
                    Modifier
                        .fillMaxWidth()
                        .clickable {
                            sections = if (active) sections - section else sections + section
                            persist()
                        },
                    RoundedCornerShape(Radius.small)
                ) {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .padding(horizontal = Space.m, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(section, color = Ink, fontSize = Type.body)
                        Text(
                            if (active) "inclus" else "retire",
                            color = Ink.copy(alpha = Alpha.tertiary),
                            fontSize = Type.micro
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(Space.l))

        GlassSurface(
            Modifier
                .fillMaxWidth()
                .clickable {
                    val text = brief()
                    val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                    clipboard.setPrimaryClip(ClipData.newPlainText("Brief WINDHAUK", text))
                    store.writeText("music_brief", text)
                    notice = "Brief copie. Colle-le dans Twin pour générer l'audio."
                },
            RoundedCornerShape(Radius.control)
        ) {
            Box(Modifier.padding(vertical = 14.dp), contentAlignment = Alignment.Center) {
                Text("Générer le brief", color = Ink, fontSize = Type.caption)
            }
        }

        Spacer(Modifier.height(Space.s))

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(Space.m)) {
            Text(
                "Partager",
                color = Ink.copy(alpha = Alpha.secondary),
                fontSize = Type.micro,
                modifier = Modifier
                    .clickable {
                        val send = Intent(Intent.ACTION_SEND).apply {
                            type = "text/plain"
                            putExtra(Intent.EXTRA_SUBJECT, "Brief musical WINDHAUK")
                            putExtra(Intent.EXTRA_TEXT, brief())
                        }
                        context.startActivity(Intent.createChooser(send, "Envoyer le brief"))
                    }
                    .padding(vertical = 6.dp)
            )
            Text(
                "Réinitialiser",
                color = Ink.copy(alpha = Alpha.tertiary),
                fontSize = Type.micro,
                modifier = Modifier
                    .clickable {
                        title = ""
                        style = ""
                        mood = ""
                        bpm = 96
                        sections = listOf("Intro", "Couplet", "Refrain")
                        persist()
                        notice = "Projet réinitialisé."
                    }
                    .padding(vertical = 6.dp)
            )
        }

        if (notice != null) {
            Spacer(Modifier.height(Space.s))
            Text(notice ?: "", color = Ink.copy(alpha = Alpha.secondary), fontSize = Type.micro)
        }

        Spacer(Modifier.height(Space.l))

        Text("Apercu", color = Ink.copy(alpha = Alpha.secondary), fontSize = Type.caption)
        Spacer(Modifier.height(Space.s))

        GlassSurface(Modifier.fillMaxWidth(), RoundedCornerShape(Radius.card)) {
            Text(
                brief(),
                color = Ink.copy(alpha = Alpha.primary),
                fontSize = Type.caption,
                modifier = Modifier.padding(Space.m)
            )
        }

        Spacer(Modifier.height(Space.xxl))
    }
}
