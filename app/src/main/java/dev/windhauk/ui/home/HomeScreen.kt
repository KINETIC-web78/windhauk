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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.windhauk.ui.glass.GlassSurface
import dev.windhauk.ui.nav.Destination
import dev.windhauk.ui.theme.Alpha
import dev.windhauk.ui.theme.Ink
import dev.windhauk.ui.theme.Radius
import dev.windhauk.ui.theme.Space
import dev.windhauk.ui.theme.Type
import dev.windhauk.ui.win.WinExpression
import dev.windhauk.ui.win.WinSphere

@Composable
fun HomeScreen(onNavigate: (Destination) -> Unit, onMenu: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = Space.l),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(Space.xxl))

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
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

        WinSphere(diameter = 172.dp, expression = WinExpression.Neutral)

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
            text = "Votre assistant personnel.",
            color = Ink.copy(alpha = Alpha.secondary),
            fontSize = Type.body,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(Space.xl))

        Row(horizontalArrangement = Arrangement.spacedBy(Space.s)) {
            HomeAction("Parler") { onNavigate(Destination.Chat) }
            HomeAction("Image") { onNavigate(Destination.Image) }
            HomeAction("Taches") { onNavigate(Destination.Tasks) }
        }

        Spacer(Modifier.weight(1.2f))
    }
}

@Composable
private fun HomeAction(label: String, onClick: () -> Unit) {
    GlassSurface(
        modifier = Modifier
            .widthIn(min = 84.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(Radius.small)
    ) {
        Box(Modifier.padding(horizontal = Space.m, vertical = 11.dp)) {
            Text(label, color = Ink, fontSize = Type.caption)
        }
    }
}
