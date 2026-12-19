package dev.windhauk.ui.library

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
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
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.windhauk.data.Store
import dev.windhauk.ui.glass.GlassSurface
import dev.windhauk.ui.image.imageFolder
import dev.windhauk.ui.theme.Alpha
import dev.windhauk.ui.theme.Ink
import dev.windhauk.ui.theme.Radius
import dev.windhauk.ui.theme.Space
import dev.windhauk.ui.theme.Type

@Composable
fun LibraryScreen(store: Store, onMenu: () -> Unit, onOpenChat: () -> Unit) {
    val context = LocalContext.current
    val images = remember { imageFolder(context).listFiles()?.sortedByDescending { it.name }?.map { it.absolutePath } ?: emptyList() }
    val turns = store.history()
    val tasks = store.tasks()
    val facts = store.memory()
    val brief = store.readText("music_brief")

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = Space.l)
    ) {
        Spacer(Modifier.height(Space.xxl))

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            Text("Bibliothèque", color = Ink, fontSize = Type.title, fontWeight = FontWeight.Light)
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

        Row(horizontalArrangement = Arrangement.spacedBy(Space.s)) {
            Stat("Messages", turns.size.toString(), Modifier.weight(1f))
            Stat("Tâches", tasks.size.toString(), Modifier.weight(1f))
        }
        Spacer(Modifier.height(Space.s))
        Row(horizontalArrangement = Arrangement.spacedBy(Space.s)) {
            Stat("Souvenirs", facts.size.toString(), Modifier.weight(1f))
            Stat("Images", images.size.toString(), Modifier.weight(1f))
        }

        Spacer(Modifier.height(Space.l))

        Text("Images", color = Ink.copy(alpha = Alpha.secondary), fontSize = Type.caption)
        Spacer(Modifier.height(Space.s))

        if (images.isEmpty()) {
            Text(
                "Aucune image générée.",
                color = Ink.copy(alpha = Alpha.tertiary),
                fontSize = Type.body
            )
        } else {
            images.take(9).chunked(2).forEach { row ->
                Row(horizontalArrangement = Arrangement.spacedBy(Space.s), modifier = Modifier.padding(bottom = Space.s)) {
                    row.forEach { path ->
                        val bitmap = remember(path) { BitmapFactory.decodeFile(path) }
                        if (bitmap != null) {
                            Image(
                                bitmap = bitmap.asImageBitmap(),
                                contentDescription = "Image de la bibliothèque",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .width(156.dp)
                                    .height(156.dp)
                            )
                        }
                    }
                }
            }
        }

        Spacer(Modifier.height(Space.l))

        Text("Mémoire de WIN", color = Ink.copy(alpha = Alpha.secondary), fontSize = Type.caption)
        Spacer(Modifier.height(Space.s))

        if (facts.isEmpty()) {
            Text(
                "Aucun souvenir enregistré. Utilise Mémoriser dans le chat.",
                color = Ink.copy(alpha = Alpha.tertiary),
                fontSize = Type.body
            )
        } else {
            facts.takeLast(6).forEach { fact ->
                GlassSurface(
                    Modifier
                        .fillMaxWidth()
                        .padding(bottom = Space.xs),
                    RoundedCornerShape(Radius.small)
                ) {
                    Text(fact, color = Ink.copy(alpha = Alpha.primary), fontSize = Type.caption, modifier = Modifier.padding(Space.m))
                }
            }
        }

        Spacer(Modifier.height(Space.l))

        Text("Dernier brief musical", color = Ink.copy(alpha = Alpha.secondary), fontSize = Type.caption)
        Spacer(Modifier.height(Space.s))

        GlassSurface(Modifier.fillMaxWidth(), RoundedCornerShape(Radius.card)) {
            Column(Modifier.padding(Space.m)) {
                Text(
                    if (brief.isEmpty()) "Aucun brief genere." else brief,
                    color = Ink.copy(alpha = if (brief.isEmpty()) Alpha.tertiary else Alpha.primary),
                    fontSize = Type.micro
                )
                if (turns.isNotEmpty()) {
                    Spacer(Modifier.height(Space.s))
                    Text(
                        "Reprendre la conversation",
                        color = Ink,
                        fontSize = Type.micro,
                        modifier = Modifier
                            .clickable { onOpenChat() }
                            .padding(vertical = 4.dp)
                    )
                }
            }
        }

        Spacer(Modifier.height(Space.xxl))
    }
}

@Composable
private fun Stat(label: String, value: String, modifier: Modifier = Modifier) {
    GlassSurface(modifier.height(96.dp), RoundedCornerShape(26.dp)) {
        Column(Modifier.padding(horizontal = 18.dp, vertical = 14.dp)) {
            Text(value, color = Ink, fontSize = 28.sp, fontWeight = FontWeight.Light)
            Text(label, color = Ink.copy(alpha = 0.38f), fontSize = Type.caption)
        }
    }
}
