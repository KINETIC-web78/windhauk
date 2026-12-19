package dev.windhauk.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import dev.windhauk.data.Store
import dev.windhauk.ui.nav.Destination
import dev.windhauk.ui.theme.Alpha
import dev.windhauk.ui.theme.BrandHeader
import dev.windhauk.ui.theme.HeroTitle
import dev.windhauk.ui.theme.Ink
import dev.windhauk.ui.theme.PrimaryAction
import dev.windhauk.ui.theme.QuickTile
import dev.windhauk.ui.theme.Space
import dev.windhauk.ui.theme.Type
import dev.windhauk.ui.win.WinExpression
import dev.windhauk.ui.win.WinSphere
import java.util.Calendar

@Composable
fun HomeScreen(store: Store, onNavigate: (Destination) -> Unit, onMenu: () -> Unit) {
    val tasks = remember { store.tasks() }
    val facts = remember { store.memory() }
    val greeting = remember {
        when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
            in 5..11 -> "Bonjour."
            in 12..17 -> "Bon après-midi."
            in 18..22 -> "Bonsoir."
            else -> "Encore là ?"
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = Space.l)
    ) {
        Spacer(Modifier.height(Space.xxl))
        BrandHeader(onMenu = onMenu)
        Spacer(Modifier.height(Space.xl))
        HeroTitle(greeting)
        Spacer(Modifier.height(Space.xs))
        Text("Je suis WIN.", color = Ink.copy(alpha = Alpha.secondary), fontSize = Type.body)

        Spacer(Modifier.weight(0.55f))
        WinSphere(
            diameter = 232.dp,
            expression = WinExpression.Happy,
            modifier = Modifier.align(Alignment.CenterHorizontally)
        )
        Spacer(Modifier.weight(0.45f))

        Text(
            "Dis-moi ce qu'on fait.",
            color = Ink.copy(alpha = Alpha.secondary),
            fontSize = Type.body,
            textAlign = TextAlign.Center,
            modifier = Modifier.fillMaxWidth()
        )
        Spacer(Modifier.height(Space.l))

        PrimaryAction("Parler à WIN") { onNavigate(Destination.Chat) }
        Spacer(Modifier.height(Space.m))

        Row(horizontalArrangement = Arrangement.spacedBy(Space.m), modifier = Modifier.fillMaxWidth()) {
            QuickTile(
                "Liste",
                if (tasks.size == 1) "1 tâche" else tasks.size.toString() + " tâches",
                Modifier.weight(1f)
            ) { onNavigate(Destination.Tasks) }
            QuickTile(
                "Mémoire",
                if (facts.size == 1) "1 souvenir" else facts.size.toString() + " souvenirs",
                Modifier.weight(1f)
            ) { onNavigate(Destination.Library) }
        }
        Spacer(Modifier.height(Space.xl))
    }
}
