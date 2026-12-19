package dev.windhauk.ui.library

import android.graphics.BitmapFactory
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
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
import androidx.compose.ui.draw.clip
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
import dev.windhauk.ui.theme.EmptyNote
import dev.windhauk.ui.theme.ScreenHeader
import dev.windhauk.ui.theme.SectionTitle
import dev.windhauk.ui.theme.Ink
import dev.windhauk.ui.theme.Radius
import dev.windhauk.ui.theme.Space
import dev.windhauk.ui.theme.StatCard
import dev.windhauk.ui.theme.TextAction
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

        ScreenHeader(title = "Bibliothèque", onMenu = onMenu)

        Spacer(Modifier.height(Space.l))

        Row(horizontalArrangement = Arrangement.spacedBy(Space.s)) {
            StatCard(turns.size.toString(), "Messages", Modifier.weight(1f))
            StatCard(tasks.size.toString(), "Tâches", Modifier.weight(1f))
        }
        Spacer(Modifier.height(Space.s))
        Row(horizontalArrangement = Arrangement.spacedBy(Space.s)) {
            StatCard(facts.size.toString(), "Souvenirs", Modifier.weight(1f))
            StatCard(images.size.toString(), "Images", Modifier.weight(1f))
        }

        Spacer(Modifier.height(Space.xl))

        SectionTitle("Images")
        Spacer(Modifier.height(Space.m))

        if (images.isEmpty()) {
            EmptyNote("Aucune image générée pour le moment.")
        } else {
            images.take(9).chunked(2).forEach { row ->
                Row(
                    horizontalArrangement = Arrangement.spacedBy(Space.s),
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(bottom = Space.s)
                ) {
                    row.forEach { path ->
                        val bitmap = remember(path) { BitmapFactory.decodeFile(path) }
                        if (bitmap != null) {
                            Image(
                                bitmap = bitmap.asImageBitmap(),
                                contentDescription = "Image de la bibliothèque",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .weight(1f)
                                    .aspectRatio(1f)
                                    .clip(RoundedCornerShape(20.dp))
                            )
                        }
                    }
                    if (row.size == 1) {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }

        Spacer(Modifier.height(Space.xl))

        SectionTitle("Mémoire de WIN")
        Spacer(Modifier.height(Space.m))

        if (facts.isEmpty()) {
            EmptyNote("Aucun souvenir enregistré. Utilise Mémoriser dans le chat.")
        } else {
            facts.takeLast(6).forEach { fact ->
                GlassSurface(
                    Modifier
                        .fillMaxWidth()
                        .padding(bottom = Space.s),
                    RoundedCornerShape(Radius.small)
                ) {
                    Text(
                        fact,
                        color = Ink.copy(alpha = Alpha.primary),
                        fontSize = Type.body,
                        modifier = Modifier.padding(Space.m)
                    )
                }
            }
        }

        Spacer(Modifier.height(Space.xl))

        SectionTitle("Dernier brief musical")
        Spacer(Modifier.height(Space.m))

        GlassSurface(Modifier.fillMaxWidth(), RoundedCornerShape(Radius.card)) {
            Column(Modifier.padding(Space.m)) {
                Text(
                    if (brief.isEmpty()) "Aucun brief généré." else brief,
                    color = Ink.copy(alpha = if (brief.isEmpty()) Alpha.tertiary else Alpha.primary),
                    fontSize = Type.caption
                )
                if (turns.isNotEmpty()) {
                    Spacer(Modifier.height(Space.xs))
                    TextAction("Reprendre la conversation") { onOpenChat() }
                }
            }
        }

        Spacer(Modifier.height(Space.xxl))
    }
}
