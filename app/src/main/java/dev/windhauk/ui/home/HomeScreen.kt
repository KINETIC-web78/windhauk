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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import dev.windhauk.ui.glass.glassSurface
import dev.windhauk.ui.theme.Ink
import dev.windhauk.ui.win.WinSphere

@Composable
fun HomeScreen(onMenu: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Spacer(Modifier.height(52.dp))

        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
            Box(
                modifier = Modifier
                    .glassSurface(RoundedCornerShape(22.dp))
                    .clickable(onClick = onMenu)
                    .padding(horizontal = 18.dp, vertical = 11.dp)
            ) {
                Text("Menu", color = Ink, fontSize = 13.sp)
            }
        }

        Spacer(Modifier.weight(1f))

        WinSphere(diameter = 176.dp)

        Spacer(Modifier.height(30.dp))

        Text(
            text = "WIN",
            color = Ink,
            fontSize = 28.sp,
            fontWeight = FontWeight.Light,
            letterSpacing = 8.sp
        )

        Spacer(Modifier.height(12.dp))

        Text(
            text = "Votre assistant personnel.",
            color = Ink.copy(alpha = 0.55f),
            fontSize = 14.sp,
            textAlign = TextAlign.Center
        )

        Spacer(Modifier.height(34.dp))

        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            QuickAction("Parler")
            QuickAction("Image")
            QuickAction("Tache")
        }

        Spacer(Modifier.weight(1.2f))
    }
}

@Composable
private fun QuickAction(label: String) {
    Box(
        modifier = Modifier
            .glassSurface(RoundedCornerShape(18.dp))
            .padding(horizontal = 16.dp, vertical = 11.dp)
    ) {
        Text(label, color = Ink, fontSize = 12.sp)
    }
}
