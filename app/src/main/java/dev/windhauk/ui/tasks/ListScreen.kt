package dev.windhauk.ui.tasks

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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.windhauk.data.Store
import dev.windhauk.data.Task
import dev.windhauk.ui.glass.GlassSurface
import dev.windhauk.ui.theme.Alpha
import dev.windhauk.ui.theme.EmptyNote
import dev.windhauk.ui.theme.Ink
import dev.windhauk.ui.theme.PrimaryAction
import dev.windhauk.ui.theme.Radius
import dev.windhauk.ui.theme.ScreenHeader
import dev.windhauk.ui.theme.Space
import dev.windhauk.ui.theme.Type
import java.util.UUID

@Composable
fun ListScreen(store: Store, onMenu: () -> Unit) {
    var tasks by remember { mutableStateOf(store.tasks()) }
    var draft by remember { mutableStateOf("") }

    fun persist(updated: List<Task>) {
        tasks = updated
        store.saveTasks(updated)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = Space.l)
    ) {
        Spacer(Modifier.height(Space.xxl))

        ScreenHeader(title = "Liste", onMenu = onMenu)

        Spacer(Modifier.height(Space.l))

        OutlinedTextField(
            value = draft,
            onValueChange = { draft = it },
            placeholder = {
                Text(
                    "Je dois acheter des chaussures samedi",
                    color = Ink.copy(alpha = Alpha.tertiary),
                    fontSize = Type.body
                )
            },
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            textStyle = androidx.compose.ui.text.TextStyle(color = Ink, fontSize = Type.body),
            singleLine = true
        )

        Spacer(Modifier.height(Space.m))

        PrimaryAction("Ajouter") {
            val title = draft.trim()
            if (title.isNotEmpty()) {
                persist(tasks + Task(UUID.randomUUID().toString(), title))
                draft = ""
            }
        }

        Spacer(Modifier.height(Space.xl))

        if (tasks.isEmpty()) {
            Spacer(Modifier.height(Space.l))
            EmptyNote("Aucune tâche pour le moment.")
        } else {
            LazyColumn(verticalArrangement = Arrangement.spacedBy(Space.s)) {
                items(tasks) { task ->
                    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                        GlassSurface(
                            Modifier
                                .weight(1f)
                                .clickable {
                                    persist(tasks.map { if (it.id == task.id) it.copy(done = !it.done) else it })
                                },
                            RoundedCornerShape(Radius.small)
                        ) {
                            Text(
                                text = task.title,
                                color = Ink.copy(alpha = if (task.done) Alpha.tertiary else Alpha.primary),
                                fontSize = Type.body,
                                textDecoration = if (task.done) TextDecoration.LineThrough else TextDecoration.None,
                                modifier = Modifier.padding(horizontal = 20.dp, vertical = 16.dp)
                            )
                        }
                        Spacer(Modifier.size(8.dp))
                        GlassSurface(
                            Modifier.clickable { persist(tasks.filterNot { it.id == task.id }) },
                            RoundedCornerShape(Radius.small)
                        ) {
                            Box(Modifier.size(56.dp), contentAlignment = Alignment.Center) {
                                Text(
                                    "×",
                                    color = Ink.copy(alpha = Alpha.secondary),
                                    fontSize = 24.sp
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
