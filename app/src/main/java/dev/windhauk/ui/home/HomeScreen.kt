package dev.windhauk.ui.home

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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.windhauk.data.Store
import dev.windhauk.ui.glass.GlassSurface
import dev.windhauk.ui.nav.Destination
import dev.windhauk.ui.theme.Alpha
import dev.windhauk.ui.theme.Ink
import dev.windhauk.ui.theme.Radius
import dev.windhauk.ui.theme.Space
import dev.windhauk.ui.theme.Type
import dev.windhauk.ui.win.WinExpression
import dev.windhauk.ui.win.WinSphere
import java.util.Calendar

@Composable
fun HomeScreen(store: Store, onNavigate: (Destination) -> Unit, onMenu: () -> Unit) {
    val openTasks = remember { store.tasks().count { !it.done } }
    val memories = remember { store.memory().size }

    val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
    val greeting = when (hour) {
        in 5..11 -> "Bonjour."
        in 12..17 -> "Bon après-midi."
        in 18..22 -> "Bonsoir."
        else -> "Tu es encore là."
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = Space.l),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(Space.xxl))

        Row(
            Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                "WINDHAUK",
                color = Ink.copy(alpha = Alpha.tertiary),
                fontSize = Type.micro,
                letterSpacing = 3.sp
            )
            GlassSurface(
                modifier = Modifier.clickable(onClick = onMenu),
                shape = RoundedCornerShape(Radius.control)
            ) {
                Text(
                    text = "Menu",
                    color = Ink,
                    fontSize = Type.caption,
                    modifier = Modifier.padding(horizontal = Space.m, vertical = 10.dp)
                )
            }
        }

        Spacer(Modifier.weight(1f))

        WinSphere(diameter = 178.dp, expression = WinExpression.Happy)

        Spacer(Modifier.height(Space.xl))

        Text(
            text = "WIN",
            color = Ink,
            fontSize = Type.display,
            fontWeight = FontWeight.Light,
            letterSpacing = 10.sp
        )

        Spacer(Modifier.height(Space.s))

        Text(
            text = greeting,
            color = Ink.copy(alpha = Alpha.secondary),
            fontSize = Type.body,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(Space.s))

        Text(
            text = buildString {
                append(if (openTasks == 1) "1 tâche" else "$openTasks tâches")
                append("  Â·  ")
                append(if (memories == 1) "1 souvenir" else "$memories souvenirs")
            },
            color = Ink.copy(alpha = Alpha.tertiary),
            fontSize = Type.micro
        )

        Spacer(Modifier.height(Space.xl))

        Row(horizontalArrangement = Arrangement.spacedBy(Space.s)) {
            HomeAction("Parler", "chat") { onNavigate(Destination.Chat) }
            HomeAction("Image", "studio") { onNavigate(Destination.Image) }
            HomeAction("Liste", "taches") { onNavigate(Destination.Tasks) }
        }

        Spacer(Modifier.height(Space.s))

        Row(horizontalArrangement = Arrangement.spacedBy(Space.s)) {
            HomeAction("Musique", "brief") { onNavigate(Destination.Music) }
            HomeAction("Bibliothèque", "memoire") { onNavigate(Destination.Library) }
        }

        Spacer(Modifier.weight(1.15f))
    }
}

@Composable
private fun HomeAction(label: String, hint: String, onClick: () -> Unit) {
    GlassSurface(
        modifier = Modifier
            .widthIn(min = 96.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(Radius.small)
    ) {
        Column(
            modifier = Modifier.padding(horizontal = Space.m, vertical = 11.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(label, color = Ink, fontSize = Type.caption)
            Spacer(Modifier.height(2.dp))
            Text(hint, color = Ink.copy(alpha = Alpha.tertiary), fontSize = 9.sp)
        }
    }
}
