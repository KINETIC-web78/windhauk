package dev.windhauk.ui.chat

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.windhauk.data.ChatTurn
import dev.windhauk.data.Store
import dev.windhauk.data.WinAgent
import dev.windhauk.ui.glass.GlassSurface
import dev.windhauk.ui.theme.Alpha
import dev.windhauk.ui.theme.Art
import dev.windhauk.ui.theme.Ink
import dev.windhauk.ui.theme.Radius
import dev.windhauk.ui.theme.ScreenHeader
import dev.windhauk.ui.theme.Space
import dev.windhauk.ui.theme.TextAction
import dev.windhauk.ui.theme.Type
import dev.windhauk.ui.win.WinExpression
import dev.windhauk.ui.win.WinSphere
import kotlinx.coroutines.launch

@Composable
fun ChatScreen(store: Store, onMenu: () -> Unit, onOpenSettings: () -> Unit) {
    var turns by remember { mutableStateOf(store.history()) }
    var input by remember { mutableStateOf("") }
    var busy by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }
    var streaming by remember { mutableStateOf("") }
    var notice by remember { mutableStateOf<String?>(null) }

    val agent = remember { WinAgent(store) }
    val scope = rememberCoroutineScope()
    val listState = rememberLazyListState()

    LaunchedEffect(turns.size, streaming.length, busy) {
        val count = turns.size + if (busy) 1 else 0
        if (count > 0) listState.scrollToItem(count - 1)
    }

    fun send() {
        val text = input.trim()
        if (text.isEmpty() || busy) return
        if (!agent.configured()) {
            error = "WIN n'est pas configuré. Ajoute une clé API dans Paramètres."
            return
        }
        input = ""
        error = null
        notice = null
        val pending = turns + ChatTurn("user", text)
        turns = pending
        store.saveHistory(pending)
        busy = true
        streaming = ""

        scope.launch {
            try {
                val reply = agent.stream(pending) { delta -> streaming = streaming + delta }
                val next = pending + ChatTurn("assistant", reply)
                turns = next
                store.saveHistory(next)
                streaming = ""
            } catch (failure: Exception) {
                error = failure.message ?: "Échec de la requête."
                streaming = ""
            } finally {
                busy = false
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = Space.l)
    ) {
        Spacer(Modifier.height(Space.xxl))

        ScreenHeader(
            title = "WIN",
            subtitle = when {
                !agent.configured() -> "non configuré"
                busy -> "réfléchit…"
                else -> "en ligne"
            },
            onMenu = onMenu
        )

        Spacer(Modifier.height(Space.m))

        if (turns.isEmpty() && !busy) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                WinSphere(
                    diameter = 148.dp,
                    expression = if (error != null) WinExpression.Surprised else WinExpression.Happy
                )
                Spacer(Modifier.height(Space.l))
                Text(
                    "Je suis WIN.",
                    color = Ink,
                    fontSize = Type.display,
                    fontWeight = FontWeight.Light,
                    textAlign = TextAlign.Center
                )
                Spacer(Modifier.height(Space.s))
                Text(
                    "Parle-moi de ta journée, d'une idée ou d'une tâche.",
                    color = Ink.copy(alpha = Alpha.tertiary),
                    fontSize = Type.body,
                    textAlign = TextAlign.Center
                )
            }
        } else {
            LazyColumn(
                state = listState,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                verticalArrangement = Arrangement.spacedBy(Space.s)
            ) {
                itemsIndexed(turns) { _, turn ->
                    TurnBubble(turn)
                }
                if (busy) {
                    item {
                        TurnBubble(ChatTurn("assistant", streaming.ifEmpty { "..." }))
                    }
                }
            }
        }

        if (error != null) {
            Spacer(Modifier.height(Space.s))
            GlassSurface(
                Modifier.fillMaxWidth(),
                RoundedCornerShape(Radius.small)
            ) {
                Column(Modifier.padding(horizontal = Space.m, vertical = Space.s)) {
                    Text(error ?: "", color = Ink, fontSize = Type.caption)
                    if (!agent.configured()) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "Ouvrir les paramètres",
                            color = Ink,
                            fontSize = Art.labelText,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier
                                .clickable { onOpenSettings() }
                                .padding(vertical = 12.dp)
                        )
                    }
                }
            }
        }

        if (notice != null) {
            Spacer(Modifier.height(Space.s))
            Text(notice ?: "", color = Ink.copy(alpha = Alpha.secondary), fontSize = Type.caption)
        }

        Spacer(Modifier.height(Space.s))

        GlassSurface(
            Modifier.fillMaxWidth(),
            RoundedCornerShape(30.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 18.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BasicTextField(
                    value = input,
                    onValueChange = { input = it },
                    modifier = Modifier
                        .weight(1f)
                        .padding(vertical = 12.dp),
                    textStyle = TextStyle(color = Ink, fontSize = Type.body),
                    cursorBrush = SolidColor(Ink),
                    maxLines = 4,
                    decorationBox = { inner ->
                        if (input.isEmpty()) {
                            Text(
                                "Écrire à WIN",
                                color = Ink.copy(alpha = Alpha.tertiary),
                                fontSize = Type.body
                            )
                        }
                        inner()
                    }
                )

                Box(
                    modifier = Modifier
                        .size(50.dp)
                        .clip(CircleShape)
                        .background(if (busy) Color.White.copy(alpha = 0.14f) else Ink)
                        .clickable(enabled = !busy) { send() },
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        if (busy) "…" else "↑",
                        color = if (busy) Ink.copy(alpha = Alpha.tertiary) else Color.Black,
                        fontSize = 24.sp
                    )
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = Space.s),
            horizontalArrangement = Arrangement.spacedBy(Space.xs)
        ) {
            TextAction("Mémoriser") {
                val last = turns.lastOrNull { it.role == "user" }
                if (last == null) {
                    notice = "Rien à mémoriser."
                } else {
                    store.remember(last.content)
                    notice = "Ajouté à la mémoire de WIN."
                }
            }
            TextAction("Effacer", muted = true) {
                turns = emptyList()
                store.clearHistory()
                streaming = ""
                error = null
                notice = null
            }
        }

        Spacer(Modifier.height(Space.m))
    }
}

@Composable
private fun TurnBubble(turn: ChatTurn) {
    if (turn.role == "user") {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(0.86f)
                    .clip(RoundedCornerShape(22.dp))
                    .background(Color.White.copy(alpha = 0.11f))
                    .padding(horizontal = 18.dp, vertical = 14.dp)
            ) {
                Text(turn.content, color = Ink, fontSize = Type.body)
            }
        }
    } else {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Start) {
            GlassSurface(
                Modifier.fillMaxWidth(0.92f),
                RoundedCornerShape(22.dp)
            ) {
                Text(
                    turn.content,
                    color = Ink.copy(alpha = Alpha.primary),
                    fontSize = Type.body,
                    modifier = Modifier.padding(horizontal = 18.dp, vertical = 14.dp)
                )
            }
        }
    }
}
